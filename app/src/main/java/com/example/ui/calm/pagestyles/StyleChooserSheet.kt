package com.example.ui.calm.pagestyles

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.calm.LocalFocusSection
import com.example.ui.calm.ReadingModeControls
import com.example.ui.calm.ReadingStyle
import com.example.ui.calm.atLeast14
import com.example.ui.calm.faDigits
import com.example.ui.calm.reading.ArabicAwareText as Text

/** سبک‌های صفحهٔ تازه (به ترتیب طرح). */
val NEW_PAGE_STYLES: List<ReadingStyle> get() = ReadingStyle.entries.filter { it.isPageStyle }

/** نُه سبک قبلی. */
val OLD_READING_STYLES: List<ReadingStyle> get() = ReadingStyle.entries.filter { !it.isPageStyle }

/** متن نمونهٔ پیش‌نمایش: همان گام درس باز (متن تازه‌ای ساخته نمی‌شود). */
data class StylePreviewSource(val step: ParsedStep, val index: Int, val total: Int)

/**
 * برگهٔ «سبک خواندن»: پنج سبک تازه با پیش‌نمایش واقعی (همان گام درس باز، کوچک‌شده)، نُه سبک قبلی در یک ردیف
 * کشویی، کلید «برای همهٔ درس‌ها» و «حالت خواندن». پس‌زمینه تیره می‌شود؛ بی‌حرکت حلقه‌ای.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ReadingStyleChooserSheet(
    current: ReadingStyle,
    onPick: (ReadingStyle) -> Unit,
    onDismiss: () -> Unit,
    preview: StylePreviewSource?,
    forAllLessons: Boolean?,
    onForAllLessons: (Boolean) -> Unit
) {
    val outer = LocalOuterColorScheme.current ?: MaterialTheme.colorScheme
    MaterialTheme(colorScheme = outer, typography = MaterialTheme.typography, shapes = MaterialTheme.shapes) {
        val c = MaterialTheme.colorScheme
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = onDismiss,
            containerColor = c.surfaceContainerLow,
            scrimColor = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier.testTag("reading_style_sheet")
        ) {
            CompositionLocalProvider(LocalFocusSection provides null) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 20.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "سبک خواندن",
                            style = MaterialTheme.typography.titleLarge.atLeast14(),
                            fontWeight = FontWeight.Bold,
                            color = c.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("reading_style_sheet_close")) {
                            Icon(Icons.Outlined.Close, contentDescription = "بستن", tint = c.onSurfaceVariant)
                        }
                    }
                    Text(
                        "فقط شکل نمایش عوض می‌شود؛ متن درس همان است.",
                        style = MaterialTheme.typography.bodyMedium.atLeast14(),
                        color = c.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Text("سبک‌های تازه", style = MaterialTheme.typography.titleSmall.atLeast14(), fontWeight = FontWeight.Bold, color = c.primary)
                    Spacer(Modifier.height(10.dp))
                    NEW_PAGE_STYLES.chunked(3).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { s -> StyleTile(s, s == current, preview, Modifier.weight(1f)) { onPick(s) } }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("سبک‌های قبلی", style = MaterialTheme.typography.titleSmall.atLeast14(), fontWeight = FontWeight.Bold, color = c.primary, modifier = Modifier.weight(1f))
                        Text("${faDigits(OLD_READING_STYLES.size)} سبک · بکش", style = MaterialTheme.typography.bodyMedium.atLeast14(), color = c.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).testTag("reading_style_old_row"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OLD_READING_STYLES.forEach { s ->
                            val on = s == current
                            Surface(
                                onClick = { onPick(s) },
                                shape = RoundedCornerShape(999.dp),
                                color = if (on) c.primary.copy(alpha = 0.14f) else c.surfaceContainer,
                                border = BorderStroke(if (on) 2.dp else 1.dp, if (on) c.primary else c.outlineVariant),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("reading_style_menu_${s.name.lowercase()}")
                            ) {
                                Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(s.icon, contentDescription = null, tint = if (on) c.primary else c.onSurfaceVariant, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        s.label + if (s == ReadingStyle.VERTICAL) " (پیش‌فرض)" else "",
                                        style = MaterialTheme.typography.labelLarge.atLeast14(),
                                        fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                                        color = if (on) c.primary else c.onSurface
                                    )
                                    if (on) {
                                        Spacer(Modifier.width(6.dp))
                                        Icon(Icons.Filled.Check, contentDescription = "انتخاب‌شده", tint = c.primary, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                    if (forAllLessons != null) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clickable(role = Role.Switch) { onForAllLessons(!forAllLessons) }
                                .testTag("reading_style_all_lessons"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("برای همهٔ درس‌ها", style = MaterialTheme.typography.titleSmall.atLeast14(), fontWeight = FontWeight.SemiBold, color = c.onSurface, modifier = Modifier.weight(1f))
                            Switch(checked = forAllLessons, onCheckedChange = onForAllLessons)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = c.outlineVariant)
                    Spacer(Modifier.height(12.dp))
                    ReadingModeControls()
                }
            }
        }
    }
}

@Composable
private fun StyleTile(style: ReadingStyle, selected: Boolean, preview: StylePreviewSource?, modifier: Modifier, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.RadioButton, onClickLabel = style.label) { onClick() }
            .semantics { contentDescription = style.label + if (selected) "، انتخاب‌شده" else "" }
            .testTag("reading_style_tile_${style.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.66f)
                .clip(RoundedCornerShape(14.dp))
                .background(pagePalette(style, false).bg)
        ) {
            if (preview != null) StylePreview(style, preview)
            else Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(style.icon, contentDescription = null, tint = pagePalette(style, false).accent, modifier = Modifier.size(40.dp))
            }
            // قاب و لایهٔ لمس روی پیش‌نمایش (لمس به متن پیش‌نمایش نمی‌رسد)
            Box(
                Modifier
                    .fillMaxSize()
                    .border(if (selected) 3.dp else 1.dp, if (selected) c.primary else c.outlineVariant, RoundedCornerShape(14.dp))
                    .clickable(role = Role.RadioButton, onClickLabel = style.label) { onClick() }
            )
            if (selected) {
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .size(26.dp)
                        .background(c.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.Check, contentDescription = null, tint = c.onPrimary, modifier = Modifier.size(18.dp)) }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            style.label,
            style = MaterialTheme.typography.labelLarge.atLeast14(),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) c.primary else c.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/** پیش‌نمایش واقعی: همان گام با همان کد سبک، در پهنای ۳۶۰dp کشیده و کوچک شده؛ لمس‌ناپذیر. */
@Composable
fun StylePreview(style: ReadingStyle, src: StylePreviewSource, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxSize().clipToBounds().testTag("style_preview_${style.name.lowercase()}")) {
        val virtualW = 360.dp
        val s = (maxWidth / virtualW).coerceIn(0.05f, 1f)
        Box(
            Modifier
                .wrapContentSize(Alignment.TopCenter, unbounded = true)
                .requiredWidth(virtualW)
                .requiredHeight(maxHeight / s)
                .graphicsLayer {
                    scaleX = s
                    scaleY = s
                    transformOrigin = TransformOrigin(0.5f, 0f)
                }
        ) {
            PageStyleTheme(style) {
                Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp)) {
                    PageStepBody(style, src.step, src.index, src.total, emptyList(), preview = true)
                }
            }
        }
    }
}
