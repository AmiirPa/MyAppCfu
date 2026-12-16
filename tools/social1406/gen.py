#!/usr/bin/env python3
"""DSL -> Kotlin for v7 «کتاب دقیق ۱۴۰۶» social-science books (history/geography/sociology)."""
import re,sys,os,json
FA=str.maketrans('0123456789','۰۱۲۳۴۵۶۷۸۹')
def fa(n): return str(n).translate(FA)
def kq(s):
    s=s.replace('\\','\\\\').replace('"','\\"').replace('$','\\$').replace('\n','\\n')
    return '"'+s+'"'
def parse(path):
    book=None; lessons=[]; L=None; mode=None; buf=[]; figs=[]
    cur_step=None; cur_ex=None; cur_fig=None
    lines=open(path,encoding='utf8').read().split('\n')
    i=0
    def flush_text():
        pass
    while i<len(lines):
        raw=lines[i]; i+=1
        line=raw.rstrip()
        if line.startswith('%'): continue
        if cur_fig is not None and cur_fig.get('_svg') is not None:
            if not cur_fig['_svg'] and line.startswith('@'):
                cur_fig['_kind']=line[1:].strip(); cur_fig['_svg'].append('@'); continue
            if cur_fig.get('_kind'):
                if not line.strip():
                    cur_fig.pop('_svg'); cur_fig['svg']=auto(cur_fig.pop('_kind'),cur_fig.pop('_items',[])); figs.append(cur_fig); cur_fig=None
                else: cur_fig.setdefault('_items',[]).append(line)
                continue
            cur_fig['_svg'].append(raw)
            if '</svg>' in line:
                cur_fig['svg']='\n'.join(cur_fig.pop('_svg')); figs.append(cur_fig); cur_fig=None
            continue
        if line.startswith('#book '):
            p=[x.strip() for x in line[6:].split('|')]
            book=dict(key=p[0],obj=p[1],title=p[2],grade=p[3],subject=p[4],edition=p[5],source=p[6] if len(p)>6 else '',zero=(len(p)>7 and p[7]=='zero'))
            continue
        if line.startswith('#lesson '):
            p=[x.strip() for x in line[8:].split('|')]
            L=dict(id=p[0],num=int(p[1]),title=p[2],chapter=int(p[3]) if len(p)>3 and p[3] else 0,chapterTitle=p[4] if len(p)>4 else '',
                   sub='',why='',min=35,pre=[],base=[],steps=[],ex=[],key=[],trap=[],gl=[],gold=[],mc=None,pages='')
            lessons.append(L); cur_step=None; cur_ex=None; continue
        if L is None: continue
        m=re.match(r'^(\w+\*?):\s?(.*)$',line)
        tag=m.group(1) if m else None
        if line.startswith('## '):
            cur_step=dict(title=line[3:].strip(),text=[],dia=[],trick='')
            L['steps'].append(cur_step); mode='text'; continue
        if tag in ('sub','why','min','pages'):
            L[tag]=m.group(2) if tag!='min' else int(m.group(2)); mode=None; continue
        if tag=='base':
            p=[x.strip() for x in m.group(2).split('|')]; assert len(p)==4, line; L['base'].append(p); continue
        if tag=='pre':
            p=[x.strip() for x in m.group(2).split('|')]; L['pre'].append((p[0],p[1] if len(p)>1 else '')); continue
        if tag=='dia':
            cur_step['dia'].append(m.group(2)); mode='dia'; continue
        if tag=='trick':
            cur_step['trick']=m.group(2); mode=None; continue
        if tag=='ex':
            cur_ex=dict(q=m.group(2),sol=[],ans=''); L['ex'].append(cur_ex); mode='exq'; continue
        if tag=='sol':
            cur_ex['sol'].append(m.group(2)); mode='sol'; continue
        if tag=='ans':
            cur_ex['ans']=m.group(2); mode=None; continue
        if tag in ('key','trap','gold'):
            L[tag].append(m.group(2)); mode=None; continue
        if tag=='gl':
            t,v=m.group(2).split('=',1); L['gl'].append((t.strip(),v.strip())); mode=None; continue
        if tag=='mc':
            L['mc']=dict(q=m.group(2),o=[],c=-1,x=''); mode=None; continue
        if tag in ('o','o*'):
            if tag=='o*': L['mc']['c']=len(L['mc']['o'])
            L['mc']['o'].append(m.group(2)); continue
        if tag=='mcx':
            L['mc']['x']=m.group(2); continue
        if tag=='fig':
            p=[x.strip() for x in m.group(2).split('|')]
            cur_fig=dict(lesson=L['id'],id=p[0],after=int(p[1]),title=p[2],caption=p[3] if len(p)>3 else '',source=p[4] if len(p)>4 else '',_svg=[])
            continue
        # continuation lines
        if mode=='text' and cur_step is not None: cur_step['text'].append(raw)
        elif mode=='dia': cur_step['dia'].append(raw)
        elif mode=='sol': cur_ex['sol'].append(raw)
        elif mode=='exq': cur_ex['q']+='\n'+raw
        elif line.strip(): raise SystemExit(f'{path}:{i}: stray line: {line[:60]}')
    for L in lessons:
        if not L['base']: continue
        lines=[]
        for t,d,e,fid in L['base']:
            ref=ZERO.get(fid)
            lines.append(f'• {t}: {d} مثال: {e}'+(f' (اگر نیاز داری: «{ref}»)' if ref else ''))
        byf={}
        for t,d,e,fid in L['base']:
            if fid and fid!='-': byf.setdefault(fid,[]).append(t)
        have=[a for a,_ in L['pre']]
        for fid,ts in byf.items():
            if fid not in have and fid!=L['id']:
                L['pre'].append((fid,'پایه از صفر مطلق — معنای ساده: '+'، '.join(ts)))
        L['steps'].insert(0,dict(title='اول این‌ها رو بلد باش',text=['این درس از این واژه‌ها استفاده می‌کند. هر کدام را در یک جملهٔ ساده با یک مثال کوچک ببین؛ اگر یکی را نمی‌دانی، اول درس «پایه از صفر مطلق» کنارش را بخوان.']+lines,dia=[],trick='یک واژهٔ نامفهوم = یک تست از دست رفته؛ اول این فهرست، بعد درس.'))
        for g in figs:
            if g['lesson']==L['id']: g['after']+=1
    # افزوده‌های کامیت cb0d7c67 (AI Studio): فقط فیلدهای خالی؛ برچسب «در کتاب نیست» در tools/notinbook/notinbook.tsv
    sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
    import aistudio_cb0d7c67 as AIS
    for L in lessons:
        P=AIS.PATCH.get(L['id'])
        if not P: continue
        for num,d in P.get('steps',{}).items():
            st=L['steps'][num-1]
            if 'dia' in d: assert not clean(st['dia']),(L['id'],num); st['dia']=d['dia'].split('\n')
            if 'tr' in d: assert not st['trick'],(L['id'],num); st['trick']=d['tr']
        if 'gold' in P: assert not L['gold'],L['id']; L['gold']=list(P['gold'])
    return book,lessons,figs
ZERO={}
def esc(t): return t.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;')
def auto(kind,items):
    if kind=='timeline':
        ev=[[x.strip() for x in it.split('|')] for it in items]
        n=len(ev); S=48 if any(len(e[1])>4 for e in ev if len(e)>1) else 38; H=26+S*n; o=[f'<svg viewBox="0 0 340 {H}">']
        o.append(f'  <line x1="292" y1="14" x2="292" y2="{H-12}" stroke="muted" stroke-width="2"/>')
        o.append(f'  <line x1="292" y1="14" x2="292" y2="{H-12}" stroke="accent" stroke-width="4" stroke-dasharray="{H}" stroke-dashoffset="{H}"><animate attributeName="stroke-dashoffset" values="{H};0" dur="{max(3,n)}s" fill="freeze"/></line>')
        for k,e in enumerate(ev):
            y=30+S*k+(8 if S==48 else 0); lab=e[0]; yr=e[1] if len(e)>1 else ''; sub=e[2] if len(e)>2 else ''
            o.append(f'  <circle cx="292" cy="{y}" r="7" fill="accent"/>')
            o.append(f'  <text x="306" y="{y+4}" font-size="10" font-weight="bold" fill="accent">{esc(yr)}</text>' if len(yr)<=4 else f'  <text x="280" y="{y-8}" font-size="10" font-weight="bold" fill="accent" text-anchor="end">{esc(yr)}</text>')
            o.append(f'  <text x="280" y="{y+5 if len(yr)<=4 else y+7}" font-size="12" fill="ink" text-anchor="end">{esc(lab)}</text>')
            if sub: o.append(f'  <text x="280" y="{y+19}" font-size="9.5" fill="muted" text-anchor="end">{esc(sub)}</text>')
        o.append(f'  <circle cx="292" cy="{30+(8 if S==48 else 0)}" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="{";".join(str(30+S*k+(8 if S==48 else 0)) for k in range(n))}" dur="{2*n}s" repeatCount="indefinite"/></circle>')
        o.append('</svg>'); return '\n'.join(o)
    if kind=='bars':
        rows=[[x.strip() for x in it.split('|')] for it in items]
        vals=[float(r[1]) for r in rows]; mx=max(vals); n=len(rows); H=20+34*n
        o=[f'<svg viewBox="0 0 340 {H}">']
        for k,r in enumerate(rows):
            y=14+34*k; w=round(190*float(r[1])/mx,1); lab=r[0]; disp=r[2] if len(r)>2 else r[1]
            o.append(f'  <text x="334" y="{y+15}" font-size="11" fill="ink" text-anchor="end">{esc(lab)}</text>')
            o.append(f'  <rect x="{230-w}" y="{y+2}" width="{w}" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;{230-w}" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;{w}" dur="1.6s" fill="freeze"/></rect>')
            o.append(f'  <text x="{226-w}" y="{y+15}" font-size="10" font-weight="bold" fill="ink" text-anchor="end">{esc(disp)}</text>')
        o.append('</svg>'); return '\n'.join(o)
    if kind=='tree':
        root=items[0].strip(); ch=[]
        for it in items[1:]:
            a,_,b=it.strip().lstrip('-').strip().partition(':'); ch.append((a.strip(),[x.strip() for x in b.split(';') if x.strip()]))
        rowh=[max(34,14+15*max(1,(len('، '.join(l))+29)//30)) for _,l in ch]
        H=56+sum(rowh)+8*len(ch); o=[f'<svg viewBox="0 0 340 {H}">']
        o.append(f'  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">{esc(root)}</text>')
        y=50; o.append(f'  <line x1="330" y1="38" x2="330" y2="{H-24}" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>')
        for k,(a,l) in enumerate(ch):
            h=rowh[k]
            o.append(f'  <line x1="330" y1="{y+16}" x2="322" y2="{y+16}" stroke="muted" stroke-width="1.5"/>')
            o.append(f'  <rect x="214" y="{y}" width="108" height="{h}" rx="8" fill="soft" stroke="accent"/><text x="268" y="{y+h/2+4}" font-size="{11 if len(a)<=12 else 9.5}" font-weight="bold" fill="ink" text-anchor="middle">{esc(a)}</text>')
            txt='، '.join(l); words=txt.split(' '); lines=['']
            for w in words:
                if len(lines[-1])+len(w)>30: lines.append('')
                lines[-1]=(lines[-1]+' '+w).strip()
            for j,ln in enumerate(lines): o.append(f'  <text x="206" y="{y+15+15*j}" font-size="10" fill="ink" text-anchor="end">{esc(ln)}</text>')
            y+=h+8
        o.append(f'  <rect x="214" y="50" width="108" height="{rowh[0]}" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="{";".join(str(50+sum(rowh[:k])+8*k) for k in range(len(ch)))}" dur="{2*len(ch)}s" repeatCount="indefinite"/></rect>' if len(set(rowh))==1 else '')
        o.append('</svg>'); return '\n'.join(x for x in o if x)
    raise SystemExit('unknown fig kind '+kind)
def clean(lines):
    s='\n'.join(lines).strip()
    s=re.sub(r'\n{3,}','\n\n',s)
    return s
def emit(book,lessons,figs,outdir):
    G=book['grade']; subj=book['subject']; obj=book['obj']
    ed=book['edition']
    o=[]
    o.append('package com.example.data.curriculum\n')
    o.append('/**')
    o.append(f' * v7 «کتاب دقیق ۱۴۰۶» — {book["title"]}')
    o.append(f' * مبنا: {"درس‌نامهٔ پایه از صفر (تألیف برنامه؛ تعریف‌ها هم‌راستا با کتاب‌های درسی)" if book.get("zero") else "PDF رسمی کتاب درسی"} ({ed}) — {book["source"]}')
    o.append(' * ساختار، شماره و عنوان درس‌ها و ترتیب عنوان‌های داخلی دقیقاً مطابق کتاب است؛ توضیح‌ها با زبان خود برنامه')
    o.append(' * (بازنویسی آموزشی، نه رونوشت متن کتاب). این فایل با ابزار tools/social1406/gen.py از متن منبع تولید شده است.')
    o.append(' */')
    o.append(f'object {obj} {{')
    o.append(f'    const val BOOK_TITLE = {kq(book["title"])}')
    o.append('')
    o.append('    val lessons: List<ZeroLesson> by lazy { listOf(' + ', '.join(f'l{L["num"]:02d}()' for L in lessons) + ') }')
    o.append('')
    o.append('    /** پیش‌نیازهای صریح هر درس (شناسهٔ درس پیش‌نیاز → دلیل). */')
    o.append('    val prerequisites: Map<String, List<Pair<String, String>>> = mapOf(')
    pr=[L for L in lessons if L['pre']]
    for j,L in enumerate(pr):
        items=', '.join(f'{kq(a)} to {kq(b)}' for a,b in L['pre'])
        o.append(f'        {kq(L["id"])} to listOf({items})' + (',' if j<len(pr)-1 else ''))
    o.append('    )')
    for L in lessons:
        n=L['num']
        assert L['mc'] and L['mc']['c']>=0, L['id']+' miniCheck'
        o.append('')
        o.append(f'    private fun l{n:02d}() = ZeroLesson(')
        o.append(f'        id = {kq(L["id"])},')
        o.append(f'        subjectId = {kq(subj)},')
        o.append(f'        orderIndex = {n},')
        o.append(f'        levelBadge = {kq("پایه — تألیفی" if book.get("zero") else (book["short"] if "short" in book else "کتاب درسی"))},')
        o.append(f'        title = {kq(("پایه از صفر مطلق "+fa(n)+": " if book.get("zero") else "درس "+fa(n)+": ")+L["title"])},')
        o.append(f'        subtitle = {kq(L["sub"])},')
        o.append(f'        estimatedMinutes = {L["min"]},')
        o.append(f'        whyStudentsStruggle = {kq(L["why"] or L["sub"])},')
        o.append('        steps = listOf(')
        for k,s in enumerate(L['steps']):
            o.append('            ZeroStep(')
            o.append(f'                stepNumber = {k+1},')
            o.append(f'                title = {kq(s["title"])},')
            o.append(f'                simpleExplanation = {kq(clean(s["text"]))},')
            o.append(f'                visualDiagramText = {kq(clean(s["dia"]))},')
            o.append(f'                memoryTrick = {kq(s["trick"])}')
            o.append('            )' + (',' if k<len(L['steps'])-1 else ''))
        o.append('        ),')
        o.append('        goldenFormulas = listOf(' + ', '.join(kq(x) for x in L['gold']) + '),')
        o.append('        workedExamples = listOf(')
        for k,e in enumerate(L['ex']):
            o.append(f'            WorkedExample(question = {kq(e["q"].strip())}, stepByStepSolution = {kq(clean(e["sol"]))}, commonTrapAlert = {kq(e["ans"])})' + (',' if k<len(L['ex'])-1 else ''))
        o.append('        ),')
        mc=L['mc']
        o.append(f'        miniCheck = MiniCheckQuestion(question = {kq(mc["q"])}, options = listOf(' + ', '.join(kq(x) for x in mc['o']) + f'), correctIndex = {mc["c"]}, explanation = {kq(mc["x"])}),')
        o.append(f'        grade = Grade.{G},')
        o.append(f'        bookTitle = BOOK_TITLE,')
        o.append(f'        chapterNumber = {L["chapter"]},')
        o.append(f'        chapterTitle = {kq(L["chapterTitle"])},')
        # پایهٔ دهم: درس‌های «پایه از صفر» (hist0/soc0/geo0) در همان پوشه‌اند؛ شمارهٔ بخش کتاب دهم بعد از آن‌ها می‌آید
        # تا مرتب‌سازی (پوشه، sectionNumber) پیش‌نیاز صفر را پیش از درس کتاب نگه دارد. فقط برای مرتب‌سازی است؛ شمارهٔ درس در عنوان و نمایه همان n است.
        sec=n+100 if (G=='G10' and not book.get('zero')) else n
        o.append(f'        sectionNumber = {sec},')
        o.append('        keyPoints = listOf(' + ', '.join(kq(x) for x in L['key']) + '),')
        o.append('        examTraps = listOf(' + ', '.join(kq(x) for x in L['trap']) + '),')
        o.append('        glossary = listOf(' + ', '.join(f'GlossaryItem({kq(a)}, {kq(b)})' for a,b in L['gl']) + ')')
        o.append('    )')
    o.append('}')
    open(os.path.join(outdir,'data/curriculum',obj+'.kt'),'w').write('\n'.join(o)+'\n')
    # figures
    if figs:
        f=[]
        f.append('package com.example.data.figures\n')
        f.append(f'/** شکل‌های v7 برای «{book["title"]}» (طراحی آموزشی برنامه؛ ارجاع صفحه در source). تولیدشده با tools/social1406/gen.py */')
        f.append(f'object {obj}Figures : LessonFigureSet {{')
        f.append('    override val figures: List<LessonFigure> by lazy { listOf(' + ', '.join(f'f{k}()' for k in range(len(figs))) + ') }')
        for k,g in enumerate(figs):
            assert '"""' not in g['svg'] and '$' not in g['svg']
            f.append('')
            f.append(f'    private fun f{k}() = LessonFigure(')
            f.append(f'        id = {kq(g["id"])},')
            f.append(f'        lessonId = {kq(g["lesson"])},')
            f.append(f'        afterStep = {g["after"]},')
            f.append(f'        title = {kq(g["title"])},')
            f.append(f'        caption = {kq(g["caption"])},')
            f.append(f'        source = {kq(g["source"])},')
            f.append('        svg = """\n'+g['svg'].strip()+'\n""".trimIndent()')
            f.append('    )')
        f.append('}')
        open(os.path.join(outdir,'data/figures',obj+'Figures.kt'),'w').write('\n'.join(f)+'\n')
    # checks
    ids=[L['id'] for L in lessons]
    for g in figs:
        L=[x for x in lessons if x['id']==g['lesson']][0]
        assert g['after']<=len(L['steps']), g['id']
    stats=dict(lessons=len(lessons),steps=sum(len(L['steps']) for L in lessons),examples=sum(len(L['ex']) for L in lessons),figs=len(figs),
               minex=min(len(L['ex']) for L in lessons))
    return stats
if __name__=='__main__':
    src=sys.argv[1]; out=sys.argv[2]
    b,ls,fg=parse(src)
    b['short']={'G10':'پایه دهم','G11':'پایه یازدهم','G12':'پایه دوازدهم'}[b['grade']]
    print(json.dumps(emit(b,ls,fg,out),ensure_ascii=False))
