"""Build supp_<kind>_layer.py: «خیلی ساده» layer for the supplementary (non-textbook) pages of grades 10–12.

Scope: lessons of the 13 Konkoor subjects in grades 10, 11, 12 that are not official textbook lessons and had no layer
(the book/«پایه از صفر» layers skipped them). Three kinds:
  - supp_method   : «روش مطالعه» pages (ids site-sub-*)
  - supp_workshop : workshop / textbook-exercise / test-technique pages (sectionType TEST)
  - supp_extra    : every other supplementary page (tip, gap, master, encyclopedia, summary, final-exam package, …)

Same method as mid_build.py (it is reused as is): extractive only, every line is a sentence or ;-clause cut from the same
lesson's own app text; fixed frame labels only («مثال گام‌به‌گام: », «جواب: », ««…» یعنی چه؟», «گام n»).
دین و زندگی is treated like پیام‌های آسمان: Arabic verse text is never carried («آیهٔ «…»» -> «آیه», any sentence still
holding harakat is dropped). A lesson whose own text cannot fill every part of the card is skipped, never padded.
Usage: python3 supp_build.py <lessons.jsonl> <simple-layer.jsonl> [kind ...]
"""
import json, os, sys, pprint
import mid_build as M

HERE = os.path.dirname(os.path.abspath(__file__))
KONKOOR = {'math', 'arabic', 'logic', 'philosophy', 'sociology', 'economics', 'history', 'fonoon', 'english', 'farsi',
           'dini', 'geography', 'psychology'}
NO_VERSE = {'dini'}
KINDS = ('supp_method', 'supp_workshop', 'supp_extra')


class Ctx(M.Ctx):
    """mid_build.Ctx, with دین و زندگی added to the no-verse subjects."""
    def __init__(self, subj):
        super().__init__('payam' if subj in NO_VERSE else subj)


import re
EXL = re.compile(r'مثلاً|^مثال(?:\s*(?:روزمره|از زندگی خودت|معروف|کتاب))?\s*:|^مثل\s|تصور کن|برای نمونه|فرض کن')  # «مثال:» label, not the word «مثال» inside an instruction
WARN = re.compile(r'تله|دام|اشتباه|قاطی|حواست|نباید|(?<![\u0600-\u06FF])نه\s')
WHYM = re.compile(r'بیشتر دانش‌آموزان|بسیاری از دانش‌آموزان|خیلی از دانش‌آموزان|خیلی‌ها|اشتباه|قاطی|جابه‌جایی')
_W = lambda w: r'(?<![\u0600-\u06FF\u200c])(?:' + w + r')(?![\u0600-\u06FF\u200c])'
BADTERM = re.compile(r'تله|دام|نکته|مثال|نتیجه|پاسخ|روش|قانون|فرمول|رمز|منبع|کلید|گام|سؤال|سوال|تمرین|ترکی|مرحله|قدم|اشتباه|پیش‌نیاز|هشدار|ویژگی|تصور|الگو|فکر|بخوان|بکش|ببین|بگو|گفت|می‌|بسنج|حفظ|'
                     + _W('اول|دوم|سوم|برای|کتاب|پنج|چهار|سه|دو|است|دارد|دارند|باش|کن'))
YANI_BAD = re.compile(r'اشتباه|پیش‌نیاز|تصور|ترکی|تعریف|ارتباط|کتاب می‌گوید|تله|دام|نکته|هشدار')
NOT_TERM = ('این', 'آن', 'پس', 'و ', 'اگر', 'وقتی', 'چون', 'یعنی', 'همین', 'به زبان', 'در ', 'هر ', 'که ')


IDEA_BAD_START = ('تا اینجا', 'حالا', 'خیلی وقت‌ها', 'ریتم این درس', 'چهار کانال', 'یک مثال واقعی', 'منبع', 'پل ترکی')


def idea_ok(t, e):
    """An idea is a statement (not a question, a transition line or a «منبع»), with an example that is not a question."""
    return (len(t) <= 200 and not t.startswith(IDEA_BAD_START) and '**' not in t + e and not t.endswith(('؟', '?', '!'))
            and not e.startswith(('منبع', 'مثال دیگر')) and not e.endswith(('؟', '?')))


def recall_ok(q, a):
    return (not a.startswith(('تله', 'دام', 'پاسخ نهایی', 'روش:', 'منبع')) and 'دام طراح' not in a and '**' not in q + a
            and not re.match(r'[۰-۹0-9]+\s*[.)]', q)
            and not q.startswith(('منبع', 'پل ترکی')))


def all_texts(d):
    out = list(d['intro']) + [a for _, t, e in d['ideas'] for a in (t, e)] + d['remember'] + [d['mistake']]
    if d['worked']: out += [d['worked'][0]] + d['worked'][1]
    out += [a for r in d['recall'] for a in (r[0], r[2])]
    return [t for t in out if t]


def lines_of(x):
    """Every line of the lesson's own text (steps, examples), cleaned."""
    out = []
    for st in x['steps']:
        out += [M.clean(l) for l in st['x'].split('\n')]
    for e in x['examples']:
        out += [M.clean(l) for l in (e['q'] + '\n' + e['s'] + '\n' + e['t']).split('\n')]
    return [l for l in out if l]


def fill(d, x, ctx):
    """Fill parts mid_build left empty, still only by cutting the lesson's own sentences."""
    # drop pieces mid_build took that do not fit these pages: «منبع:» lines as examples, a «تله» note as a recall answer
    d['ideas'] = [(n, t, e.strip()) for (n, t, e) in d['ideas'] if idea_ok(t, e.strip())]
    d['recall'] = [r for r in d['recall'] if recall_ok(r[0], r[2])]
    # «پاسخ نهایی و نکته کلیدی طراح: …» of these pages is a tip, not the answer to the example's question
    tips = {M.clean(M.final_answer(e['t'])).rstrip('.') for e in x['examples'] if M.clean(e['t']).startswith('پاسخ نهایی و نکته کلیدی')}
    d['recall'] = [r for r in d['recall'] if r[2].rstrip('.') not in tips and not turkish_term(r[0], x)]
    d['ideas'] = [(n, t, re.sub(r'^[۰-۹0-9]+\s*[.)\-]\s*', '', e)) for (n, t, e) in d['ideas']]  # the lesson's own «۱.» numbering
    if len(d['mistake']) < 30 or d['mistake'].startswith(('گزینه', 'اول سؤال را خودت', 'پاسخ نهایی')): d['mistake'] = ''  # a clipped fragment is not a usable «اشتباه رایج»
    # diagram boxes: a step title whose «:» sits inside (…) is kept whole instead of split there
    boxes = []
    for st, (lab, txt) in zip([s for s in x['steps'] if ctx.ok(M.clean(s['t']))], d['diagram'][1]):
        if txt.count('(') != txt.count(')') or lab.count('(') != lab.count(')'):
            t = M.clean(st['t'])
            if len(t) > 70: t = t[:70].rsplit(' ', 1)[0] + '…'
            lab, txt = 'گام ' + str(st['n']).translate(str.maketrans('0123456789', '۰۱۲۳۴۵۶۷۸۹')), t
        boxes.append((lab, txt))
    d['diagram'] = (d['diagram'][0], boxes, d['diagram'][2])
    if d['worked']:
        d['worked'] = (d['worked'][0], [l for l in d['worked'][1] if not l.startswith('منبع')])
    used = set(all_texts(d))
    def fresh(c): return c and not any(c in a or a in c for a in used)
    # ideas: a step's first teaching sentence + an example sentence of the same step
    if not d['ideas'] or all(n == 0 for n, _, _ in d['ideas']):  # example-question ideas only: prefer the steps' own sentences
        found = []
        for st in x['steps']:
            teach, summ = M.teach_bullets(st)
            bl = [b for b in summ + teach if not b.startswith(M.SKIP + ('منبع',))]
            if not bl:  # a step written as paragraphs, not «•» bullets
                bl = [M.clean(l) for l in st['x'].split('\n') if M.clean(l) and not M.clean(l).startswith(M.SKIP + ('منبع', 'پل ترکی'))]
            text = ''
            for b in bl:
                c = ctx.ok(M.short(b, 190))
                if fresh(c) and not EXL.search(c) and idea_ok(c, 'x' * 30): text = c; break
            if not text: continue
            ex = ''
            for b in bl:
                for sen in M.sentences(b):
                    if not EXL.search(sen): continue
                    c = ctx.ok(M.short(sen, 200))
                    c = re.sub(r'^مثال(\s*روزمره)?\s*:\s*', '', c)
                    c = c.strip()
                    if len(c) >= 25 and fresh(c) and c != text and not c.startswith(('و ', 'یعنی')) and idea_ok(text, c): ex = c; break
                if ex: break
            if ex:
                found.append((st['n'], text, ex)); used.update((text, ex))
        if found: d['ideas'] = found
    # remember: keyPoints (shown in the app as the lesson's key points)
    if len(d['remember']) < 2:
        for k in x.get('keyPoints', []):
            c = ctx.ok(M.short(k, 260))
            if fresh(c): d['remember'].append(c); used.add(c)
            if len(d['remember']) >= 3: break
    # mistake: «اشتباه‌های رایج» / «دام:» in the steps, then the examples' «تله» notes, then «چرا» sentences
    if not d['mistake']:
        cands = []
        for st in x['steps']:
            for b in M.teach_bullets(st)[0] + [M.clean(l) for l in st['x'].split('\n')]:
                m = re.search(r'(?:اشتباه‌های رایج|اشتباه رایج|دام(?: طراح)?)\s*:\s*(.+)$', b)
                if m: cands.append(m.group(1))
        for e in x['examples']:
            t = M.clean(e['t'])
            t2 = re.sub(r'^(?:پاسخ نهایی و نکته کلیدی:\s*)?(?:تله(?: این فصل)?|دام(?: طراح)?)\s*:\s*', '', t)
            if t2 != t or WARN.search(t): cands.append(t2)
        for sen in M.sentences(x['why']):
            if WHYM.search(sen): cands.append(sen)
        for c0 in cands:
            c = ctx.ok(M.short(c0, 220, 20))
            if c and fresh(c) and len(c) >= 30 and not c.startswith(('گزینه', 'اول سؤال را خودت', 'پاسخ نهایی')): d['mistake'] = c; used.add(c); break
    # recall: the lesson's own question/answer pairs, then «X یعنی …» / «X = …» definitions, then example q + its last step
    if len(d['recall']) < 3:
        ls = lines_of(x)
        for i in range(len(ls) - 1):
            if len(d['recall']) >= 4: break
            a = ls[i + 1]
            if not a.startswith('پاسخ'): continue
            q = re.sub(r'^سؤال\s*[۰-۹0-9]+\s*:\s*', '', ls[i])
            ans = ctx.ok(M.short(re.sub(r'^پاسخ[^:]{0,40}:\s*', '', a), 180, 4))
            q = ctx.ok(q)
            if not q or not ans or len(q) > 200 or not M.balanced(q) or re.search(r'(?<![\u0600-\u06FF])زیر(?![\u0600-\u06FF])', q): continue
            if not (q.endswith(('؟', '?')) or (q != ls[i] and q.endswith('.'))): continue  # a question, or a numbered «سؤال n:» task
            if fresh(q) and recall_ok(q, ans): d['recall'].append((q, '', ans, [])); used.add(q)
    if len(d['recall']) < 3:
        seen = {r[0] for r in d['recall']}
        gold = list(x['formulas']) + list(x.get('keyPoints', []))
        src = [(b, True) for b in gold]
        for st in x['steps']: src += [(b, False) for b in M.teach_bullets(st)[0] + M.teach_bullets(st)[1]]
        for b, is_gold in src:
            if len(d['recall']) >= 4: break
            for sen in M.sentences(M.clean(b)):
                m = re.match(r'([^،:؛«»()=*\d۰-۹]{2,30}?)\s+یعنی\s+([^.؛]{6,120})', sen) or re.match(r'([^،:؛«»()=+*\d۰-۹]{2,30}?)\s*=\s*([^=]{6,120})$', sen)
                if m and YANI_BAD.search(m.group(1)): m = None
                if not m and is_gold:  # «اصطلاح: تعریف» only in the lesson's golden formulas / key points
                    m = re.match(r'([^،:؛«»()=+*\d۰-۹]{2,30}?)\s*:\s*([^:]{6,140})$', sen)
                    if m and BADTERM.search(m.group(1)): m = None
                if m and (len(m.group(1).split()) > 4 or m.group(2).lstrip().startswith(('«', '*', '"'))): m = None
                if not m: continue
                term, mean = m.group(1).strip(), m.group(2).strip().rstrip('.')
                if term.startswith(NOT_TERM) or not ctx.ok(term) or not ctx.ok(mean) or not M.balanced(mean): continue
                qq = f'«{term}» یعنی چه؟'
                if qq in seen or turkish_term(qq, x) or 'ترکی' in sen: continue
                seen.add(qq); d['recall'].append((qq, '', mean, [])); break
    if len(d['recall']) < 3:
        for e in x['examples']:
            if len(d['recall']) >= 4: break
            if '\n' in e['q']: continue
            q = ''
            for sen in M.sentences(M.clean(e['q'])):  # the question sentence itself, without a trailing instruction
                if sen.endswith(('؟', '?')): q = ctx.ok(sen); break
            if not q or len(q) > 200 or not M.balanced(q): continue
            sl = [ctx.ok(M.short(re.sub(r'^[۰-۹0-9]+\s*[.)\-]\s*', '', M.clean(l)), 220, 4)) for l in e['s'].split('\n') if l.strip()]
            sl = [c for c in sl if c]
            if sl and sl[-1].startswith(('پس ', 'در نتیجه', 'جواب', 'پاسخ', 'نتیجه')) and q not in {r[0] for r in d['recall']}: d['recall'].append((q, '', sl[-1], []))
    d['intro'] = [t for t in d['intro'] if '**' not in t]
    d['remember'] = [t for t in d['remember'] if '**' not in t]
    if '**' in d['mistake']: d['mistake'] = ''
    if d['worked'] and any('**' in l for l in [d['worked'][0]] + d['worked'][1]): d['worked'] = None
    return d


def turkish_term(q, x):
    """«…» یعنی چه؟ cards whose term comes from the lesson's Turkish bridge (پل ترکی) are left out, like every Turkish line."""
    m = re.fullmatch(r'«(.+)» یعنی چه؟', q)
    if not m: return False
    term = '«' + m.group(1) + '»'
    texts = [l for st in x['steps'] for l in st['x'].split('\n')] + list(x['formulas']) + list(x.get('keyPoints', []))
    t = m.group(1)
    for l in texts:
        for sen in M.sentences(l):
            if re.search(re.escape(t) + r'»?\s*(?:یعنی|=)', sen) and 'ترکی' in sen: return True
    return False


def kind_of(x):
    if x['id'].startswith('site-sub'): return 'supp_method'
    if x['sectionType'] == 'TEST': return 'supp_workshop'
    return 'supp_extra'


def scope(lessons, layered):
    """Supplementary grade 10–12 pages of the Konkoor subjects that have no layer yet, by kind."""
    out = {k: [] for k in KINDS}
    for x in lessons:
        if x['subject'] in KONKOOR and x['grade'] in ('G10', 'G11', 'G12') and x['id'] not in layered:
            out[kind_of(x)].append(x)
    return out


def main(dump, simple_dump, kinds):
    L = [json.loads(l) for l in open(dump)]
    layered = {json.loads(l)['id'] for l in open(simple_dump)}
    # the new layers themselves are not "already layered"
    for k in KINDS:
        p = os.path.join(HERE, k + '_layer.py')
        if os.path.exists(p):
            import importlib; layered -= {d['id'] for d in importlib.import_module(k + '_layer').LESSONS}
    sc = scope(L, layered)
    for k in KINDS: print('scope', k, len(sc[k]))
    for kind in kinds:
        out, skipped = [], []
        for x in sc[kind]:
            ctx = Ctx(x['subject'])
            d = fill(M.build_lesson(x, ctx), x, ctx)
            p = M.valid(d)
            if p: skipped.append((x['id'], p)); continue
            d.pop('mid'); d = {'id': d.pop('id'), 'supp': True, **d}
            out.append(d)
        with open(os.path.join(HERE, kind + '_layer.py'), 'w') as f:
            f.write(f'# لایهٔ «خیلی ساده» صفحه‌های تکمیلی پایهٔ ۱۰ تا ۱۲ — {kind}. تولیدشده با supp_build.py از متن خود هر درس (فقط برش، بی‌جملهٔ تازه).\n')
            f.write('LESSONS = ' + pprint.pformat(out, width=160, sort_dicts=False) + '\n')
        print(kind, 'built', len(out), 'skipped', len(skipped))
        for s in skipped: print('  skip', s[0], s[1])


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2], sys.argv[3:] or list(KINDS))
