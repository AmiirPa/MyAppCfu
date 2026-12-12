package com.example.ui.wash

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * سیستم طراحی «موج رنگ» (redesign-wash)
 * ------------------------------------
 *  • رنگ: هر درس/بخش یک رنگ پررنگ (mid) دارد؛ از آن یک خانوادهٔ کامل ساخته می‌شود: زمینهٔ موجی (bg → bgDeep)،
 *    کاغذ کارت‌ها (paper)، کم‌رنگ (pale) برای حباب پشت تصویرها، تیره (deep)، جوهر متن (ink) و رنگ دکمهٔ اصلی (primary).
 *    همهٔ متن‌ها با کنتراست دست‌کم ۴٫۶:۱ (WCAG AA) حساب می‌شوند؛ هیچ خاکستری کم‌رنگ یا خط مویی‌ای نداریم.
 *  • تایپ: مقیاس درشت‌تر از مینیمال (بدنه ۱۶، برچسب ۱۴، عنوان‌ها سیاه‌وزن) برای صفحهٔ کوچک ۱۲۰dpi.
 *  • شکل: گوشه‌های ۱۴/۱۸/۲۴/۳۲ و دکمه‌های کپسولی.
 */
@Immutable
data class WashColors(
    val key: String,
    val mid: Color,
    val bg: Color,
    val bgDeep: Color,
    val paper: Color,
    val pale: Color,
    val deep: Color,
    val ink: Color,
    val inkSoft: Color,
    val accent: Color,
    val primary: Color,
    val onPrimary: Color,
    val line: Color,
    val dark: Boolean
) {
    /** رنگ‌های ثابت تصویرسازی (در شب هم همان رنگ‌های روشن تا تصویرها مثل برچسب روی زمینه بنشینند). */
    val artInk: Color get() = Color(0xFF171A1F)
    val artPaper: Color get() = Color(0xFFFFFDF8)
}

/** نوع نقش تزئینی پس‌زمینهٔ هر رنگ. */
enum class WashPattern { CONFETTI, DOTS, WAVES, GIRIH, RINGS, LEAVES }

object WashPalette {
    private val subjectMid: Map<String, Long> = mapOf(
        "fonoon" to 0xFFC8902A, "math" to 0xFF6366F1, "arabic" to 0xFF1F9D6B, "philosophy" to 0xFF7C5CBF,
        "sociology" to 0xFFE0663C, "history" to 0xFFC8693F, "geography" to 0xFF2B8FC7, "psychology" to 0xFFD64F8A,
        "economics" to 0xFF3F9C3A, "farsi" to 0xFFD4A21C, "dini" to 0xFF13858F, "english" to 0xFFE0453F,
        "social_identity" to 0xFF5B7FD9, "general_humanities" to 0xFFE65A6E, "farhangian" to 0xFF3C6E9E,
        "social_studies" to 0xFF8A9A2B, "hedyeh" to 0xFFE58A2B, "payam" to 0xFF2EA3A3, "quran" to 0xFF1E7F5C,
        "science" to 0xFF2F9FCB, "tafakkor" to 0xFFF2A51B, "negaresh" to 0xFF8B6DD6, "media_environment" to 0xFF4BA35E,
        "karfan" to 0xFF6B7A8F, "defa" to 0xFF6F7F3A, "honar" to 0xFFD8487F, "study_methods" to 0xFF8E7CF0,
        "unknown" to 0xFF6B7280
    )
    private val sectionMid: Map<String, Long> = mapOf(
        "today" to 0xFF1F9D6B, "lessons" to 0xFFC8693F, "onboard_start" to 0xFF2E9E8F, "onboard_summit" to 0xFF5161D6,
        "onboard_check" to 0xFFE0663C, "empty" to 0xFF8E7CF0, "complete" to 0xFF6366F1, "planner" to 0xFF8B7FE8,
        "exams" to 0xFFE2574C, "flashcards" to 0xFFD9A21F, "memorize" to 0xFFE88B5A, "settings" to 0xFF5E7A99,
        "progress" to 0xFF5161D6, "streak" to 0xFFE0663C, "tools" to 0xFF1F9E95, "profile" to 0xFFB0679E,
        "library" to 0xFF2B8FC7, "saved" to 0xFFD8487F, "review" to 0xFF2E9E8F, "daily" to 0xFFE58A2B,
        "practice" to 0xFFE2574C, "menu" to 0xFF6B7A8F
    )

    val subjectIds: Set<String> get() = subjectMid.keys

    fun isSubject(key: String): Boolean = key in subjectMid

    fun midFor(key: String): Color = Color(subjectMid[key] ?: sectionMid[key] ?: 0xFF1F9E95)

    /** کلید تصویر برداری برای یک درس یا بخش (اگر تصویری نداشت، کتاب عمومی). */
    fun artKey(key: String): String = if (key in WashArtData.keys) key else "unknown"

    fun patternFor(key: String): WashPattern = when (key) {
        "arabic", "quran", "dini", "payam", "hedyeh", "farsi" -> WashPattern.GIRIH
        "math", "economics", "progress", "study_methods", "planner", "karfan" -> WashPattern.DOTS
        "geography", "science", "english", "media_environment", "library" -> WashPattern.WAVES
        "philosophy", "psychology", "tafakkor", "negaresh", "settings", "profile" -> WashPattern.RINGS
        "history", "fonoon", "social_studies", "defa", "farhangian" -> WashPattern.LEAVES
        else -> WashPattern.CONFETTI
    }

    private fun contrast(a: Color, b: Color): Float {
        val la = a.luminance() + 0.05f
        val lb = b.luminance() + 0.05f
        return if (la > lb) la / lb else lb / la
    }

    /** تیره (یا روشن) کردن پله‌ای تا کنتراست با [against] به [target] برسد. */
    private fun ensure(c: Color, against: Color, target: Float, toward: Color): Color {
        var x = c
        var i = 0
        while (contrast(x, against) < target && i < 24) {
            x = lerp(x, toward, 0.08f); i++
        }
        return x
    }

    private val cache = HashMap<String, WashColors>()

    /**
     * پالت پرکنتراست «حالت هانوفر»: جوهر فرعی = جوهر اصلی، خط‌ها جوهری و زمینه کمی روشن‌تر.
     * ریشهٔ «موج رنگ» این را تنظیم می‌کند و با تغییرش کل درخت از نو ساخته می‌شود (key).
     */
    @Volatile var highContrast: Boolean = false

    fun colors(key: String, dark: Boolean): WashColors {
        val hc = highContrast
        val k = key + (if (dark) "#d" else "#l") + (if (hc) "#hc" else "")
        synchronized(cache) { cache[k]?.let { return it } }
        val mid = midFor(key)
        val white = Color.White
        val night = Color(0xFF0F1113)
        val warm = mid.red > 0.7f && mid.green > 0.45f && mid.blue < 0.36f
        val accent = if (warm) Color(0xFF2E8C9E) else Color(0xFFF2B134)
        val built = if (!dark) {
            val bg = lerp(white, mid, 0.20f)
            val bgDeep = lerp(white, mid, 0.33f)
            val ink = ensure(lerp(Color(0xFF14161A), mid, 0.14f), bgDeep, 9f, Color.Black)
            val inkSoft = ensure(lerp(Color(0xFF14161A), mid, 0.42f), bgDeep, 5.2f, Color.Black)
            val primary = ensure(lerp(mid, Color.Black, 0.12f), white, 4.8f, Color.Black)
            WashColors(
                key = key, mid = mid, bg = bg, bgDeep = bgDeep,
                paper = lerp(white, mid, 0.05f), pale = lerp(white, mid, 0.30f),
                deep = lerp(mid, Color.Black, 0.38f), ink = ink, inkSoft = inkSoft, accent = accent,
                primary = primary, onPrimary = white,
                line = ensure(lerp(mid, Color.Black, 0.25f), bg, 3.2f, Color.Black),
                dark = false
            )
        } else {
            val bg = lerp(night, mid, 0.16f)
            val bgDeep = lerp(night, mid, 0.26f)
            val ink = ensure(lerp(Color(0xFFF7F5F0), mid, 0.10f), bgDeep, 10f, white)
            val inkSoft = ensure(lerp(Color(0xFFF7F5F0), mid, 0.30f), bgDeep, 5.4f, white)
            val primary = ensure(lerp(mid, white, 0.30f), bg, 5f, white)
            WashColors(
                key = key, mid = mid, bg = bg, bgDeep = bgDeep,
                paper = lerp(Color(0xFF17191C), mid, 0.14f), pale = lerp(night, mid, 0.42f),
                deep = lerp(mid, white, 0.25f), ink = ink, inkSoft = inkSoft, accent = accent,
                primary = primary, onPrimary = ensure(lerp(night, mid, 0.25f), primary, 6f, Color.Black),
                line = ensure(lerp(mid, white, 0.35f), bg, 3.2f, white),
                dark = true
            )
        }
        val result = if (!hc) built else built.copy(
            bg = if (dark) lerp(night, mid, 0.10f) else lerp(white, mid, 0.13f),
            bgDeep = if (dark) lerp(night, mid, 0.16f) else lerp(white, mid, 0.20f),
            paper = if (dark) Color(0xFF101214) else Color.White,
            inkSoft = built.ink,
            ink = if (dark) Color.White else Color(0xFF0A0B0D),
            line = if (dark) Color.White else Color(0xFF0A0B0D)
        )
        synchronized(cache) { cache[k] = result }
        return result
    }

    /** ColorScheme کامل Material 3 از خانوادهٔ رنگ یک درس/بخش. */
    fun scheme(c: WashColors): ColorScheme {
        val white = Color.White
        return if (!c.dark) lightColorScheme(
            primary = c.primary, onPrimary = c.onPrimary,
            primaryContainer = c.pale, onPrimaryContainer = c.ink,
            secondary = c.deep, onSecondary = white,
            secondaryContainer = lerp(white, c.accent, 0.30f), onSecondaryContainer = c.ink,
            tertiary = ensure(lerp(c.accent, Color.Black, 0.25f), c.paper, 4.6f, Color.Black), onTertiary = white,
            tertiaryContainer = lerp(white, c.accent, 0.26f), onTertiaryContainer = c.ink,
            background = c.bg, onBackground = c.ink,
            surface = c.paper, onSurface = c.ink,
            surfaceVariant = c.pale, onSurfaceVariant = c.inkSoft,
            surfaceTint = Color.Transparent,
            outline = c.line, outlineVariant = lerp(c.mid, c.bg, 0.35f),
            error = Color(0xFFB3261E), onError = white,
            errorContainer = Color(0xFFFADBD7), onErrorContainer = Color(0xFF410E0B),
            inverseSurface = c.ink, inverseOnSurface = c.paper, inversePrimary = lerp(c.mid, white, 0.4f),
            scrim = Color.Black,
            surfaceContainerLowest = white,
            surfaceContainerLow = c.paper,
            surfaceContainer = lerp(c.paper, c.bg, 0.5f),
            surfaceContainerHigh = lerp(white, c.mid, 0.16f),
            surfaceContainerHighest = lerp(white, c.mid, 0.24f)
        ) else darkColorScheme(
            primary = c.primary, onPrimary = c.onPrimary,
            primaryContainer = c.pale, onPrimaryContainer = c.ink,
            secondary = c.deep, onSecondary = Color(0xFF0F1113),
            secondaryContainer = lerp(Color(0xFF0F1113), c.accent, 0.35f), onSecondaryContainer = c.ink,
            tertiary = lerp(c.accent, white, 0.25f), onTertiary = Color(0xFF0F1113),
            tertiaryContainer = lerp(Color(0xFF0F1113), c.accent, 0.32f), onTertiaryContainer = c.ink,
            background = c.bg, onBackground = c.ink,
            surface = c.paper, onSurface = c.ink,
            surfaceVariant = c.pale, onSurfaceVariant = c.inkSoft,
            surfaceTint = Color.Transparent,
            outline = c.line, outlineVariant = lerp(c.mid, c.bg, 0.45f),
            error = Color(0xFFF2B8B5), onError = Color(0xFF601410),
            errorContainer = Color(0xFF8C1D18), onErrorContainer = Color(0xFFF9DEDC),
            inverseSurface = c.ink, inverseOnSurface = c.bg, inversePrimary = lerp(c.mid, Color.Black, 0.3f),
            scrim = Color.Black,
            surfaceContainerLowest = Color(0xFF0B0C0E),
            surfaceContainerLow = lerp(c.bg, c.paper, 0.5f),
            surfaceContainer = c.paper,
            surfaceContainerHigh = lerp(c.paper, c.mid, 0.10f),
            surfaceContainerHighest = lerp(c.paper, c.mid, 0.18f)
        )
    }
}

/** خانوادهٔ رنگ فعلی صفحه (درس یا بخش) — با WashScope فراهم می‌شود. */
val LocalWashColors = staticCompositionLocalOf<WashColors?> { null }

object WashShapes {
    val xs = RoundedCornerShape(10.dp)
    val s = RoundedCornerShape(14.dp)
    val m = RoundedCornerShape(18.dp)
    val l = RoundedCornerShape(24.dp)
    val xl = RoundedCornerShape(32.dp)
    val pill = RoundedCornerShape(percent = 50)

    fun material(): Shapes = Shapes(extraSmall = xs, small = s, medium = m, large = l, extraLarge = xl)
}

/** حلقهٔ فوکوس D-pad/صفحه‌کلید: ضخیم و دورنگ تا روی هر زمینه‌ای دیده شود. */
object WashFocus {
    val ringWidth = 3.dp
    val ringGap = 2.dp
}

/**
 * مقیاس تایپ «موج رنگ»: همان خانوادهٔ قلم و تنظیمات کاربر، ولی درشت‌تر و پررنگ‌تر از مینیمال
 * (روی صفحهٔ ۲٫۸ اینچی ۱۲۰dpi متن بدنه ۱۶sp و برچسب‌ها ۱۴sp).
 */
fun washTypography(
    base: Typography,
    keypad: Boolean = false,
    family: androidx.compose.ui.text.font.FontFamily? = null,
    uiScale: Float = 1f
): Typography {
    val boost = (if (keypad) 1.08f else 1f) * uiScale
    fun scaled(s: androidx.compose.ui.text.TextStyle, size: Float, line: Float, w: FontWeight?): androidx.compose.ui.text.TextStyle {
        val ratio = (if (base.bodyMedium.fontSize.value > 0f) base.bodyMedium.fontSize.value / 14f else 1f) * (if (size <= 20f) boost else 1f)
        val lineRatio = if (base.bodyMedium.lineHeight.value > 0f && base.bodyMedium.fontSize.value > 0f)
            (base.bodyMedium.lineHeight.value / base.bodyMedium.fontSize.value) / (24f / 14f) else 1f
        return s.copy(
            fontFamily = family ?: s.fontFamily,
            fontSize = (size * ratio * (if (size > 20f) uiScale else 1f)).sp,
            lineHeight = (line * ratio * lineRatio).sp,
            fontWeight = w ?: s.fontWeight
        )
    }
    return Typography(
        displayLarge = scaled(base.displayLarge, 46f, 58f, FontWeight.Black),
        displayMedium = scaled(base.displayMedium, 38f, 50f, FontWeight.Black),
        displaySmall = scaled(base.displaySmall, 32f, 44f, FontWeight.ExtraBold),
        headlineLarge = scaled(base.headlineLarge, 30f, 42f, FontWeight.ExtraBold),
        headlineMedium = scaled(base.headlineMedium, 26f, 37f, FontWeight.ExtraBold),
        headlineSmall = scaled(base.headlineSmall, 22f, 32f, FontWeight.ExtraBold),
        titleLarge = scaled(base.titleLarge, 20f, 30f, FontWeight.ExtraBold),
        titleMedium = scaled(base.titleMedium, 17f, 26f, FontWeight.Bold),
        titleSmall = scaled(base.titleSmall, 15f, 23f, FontWeight.SemiBold),
        bodyLarge = scaled(base.bodyLarge, 17f, 30f, null),
        bodyMedium = scaled(base.bodyMedium, 16f, 27f, null),
        bodySmall = scaled(base.bodySmall, 14f, 22f, null),
        labelLarge = scaled(base.labelLarge, 15f, 22f, FontWeight.SemiBold),
        labelMedium = scaled(base.labelMedium, 14f, 20f, FontWeight.SemiBold),
        labelSmall = scaled(base.labelSmall, 13f, 18f, FontWeight.SemiBold)
    )
}
