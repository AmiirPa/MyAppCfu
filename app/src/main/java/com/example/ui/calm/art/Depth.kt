package com.example.ui.calm.art

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAppThemeController

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  جعبه‌ابزار «عمق واقع‌گرایانه» (v7 — درخواست کاربر ۱۴۰۵/۰۹/۱۳: گرافیک واقعی‌تر)
 * ─────────────────────────────────────────────────────────────────────────────
 *   • grain: بافت دانه‌دار (نویز) روی گرادیان‌ها تا حالت «پلاستیکی» نداشته باشند
 *   • specular: نور بالایی (sheen) + لبهٔ پخ‌خورده (bevel) مثل شیشه/لاک
 *   • layeredShadow: سایهٔ دولایه (محیطی پهن + تماسی نزدیک زمین) در حالت روشن
 *   • frosted: سطح شیشهٔ مات (بدون blur واقعی تا روی API 24 هم کار کند)
 *   • pressDepth: ریزتعامل لمس — فرورفتن، کمی کج شدن و کم شدن سایه
 *   • parallax / floatBob: لایه‌های شناور با اختلاف منظر
 *  همه Modifier ساده‌اند (کامپایلر سبک) و با «کاهش حرکت» حرکت‌ها خاموش می‌شوند؛
 *  عمق ایستا (نور، سایه، بافت) همیشه می‌ماند.
 */

/** کاشی نویز ۹۶×۹۶ یک بار ساخته می‌شود و تکرار می‌شود. */
private object GrainTile {
    val bitmap: ImageBitmap by lazy {
        val n = 96
        val rnd = java.util.Random(1406)
        val px = IntArray(n * n) {
            val v = rnd.nextInt(256)
            val a = 10 + rnd.nextInt(28)
            (a shl 24) or (v shl 16) or (v shl 8) or v
        }
        android.graphics.Bitmap.createBitmap(px, n, n, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
    }
    val brush: ShaderBrush by lazy { ShaderBrush(ImageShader(bitmap, TileMode.Repeated, TileMode.Repeated)) }
}

/** بافت دانه‌دار روی محتوا. شدت پیش‌فرض بسیار کم است. */
// minimal-ui: بافت دانه‌دار حذف شد (سطح‌ها کاملاً تخت‌اند).
@Suppress("UNUSED_PARAMETER")
fun Modifier.grain(alpha: Float = 0.55f): Modifier = this

/** نور بالایی و لبهٔ پخ‌خورده (شیشه/لاک). */
// minimal-ui: نور لبه/براقی حذف شد.
@Suppress("UNUSED_PARAMETER")
fun Modifier.specular(corner: Dp, strength: Float = 1f): Modifier = this

/**
 * سایهٔ دولایه: سایهٔ محیطی سیستم + سایهٔ تماسی بیضی زیر سطح.
 * در حالت تیره سایه دیده نمی‌شود؛ آنجا از darkGlow استفاده کنید.
 */
// minimal-ui: بدون سایه.
@Suppress("UNUSED_PARAMETER")
fun Modifier.layeredShadow(shape: Shape, tint: Color, elevation: Dp = 12.dp, enabled: Boolean = true): Modifier = this

/** سطح شیشهٔ مات روی پس‌زمینه‌های رنگی (سفید شفاف + نور + لبه + دانه). */
// minimal-ui: شیشهٔ مات حذف شد؛ فقط یک سطح تخت خنثی.
@Suppress("UNUSED_PARAMETER")
fun Modifier.frosted(corner: Dp, alpha: Float = 0.16f): Modifier = this

/**
 * ریزتعامل لمس: فرورفتن نرم، کج شدن جزئی رو به نور و کم شدن سایه.
 * با «کاهش حرکت» هیچ اثری ندارد.
 */
// minimal-ui: بدون کج‌شدن/فرورفتن سه‌بعدی.
@Suppress("UNUSED_PARAMETER")
fun Modifier.pressDepth(interaction: MutableInteractionSource, amount: Float = 0.965f): Modifier = this

/** لایهٔ اختلاف منظر: offset فقط در مرحلهٔ لایه/رسم خوانده می‌شود (بدون بازترکیب). */
fun Modifier.parallax(factor: Float, offsetPx: () -> Float): Modifier = this.graphicsLayer {
    translationY = offsetPx() * factor
}

/** شناوری نرم بالا و پایین (فقط وقتی حرکت تزئینی روشن است). */
// minimal-ui: بدون شناوری تزئینی.
@Suppress("UNUSED_PARAMETER")
fun Modifier.floatBob(amplitude: Dp = 4.dp, periodMs: Int = 3600): Modifier = this
