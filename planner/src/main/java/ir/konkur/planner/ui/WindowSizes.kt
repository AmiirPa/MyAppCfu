package ir.konkur.planner.ui

/**
 * v13 screen-size adaptation (the user: Samsung phones from 320dp to foldables, font size up to 130 %). The Material
 * WindowSizeClass breakpoints (compact < 600dp ≤ medium < 840dp ≤ expanded), computed from the width the app really gets,
 * plus the font scale: «compact labels» below 360dp of width, or below 411dp at a font scale ≥ 1.3 (what a 360dp phone
 * shows at 130 % ≈ a 277dp phone at 100 %). Pure Kotlin (the material3-window-size-class artifact is not in the offline
 * Gradle cache; [MainActivity] feeds it LocalConfiguration.screenWidthDp / fontScale) — unit-tested on the JVM.
 */
object WindowSizes {
    enum class Width { COMPACT, MEDIUM, EXPANDED }
    data class Info(val width: Width, val compactLabels: Boolean, val columns: Int, val navRail: Boolean, val effectiveDp: Float)

    fun widthClass(widthDp: Int): Width = when { widthDp < 600 -> Width.COMPACT; widthDp < 840 -> Width.MEDIUM; else -> Width.EXPANDED }

    fun of(widthDp: Int, fontScale: Float): Info {
        val w = widthClass(widthDp)
        val eff = widthDp / fontScale.coerceAtLeast(0.5f)
        val compact = widthDp < 360 || (fontScale >= 1.3f && widthDp < 411)
        // two columns of hub cards from «medium»; a 600dp window at 130 % (≈ 460dp of text room) stays one column
        val cols = if (w != Width.COMPACT && eff >= 480f) 2 else 1
        return Info(w, compact, cols, w != Width.COMPACT, eff)
    }

    /** short tab labels for compact windows (the full ones on others) */
    fun tabLabel(route: String, full: String, compact: Boolean): String = if (!compact) full else when (route) {
        "lessons" -> "درس"; "settings" -> "تنظیم"; else -> full
    }
}
