import json, re, sys, os, statistics
sys.path.insert(0, '/workspace/work'); sys.path.insert(0, '/workspace/work/build')
from off import offset
from tocparse import parse, resolve
from curated import B, EXCL

META = json.load(open('/workspace/work/meta.json'))
CH = {  # chapter / part intro pages (printed), from the TOCs
 '12206':[11,29,47,59,75,95,113,133],'12208':[11,37,59,79],'12217':[9,39,71,99],'12224':[29,61],'12225':[65],
 '12226':[43,81,129],'12228':[11,27,39,53,83,97],'13272':[27,51,65,85,97,117,139],'13274':[35,57,79],'13276':[192],
 '13278':[21,55],'13284':[19,67,115],'13285':[19,79,159],'13286':[35,73,105],'13288':[43,69],
 '14350':[25,47,61,85,101,121,151],'14382':[41,67,95],'14353':[78],'14360':[45,73],'14369':[29,69]}

SUBJ_INFO = {  # konkur subject id -> konkur questions (from /workspace/konkur/data/exam.json) and number of books
}
EXAM = json.load(open('/workspace/konkur/data/exam.json'))
for s in EXAM['subjects']:
    SUBJ_INFO[s['id']] = dict(q=s.get('konkur_questions'), books=[b['id'] for b in s['books']])

PREFIX_TYPE = {'farsi':'farsi','negaresh':'negaresh','dini':'dini','english':'english','riazi':'math','arabi':'arabic','fonoon':'fonoon',
               'tarikh':'history','joghrafi':'geography','jameeh':'sociology','eqtesad':'economy','mantegh':'logic','falsafe':'philosophy','ravan':'psychology'}
BASE_DIFF = {'math':4,'arabic':4,'fonoon':3,'logic':4,'philosophy':4,'economy':3,'history':3,'geography':2,'sociology':3,'psychology':3,'farsi':2,'negaresh':1,'dini':2,'english':3}
PER_PAGE_MIN = {'math':12,'arabic':10,'fonoon':9,'logic':10,'philosophy':9,'economy':8,'history':6,'geography':5,'sociology':6,'psychology':6,'farsi':6,'negaresh':4,'dini':5,'english':7}
LEVEL_MULT = {'very_weak':1.8,'weak':1.4,'medium':1.0,'good':0.8,'excellent':0.65}
HARD_KW = {'fonoon': re.compile(r'وزن|پایه‌های آوایی|اختیارات شاعری|قافیه'), 'logic': re.compile(r'قیاس|قضیه|احکام قضایا'),
           'philosophy': re.compile(r'علّی|ممکنات|خدا در فلسفه|عقل در فلسفه'), 'math': re.compile(r'احتمال|شمارش|دنباله|استدلال')}

DI = re.compile('[\u064B-\u0652\u0670\u0640\u200e\u200f\u202a-\u202e\ue000-\uf8ff]')
def norm(l):
    l = DI.sub('', l).replace('\u200c', ' ')
    l = re.sub(r'[\d٠-٩۰-۹:\.\-–ـ\(\)\[\]«»"!؟?*٭/|]+', ' ', l)
    return re.sub(r'\s+', ' ', l).strip()

KW = [  # (type, must_read, continues_to_next_page, patterns, note)
 ('khodarzyabi', True, True, ['اختبر نفسك','اختبر نفسک','خودارزیابی','خود ارزیابی','خودآزمایی','خود آزمایی','اندیشه و تحقیق','What You Learned','جمع بندی درس'], 'خودارزیابی/پرسش‌های پایان درس'),
 ('kar_dar_kelas', True, False, ['کار در کلاس','کلاس در کار'], 'کار در کلاس'),
 ('tamrin', True, True, ['کارگاه متن پژوهی','پژوهی کارگاه متن','کارگاه نوشتن','کارگاه تحلیل','التمارين','التمرين','تمرین ها','تمرینات','تمرين ها','تمرین'], 'تمرین'),
 ('motale_azad', False, False, ['بیشتر بدانیم','بیشتر بدانید','بیشتر بدانيم','برای مطالعه','مطالعه آزاد','دانش تکمیلی','خوب است بدانیم','پیشنهاد'], 'بیشتر بدانیم/برای مطالعه'),
 ('other', False, False, ['بیندیشیم','بیندیشید'], 'بیندیشیم'),
 ('other', True, False, ['بررسی شواهد و مدارک','شواهد و مدارک'], 'بررسی شواهد و مدارک'),
 ('fa\'aliat', True, False, ['فعالیت','فعّالیت','فعـالیـت','تدبر در قرآن','تدبّر در قرآن'], 'فعالیت'),
 ('other', True, True, ['گنج حکمت','روان خوانی','روانخوانی','شعرخوانی','شعر خوانی'], None),
]
EN_KW = ['Get Ready','Conversation','New Words','Reading','Grammar','See Also','Listening','Pronunciation','Writing','What You Learned']

def detect(text, typ):
    ev = []
    lines = [l for l in text.split('\n') if l.strip()]
    for li, raw in enumerate(lines):
        l = norm(raw)
        if not l or len(l) > 40: continue
        if typ == 'english':
            if l.startswith('What You Learned'): ev.append((li, 'khodarzyabi', True, True, 'What You Learned (مرور درس)'))
            continue
        if typ == 'dini' and li < 2 and (l.startswith('قرائت') or l == 'ترجمه' or l.startswith('ترجمه ')):
            ev.append((li, 'other', False, False, 'آیات ابتدای درس (قرائت/ترجمه) — طبق مقدمهٔ کتاب از آن در امتحانات کتبی و آزمون‌های ورودی دانشگاه سؤال طرح نمی‌شود')); continue
        for t, must, cont, pats, note in KW:
            hit = None
            for p in pats:
                if p in l:
                    if p in ('تمرین','فعالیت','فعّالیت','فعـالیـت','پیشنهاد') and len(l) > 22: continue
                    if p == 'پیشنهاد' and typ != 'dini': continue
                    hit = p; break
            if hit:
                n = note or norm(hit)
                if t == 'other' and note is None: n = {'گنج حکمت':'گنج حکمت','روان خوانی':'روان‌خوانی','روانخوانی':'روان‌خوانی','شعرخوانی':'شعرخوانی','شعر خوانی':'شعرخوانی'}[hit]
                ev.append((li, t, must, cont, n)); break
    return ev

def build_book(bid):
    c = B[bid]; m = META[bid]
    d = json.load(open(f'/workspace/work/txt/{bid}.json')); P = d['pages']
    sc, off = offset(P)              # printed = pdf_index0 + off  -> pdf_page(1-based) = printed - off + 1
    pdf_of = lambda p: p - off + 1
    typ = PREFIX_TYPE[re.match(r'[a-z]+', c['key']).group(0)]
    L = c['L']; chs = CH.get(bid, [])
    # TOC subs (farsi / fonoon / negaresh)
    tocsubs = []
    if c['toc']:
        E = resolve(parse('\n'.join(P[k] for k in c['toc'])), 400)
        for e in E:
            if e['kind'] in ('tamrin', 'sub') and e['page']:
                r = e['raw']
                if re.search(r'کارگاه', r): t, must, cont, note = 'tamrin', True, True, ('کارگاه تحلیل فصل' if 'تحلیل' in r else ('کارگاه متن‌پژوهی' if 'متن' in r else 'کارگاه نوشتن'))
                elif re.search(r'گنج', r): t, must, cont, note = 'other', True, True, 'گنج حکمت'
                elif re.search(r'روان', r): t, must, cont, note = 'other', True, True, 'روان‌خوانی'
                elif re.search(r'شعر\s*خوانی|شعرخوانی', r): t, must, cont, note = 'other', True, True, 'شعرخوانی'
                elif re.search(r'هنجار', r): t, must, cont, note = 'other', True, True, 'هنجار نوشتار'
                elif re.search(r'مثل|مَثَل', r): t, must, cont, note = 'tamrin', True, True, 'مَثَل‌نویسی'
                elif re.search(r'حکایت|حكایت|ت نگاری', r): t, must, cont, note = 'tamrin', True, True, 'حکایت‌نگاری'
                elif re.search(r'شعرگردانی', r): t, must, cont, note = 'tamrin', True, True, 'شعرگردانی'
                elif re.search(r'واژه', r): t, must, cont, note = 'other', True, True, 'واژه‌های فارسی در عربی / فارسی‌واژه‌ها'
                else: continue
                tocsubs.append((e['page'], t, must, cont, note))
    lessons = []
    starts = [s for _, s in L]
    for i, (title, s) in enumerate(L):
        nxt = starts[i+1] if i+1 < len(L) else c['end'] + 1
        e = nxt - 1
        for ch in chs:
            if s < ch <= e: e = ch - 1
        if i+1 == len(L): e = c['end']
        # dini: verses (قرائت/ترجمه) pages printed just before the lesson title page belong to it
        if typ == 'dini':
            prev_end = lessons[-1]['end_page'] if lessons else 0
            k = s
            prev_start = lessons[-1]['start_page'] if lessons else 0
            while k-1 > prev_start and k-1 >= 1 and s-(k-1) <= 4:
                txt = P[(k-1)-off] if 0 <= (k-1)-off < len(P) else ''
                first = [norm(x) for x in txt.split('\n') if norm(x)][:2]
                if any(f.startswith('قرائت') or f.startswith('ترجمه') or f.startswith('استماع') for f in first): k -= 1
                else: break
            if k < s:
                if lessons and lessons[-1]['end_page'] >= k: lessons[-1]['end_page'] = k-1
                s = k
        lessons.append(dict(n=i+1, title_fa=title, start_page=s, end_page=e))
    # if dini shifted, fix previous ends
    for i in range(len(lessons)-1):
        if lessons[i]['end_page'] >= lessons[i+1]['start_page']: lessons[i]['end_page'] = lessons[i+1]['start_page']-1
    for i, les in enumerate(lessons):
        s, e = les['start_page'], les['end_page']
        les['pages'] = e - s + 1
        les['start_pdf_page'] = pdf_of(s); les['end_pdf_page'] = pdf_of(e)
        for idx, ch in c['chapters'].items():
            if idx == i+1: les['chapter_fa'] = ch
        excluded = (i+1) in c['exclude_lessons']
        # events per page
        events = {}
        for p in range(s, e+1):
            k = p - off
            if 0 <= k < len(P):
                ev = detect(P[k], typ)
                if ev: events[p] = ev
        for (pg, t, must, cont, note) in tocsubs:
            if s < pg <= e: events.setdefault(pg, []).insert(0, (0, t, must, cont, note))
        for (ln, a, b, t, note) in c['extra_subs']:
            if ln == i+1:
                for p in range(a, b+1): events[p] = [(0, t, False, True, note)] if p == a else [(0, t, False, True, note)]
        secs = []
        cur = dict(type='darsname', start_page=s, end_page=s, must_read=True, note_fa='متن درس', cont=True)
        def close(at):
            cur['end_page'] = max(cur['start_page'], at); secs.append(dict(cur))
        for p in range(s, e+1):
            evs = events.get(p, [])
            last_cont = cur['cont']
            for (li, t, must, cont, note) in evs:
                if t == cur['type'] and note == cur['note_fa']: last_cont = cont; continue
                if li <= 2 and p == cur['start_page']:
                    pass  # heading at top of the page where the current section starts: replace it
                else:
                    close(p-1 if li <= 2 else p)
                cur = dict(type=t, start_page=p, end_page=p, must_read=must, note_fa=note, cont=cont)
                last_cont = cont
            if evs and not last_cont and p < e:
                close(p)
                cur = dict(type='darsname', start_page=p+1, end_page=p+1, must_read=True, note_fa='متن درس', cont=True)
        close(e)
        # merge adjacent same-type
        merged = []
        for sct in secs:
            sct.pop('cont', None)
            if merged and merged[-1]['type'] == sct['type'] and merged[-1]['must_read'] == sct['must_read'] and sct['start_page'] <= merged[-1]['end_page'] + 1 and (sct['type'] != 'other' or merged[-1]['note_fa'] == sct['note_fa']):
                merged[-1]['end_page'] = max(merged[-1]['end_page'], sct['end_page'])
                if sct['note_fa'] not in merged[-1]['note_fa']: merged[-1]['note_fa'] += '، ' + sct['note_fa']
            else: merged.append(sct)
        if excluded:
            for sct in merged: sct['must_read'] = False
        # put fields in spec order
        les['sections'] = [dict(type=x['type'], start_page=x['start_page'], end_page=x['end_page'], must_read=x['must_read'], note_fa=x['note_fa']) for x in merged]
        les['_excluded'] = excluded
    return dict(c=c, m=m, d=d, off=off, offmatch=sc, typ=typ, lessons=lessons)

def finalize(r):
    c, m, d, typ, lessons = r['c'], r['m'], r['d'], r['typ'], r['lessons']
    mean_pages = statistics.mean(l['pages'] for l in lessons)
    content = sum(l['pages'] for l in lessons)
    subj = c['subj']
    q_book = None
    if subj and SUBJ_INFO.get(subj, {}).get('q'):
        q_book = SUBJ_INFO[subj]['q'] / len(SUBJ_INFO[subj]['books'])
    for l in lessons:
        diff = BASE_DIFF[typ]
        if l['pages'] >= 1.4 * mean_pages: diff += 1
        if l['pages'] <= 0.6 * mean_pages: diff -= 1
        if typ in HARD_KW and HARD_KW[typ].search(l['title_fa']): diff += 1
        diff = max(1, min(5, diff)); l['difficulty'] = diff
        # effective pages: pages wholly covered only by non-must-read sections count 25%
        opt_pages = 0
        for p in range(l['start_page'], l['end_page']+1):
            cov = [s for s in l['sections'] if s['start_page'] <= p <= s['end_page']]
            if cov and all(not s['must_read'] for s in cov): opt_pages += 1
        eff = l['pages'] - 0.75 * opt_pages
        base = eff * PER_PAGE_MIN[typ] * (0.7 + 0.1 * diff)
        l['minutes_by_level'] = {k: int(max(10, 5 * round(base * v / 5))) for k, v in LEVEL_MULT.items()}
        l['_q'] = None if (l['_excluded'] or q_book is None) else q_book * l['pages'] / content
        l['konkur_weight'] = 1
        notes = []
        if l['_excluded']: notes.append('درس آزاد (ادبیات بومی): محتوای آن استانی است و در کتاب سراسری ثابت نیست؛ در برنامه‌ریزی کنکور/نهایی سراسری لحاظ نشد.')
        if q_book is None: notes.append('درس عمومی: در دفترچهٔ تستی کنکور ۱۴۰۶ نیست' + ('؛ فقط از طریق امتحان نهایی (سوابق تحصیلی) اثر دارد.' if c['final'] else '؛ امتحان نهایی مؤثر هم ندارد.'))
        l['notes_fa'] = ' '.join(notes) if notes else None
        l.pop('_excluded')
    return content

def apply_weights(books):
    qs = sorted(l['_q'] for b in books for l in b['lessons'] if l['_q'] is not None)
    cuts = [qs[int(len(qs) * f)] for f in (0.2, 0.4, 0.6, 0.8)]
    for b in books:
        for l in b['lessons']:
            q = l.pop('_q')
            if q is not None:
                l['konkur_weight'] = 1 + sum(q >= c for c in cuts)
                l['est_konkur_questions'] = round(q, 2)
            else:
                l['est_konkur_questions'] = 0
    return cuts

def main():
    out = []; report = []
    for bid in B:
        try:
            r = build_book(bid)
        except Exception as ex:
            print('FAIL', bid, ex); raise
        content = finalize(r)
        c, m, d = r['c'], r['m'], r['d']
        key = c['key']; grp = re.match(r'[a-z]+', key).group(0)
        excl = EXCL.get(key) or EXCL.get(grp)
        newer = None
        if c['newer']:
            nd = json.load(open(f"/workspace/work/txt/{c['newer']}.json")); nm = META[c['newer']]
            newer = dict(edition_year=nm['year'], chap_url=f"http://www.chap.sch.ir/books/{c['newer']}", pdf_url=nm['pdfs'][0], pdf_pages=nd['pdf_pages'], same_pdf_page_count=(nd['pdf_pages'] == d['pdf_pages']))
        notes = []
        if newer:
            notes.append(f"ویرایش جدیدتر {newer['edition_year']} در chap.sch.ir موجود است: {newer['pdf_pages']} صفحهٔ PDF " + ('(برابر با این ویرایش؛ تطابق محتوایی صفحه‌به‌صفحه بررسی نشد).' if newer['same_pdf_page_count'] else f"(متفاوت با {d['pdf_pages']} صفحهٔ این ویرایش)."))
        if key == 'dini10': notes.append('ویرایش ۱۴۰۵-۱۴۰۶ ساختار متفاوتی دارد: ۱۳ درس (مثلاً «چیستی مرگ»، «چگونگی مرگ»، «یاری از دو یار عزیز»، «پیام پوشیدگی») و ترجمهٔ آیات ابتدای جلسه در آن جزء محتوای آموزشی است.')
        if key == 'tarikh11': notes.append('ویرایش ۱۴۰۵-۱۴۰۶ همان ۱۶ درس را دارد ولی شماره صفحات جابه‌جا شده (مثلاً درس ۴ از ص ۳۱، درس ۱۶ از ص ۱۸۸، منابع ص ۲۰۲).')
        if grp == 'negaresh': notes.append('برداشت (تأییدنشده از chap.sch.ir): نگارش در امتحان نهایی «فارسی» همان پایه سنجیده می‌شود؛ در کنکور سؤال ندارد.')
        if excl: notes.append(excl)
        notes.append(f"نگاشت صفحه: شماره صفحهٔ PDF = شماره صفحهٔ چاپی {('+' if 1-r['off']>=0 else '−')} {abs(1-r['off'])} (از {r['offmatch']} صفحهٔ دارای شمارهٔ قابل‌تشخیص).")
        book = dict(id=key, title_fa=m['title'] + (' (ویژهٔ علوم انسانی)' if grp == 'arabi' else ''), grade=c['grade'], code=m['code'], edition_year=m['year'],
                    chap_url=f'http://www.chap.sch.ir/books/{bid}', pdf_url=m['pdfs'][0], pdf_pages=d['pdf_pages'], content_pages=content,
                    konkur_subject=c['subj'], is_final_exam=c['final'], pdf_page_offset=1 - r['off'],
                    first_lesson_page=r['lessons'][0]['start_page'], last_lesson_page=r['lessons'][-1]['end_page'],
                    newer_edition=newer, exam_exclusions_fa=excl, notes_fa=' '.join(notes), lessons=r['lessons'])
        out.append(book)
    cuts = apply_weights(out)
    json.dump(cuts, open('/workspace/work/build/weight_cuts.json','w'))
    json.dump(out, open('/workspace/konkur/data/books.json', 'w'), ensure_ascii=False, indent=1)
    print('books', len(out), 'pdf pages', sum(b['pdf_pages'] for b in out), 'content', sum(b['content_pages'] for b in out), 'lessons', sum(len(b['lessons']) for b in out))

if __name__ == '__main__': main()
