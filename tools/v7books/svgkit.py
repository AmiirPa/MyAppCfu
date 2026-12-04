# ابزار کوچک ساخت شکل‌های SVG برای درس‌های v7 (فقط تگ‌های مجاز gen.check_svg).
# رنگ‌ها نام توکن‌اند (ink, muted, accent, soft, good, bad, info) و برنامه آن‌ها را به رنگ پوسته برمی‌گرداند.

def _esc(s):
    # متن داخل <text>: «<» و «>» خام (مثل «۰ < r < ۱») تگ تازه به حساب می‌آید و MiniSvg خطا می‌دهد.
    return str(s).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def _t(x, y, s, size=10, fill="ink", anchor="middle", extra=""):
    return '<text x="%d" y="%d" text-anchor="%s" font-size="%d" fill="%s"%s>%s</text>' % (x, y, anchor, size, fill, extra, _esc(s))


def flow(title, items, color="accent", last="good", w=340, anim=True):
    """جعبه‌های پشت سر هم از راست به چپ (ترتیب خواندن فارسی) + نقطهٔ متحرک روی مسیر."""
    n = len(items)
    gap = 6
    bw = (w - 20 - gap * (n - 1)) // n
    h = 120
    o = ['<svg viewBox="0 0 %d %d">' % (w, h), _t(w // 2, 18, title, 12)]
    xs = []
    for i, it in enumerate(items):
        x = w - 10 - (i + 1) * bw - i * gap
        xs.append(x + bw // 2)
        c = last if (i == n - 1 and last) else color
        o.append('<rect x="%d" y="34" width="%d" height="52" rx="9" fill="%s" fill-opacity="0.18" stroke="%s"/>' % (x, bw, c, c))
        lines = it.split("|")
        y0 = 60 - (len(lines) - 1) * 7
        for j, ln in enumerate(lines):
            o.append(_t(x + bw // 2, y0 + j * 14, ln, 8 if bw < 62 else (9 if bw < 80 else 10)))
    if anim and n > 1:
        vals = ";".join(str(v) for v in xs + [xs[-1]])
        o.append('<circle cx="%d" cy="100" r="5" fill="%s"><animate attributeName="cx" values="%s" dur="%ds" repeatCount="indefinite"/></circle>' % (xs[0], color, vals, n + 1))
    o.append("</svg>")
    return "\n".join(o)


def cols(title, columns, w=340, h=135, pulse=None):
    """ستون‌های مقایسه‌ای: columns = [(سرتیتر, [سطرها], رنگ)] از راست به چپ."""
    n = len(columns)
    gap = 6
    bw = (w - 20 - gap * (n - 1)) // n
    o = ['<svg viewBox="0 0 %d %d">' % (w, h), _t(w // 2, 18, title, 12)]
    for i, (head, lines, c) in enumerate(columns):
        x = w - 10 - (i + 1) * bw - i * gap
        o.append('<rect x="%d" y="28" width="%d" height="%d" rx="9" fill="%s" fill-opacity="0.12" stroke="%s"/>' % (x, bw, h - 36, c, c))
        o.append(_t(x + bw // 2, 46, head, 9 if bw < 70 else 11, c))
        for j, ln in enumerate(lines):
            o.append(_t(x + bw // 2, 66 + j * 16, ln, 8 if bw < 70 else 9))
        if pulse is not None and i == pulse:
            o.append('<rect x="%d" y="26" width="%d" height="%d" rx="10" fill="none" stroke="%s" stroke-width="2"><animate attributeName="stroke-opacity" values="0;1;0" dur="2.4s" repeatCount="indefinite"/></rect>' % (x - 2, bw + 4, h - 32, c))
    o.append("</svg>")
    return "\n".join(o)


def table(title, header, rows, w=340, hl=None):
    """جدول ساده؛ ستون اول در راست. hl = شمارهٔ سطری که چشمک می‌زند."""
    nc = len(header)
    cw = (w - 20) // nc
    rh = 20
    h = 40 + rh * (len(rows) + 1) + 8
    o = ['<svg viewBox="0 0 %d %d">' % (w, h), _t(w // 2, 18, title, 12)]
    y = 30
    for r, row in enumerate([header] + rows):
        if r == 0:
            o.append('<rect x="10" y="%d" width="%d" height="%d" fill="accent" fill-opacity="0.18"/>' % (y, cw * nc, rh))
        elif hl is not None and r - 1 == hl:
            o.append('<rect x="10" y="%d" width="%d" height="%d" fill="good" fill-opacity="0.2"><animate attributeName="fill-opacity" values="0.05;0.35;0.05" dur="2.2s" repeatCount="indefinite"/></rect>' % (y, cw * nc, rh))
        for c, cell in enumerate(row):
            x = w - 10 - c * cw - cw // 2
            o.append(_t(x, y + 14, cell, 10, "ink" if r else "accent"))
        o.append('<line x1="10" y1="%d" x2="%d" y2="%d" stroke="muted" stroke-opacity="0.5"/>' % (y + rh, 10 + cw * nc, y + rh))
        y += rh
    o.append("</svg>")
    return "\n".join(o)


def plot(title, series, xr, yr, w=340, h=210, xl="x", yl="y", ticks_x=None, ticks_y=None, dots=None, labels=None):
    """نمودار روی دستگاه مختصات. series = [(نقاط [(x,y)], رنگ, پیوسته؟)]؛ dots = [(x,y,رنگ,پر؟)]."""
    L, R, T, B = 34, w - 12, 26, h - 24
    def X(v): return L + (v - xr[0]) * (R - L) / float(xr[1] - xr[0])
    def Y(v): return B - (v - yr[0]) * (B - T) / float(yr[1] - yr[0])
    o = ['<svg viewBox="0 0 %d %d">' % (w, h), _t(w // 2, 16, title, 11)]
    x0 = X(0) if xr[0] <= 0 <= xr[1] else L
    y0 = Y(0) if yr[0] <= 0 <= yr[1] else B
    o.append('<line x1="%d" y1="%d" x2="%d" y2="%d" stroke="muted"/>' % (L - 4, y0, R, y0))
    o.append('<line x1="%d" y1="%d" x2="%d" y2="%d" stroke="muted"/>' % (x0, B + 4, x0, T))
    o.append(_t(R - 2, y0 - 4, xl, 10, "muted", "end"))
    o.append(_t(x0 + 4, T + 2, yl, 10, "muted", "start"))
    for v in (ticks_x or []):
        o.append('<line x1="%d" y1="%d" x2="%d" y2="%d" stroke="muted"/>' % (X(v), y0 - 3, X(v), y0 + 3))
        o.append(_t(X(v), y0 + 14, fa(v), 9, "muted"))
    for v in (ticks_y or []):
        o.append('<line x1="%d" y1="%d" x2="%d" y2="%d" stroke="muted"/>' % (x0 - 3, Y(v), x0 + 3, Y(v)))
        o.append(_t(x0 - 5, Y(v) + 3, fa(v), 9, "muted", "end"))
    for k, (pts, c, cont) in enumerate(series):
        if cont:
            p = " ".join("%d,%d" % (X(a), Y(b)) for a, b in pts)
            o.append('<polyline points="%s" fill="none" stroke="%s" stroke-width="2" stroke-dasharray="900" stroke-dashoffset="900"><animate attributeName="stroke-dashoffset" values="900;0" dur="2.5s" begin="%ds" fill="freeze"/></polyline>' % (p, c, k))
        else:
            for a, b in pts:
                o.append('<circle cx="%d" cy="%d" r="3.5" fill="%s"/>' % (X(a), Y(b), c))
    for a, b, c, full in (dots or []):
        o.append('<circle cx="%d" cy="%d" r="4" fill="%s" stroke="%s" stroke-width="1.5"/>' % (X(a), Y(b), c if full else "soft", c))
    for a, b, s, c in (labels or []):
        o.append(_t(X(a), Y(b), s, 9, c))
    o.append("</svg>")
    return "\n".join(o)


def segs(f_pieces, closed):
    """برای نمودار پله‌ای: f_pieces = [(x1,x2,y)] → series و dots (سر بسته/باز)."""
    ser, dots = [], []
    for (a, b, y), (ca, cb) in zip(f_pieces, closed):
        ser.append(([(a, y), (b, y)], "accent", True))
        dots.append((a, y, "accent", ca)); dots.append((b, y, "accent", cb))
    return ser, dots


_FA = str.maketrans("0123456789.-", "۰۱۲۳۴۵۶۷۸۹/−")


def fa(v):
    if isinstance(v, float) and v.is_integer():
        v = int(v)
    return str(v).translate(_FA)
