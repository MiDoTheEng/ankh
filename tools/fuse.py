"""Build every icon that has a function symbol: painted sign + painted symbol, fused."""
import io, os, subprocess, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__))
import compose, signs_render, tut_cartoon, render
from glyphs import G
import glyphs_real  # noqa: F401  (authentic redraws override G)
from badges import BADGE

HI = compose.HI
COLOUR = {"whatsapp": "wagreen"}   # symbols that should carry the app's own colour
HERE = os.path.dirname(__file__)

def _svg_to_hi(body, viewbox="0 0 192 192"):
    svg = (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{viewbox}" width="{HI}" height="{HI}">'
           f'{render.DEFS}{body}</svg>')
    p = subprocess.run(["rsvg-convert"], input=svg.encode(), capture_output=True, check=True)
    return Image.open(io.BytesIO(p.stdout)).convert("RGBA")

def base_image(name):
    if name == "tut":
        return _svg_to_hi(tut_cartoon.TUT, "-10 2 212 212")
    if name in signs_render.S:
        return signs_render.paint(name)
    photo = os.path.join(HERE, "photos", name + ".png")
    if os.path.exists(photo):
        im = Image.open(photo).convert("RGBA")
        im.thumbnail((int(HI * 0.9), int(HI * 0.9)), Image.LANCZOS)
        out = Image.new("RGBA", (HI, HI), (0, 0, 0, 0))
        out.alpha_composite(im, ((HI - im.width) // 2, (HI - im.height) // 2))
        return out
    return _svg_to_hi(f'<g transform="translate(96 96) scale(1.16) translate(-96 -96)">{G[name]}</g>')

def build_one(name, out_png, size=192, with_symbol=True):
    base = base_image(name)
    if with_symbol and name in BADGE:
        colour = COLOUR.get(name) or compose.symbol_colour(base)
        fused = compose.compose(base, BADGE[name], colour)
    else:
        fused = base
    compose.finalize(fused, size).save(out_png)

def build(res):
    d = os.path.join(res, "drawable-nodpi")
    for name in BADGE:
        build_one(name, os.path.join(d, name + ".png"))
        # the bare sign, which the Ankh launcher fuses with each app's own logo
        build_one(name, os.path.join(d, "sign_" + name + ".png"), with_symbol=False)


if __name__ == "__main__":
    out = sys.argv[1]
    os.makedirs(out, exist_ok=True)
    for n in sys.argv[2:]:
        build_one(n, os.path.join(out, n + ".png"))
