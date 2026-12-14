package com.example.ui.learn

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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalConfiguration
import com.example.ui.calm.QuietBox
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.reading.ArabicFontSpec
import com.example.ui.calm.reading.ArabicScript
import com.example.ui.calm.reading.currentArabicFont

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
 * «نمای نموداری» جدول ۱۴ صیغه: ستون‌های غائب/مخاطب/متکلم با آدمک‌های جنسیت‌دار (آبی مرد، صورتی زن،
 * متکلم «زن یا مرد»)، شناسه‌ها (پیشوند/پسوند جدا از ریشه) فقط با رنگ، تراشه‌های ماضی/مضارع/امر و لمس هر خانه = معنی و رمز.
 * صفحهٔ کوچک (< ۳۶۰dp): یک گروه شخص در هر لحظه با زبانه‌ها. داده‌ها همان ردیف‌های جدول موجود است.
 */
@Composable
fun SighaDiagramGrid(
    rootLabels: List<String>,
    selectedRoot: Int,
    onRoot: (Int) -> Unit,
    maziStem: String,
    mozareStem: String,
    cells: List<SighaCell>
) {
    val c = MaterialTheme.colorScheme
    var tense by remember { mutableIntStateOf(0) } // ۰ ماضی، ۱ مضارع، ۲ امر
    var selected by remember { mutableStateOf<String?>(null) }
    var room by remember { mutableIntStateOf(1) }
    val small = LocalConfiguration.current.screenWidthDp < 360
    val arabicSpec = currentArabicFont()
    val byNum = remember(cells) { cells.associateBy { it.num } }
    val stem = if (tense == 0) maziStem else mozareStem
    val ending = c.primary

    fun word(cell: SighaCell?): String = when {
        cell == null -> ""
        tense == 0 -> cell.mazi
        tense == 1 -> cell.mozare
        else -> cell.amr
    }

    Column(Modifier.fillMaxWidth().testTag("arabic_14_sigha_diagram"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            rootLabels.forEachIndexed { i, l -> SighaChip(l, selected = i == selectedRoot, onClick = { onRoot(i); selected = null }) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("ماضی", "مضارع", "امر").forEachIndexed { i, l -> SighaChip(l, selected = tense == i, onClick = { tense = i }) }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.l))
                .background(c.surface)
                .border(2.dp, c.outlineVariant, RoundedCornerShape(Radius.l))
                .padding(8.dp)
        ) {
            val cellView: @Composable (SighaCell?, Modifier, Int) -> Unit = { cell, m, gender ->
                val w = word(cell)
                val isSel = cell != null && cell.num == selected
                Box(
                    m
                        .clip(RoundedCornerShape(Radius.xs))
                        .background(if (isSel) c.primaryContainer else Color.Transparent)
                        .then(if (isSel) Modifier.border(2.dp, c.primary, RoundedCornerShape(Radius.xs)) else Modifier)
                        .then(if (cell != null) Modifier.clickable(role = Role.Button) { selected = cell.num } else Modifier)
                        .semantics { if (cell != null) contentDescription = "${cell.roomName}: $w" },
                    contentAlignment = Alignment.Center
                ) {
                    val shownWord = w.ifBlank { "—" }
                    SplitColorArabicWord(
                        shownWord,
                        remember(shownWord, stem) { sighaColorRanges(shownWord, stem) },
                        when (gender) { 0 -> ManBlue; 1 -> WomanPink; else -> c.onSurface },
                        ending,
                        MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
            if (small) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("غائب", "مخاطب", "متکلم").forEachIndexed { i, l -> SighaChip(l, selected = room == i + 1, onClick = { room = i + 1 }) }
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
        QuietBox(title = if (sel != null) "${sel.num}. ${sel.roomName}" else null) {
            if (sel != null) {
                FigText("${sel.pronoun} — ${word(sel)}", style = MaterialTheme.typography.titleMedium, color = c.onSurface)
                FigText(sel.keyHint, style = MaterialTheme.typography.bodySmall, color = c.onSurface)
            } else {
                Text("شناسه‌ها رنگی شده‌اند؛ روی هر صیغه بزن تا معنی‌اش را ببینی.", style = MaterialTheme.typography.bodySmall, color = c.onSurface)
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun SighaChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { FigText(label, style = MaterialTheme.typography.labelLarge) },
        modifier = Modifier.heightIn(min = 40.dp)
    )
}

/**
 * ریشه به رنگ متن و پیشوند/پسوند (شناسه) به رنگ درس — فقط رنگ (هم‌قلم و هم‌وزن تا حروف به هم بچسبند)،
 * مرزها پس از حرکات حرف (حرکت هرگز از حرفش جدا رنگ نمی‌شود)، و کل کلمه با «فونت عبارات عربی».
 */
internal fun colorize(word: String, stem: String, ending: Color, ink: Color, spec: ArabicFontSpec): AnnotatedString {
    if (word.isBlank() || word == "—") return AnnotatedString(word.ifBlank { "—" })
    val i = word.indexOf(stem)
    if (i < 0) {
        val base = figureAnnotated(word, spec, null, arabic = true)
        return buildAnnotatedString { append(base); addStyle(SpanStyle(color = ink), 0, word.length) }
    }
    // مرزهای رنگ (پس از حرکات حرف)؛ متن ذخیره‌شده دست نمی‌خورد، فقط در نمایش در هر مرزی که دو حرف به هم می‌چسبند
    // یک «اتصال‌دهندهٔ بی‌پهنا» (U+200D) دو طرف مرز گذاشته می‌شود تا حتی اگر گوشی متن را سر مرز رنگ تکه کند،
    // حرف پیش از مرز شکل وسط/اول و حرف پس از مرز شکل وسط/آخر خودش را نگه دارد (کلمه بریده دیده نشود).
    val (s1, _) = ArabicScript.expandOverMarks(word, i, i)
    val (s2, _) = ArabicScript.expandOverMarks(word, i + stem.length, i + stem.length)
    val cuts = listOf(s1, s2).filter { it in 1 until word.length }.distinct().sorted()
    val sb = StringBuilder(word.length + 4)
    val map = IntArray(word.length + 1)
    for (idx in 0..word.length) {
        if (idx in cuts && ArabicJoin.joinsAcross(word, idx)) {
            sb.append(ArabicJoin.ZWJ) // سمت پیشین مرز
            map[idx] = sb.length
            sb.append(ArabicJoin.ZWJ) // سمت پسین مرز
        } else map[idx] = sb.length
        if (idx < word.length) sb.append(word[idx])
    }
    val shown = sb.toString()
    val base = figureAnnotated(shown, spec, null, arabic = true)
    return buildAnnotatedString {
        append(base)
        addStyle(SpanStyle(color = ink), 0, shown.length)
        if (s1 > 0) addStyle(SpanStyle(color = ending), 0, map[s1])
        if (s2 < word.length) addStyle(SpanStyle(color = ending), map[s2], shown.length)
    }
}

/** پیوستگی حروف عربی سر مرز رنگ (فقط برای نمایش). */
internal object ArabicJoin {
    const val ZWJ = '\u200D'
    /** حروفی که به حرف بعدی نمی‌چسبند (فقط از راست وصل می‌شوند یا اصلاً وصل نمی‌شوند). */
    private const val NO_FORWARD = "اأإآٱءدذرزژوؤۀة"

    private fun baseBefore(w: String, idx: Int): Char? {
        var j = idx - 1
        while (j >= 0 && ArabicScript.isCombiningMark(w[j])) j--
        return if (j >= 0) w[j] else null
    }

    private fun baseAt(w: String, idx: Int): Char? {
        var j = idx
        while (j < w.length && ArabicScript.isCombiningMark(w[j])) j++
        return if (j < w.length) w[j] else null
    }

    /** آیا حرف پیش از [idx] و حرف از [idx] به بعد در خط عربی به هم می‌چسبند؟ */
    fun joinsAcross(w: String, idx: Int): Boolean {
        val a = baseBefore(w, idx) ?: return false
        val b = baseAt(w, idx) ?: return false
        if (!ArabicScript.isArabicScriptLetter(a) || !ArabicScript.isArabicScriptLetter(b)) return false
        if (a in NO_FORWARD || b == 'ء') return false
        return true
    }
}
