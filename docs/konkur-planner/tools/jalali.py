# Jalali <-> Gregorian (algorithm by Borkowski / jdf port)
import datetime
def g2j(gy,gm,gd):
    g_d_m=[0,31,59,90,120,151,181,212,243,273,304,334]
    gy2=gy+1 if gm>2 else gy
    days=355666+(365*gy)+((gy2+3)//4)-((gy2+99)//100)+((gy2+399)//400)+gd+g_d_m[gm-1]
    jy=-1595+(33*(days//12053)); days%=12053
    jy+=4*(days//1461); days%=1461
    if days>365:
        jy+=(days-1)//365; days=(days-1)%365
    if days<186: jm=1+days//31; jd=1+days%31
    else: jm=7+(days-186)//30; jd=1+(days-186)%30
    return jy,jm,jd
def j2g(jy,jm,jd):
    jy+=1595
    days=-355668+(365*jy)+((jy//33)*8)+(((jy%33)+3)//4)+jd+((jm-1)*31 if jm<7 else ((jm-7)*30)+186)
    gy=400*(days//146097); days%=146097
    if days>36524:
        days-=1; gy+=100*(days//36524); days%=36524
        if days>=365: days+=1
    gy+=4*(days//1461); days%=1461
    if days>365:
        gy+=(days-1)//365; days=(days-1)%365
    gd=days+1
    ml=[0,31,29 if ((gy%4==0 and gy%100!=0) or gy%400==0) else 28,31,30,31,30,31,31,30,31,30,31]
    gm=1
    while gm<=12 and gd>ml[gm]: gd-=ml[gm]; gm+=1
    return gy,gm,gd
def jstr_to_date(s):
    y,m,d=map(int,s.split('/')); return datetime.date(*j2g(y,m,d))
def date_to_jstr(dt):
    y,m,d=g2j(dt.year,dt.month,dt.day); return f'{y}/{m:02d}/{d:02d}'
if __name__=='__main__':
    print(date_to_jstr(datetime.date(2026,11,28)), jstr_to_date('1405/09/13').strftime('%A'), jstr_to_date('1406/04/04').strftime('%A'), jstr_to_date('1406/01/07').strftime('%A'))
