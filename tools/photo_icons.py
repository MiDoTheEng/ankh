"""Icons from real photographs (cut out with tools/cutout.py): fit, add a soft shadow, no frame."""
import os, sys
from PIL import Image, ImageFilter

def photo_icon(src, dst, size=256, margin=0.06):
    im = Image.open(src).convert("RGBA")
    box = int(size * (1 - 2 * margin))
    im.thumbnail((box, box), Image.LANCZOS)
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    x, y = (size - im.width) // 2, (size - im.height) // 2 - int(size * 0.015)
    a = Image.new("L", (size, size), 0); a.paste(im.getchannel("A"), (x, y))
    sh = Image.new("RGBA", (size, size), (0, 0, 0, 255))
    sh.putalpha(a.filter(ImageFilter.GaussianBlur(size / 55)).point(lambda v: int(v * 0.5)))
    canvas.alpha_composite(sh, (0, int(size * 0.02)))
    canvas.alpha_composite(im, (x, y))
    canvas.save(dst)

def build(res):
    here = os.path.join(os.path.dirname(__file__), "photos")
    for f in os.listdir(here):
        if f.endswith(".png"):
            photo_icon(os.path.join(here, f), os.path.join(res, "drawable-nodpi", f))
    photo_icon(os.path.join(here, "tut.png"), os.path.join(res, "mipmap-xxxhdpi", "ic_launcher.png"), size=192)

if __name__ == "__main__":
    build(sys.argv[1])
