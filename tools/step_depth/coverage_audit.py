#!/usr/bin/env python3
"""Coverage audit of lesson-step depth. usage: coverage.py CATALOG_TSV DEPTH_KT OUT_CSV
CATALOG_TSV from ZzCoverageDump (id, subject, grade, badge, book, stepNo, title, hasDepth@dump, len).
Scope 'mine' = grade 10–12 + non-grade (supplementary/practice/Farhangian/study-method) lessons,
minus zero-level ('پایه از صفر'/'منفی صفر' tracks → cfu-zero2) and grade 1–9 ids (→ cfu-elem)."""
import csv,re,sys,collections
cat,kt,out=sys.argv[1:4]
src=open(kt,encoding='utf8').read()
def unq(s): return s.encode('utf8').decode('unicode_escape').encode('latin1').decode('utf8') if '\\u' in s else s.replace('\\"','"').replace('\\$','$').replace('\\\\','\\')
depth=collections.defaultdict(set); cur=None
for line in src.split('\n'):
    m=re.match(r'\s{12}"((?:[^"\\]|\\.)*)" to mapOf\(',line)
    if m: cur=unq(m.group(1)); continue
    m=re.match(r'\s{16}"((?:[^"\\]|\\.)*)" to "',line)
    if m and cur: depth[cur].add(unq(m.group(1)))
key=lambda t:t.strip().replace('ي','ی').replace('ى','ی').replace('ك','ک')
depth={k:{key(t) for t in v} for k,v in depth.items()}
ELEM=re.compile(r'^(elem[1-6]|mid[7-9]|found1406-|gen-practice-0[45]$)')
ZERO_ID=re.compile(r'(^|[-_])(z\d|zero|0[0-9]?-paye)|^far0-|^arozero|^geo0|^hist0|^ar0|^arabic0|^math1-[zr]\d|^logic-z|^econ-z|^psych-z|^soc-z|^en1406-00|^dini0|^adab0')
ZERO_BADGE=re.compile(r'پایه از صفر|منفی صفر|زیر صفر|زیرِ صفر|سطح صفر|شروع از صفر')
rows=[]
for r in csv.reader(open(cat,encoding='utf8'),delimiter='\t'):
    lid,sub,gr,badge,book,no,title=r[:7]
    if ELEM.search(lid): owner='cfu-elem'
    elif ZERO_ID.search(lid) or ZERO_BADGE.search(badge): owner='cfu-zero2'
    else: owner='mine'
    rows.append(dict(lessonId=lid,subject=sub,grade=gr,badge=badge,step=no,title=title,owner=owner,depth=int(key(title) in depth.get(lid,()))))
with open(out,'w',newline='',encoding='utf8') as f:
    w=csv.DictWriter(f,fieldnames=list(rows[0]));w.writeheader();w.writerows(rows)
for o in ['mine','cfu-zero2','cfu-elem']:
    S=[r for r in rows if r['owner']==o]; d=sum(r['depth'] for r in S)
    print(f"{o}: {d}/{len(S)} steps with depth = {100*d/max(1,len(S)):.1f}%  lacking {len(S)-d}")
S=[r for r in rows if r['owner']=='mine' and not r['depth']]
c=collections.Counter(r['subject'] for r in S); print('mine lacking by subject:',c.most_common())
print('mine lacking lessons:',len({r['lessonId'] for r in S}))
