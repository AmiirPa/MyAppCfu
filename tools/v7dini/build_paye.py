import json, xml.etree.ElementTree as ET
from common import write_book, fa
import d0_paye, e0_paye, index_de
R='/workspace/work/v7-dini-english/app/src/main/java/com/example/data/'
NOTE='ℹ️ این درس «پایه — تألیفی» است: دانش پایهٔ عمومی برای شروع از منفی صفر، نه متن کتاب درسی؛ تست‌ها و مثال‌ها هم تألیفی‌اند.'
import aistudio_cb0d7c67 as AIS
def apply_aistudio(L):
    """افزوده‌های کامیت cb0d7c67 (AI Studio): فقط فیلدهای خالی؛ برچسب «در کتاب نیست» در tools/notinbook/notinbook.tsv."""
    for l in L:
        P=AIS.PATCH.get(l['id'])
        if not P: continue
        for num,d in P.get('steps',{}).items():
            hit=[st for st in l['steps'] if st.get('t','').strip()==d['title'].strip()]
            if not hit: print('aistudio: step not in source (added later by another tool):',l['id'],num,d['title']); continue
            st=hit[0]
            if 'dia' in d: assert not st.get('d','').strip(),(l['id'],num); st['d']=d['dia']
            if 'tr' in d: assert not st.get('m','').strip(),(l['id'],num); st['m']=d['tr']
        if 'gold' in P: assert not l.get('gold'),l['id']; l['gold']=list(P['gold'])
def prep(mod):
    L=mod.lessons; F=mod.figures
    apply_aistudio(L)
    ids=set()
    for f in F:
        ET.fromstring(f['svg']); assert f['id'] not in ids; ids.add(f['id'])
        l=[x for x in L if x['id']==f['lesson']][0]; assert 0<=f['after']<=len(l['steps']),f['id']
    for k,l in enumerate(L):
        l['found']=True
        if NOTE not in l['steps'][0]['b'] and 'پایه — تألیفی' not in l['steps'][0]['b']: l['steps'][0]['b']+='\n\n'+NOTE
        l['traps'].append('🔰 پایه — تألیفی: این درس پیش‌نیاز است و جزء متن کتاب درسی نیست؛ برای کنکور مستقیم سؤال ندارد، ولی بدون آن درس‌های کتاب فهمیده نمی‌شود.')
        q,o,ci,e=l['mini']; o=list(o); r=o.pop(ci); pos=k%4; o.insert(pos,r); l['mini']=(q,o,pos,e)
        assert len(set(o))==4 and len(l['ex'])>=9,(l['id'],len(l['ex']))
    return L,F
dl,df=prep(d0_paye); el,ef=prep(e0_paye)
write_book(R+'curriculum/Dini0Paye1406.kt','Dini0Paye1406',' * پایه از صفر مطلق — دین و زندگی (پیش از دین ۱): ۵ درس «پایه — تألیفی».\n * دانش پایهٔ عمومی، نه متن کتاب درسی.',dl,'Dini0PayeFigures1406',df,R+'figures/Dini0PayeFigures1406.kt')
write_book(R+'curriculum/English0Paye1406.kt','English0Paye1406',' * پایه از صفر مطلق — انگلیسی (پیش از Vision 1): ۹ درس «پایه — تألیفی».\n * دانش پایهٔ عمومی، نه متن کتاب درسی.',el,'English0PayeFigures1406',ef,R+'figures/English0PayeFigures1406.kt')
st=index_de.load(); st.setdefault('prereq',{})
for L in (dl,el):
    for i,l in enumerate(L):
        st['book'][l['id']]=0
        if i>0: st['prereq'][l['id']]=[[L[i-1]['id'],'درس پایهٔ قبلی همین مسیر «پایه از صفر» را اول بخوان.']]
index_de.save(st)
json.dump({'dini':{i+1:(l['id'],l['title']) for i,l in enumerate(dl)},'english':{i+1:(l['id'],l['title']) for i,l in enumerate(el)}},open('paye_titles.json','w'),ensure_ascii=False)
print(len(dl),len(df),len(el),len(ef))
