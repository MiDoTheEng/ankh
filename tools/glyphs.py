# Ankh icon pack — glyph definitions. Canvas 192x192, centre (96,96).
# Gold = url(#g), turquoise = T, carnelian = R, background = BG.
import math

T = "#35C2B0"   # faience turquoise
R = "#C9553A"   # carnelian
BG = "#1E3C8C"  # lapis inlay
L = "#E9C46A"   # flat light gold (small details)

def S(w=7):  # gold stroke style
    return f'fill="none" stroke="url(#g)" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"'

F = 'fill="url(#g)"'

def ankh(cx=96, cy=96, s=1.0, color="url(#g)"):
    k = s
    return (f'<g transform="translate({cx},{cy}) scale({k})">'
            f'<ellipse cx="0" cy="-30" rx="17" ry="22" fill="none" stroke="{color}" stroke-width="10"/>'
            f'<path d="M-34 0 H34" stroke="{color}" stroke-width="12" stroke-linecap="round"/>'
            f'<path d="M0 -8 L0 52" stroke="{color}" stroke-width="12" stroke-linecap="round"/>'
            f'<path d="M-9 52 H9" stroke="{color}" stroke-width="10" stroke-linecap="round"/>'
            f'</g>')

def zigzag(x, y, w, h=6, n=6, color="url(#g)", sw=5):
    step = w / n
    pts = " ".join(f"{x + i*step:.1f},{y + (h if i % 2 else -h):.1f}" for i in range(n + 1))
    return f'<polyline points="{pts}" fill="none" stroke="{color}" stroke-width="{sw}" stroke-linecap="round" stroke-linejoin="round"/>'

def sun(cx, cy, r, color="url(#g)"):
    return f'<circle cx="{cx}" cy="{cy}" r="{r}" fill="{color}"/>'

def ra(cx, cy, r):  # hieroglyph ☉
    return f'<circle cx="{cx}" cy="{cy}" r="{r}" fill="none" stroke="url(#g)" stroke-width="5"/><circle cx="{cx}" cy="{cy}" r="{r*0.3:.1f}" fill="url(#g)"/>'

def gear(cx, cy, r_out, r_in, teeth=8):
    pts = []
    for i in range(teeth * 4):
        a = 2 * math.pi * i / (teeth * 4) - math.pi / 2
        r = r_out if (i % 4) in (1, 2) else r_in
        pts.append(f"{cx + r*math.cos(a):.1f},{cy + r*math.sin(a):.1f}")
    return f'<polygon points="{" ".join(pts)}" fill="url(#g)" stroke="url(#g)" stroke-width="5" stroke-linejoin="round"/>'

PHONE = "M20.01 15.38c-1.23 0-2.42-.2-3.53-.56-.35-.12-.74-.03-1.01.24l-1.57 1.97c-2.83-1.35-5.48-3.9-6.89-6.83l1.95-1.66c.27-.28.35-.67.24-1.02-.37-1.11-.56-2.3-.56-3.53 0-.54-.45-.99-.99-.99H4.19C3.65 3 3 3.24 3 3.99 3 13.28 10.73 21 20.01 21c.71 0 .99-.63.99-1.18v-3.45c0-.54-.45-.99-.99-.99z"

def handset(x, y, s, color="url(#g)"):
    return f'<path transform="translate({x},{y}) scale({s})" d="{PHONE}" fill="{color}"/>'

G = {}

# ---------- core system ----------
G["eye"] = (  # Eye of Horus -> Camera
    f'<path d="M44 66 Q90 44 138 62" {S(8)}/>'
    f'<path d="M46 90 Q88 60 134 90 Q88 114 46 90 Z" {S(6)}/>'
    f'<circle cx="88" cy="88" r="13" {F}/>'
    f'<path d="M134 90 L158 90" {S(6)}/>'
    f'<path d="M78 106 L72 142" {S(6)}/>'
    f'<path d="M96 106 Q100 134 120 138 Q136 139 134 126 Q131 117 122 122" {S(6)}/>'
)

G["phone"] = handset(36, 46, 4.3) + zigzag(108, 56, 44, 5, 6) + zigzag(116, 76, 36, 5, 5, T)

G["messages"] = (
    f'<path d="M62 56 H130 A26 26 0 0 1 130 108 H82 L58 134 L62 106 A26 26 0 0 1 62 56 Z" {S(7)}/>'
    + ankh(74, 84, 0.42) + zigzag(92, 82, 22, 4, 4, T, 4) + ra(128, 82, 8)
)

G["whatsapp"] = (
    f'<path d="M96 46 A48 48 0 1 1 63 128 L46 146 L52 120 A48 48 0 0 1 96 46 Z" {S(7)}/>'
    + handset(70, 70, 2.25, T)
)

G["browser"] = (  # Aten / sun-globe
    f'<circle cx="96" cy="88" r="34" {S(7)}/>'
    f'<ellipse cx="96" cy="88" rx="14" ry="34" {S(5)}/>'
    f'<path d="M62 88 H130" {S(5)}/>'
    + "".join(
        f'<path d="M{96 + 44*math.cos(a):.1f} {88 + 44*math.sin(a):.1f} L{96 + 58*math.cos(a):.1f} {88 + 58*math.sin(a):.1f}" {S(5)}/>'
        f'<circle cx="{96 + 62*math.cos(a):.1f}" cy="{88 + 62*math.sin(a):.1f}" r="3.5" fill="{T}"/>'
        for a in [math.radians(d) for d in (35, 60, 90, 120, 145)])
)

G["settings"] = gear(96, 96, 52, 40, 8) + f'<circle cx="96" cy="96" r="27" fill="{BG}"/>' + ankh(96, 100, 0.46)

G["clock"] = (
    f'<circle cx="96" cy="98" r="50" {S(7)}/>'
    + "".join(f'<circle cx="{96 + 38*math.cos(math.radians(a)):.1f}" cy="{98 + 38*math.sin(math.radians(a)):.1f}" r="3.2" fill="{L}"/>'
              for a in range(30, 360, 30) if a != 270)
    + f'<path d="M96 98 L96 72" {S(7)}/><path d="M96 98 L118 112" {S(6)}/>'
    + sun(96, 60, 8, R)
    + f'<circle cx="96" cy="98" r="5" fill="{T}"/>'
)

G["calendar"] = (  # stela
    f'<path d="M52 150 V72 A44 30 0 0 1 140 72 V150 Z" {S(7)}/>'
    f'<path d="M56 82 H136" {S(5)}/>'
    + sun(96, 66, 7, R)
    + f'<path d="M78 66 Q70 60 62 66 M114 66 Q122 60 130 66" {S(4)}/>'
    + "".join(f'<rect x="{68 + c*22}" y="{94 + r*18}" width="12" height="9" rx="2" fill="{T if (r, c) == (1, 1) else L}"/>'
              for r in range(3) for c in range(3))
)

G["mail"] = (
    f'<rect x="40" y="58" width="112" height="78" rx="10" {S(7)}/>'
    f'<path d="M44 64 L96 104 L148 64" {S(6)}/>'
    f'<rect x="80" y="94" width="32" height="44" rx="16" fill="{R}" stroke="url(#g)" stroke-width="4"/>'
    + ankh(96, 116, 0.28, L)
)

G["maps"] = (
    f'<path d="M96 154 C66 118 52 102 52 82 A44 44 0 0 1 140 82 C140 102 126 118 96 154 Z" {S(7)}/>'
    f'<path d="M72 104 L96 62 L120 104 Z" {F}/>'
    f'<path d="M84 104 L96 82 L108 104" fill="{BG}" opacity=".35"/>'
    f'<path d="M66 112 Q80 106 96 112 T126 112" fill="none" stroke="{T}" stroke-width="4" stroke-linecap="round"/>'
)

G["video"] = (
    f'<rect x="38" y="54" width="116" height="84" rx="24" {S(7)}/>'
    f'<path d="M82 74 L122 96 L82 118 Z" {F} stroke="url(#g)" stroke-width="6" stroke-linejoin="round"/>'
    f'<path d="M90 86 L104 96 M90 100 L104 96" stroke="{BG}" stroke-width="3" opacity=".5"/>'
)

G["store"] = (
    f'<path d="M50 72 H142 L134 148 H58 Z" {S(7)}/>'
    f'<path d="M74 72 V62 A22 22 0 0 1 118 62 V72" {S(6)}/>'
    f'<path d="M86 92 L116 110 L86 128 Z" fill="{T}" stroke="{T}" stroke-width="4" stroke-linejoin="round"/>'
)

G["search"] = (
    f'<circle cx="86" cy="84" r="36" {S(8)}/>'
    f'<path d="M112 110 L144 142" {S(13)}/>'
    f'<path d="M64 84 Q86 66 108 84 Q86 100 64 84 Z" {S(4)}/>'
    f'<circle cx="86" cy="83" r="7" fill="{T}"/>'
)

G["tut"] = (  # Tutankhamun-style golden mask
    '<clipPath id="nm"><path d="M96 30 C68 30 57 48 56 66 L42 124 Q44 134 58 134 L134 134 Q148 134 150 124 L136 66 C135 48 124 30 96 30 Z"/></clipPath>'
    f'<path d="M96 30 C68 30 57 48 56 66 L42 124 Q44 134 58 134 L134 134 Q148 134 150 124 L136 66 C135 48 124 30 96 30 Z" {F}/>'
    + '<g clip-path="url(#nm)">' + "".join(f'<path d="M30 {y} Q96 {y-10} 162 {y}" stroke="{BG}" stroke-width="4.2" fill="none"/>' for y in range(44, 136, 10)) + '</g>'
    + f'<path d="M46 132 Q96 178 146 132" stroke="{T}" stroke-width="7" fill="none"/>'
    f'<path d="M50 140 Q96 184 142 140" stroke="url(#g)" stroke-width="5" fill="none"/>'
    f'<path d="M56 147 Q96 186 136 147" stroke="{BG}" stroke-width="5" fill="none"/>'
    f'<path d="M62 153 Q96 186 130 153" stroke="{R}" stroke-width="4" fill="none"/>'
    f'<path d="M66 66 Q66 112 96 120 Q126 112 126 66 Q122 56 96 56 Q70 56 66 66 Z" fill="url(#gl)" stroke="#8A5A12" stroke-width="1.5"/>'
    f'<path d="M89 118 H103 L104 146 Q96 152 88 146 Z" fill="{BG}" stroke="url(#g)" stroke-width="2.5"/>'
    + "".join(f'<path d="M89 {y} L96 {y+4} L103 {y}" stroke="url(#g)" stroke-width="2" fill="none"/>' for y in (124, 131, 138))
    + f'<path d="M72 74 Q80 69 90 73 M102 73 Q112 69 120 74" stroke="{BG}" stroke-width="3.5" fill="none" stroke-linecap="round"/>'
    f'<path d="M73 83 Q81 77 90 83 Q81 88 73 83 Z M102 83 Q111 77 119 83 Q111 88 102 83 Z" fill="#F8F1DC" stroke="{BG}" stroke-width="2.6"/>'
    f'<circle cx="82" cy="83" r="3" fill="#111"/><circle cx="110" cy="83" r="3" fill="#111"/>'
    f'<path d="M90 83 L94 86 M119 83 L124 88 M73 83 L68 88" stroke="{BG}" stroke-width="2.6" stroke-linecap="round"/>'
    f'<path d="M96 86 V100 Q92 103 96 104 Q100 103 96 100" stroke="#8A5A12" stroke-width="1.8" fill="none"/>'
    f'<path d="M88 110 Q96 114 104 110" stroke="#8A5A12" stroke-width="2.4" fill="none" stroke-linecap="round"/>'
    f'<path d="M93 60 Q90 46 96 40 Q102 46 99 60 Z" fill="{R}" stroke="url(#g)" stroke-width="2"/>'
    f'<path d="M96 40 Q92 34 96 30 Q100 34 96 40" fill="{T}"/>'
)

G["nefertiti"] = (  # queen's bust in profile, tall flat-topped crown
    f'<path d="M70 40 L128 26 Q138 26 140 36 L136 84 L82 86 Q72 64 70 40 Z" fill="{BG}" stroke="url(#g)" stroke-width="3"/>'
    f'<path d="M80 76 L136 72" stroke="url(#g)" stroke-width="7" stroke-linecap="round"/>'
    + "".join(f'<circle cx="{x}" cy="{y}" r="3" fill="{c}"/>' for x, y, c in ((92, 75, R), (106, 74, T), (120, 73, R)))
    + f'<path d="M76 58 L139 42" stroke="url(#g)" stroke-width="5" fill="none"/><path d="M78 66 L138 52" stroke="{T}" stroke-width="2.5" fill="none"/>'
    f'<path d="M82 86 Q76 94 70 104 L66 110 L72 112 Q70 118 74 120 Q72 124 76 126 Q78 134 88 134 L90 150 L130 152 Q122 130 128 112 Q134 98 136 84 Z" fill="url(#gl)" stroke="#8A5A12" stroke-width="1.6"/>'
    f'<path d="M80 98 Q86 94 94 98 Q86 101 80 98 Z" fill="#F8F1DC" stroke="{BG}" stroke-width="2.4"/><circle cx="85" cy="98" r="2.2" fill="#111"/>'
    f'<path d="M80 92 Q88 88 96 92" stroke="{BG}" stroke-width="2.4" fill="none" stroke-linecap="round"/>'
    f'<path d="M73 120 Q77 122 80 119" stroke="{R}" stroke-width="2.6" fill="none" stroke-linecap="round"/>'
    f'<path d="M70 156 Q110 136 150 156 L146 168 Q110 150 74 168 Z" fill="{T}" stroke="url(#g)" stroke-width="3"/>'
    f'<path d="M72 162 Q110 144 148 162" stroke="{R}" stroke-width="2.4" fill="none"/>'
)

G["sphinx"] = (
    '<clipPath id="sx"><path d="M46 98 L50 50 Q70 30 90 50 L96 98 Z"/></clipPath>'
    f'<path d="M72 104 Q104 90 140 98 Q164 106 160 138 L72 138 Z" {F}/>'
    f'<path d="M96 104 Q122 96 146 106" stroke="#8A5A12" stroke-width="2.2" fill="none"/>'
    f'<path d="M158 122 Q174 124 170 104" stroke="url(#g)" stroke-width="5" fill="none" stroke-linecap="round"/>'
    f'<path d="M58 96 L56 130 L86 130 L88 100 Z" {F}/>'
    f'<path d="M26 128 H94 Q100 134 94 140 H26 Q21 134 26 128 Z" {F}/>'
    f'<path d="M46 98 L50 50 Q70 30 90 50 L96 98 Z" {F}/>'
    + '<g clip-path="url(#sx)">' + "".join(f'<path d="M40 {y} H104" stroke="{BG}" stroke-width="3.6"/>' for y in range(46, 100, 8)) + '</g>'
    + f'<path d="M56 56 Q54 82 62 94 Q71 102 80 94 Q88 82 86 56 Q71 46 56 56 Z" fill="url(#gl)" stroke="#8A5A12" stroke-width="1.5"/>'
    f'<path d="M59 64 Q65 61 70 64 M73 64 Q78 61 84 64" stroke="{BG}" stroke-width="2.4" fill="none" stroke-linecap="round"/>'
    f'<path d="M60 70 Q65 66 70 70 Q65 73 60 70 Z M73 70 Q78 66 83 70 Q78 73 73 70 Z" fill="#F8F1DC" stroke="{BG}" stroke-width="2"/>'
    f'<circle cx="65" cy="70" r="1.9" fill="#111"/><circle cx="78" cy="70" r="1.9" fill="#111"/>'
    f'<path d="M71 72 V82 Q69 84 72 85" stroke="#8A5A12" stroke-width="1.6" fill="none"/>'
    f'<path d="M66 89 Q71 92 77 89" stroke="#8A5A12" stroke-width="2" fill="none" stroke-linecap="round"/>'
    f'<path d="M69 52 Q68 42 71 38 Q74 42 73 52 Z" fill="{R}" stroke="url(#g)" stroke-width="1.6"/>'
    f'<path d="M18 152 H174" stroke="{T}" stroke-width="5" stroke-linecap="round"/>'
    + sun(144, 52, 13, R)
)

G["calculator"] = (
    f'<rect x="46" y="46" width="100" height="100" rx="18" {S(7)}/>'
    f'<path d="M96 52 V140 M52 96 H140" stroke="url(#g)" stroke-width="3" opacity=".45"/>'
    f'<path d="M71 61 V83 M60 72 H82" {S(6)}/>'
    f'<path d="M110 72 H132" stroke="{T}" stroke-width="6" stroke-linecap="round"/>'
    f'<path d="M62 111 L80 129 M80 111 L62 129" stroke="{T}" stroke-width="6" stroke-linecap="round"/>'
    f'<path d="M110 114 H132 M110 126 H132" {S(6)}/>'
)

G["files"] = (
    f'<path d="M44 62 Q44 54 52 54 H82 L92 66 H140 Q148 66 148 74 V138 Q148 146 140 146 H52 Q44 146 44 138 Z" {S(7)}/>'
    + zigzag(64, 92, 64, 5, 8, T, 4)
    + ankh(78, 120, 0.3) + ra(102, 120, 7) + f'<path d="M120 112 V128" {S(5)}/><path d="M128 112 V128" {S(5)}/>'
)

G["music"] = (  # arched harp
    f'<path d="M64 150 Q48 88 124 46" {S(9)}/>'
    f'<path d="M58 150 H134" {S(8)}/>'
    + "".join(f'<path d="M{x} {150 - 6} L{x} {y}" stroke="{L}" stroke-width="2.6" stroke-linecap="round"/>'
              for x, y in [(74, 96), (86, 80), (98, 68), (110, 58), (122, 52)])
    + f'<circle cx="124" cy="46" r="7" fill="{R}"/>'
)

G["spotify"] = (
    f'<circle cx="96" cy="96" r="50" {S(7)}/>'
    + zigzag(62, 78, 68, 6, 8, "url(#g)", 6) + zigzag(68, 98, 56, 5, 7, T, 5) + zigzag(74, 116, 44, 4, 6, "url(#g)", 4)
)

G["instagram"] = (
    f'<rect x="46" y="46" width="100" height="100" rx="30" {S(7)}/>'
    f'<circle cx="96" cy="96" r="24" {S(7)}/>'
    f'<circle cx="96" cy="96" r="8" fill="{T}"/>'
    f'<circle cx="126" cy="66" r="6" fill="{R}"/>'
)

G["facebook"] = (  # feather of Ma'at as "f"
    f'<path d="M104 152 C92 112 90 72 116 40 C134 70 126 112 104 152 Z" {F}/>'
    f'<path d="M104 150 C102 112 106 76 116 46" stroke="{BG}" stroke-width="3" fill="none"/>'
    f'<path d="M66 98 H122" stroke="{T}" stroke-width="8" stroke-linecap="round"/>'
)

G["x"] = (  # crossed crook & flail
    f'<path d="M58 150 L120 62 Q130 46 116 42 Q104 40 106 54" {S(9)}/>'
    f'<path d="M134 150 L72 62" {S(9)}/>'
    f'<path d="M72 62 L54 62 M72 62 L56 74 M72 62 L62 82" stroke="{T}" stroke-width="5" stroke-linecap="round"/>'
    f'<rect x="88" y="98" width="16" height="8" rx="2" fill="{R}" transform="rotate(-55 96 102)"/>'
)

G["telegram"] = (
    f'<path d="M40 92 L150 48 L128 146 L94 118 L76 142 L74 110 Z" {S(7)}/>'
    f'<path d="M74 110 L138 60 L94 118" fill="{T}" stroke="{T}" stroke-width="3" stroke-linejoin="round"/>'
)

G["strava"] = (
    f'<path d="M40 142 L88 62 L136 142 Z" {F}/>'
    f'<path d="M88 62 L112 102 L104 142 H136 Z" fill="{BG}" opacity=".3"/>'
    f'<path d="M108 142 L132 104 L156 142 Z" fill="{T}"/>'
    + sun(140, 62, 11, R)
)

G["snapchat"] = (  # mummy ghost
    f'<path d="M58 140 V90 A38 38 0 0 1 134 90 V140 L122 132 L110 142 L96 132 L82 142 L70 132 Z" {S(7)}/>'
    + "".join(f'<path d="M62 {y} L130 {y - 10}" stroke="url(#g)" stroke-width="3.5" stroke-linecap="round" opacity=".7"/>' for y in (82, 100, 118))
    + f'<ellipse cx="82" cy="92" rx="5" ry="7" fill="{T}"/><ellipse cx="110" cy="88" rx="5" ry="7" fill="{T}"/>'
)

G["netflix"] = (  # obelisks forming N
    f'<path d="M56 150 V58 L64 46 L72 58 V150 Z" {F}/>'
    f'<path d="M120 150 V58 L128 46 L136 58 V150 Z" {F}/>'
    f'<path d="M64 58 L84 58 L128 150 L108 150 Z" fill="{R}"/>'
)

G["star"] = (  # Sopdet star -> AI assistants
    f'<path d="M96 36 C100 76 116 92 156 96 C116 100 100 116 96 156 C92 116 76 100 36 96 C76 92 92 76 96 36 Z" {F}/>'
    f'<circle cx="96" cy="96" r="8" fill="{T}"/>'
)

G["ibis"] = (  # Thoth's ibis -> Claude
    f'<path d="M80 96 Q74 72 76 58" {S(7)}/>'
    f'<circle cx="80" cy="54" r="11" {F}/>'
    f'<path d="M72 56 Q50 62 44 94" {S(5)}/>'
    f'<circle cx="82" cy="51" r="3" fill="{BG}"/>'
    f'<ellipse cx="104" cy="104" rx="32" ry="20" transform="rotate(-12 104 104)" {F}/>'
    f'<path d="M104 96 Q118 92 134 98 M100 106 Q118 104 136 110" stroke="{BG}" stroke-width="3" fill="none" opacity=".6"/>'
    f'<path d="M132 100 L152 120 L128 114 Z" fill="{T}"/>'
    f'<path d="M96 122 L90 152 M108 122 L114 152 M84 152 H96 M108 152 H120" {S(5)}/>'
)

G["weather"] = (
    sun(80, 74, 24) +
    "".join(f'<path d="M{80 + 32*math.cos(math.radians(a)):.1f} {74 + 32*math.sin(math.radians(a)):.1f} L{80 + 42*math.cos(math.radians(a)):.1f} {74 + 42*math.sin(math.radians(a)):.1f}" {S(5)}/>' for a in range(150, 400, 45))
    + f'<path d="M62 138 A18 18 0 0 1 66 104 A24 24 0 0 1 112 96 A20 20 0 0 1 140 120 A18 18 0 0 1 132 138 Z" fill="{BG}" stroke="{T}" stroke-width="7" stroke-linejoin="round"/>'
)

G["notes"] = (  # papyrus + reed pen
    f'<path d="M54 54 H122 V150 H54 Z" {S(7)}/>'
    + "".join(f'<path d="M66 {y} H{110 - (i%2)*14}" stroke="{L}" stroke-width="3.5" stroke-linecap="round" opacity=".8"/>' for i, y in enumerate((74, 88, 102, 116)))
    + f'<path d="M150 46 L104 132" stroke="{T}" stroke-width="7" stroke-linecap="round"/><path d="M104 132 L98 144" stroke="{R}" stroke-width="5" stroke-linecap="round"/>'
)

G["mic"] = (
    f'<rect x="76" y="42" width="40" height="70" rx="20" {F}/>'
    + "".join(f'<path d="M84 {y} H108" stroke="{BG}" stroke-width="3" opacity=".5"/>' for y in (60, 72, 84))
    + f'<path d="M60 96 A36 36 0 0 0 132 96" {S(7)}/><path d="M96 132 V150 M78 150 H114" {S(7)}/>'
)

G["drive"] = (  # canopic jar
    f'<path d="M66 82 Q58 120 72 150 H120 Q134 120 126 82 Z" {S(7)}/>'
    f'<path d="M62 82 H130" {S(7)}/>'
    f'<circle cx="96" cy="62" r="18" {F}/>'
    f'<path d="M110 54 L124 44" stroke="url(#g)" stroke-width="7" stroke-linecap="round"/>'
    + zigzag(76, 112, 40, 4, 5, T, 4)
)

G["gallery"] = (
    f'<rect x="40" y="48" width="112" height="96" rx="14" {S(7)}/>'
    f'<path d="M52 132 L84 82 L116 132 Z" {F}/>'
    f'<path d="M102 132 L120 104 L140 132 Z" fill="{T}"/>'
    + sun(124, 74, 10, R)
)

G["wallet"] = (  # scarab on card
    f'<rect x="38" y="60" width="116" height="78" rx="12" {S(7)}/>'
    f'<path d="M38 82 H154" stroke="url(#g)" stroke-width="5" opacity=".5"/>'
    f'<ellipse cx="96" cy="110" rx="14" ry="18" fill="{T}"/>'
    f'<path d="M96 92 V128" stroke="{BG}" stroke-width="2.5"/>'
    f'<path d="M82 104 Q66 96 58 110 M110 104 Q126 96 134 110" {S(4)}/>'
    + sun(96, 88, 6, R)
)

G["translate"] = (  # Rosetta stone
    f'<path d="M56 150 L50 70 L72 46 L122 50 L142 72 L136 150 Z" {S(7)}/>'
    + ankh(70, 78, 0.26) + ra(92, 72, 6) + f'<path d="M106 68 L122 68" stroke="{L}" stroke-width="4" stroke-linecap="round"/>'
    + zigzag(64, 102, 64, 4, 8, T, 4)
    + f'<path d="M66 126 L72 114 L78 126 M86 114 V126 H94 M102 114 L114 126 M114 114 L102 126 M120 114 V126" stroke="{L}" stroke-width="3.5" fill="none" stroke-linecap="round" stroke-linejoin="round"/>'
)

G["chariot"] = (  # chariot wheel -> ride apps
    f'<circle cx="96" cy="96" r="50" {S(8)}/>'
    + "".join(f'<path d="M96 96 L{96 + 46*math.cos(math.radians(a)):.1f} {96 + 46*math.sin(math.radians(a)):.1f}" {S(5)}/>' for a in range(0, 360, 60))
    + f'<circle cx="96" cy="96" r="12" fill="{T}" stroke="url(#g)" stroke-width="4"/>'
)

G["scroll"] = (  # papyrus scroll -> PDF / docs
    f'<path d="M62 50 H130 V138 H62 Z" {S(6)}/>'
    f'<rect x="50" y="42" width="16" height="104" rx="8" {F}/><rect x="126" y="42" width="16" height="104" rx="8" {F}/>'
    + "".join(f'<path d="M76 {y} H116" stroke="{L}" stroke-width="3.5" stroke-linecap="round" opacity=".8"/>' for y in (70, 84, 112))
    + zigzag(76, 98, 40, 3, 6, T, 3.5)
    + f'<path d="M76 126 H100" stroke="{R}" stroke-width="5" stroke-linecap="round"/>'
)

G["lens"] = (
    f'<path d="M46 72 V52 H66 M126 52 H146 V72 M146 120 V140 H126 M66 140 H46 V120" {S(7)}/>'
    f'<path d="M62 96 Q96 66 130 96 Q96 122 62 96 Z" {S(5)}/>'
    f'<circle cx="96" cy="95" r="10" fill="{T}"/>'
)

G["meet"] = (
    f'<rect x="38" y="64" width="80" height="64" rx="14" {S(7)}/>'
    f'<path d="M118 88 L152 68 V124 L118 104 Z" {F}/>'
    + ankh(78, 98, 0.36, T)
)

G["chat"] = (  # Teams / Discord / generic chat
    f'<path d="M52 60 H124 Q136 60 136 72 V112 Q136 124 124 124 H86 L64 144 V124 H52 Q40 124 40 112 V72 Q40 60 52 60 Z" {S(7)}/>'
    f'<path d="M150 82 V136 L136 124" stroke="{T}" stroke-width="6" fill="none" stroke-linecap="round" stroke-linejoin="round"/>'
    + "".join(sun(x, 92, 6, c) for x, c in ((68, L), (88, T), (108, L)))
)

G["bag"] = (
    f'<path d="M48 70 H144 L136 150 H56 Z" {S(7)}/>'
    f'<path d="M72 70 V60 A24 24 0 0 1 120 60 V70" {S(6)}/>'
    f'<path d="M80 98 L96 124 L112 98" stroke="{T}" stroke-width="6" fill="none" stroke-linecap="round" stroke-linejoin="round"/>'
)

G["food"] = (  # bowl + bread (offering)
    f'<path d="M40 100 H152 Q148 146 96 146 Q44 146 40 100 Z" {S(7)}/>'
    f'<path d="M66 96 Q64 66 96 62 Q128 66 126 96 Z" {F}/>'
    f'<path d="M80 80 L88 92 M96 74 L100 90 M110 78 L108 92" stroke="{BG}" stroke-width="3" opacity=".5"/>'
    + zigzag(66, 120, 60, 3, 8, T, 3.5)
)

G["bank"] = (  # temple facade
    f'<path d="M44 74 L96 44 L148 74 Z" {S(7)}/>'
    + "".join(f'<rect x="{x}" y="84" width="12" height="52" rx="3" {F}/>' for x in (56, 78, 102, 124))
    + f'<path d="M40 146 H152" {S(8)}/>' + sun(96, 62, 6, R)
)

G["music_yt"] = (
    f'<circle cx="96" cy="96" r="50" {S(7)}/>'
    f'<circle cx="96" cy="96" r="30" stroke="{T}" stroke-width="4" fill="none"/>'
    f'<path d="M86 80 L114 96 L86 112 Z" {F}/>'
)

G["linkedin"] = (  # scribe's palette
    f'<rect x="72" y="38" width="48" height="116" rx="10" {S(7)}/>'
    f'<circle cx="88" cy="58" r="6" fill="{R}"/><circle cx="104" cy="58" r="6" fill="{L}"/>'
    f'<rect x="88" y="76" width="16" height="64" rx="5" fill="{T}"/>'
)

G["watch"] = (
    f'<rect x="62" y="58" width="68" height="76" rx="20" {S(7)}/>'
    f'<path d="M78 58 L82 36 H110 L114 58 M78 134 L82 156 H110 L114 134" {S(6)}/>'
    + ankh(96, 98, 0.38, T)
)

G["earbuds"] = (
    f'<path d="M70 52 A20 20 0 0 1 70 92 V138" {S(9)}/><path d="M122 52 A20 20 0 0 0 122 92 V138" {S(9)}/>'
    f'<circle cx="70" cy="72" r="8" fill="{T}"/><circle cx="122" cy="72" r="8" fill="{T}"/>'
)

G["fitness"] = (  # heart-ankh
    f'<path d="M96 150 L52 104 A24 24 0 0 1 96 70 A24 24 0 0 1 140 104 Z" {S(7)}/>'
    f'<path d="M58 112 H80 L88 96 L100 128 L108 112 H134" stroke="{T}" stroke-width="5" fill="none" stroke-linecap="round" stroke-linejoin="round"/>'
)

G["torch"] = (
    f'<path d="M78 86 H114 L106 152 H86 Z" {S(7)}/>'
    f'<path d="M96 40 C112 54 112 68 96 78 C80 68 80 54 96 40 Z" fill="{R}" stroke="url(#g)" stroke-width="4"/>'
)

G["recorder"] = (
    f'<circle cx="96" cy="96" r="48" {S(7)}/>' + f'<circle cx="96" cy="96" r="22" fill="{R}"/>' + ra(96, 96, 10)
)

G["nothing"] = (  # dot-matrix ankh nod to Nothing
    "".join(f'<circle cx="{x}" cy="{y}" r="5.5" fill="url(#g)"/>' for x, y in
            [(96, 44), (82, 50), (110, 50), (76, 64), (116, 64), (82, 78), (110, 78), (96, 84),
             (56, 98), (70, 98), (84, 98), (96, 98), (108, 98), (122, 98), (136, 98),
             (96, 112), (96, 126), (96, 140), (96, 154)])
)

# ---- the user's own apps ----
G["dock"] = (
    f'<path d="M44 132 L60 66 H132 L148 132 Z" {S(7)}/>'
    + "".join(f'<rect x="{x}" y="86" width="20" height="20" rx="6" fill="{c}"/>' for x, c in ((66, L), (86, T), (106, L)))
    + f'<path d="M36 146 H156" {S(7)}/>'
)
G["relay"] = (
    f'<path d="M50 78 H132 L114 60" {S(8)}/><path d="M142 114 H60 L78 132" stroke="{T}" stroke-width="8" fill="none" stroke-linecap="round" stroke-linejoin="round"/>'
)
G["brief"] = G["scroll"].replace(T, R)
G["shortcut"] = (
    f'<path d="M108 38 L58 106 H92 L82 154 L136 82 H100 Z" {F}/>' + f'<circle cx="96" cy="96" r="58" stroke="{T}" stroke-width="3" fill="none" stroke-dasharray="4 10"/>'
)
G["panel"] = (
    f'<rect x="52" y="44" width="88" height="108" rx="12" {S(7)}/>'
    + "".join(f'<path d="M70 {y} H{122 - i*12}" stroke="{L}" stroke-width="5" stroke-linecap="round"/>' for i, y in enumerate((72, 96, 120)))
    + sun(128, 120, 8, T)
)
G["tempo"] = (  # hourglass
    f'<path d="M62 44 H130 M62 148 H130" {S(8)}/>'
    f'<path d="M70 48 Q70 84 96 96 Q122 84 122 48 M70 144 Q70 108 96 96 Q122 108 122 144" {S(6)}/>'
    f'<path d="M80 138 Q96 116 112 138 Z" fill="{T}"/>'
)
G["platen"] = (
    f'<rect x="40" y="88" width="112" height="56" rx="12" {S(7)}/>'
    f'<path d="M62 88 V50 H130 V88" {S(6)}/>'
    + "".join(f'<circle cx="{x}" cy="{y}" r="4.5" fill="{T if (x+y)%3==0 else L}"/>' for y in (108, 126) for x in (62, 80, 98, 116, 134))
    + f'<path d="M76 64 H116 M76 76 H104" stroke="{L}" stroke-width="3.5" stroke-linecap="round"/>'
)
G["snag"] = (
    f'<path d="M96 42 V118" {S(9)}/><path d="M66 92 L96 122 L126 92" {S(9)}/>'
    f'<path d="M52 128 V146 H140 V128" stroke="{T}" stroke-width="7" fill="none" stroke-linecap="round" stroke-linejoin="round"/>'
)
G["pace"] = G["watch"].replace(ankh(96, 98, 0.38, T), f'<path d="M78 102 H88 L94 88 L102 112 L108 100 H116" stroke="{T}" stroke-width="5" fill="none" stroke-linecap="round" stroke-linejoin="round"/>')
G["sheet"] = (
    f'<path d="M54 40 H118 L140 62 V152 H54 Z" {S(7)}/>'
    f'<path d="M118 40 V62 H140" {S(5)}/>'
    f'<path d="M68 128 V84 H96 V108 H124" stroke="{T}" stroke-width="4" fill="none"/>'
    f'<circle cx="110" cy="132" r="10" fill="{R}"/>'
)
G["calcs"] = (  # pipe + droplet
    f'<path d="M96 40 C112 62 120 74 120 88 A24 24 0 0 1 72 88 C72 74 80 62 96 40 Z" {F}/>'
    f'<path d="M44 128 H148 M44 146 H148" {S(6)}/>'
    + zigzag(56, 137, 80, 3, 10, T, 3)
)
G["stripe"] = (  # 1950s car wheel + stripe
    f'<path d="M36 120 Q40 92 70 88 L88 70 H124 L144 92 Q158 96 156 120 Z" {S(7)}/>'
    f'<path d="M48 104 H146" stroke="{R}" stroke-width="5"/>'
    f'<circle cx="70" cy="124" r="14" fill="{BG}" stroke="url(#g)" stroke-width="6"/><circle cx="126" cy="124" r="14" fill="{BG}" stroke="url(#g)" stroke-width="6"/>'
)
G["fullpressure"] = (
    f'<path d="M40 76 H96 V132 H152" fill="none" stroke="url(#g)" stroke-width="16" stroke-linejoin="round"/>'
    f'<path d="M40 76 H96 V132 H152" fill="none" stroke="{T}" stroke-width="6" stroke-linejoin="round"/>'
    f'<circle cx="96" cy="76" r="14" fill="{R}" stroke="url(#g)" stroke-width="4"/>'
)
G["whitepage"] = (
    f'<rect x="54" y="42" width="84" height="108" rx="6" fill="#F3E9D2" stroke="url(#g)" stroke-width="6"/>'
    + "".join(f'<path d="M68 {y} H{124 - (i%2)*18}" stroke="{BG}" stroke-width="4" stroke-linecap="round"/>' for i, y in enumerate((68, 84, 100, 116)))
)
G["rays"] = (
    f'<rect x="40" y="52" width="112" height="72" rx="10" {S(7)}/><path d="M76 146 H116 M96 124 V146" {S(6)}/>'
    + "".join(f'<path d="M96 104 L{96 + 30*math.cos(math.radians(a)):.1f} {104 + 30*math.sin(math.radians(a)):.1f}" stroke="{T}" stroke-width="4" stroke-linecap="round"/>' for a in (200, 235, 270, 305, 340))
)
G["tint"] = (
    f'<circle cx="80" cy="84" r="30" fill="{R}" opacity=".85"/><circle cx="112" cy="84" r="30" fill="{T}" opacity=".85"/><circle cx="96" cy="112" r="30" fill="url(#g)" opacity=".85"/>'
)
G["shelf"] = (
    f'<path d="M40 146 H152" {S(7)}/>'
    f'<rect x="52" y="64" width="18" height="78" rx="3" {F}/><rect x="74" y="50" width="18" height="92" rx="3" fill="{T}"/>'
    f'<rect x="96" y="70" width="16" height="72" rx="3" fill="{R}"/><rect x="118" y="56" width="18" height="86" rx="3" transform="rotate(12 127 142)" {F}/>'
)
G["printdrop"] = (
    f'<rect x="40" y="80" width="112" height="46" rx="10" {S(7)}/><path d="M64 80 V46 H128 V80" {S(6)}/>'
    f'<rect x="64" y="112" width="64" height="40" rx="4" fill="#F3E9D2" stroke="url(#g)" stroke-width="5"/>'
    + sun(136, 96, 5, T)
)
G["ankh"] = ankh(96, 100, 1.0)
