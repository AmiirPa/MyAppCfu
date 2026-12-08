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
fun Modifier.grain(alpha: Float = 0.55f): Modifier = if (com.example.ui.theme.UiStyleState.minimal) this.grainMinimal(alpha = alpha) else this.grainClassic(alpha = alpha)

private fun Modifier.grainClassic(alpha: Float = 0.55f): Modifier = this.drawWithContent {
    drawContent()
    drawRect(GrainTile.brush, alpha = alpha.coerceIn(0f, 1f))
}

@Suppress("UNUSED_PARAMETER")
private fun Modifier.grainMinimal(alpha: Float = 0.55f): Modifier = this

/** نور بالایی و لبهٔ پخ‌خورده (شیشه/لاک). */
fun Modifier.specular(corner: Dp, strength: Float = 1f): Modifier = if (com.example.ui.theme.UiStyleState.minimal) this.specularMinimal(corner = corner, strength = strength) else this.specularClassic(corner = corner, strength = strength)

private fun Modifier.specularClassic(corner: Dp, strength: Float = 1f): Modifier = this.drawWithContent {
    drawContent()
    val r = corner.toPx()
    drawRoundRect(
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.20f * strength),
            0.42f to Color.White.copy(alpha = 0.04f * strength),
            0.43f to Color.Transparent,
            endY = size.height
        ),
        cornerRadius = CornerRadius(r)
    )
    val w = 1.dp.toPx()
    drawRoundRect(
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f * strength), Color.White.copy(alpha = 0.06f * strength), Color.Black.copy(alpha = 0.10f * strength))),
        topLeft = Offset(w / 2, w / 2),
        size = Size(size.width - w, size.height - w),
        cornerRadius = CornerRadius(r),
        style = Stroke(w)
    )
}

@Suppress("UNUSED_PARAMETER")
private fun Modifier.specularMinimal(corner: Dp, strength: Float = 1f): Modifier = this

/**
 * سایهٔ دولایه: سایهٔ محیطی سیستم + سایهٔ تماسی بیضی زیر سطح.
 * در حالت تیره سایه دیده نمی‌شود؛ آنجا از darkGlow استفاده کنید.
 */
fun Modifier.layeredShadow(shape: Shape, tint: Color, elevation: Dp = 12.dp, enabled: Boolean = true): Modifier = if (com.example.ui.theme.UiStyleState.minimal) this.layeredShadowMinimal(shape = shape, tint = tint, elevation = elevation, enabled = enabled) else this.layeredShadowClassic(shape = shape, tint = tint, elevation = elevation, enabled = enabled)

private fun Modifier.layeredShadowClassic(shape: Shape, tint: Color, elevation: Dp = 12.dp, enabled: Boolean = true): Modifier =
    if (!enabled) this else this
        .drawBehind {
            val h = size.height
            val cx = size.width / 2f
            val ry = (elevation.toPx() * 0.9f).coerceAtLeast(6f)
            val c = Offset(cx, h + ry * 0.25f)
            drawOval(
                Brush.radialGradient(listOf(tint.copy(alpha = 0.28f), Color.Transparent), c, size.width * 0.48f),
                topLeft = Offset(cx - size.width * 0.46f, h - ry * 0.6f),
                size = Size(size.width * 0.92f, ry * 1.7f)
            )
        }
        .shadow(elevation, shape, clip = false, ambientColor = tint.copy(alpha = 0.35f), spotColor = tint.copy(alpha = 0.45f))

@Suppress("UNUSED_PARAMETER")
private fun Modifier.layeredShadowMinimal(shape: Shape, tint: Color, elevation: Dp = 12.dp, enabled: Boolean = true): Modifier = this

/** سطح شیشهٔ مات روی پس‌زمینه‌های رنگی (سفید شفاف + نور + لبه + دانه). */
fun Modifier.frosted(corner: Dp, alpha: Float = 0.16f): Modifier = if (com.example.ui.theme.UiStyleState.minimal) this.frostedMinimal(corner = corner, alpha = alpha) else this.frostedClassic(corner = corner, alpha = alpha)

private fun Modifier.frostedClassic(corner: Dp, alpha: Float = 0.16f): Modifier = this
    .drawBehind {
        drawRoundRect(
            Brush.verticalGradient(listOf(Color.White.copy(alpha = alpha + 0.06f), Color.White.copy(alpha = alpha * 0.6f))),
            cornerRadius = CornerRadius(corner.toPx())
        )
    }
    .specular(corner, 0.7f)

@Suppress("UNUSED_PARAMETER")
private fun Modifier.frostedMinimal(corner: Dp, alpha: Float = 0.16f): Modifier = this

/**
 * ریزتعامل لمس: فرورفتن نرم، کج شدن جزئی رو به نور و کم شدن سایه.
 * با «کاهش حرکت» هیچ اثری ندارد.
 */
fun Modifier.pressDepth(interaction: MutableInteractionSource, amount: Float = 0.965f): Modifier = if (com.example.ui.theme.UiStyleState.minimal) this.pressDepthMinimal(interaction = interaction, amount = amount) else this.pressDepthClassic(interaction = interaction, amount = amount)

private fun Modifier.pressDepthClassic(interaction: MutableInteractionSource, amount: Float = 0.965f): Modifier = composed {
    val reduce = com.example.ui.calm.art.reduceMotion()
    val pressed by interaction.collectIsPressedAsState()
    val p by animateFloatAsState(
        targetValue = if (pressed && !reduce) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "pressDepth"
    )
    this.graphicsLayer {
        val s = 1f - (1f - amount) * p
        scaleX = s
        scaleY = s
        rotationX = 4f * p
        translationY = 2.dp.toPx() * p
        cameraDistance = 14f * density
    }
}

@Suppress("UNUSED_PARAMETER")
private fun Modifier.pressDepthMinimal(interaction: MutableInteractionSource, amount: Float = 0.965f): Modifier = this

/** لایهٔ اختلاف منظر: offset فقط در مرحلهٔ لایه/رسم خوانده می‌شود (بدون بازترکیب). */
fun Modifier.parallax(factor: Float, offsetPx: () -> Float): Modifier = this.graphicsLayer {
    translationY = offsetPx() * factor
}

/** شناوری نرم بالا و پایین (فقط وقتی حرکت تزئینی روشن است). */
fun Modifier.floatBob(amplitude: Dp = 4.dp, periodMs: Int = 3600): Modifier = if (com.example.ui.theme.UiStyleState.minimal) this.floatBobMinimal(amplitude = amplitude, periodMs = periodMs) else this.floatBobClassic(amplitude = amplitude, periodMs = periodMs)

private fun Modifier.floatBobClassic(amplitude: Dp = 4.dp, periodMs: Int = 3600): Modifier = composed {
    val t = rememberBreath(periodMs, still = 0.5f)
    this.graphicsLayer { translationY = (t.value - 0.5f) * 2f * amplitude.toPx() }
}

@Suppress("UNUSED_PARAMETER")
private fun Modifier.floatBobMinimal(amplitude: Dp = 4.dp, periodMs: Int = 3600): Modifier = this
