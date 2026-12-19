package com.example.ui.zeroacademy.labs

import androidx.compose.runtime.Immutable

/**
 * تب‌های آزمایشگاه شگردها و انیمیشن‌های طلایی (۷ ابزار تعاملی و تصویری)
 */
enum class MasteryLabTab(
    val id: String,
    val shortTitle: String,
    val title: String,
    val subtitle: String
) {
    ARABIC_SIGHA("sigha", "صیغه‌های عربی", "شگرد حفظ ۱۴ صیغه عربی", "تئاتر ۳×۶ متحرک + پخش خودکار + ردیاب ۴گانهٔ «تَـ»"),
    ARABIC_GRAMMAR("ar_grammar", "قواعد عربی", "قواعد عربی با شکل و ترازو", "ماشین ابواب + ترازوی نواسخ + اشعهٔ ایکس جمله"),
    ENGLISH_GRAMMAR("en_grammar", "گرامر زبان", "گرامر زبان روی خط زمان", "خط زمان متحرک + جابه‌جایی معلوم و مجهول"),
    AROOZ_QAFIEH("arooz", "عروض و قافیه", "عروض و قافیه کامل با ضرب", "مترونوم زنده هجاها + جراحی ۹ قانون قافیه"),
    SAMAEE_EYE("samaee", "سماعی و چشمی", "تشخیص سماعی و چشمی", "ماتریس ۳ ثانیه‌ای اول مصراع + تمرین دوحالته"),
    FAST_ECON("econ", "اقتصاد سریع", "محاسبات سریع اقتصاد", "نمودار زنده، ماشین سود/تورم/بیکاری و ترفند بی‌ماشین‌حساب"),
    PHILOSOPHY("philo", "فلسفه و منطق", "فلسفه و منطق با شکل زنده", "نمودار ون متحرک، مربع تقابل، قیاس و استعاره‌های تصویری");

    companion object {
        fun fromId(id: String?): MasteryLabTab = entries.firstOrNull { it.id == id } ?: ARABIC_SIGHA
    }
}

// ==========================================
// 1. ARABIC 14 SIGHAS
// ==========================================

enum class ArabicTense(val label: String, val trick: String) {
    MAZI("ماضی (گذشته)", "نشانه همیشه در آخرِ ریشه می‌چسبد! (فـعـل + پسوند)"),
    MOZARE("مضارع (حال/آینده)", "پیشوند (یَ/تَ/أَ/نَ) در اول + پسوند در آخر!"),
    AMR("امر (دستور)", "فقط از ۶ صیغه مخاطب ساخته می‌شود: «تَـ» را ببر، آخرش را ساکن کن/ن را بینداز!")
}

@Immutable
data class SighaCell(
    val number: Int,
    val personGroup: Int, // 0 = غایب, 1 = مخاطب, 2 = متکلم
    val countLabel: String, // مفرد، مثنی، جمع
    val genderLabel: String, // مذکر، مؤنث، مشترک
    val sighaName: String,
    val pronoun: String,
    val maziPrefix: String,
    val maziRoot: String,
    val maziSuffix: String,
    val mozarePrefix: String,
    val mozareRoot: String,
    val mozareSuffix: String,
    val amrPrefix: String,
    val amrRoot: String,
    val amrSuffix: String,
    val meaningFa: String,
    val memoryHook: String
)

object ArabicSighaLabData {
    val cells: List<SighaCell> = listOf(
        SighaCell(1, 0, "مفرد", "مذکر", "للغائب", "هُوَ", "", "کَتَب", "َ", "یَـ", "کتُب", "ُ", "", "—", "", "او (مرد) نوشت / می‌نویسد", "بی‌هیچ علامت اضافه‌ای؛ ساده مثل آب!"),
        SighaCell(2, 0, "مثنی", "مذکر", "للغائبینِ", "هُما", "", "کَتَب", "ا", "یَـ", "کتُب", "انِ", "", "—", "", "آن دو (مرد) نوشتند", "«ا / انِ» یعنی ۲ نفر (مثل ۲ خط موازی!)"),
        SighaCell(3, 0, "جمع", "مذکر", "للغائبینَ", "هُم", "", "کَتَب", "وا", "یَـ", "کتُب", "ونَ", "", "—", "", "آنها (مردان) نوشتند", "«وا / ونَ» صدای «او» می‌دهد؛ نشانهٔ جمع مردان!"),
        SighaCell(4, 0, "مفرد", "مؤنث", "للغائبة", "هِيَ", "", "کَتَب", "َتْ", "تَـ", "کتُب", "ُ", "", "—", "", "او (زن) نوشت / می‌نویسد", "در ماضی «تْ» آخر، در مضارع «تَـ» اول!"),
        SighaCell(5, 0, "مثنی", "مؤنث", "للغائبتینِ", "هُما", "", "کَتَب", "َتا", "تَـ", "کتُب", "انِ", "", "—", "", "آن دو (زن) نوشتند", "«ت» برای خانم + «ا/انِ» برای ۲ نفر!"),
        SighaCell(6, 0, "جمع", "مؤنث", "للغائبات", "هُنَّ", "", "کَتَب", "ْنَ", "یَـ", "کتُب", "ْنَ", "", "—", "", "آنها (زنان) نوشتند", "قانون آهنین: «ْ + نَ» در آخر همیشه جمع مؤنث است!"),
        SighaCell(7, 1, "مفرد", "مذکر", "للمخاطَب", "أَنتَ", "", "کَتَب", "ْتَ", "تَـ", "کتُب", "ُ", "اُ", "کتُب", "ْ", "تو (مرد) نوشتی / بنویس!", "فتحهٔ «تَ» رو به بالا مثل کلاه پسرانه!"),
        SighaCell(8, 1, "مثنی", "مذکر", "للمخاطَبَینِ", "أَنتُما", "", "کَتَب", "ْتُما", "تَـ", "کتُب", "انِ", "اُ", "کتُب", "ا", "شما دو (مرد) نوشتید", "«تُما» = تو + ما (همیشه مثنی مخاطب!)"),
        SighaCell(9, 1, "جمع", "مذکر", "للمخاطَبینَ", "أَنتُم", "", "کَتَب", "ْتُم", "تَـ", "کتُب", "ونَ", "اُ", "کتُب", "وا", "شما (مردان) نوشتید / بنویسید!", "مخاطب + «م» جمع! در امر «وا» می‌ماند!"),
        SighaCell(10, 1, "مفرد", "مؤنث", "للمخاطَبة", "أَنتِ", "", "کَتَب", "ْتِ", "تَـ", "کتُب", "ینَ", "اُ", "کتُب", "ی", "تو (زن) نوشتی / بنویس!", "کسرهٔ «تِ» و «ی / ینَ» همیشه نشانهٔ یک خانم مخاطب!"),
        SighaCell(11, 1, "مثنی", "مؤنث", "للمخاطَبتینِ", "أَنتُما", "", "کَتَب", "ْتُما", "تَـ", "کتُب", "انِ", "اُ", "کتُب", "ا", "شما دو (زن) نوشتید", "کاملاً هم‌شکل با مثنی مذکر مخاطب!"),
        SighaCell(12, 1, "جمع", "مؤنث", "للمخاطَبات", "أَنتُنَّ", "", "کَتَب", "ْتُنَّ", "تَـ", "کتُب", "ْنَ", "اُ", "کتُب", "ْنَ", "شما (زنان) نوشتید / بنویسید!", "تشدیدِ «نَّ» در ماضی + «ْنَ» ساکن در مضارع و امر!"),
        SighaCell(13, 2, "مفرد", "مشترک", "متکلم وحده", "أَنا", "", "کَتَب", "ْتُ", "أَ", "کتُب", "ُ", "", "—", "", "من نوشتم / می‌نویسم", "هم در «أَنا» هم در «أَکتُبُ»، الف یعنی «خودم»!"),
        SighaCell(14, 2, "مثنی و جمع", "مشترک", "متکلم مع‌الغیر", "نَحنُ", "", "کَتَب", "ْنا", "نَـ", "کتُب", "ُ", "", "—", "", "ما نوشتیم / می‌نویسیم", "هم در «نَحنُ» هم در «نَکتُبُ»، «ن» یعنی «ما»!")
    )

    val taRadarRules: List<Pair<String, String>> = listOf(
        "تَـ + ... + ُ  (مثل تَکتُبُ)" to "۲ احتمال دارد: ۱) مفرد مؤنث غایب (او زن) ۲) مفرد مذکر مخاطب (تو مرد) ⟶ از جمله و ضمیر قبلی تشخیص بده!",
        "تَـ + ... + انِ  (مثل تَکتُبانِ)" to "مثنی! یا «شما دو نفر» (مخاطب) یا «آن دو زن» (غایب). فقط این دو تا!",
        "تَـ + ... + ونَ  (مثل تَکتُبونَ)" to "۱۰۰٪ جمع مذکر مخاطب («شما مردان») — بی‌هیچ شکی!",
        "تَـ + ... + ینَ / ْنَ  (مثل تَکتُبینَ / تَکتُبنَ)" to "«ینَ» = فقط تو (یک خانم) | «ْنَ» = فقط شما (خانم‌ها)!"
    )
}

// ==========================================
// 2. ARABIC GRAMMAR (BABS + NAWAASEKH + X-RAY)
// ==========================================

@Immutable
data class ArabicBabInfo(
    val name: String,
    val formula: String,
    val mazi: String,
    val mozare: String,
    val amr: String,
    val masdar: String,
    val example: String,
    val magicMeaning: String,
    val extraLetters: String
)

@Immutable
data class NawaasekhCase(
    val name: String,
    val badge: String,
    val tiltDegrees: Float, // visual seesaw tilt
    val firstRole: String,
    val firstSign: String,
    val secondRole: String,
    val secondSign: String,
    val exampleAr: String,
    val exampleFa: String,
    val trick: String
)

@Immutable
data class ArabicXRayRule(
    val title: String,
    val formulaBlocks: List<Pair<String, String>>,
    val clue: String,
    val exampleAr: String,
    val exampleFa: String
)

object ArabicGrammarLabData {
    val babs: List<ArabicBabInfo> = listOf(
        ArabicBabInfo("إفعال", "أَفْعَلَ / یُفْعِلُ", "أَکْرَمَ", "یُکْرِمُ", "أَکْرِمْ", "إکرام", "أَرْسَلَ ⟶ فرستاد", "متعدی‌کردن! (رسید ⟶ رساند)", "أَ / إ"),
        ArabicBabInfo("تَفعیل", "فَعَّلَ / یُفَعِّلُ", "عَلَّمَ", "یُعَلِّمُ", "عَلِّمْ", "تَعلیم", "عَلَّمَ ⟶ آموزش داد", "متعدی‌کردن یا تکرار زیاد!", "تشدید وسط (عّ)"),
        ArabicBabInfo("مُفاعَلة", "فاعَلَ / یُفاعِلُ", "جاهَدَ", "یُجاهِدُ", "جاهِدْ", "مُجاهَدة / جِهاد", "ساعَدَ ⟶ کمک کرد", "کار دوطرفه و مشارکتی!", "ا بعد از ف"),
        ArabicBabInfo("اِنفِعال", "اِنْفَعَلَ / یَنْفَعِلُ", "اِنْکَسَرَ", "یَنْکَسِرُ", "اِنْکَسِرْ", "اِنکِسار", "اِنْقَلَبَ ⟶ دگرگون شد", "همیشه لازم است (خودش شکست!)", "اِنْـ"),
        ArabicBabInfo("اِفتِعال", "اِفْتَعَلَ / یَفْتَعِلُ", "اِسْتَمَعَ", "یَسْتَمِعُ", "اِسْتَمِعْ", "اِستِماع", "اِجْتَمَعَ ⟶ گرد آمدند", "تأثیرپذیری / کار دوطرفه / دقت!", "اِ + ت وسط"),
        ArabicBabInfo("تَفَعُّل", "تَفَعَّلَ / یَتَفَعَّلُ", "تَعَلَّمَ", "یَتَعَلَّمُ", "تَعَلَّمْ", "تَعَلُّم", "تَکَلَّمَ ⟶ سخن گفت", "پذیرفتن اثر (متضاد تفعیل: یاد گرفت!)", "تَـ + تشدید وسط"),
        ArabicBabInfo("تَفاعُل", "تَفاعَلَ / یَتَفاعَلُ", "تَعالَمَ", "یَتَفاعَلُ", "تَفاعَلْ", "تَفاعُل", "تَعاوَنَ ⟶ همکاری کردند", "کار چندنفره و باهم (یا وانمود!)", "تَـ + ا وسط"),
        ArabicBabInfo("اِستِفعال", "اِسْتَفْعَلَ / یَسْتَفْعِلُ", "اِسْتَغْفَرَ", "یَسْتَغْفِرُ", "اِسْتَغْفِرْ", "اِستِغفار", "اِسْتَنْصَرَ ⟶ کمک خواست", "درخواست‌کردن! (طالبِ چیزی بودن!)", "اِسْتَـ")
    )

    val nawaasekh: List<NawaasekhCase> = listOf(
        NawaasekhCase(
            name = "مبتدا و خبر (حالت عادی)",
            badge = "ترازو صاف",
            tiltDegrees = 0f,
            firstRole = "مبتدا",
            firstSign = "مرفوع (ـُ / ـٌ / انِ / ونَ)",
            secondRole = "خبر",
            secondSign = "مرفوع (ـُ / ـٌ / انِ / ونَ)",
            exampleAr = "اَلْعِلْمُ نورٌ",
            exampleFa = "دانش نور است.",
            trick = "وقتی هیچ ناسخی نیست، هر دو طرف «مرفوع» هستند و ترازو کاملاً صاف است!"
        ),
        NawaasekhCase(
            name = "کانَ و اخواتها (أَصْبَحَ، صارَ، لَیْسَ)",
            badge = "کفهٔ اول سنگین",
            tiltDegrees = -7f,
            firstRole = "اسمِ کانَ",
            firstSign = "مرفوع می‌ماند (ـُ)",
            secondRole = "خبرِ کانَ",
            secondSign = "منصوب می‌شود! (ـَ / ـاً)",
            exampleAr = "کانَ الْعِلْمُ نوراً",
            exampleFa = "دانش نور بود.",
            trick = "رمز طلایی: «کانَ» یعنی کارگر خوب؛ اولی را نگه می‌دارد (مرفوع)، دومی را می‌زند زمین (منصوب)!"
        ),
        NawaasekhCase(
            name = "إنَّ و حروف مشبهه‌بالفعل (أَنَّ، کَأَنَّ، لٰکِنَّ، لَیْتَ، لَعَلَّ)",
            badge = "کفهٔ دوم سنگین",
            tiltDegrees = 7f,
            firstRole = "اسمِ إنَّ",
            firstSign = "منصوب می‌شود! (ـَ / ـاً)",
            secondRole = "خبرِ إنَّ",
            secondSign = "مرفوع می‌ماند (ـُ / ـٌ)",
            exampleAr = "إِنَّ الْعِلْمَ نورٌ",
            exampleFa = "همانا دانش نور است.",
            trick = "رمز طلایی: «إنَّ» دقیقاً برعکس «کانَ» است! اولی را منصوب می‌کند، دومی را مرفوع نگه می‌دارد!"
        ),
        NawaasekhCase(
            name = "لا نفی جنس (هیچ ... نیست)",
            badge = "نفیِ مطلق",
            tiltDegrees = 9f,
            firstRole = "اسمِ لا (نکره و بی‌ال!)",
            firstSign = "مبنی بر فتح (ـَ بی‌تنوین!)",
            secondRole = "خبرِ لا",
            secondSign = "مرفوع (اغلب محذوف!)",
            exampleAr = "لا إِکْراهَ فِی الدّینِ",
            exampleFa = "هیچ اجباری در دین نیست.",
            trick = "هر وقت «لا + اسم نکرهٔ فتحه‌دار بی‌تنوین (لا رَیْبَ، لا شَکَّ)» دیدی = ترجمه کن «هیچ ... نیست»!"
        )
    )

    val xrayRules: List<ArabicXRayRule> = listOf(
        ArabicXRayRule(
            title = "جمله فعلیه (فعل + فاعل + مفعول)",
            formulaBlocks = listOf("فعل" to "کار", "فاعل" to "مرفوع (ـُ)", "مفعول" to "منصوب (ـَ)"),
            clue = "سؤال از فعل: «چه کسی؟» ⟶ فاعل | «چه چیزی را؟» ⟶ مفعول",
            exampleAr = "کَتَبَ الطّالِبُ الدَّرْسَ",
            exampleFa = "دانش‌آموز درس را نوشت."
        ),
        ArabicXRayRule(
            title = "حال (چگونه انجام شد؟)",
            formulaBlocks = listOf("صاحب‌حال" to "معرفه (ال/اسم)", "حال" to "نکره + منصوب (ـاً)"),
            clue = "اسم منصوب نکره در جواب «چطور / در چه حالی؟» — به شرطی که صاحبش معرفه باشد!",
            exampleAr = "جاءَ الْمُعَلِّمُ مُبْتَسِماً",
            exampleFa = "معلم در حالی که لبخند می‌زد آمد."
        ),
        ArabicXRayRule(
            title = "تمییز (از چه نظر؟ / مقدار؟)",
            formulaBlocks = listOf("مبهم (عدد/مقایسه)" to "أَکثَرُ / عِشرینَ", "تمییز" to "نکره + منصوب (ـاً)"),
            clue = "بعد از عددهای ۱۱ تا ۹۹، وزن/مقدار، یا صفت تفضیلی (أَکبَر، أَحسَن) می‌آید!",
            exampleAr = "أَنَا أَکْثَرُ مِنْکَ مالاً",
            exampleFa = "من از نظر ثروت از تو بیشترم."
        ),
        ArabicXRayRule(
            title = "شرط و جزم (فعل‌خورها!)",
            formulaBlocks = listOf("ادات شرط" to "إِنْ / مَنْ / ما", "فعل شرط" to "مجزوم (ْ / حذف ن)", "جواب شرط" to "مجزوم (ْ / حذف ن)"),
            clue = "ترجمهٔ «إِنْ، مَنْ، ما» شرطی همیشه به مضارع یا گذشتهٔ التزامی (اگر ... کند/بکند) می‌چرخد!",
            exampleAr = "إِنْ تَدْرُسْ تَنْجَحْ",
            exampleFa = "اگر درس بخوانی، موفق می‌شوی."
        ),
        ArabicXRayRule(
            title = "عدد و معدود (شگرد ۱ خطی)",
            formulaBlocks = listOf("۱ و ۲" to "بعد معدود + هم‌جنس", "۳ تا ۱۰" to "برعکس جنس + معدود جمع مجرور", "۱۱ تا ۹۹" to "معدود مفرد منصوب!"),
            clue = "تست‌خیزترین نکته: «ثلاثةُ کُتُبٍ» (جمع مجرور) ولی «عِشرونَ کتاباً» (مفرد منصوب)!",
            exampleAr = "قَرَأْتُ خَمْسَةَ کُتُبٍ",
            exampleFa = "پنج کتاب خواندم."
        )
    )
}

// ==========================================
// 3. ENGLISH GRAMMAR TIMELINE & BUILDER
// ==========================================

enum class TimelineMode {
    SIMPLE_PRESENT,
    PRESENT_CONTINUOUS,
    SIMPLE_PAST,
    PAST_CONTINUOUS,
    PRESENT_PERFECT,
    PAST_PERFECT,
    FUTURE_WILL,
    FUTURE_GOING_TO,
    PASSIVE,
    CONDITIONALS,
    MODALS,
    GERUND_INFINITIVE
}

@Immutable
data class EnglishGrammarTopic(
    val mode: TimelineMode,
    val nameEn: String,
    val nameFa: String,
    val formulaBlocks: List<String>,
    val keywords: String,
    val persianAnalogy: String,
    val exampleEn: String,
    val exampleFa: String,
    val trapTip: String
)

object EnglishGrammarLabData {
    val topics: List<EnglishGrammarTopic> = listOf(
        EnglishGrammarTopic(
            TimelineMode.SIMPLE_PRESENT, "Simple Present", "حال ساده (عادت و قانون)",
            listOf("Subject", "V1 / V1+s (he/she/it)", "Object"),
            "always, usually, often, every day, sometimes",
            "مثل برنامهٔ هفتگی ثابت! هیچ کاری «همین لحظه» نیست؛ تکرار و حقیقت همیشگی است.",
            "She reads a book every night.", "او هر شب کتاب می‌خواند.",
            "برای he/she/it «s» فراموش نشود! در سؤال و منفی با do/does، فعل دوباره ساده می‌شود."
        ),
        EnglishGrammarTopic(
            TimelineMode.PRESENT_CONTINUOUS, "Present Continuous", "حال استمراری (همین الان!)",
            listOf("Subject", "am / is / are", "V-ing"),
            "now, at the moment, right now, Look!, Listen!",
            "مثل عکس گرفتن از وسط کار! فیلم همین لحظه در حال پخش است.",
            "They are studying English now.", "آنها الان دارند انگلیسی می‌خوانند.",
            "افعال حسی و مالکیت مثل know, like, love, want, have معمولاً ing نمی‌گیرند!"
        ),
        EnglishGrammarTopic(
            TimelineMode.SIMPLE_PAST, "Simple Past", "گذشته ساده (تمام‌شده!)",
            listOf("Subject", "V2 (ed / بی‌قاعده)", "Object"),
            "yesterday, ago, last night, in 2020",
            "پروندهٔ کار کاملاً بسته شده و دقیقاً می‌دانیم «کی» اتفاق افتاد!",
            "I visited Shiraz two years ago.", "دو سال پیش شیراز را دیدم.",
            "بعد از did و didn't همیشه شکل سادهٔ فعل (V1) می‌آید نه V2!"
        ),
        EnglishGrammarTopic(
            TimelineMode.PAST_CONTINUOUS, "Past Continuous", "گذشته استمراری (در حال وقوع در گذشته)",
            listOf("Subject", "was / were", "V-ing"),
            "while, as, when + Simple Past",
            "فیلم طولانی در گذشته داشت پخش می‌شد (was/were + ing) که ناگهان یک زنگ/حادثه وسطش پرید (V2)!",
            "While I was walking, it started to rain.", "وقتی داشتم قدم می‌زدم، باران شروع شد.",
            "بعد از while معمولاً استمراری (was/were+ing) و بعد از when معمولاً گذشته ساده (V2) می‌آید."
        ),
        EnglishGrammarTopic(
            TimelineMode.PRESENT_PERFECT, "Present Perfect", "حال کامل (پل گذشته به الان!)",
            listOf("Subject", "have / has", "V3 (p.p.)"),
            "since, for, already, yet, just, ever, never",
            "پلی از گذشته تا همین لحظه! یا کار شروع شده و هنوز ادامه دارد، یا اثرش الان باقی است.",
            "I have lived here since 2021.", "از سال ۲۰۲۱ اینجا زندگی کرده‌ام.",
            "since + نقطهٔ شروع (since 2020) | for + مدت زمان (for 3 years)!"
        ),
        EnglishGrammarTopic(
            TimelineMode.PAST_PERFECT, "Past Perfect", "گذشته کامل (قدیمی‌ترِ دو اتفاق!)",
            listOf("Subject", "had", "V3 (p.p.)"),
            "before, after, by the time, when",
            "دو کار در گذشته انجام شده؛ آنکه «زودتر» اتفاق افتاده had + V3 می‌گیرد، بعدی فقط V2!",
            "When I arrived, the train had left.", "وقتی رسیدم، قطار (قبلاً) رفته بود.",
            "شگرد سریع: بعد از after ⟶ had + V3 | بعد از before ⟶ V2!"
        ),
        EnglishGrammarTopic(
            TimelineMode.FUTURE_WILL, "Future (will)", "آینده با will (تصمیم لحظه‌ای)",
            listOf("Subject", "will", "V1 (ساده)"),
            "tomorrow, next week, I think, probably, soon",
            "همین الان تصمیم گرفتی یا پیش‌بینی می‌کنی! بعد از will هیچ‌وقت to یا ing یا s نگذار!",
            "I think it will rain tomorrow.", "فکر می‌کنم فردا باران ببارد.",
            "در جمله منفی: will not = won't!"
        ),
        EnglishGrammarTopic(
            TimelineMode.FUTURE_GOING_TO, "Be Going To", "آیندهٔ برنامه‌ریزی‌شده",
            listOf("Subject", "am / is / are", "going to + V1"),
            "already planned, clouds in the sky, intend to",
            "از قبل بلیت خریده‌ای یا نشانهٔ قطعی جلوی چشمت است (مثل ابرهای سیاه = باران می‌بارد)!",
            "Look at those clouds! It is going to rain.", "به آن ابرها نگاه کن! قرار است باران ببارد.",
            "فراموش نکن am/is/are را قبل از going to بیاوری!"
        ),
        EnglishGrammarTopic(
            TimelineMode.PASSIVE, "Passive Voice", "مجهول (مفعول می‌شود ستاره!)",
            listOf("Object", "be (تطبیق با زمان)", "V3 (+ by ...)"),
            "by + agent, focus on action/result",
            "معلوم می‌گوید «چه کسی کرد؟»، مجهول می‌گوید «چه اتفاقی برای آن چیز افتاد؟»",
            "The book was written by Hafez.", "این کتاب توسط حافظ نوشته شد.",
            "فرمول بی‌خطا: هر زمانی بود، فقط فعل be را در همان زمان بگذار + همیشه V3!"
        ),
        EnglishGrammarTopic(
            TimelineMode.CONDITIONALS, "Conditionals (0 / 1 / 2)", "جملات شرطی (کلید کنکور!)",
            listOf("If + زمان اول", ",", "نتیجه با زمان دوم"),
            "if, unless (= if not)",
            "۰ = قانون علمی | ۱ = احتمال واقعی آینده | ۲ = رویا و خیال غیرواقعی در حال!",
            "If I had wings, I would fly.", "اگر بال داشتم، پرواز می‌کردم (خیالی!).",
            "کد طلایی: present+present (0) | present+will (1) | past+would (2)!"
        ),
        EnglishGrammarTopic(
            TimelineMode.MODALS, "Modal Verbs", "افعال ناقص (کمکی‌های احساس)",
            listOf("Subject", "can / must / should / may", "V1 (کاملاً ساده)"),
            "ability, obligation, advice, possibility",
            "مودال‌ها مثل لباس‌های مختلف برای فعل‌اند: must (اجبار)، should (نصیحت)، can (توانایی)!",
            "You should sleep early tonight.", "باید امشب زود بخوابی (توصیه).",
            "بعد از تمام مودال‌ها همیشه فعل کاملاً ساده (V1) می‌آید؛ بی‌هیچ to یا s یا ed!"
        ),
        EnglishGrammarTopic(
            TimelineMode.GERUND_INFINITIVE, "Gerund vs Infinitive", "اسم مصدر (ing) یا مصدر با to",
            listOf("Verb 1", "+", "V-ing  یا  to + V1"),
            "enjoy/mind/finish + ing | want/decide/hope + to",
            "بعضی فعل‌ها فقط عاشق ing هستند (enjoy)، بعضی عاشق هدف‌دار بودن با to (want)!",
            "I enjoy reading. / I want to read.", "از خواندن لذت می‌برم / می‌خواهم بخوانم.",
            "بعد از تمام حروف اضافه (in, on, at, for, before, after, of) همیشه V-ing می‌آید!"
        )
    )
}

// ==========================================
// 4. AROOZ & QAFIEH COMPLETE
// ==========================================

@Immutable
data class AroozMeterSample(
    val id: String,
    val name: String,
    val family: String, // همسان، متناوب، دوری
    val afail: String,
    val syllables: List<String>, // displayed syllables
    val pattern: List<Boolean>, // false = کوتاه (U), true = بلند (—)
    val verseText: String,
    val firstFourCode: String,
    val earHook: String,
    val eyeTip: String,
    val isDori: Boolean = false
)

@Immutable
data class QafiehRuleItem(
    val number: Int,
    val title: String,
    val ruleSummary: String,
    val highlightExampleA: String,
    val highlightExampleB: String,
    val sharedCore: String,
    val trapNote: String
)

object AroozQafiehLabData {
    val meters: List<AroozMeterSample> = listOf(
        AroozMeterSample(
            id = "m_hazaj_salem",
            name = "هزج مثمن سالم",
            family = "همسان (یکنواخت)",
            afail = "مَفاعیلُن × ۴ (۱۶ هجا)",
            syllables = listOf("اَ", "لا", "یا", "اَی", "یُ", "هَس", "سا", "قی", "اَ", "دِر", "کا", "سَن", "وَ", "نا", "وِل", "ها"),
            pattern = listOf(false, true, true, true, false, true, true, true, false, true, true, true, false, true, true, true),
            verseText = "الا یا ایها الساقی ادر کاساً و ناولها",
            firstFourCode = "U — — —",
            earHook = "ضرب ۴تایی شاد و کشیده: «دَ ـ دا ـ دا ـ دا | دَ ـ دا ـ دا ـ دا»!",
            eyeTip = "۱۶ هجا + شروع با U — — — = مستقیم هزج مثمن سالم!"
        ),
        AroozMeterSample(
            id = "m_moteghareb",
            name = "متقارب مثمن محذوف",
            family = "همسان (حماسی)",
            afail = "فعولن فعولن فعولن فعَل (۱۱ هجا)",
            syllables = listOf("تُ", "وا", "نا", "بُ", "وَد", "هَر", "کِ", "دا", "نا", "بُ", "وَد"),
            pattern = listOf(false, true, true, false, true, true, false, true, true, false, true),
            verseText = "توانا بود هر که دانا بود",
            firstFourCode = "U — — U",
            earHook = "ضرب پای اسب و شاهنامه! «تَ ـ تا ـ تا | تَ ـ تا ـ تا | تَ ـ تا ـ تا | تَ ـ تا»!",
            eyeTip = "۱۱ هجا + شروع با U — — = متقارب مثمن محذوف!"
        ),
        AroozMeterSample(
            id = "m_hazaj_mosaddas",
            name = "هزج مسدس محذوف",
            family = "همسان (کوتاه‌تر)",
            afail = "مفاعیلن مفاعیلن فعولن (۱۱ هجا)",
            syllables = listOf("بِ", "دَر", "یا", "بِن", "گَ", "رَم", "دَر", "یا", "تِ", "بی", "نَم"),
            pattern = listOf(false, true, true, true, false, true, true, true, false, true, true),
            verseText = "به دریا بنگرم دریا ته بینم",
            firstFourCode = "U — — —",
            earHook = "مثل دو بیتی‌های باباطاهر! «بـِ‌دَریا‌بِن / گَرَم‌دَریا / تِ‌بینَم»!",
            eyeTip = "تفاوت با متقارب: هر دو ۱۱ هجا هستند، ولی هزج با سه بلند پشت سر هم (U — — —) شروع می‌شود!"
        ),
        AroozMeterSample(
            id = "m_ramal_mosaddas",
            name = "رمل مسدس محذوف",
            family = "همسان (مثنوی)",
            afail = "فاعلاتن فاعلاتن فاعلن (۱۱ هجا)",
            syllables = listOf("بِش", "نَ", "وَز", "نِی", "چُن", "حِ", "کا", "یَت", "می", "کُ", "نَد"),
            pattern = listOf(true, false, true, true, true, false, true, true, true, false, true),
            verseText = "بشنو از نی چون حکایت می‌کند",
            firstFourCode = "— U — —",
            earHook = "آهنگِ آشنایِ مثنوی معنوی مولانا! «تا ـ تَ ـ تا ـ تا | تا ـ تَ ـ تا ـ تا | تا ـ تَ ـ تا»!",
            eyeTip = "شروع با — U — — و ۱۱ هجا! خیلی سریع با ۳ تای اول قفل می‌شود."
        ),
        AroozMeterSample(
            id = "m_hazaj_dori",
            name = "هزج مثمن اخرب دوری",
            family = "دوری (مکث در وسط!)",
            afail = "مفعولُ مفاعیلن × ۲ (۱۴ هجا)",
            syllables = listOf("اِی", "پا", "دِ", "شَ", "خو", "با", "نا", "دا", "دَز", "غَ", "مِ", "تَن", "ها", "یی"),
            pattern = listOf(true, true, false, false, true, true, true, true, true, false, false, true, true, true),
            verseText = "ای پادشه خوبان داد از غم تنهایی",
            firstFourCode = "— — U U",
            earHook = "یک نفس وسطِ مصراع مکث دارد! «اِی پادشَ خوبانا / (مکث!) / داد از غم تنهایی»!",
            eyeTip = "۱۴ هجا + دو نیمهٔ دقیقاً برابر ۷+۷ هجا (`— — U U — — —`)!",
            isDori = true
        ),
        AroozMeterSample(
            id = "m_mozare",
            name = "مضارع مثمن اخرب مکفوف محذوف",
            family = "متناوب (مهم‌ترین وزن حافظ!)",
            afail = "مفعولُ فاعلاتُ مفاعیلُ فاعلن (۱۴ هجا)",
            syllables = listOf("صو", "فی", "بِ", "یا", "کِ", "آ", "یِ", "نِ", "صا", "فیس", "تِ", "جا", "مِ", "را"),
            pattern = listOf(true, true, false, true, false, true, false, false, true, true, false, true, false, true),
            verseText = "صوفی بیا که آینه صافی‌ست جام را",
            firstFourCode = "— — U —",
            earHook = "شروعِ سنگین با دو بلند، بعد کوتاه‌وبلندِ رقصان!",
            eyeTip = "۱۴ هجا + شروع با `— — U —` (به جای `— — U U` دوری)!"
        )
    )

    val qafiehRules: List<QafiehRuleItem> = listOf(
        QafiehRuleItem(
            1, "تفکیک «ردیف» از «قافیه» (قدم صفر!)",
            "اول از آخرِ هر دو مصراع نگاه کن: اگر عیناً یک یا چند کلمه با همان معنی و شکل تکرار شده‌اند = ردیف! آن را خط بزن؛ آخرین کلمهٔ متفاوتِ قبل از ردیف = قافیه!",
            "آمدم / می‌روم (← «ـم» اگر تنها کلمه باشد، یا فعل مشترک)", "در خانه است / در کوچه است",
            "ردیف: «است» | قافیه: «خانه / کوچه»",
            "دقت! اگر دو کلمه هم‌شکل باشند ولی معنی فرق کند (جناس تام مثل «گور = قبر» و «گور = گورخر»)، آن ردیف نیست، قافیه است!"
        ),
        QafiehRuleItem(
            2, "حروف اصلی در برابر حروف الحاقی",
            "برای یافتن قانون قافیه، اول «حروف الحاقی» مشترکِ آخرِ دو واژه را کنار بگذار: ضمایر (م، ت، ش، مان، تان، شان)، شناسه (م، ی، د، یم، ید، ند)، «ها»، «ان»، «تر/ترین»، «ی» نکره و مصدری!",
            "دوستان / بوستان", "کتابم / آفتابم",
            "در کتابم/آفتابم ⟶ «ـم» الحاقی است؛ هسته = «تاب / تاب» (اب)!",
            "گاهی یک حرف ظاهراً الحاقی مثل «ان» در «جان» جزء ریشه است، پس حواست به معنی کلمه باشد!"
        ),
        QafiehRuleItem(
            3, "قاعدهٔ اول قافیه: «مصوت بلند» (ا / و / ی)",
            "آخرین مصوت بلند مشترکِ دو قافیه (ا، و، ی) اگر دقیقاً آخر کلمه باشد، خودش به تنهایی کافی است! (آرام / سلام نه؛ بلکه «ما / شفا»، «تو / او»، «ساقی / باقی»)",
            "دانا / بینا", "نیکو / آهو",
            "حرف مشترک: فقط «ا» یا «و» یا «ی»!",
            "تبصره: «و» و «ی» اگر ساکن (صامت) باشند نه مصوت، این قاعده نیست؛ مثل «خوی / روی» (واو/ی هم در قاعده ۲ می‌نشیند)."
        ),
        QafiehRuleItem(
            4, "قاعدهٔ دوم قافیه: «مصوت + صامت(ها)»",
            "یک مصوت (کوتاه یا بلند) + یک یا چند صامت مشترکِ بعد از آن تا پایانِ هستهٔ اصلی! مثل: «سر / در» (ـَ ر)، «دشت / کشت» (ـَ ش ت)، «باد / شاد» (ا د).",
            "دَم / غَم  (ـَ م)", "سَرْد / دَرْد  (ـَ ر د)",
            "قاعدهٔ ۲: آخرین مصوت + تمام صامت‌های بعد از آن!",
            "در «آفتاب / کتاب» مصوتِ «ا» + «ب» مشترک است ⟶ «اب»! حرف روی (اصلی‌ترین حرف قافیه) = «ب»."
        ),
        QafiehRuleItem(
            5, "تبصرهٔ طلایی «هـ» بیانِ حرکت (آوازِ ـِ / ـَ)",
            "«هـ» در آخر کلماتی مثل «خانه، نامه، جامه، ستاره» صامت نیست، بلکه نشانهٔ مصوت کوتاه «ـِ» (یا «ـَ») است! پس اگر با «مانده / خوانده» بیاید، هسته قبل از آن حساب می‌شود!",
            "خانه / شانه", "پرده / کرده",
            "«انه» / «رده» (ـَ + ن + هـ / ـَ + ر + د + هـ)",
            "ولی «ماه / راه» «هـ» ملفوظ (صامت واقعی) دارد و قاعدهٔ ۲ حساب می‌شود («اه»)."
        ),
        QafiehRuleItem(
            6, "تبصرهٔ «واو» و «یا» یِ معروف و مجهول / صامت",
            "«او / کو» (مصوت بلند او)، «سوی / کوی» (او + یِ صامت) و «چَشم / خَشم»! حرف مشترک همیشه باید دقیقاً با تلفظ یکی باشد.",
            "روز / سوز (او + ز)", "مهر / چهر (ـِ + هـ + ر)",
            "قاعده ۲ با تطبیق دقیقِ صدا (واکه + همخوان)",
            "«شیر» (درنده) و «شیر» (خوردنی) یا «مُهر / مِهر» با هم هم‌قافیه درست نیستند اگر حرکت فرق کند!"
        ),
        QafiehRuleItem(
            7, "تلفظِ «حروفِ هم‌مخرج و عیوب قافیه»",
            "در قافیه معیار «صدا» است نه املا! اما دو حرف با صدای متفاوت (مثل س/ز یا ت/د) قافیه را خراب می‌کند! («ط / ت» و «س / ص / ث» و «ز / ذ / ض / ظ» در شعر کهن گاهی هم‌صدا حساب می‌شوند.)",
            "خاص / کلاس (صدای س)", "رباط / نشاط (صدای ت/ط)",
            "حکم طلایی: گوشِ تو قاضیِ اولِ قافیه است!",
            "«پاس / باز» یا «سرد / ضرب» قافیهٔ غلط است چون «س» و «ز» هم‌صدا نیستند."
        ),
        QafiehRuleItem(
            8, "قافیهٔ ذوقافیتین (دوقافیه در یک بیت)",
            "وقتی قبل از ردیف/قافیهٔ اصلی یک جفت کلمهٔ هم‌قافیهٔ دیگر هم می‌آید تا زیبایی و موسیقی بیشتر شود!",
            "عشقِ تو مرا ... خوار کرد", "دردِ تو مرا ... زار کرد",
            "قافیهٔ میانی (خوار/زار) + قافیهٔ اصلی/ردیف!",
            "سؤال کنکور: «چند قافیه دارد؟» همیشه کلمهٔ چسبیده به آخر (قبل از ردیف) قافیهٔ اصلی است."
        ),
        QafiehRuleItem(
            9, "قافیهٔ درونی و در شعر نو (نیمایی/سپید)",
            "در شعر نیمایی قافیه در پایان پاره‌ها (بندها) می‌نشیند و لزوماً در همهٔ مصراع‌ها نیست؛ در شعر سپید هم ممکن است اصلاً قافیه نباشد!",
            "نیمایی: پایان بندهای کوتاه‌وبلند", "نو: تکیه بر موسیقی درونی",
            "تطبیق قانون ۱ و ۲ همیشه بر «پایانِ جمله‌های هم‌وزن» استوار است!",
            "در تست‌ها اول ببین آیا بیت «مقفّا» (قافیه‌دار) است یا فقط «ردیف» دارد!"
        )
    )
}

// ==========================================
// 5. SAMAEE & EYE DETECTION MATRIX + DRILL
// ==========================================

@Immutable
data class EyeMatrixEntry(
    val code: String,
    val label: String,
    val likelyMeters: List<String>,
    val soundHint: String,
    val quickRule: String
)

@Immutable
data class SamaeeDrillItem(
    val id: String,
    val verse: String,
    val earHint: String,
    val eyeFirstFour: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object SamaeeEyeLabData {
    val eyeMatrix: List<EyeMatrixEntry> = listOf(
        EyeMatrixEntry("U — —", "کوتاه · بلند · بلند", listOf("متقارب (فعولن × ۳ + فعَل · ۱۱ هجا)", "متقارب مثمن سالم (فعولن × ۴ · ۱۲ هجا)"), "ضرب حماسی و شاهنامه: «تَـ تا ـ تا»", "اگر ۱۱ هجا و ۳ تای اول U — — بود ⟶ ۹۵٪ متقارب مثمن محذوف!"),
        EyeMatrixEntry("U — — —", "کوتاه · بلند · بلند · بلند", listOf("هزج مثمن سالم (۱۶ هجا)", "هزج مسدس محذوف (۱۱ هجا · باباطاهر!)"), "آهنگ کشیده و صاف: «دَ ـ دا ـ دا ـ دا»", "اول بشمار: ۱۶ هجا = هزج مثمن | ۱۱ هجا = هزج مسدس!"),
        EyeMatrixEntry("— U — —", "بلند · کوتاه · بلند · بلند", listOf("رمل مسدس محذوف (۱۱ هجا · مثنوی)", "رمل مثمن محذوف (۱۵ هجا · غزل)"), "آهنگ مولانا: «بشنو از نی چون حکایت می‌کند»", "شروع با فاعلاتن (— U — —) ⟶ فقط هجاها را بشمار: ۱۱ یا ۱۵!"),
        EyeMatrixEntry("— — U", "بلند · بلند · کوتاه", listOf("هزج اخرب دوری (۱۴ هجا · ۷+۷ با مکث!)", "مضارع اخرب (۱۴ هجا · — — U —)"), "شروع سنگین و کوبنده: «تا ـ تا ـ تَـ»", "هجا چهارم را نگاه کن: کوتاه (U) = دوری / بلند (—) = مضارع!"),
        EyeMatrixEntry("— U U —", "بلند · کوتاه · کوتاه · بلند", listOf("منسرح / خفیف / رجز (فعلاتن = U U — —)"), "سریع و دوپله‌ای: «تا ـ تَـ ـ تَـ ـ تا»", "اگر کل مصراع تکرار «مفتعلن» بود = رجز؛ اگر ۲ تا کوتاه پشت هم بعد از بلند اول = منسرح یا خفیف!"),
        EyeMatrixEntry("U U — —", "دو کوتاه · دو بلند", listOf("رمل مخبون (فعلاتن · ۱۵ یا ۱۴ هجا)", "مجتث مثمن مخبون (مفاعلن فعلاتن · ۱۵ هجا)"), "نرم و لغزان: «تَـ تَـ تا تا»", "۴ هجای بعدی را ببین: اگر U — U — بود مجتث، اگر U U — — بود رمل مخبون!")
    )

    val drills: List<SamaeeDrillItem> = listOf(
        SamaeeDrillItem(
            "sd1",
            "توانا بود هر که دانا بود",
            "ضربِ شاهنامه‌ای: تَ‌تا‌تا | تَ‌تا‌تا | تَ‌تا‌تا | تَ‌تا",
            "U — —  U — —  (۱۱ هجا)",
            listOf("متقارب مثمن محذوف", "رمل مسدس محذوف", "هزج مثمن سالم"),
            0,
            "۱۱ هجا با تکرار تمیز «فعولن فعولن فعولن فعَل» = متقارب مثمن محذوف!"
        ),
        SamaeeDrillItem(
            "sd2",
            "بشنو از نی چون حکایت می‌کند",
            "آهنگِ مثنوی معنوی: تا تَ تا تا | تا تَ تا تا | تا تَ تا",
            "— U — —  — U — —  (۱۱ هجا)",
            listOf("هزج مسدس محذوف", "رمل مسدس محذوف", "متقارب مثمن محذوف"),
            1,
            "شروع با «فاعلاتن» (— U — —) در ۱۱ هجا = رمل مسدس محذوف!"
        ),
        SamaeeDrillItem(
            "sd3",
            "الا یا ایها الساقی ادر کاساً و ناولها",
            "ضربِ کشیده و پیوسته ۴تایی: دَ دا دا دا × ۴",
            "U — — —  U — — —  (۱۶ هجا)",
            listOf("هزج مثمن اخرب دوری", "هزج مسدس محذوف", "هزج مثمن سالم"),
            2,
            "۱۶ هجا با تکرار کامل «مفاعیلن × ۴» = هزج مثمن سالم!"
        ),
        SamaeeDrillItem(
            "sd4",
            "به دریا بنگرم دریا ته بینم",
            "آهنگِ دوبیتی باباطاهر (دَ دا دا دا، کوتاه‌تر!)",
            "U — — —  U — — —  (۱۱ هجا)",
            listOf("هزج مسدس محذوف", "متقارب مثمن محذوف", "مضارع مثمن اخرب"),
            0,
            "مثل هزج سالم شروع می‌شود ولی فقط ۱۱ هجا دارد = هزج مسدس محذوف!"
        ),
        SamaeeDrillItem(
            "sd5",
            "ای پادشه خوبان داد از غم تنهایی",
            "مکثِ وسطِ مصراع! (۷ هجا + نفس + ۷ هجا)",
            "— — U U  — — —  (۱۴ هجا)",
            listOf("رمل مسدس محذوف", "هزج مثمن اخرب دوری", "متقارب مثمن محذوف"),
            1,
            "دو نیمهٔ برابرِ ۷ هجایی با مکث میانی = هزج مثمن اخرب دوری!"
        ),
        SamaeeDrillItem(
            "sd6",
            "صوفی بیا که آینه صافی‌ست جام را",
            "آغازِ سنگینِ حافظ + تداوم رقصان در ۱۴ هجا",
            "— — U —  U — U U  (۱۴ هجا)",
            listOf("مضارع مثمن اخرب مکفوف محذوف", "هزج مثمن سالم", "هزج مثمن اخرب دوری"),
            0,
            "۱۴ هجا + هجای چهارم بلند (— — U —) = مضارع مثمن اخرب مکفوف محذوف!"
        )
    )
}

// ==========================================
// 6. FAST ECONOMICS CALCULATIONS & TRICKS
// ==========================================

@Immutable
data class MentalMathTrick(
    val title: String,
    val formula: String,
    val demoInputLabel: String,
    val steps: List<String>,
    val resultLabel: String
)

object FastEconMath {
    fun profit(pricePerUnit: Int, units: Int, fixedCost: Int, variableCostPerUnit: Int): Triple<Int, Int, Int> {
        val revenue = pricePerUnit * units
        val totalCost = fixedCost + variableCostPerUnit * units
        return Triple(revenue, totalCost, revenue - totalCost)
    }

    fun inflationRatePercent(prevIndex: Float, newIndex: Float): Float {
        if (prevIndex <= 0f) return 0f
        return ((newIndex - prevIndex) / prevIndex) * 100f
    }

    fun purchasingPowerLossPercent(inflationPercent: Float): Float {
        if (inflationPercent <= -100f) return 0f
        return (inflationPercent / (100f + inflationPercent)) * 100f
    }

    fun unemploymentRatePercent(employed: Int, unemployed: Int): Float {
        val active = employed + unemployed
        if (active <= 0) return 0f
        return (unemployed.toFloat() / active.toFloat()) * 100f
    }

    val mentalTricks: List<MentalMathTrick> = listOf(
        MentalMathTrick(
            "ضرب سریع در ۱۱",
            "دو رقم را باز کن، جمعشان را وسط بگذار!",
            "مثلاً ۳۵ × ۱۱",
            listOf("۱) دو رقم «۳» و «۵» را کنار هم با فاصله بگذار: ۳ _ ۵", "۲) جمعشان را بساز: ۳ + ۵ = ۸", "۳) وسط بگذار: ۳۸۵!"),
            "۳۸۵"
        ),
        MentalMathTrick(
            "ضرب سریع در ۱۵ (نصف کن + اضافه کن!)",
            "عدد × ۱۵ = عدد × ۱۰ + نصفِ آن!",
            "مثلاً ۴۲ × ۱۵",
            listOf("۱) ده برابر کن: ۴۲۰", "۲) نصفِ ۴۲۰ را بگیر: ۲۱۰", "۳) با هم جمع کن: ۴۲۰ + ۲۱۰ = ۶۳۰!"),
            "۶۳۰"
        ),
        MentalMathTrick(
            "تقسیم سریع بر ۵ (دوبرابر + یک اعشار!)",
            "عدد ÷ ۵ = (عدد × ۲) ÷ ۱۰",
            "مثلاً ۲۴۵ ÷ ۵",
            listOf("۱) عدد را ۲ برابر کن: ۲۴۵ × ۲ = ۴۹۰", "۲) یک صفر یا رقم اعشار ببر عقب: ۴۹٫۰!"),
            "۴۹"
        ),
        MentalMathTrick(
            "ضرب سریع در ۲۵ (تقسیم بر ۴ + دو صفر!)",
            "عدد × ۲۵ = (عدد ÷ ۴) × ۱۰۰",
            "مثلاً ۳۶ × ۲۵",
            listOf("۱) ۳۶ را بر ۴ تقسیم کن: ۹", "۲) دو تا صفر بگذار جلویش: ۹۰۰!"),
            "۹۰۰"
        ),
        MentalMathTrick(
            "درصدگیری ۱۰٪ / ۵٪ / ۱٪ (پله‌ای!)",
            "۱۰٪ = یک اعشار عقب | ۵٪ = نصف ۱۰٪ | ۱٪ = دو اعشار عقب",
            "مثلاً ۱۵٪ از ۶۴۰",
            listOf("۱) ۱۰٪ از ۶۴۰ = ۶۴", "۲) ۵٪ = نصفِ ۶۴ = ۳۲", "۳) جمع کن: ۶۴ + ۳۲ = ۹۶!"),
            "۹۶"
        ),
        MentalMathTrick(
            "ضرب در ۹۹ یا ۹ (۱۰۰ برابر منهای خودش!)",
            "عدد × ۹۹ = (عدد × ۱۰۰) − عدد",
            "مثلاً ۲۷ × ۹۹",
            listOf("۱) ۲۷ × ۱۰۰ = ۲۷۰۰", "۲) یک بار ۲۷ کم کن: ۲۷۰۰ − ۲۷ = ۲۶۷۳!"),
            "۲۶۷۳"
        ),
        MentalMathTrick(
            "حذف صفرهای مشترک در کسرهای GDP و نرخ بیکاری",
            "صفرهای مساوی بالا و پایین را فوراً خط بزن!",
            "مثلاً ۱۲٬۰۰۰٬۰۰۰ ÷ ۴۰۰٬۰۰۰",
            listOf("۱) ۵ صفر از پایین و ۵ صفر از بالا خط بزن!", "۲) می‌ماند: ۱۲۰ ÷ ۴ = ۳۰!"),
            "۳۰"
        )
    )
}

// ==========================================
// 7. PHILOSOPHY & LOGIC VISUAL LAB
// ==========================================

enum class VennRelation(
    val title: String,
    val badge: String,
    val examplePair: String,
    val everydayStory: String,
    val validStatements: String,
    val offsetFraction: Float, // normalized distance between circle centers
    val rightScale: Float
) {
    TASAVI(
        "تساوی (دقیقاً یکی هستند!)",
        "۱۰۰٪ روی هم",
        "انسان و ناطق",
        "مثل دو روی یک سکه یا «مثلث» و «سه‌ضلعی» — هیچ‌کدام بیرون از دیگری جایی ندارد!",
        "هر الف ب است ✓  |  هر ب الف است ✓",
        offsetFraction = 0.0f,
        rightScale = 1.0f
    ),
    OMOOM_MOTLAGH(
        "عموم و خصوص مطلق (داخلِ هم!)",
        "کوچک داخل بزرگ",
        "تهرانی (کوچک) و ایرانی (بزرگ)",
        "هر تهرانی حتماً ایرانی هست، ولی هر ایرانی لازم نیست تهرانی باشد (می‌تواند شیرازی باشد!).",
        "هر الف ب است ✓  |  برخی ب الف است ✓  |  برخی ب الف نیست ✓",
        offsetFraction = 0.14f,
        rightScale = 0.54f
    ),
    OMOOM_MEN_VAJH(
        "عموم و خصوص من‌وجه (هم‌پوشانی!)",
        "اشتراک میانی",
        "پزشک و ورزشکار",
        "بعضی پزشک‌ها ورزشکارند (وسط!)، بعضی پزشک‌ها ورزشکار نیستند (چپ)، بعضی ورزشکارها پزشک نیستند (راست)!",
        "برخی الف ب است ✓  |  برخی الف ب نیست ✓  |  برخی ب الف نیست ✓",
        offsetFraction = 0.62f,
        rightScale = 0.92f
    ),
    TABAYON(
        "تباین (کاملاً جدا!)",
        "صفر اشتراک",
        "انسان و سنگ",
        "مثل دو جزیرهٔ کاملاً جدا در اقیانوس — هیچ انسانی سنگ نیست و هیچ سنگی انسان نیست!",
        "هیچ الف ب نیست ✓  |  هیچ ب الف نیست ✓",
        offsetFraction = 1.18f,
        rightScale = 0.90f
    )
}

enum class PhilosophyVisualMode(
    val title: String,
    val badge: String,
    val streetExplanation: String,
    val thinkerNote: String
) {
    TASHKIK(
        "تشکیک وجود (نورِ چراغ!)",
        "ملاصدرا",
        "نورِ شمع، نورِ لامپ و نورِ خورشید همه‌شان «نور» هستند! ولی در شدت و ضعف فرق دارند. «وجود» هم همین است: واحد است اما درجه‌های مختلف دارد!",
        "در فلسفه: تشکیک یعنی حقیقتِ واحد که با شدت و ضعف و تقدم و تأخر در مراتب مختلف هست."
    ),
    HARAKAT_JOHARI(
        "حرکت جوهری (فیلم و فریم!)",
        "ملاصدرا",
        "تا دیروز می‌گفتند فقط ظاهرِ چیزها (رنگ و مکان = عَرَض) عوض می‌شود! ملاصدرا گفت خودِ ذاتِ درخت، سیب و انسان هم لحظه‌به‌لحظه مثل فریم‌های یک فیلم در حال نو شدن است!",
        "نتیجه: جهان یک عکس ثابت نیست؛ یک رودخانهٔ جاریِ رو به کمال است!"
    ),
    ESALAT_VOJOOD(
        "اصالت وجود در برابر اصالت ماهیت",
        "ملاصدرا vs سهروردی",
        "یک لیوان آب فرض کن: «چیستی‌اش» (اینکه آب است = ماهیت) یک ایده در ذهن است؛ اما «بودنش» (اینکه واقعی است و عطشت را برطرف می‌کند = وجود) واقعیتِ اصلی است!",
        "اصالت وجود = واقعیتِ عینی با وجود است | ماهیت = قابِ ذهنیِ ما از آن!"
    ),
    ELLIYAT(
        "علیت و ضرورت (زنجیر دومینو!)",
        "ابن‌سینا",
        "اگر یک مهرهٔ دومینو نیفتد، بعدی نمی‌افتد! جهان پر از «علت» و «معلول» است. معلول تا علتش کامل نشود (علت تامه)، به وجود نمی‌آید!",
        "واجب‌الوجود (خدا) = بی‌نیاز از علت | ممکن‌الوجود (جهان) = نیازمند علت!"
    )
}

@Immutable
data class SyllogismDemo(
    val title: String,
    val minorPrefix: String,
    val middleTerm: String,
    val minorNote: String,
    val majorPredicate: String,
    val conclusion: String,
    val moodLabel: String
)

object PhilosophyLabData {
    val syllogisms: List<SyllogismDemo> = listOf(
        SyllogismDemo(
            "شکل اول (طبیعی‌ترین و بی‌خطاترین قیاس!)",
            "هر «انسان»", "حساس و زنده", "است.",
            "فانی است.",
            "پس: هر «انسان» فانی است!",
            "صغری موجبه + کبری کلیه = نتیجه ۱۰۰٪ قطعی!"
        ),
        SyllogismDemo(
            "قیاس شرطی (مثل دومینوی «اگر... پس...»)",
            "اگر خورشید بتابد،", "هوا روشن", "می‌شود.",
            "خورشید تابیده است!",
            "پس: هوا روشن شده است!",
            "وضع مقدّم ⟶ نتیجهٔ تالی (شرطی متصل)"
        ),
        SyllogismDemo(
            "قیاس منفی (دوری از اشتباهِ دو سالبه!)",
            "هر «فلز»", "رسانای برق", "است.",
            "رسانای برق سنگ نیست.",
            "پس: هیچ «فلز»ی سنگ نیست!",
            "یادت باشد: از دو سالبه (دو تا «نیست») هیچ نتیجه‌ای درنمی‌آید!"
        )
    )

    val fallacies: List<Triple<String, String, String>> = listOf(
        Triple("مغالطهٔ تعمیم شتاب‌زده", "«یک رانندهٔ تاکسی بد اخلاق بود؛ پس همهٔ راننده‌ها بد اخلاقند!»", "نمونهٔ کم ⟶ حکم برای همه!"),
        Triple("مغالطهٔ توسل به شخصیت", "«چون فلان بازیگر مشهور گفت این دارو عالی است، پس عالی است!»", "شهرت ≠ تخصص علمی!"),
        Triple("مغالطهٔ علت جعلی (بعد از آن = به علت آن!)", "«امروز پیراهن قرمز پوشیدم و تیمم برد؛ پس لباسم باعث برد شد!»", "هم‌زمانی ≠ علیت واقعی!"),
        Triple("مغالطهٔ پهلوان‌پنبه", "«دوستت می‌گوید ورزش مفید است؛ تو می‌گویی پس می‌خواهی هیچ‌کس درس نخواند!»", "تحریف حرف طرف مقابل برای کوبیدن!"),
        Triple("مغالطهٔ سیاه‌وسفید (دوشقی جعلی)", "«یا ۱۰۰٪ با نظر من موافقی یا دشمنِ منی!»", "نادیده گرفتن گزینه‌های میانی!")
    )
}
