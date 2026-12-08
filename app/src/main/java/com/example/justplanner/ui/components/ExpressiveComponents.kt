package com.example.justplanner.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Connected toggle row built from the custom JpToggleChip (design kit kit, stable Compose only) inside a FlowRow so
 * items wrap safely on compact screens without clipping text. Name kept from the original Planner for call sites.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ExpressiveConnectedToggleGroup(
    items: List<T>,
    selectedIndex: Int,
    onSelect: (Int, T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier,
    minItemWidth: Dp = 92.dp,
    testTagProvider: ((T) -> String)? = null,
    colorsProvider: (@Composable (Int, T, Boolean) -> JpToggleColors)? = null,
    leadingIcon: (@Composable RowScope.(Int, T, Boolean) -> Unit)? = null
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(JpTokens.SegmentGap),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items.forEachIndexed { index, item ->
            val checked = selectedIndex == index
            val position = JpSegmentPosition.of(index, items.size)
            val colors = colorsProvider?.invoke(index, item, checked) ?: JpToggleDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                checkedContainerColor = MaterialTheme.colorScheme.primary,
                checkedContentColor = MaterialTheme.colorScheme.onPrimary
            )
            JpToggleChip(
                checked = checked,
                onCheckedChange = { onSelect(index, item) },
                position = position,
                colors = colors,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = minItemWidth)
                    .heightIn(min = 48.dp)
                    .semantics { role = Role.RadioButton }
                    .let { base ->
                        val tag = testTagProvider?.invoke(item)
                        if (tag != null) base.testTag(tag) else base
                    }
            ) {
                leadingIcon?.invoke(this, index, item, checked)
                Text(
                    text = labelProvider(item),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
