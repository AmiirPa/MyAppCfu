# Builds exclusions.json and updates books.json (must_read_konkur / must_read_nahaei / must_read) — v2
import json, shutil, os, copy
D='/workspace/konkur/data'
if not os.path.exists(f'{D}/books.v1.json'): shutil.copy(f'{D}/books.json', f'{D}/books.v1.json')
books=json.load(open(f'{D}/books.v1.json'))
B={b['id']:b for b in books}
SANJ='https://www.oerp.ir/Portals/0/راهنمای برنامه درسی/برنامه درسی/cht.pdf'   # جدول حذفیات منابع امتحانی آزمون اختصاصی سراسری 1405 (OERP/سنجش)
SANJ2='https://khabarfarsi.com/u/236446888'  # بازنشر متن سنجش (۱۴۰۴/۱۰/۱۵)
SANJ3='https://tahsilbama.com/%d8%ad%d8%b0%d9%81%db%8c%d8%a7%d8%aa-%da%a9%d9%86%da%a9%d9%88%d8%b1-%db%b1%db%b4%db%b0%db%b6/'
E12='https://www.oerp.ir/Portals/0/راهنمای برنامه درسی/برنامه درسی/Aazmoon nahaei Paye 12.pdf'
E11='https://www.oerp.ir/Portals/0/راهنمای برنامه درسی/برنامه درسی/Aazmoon nahaei Paye 11.pdf'
IRT='https://irantahsil.org/%D8%AD%D8%B0%D9%81%DB%8C%D8%A7%D8%AA-%D8%A7%D9%85%D8%AA%D8%AD%D8%A7%D9%86-%D9%86%D9%87%D8%A7%DB%8C%DB%8C'
EXAMJ='exam.json (سوابق ۱۴۰۶: یازدهم فقط فارسی۲، دینی۲، زبان۲، عربی۲، تاریخ۲، جامعه‌شناسی۲؛ دوازدهم ۱۱ درس) — https://iranestekhdam.ir/storage/medias/2026-05-18/1779078392_NOTESar1405_v1.pdf'
FARH='https://iranestekhdam.ir/storage/medias/2026-05-18/1779078392_NOTESar1405_v1.pdf'
def e(sec,scope,src,lesson=None,pages=None,note=None):
    d={'lesson_n':lesson,'pages':pages,'section_fa':sec,'scope':scope,'source_url':src}
    if note: d['note_fa']=note
    return d
X={k:[] for k in B}
# ---- Konkur (official 1405 table, used as basis for 1406; 1406 list not yet published as of 1405/09/07)
for k in ['arabi10']:
    X[k]+= [e('بخش «البحث العلمی» (همهٔ درس‌ها)','konkur',SANJ),
            e('ذکر صیغهٔ فعل به صورت «للغائب، للمخاطبین…» (به‌جای آن «مفرد مذکر غائب» گفته شود) — حذف اصطلاح، نه حذف مبحث','konkur',SANJ)]
X['arabi11']+=[e('بخش «للمطالعة»','both',SANJ,4,'57-58','نهایی: «از بخش البحث العلمی و للمطالعه هیچ سؤالی طرح نمی‌شود» (راهنمای ارزشیابی ۱۱، ص ۷۵)'),
               e('بخش «البحث العلمی» (همهٔ درس‌ها)','both',SANJ)]
X['arabi12']+=[e('بخش «خوب است بدانیم»','konkur',SANJ,1,'18'),
               e('تشخیص اسلوب حصر','konkur',SANJ,None,None,'شمارهٔ درس در PDF تأیید نشد'),
               e('بخش «البحث العلمی»','nahaei',E12,None,None,'راهنمای ارزشیابی ۱۲، ص ۶۵ بند ۱۶'),
               e('اِعراب‌گذاری کلمات جمله، ترجمهٔ فارسی به عربی، مطابقت عدد و معدود/موصوف و صفت','nahaei',E12,None,None,'جزو اهداف ارزشیابی نهایی نیست (ص ۶۴-۶۵)')]
TAR='تمامی مطالب ذیل «بیشتر بدانیم» و «یک توضیح»؛ تمامی مطالب جدول‌ها؛ نمودارهای خط زمان، نقشه‌ها، تصاویر تاریخی و سایر نمودارها؛ متن و مطالب تمامی فعالیت‌ها به‌ویژه «بررسی شواهد و مدارک»؛ تمامی زیرنویس‌ها'
for k in ['tarikh10','tarikh11','tarikh12']: X[k].append(e(TAR,'konkur',SANJ))
X['tarikh11'].append(e('تکلیف‌های «فکر کنیم و پاسخ دهیم»، «کاوش خارج از کلاس»، «بحث و گفتگو»، «استنباط تاریخی»، «یک توضیح»، «بیشتر بدانیم»، پاورقی‌ها؛ جزئیات خط زمان/نقشه (فقط محدودهٔ قلمرو و وقایع متن، بدون تاریخ دقیق)','nahaei',E11,None,None,'از نمودار/جدول/شواهد فقط وقتی داده در برگه داده شود می‌توان پرسید (ص ۱۷۸)'))
X['tarikh12'].append(e('«کاوش خارج از کلاس»، «یک توضیح»، «برگی از تاریخ»، «بیشتر بدانیم»، «پاورقی»؛ جزئیات خط زمان و نقشه‌ها (تاریخ دقیق وقایع لازم نیست)','nahaei',E12,None,None,'ص ۱۷۶'))
X['ravan11'].append(e('بخش «برای مطالعه» در همهٔ درس‌ها؛ پانویس‌های انگلیسی همهٔ صفحات','konkur',SANJ))
for k in ['riazi10','riazi12']: X[k].append(e('تمام مطالب بخش «خواندنی‌ها»','konkur',SANJ))
X['riazi11']+=[e('تمام مطالب بخش «خواندنی‌ها»','konkur',SANJ),
               e('درس دوم فصل سوم (سری‌های زمانی) — کل درس','both',SANJ,7,'63-70','جدول سنجش «صفحات ۶۳ تا ۷۳» را برای چاپ ۱۴۰۳ گفته؛ در چاپ ۱۴۰۴-۱۴۰۵ این درس ص ۶۳-۷۰ است (بررسی PDF). راهنمای ارزشیابی ۱۱ (ص ۱۱۹) هم: «با توجه به عنوان برای مطالعه از درس ۲ (سری‌های زمانی) سؤال طرح نشود».')]
X['riazi12'].append(e('سؤال مرتبط با سری زمانی (مثل فعالیت ص ۵۰ و تمرین ۳ ص ۵۸)؛ کاردرکلاس ص ۳۹؛ مسائل ترکیبی جایگشت با ترکیب؛ محاسبهٔ واریانس/انحراف معیار پیچیده','nahaei',E12,None,None,'ص ۱۱۳-۱۱۵ — «اجتناب/طرح نشود»'))
X['eqtesad10'].append(e('«موقعیت» اول هر درس؛ «بیشتر بدانیم»؛ «شهد و شکر»؛ «درس زندگی»؛ «گفت‌وگو در کلاس»؛ فعالیت‌هایی که در کلاس با مشارکت دبیر و دانش‌آموز طراحی می‌شود','konkur',SANJ))
for k in ['falsafe11','falsafe12']:
    X[k].append(e('فعالیت‌های درون متن با علامت *؛ مطالب حاشیهٔ کتاب (بیشتر بدانیم)؛ پاورقی‌ها؛ مطالب «برای مطالعه»','both',SANJ,None,None,'نهایی هم همین را می‌گوید (راهنمای ۱۲ ص ۲۱۹، راهنمای ۱۱ ص ۲۳۱)'))
X['mantegh10'].append(e('پیرابندهای آبی ستاره‌دار؛ حکایت‌ها؛ پاورقی‌ها؛ صفحات «آنچه در این بخش می‌خوانیم»؛ صفحات عناوین بخش‌ها؛ فرهنگ اصطلاحات','konkur',SANJ))
for k in ['joghrafi10','joghrafi11','joghrafi12']:
    X[k].append(e('«بیشتر بدانیم»، «بیندیشیم»، «برای مطالعه»، توضیحات و زیرنویس‌ها، نقشه‌ها و مدل‌ها، آمار و ارقام جدول‌ها و نمودارها، واژه‌نامهٔ پیوست','konkur' if k!='joghrafi12' else 'both',SANJ,None,None,'نهایی جغرافیا ۳: همان فهرست «اکیداً ممنوع»؛ خواندن و تفسیر نمودار/مدل مجاز است اگر آمار حافظه‌ای مبنا نباشد (راهنمای ۱۲ ص ۱۶۲)' if k=='joghrafi12' else None))
for k in ['fonoon10','fonoon11','fonoon12','jameeh10','jameeh11','jameeh12']:
    X[k].append(e('در جدول رسمی سنجش برای این کتاب هیچ حذفیاتی نیامده — کل کتاب منبع کنکور است','konkur',SANJ))
X['jameeh11'].append(e('تصاویر و زیرنویس آن‌ها؛ «ببینیم و بدانیم»؛ «بخوانیم و پاسخ دهیم»؛ «بخوانیم و بدانیم»؛ آمار و ارقام','nahaei',E11,None,None,'ص ۲۱۳ (از نیمسال دوم ۱۴۰۴-۱۴۰۳ به بعد)'))
X['jameeh12'].append(e('تصاویر و زیرنویس آن‌ها؛ «ببینیم و بدانیم»؛ «بخوانیم و بدانیم»؛ آمار و ارقام','nahaei',E12,None,None,'ص ۲۰۵؛ «بخوانیم و پاسخ دهیم» برخلاف جامعه‌شناسی ۲ در این فهرست نیست'))
for k,src in [('farsi11',E11),('farsi12',E12)]:
    X[k].append(e('روان‌خوانی، شعرخوانی و گنج حکمت حذف نیستند؛ فقط سؤال دستور و آرایه از آن‌ها طرح نمی‌شود (معنی واژه، املا و درک مطلب طرح می‌شود)؛ حفظ شعر خرداد/شهریور فقط شعرخوانی‌های «صبح بی تو» و «وطن» (طبق متن راهنما)','nahaei',src,None,None,'ص ۲۶ راهنما. توجه: نام شعرخوانی‌ها در متن راهنما برای هر دو پایه یکسان آمده؛ با کتاب تطبیق داده نشد'))
for k,src in [('dini11',IRT),('dini12',IRT)]:
    X[k].append(e('آیات ابتدای هر درس (فقط قرائت کلاسی) و ترجمهٔ آن‌ها؛ فعالیت‌های ستاره‌دار؛ «بیشتر بدانیم»، «پیشنهاد»، «دانش تکمیلی»، «معرفی کتاب»، رمزینه، پاورقی‌ها؛ سؤال جای‌خالی طرح نمی‌شود','nahaei',src,None,None,'فهرست از ایران‌تحصیل (برای دینی ۲؛ برای دینی ۳ قیاسی). راهنمای رسمی ص ۴۵ فقط قالب سؤال را می‌گوید — ممنوعیت جای‌خالی رسمی است'))
for k in ['english11','english12']:
    X[k].append(e('حذف بخشی ندارد؛ بخشی از Listening (۲ نمره) و Reading (۴ نمره) از متن خارج کتاب در سطح کتاب است؛ سؤال مستقیم املایی طرح نمی‌شود','nahaei',E12 if k=='english12' else E11))
# whole-book scope statements
GEN={'farsi10','farsi11','farsi12','dini10','dini11','dini12','english10','english11','english12','negaresh11','negaresh12'}
for k in GEN:
    X[k].insert(0,e('کل کتاب: درس عمومی — در دفترچهٔ تستی کنکور ۱۴۰۶ سؤال ندارد (اثر فقط از راه سوابق نهایی)','konkur',EXAMJ))
NOT_NAH=[k for k,b in B.items() if b['grade']==10]+['riazi11','joghrafi11','fonoon11','ravan11','falsafe11','negaresh11','negaresh12']
for k in NOT_NAH:
    X[k].insert(0,e('کل کتاب: امتحان نهایی مؤثر در سوابق تحصیلی ۱۴۰۶ ندارد','nahaei',EXAMJ, None,None,'نگارش در فهرست دروس نهایی/سوابق نیست؛ is_final_exam در books.json اصلاح شد' if 'negaresh' in k else None))
X['dini10'].append(e('استثنا برای فرهنگیان: درس ۹ تا ۱۴ (ص ۹۶-۱۵۸) منبع «تعلیم و تربیت اسلامی» دفترچهٔ ۴ است','konkur',FARH,None,'96-158'))
X['dini11'].append(e('استثنا برای فرهنگیان: درس ۱۶ تا ۱۸ (ص ۱۹۶-۲۳۰) منبع دفترچهٔ ۴','konkur',FARH,None,'196-230'))
for k in X:
    if not X[k]: X[k].append(e('حذفیات رسمی ندارد','both',SANJ))
json.dump({'schema':'exclusions v2','basis_fa':'جدول رسمی حذفیات آزمون اختصاصی ۱۴۰۵ (سازمان پژوهش/سنجش، ۱۲ آبان ۱۴۰۴) به‌عنوان مبنای ۱۴۰۶ — فهرست ۱۴۰۶ تا ۷ آذر ۱۴۰۵ منتشر نشده؛ و «راهنمای عملی ارزشیابی» پایهٔ ۱۱ و ۱۲ سال تحصیلی ۱۴۰۵-۱۴۰۴ برای نهایی (راهنمای ۱۴۰۶-۱۴۰۵ پیدا نشد).','generated':'1405/09/07','books':X},open(f'{D}/exclusions.json','w'),ensure_ascii=False,indent=1)

# ---------- update books.json
FIN12={'farsi12','dini12','english12','riazi12','fonoon12','arabi12','tarikh12','joghrafi12','jameeh12','falsafe12'}
FIN11={'farsi11','dini11','english11','arabi11','tarikh11','jameeh11'}
changes=[]
for b in books:
    k=b['id']
    old=b.get('is_final_exam')
    b['is_final_exam']= k in FIN12 or k in FIN11
    if old!=b['is_final_exam']: changes.append(f'{k}: is_final_exam {old}->{b["is_final_exam"]}')
    in_k = k not in GEN
    in_n = b['is_final_exam']
    b['in_konkur']=in_k
    for l in b['lessons']:
        new=[]
        for s in l['sections']:
            # split arabic sections
            if k=='arabi11' and l['n']==4 and s['type']=='tamrin' and s['start_page']==55:
                new+= [dict(s,end_page=56), {'type':'motale_azad','start_page':57,'end_page':58,'must_read':False,'note_fa':'للمطالعة — حذف کنکور و نهایی'}, dict(s,start_page=59)]
                changes.append('arabi11 L4: split p57-58 للمطالعة')
                continue
            if k=='arabi12' and l['n']==1 and s['type']=='tamrin' and s['end_page']==18:
                new+= [dict(s,end_page=17), {'type':'motale_azad','start_page':18,'end_page':18,'must_read':False,'note_fa':'خوب است بدانیم — حذف کنکور'}]
                changes.append('arabi12 L1: split p18 خوب است بدانیم'); continue
            new.append(s)
        l['sections']=new
        for s in new:
            orig=s['must_read']; t=s['type']; note=s.get('note_fa') or ''
            mk=orig; mn=orig
            if t=='motale_azad': mk=mn=False
            if 'موردی' in note: mk=mn=True  # مطالعهٔ موردی جغرافیا ۲ در فهرست رسمی حذفیات نیست
            if k.startswith('tarikh'):
                if t=="fa'aliat" or 'شواهد' in note: mk=False
                if k=='tarikh11' and t=="fa'aliat": mn=False
                if 'شواهد' in note: mn=True
            if k.startswith('joghrafi'):
                if 'بیندیشیم' in note: mk=mn=False
                if 'فنون و مهارت' in note: mk=mn=True
            if k=='eqtesad10':
                if t=="fa'aliat": mk=False
                if 'بیندیشیم' in note: mk=True
            if k.startswith('jameeh') and 'بیندیشیم' in note: mk=mn=True
            if k.startswith('dini') and 'آیات ابتدای' in note: mn=False
            if k=='riazi11' and l['n']==7: mk=mn=False
            if k=='arabi12' and s['start_page']==18 and t=='motale_azad': mn=True  # فقط کنکور حذف کرده
            s['must_read_konkur']= mk if in_k else None
            s['must_read_nahaei']= mn if in_n else None
            mr = (in_k and mk) or (in_n and mn) or ((not in_k and not in_n) and orig)
            if mr!=orig: changes.append(f'{k} L{l["n"]} {t} p{s["start_page"]}-{s["end_page"]} ({note[:25]}): must_read {orig}->{mr}')
            s['must_read']=bool(mr)
        if k=='riazi11' and l['n']==7:
            l['konkur_weight']=0; l['est_konkur_questions']=0
            l['minutes_by_level']={x:0 for x in l['minutes_by_level']}
            l['excluded']='both'
            l['notes_fa']='کل درس سری‌های زمانی از کنکور (جدول حذفیات سنجش ۱۴۰۵) و از نهایی (راهنمای ارزشیابی ۱۱) حذف است.'
            changes.append('riazi11 L7: excluded, konkur_weight 4->0, minutes->0')
    b['exclusions_ref']=f'exclusions.json#{k}'
json.dump(books,open(f'{D}/books.json','w'),ensure_ascii=False,indent=1)
open(f'{D}/src/books_v2_changes.txt','w').write('\n'.join(changes))
print(len(changes)); 
import collections; print(collections.Counter(c.split(':')[0].split(' ')[0] for c in changes))
