"""Real hieroglyphs from Noto Sans Egyptian Hieroglyphs (SIL Open Font License 1.1).
Turns a Gardiner sign (e.g. "S034") into an SVG path fitted to the 192 icon box."""
import unicodedata
from fontTools.ufoLib import UFOReader
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.boundsPen import BoundsPen

UFO = None
_gs = None

def _glyphset(path):
    global _gs
    if _gs is None:
        _gs = UFOReader(path).getGlyphSet()
    return _gs

def sign(gardiner, ufo, box=(28, 28, 164, 164), with_scale=False):
    """Return (svg path d, transform) of the sign scaled to fit box (x0, y0, x1, y1)."""
    gs = _glyphset(ufo)
    name = "u%04X" % ord(unicodedata.lookup("EGYPTIAN HIEROGLYPH " + gardiner))
    g = gs[name]
    bp = BoundsPen(gs); g.draw(bp)
    xmin, ymin, xmax, ymax = bp.bounds
    sp = SVGPathPen(gs); g.draw(sp)
    x0, y0, x1, y1 = box
    s = min((x1 - x0) / (xmax - xmin), (y1 - y0) / (ymax - ymin))
    w, h = (xmax - xmin) * s, (ymax - ymin) * s
    ox = x0 + ((x1 - x0) - w) / 2
    oy = y0 + ((y1 - y0) - h) / 2
    # font units are y-up: flip
    tf = f"translate({ox - xmin * s:.2f} {oy + ymax * s:.2f}) scale({s:.5f} {-s:.5f})"
    return (sp.getCommands(), tf, s) if with_scale else (sp.getCommands(), tf)
