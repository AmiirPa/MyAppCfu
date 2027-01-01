package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.QuizQuestionItem
import com.example.data.curriculum.SubjectCatalog
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.m28.AppIcons
import com.example.ui.m28.fa
import com.example.ui.m28.isDark
import com.example.ui.screens.buildQuizExamAttempt
import com.example.util.StreakCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

/*
 * v74 «هانوفر» keypad layer = port of Moalem28 ui/hanofer (HTheme / HKit / HRoot.HHome / HRoot.HMore /
 * HRoot.HBottomBar / HQuiz.HQuizHome / HQuizRun / HFlash) for the 240×320 keypad mode (default look + CompactUi).
 * Same rules as Moalem28: solid colours only (no gradients / alpha / shadows), white or black page, ten saturated
 * subject hues with white text on the bands, 16sp Medium body, keypad focus = solid yellow fill with a dark frame,
 * no page transitions. Data is MyAppCfu's (countdown to the Konkur, path progress, week minutes, quiz bank,
 * Leitner flashcards); routes are MyAppCfu's. The rest of the keypad UI keeps the compact regular screens
 * (as in Moalem28, where the planner, books … stay regular screens).
 */

@Immutable
data class HHue(val band: Color, val textOnLight: Color, val textOnDark: Color)

val HHues = listOf(
    HHue(Color(0xFF1565C0), Color(0xFF1565C0), Color(0xFF7DBBFF)),
    HHue(Color(0xFF2E7D32), Color(0xFF2E7D32), Color(0xFF7DD87F)),
    HHue(Color(0xFFC62828), Color(0xFFC62828), Color(0xFFFF8A80)),
    HHue(Color(0xFF6A1B9A), Color(0xFF6A1B9A), Color(0xFFD59CFF)),
    HHue(Color(0xFF00695C), Color(0xFF00695C), Color(0xFF4FD8C4)),
    HHue(Color(0xFFBF360C), Color(0xFFBF360C), Color(0xFFFFAB80)),
    HHue(Color(0xFFAD1457), Color(0xFFAD1457), Color(0xFFFF80B8)),
    HHue(Color(0xFF283593), Color(0xFF283593), Color(0xFFA5AEFF)),
    HHue(Color(0xFF8B4513), Color(0xFF8B4513), Color(0xFFFFC266)),
    HHue(Color(0xFF00727F), Color(0xFF00727F), Color(0xFF5CE1EE)),
)

@Immutable
data class HColors(
    val dark: Boolean, val bg: Color, val card: Color, val ink: Color, val ink2: Color, val line: Color, val accent: Color,
    val onBand: Color, val ok: Color, val bad: Color, val onOkBad: Color, val mark: Color, val onMark: Color, val focusLine: Color, val tip: Color,
) {
    fun hue(i: Int): HHue = HHues[((i % HHues.size) + HHues.size) % HHues.size]
    fun band(i: Int): Color = hue(i).band
    fun text(i: Int): Color = if (dark) hue(i).textOnDark else hue(i).textOnLight
    fun textFor(c: Color): Color = if (!dark) c else HHues.firstOrNull { it.band == c }?.textOnDark ?: c
}

val HLight = HColors(
    dark = false, bg = Color.White, card = Color.White, ink = Color(0xFF111111), ink2 = Color(0xFF3A3A3A),
    line = Color(0xFF6B6B6B), accent = Color(0xFF00695C), onBand = Color.White,
    ok = Color(0xFF1B7A2B), bad = Color(0xFFC62828), onOkBad = Color.White,
    mark = Color(0xFFFFE433), onMark = Color(0xFF111111), focusLine = Color(0xFF111111), tip = Color(0xFFB45F00),
)

val HDark = HColors(
    dark = true, bg = Color.Black, card = Color.Black, ink = Color.White, ink2 = Color(0xFFD6D6D6),
    line = Color(0xFF9A9A9A), accent = Color(0xFF00695C), onBand = Color.White,
    ok = Color(0xFF1B7A2B), bad = Color(0xFFC62828), onOkBad = Color.White,
    mark = Color(0xFFFFE433), onMark = Color(0xFF111111), focusLine = Color(0xFFFFE433), tip = Color(0xFFFFB74D),
)

@Immutable
data class HType(val title: TextStyle, val body: TextStyle, val bodyBold: TextStyle, val small: TextStyle, val label: TextStyle, val big: TextStyle, val bar: TextStyle)

fun hType(ff: FontFamily?, bold: Boolean): HType {
    val w = if (bold) FontWeight.Bold else FontWeight.Medium
    fun s(size: Int, line: Int, weight: FontWeight) = TextStyle(fontFamily = ff, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, textAlign = TextAlign.Start)
    return HType(
        title = s(16, 24, FontWeight.Bold), body = s(16, 28, w), bodyBold = s(16, 27, FontWeight.Bold), small = s(14, 22, w),
        label = s(13, 19, FontWeight.Bold), big = s(24, 32, FontWeight.Black), bar = s(12, 16, FontWeight.Bold),
    )
}

val LocalH = staticCompositionLocalOf { HLight }
val LocalHType = staticCompositionLocalOf { hType(null, false) }

object H {
    val c: HColors @Composable @ReadOnlyComposable get() = LocalH.current
    val t: HType @Composable @ReadOnlyComposable get() = LocalHType.current
}

fun hueSlot(subjectId: String): Int = (com.example.ui.m28.SubjectIdentity.slot(subjectId))

@Composable @ReadOnlyComposable fun subjectBand(id: String): Color = H.c.band(hueSlot(id))

private fun hScheme(h: HColors) = if (!h.dark) lightColorScheme(
    primary = h.accent, onPrimary = h.onBand, primaryContainer = h.accent, onPrimaryContainer = h.onBand,
    secondary = h.band(0), onSecondary = h.onBand, secondaryContainer = h.band(0), onSecondaryContainer = h.onBand,
    tertiary = h.band(5), onTertiary = h.onBand, tertiaryContainer = h.band(5), onTertiaryContainer = h.onBand,
    background = h.bg, onBackground = h.ink, surface = h.bg, onSurface = h.ink, surfaceVariant = h.bg, onSurfaceVariant = h.ink2,
    surfaceTint = Color.Transparent, outline = h.line, outlineVariant = h.line, error = h.bad, onError = h.onOkBad,
    surfaceContainerLowest = h.bg, surfaceContainerLow = h.bg, surfaceContainer = h.bg, surfaceContainerHigh = h.bg, surfaceContainerHighest = h.bg,
    inverseSurface = h.ink, inverseOnSurface = h.bg,
) else darkColorScheme(
    primary = h.text(4), onPrimary = Color.Black, primaryContainer = h.accent, onPrimaryContainer = h.onBand,
    secondary = h.text(0), onSecondary = Color.Black, secondaryContainer = h.band(0), onSecondaryContainer = h.onBand,
    tertiary = h.text(5), onTertiary = Color.Black, tertiaryContainer = h.band(5), onTertiaryContainer = h.onBand,
    background = h.bg, onBackground = h.ink, surface = h.bg, onSurface = h.ink, surfaceVariant = h.bg, onSurfaceVariant = h.ink2,
    surfaceTint = Color.Transparent, outline = h.line, outlineVariant = h.line, error = Color(0xFFFF8A80), onError = Color.Black,
    surfaceContainerLowest = h.bg, surfaceContainerLow = h.bg, surfaceContainer = h.bg, surfaceContainerHigh = h.bg, surfaceContainerHighest = h.bg,
    inverseSurface = h.ink, inverseOnSurface = h.bg,
)

/** True when the keypad screens of the default look use this layer (Moalem28 small-screen mode = Hanofer UI). */
@Composable @ReadOnlyComposable
internal fun hanoferOn(): Boolean = LocalLookSkin.current == null && LocalAppLook.current != AppLook.TEXT_ONLY && com.example.ui.calm.ds.CompactUi.on

/** Moalem28 HanoferTheme (colours + type; the app's keypad density / RTL already apply). */
@Composable
fun HLayer(content: @Composable () -> Unit) {
    val dark = MaterialTheme.colorScheme.isDark
    val h = if (dark) HDark else HLight
    val ff = MaterialTheme.typography.bodyLarge.fontFamily
    val type = remember(ff) { hType(ff, false) }
    val scheme = remember(h) { hScheme(h) }
    CompositionLocalProvider(LocalH provides h, LocalHType provides type) {
        MaterialTheme(colorScheme = scheme, typography = MaterialTheme.typography) {
            CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides h.ink, content = content)
        }
    }
}

val HShape = RoundedCornerShape(6.dp)
val HPadH = 6.dp
val FocusFrame = Color(0xFF111111)

@Composable
fun HFrame(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)?,
    frame: Color = H.c.line,
    bg: Color = H.c.card,
    frameWidth: Dp = 1.5.dp,
    shape: Shape = HShape,
    padding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
    role: Role? = Role.Button,
    label: String? = null,
    content: @Composable ColumnScope.(focused: Boolean) -> Unit,
) {
    val h = H.c
    val src = remember { MutableInteractionSource() }
    val focused by src.collectIsFocusedAsState()
    val click = if (onClick != null) Modifier.clickable(interactionSource = src, indication = ripple(), role = role, onClick = onClick) else Modifier.focusable(interactionSource = src)
    Column(
        modifier.clip(shape)
            .background(if (focused) h.mark else bg)
            .border(if (focused) 2.5.dp else frameWidth, if (focused) FocusFrame else frame, shape)
            .then(click)
            .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier)
            .padding(padding),
    ) { content(focused) }
}

@Composable
fun HTopBar(title: String, subtitle: String = "", band: Color = H.c.accent, onBack: (() -> Unit)? = null, trailing: (@Composable RowScope.() -> Unit)? = null) {
    val h = H.c; val t = H.t
    Row(
        Modifier.fillMaxWidth().background(band).heightIn(min = 40.dp).padding(start = if (onBack != null) 0.dp else 8.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            val src = remember { MutableInteractionSource() }
            val f by src.collectIsFocusedAsState()
            Box(
                Modifier.size(36.dp).clip(HShape).background(if (f) h.mark else band)
                    .clickable(interactionSource = src, indication = ripple(), role = Role.Button, onClick = onBack)
                    .semantics { contentDescription = "بازگشت" },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = if (f) h.onMark else h.onBand, modifier = Modifier.size(22.dp)) }
            Spacer(Modifier.width(2.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title.fa(), style = t.title, color = h.onBand, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotBlank()) Text(subtitle.fa(), style = t.bar.copy(fontSize = t.label.fontSize), color = h.onBand, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        trailing?.invoke(this)
    }
}

@Composable
fun HScreen(
    title: String, subtitle: String = "", band: Color = H.c.accent, onBack: (() -> Unit)? = null,
    state: LazyListState = rememberLazyListState(),
    trailing: (@Composable RowScope.() -> Unit)? = null,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().background(H.c.bg)) {
        HTopBar(title, subtitle, band, onBack, trailing)
        com.example.ui.m28.RegisterKeyScroll(state)
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = state, contentPadding = PaddingValues(top = 4.dp, bottom = 10.dp)) {
            if (header != null) item(key = "_header", contentType = "header") { Column(Modifier.fillMaxWidth().padding(horizontal = HPadH, vertical = 2.dp)) { header() } }
            content()
        }
    }
}

@Composable
fun HSection(text: String, color: Color = H.c.textFor(H.c.accent), modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(start = HPadH, end = HPadH, top = 10.dp, bottom = 4.dp)) {
        Text(text.fa(), style = H.t.title, color = color)
        Box(Modifier.padding(top = 2.dp).fillMaxWidth().height(2.dp).background(color))
    }
}

@Composable
fun HSquare(band: Color, icon: ImageVector? = null, text: String? = null, size: Dp = 30.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(5.dp)).background(band), contentAlignment = Alignment.Center) {
        if (icon != null) Icon(icon, null, tint = H.c.onBand, modifier = Modifier.size(if (size >= 30.dp) 20.dp else 18.dp))
        else if (text != null) Text(text.fa(), style = H.t.label.copy(fontWeight = FontWeight.Black), color = H.c.onBand, maxLines = 1)
    }
}

@Composable
fun HProgress(progress: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 6.dp) {
    val h = H.c
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(2.dp)).background(h.bg).border(1.dp, h.line, RoundedCornerShape(2.dp))) {
        val p = progress.coerceIn(0f, 1f)
        if (p > 0f) Box(Modifier.fillMaxWidth(p).height(height).background(color))
    }
}

@Composable
fun HRow(
    title: String, band: Color, onClick: (() -> Unit)?, sub: String = "", icon: ImageVector? = null, number: String? = null,
    progress: Float? = null, trailing: String? = null, modifier: Modifier = Modifier, titleLines: Int = 3,
) {
    val h = H.c; val t = H.t
    HFrame(modifier.padding(horizontal = HPadH, vertical = 3.dp).fillMaxWidth(), onClick = onClick, frame = band) { f ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null || number != null) { HSquare(band, icon, number); Spacer(Modifier.width(8.dp)) }
            Column(Modifier.weight(1f)) {
                Text(title.fa(), style = t.bodyBold, color = if (f) h.onMark else h.ink, maxLines = titleLines, overflow = TextOverflow.Ellipsis)
                if (sub.isNotBlank()) Text(sub.fa(), style = t.small, color = if (f) h.onMark else h.ink2, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (trailing != null) { Spacer(Modifier.width(6.dp)); Text(trailing.fa(), style = t.label, color = if (f) h.onMark else h.textFor(band)) }
        }
        if (progress != null) { Spacer(Modifier.height(5.dp)); HProgress(progress, band) }
    }
}

@Composable
fun HButton(text: String, color: Color = H.c.accent, filled: Boolean = true, icon: ImageVector? = null, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val h = H.c
    val src = remember { MutableInteractionSource() }
    val f by src.collectIsFocusedAsState()
    val bg = when { f -> h.mark; !enabled -> h.bg; filled -> color; else -> h.bg }
    val fg = when { f -> h.onMark; !enabled -> h.line; filled -> h.onBand; else -> h.textFor(color) }
    Row(
        modifier.heightIn(min = 38.dp).clip(HShape).background(bg)
            .border(if (f) 2.5.dp else 2.dp, if (f) FocusFrame else if (enabled) color else h.line, HShape)
            .clickable(enabled = enabled, interactionSource = src, indication = ripple(), role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) { Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(5.dp)) }
        Text(text.fa(), style = H.t.label.copy(fontSize = H.t.small.fontSize), color = fg, textAlign = TextAlign.Center)
    }
}

@Composable
fun HChip(text: String, selected: Boolean, color: Color = H.c.accent, modifier: Modifier = Modifier, tight: Boolean = false, onClick: () -> Unit) {
    val h = H.c
    val src = remember { MutableInteractionSource() }
    val f by src.collectIsFocusedAsState()
    Box(
        modifier.heightIn(min = 34.dp).clip(HShape)
            .background(if (f) h.mark else if (selected) color else h.bg)
            .border(if (f) 2.5.dp else 2.dp, if (f) FocusFrame else color, HShape)
            .clickable(interactionSource = src, indication = ripple(), role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = if (tight) 3.dp else 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text.fa(), style = if (tight) H.t.label else H.t.label.copy(fontSize = H.t.small.fontSize), color = if (f) h.onMark else if (selected) h.onBand else h.textFor(color), maxLines = 1, softWrap = false) }
}

@Composable
fun HSegments(labels: List<String>, selected: Int, color: Color, modifier: Modifier = Modifier, onPick: (Int) -> Unit) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        labels.forEachIndexed { i, l -> HChip(l, i == selected, color, Modifier.weight(1f), tight = true) { onPick(i) } }
    }
}

@Composable
fun HNote(text: String, modifier: Modifier = Modifier, color: Color = H.c.ink2) {
    Text(text.fa(), modifier.fillMaxWidth().padding(horizontal = HPadH + 2.dp, vertical = 6.dp), style = H.t.small, color = color)
}

@Composable
fun HBox(title: String, color: Color, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val h = H.c
    Column(modifier.padding(horizontal = HPadH, vertical = 4.dp).fillMaxWidth().clip(HShape).background(h.card).border(2.dp, color, HShape).padding(horizontal = 8.dp, vertical = 6.dp)) {
        Text(title.fa(), style = H.t.label.copy(fontSize = H.t.small.fontSize), color = h.textFor(color))
        Spacer(Modifier.height(2.dp))
        content()
    }
}

/** Number keys for the current Hanofer screen when the bar is hidden (quiz options ۱–۴). */
object HKeys { var digit: ((Int) -> Boolean)? = null }

// ───────────────────────────────────────────── bottom bar

/** Moalem28 HBottomBar: 4 tabs, icon + «۱ خانه», solid accent for the current one, yellow keypad focus. */
@Composable
internal fun HBottomBar(selected: CalmTab, onSelect: (CalmTab) -> Unit) {
    HLayer {
        val h = H.c
        Column(Modifier.fillMaxWidth().background(h.bg).navigationBarsPadding().testTag("app_bottom_nav_bar")) {
            Box(Modifier.fillMaxWidth().height(2.dp).background(h.accent))
            Row(Modifier.fillMaxWidth().height(42.dp).padding(2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                M28_TABS.forEachIndexed { i, t ->
                    val sel = selected == t
                    val src = remember { MutableInteractionSource() }
                    val f by src.collectIsFocusedAsState()
                    val fg = if (f) h.onMark else if (sel) h.onBand else h.ink
                    Column(
                        Modifier.weight(1f).fillMaxHeight()
                            .then(if (sel) Modifier.focusRequester(com.example.ui.keypad.LocalKeypadNavFocus.current) else Modifier)
                            .clip(HShape).background(if (f) h.mark else if (sel) h.accent else h.bg)
                            .clickable(interactionSource = src, indication = ripple(), role = Role.Tab) { onSelect(t) }
                            .semantics { this.selected = sel; contentDescription = t.m28Label() }
                            .testTag("nav_tab_${t.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(t.m28Icon(), null, tint = fg, modifier = Modifier.size(20.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(com.example.ui.m28.digitFor('1' + i).toString(), style = H.t.bar, color = fg)
                            Spacer(Modifier.width(3.dp))
                            Text(t.m28Label(), style = H.t.bar, color = fg, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}


// ───────────────────────────────────────────── home

/** Moalem28 HHome: «سلام» + date bar, days-to-exam box with path progress, one column of coloured entries, week bars. */
@Composable
internal fun HHome(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val prefs = LocalCalmPrefs.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val focusMinutes by viewModel.focusMinutesToday.collectAsStateWithLifecycle()
    val examAttempts by viewModel.adaptiveExamAttempts.collectAsStateWithLifecycle()
    val all = uiState.allLessons
    val progressMap = uiState.lessonProgressMap
    val lessonById = remember(all) { if (FlashcardAndQuizBank.isGlobalCatalog(all)) FlashcardAndQuizBank.lessonsById else all.associateBy { it.id } }
    val path = rememberComputedOffMain("h_home_path", prefs.startStage, all, progressMap) { buildPathState(prefs.startStage, all, lessonById, progressMap) }
    val progress = path?.fraction ?: 0f
    val daysLeft = remember(ctx) { daysUntilKonkoor1406(ctx) }
    val examLabel = remember(ctx) { runCatching { ir.konkur.planner.bridge.HostExamDates.konkurLabel(ctx) }.getOrDefault("۱۱ تیر ۱۴۰۶") }
    val streak = remember(uiState.completedStudyDays) { StreakCalculator.currentStreak(uiState.completedStudyDays) }
    val week by androidx.compose.runtime.produceState<M28WeekData?>(null, uiState.completedStudyDays, focusMinutes, progressMap, examAttempts) {
        value = withContext(Dispatchers.IO) { runCatching { computeM28Week(ctx, uiState.completedStudyDays, focusMinutes, progressMap, examAttempts) }.getOrNull() }
    }
    val entries = remember(nav) {
        listOf<Triple<Triple<String, () -> ImageVector, String>, String, () -> Unit>>(
            Triple(Triple("درسنامه", { AppIcons.Notes }, "h_notes"), "متن درس‌ها، حفظی‌ها و نقشه ذهنی") { nav.goToSubjectsRoot() },
            Triple(Triple("تست و آزمون", { AppIcons.Test }, "h_quiz"), "تست هر درس، آزمون جامع، مرور") { nav.selectTab(CalmTab.PRACTICE) },
            Triple(Triple("سؤالات ادوار", { AppIcons.Past }, "h_past"), "کنکور و نهایی سال‌های قبل") { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE)) },
            Triple(Triple("برنامه مطالعه", { AppIcons.Plan }, "h_plan"), "برنامه روزانه و مرورها") { nav.openPlan() },
            Triple(Triple("تایمر", { AppIcons.Timer }, "h_timer"), "پومودورو و ثبت دقیقه‌ها") { nav.push(Route.Tool(ToolId.FOCUS_TIMER)) },
            Triple(Triple("منابع", { AppIcons.Books }, "h_books"), "کتاب‌ها و ابزارهای درسی") { nav.push(Route.Resources) },
            Triple(Triple("مشاوره", { AppIcons.Advice }, "h_advice"), "روش مطالعه و مدیریت آزمون") { nav.push(Route.Tool(ToolId.COUNSELING)) },
            Triple(Triple("ظاهر و تنظیمات", { AppIcons.Theme }, "h_settings"), "حالت شب، اندازه متن") { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS)) },
        )
    }
    val extras = rememberM28Extras()
    val tip = remember(extras) { tipOfToday(extras?.tips.orEmpty()) }
    HLayer {
        val h = H.c; val t = H.t
        Box(Modifier.fillMaxSize().testTag("calm_today_screen")) {
            M28Profile.ensure(androidx.compose.ui.platform.LocalContext.current)
            HScreen(title = if (M28Profile.name.isBlank()) "سلام" else "سلام ${M28Profile.name}", subtitle = remember { com.example.ui.m28.jalaliToday() }, band = h.accent) {
                item(key = "days") {
                    HFrame(Modifier.padding(horizontal = HPadH, vertical = 4.dp).fillMaxWidth().testTag("m28_countdown_card"), onClick = { nav.openPlan() }, frame = h.accent, frameWidth = 2.dp) { f ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (daysLeft >= 0) daysLeft.fa() else "—", style = t.big, color = if (f) h.onMark else h.textFor(h.accent))
                            Spacer(Modifier.width(6.dp))
                            Column(Modifier.weight(1f)) {
                                Text("روز تا کنکور", style = t.bodyBold, color = if (f) h.onMark else h.ink)
                                Text(examLabel.fa(), style = t.small, color = if (f) h.onMark else h.ink2)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("پیشرفت مسیر: ${(progress * 100).toInt().fa()}٪", style = t.small, color = if (f) h.onMark else h.ink)
                        Spacer(Modifier.height(3.dp))
                        HProgress(progress, h.band(1), height = 8.dp)
                    }
                }
                items(entries.size, key = { "e$it" }, contentType = { "entry" }) { i ->
                    val (e, desc, go) = entries[i]
                    HRow(e.first, h.band(i), onClick = go, sub = desc, icon = e.second(), titleLines = 1, modifier = Modifier.testTag(e.third))
                }
                item(key = "week") {
                    val w = week ?: M28WeekData.EMPTY
                    val band = h.band(5)
                    HFrame(Modifier.padding(horizontal = HPadH, vertical = 4.dp).fillMaxWidth(), onClick = { nav.push(Route.Tool(ToolId.FOCUS_TIMER)) }, frame = band, frameWidth = 2.dp) { f ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("این هفته", style = t.bodyBold, color = if (f) h.onMark else h.ink, modifier = Modifier.weight(1f))
                            Text("${w.minutes.sum()} دقیقه".fa(), style = t.label, color = if (f) h.onMark else h.textFor(band))
                        }
                        HWeekBars(w.minutes, w.today, if (f) h.onMark else h.textFor(band), if (f) h.onMark else h.line)
                        Text("زنجیره $streak روز • ${w.lessons} درس • ${w.quizzes} آزمون".fa(), style = t.small, color = if (f) h.onMark else h.ink2)
                    }
                }
                if (tip.isNotBlank()) item(key = "tip") {
                    HBox("نکته امروز", h.tip) { Text(com.example.ui.m28.fs.stripInline(tip).fa(), style = t.small, color = h.ink) }
                }
            }
        }
    }
}

@Composable
private fun HWeekBars(minutes: List<Int>, today: Int, color: Color, line: Color) {
    val max = (minutes.maxOrNull() ?: 0).coerceAtLeast(30)
    androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(34.dp).padding(vertical = 3.dp)) {
        val rtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
        val slot = size.width / 7
        val bw = slot * 0.5f
        for (i in 0 until 7) {
            val x = (if (rtl) size.width - slot * (i + 1) else slot * i) + (slot - bw) / 2
            val m = minutes.getOrElse(i) { 0 }
            if (m <= 0) { drawRect(line, androidx.compose.ui.geometry.Offset(x, size.height - 2f), androidx.compose.ui.geometry.Size(bw, 2f)); continue }
            val hh = (size.height * m / max).coerceAtLeast(4f)
            val tl = androidx.compose.ui.geometry.Offset(x, size.height - hh)
            val sz = androidx.compose.ui.geometry.Size(bw, hh)
            if (i == today) drawRect(color, tl, sz) else drawRect(color, tl, sz, style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
        }
    }
}

// ───────────────────────────────────────────── more

/** Moalem28 HMore: one column of entries in different hues. */
@Composable
internal fun HMore(nav: CalmNavigator) {
    val entries = listOf<Triple<Triple<String, ImageVector, String>, String, () -> Unit>>(
        Triple(Triple("پلنر مطالعه", AppIcons.Plan, "more_planner"), "برنامه روزانه بعد از مدرسه") { nav.openPlan() },
        Triple(Triple("تایمر پومودورو", AppIcons.Timer, "more_timer"), "تمرکز و ثبت دقیقه‌های مطالعه") { nav.push(Route.Tool(ToolId.FOCUS_TIMER)) },
        Triple(Triple("حیطه‌ها و سرفصل‌ها", AppIcons.Subjects, "profile_all_progress_tile"), "تیک زدن سرفصل‌های خوانده‌شده") { nav.push(Route.Progress) },
        Triple(Triple("منابع و کتاب‌ها", AppIcons.Books, "more_books"), "نام کتاب، نویسنده و محدوده") { nav.push(Route.Resources) },
        Triple(Triple("سؤالات ادوار", AppIcons.Past, "more_exams"), "دفترچه‌های سال‌های قبل") { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE)) },
        Triple(Triple("مرور هوشمند", AppIcons.Review, "practice_review_row"), "مرورهای سررسیدهٔ امروز") { nav.push(Route.Review) },
        Triple(Triple("فلش‌کارت", AppIcons.Flash, "practice_flash"), "مرور سریع نکات و رمزها") { nav.push(Route.PickSubject(forQuiz = false)) },
        Triple(Triple("حفظ‌کردنی‌ها", AppIcons.Memo, "practice_memo_row"), "نکات قطعی کتاب‌ها") { nav.push(Route.Memorize(null)) },
        Triple(Triple("سنجش سطح", AppIcons.Roadmap, "practice_diag"), "تشخیص نقطهٔ شروع") { nav.push(Route.Tool(ToolId.DIAGNOSTIC)) },
        Triple(Triple("مسیر و نقشهٔ راه", AppIcons.Subjects, "today_paths_link"), "مسیر ۱۰۰ درصد") { nav.push(Route.Paths) },
        Triple(Triple("نشان‌شده‌ها", AppIcons.Saved, "profile_saved_tile"), "درس‌های ذخیره‌شده") { nav.push(Route.Saved) },
        Triple(Triple("مشاوره", AppIcons.Advice, "profile_counseling_tile"), "روش مطالعه و مدیریت آزمون") { nav.push(Route.Tool(ToolId.COUNSELING)) },
        Triple(Triple("تنظیمات", AppIcons.Theme, "profile_settings_tile"), "حالت شب، اندازه متن، حالت صفحه کوچک") { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS)) },
    )
    HLayer {
        Box(Modifier.fillMaxSize().testTag("calm_profile_screen")) {
            HScreen(title = "بیشتر") {
                items(entries.size, key = { entries[it].first.third }) { i ->
                    val (e, desc, go) = entries[i]
                    HRow(e.first, H.c.band(i), onClick = go, sub = desc, icon = e.second, titleLines = 1, modifier = Modifier.testTag(e.third))
                }
            }
        }
    }
}

// ───────────────────────────────────────────── quiz home / run / flash

private fun hPool(uiState: KonkoorUiState, subjectId: String?): List<QuizQuestionItem> {
    val pool = if (subjectId != null && FlashcardAndQuizBank.isGlobalQuizzes(uiState.allQuizQuestions)) FlashcardAndQuizBank.quizQuestionsBySubject[subjectId].orEmpty()
    else if (subjectId == null) uiState.allQuizQuestions
    else uiState.allQuizQuestions.filter { SubjectCatalog.getSubjectById(it.subjectId).id == subjectId }
    return pool.filter { it.options.size >= 2 && it.correctOptionIndex in it.options.indices }
}

@Composable
internal fun HQuizHome(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensurePracticeBankLoaded() }
    var count by rememberSaveable { mutableIntStateOf(10) }
    val queue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val attempts by viewModel.adaptiveExamAttempts.collectAsStateWithLifecycle()
    val subjects = remember(uiState.subjects) { uiState.subjects.filter { it.id != "farhangian" } }
    val sizes = androidx.compose.runtime.produceState(emptyMap<String, Int>(), uiState.allQuizQuestions) {
        value = withContext(Dispatchers.Default) {
            runCatching {
                if (FlashcardAndQuizBank.isGlobalQuizzes(uiState.allQuizQuestions)) FlashcardAndQuizBank.quizQuestionsBySubject.mapValues { it.value.size }
                else uiState.allQuizQuestions.groupingBy { SubjectCatalog.getSubjectById(it.subjectId).id }.eachCount()
            }.getOrDefault(emptyMap())
        }
    }.value
    val withQ = if (sizes.isEmpty()) subjects else subjects.filter { (sizes[it.id] ?: 0) > 0 }
    HLayer {
        val h = H.c
        Box(Modifier.fillMaxSize().testTag("practice_hero")) {
            HScreen(title = "آزمون", subtitle = "نمره با یک‌سوم منفی", header = {
                Text("تعداد سؤال", style = H.t.label, color = h.ink)
                Spacer(Modifier.height(3.dp))
                HSegments(listOf(5, 10, 20, 40).map { it.fa() }, listOf(5, 10, 20, 40).indexOf(count), h.accent) { count = listOf(5, 10, 20, 40)[it] }
                Spacer(Modifier.height(5.dp))
                HButton("آزمون جامع (${count.fa()} سؤال)", h.accent, icon = Icons.Rounded.PlayArrow, modifier = Modifier.fillMaxWidth().testTag("practice_m28_quick_quiz")) { nav.push(Route.Quiz(null, count)) }
                if (queue.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    HButton("مرور امروز (${queue.size.fa()})", h.bad, filled = false, icon = Icons.Rounded.Replay, modifier = Modifier.fillMaxWidth().testTag("practice_review_button")) { nav.push(Route.Review) }
                }
            }) {
                item(key = "past") { HRow("اصل سؤالات کنکور و نهایی", h.band(5), onClick = { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE)) }, icon = AppIcons.Past, sub = "دفترچه‌های سال‌های قبل با کلید", modifier = Modifier.testTag("practice_exam")) }
                item(key = "sec") { HSection("تست هر درس", h.ink) }
                items(withQ, key = { "q_${it.id}" }) { s ->
                    val last = attempts.filter { it.subjectId == s.id && it.questions.isNotEmpty() }.maxByOrNull { it.startedAtEpochDay }
                    val pct = last?.let { a -> a.questions.count { it.isCorrect } * 100 / a.questions.size }
                    HRow(
                        s.title, subjectBand(s.id), onClick = { nav.push(Route.Quiz(s.id, count)) }, icon = AppIcons.subject(s.id),
                        sub = "${(sizes[s.id] ?: 0).fa()} سؤال" + (pct?.let { " • آخرین: ${it.fa()}٪" } ?: ""),
                        progress = pct?.let { (it / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.testTag("practice_subject_quiz_${s.id}"),
                    )
                }
                if (attempts.isNotEmpty()) {
                    item(key = "hist") { HSection("سابقه آزمون‌ها", h.ink) }
                    val recent = attempts.sortedByDescending { it.startedAtEpochDay }.take(15)
                    items(recent.size, key = { "r_$it" }) { i ->
                        val r = recent[i]
                        val total = r.questions.size
                        val correct = r.questions.count { it.isCorrect }
                        val wrong = r.questions.count { !it.isCorrect && !it.wasSkipped }
                        val pct = if (total == 0) 0 else correct * 100 / total
                        HRow(r.title, if (pct >= 50) h.ok else h.bad, onClick = null, sub = "درست ${correct.fa()}، غلط ${wrong.fa()}، از ${total.fa()}", trailing = "${pct.fa()}٪")
                    }
                }
            }
        }
    }
}

@Composable
internal fun HQuizRun(subjectId: String?, count: Int, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator, source: String? = null) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensurePracticeBankLoaded() }
    val past = M28PastQuiz.isPast(source)
    val seed = rememberSaveable(subjectId, count, source) { Random.nextInt() }
    // v77: past booklets (Hanofer HPastHome «آزمون ترکیبی ۳۰ سؤالی») — built off the main thread
    val pastPool = androidx.compose.runtime.produceState<List<QuizQuestionItem>?>(null, source, seed) {
        if (past) value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            M28PastQuiz.pool(source!!).let { if (source == M28PastQuiz.ALL) it.shuffled(Random(seed)) else it }.let { if (count > 0) it.take(count) else it }
        }
    }.value
    val pool: List<QuizQuestionItem>? = if (past) pastPool else remember(uiState.allQuizQuestions, seed) {
        if (uiState.allQuizQuestions.isEmpty()) null
        else hPool(uiState, subjectId).shuffled(Random(seed)).let { if (count > 0) it.take(count) else it }
    }
    val answers = rememberSaveable(subjectId, seed, saver = listSaver(
        save = { m -> m.entries.flatMap { listOf(it.key, it.value) } },
        restore = { l -> mutableStateMapOf<Int, Int>().apply { l.chunked(2).forEach { if (it.size == 2) put(it[0], it[1]) } } },
    )) { mutableStateMapOf<Int, Int>() }
    var index by rememberSaveable(subjectId, seed) { mutableIntStateOf(0) }
    var finished by rememberSaveable(subjectId, seed) { mutableStateOf(false) }
    val title = if (past) "ادوار" else subjectId?.let { SubjectCatalog.getSubjectById(it).shortTitle } ?: "آزمون جامع"
    HLayer {
        val h = H.c; val t = H.t
        val band = subjectId?.let { subjectBand(it) } ?: h.accent
        if (pool == null) { HScreen(title = title, band = band, onBack = { nav.pop() }) { item { HNote("در حال آماده کردن سؤال‌ها…") } }; return@HLayer }
        if (pool.isEmpty()) { HScreen(title = title, band = band, onBack = { nav.pop() }) { item { HNote("سؤالی برای این بخش نیست؛ درس دیگری را امتحان کن.") } }; return@HLayer }
        val denom = pool.size
        val score = {
            val correct = pool.indices.count { answers[it] == pool[it].correctOptionIndex }
            val wrong = pool.indices.count { answers[it] != null && answers[it] != -1 && answers[it] != pool[it].correctOptionIndex }
            Triple(correct, wrong, (3f * correct - wrong) / (3f * denom) * 100f)
        }
        if (finished) {
            val (correct, wrong, percent) = score()
            val col = if (percent >= 50) h.ok else h.bad
            HScreen(title = "نتیجه $title", subtitle = "با احتساب یک‌سوم نمره منفی", band = band, onBack = { nav.pop() }, header = {
                Column(Modifier.fillMaxWidth().clip(HShape).background(col).padding(8.dp)) {
                    Text("${percent.toInt().fa()}٪", style = t.big, color = h.onOkBad)
                    Text("درست ${correct.fa()} • غلط ${wrong.fa()} • نزده ${(pool.size - correct - wrong).fa()}", style = t.bodyBold, color = h.onOkBad)
                }
                Spacer(Modifier.height(5.dp))
                HButton("بازگشت", band, modifier = Modifier.fillMaxWidth()) { nav.pop() }
            }) {
                item(key = "rv") { HSection("مرور پاسخ‌ها", h.ink) }
                items(pool.size, key = { "rv$it" }) { i ->
                    val q = pool[i]; val a = answers[i]
                    val frame = if (a == null || a == -1) h.line else if (a == q.correctOptionIndex) h.ok else h.bad
                    HFrame(Modifier.padding(horizontal = HPadH, vertical = 3.dp).fillMaxWidth(), onClick = null, frame = frame, frameWidth = 2.dp) { f ->
                        val qInk = if (f) h.onMark else h.ink
                        Row(verticalAlignment = Alignment.Top) {
                            Text("${(i + 1).fa()}.", style = t.bodyBold, color = qInk)
                            Spacer(Modifier.width(3.dp))
                            com.example.ui.quiz.BookletQuestionText(q.questionText, t.bodyBold, qInk, Modifier.weight(1f), labelColor = qInk, compact = true) { s, m -> if ('\\' in s) com.example.ui.quiz.BookletPlainText(s, t.bodyBold, qInk, m) else Text(s.fa(), m, style = t.bodyBold, color = qInk) }
                        }
                        Text("پاسخ درست: ${q.options[q.correctOptionIndex].fa()}", style = t.small, color = if (f) h.onMark else if (h.dark) Color(0xFF7DD87F) else h.ok)
                        if (a != null && a != -1 && a != q.correctOptionIndex && a in q.options.indices) Text("پاسخ تو: ${q.options[a].fa()}", style = t.small, color = if (f) h.onMark else if (h.dark) Color(0xFFFF8A80) else h.bad)
                    }
                }
            }
            return@HLayer
        }
        if (index !in pool.indices) index = index.coerceIn(0, pool.size - 1)
        val q = pool[index]
        val chosen = answers[index]
        val finish = finish@{
            if (finished) return@finish
            val real = HashMap<String, Int>()
            pool.forEachIndexed { i, qq -> answers[i]?.takeIf { it >= 0 }?.let { real[qq.id] = it } }
            viewModel.submitExamAttempt(buildQuizExamAttempt(questions = pool, answeredOptions = real, subjectId = subjectId ?: "mixed", title = "آزمون کوتاه $title"))
            finished = true
        }
        val pick: (Int) -> Unit = { oi -> if (answers[index] == null || answers[index] == -1) answers[index] = oi }
        val pickNow = rememberUpdatedState(pick)
        val optCount = rememberUpdatedState(q.options.size)
        DisposableEffect(Unit) {
            val d: (Int) -> Boolean = { i -> if (i < optCount.value) { pickNow.value(i); true } else false }
            HKeys.digit = d
            onDispose { if (HKeys.digit === d) HKeys.digit = null }
        }
        Box(Modifier.fillMaxSize().testTag("quiz_run").onPreviewKeyEvent { e ->
            // keypad: keys ۱–۴ answer the current question (Moalem28 HKeys.digit)
            val k = when (e.key) { Key.One, Key.NumPad1 -> 0; Key.Two, Key.NumPad2 -> 1; Key.Three, Key.NumPad3 -> 2; Key.Four, Key.NumPad4 -> 3; else -> -1 }
            if (k >= 0 && e.type == KeyEventType.KeyDown) { HKeys.digit?.invoke(k) ?: false } else false
        }) {
            HScreen(title = title, subtitle = "سؤال ${(index + 1).fa()} از ${pool.size.fa()} • تألیفی", band = band, onBack = { nav.pop() }) {
                item(key = "prog") { HProgress((index + 1f) / pool.size, band, Modifier.padding(horizontal = HPadH, vertical = 2.dp)) }
                item(key = "q$index") { HQuestionCard(q, band) }
                item(key = "o$index") { HQuestionOptions(q, chosen, band, pick) }
                if (chosen != null && chosen != -1) item(key = "v$index") {
                    val ok = chosen == q.correctOptionIndex
                    val col = if (ok) h.ok else h.bad
                    Column(Modifier.padding(horizontal = HPadH, vertical = 4.dp).fillMaxWidth().clip(HShape).border(2.dp, col, HShape)) {
                        Row(Modifier.fillMaxWidth().background(col).padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel, null, tint = h.onOkBad, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (ok) "آفرین! درست بود" else "نادرست؛ پاسخ درست سبز شد", style = t.bodyBold, color = h.onOkBad)
                        }
                        val ex = listOf(q.zeroLevelSolution, q.shortcutTechnique).filter { it.isNotBlank() }.joinToString("\n")
                        if (ex.isNotBlank()) Text(ex.fa(), Modifier.padding(horizontal = 8.dp, vertical = 5.dp), style = t.small, color = h.ink)
                    }
                }
                item(key = "btn") {
                    Column(Modifier.padding(horizontal = HPadH, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (index > 0) HButton("قبلی", band, filled = false, modifier = Modifier.weight(1f)) { index-- }
                            if (chosen == null) HButton("رد کردن", band, filled = false, modifier = Modifier.weight(1f)) { answers[index] = -1; if (index < pool.size - 1) index++ else finish() }
                            HButton(if (index < pool.size - 1) "سؤال بعد" else "پایان و نمره", band, modifier = Modifier.weight(1f), enabled = chosen != null) { if (index < pool.size - 1) index++ else finish() }
                        }
                        if (index < pool.size - 1 && answers.isNotEmpty()) HButton("پایان زودتر و نمره", band, filled = false, modifier = Modifier.fillMaxWidth()) { finish() }
                        Text("کلیدهای ۱ تا ۴ گزینه را انتخاب می‌کنند.", style = t.small, color = h.ink2)
                    }
                }
            }
        }
    }
}

/** v78.2: صورت سؤال لایهٔ صفحه‌کلیدی به چیدمان دفترچه (فشرده: بیت‌ها در ۲۴۰dp پلکانی زیر هم). */
@Composable
internal fun HQuestionCard(q: QuizQuestionItem, band: Color) {
    val h = H.c; val t = H.t
    Column(Modifier.padding(horizontal = HPadH, vertical = 4.dp).fillMaxWidth().clip(HShape).border(2.dp, band, HShape).padding(horizontal = 8.dp, vertical = 6.dp).testTag("quiz_question_card")) {
        com.example.ui.quiz.BookletQuestionText(q.questionText, t.bodyBold, h.ink, labelColor = band, compact = true) { s, m -> if ('\\' in s) com.example.ui.quiz.BookletPlainText(s, t.bodyBold, h.ink, m) else Text(s.fa(), m, style = t.bodyBold, color = h.ink) }
    }
}

/** v78.2: گزینه‌های لایهٔ صفحه‌کلیدی (یک سطر / دو‌در‌دو / زیر هم؛ کلیدهای ۱ تا ۴ همان قبلی). */
@Composable
internal fun HQuestionOptions(q: QuizQuestionItem, chosen: Int?, band: Color, pick: (Int) -> Unit) {
    val t = H.t
    com.example.ui.quiz.BookletOptions(q.options, Modifier.padding(horizontal = HPadH, vertical = 3.dp), style = t.body, overhead = 56.dp, compactOverhead = 46.dp, gap = 4.dp, rowGap = 6.dp) { oi, cell, compact ->
        HOption(oi, q.options[oi], chosen, q.correctOptionIndex, band, cell, compact) { pick(oi) }
    }
}

@Composable
private fun HOption(oi: Int, text: String, sel: Int?, answer: Int, band: Color, cell: Modifier = Modifier.padding(horizontal = HPadH, vertical = 3.dp).fillMaxWidth(), compact: Boolean = false, onPick: () -> Unit) {
    val h = H.c; val t = H.t
    val revealed = sel != null && sel != -1
    val right = revealed && oi == answer
    val wrong = revealed && oi == sel && oi != answer
    val fill = when { right -> h.ok; wrong -> h.bad; else -> h.card }
    HFrame(
        cell.testTag("quiz_option_$oi"), onClick = if (revealed) null else onPick,
        frame = when { right -> h.ok; wrong -> h.bad; else -> band }, bg = fill, frameWidth = 2.dp, role = Role.RadioButton,
        padding = if (compact) PaddingValues(horizontal = 4.dp, vertical = 6.dp) else PaddingValues(horizontal = 8.dp, vertical = 6.dp),
    ) { f ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            when {
                right -> Icon(Icons.Rounded.CheckCircle, "درست", tint = h.onOkBad, modifier = Modifier.size(24.dp))
                wrong -> Icon(Icons.Rounded.Cancel, "نادرست", tint = h.onOkBad, modifier = Modifier.size(24.dp))
                else -> HSquare(band, text = (oi + 1).toString(), size = if (compact) 22.dp else 26.dp)
            }
            Spacer(Modifier.width(if (compact) 4.dp else 8.dp))
            val ink = if (f) h.onMark else if (right || wrong) h.onOkBad else h.ink
            com.example.ui.quiz.BookletOptionText(text, t.body, ink, Modifier.weight(1f)) { s, m -> if ('\\' in s) com.example.ui.quiz.BookletPlainText(s, t.body, ink, m) else Text(s.fa(), m, style = t.body, color = ink) }
        }
    }
}

/** Moalem28 HFlash: solid subject-colour front, framed back; «قبلی / برگردان / بعدی». Leitner deck of MyAppCfu. */
@Composable
internal fun HFlash(subjectId: String?, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensurePracticeBankLoaded() }
    val deck = remember(subjectId, uiState.allFlashcards) {
        val pool = if (subjectId != null && FlashcardAndQuizBank.isGlobalFlashcards(uiState.allFlashcards)) FlashcardAndQuizBank.flashcardsBySubject[subjectId].orEmpty()
        else if (subjectId == null) uiState.allFlashcards
        else uiState.allFlashcards.filter { SubjectCatalog.getSubjectById(it.subjectId).id == subjectId }
        pool.filter { (uiState.flashcardProgressMap[it.id]?.leitnerBox ?: 1) < 5 }.sortedBy { uiState.flashcardProgressMap[it.id]?.leitnerBox ?: 1 }.take(20)
    }
    var index by rememberSaveable(subjectId) { mutableIntStateOf(0) }
    var flipped by rememberSaveable(subjectId, index) { mutableStateOf(false) }
    HLayer {
        val h = H.c; val t = H.t
        val band = subjectId?.let { subjectBand(it) } ?: h.accent
        HScreen(title = "فلش‌کارت", subtitle = subjectId?.let { SubjectCatalog.getSubjectById(it).shortTitle } ?: "همهٔ دروس", band = band, onBack = { nav.pop() }) {
            if (deck.isEmpty()) { item { HNote(if (uiState.allFlashcards.isEmpty()) "در حال آماده کردن فلش‌کارت‌ها…" else "برای این درس کارتی نیست.") }; return@HScreen }
            val card = deck[index % deck.size]
            item(key = "card") {
                HFrame(
                    Modifier.padding(horizontal = HPadH, vertical = 4.dp).fillMaxWidth().heightIn(min = 150.dp).testTag("flashcard_face"), onClick = { flipped = !flipped },
                    frame = band, bg = if (flipped) h.card else band, frameWidth = 2.dp, padding = PaddingValues(10.dp),
                    label = if (flipped) "پشت کارت" else "روی کارت",
                ) { f ->
                    Text(if (flipped) "پاسخ" else "سؤال", style = t.label, color = if (f) h.onMark else if (flipped) h.textFor(band) else h.onBand)
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth().heightIn(max = 170.dp).verticalScroll(rememberScrollState()), contentAlignment = Alignment.Center) {
                        Text(
                            (if (flipped) card.backAnswer else card.frontQuestion).fa(), Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                            style = if (flipped) t.body else t.title.copy(fontSize = t.title.fontSize * 1.15f, lineHeight = t.title.lineHeight * 1.15f),
                            color = if (f) h.onMark else if (flipped) h.ink else h.onBand,
                        )
                    }
                }
            }
            item(key = "ctl") {
                Column(Modifier.padding(horizontal = HPadH, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("کارت ${(index % deck.size + 1).fa()} از ${deck.size.fa()}", Modifier.fillMaxWidth(), style = t.bodyBold, color = h.ink, textAlign = TextAlign.Center)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        HButton("قبلی", band, filled = false, modifier = Modifier.weight(1f)) { index = (index - 1 + deck.size) % deck.size }
                        HButton("برگردان", band, filled = false, modifier = Modifier.weight(1f)) { flipped = !flipped }
                        HButton("بعدی", band, modifier = Modifier.weight(1f)) { index = (index + 1) % deck.size }
                    }
                    if (flipped) Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        HButton("بلد بودم", h.ok, filled = false, modifier = Modifier.weight(1f)) { viewModel.answerFlashcard(card, true); index = (index + 1) % deck.size }
                        HButton("بلد نبودم", h.bad, filled = false, modifier = Modifier.weight(1f)) { viewModel.answerFlashcard(card, false); index = (index + 1) % deck.size }
                    }
                }
            }
        }
    }
}
