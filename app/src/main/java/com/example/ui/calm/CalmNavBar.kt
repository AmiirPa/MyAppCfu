package com.example.ui.calm

import com.example.ui.keypad.keypadFocusRing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.focus.focusRequester
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.calm.art.NavGlyph
import com.example.ui.calm.ds.hairline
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
 * نوار ناوبری پایین مینیمال Material 3: تخت با جداکنندهٔ ظریف بالایی،
 * آیکون‌های استاندارد خطی/توپر و نشانگر کپسولی تمیز.
 */
@Composable
fun CalmBottomBar(selected: CalmTab, onSelect: (CalmTab) -> Unit) {
    val prefs = rememberUiPrefs()
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val tabs = CalmTab.entries
    // «حالت گوشی دکمه‌ای (هانوفر)»: در ۲۴۰dp پنج برچسب کنار هم جا نمی‌شوند؛ فقط تب انتخاب‌شده برچسب دارد و جای بیشتری
    // می‌گیرد (بدون بریده شدن متن)، نوار کوتاه‌تر است. رنگ، آیکون و نشانگر کپسولی همان.
    val compact = com.example.ui.keypad.LocalKeypadActive.current
    val labelMode = if (compact && prefs.navLabelMode == NavLabelMode.ALWAYS) NavLabelMode.SELECTED else prefs.navLabelMode

    Surface(
        color = if (dark) c.surfaceContainerLow else c.surfaceContainerLowest,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("app_bottom_nav_bar")
    ) {
        Column(Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = hairline(),
                color = c.outlineVariant.copy(alpha = if (dark) 0.5f else 0.7f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(
                        when {
                            labelMode == NavLabelMode.NEVER -> if (compact) 48.dp else 58.dp
                            compact -> 56.dp
                            else -> 72.dp
                        }
                    )
                    .padding(horizontal = if (compact) 2.dp else 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { t ->
                    CleanNavItem(
                        tab = t,
                        selected = t == selected,
                        labelMode = labelMode,
                        onClick = { onSelect(t) },
                        compact = compact,
                        modifier = Modifier.weight(if (compact && t == selected && labelMode != NavLabelMode.NEVER) 2.2f else 1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CleanNavItem(
    tab: CalmTab,
    selected: Boolean,
    labelMode: NavLabelMode,
    onClick: () -> Unit,
    modifier: Modifier,
    compact: Boolean = false
) {
    val c = MaterialTheme.colorScheme
    val anim = transitionsEnabled()
    val haptic = rememberHaptic()
    val interaction = remember { MutableInteractionSource() }
    val pillColor by animateColorAsState(
        targetValue = if (selected) c.primaryContainer else androidx.compose.ui.graphics.Color.Transparent,
        animationSpec = tween(if (anim) 180 else 0),
        label = "navPill"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) c.onPrimaryContainer else c.onSurfaceVariant,
        animationSpec = tween(if (anim) 180 else 0),
        label = "navIconTint"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            // «حالت هانوفر»: کلید ۰ / منو فوکوس را روی تب فعلی می‌آورد؛ حلقهٔ فوکوس فقط با ورودی کلیدی
            .then(if (selected) Modifier.focusRequester(com.example.ui.keypad.LocalKeypadNavFocus.current) else Modifier)
            .keypadFocusRing(RoundedCornerShape(16.dp))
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
                .width(if (compact) 40.dp else 58.dp)
                .height(if (compact) 26.dp else 30.dp)
                .clip(CircleShape)
                .background(pillColor)
        ) {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(if (compact) 20.dp else 22.dp)
            )
        }
        val showLabel = when (labelMode) {
            NavLabelMode.ALWAYS -> true
            NavLabelMode.SELECTED -> selected
            NavLabelMode.NEVER -> false
        }
        AnimatedVisibility(
            visible = showLabel,
            enter = fadeIn(tween(140)),
            exit = fadeOut(tween(100))
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(if (compact) 2.dp else 4.dp))
                Text(
                    text = tab.label,
                    style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) c.primary else c.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
