import sys, glob, importlib, xml.etree.ElementTree as ET
from common import write_book
R='/workspace/work/v7-dini-english/app/src/main/java/com/example/data/'
mods=[importlib.import_module(m) for m in ['d3_a','d3_b','d3_c','d3_d','d3_e','d3_f','d3_g'] if glob.glob(m+'.py')]
lessons=sum((m.lessons for m in mods),[]); figs=sum((m.figures for m in mods),[])
nums=[L['num'] for L in lessons]; assert nums==list(range(1,len(nums)+1)),nums
ids=set()
for F in figs:
    ET.fromstring(F['svg']); assert F['id'] not in ids; ids.add(F['id'])
    L=[l for l in lessons if l['id']==F['lesson']][0]; assert 0<=F['after']<=len(L['steps']),F['id']
for L in lessons:
    assert len(L['ex'])>=9, (L['id'],len(L['ex']))
    L['chapter']=1 if L['num']<=6 else 2
    L['chapterTitle']='بخش اول: تفکر و اندیشه' if L['num']<=6 else 'بخش دوم: در مسیر'
    L['traps'].append('📘 مبنا: کتاب دین و زندگی ۳ انسانی، چاپ ۱۴۰۵ (۱۳ درس، کد ۱۱۲۲۰۵)؛ شماره‌گذاری درس‌ها با کتاب ریاضی و تجربی (۱۰ درس) فرق دارد.')
doc=''' * دین و زندگی ۳ (پایهٔ دوازدهم، رشتهٔ ادبیات و علوم انسانی) — چاپ ۱۴۰۵، کد کتاب ۱۱۲۲۰۵ (۱۳ درس)
 * منبع کنکور ۱۴۰۶ (سال تحصیلی ۱۴۰۶-۱۴۰۵).
 * منبع: chap.sch.ir — http://chap.sch.ir/sites/default/files/lbooks/1405-1406/709/C112205.pdf'''
from retro import retrofit
from terms_dini import TERMS
print('terms boxed',retrofit(lessons,TERMS,'dini'))
write_book(R+'curriculum/Dini3Book1405.kt','Dini3Book1405',doc,lessons,'Dini3Figures1405',figs,R+'figures/Dini3Figures1405.kt')
print(len(lessons),'lessons',len(figs),'figures',sum(len(L['ex']) for L in lessons),'examples')
