import sys, glob, importlib, xml.etree.ElementTree as ET, re
from common import write_book, fa
R='/workspace/work/v7-dini-english/app/src/main/java/com/example/data/'
mods=[importlib.import_module(m) for m in ['d2_a','d2_b','d2_c','d2_d','d2_e','d2_f','d2_g'] if glob.glob(m+'.py')]
lessons=sum((m.lessons for m in mods),[]); figs=sum((m.figures for m in mods),[])
nums=[L['num'] for L in lessons]; assert nums==list(range(1,len(nums)+1)),nums
ids=set()
for F in figs:
    ET.fromstring(F['svg']); assert F['id'] not in ids; ids.add(F['id'])
    L=[l for l in lessons if l['id']==F['lesson']][0]; assert 0<=F['after']<=len(L['steps']),F['id']
def chk(t,where):
    assert '{{' not in t and '}}' not in t and '§' not in t and '¶' not in t,(where,'unexpanded',t[:120])
    # Persian text must use Persian ی/ک outside Arabic ayat (ayat are inside ﴿﴾)
    t2=re.sub(r'﴿[^﴾]*﴾','',t)
    assert not re.search(r'[يك]',t2),(where,re.search(r'.{0,20}[يك].{0,20}',t2).group(0))
    assert t2.count('«')==t2.count('»'),(where,'guillemets',t2[:80])
    assert t2.count('(')==t2.count(')'),(where,'parens',t2[:80])
for L in lessons:
    assert len(L['ex'])>=8, (L['id'],len(L['ex']))
    L['chapter']=1 if L['num']<=5 else (2 if L['num']<=15 else 3)
    L['chapterTitle']={1:'بخش اول: نبوت',2:'بخش دوم: امامت',3:'بخش سوم: سبک زندگی'}[L['chapter']]
    L['traps'].append('📘 مبنا: کتاب دین و زندگی ۲ انسانی، چاپ ۱۴۰۴ (۱۸ درس، کد ۱۱۱۲۰۵)؛ شماره‌گذاری درس‌ها با کتاب ریاضی و تجربی فرق دارد.')
from retro import retrofit
from terms_dini import TERMS
print('terms boxed',retrofit(lessons,TERMS,'dini'))
for L in lessons:
    for st in L['steps']:
        from common import expand
        chk(expand(st['b']),(L['id'],st['t'])); chk(st['t'],L['id']); chk(st.get('d',''),L['id'])
    for q,s,t in L['ex']:
        from common import expand
        chk(expand(q),L['id']); chk(expand(s),L['id']); chk(t,L['id'])
    mq,mo,mi,me=L['mini']; chk(mq+' '.join(mo)+me,L['id'])
doc=''' * دین و زندگی ۲ (پایهٔ یازدهم، رشتهٔ ادبیات و علوم انسانی) — چاپ ۱۴۰۴ (سال تحصیلی ۱۴۰۵-۱۴۰۴)، ۱۸ درس
 * منبع کنکور ۱۴۰۶. شناسه‌ها همان شناسه‌های درس‌های قبلی dini2-* است (نسخهٔ قبلی در کتابخانهٔ اختیاری).
 * منبع: chap.sch.ir — کتاب دین و زندگی ۲ انسانی، چاپ ۱۴۰۴ (تأیید کد کتاب: تأیید نشده)'''
write_book(R+'curriculum/Dini2Book1404.kt','Dini2Book1404',doc,lessons,'Dini2Figures1404',figs,R+'figures/Dini2Figures1404.kt')
import index_de
st=index_de.load()
for L in lessons: st['book'][L['id']]=L['num']
index_de.save(st)
mc=[L['mini'][2] for L in lessons]
print(len(lessons),'lessons',len(figs),'figures',sum(len(L['ex']) for L in lessons),'examples; mini positions',{i:mc.count(i) for i in range(4)})
