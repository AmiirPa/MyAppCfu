#!/usr/bin/env python3
"""Checks every «a op b = c» chain in the AI Studio (cb0d7c67) texts by script, plus the corrected figures.
Usage: python3 tools/notinbook/check_math.py  (exit 1 on a wrong result)"""
import os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, os.path.join(ROOT, "tools/v7books"))
import aistudio_cb0d7c67 as A
FA = str.maketrans("۰۱۲۳۴۵۶۷۸۹٫٬", "0123456789.,")
def texts():
    def walk(x):
        if isinstance(x, str): yield x
        elif isinstance(x, dict):
            for v in x.values(): yield from walk(v)
        elif isinstance(x, (list, tuple)):
            for v in x: yield from walk(v)
    yield from walk(A.PATCH); yield from walk(A.NEW)
    if os.path.exists(os.path.join(HERE, "notinbook.tsv")):
        for ln in open(os.path.join(HERE, "notinbook.tsv"), encoding="utf-8").read().split("\n")[1:]:
            if ln.strip(): yield ln.split("\t")[-1].replace("\\n", "\n")
NUM = r"\d+(?:\.\d+)?"
CHAIN = re.compile(r"(?<![\d.])(%s(?:\s*[×x*÷/+\-−]\s*%s)+)\s*=\s*(%s)(?![\d.])(\s*[×x*÷/+\-−]\s*\d)?(\s*[٪%%])?" % (NUM, NUM, NUM))
# checked by hand: «۲۰ − ۰٫۸ = ۱۹ میلیون و ۲۰۰ هزار» (19.2 million)
HAND = {"20 − 0.8 = 19"}
def ev(expr):
    e = expr.replace("×", "*").replace("x", "*").replace("÷", "/").replace("−", "-")
    return eval(e)
bad = 0; n = 0
seen = set()
for t in texts():
    s = t.translate(FA)
    s = re.sub(r"(?<=\d),(?=\d{3})", "", s)
    for m in CHAIN.finditer(s):
        k = m.group(0)
        if k in seen or m.group(3) or k in HAND: continue
        seen.add(k); n += 1
        try:
            got = ev(m.group(1)); want = float(m.group(2))
        except Exception as e:
            print("SKIP", k, e); continue
        ok = lambda w: abs(got - w) <= 1e-9 * max(1, abs(w))
        if not (ok(want) or (m.group(4) and ok(want / 100))):  # «٪»: 5 ÷ 50 = 10٪ or 0.30 × 100 = 30٪
            print("CHECK", k, "->", got); bad += 1
# the corrected figures
assert round(1.20 / 1.25 - 1, 4) == -0.04          # econ-z04: raise 20%, inflation 25% -> 4% less purchasing power
assert 400 * 10 / 100 == 40 and 400 + 40 == 440    # econ-z02: VAT 10% on 400k
assert 100 * 10 / 100 == 10                        # econ-z02: 10% on 100k
print("chains", n, "flagged", bad)
sys.exit(1 if bad else 0)
