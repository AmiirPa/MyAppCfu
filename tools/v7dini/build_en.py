import sys, glob, importlib, xml.etree.ElementTree as ET, re
from common import write_book, fa, expand
R='/workspace/work/v7-dini-english/app/src/main/java/com/example/data/'
mods=[importlib.import_module(m) for m in ['e1_a','e1_b','e2_a','e3_a'] if glob.glob(m+'.py')]
lessons=sum((m.lessons for m in mods),[]); figs=sum((m.figures for m in mods),[])
ids=set()
for F in figs:
    ET.fromstring(F['svg']); assert F['id'] not in ids; ids.add(F['id'])
    L=[l for l in lessons if l['id']==F['lesson']][0]; assert 0<=F['after']<=len(L['steps']),F['id']
def chk(t,where):
    assert '{{' not in t and '}}' not in t and '§' not in t and '¶' not in t,(where,'unexpanded',t[:120])
    t2=re.sub(r'﴿[^﴾]*﴾','',t)
    assert not re.search(r'[يكى]',t2),(where,re.search(r'.{0,20}[يكى].{0,20}',t2).group(0))
    assert t2.count('«')==t2.count('»'),(where,'guillemets',t2[:80])
    assert t2.count('(')==t2.count(')'),(where,'parens',t2[:200])
for L in lessons:
    assert len(L['ex'])>=8, (L['id'],len(L['ex']))
    L['traps'].append(f'📘 مبنا: {L["book"]} — متن رسمی کتاب درسی (chap.sch.ir)؛ تست‌ها و جمله‌های بدون «کتاب:» تألیفی‌اند و سؤال واقعی کنکور نیستند.')
from retro import retrofit
from terms_en import TERMS
print('terms boxed',retrofit(lessons,TERMS,'english'))
for k,L in enumerate(lessons):
    q,o,ci,e=L['mini']; o=list(o); assert len(set(o))==4; r=o.pop(ci); pos=k%4; o.insert(pos,r); L['mini']=(q,o,pos,e)
    for st in L['steps']:
        chk(expand(st['b']),(L['id'],st['t'])); chk(st['t'],L['id']); chk(st.get('d',''),L['id']); chk(st.get('m',''),L['id'])
    for q,s,t in L['ex']:
        chk(expand(q),(L['id'],q[:40])); chk(expand(s),(L['id'],q[:40])); chk(t,(L['id'],q[:40]))
    mq,mo,mi,me=L['mini']; chk(mq+' '.join(mo)+me,L['id'])
    for x in L['keys']+L['traps']+[a+b for a,b in L['gloss']]+[L['title'],L['sub'],L['why']]: chk(x,L['id'])
doc=''' * زبان انگلیسی Vision 1 (دهم، چاپ ۱۴۰۳)، Vision 2 (یازدهم، چاپ ۱۴۰۴)، Vision 3 (دوازدهم، چاپ ۱۴۰۵) — کتاب‌محور، منبع کنکور ۱۴۰۶
 * ۱۰ درس: Vision 1 درس ۱–۴، Vision 2 درس ۱–۳، Vision 3 درس ۱–۳. شناسه‌های تازه en10-NN، en11-NN، en12-NN؛
 * درس‌های تکراری قبلی با نگاشت شناسه در کتابخانهٔ اختیاری‌اند (DiniEnglishBookIndex1406.aliases).
 * منبع: chap.sch.ir — PDF رسمی کتاب‌ها (tools/v7dini/build_en.py)'''
write_book(R+'curriculum/EnglishVisionBook1406.kt','EnglishVisionBook1406',doc,lessons,'EnglishVisionFigures1406',figs,R+'figures/EnglishVisionFigures1406.kt')
import index_de
st=index_de.load()
for L in lessons: st['book'][L['id']]=L['num']
ALIASES={
 'english_10_vision1_lesson1_saving_nature':'en10-01-saving-nature',
 'english_10_vision1_lesson2_wonders_creation':'en10-02-wonders-of-creation',
 'english_10_vision1_lesson3_value_knowledge':'en10-03-value-of-knowledge',
 'eng1406-04-vision1-traveling':'en10-04-traveling-the-world',
 'eng10-vision1-lesson4-travel':'en10-04-traveling-the-world',
 'english_11_vision2_lesson1_healthy_lifestyle':'en11-01-understanding-people',
 'eng11-vision2-lesson1-quantifiers':'en11-01-understanding-people',
 'english_11_vision2_lesson2_gerund_infinitive':'en11-02-healthy-lifestyle',
 'english_11_vision2_lesson3_culture_and_art':'en11-03-art-and-culture',
 'eng11-vision2-lesson3-conditionals1':'en11-03-art-and-culture',
 'eng1406-01-vision3-appreciation':'en12-01-sense-of-appreciation',
 'eng1406-02-vision3-look-it-up':'en12-02-look-it-up',
 'eng1406-03-vision3-renewable-energy':'en12-03-renewable-energy',
 'eng12-vision3-lesson1-2-3-final':'en12-01-sense-of-appreciation',
 # HARD RULE 2026-12-03: درس‌های گرامرِ موضوعیِ هم‌پوشان با درس‌های کتاب (همان مبحث در مسیر اصلی دو بار نیاید)
 'english_01b_nouns_comparatives_adjectives':'en10-02-wonders-of-creation',
 'english_01c_gerund_infinitive_conjunctions':'en11-03-art-and-culture',
 'english_02_grade12_grammar':'en12-01-sense-of-appreciation',
 'english_04_tag_questions_condition_passive':'en12-01-sense-of-appreciation',
 'english_step11_passive_conditionals_relative_tags':'en12-01-sense-of-appreciation',
 'english_full_nahaee_konkoor':'en12-01-sense-of-appreciation',
}
live={L['id'] for L in lessons}
for o,n in ALIASES.items(): assert n in live,(o,n); st['aliases'][o]=n
index_de.save(st)
mc=[L['mini'][2] for L in lessons]
print(len(lessons),'lessons',len(figs),'figures',sum(len(L['ex']) for L in lessons),'examples; mini positions',{i:mc.count(i) for i in range(4)})
