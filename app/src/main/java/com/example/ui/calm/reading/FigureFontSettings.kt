package com.example.ui.calm.reading

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** نمونهٔ پیش‌نمایش قلم شکل‌ها (فارسی + حرف حرکت‌دار، مثل برچسب‌های کارت شکل). */
const val FIGURE_FONT_SAMPLE = "شکل ۱ — فتحه = بَ · کسره = بِ"

/**
 * تنظیمات › «فونت شکل‌ها و نمودارها»: قلم جدای کارت‌های شکل درس، «نمودار این گام» و نمودارهای متحرک.
 * پیش‌فرض «همان فونت برنامه»؛ فونت گوشی، همهٔ فونت‌های فارسی و عربی داخل برنامه و یک فونت دلخواه.
 */
@Composable
fun FigureFontSettingsCard(modifier: Modifier = Modifier) {
    val store = rememberFigureFontStore()
    val cfg = store.config
    val c = MaterialTheme.colorScheme
    var open by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var messageIsError by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val res = runCatching { withContext(Dispatchers.IO) { store.importCustom(uri) } }
                    .getOrElse { "فایل خوانده نشد" }
                busy = false
                messageIsError = res != null
                message = res ?: "فونت دلخواه شکل‌ها اضافه و انتخاب شد"
            }
        }
    }
    val appFamily = MaterialTheme.typography.bodyLarge.fontFamily ?: FontFamily.Default
    val current = remember(cfg, appFamily) { store.family(cfg, appFamily) }
    val chosen = if (cfg.effectiveChoice(cfg.customPath != null) == FigureFontChoice.CUSTOM) (cfg.customName ?: FigureFontChoice.CUSTOM.title)
    else cfg.effectiveChoice(true).title

    Surface(
        shape = RoundedCornerShape(Radius.l),
        color = c.surfaceContainerLow,
        modifier = modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.s).testTag("settings_figure_font")
    ) {
        Column(Modifier.padding(Space.l)) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) { open = !open }
                    .semantics { contentDescription = "فونت شکل‌ها و نمودارها، $chosen" },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("فونت شکل‌ها و نمودارها", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface)
                    Text(
                        "$chosen · شکل‌های درس، «نمودار این گام» و نمودارهای متحرک",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant
                    )
                }
                Icon(if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null, tint = c.onSurfaceVariant)
            }
            Text(
                FIGURE_FONT_SAMPLE,
                style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl, fontFamily = current),
                color = c.onSurface,
                modifier = Modifier.padding(top = Space.xs).testTag("figure_font_preview")
            )
            if (open) {
                Spacer(Modifier.padding(top = Space.s))
                FigureFontChoice.builtIns.forEach { ch ->
                    FontRow(
                        title = ch.title,
                        note = ch.note,
                        family = remember(ch, appFamily) { store.previewFamily(ch, appFamily) },
                        selected = cfg.choice == ch,
                        tag = "figure_font_${ch.id}",
                        sample = FIGURE_FONT_SAMPLE
                    ) { store.select(ch); message = null }
                }
                val customFam = remember(cfg.customPath) { store.customFamily(cfg) }
                if (cfg.customPath != null) {
                    FontRow(
                        title = cfg.customName ?: FigureFontChoice.CUSTOM.title,
                        note = if (customFam == null) "فایل این فونت پیدا نشد؛ حذفش کن و دوباره اضافه کن" else "فونت دلخواه از گوشی",
                        family = customFam,
                        selected = cfg.choice == FigureFontChoice.CUSTOM,
                        tag = "figure_font_custom",
                        onRemove = { store.removeCustom(); message = "فونت دلخواه شکل‌ها حذف شد"; messageIsError = false },
                        sample = FIGURE_FONT_SAMPLE
                    ) {
                        if (customFam != null) { store.select(FigureFontChoice.CUSTOM); message = null }
                        else { message = "این فونت خوانده نمی‌شود"; messageIsError = true }
                    }
                }
                OutlinedButton(
                    onClick = { message = null; picker.launch(FONT_MIME_TYPES) },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(top = Space.xs).testTag("figure_font_import")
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
                        modifier = Modifier.padding(top = Space.xs).testTag("figure_font_message")
                    )
                }
            }
        }
    }
}
