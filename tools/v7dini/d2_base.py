from common import *
from figs import tree, chain, compare
BOOK2='دین و زندگی ۲ (یازدهم انسانی، چاپ ۱۴۰۴)'
# شناسه‌ها همان شناسه‌های درس‌های قبلی dini2-* (Dini2Part1..4Completion1406) است تا نشانک و پیشرفت حفظ شود.
IDS2=['hedayat-elahi','tadavom-hedayat','akharin-payambar','mojeze-javidan','masouliyat-payambar','pishvaye-osve',
 'emamat-tadavom-resalat','jan-va-janeshin-payambar','vaziyat-mosalamanan-pas-az-rehlat','ehyaye-arzeshhaye-rastin',
 'jahad-dar-rastaye-velayat-zaheri','asr-gheybat-emam-zaman','dar-entezar-zohour','marjaeyat-va-velayat-faqih',
 'rahbari-va-mardom','ezzat-nafs','zaminehaye-peyvand','peyvand-moqaddas']
def base2(num,title,sub,why,prereq,reading,page):
    return dict(id=f'dini2-{num:02d}-{IDS2[num-1]}',subject='dini',order=2000+num,num=num,grade='G11',book=BOOK2,
        badge=f'دین و زندگی ۲ (یازدهم) — درس {fa(num)}',title=f'درس {fa(num)} دین ۲ (یازدهم): {title}',sub=sub,why=why,
        prereq=prereq,reading=reading,page=page)
def intro2(L,sections,extra=''):
    pre='\n'.join('• '+p for p in L['prereq'])
    return dict(t='نقشهٔ درس، پیش‌نیاز و قرائت',
        b=f'🧩 پیش‌نیاز (اول این‌ها را بخوان):\n{pre}\n\n🗺️ بخش‌های این درس به ترتیب کتاب (درس از ص {fa(L["page"])} کتاب):\n'+'\n'.join(f'{fa(i)}. {x}' for i,x in enumerate(sections,1))
          +f'\n\n🎧 قرائت آغاز درس: سورهٔ {ref(*L["reading"])}. طبق «سخنی با دبیران» کتاب، از آیات و ترجمهٔ صفحهٔ قرائت در امتحان کتبی و کنکور سؤال طرح نمی‌شود. '
          '«بیشتر بدانیم»، «پاسخ سؤالات شما»، «دانش تکمیلی»، پاورقی‌ها، «پیشنهاد» و فعالیت‌های واگرا هم سؤال امتحانی ندارند؛ '
          'آیات و احادیث داخل متن درس محتوای آموزشی‌اند و از برداشت و مفهومشان سؤال می‌آید (حفظ عین متن فقط برای آیات و روایات علامت‌دار کتاب لازم است).'
          +(('\n\n'+extra) if extra else ''), d='', m='')
import re as _re
_H=_re.compile(r'[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]')
def _n(s):
    s=_H.sub('',s)
    for a,b in [('ي','ی'),('ى','ی'),('ك','ک'),('أ','ا'),('إ','ا'),('آ','ا'),('ٱ','ا'),('ة','ه'),('ؤ','و'),('ئ','ی'),('ء','')]: s=s.replace(a,b)
    return s
def fr(s,a,frag):
    """fragment of ayah (s,a) given as unvocalized words -> 's:a~i-j' spec for {{Q:...}}"""
    ws=[_n(w) for w in ayah(s,a).split(' ')]; fw=[_n(w) for w in frag.split()]
    for i in range(len(ws)-len(fw)+1):
        if all(fw[k]==ws[i+k] or (len(fw[k])>2 and fw[k] in ws[i+k]) for k in range(len(fw))):
            return f'{a}~{i}-{i+len(fw)}'
    raise ValueError(f'fragment not found {s}:{a} {frag} | {" ".join(ws)}')
_FR=_re.compile(r'\{\{F:(\d+):(\d+):([^|}]*)(\|[^}]*)?\}\}')
def fexp(t):
    return _FR.sub(lambda m:'{{Q:%s:%s%s}}'%(m.group(1),fr(int(m.group(1)),int(m.group(2)),m.group(3)),m.group(4) or ''),t)
def finish(L):
    for st in L['steps']:
        st['b']=fexp(st['b'])
    L['ex']=[(fexp(q),fexp(s),t) for q,s,t in L['ex']]
    return L
