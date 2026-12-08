package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.calm.art.NavGlyph
import com.example.ui.calm.art.NavGlyphIcon
import com.example.ui.theme.NavLabelMode
import com.example.ui.theme.rememberUiPrefs

fun CalmTab.glyph(): NavGlyph = when (this) {
    CalmTab.TODAY -> NavGlyph.TODAY
    CalmTab.SUBJECTS -> NavGlyph.SUBJECTS
    CalmTab.TOOLS -> NavGlyph.TOOLS
    CalmTab.ME -> NavGlyph.ME
}

/**
 * نوار ناوبری پایین (minimal-ui): تخت، چسبیده به لبه، با یک خط مویی بالای آن.
 * آیکون خطی برای تب‌های غیرفعال و آیکون پر برای تب فعال؛ فقط تب فعال رنگ تأکیدی می‌گیرد.
 * بدون کپسول لغزان، هاله، گرادیان، سایه یا جهش.
 */
@Composable
fun CalmBottomBar(selected: CalmTab, onSelect: (CalmTab) -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(
        color = c.background,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("app_bottom_nav_bar")
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
            androidx.compose.material3.HorizontalDivider(thickness = 1.dp, color = c.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CalmTab.entries.forEach { t ->
                    NavItem(
                        tab = t,
                        selected = t == selected,
                        onClick = { onSelect(t) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun NavItem(
    tab: CalmTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val c = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    val color = if (selected) c.primary else c.onSurfaceVariant
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(role = Role.Tab) {
                if (!selected) haptic()
                onClick()
            }
            .semantics { this.selected = selected; contentDescription = tab.label }
            .testTag("nav_tab_${tab.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        androidx.compose.material3.Icon(
            imageVector = if (selected) tab.selectedIcon else tab.icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = color,
            maxLines = 1,
            softWrap = false
        )
    }
}
