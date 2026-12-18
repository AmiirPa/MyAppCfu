package ir.konkur.planner.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.konkur.engine.Fa
import androidx.compose.ui.text.drawText
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import ir.konkur.planner.ui.theme.ink

/**
 * v14 component kit for the new screens, after the user's «advanced-modern-ui» skill (design kit): custom components (no stock
 * Material look), neutrals + ONE accent (the theme's primary), radius 12 for cards / 10–12 for buttons and inputs / 8 for chips,
 * true 1-physical-pixel hairlines in the border token, spring press feedback (0.55 / 900), toggles 0.62 / 700, numbers by tween.
 * Spacing on the 4-grid only. Every interactive element ≥ 48dp touch.
 */
object V14 {
    val R_CARD = 12.dp; val R_BTN = 12.dp; val R_INPUT = 10.dp; val R_CHIP = 8.dp
    val PRESS = spring<Float>(dampingRatio = 0.55f, stiffness = 900f)
    val TOGGLE = spring<Float>(dampingRatio = 0.62f, stiffness = 700f)
}

/** one physical pixel */
@Composable fun hairline(): Dp = with(LocalDensity.current) { 1f.toDp() }
@Composable fun v14Border(): Color = if (ir.konkur.planner.ui.theme.LocalK.current.dark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
@Composable fun v14Accent(): Color = MaterialTheme.colorScheme.primary
@Composable fun v14Text2(): Color = MaterialTheme.colorScheme.onSurfaceVariant

@Composable
fun V14Hairline(modifier: Modifier = Modifier, inset: Dp = 0.dp) {
    Box(modifier.fillMaxWidth().padding(start = inset).height(hairline()).background(v14Border()))
}

/** the signature card: surface, radius 12, 1px border, padding 16; clickable → scale .99 spring */
@Composable
fun V14Card(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, padding: Dp = 16.dp, content: @Composable ColumnScope.() -> Unit) {
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> kit.Card(modifier, onClick, false, padding, content); return }
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed && onClick != null) 0.99f else 1f, V14.PRESS, label = "v14card")
    val shape = RoundedCornerShape(V14.R_CARD)
    Column(modifier.graphicsLayer { scaleX = sc; scaleY = sc }.clip(shape).background(MaterialTheme.colorScheme.surface)
        .border(BorderStroke(hairline(), v14Border()), shape)
        .then(if (onClick != null) Modifier.clickable(src, null, role = Role.Button, onClick = onClick) else Modifier)
        .padding(padding), content = content)
}

/** primary button: accent fill, height 50, radius 12, 15.5/600; pressed scale .98 (spring), disabled 40% */
@Composable
fun V14Button(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true, secondary: Boolean = false,
              singleLine: Boolean = false, onClick: () -> Unit) {
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit ->
        if (secondary) kit.SecondaryButton(text, modifier, icon, enabled, onClick) else kit.PrimaryButton(text, modifier, icon, enabled, onClick)
        return
    }
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.98f else 1f, V14.PRESS, label = "v14btn")
    val shape = RoundedCornerShape(V14.R_BTN)
    val acc = v14Accent()
    val bg = if (secondary) MaterialTheme.colorScheme.surface else acc
    val fg = if (secondary) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary
    Row(modifier.heightIn(min = 50.dp).graphicsLayer { scaleX = sc; scaleY = sc; alpha = if (enabled) 1f else 0.4f }.clip(shape).background(bg)
        .then(if (secondary) Modifier.border(BorderStroke(hairline(), v14Border()), shape) else Modifier)
        .clickable(src, null, enabled = enabled, role = Role.Button, onClick = onClick).padding(horizontal = if (singleLine) 12.dp else 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) { Icon(icon, null, Modifier.size(20.dp), tint = fg); Spacer(Modifier.width(8.dp)) }
        // v15: singleLine → shrinks to fit (never wraps, never clipped), for two equal buttons side by side
        if (singleLine) AutoText(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = fg, singleLine = true)
        else Text(text, color = fg, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

/** ghost (text-only) action, 48dp touch */
@Composable
fun V14Ghost(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified, onClick: () -> Unit) {
    Box(modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(V14.R_BTN)).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center) {
        Text(text, color = if (color == Color.Unspecified) v14Accent() else color, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}

/** chip: h 36, radius 8; selected = accent-soft bg + accent text (spring colour) */
@Composable
fun V14Chip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val acc = v14Accent()
    val bg by animateColorAsState(if (selected) acc.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface, label = "chip")
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.96f else 1f, V14.PRESS, label = "chipP")
    // one look: inside the app a chip takes the app's control shape (its Look)
    val shape = ir.konkur.planner.bridge.LocalPlannerUi.current?.controlShape() ?: RoundedCornerShape(V14.R_CHIP)
    Box(modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.heightIn(min = 36.dp).graphicsLayer { scaleX = sc; scaleY = sc }.clip(shape).background(bg)
            .border(BorderStroke(if (selected) 1.5.dp else hairline(), if (selected) acc else v14Border()), shape)
            .clickable(src, null, role = Role.Tab, onClick = onClick).padding(horizontal = 12.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = if (selected) acc else MaterialTheme.colorScheme.onSurface)
        }
    }
}

/** a wrapping row of chips (single choice) */
@Composable
fun <T> V14ChipRow(options: List<T>, selected: T?, label: (T) -> String, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) { options.forEach { o -> V14Chip(label(o), o == selected) { onSelect(o) } } }
}

/** input: label above (13/500), height ≥ 50, radius 10, 1px idle / 1.5px accent when focused */
@Composable
fun V14Input(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, minLines: Int = 1, number: Boolean = false,
             helper: String? = null, error: String? = null) {
    var focused by remember { mutableStateOf(false) }
    val acc = v14Accent()
    val danger = ir.konkur.planner.ui.theme.LocalK.current.danger
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = v14Text2())
        Spacer(Modifier.height(4.dp))
        val shape = ir.konkur.planner.bridge.LocalPlannerUi.current?.fieldShape() ?: RoundedCornerShape(V14.R_INPUT)
        BasicTextField(value, onChange, Modifier.fillMaxWidth().heightIn(min = 50.dp).clip(shape).background(MaterialTheme.colorScheme.surface)
            .border(BorderStroke(if (focused || error != null) 1.5.dp else hairline(), if (error != null) danger else if (focused) acc else v14Border()), shape)
            .onFocusChanged { focused = it.isFocused }.padding(horizontal = 14.dp, vertical = 14.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(acc), minLines = minLines,
            keyboardOptions = if (number) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default)
        (error ?: helper)?.let { Spacer(Modifier.height(4.dp)); Text(it, style = MaterialTheme.typography.bodySmall, color = if (error != null) danger else v14Text2()) }
    }
}


/** − value + stepper on the 4-grid; 48dp targets */
@Composable
fun V14Stepper(label: String, value: Int, range: IntRange, modifier: Modifier = Modifier, onChange: (Int) -> Unit) {
    Row(modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        V14Round("−", value > range.first) { onChange((value - 1).coerceIn(range)) }
        Text(Fa.digits(value), Modifier.widthIn(min = 40.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        V14Round("+", value < range.last) { onChange((value + 1).coerceIn(range)) }
    }
}

@Composable
private fun V14Round(t: String, enabled: Boolean, onClick: () -> Unit) {
    val shape = ir.konkur.planner.bridge.LocalPlannerUi.current?.controlShape() ?: RoundedCornerShape(V14.R_BTN)
    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(40.dp).graphicsLayer { alpha = if (enabled) 1f else 0.4f }.clip(shape).border(BorderStroke(hairline(), v14Border()), shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick), contentAlignment = Alignment.Center) {
            Text(t, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
        }
    }
}

/** section title (Title 17/600) with an optional trailing ghost action */
@Composable
fun V14Section(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}) {
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit ->
        if (action != null) kit.SectionTitle(title, modifier) { androidx.compose.material3.TextButton(onAction) { Text(action) } }
        else kit.SectionTitle(title, modifier, null)
        return
    }
    Row(modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (action != null) V14Ghost(action, onClick = onAction)
    }
}

/** empty state: icon 48 (secondary), one line, one action */
@Composable
fun V14Empty(icon: ImageVector, line: String, action: String? = null, onAction: () -> Unit = {}) {
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit ->
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            kit.Empty(icon, null, line, Modifier.fillMaxWidth())
            if (action != null) kit.PrimaryButton(action, Modifier, null, true, onAction)
        }
        return
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, Modifier.size(48.dp), tint = v14Text2())
        Spacer(Modifier.height(12.dp))
        Text(line, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge, color = v14Text2())
        if (action != null) { Spacer(Modifier.height(16.dp)); V14Button(action, onClick = onAction) }
    }
}

/** small semantic badge (11/600 pill) */
@Composable
fun V14Badge(text: String, color: Color) {
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> kit.Pill(text, color, Modifier); return }
    Box(Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.12f)).padding(horizontal = 8.dp, vertical = 2.dp)) {
        Text(text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = color)
    }
}

/** a list row: icon, title (wraps), subtitle, whole row tappable; hairline drawn by the caller */
@Composable
fun V14Row(title: String, sub: String? = null, icon: ImageVector? = null, trailing: (@Composable () -> Unit)? = null, onClick: (() -> Unit)? = null) {
    // one look: a plain tappable row is the host's own row (its Look shapes, colours and type)
    if (trailing == null && onClick != null) ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> if (kit.ListRow(title, sub, icon, onClick)) return }
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
        .padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) { Icon(icon, null, Modifier.size(22.dp), tint = v14Accent()); Spacer(Modifier.width(12.dp)) }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = v14Text2())
        }
        if (trailing != null) { Spacer(Modifier.width(8.dp)); trailing() }
    }
}

/** big quiet number on the hero surface */
@Composable
fun V14Hero(value: String, caption: String, modifier: Modifier = Modifier) {
    // one look: inside the app the hero is the app's own emphasised card, not an inverted block
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit ->
        kit.Card(modifier.fillMaxWidth(), null, true, 20.dp) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.onSurface).padding(20.dp)) {
        Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.surface)
        Text(caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
    }
}

/** screen header: bordered back button (48dp), title 20/600 that wraps, optional one-line subtitle; actions at the end */
@Composable
fun V14Header(title: String, sub: String? = null, onBack: (() -> Unit)?, actions: @Composable RowScope.() -> Unit = {}) {
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> kit.Header(title, sub, onBack, actions); return }
    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            val shape = RoundedCornerShape(V14.R_BTN)
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(42.dp).clip(shape).border(BorderStroke(hairline(), v14Border()), shape).clickable(role = Role.Button, onClick = onBack),
                    contentAlignment = Alignment.Center) {
                    Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.KeyboardArrowLeft, "بازگشت", Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(8.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = v14Text2())
        }
        actions()
    }
}

/** bordered icon button: 42 visual / 48 touch */
@Composable
fun V14IconButton(icon: ImageVector, desc: String, tint: Color = Color.Unspecified, onClick: () -> Unit) {
    val shape = RoundedCornerShape(V14.R_BTN)
    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(42.dp).clip(shape).border(BorderStroke(hairline(), v14Border()), shape).clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center) { Icon(icon, desc, Modifier.size(22.dp), tint = if (tint == Color.Unspecified) LocalContentColor.current else tint) }
    }
}

/** line chart (percent over time), RTL: oldest on the right; hairline grid at 0 / 50 / 100; values tween in */
@Composable
fun V14LineChart(values: List<Float>, labels: List<String>, modifier: Modifier = Modifier, min: Float = -34f, max: Float = 100f) {
    val acc = v14Accent(); val grid = v14Border(); val axis = v14Text2()
    val hp = with(LocalDensity.current) { 1f }
    val anim = remember(values) { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(values) { anim.animateTo(1f, androidx.compose.animation.core.tween(700, easing = androidx.compose.animation.core.FastOutSlowInEasing)) }
    val tm = androidx.compose.ui.text.rememberTextMeasurer()
    val style = MaterialTheme.typography.labelSmall.copy(color = axis)
    androidx.compose.foundation.Canvas(modifier.fillMaxWidth().height(180.dp)) {
        val left = 36.dp.toPx(); val bottom = 22.dp.toPx(); val w = size.width - left - 8.dp.toPx(); val h = size.height - bottom - 8.dp.toPx()
        fun y(v: Float) = 8.dp.toPx() + h * (1f - (v - min) / (max - min))
        for (g in listOf(0f, 50f, 100f)) {
            val yy = kotlin.math.round(y(g))
            drawLine(grid, androidx.compose.ui.geometry.Offset(left, yy), androidx.compose.ui.geometry.Offset(left + w, yy), hp)
            val t = tm.measure(Fa.digits(g.toInt()), style)
            drawText(t, topLeft = androidx.compose.ui.geometry.Offset(0f, yy - t.size.height / 2f))
        }
        if (values.isEmpty()) return@Canvas
        // RTL: index 0 (oldest) at the right edge
        fun x(i: Int) = if (values.size == 1) left + w / 2 else left + w - w * i / (values.size - 1).toFloat()
        val path = androidx.compose.ui.graphics.Path()
        values.forEachIndexed { i, v -> val yy = y(min + (v - min) * anim.value); if (i == 0) path.moveTo(x(i), yy) else path.lineTo(x(i), yy) }
        drawPath(path, acc, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round,
            join = androidx.compose.ui.graphics.StrokeJoin.Round))
        values.forEachIndexed { i, v -> drawCircle(acc, 3.5.dp.toPx(), androidx.compose.ui.geometry.Offset(x(i), y(min + (v - min) * anim.value))) }
        labels.forEachIndexed { i, l -> if (values.size <= 6 || i == 0 || i == labels.lastIndex) {
            val t = tm.measure(l, style); drawText(t, topLeft = androidx.compose.ui.geometry.Offset((x(i) - t.size.width / 2f).coerceIn(left, size.width - t.size.width), size.height - t.size.height)) } }
    }
}

/* ---------------------------------------------------------------- v15 additions (Today redesign, design kit) */

/** soft track (onSurface 6–8 %) used by segmented controls, progress tracks and skeletons */
@Composable fun v14Track(): Color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (ir.konkur.planner.ui.theme.LocalK.current.dark) 0.08f else 0.05f)

/**
 * progress bar: h 4–6, full radius, accent on a soft track. The fraction tweens (700ms FastOutSlowIn, numbers never bounce)
 * and is read in the DRAW phase only (no recomposition per frame). RTL: fills from the right.
 */
@Composable
fun V14Progress(frac: Float, modifier: Modifier = Modifier, color: Color = Color.Unspecified, height: Dp = 6.dp) {
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> kit.Progress(frac, modifier, color, height); return }
    val anim by animateFloatAsState(frac.coerceIn(0f, 1f), androidx.compose.animation.core.tween(700, easing = androidx.compose.animation.core.FastOutSlowInEasing), label = "v14prog")
    val track = v14Track(); val fill = if (color == Color.Unspecified) v14Accent() else color
    androidx.compose.foundation.Canvas(modifier.fillMaxWidth().height(height)) {
        val r = androidx.compose.ui.geometry.CornerRadius(size.height / 2f)
        drawRoundRect(track, cornerRadius = r)
        val w = size.width * anim
        if (w > 0f) {
            val rtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
            drawRoundRect(fill, topLeft = androidx.compose.ui.geometry.Offset(if (rtl) size.width - w else 0f, 0f),
                size = androidx.compose.ui.geometry.Size(maxOf(w, size.height), size.height), cornerRadius = r)
        }
    }
}

/**
 * segmented control: soft track, the selected segment a raised surface pill with a hairline border that SLIDES with the
 * tab spring (0.72 / 480) — offset read in the layout lambda, never recomposed per frame. Each segment is a ≥ 48dp target.
 * RTL: the first option sits at the right, like the row of labels.
 */
@Composable
fun <T> V14Segmented(options: List<T>, selected: T, label: (T) -> String, modifier: Modifier = Modifier, icon: ((T) -> ImageVector?)? = null, onSelect: (T) -> Unit) {
    // one look: the host's own segmented control when there are no per-option icons
    if (icon == null) ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit ->
        if (kit.Segmented(options.map(label), options.indexOf(selected).coerceAtLeast(0), modifier) { i -> onSelect(options[i]) }) return
    }
    val idx = options.indexOf(selected).coerceAtLeast(0)
    val pos by animateFloatAsState(idx.toFloat(), spring(dampingRatio = 0.72f, stiffness = 480f), label = "seg")
    val shape = RoundedCornerShape(V14.R_BTN); val inner = RoundedCornerShape(V14.R_CHIP)
    BoxWithConstraints(modifier.fillMaxWidth().heightIn(min = 48.dp).clip(shape).background(v14Track()).padding(4.dp)) {
        val segW = maxWidth / options.size
        val segPx = with(LocalDensity.current) { segW.roundToPx() }
        Box(Modifier.width(segW).height(40.dp).offset { androidx.compose.ui.unit.IntOffset((pos * segPx).toInt(), 0) }
            .clip(inner).background(MaterialTheme.colorScheme.surface).border(BorderStroke(hairline(), v14Border()), inner))
        Row(Modifier.fillMaxWidth().height(40.dp)) {
            options.forEachIndexed { i, o ->
                val sel = i == idx
                Row(Modifier.weight(1f).fillMaxHeight().clip(inner).clickable(role = Role.Tab) { onSelect(o) }.padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    val c = if (sel) MaterialTheme.colorScheme.onSurface else v14Text2()
                    icon?.invoke(o)?.let { Icon(it, null, Modifier.size(18.dp), tint = if (sel) v14Accent() else c); Spacer(Modifier.width(6.dp)) }
                    AutoText(label(o), style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Medium),
                        color = c, singleLine = true)
                }
            }
        }
    }
}

/** skeleton block in the track colour; pulse 1200ms on ALPHA only (graphicsLayer), still when reduce-motion is on */
@Composable
fun V14Skeleton(modifier: Modifier = Modifier, radius: Dp = 8.dp) {
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> if (kit.Skeleton(modifier)) return }
    val still = reduceMotion()
    if (still) { Box(modifier.clip(RoundedCornerShape(radius)).background(v14Track())); return }
    val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "sk")
    val a = t.animateFloat(1f, 0.45f, androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(1200),
        androidx.compose.animation.core.RepeatMode.Reverse), label = "ska")
    Box(modifier.graphicsLayer { alpha = a.value }.clip(RoundedCornerShape(radius)).background(v14Track()))
}

/** a small soft-tinted action (h 48, radius 10): the one-tap log buttons («خواندم / ناقص موند / نخواندم») */
@Composable
fun V14SoftButton(text: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.97f else 1f, V14.PRESS, label = "soft")
    val shape = RoundedCornerShape(V14.R_INPUT)
    Box(modifier.heightIn(min = 48.dp).graphicsLayer { scaleX = sc; scaleY = sc }.clip(shape).background(color.copy(alpha = 0.12f))
        .clickable(src, null, role = Role.Button, onClick = onClick).padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
        AutoText(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = color.ink(), singleLine = true)
    }
}
