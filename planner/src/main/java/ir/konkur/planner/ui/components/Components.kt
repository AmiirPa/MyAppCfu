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

/** نشان برنامه (Expressive): کوکی تُنال ظرف رنگ اصلی با نقش کتاب تک‌رنگ؛ بی‌گرادیان. */
@Composable
fun AppLogo(size: Dp = 48.dp, withBackground: Boolean = true, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val cookie = remember { xpCookie(lobes = 12, depth = 0.05f) }
    Canvas(modifier.size(size).then(if (withBackground) Modifier.clip(cookie).background(cs.primaryContainer) else Modifier)) {
        val s = this.size.minDimension
        val sc = s / 72f
        translate(-18f * sc, -18f * sc) {
            scale(sc, sc, pivot = Offset.Zero) {
                val l = logoPaths[0]; val r = logoPaths[1]; val lines = logoPaths[2]; val path = logoPaths[3]; val star = logoPaths[4]
                drawPath(l, cs.onPrimaryContainer); drawPath(r, cs.onPrimaryContainer.copy(alpha = 0.8f))
                drawPath(lines, cs.primaryContainer, style = Stroke(1.6f, cap = StrokeCap.Round))
                drawPath(path, cs.tertiary, style = Stroke(3f, cap = StrokeCap.Round))
                drawPath(star, cs.tertiary)
            }
        }
    }
}

/**
 * کارت Material 3 Expressive: سطح تُنال surfaceContainer، گوشهٔ ۲۴ که با لمس به ۱۶ تغییر شکل می‌دهد.
 * [gradient] = کارت تأکیدی (ظرف رنگ اصلی با متن onPrimaryContainer) — دیگر گرادیانی کشیده نمی‌شود.
 * [accent] فقط یک نوار باریک هماهنگ‌شده در لبهٔ شروع است.
 */
@Composable
fun KCard(
    modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, gradient: Boolean = false, accent: Color? = null,
    padding: Dp = 18.dp, content: @Composable ColumnScope.() -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val src = remember { MutableInteractionSource() }
    val shape = if (onClick != null) morphShape(src, 24.dp, 16.dp) else RoundedCornerShape(24.dp)
    var m = modifier.then(if (onClick != null) Modifier.xpPress(src, 0.985f) else Modifier).clip(shape)
    m = m.background(if (gradient) cs.primaryContainer else cs.surfaceContainer)
    if (onClick != null) m = m.clickable(src, LocalIndication.current, onClick = onClick)
    val dark = cs.surface.luminance() < 0.5f
    if (accent != null) {
        val bar = with(ir.konkur.planner.ui.theme.HarmonyHelper) { accent.harmonizedFor(cs.primary, dark) }
        m = m.drawWithContent {
            drawContent()
            val w = 4.dp.toPx(); val inset = 14.dp.toPx()
            val x = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) size.width - w else 0f
            drawRoundRect(bar, Offset(x, inset), Size(w, (size.height - 2 * inset).coerceAtLeast(w)), androidx.compose.ui.geometry.CornerRadius(w / 2))
        }
    }
    CompositionLocalProvider(LocalContentColor provides if (gradient) cs.onPrimaryContainer else cs.onSurface) {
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
 * نشان آیکون Expressive: دایرهٔ تُنال ظرف رنگ دوم با آیکون هم‌خانواده؛ با یک فنر کوچک ظاهر می‌شود
 * (با «حذف انیمیشن‌ها» ایستا). رنگ صریح [color] فقط رنگ آیکون را (هماهنگ‌شده) می‌دهد.
 */
@Composable
fun IconBadge(icon: ImageVector, color: Color = Color.Unspecified, size: Dp = 36.dp) {
    val cs = MaterialTheme.colorScheme
    val still = reduceMotion()
    val pop = remember(icon.name) { androidx.compose.animation.core.Animatable(if (still) 1f else 0.7f) }
    LaunchedEffect(icon.name) {
        if (!still) pop.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.5f, stiffness = 500f))
    }
    val dark = cs.surface.luminance() < 0.5f
    val tint = if (color != Color.Unspecified) with(ir.konkur.planner.ui.theme.HarmonyHelper) { color.harmonizedFor(cs.primary, dark) } else cs.onSecondaryContainer
    Box(Modifier.size(size).graphicsLayer { scaleX = pop.value; scaleY = pop.value }
        .clip(CircleShape).background(if (color != Color.Unspecified) cs.surfaceContainerHighest else cs.secondaryContainer),
        contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(size * 0.56f))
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

/** عنوان بخش (سبک پیکسل): برچسب پررنگ کوچک به رنگ اصلی. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp, start = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        AutoText(text, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
        action?.invoke()
    }
}

/** سربرگ صفحه (نوار بالای بزرگ پیکسلی): دکمهٔ بازگشت تُنال گرد، عنوان درشت و پررنگ Expressive. */
@Composable
fun ScreenHeader(title: String, subtitle: String? = null, onBack: (() -> Unit)? = null, icon: ImageVector? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Column(Modifier.fillMaxWidth().statusBarsPadding().padding(bottom = 8.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                FilledTonalIconButton(onClick = onBack, modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "بازگشت")
                }
            }
            Spacer(Modifier.weight(1f))
            actions()
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) { IconBadge(icon, size = 40.dp); Spacer(Modifier.width(12.dp)) }
            Column(Modifier.weight(1f)) {
                AutoText(title, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** دکمهٔ اصلی Expressive: کپسول پر رنگ اصلی که با لمس گوشه‌اش جمع می‌شود (نام قدیمی برای سازگاری). */
@Composable
fun GradientButton(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, height: Dp = 56.dp, enabled: Boolean = true, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val src = remember { MutableInteractionSource() }
    val fg = if (enabled) cs.onPrimary else cs.onSurface.copy(alpha = 0.38f)
    Box(
        modifier.xpPress(src, 0.96f).height(height).clip(morphShape(src, height / 2, 14.dp))
            .background(if (enabled) cs.primary else cs.onSurface.copy(alpha = 0.12f))
            .clickable(src, LocalIndication.current, enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) { Icon(icon, null, tint = fg); Spacer(Modifier.width(8.dp)) }
            AutoText(text, color = fg, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
        }
    }
}

/** دکمهٔ بزرگ انتخابی Expressive: انتخاب‌شده = رنگ اصلی پر و گوشهٔ کاملاً گرد؛ بقیه سطح تُنال. */
@Composable
fun BigActionButton(text: String, color: Color, icon: ImageVector?, modifier: Modifier = Modifier, selected: Boolean = false, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val still = reduceMotion()
    val bg by animateColorAsState(if (selected) cs.primary else cs.surfaceContainerHigh, label = "c")
    val corner by animateDpAsState(if (selected) 32.dp else 20.dp, if (still) tween(0) else Xp.fast(), label = "bab")
    val dark = cs.surface.luminance() < 0.5f
    val iconTint = if (selected) cs.onPrimary else with(ir.konkur.planner.ui.theme.HarmonyHelper) { color.harmonizedFor(cs.primary, dark) }
    val fg = if (selected) cs.onPrimary else cs.onSurface
    Column(
        modifier.clip(RoundedCornerShape(corner)).background(bg).clickable(onClick = onClick).padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (icon != null) Icon(icon, null, tint = iconTint, modifier = Modifier.size(30.dp))
        Spacer(Modifier.height(6.dp))
        AutoText(text, color = fg, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
    }
}

/** نشانک وضعیت Expressive: کپسول تُنال با یک نقطهٔ رنگی هماهنگ‌شده (رنگ وضعیت فقط در نقطه). */
@Composable
fun StatusPill(text: String, color: Color, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val dark = cs.surface.luminance() < 0.5f
    val dot = with(ir.konkur.planner.ui.theme.HarmonyHelper) { color.harmonizedFor(cs.primary, dark) }
    Row(modifier.clip(CircleShape).background(cs.surfaceContainerHighest).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(6.dp))
        AutoText(text, color = cs.onSurface, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun <T> ChoiceChips(options: List<T>, selected: T?, label: (T) -> String, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { o ->
            val sel = o == selected
            FilterChip(selected = sel, onClick = { onSelect(o) }, label = { AutoText(label(o), singleLine = true) }, shape = RoundedCornerShape(if (sel) 20.dp else 10.dp),
                leadingIcon = if (sel) ({ Icon(Icons.Filled.Check, null, Modifier.size(18.dp)) }) else null)
        }
    }
}

/** انتخاب سطح (Expressive): کپسول‌ها می‌پیچند و هرگز بریده نمی‌شوند؛ انتخاب‌شده رنگ اصلی پر با تیک. */
@Composable
fun LevelSelector(level: Level?, onChange: (Level) -> Unit, levels: List<Level> = Level.entries) {
    val cs = MaterialTheme.colorScheme
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        levels.forEach { l ->
            val sel = l == level
            val bg by animateColorAsState(if (sel) cs.primary else cs.surfaceContainerHigh, label = "l")
            Row(Modifier.clip(RoundedCornerShape(if (sel) 22.dp else 12.dp)).background(bg).clickable { onChange(l) }.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (sel) { Icon(Icons.Filled.Check, null, tint = cs.onPrimary, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)) }
                AutoText(l.fa, color = if (sel) cs.onPrimary else cs.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/**
 * گروه دکمه‌های به‌هم‌چسبیده Expressive: هم‌عرض، فاصلهٔ ۲dp، گوشه‌های بیرونی کپسولی و داخلی ۸؛ انتخاب‌شده
 * رنگ اصلی پر و کاملاً گرد (فنری). برچسب‌ها با [AutoText] کوچک می‌شوند و بریده نمی‌شوند.
 */
@Composable
fun <T> Segmented(options: List<T>, selected: T, label: (T) -> String, icon: ((T) -> ImageVector)? = null, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val still = reduceMotion()
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        options.forEachIndexed { idx, o ->
            val sel = o == selected
            val inner by animateDpAsState(if (sel) 22.dp else 8.dp, if (still) tween(0) else Xp.fast(), label = "seg")
            val first = idx == 0; val last = idx == options.lastIndex
            val shape = RoundedCornerShape(
                topStart = if (first) 22.dp else inner, bottomStart = if (first) 22.dp else inner,
                topEnd = if (last) 22.dp else inner, bottomEnd = if (last) 22.dp else inner
            )
            Row(
                Modifier.weight(1f).heightIn(min = 44.dp).clip(shape)
                    .background(if (sel) cs.primary else cs.surfaceContainerHighest)
                    .clickable { onSelect(o) }.padding(vertical = 9.dp, horizontal = 6.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                val c = if (sel) cs.onPrimary else cs.onSurfaceVariant
                icon?.let { Icon(it(o), null, tint = c, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)) }
                AutoText(label(o), color = c, style = MaterialTheme.typography.labelLarge, singleLine = true)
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
        Modifier.fillMaxWidth().heightIn(min = 56.dp).let { if (onClick != null) it.tap(RoundedCornerShape(16.dp), onClick = onClick) else it }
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
            colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.onPrimary, checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                uncheckedThumbColor = MaterialTheme.colorScheme.outline, uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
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

/** حالت خالی Expressive: نشان کوکی تُنال (ظرف رنگ دوم)، عنوان پررنگ و توضیح. */
@Composable
fun EmptyState(icon: ImageVector, title: String, text: String, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val cookie = remember { xpCookie() }
    Column(modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(88.dp).clip(cookie).background(cs.secondaryContainer), contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(40.dp), tint = cs.onSecondaryContainer)
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

/** حلقهٔ پیشرفت Expressive (قوس موجی تک‌رنگ با فاصله از ریل). */
@Composable
fun ProgressRing(progress: Float, size: Dp = 96.dp, stroke: Dp = 11.dp, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    XpRing(progress, size, stroke.coerceAtMost(9.dp), modifier, content = content)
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
    val inf = rememberInfiniteTransition(label = "mp")
    val br by inf.animateFloat(1f, if (pulse) 1.08f else 1f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "b")
    val rot by animateFloatAsState(if (active) 0f else -8f, spring(dampingRatio = 0.5f), label = "r")
    Icon(icon, contentDescription, Modifier.size(size).graphicsLayer { scaleX = sc * br; scaleY = sc * br; rotationZ = if (active) 0f else rot * 0f }, tint = tint)
}

/** Animated vector drawable (Material motion) from res/drawable avd_*. */
@OptIn(androidx.compose.animation.graphics.ExperimentalAnimationGraphicsApi::class)
@Composable
fun AvdIcon(res: Int, atEnd: Boolean, tint: Color = LocalContentColor.current, size: Dp = 24.dp, contentDescription: String? = null) {
    val avd = androidx.compose.animation.graphics.vector.AnimatedImageVector.animatedVectorResource(res)
    Icon(androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter(avd, atEnd), contentDescription, Modifier.size(size), tint = tint)
}
