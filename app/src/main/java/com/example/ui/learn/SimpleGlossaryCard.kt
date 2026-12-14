package com.example.ui.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import com.example.ui.calm.ds.Radius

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
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.surfaceContainerLow)
            .border(2.dp, c.primary.copy(alpha = 0.6f), RoundedCornerShape(Radius.m)).padding(12.dp).testTag("simple_glossary"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FigText("کلمه‌های تازه", style = gHead.copy(fontWeight = FontWeight.Bold), color = c.primary)
        FigText("این کارت از ${entries.size.fa()} کلمهٔ زیر استفاده می‌کند. اول معنی‌شان را بخوان. معنی‌ها عیناً از متن درس‌ها آمده‌اند.", style = gBody, color = c.onSurfaceVariant)
        (if (showAll) entries else entries.take(FIRST_TERMS)).forEach { GlossaryEntryView(it) }
        if (entries.size > FIRST_TERMS + 2) {
            ToggleRow(
                if (showAll) "کلمه‌ها را کمتر نشان بده" else "همهٔ ${entries.size.fa()} کلمه را نشان بده (${(entries.size - FIRST_TERMS).fa()} کلمهٔ دیگر)",
                open = showAll, tag = "simple_glossary_more"
            ) { showAll = !showAll }
        }
        LabelGuide()
    }
}

@Composable
private fun GlossaryEntryView(e: SimpleGlossaryEntry) {
    val c = MaterialTheme.colorScheme
    val t = e.term
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.s)).background(c.surface)
            .border(2.dp, c.outlineVariant, RoundedCornerShape(Radius.s)).padding(10.dp).testTag("simple_glossary_term"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FigText(t.term, style = gHead.copy(fontWeight = FontWeight.Bold), color = c.onPrimary,
            modifier = Modifier.clip(RoundedCornerShape(Radius.s)).background(c.primary).padding(horizontal = 10.dp, vertical = 2.dp))
        LabeledLine("یعنی چه؟", t.meaning)
        LabeledLine("کجا به کارش می‌بری؟", t.why)
        val ex = e.example
        if (ex != null) Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.s)).background(c.secondaryContainer).padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            FigText("مثال از درس:", style = gBody.copy(fontWeight = FontWeight.Bold), color = c.onSecondaryContainer)
            FigText(ex.word, style = gHead, color = c.onSecondaryContainer, arabic = true)
            if (ex.note.isNotBlank()) FigText(ex.note, style = gBody, color = c.onSecondaryContainer)
        }
        if (t.confuse.isNotBlank()) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.s)).background(c.errorContainer).padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                FigText("با این قاطی نکن:", style = gBody.copy(fontWeight = FontWeight.Bold), color = c.onErrorContainer)
                FigText(t.confuse, style = gBody, color = c.onErrorContainer)
            }
        }
        // منبع: همهٔ متن‌های بالا عیناً از همین درس برنامه آمده‌اند («از خودت هیچ چیزی ننویس»)
        if (t.source.isNotBlank() && !t.why.contains(t.source)) {
            FigText("منبع: ${t.source}", style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                color = c.onSurfaceVariant, modifier = Modifier.testTag("simple_glossary_source"))
        }
    }
}

@Composable
private fun LabeledLine(label: String, text: String) {
    val c = MaterialTheme.colorScheme
    Column {
        FigText(label, style = gBody.copy(fontWeight = FontWeight.Bold), color = c.primary)
        FigText(text, style = gBody, color = c.onSurface)
    }
}

private const val FIRST_TERMS = 8

@Composable
private fun ToggleRow(text: String, open: Boolean, tag: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(Radius.s)).background(c.tertiaryContainer)
            .clickable(onClick = onClick).padding(horizontal = 10.dp).testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FigText(text, style = gBody.copy(fontWeight = FontWeight.Bold), color = c.onTertiaryContainer, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(6.dp))
        Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = if (open) "بستن" else "باز کردن",
            tint = c.onTertiaryContainer, modifier = Modifier.size(28.dp))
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
