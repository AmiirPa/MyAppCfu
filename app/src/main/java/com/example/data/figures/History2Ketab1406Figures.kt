package com.example.data.figures

/** شکل‌های v7 برای «تاریخ ۲ — از بعثت پیامبر اسلام تا پایان صفویه (پایه یازدهم انسانی، چاپ ۱۴۰۴)» (طراحی آموزشی برنامه؛ ارجاع صفحه در source). تولیدشده با tools/social1406/gen.py */
object History2Ketab1406Figures : LessonFigureSet {
    override val figures: List<LessonFigure> by lazy { listOf(f0(), f1(), f2(), f3(), f4(), f5(), f6(), f7(), f8(), f9(), f10(), f11(), f12(), f13(), f14(), f15(), f16(), f17(), f18(), f19(), f20(), f21(), f22(), f23(), f24(), f25(), f26(), f27(), f28(), f29(), f30(), f31(), f32()) }

    private fun f0() = LessonFigure(
        id = "hist2-l1-sources",
        lessonId = "hist2-01",
        afterStep = 4,
        title = "گونه‌های منابع تاریخ اسلام و ایران",
        caption = "تقسیم‌بندی درس ۱",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۲ تا ۱۲",
        svg = """
<svg viewBox="0 0 340 227">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">منابع تاریخ اسلام و ایران</text>
  <line x1="330" y1="38" x2="330" y2="203" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">غیرنوشتاری</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">محوطه و بنا؛ ابزار و دست‌ساخته؛</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">آثار شفاهی</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">کتاب تاریخی</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">عمومی؛ محلی؛ سلسله‌ای؛</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">تک‌نگاری؛ منظوم</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="59" rx="8" fill="soft" stroke="accent"/><text x="268" y="187.5" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">سایر نوشتاری</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">سفرنامه؛ جغرافیایی؛ ادبی؛</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">سیاست‌نامه و اندرزنامه؛ سکه،</text>
  <text x="206" y="199" font-size="10" fill="ink" text-anchor="end">اسناد، طبقات</text>
</svg>
""".trimIndent()
    )

    private fun f1() = LessonFigure(
        id = "hist2-l1-books",
        lessonId = "hist2-01",
        afterStep = 5,
        title = "پنج گونهٔ کتاب تاریخی",
        caption = "زمان آغاز/رونق و یک نمونه",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۴ تا ۷",
        svg = """
<svg viewBox="0 0 340 218">
  <line x1="292" y1="14" x2="292" y2="206" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="206" stroke="accent" stroke-width="4" stroke-dasharray="218" stroke-dashoffset="218"><animate attributeName="stroke-dashoffset" values="218;0" dur="4s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">قرن ۳ ق</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">عمومی (تاریخ طبری)</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">تا اواخر قاجار</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">غزنوی</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">سلسله‌ای (تاریخ بیهقی)</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">ثبت رویدادهای یک خاندان</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">رونق: مغول</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">منظوم (شاهنامه)</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">پیشینهٔ دیرینه</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">تیموری</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">تک‌نگاری (عجائب‌المقدور)</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">زندگی یک فرمانروا</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182" dur="8s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f2() = LessonFigure(
        id = "hist2-l2-critique",
        lessonId = "hist2-02",
        afterStep = 5,
        title = "دو مرحلهٔ نقد خبر",
        caption = "راوی و گزارش",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۱۴ تا ۱۷",
        svg = """
<svg viewBox="0 0 340 212">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">نقد خبر تاریخی</text>
  <line x1="330" y1="38" x2="330" y2="188" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">نقد راوی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">هویت و گرایش؛ انگیزه؛ فاصلهٔ</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">زمانی و مکانی</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">نقد گزارش</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">عقل؛ مقایسه با منابع؛</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">باستان‌شناسی</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">ادامهٔ معیارها</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">زمان و مکان؛ علوم تجربی؛ سایر</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">علوم انسانی</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102;154" dur="6s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f3() = LessonFigure(
        id = "hist2-l2-methods",
        lessonId = "hist2-02",
        afterStep = 6,
        title = "سه روش تاریخ‌نگاری",
        caption = "از بی‌دخل‌وتصرف تا تحلیل",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۱۷ و ۱۸",
        svg = """
<svg viewBox="0 0 340 170">
  <line x1="292" y1="14" x2="292" y2="158" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="158" stroke="accent" stroke-width="4" stroke-dasharray="170" stroke-dashoffset="170"><animate attributeName="stroke-dashoffset" values="170;0" dur="3s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="306" y="42" font-size="10" font-weight="bold" fill="accent">طبری</text>
  <text x="280" y="43" font-size="12" fill="ink" text-anchor="end">روایی</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">همهٔ روایت‌ها با اسناد</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">بلاذری، دینوری</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">ترکیبی</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">یک گزارش؛ از اواخر قرن ۳ ق</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">مسکویه، بیهقی، مسعودی</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">تحلیلی</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">نقد و تحلیل علل و پیامدها</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134" dur="6s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f4() = LessonFigure(
        id = "hist2-l3-tl",
        lessonId = "hist2-03",
        afterStep = 8,
        title = "از بعثت تا هجرت",
        caption = "سال‌های بعثت در خط زمان کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۲۸",
        svg = """
<svg viewBox="0 0 340 314">
  <line x1="292" y1="14" x2="292" y2="302" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="302" stroke="accent" stroke-width="4" stroke-dasharray="314" stroke-dashoffset="314"><animate attributeName="stroke-dashoffset" values="314;0" dur="6s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">سال ۱</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">بعثت؛ دعوت خاص</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">۲۷ رجب، غار حرا</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">سال ۳</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">دعوت عمومی</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">حجر ۹۴</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">سال ۵</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">هجرت به حبشه</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">سرپرستی جعفر</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">سال ۷–۱۰</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">شعب ابی‌طالب</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">تحریم حدود سه سال</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">سال ۱۰</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">وفات خدیجه و ابوطالب</text>
  <text x="280" y="249" font-size="9.5" fill="muted" text-anchor="end">سفر طائف</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">سال ۱۲–۱۳</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">عقبهٔ اول و دوم</text>
  <text x="280" y="297" font-size="9.5" fill="muted" text-anchor="end">هجرت به مدینه</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278" dur="12s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f5() = LessonFigure(
        id = "hist2-l3-before",
        lessonId = "hist2-03",
        afterStep = 6,
        title = "زندگی پیامبر پیش از بعثت",
        caption = "خط زمان کتاب (سن پیامبر)",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۲۵",
        svg = """
<svg viewBox="0 0 340 314">
  <line x1="292" y1="14" x2="292" y2="302" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="302" stroke="accent" stroke-width="4" stroke-dasharray="314" stroke-dashoffset="314"><animate attributeName="stroke-dashoffset" values="314;0" dur="6s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">عام‌الفیل</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">ولادت</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">حدود ۵۷۰ م</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۶ سالگی</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">وفات آمنه</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">سرپرستی عبدالمطلب</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۸ سالگی</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">وفات عبدالمطلب</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">سرپرستی ابوطالب</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۲ سالگی</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">سفر شام با ابوطالب</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۵ سالگی</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">ازدواج با خدیجه</text>
  <text x="280" y="249" font-size="9.5" fill="muted" text-anchor="end">سفر تجاری با سرمایهٔ خدیجه</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۴۰ سالگی</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">بعثت</text>
  <text x="280" y="297" font-size="9.5" fill="muted" text-anchor="end">غار حرا</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278" dur="12s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f6() = LessonFigure(
        id = "hist2-l3-why",
        lessonId = "hist2-03",
        afterStep = 8,
        title = "چرا قریش دشمنی کرد؟",
        caption = "ظاهر و علت‌های عمیق‌تر",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۲۷",
        svg = """
<svg viewBox="0 0 340 224">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">دشمنی سران قریش</text>
  <line x1="330" y1="38" x2="330" y2="200" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">ظاهر</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">پیروی از آیین پدران و بت‌ها</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="113.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اقتصاد</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">بیم از ضرر تجارت و موقعیت مکه</text>
  <line x1="330" y1="150" x2="322" y2="150" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="134" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="155.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">سیاست</text>
  <text x="206" y="149" font-size="10" fill="ink" text-anchor="end">رقابت‌های قبیله‌ای</text>
  <line x1="330" y1="192" x2="322" y2="192" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="176" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="197.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">حسادت</text>
  <text x="206" y="191" font-size="10" fill="ink" text-anchor="end">بنی‌امیه در برابر بنی‌هاشم</text>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;92;134;176" dur="8s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f7() = LessonFigure(
        id = "hist2-l4-tl",
        lessonId = "hist2-04",
        afterStep = 7,
        title = "ده سال مدینه",
        caption = "رویدادهای مهم از جدول فعالیت ۳ کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۳۲",
        svg = """
<svg viewBox="0 0 340 406">
  <line x1="292" y1="14" x2="292" y2="394" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="394" stroke="accent" stroke-width="4" stroke-dasharray="406" stroke-dashoffset="406"><animate attributeName="stroke-dashoffset" values="406;0" dur="10s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱ ق</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">هجرت؛ مسجدالنبی؛ پیمان‌نامه</text>
  <text x="280" y="49" font-size="9.5" fill="muted" text-anchor="end">پیمان برادری، آیات جهاد</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۲ ق</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">بدر؛ تغییر قبله</text>
  <text x="280" y="87" font-size="9.5" fill="muted" text-anchor="end">اخراج بنی‌قینقاع</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۳ ق</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">احد</text>
  <text x="280" y="125" font-size="9.5" fill="muted" text-anchor="end">ولادت امام حسن (ع)</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۵ ق</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">خندق؛ بنی‌قریظه</text>
  <text x="280" y="163" font-size="9.5" fill="muted" text-anchor="end">احزاب</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="306" y="186" font-size="10" font-weight="bold" fill="accent">۶ ق</text>
  <text x="280" y="187" font-size="12" fill="ink" text-anchor="end">صلح حدیبیه؛ نامه به پادشاهان</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">ذی‌القعده</text>
  <circle cx="292" cy="220" r="7" fill="accent"/>
  <text x="306" y="224" font-size="10" font-weight="bold" fill="accent">۷ ق</text>
  <text x="280" y="225" font-size="12" fill="ink" text-anchor="end">خیبر</text>
  <text x="280" y="239" font-size="9.5" fill="muted" text-anchor="end">صلح با یهود فدک</text>
  <circle cx="292" cy="258" r="7" fill="accent"/>
  <text x="306" y="262" font-size="10" font-weight="bold" fill="accent">۸ ق</text>
  <text x="280" y="263" font-size="12" fill="ink" text-anchor="end">فتح مکه؛ حنین</text>
  <text x="280" y="277" font-size="9.5" fill="muted" text-anchor="end">رمضان</text>
  <circle cx="292" cy="296" r="7" fill="accent"/>
  <text x="306" y="300" font-size="10" font-weight="bold" fill="accent">۹ ق</text>
  <text x="280" y="301" font-size="12" fill="ink" text-anchor="end">تبوک؛ برائت؛ وفود</text>
  <text x="280" y="315" font-size="9.5" fill="muted" text-anchor="end">سال وفود</text>
  <circle cx="292" cy="334" r="7" fill="accent"/>
  <text x="306" y="338" font-size="10" font-weight="bold" fill="accent">۱۰ ق</text>
  <text x="280" y="339" font-size="12" fill="ink" text-anchor="end">حجة‌الوداع؛ غدیر خم</text>
  <circle cx="292" cy="372" r="7" fill="accent"/>
  <text x="306" y="376" font-size="10" font-weight="bold" fill="accent">۱۱ ق</text>
  <text x="280" y="377" font-size="12" fill="ink" text-anchor="end">رحلت پیامبر</text>
  <text x="280" y="391" font-size="9.5" fill="muted" text-anchor="end">۲۸ صفر</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144;182;220;258;296;334;372" dur="20s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f8() = LessonFigure(
        id = "hist2-l4-gov",
        lessonId = "hist2-04",
        afterStep = 7,
        title = "حکومت نبوی",
        caption = "چهار پایهٔ اداره و درآمد",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۴۰ و ۴۱",
        svg = """
<svg viewBox="0 0 340 254">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">حکومت پیامبر در مدینه</text>
  <line x1="330" y1="38" x2="330" y2="230" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">سپاه</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">همهٔ مسلمانان توانا؛ بی‌حقوق؛</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">سهم غنیمت</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="123.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اداره</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">ساده؛ مسجد پایگاه؛ مشورت (احد)</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="170.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">آموزش</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">آزادی اسیر با یاد دادن به ده</text>
  <text x="206" y="174" font-size="10" fill="ink" text-anchor="end">نفر</text>
  <line x1="330" y1="212" x2="322" y2="212" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="196" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="222.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">درآمد</text>
  <text x="206" y="211" font-size="10" fill="ink" text-anchor="end">غنیمت و خمس؛ زکات؛ جزیه؛ نیمی</text>
  <text x="206" y="226" font-size="10" fill="ink" text-anchor="end">از محصول خیبر</text>
</svg>
""".trimIndent()
    )

    private fun f9() = LessonFigure(
        id = "hist2-l5-caliphs",
        lessonId = "hist2-05",
        afterStep = 4,
        title = "چهار خلیفه و راه رسیدن به خلافت",
        caption = "سال‌های حکومت",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۴۲ تا ۴۶",
        svg = """
<svg viewBox="0 0 340 216">
  <line x1="292" y1="14" x2="292" y2="204" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="204" stroke="accent" stroke-width="4" stroke-dasharray="216" stroke-dashoffset="216"><animate attributeName="stroke-dashoffset" values="216;0" dur="5s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱۱ ق</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">ابوبکر ـ بیعت در سقیفه</text>
  <text x="280" y="49" font-size="9.5" fill="muted" text-anchor="end">جنگ‌های رده</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۱۳ ق</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">عمر ـ وصیت‌نامه</text>
  <text x="280" y="87" font-size="9.5" fill="muted" text-anchor="end">فتوحات؛ فتح مصر ۲۰ ق</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۲۳ ق</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">عثمان ـ شورای شش‌نفره</text>
  <text x="280" y="125" font-size="9.5" fill="muted" text-anchor="end">امویان بر سر کار</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۳۵ ق</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">امام علی (ع) ـ بیعت مردم</text>
  <text x="280" y="163" font-size="9.5" fill="muted" text-anchor="end">جمل، صفین، نهروان</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="306" y="186" font-size="10" font-weight="bold" fill="accent">۴۰ ق</text>
  <text x="280" y="187" font-size="12" fill="ink" text-anchor="end">شهادت امام علی (ع)</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">بیعت با امام حسن (ع)</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144;182" dur="10s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f10() = LessonFigure(
        id = "hist2-l5-treasury",
        lessonId = "hist2-05",
        afterStep = 6,
        title = "سهم سالانه از بیت‌المال در زمان خلیفهٔ دوم",
        caption = "چند ردیف از جدول کتاب (درهم)",
        source = "جدول کتاب تاریخ ۲ چاپ ۱۴۰۴، ص ۴۷",
        svg = """
<svg viewBox="0 0 340 224">
  <text x="334" y="29" font-size="11" fill="ink" text-anchor="end">عباس (عمو)</text>
  <rect x="40.0" y="16" width="190.0" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;40.0" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;190.0" dur="1.6s" fill="freeze"/></rect>
  <text x="36.0" y="29" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱۲٬۰۰۰</text>
  <text x="334" y="63" font-size="11" fill="ink" text-anchor="end">همسران</text>
  <rect x="71.69999999999999" y="50" width="158.3" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;71.69999999999999" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;158.3" dur="1.6s" fill="freeze"/></rect>
  <text x="67.69999999999999" y="63" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱۰٬۰۰۰</text>
  <text x="334" y="97" font-size="11" fill="ink" text-anchor="end">مهاجران بدری</text>
  <rect x="150.8" y="84" width="79.2" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;150.8" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;79.2" dur="1.6s" fill="freeze"/></rect>
  <text x="146.8" y="97" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۵٬۰۰۰</text>
  <text x="334" y="131" font-size="11" fill="ink" text-anchor="end">انصار بدری</text>
  <rect x="166.7" y="118" width="63.3" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;166.7" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;63.3" dur="1.6s" fill="freeze"/></rect>
  <text x="162.7" y="131" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۴٬۰۰۰</text>
  <text x="334" y="165" font-size="11" fill="ink" text-anchor="end">جوانان</text>
  <rect x="182.5" y="152" width="47.5" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;182.5" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;47.5" dur="1.6s" fill="freeze"/></rect>
  <text x="178.5" y="165" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۳٬۰۰۰</text>
  <text x="334" y="199" font-size="11" fill="ink" text-anchor="end">پس از فتح مکه</text>
  <rect x="214.2" y="186" width="15.8" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;214.2" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;15.8" dur="1.6s" fill="freeze"/></rect>
  <text x="210.2" y="199" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱٬۰۰۰</text>
</svg>
""".trimIndent()
    )

    private fun f11() = LessonFigure(
        id = "hist2-l6-five",
        lessonId = "hist2-06",
        afterStep = 5,
        title = "پنج نشانهٔ تبدیل خلافت به سلطنت",
        caption = "از متن درس ۶",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۵۶ تا ۵۹",
        svg = """
<svg viewBox="0 0 340 286">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">خلافت ← سلطنت</text>
  <line x1="330" y1="38" x2="330" y2="262" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">زور</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">غلبهٔ نظامی؛ بیعت اجباری؛ حجاج</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="118.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">موروثی</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">ولیعهدی یزید؛ دو ولیعهد هم‌زمان</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="165.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">قوم‌گرایی</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">برتری عرب؛ محرومیت موالی</text>
  <line x1="330" y1="202" x2="322" y2="202" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="186" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="212.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اقتصاد</text>
  <text x="206" y="201" font-size="10" fill="ink" text-anchor="end">بیت‌المال خزانهٔ شخصی؛ جزیه از</text>
  <text x="206" y="216" font-size="10" fill="ink" text-anchor="end">نومسلمان</text>
  <line x1="330" y1="254" x2="322" y2="254" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="238" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="259.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">جبرگرایی</text>
  <text x="206" y="253" font-size="10" fill="ink" text-anchor="end">«قضای الهی است»</text>
</svg>
""".trimIndent()
    )

    private fun f12() = LessonFigure(
        id = "hist2-l6-uprisings",
        lessonId = "hist2-06",
        afterStep = 6,
        title = "قیام‌های عصر اموی",
        caption = "از جدول کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۶۱",
        svg = """
<svg viewBox="0 0 340 410">
  <line x1="292" y1="14" x2="292" y2="398" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="398" stroke="accent" stroke-width="4" stroke-dasharray="410" stroke-dashoffset="410"><animate attributeName="stroke-dashoffset" values="410;0" dur="8s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="306" y="42" font-size="10" font-weight="bold" fill="accent">۶۱ ق</text>
  <text x="280" y="43" font-size="12" fill="ink" text-anchor="end">کربلا ـ امام حسین (ع)</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">محرم</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="306" y="90" font-size="10" font-weight="bold" fill="accent">۶۳ ق</text>
  <text x="280" y="91" font-size="12" fill="ink" text-anchor="end">حره ـ مدینه</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">عبدالله‌بن حنظله</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="306" y="138" font-size="10" font-weight="bold" fill="accent">۶۵ ق</text>
  <text x="280" y="139" font-size="12" fill="ink" text-anchor="end">توابین ـ کوفه</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">سلیمان‌بن صرد</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="306" y="186" font-size="10" font-weight="bold" fill="accent">۶۶ ق</text>
  <text x="280" y="187" font-size="12" fill="ink" text-anchor="end">مختار ـ کوفه</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">تا ۶۷ ق؛ یاران ایرانی</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="306" y="234" font-size="10" font-weight="bold" fill="accent">۸۱ ق</text>
  <text x="280" y="235" font-size="12" fill="ink" text-anchor="end">ابن‌اشعث ـ سیستان تا بصره</text>
  <text x="280" y="249" font-size="9.5" fill="muted" text-anchor="end">تا ۸۲ ق</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۲۲ ق</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">زیدبن علی ـ کوفه</text>
  <text x="280" y="297" font-size="9.5" fill="muted" text-anchor="end">زمان هشام</text>
  <circle cx="292" cy="326" r="7" fill="accent"/>
  <text x="280" y="318" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۲۵ ق</text>
  <text x="280" y="333" font-size="12" fill="ink" text-anchor="end">یحیی‌بن زید ـ خراسان</text>
  <text x="280" y="345" font-size="9.5" fill="muted" text-anchor="end">جوزجان</text>
  <circle cx="292" cy="374" r="7" fill="accent"/>
  <text x="280" y="366" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۳۲ ق</text>
  <text x="280" y="381" font-size="12" fill="ink" text-anchor="end">عباسیان؛ سفاح خلیفه</text>
  <text x="280" y="393" font-size="9.5" fill="muted" text-anchor="end">ابومسلم</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278;326;374" dur="16s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f13() = LessonFigure(
        id = "hist2-l7-tl",
        lessonId = "hist2-07",
        afterStep = 4,
        title = "عصر عباسی در یک نگاه",
        caption = "دو دوره و رویدادهای مهم",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۶۶ تا ۷۶",
        svg = """
<svg viewBox="0 0 340 362">
  <line x1="292" y1="14" x2="292" y2="350" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="350" stroke="accent" stroke-width="4" stroke-dasharray="362" stroke-dashoffset="362"><animate attributeName="stroke-dashoffset" values="362;0" dur="7s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۳۲ ق</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">سفاح؛ آغاز خلافت عباسی</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">ابومسلم</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۳۶ ق</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">منصور؛ بنای بغداد</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">تا ۱۵۸ ق</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۷۰ ق</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">هارون؛ برمکیان</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">تا ۱۹۳ ق</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۹۸ ق</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">مأمون؛ خاندان سهل</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">ولایتعهدی امام رضا (ع)</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۳۲ ق</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">پایان دورهٔ نیرومندی</text>
  <text x="280" y="249" font-size="9.5" fill="muted" text-anchor="end">امیرالامراهای ترک</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۹۷ ق</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">فاطمیان در شمال آفریقا</text>
  <text x="280" y="297" font-size="9.5" fill="muted" text-anchor="end">تا ۵۶۷ ق</text>
  <circle cx="292" cy="326" r="7" fill="accent"/>
  <text x="280" y="318" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۶۵۶ ق</text>
  <text x="280" y="333" font-size="12" fill="ink" text-anchor="end">یورش مغول به بغداد</text>
  <text x="280" y="345" font-size="9.5" fill="muted" text-anchor="end">پایان خلافت</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278;326" dur="14s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f14() = LessonFigure(
        id = "hist2-l7-divan",
        lessonId = "hist2-07",
        afterStep = 6,
        title = "دیوان‌های عصر عباسی",
        caption = "جدول کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۷۱",
        svg = """
<svg viewBox="0 0 340 350">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">دیوان‌ها (وزیر در رأس)</text>
  <line x1="330" y1="38" x2="330" y2="326" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">جند</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">سپاه و تدارکات</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="113.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">خراج (استیفاء)</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">مالیات زمین</text>
  <line x1="330" y1="150" x2="322" y2="150" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="134" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="155.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">بیت‌المال</text>
  <text x="206" y="149" font-size="10" fill="ink" text-anchor="end">اموال عمومی</text>
  <line x1="330" y1="192" x2="322" y2="192" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="176" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="197.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">برید</text>
  <text x="206" y="191" font-size="10" fill="ink" text-anchor="end">خبر و نامه‌رسانی</text>
  <line x1="330" y1="234" x2="322" y2="234" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="218" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="239.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">انشاء (رسائل)</text>
  <text x="206" y="233" font-size="10" fill="ink" text-anchor="end">نوشتن نامه‌ها</text>
  <line x1="330" y1="276" x2="322" y2="276" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="260" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="281.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">مظالم</text>
  <text x="206" y="275" font-size="10" fill="ink" text-anchor="end">شکایت‌ها</text>
  <line x1="330" y1="318" x2="322" y2="318" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="302" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="323.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">حسبه</text>
  <text x="206" y="317" font-size="10" fill="ink" text-anchor="end">بازار و اخلاق عمومی</text>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;92;134;176;218;260;302" dur="14s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f15() = LessonFigure(
        id = "hist2-l8-conquest",
        lessonId = "hist2-08",
        afterStep = 4,
        title = "جنگ‌های فتح ایران",
        caption = "از جسر تا قتل یزدگرد",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۸۱ تا ۸۴",
        svg = """
<svg viewBox="0 0 340 216">
  <line x1="292" y1="14" x2="292" y2="204" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="204" stroke="accent" stroke-width="4" stroke-dasharray="216" stroke-dashoffset="216"><animate attributeName="stroke-dashoffset" values="216;0" dur="5s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱۳ ق</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">جنگ جسر (پل)</text>
  <text x="280" y="49" font-size="9.5" fill="muted" text-anchor="end">پیروزی ایران</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۱۴ ق</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">قادسیه</text>
  <text x="280" y="87" font-size="9.5" fill="muted" text-anchor="end">رستم فرخزاد</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۱۶ ق</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">سقوط تیسفون؛ جلولا</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۲۱ ق</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">نهاوند = فتح‌الفتوح</text>
  <text x="280" y="163" font-size="9.5" fill="muted" text-anchor="end">پایان قطعی ساسانیان</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="306" y="186" font-size="10" font-weight="bold" fill="accent">۳۱ ق</text>
  <text x="280" y="187" font-size="12" fill="ink" text-anchor="end">قتل یزدگرد سوم در مرو</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">۶۵۱ م</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144;182" dur="10s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f16() = LessonFigure(
        id = "hist2-l8-moves",
        lessonId = "hist2-08",
        afterStep = 6,
        title = "جنبش‌های ایرانیان در عصر عباسی",
        caption = "پیوند با نام ابومسلم",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۸۶",
        svg = """
<svg viewBox="0 0 340 218">
  <line x1="292" y1="14" x2="292" y2="206" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="206" stroke="accent" stroke-width="4" stroke-dasharray="218" stroke-dashoffset="218"><animate attributeName="stroke-dashoffset" values="218;0" dur="4s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۳۷ ق</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">قتل ابومسلم؛ قیام سنباد</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">نیشابور</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۵۰ ق</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">استادسیس</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">بادغیس؛ شکست ۱۵۱</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۶۳ ق</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">پایان جنبش مقنع</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">سپیدجامگان</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۲۳ ق</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">کشته شدن بابک</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">افشین؛ معتصم</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182" dur="8s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f17() = LessonFigure(
        id = "hist2-l9-dyn",
        lessonId = "hist2-09",
        afterStep = 4,
        title = "سلسله‌های ایرانی سده‌های ۳ تا ۵ ق",
        caption = "سال آغاز طبق جدول کتاب",
        source = "جدول کتاب تاریخ ۲ چاپ ۱۴۰۴، ص ۹۰",
        svg = """
<svg viewBox="0 0 340 314">
  <line x1="292" y1="14" x2="292" y2="302" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="302" stroke="accent" stroke-width="4" stroke-dasharray="314" stroke-dashoffset="314"><animate attributeName="stroke-dashoffset" values="314;0" dur="6s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۰۴ ق</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">سامانیان (بخارا)</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">تا ۳۹۵</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۰۵ ق</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">طاهریان (مرو، نیشابور)</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">تا ۲۵۹؛ با حکم مأمون</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۴۷ ق</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">صفاریان (زرنگ)</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">یعقوب لیث</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۵۰ ق</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">علویان طبرستان (آمل)</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">تا ۳۱۶</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۳۱۹ ق</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">زیاریان</text>
  <text x="280" y="249" font-size="9.5" fill="muted" text-anchor="end">مرداویج</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۳۲۰ ق</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">آل‌بویه (ری، شیراز، بغداد)</text>
  <text x="280" y="297" font-size="9.5" fill="muted" text-anchor="end">تا ۴۵۴</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278" dur="12s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f18() = LessonFigure(
        id = "hist2-l9-science",
        lessonId = "hist2-09",
        afterStep = 6,
        title = "دانشمندان عصر طلایی",
        caption = "لقب یا اثر مهم",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۹۶ تا ۹۹",
        svg = """
<svg viewBox="0 0 340 296">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">علم در سده‌های ۳ تا ۵ ق</text>
  <line x1="330" y1="38" x2="330" y2="272" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">فلسفه</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">فارابی معلم دوم؛ ابن‌سینا شفا؛</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">مسکویه</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="123.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">ریاضی و نجوم</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">بیرونی، التفهیم، طول و عرض</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="170.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">پزشکی</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">رازی الکل و آبله؛ ابن‌سینا</text>
  <text x="206" y="174" font-size="10" fill="ink" text-anchor="end">قانون</text>
  <line x1="330" y1="212" x2="322" y2="212" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="196" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="217.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">معارف</text>
  <text x="206" y="211" font-size="10" fill="ink" text-anchor="end">طبری، کلینی، صدوق، شیخ توسی</text>
  <line x1="330" y1="254" x2="322" y2="254" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="238" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="264.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">فارسی</text>
  <text x="206" y="253" font-size="10" fill="ink" text-anchor="end">رودکی؛ شاهنامه؛ دانشنامهٔ علایی</text>
</svg>
""".trimIndent()
    )

    private fun f19() = LessonFigure(
        id = "hist2-l10-tl",
        lessonId = "hist2-10",
        afterStep = 5,
        title = "از غزنه تا اترار",
        caption = "رویدادهای مهم سیاسی و نظامی",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۱۰۱ تا ۱۰۵",
        svg = """
<svg viewBox="0 0 340 362">
  <line x1="292" y1="14" x2="292" y2="350" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="350" stroke="accent" stroke-width="4" stroke-dasharray="362" stroke-dashoffset="362"><animate attributeName="stroke-dashoffset" values="362;0" dur="7s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۳۵۰ ق</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">الپتگین در غزنه</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۴۲۰ ق</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">حملهٔ محمود به ری</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">کتابخانه سوخت</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۴۳۱ ق</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">دندانقان</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">پایان غزنویان در خراسان</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۴۴۷ ق</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">طغرل در بغداد</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">سلطان رکن‌الدوله</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۴۶۳ ق</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">ملازگرد</text>
  <text x="280" y="249" font-size="9.5" fill="muted" text-anchor="end">آلب‌ارسلان؛ آسیای صغیر</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۵۹۰ ق</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">تکش بر سلجوقیان</text>
  <text x="280" y="297" font-size="9.5" fill="muted" text-anchor="end">خوارزمشاهیان</text>
  <circle cx="292" cy="326" r="7" fill="accent"/>
  <text x="280" y="318" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۶۱۶ ق</text>
  <text x="280" y="333" font-size="12" fill="ink" text-anchor="end">حملهٔ چنگیز</text>
  <text x="280" y="345" font-size="9.5" fill="muted" text-anchor="end">بهانه: اترار</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278;326" dur="14s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f20() = LessonFigure(
        id = "hist2-l10-divan",
        lessonId = "hist2-10",
        afterStep = 6,
        title = "تشکیلات اداری سلجوقیان",
        caption = "نمودار کتاب",
        source = "نمودار کتاب تاریخ ۲ چاپ ۱۴۰۴، ص ۱۰۶ و ۱۰۷",
        svg = """
<svg viewBox="0 0 340 224">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">سلطان ← وزیر (دیوان وزارت/اعلی)</text>
  <line x1="330" y1="38" x2="330" y2="200" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">استیفا</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">مستوفی؛ درآمد و هزینه</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="113.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">انشا (طغرا)</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">منشی‌الممالک؛ نامه‌ها</text>
  <line x1="330" y1="150" x2="322" y2="150" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="134" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="155.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اشراف</text>
  <text x="206" y="149" font-size="10" fill="ink" text-anchor="end">مشرف؛ بازرسی دیوانیان</text>
  <line x1="330" y1="192" x2="322" y2="192" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="176" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="197.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">عرض</text>
  <text x="206" y="191" font-size="10" fill="ink" text-anchor="end">عارض؛ آمار و حقوق سپاه</text>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;92;134;176" dur="8s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f21() = LessonFigure(
        id = "hist2-l11-tl",
        lessonId = "hist2-11",
        afterStep = 5,
        title = "از چنگیز تا شاهرخ",
        caption = "دوره‌های مغول و تیموری",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۱۱۴ تا ۱۱۸",
        svg = """
<svg viewBox="0 0 340 362">
  <line x1="292" y1="14" x2="292" y2="350" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="350" stroke="accent" stroke-width="4" stroke-dasharray="362" stroke-dashoffset="362"><animate attributeName="stroke-dashoffset" values="362;0" dur="7s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۶۱۶ ق</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">موج اول حملهٔ مغول</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">تا ۶۲۲؛ چنگیز</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۶۵۴ ق</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">تأسیس ایلخانان</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">هولاکو</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۶۵۶ ق</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">فتح بغداد؛ پایان عباسیان</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۶۹۴ ق</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">مسلمان شدن غازان</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">رشیدالدین</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۷۳۶ ق</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">مرگ ابوسعید</text>
  <text x="280" y="249" font-size="9.5" fill="muted" text-anchor="end">سربداران؛ آشفتگی</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۷۷۱ ق</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">تیمور در ماوراءالنهر</text>
  <circle cx="292" cy="326" r="7" fill="accent"/>
  <text x="280" y="318" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۸۰۷ ق</text>
  <text x="280" y="333" font-size="12" fill="ink" text-anchor="end">شاهرخ</text>
  <text x="280" y="345" font-size="9.5" fill="muted" text-anchor="end">تا ۸۵۰؛ گوهرشاد</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278;326" dur="14s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f22() = LessonFigure(
        id = "hist2-l11-law",
        lessonId = "hist2-11",
        afterStep = 5,
        title = "قانون در عصر مغول ـ تیموری",
        caption = "چهار واژهٔ کلیدی",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۱۲۱ و ۱۲۲",
        svg = """
<svg viewBox="0 0 340 234">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">نظام حقوقی</text>
  <line x1="330" y1="38" x2="330" y2="210" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">ایرانیان</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">شرع و عرف؛ محکمهٔ شرع، مظالم،</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">حسبه</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="123.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">مغول</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">یاسا (قانون چنگیز)</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="165.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">دادگاه مغول</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">یرغو؛ یرغوچی</text>
  <line x1="330" y1="202" x2="322" y2="202" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="186" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="207.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">تیمور</text>
  <text x="206" y="201" font-size="10" fill="ink" text-anchor="end">تزوکات</text>
</svg>
""".trimIndent()
    )

    private fun f23() = LessonFigure(
        id = "hist2-l12-islam",
        lessonId = "hist2-12",
        afterStep = 3,
        title = "اسلام‌پذیری مغولان",
        caption = "از شمنی تا تشیع الجایتو",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۱۲۵ تا ۱۲۷",
        svg = """
<svg viewBox="0 0 340 218">
  <line x1="292" y1="14" x2="292" y2="206" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="206" stroke="accent" stroke-width="4" stroke-dasharray="218" stroke-dashoffset="218"><animate attributeName="stroke-dashoffset" values="218;0" dur="4s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">چنگیز</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">آیین شمنی؛ تسامح</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۶۸۱ ق</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">تکودار (احمد)</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">نخستین ایلخان مسلمان</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۶۹۴ ق</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">غازان (محمود)</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">اسلام دین رسمی</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۷۰۳ ق</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">الجایتو</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">گرایش به تشیع</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182" dur="8s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f24() = LessonFigure(
        id = "hist2-l12-build",
        lessonId = "hist2-12",
        afterStep = 5,
        title = "بناهای عصر ایلخانی و تیموری",
        caption = "از جدول کتاب",
        source = "جدول کتاب تاریخ ۲ چاپ ۱۴۰۴، ص ۱۳۰",
        svg = """
<svg viewBox="0 0 340 308">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">بناها</text>
  <line x1="330" y1="38" x2="330" y2="284" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">هولاکو</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">رصدخانهٔ مراغه</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="113.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">غازان</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">شنب غازان تبریز</text>
  <line x1="330" y1="150" x2="322" y2="150" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="134" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="155.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">الجایتو</text>
  <text x="206" y="149" font-size="10" fill="ink" text-anchor="end">گنبد سلطانیه</text>
  <line x1="330" y1="192" x2="322" y2="192" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="176" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="197.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">تیمور</text>
  <text x="206" y="191" font-size="10" fill="ink" text-anchor="end">مسجد بی‌بی‌خانم</text>
  <line x1="330" y1="234" x2="322" y2="234" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="218" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="239.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">گوهرشاد</text>
  <text x="206" y="233" font-size="10" fill="ink" text-anchor="end">مسجد گوهرشاد مشهد</text>
  <line x1="330" y1="276" x2="322" y2="276" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="260" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="281.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">الغ‌بیگ</text>
  <text x="206" y="275" font-size="10" fill="ink" text-anchor="end">رصدخانهٔ سمرقند</text>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;92;134;176;218;260" dur="12s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f25() = LessonFigure(
        id = "hist2-l13-tl",
        lessonId = "hist2-13",
        afterStep = 5,
        title = "فراز و فرود صفویه",
        caption = "از تاج‌گذاری تا سقوط اصفهان",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۱۳۷ تا ۱۴۷",
        svg = """
<svg viewBox="0 0 340 362">
  <line x1="292" y1="14" x2="292" y2="350" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="350" stroke="accent" stroke-width="4" stroke-dasharray="362" stroke-dashoffset="362"><animate attributeName="stroke-dashoffset" values="362;0" dur="7s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۵۰۱ م</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">تاج‌گذاری اسماعیل در تبریز</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">۸۸۰ ش</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۹۱۶ ق</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">شکست ازبکان (مرو)</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۹۲۰ ق</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">چالدران</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">توپخانهٔ عثمانی</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۹۳۰ ق</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">آغاز پادشاهی تهماسب</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">تثبیت؛ قزوین</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۹۹۶ ق</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">شاه عباس اول</text>
  <text x="280" y="249" font-size="9.5" fill="muted" text-anchor="end">اقتدار؛ اصفهان</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۰۰۱ ش</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">اخراج پرتغالی‌ها</text>
  <text x="280" y="297" font-size="9.5" fill="muted" text-anchor="end">۱۰ اردیبهشت</text>
  <circle cx="292" cy="326" r="7" fill="accent"/>
  <text x="280" y="318" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۷۲۲ م</text>
  <text x="280" y="333" font-size="12" fill="ink" text-anchor="end">سقوط اصفهان</text>
  <text x="280" y="345" font-size="9.5" fill="muted" text-anchor="end">۱۱۰۱ ش؛ افغان‌ها</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278;326" dur="14s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f26() = LessonFigure(
        id = "hist2-l13-admin",
        lessonId = "hist2-13",
        afterStep = 6,
        title = "نظام اداری صفوی",
        caption = "مقام‌های اصلی",
        source = "نمودار کتاب تاریخ ۲ چاپ ۱۴۰۴، ص ۱۴۳",
        svg = """
<svg viewBox="0 0 340 244">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">شاه</text>
  <line x1="330" y1="38" x2="330" y2="220" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اعتمادالدوله</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">وزیر اعظم؛ دیوان و مالیات</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="118.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">دولتخانه</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">قورچی‌باشی؛ قوللر آقاسی؛</text>
  <text x="206" y="122" font-size="10" fill="ink" text-anchor="end">دیوان‌بیگی</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="165.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">سرحدی</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">والی؛ بیگلربیگی؛ خوانین</text>
  <line x1="330" y1="202" x2="322" y2="202" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="186" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="212.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">شهر</text>
  <text x="206" y="201" font-size="10" fill="ink" text-anchor="end">داروغه؛ کلانتر؛ محتسب؛ عسس؛</text>
  <text x="206" y="216" font-size="10" fill="ink" text-anchor="end">کوتوال</text>
</svg>
""".trimIndent()
    )

    private fun f27() = LessonFigure(
        id = "hist2-l14-roots",
        lessonId = "hist2-14",
        afterStep = 3,
        title = "زمینه‌های شکوفایی فرهنگ صفوی",
        caption = "پنج زمینهٔ کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۱۴۸",
        svg = """
<svg viewBox="0 0 340 266">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">شکوفایی فرهنگ و هنر صفوی</text>
  <line x1="330" y1="38" x2="330" y2="242" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">سیاسی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">وحدت، یکپارچگی، انسجام</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="113.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">مذهبی</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">تشیع رسمی؛ علمای جبل عامل</text>
  <line x1="330" y1="150" x2="322" y2="150" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="134" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="155.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">حمایت</text>
  <text x="206" y="149" font-size="10" fill="ink" text-anchor="end">شاهان و مقام‌ها؛ سفارش آثار</text>
  <line x1="330" y1="192" x2="322" y2="192" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="176" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="197.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اقتصادی</text>
  <text x="206" y="191" font-size="10" fill="ink" text-anchor="end">گسترش وقف</text>
  <line x1="330" y1="234" x2="322" y2="234" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="218" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="239.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">میراث</text>
  <text x="206" y="233" font-size="10" fill="ink" text-anchor="end">ذوق ایرانی و هنر تیموری</text>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;92;134;176;218" dur="10s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f28() = LessonFigure(
        id = "hist2-l14-schools",
        lessonId = "hist2-14",
        afterStep = 5,
        title = "سه مکتب نگارگری صفوی",
        caption = "از تبریز تا اصفهان",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۱۵۴ و ۱۵۷",
        svg = """
<svg viewBox="0 0 340 170">
  <line x1="292" y1="14" x2="292" y2="158" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="158" stroke="accent" stroke-width="4" stroke-dasharray="170" stroke-dashoffset="170"><animate attributeName="stroke-dashoffset" values="170;0" dur="3s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">اسماعیل</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">مکتب تبریز</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">بهزاد؛ شاهنامهٔ تهماسبی</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">تهماسب</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">مکتب قزوین</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">دومین پایتخت</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">عباس اول</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">مکتب اصفهان</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">رضا عباسی؛ زندگی مردم</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134" dur="6s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f29() = LessonFigure(
        id = "hist2-l15-tl",
        lessonId = "hist2-15",
        afterStep = 4,
        title = "رویدادهای قرون وسطا",
        caption = "از پواتیه تا فتح قسطنطنیه",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۱۶۰ تا ۱۶۸",
        svg = """
<svg viewBox="0 0 340 410">
  <line x1="292" y1="14" x2="292" y2="398" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="398" stroke="accent" stroke-width="4" stroke-dasharray="410" stroke-dashoffset="410"><animate attributeName="stroke-dashoffset" values="410;0" dur="8s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۷۳۲ م</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">پواتیه؛ شارل مارتل</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">۱۱۴ ق</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۸۰۰ م</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">شارلمانی امپراتور مقدس روم</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">کریسمس</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۰۹۶ م</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">آغاز جنگ‌های صلیبی</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">پاپ اوربان دوم</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۱۸۷ م</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">آزادی بیت‌المقدس</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">صلاح‌الدین ایوبی</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۲۰۰ م</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">دانشگاه پاریس</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۲۹۱ م</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">پایان جنگ‌های صلیبی</text>
  <text x="280" y="297" font-size="9.5" fill="muted" text-anchor="end">۶۹۰ ق</text>
  <circle cx="292" cy="326" r="7" fill="accent"/>
  <text x="280" y="318" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۳۳۷ م</text>
  <text x="280" y="333" font-size="12" fill="ink" text-anchor="end">آغاز جنگ‌های صدساله</text>
  <text x="280" y="345" font-size="9.5" fill="muted" text-anchor="end">تا ۱۴۵۳</text>
  <circle cx="292" cy="374" r="7" fill="accent"/>
  <text x="280" y="366" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۴۵۳ م</text>
  <text x="280" y="381" font-size="12" fill="ink" text-anchor="end">فتح قسطنطنیه</text>
  <text x="280" y="393" font-size="9.5" fill="muted" text-anchor="end">پایان بیزانس</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278;326;374" dur="16s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f30() = LessonFigure(
        id = "hist2-l15-feudal",
        lessonId = "hist2-15",
        afterStep = 5,
        title = "هرم فئودالی",
        caption = "از کتاب",
        source = "نمودار کتاب تاریخ ۲ چاپ ۱۴۰۴، ص ۱۶۴",
        svg = """
<svg viewBox="0 0 340 192">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">پادشاه</text>
  <line x1="330" y1="38" x2="330" y2="168" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اربابان بزرگ</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">فئودال‌ها؛ قلعه؛ قضاوت و مالیات</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="123.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">اربابان کوچک و شوالیه‌ها</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">واسال‌ها؛ سوگند وفاداری</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="165.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">کشاورزان آزاد و سرف‌ها</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">وابسته به زمین؛ برده نیستند</text>
</svg>
""".trimIndent()
    )

    private fun f31() = LessonFigure(
        id = "hist2-l16-roots",
        lessonId = "hist2-16",
        afterStep = 3,
        title = "چرا رنسانس از ایتالیا آغاز شد؟",
        caption = "سه زمینهٔ کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۱۷۴ تا ۱۷۶",
        svg = """
<svg viewBox="0 0 340 192">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">رنسانس در ایتالیا</text>
  <line x1="330" y1="38" x2="330" y2="168" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">شهر و تجارت</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">ونیز، فلورانس؛ بورژوا؛ مدیچی</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="118.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">جهان اسلام</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">اندلس، سیسیل؛ ابن‌سینا، ابن‌رشد</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="165.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">پیشینه</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">آثار روم باستان؛ پانتئون</text>
</svg>
""".trimIndent()
    )

    private fun f32() = LessonFigure(
        id = "hist2-l16-tl",
        lessonId = "hist2-16",
        afterStep = 6,
        title = "از چاپ تا پروتستان",
        caption = "رویدادهای عصر جدید",
        source = "طراحی آموزشی بر اساس تاریخ ۲ چاپ ۱۴۰۴، ص ۱۷۹ تا ۱۸۶",
        svg = """
<svg viewBox="0 0 340 314">
  <line x1="292" y1="14" x2="292" y2="302" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="302" stroke="accent" stroke-width="4" stroke-dasharray="314" stroke-dashoffset="314"><animate attributeName="stroke-dashoffset" values="314;0" dur="6s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">قرن ۱۵</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">چاپ گوتنبرگ</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">تا ۱۵۰۰: هزار چاپخانه</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">پرتغال</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">دماغهٔ امید نیک؛ راه هند</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">دیاز، واسکو دوگاما</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">اسپانیا</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">کلمب و کشف آمریکا</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">فردیناند و ایزابل</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۵۱۷ م</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">۹۵ اصل لوتر</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">ویتنبرگ</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">قرن ۱۶</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">کوپرنیک</text>
  <text x="280" y="249" font-size="9.5" fill="muted" text-anchor="end">خورشیدمرکزی</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">قرن ۱۷</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">گالیله و تلسکوپ</text>
  <text x="280" y="297" font-size="9.5" fill="muted" text-anchor="end">پیزا</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278" dur="12s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )
}
