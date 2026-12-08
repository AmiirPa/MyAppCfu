#!/usr/bin/env python3
"""Widget preview renderer (PIL + raqm, Vazirmatn) — a faithful *simulation* of the v4 RemoteViews layouts in
widget/W4.kt (same rows/cols size classes, same element order, same element kinds: header, line, row, ring, bar,
column, cell grid, buttons, big number). It is NOT a device render (Robolectric could not be downloaded here: Maven
Central rate-limits its Android jars). Outputs:
  * res/drawable-nodpi/w4prev_<kind>.png  (picker preview, default cell size, light theme)
  * /workspace/konkur/dist/previews/widgets/<kind>_<w>x<h>[_dark].png at 6 sizes (2x1 … 5x4)
"""
import os, sys, math, json
from PIL import Image, ImageDraw, ImageFont

APP = "/workspace/konkur/app/app/src/main"
FONT = APP + "/res/font/vazirmatn_regular.ttf"
FONTB = APP + "/res/font/vazirmatn_bold.ttf"
OUT = "/workspace/konkur/dist/previews/widgets"
D = 2.75   # px per dp (typical 440 dpi phone)
KINDS = json.load(open("/workspace/konkur/app/tools/w4_kinds.json"))

ACC = (91, 108, 240); ACC2 = (142, 92, 240); DONE = (43, 182, 115); PART = (242, 169, 59); MISS = (229, 72, 77); RUN = (91, 108, 240)
SUBJ = [(0xE0, 0x45, 0x7B), (0x1E, 0x88, 0xE5), (0x2B, 0xB6, 0x73), (0xF2, 0xA9, 0x3B), (0x8E, 0x5C, 0xF0), (0x1E, 0x9E, 0x8F)]
FA = str.maketrans("0123456789%", "۰۱۲۳۴۵۶۷۸۹٪")

def fa(s): return str(s).translate(FA)
_fc = {}
def font(sz, bold=False):
    k = (round(sz), bold)
    if k not in _fc: _fc[k] = ImageFont.truetype(FONTB if bold else FONT, max(6, round(sz)), layout_engine=ImageFont.Layout.RAQM)
    return _fc[k]

class Ctx:
    def __init__(s, wdp, hdp, dark):
        s.wdp, s.hdp, s.dark = wdp, hdp, dark
        s.W, s.H = int(wdp * D), int(hdp * D)
        s.img = Image.new("RGBA", (s.W, s.H), (0, 0, 0, 0))
        s.g = ImageDraw.Draw(s.img)
        s.bg = (22, 23, 29) if dark else (255, 255, 255)
        s.fg = (243, 244, 248) if dark else (21, 23, 31)
        s.fg2 = tuple(int(c * 0.66 + b * 0.34) for c, b in zip(s.fg, s.bg))
        s.rows = 0 if hdp < 75 else 1 if hdp < 150 else 2 if hdp < 230 else 3
        s.cols = 0 if wdp < 120 else 1 if wdp < 200 else 2 if wdp < 290 else 3
        s.pad = 12 * (0.7 if s.rows == 0 else 1)
        r = 24 * D
        s.g.rounded_rectangle([0, 0, s.W - 1, s.H - 1], r, fill=s.bg + (int(255 * .92),))
        s.x0, s.x1 = s.pad * D, s.W - s.pad * D
        s.y = s.pad * 0.8 * D; s.ybot = s.H - s.pad * 0.8 * D
        s.items = []
    @property
    def lineCap(s): return max(1, int((s.hdp - s.pad * 2 - (30 if s.rows > 0 else 0)) / (19 + 6)))
    # ---- items: (height_px or None for weight, draw(fn(y0,y1)))
    def add(s, h, fn): s.items.append((h, fn))
    def layout(s):
        fixed = sum(h for h, _ in s.items if h is not None)
        nw = sum(1 for h, _ in s.items if h is None)
        free = max(0, s.ybot - s.y - fixed)
        y = s.y
        for h, fn in s.items:
            hh = h if h is not None else free / max(1, nw)
            if y + hh > s.ybot + 1: hh = max(0, s.ybot - y)
            if hh > 2: fn(y, y + hh)
            y += hh
        return s.img

def text(c, x_right, y, s, sz, col, bold=False, maxw=None, align="r"):
    f = font(sz * D, bold)
    s = fa(s)
    if maxw:
        while f.getlength(s) > maxw and len(s) > 1: s = s[:-2] + "…"
    w = f.getlength(s)
    x = x_right - w if align == "r" else (x_right - w / 2 if align == "c" else x_right)
    c.g.text((x, y), s, font=f, fill=col, direction="rtl", features=["kern"])
    return w

def head(c, title, sub=""):
    def fn(y0, y1):
        cy = (y0 + y1) / 2
        r = 8 * D
        # icon (spark) on the right
        c.g.regular_polygon((c.x1 - r, cy, r * 0.8), 4, rotation=45, fill=ACC)
        x = c.x1 - 2 * r - 6 * D
        rx = c.x0 + 15 * D
        c.g.arc([rx - 7 * D, cy - 7 * D, rx + 7 * D, cy + 7 * D], 30, 330, fill=c.fg2, width=int(2 * D))
        lim = x - (rx + 12 * D)
        sw = 0
        if sub and c.cols > 0:
            sw = font(11 * D).getlength(fa(sub)) + 8 * D
            text(c, rx + 12 * D + sw - 8 * D, cy - 8 * D, sub, 11, c.fg2)
        text(c, x, cy - 10 * D, title, 13, c.fg, True, maxw=lim - sw)
    c.add(28 * D, fn)

def line(c, s, sz=13, bold=False, col=None):
    c.add((sz * 1.45 + 2) * D, lambda y0, y1: text(c, c.x1, y0, s, sz, col or c.fg, bold, maxw=c.x1 - c.x0))

def para(c, s, sz=14, lines=4):
    def fn(y0, y1):
        f = font(sz * D); words = fa(s).split(); out = []; cur = ""
        for wd in words:
            t = (cur + " " + wd).strip()
            if f.getlength(t) <= c.x1 - c.x0: cur = t
            else: out.append(cur); cur = wd
        if cur: out.append(cur)
        lh = sz * 1.55 * D
        n = max(1, min(lines, int((y1 - y0) / lh)))
        if len(out) > n: out = out[:n]; out[-1] = out[-1][:-3] + "…"
        y = y0 + ((y1 - y0) - lh * len(out)) / 2
        for o in out: text(c, c.x1, y, o, sz, c.fg); y += lh
    c.add(None, fn)

def row(c, dot, title, tail, faded=False):
    def fn(y0, y1):
        cy = (y0 + y1) / 2
        c.g.ellipse([c.x1 - 8 * D, cy - 4 * D, c.x1, cy + 4 * D], fill=dot)
        tw = font(11.5 * D).getlength(fa(tail)) if tail else 0
        if tail: text(c, c.x0 + tw, cy - 8 * D, tail, 11.5, c.fg2)
        text(c, c.x1 - 15 * D, cy - 9.5 * D, title, 13, c.fg2 if faded else c.fg, True, maxw=c.x1 - 15 * D - c.x0 - tw - 8 * D)
    c.add(25 * D, fn)

def big(c, value, cap, col=None):
    def fn(y0, y1):
        ch = 17 * D if cap else 0
        avail = y1 - y0 - ch
        sz = min(64, avail / D * 0.78, (c.x1 - c.x0) / D / max(1, len(fa(value))) * 1.6)
        sz = max(14, sz)
        f = font(sz * D, True); w = f.getlength(fa(value))
        c.g.text(((c.W - w) / 2, y0 + (avail - sz * 1.25 * D) / 2), fa(value), font=f, fill=col or c.fg, direction="rtl")
        if cap: text(c, c.W / 2, y1 - ch, cap, 12, c.fg2, align="c", maxw=c.x1 - c.x0)
    c.add(None, fn)

def hbox(c, cells, h=None):
    """cells: list of fn(x0,x1,y0,y1); RTL: first cell at the right"""
    def fn(y0, y1):
        n = len(cells); wcell = (c.x1 - c.x0) / max(1, n)
        for i, cf in enumerate(cells):
            xr = c.x1 - i * wcell
            cf(xr - wcell, xr, y0, y1)
    c.add(h, fn)

def ring_cell(c, frac, val, lab, col):
    def fn(x0, x1, y0, y1):
        lh = 15 * D if lab else 0
        size = min(x1 - x0 - 4 * D, y1 - y0 - lh - 2 * D)
        if size < 10: return
        cx = (x0 + x1) / 2; cy = y0 + (y1 - y0 - lh) / 2
        th = max(3, size / 11 * 1.0)
        box = [cx - size / 2 + th / 2, cy - size / 2 + th / 2, cx + size / 2 - th / 2, cy + size / 2 - th / 2]
        tr = tuple(int(a * 0.2 + b * 0.8) for a, b in zip(col, c.bg))
        c.g.arc(box, 0, 360, fill=tr, width=int(th))
        if frac > 0: c.g.arc(box, -90, -90 + 360 * frac, fill=col, width=int(th))
        sz = max(9, min(26, size / D * 0.26))
        text(c, cx, cy - sz * 0.7 * D, val, sz, c.fg, True, align="c")
        if lab: text(c, cx, y1 - lh, lab, 11, c.fg2, align="c", maxw=x1 - x0)
    return fn

def stat_cell(c, val, lab, col=None):
    def fn(x0, x1, y0, y1):
        lh = 15 * D
        sz = max(11, min(30, (y1 - y0 - lh) / D * 0.62, (x1 - x0) / D / max(1, len(fa(val))) * 1.5))
        text(c, (x0 + x1) / 2, y0 + (y1 - y0 - lh - sz * 1.3 * D) / 2, val, sz, col or c.fg, True, align="c")
        text(c, (x0 + x1) / 2, y1 - lh, lab, 11, c.fg2, align="c", maxw=x1 - x0)
    return fn

def col_cell(c, frac, lab, col):
    def fn(x0, x1, y0, y1):
        lh = 14 * D
        x0 += 3 * D; x1 -= 3 * D
        tr = tuple(int(a * 0.16 + b * 0.84) for a, b in zip(c.fg2, c.bg))
        c.g.rounded_rectangle([x0, y0, x1, y1 - lh], 5 * D, fill=tr)
        top = y1 - lh - (y1 - lh - y0) * frac
        if frac > 0.02: c.g.rounded_rectangle([x0, top, x1, y1 - lh], 5 * D, fill=col)
        text(c, (x0 + x1) / 2, y1 - lh + 1 * D, lab, 10.5, c.fg2, align="c")
    return fn

def cell(c, t, bg, alpha, fgc=None):
    def fn(x0, x1, y0, y1):
        m = 1.5 * D
        col = tuple(int(a * alpha / 255 + b * (1 - alpha / 255)) for a, b in zip(bg, c.bg))
        if alpha > 0: c.g.rounded_rectangle([x0 + m, y0 + m, x1 - m, y1 - m], 5 * D, fill=col)
        if t:
            sz = max(7, min(14, (y1 - y0) / D * 0.55))
            text(c, (x0 + x1) / 2, (y0 + y1) / 2 - sz * 0.7 * D, t, sz, fgc or c.fg, align="c")
    return fn

def btn_cell(c, lab, col):
    def fn(x0, x1, y0, y1):
        x0 += 3 * D; x1 -= 3 * D
        c.g.rounded_rectangle([x0, y0 + 1 * D, x1, y1 - 1 * D], 14 * D, fill=col)
        sz = min(14, (x1 - x0) / D / max(1, len(lab)) * 1.7, (y1 - y0) / D * 0.5)
        text(c, (x0 + x1) / 2, (y0 + y1) / 2 - sz * 0.72 * D, lab, max(9, sz), (255, 255, 255), True, align="c")
    return fn

def bar(c, lab, val, frac, colr):
    def fn(y0, y1):
        vw = font(11.5 * D).getlength(fa(val))
        text(c, c.x0 + vw, y0, val, 11.5, c.fg2)
        text(c, c.x1, y0 - 1 * D, lab, 12, c.fg, True, maxw=c.x1 - c.x0 - vw - 8 * D)
        by = y0 + 19 * D
        tr = tuple(int(a * 0.18 + b * 0.82) for a, b in zip(colr, c.bg))
        c.g.rounded_rectangle([c.x0, by, c.x1, by + 7 * D], 4 * D, fill=tr)
        c.g.rounded_rectangle([c.x1 - (c.x1 - c.x0) * frac, by, c.x1, by + 7 * D], 4 * D, fill=colr)
    c.add(32 * D, fn)

def space(c): c.add(None, lambda a, b: None)

# --------------------------------------------------------------- sample data
ROWS = [("۱۵:۴۵ تا ۱۶:۳۵", "اقتصاد درس ۳", 1), ("۱۶:۵۰ تا ۱۷:۴۰", "عربی قواعد درس ۲", 2), ("۱۷:۵۵ تا ۱۸:۴۵", "روان‌شناسی درس ۴", 4),
        ("۱۹:۱۵ تا ۲۰:۰۵", "تاریخ ۱۲ درس ۵", 0), ("۲۰:۲۰ تا ۲۱:۰۰", "تست جامعه‌شناسی", 0), ("۲۱:۱۰ تا ۲۱:۳۰", "تکلیف شب", 0)]
SUBS = [("اقتصاد", .62), ("روان", .55), ("جامعه", .41), ("تاریخ", .33), ("عربی", .18), ("ریاضی", .09)]

def render(key, wdp, hdp, dark=False):
    c = Ctx(wdp, hdp, dark)
    st = lambda s: {1: DONE, 2: PART, 3: MISS, 4: RUN}.get(s)
    if key == "TODAY":
        head(c, "برنامه‌ی امروز", "۸ آذر")
        for i, (r, t, s) in enumerate(ROWS[:c.lineCap]): row(c, st(s) or SUBJ[i % 6], t, r + (" · کامل" if s == 1 else " · ناقص" if s == 2 else ""), s in (1, 2))
        space(c)
    elif key in ("NEXT", "TIMER"):
        head(c, "جلسه‌ی بعدی" if key == "NEXT" else "روان‌شناسی درس ۴", "۲۵ دقیقه دیگر", )
        if key == "TIMER":
            def fn(y0, y1):
                sz = 28 if c.rows <= 1 else 40
                text(c, c.W / 2, (y0 + y1) / 2 - sz * 0.7 * D, "24:13", sz, ACC, True, align="c")
            c.add(None, fn)
            if c.rows >= 2: line(c, "تا شروع جلسه", 12, col=c.fg2)
        elif c.rows == 0: line(c, "روان‌شناسی درس ۴ · ۱۷:۵۵ تا ۱۸:۴۵", 13, True)
        else:
            line(c, "روان‌شناسی درس ۴", 17, True, SUBJ[4]); line(c, "۱۷:۵۵ تا ۱۸:۴۵ · ۵۰ دقیقه", 12.5, col=c.fg2)
            if c.rows >= 2: line(c, "مرور درس ۳ · خواندن صفحه‌ی ۴۲ تا ۵۰", 12.5)
            space(c); hbox(c, [btn_cell(c, "شروع", ACC)] + ([btn_cell(c, "۵ دقیقه بعد", (120, 124, 140))] if c.cols >= 2 else []), 36 * D)
    elif key == "CLOCK":
        if c.rows == 0: big(c, "17:30", "")
        else: head(c, "شنبه", "۲۴۵ روز تا کنکور"); big(c, "17:30", ""); line(c, "۸ آذر ۱۴۰۵", 12.5, col=c.fg2)
    elif key in ("RING", "OVERALL"):
        if c.rows >= 1: head(c, "امروز" if key == "RING" else "کل کتاب‌ها")
        hbox(c, [ring_cell(c, .64 if key == "RING" else .31, "64%" if key == "RING" else "31%", "۲س۱۰ از ۳س۲۰" if key == "RING" else "خوانده‌شده", ACC)])
    elif key == "WEEK":
        head(c, "هفته‌ی اخیر", "۲۱ ساعت")
        vals = [.7, .9, .4, .8, 1, .55, .3]; labs = ["ش", "ی", "د", "س", "چ", "پ", "ج"]
        hbox(c, [col_cell(c, v, l, ACC if i == 6 else ACC2) for i, (v, l) in enumerate(zip(vals, labs))])
    elif key == "QUICK":
        if c.rows >= 1: head(c, "اقتصاد — درس ۳", "۱۵:۴۵ تا ۱۶:۳۵")
        if c.rows >= 2: bar(c, "گذشته ۲۸ دقیقه", "مانده ۲۲ دقیقه", .56, SUBJ[0])
        b = ([("توقف", (130, 134, 150))] if c.cols >= 2 else []) + [("خواندم", DONE), ("ناقص", PART)] + ([("نخواندم", MISS)] if c.cols >= 1 else [])
        hbox(c, [btn_cell(c, l, col) for l, col in b])
        if c.rows >= 1:
            e = ([("هنوز تموم نکردم", (190, 170, 240))] if c.cols >= 2 else []) + [("۱۰+", ACC2), ("۱۵+", ACC2), ("۳۰+", ACC2)]
            hbox(c, [btn_cell(c, l, col) for l, col in e])
        if c.rows >= 2:
            g = (130, 134, 150)
            p = [("توقف ۱۵", g), ("۳۰", g), ("۱ ساعت", g)] + ([("۲ ساعت", g)] if c.cols >= 2 else []) + ([("دلخواه", g)] if c.cols >= 3 else [])
            hbox(c, [btn_cell(c, l, col) for l, col in p])
    elif key == "SARBAZ_QUICK":
        if c.rows >= 1: head(c, "روز مدرسه", "")
        hbox(c, [btn_cell(c, l, col) for l, col in [("مدرسه سنگین بود", PART), ("خسته‌ام", ACC2), ("دیر شروع کردم", ACC)]])
    elif key == "REVIEWS":
        head(c, "مرورهای امروز", "۳")
        for t in ["اقتصاد: مرور درس ۲", "عربی: مرور لغات درس ۱", "روان: مرور درس ۳"][:c.lineCap]: row(c, ACC2, t, "")
        space(c)
    elif key == "TESTS":
        head(c, "تست‌های امروز", "۲۰ از ۴۰")
        hbox(c, [stat_cell(c, "14", "درست", DONE), stat_cell(c, "4", "غلط", MISS), stat_cell(c, "2", "نزده", c.fg2)] if c.cols else [stat_cell(c, "40", "تست")])
    elif key == "STREAK":
        if c.rows >= 1: head(c, "زنجیره")
        big(c, "12", "روز پشت سر هم · بهترین ۱۵", ACC)
    elif key == "MONTH":
        head(c, "آذر ۱۴۰۵")
        rows = [list(range(1, 8)), list(range(8, 15)), list(range(15, 22)), list(range(22, 29)), [29, 30, None, None, None, None, None]]
        if c.rows >= 2: hbox(c, [cell(c, d, c.bg, 0, c.fg2) for d in "شیدسچپج"], 18 * D)
        for r in rows:
            hbox(c, [cell(c, "" if d is None else fa(d), ACC if d == 8 else (DONE if d and d < 8 and d % 3 else PART if d and d < 8 else c.fg2), 0 if d is None else 255 if d == 8 else 110 if d and d < 8 else 22,
                          (255, 255, 255) if d == 8 else (MISS if d and d % 7 == 0 else c.fg)) for d in r])
    elif key == "QUOTE":
        head(c, "حدیث"); para(c, "هر که در طلب دانش باشد، بهشت در طلب اوست.", 15 if c.rows >= 2 else 13.5, max(1, c.lineCap - 1))
        if c.rows >= 1: line(c, "نهج‌الفصاحه", 11, col=c.fg2)
    elif key == "SUBJECTS":
        head(c, "پیشرفت درس‌ها", "31%")
        n = [2, 3, 4, 6][c.cols]; per = 2 if c.rows >= 3 else 1
        for k in range(per):
            ch = SUBS[k * n:(k + 1) * n]
            if ch: hbox(c, [ring_cell(c, f, f"{int(f*100)}%", s, SUBJ[i % 6]) for i, (s, f) in enumerate(ch)])
    elif key in ("KONKUR", "NAHAEI"):
        if c.rows >= 1: head(c, "تا کنکور" if key == "KONKUR" else "تا امتحان نهایی")
        big(c, "245" if key == "KONKUR" else "182", "روز · ۳۰ مرداد" if c.rows >= 1 else "روز تا کنکور", ACC)
    elif key in ("FEEDBACK", "TIP"):
        if c.rows >= 1 or key == "TIP": head(c, "پیام امروز" if key == "FEEDBACK" else "نکته‌ی روز", "" if key == "FEEDBACK" else "روش مطالعه")
        para(c, "دیروز ۳ ساعت و ۱۰ دقیقه خواندی؛ امروز همان را با یک جلسه‌ی تست کامل کن." if key == "FEEDBACK" else
             "قبل از تست زدن عربی، فقط ۱۰ دقیقه قواعد همان درس را از روی جزوه‌ی خودت مرور کن.", 14 if c.rows >= 1 else 13, max(1, min(5, c.lineCap)))
    elif key == "TOMORROW":
        head(c, "فردا", "یکشنبه")
        for i, t in enumerate(["۴ ساعت مطالعه · از ۱۵:۳۰", "اقتصاد، عربی، تاریخ، روان", "۳۵ تست", "روز مدرسه — آشپزی با خودت"][:c.lineCap]):
            line(c, t, 14 if i == 0 else 12.5, i == 0, c.fg if i == 0 else c.fg2)
        space(c)
    elif key == "DAYPROG":
        head(c, "ساعت امروز", "48%")
        bar(c, "روان‌شناسی ۲ — درس ۴", "مانده ۲۲ دقیقه", .56, SUBJ[4])
        bar(c, "روز: گذشته ۳س۱۰", "مانده ۳س۲۰", .48, ACC)
        if c.rows >= 2: bar(c, "مطالعه‌ی ثبت‌شده ۲س۱۰", "از ۵س", .43, DONE)
        space(c)
        if c.rows >= 2: hbox(c, [btn_cell(c, "خواندم", DONE), btn_cell(c, "۱۵+", ACC2), btn_cell(c, "توقف ۳۰", (130, 134, 150))], 34 * D)
    elif key == "HEAT":
        head(c, "نقشه‌ی تلاش", "۴۱ روز خوب")
        weeks = [4, 6, 9, 12][c.cols]
        import random; random.seed(3)
        for r in range(7): hbox(c, [cell(c, "", ACC, 25 if random.random() < .15 else int(60 + 195 * random.random())) for _ in range(weeks)])
    elif key == "REPORT":
        head(c, "گزارش امروز", "64%")
        cells = [stat_cell(c, "۲س۱۰", "مطالعه", ACC)] + ([stat_cell(c, "40", "تست", ACC2)] if c.cols >= 1 else []) + \
                ([stat_cell(c, "70%", "درست", DONE)] if c.cols >= 2 else []) + ([stat_cell(c, "18", "صفحه")] if c.cols >= 3 else [])
        hbox(c, cells)
        if c.rows >= 2: line(c, "یک جلسه‌ی دیگر و امروز کامل می‌شود.", 12, col=c.fg2)
    elif key == "SARBAZ":
        head(c, "روز مدرسه", "۷:۰۰ تا ۱۴:۰۰")
        items = [("کلاس‌ها", "۷:۰۰ تا ۱۴:۰۰", SUBJ[1]), ("پختن و خوردن ناهار", "۱۴:۰۰", SUBJ[3]), ("چرت کوتاه", "۱۵:۱۵", SUBJ[5]),
                 ("مطالعه", "۱۵:۴۵ تا ۱۸:۳۰", ACC), ("پختن و خوردن شام", "۲۰:۰۰", SUBJ[3]), ("خواب", "۲۲:۳۰", ACC2)]
        for l, t, col in items[:c.lineCap]: row(c, col, l, t)
        space(c)
    elif key == "BARS":
        head(c, "خوانده و مانده", "31%")
        for s, f in SUBS[:max(1, c.lineCap * 19 // 30)]: bar(c, s, f"{int(f*100)}% · مانده {100-int(f*100)}%", f, SUBJ[SUBS.index((s, f)) % 6])
        space(c)
    elif key == "TIMELINE":
        if c.rows >= 1: head(c, "خط زمانی امروز", "۸ آذر")
        def fn(y0, y1):
            h = min(y1 - y0, (34 if c.rows >= 1 else 26) * D); top = y0 + (y1 - y0 - h) / 2 + h * .29; th = h * .42
            tr = tuple(int(a * .25 + b * .75) for a, b in zip(c.fg2, c.bg))
            c.g.rounded_rectangle([c.x0, top, c.x1, top + th], th / 2, fill=tr)
            segs = [(0, .14, DONE), (.17, .3, PART), (.33, .46, RUN), (.52, .65, SUBJ[0]), (.68, .8, SUBJ[1]), (.84, .9, SUBJ[2])]
            span = c.x1 - c.x0
            for a, b, col in segs: c.g.rounded_rectangle([c.x1 - b * span, top, c.x1 - a * span, top + th], 4 * D, fill=col)
            nx = c.x1 - .4 * span; c.g.rounded_rectangle([nx - 1.2 * D, top - th * .6, nx + 1.2 * D, top + th * 1.6], D, fill=c.fg)
        c.add(None, fn)
    elif key == "NEXT3":
        head(c, "جلسه‌های بعد", "۸ آذر")
        for i, (r, t, s) in enumerate(ROWS[2:2 + min(3, c.lineCap)]): row(c, st(s) or SUBJ[i], t, r)
        space(c)
    elif key == "DATE":
        if c.rows == 0: line(c, "شنبه · ۸ آذر ۱۴۰۵", 14, True)
        else: head(c, "شنبه", ""); big(c, "8", "آذر ۱۴۰۵")
    elif key == "PASS":
        head(c, "دور مطالعه", "دور اول")
        hbox(c, [ring_cell(c, .3, "دور ۱", "از ۳ دور", ACC)] + ([stat_cell(c, "31%", "کل خوانده")] if c.cols >= 2 else []))
    elif key == "BOOK":
        head(c, "کتاب در دست", "اقتصاد")
        line(c, "اقتصاد", 15, True, SUBJ[0]); bar(c, "درس ۳", "48%", .48, SUBJ[0])
        if c.rows >= 2: line(c, "۶۴ صفحه مانده از این کتاب", 12, col=c.fg2)
        space(c)
    return c.layout()

SIZES = [(2, 1), (2, 2), (3, 2), (4, 2), (4, 3), (5, 4)]
def cells_dp(n, m): return 70 * n - 30 + 16, 90 * m - 20

def main():
    os.makedirs(OUT, exist_ok=True)
    os.makedirs(APP + "/res/drawable-nodpi", exist_ok=True)
    for k in KINDS:
        key = k["key"]; low = key.lower()
        w, h = cells_dp(k["w"], k["h"])
        img = render(key, w, h, False)
        img.save(f"{APP}/res/drawable-nodpi/w4prev_{low}.png", optimize=True)
        if "--all" in sys.argv:
            for (n, m) in SIZES:
                ww, hh = cells_dp(n, m)
                for dark in (False, True):
                    canvas = Image.new("RGBA", (int(ww * D) + 40, int(hh * D) + 40), (70, 84, 120, 255) if not dark else (20, 22, 30, 255))
                    canvas.alpha_composite(render(key, ww, hh, dark), (20, 20))
                    canvas.convert("RGB").save(f"{OUT}/{low}_{n}x{m}{'_dark' if dark else ''}.png", optimize=True)
    print("ok")

if __name__ == "__main__":
    main()
