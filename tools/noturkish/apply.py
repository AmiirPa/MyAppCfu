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
def files(args):
    if args: return args
    out = []
    for root, exts in ROOTS:
        for dp, dn, fn in os.walk(root):
            for f in fn:
                p = os.path.join(dp, f)
                if f.endswith(exts) and not p.startswith(SKIP): out.append(p)
    return sorted(out)
def do(p):
    try: s = open(p, encoding='utf-8').read()
    except Exception: return (p, 0, None)
    if not (C.TKre.search(s) or C.LXre.search(s)): return (p, 0, None)
    lines = s.split('\n'); out = []; n = 0
    for ln in lines:
        if C.TKre.search(ln) or C.LXre.search(ln):
            n0 = len(C.removed)
            t = C.clean('\n' + ln + '\n')
            n += len(C.removed) - n0
            if t.strip('\n') == '' and ln.strip() != '':
                continue                      # whole line was Turkish
            if t.startswith('\n'): t = t[1:]
            if t.endswith('\n'): t = t[:-1]
            out.append(t)
        else:
            out.append(ln)
    t = '\n'.join(out)
    return (p, n, t if t != s else None)
if __name__ == '__main__':
    dry = '--dry' in sys.argv
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    with Pool(2) as pool:
        res = pool.map(do, files(args), chunksize=4)
    tot = 0; nf = 0
    for p, n, t in res:
        if t is None: continue
        nf += 1; tot += n; print(n, p)
        if not dry: open(p, 'w', encoding='utf-8').write(t)
    print('files', nf, 'segments', tot)
