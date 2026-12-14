"""Source map for the written supplementary layers (user rule 2026-12-14 19:23: «چک کن با کتاب، از خودت هیچ چیزی رو ننویس»).

Every clause (text split on «؛») of every layer line must be a sentence of the same page's own app text or a faithful
simplification of ONE specific sentence (or two adjacent ones) there: at least MIN of its content words must occur in
that source sentence. Writes suppw_src/sourcemap_<kind>.tsv (lesson, part, layer clause, score, source sentence) and
exits 1 when a clause has no source.
Usage: python3 suppw_sourcemap.py <lessons.jsonl> [kind ...]
"""
import importlib, json, os, re, sys, unicodedata

HERE = os.path.dirname(os.path.abspath(__file__))
MIN = 0.7
HAR = re.compile('[\u064B-\u0652\u0670\u0654]')
STOP = set('''این آن که را با از به در برای است هست نیست یعنی یک هر چه چرا کدام چطور شود می‌شود نمی‌شود و یا اما ولی هم تا بعد پس
اول دوم سوم چهارم گام مثال جواب یادت باشه اگر وقتی چون همان همین خود خودت باید کن کنی کند کنند دارد دارند شده شد بود
ها های تو ما او من آن‌ها این‌ها هستند نه بله دو سه چهار پنج شش هفت هشت نیز فقط دیگر دیگری بین میان روی زیر کنار
چیست چیزی چیز کسی کار بگو فرق معنی معنای کدامند کیست چقدر چگونه کجاست کجا چند بشمار مثل مثلا مانند می نمی بی بنویس ببین بزن کرد کردن کنیم شو بشود حتی دقیقا خیلی ساده کلمه کلمه‌ها جمله صفحه درس'''.split())


def norm(t):
    t = unicodedata.normalize('NFC', t).replace('ي', 'ی').replace('ك', 'ک').replace('\u0640', '').replace('ۀ', 'ه').replace('أ', 'ا').replace('إ', 'ا')
    t = HAR.sub('', t).replace('\u200c', ' ')
    return t


def toks(t):
    out = []
    for w in re.findall(r'[\u0621-\u064A\u0671-\u06D3]+|[A-Za-z]+(?:\'[a-z]+)?|[0-9۰-۹]+', norm(t)):
        w = w.lower().translate(str.maketrans('۰۱۲۳۴۵۶۷۸۹', '0123456789'))
        if w in STOP or (len(w) < 2): continue
        out.append(w)
    return out


def stem(w):
    for suf in ('هایی', 'های', 'ها', 'ان', 'ات', 'ند', 'ید', 'یم', 'ی', 'ه', 'م', 'د'):
        if len(w) > len(suf) + 2 and w.endswith(suf): return w[:-len(suf)]
    return w


def sentences(x):
    strs = []
    def walk(v):
        if isinstance(v, str): strs.append(v)
        elif isinstance(v, list): [walk(i) for i in v]
        elif isinstance(v, dict): [walk(i) for k, i in v.items() if k not in ('id', 'subject', 'rawSubject', 'grade', 'sectionType', 'levelBadge', 'bookSlot')]
    walk(x)
    out = []
    for s in strs:
        for p in re.split(r'(?<=[.!؟?])\s+|\n+|•|؛|\s+\|\s+', s):
            p = p.strip(' -–:•')
            if len(toks(p)) >= 1: out.append(p)
    return out


def top(clause, sents, n=2):
    cs = [stem(w) for w in toks(clause)]
    sc = []
    for i, s in enumerate(sents):
        st = {stem(w) for w in toks(s)}
        if cs: sc.append((sum(1 for w in cs if w in st) / len(cs), i))
    return [sents[i] for _, i in sorted(sc, reverse=True)[:n]]


def best(clause, sents, cache):
    ct = toks(clause)
    if not ct: return 1.0, ''
    cs = [stem(w) for w in ct]
    bs, bsrc = 0.0, ''
    for i in range(len(sents)):
        for j in (i, i + 1):
            if j >= len(sents): continue
            key = (i, j)
            if key not in cache: cache[key] = {stem(w) for k in range(i, j + 1) for w in toks(sents[k])}
            st = cache[key]
            sc = sum(1 for w in cs if w in st) / len(cs)
            if sc > bs: bs, bsrc = sc, ' / '.join(sents[i:j + 1])
    return bs, bsrc


ALLOW = set(w for l in open(os.path.join(HERE, 'suppw_src', 'plain_words.txt'), encoding='utf-8') if not l.startswith('#') for w in l.split())
MIN_SIMPLIFIED = 0.5


def check(clause, sents, page, cache):
    """(ok, score, source, foreign words). A clause is sourced when ≥MIN of its content words are in one source sentence
    (or two adjacent ones), or ≥MIN_SIMPLIFIED and every other word is in that page's own text or a plain everyday word."""
    sc, src = best(clause, sents, cache)
    st = {stem(w) for w in toks(src)}
    miss = [w for w in toks(clause) if stem(w) not in st]
    foreign = [w for w in miss if stem(w) not in page and w not in ALLOW]
    return (sc >= MIN or (sc >= MIN_SIMPLIFIED and not foreign)), sc, src, foreign


def clauses(text):
    for cl in re.split(r'؛\s*', text):
        cl = re.sub(r'^(گام (اول|دوم|سوم|چهارم|[۰-۹]+)( —)?:?|مثال گام‌به‌گام:)\s*', '', cl.strip())
        if cl: yield cl


def sourced_layer(d, x):
    """Keep only fully sourced lines of a written layer; return (layer or None, reasons, map rows)."""
    sents = sentences(x); cache = {}; page = {stem(w) for s in sents for w in toks(s)}
    rows = []
    def ok(part, text):
        good = True
        for cl in clauses(text):
            o, sc, src, fr = check(cl, sents, page, cache)
            rows.append((d['id'], part, cl, f'{sc:.2f}', 'OK' if o else 'DROPPED' + (' (new words: ' + ' '.join(fr) + ')' if fr else ''), src))
            good = good and o
        return good
    e = dict(d)
    e['intro'] = [t for t in d['intro'] if ok('intro', t)]
    e['ideas'] = [(n, t, x2) for n, t, x2 in d['ideas'] if ok(f'idea{n}', t) & ok(f'idea{n}-example', x2)]
    wt, wl = d['worked']
    wok = ok('worked-title', wt) & all([ok('worked', t) for t in wl])
    e['worked'] = (wt, wl) if wok else ('', [])
    e['remember'] = [t for t in d['remember'] if ok('remember', t)]
    e['mistake'] = d['mistake'] if ok('mistake', d['mistake']) else ''
    dt, boxes, flow = d['diagram']
    dtok = ok('diagram-title', dt)
    boxes = [b for b in boxes if ok('diagram', b[0] + ' — ' + b[1])]
    e['diagram'] = (dt, boxes, flow)
    e['recall'] = [r for r in d['recall'] if ok('recall-q', r[0]) & ok('recall-a', r[2])]
    why = []
    if not e['intro']: why.append('no sourced intro line')
    if not e['ideas']: why.append('no sourced idea with a sourced example')
    if len(e['remember']) < 2: why.append(f'only {len(e["remember"])} sourced «یادت باشه» lines (need 2)')
    if not dtok or len(boxes) < 3: why.append(f'only {len(boxes)} sourced diagram boxes{"" if dtok else " / title unsourced"} (need 3)')
    if len(e['recall']) < 3: why.append(f'only {len(e["recall"])} sourced recall cards (need 3)')
    return (None if why else e), why, rows


def parts(d):
    out = [('intro', t) for t in d['intro']]
    for n, t, e in d['ideas']: out += [(f'idea{n}', t), (f'idea{n}-example', e)]
    out += [('worked-title', d['worked'][0])] + [('worked', t) for t in d['worked'][1]]
    out += [('remember', t) for t in d['remember']] + [('mistake', d['mistake'])]
    out += [('diagram-title', d['diagram'][0])] + [('diagram', a + ' — ' + b) for a, b in d['diagram'][1]]
    for q, _, a, _ in d['recall']: out += [('recall-q', q), ('recall-a', a)]
    return out


def main(dump, kinds):
    L = {json.loads(l)['id']: json.loads(l) for l in open(dump)}
    sys.path.insert(0, HERE)
    bad = 0; tot = 0
    for k in kinds:
        rows = ['lesson\tpart\tlayer clause\tscore\tsource sentence (page text)']
        for d in importlib.import_module(k + '_layer').LESSONS:
            sents = sentences(L[d['id']]); cache = {}
            for part, text in parts(d):
                for cl in re.split(r'؛\s*', text):
                    cl = re.sub(r'^(گام (اول|دوم|سوم|چهارم|[۰-۹]+)( —)?:?|مثال گام‌به‌گام:)\s*', '', cl.strip())
                    if not cl: continue
                    tot += 1
                    sc, src = best(cl, sents, cache)
                    if sc < MIN:
                        bad += 1; print('NO SOURCE', d['id'], part, f'{sc:.2f}', '|', cl)
                        if os.environ.get('CAND'):
                            for c in top(cl, sents): print('    >>', c[:260])
                    rows.append('\t'.join([d['id'], part, cl, f'{sc:.2f}', src.replace('\t', ' ').replace('\n', ' ')]))
        open(os.path.join(HERE, 'suppw_src', f'sourcemap_{k}.tsv'), 'w').write('\n'.join(rows) + '\n')
    print('clauses', tot, 'without source', bad)
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1], sys.argv[2:] or ['suppw_method', 'suppw_workshop', 'suppw_extra']))
