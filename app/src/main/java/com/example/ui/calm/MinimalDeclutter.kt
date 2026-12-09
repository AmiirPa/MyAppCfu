package com.example.ui.calm

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.svgtext.Text

/*
 * ui-declutter (فقط سبک مینیمال): سرتیتر تاشوی «بیشتر».
 * کارت‌ها و ابزارهای فرعی هر تب زیر یک بخش «بیشتر» جمع می‌شوند تا بالای صفحه خلوت بماند.
 * هیچ محتوایی حذف نمی‌شود؛ با یک لمس همهٔ کارت‌ها همان‌جا باز می‌شوند.
 * سبک کلاسیک از این فایل استفاده نمی‌کند.
 */

/** ردیف تاشوی «بیشتر» با خلاصهٔ آنچه داخلش است. */
@Composable
internal fun MinimalMoreToggle(
    expanded: Boolean,
    onToggle: () -> Unit,
    summary: String?,
    modifier: Modifier = Modifier,
    title: String = "بیشتر",
    tag: String = "minimal_more_toggle"
) {
    val c = MaterialTheme.colorScheme
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "minimalMoreArrow")
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(18.dp),
        color = c.surfaceContainerHigh,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 24.dp, bottom = 8.dp)
            .testTag(tag)
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = c.onSurface
                )
                if (!summary.isNullOrBlank()) {
                    Text(
                        summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) "بستن" else "باز کردن",
                tint = c.onSurfaceVariant,
                modifier = Modifier.size(22.dp).graphicsLayer { rotationZ = rotation }
            )
        }
    }
}
