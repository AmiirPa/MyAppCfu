import json,sys,shutil,os,datetime
sys.path.insert(0,'/workspace/konkur/tools')
from jalali import jstr_to_date
import assessment_v3
D='/workspace/konkur/data/'
books=json.load(open(D+'books.json')); B={b['id']:b for b in books}
exam=json.load(open(D+'exam.json'))
syl=json.load(open('/workspace/work/kr/syllabus_tmp.json'))
K=json.load(open(D+'src/kanoon_12_ensani_1405_1406.json'))
S=lambda u,v,t='':{'url':u,'verified':v,'title_fa':t}
SRC={
'kanoon_official_page':S('https://ghalamchi.co/study-roadmap/1405/12-ensani','fetched','برنامه راهبردی دوازدهم انسانی ۱۴۰۵-۱۴۰۶ (سایت رسمی کانون؛ فقط آزمون ۱۳ آذر در HTML بود)'),
'kanoon_pdf':S('https://www.kanoon.ir/Downloads/File/6f723836-9460-4358-8669-782ea5d5243e','fetched (PDF downloaded, 7 pages; table layout not machine-parsed)','PDF رسمی برنامه راهبردی دوازدهم انسانی و معارف (نسخهٔ شهریور ۱۴۰۵) از kanoon.ir/Barname/61'),
'kanoon_barname61':S('https://www.kanoon.ir/Barname/61','fetched','فهرست فایل‌های برنامه راهبردی کانون (نسخه شهریور ۱۴۰۵)'),
'konkurstudy_kanoon12e':S('https://konkurstudy.ir/school/news/ghalamchi-exams-12-ensani','fetched','بازنشر جدول کامل ۲۱ آزمون قلم‌چی دوازدهم انسانی با صفحه‌ها؛ آزمون ۱۳ آذر کلمه‌به‌کلمه با سایت رسمی تطبیق داده شد'),
'konkurstudy_maz12e':S('https://konkurstudy.ir/school/news/maz-exams-12-ensani','fetched','جدول ۱۶ آزمون ماز دوازدهم انسانی'),
'konkurstudy_ks12e':S('https://konkurstudy.ir/school/news/kheilisabz-exams-12-ensani','fetched','جدول ۱۷ آزمون خیلی سبز دوازدهم انسانی'),
'gozine2_mag':S('https://mag.gozine2.ir/%D8%AF%D9%88%D8%A7%D8%B7%D9%84%D8%A8%D8%A7%D9%86-%DA%A9%D9%86%DA%A9%D9%88%D8%B1-1406-%DA%AF%D8%B2%DB%8C%D9%86%D9%87%D8%AF%D9%88-2/','fetched','گزینه دو: داوطلبان کنکور ۱۴۰۶ (۱۶ مرحلهٔ سه‌هفته‌ای + ۲۶ مرحلهٔ کل)'),
'gozine2_pdf':S('https://file.gozine2.ir/Download/132013','fetched (PDF downloaded; RTL table not parsed)','محدوده‌بندی آزمون‌های گزینه دو ۱۴۰۶'),
'gaj_afshar':S('https://alirezaafshar.org/%D8%A8%D8%B1%D9%86%D8%A7%D9%85%D9%87-%D8%B1%D8%A7%D9%87%D8%A8%D8%B1%D8%AF%DB%8C-%D8%A2%D8%B2%D9%85%D9%88%D9%86-%D9%87%D8%A7%DB%8C-%D8%A2%D8%B2%D9%85%D8%A7%DB%8C%D8%B4%DB%8C/','snippet','گاج: ۱۹ مرحله با فاصلهٔ دو هفته (۱۴۰۴-۱۴۰۵)'),
'gaj_official':S('https://azmoon.gaj.ir/News/Index/4179','snippet (site unreachable from sandbox)','بودجه‌بندی آزمون‌های سراسری گاج'),
'gaj_eitaa':S('https://eitaa.com/carmania_azmoon/19','snippet','وجود آزمون گاج ۱۲ انسانی ۸ آبان ۱۴۰۵'),
'notruphil_difficulty':S('https://notruphil.com/sakhti-konkur-ordibehesht-1404/','snippet','نظرسنجی سختی دروس کنکور انسانی اردیبهشت ۱۴۰۴ (n=۱۵۰۳)'),
'medicalstus_avg':S('https://medicalstus.ir/blog/tahlil-soalat-konkour-ensani-ordibehesht-1404','snippet','پیش‌بینی میانگین درصد دروس کنکور انسانی اردیبهشت ۱۴۰۴'),
'notruphil_share12':S('https://notruphil.com/%da%86%d9%86%d8%af-%d8%af%d8%b1%d8%b5%d8%af-%da%a9%d9%86%da%a9%d9%88%d8%b1-%d8%a7%d8%b2-%d8%af%d9%88%d8%a7%d8%b2%d8%af%d9%87%d9%85-%d8%a7%d8%b3%d8%aa/','snippet','سهم تقریبی پایهٔ دوازدهم در سؤالات هر درس'),
'bekhun_math':S('https://bekhun.com/mathematics-percentage-analysis/','snippet','میانگین درصد ریاضی انسانی ۱۴۰۰ = ۱٫۵٪'),
'dunlosky2013':S('https://journals.sagepub.com/doi/10.1177/1529100612453266','snippet (abstract)','Dunlosky et al. 2013, PSPI'),
'cepeda2008':S('https://laplab.ucsd.edu/articles/Cepeda%20et%20al%202008_psychsci.pdf','snippet (abstract+results text)','Cepeda et al. 2008, Psych Sci'),
'adesope2017':S('https://journals.sagepub.com/doi/10.3102/0034654316689306','snippet','Adesope et al. 2017 meta-analysis, g=0.61'),
'rohrer2020':S('http://uweb.cas.usf.edu/~drohrer/pdfs/Rohrer_et_al_2020JEdPsych.pdf','snippet (abstract)','Rohrer et al. 2020 RCT interleaved math 61% vs 38%'),
'brunmair2019':S('https://doi.org/10.1037/bul0000209','snippet (abstract)','Brunmair & Richter 2019 interleaving meta-analysis'),
'biwer2023':S('https://pubmed.ncbi.nlm.nih.gov/36859717','snippet (abstract)','Biwer et al. 2023 Pomodoro vs self-regulated breaks'),
'smits2025':S('https://www.mdpi.com/2076-328X/15/7/861','snippet','Self-regulated vs Pomodoro vs Flowtime 2025: no productivity difference'),
'albulescu2022':S('https://journals.plos.org/plosone/article?id=10.1371%2Fjournal.pone.0272460','snippet (abstract)','Albulescu et al. 2022 micro-breaks meta-analysis'),
'aasm_teen':S('https://aasm.org/advocacy/position-statements/teen-sleep-duration-health-advisory','snippet','AASM: teens 13-18: 8-10 h'),
'alaa_math':S('https://alaatv.com/set/562','fetched','آلاء: صفر تا صد ریاضی انسانی کنکور – مهدی امینی‌راد'),
'alaa_ar12':S('https://alaatv.com/set/826','fetched','آلاء: صفر تا صد عربی انسانی دوازدهم – پدرام علیمرادی'),
'alaa_ar11':S('https://alaatv.com/set/959','fetched','آلاء: صفر تا صد عربی انسانی یازدهم – پدرام علیمرادی'),
'alaa_fonoon_konkur':S('https://alaatv.com/set/122','fetched','آلاء: صفر تا صد ادبیات و زبان فارسی انسانی کنکور – محمد صادقی (شامل عروض)'),
'alaa_fonoon12':S('https://alaatv.com/set/756','fetched','آلاء: صفر تا صد علوم و فنون ادبی دوازدهم – محمد صادقی'),
'alaa_aruz_hk':S('https://alaatv.com/c/24565','fetched','آلاء: صفر تا صد علوم و فنون کنکور – میثم حسین‌خانی (جلسهٔ ۱۳ اختیارات زبانی)'),
'maktab_aruz':S('https://maktabkhooneh.org/course/%D8%A2%D9%85%D9%88%D8%B2%D8%B4-%D9%88%D8%B2%D9%86-%D8%B4%D8%B9%D8%B1-%D8%B9%D9%84%D9%85-%D8%B9%D8%B1%D9%88%D8%B6-mk19318/','snippet','مکتب‌خونه: آموزش وزن شعر، ۱۶ ویدیوی ۲ تا ۶ دقیقه‌ای (۱ ساعت)'),
'limoonad_en12':S('https://www.limoonad.com/course/200966/','fetched (duration read from snippet)','لیموناد: آموزش رایگان زبان انگلیسی دوازدهم، ۲۴ درس، ۴۶۳ دقیقه'),
'gaameakhar_en':S('https://gaameakhar.com/articles/how-to-study-english-final-exams/','snippet','بارم نهایی زبان: L9 R10 W8 V6 G7 از ۴۰'),
'rabin_en':S('https://rabinedu.com/general-study-method/english-language-method/','snippet','لغت با لایتنر ۱۰ دقیقه در ساعت ثابت روزانه'),
'rms_en':S('https://rmsenglish.ir/guides/study-roadmap/','snippet','واژگان پایه ۵۰ درس × ۲۰ واژه = ۱۰۰۰ واژه'),
'moshaverekonkur_en':S('https://moshaverekonkur.ir/articles/ravesh-motalee-zaban-englisi-emtehan-nahaei','snippet','هر هفته یک گلوگاه + یک مهارت نگهدارنده'),
'kanoon_aruz_article':S('https://www.kanoon.ir/Article/66492','snippet','آموزش عروض به زبان ساده (کانون)'),
'hafezsher_aruz':S('https://hafezsher.net/course-category/maharat-adabi/','snippet','مسیر یادگیری عروض: هجا → تقطیع → بحرهای پرکاربرد → قافیه'),
}
RANK={
'k217492':('https://www.kanoon.ir/Article/217492','فرنوش فخار، رتبه ۴ انسانی ۹۷'),
'k270044':('https://www.kanoon.ir/Article/270044','مهدی ضیائی، رتبه ۷ انسانی ۹۹'),
'k284955':('https://www.kanoon.ir/Article/284955','محمدجواد مهدیان، رتبه ۳ انسانی ۱۴۰۰'),
'k296838':('https://www.kanoon.ir/Article/296838','محمدمهدی طباطبایی، رتبه ۱۰۲ انسانی'),
'k302156':('https://www.kanoon.ir/Article/302156','مهدی نیکوکار، رتبه ۱ انسانی ۱۴۰۲'),
'k302743':('https://www.kanoon.ir/Article/302743','امین ساعی، برتر دوازدهم انسانی'),
'k305931':('https://www.kanoon.ir/Article/305931','پانته‌آ زهراسان، برتر انسانی'),
'k305982':('https://www.kanoon.ir/Article/305982','امیرعلی کریمیان، برتر دوازدهم انسانی'),
'k342166':('https://www.kanoon.ir/Article/342166','رقیه محمدی، دوازدهم انسانی'),
'k355781':('https://www.kanoon.ir/Article/355781','علی بهمن‌آبادی، رتبه ۹ انسانی ۱۴۰۴'),
'k361651':('https://www.kanoon.ir/Article/361651','فاطمه لطفی، رتبه ۴۱۸ انسانی'),
'k370070':('https://www.kanoon.ir/Article/370070','ماهان رشنو، دوازدهم انسانی'),
'k374106':('https://www.kanoon.ir/Article/374106','راژان کریمی، دوازدهم انسانی'),
'k383784':('https://www.kanoon.ir/Article/383784','محمد نیازمند، تراز برتر انسانی ۱۴۰۴'),
'k391394':('https://www.kanoon.ir/Article/391394','آیدا اصلانی، رتبه ۱۶۱ منطقه ۲ ۱۴۰۴'),
'k393554':('https://www.kanoon.ir/Article/393554','حنانه مفاخری، رتبه ۹۶ انسانی'),
'k396733':('https://www.kanoon.ir/Article/396733','فاطمه جوکار، رتبه ۴۶۴ انسانی ۱۴۰۴'),
'k403262':('https://www.kanoon.ir/Article/403262','الناز زاهدی، رتبه ۳۰۰ انسانی ۱۴۰۴'),
'zolfi':('https://konkur.in/91536/','امیرمهدی زلفی، رتبه ۱ انسانی ۱۴۰۰'),
'avije':('https://avije.org/the-method-of-studying-arabic-for-the-top-ranks-of-the-entrance-examination/','گردآوری روش عربی رتبه‌های برتر (مثلاً زهره بابایی، رتبه ۶)'),
}
for k,(u,t) in RANK.items(): SRC['rank_'+k]=S(u,'fetched',t)
coded=json.load(open('/workspace/work/kr/ranks/practices_coded.json'))
def who(key): return ['rank_'+f.replace('.txt','') for f,v in coded['per_source'].items() if key in v['hits']]
PR=[
('analyze_every_exam','تحلیل بعد از هر آزمون','تحلیل همان روز یا فردای آزمون؛ اول غلط‌ها و نزده‌ها، بعد درست‌های شانسی/سخت. زمان تحلیل تا هم‌اندازهٔ خود آزمون (مثلاً ۴ ساعت آزمون + ۴ ساعت تحلیل، طباطبایی). علت هر غلط برچسب بخورد: بلد نبودن، بی‌دقتی، کمبود وقت، نخواندن قید (بهمن‌آبادی).'),
('continuous_mock_exams','شرکت پیوسته در آزمون‌های آزمایشی','هر آزمون برنامه (دوهفته‌ای) را بده؛ پیوستگی و مرور اجباری که آزمون ایجاد می‌کند عامل اصلی پیشرفت گفته شده.'),
('spaced_or_weekly_review','مرور مستمر/هفتگی','مرور هفتگی درس‌های خوانده‌شده (زاهدی: «مرور هر هفته» مهم‌ترین عامل)؛ مرور طبق برنامهٔ آزمون (نیکوکار).'),
('follow_institute_plan','مطالعه طبق برنامهٔ راهبردی آزمون','سرفصل آزمون بعد را می‌نوشتند و یادگیری و تست هر مبحث را تا آن روز تقسیم می‌کردند؛ شخصی‌سازی با برنامهٔ مدرسه.'),
('written_daily_planner','برنامه و گزارش مکتوب','دفتر برنامه‌ریزی/گزارش روزانه (فخار: «مکتوب کردن کارها باعث پیشرفت می‌شود»).'),
('mistake_notebook_or_card','دفتر خطا/کارنامهٔ اشتباهات','نکتهٔ هر تست غلط یا جدید در دفتر جدا یا حاشیهٔ کتاب؛ صبح روز آزمون بعدی همان دفتر مرور شود (لطفی). سؤال‌های نزده هفتهٔ بعد دوباره حل شوند (رقیه محمدی).'),
('heavy_test_volume','حجم بالای تست بعد از یادگیری','سهم تست از زمان مطالعه ۵۰-۷۰٪ در طول سال و ۸۰-۹۰٪ بعد از نوروز (نیکوکار ۵۰٪، ساعی ۷۰٪، راژان کریمی ۶۰٪، کریمیان ۸۰-۹۰٪ در عربی).'),
('daily_fixed_slot_hard_subject','ساعت ثابت روزانه برای درس سخت','مثلاً ریاضی هر روز یک ساعت ثابت فقط تست و تمرین (فخار: پیشرفت محسوس بعد از ~۲ ماه)؛ لغت هر شب نیم ساعت.'),
('textbook_mastery_first','تسلط بر متن کتاب درسی','کتاب درسی منبع اصلی؛ خطای محتوایی رایج «نخواندن همهٔ بخش‌های کتاب و حل نکردن تمرین‌ها» (بهمن‌آبادی).'),
('study_then_test_same_or_next_day','درسنامه کوتاه → تست همان روز','عربی: ~۲ ساعت درسنامه بار اول، بعد تست (کریمیان)؛ فلسفه: درسنامهٔ مفهومی، بعد تست (ساعی).'),
('arabic_vocab_and_translation_first','عربی: لغت و ترجمه اول','عربی را با حفظ لغات و تقویت ترجمه شروع کن، بعد تست تیپ‌بندی‌شده (نیکوکار رتبه ۱)؛ ترجمه به تخمین حدود ۴۰٪ سؤالات.'),
('real_exam_simulation','شبیه‌سازی شرایط کنکور','آزمون‌ها در شرایط واقعی (طباطبایی حتی با ماسک)؛ کنکورهای قبل سر ساعت.'),
('skip_uncertain_answers','مدیریت نمرهٔ منفی','پاسخ ندادن به سؤال‌های با تردید بالا (زهراسان: حتی با ۵۰٪ شک نمی‌زد)؛ روش «ضربدر-منها» برای مدیریت زمان (جوکار).'),
('healthy_lifestyle_sleep_exercise','سبک زندگی سالم','آرامش، تمرکز، ورزش هوازی سبک به جای سرگرمی‌های پراکنده (بهمن‌آبادی)؛ ۷-۸ ساعت خواب (رتبهٔ ۷ ۱۴۰۴، از خبر تسنیم – فقط خلاصه).'),
('aruz_by_ear','عروض شنیداری','برای هر وزن یک بیت شاهد حفظ کن و ابیات جدید را با آن مطابقت بده؛ تست زیاد (زلفی رتبه ۱).'),
]
manual_extra={'aruz_by_ear':['rank_zolfi'],'arabic_vocab_and_translation_first':None}
practices=[]
for k,t,r in PR:
    srcs=who(k) if k in coded['counts'] else manual_extra.get(k,[])
    if k=='arabic_vocab_and_translation_first': srcs=sorted(set(who(k)+['rank_k302156','rank_avije']))
    practices.append({'id':k,'title_fa':t,'rule_fa':r,'n_sources':len(srcs),'of_sources':len(RANK),'sources':srcs})
practices.sort(key=lambda x:-x['n_sources'])
for i,p in enumerate(practices): p['rank']=i+1
# study hours of top ranks (fetched quotes)
rank_hours=[
 {'src':'rank_k302156','value_fa':'میانگین ۱۰-۱۱ ساعت در روز، ~۵۰٪ تست'},
 {'src':'rank_k284955','value_fa':'قبل از نوروز ۳-۴ ساعت تست + ۹-۱۰ ساعت مطالعه؛ بعد از نوروز ۸-۹ ساعت تست؛ جدی از آذر'},
 {'src':'rank_k302743','value_fa':'روزهای مدرسه ۵-۶ ساعت، ۷۰٪ تست'},
 {'src':'rank_k374106','value_fa':'میانگین ۶-۷ ساعت؛ ۶۰٪ تست، ۴۰٪ مطالعه'},
 {'src':'rank_k396733','value_fa':'۸-۹ ساعت، بعداً ۱۲ ساعت؛ ۴-۵ ساعت تست'},
 {'src':'rank_k403262','value_fa':'روزهای مدرسه ۷ ساعت، تعطیل ۱۰-۱۱ ساعت؛ جمع‌بندی از اسفند'},
 {'src':'rank_k361651','value_fa':'شروع با ۲ ساعت، افزایش تدریجی تا ۱۰ ساعت؛ بهار فقط تست'},
]
# evidence rules
EV=[
 {'id':'retrieval_over_rereading','rule_fa':'هر جلسهٔ مطالعه با بازیابی تمام شود: بعد از هر ۲۰-۳۰ دقیقه خواندن، ۵ دقیقه بدون نگاه به کتاب نکات را بنویس یا ۵-۱۰ تست بزن. بازخوانی و هایلایت جایگزین آن نشود.','params':{'retrieval_share_min':0.4,'effect_size_g':0.61},'sources':['dunlosky2013','adesope2017'],'status':'sourced (effect sizes) + derived (minutes)'},
 {'id':'spacing_gaps','rule_fa':'طبق سپدا و همکاران ۲۰۰۸، بهترین فاصلهٔ مرور حدود ۲۰ تا ۴۰٪ زمانِ مانده برای آزمون یک‌هفته‌بعد و حدود ۵ تا ۱۰٪ برای آزمون یک‌سال‌بعد است. برای کنکور، وقتی ۵ تا ۸ ماه مانده، یعنی حدود ۱ تا ۳ هفته. توالی پیش‌فرض اپ: ۱، ۳، ۷، ۱۴، ۳۰ و ۶۰ روز.','params':{'optimal_gap_fraction_1week_RI':[0.2,0.4],'optimal_gap_fraction_1year_RI':[0.05,0.1],'interpolated_recall_gaps':{'RI_7d':3,'RI_35d':8,'RI_70d':12,'RI_350d':27},'app_intervals_days':[1,3,7,14,30,60]},'sources':['cepeda2008'],'status':'sourced'},
 {'id':'interleave_math_tests','rule_fa':'تست ریاضی (و آمار/احتمال) بعد از یادگیری اولیه به‌صورت مختلط از چند فصل زده شود (نه ۲۰ تست پشت‌سرهم از یک مبحث). در لغت و متن‌های حفظی درهم‌آمیختن توصیه نمی‌شود.','params':{'interleaved_share_after_first_pass':0.5,'rohrer2020_interleaved':0.61,'rohrer2020_blocked':0.38,'g_overall':0.42,'g_math':0.34,'g_words':-0.39},'sources':['rohrer2020','brunmair2019'],'status':'sourced + derived share'},
 {'id':'scheduled_breaks','rule_fa':'استراحت از پیش تعیین‌شده بهتر از استراحت «هر وقت خسته شدم» است: پیش‌فرض ۵۰/۱۰ برای متوسط به بالا و ۲۵/۵ برای خیلی‌ضعیف؛ بعد از هر ۳ بلوک یک استراحت ۲۰-۳۰ دقیقه‌ای. هنگام «جریان» می‌توان بلوک را تا ۹۰ دقیقه کشید.','params':{'pomodoro':[25,5],'default':[50,10],'max_block':90,'long_break_after_blocks':3,'long_break_min':[20,30]},'sources':['biwer2023','smits2025','albulescu2022'],'status':'sourced (systematic>self-regulated in Biwer 2023; no productivity difference in 2025 study) + derived numbers'},
 {'id':'microbreak_content','rule_fa':'استراحت کوتاه (≤۱۰ دقیقه) بدون گوشی/شبکهٔ اجتماعی: راه‌رفتن، آب، کشش. اثرش روی سرزندگی و خستگی کوچک ولی معنادار است (d≈۰٫۳۵)؛ برای کار شناختی سنگین استراحت بلندتر لازم است.','params':{'d_vigor':0.36,'d_fatigue':0.35,'d_performance_ns':0.16},'sources':['albulescu2022'],'status':'sourced'},
 {'id':'sleep','rule_fa':'خواب ۸-۱۰ ساعت برای زیر ۱۸ سال (حداقل ۷ برای ۱۸+)، ساعت بیدارباش ثابت؛ ۷-۱۴ روز قبل کنکور بیداری ۶:۰۰-۶:۳۰. ساعت مطالعه هرگز از خواب کم نشود.','params':{'teen_sleep_h':[8,10],'adult_min_h':7,'konkur_wake':'06:00-06:30'},'sources':['aasm_teen'],'status':'sourced + standards.json'},
 {'id':'test_first_then_feedback','rule_fa':'تست آموزشی بلافاصله بعد از درسنامه و تست زمان‌دار ۱-۳ روز بعد؛ پاسخ تشریحی هر تست غلط همان روز خوانده شود (بازخورد).','params':{'gap_days_learn_to_timed':[1,3]},'sources':['dunlosky2013'],'status':'sourced (principle) + methodology.json (gap)'},
 {'id':'ultradian','rule_fa':'«چرخهٔ ۹۰ دقیقه‌ای» فقط سقف بلوک است، نه قانون علمی محکم؛ اپ آن را به‌عنوان حداکثر بلوک استفاده کند.','params':{'max_block':90},'sources':[],'status':'weak evidence (claims beyond evidence per review); kept as upper bound only'},
]
# institutes
def sumexam(e): return {'date_jalali':e['date_jalali'],'type_fa':e['type_fa'],'title_fa':e['title_fa'],'n_items':len(e['items'])}
maz=[('1405/09/13','جمع‌بندی کامل میان‌ترم نیم‌سال اول دوازدهم'),('1405/09/27','پیشروی ۲/۸ نیم‌سال اول + ۱/۵ یازدهم'),('1405/10/11','جمع‌بندی و مرور پایه دهم (هدیه)'),('1405/10/25','جمع‌بندی کامل نیم‌سال اول'),('1405/11/09','پیشروی ۱/۸ نیم‌سال دوم + ۱/۵ یازدهم'),('1405/11/23','پیشروی ۲/۸ نیم‌سال دوم + ۱/۵ یازدهم'),('1405/12/07','پیشروی ۳/۸ نیم‌سال دوم + ۱/۵ یازدهم'),('1405/12/21','جمع‌بندی میان‌ترم نیم‌سال دوم'),('1406/01/06','جمع‌بندی دهم و یازدهم'),('1406/01/20','جمع‌بندی نیم‌سال اول دوازدهم'),('1406/02/03','پیشروی ۲/۸ نیم‌سال دوم + جمع‌بندی مبحثی دهم'),('1406/02/17','پیشروی ۲/۸ نیم‌سال دوم + جمع‌بندی مبحثی یازدهم'),('1406/02/24','جمع‌بندی نیم‌سال دوم'),('1406/03/21','جامع شبیه‌ساز ۱'),('1406/03/28','جامع شبیه‌ساز ۲'),('1406/04/04','جامع شبیه‌ساز ۳')]
ks=[('1405/09/06','پیشروی'),('1405/09/27','پیشروی'),('1405/10/11','هدیه: جمع‌بندی بخشی از پایه'),('1405/10/25','نیمهٔ راه؛ پایان نوبت اول'),('1405/11/09','پیشروی'),('1405/11/23','پیشروی'),('1405/12/07','پیشروی'),('1405/12/21','پیشروی'),('1405/12/28','هدیه: جمع‌بندی نیم‌سال دوم'),('1406/01/20','جمع‌بندی کامل پایه'),('1406/01/27','نوبت اول دوازدهم + پایهٔ ویژه ۱'),('1406/02/03','نوبت دوم دوازدهم + پایهٔ ویژه ۲'),('1406/02/10','جامع ۱: شبیه‌سازی کنکور فرهنگیان'),('1406/02/24','مشابه امتحان نهایی'),('1406/03/21','جامع ۲'),('1406/03/28','جامع ۳'),('1406/04/04','جامع ۴')]
g2=[('1405/07/24','۱۰٪ ابتدای دوازدهم + ۲۵٪ ابتدای دهم'),('1405/08/15','۲۰٪ دوازدهم + ۲۵-۵۰٪ دهم'),('1405/09/06','۱۰-۳۰٪ دوازدهم + ۵۰-۷۵٪ دهم'),('1405/09/27','۲۰-۴۰٪ دوازدهم + ۷۵-۱۰۰٪ دهم'),('1405/10/25','جمع‌بندی نیم‌سال اول دوازدهم'),('1405/11/16','۴۰-۶۰٪ دوازدهم + ۲۵٪ یازدهم'),('1405/12/07','۵۰-۷۵٪ دوازدهم + ۲۵-۵۰٪ یازدهم'),('1405/12/21','۶۰-۸۵٪ دوازدهم + ۵۰-۷۵٪ یازدهم'),('1406/01/20','جمع‌بندی دهم و یازدهم'),('1406/02/03','جمع‌بندی نیم‌سال دوم دوازدهم'),('1406/02/10','نیم‌سال اول دوازدهم + کل دهم'),('1406/02/17','نیم‌سال دوم دوازدهم + کل یازدهم'),('1406/02/24','جمع‌بندی دوازدهم'),('1406/03/21','جامع'),('1406/03/28','جامع'),('1406/04/04','جامع')]
institutes={
 'kanoon':{'title_fa':'قلم‌چی (کانون)','n_exams_remaining_from_1405_09_13':21,'all_exam_dates_1405_1406':['1405/07/03','1405/07/10','1405/07/17','1405/08/01','1405/08/15','1405/08/29','1405/09/13','1405/09/20','1405/09/27','1405/10/04','1405/10/11','1405/10/25','1405/11/02','1405/11/09','1405/11/23','1405/12/07','1405/12/21','1406/01/07','1406/01/20','1406/02/03','1406/02/17','1406/02/31','1406/03/07','1406/03/14','1406/03/21','1406/03/28','1406/04/04'],
   'exam_types_fa':{'پیشروی':8,'جمع‌بندی':6,'مشابه امتحان نهایی':4,'مطابق کنکور':3},
   'exams':[dict(sumexam(e),items=e['items']) for e in K],
   'rules_fa':['۱۳ آذر: ۱۳۰ سؤال اجباری در ۱۳۰ دقیقه + ۶۰ سؤال انتخابی دهم/یازدهم در ۵۰ دقیقه (کل ۱۸۰ دقیقه).','اگر فقط به یک پایهٔ ریاضی جواب دهید: ۲۰ سؤال / ۳۵ دقیقه (PDF رسمی).','دفترچهٔ عمومی (فارسی ۳، دینی ۳، زبان ۳؛ هر کدام ۱۰ سؤال) اختیاری و در ۱۵ آزمون از ۲۱.','مشابه نهایی: ۷۰ سؤال/۷۰ دقیقه، آنلاین، فقط ۱۰ کتاب دوازدهم.','مطابق کنکور: ۱۶۰ سؤال با زمان‌بندی کنکور.','پایهٔ اجباریِ عربی و فنون در دور پاییز (تا ۱۳ آذر) کتاب دهم و در دور زمستان (۲۷ آذر تا ۲۱ اسفند) کتاب یازدهم است (منبع بازنشر هر دو را «۱» نوشته؛ عربی با عنوان درس‌ها اصلاح شد، فنون استنباطی است).'],
   'weekly_hours_suggested':None,'weekly_hours_note_fa':'در برنامهٔ رسمی ساعت مطالعهٔ هفتگی ذکر نشده (null).',
   'review_cadence_fa':'آزمون‌ها دوهفته‌ای؛ تا ۱۱ دی هفتگی (۱۳، ۲۰، ۲۷ آذر، ۴، ۱۱ دی) و از ۳۱ اردیبهشت تا ۴ تیر شش آزمون در شش هفتهٔ پیاپی. کل پایه هر ۶-۱۰ هفته یک‌جا مرور می‌شود (۲۰ آذر، ۲ بهمن، ۷ فروردین، ۳ و ۱۷ اردیبهشت، ۲۱ خرداد به بعد).',
   'sources':['kanoon_official_page','kanoon_pdf','kanoon_barname61','konkurstudy_kanoon12e']},
 'maz':{'title_fa':'ماز','exams':[{'date_jalali':a,'title_fa':b} for a,b in maz],'note_fa':'بودجه‌بندی کتاب‌به‌کتاب در منبع موجود است اما در این نسخه فقط تاریخ و عنوان ثبت شد.','sources':['konkurstudy_maz12e']},
 'kheilisabz':{'title_fa':'خیلی سبز','exams':[{'date_jalali':a,'title_fa':b} for a,b in ks],'sources':['konkurstudy_ks12e']},
 'gozine2':{'title_fa':'گزینه دو','plan_16_stage_3weekly':[{'stage':i+1,'date_jalali':a,'scope_fa':b} for i,(a,b) in enumerate(g2)],'total_stages':26,'note_fa':'یک تاریخ در منبع «۲۱ اسفند ۱۴۰۶» نوشته شده که غلط تایپی و ۱۴۰۵ است.','sources':['gozine2_mag','gozine2_pdf']},
 'gaj':{'title_fa':'گاج','exams':None,'n_exams_typical':19,'interval_weeks':2,'note_fa':'سایت گاج از سندباکس در دسترس نبود؛ فقط «۱۹ مرحله، هر دو هفته، جمعه» (۱۴۰۴-۱۴۰۵) و وجود آزمون ۸ آبان ۱۴۰۵ تأیید شد. تقویم و بودجه‌بندی ۱۴۰۵-۱۴۰۶ گاج: null.','sources':['gaj_afshar','gaj_official','gaj_eitaa']},
 'consensus_fa':['همهٔ چهار مؤسسهٔ بررسی‌شده جمع‌بندی نیم‌سال اول را ۲۵ دی می‌گذارند.','جمع‌بندی پایه در نوروز: قلم‌چی ۷ فروردین، ماز ۶ فروردین، خیلی سبز و گزینه دو ۲۰ فروردین.','اتمام کتاب دوازدهم: قلم‌چی ۱۷ اردیبهشت (پیشروی سریع ۳ اردیبهشت)، ماز ۱۷ اردیبهشت، خیلی سبز نوبت دوم ۳ اردیبهشت.','آزمون‌های جامع/مطابق کنکور در همه: ۲۱ و ۲۸ خرداد و ۴ تیر ۱۴۰۶ — یعنی مؤسسه‌ها کنکور را حوالی تیر فرض کرده‌اند.']
}
# phases with focus
phases=[{'id':p[0],'from_jalali':p[1],'to_jalali':p[2],'focus_fa':p[3]} for p in syl['phases']]
hours={'very_weak':{'school_day':[2,3],'free_day':[5,7],'nowruz':[8,10]},'weak':{'school_day':[3,5],'free_day':[6,8],'nowruz':[10,12]},'medium':{'school_day':[4,6],'free_day':[7,9],'nowruz':[10,12]},'good':{'school_day':[5,7],'free_day':[8,10],'nowruz':[11,12]},'excellent':{'school_day':[6,8],'free_day':[10,12],'nowruz':[12,13]}}
test_share={'ph1_autumn_progress':0.4,'ph2_half1_consolidation':0.45,'ph3_half2_progress':0.5,'ph4_nowruz':0.6,'ph5_finish_12th':0.6,'ph6_nahaei':0.3,'ph7_konkur_mocks':0.8,'ph8_extended_if_late_konkur':0.85}
# priority
exs={s['id']:s for s in exam['subjects']}
COEF={'math':6,'economy':2,'literature':8,'arabic':5,'history':5,'geography':5,'sociology':5,'philosophy_logic':5,'psychology':2}
SUBJQ={s:exs[s]['konkur_questions'] for s in exs}
HARD={'math':0.78,'economy':0.54,'literature':0.73,'arabic':0.58,'history':0.69,'geography':0.71,'sociology':0.71,'philosophy_logic':0.84,'psychology':0.66}
AVG={'literature':30,'arabic':20,'math':10,'psychology':40,'sociology':30,'economy':40,'philosophy_logic':15,'history':10,'geography':10}
SAB12={'farsi12':11.09,'dini12':8.47,'english12':6.05,'riazi12':7.71,'fonoon12':8.68,'arabi12':4.3,'tarikh12':5.38,'joghrafi12':7.71,'jameeh12':4.96,'falsafe12':5.55}
SAB11={'farsi11':5.95,'dini11':4.78,'english11':3.32,'arabi11':4.23,'tarikh11':5.24,'jameeh11':4.82}
S12=71.66;S11=28.34
rows=[]
for b in books:
    s=b.get('konkur_subject'); L=b['lessons']
    q=round(sum(l.get('est_konkur_questions') or 0 for l in L),2)
    kp=sum(l['pages'] for l in L if (l.get('konkur_weight') or 0)>0)
    allp=sum(l['pages'] for l in L)
    md=sum(l['difficulty']*l['pages'] for l in L)/max(1,allp)
    minw=sum(l['minutes_by_level']['weak'] for l in L if ((l.get('konkur_weight') or 0)>0) or b['id'] in SAB12)
    r={'book_id':b['id'],'title_fa':b['title_fa'],'konkur_subject':s,'coefficient':COEF.get(s),'est_konkur_questions':q,
       'konkur_question_share':round(q/160,4),'mean_lesson_difficulty_1to5':round(md,2),'survey_hardness':HARD.get(s),
       'predicted_avg_percent_1404':AVG.get(s),'konkur_pages':kp}
    if s:
        di=0.5*md/5+0.5*HARD[s]; r['difficulty_index']=round(di,3)
        r['priority_score_raw']=round(COEF[s]*(q/160)*di*kp,3)
        kw=0.40*COEF[s]/38*(q/SUBJQ[s])
    else:
        r['difficulty_index']=None; r['priority_score_raw']=0.0; kw=0.0
    nw=0.43*SAB12[b['id']]/S12 if b['id'] in SAB12 else 0.0
    nw11=0.17*SAB11[b['id']]/S11 if b['id'] in SAB11 else 0.0
    r['weight_in_total_score']={'konkur':round(kw,4),'sabeghe_grade12':round(nw,4),'sabeghe_grade11_already_fixed':round(nw11,4)}
    att_k=(1-HARD[s]) if s else 0; att_n=0.75
    hrs=minw/60 if minw else None
    r['weak_hours_estimate']=round(hrs,1) if hrs else None
    r['value_per_hour_weak_permille']=round(1000*(kw*att_k+nw*att_n)/hrs,3) if hrs else None
    rows.append(r)
mx=max(r['priority_score_raw'] for r in rows)
for r in rows: r['priority_score']=round(100*r['priority_score_raw']/mx,1)
for i,r in enumerate(sorted([x for x in rows if x['priority_score']>0],key=lambda x:-x['priority_score'])): r['priority_rank']=i+1
for i,r in enumerate(sorted([x for x in rows if x['value_per_hour_weak_permille']],key=lambda x:-x['value_per_hour_weak_permille'])): r['value_rank_weak']=i+1
rows.sort(key=lambda x:x.get('priority_rank',99))
priority={'formula_fa':'priority_score_raw = ضریب درس × (سؤال تخمینی کتاب ÷ ۱۶۰) × شاخص سختی × صفحات کنکوری؛ شاخص سختی = ۰٫۵×(میانگین سختی دروس books.json ÷ ۵) + ۰٫۵×(سختی نظرسنجی اردیبهشت ۱۴۰۴). priority_score نرمال‌شده به ۱۰۰ = «وزن کار لازم» (کتاب‌های پرضریب، سخت و حجیم زودتر و با زمان بیشتر شروع شوند).',
 'value_formula_fa':'value_per_hour_weak = (وزن در نمرهٔ کنکور × (۱−سختی) + وزن در سوابق ۱۲ × ۰٫۷۵) ÷ ساعت لازم برای سطح weak؛ بر حسب «هزارم نمرهٔ کل در هر ساعت». وزن کنکور = ۰٫۴ × ضریب درس/۳۸ × سهم سؤال کتاب از درس؛ وزن سوابق ۱۲ = ۰٫۴۳ × ضریب درس نهایی/۷۱٫۶۶. نهایی‌های یازدهم برای داوطلب ۱۴۰۶ قبلاً برگزار شده‌اند (فقط ثبت شد).',
 'difficulty_sources':['notruphil_difficulty','medicalstus_avg','books.json lesson difficulty (v1/v2 derived)'],'status':'derived from sourced inputs; survey is self-selected (bias)','books':rows}
# weak-student plans
weak={
 'principle_fa':standards_weak if (standards_weak:=None) else 'آزمون تشخیصی → ترمیم پیش‌نیاز همان گلوگاه → ویدیو/درسنامه کوتاه → تمرین کتاب → تست آموزشی → زمان‌دار (standards.json weak_students).',
 'arabic':{'weeks_total':{'very_weak':12,'weak':8},'daily_min':{'vocab_leitner':10,'core':[40,60]},
   'steps':[{'step':1,'weeks':2,'topics_fa':'پیش‌نیاز متوسطهٔ اول: ضمایر، ماضی/مضارع/امر/نهی و صرف ۱۴ صیغه، فعل منفی، وزن و ریشهٔ سه‌حرفی','book':'عربی ۷-۹ (پیش‌نیاز)'},
            {'step':2,'weeks':2,'topics_fa':'عربی دهم درس ۱ و ۲ (وزن و حروف اصلی، اسم فاعل/مفعول/مبالغه)','book_id':'arabi10','lesson_ns':[1,2]},
            {'step':3,'weeks':2,'topics_fa':'عربی دهم درس ۵ و ۶ (جملهٔ فعلیه و اسمیه)','book_id':'arabi10','lesson_ns':[5,6]},
            {'step':4,'weeks':3,'topics_fa':'عربی یازدهم درس ۱، ۲، ۴، ۵','book_id':'arabi11','lesson_ns':[1,2,4,5]},
            {'step':5,'weeks':2,'topics_fa':'عربی دهم درس ۳ و ۴، سپس بقیه + ترجمه','book_id':'arabi10','lesson_ns':[3,4,7,8]},
            {'step':6,'weeks':'parallel','topics_fa':'عربی دوازدهم طبق برنامهٔ هفتگی (strategy.weekly_syllabus)','book_id':'arabi12'}],
   'order_source':'standards.json arabic_chain (afshar50)','translation_share':'≈۴۰٪ سؤالات (۸ از ۲۰)',
   'videos':[{'name_fa':'آلاء – صفر تا صد عربی انسانی یازدهم (پدرام علیمرادی)','free':True,'sessions_listed':15,'total_min_listed':436,'avg_min':29,'per_lesson_min_approx':62,'src':'alaa_ar11'},
             {'name_fa':'آلاء – صفر تا صد عربی انسانی دوازدهم (پدرام علیمرادی)','free':True,'sessions_listed':13,'total_min_listed':405,'avg_min':31,'per_lesson_min_approx':81,'src':'alaa_ar12'},
             {'name_fa':'باماکلاس / آلاء / حرف آخر (کل دوره)','hours':{'bamaclass_8_lessons':16.5,'alaa':21,'harfeakhar':45},'src':'standards.json weak_students.video_first'}],
   'status':'sourced order + derived weeks/minutes'},
 'math':{'weeks_total':{'very_weak':10,'weak':7},'daily_min':{'core':[45,60],'mixed_review_tests':15},
   'steps':[{'step':1,'weeks':2,'topics_fa':'پیش‌نیاز: اعداد علامت‌دار، کسر، درصد، توان و ریشه، اتحاد و تجزیه، معادلهٔ درجهٔ اول','book':'متوسطهٔ اول + ابتدای ریاضی دهم'},
            {'step':2,'weeks':1,'topics_fa':'برد سریع ۱: منطق ریاضی و استدلال (یازدهم فصل ۱)؛ مستقل و ۵-۶ ساعت','book_id':'riazi11','lesson_ns':[1,2]},
            {'step':3,'weeks':2,'topics_fa':'برد سریع ۲: آمار دهم (کار با داده‌ها، شاخص‌ها، نمودارها) + آمار یازدهم (سری زمانی حذف)','book_id':'riazi10','lesson_ns':[8,9,10,11,12]},
            {'step':4,'weeks':2,'topics_fa':'شمارش و احتمال دوازدهم (درس ۱-۳)','book_id':'riazi12','lesson_ns':[1,2,3]},
            {'step':5,'weeks':1,'topics_fa':'دنبالهٔ حسابی و هندسی (دوازدهم)','book_id':'riazi12','lesson_ns':[5,6]},
            {'step':6,'weeks':2,'topics_fa':'معادلهٔ درجهٔ دوم و تابع (دهم) → تابع یازدهم','book_id':'riazi10','lesson_ns':[1,2,3,4,5,6,7]},
            {'step':7,'weeks':'parallel','topics_fa':'بقیهٔ دوازدهم (توان گویا، تابع نمایی) طبق برنامهٔ هفتگی'}],
   'order_source':'standards.json math_chain + quick wins (afshar50, medicalstus); ترتیب «بردهای سریع» derived',
   'videos':[{'name_fa':'آلاء – صفر تا صد ریاضی انسانی کنکور (مهدی امینی‌راد)','free':True,'sessions_listed':59,'total_min_listed':1577,'avg_min':27,'note_fa':'از «مقدمه: توان و ریشه، اتحاد، معادله» شروع می‌شود؛ مناسب پیش‌نیاز','src':'alaa_math'},
             {'name_fa':'آلاء – ریاضی و آمار دوازدهم (رئوف مهرخواه)','free':None,'session_examples_min':[38,42],'src':'alaa_math'}],
   'konkur_reality_fa':'میانگین درصد ریاضی انسانی بسیار پایین است (۱۴۰۰: ۱٫۵٪؛ پیش‌بینی اردیبهشت ۱۴۰۴: ۱۰٪) پس هر تست درست تراز زیادی می‌آورد؛ ولی ریاضی ۳ در سوابق ضریب ۷٫۷۱ دارد و نهایی آن از کنکور مهم‌تر است.',
   'sources_kr':['bekhun_math','medicalstus_avg'],'status':'derived weeks + sourced order'},
 'aruz':{'weeks_total':6,'daily_min':[15,20],'nightly_bayts':10,
   'steps':[{'week':1,'topics_fa':'صامت و مصوت، خط عروضی (تلفظ ملاک است)، هجای کوتاه/بلند/کشیده'},{'week':2,'topics_fa':'تقطیع هجایی و نشانه‌ها (U و −)؛ روزی ۱۰ مصراع'},{'week':3,'topics_fa':'ارکان (فاعلاتن، مفاعیلن، مستفعلن، فعولن، مفتعلن...) و ۸-۱۰ وزن پرکاربرد؛ برای هر وزن یک بیت شاهد حفظ شود'},{'week':4,'topics_fa':'اختیارات زبانی: حذف همزه، تغییر کمیت مصوت‌ها، تسکین/تبدیل'},{'week':5,'topics_fa':'اختیارات وزنی: فاعلاتن به جای فعلاتن، دو کوتاه ↔ یک بلند، قلب'},{'week':6,'topics_fa':'وزن‌های دوری و نیمایی + قافیه و ردیف (حروف قافیه، روی)'}],
   'then_fa':'از هفتهٔ ۷: روزانه ۱۰ تست عروض مختلط (فاصله‌دار)؛ تسلط نسبی در ۱-۲ ماه (mana).','method_fa':'سماعی/شنیداری (زلفی رتبه ۱): بیت را بلند بخوان و با بیت شاهد هم‌وزن مقایسه کن.',
   'videos':[{'name_fa':'آلاء – صفر تا صد ادبیات و زبان فارسی انسانی کنکور (محمد صادقی): درس‌های شعر/وزن/هجا/تقطیع/اختیارات + تست بازآموزی عروضی','free':True,'sessions_listed':43,'avg_min':43,'example_min':[71,45],'src':'alaa_fonoon_konkur'},
             {'name_fa':'آلاء – صفر تا صد علوم و فنون کنکور (میثم حسین‌خانی) – جلسات اختیارات','free':True,'avg_min':None,'src':'alaa_aruz_hk'},
             {'name_fa':'مکتب‌خونه – آموزش وزن شعر (علم عروض)','free':None,'sessions':16,'total_min':60,'min_per_video':[2,6],'src':'maktab_aruz'}],
   'sources':['hafezsher_aruz','kanoon_aruz_article','rank_zolfi'],'status':'sourced order + derived weeks'},
 'english_nahaei':{'weeks_total':{'very_weak':10,'weak':6},'daily_min':{'vocab_leitner':[10,15],'grammar_or_reading':[20,30],'listening':10},
   'exam_blueprint_40':{'listening':9,'reading':10,'writing':8,'vocabulary':6,'grammar':7,'note_fa':'Listening و Reading بخشی از متن خارج کتاب (در سطح کتاب) است.','src':'gaameakhar_en'},
   'steps':[{'step':1,'weeks':3,'topics_fa':'پایه: to be، حال ساده و گذشتهٔ ساده، ضمایر، ۱۰۰۰ واژهٔ پایه (۵۰ درس × ۲۰ واژه)','src':'rms_en'},
            {'step':2,'weeks':'۲ هفته برای هر درس انگلیسی ۱۲ (۳ درس)','topics_fa':'به ترتیب بخش‌های کتاب: New Words → Reading → Grammar → Listening (فایل صوتی کتاب) → Writing؛ کتاب کار همان درس'},
            {'step':3,'weeks':'۴ هفتهٔ آخر قبل از نهایی','topics_fa':'سؤال‌های نهایی سال‌های قبل با زمان واقعی؛ هر هفته یک گلوگاه (moshaverekonkur_en)'}],
   'videos':[{'name_fa':'لیموناد – آموزش رایگان زبان انگلیسی پایهٔ دوازدهم','free':True,'lessons':24,'total_min':463,'avg_min':19,'src':'limoonad_en12'}],
   'note_fa':'زبان در کنکور ۱۴۰۶ انسانی تستی نیست؛ فقط نهایی دوازدهم با ضریب ۶٫۰۵ در سوابق.','sources':['rabin_en','rms_en','gaameakhar_en','moshaverekonkur_en'],'status':'sourced blueprint + derived weeks'},
}
top_value=[(r['book_id'],r['value_per_hour_weak_permille']) for r in sorted([x for x in rows if x['value_per_hour_weak_permille']],key=lambda x:-x['value_per_hour_weak_permille'])[:12]]
weak['overall_score_strategy']={'ranking_value_per_hour_weak':top_value,
 'rules_fa':['اول نهایی دوازدهم: ۶۰٪ نمرهٔ کل از سوابق است (۴۳٪ دوازدهم). فارسی ۳ (۱۱٫۰۹)، فنون ۳ (۸٫۶۸)، دینی ۳ (۸٫۴۷)، ریاضی ۳ و جغرافیا ۳ (۷٫۷۱) بیشترین وزن را دارند.',
  'در کنکور، دروس «حفظی-مفهومی» با سختی کمتر (اقتصاد، روان‌شناسی، جامعه‌شناسی، عربی) بیشترین درصد قابل‌کسب در ساعت را دارند؛ ریاضی و فلسفه/منطق سخت‌ترین‌اند ولی میانگین پایین آن‌ها یعنی هر تست درست تراز زیادی می‌دهد.',
  'برای خیلی‌ضعیف: ریاضی را رها نکن؛ «بردهای سریع» (منطق ریاضی، آمار، شمارش/احتمال، دنباله) را بخوان و بقیه را برای نهایی نگه دار.',
  'نمرهٔ منفی: فقط وقتی حداقل یک گزینه را با اطمینان حذف کرده‌ای پاسخ بده (derived؛ هر غلط یک‌سوم نمرهٔ درست کم می‌کند).'],
 'status':'derived from priority.books'}
daily_order={'rules_fa':['بلوک اول روز (ذهن تازه): درس محاسباتی/قاعده‌ای (ریاضی، عربی قواعد، منطق، عروض).','بلوک دوم: درس مفهومی پرضریب (فنون/ادبیات، فلسفه، جامعه‌شناسی).','بلوک‌های بعد: حفظی (تاریخ، جغرافیا، روان‌شناسی، اقتصاد) و تست آن‌ها.','آخر شب: ۱۵-۳۰ دقیقه مرور همان روز + لغت عربی/انگلیسی با لایتنر.','هر روز حداقل یک درس از «دوازدهم» و یکی از «پایه» (هم‌خوان با زوج‌درس‌های کانون).','دو درس شبیه (مثلاً تاریخ و جغرافیا) پشت‌سرهم نباشند.'],'status':'derived (standards.json subjects_per_day + rank interviews)'}
first_target=syl['first_target']
strategy={'schema':'strategy.v3','generated':'1405/09/07','legend_fa':'خروجی پژوهش v3 برای موتور برنامه‌ریز. status هر بخش: sourced | derived | null. منابع در sources با فیلد verified (fetched=صفحه باز شد؛ snippet=فقط متن نتیجهٔ جست‌وجو).',
 'konkur_date':{'estimate_jalali':exam['konkur_date_estimate_jalali'],'conservative_jalali':exam['konkur_date_conservative_jalali'],'note_fa':'همهٔ مؤسسه‌ها آخرین آزمون مطابق کنکور را ۴ تیر ۱۴۰۶ گذاشته‌اند و سایت گاج شمارش معکوس «کنکور تیرماه» دارد (snippet)؛ پس تاریخ محافظه‌کارانهٔ تیر محتمل‌تر است. هفته‌های بعد از ۱۴۰۶/۰۴/۱۱ با after_conservative_konkur=true علامت خورده‌اند.'},
 'sources':SRC,'institutes':institutes,'phases':phases,'hours_per_day_by_level':{'values':hours,'status':'derived from rank_hours + standards.json phases.nowruz'},'rank_hours':rank_hours,
 'test_share_of_study_time_by_phase':{'values':test_share,'status':'derived from rank interviews (۵۰-۷۰٪ تست در طول سال، ۸۰-۹۰٪ بعد از نوروز)'},
 'daily_subject_order':daily_order,
 'weekly_syllabus':{'algorithm_fa':'هدف تجمعیِ هر کتاب دوازدهم = بیشترین درسی که تا هر آزمون قلم‌چی پرسیده می‌شود (آزمون ۱۳ آذر به‌عنوان مهلت جبرانی کنار گذاشته شد تا داوطلبی که از امروز شروع می‌کند ۳ هفته برای درس‌های اول وقت داشته باشد). درس‌های جدید بین دو مهلت به نسبت صفحه بین هفته‌ها پخش شده‌اند. کتاب‌های پایه = دور دوم قلم‌چی (۲۷ آذر تا ۲۱ اسفند)؛ درس‌هایی از پایه که در این دور نیستند (روان‌شناسی ۱-۴، منطق ۱-۴، فلسفه ۱ درس ۱-۵، اقتصاد ۱-۶، کل فنون ۱۰ و عربی ۱۰ که در دور پاییز قلم‌چی بودند) به‌صورت derived در هفته‌های ۴ تا ۱۵ پخش شدند. هفتهٔ هر آزمون جمع‌بندی/نهایی/کنکور، آیتم review_for_exam دارد.',
   'kinds':{'catch_up':'درس‌هایی که قلم‌چی تا ۲۷ آذر پرسیده و باید جبران شود','new':'پیشروی جدید دوازدهم','base_pass':'دور پایه طبق قلم‌چی','base_first_pass_extra':'درس پایه خارج از دور پیشروی قلم‌چی (derived)','review_for_exam':'مرور محدودهٔ آزمون جمع‌بندی/نهایی/کنکور آن هفته','full_mock_and_error_review':'آزمون جامع + دفتر خطا'},
   'weeks':syl['weeks'],'status':'derived mainly from kanoon (sourced)'},
 'top_rank_practices':{'method_fa':'۲۰ صفحهٔ مصاحبه باز و متن پاسخ‌ها (بدون جمله‌های پرسشی) با کلیدواژه کدگذاری شد؛ شمارش تقریبی است.','n_sources':len(RANK),'practices':practices},
 'evidence_rules':EV,
 'weak_student_plans':weak,
 'book_priority':priority,
 'assessment':assessment_v3.ASSESSMENT,
 'gaps':['تقویم و بودجه‌بندی گاج ۱۴۰۵-۱۴۰۶ (سایت در دسترس نبود)','بودجه‌بندی کتاب‌به‌کتاب ماز، خیلی سبز و گزینه دو در JSON نیامد (فقط تاریخ و عنوان/محدودهٔ درصدی)','ساعت مطالعهٔ هفتگیِ پیشنهادی رسمی مؤسسه‌ها','تاریخ رسمی کنکور و نهایی ۱۴۰۶','تفکیک رسمی سؤال منطق/فلسفه و عروض/آرایه','طول ویدیوهای آلاء فقط برای جلسه‌هایی که در HTML مدت داشتند شمرده شد','حذفیات رسمی ۱۴۰۶']}
os.makedirs(D,exist_ok=True)
json.dump(strategy,open(D+'strategy.json','w'),ensure_ascii=False,indent=1)
# extend books.json (backup first)
if not os.path.exists(D+'books.v2.json'): shutil.copy(D+'books.json',D+'books.v2.json')
pmap={r['book_id']:r for r in rows}
wmap={}
for w in syl['weeks']:
    for it in w['items']:
        if it['kind'] in ('catch_up','new','base_pass','base_first_pass_extra') and it['book_id']:
            for n in it['lesson_ns']: wmap.setdefault((it['book_id'],n),w['week_n'])
for b in books:
    r=pmap[b['id']]
    b['priority_v3']={'priority_score':r['priority_score'],'priority_rank':r.get('priority_rank'),'value_per_hour_weak_permille':r['value_per_hour_weak_permille'],'value_rank_weak':r.get('value_rank_weak'),'difficulty_index':r['difficulty_index'],'weight_in_total_score':r['weight_in_total_score']}
    for l in b['lessons']:
        l['kanoon_v3_target_date']=first_target.get(f"{b['id']}#{l['n']}")
        l['syllabus_week_v3']=wmap.get((b['id'],l['n']))
json.dump(books,open(D+'books.json','w'),ensure_ascii=False,indent=1)
st=json.load(open(D+'standards.json'))
if not os.path.exists(D+'standards.v2.json'): shutil.copy(D+'standards.json',D+'standards.v2.json')
st['v3_refs']={'evidence_rules':'strategy.json#/evidence_rules','weekly_syllabus':'strategy.json#/weekly_syllabus','assessment':'strategy.json#/assessment','note_fa':'v3: قوانین شاهدمحور و برنامهٔ هفتگی در strategy.json'}
json.dump(st,open(D+'standards.json','w'),ensure_ascii=False,indent=1)
print('ok', len(syl['weeks']))
for r in rows[:30]: print(r['book_id'],r['priority_score'],r.get('priority_rank'),r['value_per_hour_weak_permille'],r.get('value_rank_weak'),r['weak_hours_estimate'])
print([ (p['id'],p['n_sources']) for p in practices])
