package com.example.ui.calm.art.backgrounds

/*
 * کتابخانهٔ پس‌زمینه‌های متحرک v7 — فهرست صحنه‌ها.
 * این فایل عمداً بدون وابستگی به اندروید است تا در آزمون واحد ساده بررسی شود.
 *
 * «کلاسیک»‌ها همان پس‌زمینه‌های سبک قدیمی‌اند (لایهٔ نیمه‌شفاف روی رنگ تم)؛
 * بقیه صحنه‌های کامل و واقع‌گرایانه با عمق، نور نرم و دانه‌بندی‌اند.
 * سه سبک قدیمی «شفق نرم»، «نورهای نرم» و «گره ایرانی» به نسخهٔ واقع‌گرای هم‌نام خود کوچ کرده‌اند
 * تا دو گزینهٔ تکراری در انتخابگر نباشد.
 */
enum class BackgroundKind(val label: String, val realistic: Boolean) {
    NONE("ساده", false),
    DAWN("سپیده‌دم", false),
    WAVES("موج‌ها", false),
    PARTICLES("ذرات شناور", false),
    AURORA("شفق قطبی", true),
    STARFIELD("آسمان پرستاره", true),
    NEBULA("سحابی", true),
    OCEAN("موج دریا", true),
    RAIN_GLASS("باران روی شیشه", true),
    SAKURA("شکوفه‌های بهاری", true),
    AUTUMN("برگ‌های پاییزی", true),
    SNOW("برف", true),
    SUNSET("ابرهای غروب", true),
    GIRIH("کاشی گره", true),
    DUNES("تپه‌های کویر", true),
    MOUNTAINS("رشته‌کوه", true),
    BOKEH("نورهای بوکه", true),
    PAPER_INK("کاغذ و جوهر", true),
    LIBRARY("قفسهٔ کتابخانه", true),
    MESH("گرادیان مش", true),
    NIGHT_CITY("شهر در شب", true);

    companion object {
        val DEFAULT: BackgroundKind = DAWN

        /** شمار صحنه‌های واقع‌گرا (حداقل ۱۶ بنا به درخواست کاربر). */
        val realisticCount: Int get() = entries.count { it.realistic }
    }
}

/** ذخیره/بازیابی نوع پس‌زمینه به‌صورت رشته، با کوچ یک‌بارهٔ مقدار قدیمی «background_style» (ui_v5). */
object BackgroundKindCodec {
    fun encode(kind: BackgroundKind): String = kind.name

    /**
     * [raw]: مقدار ذخیره‌شدهٔ جدید (یا null)؛ [legacyStyle]: نام enum قدیمی BackgroundStyle (یا null).
     * مقدار جدید همیشه برنده است؛ مقدار ناشناخته به پیش‌فرض برمی‌گردد و هرگز خطا نمی‌دهد.
     */
    fun decode(raw: String?, legacyStyle: String? = null): BackgroundKind {
        if (raw != null) return BackgroundKind.entries.firstOrNull { it.name == raw } ?: BackgroundKind.DEFAULT
        return when (legacyStyle) {
            null -> BackgroundKind.DEFAULT
            "NONE" -> BackgroundKind.NONE
            "DAWN" -> BackgroundKind.DAWN
            "WAVES" -> BackgroundKind.WAVES
            "PARTICLES" -> BackgroundKind.PARTICLES
            "AURORA" -> BackgroundKind.AURORA
            "BOKEH" -> BackgroundKind.BOKEH
            "GIRIH" -> BackgroundKind.GIRIH
            else -> BackgroundKind.DEFAULT
        }
    }
}

/** پیش‌فرض اختیاری هر درس (فقط وقتی کلید «پس‌زمینهٔ ویژهٔ هر درس» روشن باشد). */
object SubjectBackgrounds {
    fun forSubject(subjectId: String?): BackgroundKind? = when (subjectId) {
        null -> null
        "farsi", "negaresh", "honar" -> BackgroundKind.PAPER_INK
        "arabic" -> BackgroundKind.GIRIH
        "math", "science" -> BackgroundKind.MESH
        "history", "history_geo", "social_identity", "defa" -> BackgroundKind.DUNES
        "geography", "social_studies", "media_environment", "karfan" -> BackgroundKind.MOUNTAINS
        "sociology", "social_psych_econ", "general_humanities" -> BackgroundKind.NIGHT_CITY
        "philosophy", "logic" -> BackgroundKind.NEBULA
        "psychology", "tafakkor", "study_methods" -> BackgroundKind.OCEAN
        "economics" -> BackgroundKind.BOKEH
        "dini", "quran", "payam", "hedyeh" -> BackgroundKind.STARFIELD
        "fonoon", "arooz" -> BackgroundKind.SAKURA
        "english" -> BackgroundKind.LIBRARY
        else -> null
    }

    /** نوع نهایی: اگر ویژهٔ درس روشن و درس نگاشت داشته باشد، آن؛ وگرنه انتخاب کاربر. */
    fun effective(chosen: BackgroundKind, perSubject: Boolean, subjectId: String?): BackgroundKind =
        if (perSubject) forSubject(subjectId) ?: chosen else chosen
}
