#!/usr/bin/env python3
"""فهرست گام‌های درس‌های پایهٔ اول تا نهم (دبستان، متوسطه اول، پایه از صفر found1406) و وضعیت عمق آن‌ها.
خروجی: JSON روی stdout (یا --md برای جدول). مبنای پایه همان قاعدهٔ شناسه/عنوان hierarchyGrade است (تقریبی برای عنوان)."""
import os, re, sys, glob, json, importlib.util
HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, '../../app/src/main/java/com/example/data/curriculum')
sys.path.insert(0, HERE)
ID = re.compile(r'ZeroLesson\(\s*id\s*=\s*"([^"]+)",\s*subjectId\s*=\s*"([^"]*)",(.*?)(?=ZeroLesson\(|\Z)', re.S)
STEP = re.compile(r'ZeroStep\(\s*(?:stepNumber\s*=\s*)?\d+,\s*(?:title\s*=\s*)?"((?:[^"\\]|\\.)*)"')
FIELD = lambda name, body: (re.search(name + r'\s*=\s*"((?:[^"\\]|\\.)*)"', body) or [None, ''])[1]
GW = {'اول': 1, 'دوم': 2, 'سوم': 3, 'چهارم': 4, 'پنجم': 5, 'ششم': 6, 'هفتم': 7, 'هشتم': 8, 'نهم': 9}
def grade(lid, title):
    m = re.match(r'^(elem|mid)(\d)', lid)
    if m: return int(m.group(2))
    if lid.startswith('found1406'): return 0
    return None
def lessons():
    paths = sorted(glob.glob(os.path.join(SRC, 'v7', '*.kt'))) + sorted(glob.glob(os.path.join(SRC, '*.kt')))
    seen = {}
    for p in paths:
        if p.endswith('LessonStepDepth1406.kt'): continue
        t = open(p, encoding='utf8').read()
        for m in ID.finditer(t):
            lid, subj, body = m.group(1), m.group(2), m.group(3)
            if lid in seen: continue
            g = grade(lid, FIELD('title', body))
            if g is None: continue
            seen[lid] = dict(lid=lid, subj=subj, grade=g, file=os.path.basename(p), title=FIELD('title', body),
                             badge=FIELD('levelBadge', body), steps=STEP.findall(body))
    return seen
def depth_keys():
    sys.path.insert(0, HERE)
    import gen_books
    return gen_books.keys()
if __name__ == '__main__':
    L = lessons()
    # عمق موجود: همهٔ ماژول‌های BOOKS در gen.py
    gsrc = open(os.path.join(HERE, 'gen.py'), encoding='utf8').read()
    books = eval(re.search(r'BOOKS = (\[.*?\])', gsrc).group(1))
    have = set()
    for b in books:
        sp = importlib.util.spec_from_file_location(b, os.path.join(HERE, b + '.py')); m = importlib.util.module_from_spec(sp); sp.loader.exec_module(m)
        for d in m.D: have.add((d['lid'], d['prefix']))
    rows = []
    for l in L.values():
        for s in l['steps']:
            done = any(lid == l['lid'] and s.startswith(px) for lid, px in have)
            rows.append(dict(lid=l['lid'], grade=l['grade'], subj=l['subj'], file=l['file'], step=s, done=done))
    json.dump(dict(lessons=list(L.values()), rows=rows), sys.stdout, ensure_ascii=False)
