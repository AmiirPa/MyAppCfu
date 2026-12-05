package com.example.data.figures

/** شکل‌های v7 برای «جغرافیا ۳ (کاربردی، پایه دوازدهم انسانی، چاپ ۱۴۰۵)» (طراحی آموزشی برنامه؛ ارجاع صفحه در source). تولیدشده با tools/social1406/gen.py */
object Geography3Ketab1406Figures : LessonFigureSet {
    override val figures: List<LessonFigure> by lazy { listOf(f0(), f1(), f2(), f3(), f4(), f5(), f6(), f7(), f8(), f9(), f10(), f11(), f12(), f13(), f14(), f15(), f16(), f17(), f18(), f19(), f20(), f21(), f22()) }

    private fun f0() = LessonFigure(
        id = "geo3-l1-pyramid",
        lessonId = "geo3-01",
        afterStep = 4,
        title = "سلسله‌مراتب سکونتگاه‌ها",
        caption = "هرم کتاب برای اروپا (جمعیت هر طبقه)",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۷",
        svg = """
<svg viewBox="0 0 340 240">
  <polygon points="115,10 5,214 225,214" fill="soft" stroke="accent" stroke-width="2"/>
  <line x1="97" y1="44" x2="133" y2="44" stroke="accent"/>
  <text x="115" y="32" font-size="8.5" font-weight="bold" fill="ink" text-anchor="middle">پایتخت</text>
  <text x="336" y="32" font-size="10" fill="accent" text-anchor="end">بیش از ۲ میلیون</text>
  <line x1="123" y1="28" x2="248" y2="28" stroke="muted" stroke-dasharray="2 2"/>
  <line x1="78" y1="78" x2="152" y2="78" stroke="accent"/>
  <text x="115" y="66" font-size="10" font-weight="bold" fill="ink" text-anchor="middle">شهر منطقه‌ای</text>
  <text x="336" y="66" font-size="10" fill="accent" text-anchor="end">۱۵۰ تا ۵۰۰ هزار</text>
  <line x1="142" y1="62" x2="248" y2="62" stroke="muted" stroke-dasharray="2 2"/>
  <line x1="60" y1="112" x2="170" y2="112" stroke="accent"/>
  <text x="115" y="100" font-size="10" font-weight="bold" fill="ink" text-anchor="middle">شهر متوسط</text>
  <text x="336" y="100" font-size="10" fill="accent" text-anchor="end">۲۵ تا ۱۵۰ هزار</text>
  <line x1="160" y1="96" x2="248" y2="96" stroke="muted" stroke-dasharray="2 2"/>
  <line x1="42" y1="146" x2="188" y2="146" stroke="accent"/>
  <text x="115" y="134" font-size="10" font-weight="bold" fill="ink" text-anchor="middle">شهر کوچک</text>
  <text x="336" y="134" font-size="10" fill="accent" text-anchor="end">۲۵۰۰ تا ۲۵ هزار</text>
  <line x1="178" y1="130" x2="248" y2="130" stroke="muted" stroke-dasharray="2 2"/>
  <line x1="23" y1="180" x2="207" y2="180" stroke="accent"/>
  <text x="115" y="168" font-size="10" font-weight="bold" fill="ink" text-anchor="middle">روستا</text>
  <text x="336" y="168" font-size="10" fill="accent" text-anchor="end">۱۰۰ تا ۲۵۰۰</text>
  <line x1="197" y1="164" x2="248" y2="164" stroke="muted" stroke-dasharray="2 2"/>
  <text x="115" y="202" font-size="10" font-weight="bold" fill="ink" text-anchor="middle">هاملت</text>
  <text x="336" y="202" font-size="10" fill="accent" text-anchor="end">۱۰ تا ۱۰۰</text>
  <line x1="215" y1="198" x2="248" y2="198" stroke="muted" stroke-dasharray="2 2"/>
  <text x="336" y="234" font-size="9" fill="muted" text-anchor="end">بالاتر: جمعیت و خدمات بیشتر، تعداد کمتر</text>
  <rect x="5" y="180" width="220" height="34" fill="warn" fill-opacity="0.25"><animate attributeName="y" values="180;146;112;78;44;180" dur="6s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f1() = LessonFigure(
        id = "geo3-l1-urban",
        lessonId = "geo3-01",
        afterStep = 6,
        title = "درصد جمعیت شهری جهان",
        caption = "سه عدد کلیدی متن کتاب؛ ۲۰۵۰ پیش‌بینی است",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۱۰",
        svg = """
<svg viewBox="0 0 340 122">
  <text x="334" y="29" font-size="11" fill="ink" text-anchor="end">۱۹۵۰</text>
  <rect x="143.6" y="16" width="86.4" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;143.6" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;86.4" dur="1.6s" fill="freeze"/></rect>
  <text x="139.6" y="29" font-size="10" font-weight="bold" fill="ink" text-anchor="end">٪۳۰</text>
  <text x="334" y="63" font-size="11" fill="ink" text-anchor="end">۲۰۲۳</text>
  <rect x="65.9" y="50" width="164.1" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;65.9" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;164.1" dur="1.6s" fill="freeze"/></rect>
  <text x="61.900000000000006" y="63" font-size="10" font-weight="bold" fill="ink" text-anchor="end">٪۵۷</text>
  <text x="334" y="97" font-size="11" fill="ink" text-anchor="end">۲۰۵۰ *</text>
  <rect x="40.0" y="84" width="190.0" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;40.0" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;190.0" dur="1.6s" fill="freeze"/></rect>
  <text x="36.0" y="97" font-size="10" font-weight="bold" fill="ink" text-anchor="end">٪۶۶</text>
</svg>
""".trimIndent()
    )

    private fun f2() = LessonFigure(
        id = "geo3-l1-iran",
        lessonId = "geo3-01",
        afterStep = 10,
        title = "افزایش تعداد شهرهای ایران",
        caption = "جدول کتاب در ۶۰ سال اخیر",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۱۹",
        svg = """
<svg viewBox="0 0 340 258">
  <text x="334" y="29" font-size="11" fill="ink" text-anchor="end">۱۳۳۵</text>
  <rect x="199.3" y="16" width="30.7" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;199.3" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;30.7" dur="1.6s" fill="freeze"/></rect>
  <text x="195.3" y="29" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۲۰۱</text>
  <text x="334" y="63" font-size="11" fill="ink" text-anchor="end">۱۳۴۵</text>
  <rect x="188.6" y="50" width="41.4" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;188.6" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;41.4" dur="1.6s" fill="freeze"/></rect>
  <text x="184.6" y="63" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۲۷۱</text>
  <text x="334" y="97" font-size="11" fill="ink" text-anchor="end">۱۳۵۵</text>
  <rect x="173.1" y="84" width="56.9" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;173.1" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;56.9" dur="1.6s" fill="freeze"/></rect>
  <text x="169.1" y="97" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۳۷۳</text>
  <text x="334" y="131" font-size="11" fill="ink" text-anchor="end">۱۳۶۵</text>
  <rect x="154.3" y="118" width="75.7" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;154.3" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;75.7" dur="1.6s" fill="freeze"/></rect>
  <text x="150.3" y="131" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۴۹۶</text>
  <text x="334" y="165" font-size="11" fill="ink" text-anchor="end">۱۳۷۵</text>
  <rect x="136.6" y="152" width="93.4" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;136.6" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;93.4" dur="1.6s" fill="freeze"/></rect>
  <text x="132.6" y="165" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۶۱۲</text>
  <text x="334" y="199" font-size="11" fill="ink" text-anchor="end">۱۳۸۵</text>
  <rect x="75.6" y="186" width="154.4" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;75.6" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;154.4" dur="1.6s" fill="freeze"/></rect>
  <text x="71.6" y="199" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱۰۱۲</text>
  <text x="334" y="233" font-size="11" fill="ink" text-anchor="end">۱۳۹۵</text>
  <rect x="40.0" y="220" width="190.0" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;40.0" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;190.0" dur="1.6s" fill="freeze"/></rect>
  <text x="36.0" y="233" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱۲۴۵</text>
</svg>
""".trimIndent()
    )

    private fun f3() = LessonFigure(
        id = "geo3-l1-chain",
        lessonId = "geo3-01",
        afterStep = 9,
        title = "از مادرشهر تا مگالاپلیس",
        caption = "مراحل گسترش شهر در متن درس",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۱۲ تا ۱۵",
        svg = """
<svg viewBox="0 0 340 178">
  <line x1="292" y1="14" x2="292" y2="166" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="166" stroke="accent" stroke-width="4" stroke-dasharray="178" stroke-dashoffset="178"><animate attributeName="stroke-dashoffset" values="178;0" dur="4s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">مادرشهر (متروپل)</text>
  <text x="280" y="49" font-size="9.5" fill="muted" text-anchor="end">بزرگ‌ترین شهر ناحیه یا کشور</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۲</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">حومه‌ها</text>
  <text x="280" y="87" font-size="9.5" fill="muted" text-anchor="end">خوابگاهی، صنعتی، فقیرنشین، مرفه‌نشین</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۳</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">منطقهٔ مادرشهری</text>
  <text x="280" y="125" font-size="9.5" fill="muted" text-anchor="end">شهرها و شهرک‌های اقماری</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۴</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">مگالاپلیس</text>
  <text x="280" y="163" font-size="9.5" fill="muted" text-anchor="end">زنجیرهٔ مادرشهرها؛ بوستون تا واشنگتن</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144" dur="8s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f4() = LessonFigure(
        id = "geo3-l2-needs",
        lessonId = "geo3-02",
        afterStep = 2,
        title = "هفت نیاز و مسئلهٔ شهرهای امروز",
        caption = "ترتیب عنوان‌های کتاب",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۲۱ تا ۲۷",
        svg = """
<svg viewBox="0 0 340 292">
  <line x1="292" y1="14" x2="292" y2="280" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="280" stroke="accent" stroke-width="4" stroke-dasharray="292" stroke-dashoffset="292"><animate attributeName="stroke-dashoffset" values="292;0" dur="7s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">تجهیزات و خدمات عمومی</text>
  <text x="280" y="49" font-size="9.5" fill="muted" text-anchor="end">نابرابری فضایی</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۲</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">مسکن</text>
  <text x="280" y="87" font-size="9.5" fill="muted" text-anchor="end">حاشیه‌نشینی و زاغه‌نشینی</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۳</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">اشتغال شهری</text>
  <text x="280" y="125" font-size="9.5" fill="muted" text-anchor="end">بخش غیررسمی؛ کودکان کار</text>
  <circle cx="292" cy="144" r="7" fill="accent"/>
  <text x="306" y="148" font-size="10" font-weight="bold" fill="accent">۴</text>
  <text x="280" y="149" font-size="12" fill="ink" text-anchor="end">امنیت و آسیب‌های اجتماعی</text>
  <text x="280" y="163" font-size="9.5" fill="muted" text-anchor="end">وندالیسم؛ فضاهای جرم‌خیز</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="306" y="186" font-size="10" font-weight="bold" fill="accent">۵</text>
  <text x="280" y="187" font-size="12" fill="ink" text-anchor="end">محیط زیست شهری</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">ووبان فرایبورگ</text>
  <circle cx="292" cy="220" r="7" fill="accent"/>
  <text x="306" y="224" font-size="10" font-weight="bold" fill="accent">۶</text>
  <text x="280" y="225" font-size="12" fill="ink" text-anchor="end">زیباسازی و مبلمان شهری</text>
  <text x="280" y="239" font-size="9.5" fill="muted" text-anchor="end">هویت و دسترسی معلولان</text>
  <circle cx="292" cy="258" r="7" fill="accent"/>
  <text x="306" y="262" font-size="10" font-weight="bold" fill="accent">۷</text>
  <text x="280" y="263" font-size="12" fill="ink" text-anchor="end">هوشمندسازی</text>
  <text x="280" y="277" font-size="9.5" fill="muted" text-anchor="end">ICT و حسگرها</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106;144;182;220;258" dur="14s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f5() = LessonFigure(
        id = "geo3-l2-percapita",
        lessonId = "geo3-02",
        afterStep = 3,
        title = "سرانه",
        caption = "فرمول و مثال کتاب",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۲۹",
        svg = """
<svg viewBox="0 0 340 170">
  <text x="170" y="22" font-size="13" font-weight="bold" fill="accent" text-anchor="middle">سرانه = مساحت کاربری ÷ جمعیت</text>
  <rect x="190" y="40" width="140" height="44" rx="8" fill="good" fill-opacity="0.2" stroke="good"/>
  <text x="260" y="58" font-size="10" fill="ink" text-anchor="middle">فضای سبز</text>
  <text x="260" y="75" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">۱۵۰٬۰۰۰ مترمربع</text>
  <text x="170" y="68" font-size="16" font-weight="bold" fill="ink" text-anchor="middle">÷</text>
  <rect x="10" y="40" width="140" height="44" rx="8" fill="soft" stroke="accent"/>
  <text x="80" y="58" font-size="10" fill="ink" text-anchor="middle">جمعیت</text>
  <text x="80" y="75" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">۲۵٬۰۰۰ نفر</text>
  <rect x="75" y="98" width="190" height="30" rx="8" fill="accent"/>
  <text x="170" y="118" font-size="12" font-weight="bold" fill="on-accent" text-anchor="middle">۶ مترمربع برای هر نفر</text>
  <rect x="75" y="98" width="190" height="30" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="opacity" values="0;1;0" dur="2s" repeatCount="indefinite"/></rect>
  <text x="170" y="152" font-size="10" fill="muted" text-anchor="middle">استاندارد مثال کتاب ۲۰، سرانهٔ واقعی ۱۳ ← کمبود</text>
</svg>
""".trimIndent()
    )

    private fun f6() = LessonFigure(
        id = "geo3-l2-sustain",
        lessonId = "geo3-02",
        afterStep = 4,
        title = "سه رکن پایداری",
        caption = "شهر پایدار و روستای پایدار",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۲۸ و ۳۱",
        svg = """
<svg viewBox="0 0 340 212">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">پایداری</text>
  <line x1="330" y1="38" x2="330" y2="188" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اقتصادی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">رفع نیاز عادلانه؛ روستا: فعال</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">کردن اقتصاد</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">اجتماعی</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">همراه با فرهنگی؛ خدمات و عدالت؛</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">حفظ منافع نسل آینده</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">محیط زیست</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">کمترین اثر نامطلوب؛ حفظ</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">چشم‌انداز طبیعی</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102;154" dur="6s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f7() = LessonFigure(
        id = "geo3-l2-amayesh",
        lessonId = "geo3-02",
        afterStep = 6,
        title = "سلسله‌مراتب برنامه‌ریزی فضایی ایران",
        caption = "از طرح جامع سرزمین تا طرح هادی روستایی",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۳۷",
        svg = """
<svg viewBox="0 0 340 266">
  <line x1="292" y1="14" x2="292" y2="254" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="254" stroke="accent" stroke-width="4" stroke-dasharray="266" stroke-dashoffset="266"><animate attributeName="stroke-dashoffset" values="266;0" dur="5s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="306" y="42" font-size="10" font-weight="bold" fill="accent">رأس</text>
  <text x="280" y="43" font-size="12" fill="ink" text-anchor="end">طرح جامع سرزمین</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="306" y="90" font-size="10" font-weight="bold" fill="accent">۲</text>
  <text x="280" y="91" font-size="12" fill="ink" text-anchor="end">طرح کالبدی ملی و منطقه‌ای</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">میانی</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">طرح جامع شهرستان و مجموعهٔ شهری</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">پایین</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">طرح جامع و تفصیلی شهرها</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">پایین</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">طرح‌های هادی شهری و روستایی</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230" dur="10s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f8() = LessonFigure(
        id = "geo3-l2-gis",
        lessonId = "geo3-02",
        afterStep = 7,
        title = "لایه‌ها در GIS",
        caption = "هم‌پوشانی لایه‌ها و تولید لایهٔ جدید",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۳۹",
        svg = """
<svg viewBox="0 0 340 200">
  <g>
    <polygon points="90,30 250,30 290,60 130,60" fill="info" fill-opacity="0.35" stroke="info"/>
    <animateTransform attributeName="transform" type="translate" values="0 0;0 40;0 40;0 0" dur="5s" repeatCount="indefinite"/>
  </g>
  <g>
    <polygon points="90,70 250,70 290,100 130,100" fill="warn" fill-opacity="0.35" stroke="warn"/>
    <animateTransform attributeName="transform" type="translate" values="0 0;0 20;0 20;0 0" dur="5s" repeatCount="indefinite"/>
  </g>
  <polygon points="90,110 250,110 290,140 130,140" fill="good" fill-opacity="0.35" stroke="good"/>
  <text x="84" y="50" font-size="10" fill="ink" text-anchor="end">خیابان‌ها</text>
  <text x="84" y="90" font-size="10" fill="ink" text-anchor="end">ساختمان‌ها</text>
  <text x="84" y="130" font-size="10" fill="ink" text-anchor="end">پوشش گیاهی</text>
  <text x="190" y="175" font-size="11" font-weight="bold" fill="accent" text-anchor="middle">هم‌پوشانی ← لایهٔ جدید برای تصمیم‌گیری</text>
  <text x="190" y="192" font-size="9.5" fill="muted" text-anchor="middle">ورودی ← پردازش ← خروجی</text>
</svg>
""".trimIndent()
    )

    private fun f9() = LessonFigure(
        id = "geo3-l3-history",
        lessonId = "geo3-03",
        afterStep = 2,
        title = "سیر تحول حمل‌ونقل",
        caption = "از چارپا تا هواپیمای جت",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۴۲ تا ۴۳",
        svg = """
<svg viewBox="0 0 340 266">
  <line x1="292" y1="14" x2="292" y2="254" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="254" stroke="accent" stroke-width="4" stroke-dasharray="266" stroke-dashoffset="266"><animate attributeName="stroke-dashoffset" values="266;0" dur="5s" fill="freeze"/></line>
  <circle cx="292" cy="38" r="7" fill="accent"/>
  <text x="280" y="30" font-size="10" font-weight="bold" fill="accent" text-anchor="end">باستان</text>
  <text x="280" y="45" font-size="12" fill="ink" text-anchor="end">چارپا و قایق پارویی؛ اختراع چرخ</text>
  <text x="280" y="57" font-size="9.5" fill="muted" text-anchor="end">بیش از ۴۰۰۰ سال پیش</text>
  <circle cx="292" cy="86" r="7" fill="accent"/>
  <text x="280" y="78" font-size="10" font-weight="bold" fill="accent" text-anchor="end">تاریخی</text>
  <text x="280" y="93" font-size="12" fill="ink" text-anchor="end">چاپارخانه، جادهٔ روم، جادهٔ ابریشم</text>
  <text x="280" y="105" font-size="9.5" fill="muted" text-anchor="end">هخامنشیان تا میانه</text>
  <circle cx="292" cy="134" r="7" fill="accent"/>
  <text x="280" y="126" font-size="10" font-weight="bold" fill="accent" text-anchor="end">قرن ۱۹</text>
  <text x="280" y="141" font-size="12" fill="ink" text-anchor="end">موتور بخار و نخستین لوکوموتیو</text>
  <text x="280" y="153" font-size="9.5" fill="muted" text-anchor="end">انگلستان؛ انقلاب صنعتی</text>
  <circle cx="292" cy="182" r="7" fill="accent"/>
  <text x="280" y="174" font-size="10" font-weight="bold" fill="accent" text-anchor="end">قرن ۲۰</text>
  <text x="280" y="189" font-size="12" fill="ink" text-anchor="end">تولید انبوه خودرو</text>
  <text x="280" y="201" font-size="9.5" fill="muted" text-anchor="end">جاده و پمپ بنزین</text>
  <circle cx="292" cy="230" r="7" fill="accent"/>
  <text x="280" y="222" font-size="10" font-weight="bold" fill="accent" text-anchor="end">۱۹۳۹–۴۵</text>
  <text x="280" y="237" font-size="12" fill="ink" text-anchor="end">نخستین هواپیمای جت</text>
  <text x="280" y="249" font-size="9.5" fill="muted" text-anchor="end">آلمان؛ جنگ جهانی دوم</text>
  <circle cx="292" cy="38" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="38;86;134;182;230" dur="10s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f10() = LessonFigure(
        id = "geo3-l3-modes",
        lessonId = "geo3-03",
        afterStep = 4,
        title = "پنج شیوه و مسافت مناسب",
        caption = "نمودار مسافت کتاب",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۴۵",
        svg = """
<svg viewBox="0 0 340 200">
  <line x1="320" y1="170" x2="20" y2="170" stroke="muted" stroke-width="2"/>
  <polygon points="16,170 26,165 26,175" fill="muted"/>
  <text x="320" y="188" font-size="9.5" fill="muted" text-anchor="end">نزدیک</text>
  <text x="20" y="188" font-size="9.5" fill="muted">دور</text>
  <rect x="230" y="20" width="90" height="26" rx="7" fill="warn" fill-opacity="0.3"/>
  <text x="275" y="37" font-size="10.5" fill="ink" text-anchor="middle">جاده‌ای</text>
  <rect x="200" y="52" width="120" height="26" rx="7" fill="info" fill-opacity="0.25"/>
  <text x="260" y="69" font-size="10.5" fill="ink" text-anchor="middle">لوله‌ای (فقط بار)</text>
  <rect x="130" y="84" width="100" height="26" rx="7" fill="accent" fill-opacity="0.3"/>
  <text x="180" y="101" font-size="10.5" fill="ink" text-anchor="middle">ریلی</text>
  <rect x="20" y="116" width="110" height="26" rx="7" fill="good" fill-opacity="0.3"/>
  <text x="75" y="133" font-size="10.5" fill="ink" text-anchor="middle">آبی و هوایی</text>
  <circle cx="320" cy="170" r="7" fill="warn"><animate attributeName="cx" values="320;20" dur="4s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f11() = LessonFigure(
        id = "geo3-l3-rail",
        lessonId = "geo3-03",
        afterStep = 6,
        title = "بیشترین خطوط ریلی جهان",
        caption = "جدول کتاب (هزار کیلومتر، گرد شده)",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۴۹",
        svg = """
<svg viewBox="0 0 340 224">
  <text x="334" y="29" font-size="11" fill="ink" text-anchor="end">آمریکا</text>
  <rect x="40.0" y="16" width="190.0" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;40.0" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;190.0" dur="1.6s" fill="freeze"/></rect>
  <text x="36.0" y="29" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۲۵۰</text>
  <text x="334" y="63" font-size="11" fill="ink" text-anchor="end">روسیه</text>
  <rect x="97.0" y="50" width="133.0" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;97.0" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;133.0" dur="1.6s" fill="freeze"/></rect>
  <text x="93.0" y="63" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱۷۵</text>
  <text x="334" y="97" font-size="11" fill="ink" text-anchor="end">چین</text>
  <rect x="135.8" y="84" width="94.2" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;135.8" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;94.2" dur="1.6s" fill="freeze"/></rect>
  <text x="131.8" y="97" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱۲۴</text>
  <text x="334" y="131" font-size="11" fill="ink" text-anchor="end">هند</text>
  <rect x="178.3" y="118" width="51.7" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;178.3" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;51.7" dur="1.6s" fill="freeze"/></rect>
  <text x="174.3" y="131" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۶۸</text>
  <text x="334" y="165" font-size="11" fill="ink" text-anchor="end">کانادا</text>
  <rect x="195.0" y="152" width="35.0" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;195.0" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;35.0" dur="1.6s" fill="freeze"/></rect>
  <text x="191.0" y="165" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۴۶</text>
  <text x="334" y="199" font-size="11" fill="ink" text-anchor="end">آلمان</text>
  <rect x="197.3" y="186" width="32.7" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;197.3" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;32.7" dur="1.6s" fill="freeze"/></rect>
  <text x="193.3" y="199" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۴۳</text>
</svg>
""".trimIndent()
    )

    private fun f12() = LessonFigure(
        id = "geo3-l3-compare",
        lessonId = "geo3-03",
        afterStep = 9,
        title = "مقایسهٔ شیوه‌ها",
        caption = "مزیت و محدودیت اصلی هر شیوه",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۴۵ تا ۵۸",
        svg = """
<svg viewBox="0 0 340 316">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">پنج شیوهٔ حمل‌ونقل</text>
  <line x1="330" y1="38" x2="330" y2="292" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">جاده‌ای</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">کمتر از ۴۰۰ کیلومتر؛ انعطاف؛</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">سوخت و آلودگی زیاد</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">ریلی</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">یک‌هفتم سوخت؛ امن؛ نیاز به زمین</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">هموار</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">آبی</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">۹۰٪ تجارت جهانی؛ ارزان‌ترین؛</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">کند</text>
  <line x1="330" y1="222" x2="322" y2="222" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="206" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="232.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">هوایی</text>
  <text x="206" y="221" font-size="10" fill="ink" text-anchor="end">سریع‌ترین؛ کالای سبک و</text>
  <text x="206" y="236" font-size="10" fill="ink" text-anchor="end">فاسدشدنی؛ گران</text>
  <line x1="330" y1="274" x2="322" y2="274" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="258" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="284.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">لوله‌ای</text>
  <text x="206" y="273" font-size="10" fill="ink" text-anchor="end">فقط سیالات؛ شبانه‌روزی؛ سرمایهٔ</text>
  <text x="206" y="288" font-size="10" fill="ink" text-anchor="end">زیاد</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102;154;206;258" dur="10s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f13() = LessonFigure(
        id = "geo3-l4-factors",
        lessonId = "geo3-04",
        afterStep = 2,
        title = "هشت عامل مدیریت حمل‌ونقل",
        caption = "ترتیب عوامل کتاب",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۵۹ تا ۶۴",
        svg = """
<svg viewBox="0 0 340 296">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">مدیریت حمل‌ونقل</text>
  <line x1="330" y1="38" x2="330" y2="272" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="71.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">دسترسی</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">مسیر، شبکه، شاخص انحراف</text>
  <line x1="330" y1="108" x2="322" y2="108" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="92" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="113.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">محموله و زمان</text>
  <text x="206" y="107" font-size="10" fill="ink" text-anchor="end">نوع و حجم بار؛ زمان رسیدن</text>
  <line x1="330" y1="150" x2="322" y2="150" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="134" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="160.0" font-size="9.5" font-weight="bold" fill="ink" text-anchor="middle">هزینه و تقاضا</text>
  <text x="206" y="149" font-size="10" fill="ink" text-anchor="end">سرمایه و بازدهی؛ اولویت جمعیت</text>
  <text x="206" y="164" font-size="10" fill="ink" text-anchor="end">زیاد</text>
  <line x1="330" y1="202" x2="322" y2="202" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="186" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="212.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">محیط طبیعی</text>
  <text x="206" y="201" font-size="10" fill="ink" text-anchor="end">آب‌وهوا، ساحل، ناهمواری؛ انرژی</text>
  <text x="206" y="216" font-size="10" fill="ink" text-anchor="end">و آلودگی</text>
  <line x1="330" y1="254" x2="322" y2="254" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="238" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="264.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">ایمنی</text>
  <text x="206" y="253" font-size="10" fill="ink" text-anchor="end">قانون، تجهیزات، پایش، فرهنگ</text>
  <text x="206" y="268" font-size="10" fill="ink" text-anchor="end">ایمنی و بیمه</text>
</svg>
""".trimIndent()
    )

    private fun f14() = LessonFigure(
        id = "geo3-l4-detour",
        lessonId = "geo3-04",
        afterStep = 3,
        title = "شاخص انحراف",
        caption = "مثال کتاب: مسیر ۳ کیلومتر و خط مستقیم ۲ کیلومتر",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۶۰",
        svg = """
<svg viewBox="0 0 340 190">
  <circle cx="300" cy="120" r="8" fill="accent"/>
  <text x="300" y="145" font-size="12" font-weight="bold" fill="ink" text-anchor="middle">A</text>
  <circle cx="40" cy="120" r="8" fill="accent"/>
  <text x="40" y="145" font-size="12" font-weight="bold" fill="ink" text-anchor="middle">B</text>
  <line x1="300" y1="120" x2="40" y2="120" stroke="good" stroke-width="3" stroke-dasharray="6 4"/>
  <text x="170" y="138" font-size="10" fill="good" text-anchor="middle">خط مستقیم: ۲ km</text>
  <path d="M300,120 C260,20 200,30 170,60 C140,90 90,20 40,120" fill="none" stroke="warn" stroke-width="3" stroke-dasharray="420"><animate attributeName="stroke-dashoffset" values="420;0" dur="3s" repeatCount="indefinite"/></path>
  <text x="170" y="30" font-size="10" fill="warn" text-anchor="middle">مسیر قابل احداث: ۳ km (دور زدن کوه)</text>
  <text x="170" y="172" font-size="12" font-weight="bold" fill="accent" text-anchor="middle">(۳ ÷ ۲) × ۱۰۰ = ۱۵۰</text>
</svg>
""".trimIndent()
    )

    private fun f15() = LessonFigure(
        id = "geo3-l4-time",
        lessonId = "geo3-04",
        afterStep = 9,
        title = "اختلاف ساعت و طول جغرافیایی",
        caption = "مثال ۳ کتاب: کابل و مانیل",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۷۴ تا ۷۶",
        svg = """
<svg viewBox="0 0 340 190">
  <line x1="10" y1="90" x2="330" y2="90" stroke="muted" stroke-width="2"/>
  <line x1="250" y1="80" x2="250" y2="100" stroke="ink" stroke-width="2"/>
  <text x="250" y="72" font-size="10.5" font-weight="bold" fill="ink" text-anchor="middle">کابل ۷۰°</text>
  <text x="250" y="118" font-size="10.5" fill="accent" text-anchor="middle">۸:۰۰</text>
  <line x1="80" y1="80" x2="80" y2="100" stroke="ink" stroke-width="2"/>
  <text x="80" y="72" font-size="10.5" font-weight="bold" fill="ink" text-anchor="middle">مانیل ۱۲۰°</text>
  <text x="80" y="118" font-size="10.5" fill="accent" text-anchor="middle">۱۱:۲۰</text>
  <text x="330" y="105" font-size="9" fill="muted" text-anchor="end">غرب</text>
  <text x="10" y="105" font-size="9" fill="muted">شرق</text>
  <circle cx="250" cy="90" r="7" fill="warn"><animate attributeName="cx" values="250;80;80;250" dur="5s" repeatCount="indefinite"/></circle>
  <text x="170" y="150" font-size="11" fill="ink" text-anchor="middle">۵۰° ÷ ۱۵ = ۳ ساعت + ۵° × ۴ دقیقه = ۲۰ دقیقه</text>
  <text x="170" y="172" font-size="11" font-weight="bold" fill="accent" text-anchor="middle">شرقی‌تر = جلوتر: ۸:۰۰ + ۳:۲۰ = ۱۱:۲۰</text>
</svg>
""".trimIndent()
    )

    private fun f16() = LessonFigure(
        id = "geo3-l5-plates",
        lessonId = "geo3-05",
        afterStep = 3,
        title = "سه نوع حرکت صفحات",
        caption = "واگرا، همگرا، امتدادلغز",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۸۳",
        svg = """
<svg viewBox="0 0 340 200">
  <text x="290" y="20" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">واگرا</text>
  <g><rect x="250" y="35" width="38" height="30" fill="soft" stroke="accent"/><animateTransform attributeName="transform" type="translate" values="0 0;-8 0;0 0" dur="3s" repeatCount="indefinite"/></g>
  <g><rect x="292" y="35" width="38" height="30" fill="soft" stroke="accent"/><animateTransform attributeName="transform" type="translate" values="0 0;8 0;0 0" dur="3s" repeatCount="indefinite"/></g>
  <text x="290" y="85" font-size="9.5" fill="muted" text-anchor="middle">دور شدن</text>
  <text x="170" y="20" font-size="11" font-weight="bold" fill="bad" text-anchor="middle">همگرا</text>
  <g><rect x="128" y="35" width="40" height="30" fill="soft" stroke="bad"/><animateTransform attributeName="transform" type="translate" values="0 0;6 0;0 0" dur="3s" repeatCount="indefinite"/></g>
  <g><rect x="172" y="35" width="40" height="30" fill="soft" stroke="bad"/><animateTransform attributeName="transform" type="translate" values="0 0;-6 0;0 0" dur="3s" repeatCount="indefinite"/></g>
  <text x="170" y="85" font-size="9.5" fill="muted" text-anchor="middle">پرخسارت‌تر</text>
  <text x="55" y="20" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">امتدادلغز</text>
  <g><rect x="15" y="35" width="38" height="30" fill="soft" stroke="accent"/><animateTransform attributeName="transform" type="translate" values="0 0;0 -8;0 0" dur="3s" repeatCount="indefinite"/></g>
  <g><rect x="57" y="35" width="38" height="30" fill="soft" stroke="accent"/><animateTransform attributeName="transform" type="translate" values="0 0;0 8;0 0" dur="3s" repeatCount="indefinite"/></g>
  <text x="55" y="85" font-size="9.5" fill="muted" text-anchor="middle">کنار هم</text>
  <line x1="20" y1="120" x2="320" y2="120" stroke="ink" stroke-width="2"/>
  <text x="170" y="114" font-size="9.5" fill="ink" text-anchor="middle">مرکز سطحی</text>
  <circle cx="170" cy="170" r="6" fill="bad"/>
  <text x="200" y="174" font-size="10" fill="bad">کانون (عمقی)</text>
  <circle cx="170" cy="170" r="10" fill="none" stroke="warn" stroke-width="2"><animate attributeName="r" values="8;50" dur="2s" repeatCount="indefinite"/><animate attributeName="opacity" values="1;0" dur="2s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f17() = LessonFigure(
        id = "geo3-l5-quakes",
        lessonId = "geo3-05",
        afterStep = 4,
        title = "زمین‌لرزه‌های پرتلفات ایران",
        caption = "جدول ص ۸۸ کتاب (تلفات، نفر؛ بزرگی‌ها در متن درس)",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۸۸ (بررسی با تصویر صفحه)",
        svg = """
<svg viewBox="0 0 340 224">
  <text x="334" y="29" font-size="11" fill="ink" text-anchor="end">رودبار ۱۳۶۹</text>
  <rect x="40.0" y="16" width="190.0" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;40.0" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;190.0" dur="1.6s" fill="freeze"/></rect>
  <text x="36.0" y="29" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۴۰٬۰۰۰</text>
  <text x="334" y="63" font-size="11" fill="ink" text-anchor="end">بم ۱۳۸۲</text>
  <rect x="82.80000000000001" y="50" width="147.2" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;82.80000000000001" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;147.2" dur="1.6s" fill="freeze"/></rect>
  <text x="78.80000000000001" y="63" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۳۱٬۰۰۰</text>
  <text x="334" y="97" font-size="11" fill="ink" text-anchor="end">طبس ۱۳۵۷</text>
  <rect x="158.8" y="84" width="71.2" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;158.8" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;71.2" dur="1.6s" fill="freeze"/></rect>
  <text x="154.8" y="97" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱۵٬۰۰۰</text>
  <text x="334" y="131" font-size="11" fill="ink" text-anchor="end">بویین‌زهرا ۱۳۴۱</text>
  <rect x="171.9" y="118" width="58.1" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;171.9" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;58.1" dur="1.6s" fill="freeze"/></rect>
  <text x="167.9" y="131" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱۲٬۲۲۵</text>
  <text x="334" y="165" font-size="11" fill="ink" text-anchor="end">دشت بیاض ۱۳۴۷</text>
  <rect x="173.0" y="152" width="57.0" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;173.0" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;57.0" dur="1.6s" fill="freeze"/></rect>
  <text x="169.0" y="165" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۱۲٬۰۰۰</text>
  <text x="334" y="199" font-size="11" fill="ink" text-anchor="end">قیر ۱۳۵۱</text>
  <rect x="206.0" y="186" width="24.0" height="18" rx="4" fill="accent" fill-opacity="0.85"><animate attributeName="x" values="230;206.0" dur="1.6s" fill="freeze"/><animate attributeName="width" values="0;24.0" dur="1.6s" fill="freeze"/></rect>
  <text x="202.0" y="199" font-size="10" font-weight="bold" fill="ink" text-anchor="end">۵٬۰۵۴</text>
</svg>
""".trimIndent()
    )

    private fun f18() = LessonFigure(
        id = "geo3-l5-basin",
        lessonId = "geo3-05",
        afterStep = 6,
        title = "شکل حوضه و سیل‌خیزی",
        caption = "حوضهٔ گرد در برابر کشیده",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۹۰ تا ۹۱",
        svg = """
<svg viewBox="0 0 340 180">
  <circle cx="255" cy="80" r="55" fill="info" fill-opacity="0.15" stroke="info"/>
  <line x1="255" y1="135" x2="255" y2="30" stroke="info" stroke-width="2"/>
  <line x1="255" y1="135" x2="210" y2="50" stroke="info" stroke-width="2"/>
  <line x1="255" y1="135" x2="300" y2="50" stroke="info" stroke-width="2"/>
  <circle cx="255" cy="135" r="6" fill="bad"><animate attributeName="r" values="4;10;4" dur="1.5s" repeatCount="indefinite"/></circle>
  <text x="255" y="160" font-size="11" font-weight="bold" fill="bad" text-anchor="middle">گرد: سیل‌خیزتر</text>
  <ellipse cx="85" cy="80" rx="22" ry="65" fill="info" fill-opacity="0.15" stroke="info"/>
  <line x1="85" y1="145" x2="85" y2="18" stroke="info" stroke-width="2"/>
  <line x1="85" y1="40" x2="70" y2="28" stroke="info"/><line x1="85" y1="70" x2="100" y2="58" stroke="info"/><line x1="85" y1="100" x2="70" y2="88" stroke="info"/>
  <circle cx="85" cy="145" r="5" fill="good"/>
  <text x="85" y="170" font-size="11" font-weight="bold" fill="good" text-anchor="middle">کشیده: کم‌سیل‌خیز</text>
</svg>
""".trimIndent()
    )

    private fun f19() = LessonFigure(
        id = "geo3-l5-types",
        lessonId = "geo3-05",
        afterStep = 2,
        title = "مخاطرات پرتکرار ایران",
        caption = "منشأ و نمونه",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۸۲",
        svg = """
<svg viewBox="0 0 340 254">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">مخاطرات طبیعی ایران</text>
  <line x1="330" y1="38" x2="330" y2="230" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">زمین‌لرزه</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">درون‌زمینی؛ کمربند</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">آلپ‌ـ‌هیمالیا</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">سیل</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">برون‌زمینی؛ بارش تند، حوضهٔ گرد</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">زمین‌لغزش</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">دامنهٔ پرشیب؛ بارش طولانی؛</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">زیربُری</text>
  <line x1="330" y1="222" x2="322" y2="222" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="206" width="108" height="34" rx="8" fill="soft" stroke="accent"/><text x="268" y="227.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">خشک‌سالی</text>
  <text x="206" y="221" font-size="10" fill="ink" text-anchor="end">بارش کمتر از میانگین ۳۰ ساله</text>
</svg>
""".trimIndent()
    )

    private fun f20() = LessonFigure(
        id = "geo3-l6-stages",
        lessonId = "geo3-06",
        afterStep = 2,
        title = "سه مرحلهٔ مدیریت مخاطرات",
        caption = "پیش، حین و پس از وقوع",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۱۰۰ تا ۱۰۳",
        svg = """
<svg viewBox="0 0 340 140">
  <line x1="292" y1="14" x2="292" y2="128" stroke="muted" stroke-width="2"/>
  <line x1="292" y1="14" x2="292" y2="128" stroke="accent" stroke-width="4" stroke-dasharray="140" stroke-dashoffset="140"><animate attributeName="stroke-dashoffset" values="140;0" dur="3s" fill="freeze"/></line>
  <circle cx="292" cy="30" r="7" fill="accent"/>
  <text x="306" y="34" font-size="10" font-weight="bold" fill="accent">۱</text>
  <text x="280" y="35" font-size="12" fill="ink" text-anchor="end">پیش از وقوع</text>
  <text x="280" y="49" font-size="9.5" fill="muted" text-anchor="end">هشدار، مقاوم‌سازی، حریم، آموزش</text>
  <circle cx="292" cy="68" r="7" fill="accent"/>
  <text x="306" y="72" font-size="10" font-weight="bold" fill="accent">۲</text>
  <text x="280" y="73" font-size="12" fill="ink" text-anchor="end">حین وقوع</text>
  <text x="280" y="87" font-size="9.5" fill="muted" text-anchor="end">پناه امن، نواحی مرتفع، خروج از مسیر لغزش</text>
  <circle cx="292" cy="106" r="7" fill="accent"/>
  <text x="306" y="110" font-size="10" font-weight="bold" fill="accent">۳</text>
  <text x="280" y="111" font-size="12" fill="ink" text-anchor="end">پس از وقوع</text>
  <text x="280" y="125" font-size="9.5" fill="muted" text-anchor="end">اسکان موقت، آب سالم، بازسازی، زهکشی</text>
  <circle cx="292" cy="30" r="11" fill="none" stroke="warn" stroke-width="3"><animate attributeName="cy" values="30;68;106" dur="6s" repeatCount="indefinite"/></circle>
</svg>
""".trimIndent()
    )

    private fun f21() = LessonFigure(
        id = "geo3-l6-flood",
        lessonId = "geo3-06",
        afterStep = 5,
        title = "روش‌های مدیریت سیل",
        caption = "سازه‌ای در برابر غیرسازه‌ای",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۱۰۴ تا ۱۰۵",
        svg = """
<svg viewBox="0 0 340 212">
  <rect x="70" y="6" width="200" height="32" rx="10" fill="accent"/><text x="170" y="27" font-size="12.5" font-weight="bold" fill="on-accent" text-anchor="middle">مدیریت پیش از سیل</text>
  <line x1="330" y1="38" x2="330" y2="188" stroke="muted" stroke-width="1.5"/><line x1="170" y1="38" x2="330" y2="38" stroke="muted" stroke-width="1.5"/>
  <line x1="330" y1="66" x2="322" y2="66" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="76.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">سازه‌ای</text>
  <text x="206" y="65" font-size="10" fill="ink" text-anchor="end">اصلاح بستر؛ کانال انحرافی؛</text>
  <text x="206" y="80" font-size="10" fill="ink" text-anchor="end">دیواره؛ سد ذخیره‌ای و تنظیمی</text>
  <line x1="330" y1="118" x2="322" y2="118" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="102" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="128.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">غیرسازه‌ای</text>
  <text x="206" y="117" font-size="10" fill="ink" text-anchor="end">آبخیزداری؛ حریم سیل‌گیر؛ هشدار؛</text>
  <text x="206" y="132" font-size="10" fill="ink" text-anchor="end">پایگاه امداد</text>
  <line x1="330" y1="170" x2="322" y2="170" stroke="muted" stroke-width="1.5"/>
  <rect x="214" y="154" width="108" height="44" rx="8" fill="soft" stroke="accent"/><text x="268" y="180.0" font-size="11" font-weight="bold" fill="ink" text-anchor="middle">حریم</text>
  <text x="206" y="169" font-size="10" fill="ink" text-anchor="end">سیل‌گیر؛ دورهٔ بازگشت صدساله؛</text>
  <text x="206" y="184" font-size="10" fill="ink" text-anchor="end">ممنوعیت ساخت</text>
  <rect x="214" y="50" width="108" height="44" rx="8" fill="none" stroke="warn" stroke-width="3"><animate attributeName="y" values="50;102;154" dur="6s" repeatCount="indefinite"/></rect>
</svg>
""".trimIndent()
    )

    private fun f22() = LessonFigure(
        id = "geo3-l6-rs",
        lessonId = "geo3-06",
        afterStep = 7,
        title = "سنجش از دور",
        caption = "از بازتاب تا تصویر",
        source = "طراحی آموزشی بر اساس جغرافیا ۳ چاپ ۱۴۰۵، ص ۱۱۱ تا ۱۱۳",
        svg = """
<svg viewBox="0 0 340 200">
  <circle cx="310" cy="30" r="18" fill="warn"/>
  <text x="310" y="62" font-size="9.5" fill="ink" text-anchor="middle">خورشید</text>
  <rect x="20" y="20" width="44" height="20" rx="4" fill="accent"/>
  <line x1="10" y1="30" x2="20" y2="30" stroke="accent" stroke-width="3"/><line x1="64" y1="30" x2="74" y2="30" stroke="accent" stroke-width="3"/>
  <text x="42" y="56" font-size="9.5" fill="ink" text-anchor="middle">سنجنده</text>
  <rect x="0" y="160" width="340" height="40" fill="good" fill-opacity="0.25"/>
  <text x="50" y="185" font-size="10" fill="ink" text-anchor="middle">سطح زمین</text>
  <line x1="300" y1="45" x2="170" y2="160" stroke="warn" stroke-width="2"/>
  <line x1="170" y1="160" x2="48" y2="42" stroke="info" stroke-width="2" stroke-dasharray="6 4"><animate attributeName="stroke-dashoffset" values="20;0" dur="1s" repeatCount="indefinite"/></line>
  <text x="170" y="16" font-size="9.5" fill="info" text-anchor="middle">بازتاب: مرئی + فروسرخ، رادار، ماکروویو</text>
  <text x="230" y="185" font-size="9.5" fill="ink" text-anchor="middle">ایستگاه زمینی ← نرم‌افزار ← تصویر</text>
</svg>
""".trimIndent()
    )
}
