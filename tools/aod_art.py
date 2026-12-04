"""Pictures shown above the clock on the always-on display, one per style."""
import io, os, subprocess, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__))

K = "#1F150C"
MARBLE, MSH, GOLD, OLIVE = "#EDE6D8", "#C9C0AE", "#E3B043", "#7C8A3E"

EMPEROR = f'''
<path d="M52 196 Q58 162 92 154 L132 156 Q170 164 182 196 Z" fill="{MARBLE}" stroke="{K}" stroke-width="3"/>
<path d="M92 160 Q118 172 136 196 M110 158 Q140 166 160 196 M74 172 Q90 178 98 196" fill="none" stroke="{MSH}" stroke-width="3.5"/>
<path d="M98 166 L96 132 Q82 112 84 88 Q86 56 112 48 Q138 44 148 64 Q152 74 150 84 L156 96 Q160 102 162 106
         L152 108 Q154 112 153 116 L149 118 Q153 121 151 125 Q150 134 144 138 Q136 144 128 142 L130 166 Z"
      fill="{MARBLE}" stroke="{K}" stroke-width="3" stroke-linejoin="round"/>
<path d="M128 142 Q122 150 130 162" fill="none" stroke="{MSH}" stroke-width="3"/>
<path d="M146 68 Q140 50 116 46 Q88 50 84 84 Q84 106 94 122 Q100 110 100 96 Q106 84 118 78 Q132 76 146 68 Z"
      fill="{MSH}" stroke="{K}" stroke-width="2.5"/>
''' + "".join(f'<path d="M{x} {y} q3 -5 8 -2" fill="none" stroke="{K}" stroke-width="1.5"/>' for x, y in
        ((92, 70), (98, 60), (108, 54), (120, 52), (132, 56), (90, 84), (90, 98), (96, 108), (104, 74), (114, 66))) + f'''
<path d="M140 84 Q144 81 149 84" fill="none" stroke="{K}" stroke-width="2.2"/>
<path d="M139 77 Q145 73 151 76" fill="none" stroke="{K}" stroke-width="2.2"/>
<path d="M112 92 Q104 96 106 106 Q108 112 114 110" fill="none" stroke="{K}" stroke-width="2.4"/>
<path d="M145 128 Q140 132 134 130" fill="none" stroke="{MSH}" stroke-width="2.2"/>
''' + "".join(f'<ellipse cx="{x}" cy="{y}" rx="9" ry="4" transform="rotate({r} {x} {y})" fill="{OLIVE}" stroke="{K}" stroke-width="1.6"/>' for x, y, r in
        ((90, 112, -100), (86, 96, -85), (87, 80, -70), (93, 66, -50), (102, 55, -30), (114, 48, -12), (127, 47, 5), (139, 53, 25), (146, 62, 45))) + f'''
<path d="M92 118 Q84 132 80 146 M96 120 Q92 136 92 150" stroke="{GOLD}" stroke-width="3" fill="none" stroke-linecap="round"/>
'''

MOSQUE = f'''
<path d="M24 178 H168" stroke="{GOLD}" stroke-width="5" stroke-linecap="round"/>
<rect x="30" y="58" width="14" height="120" fill="none" stroke="{GOLD}" stroke-width="4"/>
<path d="M28 58 H46 M30 96 H44 M30 132 H44" stroke="{GOLD}" stroke-width="4"/>
<path d="M30 58 Q37 30 44 58" fill="none" stroke="{GOLD}" stroke-width="4"/>
<rect x="148" y="58" width="14" height="120" fill="none" stroke="{GOLD}" stroke-width="4"/>
<path d="M146 58 H164 M148 96 H162 M148 132 H162" stroke="{GOLD}" stroke-width="4"/>
<path d="M148 58 Q155 30 162 58" fill="none" stroke="{GOLD}" stroke-width="4"/>
<path d="M56 178 V112 H136 V178" fill="none" stroke="{GOLD}" stroke-width="4"/>
<path d="M62 112 Q62 58 96 48 Q130 58 130 112" fill="none" stroke="{GOLD}" stroke-width="5"/>
<path d="M96 48 V34" stroke="{GOLD}" stroke-width="3"/>
<path d="M102 20 A10 10 0 1 0 102 36 A7.5 7.5 0 1 1 102 20 Z" fill="{GOLD}"/>
<path d="M82 178 V150 Q82 136 96 132 Q110 136 110 150 V178" fill="none" stroke="{GOLD}" stroke-width="4"/>
<path d="M64 140 V128 Q64 122 70 120 Q76 122 76 128 V140 Z M116 140 V128 Q116 122 122 120 Q128 122 128 128 V140 Z" fill="none" stroke="{GOLD}" stroke-width="3"/>
<path d="M56 112 Q44 112 44 128 M136 112 Q148 112 148 128" fill="none" stroke="{GOLD}" stroke-width="3"/>
'''

def svg_png(body, px, viewbox="0 0 192 192"):
    svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{viewbox}" width="{px}" height="{px}">{body}</svg>'
    p = subprocess.run(["rsvg-convert"], input=svg.encode(), capture_output=True, check=True)
    return Image.open(io.BytesIO(p.stdout)).convert("RGBA")

def build(res):
    d = os.path.join(res, "drawable-nodpi")
    svg_png(EMPEROR, 384, "40 20 140 175").save(os.path.join(d, "aod_roman.png"))
    svg_png(MOSQUE, 384).save(os.path.join(d, "aod_islamic.png"))
    nef = Image.open(os.path.join(os.path.dirname(__file__), "photos", "nefertiti.png")).convert("RGBA")
    nef.thumbnail((384, 384), Image.LANCZOS)
    out = Image.new("RGBA", (384, 384), (0, 0, 0, 0))
    out.alpha_composite(nef, ((384 - nef.width) // 2, (384 - nef.height) // 2))
    out.save(os.path.join(d, "aod_egypt.png"))

if __name__ == "__main__":
    build(sys.argv[1])
