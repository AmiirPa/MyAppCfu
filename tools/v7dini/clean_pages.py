import json,re,sys
HAR=re.compile(r'[\u064B-\u065F\u0670\u06D6-\u06ED]')
def clean(p):
    out=[]
    for l in p.split('\n'):
        s=re.sub(r'[\u202a-\u202e\u200e\u200f]','',l).strip()
        if not s: continue
        letters=len(re.findall(r'[\u0600-\u06FF]',s)); h=len(HAR.findall(s))
        if letters and h/letters>0.2:
            z=HAR.sub('',s).strip()
            if len(z)>3: out.append('⟪'+z+'⟫')
            continue
        z=HAR.sub('',s).strip()
        if len(z)<=1: continue
        out.append(z)
    t=' '.join(out)
    t=re.sub(r'[\.…]{6,}',' ',t); t=re.sub(r'\s+',' ',t)
    return t
if __name__=='__main__':
    book=sys.argv[1]; a=int(sys.argv[2]); z=int(sys.argv[3])
    P=json.load(open('/workspace/work/v7de-src/'+book+'.pages.json'))
    for pg in range(a,z+1): print(f'[p{pg}] '+clean(P[pg-1]))
