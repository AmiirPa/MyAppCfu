"""Audit every text the «خیلی ساده» cards show against the card's own lesson text (no edits; report only).
Classes per item: verbatim (exact substring after normalising), cut (≥90% of its words are in the lesson, i.e. a trimmed/
re-joined lesson sentence), paraphrase (60–90%), untraceable (<60%: wording not in the lesson — written, not cut).
Out: layer_audit.tsv (one row per non-verbatim item), layer_audit_summary.json (counts per book)."""
import json, re, sys, collections
sys.path.insert(0, '/workspace/work/glossrc/tools/simple_layer')
import glossary_gen as G

DUMP = '/workspace/work/glos/a644/lesson-gaps-dump'
L = {}
for f in ('lessons.jsonl', 'middle-lessons.jsonl'):
    for l in open(f'{DUMP}/{f}'):
        x = json.loads(l); L[x['id']] = x
S = [json.loads(l) for l in open(f'{DUMP}/simple-layer.jsonl')]
extra = sys.argv[1:]  # optional extra layer jsonl (e.g. suppw)
for p in extra:
    S += [json.loads(l) for l in open(p)]

FRAME = re.compile(r'^(?:مثال گام‌به‌گام:\s*|جواب:\s*|گام\s*[0-9۰-۹]+\s*[:：]?\s*|پیش‌نیاز:\s*|یادت باشه:\s*)')
TOK = re.compile('[' + G.LET + '0-9۰-۹A-Za-z]+')
STOPS = set(G.norm(w) for w in 'و در به از که را با این آن یک است هم یا تا برای می هر بر'.split())


def items(s):
    out = []
    for i, t in enumerate(s['intro']): out.append(('intro', t))
    for i, it in enumerate(s['ideas']): out.append(('idea', it['t'])); out.append(('idea-example', it['e']))
    out.append(('workedTitle', s['workedTitle']))
    for t in s['worked']: out.append(('worked', t))
    for t in s['remember']: out.append(('remember', t))
    out.append(('mistake', s['mistake'])); out.append(('diagramTitle', s['diagramTitle']))
    for a, b in s['diagram']: out.append(('diagram-label', a)); out.append(('diagram-text', b))
    for r in s['recall']:
        out.append(('recall-q', r[0])); out.append(('recall-stem', r[1])); out.append(('recall-answer', r[2]))
        for o in r[3]: out.append(('recall-option', o))
    return [(k, v) for k, v in out if v and v.strip()]


def book_of(x):
    if x is None: return '?'
    b = G.strip_emoji(x.get('bookTitle') or '')
    if b: return b
    t = G.strip_emoji(x['title'])
    m = re.match(r'^(.+?)\s*[0-9۰-۹]+\s*[:：]', t)
    return (m.group(1) if m else x['subject']) + (' (پایهٔ %s)' % x.get('gradeNumber', '') if x.get('gradeNumber') else '')


def frames():
    c = collections.Counter()
    for s in S:
        for k in ('diagramTitle', 'workedTitle'): c[(k, s[k].strip())] += 1
    return {v for (k, v), n in c.items() if n >= 5}


def main():
    FR = frames()
    summ = collections.defaultdict(lambda: collections.Counter())
    rows = []
    for s in S:
        x = L.get(s['id'])
        bk = book_of(x)
        if x is None:
            summ[bk]['no-lesson'] += 1; continue
        ft = G.canon(G.full_text(x) + '\n' + G.lesson_text(x))
        toks = set(TOK.findall(ft))
        summ[bk]['cards'] += 1
        for kind, v in items(s):
            if kind in ('diagramTitle', 'workedTitle') and v.strip() in FR:
                summ[bk]['frame-label'] += 1; continue
            v2 = FRAME.sub('', v.strip())
            c = G.canon(v2).strip(' .،:؛')
            if not c: continue
            if c in ft: cls = 'verbatim'
            else:
                w = [t for t in TOK.findall(c) if t not in STOPS]
                if not w: cls = 'verbatim'
                else:
                    r = sum(1 for t in w if t in toks) / len(w)
                    cls = 'cut' if r >= 0.9 else ('paraphrase' if r >= 0.6 else 'untraceable')
            summ[bk][cls] += 1
            summ[bk]['items'] += 1
            if cls != 'verbatim': rows.append((bk, s['id'], kind, cls, v.replace('\t', ' ').replace('\n', ' ')))
    with open('/workspace/work/glossrc_tools/layer_audit.tsv', 'w') as f:
        f.write('book\tlesson\tfield\tclass\ttext\n')
        for r in rows: f.write('\t'.join(r) + '\n')
    json.dump({k: dict(v) for k, v in summ.items()}, open('/workspace/work/glossrc_tools/layer_audit_summary.json', 'w'), ensure_ascii=False, indent=1)
    tot = collections.Counter()
    for v in summ.values(): tot.update(v)
    print(dict(tot))


if __name__ == '__main__':
    main()
