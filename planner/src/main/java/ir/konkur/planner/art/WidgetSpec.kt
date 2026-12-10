package ir.konkur.planner.art

/**
 * v6: every widget setting resolved to the values the RemoteViews builder consumes (pure Kotlin, JVM-tested).
 * One row per ArtStyle field — a field nothing reads does not belong in the settings screen:
 *  font → [family] + [layoutFont] (TextView fallback variant) · fontScale → [scale] · align → [gravity] ·
 *  textColor/bgColor/theme → [fg], [bg], [dark], [auto] · bgOpacity → [alpha] · corner → [radius] · density → [dense] ·
 *  hidden → [hidden] · showArabic → [arabic] · accent → [accent] · weight → [weight] · bitmapText → [bitmap].
 */
data class WidgetSpec(
    val family: String, val layoutFont: Int, val weight: Int, val scale: Float, val gravity: Int,
    val fg: Int, val bg: Int, val dark: Boolean, val auto: Boolean, val transparent: Boolean, val alpha: Int, val radius: Int,
    val dense: Int, val hidden: Set<String>, val arabic: Boolean, val accent: Int, val bitmap: Boolean
) {
    companion object {
        /** layout variants generated per font (TextView fallback); other fonts are drawn as bitmaps */
        val LAYOUT_FONTS = listOf("vazirmatn", "shabnam", "sahel", "samim")
        /** android.view.Gravity values (kept here as numbers so this file stays pure) */
        /** v9: bgOpacity (percent) under which a widget counts as see-through */
        const val SEE_THROUGH_BELOW = 60
        const val G_START = 0x00800003; const val G_CENTER_H = 0x01; const val G_LEFT = 0x03; const val G_CENTER_V = 0x10

        /** v9 row 47/48: «رنگ‌های گوشی» (Material You / One UI palette) — accent value that means «the phone's accent» */
        const val ACCENT_DYNAMIC = 1
        /** v15.2 (design kit corners 8–12): a widget card is 12dp unless its own style sets a corner (−1 = the launcher's system radius) */
        /** Pixel / Material 3 Expressive: the launcher's own widget radius (−1 = system radius, ~28dp on Pixel) */
        const val DEFAULT_RADIUS = -1
        /** Pixel look defaults when no saved style sets them: the phone's palette, an opaque card */
        const val DEFAULT_THEME = "you"
        const val DEFAULT_OPACITY = 100
        /** the phone's dynamic palette (Android 12+), null on older phones */
        data class Dyn(val bgLight: Int, val bgDark: Int, val accentLight: Int, val accentDark: Int)

        fun resolve(style: ArtStyle, appFont: String, systemDark: Boolean, accentDefault: Int, sdk: Int, dyn: Dyn? = null): WidgetSpec {
            // Pixel defaults (theme, opacity, corner) come from the widget's own chain, not ArtStyle.DEFAULT
            val st = style.over(ArtStyle.DEFAULT.copy(theme = null, bgOpacity = null, corner = null))
            val theme = st.theme ?: DEFAULT_THEME
            val transparent = theme == "transparent"
            val you = theme == "you" && dyn != null
            val dark = when (theme) { "light" -> false; "dark", "amoled" -> true; else -> systemDark }
            val bg = st.bgColor ?: when { theme == "amoled" -> 0xFF000000.toInt(); you && dark -> dyn!!.bgDark; you -> dyn!!.bgLight
                dark -> 0xFF1F1F23.toInt(); else -> 0xFFF3EFF4.toInt() }
            // v9 (audit WidgetSpec.kt:28): below 60 % opacity the wallpaper, not [bg], is what the text sits on — the
            // contrast against the opaque [bg] was meaningless there, so such widgets get light text like transparent ones
            val seeThrough = transparent || (st.bgOpacity ?: DEFAULT_OPACITY) < SEE_THROUGH_BELOW
            val fg = if (seeThrough) (st.textColor ?: 0xFFFFFFFF.toInt())
                else Col.readable(st.textColor ?: if (Col.relLum(bg) < 0.18) Col.PAPER else Col.INK, bg or (0xFF shl 24))
            val family = when (st.font) { null, "app" -> appFont; else -> st.font }
            val g = when (st.align) { "center" -> G_CENTER_H; "left" -> G_LEFT; else -> G_START } or G_CENTER_V
            val opacity = if (transparent) 0 else (st.bgOpacity ?: DEFAULT_OPACITY).coerceIn(0, 100)
            val dense = when (st.density) { "compact" -> 0; "comfy" -> 2; else -> 1 }
            val auto = (theme == "auto" || theme == "you") && st.bgColor == null && st.textColor == null && !transparent && sdk >= 31
            val dynAccent = dyn?.let { if (dark) it.accentDark else it.accentLight }
            val accent = when { st.accent == ACCENT_DYNAMIC -> dynAccent ?: accentDefault; st.accent != null -> st.accent; you -> dynAccent ?: accentDefault; else -> accentDefault }
            return WidgetSpec(family, LAYOUT_FONTS.indexOf(family).coerceAtLeast(0), (st.weight ?: 0).coerceIn(0, 2),
                (st.fontScale ?: 1f).coerceIn(0.7f, 1.6f), g, fg, bg, Col.lum(bg) < 0.5f || seeThrough, auto, seeThrough,
                opacity * 255 / 100, st.corner ?: DEFAULT_RADIUS, dense, st.hidden ?: emptySet(), st.showArabic ?: true, accent,
                (st.bitmapText ?: true) && sdk >= 31)
        }
    }
}
