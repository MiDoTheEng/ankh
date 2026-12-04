"""Emblem sets for other civilisations, one per kind of app ("concept").
Each emblem is a 192x192 SVG body in that civilisation's own colours with a dark outline,
finished like the hieroglyphs (one rim + shadow) by build_civs()."""
import math, os, subprocess, sys, io
from PIL import Image

K = "#1F150C"
def o(w=4):
    return f'stroke="{K}" stroke-width="{w}" stroke-linejoin="round" stroke-linecap="round"'

def star(cx, cy, r1, r2, n, rot=-90):
    pts = []
    for i in range(2 * n):
        a = math.radians(rot + i * 180 / n)
        r = r1 if i % 2 == 0 else r2
        pts.append(f"{cx + r*math.cos(a):.1f},{cy + r*math.sin(a):.1f}")
    return " ".join(pts)

def khatam(cx, cy, r, fill, inner=None):
    """8-point Islamic star (two overlapping squares)."""
    sq = lambda rot: " ".join(f"{cx + r*math.cos(math.radians(rot + 90*i)):.1f},{cy + r*math.sin(math.radians(rot + 90*i)):.1f}" for i in range(4))
    s = (f'<polygon points="{sq(0)}" fill="{fill}" {o()}/><polygon points="{sq(45)}" fill="{fill}" {o()}/>'
         f'<polygon points="{sq(0)}" fill="{fill}"/>')
    if inner:
        s += f'<circle cx="{cx}" cy="{cy}" r="{r*0.42:.1f}" fill="{inner}" {o(3)}/>'
    return s

# ====================================================================== ROME
PU, MA, GO, TE, BR, OL, IR = "#6A2C70", "#F1EBDD", "#E3B043", "#B8502E", "#9A6B2F", "#6F7F3A", "#8A8A96"

def laurel(cx, cy, r, a0, a1, side=1, col=OL):
    out = [f'<path d="M{cx + r*math.cos(math.radians(a0)):.1f} {cy + r*math.sin(math.radians(a0)):.1f} A{r} {r} 0 0 {1 if side > 0 else 0} {cx + r*math.cos(math.radians(a1)):.1f} {cy + r*math.sin(math.radians(a1)):.1f}" fill="none" {o(4)}/>']
    steps = 7
    for i in range(steps):
        a = math.radians(a0 + (a1 - a0) * (i + 0.5) / steps)
        x, y = cx + r*math.cos(a), cy + r*math.sin(a)
        rot = math.degrees(a) + (60 if side > 0 else -60)
        out.append(f'<ellipse cx="{x:.1f}" cy="{y:.1f}" rx="11" ry="5" transform="rotate({rot:.0f} {x:.1f} {y:.1f})" fill="{col}" {o(2.5)}/>')
    return "".join(out)

ROMAN = {
 "call": (  # cornu horn
    f'<path d="M40 150 Q30 60 110 40 Q160 34 160 80 Q160 120 120 120" fill="none" stroke="{K}" stroke-width="20" stroke-linecap="round"/>'
    f'<path d="M40 150 Q30 60 110 40 Q160 34 160 80 Q160 120 120 120" fill="none" stroke="{GO}" stroke-width="13" stroke-linecap="round"/>'
    f'<path d="M108 108 L136 134 L120 140 L102 120 Z" fill="{GO}" {o()}/>'
    f'<path d="M30 140 L52 170 L60 150 Z" fill="{GO}" {o()}/>'
    f'<path d="M60 60 L100 110" stroke="{BR}" stroke-width="6" stroke-linecap="round"/>'),
 "chat": (  # wax tablet + stylus
    f'<rect x="36" y="40" width="112" height="120" rx="8" fill="{BR}" {o()}/>'
    f'<rect x="48" y="52" width="88" height="96" rx="4" fill="#3A2A1A" {o(3)}/>'
    + "".join(f'<path d="M58 {y} H{126 - (i % 2) * 22}" stroke="{GO}" stroke-width="4" stroke-linecap="round"/>' for i, y in enumerate((72, 90, 108, 126)))
    + f'<path d="M150 30 L104 150" stroke="{K}" stroke-width="10" stroke-linecap="round"/><path d="M150 30 L104 150" stroke="{IR}" stroke-width="5" stroke-linecap="round"/>'),
 "camera": (  # mosaic portrait frame
    f'<rect x="34" y="34" width="124" height="124" rx="6" fill="{MA}" {o()}/>'
    + "".join(f'<rect x="{40 + c*16}" y="{40 + r*16}" width="13" height="13" fill="{[TE, GO, PU, OL, MA][(r*3 + c*2) % 5] if (r in (0, 6) or c in (0, 6)) else MA}" stroke="#B9AE98" stroke-width="1"/>' for r in range(7) for c in range(7))
    + f'<circle cx="96" cy="96" r="26" fill="{TE}" {o(3)}/><circle cx="96" cy="96" r="11" fill="{K}"/><circle cx="91" cy="90" r="4" fill="{MA}"/>'),
 "settings": (  # Corinthian column
    f'<path d="M56 40 H136 L130 54 H62 Z" fill="{MA}" {o()}/>'
    f'<path d="M62 54 Q70 70 78 58 Q86 72 96 58 Q106 72 114 58 Q122 70 130 54" fill="{OL}" {o(3)}/>'
    f'<rect x="70" y="62" width="52" height="88" fill="{MA}" {o()}/>'
    + "".join(f'<path d="M{x} 66 V146" stroke="#BDB3A0" stroke-width="3"/>' for x in (80, 90, 102, 112))
    + f'<path d="M58 150 H134 L140 164 H52 Z" fill="{MA}" {o()}/>'),
 "clock": (  # sundial
    f'<path d="M36 120 A60 60 0 0 1 156 120 Z" fill="{MA}" {o()}/>'
    + "".join(f'<path d="M96 120 L{96 + 54*math.cos(math.radians(a)):.1f} {120 - 54*math.sin(math.radians(a)):.1f}" stroke="{BR}" stroke-width="2.5"/>' for a in range(15, 180, 22))
    + f'<path d="M96 120 L130 70" stroke="{K}" stroke-width="7" stroke-linecap="round"/>'
    f'<path d="M96 120 L130 70" stroke="{GO}" stroke-width="3" stroke-linecap="round"/>'
    f'<rect x="54" y="120" width="84" height="24" fill="{MA}" {o()}/><rect x="44" y="144" width="104" height="14" fill="{MA}" {o()}/>'),
 "calendar": (  # stone tablet with numerals
    f'<rect x="40" y="36" width="112" height="124" rx="6" fill="{MA}" {o()}/>'
    f'<rect x="40" y="36" width="112" height="28" fill="{PU}" {o()}/>'
    f'<text x="96" y="58" text-anchor="middle" font-family="DejaVu Serif" font-weight="bold" font-size="18" fill="{GO}">KAL</text>'
    f'<text x="96" y="126" text-anchor="middle" font-family="DejaVu Serif" font-weight="bold" font-size="52" fill="{K}">XII</text>'),
 "calc": (  # Roman hand abacus
    f'<rect x="38" y="38" width="116" height="118" rx="8" fill="{BR}" {o()}/>'
    + "".join(f'<path d="M{x} 50 V82 M{x} 96 V146" stroke="{K}" stroke-width="5"/>' for x in (58, 78, 98, 118, 138))
    + f'<path d="M44 89 H148" stroke="{K}" stroke-width="4"/>'
    + "".join(f'<circle cx="{x}" cy="{y}" r="7" fill="{GO}" {o(2.5)}/>' for x, y in ((58, 60), (78, 72), (98, 60), (118, 72), (138, 60), (58, 110), (58, 124), (78, 110), (98, 136), (118, 110), (118, 124), (138, 136))) ),
 "scroll": (
    f'<rect x="56" y="44" width="80" height="104" fill="{MA}" {o()}/>'
    f'<rect x="44" y="34" width="18" height="124" rx="9" fill="{BR}" {o()}/><rect x="130" y="34" width="18" height="124" rx="9" fill="{BR}" {o()}/>'
    + "".join(f'<path d="M70 {y} H122" stroke="#8A7E6A" stroke-width="3.5" stroke-linecap="round"/>' for y in (64, 80, 96, 112, 128))),
 "mail": (  # folded tablet with seal
    f'<path d="M34 62 H158 V140 H34 Z" fill="{MA}" {o()}/>'
    f'<path d="M34 62 L96 108 L158 62" fill="none" {o()}/>'
    f'<circle cx="96" cy="112" r="16" fill="{TE}" {o(3)}/><text x="96" y="118" text-anchor="middle" font-family="DejaVu Serif" font-weight="bold" font-size="14" fill="{MA}">R</text>'),
 "weather": (  # Sol
    f'<polygon points="{star(96, 96, 70, 38, 12)}" fill="{GO}" {o(3)}/>'
    f'<circle cx="96" cy="96" r="36" fill="{GO}" {o()}/>'
    f'<path d="M82 90 Q86 86 90 90 M102 90 Q106 86 110 90 M86 108 Q96 116 106 108" fill="none" {o(3.5)}/>'),
 "world": (  # orbis with laurel
    laurel(96, 100, 62, 110, 250, -1) + laurel(96, 100, 62, 70, -70, 1)
    + f'<circle cx="96" cy="96" r="40" fill="#3E6FB0" {o()}/>'
    f'<path d="M66 82 Q80 72 92 84 Q100 92 88 100 Q76 106 70 98 Z M104 74 Q124 72 128 92 Q130 110 114 116 Q104 104 110 94 Q102 86 104 74 Z" fill="{OL}" {o(2.5)}/>'),
 "travel": (  # galley
    f'<path d="M30 116 H162 Q150 150 110 152 H70 Q40 150 30 116 Z" fill="{BR}" {o()}/>'
    + "".join(f'<path d="M{x} 136 L{x - 10} 162" stroke="{K}" stroke-width="3.5"/>' for x in (60, 80, 100, 120, 140))
    + f'<path d="M96 116 V36" stroke="{K}" stroke-width="6"/>'
    f'<path d="M60 44 H132 Q128 84 96 104 Q64 84 60 44 Z" fill="{PU}" {o()}/>'
    f'<text x="96" y="78" text-anchor="middle" font-family="DejaVu Serif" font-weight="bold" font-size="17" fill="{GO}">SPQR</text>'),
 "watch": (  # Colosseum
    f'<path d="M28 150 V74 Q96 44 164 74 V150 Z" fill="{MA}" {o()}/>'
    + "".join(f'<path d="M{x} {y + 22} V{y + 8} A8 8 0 0 1 {x + 16} {y + 8} V{y + 22} Z" fill="#5A4A3A" stroke="{K}" stroke-width="2"/>' for y in (78, 104, 128) for x in range(38, 150, 22))
    + f'<path d="M28 100 Q96 74 164 100 M28 126 Q96 104 164 126" fill="none" stroke="{K}" stroke-width="2.5"/>'),
 "music": (  # lyre
    f'<path d="M56 150 Q30 90 60 40 Q74 34 76 52 Q60 90 82 130 Z M136 150 Q162 90 132 40 Q118 34 116 52 Q132 90 110 130 Z" fill="{GO}" {o()}/>'
    f'<path d="M64 56 H128" stroke="{K}" stroke-width="7" stroke-linecap="round"/>'
    + "".join(f'<path d="M{x} 58 V138" stroke="{BR}" stroke-width="2.4"/>' for x in (84, 92, 100, 108))
    + f'<path d="M60 136 H132 Q132 156 96 158 Q60 156 60 136 Z" fill="{BR}" {o()}/>'),
 "shop": (  # balance scale
    f'<path d="M96 40 V150 M66 154 H126" stroke="{K}" stroke-width="7" stroke-linecap="round"/>'
    f'<path d="M96 40 V150" stroke="{BR}" stroke-width="3"/>'
    f'<path d="M44 62 H148" stroke="{K}" stroke-width="6" stroke-linecap="round"/>'
    f'<path d="M50 62 L36 104 M50 62 L64 104 M142 62 L128 104 M142 62 L156 104" stroke="{K}" stroke-width="2.5"/>'
    f'<path d="M30 104 H70 Q66 124 50 124 Q34 124 30 104 Z M122 104 H162 Q158 124 142 124 Q126 124 122 104 Z" fill="{GO}" {o()}/>'
    f'<circle cx="96" cy="38" r="8" fill="{GO}" {o(3)}/>'),
 "food": (  # amphora
    f'<path d="M78 40 H114 L110 58 Q148 70 140 112 Q130 150 96 170 Q62 150 52 112 Q44 70 82 58 Z" fill="{TE}" {o()}/>'
    f'<path d="M82 60 Q58 56 60 82 M110 60 Q134 56 132 82" fill="none" {o(5)}/>'
    f'<path d="M60 100 Q96 112 132 100" fill="none" stroke="{K}" stroke-width="3"/>'
    f'<path d="M66 116 Q96 128 126 116" fill="none" stroke="{GO}" stroke-width="4"/>'),
 "money": (  # denarius
    f'<circle cx="96" cy="96" r="64" fill="#C9CCD4" {o()}/><circle cx="96" cy="96" r="54" fill="none" stroke="#8A8E98" stroke-width="3" stroke-dasharray="3 5"/>'
    f'<path d="M78 136 Q70 120 76 104 L70 96 L78 92 Q74 70 96 60 Q120 58 124 82 Q128 104 114 120 L114 136 Z" fill="#A7ABB5" {o(3.5)}/>'
    + laurel(98, 74, 22, 200, 340, 1, OL)),
 "gov": (  # fasces
    f'<rect x="72" y="44" width="48" height="116" rx="10" fill="{BR}" {o()}/>'
    + "".join(f'<path d="M{x} 48 V156" stroke="{K}" stroke-width="2"/>' for x in (82, 92, 100, 110))
    + "".join(f'<path d="M70 {y} H122" stroke="{TE}" stroke-width="7"/>' for y in (66, 102, 138))
    + f'<path d="M118 60 L150 40 Q164 56 152 76 L122 74 Z" fill="{IR}" {o()}/>'),
 "health": (  # rod of Asclepius
    f'<path d="M96 30 V166" stroke="{K}" stroke-width="12" stroke-linecap="round"/><path d="M96 30 V166" stroke="{BR}" stroke-width="7" stroke-linecap="round"/>'
    f'<path d="M96 150 Q60 136 96 120 Q132 104 96 88 Q60 72 96 58 Q110 50 116 44" fill="none" stroke="{K}" stroke-width="13" stroke-linecap="round"/>'
    f'<path d="M96 150 Q60 136 96 120 Q132 104 96 88 Q60 72 96 58 Q110 50 116 44" fill="none" stroke="{OL}" stroke-width="7" stroke-linecap="round"/>'
    f'<circle cx="118" cy="42" r="8" fill="{OL}" {o(3)}/>'),
 "games": (  # tali dice
    f'<path d="M46 76 L96 52 L146 76 L96 100 Z" fill="{MA}" {o()}/><path d="M46 76 V130 L96 156 V100 Z" fill="#D9D0BC" {o()}/><path d="M146 76 V130 L96 156 V100 Z" fill="#C2B8A2" {o()}/>'
    + "".join(f'<circle cx="{x}" cy="{y}" r="5" fill="{K}"/>' for x, y in ((96, 76), (70, 110), (70, 126), (122, 104), (122, 128), (110, 116)))),
 "person": (  # centurion helmet
    f'<path d="M48 120 Q44 56 96 48 Q148 56 144 120 L132 120 L130 98 Q96 84 62 98 L60 120 Z" fill="{IR}" {o()}/>'
    f'<path d="M58 60 Q96 0 134 60 Q96 40 58 60 Z" fill="{TE}" {o()}/>'
    + "".join(f'<path d="M{x} {54 - abs(x - 96)*0.5:.0f} L{x} {40 - abs(x-96)*0.3:.0f}" stroke="{K}" stroke-width="1.5"/>' for x in range(66, 128, 8))
    + f'<path d="M60 120 V150 L80 140 V110 M132 120 V150 L112 140 V110" fill="{IR}" {o()}/>'
    f'<path d="M62 98 Q96 84 130 98" fill="none" stroke="{GO}" stroke-width="4"/>'),
 "wisdom": (  # owl of Minerva
    f'<path d="M60 150 Q46 100 62 64 L56 40 L76 56 Q96 50 116 56 L136 40 L130 64 Q146 100 132 150 Z" fill="{BR}" {o()}/>'
    f'<circle cx="80" cy="82" r="15" fill="{MA}" {o(3)}/><circle cx="112" cy="82" r="15" fill="{MA}" {o(3)}/>'
    f'<circle cx="80" cy="82" r="7" fill="{K}"/><circle cx="112" cy="82" r="7" fill="{K}"/>'
    f'<path d="M90 98 L96 110 L102 98 Z" fill="{GO}" {o(2.5)}/>'
    + "".join(f'<path d="M{x} {y} q6 6 12 0" fill="none" stroke="{K}" stroke-width="2.4"/>' for x in (74, 90, 106) for y in (122, 136))),
 "social": laurel(96, 96, 58, 100, 260, -1) + laurel(96, 96, 58, 80, -80, 1)
    + f'<path d="M80 160 Q96 150 112 160" fill="none" stroke="{TE}" stroke-width="6" stroke-linecap="round"/>',
}

# ====================================================================== ISLAMIC
CO, TQ, EM, CR, GD, WH, DL = "#1F4FA8", "#2BB3B0", "#1E8C5A", "#B3263A", "#E2B24C", "#F6F1E4", "#163A7A"

ISLAMIC = {
 "call": (  # minaret
    f'<rect x="80" y="70" width="32" height="90" fill="{WH}" {o()}/>'
    f'<path d="M72 70 H120 L116 60 H76 Z" fill="{GD}" {o()}/>'
    f'<rect x="84" y="40" width="24" height="22" fill="{WH}" {o()}/>'
    f'<path d="M80 40 Q96 6 112 40 Z" fill="{TQ}" {o()}/><path d="M96 12 V4" stroke="{K}" stroke-width="3"/>'
    f'<path d="M88 100 V88 A8 8 0 0 1 104 88 V100 Z M88 136 V124 A8 8 0 0 1 104 124 V136 Z" fill="{CO}" {o(2.5)}/>'
    f'<path d="M64 160 H128" stroke="{K}" stroke-width="6" stroke-linecap="round"/>'),
 "chat": (  # messenger pigeon
    f'<path d="M40 104 Q70 64 112 74 Q140 58 156 66 Q140 74 136 88 Q140 128 92 132 Q60 132 40 104 Z" fill="{WH}" {o()}/>'
    f'<path d="M84 96 Q110 50 148 40 Q134 78 104 104 Z" fill="{TQ}" {o()}/>'
    f'<circle cx="132" cy="70" r="3.5" fill="{K}"/><path d="M152 68 L164 72 L152 76" fill="{GD}" {o(2)}/>'
    f'<rect x="66" y="120" width="26" height="16" rx="3" fill="{GD}" {o(3)}/>'),
 "camera": (  # Ibn al-Haytham's eye
    f'<path d="M24 96 Q96 30 168 96 Q96 162 24 96 Z" fill="{WH}" {o()}/>'
    f'<circle cx="96" cy="96" r="34" fill="{TQ}" {o()}/>'
    + khatam(96, 96, 20, CO) + f'<circle cx="96" cy="96" r="9" fill="{K}"/>'),
 "settings": (  # noria water wheel
    f'<circle cx="96" cy="96" r="60" fill="none" stroke="{K}" stroke-width="14"/><circle cx="96" cy="96" r="60" fill="none" stroke="#8B5A2B" stroke-width="8"/>'
    + "".join(f'<path d="M96 96 L{96 + 58*math.cos(math.radians(a)):.1f} {96 + 58*math.sin(math.radians(a)):.1f}" stroke="{K}" stroke-width="6"/>' for a in range(0, 360, 45))
    + "".join(f'<rect x="{96 + 64*math.cos(math.radians(a)) - 8:.1f}" y="{96 + 64*math.sin(math.radians(a)) - 8:.1f}" width="16" height="16" fill="{CO}" {o(2.5)}/>' for a in range(22, 360, 45))
    + f'<circle cx="96" cy="96" r="14" fill="{GD}" {o()}/>'),
 "clock": (  # astrolabe
    f'<circle cx="96" cy="104" r="62" fill="{GD}" {o()}/><circle cx="96" cy="104" r="50" fill="{DL}" {o(3)}/>'
    f'<path d="M84 42 Q96 22 108 42" fill="{GD}" {o()}/><circle cx="96" cy="30" r="6" fill="none" {o(3)}/>'
    + "".join(f'<path d="M{96 + 50*math.cos(math.radians(a)):.1f} {104 + 50*math.sin(math.radians(a)):.1f} L{96 + 58*math.cos(math.radians(a)):.1f} {104 + 58*math.sin(math.radians(a)):.1f}" stroke="{K}" stroke-width="2"/>' for a in range(0, 360, 15))
    + f'<path d="M62 104 Q96 60 130 104 Q96 148 62 104" fill="none" stroke="{GD}" stroke-width="3"/>'
    f'<path d="M96 104 L130 78" stroke="{GD}" stroke-width="5" stroke-linecap="round"/><circle cx="96" cy="104" r="6" fill="{GD}" {o(2)}/>'),
 "calendar": (  # crescent and star
    f'<path d="M110 34 A64 64 0 1 0 140 150 A52 52 0 1 1 110 34 Z" fill="{GD}" {o()}/>'
    f'<polygon points="{star(128, 88, 22, 9, 5)}" fill="{GD}" {o(3)}/>'),
 "calc": (  # compass and set square
    f'<path d="M40 150 L150 150 L40 40 Z" fill="{TQ}" {o()}/><path d="M62 132 L106 132 L62 88 Z" fill="none" {o(3)}/>'
    f'<path d="M110 34 L82 150 M110 34 L140 150" stroke="{K}" stroke-width="9" stroke-linecap="round"/>'
    f'<path d="M110 34 L82 150 M110 34 L140 150" stroke="{GD}" stroke-width="4" stroke-linecap="round"/><circle cx="110" cy="34" r="8" fill="{GD}" {o(3)}/>'),
 "scroll": (  # manuscript with geometric binding
    f'<rect x="44" y="34" width="104" height="128" rx="6" fill="{CR}" {o()}/>'
    f'<rect x="56" y="46" width="80" height="104" fill="none" stroke="{GD}" stroke-width="3"/>' + khatam(96, 98, 26, GD, CO)),
 "mail": (
    f'<path d="M30 60 H162 V142 H30 Z" fill="{WH}" {o()}/><path d="M30 60 L96 108 L162 60" fill="none" {o()}/>'
    + khatam(96, 110, 16, CR)),
 "weather": (
    f'<polygon points="{star(96, 96, 70, 46, 16)}" fill="{GD}" {o(3)}/>' + khatam(96, 96, 40, GD) + f'<circle cx="96" cy="96" r="22" fill="{CR}" {o(3)}/>'),
 "world": (  # celestial globe
    f'<circle cx="96" cy="92" r="56" fill="{DL}" {o()}/>'
    f'<ellipse cx="96" cy="92" rx="56" ry="18" fill="none" stroke="{GD}" stroke-width="3"/><ellipse cx="96" cy="92" rx="22" ry="56" fill="none" stroke="{GD}" stroke-width="3"/>'
    + "".join(f'<polygon points="{star(x, y, 6, 2.5, 5)}" fill="{WH}"/>' for x, y in ((72, 66), (118, 70), (84, 116), (124, 110), (104, 54)))
    + f'<path d="M66 156 H126 L116 146 H76 Z" fill="{GD}" {o()}/><path d="M96 148 V150" {o()}/>'),
 "travel": (  # dhow
    f'<path d="M28 120 H164 Q150 152 110 154 H70 Q42 152 28 120 Z" fill="#8B5A2B" {o()}/>'
    f'<path d="M88 120 V40" stroke="{K}" stroke-width="5"/>'
    f'<path d="M40 112 L150 28 Q128 90 88 116 Z" fill="{WH}" {o()}/>'
    f'<path d="M40 140 Q96 132 152 140" stroke="{TQ}" stroke-width="4" fill="none"/>'),
 "watch": (  # fanous lantern
    f'<path d="M96 24 V36" stroke="{K}" stroke-width="4"/><path d="M78 40 Q96 24 114 40 Z" fill="{GD}" {o()}/>'
    f'<path d="M66 50 H126 L134 120 L96 160 L58 120 Z" fill="{GD}" {o()}/>'
    f'<path d="M74 60 H118 L124 116 L96 146 L68 116 Z" fill="#F3B23C" {o(3)}/>'
    + "".join(f'<path d="M{x} 62 L{x} 140" stroke="{K}" stroke-width="2.5"/>' for x in (86, 96, 106))
    + f'<rect x="60" y="44" width="72" height="8" fill="{CR}" {o(2.5)}/>'),
 "music": (  # oud
    f'<ellipse cx="88" cy="114" rx="50" ry="44" transform="rotate(-35 88 114)" fill="#A0622A" {o()}/>'
    f'<path d="M118 82 L160 34" stroke="{K}" stroke-width="16" stroke-linecap="round"/><path d="M118 82 L160 34" stroke="#6E3E18" stroke-width="10" stroke-linecap="round"/>'
    f'<path d="M156 30 L172 28 L170 44" fill="#6E3E18" {o(3)}/>'
    + khatam(84, 116, 14, GD) + "".join(f'<path d="M{70 + i*4} {140 - i*2} L{150 + i*4} {44 - i*2}" stroke="{WH}" stroke-width="1.2"/>' for i in range(4))),
 "shop": (  # carpet
    f'<rect x="40" y="30" width="112" height="132" fill="{CR}" {o()}/><rect x="50" y="40" width="92" height="112" fill="{DL}" {o(3)}/>'
    + khatam(96, 96, 28, CR, GD)
    + "".join(f'<path d="M{x} 162 V172 M{x} 30 V20" stroke="{K}" stroke-width="2.5"/>' for x in range(46, 152, 10))),
 "food": (  # dallah coffee pot
    f'<path d="M70 150 H122 L126 132 Q132 100 116 84 L116 62 Q96 52 76 62 L76 84 Q60 100 66 132 Z" fill="{GD}" {o()}/>'
    f'<path d="M84 52 Q96 24 108 52 Z" fill="{GD}" {o()}/><circle cx="96" cy="30" r="5" fill="{GD}" {o(2.5)}/>'
    f'<path d="M70 100 Q40 92 34 66 L48 64 Q52 84 70 88" fill="{GD}" {o(3)}/>'
    f'<path d="M122 80 Q150 90 140 128" fill="none" {o(6)}/>'
    f'<path d="M70 120 H122" stroke="{CR}" stroke-width="5"/>'),
 "money": (  # dinar
    f'<circle cx="96" cy="96" r="64" fill="{GD}" {o()}/><circle cx="96" cy="96" r="54" fill="none" stroke="#9C7420" stroke-width="3"/>'
    + khatam(96, 96, 30, GD) + f'<circle cx="96" cy="96" r="12" fill="#C99A30" {o(3)}/>'),
 "gov": (  # palace dome and arch
    f'<rect x="40" y="96" width="112" height="64" fill="{WH}" {o()}/>'
    f'<path d="M56 96 Q56 40 96 30 Q136 40 136 96 Z" fill="{TQ}" {o()}/><path d="M96 30 V16" stroke="{K}" stroke-width="3"/>'
    f'<path d="M96 12 a5 5 0 1 0 .01 0" fill="{GD}" {o(2)}/>'
    f'<path d="M80 160 V130 Q80 112 96 106 Q112 112 112 130 V160 Z" fill="{CO}" {o(3)}/>'
    f'<path d="M48 104 H144" stroke="{GD}" stroke-width="5"/>'),
 "health": (  # mortar and pestle
    f'<path d="M44 96 H148 Q144 146 96 152 Q48 146 44 96 Z" fill="{TQ}" {o()}/><rect x="70" y="150" width="52" height="12" fill="{TQ}" {o()}/>'
    f'<path d="M84 96 L134 36" stroke="{K}" stroke-width="16" stroke-linecap="round"/><path d="M84 96 L134 36" stroke="{WH}" stroke-width="10" stroke-linecap="round"/>'
    + khatam(96, 122, 12, GD)),
 "games": (  # shatranj rook
    f'<path d="M64 154 H128 L122 136 H70 Z" fill="{WH}" {o()}/>'
    f'<path d="M74 136 L80 82 H112 L118 136 Z" fill="{WH}" {o()}/>'
    f'<path d="M66 82 H126 L122 40 L108 54 L96 40 L84 54 L70 40 Z" fill="{WH}" {o()}/>'
    f'<path d="M84 100 H108" stroke="{CR}" stroke-width="5"/>'
    + f'<path d="M30 162 H162" stroke="{K}" stroke-width="5"/>'
    + "".join(f'<rect x="{30 + i*22}" y="162" width="22" height="10" fill="{K if i % 2 else GD}"/>' for i in range(6))),
 "person": (  # figure in an arch
    f'<path d="M40 162 V84 Q40 34 96 26 Q152 34 152 84 V162 Z" fill="{TQ}" {o()}/>'
    f'<path d="M54 162 V88 Q54 46 96 40 Q138 46 138 88 V162 Z" fill="{DL}" {o(3)}/>'
    f'<circle cx="96" cy="88" r="20" fill="{GD}" {o(3)}/><path d="M74 82 Q96 52 118 82 Q96 70 74 82 Z" fill="{WH}" {o(3)}/>'
    f'<path d="M60 162 Q60 116 96 112 Q132 116 132 162 Z" fill="{GD}" {o(3)}/>'),
 "wisdom": (  # open book with star (House of Wisdom)
    f'<path d="M96 70 Q66 54 30 60 V146 Q66 140 96 156 Q126 140 162 146 V60 Q126 54 96 70 Z" fill="{WH}" {o()}/>'
    f'<path d="M96 70 V156" {o(3)}/>'
    + "".join(f'<path d="M{a} {y} Q{(a + b)/2} {y - 6} {b} {y}" stroke="{CO}" stroke-width="2.6" fill="none"/>' for a, b in ((40, 86), (106, 152)) for y in (84, 100, 116, 132))
    + khatam(96, 40, 18, GD)),
 "social": khatam(96, 96, 62, CO) + khatam(96, 96, 38, TQ) + khatam(96, 96, 18, GD),
}

CIVS = {"roman": ROMAN, "islamic": ISLAMIC}

# Egyptian icon name -> concept (shared vocabulary for every civilisation)
CONCEPT = {
 "phone": "call", "telecom": "call",
 "messages": "chat", "whatsapp": "chat", "telegram": "chat", "chat": "chat",
 "eye": "camera", "lens": "camera", "instagram": "camera", "snapchat": "camera",
 "gallery": "camera", "nefertiti": "camera", "lotus": "camera",
 "settings": "settings", "nothing": "settings",
 "clock": "clock", "watch": "clock",
 "calendar": "calendar",
 "calculator": "calc",
 "files": "scroll", "drive": "scroll", "notes": "scroll", "scroll": "scroll",
 "mail": "mail",
 "weather": "weather",
 "search": "world", "browser": "world",
 "maps": "travel", "chariot": "travel", "flights": "travel", "hotel": "travel",
 "video": "watch", "netflix": "watch", "meet": "watch",
 "music": "music", "spotify": "music", "music_yt": "music", "earbuds": "music",
 "recorder": "music", "mic": "music",
 "store": "shop", "bag": "shop",
 "food": "food",
 "bank": "money", "wallet": "money",
 "government": "gov", "identity": "gov", "sphinx": "gov",
 "fitness": "health", "gym": "health", "strava": "health",
 "games": "games",
 "tut": "person", "linkedin": "person",
 "star": "wisdom", "ibis": "wisdom", "owl": "wisdom", "translate": "wisdom",
 "x": "social", "facebook": "social", "iconpack": "social",
 "torch": "weather",
}

def build_civs(res):
    sys.path.insert(0, os.path.dirname(__file__))
    import compose
    HI = compose.HI
    d = os.path.join(res, "drawable-nodpi")
    for civ, art in CIVS.items():
        for concept, body in art.items():
            svg = (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 192 192" width="{HI}" height="{HI}">'
                   f'<g transform="translate(96 96) scale(1.06) translate(-96 -96)">{body}</g></svg>')
            p = subprocess.run(["rsvg-convert"], input=svg.encode(), capture_output=True, check=True)
            im = Image.open(io.BytesIO(p.stdout)).convert("RGBA")
            compose.finalize(im, 192).save(os.path.join(d, f"sign_{civ}_{concept}.png"))

if __name__ == "__main__":
    build_civs(sys.argv[1])
