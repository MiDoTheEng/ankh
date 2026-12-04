"""The Ankh app's own icon: the real Tutankhamun mask on deep lapis, as an Android adaptive icon."""
import os, sys
from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(__file__)
SIZES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}

def background(px):
    """Lapis radial glow with a faint gold sheen at the top."""
    im = Image.new("RGB", (px, px))
    d = ImageDraw.Draw(im)
    cx, cy = px * 0.5, px * 0.38
    rmax = px * 0.85
    for i in range(int(rmax), 0, -2):
        t = i / rmax
        c = (int(10 + 24 * (1 - t)), int(20 + 44 * (1 - t)), int(48 + 104 * (1 - t)))
        d.ellipse((cx - i, cy - i, cx + i, cy + i), fill=c)
    sheen = Image.new("L", (px, px), 0)
    ImageDraw.Draw(sheen).ellipse((px * 0.15, -px * 0.25, px * 0.85, px * 0.35), fill=60)
    sheen = sheen.filter(ImageFilter.GaussianBlur(px / 12))
    gold = Image.new("RGB", (px, px), (233, 196, 106))
    return Image.composite(gold, im, sheen)

def foreground(px, fill=0.60):
    """Mask centred in the adaptive-icon safe zone (inner 66%), with a soft shadow."""
    tut = Image.open(os.path.join(HERE, "appicon", "tut_photo.png")).convert("RGBA")
    box = int(px * fill)
    tut.thumbnail((box, box), Image.LANCZOS)
    out = Image.new("RGBA", (px, px), (0, 0, 0, 0))
    x, y = (px - tut.width) // 2, (px - tut.height) // 2 + int(px * 0.02)
    sh = Image.new("RGBA", (px, px), (0, 0, 0, 255))
    a = Image.new("L", (px, px), 0); a.paste(tut.getchannel("A"), (x, y + int(px * 0.015)))
    sh.putalpha(a.filter(ImageFilter.GaussianBlur(px / 60)).point(lambda v: int(v * 0.6)))
    out.alpha_composite(sh)
    out.alpha_composite(tut, (x, y))
    return out

def legacy(px):
    """Round icon for older launchers."""
    bg = background(px).convert("RGBA")
    bg.alpha_composite(foreground(px, fill=0.80).resize((px, px)))
    m = Image.new("L", (px, px), 0)
    ImageDraw.Draw(m).ellipse((0, 0, px - 1, px - 1), fill=255)
    out = Image.new("RGBA", (px, px), (0, 0, 0, 0))
    out.paste(bg, (0, 0), m)
    ring = ImageDraw.Draw(out)
    ring.ellipse((1, 1, px - 2, px - 2), outline=(233, 196, 106, 255), width=max(2, px // 40))
    return out

def build(res):
    for dens, k in SIZES.items():
        d = os.path.join(res, f"mipmap-{dens}")
        os.makedirs(d, exist_ok=True)
        fpx = int(108 * k)
        background(fpx).save(os.path.join(d, "ic_launcher_background.png"))
        foreground(fpx).save(os.path.join(d, "ic_launcher_foreground.png"))
        legacy(int(48 * k)).save(os.path.join(d, "ic_launcher.png"))
    any_dir = os.path.join(res, "mipmap-anydpi-v26")
    os.makedirs(any_dir, exist_ok=True)
    with open(os.path.join(any_dir, "ic_launcher.xml"), "w") as f:
        f.write('<?xml version="1.0" encoding="utf-8"?>\n'
                '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
                '    <background android:drawable="@mipmap/ic_launcher_background" />\n'
                '    <foreground android:drawable="@mipmap/ic_launcher_foreground" />\n'
                '</adaptive-icon>\n')

if __name__ == "__main__":
    build(sys.argv[1])
