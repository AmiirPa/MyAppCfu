"""Build mid_<subject>_layer.py (grade 7-9 «خیلی ساده» layer) from middle-lessons.jsonl.

Extractive only: every line is a sentence (or a ;-clause) taken from the same lesson's own text in the app
(steps, golden formulas, worked examples, mini-check). Nothing is invented; only cut, never reworded, except:
  - emoji/markers stripped; sentences mentioning Turkish words dropped;
  - for پیام‌های آسمان / قرآن: Arabic verse text (harakat) is never carried: «آیهٔ «…»» becomes «آیه», and any
    sentence still holding harakat is dropped (verses are named by their address only);
  - fixed frame words: «مثال گام‌به‌گام: », «جواب: », ««…» یعنی چه؟», «گام n».
Usage: python3 mid_build.py <middle-lessons.jsonl> <subject> [<subject> ...]
"""
import json, os, re, sys, pprint

HERE = os.path.dirname(os.path.abspath(__file__))
SUBJ = {'math': 'mid_math', 'arabic': 'mid_arabic', 'farsi': 'mid_farsi', 'social_studies': 'mid_social',
        'payam': 'mid_payam', 'english': 'mid_english', 'quran': 'mid_quran', 'science': 'mid_science',
        'tafakkor': 'mid_tafakkor', 'negaresh': 'mid_negaresh', 'karfan': 'mid_karfan', 'honar': 'mid_honar',
        'defa': 'mid_defa'}
NO_VERSE = {'payam', 'quran'}
HAR = re.compile('[\u064B-\u0652\u0670]')
FA = str.maketrans('۰۱۲۳۴۵۶۷۸۹', '0123456789')


def is_emoji(ch):
    o = ord(ch)
    return (0x1F000 <= o <= 0x1FAFF) or (0x2600 <= o <= 0x27BF) or o in (0xFE0F, 0x200D) or (0x2B00 <= o <= 0x2BFF)


def clean(s):
    s = ''.join(c for c in s if not is_emoji(c))
    s = re.sub(r'^[\s•\-–]+', '', s)
    return re.sub(r'\s+', ' ', s).strip()


def balanced(s):
    return s.count('«') == s.count('»') and s.count('(') == s.count(')') and s.count('"') % 2 == 0


def sentences(t):
    """Split at . ! ؟ ? followed by space, but never inside «…» or (…), after a digit+dot, or after Latin text."""
    t = clean(t)
    out, cur, dq, dp = [], '', 0, 0
    i = 0
    while i < len(t):
        c = t[i]; cur += c
        if c == '«': dq += 1
        elif c == '»': dq = max(0, dq - 1)
        elif c == '(': dp += 1
        elif c == ')': dp = max(0, dp - 1)
        elif c in '.!؟?' and dq == 0 and dp == 0 and i + 1 < len(t) and t[i + 1] == ' ':
            prev = t[i - 1] if i else ''
            nxt = t[i + 2] if i + 2 < len(t) else ''
            if not (prev.isdigit() and c == '.') and not (re.match(r'[A-Za-z]', prev) and c in '.!?؟') and not nxt.isdigit():
                out.append(cur.strip()); cur = ''
        i += 1
    if cur.strip(): out.append(cur.strip())
    return [p for p in out if p]


def short(t, maxlen=190, minlen=25):
    """First sentence of t; if too long, its leading ;-clauses up to maxlen. Returns '' if nothing balanced fits."""
    for sen in sentences(t):
        if sen.endswith(':') or len(sen) < minlen: return ''
        if len(sen) <= maxlen and balanced(sen):
            return sen
        cl = re.split(r'(?<=؛)\s+', sen)
        out = ''
        for c in cl:
            cand = (out + ' ' + c).strip() if out else c
            if len(cand) > maxlen: break
            out = cand
        out = out.rstrip('؛ ').strip()
        if out and len(out) >= minlen and balanced(out):
            return out if out.endswith(('.', '؟', '!')) else out + '.'
        return ''
    return ''


class Ctx:
    def __init__(self, subj):
        self.subj = subj

    def ok(self, s):
        if not s: return ''
        if re.search(r'ترکی(?![\u0600-\u06FF\u200c])', s): return ''
        # همهٔ موضوع‌ها: متن عربی آیه حمل نمی‌شود؛ جمله‌ای که هم حرکه‌دار است و هم از آیه/سوره/قرآن حرف می‌زند کنار می‌رود
        if HAR.search(s) and re.search(r'آیه|سوره|قرآن|﴿|﴾', s): return ''
        if self.subj in NO_VERSE:
            s = re.sub(r'آیه(ٔ)?\s*«[^»]*[\u064B-\u0652\u0670][^»]*»', 'آیه', s)
            if HAR.search(s): return ''
        return s


def sections(x):
    """Split a step's explanation into (header, [bullets])."""
    out = []; cur = None
    for line in x.split('\n'):
        if not line.strip(): continue
        if line.lstrip().startswith('•') or re.match(r'^\s*[۰-۹\d]+\)', line):
            if cur is None: cur = ('', []); out.append(cur)
            cur[1].append(clean(re.sub(r'^\s*[۰-۹\d]+\)\s*', '', line)))
        else:
            cur = (clean(line), []); out.append(cur)
    return out


def teach_bullets(step):
    secs = sections(step['x'])
    teach = [b for h, bs in secs if not h.startswith(('چهار کانال',)) and 'چهار کانال' not in h for b in bs]
    summ = [b for h, bs in secs if 'آموزش کامل' in h for b in bs]
    return teach, summ


SKIP = ('پیش‌نیاز', 'چطور توی ذهن', 'اشتباه رایج', 'منبع:')
EXM = re.compile(r'مثلاً|مثال:|تصور کن|برای نمونه|مثل اینکه|مثل وقتی|فرض کن')


def pick_example(bullets, avoid, ctx):
    for b in bullets:
        if b.startswith(SKIP): continue
        for sen in sentences(b):
            if not EXM.search(sen): continue
            cl = re.split(r'(?<=؛)\s+', sen)
            k = next(i for i, c in enumerate(cl) if EXM.search(c))
            seg = short(' '.join(cl[k:]), 200)
            if seg.endswith('؟') or len(seg) < 55 or seg.endswith(('تصور کن.', ':')):
                rest = sentences(b)[sentences(b).index(sen) + 1:] if sen in sentences(b) else []
                if rest and len(seg + ' ' + rest[0]) <= 260 and balanced(rest[0]): seg = seg + ' ' + rest[0]
            seg = ctx.ok(seg)
            seg = re.sub(r'^مثال(\s*روزمره)?\s*:\s*', '', seg)  # کارت خودش «مثال:» می‌نویسد
            if len(seg) < 20 or seg.startswith(('و ', 'یعنی')): continue
            if seg and any(seg in a or a in seg for a in avoid): continue
            if seg and seg not in avoid and len(seg) >= 25: return seg
    return ''


def final_answer(t):
    m = re.search(r'پاسخ نهایی[^:]*:\s*(.+?)(?:\.\s+دام طراح|\s+دام طراح|$)', t)
    return clean(m.group(1)).rstrip('.') if m else ''


def trap_of(t):
    m = re.search(r'دام طراح:\s*(.+)$', t)
    return clean(m.group(1)) if m else ''


def build_lesson(x, ctx):
    used = set()
    def take(s):
        s = ctx.ok(s)
        if s and s not in used:
            used.add(s); return s
        return ''

    steps = x['steps']
    # intro: subtitle + first «یعنی» sentence(s) of step 1
    intro = []
    s0 = take(short(x['subtitle'], 200))
    if s0: intro.append(s0)
    t1, _ = teach_bullets(steps[0])
    for b in t1:
        if len(intro) >= 3: break
        if b.startswith(('پیش‌نیاز', 'چطور توی ذهن', 'منبع:', 'اشتباه رایج')): continue
        s = take(short(b, 190))
        if s: intro.append(s)
    # ideas: one per step
    ideas = []
    for st in steps:
        teach, summ = teach_bullets(st)
        text = ''
        for b in summ + [b for b in teach if not b.startswith(('پیش‌نیاز', 'چطور توی ذهن', 'منبع:', 'اشتباه رایج'))]:
            c = short(b, 190)
            mm = re.search(r'[؛،]\s*(مثلاً|مثل\s|تصور کن)', c)
            if mm and mm.start() >= 25 and balanced(c[:mm.start()]): c = c[:mm.start()].rstrip() + '.'
            text = take(c)
            if text: break
        if not text: continue
        ex = pick_example(teach + summ, used, ctx)
        if not ex:
            for b in teach + summ:
                if b.startswith(('پیش‌نیاز', 'منبع:')): continue
                sb = sentences(b)
                for k in range(1, len(sb)):
                    if sb[k - 1].endswith(('؟', '?', ':')): continue
                    c = ctx.ok(short(sb[k], 190))
                    if c and (c.startswith(('و ', 'یعنی', 'پس ', 'ولی ', 'اما ', 'از ')) or not re.search(r'یعنی|مثل|مثلاً', c)): c = ''
                    if c and not any(c in a or a in c for a in used): ex = c; break
                if ex: break
        if not ex: continue
        used.add(ex)
        ideas.append((st['n'], text, ex))
    # worked example
    worked = None
    for e in x['examples']:
        q = ctx.ok(short(e['q'], 170)) if len(e['q']) > 170 else ctx.ok(clean(e['q']))
        if not q or not balanced(q): continue
        lines = []
        for ln in e['s'].split('\n'):
            c = ctx.ok(short(ln, 220))
            c = re.sub(r'^[۰-۹0-9]+\s*[.)\-]\s*', '', c)  # کارت خودش «قدم n» می‌زند؛ شمارهٔ متن درس تکرار نشود
            if len(c) < 8: c = ''
            if c: lines.append(c)
            if len(lines) >= 5: break
        fa = ctx.ok(final_answer(e['t']))
        if fa and len(fa) <= 160 and balanced(fa): lines.append('جواب: ' + fa)
        if len(lines) >= 2:
            worked = ('مثال گام‌به‌گام: ' + q, lines); break
    if worked is None:
        m = x['mini']
        q = ctx.ok(clean(m['q'])); ans = ctx.ok(clean(m['o'][m['c']])); ex = ctx.ok(short(m['e'], 220))
        if q and ans and ex:
            worked = ('مثال گام‌به‌گام: ' + q, [ex, 'جواب: ' + ans])
    # remember
    remember = []
    for f in x['formulas']:
        c = take(short(f, 200))
        if c: remember.append(c)
        if len(remember) == 4: break
    if len(remember) < 2:
        for f in x['formulas']:
            c = take(short(f, 260))
            if c: remember.append(c)
            if len(remember) == 3: break
    if len(remember) < 2:
        for st in steps:
            for b in teach_bullets(st)[1]:
                if len(remember) >= 3: break
                c = take(short(b, 200))
                if c: remember.append(c)
    if not ideas:
        for e in x['examples']:
            q = take(ctx.ok(clean(e['q'])) if len(e['q']) <= 200 and balanced(e['q']) else '')
            ln = [c for c in (ctx.ok(short(l, 220)) for l in e['s'].split('\n')) if c]
            if q and ln: ideas.append((0, q, ln[0]))
    # mistake
    mistake = ''
    for st in steps:
        for b in teach_bullets(st)[0]:
            if b.startswith('اشتباه رایج'):
                body = re.sub(r'^اشتباه رایج[^:]*:\s*', '', b)
                mistake = ctx.ok(short(body, 220))
                ss = sentences(body)
                if mistake and len(mistake) < 60 and len(ss) > 1 and mistake == ss[0] and len(mistake + ' ' + ss[1]) <= 260 and balanced(ss[1]):
                    mistake = ctx.ok(mistake + ' ' + ss[1])
                if mistake: break
        if mistake: break
    if not mistake:
        for e in x['examples']:
            mistake = ctx.ok(short(trap_of(e['t']), 220))
            if mistake: break
    if not mistake:  # «چرا دانش‌آموزان گیر می‌کنند» of the same lesson
        for sen in sentences(x['why']):
            if re.match(r'(خیلی‌ها|بعضی‌ها|بیشتر بچه‌ها|اشتباه)', sen) or 'اشتباه' in sen:
                mistake = ctx.ok(short(sen, 220))
                if mistake: break
    # diagram: the lesson's own step titles
    boxes = []
    for st in steps:
        t = ctx.ok(clean(st['t']))
        if not t: continue
        if ':' in t:
            a, b = t.split(':', 1); a, b = a.strip(), b.strip()
        else:
            a, b = '', t
        label = f"گام {str(st['n']).translate(str.maketrans('0123456789', '۰۱۲۳۴۵۶۷۸۹'))}"
        if a and len(a) <= 28: label += ' — ' + a
        if not b: b = a
        if len(b) > 70: b = b[:70].rsplit(' ', 1)[0] + '…'
        if not balanced(b): b = b.replace('«', '').replace('»', '')
        boxes.append((label, b))
    boxes = boxes[:6]
    # recall
    recall = []
    m = x['mini']
    mq, mans = ctx.ok(clean(m['q'])), ctx.ok(clean(m['o'][m['c']]))
    mopts = [ctx.ok(clean(o)) for o in m['o']]
    if mq and mans:
        if all(mopts) and len(mans) <= 12 and all(len(o) <= 18 for o in mopts):
            recall.append((mq, '', mans, mopts))
        else:
            recall.append((mq, '', mans, []))
    for e in x['examples']:
        q = ctx.ok(clean(e['q'])); fa = ctx.ok(final_answer(e['t']))
        if q and fa and len(q) <= 200 and balanced(q) and len(fa) <= 180:
            recall.append((q, '', fa, []))
    if len(recall) < 4:
        seen = set()
        for f in x['formulas']:
            for mm in re.finditer(r'«([^«»]{2,30})»\s*یعنی\s+([^.؛]{6,120})', clean(f)):
                term, mean = mm.group(1).strip(), mm.group(2).strip()
                if term in seen or not ctx.ok(term) or not ctx.ok(mean) or not balanced(mean): continue
                seen.add(term); recall.append((f'«{term}» یعنی چه؟', '', mean, []))
        for st in steps:
            for b in teach_bullets(st)[0] + teach_bullets(st)[1]:
                for mm in re.finditer(r'«([^«»]{2,30})»\s*یعنی\s+([^.؛]{6,120})', b):
                    term, mean = mm.group(1).strip(), mm.group(2).strip()
                    if term in seen or not ctx.ok(term) or not ctx.ok(mean) or not balanced(mean): continue
                    seen.add(term); recall.append((f'«{term}» یعنی چه؟', '', mean, []))
                    if len(recall) >= 4: break
                if len(recall) >= 4: break
            if len(recall) >= 4: break
    return dict(id=x['id'], mid=True, intro=intro[:4], ideas=ideas, worked=worked, remember=remember,
                mistake=mistake, diagram=('گام‌های این درس', boxes, True), recall=recall, chk=[])


def valid(d):
    probs = []
    if not d['intro']: probs.append('intro')
    if not d['ideas']: probs.append('ideas')
    if not d['worked']: probs.append('worked')
    if not (2 <= len(d['remember']) <= 4): probs.append('remember')
    if not d['mistake']: probs.append('mistake')
    if not (3 <= len(d['diagram'][1]) <= 6): probs.append('diagram')
    if len(d['recall']) < 3: probs.append('recall')
    return probs


def main(dump, subs):
    L = [json.loads(l) for l in open(dump)]
    for sub in subs:
        ctx = Ctx(sub)
        out, skipped = [], []
        for x in L:
            if x['subject'] != sub: continue
            d = build_lesson(x, ctx)
            p = valid(d)
            if p: skipped.append((x['id'], p)); continue
            out.append(d)
        mod = SUBJ[sub]
        with open(os.path.join(HERE, mod + '_layer.py'), 'w') as f:
            f.write(f'# لایهٔ «خیلی ساده» پایهٔ ۷ تا ۹ — {sub}. تولیدشده با mid_build.py از متن خود هر درس (فقط برش، بی‌جملهٔ تازه).\n')
            f.write('LESSONS = ' + pprint.pformat(out, width=160, sort_dicts=False) + '\n')
        print(sub, 'built', len(out), 'skipped', len(skipped), skipped[:20])


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2:])
