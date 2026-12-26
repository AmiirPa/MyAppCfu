package com.example.ui.calm.pagestyles

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.calm.ReadingStyle
import com.example.ui.calm.ReadingText
import com.example.ui.calm.faDigits
import com.example.ui.calm.focusUnit
import com.example.ui.calm.reading.ArabicAwareText as PText

/*
 * پنج سبک صفحهٔ تازه برای متن اصلی یک گام. فقط چیدمان و رنگ عوض می‌شود: همهٔ سطرهای متن گام (پاراگراف‌ها، جدول،
 * راهنمای پایان‌ها، فهرست‌ها و بخش‌های «توضیح بیشتر / راه حل / …») به همان ترتیب یا جابه‌جاشده دیده می‌شوند و هیچ
 * جمله‌ای ساخته نمی‌شود. برچسب‌های کوتاه ساختار (شخص، عدد، جنس، «حرف اول / ریشه / پایان») فقط از خود ضمیر و صیغه
 * خوانده می‌شوند. پاراگراف‌ها با همان ReadingText برنامه کشیده می‌شوند (واژه‌نامه، نشان‌گذاری، تمرکز سر جایشان).
 */

private val MAN = Color(0xFF2F6FC0)
private val WOMAN = Color(0xFFD6457E)

/** اندازه‌ها با ضریب کاربر و فاصلهٔ سطرها؛ هرگز زیر ۱۴sp. */
internal class PageType(private val scale: Float, private val spacing: Float, private val base: TextStyle) {
    fun t(size: Float, weight: FontWeight = FontWeight.Normal, lh: Float = 1.6f): TextStyle {
        val s = (size * scale).coerceAtLeast(14f)
        return base.copy(fontSize = s.sp, lineHeight = (s * lh * spacing).sp, fontWeight = weight)
    }
}

@Composable
internal fun rememberPageType(): PageType {
    val scale = pageScale()
    val spacing = pageSpacing()
    val base = MaterialTheme.typography.bodyLarge
    return remember(scale, spacing, base) { PageType(scale, spacing, base) }
}

private fun isMarkChar(c: Char) = c in '\u064B'..'\u065F' || c == '\u0670'
private fun hasLetters(s: String) = s.any { !isMarkChar(it) && it != 'ـ' && !it.isWhitespace() }

/** بازه‌های رنگی یک صیغه: پیشوند (حرف اول + حرکتش) و پایان (بی حرکت حرف پیش از آن). */
internal data class FormRanges(val prefix: IntRange?, val ending: IntRange?, val legendIndex: Int, val parts: StepModel.FormParts)

internal fun formRanges(form: String, endings: List<String>): FormRanges? {
    val f = form.trim()
    val parts = StepModel.splitForm(f, endings) ?: return null
    var endIdx = parts.endingIndex
    while (endIdx < f.length && isMarkChar(f[endIdx])) endIdx++
    val endText = f.substring(endIdx)
    val ending = if (endIdx < f.length && hasLetters(endText)) endIdx until f.length else null
    val legendIndex = if (ending == null) -1 else endings.indexOfFirst { e ->
        val ne = StepModel.normYeh(e).trimStart { isMarkChar(it) }
        ne.isNotEmpty() && StepModel.normYeh(endText) == ne
    }
    val p = parts.prefix.length
    return FormRanges(if (p > 0) 0 until p else null, ending, legendIndex, parts)
}

/**
 * یک کلمهٔ عربی با پیشوند و پایان رنگی: کلمه یک بار و یک‌جا شکل می‌گیرد و رنگ‌ها با برش کشیده می‌شوند
 * (پیوستگی حروف نمی‌شکند). [marker]: ماژیک زیر پایان (دفتر ماژیک).
 */
@Composable
internal fun TwoToneWord(
    word: String,
    prefix: IntRange?,
    ending: IntRange?,
    ink: Color,
    prefixColor: Color,
    endingColor: Color,
    style: TextStyle,
    modifier: Modifier = Modifier,
    marker: Color? = null,
    textAlign: TextAlign? = null
) {
    val text = com.example.ui.learn.rememberFigureText(word, arabic = true)
    var layout by remember(text) { mutableStateOf<TextLayoutResult?>(null) }
    androidx.compose.material3.Text(
        text,
        modifier = modifier.drawWithContent {
            val l = layout
            if (l == null || l.layoutInput.text.text != word || (prefix == null && ending == null)) {
                drawContent(); return@drawWithContent
            }
            val pre = prefix?.let { com.example.ui.learn.colorClipPath(l, listOf(it), size.height) }
            val end = ending?.let { com.example.ui.learn.colorClipPath(l, listOf(it), size.height) }
            if (marker != null && end != null) drawPath(end, marker)
            val both = Path().apply { pre?.let { addPath(it) }; end?.let { addPath(it) } }
            clipPath(both, ClipOp.Difference) { this@drawWithContent.drawContent() }
            if (pre != null) clipPath(pre) { drawText(l, color = prefixColor) }
            if (end != null) clipPath(end) { drawText(l, color = endingColor) }
        },
        style = style,
        color = ink,
        textAlign = textAlign,
        onTextLayout = { layout = it }
    )
}

private val QUOTED_RE = Regex("«[^»]{1,60}»")
private val TATWEEL_QUOTED_RE = Regex("«ـ[^»]{1,8}»")

/** «…» داخل متن به رنگ [color] (مرز رنگ همیشه سر گیومه است، نه وسط کلمه). */
private fun quoted(text: String, color: Color, weight: FontWeight? = FontWeight.Bold): AnnotatedString = buildAnnotatedString {
    append(text)
    if (text.contains('«')) {
        QUOTED_RE.findAll(text).forEach { m ->
            addStyle(SpanStyle(color = color, fontWeight = weight), m.range.first, m.range.last + 1)
        }
    }
}

/* ───────────── ورودی ───────────── */

/**
 * بدنهٔ گام در سبک صفحه. [afterHeading]: «خیلی ساده» همین گام (همان جای قبلی، زیر عنوان).
 * [preview]: پیش‌نمایش کوچک برگهٔ سبک (بی دکمه و بی لمس).
 */
@Composable
fun PageStepBody(
    style: ReadingStyle,
    step: ParsedStep,
    stepIndex: Int,
    stepTotal: Int,
    lessonTraps: List<String>,
    modifier: Modifier = Modifier,
    preview: Boolean = false,
    afterHeading: @Composable () -> Unit = {}
) {
    val p = LocalPagePalette.current ?: pagePalette(style, false)
    Column(modifier.fillMaxWidth().testTag("page_step_${style.name.lowercase()}")) {
        when (style) {
            ReadingStyle.PAGE_IDEA_CARD -> IdeaCardBody(step, stepIndex, stepTotal, lessonTraps, p, preview, afterHeading)
            ReadingStyle.PAGE_CONJ_TABLE ->
                if (step.conjugation != null) ConjTableBody(step, stepIndex, stepTotal, p, afterHeading)
                else BookBody(step, stepIndex, stepTotal, p, Flavor.WHITE, afterHeading) // جدول صرف نیست ← «کتاب سفید»
            ReadingStyle.PAGE_NOTEBOOK -> NotebookBody(step, stepIndex, stepTotal, p, afterHeading)
            ReadingStyle.PAGE_DARK_FOCUS -> BookBody(step, stepIndex, stepTotal, p, Flavor.DARK, afterHeading)
            else -> BookBody(step, stepIndex, stepTotal, p, Flavor.WHITE, afterHeading)
        }
    }
}

/** آیا این سبک برای این گام به «کتاب سفید» برمی‌گردد؟ (برای تست و برگهٔ سبک) */
fun pageStyleFallsBack(style: ReadingStyle, step: ParsedStep): Boolean = style == ReadingStyle.PAGE_CONJ_TABLE && step.conjugation == null

internal enum class Flavor { WHITE, DARK, NOTEBOOK }

/* ───────────── عنوان ───────────── */

@Composable
private fun Kicker(stepIndex: Int, stepTotal: Int, p: PagePalette, ty: PageType) {
    PText(
        "گام ${faDigits(stepIndex + 1)} از ${faDigits(stepTotal)}",
        style = ty.t(14f, FontWeight.Bold, 1.4f),
        color = p.accent,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
private fun Heading(step: ParsedStep, p: PagePalette, ty: PageType, titleSize: Float = 24f, marker: Color? = null) {
    var layout by remember(step.titleMain) { mutableStateOf<TextLayoutResult?>(null) }
    Row(Modifier.fillMaxWidth().focusUnit().padding(bottom = 6.dp), verticalAlignment = Alignment.Bottom) {
        PText(
            step.titleMain,
            style = ty.t(titleSize, FontWeight.Bold, 1.35f),
            color = p.ink,
            onTextLayout = { layout = it },
            modifier = Modifier
                .weight(1f, fill = false)
                .then(
                    if (marker != null) Modifier.drawBehind {
                        // ماژیک زیر نیمهٔ پایین هر سطر عنوان (نه یک کادر بزرگ)
                        val l = layout ?: return@drawBehind
                        for (line in 0 until l.lineCount) {
                            val left = l.getLineLeft(line)
                            val right = l.getLineRight(line)
                            val top = l.getLineTop(line)
                            val bottom = l.getLineBottom(line)
                            val h = (bottom - top) * 0.48f
                            drawRect(marker, Offset(minOf(left, right) - 4f, bottom - h - (bottom - top) * 0.08f), Size(kotlin.math.abs(right - left) + 8f, h))
                        }
                    } else Modifier
                )
        )
        if (!step.titleNote.isNullOrBlank()) {
            Spacer(Modifier.width(8.dp))
            PText("(${step.titleNote})", style = ty.t(16f, FontWeight.Normal, 1.4f), color = p.mute)
        }
    }
}

/* ───────────── کتاب سفید / تمرکز تیره ───────────── */

@Composable
private fun BookBody(step: ParsedStep, stepIndex: Int, stepTotal: Int, p: PagePalette, flavor: Flavor, afterHeading: @Composable () -> Unit) {
    val ty = rememberPageType()
    Kicker(stepIndex, stepTotal, p, ty)
    Heading(step, p, ty)
    afterHeading()
    Spacer(Modifier.height(6.dp))
    GenericBlocks(step, p, ty, flavor)
}

@Composable
private fun GenericBlocks(step: ParsedStep, p: PagePalette, ty: PageType, flavor: Flavor, skipTable: Boolean = false, skipLegend: Boolean = false) {
    val endings = step.endings
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        step.blocks.forEach { b ->
            when (b) {
                is StepBlock.Table -> if (!skipTable) BookTable(b, endings, p, ty, flavor)
                is StepBlock.Legend -> if (!skipLegend) LegendBlock(b, p, ty, flavor)
                is StepBlock.TitledList -> TitledListBlock(b.title, b.items, p, ty, flavor)
                is StepBlock.Bullets -> TitledListBlock(null, b.items, p, ty, flavor)
                is StepBlock.Para -> ParaBlock(b.raw, p, ty)
                is StepBlock.Section -> SectionBlock(b, p, ty)
            }
        }
        step.sections.forEach { SectionBlock(it, p, ty) }
    }
}

@Composable
private fun ParaBlock(raw: String, p: PagePalette, ty: PageType) {
    val t = raw.trim()
    // سطر کوتاهِ «…:» پیش از جدول (مثل «با «یَذْهَبُ» (می‌رود):») کم‌رنگ؛ بقیه با ReadingText برنامه
    if (!t.contains('\n') && t.endsWith(":") && t.length <= 60) {
        PText(t, style = ty.t(16f), color = p.mute, modifier = Modifier.fillMaxWidth().focusUnit())
    } else {
        ReadingText(t, p.accent, cardBullets = true)
    }
}

@Composable
private fun SectionBlock(s: StepBlock.Section, p: PagePalette, ty: PageType) {
    Column(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        PText(s.title, style = ty.t(16f, FontWeight.Bold, 1.4f), color = p.mute, modifier = Modifier.fillMaxWidth().focusUnit())
        Spacer(Modifier.height(4.dp))
        ReadingText(s.body, p.accent, cardBullets = true)
    }
}

@Composable
private fun LegendBlock(b: StepBlock.Legend, p: PagePalette, ty: PageType, flavor: Flavor) {
    val text = remember(b.raw, p) {
        buildAnnotatedString {
            append(b.raw)
            val cap = b.raw.indexOf(b.caption)
            if (b.caption.isNotBlank() && cap >= 0) addStyle(SpanStyle(color = p.accent, fontWeight = FontWeight.Bold), cap, cap + b.caption.length)
            if (b.raw.contains("«ـ")) {
                TATWEEL_QUOTED_RE.findAll(b.raw).forEach { m ->
                    addStyle(SpanStyle(color = p.trap, fontWeight = FontWeight.Bold), m.range.first, m.range.last + 1)
                }
            }
        }
    }
    PText(text, style = ty.t(16f, lh = 1.75f), color = if (flavor == Flavor.DARK) p.mute else p.ink, modifier = Modifier.fillMaxWidth().focusUnit())
}

@Composable
private fun TitledListBlock(title: String?, items: List<String>, p: PagePalette, ty: PageType, flavor: Flavor) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (title != null) {
            Row(Modifier.fillMaxWidth().focusUnit(), verticalAlignment = Alignment.CenterVertically) {
                if (flavor == Flavor.DARK) {
                    Icon(Icons.Outlined.ReportProblem, contentDescription = null, tint = p.accent, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                }
                PText(title, style = ty.t(17f, FontWeight.Bold, 1.4f), color = if (flavor == Flavor.DARK) p.accent else p.ink)
            }
        }
        items.forEachIndexed { i, item ->
            Row(Modifier.fillMaxWidth().focusUnit(), verticalAlignment = Alignment.Top) {
                if (flavor == Flavor.DARK) {
                    Box(
                        Modifier.padding(top = 4.dp).size(28.dp).border(1.5.dp, p.mute, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { PText(faDigits(i + 1), style = ty.t(14f, FontWeight.Bold, 1.2f), color = p.mute) }
                } else {
                    PText("•", style = ty.t(17f, FontWeight.Bold), color = p.accent)
                }
                Spacer(Modifier.width(10.dp))
                PText(quoted(item, if (flavor == Flavor.DARK) p.accent else p.trap), style = ty.t(17f, lh = 1.75f), color = p.ink, modifier = Modifier.weight(1f))
            }
        }
    }
}

private fun personGroups(rows: List<ConjRow>): List<Pair<ConjPerson?, List<ConjRow>>> {
    val out = ArrayList<Pair<ConjPerson?, MutableList<ConjRow>>>()
    rows.forEach { r ->
        val last = out.lastOrNull()
        if (last != null && last.first == r.person) last.second += r else out += r.person to mutableListOf(r)
    }
    return out
}

/** جدول در «کتاب سفید»: ردیف‌به‌ردیف (ضمیر | صیغه | معنی)، گروه‌بندی با شخص اگر صرف است. */
@Composable
private fun BookTable(t: StepBlock.Table, endings: List<String>, p: PagePalette, ty: PageType, flavor: Flavor) {
    Column(Modifier.fillMaxWidth().testTag("page_book_table")) {
        if (!t.lead.isNullOrBlank()) {
            PText(t.lead, style = ty.t(16f), color = p.mute, modifier = Modifier.fillMaxWidth().focusUnit().padding(bottom = 6.dp))
        }
        val groups = if (t.conjugation) personGroups(t.rows) else listOf<Pair<ConjPerson?, List<ConjRow>>>(null to t.rows)
        groups.forEach { (person, rows) ->
            if (person != null) {
                PText(person.label, style = ty.t(15f, FontWeight.Bold, 1.3f), color = p.accent, modifier = Modifier.padding(top = 8.dp, bottom = 2.dp))
            }
            rows.forEach { r -> BookRow(r, endings, p, ty, flavor) }
        }
    }
}

@Composable
private fun BookRow(r: ConjRow, endings: List<String>, p: PagePalette, ty: PageType, flavor: Flavor) {
    Row(Modifier.fillMaxWidth().focusUnit().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        PText(r.pronoun, style = ty.t(18f, lh = 1.5f), color = p.mute, modifier = Modifier.weight(0.24f))
        if (flavor == Flavor.NOTEBOOK) {
            val fr = remember(r.form, endings) { formRanges(r.form, endings) }
            val mark = fr?.legendIndex?.takeIf { it >= 0 }?.let { p.marks[it % p.marks.size] }
            TwoToneWord(r.form, null, if (mark != null) fr?.ending else null, p.ink, p.ink, p.ink, ty.t(21f, FontWeight.Bold, 1.5f), Modifier.weight(0.36f), marker = mark)
        } else {
            PText(r.form, style = ty.t(21f, FontWeight.Bold, 1.5f), color = p.ink, modifier = Modifier.weight(0.36f))
        }
        PText(r.meaning, style = ty.t(15f, lh = 1.45f), color = p.mute, textAlign = TextAlign.Start, modifier = Modifier.weight(0.40f))
    }
}

/* ───────────── دفتر ماژیک ───────────── */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotebookBody(step: ParsedStep, stepIndex: Int, stepTotal: Int, p: PagePalette, afterHeading: @Composable () -> Unit) {
    val ty = rememberPageType()
    val ruleColor = p.rule
    val marginColor = p.margin
    val gap = (ty.t(17f, lh = 1.75f).lineHeight.value).coerceAtLeast(24f)
    Column(
        Modifier
            .fillMaxWidth()
            .testTag("page_notebook_paper")
            .drawBehind {
                val stepPx = gap.sp.toPx()
                var y = stepPx
                while (y < size.height) {
                    drawLine(ruleColor.copy(alpha = 0.55f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                    y += stepPx
                }
                // خط حاشیه (سمت راست در راست‌به‌چپ)
                val x = size.width - 6.dp.toPx()
                drawLine(marginColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.6.dp.toPx())
            }
            .padding(end = 4.dp, start = 14.dp)
    ) {
        Kicker(stepIndex, stepTotal, p, ty)
        Heading(step, p, ty, marker = p.marks.first())
        afterHeading()
        step.legend?.let { lg ->
            if (lg.caption.isNotBlank()) PText(lg.caption, style = ty.t(16f, FontWeight.Bold, 1.5f), color = p.ink, modifier = Modifier.focusUnit())
            FlowRow(
                Modifier.fillMaxWidth().padding(vertical = 6.dp).focusUnit(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                lg.items.forEachIndexed { i, (end, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.background(p.marks[i % p.marks.size], RoundedCornerShape(4.dp)).padding(horizontal = 6.dp)) {
                            PText(end, style = ty.t(19f, FontWeight.Bold, 1.4f), color = p.ink)
                        }
                        Spacer(Modifier.width(6.dp))
                        PText(label, style = ty.t(16f, lh = 1.4f), color = p.ink)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        val endings = step.endings
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            step.blocks.forEach { b ->
                when (b) {
                    is StepBlock.Table -> BookTable(b, endings, p, ty, Flavor.NOTEBOOK)
                    is StepBlock.Legend -> Unit // بالای صفحه با ماژیک آمد
                    is StepBlock.TitledList -> StickyNote(b.title, b.items, p, ty)
                    is StepBlock.Bullets -> TitledListBlock(null, b.items, p, ty, Flavor.NOTEBOOK)
                    is StepBlock.Para -> ParaBlock(b.raw, p, ty)
                    is StepBlock.Section -> SectionBlock(b, p, ty)
                }
            }
            step.sections.forEach { SectionBlock(it, p, ty) }
        }
    }
}

@Composable
private fun StickyNote(title: String, items: List<String>, p: PagePalette, ty: PageType) {
    Surface(
        color = p.tipBg,
        shape = RoundedCornerShape(4.dp),
        shadowElevation = if (com.example.ui.calm.ds.CompactUi.on) 0.dp else 2.dp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).rotate(-1f).testTag("page_sticky_note")
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.focusUnit(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.EditNote, contentDescription = null, tint = p.trap, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                PText(title, style = ty.t(17f, FontWeight.Bold, 1.4f), color = p.trap)
            }
            items.forEach { item ->
                PText(quoted(item, p.trap), style = ty.t(16f, lh = 1.7f), color = p.ink, modifier = Modifier.fillMaxWidth().focusUnit())
            }
        }
    }
}

/* ───────────── جدول صرف ───────────── */

@Composable
private fun ConjTableBody(step: ParsedStep, stepIndex: Int, stepTotal: Int, p: PagePalette, afterHeading: @Composable () -> Unit) {
    val ty = rememberPageType()
    val table = step.conjugation ?: return
    val endings = step.endings
    Kicker(stepIndex, stepTotal, p, ty)
    Heading(step, p, ty)
    afterHeading()
    if (!table.lead.isNullOrBlank()) {
        PText(table.lead, style = ty.t(16f), color = p.mute, modifier = Modifier.fillMaxWidth().focusUnit().padding(bottom = 4.dp))
    }
    // راهنمای پایان‌ها بالای جدول، دو ستونه
    step.legend?.let { lg ->
        if (lg.caption.isNotBlank()) PText(lg.caption, style = ty.t(15f, FontWeight.Bold, 1.4f), color = p.mute, modifier = Modifier.focusUnit())
        lg.items.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth().focusUnit().padding(vertical = 2.dp)) {
                pair.forEach { (end, label) ->
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        PText(end, style = ty.t(19f, FontWeight.Bold, 1.4f), color = p.trap)
                        Spacer(Modifier.width(6.dp))
                        PText(label, style = ty.t(15f, lh = 1.4f), color = p.ink)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    val placed = table.rows.filter { it.person != null && it.number != null }
    val unplaced = table.rows.filter { it.person == null || it.number == null }
    Column(Modifier.fillMaxWidth().testTag("page_conj_grid"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(ConjPerson.FIRST, ConjPerson.SECOND, ConjPerson.THIRD).forEach { person ->
            val rows = placed.filter { it.person == person }
            if (rows.isNotEmpty()) ConjGroup(person, rows, endings, p, ty)
        }
    }
    if (unplaced.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        unplaced.forEach { BookRow(it, endings, p, ty, Flavor.WHITE) }
    }
    Spacer(Modifier.height(12.dp))
    // بقیهٔ متن گام مثل «کتاب سفید»
    GenericBlocks(step, p, ty, Flavor.WHITE, skipTable = true, skipLegend = true)
    // جدول‌های دیگر همین گام (اگر بود) دست‌نخورده
    step.blocks.filterIsInstance<StepBlock.Table>().filter { it !== table }.forEach { BookTable(it, endings, p, ty, Flavor.WHITE) }
}

private fun genderWord(g: Int) = when (g) { 0 -> "مذکر"; 1 -> "مؤنث"; else -> "زن یا مرد" }

@Composable
private fun ConjGroup(person: ConjPerson, rows: List<ConjRow>, endings: List<String>, p: PagePalette, ty: PageType) {
    val twoCols = person != ConjPerson.FIRST
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = p.card,
        border = BorderStroke(1.dp, p.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth().background(p.track.copy(alpha = 0.45f)).padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PText(person.label, style = ty.t(16f, FontWeight.Bold, 1.3f), color = p.ink, modifier = Modifier.weight(0.24f))
                if (twoCols) {
                    GenderHead(0, p, ty, Modifier.weight(0.38f))
                    GenderHead(1, p, ty, Modifier.weight(0.38f))
                } else {
                    GenderHead(2, p, ty, Modifier.weight(0.76f))
                }
            }
            val numbers = rows.mapNotNull { it.number }.distinct()
            numbers.forEach { n ->
                val nRows = rows.filter { it.number == n }
                Box(Modifier.fillMaxWidth().height(1.dp).background(p.outline))
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                    PText(n.label, style = ty.t(15f, lh = 1.3f), color = p.mute, modifier = Modifier.weight(0.24f).padding(horizontal = 12.dp))
                    val masc = nRows.firstOrNull { it.gender == 0 }
                    val fem = nRows.firstOrNull { it.gender == 1 }
                    if (!twoCols || (masc == null && fem == null)) {
                        Column(Modifier.weight(0.76f)) { nRows.forEach { ConjCell(it, endings, p, ty, Modifier.fillMaxWidth()) } }
                    } else {
                        Box(Modifier.width(1.dp).fillMaxHeight().background(p.outline))
                        Column(Modifier.weight(0.38f)) { if (masc != null) ConjCell(masc, endings, p, ty, Modifier.fillMaxWidth()) }
                        Box(Modifier.width(1.dp).fillMaxHeight().background(p.outline))
                        Column(Modifier.weight(0.38f)) { if (fem != null) ConjCell(fem, endings, p, ty, Modifier.fillMaxWidth()) }
                    }
                }
                if (twoCols && (masc(nRows) || fem(nRows))) {
                    nRows.filter { it.gender == 2 }.forEach { r ->
                        Row(Modifier.fillMaxWidth()) {
                            Spacer(Modifier.weight(0.24f))
                            ConjCell(r, endings, p, ty, Modifier.weight(0.76f))
                        }
                    }
                }
            }
        }
    }
}

private fun masc(rows: List<ConjRow>) = rows.any { it.gender == 0 }
private fun fem(rows: List<ConjRow>) = rows.any { it.gender == 1 }

@Composable
private fun GenderHead(g: Int, p: PagePalette, ty: PageType, modifier: Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        com.example.ui.learn.GenderPictogram(1, g, unit = 14.dp)
        Spacer(Modifier.width(4.dp))
        PText(genderWord(g), style = ty.t(14f, FontWeight.Bold, 1.3f), color = when (g) { 0 -> MAN; 1 -> WOMAN; else -> p.ink }.let { if (p.dark && g != 2) it.copy(alpha = 1f) else it })
    }
}

@Composable
private fun ConjCell(r: ConjRow, endings: List<String>, p: PagePalette, ty: PageType, modifier: Modifier) {
    val fr = remember(r.form, endings) { formRanges(r.form, endings) }
    Column(modifier.focusUnit().padding(horizontal = 8.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            PText(r.pronoun, style = ty.t(15f, lh = 1.4f), color = p.mute)
            Spacer(Modifier.width(6.dp))
            TwoToneWord(r.form, null, fr?.ending, p.ink, p.ink, p.trap, ty.t(21f, FontWeight.Bold, 1.45f))
        }
        PText(r.meaning, style = ty.t(14f, lh = 1.35f), color = p.mute, textAlign = TextAlign.Center)
    }
}

/* ───────────── کارت یک‌ایده ───────────── */

private sealed interface Idea {
    data class RowIdea(val row: ConjRow, val no: Int, val of: Int) : Idea
    data class BlockIdea(val block: StepBlock) : Idea
}

private val BOX_CHARS = "│┌┐└┘├┤┬┴┼─═║╔╗╚╝"

/** ایده‌ها: هر صیغهٔ جدول یک کارت؛ هر سطر پاراگراف چندسطری یک کارت (شکل‌های جعبه‌ای یک‌جا). سطر آغاز جدول بالای نقطه‌ها می‌آید. */
private fun ideasOf(step: ParsedStep): List<Idea> = buildList {
    step.blocks.forEach { b ->
        when {
            b is StepBlock.Table -> b.rows.forEachIndexed { i, r -> add(Idea.RowIdea(r, i, b.rows.size)) }
            b is StepBlock.Para && b.raw.contains('\n') && b.raw.none { it in BOX_CHARS } ->
                b.raw.lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { add(Idea.BlockIdea(StepBlock.Para(it))) }
            else -> add(Idea.BlockIdea(b))
        }
    }
    step.sections.forEach { add(Idea.BlockIdea(it)) }
}

@Composable
private fun IdeaCardBody(
    step: ParsedStep,
    stepIndex: Int,
    stepTotal: Int,
    lessonTraps: List<String>,
    p: PagePalette,
    preview: Boolean,
    afterHeading: @Composable () -> Unit
) {
    val ty = rememberPageType()
    val ideas = remember(step) { ideasOf(step) }
    if (ideas.isEmpty()) { BookBody(step, stepIndex, stepTotal, p, Flavor.WHITE, afterHeading); return }
    val endings = step.endings
    // جای کارت فقط در حافظهٔ همین صفحه (بی ذخیره)
    var idx by remember(step) { mutableIntStateOf(if (preview) (ideas.indexOfFirst { it is Idea.RowIdea } + 3).coerceIn(0, ideas.lastIndex) else 0) }
    val i = idx.coerceIn(0, ideas.lastIndex)
    Kicker(stepIndex, stepTotal, p, ty)
    Heading(step, p, ty, titleSize = 20f)
    afterHeading()
    val idea = ideas[i]
    // سطر آغاز جدول (مثل «با «یَذْهَبُ» (می‌رود):») کنار کارت‌های صیغه
    val lead = step.blocks.filterIsInstance<StepBlock.Table>().firstOrNull()?.lead
    if (idea is Idea.RowIdea && !lead.isNullOrBlank()) {
        PText(lead, style = ty.t(16f), color = p.mute, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().focusUnit().padding(top = 4.dp))
    }
    PText(
        if (idea is Idea.RowIdea) "صیغهٔ ${faDigits(idea.no + 1)} از ${faDigits(idea.of)}" else "${faDigits(i + 1)} از ${faDigits(ideas.size)}",
        style = ty.t(15f, FontWeight.Medium, 1.3f),
        color = p.mute,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
    )
    IdeaDots(ideas.size, i, p, Modifier.padding(vertical = 8.dp))
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = p.card,
        shadowElevation = if (p.dark || com.example.ui.calm.ds.CompactUi.on) 0.dp else 1.dp,
        border = if (p.dark) BorderStroke(1.dp, p.outline) else null,
        modifier = Modifier.fillMaxWidth().heightIn(min = if (idea is Idea.RowIdea) 220.dp else 96.dp).testTag("page_idea_card")
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            when (idea) {
                is Idea.RowIdea -> RowIdeaCard(idea.row, endings, p, ty)
                is Idea.BlockIdea -> Column(Modifier.fillMaxWidth()) {
                    when (val b = idea.block) {
                        is StepBlock.Legend -> LegendBlock(b, p, ty, Flavor.WHITE)
                        is StepBlock.TitledList -> TitledListBlock(b.title, b.items, p, ty, Flavor.WHITE)
                        is StepBlock.Bullets -> TitledListBlock(null, b.items, p, ty, Flavor.WHITE)
                        is StepBlock.Para -> ParaBlock(b.raw, p, ty)
                        is StepBlock.Section -> SectionBlock(b, p, ty)
                        is StepBlock.Table -> BookTable(b, endings, p, ty, Flavor.WHITE)
                    }
                }
            }
        }
    }
    if (!preview) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = { if (i > 0) idx = i - 1 },
                enabled = i > 0,
                shape = CircleShape,
                color = p.card,
                border = BorderStroke(1.5.dp, p.outline),
                modifier = Modifier.size(56.dp).semantics { contentDescription = "کارت قبلی" }.testTag("idea_prev")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = if (i > 0) p.ink else p.mute.copy(alpha = 0.5f), modifier = Modifier.size(28.dp))
                }
            }
            Surface(
                onClick = { if (i < ideas.lastIndex) idx = i + 1 },
                enabled = i < ideas.lastIndex,
                shape = RoundedCornerShape(28.dp),
                color = if (i < ideas.lastIndex) p.button else p.track,
                modifier = Modifier.weight(1f).heightIn(min = 56.dp).testTag("idea_next")
            ) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    PText(
                        if (i < ideas.lastIndex && ideas[i + 1] is Idea.RowIdea) "صیغهٔ بعد" else "کارت بعد",
                        style = ty.t(17f, FontWeight.Bold, 1.3f),
                        color = if (i < ideas.lastIndex) p.onButton else p.mute
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = if (i < ideas.lastIndex) p.onButton else p.mute, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
    if (idea is Idea.RowIdea) {
        val tip = remember(idea.row, step, lessonTraps) { runCatching { StepModel.tipFor(idea.row, step, lessonTraps, endings) }.getOrNull() }
        if (tip != null) {
            Spacer(Modifier.height(12.dp))
            Surface(shape = RoundedCornerShape(18.dp), color = p.tipBg, modifier = Modifier.fillMaxWidth().testTag("page_idea_tip")) {
                Row(Modifier.padding(16.dp).focusUnit(), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = p.accent, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    PText(quoted(tip, p.trap), style = ty.t(16f, lh = 1.75f), color = p.ink, modifier = Modifier.weight(1f))
                }
            }
        }
    }
    // همهٔ ایده‌ها یک‌جا (برای مرور سریع)، زیر کارت؛ هیچ تکه‌ای فقط پشت کارت پنهان نمی‌ماند
    if (!preview) {
        Spacer(Modifier.height(16.dp))
        com.example.ui.calm.CollapsiblePartCard(
            part = com.example.ui.calm.LessonPart.NOTE,
            title = "همهٔ متن این گام یک‌جا",
            key = "idea_all_${step.titleMain.hashCode()}_${stepIndex}",
            tag = "page_idea_all"
        ) { GenericBlocks(step, p, ty, Flavor.WHITE) }
    }
}

@Composable
private fun IdeaDots(count: Int, current: Int, p: PagePalette, modifier: Modifier = Modifier) {
    if (count <= 1) return
    if (count > 24) {
        PageProgressBar(current, count, false, modifier.padding(horizontal = 40.dp))
        return
    }
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        repeat(count) { k ->
            val on = k == current
            Box(
                Modifier
                    .padding(horizontal = 2.5.dp)
                    .size(width = if (on) 20.dp else 7.dp, height = 7.dp)
                    .background(if (on) p.accent else if (k < current) p.accent.copy(alpha = 0.45f) else p.track, RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
private fun RowIdeaCard(r: ConjRow, endings: List<String>, p: PagePalette, ty: PageType) {
    val fr = remember(r.form, endings) { formRanges(r.form, endings) }
    val gColor = when (r.gender) { 0 -> MAN; 1 -> WOMAN; else -> p.ink }.let { if (p.dark && r.gender != 2) it.copy(red = (it.red + 0.25f).coerceAtMost(1f), green = (it.green + 0.25f).coerceAtMost(1f), blue = (it.blue + 0.25f).coerceAtMost(1f)) else it }
    if (r.person != null && r.number != null) {
        Surface(shape = RoundedCornerShape(999.dp), color = gColor.copy(alpha = 0.12f), modifier = Modifier.focusUnit()) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                val n = when (r.number) { ConjNumber.SINGULAR -> 1; ConjNumber.DUAL -> 2; else -> 3 }
                com.example.ui.learn.GenderPictogram(if (r.gender == 2) 1 else n, r.gender, unit = 14.dp)
                Spacer(Modifier.width(6.dp))
                val gw = when (r.gender) { 0 -> "مرد"; 1 -> "زن"; else -> "زن یا مرد" }
                PText("${r.person.label} · ${r.number.label} · $gw", style = ty.t(14f, FontWeight.Bold, 1.3f), color = gColor)
            }
        }
        Spacer(Modifier.height(10.dp))
    }
    PText(r.pronoun, style = ty.t(26f, lh = 1.5f), color = p.mute, textAlign = TextAlign.Center, modifier = Modifier.focusUnit())
    TwoToneWord(
        r.form, fr?.prefix, fr?.ending, p.ink, p.prefix, p.ending,
        ty.t(48f, FontWeight.Bold, 1.45f),
        modifier = Modifier.focusUnit().testTag("page_idea_form"),
        textAlign = TextAlign.Center
    )
    PText(r.meaning, style = ty.t(20f, FontWeight.Bold, 1.4f), color = p.ink, textAlign = TextAlign.Center, modifier = Modifier.focusUnit())
    if (fr != null) {
        val parts = fr.parts
        Spacer(Modifier.height(14.dp))
        val f = r.form.trim()
        val preEnd = parts.prefix.length
        val endStart = fr.ending?.first ?: f.length
        val preShown = parts.prefix + if (com.example.ui.learn.ArabicJoin.joinsAcross(f, preEnd)) "ـ" else ""
        val endRaw = f.substring(endStart.coerceAtMost(f.length))
        val endShown = if (endRaw.isNotEmpty()) (if (com.example.ui.learn.ArabicJoin.joinsAcross(f, endStart)) "ـ" else "") + endRaw else ""
        Row(Modifier.fillMaxWidth().focusUnit(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            PartBox(preShown, "حرف اول", "شخص", p.prefix, p, ty, Modifier.weight(1f))
            PText("+", style = ty.t(18f), color = p.mute, modifier = Modifier.padding(horizontal = 4.dp))
            PartBox(f.substring(preEnd, endStart.coerceIn(preEnd, f.length)), "ریشه", parts.rootLetters, p.ink, p, ty, Modifier.weight(1f))
            if (endShown.isNotEmpty()) {
                PText("+", style = ty.t(18f), color = p.mute, modifier = Modifier.padding(horizontal = 4.dp))
                PartBox(endShown, "پایان", "عدد و جنس", p.ending, p, ty, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PartBox(part: String, label: String, sub: String, color: Color, p: PagePalette, ty: PageType, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(16.dp), color = p.ink.copy(alpha = if (p.dark) 0.08f else 0.045f), modifier = modifier.widthIn(min = 64.dp)) {
        Column(Modifier.padding(vertical = 10.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            PText(part, style = ty.t(24f, FontWeight.Bold, 1.4f), color = color, textAlign = TextAlign.Center)
            PText(label, style = ty.t(14f, lh = 1.3f), color = p.mute, textAlign = TextAlign.Center)
            if (sub.isNotBlank()) PText(sub, style = ty.t(14f, lh = 1.3f), color = p.mute, textAlign = TextAlign.Center)
        }
    }
}
