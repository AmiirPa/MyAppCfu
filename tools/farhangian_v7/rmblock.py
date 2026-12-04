"""Remove ZeroLesson(...) blocks by id from a Kotlin file (8-space indented list items)."""
import sys,re
path=sys.argv[1]; ids=sys.argv[2:]
L=open(path,encoding='utf-8').read().split('\n')
removed=[]
for lid in ids:
    idx=[i for i,l in enumerate(L) if re.search(r'\bid = "'+re.escape(lid)+'"',l)]
    assert len(idx)==1,(lid,idx)
    i=idx[0]
    s=i
    while not L[s].strip().startswith('ZeroLesson('): s-=1
    ind=len(L[s])-len(L[s].lstrip())
    e=s+1
    while not (L[e].startswith(' '*ind+')') and len(L[e])-len(L[e].lstrip())==ind): e+=1
    # remove trailing comma handling
    block=L[s:e+1]
    if L[e].rstrip().endswith('),'):
        del L[s:e+1]
    else:
        # last element: remove preceding comma
        del L[s:e+1]
        j=s-1
        while not L[j].strip(): j-=1
        if L[j].rstrip().endswith(','): L[j]=L[j].rstrip()[:-1]
    removed.append((lid,e-s+1))
open(path,'w',encoding='utf-8').write('\n'.join(L))
print(removed)
