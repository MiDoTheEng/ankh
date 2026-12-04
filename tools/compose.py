"""Fuse each hieroglyph with a painted function symbol into one composition.

The symbol (clock, envelope, ...) is painted the way the signs are: flat Egyptian colour,
black contour, interior lines in black. It is placed so it overlaps and tucks into the sign,
and the whole group gets ONE dark rim and ONE shadow, so it reads as a single icon.
"""
import io, os, re, subprocess, sys
import numpy as np
from PIL import Image, ImageFilter, ImageChops
from scipy import ndimage

sys.path.insert(0, os.path.dirname(__file__))
from badges import P, BADGE

HI = 768
K = (26, 18, 11)
PAL = {
    "ochre": ("#F0C25C", "#B8842A"),
    "blue": ("#3A6FC4", "#1C3F80"),
    "cream": ("#F7EED8", "#D2C29E"),
    "red": ("#C24A2E", "#8E2E1C"),
    "green": ("#46A673", "#256B47"),
    "wagreen": ("#5BE58E", "#1FA855"),
}

def _raster(svg):
    p = subprocess.run(["rsvg-convert"], input=svg.encode(), capture_output=True, check=True)
    return Image.open(io.BytesIO(p.stdout)).convert("RGBA")

def _pict_svg(name, px, stroke_w, fill_mode):
    """fill_mode: 'all' (strokes+fills), 'strokes' (only stroked paths)."""
    body = P[name]
    out = []
    for m in re.finditer(r'<path d="([^"]+)" ([^/]*)/>', body):
        d, attrs = m.group(1), m.group(2)
        is_fill = 'fill="#FBEFD0"' in attrs
        if is_fill:
            if fill_mode == "fills":
                out.append(f'<path d="{d}" fill="#000"/>')
            elif fill_mode == "all":
                out.append(f'<path d="{d}" fill="#000" stroke="#000" stroke-width="{stroke_w * 0.45:.2f}" stroke-linejoin="round"/>')
        elif fill_mode != "fills":
            out.append(f'<path d="{d}" fill="none" stroke="#000" stroke-width="{stroke_w:.2f}" stroke-linecap="round" stroke-linejoin="round"/>')
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{px}" height="{px}" viewBox="-1 -1 26 26">'
            f'<rect x="-1" y="-1" width="26" height="26" fill="#fff"/>{"".join(out)}</svg>')

def _gradient(size, c1, c2):
    top = Image.new("RGB", size, c1); bot = Image.new("RGB", size, c2)
    m = Image.linear_gradient("L").resize(size)
    return Image.composite(bot, top, m)

def paint_pict(name, px, colour):
    """Painted symbol: RGBA image px*px."""
    thick = np.array(_raster(_pict_svg(name, px, 4.0, "all")).convert("L")) < 128
    solid = ndimage.binary_fill_holes(thick)
    thin = np.array(_raster(_pict_svg(name, px, 1.05, "strokes")).convert("L")) < 128
    unit = px / 26.0
    dist = ndimage.distance_transform_edt(solid)
    inner = thin & (dist > 1.25 * unit)
    # small filled marks drawn inside an outlined shape (dots in a bubble, buttons) are ink
    stroke_only = np.array(_raster(_pict_svg(name, px, 4.0, "strokes")).convert("L")) < 128
    fills = np.array(_raster(_pict_svg(name, px, 0.01, "fills")).convert("L")) < 128
    inner |= fills & ndimage.binary_fill_holes(stroke_only) & (dist > 1.0 * unit)
    edge = solid & ~ndimage.binary_erosion(solid, iterations=max(1, int(0.75 * unit)))
    col = _gradient((px, px), *PAL[colour]).convert("RGBA")
    out = Image.new("RGBA", (px, px), (0, 0, 0, 0))
    out = Image.composite(col, out, Image.fromarray((solid * 255).astype(np.uint8)))
    ink = Image.new("RGBA", (px, px), K + (255,))
    out = Image.composite(ink, out, Image.fromarray(((edge | inner) * 255).astype(np.uint8)))
    return out

def finalize(canvas, size):
    """One rim + one shadow around everything, then downsample."""
    a = canvas.getchannel("A").point(lambda v: 255 if v > 60 else 0)
    rim = a.filter(ImageFilter.MaxFilter(9))
    shadow = rim.filter(ImageFilter.GaussianBlur(14)).point(lambda v: int(v * 0.45))
    base = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    sh = Image.new("RGBA", canvas.size, (0, 0, 0, 255)); sh.putalpha(shadow)
    base.alpha_composite(sh, (0, 12))
    rr = Image.new("RGBA", canvas.size, K + (255,)); rr.putalpha(rim)
    base.alpha_composite(rr)
    base.alpha_composite(canvas)
    return base.resize((size, size), Image.LANCZOS)

def _bbox(a):
    ys, xs = np.where(a > 40)
    return xs.min(), ys.min(), xs.max() + 1, ys.max() + 1

def compose(base, pict_name, colour):
    """Sign + symbol overlapping at a consistent spot, then cropped tight and scaled to fill."""
    x0, y0, x1, y1 = _bbox(np.array(base.getchannel("A")))
    sign = base.crop((x0, y0, x1, y1))
    sw, sh = sign.size
    flat = sw > sh * 1.6
    q = 8
    C = int(HI * 1.6) // q                     # roomy work canvas (q-res)
    fit = 0.7 * HI / max(sw, sh)
    gw, gh = int(sw * fit), int(sh * fit)
    gmask = np.array(sign.getchannel("A").resize((max(1, gw // q), max(1, gh // q)))) > 60
    gx, gy = (C - gmask.shape[1]) // 2, (C - gmask.shape[0]) // 2
    ps = int(max(gw, gh) * (0.62 if flat else 0.50))
    ps = max(ps, int(HI * 0.30))
    pmask = _pmask_cache(pict_name, ps // q)
    pw, ph = pmask.shape[1], pmask.shape[0]
    # where the symbol's centre would ideally sit
    if flat:
        ax, ay = gx + gmask.shape[1] / 2, gy - ph * 0.30
    else:
        ax, ay = gx + gmask.shape[1] - pw * 0.20, gy + gmask.shape[0] - ph * 0.20
    ga = gmask.sum()
    best = None
    for px in range(0, C - pw):
        for py in range(0, C - ph):
            ox0, oy0 = max(gx, px), max(gy, py)
            ox1, oy1 = min(gx + gmask.shape[1], px + pw), min(gy + gmask.shape[0], py + ph)
            ov = 0
            if ox1 > ox0 and oy1 > oy0:
                ov = (gmask[oy0 - gy:oy1 - gy, ox0 - gx:ox1 - gx] & pmask[oy0 - py:oy1 - py, ox0 - px:ox1 - px]).sum()
            frac = ov / max(1, pmask.sum())
            if frac > 0.30 or ov > ga * 0.35:
                continue
            ux0, uy0 = min(gx, px), min(gy, py)
            ux1, uy1 = max(gx + gmask.shape[1], px + pw), max(gy + gmask.shape[0], py + ph)
            tight = max(ux1 - ux0, uy1 - uy0) / C
            pref = (abs(px + pw / 2 - ax) + abs(py + ph / 2 - ay)) / C
            score = tight * 100 + abs(frac - 0.16) * 140 + pref * 160 + (40 if frac < 0.03 else 0)
            if best is None or score < best[0]:
                best = (score, px, py)
    _, px, py = best
    S = q
    work = Image.new("RGBA", (C * S, C * S), (0, 0, 0, 0))
    work.alpha_composite(sign.resize((gw, gh), Image.LANCZOS), (gx * S, gy * S))
    pict = paint_pict(pict_name, ps, colour)
    sep = pict.getchannel("A").filter(ImageFilter.MaxFilter(9))
    sp = Image.new("RGBA", pict.size, K + (255,)); sp.putalpha(sep)
    work.alpha_composite(sp, (px * S, py * S))
    work.alpha_composite(pict, (px * S, py * S))
    bx0, by0, bx1, by1 = _bbox(np.array(work.getchannel("A")))
    group = work.crop((bx0, by0, bx1, by1))
    k = 0.86 * HI / max(group.size)
    group = group.resize((int(group.width * k), int(group.height * k)), Image.LANCZOS)
    out = Image.new("RGBA", (HI, HI), (0, 0, 0, 0))
    out.alpha_composite(group, ((HI - group.width) // 2, (HI - group.height) // 2))
    return out

_pm = {}
def _pmask_cache(name, px):
    k = (name, px)
    if k not in _pm:
        thick = np.array(_raster(_pict_svg(name, max(8, px), 4.0, "all")).convert("L")) < 128
        _pm[k] = ndimage.binary_fill_holes(thick)
    return _pm[k]

def symbol_colour(base):
    arr = np.array(base)
    m = arr[..., 3] > 200
    r, g, b = [arr[..., i][m].mean() for i in range(3)]
    if b > r * 0.9 or g > r * 1.05 or (r + g + b) / 3 < 70:   # blue, green or black sign
        return "ochre"
    if r > 200 and g > 190 and b > 160:                    # cream / white sign
        return "blue"
    return "blue" if (r - b) > 60 else "ochre"
