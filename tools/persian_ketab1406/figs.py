"""SVG figure builders (MiniSvg subset: rect,line,text,animate; palette names accent/ink/muted/good/bad/info/soft/surface)."""

def _esc(s): return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

def scansion(syll, marks, feet=None, line=None, animate=True, cell=46):
    """Animated RTL تقطیع table. syll: هجاها (right→left), marks: 'U' / '-' per syllable,
    feet: list of (rokn_name, count). A highlight walks syllable by syllable."""
    n = len(syll)
    W = n * cell + 20
    top = 34 if line else 6
    H = top + 3 * 40 + 10
    p = [f'<svg viewBox="0 0 {W} {H}">']
    if line:
        p.append(f'<text x="{W/2}" y="22" font-size="15" text-anchor="middle" fill="ink">{_esc(line)}</text>')
    total = max(3.0, n * 0.55)
    for i, (s, m) in enumerate(zip(syll, marks)):
        x = W - 10 - (i + 1) * cell
        if animate:
            vals = ["0"] * (n + 1)
            vals[i] = "1"
            if i + 1 <= n: vals[i + 1] = "0"
            p.append(f'<rect x="{x+2}" y="{top}" width="{cell-4}" height="78" rx="8" fill="accent" opacity="0">'
                     f'<animate attributeName="opacity" values="{";".join(["0"]*i + ["0.35","0.35"] + ["0"]*(n-i-1))}" dur="{total:.1f}s" repeatCount="indefinite"/></rect>')
        p.append(f'<rect x="{x+2}" y="{top}" width="{cell-4}" height="36" rx="6" fill="none" stroke="muted" stroke-width="1"/>')
        p.append(f'<text x="{x+cell/2}" y="{top+24}" font-size="14" text-anchor="middle" fill="ink">{_esc(s)}</text>')
        sym = "U" if m == "U" else "—"
        col = "info" if m == "U" else "accent"
        p.append(f'<text x="{x+cell/2}" y="{top+66}" font-size="18" font-weight="bold" text-anchor="middle" fill="{col}">{sym}</text>')
    if feet:
        k = 0
        y = top + 86
        for name, cnt in feet:
            x1 = W - 10 - (k + cnt) * cell
            p.append(f'<rect x="{x1+3}" y="{y}" width="{cnt*cell-6}" height="30" rx="8" fill="soft" stroke="accent" stroke-width="1"/>')
            p.append(f'<text x="{x1+cnt*cell/2}" y="{y+20}" font-size="14" text-anchor="middle" fill="ink">{_esc(name)}</text>')
            k += cnt
            if k < n:
                xs = W - 10 - k * cell
                p.append(f'<line x1="{xs}" y1="{top-2}" x2="{xs}" y2="{y+32}" stroke="bad" stroke-width="1.5" stroke-dasharray="4 3"/>')
    p.append("</svg>")
    return "".join(p)

def boxes(title_items, cols=3, w=110, h=54, gap=10, head=None):
    """Simple RTL concept grid: list of (label, sub) boxes."""
    n = len(title_items)
    rows = (n + cols - 1) // cols
    W = cols * (w + gap) + gap
    top = 36 if head else 8
    H = top + rows * (h + gap) + 4
    p = [f'<svg viewBox="0 0 {W} {H}">']
    if head:
        p.append(f'<text x="{W/2}" y="24" font-size="15" font-weight="bold" text-anchor="middle" fill="accent">{_esc(head)}</text>')
    for i, (a, b) in enumerate(title_items):
        r, c = divmod(i, cols)
        x = W - gap - (c + 1) * (w + gap) + gap
        y = top + r * (h + gap)
        p.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="10" fill="soft" stroke="accent" stroke-width="1"/>')
        p.append(f'<text x="{x+w/2}" y="{y+22}" font-size="13" font-weight="bold" text-anchor="middle" fill="ink">{_esc(a)}</text>')
        if b:
            p.append(f'<text x="{x+w/2}" y="{y+41}" font-size="11" text-anchor="middle" fill="muted">{_esc(b)}</text>')
    p.append("</svg>")
    return "".join(p)

def timeline(points, title=None, w=520):
    """Horizontal RTL timeline: points list of (label_top, label_bottom). Dots appear one by one."""
    n = len(points)
    top = 30 if title else 6
    H = top + 110
    p = [f'<svg viewBox="0 0 {w} {H}">']
    if title:
        p.append(f'<text x="{w/2}" y="20" font-size="15" font-weight="bold" text-anchor="middle" fill="accent">{_esc(title)}</text>')
    y = top + 45
    p.append(f'<line x1="20" y1="{y}" x2="{w-20}" y2="{y}" stroke="muted" stroke-width="3"/>')
    step = (w - 60) / max(1, n - 1)
    for i, (a, b) in enumerate(points):
        x = w - 30 - i * step
        p.append(f'<circle cx="{x}" cy="{y}" r="8" fill="accent" opacity="0.2"><animate attributeName="opacity" values="0.2;1" begin="{i*0.5:.1f}s" dur="0.5s" fill="freeze"/></circle>')
        p.append(f'<text x="{x}" y="{y-16}" font-size="12" font-weight="bold" text-anchor="middle" fill="ink">{_esc(a)}</text>')
        p.append(f'<text x="{x}" y="{y+28}" font-size="11" text-anchor="middle" fill="muted">{_esc(b)}</text>')
    p.append("</svg>")
    return "".join(p)

def compare(left_head, right_head, rows, w=520):
    """Two-column comparison (right column first, RTL)."""
    rh = 30
    H = 40 + len(rows) * rh + 6
    half = (w - 30) / 2
    p = [f'<svg viewBox="0 0 {w} {H}">']
    p.append(f'<rect x="{w-10-half}" y="6" width="{half}" height="28" rx="8" fill="accent"/>')
    p.append(f'<text x="{w-10-half/2}" y="25" font-size="14" font-weight="bold" text-anchor="middle" fill="on-accent">{_esc(right_head)}</text>')
    p.append(f'<rect x="10" y="6" width="{half}" height="28" rx="8" fill="info"/>')
    p.append(f'<text x="{10+half/2}" y="25" font-size="14" font-weight="bold" text-anchor="middle" fill="on-accent">{_esc(left_head)}</text>')
    for i, (r, l) in enumerate(rows):
        y = 40 + i * rh
        p.append(f'<rect x="{w-10-half}" y="{y}" width="{half}" height="{rh-4}" rx="6" fill="soft"/>')
        p.append(f'<text x="{w-10-half/2}" y="{y+18}" font-size="12" text-anchor="middle" fill="ink">{_esc(r)}</text>')
        p.append(f'<rect x="10" y="{y}" width="{half}" height="{rh-4}" rx="6" fill="soft"/>')
        p.append(f'<text x="{10+half/2}" y="{y+18}" font-size="12" text-anchor="middle" fill="ink">{_esc(l)}</text>')
    p.append("</svg>")
    return "".join(p)
