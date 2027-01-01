package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.ZeroLesson
import kotlinx.coroutines.async
import com.example.ui.m28.CalloutBody
import com.example.ui.m28.CalloutHeader
import com.example.ui.m28.CalloutPos
import com.example.ui.m28.Compact
import com.example.ui.m28.LessonCallout
import com.example.ui.m28.LocalReadPrefs
import com.example.ui.m28.calloutOf
import com.example.ui.m28.calloutPlan
import com.example.ui.m28.calloutTones
import com.example.ui.m28.compactBrush
import com.example.ui.m28.currentHighlight
import com.example.ui.m28.fixContrast
import com.example.ui.m28.isDark
import com.example.ui.m28.lerpColor
import com.example.ui.m28.readableOn

/*
 * v71: literal port of Moalem28's lesson reader (NotesScreens.LessonNotes / parseBlocks / splitTables / RenderBlock /
 * MdTableRow / inlineMarks / styledInline) for MyAppCfu lessons. The whole lesson (intro, every step, examples,
 * summary, the short check and «این درس را خواندم») is ONE LazyColumn of small blocks built off the main thread:
 * only the rows on screen are composed and measured, nothing per line carries gestures or draw passes, and tables
 * are split into one lazy row each (no intrinsic measurement of the whole table). Text markup: **bold** (subject
 * colour on the soft yellow highlight), ==highlight==, __underline__ — exactly Moalem28's InlineMarks.
 */

@Immutable
internal sealed class LBlock {
    abstract val sec: Int
    abstract val type: Int

    data class H(val text: String, override val sec: Int) : LBlock() { override val type get() = 0 }
    data class P(val text: String, override val sec: Int) : LBlock() { override val type get() = 1 }
    data class Li(val text: String, override val sec: Int) : LBlock() { override val type get() = 2 }
    data class Quote(val title: String, val text: String, override val sec: Int) : LBlock() { override val type get() = 3 }
    data class Table(val rows: List<List<String>>, override val sec: Int) : LBlock() { override val type get() = 4 }
    class TRow(val cells: List<String>, val r: Int, val last: Boolean, val weights: FloatArray, val head: List<String>, override val sec: Int) : LBlock() { override val type get() = 5 }
    data class Formula(val line: String, override val sec: Int) : LBlock() { override val type get() = 6 }
    data class Math(val source: String, override val sec: Int) : LBlock() { override val type get() = 7 }
    data class Diagram(val raw: String, override val sec: Int) : LBlock() { override val type get() = 8 }
    data class Links(val ids: List<String>, override val sec: Int) : LBlock() { override val type get() = 9 }
    data class Sub(val title: String, override val sec: Int) : LBlock() { override val type get() = 10 }
    class Fold(val title: String, val key: String, val inner: List<LBlock>, override val sec: Int) : LBlock() { override val type get() = 11 }
    data class Figures(val step: Int, override val sec: Int) : LBlock() { override val type get() = 12 }
    data class SimpleNote(val step: Int, override val sec: Int) : LBlock() { override val type get() = 13 }
    data class Check(override val sec: Int) : LBlock() { override val type get() = 14 }
    data class Done(override val sec: Int) : LBlock() { override val type get() = 15 }
}

/**
 * v71: the block list is built on the IO pool, not on Dispatchers.Default: opening a lesson also starts the glossary,
 * the path state, the prerequisites and the style preview there, and on a 2-core phone the list waited behind them.
 */
internal val M28FlowScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO)

/** Blocks of one lesson + the first block of every section (for «بخش‌ها» and the header progress). */
internal class M28LessonDoc(val blocks: List<LBlock>, val sectionStart: IntArray)

private val docCache = object : LinkedHashMap<String, M28LessonDoc>(8, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, M28LessonDoc>?): Boolean = size > 8
}

internal fun m28DocKey(lessonId: String, persianDigits: Boolean, titles: Map<String, String>?, showMnemonics: Boolean): String =
    "$lessonId|$persianDigits|$showMnemonics|${System.identityHashCode(titles)}"

internal fun m28LessonDocCached(key: String): M28LessonDoc? = synchronized(docCache) { docCache[key] }

/** Builds (or returns the cached) block list. Pure; called on Dispatchers.Default. */
internal fun buildM28LessonDoc(
    lesson: ZeroLesson,
    sections: List<LessonSection>,
    persianDigits: Boolean,
    titles: Map<String, String>?,
    showMnemonics: Boolean,
): M28LessonDoc {
    val key = m28DocKey(lesson.id, persianDigits, titles, showMnemonics)
    synchronized(docCache) { docCache[key]?.let { return it } }
    val out = ArrayList<LBlock>(256)
    val starts = IntArray(sections.size)
    fun fmt(t: String): String = runCatching { com.example.ui.components.BidiFormatter.formatMixedPersianText(t, persianDigits) }.getOrDefault(t)

    fun text(raw: String, sec: Int, into: MutableList<LBlock> = out) {
        if (raw.isBlank()) return
        val conv = ArrayList<LBlock>()
        for (b in readingBlocksCached(raw, persianDigits, titles)) when (b) {
            is ReadingBlock.MathDisplay -> conv += LBlock.Math(b.source, sec)
            is ReadingBlock.LtrFormulaLine -> conv += LBlock.Formula(b.line, sec)
            is ReadingBlock.LessonLinks -> conv += LBlock.Links(b.ids, sec)
            is ReadingBlock.DiagramOrTable -> {
                val rows = tableRows(b.rawText)
                if (rows != null) conv += LBlock.Table(rows, sec) else conv += LBlock.Diagram(b.rawText, sec)
            }
            is ReadingBlock.RtlTextLine -> {
                val line = b.line
                when (m28LineKind(line)) {
                    M28LineKind.HEADING -> conv += LBlock.H(stripLead(line, "#").trimEnd(':', '：').trim(), sec)
                    M28LineKind.LIST -> conv += LBlock.Li(stripLead(line, "•-*"), sec)
                    M28LineKind.TIP -> conv += LBlock.Quote("نکته", stripLead(line, ">").removePrefix("نکته تستی:").trim(), sec)
                    else -> conv += LBlock.P(line, sec)
                }
            }
        }
        into += splitTables(conv)
    }

    sections.forEachIndexed { si, s ->
        starts[si] = out.size
        when (s) {
            LessonSection.Intro -> {
                val sub = lesson.subtitle.trim()
                val why = lesson.whyStudentsStruggle.trim()
                if (sub.isNotBlank()) text(sub, si)
                if (why.isNotBlank() && why != sub) {
                    out += LBlock.H("از صفر: این درس به زبان ساده", si)
                    text(why, si)
                }
                val gl = lesson.glossary.filter { it.term.isNotBlank() && it.meaning.isNotBlank() }
                if (gl.isNotEmpty()) {
                    out += LBlock.H("کلمه‌های تازه", si)
                    gl.forEach { g -> out += LBlock.Li("**${fmt(g.term.trim())}**: ${fmt(g.meaning.trim())}", si) }
                }
            }
            is LessonSection.Step -> {
                val st = s.step
                val (mainRaw, detail) = splitDetailedPart(st.simpleExplanation)
                val declutter = com.example.data.curriculum.LessonDeclutter1406.enabled
                val view = if (declutter) {
                    com.example.data.curriculum.LessonDeclutter1406.cachedForLesson(lesson.id, declutterRawStepsFor(lesson)).getOrNull(s.index)
                        ?: com.example.data.curriculum.LessonDeclutter1406.step(mainRaw)
                } else com.example.data.curriculum.LessonDeclutter1406.StepView(mainRaw, "", "", emptyList())
                val title = if (declutter) com.example.data.curriculum.LessonDeclutter1406.stepTitle(st.title) else st.title
                out += LBlock.H(
                    if (title.isNotBlank()) "${faDigits(s.index + 1)}. ${fmt(title.trim())}" else "گام ${faDigits(s.index + 1)}", si,
                )
                out += LBlock.SimpleNote(s.index, si)
                text(view.core, si)
                // the step's table / diagram: a `|` table becomes Moalem28 table rows; box art stays a diagram
                if (st.visualDiagramText.isNotBlank()) {
                    val before = out.size
                    text(st.visualDiagramText, si)
                    if (out.size == before) out += LBlock.Diagram(st.visualDiagramText, si)
                }
                out += LBlock.Figures(s.index + 1, si)
                if (view.example.isNotBlank()) { out += LBlock.Sub(com.example.data.curriculum.LessonDeclutter1406.ExampleHead, si); text(view.example, si) }
                if (view.practice.isNotBlank()) { out += LBlock.Sub(com.example.data.curriculum.LessonDeclutter1406.PracticeHead, si); text(view.practice, si) }
                val trick = if (showMnemonics) com.example.data.curriculum.MnemonicPurge1406.display(st.memoryTrick) else ""
                if (trick.isNotBlank()) out += LBlock.Quote("برای اینکه یادت بماند", fmt(trick.trim()), si)
                val more = ArrayList<LBlock>()
                view.more.forEach { part ->
                    if (part.heading.isNotBlank()) more += LBlock.Sub(fmt(part.heading), si)
                    text(part.body, si, more)
                }
                if (detail.isNotBlank()) { more += LBlock.Sub("آموزش کامل و خط‌به‌خط این گام", si); text(detail, si, more) }
                if (more.isNotEmpty()) out += LBlock.Fold(if (declutter) "بیشتر" else "آموزش کامل و خط‌به‌خط این گام", "more_${lesson.id}_${s.index}", more, si)
            }
            is LessonSection.Example -> {
                val e = s.example
                out += LBlock.H("مثال ${faDigits(s.index + 1)}", si)
                text(e.question, si)
                if (e.stepByStepSolution.isNotBlank()) { out += LBlock.Sub("راه حل", si); text(e.stepByStepSolution, si) }
                if (e.commonTrapAlert.isNotBlank()) out += LBlock.Quote("حواست باشد", fmt(e.commonTrapAlert.trim()), si)
            }
            is LessonSection.Summary -> {
                if (s.formulas.isNotEmpty()) {
                    out += LBlock.H("فرمول‌ها و قاعده‌های طلایی", si)
                    s.formulas.forEach { f -> text(if (f.trimStart().startsWith("•")) f else "• $f", si) }
                }
                if (s.memoryHooks.isNotEmpty()) {
                    out += LBlock.H("رمزهای حفظ", si)
                    s.memoryHooks.forEach { out += LBlock.Li(fmt(it.trim()), si) }
                }
                if (s.traps.isNotEmpty()) {
                    out += LBlock.H("دام‌های رایج", si)
                    s.traps.forEach { out += LBlock.Li(fmt(it.trim()), si) }
                }
                if (s.points.isNotEmpty()) {
                    out += LBlock.H("جمع‌بندی در یک نگاه", si)
                    s.points.forEach { out += LBlock.Li(fmt(it.trim()), si) }
                }
            }
            LessonSection.Check -> out += LBlock.Check(si)
        }
    }
    out += LBlock.Done(sections.lastIndex.coerceAtLeast(0))
    return M28LessonDoc(out, starts).also { doc -> synchronized(docCache) { docCache[key] = doc } }
}

private fun stripLead(line: String, marks: String): String {
    var t = line.trim()
    if (t.isNotEmpty() && marks.indexOf(t[0]) >= 0) {
        var i = 0
        while (i < t.length && marks.indexOf(t[i]) >= 0) i++
        t = t.substring(i)
    }
    return t.trim()
}

private val sepCell = Regex("^:?-{2,}:?$")

/** A block whose every line is a `|`/`│` row (no box drawing) → rows of cells; else null (drawn as a diagram). */
private fun tableRows(raw: String): List<List<String>>? {
    if (raw.any { it in "┌┐└┘├┤┬┴┼═║╔╗╚╝" }) return null
    val lines = raw.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.size < 2 || !lines.all { it.contains('|') || it.contains('│') }) return null
    val rows = ArrayList<List<String>>()
    for (l in lines) {
        var t = l.replace('│', '|')
        if (t.startsWith("|")) t = t.substring(1)
        if (t.endsWith("|")) t = t.dropLast(1)
        val cells = t.split("|").map { it.trim() }
        val nonEmpty = cells.filter { it.isNotEmpty() }
        if (nonEmpty.isNotEmpty() && nonEmpty.all { c -> c.replace(" ", "").matches(sepCell) || c.all { it == '─' || it == '-' } }) continue
        rows += cells
    }
    return rows.takeIf { it.size >= 2 }
}

/** Moalem28 splitTables: tables of ≤ 4 columns become one lazy row each, widths from a cheap text-length estimate. */
private fun splitTables(blocks: List<LBlock>): List<LBlock> {
    val out = ArrayList<LBlock>(blocks.size + 16)
    for (b in blocks) {
        if (b !is LBlock.Table || b.rows.size < 2) { out.add(b); continue }
        val ncol = b.rows.maxOf { it.size }.coerceAtLeast(1)
        if (ncol > 4) { out.add(b); continue }
        val w = FloatArray(ncol) { c ->
            val lens = b.rows.map { r -> stripInline(r.getOrElse(c) { "" }).length }
            val longestWord = b.rows.maxOf { r -> r.getOrElse(c) { "" }.split(' ').maxOfOrNull { it.length } ?: 0 }
            maxOf(lens.average().toFloat(), longestWord * 1.2f, 4f).coerceAtMost(60f)
        }
        val sum = w.sum(); for (c in w.indices) w[c] = w[c] / sum
        val head = List(ncol) { b.rows[0].getOrElse(it) { "" } }
        b.rows.forEachIndexed { r, row -> out.add(LBlock.TRow(List(ncol) { row.getOrElse(it) { "" } }, r, r == b.rows.size - 1, w, head, b.sec)) }
    }
    return out
}

// ───────────────────────────── inline marks (Moalem28 FactSheet.kt) ─────────────────────────────

@Immutable
internal data class InlineMarks(val bold: SpanStyle, val highlight: SpanStyle, val underline: SpanStyle)

internal fun stripInline(s: String): String {
    if (!s.contains("**") && !s.contains("==") && !s.contains("__")) return s
    val sb = StringBuilder(s.length)
    var i = 0
    while (i < s.length) {
        val ch = s[i]
        if (ch == '*' || ch == '=' || ch == '_') {
            var j = i
            while (j < s.length && s[j] == ch) j++
            if (j - i != 2) sb.append(s, i, j)
            i = j
        } else { sb.append(ch); i++ }
    }
    return sb.toString()
}

@Composable
internal fun lessonMarks(accent: Color): InlineMarks {
    val cs = MaterialTheme.colorScheme
    val pr = LocalReadPrefs.current
    val hl = currentHighlight()
    return remember(accent, pr.highlight, pr.underline, hl, cs.background) {
        val tint = pr.highlight
        val boldBg = if (tint) (if (cs.isDark) hl.soft.copy(alpha = 0.55f) else hl.soft) else Color.Unspecified
        val boldCol = fixContrast(accent, if (tint) hl.soft else cs.background, 4.5f)
        val ulCol = fixContrast(accent, cs.background, 4.5f)
        InlineMarks(
            bold = SpanStyle(fontWeight = FontWeight.Bold, color = boldCol, background = boldBg),
            highlight = if (pr.highlight) SpanStyle(fontWeight = FontWeight.Bold, background = hl.bg, color = hl.fg)
            else SpanStyle(fontWeight = FontWeight.Bold, color = boldCol),
            underline = SpanStyle(color = ulCol, fontWeight = FontWeight.Medium, textDecoration = if (pr.underline) TextDecoration.Underline else null),
        )
    }
}

/** Moalem28 styledInline: **bold**, ==highlight==, __underline__ (exact two-char markers; an unpaired last one stays). */
internal fun styledInline(t0: String, marks: InlineMarks): AnnotatedString {
    // v78.5: lone / doubled vowel marks repaired before the inline marks are laid out (positions stay consistent)
    val t = com.example.ui.calm.reading.ArabicMarkFix.fix(t0.replace("<br>", "\n").replace("<br/>", "\n"))
    if (!t.contains("**") && !t.contains("==") && !t.contains("__")) return AnnotatedString(t)
    val pos = ArrayList<Int>(); val kind = ArrayList<Int>()
    var i = 0
    while (i < t.length) {
        val ch = t[i]
        val k = when (ch) { '*' -> 0; '=' -> 1; '_' -> 2; else -> -1 }
        if (k < 0) { i++; continue }
        var j = i
        while (j < t.length && t[j] == ch) j++
        if (j - i == 2) { pos.add(i); kind.add(k) }
        i = j
    }
    val keep = BooleanArray(pos.size) { true }
    for (k in 0..2) {
        val idx = kind.indices.filter { kind[it] == k }
        if (idx.size % 2 == 1) keep[idx.last()] = false
    }
    if (keep.none { it }) return AnnotatedString(t)
    return buildAnnotatedString {
        val on = BooleanArray(3)
        var last = 0
        fun flush(end: Int) {
            if (end <= last) return
            val seg = t.substring(last, end)
            var st: SpanStyle? = null
            if (on[0]) st = marks.bold
            if (on[1]) st = st?.merge(marks.highlight) ?: marks.highlight
            if (on[2]) st = st?.merge(marks.underline) ?: marks.underline
            if (st == null) append(seg) else withStyle(st) { append(seg) }
        }
        for (n in pos.indices) {
            if (!keep[n]) continue
            flush(pos[n])
            on[kind[n]] = !on[kind[n]]
            last = pos[n] + 2
        }
        flush(t.length)
    }
}

// ───────────────────────────── the reader list ─────────────────────────────

/** Everything a non-text block needs from the reader (kept in one stable holder so rows skip). */
@Immutable
internal class M28FlowActions(
    val lesson: ZeroLesson,
    val nextLesson: ZeroLesson?,
    val completed: Boolean,
    val chosenOption: Int,
    val onChoose: (Int) -> Unit,
    val onComplete: (Boolean) -> Unit,
    val onNext: (ZeroLesson) -> Unit,
    val onBack: () -> Unit,
    /** v72: the bookmark moved here from the header (Moalem28's header has only the «Tт» text button). */
    val bookmarked: Boolean = false,
    val onBookmark: (() -> Unit)? = null,
)

@Composable
internal fun M28LessonList(
    doc: M28LessonDoc,
    accent: Color,
    state: LazyListState,
    actions: M28FlowActions,
    modifier: Modifier = Modifier,
) {
    val blocks = doc.blocks
    val compact = Compact.on
    val plan = remember(doc) { calloutPlan(blocks) { (it as? LBlock.H)?.text } }
    val mk = lessonMarks(accent)
    val readScale = LocalCalmPrefs.current.readingScale
    val align = LocalReadPrefs.current.textAlign
    val baseBody = MaterialTheme.typography.bodyLarge
    val body = remember(baseBody, readScale) {
        if (readScale == 1f) baseBody else baseBody.copy(fontSize = baseBody.fontSize * readScale, lineHeight = baseBody.lineHeight * readScale)
    }
    if (compact) com.example.ui.m28.RegisterKeyScroll(state)
    LazyColumn(
        modifier.fillMaxSize().wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = 720.dp).testTag("m28_lesson_list"),
        state = state,
        contentPadding = PaddingValues(top = if (compact) 2.dp else 6.dp, bottom = if (compact) 8.dp else 28.dp),
    ) {
        items(blocks.size, key = { "b$it" }, contentType = { blocks[it].type }) { i ->
            val b = blocks[i]
            val cp = plan[i]
            if (cp == null) M28Block(b, accent, mk, body, align, actions)
            else if (b is LBlock.H) CalloutHeader(remember(b.text, mk) { styledInline(b.text, mk) }, cp.first, cp.second == CalloutPos.SOLO, align)
            else CalloutBody(cp.first, cp.second) {
                val tone = calloutTones(cp.first).text
                M28Block(b, tone, lessonMarks(tone), body, align, actions)
            }
        }
    }
}

@Composable
private fun M28Block(b: LBlock, accent: Color, mk: InlineMarks, body: androidx.compose.ui.text.TextStyle, align: TextAlign, actions: M28FlowActions) {
    val cs = MaterialTheme.colorScheme
    val compact = Compact.on
    val hp = if (compact) 8.dp else 18.dp
    when (b) {
        is LBlock.H -> {
            val hcol = remember(accent, cs.background) { fixContrast(accent, cs.background, 4.5f) }
            Row(
                Modifier.padding(start = if (compact) 6.dp else 14.dp, end = if (compact) 6.dp else 14.dp, top = if (compact) 10.dp else 22.dp, bottom = if (compact) 2.dp else 6.dp)
                    .fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = if (cs.isDark) 0.12f else 0.07f)).padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(width = 5.dp, height = 22.dp).clip(CircleShape).background(compactBrush(Brush.verticalGradient(listOf(accent, lerpColor(accent, cs.secondary, 0.5f))), accent)))
                Spacer(Modifier.width(8.dp))
                Text(remember(b.text, mk) { styledInline(b.text, mk) }, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Rtl), fontWeight = FontWeight.Black, color = hcol, textAlign = align)
            }
        }
        is LBlock.P -> Text(
            remember(b.text, mk) { styledInline(b.text, mk) },
            Modifier.padding(horizontal = hp, vertical = if (compact) 4.dp else 8.dp).fillMaxWidth(),
            style = body.copy(textDirection = TextDirection.Rtl), textAlign = align,
            lineHeight = body.lineHeight * if (compact) 1.08f else 1.25f,
        )
        is LBlock.Li -> Row(Modifier.padding(horizontal = hp, vertical = if (compact) 3.dp else 5.dp)) {
            Text(if (compact) "• " else "•  ", color = accent, fontWeight = FontWeight.Black, style = body)
            Text(
                remember(b.text, mk) { styledInline(b.text, mk) }, Modifier.weight(1f),
                style = body.copy(textDirection = TextDirection.Rtl), textAlign = align,
                lineHeight = body.lineHeight * if (compact) 1.0f else 1.12f,
            )
        }
        is LBlock.Quote -> {
            val pr = LocalReadPrefs.current
            val hl = currentHighlight()
            val boxBg = if (pr.highlight) hl.soft else cs.primary.copy(alpha = 0.07f)
            val stroke = if (pr.highlight) hl.stroke else cs.primary.copy(alpha = 0.5f)
            val titleCol = if (!pr.highlight) cs.primary else if (cs.isDark) hl.stroke else lerpColor(hl.stroke, Color.Black, 0.35f)
            val lines = remember(b.text) { b.text.split("\n").map { it.trim() }.filter { it.isNotEmpty() } }
            Column(
                Modifier.padding(horizontal = if (compact) 6.dp else 16.dp, vertical = if (compact) 4.dp else 8.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(boxBg).border(if (compact) 2.dp else 1.5.dp, stroke, RoundedCornerShape(14.dp)).padding(if (compact) 7.dp else 12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lightbulb, null, tint = titleCol, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(b.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = titleCol)
                }
                lines.forEach { line ->
                    Row(Modifier.padding(top = 6.dp)) {
                        if (lines.size > 1) Text("•  ", color = titleCol)
                        Text(
                            remember(line, mk) { styledInline(line.trimStart('•', ' '), mk) }, Modifier.weight(1f), color = cs.onSurface,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, textDirection = TextDirection.Rtl),
                        )
                    }
                }
            }
        }
        is LBlock.Sub -> Row(
            Modifier.padding(start = hp, end = hp, top = if (compact) 6.dp else 12.dp, bottom = 2.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val c = remember(accent, cs.background) { fixContrast(accent, cs.background, 4.5f) }
            Box(Modifier.size(8.dp).clip(CircleShape).background(c))
            Spacer(Modifier.width(8.dp))
            Text(b.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black, color = c)
        }
        is LBlock.TRow -> if (compact) { if (b.r > 0) StackedRow(b.head, b.cells, mk) } else TableRowView(b, mk, accent)
        is LBlock.Table -> Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth().horizontalScroll(rememberScrollState())) {
            val tt = tableTonesFor(accent)
            b.rows.forEachIndexed { r, row ->
                Row(Modifier.background(if (r == 0) tt.first else if (r % 2 == 0) tt.third else cs.surfaceContainer)) {
                    row.forEach { cell ->
                        Text(
                            if (r == 0) AnnotatedString(stripInline(cell)) else styledInline(cell, mk),
                            Modifier.width(140.dp).border(0.5.dp, cs.outlineVariant).padding(horizontal = 8.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.bodyMedium, fontWeight = if (r == 0) FontWeight.Black else null,
                            color = if (r == 0) tt.second else cs.onSurface,
                        )
                    }
                }
            }
        }
        is LBlock.Formula -> CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                remember(b.line, mk) { styledInline(b.line, mk) },
                Modifier.padding(horizontal = hp, vertical = 6.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.08f)).border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                style = body.copy(textDirection = TextDirection.Ltr, fontWeight = FontWeight.SemiBold), color = cs.onSurface, textAlign = TextAlign.Left,
            )
        }
        is LBlock.Math -> Box(
            Modifier.padding(horizontal = hp, vertical = 6.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.08f)).border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            com.example.ui.math.MathFormula(
                source = b.source, fontSize = body.fontSize, color = cs.onSurface,
                persianDigits = com.example.ui.theme.LocalAppThemeController.current.usePersianDigits, fontFamily = body.fontFamily,
            )
        }
        is LBlock.Diagram -> Box(Modifier.padding(horizontal = hp, vertical = 8.dp).fillMaxWidth()) { LessonDiagramCard(b.raw) }
        is LBlock.Links -> {
            val linker = LocalLessonLinker.current
            Column(Modifier.padding(horizontal = hp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                b.ids.forEach { id ->
                    Text(
                        "پیش‌نیاز: رفتن به درس «${linker?.titles?.get(id).orEmpty()}»  ←",
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = 0.10f))
                            .clickable { linker?.open?.invoke(id) }.padding(horizontal = 14.dp, vertical = 11.dp),
                        style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        is LBlock.Fold -> {
            var open by rememberSaveable(b.key) { mutableStateOf(false) }
            val shape = RoundedCornerShape(14.dp)
            Column(Modifier.padding(horizontal = if (compact) 6.dp else 16.dp, vertical = 6.dp).fillMaxWidth().clip(shape).border(1.dp, cs.outlineVariant, shape)) {
                Row(
                    Modifier.fillMaxWidth().clickable { open = !open }.padding(horizontal = 12.dp, vertical = 10.dp).testTag("m28_fold"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(b.title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = fixContrast(accent, cs.background, 4.5f))
                    Icon(if (open) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = cs.onSurfaceVariant)
                }
                if (open) Column(Modifier.padding(bottom = 8.dp)) { b.inner.forEach { M28Block(it, accent, mk, body, align, actions) } }
            }
        }
        is LBlock.Figures -> Column(Modifier.padding(horizontal = hp)) {
            LessonFiguresAt(actions.lesson.id, b.step)
            com.example.ui.learn.MathModelsAt(actions.lesson.id, b.step)
        }
        is LBlock.SimpleNote -> Box(Modifier.padding(horizontal = hp)) { com.example.ui.learn.SimpleStepNote(actions.lesson, b.step) }
        is LBlock.Check -> Column(Modifier.padding(horizontal = hp, vertical = 12.dp)) {
            CheckSection(actions.lesson, actions.chosenOption, actions.onChoose)
        }
        is LBlock.Done -> DoneRows(accent, actions)
    }
}

/** Moalem28 «این فصل را خواندم» row + next / back buttons. */
@Composable
private fun DoneRows(col: Color, a: M28FlowActions) {
    val compact = Compact.on
    val isDone = a.completed
    Column {
        Row(
            Modifier.padding(horizontal = if (compact) 6.dp else 16.dp, vertical = if (compact) 4.dp else 8.dp).padding(top = 12.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(if (isDone) col.copy(alpha = 0.20f) else col.copy(alpha = 0.09f))
                .border(1.dp, col.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .clickable { a.onComplete(!isDone) }.padding(6.dp).testTag("m28_lesson_done"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = isDone, onCheckedChange = { a.onComplete(it) })
            Text(if (isDone) "این درس را خواندم ✓ (مرورش به‌موقع در «امروز» می‌آید)" else "این درس را خواندم", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        }
        com.example.ui.m28.WrapRow(Modifier.padding(if (compact) 6.dp else 16.dp).navigationBarsPadding(), spacing = if (compact) 6.dp else 10.dp) {
            val next = a.nextLesson
            if (next != null) Button(
                onClick = { a.onNext(next) }, modifier = Modifier.testTag("m28_next_lesson"),
                colors = ButtonDefaults.buttonColors(containerColor = col, contentColor = readableOn(col)),
            ) { Text("درس بعد") }
            OutlinedButton(onClick = a.onBack) { Text("برگشت") }
            a.onBookmark?.let { ob -> OutlinedButton(onClick = ob, modifier = Modifier.testTag("m28_bookmark")) { Text(if (a.bookmarked) "نشان‌شده ✓" else "نشان کردن") } }
        }
    }
}

@Composable
private fun tableTonesFor(accent: Color): Triple<Color, Color, Color> {
    val cs = MaterialTheme.colorScheme
    return remember(accent, cs.surfaceContainer, cs.onSurface) {
        val dark = cs.isDark
        val head = lerpColor(cs.surfaceContainer, accent, if (dark) 0.34f else 0.20f)
        val fg = fixContrast(if (dark) lerpColor(accent, Color.White, 0.65f) else lerpColor(accent, Color.Black, 0.45f), head, 4.5f)
        Triple(head, fg, lerpColor(cs.surfaceContainer, accent, if (dark) 0.09f else 0.05f))
    }
}

/** Moalem28 MdTableRow: one row of a split table; grid lines drawn by the row (no intrinsic measurement). */
@Composable
private fun TableRowView(b: LBlock.TRow, mk: InlineMarks, accent: Color) {
    val cs = MaterialTheme.colorScheme
    val rad = 14.dp
    val shape = RoundedCornerShape(
        topStart = if (b.r == 0) rad else 0.dp, topEnd = if (b.r == 0) rad else 0.dp,
        bottomStart = if (b.last) rad else 0.dp, bottomEnd = if (b.last) rad else 0.dp,
    )
    val tt = tableTonesFor(accent)
    val bg = if (b.r == 0) tt.first else if (b.r % 2 == 0) tt.third else cs.surfaceContainer
    val line = cs.outlineVariant
    val texts = remember(b, mk) { b.cells.map { if (b.r == 0) AnnotatedString(stripInline(it).replace("<br>", "\n")) else styledInline(it, mk) } }
    val style = MaterialTheme.typography.bodyMedium.copy(textAlign = if (b.r == 0) TextAlign.Center else TextAlign.Start)
    Row(
        Modifier.padding(start = 16.dp, end = 16.dp, top = if (b.r == 0) 8.dp else 0.dp, bottom = if (b.last) 8.dp else 0.dp)
            .fillMaxWidth().clip(shape).background(bg)
            .drawWithCache {
                val stroke = 0.5.dp.toPx()
                val rtl = layoutDirection == LayoutDirection.Rtl
                val xs = FloatArray((b.weights.size - 1).coerceAtLeast(0))
                var acc = 0f
                for (i in xs.indices) { acc += b.weights[i]; xs[i] = if (rtl) size.width * (1f - acc) else size.width * acc }
                onDrawBehind {
                    for (x in xs) drawLine(line, Offset(x, 0f), Offset(x, size.height), stroke)
                    if (!b.last) drawLine(line, Offset(0f, size.height - stroke / 2), Offset(size.width, size.height - stroke / 2), stroke)
                }
            }
            .border(0.5.dp, line, shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        texts.forEachIndexed { c, t ->
            Text(
                t, color = if (b.r == 0) tt.second else cs.onSurface,
                fontWeight = if (b.r == 0) FontWeight.Black else if (c == 0) FontWeight.Bold else null,
                style = style,
                modifier = Modifier.weight(b.weights[c]).padding(horizontal = 8.dp, vertical = 7.dp),
            )
        }
    }
}

/** Moalem28 StackedTable (small screens): one card of «header: value» lines per row. */
@Composable
private fun StackedRow(head: List<String>, row: List<String>, mk: InlineMarks) {
    val cs = MaterialTheme.colorScheme
    val heads = remember(head) { head.map { stripInline(it).replace("<br>", " ") } }
    val shape = RoundedCornerShape(8.dp)
    Column(
        Modifier.padding(horizontal = 6.dp, vertical = 2.dp).fillMaxWidth().clip(shape).background(cs.surfaceContainer)
            .border(1.dp, cs.outline.copy(alpha = 0.7f), shape).padding(horizontal = 8.dp, vertical = 5.dp),
    ) {
        row.forEachIndexed { c, cell ->
            if (cell.isBlank()) return@forEachIndexed
            val h = heads.getOrElse(c) { "" }
            val text = remember(cell, h, c, mk) {
                buildAnnotatedString {
                    if (h.isNotBlank() && !(c == 0 && heads.size > 1)) {
                        pushStyle(SpanStyle(fontWeight = FontWeight.Black, color = cs.primary)); append(h); append(": "); pop()
                    }
                    append(styledInline(cell, mk))
                }
            }
            Text(text, Modifier.fillMaxWidth().padding(vertical = 1.dp), style = if (c == 0 && heads.size > 1) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium, color = cs.onSurface)
        }
    }
}


/** True once the «معلم ۲۸» block list of [lessonId] is built (screenshot harness / tests). */
internal fun m28LessonDocReady(lessonId: String): Boolean = synchronized(docCache) { docCache.keys.any { it.startsWith("$lessonId|") } }
