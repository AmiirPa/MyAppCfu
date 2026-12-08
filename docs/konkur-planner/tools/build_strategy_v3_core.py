import json,datetime,math,sys
sys.path.insert(0,'/workspace/konkur/tools')
from jalali import jstr_to_date,date_to_jstr
D='/workspace/konkur/data/'
books=json.load(open(D+'books.json')); B={b['id']:b for b in books}
exam=json.load(open(D+'exam.json'))
K=json.load(open(D+'src/kanoon_12_ensani_1405_1406.json'))
G12=['riazi12','fonoon12','jameeh12','arabi12','tarikh12','joghrafi12','falsafe12']
GEN12=['farsi12','dini12','english12']
BASE=['riazi10','riazi11','fonoon10','fonoon11','jameeh10','jameeh11','ravan11','arabi10','arabi11','tarikh10','tarikh11','joghrafi10','joghrafi11','mantegh10','falsafe11','eqtesad10']
START=jstr_to_date('1405/09/07')  # Saturday
END_CONS=jstr_to_date('1406/04/11'); END_EST=jstr_to_date('1406/05/30')
def lessons(bid): return [l for l in B[bid]['lessons'] if l.get('konkur_weight',1)!=0 or bid in GEN12]
def pages(bid,ns): return sum(l['pages'] for l in B[bid]['lessons'] if l['n'] in ns)
# weeks
weeks=[];d=START;n=1
while d<=END_EST:
    weeks.append({'week_n':n,'start':d,'end':d+datetime.timedelta(days=6)}); d+=datetime.timedelta(days=7); n+=1
def week_of(dt):
    for w in weeks:
        if w['start']<=dt<=w['end']: return w['week_n']
exams=[dict(e,date=jstr_to_date(e['date_jalali'])) for e in K]
for e in exams: e['week_n']=week_of(e['date'])
# cumulative targets for 12th + general books
def cum_targets(bid,skip_dates=()):
    t=[];cur=0
    for e in exams:
        if e['date_jalali'] in skip_dates: continue
        for it in e['items']:
            if it['book_id']==bid and it['lesson_ns'] and not it['optional_fast_track']:
                m=max(it['lesson_ns'])
                if m>cur: cur=m; t.append((e['week_n'],cur,e['date_jalali']))
    return t
plan={w['week_n']:[] for w in weeks}
def spread(bid,ns,w0,w1,kind,track,src):
    ns=[x for x in ns]
    if not ns: return
    wk=list(range(w0,w1+1)); tot=pages(bid,ns); per=tot/len(wk); acc=0;i=0
    buckets={w:[] for w in wk}
    for x in ns:
        p=pages(bid,[x]); idx=min(len(wk)-1,int((acc+p/2)//per)) if per>0 else 0
        buckets[wk[idx]].append(x); acc+=p
    for w,l in buckets.items():
        if l: plan[w].append({'book_id':bid,'lesson_ns':l,'kind':kind,'track':track,'source':src})
first_target={}
for bid in G12+GEN12:
    t=cum_targets(bid,skip_dates=('1405/09/13',))
    prev_w=1;prev_l=0
    for (w,l,dj) in t:
        ns=[x['n'] for x in B[bid]['lessons'] if prev_l<x['n']<=l]
        kind='catch_up' if prev_l==0 else 'new'
        spread(bid,ns,prev_w,max(prev_w,w),kind,'grade12' if bid in G12 else 'nahaei_general','kanoon:'+dj)
        for x in ns: first_target[(bid,x)]=dj
        prev_w=w+1;prev_l=l
# base track: Kanoon pass B windows
PASSB=['1405/09/27','1405/11/09','1405/11/23','1405/12/07','1405/12/21']
prev_w=1
covered={b:set() for b in BASE}
for dj in PASSB:
    e=[x for x in exams if x['date_jalali']==dj][0]
    for it in e['items']:
        bid=it['book_id']
        if bid in BASE and it['lesson_ns']:
            ns=[x for x in it['lesson_ns'] if x not in covered[bid]]
            covered[bid].update(ns)
            spread(bid,ns,prev_w,e['week_n'],'base_pass','base','kanoon:'+dj)
            for x in ns: first_target.setdefault((bid,x),dj)
    prev_w=e['week_n']+1
# lessons of base books not in pass B -> derived spread over weeks 4..(21 Esfand week)
w_dey=week_of(jstr_to_date('1405/09/28')); w_esf=week_of(jstr_to_date('1405/12/21'))
for bid in BASE:
    rest=[l['n'] for l in B[bid]['lessons'] if l['n'] not in covered[bid] and l.get('konkur_weight',1)!=0]
    if rest:
        spread(bid,rest,w_dey,w_esf,'base_first_pass_extra','base','derived: not in Kanoon pass-B pishravi; tested in Kanoon jambandi 1405/11/02, 1406/01/07, 1406/02/17')
        for x in rest: first_target.setdefault((bid,x),'1406/01/07' if bid in('arabi11','fonoon11') else '1405/11/02')
# review / jambandi items from Kanoon jambandi & nahaei-like & konkur-like exams
for e in exams:
    if e['type_fa'] in ('جمع‌بندی','مشابه امتحان نهایی','مطابق کنکور'):
        for it in e['items']:
            if it['book_id'] and it['book_id'] in B and it['lesson_ns']:
                plan[e['week_n']].append({'book_id':it['book_id'],'lesson_ns':it['lesson_ns'],'kind':'review_for_exam','track':'review','source':'kanoon:'+e['date_jalali']+' '+e['title_fa']})
# post-curriculum weeks: full mocks
w_last_k=week_of(jstr_to_date('1406/04/04'))
for w in weeks:
    if w['week_n']>w_last_k:
        plan[w['week_n']].append({'book_id':None,'lesson_ns':None,'kind':'full_mock_and_error_review','track':'review','source':'derived (standards.json phases.last_30_days)'})
# phases
PH=[('ph1_autumn_progress','1405/09/07','1405/09/27','پیشروی نیم‌سال اول دوازدهم + شروع دور دوم پایه + جمع‌بندی پاییز (۲۰ آذر)'),
('ph2_half1_consolidation','1405/09/28','1405/10/25','تکمیل نیم‌سال اول، آزمون‌های مشابه نهایی (۴ و ۱۱ دی)، امتحانات نوبت اول مدرسه، جمع‌بندی نیم‌سال اول (۲۵ دی)'),
('ph3_half2_progress','1405/10/26','1405/12/21','پیشروی نیم‌سال دوم دوازدهم (۹ و ۲۳ بهمن، ۷ و ۲۱ اسفند) + ادامهٔ دور پایه؛ جمع‌بندی کل پایه ۲ بهمن'),
('ph4_nowruz','1405/12/22','1406/01/20','نوروز: جمع‌بندی کامل دهم و یازدهم (۷ فروردین) و نیم‌سال اول دوازدهم (۲۰ فروردین)'),
('ph5_finish_12th','1406/01/21','1406/02/31','اتمام نیم‌سال دوم دوازدهم (۳ و ۱۷ اردیبهشت) + مرور کامل پایه؛ جمع‌بندی نیم‌سال دوم (۳۱ اردیبهشت)'),
('ph6_nahaei','1406/03/01','1406/03/31','امتحانات نهایی دوازدهم (برآورد ۲ تا ۳۱ خرداد) + آزمون‌های مشابه نهایی (۷ و ۱۴ خرداد)'),
('ph7_konkur_mocks','1406/03/21','1406/04/11','سه آزمون مطابق کنکور (۲۱ و ۲۸ خرداد، ۴ تیر) در همهٔ مؤسسه‌ها؛ هفتهٔ آخر فقط مرور و تنظیم خواب'),
('ph8_extended_if_late_konkur','1406/04/12','1406/05/30','فقط اگر کنکور ۳۰ مرداد باشد: هفته‌ای ۱-۲ آزمون جامع + مرور دفتر خطا')]
def phase_of(dt):
    for p in PH:
        if jstr_to_date(p[1])<=dt<=jstr_to_date(p[2]): return p[0]
    return None
wk_out=[]
kmap={e['week_n']:e for e in exams}
for w in weeks:
    e=kmap.get(w['week_n'])
    wk_out.append({'week_n':w['week_n'],'start_jalali':date_to_jstr(w['start']),'end_jalali':date_to_jstr(w['end']),
      'phase_id':phase_of(w['start']) if phase_of(w['start'])!='ph7_konkur_mocks' or w['end']<=END_CONS else phase_of(w['start']),
      'kanoon_exam_at_end':({'date_jalali':e['date_jalali'],'type_fa':e['type_fa'],'title_fa':e['title_fa']} if e else None),
      'after_conservative_konkur':w['start']>END_CONS,
      'items':plan[w['week_n']]})
json.dump({'weeks':wk_out,'phases':PH,'first_target':{f'{k[0]}#{k[1]}':v for k,v in first_target.items()}},open('/workspace/work/kr/syllabus_tmp.json','w'),ensure_ascii=False,indent=1)
# summary print
for w in wk_out[:12]+wk_out[12:40:4]:
    s=[(i['book_id'],i['lesson_ns'] if i['lesson_ns'] and len(i['lesson_ns'])<6 else ('…%d'%len(i['lesson_ns']) if i['lesson_ns'] else None),i['kind'][:6]) for i in w['items'] if i['kind']!='review_for_exam']
    print(w['week_n'],w['start_jalali'],w['phase_id'],(w['kanoon_exam_at_end'] or {}).get('date_jalali'),s)
missing=[(b,l['n']) for b in G12+BASE for l in B[b]['lessons'] if l.get('konkur_weight',1)!=0 and (b,l['n']) not in first_target]
print('missing',missing)
