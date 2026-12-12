package com.example.ui.wash

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.ui.svgtext.Text

/** یک صیغه (همان داده‌های جدول ۱۴ صیغه؛ هیچ متنی تغییر نکرده). */
class SighaCell(
    val num: String,
    val room: Int,
    val roomName: String,
    val pronoun: String,
    val mazi: String,
    val mozare: String,
    val amr: String,
    val keyHint: String
)

private val rowLabels = listOf("مفرد مذکر", "مفرد مؤنث", "مثنی مذکر", "مثنی مؤنث", "جمع مذکر", "جمع مؤنث")
// ترتیب ردیف‌ها (مفرد م/مؤ، مثنی م/مؤ، جمع م/مؤ) به شمارهٔ صیغه
private val rowCount = listOf(1, 1, 2, 2, 3, 3)
private val ghayebOrder = listOf("۱", "۴", "۲", "۵", "۳", "۶")
private val mokhatabOrder = listOf("۷", "۱۰", "۸", "۱۱", "۹", "۱۲")

/**
 * جدول صیغه‌های «موج رنگ» (wash8): کارت سفید، ستون‌های غائب/مخاطب/متکلم، متکلم در چند ردیف کشیده،
 * شناسه‌ها (پیشوند/پسوند جدا از ریشه) به رنگ درس، تراشه‌های ماضی/مضارع/امر و لمس هر خانه = معنی و رمز.
 * در «حالت هانوفر»/صفحهٔ کوچک: یک گروه شخص در هر لحظه با زبانه‌ها.
 */
@Composable
fun WashSighaGrid(
    rootLabels: List<String>,
    selectedRoot: Int,
    onRoot: (Int) -> Unit,
    maziStem: String,
    mozareStem: String,
    cells: List<SighaCell>,
    onShowClassic: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    var tense by remember { mutableIntStateOf(0) } // ۰ ماضی، ۱ مضارع، ۲ امر
    var selected by remember { mutableStateOf<String?>(null) }
    var room by remember { mutableIntStateOf(1) }
    val small = isSmallScreen()
    val byNum = remember(cells) { cells.associateBy { it.num } }
    val stem = if (tense == 0) maziStem else mozareStem
    val ending = c.primary

    fun word(cell: SighaCell?): String = when {
        cell == null -> ""
        tense == 0 -> cell.mazi
        tense == 1 -> cell.mozare
        else -> cell.amr
    }

    Column(Modifier.fillMaxWidth().testTag("arabic_14_sigha_master_table"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            rootLabels.forEachIndexed { i, l -> WashChip(l, selected = i == selectedRoot, onClick = { onRoot(i); selected = null }) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("ماضی", "مضارع", "امر").forEachIndexed { i, l -> WashChip(l, selected = tense == i, onClick = { tense = i }) }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .clip(WashShapes.l)
                .background(c.surface)
                .border(2.dp, c.outlineVariant, WashShapes.l)
                .padding(8.dp)
        ) {
            val cellView: @Composable (SighaCell?, Modifier, Int) -> Unit = { cell, m, gender ->
                val w = word(cell)
                val isSel = cell != null && cell.num == selected
                Box(
                    m
                        .clip(WashShapes.s)
                        .background(if (isSel) c.primaryContainer else Color.Transparent)
                        .then(if (isSel) Modifier.border(2.dp, c.primary, WashShapes.s) else Modifier)
                        .then(if (cell != null) Modifier.clickable(role = Role.Button) { selected = cell.num } else Modifier)
                        .semantics { if (cell != null) contentDescription = "${cell.roomName}: $w" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        colorize(w, stem, ending, when (gender) { 0 -> ManBlue; 1 -> WomanPink; else -> c.onSurface }),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
            if (small) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("غائب", "مخاطب", "متکلم").forEachIndexed { i, l -> WashChip(l, selected = room == i + 1, onClick = { room = i + 1 }) }
                }
                Spacer(Modifier.height(6.dp))
                val nums = when (room) { 1 -> ghayebOrder; 2 -> mokhatabOrder; else -> listOf("۱۳", "۱۴") }
                nums.forEachIndexed { i, n ->
                    val g = if (room == 3) 2 else i % 2
                    Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                        GenderPictogram(if (room == 3) (if (i == 0) 1 else 2) else rowCount[i], g, unit = 14.dp)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (room == 3) (if (i == 0) "مفرد (زن یا مرد)" else "مثنی و جمع (زن یا مرد)") else rowLabels[i],
                            style = MaterialTheme.typography.labelMedium,
                            color = c.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        cellView(byNum[n], Modifier.weight(1.4f).height(48.dp), g)
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth()) {
                    Spacer(Modifier.weight(1f))
                    listOf("غائب", "مخاطب", "متکلم").forEach {
                        Text(it, style = MaterialTheme.typography.labelLarge, color = c.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(1.2f))
                    }
                }
                Row(Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(3.4f)) {
                        for (r in 0 until 6) {
                            if (r == 2 || r == 4) HorizontalDivider(thickness = 2.dp, color = c.outlineVariant.copy(alpha = 0.5f))
                            Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
                                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                    GenderPictogram(rowCount[r], r % 2, unit = 12.dp)
                                    Spacer(Modifier.width(2.dp))
                                    Text(rowLabels[r], style = MaterialTheme.typography.labelSmall, color = c.onSurface)
                                }
                                cellView(byNum[ghayebOrder[r]], Modifier.weight(1.2f).height(48.dp), r % 2)
                                cellView(byNum[mokhatabOrder[r]], Modifier.weight(1.2f).height(48.dp), r % 2)
                            }
                        }
                    }
                    Column(Modifier.weight(1.2f)) {
                        cellView(byNum["۱۳"], Modifier.fillMaxWidth().height(104.dp), 2)
                        Spacer(Modifier.height(4.dp))
                        cellView(byNum["۱۴"], Modifier.fillMaxWidth().height(208.dp), 2)
                    }
                }
            }
        }
        val sel = selected?.let { byNum[it] }
        WashBox(title = if (sel != null) "${sel.num}. ${sel.roomName}" else null, tone = c.tertiary) {
            if (sel != null) {
                Text("${sel.pronoun} — ${word(sel)}", style = MaterialTheme.typography.titleMedium, color = c.onSurface)
                Text(sel.keyHint, style = MaterialTheme.typography.bodySmall, color = c.onSurface)
            } else {
                Text("شناسه‌ها رنگی شده‌اند؛ روی هر صیغه بزن تا معنی‌اش را ببینی.", style = MaterialTheme.typography.bodySmall, color = c.onSurface)
            }
        }
        WashGhostButton("نمای قبلی جدول (کارت‌ها، رمزها و نقشه)", onClick = onShowClassic, compact = true, modifier = Modifier.fillMaxWidth())
    }
}

/** ریشه به رنگ متن و پیشوند/پسوند (شناسه) به رنگ درس. */
private fun colorize(word: String, stem: String, ending: Color, ink: Color): AnnotatedString {
    if (word.isBlank() || word == "—") return AnnotatedString(word.ifBlank { "—" })
    val i = word.indexOf(stem)
    return buildAnnotatedString {
        if (i < 0) {
            withStyle(SpanStyle(color = ink)) { append(word) }
        } else {
            withStyle(SpanStyle(color = ending, fontWeight = FontWeight.Black)) { append(word.substring(0, i)) }
            withStyle(SpanStyle(color = ink)) { append(stem) }
            withStyle(SpanStyle(color = ending, fontWeight = FontWeight.Black)) { append(word.substring(i + stem.length)) }
        }
    }
}
