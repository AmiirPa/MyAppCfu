package com.example.ui.calm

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
        color = if (dark) c.surfaceContainerHigh else c.surfaceContainerLowest,
        shadowElevation = if (floating && !dark) 10.dp else 0.dp,
        // Graphics Pro: در حالت تیره لبهٔ بالایی نورانی (گرادیان) برای عمق؛ روز همان خط مویی آرام.
        border = if (dark) androidx.compose.foundation.BorderStroke(
            0.8.dp,
            androidx.compose.ui.graphics.Brush.verticalGradient(
                listOf(
                    androidx.compose.ui.graphics.Color.White.copy(alpha = com.example.ui.calm.ds.Tint.edgeLightDark + 0.04f),
                    c.outlineVariant.copy(alpha = 0.2f)
                )
            )
        ) else androidx.compose.foundation.BorderStroke(0.6.dp, c.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .then(if (floating) Modifier.padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 10.dp) else Modifier)
            .testTag("app_bottom_nav_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (prefs.navLabelMode == NavLabelMode.NEVER) 58.dp else 66.dp)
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
        Box(contentAlignment = Alignment.Center, modifier = Modifier.width(64.dp).height(32.dp)) {
            // نشانگر کپسولی که با فنر باز می‌شود
            // v7 فوق‌گرافیکی: کپسول گرادیانی با هالهٔ نرم زیرش
            // v7 گرافیکی: هر تب کپسول گرادیانی رنگ خودش را دارد (امروز نارنجی، دروس آبی، …)
            val dark = c.background.red < 0.5f
            val tabColors = remember(tab) { com.example.ui.calm.art.Vivid.forGlyph(tab.glyph()) }
            val capA = if (dark) 0.34f else 0.22f
            val indicator = tabColors[0].copy(alpha = capA)
            val indicator2 = tabColors[1].copy(alpha = capA)
            val glow = tabColors[0]
            Canvas(Modifier.width(64.dp).height(32.dp)) {
                val w = size.width * (0.45f + 0.55f * p)
                if (p > 0.01f) {
                    val a = p.coerceIn(0f, 1f)
                    drawCircle(
                        androidx.compose.ui.graphics.Brush.radialGradient(
                            listOf(glow.copy(alpha = 0.22f * a), androidx.compose.ui.graphics.Color.Transparent),
                            center = center, radius = size.width * 0.6f
                        ),
                        radius = size.width * 0.6f, center = center
                    )
                    drawRoundRect(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(indicator.copy(alpha = indicator.alpha * a), indicator2.copy(alpha = indicator2.alpha * a))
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
                color = androidx.compose.ui.graphics.lerp(
                    c.onSurfaceVariant,
                    if (dark) androidx.compose.ui.graphics.lerp(tabColors[0], androidx.compose.ui.graphics.Color.White, 0.30f)
                    else androidx.compose.ui.graphics.lerp(tabColors[0], androidx.compose.ui.graphics.Color.Black, 0.38f),
                    p.coerceIn(0f, 1f)
                ),
                accent = tabColors[1].copy(alpha = 0.30f),
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        val s = 1f + 0.08f * p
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
                    color = if (selected) c.primary else c.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
