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
import com.example.ui.calm.reading.ArabicAwareText as Text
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
    CalmTab.PLAN -> NavGlyph.PLAN
    CalmTab.SUBJECTS -> NavGlyph.SUBJECTS
    CalmTab.TOOLS -> NavGlyph.TOOLS
    CalmTab.ME -> NavGlyph.ME
}

/**
 * نوار ناوبری پایین (Pixel / Material 3 Expressive): نوار تمام‌عرض روی سطح تُنال، کپسول نشانگر
 * «ظرف رنگ دوم» که با فنر بین تب‌ها می‌لغزد و وسط راه کمی کش می‌آید.
 */
@Composable
fun CalmBottomBar(selected: CalmTab, onSelect: (CalmTab) -> Unit) {
    MinimalBottomBar(selected, onSelect)
}

/**
 * نوار پایین «مینیمال مدرن» (سبک پیکسل): نوار تمام‌عرض روی سطح تُنال، بدون کادر و سایه؛
 * تب فعال یک کپسول «ظرف رنگ دوم» پشت آیکون که با فنر کشسان جابه‌جا می‌شود و وسط راه کمی کش می‌آید.
 * perf: موقعیت کپسول فقط در مرحلهٔ رسم خوانده می‌شود.
 */
@Composable
private fun MinimalBottomBar(selected: CalmTab, onSelect: (CalmTab) -> Unit) {
    val prefs = rememberUiPrefs()
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val anim = transitionsEnabled()
    val tabs = CalmTab.entries
    val indicatorPos = animateFloatAsState(
        targetValue = selected.ordinal.toFloat(),
        animationSpec = if (anim) com.example.ui.calm.ds.Minimal.tabSpring() else snap(),
        label = "minimalNavIndicator"
    )
    val centers = remember { List(tabs.size) { mutableStateOf(Offset.Unspecified) } }
    val rowOrigin = remember { mutableStateOf(Offset.Zero) }
    val pill = c.secondaryContainer
    Surface(
        color = if (dark) c.surfaceContainer else c.surfaceContainer,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("app_bottom_nav_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(if (prefs.navLabelMode == NavLabelMode.NEVER) 64.dp else 80.dp)
                .padding(horizontal = 8.dp)
                .onGloballyPositioned { rowOrigin.value = it.positionInRoot() }
                .drawBehind {
                    val pos = indicatorPos.value.coerceIn(0f, (tabs.size - 1).toFloat())
                    val i0 = kotlin.math.floor(pos).toInt().coerceIn(0, tabs.size - 1)
                    val i1 = (i0 + 1).coerceAtMost(tabs.size - 1)
                    val f = pos - i0
                    val a = centers[i0].value
                    val b = centers[i1].value
                    if (!a.isSpecified || !b.isSpecified) return@drawBehind
                    val center = androidx.compose.ui.geometry.lerp(a, b, f) - rowOrigin.value
                    // کپسول نشانگر با کشش فنری ملایم وسط حرکت (حس Expressive)
                    val h = 32.dp.toPx()
                    val w = 64.dp.toPx() * (1f + 0.25f * kotlin.math.sin(f * Math.PI.toFloat()))
                    drawRoundRect(
                        color = pill,
                        topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(h / 2f)
                    )
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { idx, t ->
                MinimalNavItem(
                    tab = t,
                    selected = t == selected,
                    labelMode = prefs.navLabelMode,
                    onClick = { onSelect(t) },
                    onIconCenter = { centers[idx].value = it },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MinimalNavItem(
    tab: CalmTab,
    selected: Boolean,
    labelMode: NavLabelMode,
    onClick: () -> Unit,
    onIconCenter: (Offset) -> Unit,
    modifier: Modifier
) {
    val c = MaterialTheme.colorScheme
    val anim = transitionsEnabled()
    val haptic = rememberHaptic()
    val p by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (anim) com.example.ui.calm.ds.Minimal.tabSpring() else tween(0),
        label = "minimalNavSel"
    )
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(interactionSource = interaction, indication = null, role = Role.Tab) {
                if (!selected) haptic()
                onClick()
            }
            .minimalPress(interaction)
            .semantics { this.selected = selected; contentDescription = tab.label }
            .testTag("nav_tab_${tab.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(64.dp)
                .height(32.dp)
                .onGloballyPositioned { coords ->
                    val pos = coords.positionInRoot()
                    onIconCenter(Offset(pos.x + coords.size.width / 2f, pos.y + coords.size.height / 2f))
                }
        ) {
            NavGlyphIcon(
                glyph = tab.glyph(),
                progress = p.coerceIn(0f, 1f),
                color = androidx.compose.ui.graphics.lerp(c.onSurfaceVariant, c.onSecondaryContainer, p.coerceIn(0f, 1f)),
                accent = androidx.compose.ui.graphics.Color.Transparent,
                modifier = Modifier.size(24.dp)
            )
        }
        val showLabel = when (labelMode) {
            NavLabelMode.ALWAYS -> true
            NavLabelMode.SELECTED -> selected
            NavLabelMode.NEVER -> false
        }
        AnimatedVisibility(
            visible = showLabel,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(120))
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) c.onSurface else c.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
