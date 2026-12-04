# Authentic redraws, after real ancient Egyptian art (hieroglyph forms from the Gardiner list,
# tomb-painting palette, Tutankhamun's jewelry). Overrides entries in glyphs.G by name.
import math
from glyphs import G, F

K  = "#1A120B"   # contour black
BL = "#1F4FA0"   # Egyptian blue / lapis
LB = "#4F86CF"   # light blue faience
GR = "#2F8A5E"   # malachite green
TQ = "#35C2B0"   # turquoise
RD = "#B23A26"   # red ochre / carnelian
YO = "#E2AE48"   # yellow ochre
WH = "#F3EAD3"   # linen white
PA = "#E6D2A0"   # papyrus
SK = "#A8502C"   # painted male skin
FS = "#D69A5E"   # painted female skin
BZ = "#2C2622"   # bronze-black

def o(w=3):
    return f'stroke="{K}" stroke-width="{w}" stroke-linejoin="round" stroke-linecap="round"'

def gold_edge(w=2.2):
    return f'stroke="url(#g)" stroke-width="{w}" stroke-linejoin="round"'

def inlaid_line(d, w=9, color=BL):
    """Gold-rimmed inlaid line, like cloisonné."""
    return (f'<path d="{d}" fill="none" stroke="url(#g)" stroke-width="{w + 5}" stroke-linecap="round" stroke-linejoin="round"/>'
            f'<path d="{d}" fill="none" stroke="{color}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"/>')

def star5(cx, cy, r, color=YO):
    # Hieroglyph N14: five arms with rounded joins
    pts = []
    for i in range(10):
        a = -math.pi / 2 + i * math.pi / 5
        rr = r if i % 2 == 0 else r * 0.32
        pts.append(f"{cx + rr*math.cos(a):.1f},{cy + rr*math.sin(a):.1f}")
    return f'<polygon points="{" ".join(pts)}" fill="{color}" stroke="{color}" stroke-width="1.5" stroke-linejoin="round"/>'

# ---------- Wedjat, the Eye of Horus (D10) -> Camera ----------
G["eye"] = (
    '<clipPath id="ew"><path d="M50 90 Q82 70 118 86 Q86 106 50 90 Z"/></clipPath>'
    f'<path d="M30 58 Q90 32 154 50 L152 62 Q94 46 34 70 Z" fill="{BL}" {gold_edge()}/>'
    f'<path d="M36 92 Q80 58 130 82 L160 82 L160 93 L128 93 Q86 120 36 92 Z" fill="{BL}" {gold_edge()}/>'
    f'<path d="M50 90 Q82 70 118 86 Q86 106 50 90 Z" fill="{WH}"/>'
    f'<circle cx="84" cy="86" r="14" fill="{K}" clip-path="url(#ew)"/>'
    f'<circle cx="80" cy="82" r="3" fill="{WH}" clip-path="url(#ew)"/>'
    f'<path d="M70 102 H84 L82 134 Q82 150 74 156 Q64 152 66 140 L74 130 Z" fill="{BL}" {gold_edge()}/>'
    + inlaid_line("M98 102 Q104 134 128 142 Q148 144 148 128 Q147 116 135 118 Q127 121 130 129", 8)
)

# ---------- Ankh (S34) ----------
G["ankh"] = (
    f'<path fill-rule="evenodd" d="M96 26 C120 26 126 50 118 66 C113 76 104 82 100 86 L92 86 C88 82 79 76 74 66 C66 50 72 26 96 26 Z '
    f'M96 38 C86 38 83 52 87 62 C89 68 93 73 96 76 C99 73 103 68 105 62 C109 52 106 38 96 38 Z" {F} stroke="{K}" stroke-width="2"/>'
    f'<path d="M52 84 L90 88 L102 88 L140 84 L140 102 L102 98 L90 98 L52 102 Z" {F} stroke="{K}" stroke-width="2"/>'
    f'<path d="M89 98 L103 98 L114 162 L78 162 Z" {F} stroke="{K}" stroke-width="2"/>'
    f'<path d="M93 104 L99 104 L105 154 L87 154 Z" fill="{BL}"/>'
    f'<path d="M60 90 L86 92 L86 95 L60 96 Z M106 92 L132 90 L132 96 L106 95 Z" fill="{BL}"/>'
)

# ---------- Djed pillar (R11) -> Settings ----------
G["settings"] = (
    f'<path d="M82 78 L110 78 L114 150 L78 150 Z" fill="{YO}" {o()}/>'
    + "".join(f'<path d="M80 {y} H112" stroke="{c}" stroke-width="6"/>' for y, c in ((96, BL), (106, RD), (116, BL), (126, GR), (136, RD)))
    + f'<path d="M70 150 H122 L126 162 H66 Z" fill="{BL}" {o()}/>'
    + "".join(f'<rect x="60" y="{y}" width="72" height="9" rx="2" fill="{c}" {o(2.4)}/>' for y, c in ((36, YO), (48, BL), (60, YO), (72, BL)))
    + f'<path d="M78 28 H114 L110 36 H82 Z" fill="{RD}" {o(2.4)}/>'
)

# ---------- Khepri: scarab rolling the sun -> Clock ----------
G["clock"] = (
    f'<circle cx="96" cy="38" r="17" fill="{RD}" {gold_edge(3)}/>'
    + inlaid_line("M86 66 L72 50 L76 40", 4, BL) + inlaid_line("M106 66 L120 50 L116 40", 4, BL)
    + inlaid_line("M70 100 L46 94 L38 110", 4, BL) + inlaid_line("M122 100 L146 94 L154 110", 4, BL)
    + inlaid_line("M74 128 L50 140 L46 158", 4, BL) + inlaid_line("M118 128 L142 140 L146 158", 4, BL)
    + f'<path d="M78 74 L82 62 L88 68 L96 58 L104 68 L110 62 L114 74 Z" fill="{BL}" {gold_edge()}/>'
    f'<path d="M68 98 Q68 74 96 74 Q124 74 124 98 Z" fill="{BL}" {gold_edge(2.6)}/>'
    f'<path d="M68 100 Q64 142 96 158 Q128 142 124 100 Z" fill="{BL}" {gold_edge(2.6)}/>'
    f'<path d="M96 100 V156" stroke="url(#g)" stroke-width="2.6"/>'
    f'<path d="M78 110 Q80 132 92 146 M114 110 Q112 132 100 146" stroke="{LB}" stroke-width="2" fill="none" opacity=".7"/>'
)

# ---------- Winged sun disk of Behdet -> Browser ----------
def _wing():
    feathers = "".join(f'<path d="M{x} {108 - (84-x)*0.12:.0f} L{x-4} {122 - (84-x)*0.05:.0f}" stroke="{K}" stroke-width="1.4"/>' for x in range(78, 34, -8))
    return (f'<path d="M84 86 Q56 70 20 78 L24 90 Q58 84 84 96 Z" fill="{BL}" {o(2)}/>'
            f'<path d="M84 96 Q58 84 24 90 L30 102 Q60 96 84 106 Z" fill="{RD}" {o(2)}/>'
            f'<path d="M84 106 Q60 96 30 102 L40 122 Q62 112 84 118 Z" fill="{GR}" {o(2)}/>' + feathers)
G["browser"] = (
    _wing() + f'<g transform="translate(192 0) scale(-1 1)">{_wing()}</g>'
    + f'<path d="M78 102 Q72 112 78 120 Q82 126 78 132" stroke="{YO}" stroke-width="5" fill="none" stroke-linecap="round"/>'
    f'<path d="M114 102 Q120 112 114 120 Q110 126 114 132" stroke="{YO}" stroke-width="5" fill="none" stroke-linecap="round"/>'
    f'<circle cx="96" cy="90" r="19" fill="{RD}" {gold_edge(3.2)}/>'
    f'<circle cx="90" cy="84" r="5" fill="#E46A4C" opacity=".7"/>'
)

# ---------- Man with hand to mouth (A2: "speak, call") -> Phone ----------
G["phone"] = (
    f'<path d="M78 148 L142 148 L146 160 L74 160 Z" fill="{SK}" {o()}/>'
    f'<path d="M134 150 L150 160 H134 Z" fill="{SK}" {o(2.4)}/>'
    f'<path d="M88 118 L120 118 L138 148 L74 150 Z" fill="{WH}" {o()}/>'
    f'<path d="M94 118 L98 148 M106 118 L114 148" stroke="{K}" stroke-width="1.2" opacity=".5"/>'
    f'<path d="M74 84 L124 82 L116 120 L90 120 Z" fill="{SK}" {o()}/>'
    f'<path d="M122 86 Q130 108 122 132 L130 134" fill="none" stroke="{K}" stroke-width="12" stroke-linecap="round" stroke-linejoin="round"/>'
    f'<path d="M122 86 Q130 108 122 132 L130 134" fill="none" stroke="{SK}" stroke-width="7" stroke-linecap="round" stroke-linejoin="round"/>'
    f'<path d="M76 88 L62 112 L74 70" fill="none" stroke="{K}" stroke-width="12" stroke-linecap="round" stroke-linejoin="round"/>'
    f'<path d="M76 88 L62 112 L74 70" fill="none" stroke="{SK}" stroke-width="7" stroke-linecap="round" stroke-linejoin="round"/>'
    f'<ellipse cx="76" cy="68" rx="6" ry="8" fill="{SK}" {o(2.2)}/>'
    f'<path d="M80 80 Q100 92 120 80 L118 88 Q100 98 82 88 Z" fill="{BL}" {o(1.8)}/>'
    f'<path d="M84 84 Q100 94 118 84" stroke="{RD}" stroke-width="1.8" fill="none"/>'
    f'<path d="M92 66 H104 V80 H92 Z" fill="{SK}" {o(2.4)}/>'
    f'<path d="M90 30 Q120 26 122 50 Q124 66 114 74 L96 74 Q86 56 90 30 Z" fill="{K}"/>'
    f'<path d="M92 36 L86 50 L80 58 L86 60 Q84 66 88 68 Q88 74 94 76 L104 76 L102 48 Z" fill="{SK}" {o(2.4)}/>'
    f'<path d="M88 50 Q93 47 98 50 Q93 53 88 50 Z" fill="{WH}" stroke="{K}" stroke-width="1.6"/><circle cx="92" cy="50" r="1.6" fill="{K}"/>'
    f'<path d="M98 50 L104 51" stroke="{K}" stroke-width="1.6"/>'
    f'<path d="M110 50 Q114 56 110 62" stroke="{YO}" stroke-width="3" fill="none"/>'
)

# ---------- Ba bird (human-headed soul bird) -> WhatsApp ----------
G["whatsapp"] = (
    f'<path d="M96 120 L92 154 M110 120 L114 154 M84 154 H96 M108 154 H122" stroke="{K}" stroke-width="4" stroke-linecap="round"/>'
    f'<path d="M140 108 L170 122 L164 132 L132 120 Z" fill="{BL}" {o(2.4)}/>'
    f'<path d="M74 78 Q118 70 146 106 Q120 130 86 120 Q68 106 74 78 Z" fill="{YO}" {o()}/>'
    f'<path d="M82 88 Q116 82 140 106 Q116 120 90 114 Z" fill="{GR}" {o(2)}/>'
    f'<path d="M92 96 Q114 92 132 106 M96 104 Q114 102 126 110" stroke="{BL}" stroke-width="4" fill="none"/>'
    f'<path d="M96 96 L98 104 M106 94 L108 103 M116 96 L117 105" stroke="{K}" stroke-width="1.3"/>'
    f'<path d="M60 36 Q84 26 96 44 L96 78 L72 74 Q60 62 60 36 Z" fill="{BL}" {o(2.4)}/>'
    + "".join(f'<path d="M{x} 40 L{x} 76" stroke="{K}" stroke-width="1.2" opacity=".55"/>' for x in (76, 82, 88))
    + f'<path d="M64 42 L56 56 L50 62 L56 64 Q54 70 59 71 Q60 77 66 78 L72 78 L72 46 Z" fill="{SK}" {o(2.4)}/>'
    f'<path d="M60 78 L58 92 L64 92 L66 78 Z" fill="{K}"/>'
    f'<path d="M58 54 Q62 51 66 54 Q62 57 58 54 Z" fill="{WH}" stroke="{K}" stroke-width="1.4"/><circle cx="61" cy="54" r="1.4" fill="{K}"/>'
    f'<path d="M64 32 Q76 26 90 32" stroke="url(#g)" stroke-width="4" fill="none" stroke-linecap="round"/>'
)

# ---------- Horus falcon with spread wings -> Telegram ----------
def _fwing():
    return (f'<path d="M88 70 Q52 54 18 66 Q22 92 44 116 Q66 104 88 100 Z" fill="{BL}" {gold_edge(2.6)}/>'
            f'<path d="M86 78 Q56 66 28 74 Q32 92 46 106 Q66 98 86 94 Z" fill="{TQ}" {gold_edge(1.8)}/>'
            f'<path d="M84 84 Q60 76 38 82 Q42 94 50 100 Q68 94 84 92 Z" fill="{RD}" {gold_edge(1.6)}/>'
            + "".join(f'<path d="M{x} {66 + (88-x)*0.05:.0f} L{x - 10} {104 - (88-x)*0.05:.0f}" stroke="url(#g)" stroke-width="1.2"/>' for x in range(80, 30, -10)))
G["telegram"] = (
    _fwing() + f'<g transform="translate(192 0) scale(-1 1)">{_fwing()}</g>'
    + f'<path d="M84 116 L108 116 L116 150 L76 150 Z" fill="{BL}" {gold_edge(2.6)}/>'
    + "".join(f'<path d="M{x} 118 L{x + (x-96)*0.25:.0f} 148" stroke="url(#g)" stroke-width="1.4"/>' for x in (88, 96, 104))
    + f'<path d="M82 62 Q96 54 110 62 L108 118 L84 118 Z" fill="{BL}" {gold_edge(2.6)}/>'
    + "".join(f'<path d="M{86 + (i % 3) * 8} {72 + (i // 3) * 12} q4 6 8 0" stroke="url(#g)" stroke-width="1.6" fill="none"/>' for i in range(12))
    + f'<path d="M84 64 Q84 40 100 36 Q114 38 116 50 L124 54 L114 58 Q112 66 104 68 Z" {F} stroke="{K}" stroke-width="1.6"/>'
    f'<circle cx="104" cy="48" r="3.4" fill="{K}"/><path d="M100 54 L98 64" stroke="{BL}" stroke-width="3" stroke-linecap="round"/>'
    f'<path d="M116 50 Q122 52 124 54" stroke="{K}" stroke-width="1.6" fill="none"/>'
    + "".join(f'<circle cx="{x}" cy="132" r="7" fill="none" stroke="url(#g)" stroke-width="4"/><path d="M{x-8} 140 H{x+8}" stroke="url(#g)" stroke-width="4" stroke-linecap="round"/>' for x in (64, 128))
)

# ---------- Anubis, opener of the ways -> Search ----------
G["search"] = (
    f'<path d="M102 24 L118 66 Q130 84 128 134 L94 134 Q94 110 86 100 L50 98 Q42 96 44 88 L52 84 Q70 80 82 72 L90 64 Z" fill="{BZ}" stroke="url(#g)" stroke-width="2.6"/>'
    f'<path d="M102 34 L112 62 L98 62 Z" fill="url(#g)" opacity=".9"/>'
    f'<path d="M80 82 Q88 76 96 80 Q88 85 80 82 Z" fill="url(#g)"/><circle cx="88" cy="81" r="1.8" fill="{K}"/>'
    f'<path d="M96 80 L104 82" stroke="url(#g)" stroke-width="1.8"/>'
    f'<path d="M50 92 Q66 96 82 92" stroke="url(#g)" stroke-width="1.8" fill="none"/>'
    f'<circle cx="47" cy="89" r="3" fill="{K}" stroke="url(#g)" stroke-width="1"/>'
    f'<path d="M92 122 Q110 132 130 122 L132 142 Q110 154 90 142 Z" fill="{BL}" {gold_edge(2.4)}/>'
    f'<path d="M92 130 Q110 140 131 130" stroke="{RD}" stroke-width="3" fill="none"/>'
    f'<path d="M92 137 Q110 147 131 137" stroke="url(#g)" stroke-width="2.4" fill="none"/>'
    f'<path d="M110 70 Q112 90 108 110" stroke="url(#g)" stroke-width="1.6" fill="none" opacity=".6"/>'
)

# ---------- Ibis of Thoth on a standard (G26) -> Claude ----------
G["ibis"] = (
    f'<path d="M50 140 H150" stroke="{K}" stroke-width="6" stroke-linecap="round"/>'
    f'<path d="M96 140 V164" stroke="{YO}" stroke-width="6"/><path d="M96 140 V164" stroke="{K}" stroke-width="1.5" opacity=".5"/>'
    f'<path d="M126 110 Q150 116 158 132 L132 124 Z" fill="{K}"/>'
    f'<path d="M90 120 L88 140 M104 122 L108 140" stroke="{K}" stroke-width="3.5" stroke-linecap="round"/>'
    f'<path d="M78 92 Q100 82 128 98 Q138 112 126 124 Q100 130 84 118 Q74 108 78 92 Z" fill="{WH}" {o()}/>'
    f'<path d="M96 96 Q114 98 126 114" stroke="{K}" stroke-width="1.4" fill="none" opacity=".5"/>'
    f'<path d="M84 98 Q72 78 78 58" stroke="{K}" stroke-width="9" fill="none" stroke-linecap="round"/>'
    f'<circle cx="80" cy="54" r="9" fill="{K}"/>'
    f'<path d="M74 54 Q52 62 42 92" stroke="{K}" stroke-width="5" fill="none" stroke-linecap="round"/>'
    f'<circle cx="82" cy="51" r="2.2" fill="url(#g)"/>'
    f'<path d="M70 44 Q80 36 92 44" stroke="url(#g)" stroke-width="3" fill="none" stroke-linecap="round"/>'
)

# ---------- Bastet, the Gayer-Anderson cat -> Gallery ----------
G["gallery"] = (
    f'<path d="M136 156 Q160 158 156 140 Q154 132 146 134" stroke="{BZ}" stroke-width="7" fill="none" stroke-linecap="round" stroke-opacity="1"/>'
    f'<path d="M136 156 Q160 158 156 140 Q154 132 146 134" stroke="url(#g)" stroke-width="1.6" fill="none" stroke-linecap="round"/>'
    f'<path d="M70 26 L78 50 Q66 56 64 68 Q62 80 72 86 L76 88 Q70 112 72 156 L140 156 Q148 128 136 106 Q124 88 102 84 L98 78 Q104 62 94 50 L94 26 L84 44 Z" fill="{BZ}" stroke="url(#g)" stroke-width="2.2"/>'
    f'<path d="M86 100 L88 156 M100 104 L100 156" stroke="url(#g)" stroke-width="1.4" opacity=".7"/>'
    f'<path d="M72 30 L78 46 L84 44 Z M92 32 L92 46 L88 44 Z" fill="{RD}" opacity=".5"/>'
    f'<path d="M70 62 Q76 58 82 62 Q76 66 70 62 Z" fill="url(#g)"/><path d="M75 59 V65" stroke="{K}" stroke-width="1.5"/>'
    f'<path d="M64 74 L60 78 L66 80" fill="none" stroke="url(#g)" stroke-width="1.4"/>'
    f'<path d="M74 88 Q88 96 100 86" stroke="url(#g)" stroke-width="4" fill="none"/>'
    f'<path d="M80 96 Q86 92 92 96 Q92 106 86 108 Q80 106 80 96 Z" fill="{BL}" stroke="url(#g)" stroke-width="1.8"/>'
    f'<circle cx="92" cy="52" r="3.5" fill="none" stroke="url(#g)" stroke-width="2"/>'
    f'<path d="M64 70 Q60 76 58 78" stroke="url(#g)" stroke-width="1.2" fill="none"/>'
    f'<path d="M110 120 Q126 112 134 124" stroke="url(#g)" stroke-width="1.4" fill="none" opacity=".6"/>'
)

# ---------- Bronze hand mirror with papyrus handle -> Instagram ----------
G["instagram"] = (
    f'<ellipse cx="96" cy="66" rx="40" ry="42" {F} stroke="{K}" stroke-width="2.4"/>'
    f'<ellipse cx="96" cy="66" rx="32" ry="34" fill="none" stroke="#FFF3C4" stroke-width="1.6" opacity=".6"/>'
    f'<path d="M74 52 Q82 38 96 36" stroke="#FFFBEA" stroke-width="5" fill="none" stroke-linecap="round" opacity=".7"/>'
    f'<path d="M80 108 L112 108 L100 122 L92 122 Z" fill="{GR}" {o(2.4)}/>'
    + "".join(f'<path d="M96 122 L{x} 108" stroke="{K}" stroke-width="1" opacity=".5"/>' for x in (86, 92, 100, 106))
    + f'<path d="M92 122 H100 L102 156 H90 Z" fill="{GR}" {o(2.4)}/>'
    f'<path d="M89 132 H103 M89 138 H103" stroke="url(#g)" stroke-width="2.4"/>'
    f'<path d="M86 156 H106 L110 164 H82 Z" {F} stroke="{K}" stroke-width="2"/>'
)

# ---------- Sealed papyrus roll (Y2) -> Mail ----------
G["mail"] = (
    f'<path d="M40 76 H152 Q160 92 152 108 H40 Q32 92 40 76 Z" fill="{PA}" {o()}/>'
    f'<ellipse cx="40" cy="92" rx="8" ry="16" fill="#CDB27A" {o(2.4)}/>'
    f'<ellipse cx="40" cy="92" rx="3" ry="7" fill="none" stroke="{K}" stroke-width="1.4"/>'
    + "".join(f'<path d="M{x} 80 V104" stroke="#B89B5E" stroke-width="1.2"/>' for x in range(56, 150, 10))
    + f'<path d="M88 74 L96 74 L96 110 L88 110 Z" fill="{RD}" {o(2)}/>'
    f'<path d="M92 110 L82 128 M92 110 L100 130" stroke="{RD}" stroke-width="4" stroke-linecap="round"/>'
    f'<ellipse cx="92" cy="122" rx="15" ry="11" fill="#7A3B1C" {o(2.4)}/>'
    f'<ellipse cx="92" cy="121" rx="10" ry="7" fill="none" stroke="#C47A44" stroke-width="1.6"/>'
    f'<path d="M86 121 Q92 115 98 121 Q92 125 86 121 Z" fill="#C47A44"/>'
)

# ---------- Hathor sistrum -> Spotify ----------
G["spotify"] = (
    f'<path d="M72 74 Q72 26 96 26 Q120 26 120 74" stroke="url(#g)" stroke-width="7" fill="none" stroke-linecap="round"/>'
    f'<path d="M72 74 Q72 26 96 26 Q120 26 120 74" stroke="{K}" stroke-width="1.4" fill="none"/>'
    + "".join(f'<path d="M64 {y} Q66 {y-4} 72 {y-2} H120 Q126 {y-4} 128 {y}" stroke="url(#g)" stroke-width="3" fill="none" stroke-linecap="round"/>' for y in (44, 56, 68))
    + "".join(f'<rect x="{x}" y="{y-3}" width="4" height="7" rx="1.5" fill="{RD}"/>' for y in (44, 56, 68) for x in (80, 108))
    + f'<path d="M70 78 Q66 92 72 104 Q80 114 96 114 Q112 114 120 104 Q126 92 122 78 Z" fill="{GR}" stroke="url(#g)" stroke-width="2.4"/>'
    f'<path d="M66 80 Q56 78 58 90 Q62 94 70 90 Z M126 80 Q136 78 134 90 Q130 94 122 90 Z" fill="{GR}" stroke="url(#g)" stroke-width="2"/>'
    f'<path d="M80 74 Q96 82 112 74 L114 82 Q96 88 78 82 Z" fill="{BL}" stroke="url(#g)" stroke-width="1.8"/>'
    f'<path d="M82 92 Q86 89 90 92 Q86 95 82 92 Z M102 92 Q106 89 110 92 Q106 95 102 92 Z" fill="{WH}" stroke="{K}" stroke-width="1.4"/>'
    f'<path d="M96 94 V102 M90 106 Q96 109 102 106" stroke="{K}" stroke-width="1.6" fill="none" stroke-linecap="round"/>'
    f'<path d="M90 114 H102 L104 162 H88 Z" {F} stroke="{K}" stroke-width="2"/>'
    f'<path d="M89 126 H103 M89 134 H103" stroke="{BL}" stroke-width="3"/>'
)

# ---------- Temple pylon gateway -> Bank ----------
G["bank"] = (
    f'<path d="M28 152 L40 60 L84 60 L88 152 Z" fill="{YO}" {o()}/>'
    f'<path d="M104 152 L108 60 L152 60 L164 152 Z" fill="{YO}" {o()}/>'
    f'<path d="M38 60 H86 M106 60 H154" stroke="{K}" stroke-width="5"/>'
    f'<path d="M84 90 H108 V152 H84 Z" fill="{K}"/>'
    f'<path d="M80 84 H112 V92 H80 Z" fill="{YO}" {o(2)}/>'
    f'<circle cx="96" cy="88" r="3" fill="{RD}"/><path d="M84 88 Q90 84 93 88 M99 88 Q102 84 108 88" stroke="{BL}" stroke-width="2" fill="none"/>'
    + "".join(f'<path d="M{x} 60 V26" stroke="{K}" stroke-width="3"/><path d="M{x} 26 L{x + 12} 30 L{x} 34 Z" fill="{RD}"/>' for x in (50, 70, 122, 142))
    + f'<path d="M48 82 H76 M46 100 H78 M44 118 H80 M114 82 H144 M114 100 H146 M112 118 H148" stroke="{BL}" stroke-width="3" opacity=".8"/>'
    f'<path d="M24 152 H168" stroke="{K}" stroke-width="5" stroke-linecap="round"/>'
)

# ---------- Offering table -> Play Store ----------
G["store"] = (
    f'<path d="M40 112 H152 L148 122 H44 Z" fill="{YO}" {o()}/>'
    f'<path d="M86 122 H106 L110 156 H82 Z" fill="{YO}" {o()}/>'
    f'<path d="M72 156 H120" stroke="{K}" stroke-width="5" stroke-linecap="round"/>'
    f'<path d="M52 112 Q50 80 64 76 Q76 80 74 112 Z" fill="#C4823A" {o(2.4)}/>'
    f'<path d="M78 112 Q78 70 96 64 Q114 70 114 112 Z" fill="#D9A050" {o(2.4)}/>'
    f'<path d="M84 96 Q96 90 108 96" stroke="{K}" stroke-width="1.4" fill="none" opacity=".5"/>'
    f'<path d="M118 112 Q114 96 124 88 L128 78 H136 L138 88 Q148 96 142 112 Z" fill="{RD}" {o(2.4)}/>'
    f'<path d="M126 78 H138" stroke="{K}" stroke-width="3"/>'
    f'<path d="M60 76 Q52 54 40 46 M60 76 Q64 56 58 40" stroke="{GR}" stroke-width="3" fill="none"/>'
    f'<path d="M40 46 L32 34 L44 38 L48 30 L50 42 Z" fill="{BL}" {o(1.6)}/>'
    f'<path d="M58 40 L54 26 L62 32 L66 24 L66 38 Z" fill="{WH}" {o(1.6)}/>'
)

# ---------- The Aten with hand-tipped rays (Amarna) -> Weather ----------
def _ray(a):
    x1, y1 = 96 + 30*math.cos(a), 58 + 30*math.sin(a)
    x2, y2 = 96 + 96*math.cos(a), 58 + 96*math.sin(a)
    hx, hy = 96 + 100*math.cos(a), 58 + 100*math.sin(a)
    return (f'<path d="M{x1:.1f} {y1:.1f} L{x2:.1f} {y2:.1f}" stroke="url(#g)" stroke-width="3" stroke-linecap="round"/>'
            f'<ellipse cx="{hx:.1f}" cy="{hy:.1f}" rx="3.6" ry="6" transform="rotate({math.degrees(a)-90:.0f} {hx:.1f} {hy:.1f})" fill="{SK}" stroke="{K}" stroke-width="1"/>')
G["weather"] = (
    "".join(_ray(math.radians(d)) for d in (55, 70, 85, 100, 115, 130))
    + f'<path d="M64 52 Q96 24 128 52" stroke="{K}" stroke-width="0"/>'
    f'<circle cx="96" cy="58" r="30" fill="{RD}" {gold_edge(4)}/>'
    f'<circle cx="86" cy="48" r="9" fill="#E46A4C" opacity=".6"/>'
    f'<path d="M96 28 Q88 20 92 14 Q100 16 100 24 Z" fill="{YO}" {o(1.6)}/>'
    f'<path d="M58 152 L50 140 L58 140 Z" fill="none"/>'
    + f'<g transform="translate(124 136) scale(.32)">'
      f'<ellipse cx="0" cy="-30" rx="17" ry="22" fill="none" stroke="url(#g)" stroke-width="10"/>'
      f'<path d="M-34 0 H34 M0 -8 V48" stroke="url(#g)" stroke-width="12" stroke-linecap="round"/></g>'
)

# ---------- Heart (F34, the ib) -> Fitness ----------
G["fitness"] = (
    f'<path d="M70 52 Q64 40 76 38 L116 38 Q128 40 122 52 Q144 70 140 110 Q134 150 96 158 Q58 150 52 110 Q48 70 70 52 Z" fill="{RD}" {o()}/>'
    f'<path d="M70 52 Q96 60 122 52" stroke="{K}" stroke-width="3" fill="none"/>'
    f'<path d="M60 68 Q48 64 46 78 Q48 88 58 86 M132 68 Q144 64 146 78 Q144 88 134 86" stroke="{K}" stroke-width="7" fill="none" stroke-linecap="round"/>'
    f'<path d="M60 68 Q48 64 46 78 Q48 88 58 86 M132 68 Q144 64 146 78 Q144 88 134 86" stroke="{YO}" stroke-width="3.5" fill="none" stroke-linecap="round"/>'
    f'<path d="M78 76 Q74 110 92 140" stroke="#E46A4C" stroke-width="6" fill="none" stroke-linecap="round" opacity=".7"/>'
    f'<path d="M64 104 H82 L88 92 L98 122 L104 104 H128" stroke="url(#g)" stroke-width="4" fill="none" stroke-linecap="round" stroke-linejoin="round"/>'
)

# ---------- Stela of Egyptian numerals -> Calculator ----------
def _heel(x, y):   # 10
    return f'<path d="M{x} {y} V{y-14} Q{x} {y-22} {x+7} {y-22} Q{x+14} {y-22} {x+14} {y-14} V{y}" stroke="{K}" stroke-width="3.6" fill="none" stroke-linecap="round"/>'
def _coil(x, y):   # 100
    return f'<path d="M{x} {y} Q{x} {y-22} {x+10} {y-22} Q{x+18} {y-20} {x+16} {y-12} Q{x+12} {y-6} {x+8} {y-12} Q{x+8} {y-16} {x+12} {y-15}" stroke="{K}" stroke-width="3.2" fill="none" stroke-linecap="round"/>'
def _lotus(x, y):  # 1000
    return (f'<path d="M{x} {y} V{y-16}" stroke="{K}" stroke-width="3" stroke-linecap="round"/>'
            f'<path d="M{x-7} {y-18} Q{x} {y-30} {x+7} {y-18} Q{x} {y-14} {x-7} {y-18} Z" fill="{GR}" stroke="{K}" stroke-width="1.6"/>'
            f'<path d="M{x} {y-10} Q{x+8} {y-10} {x+8} {y-4}" stroke="{K}" stroke-width="2" fill="none"/>')
G["calculator"] = (
    f'<path d="M44 160 V54 Q44 28 96 28 Q148 28 148 54 V160 Z" fill="{PA}" {o()}/>'
    f'<path d="M50 52 H142" stroke="{K}" stroke-width="2"/>'
    f'<path d="M60 44 Q72 36 84 42 M108 42 Q120 36 132 44" stroke="{BL}" stroke-width="3" fill="none"/><circle cx="96" cy="42" r="5" fill="{RD}"/>'
    + _lotus(64, 88) + _coil(80, 88) + _heel(104, 88) + _heel(122, 88)
    + "".join(f'<path d="M{x} 102 V118" stroke="{K}" stroke-width="3.6" stroke-linecap="round"/>' for x in (64, 74, 84))
    + f'<path d="M100 110 H116 M108 102 V118" stroke="{RD}" stroke-width="3.6" stroke-linecap="round"/>'
    + _heel(122, 120)
    + f'<path d="M60 138 H132" stroke="{K}" stroke-width="1.6"/>'
    + _coil(64, 156) + _heel(86, 156) + "".join(f'<path d="M{x} 142 V156" stroke="{K}" stroke-width="3.6" stroke-linecap="round"/>' for x in (108, 118, 128))
)

# ---------- Star ceiling of a tomb -> Calendar ----------
G["calendar"] = (
    f'<path d="M42 160 V58 Q42 30 96 30 Q150 30 150 58 V160 Z" fill="{BL}" stroke="url(#g)" stroke-width="4"/>'
    f'<path d="M50 54 H142" stroke="url(#g)" stroke-width="3"/>'
    + f'<path d="M66 46 Q78 38 90 44 M102 44 Q114 38 126 46" stroke="url(#g)" stroke-width="2.4" fill="none"/><circle cx="96" cy="44" r="4.5" fill="{RD}"/>'
    + "".join(star5(64 + c*32, 76 + r*28, 10) for r in range(3) for c in range(3) if (r, c) != (1, 1))
    + star5(96, 104, 12, RD)
)

G["star"] = star5(96, 98, 62, YO) + f'<circle cx="96" cy="98" r="7" fill="{RD}"/>'

# ---------- Crook and flail of Tutankhamun -> X ----------
G["x"] = (
    f'<path d="M64 158 L120 54 Q128 38 116 32 Q104 28 100 42" fill="none" stroke="{K}" stroke-width="13" stroke-linecap="round"/>'
    f'<path d="M64 158 L120 54 Q128 38 116 32 Q104 28 100 42" fill="none" stroke="url(#g)" stroke-width="9" stroke-linecap="round"/>'
    + "".join(f'<path d="M{64 + t*56:.1f} {158 - t*104:.1f} l{3.6:.1f} {1.9:.1f}" stroke="{BL}" stroke-width="5" transform="translate(-1.8 -1)"/>' for t in [i/9 for i in range(1, 9)])
    + f'<path d="M134 158 L76 60" fill="none" stroke="{K}" stroke-width="13" stroke-linecap="round"/>'
    f'<path d="M134 158 L76 60" fill="none" stroke="url(#g)" stroke-width="9" stroke-linecap="round"/>'
    + "".join(f'<path d="M{134 - t*58:.1f} {158 - t*98:.1f} l{-3.6:.1f} {2.1:.1f}" stroke="{BL}" stroke-width="5" transform="translate(1.8 -1)"/>' for t in [i/8 for i in range(1, 8)])
    + "".join(f'<path d="M76 60 Q{60 - i*4} {64 + i*6} {50 - i*5} {84 + i*8}" stroke="{K}" stroke-width="6" fill="none" stroke-linecap="round"/>'
              f'<path d="M76 60 Q{60 - i*4} {64 + i*6} {50 - i*5} {84 + i*8}" stroke="{c}" stroke-width="3.4" fill="none" stroke-linecap="round" stroke-dasharray="4 3"/>'
              for i, c in enumerate((RD, TQ, YO)))
)

# ---------- Feather of Ma'at -> Facebook ----------
G["facebook"] = (
    f'<path d="M100 160 L100 52 Q100 30 114 26 Q132 30 128 50 Q124 62 112 58 Q118 50 112 44 Q106 46 108 58 L110 160 Z" fill="none"/>'
    f'<path d="M104 160 Q90 120 92 74 Q94 40 116 26 Q134 36 128 56 Q124 66 116 62 Q120 52 114 48 Q106 54 108 82 Q110 124 104 160 Z" fill="{WH}" {o()}/>'
    f'<path d="M104 160 Q98 110 104 62" stroke="{K}" stroke-width="2.4" fill="none"/>'
    + "".join(f'<path d="M{101 + i*0.2:.1f} {80 + i*14} L{93} {90 + i*14}" stroke="{BL}" stroke-width="2.6" stroke-linecap="round"/>' for i in range(5))
    + f'<path d="M94 80 Q92 110 98 140" stroke="{BL}" stroke-width="5" fill="none" opacity=".35"/>'
    f'<path d="M96 162 H114" stroke="url(#g)" stroke-width="5" stroke-linecap="round"/>'
)

# ---------- Royal cartouche of Tutankhamun (Nebkheperure) -> Messages ----------
G["messages"] = (
    f'<rect x="58" y="22" width="76" height="132" rx="38" fill="{PA}" {o(3)}/>'
    f'<rect x="58" y="22" width="76" height="132" rx="38" fill="none" stroke="url(#g)" stroke-width="5" transform="translate(0 0)" opacity=".0"/>'
    f'<path d="M58 160 H134" stroke="{K}" stroke-width="5" stroke-linecap="round"/>'
    f'<path d="M62 160 V154 M130 160 V154" stroke="{K}" stroke-width="3"/>'
    f'<circle cx="96" cy="44" r="10" fill="{RD}" {o(2.2)}/>'
    f'<path d="M84 72 L88 64 L96 60 L104 64 L108 72 Q110 92 96 98 Q82 92 84 72 Z" fill="{BL}" {o(2.2)}/>'
    f'<path d="M96 66 V96" stroke="{K}" stroke-width="1.4"/>'
    f'<path d="M84 74 L74 70 M108 74 L118 70 M84 86 L74 92 M108 86 L118 92" stroke="{K}" stroke-width="2.4" stroke-linecap="round"/>'
    + "".join(f'<path d="M{x} 106 V120" stroke="{K}" stroke-width="3.6" stroke-linecap="round"/>' for x in (86, 96, 106))
    + f'<path d="M76 128 H116 Q114 142 96 144 Q78 142 76 128 Z" fill="{GR}" {o(2.2)}/>'
)

# ---------- Painted chest of Tutankhamun -> Files ----------
G["files"] = (
    f'<path d="M40 70 L96 48 L152 70 Z" fill="{RD}" {o()}/>'
    f'<path d="M40 70 H152 V136 H40 Z" fill="{YO}" {o()}/>'
    f'<path d="M48 78 H144 V128 H48 Z" fill="{WH}" {o(2)}/>'
    f'<path d="M48 78 H144 M48 128 H144" stroke="{BL}" stroke-width="4"/>'
    + "".join(f'<rect x="{x}" y="84" width="10" height="38" fill="{c}" {o(1.4)}/>' for x, c in ((56, BL), (72, RD), (110, RD), (126, BL)))
    + f'<g transform="translate(96 108) scale(.34)"><ellipse cx="0" cy="-30" rx="17" ry="22" fill="none" stroke="url(#g)" stroke-width="10"/><path d="M-34 0 H34 M0 -8 V48" stroke="url(#g)" stroke-width="12" stroke-linecap="round"/></g>'
    f'<path d="M44 136 V156 H56 V136 M136 136 V156 H148 V136" fill="{YO}" {o()}/>'
    f'<circle cx="96" cy="62" r="4" fill="url(#g)"/>'
)

# ---------- Canopic jar with Imsety head -> Drive ----------
G["drive"] = (
    f'<path d="M64 92 Q56 132 72 160 H120 Q136 132 128 92 Z" fill="#EFE6D2" {o()}/>'
    + "".join(f'<path d="M{x} 104 V146" stroke="{BL}" stroke-width="2.6" stroke-linecap="round"/>' for x in (84, 96, 108))
    + f'<path d="M80 104 H112 M80 146 H112" stroke="{BL}" stroke-width="2.6"/>'
    f'<path d="M60 92 H132" stroke="{K}" stroke-width="5" stroke-linecap="round"/>'
    f'<path d="M68 92 L72 50 Q96 26 120 50 L124 92 Z" fill="{BL}" {o(2.4)}/>'
    + "".join(f'<path d="M66 {y} H126" stroke="url(#g)" stroke-width="2.6"/>' for y in (58, 68, 78, 88))
    + f'<path d="M80 52 Q78 78 88 88 Q96 92 104 88 Q114 78 112 52 Q96 44 80 52 Z" fill="#EFE6D2" {o(2)}/>'
    f'<path d="M84 64 Q88 61 92 64 Q88 67 84 64 Z M100 64 Q104 61 108 64 Q104 67 100 64 Z" fill="{WH}" stroke="{K}" stroke-width="1.6"/>'
    f'<circle cx="88" cy="64" r="1.5" fill="{K}"/><circle cx="104" cy="64" r="1.5" fill="{K}"/>'
    f'<path d="M80 58 Q86 54 92 58 M100 58 Q106 54 112 58" stroke="{K}" stroke-width="1.8" fill="none"/>'
    f'<path d="M96 66 V76 M92 82 Q96 84 100 82" stroke="{K}" stroke-width="1.6" fill="none"/>'
)

# ---------- Nefertiti recoloured with painted skin ----------
G["nefertiti"] = G["nefertiti"].replace('fill="url(#gl)" stroke="#8A5A12"', f'fill="{FS}" stroke="{K}"')
G["sphinx"] = G["sphinx"].replace('fill="url(#gl)"', f'fill="{YO}"')
