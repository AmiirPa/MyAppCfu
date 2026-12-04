package com.example.ui.calm

import com.example.ui.calm.art.IconMotion
import com.example.ui.calm.art.iconLoop
import androidx.compose.ui.graphics.Color

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
    CalmTab.PRACTICE -> NavGlyph.PRACTICE
    CalmTab.TOOLS -> NavGlyph.TOOLS
    CalmTab.ME -> NavGlyph.ME
}

/**
 * نوار ناوبری پایین نسخهٔ ۵: شناور با گوشه‌های گرد، نشانگر کپسولی متحرک و
 * آیکون‌های برداری اختصاصی که هنگام انتخاب جان می‌گیرند.
 */
@Composable
fun CalmBottomBar(selected: CalmTab, onSelect: (CalmTab) -> Unit) {
    val prefs = rememberUiPrefs()
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val floating = prefs.floatingNavBar
    Surface(
        shape = if (floating) RoundedCornerShape(28.dp) else RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = if (dark) c.surfaceContainerHigh else c.surface,
        shadowElevation = if (floating) 8.dp else 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .then(if (floating) Modifier.padding(horizontal = 14.dp, vertical = 8.dp) else Modifier)
            .testTag("app_bottom_nav_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (prefs.navLabelMode == NavLabelMode.NEVER) 60.dp else 68.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalmTab.entries.forEach { t ->
                NavItem(
                    tab = t,
                    selected = t == selected,
                    labelMode = prefs.navLabelMode,
                    onClick = { onSelect(t) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun NavItem(tab: CalmTab, selected: Boolean, labelMode: NavLabelMode, onClick: () -> Unit, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    val anim = transitionsEnabled()
    val haptic = rememberHaptic()
    val p by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (anim) spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow) else tween(0),
        label = "navSel"
    )
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(interactionSource = interaction, indication = null, role = Role.Tab) {
                if (!selected) haptic()
                onClick()
            }
            .semantics { this.selected = selected; contentDescription = tab.label }
            .testTag("nav_tab_${tab.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val tabColors = remember(tab) { com.example.ui.calm.art.Vivid.forGlyph(tab.glyph()) }
        val tabColor = if (c.background.red < 0.5f) androidx.compose.ui.graphics.lerp(tabColors[0], Color.White, 0.25f) else tabColors[0]
        Box(contentAlignment = Alignment.Center, modifier = Modifier.width(64.dp).height(34.dp)) {
            // نشانگر کپسولی رنگی (گرادیان هر تب) که با فنر باز می‌شود
            Canvas(Modifier.width(64.dp).height(34.dp)) {
                val w = size.width * (0.45f + 0.55f * p)
                if (p > 0.01f) {
                    drawRoundRect(
                        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                            tabColors.map { it.copy(alpha = 0.22f * p.coerceIn(0f, 1f)) }
                        ),
                        topLeft = Offset((size.width - w) / 2f, 0f),
                        size = Size(w, size.height),
                        cornerRadius = CornerRadius(size.height / 2f)
                    )
                }
            }
            NavGlyphIcon(
                glyph = tab.glyph(),
                progress = p.coerceIn(0f, 1f),
                color = androidx.compose.ui.graphics.lerp(c.onSurfaceVariant, tabColor, p.coerceIn(0f, 1f)),
                accent = tabColors.last().copy(alpha = 0.45f),
                modifier = Modifier
                    .size(25.dp)
                    .then(
                        if (selected) Modifier.iconLoop(
                            when (tab) {
                                CalmTab.TODAY -> IconMotion.ROTATE
                                CalmTab.SUBJECTS -> IconMotion.BOUNCE
                                CalmTab.PRACTICE -> IconMotion.WIGGLE
                                CalmTab.TOOLS -> IconMotion.PULSE
                                CalmTab.ME -> IconMotion.BOUNCE
                            },
                            seed = tab.ordinal
                        ) else Modifier
                    )
                    .graphicsLayer {
                        val s = 1f + 0.10f * p
                        scaleX = s; scaleY = s
                    }
            )
        }
        val showLabel = when (labelMode) {
            NavLabelMode.ALWAYS -> true
            NavLabelMode.SELECTED -> selected
            NavLabelMode.NEVER -> false
        }
        AnimatedVisibility(
            visible = showLabel,
            enter = fadeIn(tween(180)) + expandVertically(tween(180)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(120))
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) tabColor else c.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
