package com.example.ui.calm

import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Quiz

import com.example.ui.keypad.keypadFocusRing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.focus.focusRequester
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ripple
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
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

/** m28: the «معلم ۲۸» duotone icon of each bottom tab (res/drawable/ic_m_nav_*.xml). */
// v74: the icons of the Moalem28 reference shots (rounded Material set: home, open book, «?» quiz card, 2×2 grid)
fun CalmTab.m28Icon(): androidx.compose.ui.graphics.vector.ImageVector = when (this) {
    CalmTab.TODAY -> androidx.compose.material.icons.Icons.Rounded.Home
    CalmTab.PLANNER -> com.example.ui.m28.AppIcons.NavPlan
    CalmTab.SUBJECTS -> androidx.compose.material.icons.Icons.AutoMirrored.Rounded.MenuBook
    CalmTab.PRACTICE -> androidx.compose.material.icons.Icons.Rounded.Quiz
    CalmTab.ME -> androidx.compose.material.icons.Icons.Rounded.GridView
}

/** v73: Moalem28's four bottom tabs («خانه · درسنامه · آزمون · بیشتر»); the planner opens from the home tile «برنامه». */
val M28_TABS: List<CalmTab> = listOf(CalmTab.TODAY, CalmTab.SUBJECTS, CalmTab.PRACTICE, CalmTab.ME)

/** Moalem28 tab labels (AppRoot.tabs). */
fun CalmTab.m28Label(): String = when (this) {
    CalmTab.TODAY -> "خانه"
    CalmTab.PLANNER -> "برنامه"
    CalmTab.SUBJECTS -> "درسنامه"
    CalmTab.PRACTICE -> "آزمون"
    CalmTab.ME -> "بیشتر"
}

fun CalmTab.glyph(): NavGlyph = when (this) {
    CalmTab.TODAY -> NavGlyph.TODAY
    CalmTab.PLANNER -> NavGlyph.PLAN
    CalmTab.SUBJECTS -> NavGlyph.SUBJECTS
    CalmTab.PRACTICE -> NavGlyph.PRACTICE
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
    val skin = LocalLookSkin.current
    val tabs = if (skin == null) M28_TABS else CalmTab.entries
    // v74: keypad = Moalem28 Hanofer bottom bar (solid accent, yellow focus, «۱ خانه …»)
    if (skin == null && com.example.ui.calm.ds.CompactUi.on) { if (LocalAppLook.current != AppLook.TEXT_ONLY) HBottomBar(selected, onSelect) else M28CompactBar(selected, onSelect); return }
    val narrowBar = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 360

    if (skin?.kind == SkinKind.TILES) {
        // visual-redesign «کاشی نرم»: نوار شناور گرد با سایهٔ نرم
        Box(
            Modifier
                .fillMaxWidth()
                .background(c.background)
                .navigationBarsPadding()
                .padding(horizontal = if (com.example.ui.calm.ds.CompactUi.on) 4.dp else 12.dp, vertical = if (com.example.ui.calm.ds.CompactUi.on) 2.dp else 8.dp)
                .testTag("app_bottom_nav_bar")
        ) {
            Surface(
                color = c.surfaceContainerLowest,
                shape = RoundedCornerShape(28.dp),
                // «حالت هانوفر»: بی‌سایه (سایهٔ elevation روی Mali-T720 گران است)
                shadowElevation = if (com.example.ui.calm.ds.CompactUi.on) 0.dp else 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(navBarHeight(prefs.navLabelMode, 70.dp))
                        .padding(horizontal = if (com.example.ui.calm.ds.CompactUi.on) 2.dp else if (narrowBar) 0.dp else 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { t ->
                        CleanNavItem(tab = t, selected = t == selected, labelMode = prefs.navLabelMode, onClick = { onSelect(t) }, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        return
    }

    if (skin == null) { M28NavigationBar(selected, onSelect); return }

    Surface(
        color = when (skin?.kind) {
            SkinKind.PAGE, SkinKind.BOLD -> c.background
            // m28: the «معلم ۲۸» bar (Material NavigationBar on surfaceContainerLow, no divider)
            null -> c.surfaceContainerLow
            else -> if (dark) c.surfaceContainerLow else c.surfaceContainerLowest
        },
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("app_bottom_nav_bar")
    ) {
        Column(Modifier.fillMaxWidth()) {
            if (skin != null) HorizontalDivider(
                thickness = if (skin.kind == SkinKind.BOLD) 2.dp else hairline(),
                color = if (skin?.kind == SkinKind.BOLD) c.onSurface else c.outlineVariant.copy(alpha = if (dark) 0.5f else 0.7f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(navBarHeight(prefs.navLabelMode, if (skin == null) 80.dp else 72.dp))
                    // clean-ui: پنج تب؛ روی صفحهٔ باریک (هانوفر ۳۲۰dp) حاشیهٔ کناری کمتر تا «برنامه‌ریز» با ۱۴sp جا شود
                    .padding(horizontal = if (com.example.ui.calm.ds.CompactUi.on || narrowBar) 2.dp else 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { t ->
                    CleanNavItem(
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
}

/** ارتفاع نوار پایین؛ «حالت هانوفر» (صفحهٔ ۳۲۰px) کوتاه‌تر تا جای محتوا بماند. */
private fun navBarHeight(mode: NavLabelMode, normal: androidx.compose.ui.unit.Dp): androidx.compose.ui.unit.Dp = when {
    mode == NavLabelMode.NEVER -> if (com.example.ui.calm.ds.CompactUi.on) 46.dp else 58.dp
    com.example.ui.calm.ds.CompactUi.on -> 54.dp
    else -> normal
}

@Composable
private fun CleanNavItem(
    tab: CalmTab,
    selected: Boolean,
    labelMode: NavLabelMode,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val c = MaterialTheme.colorScheme
    val anim = transitionsEnabled()
    val haptic = rememberHaptic()
    val interaction = remember { MutableInteractionSource() }
    val skinKind = LocalLookSkin.current?.kind
    // looks-10 «بی‌حواس‌پرتی»: نوار پایین فقط با نوشته (بی آیکون)، تب فعلی پررنگ با خط زیر
    val textOnly = LocalLookSkin.current?.icons == false
    // visual-redesign: صفحهٔ کتاب = بی‌کپسول (فقط رنگ و خط زیر)؛ کاشی نرم / پررنگ = کپسول/مربع پُر رنگ اصلی
    val pillColor by animateColorAsState(
        targetValue = when {
            !selected || skinKind == SkinKind.PAGE -> androidx.compose.ui.graphics.Color.Transparent
            skinKind == SkinKind.TILES || skinKind == SkinKind.BOLD -> c.primary
            else -> c.primaryContainer
        },
        animationSpec = tween(if (anim) 200 else 0),
        label = "navPill"
    )
    val iconColor by animateColorAsState(
        targetValue = when {
            selected && (skinKind == SkinKind.TILES || skinKind == SkinKind.BOLD) -> c.onPrimary
            selected && skinKind == SkinKind.PAGE -> c.primary
            selected -> c.onPrimaryContainer
            else -> c.onSurfaceVariant
        },
        animationSpec = tween(if (anim) 200 else 0),
        label = "navIconTint"
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) c.primary else c.onSurfaceVariant,
        animationSpec = tween(if (anim) 180 else 0),
        label = "navLabelTint"
    )
    val pillScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.72f,
        animationSpec = if (anim) spring(dampingRatio = 0.74f, stiffness = 540f) else tween(0),
        label = "navPillScale"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.07f else 1f,
        animationSpec = if (anim) spring(dampingRatio = 0.65f, stiffness = 520f) else tween(0),
        label = "navIconScale"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            // «حالت هانوفر»: کلید ۰ / منو فوکوس را روی تب فعلی می‌آورد؛ حلقهٔ فوکوس فقط با ورودی کلیدی
            .then(if (selected) Modifier.focusRequester(com.example.ui.keypad.LocalKeypadNavFocus.current) else Modifier)
            .keypadFocusRing(RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interaction,
                indication = ripple(bounded = false, radius = 34.dp, color = c.primary),
                role = Role.Tab
            ) {
                if (!selected) haptic()
                onClick()
            }
            .minimalPress(interaction)
            .semantics { this.selected = selected; contentDescription = if (skinKind == null) tab.m28Label() else tab.label }
            .testTag("nav_tab_${tab.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // m28: «معلم ۲۸» pill (64×32) and duotone icons that pop with a small bounce when selected
        val m28 = LocalLookSkin.current == null
        val pillW = if (com.example.ui.calm.ds.CompactUi.on) 44.dp else if (m28) 64.dp else 58.dp
        val pillH = if (com.example.ui.calm.ds.CompactUi.on) 26.dp else if (m28) 32.dp else 30.dp
        if (!textOnly) Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(pillW)
                .height(pillH)
        ) {
            val pillShape = if (skinKind == SkinKind.BOLD) RoundedCornerShape(6.dp) else CircleShape
            Box(
                Modifier
                    .width(pillW)
                    .height(pillH)
                    .graphicsLayer {
                        scaleX = pillScale
                        scaleY = if (selected) 1f else 0.9f
                        alpha = if (selected) 1f else 0f
                    }
                    .clip(pillShape)
                    .background(pillColor)
                    .then(
                        if (selected && skinKind == SkinKind.PAGE) Modifier.drawBehind {
                            val t = 3.dp.toPx()
                            drawRect(c.tertiary, androidx.compose.ui.geometry.Offset(size.width * 0.25f, size.height - t), androidx.compose.ui.geometry.Size(size.width * 0.5f, t))
                        } else Modifier
                    )
            )
            Icon(
                imageVector = if (m28) tab.m28Icon() else if (selected) tab.selectedIcon else tab.icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier
                    .size(if (com.example.ui.calm.ds.CompactUi.on) 20.dp else if (m28) 24.dp else 22.dp)
                    .graphicsLayer {
                        val sc = if (m28 && selected) iconScale * 1.1f else iconScale
                        scaleX = sc
                        scaleY = sc
                    }
            )
        }
        val showLabel = textOnly || when (labelMode) {
            NavLabelMode.ALWAYS -> true
            NavLabelMode.SELECTED -> selected
            NavLabelMode.NEVER -> false
        }
        AnimatedVisibility(
            visible = showLabel,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(110))
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(if (com.example.ui.calm.ds.CompactUi.on) 2.dp else 4.dp))
                Text(
                    text = if (m28) tab.m28Label() else tab.label,
                    // clean-ui: ۵ تب، متن ۱۴sp (bodyMedium)؛ «حالت هانوفر» (فشرده، ۲۴۰dp): labelMedium مثل قبل
                    style = if (com.example.ui.calm.ds.CompactUi.on) MaterialTheme.typography.labelMedium else if (m28) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = labelColor,
                    maxLines = 1,
                    softWrap = false,
                    modifier = if (textOnly && selected) Modifier.drawBehind {
                        val t = 2.dp.toPx()
                        drawRect(c.onSurface, androidx.compose.ui.geometry.Offset(0f, size.height - t), androidx.compose.ui.geometry.Size(size.width, t))
                    } else Modifier
                )
            }
        }
    }
}


/**
 * v73: literal port of Moalem28 AppRoot.CompactBar (240×320 keypad phones): 46dp, icon + «۱ خانه» style label with its
 * number key, solid highlight on the current tab, focus ring for the D-pad.
 */
@Composable
private fun M28CompactBar(selected: CalmTab, onSelect: (CalmTab) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().background(cs.surfaceContainer).navigationBarsPadding().testTag("app_bottom_nav_bar")) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(cs.outline))
        Row(Modifier.fillMaxWidth().height(46.dp).padding(horizontal = 2.dp, vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            M28_TABS.forEachIndexed { i, t ->
                val sel = selected == t
                val src = remember { MutableInteractionSource() }
                val shape = RoundedCornerShape(8.dp)
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .then(if (sel) Modifier.focusRequester(com.example.ui.keypad.LocalKeypadNavFocus.current) else Modifier)
                        .keypadFocusRing(shape)
                        .clip(shape)
                        .background(if (sel) cs.primary else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable(interactionSource = src, indication = ripple(), role = Role.Tab, onClick = { onSelect(t) })
                        .semantics { this.selected = sel; contentDescription = t.m28Label() }
                        .testTag("nav_tab_${t.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    val fg = if (sel) cs.onPrimary else cs.onSurface
                    Icon(t.m28Icon(), contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
                    Text("${com.example.ui.m28.digitFor('1' + i)} ${t.m28Label()}", color = fg, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}


/**
 * v74: Moalem28 AppRoot bottom bar, literally: Material3 NavigationBar (surfaceContainerLow, no tonal elevation) with
 * NavigationBarItem per tab (primaryContainer indicator, onPrimaryContainer icon, primary label), the label capped at
 * font scale 1.3, and TabIcon (a one-shot 1.18× pop with a tilt that settles upright).
 */
@Composable
private fun M28NavigationBar(selected: CalmTab, onSelect: (CalmTab) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val fs = androidx.compose.ui.platform.LocalDensity.current.fontScale
    val labelStyle = MaterialTheme.typography.labelMedium.let { it.copy(fontSize = it.fontSize * (minOf(fs, 1.3f) / fs)) }
    androidx.compose.material3.NavigationBar(containerColor = cs.surfaceContainerLow, tonalElevation = 0.dp, modifier = Modifier.testTag("app_bottom_nav_bar")) {
        M28_TABS.forEach { t ->
            val sel = t == selected
            NavigationBarItem(
                selected = sel,
                onClick = { onSelect(t) },
                icon = { M28TabIcon(t, sel) },
                label = { Text(t.m28Label(), style = labelStyle, maxLines = 1) },
                colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                    indicatorColor = cs.primaryContainer, selectedIconColor = cs.onPrimaryContainer, selectedTextColor = cs.primary,
                    unselectedIconColor = cs.onSurfaceVariant, unselectedTextColor = cs.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("nav_tab_${t.name.lowercase()}"),
            )
        }
    }
}

@Composable
internal fun M28TabIcon(t: CalmTab, selected: Boolean) {
    val s by androidx.compose.animation.core.animateFloatAsState(
        if (selected) 1.18f else 1f,
        if (com.example.ui.m28.Motion.reduce) androidx.compose.animation.core.tween(0) else androidx.compose.animation.core.spring(dampingRatio = 0.45f, stiffness = 500f),
        label = "tabIcon",
    )
    Icon(t.m28Icon(), contentDescription = t.m28Label(), modifier = Modifier.graphicsLayer { scaleX = s; scaleY = s; rotationZ = if (selected) (s - 1.18f) * -60f else 0f })
}
