package com.example.ui.calm

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.m28.FancyCard
import com.example.ui.m28.HighlightPresets
import com.example.ui.m28.fa
import com.example.ui.m28.highlightColors
import com.example.ui.m28.isDark

/*
 * v76: literal Moalem28 SettingsScreen pieces the MyAppCfu settings lacked: «رنگ هایلایت» (HighlightPicker: six preset
 * swatches, the rainbow hue slider, a live lesson-text preview and the contrast line) and the «اطلاعات من» name /
 * approximate exam date fields. Both are stored only on this phone ([M28Profile]).
 */

/** Moalem28 HighlightPicker. [highlightOn] = MyAppCfu reader's important-point highlighting. */
@Composable
internal fun M28HighlightPicker(highlightOn: Boolean = true) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    M28Profile.ensure(ctx)
    val saved = M28Profile.hlHue ?: 52f
    var hue by remember(saved) { mutableFloatStateOf(saved) }
    val hl = highlightColors(hue, cs.isDark)
    FancyCard(accent = hl.stroke, modifier = Modifier.testTag("m28_highlight_picker")) {
        Text("رنگ نکات مهم و کادرهای «نکته تستی»", fontWeight = FontWeight.Bold)
        if (!highlightOn) Text("هایلایت خاموش است؛ برای دیدن رنگ، «هایلایت نکات مهم» را روشن کن.", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        com.example.ui.m28.AdaptiveGrid(HighlightPresets.size, minCell = 64.dp, spacing = 6.dp, maxColumns = 6) { i ->
            val p = HighlightPresets[i]
            val c = highlightColors(p.hue, cs.isDark)
            val sel = kotlin.math.abs(((hue - p.hue + 540f) % 360f) - 180f) < 1.5f
            M28Swatch(p.name, Brush.linearGradient(listOf(c.bg, c.stroke)), sel, checkTint = c.fg) { hue = p.hue; M28Profile.setHlHue(ctx, p.hue) }
        }
        Spacer(Modifier.height(10.dp))
        Text("رنگ دلخواه (چرخه رنگ)", fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            M28HueSlider(hue, { hue = it }, Modifier.weight(1f), onDone = { M28Profile.setHlHue(ctx, hue) }, light = true)
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(34.dp).clip(CircleShape).background(hl.bg).border(2.dp, hl.stroke, CircleShape))
        }
        Spacer(Modifier.height(10.dp))
        Text("پیش‌نمایش", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant)
        val marks = com.example.ui.m28.fs.inlineMarks(cs.primary, tintBold = true)
        Text(
            com.example.ui.m28.fs.styledInline(
                "در جملهٔ «لا رجلَ فی الدار»، «لا» از نوع ==لای نفی جنس== است و اسم بعد از آن **مبنی بر فتح** و __منصوب محلاً__ است.",
                marks,
            ),
            style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        )
        val boxBg = if (highlightOn) hl.soft else cs.primary.copy(alpha = 0.07f)
        val stroke = if (highlightOn) hl.stroke else cs.primary.copy(alpha = 0.5f)
        Column(
            Modifier.padding(top = 8.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(boxBg)
                .border(1.5.dp, stroke, RoundedCornerShape(14.dp)).padding(12.dp),
        ) {
            Text("نکته تستی", fontWeight = FontWeight.Black, color = if (cs.isDark) hl.stroke else com.example.ui.m28.lerpColor(hl.stroke, Color.Black, 0.35f), style = MaterialTheme.typography.labelLarge)
            Text("کادر نکته‌های تستی هم با همین رنگ نمایش داده می‌شود.", style = MaterialTheme.typography.bodyMedium)
        }
        val ratio = com.example.ui.m28.contrast(hl.bg, hl.fg)
        Text("کنتراست متن هایلایت: ${String.format(java.util.Locale.US, "%.1f", ratio).fa()} به ۱" + if (ratio >= 4.5f) " ✓ خوانا" else "", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun M28Swatch(name: String, brush: Brush, selected: Boolean, checkTint: Color = Color.White, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 4.dp)) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(brush)
                .border(if (selected) 3.dp else 0.dp, MaterialTheme.colorScheme.onBackground, CircleShape),
            contentAlignment = Alignment.Center,
        ) { if (selected) Icon(Icons.Rounded.Check, null, tint = checkTint) }
        Text(name.fa(), style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
    }
}

/** Moalem28 HueSlider: a rainbow hue slider (0..360), drawn left→right regardless of RTL. */
@Composable
private fun M28HueSlider(hue: Float, onChange: (Float) -> Unit, modifier: Modifier = Modifier, onDone: () -> Unit = {}, light: Boolean = false) {
    val stops = remember(light) { (0..12).map { Color.hsv(it * 30f % 360f, if (light) 0.55f else 0.75f, if (light) 1f else 0.85f) } }
    val change by rememberUpdatedState(onChange)
    val done by rememberUpdatedState(onDone)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Canvas(
            modifier.height(40.dp).fillMaxWidth()
                .pointerInput(Unit) { detectTapGestures { o -> change((o.x / size.width).coerceIn(0f, 1f) * 359f); done() } }
                .pointerInput(Unit) { detectDragGestures(onDragEnd = { done() }) { ch, _ -> change((ch.position.x / size.width).coerceIn(0f, 1f) * 359f) } }
                .semantics { contentDescription = "انتخاب رنگ دلخواه" },
        ) {
            val h = 14.dp.toPx(); val top = (size.height - h) / 2
            drawRoundRect(Brush.horizontalGradient(stops), Offset(0f, top), androidx.compose.ui.geometry.Size(size.width, h), CornerRadius(h / 2))
            val x = (hue / 359f).coerceIn(0f, 1f) * size.width
            val r = 13.dp.toPx()
            val cx = x.coerceIn(r, size.width - r)
            drawCircle(Color.Black.copy(alpha = 0.18f), r + 1.dp.toPx(), Offset(cx, size.height / 2 + 1.dp.toPx()))
            drawCircle(Color.White, r, Offset(cx, size.height / 2))
            drawCircle(Color.hsv(hue.coerceIn(0f, 359f), if (light) 0.55f else 0.75f, if (light) 1f else 0.85f), r - 3.dp.toPx(), Offset(cx, size.height / 2))
        }
    }
}

/** Moalem28 «اطلاعات من» name + approximate exam date fields with «ذخیره». */
@Composable
internal fun M28NameAndTargetFields() {
    val ctx = LocalContext.current
    M28Profile.ensure(ctx)
    var name by remember(M28Profile.name) { mutableStateOf(M28Profile.name) }
    var target by remember(M28Profile.target) { mutableStateOf(M28Profile.target) }
    var saved by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(0.dp)) {
        OutlinedTextField(
            value = name, onValueChange = { name = it.take(40); saved = false }, label = { Text("نام (برای خوشامد)") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("m28_me_name"),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = target.fa(), onValueChange = { target = M28Profile.latin(it).take(10); saved = false },
            label = { Text("تاریخ تقریبی آزمون (مثلاً ${"1406/04/11".fa()})") }, singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Ascii),
            modifier = Modifier.fillMaxWidth().testTag("m28_me_target"),
        )
        val valid = target.isBlank() || M28Profile.parse(target) != null
        if (!valid) Text("تاریخ معتبر نیست؛ به شکل سال/ماه/روز بنویس (مثلاً ۱۴۰۶/۰۴/۱۱)؛ اعداد فارسی یا انگلیسی فرقی ندارد", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
        Text("نام و تاریخ فقط روی همین گوشی ذخیره می‌شوند. تاریخ خالی = تاریخ رسمی کنکور.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { M28Profile.save(ctx, name, if (valid) target else null); saved = true }, modifier = Modifier.testTag("m28_me_save")) { Text("ذخیره") }
            if (saved) { Spacer(Modifier.width(8.dp)); Text("ذخیره شد ✓", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
        }
    }
}
