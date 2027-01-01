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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** نمونه‌های پیش‌نمایش زنده (عربی با ي عربی؛ فارسیِ کنارش با قلم برنامه می‌ماند). */
const val ARABIC_BISMILLAH_SAMPLE = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ"
const val ARABIC_MIXED_SAMPLE = "«اِعْلَموا» یعنی «بدانید» · عَلِمَ (دانست) · عَلَّمَ (یاد داد)"
const val ARABIC_ROW_SAMPLE = "اِعْلَموا أَنَّ الْعِلْمَ نُورٌ"
const val ARABIC_FONT_SAMPLE = ARABIC_MIXED_SAMPLE
const val ARABIC_VERSE_SAMPLE = "﴿ اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ ﴾"

/** نوع‌های فایلی که انتخابگر سیستم نشان می‌دهد (بعضی برنامه‌های فایل، فونت را octet-stream می‌دانند). */
internal val FONT_MIME_TYPES = arrayOf(
    "font/ttf", "font/otf", "font/sfnt", "font/collection",
    "application/x-font-ttf", "application/x-font-otf", "application/font-sfnt",
    "application/vnd.ms-opentype", "application/x-font-truetype", "application/octet-stream"
)

/**
 * تنظیمات › «فونت عبارات عربی»: پیش‌نمایش زنده، فونت‌های داخلی برنامه + «پیش‌فرض گوشی»،
 * فونت‌های دلخواه کاربر (افزودن از انتخابگر سیستم، انتخاب، حذف)، اندازهٔ متن عربی و قلم قرآنی آیه‌ها.
 * انتخاب از راه [LocalArabicFont] روی همهٔ صفحه‌ها اعمال می‌شود؛ قلم فارسی عوض نمی‌شود.
 */
@Composable
fun ArabicFontSettingsCard(modifier: Modifier = Modifier) {
    val store = rememberArabicFontStore()
    val cfg = store.config
    val c = MaterialTheme.colorScheme
    var open by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var messageIsError by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var pendingRemove by remember { mutableStateOf<CustomArabicFont?>(null) }
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val before = store.config.customFonts.size
                val res = runCatching { withContext(Dispatchers.IO) { store.importCustom(uri) } }
                    .getOrElse { "فایل خوانده نشد" }
                busy = false
                val added = store.config.customFonts.size > before
                messageIsError = res != null && !added && !res.contains("قبلاً")
                message = res ?: "فونت دلخواه اضافه و انتخاب شد"
            }
        }
    }
    // قلم فعلی برنامه (پیش‌فرض «فونت گوشی») برای «همان فونت برنامه»
    val appFamily = MaterialTheme.typography.bodyLarge.fontFamily ?: androidx.compose.ui.text.font.FontFamily.Default
    val spec = remember(cfg, appFamily) { store.spec(cfg, appFamily) }

    Surface(
        shape = RoundedCornerShape(Radius.l),
        color = c.surfaceContainerLow,
        modifier = modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.s).testTag("settings_arabic_font")
    ) {
        Column(Modifier.padding(Space.l)) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) { open = !open }
                    .semantics { contentDescription = "فونت عبارات عربی، ${chosenTitle(cfg)}" },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("فونت عبارات عربی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface)
                    Text(
                        chosenTitle(cfg) + " · فقط عبارت‌ها، آیه‌ها و درس‌های عربی؛ قلم فارسی عوض نمی‌شود",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant
                    )
                }
                Icon(if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null, tint = c.onSurfaceVariant)
            }
            ArabicFontPreview(spec)
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Switch) { store.setQuranForVerses(!cfg.quranFontForVerses) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("قلم قرآنی برای آیه‌ها", style = MaterialTheme.typography.bodyLarge, color = c.onSurface)
                    Text(if (cfg.quranFontForVerses) "روشن: آیه‌های داخل ﴿ ﴾ همیشه با «امیری قرآن»" else "خاموش: آیه‌ها هم با همین فونت انتخابی", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                }
                Switch(checked = cfg.quranFontForVerses, onCheckedChange = null, modifier = Modifier.testTag("switch_quran_font"))
            }
            if (open) {
                Spacer(Modifier.padding(top = Space.s))
                Text("فونت‌های آماده", style = MaterialTheme.typography.labelLarge, color = c.primary, fontWeight = FontWeight.Bold)
                ArabicFontChoice.builtIns.forEach { ch ->
                    FontRow(
                        title = ch.title,
                        note = ch.note,
                        family = if (ch == ArabicFontChoice.FOLLOW_APP) store.family(ArabicFontConfig(choice = ch), appFamily) else ArabicFontStore.builtInFamily(ch),
                        selected = cfg.choice == ch,
                        tag = "arabic_font_${ch.id}"
                    ) { store.select(ch); message = null }
                }
                Spacer(Modifier.padding(top = Space.s))
                Text("فونت‌های دلخواه من", style = MaterialTheme.typography.labelLarge, color = c.primary, fontWeight = FontWeight.Bold)
                if (cfg.customFonts.isEmpty()) {
                    Text(
                        "هنوز فونتی اضافه نکرده‌ای. هر فایل ttf یا otf عربی را از گوشی انتخاب کن؛ یک نسخه داخل خود برنامه نگه داشته می‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = Space.xs)
                    )
                }
                cfg.customFonts.forEach { f ->
                    val fam = remember(f.path) { store.previewFamily(f) }
                    FontRow(
                        title = f.name,
                        note = if (fam == null) "فایل این فونت پیدا نشد؛ حذفش کن و دوباره اضافه کن" else "فونت دلخواه از گوشی",
                        family = fam,
                        selected = cfg.choice == ArabicFontChoice.CUSTOM && cfg.selectedCustomId == f.id,
                        tag = "arabic_font_custom_${f.id}",
                        onRemove = { pendingRemove = f }
                    ) {
                        if (fam != null) { store.selectCustom(f.id); message = null }
                        else { message = "این فونت خوانده نمی‌شود"; messageIsError = true }
                    }
                }
                OutlinedButton(
                    onClick = { message = null; picker.launch(FONT_MIME_TYPES) },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(top = Space.xs).testTag("arabic_font_import")
                ) {
                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(Space.xs))
                    Text(if (busy) "در حال بررسی فونت…" else "افزودن فونت دلخواه (ttf / otf)")
                }
                message?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (messageIsError) c.error else c.primary,
                        modifier = Modifier.padding(top = Space.xs).testTag("arabic_font_message")
                    )
                }
                Spacer(Modifier.padding(top = Space.s))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("اندازهٔ متن عربی", style = MaterialTheme.typography.bodyLarge, color = c.onSurface, modifier = Modifier.weight(1f))
                    Text("${FontImportRules.fa((cfg.textScale * 100).roundToInt())}٪", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = c.primary)
                }
                Slider(
                    value = cfg.textScale,
                    onValueChange = { store.setScale(it) },
                    valueRange = ArabicFontConfig.MIN_SCALE..ArabicFontConfig.MAX_SCALE,
                    modifier = Modifier.testTag("arabic_text_scale").semantics { contentDescription = "اندازهٔ متن عربی" }
                )
            }
        }
    }

    pendingRemove?.let { f ->
        com.example.ui.keypad.BlockKeypadShortcuts() // «حالت هانوفر»: میان‌برهای سراسری تا پنجره / برگه باز است کار نمی‌کنند
        AlertDialog(
            onDismissRequest = { pendingRemove = null },
            title = { Text("حذف فونت دلخواه") },
            text = { Text("«${f.name}» از فهرست و از حافظهٔ برنامه حذف شود؟ فایل اصلی روی گوشی دست نمی‌خورد.") },
            confirmButton = {
                TextButton(onClick = {
                    store.removeCustom(f.id)
                    pendingRemove = null
                    message = "«${f.name}» حذف شد"
                    messageIsError = false
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { pendingRemove = null }) { Text("انصراف") } }
        )
    }
}

/** پیش‌نمایش زنده: بسم‌الله، «اِعْلَموا» کنار فارسی (قلم فارسی ثابت)، و یک آیه. */
@Composable
private fun ArabicFontPreview(spec: ArabicFontSpec) {
    val c = MaterialTheme.colorScheme
    val rtl = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl)
    Surface(
        shape = RoundedCornerShape(Radius.m),
        color = c.surface,
        border = BorderStroke(1.dp, c.outlineVariant),
        modifier = Modifier.fillMaxWidth().padding(top = Space.s).testTag("arabic_font_preview")
    ) {
        Column(Modifier.padding(horizontal = Space.l, vertical = Space.m), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
            Text(
                buildAnnotatedString { withStyle(SpanStyle(fontFamily = spec.family, fontSize = spec.scale.em)) { append(ARABIC_BISMILLAH_SAMPLE) } },
                style = rtl,
                color = c.onSurface
            )
            Text(remember(spec) { arabicStyled(ARABIC_MIXED_SAMPLE, spec) }, style = rtl, color = c.onSurface)
            Text(
                buildAnnotatedString { withStyle(SpanStyle(fontFamily = spec.verseFamily, fontSize = spec.scale.em)) { append(ARABIC_VERSE_SAMPLE) } },
                style = rtl,
                color = c.onSurface
            )
        }
    }
}

private fun chosenTitle(cfg: ArabicFontConfig): String =
    if (cfg.choice == ArabicFontChoice.CUSTOM) (cfg.customName ?: ArabicFontChoice.CUSTOM.title) else cfg.choice.title

@Composable
internal fun FontRow(
    title: String,
    note: String,
    family: FontFamily?,
    selected: Boolean,
    tag: String,
    onRemove: (() -> Unit)? = null,
    sample: String = ARABIC_ROW_SAMPLE,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.RadioButton, onClick = onClick).testTag(tag)
            .padding(vertical = Space.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(Space.s))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = c.onSurface,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(note, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            if (family != null) {
                // نمونهٔ کوتاه با خودِ همین فونت
                Text(
                    sample,
                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl, fontFamily = family),
                    color = c.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (onRemove != null) {
            IconButton(onClick = onRemove, modifier = Modifier.testTag("${tag}_remove").semantics { contentDescription = "حذف فونت $title" }) {
                Icon(Icons.Filled.Delete, contentDescription = null, tint = c.onSurfaceVariant)
            }
        }
    }
}
