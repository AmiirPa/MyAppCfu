package ir.konkur.planner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ir.konkur.planner.data.AppPrefs
import ir.konkur.planner.notify.FontPick
import ir.konkur.planner.notify.NotifCard
import ir.konkur.planner.notify.NotifFace
import ir.konkur.planner.notify.NotifTexts
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*

/**
 * v12 «فونت اعلان و ویجت» (inside «ظاهر برنامه», under the app-font card): like the app font (default) · one of the
 * bundled OFL Persian fonts · the phone font; size and weight sliders; a live preview of a real notification card
 * drawn by the same renderer the shade gets ([NotifFace]). Widgets follow the same setting.
 */
@Composable
fun NotifFontSection(vm: MainViewModel, a: AppPrefs) {
    val ctx = LocalContext.current
    SectionCard(title = "فونت اعلان و ویجت", icon = Icons.Filled.TextFields) {
        val choice = when (a.notifFont) { "app", "" -> "app"; "system" -> "system"; else -> "pick" }
        Segmented(listOf("app", "pick", "system"), choice, { when (it) { "app" -> "مثل فونت برنامه"; "pick" -> "انتخاب فونت"; else -> "فونت گوشی" } }) { v ->
            vm.updateApp { it.copy(notifFont = when (v) { "app" -> "app"; "system" -> "system"; else -> if (it.notifFont in setOf("app", "system", "")) "vazirmatn" else it.notifFont }) }
        }
        if (choice == "pick") {
            Spacer(Modifier.height(8.dp))
            val customs = a.customFonts.ifEmpty { a.customFontPath?.let { mapOf(it to (a.customFontName ?: "فونت من")) } ?: emptyMap() }
            GroupedFontChips(a.notifFont, emptyList(), customs, a.customFontPath, { id -> vm.updateApp { it.copy(notifFont = id) } },
                { path -> vm.pickCustomFont(path); vm.updateApp { it.copy(notifFont = "app") } }, { p2, n -> vm.renameCustomFont(p2, n) }, { p2 -> vm.deleteCustomFont(p2) })
        }
        AutoText("اندازه: ${Pct.of(FontPick.scale(a).toDouble())}", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
        Slider(FontPick.scale(a), { v -> vm.updateApp { it.copy(notifFontScale = Math.round(v * 20) / 20f) } }, Modifier.dpadSlider(FontPick.scale(a), 0.85f..1.3f, 8) { v -> vm.updateApp { it.copy(notifFontScale = Math.round(v * 20) / 20f) } }, valueRange = 0.85f..1.3f, steps = 8)
        AutoText("ضخامت: " + listOf("معمولی", "متوسط", "پررنگ", "خیلی پررنگ")[FontPick.weight(a)], style = MaterialTheme.typography.labelLarge)
        Slider(FontPick.weight(a).toFloat(), { v -> vm.updateApp { it.copy(notifFontWeight = Math.round(v)) } }, Modifier.dpadSlider(FontPick.weight(a).toFloat(), 0f..3f, 2, a.notifFont != "system") { v -> vm.updateApp { it.copy(notifFontWeight = Math.round(v)) } }, valueRange = 0f..3f, steps = 2, enabled = a.notifFont != "system")
        // live preview: the collapsed card exactly as the shade draws it (same renderer, same lines)
        val fg = MaterialTheme.colorScheme.onSurface.toArgb()
        val wPx = with(LocalDensity.current) { 300.dp.roundToPx() }
        val card = remember { NotifTexts.end("ریاضی و آمار دهم درس ۱ از صفحه‌ی ۱۰ تا ۱۳", null, "math", false, "\u2068۱۷:۰۶\u2069", "\u2068۱۷:۴۰\u2069",
            "مرور ریاضی و آمار دهم درس ۱ از صفحه‌ی ۱۰ تا ۱۳") }
        val bmp = remember(a.notifFont, a.appFont, a.customFontPath, a.notifFontScale, a.notifFontWeight, fg) {
            runCatching { NotifFace.preview(ctx, card, FontPick.family(a), FontPick.scale(a), FontPick.weight(a), wPx, fg) }.getOrNull()
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(14.dp)) {
            bmp?.let { Image(it.asImageBitmap(), "پیش‌نمایش اعلان", Modifier.testTag("nfont_preview")) }
        }
        AutoText("ویجت‌ها هم با همین فونت کشیده می‌شوند.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
    }
}
