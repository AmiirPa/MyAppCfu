from dsl import *
import math
ARTS={}
def art(name):
    def d(fn): ARTS[name]=fn; return fn
    return d
def back(seed=1, r=44, cx=60, cy=62):
    L=[F(blob(cx,cy,r,seed),'P')]
    rnd=random.Random(seed*7)
    spots=[(18,30),(102,26),(14,92),(106,96),(96,60),(22,60)]
    rnd.shuffle(spots)
    L.append(F(circ(*spots[0],4.5),'M'))
    L.append(F(circ(*spots[1],3),'A'))
    L.append(F(tri(*spots[2],5.5,rnd.choice([-90,30,90])),'M'))
    L.append(F(circ(*spots[3],2.5),'M'))
    return L
def book(cx=60,cy=74,w=40,h=28,fc='W'):
    # open book: two pages
    L=[]
    L.append(FS(f"M{cx},{cy-h/2+4}C{cx-12},{cy-h/2-2} {cx-w+6},{cy-h/2-1} {cx-w},{cy-h/2+2}V{cy+h/2}C{cx-w+8},{cy+h/2-3} {cx-10},{cy+h/2-2} {cx},{cy+h/2+3}Z",fc))
    L.append(FS(f"M{cx},{cy-h/2+4}C{cx+12},{cy-h/2-2} {cx+w-6},{cy-h/2-1} {cx+w},{cy-h/2+2}V{cy+h/2}C{cx+w-8},{cy+h/2-3} {cx+10},{cy+h/2-2} {cx},{cy+h/2+3}Z",fc))
    L.append(FS(f"M{cx-w-4},{cy-h/2+6}V{cy+h/2+5}C{cx-24},{cy+h/2+2} {cx-8},{cy+h/2+4} {cx},{cy+h/2+8}C{cx+8},{cy+h/2+4} {cx+24},{cy+h/2+2} {cx+w+4},{cy+h/2+5}V{cy-h/2+6}",None))
    return L
def lines(x,y,w,n,gap=6,c='M',sw=2.4):
    return [S(line(x,y+i*gap,x+w*(0.75 if i==n-1 else 1),y+i*gap),c,sw) for i in range(n)]

@art('arabic')
def _():
    L=back(3)
    L+= [F(leaf(30,70,26,-140),'M'),F(leaf(90,70,26,-40),'M'),F(leaf(26,82,20,-175),'D'),F(leaf(94,82,20,-5),'D')]
    L+= book(60,76,34,26)
    # ain on right page, ba on left page
    L.append(S("M80,66C74,63 70,67 73,70C75,72 79,71 81,69M81,69C76,72 72,76 74,80C76,84 82,84 85,81",'I',2.6))
    L.append(S("M38,74C38,79 50,79 50,74",'I',2.6)); L.append(F(circ(44,82,1.8),'I'))
    L.append(S("M60,30L60,38M56,34L64,34",'A',2.6))
    L.append(F(circ(48,40,3),'M')); L.append(F(circ(74,36,2.2),'D'))
    return L
@art('history')
def _():
    L=back(5)
    # column
    L.append(FS(rect(54,30,30,7,2),'W')); 
    L.append(FS("M58,37C54,37 52,41 55,44C57,46 60,44 59,41M80,37C84,37 86,41 83,44C81,46 78,44 79,41",None,'I',2.6))
    L.append(FS(rect(57,44,24,44,1),'P'))
    L+= [S(line(63,48,63,85),'M',2.4),S(line(69,48,69,85),'M',2.4),S(line(75,48,75,85),'M',2.4)]
    L.append(FS(rect(52,88,34,6,2),'W'))
    # oil lamp
    L.append(FS("M22,86C22,78 34,76 42,78C48,74 56,72 60,70C58,76 54,82 46,86Z",'M'))
    L.append(FS(rect(28,86,14,4,1),'D'))
    L.append(F("M27,66C24,70 25,74 28,75C31,74 32,70 27,66Z",'A'))
    L.append(S(line(28,75,30,78),'I',2.2))
    return L
@art('math')
def _():
    L=back(7)
    L.append(FS(poly([(24,88),(24,40),(70,88)]),'W'))
    L.append(S(poly([(32,80),(32,60),(51,80)]),'M',2.4))
    L+= [S(line(24,48+i*8,29,48+i*8),'I',2) for i in range(5)]
    L.append(S("M96,34H74L86,52L74,70H96",'I',3.6))
    L.append(FS(circ(88,88,9),'P'))
    L.append(S("M82,88H94M88,82V94",'D',2.6))
    L.append(F(circ(70,28,3),'A'))
    return L
@art('farsi')
def _():
    L=back(11,46)
    L.append(FS(rect(20,96,80,4,2),'D'))
    L+= book(62,66,34,34)
    L.append(FS(rect(36,54,20,22,3),'M'))
    L.append(F(star(46,65,7,3.5,8,0),'W'))
    L+= lines(68,54,20,4)
    # quill & ink
    L.append(FS(rect(16,82,14,12,4),'D'))
    L.append(FS("M24,82C22,66 18,52 10,40C22,48 28,62 26,82Z",'W'))
    L.append(S("M24,80C21,66 17,54 12,44",'I',2))
    return L
@art('fonoon')
def _():
    L=back(13)
    L.append(FS("M30,30H86C92,30 94,36 90,40H36C32,40 30,36 30,30Z",'P'))
    L.append(FS(rect(36,38,50,50,2),'W'))
    L.append(FS("M30,88H86C92,88 94,94 90,98H36C32,98 30,94 30,88Z",'P'))
    L+= lines(44,50,32,5,7)
    L.append(FS("M100,22C88,40 82,60 80,82L86,80C90,60 98,42 100,22Z",'A'))
    L.append(S("M84,78L92,46",'I',2))
    return L
@art('philosophy')
def _():
    L=back(17)
    # lightbulb with spiral thought
    L.append(FS("M60,22C44,22 34,34 34,48C34,58 40,64 46,70C48,72 48,76 48,80H72C72,76 72,72 74,70C80,64 86,58 86,48C86,34 76,22 60,22Z",'W'))
    L.append(FS(rect(48,80,24,8,2),'M')); L.append(FS(rect(51,88,18,6,2),'D'))
    L.append(S("M60,52C56,52 55,46 60,45C66,44 68,52 63,56C57,60 50,55 51,48C52,40 62,37 68,42",'M',2.6))
    for a in (-160,-120,-60,-20): 
        r1,r2=34,42
        L.append(S(line(60+r1*math.cos(math.radians(a)),48+r1*math.sin(math.radians(a)),60+r2*math.cos(math.radians(a)),48+r2*math.sin(math.radians(a))),'A',3))
    return L
@art('sociology')
def _():
    L=back(19)
    def person(x,y,s,c):
        return [FS(circ(x,y,7*s),c),FS(f"M{x-12*s},{y+30*s}C{x-12*s},{y+14*s} {x+12*s},{y+14*s} {x+12*s},{y+30*s}Z",c)]
    L+= person(36,52,0.9,'P')+person(84,52,0.9,'P')+person(60,46,1.1,'M')
    L.append(FS(rect(22,82,76,8,4),'W'))
    L.append(S(arc(60,56,40,200,340),'A',2.6))
    return L
@art('geography')
def _():
    L=back(23)
    L.append(FS(circ(58,62,30),'W'))
    L.append(F("M44,42C50,40 56,46 52,52C48,56 52,62 46,66C40,64 36,56 38,50C40,46 42,44 44,42Z",'M'))
    L.append(F("M64,60C72,56 80,62 78,70C76,78 68,84 62,78C60,72 60,64 64,60Z",'M'))
    L.append(S(ell(58,62,12,30),'I',2)); L.append(S(line(28,62,88,62),'I',2))
    L.append(S(arc(58,62,38,200,250),'D',3))
    L.append(FS("M92,22C84,22 80,28 80,33C80,42 92,52 92,52C92,52 104,42 104,33C104,28 100,22 92,22Z",'A'))
    L.append(F(circ(92,33,4),'W'))
    return L
@art('psychology')
def _():
    L=back(29)
    L.append(FS("M40,96V82C30,76 26,66 28,54C30,36 46,24 62,26C80,28 92,42 90,58C90,62 94,68 96,72C94,74 90,74 90,76V84C90,88 86,90 80,88H72V96Z",'W'))
    L.append(FS(circ(60,54,12),'M'))
    for i in range(8):
        a=math.radians(i*45); L.append(F(circ(60+15*math.cos(a),54+15*math.sin(a),3.4),'M'))
    L.append(F(circ(60,54,5),'W'))
    L.append(F(circ(22,28,4),'A'))
    return L
@art('economics')
def _():
    L=back(31)
    for i,h in enumerate([18,28,40,54]):
        L.append(FS(rect(26+i*16,92-h,11,h,2),'M' if i%2 else 'P'))
    L.append(S("M24,62L44,50L58,56L90,26",'I',3)); L.append(S("M80,26H90V36",'I',3))
    L.append(FS(ell(92,84,12,5),'A')); L.append(FS("M80,84V78A12,5 0 0,1 104,78V84",'A'))
    L.append(FS(ell(92,78,12,5),'A'))
    return L
@art('dini')
def _():
    L=back(37)
    L.append(FS("M30,92V62H90V92Z",'W'))
    L.append(FS("M38,62C38,44 50,34 60,30C70,34 82,44 82,62Z",'M'))
    L.append(S(line(60,30,60,22),'I',2.6))
    L.append(F("M60,10A6,6 0 1,0 64,21A4.6,4.6 0 1,1 60,10Z",'A'))
    L.append(FS("M52,92V78C52,72 68,72 68,78V92",'P'))
    L.append(FS(rect(16,46,8,46,2),'P')); L.append(FS(rect(96,46,8,46,2),'P'))
    L.append(FS(tri(20,40,6),'D',sc='I',w=2)); L.append(FS(tri(100,40,6),'D',sc='I',w=2))
    return L
@art('english')
def _():
    L=back(41)
    L.append(FS("M22,30H70C74,30 76,32 76,36V60C76,64 74,66 70,66H38L28,76V66H22C18,66 16,64 16,60V36C16,32 18,30 22,30Z",'W'))
    L.append(S("M34,58L42,38L50,58M37,51H47",'M',3.2))
    L.append(FS("M56,52H98C102,52 104,54 104,58V80C104,84 102,86 98,86H92V96L82,86H56C52,86 50,84 50,80V58C50,54 52,52 56,52Z",'M'))
    L+= lines(60,64,32,3,7,'W',2.6)
    return L
@art('social_identity')
def _():
    L=back(43)
    L.append(FS(rect(20,34,80,54,6),'W'))
    L.append(FS(circ(42,56,9),'M')); L.append(FS("M28,80C28,68 56,68 56,80Z",'M'))
    L+= lines(64,50,26,4,8)
    L.append(FS(rect(52,26,16,12,3),'A'))
    return L
@art('general_humanities')
def _():
    L=back(47)
    L.append(FS("M60,94C40,80 22,66 22,48C22,36 32,28 42,28C50,28 56,32 60,40C64,32 70,28 78,28C88,28 98,36 98,48C98,66 80,80 60,94Z",'M'))
    L.append(S("M30,58H46L52,46L60,70L66,54H90",'W',3.2))
    L.append(FS(rect(86,18,18,18,4),'W')); L.append(S("M95,22V32M90,27H100",'D',3))
    return L
@art('farhangian')
def _():
    L=back(53)
    L.append(FS(poly([(60,26),(104,44),(60,62),(16,44)]),'M'))
    L.append(FS("M34,52V70C34,76 46,82 60,82C74,82 86,76 86,70V52L60,62Z",'D'))
    L.append(S("M96,48V70",'I',2.6)); L.append(F(circ(96,74,4),'A'))
    L.append(FS(rect(30,88,60,8,3),'W'))
    return L
@art('social_studies')
def _():
    L=back(59)
    L.append(FS("M24,60L46,42L68,60V92H24Z",'W'))
    L.append(FS(poly([(18,62),(46,38),(74,62),(70,66),(46,46),(22,66)]),'M'))
    L.append(FS(rect(40,72,12,20,2),'P'))
    L.append(FS(circ(88,58,16),'M')); L.append(FS(rect(86,70,4,22,1),'D'))
    L.append(FS(rect(14,92,92,5,2),'D'))
    L.append(F(circ(96,24,6),'A'))
    return L
@art('hedyeh')
def _():
    L=back(61)
    L.append(FS(rect(28,54,64,40,4),'M'))
    L.append(FS(rect(24,44,72,14,4),'W'))
    L.append(FS(rect(54,44,12,50,1),'A'))
    L.append(FS("M60,44C48,30 36,36 42,44ZM60,44C72,30 84,36 78,44Z",'A'))
    L.append(F(star(92,24,8,3.5),'A')); L.append(F(star(24,28,5,2.2),'M'))
    return L
@art('payam')
def _():
    L=back(67)
    L.append(FS("M30,30H84V86C84,92 80,96 74,96H30Z",'W'))
    L.append(FS("M22,30C22,24 30,24 30,30V40H22Z",'P'))
    L.append(FS("M74,96C80,96 84,92 84,86H96V90C96,94 92,96 88,96Z",'P'))
    L+= lines(40,46,34,5,8)
    L.append(F("M98,16A9,9 0 1,0 104,31A7,7 0 1,1 98,16Z",'A'))
    return L
@art('quran')
def _():
    L=back(71)
    L.append(FS("M60,88L26,58L32,54L60,78L88,54L94,58Z",'D'))
    L.append(FS("M60,88L36,96L30,90L54,82Z",'D')); L.append(FS("M60,88L84,96L90,90L66,82Z",'D'))
    L.append(FS("M60,74C50,64 40,60 30,62L28,40C40,38 52,44 60,52Z",'W'))
    L.append(FS("M60,74C70,64 80,60 90,62L92,40C80,38 68,44 60,52Z",'W'))
    L.append(F(star(44,52,6,3,8,0),'M')); L.append(F(star(76,52,6,3,8,0),'M'))
    L.append(F(circ(60,24,4),'A'))
    return L
@art('science')
def _():
    L=back(73)
    L.append(FS("M50,26H70V30H66V50L84,84C86,90 82,94 76,94H44C38,94 34,90 36,84L54,50V30H50Z",'W'))
    L.append(F("M44,72H76L82,84C84,88 80,90 76,90H44C40,90 36,88 38,84Z",'M'))
    L.append(F(circ(54,80,3),'W')); L.append(F(circ(66,84,2),'W'))
    L.append(S(ell(94,34,12,5),'D',2.2)); L.append(S("M88,26C96,30 100,38 100,42",'D',2.2))
    L.append(F(circ(94,34,3),'A'))
    return L
@art('tafakkor')
def _():
    L=back(79)
    L.append(FS(circ(50,52,22),'W')); L.append(S(circ(50,52,14),'M',3))
    L.append(FS("M66,68L92,94L98,88L72,62Z",'D'))
    L.append(S("M44,48C44,44 48,42 52,42",'A',3))
    L.append(F(star(94,26,9,3.5,4,0),'A'))
    return L
@art('negaresh')
def _():
    L=back(83)
    L.append(FS(rect(24,24,56,72,4),'W'))
    L+= lines(32,38,40,6,9)
    L.append(FS("M98,30L106,38L64,80L54,84L58,74Z",'A'))
    L.append(FS("M98,30L106,38L102,42L94,34Z",'D'))
    return L
@art('media_environment')
def _():
    L=back(89)
    L.append(FS(rect(20,34,56,40,5),'W'))
    L.append(F(rect(26,40,44,28,3),'P'))
    L.append(F("M30,66L44,50L54,60L60,54L68,66Z",'M'))
    L.append(S("M38,74L34,84M58,74L62,84",'I',2.6))
    L.append(F(leaf(84,92,34,-70,0.42),'M')); L.append(S(leafvein(84,92,34,-70),'D',2))
    L.append(F(leaf(84,92,22,-130,0.42),'D'))
    return L
@art('karfan')
def _():
    L=back(97)
    pts=[]
    for i in range(16):
        r=26 if i%2==0 else 20; a=math.radians(i*22.5)
        pts.append((52+r*math.cos(a),56+r*math.sin(a)))
    L.append(FS(poly(pts),'M')); L.append(FS(circ(52,56,8),'W'))
    L.append(FS("M74,96L96,74C92,66 96,58 104,58L98,66L102,72L108,70C108,78 100,82 94,78L72,100Z",'D'))
    return L
@art('defa')
def _():
    L=back(101)
    L.append(FS("M60,22L94,34V58C94,78 80,92 60,100C40,92 26,78 26,58V34Z",'M'))
    L.append(F("M60,30L86,40V58C86,74 76,84 60,92Z",'D'))
    L.append(S("M46,60L56,70L76,48",'W',4.5))
    return L
@art('honar')
def _():
    L=back(103)
    L.append(FS("M58,26C34,26 18,44 20,64C22,84 40,96 58,94C68,92 66,84 62,80C58,76 62,70 70,72C88,76 100,66 98,52C96,36 80,26 58,26Z",'W'))
    for (x,y,c) in [(40,48,'M'),(56,40,'A'),(74,44,'D'),(36,68,'P')]:
        L.append(FS(circ(x,y,6),c,'I',2))
    L.append(FS("M98,82L106,74L80,96L74,98L76,92Z",'D'))
    return L
@art('study_methods')
def _():
    L=back(107)
    L.append(FS(rect(22,30,60,62,6),'W'))
    L.append(F(rect(22,30,60,14,6),'M')); L.append(F(rect(22,38,60,6),'M'))
    L.append(S("M36,24V36M68,24V36",'I',3))
    for i in range(3):
        L.append(FS(rect(30,52+i*12,7,7,2),'P','I',2))
        L.append(S(line(42,55.5+i*12,70,55.5+i*12),'D',2.4))
    L.append(S("M31,55L33,58L37,52",'I',2.2))
    L.append(FS(circ(88,84,14),'A')); L.append(S("M88,76V84L94,88",'I',2.6))
    return L
@art('unknown')
def _():
    L=back(109); L+=book(60,70,36,30); L+=lines(30,62,20,3); L+=lines(70,62,20,3); return L

# ── scenes ──
@art('today')
def _():
    L=[F(blob(60,64,48,113),'P')]
    L.append(F(circ(88,32,14),'A'))
    for i in range(8):
        a=math.radians(i*45); L.append(S(line(88+19*math.cos(a),32+19*math.sin(a),88+24*math.cos(a),32+24*math.sin(a)),'A',2.6))
    L.append(FS(rect(18,90,84,6,3),'D'))
    L.append(FS(rect(26,78,44,12,3),'M')); L.append(FS(rect(30,66,38,12,3),'W')); L.append(FS(rect(24,56,42,10,3),'D'))
    L.append(S(line(34,72,60,72),'M',2.2))
    L.append(FS("M78,90H96L94,76H80Z",'W'))
    L.append(F(leaf(87,76,18,-110),'M')); L.append(F(leaf(87,76,16,-60),'M')); L.append(F(leaf(87,76,14,-150),'D'))
    L.append(F(tri(18,34,6),'M')); L.append(F(circ(50,26,3),'M'))
    return L
@art('onboard_start')
def _():
    L=[F(blob(60,64,48,117),'P')]
    L.append(S("M20,96C40,90 34,74 54,70C74,66 70,50 88,44",'D',5))
    L.append(S("M20,96C40,90 34,74 54,70C74,66 70,50 88,44",'W',1.6))
    L.append(FS(rect(86,22,3,24,1),'I')); L.append(FS("M89,22H106L100,28L106,34H89Z",'A'))
    L.append(F(circ(20,96,5),'M')); L.append(F(circ(54,70,4),'M'))
    L.append(F(leaf(30,60,16,-120),'M')); L.append(F(leaf(30,60,14,-50),'D')); L.append(S(line(30,60,30,74),'I',2))
    return L
@art('onboard_summit')
def _():
    L=[F(blob(60,64,48,121),'P')]
    L.append(FS(poly([(12,96),(50,36),(70,66),(80,52),(108,96)]),'M'))
    L.append(F(poly([(50,36),(60,52),(54,50),(48,56),(42,49)]),'W'))
    L.append(FS(rect(49,20,2.6,16,1),'I')); L.append(FS("M51.6,20H64L60,24L64,28H51.6Z",'A'))
    L.append(F(circ(96,26,6),'A'))
    return L
@art('onboard_check')
def _():
    L=[F(blob(60,64,48,125),'P')]
    L.append(FS(circ(60,62,32),'W')); L.append(S(circ(60,62,22),'M',4)); L.append(F(circ(60,62,10),'M'))
    L.append(S("M60,62L96,26",'I',3)); L.append(FS(poly([(96,26),(92,18),(102,20),(104,28)]),'A'))
    return L
@art('empty')
def _():
    L=[F(blob(60,66,46,131),'P')]
    L.append(FS(poly([(24,56),(60,44),(96,56),(60,68)]),'W'))
    L.append(FS(poly([(24,56),(60,68),(60,98),(24,86)]),'M'))
    L.append(FS(poly([(96,56),(60,68),(60,98),(96,86)]),'D'))
    L.append(F(star(36,28,7,3,4,0),'A')); L.append(F(star(84,22,5,2,4,0),'M')); L.append(F(circ(62,30,3),'A'))
    return L
@art('complete')
def _():
    L=[F(blob(60,62,48,137),'P')]
    for i in range(12):
        a=math.radians(i*30); L.append(S(line(60+30*math.cos(a),56+30*math.sin(a),60+40*math.cos(a),56+40*math.sin(a)),'A' if i%2 else 'M',3))
    L.append(FS("M42,30H78V48C78,60 70,66 60,66C50,66 42,60 42,48Z",'A'))
    L.append(S("M42,36H32C32,48 38,52 44,52M78,36H88C88,48 82,52 76,52",'I',3))
    L.append(FS(rect(56,66,8,12,1),'D')); L.append(FS(rect(44,78,32,10,3),'M'))
    L.append(F(star(60,46,7,3),'W'))
    return L
@art('planner')
def _():
    L=[F(blob(60,64,48,139),'P')]
    L.append(FS(rect(18,30,62,58,6),'W'))
    L.append(F(rect(18,30,62,14,6),'M')); L.append(F(rect(18,38,62,6),'M'))
    L.append(S("M32,24V36M66,24V36",'I',3))
    for r in range(3):
        for c in range(4):
            L.append(F(rect(26+c*13,52+r*11,8,6,1.5),'D' if (r==1 and c==2) else 'P'))
    L.append(FS(circ(88,80,15),'W')); L.append(S("M88,71V80L95,84",'I',2.6))
    L.append(FS("M98,98H110L108,90H100Z",'D'))
    L.append(F(leaf(104,90,14,-100),'M')); L.append(F(leaf(104,90,12,-50),'M'))
    return L
@art('exams')
def _():
    L=[F(blob(60,64,48,141),'P')]
    L.append(FS(rect(28,26,52,70,5),'W'))
    L.append(FS(rect(44,20,20,12,3),'M'))
    for i in range(3):
        L.append(S("M36,%d l4,4 l7,-8"%(46+i*16),'M' if i<2 else 'P',3))
        L.append(S(line(52,44+i*16,72,44+i*16),'I',2.4))
    L.append(FS("M96,40L104,48L74,92L64,96L66,86Z",'A'))
    return L
@art('flashcards')
def _():
    L=[F(blob(60,64,48,143),'P')]
    L.append(FS("M22,46L72,32L82,70L32,84Z",'M'))
    L.append(FS(rect(36,44,56,40,5),'W'))
    L.append(S(line(46,58,82,58),'I',2.4)); L.append(S(line(46,68,72,68),'M',2.4))
    L.append(S(arc(64,64,40,-60,-10),'D',3)); L.append(FS(tri(100,48,5,60),'D',w=1.5))
    L.append(F(star(26,24,6,2.4,4,0),'A'))
    return L
@art('memorize')
def _():
    L=[F(blob(60,64,48,149),'P')]
    L.append(FS("M56,30C40,30 30,42 30,54C30,62 34,68 38,72V92H66V82H74C78,82 80,80 80,76V68L86,66L80,56C80,42 72,30 56,30Z",'W'))
    L.append(F(star(56,52,10,4.5),'A'))
    L.append(S(arc(56,52,16,180,330),'M',3))
    L.append(F(circ(94,28,4),'M'))
    return L
@art('settings')
def _():
    L=[F(blob(60,64,48,151),'P')]
    for i,(y,k) in enumerate([(40,0.7),(62,0.3),(84,0.55)]):
        L.append(S(line(22,y,98,y),'I',3))
        L.append(FS(circ(22+76*k,y,8),'M' if i!=1 else 'A'))
    return L
@art('progress')
def _():
    L=[F(blob(60,64,48,157),'P')]
    for i,h in enumerate([16,26,36,50]):
        L.append(FS(rect(24+i*18,94-h,12,h,3),'M' if i==3 else 'W'))
    L.append(S("M20,66L44,52L62,58L96,26",'D',3.4)); L.append(S("M84,24H97V37",'D',3.4))
    L.append(F(star(30,30,6,2.5,4,0),'A'))
    return L
@art('streak')
def _():
    L=[F(blob(60,64,46,163),'P')]
    L.append(FS("M60,98C42,98 30,86 30,70C30,54 42,46 46,30C54,38 54,48 56,52C60,44 64,36 62,22C80,34 90,52 90,70C90,86 78,98 60,98Z",'A'))
    L.append(F("M60,94C50,94 44,86 44,78C44,68 52,64 54,56C60,62 62,66 62,70C66,66 68,62 68,58C74,64 76,72 76,78C76,86 70,94 60,94Z",'M'))
    return L
@art('tools')
def _():
    L=[F(blob(60,64,48,167),'P')]
    L.append(FS(rect(20,50,80,42,6),'M'))
    L.append(FS("M44,50V40C44,36 46,34 50,34H70C74,34 76,36 76,40V50",None,'I',3))
    L.append(FS(rect(20,62,80,6),'D',w=2)); L.append(FS(rect(52,58,16,14,3),'W'))
    L.append(F(star(98,28,6,2.5,4,0),'A'))
    return L
@art('profile')
def _():
    L=[F(blob(60,64,46,173),'P')]
    L.append(FS(circ(60,48,16),'W')); L.append(FS("M30,94C30,74 44,66 60,66C76,66 90,74 90,94Z",'M'))
    L.append(F(star(94,28,6,2.5),'A'))
    return L
@art('library')
def _():
    L=[F(blob(60,64,48,179),'P')]
    L.append(FS(rect(16,92,88,6,2),'D'))
    for i,(w,h,c) in enumerate([(12,52,'M'),(10,44,'W'),(14,58,'A'),(10,40,'D'),(12,50,'W')]):
        x=22+sum([12,10,14,10,12][:i])+i*3
        L.append(FS(rect(x,92-h,w,h,2),c))
    L.append(FS("M88,92L96,52L106,54L98,94Z",'M'))
    return L
@art('saved')
def _():
    L=[F(blob(60,64,46,181),'P')]
    L.append(FS("M38,24H82V98L60,82L38,98Z",'M')); L.append(F(star(60,50,10,4.5),'W'))
    return L
@art('review')
def _():
    L=[F(blob(60,64,46,191),'P')]
    L.append(S(arc(60,62,28,200,500-140),'M',6))
    L.append(FS(tri(86,46,8,100),'M',w=2))
    L.append(FS(rect(46,50,28,24,4),'W')); L.append(S(line(52,58,68,58),'I',2.2)); L.append(S(line(52,66,62,66),'D',2.2))
    return L
@art('daily')
def _():
    L=[F(blob(60,64,46,193),'P')]
    L.append(F(circ(60,58,18),'M'))
    for i in range(10):
        a=math.radians(i*36); L.append(S(line(60+24*math.cos(a),58+24*math.sin(a),60+31*math.cos(a),58+31*math.sin(a)),'I',3))
    L.append(FS(rect(26,90,68,6,3),'D'))
    return L
@art('practice')
def _():
    L=[F(blob(60,64,46,197),'P')]
    L.append(FS(circ(60,62,30),'W')); L.append(FS(circ(60,62,20),'M')); L.append(FS(circ(60,62,10),'W')); L.append(F(circ(60,62,4),'A'))
    L.append(S("M60,62L98,24",'I',3)); L.append(FS(poly([(98,24),(92,22),(100,16),(102,28)]),'A',w=2))
    return L
@art('menu')
def _():
    L=[F(blob(60,64,46,199),'P')]
    for r in range(2):
        for c in range(2):
            L.append(FS(rect(28+c*34,30+r*34,26,26,7),['M','A','D','W'][r*2+c]))
    return L
