package ir.konkur.planner.ui.theme

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  رنگ‌بندی تُنال Material 3 (Expressive) از یک رنگ پایه — بدون کتابخانهٔ بیرونی
 * ─────────────────────────────────────────────────────────────────────────────
 *  هر نقش رنگ (primary، primaryContainer، surfaceContainer…) یک «تُن» (روشنایی L* در CIELAB، ۰ تا ۱۰۰) از یکی از
 *  شش پالت تُنال است: اصلی، دوم، سوم، خنثی، خنثیِ متغیر و خطا. پالت‌ها با فام/غلظت ثابت در فضای OKLCH ساخته
 *  می‌شوند و تُن دقیقاً با L* هدف (همان تعریف Material) پیدا می‌شود؛ پس جفت‌های متن/زمینه همان کنتراست
 *  تضمین‌شدهٔ Material را دارند (مثلاً تُن ۱۰ روی ۹۰ ≥ ۷:۱، تُن ۴۰ روی ۱۰۰ ≥ ۴٫۵:۱).
 *  این فایل فقط ریاضی است (ARGB صحیح)؛ ساخت ColorScheme در [TonalCompose] است.
 */
object Tonal {

    /** یک پالت تُنال: فام (درجه) و غلظت OKLCH. */
    data class Palette(val hue: Double, val chroma: Double) {
        private val cache = HashMap<Int, Int>()
        /** رنگ ARGB با تُن [tone] (L* ۰ تا ۱۰۰). */
        fun tone(tone: Int): Int = synchronized(cache) { cache.getOrPut(tone) { solve(hue, chroma * softness(tone), tone.toDouble()) } }
        /** تُن‌های خیلی روشن کم‌غلظت‌تر می‌شوند تا ظرف‌ها (تُن ۹۰) «نعنایی جیغ» نشوند. */
        private fun softness(t: Int): Double = if (t <= 72) 1.0 else 1.0 - 0.6 * ((t - 72) / 28.0).coerceAtMost(1.0)
    }

    /** شش پالت یک طرح. */
    data class Palettes(val primary: Palette, val secondary: Palette, val tertiary: Palette,
                        val neutral: Palette, val neutralVariant: Palette, val error: Palette)

    /**
     * پالت‌ها از رنگ پایه به سبک «Tonal Spot» با کمی غلظت بیشتر برای حس Expressive:
     * اصلی هم‌فام پایه، دوم کم‌رنگ هم‌فام، سوم ۶۰ درجه چرخیده، خنثی‌ها تقریباً بی‌رنگ با ته‌رنگ همان فام.
     */
    fun palettes(seedArgb: Int): Palettes {
        val (_, c, h) = oklch(seedArgb)
        val hue = if (c < 0.02) 265.0 else h // رنگ پایهٔ خاکستری ← فام آبی آرام
        return Palettes(
            primary = Palette(hue, 0.125),
            secondary = Palette(hue, 0.040),
            tertiary = Palette((hue + 60.0) % 360.0, 0.080),
            neutral = Palette(hue, 0.009),
            neutralVariant = Palette(hue, 0.020),
            error = Palette(27.0, 0.170)
        )
    }

    /**
     * هماهنگ‌سازی (مثل Blend.harmonize): فام [argb] حداکثر ۱۵ درجه به‌سوی فام [toward] می‌چرخد و تُن/غلظت
     * برای «نقطه یا آیکون کوچک روی سطح» تنظیم می‌شود: روز تُن ۴۵، شب تُن ۷۵؛ غلظت میانه.
     */
    fun harmonize(argb: Int, toward: Int, dark: Boolean): Int {
        val (_, c, h) = oklch(argb)
        val (_, _, th) = oklch(toward)
        var d = th - h
        while (d > 180) d -= 360
        while (d < -180) d += 360
        val nh = (h + d.coerceIn(-15.0, 15.0) + 360.0) % 360.0
        return solve(nh, c.coerceIn(0.06, 0.13), if (dark) 75.0 else 45.0)
    }

    // ── تبدیل‌ها ────────────────────────────────────────────────────────────

    private fun lin(c: Int): Double { val v = c / 255.0; return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4) }
    private fun gam(v: Double): Int {
        val x = if (v <= 0.0031308) 12.92 * v else 1.055 * v.pow(1 / 2.4) - 0.055
        return (x.coerceIn(0.0, 1.0) * 255.0 + 0.5).toInt()
    }

    /** L, C, h(درجه) در OKLCH. */
    fun oklch(argb: Int): Triple<Double, Double, Double> {
        val r = lin((argb shr 16) and 255); val g = lin((argb shr 8) and 255); val b = lin(argb and 255)
        val l = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
        val m = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
        val s = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)
        val L = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s
        val A = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s
        val B = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s
        var h = atan2(B, A) * 180.0 / PI
        if (h < 0) h += 360.0
        return Triple(L, sqrt(A * A + B * B), h)
    }

    /** OKLCH → sRGB خطی (ممکن است بیرون از گستره باشد). */
    private fun linRgb(L: Double, C: Double, hDeg: Double): DoubleArray {
        val hr = hDeg * PI / 180.0
        val a = C * cos(hr); val b = C * sin(hr)
        val l = (L + 0.3963377774 * a + 0.2158037573 * b).let { it * it * it }
        val m = (L - 0.1055613458 * a - 0.0638541728 * b).let { it * it * it }
        val s = (L - 0.0894841775 * a - 1.2914855480 * b).let { it * it * it }
        return doubleArrayOf(
            4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
            -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
            -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s
        )
    }

    private fun inGamut(v: DoubleArray) = v.all { it >= -1e-4 && it <= 1.0 + 1e-4 }
    private fun lumOf(v: DoubleArray) = 0.2126 * v[0] + 0.7152 * v[1] + 0.0722 * v[2]

    /** L* (تُن) → روشنایی نسبی Y. */
    fun yFromLstar(t: Double): Double = if (t > 8.0) ((t + 16.0) / 116.0).pow(3.0) else t / 903.2962962
    /** روشنایی نسبی Y → L*. */
    fun lstarFromY(y: Double): Double = if (y > 216.0 / 24389.0) 116.0 * cbrt(y) - 16.0 else y * 903.2962962
    /** تُن (L*) یک رنگ. */
    fun toneOf(argb: Int): Double = lstarFromY(lumOf(doubleArrayOf(lin((argb shr 16) and 255), lin((argb shr 8) and 255), lin(argb and 255))))

    /** بیشترین غلظت داخل گستره برای L و فام داده‌شده (≤ [want]). */
    private fun clipChroma(L: Double, h: Double, want: Double): DoubleArray {
        val full = linRgb(L, want, h)
        if (inGamut(full)) return full
        var lo = 0.0; var hi = want
        repeat(18) { val mid = (lo + hi) / 2; if (inGamut(linRgb(L, mid, h))) lo = mid else hi = mid }
        return linRgb(L, lo, h)
    }

    /** رنگی با فام [h]، غلظت حداکثر [c] و L* دقیقاً [tone]. */
    fun solve(h: Double, c: Double, tone: Double): Int {
        if (tone <= 0.0) return 0xFF000000.toInt()
        if (tone >= 100.0) return 0xFFFFFFFF.toInt()
        val targetY = yFromLstar(tone)
        var lo = 0.0; var hi = 1.0
        var best = clipChroma(0.5, h, c)
        repeat(26) {
            val mid = (lo + hi) / 2
            val v = clipChroma(mid, h, c)
            if (lumOf(v) < targetY) lo = mid else hi = mid
            best = v
        }
        val r = gam(best[0].coerceIn(0.0, 1.0)); val g = gam(best[1].coerceIn(0.0, 1.0)); val b = gam(best[2].coerceIn(0.0, 1.0))
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    /** نسبت کنتراست WCAG دو رنگ. */
    fun contrast(a: Int, b: Int): Double {
        fun y(x: Int) = lumOf(doubleArrayOf(lin((x shr 16) and 255), lin((x shr 8) and 255), lin(x and 255)))
        val ya = y(a); val yb = y(b)
        return (maxOf(ya, yb) + 0.05) / (minOf(ya, yb) + 0.05)
    }

    // ── نقش‌ها ──────────────────────────────────────────────────────────────

    /** همهٔ نقش‌های طرح رنگ به‌صورت ARGB (ترتیب نام‌ها مثل ColorScheme). */
    data class Roles(
        val primary: Int, val onPrimary: Int, val primaryContainer: Int, val onPrimaryContainer: Int, val inversePrimary: Int,
        val secondary: Int, val onSecondary: Int, val secondaryContainer: Int, val onSecondaryContainer: Int,
        val tertiary: Int, val onTertiary: Int, val tertiaryContainer: Int, val onTertiaryContainer: Int,
        val background: Int, val onBackground: Int, val surface: Int, val onSurface: Int,
        val surfaceVariant: Int, val onSurfaceVariant: Int, val inverseSurface: Int, val inverseOnSurface: Int,
        val error: Int, val onError: Int, val errorContainer: Int, val onErrorContainer: Int,
        val outline: Int, val outlineVariant: Int, val surfaceBright: Int, val surfaceDim: Int,
        val surfaceContainerLowest: Int, val surfaceContainerLow: Int, val surfaceContainer: Int,
        val surfaceContainerHigh: Int, val surfaceContainerHighest: Int
    )

    /** نقش‌های روز/شب از رنگ پایه؛ [black] = شب مشکی خالص (AMOLED). */
    fun roles(seedArgb: Int, dark: Boolean, black: Boolean = false): Roles = roles(palettes(seedArgb), dark, black)

    fun roles(p: Palettes, dark: Boolean, black: Boolean = false): Roles {
        val n = p.neutral; val nv = p.neutralVariant
        return if (!dark) Roles(
            primary = p.primary.tone(40), onPrimary = p.primary.tone(100), primaryContainer = p.primary.tone(90),
            onPrimaryContainer = p.primary.tone(25), inversePrimary = p.primary.tone(80),
            secondary = p.secondary.tone(40), onSecondary = p.secondary.tone(100), secondaryContainer = p.secondary.tone(90),
            onSecondaryContainer = p.secondary.tone(25),
            tertiary = p.tertiary.tone(40), onTertiary = p.tertiary.tone(100), tertiaryContainer = p.tertiary.tone(90),
            onTertiaryContainer = p.tertiary.tone(25),
            background = n.tone(98), onBackground = n.tone(10), surface = n.tone(98), onSurface = n.tone(10),
            surfaceVariant = nv.tone(90), onSurfaceVariant = nv.tone(30), inverseSurface = n.tone(20), inverseOnSurface = n.tone(95),
            error = p.error.tone(40), onError = p.error.tone(100), errorContainer = p.error.tone(90), onErrorContainer = p.error.tone(25),
            outline = nv.tone(50), outlineVariant = nv.tone(80), surfaceBright = n.tone(98), surfaceDim = n.tone(87),
            surfaceContainerLowest = n.tone(100), surfaceContainerLow = n.tone(96), surfaceContainer = n.tone(94),
            surfaceContainerHigh = n.tone(92), surfaceContainerHighest = n.tone(90)
        ) else Roles(
            primary = p.primary.tone(80), onPrimary = p.primary.tone(20), primaryContainer = p.primary.tone(30),
            onPrimaryContainer = p.primary.tone(90), inversePrimary = p.primary.tone(40),
            secondary = p.secondary.tone(80), onSecondary = p.secondary.tone(20), secondaryContainer = p.secondary.tone(30),
            onSecondaryContainer = p.secondary.tone(90),
            tertiary = p.tertiary.tone(80), onTertiary = p.tertiary.tone(20), tertiaryContainer = p.tertiary.tone(30),
            onTertiaryContainer = p.tertiary.tone(90),
            background = if (black) 0xFF000000.toInt() else n.tone(6), onBackground = n.tone(90),
            surface = if (black) 0xFF000000.toInt() else n.tone(6), onSurface = n.tone(90),
            surfaceVariant = nv.tone(30), onSurfaceVariant = nv.tone(80), inverseSurface = n.tone(90), inverseOnSurface = n.tone(20),
            error = p.error.tone(80), onError = p.error.tone(20), errorContainer = p.error.tone(30), onErrorContainer = p.error.tone(90),
            outline = nv.tone(60), outlineVariant = nv.tone(30), surfaceBright = n.tone(24),
            surfaceDim = if (black) 0xFF000000.toInt() else n.tone(6),
            surfaceContainerLowest = if (black) 0xFF000000.toInt() else n.tone(4),
            surfaceContainerLow = n.tone(if (black) 6 else 10), surfaceContainer = n.tone(if (black) 9 else 12),
            surfaceContainerHigh = n.tone(if (black) 14 else 17), surfaceContainerHighest = n.tone(if (black) 19 else 22)
        )
    }

    /** آیا دو رنگ فام نزدیک دارند؟ (برای آزمون‌ها) */
    fun hueDistance(a: Int, b: Int): Double { val d = abs(oklch(a).third - oklch(b).third) % 360.0; return if (d > 180) 360 - d else d }
}
