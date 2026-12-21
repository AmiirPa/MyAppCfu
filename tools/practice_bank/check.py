#!/usr/bin/env python3
"""Sanity checks across all practice-bank sources: lesson ids known, no duplicate questions globally.
Usage: python3 tools/practice_bank/check.py [lessons_index.json]"""
import importlib.util, os, sys, json, glob, collections
HERE=os.path.dirname(os.path.abspath(__file__))
idx=None
if len(sys.argv)>1: idx={x['id']:x for x in json.load(open(sys.argv[1]))}
seen={}; bad=0; tot=collections.Counter()
for f in sorted(glob.glob(os.path.join(HERE,'*.py'))):
    n=os.path.basename(f)[:-3]
    if n in ('gen','check') or n.startswith('verify_'): continue
    spec=importlib.util.spec_from_file_location(n,f); m=importlib.util.module_from_spec(spec); spec.loader.exec_module(m)
    ids=set()
    for lid,tag,qs in m.LESSONS:
        if lid in ids: print('DUP LESSON',n,lid); bad+=1
        ids.add(lid)
        if idx is not None:
            if lid not in idx: print('UNKNOWN ID',n,lid); bad+=1
            elif idx[lid]['norm']!=m.SUBJECT: print('SUBJECT MISMATCH',n,lid,idx[lid]['norm']); bad+=1
        for q in qs:
            if q[0] in seen: print('DUP Q',n,lid,'vs',seen[q[0]],q[0][:50]); bad+=1
            seen[q[0]]=(n,lid)
            if q[1] in q[2]: print('CORRECT IN DISTRACTORS',lid,q[0][:40]); bad+=1
        tot[n]+=len(qs)
print(dict(tot),'total',sum(tot.values()),'problems',bad)
sys.exit(1 if bad else 0)
