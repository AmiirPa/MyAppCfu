#!/usr/bin/env python3
"""آزمونک هر درس: جای گزینهٔ درست را در هر کتاب به‌ترتیب ۱،۲،۳،۴ می‌چرخاند (فقط جابه‌جایی؛ متن پاسخ درست ثابت می‌ماند)."""
import sys,re
START={'hist0':1,'soc0':2,'geo0':3,'hist3':3,'soc3':0,'geo3':2,'hist2':1,'soc2':3,'geo2':0,'hist1':2,'soc1':1,'geo1':3}
def run(path,book):
    L=open(path,encoding='utf8').read().split('\n')
    out=[];i=0;n=START.get(book,0)
    while i<len(L):
        if L[i].startswith('mc:'):
            out.append(L[i]);i+=1;opts=[]
            while i<len(L) and (L[i].startswith('o:') or L[i].startswith('o*:')):
                opts.append(L[i]);i+=1
            if len(opts)==4:
                c=[k for k,o in enumerate(opts) if o.startswith('o*:')][0]; t=n%4; n+=1
                for o in opts:
                    if re.search(r'گزینه[‌ ]?(ی|ٔ)?\s*[۱-۴1-4]|هر دو|همهٔ موارد|همه موارد|الف و ب',o): print('WARN positional option',book,o[:60],file=sys.stderr)
                opts[c],opts[t]=opts[t],opts[c]
            out+=opts;continue
        out.append(L[i]);i+=1
    open(path,'w',encoding='utf8').write('\n'.join(out))
if __name__=='__main__':
    for b in sys.argv[1:]: run(f'books/{b}.txt',b)
