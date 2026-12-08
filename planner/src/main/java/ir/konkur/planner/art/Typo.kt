package ir.konkur.planner.art

import kotlinx.serialization.Serializable

/**
 * v14 (the user: «فونت ویجت عوض نمی‌شه، فونت عربی آیه هم عوض نمی‌شه، فونت دستی هم نمی‌شه گذاشت») — ONE place for the Persian and
 * Arabic fonts and text colours of the widgets and of the notifications. Font ids: a bundled id («vazirmatn», «amiriquran» …)
 * or «file:<absolute path>» of an imported font; null = default. For the notification fields null = «مثل ویجت».
 *
 * Root causes found in v13.1 (code reading; no device): (1) [ArtStyle.over] treats «app» as a VALUE, so a kind / instance
 * style that once saved «مثل برنامه» (the widget configuration screen saves every touched field) shadowed the font chosen for
 * all widgets — the choice never reached that widget; (2) the global widget font lived in «فونت اعلان و ویجت» and the verse font
 * under the collapsed «پیشرفته» of «همه‌ی ویجت‌ها» only — the per-kind screens had no Arabic font at all, and the TIP / FEEDBACK
 * texts never read the verse font; (3) an imported font was only reachable from that collapsed section. v14 resolves every
 * widget kind through [widgetFa] / [widgetAr] below («app» at kind / instance level = inherit), and the Settings screen
 * «فونت و رنگ متن» edits these fields directly with live previews. Pure Kotlin (V14TypoTest).
 */
@Serializable
data class Typo(
    val wFa: String? = null, val wAr: String? = null, val wFaColor: Int? = null, val wArColor: Int? = null,
    val nFa: String? = null, val nAr: String? = null, val nFaColor: Int? = null, val nArColor: Int? = null
)

object TypoResolve {
    const val DEFAULT_AR = "amiriquran"
    private fun real(f: String?) = f?.takeIf { it.isNotBlank() && it != "app" }

    /**
     * Persian font of a widget: this widget's own explicit font > «همه‌ی ویجت‌ها» font in [Typo.wFa] > the v12
     * «فونت اعلان و ویجت» pick ([notifPick], null = phone font) > the app font.
     * [kindStyle] / [instStyle]: the kind / instance styles; «app» there means INHERIT (the v13.1 shadowing bug).
     */
    fun widgetFa(t: Typo, allStyle: ArtStyle?, kindStyle: ArtStyle?, instStyle: ArtStyle?, notifPick: String?, appFont: String): String =
        real(instStyle?.font) ?: real(kindStyle?.font) ?: t.wFa ?: real(allStyle?.font) ?: notifPick ?: appFont

    /** Arabic (verse) font of a widget: its own verse font > [Typo.wAr] > the v12 app-wide verse font > Amiri Quran */
    fun widgetAr(t: Typo, kindStyle: ArtStyle?, instStyle: ArtStyle?, allStyle: ArtStyle?, verseDefault: String?): String =
        real(instStyle?.verseFont) ?: real(kindStyle?.verseFont) ?: t.wAr ?: real(allStyle?.verseFont) ?: verseDefault?.takeIf { it.isNotBlank() } ?: DEFAULT_AR

    /** Persian text colour of a widget (null = automatic for the theme): its own colour > [Typo.wFaColor] */
    fun widgetFaColor(t: Typo, styleColor: Int?): Int? = styleColor ?: t.wFaColor
    /** Arabic text colour of a widget: [Typo.wArColor] > the Persian colour (null = automatic) */
    fun widgetArColor(t: Typo, styleColor: Int?): Int? = t.wArColor ?: widgetFaColor(t, styleColor)

    /** notifications: each field null = «مثل ویجت» */
    /** null = the phone font (standard template) */
    fun notifFa(t: Typo, notifPick: String?): String? = t.nFa ?: t.wFa ?: notifPick
    fun notifAr(t: Typo, verseDefault: String?): String = t.nAr ?: t.wAr ?: verseDefault?.takeIf { it.isNotBlank() } ?: DEFAULT_AR
    fun notifFaColor(t: Typo): Int? = t.nFaColor ?: t.wFaColor
    fun notifArColor(t: Typo): Int? = t.nArColor ?: t.wArColor ?: notifFaColor(t)

    /** the font FILE a family id draws with (res/font/<name>.ttf for a bundled id, the path for an imported font) */
    fun fileOf(family: String, weight: Int = 0): String {
        FontIds.pathOf(family)?.let { return it }
        val b = weight >= 2
        return when (family) {
            "shabnam" -> if (b) "shabnam_bold.ttf" else "shabnam_regular.ttf"
            "sahel" -> when { weight >= 3 -> "sahel_black.ttf"; b -> "sahel_bold.ttf"; else -> "sahel_regular.ttf" }
            "samim" -> if (b) "samim_bold.ttf" else "samim_regular.ttf"
            "estedad" -> if (b) "estedad_bold.ttf" else "estedad_regular.ttf"
            "lalezar" -> "lalezar_regular.ttf"
            "notonaskh" -> "notonaskh_regular.ttf"
            "amiriquran" -> "amiriquran_regular.ttf"
            "scheherazade" -> if (b) "kp_scheherazade_bold.ttf" else "scheherazade_regular.ttf"
            "notonastaliq" -> "notonastaliq_regular.ttf"
            "gf_plex" -> if (b) "gf_plex_bold.ttf" else "gf_plex.ttf"
            "gf_mirza" -> if (b) "gf_mirza_bold.ttf" else "gf_mirza.ttf"
            "gf_notokufi", "gf_notosans", "gf_alexandria", "gf_rubik", "gf_markazi", "gf_lateef", "gf_katibeh", "gf_marhey", "gf_ruqaa", "gf_schnew", "gf_gulzar" -> "$family.ttf"
            else -> when (weight) { 3 -> "vazirmatn_black.ttf"; 2 -> "kp_vazirmatn_bold.ttf"; 1 -> "kp_vazirmatn_medium.ttf"; else -> "vazirmatn_regular.ttf" }
        }
    }
}

/**
 * v14 mixed text: the Arabic runs of a Persian line (a verse quoted in a tip, «إِنَّ مَعَ الْعُسْرِ يُسْرًا» in a notification) get the
 * Arabic font / colour. A word is Arabic when it carries Arabic diacritics (fatha … sukun, superscript alef, tanween) or Arabic-only
 * letters (ة، ى with marks, ؤ، إ، أ inside a vowelled run); a span marked with ⟪ … ⟫ is Arabic too. Neighbouring Arabic words
 * (with the spaces between them) make one run. Pure Kotlin.
 */
object ArabicRuns {
    data class Run(val start: Int, val end: Int)
    private fun isMark(c: Char) = c in '\u064B'..'\u0652' || c == '\u0670' || c in '\u06D6'..'\u06ED'
    fun hasMarks(s: CharSequence) = s.any { isMark(it) }

    fun find(text: CharSequence): List<Run> {
        val out = ArrayList<Run>()
        // marked spans first
        var i = 0
        val marked = ArrayList<Run>()
        while (i < text.length) {
            val a = text.indexOf('⟪', i).takeIf { it >= 0 } ?: break
            val b = text.indexOf('⟫', a).takeIf { it >= 0 } ?: break
            marked += Run(a, b + 1); i = b + 1
        }
        // vowelled words
        val words = Regex("\\S+").findAll(text).map { it.range }.toList()
        var cur: Run? = null
        for (r in words) {
            val w = text.subSequence(r.first, r.last + 1)
            val arabic = w.count { isMark(it) } >= 1 && w.any { it in '\u0621'..'\u064A' }
            if (arabic) cur = if (cur == null) Run(r.first, r.last + 1) else Run(cur.start, r.last + 1)
            else { cur?.let(out::add); cur = null }
        }
        cur?.let(out::add)
        return (out + marked).sortedBy { it.start }.fold(ArrayList()) { acc, r ->
            val last = acc.lastOrNull()
            if (last != null && r.start <= last.end) { acc[acc.size - 1] = Run(last.start, maxOf(last.end, r.end)) } else acc += r
            acc
        }
    }
    /** the text without the ⟪ ⟫ markers (indices of [find] refer to the marked text; callers strip after styling) */
    fun strip(s: String) = s.replace("⟪", "").replace("⟫", "")
}

/** v14 colour helpers for the picker: contrast ratio (WCAG) and a warning line */
object TypoColor {
    val PRESETS: List<Int> = listOf(0xFF15171F, 0xFF3D4452, 0xFF6B7280, 0xFFFFFFFF, 0xFFF2F3F8, 0xFF1D4ED8, 0xFF0E9F6E, 0xFFB45309,
        0xFFB91C1C, 0xFF7C3AED, 0xFF0F766E, 0xFFC2410C).map { it.toInt() }
    private fun ch(v: Int): Double { val c = v / 255.0; return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4) }
    fun lum(argb: Int): Double = 0.2126 * ch((argb shr 16) and 0xFF) + 0.7152 * ch((argb shr 8) and 0xFF) + 0.0722 * ch(argb and 0xFF)
    fun contrast(a: Int, b: Int): Double { val x = lum(a); val y = lum(b); return (maxOf(x, y) + 0.05) / (minOf(x, y) + 0.05) }
    /** null = fine on both backgrounds; else a Persian warning naming the background it fails on (body text needs 4.5:1) */
    fun warning(fg: Int, lightBg: Int = 0xFFFFFFFF.toInt(), darkBg: Int = 0xFF16171D.toInt()): String? {
        val l = contrast(fg, lightBg) >= 4.5; val d = contrast(fg, darkBg) >= 4.5
        return when { l && d -> null; !l && !d -> "این رنگ روی زمینه‌ی روشن و تیره هر دو کم‌رنگ است"; !l -> "این رنگ روی زمینه‌ی روشن خوب خوانده نمی‌شود"; else -> "این رنگ روی زمینه‌ی تیره خوب خوانده نمی‌شود" }
    }
    fun hex(argb: Int) = String.format(java.util.Locale.US, "#%06X", argb and 0xFFFFFF)
    fun parse(s: String): Int? { val h = s.trim().removePrefix("#"); if (h.length != 6 || h.any { it !in "0123456789abcdefABCDEF" }) return null; return (0xFF000000.toInt() or h.toInt(16)) }
    /** HSV → ARGB (h 0..360, s, v 0..1) */
    fun hsv(h: Float, s: Float, v: Float): Int {
        val c = v * s; val x = c * (1 - Math.abs((h / 60f) % 2 - 1)); val m = v - c
        val (r, g, b) = when ((h / 60f).toInt().coerceIn(0, 5)) { 0 -> Triple(c, x, 0f); 1 -> Triple(x, c, 0f); 2 -> Triple(0f, c, x); 3 -> Triple(0f, x, c); 4 -> Triple(x, 0f, c); else -> Triple(c, 0f, x) }
        fun q(f: Float) = ((f + m) * 255).toInt().coerceIn(0, 255)
        return (0xFF shl 24) or (q(r) shl 16) or (q(g) shl 8) or q(b)
    }
}
