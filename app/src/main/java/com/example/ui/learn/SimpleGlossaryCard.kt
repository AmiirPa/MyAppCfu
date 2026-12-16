package com.example.ui.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.SimpleGlossaryEntry
import com.example.ui.calm.atLeast14

/*
 * «کلمه‌های تازه» بالای کارت «خیلی ساده»: معنی کامل هر کلمهٔ غیرروزمره‌ای که همان کارت به کار برده.
 * متن‌ها ≥ ۱۴sp، راست‌به‌چپ، بی‌ایموجی، فقط آیکن برداری، بی‌حرکت (باز و بسته شدنِ راهنما فقط با لمس و بدون انیمیشن).
 */

private val gBody @Composable get() = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl)
private val gHead @Composable get() = MaterialTheme.typography.titleMedium

/** معنی عنوان‌های ثابت کارت «خیلی ساده» (برای کسی که هیچ‌چیز را از قبل نمی‌داند). */
internal val SimpleCardLabelGuide: List<Pair<String, String>> = listOf(
    "خیلی ساده" to "خلاصهٔ خیلی ساده و کوتاه همین درس است که اول باید بخوانی. متن کامل درس زیر آن دست‌نخورده مانده.",
    "کلمه‌های تازه" to "همین بخش: معنی کلمه‌هایی که شاید ندانی، پیش از آنکه در متن به آن‌ها برسی.",
    "مثال" to "یک نمونهٔ واقعی که نشان می‌دهد آن جمله در عمل یعنی چه.",
    "مثال گام‌به‌گام" to "یک نمونه که قدم به قدم حل یا خوانده شده؛ هر «قدم» یک کار کوچک است که به ترتیب انجام می‌دهی.",
    "گام" to "یعنی «قدم» یا «مرحله»؛ «گام ۱» یعنی مرحلهٔ اول.",
    "یادت باشه" to "چند جملهٔ کوتاه و مهم که باید حفظ کنی و فراموش نکنی.",
    "اشتباه رایج" to "اشتباهی که خیلی‌ها می‌کنند؛ بخوان تا تو آن را تکرار نکنی.",
    "با شکل ببین" to "همان درس به صورت چند جعبهٔ برچسب‌دار؛ برای کسی که با دیدن بهتر یاد می‌گیرد.",
    "حفظ کن" to "کارت‌های پرسش کوتاه در پایان درس؛ اول خودت جواب بده، بعد جواب را ببین.",
    "متن کامل درس" to "همان متن اصلی و کامل درس، بدون هیچ تغییری، که زیر کارت «خیلی ساده» آمده."
)

@Composable
internal fun SimpleGlossarySection(entries: List<SimpleGlossaryEntry>, initiallyAll: Boolean = false) {
    if (entries.isEmpty()) return
    val c = MaterialTheme.colorScheme
    // کارت‌های پرکلمه: اول ۸ کلمه، بقیه با یک لمس (بی‌انیمیشن) تا متن درس زیر صدها سطر گم نشود
    var showAll by rememberSaveable(entries.size) { mutableStateOf(initiallyAll || entries.size <= FIRST_TERMS + 2) }
    // جمع‌وجور (glossary-compact): بی‌قاب و بی‌پس‌زمینهٔ پررنگ؛ هر کلمه یک ردیف با خط جداکنندهٔ نازک.
    // کوچکی با وزن، رنگ کم‌رنگ و فاصله است، نه اندازهٔ قلم (هیچ متنی زیر ۱۴sp نیست).
    Column(Modifier.fillMaxWidth().testTag("simple_glossary")) {
        FigText("کلمه‌های تازه", style = gHead.atLeast14().copy(fontWeight = FontWeight.Bold), color = c.primary)
        FigText("معنی کلمه‌هایی که این کارت به کار برده، عیناً از متن درس‌ها.", style = gMuted, color = c.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        (if (showAll) entries else entries.take(FIRST_TERMS)).forEach {
            HorizontalDivider(thickness = 1.dp, color = c.outlineVariant.copy(alpha = 0.5f))
            GlossaryEntryView(it)
        }
        HorizontalDivider(thickness = 1.dp, color = c.outlineVariant.copy(alpha = 0.5f))
        if (entries.size > FIRST_TERMS + 2) {
            ToggleRow(
                if (showAll) "کلمه‌ها را کمتر نشان بده" else "همهٔ ${entries.size.fa()} کلمه (${(entries.size - FIRST_TERMS).fa()} کلمهٔ دیگر)",
                open = showAll, tag = "simple_glossary_more"
            ) { showAll = !showAll }
        }
        LabelGuide()
    }
}

/** متن کم‌رنگ و آرام: ۱۴sp، وزن معمولی. */
private val gMuted @Composable get() = MaterialTheme.typography.bodyMedium.atLeast14().copy(textDirection = TextDirection.Rtl)

/**
 * یک کلمه = یک ردیف: کلمه پررنگ، معنی زیرش، «منبع» یک خط خاکستری کوچک (همیشه پیدا).
 * «کجا به کارش می‌بری؟»، «مثال از درس» و «با این قاطی نکن» پشت یک لمس («بیشتر»)؛ چیزی حذف نمی‌شود.
 */
@Composable
private fun GlossaryEntryView(e: SimpleGlossaryEntry) {
    val c = MaterialTheme.colorScheme
    val t = e.term
    val muted = c.onSurfaceVariant.copy(alpha = 0.85f)
    var open by rememberSaveable(t.term) { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth()
            .clickable(onClickLabel = if (open) "بستن" else "بیشتر") { open = !open }
            .padding(vertical = 8.dp)
            .testTag("simple_glossary_term"),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FigText(t.term, style = gBody.atLeast14().copy(fontWeight = FontWeight.Bold), color = c.onSurface, modifier = Modifier.weight(1f))
            FigText(if (open) "بستن" else "بیشتر", style = gMuted, color = muted)
            Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null,
                tint = muted, modifier = Modifier.size(20.dp))
        }
        FigText(t.meaning, style = gBody.atLeast14(), color = c.onSurface)
        // منبع: همهٔ متن‌ها عیناً از همین درس برنامه آمده‌اند («از خودت هیچ چیزی ننویس»)؛ کوچک و کم‌رنگ.
        // وقتی کلمه باز است و «کجا به کارش می‌بری؟» همین منبع را می‌گوید، تکرار نمی‌شود (مثل قبل).
        if (t.source.isNotBlank() && !(open && t.why.contains(t.source))) {
            FigText("منبع: ${t.source}", style = gMuted, color = muted, modifier = Modifier.testTag("simple_glossary_source"))
        }
        if (open) {
            Column(Modifier.padding(top = 4.dp).testTag("simple_glossary_more_detail"), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                InlineLine("کجا به کارش می‌بری؟", t.why, muted)
                val ex = e.example
                if (ex != null) {
                    FigText("مثال از درس:", style = gMuted.copy(fontWeight = FontWeight.SemiBold), color = muted)
                    FigText(ex.word, style = gBody.atLeast14(), color = c.onSurface, arabic = true)
                    if (ex.note.isNotBlank()) FigText(ex.note, style = gMuted, color = muted)
                }
                if (t.confuse.isNotBlank()) InlineLine("با این قاطی نکن:", t.confuse, c.error)
            }
        }
    }
}

/** برچسب کم‌وزن + متن کم‌رنگ، هر دو ۱۴sp. */
@Composable
private fun InlineLine(label: String, text: String, labelColor: androidx.compose.ui.graphics.Color) {
    val c = MaterialTheme.colorScheme
    Column {
        FigText(label, style = gMuted.copy(fontWeight = FontWeight.SemiBold), color = labelColor)
        FigText(text, style = gMuted, color = c.onSurfaceVariant)
    }
}

@Composable
private fun LabeledLine(label: String, text: String) {
    val c = MaterialTheme.colorScheme
    Column {
        FigText(label, style = gMuted.copy(fontWeight = FontWeight.SemiBold), color = c.primary)
        FigText(text, style = gMuted, color = c.onSurfaceVariant)
    }
}

private const val FIRST_TERMS = 8

/** دکمهٔ متنی ساده (بی‌پس‌زمینه)، ناحیهٔ لمس ≥ ۴۸dp. */
@Composable
private fun ToggleRow(text: String, open: Boolean, tag: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(onClick = onClick).testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FigText(text, style = gMuted.copy(fontWeight = FontWeight.SemiBold), color = c.primary, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(6.dp))
        Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = if (open) "بستن" else "باز کردن",
            tint = c.primary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun LabelGuide() {
    var open by rememberSaveable { mutableStateOf(false) }
    ToggleRow("معنی عنوان‌های این کارت", open = open, tag = "simple_glossary_guide") { open = !open }
    if (open) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SimpleCardLabelGuide.forEach { (k, v) -> LabeledLine(k, v) }
        }
    }
}
