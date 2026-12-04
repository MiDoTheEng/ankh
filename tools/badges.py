"""Function badges: a small lapis disc with a gold rim and a modern pictogram at the
bottom-right of each icon, so you can tell what the app does at a glance."""
import io, os, subprocess, sys
from PIL import Image

# Pictograms on a 24x24 grid, drawn as cream strokes (s) or fills (f)
def s(d, w=2.0):
    return f'<path d="{d}" fill="none" stroke="#FBEFD0" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"/>'
def f(d):
    return f'<path d="{d}" fill="#FBEFD0"/>'

PHONE = "M20.01 15.38c-1.23 0-2.42-.2-3.53-.56-.35-.12-.74-.03-1.01.24l-1.57 1.97c-2.83-1.35-5.48-3.9-6.89-6.83l1.95-1.66c.27-.28.35-.67.24-1.02-.37-1.11-.56-2.3-.56-3.53 0-.54-.45-.99-.99-.99H4.19C3.65 3 3 3.24 3 3.99 3 13.28 10.73 21 20.01 21c.71 0 .99-.63.99-1.18v-3.45c0-.54-.45-.99-.99-.99z"

P = {
 "clock": s("M12 3a9 9 0 1 0 0.01 0Z") + s("M12 7v5l3.5 2"),
 "phone": f(PHONE),
 "message": s("M4 5h16v11H10l-5 4v-4H4z"),
 "chat": s("M3 4h12v8H8l-4 3v-3H3z") + s("M18 8h3v8h-1v3l-4-3h-5v-2"),
 "camera": s("M3 8h4l2-3h6l2 3h4v11H3z") + s("M12 10a3.5 3.5 0 1 0 0.01 0Z"),
 "image": s("M3 5h18v14H3z") + s("M5 17l5-6 3 4 2-2 4 4") + f("M16 7.5a1.6 1.6 0 1 0 0.01 0Z"),
 "gear": f("M12.00 4.20 L14.05 1.70 L16.02 2.30 L16.33 5.51 L17.52 6.48 L20.73 6.17 L21.70 7.98 L19.65 10.48 L19.80 12.00 L22.30 14.05 L21.70 16.02 L18.49 16.33 L17.52 17.52 L17.83 20.73 L16.02 21.70 L13.52 19.65 L12.00 19.80 L9.95 22.30 L7.98 21.70 L7.67 18.49 L6.48 17.52 L3.27 17.83 L2.30 16.02 L4.35 13.52 L4.20 12.00 L1.70 9.95 L2.30 7.98 L5.51 7.67 L6.48 6.48 L6.17 3.27 L7.98 2.30 L10.48 4.35Z") + s("M12 8.6a3.4 3.4 0 1 0 0.01 0Z"),
 "search": s("M10.5 4a6.5 6.5 0 1 0 0.01 0Z") + s("M15.5 15.5 21 21", 2.6),
 "globe": s("M12 3a9 9 0 1 0 0.01 0Z") + s("M12 3c-5 5-5 13 0 18M12 3c5 5 5 13 0 18M3 12h18"),
 "mail": s("M3 6h18v12H3z") + s("M3 7l9 6.5L21 7"),
 "pin": s("M12 21s-6.5-6.2-6.5-11.2a6.5 6.5 0 0 1 13 0C18.5 14.8 12 21 12 21z") + f("M12 7.5a2.3 2.3 0 1 0 0.01 0Z"),
 "calendar": s("M4 5h16v15H4zM4 10h16M8 3v4M16 3v4") + f("M7 13h3v3H7z"),
 "play": s("M3 6h18v12H3z") + f("M10 9l5 3-5 3z"),
 "tv": s("M3 5h18v12H3zM8 21h8M12 17v4") + f("M10 8.5l4.5 2.5-4.5 2.5z"),
 "music": s("M9 18V6l10-2v12") + f("M7 15.5a2.5 2.5 0 1 0 0.01 0ZM17 13.5a2.5 2.5 0 1 0 0.01 0Z"),
 "bag": s("M5 8h14l-1 13H6zM9 8V6a3 3 0 0 1 6 0v2"),
 "apps": s("M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h6v6h-6z"),
 "person": f("M12 3a4.2 4.2 0 1 0 0.01 0Z") + f("M4 21.5a8 8 0 0 1 16 0Z"),
 "people": f("M9 4a3.4 3.4 0 1 0 0.01 0ZM2 20a7 7 0 0 1 14 0Z") + f("M16.5 5a2.8 2.8 0 1 0 0.01 0ZM17 20a6.5 6.5 0 0 0-2-4.6 5.5 5.5 0 0 1 7.5 4.6Z"),
 "calculator": s("M6 2.5h12v19H6zM8.5 5h7v4h-7z") + f("M8.5 12h2v2h-2zM13.5 12h2v2h-2zM8.5 16h2v2h-2zM13.5 16h2v2h-2z"),
 "heart": f("M12 20.5s-8-4.8-8-10.6A4.5 4.5 0 0 1 12 7.2a4.5 4.5 0 0 1 8 2.7c0 5.8-8 10.6-8 10.6z"),
 "pulse": s("M2 12h4l2.5-6 4 12 2.5-6H22"),
 "sparkle": f("M12 2l2.2 7.8L22 12l-7.8 2.2L12 22l-2.2-7.8L2 12l7.8-2.2z"),
 "weather": s("M8 4v1.5M3.5 8.5H5M4.8 4.8l1 1M12.2 4.8l-1 1") + s("M8 7a3 3 0 0 0-2.7 4.3") + s("M8 19h10a3.5 3.5 0 0 0 0-7 5 5 0 0 0-9.5-1A4 4 0 0 0 8 19z"),
 "mic": s("M9 3h6v11H9z") + s("M5.5 11a6.5 6.5 0 0 0 13 0M12 17.5V21M8.5 21h7"),
 "folder": s("M3 6h6l2 2.5h10V19H3z"),
 "cloud": s("M7 19h11a4.5 4.5 0 0 0 .5-9 6.5 6.5 0 0 0-12.5 1.5A3.8 3.8 0 0 0 7 19z"),
 "book": s("M4 5a2 2 0 0 1 2-2h13v15H6a2 2 0 0 0-2 2zM4 20a2 2 0 0 0 2 2h13v-4"),
 "note": s("M5 3h10l4 4v14H5zM15 3v4h4M8 11h8M8 15h8M8 19h5"),
 "wallet": s("M3 7h18v13H3zM16 12.5h5v3h-5zM5 7l11-4 1.5 4"),
 "bank": s("M3 9.5 12 4l9 5.5zM5.5 11v7M10 11v7M14 11v7M18.5 11v7M3 20.5h18"),
 "plane": f("M21 15.5v-2l-8-5V3.8a1.3 1.3 0 0 0-2.6 0v4.7l-8 5v2l8-2.5v5l-2 1.5V21l3.3-1 3.3 1v-1.5l-2-1.5v-5z"),
 "bed": s("M3 19V6M3 14h18v5M21 14v-2.5a3 3 0 0 0-3-3h-7V14") + f("M7 9a2.2 2.2 0 1 0 0.01 0Z"),
 "house": s("M3.5 11 12 3.5l8.5 7.5M5.5 9.5V20h13V9.5M10 20v-5h4v5"),
 "signal": f("M3 17h3v4H3zM8.5 13h3v8h-3zM14 9h3v12h-3zM19.5 4h3v17h-3z"),
 "gamepad": s("M7 8h10a4.5 4.5 0 0 1 4.5 4.5V16a2.5 2.5 0 0 1-4.4 1.6L15 15H9l-2.1 2.6A2.5 2.5 0 0 1 2.5 16v-3.5A4.5 4.5 0 0 1 7 8zM7.5 10.5v4M5.5 12.5h4") + f("M15.5 11a1.1 1.1 0 1 0 .01 0ZM17.8 13.3a1.1 1.1 0 1 0 .01 0Z"),
 "dumbbell": s("M6.5 6.5v11M17.5 6.5v11M3.5 9v6M20.5 9v6M6.5 12h11", 2.6),
 "car": s("M4 16.5V12l2.2-5.5h11.6L20 12v4.5zM4 12h16") + f("M7.5 15.8a2 2 0 1 0 .01 0ZM16.5 15.8a2 2 0 1 0 .01 0Z"),
 "food": s("M7 3v7.5M5 3v5a2 2 0 0 0 4 0V3M7 10.5V21M17 21V3c-2.5 1.5-3.5 5-3.5 9H17"),
 "shield": s("M12 3l8 3v6c0 5-3.5 8.2-8 9.3C7.5 20.2 4 17 4 12V6z") + s("M8.5 12l2.5 2.5 4.5-5"),
 "idcard": s("M3 5h18v14H3zM14 10h4M14 14h4") + s("M8.5 8.5a2 2 0 1 0 .01 0ZM5.5 16.5a3 3 0 0 1 6 0"),
 "gov": s("M4 20.5h16M6 20.5V12M10 20.5V12M14 20.5V12M18 20.5V12M4.5 12h15M6.5 12a5.5 5.5 0 0 1 11 0M12 6.5V3l3 1-3 1"),
 "translate": s("M3 5h10v7H7l-3 2.5V12H3z") + s("M15 9h6v7h-1v2.5L17 16h-5v-2"),
 "send": s("M3 11 21 3l-6.5 18-3.5-7.5zM11 13.5 21 3"),
 "hash": s("M9.5 3 7.5 21M16.5 3l-2 18M4 8.5h17M3 15.5h17"),
 "briefcase": s("M3 8h18v12H3zM9 8V5h6v3M3 13h18"),
 "video": s("M3 7h12v10H3zM15 10.5l6-3.5v10l-6-3.5z"),
 "flashlight": s("M8 3h8v4l-2 3v11h-4V10L8 7zM8 7h8"),
 "headphones": s("M4 16v-3.5a8 8 0 0 1 16 0V16") + f("M3 14h4v7H3zM17 14h4v7h-4z"),
 "watch": s("M7.5 6.5h9v11h-9zM9 6.5l1-3.5h4l1 3.5M9 17.5l1 3.5h4l1-3.5M12 10v2.5l1.5 1"),
 "dots": f("M6 6a1.8 1.8 0 1 0 .01 0ZM12 6a1.8 1.8 0 1 0 .01 0ZM18 6a1.8 1.8 0 1 0 .01 0ZM6 12a1.8 1.8 0 1 0 .01 0ZM12 12a1.8 1.8 0 1 0 .01 0ZM18 12a1.8 1.8 0 1 0 .01 0ZM6 18a1.8 1.8 0 1 0 .01 0ZM12 18a1.8 1.8 0 1 0 .01 0ZM18 18a1.8 1.8 0 1 0 .01 0Z"),
 "palette": s("M12 3a9 9 0 0 0 0 18c1.5 0 2-1 1.5-2-.6-1.2.2-2.5 1.6-2.5H17a4 4 0 0 0 4-4c0-5-4-9.5-9-9.5z") + f("M7.5 11a1.4 1.4 0 1 0 .01 0ZM10 7a1.4 1.4 0 1 0 .01 0ZM15 7.5a1.4 1.4 0 1 0 .01 0Z"),
 "lens": s("M3 8V3h5M16 3h5v5M21 16v5h-5M8 21H3v-5") + s("M12 8.5a3.5 3.5 0 1 0 .01 0Z"),
 "chatdots": s("M12 3.5c-5 0-9 3.4-9 7.6 0 2.4 1.3 4.5 3.3 5.9L5.5 21l4.4-2.3c.7.1 1.4.2 2.1.2 5 0 9-3.4 9-7.6S17 3.5 12 3.5z") + f("M8 9.8a1.4 1.4 0 1 0 .01 0ZM12 9.8a1.4 1.4 0 1 0 .01 0ZM16 9.8a1.4 1.4 0 1 0 .01 0Z"),
 "download": s("M12 3v12M7 10l5 5 5-5M4 20h16"),
}

# icon -> pictogram (icons not listed get no badge: pharaoh portraits, gods, your own apps)
BADGE = {
 "phone": "phone", "messages": "message", "whatsapp": "chatdots", "telegram": "send", "chat": "chat",
 "eye": "camera", "gallery": "image", "nefertiti": "image", "lotus": "image", "instagram": "image",
 "tut": "person", "settings": "gear", "clock": "clock", "calendar": "calendar", "calculator": "calculator",
 "files": "folder", "drive": "cloud", "weather": "weather", "notes": "note", "recorder": "mic", "mic": "mic",
 "nothing": "dots", "earbuds": "headphones", "watch": "watch", "search": "search", "browser": "globe",
 "mail": "mail", "maps": "pin", "video": "tv", "music_yt": "music", "spotify": "music", "music": "music",
 "store": "apps", "lens": "lens", "translate": "translate", "wallet": "wallet", "meet": "video",
 "fitness": "heart", "strava": "pulse", "gym": "dumbbell", "facebook": "people", "x": "hash",
 "snapchat": "image", "linkedin": "briefcase", "netflix": "play", "star": "sparkle", "ibis": "sparkle",
 "chariot": "car", "food": "food", "bag": "bag", "bank": "bank", "scroll": "book", "torch": "flashlight",
 "sphinx": "shield", "games": "gamepad", "government": "gov", "identity": "idcard", "home": "house",
 "hotel": "bed", "flights": "plane", "telecom": "signal", "owl": "translate", "iconpack": "palette",
}

def badge_svg(pict, px):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{px}" height="{px}" viewBox="0 0 32 32">'
            '<defs><linearGradient id="r" x1="0" y1="0" x2="1" y2="1">'
            '<stop offset="0" stop-color="#FFF0B8"/><stop offset=".5" stop-color="#D9A541"/><stop offset="1" stop-color="#8C5A10"/>'
            '</linearGradient><radialGradient id="b" cx=".35" cy=".3" r=".8">'
            '<stop offset="0" stop-color="#2D57B0"/><stop offset="1" stop-color="#132A63"/></radialGradient></defs>'
            '<circle cx="16" cy="16" r="15.2" fill="#1A120B"/>'
            '<circle cx="16" cy="16" r="14" fill="url(#b)" stroke="url(#r)" stroke-width="2.2"/>'
            f'<g transform="translate(6.4 6.4) scale(.8)">{P[pict]}</g></svg>')

def apply(png_path, pict):
    im = Image.open(png_path).convert("RGBA")
    W = im.width
    # shrink the glyph a little and nudge it up-left to make room for the badge
    g = im.resize((int(W * 0.86), int(W * 0.86)), Image.LANCZOS)
    out = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    out.alpha_composite(g, (int(W * 0.03), int(W * 0.02)))
    bpx = int(W * 0.40)
    p = subprocess.run(["rsvg-convert"], input=badge_svg(pict, bpx).encode(), capture_output=True, check=True)
    b = Image.open(io.BytesIO(p.stdout)).convert("RGBA")
    out.alpha_composite(b, (W - bpx - int(W * 0.01), W - bpx - int(W * 0.01)))
    out.save(png_path)

def build(res):
    d = os.path.join(res, "drawable-nodpi")
    for name, pict in BADGE.items():
        p = os.path.join(d, name + ".png")
        if os.path.exists(p):
            apply(p, pict)

if __name__ == "__main__":
    build(sys.argv[1])
