"""Generates the Giphierto redesign mock SVGs (light + dark).

Usage (from the repo root):
    python3 design/redesign/tools/gen_mocks.py design/redesign/mocks [debug_dir]
"""

import os
import sys
from html import escape

OUT = sys.argv[1]
os.makedirs(OUT, exist_ok=True)

FONT = "Inter, 'Plus Jakarta Sans', Roboto, 'Helvetica Neue', Arial, sans-serif"
W, H = 360, 780

LIGHT = dict(
    name="Light",
    primary="#6A3DE8", onPrimary="#FFFFFF", primaryContainer="#E9DDFF", onPrimaryContainer="#22005D",
    secondary="#C2185B", onSecondary="#FFFFFF", secondaryContainer="#FFD9E2", onSecondaryContainer="#3E0019",
    tertiary="#00687A", onTertiary="#FFFFFF", tertiaryContainer="#A9EDFF", onTertiaryContainer="#001F26",
    error="#BA1A1A", onError="#FFFFFF", errorContainer="#FFDAD6", onErrorContainer="#410002",
    background="#FCF8FF", surface="#FCF8FF", onSurface="#1C1B20", onSurfaceVariant="#49454F",
    surfaceContainerLowest="#FFFFFF", surfaceContainerLow="#F6F2FA", surfaceContainer="#F1ECF4",
    surfaceContainerHigh="#EBE6EE", surfaceContainerHighest="#E5E1E9",
    outline="#7A757F", outlineVariant="#CAC4CF", inverseSurface="#313036", inversePrimary="#CBBEFF", scrim="#000000",
    skeleton="#E5E1E9", skeletonHi="#F1ECF4",
)

DARK = dict(
    name="Dark",
    primary="#CBBEFF", onPrimary="#2D0A8C", primaryContainer="#4A23C4", onPrimaryContainer="#E9DDFF",
    secondary="#FFB1C8", onSecondary="#650033", secondaryContainer="#8E1550", onSecondaryContainer="#FFD9E2",
    tertiary="#54D7F3", onTertiary="#003640", tertiaryContainer="#004E5C", onTertiaryContainer="#A9EDFF",
    error="#FFB4AB", onError="#690005", errorContainer="#93000A", onErrorContainer="#FFDAD6",
    background="#0F0D15", surface="#0F0D15", onSurface="#E6E1E9", onSurfaceVariant="#CAC4CF",
    surfaceContainerLowest="#0A0910", surfaceContainerLow="#17151D", surfaceContainer="#1C1A22",
    surfaceContainerHigh="#26242D", surfaceContainerHighest="#312F38",
    outline="#948F99", outlineVariant="#49454F", inverseSurface="#E6E1E9", inversePrimary="#6A3DE8", scrim="#000000",
    skeleton="#26242D", skeletonHi="#312F38",
)

# GIF placeholder gradients (stand-ins for real media)
MEDIA = [
    ("#FF6B9D", "#FFB86B"), ("#7C4DFF", "#00D4FF"), ("#00C9A7", "#C4FF61"), ("#FF5E62", "#FF9966"),
    ("#6A82FB", "#FC5C7D"), ("#11998E", "#38EF7D"), ("#F7971E", "#FFD200"), ("#8E2DE2", "#4A00E0"),
    ("#FC466B", "#3F5EFB"), ("#00B4DB", "#0083B0"), ("#F953C6", "#B91D73"), ("#43C6AC", "#191654"),
]


def defs():
    out = ["<defs>"]
    out.append(
        '<linearGradient id="brand" x1="0" y1="0" x2="1" y2="0">'
        '<stop offset="0" stop-color="#7C4DFF"/><stop offset="0.55" stop-color="#FF4D8D"/>'
        '<stop offset="1" stop-color="#FFB547"/></linearGradient>'
    )
    for i, (a, b) in enumerate(MEDIA):
        out.append(
            f'<linearGradient id="m{i}" x1="0" y1="0" x2="1" y2="1">'
            f'<stop offset="0" stop-color="{a}"/><stop offset="1" stop-color="{b}"/></linearGradient>'
        )
    out.append(
        '<linearGradient id="scrim" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0.35" stop-color="#000" stop-opacity="0"/>'
        '<stop offset="1" stop-color="#000" stop-opacity="0.72"/></linearGradient>'
    )
    out.append(
        '<linearGradient id="scrimTop" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0" stop-color="#000" stop-opacity="0.45"/>'
        '<stop offset="0.3" stop-color="#000" stop-opacity="0"/>'
        '<stop offset="0.6" stop-color="#000" stop-opacity="0"/>'
        '<stop offset="1" stop-color="#000" stop-opacity="0.75"/></linearGradient>'
    )
    out.append(
        '<linearGradient id="fadeTop" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0" stop-color="#000" stop-opacity="0.5"/>'
        '<stop offset="1" stop-color="#000" stop-opacity="0"/></linearGradient>'
    )
    out.append(f'<clipPath id="phone"><rect width="{W}" height="{H}" rx="36"/></clipPath>')
    out.append("</defs>")
    return "".join(out)


# ---------- primitives ----------

def text(x, y, s, size=14, weight=400, fill="#000", anchor="start", opacity=1, ls=0):
    op = f' opacity="{opacity}"' if opacity != 1 else ""
    sp = f' letter-spacing="{ls}"' if ls else ""
    return (
        f'<text x="{x}" y="{y}" font-family="{FONT}" font-size="{size}" font-weight="{weight}" '
        f'fill="{fill}" text-anchor="{anchor}"{op}{sp}>{escape(s)}</text>'
    )


def rect(x, y, w, h, fill, r=0, stroke=None, sw=1, opacity=1):
    st = f' stroke="{stroke}" stroke-width="{sw}"' if stroke else ""
    op = f' opacity="{opacity}"' if opacity != 1 else ""
    return f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{r}" fill="{fill}"{st}{op}/>'


def circle(cx, cy, r, fill, stroke=None, sw=1, opacity=1):
    st = f' stroke="{stroke}" stroke-width="{sw}"' if stroke else ""
    op = f' opacity="{opacity}"' if opacity != 1 else ""
    return f'<circle cx="{cx}" cy="{cy}" r="{r}" fill="{fill}"{st}{op}/>'


def text_width(s, size, weight=400):
    factor = 0.5 if weight < 600 else 0.54
    return len(s) * size * factor


# ---------- icons (24dp grid, drawn centered on cx, cy) ----------

def icon(name, cx, cy, color, size=24, filled=False):
    s = size / 24
    g = f'<g transform="translate({cx - 12 * s},{cy - 12 * s}) scale({s})" fill="none" stroke="{color}" ' \
        f'stroke-width="2" stroke-linecap="round" stroke-linejoin="round">'
    p = {
        "search": '<circle cx="11" cy="11" r="6.5"/><path d="M16 16l4.5 4.5"/>',
        "home": '<path d="M4 10.5L12 4l8 6.5V20H14.5v-5.5h-5V20H4z"/>',
        "explore": '<circle cx="12" cy="12" r="8.5"/><path d="M15.5 8.5l-2 5-5 2 2-5z"/>',
        "heart": '<path d="M12 20s-7.5-4.6-7.5-10A4.3 4.3 0 0 1 12 7.4 4.3 4.3 0 0 1 19.5 10C19.5 15.4 12 20 12 20z"/>',
        "settings": '<circle cx="12" cy="12" r="3"/><path d="M12 3v2.5M12 18.5V21M3 12h2.5M18.5 12H21'
                    'M5.6 5.6l1.8 1.8M16.6 16.6l1.8 1.8M5.6 18.4l1.8-1.8M16.6 7.4l1.8-1.8"/>',
        "back": '<path d="M19 12H5M11 6l-6 6 6 6"/>',
        "close": '<path d="M6 6l12 12M18 6L6 18"/>',
        "share": '<circle cx="17.5" cy="6" r="2.5"/><circle cx="6.5" cy="12" r="2.5"/><circle cx="17.5" cy="18" r="2.5"/>'
                 '<path d="M8.7 10.8l6.6-3.6M8.7 13.2l6.6 3.6"/>',
        "link": '<path d="M10 14a4 4 0 0 0 5.7 0l3-3a4 4 0 0 0-5.7-5.7l-1 1"/><path d="M14 10a4 4 0 0 0-5.7 0l-3 3'
                'a4 4 0 0 0 5.7 5.7l1-1"/>',
        "more": '<circle cx="12" cy="5.5" r="0.6"/><circle cx="12" cy="12" r="0.6"/><circle cx="12" cy="18.5" r="0.6"/>',
        "clock": '<circle cx="12" cy="12" r="8.5"/><path d="M12 7.5V12l3 2"/>',
        "trend": '<path d="M3 17l6-6 4 4 8-8"/><path d="M15 7h6v6"/>',
        "flame": '<path d="M12 21c-3.9 0-6.5-2.6-6.5-6.2 0-3.4 2.6-5.4 3.6-8.3.8 1.6 1.9 2.6 2.9 3 .3-2.8 1.6-4.9 3.4-6.5'
                 '.2 3.4 3.1 5.9 3.1 10 0 4.6-2.7 8-6.5 8z"/>',
        "arrowUL": '<path d="M17 17L7 7M7 15V7h8"/>',
        "chevDown": '<path d="M6 9l6 6 6-6"/>',
        "chevRight": '<path d="M9 6l6 6-6 6"/>',
        "check": '<path d="M5 12.5l4.5 4.5L19 7.5"/>',
        "sort": '<path d="M4 7h11M4 12h8M4 17h5M18 6v12M15 15l3 3 3-3"/>',
        "grid": '<rect x="4" y="4" width="7" height="7" rx="1.5"/><rect x="13" y="4" width="7" height="7" rx="1.5"/>'
                '<rect x="4" y="13" width="7" height="7" rx="1.5"/><rect x="13" y="13" width="7" height="7" rx="1.5"/>',
        "wifiOff": '<path d="M3 3l18 18M8.5 16.5a5 5 0 0 1 7 0M5 12.6a10 10 0 0 1 4-2.4M19 12.6a10 10 0 0 0-3-2'
                   'M2 9a15 15 0 0 1 4.5-2.8M22 9a15 15 0 0 0-10-3.8"/><circle cx="12" cy="20" r="0.6"/>',
        "sparkle": '<path d="M12 3l1.8 5.2L19 10l-5.2 1.8L12 17l-1.8-5.2L5 10l5.2-1.8z"/>',
        "mic": '<rect x="9" y="3" width="6" height="11" rx="3"/><path d="M5.5 11a6.5 6.5 0 0 0 13 0M12 17.5V21"/>',
        "verified": '<path d="M7 12.5l3 3 7-7"/>',
        "shuffle": '<path d="M3 7h3.5c4 0 6 10 10 10H21M3 17h3.5c1.6 0 2.8-1.5 3.8-3.4M14 7.2C14.7 7 15.6 7 16.5 7H21'
                   'M18 4l3 3-3 3M18 14l3 3-3 3"/>',
        "image": '<rect x="3.5" y="4.5" width="17" height="15" rx="3"/><circle cx="9" cy="10" r="1.8"/>'
                 '<path d="M20.5 16l-5-5-9 8.5"/>',
    }[name]
    if filled and name == "heart":
        p = p.replace("<path ", f'<path fill="{color}" ')
    if name == "more":
        p = p.replace("<circle ", f'<circle fill="{color}" ')
    return g + p + "</g>"


# ---------- building blocks ----------

def media(x, y, w, h, i, r=14, badge=None):
    out = [rect(x, y, w, h, f"url(#m{i % len(MEDIA)})", r)]
    # soft blobs to suggest motion/content
    out.append(circle(x + w * 0.72, y + h * 0.32, min(w, h) * 0.22, "#FFFFFF", opacity=0.18))
    out.append(circle(x + w * 0.3, y + h * 0.75, min(w, h) * 0.14, "#FFFFFF", opacity=0.12))
    if badge:
        out.append(badge)
    return "".join(out)


def status_bar(t, light_icons=False):
    c = "#FFFFFF" if light_icons else t["onSurface"]
    return "".join([
        text(28, 26, "9:41", 14, 600, c),
        rect(286, 15, 16, 11, c, 2),
        f'<path d="M310 26l9-11v11z" fill="{c}"/>',
        rect(326, 15, 20, 11, "none", 3, c, 1.5),
        rect(328.5, 17.5, 13, 6, c, 1.5),
    ])


def gesture(t, light=False):
    c = "#FFFFFF" if light else t["onSurface"]
    return rect(W / 2 - 54, H - 10, 108, 4, c, 2, opacity=0.45)


def nav_bar(t, selected):
    y = H - 84
    out = [rect(0, y, W, 84, t["surfaceContainer"])]
    items = [("home", "Home"), ("explore", "Explore"), ("search", "Search"), ("heart", "Saved")]
    cw = W / len(items)
    for idx, (ic, label) in enumerate(items):
        cx = cw * idx + cw / 2
        sel = idx == selected
        if sel:
            out.append(rect(cx - 32, y + 12, 64, 32, t["primaryContainer"], 16))
        col = t["onPrimaryContainer"] if sel else t["onSurfaceVariant"]
        out.append(icon(ic, cx, y + 28, col, 22, filled=sel))
        out.append(text(cx, y + 62, label, 12, 700 if sel else 500, t["onSurface"] if sel else t["onSurfaceVariant"],
                        "middle"))
    out.append(gesture(t))
    return "".join(out)


def chip(x, y, label, t, selected=False, leading=None, trailing=None, h=32, tonal=False):
    pad = 14
    lw = text_width(label, 13, 600)
    w = pad * 2 + lw + (22 if leading else 0) + (24 if trailing else 0)
    if selected:
        bg, fg, stroke = t["primary"], t["onPrimary"], None
    elif tonal:
        bg, fg, stroke = t["secondaryContainer"], t["onSecondaryContainer"], None
    else:
        bg, fg, stroke = "none", t["onSurface"], t["outlineVariant"]
    out = [rect(x, y, w, h, bg, h / 2, stroke, 1)]
    cx = x + pad
    if leading:
        out.append(icon(leading, cx + 8, y + h / 2, fg, 16, filled=selected))
        cx += 22
    out.append(text(cx, y + h / 2 + 4.5, label, 13, 600, fg))
    if trailing:
        out.append(icon(trailing, cx + lw + 14, y + h / 2, fg, 16))
    return "".join(out), w


def chip_row(x, y, labels, t, gap=8, max_x=W, **kw):
    out = []
    for lbl in labels:
        if isinstance(lbl, tuple):
            lbl, extra = lbl
        else:
            extra = {}
        args = {**kw, **extra}
        s, w = chip(x, y, lbl, t, **args)
        out.append(s)
        x += w + gap
        if x > max_x:
            break
    return "".join(out)


def stagger_grid(x0, y0, y_max, t, cols=2, gap=8, width=W - 32, start=0, heights=None, badge_fn=None, r=14):
    heights = heights or [210, 150, 180, 240, 130, 200, 170, 220, 150, 190, 230, 160]
    cw = (width - gap * (cols - 1)) / cols
    col_y = [y0] * cols
    out = []
    i = 0
    while min(col_y) < y_max and i < 30:
        c = col_y.index(min(col_y))
        h = heights[(i + start) % len(heights)]
        x = x0 + c * (cw + gap)
        badge = badge_fn(x, col_y[c], cw, h, i) if badge_fn else None
        out.append(media(x, col_y[c], cw, h, i + start, r, badge))
        col_y[c] += h + gap
        i += 1
    return "".join(out)


def chip_flow(x0, y0, labels, t, right=W - 16, gap=8, row_h=42, **kw):
    out, x, y = [], x0, y0
    for lbl in labels:
        w = 28 + text_width(lbl, 13, 600) + (22 if kw.get("leading") else 0)
        if x + w > right and x > x0:
            x, y = x0, y + row_h
        s, w = chip(x, y, lbl, t, **kw)
        out.append(s)
        x += w + gap
    return "".join(out)


def search_field(x, y, w, t, value=None, placeholder="Search GIPHY", focused=False, h=52, leading="search"):
    out = [rect(x, y, w, h, t["surfaceContainerHigh"], h / 2,
                t["primary"] if focused else None, 2 if focused else 1)]
    out.append(icon(leading, x + 26, y + h / 2, t["onSurface"] if leading == "back" else t["onSurfaceVariant"], 22))
    if value:
        out.append(text(x + 52, y + h / 2 + 5.5, value, 16, 500, t["onSurface"]))
        if focused:
            cx = x + 52 + text_width(value, 16) + 2
            out.append(rect(cx, y + 15, 2, h - 30, t["primary"], 1))
        out.append(icon("close", x + w - 26, y + h / 2, t["onSurfaceVariant"], 20))
    else:
        if focused:
            out.append(rect(x + 52, y + 15, 2, h - 30, t["primary"], 1))
        out.append(text(x + 52 + (6 if focused else 0), y + h / 2 + 5.5, placeholder, 16, 400, t["onSurfaceVariant"]))
        out.append(icon("mic", x + w - 26, y + h / 2, t["onSurfaceVariant"], 20))
    return "".join(out)


def section_header(y, title, t, action=None, lead=None):
    out = []
    x = 16
    if lead:
        out.append(icon(lead, 26, y - 5, t["secondary"], 18))
        x = 42
    out.append(text(x, y, title, 16, 700, t["onSurface"]))
    if action:
        out.append(text(W - 16, y, action, 14, 600, t["primary"], "end"))
    return "".join(out)


def icon_button(cx, cy, name, t, bg=None, fg=None, r=20, filled=False, size=22):
    out = []
    if bg:
        out.append(circle(cx, cy, r, bg))
    out.append(icon(name, cx, cy, fg or t["onSurface"], size, filled))
    return "".join(out)


def keyboard(t, y):
    out = [rect(0, y, W, H - y, t["surfaceContainerHigh"])]
    rows = ["qwertyuiop", "asdfghjkl", "zxcvbnm"]
    ky = y + 12
    kw, kh = 30, 42
    for ri, row in enumerate(rows):
        total = len(row) * kw + (len(row) - 1) * 5
        kx = (W - total) / 2
        for ch in row:
            out.append(rect(kx, ky, kw, kh, t["surfaceContainerLowest"] if t["name"] == "Light" else t["surfaceContainerHighest"], 6))
            out.append(text(kx + kw / 2, ky + 27, ch, 17, 400, t["onSurface"], "middle"))
            kx += kw + 5
        ky += kh + 10
    out.append(rect(10, ky, 60, kh, t["surfaceContainerHighest"], 6))
    out.append(text(40, ky + 26, "?123", 13, 600, t["onSurface"], "middle"))
    out.append(rect(76, ky, 208, kh, t["surfaceContainerLowest"] if t["name"] == "Light" else t["surfaceContainerHighest"], 6))
    out.append(rect(290, ky, 60, kh, t["primary"], 6))
    out.append(icon("search", 320, ky + kh / 2, t["onPrimary"], 20))
    out.append(gesture(t))
    return "".join(out)


def large_title(y, title, t, subtitle=None):
    out = [text(16, y, title, 32, 800, t["onSurface"], ls=-0.5)]
    if subtitle:
        out.append(text(16, y + 24, subtitle, 14, 400, t["onSurfaceVariant"]))
    return "".join(out)


# ---------- screens (each returns the inner SVG for a 360x780 phone) ----------

def scr_home(t):
    out = [rect(0, 0, W, H, t["surface"])]
    out.append(stagger_grid(16, 328, H - 84, t))
    # header (drawn over grid)
    out.append(rect(0, 0, W, 320, t["surface"]))
    out.append(status_bar(t))
    out.append(text(16, 80, "giphierto", 28, 800, "url(#brand)", ls=-0.8))
    out.append(icon_button(324, 70, "settings", t, t["surfaceContainerHigh"]))
    out.append(rect(16, 104, 328, 48, t["surfaceContainerHigh"], 24))
    out.append(icon("search", 42, 128, t["onSurfaceVariant"], 20))
    out.append(text(64, 133, "Search GIFs, stickers, vibes…", 15, 400, t["onSurfaceVariant"]))
    s, _ = chip(16, 168, "GIFs", t, selected=True, leading="check")
    out.append(s)
    s, _ = chip(98, 168, "Stickers", t)
    out.append(s)
    s, _ = chip(254, 168, "PG-13", t, tonal=True, trailing="chevDown")
    out.append(s)
    out.append(section_header(234, "Trending searches", t, lead="flame"))
    out.append(chip_row(16, 246, ["happy friday", "cat", "mood", "wow", "dance"], t, leading="trend"))
    out.append(text(16, 312, "Trending now", 20, 800, t["onSurface"], ls=-0.3))
    out.append(circle(156, 305, 4, t["tertiary"]))
    out.append(text(164, 310, "LIVE", 11, 800, t["tertiary"], ls=1))
    out.append(nav_bar(t, 0))
    return "".join(out)


EXPLORE_CATS = ["Actions", "Adjectives", "Animals", "Anime", "Art & Design", "Cartoons", "Emotions", "Food & Drink"]


def category_card(x, y, w, h, name, sub, i, r=18, big=False):
    out = [media(x, y, w, h, i, r), rect(x, y, w, h, "url(#scrim)", r)]
    if big:
        out.append(rect(x + 16, y + 16, 82, 22, "#FFFFFF", 11, opacity=0.22))
        out.append(text(x + 57, y + 31, "FEATURED", 10, 800, "#FFFFFF", "middle", ls=1))
        out.append(text(x + 16, y + h - 40, name, 26, 800, "#FFFFFF", ls=-0.5))
        out.append(text(x + 16, y + h - 18, sub, 13, 500, "#FFFFFF", opacity=0.85))
    else:
        out.append(text(x + 12, y + h - 30, name, 16, 700, "#FFFFFF"))
        out.append(text(x + 12, y + h - 12, sub, 12, 500, "#FFFFFF", opacity=0.8))
    return "".join(out)


def scr_explore(t):
    out = [rect(0, 0, W, H, t["surface"]), status_bar(t)]
    out.append(large_title(88, "Explore", t, "Browse GIPHY by category"))
    out.append(icon_button(324, 76, "shuffle", t, t["surfaceContainerHigh"]))
    out.append(category_card(16, 132, 328, 168, "Reactions", "32 topics · updated today", 4, 22, big=True))
    y = 312
    for i, name in enumerate(EXPLORE_CATS):
        c = i % 2
        if i and c == 0:
            y += 124
        out.append(category_card(16 + c * 168, y, 160, 116, name, f"{12 + i * 3} topics", i + 5))
    out.append(nav_bar(t, 1))
    return "".join(out)


def scr_category(t):
    out = [rect(0, 0, W, H, t["surface"])]
    out.append(media(0, 0, W, 280, 2, 0))
    out.append(rect(0, 0, W, 280, "url(#scrimTop)"))
    out.append(status_bar(t, light_icons=True))
    out.append(f'<circle cx="36" cy="72" r="20" fill="#000" opacity="0.35"/>')
    out.append(icon("back", 36, 72, "#FFFFFF", 22))
    out.append(f'<circle cx="324" cy="72" r="20" fill="#000" opacity="0.35"/>')
    out.append(icon("share", 324, 72, "#FFFFFF", 20))
    out.append(text(16, 222, "Animals", 36, 800, "#FFFFFF", ls=-0.8))
    out.append(text(16, 250, "48 subcategories · tap one to search", 13, 500, "#FFFFFF", opacity=0.88))
    # body sheet overlapping hero
    out.append(rect(0, 268, W, H - 268, t["surface"], 24))
    out.append(rect(W / 2 - 16, 278, 32, 4, t["outlineVariant"], 2))
    out.append(chip_row(16, 296, [("All", {"selected": True}), "Cats", "Dogs", "Birds", "Wild"], t))
    out.append(section_header(358, "Popular in Animals", t))
    names = ["Cat", "Dog", "Panda", "Sloth", "Otter", "Penguin", "Fox", "Owl", "Corgi", "Bunny", "Duck", "Llama"]
    tw = (328 - 16) / 3
    for i, n in enumerate(names):
        cx = 16 + (i % 3) * (tw + 8)
        cy = 372 + (i // 3) * (tw + 8)
        if cy > H - 84:
            break
        out.append(media(cx, cy, tw, tw, i + 3, 16))
        out.append(rect(cx, cy, tw, tw, "url(#scrim)", 16))
        out.append(text(cx + 10, cy + tw - 12, n, 14, 700, "#FFFFFF"))
    out.append(nav_bar(t, 1))
    return "".join(out)


def scr_search_idle(t):
    out = [rect(0, 0, W, H, t["surface"]), status_bar(t)]
    out.append(search_field(16, 48, 328, t, focused=True))
    out.append(section_header(136, "Recent", t, action="Clear all"))
    for i, q in enumerate(["excited", "thank you", "cat fail"]):
        y = 152 + i * 48
        out.append(icon("clock", 30, y + 24, t["onSurfaceVariant"], 20))
        out.append(text(56, y + 29, q, 16, 400, t["onSurface"]))
        out.append(icon("close", 328, y + 24, t["onSurfaceVariant"], 18))
    out.append(section_header(334, "Trending searches", t, lead="flame"))
    out.append(chip_flow(16, 350, ["happy friday", "good morning", "wow", "mood", "dance", "thank you", "love", "omg"],
                         t, leading="trend"))
    out.append(section_header(500, "Browse categories", t, action="See all"))
    for i, n in enumerate(["Reactions", "Animals", "Sports"]):
        out.append(category_card(16 + i * 152, 516, 140, 92, n, "", i + 6, 16))
    out.append(nav_bar(t, 2))
    return "".join(out)


def scr_search_suggest(t):
    out = [rect(0, 0, W, H, t["surface"]), status_bar(t)]
    out.append(search_field(16, 48, 328, t, value="cat", focused=True, leading="back"))
    sugg = ["cat", "cat dance", "cat vibing", "cat meme", "catjam"]
    for i, s in enumerate(sugg):
        y = 112 + i * 52
        out.append(icon("search", 30, y + 26, t["onSurfaceVariant"], 20))
        out.append(f'<text x="56" y="{y + 31}" font-family="{FONT}" font-size="16" fill="{t["onSurface"]}">'
                   f'<tspan font-weight="800">cat</tspan><tspan font-weight="400">{escape(s[3:])}</tspan></text>')
        out.append(icon("arrowUL", 328, y + 26, t["onSurfaceVariant"], 20))
    out.append(rect(16, 382, 328, 1, t["outlineVariant"]))
    out.append(text(16, 410, "Related tags", 13, 700, t["onSurfaceVariant"], ls=0.3))
    out.append(chip_row(16, 422, ["kitten", "meow", "funny animals", "pets"], t, tonal=True))
    out.append(keyboard(t, 488))
    return "".join(out)


def scr_search_results(t):
    out = [rect(0, 0, W, H, t["surface"])]
    out.append(stagger_grid(16, 252, H - 84, t, start=3))
    out.append(rect(0, 0, W, 244, t["surface"]))
    out.append(status_bar(t))
    out.append(search_field(16, 48, 328, t, value="cat dance", leading="back"))
    s, _ = chip(16, 116, "GIFs", t, selected=True, leading="check")
    out.append(s)
    s, _ = chip(98, 116, "Stickers", t)
    out.append(s)
    s, _ = chip(254, 116, "PG-13", t, tonal=True, trailing="chevDown")
    out.append(s)
    out.append(text(16, 180, "Related", 13, 700, t["onSurfaceVariant"]))
    out.append(chip_row(78, 162, ["kitten", "vibing", "party", "meow"], t, h=28))
    out.append(text(16, 228, "1,204 results", 14, 600, t["onSurfaceVariant"]))
    out.append(icon("grid", 334, 223, t["onSurfaceVariant"], 20))
    out.append(nav_bar(t, 2))
    return "".join(out)


def scr_detail(t):
    out = [rect(0, 0, W, H, t["surface"])]
    out.append(media(0, 0, W, 400, 1, 0))
    out.append(f'<path d="M0 372 Q0 400 28 400 H{W - 28} Q{W} 400 {W} 372 V400 H0z" fill="{t["surface"]}"/>')
    out.append(rect(0, 0, W, 140, "url(#fadeTop)"))
    out.append(status_bar(t, light_icons=True))
    for cx, ic in [(36, "back"), (324, "more")]:
        out.append(f'<circle cx="{cx}" cy="72" r="20" fill="#000" opacity="0.35"/>')
        out.append(icon(ic, cx, 72, "#FFFFFF", 22))
    out.append(rect(16, 352, 58, 24, "#000000", 12, opacity=0.45))
    out.append(text(45, 368, "PG-13", 11, 800, "#FFFFFF", "middle", ls=0.5))
    out.append(rect(82, 352, 46, 24, "#000000", 12, opacity=0.45))
    out.append(text(105, 368, "GIF", 11, 800, "#FFFFFF", "middle", ls=0.5))
    out.append(text(16, 434, "Cat Dance GIF by Mashable", 22, 800, t["onSurface"], ls=-0.4))
    out.append(circle(32, 468, 16, "url(#m8)"))
    out.append(text(56, 466, "@mashable", 14, 700, t["onSurface"]))
    vx = 56 + text_width("@mashable", 14, 700) + 14
    out.append(circle(vx, 461, 8, t["primary"]))
    out.append(icon("verified", vx, 461, t["onPrimary"], 12))
    out.append(text(56, 483, "mashable.com · 2.4k views today", 12, 400, t["onSurfaceVariant"]))
    # actions
    out.append(rect(16, 504, 152, 48, t["primary"], 24))
    out.append(icon("heart", 54, 528, t["onPrimary"], 20, filled=True))
    out.append(text(72, 533, "Saved", 15, 700, t["onPrimary"]))
    for i, ic in enumerate(["share", "link", "image"]):
        cx = 204 + i * 56
        out.append(circle(cx, 528, 24, t["surfaceContainerHigh"]))
        out.append(icon(ic, cx, 528, t["onSurface"], 20))
    out.append(chip_row(16, 572, ["#cat", "#dance", "#vibing", "#friday"], t, h=30))
    out.append(text(16, 642, "More like this", 18, 800, t["onSurface"], ls=-0.3))
    out.append(stagger_grid(16, 658, H, t, start=6))
    out.append(gesture(t))
    return "".join(out)


def scr_quick_sheet(t):
    out = [scr_home(t), rect(0, 0, W, H, "#000000", 0, opacity=0.55)]
    y = 300
    out.append(rect(0, y, W, H - y + 40, t["surfaceContainerLow"], 28))
    out.append(rect(W / 2 - 16, y + 10, 32, 4, t["onSurfaceVariant"], 2, opacity=0.5))
    out.append(media(16, y + 30, 328, 210, 10, 18))
    out.append(text(16, y + 272, "Happy Friday GIF by Studios", 18, 800, t["onSurface"]))
    out.append(text(16, y + 294, "@studios · PG", 13, 400, t["onSurfaceVariant"]))
    labels = [("heart", "Save"), ("share", "Share"), ("link", "Copy link")]
    bw = (328 - 16) / 3
    for i, (ic, lbl) in enumerate(labels):
        bx = 16 + i * (bw + 8)
        sel = i == 0
        out.append(rect(bx, y + 312, bw, 68, t["secondaryContainer"] if sel else t["surfaceContainerHigh"], 18))
        col = t["onSecondaryContainer"] if sel else t["onSurface"]
        out.append(icon(ic, bx + bw / 2, y + 336, col, 22))
        out.append(text(bx + bw / 2, y + 366, lbl, 13, 600, col, "middle"))
    out.append(text(W / 2, y + 420, "Open details", 15, 700, t["primary"], "middle"))
    out.append(icon("chevRight", W / 2 + 56, y + 415, t["primary"], 18))
    out.append(gesture(t))
    return "".join(out)


def scr_saved(t):
    out = [rect(0, 0, W, H, t["surface"])]

    def heart_badge(x, y, w, h, i):
        return (circle(x + w - 20, y + 20, 14, "#000000", opacity=0.35)
                + icon("heart", x + w - 20, y + 20, "#FFFFFF", 16, filled=True))

    out.append(stagger_grid(16, 208, H - 84, t, start=5, badge_fn=heart_badge))
    out.append(rect(0, 0, W, 200, t["surface"]))
    out.append(status_bar(t))
    out.append(large_title(88, "Saved", t))
    out.append(rect(128, 66, 66, 26, t["primaryContainer"], 13))
    out.append(text(161, 84, "24 GIFs", 12, 700, t["onPrimaryContainer"], "middle"))
    out.append(icon_button(324, 76, "sort", t, t["surfaceContainerHigh"]))
    out.append(chip_row(16, 116, [("Recent", {"selected": True, "leading": "check"}), "Oldest", "A–Z"], t))
    out.append(text(16, 188, "Long-press to remove or share", 13, 400, t["onSurfaceVariant"]))
    out.append(nav_bar(t, 3))
    return "".join(out)


def toggle(x, y, on, t):
    if on:
        return rect(x, y, 52, 32, t["primary"], 16) + circle(x + 36, y + 16, 12, t["onPrimary"]) + \
            icon("check", x + 36, y + 16, t["primary"], 14)
    return rect(x, y, 52, 32, t["surfaceContainerHighest"], 16, t["outline"], 2) + circle(x + 16, y + 16, 8, t["outline"])


def scr_settings(t):
    out = [rect(0, 0, W, H, t["surface"]), status_bar(t)]
    out.append(icon_button(36, 72, "back", t))
    out.append(text(68, 79, "Settings", 22, 700, t["onSurface"]))

    def group(y, h):
        return rect(16, y, 328, h, t["surfaceContainerLow"], 20)

    out.append(text(28, 130, "APPEARANCE", 12, 800, t["primary"], ls=1))
    out.append(group(142, 84))
    out.append(text(32, 170, "Theme", 15, 600, t["onSurface"]))
    seg = ["System", "Light", "Dark"]
    sw = 296 / 3
    cid = "seg" + t["name"]
    out.append(f'<clipPath id="{cid}"><rect x="32" y="182" width="296" height="34" rx="17"/></clipPath>')
    out.append(f'<g clip-path="url(#{cid})">')
    for i, s in enumerate(seg):
        sx = 32 + i * sw
        sel = (i == 2) if t["name"] == "Dark" else (i == 1)
        if sel:
            out.append(rect(sx, 182, sw, 34, t["secondaryContainer"]))
        if i:
            out.append(rect(sx, 182, 1, 34, t["outline"]))
    out.append("</g>")
    for i, s in enumerate(seg):
        sx = 32 + i * sw
        sel = (i == 2) if t["name"] == "Dark" else (i == 1)
        if sel:
            out.append(icon("check", sx + 22, 199, t["onSecondaryContainer"], 14))
        out.append(text(sx + sw / 2 + (8 if sel else 0), 204, s, 13, 600,
                        t["onSecondaryContainer"] if sel else t["onSurface"], "middle"))
    out.append(f'<rect x="32" y="182" width="296" height="34" rx="17" fill="none" stroke="{t["outline"]}"/>')

    out.append(text(28, 260, "CONTENT", 12, 800, t["primary"], ls=1))
    out.append(group(272, 228))
    out.append(text(32, 300, "Content rating", 15, 600, t["onSurface"]))
    out.append(text(32, 320, "Applied to trending, search and categories", 12, 400, t["onSurfaceVariant"]))
    out.append(chip_row(32, 332, ["G", "PG", ("PG-13", {"selected": True}), "R"], t))
    out.append(rect(32, 382, 296, 1, t["outlineVariant"]))
    out.append(text(32, 410, "Autoplay GIFs", 15, 600, t["onSurface"]))
    out.append(text(32, 428, "Animate previews in grids", 12, 400, t["onSurfaceVariant"]))
    out.append(toggle(276, 400, True, t))
    out.append(text(32, 462, "Data saver", 15, 600, t["onSurface"]))
    out.append(text(32, 478, "Show stills on mobile data", 12, 400, t["onSurfaceVariant"]))
    out.append(toggle(276, 450, False, t))

    out.append(text(28, 532, "ABOUT", 12, 800, t["primary"], ls=1))
    out.append(group(544, 156))
    rows = [("Clear search history", None), ("Open-source licenses", None), ("Version", "2.0.0")]
    for i, (lbl, val) in enumerate(rows):
        ry = 544 + i * 52
        out.append(text(32, ry + 32, lbl, 15, 500, t["onSurface"]))
        if val:
            out.append(text(320, ry + 32, val, 14, 400, t["onSurfaceVariant"], "end"))
        else:
            out.append(icon("chevRight", 318, ry + 27, t["onSurfaceVariant"], 18))
        if i < 2:
            out.append(rect(32, ry + 52, 296, 1, t["outlineVariant"]))
    out.append(rect(W / 2 - 78, 712, 156, 32, t["inverseSurface"], 8))
    out.append(text(W / 2, 733, "POWERED BY GIPHY", 12, 800, t["surface"], "middle", ls=1))
    out.append(gesture(t))
    return "".join(out)


# ---------- state screens ----------

def skeleton_grid(t, y0):
    out = []
    heights = [210, 150, 180, 240, 130, 200, 170, 220]
    col_y = [y0, y0]
    for i, h in enumerate(heights):
        c = col_y.index(min(col_y))
        out.append(rect(16 + c * 168, col_y[c], 160, h, t["skeleton"], 14))
        col_y[c] += h + 8
    out.append(rect(0, y0, W, H - y0, t["skeletonHi"], opacity=0.35))  # shimmer sweep frame
    return "".join(out)


def scr_loading(t):
    out = [rect(0, 0, W, H, t["surface"]), status_bar(t)]
    out.append(text(16, 80, "giphierto", 28, 800, "url(#brand)", ls=-0.8))
    out.append(rect(16, 104, 328, 48, t["surfaceContainerHigh"], 24))
    out.append(rect(16, 168, 80, 32, t["skeleton"], 16))
    out.append(rect(104, 168, 96, 32, t["skeleton"], 16))
    out.append(rect(16, 226, 180, 18, t["skeleton"], 9))
    out.append(skeleton_grid(t, 260))
    out.append(nav_bar(t, 0))
    return "".join(out)


def empty_state(t, y, ic, title, body, cta=None, tint="primary"):
    out = [circle(W / 2, y, 56, t[tint + "Container"]), icon(ic, W / 2, y, t["on" + tint[0].upper() + tint[1:] + "Container"], 48)]
    out.append(text(W / 2, y + 100, title, 22, 800, t["onSurface"], "middle", ls=-0.3))
    for i, line in enumerate(body):
        out.append(text(W / 2, y + 128 + i * 20, line, 14, 400, t["onSurfaceVariant"], "middle"))
    if cta:
        by = y + 128 + len(body) * 20 + 20
        bw = text_width(cta, 15, 700) + 48
        out.append(rect(W / 2 - bw / 2, by, bw, 48, t["primary"], 24))
        out.append(text(W / 2, by + 30, cta, 15, 700, t["onPrimary"], "middle"))
    return "".join(out)


def scr_empty_saved(t):
    out = [rect(0, 0, W, H, t["surface"]), status_bar(t), large_title(88, "Saved", t)]
    out.append(empty_state(t, 300, "heart", "Nothing saved yet", ["Tap the heart on any GIF and it", "will live here — even offline."],
                           "Browse trending", "secondary"))
    out.append(nav_bar(t, 3))
    return "".join(out)


def scr_offline(t):
    out = [rect(0, 0, W, H, t["surface"]), status_bar(t)]
    out.append(text(16, 80, "giphierto", 28, 800, "url(#brand)", ls=-0.8))
    out.append(empty_state(t, 300, "wifiOff", "You're offline", ["We couldn't reach GIPHY.", "Your saved GIFs are still available."],
                           "Try again", "error"))
    out.append(text(W / 2, 574, "Go to Saved", 15, 700, t["primary"], "middle"))
    out.append(rect(16, 610, 328, 56, t["inverseSurface"], 12))
    out.append(text(32, 643, "Connection lost", 14, 500, t["surface"]))
    out.append(text(328, 643, "Retry", 14, 700, t["inversePrimary"], "end"))
    out.append(nav_bar(t, 0))
    return "".join(out)


def scr_no_results(t):
    out = [rect(0, 0, W, H, t["surface"]), status_bar(t)]
    out.append(search_field(16, 48, 328, t, value="xyzzyqq", leading="back"))
    out.append(empty_state(t, 270, "search", "No GIFs for “xyzzyqq”", ["Check the spelling or try one of these:"], None, "tertiary"))
    out.append(chip_row(52, 428, ["funny", "reaction", "wow"], t, tonal=True))
    out.append(nav_bar(t, 2))
    return "".join(out)


# ---------- sheets ----------

def phone(x, y, t, content, label):
    return (
        f'<g transform="translate({x},{y})">'
        f'{text(0, -16, label, 13, 700, "#8A8494", ls=1)}'
        f'<rect x="-6" y="-6" width="{W + 12}" height="{H + 12}" rx="42" fill="#111014"/>'
        f'<g clip-path="url(#phone)">{content}</g>'
        f'<rect x="0" y="0" width="{W}" height="{H}" rx="36" fill="none" stroke="#000" stroke-opacity="0.08"/>'
        f'</g>'
    )


def sheet(filename, title, subtitle, phones, notes=()):
    margin, gap = 48, 56
    top = 150
    width = margin * 2 + len(phones) * W + (len(phones) - 1) * gap
    height = top + H + 60 + (len(notes) * 20 + 30 if notes else 0)
    out = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}" viewBox="0 0 {width} {height}">',
           defs(), rect(0, 0, width, height, "#ECE9F1")]
    out.append(rect(margin, 40, 6, 52, "url(#brand)", 3))
    out.append(text(margin + 20, 64, title, 26, 800, "#1C1B20", ls=-0.5))
    out.append(text(margin + 20, 90, subtitle, 14, 500, "#5B5764"))
    for i, (t, fn, label) in enumerate(phones):
        out.append(phone(margin + i * (W + gap), top, t, fn(t), label))
    ny = top + H + 50
    for i, n in enumerate(notes):
        out.append(text(margin, ny + i * 20, "•  " + n, 13, 500, "#4A4652"))
    out.append("</svg>")
    with open(os.path.join(OUT, filename), "w") as f:
        f.write("\n".join(out) + "\n")


def both(fn):
    return [(LIGHT, fn, "LIGHT"), (DARK, fn, "DARK")]


SCREENS = [
    ("01-home-trending.svg", "01 · Home — Trending", "GET /v1/gifs/trending · /v1/stickers/trending · /v1/trending/searches", scr_home,
     ["GIFs / Stickers toggle swaps the endpoint; rating chip opens a bottom sheet (G · PG · PG-13 · R).",
      "Trending-search chips deep-link into Search results. 2-column staggered grid, 14dp radius, 8dp gutters.",
      "Tile aspect ratio comes from images.fixed_width.width/height so the grid never jumps while GIFs load."]),
    ("02-explore-categories.svg", "02 · Explore — Categories", "GET /v1/gifs/categories", scr_explore,
     ["Replaces the 3-col text-on-image grid: featured hero card + 2-col cards with bottom scrim for legible labels.",
      "Shuffle button → GET /v1/gifs/random (surprise me)."]),
    ("03-category-detail.svg", "03 · Category — Subcategories", "GET /v1/gifs/categories/{category}", scr_category,
     ["Collapsing hero (category GIF) with a sheet that overlaps it. Chips filter subcategories client-side.",
      "Tapping a tile navigates to Search results with that subcategory as the query."]),
    ("04-search-idle.svg", "04 · Search — Idle", "GET /v1/trending/searches · local recent searches", scr_search_idle,
     ["New: free-text search did not exist before (Search was only reachable from Subcategories).",
      "Recent searches are local (Room table or DataStore — decision needed)."]),
    ("05-search-suggestions.svg", "05 · Search — Autocomplete", "GET /v1/gifs/search/tags · GET /v1/tags/related/{term}", scr_search_suggest,
     ["Debounce 300 ms, min 2 chars. Matching prefix bolded. ↖ inserts the suggestion into the field without submitting."]),
    ("06-search-results.svg", "06 · Search — Results", "GET /v1/gifs/search · /v1/stickers/search", scr_search_results,
     ["Result count from pagination.total_count. Related chips refine the query. Same tile + filter components as Home."]),
    ("07-gif-detail.svg", "07 · GIF Detail", "Route arg (Image) · GET /v1/gifs/{id} · GET /v1/gifs/related", scr_detail,
     ["Bottom nav hidden for immersion. Shared-element transition from the tapped tile.",
      "Actions: Save (primary), Share, Copy link (implements the dead “Copy” button), Copy GIF / open source.",
      "Creator row needs the `user` object + `rating` — add them to the Image model (Phase 0)."]),
    ("08-quick-preview-sheet.svg", "08 · Quick preview (bottom sheet)", "Replaces GiphDialog on long-press", scr_quick_sheet,
     ["ModalBottomSheet instead of the fixed 90%×50% Dialog. Tap = Detail, long-press = this sheet."]),
    ("09-saved-favorites.svg", "09 · Saved (Favorites)", "Room: ImageDao", scr_saved,
     ["Count badge, sort chips, heart badge on every tile. Long-press opens the quick preview sheet with Remove."]),
    ("10-settings.svg", "10 · Settings (new)", "Local preferences · GIPHY attribution", scr_settings,
     ["Content rating is applied to every request (today rating is sent as \"\" or mixed up with `type`).",
      "“Powered by GIPHY” attribution is required by the GIPHY API terms."]),
]


def main():
    for fn, title, sub, scr, notes in SCREENS:
        sheet(fn, title, sub, both(scr), notes)
    sheet("11-states.svg", "11 · System states", "Loading skeleton · empty · offline · no results",
          [(LIGHT, scr_loading, "LOADING · LIGHT"), (LIGHT, scr_empty_saved, "EMPTY · LIGHT"),
           (DARK, scr_offline, "OFFLINE · DARK"), (DARK, scr_no_results, "NO RESULTS · DARK")],
          ["Skeletons replace the full-screen CircularProgressIndicator; shimmer sweep 1.2 s.",
           "Paging LoadState.Error → inline retry footer when items exist, full-screen state when empty."])
    design_system()


# ---------- design system sheet ----------

def design_system():
    width, height = 1400, 1180
    out = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}" viewBox="0 0 {width} {height}">',
           defs(), rect(0, 0, width, height, "#ECE9F1")]
    out.append(rect(48, 40, 6, 52, "url(#brand)", 3))
    out.append(text(68, 64, "00 · Design system — “Neon Pop”", 26, 800, "#1C1B20", ls=-0.5))
    out.append(text(68, 90, "Material 3 color roles, light + dark · brand gradient · type · shape · core components", 14, 500, "#5B5764"))

    roles = [("primary", "onPrimary"), ("primaryContainer", "onPrimaryContainer"), ("secondary", "onSecondary"),
             ("secondaryContainer", "onSecondaryContainer"), ("tertiary", "onTertiary"),
             ("tertiaryContainer", "onTertiaryContainer"), ("error", "onError"), ("errorContainer", "onErrorContainer"),
             ("surface", "onSurface"), ("surfaceContainerLow", "onSurface"), ("surfaceContainer", "onSurface"),
             ("surfaceContainerHigh", "onSurface"), ("surfaceContainerHighest", "onSurface"),
             ("outline", "surface"), ("outlineVariant", "onSurface"), ("inverseSurface", "surface")]
    for pi, t in enumerate([LIGHT, DARK]):
        px = 48 + pi * 668
        out.append(rect(px, 120, 636, 470, t["surface"], 24, "#00000014"))
        out.append(text(px + 24, 156, t["name"] + " scheme", 18, 800, t["onSurface"]))
        for i, (role, on) in enumerate(roles):
            cx = px + 24 + (i % 4) * 150
            cy = 176 + (i // 4) * 100
            out.append(rect(cx, cy, 140, 88, t[role], 14, t["outlineVariant"], 1))
            out.append(text(cx + 12, cy + 26, role, 10, 700, t[on]))
            out.append(text(cx + 12, cy + 76, t[role], 13, 600, t[on], ls=0.5))

    out.append(text(48, 636, "Brand gradient — wordmark, splash, onboarding only (never behind text)", 15, 700, "#1C1B20"))
    out.append(rect(48, 650, 636, 56, "url(#brand)", 16))
    for i, (h, n) in enumerate([("#7C4DFF", "Violet"), ("#FF4D8D", "Pop pink"), ("#FFB547", "Mango")]):
        out.append(text(64 + i * 230, 684, f"{n} {h}", 13, 700, "#FFFFFF"))

    out.append(text(48, 750, "Type scale (Plus Jakarta Sans proposed · fallback system Roboto)", 15, 700, "#1C1B20"))
    types = [("Display S · 36/44 · ExtraBold", 36, 800), ("Headline M · 28/36 · ExtraBold", 28, 800),
             ("Title L · 22/28 · Bold", 22, 700), ("Title M · 16/24 · Bold", 16, 700),
             ("Body L · 16/24 · Regular", 16, 400), ("Label L · 13/18 · SemiBold", 13, 600)]
    ty = 790
    for s, size, wgt in types:
        out.append(text(48, ty, s, size, wgt, "#1C1B20", ls=-0.3 if size > 20 else 0))
        ty += size + 18

    out.append(text(716, 636, "Shape", 15, 700, "#1C1B20"))
    for i, (r, n) in enumerate([(4, "XS 4"), (8, "S 8"), (14, "M 14 · tiles"), (20, "L 20 · cards"), (28, "XL 28 · sheets")]):
        out.append(rect(716 + i * 128, 650, 112, 72, "#6A3DE8", r, opacity=0.9))
        out.append(text(716 + i * 128 + 56, 740, n, 12, 600, "#4A4652", "middle"))

    out.append(text(716, 782, "Components", 15, 700, "#1C1B20"))
    for pi, t in enumerate([LIGHT, DARK]):
        bx = 716
        by = 800 + pi * 176
        out.append(rect(bx, by, 636, 160, t["surface"], 20, "#00000014"))
        out.append(chip_row(bx + 20, by + 18, [("Selected", {"selected": True, "leading": "check"}), "Filter",
                                                ("Tonal", {"tonal": True}), ("PG-13", {"tonal": True, "trailing": "chevDown"})],
                            t, max_x=bx + 620))
        out.append(rect(bx + 20, by + 66, 120, 44, t["primary"], 22))
        out.append(text(bx + 80, by + 93, "Filled", 14, 700, t["onPrimary"], "middle"))
        out.append(rect(bx + 152, by + 66, 120, 44, t["secondaryContainer"], 22))
        out.append(text(bx + 212, by + 93, "Tonal", 14, 700, t["onSecondaryContainer"], "middle"))
        out.append(rect(bx + 284, by + 66, 120, 44, "none", 22, t["outline"]))
        out.append(text(bx + 344, by + 93, "Outlined", 14, 700, t["primary"], "middle"))
        out.append(circle(bx + 440, by + 88, 22, t["surfaceContainerHigh"]))
        out.append(icon("share", bx + 440, by + 88, t["onSurface"], 20))
        out.append(toggle(bx + 480, by + 72, True, t))
        out.append(media(bx + 552, by + 18, 64, 92, 4, 14))
        out.append(circle(bx + 600, by + 34, 10, "#000", opacity=0.35))
        out.append(icon("heart", bx + 600, by + 34, "#FFFFFF", 12, filled=True))
        out.append(text(bx + 20, by + 140, f"{t['name']}: chips · buttons · icon button · switch · GIF tile", 12, 500, t["onSurfaceVariant"]))
    out.append("</svg>")
    with open(os.path.join(OUT, "00-design-system.svg"), "w") as f:
        f.write("\n".join(out) + "\n")


main()

if len(sys.argv) > 2:  # debug previews: one light+dark phone pair per screen, square canvas
    dbg = sys.argv[2]
    os.makedirs(dbg, exist_ok=True)
    extra = [("11a", scr_loading), ("11b", scr_empty_saved), ("11c", scr_offline), ("11d", scr_no_results)]
    for name, scr in [(x[0][:2], x[3]) for x in SCREENS] + extra:
        body = [f'<svg xmlns="http://www.w3.org/2000/svg" width="780" height="780" viewBox="0 0 780 780">', defs(),
                rect(0, 0, 780, 780, "#ECE9F1"),
                f'<g transform="translate(20,0)"><g clip-path="url(#phone)">{scr(LIGHT)}</g></g>',
                f'<g transform="translate(400,0)"><g clip-path="url(#phone)">{scr(DARK)}</g></g>', "</svg>"]
        open(os.path.join(dbg, name + ".svg"), "w").write("".join(body))
