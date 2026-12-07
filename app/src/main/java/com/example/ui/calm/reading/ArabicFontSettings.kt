package com.example.ui.calm.reading

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** نمونهٔ پرحرکت پیش‌نمایش (همان مثال درس: فقط حرکت فرق دارد). */
const val ARABIC_FONT_SAMPLE = "عَلِمَ (دانست) · عُلِمَ (دانسته شد) · عَلَّمَ (یاد داد)"
const val ARABIC_VERSE_SAMPLE = "﴿ اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ ﴾"

private fun faNum(n: Int): String = n.toString().map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")

/**
 * کارت تنظیمات «فونت عربی»: پیش‌نمایش زنده، فونت‌های داخلی، فونت دلخواه از گوشی (SAF)،
 * اندازهٔ جدای متن عربی و قلم قرآنی برای آیه‌ها. فقط روی تکه‌های عربی اثر دارد.
 */
@Composable
fun ArabicFontSettingsCard(modifier: Modifier = Modifier) {
    val store = rememberArabicFontStore()
    val cfg = store.config
    val c = MaterialTheme.colorScheme
    var open by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val err = withContext(Dispatchers.IO) { store.importCustom(uri) }
            message = err ?: "فونت دلخواه وارد و انتخاب شد"
        }
    }
    val family = store.family(cfg)
    val verseFamily = store.verseFamily(cfg)

    Surface(
        shape = RoundedCornerShape(Radius.l),
        color = c.surfaceContainerLow,
        modifier = modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.s).testTag("settings_arabic_font")
    ) {
        Column(Modifier.padding(Space.l)) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp_()).clickable(role = Role.Button) { open = !open }
                    .semantics { contentDescription = "فونت عربی، ${chosenTitle(cfg)}" },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("فونت عربی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface)
                    Text(chosenTitle(cfg) + " · فقط متن عربی، قلم فارسی عوض نمی‌شود", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                }
                Icon(if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null, tint = c.onSurfaceVariant)
            }
            // پیش‌نمایش زنده
            Surface(
                shape = RoundedCornerShape(Radius.m),
                color = c.surface,
                border = BorderStroke(1.dp_(), c.outlineVariant),
                modifier = Modifier.fillMaxWidth().padding(top = Space.s).testTag("arabic_font_preview")
            ) {
                Column(Modifier.padding(horizontal = Space.l, vertical = Space.m), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                    Text(
                        buildAnnotatedString {
                            ArabicScript.runs(ARABIC_FONT_SAMPLE).let { runs ->
                                append(ARABIC_FONT_SAMPLE)
                                runs.forEach { r -> addStyle(SpanStyle(fontFamily = family, fontSize = cfg.textScale.em), r.start, r.end) }
                            }
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                        color = c.onSurface
                    )
                    Text(
                        buildAnnotatedString { withStyle(SpanStyle(fontFamily = verseFamily, fontSize = cfg.textScale.em)) { append(ARABIC_VERSE_SAMPLE) } },
                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                        color = c.onSurface
                    )
                }
            }
            if (open) {
                Spacer(Modifier.padding(top = Space.s))
                ArabicFontChoice.builtIns.forEach { ch ->
                    ChoiceRow(ch.title, ch.note, cfg.choice == ch, "arabic_font_${ch.id}") { store.select(ch); message = null }
                }
                val customLabel = cfg.customName?.let { "فونت دلخواه: $it" } ?: ArabicFontChoice.CUSTOM.title
                ChoiceRow(customLabel, ArabicFontChoice.CUSTOM.note, cfg.choice == ArabicFontChoice.CUSTOM, "arabic_font_custom") {
                    if (cfg.customPath != null) store.select(ArabicFontChoice.CUSTOM)
                    else picker.launch(arrayOf("font/ttf", "font/otf", "font/sfnt", "application/x-font-ttf", "application/x-font-otf", "application/font-sfnt", "application/octet-stream"))
                }
                OutlinedButton(
                    onClick = { picker.launch(arrayOf("font/ttf", "font/otf", "font/sfnt", "application/x-font-ttf", "application/x-font-otf", "application/font-sfnt", "application/octet-stream")) },
                    modifier = Modifier.fillMaxWidth().padding(top = Space.xs).testTag("arabic_font_import")
                ) { Text("انتخاب فایل فونت از گوشی (ttf / otf)") }
                message?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = c.primary, modifier = Modifier.padding(top = Space.xs)) }
                Spacer(Modifier.padding(top = Space.s))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("اندازهٔ متن عربی", style = MaterialTheme.typography.bodyLarge, color = c.onSurface, modifier = Modifier.weight(1f))
                    Text("${faNum((cfg.textScale * 100).roundToInt())}٪", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = c.primary)
                }
                Slider(
                    value = cfg.textScale,
                    onValueChange = { store.setScale(it) },
                    valueRange = ArabicFontConfig.MIN_SCALE..ArabicFontConfig.MAX_SCALE,
                    modifier = Modifier.testTag("arabic_text_scale")
                )
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp_()).clickable(role = Role.Switch) { store.setQuranForVerses(!cfg.quranFontForVerses) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("قلم قرآنی برای آیه‌ها", style = MaterialTheme.typography.bodyLarge, color = c.onSurface)
                        Text("آیه‌های داخل ﴿ ﴾ با «امیری قرآن»", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                    }
                    Switch(checked = cfg.quranFontForVerses, onCheckedChange = null, modifier = Modifier.testTag("switch_quran_font"))
                }
            }
        }
    }
}

private fun chosenTitle(cfg: ArabicFontConfig): String =
    if (cfg.choice == ArabicFontChoice.CUSTOM) (cfg.customName ?: ArabicFontChoice.CUSTOM.title) else cfg.choice.title

@Composable
private fun ChoiceRow(title: String, note: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp_()).clickable(role = Role.RadioButton, onClick = onClick).testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(Space.s))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = c.onSurface, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
            Text(note, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
        }
    }
}

private fun Int.dp_() = androidx.compose.ui.unit.Dp(this.toFloat())
