"""Build mid_quran_layer.py (grade 7-9 «آموزش قرآن» «خیلی ساده» layer) from middle-lessons.jsonl.

Extractive only, like mid_build.py: every line is a sentence, a ;-clause, a «←»/«—» part or a labelled bullet body
cut from the same lesson's own Persian explanation (reading rules, signs, meanings and messages, tips).
Nothing is reworded. Fixed frame words only: «مثال گام‌به‌گام: », «جواب: ».

Verse rule (hard): no Arabic verse text ever enters the layer. A piece is kept only if
  - every Arabic word carrying harakat is a single word standing alone inside «…» (an example word, e.g. «أُولئِکَ»),
    appears verbatim in the lesson, and is not itself a whole verse (حروف مقطعه, single-word verses) — see VERSE_WORDS;
  - no «…» holds two or more Arabic words with harakat (a phrase = verse fragment), and no harakat word stands unquoted
    (except Persian ezafe kasra on Persian words, EZAFE);
  - it does not name حروف مقطعه groups (each is a whole verse).
  When in doubt the piece is dropped. Markdown marks (** and `) of the three overview lessons are dropped from the piece.
Usage: python3 mid_quran_build.py <middle-lessons.jsonl>
"""
import json, os, re, sys, pprint
import mid_build as M

HERE = os.path.dirname(os.path.abspath(__file__))
HAR = M.HAR
# کسرهٔ اضافهٔ فارسی روی واژهٔ فارسی (حرفِ، حرکتِ، …): عربی نیست
EZAFE = set('حرفِ حرکتِ بعدِ لامِ الفِ کرسیِ واوِ ضمیرِ نونِ مکثِ میمِ موجِ برابرِ مثالِ لازمِ تلاوتِ اولِ واضحِ ظریفِ نامِ '
            'موجوداتِ ساکنِ کوچکِ زمانِ علامتِ شروعِ هاءِ کافِ تنوینِ دادنِ حروفِ عربیِ درشتِ نازکِ سببِ کششِ بیشترِ سکونِ '
            'آفریدگارِ کشیدنِ راءِ بالِ ترقیقِ قلبِ'.split())
# واژه‌های فارسیِ تجوید که فقط تشدید دارند (املای فارسی؛ عربیِ آیه نیستند)
EZAFE |= set('بی‌غنّه بی‌غنه غنّه‌ای غنّه مدّ مدّی مشدّد مفخّم مرقّق مدّها مشدّدند متّصل مدّهایی تدبّر'.split())
# واژه‌هایی که خودشان یک آیهٔ کامل‌اند (حروف مقطعه و …): هرگز در لایه نمی‌آیند
VERSE_WORDS = {'الم', 'المص', 'المر', 'کهیعص', 'طسم', 'عسق', 'یس', 'حم', 'الر', 'طس', 'مدهامتان', 'والضحی', 'والعصر', 'والفجر',
               'والشمس', 'واللیل', 'والتین', 'والعادیات', 'القارعه', 'الحاقه', 'الرحمن', 'والطور', 'والمرسلات', 'والنازعات', 'والسماء'}
WORD = re.compile(r'[\u0621-\u063A\u0641-\u0652\u0670\u067E\u0686\u0698\u06A9\u06AF\u06CC\u0640\u200c]+')


def bare(w):
    w = re.sub('[\u064B-\u0652\u0670\u0640]', '', w).replace('ي', 'ی').replace('ك', 'ک').replace('\u200c', '')
    return re.sub('[آأإٱ]', 'ا', w).replace('ة', 'ه').replace('ى', 'ی')


def demark(s):
    return s.replace('**', '').replace('`', '')


# واژهٔ آیه که درس عمداً با حرکت غلط آورده (نمونهٔ لحن جلی): «تغییرِ آیه» است، پس برش آن حذف می‌شود
ALTERED = {'أَنْعَمْتُ',
           # تلفظِ ادغامیِ دو واژهٔ آیه که درس در یک واژه نوشته (تغییرِ صورتِ آیه): «قَدْ تَبَیَّنَ» ← … ؛ همه حذف
           'قَتَّبَیَّنَ', 'قُرَّبِّ', 'مِلِّسانی', 'اِضْرِبِّعَصاکَ', 'أَثْقَلَدَّعَوَا', 'بَرَّفَعَهُ', 'خَیْرَنِ', 'غَفورُرَّحیمٌ', 'هُدَلِّلْمُتَّقینَ'}
import unicodedata
ALTERED_N = {unicodedata.normalize('NFD', w) for w in ALTERED}  # ترتیبِ تشدید/حرکت در متن درس فرق می‌کند
# رمزهای حفظیِ تک‌واژه‌ای تجوید (آیه نیستند)
MNEMONIC = {'یَرْمَلونَ', 'یَنْمُو', 'یَرْمَلُونَ', 'یَرْمَلون', 'یَنمو'}


def fa_adverb(w):
    """Persian adverb written with tanwin-fath only (کاملاً، مثلاً، حتماً): the one mark is the final «اً»/«ًا»."""
    marks = re.findall('[\u064B-\u0652\u0670]', w)
    return marks == ['\u064B'] and (w.endswith('اً') or w.endswith('ًا'))


def sign(w):
    """A harakat/sign demonstration such as «ـً»، «نْ»، «ـهُ»: at most one letter, no word."""
    return len(bare(w)) <= 1 or (bare(w) == 'ه' and w.startswith('ـ'))


def quran_ok(s, src):
    """True if piece s carries no verse text (see module doc). src = lesson's own text, for the verbatim check."""
    if not s or '﴿' in s or '﴾' in s: return False
    if re.fullmatch(WORD.pattern, s.strip()): s = '«' + s.strip() + '»'  # گزینه‌ای که فقط یک واژه است
    for q in re.findall(r'«([^«»]*)»', s):
        ws = WORD.findall(q)
        if any(bare(w) in VERSE_WORDS for w in ws): return False
        hw = [w for w in ws if HAR.search(w) and w not in EZAFE and not sign(w) and not fa_adverb(w)]
        if hw and (len(ws) != 1 or '\u200c' in q or q.strip() != ws[0]): return False  # فقط یک واژهٔ تنها
        if hw and q not in src: return False
    outside = re.sub(r'«[^«»]*»', ' ', s)
    for w in WORD.findall(outside):
        if bare(w) in VERSE_WORDS and not re.search(r'سوره(ٔ)?\s*' + re.escape(w), s): return False
        if HAR.search(w) and w not in EZAFE and not sign(w) and w not in MNEMONIC and not fa_adverb(w): return False
    return True


AYE = re.compile(r'آیه(ٔ)?\s*«[^»]*[\u064B-\u0652\u0670][^»]*»')


def src_text(x):
    parts = [x['title'], x['subtitle'], x['why']] + [s['t'] + '\n' + s['x'] for s in x['steps']] + x['formulas']
    parts += [e['q'] + '\n' + e['s'] + '\n' + e['t'] for e in x['examples']]
    m = x['mini']; parts += [m['q'], m['e']] + m['o']
    t = re.sub(r'\s+', ' ', M.clean(' '.join(demark(M.clean(l)) for p in parts for l in p.split('\n'))))
    return t + ' \n ' + AYE.sub('آیه', t)


TERMS = '|'.join(sorted('''اظهار حلقی|اظهار شفوی|اظهار|ادغام با غنه|ادغام با غنّه|ادغام بی‌غنه|ادغام بدون غنه|ادغام بدون غنّه|ادغام شفوی|ادغام متماثلین|ادغام متجانسین|ادغام متقاربین|ادغام|اقلاب|اخفاء حقیقی|اخفای حقیقی|اخفاء شفوی|اخفای شفوی|اخفاء|اخفا|قلقلهٔ صغری|قلقلهٔ کبری|قلقله|تفخیم|ترقیق|مد طبیعی|مدّ طبیعی|مد متصل|مدّ متصل|مد منفصل|مدّ منفصل|مد لازم|مدّ لازم|مد عارض|مدّ عارض|مد فرعی|مدّ فرعی|اشباع|همزهٔ وصل|همزهٔ قطع|وقف لازم|وقف ممنوع|وقف جایز|وقف بهتر|وصل بهتر|نون قطنی|لحن جلی|لحن خفی|غنّه|غنه|التقاء ساکنین|حروف مقطعه|حروف شمسی|حروف قمری|حروف استعلا|حروف حلقی|حروف مدی|حروف مدّی|الف مقصوره|تاء گرد'''.split('|'), key=len, reverse=True))
GENERIC = ('چک‌لیست', 'یک بار آیهٔ اصلی', 'رمز یادآوری درس را', 'مینی‌چک پایین')


def bal(s):
    """M.balanced, but «۱) ۲) …» list markers are not parentheses."""
    return M.balanced(re.sub(r'(?<![(\w])[۰-۹0-9]+\)', '', s))


class Q:
    def __init__(self, x):
        self.x = x; self.src = src_text(x); self.used = set()

    def ok(self, s):
        s = M.clean(demark(s or ''))
        s0 = s
        s = AYE.sub('آیه', s)  # همان برش پیام‌های آسمان: «آیهٔ «متن آیه»» ← «آیه» (آیه فقط با نشانی)
        if s != s0 and re.search(r'(پیدا|مشخص|تعیین) کن', s): return ''  # دستورِ کار روی آیه‌ای که حذف شده: بی‌آیه بی‌معناست
        if any(w in unicodedata.normalize('NFD', s) for w in ALTERED_N): return ''  # واژهٔ آیه که عمداً غلط نوشته شده (نمونهٔ لحن): در لایه نمی‌آید
        if not re.search(r'\s[۰-۹0-9]+\)\s', s): s = re.sub(r'^[۰-۹0-9]+\s*[.)]\s*', '', s)  # فهرستِ «۱) ۲)» شمارهٔ اولش را نگه می‌دارد
        if not s or s.endswith((':', '،', ',')) or any(g in s for g in GENERIC): return ''
        if not bal(s) or not quran_ok(s, self.src): return ''
        return s

    def take(self, s):
        s = self.ok(s)
        if s and s not in self.used and not any(s in u or u in s for u in self.used if len(u) > 20 and len(s) > 20):
            self.used.add(s); return s
        return ''


def pieces(t, maxlen=200):
    """Whole sentences of t that fit, else their leading ;-clauses (as mid_build.short), for every sentence.
    A sentence is also cut at its «۱) ۲) …» items and at «: » (the lead-in then ends with «.», as short() does)."""
    out = []
    sens = []
    for sen in M.sentences(M.clean(demark(t))):
        if len(sen) <= maxlen: sens.append(sen); continue  # جملهٔ کامل (با فهرست «۱) ۲)») اگر جا شود؛ تکه‌تکه نمی‌شود
        parts = re.split(r'\s+(?=[۰-۹]\)\s)', sen)
        for k, part in enumerate(parts):
            part = part.strip()
            if k == 0 and len(parts) > 1 and part.endswith(':') and len(part) >= 25: part = part[:-1].rstrip() + '.'  # پیش‌درآمدِ فهرستِ «۱) ۲)»
            if len(parts) > 1 and k > 0 and len(part) < 30: continue  # تکهٔ کوتاهِ فهرست بی‌سرآغاز معنا ندارد
            sens.append(part)
    for sen in sens:
        if not re.search(r'\s[۰-۹0-9]+\)\s', sen): sen = re.sub(r'^[۰-۹0-9]+\s*[.)]\s*', '', sen)  # فهرستِ «۱) ۲)» شمارهٔ اولش را نگه می‌دارد (مثل Q.ok)
        if len(sen) <= maxlen: out.append(sen); continue
        c = M.short(sen, maxlen, 20)
        if c: out.append(c)
    return out


STOP = set('کاملاً معنا معنای غنه غنّه حرف حروف خوانده می‌شود می‌شوند است هستند بعد پیش پس قبل نون ساکن ساکنه تنوین هرگاه کلمه کلمهٔ کلمات همراه صدای اگر باشد بیاید آمده تلفظ'.split())


def share(a, b):
    """Idea text and its example talk about the same rule: a shared tajwid term or a shared content word (≥4 letters)."""
    ta = set(re.findall(TERMS, a)); tb = set(re.findall(TERMS, b))
    if (ta & tb) - {'غنه', 'غنّه'}: return True  # «غنه» در قاعده‌های گوناگون می‌آید؛ به‌تنهایی پیوند قاعده و مثال نیست
    wa = {w for w in re.findall(r'[\u0600-\u06FF\u200c]{4,}', re.sub(r'«[^«»]*»', ' ', a)) if w not in STOP}
    wb = {w for w in re.findall(r'[\u0600-\u06FF\u200c]{4,}', re.sub(r'«[^«»]*»', ' ', b)) if w not in STOP}
    return bool(wa & wb)


def parse(x):
    """Labelled parts of the templated quran lesson."""
    P = dict(para=[], KQ='', KA='', SQ='', SA='', MIS=[], EQ='', EA='', ER='')
    for st in x['steps']:
        hdr = ''
        for ln in st['x'].split('\n'):
            l = M.clean(ln)
            if not l: continue
            if not ln.lstrip().startswith('•') and l.endswith(':'): hdr = l; continue
            b = re.sub(r'^\s*•\s*', '', l)
            m = re.match(r'(پاسخ طلایی|پرسش نمونه|روش اجرای دقیق گام‌به‌گام|پرسش کلیدی امتحان|پاسخ قطعی|دلیل علمی و تجویدی):\s*(.*)$', b)
            if m:
                key = {'پاسخ طلایی': 'KA', 'پرسش نمونه': 'SQ', 'روش اجرای دقیق گام‌به‌گام': 'SA', 'پرسش کلیدی امتحان': 'EQ',
                       'پاسخ قطعی': 'EA', 'دلیل علمی و تجویدی': 'ER'}[m.group(1)]
                P[key] = m.group(2); continue
            if 'خطای رایج' in hdr: P['MIS'].append(b); continue
            if 'نکتهٔ کلیدی' in hdr and ln.lstrip().startswith('•') and not P['KQ']: P['KQ'] = b; continue
            if 'چک‌لیست' in hdr: continue
            P['para'].append((st['n'], b))
    return P


def strip_q(a):
    """«پاسخ قطعی: «X»» keeps the inner X when the whole answer is one quote."""
    a = M.clean(a)
    m = re.fullmatch(r'«(.*)»', a)
    return m.group(1) if m and M.balanced(m.group(1)) else a


def build(x):
    q = Q(x); P = parse(x)
    intro = []
    s = q.take(x['subtitle'] if len(x['subtitle']) <= 200 else M.short(x['subtitle'], 200, 15))
    if s: intro.append(s)
    for n, b in P['para']:
        if len(intro) >= 3: break
        if n != 1: continue
        for c in pieces(b, 190):
            c = q.take(c)
            if c and len(c) >= 20: intro.append(c)
            if len(intro) >= 3: break
    if not intro:
        for b in [b for n, b in P['para']] + [P['KA'], x['mini']['e'], x['why'], P['ER']] + [st['t'] for st in x['steps']] + list(x['formulas']) + [e['t'] for e in x['examples']]:
            for c in pieces(b, 190):
                c = q.take(c)
                if c and len(c) >= 20: intro.append(c); break
            if intro: break
    # یادت باشه
    remember = []
    for f in x['formulas']:
        f = M.clean(demark(f))
        c = q.take(f) if len(f) <= 220 else ''
        if not c and '←' in f:
            c = q.take(f.split('←', 1)[1].strip())
        if c: remember.append(c)
    for extra in (P['KA'], P['ER']):
        if len(remember) >= 4: break
        if len(remember) >= 2: break
        for c in pieces(extra, 200):
            c = q.take(c)
            if c: remember.append(c); break
    if len(remember) < 2:
        for b in [b for n, b in P['para']] + [x['mini']['e']] + [e['s'] for e in x['examples']] + [e['t'] for e in x['examples']]:
            for c in pieces(b, 200):
                if len(remember) >= 2: break
                c = q.take(c)
                if c and len(c) >= 25: remember.append(c)
    if not remember:  # قرآن: کف ۱ — هر جملهٔ فارسیِ بی‌آیهٔ دیگر از خود درس
        for b in [b for n, b in P['para']] + [P['KA'], P['ER'], x['mini']['e'], x['why']] + [e['s'] for e in x['examples']] + [e['t'] for e in x['examples']] + list(x['formulas']):
            for c in pieces(b, 200):
                c = q.take(c)
                if c and len(c) >= 20: remember.append(c); break
            if remember: break
    remember = remember[:4]
    # ایده‌ها: قاعدهٔ هر گام + مثالِ همان درس
    ideas = []
    cands = []  # (step, text)
    if P['KA']: cands.append((1, P['KA']))
    for n, b in P['para']:
        for c in pieces(b, 190): cands.append((n, c))
    if P['ER']: cands.append((3, P['ER']))
    exs = [P['SA']] + [e['s'] for e in x['examples']] + [x['mini']['e']]
    exs = [c for e in exs for part in re.split(r'\s+—\s+|\n', e) for c in pieces(part, 200)]
    seen_steps = set()
    for n, t in cands:
        if n in seen_steps: continue
        t2 = q.ok(t)
        if not t2 or t2 in q.used: continue
        ex = ''
        for e in exs:
            e2 = q.ok(e)
            e2 = re.sub(r'^(پاسخ صحیح|مثال(\s*تمرین کتاب)?)\s*:\s*', '', e2) if e2 else ''
            if e2 and e2.startswith('«') and e2.endswith('»'): e2 = ''  # جوابِ تنها، مثال نیست
            if e2 and not share(t2, e2): e2 = ''  # مثال باید دربارهٔ همان قاعده باشد
            if e2 and len(e2) >= 20 and e2 not in q.used and e2 != t2 and not (e2 in t2 or t2 in e2): ex = e2; break
        if not ex: continue
        q.used.update((t2, ex)); ideas.append((n, t2, ex)); seen_steps.add(n)
    # مثال گام‌به‌گام
    worked = ('', [])
    for e in x['examples']:
        t = q.ok(e['q'])
        if not t: continue
        lines = []
        for part in re.split(r'\s+—\s+|\n|\s+(?=[۰-۹]\)\s)|(?<=\.)\s+(?=[۰-۹]\.\s)', M.clean(demark(e['s']))):
            for c in pieces(part, 220):
                c = q.ok(c)
                if c and len(c) >= 8: lines.append(c)
        if lines: worked = ('مثال گام‌به‌گام: ' + t, lines[:5]); break
    if not worked[1] and P['EQ']:
        t, a, r = q.ok(P['EQ']), q.ok(strip_q(P['EA'])), q.ok(P['ER'])
        if t and (a or r): worked = ('مثال گام‌به‌گام: ' + t, ([r] if r else []) + (['جواب: ' + a] if a else []))
    if not worked[1]:
        m = x['mini']; t, a, e = q.ok(m['q']), q.ok(m['o'][m['c']]), q.ok(m['e'])
        if t and a and e: worked = ('مثال گام‌به‌گام: ' + t, [e, 'جواب: ' + a])
    # اشتباه رایج
    mistake = ''
    if P['MIS']:
        ss = pieces(' '.join(P['MIS']), 220)
        if ss:
            mistake = q.ok(ss[0])
            if mistake and len(ss) > 1 and len(mistake + ' ' + ss[1]) <= 260 and q.ok(ss[1]): mistake = mistake + ' ' + q.ok(ss[1])
    if not mistake:
        for e in x['examples']:
            c = q.ok(e['t'])
            if c and c not in remember: mistake = c; break
    # شکل: عنوان گام‌های خود درس
    boxes = []
    for st in x['steps']:
        t = q.ok(st['t'])
        if not t: continue
        a, b = (t.split(':', 1) + [''])[:2] if ':' in t else ('', t)
        a, b = a.strip(), b.strip()
        label = f"گام {str(st['n']).translate(str.maketrans('0123456789', '۰۱۲۳۴۵۶۷۸۹'))}"
        if a and len(a) <= 28 and a != label: label += ' — ' + a
        if not b: b = a
        if len(b) > 70: b = b[:70].rsplit(' ', 1)[0] + '…'
        boxes.append((label, b))
    # کارت‌های یادآوری: پرسش و پاسخ خود درس، و «اصطلاح» یعنی چه؟ از تعریف خود درس
    recall = []; seenq = set()
    def answers(t):
        t = M.clean(demark(t or ''))
        out = [strip_q(t)] if len(t) <= 180 else []
        for c in pieces(t, 180):
            out.append(c)
            mm = re.match(r'^(.{12,}?[^\s:]):\s', c)
            if mm and M.balanced(mm.group(1)): out.append(mm.group(1) + '.')
        return out
    def add(qq, aas, opts=()):
        qq = q.ok(qq)
        if not qq or qq in seenq or len(qq) > 200: return
        for aa in aas:
            aa = q.ok(aa)
            aa = re.sub(r'^پاسخ صحیح:\s*', '', aa) if aa else ''
            if not aa or len(aa) > 180 or len(aa) < 2: continue
            if ' ' in aa.strip() and aa.rstrip('.').strip() in qq: continue  # جوابی که فقط تکه‌ای از خود پرسش است، جواب نیست
            if aa.startswith('پیش از'): continue  # «کِی»، نه «یعنی چه»
            seenq.add(qq)
            o2 = [q.ok(o) for o in opts]
            if opts and all(o2) and len(aa) <= 12 and all(len(o) <= 18 for o in o2) and aa in o2: recall.append((qq, '', aa, o2))
            else: recall.append((qq, '', aa, []))
            return
    m = x['mini']; add(m['q'], [m['o'][m['c']]], m['o'])
    add(P['KQ'], answers(P['KA']))
    add(P['SQ'], answers(re.split(r'\s+—\s+', P['SA'])[0]))
    add(P['EQ'], answers(P['EA']) + answers(P['ER']))
    for f in x['formulas']:
        f = M.clean(demark(f))
        if '←' in f and f.split('←', 1)[0].strip().endswith('؟'):
            add(f.split('←', 1)[0].strip(), answers(f.split('←', 1)[1].strip()))
    for e in x['examples']:
        add(e['q'], answers(re.split(r'\s+—\s+', M.clean(demark(e['s'])))[0]))
    # «اصطلاح» یعنی چه؟ — فقط تعریفی که خود درس کنار اصطلاح آورده
    lines = [M.clean(demark(l)) for st in x['steps'] for l in st['x'].split('\n')] + [M.clean(demark(f)) for f in x['formulas']]
    lines += [M.clean(demark(e['s'])) for e in x['examples']] + [M.clean(demark(x['mini']['e']))]
    defs = []
    for l in lines:
        l = re.sub(r'^\s*•\s*', '', l)
        for mm in re.finditer(r'«([^«»]{2,30})»\s*یعنی\s+([^.؛]{6,120})', l): defs.append((mm.group(1), mm.group(2).rstrip(':').strip()))
        mm = re.match(r'^(?:[۰-۹]\)\s*)?(' + TERMS + r')(\s*\([^()]{1,30}\))?\s*:\s*(.+)$', l)
        if mm:
            dd = (pieces(mm.group(3), 180) or [''])[0]
            dd = re.split(r'\s*\((?:مثل|مثال)', dd)[0].rstrip('.،: ').strip()  # فقط پیشوندِ تعریف، بی‌مثال‌های عربی
            defs.append(((mm.group(1) + (mm.group(2) or '')).strip(), dd))
        for mm in re.finditer(r'(?<![\u0600-\u06FF\u200c])(' + TERMS + r')\s*\(([^()]{8,80})\)', l):
            d = mm.group(2).strip()
            if re.match(r'(خواندن|تبدیل|فرو رفتن|پنهان|کشش|کشیدن|درشت|نازک|خطای)', d):
                defs.append((mm.group(1), d))
    if not recall:  # قرآن: کف ۱ — پرسشِ خود درس با توضیحِ خود درس به‌جای گزینه‌ای که آیه دارد
        add(m['q'], answers(m['e']))
        add(P['KQ'], answers(P['KA']) + answers(m['e']) + answers(P['ER']))
        add(P['SQ'], [c for part in re.split(r'\s+—\s+|\n', P['SA']) for c in answers(part)])
        add(P['EQ'], answers(P['ER']))
        for e in x['examples']:
            add(e['q'], [c for part in re.split(r'\s+—\s+|\n', M.clean(demark(e['s']))) for c in answers(part)])
    seen_t = set()
    for t, d in defs:
        if len(recall) >= 6: break
        tb = re.sub(r'\s*\(.*\)$', '', t)
        if tb in seen_t or not q.ok(t) or not q.ok(d) or not M.balanced(d): continue
        seen_t.add(tb); add(f'«{t}» یعنی چه؟', [d.rstrip('.')])
    return dict(id=x['id'], mid=True, intro=intro[:4], ideas=ideas, worked=worked, remember=remember,
                mistake=mistake, diagram=('گام‌های این درس', boxes[:6], True), recall=recall, chk=[])


def valid(d):
    p = []
    if not d['intro']: p.append('intro')
    # قرآن فقط: کف‌های پایین‌تر (یادت باشه ≥۱، شکل ۱ تا ۶ جعبه، یادآوری ≥۰)؛ بقیهٔ گروه‌ها همان ۲–۴ / ۳–۶ / ≥۳
    if not (1 <= len(d['remember']) <= 4): p.append('remember')
    if not (1 <= len(d['diagram'][1]) <= 6): p.append('diagram')
    # قرآن: یادآوری ≥۰ (درسی که همهٔ پرسش‌هایش متن آیه دارند بی‌کارت یادآوری می‌ماند؛ برنامه بخشِ خالی را نشان نمی‌دهد). بقیهٔ گروه‌ها ≥۳
    # ایده و مثال گام‌به‌گام اختیاری‌اند: کارت بدون آن‌ها هم مقدمه + یادت باشه + اشتباه رایج دارد
    return p


def main(dump, only=None):
    L = [json.loads(l) for l in open(dump)]
    out, skipped = [], []
    for x in L:
        if x['subject'] != 'quran' and x['id'] not in (only or ()): continue
        d = build(x); p = valid(d)
        if p: skipped.append((x['id'], p)); continue
        out.append(d)
    return out, skipped


if __name__ == '__main__':
    out, skipped = main(sys.argv[1])
    with open(os.path.join(HERE, 'mid_quran_layer.py'), 'w') as f:
        f.write('# لایهٔ «خیلی ساده» پایهٔ ۷ تا ۹ — quran. تولیدشده با mid_quran_build.py از متن فارسی خود هر درس (فقط برش، بی‌جملهٔ تازه، بی‌متن آیه).\n')
        f.write('LESSONS = ' + pprint.pformat(out, width=160, sort_dicts=False) + '\n')
    print('quran built', len(out), 'skipped', len(skipped), skipped)
