import json
CHT="https://www.oerp.ir/Portals/0/راهنمای برنامه درسی/برنامه درسی/cht.pdf"
CHT_PAGE="https://www.oerp.ir/برنامه-درسی/جدول-حذفیات"
E11="https://www.oerp.ir/Portals/0/راهنمای برنامه درسی/برنامه درسی/Aazmoon nahaei Paye 11.pdf"
E12="https://www.oerp.ir/Portals/0/راهنمای برنامه درسی/برنامه درسی/Aazmoon nahaei Paye 12.pdf"
SRC1406="https://www.sanjesh.org/fa-IR/sanjesh/4936/news/view/14591/13912/Staging"
SRC1406_MIRROR="https://dl.konkur.in/2026/10/Fehrest-Dorus-Konkur1406-%5Bkonkur.in%5D.pdf"
KHAB="https://www.khabaronline.ir/news/2288434"
A12BOOK="http://www.chap.sch.ir/sites/default/files/lbooks/1405-1406/709/C112207.pdf"
A12BOOK_COPY="https://dl.daneshchi.ir/file/chap-school/Arabi-Ensani-12_Daneshchi.iR.pdf"
A11BOOK="http://www.chap.sch.ir/sites/default/files/lbooks/1404-1405/38/C111207.pdf"
A11BOOK_1403="http://www.chap.sch.ir/sites/default/files/lbooks/1403-1404/38/C111207.pdf"
R11BOOK="http://www.chap.sch.ir/sites/default/files/lbooks/1404-1405/44/C111212.pdf"
IRANTAHSIL_DINI="https://irantahsil.org/%D8%AD%D8%B0%D9%81%DB%8C%D8%A7%D8%AA-%D8%A7%D9%85%D8%AA%D8%AD%D8%A7%D9%86-%D9%86%D9%87%D8%A7%DB%8C%DB%8C"
NOTES1405="https://iranestekhdam.ir/storage/medias/2026-05-18/1779078392_NOTESar1405_v1.pdf"

def E(lesson=None,pages=None,section="",scope="konkur",url=CHT,stype="official",verified=True,note=None,ref=None):
    d={"lesson_n":lesson,"pages":pages,"section_fa":section,"scope":scope,"source_url":url,"source_type":stype,"verified":verified}
    if ref: d["source_ref_fa"]=ref
    if note: d["note_fa"]=note
    return d

CHT_REF="جدول حذفیات آزمون اختصاصی ۱۴۰۵، ص ۱-۲ (انسانی)"
NO_EXCL="در جدول رسمی حذفیات برای این کتاب هیچ موردی نیامده — کل کتاب منبع کنکور است"
GEN_K="کل کتاب: درس عمومی — در دفترچهٔ آزمون اختصاصی ۱۴۰۶ گروه انسانی سؤال ندارد (اثر فقط از راه سوابق تحصیلی/نهایی)"
GEN_K_REF="فهرست دروس و کتاب‌های منبع آزمون سراسری ۱۴۰۶ (سنجش، ۲۰ مهر ۱۴۰۵)، ص ۲ جدول انسانی: فقط دروس اختصاصی"
NO_NAH="کل کتاب: امتحان نهایی مؤثر در سوابق تحصیلی ۱۴۰۶ ندارد"
NO_NAH11_REF="سوابق پایهٔ یازدهم انسانی = فارسی۲، دینی۲، زبان۲، عربی۲، تاریخ۲، جامعه‌شناسی۲؛ طبق اعلام سنجش (خبرآنلاین ۲۲ مهر ۱۴۰۵) عناوین سوابق یازدهم برای ۱۴۰۶ همانند ۱۴۰۴ و ۱۴۰۵"
NO_NAH10_REF="پایهٔ دهم امتحان نهایی/سابقهٔ تحصیلی ندارد (سوابق ۱۴۰۶ فقط یازدهم و دوازدهم: ۱۷٪ + ۴۳٪)"
TARIKH="تمامی مطالب ذیل «بیشتر بدانیم» و «یک توضیح»؛ تمامی مطالب جدول‌ها؛ نمودارهای خط زمان، نقشه‌ها و تصاویر تاریخی و سایر نمودارها؛ متن و مطالب تمامی فعالیت‌ها به‌ویژه فعالیت‌های ذیل عنوان «بررسی شواهد و مدارک»؛ تمامی مطالب مندرج در زیرنویس"
JOGH="مطالب «بیشتر بدانیم»، «بیندیشیم»، «برای مطالعه»، «توضیحات و زیرنویس‌ها»، «نقشه‌ها و مدل‌ها»، «آمار و ارقام مندرج در جدول‌ها و نمودارها» و «واژه‌نامه‌های پیوست کتاب»"
FALS="فعالیت‌های درون متن که با علامت * مشخص شده‌اند؛ مطالبی که در حاشیهٔ کتاب آمده است؛ پاورقی‌ها؛ مطالب مربوط به مطالعه"
FALS_NAH="فعالیت‌های ستاره‌دار؛ مطالب حاشیهٔ صفحات با عنوان «بیشتر بدانیم»؛ مطالب «برای مطالعه»؛ پاورقی‌ها — سؤال نهایی طرح نمی‌شود"
FARSI_NAH="روان‌خوانی، شعرخوانی و گنج حکمت حذف نیستند: از آن‌ها فقط معنی واژه، املای واژه و درک مطلب پرسیده می‌شود و سؤال دستور و آرایه طرح نمی‌شود؛ حفظ شعر: جای خالی یک مصراع یا یک بیت است، نه یک واژه"

B={}
def add(b,*es): B.setdefault(b,[]).extend(es)

# ---------- grade 10 ----------
for b in ["farsi10","dini10","english10"]:
    add(b,E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH10_REF),
          E(section=GEN_K,scope="konkur",url=SRC1406,ref=GEN_K_REF,note="فایل رسمی سنجش از این محیط باز نشد (403)؛ همان فایل از آینهٔ "+SRC1406_MIRROR+" دانلود و ص ۲ آن دیده شد"))
add("arabi10",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH10_REF),
    E(section="بخش «البحث العلمی»",ref=CHT_REF),
    E(section="ذکر صیغهٔ فعل به صورت «للغائب، للمخاطبین و…» (به‌جای اصطلاح للغائب، اصطلاح «مفرد مذکر غائب» ذکر شود) — حذف اصطلاح، نه حذف مبحث صیغه",ref=CHT_REF))
add("riazi10",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH10_REF),E(section="تمام مطالب بخش «خواندنی‌های» کتاب",ref=CHT_REF))
add("eqtesad10",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH10_REF),
    E(section="بخش‌های: «موقعیت» در اول هر درس؛ «بیشتر بدانیم»؛ «شهد و شکر»؛ «درس زندگی»؛ «گفتگو در کلاس»؛ فعالیت‌هایی که در کلاس درس با مشارکت دبیر و دانش‌آموز طراحی می‌شود",ref=CHT_REF))
add("fonoon10",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH10_REF),E(section=NO_EXCL,ref=CHT_REF))
add("tarikh10",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH10_REF),E(section=TARIKH,ref=CHT_REF))
add("joghrafi10",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH10_REF),E(section=JOGH,ref=CHT_REF))
add("jameeh10",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH10_REF),E(section=NO_EXCL,ref=CHT_REF))
add("mantegh10",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH10_REF),
    E(section="پیرابندهای آبی ستاره‌دار؛ حکایت‌ها؛ پاورقی‌ها؛ صفحات «آنچه در این بخش می‌خوانیم»؛ صفحات «عناوین بخش‌ها»؛ فرهنگ اصطلاحات",ref=CHT_REF))

# ---------- grade 11 ----------
add("farsi11",E(section=GEN_K,url=SRC1406,ref=GEN_K_REF),
    E(section=FARSI_NAH,scope="nahaei",url=E11,ref="راهنمای عمل ارزشیابی پایهٔ ۱۱ (۱۴۰۵-۱۴۰۴)، ص ۲۶",
      note="راهنما: حفظ شعر نوبت دی = شعرخوانی‌های «زاغ و کبک» و «آفتاب حسن»؛ نوبت خرداد و شهریور = «صبح بی‌تو» و «وطن». هر چهار شعرخوانی در فارسی ۲ (یازدهم) هستند (ص ۲۴، ۶۳، ۹۷ و درس ۱۴). این بند «حذف» نیست؛ محدودهٔ سؤال حفظ شعر است."))
add("negaresh11",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH11_REF),E(section=GEN_K,url=SRC1406,ref=GEN_K_REF))
add("dini11",E(section=GEN_K,url=SRC1406,ref=GEN_K_REF),
    E(section="حذف بخشی رسمی ندارد؛ فقط قالب سؤال: طراحی سؤال جای خالی ممنوع است",scope="nahaei",url=E11,ref="راهنمای عمل ارزشیابی پایهٔ ۱۱، بخش دین و زندگی ۲ (ص ۴۳-۴۴ و ۵۵-۵۶)"))
add("english11",E(section=GEN_K,url=SRC1406,ref=GEN_K_REF),
    E(section="حذف بخشی ندارد؛ سؤال مستقیم املایی طرح نمی‌شود",scope="nahaei",url=E11,ref="راهنمای عمل ارزشیابی پایهٔ ۱۱، بخش زبان انگلیسی ۲",verified=False,
      note="این بند از متن استخراج‌شدهٔ راهنما در دور قبل آمده و در این دور صفحه‌اش دوباره دیده نشد"))
add("arabi11",
    E(lesson=4,pages=None,section="بخش «للمطالعة» (جدول رسمی: «صفحات ۵۷ و ۵۸» چاپ ۱۴۰۳)",scope="konkur",ref=CHT_REF,verified=False,
      note="ارجاع صفحه با کتاب تطبیق نمی‌کند: در چاپ ۱۴۰۳ و چاپ ۱۴۰۴ (چاپ منبع کنکور ۱۴۰۶) صفحهٔ ۵۷-۵۸ «التمرين الرابع» و تمرین‌های درس ۴ است، نه «للمطالعة». مقدمهٔ کتاب می‌گوید در درس ۴ «بخشی در ادامهٔ متن درس آمده که تنها برای مطالعه است و از آن سؤال امتحانی طرح نمی‌شود»، اما عنوان «للمطالعة» در صفحه‌های درس ۴ چاپ ۱۴۰۴ دیده نشد. برای همین صفحه‌ای حذف نشده؛ تمرین‌های ص ۵۷-۵۸ را بخوانید."),
    E(section="بخش «البحث العلمی» (همهٔ درس‌ها)",scope="both",ref=CHT_REF,note="نهایی: «از بخش البحث العلمی و للمطالعة هیچ سؤالی در امتحانات طرح نمی‌شود» — راهنمای پایهٔ ۱۱، عربی ۲ انسانی، ص ۷۵"),
    E(section="ترجمهٔ جمله یا کلمه از فارسی به عربی طرح نمی‌شود؛ نهادن اعراب (رفع/نصب/جر) از اهداف کتاب نیست",scope="nahaei",url=E11,ref="راهنمای پایهٔ ۱۱، عربی ۲ انسانی، ص ۷۵"))
add("tarikh11",E(section=TARIKH,ref=CHT_REF),
    E(section="«فکر کنیم و پاسخ دهیم»، «کاوش خارج از کلاس»، «بحث و گفتگو»، «استنباط تاریخی»، «یک توضیح»، «بیشتر بدانیم» و پاورقی‌ها؛ از جزئیات خط زمان و نقشه‌ها پرسش نمی‌شود (فقط وقایع متن بدون تاریخ دقیق و محدودهٔ قلمروها)",
      scope="nahaei",url=E11,ref="راهنمای پایهٔ ۱۱، تاریخ ۲، ص ۱۷۸",note="از نمودار/جدول/شواهد فقط وقتی داده در برگهٔ سؤال آمده باشد می‌توان پرسید"))
add("jameeh11",E(section=NO_EXCL,ref=CHT_REF),
    E(section="تصاویر و زیرنویس آن‌ها؛ «ببینیم و بدانیم»؛ «بخوانیم و پاسخ دهیم»؛ «بخوانیم و بدانیم»؛ آمار و ارقام",scope="nahaei",url=E11,ref="راهنمای پایهٔ ۱۱، جامعه‌شناسی ۲، ص ۲۱۳ (از نیمسال دوم ۱۴۰۴-۱۴۰۳ به بعد)"))
add("riazi11",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH11_REF),
    E(section="تمام مطالب بخش «خواندنی‌های» کتاب",ref=CHT_REF),
    E(lesson=7,pages="63-70",section="درس دوم فصل سوم (سری‌های زمانی) — کل درس",scope="konkur",ref=CHT_REF,
      note="جدول رسمی: «صفحات ۶۳ تا ۷۳» برای چاپ ۱۴۰۳. در چاپ ۱۴۰۴ (منبع کنکور ۱۴۰۶) این درس ص ۶۳ تا ۷۰ است و خود کتاب عنوان آن را «درس ۲ (برای مطالعه) سری‌های زمانی» زده؛ ص ۷۱ منابع کتاب است. بررسی با PDF چاپ ۱۴۰۴: "+R11BOOK+" . ریاضی ۲ در سوابق ۱۴۰۶ نیست؛ راهنمای ارزشیابی ۱۱ (ص ۱۱۹) هم برای مدارس می‌گوید از این درس سؤال طرح نشود."))
add("joghrafi11",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH11_REF),E(section=JOGH,ref=CHT_REF))
add("fonoon11",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH11_REF),E(section=NO_EXCL,ref=CHT_REF))
add("ravan11",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH11_REF),E(section="بخش «برای مطالعه» تمام دروس؛ پانویس‌های انگلیسی تمام صفحات کتاب",ref=CHT_REF))
add("falsafe11",E(section=NO_NAH,scope="nahaei",url=KHAB,ref=NO_NAH11_REF),E(section=FALS,ref=CHT_REF))

# ---------- grade 12 ----------
add("farsi12",E(section=GEN_K,url=SRC1406,ref=GEN_K_REF),
    E(section=FARSI_NAH,scope="nahaei",url=E12,ref="راهنمای عمل ارزشیابی پایهٔ ۱۲ (۱۴۰۵-۱۴۰۴)، ص ۲۶",verified=False,
      note="ناسازگاری در خود راهنمای رسمی: ص ۲۶ راهنمای پایهٔ ۱۲ برای حفظ شعر همان نام‌های فارسی ۲ («زاغ و کبک»، «آفتاب حسن»، «صبح بی‌تو»، «وطن») را آورده که در فارسی ۳ نیستند؛ شعرخوانی‌های فارسی ۳ (طبق فهرست کتاب): «در مکتب حقایق»، «صبح ستاره‌باران»، «شکوه چشمان تو»، «ای میهن». تا اصلاح رسمی، محدودهٔ حفظ شعر فارسی ۳ قطعی نیست — همهٔ شعرخوانی‌ها را برای حفظ آماده کنید."))
add("negaresh12",E(section="کل کتاب: امتحان نهایی ندارد (در فهرست ۱۱ درس نهایی دوازدهم انسانی نیست)",scope="nahaei",url=E12,ref="راهنمای پایهٔ ۱۲، ص ۷ (فهرست دروس نهایی انسانی)",
      note="نگارش ۳ نه درس نهایی جداست و نه در راهنما جزو امتحان فارسی ۳ آمده"),
    E(section=GEN_K,url=SRC1406,ref=GEN_K_REF))
add("dini12",E(section=GEN_K,url=SRC1406,ref=GEN_K_REF),
    E(section="حذف بخشی رسمی ندارد؛ فقط قالب سؤال: طراحی سؤال جای خالی ممنوع است",scope="nahaei",url=E12,ref="راهنمای پایهٔ ۱۲، دین و زندگی ۳، ص ۴۵"))
add("english12",E(section=GEN_K,url=SRC1406,ref=GEN_K_REF),
    E(section="حذف بخشی ندارد؛ سؤال مستقیم املایی طرح نمی‌شود؛ در متون شنیداری/خواندنی از واژه و دستور فراتر از سطح کتاب استفاده نمی‌شود",scope="nahaei",url=E12,ref="راهنمای پایهٔ ۱۲، زبان انگلیسی ۳، ص ۲۳۰-۲۳۱"))
add("arabi12",
    E(lesson=1,pages="18",section="بخش «خوب است بدانیم» (ص ۱۸)",scope="both",ref=CHT_REF,
      note="جدول رسمی (چاپ ۱۴۰۴): «بخش خوب است بدانیم صفحهٔ ۱۸». در چاپ ۱۴۰۵ (منبع ۱۴۰۶) هم ص ۱۸ همین بخش است و پاورقی خود کتاب می‌گوید «در امتحانات و کنکور از این صفحه سؤال طرح نمی‌شود» — برای همین نهایی هم حذف است. منبع کتاب: "+A12BOOK),
    E(lesson=3,pages=None,section="تشخیص اسلوب حصر",scope="konkur",ref=CHT_REF,
      note="اسلوب حصر در درس ۳ (ثلاث قصص قصیرة — قواعد: الاستثناء) است؛ در چاپ ۱۴۰۵ زیر عنوان «یک نکته در ترجمه» ص ۴۵ آمده (جملهٔ منفی + إلّا بدون مستثنی‌منه ← ترجمهٔ مثبت و مؤکّد با «تنها/فقط»). حذف رسمی فقط «تشخیص» حصر است؛ اسلوب استثناء و ترجمهٔ این جمله‌ها حذف نیست. برای نهایی حذف نشده (بارم‌بندی نهایی ترجمهٔ جملهٔ دارای استثنا را می‌سنجد)."),
    E(section="ترجمهٔ جمله یا کلمه از فارسی به عربی در هیچ آزمونی طراحی نمی‌شود",scope="nahaei",url=E12,ref="راهنمای پایهٔ ۱۲، عربی ۳ انسانی، ص ۷۳ بند ۱۰"),
    E(section="اعراب‌گذاری کلمات جمله مطلقاً ممنوع است",scope="nahaei",url=E12,ref="راهنمای پایهٔ ۱۲، عربی ۳ انسانی، ص ۷۴ بند ۱۲"),
    E(section="بخش «البحث العلمی»",scope="nahaei",url=E12,ref="راهنمای پایهٔ ۱۲، عربی ۳ انسانی، ص ۷۴ بند ۱۵",
      note="در چاپ ۱۴۰۵ کتاب عنوانی با این نام پیدا نشد؛ اگر نباشد این بند اثری ندارد"))
add("riazi12",E(section="تمام مطالب بخش «خواندنی‌های» کتاب",ref=CHT_REF),
    E(section="از کاردرکلاس ص ۳۹ سؤال طرح نشود؛ از سؤال مرتبط با سری زمانی (مانند فعالیت ص ۵۰ و تمرین ۳ ص ۵۸) اجتناب شود؛ از مسائل ترکیبی جایگشت با ترکیب سؤال طرح نشود؛ از محاسبات پیچیدهٔ واریانس و انحراف معیار اجتناب شود",
      scope="nahaei",url=E12,ref="راهنمای پایهٔ ۱۲، ریاضی و آمار ۳ انسانی، ص ۱۱۳-۱۱۵",note="شمارهٔ صفحه‌های کتاب (۳۹، ۵۰، ۵۸) همان است که راهنمای ۱۴۰۵-۱۴۰۴ گفته؛ با چاپ ۱۴۰۵ تطبیق داده نشد"))
add("joghrafi12",E(section=JOGH,scope="both",ref=CHT_REF,
      note="نهایی جغرافیا ۳: طرح سؤال از «بیشتر بدانیم»، «بیندیشیم»، «برای مطالعه»، توضیحات و زیرنویس عکس‌ها و نقشه‌ها و واژه‌نامهٔ پیوست «اکیداً ممنوع»؛ خواندن و تفسیر نمودار و مدل مجاز است اگر آمار و اطلاعات حافظه‌ای مبنا نباشد (راهنمای ۱۲، ص ۱۶۲)"))
add("tarikh12",E(section=TARIKH,ref=CHT_REF),
    E(section="«کاوش خارج از کلاس»، «یک توضیح»، «برگی از تاریخ»، «بیشتر بدانیم» و «پاورقی»؛ از جزئیات خط زمان و جزئیات نقشه‌ها پرسش نمی‌شود (وقایع متن بدون تاریخ دقیق؛ فقط محدودهٔ قلمروها)",scope="nahaei",url=E12,ref="راهنمای پایهٔ ۱۲، تاریخ ۳، ص ۱۷۶"))
add("jameeh12",E(section=NO_EXCL,ref=CHT_REF),
    E(section="تصاویر و زیرنویس آن‌ها؛ «ببینیم و بدانیم»؛ «بخوانیم و بدانیم»",scope="nahaei",url=E12,ref="راهنمای پایهٔ ۱۲، جامعه‌شناسی ۳، ص ۲۰۵",
      note="در متن راهنما برای جامعه‌شناسی ۳ «آمار و ارقام» و «بخوانیم و پاسخ دهیم» دیده نشد (برخلاف جامعه‌شناسی ۲)"))
add("falsafe12",E(section=FALS,ref=CHT_REF),
    E(section=FALS_NAH,scope="nahaei",url=E12,ref="راهنمای پایهٔ ۱۲، فلسفه ۲، ص ۲۱۹"))
add("fonoon12",E(section=NO_EXCL,ref=CHT_REF))
add("salamat12",E(section="از مطالب صفحهٔ شروع فصل، رمزینه‌ها، «آیا می‌دانید»، «بیشتر بدانید» و مواردی که در پاورقی برخی صفحه‌ها آمده، در آزمون پرسش نمی‌شود",scope="nahaei",url=E12,
      ref="راهنمای پایهٔ ۱۲، سلامت و بهداشت، ص ۲۶۶",note="سلامت و بهداشت جزو ۱۱ درس نهایی دوازدهم انسانی است (راهنما ص ۷) و در کنکور نیست. این کتاب در books.json نیست."),
    E(section="کل کتاب: درس عمومی — در دفترچهٔ آزمون اختصاصی ۱۴۰۶ سؤال ندارد",url=SRC1406,ref=GEN_K_REF))

# fix the subtle eval11 claim on falsafe11: falsafe1 (grade 11) is not a sabeghe course, so its nahaei line is moot.
for b,es in B.items():
    for e in es:
        if e["scope"]=="konkur" and e["source_type"]=="official": e.setdefault("applies_to","آزمون اختصاصی ۱۴۰۶ (مبنا: جدول ۱۴۰۵ تا انتشار جدول ۱۴۰۶)") if e["source_url"]==CHT else None

unofficial=[
 {"book_id":"dini11","scope":"nahaei","section_fa":"آیات ابتدای هر درس (فقط قرائت کلاسی) و ترجمهٔ آن‌ها؛ فعالیت‌های ستاره‌دار؛ «بیشتر بدانیم»، «پاسخ سؤالات شما»، «پیشنهاد»، «دانش تکمیلی»، «معرفی کتاب»، رمزینه، پاورقی‌ها",
  "source_url":IRANTAHSIL_DINI,"source_type":"institute","verified":False,"applied_default":False,
  "note_fa":"فقط در سایت‌های غیررسمی (ایران‌تحصیل، الوند) به نام «حذفیات نهایی» آمده؛ در راهنمای عمل ارزشیابی رسمی پایهٔ ۱۱ برای دین و زندگی چنین فهرستی دیده نشد. اعمال نشده."},
 {"book_id":"dini12","scope":"nahaei","section_fa":"همان فهرست دینی ۲ (قیاسی)","source_url":IRANTAHSIL_DINI,"source_type":"institute","verified":False,"applied_default":False,
  "note_fa":"برای دینی ۳ حتی در سایت غیررسمی هم صریح نیامده بود؛ راهنمای رسمی پایهٔ ۱۲ (ص ۴۵) فقط قالب سؤال و ممنوعیت جای خالی را می‌گوید. اعمال نشده."}
]
special_notes=[
 {"book_id":"dini10","note_fa":"ویژهٔ داوطلبان دانشگاه فرهنگیان در کنکور ۱۴۰۵: درس ۹ تا ۱۴ دین و زندگی ۱ (ص ۹۶-۱۵۸) منبع «تعلیم و تربیت اسلامی» دفترچهٔ ۴ بود. این حذف نیست و برای ۱۴۰۶ تأیید نشده.","source_url":NOTES1405,"source_type":"official","verified":False},
 {"book_id":"dini11","note_fa":"ویژهٔ داوطلبان دانشگاه فرهنگیان در کنکور ۱۴۰۵: درس ۱۶ تا ۱۸ دین و زندگی ۲ (ص ۱۹۶-۲۳۰) منبع دفترچهٔ ۴ بود. این حذف نیست و برای ۱۴۰۶ تأیید نشده.","source_url":NOTES1405,"source_type":"official","verified":False}
]
out={
 "schema":"exclusions v3",
 "generated":"1405/09/08",
 "basis_fa":"فهرست رسمی حذفیات آزمون سراسری ۱۴۰۶ تا ۸ آذر ۱۴۰۵ منتشر نشده (صفحهٔ «جدول حذفیات» سازمان پژوهش در ۸ آذر ۱۴۰۵ ساعت ۱۹:۳۴ هنوز فقط جدول ۱۴۰۵ را دارد). مبنای کنکور: «جدول حذفیات آموزشی منابع امتحانی آزمون اختصاصی سراسری سال ۱۴۰۵» (سازمان پژوهش، فایل cht.pdf، ساخته‌شده ۱۲ آبان ۱۴۰۴)، تطبیق‌داده‌شده با چاپ‌های منبع کنکور ۱۴۰۶ (دهم ۱۴۰۳، یازدهم ۱۴۰۴، دوازدهم ۱۴۰۵ — فهرست منابع سنجش، ۲۰ مهر ۱۴۰۵). مبنای نهایی: «راهنمای عمل ارزشیابی و بارم‌بندی» پایهٔ ۱۱ و ۱۲ سال تحصیلی ۱۴۰۵-۱۴۰۴ (راهنمای ۱۴۰۶-۱۴۰۵ تا امروز در سایت سازمان پژوهش نیست).",
 "official_sources":[
   {"title_fa":"جدول حذفیات آزمون اختصاصی سراسری ۱۴۰۵","url":CHT,"page":CHT_PAGE,"date":"1404/08/12","md5":"73d7f895412ee764f85ff464f98f94a1","local":"data/src/cht.pdf"},
   {"title_fa":"فهرست دروس و کتاب‌های منبع آزمون سراسری ۱۴۰۶","url":SRC1406,"mirror":SRC1406_MIRROR,"date":"1405/07/20","local":"data/src/v3/sanjesh_manabe_1406_mirror.pdf"},
   {"title_fa":"راهنمای عمل ارزشیابی پایهٔ ۱۱ (۱۴۰۵-۱۴۰۴)","url":E11,"md5":"4b20a27c71ad24ceb6c36b2ee1ff9863","local":"data/src/eval11.pdf"},
   {"title_fa":"راهنمای عمل ارزشیابی پایهٔ ۱۲ (۱۴۰۵-۱۴۰۴)","url":E12,"md5":"cda34d9984d406e316fb8fb11ee125f3","local":"data/src/eval12.pdf"},
   {"title_fa":"عناوین و ضرایب و سهم سوابق ۱۴۰۶ (خبر)","url":KHAB,"date":"1405/07/22"}],
 "fields_fa":{"scope":"konkur = فقط آزمون اختصاصی؛ nahaei = فقط امتحان نهایی؛ both = هر دو","source_type":"official | institute","verified":"true = متن با PDF رسمی و (در صورت ارجاع صفحه) با چاپ منبع ۱۴۰۶ تطبیق داده شد"},
 "books":B,
 "unofficial":unofficial,
 "special_notes":special_notes
}
json.dump(out,open("/workspace/konkur/data/exclusions.json","w"),ensure_ascii=False,indent=1)
n=sum(len(v) for v in B.values()); print("books",len(B),"entries",n, "unverified",[ (b,e['section_fa'][:30]) for b,es in B.items() for e in es if not e['verified']])
