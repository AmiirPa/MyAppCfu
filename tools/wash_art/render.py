import arts, palette, cairosvg, io, sys
from PIL import Image, ImageDraw, ImageFont
def svg(name, h, size=240):
    p=palette.pal(h); out=[f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120" width="{size}" height="{size}">']
    for d,fc,sc,sw in arts.ARTS[name]():
        fill=p[fc] if fc else 'none'; st=f' stroke="{p[sc]}" stroke-width="{sw}" stroke-linecap="round" stroke-linejoin="round"' if sc else ''
        out.append(f'<path d="{d}" fill="{fill}"{st}/>')
    out.append('</svg>'); return ''.join(out)
def png(name,h,size=240):
    return Image.open(io.BytesIO(cairosvg.svg2png(bytestring=svg(name,h,size).encode()))).convert('RGBA')
if __name__=='__main__':
    names=list(arts.ARTS); cols=8; s=200
    rows=(len(names)+cols-1)//cols
    sheet=Image.new('RGB',(cols*s,rows*(s+20)),'white'); dr=ImageDraw.Draw(sheet)
    for i,n in enumerate(names):
        h=palette.SUBJ.get(n) or palette.SECT.get(n)
        bg=palette.lerp((255,255,255),palette.rgb(h),0.16)
        x,y=(i%cols)*s,(i//cols)*(s+20)
        dr.rectangle([x,y,x+s-1,y+s+19],fill=bg)
        im=png(n,h,s-10); sheet.paste(im,(x+5,y+5),im); dr.text((x+6,y+s+4),n,fill='black')
    sheet.save('sheet.png'); print(sheet.size)
