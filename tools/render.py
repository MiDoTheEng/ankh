import os, subprocess, sys
sys.path.insert(0, os.path.dirname(__file__))
from glyphs import G
import glyphs_real  # authentic redraws override

# Polished-gold gradients (banded like hammered metal) + a dark enamel edge and soft
# shadow so each glyph stands on its own over any wallpaper — no tile, no circle.
DEFS = '''<defs>
<linearGradient id="g" gradientUnits="userSpaceOnUse" x1="36" y1="26" x2="156" y2="170">
 <stop offset="0" stop-color="#FFF3C4"/><stop offset=".22" stop-color="#F0C75E"/>
 <stop offset=".48" stop-color="#B9811F"/><stop offset=".66" stop-color="#F5D67E"/>
 <stop offset="1" stop-color="#8C5A10"/>
</linearGradient>
<linearGradient id="gl" gradientUnits="userSpaceOnUse" x1="60" y1="50" x2="130" y2="130">
 <stop offset="0" stop-color="#FFF6D2"/><stop offset=".45" stop-color="#F2CF6E"/><stop offset="1" stop-color="#C08A2A"/>
</linearGradient>
<filter id="fx" x="-15%" y="-15%" width="130%" height="135%" color-interpolation-filters="sRGB">
 <feMorphology in="SourceAlpha" operator="dilate" radius="1.8" result="d"/>
 <feFlood flood-color="#2A1704" flood-opacity=".9"/><feComposite in2="d" operator="in" result="edge"/>
 <feGaussianBlur in="d" stdDeviation="3.2" result="b"/><feOffset in="b" dy="3.5" result="o"/>
 <feFlood flood-color="#000" flood-opacity=".45"/><feComposite in2="o" operator="in" result="sh"/>
 <feMerge><feMergeNode in="sh"/><feMergeNode in="edge"/><feMergeNode in="SourceGraphic"/></feMerge>
</filter>
</defs>'''

SCALE = 1.16

def svg(body):
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 192 192" width="192" height="192">{DEFS}{body}</svg>'

def icon_svg(name):
    return svg(f'<g filter="url(#fx)"><g transform="translate(96 96) scale({SCALE}) translate(-96 -96)">{G[name]}</g></g>')

def render(svgtext, out, size=192):
    p = subprocess.run(["rsvg-convert", "-w", str(size), "-h", str(size), "-o", out], input=svgtext.encode(), capture_output=True)
    if p.returncode: raise SystemExit(p.stderr.decode())

if __name__ == "__main__":
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    for f in os.listdir(out): os.remove(os.path.join(out, f))
    for n in G:
        render(icon_svg(n), f"{out}/{n}.png")
    print(len(G), "icons")
