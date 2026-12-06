# بررسی عددی همهٔ مثال‌های حل‌شدهٔ math2.py و math3.py (هر عدد در متن درس اینجا دوباره حساب می‌شود)
from fractions import Fraction as F
from math import comb, perm, factorial, isclose, sqrt
import itertools
ok=0
def chk(c,msg):
    global ok
    assert c, msg; ok+=1
# ---------- ریاضی ۲ فصل ۱ درس ۱
imp=lambda p,q: (not p) or q
iff=lambda p,q: p==q
chk(2**3==8 and 2**4==16,'rows')
# (p⇒q)≡(~p∨q), (p⇒q)≡(~q⇒~p), دمورگان
for p,q in itertools.product([True,False],repeat=2):
    chk(imp(p,q)==((not p) or q),'impl'); chk(imp(p,q)==imp(not q,not p),'contra')
    chk((not(p or q))==((not p) and (not q)),'dm1'); chk((not(p and q))==((not p) or (not q)),'dm2')
    chk(iff(p,q)==(imp(p,q) and imp(q,p)),'iff')
    chk((p or (p and q))==p,'absorb')
# p درست، q نادرست، r دلخواه
for r in [True,False]:
    p,q=True,False
    chk(((p or q) or r)==True,'ex: (p∨q)∨r=T')
    chk((imp(p,q) and r)==False,'(p⇒q)∧r=F')
    chk(imp(imp(r,p),q)==False,'(r⇒p)⇒q=F')
    chk(imp(p and q, r)==True,'(p∧q)⇒r=T')
    chk(((not p) or q) == False,'~p∨q=F')
# نمونه‌ها: «اگر 3²=6 آنگاه 5 اول است» درست (انتفای مقدم)
chk(imp(3**2==6, True),'vacuous'); chk(imp(17 in [17], 18 in [2,3,5,7,11,13,17,19])==False,'17⇒18 prime F')
chk(imp(2**4==4**2, 3**2<2**3)==False,'2^4=4^2 ⇒ 3^2<2^3 is F')  # کتاب: «اگر 2^4=4^2 آنگاه 3^2<2^3» — 9<8 نادرست ⇒ گزاره نادرست
# ---------- درس ۲ استدلال
x=F(36); chk(x+x+x/2+x/4+1==100,'ma va ma: 11x/4+1=100 → x=36')
chk(F(11,4)*36+1==100,'11x/4')
for x in [4,6]: chk(x*F(x,2)+12==5*x,'sheikh bahai')
chk(sorted([4,6])==[4,6] and 4+6==10 and 4*6==24,'x^2-10x+24')
# سه لیوان: s=1، هر حرکت s را به اندازهٔ زوج تغییر می‌دهد ⇒ فرد می‌ماند
for s0 in [1,3]:
    reach=set([s0]); frontier=[s0]
    for _ in range(10):
        nf=[]
        for s in frontier:
            for ds in (-2,0,2):
                t=s+ds
                if 0<=t<=3 and t not in reach: reach.add(t); nf.append(t)
        frontier=nf
    chk(0 not in reach,'glasses invariant')
# n زوج ⇒ n² زوج (عکس نقیض): n=2k+1 ⇒ n²=2(2k²+2k)+1
for k in range(-5,6): n=2*k+1; chk(n*n==2*(2*k*k+2*k)+1,'odd square')
# خطای ضرب نامساوی در c: a=1,b=2,c=-1
chk(5>3 and not(-5>-3),'counterexample a=5,b=3,c=-1')
chk(3*-2 > 5*-2 and 3<5,'mult by negative flips')
# 10% فروش = سود: x/10 = x−y → y = 0.9x ؛ x=200 ⇒ y=180
chk(F(200,10)==200-180,'profit')
# مستطیل: طول و عرض دو برابر ⇒ مساحت ۴ برابر
chk((2*3)*(2*5)==4*(3*5),'area x4')
# ---------- فصل ۲ درس ۱
f=lambda x:2*x*x+1; chk([f(-1),f(1),f(2)]==[3,3,9],'f(x)=2x^2+1 on A')
# پارکینگ سه‌شنبه: 8 ساعت ×500 + 4 ساعت ×1500
chk(8*500+4*1500==10000,'tuesday revenue per one car each hour')
# چهارشنبه: C(n)=0 n<=6 ; (n-6)*500 n=7..12
C=lambda n: 0 if n<=6 else (n-6)*500
chk([C(n) for n in range(7,13)]==[500,1000,1500,2000,2500,3000],'wed')
chk(sum(C(n) for n in range(1,13))==10500,'wed sum')
# تابع ثابت {(2,b),(a,4),(7,a+b)} ⇒ b=4، a+b=4 ⇒ a=0 ؛ دامنه ۳ عضوی: 2,0,7 متمایز ✓
a,b=0,4; chk(b==4 and a+b==4 and len({2,a,7})==3,'const')
# همانی {(a,1),(b,2),(c,5)} ⇒ میانگین 8/3
chk(F(1+2+5,3)==F(8,3),'identity mean')
# چندضابطه‌ای: f(x)=x+1 (−1≤x<3)، x−1 (3≤x≤6) ⇒ f(2)=3، f(3)=2، f(6)=5
g=lambda x: x+1 if -1<=x<3 else (x-1 if 3<=x<=6 else None)
chk((g(2),g(3),g(6),g(-1))==(3,2,5,0),'piecewise')
# تمرین ۱۱ کتاب (قطعات): x<-1 → x² ؛ −1≤x≤2 → 5 ؛ x>2 → x
# ---------- درس ۲
import math
fl=math.floor
chk([fl(2.7),fl(-2.7),fl(2),fl(-0.07),fl(-0.7),fl(0.7),fl(-2.2),fl(-math.pi),fl(-3.2)]==[2,-3,2,-1,-1,0,-3,-4,-4],'floors')
chk(fl(3.99)==3 and fl(math.pi)==3 and fl(-4.2)==-5 and fl(4.2)==4 and fl(-1.2)==-2,'floors2')
chk(fl(2.3)+fl(-2.3)==-1 and fl(2)+fl(-2)==0,'[x]+[-x]')
chk(fl(3*F(1,3))==1 and fl(3*F(2,3))==2 and fl(3*F(1,2))==1,'[3x]')
sgn=lambda x:(x>0)-(x<0); chk((sgn(-3),sgn(0),sgn(5))==(-1,0,1),'sign')
chk(abs(1200)==1200 and abs(-1200)==1200,'abs walk')
# |2x−6| : x=3 ⇒0 ، x=0 ⇒6 ، x=5 ⇒4
h=lambda x: abs(2*x-6); chk((h(3),h(0),h(5))==(0,6,4),'abs 2x-6')
# جریمهٔ پل: |m| میلیون، 4 میلیون ⇒ m=±4 ماه از تیر 95 ⇒ اسفند 94 و آبان 95
months=['فروردین','اردیبهشت','خرداد','تیر','مرداد','شهریور','مهر','آبان','آذر','دی','بهمن','اسفند']
i=months.index('تیر'); chk(months[(i+4)%12]=='آبان' and months[(i-4)%12]=='اسفند','bridge months')
# مالیات پلکانی (فرضی): تا ۱٬۳۰۰٬۰۰۰ معاف، ۱۰٪ تا ۲٬۵۰۰٬۰۰۰، ۱۵٪ تا ۴٬۵۰۰٬۰۰۰
def tax(s):
    t=0
    br=[(1300000,0),(2500000,F(10,100)),(4500000,F(15,100)),(10**12,F(20,100))]
    lo=0
    for hi,rate in br:
        if s>lo: t+= (min(s,hi)-lo)*rate
        lo=hi
    return t
chk(tax(1200000)==0 and tax(2400000)==110000 and tax(6000000)==120000+300000+300000,'tax')
# برق: فرضی ۱۰۰ اول ×۵۰۰، ۱۰۰ بعدی ×۷۰۰، بقیه ×۱۲۰۰ ؛ مصرف ۲۴۰
chk(100*500+100*700+40*1200==168000,'electric')
# ---------- درس ۳
f1=lambda x:x*x-1; f2=lambda x:x+1
chk(f1(2)+f2(2)==6 and f1(2)-f2(2)==0 and f2(2)-f1(2)==0 and f1(2)*f2(2)==9 and F(f1(2),f2(2))==1 and F(f2(2),f1(2))==1,'tree x=2')
fset={1:2,-3:4,3:5,7:-1}; gset={2:1,3:-1,7:2}
D=set(fset)&set(gset); chk(D=={3,7},'Df∩Dg')
chk({x:fset[x]+gset[x] for x in D}=={3:4,7:1},'f+g book')
chk({x:fset[x]*gset[x] for x in D}=={3:-5,7:-2},'f*g')
chk({x:F(fset[x],gset[x]) for x in D}=={3:-5,7:F(-1,2)},'f/g')
f={-1:3,4:-1,2:0}; g={-1:2,3:-1,2:5}
D2=set(f)&set(g); chk(D2=={-1,2},'kar dar kelas 2')
chk({x:f[x]+g[x] for x in D2}=={-1:5,2:5},'f+g 2'); chk({x:f[x]*g[x] for x in D2}=={-1:6,2:0},'f*g 2')
chk({x:F(f[x],g[x]) for x in D2 if g[x]!=0}=={-1:F(3,2),2:0},'f/g 2')
chk({x:F(g[x],f[x]) for x in D2 if f[x]!=0}=={-1:F(2,3)},'g/f 2 (x=2 حذف)')
# هولدینگ: سود A = (−2x²+16x) − (8x+6) = −2x²+8x−6 ؛ B = (−x²+12x)−(2x+9) = −x²+10x−9
# سود کل (x تن در هر دو کارخانه) = −3x²+18x−15 ؛ بیشینه در x=3 ⇒ 12
P_=lambda x: -3*x*x+18*x-15
chk(P_(3)==12 and all(P_(3)>=P_(F(k,10)) for k in range(0,100)),'holding max')
chk((-2*9+16*3)-(8*3+6)==0 and (-9+36)-(6+9)==12,'A,B at 3')
# دامنهٔ f/g: f(x)=x+1, g(x)=x−2 ⇒ ℝ−{2}
# ---------- فصل ۳ درس ۱
inc=[20,25,30,30,35,40,45,50,60,165]
mean=F(sum(inc),len(inc)); med=F(inc[4]+inc[5],2)
chk(mean==50 and med==F(75,2),'income mean/median')
chk(mean/2==25 and med/2==F(75,4),'poverty lines 25 & 18.75')
cpi=F(1500*200+70000*80,1000*200+50000*80)*100
chk(round(float(cpi),1)==140.5 and round(float(cpi)/100,3)==1.405,'CPI ≈140.5')
chk(F(1500*200+70000*80,1)==5900000 and 1000*200+50000*80==4200000,'cpi parts')
# تورم: شاخص 140.5 نسبت به 100 ⇒ 40.5٪ ؛ از 120 به 150 ⇒ 25٪
chk(round(float(cpi-100),1)==40.5,'inflation from base ≈40.5');chk(F(150-120,120)*100==25,'inflation 25')
# بیکاری: 200 جویا، 1200 شاغل ⇒ 200/1400 ≈ 14.29٪
u=F(200,1400)*100; chk(round(float(u),2)==14.29,'unemp')
# برای ۵٪: جویا = 0.05×1400 = 70 ⇒ ایجاد 130 شغل
chk(F(5,100)*1400==70 and 200-70==130,'jobs 130')
# BMI = 72/1.8² ≈ 22.2
chk(round(72/1.8**2,1)==22.2,'bmi')
# خوانایی: 0.4×(8+20)=11.2
chk(F(4,10)*(8+20)==F(56,5),'readability 11.2')
# خط فقر بین‌المللی 1.25 دلار در روز، خانوار 6 نفره، 30 روز ⇒ 225 دلار
chk(F(125,100)*6*30==225,'intl poverty 225')
# میانگین درآمد 35 میلیون ⇒ خط فقر 17.5
chk(F(35,2)==F(35,2),'35/2')
# ---------- درس ۲ (برای مطالعه): درون‌یابی (9,350)-(11,750) در 10
m=F(750-350,11-9); chk(m==200 and 350+m*(10-9)==550,'interp 550')
# برون‌یابی: خط از میانگین (3,15) به (5,19): شیب 2 ⇒ y=2x+9 ⇒ x=6 ⇒ 21
chk(F(19-15,5-3)==2 and 2*6+9==21 and 2*3+9==15,'extrap 21')
# دمای بدن: (1,38.4)-(3,37.2) در 2 ⇒ 37.8
chk(isclose(38.4+(37.2-38.4)/2,37.8),'temp')
# خطای درون‌یابی |واقعی − درون‌یابی| : 600 واقعی ⇒ 50
chk(abs(600-550)==50,'err')
print('math2 OK',ok)
# ================= ریاضی ۳ =================
ok3=ok
chk(4+5+3==12 and 7+8==15 and 7*8==56 and 2*3==6,'sum/product rule')
chk(factorial(6)==720 and factorial(4)*2==48 and factorial(5)//factorial(3)==20 and factorial(10)//factorial(7)==720,'factorials')
digits=[0,1,2,3,4,5]
five=[p for p in itertools.permutations(digits,5) if p[0]!=0]
chk(len(five)==600,'600'); chk(len([p for p in five if p[-1]%2])==288,'odd 288')
chk(len([p for p in five if p[-1]%2==0])==312,'even 312'); chk(len([p for p in five if p[-1] in (0,5)])==216,'mult5 216')
chk(perm(7,3)==210 and comb(7,3)==35 and comb(9,6)==84 and comb(8,3)==56 and comb(9,3)==84,'P,C')
chk(comb(5,2)*comb(4,1)==40,'2 red 1 blue')
chk(perm(10,2)==90,'home-away 90')
chk(perm(9,5)==15120,'9 digits 5-digit')
chk(comb(12,3)==220 and comb(12,2)==66,'circle points triangles 220 chords 66')
chk(7*2*3==42,'cars 42')
# احتمال
chk(2**2==4 and 2**3==8 and 6*2==12 and 36==6*6,'spaces')
D=[1,2,3,4,5,6]; pr=lambda k:k in (2,3,5)
chk([x for x in D if x%2==0 and pr(x)]==[2],'even&prime');chk([x for x in D if x%2==0 or pr(x)]==[2,3,4,5,6],'even|prime')
chk([x for x in D if x%2==0 and not pr(x)]==[4,6] and [x for x in D if pr(x) and x%2]==[3,5],'diff')
two=list(itertools.product(D,D))
A=[t for t in two if 5 in t]; B=[t for t in two if sum(t)==6]
chk(sorted(set(A)&set(B))==[(1,5),(5,1)] and len(A)==11 and len(B)==5,'A∩B')
chk(F(len([t for t in two if sum(t)==7]),36)==F(1,6),'sum7')
chk(len([t for t in two if t[0]==t[1] or sum(t)==4])==8,'same or sum4 = 8')
cd=list(itertools.product(D,'رپ'))
chk(F(len([t for t in cd if t[0]%2==0]),12)==F(1,2),'die even')
chk(F(len([t for t in cd if t[0]%2==0 or t[1]=='ر']),12)==F(3,4),'even or ro')
chk(F(len([t for t in cd if t[0]%2 and t[1]=='پ']),12)==F(1,4),'odd and posht')
chk(F(1,12**5)==F(1,248832) and F(12,12**5)==F(1,20736) and F(perm(12,5),12**5)==F(55,144),'birth months')
chk(F(3,8)+F(5,8)==1,'pencil')
nS=comb(10,3); chk(nS==120,'120')
chk(F(comb(4,3)*2,nS)==F(1,15),'same color 1/15')
chk(F(4*4*2,nS)==F(4,15),'all different 4/15')
chk(F(comb(4,2)*comb(6,1)+comb(4,3),nS)==F(1,3),'at least 2 red')
chk(1-F(comb(4,3),nS)==F(29,30),'at most 2 blue')
chk(F(comb(12,3),comb(17,3))==F(11,34),'apples')
chk(round(1-0.01,2)==0.99,'kiarash')
# دو دختر/سه فرزند: |S|=8 ، همه هم‌جنس 2
kids=list(itertools.product('دپ',repeat=3)); chk(len(kids)==8 and len([k for k in kids if len(set(k))==1])==2,'kids')
chk(F(len([k for k in kids if k.count('د')>=2]),8)==F(1,2),'at least two girls 1/2')
# چرخهٔ آمار
h=[1,2,2,3,3,4,30]; chk(F(sum(h),7)==F(45,7) and round(45/7,2)==6.43 and sorted(h)[3]==3,'tv mean/median')
chk(F(3-1,1)*100==200 and F(84-70,70)*100==20,'200% vs 20%')
chk(F(54,360)*100==15 and F(90,360)*100==25 and F(360-54-90,360)*100==60,'pie')
# مدل‌سازی و دنباله
lt=lambda t: 1 if 0<=t<25 else (2 if 25<=t<30 else (3 if 30<=t<45 else None))
chk((lt(0),lt(27),lt(30),lt(44.9))==(1,2,3,3),'traffic light')
k=[2**(n-1) for n in range(1,8)]; chk(k==[1,2,4,8,16,32,64],'khayyam')
chk([3*n+1 for n in range(1,6)]==[4,7,10,13,16] and [3*n-2 for n in range(1,6)]==[1,4,7,10,13] and [n*n-1 for n in range(1,6)]==[0,3,8,15,24],'formulas')
chk([3**n for n in range(1,6)]==[3,9,27,81,243],'3^n')
fib=[1,1]; [fib.append(fib[-1]+fib[-2]) for _ in range(5)]; chk(fib==[1,1,2,3,5,8,13],'fib')
a=[1]; [a.append(a[-1]+n) for n in range(1,5)]; chk(a==[1,2,4,7,11],'a_{n+1}=a_n+n')
P_=[F(250)]; [P_.append(F(9,10)*P_[-1]+15) for _ in range(5)]
chk(P_[1]==240 and P_[2]==231 and round(float(P_[5]),3)==209.049,'lake')
b=[2.0]; [b.append((b[-1]+2/b[-1])/2) for _ in range(3)]
chk(b[1]==1.5 and abs(b[2]-1.416667)<1e-5 and abs(b[3]-1.414216)<1e-5,'babylon')
# حسابی
chk(60+90*1==150 and 60+90*2==240 and 60+90*10==960,'train')
chk([2+3*(n-1) for n in range(1,6)]==[2,5,8,11,14] and [4-3*(n-1) for n in range(1,6)]==[4,1,-2,-5,-8],'tables')
chk(250-15*8==130,'aspirin 8h')
chk(30-0.5*57==1.5 and F(58,2)*(F(30)+F(3,2))==F(1827,2) and F(1827,2)/2==F(1827,4) and 456<1827/4<457,'qanat 913.5 m, 457 days')
n_=(199+1)//5+1; chk(n_==41 and -1+5*40==199 and F(41,2)*(-1+199)==4059,'sum -1..199')
chk(F(10,2)*(2*-2+9*5)==205,'S10=205')
chk(sum(2*k-1 for k in range(1,31))==900,'30 odd')
chk(F(20,2)*(30+3*19)==870 and 20*20+9*20-580==0,'cinema 20 rows')
chk(-5+8*70==555,'term 71')
d_=F(92-52,19-11); a1_=52-10*d_; chk(d_==5 and a1_==2 and a1_+29*d_==147,'a30=147')
chk((125-45)//10+1==9 and F(9,2)*(125+45)==765,'ladder')
chk([3+2*(n-1) for n in (1,2,3)]==[3,5,7],'2n+1')
# هندسی
chk([2*3**(n-1) for n in range(1,6)]==[2,6,18,54,162],'2,6,18')
v=lambda n: 96000000*F(9,10)**n; chk(v(1)==86400000 and v(2)==77760000 and v(3)==69984000,'fridge')
chk(100*F(1,2)**2==25 and 100*F(1,2)**3==F(25,2),'half-life')
S=lambda n: 160*(1-F(1,2)**n); chk(S(1)==80 and S(2)==120 and S(3)==140 and S(6)==F(315,2),'antibiotic S6=157.5')
chk(F(2*(1-3**5),1-3)==242,'S5=242')
chk(6*6==4*9,'geo mean 6'); x=-4; chk((x+2)**2==x*(x+3) and [x+3,x+2,x]==[-1,-2,-4],'x=-4')
chk(round(15000*0.85**5,1)==6655.6,'meteor')
chk(2**10==1024 and sum(2**k for k in range(1,11))==2046,'ancestors')
# ریشه و توان گویا
chk(2**4==16 and (-2)**5==-32 and 2**6==64,'roots')
chk(round(2**0.5,3)==1.414 and round(2**0.25,3)==1.189 and round(2**(1/3),2)==1.26,'bacteria')
chk(round(8**(2/3),9)==4 and round(32**(3/5),9)==8 and abs(125**(-1/3)-0.2)<1e-12 and abs(0.001**(1/3)-0.1)<1e-12,'rational powers')
chk(abs(5**0.5-(5**2)**0.25)<1e-12 and abs(5**0.5-(5**3)**(1/6))<1e-12,'equal')
chk(abs(3**0.5*3**(1/3)*3**(1/6)-3)<1e-12,'3')
chk(round((3*(32/3))/(4)**1,9)==8 and round(8**(1/3),9)==2,'sphere r=2')
chk((144+16+9)==169 and round(3**0.5,3)==1.732,'box 13, √3')
# تابع نمایی
chk(3**8==6561 and 3**16==43046721,'game')
chk(round(2**-1.5,3)==0.354 and round(2**-0.5,3)==0.707 and round(3**-0.5,3)==0.577 and round(3**1.5,3)==5.196 and round(3**-2,3)==0.111,'tables')
chk(10000000*F(114,100)==11400000 and 10000000*F(114,100)**2==12996000 and round(10000000*F(114,100)**6)==21949726,'ehsan')
chk(round(40000000*0.99**18)==33380550,'population (کتاب: ۳٬۳۳۸٬۶۰۰ چاپ شده)')
chk(round(1000000*1.06**10)==1790848,'city')
chk(2**11==2048 and 2**8==256,'stem')
chk(F(1,2)**3==F(1,8),'fold')
print('math3 OK', ok-ok3)
# تکمیلی (مینی‌چک‌ها و بقیه)
chk(7+19*4==83 and 7+20*4==87,'mini a20')
chk(81*F(1,3)**5==F(1,3),'mini geo')
chk(6561**2==43046721,'3^16')
chk(perm(6,2)==30 and comb(6,2)==15,'mini president')
chk((3*2)*0+(-2)+(-1)+F(3,2)==F(-3,2),'mini floor/sign/abs: [-1.5]+sign+|.| = -1.5')
chk(1-F(15,100)==F(85,100),'meteor r')
print('ALL OK', ok)
