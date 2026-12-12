import math, random
def f(v): 
    s=('%.1f'%v).rstrip('0').rstrip('.'); return s if s not in ('-0','') else '0'
def circ(cx,cy,r):
    return f"M{f(cx-r)},{f(cy)}A{f(r)},{f(r)} 0 1,1 {f(cx+r)},{f(cy)}A{f(r)},{f(r)} 0 1,1 {f(cx-r)},{f(cy)}Z"
def ell(cx,cy,rx,ry):
    return f"M{f(cx-rx)},{f(cy)}A{f(rx)},{f(ry)} 0 1,1 {f(cx+rx)},{f(cy)}A{f(rx)},{f(ry)} 0 1,1 {f(cx-rx)},{f(cy)}Z"
def rect(x,y,w,h,r=0):
    if r<=0: return f"M{f(x)},{f(y)}H{f(x+w)}V{f(y+h)}H{f(x)}Z"
    r=min(r,w/2,h/2)
    return (f"M{f(x+r)},{f(y)}H{f(x+w-r)}A{f(r)},{f(r)} 0 0,1 {f(x+w)},{f(y+r)}V{f(y+h-r)}"
            f"A{f(r)},{f(r)} 0 0,1 {f(x+w-r)},{f(y+h)}H{f(x+r)}A{f(r)},{f(r)} 0 0,1 {f(x)},{f(y+h-r)}V{f(y+r)}A{f(r)},{f(r)} 0 0,1 {f(x+r)},{f(y)}Z")
def poly(pts,close=True):
    s="M"+" L".join(f"{f(x)},{f(y)}" for x,y in pts)
    return s+("Z" if close else "")
def line(x1,y1,x2,y2): return f"M{f(x1)},{f(y1)}L{f(x2)},{f(y2)}"
def smooth(pts,close=True,t=0.5):
    n=len(pts); out=f"M{f(pts[0][0])},{f(pts[0][1])}"
    rng=range(n) if close else range(n-1)
    for i in rng:
        p0=pts[(i-1)%n] if (close or i>0) else pts[i]
        p1=pts[i]; p2=pts[(i+1)%n]
        p3=pts[(i+2)%n] if (close or i+2<n) else p2
        c1=(p1[0]+(p2[0]-p0[0])*t/3,p1[1]+(p2[1]-p0[1])*t/3)
        c2=(p2[0]-(p3[0]-p1[0])*t/3,p2[1]-(p3[1]-p1[1])*t/3)
        out+=f"C{f(c1[0])},{f(c1[1])} {f(c2[0])},{f(c2[1])} {f(p2[0])},{f(p2[1])}"
    return out+("Z" if close else "")
def blob(cx,cy,r,seed=1,k=9,amp=0.12):
    rnd=random.Random(seed); pts=[]
    for i in range(k):
        a=2*math.pi*i/k; rr=r*(1+rnd.uniform(-amp,amp))
        pts.append((cx+rr*math.cos(a),cy+rr*math.sin(a)*0.92))
    return smooth(pts,True,0.9)
def leaf(x,y,L,ang,w=0.38):
    a=math.radians(ang); dx,dy=math.cos(a),math.sin(a); nx,ny=-dy,dx
    tx,ty=x+dx*L,y+dy*L; mx,my=x+dx*L*0.5,y+dy*L*0.5
    return (f"M{f(x)},{f(y)}Q{f(mx+nx*L*w)},{f(my+ny*L*w)} {f(tx)},{f(ty)}"
            f"Q{f(mx-nx*L*w)},{f(my-ny*L*w)} {f(x)},{f(y)}Z")
def leafvein(x,y,L,ang):
    a=math.radians(ang); return line(x,y,x+math.cos(a)*L*0.8,y+math.sin(a)*L*0.8)
def star(cx,cy,r1,r2,n=5,rot=-90):
    pts=[]
    for i in range(2*n):
        r=r1 if i%2==0 else r2; a=math.radians(rot+180*i/n)
        pts.append((cx+r*math.cos(a),cy+r*math.sin(a)))
    return poly(pts)
def tri(cx,cy,r,rot=-90):
    return poly([(cx+r*math.cos(math.radians(rot+120*i)),cy+r*math.sin(math.radians(rot+120*i))) for i in range(3)])
def arc(cx,cy,r,a0,a1):
    x0,y0=cx+r*math.cos(math.radians(a0)),cy+r*math.sin(math.radians(a0))
    x1,y1=cx+r*math.cos(math.radians(a1)),cy+r*math.sin(math.radians(a1))
    large=1 if (a1-a0)%360>180 else 0
    return f"M{f(x0)},{f(y0)}A{f(r)},{f(r)} 0 {large},1 {f(x1)},{f(y1)}"
# Layer: (d, fill, stroke, sw)  colors: I ink, M mid, P pale, W paper, A accent, D deep(mid dark)
def F(d,c): return (d,c,None,0)
def S(d,c='I',w=3): return (d,None,c,w)
def FS(d,fc,sc='I',w=3): return (d,fc,sc,w)
