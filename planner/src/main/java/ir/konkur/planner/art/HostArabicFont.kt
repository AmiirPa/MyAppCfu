package ir.konkur.planner.art

import android.content.Context
import android.content.SharedPreferences

/**
 * ONE Arabic font for the whole app (the user 2026-12-12: «ویجت و اعلان هم همان فونت عبارات عربی»): the widgets and the
 * notifications draw Arabic runs and verses in the host app's setting «فونت عبارات عربی» (Settings › فونت عربی, stored by
 * com.example.ui.calm.reading.ArabicFontStore in the SharedPreferences [PREFS]). The planner's own Arabic pickers
 * (v12 «فونت آیه‌ها» = v7.verseArabicFont, v14 Typo.wAr / Typo.nAr, the per-widget «فونت آیه») are retired: they are no longer
 * read for drawing; [migrateOnce] carries an explicit old pick over to the host setting once, when the student had never set it.
 *
 * Ids returned are planner font ids understood by [Fonts.get]: «res:<name>» = a font resource of the host app (same files the
 * app screens use), «file:<path>» = an imported font, «system» = the phone font.
 */
object HostArabicFont {
    const val PREFS = "arabic_font_prefs_v1"
    const val K_CHOICE = "arabic_font_choice_v1"
    const val K_CUSTOM_LIST = "arabic_font_custom_list_v2"
    const val K_CUSTOM_SELECTED = "arabic_font_custom_selected_v2"
    const val K_QURAN = "arabic_quran_for_verses_v2"
    const val K_MIGRATED = "planner_arabic_migrated_v1"
    const val RES = "res:"
    private const val FIELD = '\u001F'
    private const val ROW = '\u001E'

    /** host choice id → the host font resource (regular, bold); mirrors ArabicFontStore.builtInFamily */
    private val RES_OF: Map<String, Pair<String, String?>> = mapOf(
        "scheherazade_new" to ("scheherazade_new" to null),
        "amiri" to ("amiri" to "amiri_bold"),
        "noto_naskh" to ("droid_naskh" to null),
        "lateef" to ("lateef" to null),
        "harmattan" to ("harmattan" to "harmattan_bold"),
        "markazi" to ("markazi_text" to null),
        "amiri_quran" to ("amiri_quran" to null)
    )
    const val DEFAULT_CHOICE = "scheherazade_new"

    /** pure: the planner font id of the Arabic runs for the stored host values (JVM-testable) */
    fun idFor(choice: String?, customList: String?, selectedCustom: String?, fileExists: (String) -> Boolean = { true }): String {
        val c = choice?.takeIf { it.isNotBlank() } ?: DEFAULT_CHOICE
        if (c == "system") return "system"
        if (c == "custom") {
            val path = decodeCustom(customList).firstOrNull { it.first == selectedCustom }?.third
            if (path != null && fileExists(path)) return FontIds.ofPath(path)
            return RES + DEFAULT_CHOICE
        }
        return RES + (if (c in RES_OF) c else DEFAULT_CHOICE)
    }

    /** resource name for a «res:<choice>» id at a weight (null when it is not a host id) */
    fun resName(id: String, weight: Int): String? {
        if (!id.startsWith(RES)) return null
        val (reg, bold) = RES_OF[id.removePrefix(RES)] ?: return null
        return if (weight >= 2 && bold != null) bold else reg
    }

    fun decodeCustom(raw: String?): List<Triple<String, String, String>> =
        if (raw.isNullOrEmpty()) emptyList() else raw.split(ROW).mapNotNull { r ->
            val f = r.split(FIELD); if (f.size != 3 || f[0].isBlank() || f[2].isBlank()) null else Triple(f[0], f[1], f[2])
        }

    private fun sp(ctx: Context): SharedPreferences = ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** the Arabic font of every Arabic run in widgets / notifications */
    fun arabic(ctx: Context): String = runCatching {
        migrateOnce(ctx)
        val s = sp(ctx)
        idFor(s.getString(K_CHOICE, null), s.getString(K_CUSTOM_LIST, null), s.getString(K_CUSTOM_SELECTED, null)) { java.io.File(it).isFile }
    }.getOrDefault(RES + DEFAULT_CHOICE)

    /** the verse (آیه) font: the host «قلم قرآنی برای آیه‌ها» switch, else the same Arabic font */
    fun verse(ctx: Context): String = runCatching {
        if (sp(ctx).getBoolean(K_QURAN, false)) RES + "amiri_quran" else arabic(ctx)
    }.getOrDefault(RES + DEFAULT_CHOICE)

    /**
     * pure: the host choice an old planner pick maps to (null = nothing explicit to carry over). [wAr] = v14 «همه‌ی ویجت‌ها»
     * Arabic font, [verseArabicFont] = v12 «فونت آیه‌ها» ("" / "amiri" = never touched → default).
     * Returns (choice, customPath?) — customPath set when the pick was an imported font file.
     */
    fun mapOldPick(wAr: String?, verseArabicFont: String?): Pair<String, String?>? {
        val v = wAr?.takeIf { it.isNotBlank() && it != "app" } ?: verseArabicFont?.takeIf { it.isNotBlank() && it != "amiri" } ?: return null
        FontIds.pathOf(v)?.let { return "custom" to it }
        return when (v) {
            "amiriquran" -> "amiri_quran" to null
            "gf_schnew", "scheherazade" -> "scheherazade_new" to null
            "notonaskh" -> "noto_naskh" to null
            "gf_lateef" -> "lateef" to null
            "gf_markazi" -> "markazi" to null
            "system" -> "system" to null
            else -> null // a Persian UI font (vazirmatn …) has no host Arabic equivalent: keep the host default
        }
    }

    @Volatile private var migrated = false

    /** once: an explicit old planner Arabic pick → the host setting, only when the student never chose there */
    fun migrateOnce(ctx: Context) {
        if (migrated) return
        val s = sp(ctx)
        if (s.getBoolean(K_MIGRATED, false)) { migrated = true; return }
        val e = s.edit().putBoolean(K_MIGRATED, true)
        if (s.getString(K_CHOICE, null) == null) {
            val a = runCatching { ir.konkur.planner.data.FocusState.app(ctx) }.getOrNull()
            val pick = a?.let { mapOldPick(it.typo.wAr, it.v7.verseArabicFont) }
            if (pick != null) {
                val (choice, path) = pick
                if (path == null) e.putString(K_CHOICE, choice)
                else if (java.io.File(path).isFile) {
                    val id = "planner_" + Integer.toHexString(path.hashCode())
                    val name = (a.customFonts[path] ?: path.substringAfterLast('/').substringBeforeLast('.')).filter { it != FIELD && it != ROW && it != '\n' }.ifBlank { "فونت" }
                    val list = decodeCustom(s.getString(K_CUSTOM_LIST, null)).filterNot { it.first == id } + Triple(id, name, path)
                    e.putString(K_CUSTOM_LIST, list.joinToString(ROW.toString()) { "${it.first}$FIELD${it.second}$FIELD${it.third}" })
                        .putString(K_CUSTOM_SELECTED, id).putString(K_CHOICE, "custom")
                }
            }
        }
        e.apply()
        migrated = true
    }
}
