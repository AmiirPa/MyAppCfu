package com.example.data.figures

/** شکل‌های v7 برای «تاریخ — پایه از صفر مطلق (پیش از تاریخ ۱ دهم)» (طراحی آموزشی برنامه؛ ارجاع صفحه در source). تولیدشده با tools/social1406/gen.py */
object HistoryZero1406Figures : LessonFigureSet {
    override val figures: List<LessonFigure> by lazy { listOf(f0(), f1(), f2(), f3(), f4()) }

    private fun f0() = LessonFigure(
        id = "hist0-l1-sources",
        lessonId = "hist0-01",
        afterStep = 4,
        title = "گونه‌های منبع",
        caption = "نقشهٔ ذهنی منابع تاریخ",
        source = "طراحی آموزشی برنامه؛ هم‌راستا با تاریخ ۲ درس ۱",
        svg = """
<svg viewBox="0 0 340 212">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">منبع تاریخی</text>
  <line x1="330" y1="38" x2="330" y2="188" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">نوشتاری</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">کتاب تاریخ؛ نامه؛ سند و فرمان؛</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">سفرنامه؛ روزنامه</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">غیرنوشتاری</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">بنا و محوطه؛ ابزار و ظرف؛ سکه و</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">لباس</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">شفاهی</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">قصه و افسانه؛ شعر و لالایی؛</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">خاطره (تاریخ شفاهی)</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102;154" dur="6s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f1() = LessonFigure(
        id = "hist0-l2-line",
        lessonId = "hist0-02",
        afterStep = 4,
        title = "خط زمان: پیش و پس از میلاد",
        caption = "سال صفر نداریم؛ قبل از میلاد برعکس شمرده می‌شود",
        source = "طراحی آموزشی برنامه",
        svg = """
<svg viewBox="0 0 340 266">
  <line x1="292" y1="14" x2="292" y2="254" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="254" stroke="accent" stroke-width="4" stroke-dasharray="266" stroke-dashoffset="266"><animate attributeName="stroke-dashoffset" values="266;0" dur="5s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۵۵۰ ق.م</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">هخامنشیان آغاز</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">قدیمی‌تر چون عدد بزرگ‌تر</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۳۳۰ ق.م</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">پایان هخامنشیان</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">۲۲۰ سال بعد</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="306" y="138" font-size="10" font-weight="bold" fill="accent">۱ م</text>
  <text x="280" y="139" font-size="12" fill="ink" text-anchor="end">مبدأ میلادی</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">بعد از ۱ ق.م؛ سال صفر نداریم</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۶۲۲ م</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">هجرت پیامبر (ص)</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">قرن هفتم میلادی</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۲۰۲۶ م</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">امروز</text>
  <text x="280" y="249" font-size="9.5" fill="muted" text-anchor="end">قرن بیست‌ویکم</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230" dur="10s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f2() = LessonFigure(
        id = "hist0-l3-drift",
        lessonId = "hist0-03",
        afterStep = 5,
        title = "چرا عدد قمری جلو می‌افتد؟",
        caption = "از ۶۲۲ م هر سه تقویم «سال ۱»اند؛ با گذشت زمان عدد قمری بزرگ‌تر می‌شود",
        source = "طراحی آموزشی برنامه",
        svg = """
<svg viewBox="0 0 340 224">
  <text x="334" y="29" font-size="11" fill="ink" text-anchor="end">هجرت (۶۲۲ م): شمسی</text>
  <rect x="229.9" y="16" width="0.1" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;229.9" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;0.1" dur="1.6s" fill="freeze"/></rect>
  <text x="225.9" y="29" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱ ش</text>
  <text x="334" y="63" font-size="11" fill="ink" text-anchor="end">هجرت (۶۲۲ م): قمری</text>
  <rect x="229.9" y="50" width="0.1" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;229.9" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;0.1" dur="1.6s" fill="freeze"/></rect>
  <text x="225.9" y="63" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱ ق</text>
  <text x="334" y="97" font-size="11" fill="ink" text-anchor="end">فرمان مشروطه: شمسی</text>
  <rect x="61.400000000000006" y="84" width="168.6" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;61.400000000000006" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;168.6" dur="1.6s" fill="freeze"/></rect>
  <text x="57.400000000000006" y="97" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱۲۸۵ ش</text>
  <text x="334" y="131" font-size="11" fill="ink" text-anchor="end">فرمان مشروطه: قمری</text>
  <rect x="56.30000000000001" y="118" width="173.7" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;56.30000000000001" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;173.7" dur="1.6s" fill="freeze"/></rect>
  <text x="52.30000000000001" y="131" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱۳۲۴ ق</text>
  <text x="334" y="165" font-size="11" fill="ink" text-anchor="end">اواخر ۲۰۲۶ م: شمسی</text>
  <rect x="45.599999999999994" y="152" width="184.4" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;45.599999999999994" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;184.4" dur="1.6s" fill="freeze"/></rect>
  <text x="41.599999999999994" y="165" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱۴۰۵ ش</text>
  <text x="334" y="199" font-size="11" fill="ink" text-anchor="end">اواخر ۲۰۲۶ م: قمری</text>
  <rect x="40.0" y="186" width="190.0" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;40.0" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;190.0" dur="1.6s" fill="freeze"/></rect>
  <text x="36.0" y="199" font-size="10" font-weight="bold" fill="ink" text-anchor="end">~۱۴۴۸ ق</text>
</svg>
""".trimIndent()
    )

    private fun f3() = LessonFigure(
        id = "hist0-l4-tree",
        lessonId = "hist0-04",
        afterStep = 3,
        title = "واژه‌های حکومت",
        caption = "از فرمانروا تا اداره",
        source = "طراحی آموزشی برنامه",
        svg = """
<svg viewBox="0 0 340 234">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">حکومت</text>
  <line x1="330" y1="38" x2="330" y2="210" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">فرمانروا</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">پادشاه (ارثی)؛ خلیفه (جانشین</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">پیامبر)</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="123.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">خاندان</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">سلسله یا دودمان؛ مثل صفویان</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="165.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">مرکز</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">پایتخت؛ مثل اصفهان</text>
  <line x1="330" y1="202" x2="322" y2="202" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="186" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="207.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اداره</text>
  <text x="206" y="201" font-size="10" fill="ink" text-anchor="end">وزیر؛ دیوان‌ها؛ مالیات</text>
</svg>
""".trimIndent()
    )

    private fun f4() = LessonFigure(
        id = "hist0-l5-tl",
        lessonId = "hist0-05",
        afterStep = 5,
        title = "از انقلاب صنعتی تا جنگ سرد",
        caption = "چند نقطهٔ بزرگ تاریخ معاصر",
        source = "طراحی آموزشی برنامه؛ سال‌ها از تاریخ ۳ چاپ ۱۴۰۵",
        svg = """
<svg viewBox="0 0 340 314">
  <line x1="292" y1="14" x2="292" y2="302" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="302" stroke="accent" stroke-width="4" stroke-dasharray="314" stroke-dashoffset="314"><animate attributeName="stroke-dashoffset" values="314;0" dur="6s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۲۸۵ ش</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">فرمان مشروطه</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">۱۹۰۶ م</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۹۱۴–۱۹۱۸</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">جنگ جهانی اول</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۲۹۹ ش</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">کودتای ۱۲۹۹</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">۱۹۲۱ م</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۹۳۹–۱۹۴۵</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">جنگ جهانی دوم</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۳۲۹ ش</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">ملی شدن نفت</text>
  <text x="280" y="249" font-size="9.5" fill="muted" text-anchor="end">۱۹۵۱ م</text>
  <circle cx="292" cy="278" r="7" fill="accent"/>
  <text x="280" y="270" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۳۵۷ ش</text>
  <text x="280" y="285" font-size="12" fill="ink" text-anchor="end">انقلاب اسلامی</text>
  <text x="280" y="297" font-size="9.5" fill="muted" text-anchor="end">۱۹۷۹ م</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230;278" dur="12s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )
}
