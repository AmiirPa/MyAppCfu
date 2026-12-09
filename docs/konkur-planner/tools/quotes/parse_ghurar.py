import re,html,json,sys
AD='٠١٢٣٤٥٦٧٨٩'
def a2i(s): return int(s.translate(str.maketrans(AD+'۰۱۲۳۴۵۶۷۸۹','0123456789'*2)))
D=r'[٠-٩]'
def parse(path,vol):
    s=open(path,encoding='utf-8').read()
    # body sections start with idxRef h2
    parts=re.split(r'<a class="idxRef" name="(_Toc\d+)"></a>\s*<h(\d)>(.*?)</h\d>',s,flags=re.S)
    out=[];bab=None;harf=None
    for k in range(1,len(parts),4):
        title=html.unescape(re.sub(r'<[^>]+>','',parts[k+2])).strip()
        body=parts[k+3]
        if title.startswith('حرف'): harf=title
        if not title.startswith('باب') and not title.startswith('ال'): 
            if not re.search(r'<p class=libNormal>\s*'+D, body): continue
        txt=html.unescape(re.sub(r'<[^>]+>',' ',body))
        txt=re.sub(r'\s+',' ',txt)
        # items: serial n- ...
        ms=list(re.finditer(r'(?:^| )('+D+r'{1,5}) ('+D+r'{1,3})- ',txt))
        for i,m in enumerate(ms):
            end=ms[i+1].start() if i+1<len(ms) else len(txt)
            seg=txt[m.end():end].strip()
            mm=re.search(r' ('+D+r') ('+D+r'{1,3}) ',' '+seg+' ')
            if not mm: continue
            ar=seg[:mm.start()].strip() if mm.start()>0 else ''
            fa=(' '+seg+' ')[mm.end():].strip()
            out.append(dict(serial=a2i(m.group(1)),n=a2i(m.group(2)),bab=title,vol=vol,kh_vol=a2i(mm.group(1)),kh_page=a2i(mm.group(2)),ar=ar,fa=fa))
    return out
if __name__=='__main__':
    base='/workspace/konkur/data/src/quotes/'
    a=parse(base+'ah_33/gorar_al_hakam_1.htm',1)+parse(base+'ah_34/gorar_al_hakam_2.htm',2)
    json.dump(a,open(base+'ghurar_parsed.json','w'),ensure_ascii=False,indent=0)
    print(len(a))
