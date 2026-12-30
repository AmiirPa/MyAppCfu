package com.example.ui.m28

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

/*
 * Per-subject visual identity (v2.5 «گرافیک»): every subject has its own clearly different hue, the same in the
 * regular UI and in the Hanofer layer (whose [ir.moalem28.app.ui.hanofer.HHues] use the same ten bands in the
 * same order). Subjects of one domain never share a hue, so a screen of subjects reads as a set of colours instead
 * of one tinted family. The icon of each subject lives in ui/components (subjectIcon).
 *
 * Three tones per hue:
 *  - band  : deep, saturated; white text on it is ≥4.5:1 (gradient headers, emblems, filled buttons)
 *  - band2 : the gradient partner of band (≈ +24° hue), also ≥4.5:1 with white
 *  - text  : the hue as text / strokes on the page (band in light theme, its light twin in dark), ≥4.5:1 on cards
 */

/** Ten saturated bands (blue, green, red, purple, teal, orange, magenta, indigo, brown, cyan). */
val IdentityBands = listOf(
    Color(0xFF1565C0), Color(0xFF2E7D32), Color(0xFFC62828), Color(0xFF6A1B9A), Color(0xFF00695C),
    Color(0xFFBF360C), Color(0xFFAD1457), Color(0xFF283593), Color(0xFF8B4513), Color(0xFF00727F),
)

/** Light twins of [IdentityBands] for text on dark backgrounds. */
val IdentityTwins = listOf(
    Color(0xFF7DBBFF), Color(0xFF7DD87F), Color(0xFFFF8A80), Color(0xFFD59CFF), Color(0xFF4FD8C4),
    Color(0xFFFFAB80), Color(0xFFFF80B8), Color(0xFFA5AEFF), Color(0xFFFFC266), Color(0xFF5CE1EE),
)

object SubjectIdentity {
    /** Band slot of each subject (index into [IdentityBands]); siblings in a domain all differ. */
    private val slots = mapOf(
        // MyAppCfu subjects (کنکور انسانی ۱۴۰۶): neighbours in the subjects list never share a hue.
        // 0 blue, 1 green, 2 red, 3 purple, 4 teal, 5 orange, 6 magenta, 7 indigo, 8 brown, 9 cyan
        "farsi" to 6, "arabic" to 4, "dini" to 1, "english" to 7, "math" to 0, "fonoon" to 3, "arooz" to 9,
        "history" to 8, "geography" to 9, "sociology" to 5, "philosophy" to 7, "logic" to 2, "psychology" to 3,
        "economics" to 1, "negaresh" to 5, "farhangian" to 4, "quran" to 1, "hedyeh" to 4, "science" to 9,
        "social_studies" to 8, "social_identity" to 2, "general_humanities" to 0, "media_environment" to 7,
        "honar" to 6, "tafakkor" to 5, "payam" to 2, "karfan" to 8, "study_methods" to 4, "defa" to 1,
    )

    /** Slot for [id]: the table above, else the registered order (stable), else a hash. */
    fun slot(id: String): Int {
        slots[id]?.let { return it }
        slots[id.lowercase().trim()]?.let { return it }
        val n = IdentityBands.size
        return ((SubjectPalette.slot(id) % n) + n) % n
    }

    fun band(id: String): Color = IdentityBands[slot(id)]

    /** Gradient partner of [band]: the hue turned by +24°, kept dark enough for white text. */
    fun band2(id: String): Color = band2Of(band(id))

    fun text(id: String, dark: Boolean, bg: Color): Color =
        fixContrast(if (dark) IdentityTwins[slot(id)] else IdentityBands[slot(id)], bg, 4.5f)
}

private val band2Cache = java.util.concurrent.ConcurrentHashMap<Color, Color>()

/** +24° hue partner of a deep [c], ≥4.5:1 with white text. */
fun band2Of(c: Color): Color = band2Cache.getOrPut(c) { fixContrast(shiftHueSat(c, 24f, 1f), Color.White, 4.5f) }

/** All tones of one subject, for drawing code. */
@Immutable
data class SubjectTones(val band: Color, val band2: Color, val text: Color, val onBand: Color = Color.White)

@Composable
@ReadOnlyComposable
fun subjectTones(id: String): SubjectTones = MaterialTheme.colorScheme.let { cs ->
    // Perf (v2.5.2): one instance per (hue slot, theme surface), so tiles get the same (equal *and* identical) tones
    // object on every composition and no contrast search runs while a grid scrolls.
    val k = TonesKey(SubjectIdentity.slot(id), cs.isDark, cs.surfaceContainer.value) // by slot: tones depend only on it
    SubjectTonesCache[k] ?: SubjectTones(SubjectIdentity.band(id), SubjectIdentity.band2(id), SubjectIdentity.text(id, cs.isDark, cs.surfaceContainer))
        .also { if (SubjectTonesCache.size < 512) SubjectTonesCache[k] = it }
}

/** Tones for a colour that is not a subject (home tiles, callouts): [base] is a deep band colour. */
@Composable
@ReadOnlyComposable
fun tonesOf(base: Color): SubjectTones = MaterialTheme.colorScheme.let { cs ->
    val k = TonesKey(base.value, cs.isDark, cs.surfaceContainer.value)
    BaseTonesCache[k] ?: run {
        val deep = fixContrast(base, Color.White, 4.5f)
        val twin = if (cs.isDark) mixSrgb(deep, Color.White, 0.45f) else deep
        SubjectTones(deep, band2Of(deep), fixContrast(twin, cs.surfaceContainer, 4.5f))
    }.also { if (BaseTonesCache.size < 512) BaseTonesCache[k] = it }
}

private data class TonesKey(val id: Any, val dark: Boolean, val surface: ULong)
private val SubjectTonesCache = java.util.concurrent.ConcurrentHashMap<TonesKey, SubjectTones>()
private val BaseTonesCache = java.util.concurrent.ConcurrentHashMap<TonesKey, SubjectTones>()
