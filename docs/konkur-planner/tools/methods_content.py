# Subject reading methods and per-kind lesson steps for methods.json and lesson tips.
# Grounding: research_v3/v4/v5.md, standards.json, strategy_v5.json, and Persian counseling pages
# fetched 1405/09/08 (see SRC). No teacher, institute or product names in text.
import math, datetime

LEGEND = ('minutes برای هر سطح است. step.kind: read = خواندن فعال (با زمان هر صفحهٔ سطح مقیاس می‌شود)، '
          'test = تست آموزشی، analysis = تحلیل، write = تشریحی، review = مرور/بازیابی. '
          'دقیقه‌های درس‌ها از minutes_by_level کتاب‌ها و نسبت‌های strategy_v5.subject_splits (یا نسبت derived برای درس‌های بدون داده) ساخته شده؛ '
          'تعداد تست هر درس derived از الگوی جلسهٔ تثبیت v4؛ زمان هر تست آموزشی = ۳٫۵ برابر زمان کنکور آن درس.')

SRC = {
 'farsi': ['research_v5.md#4-3', 'https://homay.academy/%D8%B1%D9%88%D8%B4-%D9%85%D8%B7%D8%A7%D9%84%D8%B9%D9%87-%D8%A7%D8%AF%D8%A8%DB%8C%D8%A7%D8%AA-%D8%A7%D9%86%D8%B3%D8%A7%D9%86%DB%8C-%D8%A8%D8%B1%D8%A7%DB%8C-%D8%A7%D9%85%D8%AA%D8%AD%D8%A7%D9%86'],
 'qarabat': ['https://rabinedu.com/general-study-method/the-method-of-semantic-affinity/', 'https://www.jafarisaeed.ir/%D9%82%D8%B1%D8%A7%D8%A8%D8%AA-%D9%85%D8%B9%D9%86%D8%A7%DB%8C%DB%8C/', 'https://www.kanoon.ir/Article/250119'],
 'arayeh': ['https://rabinedu.com/general-study-method/persian-literature-study-method/', 'research_v5.md#2'],
 'zaban': ['research_v5.md#4-3', 'https://tamland.ir/1402/09/12/%D8%B1%D9%88%D8%B4-%D9%85%D8%B7%D8%A7%D9%84%D8%B9%D9%87-%D8%AF%D8%B1%D8%B3-%D9%81%D8%A7%D8%B1%D8%B3%DB%8C'],
 'fonoon': ['research_v3.md#4 عروض', 'https://konkur.in/91536/', 'research_v5.md#4-3'],
 'arabic': ['research_v3.md#4 عربی', 'research_v5.md#4-1', 'https://avije.org/the-method-of-studying-arabic-for-the-top-ranks-of-the-entrance-examination/'],
 'dini': ['https://darsbama.com/best-way-to-study-for-general-lesson/', 'research_v4.md#5'],
 'english': ['research_v3.md#4 انگلیسی', 'research_v5.md#4-2'],
 'history': ['https://rabinedu.com/ensani-counseling/ensani-study-method/history/', 'research_v5.md#1-5'],
 'geography': ['https://rabinedu.com/ensani-counseling/ensani-study-method/geography/'],
 'sociology': ['https://rabinedu.com/ensani-counseling/ensani-study-method/sociology/', 'https://ghalamchi.co/articles/ravesh-motale-jameeh-shenasi-ensani-konkur-nahaei'],
 'philosophy': ['https://rabinedu.com/ensani-counseling/ensani-study-method/philosophy/'],
 'logic': ['https://notruphil.com/%d8%b1%d9%88%d8%b4-%d9%85%d8%b7%d8%a7%d9%84%d8%b9%d9%87-%d9%81%d9%84%d8%b3%d9%81%d9%87-%d9%88-%d9%85%d9%86%d8%b7%d9%82-%d8%a8%d8%b1%d8%a7%db%8c-%da%a9%d9%86%da%a9%d9%88%d8%b1/'],
 'psychology': ['https://moshaverekonkur.ir/articles/ravesh-motalee-ravanshenasi-konkur'],
 'economy': ['https://bahareman.com/method-study-economics-konkur/'],
 'math': ['research_v3.md#4 ریاضی', 'research_v5.md#4-4', 'https://journals.sagepub.com/doi/10.1177/1529100612453266'],
 'farhangian': ['research_v4.md#4', 'https://konkoorsalam.ir/farhangian-exam-counseling/'],
}
KIND_SRC = {'aruz': 'zolfi', 'arayeh': 'rabin_lit', 'tarikh_adab': 'v5', 'sabk': 'moshaveran_fonoon', 'tahlil_matn': 'rabin_lit',
            'farsi': 'homay_farsi', 'negaresh': 'v4', 'dini': 'darsbama_dini', 'arabic': 'v5', 'math': 'v5',
            'history': 'rabin_hist', 'geography': 'rabin_geo', 'sociology': 'rabin_soc', 'philosophy': 'rabin_phil',
            'logic': 'notruphil_logic', 'psychology': 'moshaver_psych', 'economy': 'bahareman_econ', 'english': 'v5'}

KIND_TASTI = {
 'aruz': ['هر بیت درسنامه را هجابندی و تقطیع کن، بعد وزنش را با بیت شاهد بسنج و ۱۰ تست عروض بزن.',
          'هر شب ۱۵ تا ۲۰ دقیقه و ۱۰ بیت تقطیع کن؛ عروض با تمرین شنیداری کوتاه و پیوسته جا می‌افتد.'],
 'arayeh': ['تعریف هر آرایه را با شاهد کتاب بخوان، بعد بیت‌های کتاب را بپوشان و آرایه‌ها را از حافظه پیدا کن.',
            'آرایه مهارتی است؛ امشب ۱۰ دقیقه بیت‌های همین درس را دوباره بررسی کن و چند تست آرایه بزن.'],
 'tarikh_adab': ['شاعر، اثر، قرن و سبک را در یک جدول بنویس و هفته‌ای یک‌بار از حافظه پرش کن.',
                 'نام اثرها را با کارت مرور کن و در دقیقه‌های مرده یک دور سریع بزن.'],
 'sabk': ['ویژگی‌های زبانی، ادبی و فکری این دوره را جدول سه‌ستونه کن و برای هر ستون یک بیت نمونه بنویس.',
          'ویژگی‌های این سبک را با دورهٔ قبل مقایسه کن؛ تست‌ها بیشتر روی تفاوت دوره‌ها می‌پرسند.'],
 'tahlil_matn': ['نمونه‌های کتاب را در سه قلمرو زبانی، ادبی و فکری تحلیل کن؛ این چارچوب پایهٔ بقیهٔ کتاب است.',
                 'یک بیت خارج کتاب بردار و همان سه قلمرو را رویش پیاده کن.'],
 'arabic': ['اول لغت‌های واژه‌نامهٔ درس، بعد ترجمهٔ متن، بعد قاعده با پنج تست، و آخر یک درک مطلب کوتاه.',
            'متن و جمله‌های تمرین را کامل ترجمه و تجزیه کن؛ ترجمه تخمیناً ۴۰ درصد سؤال‌های عربی است.'],
 'math': ['درسنامه یا ویدیو را با مثال‌های حل‌شده ببین، کار در کلاس را خودت حل کن، بعد تست آموزشی بزن.',
          'هر شب ۵ تست مختلط از این درس و درس‌های قبلی بزن تا روش‌ها قاطی شوند و بمانند.'],
 'history': ['اول تصویر کلی درس، بعد خط زمان رویدادها و کنار هر رویداد یک علت و یک پیامد.',
             'جدول شخصیت، نقش و رویداد این درس را بساز و بعد از تست، غلط‌ها را به خط زمان برگردان.'],
 'geography': ['نقشهٔ درس را خالی بکش و از حافظه پر کن، زیر هر نمودار یک جمله تفسیر بنویس، بعد تست بزن.',
               'مفهوم‌های درس را کوتاه با مثال بنویس و ناحیه‌ها یا پدیده‌های شبیه را در جدول مقایسه کن.'],
 'sociology': ['هر مفهوم را با واژهٔ کتاب در یک جمله بنویس و مفهوم‌های هم‌خانواده را در جدول مقایسه بگذار.',
               'برای هر مفهوم یک مثال روزمره بنویس و بعد از تست، هر غلط را به سطر جدول مقایسه برگردان.'],
 'philosophy': ['هر پاراگراف را با پرسش ادعا و دلیل بخوان و ایدهٔ هر فیلسوف را در دو جمله بنویس.',
                'نقشهٔ ارتباط دیدگاه‌های این درس را بکش و بعد از تست، استدلال گزینهٔ درست را بازنویسی کن.'],
 'logic': ['قاعده را با مثال کتاب یاد بگیر، کار در کلاس را حل کن و تا این درس جا نیفتاده سراغ درس بعد نرو.',
           'منطق را ریاضی‌وار تمرین کن: قاعده، مثال، تمرین، تست، و تحلیل گزینه‌های غلط.'],
 'psychology': ['هر مفهوم را با تعریف، مرز با مفهوم نزدیک و یک نشانهٔ تشخیص بازسازی کن، بعد مثال‌های کتاب را بسنج.',
                'رابطه‌های درس را به زنجیرهٔ عامل، فرایند و نتیجه تبدیل کن و برای هر مفهوم یک نزدیک‌مثال بساز.'],
 'economy': ['هر زیرعنوان را بخوان، کتاب را ببند و در دو جمله توضیح بده، بعد همان جلسه تست آموزشی بزن.',
             'کنار هر رابطه یا نمودار بنویس هر جزء چه معنی‌ای دارد؛ اول مثال ساده، بعد تست تشخیص روش.'],
}
KIND_TASHRIHI = {
 'farsi': ['معنی بیت‌ها و مفهوم هر بند را بنویس؛ معنی و مفهوم ۸ نمره از ۲۰ فارسی نهایی است.',
           'لغت، املا و دستور همین درس را با پرسش‌های کارگاه متن‌پژوهی تمرین کن.',
           'آرایه‌های درس را در بیت‌ها علامت بزن و حفظ شعر لازم را با کارت تکرار کن.'],
 'negaresh': ['یک متن کوتاه با الگوی همین درس بنویس و با نمونهٔ کتاب مقایسه کن.'],
 'dini': ['هر آیه را به پیامی که متن درس از آن می‌گیرد وصل کن و متن را به پرسش و پاسخ تبدیل کن.',
          'پاسخ پرسش‌های درس را بدون کتاب بنویس و فقط بخشی را که نتوانستی دوباره بخوان.'],
 'english': ['واژه‌ها، گرامر و ریدینگ همین درس را جدا تمرین کن و یک متن کوتاه Writing با الگوی درس بنویس.',
             'سؤال‌های نهایی سال‌های قبل همین درس را زمان‌دار جواب بده و با پاسخ‌نامه تصحیح کن.'],
 'arabic': ['ترجمهٔ جمله‌های متن و تمرین‌ها را کامل بنویس؛ در نهایی ترجمهٔ دقیق بیشترین بارم را دارد.',
            'لغت‌ها و قاعدهٔ درس را با سؤال‌های نمونهٔ نهایی بنویس و تصحیح کن.'],
 'history': ['رویداد، علت و پیامد را در یک پاسخ کامل بنویس و پرسش‌های پایان درس را جواب بده.'],
 'geography': ['مفهوم، دلیل و نتیجه را کامل بنویس و نقشه یا نمودار درس را بکش و تفسیر کن.'],
 'sociology': ['تعریف‌ها را با واژه‌های کتاب و کنار هر کدام یک مثال بنویس.'],
 'philosophy': ['استدلال را کامل بنویس: ادعا، دلیل و نتیجه؛ اصطلاح‌ها را با واژهٔ کتاب بیاور.'],
 'math': ['مسئله‌ها و کار در کلاس را کامل و مرحله‌به‌مرحله بنویس؛ در نهایی راه‌حل نمره دارد.'],
 'aruz': ['تقطیع و نام وزن چند بیت را کامل روی کاغذ بنویس و با پاسخ‌نامه بسنج.'],
 'arayeh': ['آرایه‌های بیت‌های کتاب را با توضیح یک‌خطی بنویس.'],
 'tarikh_adab': ['نام شاعر و اثر و قرن را بدون نگاه بنویس.'],
 'sabk': ['ویژگی‌های سبک را در سه قلمرو، هر کدام با یک نمونه بنویس.'],
 'tahlil_matn': ['یک نمونه را در سه قلمرو زبانی، ادبی و فکری کامل تحلیل کن.'],
}

LEVELS = ['very_weak', 'weak', 'medium', 'good', 'excellent']
TEST_MULT = {'very_weak': 0.5, 'weak': 0.7, 'medium': 1.0, 'good': 1.2, 'excellent': 1.4}

# subject methods: (key, title, rtp_key, pace_sec, tasti_steps, tashrihi_steps, notes)
# step = (name, kind, medium_minutes, what)
SUBJECTS = [
 ('farsi', 'ادبیات و فارسی عمومی', 'farsi_general', None, None,
  [('معنی و مفهوم', 'read', 25, 'بیت‌ها را درست بخوان، به نثر برگردان و پیام هر بند را بنویس.'),
   ('لغت و املا', 'read', 10, 'معنی را بپوشان و از حافظه بگو؛ واژه‌های املایی را یک بار بنویس.'),
   ('دستور', 'read', 10, 'نکته‌های دستوری را با جمله‌های خود درس تمرین کن.'),
   ('آرایه', 'read', 10, 'آرایه‌های بیت‌ها را پیدا کن و علامت بزن.'),
   ('تاریخ ادبیات و حفظ شعر', 'read', 5, 'نام اثر و شاعر و بیت‌های حفظی را با کارت مرور کن.'),
   ('تشریحی', 'write', 20, 'سؤال‌های نمونهٔ نهایی همین درس را بنویس و با بارم تصحیح کن.')],
  'نسبت دقیقه‌ها از بارم فارسی نهایی: معنی و مفهوم ۸، دستور ۴، آرایه ۳، املا ۲، تاریخ ادبیات و حفظ ۲، لغت ۱ از ۲۰.'),
 ('qarabat', 'قرابت معنایی', 'literature_fonoon', 60,
  [('درست‌خوانی', 'read', 5, 'بیت را با مکث و آهنگ درست بخوان.'),
   ('بازگردانی به نثر', 'read', 8, 'اجزای جمله را مرتب کن و معنی ساده بنویس.'),
   ('پیام اصلی', 'read', 7, 'از خودت بپرس شاعر چه پیامی می‌دهد؛ در بیت چندپیامی پیام اصلی را انتخاب کن.'),
   ('دسته‌بندی مفهوم', 'review', 5, 'مفهوم را در دفتر مفهوم‌های پرتکرار ثبت کن.'),
   ('تست قرابت', 'test', 10, '۵ تا ۱۰ تست قرابت بزن و گزینه‌ها را با پیام اصلی بسنج.'),
   ('تحلیل', 'analysis', 8, 'برای هر غلط بنویس کدام کلیدواژه را اشتباه خواندی.')],
  None, 'قرابت روتین شبانهٔ کوتاه است، نه جلسهٔ طولانی.'),
 ('arayeh', 'آرایه‌های ادبی', 'literature_fonoon', 60,
  [('تعریف و شاهد', 'read', 12, 'تعریف هر آرایه را با بیت شاهد کتاب بخوان.'),
   ('یافتن از حافظه', 'review', 8, 'بیت‌ها را بپوشان و آرایه‌ها را نام ببر.'),
   ('تست آرایه', 'test', 12, 'تست‌های آرایه بزن؛ آرایه‌های شبیه مثل استعاره و مجاز را کنار هم بسنج.'),
   ('تحلیل', 'analysis', 8, 'غلط‌ها را با شاهد درست در دفتر خطا بنویس.')],
  [('توضیح آرایه', 'write', 15, 'آرایه‌های چند بیت کتاب را با توضیح یک‌خطی بنویس.')], 'آرایه و دستور مهارتی‌اند و در روتین شبانه دوره می‌شوند.'),
 ('zaban', 'زبان فارسی و دستور', 'farsi_general', 60,
  [('نکتهٔ دستوری', 'read', 12, 'نکته را با جمله‌های کتاب یاد بگیر.'),
   ('تمرین جمله', 'read', 10, 'همان نکته را در جمله‌های تازه تشخیص بده.'),
   ('تست', 'test', 10, 'تست دستور بزن.'), ('تحلیل', 'analysis', 8, 'خطا را به نکتهٔ دستوری برگردان.')],
  [('تشریحی دستور', 'write', 15, 'سؤال‌های دستور نهایی را با پاسخ کامل بنویس.')], None),
 ('fonoon_aruz', 'علوم و فنون و عروض', 'literature_fonoon', 60,
  [('عروض و قافیه', 'read', 25, 'هجابندی، تقطیع و وزن ابیات درسنامه؛ هر وزن با یک بیت شاهد.'),
   ('آرایه', 'read', 20, 'تعریف و شاهد و یافتن از حافظه.'),
   ('تاریخ ادبیات و سبک', 'read', 15, 'جدول شاعر، اثر، قرن و سبک.'),
   ('تست مختلط عروض', 'test', 12, '۱۰ تست مختلط عروض و آرایه.'),
   ('تحلیل', 'analysis', 10, 'غلط‌ها را با تقطیع درست بازنویسی کن.')],
  [('تشریحی فنون', 'write', 20, 'تقطیع کامل چند بیت و پاسخ سؤال‌های سبک و آرایه.')],
  'مسیر شش‌هفته‌ای عروض از صفر: هجا، تقطیع، ارکان و وزن‌های پرکاربرد، اختیارات زبانی، اختیارات وزنی، قافیه و ردیف.'),
 ('arabic_tarjome', 'عربی: ترجمه', 'arabic', 60,
  [('لغت درس', 'review', 5, 'واژه‌های واژه‌نامهٔ همین درس.'), ('ترجمهٔ متن', 'read', 20, 'متن را جمله‌به‌جمله ترجمه کن.'),
   ('تست ترجمه', 'test', 12, 'تست‌های ترجمه و تعریب.'), ('تحلیل', 'analysis', 8, 'ببین کدام قاعده یا لغت ترجمه را عوض کرد.')],
  [('ترجمهٔ کتبی', 'write', 15, 'ترجمهٔ کامل جمله‌های تمرین.')], 'ترجمه تخمیناً ۴۰ درصد سؤال‌های عربی است.'),
 ('arabic_qavaed', 'عربی: قواعد', 'arabic', 60,
  [('قاعده', 'read', 20, 'قاعدهٔ درس را با مثال‌های کتاب؛ هدف قاعده ترجمهٔ صحیح است.'),
   ('تست ترکیبی', 'test', 15, 'یک نکته و پنج تست ترکیبی پشتش.'), ('تحلیل', 'analysis', 10, 'غلط را به نکتهٔ قاعده برگردان.')],
  [('سؤال قواعد نهایی', 'write', 15, 'سؤال‌های قواعد نهایی را بنویس.')], None),
 ('arabic_loghat', 'عربی: لغت', 'arabic', 60,
  [('لایتنر', 'review', 10, 'لغت‌های تازهٔ همان درس و سررسیدهای جعبه.'), ('لغت در جمله', 'read', 5, 'هر لغت را در جملهٔ متن ببین.')],
  None, 'خیلی ضعیف روزی ۸ لغت تازه، ضعیف ۱۰، متوسط ۱۲، قوی ۱۵؛ وقتی صف مرور پر است لغت تازه اضافه نشود.'),
 ('dini', 'دین و زندگی', 'dini', None, None,
  [('آیات و پیام', 'read', 15, 'هر آیه را به پیامی که متن درس می‌گیرد وصل کن.'),
   ('متن به پرسش', 'read', 15, 'زیرعنوان‌ها را به پرسش تبدیل کن.'),
   ('بازیابی', 'review', 10, 'بدون کتاب جواب بده و فقط بخش ناقص را دوباره بخوان.'),
   ('تشریحی', 'write', 15, 'سؤال‌های نمونهٔ نهایی را بنویس.')], 'برای کاربر فقط نهایی است؛ کنکور ۱۴۰۶ دروس عمومی تستی ندارد.'),
 ('english', 'زبان انگلیسی', 'english', None, None,
  [('Vocabulary', 'review', 15, 'لایتنر و لغت در جمله.'), ('Grammar', 'read', 15, 'ساختار درس با سه جملهٔ خودت.'),
   ('Reading', 'read', 15, 'یک متن کوتاه و پرسش‌هایش.'), ('Listening', 'read', 7, 'فایل صوتی درس.'),
   ('Writing', 'write', 8, 'چند جمله با الگوی درس.')], 'نسبت دقیقه‌ها از بارم نهایی دوازدهم از ۴۰: Listening ۷، Vocabulary ۸، Grammar ۸، Reading ۱۰، Writing ۷.'),
 ('history', 'تاریخ', 'history', 48,
  [('تصویر کلی', 'read', 5, 'دوره، حکومت‌ها و جریان‌های فصل.'), ('متن با علت و پیامد', 'read', 25, 'کنار هر رویداد یک چرا و یک چه شد.'),
   ('خط زمان', 'review', 8, 'رویدادها را روی خط زمان بچین.'), ('جدول شخصیت و مکان', 'review', 7, 'نقش هر شخصیت و مکان در رویداد.'),
   ('تست', 'test', 12, 'تست آموزشی درس.'), ('تحلیل', 'analysis', 8, 'غلط را به خط زمان برگردان.')],
  [('پاسخ تشریحی', 'write', 15, 'رویداد، علت و پیامد در یک پاسخ؛ پرسش‌های پایان درس.')], None),
 ('geography', 'جغرافیا', 'geography', 48,
  [('مفهوم‌ها', 'read', 12, 'تعریف کوتاه با مثال.'), ('متن', 'read', 12, 'خواندن فعال متن.'),
   ('نقشهٔ خالی', 'review', 8, 'نقشه را از حافظه پر کن.'), ('تفسیر نمودار و جدول', 'review', 6, 'چه نشان می‌دهد و چه نتیجه‌ای می‌گیرم.'),
   ('تست', 'test', 10, 'تست آموزشی.'), ('تحلیل', 'analysis', 7, 'غلط را به نقشه یا جدول برگردان.')],
  [('پاسخ تشریحی', 'write', 15, 'مفهوم، دلیل، نتیجه؛ رسم و تفسیر نقشه.')], None),
 ('sociology', 'جامعه‌شناسی', 'sociology', 50,
  [('تعریف‌ها', 'read', 20, 'هر مفهوم با واژهٔ کتاب در یک جمله.'), ('جدول مقایسه', 'review', 10, 'مفهوم‌های هم‌خانواده کنار هم.'),
   ('مثال', 'review', 5, 'برای هر مفهوم یک مثال روزمره.'), ('تست', 'test', 10, 'تست آموزشی.'), ('تحلیل', 'analysis', 7, 'غلط را به سطر جدول برگردان.')],
  [('تعریف و مثال', 'write', 15, 'تعریف با واژهٔ کتاب و یک مثال.')], None),
 ('philosophy', 'فلسفه', 'philosophy', 60,
  [('متن با ادعا و دلیل', 'read', 25, 'برای هر پاراگراف ادعا و دلیل را بنویس.'), ('ایدهٔ فیلسوف', 'review', 8, 'هر فیلسوف در دو جمله.'),
   ('نقشهٔ مکاتب', 'review', 7, 'پیکان‌های پاسخ به، مخالف با، ادامهٔ.'), ('تست', 'test', 12, 'تست مفهومی.'),
   ('تحلیل', 'analysis', 10, 'استدلال گزینهٔ درست را بازنویسی کن.')],
  [('استدلال کامل', 'write', 15, 'ادعا، دلیل، نتیجه.')], None),
 ('logic', 'منطق', 'logic', 60,
  [('قاعده و مثال', 'read', 20, 'قاعده را با مثال کتاب.'), ('کار در کلاس', 'read', 15, 'تمرین‌ها را خودت حل کن.'),
   ('تست', 'test', 12, 'تست آموزشی.'), ('تحلیل', 'analysis', 10, 'دلیل غلط بودن هر گزینه.')], None,
  'منطق پیش‌نیاز فلسفه است و درس‌هایش به هم وصل‌اند.'),
 ('psychology', 'روان‌شناسی', 'psychology', 50,
  [('نقشهٔ پرسش درس', 'read', 5, 'پرسش مرکزی و زیرعنوان‌ها.'), ('تعریف و مرز', 'read', 25, 'تعریف، مرز با مفهوم نزدیک، نشانهٔ تشخیص.'),
   ('مثال و فعالیت', 'review', 10, 'مثال‌ها را پیش از دیدن پاسخ بسنج؛ نزدیک‌مثال بساز.'), ('زنجیرهٔ رابطه', 'review', 5, 'عامل، فرایند، نتیجه، شرط.'),
   ('تست', 'test', 15, 'تست مفهومی.'), ('تحلیل', 'analysis', 10, 'معیار انتخاب و دلیل رد نزدیک‌ترین رقیب.')], None,
  'درس‌ها بلندند؛ یک درس تازه در هر جلسه.'),
 ('economy', 'اقتصاد', 'economy', 60,
  [('متن فعال', 'read', 20, 'بخوان، کتاب را ببند، در دو جمله بگو.'), ('روابط و نمودار', 'read', 10, 'معنی هر جزء رابطه یا نمودار.'),
   ('مثال ساده', 'read', 5, 'یک مثال عددی یا موقعیتی.'), ('تست', 'test', 12, 'تست آموزشی همان جلسه.'),
   ('تحلیل', 'analysis', 8, 'نوع خطا: مفهوم، فرمول، محاسبه، برداشت.')], None, 'هر مبحث در همان جلسه به تست ختم شود.'),
 ('math', 'ریاضی و آمار', 'math', 90,
  [('درسنامه یا ویدیو', 'read', 25, 'مفهوم و روش.'), ('مثال حل‌شده', 'read', 10, 'مثال را بپوشان و خودت حل کن.'),
   ('تست آموزشی', 'test', 20, 'تست‌های هم‌مبحث.'), ('تست مختلط', 'test', 5, 'چند تست از فصل‌های قبل.'),
   ('تحلیل', 'analysis', 10, 'مرحلهٔ اشتباه را پیدا کن.')],
  [('حل تشریحی', 'write', 20, 'مسئله‌ها را مرحله‌به‌مرحله بنویس.')], 'از صفر: پیش‌نیاز دو هفته، بعد بردهای سریع: منطق ریاضی، آمار، شمارش و احتمال، دنباله‌ها.'),
 ('farhangian', 'فرهنگیان: هوش و تعلیم و تربیت', None, 120,
  [('آزمونک هوش', 'test', 40, '۲۰ تست زمان‌دار هوش و استعداد معلمی.'), ('تحلیل هوش', 'analysis', 20, 'تیپ هر غلط: درک مطلب، منطق، تحلیل، تجسم فضایی، هوش ریاضی.'),
   ('تعلیم و تربیت', 'read', 20, 'متن منبع و نکته‌ها.'), ('تست تعلیم و تربیت', 'test', 20, '۲۰ تست در ۲۰ دقیقه.')], None,
  'هوش ۶۰ تا ۸۰ ساعت و تعلیم و تربیت ۲۵ تا ۳۵ ساعت کل؛ در خرداد فقط آزمونک.'),
]

def _scale(kind, lv, rtp_row):
    if kind == 'read' and rtp_row: return rtp_row[LEVELS.index(lv)] / rtp_row[2]
    if kind == 'test': return TEST_MULT[lv]
    if kind == 'analysis': return {'very_weak': 0.6, 'weak': 0.8, 'medium': 1.0, 'good': 1.1, 'excellent': 1.2}[lv]
    return 1.0

def _steps(spec, rtp_row):
    out = []
    for name, kind, m, what in spec:
        out.append({'name': name, 'kind': kind, 'what': what,
                    'minutes': {lv: int(5 * round(max(3, m * _scale(kind, lv, rtp_row)) / 5)) if m >= 10 else max(3, round(m * _scale(kind, lv, rtp_row))) for lv in LEVELS}})
    return out

def subject_methods(std, s5):
    rtp = std['reading_time_per_page']['app_min_per_page_first_pass']
    res = {}
    for key, title, rk, pace, tasti, tash, note in SUBJECTS:
        row = rtp.get(rk) if rk else None
        d = {'title_fa': title, 'pace_sec_per_konkur_test': pace, 'sources': SRC.get(key.split('_')[0], SRC.get(key, [])),
             'tasti': None, 'tashrihi': None, 'notes_fa': note}
        if tasti:
            st = _steps(tasti, row); d['tasti'] = {'steps': st, 'total_minutes': {lv: sum(s['minutes'][lv] for s in st) for lv in LEVELS}}
        if tash:
            # tashrihi = reading steps of tasti (if any) + writing steps
            base = [s for s in tasti if s[1] == 'read'] if tasti else []
            st = _steps(base + tash, row); d['tashrihi'] = {'steps': st, 'total_minutes': {lv: sum(s['minutes'][lv] for s in st) for lv in LEVELS}}
        res[key] = d
    res['arabic_tarjome']['sources'] = SRC['arabic']; res['arabic_qavaed']['sources'] = SRC['arabic']; res['arabic_loghat']['sources'] = SRC['arabic']
    res['fonoon_aruz']['sources'] = SRC['fonoon']
    return res

# per-kind reading split of the lesson's minutes_by_level (fractions sum to 1)
SPLIT = {
 'aruz': [('هجابندی و تقطیع ابیات درسنامه', 0.35), ('ارکان و نام وزن با بیت شاهد', 0.35), ('تمرین‌ها و خودارزیابی کتاب', 0.30)],
 'arayeh': [('تعریف و شاهدهای کتاب', 0.4), ('یافتن آرایه در بیت‌ها از حافظه', 0.3), ('کارگاه و تمرین‌ها', 0.3)],
 'tarikh_adab': [('خواندن متن', 0.5), ('جدول شاعر، اثر، قرن، سبک', 0.3), ('پر کردن جدول از حافظه', 0.2)],
 'sabk': [('ویژگی‌های زبانی، ادبی، فکری', 0.5), ('جدول سه‌ستونه و مقایسه با دورهٔ قبل', 0.3), ('یک بیت نمونه برای هر ویژگی', 0.2)],
 'tahlil_matn': [('متن و نمونه‌ها', 0.5), ('تحلیل نمونه در سه قلمرو', 0.3), ('تمرین', 0.2)],
 'farsi': [('معنی و مفهوم بیت‌ها و بندها', 0.42), ('لغت و املا', 0.17), ('دستور', 0.17), ('آرایه', 0.17), ('تاریخ ادبیات و حفظ شعر', 0.07)],
 'negaresh': [('درسنامه و نمونهٔ کتاب', 0.5), ('نوشتن یک متن با الگوی درس', 0.5)],
 'dini': [('آیات و پیام‌ها', 0.35), ('متن درس به پرسش و پاسخ', 0.4), ('بازیابی بدون کتاب', 0.25)],
 'arabic': [('لغت واژه‌نامهٔ درس', 0.17), ('ترجمهٔ متن', 0.33), ('قاعدهٔ درس', 0.33), ('درک مطلب', 0.17)],
 'arabic_vw': [('لغت واژه‌نامهٔ درس', 0.25), ('ترجمهٔ متن', 0.42), ('قاعدهٔ درس', 0.33)],
 'math': [('درسنامه یا ویدیو', 0.55), ('مثال‌های حل‌شده', 0.2), ('کار در کلاس و تمرین', 0.25)],
 'history': [('تصویر کلی درس', 0.1), ('متن با علت و پیامد', 0.5), ('خط زمان', 0.2), ('جدول شخصیت و مکان', 0.2)],
 'geography': [('مفهوم‌ها با مثال', 0.35), ('متن', 0.3), ('نقشهٔ خالی', 0.2), ('تفسیر نمودار و جدول', 0.15)],
 'sociology': [('متن و تعریف‌ها با واژهٔ کتاب', 0.5), ('جدول مقایسهٔ مفهوم‌ها', 0.3), ('مثال برای هر مفهوم', 0.2)],
 'philosophy': [('متن با پرسش ادعا و دلیل', 0.55), ('ایدهٔ هر فیلسوف در دو جمله', 0.25), ('نقشهٔ دیدگاه‌ها', 0.2)],
 'logic': [('قاعده و مثال', 0.5), ('کار در کلاس و تمرین', 0.5)],
 'psychology': [('نقشهٔ پرسش درس', 0.1), ('تعریف، مرز و نشانهٔ تشخیص', 0.5), ('مثال‌ها و فعالیت‌ها', 0.25), ('زنجیرهٔ عامل، فرایند، نتیجه', 0.15)],
 'economy': [('متن فعال و بازگویی', 0.45), ('روابط، فرمول و نمودار', 0.3), ('مثال ساده', 0.25)],
 'english': [('Vocabulary', 0.25), ('Grammar', 0.25), ('Reading', 0.25), ('Listening', 0.12), ('Writing', 0.13)],
}
TASH_RATE = {'very_weak': 5, 'weak': 6, 'medium': 8, 'good': 10, 'excellent': 12}

def lesson_method(bk, L, kind, subj, lid, tests_for_lesson, PACE_OF, ANALYSIS, skip_sections, merge_ranges, book_excl,
                  week_start, topic, std):
    mins = L['minutes_by_level']
    in_konkur = bk.get('in_konkur'); nahaei = bk.get('is_final_exam')
    steps = []
    split_names = [n for n, _ in SPLIT[kind]]
    for idx, name in enumerate(split_names):
        mm = {}
        for lv in LEVELS:
            sp = SPLIT['arabic_vw'] if (kind == 'arabic' and lv == 'very_weak') else SPLIT[kind]
            frac = dict(sp).get(name, 0)
            mm[lv] = int(round(mins[lv] * frac))
        if any(mm.values()):
            steps.append({'name': name, 'kind': 'read', 'minutes': mm, 'what': _what(kind, name, L, topic)})
    tc = {lv: tests_for_lesson(kind, lv) for lv in LEVELS} if in_konkur else None
    if tc and all(tc.values()):
        pace = PACE_OF.get(subj, 60)
        tm = {lv: max(5, int(round(tc[lv] * pace * 3.5 / 60))) for lv in LEVELS}
        am = {lv: max(5, int(round(tm[lv] * ANALYSIS[lv]))) for lv in LEVELS}
        steps.append({'name': 'تست آموزشی', 'kind': 'test', 'minutes': tm, 'what': 'تست‌های همین درس، بدون فشار زمان؛ هر تست حدود ۳٫۵ برابر زمان کنکور.'})
        steps.append({'name': 'تحلیل', 'kind': 'analysis', 'minutes': am, 'what': 'پاسخ تشریحی هر تست غلط یا مشکوک؛ برچسب علت خطا و ثبت در دفتر خطا.'})
    else:
        tc = None
    tash = None
    if nahaei or not in_konkur:
        tmm = {lv: max(10, int(round(mins[lv] * 0.25 / 5) * 5)) for lv in LEVELS}
        q = {lv: max(2, int(round(TASH_RATE[lv] * tmm[lv] / 30))) for lv in LEVELS}
        steps.append({'name': 'تشریحی', 'kind': 'write', 'minutes': tmm,
                      'what': 'سؤال‌های نمونهٔ نهایی همین درس را کامل بنویس و با پاسخ‌نامه بارم بده.' if nahaei else 'چند پرسش درس را بنویس؛ این کتاب نهایی مؤثر ندارد.'})
        tash = q
    steps.append({'name': 'بازیابی پایانی', 'kind': 'review', 'minutes': {lv: 5 if lv in ('very_weak', 'weak') else 5 for lv in LEVELS},
                  'what': 'کتاب بسته: خلاصهٔ پنج‌خطی درس و سه پرسش از خودت.'})
    # skip ranges
    skips = []
    for scope in ('konkur', 'nahaei'):
        if scope == 'konkur' and not in_konkur: continue
        if scope == 'nahaei' and not nahaei: continue
        secs = skip_sections(L, scope)
        for s in secs:
            skips.append({'scope': scope, 'pages': [s['start_page'], s['end_page']], 'what': s['note_fa'], 'source': 'books.json sections'})
        for e in book_excl(bk['id'], scope):
            if e.get('lesson_n') in (None, L['n']):
                skips.append({'scope': scope, 'pages': e.get('pages'), 'what': e['section_fa'], 'source': e.get('source_url'), 'book_level': e.get('lesson_n') is None})
    if not in_konkur:
        skips.append({'scope': 'konkur', 'pages': [L['start_page'], L['end_page']], 'what': 'کل درس: در دفترچهٔ تستی کنکور ۱۴۰۶ نیست', 'source': 'books.json notes'})
    rd = [1, 3, 7, 14, 30]
    dates = None
    wk = L.get('syllabus_week_v3')
    if wk and wk in week_start:
        from jalali import jstr_to_date, date_to_jstr
        d0 = jstr_to_date(week_start[wk])
        dates = [date_to_jstr(d0 + datetime.timedelta(days=k)) for k in rd]
    notes = []
    if L.get('notes_fa'): notes.append(L['notes_fa'])
    if topic: notes.append(f'مبحث اصلی: {topic}')
    if in_konkur and L.get('est_konkur_questions'): notes.append(f'برآورد سؤال کنکور: {L["est_konkur_questions"]}')
    notes.append(f'سختی {L["difficulty"]} از ۵')
    if kind in ('math', 'arabic', 'aruz', 'logic'): notes.append('درس مهارتی: نیم درس در هر جلسه؛ تست مختلط شبانه.')
    return {'lesson_id': lid, 'book_id': bk['id'], 'n': L['n'], 'title_fa': L['title_fa'], 'content_type': kind, 'subject': subj,
            'pages': [L['start_page'], L['end_page']], 'page_count': L['pages'], 'in_konkur': bool(in_konkur), 'nahaei': bool(nahaei),
            'steps': steps, 'total_minutes': {lv: sum(s['minutes'][lv] for s in steps) for lv in LEVELS},
            'test_count_by_level': tc, 'tashrihi_questions_by_level': tash,
            'review_days': rd, 'review_dates_jalali': dates, 'syllabus_week': wk,
            'skip_ranges': skips, 'notes': notes}

def _what(kind, name, L, topic):
    extra = {
     'قاعدهٔ درس': f'قاعده: {topic}; هر نکته با پنج تست ترکیبی.' if topic else 'قاعدهٔ درس با مثال‌های کتاب؛ هر نکته با پنج تست ترکیبی.',
     'Grammar': f'{topic}; three sentences of your own.' if topic else 'grammar of the lesson; three sentences of your own.',
     'هجابندی و تقطیع ابیات درسنامه': 'هر بیت را هجابندی کن و خط عروضی بنویس.',
     'ارکان و نام وزن با بیت شاهد': 'ارکان هر بیت و نام وزن؛ بیت تازه را با بیت شاهد بسنج.',
     'خط زمان': 'رویدادهای درس را به ترتیب روی خط زمان بچین.',
     'نقشهٔ خالی': 'نقشهٔ درس را بی‌برچسب بکش و از حافظه پر کن.',
     'جدول مقایسهٔ مفهوم‌ها': 'مفهوم‌های نزدیک: تعریف، ویژگی کلیدی، مثال، تفاوت.',
    }
    if name in extra: return extra[name].replace(';', '؛') if not name == 'Grammar' else extra[name]
    return f'{name} در ص {L["start_page"]} تا {L["end_page"]}.'
