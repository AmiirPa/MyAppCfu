#!/usr/bin/env python3
"""Renumber numbered lists whose items were cut by the Turkish removal.

Numbers only: a list such as "۲) … ۳) … ۴) …" (item ۱ was the Turkish line)
becomes "۱) … ۲) … ۳) …". No word is added or removed. A list is touched only
when the same items carried different numbers in the base commit (i.e. the
gap was made by the cut, not already in the book text).

usage: renumber.py BASE_COMMIT [--check]
"""
import re, subprocess, sys, os
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
PD = '۰۱۲۳۴۵۶۷۸۹'
def toint(s): return int(''.join(str(PD.index(c)) for c in s))
def tofa(n): return ''.join(PD[int(c)] for c in str(n))
LIT = re.compile(r'"""(.*?)"""|"((?:[^"\\\n]|\\.)*)"', re.S)
def body(L):
    g = 1 if L.group(1) is not None else 2
    return L.group(g), L.start(g)
def marker_re(sep):
    return re.compile(r'(?:^|\\n|\n|[:؛]|(?<=[.؟!»)])|(?<=یادگیری))[ \t*•]*([۰-۹]{1,2})'
                      + re.escape(sep) + r'(?![۰-۹/])\s')
def lists(s, sep):
    out, cur = [], []
    for m in marker_re(sep).finditer(s):
        n = toint(m.group(1))
        if cur and n <= cur[-1][0]:
            out.append(cur); cur = []
        cur.append((n, m.start(1), m.end(1), s[m.end():m.end() + 30]))
    if cur: out.append(cur)
    return out
def proper(nums): return nums == list(range(1, len(nums) + 1))
def git(*a): return subprocess.run(['git', '-C', ROOT, *a], capture_output=True, text=True).stdout
def main():
    base = sys.argv[1]; check = '--check' in sys.argv
    files = [f for f in git('diff', '--name-only', base, '--', 'app/src/main').split() if f.endswith('.kt')]
    total = 0
    for f in files:
        B = git('show', f'{base}:{f}'); path = os.path.join(ROOT, f)
        A = open(path, encoding='utf-8').read()
        edits = []
        for sep in (')', '.'):
            before = {}
            for L in LIT.finditer(B):
                s0, _ = body(L)
                for ls in lists(s0, sep):
                    for n, _, _, t in ls: before.setdefault(t, set()).add(tuple(x[0] for x in ls))
            for L in LIT.finditer(A):
                s1, off = body(L)
                for ls in lists(s1, sep):
                    nums = [x[0] for x in ls]
                    if len(nums) < 2 or proper(nums): continue
                    # the cut made the gap: some item had another number before
                    if not any(t in before and tuple(nums) not in before[t] for n, _, _, t in ls):
                        continue
                    if nums != sorted(nums): continue
                    for i, (n, a, b, _) in enumerate(ls, 1):
                        if n != i: edits.append((off + a, off + b, tofa(i)))
                    total += 1
                    print(f'{f}: {nums} -> 1..{len(nums)}  «{ls[0][3][:30]}»')
        if edits and not check:
            for a, b, r in sorted(edits, reverse=True): A = A[:a] + r + A[b:]
            open(path, 'w', encoding='utf-8').write(A)
    print('lists renumbered' if not check else 'lists needing renumber', total)
    if check and total: sys.exit(1)
main()
