package com.example.data.figures

/** شکل‌های v7 برای «جغرافیا — پایه از صفر مطلق (پیش از جغرافیای ایران دهم)» (طراحی آموزشی برنامه؛ ارجاع صفحه در source). تولیدشده با tools/social1406/gen.py */
object GeographyZero1406Figures : LessonFigureSet {
    override val figures: List<LessonFigure> by lazy { listOf(f0(), f1(), f2(), f3(), f4()) }

    private fun f0() = LessonFigure(
        id = "geo0-l1-compass",
        lessonId = "geo0-01",
        afterStep = 4,
        title = "جهت‌ها",
        caption = "چهار جهت اصلی و چهار جهت فرعی",
        source = "طراحی آموزشی برنامه",
        svg = """
<svg viewBox="0 0 340 220">
  <circle cx="170" cy="110" r="80" fill="soft" stroke="accent" stroke-width="2"/>
  <line x1="170" y1="30" x2="170" y2="190" stroke="muted" stroke-width="1.5"/>
  <line x1="90" y1="110" x2="250" y2="110" stroke="muted" stroke-width="1.5"/>
  <polygon points="170,38 162,110 178,110" fill="warn"><animateTransform attributeName="transform" type="rotate" values="0 170 110;360 170 110;360 170 110" dur="6s" repeatCount="indefinite"/></polygon>
  <text x="170" y="22" font-size="13" font-weight="bold" fill="ink" text-anchor="middle">شمال</text>
  <text x="170" y="210" font-size="13" font-weight="bold" fill="ink" text-anchor="middle">جنوب</text>
  <text x="290" y="114" font-size="13" font-weight="bold" fill="ink" text-anchor="middle">شرق (خاور)</text>
  <text x="50" y="114" font-size="13" font-weight="bold" fill="ink" text-anchor="middle">غرب (باختر)</text>
  <text x="250" y="45" font-size="10" fill="muted" text-anchor="middle">شمال‌شرق</text>
  <text x="90" y="45" font-size="10" fill="muted" text-anchor="middle">شمال‌غرب</text>
  <text x="250" y="182" font-size="10" fill="muted" text-anchor="middle">جنوب‌شرق</text>
  <text x="90" y="182" font-size="10" fill="muted" text-anchor="middle">جنوب‌غرب</text>
</svg>
""".trimIndent()
    )

    private fun f1() = LessonFigure(
        id = "geo0-l2-scale",
        lessonId = "geo0-02",
        afterStep = 3,
        title = "مقیاس ۱:۱۰۰٬۰۰۰",
        caption = "هر سانتی‌متر روی نقشه یک کیلومتر واقعی است",
        source = "طراحی آموزشی برنامه",
        svg = """
<svg viewBox="0 0 340 120">
  <text x="330" y="22" font-size="12" font-weight="bold" fill="ink" text-anchor="end">روی نقشه: ۷ سانتی‌متر</text>
  <line x1="30" y1="45" x2="310" y2="45" stroke="muted" stroke-width="2"/>
  <line x1="310" y1="45" x2="310" y2="45" stroke="accent" stroke-width="8" stroke-linecap="round"><animate attributeName="x2" values="310;30" dur="3.5s" fill="freeze"/></line>
  <circle cx="310" cy="45" r="7" fill="warn"/><circle cx="30" cy="45" r="7" fill="warn"/>
  <text x="310" y="72" font-size="11" fill="ink" text-anchor="middle">شهر الف</text>
  <text x="30" y="72" font-size="11" fill="ink" text-anchor="middle">شهر ب</text>
  <text x="170" y="100" font-size="12" font-weight="bold" fill="accent" text-anchor="middle">۷ × ۱۰۰٬۰۰۰ سانتی‌متر = ۷ کیلومتر</text>
</svg>
""".trimIndent()
    )

    private fun f2() = LessonFigure(
        id = "geo0-l3-globe",
        lessonId = "geo0-03",
        afterStep = 3,
        title = "مدار و نصف‌النهار",
        caption = "استوا و گرینویچ دو خط مبنا هستند",
        source = "طراحی آموزشی برنامه",
        svg = """
<svg viewBox="0 0 340 230">
  <circle cx="170" cy="115" r="95" fill="soft" stroke="accent" stroke-width="2"/>
  <ellipse cx="170" cy="115" rx="95" ry="14" fill="none" stroke="warn" stroke-width="3"/>
  <ellipse cx="170" cy="75" rx="85" ry="12" fill="none" stroke="muted" stroke-width="1.2"/>
  <ellipse cx="170" cy="155" rx="85" ry="12" fill="none" stroke="muted" stroke-width="1.2"/>
  <ellipse cx="170" cy="115" rx="14" ry="95" fill="none" stroke="accent" stroke-width="3"/>
  <ellipse cx="170" cy="115" rx="55" ry="95" fill="none" stroke="muted" stroke-width="1.2"><animate attributeName="rx" values="10;95;10" dur="5s" repeatCount="indefinite"/></ellipse>
  <text x="270" y="119" font-size="11" font-weight="bold" fill="warn">استوا ۰°</text>
  <text x="176" y="14" font-size="11" font-weight="bold" fill="accent">گرینویچ ۰°</text>
  <text x="262" y="79" font-size="10" fill="muted">مدار</text>
  <text x="6" y="60" font-size="10" fill="muted">نصف‌النهار</text>
  <text x="170" y="226" font-size="10" fill="ink" text-anchor="middle">عرض: بالا/پایین از استوا • طول: شرق/غرب گرینویچ</text>
</svg>
""".trimIndent()
    )

    private fun f3() = LessonFigure(
        id = "geo0-l4-mountain",
        lessonId = "geo0-04",
        afterStep = 3,
        title = "کوه و باران",
        caption = "دامنهٔ رو به باد پرباران، پشت کوه خشک",
        source = "طراحی آموزشی برنامه",
        svg = """
<svg viewBox="0 0 340 200">
  <polygon points="60,180 170,40 280,180" fill="soft" stroke="accent" stroke-width="2"/>
  <text x="300" y="196" font-size="10" fill="ink" text-anchor="end">دریای خزر ← رو به باد (پرباران)</text>
  <text x="40" y="196" font-size="10" fill="ink">پشت کوه (خشک‌تر)</text>
  <g><circle cx="320" cy="70" r="16" fill="muted" fill-opacity="0.6"/><animateTransform attributeName="transform" type="translate" values="0 0;-90 -10;-150 -20" dur="4s" repeatCount="indefinite"/></g>
  <line x1="240" y1="100" x2="236" y2="115" stroke="accent" stroke-width="2"><animate attributeName="opacity" values="0;1;0" dur="1s" repeatCount="indefinite"/></line>
  <line x1="225" y1="95" x2="221" y2="110" stroke="accent" stroke-width="2"><animate attributeName="opacity" values="1;0;1" dur="1s" repeatCount="indefinite"/></line>
  <text x="170" y="30" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">البرز</text>
</svg>
""".trimIndent()
    )

    private fun f4() = LessonFigure(
        id = "geo0-l5-sectors",
        lessonId = "geo0-05",
        afterStep = 4,
        title = "سه بخش اقتصاد",
        caption = "نمونهٔ کارها در هر بخش",
        source = "طراحی آموزشی برنامه",
        svg = """
<svg viewBox="0 0 340 202">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">اقتصاد</text>
  <line x1="330" y1="38" x2="330" y2="178" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">کشاورزی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">زراعت؛ دامداری؛ باغداری؛ شیلات</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="118.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">صنعت</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">کارخانه؛ فولاد؛ خودرو؛ پتروشیمی</text>
  <line x1="330" y1="160" x2="322" y2="160" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="144" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="170.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">خدمات</text>
  <text x="206" y="159" font-size="10" fill="ink" text-anchor="end">آموزش؛ درمان؛ بانک؛ حمل‌ونقل؛</text>
  <text x="206" y="174" font-size="10" fill="ink" text-anchor="end">فروشگاه</text>
</svg>
""".trimIndent()
    )
}
