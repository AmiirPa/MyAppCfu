import json,re,os
SRC=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
_d=json.load(open(os.path.join(SRC,'quran-simple.json')))['data']['surahs']
QURAN={(s['number'],a['numberInSurah']):a['text'].replace('\ufeff','') for s in _d for a in s['ayahs']}
BISM='بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ'
SURAH="""فاتحه بقره آل‌عمران نساء مائده انعام اعراف انفال توبه یونس هود یوسف رعد ابراهیم حجر نحل اسراء کهف مریم طه انبیاء حج مؤمنون نور فرقان شعراء نمل قصص عنکبوت روم لقمان سجده احزاب سبأ فاطر یس صافات ص زمر غافر فصلت شوری زخرف دخان جاثیه احقاف محمد فتح حجرات ق ذاریات طور نجم قمر الرحمن واقعه حدید مجادله حشر ممتحنه صف جمعه منافقون تغابن طلاق تحریم ملک قلم حاقه معارج نوح جن مزمل مدثر قیامت انسان مرسلات نبأ نازعات عبس تکویر انفطار مطففین انشقاق بروج طارق اعلی غاشیه فجر بلد شمس لیل ضحی شرح تین علق قدر بینه زلزال عادیات قارعه تکاثر عصر همزه فیل قریش ماعون کوثر کافرون نصر مسد اخلاص فلق ناس""".split()
assert len(SURAH)==114
FA=str.maketrans('0123456789','۰۱۲۳۴۵۶۷۸۹')
def fa(n): return str(n).translate(FA)
def ayah(s,a):
    t=QURAN[(s,a)]
    if a==1 and s not in (1,9) and t.startswith('بِسْمِ'):
        t=' '.join(t.split(' ')[4:]).strip()
    return t.replace(' ۛ','').replace(' ۖ','').replace(' ۗ','').replace(' ۚ','').replace(' ۙ','').replace(' ۘ','').replace('۞ ','').replace(' ۩','').replace('۩','')
def ref(s,a1,a2=None):
    n=SURAH[s-1].replace('‌',' ') if False else SURAH[s-1]
    if a2 and a2!=a1: return f'{n}، آیات {fa(a1)} تا {fa(a2)}' if a2-a1>1 else f'{n}، آیات {fa(a1)} و {fa(a2)}'
    return f'{n}، آیهٔ {fa(a1)}'
def qtext(s,a1,a2=None,part=None):
    a2=a2 or a1
    if part is not None:  # explicit fragment given (book quotes part of ayah)
        return part
    return ' '.join(f'﴿{ayah(s,a)}﴾ ({fa(a)})' for a in range(a1,a2+1))
def Q(s,a1,a2=None,tr='',part=None):
    """Arabic with full harakat (Tanzil quran-simple) + book translation + reference"""
    ar=qtext(s,a1,a2,part)
    out=f'📖 {ar}\n'
    if tr: out+=f'ترجمهٔ کتاب: «{tr}»\n'
    out+=f'({ref(s,a1,a2)})'
    return out
def kstr(s):
    s=s.replace('\\','\\\\').replace('"','\\"').replace('$','\\$').replace('\n','\\n')
    return '"'+s+'"'
def klist(items,ind):
    if not items: return 'emptyList()'
    return 'listOf(\n'+',\n'.join(ind+'    '+x for x in items)+'\n'+ind+')'
EXPAND=re.compile(r'\{\{Q:(\d+):([0-9~,\-]+)(?:\|([^}]*))?\}\}')
def expand(t):
    def r(m):
        s=int(m.group(1)); parts=[]; nums=[]
        for spec in m.group(2).split(','):
            if '~' in spec:
                a,w=spec.split('~'); a=int(a); i,j=map(int,w.split('-'))
                ws=ayah(s,a).split(' ')
                pre='... ' if i>0 else ''; post=' ...' if j<len(ws) else ''
                parts.append(f'﴿{pre}{" ".join(ws[i:j])}{post}﴾ ({fa(a)})'); nums.append(a)
            elif '-' in spec:
                a,b=map(int,spec.split('-'))
                for k in range(a,b+1): parts.append(f'﴿{ayah(s,k)}﴾ ({fa(k)})'); nums.append(k)
            else:
                a=int(spec); parts.append(f'﴿{ayah(s,a)}﴾ ({fa(a)})'); nums.append(a)
        out='📖 '+' '.join(parts)+'\n'
        tr=m.group(3)
        if tr and tr.startswith('§'): out+=f'ترجمه (از ما؛ کتاب این ترجمه را نیاورده): «{tr[1:]}»\n'
        elif tr and tr.startswith('¶'): out+=f'ترجمه: «{tr[1:]}»\n'
        elif tr: out+=f'ترجمهٔ کتاب: «{tr}»\n'
        a1,a2=min(nums),max(nums)
        return out+f'({ref(s,a1,a2 if a2!=a1 else None)})'
    return EXPAND.sub(r,t)
def lesson_kt(L,fn):
    I='        '
    steps=[]
    for n,st in enumerate(L['steps'],1):
        steps.append('ZeroStep(\n'+I+'    stepNumber = %d,\n'%n+I+'    title = %s,\n'%kstr(st['t'])+I+'    simpleExplanation = %s,\n'%kstr(expand(st['b']).strip())
            +I+'    visualDiagramText = %s,\n'%kstr(st.get('d','').strip())+I+'    memoryTrick = %s\n'%kstr(st.get('m','').strip())+I+')')
    exs=['WorkedExample(\n'+I+'    question = %s,\n'%kstr(expand(q))+I+'    stepByStepSolution = %s,\n'%kstr(expand(s))+I+'    commonTrapAlert = %s\n'%kstr(t)+I+')' for q,s,t in L['ex']]
    mq,mo,mi,me=L['mini']
    gl=['GlossaryItem(%s, %s)'%(kstr(a),kstr(b)) for a,b in L.get('gloss',[])]
    return f'''    private fun {fn}(): ZeroLesson = ZeroLesson(
        id = {kstr(L['id'])},
        subjectId = {kstr(L['subject'])},
        orderIndex = {L['order']},
        levelBadge = {kstr(L['badge'])},
        title = {kstr(L['title'])},
        subtitle = {kstr(L['sub'])},
        estimatedMinutes = {L.get('min',40)},
        whyStudentsStruggle = {kstr(L['why'])},
        steps = {klist(steps,I)},
        goldenFormulas = {klist([kstr(x) for x in L.get('gold',[])],I)},
        workedExamples = {klist(exs,I)},
        miniCheck = MiniCheckQuestion(
            question = {kstr(mq)},
            options = {klist([kstr(x) for x in mo],I+'    ')},
            correctIndex = {mi},
            explanation = {kstr(me)}
        ),
        grade = Grade.{L['grade']},
        bookTitle = {kstr(L['book'])},
        chapterNumber = {L.get('chapter',0)},
        chapterTitle = {kstr(L.get('chapterTitle',''))},
        sectionNumber = {L['num']},
        keyPoints = {klist([kstr(x) for x in L.get('keys',[])],I)},
        examTraps = {klist([kstr(x) for x in L.get('traps',[])],I)},
        glossary = {klist(gl,I)}
    )
'''
def fig_kt(F):
    return f'''        LessonFigure(
            id = {kstr(F['id'])},
            lessonId = {kstr(F['lesson'])},
            afterStep = {F['after']},
            title = {kstr(F['title'])},
            caption = {kstr(F.get('caption',''))},
            source = {kstr(F.get('source',''))},
            svg = {kstr(F['svg'].strip())}
        )'''
def write_book(path,obj,doc,lessons,figobj=None,figs=None,figpath=None):
    fns=[]; body=''
    for i,L in enumerate(lessons):
        fn='l%02d'%L['num']
        if fn in fns: fn='p%02d'%(i+1)  # درس‌های پایه همه num=0 دارند؛ نام تابع باید یکتا باشد
        fns.append(fn); body+=lesson_kt(L,fn)+'\n'
    kt=f'''package com.example.data.curriculum

/**
{doc}
 *
 * این فایل با اسکریپت تولید شده است (متن آیات از متن استاندارد Tanzil «quran-simple» با اعراب کامل؛
 * ترجمهٔ آیات و ساختار درس‌ها مطابق کتاب درسی رسمی). برای اصلاح، دادهٔ منبع را ویرایش و دوباره تولید کنید.
 */
object {obj} {{
    val lessons: List<ZeroLesson> by lazy(LazyThreadSafetyMode.PUBLICATION) {{
        listOf({', '.join(f+'()' for f in fns)})
    }}

{body}}}
'''
    open(path,'w').write(kt)
    if figs:
        fk='package com.example.data.figures\n\n/** شکل‌های '+doc.split('\n')[0].strip(' *')+' */\nobject '+figobj+' : LessonFigureSet {\n    override val figures: List<LessonFigure> = listOf(\n'+',\n'.join(fig_kt(F) for F in figs)+'\n    )\n}\n'
        open(figpath,'w').write(fk)

# ─────────── v7 «از منفی صفر»: تعریف واژه در اولین کاربرد + جعبهٔ «اول این‌ها رو بلد باش» ───────────
_PL='\u0600-\u06FF'
def _term_re(t): return re.compile(r'(?<![%s])%s(?![%s])'%(_PL,re.escape(t),_PL))
def _skip_line(l): return ('{{Q:' in l) or l.lstrip().startswith('📖') or l.lstrip().startswith('🔤') or len(re.findall(r'[\u064B-\u0652]',l))>3
def explain_terms(L,terms,found_titles,found_prefix,max_box=14):
    """L: lesson dict (steps با کلید b). terms: [(term,def,ex,foundNum)]. found_titles: {num: (id,title)}.
    در اولین خطی که واژه آمده، یک سطر «🔤» زیرش می‌گذارد؛ در آغاز گام ۱ جعبهٔ «اول این‌ها رو بلد باش» می‌سازد.
    برمی‌گرداند: فهرست شمارهٔ درس‌های پایه که این درس لازم دارد (به ترتیب اولین نیاز)."""
    if L.get('found'): return []
    seen=[]; seen_set=set(); covered=[]  # covered: spans of longer terms to avoid defining sub-terms on same hit
    regs=[(t,_term_re(t),d,e,n) for t,d,e,n in terms]
    for si,st in enumerate(L['steps']):
        out=[]
        for line in st['b'].split('\n'):
            out.append(line)
            if _skip_line(line): continue
            add=[]; used=[]
            for t,rx,d,e,n in regs:
                if t in seen_set: continue
                m=rx.search(line)
                if not m: continue
                if any(a<=m.start() and m.end()<=b for a,b in used):  # زیرواژهٔ یک واژهٔ بلندتر در همین خط
                    continue
                used.append((m.start(),m.end())); seen_set.add(t); seen.append((t,d,e,n))
                if si>0: add.append(f'   🔤 «{t}» {d}. مثال: {e.rstrip(".")}.')  # e may already end with '.' (no accidental '..')
            out.extend(add)
        st['b']='\n'.join(out)
    # واژه‌هایی که فقط در مثال‌ها آمده‌اند هم در جعبه بیایند
    alltext=' '.join(q+' '+s for q,s,_ in L.get('ex',[]))
    for t,rx,d,e,n in regs:
        if t not in seen_set and rx.search(alltext): seen_set.add(t); seen.append((t,d,e,n))
    if not seen: return []
    need=[]
    for *_,n in seen:
        if n not in need: need.append(n)
    box='🟢 اول این‌ها رو بلد باش (از منفی صفر):\n'+'\n'.join(f'• {t}: {d} (مثال: {e})' for t,d,e,n in seen[:max_box])
    if len(seen)>max_box: box+=f'\n• و {fa(len(seen)-max_box)} واژهٔ دیگر که در متن درس، همان‌جا که اولین بار آمده، با «🔤» معنی شده‌اند.'
    box+='\n📚 اگر هر کدام را بلد نیستی، اول این درس‌های «پایه از صفر» را بخوان:\n'+'\n'.join(f'  ⬅ {found_titles[n][1]}' for n in sorted(need) if n in found_titles)
    s0=L['steps'][0]; s0['b']=box+'\n\n'+s0['b']
    if 'بلد باش' not in s0['t']: s0['t']='اول این‌ها رو بلد باش + '+s0['t']
    return need
