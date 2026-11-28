import re,sys,cairosvg,os
C={'accent':'#3f51b5','on-accent':'#ffffff','ink':'#222222','muted':'#888888','soft':'#e8eaf6','surface':'#ffffff','good':'#2e7d32','bad':'#c62828','warn':'#ef6c00','info':'#1565c0'}
def prev(src,outdir='prev'):
    os.makedirs(outdir,exist_ok=True)
    import gen
    b,ls,figs=gen.parse(src)
    only=os.environ.get('ONLY')
    for g in figs:
        fid=g['id']; svg=g['svg']
        if only and only not in fid: continue
        svg=re.sub(r'<animate[^>]*/>','',svg); svg=re.sub(r'<animateTransform[^>]*/>','',svg)
        for k,v in sorted(C.items(),key=lambda x:-len(x[0])): svg=re.sub(r'(fill|stroke)="%s"'%re.escape(k),r'\1="%s"'%v,svg)
        svg=svg.replace('<svg ','<svg xmlns="http://www.w3.org/2000/svg" font-family="Vazirmatn" style="background:#fff" ',1)
        vb=re.search(r'viewBox="([\d. ]+)"',svg).group(1).split(); w=float(vb[2])
        cairosvg.svg2png(bytestring=svg.encode(),write_to=f'{outdir}/{fid}.png',output_width=int(w*2.2),background_color='white')
        print(f'{outdir}/{fid}.png')
for s in sys.argv[1:]: prev(s)
