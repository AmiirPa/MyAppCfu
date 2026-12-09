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
    CalmTab.PLAN -> NavGlyph.PLAN
    CalmTab.SUBJECTS -> NavGlyph.SUBJECTS
    CalmTab.TOOLS -> NavGlyph.TOOLS
    CalmTab.ME -> NavGlyph.ME
}

/**
 * نوار ناوبری پایین: شناور با گوشه‌های گرد و یک نشانگر کپسولیِ واحد که با فنر بین تب‌ها
 * «می‌لغزد» و هنگام حرکت کمی کش می‌آید (حس مایع)؛ رنگ کپسول هم بین رنگ دو تب نرم عوض می‌شود.
 *
 * perf: موقعیت و رنگ نشانگر فقط در مرحلهٔ رسم (drawBehind) خوانده می‌شوند؛ جابه‌جایی تب‌ها
 * هیچ recomposition فریم‌به‌فریمی برای نوار نمی‌سازد. مرکز هر آیکون از چیدمان واقعی خوانده
 * می‌شود، پس RTL/LTR، حالت برچسب و اندازهٔ فونت همیشه درست‌اند.
 */
@Composable
fun CalmBottomBar(selected: CalmTab, onSelect: (CalmTab) -> Unit) {
    if (com.example.ui.calm.ds.minimalModern()) {
        MinimalBottomBar(selected, onSelect)
        return
    }
    val prefs = rememberUiPrefs()
    val c = MaterialTheme.colorScheme
    val dark = c.background.red < 0.5f
    val floating = prefs.floatingNavBar
    val anim = transitionsEnabled()
    val tabs = CalmTab.entries
    // perf: خود State نگه داشته می‌شود و فقط داخل drawBehind خوانده می‌شود؛
    // پس هر فریم انیمیشن فقط رسم را باطل می‌کند و CalmBottomBar دوباره ترکیب (recompose) نمی‌شود.
    val indicatorPos = animateFloatAsState(
        targetValue = selected.ordinal.toFloat(),
        animationSpec = if (anim) spring(dampingRatio = 0.78f, stiffness = 420f) else snap(),
        label = "navIndicator"
    )
    // مرکز آیکون هر تب نسبت به ردیف (پیکسل)؛ با هر چیدمان به‌روز می‌شود.
    val centers = remember { List(tabs.size) { mutableStateOf(Offset.Unspecified) } }
    val rowOrigin = remember { mutableStateOf(Offset.Zero) }
    val tabColors = remember { tabs.map { com.example.ui.calm.art.Vivid.forGlyph(it.glyph()) } }
    val capA = if (dark) 0.34f else 0.20f
    Surface(
        shape = if (floating) RoundedCornerShape(30.dp) else RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = if (dark) c.surfaceContainerHigh else c.surfaceContainerLowest,
        shadowElevation = if (floating && !dark) 12.dp else 0.dp,
        border = androidx.compose.foundation.BorderStroke(
            0.7.dp,
            if (dark) androidx.compose.ui.graphics.Brush.verticalGradient(
                listOf(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.10f), androidx.compose.ui.graphics.Color.White.copy(alpha = 0.02f))
            ) else androidx.compose.ui.graphics.SolidColor(c.outlineVariant.copy(alpha = 0.5f))
        ),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .then(if (floating) Modifier.padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 10.dp) else Modifier)
            .testTag("app_bottom_nav_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (prefs.navLabelMode == NavLabelMode.NEVER) 58.dp else 66.dp)
                .padding(horizontal = 6.dp)
                .onGloballyPositioned { rowOrigin.value = it.positionInRoot() }
                .drawBehind {
                    val pos = indicatorPos.value.coerceIn(0f, (tabs.size - 1).toFloat())
                    val i0 = kotlin.math.floor(pos).toInt().coerceIn(0, tabs.size - 1)
                    val i1 = (i0 + 1).coerceAtMost(tabs.size - 1)
                    val f = pos - i0
                    val a = centers[i0].value
                    val b = centers[i1].value
                    if (!a.isSpecified || !b.isSpecified) return@drawBehind
                    val origin = rowOrigin.value
                    val center = androidx.compose.ui.geometry.lerp(a, b, f) - origin
                    // کشیدگی: وسط حرکت کپسول تا ۴۰٪ پهن‌تر می‌شود و در مقصد جمع می‌شود.
                    val stretch = 1f + 0.4f * kotlin.math.sin(f * Math.PI.toFloat())
                    val h = 32.dp.toPx()
                    val w = 62.dp.toPx() * stretch
                    val col0 = androidx.compose.ui.graphics.lerp(tabColors[i0][0], tabColors[i1][0], f)
                    val col1 = androidx.compose.ui.graphics.lerp(tabColors[i0][1], tabColors[i1][1], f)
                    // هالهٔ نرم زیر کپسول
                    drawCircle(
                        androidx.compose.ui.graphics.Brush.radialGradient(
                            listOf(col0.copy(alpha = if (dark) 0.22f else 0.16f), androidx.compose.ui.graphics.Color.Transparent),
                            center = center, radius = w * 0.62f
                        ),
                        radius = w * 0.62f, center = center
                    )
                    drawRoundRect(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(col0.copy(alpha = capA), col1.copy(alpha = capA)),
                            startX = center.x - w / 2f, endX = center.x + w / 2f
                        ),
                        topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(h / 2f)
                    )
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { idx, t ->
                NavItem(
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
private fun NavItem(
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
            .pressScale(interaction, 0.92f)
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
            // نشانگر کپسولی را خود نوار (CalmBottomBar) با یک کپسول لغزان رسم می‌کند.
            val dark = c.background.red < 0.5f
            val tabColors = remember(tab) { com.example.ui.calm.art.Vivid.forGlyph(tab.glyph()) }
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
                        // پرش کوچک رو به بالا هنگام انتخاب
                        translationY = -1.5.dp.toPx() * p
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
                    color = androidx.compose.ui.graphics.lerp(c.onSurfaceVariant, c.primary, p.coerceIn(0f, 1f)),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}


/**
 * نوار پایین «مینیمال مدرن»: کپسول شناور (گوشهٔ کامل) با فاصلهٔ ۱۶ از لبه‌ها، سطح خنثی،
 * خط مویی ۱ پیکسل و تنها سایهٔ نرم برنامه (فقط روز). تب فعال یک کپسول پرِ رنگ تأکیدی است که
 * با فنر «لغزش تب» (۰٫۷۲/۴۸۰) جابه‌جا می‌شود؛ بدون گرادیان، هاله و چندرنگی.
 * perf: مثل نوار اصلی، موقعیت کپسول فقط در مرحلهٔ رسم خوانده می‌شود.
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
    val pill = c.primary
    val line = com.example.ui.calm.ds.hairline()
    Surface(
        shape = RoundedCornerShape(percent = 50),
        color = if (dark) c.surfaceContainerHigh else c.surface,
        shadowElevation = if (dark) 0.dp else 10.dp,
        border = androidx.compose.foundation.BorderStroke(line, c.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 12.dp)
            .testTag("app_bottom_nav_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (prefs.navLabelMode == NavLabelMode.NEVER) 60.dp else 64.dp)
                .padding(horizontal = 6.dp)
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
                    val h = 32.dp.toPx()
                    val w = 56.dp.toPx()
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
                .width(56.dp)
                .height(32.dp)
                .onGloballyPositioned { coords ->
                    val pos = coords.positionInRoot()
                    onIconCenter(Offset(pos.x + coords.size.width / 2f, pos.y + coords.size.height / 2f))
                }
        ) {
            NavGlyphIcon(
                glyph = tab.glyph(),
                progress = p.coerceIn(0f, 1f),
                color = androidx.compose.ui.graphics.lerp(c.onSurfaceVariant, c.onPrimary, p.coerceIn(0f, 1f)),
                accent = androidx.compose.ui.graphics.Color.Transparent,
                modifier = Modifier.size(22.dp)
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
                Spacer(Modifier.height(2.dp))
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) c.onSurface else c.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
