import os, shutil, subprocess, sys
from xml.sax.saxutils import escape
sys.path.insert(0, os.path.dirname(__file__))
from glyphs import G
import glyphs_real
from mapping import M, CATEGORIES
import render

P = sys.argv[1]
RES = f"{P}/app/src/main/res"
import shutil
shutil.rmtree(f"{RES}/drawable-nodpi", ignore_errors=True)
for d in ("drawable-nodpi", "xml", "mipmap-xxxhdpi", "values"):
    os.makedirs(f"{RES}/{d}", exist_ok=True)
os.makedirs(f"{P}/app/src/main/assets", exist_ok=True)

out = f"{RES}/drawable-nodpi"
for n in G:
    if n in __import__("signs_render").S: continue
    render.render(render.icon_svg(n), f"{out}/{n}.png")
render.render(render.icon_svg("tut"), f"{RES}/mipmap-xxxhdpi/ic_launcher.png")
# Real hieroglyphs (Noto Sans Egyptian Hieroglyphs) replace the hand-drawn versions where defined
import signs_render
for n in signs_render.S:
    signs_render.render_icon(n, f"{out}/{n}.png", size=576 if n == "cartouche_name" else 192)

lines = ['<?xml version="1.0" encoding="utf-8"?>', "<resources>"]
for name, comps in M.items():
    lines.append(f"    <!-- {name} -->")
    for c in comps:
        lines.append(f'    <item component="ComponentInfo{{{escape(c)}}}" drawable="{name}" />')
lines.append("</resources>")
af = "\n".join(lines) + "\n"
open(f"{RES}/xml/appfilter.xml", "w").write(af)
open(f"{P}/app/src/main/assets/appfilter.xml", "w").write(af)

d = ['<?xml version="1.0" encoding="utf-8"?>', "<resources>", "    <version>1</version>"]
for title, names in CATEGORIES:
    d.append(f'    <category title="{escape(title)}" />')
    d += [f'    <item drawable="{n}" />' for n in names]
d.append("</resources>")
dx = "\n".join(d) + "\n"
open(f"{RES}/xml/drawable.xml", "w").write(dx)
open(f"{P}/app/src/main/assets/drawable.xml", "w").write(dx)
print("icons:", len(G), "components:", sum(len(v) for v in M.values()))
# Real photographs of the statues (Tutankhamun's mask, Nefertiti's bust) override the drawings
import photo_icons
photo_icons.build(RES)
# Each sign fused with a painted function symbol (clock for Clock, envelope for Mail ...);
# also the cartoon Tutankhamun app icon
import fuse
fuse.build(RES)
# The app's own icon: real Tutankhamun mask on lapis (adaptive icon)
import app_icon
app_icon.build(RES)
# Roman / Islamic emblem sets, and the icon -> concept table the launcher uses to swap styles
import civs
civs.build_civs(RES)
with open(f"{RES}/values/concepts.xml", "w") as f:
    f.write('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <string-array name="concepts">\n')
    for k, v in civs.CONCEPT.items():
        f.write(f'        <item>{k}={v}</item>\n')
    f.write('    </string-array>\n</resources>\n')
# Pictures above the always-on display clock
import aod_art
aod_art.build(RES)
