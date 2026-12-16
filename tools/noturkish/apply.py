#!/usr/bin/env python3
"""Apply clean.py to every source of user-visible text (and the generator sources that rebuild it).
Usage: python3 tools/noturkish/apply.py [--dry] [paths...]   (run from repo root)
Each physical line is cleaned on its own (Kotlin/Python strings keep their «\\n» escapes on one line);
a line that is nothing but Turkish (inside a raw string / text file) is dropped with its newline."""
import os, sys
from multiprocessing import Pool
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import clean as C
ROOTS = [('app/src/main', ('.kt', '.json'))]
SKIP = ('tools/noturkish/',)
# Real exam papers are quoted as printed (their poems/names hit lexicon homographs: «دور کیم», «سمن سای»).
SKIP_NAMES = ('KonkoorReal',)

def kt_strings(s):
    """(start, end) spans of every Kotlin string-literal body; comments and code are skipped."""
    spans = []; i = 0; n = len(s)
    while i < n:
        if s.startswith('//', i):
            j = s.find('\n', i); i = n if j < 0 else j; continue
        if s.startswith('/*', i):
            j = s.find('*/', i + 2); i = n if j < 0 else j + 2; continue
        if s.startswith('"""', i):
            j = s.find('"""', i + 3)
            while j >= 0 and j + 3 < n and s[j + 3] == '"': j += 1
            j = n if j < 0 else j
            spans.append((i + 3, j)); i = j + 3; continue
        c = s[i]
        if c == '"' or c == "'":
            j = i + 1
            while j < n and s[j] != c:
                j += 2 if s[j] == '\\' else 1
            if c == '"': spans.append((i + 1, j))
            i = j + 1; continue
        i += 1
    return spans

def splice_strings(old, new):
    """Keep `old` byte-for-byte outside string literals; take each literal body from `new`."""
    a, b = kt_strings(old), kt_strings(new)
    if len(a) != len(b): return None
    out = []; pos = 0
    for (s1, e1), (s2, e2) in zip(a, b):
        out.append(old[pos:s1]); out.append(new[s2:e2]); pos = e1
    out.append(old[pos:])
    return ''.join(out)
def files(args):
    if args: return args
    out = []
    for root, exts in ROOTS:
        for dp, dn, fn in os.walk(root):
            for f in fn:
                p = os.path.join(dp, f)
                if f.endswith(exts) and not p.startswith(SKIP) and not f.startswith(SKIP_NAMES): out.append(p)
    return sorted(out)
LOG = []
def do(p):
    del LOG[:]
    return _do(p) + ('\n'.join(LOG),)
def _do(p):
    try: s = open(p, encoding='utf-8').read()
    except Exception: return (p, 0, None)
    if not C.has_turkish(s): return (p, 0, None)
    lines = s.split('\n'); out = []; n = 0
    for ln in lines:
        if C.has_turkish(ln):
            n0 = len(C.removed)
            t = C.clean('\n' + ln + '\n')
            n += len(C.removed) - n0
            for kind, txt in C.removed[n0:]:
                LOG.append('%s\t%s\t%s' % (p, kind, txt.replace('\n', '⏎').replace('\x00', '∅')))
            if t.strip('\n') == '' and ln.strip() != '':
                continue                      # whole line was Turkish
            if t.startswith('\n'): t = t[1:]
            if t.endswith('\n'): t = t[:-1]
            out.append(t)
        else:
            out.append(ln)
    t = '\n'.join(out)
    if p.endswith('.kt') and t != s:
        sp = splice_strings(s, t)
        if sp is None: return (p, -1, None)          # literal count changed: leave file for hand review
        t = sp
    return (p, n, t if t != s else None)
if __name__ == '__main__':
    dry = '--dry' in sys.argv
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    with Pool(2) as pool:
        res = pool.map(do, files(args), chunksize=4)
    tot = 0; nf = 0
    log = open(os.environ.get('NOTURK_LOG', '/dev/null'), 'w', encoding='utf-8')
    for p, n, t, lg in res:
        if lg: log.write(lg + '\n')
        if n < 0: print('SKIPPED (literal count changed)', p); continue
        if t is None: continue
        nf += 1; tot += n; print(n, p)
        if not dry: open(p, 'w', encoding='utf-8').write(t)
    print('files', nf, 'segments', tot)
