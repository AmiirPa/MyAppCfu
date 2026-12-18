package com.example.ui.calm.reading

/*
 * «فونت شکل‌ها و نمودارها» (منطق خالص، قابل آزمون روی JVM): قلم جدای کارت‌های شکل درس، «نمودار این گام»
 * و نمودارهای متحرک. پیش‌فرض «همان فونت برنامه» (یعنی فونت گوشی، مگر قلم برنامه عوض شده باشد).
 */

enum class FigureFontChoice(val id: String, val title: String, val note: String) {
    FOLLOW_APP("follow_app", "همان فونت برنامه", "پیش‌فرض؛ فونت گوشی، یا هر فونتی که برای برنامه انتخاب کنی"),
    SYSTEM("system", "فونت گوشی", "قلم خود اندروید"),
    VAZIRMATN("vazirmatn", "وزیرمتن", "فارسی؛ خوانا و مدرن"),
    ESTEDAD("estedad", "استعداد", "فارسی؛ گرد و نرم"),
    SHABNAM("shabnam", "شبنم", "فارسی؛ ساده و سبک"),
    NOON("noon", "نون", "فارسی؛ کتابی و رسمی"),
    SCHEHERAZADE_NEW("scheherazade_new", "شهرزاد جدید", "عربی؛ حرکات درشت و جدا (SIL)"),
    AMIRI("amiri", "امیری", "عربی؛ نسخ کتابی کلاسیک"),
    NOTO_NASKH("noto_naskh", "نوتو نسخ", "عربی؛ نسخ ساده و تمیز"),
    LATEEF("lateef", "لطیف", "عربی؛ حرکات واضح (SIL)"),
    HARMATTAN("harmattan", "هرمتان", "عربی؛ ساده و گرد (SIL)"),
    MARKAZI("markazi", "مرکزی", "عربی؛ نسخ مدرن و فشرده"),
    AMIRI_QURAN("amiri_quran", "امیری قرآن", "عربی؛ قلم مصحف"),
    MIRZA("mirza", "میرزا", "عربی؛ نسخ ظریف و کتابی"),
    NOTO_KUFI("noto_kufi", "نوتو کوفی", "عربی؛ کوفی مدرن"),
    KUFAM("kufam", "کوفام", "عربی؛ کوفی هندسی"),
    REEM_KUFI("reem_kufi", "ریم کوفی", "عربی؛ کوفی تزئینی"),
    IBM_PLEX_ARABIC("ibm_plex_arabic", "آی‌بی‌ام پلکس عربی", "عربی؛ بی‌سریف خوانا"),
    CAIRO("cairo", "قاهره (Cairo)", "عربی؛ بی‌سریف مدرن"),
    ALMARAI("almarai", "المراعی", "عربی؛ بی‌سریف گرد"),
    ALEXANDRIA("alexandria", "اسکندریه", "عربی؛ بی‌سریف پهن"),
    CHANGA("changa", "چنگا", "عربی؛ بی‌سریف فشرده"),
    EL_MESSIRI("el_messiri", "المسیری", "عربی؛ نسخ مدرن"),
    AREF_RUQAA("aref_ruqaa", "عارف رقعه", "عربی؛ خط رقعه"),
    NOTO_NASTALIQ("noto_nastaliq", "نوتو نستعلیق", "نستعلیق"),
    CUSTOM("custom", "فونت دلخواه", "فایل ttf/otf خودت از گوشی");

    /** همتای این انتخاب در فهرست فونت‌های عربی (برای فونت‌های عربی داخلی)، وگرنه null. */
    val arabicChoice: ArabicFontChoice?
        get() = when (this) {
            SCHEHERAZADE_NEW -> ArabicFontChoice.SCHEHERAZADE_NEW
            AMIRI -> ArabicFontChoice.AMIRI
            NOTO_NASKH -> ArabicFontChoice.NOTO_NASKH
            LATEEF -> ArabicFontChoice.LATEEF
            HARMATTAN -> ArabicFontChoice.HARMATTAN
            MARKAZI -> ArabicFontChoice.MARKAZI
            AMIRI_QURAN -> ArabicFontChoice.AMIRI_QURAN
            MIRZA -> ArabicFontChoice.MIRZA
            NOTO_KUFI -> ArabicFontChoice.NOTO_KUFI
            KUFAM -> ArabicFontChoice.KUFAM
            REEM_KUFI -> ArabicFontChoice.REEM_KUFI
            IBM_PLEX_ARABIC -> ArabicFontChoice.IBM_PLEX_ARABIC
            CAIRO -> ArabicFontChoice.CAIRO
            ALMARAI -> ArabicFontChoice.ALMARAI
            ALEXANDRIA -> ArabicFontChoice.ALEXANDRIA
            CHANGA -> ArabicFontChoice.CHANGA
            EL_MESSIRI -> ArabicFontChoice.EL_MESSIRI
            AREF_RUQAA -> ArabicFontChoice.AREF_RUQAA
            NOTO_NASTALIQ -> ArabicFontChoice.NOTO_NASTALIQ
            // its family is the Persian Vazirmatn preset (FigureFontStore); listed so the Arabic «وزیرمتن» has its counterpart
            VAZIRMATN -> ArabicFontChoice.VAZIRMATN
            else -> null
        }

    companion object {
        val DEFAULT = FOLLOW_APP
        fun fromId(id: String?): FigureFontChoice = entries.firstOrNull { it.id == id } ?: DEFAULT
        /** ردیف‌های آماده (بدون «فونت دلخواه» که ردیف جدا دارد). */
        val builtIns: List<FigureFontChoice> get() = entries.filter { it != CUSTOM }
    }
}

data class FigureFontConfig(
    val choice: FigureFontChoice = FigureFontChoice.DEFAULT,
    /** مسیر کپی فونت دلخواهِ واردشده در حافظهٔ برنامه. */
    val customPath: String? = null,
    val customName: String? = null
) {
    /** «فونت دلخواه» بی‌فایل به پیش‌فرض برمی‌گردد. */
    fun effectiveChoice(customFileExists: Boolean): FigureFontChoice =
        if (choice == FigureFontChoice.CUSTOM && (customPath == null || !customFileExists)) FigureFontChoice.DEFAULT else choice

    fun select(c: FigureFontChoice): FigureFontConfig =
        if (c == FigureFontChoice.CUSTOM && customPath == null) this else copy(choice = c)

    fun withCustom(path: String, name: String): FigureFontConfig =
        copy(choice = FigureFontChoice.CUSTOM, customPath = path, customName = name)

    fun withoutCustom(): FigureFontConfig =
        copy(choice = if (choice == FigureFontChoice.CUSTOM) FigureFontChoice.DEFAULT else choice, customPath = null, customName = null)

    companion object {
        const val PREFS = "figure_font_prefs_v1"
        private const val K_CHOICE = "figure_font_choice"
        private const val K_PATH = "figure_font_custom_path"
        private const val K_NAME = "figure_font_custom_name"

        fun load(kv: KeyValueStore): FigureFontConfig = FigureFontConfig(
            choice = FigureFontChoice.fromId(kv.getString(K_CHOICE)),
            customPath = kv.getString(K_PATH)?.takeIf { it.isNotBlank() },
            customName = kv.getString(K_NAME)?.takeIf { it.isNotBlank() }
        )

        fun save(kv: KeyValueStore, c: FigureFontConfig) {
            kv.put(mapOf(K_CHOICE to c.choice.id, K_PATH to c.customPath, K_NAME to c.customName))
        }
    }
}
