package com.example.ui.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.figures.SvgMotion
import com.example.data.figures.SvgTable
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.reading.currentArabicFont
import com.example.ui.components.rememberFigurePalette

/*
 * جدول‌های شکل درس به‌صورت بومی و خوانا (۱۴sp به بالا، بدون حرکت خودکار؛ ردیف فقط با لمس کاربر پررنگ می‌شود)،
 * و «نمای نموداری» جدول ۱۴ صیغه با آدمک‌های جنسیت‌دار. متن‌ها همان متن‌های شکل‌اند؛ فقط چیدمان عوض شده.
 */

// رنگ‌های ثابت خانه‌های تصویری (زمینهٔ روشن در هر دو تم تا کنتراست بالا بماند)
private val CellInk = Color(0xFF14161A)
private val CellSoftInk = Color(0xFF2F3338)
private val EndingColor = Color(0xFFC2410C)
private val NeutralBg = Color(0xFFF1F0EA)
private val GhayebHead = Color(0xFF1E40AF)
private val MokhatabHead = Color(0xFF047857)
private val MotakallemHead = Color(0xFF9A3412)

/** ردیف تصویری یک صیغه. gender: ۰ مرد، ۱ زن، ۲ زن یا مرد. */
class SighaPic(
    val index: Int,
    val room: Int,
    val gender: Int,
    val count: Int,
    val pronoun: String,
    val verb: String,
    val meaning: String
)

class SighaPictureData(val tense: String, val stem: String, val rows: List<SighaPic>)

/** تشخیص جدول ۱۴ صیغه (ستون ضمیر + ستون ماضی/مضارع، ۱۴ ردیف به ترتیب استاندارد). */
object SighaPictures {
    private val expected = listOf("هو", "هما", "هم", "هي", "هما", "هن", "انت", "انتما", "انتم", "انت", "انتما", "انتن", "انا", "نحن")

    private fun norm(s: String): String = buildString {
        for (ch in s) {
            if (ch in '\u064B'..'\u065F' || ch == '\u0670' || ch == '\u0640') continue
            append(
                when (ch) {
                    'أ', 'إ', 'آ' -> 'ا'
                    'ی', 'ى' -> 'ي'
                    'ک' -> 'ك'
                    else -> ch
                }
            )
        }
    }

    fun from(t: SvgTable): SighaPictureData? {
        if (t.rows.size != 14) return null
        val pi = t.header.indexOfFirst { it.contains("ضمیر") }
        val vi = t.header.indexOfFirst { it.contains("ماضی") }.takeIf { it >= 0 } ?: t.header.indexOfFirst { it.contains("مضارع") }
        if (pi < 0 || vi < 0) return null
        val mi = t.header.indexOfFirst { it.contains("ترجمه") || it.contains("معنا") || it.contains("معنی") }
        for ((i, r) in t.rows.withIndex()) {
            val p = norm(r.getOrElse(pi) { "" }).split(' ', '(').firstOrNull().orEmpty()
            if (p != expected[i]) return null
        }
        val verbs = t.rows.map { it.getOrElse(vi) { "" } }
        if (verbs.any { it.isBlank() }) return null
        val rows = t.rows.mapIndexed { i, r ->
            val room = when { i < 6 -> 1; i < 12 -> 2; else -> 3 }
            val gender = if (room == 3) 2 else if (i % 6 < 3) 0 else 1
            val count = if (room == 3) (if (i == 12) 1 else 2) else (i % 3) + 1
            SighaPic(i, room, gender, count, r[pi], r[vi], if (mi >= 0) r.getOrElse(mi) { "" } else "")
        }
        val tense = if (t.header[vi].contains("ماضی")) "ماضی" else "مضارع"
        return SighaPictureData(tense, commonStem(verbs), rows)
    }

    /** طولانی‌ترین تکهٔ مشترک همهٔ صیغه‌ها (ریشه)؛ بقیهٔ کلمه شناسه/پیشوند است و رنگی می‌شود. */
    internal fun commonStem(words: List<String>): String {
        val shortest = words.minBy { it.length }
        for (len in shortest.length downTo 2) {
            for (s in 0..shortest.length - len) {
                val sub = shortest.substring(s, s + len)
                if (words.all { it.contains(sub) }) return sub
            }
        }
        return ""
    }
}

/** «نمای نموداری» (پیش‌فرض) ⇄ «جدول» برای جدول ۱۴ صیغه؛ شکل اصلی هم یک لمس دورتر می‌ماند. */
@Composable
fun SighaFigureSwitcher(data: SighaPictureData, table: SvgTable, original: @Composable () -> Unit) {
    var tableView by rememberSaveable { mutableStateOf(false) }
    val c = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().testTag("sigha_figure_switcher")) {
        Text(
            if (data.tense == "ماضی") "فعل ماضی با عوض شدن آخرش نشان می‌دهد چه کسی کار را کرده؛ شکل‌ها را ببین."
            else "فعل مضارع با عوض شدن اول و آخرش نشان می‌دهد چه کسی کار را می‌کند؛ شکل‌ها را ببین.",
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
            fontWeight = FontWeight.SemiBold,
            color = c.onSurface
        )
        Row(Modifier.fillMaxWidth().testTag("sigha_figure_toggle"), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("نمای نموداری" to false, "جدول" to true).forEach { (label, isTable) ->
                val on = tableView == isTable
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Tab) { tableView = isTable }
                        .semantics { selected = on }
                        .testTag(if (isTable) "sigha_figure_view_table" else "sigha_figure_view_diagram"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (on) c.primary else c.surface,
                    border = BorderStroke(2.dp, if (on) c.primary else c.outline)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                        Text(label, style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp), fontWeight = FontWeight.Bold, color = if (on) c.onPrimary else c.onSurface)
                    }
                }
            }
        }
        if (tableView) FigureTableSwitcher(table, original) else SighaPictureView(data)
    }
}

/** تصویر هر صیغه: گروه آدمک‌ها، ضمیر، فعل با آخرِ رنگی و معنی؛ در ۳ بلوک غایب/مخاطب/متکلم. */
@Composable
fun SighaPictureView(data: SighaPictureData) {
    val c = MaterialTheme.colorScheme
    val keypad = com.example.ui.keypad.keypadModeActive()
    BoxWithConstraints(Modifier.fillMaxWidth().testTag("sigha_picture_view")) {
        val single = keypad || androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 360
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(
                Triple(1, "غایب (او/آنها، کسی که نیست)", GhayebHead),
                Triple(2, "مخاطب (تو/شما، روبرو)", MokhatabHead),
                Triple(3, "متکلم (من/ما)", MotakallemHead)
            ).forEach { (room, head, col) ->
                val items = data.rows.filter { it.room == room }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        head,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.s)).background(col).padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                    val lines: List<List<SighaPic>> = when {
                        single -> items.map { listOf(it) }
                        room == 3 -> listOf(items)
                        // دو ستون: مرد کنار زن (۱ با ۴، ۲ با ۵، ۳ با ۶)
                        else -> (0 until 3).map { k -> listOf(items[k], items[k + 3]) }
                    }
                    lines.forEach { line ->
                        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            line.forEach { SighaPicCell(it, data, Modifier.weight(1f).fillMaxHeight()) }
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(18.dp).clip(RoundedCornerShape(4.dp)).background(EndingColor))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (data.tense == "ماضی") "بخش نارنجیِ فعل همان شناسه است: آخرِ فعل که نشان می‌دهد چه کسی کار را کرده."
                    else "بخش‌های نارنجیِ فعل (اول و آخر) نشان می‌دهند چه کسی کار را می‌کند.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                    color = c.onSurface
                )
            }
        }
    }
}

@Composable
private fun SighaPicCell(p: SighaPic, data: SighaPictureData, modifier: Modifier) {
    val (bg, line) = when (p.gender) { 0 -> ManBlueBg to ManBlue; 1 -> WomanPinkBg to WomanPink; else -> NeutralBg to Color(0xFF6B5B3E) }
    val who = when (p.gender) { 0 -> "مرد"; 1 -> "زن"; else -> "زن یا مرد" }
    val howMany = when {
        p.room == 3 && p.count > 1 -> "۲ نفر یا بیشتر"
        p.count == 1 -> "۱ نفر"
        p.count == 2 -> "۲ نفر"
        else -> "۳ نفر یا بیشتر"
    }
    val verbText = p.verb.ifBlank { "—" }
    val verbRanges = remember(verbText, data.stem) { sighaColorRanges(verbText, data.stem) }
    Column(
        modifier
            .clip(RoundedCornerShape(Radius.m))
            .background(bg)
            .border(2.dp, line.copy(alpha = 0.55f), RoundedCornerShape(Radius.m))
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) { contentDescription = "صیغهٔ ${(p.index + 1).fa()}، $who، $howMany: ${p.pronoun}، ${p.verb}، ${p.meaning}" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("صیغهٔ ${(p.index + 1).fa()}", style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium), color = CellSoftInk)
        GenderPictogram(p.count, p.gender, unit = 26.dp)
        Text("$who، $howMany", style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold), color = line, textAlign = TextAlign.Center)
        FigText(p.pronoun, arabic = true, style = TextStyle(fontSize = 22.sp, lineHeight = 36.sp), color = CellSoftInk, textAlign = TextAlign.Center)
        // کل فعل یک‌جا شکل می‌گیرد؛ پیشوند/شناسه فقط با برش رنگ نارنجی می‌شود (پیوستگی و حرکات دست نمی‌خورد)
        SplitColorArabicWord(verbText, verbRanges, CellInk, EndingColor, TextStyle(fontSize = 28.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
        if (p.meaning.isNotBlank()) {
            FigText(p.meaning, style = TextStyle(fontSize = 16.sp, lineHeight = 24.sp), color = CellInk, textAlign = TextAlign.Center)
        }
    }
}

/** جدول بومی خوانا ⇄ «شکل اصلی» (همان SVG). */
@Composable
fun FigureTableSwitcher(table: SvgTable, original: @Composable () -> Unit) {
    var showOriginal by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            com.example.ui.components.FigureModeChip("جدول خوانا", selected = !showOriginal) { showOriginal = false }
            com.example.ui.components.FigureModeChip("شکل اصلی", selected = showOriginal) { showOriginal = true }
        }
        if (showOriginal) original() else NativeFigureTable(table)
    }
}

/**
 * جدول بومی: سطرها فقط با لمس کاربر پررنگ می‌شوند. در صفحهٔ باریک با ستون‌های زیاد هر ردیف یک کارت است
 * (ستون اول عنوان کارت، بقیه با نام ستون بالای هر مقدار) تا هیچ برچسبی از قابش بیرون نزند.
 */
@Composable
fun NativeFigureTable(table: SvgTable) {
    val c = MaterialTheme.colorScheme
    val pal = rememberFigurePalette()
    var selected by remember(table) { mutableIntStateOf(-1) }
    fun tone(t: String?): Color = when (t) {
        "info", "blue" -> pal.info
        "good", "green" -> pal.good
        "warn", "orange" -> pal.warn
        "bad", "red" -> pal.bad
        "accent" -> pal.accent
        else -> c.onSurface
    }
    fun clean(s: String) = SvgMotion.cleanTatweelMarks(s)
    val valueStyle = TextStyle(fontSize = 18.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold)
    val labelStyle = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
    Column(Modifier.fillMaxWidth().testTag("figure_native_table"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        table.title?.let { FigText(it, style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp), color = c.onSurface) }
        Text("روی هر ردیف بزن تا پررنگ شود.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val n = table.columnCount
            val grid = n <= 3 || maxWidth >= 600.dp
            val wide = maxWidth >= 420.dp
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (grid) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.xs)).background(c.primaryContainer).padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        table.header.forEach { h ->
                            FigText(clean(h), style = labelStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold), color = c.onPrimaryContainer, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                        }
                    }
                }
                table.rows.forEachIndexed { i, row ->
                    val isSel = selected == i
                    val accent = tone(table.rowTone.getOrNull(i))
                    val shape = RoundedCornerShape(Radius.s)
                    val rowMod = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(if (isSel) c.primary.copy(alpha = 0.16f) else c.surfaceContainerHigh)
                        .border(if (isSel) 3.dp else 1.dp, if (isSel) c.primary else c.outlineVariant, shape)
                        .clickable(role = Role.Button) { selected = if (isSel) -1 else i }
                        .semantics { this.selected = isSel }
                    if (grid) {
                        Row(rowMod.heightIn(min = 48.dp).padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            row.forEachIndexed { k, cell ->
                                FigText(
                                    clean(cell),
                                    style = if (k == 0) valueStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold) else valueStyle.copy(fontSize = 17.sp),
                                    color = if (k == 0) accent else c.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        Row(rowMod.height(IntrinsicSize.Min)) {
                            Box(Modifier.width(6.dp).fillMaxHeight().background(accent))
                            Column(Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                FigText(clean(row.firstOrNull().orEmpty()), style = valueStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = accent)
                                val perLine = if (wide) (n - 1).coerceAtMost(4) else 2
                                (1 until n).chunked(perLine).forEach { ks ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ks.forEach { k ->
                                            Column(Modifier.weight(1f)) {
                                                FigText(clean(table.header.getOrElse(k) { "" }), style = labelStyle, color = c.onSurfaceVariant)
                                                FigText(clean(row.getOrElse(k) { "" }).ifBlank { "—" }, style = valueStyle, color = c.onSurface)
                                            }
                                        }
                                        repeat(perLine - ks.size) { Spacer(Modifier.weight(1f)) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        table.notes.forEach { FigText(clean(it), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), color = c.onSurface) }
    }
}
