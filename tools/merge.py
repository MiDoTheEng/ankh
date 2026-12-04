"""Merge the function symbol (clock, envelope, ...) INTO each icon — no badge disc.

* If the sign has a solid painted body, the symbol is painted onto it like an inlay
  (dark ink on light paint, cream on dark paint).
* If the sign is thin, the symbol is painted as a second sign next to it, grouped the way
  scribes stacked signs in a block (flat signs below, tall signs beside), in the same
  gold-with-black-outline style.
"""
import io, os, subprocess, sys
import numpy as np
from PIL import Image
from scipy import ndimage
sys.path.insert(0, os.path.dirname(__file__))
from badges import P, BADGE

INK, CREAM = "#1A120B", "#FBEFD0"

# Hand placements for the photos (fractions of the icon): x, y, size, colour
MANUAL_UNUSED = {
    "tut_": (0.50, 0.86, 0.22, CREAM),
    "nefertiti": (0.60, 0.86, 0.20, INK),
}

def pict_png(name, px, colour, outline=None, scale=1.0):
    body = P[name].replace("#FBEFD0", colour)
    under = ""
    if outline:
        under = (P[name].replace("#FBEFD0", outline)
                 .replace('stroke-width="2.0"', 'stroke-width="4.2"')
                 .replace('stroke-width="2.4"', 'stroke-width="4.6"')
                 .replace('stroke-width="2.6"', 'stroke-width="4.8"')
                 .replace('fill="' + outline + '"', f'fill="{outline}" stroke="{outline}" stroke-width="2.4"'))
    svg = (f'<svg xmlns="http://www.w3.org/2000/svg" width="{px}" height="{px}" viewBox="0 0 24 24">'
           f'<defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#FFF0B8"/>'
           f'<stop offset=".5" stop-color="#E2AE48"/><stop offset="1" stop-color="#A06A18"/></linearGradient></defs>'
           f'<g transform="translate(12 12) scale({scale}) translate(-12 -12)">{under}{body}</g></svg>')
    p = subprocess.run(["rsvg-convert"], input=svg.encode(), capture_output=True, check=True)
    return Image.open(io.BytesIO(p.stdout)).convert("RGBA")

def _shadow(alpha, W):
    from PIL import ImageFilter
    a = alpha.filter(ImageFilter.GaussianBlur(W / 64)).point(lambda v: int(v * 0.45))
    s = Image.new("RGBA", alpha.size, (0, 0, 0, 255)); s.putalpha(a)
    return s

def merge(png, pict):
    im = Image.open(png).convert("RGBA")
    W = im.width
    name = os.path.splitext(os.path.basename(png))[0]
    a = np.array(im)[..., 3]
    rgb = np.array(im)[..., :3].astype(int)
    lum = (0.3 * rgb[..., 0] + 0.59 * rgb[..., 1] + 0.11 * rgb[..., 2])
    # painted body = opaque and not black ink
    body = (a > 200) & (lum > 55)

    if False:
        fx, fy, fs, col = MANUAL[name]
        px = int(W * fs)
        p = pict_png(pict, px, col, outline=(INK if col == CREAM else "#F6E7C1"), scale=0.9)
        im.alpha_composite(p, (int(W * fx - px / 2), int(W * fy - px / 2)))
        im.save(png); return "manual"

    dist = ndimage.distance_transform_edt(body)
    r = dist.max()
    if r >= W * 0.105 and min(r * 2.0, W * 0.46) >= W * 0.30:
        cy, cx = np.unravel_index(np.argmax(dist), dist.shape)
        px = int(min(r * 2.0, W * 0.46))
        yy, xx = np.ogrid[:W, :W]
        near = (yy - cy) ** 2 + (xx - cx) ** 2 <= (r * 0.8) ** 2
        under = lum[near & body].mean() if (near & body).any() else 150
        col = INK if under > 120 else CREAM
        p = pict_png(pict, px, col, scale=0.92)
        im.alpha_composite(p, (int(cx - px / 2), int(cy - px / 2)))
        im.save(png); return "inlay"

    # thin sign: group it with the symbol as a second painted sign
    ys, xs = np.where(a > 40)
    bw, bh = xs.max() - xs.min() + 1, ys.max() - ys.min() + 1
    glyph = im.crop((xs.min(), ys.min(), xs.max() + 1, ys.max() + 1))
    out = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    m = int(W * 0.04)
    if bw >= bh * 1.25:            # flat sign -> symbol above it
        sym = int(W * 0.40)
        gw = W - 2 * m
        gh = min(int(bh * gw / bw), W - sym - 3 * m)
        gw = int(bw * gh / bh)
        g = glyph.resize((gw, gh), Image.LANCZOS)
        top = (W - sym - gh - m) // 2
        sp = (W - sym) // 2, top
        gp = (W - gw) // 2, top + sym + m
    else:                          # tall or compact sign -> symbol beside it
        sym = int(W * 0.36)
        gh = W - 2 * m
        gw = min(int(bw * gh / bh), W - sym - 3 * m)
        gh = int(bh * gw / bw)
        g = glyph.resize((gw, gh), Image.LANCZOS)
        left = (W - gw - sym - m) // 2
        gp = left, (W - gh) // 2
        sp = left + gw + m, (W - sym) // 2
    out.alpha_composite(g, gp)
    p = pict_png(pict, sym, "url(#g)", outline=INK)
    out.alpha_composite(_shadow(p.getchannel("A"), W), (sp[0], sp[1] + max(1, W // 64)))
    out.alpha_composite(p, sp)
    out.save(png)
    return "grouped"

def build(res):
    d = os.path.join(res, "drawable-nodpi")
    report = {}
    for name, pict in BADGE.items():
        p = os.path.join(d, name + ".png")
        if os.path.exists(p):
            report[name] = merge(p, pict)
    return report

if __name__ == "__main__":
    print(build(sys.argv[1]))
