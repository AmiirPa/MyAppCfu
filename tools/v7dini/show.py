import json,re,sys
BOOKS={'d1':('dini1_1403',[12,26,38,46,58,70,80,90,104,116,124,136,150,160,169]),
       'd2':('dini2_1404',[12,22,34,46,60,74,88,102,116,128,140,154,162,176,186,202,214,228,241]),
       'd3':('dini3_1405',[10,22,34,46,58,70,86,98,112,126,136,150,160,177])}
HAR=re.compile(r'[\u064B-\u0652\u0670\uFB50-\uFDFF\uFE70-\uFEFF]')
def clean(p):
    out=[]
    for l in p.split('\n'):
        s=l.strip().replace('\u202b','').replace('\u202c','').replace('\u202a','')
        if not s: continue
        h=len(HAR.findall(s)); 
        letters=len(re.findall(r'[\u0600-\u06FF]',s))
        if letters and h/max(letters,1)>0.25:
            z=HAR.sub('',s)[:45]
            if len(re.findall(r'[\u0621-\u064A]',z))>=8 and not re.search(r'[\u0B80-\u0BFF]',z): out.append('⟪'+z+'⟫')
            continue
        if len(s)<=2 and not s.isdigit(): continue
        out.append(s)
    return ' '.join(out)
b,i=sys.argv[1],int(sys.argv[2])
name,starts=BOOKS[b]; P=json.load(open(name+'.pages.json'))
a,z=starts[i-1],starts[i]
skip=int(sys.argv[3]) if len(sys.argv)>3 else 2
for pg in range(a+skip,z+1):
    t=clean(P[pg-1])
    t=re.sub(r'[\.…]{6,}',' ',t); t=re.sub(r'\s+',' ',t)
    print(f'[p{pg}] '+t)
