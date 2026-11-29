package com.example.data.figures

/** شکل‌های v7 برای «تاریخ ۳ — ایران و جهان معاصر (پایه دوازدهم انسانی، چاپ ۱۴۰۵)» (طراحی آموزشی برنامه؛ ارجاع صفحه در source). تولیدشده با tools/social1406/gen.py */
object History3Ketab1406Figures : LessonFigureSet {
    override val figures: List<LessonFigure> by lazy { listOf(f0(), f1(), f2(), f3(), f4(), f5(), f6(), f7(), f8(), f9(), f10(), f11(), f12(), f13(), f14(), f15(), f16(), f17(), f18(), f19(), f20(), f21(), f22()) }

    private fun f0() = LessonFigure(
        id = "hist3-l1-sources",
        lessonId = "hist3-01",
        afterStep = 7,
        title = "گونه‌های منابع تاریخی دورهٔ معاصر",
        caption = "پنج گونهٔ منبع در کتاب: کتاب‌ها، نشریات، اسناد و آرشیو، تاریخ شفاهی، بناها و اشیا",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۷ تا ۱۴",
        svg = """
<svg viewBox="0 0 340 296">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">منابع پژوهش دورهٔ معاصر</text>
  <line x1="330" y1="38" x2="330" y2="272" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">کتاب‌ها</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">تاریخی؛ خاطرات؛ سفرنامه؛ تراجم</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">(زندگی‌نامه)</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">نشریات</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">کاغذ اخبار؛ وقایع اتفاقیه؛</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">قانون؛ حبل‌المتین</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="175.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">اسناد و آرشیو</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">مکتوب؛ سمعی؛ فیلم؛ عکس</text>
  <line x1="330" y1="212" x2="322" y2="212" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="196" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="222.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">تاریخ شفاهی</text>
  <text x="206" y="211" font-size="10" fill="ink" text-anchor="end">مصاحبهٔ هدایت‌شده و دوسویه با</text>
  <text x="206" y="226" font-size="10" fill="ink" text-anchor="end">شاهدان</text>
  <line x1="330" y1="264" x2="322" y2="264" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="248" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="269.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">بناها و اشیا</text>
  <text x="206" y="263" font-size="10" fill="ink" text-anchor="end">بنا، خیابان، سکه، مهر، نشان</text>
</svg>
""".trimIndent()
    )

    private fun f1() = LessonFigure(
        id = "hist3-l2-timeline",
        lessonId = "hist3-02",
        afterStep = 1,
        title = "خط زمان: از سقوط اصفهان تا پایان زندیه",
        caption = "ترتیب رویدادهای ایران در فاصلهٔ صفویه تا قاجار",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۱۶ تا ۲۱",
        svg = """
<svg viewBox="0 0 340 314">
  <line x1="292" y1="14" x2="292" y2="302" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="302" stroke="accent" stroke-width="4" stroke-dasharray="314" stroke-dashoffset="314"><animate attributeName="stroke-dashoffset" values="314;0" dur="6s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۱۳۵ ق</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">سقوط اصفهان و پایان عملی صفویه</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">۱۷۲۳ م</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۱۱۴ ش</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">شورای دشت مغان؛ سلطنت نادر</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">۱۷۳۶ م</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۱۵۵ ق</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">شورای نجف (۷۰ عالم شیعه و سنی)</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">۱۷۴۳ م</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۱۵۷ ش</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">مرگ کریم‌خان؛ ستیز جانشینان</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">۱۷۷۹ م</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۱۶۷ ش</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">کشته شدن لطفعلی‌خان؛ انقراض زندیه</text>
  <text x="280" y="249" font-size="9.5" fill="muted" text-anchor="end">۱۷۹۴ م</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۲۱۲ ق</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">برافتادن حکومت شاهرخ در مشهد</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278" dur="12s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f2() = LessonFigure(
        id = "hist3-l2-europe",
        lessonId = "hist3-02",
        afterStep = 7,
        title = "انقلاب‌های اروپا و آمریکا",
        caption = "چهار تحول بزرگ غرب در آستانهٔ دوران معاصر",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۲۶ تا ۳۱",
        svg = """
<svg viewBox="0 0 340 254">
  <line x1="292" y1="14" x2="292" y2="242" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="242" stroke="accent" stroke-width="4" stroke-dasharray="254" stroke-dashoffset="254"><animate attributeName="stroke-dashoffset" values="254;0" dur="6s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱۶۸۸</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">انقلاب باشکوه انگلستان؛ مجلس منشأ قدرت</text>
  <text x="280" y="49" font-size="9.5" fill="muted" text-anchor="end">میلادی</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۱۷۷۵</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">آغاز جنگ استقلال آمریکا</text>
  <text x="280" y="87" font-size="9.5" fill="muted" text-anchor="end">میلادی</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۱۷۸۳</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">استقلال آمریکا</text>
  <text x="280" y="125" font-size="9.5" fill="muted" text-anchor="end">میلادی</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۱۷۸۹</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">حمله به باستیل؛ آغاز انقلاب فرانسه</text>
  <text x="280" y="163" font-size="9.5" fill="muted" text-anchor="end">۱۴ ژوئیه</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="306" y="186" font-size="10" font-weight="bold" fill="accent">۱۷۹۹</text>
  <text x="280" y="187" font-size="12" fill="ink" text-anchor="end">کودتای ناپلئون</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">میلادی</text>
  <circle cx="292" cy="220" r="7" fill="accent"/>
  <text x="306" y="224" font-size="10" font-weight="bold" fill="accent">۱۸۵۷</text>
  <text x="280" y="225" font-size="12" fill="ink" text-anchor="end">هند رسماً مستعمرهٔ انگلستان</text>
  <text x="280" y="239" font-size="9.5" fill="muted" text-anchor="end">پس از سرکوب شورش سربازان</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144;182;220" dur="12s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f3() = LessonFigure(
        id = "hist3-l3-kings",
        lessonId = "hist3-03",
        afterStep = 2,
        title = "خط زمان شاهان قاجار تا ناصرالدین‌شاه",
        caption = "سال‌ها هجری شمسی، طبق کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۳۳ تا ۳۶",
        svg = """
<svg viewBox="0 0 340 216">
  <line x1="292" y1="14" x2="292" y2="204" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="204" stroke="accent" stroke-width="4" stroke-dasharray="216" stroke-dashoffset="216"><animate attributeName="stroke-dashoffset" values="216;0" dur="5s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱۱۷۴</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">آقامحمدخان؛ تاج‌گذاری در تهران</text>
  <text x="280" y="49" font-size="9.5" fill="muted" text-anchor="end">ش</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۱۱۷۵</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">فتحعلی‌شاه؛ جنگ‌های ایران و روس</text>
  <text x="280" y="87" font-size="9.5" fill="muted" text-anchor="end">ش</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۱۲۱۳</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">محمدشاه؛ قائم‌مقام سپس آقاسی</text>
  <text x="280" y="125" font-size="9.5" fill="muted" text-anchor="end">ش</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۱۲۲۷</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">ناصرالدین‌شاه؛ امیرکبیر</text>
  <text x="280" y="163" font-size="9.5" fill="muted" text-anchor="end">ش</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="306" y="186" font-size="10" font-weight="bold" fill="accent">۱۲۷۵</text>
  <text x="280" y="187" font-size="12" fill="ink" text-anchor="end">پایان سلطنت ناصرالدین‌شاه</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">ش</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144;182" dur="10s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f4() = LessonFigure(
        id = "hist3-l3-treaties",
        lessonId = "hist3-03",
        afterStep = 6,
        title = "معاهده‌ها و سرزمین‌های جداشده",
        caption = "هر معاهده: طرف قرارداد و پیامد",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۴۲ تا ۴۵",
        svg = """
<svg viewBox="0 0 340 294">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">معاهده‌های عصر قاجار</text>
  <line x1="330" y1="38" x2="330" y2="270" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="59" rx="8" fill="soft" stroke="accent"/><text x="268" y="83.5" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">روسیه</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">گلستان (کشتی جنگی)؛ ترکمانچای</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">(غرامت، کاپیتولاسیون، ارس)؛</text>
  <text x="206" y="95" font-size="10" fill="ink" text-anchor="end">آخال (شرق خزر)</text>
  <line x1="330" y1="133" x2="322" y2="133" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="117" width="108" height="59" rx="8" fill="soft" stroke="accent"/><text x="268" y="150.5" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">انگلستان</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">مجمل و مفصل؛ پاریس (افغانستان و</text>
  <text x="206" y="147" font-size="10" fill="ink" text-anchor="end">هرات)؛ گلداسمیت (سیستان و</text>
  <text x="206" y="162" font-size="10" fill="ink" text-anchor="end">بلوچستان)</text>
  <line x1="330" y1="200" x2="322" y2="200" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="184" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="210.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">فرانسه</text>
  <text x="206" y="199" font-size="10" fill="ink" text-anchor="end">فین‌کنشتاین؛ هیئت نظامی؛ پایان</text>
  <text x="206" y="214" font-size="10" fill="ink" text-anchor="end">با صلح ناپلئون و روسیه</text>
  <line x1="330" y1="252" x2="322" y2="252" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="236" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="262.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">عثمانی</text>
  <text x="206" y="251" font-size="10" fill="ink" text-anchor="end">ارزنة‌الروم اول و دوم با وساطت</text>
  <text x="206" y="266" font-size="10" fill="ink" text-anchor="end">انگلیس و روسیه</text>
</svg>
""".trimIndent()
    )

    private fun f5() = LessonFigure(
        id = "hist3-l4-production",
        lessonId = "hist3-04",
        afterStep = 2,
        title = "سه شیوهٔ تولید در عصر قاجار",
        caption = "پیوند شیوهٔ زندگی با شیوهٔ تولید",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۴۸ تا ۵۰",
        svg = """
<svg viewBox="0 0 340 202">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">اقتصاد قاجار</text>
  <line x1="330" y1="38" x2="330" y2="178" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">سهم‌بری دهقانی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">روستاییان روی ملک ارباب؛ گاه تا</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">یک‌سوم بهرهٔ مالکانه</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="123.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">خرده‌کالایی</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">اقتصاد شهری؛ اصناف و کارگاه‌ها</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="170.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">شبانکارگی</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">ایلات و کوچ‌نشینان؛ گوشت، پوست،</text>
  <text x="206" y="174" font-size="10" fill="ink" text-anchor="end">پشم، گلیم</text>
</svg>
""".trimIndent()
    )

    private fun f6() = LessonFigure(
        id = "hist3-l4-handicraft",
        lessonId = "hist3-04",
        afterStep = 3,
        title = "چرخهٔ صنایع دستی",
        caption = "از رونق تا انحطاط",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۵۰ تا ۵۱",
        svg = """
<svg viewBox="0 0 340 266">
  <line x1="292" y1="14" x2="292" y2="254" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="254" stroke="accent" stroke-width="4" stroke-dasharray="266" stroke-dashoffset="266"><animate attributeName="stroke-dashoffset" values="266;0" dur="5s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">گام ۱</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">رکود پس از سقوط صفویه</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">گام ۲</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">تثبیت قاجار و پایان جنگ‌های داخلی</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">گام ۳</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">جنگ‌های ناپلئون؛ کالای اروپایی کم</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">گام ۴</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">پایان جنگ اروپا؛ سیل کالای فرنگی</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">گام ۵</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">انحطاط کاشان و اصفهان</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230" dur="10s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f7() = LessonFigure(
        id = "hist3-l5-timeline",
        lessonId = "hist3-05",
        afterStep = 3,
        title = "خط زمان پیروزی و افول مشروطه",
        caption = "تاریخ‌ها هجری شمسی طبق کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۶۴ تا ۷۷",
        svg = """
<svg viewBox="0 0 340 254">
  <line x1="292" y1="14" x2="292" y2="242" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="242" stroke="accent" stroke-width="4" stroke-dasharray="254" stroke-dashoffset="254"><animate attributeName="stroke-dashoffset" values="254;0" dur="6s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱۲۸۴</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">محرم ۱۳۲۳ ق؛ پخش عکس نوز</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۱۲۸۵</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">فرمان مشروطه (۱۴ مرداد)</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۱۲۸۶</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">امضای متمم قانون اساسی</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۱۲۸۷</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">به توپ بستن مجلس؛ استبداد صغیر</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="306" y="186" font-size="10" font-weight="bold" fill="accent">۱۲۸۸</text>
  <text x="280" y="187" font-size="12" fill="ink" text-anchor="end">فتح تهران؛ احمدشاه</text>
  <circle cx="292" cy="220" r="7" fill="accent"/>
  <text x="306" y="224" font-size="10" font-weight="bold" fill="accent">۱۲۹۰</text>
  <text x="280" y="225" font-size="12" fill="ink" text-anchor="end">اولتیماتوم روسیه؛ انحلال مجلس</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144;182;220" dur="12s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f8() = LessonFigure(
        id = "hist3-l5-causes",
        lessonId = "hist3-05",
        afterStep = 1,
        title = "زمینه‌های نهضت مشروطه",
        caption = "پنج زمینه به ترتیب کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۶۲ تا ۶۴",
        svg = """
<svg viewBox="0 0 340 316">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">زمینه‌های مشروطه</text>
  <line x1="330" y1="38" x2="330" y2="292" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">سرزمین</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">جدایی بخش‌های حاصلخیز به دست</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">روس و انگلیس</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">استعمار</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">فساد درباریان و امتیازهای متعدد</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">استبداد</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">قدرت متمرکز در شاه؛ نبود تضمین</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">جان و مال</text>
  <line x1="330" y1="222" x2="322" y2="222" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="206" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="232.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">علما</text>
  <text x="206" y="221" font-size="10" fill="ink" text-anchor="end">امر به معروف، عدالت‌خواهی؛</text>
  <text x="206" y="236" font-size="10" fill="ink" text-anchor="end">تجربهٔ تنباکو</text>
  <line x1="330" y1="274" x2="322" y2="274" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="258" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="284.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اندیشهٔ جدید</text>
  <text x="206" y="273" font-size="10" fill="ink" text-anchor="end">روزنامه‌ها، مهاجران و دانشجویان</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102;154;206;258" dur="10s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f9() = LessonFigure(
        id = "hist3-l6-blocs",
        lessonId = "hist3-06",
        afterStep = 3,
        title = "دو اردوگاه جنگ جهانی اول",
        caption = "اعضا طبق متن و پانوشت کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۸۳ تا ۸۶",
        svg = """
<svg viewBox="0 0 340 212">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">جنگ جهانی اول</text>
  <line x1="330" y1="38" x2="330" y2="188" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">اتحاد مثلث (متحدین)</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">آلمان؛ اتریش‌ـ‌مجارستان؛ عثمانی</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">به آن پیوست</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">اتفاق مثلث (متفقین)</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">انگلستان؛ فرانسه؛ روسیه تا ۱۹۱۷</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">تغییر صف</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">ایتالیا از ۱۹۱۵ به متفقین؛</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">آمریکا در اواخر جنگ</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102;154" dur="6s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f10() = LessonFigure(
        id = "hist3-l6-timeline",
        lessonId = "hist3-06",
        afterStep = 7,
        title = "ایران و جهان در جنگ جهانی اول",
        caption = "میلادی و شمسی طبق کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۸۴ تا ۹۱",
        svg = """
<svg viewBox="0 0 340 216">
  <line x1="292" y1="14" x2="292" y2="204" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="204" stroke="accent" stroke-width="4" stroke-dasharray="216" stroke-dashoffset="216"><animate attributeName="stroke-dashoffset" values="216;0" dur="5s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱۹۱۴</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">سارایوو؛ آغاز جنگ</text>
  <text x="280" y="49" font-size="9.5" fill="muted" text-anchor="end">۱۲۹۳ ش</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۱۹۱۵</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">ایتالیا به اتفاق مثلث</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۱۹۱۷</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">انقلاب بلشویکی روسیه</text>
  <text x="280" y="125" font-size="9.5" fill="muted" text-anchor="end">پاییز ۱۲۹۶ ش</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۱۹۱۸</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">پایان جنگ</text>
  <text x="280" y="163" font-size="9.5" fill="muted" text-anchor="end">پاییز ۱۲۹۷ ش</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="306" y="186" font-size="10" font-weight="bold" fill="accent">۱۹۱۹</text>
  <text x="280" y="187" font-size="12" fill="ink" text-anchor="end">قرارداد با وثوق‌الدوله</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144;182" dur="10s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f11() = LessonFigure(
        id = "hist3-l7-timeline",
        lessonId = "hist3-07",
        afterStep = 3,
        title = "از کودتا تا شهادت مدرس",
        caption = "تاریخ‌ها هجری شمسی طبق کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۹۲ تا ۹۷",
        svg = """
<svg viewBox="0 0 340 216">
  <line x1="292" y1="14" x2="292" y2="204" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="204" stroke="accent" stroke-width="4" stroke-dasharray="216" stroke-dashoffset="216"><animate attributeName="stroke-dashoffset" values="216;0" dur="5s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱۲۹۹</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">کودتای سوم اسفند</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۱۳۰۰</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">رضاخان وزیر جنگ</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۱۳۰۴</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">ماده‌واحده و مجلس مؤسسان</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۱۳۰۷</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">تبعید مدرس به خواف</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="306" y="186" font-size="10" font-weight="bold" fill="accent">۱۳۱۶</text>
  <text x="280" y="187" font-size="12" fill="ink" text-anchor="end">شهادت مدرس در کاشمر</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144;182" dur="10s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f12() = LessonFigure(
        id = "hist3-l7-reforms",
        lessonId = "hist3-07",
        afterStep = 4,
        title = "اقدامات رضاشاه از نگاه کتاب",
        caption = "هر اقدام و پیامد آن",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۹۵ تا ۹۷",
        svg = """
<svg viewBox="0 0 340 308">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">اقدامات رضاشاه</text>
  <line x1="330" y1="38" x2="330" y2="284" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">ارتش منظم</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">سرکوب و رعب</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="113.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">ادارهٔ کشور</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">وزارتخانه‌ها؛ استبداد فردی</text>
  <line x1="330" y1="150" x2="322" y2="150" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="134" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="155.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">راه‌آهن</text>
  <text x="206" y="149" font-size="10" fill="ink" text-anchor="end">شمالی‌ـ‌جنوبی؛ به سود انگلیس</text>
  <line x1="330" y1="192" x2="322" y2="192" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="176" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="197.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اسکان عشایر</text>
  <text x="206" y="191" font-size="10" fill="ink" text-anchor="end">خشونت؛ افت دامداری</text>
  <line x1="330" y1="234" x2="322" y2="234" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="218" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="239.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">ثروت شخصی</text>
  <text x="206" y="233" font-size="10" fill="ink" text-anchor="end">مصادرهٔ املاک</text>
  <line x1="330" y1="276" x2="322" y2="276" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="260" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="281.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">کشف حجاب</text>
  <text x="206" y="275" font-size="10" fill="ink" text-anchor="end">تقلید از آتاتورک؛ گوهرشاد</text>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;92;134;176;218;260" dur="12s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f13() = LessonFigure(
        id = "hist3-l8-timeline",
        lessonId = "hist3-08",
        afterStep = 4,
        title = "خط زمان جنگ جهانی دوم",
        caption = "میلادی، با معادل شمسی کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۱۰۵ تا ۱۰۹",
        svg = """
<svg viewBox="0 0 340 254">
  <line x1="292" y1="14" x2="292" y2="242" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="242" stroke="accent" stroke-width="4" stroke-dasharray="254" stroke-dashoffset="254"><animate attributeName="stroke-dashoffset" values="254;0" dur="6s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱۹۳۹</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">حمله به لهستان؛ آغاز جنگ</text>
  <text x="280" y="49" font-size="9.5" fill="muted" text-anchor="end">شهریور ۱۳۱۸</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۱۹۴۱</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">حمله به شوروی؛ اشغال ایران؛ پرل هاربر</text>
  <text x="280" y="87" font-size="9.5" fill="muted" text-anchor="end">شهریور ۱۳۲۰ اشغال ایران</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۱۹۴۴</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">نرماندی و آزادی فرانسه</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۱۹۴۵</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">سقوط برلین؛ بمب اتم؛ پایان</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="306" y="186" font-size="10" font-weight="bold" fill="accent">۱۹۴۷</text>
  <text x="280" y="187" font-size="12" fill="ink" text-anchor="end">استقلال هند</text>
  <circle cx="292" cy="220" r="7" fill="accent"/>
  <text x="306" y="224" font-size="10" font-weight="bold" fill="accent">۱۹۹۱</text>
  <text x="280" y="225" font-size="12" fill="ink" text-anchor="end">فروپاشی شوروی</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144;182;220" dur="12s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f14() = LessonFigure(
        id = "hist3-l8-dictators",
        lessonId = "hist3-08",
        afterStep = 2,
        title = "سه دیکتاتوری میان دو جنگ",
        caption = "کشور، حزب و سال قدرت‌گیری",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۱۰۱ تا ۱۰۴",
        svg = """
<svg viewBox="0 0 340 264">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">حکومت‌های خودکامه</text>
  <line x1="330" y1="38" x2="330" y2="240" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">استالین</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">شوروی؛ پس از مرگ لنین ۱۹۲۴؛</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">اشتراکی کردن مزارع</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">موسولینی</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">ایتالیا؛ حزب فاشیست؛ ۱۹۲۲؛</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">اتیوپی ۱۹۳۵</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">هیتلر</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">آلمان؛ حزب نازی؛ ۱۹۳۳؛ فضای</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">حیاتی</text>
  <line x1="330" y1="222" x2="322" y2="222" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="206" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="232.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">ژاپن نظامی</text>
  <text x="206" y="221" font-size="10" fill="ink" text-anchor="end">میجی؛ خروج از جامعهٔ ملل؛</text>
  <text x="206" y="236" font-size="10" fill="ink" text-anchor="end">لشکرکشی به چین</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102;154;206" dur="8s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f15() = LessonFigure(
        id = "hist3-l9-timeline",
        lessonId = "hist3-09",
        afterStep = 6,
        title = "خط زمان نهضت ملی شدن نفت",
        caption = "تاریخ‌ها دقیقاً طبق تاریخ ۳ چاپ ۱۴۰۵",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۱۱۹ تا ۱۲۷",
        svg = """
<svg viewBox="0 0 340 254">
  <line x1="292" y1="14" x2="292" y2="242" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="242" stroke="accent" stroke-width="4" stroke-dasharray="254" stroke-dashoffset="254"><animate attributeName="stroke-dashoffset" values="254;0" dur="6s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱۳۲۳</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">موازنهٔ منفی؛ طرح مصدق در مجلس ۱۴</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۱۳۲۸</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">تشکیل جبههٔ ملی (آبان)</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۱۳۲۹</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">تصویب ملی شدن نفت (اسفند)</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۱۳۳۰</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">نخست‌وزیری مصدق (اردیبهشت)</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="306" y="186" font-size="10" font-weight="bold" fill="accent">۱۳۳۱</text>
  <text x="280" y="187" font-size="12" fill="ink" text-anchor="end">قیام ۳۰ تیر</text>
  <circle cx="292" cy="220" r="7" fill="accent"/>
  <text x="306" y="224" font-size="10" font-weight="bold" fill="accent">۱۳۳۲</text>
  <text x="280" y="225" font-size="12" fill="ink" text-anchor="end">کودتای ۲۸ مرداد؛ ۱۶ آذر</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144;182;220" dur="12s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f16() = LessonFigure(
        id = "hist3-l9-oil",
        lessonId = "hist3-09",
        afterStep = 1,
        title = "از امتیاز دارسی تا قرارداد ۱۳۱۲",
        caption = "گام‌های سلطهٔ انگلیس بر نفت ایران",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۱۱۷ تا ۱۱۸",
        svg = """
<svg viewBox="0 0 340 178">
  <line x1="292" y1="14" x2="292" y2="166" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="166" stroke="accent" stroke-width="4" stroke-dasharray="178" stroke-dashoffset="178"><animate attributeName="stroke-dashoffset" values="178;0" dur="4s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱۲۸۰</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">امتیاز دارسی؛ ۶۰ سال؛ ۱۶٪ سود</text>
  <text x="280" y="49" font-size="9.5" fill="muted" text-anchor="end">۱۹۰۱ م</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۱۲۸۷</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">فوران چاه مسجد سلیمان</text>
  <text x="280" y="87" font-size="9.5" fill="muted" text-anchor="end">۱۹۰۸ م</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۱۹۱۴</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">خرید ۵۱٪ سهام به دست دولت انگلیس</text>
  <text x="280" y="125" font-size="9.5" fill="muted" text-anchor="end">میلادی</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۱۳۱۲</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">قرارداد رضاشاه؛ ۳۰ سال افزوده</text>
  <text x="280" y="163" font-size="9.5" fill="muted" text-anchor="end">۱۹۳۳ م</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144" dur="8s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f17() = LessonFigure(
        id = "hist3-l10-1340s",
        lessonId = "hist3-10",
        afterStep = 4,
        title = "آغاز نهضت امام خمینی",
        caption = "از انجمن‌ها تا تبعید",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۱۲۹ تا ۱۳۳",
        svg = """
<svg viewBox="0 0 340 178">
  <line x1="292" y1="14" x2="292" y2="166" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="166" stroke="accent" stroke-width="4" stroke-dasharray="178" stroke-dashoffset="178"><animate attributeName="stroke-dashoffset" values="178;0" dur="4s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱۳۴۰</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">اصلاحات ارضی؛ امینی</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۱۳۴۱</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">لغو تصویب‌نامهٔ انجمن‌ها؛ انقلاب سفید</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۱۳۴۲</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">فیضیه؛ قیام ۱۵ خرداد</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۱۳۴۳</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">کاپیتولاسیون؛ تبعید امام</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144" dur="8s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f18() = LessonFigure(
        id = "hist3-l10-victory",
        lessonId = "hist3-10",
        afterStep = 8,
        title = "از ۱۹ دی تا ۲۲ بهمن",
        caption = "روزشمار پیروزی انقلاب",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۱۳۸ تا ۱۴۱",
        svg = """
<svg viewBox="0 0 340 362">
  <line x1="292" y1="14" x2="292" y2="350" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="350" stroke="accent" stroke-width="4" stroke-dasharray="362" stroke-dashoffset="362"><animate attributeName="stroke-dashoffset" values="362;0" dur="7s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۹ دی ۱۳۵۶</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">قیام قم</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۹ بهمن ۱۳۵۶</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">قیام تبریز</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۷ شهریور ۱۳۵۷</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">جمعهٔ خونین</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۴ مهر ۱۳۵۷</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">هجرت امام به پاریس</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۶ دی ۱۳۵۷</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">خروج شاه</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۲ بهمن ۱۳۵۷</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">ورود امام</text>
  <circle cx="292" cy="326" r="7" fill="accent"/>
  <text x="280" y="318" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۲ بهمن ۱۳۵۷</text>
  <text x="280" y="333" font-size="12" fill="ink" text-anchor="end">پیروزی انقلاب</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278;326" dur="14s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f19() = LessonFigure(
        id = "hist3-l11-timeline",
        lessonId = "hist3-11",
        afterStep = 2,
        title = "استقرار نظام جمهوری اسلامی",
        caption = "تاریخ‌ها طبق کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۱۴۳ تا ۱۴۴",
        svg = """
<svg viewBox="0 0 340 314">
  <line x1="292" y1="14" x2="292" y2="302" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="302" stroke="accent" stroke-width="4" stroke-dasharray="314" stroke-dashoffset="314"><animate attributeName="stroke-dashoffset" values="314;0" dur="6s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">فروردین ۱۳۵۸</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">همه‌پرسی تعیین نظام</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۳ آبان ۱۳۵۸</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">تسخیر لانهٔ جاسوسی</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">آذر ۱۳۵۸</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">همه‌پرسی قانون اساسی</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">بهمن ۱۳۵۸</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">انتخابات ریاست جمهوری</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">اسفند ۱۳۵۸</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">انتخابات مجلس شورای اسلامی</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">آذر ۱۳۶۱</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">مجلس خبرگان رهبری</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278" dur="12s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f20() = LessonFigure(
        id = "hist3-l11-plots",
        lessonId = "hist3-11",
        afterStep = 3,
        title = "توطئه‌های دشمنان",
        caption = "پنج توطئه به ترتیب کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۱۴۵ تا ۱۴۸",
        svg = """
<svg viewBox="0 0 340 296">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">توطئه‌ها علیه نظام</text>
  <line x1="330" y1="38" x2="330" y2="272" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">آشوب</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">کردستان، خوزستان، سیستان،</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">ترکمن‌صحرا</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">ترور</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">فرقان (مطهری)؛ منافقین (بهشتی،</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">رجایی، باهنر)</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="175.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">طبس</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">۵ اردیبهشت ۱۳۵۹</text>
  <line x1="330" y1="212" x2="322" y2="212" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="196" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="222.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">کودتا</text>
  <text x="206" y="211" font-size="10" fill="ink" text-anchor="end">نوژه (نقاب) ۱۳۵۹؛ حزب توده ۱۳۶۰</text>
  <line x1="330" y1="264" x2="322" y2="264" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="248" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="269.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">نفوذ</text>
  <text x="206" y="263" font-size="10" fill="ink" text-anchor="end">فردی و جمعی در جنگ نرم</text>
</svg>
""".trimIndent()
    )

    private fun f21() = LessonFigure(
        id = "hist3-l12-timeline",
        lessonId = "hist3-12",
        afterStep = 5,
        title = "روزشمار جنگ تحمیلی",
        caption = "تاریخ‌ها طبق کتاب",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۱۵۴ تا ۱۶۶",
        svg = """
<svg viewBox="0 0 340 314">
  <line x1="292" y1="14" x2="292" y2="302" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="302" stroke="accent" stroke-width="4" stroke-dasharray="314" stroke-dashoffset="314"><animate attributeName="stroke-dashoffset" values="314;0" dur="6s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۳۱ شهریور ۱۳۵۹</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">آغاز جنگ تحمیلی</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۶ مهر ۱۳۵۹</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">قطعنامهٔ ۴۷۹</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۳ خرداد ۱۳۶۱</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">آزادی خرمشهر؛ بیت‌المقدس</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۹ تیر ۱۳۶۶</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">تصویب قطعنامهٔ ۵۹۸</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">تیر ۱۳۶۷</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">پذیرش قطعنامه؛ مرصاد</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۹ مرداد ۱۳۶۷</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">آتش‌بس</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278" dur="12s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f22() = LessonFigure(
        id = "hist3-l12-gains",
        lessonId = "hist3-12",
        afterStep = 7,
        title = "دستاوردهای دفاع مقدس",
        caption = "نظامی و فرهنگی‌ـ‌معنوی",
        source = "طراحی آموزشی بر اساس تاریخ ۳ چاپ ۱۴۰۵، ص ۱۶۸ تا ۱۶۹",
        svg = """
<svg viewBox="0 0 340 160">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">دستاوردهای دفاع مقدس</text>
  <line x1="330" y1="38" x2="330" y2="136" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">نظامی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">صنایع دفاعی؛ خودکفایی؛</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">سازماندهی داوطلبان؛ فرماندهان</text>
  <text x="206" y="95" font-size="10" fill="ink" text-anchor="end">مستعد</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">فرهنگی</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">خودباوری و خلاقیت جوانان؛ تثبیت</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">اقتدار نظام</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102" dur="4s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )
}
