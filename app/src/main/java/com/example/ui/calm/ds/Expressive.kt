package com.example.ui.calm.ds

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.calm.reading.ArabicAwareText as Text
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  کیت Material 3 Expressive (سبک رابط پیکسل، اندروید ۱۶/۱۷) — ساخته‌شده روی material3 فعلی
 * ─────────────────────────────────────────────────────────────────────────────
 *  اجزایی که در نسخهٔ فعلی material3 نیستند اینجا بازسازی شده‌اند:
 *   • شکل‌های Expressive: کپسول، «کوکی» (دندانه‌دار)، گوشه‌های افزوده؛ تغییر شکل با لمس (shape morph).
 *   • نشانگر پیشرفت موجی (خطی و دایره‌ای) با فاصله و نقطهٔ پایان.
 *   • گروه دکمه‌های به‌هم‌چسبیده (connected button group) و ردیف تب کپسولی بی‌بُرش.
 *   • نوار بالای صفحهٔ بزرگ (عنوان درشت پیکسلی) و کلید با تیک داخل دستگیره.
 *  همه با «کاهش حرکت» بی‌حرکت می‌شوند.
 */
object Expressive {
    val cornerFull = RoundedCornerShape(percent = 50)
    val extraSmall = 4.dp
    val small = 8.dp
    val medium = 12.dp
    val large = 16.dp
    val largeIncreased = 20.dp
    val extraLarge = 28.dp
    val extraLargeIncreased = 32.dp
    val extraExtraLarge = 48.dp

    /** فنرهای حرکتی Expressive (مکانی سریع/پیش‌فرض و افکت). */
    fun <T> fastSpatial() = spring<T>(dampingRatio = 0.6f, stiffness = 800f)
    fun <T> defaultSpatial() = spring<T>(dampingRatio = 0.8f, stiffness = 380f)
    fun <T> effects() = spring<T>(dampingRatio = 1f, stiffness = 1600f)
}

/** «کاهش حرکت» فعال است؟ */
@Composable
private fun motionOff(): Boolean = !com.example.ui.calm.transitionsEnabled()

/**
 * شکل «کوکی» Expressive: دایرهٔ دندانه‌دار نرم با [lobes] برآمدگی (برای آیکون‌های تأکیدی و حالت خالی).
 */
fun cookieShape(lobes: Int = 9, depth: Float = 0.08f): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f; val cy = size.height / 2f
    val r = min(cx, cy)
    val steps = 180
    for (i in 0..steps) {
        val t = (i.toFloat() / steps) * 2f * PI.toFloat()
        val rr = r * (1f - depth + depth * cos(lobes * t))
        val x = cx + rr * cos(t - PI.toFloat() / 2f)
        val y = cy + rr * sin(t - PI.toFloat() / 2f)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/**
 * شکل گوشه‌گردی که با لمس «تغییر شکل» می‌دهد (Expressive shape morph): در حالت عادی [rest]، هنگام فشار [pressed].
 */
@Composable
fun rememberMorphShape(interaction: MutableInteractionSource, rest: Dp, pressed: Dp): Shape {
    val isPressed by interaction.collectIsPressedAsState()
    val off = motionOff()
    val r by animateDpAsState(
        targetValue = if (isPressed && !off) pressed else rest,
        animationSpec = if (off) tween(0) else Expressive.fastSpatial(),
        label = "morph"
    )
    return RoundedCornerShape(r)
}

/** فشار Expressive: کوچک‌شدن فنری کشسان (فقط مرحلهٔ رسم). */
@Composable
fun Modifier.expressivePress(interaction: MutableInteractionSource, amount: Float = 0.96f): Modifier {
    val isPressed by interaction.collectIsPressedAsState()
    val off = motionOff()
    val s by animateFloatAsState(if (isPressed && !off) amount else 1f, Expressive.fastSpatial(), label = "xpress")
    return this.graphicsLayer { scaleX = s; scaleY = s }
}

/**
 * نشانگر پیشرفت خطی Expressive: بخش پرشده موجی (موج آرام و متحرک)، فاصلهٔ کوچک، ریل گرد و نقطهٔ پایان.
 * در RTL از راست پر می‌شود. «کاهش حرکت» ← موج ایستا.
 */
@Composable
fun WavyProgress(
    fraction: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    thickness: Dp = 4.dp,
    wavy: Boolean = true,
    height: Dp = 10.dp
) {
    val off = motionOff()
    val f by animateFloatAsState(
        fraction.coerceIn(0f, 1f),
        if (off) tween(0) else Expressive.defaultSpatial(),
        label = "wavyProgress"
    )
    val phase = if (wavy && !off) {
        val t = rememberInfiniteTransition(label = "wave")
        t.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "phase")
    } else null
    Canvas(modifier.fillMaxWidth().height(maxOf(height, thickness))) {
        val sw = thickness.toPx()
        val w = size.width; val cy = size.height / 2f
        val rtl = layoutDirection == LayoutDirection.Rtl
        fun x(p: Float) = if (rtl) w - p else p
        val gap = sw * 1.2f
        val filled = (w * f)
        val amp = if (wavy && filled > sw * 3) (size.height / 2f - sw / 2f).coerceAtLeast(0f) * 0.9f else 0f
        val wl = 26.dp.toPx()
        val ph = (phase?.value ?: 0f) * wl
        // ریل
        val trackStart = (filled + gap).coerceAtMost(w)
        if (trackStart < w - sw / 2) {
            drawLine(trackColor, Offset(x(trackStart + sw / 2), cy), Offset(x(w - sw / 2), cy), sw, StrokeCap.Round)
            // نقطهٔ پایان (stop indicator)
            drawCircle(color, sw / 2f, Offset(x(w - sw / 2), cy))
        }
        if (filled > 0f) {
            if (amp <= 0.5f) {
                drawLine(color, Offset(x(sw / 2), cy), Offset(x((filled - sw / 2).coerceAtLeast(sw / 2)), cy), sw, StrokeCap.Round)
            } else {
                val path = Path()
                var p = sw / 2
                val end = filled - sw / 2
                path.moveTo(x(p), cy + amp * sin(((p + ph) / wl) * 2f * PI.toFloat()))
                while (p < end) {
                    p = (p + 2f).coerceAtMost(end)
                    path.lineTo(x(p), cy + amp * sin(((p + ph) / wl) * 2f * PI.toFloat()))
                }
                drawPath(path, color, style = Stroke(sw, cap = StrokeCap.Round))
            }
        }
    }
}

/** نشانگر پیشرفت دایره‌ای Expressive: قوس موجی با فاصله از ریل؛ برچسب اختیاری وسط. */
@Composable
fun WavyRing(
    fraction: Float,
    size: Dp = 56.dp,
    stroke: Dp = 5.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    label: String? = null,
    labelColor: Color = MaterialTheme.colorScheme.onSurface,
    wavy: Boolean = true,
    modifier: Modifier = Modifier
) {
    val off = motionOff()
    val f by animateFloatAsState(fraction.coerceIn(0f, 1f), if (off) tween(0) else Expressive.defaultSpatial(), label = "wavyRing")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val sw = stroke.toPx()
            val amp = if (wavy && this.size.minDimension > 40.dp.toPx()) sw * 0.45f else 0f
            val r = this.size.minDimension / 2f - sw / 2f - amp
            val c = center
            val gapDeg = if (f in 0.001f..0.999f) (sw * 1.6f / r) * 180f / PI.toFloat() else 0f
            val sweep = 360f * f
            // ریل (بقیهٔ دایره)
            if (f < 1f) {
                drawArc(trackColor, -90f + sweep + gapDeg, (360f - sweep - 2 * gapDeg).coerceAtLeast(0f), false,
                    Offset(c.x - r, c.y - r), androidx.compose.ui.geometry.Size(2 * r, 2 * r), style = Stroke(sw, cap = StrokeCap.Round))
            }
            if (f > 0f) {
                if (amp == 0f) {
                    drawArc(color, -90f, sweep, false, Offset(c.x - r, c.y - r), androidx.compose.ui.geometry.Size(2 * r, 2 * r), style = Stroke(sw, cap = StrokeCap.Round))
                } else {
                    val path = Path()
                    val n = (sweep * 2).toInt().coerceAtLeast(2)
                    val waves = 12f
                    for (i in 0..n) {
                        val a = (-90f + sweep * i / n) * PI.toFloat() / 180f
                        val rr = r + amp * sin(a * waves)
                        val px = c.x + rr * cos(a); val py = c.y + rr * sin(a)
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    drawPath(path, color, style = Stroke(sw, cap = StrokeCap.Round))
                }
            }
        }
        if (label != null) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = labelColor, maxLines = 1)
        }
    }
}

/**
 * گروه دکمه‌های به‌هم‌چسبیده (Expressive connected button group): گزینه‌ها هم‌عرض با فاصلهٔ ۲dp،
 * گوشه‌های بیرونی کپسولی، داخلی ۸dp؛ گزینهٔ انتخاب‌شده پر و کاملاً گرد می‌شود (تغییر شکل فنری).
 * اگر جا کم باشد (فونت درشت یا ۵ گزینه به بالا) دو ردیف می‌شود تا هیچ برچسبی بریده نشود.
 */
@Composable
fun ConnectedButtonGroup(
    options: List<String>,
    selected: Int,
    modifier: Modifier = Modifier,
    tagPrefix: String? = null,
    onSelect: (Int) -> Unit
) {
    val c = MaterialTheme.colorScheme
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    val haptic = com.example.ui.calm.rememberHaptic()
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val longest = options.maxOfOrNull { it.length } ?: 0
        val per = maxWidth / options.size.coerceAtLeast(1)
        val needPerChar = 9.dp * fontScale
        val twoRows = options.size >= 4 && (per < needPerChar * longest + 24.dp)
        val rows = if (twoRows) options.indices.chunked((options.size + 1) / 2) else listOf(options.indices.toList())
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    row.forEachIndexed { pos, i ->
                        val sel = i == selected
                        val first = pos == 0; val last = pos == row.lastIndex
                        val off = motionOff()
                        val inner by animateDpAsState(if (sel) 24.dp else 8.dp, if (off) tween(0) else Expressive.fastSpatial(), label = "cbg")
                        // RTL: «اول» سمت راست است؛ RoundedCornerShape خودش start/end را برعکس می‌کند.
                        val shape = RoundedCornerShape(
                            topStart = if (first) 24.dp else inner, bottomStart = if (first) 24.dp else inner,
                            topEnd = if (last) 24.dp else inner, bottomEnd = if (last) 24.dp else inner
                        )
                        val interaction = remember { MutableInteractionSource() }
                        Box(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .expressivePress(interaction, 0.97f)
                                .clip(shape)
                                .background(if (sel) c.primary else c.surfaceContainerHighest)
                                .clickable(interactionSource = interaction, indication = androidx.compose.foundation.LocalIndication.current, role = Role.RadioButton) {
                                    if (!sel) { haptic(); onSelect(i) }
                                }
                                .semantics { this.selected = sel; contentDescription = options[i] + if (sel) "، انتخاب‌شده" else "" }
                                .then(if (tagPrefix != null) Modifier.testTag("${tagPrefix}_$i") else Modifier)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (sel) {
                                    Icon(Icons.Filled.Check, null, tint = c.onPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(
                                    options[i],
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (sel) c.onPrimary else c.onSurfaceVariant,
                                    maxLines = 2,
                                    textAlign = TextAlign.Center,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * ردیف تب کپسولی Expressive (برای بخش‌های بالای صفحه): هر تب به اندازهٔ متن خودش، بدون بریدن؛
 * اگر جا نشود افقی می‌لغزد. تب انتخاب‌شده کپسول پر ظرف رنگ دوم با فنر.
 */
@Composable
fun PillTabRow(
    labels: List<String>,
    selected: Int,
    modifier: Modifier = Modifier,
    icons: List<ImageVector?>? = null,
    tagPrefix: String? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    onSelect: (Int) -> Unit
) {
    val c = MaterialTheme.colorScheme
    val haptic = com.example.ui.calm.rememberHaptic()
    val scroll = rememberScrollState()
    Row(
        modifier
            .fillMaxWidth()
            .horizontalScroll(scroll)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        labels.forEachIndexed { i, label ->
            val sel = i == selected
            val interaction = remember { MutableInteractionSource() }
            val off = motionOff()
            val bg by androidx.compose.animation.animateColorAsState(
                if (sel) c.secondaryContainer else c.surfaceContainerHigh, if (off) tween(0) else tween(220), label = "tabBg"
            )
            Row(
                Modifier
                    .heightIn(min = 44.dp)
                    .expressivePress(interaction)
                    .clip(rememberMorphShape(interaction, 22.dp, 12.dp))
                    .background(bg)
                    .clickable(interactionSource = interaction, indication = androidx.compose.foundation.LocalIndication.current, role = Role.Tab) {
                        if (!sel) { haptic(); onSelect(i) }
                    }
                    .semantics { this.selected = sel }
                    .then(if (tagPrefix != null) Modifier.testTag("${tagPrefix}_$i") else Modifier)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val ic = icons?.getOrNull(i)
                if (ic != null) {
                    Icon(ic, null, tint = if (sel) c.onSecondaryContainer else c.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                    color = if (sel) c.onSecondaryContainer else c.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * نوار بالای صفحهٔ بزرگ به سبک پیکسل (حالت باز LargeTopAppBar): دکمهٔ بازگشت تُنال و کنش‌ها در یک ردیف ۶۴dp،
 * زیرش عنوان درشت و پررنگ (Expressive emphasized). داخل فهرست قرار می‌گیرد و با آن بالا می‌رود؛ وقتی عنوان زیر لبهٔ بالا
 * رفت، [CollapsingTitleHost] نوار جمع‌شدهٔ کوچک (بازگشت + عنوان یک‌خطی) را بالای صفحه سنجاق می‌کند.
 */
@Composable
fun LargeTitleBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val haptic = com.example.ui.calm.rememberHaptic()
    Column(modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        if (onBack != null || actions != null) {
            Row(
                Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = { haptic(); onBack() },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = c.surfaceContainerHigh, contentColor = c.onSurface),
                        modifier = Modifier.size(48.dp).testTag("back_button")
                    ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت") }
                }
                Spacer(Modifier.weight(1f))
                actions?.invoke()
            }
        } else Spacer(Modifier.height(24.dp))
        Text(
            title,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = c.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            // collapsing: once this title scrolls under the top edge, the host pins a compact bar with it
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp).reportCollapse(title, onBack)
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}

/** کلید Expressive: دستگیرهٔ بزرگ با تیک داخلش در حالت روشن. */
@Composable
fun ExpressiveSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val c = MaterialTheme.colorScheme
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier,
        thumbContent = if (checked) {
            { Icon(Icons.Filled.Check, null, modifier = Modifier.size(SwitchDefaults.IconSize), tint = c.onPrimaryContainer) }
        } else null,
        colors = SwitchDefaults.colors(
            checkedThumbColor = c.onPrimary, checkedTrackColor = c.primary, checkedIconColor = c.onPrimaryContainer,
            uncheckedThumbColor = c.outline, uncheckedTrackColor = c.surfaceContainerHighest, uncheckedBorderColor = c.outline
        )
    )
}

/** نشان آیکون Expressive داخل شکل کوکی (برای حالت خالی، سرتیتر بخش‌های تأکیدی). */
@Composable
fun CookieIcon(
    icon: ImageVector,
    size: Dp = 72.dp,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    content: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier
) {
    val shape = remember { cookieShape() }
    Box(modifier.size(size).clip(shape).background(container), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = content, modifier = Modifier.size(size * 0.44f))
    }
}

/** حالت خالی Expressive: کوکی تُنال، عنوان پررنگ، توضیح، دکمهٔ اختیاری. */
@Composable
fun ExpressiveEmptyState(
    title: String,
    message: String? = null,
    icon: ImageVector = Icons.Outlined.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CookieIcon(icon, size = 88.dp, container = c.secondaryContainer, content = c.onSecondaryContainer)
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.onSurface, textAlign = TextAlign.Center)
        if (!message.isNullOrBlank()) {
            Text(message, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        if (actionLabel != null && onAction != null) {
            androidx.compose.material3.FilledTonalButton(onClick = onAction, shape = Expressive.cornerFull, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(actionLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** سطح تُنال گروهی (کارت Expressive) با گوشهٔ ۲۴ و رنگ surfaceContainer. */
@Composable
fun TonalSurface(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    shape: Shape = RoundedCornerShape(24.dp),
    content: @Composable () -> Unit
) {
    Surface(modifier = modifier, shape = shape, color = color, tonalElevation = 0.dp, shadowElevation = 0.dp, content = content)
}

/** آیا رنگ‌ها تیره‌اند؟ */
@Composable
fun isDarkScheme(): Boolean = MaterialTheme.colorScheme.surface.red + MaterialTheme.colorScheme.surface.green + MaterialTheme.colorScheme.surface.blue < 1.5f

@Suppress("unused")
private val keepCircle = CircleShape

/**
 * پیام پایین صفحه (snackbar) Expressive: سطح وارونه، گوشهٔ ۱۶، متن پررنگ‌تر و دکمهٔ کنش به رنگ اصلی وارونه.
 */
@Composable
fun ExpressiveSnackbarHost(state: androidx.compose.material3.SnackbarHostState, modifier: Modifier = Modifier) {
    androidx.compose.material3.SnackbarHost(state, modifier) { data ->
        val c = MaterialTheme.colorScheme
        androidx.compose.material3.Snackbar(
            snackbarData = data,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            containerColor = c.inverseSurface,
            contentColor = c.inverseOnSurface,
            actionColor = c.inversePrimary,
            dismissActionContentColor = c.inverseOnSurface
        )
    }
}

/**
 * برگهٔ پایین Expressive (به‌جای پنجرهٔ وسط صفحه برای فرم‌ها): گوشهٔ بالای ۳۲، دستگیره، عنوان درشت پررنگ،
 * محتوا و ردیف دکمه‌ها (اصلی کپسول پر، دوم متنی) در پایین.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveSheet(
    title: String,
    onDismiss: () -> Unit,
    confirmLabel: String? = null,
    onConfirm: (() -> Unit)? = null,
    confirmEnabled: Boolean = true,
    dismissLabel: String? = "انصراف",
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val c = MaterialTheme.colorScheme
    val state = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = c.surfaceContainerLow,
        contentColor = c.onSurface
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
                .androidxImeAndNav(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = c.onSurface)
            content()
            if (confirmLabel != null || dismissLabel != null) {
                Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                    if (dismissLabel != null) {
                        androidx.compose.material3.TextButton(onClick = onDismiss, shape = Expressive.cornerFull, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(dismissLabel, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    if (confirmLabel != null && onConfirm != null) {
                        androidx.compose.material3.Button(onClick = onConfirm, enabled = confirmEnabled, shape = Expressive.cornerFull, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(confirmLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.androidxImeAndNav(): Modifier = this.imePadding()

/** رنگ‌های فیلد متنی Expressive (کادر نرم، ظرف تُنال). */
@Composable
fun expressiveFieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    unfocusedBorderColor = Color.Transparent,
    focusedBorderColor = MaterialTheme.colorScheme.primary
)

/** شکل فیلد متنی Expressive. */
val ExpressiveFieldShape = RoundedCornerShape(16.dp)
