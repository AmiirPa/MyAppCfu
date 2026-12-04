package com.example.data.figures

/** شکل‌های v7 برای «جامعه‌شناسی — پایه از صفر مطلق (پیش از جامعه‌شناسی ۱ دهم)» (طراحی آموزشی برنامه؛ ارجاع صفحه در source). تولیدشده با tools/social1406/gen.py */
object SociologyZero1406Figures : LessonFigureSet {
    override val figures: List<LessonFigure> by lazy { listOf(f0(), f1(), f2(), f3(), f4()) }

    private fun f0() = LessonFigure(
        id = "soc0-l1-act",
        lessonId = "soc0-01",
        afterStep = 3,
        title = "چهار ویژگی کنش",
        caption = "از آگاهی تا معنا",
        source = "طراحی آموزشی برنامه؛ هم‌راستا با جامعه‌شناسی ۱ درس ۱",
        svg = """
<svg viewBox="0 0 340 178">
  <line x1="292" y1="14" x2="292" y2="166" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="166" stroke="accent" stroke-width="4" stroke-dasharray="178" stroke-dashoffset="178"><animate attributeName="stroke-dashoffset" values="178;0" dur="4s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">آگاهانه</text>
  <text x="280" y="49" font-size="9.5" fill="muted" text-anchor="end">بدون دانستن انجام نمی‌شود</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۲</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">ارادی</text>
  <text x="280" y="87" font-size="9.5" fill="muted" text-anchor="end">تا نخواهی انجام نمی‌شود</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۳</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">هدف‌دار</text>
  <text x="280" y="125" font-size="9.5" fill="muted" text-anchor="end">برای رسیدن به چیزی است</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۴</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">معنادار</text>
  <text x="280" y="163" font-size="9.5" fill="muted" text-anchor="end">دیگران معنایش را می‌فهمند</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144" dur="8s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f1() = LessonFigure(
        id = "soc0-l2-vn",
        lessonId = "soc0-02",
        afterStep = 3,
        title = "ارزش و هنجار",
        caption = "هدف و روش",
        source = "طراحی آموزشی برنامه؛ جدول جامعه‌شناسی ۱",
        svg = """
<svg viewBox="0 0 340 224">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">ارزش (هدف) ← هنجار (روش)</text>
  <line x1="330" y1="38" x2="330" y2="200" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">نظم</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">وسایل را سر جایشان بگذاریم</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="113.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">ادب</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">سلام کنیم و جواب سلام بدهیم</text>
  <line x1="330" y1="150" x2="322" y2="150" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="134" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="155.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">امنیت</text>
  <text x="206" y="149" font-size="10" fill="ink" text-anchor="end">قانون رانندگی را رعایت کنیم</text>
  <line x1="330" y1="192" x2="322" y2="192" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="176" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="197.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">عدالت</text>
  <text x="206" y="191" font-size="10" fill="ink" text-anchor="end">نوبت را در صف رعایت کنیم</text>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;92;134;176" dur="8s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f2() = LessonFigure(
        id = "soc0-l3-layers",
        lessonId = "soc0-03",
        afterStep = 2,
        title = "لایه‌های فرهنگ",
        caption = "از ریشه (عقاید) تا برگ (نمادها)",
        source = "طراحی آموزشی برنامه",
        svg = """
<svg viewBox="0 0 340 156">
  <text x="334" y="29" font-size="11" fill="ink" text-anchor="end">عقاید (عمیق‌ترین)</text>
  <rect x="40.0" y="16" width="190.0" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;40.0" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;190.0" dur="1.6s" fill="freeze"/></rect>
  <text x="36.0" y="29" font-size="10" font-weight="bold" fill="ink" text-anchor="end">ریشه</text>
  <text x="334" y="63" font-size="11" fill="ink" text-anchor="end">ارزش‌ها</text>
  <rect x="87.5" y="50" width="142.5" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;87.5" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;142.5" dur="1.6s" fill="freeze"/></rect>
  <text x="83.5" y="63" font-size="10" font-weight="bold" fill="ink" text-anchor="end">تنه</text>
  <text x="334" y="97" font-size="11" fill="ink" text-anchor="end">هنجارها</text>
  <rect x="135.0" y="84" width="95.0" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;135.0" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;95.0" dur="1.6s" fill="freeze"/></rect>
  <text x="131.0" y="97" font-size="10" font-weight="bold" fill="ink" text-anchor="end">شاخه</text>
  <text x="334" y="131" font-size="11" fill="ink" text-anchor="end">نمادها (سطحی‌ترین)</text>
  <rect x="182.5" y="118" width="47.5" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;182.5" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;47.5" dur="1.6s" fill="freeze"/></rect>
  <text x="178.5" y="131" font-size="10" font-weight="bold" fill="ink" text-anchor="end">برگ</text>
</svg>
""".trimIndent()
    )

    private fun f3() = LessonFigure(
        id = "soc0-l4-id",
        lessonId = "soc0-04",
        afterStep = 3,
        title = "دو محور هویت",
        caption = "فردی/اجتماعی و انتسابی/اکتسابی",
        source = "طراحی آموزشی برنامه؛ جدول جامعه‌شناسی ۱ درس ۸",
        svg = """
<svg viewBox="0 0 340 224">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">ویژگی‌های هویتی</text>
  <line x1="330" y1="38" x2="330" y2="200" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">فردی و انتسابی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">زمان و مکان تولد</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="113.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">فردی و اکتسابی</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">راستگویی؛ صبر</text>
  <line x1="330" y1="150" x2="322" y2="150" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="134" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="155.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">اجتماعی و انتسابی</text>
  <text x="206" y="149" font-size="10" fill="ink" text-anchor="end">ایرانی بودن از تولد</text>
  <line x1="330" y1="192" x2="322" y2="192" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="176" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="197.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">اجتماعی و اکتسابی</text>
  <text x="206" y="191" font-size="10" fill="ink" text-anchor="end">معلم؛ پزشک؛ دانشجو</text>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;92;134;176" dur="8s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f4() = LessonFigure(
        id = "soc0-l5-three",
        lessonId = "soc0-05",
        afterStep = 3,
        title = "سه رویکرد در یک نگاه",
        caption = "علت، معنا، داوری",
        source = "طراحی آموزشی برنامه",
        svg = """
<svg viewBox="0 0 340 182">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">سه رویکرد علوم اجتماعی</text>
  <line x1="330" y1="38" x2="330" y2="158" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">تبیینی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">چرا؟ علت؛ روش کمّی</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="113.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">تفسیری</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">چه معنایی؟ تفهم؛ روش کیفی</text>
  <line x1="330" y1="150" x2="322" y2="150" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="134" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="155.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">انتقادی</text>
  <text x="206" y="149" font-size="10" fill="ink" text-anchor="end">درست است؟ داوری و اصلاح</text>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;92;134" dur="6s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )
}
