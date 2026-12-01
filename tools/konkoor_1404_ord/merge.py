import json,re
from zwfix import fix
exec(open('key.py').read())
ns={};exec(open('fix_b1.py').read(),ns);F=ns['F']
ms={};exec(open('b2_missing.py').read(),ms)
Q=ms['Q'];OPT_FIX=ms['OPT_FIX'];STEM_SET=ms['STEM_SET'];SF=ms['STEM_FIX'];SF2=ms['STEM_FIX2']
d={**json.load(open('b1.json')),**json.load(open('b2.json'))}
out={}
for n in range(21,161):
    if n in Q: stem,opts=Q[n]
    else:
        q=d[str(n)]; stem,opts=q['stem'],list(q['opts'])
        f=F.get(n,{})
        if 'stem' in f: stem=f['stem']
        if 'opts' in f: opts=list(f['opts'])
        if 'opt3' in f: opts[2]=f['opt3']
        if 'opt4' in f: opts[3]=f['opt4']
        if f.get('stem_tail_fix'): stem=stem.replace(' هـ اگر','\nهـ ـ اگر')
    if n==28: stem=stem.replace('بیاید »....','بیاید ...»')
    if n in STEM_SET: stem=STEM_SET[n]
    for D in (SF,SF2):
        if n in D: stem=stem.replace(*D[n])
    for i,o in OPT_FIX.get(n,{}).items(): opts[i]=o
    stem=fix(stem); opts=[fix(o) for o in opts]
    if 81<=n<=100:
        stem=stem.replace('ي','ی').replace('ك','ک'); opts=[o.replace('ي','ی').replace('ك','ک') for o in opts]
    assert len(opts)==4 and all(o.strip() for o in opts),(n,opts)
    out[n]={'stem':stem,'opts':opts,'key':KEY[n]}
json.dump(out,open('final.json','w'),ensure_ascii=False,indent=1)
with open('final.txt','w') as w:
    for n,q in out.items():
        w.write(f"## {n} k{q['key']} {q['stem']}\n"+''.join(f"  {i}) {o}\n" for i,o in enumerate(q['opts'],1)))
print(len(out))
