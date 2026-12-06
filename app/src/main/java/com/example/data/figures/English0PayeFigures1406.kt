package com.example.data.figures

/** شکل‌های پایه از صفر مطلق — انگلیسی (پیش از Vision 1): ۹ درس «پایه — تألیفی». */
object English0PayeFigures1406 : LessonFigureSet {
    override val figures: List<LessonFigure> = listOf(
        LessonFigure(
            id = "en0-p1-fig1",
            lessonId = "en1406-00-paye-01-alphabet",
            afterStep = 2,
            title = "صدادارها و بی‌صداها (Vowels & Consonants)",
            caption = "۵ حرف صدادار هستهٔ تلفظ‌اند و ۲۱ حرف دیگر بی‌صدا هستند",
            source = "پایه — تألیفی",
            svg = """<svg viewBox="0 0 340 162">
<rect x="174" y="6" width="160" height="26" rx="8" fill="accent"/>
<text x="254" y="24" font-size="12" font-weight="bold" text-anchor="middle" fill="on-accent">صدادار (5 Vowels)</text>
<rect x="6" y="6" width="160" height="26" rx="8" fill="info"/>
<text x="86" y="24" font-size="12" font-weight="bold" text-anchor="middle" fill="on-accent">بی‌صدا (21 Consonants)</text>
<circle cx="196" cy="54" r="14" fill="soft" stroke="accent" stroke-width="1.5"/>
<circle cx="225" cy="54" r="14" fill="soft" stroke="accent" stroke-width="1.5"/>
<circle cx="254" cy="54" r="14" fill="soft" stroke="accent" stroke-width="1.5"/>
<circle cx="283" cy="54" r="14" fill="soft" stroke="accent" stroke-width="1.5"/>
<circle cx="312" cy="54" r="14" fill="soft" stroke="accent" stroke-width="1.5"/>
<text x="196" y="59" font-size="12" font-weight="bold" text-anchor="middle" fill="accent">A</text>
<text x="225" y="59" font-size="12" font-weight="bold" text-anchor="middle" fill="accent">E</text>
<text x="254" y="59" font-size="12" font-weight="bold" text-anchor="middle" fill="accent">I</text>
<text x="283" y="59" font-size="12" font-weight="bold" text-anchor="middle" fill="accent">O</text>
<text x="312" y="59" font-size="12" font-weight="bold" text-anchor="middle" fill="accent">U</text>
<circle cx="196" cy="54" r="16" fill="none" stroke="warn" stroke-width="2.5">
<animate attributeName="cx" values="196;225;254;283;312;196" dur="5s" repeatCount="indefinite"/>
</circle>
<rect x="174" y="76" width="160" height="32" rx="8" fill="soft"/>
<text x="254" y="96" font-size="10.5" text-anchor="middle" fill="ink">حرف‌های مصوت (+ گاهی y)</text>
<rect x="174" y="114" width="160" height="36" rx="8" fill="soft" stroke="warn" stroke-width="1"/>
<text x="254" y="136" font-size="10.5" font-weight="bold" text-anchor="middle" fill="warn">a / an ← صدای اول کلمه!</text>
<rect x="6" y="38" width="160" height="25" rx="7" fill="soft"/><text x="86" y="55" font-size="11" font-weight="bold" text-anchor="middle" fill="ink">b c d f g h j</text>
<rect x="6" y="68" width="160" height="25" rx="7" fill="soft"/><text x="86" y="85" font-size="11" font-weight="bold" text-anchor="middle" fill="ink">k l m n p q r</text>
<rect x="6" y="98" width="160" height="25" rx="7" fill="soft"/><text x="86" y="115" font-size="11" font-weight="bold" text-anchor="middle" fill="ink">s t v w x y z</text>
<rect x="6" y="128" width="160" height="22" rx="7" fill="soft" stroke="info" stroke-width="1"/>
<text x="86" y="143" font-size="10" text-anchor="middle" fill="info">با کمک صدادار تلفظ می‌شوند</text>
</svg>"""
        ),
        LessonFigure(
            id = "en0-p2-fig1",
            lessonId = "en1406-00-paye-02-phonics",
            afterStep = 3,
            title = "جدول ترکیب‌های دوحرفی معروف (Digraphs)",
            caption = "دو حرف کنار هم یک صدای جدید می‌سازند",
            source = "پایه — تألیفی",
            svg = """<svg viewBox="0 0 340 176">
<text x="170" y="18" font-size="13" font-weight="bold" text-anchor="middle" fill="accent">ترکیب‌های دوحرفی پرکاربرد انگلیسی</text>
<rect x="6" y="28" width="328" height="24" rx="7" fill="soft"/>
<text x="292" y="44" font-size="10.5" font-weight="bold" text-anchor="middle" fill="muted">ترکیب</text>
<text x="206" y="44" font-size="10.5" font-weight="bold" text-anchor="middle" fill="muted">صدا</text>
<text x="122" y="44" font-size="10.5" font-weight="bold" text-anchor="middle" fill="muted">مثال</text>
<text x="44" y="44" font-size="10.5" font-weight="bold" text-anchor="middle" fill="muted">معنا</text>
<rect x="6" y="56" width="328" height="25" rx="7" fill="soft" stroke="accent" stroke-width="0.7"/>
<text x="292" y="73" font-size="12.5" font-weight="bold" text-anchor="middle" fill="accent">sh</text><text x="206" y="73" font-size="11.5" text-anchor="middle" fill="ink">ش</text><text x="122" y="73" font-size="11.5" font-weight="bold" text-anchor="middle" fill="ink">ship / fish</text><text x="44" y="73" font-size="10.5" text-anchor="middle" fill="muted">کشتی</text>
<rect x="6" y="85" width="328" height="25" rx="7" fill="soft" stroke="info" stroke-width="0.7"/>
<text x="292" y="102" font-size="12.5" font-weight="bold" text-anchor="middle" fill="info">ch</text><text x="206" y="102" font-size="11.5" text-anchor="middle" fill="ink">چ</text><text x="122" y="102" font-size="11.5" font-weight="bold" text-anchor="middle" fill="ink">chair / rich</text><text x="44" y="102" font-size="10.5" text-anchor="middle" fill="muted">صندلی</text>
<rect x="6" y="114" width="328" height="25" rx="7" fill="soft" stroke="good" stroke-width="0.7"/>
<text x="292" y="131" font-size="12.5" font-weight="bold" text-anchor="middle" fill="good">th</text><text x="206" y="131" font-size="11.5" text-anchor="middle" fill="ink">ث / ذ</text><text x="122" y="131" font-size="11.5" font-weight="bold" text-anchor="middle" fill="ink">three / this</text><text x="44" y="131" font-size="10.5" text-anchor="middle" fill="muted">سه / این</text>
<rect x="6" y="143" width="328" height="25" rx="7" fill="soft" stroke="warn" stroke-width="0.7"/>
<text x="292" y="160" font-size="12.5" font-weight="bold" text-anchor="middle" fill="warn">ph</text><text x="206" y="160" font-size="11.5" text-anchor="middle" fill="ink">ف</text><text x="122" y="160" font-size="11.5" font-weight="bold" text-anchor="middle" fill="ink">phone / photo</text><text x="44" y="160" font-size="10.5" text-anchor="middle" fill="muted">تلفن</text>
<rect x="6" y="56" width="328" height="25" rx="7" fill="none" stroke="warn" stroke-width="2.2">
<animate attributeName="y" values="56;85;114;143;56" dur="6s" repeatCount="indefinite"/>
</rect>
</svg>"""
        ),
        LessonFigure(
            id = "en0-p3-fig1",
            lessonId = "en1406-00-paye-03-grammar-terms",
            afterStep = 3,
            title = "ترتیب جمله: فارسی (SOV) و انگلیسی (SVO)",
            caption = "در انگلیسی فعل بلافاصله بعد از فاعل می‌نشیند!",
            source = "پایه — تألیفی",
            svg = """<svg viewBox="0 0 340 162">
<rect x="174" y="6" width="160" height="26" rx="8" fill="accent"/>
<text x="254" y="24" font-size="12" font-weight="bold" text-anchor="middle" fill="on-accent">فارسی: فاعل + مفعول + فعل</text>
<rect x="6" y="6" width="160" height="26" rx="8" fill="info"/>
<text x="86" y="24" font-size="12" font-weight="bold" text-anchor="middle" fill="on-accent">English: S + V + O</text>
<rect x="174" y="38" width="160" height="26" rx="7" fill="soft"/><text x="254" y="55" font-size="11.5" text-anchor="middle" fill="ink">۱. من (Subject)</text>
<rect x="6" y="38" width="160" height="26" rx="7" fill="soft"/><text x="86" y="55" font-size="11.5" font-weight="bold" text-anchor="middle" fill="ink">1. I (Subject)</text>
<rect x="174" y="70" width="160" height="26" rx="7" fill="soft"/><text x="254" y="87" font-size="11.5" text-anchor="middle" fill="ink">۲. سیب را (Object)</text>
<rect x="6" y="70" width="160" height="26" rx="7" fill="soft" stroke="good" stroke-width="1.5"/><text x="86" y="87" font-size="11.5" font-weight="bold" text-anchor="middle" fill="good">2. eat (Verb ⚡)</text>
<rect x="174" y="102" width="160" height="26" rx="7" fill="soft" stroke="warn" stroke-width="1.5"/><text x="254" y="119" font-size="11.5" font-weight="bold" text-anchor="middle" fill="warn">۳. می‌خورم (Verb ⚡)</text>
<rect x="6" y="102" width="160" height="26" rx="7" fill="soft"/><text x="86" y="119" font-size="11.5" text-anchor="middle" fill="ink">3. an apple (Object)</text>
<line x1="174" y1="115" x2="166" y2="83" stroke="warn" stroke-width="2" stroke-dasharray="4 3"/>
<rect x="174" y="102" width="160" height="26" rx="7" fill="none" stroke="warn" stroke-width="2.2">
<animate attributeName="x" values="174;6;174" dur="3.6s" repeatCount="indefinite"/>
<animate attributeName="y" values="102;70;102" dur="3.6s" repeatCount="indefinite"/>
</rect>
<text x="170" y="150" font-size="10.5" font-weight="bold" text-anchor="middle" fill="muted">فعل در فارسی آخر خط است (جای ۳)، در انگلیسی وسط (جای ۲)!</text>
</svg>"""
        ),
        LessonFigure(
            id = "en0-p4-fig1",
            lessonId = "en1406-00-paye-04-pronouns-be",
            afterStep = 2,
            title = "جدول کامل to be با هر فاعل",
            caption = "حال (am / is / are) و گذشته (was / were)",
            source = "پایه — تألیفی",
            svg = "<svg viewBox=\"0 0 340 142\"><rect x=\"20\" y=\"8\" width=\"300\" height=\"30\" rx=\"10\" fill=\"accent\"/><text x=\"170\" y=\"28\" font-size=\"12\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"on-accent\">to be = بودن</text><line x1=\"170\" y1=\"38\" x2=\"252\" y2=\"60\" stroke=\"muted\" stroke-width=\"1\"/><line x1=\"170\" y1=\"38\" x2=\"88\" y2=\"60\" stroke=\"muted\" stroke-width=\"1\"/><line x1=\"170\" y1=\"38\" x2=\"252\" y2=\"101\" stroke=\"muted\" stroke-width=\"1\"/><line x1=\"170\" y1=\"38\" x2=\"88\" y2=\"101\" stroke=\"muted\" stroke-width=\"1\"/><g><rect x=\"175\" y=\"60\" width=\"155\" height=\"29\" rx=\"8\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"252\" y=\"78\" font-size=\"11\" text-anchor=\"middle\" fill=\"ink\">I ⟸ am / was</text><animate attributeName=\"opacity\" values=\"0;1\" dur=\"0.6s\" begin=\"0.2s\" fill=\"freeze\"/></g><g><rect x=\"10\" y=\"60\" width=\"155\" height=\"29\" rx=\"8\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"88\" y=\"78\" font-size=\"11\" text-anchor=\"middle\" fill=\"ink\">he, she, it ⟸ is / was</text><animate attributeName=\"opacity\" values=\"0;1\" dur=\"0.6s\" begin=\"0.45s\" fill=\"freeze\"/></g><g><rect x=\"175\" y=\"101\" width=\"155\" height=\"29\" rx=\"8\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"252\" y=\"119\" font-size=\"11\" text-anchor=\"middle\" fill=\"ink\">you ⟸ are / were</text><animate attributeName=\"opacity\" values=\"0;1\" dur=\"0.6s\" begin=\"0.7s\" fill=\"freeze\"/></g><g><rect x=\"10\" y=\"101\" width=\"155\" height=\"29\" rx=\"8\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"88\" y=\"119\" font-size=\"11\" text-anchor=\"middle\" fill=\"ink\">we, they ⟸ are / were</text><animate attributeName=\"opacity\" values=\"0;1\" dur=\"0.6s\" begin=\"0.95s\" fill=\"freeze\"/></g></svg>"
        ),
        LessonFigure(
            id = "en0-p5-fig1",
            lessonId = "en1406-00-paye-05-have-articles-plural",
            afterStep = 2,
            title = "جدول حرف تعریف (a/an/the)، مالکیت (have/has) و جمع",
            caption = "سه قاعدهٔ طلایی اسم در پایه",
            source = "پایه — تألیفی",
            svg = """<svg viewBox="0 0 340 198">
<text x="170" y="18" font-size="12.5" font-weight="bold" text-anchor="middle" fill="accent">حرف تعریف (a/an/the) + have/has + جمع اسم</text>
<rect x="6" y="28" width="328" height="22" rx="6" fill="soft"/>
<text x="278" y="43" font-size="10.5" font-weight="bold" text-anchor="middle" fill="muted">قاعده</text>
<text x="166" y="43" font-size="10.5" font-weight="bold" text-anchor="middle" fill="muted">ساختار</text>
<text x="58" y="43" font-size="10.5" font-weight="bold" text-anchor="middle" fill="muted">مثال</text>
<rect x="6" y="54" width="328" height="25" rx="7" fill="soft" stroke="info" stroke-width="0.6"/>
<text x="278" y="71" font-size="10.5" font-weight="bold" text-anchor="middle" fill="info">نکره بی‌صدا</text><text x="166" y="71" font-size="11" text-anchor="middle" fill="ink">a + consonant</text><text x="58" y="71" font-size="11" text-anchor="middle" fill="ink">a book / a university</text>
<rect x="6" y="83" width="328" height="25" rx="7" fill="soft" stroke="accent" stroke-width="0.6"/>
<text x="278" y="100" font-size="10.5" font-weight="bold" text-anchor="middle" fill="accent">نکره صدادار</text><text x="166" y="100" font-size="11" text-anchor="middle" fill="ink">an + vowel sound</text><text x="58" y="100" font-size="11" text-anchor="middle" fill="ink">an apple / an hour</text>
<rect x="6" y="112" width="328" height="25" rx="7" fill="soft" stroke="good" stroke-width="0.6"/>
<text x="278" y="129" font-size="10.5" font-weight="bold" text-anchor="middle" fill="good">معرفه / مشخص</text><text x="166" y="129" font-size="11" text-anchor="middle" fill="ink">the (شناخته‌شده)</text><text x="58" y="129" font-size="11" text-anchor="middle" fill="ink">the sun / the book</text>
<rect x="6" y="141" width="328" height="25" rx="7" fill="soft" stroke="warn" stroke-width="0.6"/>
<text x="278" y="158" font-size="10.5" font-weight="bold" text-anchor="middle" fill="warn">داشتن</text><text x="166" y="158" font-size="11" text-anchor="middle" fill="ink">I/we/they: have | he/she: has</text><text x="58" y="158" font-size="11" text-anchor="middle" fill="ink">She has two pens.</text>
<rect x="6" y="170" width="328" height="22" rx="6" fill="soft"/>
<text x="170" y="185" font-size="10.5" font-weight="bold" text-anchor="middle" fill="ink">جمع باقاعده: books (-s) | buses (-es) | cities (-ies) | بی‌قاعده: men, children</text>
<rect x="6" y="54" width="328" height="25" rx="7" fill="none" stroke="accent" stroke-width="2">
<animate attributeName="y" values="54;83;112;141;54" dur="6s" repeatCount="indefinite"/>
</rect>
</svg>"""
        ),
        LessonFigure(
            id = "en0-p6-fig1",
            lessonId = "en1406-00-paye-06-simple-present",
            afterStep = 3,
            title = "قیدهای تکرار و حال ساده",
            caption = "از همیشه (۱۰۰٪) تا هرگز (۰٪)",
            source = "پایه — تألیفی",
            svg = "<svg viewBox=\"0 0 340 226\"><g><rect x=\"30\" y=\"8\" width=\"280\" height=\"28\" rx=\"9\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"170\" y=\"26\" font-size=\"11\" text-anchor=\"middle\" fill=\"ink\">always ۱۰۰٪ (همیشه)</text><animate attributeName=\"opacity\" values=\"0;1\" dur=\"0.5s\" begin=\"0.1s\" fill=\"freeze\"/></g><line x1=\"170\" y1=\"37\" x2=\"170\" y2=\"49\" stroke=\"accent\" stroke-width=\"2\"/><polygon points=\"164,47 176,47 170,53\" fill=\"accent\"/><g><rect x=\"30\" y=\"54\" width=\"280\" height=\"28\" rx=\"9\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"170\" y=\"72\" font-size=\"11\" text-anchor=\"middle\" fill=\"ink\">usually (معمولاً)</text><animate attributeName=\"opacity\" values=\"0;1\" dur=\"0.5s\" begin=\"0.44999999999999996s\" fill=\"freeze\"/></g><line x1=\"170\" y1=\"83\" x2=\"170\" y2=\"95\" stroke=\"accent\" stroke-width=\"2\"/><polygon points=\"164,93 176,93 170,99\" fill=\"accent\"/><g><rect x=\"30\" y=\"100\" width=\"280\" height=\"28\" rx=\"9\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"170\" y=\"118\" font-size=\"11\" text-anchor=\"middle\" fill=\"ink\">often (اغلب)</text><animate attributeName=\"opacity\" values=\"0;1\" dur=\"0.5s\" begin=\"0.7999999999999999s\" fill=\"freeze\"/></g><line x1=\"170\" y1=\"129\" x2=\"170\" y2=\"141\" stroke=\"accent\" stroke-width=\"2\"/><polygon points=\"164,139 176,139 170,145\" fill=\"accent\"/><g><rect x=\"30\" y=\"146\" width=\"280\" height=\"28\" rx=\"9\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"170\" y=\"164\" font-size=\"11\" text-anchor=\"middle\" fill=\"ink\">sometimes (گاهی)</text><animate attributeName=\"opacity\" values=\"0;1\" dur=\"0.5s\" begin=\"1.15s\" fill=\"freeze\"/></g><line x1=\"170\" y1=\"175\" x2=\"170\" y2=\"187\" stroke=\"accent\" stroke-width=\"2\"/><polygon points=\"164,185 176,185 170,191\" fill=\"accent\"/><g><rect x=\"30\" y=\"192\" width=\"280\" height=\"28\" rx=\"9\" fill=\"accent\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"170\" y=\"210\" font-size=\"11\" text-anchor=\"middle\" fill=\"on-accent\">never ۰٪ (هرگز)</text><animate attributeName=\"opacity\" values=\"0;1\" dur=\"0.5s\" begin=\"1.5s\" fill=\"freeze\"/></g></svg>"
        ),
        LessonFigure(
            id = "en0-p7-fig1",
            lessonId = "en1406-00-paye-07-simple-past",
            afterStep = 3,
            title = "جدول گذشته ساده (Simple Past): باقاعده و بی‌قاعده",
            caption = "با آمدن did / didn't فعل به شکل ساده (V1) برمی‌گردد!",
            source = "پایه — تألیفی",
            svg = """<svg viewBox="0 0 340 198">
<text x="170" y="18" font-size="12.5" font-weight="bold" text-anchor="middle" fill="info">گذشته ساده (V2) + قانون منفی و سؤالی با did</text>
<rect x="174" y="28" width="160" height="24" rx="7" fill="good"/><text x="254" y="44" font-size="11" font-weight="bold" text-anchor="middle" fill="on-accent">باقاعده (+ed)</text>
<rect x="6" y="28" width="160" height="24" rx="7" fill="accent"/><text x="86" y="44" font-size="11" font-weight="bold" text-anchor="middle" fill="on-accent">بی‌قاعده (تغییر ریشه)</text>
<rect x="174" y="56" width="160" height="22" rx="6" fill="soft"/><text x="254" y="71" font-size="10.5" text-anchor="middle" fill="ink">work → worked</text>
<rect x="6" y="56" width="160" height="22" rx="6" fill="soft"/><text x="86" y="71" font-size="10.5" text-anchor="middle" fill="ink">go → went</text>
<rect x="174" y="82" width="160" height="22" rx="6" fill="soft"/><text x="254" y="97" font-size="10.5" text-anchor="middle" fill="ink">study → studied</text>
<rect x="6" y="82" width="160" height="22" rx="6" fill="soft"/><text x="86" y="97" font-size="10.5" text-anchor="middle" fill="ink">see → saw</text>
<rect x="174" y="108" width="160" height="22" rx="6" fill="soft"/><text x="254" y="123" font-size="10.5" text-anchor="middle" fill="ink">stop → stopped</text>
<rect x="6" y="108" width="160" height="22" rx="6" fill="soft"/><text x="86" y="123" font-size="10.5" text-anchor="middle" fill="ink">write → wrote</text>
<rect x="6" y="138" width="328" height="26" rx="8" fill="soft" stroke="warn" stroke-width="1.2"/>
<text x="170" y="155" font-size="11" font-weight="bold" text-anchor="middle" fill="warn">منفی و سؤال: didn't + V1 | Did + S + V1 ?</text>
<rect x="6" y="168" width="328" height="24" rx="7" fill="soft"/>
<text x="170" y="184" font-size="10.5" text-anchor="middle" fill="ink">She didn't go (نه went!) — Did you see him?</text>
<rect x="6" y="56" width="160" height="22" rx="6" fill="none" stroke="warn" stroke-width="2">
<animate attributeName="y" values="56;82;108;56" dur="4.5s" repeatCount="indefinite"/>
</rect>
</svg>"""
        ),
        LessonFigure(
            id = "en0-p8-fig1",
            lessonId = "en1406-00-paye-08-questions",
            afterStep = 2,
            title = "فرمول سؤال",
            caption = "",
            source = "پایه — تألیفی",
            svg = "<svg viewBox=\"0 0 340 180\"><g><rect x=\"30\" y=\"8\" width=\"280\" height=\"28\" rx=\"9\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"170\" y=\"26\" font-size=\"11\" text-anchor=\"middle\" fill=\"ink\">کلمهٔ پرسشی (Where / What / ...)</text><animate attributeName=\"opacity\" values=\"0;1\" dur=\"0.5s\" begin=\"0.1s\" fill=\"freeze\"/></g><line x1=\"170\" y1=\"37\" x2=\"170\" y2=\"49\" stroke=\"accent\" stroke-width=\"2\"/><polygon points=\"164,47 176,47 170,53\" fill=\"accent\"/><g><rect x=\"30\" y=\"54\" width=\"280\" height=\"28\" rx=\"9\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"170\" y=\"72\" font-size=\"11\" text-anchor=\"middle\" fill=\"ink\">فعل کمکی (do / does / did / is / can ...)</text><animate attributeName=\"opacity\" values=\"0;1\" dur=\"0.5s\" begin=\"0.44999999999999996s\" fill=\"freeze\"/></g><line x1=\"170\" y1=\"83\" x2=\"170\" y2=\"95\" stroke=\"accent\" stroke-width=\"2\"/><polygon points=\"164,93 176,93 170,99\" fill=\"accent\"/><g><rect x=\"30\" y=\"100\" width=\"280\" height=\"28\" rx=\"9\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"170\" y=\"118\" font-size=\"11\" text-anchor=\"middle\" fill=\"ink\">فاعل (you / he / they)</text><animate attributeName=\"opacity\" values=\"0;1\" dur=\"0.5s\" begin=\"0.7999999999999999s\" fill=\"freeze\"/></g><line x1=\"170\" y1=\"129\" x2=\"170\" y2=\"141\" stroke=\"accent\" stroke-width=\"2\"/><polygon points=\"164,139 176,139 170,145\" fill=\"accent\"/><g><rect x=\"30\" y=\"146\" width=\"280\" height=\"28\" rx=\"9\" fill=\"accent\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"170\" y=\"164\" font-size=\"11\" text-anchor=\"middle\" fill=\"on-accent\">بقیهٔ جمله + ؟</text><animate attributeName=\"opacity\" values=\"0;1\" dur=\"0.5s\" begin=\"1.15s\" fill=\"freeze\"/></g></svg>"
        )
    )
}
