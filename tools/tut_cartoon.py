"""Cartoon Tutankhamun: chibi golden mask with big eyes (192 x 192 SVG body)."""

K = "#2A1A08"
LAPIS = "#2050B0"
LAPIS_D = "#16357A"
TQ = "#38C3B2"
CARN = "#D0482E"

TUT = f'''
<defs>
 <linearGradient id="tg" x1="0" y1="0" x2="0" y2="1">
  <stop offset="0" stop-color="#FFE48A"/><stop offset=".55" stop-color="#F2B935"/><stop offset="1" stop-color="#C98514"/>
 </linearGradient>
 <radialGradient id="tf" cx=".42" cy=".35" r=".75">
  <stop offset="0" stop-color="#FFF1B8"/><stop offset=".6" stop-color="#F7CC58"/><stop offset="1" stop-color="#D99A22"/>
 </radialGradient>
 <clipPath id="tn"><path d="M96 14 C56 14 36 40 34 72 L22 150 Q22 164 38 166 L154 166 Q170 164 170 150 L158 72 C156 40 136 14 96 14 Z"/></clipPath>
</defs>

<!-- collar -->
<path d="M30 150 Q96 196 162 150 L166 166 Q96 206 26 166 Z" fill="{TQ}" stroke="{K}" stroke-width="4" stroke-linejoin="round"/>
<path d="M36 160 Q96 198 156 160" stroke="{CARN}" stroke-width="5" fill="none"/>
<path d="M42 168 Q96 202 150 168" stroke="{LAPIS}" stroke-width="4" fill="none"/>

<!-- nemes headdress -->
<path d="M96 14 C56 14 36 40 34 72 L22 150 Q22 164 38 166 L154 166 Q170 164 170 150 L158 72 C156 40 136 14 96 14 Z"
      fill="url(#tg)" stroke="{K}" stroke-width="5" stroke-linejoin="round"/>
<g clip-path="url(#tn)">
 ''' + "".join(f'<path d="M10 {y} Q96 {y-14} 182 {y}" stroke="{LAPIS}" stroke-width="7" fill="none"/>' for y in range(34, 170, 15)) + f'''
</g>
<path d="M96 14 C56 14 36 40 34 72 L22 150 Q22 164 38 166 L154 166 Q170 164 170 150 L158 72 C156 40 136 14 96 14 Z"
      fill="none" stroke="{K}" stroke-width="5" stroke-linejoin="round"/>

<!-- face -->
<path d="M52 76 Q52 46 96 44 Q140 46 140 76 L140 98 Q140 136 96 144 Q52 136 52 98 Z"
      fill="url(#tf)" stroke="{K}" stroke-width="5" stroke-linejoin="round"/>
<!-- headband -->
<path d="M52 64 Q96 52 140 64" stroke="{K}" stroke-width="4" fill="none"/>
<!-- ears -->
<ellipse cx="50" cy="96" rx="8" ry="12" fill="url(#tf)" stroke="{K}" stroke-width="4"/>
<ellipse cx="142" cy="96" rx="8" ry="12" fill="url(#tf)" stroke="{K}" stroke-width="4"/>
<circle cx="50" cy="104" r="3" fill="{K}"/><circle cx="142" cy="104" r="3" fill="{K}"/>

<!-- brows -->
<path d="M62 74 Q74 66 88 72" stroke="{LAPIS_D}" stroke-width="6" fill="none" stroke-linecap="round"/>
<path d="M104 72 Q118 66 130 74" stroke="{LAPIS_D}" stroke-width="6" fill="none" stroke-linecap="round"/>
<!-- big eyes with kohl wings -->
<path d="M60 88 Q75 72 90 86 Q75 102 60 88 Z" fill="#FFFFFF" stroke="{K}" stroke-width="4" stroke-linejoin="round"/>
<path d="M102 86 Q117 72 132 88 Q117 102 102 86 Z" fill="#FFFFFF" stroke="{K}" stroke-width="4" stroke-linejoin="round"/>
<circle cx="76" cy="87" r="8.5" fill="{K}"/><circle cx="116" cy="87" r="8.5" fill="{K}"/>
<circle cx="73" cy="83.5" r="3.2" fill="#FFFFFF"/><circle cx="113" cy="83.5" r="3.2" fill="#FFFFFF"/>
<circle cx="79" cy="90" r="1.5" fill="#FFFFFF"/><circle cx="119" cy="90" r="1.5" fill="#FFFFFF"/>
<path d="M60 88 L50 92" stroke="{K}" stroke-width="4.5" stroke-linecap="round"/>
<path d="M132 88 L142 92" stroke="{K}" stroke-width="4.5" stroke-linecap="round"/>

<!-- cheeks, nose, smile -->
<ellipse cx="64" cy="108" rx="8" ry="5" fill="#F07C5A" opacity=".45"/>
<ellipse cx="128" cy="108" rx="8" ry="5" fill="#F07C5A" opacity=".45"/>
<path d="M93 100 Q96 106 99 100" stroke="#A8661A" stroke-width="3" fill="none" stroke-linecap="round"/>
<path d="M82 116 Q96 128 110 116" stroke="{K}" stroke-width="4.5" fill="#B8402A" stroke-linejoin="round" stroke-linecap="round"/>
<path d="M88 120 Q96 124 104 120" stroke="#F3A08A" stroke-width="2.5" fill="none" stroke-linecap="round"/>

<!-- braided beard -->
<path d="M88 140 H104 L106 166 Q96 174 86 166 Z" fill="{LAPIS}" stroke="{K}" stroke-width="4" stroke-linejoin="round"/>
''' + "".join(f'<path d="M88 {y} L96 {y + 5} L104 {y}" stroke="#F2C14E" stroke-width="2.6" fill="none"/>' for y in (146, 154, 162)) + f'''

<!-- cobra and vulture on the brow -->
<path d="M90 50 Q86 30 96 22 Q106 30 102 50 Z" fill="{TQ}" stroke="{K}" stroke-width="3.5" stroke-linejoin="round"/>
<circle cx="93" cy="34" r="2" fill="{CARN}"/><circle cx="99" cy="34" r="2" fill="{CARN}"/>
<path d="M96 22 Q96 14 100 12" stroke="{K}" stroke-width="3" fill="none" stroke-linecap="round"/>
'''
