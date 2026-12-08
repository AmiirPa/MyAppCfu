package ir.konkur.planner.art

import kotlinx.serialization.Serializable

/**
 * User customisation of one widget kind / one widget instance / one notification type.
 * Stored in AppPrefs.styles under keys like "w:all", "w:SCHEDULE", "wid:42", "n:all", "n:study".
 * Every null / "auto" value follows the next level (instance → kind → all → built-in default).
 */
@Serializable
data class ArtStyle(
    /** app | vazirmatn | shabnam | sahel | samim | custom */
    val font: String? = null,
    val fontScale: Float? = null,
    /** right | center | left */
    val align: String? = null,
    /** ARGB; null = automatic for the theme */
    val textColor: Int? = null,
    val bgColor: Int? = null,
    /** 0..100 */
    val bgOpacity: Int? = null,
    /** dp */
    val corner: Int? = null,
    /** auto | light | dark */
    val theme: String? = null,
    val showArabic: Boolean? = null,
    /** field keys switched off (see [Fields]) */
    val hidden: Set<String>? = null,
    /** v5: widget accent colour (ARGB) */
    val accent: Int? = null,
    /** v5: compact | normal | comfy */
    val density: String? = null,
    /** v6: 0 regular, 1 medium, 2 bold (widget text weight) */
    val weight: Int? = null,
    /** v6: widget text drawn with the chosen font (true) or the system font (false, faster on old phones) */
    val bitmapText: Boolean? = null,
    /** v13: per-instance widget variant (a W4Kind name of the provider's family, see [WidgetFamilies]); never inherited */
    val variant: String? = null,
    /** v13.1 «فونت آیه» of this widget: a bundled verse font id or «file:<path>» of an imported font; null = the app-wide verse font */
    val verseFont: String? = null,
    /** v13.1 «فونت ترجمه» (translation / tip text) of this widget; null = the widget font */
    val transFont: String? = null
) {
    fun over(base: ArtStyle) = ArtStyle(
        font ?: base.font, fontScale ?: base.fontScale, align ?: base.align, textColor ?: base.textColor,
        bgColor ?: base.bgColor, bgOpacity ?: base.bgOpacity, corner ?: base.corner, theme ?: base.theme,
        showArabic ?: base.showArabic, hidden ?: base.hidden, accent ?: base.accent, density ?: base.density,
        weight ?: base.weight, bitmapText ?: base.bitmapText, verseFont = verseFont ?: base.verseFont, transFont = transFont ?: base.transFont
    )

    companion object {
        val DEFAULT = ArtStyle("app", 1f, "right", null, null, 92, 24, "auto", true, emptySet())
    }
}

/** v13.1 font ids: a bundled id, «custom» (the app-wide imported font) or «file:<path>» (an imported font chosen per widget) */
object FontIds {
    const val FILE = "file:"
    fun pathOf(family: String): String? = if (family.startsWith(FILE)) family.removePrefix(FILE) else null
    fun ofPath(path: String) = FILE + path
}

/** Resolved style, ready for drawing. */
class Look(
    val family: String, val scale: Float, val align: Align, val fg: Int, val fg2: Int, val bg: Int, val bg2: Int,
    val corner: Float, val dark: Boolean, val hidden: Set<String>, val showArabic: Boolean,
    val a1: Int, val a2: Int, val done: Int, val partial: Int, val missed: Int, val running: Int,
    /** v13.1 per-widget verse / translation fonts (null = defaults) */
    val verseFont: String? = null, val transFont: String? = null
) {
    fun on(field: String) = field !in hidden
    companion object {
        fun resolve(s0: ArtStyle, systemDark: Boolean, appFont: String, a1: Int, a2: Int, status: IntArray): Look {
            val s = s0.over(ArtStyle.DEFAULT)
            val dark = when (s.theme) { "light", "vivid" -> false; "dark", "amoled", "aurora" -> true; else -> systemDark }
            val opacity = (s.bgOpacity ?: 92).coerceIn(0, 100) / 100f
            val baseBg = s.bgColor ?: if (dark) 0xFF15171F.toInt() else 0xFFFFFFFF.toInt()
            val bgDark = Col.lum(baseBg) < 0.5f
            val fg = s.textColor ?: if (bgDark) 0xFFF2F3F8.toInt() else 0xFF15171F.toInt()
            val fg2 = Col.a(fg, 0.62f)
            val bg = Col.a(baseBg, opacity)
            val bg2 = Col.a(Col.mix(baseBg, a1, if (bgDark) 0.10f else 0.06f), opacity)
            val fam = if (s.font == null || s.font == "app") appFont else s.font
            return Look(fam, (s.fontScale ?: 1f).coerceIn(0.7f, 1.6f),
                when (s.align) { "center" -> Align.CENTER; "left" -> Align.LEFT; else -> Align.RIGHT },
                fg, fg2, bg, bg2, (s.corner ?: 24).toFloat(), bgDark, s.hidden ?: emptySet(), s.showArabic ?: true,
                a1, a2, status[0], status[1], status[2], status[3], s.verseFont, s.transFont)
        }
    }
}

/** Field keys the user can switch off, per widget kind / notification type (key → Persian label). */
object Fields {
    val widget: Map<String, List<Pair<String, String>>> = mapOf(
        "TODAY" to listOf("title" to "عنوان", "date" to "تاریخ", "time" to "ساعت جلسه", "status" to "وضعیت جلسه", "detail" to "جزئیات کوتاه"),
        "NEXT" to listOf("title" to "عنوان", "left" to "زمان مانده", "range" to "ساعت جلسه", "detail" to "کار جلسه", "progress" to "نوار پیشرفت", "button" to "دکمه‌ها", "pause" to "توقف برنامه"),
        "CLOCK" to listOf("date" to "تاریخ", "countdown" to "روزهای مانده تا کنکور", "phase" to "دوره"),
        "RING" to listOf("title" to "عنوان", "minutes" to "دقیقه‌ها"),
        "WEEK" to listOf("title" to "عنوان", "total" to "جمع هفته", "labels" to "نام روزها"),
        "QUICK" to listOf("title" to "عنوان", "progress" to "نوار پیشرفت", "extend" to "دکمه‌های ادامه", "pause" to "توقف برنامه"),
        "DAYPROG" to listOf("title" to "عنوان", "block" to "پیشرفت جلسه", "day" to "پیشرفت روز", "button" to "دکمه‌ها"),
        "REVIEWS" to listOf("title" to "عنوان", "count" to "تعداد"),
        "TESTS" to listOf("title" to "عنوان", "breakdown" to "درست، غلط، نزده"),
        "STREAK" to listOf("title" to "عنوان", "best" to "بهترین زنجیره"),
        "MONTH" to listOf("title" to "نام ماه", "heat" to "رنگ عملکرد روزها", "weekdays" to "نام روزها"),
        "QUOTE" to listOf("title" to "عنوان", "type" to "نوع جمله", "source" to "منبع", "arabic" to "متن عربی"),
        "TIMER" to listOf("title" to "عنوان"),
        "OVERALL" to listOf("title" to "عنوان", "label" to "زیرنویس"),
        "TIMELINE" to listOf("title" to "عنوان"),
        "BOOK" to listOf("title" to "عنوان"),
        "PASS" to listOf("title" to "عنوان")
    )
    val notif: Map<String, List<Pair<String, String>>> = mapOf(
        "study" to listOf("detail" to "کار جلسه", "facts" to "صفحه، تست و تحلیل", "progress" to "نوار زمان", "buttons" to "دکمه‌ها", "timer" to "زمان‌سنج"),
        "before" to listOf("detail" to "کار جلسه", "time" to "ساعت"),
        "end" to listOf("detail" to "متن استراحت", "facts" to "صفحه، تست و تحلیل", "buttons" to "دکمه‌ها"),
        "review" to listOf("detail" to "فهرست مرورها"),
        "ongoing" to listOf("detail" to "کار جلسه", "facts" to "صفحه، تست و تحلیل", "progress" to "نوار زمان", "next" to "جلسه‌ی بعد", "buttons" to "دکمه‌ها", "extend" to "دکمه‌های ادامه", "pause" to "توقف برنامه", "timer" to "زمان‌سنج"),
        "pause" to listOf("detail" to "کارهای جابه‌جا شده", "buttons" to "دکمه‌ی ادامه", "timer" to "زمان‌سنج"),
        "backlog" to listOf("detail" to "توضیح", "buttons" to "دکمه‌ها"),
        "report" to listOf("detail" to "خلاصه"),
        "quote" to listOf("source" to "منبع", "arabic" to "متن عربی", "type" to "نوع")
    )
    val notifTitles = linkedMapOf("study" to "شروع جلسه", "before" to "پیش از شروع", "end" to "پایان جلسه و استراحت",
        "review" to "مرورهای روز", "evening" to "خلاصه‌ی شب و برنامه‌ی فردا", "ongoing" to "اعلان ثابت", "quote" to "جمله‌ی روز", "pause" to "توقف برنامه",
        "backlog" to "هشدار عقب‌افتادگی", "report" to "گزارش روزانه و هفتگی")
}

/** Fonts the user can pick (id → Persian title). */
/** v6: every bundled font: id → Persian label (OFL licences in assets/fonts) */
/**
 * v13 (the user 2026-12-06 «فونت‌های خیلی زیباتر هست»): UI fonts checked by gf/prep.py (Persian پ چ ژ گ ک ی, ۰–۹, ZWNJ, Persian
 * keheh/yeh shaping with locale fa) and by eye (review/v13_shots/fonts/candidates_sheet.png), grouped «ساده / رسمی / تزئینی».
 * Removed from the UI list (still resolvable for old settings): «نوتو نسخ» (= Android's own Arabic system font), «شهرزاد» and
 * «امیری قرآن» (Arabic forms / no Persian گ چ ک in Amiri Quran) — they are verse-only ([VERSE_FONTS]).
 */
data class FontGroup(val title: String, val fonts: List<Pair<String, String>>)
val FONT_GROUPS: List<FontGroup> = listOf(
    FontGroup("ساده", listOf("vazirmatn" to "وزیرمتن", "estedad" to "استعداد", "shabnam" to "شبنم", "sahel" to "ساحل", "samim" to "صمیم",
        "gf_plex" to "پلکس", "gf_notokufi" to "نوتو کوفی", "gf_notosans" to "نوتو سنس", "gf_alexandria" to "اسکندریه", "gf_rubik" to "روبیک")),
    FontGroup("رسمی", listOf("gf_markazi" to "مرکزی", "gf_mirza" to "میرزا", "gf_lateef" to "لطیف")),
    FontGroup("تزئینی", listOf("lalezar" to "لاله‌زار", "gf_katibeh" to "کاتبه", "gf_marhey" to "مرحی", "gf_ruqaa" to "رقعه", "notonastaliq" to "نستعلیق", "gf_gulzar" to "گلزار (نستعلیق)"))
)
/** verse (آیه) fonts: Arabic forms are right here; diacritics checked (review/v13_shots/fonts/verse_*.png) */
val VERSE_FONTS: List<Pair<String, String>> = listOf("amiriquran" to "امیری قرآن", "gf_schnew" to "شهرزاد نو", "scheherazade" to "شهرزاد",
    "notonaskh" to "نوتو نسخ", "gf_lateef" to "لطیف", "vazirmatn" to "وزیرمتن")
/** fonts that only appear in the verse picker */
val VERSE_ONLY = setOf("amiriquran", "scheherazade", "notonaskh", "gf_schnew")
val BUNDLED_FONTS: List<Pair<String, String>> = FONT_GROUPS.flatMap { it.fonts }
fun fontLabel(id: String): String = (BUNDLED_FONTS + VERSE_FONTS).firstOrNull { it.first == id }?.second ?: id
val FONT_CHOICES = listOf("app" to "مثل برنامه") + BUNDLED_FONTS + listOf("custom" to "فایل فونت خودم")
