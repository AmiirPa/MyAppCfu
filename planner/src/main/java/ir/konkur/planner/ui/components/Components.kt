package ir.konkur.planner.ui.components

import kotlinx.coroutines.launch
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.composed
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.konkur.engine.Fa
import ir.konkur.engine.Level
import ir.konkur.planner.ui.theme.LocalK
import androidx.compose.ui.graphics.lerp
import ir.konkur.planner.ui.theme.ink
import ir.konkur.planner.ui.theme.inkOnTint
import ir.konkur.planner.ui.theme.fill

/* ---------------- logo ---------------- */

private val logoPaths by lazy {
    fun p(s: String) = PathParser().parsePathString(s).toPath()
    listOf(p(LogoPaths.LEFT), p(LogoPaths.RIGHT), p(LogoPaths.LINES), p(LogoPaths.PATH), p(LogoPaths.STAR), p(LogoPaths.STAR_CORE))
}

/** In-app logo: same geometry as the launcher icon, recoloured for the current theme (light/dark/AMOLED, accent). */
@Composable
fun AppLogo(size: Dp = 48.dp, withBackground: Boolean = true, modifier: Modifier = Modifier) {
    val k = LocalK.current
    val left = if (k.dark) lerp(k.grad1, Color.White, 0.72f) else k.grad1
    val right = if (k.dark) lerp(k.grad2, Color.White, 0.6f) else k.grad2
    // one look: inside the app the logo sits on the app's flat surface with its warning tone, no fixed gold / navy gradient
    val hosted = ir.konkur.planner.bridge.LocalPlannerUi.current != null
    val flat = MaterialTheme.colorScheme.surfaceContainerHigh
    val gold = if (hosted) k.warning else if (k.dark) Color(0xFFFFC65C) else Color(0xFFF2A93B)
    val bg1 = if (hosted) flat else if (k.dark) (if (k.amoled) Color(0xFF0B0B10) else Color(0xFF151A33)) else Color.White
    val bg2 = if (hosted) flat else if (k.dark) Color(0xFF271B4A) else lerp(k.grad1, Color.White, 0.88f)
    // perf-2: the star used to breathe forever (an infinite transition read in composition): every screen showing the
    // logo (planner «بیشتر» header, settings, onboarding) recomposed and redrew on every frame while it was open. Now
    // it glows once when the logo appears and then stays still (static with «حذف انیمیشن‌ها»); read only while drawing.
    val still = reduceMotion()
    val glow = remember { Animatable(if (still) 1f else 0.85f) }
    LaunchedEffect(Unit) {
        if (!still) {
            glow.animateTo(1.1f, tween(900, easing = FastOutSlowInEasing))
            glow.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        }
    }
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        if (withBackground) {
            drawRoundRect(Brush.linearGradient(listOf(bg1, bg2)), cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.28f))
        }
        // crop the 108 viewport to its inner 72 (like launchers)
        val sc = s / 72f
        translate(-18f * sc, -18f * sc) {
            scale(sc, sc, pivot = Offset.Zero) {
                val (l, r, lines, path, star, core) = logoPaths
                drawCircle(k.grad1.copy(alpha = if (k.dark) 0.22f else 0.12f), 30f, Offset(54f, 56f))
                drawPath(l, left); drawPath(r, right)
                drawPath(lines, if (k.dark) k.grad1.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.7f), style = Stroke(1.6f, cap = StrokeCap.Round))
                drawPath(path, gold, style = Stroke(3f, cap = StrokeCap.Round))
                val g = glow.value
                scale(g, g, pivot = Offset(66.5f, 31.5f)) { drawPath(star, gold) }
                drawPath(core, bg2)
            }
        }
    }
}
private operator fun <T> List<T>.component6() = this[5]

/* ---------------- cards & layout ---------------- */

@Composable
fun KCard(
    modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, gradient: Boolean = false, accent: Color? = null,
    padding: Dp = 18.dp, content: @Composable ColumnScope.() -> Unit
) {
    // integration: inside the host app every planner card is the app's own card (same surface, corners, border, press)
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> kit.Card(modifier, onClick, gradient, padding, content); return }
    val k = LocalK.current
    // «معلم ۲۸» card: 18dp corners, surfaceContainerLow, a soft accent wash and a thin accent border (ir.konkur.planner.ui.theme.M28Tokens)
    val shape = RoundedCornerShape(ir.konkur.planner.ui.theme.M28Tokens.CardRadius)
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.985f else 1f, spring(stiffness = Spring.StiffnessMediumLow), label = "press")
    val edge = accent ?: MaterialTheme.colorScheme.primary
    var m = modifier.scale(sc).clip(shape)
    m = if (gradient) m.background(k.gradient) else m.background(MaterialTheme.colorScheme.surfaceContainerLow)
        .background(Brush.linearGradient(listOf(edge.copy(alpha = 0.10f), Color.Transparent)))
    if (!gradient) m = m.border(1.dp, edge.copy(alpha = 0.22f), shape)
    if (onClick != null) m = m.clickable(src, LocalIndication.current, onClick = onClick)
    CompositionLocalProvider(LocalContentColor provides if (gradient) Color.White else MaterialTheme.colorScheme.onSurface) {
        Column(m.padding(padding), content = content)
    }
}

@Composable
fun SectionCard(modifier: Modifier = Modifier, title: String? = null, icon: ImageVector? = null, content: @Composable ColumnScope.() -> Unit) {
    KCard(modifier.fillMaxWidth()) {
        if (title != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) { IconBadge(icon); Spacer(Modifier.width(10.dp)) }
                AutoText(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
        }
        content()
    }
}

/**
 * v9 row 57: every section / menu icon is a colored, animated badge — a gradient tile in a hue picked per icon (stable
 * across screens), white glyph (white on every hue ≥ 4.5:1, [IconHues.ALL]), popping in with a small spring and a
 * slight turn the first time it is shown. With the phone's «حذف انیمیشن‌ها» ([reduceMotion]) it is static.
 * An explicit [color] keeps the caller's hue.
 */
@Composable
fun IconBadge(icon: ImageVector, color: Color = Color.Unspecified, size: Dp = 36.dp) {
    // integration: the app's own icon tile (its accent, or the caller's colour) instead of the planner's rainbow badges
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> kit.IconTile(icon, color, size); return }
    val hue = if (color != Color.Unspecified) color else IconHues.of(icon.name)
    val still = reduceMotion()
    val pop = remember(icon.name) { androidx.compose.animation.core.Animatable(if (still) 1f else 0.55f) }
    LaunchedEffect(icon.name) {
        if (!still) pop.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.45f, stiffness = androidx.compose.animation.core.Spring.StiffnessLow))
    }
    val deep = Color(IconHues.deep(hue.toArgb()))
    Box(Modifier.size(size).graphicsLayer { scaleX = pop.value; scaleY = pop.value; rotationZ = (1f - pop.value) * -40f }
        .clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(hue, deep))), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(size * 0.58f))
    }
}

/** v9 row 57: icon hues — each ≥ 4.5:1 against the white glyph (checked in ContrastTest.iconHuesReadable) */
object IconHues {
    val ALL = listOf(0xFF3949AB, 0xFF00796B, 0xFFC2185B, 0xFF6A1B9A, 0xFFBF360C, 0xFF2E7D32, 0xFF1565C0, 0xFFAD1457, 0xFF5D4037, 0xFF4527A0).map { Color(it) }
    fun of(name: String): Color = ALL[Math.floorMod(name.hashCode(), ALL.size)]
    val ARGB: List<Int> = ALL.map { it.toArgb() }
    /** the darker gradient end (only darker → the white glyph keeps ≥ 4.5:1 over the whole tile) */
    fun deep(argb: Int): Int = ir.konkur.planner.art.Col.mix(argb or (0xFF shl 24), 0xFF000000.toInt(), 0.22f)
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> kit.SectionTitle(text, modifier, action); return }
    Row(modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp, start = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        AutoText(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        action?.invoke()
    }
}

@Composable
fun ScreenHeader(title: String, subtitle: String? = null, onBack: (() -> Unit)? = null, icon: ImageVector? = null, actions: @Composable RowScope.() -> Unit = {}) {
    // integration: the app's own header of inner screens (its back button, title and subtitle styles)
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> kit.Header(title, subtitle, onBack, actions); return }
    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            FilledTonalIconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "بازگشت")  /* v8b: AutoMirrored already points it right in RTL; the extra flip pointed it back left */ }
            Spacer(Modifier.width(6.dp))
        }
        // v9 row 57: colored animated badge for the screen
        if (icon != null) { IconBadge(icon, size = 40.dp); Spacer(Modifier.width(4.dp)) }
        Column(Modifier.weight(1f).padding(horizontal = 6.dp)) {
            AutoText(title, style = MaterialTheme.typography.headlineSmall)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        actions()
    }
}

@Composable
fun GradientButton(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, height: Dp = 56.dp, enabled: Boolean = true, onClick: () -> Unit) {
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> kit.PrimaryButton(text, modifier, icon, enabled, onClick); return }
    val k = LocalK.current
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.96f else 1f, label = "b")
    Box(
        modifier.scale(sc).height(height).clip(RoundedCornerShape(height / 2))
            .background(if (enabled) k.gradient else SolidColor(MaterialTheme.colorScheme.surfaceVariant))
            .clickable(src, LocalIndication.current, enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) { Icon(icon, null, tint = Color.White); Spacer(Modifier.width(8.dp)) }
            AutoText(text, color = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun BigActionButton(text: String, color: Color, icon: ImageVector?, modifier: Modifier = Modifier, selected: Boolean = false, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) color.fill() else color.copy(alpha = 0.14f), label = "c")
    val fg = if (selected) Color.White else color.inkOnTint(0.14f)
    Column(
        modifier.clip(RoundedCornerShape(22.dp)).background(bg).clickable(onClick = onClick).padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (icon != null) Icon(icon, null, tint = fg, modifier = Modifier.size(30.dp))
        Spacer(Modifier.height(6.dp))
        AutoText(text, color = fg, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
    }
}

@Composable
fun StatusPill(text: String, color: Color, modifier: Modifier = Modifier) {
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> kit.Pill(text, color.inkOnTint(0.12f), modifier); return }
    AutoText(text, color = color.inkOnTint(0.14f), style = MaterialTheme.typography.labelMedium,
        modifier = modifier.clip(CircleShape).background(color.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 4.dp))
}

/* ---------------- choices ---------------- */

@Composable
fun <T> ChoiceChips(options: List<T>, selected: T?, label: (T) -> String, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { o ->
            val sel = o == selected
            FilterChip(selected = sel, onClick = { onSelect(o) }, label = { AutoText(label(o), singleLine = true) }, shape = RoundedCornerShape(12.dp),
                leadingIcon = if (sel) ({ Icon(Icons.Filled.Check, null, Modifier.size(18.dp)) }) else null)
        }
    }
}

/** Adaptive level selector: chips wrap to more lines instead of truncating («خیلی ضعیف» never becomes «خیلی»). */
@Composable
fun LevelSelector(level: Level?, onChange: (Level) -> Unit, levels: List<Level> = Level.entries) {
    val colors = mapOf(
        Level.ZERO to Color(0xFFB0413E), Level.VERY_WEAK to Color(0xFFE0457B), Level.WEAK to Color(0xFFF2994A),
        Level.MEDIUM to Color(0xFFE0B21E), Level.GOOD to Color(0xFF2BB673), Level.EXCELLENT to Color(0xFF1E88E5)
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        levels.forEach { l ->
            val sel = l == level
            val c = colors[l] ?: MaterialTheme.colorScheme.primary
            val bg by animateColorAsState(if (sel) c.fill() else c.copy(alpha = 0.12f), label = "l")
            AutoText(l.fa, color = if (sel) Color.White else c.inkOnTint(0.12f), style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(bg).clickable { onChange(l) }.padding(horizontal = 14.dp, vertical = 10.dp))
        }
    }
}

/** Segmented control with icons, wraps on narrow screens. */
@Composable
fun <T> Segmented(options: List<T>, selected: T, label: (T) -> String, icon: ((T) -> ImageVector)? = null, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    val k = LocalK.current
    Row(modifier.clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(4.dp)) {
        options.forEach { o ->
            val sel = o == selected
            Row(
                Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                    .background(if (sel) k.gradient else SolidColor(Color.Transparent))
                    .clickable { onSelect(o) }.padding(vertical = 9.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                val c = if (sel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                icon?.let { Icon(it(o), null, tint = c, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)) }
                AutoText(label(o), color = c, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun Stepper(label: String, value: Int, range: IntRange, step: Int = 1, format: (Int) -> String = { Fa.digits(it) }, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        AutoText(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        FilledTonalIconButton({ onChange((value - step).coerceIn(range)) }, Modifier.size(36.dp)) { Icon(Icons.Filled.Remove, "کم") }
        AutoText(format(value), Modifier.widthIn(min = 76.dp, max = 140.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleSmall)
        FilledTonalIconButton({ onChange((value + step).coerceIn(range)) }, Modifier.size(36.dp)) { Icon(Icons.Filled.Add, "زیاد") }
    }
}

@Composable
fun SettingRow(title: String, subtitle: String? = null, icon: ImageVector? = null, onClick: (() -> Unit)? = null, trailing: @Composable (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().let { if (onClick != null) it.tap(RoundedCornerShape(16.dp), onClick = onClick) else it }
            .padding(vertical = 10.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) { IconBadge(icon); Spacer(Modifier.width(12.dp)) }
        Column(Modifier.weight(1f)) {
            // v7: a long title wraps onto a second line instead of being shrunk / cut at the right edge
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), maxLines = 2, softWrap = true)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Clip)
        }
        trailing?.invoke()
    }
}

@Composable
fun SwitchRow(title: String, subtitle: String? = null, checked: Boolean, icon: ImageVector? = null, onChange: (Boolean) -> Unit) =
    SettingRow(title, subtitle, icon, onClick = { onChange(!checked) }) { ClearSwitch(checked, onChange) }

/** v6: unambiguous switch — knob on the right = on (same in RTL), a check mark inside the knob when on, grey when off */
@Composable
fun ClearSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
        Switch(checked, onChange,
            thumbContent = if (checked) ({ Icon(androidx.compose.material.icons.Icons.Filled.Check, null, Modifier.size(SwitchDefaults.IconSize)) }) else null,
            colors = SwitchDefaults.colors(uncheckedThumbColor = MaterialTheme.colorScheme.outline, uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline))
    }
}

@Composable
fun PermissionExplainDialog(title: String, text: String, confirm: String = "ادامه و اجازه", onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, icon = { Icon(Icons.Filled.Shield, null) },
        title = { Text(title) }, text = { Text(text) },
        confirmButton = { Button({ onConfirm(); onDismiss() }) { Text(confirm) } },
        dismissButton = { TextButton(onDismiss) { Text("بعداً") } })
}

@Composable
fun EmptyState(icon: ImageVector, title: String, text: String, modifier: Modifier = Modifier) {
    ir.konkur.planner.bridge.LocalPlannerUi.current?.let { kit -> kit.Empty(icon, title, text, modifier); return }
    Column(modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        // v9 row 57: colored disc, white glyph, slow float (static with «حذف انیمیشن‌ها»)
        val hue = IconHues.of(icon.name)
        val still = reduceMotion()
        // v78.4: the float is read in the draw phase only (it recomposed the whole empty state every frame)
        val float = if (still) null else androidx.compose.animation.core.rememberInfiniteTransition(label = "empty").animateFloat(0f, 1f,
            androidx.compose.animation.core.infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), androidx.compose.animation.core.RepeatMode.Reverse), label = "f")
        Box(Modifier.size(84.dp).graphicsLayer { translationY = -6.dp.toPx() * (float?.value ?: 0f) }.clip(CircleShape)
            .background(Brush.linearGradient(listOf(hue, Color(IconHues.deep(hue.toArgb()))))), contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(40.dp), tint = Color.White)
        }
        Spacer(Modifier.height(14.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

/* ---------------- rings ---------------- */

@Composable
fun ProgressRing(progress: Float, size: Dp = 96.dp, stroke: Dp = 11.dp, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    val k = LocalK.current
    val anim by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing), label = "ring")
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx()
            val r = Size(this.size.width - sw, this.size.height - sw)
            drawArc(track, 0f, 360f, false, Offset(sw / 2, sw / 2), r, style = Stroke(sw, cap = StrokeCap.Round))
            drawArc(Brush.sweepGradient(listOf(k.grad1, k.grad2, k.grad1)), -90f, 360f * anim, false, Offset(sw / 2, sw / 2), r, style = Stroke(sw, cap = StrokeCap.Round))
        }
        content()
    }
}

fun hoursText(minutes: Int): String = if (minutes % 60 == 0) "${Fa.digits(minutes / 60)} ساعت" else Fa.duration(minutes)


/* ---------------- text that never wraps ---------------- */

/**
 * One line, never two: shrinks the font (down to [minScale]) until the text fits its width, then ellipsizes.
 * Used for every button, chip, pill and label.
 */
@Composable
fun AutoText(
    text: String, modifier: Modifier = Modifier, style: androidx.compose.ui.text.TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified, textAlign: TextAlign? = null, minScale: Float = 0.55f, fontWeight: FontWeight? = null,
    /** v9 checklist 19: chips never take a second line — they shrink instead */
    singleLine: Boolean = false
) {
    // v9 D (large font 1.3×: the Home hero title was clipped on the left): the scale is decided in the MEASURE step from a
    // TextMeasurer measurement against the real width — one composition, no state, no frame loop, nothing hidden. The text is
    // drawn once at its size; the child keeps its own alignment (Start = right in RTL), scaled from its own start edge.
    //  • fits → unchanged Text
    //  • one line (singleLine) → shrinks to the width it gets (never «…», never clipped)
    //  • otherwise → shrinks a little on one line (≥ max(minScale, 0.8)), else two lines shrinking down to [minScale]
    val base = if (fontWeight != null) style.copy(fontWeight = fontWeight) else style
    val drawStyle = base.copy(lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified)
    val shown = remember(text) { ir.konkur.planner.data.SubjectFa.sep(ir.konkur.planner.data.SubjectFa.clean(text)) }
    val measureStyle = LocalTextStyle.current.merge(drawStyle).let { if (textAlign != null) it.copy(textAlign = textAlign) else it }
    val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 4)
    val annotated = remember(shown) { androidx.compose.ui.text.AnnotatedString(shown) }
    androidx.compose.ui.layout.Layout(content = {
        Text(shown, color = color, textAlign = textAlign, style = drawStyle,
            maxLines = if (singleLine) 1 else 2, softWrap = !singleLine, overflow = TextOverflow.Clip)
    }, modifier = modifier) { measurables, c ->
        val child = measurables.first()
        fun lines(p: androidx.compose.ui.layout.Placeable, k: Float): Map<androidx.compose.ui.layout.AlignmentLine, Int> = buildMap {
            for (l in listOf(androidx.compose.ui.layout.FirstBaseline, androidx.compose.ui.layout.LastBaseline)) {
                val v = p[l]; if (v != androidx.compose.ui.layout.AlignmentLine.Unspecified) put(l, kotlin.math.round(v * k).toInt())
            }
        }
        val W = c.maxWidth
        val natural = if (c.hasBoundedWidth && W > 0) measurer.measure(annotated, measureStyle, softWrap = false, maxLines = 1).size.width else 0
        if (!c.hasBoundedWidth || W <= 0 || natural <= W) {
            val p = child.measure(c)
            return@Layout layout(p.width, p.height, lines(p, 1f)) { p.place(0, 0) }
        }
        // one-line fit (+2 px: the child must not wrap at exactly its natural width)
        val fit = W.toFloat() / (natural + 2)
        val scale = when {
            singleLine -> fit.coerceAtLeast(AUTO_TEXT_FLOOR)
            fit >= maxOf(minScale, 0.8f) -> fit
            else -> {
                // two lines: the largest step of ×0.92 (down to minScale) at which the text fits two lines
                var k = 1f
                while (k > minScale) {
                    val r = measurer.measure(annotated, measureStyle, softWrap = true, maxLines = 2,
                        constraints = androidx.compose.ui.unit.Constraints(maxWidth = (W / k).toInt()))
                    if (!r.hasVisualOverflow) break
                    k = (k * 0.92f).coerceAtLeast(minScale)
                    if (k == minScale) break
                }
                k
            }
        }
        val w = kotlin.math.ceil(W / scale).toInt()
        val p = child.measure(androidx.compose.ui.unit.Constraints(minWidth = w, maxWidth = w, minHeight = 0,
            maxHeight = if (c.hasBoundedHeight) kotlin.math.ceil(c.maxHeight / scale).toInt() else androidx.compose.ui.unit.Constraints.Infinity))
        val h = kotlin.math.ceil(p.height * scale).toInt().coerceIn(c.minHeight, c.maxHeight)
        layout(W, h, lines(p, scale)) {
            p.placeWithLayer(0, 0) { scaleX = scale; scaleY = scale; transformOrigin = TransformOrigin(0f, 0f) }
        }
    }
}

/** the smallest a one-line [AutoText] gets (a far too long line still shows whole, only small); UI choice, not a planning number */
private const val AUTO_TEXT_FLOOR = 0.35f

/**
 * clickable whose press highlight stays inside [shape] — v13.1 (the user: the first letter of «استراحت», «ماریمبای…», «دو نت…»
 * was cut in the sound cards): v13 did `clip(shape).clickable`, and the 16dp rounded clip cut the CONTENT at the corners —
 * a right-aligned title touches the top-right corner, its subtitle the bottom-right one. Now only the highlight is shaped
 * ([ShapedPress]); the content is never clipped.
 */
fun Modifier.tap(shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(16.dp), enabled: Boolean = true, onClick: () -> Unit): Modifier =
    composed {
        val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
        val tint = MaterialTheme.colorScheme.onSurface
        this.clickable(interactionSource = src, indication = remember(shape, tint) { ShapedPress(shape, tint) }, enabled = enabled, onClick = onClick)
    }

/**
 * an M3 state layer (pressed 10 %, focused / hovered 8 %) drawn inside [shape]; the content itself is never clipped.
 * integration: rewritten on IndicationNodeFactory (the IndicationInstance API is deprecated-as-error in Compose 1.7).
 */
class ShapedPress(private val shape: androidx.compose.ui.graphics.Shape, private val tint: Color) : androidx.compose.foundation.IndicationNodeFactory {
    override fun create(interactionSource: androidx.compose.foundation.interaction.InteractionSource): androidx.compose.ui.node.DelegatableNode =
        StateLayerNode(interactionSource, shape, tint)
    override fun equals(other: Any?): Boolean = other is ShapedPress && other.shape == shape && other.tint == tint
    override fun hashCode(): Int = 31 * shape.hashCode() + tint.hashCode()
}

private class StateLayerNode(
    private val src: androidx.compose.foundation.interaction.InteractionSource,
    private val shape: androidx.compose.ui.graphics.Shape,
    private val tint: Color
) : Modifier.Node(), androidx.compose.ui.node.DrawModifierNode {
    private val alpha = androidx.compose.animation.core.Animatable(0f)
    private var pressed = 0; private var focused = 0; private var hovered = 0

    override fun onAttach() {
        coroutineScope.launch {
            src.interactions.collect { i ->
                when (i) {
                    is androidx.compose.foundation.interaction.PressInteraction.Press -> pressed++
                    is androidx.compose.foundation.interaction.PressInteraction.Release,
                    is androidx.compose.foundation.interaction.PressInteraction.Cancel -> pressed = (pressed - 1).coerceAtLeast(0)
                    is androidx.compose.foundation.interaction.FocusInteraction.Focus -> focused++
                    is androidx.compose.foundation.interaction.FocusInteraction.Unfocus -> focused = (focused - 1).coerceAtLeast(0)
                    is androidx.compose.foundation.interaction.HoverInteraction.Enter -> hovered++
                    is androidx.compose.foundation.interaction.HoverInteraction.Exit -> hovered = (hovered - 1).coerceAtLeast(0)
                }
                val target = if (pressed > 0) 0.10f else if (focused > 0 || hovered > 0) 0.08f else 0f
                launch { alpha.animateTo(target, androidx.compose.animation.core.tween(if (pressed > 0) 60 else 220)) }
            }
        }
    }

    override fun androidx.compose.ui.graphics.drawscope.ContentDrawScope.draw() {
        drawContent()
        val a = alpha.value
        if (a > 0f) drawOutline(shape.createOutline(size, layoutDirection, this), tint.copy(alpha = a))
    }
}

/** Subtle animated icon: springs when [active] changes and breathes gently while [pulse]. */
@Composable
fun MotionIcon(icon: ImageVector, active: Boolean, tint: Color = LocalContentColor.current, size: Dp = 24.dp, pulse: Boolean = false, contentDescription: String? = null) {
    val sc by animateFloatAsState(if (active) 1.12f else 1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow), label = "mi")
    // perf-2: the breathing loop runs only while [pulse]; before, every MotionIcon (e.g. each favourite in a list) kept an
    // infinite 1→1 transition that asked for a new frame forever.
    // v78.4: the breathing value is read in the draw phase only (no recomposition per frame)
    val brState = if (pulse && !reduceMotion()) {
        val inf = rememberInfiniteTransition(label = "mp")
        inf.animateFloat(1f, 1.08f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "b")
    } else null
    val rot by animateFloatAsState(if (active) 0f else -8f, spring(dampingRatio = 0.5f), label = "r")
    Icon(icon, contentDescription, Modifier.size(size).graphicsLayer { val br = brState?.value ?: 1f; scaleX = sc * br; scaleY = sc * br; rotationZ = if (active) 0f else rot * 0f }, tint = tint)
}

/** Animated vector drawable (Material motion) from res/drawable avd_*. */
@OptIn(androidx.compose.animation.graphics.ExperimentalAnimationGraphicsApi::class)
@Composable
fun AvdIcon(res: Int, atEnd: Boolean, tint: Color = LocalContentColor.current, size: Dp = 24.dp, contentDescription: String? = null) {
    val avd = androidx.compose.animation.graphics.vector.AnimatedImageVector.animatedVectorResource(res)
    Icon(androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter(avd, atEnd), contentDescription, Modifier.size(size), tint = tint)
}
