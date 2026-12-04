import sys, xml.etree.ElementTree as ET
from common import write_book
import d1_a,d1_b,d1_c,d1_d,d1_e
R='/workspace/work/v7-dini-english/app/src/main/java/com/example/data/'
lessons=d1_a.lessons+d1_b.lessons+d1_c.lessons+d1_d.lessons+d1_e.lessons
figs=d1_a.figures+d1_b.figures+d1_c.figures+d1_d.figures+d1_e.figures
assert [L['num'] for L in lessons]==list(range(1,15)),[L['num'] for L in lessons]
ids=set()
for F in figs:
    ET.fromstring(F['svg']); assert F['id'] not in ids; ids.add(F['id'])
    L=[l for l in lessons if l['id']==F['lesson']][0]; assert 0<=F['after']<=len(L['steps']),F['id']
NOTE='🔄 تغییر کتاب: کتاب دین و زندگی ۱ از چاپ ۱۴۰۴ به بعد بازآرایی شده و ۱۲ درس دارد (مثلاً «قدرت پرواز»، «یاری از دو یار عزیز»، «پیام پوشیدگی»)؛ اما طبق اعلام سنجش (منابع کنکور ۱۴۰۶، مهر ۱۴۰۵) منبع پایهٔ دهم «چاپ ۱۴۰۳» است: همین کتاب ۱۴درسی با کد ۱۱۰۲۰۵ که در سال تحصیلی ۱۴۰۳-۱۴۰۴ خوانده‌ای. درس‌های این برنامه دقیقاً مطابق چاپ ۱۴۰۳ است؛ درس‌های ۹ تا ۱۴ منبع دین اختصاصی فرهنگیان هم هست.'
lessons[0]['steps'][0]['b']+='\n\n'+NOTE
for L in lessons:
    L['traps'].append(NOTE if L['num']==1 else '🔄 تغییر کتاب: شماره و عنوان این درس مطابق چاپ ۱۴۰۳ (۱۴ درس، منبع کنکور ۱۴۰۶) است، نه چاپ‌های ۱۲درسی جدیدتر.')
    assert len(L['ex'])>=6, L['id']
    L['chapter']=1 if L['num']<=8 else 2
    L['chapterTitle']='بخش اول: تفکر و اندیشه' if L['num']<=8 else 'بخش دوم: قدم در راه'
doc=''' * دین و زندگی ۱ (پایهٔ دهم، رشتهٔ ادبیات و علوم انسانی) — چاپ نهم ۱۴۰۳، کد کتاب ۱۱۰۲۰۵ (۱۴ درس)
 * منبع کنکور ۱۴۰۶ (سال تحصیلی ۱۴۰۳-۱۴۰۴ دهم)؛ درس‌های ۹ تا ۱۴ منبع دین اختصاصی فرهنگیان نیز هست.
 * منبع: chap.sch.ir — سامانهٔ کتاب‌های درسی، دفتر تألیف کتاب‌های درسی عمومی و متوسطه نظری.'''
from retro import retrofit
from terms_dini import TERMS
print('terms boxed',retrofit(lessons,TERMS,'dini'))
write_book(R+'curriculum/Dini1Book1403.kt','Dini1Book1403',doc,lessons,'Dini1Figures1403',figs,R+'figures/Dini1Figures1403.kt')
print(len(lessons),'lessons',len(figs),'figures',sum(len(L['ex']) for L in lessons),'examples')
