import cairosvg, sys
from figs import *
from PIL import Image
def sheet(figs, unit_px, bg, name):
    w=100*len(figs); svg=f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} 150" width="{unit_px*len(figs)}" height="{unit_px*1.5}"><rect width="{w}" height="150" fill="{bg}"/>'+"".join(svg_fig(f,i*100) for i,f in enumerate(figs))+'</svg>'
    cairosvg.svg2png(bytestring=svg.encode(), write_to=name)
M,W=MAN,WOMAN
for upx,tag in [(52,'26dp_2x'),(78,'26dp_3x'),(68,'34dp_2x'),(28,'14dp_2x'),(300,'big')]:
    sheet([M],upx,'#EAF2FB',f'm1_{tag}.png'); sheet([M,M],upx,'#EAF2FB',f'm2_{tag}.png'); sheet([M,M,M],upx,'#EAF2FB',f'm3_{tag}.png')
    sheet([W],upx,'#FCEDF1',f'w1_{tag}.png'); sheet([W,W,W],upx,'#FCEDF1',f'w3_{tag}.png'); sheet([M,W],upx,'#F1F0EA',f'mw_{tag}.png')
# composite contact sheet
ims=[Image.open(f) for f in ['m3_26dp_3x.png','w3_26dp_3x.png','mw_34dp_2x.png','m3_26dp_2x.png','w3_26dp_2x.png','m3_14dp_2x.png','w3_14dp_2x.png']]
H=sum(i.height+10 for i in ims); Wd=max(i.width for i in ims)
c=Image.new('RGB',(Wd,H),'white'); y=0
for i in ims: c.paste(i,(0,y)); y+=i.height+10
c.save('contact.png')
big=Image.new('RGB',(1200,450),'white'); big.paste(Image.open('mw_big.png'),(0,0)); big.paste(Image.open('w1_big.png'),(620,0)); big.save('bigview.png')
