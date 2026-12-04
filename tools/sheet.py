from PIL import Image, ImageDraw
import glob, os, sys
fs = sys.argv[2:] or sorted(glob.glob('out/*.png'))
fs = [f if f.endswith('.png') else f'out/{f}.png' for f in fs]
cols = min(10, len(fs)); rows = (len(fs)+cols-1)//cols; S = 140
im = Image.new('RGB', (cols*S, rows*(S+16)))
d = ImageDraw.Draw(im)
for y in range(im.height):  # wallpaper-ish gradient: dark top -> light bottom
    pass
top = Image.linear_gradient('L').resize((im.width, im.height))
im = Image.merge('RGB', [top.point(lambda v: 18 + v*0.8), top.point(lambda v: 20 + v*0.78), top.point(lambda v: 28 + v*0.75)])
d = ImageDraw.Draw(im)
for i, f in enumerate(fs):
    t = Image.open(f).convert('RGBA').resize((128, 128), Image.LANCZOS)
    x = (i % cols)*S+6; y = (i//cols)*(S+16)+2
    im.paste(t, (x, y), t); d.text((x+4, y+128), os.path.basename(f)[:-4], fill=(255, 255, 255))
im.save(sys.argv[1])
