# Ankh — Egyptian icon pack

Icons drawn after real ancient Egyptian art — hieroglyph forms, tomb-painting colours and Tutankhamun’s gold and lapis jewelry, with pharaoh portraits (Tutankhamun's mask, Nefertiti, the Sphinx). No tiles or circles: each icon stands on its own.

**Apply on Nothing Phone:** long-press the home screen → Wallpaper & style → Icon pack → Ankh.

Works with any launcher that takes ADW/Nova-style icon packs.

## Regenerate the icons
```
python3 tools/build_project.py .
```
Glyphs are in `tools/glyphs.py`, app → icon mapping in `tools/mapping.py`.
Requires `rsvg-convert`. GitHub Actions builds the signed APK on every push.
