package ir.konkur.planner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.konkur.planner.art.FONT_GROUPS
import ir.konkur.planner.art.FontNorm
import ir.konkur.planner.art.Fonts
import ir.konkur.planner.ui.components.AutoText

/**
 * v13 font chips (the user 2026-12-06: the «نستعلیق» chip label ran out of its chip; «نوتو نسخ» = the phone font).
 * Every chip is drawn in its OWN font at the size that makes it look like Vazirmatn ([Fonts.norm]) and is as tall as that
 * font's real ascent + descent plus padding ([FontNorm.chip]) — no label leaves its chip whatever the font.
 */
data class FontChoice(val id: String, val label: String, val family: String)

@Composable
fun rememberFontFamily(family: String): FontFamily? {
    val ctx = LocalContext.current
    return remember(family) { runCatching { FontFamily(androidx.compose.ui.text.font.Typeface(Fonts.get(ctx, family, 0))) }.getOrNull() }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NormFontChip(label: String, family: String, selected: Boolean, onClick: () -> Unit, onLongClick: (() -> Unit)? = null, baseSp: Float = 14f) {
    val ctx = LocalContext.current
    val ff = rememberFontFamily(family)
    val (k, m) = remember(family) { runCatching { Fonts.norm(ctx, family) to Fonts.metrics(ctx, family, 0) }.getOrDefault(1f to FontNorm.VAZIRMATN) }
    val d = LocalDensity.current
    val sizeSp = baseSp * k
    // min height = the font's own line box (ascent + descent at its normalized size) + 2 × 8dp
    val linePx = FontNorm.lineHeight(m, with(d) { sizeSp.sp.toPx() })
    val minH: Dp = with(d) { (linePx + 16.dp.toPx()).toDp() }.coerceAtLeast(40.dp)
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.heightIn(min = minH).clip(shape)
            .background(if (selected) cs.secondaryContainer else Color.Transparent)
            .border(BorderStroke(1.dp, if (selected) cs.secondary else cs.outline), shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selected) { Icon(Icons.Filled.Check, null, Modifier.size(16.dp), tint = cs.onSecondaryContainer); Spacer(Modifier.width(6.dp)) }
        Text(label, fontFamily = ff, fontSize = sizeSp.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Visible,
            color = if (selected) cs.onSecondaryContainer else cs.onSurface)
    }
}

/**
 * grouped picker «ساده / رسمی / تزئینی» (+ «فونت‌های خودم» with long-press rename / delete). [lead] = choices shown first
 * (e.g. «مثل برنامه»); [customs] = path → name; [famOf] maps an id to the family drawn in its chip.
 */
@Composable
fun GroupedFontChips(selected: String, lead: List<FontChoice>, customs: Map<String, String>, activeCustom: String?,
                     onPick: (String) -> Unit, onPickCustom: (String) -> Unit, onRename: (String, String) -> Unit, onDelete: (String) -> Unit) {
    var menuFor by remember { mutableStateOf<String?>(null) }
    var renameFor by remember { mutableStateOf<String?>(null) }
    Column {
        if (lead.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            lead.forEach { c -> NormFontChip(c.label, c.family, selected == c.id, { onPick(c.id) }) }
        }
        FONT_GROUPS.forEach { g ->
            AutoText(g.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                g.fonts.forEach { (id, label) -> NormFontChip(label, id, selected == id, { onPick(id) }) }
            }
        }
        if (customs.isNotEmpty()) {
            AutoText("فونت‌های خودم (نگه دار: تغییر نام یا حذف)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                customs.forEach { (path, name) ->
                    Box {
                        CustomFontChip(name, path, selected == "custom" && activeCustom == path, { onPickCustom(path) }) { menuFor = path }
                        DropdownMenu(menuFor == path, { menuFor = null }) {
                            DropdownMenuItem({ Text("تغییر نام") }, { renameFor = path; menuFor = null })
                            DropdownMenuItem({ Text("حذف") }, { onDelete(path); menuFor = null })
                        }
                    }
                }
            }
        }
    }
    renameFor?.let { path ->
        var t by remember(path) { mutableStateOf(customs[path].orEmpty()) }
        AlertDialog({ renameFor = null }, title = { AutoText("نام فونت") },
            text = { OutlinedTextField(t, { t = it }, singleLine = true) },
            confirmButton = { Button({ onRename(path, t); renameFor = null }) { AutoText("ذخیره") } },
            dismissButton = { TextButton({ renameFor = null }) { AutoText("انصراف") } })
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CustomFontChip(label: String, path: String, selected: Boolean, onClick: () -> Unit, onLong: () -> Unit) {
    val ff = remember(path) { runCatching { FontFamily(androidx.compose.ui.text.font.Typeface(android.graphics.Typeface.createFromFile(path))) }.getOrNull() }
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    Row(Modifier.heightIn(min = 44.dp).clip(shape).background(if (selected) cs.secondaryContainer else Color.Transparent)
        .border(1.dp, if (selected) cs.secondary else cs.outline, shape).combinedClickable(onClick = onClick, onLongClick = onLong)
        .padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (selected) { Icon(Icons.Filled.Check, null, Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)) }
        Text(label, fontFamily = ff, maxLines = 1, softWrap = false)
    }
}

/**
 * v13 (the user: «خودکار» ran out of the 36dp colour circle): the automatic choice is an icon INSIDE the circle (sparkle on a
 * half-filled disc) with «خودکار» as a small caption UNDER it, the same height as the other swatches + caption row.
 */
@Composable
fun AutoSwatch(selected: Boolean, size: Dp = 36.dp, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(size + 12.dp)) {
        Box(Modifier.size(size).clip(CircleShape)
            .background(Brush.horizontalGradient(listOf(cs.surface, cs.onSurface.copy(alpha = 0.85f))))
            .border(if (selected) 3.dp else 1.dp, if (selected) cs.primary else cs.outline, CircleShape)
            .clickable(onClick = onClick), contentAlignment = Alignment.Center) {
            Box(Modifier.size(size * 0.62f).clip(CircleShape).background(cs.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.AutoAwesome, "خودکار", Modifier.size(size * 0.4f), tint = cs.onPrimaryContainer)
            }
        }
        Text("خودکار", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, fontSize = 10.sp,
            color = if (selected) cs.primary else cs.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
    }
}


/** v13 «رنگ اعراب» in the app: two Texts on top of each other — the whole verse in the mark colour, then the verse with
 *  the marks stripped in the text colour (marks have zero advance, so the letters coincide). Off → one plain Text. */
@Composable
fun HarakatText(text: String, style: androidx.compose.ui.text.TextStyle, modifier: Modifier = Modifier) {
    val app by ir.konkur.planner.KonkurApp.repo.prefs.app.collectAsState(null)
    val cs = MaterialTheme.colorScheme
    val base = if (style.color != Color.Unspecified) style.color else cs.onSurface
    val mark = harakatColor(app?.v7?.harakatColor ?: "off", cs.primary, cs.surface)
    if (mark == null || !ir.konkur.planner.art.Harakat.hasMarks(text)) { Text(text, style = style.copy(color = base), modifier = modifier); return }
    val tan = harakatColor(app?.v7?.tanweenColor ?: "off", cs.tertiary, cs.surface)
    Box(modifier) {
        Text(text, style = style.copy(color = mark))
        if (tan != null) Text(ir.konkur.planner.art.Harakat.onlyTanweenShadda(text), style = style.copy(color = tan))
        Text(ir.konkur.planner.art.Harakat.strip(text), style = style.copy(color = base))
    }
}

fun harakatColor(mode: String, accent: Color, bg: Color): Color? {
    if (mode == "off" || mode.isBlank()) return null
    val c = if (mode == "auto") accent.toArgbCompat() else runCatching { java.lang.Long.parseLong(mode.removePrefix("#"), 16).toInt() }.getOrNull() ?: return null
    return Color(ir.konkur.planner.art.Harakat.readableMark(c, bg.toArgbCompat()))
}
private fun Color.toArgbCompat(): Int = this.toArgb()

/** «رنگ اعراب» picker: off / auto / 8 colours; optional own colour for tanween + shadda */
@Composable
fun HarakatPicker(cur: String, tanween: String, onPick: (String) -> Unit, onTanween: (String) -> Unit) {
    AutoText("رنگ اعراب", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 10.dp))
    HarakatRow(cur, onPick)
    if (cur != "off") {
        AutoText("رنگ تنوین و تشدید", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 6.dp))
        HarakatRow(tanween, onTanween, offLabel = "مثل بقیه")
    }
}

@Composable
private fun HarakatRow(cur: String, onPick: (String) -> Unit, offLabel: String = "خاموش") {
    val cs = MaterialTheme.colorScheme
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
        FilterChip(cur == "off", { onPick("off") }, { Text(offLabel, maxLines = 1) })
        FilterChip(cur == "auto", { onPick("auto") }, { Text("رنگ تأکید", maxLines = 1) })
        ir.konkur.planner.art.Harakat.SWATCHES.forEach { c ->
            val id = "#%08X".format(c)
            Box(Modifier.size(32.dp).clip(CircleShape).background(Color(c)).border(if (cur == id) 3.dp else 1.dp, if (cur == id) cs.primary else cs.outline, CircleShape)
                .clickable { onPick(id) }, contentAlignment = Alignment.Center) {
                if (cur == id) Icon(Icons.Filled.Check, null, Modifier.size(16.dp), tint = Color.White)
            }
        }
    }
}

/** v13 «رنگ درس‌ها»: every subject's colour (the same on Today, widgets, notifications, charts, calendar); tap to change */
@Composable
fun SubjectColorsSection(vm: ir.konkur.planner.ui.MainViewModel, a: ir.konkur.planner.data.AppPrefs) {
    var pick by remember { mutableStateOf<String?>(null) }
    ir.konkur.planner.ui.components.SectionCard(title = "رنگ درس‌ها", icon = Icons.Filled.AutoAwesome) {
        Text("هر درس یک رنگ دارد؛ همه‌جا همین رنگ است. برای عوض کردن، روی درس بزن.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ir.konkur.planner.ui.theme.SubjectColorMap.keys.forEach { id ->
                val c = ir.konkur.planner.ui.theme.subjectColor(id)
                Row(Modifier.clip(RoundedCornerShape(14.dp)).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    .clickable { pick = id }.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(16.dp).clip(CircleShape).background(c)); Spacer(Modifier.width(6.dp))
                    Text(vm.subjectTitle(id), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
    pick?.let { id ->
        AlertDialog({ pick = null }, title = { AutoText(vm.subjectTitle(id)) }, text = {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ir.konkur.planner.ui.theme.SubjectColorMap.values.distinct().forEach { c ->
                    Box(Modifier.size(36.dp).clip(CircleShape).background(c).clickable {
                        vm.updateApp { it.copy(subjectColors = it.subjectColors + (id to c.toArgb())) }; pick = null })
                }
            }
        }, confirmButton = { TextButton({ vm.updateApp { it.copy(subjectColors = it.subjectColors - id) }; pick = null }) { AutoText("رنگ پیش‌فرض") } },
            dismissButton = { TextButton({ pick = null }) { AutoText("انصراف") } })
    }
}
