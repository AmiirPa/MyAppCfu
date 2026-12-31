package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.calm.ds.Minimal
import com.example.ui.calm.ds.Motion
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.reading.ArabicAwareText as Text
import com.example.ui.theme.rememberUiPrefs
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
 * سیستم طراحی یکپارچه، مینیمال و تمیز Material 3:
 * - کارت‌های سفید/تُنال سبک بدون سایه و گرادیان تزئینی، با خط حاشیهٔ بسیار ظریف.
 * - تمرکز کامل روی تایپوگرافی خوانای فارسی، سلسله‌مراتب واضح و فضای تنفس مناسب.
 */

val ScreenPadding: androidx.compose.ui.unit.Dp get() = com.example.ui.calm.ds.CompactUi.pick(20.dp, 10.dp)

val LocalTransitionsEnabled = compositionLocalOf<Boolean?> { null }
val LocalHapticsEnabled = compositionLocalOf<Boolean?> { null }
val LocalDensityFactor = compositionLocalOf<Float?> { null }

/** فاصلهٔ درونی کارت‌ها: «آرام» و «فقط متن» همان تنظیم قبلی؛ «فشرده» کمتر و «کارت بزرگ» بیشتر («ظاهر و چیدمان»). */
@Composable
fun densityFactor(): Float {
    LocalDensityFactor.current?.let { return it }
    val look = LocalAppLook.current
    return if (look == AppLook.CALM || look == AppLook.TEXT_ONLY) rememberUiPrefs().density.factor else look.cardPadding
}

@Composable
fun transitionsEnabled(): Boolean =
    LocalTransitionsEnabled.current ?: (rememberUiPrefs().transitionMotion && !com.example.ui.calm.art.reduceMotion())

@Composable
fun rememberHaptic(): () -> Unit {
    val haptic = LocalHapticFeedback.current
    val enabled = LocalHapticsEnabled.current ?: rememberUiPrefs().hapticsEnabled
    return remember(haptic, enabled) {
        { if (enabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    }
}

@Composable
@ReadOnlyComposable
private fun PaddingValues.scaled(f: Float): PaddingValues {
    if (f == 1f) return this
    val ld = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(ld) * f,
        end = calculateEndPadding(ld) * f,
        top = calculateTopPadding() * f,
        bottom = calculateBottomPadding() * f
    )
}

fun Modifier.pressScale(interaction: InteractionSource, amount: Float = 0.978f): Modifier =
    this.then(PressScaleElement(interaction, amount))

private data class PressScaleElement(
    val interaction: InteractionSource,
    val pressedScale: Float
) : ModifierNodeElement<PressScaleNode>() {
    override fun create(): PressScaleNode = PressScaleNode(interaction, pressedScale)
    override fun update(node: PressScaleNode) {
        node.updateInteraction(interaction, pressedScale)
    }
    override fun InspectorInfo.inspectableProperties() {
        name = "pressScale"
        properties["pressedScale"] = pressedScale
    }
}

private class PressScaleNode(
    private var interaction: InteractionSource,
    private var pressedScale: Float
) : Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {
    private val scale = Animatable(1f)
    private var collectJob: Job? = null
    private var animJob: Job? = null
    private val activePresses = ArrayList<PressInteraction.Press>(2)

    override val shouldAutoInvalidate: Boolean = false

    override fun onAttach() {
        startCollecting()
    }

    override fun onDetach() {
        collectJob?.cancel()
        animJob?.cancel()
        collectJob = null
        animJob = null
        activePresses.clear()
    }

    fun updateInteraction(newInteraction: InteractionSource, newScale: Float) {
        pressedScale = newScale
        if (interaction !== newInteraction) {
            interaction = newInteraction
            activePresses.clear()
            if (isAttached) startCollecting()
        }
    }

    private fun startCollecting() {
        collectJob?.cancel()
        collectJob = coroutineScope.launch {
            var isPressed = false
            interaction.interactions.collect { ev ->
                when (ev) {
                    is PressInteraction.Press -> activePresses.add(ev)
                    is PressInteraction.Release -> activePresses.remove(ev.press)
                    is PressInteraction.Cancel -> activePresses.remove(ev.press)
                }
                val now = activePresses.isNotEmpty()
                if (now != isPressed) {
                    isPressed = now
                    val enabled = currentValueOf(LocalTransitionsEnabled)
                        ?: (currentValueOf(com.example.ui.calm.art.LocalReduceMotionOverride) != true)
                    animJob?.cancel()
                    if (!enabled) {
                        if (scale.value != 1f) scale.snapTo(1f)
                    } else {
                        val target = if (now) pressedScale else 1f
                        animJob = launch {
                            scale.animateTo(
                                targetValue = target,
                                animationSpec = if (now) tween(85, easing = Motion.Emphasized) else Minimal.pressSpring()
                            )
                        }
                    }
                }
            }
        }
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            val s = scale.value
            if (s >= 0.999f) {
                placeable.place(0, 0)
            } else {
                placeable.placeWithLayer(0, 0) {
                    scaleX = s
                    scaleY = s
                }
            }
        }
    }
}

private object StaggerSeenCache {
    private const val MAX = 400
    private val seen = LinkedHashSet<Int>()

    @Synchronized
    fun claim(index: Int): Boolean {
        if (index in seen) return false
        seen.add(index)
        if (seen.size > MAX) seen.remove(seen.first())
        return true
    }
}

fun Modifier.staggerIn(index: Int): Modifier =
    this.then(StaggerInElement(index))

private data class StaggerInElement(val index: Int) : ModifierNodeElement<StaggerInNode>() {
    override fun create(): StaggerInNode = StaggerInNode(index)
    override fun update(node: StaggerInNode) {
        node.index = index
    }
    override fun InspectorInfo.inspectableProperties() {
        name = "staggerIn"
        properties["index"] = index
    }
}

private class StaggerInNode(var index: Int) :
    Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {
    private val progress = Animatable(1f)
    private var job: Job? = null

    override val shouldAutoInvalidate: Boolean = false

    override fun onAttach() {
        val enabled = currentValueOf(LocalTransitionsEnabled)
            ?: (currentValueOf(com.example.ui.calm.art.LocalReduceMotionOverride) != true)
        if (!enabled || !StaggerSeenCache.claim(index)) return
        job?.cancel()
        job = coroutineScope.launch {
            progress.snapTo(0f)
            val delayMs = index.coerceIn(0, 5) * 24L
            if (delayMs > 0L) delay(delayMs)
            progress.animateTo(
                1f,
                spring(dampingRatio = 0.86f, stiffness = 420f)
            )
        }
    }

    override fun onDetach() {
        job?.cancel()
        job = null
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            val p = progress.value
            if (p >= 0.999f) {
                placeable.place(0, 0)
            } else {
                placeable.placeWithLayer(0, 0) {
                    alpha = 0.18f + 0.82f * p
                    translationY = (1f - p) * 12.dp.toPx()
                }
            }
        }
    }
}

fun LazyListScope.staggerItem(
    key: Any? = null,
    index: Int,
    content: @Composable LazyItemScope.() -> Unit
) {
    item(key = key) {
        val scope = this
        Column(Modifier.fillMaxWidth().staggerIn(index)) { scope.content() }
    }
}

@Composable
fun Modifier.shimmer(): Modifier {
    return this.background(MaterialTheme.colorScheme.surfaceContainerHigh)
}

@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, height: Dp = 16.dp) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(10.dp))
            .shimmer()
    )
}

@Composable
fun CalmCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    tonal: Boolean = false,
    accentBorder: Color? = null,
    contentPadding: PaddingValues = PaddingValues(Gap.l),
    content: @Composable ColumnScope.() -> Unit
) {
    // m28: default look = «معلم ۲۸» FancyCard (accent wash + side bar + tinted border)
    if (m28Look()) {
        M28CalmCard(modifier, onClick, tonal, accentBorder, contentPadding.scaled(densityFactor()), content)
        return
    }
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.red < 0.5f
    val flat = flatLook()
    val skin = LocalLookSkin.current
    val shape = if (flat) RoundedCornerShape(4.dp) else skin?.cardShape ?: RoundedCornerShape(Minimal.card)
    val haptic = rememberHaptic()

    val base = modifier.fillMaxWidth()
        .then(if (!flat && skin != null && skin.cardShadow > 0.dp && !com.example.ui.calm.ds.CompactUi.on) Modifier.shadow(skin.cardShadow, shape, clip = false) else Modifier)
    val interactiveModifier = if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        val indication = LocalIndication.current
        base
            .minimalPress(interaction)
            .clip(shape)
            .clickable(interactionSource = interaction, indication = indication) {
                haptic()
                onClick()
            }
    } else {
        base.clip(shape)
    }

    val border = when {
        // visual-redesign: قاب هر ظاهر تازه (صفحهٔ کتاب: خط نازک کاغذی؛ کاشی نرم: بی‌قاب با سایهٔ نرم؛ پررنگ: قاب ۲dp)
        skin != null && skin.cardBorder == 0.dp && accentBorder == null -> null
        skin != null -> BorderStroke(
            skin.cardBorder,
            when {
                accentBorder != null -> accentBorder
                skin.kind == SkinKind.BOLD -> colors.outline
                tonal -> colors.primary.copy(alpha = 0.35f)
                else -> colors.outlineVariant
            }
        )
        accentBorder != null -> BorderStroke(1.dp, accentBorder.copy(alpha = if (isDark) 0.42f else 0.35f))
        tonal -> BorderStroke(hairline(), colors.primary.copy(alpha = if (isDark) 0.24f else 0.16f))
        else -> BorderStroke(hairline(), colors.outlineVariant.copy(alpha = if (isDark) 0.65f else 0.75f))
    }

    // «فقط متن»: بی زمینه و بی قاب؛ فقط یک خط نازک زیر هر بخش (قاب رنگی معنادار accentBorder می‌ماند)
    val divider = colors.outlineVariant.copy(alpha = if (isDark) 0.7f else 0.85f)
    Surface(
        modifier = if (flat) interactiveModifier.flatDivider(divider) else interactiveModifier,
        shape = shape,
        color = when {
            flat -> Color.Transparent
            skin != null && tonal -> colors.primaryContainer
            skin != null -> colors.surfaceContainerLowest
            tonal -> colors.primaryContainer.copy(alpha = if (isDark) 0.42f else 0.50f)
            isDark -> colors.surfaceContainerLow
            else -> colors.surfaceContainerLowest
        },
        shadowElevation = 0.dp,
        border = if (flat && accentBorder == null) null else border
    ) {
        Column(modifier = Modifier.padding(contentPadding.scaled(densityFactor())), content = content)
    }
}

/** «فقط متن»: خط جداکنندهٔ نازک زیر یک بخش بی‌قاب. */
@Composable
fun Modifier.flatDivider(color: Color): Modifier {
    val w = hairline()
    return this.drawBehind {
        val y = size.height - w.toPx() / 2f
        drawLine(color, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), strokeWidth = w.toPx().coerceAtLeast(1f))
    }
}

@Composable
fun Modifier.softShadow(isDark: Boolean, tonal: Boolean = false): Modifier = this

object Gap {
    // «حالت هانوفر»: همان فاصله‌ها، جمع‌وجور برای صفحهٔ ۲۴۰dp
    val xs: androidx.compose.ui.unit.Dp get() = com.example.ui.calm.ds.CompactUi.pick(4.dp, 3.dp)
    val s: androidx.compose.ui.unit.Dp get() = com.example.ui.calm.ds.CompactUi.pick(8.dp, 6.dp)
    val m: androidx.compose.ui.unit.Dp get() = com.example.ui.calm.ds.CompactUi.pick(12.dp, 8.dp)
    val l: androidx.compose.ui.unit.Dp get() = com.example.ui.calm.ds.CompactUi.pick(16.dp, 10.dp)
    val xl: androidx.compose.ui.unit.Dp get() = com.example.ui.calm.ds.CompactUi.pick(24.dp, 14.dp)
    val between: androidx.compose.ui.unit.Dp get() = com.example.ui.calm.ds.CompactUi.pick(12.dp, 8.dp)
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    if (m28Look()) { M28SectionHeader(title, modifier, action, onAction); return }
    val c = MaterialTheme.colorScheme
    val skin = LocalLookSkin.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = if (action != null) 8.dp else ScreenPadding, top = if (com.example.ui.calm.ds.CompactUi.on) 12.dp else if (skin != null) 26.dp else 22.dp, bottom = if (com.example.ui.calm.ds.CompactUi.on) 5.dp else if (skin != null) 10.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // visual-redesign: سرتیتر بخش هر ظاهر (نوار رنگی کوتاه در «پررنگ»، خط نازک تا لبه در «صفحهٔ کتاب»)
        if (skin?.kind == SkinKind.BOLD) {
            Box(Modifier.width(5.dp).height(20.dp).background(c.secondary))
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = title,
            style = if (skin != null) MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp) else MaterialTheme.typography.titleMedium,
            fontWeight = if (skin?.kind == SkinKind.BOLD) FontWeight.ExtraBold else FontWeight.Bold,
            color = if (skin?.kind == SkinKind.PAGE) c.primary else c.onBackground,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = when {
                skin?.kind == SkinKind.PAGE -> Modifier
                skin != null -> Modifier.weight(1f, fill = false)
                else -> Modifier.weight(1f)
            }
        )
        if (skin?.kind == SkinKind.PAGE) {
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f).height(1.dp).background(c.outlineVariant))
        } else if (skin != null) {
            Spacer(Modifier.weight(0.001f))
        }
        if (action != null && onAction != null) {
            androidx.compose.material3.TextButton(
                onClick = onAction,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier.heightIn(min = 36.dp)
            ) {
                Text(action, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun SectionAccentTick(modifier: Modifier = Modifier) {
    Box(
        modifier
            .width(3.dp)
            .height(16.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(MaterialTheme.colorScheme.primary)
    )
}

@Composable
fun GroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    CalmCard(
        modifier = modifier.padding(horizontal = ScreenPadding),
        contentPadding = PaddingValues(vertical = 4.dp),
        content = content
    )
}

internal val LocalInGroupCard = androidx.compose.runtime.staticCompositionLocalOf { false }

@Composable
fun GroupRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    tint: Color = MaterialTheme.colorScheme.primary,
    trailingText: String? = null,
    showChevron: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (LocalAppLook.current == AppLook.LARGE) 64.dp else 58.dp)
            .pressScale(interaction, 0.988f)
            .clickable(interactionSource = interaction, indication = LocalIndication.current) { haptic(); onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            leading != null -> {
                leading()
                Spacer(Modifier.width(Gap.m))
            }
            icon != null -> {
                // m28: duotone colour emblem (same as the subject folders) instead of the flat tinted box
                if (m28Look()) com.example.ui.m28.ColorEmblem(icon, readableAccent(tint), 40.dp)
                else SvgIconBox(icon = icon, tint = tint, size = 38.dp, iconSize = 20.dp)
                Spacer(Modifier.width(Gap.m))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (m28Look()) FontWeight.Bold else FontWeight.Medium,
                color = c.onSurface,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (!trailingText.isNullOrBlank()) {
            Spacer(Modifier.width(Gap.s))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelMedium,
                color = c.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 140.dp)
            )
        }
        if (showChevron) {
            Spacer(Modifier.width(Gap.xs))
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = c.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun GroupDivider(inset: Dp = 62.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = inset, end = 14.dp),
        thickness = hairline(),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    )
}

@Composable
fun ShortcutTile(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    val m28 = m28Look()
    CalmCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(14.dp), accentBorder = if (m28) tint else null) {
        if (m28) com.example.ui.m28.ColorEmblem(icon, tint, 40.dp)
        else Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(tint.copy(alpha = 0.11f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(Gap.m))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 4,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = color.copy(alpha = 0.11f),
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        border = if (m28Look()) BorderStroke(1.dp, color.copy(alpha = 0.35f)) else null,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ModernSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val m28 = m28Look()
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = if (m28) colors.primary else colors.onSurfaceVariant)
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = "پاک کردن جستجو", tint = colors.onSurfaceVariant)
                }
            }
        },
        singleLine = true,
        shape = if (m28) RoundedCornerShape(18.dp) else RoundedCornerShape(999.dp),
        // v74: m28 = Moalem28's header search field (BooksScreen / NotesHome): no fill, onBackground text, border and cursor
        colors = if (m28) OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.onBackground, unfocusedTextColor = colors.onBackground,
            focusedBorderColor = colors.onBackground, unfocusedBorderColor = colors.outline, cursorColor = colors.onBackground
        ) else OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.surfaceContainerLow,
            unfocusedContainerColor = colors.surfaceContainerLow,
            focusedBorderColor = colors.primary.copy(alpha = 0.7f),
            unfocusedBorderColor = colors.outlineVariant.copy(alpha = 0.7f)
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun MinimalDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = ScreenPadding),
        thickness = hairline(),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    )
}

@Composable
fun MinimalListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingText: String? = null,
    showChevron: Boolean = true,
    progress: Float? = null,
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val haptic = rememberHaptic()
    val f = densityFactor()
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction, 0.988f)
            .clickable(interactionSource = interaction, indication = LocalIndication.current) { haptic(); onClick() }
            .padding(horizontal = ScreenPadding, vertical = 14.dp * f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(14.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (progress != null) {
                Spacer(Modifier.height(8.dp))
                ThinProgress(progress, height = 4.dp)
            }
        }
        if (!trailingText.isNullOrBlank()) {
            Spacer(Modifier.width(10.dp))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 160.dp)
            )
        }
        if (showChevron) {
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun ScreenTitle(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    art: (@Composable (Modifier) -> Unit)? = null
) {
    if (m28Look()) {
        // m28: tab title = «معلم ۲۸» hero header (gradient, girih stars, accent rule)
        val artTrail: (@Composable () -> Unit)? = if (art != null) (@Composable { art(Modifier.size(52.dp)) }) else null
        val trail: (@Composable () -> Unit)? = trailing ?: artTrail
        M28Hero(title, subtitle, null, trail)
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing.invoke()
        }
    }
}

@Composable
fun BackHeader(title: String, subtitle: String? = null, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    if (m28Look()) { M28Hero(title, subtitle, { haptic(); onBack() }, trailing); return }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { haptic(); onBack() }) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceContainerLow)
                    .border(hairline(), colors.outlineVariant.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "بازگشت",
                    tint = colors.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    if (m28Look()) { M28SectionHeader(text, modifier, null, null); return }
    Text(
        text = text,
        modifier = modifier.padding(start = ScreenPadding, end = ScreenPadding, top = com.example.ui.calm.ds.CompactUi.pick(22.dp, 12.dp), bottom = com.example.ui.calm.ds.CompactUi.pick(8.dp, 5.dp)),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
fun ExpandableSection(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    initiallyExpanded: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    horizontalPadding: Dp = ScreenPadding,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by rememberSaveable(title) { mutableStateOf(initiallyExpanded) }
    val anim = transitionsEnabled()
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (anim) spring(dampingRatio = 0.78f, stiffness = 460f) else tween(0),
        label = "expandArrow"
    )
    CalmCard(modifier = modifier.padding(horizontal = horizontalPadding, vertical = 6.dp), contentPadding = PaddingValues(0.dp)) {
        val headerInteraction = remember { MutableInteractionSource() }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pressScale(headerInteraction, 0.988f)
                .clickable(interactionSource = headerInteraction, indication = LocalIndication.current) { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leading != null) { leading(); Spacer(Modifier.width(12.dp)) }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 4, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(
                Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) "بستن" else "باز کردن",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.graphicsLayer { rotationZ = rotation }
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = if (!anim) fadeIn(tween(0)) else expandVertically(spring(dampingRatio = 0.88f, stiffness = 420f)) + fadeIn(tween(220)),
            exit = if (!anim) fadeOut(tween(0)) else shrinkVertically(spring(dampingRatio = 0.92f, stiffness = 480f)) + fadeOut(tween(150))
        ) {
            Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp), content = content)
        }
    }
}

@Composable
fun ThinProgress(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 5.dp,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    if (m28Look()) { com.example.ui.m28.SmoothBar(fraction, color = barColor, modifier = modifier, height = height); return }
    val reduceMotion = !transitionsEnabled()
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (reduceMotion) tween(0) else tween(280, easing = Motion.Emphasized),
        label = "thinProgress"
    )
    val track = MaterialTheme.colorScheme.surfaceContainerHigh
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val r = size.height / 2f
        val radius = CornerRadius(r, r)
        drawRoundRect(color = track, cornerRadius = radius)
        if (animated > 0f) {
            val w = (size.width * animated).coerceAtLeast(size.height).coerceAtMost(size.width)
            val fillSize = Size(width = w, height = size.height)
            val left = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
            drawRoundRect(color = barColor, topLeft = Offset(left, 0f), size = fillSize, cornerRadius = radius)
        }
    }
}

@Composable
fun ProgressRing(
    fraction: Float,
    size: Dp = 56.dp,
    stroke: Dp = 5.dp,
    label: String? = null,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    if (m28Look()) {
        com.example.ui.m28.ProgressRing(fraction, modifier = Modifier.size(size), stroke = stroke, color = barColor, durationMs = 900) {
            if (label != null) Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
        }
        return
    }
    val track = MaterialTheme.colorScheme.surfaceContainerHigh
    val target = fraction.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = if (transitionsEnabled()) tween(300, easing = Motion.Emphasized) else tween(0),
        label = "ring"
    )
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = stroke.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animated > 0.005f) {
                drawArc(
                    color = barColor,
                    startAngle = -90f,
                    sweepAngle = animated * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun CalmRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    leading: (@Composable () -> Unit)? = null,
    trailingText: String? = null,
    showChevron: Boolean = true,
    progress: Float? = null,
    onClick: () -> Unit
) {
    val f = densityFactor()
    CalmCard(
        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp * f),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            when {
                leading != null -> { leading(); Spacer(Modifier.width(14.dp)) }
                icon != null -> { IconBubble(icon); Spacer(Modifier.width(14.dp)) }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (progress != null) {
                    Spacer(Modifier.height(8.dp))
                    ThinProgress(progress, height = 4.dp)
                }
            }
            if (trailingText != null) {
                Spacer(Modifier.width(10.dp))
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            if (showChevron) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun IconBubble(icon: ImageVector, size: Dp = 42.dp, tint: Color = MaterialTheme.colorScheme.primary) {
    if (m28Look()) { M28IconBox(icon, tint, size, size * 0.5f, circular = false); return }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.11f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
fun QuietNote(text: String, modifier: Modifier = Modifier) {
    if (m28Look()) {
        // v77: Moalem28 states — a loading line is its plain «در حال …» text (NotesScreens / HNote), a not-found / nothing-left
        // line is its illustrated EmptyState; any other note stays a quiet card.
        val loading = text.startsWith("در حال")
        val empty = !loading && (text.contains("پیدا نشد") || text.contains("نمانده") || text.contains("در دسترس نیست") || text.startsWith("هنوز"))
        if (loading) {
            Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = modifier.fillMaxWidth().padding(horizontal = ScreenPadding + 4.dp, vertical = 20.dp))
            return
        }
        if (empty) {
            com.example.ui.m28.EmptyState(Icons.Outlined.Inbox, text, "", MaterialTheme.colorScheme.primary, modifier.padding(horizontal = ScreenPadding))
            return
        }
        M28CalmCard(modifier.padding(horizontal = ScreenPadding, vertical = 10.dp), null, false, MaterialTheme.colorScheme.secondary, PaddingValues(horizontal = 18.dp, vertical = 16.dp)) {
            Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    Surface(
        shape = RoundedCornerShape(Minimal.card),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(hairline(), MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 10.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EmptyStateView(
    message: String,
    modifier: Modifier = Modifier,
    art: @Composable (Modifier) -> Unit = { m -> Icon(Icons.Outlined.Inbox, contentDescription = null, modifier = m, tint = MaterialTheme.colorScheme.primary) }
) {
    val c = MaterialTheme.colorScheme
    if (m28Look()) {
        com.example.ui.m28.EmptyState(Icons.Outlined.Inbox, message, "", c.primary, modifier.padding(horizontal = ScreenPadding))
        return
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(c.primary.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Inbox,
                contentDescription = null,
                tint = c.primary,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun HeroBanner(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    art: (@Composable (Modifier) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null
) {
    val c = MaterialTheme.colorScheme
    CalmCard(
        modifier = modifier,
        onClick = onClick,
        tonal = false,
        contentPadding = PaddingValues(18.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.onSurface)
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        }
        if (footer != null) {
            Spacer(Modifier.height(14.dp))
            footer()
        }
    }
}

@Composable
fun PrimaryAction(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    val interaction = remember { MutableInteractionSource() }
    androidx.compose.material3.Button(
        onClick = { haptic(); onClick() },
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier
            .heightIn(min = Minimal.buttonHeight)
            .minimalPress(interaction)
            .then(com.example.ui.keypad.keypadRing(LocalLookSkin.current?.buttonShape ?: Minimal.pill)),
        shape = LocalLookSkin.current?.buttonShape ?: Minimal.pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = c.primary,
            contentColor = c.onPrimary,
            disabledContainerColor = c.primary.copy(alpha = 0.38f),
            disabledContentColor = c.onPrimary.copy(alpha = 0.85f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        ButtonLabel(text, MaterialTheme.typography.titleMedium, FontWeight.SemiBold)
    }
}

fun Modifier.minimalPress(interaction: MutableInteractionSource): Modifier =
    pressScale(interaction, 0.978f)

@Composable
fun SecondaryAction(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val haptic = rememberHaptic()
    val interaction = remember { MutableInteractionSource() }
    androidx.compose.material3.FilledTonalButton(
        onClick = { haptic(); onClick() },
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier
            .heightIn(min = Minimal.buttonHeight)
            .minimalPress(interaction)
            .then(com.example.ui.keypad.keypadRing(LocalLookSkin.current?.buttonShape ?: Minimal.pill)),
        shape = LocalLookSkin.current?.buttonShape ?: Minimal.pill,
        border = if (LocalLookSkin.current?.kind == SkinKind.BOLD) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        ButtonLabel(text, MaterialTheme.typography.titleMedium, FontWeight.SemiBold)
    }
}

@Composable
fun readableAccent(color: Color): Color {
    val dark = MaterialTheme.colorScheme.background.red < 0.5f
    return if (dark) lerp(color, Color.White, 0.36f)
    else lerp(color, Color(0xFF334155), 0.18f)
}

object Tone {
    val primary: Color @Composable get() = MaterialTheme.colorScheme.primary
    val secondary: Color @Composable get() = MaterialTheme.colorScheme.secondary
    val tertiary: Color @Composable get() = MaterialTheme.colorScheme.tertiary
    val error: Color @Composable get() = MaterialTheme.colorScheme.error
    val neutral: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
}


/**
 * برچسب دکمه که هیچ‌وقت وسط کلمه نمی‌شکند («۳ ساع ت» در دکمه‌های باریکِ کنار هم، مثل «امروز چند ساعت وقت داری؟» و «توقف برنامه»
 * در برنامه‌ریز): اول در یک خط و تا ۷۵٪ کوچک می‌شود؛ اگر باز جا نشد، دو خط فقط سر فاصله‌ها، آن‌قدر کوچک که بلندترین کلمه کامل جا شود.
 */
@Composable
fun ButtonLabel(text: String, style: androidx.compose.ui.text.TextStyle, fontWeight: FontWeight? = null) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 24)
    val base = if (fontWeight != null) style.copy(fontWeight = fontWeight) else style
    androidx.compose.foundation.layout.BoxWithConstraints(contentAlignment = Alignment.Center) {
        val maxW = constraints.maxWidth
        val bounded = constraints.hasBoundedWidth && maxW > 0
        val fit = remember(text, maxW, base) {
            if (!bounded || !base.fontSize.isSp) ButtonLabelFit(1f, 3)
            else {
                fun w(t: String, k: Float) = measurer.measure(
                    t,
                    if (k == 1f) base else base.copy(fontSize = base.fontSize * k),
                    softWrap = false,
                    maxLines = 1
                ).size.width
                ButtonLabelFit.choose(text, maxW, ::w)
            }
        }
        val finalStyle = remember(base, fit.scale) {
            if (fit.scale == 1f || !base.fontSize.isSp) base
            else base.copy(
                fontSize = base.fontSize * fit.scale,
                lineHeight = if (base.lineHeight.isSp) base.lineHeight * fit.scale else base.lineHeight
            )
        }
        Text(
            text = text,
            style = finalStyle,
            maxLines = fit.lines,
            softWrap = fit.lines > 1,
            overflow = TextOverflow.Clip,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/** انتخاب اندازه و تعداد خط برچسب دکمه (منطق خالص، آزمون روی JVM). */
data class ButtonLabelFit(val scale: Float, val lines: Int) {
    companion object {
        fun choose(text: String, maxW: Int, width: (String, Float) -> Int): ButtonLabelFit {
            var k = 1f
            while (k > 0.75f && width(text, k) > maxW) k *= 0.93f
            if (width(text, k) <= maxW) return ButtonLabelFit(k, 1)
            val longest = text.split(' ', '\u00A0').filter { it.isNotEmpty() }.maxByOrNull { width(it, 1f) } ?: text
            k = 1f
            while (k > 0.5f && width(longest, k) > maxW) k *= 0.93f
            return ButtonLabelFit(k, 2)
        }
    }
}
