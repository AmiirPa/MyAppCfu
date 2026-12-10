package com.example.ui.calm.art.backgrounds

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/*
 * انتخابگر پس‌زمینه — خودبسنده (ترجیح را خودش می‌خواند و می‌نویسد).
 * جای قرارگرفتنش در تنظیمات با v7-merge-ui-1 است (بخش «ظاهر و پس‌زمینه»).
 * پیش‌نمایش‌ها ایستا رسم می‌شوند؛ فقط کاشی انتخاب‌شده حرکت دارد تا انتخابگر سبک بماند.
 */
@Composable
fun AppBackgroundPicker(modifier: Modifier = Modifier, columns: Int = 3) {
    val prefs = rememberBackgroundPrefs()
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BackgroundKind.entries.chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { k ->
                    BackgroundTile(k, k == prefs.kind, Modifier.weight(1f)) { prefs.select(k) }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        PerSubjectRow(prefs.perSubject) { prefs.updatePerSubject(it) }
    }
}

@Composable
private fun BackgroundTile(kind: BackgroundKind, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier
            .clip(shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected }
            .testTag("bg_${kind.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.72f)
                .clip(shape)
                .border(if (selected) 2.5.dp else 0.8.dp, if (selected) c.primary else c.outlineVariant, shape)
        ) {
            AppBackground(Modifier.fillMaxSize(), kind, veil = false, animate = selected)
        }
        Text(
            kind.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) c.primary else c.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
        )
    }
}

@Composable
private fun PerSubjectRow(checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Switch) { onChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("پس‌زمینهٔ ویژهٔ هر درس", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(2.dp))
            Text(
                "در صفحه‌های هر درس صحنهٔ هم‌حال‌وهوای آن درس (مثلاً کاغذ و جوهر برای ادبیات)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        com.example.ui.calm.ds.ExpressiveSwitch(checked = checked, onCheckedChange = onChange, modifier = Modifier.testTag("switch_bg_per_subject"))
    }
}
