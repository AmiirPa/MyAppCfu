package com.example.justplanner.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/*
 * JustPlanner custom component kit (design kit design rules) — replaces the Material 3 Expressive alpha APIs the original
 * Planner used (ToggleButton, ButtonGroup, SplitButton, wavy progress, LoadingIndicator, ShortNavigationBar,
 * WideNavigationRail, MediumFloatingActionButton, MaterialExpressiveTheme/MotionScheme, *Emphasized type styles),
 * so the port builds on MyAppCfu's stable Compose BOM 2024.12.01 without any alpha dependency.
 *
 * Rules applied: 8–12dp corners (pill only for the nav bar / progress caps), true 1px hairlines, spring motion
 * (press 0.55/900, toggle 0.62/700, slide 0.72/480), progress numbers tween 700ms (never bounce), transform/alpha-only
 * animation via graphicsLayer, RTL aware (progress fills from the start edge), ≥48dp touch targets.
 */

object JpTokens {
    val CornerSm: Dp = 8.dp
    val CornerMd: Dp = 10.dp
    val CornerLg: Dp = 12.dp
    val InnerCorner: Dp = 4.dp
    val ButtonShape = RoundedCornerShape(10.dp)
    val CardShape = RoundedCornerShape(12.dp)
    val SegmentGap: Dp = 2.dp

    /** True 1 physical pixel. */
    @Composable
    fun hairline(): Dp = with(LocalDensity.current) { 1f.toDp() }
}

object JpSprings {
    fun <T> press() = spring<T>(dampingRatio = 0.55f, stiffness = 900f)
    fun <T> toggle() = spring<T>(dampingRatio = 0.62f, stiffness = 700f)
    fun <T> slide() = spring<T>(dampingRatio = 0.72f, stiffness = 480f)
}

/** Press feedback: scale 0.97 with a jelly spring, transform only. */
fun Modifier.jpPressScale(interactionSource: MutableInteractionSource, pressedScale: Float = 0.97f): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = JpSprings.press(),
        label = "jp_press"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

// ---------------------------------------------------------------- Typography (stable replacement for *Emphasized)

val Typography.displayLargeEmphasized: TextStyle get() = displayLarge.copy(fontWeight = FontWeight.ExtraBold)
val Typography.displayMediumEmphasized: TextStyle get() = displayMedium.copy(fontWeight = FontWeight.ExtraBold)
val Typography.displaySmallEmphasized: TextStyle get() = displaySmall.copy(fontWeight = FontWeight.ExtraBold)
val Typography.headlineLargeEmphasized: TextStyle get() = headlineLarge.copy(fontWeight = FontWeight.ExtraBold)
val Typography.headlineMediumEmphasized: TextStyle get() = headlineMedium.copy(fontWeight = FontWeight.ExtraBold)
val Typography.headlineSmallEmphasized: TextStyle get() = headlineSmall.copy(fontWeight = FontWeight.ExtraBold)
val Typography.titleLargeEmphasized: TextStyle get() = titleLarge.copy(fontWeight = FontWeight.ExtraBold)
val Typography.titleMediumEmphasized: TextStyle get() = titleMedium.copy(fontWeight = FontWeight.Bold)
val Typography.titleSmallEmphasized: TextStyle get() = titleSmall.copy(fontWeight = FontWeight.Bold)
val Typography.bodyLargeEmphasized: TextStyle get() = bodyLarge.copy(fontWeight = FontWeight.Medium)
val Typography.bodyMediumEmphasized: TextStyle get() = bodyMedium.copy(fontWeight = FontWeight.Medium)
val Typography.bodySmallEmphasized: TextStyle get() = bodySmall.copy(fontWeight = FontWeight.Medium)
val Typography.labelLargeEmphasized: TextStyle get() = labelLarge.copy(fontWeight = FontWeight.Bold)
val Typography.labelMediumEmphasized: TextStyle get() = labelMedium.copy(fontWeight = FontWeight.Bold)
val Typography.labelSmallEmphasized: TextStyle get() = labelSmall.copy(fontWeight = FontWeight.Bold)

// ---------------------------------------------------------------- Segmented toggle (replaces ToggleButton + ButtonGroup)

enum class JpSegmentPosition { Single, Leading, Middle, Trailing;
    companion object {
        fun of(index: Int, count: Int): JpSegmentPosition = when {
            count <= 1 -> Single
            index == 0 -> Leading
            index == count - 1 -> Trailing
            else -> Middle
        }
    }
}

@Immutable
data class JpToggleColors(
    val containerColor: Color,
    val contentColor: Color,
    val checkedContainerColor: Color,
    val checkedContentColor: Color,
    val borderColor: Color
)

object JpToggleDefaults {
    @Composable
    fun colors(
        containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        checkedContainerColor: Color = MaterialTheme.colorScheme.primary,
        checkedContentColor: Color = MaterialTheme.colorScheme.onPrimary,
        borderColor: Color = MaterialTheme.colorScheme.outlineVariant
    ) = JpToggleColors(containerColor, contentColor, checkedContainerColor, checkedContentColor, borderColor)
}

/**
 * One segment of a connected toggle row. Outer corners 10dp, inner corners 4dp; the checked segment springs to full
 * 10dp corners. Unchecked segments carry a 1px hairline border.
 */
@Composable
fun JpToggleChip(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    colors: JpToggleColors = JpToggleDefaults.colors(),
    position: JpSegmentPosition = JpSegmentPosition.Single,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val container by animateColorAsState(
        if (checked) colors.checkedContainerColor else colors.containerColor, tween(180), label = "jp_toggle_bg"
    )
    val contentColor by animateColorAsState(
        if (checked) colors.checkedContentColor else colors.contentColor, tween(180), label = "jp_toggle_fg"
    )
    val outer = JpTokens.CornerMd
    val innerTarget = if (checked) JpTokens.CornerMd else JpTokens.InnerCorner
    val inner by animateDpAsState(innerTarget, JpSprings.toggle(), label = "jp_toggle_corner")
    val shape = when (position) {
        JpSegmentPosition.Single -> RoundedCornerShape(outer)
        JpSegmentPosition.Leading -> RoundedCornerShape(topStart = outer, bottomStart = outer, topEnd = inner, bottomEnd = inner)
        JpSegmentPosition.Trailing -> RoundedCornerShape(topStart = inner, bottomStart = inner, topEnd = outer, bottomEnd = outer)
        JpSegmentPosition.Middle -> RoundedCornerShape(inner)
    }
    val hair = JpTokens.hairline()
    Row(
        modifier = modifier
            .jpPressScale(interaction)
            .clip(shape)
            .background(container)
            .border(hair, if (checked) Color.Transparent else colors.borderColor, shape)
            .toggleable(
                value = checked,
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onValueChange = onCheckedChange
            )
            .graphicsLayer { alpha = if (enabled) 1f else 0.4f }
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) { content() }
    }
}

// ---------------------------------------------------------------- Split action (replaces SplitButtonLayout)

@Composable
fun JpSplitButton(
    onClick: () -> Unit,
    menuExpanded: Boolean,
    onMenuExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    leadingModifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    trailingContainerColor: Color = containerColor,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    menuContentDescription: String,
    content: @Composable RowScope.() -> Unit
) {
    val leadInteraction = remember { MutableInteractionSource() }
    val trailInteraction = remember { MutableInteractionSource() }
    val outer = JpTokens.CornerMd
    val inner = JpTokens.InnerCorner
    val rotation by animateFloatAsState(if (menuExpanded) 180f else 0f, JpSprings.toggle(), label = "jp_split_arrow")
    Row(modifier = modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(JpTokens.SegmentGap)) {
        val leadShape = RoundedCornerShape(topStart = outer, bottomStart = outer, topEnd = inner, bottomEnd = inner)
        Row(
            modifier = Modifier
                .weight(1f)
                .then(leadingModifier)
                .heightIn(min = 48.dp)
                .jpPressScale(leadInteraction, 0.98f)
                .clip(leadShape)
                .background(containerColor)
                .clickable(interactionSource = leadInteraction, indication = null, role = Role.Button, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) { content() }
        }
        val trailShape = RoundedCornerShape(topStart = inner, bottomStart = inner, topEnd = outer, bottomEnd = outer)
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .width(52.dp)
                .fillMaxHeight()
                .jpPressScale(trailInteraction)
                .clip(trailShape)
                .background(trailingContainerColor)
                .toggleable(
                    value = menuExpanded,
                    interactionSource = trailInteraction,
                    indication = null,
                    onValueChange = onMenuExpandedChange
                )
                .semantics {
                    stateDescription = if (menuExpanded) "باز" else "بسته"
                    contentDescription = menuContentDescription
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer { rotationZ = rotation }
            )
        }
    }
}

// ---------------------------------------------------------------- Progress (replaces wavy indicators)

/** Linear progress bar: 6dp, full caps, accent on a quiet track, fills from the start edge (right in RTL). */
@Composable
fun JpProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    height: Dp = 6.dp
) {
    val target = progress().coerceIn(0f, 1f)
    val animated by animateFloatAsState(target, tween(700, easing = FastOutSlowInEasing), label = "jp_progress")
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics { stateDescription = "${(target * 100).toInt()}%" }
    ) {
        val r = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(color = trackColor, cornerRadius = r)
        val w = size.width * animated
        if (w > 0f) {
            val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
            drawRoundRect(color = color, topLeft = Offset(x, 0f), size = Size(w, size.height), cornerRadius = r)
        }
    }
}

/** Ring progress (timer / overall percent). Starts at 12 o'clock, round caps. */
@Composable
fun JpProgressRing(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    strokeWidth: Dp = 8.dp
) {
    val target = progress().coerceIn(0f, 1f)
    val animated by animateFloatAsState(target, tween(700, easing = FastOutSlowInEasing), label = "jp_ring")
    Canvas(modifier = modifier.semantics { stateDescription = "${(target * 100).toInt()}%" }) {
        val stroke = strokeWidth.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(trackColor, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
        val sweep = 360f * animated * (if (layoutDirection == LayoutDirection.Rtl) -1f else 1f)
        drawArc(color, -90f, sweep, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
    }
}

/** Simple custom arc spinner (replaces LoadingIndicator). Rotation runs in graphicsLayer only. */
@Composable
fun JpSpinner(
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
    strokeWidth: Dp = 2.5.dp
) {
    val transition = rememberInfiniteTransition(label = "jp_spinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "jp_spinner_angle"
    )
    Canvas(
        modifier = modifier
            .semantics { contentDescription = "در حال بارگذاری" }
            .graphicsLayer { rotationZ = angle }
    ) {
        val stroke = strokeWidth.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(color.copy(alpha = 0.18f), 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
        drawArc(color, 0f, 100f, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
    }
}

/** Spinner on a small 10dp-rounded tinted tile (replaces ContainedLoadingIndicator). */
@Composable
fun JpContainedSpinner(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    color: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(JpTokens.CornerMd))
            .background(containerColor)
            .padding(7.dp),
        contentAlignment = Alignment.Center
    ) {
        JpSpinner(color = color, modifier = Modifier.fillMaxWidth().fillMaxHeight())
    }
}

// ---------------------------------------------------------------- Navigation (replaces ShortNavigationBar / WideNavigationRail)

/** Floating pill bottom bar: inset 16, full-pill radius, soft shadow, active item a filled pill. */
@Composable
fun JpPillNavBar(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    content: @Composable RowScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, CircleShape, clip = false, ambientColor = Color.Black.copy(alpha = 0.10f), spotColor = Color.Black.copy(alpha = 0.10f))
                .clip(CircleShape)
                .background(containerColor)
                .border(JpTokens.hairline(), MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun RowScope.JpPillNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, tween(200), label = "jp_nav_bg"
    )
    val fg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        tween(200), label = "jp_nav_fg"
    )
    Column(
        modifier = modifier
            .weight(1f)
            .heightIn(min = 52.dp)
            .jpPressScale(interaction)
            .clip(CircleShape)
            .background(bg)
            .selectable(selected = selected, interactionSource = interaction, indication = null, role = Role.Tab, onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) { icon() }
            Spacer(Modifier.height(2.dp))
            label()
        }
    }
}

/** Side rail for wide screens (≥600dp). Collapsed 88dp, expanded 220dp; labels fade in. */
@Composable
fun JpRail(
    expanded: Boolean,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    header: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val hair = JpTokens.hairline()
    val line = MaterialTheme.colorScheme.outlineVariant
    Row(modifier = modifier) {
        Column(
            modifier = Modifier
                .width(if (expanded) 220.dp else 88.dp)
                .fillMaxHeight()
                .background(containerColor)
                .padding(vertical = 12.dp, horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            header()
            Spacer(Modifier.height(4.dp))
            content()
        }
        Box(Modifier.width(hair).fillMaxHeight().background(line))
    }
}

@Composable
fun JpRailItem(
    expanded: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, tween(200), label = "jp_rail_bg"
    )
    val fg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        tween(200), label = "jp_rail_fg"
    )
    CompositionLocalProvider(LocalContentColor provides fg) {
        if (expanded) {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .jpPressScale(interaction)
                    .clip(RoundedCornerShape(JpTokens.CornerMd))
                    .background(bg)
                    .selectable(selected = selected, interactionSource = interaction, indication = null, role = Role.Tab, onClick = onClick)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) { icon() }
                label()
            }
        } else {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .jpPressScale(interaction)
                    .clip(RoundedCornerShape(JpTokens.CornerMd))
                    .background(bg)
                    .selectable(selected = selected, interactionSource = interaction, indication = null, role = Role.Tab, onClick = onClick)
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) { icon() }
                Spacer(Modifier.height(2.dp))
                label()
            }
        }
    }
}

/** Raised action tile (replaces MediumFloatingActionButton): 56dp, 12dp corners, one soft shadow. */
@Composable
fun JpActionTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(JpTokens.CornerLg)
    Box(
        modifier = modifier
            .size(56.dp)
            .jpPressScale(interaction, 0.94f)
            .shadow(8.dp, shape, clip = false, ambientColor = Color.Black.copy(alpha = 0.12f), spotColor = Color.Black.copy(alpha = 0.12f))
            .clip(shape)
            .background(containerColor)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) { content() }
    }
}
