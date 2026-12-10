package ir.konkur.planner.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import java.util.concurrent.ConcurrentHashMap

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  Pixel «رنگ هماهنگ» برای رنگ‌های معنایی ثابت (نمودارهای آموزشی، نقشه‌ها، کارت‌های قدیمی)
 * ─────────────────────────────────────────────────────────────────────────────
 *  رنگی مثل «قرمز = خطا / سبز = درست» معنایش را نگه می‌دارد، ولی:
 *   • فامش حداکثر ۸ درجه به‌سوی رنگ اصلی طرح می‌چرخد (مثل Blend.harmonize در Material)؛
 *   • در حالت تیره تُنش وارونه می‌شود: زمینه‌های روشن → ظرف تیره (تُن ۱۵ تا ۳۲)، جوهر تیره → روشن (۷۰ تا ۹۲)،
 *     رنگ‌های پرغلظت (تأکید) → تُن ۷۲ تا ۸۸ با کمی غلظت کمتر؛ پس متن/زمینهٔ یک نمودار با هم وارونه می‌شوند و
 *     کنتراست حفظ می‌شود؛
 *   • خاکستری‌ها ته‌رنگ فام اصلی می‌گیرند (خنثی‌های Pixel)؛ پرده‌های نیمه‌شفاف سیاه/سفید دست نمی‌خورند.
 *  حالت (تیره/اصلی) یک State سراسری است که تم‌ها هنگام ترکیب می‌نویسند ([PxToneSync])، پس هر خواندن داخل
 *  Compose (و داخل Canvas) با عوض شدن تم دوباره کشیده می‌شود. بیرون از Compose هم قابل صدا زدن است.
 */
object PxTone {
    private var darkState by mutableStateOf(false)
    private var primaryState by mutableIntStateOf(0xFF4C6FB3.toInt())
    private val cache = ConcurrentHashMap<Long, Int>()

    val dark: Boolean get() = darkState
    val primary: Int get() = primaryState

    /** تم فعلی را ثبت کن (در ترکیب صدا زده می‌شود؛ فقط وقتی عوض شده می‌نویسد). */
    fun update(primary: Int, dark: Boolean) {
        if (primaryState != primary) primaryState = primary
        if (darkState != dark) darkState = dark
    }

    fun map(argb: Int): Int {
        val d = darkState
        val p = primaryState
        val key = (argb.toLong() and 0xFFFFFFFFL) or (if (d) 1L shl 32 else 0L) or ((p.toLong() and 0xFFFFFFL) shl 33)
        if (cache.size > 6000) cache.clear()
        return cache.getOrPut(key) { compute(argb, p, d) }
    }

    /** فقط فام (بدون وارونه‌سازی شب). */
    fun mapHue(argb: Int): Int {
        val p = primaryState
        val key = (argb.toLong() and 0xFFFFFFFFL) or (1L shl 58) or ((p.toLong() and 0xFFFFFFL) shl 33)
        if (cache.size > 6000) cache.clear()
        return cache.getOrPut(key) { compute(argb, p, false) }
    }

    /** ریاضی خالص (بدون State) برای آزمون‌ها. */
    fun compute(argb: Int, primary: Int, dark: Boolean): Int {
        val alpha = (argb ushr 24) and 0xFF
        val rgb = argb or (0xFF shl 24)
        val (_, c, h) = Tonal.oklch(rgb)
        val tone = Tonal.toneOf(rgb)
        val neutral = c < 0.012
        // پرده‌های سیاه/سفید نیمه‌شفاف (روی عکس/نمودار) همان می‌مانند
        if (neutral && alpha in 102..254) return argb
        val (_, pc, ph) = Tonal.oklch(primary or (0xFF shl 24))
        val hue: Double
        val chroma: Double
        if (neutral) {
            hue = if (pc >= 0.02) ph else h
            chroma = if (tone <= 0.5 || tone >= 99.5) 0.0 else 0.010
        } else {
            var diff = ph - h
            while (diff > 180) diff -= 360
            while (diff < -180) diff += 360
            hue = if (pc >= 0.02) (h + (diff * 0.3).coerceIn(-8.0, 8.0) + 360.0) % 360.0 else h
            chroma = if (c > 0.2) c * 0.92 else c
        }
        val accent = c >= 0.10
        val newTone = if (!dark) tone else when {
            accent -> (100.0 - tone * 0.5).coerceIn(72.0, 88.0)
            tone >= 75.0 -> (110.0 - tone).coerceIn(14.0, 32.0)
            tone <= 35.0 -> (100.0 - tone * 0.6).coerceIn(70.0, 92.0)
            else -> 62.0 + (tone - 35.0) * 0.3
        }
        val outChroma = if (dark && accent) chroma * 0.85 else chroma
        val out = if (!dark && neutral && (tone <= 0.5 || tone >= 99.5)) rgb else Tonal.solve(hue, outChroma, newTone)
        return (out and 0x00FFFFFF) or (alpha shl 24)
    }
}

/** رنگ معنایی ثابت، هماهنگ با طرح فعلی (روز/شب، رنگ اصلی). جایگزین `Color(0xAARRGGBB)` در صفحه‌ها. */
fun pxTone(argb: Long): Color = Color(PxTone.map(argb.toInt()))

/** همان [pxTone] برای لیترال‌های Int (رنگ‌های نیمه‌شفاف کوتاه مثل 0x33000000). */
fun pxTone(argb: Int): Color = Color(PxTone.map(argb))

/** تم این ترکیب را برای [pxTone] ثبت می‌کند؛ درست پس از ساخت ColorScheme صدا زده شود. */
@Composable
fun PxToneSync(scheme: ColorScheme) {
    PxTone.update(scheme.primary.toArgb(), scheme.surface.luminance() < 0.5f)
}

/**
 * فقط هماهنگ‌سازی فام (تُن دست نمی‌خورد) — برای رنگ‌هایی که کدشان خودش نسخهٔ روز/شب جدا دارد
 * (مثل `if (dark) … else …`)، تا دوباره وارونه نشوند.
 */
fun pxHue(argb: Long): Color = Color(PxTone.mapHue(argb.toInt()))

/** همان [pxHue] برای لیترال‌های Int. */
fun pxHue(argb: Int): Color = Color(PxTone.mapHue(argb))
