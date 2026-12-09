#!/usr/bin/env python3
"""Generates the launcher icon layers (VectorDrawable, light + night + monochrome), the in-app logo path
constants (Kotlin) and an SVG/PNG preview from ONE geometry definition.
Concept: an open textbook; from its spine a rising path climbs to an eight-pointed «شمسه» star
(a classic Persian geometric motif) = steady progress from the book to the goal (Konkur)."""
import math, os, re, sys, subprocess
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app/src/main/res")

def star(cx, cy, ro, ri, n=8, rot=-90):
    pts = []
    for i in range(2 * n):
        r = ro if i % 2 == 0 else ri
        a = math.radians(rot + i * 180 / n)
        pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    return "M" + " L".join(f"{x:.2f},{y:.2f}" for x, y in pts) + " Z"

def circle(cx, cy, r):
    return f"M{cx-r:.2f},{cy:.2f} a{r},{r} 0 1,0 {2*r},0 a{r},{r} 0 1,0 {-2*r},0 Z"

LEFT = "M54,52 C47,47 38,46 30,48 L30,74 C38,72 47,73 54,78 Z"
RIGHT = "M54,52 C61,47 70,46 78,48 L78,74 C70,72 61,73 54,78 Z"
LINES_L = "M35,55 C40,54 45,54.6 49,56.5 M35,61 C40,60 45,60.6 49,62.5 M35,67 C40,66 44,66.6 47,68"
LINES_R = "M73,55 C68,54 63,54.6 59,56.5 M73,61 C68,60 63,60.6 59,62.5 M73,67 C68,66 64,66.6 61,68"
PATH = "M54,52 C53,44 57,39 63,35"
STAR = star(66.5, 31.5, 7.4, 4.3)
STAR_CORE = circle(66.5, 31.5, 1.7)

THEMES = {  # v5: vivid, saturated but natural
    "light": dict(bg1="#FF4C5BFF", bg2="#FFA24CFF", halo="#33FFFFFF", left="#FFFFFFFF", right="#FFEDE6FF",
                  lines="#995B6CF0", path="#FFFFC24D", star="#FFFFC24D", core="#FFA24CFF"),
    "dark": dict(bg1="#FF0E1230", bg2="#FF2A1458", halo="#405B6CF0", left="#FF8C9BFF", right="#FFC08CFF",
                 lines="#AA1B1F45", path="#FFFFC65C", star="#FFFFC65C", core="#FF2A1458"),
}

def vd_header(): return ('<?xml version="1.0" encoding="utf-8"?>\n<vector xmlns:android="http://schemas.android.com/apk/res/android" '
                         'xmlns:aapt="http://schemas.android.com/aapt"\n    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">\n')

def fg_vd(t, mono=False):
    c = THEMES[t]
    k = (lambda x: "#FF000000") if mono else (lambda x: x)
    s = vd_header()
    s += f'    <path android:fillColor="{k(c["left"])}" android:pathData="{LEFT}" />\n'
    s += f'    <path android:fillColor="{k(c["right"])}" android:pathData="{RIGHT}" />\n'
    if not mono:
        s += f'    <path android:strokeColor="{c["lines"]}" android:strokeWidth="1.6" android:strokeLineCap="round" android:pathData="{LINES_L} {LINES_R}" />\n'
    s += f'    <path android:strokeColor="{k(c["path"])}" android:strokeWidth="3" android:strokeLineCap="round" android:pathData="{PATH}" />\n'
    s += f'    <path android:fillColor="{k(c["star"])}" android:pathData="{STAR}" />\n'
    if not mono:
        s += f'    <path android:fillColor="{c["core"]}" android:pathData="{STAR_CORE}" />\n'
    return s + "</vector>\n"

def bg_vd(t):
    c = THEMES[t]
    s = vd_header()
    s += ('    <path android:pathData="M0,0h108v108h-108z">\n        <aapt:attr name="android:fillColor">\n'
          f'            <gradient android:type="linear" android:startX="0" android:startY="0" android:endX="108" android:endY="108" '
          f'android:startColor="{c["bg1"]}" android:endColor="{c["bg2"]}" />\n        </aapt:attr>\n    </path>\n')
    s += f'    <path android:fillColor="{c["halo"]}" android:pathData="{circle(54, 56, 30)}" />\n'
    return s + "</vector>\n"

def adaptive(bg, fg):
    return ('<?xml version="1.0" encoding="utf-8"?>\n<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
            f'    <background android:drawable="@drawable/{bg}" />\n    <foreground android:drawable="@drawable/{fg}" />\n'
            '    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />\n</adaptive-icon>\n')

def w(path, txt):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w").write(txt)

def svg(t, size=432, x0=0):
    c = THEMES[t]; sc = size / 108
    def argb(h):  # #AARRGGBB -> rgba
        h = h.lstrip("#")
        if len(h) == 8: a = int(h[:2], 16) / 255; h = h[2:]
        else: a = 1
        return f"rgba({int(h[0:2],16)},{int(h[2:4],16)},{int(h[4:6],16)},{a:.3f})"
    g = f'<g transform="translate({x0},0) scale({sc})">'
    g += f'<defs><linearGradient id="g{t}" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="{argb(c["bg1"])}"/><stop offset="1" stop-color="{argb(c["bg2"])}"/></linearGradient></defs>'
    g += f'<rect x="0" y="0" width="108" height="108" rx="24" fill="url(#g{t})"/>'
    g += f'<path d="{circle(54,56,30)}" fill="{argb(c["halo"])}"/>'
    g += f'<path d="{LEFT}" fill="{argb(c["left"])}"/><path d="{RIGHT}" fill="{argb(c["right"])}"/>'
    g += f'<path d="{LINES_L} {LINES_R}" fill="none" stroke="{argb(c["lines"])}" stroke-width="1.6" stroke-linecap="round"/>'
    g += f'<path d="{PATH}" fill="none" stroke="{argb(c["path"])}" stroke-width="3" stroke-linecap="round"/>'
    g += f'<path d="{STAR}" fill="{argb(c["star"])}"/><path d="{STAR_CORE}" fill="{argb(c["core"])}"/>'
    return g + "</g>"

def parse(d):
    """M/L/C/Z path -> list of polylines (sub-paths), absolute coords only."""
    toks = re.findall(r"[MLCZ]|-?[0-9.]+", d)
    subs, cur, i, cmd = [], [], 0, None
    def num():
        nonlocal i; v = float(toks[i]); i += 1; return v
    while i < len(toks):
        t = toks[i]
        if t in "MLCZ": cmd = t; i += 1
        if cmd == "M":
            if cur: subs.append(cur)
            cur = [(num(), num())]; cmd = "L"
        elif cmd == "L": cur.append((num(), num()))
        elif cmd == "C":
            p0 = cur[-1]; p1 = (num(), num()); p2 = (num(), num()); p3 = (num(), num())
            for k in range(1, 25):
                u = k / 24
                x = (1-u)**3*p0[0] + 3*(1-u)**2*u*p1[0] + 3*(1-u)*u**2*p2[0] + u**3*p3[0]
                y = (1-u)**3*p0[1] + 3*(1-u)**2*u*p1[1] + 3*(1-u)*u**2*p2[1] + u**3*p3[1]
                cur.append((x, y))
        elif cmd == "Z":
            if cur: subs.append(cur); cur = []
            cmd = None
    if cur: subs.append(cur)
    return subs

def rgba(h):
    h = h.lstrip("#"); a = 255
    if len(h) == 8: a = int(h[:2], 16); h = h[2:]
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)

def icon_image(t, size):
    from PIL import Image, ImageDraw
    c = THEMES[t]; SS = 4; N = size * SS; k = N / 72  # launchers show the inner 72dp of the 108dp layers
    b1, b2 = rgba(c["bg1"]), rgba(c["bg2"])
    grad = Image.new("RGBA", (N, N))
    gp = grad.load()
    for y in range(0, N):
        for x in range(0, N, 1):
            u = (x + y) / (2 * N)
            gp[x, y] = tuple(int(b1[j] + (b2[j] - b1[j]) * u) for j in range(4))
    mask = Image.new("L", (N, N), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, N - 1, N - 1], radius=int(16 * k), fill=255)
    img = Image.new("RGBA", (N, N), (0, 0, 0, 0)); img.paste(grad, (0, 0), mask)
    def layer(fn):
        l = Image.new("RGBA", (N, N), (0, 0, 0, 0)); fn(ImageDraw.Draw(l)); img.alpha_composite(l)
    def circ(cx, cy, r, col): layer(lambda d: d.ellipse([(cx-r-18)*k, (cy-r-18)*k, (cx+r-18)*k, (cy+r-18)*k], fill=rgba(col)))
    def fill(path, col): layer(lambda d: [d.polygon([((x-18)*k, (y-18)*k) for x, y in sp], fill=rgba(col)) for sp in parse(path)])
    def stroke(path, col, wdt):
        def f(d):
            for sp in parse(path):
                pts = [((x-18)*k, (y-18)*k) for x, y in sp]
                d.line(pts, fill=rgba(col), width=int(wdt*k), joint="curve")
                for (x, y) in (pts[0], pts[-1]): r = wdt*k/2; d.ellipse([x-r, y-r, x+r, y+r], fill=rgba(col))
        layer(f)
    circ(54, 56, 30, c["halo"]); fill(LEFT, c["left"]); fill(RIGHT, c["right"])
    stroke(LINES_L + " " + LINES_R, c["lines"], 1.6); stroke(PATH, c["path"], 3); fill(STAR, c["star"])
    circ(66.5, 31.5, 1.7, c["core"])
    return img.resize((size, size), Image.LANCZOS)

def raster_preview(out):
    from PIL import Image, ImageDraw, ImageFont
    W, H = 1080, 640
    im = Image.new("RGBA", (W, H), (0, 0, 0, 255))
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, W // 2, H], fill=(244, 245, 250, 255)); d.rectangle([W // 2, 0, W, H], fill=(10, 11, 18, 255))
    for i, t in enumerate(["light", "dark"]):
        x0 = i * W // 2
        im.alpha_composite(icon_image(t, 380), (x0 + 80, 40))
        for j, sz in enumerate([96, 64, 48, 32]):
            im.alpha_composite(icon_image(t, sz), (x0 + 60 + j * 120 + (96 - sz) // 2, 460 + (96 - sz) // 2))
        mono = icon_image(t, 1)  # placeholder to keep API symmetric
        try: f = ImageFont.truetype(os.path.join(ROOT, "app/src/main/res/font/vazirmatn_bold.ttf"), 26)
        except Exception: f = None
        d.text((x0 + 30, 590), "light mode" if t == "light" else "dark mode", fill=(120, 124, 140, 255), font=f)
    im.convert("RGB").save(out)

if __name__ == "__main__":
    w(f"{RES}/drawable/ic_launcher_foreground.xml", fg_vd("light"))
    w(f"{RES}/drawable-night/ic_launcher_foreground.xml", fg_vd("dark"))
    w(f"{RES}/drawable/ic_launcher_foreground_light.xml", fg_vd("light"))
    w(f"{RES}/drawable/ic_launcher_foreground_dark.xml", fg_vd("dark"))
    w(f"{RES}/drawable/ic_launcher_monochrome.xml", fg_vd("light", mono=True))
    w(f"{RES}/drawable/ic_launcher_background.xml", bg_vd("light"))
    w(f"{RES}/drawable-night/ic_launcher_background.xml", bg_vd("dark"))
    w(f"{RES}/drawable/ic_launcher_background_light.xml", bg_vd("light"))
    w(f"{RES}/drawable/ic_launcher_background_dark.xml", bg_vd("dark"))
    # ic_launcher = automatic (follows night mode through resource qualifiers)
    for d in ("mipmap-anydpi-v26", "mipmap-night-anydpi-v26"):
        w(f"{RES}/{d}/ic_launcher.xml", adaptive("ic_launcher_background", "ic_launcher_foreground"))
    w(f"{RES}/mipmap-anydpi-v26/ic_launcher_light.xml", adaptive("ic_launcher_background_light", "ic_launcher_foreground_light"))
    w(f"{RES}/mipmap-anydpi-v26/ic_launcher_dark.xml", adaptive("ic_launcher_background_dark", "ic_launcher_foreground_dark"))
    # Kotlin constants for the in-app logo
    kt = ("package ir.konkur.planner.ui.components\n\n/** Generated by tools/logo.py — same geometry as the launcher icon (108×108 viewport). */\n"
          "object LogoPaths {\n" + "".join(f'    const val {n} = "{v}"\n' for n, v in
          [("LEFT", LEFT), ("RIGHT", RIGHT), ("LINES", LINES_L + " " + LINES_R), ("PATH", PATH), ("STAR", STAR), ("STAR_CORE", STAR_CORE)]) + "}\n")
    w(f"{ROOT}/app/src/main/java/ir/konkur/planner/ui/components/LogoPaths.kt", kt)
    # preview
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "../dist/logo-preview.png")
    S = 432; gap = 48
    small = "".join(f'<g transform="translate({x},{S+40})"><g transform="scale({sz/432})">{svg(t, 432)}</g></g>'
                    for x, sz, t in [(gap, 96, "light"), (gap+120, 48, "light"), (gap+190, 24, "light"),
                                     (S+2*gap, 96, "dark"), (S+2*gap+120, 48, "dark"), (S+2*gap+190, 24, "dark")])
    doc = (f'<svg xmlns="http://www.w3.org/2000/svg" width="{2*S+3*gap}" height="{S+170}" viewBox="0 0 {2*S+3*gap} {S+170}">'
           f'<rect width="100%" height="100%" fill="#8A8FA3"/>'
           f'<g transform="translate({gap},16)">{svg("light", S)}</g><g transform="translate({S+2*gap},16)">{svg("dark", S)}</g>{small}</svg>')
    sp = os.path.join(ROOT, "tools/logo-preview.svg"); open(sp, "w").write(doc)
    os.makedirs(os.path.dirname(out), exist_ok=True)
    raster_preview(out)
    print("ok", out)
