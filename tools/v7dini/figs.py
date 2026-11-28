from xml.sax.saxutils import escape as X
def _wrap(t,maxc):
    w=t.split(' '); lines=['']
    for x in w:
        if len(lines[-1])+len(x)+1>maxc and lines[-1]: lines.append(x)
        else: lines[-1]=(lines[-1]+' '+x).strip()
    return lines
def tree(root,children,cols=2,anim=True):
    """root box on top, children in grid below with connector lines"""
    W=340; bw=(W-20-(cols-1)*10)/cols; maxc=int(bw/6.2)
    rows=[children[i:i+cols] for i in range(0,len(children),cols)]
    rl=_wrap(root,48); rh=16+14*len(rl)
    out=[f'<rect x="20" y="8" width="300" height="{rh}" rx="10" fill="accent"/>']
    for k,l in enumerate(rl): out.append(f'<text x="170" y="{8+20+14*k}" font-size="12" font-weight="bold" text-anchor="middle" fill="on-accent">{X(l)}</text>')
    y=8+rh+22; parts=[]
    for r in rows:
        hs=[16+13*len(_wrap(c,maxc)) for c in r]; h=max(hs)
        for j,c in enumerate(r):
            x=W-10-(j+1)*bw-j*10  # RTL: first item on the right
            cx=x+bw/2
            out.append(f'<line x1="170" y1="{8+rh}" x2="{cx:.0f}" y2="{y}" stroke="muted" stroke-width="1"/>')
            g=f'<g><rect x="{x:.0f}" y="{y}" width="{bw:.0f}" height="{h}" rx="8" fill="soft" stroke="accent" stroke-width="1"/>'
            for k,l in enumerate(_wrap(c,maxc)): g+=f'<text x="{cx:.0f}" y="{y+18+13*k}" font-size="11" text-anchor="middle" fill="ink">{X(l)}</text>'
            if anim: g+=f'<animate attributeName="opacity" values="0;1" dur="0.6s" begin="{0.2+0.25*len(parts)}s" fill="freeze"/>'
            g+='</g>'; parts.append(g)
        y+=h+12
    return f'<svg viewBox="0 0 {W} {y}">'+''.join(out)+''.join(parts)+'</svg>'
def chain(items,title=None):
    """vertical flow with arrows, top to bottom"""
    W=340; out=[]; y=8
    if title:
        out.append(f'<text x="170" y="20" font-size="12" font-weight="bold" text-anchor="middle" fill="ink">{X(title)}</text>'); y=30
    for i,c in enumerate(items):
        ls=_wrap(c,46); h=14+14*len(ls)
        g=f'<g><rect x="30" y="{y}" width="280" height="{h}" rx="9" fill="{"accent" if i==len(items)-1 else "soft"}" stroke="accent" stroke-width="1"/>'
        for k,l in enumerate(ls): g+=f'<text x="170" y="{y+18+14*k}" font-size="11" text-anchor="middle" fill="{"on-accent" if i==len(items)-1 else "ink"}">{X(l)}</text>'
        g+=f'<animate attributeName="opacity" values="0;1" dur="0.5s" begin="{0.1+0.35*i}s" fill="freeze"/></g>'
        out.append(g); y+=h
        if i<len(items)-1:
            out.append(f'<line x1="170" y1="{y+1}" x2="170" y2="{y+13}" stroke="accent" stroke-width="2"/><polygon points="164,{y+11} 176,{y+11} 170,{y+17}" fill="accent"/>'); y+=18
    return f'<svg viewBox="0 0 {W} {y+6}">'+''.join(out)+'</svg>'
def compare(lt,rt,left,right):
    """two-column comparison table: right column first (RTL)"""
    W=340; n=max(len(left),len(right)); out=[]
    out.append(f'<rect x="174" y="6" width="160" height="26" rx="8" fill="accent"/><text x="254" y="24" font-size="12" font-weight="bold" text-anchor="middle" fill="on-accent">{X(rt)}</text>')
    out.append(f'<rect x="6" y="6" width="160" height="26" rx="8" fill="info"/><text x="86" y="24" font-size="12" font-weight="bold" text-anchor="middle" fill="on-accent">{X(lt)}</text>')
    y=38
    for i in range(n):
        a=_wrap(right[i] if i<len(right) else '',25); b=_wrap(left[i] if i<len(left) else '',25)
        h=10+13*max(len(a),len(b))
        out.append(f'<rect x="174" y="{y}" width="160" height="{h}" rx="6" fill="soft"/><rect x="6" y="{y}" width="160" height="{h}" rx="6" fill="soft"/>')
        for k,l in enumerate(a): out.append(f'<text x="254" y="{y+15+13*k}" font-size="10.5" text-anchor="middle" fill="ink">{X(l)}</text>')
        for k,l in enumerate(b): out.append(f'<text x="86" y="{y+15+13*k}" font-size="10.5" text-anchor="middle" fill="ink">{X(l)}</text>')
        y+=h+5
    return f'<svg viewBox="0 0 {W} {y+2}">'+''.join(out)+'</svg>'
