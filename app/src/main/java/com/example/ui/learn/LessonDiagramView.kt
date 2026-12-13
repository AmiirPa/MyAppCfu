package com.example.ui.learn

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.example.ui.components.MathDisplay
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.ZeroLesson
import com.example.ui.calm.ExpandableSection
import com.example.ui.calm.PrimaryAction
import com.example.ui.calm.SecondaryAction
import com.example.ui.calm.art.reduceMotion
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.reading.ProvideFigureFont
import kotlinx.coroutines.launch

/** رنگ‌های ثابت جنسیت (آبی مرد، صورتی زن) — پرکنتراست روی زمینهٔ روشن خانه‌ها. */
internal val ManBlue = Color(0xFF2B6CB0)
internal val ManBlueBg = Color(0xFFEAF2FB)
internal val WomanPink = Color(0xFFC2456A)
internal val WomanPinkBg = Color(0xFFFCEDF1)
private val WomanFace = Color(0xFFFCE3D4)

internal fun Int.fa(): String = toString().map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")

/**
 * «با شکل ببین»: کارت تاشوی بخش مقدمهٔ درس (پیش‌فرض بسته تا صفحه خلوت بماند).
 * یک قدم در هر لحظه با «قدم بعد / قبلی»؛ تکه‌های هر قدم پشت سر هم با محوشدن و لغزش کوتاه ظاهر می‌شوند
 * (با «کاهش حرکت» یا «حالت هانوفر» ایستا). لمس محتوا = پخش دوبارهٔ نمایش.
 * متن‌ها با «فونت شکل‌ها و نمودارها».
 */
@Composable
fun LessonDiagramCard(lesson: ZeroLesson, modifier: Modifier = Modifier) {
    val plan = remember(lesson.id) { LessonDiagramPlanner.plan(lesson) }
    if (plan.steps.isEmpty()) return
    var step by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    // عنوان کارت شمارهٔ قدم را دارد؛ بعد از اولین ورق‌زدن، کارت با عوض شدن عنوان باز می‌ماند.
    var navigated by rememberSaveable(lesson.id) { mutableStateOf(false) }
    val s = step.coerceIn(0, plan.steps.lastIndex)
    val cur = plan.steps[s]
    ExpandableSection(
        title = "با شکل ببین · قدم ${(s + 1).fa()} از ${plan.steps.size.fa()}",
        subtitle = cur.title,
        initiallyExpanded = navigated,
        horizontalPadding = 0.dp,
        modifier = modifier.testTag("lesson_diagram_card")
    ) {
        ProvideFigureFont {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StepBody(lesson.id, s, cur, onRecallMiss = {})
                if (plan.steps.size > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (s > 0) SecondaryAction("قدم قبلی", modifier = Modifier.weight(1f).testTag("lesson_diagram_prev")) { navigated = true; step = s - 1 }
                        if (s < plan.steps.lastIndex) PrimaryAction("قدم بعد", modifier = Modifier.weight(1f).testTag("lesson_diagram_next")) { navigated = true; step = s + 1 }
                    }
                }
            }
        }
    }
}

/**
 * «حفظ کن»: کارت تاشوی صفحهٔ «درس تمام شد». اشتباه‌ها فقط از [onRecallMiss] (همان ثبت نتیجهٔ مینی‌چک موجود)
 * و حداکثر یک بار در هر دور ثبت می‌شوند.
 */
@Composable
fun LessonRecallCard(lesson: ZeroLesson, modifier: Modifier = Modifier, onRecallMiss: () -> Unit) {
    val step = remember(lesson.id) { LessonDiagramPlanner.recall(lesson) } ?: return
    ExpandableSection(
        title = step.title,
        subtitle = step.subtitle,
        horizontalPadding = 0.dp,
        modifier = modifier.testTag("lesson_recall_card")
    ) {
        ProvideFigureFont {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                step.blocks.forEach { DiagramBlockView(it, onRecallMiss) }
            }
        }
    }
}

@Composable
private fun StepBody(lessonId: String, stepIndex: Int, cur: BeginnerStep, onRecallMiss: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val still = reduceMotion()
    val n = cur.blocks.size.coerceAtLeast(1)
    val reveal = remember(lessonId, stepIndex) { Animatable(if (still) 99f else 0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(lessonId, stepIndex, still) {
        if (!still) reveal.animateTo(n.toFloat(), tween(420 * n, easing = FastOutSlowInEasing)) else reveal.snapTo(99f)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = !still) { scope.launch { reveal.snapTo(0f); reveal.animateTo(n.toFloat(), tween(420 * n)) } },
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (cur.subtitle.isNotBlank()) FigText(cur.subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
        cur.blocks.forEachIndexed { i, b ->
            Box(Modifier.fillMaxWidth().graphicsLayer {
                val a = (reveal.value - i).coerceIn(0f, 1f)
                alpha = a
                translationY = (1f - a) * 24f
            }) { DiagramBlockView(b, onRecallMiss) }
        }
    }
}

@Composable
private fun DiagramBlockView(b: DBlock, onRecallMiss: () -> Unit = {}) {
    when (b) {
        is DRecall -> RecallView(b, onRecallMiss)
        is DKeyWord -> KeyWordView(b)
        is DLetters -> LettersView(b)
        DHarakat -> HarakatView()
        is DEquation -> EquationView(b)
        is DGenderGrid -> GenderGridView(b)
        is DFlow -> FlowView(b)
        is DTimeline -> TimelineView(b)
        is DConcept -> ConceptView(b)
        is DMath -> LessonMathVisual(b.kind)
        is DNote -> FigText(b.text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        is DBoxes -> SimpleBoxesView(b)
    }
}

@Composable
private fun KeyWordView(b: DKeyWord) {
    val c = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            FigText(
                b.word,
                style = MaterialTheme.typography.displayMedium.copy(textDirection = if (b.ltr) TextDirection.Ltr else TextDirection.Rtl),
                color = ManBlue,
                maxLines = 1,
                arabic = !b.ltr
            )
            FigText(
                if (b.pronunciation != null) "خوانده می‌شود: ${b.pronunciation}" else "تلفظ: نیاز به بازبینی",
                style = MaterialTheme.typography.titleSmall,
                color = c.onSurface
            )
            FigText("معنی: ${b.meaning}", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        if (b.artKey == "walk") WalkingFigure(Modifier.size(72.dp))
    }
}

/** آدمک در حال راه رفتن (تصویر معنی «رفت»). */
@Composable
private fun WalkingFigure(modifier: Modifier) {
    Canvas(modifier.semantics { contentDescription = "دارد می‌رود" }) {
        val w = size.width; val h = size.height
        val st = Stroke(w * 0.09f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawCircle(ManBlue, w * 0.1f, Offset(w * 0.55f, h * 0.14f))
        val p = Path().apply {
            moveTo(w * 0.55f, h * 0.26f); lineTo(w * 0.52f, h * 0.55f)
            moveTo(w * 0.52f, h * 0.55f); lineTo(w * 0.38f, h * 0.85f)
            moveTo(w * 0.52f, h * 0.55f); lineTo(w * 0.66f, h * 0.85f)
            moveTo(w * 0.54f, h * 0.33f); lineTo(w * 0.36f, h * 0.48f)
            moveTo(w * 0.54f, h * 0.33f); lineTo(w * 0.70f, h * 0.46f)
        }
        drawPath(p, ManBlue, style = st)
        val a = Path().apply { moveTo(w * 0.95f, h * 0.93f); lineTo(w * 0.62f, h * 0.93f); moveTo(w * 0.70f, h * 0.88f); lineTo(w * 0.62f, h * 0.93f); lineTo(w * 0.70f, h * 0.98f) }
        drawPath(a, ManBlue, style = Stroke(w * 0.035f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    }
}

@Composable
private fun LettersView(b: DLetters) {
    val c = MaterialTheme.colorScheme
    Column {
        if (b.note != null) FigText(b.note, style = MaterialTheme.typography.titleSmall, color = c.onSurface)
        Spacer(Modifier.height(6.dp))
        CompositionLocalProvider(LocalLayoutDirection provides if (b.ltr) LayoutDirection.Ltr else LayoutDirection.Rtl) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                b.tiles.forEachIndexed { i, t ->
                    Column(
                        Modifier.widthIn(min = 84.dp).clip(RoundedCornerShape(Radius.s)).background(ManBlueBg).padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FigText((i + 1).fa(), style = MaterialTheme.typography.labelMedium, color = Color.White, modifier = Modifier.clip(CircleShape).background(ManBlue).padding(horizontal = 7.dp))
                        FigText(t.letter, arabic = !b.ltr, style = MaterialTheme.typography.displaySmall, color = Color(0xFF14161A))
                        FigText(t.name, style = MaterialTheme.typography.labelMedium, color = Color(0xFF14161A), textAlign = TextAlign.Center)
                        if (t.sound.isNotBlank()) FigText(t.sound, style = MaterialTheme.typography.labelSmall, color = Color(0xFF33363B), textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
private fun HarakatView() {
    val c = MaterialTheme.colorScheme
    Column {
        FigText("این علامت‌های کوچک چه هستند؟", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(Triple("بَ", "فتحه", "صدای «اَ»"), Triple("بِ", "کسره", "صدای «اِ»"), Triple("بُ", "ضمه", "صدای «اُ»"), Triple("بْ", "سکون", "بی‌صدا")).forEach { (g, n, s) ->
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(Radius.s)).background(c.surfaceContainerHigh).padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FigText(g, arabic = true, style = MaterialTheme.typography.headlineMedium, color = c.onSurface)
                    FigText(n, style = MaterialTheme.typography.labelLarge, color = c.onSurface)
                    FigText(s, style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun EquationView(b: DEquation) {
    val c = MaterialTheme.colorScheme
    Column {
        FigText(b.title, style = MaterialTheme.typography.titleMedium, color = c.onSurface)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            b.parts.forEachIndexed { i, p ->
                if (i > 0) FigText(if (i == b.parts.lastIndex) "=" else "+", style = MaterialTheme.typography.headlineMedium, color = c.onSurface, modifier = Modifier.padding(top = 10.dp, start = 4.dp, end = 4.dp))
                val (bg, border) = when (p.role) {
                    1 -> c.primaryContainer to c.primary
                    2 -> c.tertiaryContainer to Color.Transparent
                    else -> c.surfaceContainerHigh to Color.Transparent
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(Radius.s)).background(bg).border(2.dp, border, RoundedCornerShape(Radius.s)),
                        contentAlignment = Alignment.Center
                    ) { FigText(p.text, arabic = true, style = MaterialTheme.typography.headlineSmall, color = if (p.role == 1) c.primary else c.onSurface, maxLines = 1) }
                    FigText(p.caption, style = MaterialTheme.typography.labelSmall, color = c.onSurface, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

/** آدمک‌های جنسیت‌دار: مرد آبی با بدن گرد؛ زن صورتی با روسری و دامن؛ «زن یا مرد» = هر دو کنار هم. */
@Composable
fun GenderPictogram(count: Int, gender: Int, modifier: Modifier = Modifier, unit: Dp = 22.dp) {
    val n = count.coerceIn(1, 3)
    val figures = if (gender == 2) listOf(0, 1) + List((n - 1).coerceAtLeast(0)) { if (it % 2 == 0) 0 else 1 }.take(1) else List(n) { gender }
    Canvas(modifier.size(width = unit * figures.size + 4.dp, height = unit * 1.5f).semantics {
        contentDescription = when (gender) { 0 -> "${n.fa()} مرد"; 1 -> "${n.fa()} زن"; else -> "زن یا مرد" }
    }) {
        val u = unit.toPx()
        figures.forEachIndexed { i, g -> if (g == 0) drawMan(Offset(i * u + u / 2f + 2f, 0f), u) else drawWoman(Offset(i * u + u / 2f + 2f, 0f), u) }
    }
}

private fun DrawScope.drawMan(top: Offset, u: Float) {
    drawCircle(ManBlue, u * 0.22f, Offset(top.x, top.y + u * 0.26f))
    drawRoundRect(ManBlue, Offset(top.x - u * 0.30f, top.y + u * 0.55f), Size(u * 0.60f, u * 0.88f), CornerRadius(u * 0.22f, u * 0.22f))
}

private fun DrawScope.drawWoman(top: Offset, u: Float) {
    // دامن/چادر: ذوزنقه
    val dress = Path().apply {
        moveTo(top.x - u * 0.16f, top.y + u * 0.50f); lineTo(top.x + u * 0.16f, top.y + u * 0.50f)
        lineTo(top.x + u * 0.42f, top.y + u * 1.43f); lineTo(top.x - u * 0.42f, top.y + u * 1.43f); close()
    }
    drawPath(dress, WomanPink)
    // روسری: دایرهٔ صورتی با صورت روشن
    drawCircle(WomanPink, u * 0.27f, Offset(top.x, top.y + u * 0.30f))
    drawOval(WomanFace, Offset(top.x - u * 0.12f, top.y + u * 0.18f), Size(u * 0.24f, u * 0.28f))
}

@Composable
private fun GenderGridView(b: DGenderGrid) {
    val c = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FigText(b.title, style = MaterialTheme.typography.titleSmall, color = c.onSurface)
        val small = LocalConfiguration.current.screenWidthDp < 360
        GenderRow("مذکر (مرد)", b.male, ManBlue, small, b.ltr)
        GenderRow("مؤنث (زن)", b.female, WomanPink, small, b.ltr)
        GenderRow("زن یا مرد", b.first, c.primary, small, b.ltr)
    }
}

@Composable
private fun GenderRow(label: String, cells: List<GCell>, labelColor: Color, small: Boolean, ltr: Boolean) {
    if (cells.isEmpty()) return
    FigText(label, style = MaterialTheme.typography.titleMedium, color = labelColor)
    val rows = if (small) cells.chunked(2) else listOf(cells)
    rows.forEach { r ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            r.forEach { cell -> GenderCell(cell, ltr, Modifier.weight(1f)) }
            repeat((if (small) 2 else cells.size) - r.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun GenderCell(cell: GCell, ltr: Boolean, modifier: Modifier) {
    val (bg, fg) = when (cell.gender) { 0 -> ManBlueBg to ManBlue; 1 -> WomanPinkBg to WomanPink; else -> Color(0xFFF1F0EA) to Color(0xFF3B3F46) }
    Column(
        modifier.clip(RoundedCornerShape(Radius.s)).background(bg).padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GenderPictogram(cell.count, cell.gender)
        FigText(cell.label, style = MaterialTheme.typography.labelMedium, color = Color(0xFF33363B))
        FigText(cell.word, arabic = !ltr, style = MaterialTheme.typography.headlineSmall.copy(textDirection = if (ltr) TextDirection.Ltr else TextDirection.Rtl), color = fg, maxLines = 1)
        FigText(cell.gloss, style = MaterialTheme.typography.labelSmall, color = Color(0xFF33363B), textAlign = TextAlign.Center)
    }
}

@Composable
private fun FlowView(b: DFlow) {
    val c = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        FigText(b.title, style = MaterialTheme.typography.titleSmall, color = c.onSurface, textAlign = TextAlign.Center)
        b.steps.forEachIndexed { i, s ->
            if (i > 0) Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = c.primary, modifier = Modifier.size(20.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.s)).background(c.primaryContainer).padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FigText((i + 1).fa(), style = MaterialTheme.typography.labelLarge, color = c.onPrimary, modifier = Modifier.clip(CircleShape).background(c.primary).padding(horizontal = 8.dp))
                Spacer(Modifier.width(8.dp))
                FigText(s, style = MaterialTheme.typography.bodyMedium, color = c.onPrimaryContainer)
            }
        }
    }
}

@Composable
private fun TimelineView(b: DTimeline) {
    val c = MaterialTheme.colorScheme
    Column {
        FigText(b.title, style = MaterialTheme.typography.titleSmall, color = c.onSurface)
        b.events.forEach { (y, t) ->
            // خط زمان همراه ارتفاع متن کشیده می‌شود (متن چندخطی از خط جدا نمی‌افتد)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min).heightIn(min = 48.dp)) {
                Box(Modifier.width(4.dp).fillMaxHeight().background(c.primary))
                Box(Modifier.size(14.dp).clip(CircleShape).background(c.primary))
                Spacer(Modifier.width(8.dp))
                FigText(y, style = MaterialTheme.typography.titleMedium, color = c.primary, modifier = Modifier.widthIn(min = 52.dp))
                FigText(t, style = MaterialTheme.typography.bodyMedium, color = c.onSurface, modifier = Modifier.weight(1f).padding(vertical = 4.dp))
            }
        }
    }
}

@Composable
private fun ConceptView(b: DConcept) {
    val c = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        FigText(b.root, style = MaterialTheme.typography.titleMedium, color = c.onPrimary, textAlign = TextAlign.Center,
            modifier = Modifier.clip(RoundedCornerShape(Radius.s)).background(c.primary).padding(horizontal = 12.dp, vertical = 6.dp))
        Box(Modifier.width(3.dp).height(14.dp).background(c.primary))
        b.nodes.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                pair.forEach { (t, m) ->
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(Radius.s)).background(c.primaryContainer).border(2.dp, c.primary.copy(alpha = 0.5f), RoundedCornerShape(Radius.s)).padding(8.dp)) {
                        FigText(t, style = MaterialTheme.typography.titleSmall, color = c.onPrimaryContainer)
                        if (m.isNotBlank()) FigText(m, style = MaterialTheme.typography.bodyMedium, color = c.onPrimaryContainer)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/* ───────────── نمایش‌های ریاضی (Canvas با رسم تدریجی خط؛ در «حالت هانوفر» ایستا) ───────────── */

@Composable
fun LessonMathVisual(kind: MathKind) {
    val c = MaterialTheme.colorScheme
    val still = reduceMotion()
    val p = remember(kind) { Animatable(if (!still) 0f else 1f) }
    LaunchedEffect(kind) { if (!still) p.animateTo(1f, tween(1400, easing = FastOutSlowInEasing)) }
    val tm = rememberTextMeasurer()
    val ink = c.onSurface
    val acc = c.primary
    val acc2 = c.tertiary
    val baseStyle = MaterialTheme.typography.labelLarge
    Column {
        FigText(kind.title + " — مثال نمونه", style = MaterialTheme.typography.titleSmall, color = ink)
        Spacer(Modifier.height(4.dp))
        if (kind == MathKind.EQUATION) {
            val lines = listOf("2x + 3 = 7", "2x = 7 − 3", "2x = 4", "x = 4 ÷ 2", "x = 2")
            lines.forEachIndexed { i, l ->
                val a = ((p.value * lines.size) - i).coerceIn(0f, 1f)
                FigText(
                    l,
                    style = MaterialTheme.typography.headlineSmall.copy(textDirection = TextDirection.Ltr),
                    color = if (i == 1) acc else ink,
                    modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = a; translationX = (1f - a) * 40f },
                    textAlign = TextAlign.Center
                )
            }
            FigText("۳ از سمت چپ به راست رفت و علامتش عوض شد (+ ← −).", style = MaterialTheme.typography.bodySmall, color = acc)
            return@Column
        }
        Canvas(Modifier.fillMaxWidth().height(if (kind == MathKind.NUMBER_LINE) 120.dp else 190.dp)) {
            val t = if (kind == MathKind.NUMBER_LINE) 1f else p.value
            val w = size.width; val h = size.height
            val label = baseStyle.copy(fontSize = 14.sp, color = ink, fontWeight = FontWeight.Bold, textDirection = TextDirection.Ltr)
            fun txt(s: String, x: Float, y: Float, col: Color = ink) {
                drawText(tm, MathDisplay.forDisplay(s), Offset(x, y), label.copy(color = col))
            }
            when (kind) {
                MathKind.AREA -> {
                    val cols = 5; val rows = 3
                    val cell = minOf(w * 0.6f / cols, h * 0.7f / rows)
                    val ox = (w - cell * cols) / 2f; val oy = 10f
                    val shown = (t * cols * rows).toInt()
                    for (k in 0 until cols * rows) {
                        val r = k / cols; val col = k % cols
                        val tl = Offset(ox + col * cell, oy + r * cell)
                        if (k < shown) drawRect(acc.copy(alpha = 0.30f), tl, Size(cell, cell))
                        drawRect(ink.copy(alpha = 0.6f), tl, Size(cell, cell), style = Stroke(2f))
                    }
                    drawRect(acc, Offset(ox, oy), Size(cell * cols, cell * rows), style = Stroke(5f))
                    txt("Area = 5 × 3 = 15", ox, oy + cell * rows + 8f, acc)
                    txt("Perimeter = 5+3+5+3 = 16", ox, oy + cell * rows + 28f)
                }
                MathKind.GEOMETRY -> {
                    val a = Offset(w * 0.25f, h * 0.82f); val b = Offset(w * 0.75f, h * 0.82f); val cc = Offset(w * 0.25f, h * 0.12f)
                    drawPartialPath(listOf(a, b, cc, a), t, ink, 5f)
                    drawLine(acc, Offset(a.x, a.y), Offset(a.x + 16f, a.y), 3f); drawLine(acc, Offset(a.x + 16f, a.y), Offset(a.x + 16f, a.y - 16f), 3f)
                    drawLine(acc, Offset(a.x + 16f, a.y - 16f), Offset(a.x, a.y - 16f), 3f)
                    if (t > 0.8f) {
                        txt("a", (a.x + b.x) / 2f, a.y + 4f); txt("b", a.x - 22f, (a.y + cc.y) / 2f); txt("c", (b.x + cc.x) / 2f + 8f, (b.y + cc.y) / 2f - 16f)
                        txt("90°", a.x + 20f, a.y - 34f, acc)
                    }
                }
                MathKind.COORDINATE -> {
                    val cx = w / 2f; val cy = h * 0.82f; val unit = minOf(w / 8f, h / 6f)
                    for (k in -3..3) drawLine(ink.copy(alpha = 0.15f), Offset(cx + k * unit, 0f), Offset(cx + k * unit, h), 1.5f)
                    drawLine(ink, Offset(0f, cy), Offset(w, cy), 3f); drawLine(ink, Offset(cx, 0f), Offset(cx, h), 3f)
                    val pts = (-20..20).map { i -> val x = i / 10f; Offset(cx + x * unit, cy - x * x * unit) }
                    drawPartialPath(pts, t, acc, 5f)
                    for (x in -2..2) if (t * 5 > x + 2) drawCircle(acc2, 7f, Offset(cx + x * unit, cy - x * x * unit))
                    txt("y = x²", cx + unit * 0.3f, 4f, acc)
                    txt("x", w - 16f, cy - 20f); txt("y", cx + 6f, h - 22f)
                }
                MathKind.NUMBER_LINE -> {
                    // محور اعداد مثل کتاب: چپ به راست، منفی‌ها (قرمز) سمت چپ، فلش سمت راست؛ ایستا (بی حرکت)
                    val margin = 16.dp.toPx()
                    val axisY = h - 40.dp.toPx() // جای برچسب‌های زیر محور
                    val unit = (w - 2 * margin) / 11f
                    val x0 = w / 2f
                    fun xOf(v: Int) = x0 + v * unit
                    // محور + فلش در هر دو سر (عددها ادامه دارند)
                    drawLine(ink, Offset(margin * 0.5f, axisY), Offset(w - margin * 0.5f, axisY), 2.dp.toPx())
                    fun arrowHead(tip: Offset, dir: Float, col: Color, len: Float) {
                        val p = Path().apply {
                            moveTo(tip.x, tip.y)
                            lineTo(tip.x - dir * len, tip.y - len * 0.55f)
                            lineTo(tip.x - dir * len, tip.y + len * 0.55f)
                            close()
                        }
                        drawPath(p, col)
                    }
                    arrowHead(Offset(w - margin * 0.2f, axisY), 1f, ink, 9.dp.toPx())
                    arrowHead(Offset(margin * 0.2f, axisY), -1f, ink, 9.dp.toPx())
                    val tickStyle = label.copy(fontSize = 15.sp)
                    // قرمز منفی‌ها در حالت تیره روشن‌تر تا روی زمینهٔ تیره خوانا بماند (فقط رنگ)
                    val negInk = if ((ink.red + ink.green + ink.blue) / 3f > 0.5f) Color(0xFFFF8A80) else Color(0xFFB3261E)
                    for (k in -5..5) {
                        val x = xOf(k)
                        drawLine(ink, Offset(x, axisY - 6.dp.toPx()), Offset(x, axisY + 6.dp.toPx()), 1.5.dp.toPx())
                        val t = MathDisplay.forDisplay(k.toString())
                        val lay = tm.measure(t, tickStyle.copy(color = if (k < 0) negInk else ink))
                        drawText(lay, topLeft = Offset(x - lay.size.width / 2f, axisY + 9.dp.toPx()))
                    }
                    // نیم‌خط x > −2 بالاتر از محور، دایرهٔ توخالی در −2 و فلش در +5
                    val rayY = axisY - 22.dp.toPx()
                    val start = xOf(-2)
                    val end = xOf(5) + unit * 0.45f
                    val r = 6.dp.toPx()
                    drawLine(acc, Offset(start, axisY - 6.dp.toPx()), Offset(start, rayY + r + 1.dp.toPx()), 1.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())))
                    drawLine(acc, Offset(start + r, rayY), Offset(end - 8.dp.toPx(), rayY), 4.dp.toPx())
                    arrowHead(Offset(end, rayY), 1f, acc, 12.dp.toPx())
                    drawCircle(acc, r, Offset(start, rayY), style = Stroke(2.dp.toPx()))
                    val lab = tm.measure(MathDisplay.forDisplay("x > -2"), label.copy(fontSize = 18.sp, color = acc))
                    val mid = (start + end) / 2f
                    drawText(lab, topLeft = Offset(mid - lab.size.width / 2f, rayY - 12.dp.toPx() - lab.size.height))
                }
                MathKind.FRACTION -> {
                    val r = minOf(w * 0.18f, h * 0.38f); val center = Offset(w * 0.27f, h * 0.45f)
                    drawArc(acc, -90f, 270f * t, true, Offset(center.x - r, center.y - r), Size(r * 2, r * 2))
                    drawCircle(ink, r, center, style = Stroke(4f))
                    for (k in 0 until 4) { val ang = Math.toRadians(-90.0 + 90 * k); drawLine(ink, center, Offset(center.x + r * kotlin.math.cos(ang).toFloat(), center.y + r * kotlin.math.sin(ang).toFloat()), 3f) }
                    val bx = w * 0.52f; val bw = w * 0.42f; val bh = h * 0.22f; val by = h * 0.34f
                    for (k in 0 until 4) {
                        val tl = Offset(bx + k * bw / 4f, by)
                        if (k < (t * 3.999f).toInt() + 1 && k < 3) drawRect(acc.copy(alpha = 0.6f), tl, Size(bw / 4f, bh))
                        drawRect(ink, tl, Size(bw / 4f, bh), style = Stroke(3f))
                    }
                    txt("3/4", center.x - 14f, center.y + r + 6f, acc); txt("3/4", bx + bw / 2f - 14f, by + bh + 6f, acc)
                }
                MathKind.STATISTICS -> {
                    val vals = listOf(3, 5, 2, 6, 4); val maxV = 6f
                    val bw = w / (vals.size * 1.6f); val base = h * 0.85f
                    drawLine(ink, Offset(bw * 0.3f, base), Offset(w - bw * 0.3f, base), 3f)
                    vals.forEachIndexed { i, v ->
                        val x = bw * 0.6f + i * bw * 1.5f
                        val bh = (v / maxV) * h * 0.72f * t
                        drawRoundRect(if (i % 2 == 0) acc else acc2, Offset(x, base - bh), Size(bw, bh), CornerRadius(8f, 8f))
                        txt(v.toString(), x + bw / 2f - 5f, base - bh - 20f)
                    }
                }
                MathKind.SETS -> {
                    val r = minOf(w * 0.22f, h * 0.42f)
                    val a = Offset(w / 2f - r * 0.55f, h / 2f); val b = Offset(w / 2f + r * 0.55f, h / 2f)
                    drawCircle(acc.copy(alpha = 0.25f * t), r, a); drawCircle(acc2.copy(alpha = 0.25f * t), r, b)
                    drawCircle(ink, r, a, style = Stroke(4f)); drawCircle(ink, r, b, style = Stroke(4f))
                    txt("A", a.x - r * 0.6f, a.y - 10f); txt("B", b.x + r * 0.45f, b.y - 10f); txt("A∩B", w / 2f - 18f, h / 2f - 10f, acc)
                }
                MathKind.EQUATION -> Unit
            }
        }
    }
}

/** رسم تدریجی یک خط شکسته تا کسر [t] از طول کل. */
private fun DrawScope.drawPartialPath(pts: List<Offset>, t: Float, color: Color, width: Float) {
    if (pts.size < 2) return
    var total = 0f
    for (i in 1 until pts.size) total += (pts[i] - pts[i - 1]).getDistance()
    var left = total * t.coerceIn(0f, 1f)
    val path = Path().apply { moveTo(pts[0].x, pts[0].y) }
    for (i in 1 until pts.size) {
        val seg = (pts[i] - pts[i - 1]).getDistance()
        if (left <= 0f) break
        if (left >= seg) { path.lineTo(pts[i].x, pts[i].y); left -= seg }
        else { val f = left / seg; val q = pts[i - 1] + (pts[i] - pts[i - 1]) * f; path.lineTo(q.x, q.y); left = 0f }
    }
    drawPath(path, color, style = Stroke(width, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
}


/**
 * «حفظ کن»: آدمک جنسیت‌دار یا واژه ← اول در ذهن بگو ← انتخاب/«جواب را نشان بده».
 * کارت اشتباه دوباره به ته صف برمی‌گردد. اولین اشتباه هر بار با onRecallMiss به سازوکار موجود مرور فرستاده می‌شود.
 */
@Composable
private fun RecallView(b: DRecall, onMiss: () -> Unit) {
    val c = MaterialTheme.colorScheme
    var queue by remember(b) { androidx.compose.runtime.mutableStateOf(b.cards.indices.toList()) }
    var chosen by remember(b) { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var revealed by remember(b) { androidx.compose.runtime.mutableStateOf(false) }
    var showHint by remember(b) { androidx.compose.runtime.mutableStateOf(false) }
    var missed by remember(b) { androidx.compose.runtime.mutableStateOf(false) }
    var done by remember(b) { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (b.cards.isNotEmpty()) {
            FigText("${b.title} · کارت ${(done + 1).coerceAtMost(b.cards.size).fa()} از ${b.cards.size.fa()}", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
        }
        val idx = queue.firstOrNull()
        if (idx == null && b.cards.isNotEmpty()) {
            FigText("همهٔ کارت‌ها را درست گفتی!", style = MaterialTheme.typography.titleMedium, color = c.primary)
            SecondaryAction("از اول") { queue = b.cards.indices.toList(); done = 0; chosen = null; revealed = false }
        } else if (idx != null) {
            val card = b.cards[idx]
            val genderColor = when (card.gender) { 0 -> ManBlue; 1 -> WomanPink; else -> c.onSurface }
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.l)).background(c.surfaceContainerLowest).border(2.dp, c.outlineVariant, RoundedCornerShape(Radius.l)).padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (card.gender >= 0) GenderPictogram(card.count, card.gender, unit = 34.dp)
                FigText(card.prompt, style = MaterialTheme.typography.titleMedium, color = genderColor, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (card.stem.isNotBlank()) {
                        FigText(card.stem, arabic = card.gender >= 0, style = MaterialTheme.typography.displaySmall.copy(textDirection = if (card.ltr) TextDirection.Ltr else TextDirection.Rtl), color = c.onSurface)
                    }
                    if (card.options.isNotEmpty() || card.gender >= 0) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier.widthIn(min = 64.dp, max = 200.dp).heightIn(min = 52.dp).clip(RoundedCornerShape(Radius.s)).border(2.dp, genderColor, RoundedCornerShape(Radius.s)).padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            FigText(if (revealed) card.answer else "؟", arabic = card.gender >= 0, style = MaterialTheme.typography.headlineSmall, color = genderColor)
                        }
                    }
                }
                if (card.options.isEmpty() && revealed) {
                    FigText(card.answer, style = MaterialTheme.typography.titleMedium, color = c.primary, textAlign = TextAlign.Center)
                }
                if (showHint && !revealed) FigText("راهنما: ${card.hint}", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
            if (card.options.isNotEmpty()) {
                card.options.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { opt ->
                            val isPicked = chosen == opt
                            val right = opt == card.answer
                            val bg = when {
                                isPicked && right -> c.primaryContainer
                                isPicked -> c.errorContainer
                                revealed && right -> c.primaryContainer
                                else -> c.surface
                            }
                            Box(
                                Modifier.weight(1f).heightIn(min = 52.dp).clip(RoundedCornerShape(Radius.s)).background(bg)
                                    .border(2.dp, if (isPicked || (revealed && right)) c.primary else c.outline, RoundedCornerShape(Radius.s))
                                    .clickable(enabled = !revealed) {
                                        chosen = opt; revealed = true
                                        if (!right && !missed) { missed = true; onMiss() }
                                    },
                                contentAlignment = Alignment.Center
                            ) { FigText(opt, arabic = card.gender >= 0, style = MaterialTheme.typography.headlineSmall, color = c.onSurface) }
                        }
                    }
                }
            }
            if (!b.mnemonic.isNullOrBlank()) {
                FigText("رمز حفظ: ${b.mnemonic}", style = MaterialTheme.typography.titleSmall, color = c.primary)
            }
            FigText("اگر اشتباه کنی، این کارت دوباره برایت می‌آید.", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!revealed) {
                    PrimaryAction("جواب را نشان بده", modifier = Modifier.weight(1f)) { revealed = true }
                    SecondaryAction("راهنمایی", modifier = Modifier.weight(1f)) { showHint = true }
                } else {
                    val wasRight = card.options.isEmpty() || chosen == card.answer
                    if (card.options.isEmpty()) {
                        PrimaryAction("بلد بودم", modifier = Modifier.weight(1f)) {
                            queue = queue.drop(1); done++; chosen = null; revealed = false; showHint = false
                        }
                        SecondaryAction("بلد نبودم", modifier = Modifier.weight(1f)) {
                            if (!missed) { missed = true; onMiss() }
                            queue = queue.drop(1) + idx; chosen = null; revealed = false; showHint = false
                        }
                    } else {
                        PrimaryAction("کارت بعد", modifier = Modifier.weight(1f)) {
                            queue = if (wasRight) queue.drop(1) else queue.drop(1) + idx
                            if (wasRight) done++
                            chosen = null; revealed = false; showHint = false
                        }
                    }
                }
            }
        } else if (!b.mnemonic.isNullOrBlank()) {
            FigText("رمز حفظ: ${b.mnemonic}", style = MaterialTheme.typography.titleSmall, color = c.primary)
        }
    }
}
