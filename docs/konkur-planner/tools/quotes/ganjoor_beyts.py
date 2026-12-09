"""Extract beyts (two misra) from Ganjoor .gdb SQLite files (i.ganjoor.net/android/gdb/*.zip)."""
import sqlite3, glob, os, json
GDIR = '/workspace/konkur/data/src/quotes/ganjoor/'
def beyts():
    out = []
    for f in sorted(glob.glob(GDIR + '*.gdb')):
        c = sqlite3.connect(f)
        poet = c.execute('select name from poet').fetchone()[0]
        cats = {r[0]: r for r in c.execute('select id,poet_id,text,parent_id,url from cat')}
        def path(cid):
            p = []
            while cid in cats and cats[cid][3] != 0:
                p.append(cats[cid][2]); cid = cats[cid][3]
            return list(reversed(p))
        poems = {r[0]: r for r in c.execute('select id,cat_id,title,url from poem')}
        cur = None; prev = None
        rows = c.execute('select poem_id,vorder,position,text from verse order by poem_id,vorder')
        bn = {}
        for pid, vo, pos, t in rows:
            if pos == 0:
                prev = (pid, vo, t)
            elif pos == 1 and prev and prev[0] == pid:
                bn[pid] = bn.get(pid, 0) + 1
                p = poems.get(pid)
                if p:
                    out.append(dict(poet=poet, poem_id=pid, vorder=prev[1], beyt_no=bn[pid], m1=prev[2], m2=t,
                                    cat_path=path(p[1]), title=p[2], url=p[3], file=os.path.basename(f)))
                prev = None
            else:
                prev = None
    return out
if __name__ == '__main__':
    b = beyts(); print(len(b))
    from collections import Counter; print(Counter(x['poet'] for x in b))
