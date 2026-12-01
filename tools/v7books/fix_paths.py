#!/usr/bin/env python3
"""LearningPath1406: شناسه‌های درس‌های بازنشستهٔ این بخش (retired.py) را با درس کتاب‌محور جانشین عوض می‌کند.
درس بدون جانشین حذف می‌شود؛ تکرار در یک گام حذف می‌شود. BOOK_STEPS: گامی که کل کتاب را می‌پوشاند فهرست کامل درس‌های کتاب را می‌گیرد.
Usage: python3 tools/v7books/fix_paths.py"""
import os, re, sys, importlib.util
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, HERE); import retired as R
P = os.path.join(ROOT, "app/src/main/java/com/example/data/curriculum/LearningPath1406.kt")
# عنوان گام → کتاب (همهٔ درس‌های کتاب به ترتیب)
BOOK_STEPS = {"ریاضی و آمار دهم": "math1", "ریاضی و آمار یازدهم": "math2", "ریاضی و آمار دوازدهم": "math3"}
def book_ids(name):
    p = os.path.join(HERE, name + ".py")
    if not os.path.exists(p): return None
    spec = importlib.util.spec_from_file_location(name, p); m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m)
    return [L["id"] for L in m.LESSONS]
s = open(P, encoding="utf-8").read()
ret = set(R.RETIRED); al = R.ALIASES
def fix_list(body):
    ids = re.findall(r'"([^"]+)"', body); out = []
    for i in ids:
        j = al.get(i, i) if i in ret else i
        if i in ret and i not in al: continue
        if j not in out: out.append(j)
    return out
def step_sub(m):
    st = m.group(0)
    t = re.search(r'title = "([^"]+)"', st)
    lm = re.search(r'lessonIds = listOf\((.*?)\)', st, re.S)
    if not lm: return st
    ids = fix_list(lm.group(1))
    bk = BOOK_STEPS.get(t.group(1)) if t else None
    if bk and book_ids(bk): ids = book_ids(bk)
    if not ids: return st
    ind = "                "
    st = st[:lm.start(1)] + "\n" + ",\n".join(ind + '"%s"' % i for i in ids) + "\n            " + st[lm.end(1):]
    c = re.search(r'checkLessonId = "([^"]+)"', st)
    if c and c.group(1) in ret:
        nc = al.get(c.group(1)) or ids[0]
        st = st[:c.start(1)] + nc + st[c.end(1):]
    return st
s2 = re.sub(r'LearningPathStep\((?:[^()]|\((?:[^()]|\([^()]*\))*\))*\)', step_sub, s)
open(P, "w", encoding="utf-8").write(s2)
left = [i for i in ret if '"%s"' % i in s2]
print("remaining retired ids:", left)
