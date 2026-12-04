"""Render icons from real hieroglyphs (Noto Sans Egyptian Hieroglyphs, OFL 1.1),
painted like tomb hieroglyphs: one traditional colour per sign, black outline, no frame."""
import io, os, subprocess, sys
from PIL import Image, ImageDraw, ImageFilter, ImageChops
sys.path.insert(0, os.path.dirname(__file__))
from hieroglyphs import sign

UFO = os.environ.get("NOTO_UFO", "/tmp/nh/sources/NotoSansEgyptianHieroglyphs-Regular.ufo")
HI = 768          # work resolution (4x of 192)
K = (26, 18, 11)

# Traditional painting palette
RED   = ("#B8432A", "#8E2E1C")   # red ochre: humans, sun, mouth, heart
BLUE  = ("#2F63B8", "#1C3F80")   # Egyptian blue: water, eyes, divine signs
GREEN = ("#3C9A6A", "#256B47")   # malachite: plants, birds, papyrus
OCHRE = ("#E6B24E", "#B07D24")   # yellow ochre: animals, wood, stone
GOLD  = ("#F2CD6A", "#A8741C")   # gold: royal objects
WHITE = ("#F4EBD6", "#CDBE9C")   # linen / alabaster
BLACK = ("#3A3330", "#1E1A18")   # bronze-black: Anubis, Bastet

# icon name -> list of (Gardiner code, colour, box) ; box in 192 space
ONE = (24, 24, 168, 168)
S = {
 "phone": [("A002", RED, ONE)],
 "messages": [("Y003", OCHRE, ONE)],
 "whatsapp": [("G053", OCHRE, ONE)],
 "telegram": [("G005", BLUE, ONE)],
 "search": [("E016", BLACK, ONE)],
 "eye": [("D010", BLUE, ONE)],
 "lens": [("D004", BLUE, ONE)],
 "ibis": [("G026", WHITE, ONE)],
 "gallery": [("E013", BLACK, ONE)],
 "settings": [("R011", BLUE, ONE)],
 "clock": [("L001", BLUE, ONE)],
 "calendar": [("N011", OCHRE, ONE)],
 "star": [("N014", OCHRE, ONE)],
 "weather": [("N005", RED, ONE)],
 "browser": [("O049", OCHRE, ONE)],
 "maps": [("O024", OCHRE, ONE)],
 "strava": [("D054", RED, ONE)],
 "mail": [("Y002", WHITE, ONE)],
 "notes": [("Y001", WHITE, ONE)],
 "translate": [("V010", OCHRE, ONE)],
 "fitness": [("F034", RED, ONE)],
 "spotify": [("Y008", GOLD, ONE)],
 "music_yt": [("Y008", RED, ONE)],
 "facebook": [("H006", WHITE, ONE)],
 "x": [("S038", GOLD, (40, 24, 112, 168)), ("S045", BLUE, (84, 24, 160, 168))],
 "store": [("R004", OCHRE, ONE)],
 "bag": [("V030", OCHRE, ONE)],
 "food": [("X001", OCHRE, (36, 40, 156, 100)), ("W022", RED, (64, 96, 128, 168))],
 "bank": [("O001", OCHRE, ONE), ("T003", WHITE, (78, 52, 114, 136))],
 "wallet": [("S012", GOLD, ONE)],
 "drive": [("W022", RED, ONE)],
 "files": [("Q006", OCHRE, ONE)],
 "recorder": [("D021", RED, ONE)],
 "mic": [("D021", RED, ONE)],
 "earbuds": [("F021", RED, ONE)],
 "watch": [("V009", GOLD, ONE)],
 "chat": [("G043", OCHRE, ONE)],
 "linkedin": [("A001", RED, ONE)],
 "video": [("N008", RED, ONE)],
 "games": [("Y005", OCHRE, ONE)],
 # Ahmed (ʾḥmd) in a cartouche: vulture ʾ, twisted wick ḥ, owl m, hand d
 "cartouche_name": [("V010", WHITE, (8, 50, 184, 142)),
                    ("G001", OCHRE, (30, 66, 66, 126)), ("V028", RED, (68, 64, 86, 128)),
                    ("G017", GREEN, (88, 66, 122, 126)), ("D046", RED, (124, 82, 160, 112))],
 "government": [("A051", RED, ONE)],
 "identity": [("V010", RED, ONE)],
 "home": [("O004", OCHRE, ONE)],
 "hotel": [("O006", OCHRE, ONE)],
 "flights": [("G041", BLUE, ONE)],
 "telecom": [("N001", BLUE, ONE)],
 "owl": [("G017", GREEN, ONE)],
 "gym": [("A024", RED, ONE)],
 "iconpack": [("M015", GREEN, ONE)],
 "lotus": [("M009", BLUE, ONE)],
 "netflix": [("O025", RED, ONE)],
 "chariot": [("P001", OCHRE, ONE)],
 "torch": [("Q007", RED, ONE)],
 "snapchat": [("A053", WHITE, ONE)],
 "ankh": [("S034", GOLD, ONE)],
 "calculator": [("V001", BLUE, ONE)],
 "king": [("A043", RED, ONE)],
 "ra": [("C002", RED, ONE)],
 "anubis_god": [("C006", BLACK, ONE)],
 "maat": [("C010", BLUE, ONE)],
 "heh": [("C011", GREEN, ONE)],
}

def _svg(layers, line_px):
    parts = []
    for code, colour, box in layers:
        d, tf, s = sign(code, UFO, tuple(v * HI / 192 for v in box), with_scale=True)
        parts.append(f'<path d="{d}" transform="{tf}" fill="#000" stroke="#000" stroke-width="{line_px / s:.2f}" stroke-linejoin="round"/>')
    return f'<svg xmlns="http://www.w3.org/2000/svg" width="{HI}" height="{HI}"><rect width="100%" height="100%" fill="#fff"/>{"".join(parts)}</svg>'

def _raster(svg):
    p = subprocess.run(["rsvg-convert"], input=svg.encode(), capture_output=True, check=True)
    return Image.open(io.BytesIO(p.stdout)).convert("L")

def _silhouette(lines):
    """Everything not reachable from the outside = the sign's body."""
    im = lines.point(lambda v: 0 if v < 128 else 255).convert("L")
    ImageDraw.floodfill(im, (0, 0), 128)
    return im.point(lambda v: 0 if v == 128 else 255)

def _gradient(c1, c2):
    top = Image.new("RGB", (HI, HI), c1); bot = Image.new("RGB", (HI, HI), c2)
    m = Image.linear_gradient("L").resize((HI, HI))
    return Image.composite(bot, top, m)

def paint(name):
    """Painted sign at HI resolution, no rim/shadow."""
    return _paint(S[name])[0]

def _paint(layers):
    canvas = Image.new("RGBA", (HI, HI), (0, 0, 0, 0))
    full_sil = Image.new("L", (HI, HI), 0)
    line_all = Image.new("L", (HI, HI), 0)
    for code, colour, box in layers:
        lines = _raster(_svg([(code, colour, box)], 7))
        sil = _silhouette(lines)
        fill = _gradient(*colour).convert("RGBA")
        canvas = Image.composite(fill, canvas, sil)
        full_sil = ImageChops.lighter(full_sil, sil)
        line_all = ImageChops.lighter(line_all, ImageChops.invert(lines).point(lambda v: 255 if v > 100 else 0))
    # black outline (the drawn lines of the sign)
    ink = Image.new("RGBA", (HI, HI), K + (255,))
    canvas = Image.composite(ink, canvas, line_all)
    body = ImageChops.lighter(full_sil, line_all)
    return canvas, body

def render_icon(name, out_png, size=192):
    canvas, body = _paint(S[name])
    # thin dark rim + soft drop shadow so it reads on any wallpaper
    rim = body.filter(ImageFilter.MaxFilter(9))
    shadow = rim.filter(ImageFilter.GaussianBlur(14)).point(lambda v: int(v * 0.45))
    base = Image.new("RGBA", (HI, HI), (0, 0, 0, 0))
    sh = Image.new("RGBA", (HI, HI), (0, 0, 0, 255)); sh.putalpha(shadow)
    base.alpha_composite(sh, (0, 12))
    rr = Image.new("RGBA", (HI, HI), K + (255,)); rr.putalpha(rim)
    base.alpha_composite(rr)
    base.alpha_composite(canvas)
    base.resize((size, size), Image.LANCZOS).save(out_png)

if __name__ == "__main__":
    out = sys.argv[1]
    os.makedirs(out, exist_ok=True)
    for n in (sys.argv[2:] or S):
        render_icon(n, f"{out}/{n}.png")
    print("rendered", len(sys.argv[2:] or S))
