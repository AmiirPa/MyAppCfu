import re,json,sys
SRC='/workspace/work/kr/ghalamchi-exams-12-ensani.txt'
books=json.load(open('/workspace/konkur/data/books.json'))
B={b['id']:b for b in books}
fa2en=str.maketrans('۰۱۲۳۴۵۶۷۸۹','0123456789')
NAMES=[('ریاضی و آمار ۱','riazi10'),('ریاضی و آمار ۲','riazi11'),('ریاضی و آمار ۳','riazi12'),
('علوم و فنون ادبی ۱','fonoon10'),('علوم و فنون ادبی ۲','fonoon11'),('علوم و فنون ادبی ۳','fonoon12'),
('جامعه‌شناسی ۱','jameeh10'),('جامعه‌شناسی ۲','jameeh11'),('جامعه‌شناسی ۳','jameeh12'),
('روان‌شناسی','ravan11'),('عربی ۱','arabi10'),('عربی ۲','arabi11'),('عربی ۳','arabi12'),
('تاریخ ۱','tarikh10'),('تاریخ ۲','tarikh11'),('تاریخ ۳','tarikh12'),
('جغرافیا ۱','joghrafi10'),('جغرافیا ۲','joghrafi11'),('جغرافیا ۳','joghrafi12'),
('منطق','mantegh10'),('فلسفه ۱','falsafe11'),('فلسفه ۲','falsafe12'),('اقتصاد','eqtesad10'),
('فارسی ۳','farsi12'),('دین و زندگی ۳','dini12'),('زبان ۳','english12'),('آرایه‌های ادبی',None)]
MONTHS={'فروردین':1,'اردیبهشت':2,'خرداد':3,'تیر':4,'مرداد':5,'شهریور':6,'مهر':7,'آبان':8,'آذر':9,'دی':10,'بهمن':11,'اسفند':12}
t=open(SRC).read()
start=t.find('۱۳ آذر ۱۴۰۵ جمعه')-2; end=t.find('از برنامهٔ رسمی قلم‌چی')
body=t[start:end]
hdr=re.compile(r'([۰-۹]+) (فروردین|اردیبهشت|خرداد|تیر|مرداد|شهریور|مهر|آبان|آذر|دی|بهمن|اسفند) ([۰-۹]{4}) (\S+) (پیشروی|جمع‌بندی|مشابه امتحان نهایی|مطابق کنکور) (.*?) (دوازدهم|پایه|دهم) کتاب مبحث صفحه‌ها ?')
parts=list(hdr.finditer(body))
def lessons_for(bid,p1,p2):
    b=B.get(bid); 
    if not b or p1 is None: return None
    out=[]
    for l in b['lessons']:
        s,e=l['start_page'],l['end_page']
        ov=min(e,p2)-max(s,p1)+1
        if ov>0 and (ov>=max(2,0.25*(e-s+1)) or (p2-p1+1)<=3):
            out.append(l['n'])
    return out
exams=[]
for i,m in enumerate(parts):
    seg=body[m.end(): parts[i+1].start() if i+1<len(parts) else len(body)]
    d=int(m.group(1).translate(fa2en)); mo=MONTHS[m.group(2)]; y=int(m.group(3).translate(fa2en))
    title=(m.group(5)+' '+m.group(6)).strip()
    items=[]
    for line in seg.split('\n'):
        line=line.strip()
        if not line or line.startswith('صفحهٔ این آزمون') or line.endswith('کتاب مبحث صفحه‌ها'): continue
        bid=None;nm=None
        for n,idd in NAMES:
            if line.startswith(n+' ') : nm,bid=n,idd;break
        if nm is None: continue
        rest=line[len(nm):].strip()
        q=None
        mq=re.search(r'([۰-۹]+) سؤال$',rest)
        if mq: q=int(mq.group(1).translate(fa2en)); rest=rest[:mq.start()].strip()
        p1=p2=None; whole=False
        mp=re.search(r'ص ([۰-۹]+) تا ([۰-۹]+)(?: و ص ([۰-۹]+) تا ([۰-۹]+))?$',rest)
        if mp:
            p1=int(mp.group(1).translate(fa2en)); p2=int(mp.group(2).translate(fa2en)); topic=rest[:mp.start()].strip()
        elif rest.endswith('کل کتاب'):
            whole=True; topic=rest[:-len('کل کتاب')].strip() or 'کل کتاب'
        else:
            topic=rest.replace('صفحه چاپ نشده','').strip()
            if 'کل کتاب' in topic: whole=True
        optional = 'اختیاری' in topic
        mandatory = 'پاسخ‌گویی اجباری' in topic
        if whole and bid in B: ls=[l['n'] for l in B[bid]['lessons']]
        else: ls=lessons_for(bid,p1,p2) if p1 else None
        items.append({'book_id':bid,'book_name_fa':nm,'topic_fa':topic,'page_from':p1,'page_to':p2,'whole_book':whole,
                      'lesson_ns':ls,'general_booklet_questions':q,'optional_fast_track':optional and 'پیشروی سریع' in topic,'mandatory_answer':mandatory})
    exams.append({'date_jalali':f'{y}/{mo:02d}/{d:02d}','weekday_fa':m.group(4),'type_fa':m.group(5),'title_fa':title,'items':items})
json.dump(exams,open('/workspace/work/kr/kanoon_12_ensani.json','w'),ensure_ascii=False,indent=1)
print(len(exams))
for e in exams: print(e['date_jalali'],e['type_fa'],e['title_fa'][:50],len(e['items']))
