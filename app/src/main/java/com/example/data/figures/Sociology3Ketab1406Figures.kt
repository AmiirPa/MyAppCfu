package com.example.data.figures

/** شکل‌های v7 برای «جامعه‌شناسی ۳ (پایه دوازدهم انسانی، چاپ ۱۴۰۵)» (طراحی آموزشی برنامه؛ ارجاع صفحه در source). تولیدشده با tools/social1406/gen.py */
object Sociology3Ketab1406Figures : LessonFigureSet {
    override val figures: List<LessonFigure> by lazy { listOf(f0(), f1(), f2(), f3(), f4(), f5(), f6(), f7(), f8(), f9(), f10(), f11(), f12(), f13(), f14(), f15(), f16(), f17(), f18(), f19(), f20(), f21()) }

    private fun f0() = LessonFigure(
        id = "soc3-l1-stock",
        lessonId = "soc3-01",
        afterStep = 4,
        title = "ذخیرهٔ دانشی و دو بخش آن",
        caption = "پیوند دانش عمومی و دانش علمی",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۲ تا ۶",
        svg = """
<svg viewBox="0 0 340 254">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">ذخیرهٔ دانشی</text>
  <line x1="330" y1="38" x2="330" y2="230" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">دانش عمومی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">حاصل زندگی؛ مشترک؛ گسترده‌ترین</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">بخش؛ مثل هوا</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">دانش علمی</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">تأمل در دانش عمومی؛ عمیق و</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">دقیق؛ حل مسئله</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="175.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">تعارض</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">رها کردن بخشی یا طرح ایدهٔ نو</text>
  <line x1="330" y1="212" x2="322" y2="212" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="196" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="222.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">علم بومی</text>
  <text x="206" y="211" font-size="10" fill="ink" text-anchor="end">هویت فرهنگی خودی + زبان</text>
  <text x="206" y="226" font-size="10" fill="ink" text-anchor="end">جهان‌شمول</text>
</svg>
""".trimIndent()
    )

    private fun f1() = LessonFigure(
        id = "soc3-l2-sciences",
        lessonId = "soc3-02",
        afterStep = 3,
        title = "جایگاه علوم",
        caption = "موضوع هر دسته از علوم طبق کتاب",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۱۱ تا ۱۲",
        svg = """
<svg viewBox="0 0 340 244">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">دسته‌بندی علوم</text>
  <line x1="330" y1="38" x2="330" y2="220" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">علوم طبیعی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">پدیده‌های مستقل از اراده؛ نجوم،</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">زمین‌شناسی، پزشکی</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="123.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">علوم انسانی</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">همهٔ کنش‌ها؛ روان‌شناسی</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="170.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">علوم اجتماعی</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">کنش‌های اجتماعی؛ جامعه‌شناسی،</text>
  <text x="206" y="174" font-size="10" fill="ink" text-anchor="end">اقتصاد</text>
  <line x1="330" y1="212" x2="322" y2="212" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="196" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="217.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">فلسفه</text>
  <text x="206" y="211" font-size="10" fill="ink" text-anchor="end">اصل وجود و علیت؛ دانش مستقل</text>
</svg>
""".trimIndent()
    )

    private fun f2() = LessonFigure(
        id = "soc3-l2-benefits",
        lessonId = "soc3-02",
        afterStep = 4,
        title = "فواید علوم طبیعی و علوم اجتماعی",
        caption = "جدول مقایسهٔ کتاب",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۱۳",
        svg = """
<svg viewBox="0 0 340 175">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">مقایسهٔ فواید</text>
  <line x1="330" y1="38" x2="330" y2="151" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">علوم طبیعی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">شناخت و پیش‌بینی طبیعت؛ رهایی</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">از محدودیت طبیعت</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="59" rx="8" fill="soft" stroke="accent"/><text x="268" y="135.5" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">علوم اجتماعی</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">فهم معنا؛ پیش‌بینی کنش؛ داوری</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">خوب و بد؛ رهایی از ظلم؛ هدایت</text>
  <text x="206" y="147" font-size="10" fill="ink" text-anchor="end">فناوری</text>
</svg>
""".trimIndent()
    )

    private fun f3() = LessonFigure(
        id = "soc3-l3-system",
        lessonId = "soc3-03",
        afterStep = 3,
        title = "ساختار و نظام اجتماعی",
        caption = "تشبیه خودرو در کتاب",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۲۳ تا ۲۴",
        svg = """
<svg viewBox="0 0 340 150">
  <rect x="182" y="20" width="150" height="110" rx="12" fill="soft" stroke="accent"/>
  <text x="257" y="44" font-size="13" font-weight="bold" fill="ink" text-anchor="middle">ساختار اجتماعی</text>
  <text x="257" y="64" font-size="10.5" fill="muted" text-anchor="middle">پیوند پدیده‌های اجتماعی</text>
  <rect x="222" y="82" width="70" height="22" rx="6" fill="accent"/>
  <circle cx="237" cy="108" r="7" fill="ink"/><circle cx="277" cy="108" r="7" fill="ink"/>
  <text x="257" y="124" font-size="9.5" fill="muted" text-anchor="middle">خودروی پارک‌شده</text>
  <rect x="8" y="20" width="150" height="110" rx="12" fill="soft" stroke="good"/>
  <text x="83" y="44" font-size="13" font-weight="bold" fill="ink" text-anchor="middle">نظام اجتماعی</text>
  <text x="83" y="64" font-size="10.5" fill="muted" text-anchor="middle">ساختار پویا</text>
  <g>
    <rect x="48" y="82" width="70" height="22" rx="6" fill="good"/>
    <circle cx="63" cy="108" r="7" fill="ink"/><circle cx="103" cy="108" r="7" fill="ink"/>
    <animateTransform attributeName="transform" type="translate" values="-30 0;20 0;-30 0" dur="4s" repeatCount="indefinite"/>
  </g>
  <text x="83" y="124" font-size="9.5" fill="muted" text-anchor="middle">خودروی در حرکت</text>
  <line x1="176" y1="75" x2="164" y2="75" stroke="warn" stroke-width="3"/>
  <polygon points="160,75 168,70 168,80" fill="warn"/>
</svg>
""".trimIndent()
    )

    private fun f4() = LessonFigure(
        id = "soc3-l3-explanatory",
        lessonId = "soc3-03",
        afterStep = 6,
        title = "جامعه‌شناسی تبیینی در یک نگاه",
        caption = "موضوع، روش، هدف و نقد",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۲۵ تا ۳۰",
        svg = """
<svg viewBox="0 0 340 254">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">جامعه‌شناسی تبیینی</text>
  <line x1="330" y1="38" x2="330" y2="230" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">موضوع</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">پدیده‌های اجتماعی مثل پدیده‌های</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">طبیعی</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">روش</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">حسی و تجربی؛ نگاه از بیرون؛</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">پوزیتیویسم</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="175.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">هدف</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">پیش‌بینی، پیشگیری و کنترل</text>
  <line x1="330" y1="212" x2="322" y2="212" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="196" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="222.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">نقد</text>
  <text x="206" y="211" font-size="10" fill="ink" text-anchor="end">جامعه فقط پدیدهٔ طبیعی نیست؛</text>
  <text x="206" y="226" font-size="10" fill="ink" text-anchor="end">مسیرها گوناگون‌اند</text>
</svg>
""".trimIndent()
    )

    private fun f5() = LessonFigure(
        id = "soc3-l4-three",
        lessonId = "soc3-04",
        afterStep = 4,
        title = "سه پیامد نادیده گرفتن کنش",
        caption = "ویژگی کنش و پیامد متناظر",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۳۶ تا ۳۹",
        svg = """
<svg viewBox="0 0 340 202">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">نادیده گرفتن کنش اجتماعی</text>
  <line x1="330" y1="38" x2="330" y2="178" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">رکود اراده‌ها</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">کنش ارادی است؛ قفس آهنین وبر</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="118.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">سقوط ارزش‌ها</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">کنش هدف‌دار است؛ داوری اخلاقی</text>
  <text x="206" y="122" font-size="10" fill="ink" text-anchor="end">ناممکن</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="170.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">افول معانی</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">کنش معنادار است؛ فقط توصیف</text>
  <text x="206" y="174" font-size="10" fill="ink" text-anchor="end">رفتار</text>
</svg>
""".trimIndent()
    )

    private fun f6() = LessonFigure(
        id = "soc3-l5-meanings",
        lessonId = "soc3-05",
        afterStep = 3,
        title = "سه پدیده، سه معنا",
        caption = "شباهت ظاهری و تفاوت معنایی",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۴۴ تا ۴۶",
        svg = """
<svg viewBox="0 0 340 202">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">دست شستن از جان</text>
  <line x1="330" y1="38" x2="330" y2="178" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">شهادت‌طلبی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">حیات جاودانه؛ دفاع از دین؛</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">مبارزه با ظلم</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">فداکاری برای وطن</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">غرور ملی؛ میهن‌دوستی؛ غلبه بر</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">دشمن</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="175.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">خودکشی</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">پوچی؛ رنج‌گریزی؛ بحران معنویت</text>
</svg>
""".trimIndent()
    )

    private fun f7() = LessonFigure(
        id = "soc3-l5-compare",
        lessonId = "soc3-05",
        afterStep = 6,
        title = "تبیینی در برابر تفسیری",
        caption = "جدول‌های کتاب کنار هم",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۲۶ و ۵۱",
        svg = """
<svg viewBox="0 0 340 160">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">دو رویکرد جامعه‌شناسی</text>
  <line x1="330" y1="38" x2="330" y2="136" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">تبیینی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">پدیده‌های اجتماعی؛ تجربی و</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">کمّی؛ از بیرون؛ کنترل</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">تفسیری</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">کنش و معنا؛ تفسیر و کیفی؛ از</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">درون؛ معنابخشی</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102" dur="4s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f8() = LessonFigure(
        id = "soc3-l6-tools",
        lessonId = "soc3-06",
        afterStep = 5,
        title = "ابزار و منبع قدرت",
        caption = "جدول «تشریح کنید» کتاب و روند تاریخی",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۵۸ تا ۶۱",
        svg = """
<svg viewBox="0 0 340 212">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">قدرت اجتماعی</text>
  <line x1="330" y1="38" x2="330" y2="188" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">شخصیت</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">امروز نزدیک به اقناعی؛ ارزش:</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">قدرت؛ اثرش کم شده</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">مالکیت</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">بیشتر تشویقی؛ ارزش: ثروت؛ سهمش</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">کم شده</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">سازمان</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">اقناعی؛ ارزش: دانش؛ مهم‌ترین</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">منبع امروز</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102;154" dur="6s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f9() = LessonFigure(
        id = "soc3-l6-realms",
        lessonId = "soc3-06",
        afterStep = 7,
        title = "ظرفیت رویکردها در سه قلمرو",
        caption = "جدول «تفسیر کنید» کتاب",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۶۶",
        svg = """
<svg viewBox="0 0 340 190">
  <rect x="4" y="4" width="332" height="30" rx="6" fill="accent"/>
  <text x="300" y="24" font-size="11" font-weight="bold" fill="on-accent" text-anchor="middle">قلمرو</text>
  <text x="200" y="24" font-size="11" font-weight="bold" fill="on-accent" text-anchor="middle">تبیینی</text>
  <text x="130" y="24" font-size="11" font-weight="bold" fill="on-accent" text-anchor="middle">تفسیری</text>
  <text x="55" y="24" font-size="11" font-weight="bold" fill="on-accent" text-anchor="middle">انتقادی</text>
  <rect x="4" y="40" width="332" height="44" rx="6" fill="soft"/>
  <text x="300" y="60" font-size="11" fill="ink" text-anchor="middle">حقیقی</text>
  <text x="300" y="75" font-size="9" fill="muted" text-anchor="middle">فضیلت و رذیلت</text>
  <text x="200" y="68" font-size="18" font-weight="bold" fill="bad" text-anchor="middle">−</text>
  <text x="130" y="68" font-size="18" font-weight="bold" fill="bad" text-anchor="middle">−</text>
  <text x="55" y="68" font-size="18" font-weight="bold" fill="warn" text-anchor="middle">؟<animate attributeName="opacity" values="1;0.2;1" dur="2s" repeatCount="indefinite"/></text>
  <rect x="4" y="90" width="332" height="44" rx="6" fill="soft"/>
  <text x="300" y="110" font-size="11" fill="ink" text-anchor="middle">آرمانی</text>
  <text x="300" y="125" font-size="9" fill="muted" text-anchor="middle">معانی و تدابیر</text>
  <text x="200" y="118" font-size="18" font-weight="bold" fill="bad" text-anchor="middle">−</text>
  <text x="130" y="118" font-size="18" font-weight="bold" fill="good" text-anchor="middle">+</text>
  <text x="55" y="118" font-size="18" font-weight="bold" fill="good" text-anchor="middle">+</text>
  <rect x="4" y="140" width="332" height="44" rx="6" fill="soft"/>
  <text x="300" y="160" font-size="11" fill="ink" text-anchor="middle">واقعی</text>
  <text x="300" y="175" font-size="9" fill="muted" text-anchor="middle">قدرت</text>
  <text x="200" y="168" font-size="18" font-weight="bold" fill="good" text-anchor="middle">+</text>
  <text x="130" y="168" font-size="18" font-weight="bold" fill="bad" text-anchor="middle">−</text>
  <text x="55" y="168" font-size="18" font-weight="bold" fill="good" text-anchor="middle">+</text>
</svg>
""".trimIndent()
    )

    private fun f10() = LessonFigure(
        id = "soc3-l7-diff",
        lessonId = "soc3-07",
        afterStep = 3,
        title = "سه نوع تفاوت",
        caption = "نمودار کتاب: اسمی و رتبه‌ای",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۷۰",
        svg = """
<svg viewBox="0 0 340 202">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">تفاوت‌ها</text>
  <line x1="330" y1="38" x2="330" y2="178" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اسمی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">رتبه‌بندی ندارد؛ رنگ پوست؛</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">جنسیت</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="123.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">نابرابری طبیعی</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">رتبه‌ای؛ قد؛ ضریب هوشی</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="170.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">نابرابری اجتماعی</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">رتبه‌ای و ساختهٔ جامعه؛ ثروت؛</text>
  <text x="206" y="174" font-size="10" fill="ink" text-anchor="end">تحصیلات</text>
</svg>
""".trimIndent()
    )

    private fun f11() = LessonFigure(
        id = "soc3-l7-models",
        lessonId = "soc3-07",
        afterStep = 7,
        title = "سه رویکرد به نابرابری",
        caption = "آغاز و پایان رقابت در هر رویکرد",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۷۲ تا ۷۶",
        svg = """
<svg viewBox="0 0 340 200">
  <text x="334" y="16" font-size="11" font-weight="bold" fill="ink" text-anchor="end">آغاز رقابت ← پایان رقابت</text>
  <text x="334" y="48" font-size="10" font-weight="bold" fill="accent" text-anchor="end">لیبرالی</text>
  <rect x="122" y="34" width="116" height="22" rx="6" fill="bad" fill-opacity="0.25"/>
  <text x="182" y="49" font-size="10" fill="ink" text-anchor="middle">آغاز نابرابر ✗</text>
  <rect x="2" y="34" width="116" height="22" rx="6" fill="good" fill-opacity="0.25"/>
  <text x="62" y="49" font-size="10" fill="ink" text-anchor="middle">پایان آزاد ✓</text>
  <text x="334" y="98" font-size="10" font-weight="bold" fill="accent" text-anchor="end">کمونیستی</text>
  <rect x="122" y="84" width="116" height="22" rx="6" fill="good" fill-opacity="0.25"/>
  <text x="182" y="99" font-size="10" fill="ink" text-anchor="middle">آغاز برابر ✓</text>
  <rect x="2" y="84" width="116" height="22" rx="6" fill="bad" fill-opacity="0.25"/>
  <text x="62" y="99" font-size="10" fill="ink" text-anchor="middle">پایان تحمیلی ✗</text>
  <text x="334" y="148" font-size="10" font-weight="bold" fill="accent" text-anchor="end">عدالت اجتماعی</text>
  <rect x="122" y="134" width="116" height="22" rx="6" fill="good" fill-opacity="0.25"/>
  <text x="182" y="149" font-size="10" fill="ink" text-anchor="middle">آغاز برابر ✓</text>
  <rect x="2" y="134" width="116" height="22" rx="6" fill="good" fill-opacity="0.25"/>
  <text x="62" y="149" font-size="10" fill="ink" text-anchor="middle">پایان: شایستگی ✓</text>
  <circle cx="242" cy="145" r="6" fill="warn"><animate attributeName="cx" values="242;2" dur="3s" repeatCount="indefinite"/></circle>
  <text x="170" y="188" font-size="9.5" fill="muted" text-anchor="middle">تفسیر ما از مدل ص ۷۶ کتاب (حوزهٔ برابری و حوزهٔ رقابت)</text>
</svg>
""".trimIndent()
    )

    private fun f12() = LessonFigure(
        id = "soc3-l7-critical",
        lessonId = "soc3-07",
        afterStep = 9,
        title = "جامعه‌شناسی انتقادی در یک نگاه",
        caption = "جدول کتاب: موضوع، روش، هدف",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۸۰",
        svg = """
<svg viewBox="0 0 340 244">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">جامعه‌شناسی انتقادی</text>
  <line x1="330" y1="38" x2="330" y2="220" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">موضوع</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">کنش‌های اجتماعی و پیامدهای آن</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="113.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">روش</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">تفسیری؛ انتقادی؛ تجویزی</text>
  <line x1="330" y1="150" x2="322" y2="150" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="134" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="160.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">هدف</text>
  <text x="206" y="149" font-size="10" fill="ink" text-anchor="end">انتقاد از وضع موجود؛ تجویز وضع</text>
  <text x="206" y="164" font-size="10" fill="ink" text-anchor="end">مطلوب و راه رسیدن به آن</text>
  <line x1="330" y1="202" x2="322" y2="202" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="186" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="212.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">نقد کتاب</text>
  <text x="206" y="201" font-size="10" fill="ink" text-anchor="end">حقیقتی کشف نمی‌کند؛ فقط نقد</text>
  <text x="206" y="216" font-size="10" fill="ink" text-anchor="end">سلطه</text>
</svg>
""".trimIndent()
    )

    private fun f13() = LessonFigure(
        id = "soc3-l8-models",
        lessonId = "soc3-08",
        afterStep = 6,
        title = "سه الگوی سیاست‌گذاری هویتی",
        caption = "تنازع در برابر تعارف",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۸۳ تا ۸۸",
        svg = """
<svg viewBox="0 0 340 202">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">الگوهای هویتی</text>
  <line x1="330" y1="38" x2="330" y2="178" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">همانندسازی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">مدرن؛ حذف تفاوت‌ها؛ یکسان‌سازی</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="118.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">تکثرگرا</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">پسامدرن؛ حفظ و تشدید تفاوت؛</text>
  <text x="206" y="122" font-size="10" fill="ink" text-anchor="end">ساختار مشترک</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="170.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">تعارف</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">قرآنی؛ شناخت متقابل؛ احترام به</text>
  <text x="206" y="174" font-size="10" fill="ink" text-anchor="end">تفاوت و ساختن اشتراک</text>
</svg>
""".trimIndent()
    )

    private fun f14() = LessonFigure(
        id = "soc3-l8-timeline",
        lessonId = "soc3-08",
        afterStep = 4,
        title = "از هویت دینی تا سیاستِ هویت",
        caption = "سیر تاریخی هویت در درس",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۸۳ تا ۸۶",
        svg = """
<svg viewBox="0 0 340 218">
  <line x1="292" y1="14" x2="292" y2="206" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="206" stroke="accent" stroke-width="4" stroke-dasharray="218" stroke-dashoffset="218"><animate attributeName="stroke-dashoffset" values="218;0" dur="4s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="306" y="42" font-size="10" font-weight="bold" fill="accent">پیش</text>
  <text x="280" y="43" font-size="12" fill="ink" text-anchor="end">هویت دینی مسیحی</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">پیش از جهان متجدد</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="306" y="90" font-size="10" font-weight="bold" fill="accent">مدرن</text>
  <text x="280" y="91" font-size="12" fill="ink" text-anchor="end">دولت‌ـ‌ملت و ناسیونالیسم</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">سیاست همانندسازی</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">پسامدرن</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">هویت‌های خرد و محلی</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">سیاستِ هویت و تکثرگرایی</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">اواخر قرن ۲۰</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">هویت به‌جای قشربندی</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">محور مباحث فکری و سیاسی</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182" dur="8s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f15() = LessonFigure(
        id = "soc3-l8-three",
        lessonId = "soc3-08",
        afterStep = 8,
        title = "سه جامعه‌شناسی کنار هم",
        caption = "جدول «مقایسه کنید» ص ۹۱",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، درس‌های ۳، ۵، ۷ و ۸",
        svg = """
<svg viewBox="0 0 340 212">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">سه نوع جامعه‌شناسی</text>
  <line x1="330" y1="38" x2="330" y2="188" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">تبیینی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">پدیده‌های اجتماعی؛ تجربی؛</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">پیش‌بینی و کنترل</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">تفسیری</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">کنش و معنا؛ تفسیر از درون؛</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">معنابخشی و انسجام‌بخشی</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">انتقادی</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">کنش و پیامدها؛ تفسیری، انتقادی،</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">تجویزی؛ نقد و تجویز</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102;154" dur="6s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f16() = LessonFigure(
        id = "soc3-l9-farabi",
        lessonId = "soc3-09",
        afterStep = 5,
        title = "جامعه‌های فارابی",
        caption = "مدینهٔ فاضله و جوامع غیرفاضله",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۹۷ تا ۹۸",
        svg = """
<svg viewBox="0 0 340 254">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">علم مدنی فارابی</text>
  <line x1="330" y1="38" x2="330" y2="230" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">مدینهٔ فاضله</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">بر محور علم؛ تجربی، عقلی و</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">وحیانی</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">مدینهٔ جاهله</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">بی‌بهره از علوم عقلی؛ فقط علم</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">ابزاری</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">مدینهٔ فاسقه</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">انحراف عملی؛ می‌داند ولی عمل</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">نمی‌کند</text>
  <line x1="330" y1="222" x2="322" y2="222" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="206" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="227.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">مدینهٔ ضالّه</text>
  <text x="206" y="221" font-size="10" fill="ink" text-anchor="end">انحراف نظری؛ تحریف علم</text>
</svg>
""".trimIndent()
    )

    private fun f17() = LessonFigure(
        id = "soc3-l9-thinkers",
        lessonId = "soc3-09",
        afterStep = 7,
        title = "اندیشمندان اجتماعی مسلمان",
        caption = "ترتیب زمانی تقریبی و روش هر کدام",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۹۷ تا ۱۰۱ (سده‌ها از دانش عمومی؛ تأیید نشده با کتاب)",
        svg = """
<svg viewBox="0 0 340 218">
  <line x1="292" y1="14" x2="292" y2="206" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="206" stroke="accent" stroke-width="4" stroke-dasharray="218" stroke-dashoffset="218"><animate attributeName="stroke-dashoffset" values="218;0" dur="4s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">قرن ۴ ق</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">فارابی: علم مدنی</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">عقلی؛ انتقادی؛ مدینهٔ فاضله</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">قرن ۴–۵ ق</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">مسکویه: تجارب‌الامم</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">تبیینی</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">قرن ۵ ق</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">بیرونی: تحقیق ماللهند</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">تجربی، تفهمی، انتقادی</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">قرن ۸ ق</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">ابن‌خلدون: علم عمران</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">تجربی؛ عصبیت؛ محافظه‌کار</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182" dur="8s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f18() = LessonFigure(
        id = "soc3-l9-reason",
        lessonId = "soc3-09",
        afterStep = 8,
        title = "سه معنای عقل",
        caption = "هر عقل با کدام جامعه‌شناسی",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۱۰۲ تا ۱۰۳",
        svg = """
<svg viewBox="0 0 340 212">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">عقل (معنای عام)</text>
  <line x1="330" y1="38" x2="330" y2="188" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">عقل ابزاری</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">تجربی؛ پدیده‌های محسوس؛ تبیینی:</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">پیش‌بینی و کنترل</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">عقل تفسیری</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">فهم کنش، گفتار و متن؛ تفاهم؛</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">معنابخشی</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">عقل انتقادی</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">داوری دربارهٔ مناسبات؛ عدالت و</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">آزادی؛ اصلاح رابطهٔ ظالمانه</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102;154" dur="6s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f19() = LessonFigure(
        id = "soc3-l10-revolutions",
        lessonId = "soc3-10",
        afterStep = 4,
        title = "دو انقلاب در یک قرن",
        caption = "دو ویژگی جامعهٔ مطلوب و نهادهای هر کدام",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۱۰۸ تا ۱۱۰",
        svg = """
<svg viewBox="0 0 340 210">
  <rect x="180" y="6" width="154" height="34" rx="8" fill="accent"/>
  <text x="257" y="21" font-size="11" font-weight="bold" fill="on-accent" text-anchor="middle">مشروطه</text>
  <text x="257" y="34" font-size="9" fill="on-accent" text-anchor="middle">میرزای نائینی، آغاز قرن ۲۰</text>
  <rect x="6" y="6" width="166" height="34" rx="8" fill="accent"/>
  <text x="89" y="21" font-size="11" font-weight="bold" fill="on-accent" text-anchor="middle">انقلاب اسلامی</text>
  <text x="89" y="34" font-size="9" fill="on-accent" text-anchor="middle">امام خمینی، پایان قرن ۲۰</text>
  <text x="170" y="62" font-size="10.5" font-weight="bold" fill="ink" text-anchor="middle">شرط ۱: ساختار و قانون عادلانه با مشارکت مردم</text>
  <rect x="180" y="70" width="154" height="40" rx="8" fill="good" fill-opacity="0.2" stroke="good"/>
  <text x="257" y="94" font-size="10.5" fill="ink" text-anchor="middle">✓ مجلس شورا</text>
  <rect x="6" y="70" width="166" height="40" rx="8" fill="good" fill-opacity="0.2" stroke="good"/>
  <text x="89" y="94" font-size="10.5" fill="ink" text-anchor="middle">✓ مجلس شورای اسلامی</text>
  <text x="170" y="132" font-size="10.5" font-weight="bold" fill="ink" text-anchor="middle">شرط ۲: حاکمان عالم و عادل</text>
  <rect x="180" y="140" width="154" height="40" rx="8" fill="bad" fill-opacity="0.15" stroke="bad"/>
  <text x="257" y="164" font-size="10.5" fill="ink" text-anchor="middle">✗ در آن شرایط ممکن نبود</text>
  <rect x="6" y="140" width="166" height="40" rx="8" fill="good" fill-opacity="0.2" stroke="good"/>
  <text x="89" y="164" font-size="10.5" fill="ink" text-anchor="middle">✓ مجلس خبرگان</text>
  <rect x="6" y="140" width="166" height="40" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="opacity" values="0;1;0" dur="2.5s" repeatCount="indefinite"/></rect>
  <text x="170" y="200" font-size="9.5" fill="muted" text-anchor="middle">مشروطه = «بهترین نظام ممکن»؛ جمهوری اسلامی = هر دو شرط</text>
</svg>
""".trimIndent()
    )

    private fun f20() = LessonFigure(
        id = "soc3-l10-reason",
        lessonId = "soc3-10",
        afterStep = 6,
        title = "عقل در معنای خاص",
        caption = "عقل نظری و عملی و اعتباریات",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۱۱۱ و ۱۱۳ تا ۱۱۴",
        svg = """
<svg viewBox="0 0 340 212">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">عقل در معنای خاص</text>
  <line x1="330" y1="38" x2="330" y2="188" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">عقل نظری</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">واقعیت مستقل از اراده؛ فلسفه،</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">ریاضی، طبیعیات؛ علیت، جاذبه</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">عقل عملی</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">ارزش‌ها و آرمان‌ها؛ علوم انسانی</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">و اجتماعی؛ عدالت خوب، ظلم بد</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اعتباریات</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">ساختهٔ عقل عملی؛ خانواده،</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">قانون، جامعه؛ پیامد غیرارادی</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102;154" dur="6s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f21() = LessonFigure(
        id = "soc3-l10-functions",
        lessonId = "soc3-10",
        afterStep = 6,
        title = "پنج کارکرد علوم اجتماعی جهان اسلام",
        caption = "از توصیف تا راه برون‌رفت",
        source = "طراحی آموزشی بر اساس جامعه‌شناسی ۳ چاپ ۱۴۰۵، ص ۱۱۳",
        svg = """
<svg viewBox="0 0 340 216">
  <line x1="292" y1="14" x2="292" y2="204" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="204" stroke="accent" stroke-width="4" stroke-dasharray="216" stroke-dashoffset="216"><animate attributeName="stroke-dashoffset" values="216;0" dur="5s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">فهم، تفسیر و توصیف</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۲</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">تبیین پدیده‌ها</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۳</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">داوری دربارهٔ ارزش‌ها و هنجارها</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۴</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">سخن از جامعهٔ آرمانی</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="306" y="186" font-size="10" font-weight="bold" fill="accent">۵</text>
  <text x="280" y="187" font-size="12" fill="ink" text-anchor="end">راه برون‌رفت به جامعهٔ مطلوب</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144;182" dur="10s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )
}
