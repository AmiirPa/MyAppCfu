package com.example.ui.calm

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.ds.Minimal
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.reading.ArabicAwareText as Text
import com.example.ui.keypad.keypadFocusRing
import com.example.util.StreakCalculator

/*
 * declutter (۱۴۰۵/۰۹/۲۵): صفحه‌های کمکی برای ۴ تب «امروز · درس‌ها · تمرین · من».
 * هیچ محتوایی این‌جا تازه نوشته نشده؛ فقط درِ صفحه‌های قبلی جابه‌جا شده است.
 */

/* ───────────── تب «امروز»: «امروز من» / «برنامه» ───────────── */

@Composable
fun TodayTabScreen(
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    segment: Int,
    onSegment: (Int) -> Unit
) {
    // هر بخش وضعیت خودش را نگه می‌دارد (جای پیمایش، بخش برنامه‌ریز) وقتی بین دو بخش جابه‌جا می‌شوی
    val holder = rememberSaveableStateHolder()
    Column(Modifier.fillMaxSize().testTag("today_tab")) {
        TodaySegmentSwitch(selected = segment, onSelect = onSegment)
        val anim = transitionsEnabled()
        AnimatedContent(
            targetState = segment,
            transitionSpec = {
                if (!anim) (EnterTransition.None togetherWith ExitTransition.None).using(null)
                else {
                    val forward = targetState > initialState
                    val slideInSpec = tween<androidx.compose.ui.unit.IntOffset>(240, easing = com.example.ui.calm.ds.Motion.Emphasized)
                    val slideOutSpec = tween<androidx.compose.ui.unit.IntOffset>(180, easing = com.example.ui.calm.ds.Motion.Standard)
                    (slideInHorizontally(slideInSpec) { if (forward) -it / 10 else it / 10 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(slideOutSpec) { if (forward) it / 14 else -it / 14 } + fadeOut(tween(150)))
                }
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "todaySegment"
        ) { seg ->
            if (seg == TodaySegment.PLAN) {
                holder.SaveableStateProvider("today_seg_plan") {
                    // برنامه‌ریز کنکور (اندروید ۸ به بالا) یا برنامهٔ قبلی ۳ بخشی (زیر اندروید ۸)
                    SmartPlannerAndRoadmapScreen(viewModel, uiState, nav, initialSection = 0, active = LocalTabPageVisible.current)
                }
            } else {
                holder.SaveableStateProvider("today_seg_mine") {
                    TodayScreen(viewModel, uiState, nav, onOpenPlan = { onSegment(TodaySegment.PLAN) })
                }
            }
        }
    }
}

/** سوئیچ ساده‌ی دو بخشی بالای تب «امروز» (بدون حرکت؛ فقط رنگ عوض می‌شود). */
@Composable
fun TodaySegmentSwitch(selected: Int, onSelect: (Int) -> Unit) {
    val c = MaterialTheme.colorScheme
    val isDark = c.background.red < 0.5f
    val items = listOf(
        Triple(TodaySegment.MINE, "امروز من", "today_seg_mine"),
        Triple(TodaySegment.PLAN, "برنامه", "today_seg_plan")
    )
    val flat = flatLook()
    if (LocalLookSkin.current != null && !flat) {
        // visual-redesign: سوئیچ «امروز من / برنامه» به شکل هر ظاهر تازه (همان دو بخش، همان برچسب‌ها)
        SkinSegmentSwitch(items, selected, onSelect)
        return
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (flat) Color.Transparent else if (isDark) c.surfaceContainerLow else c.surfaceContainerLowest,
        border = BorderStroke(hairline(), c.outlineVariant.copy(alpha = if (isDark) 0.7f else 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 10.dp, bottom = 2.dp)
            .testTag("today_segment_switch")
    ) {
        val anim = transitionsEnabled()
        val haptic = rememberHaptic()
        Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            items.forEach { (idx, label, tag) ->
                val isSel = idx == selected
                val interaction = remember { MutableInteractionSource() }
                val bgColor by animateColorAsState(
                    targetValue = if (isSel) c.primaryContainer else Color.Transparent,
                    animationSpec = tween(if (anim) 190 else 0),
                    label = "segBg"
                )
                val txtColor by animateColorAsState(
                    targetValue = if (isSel) c.onPrimaryContainer else c.onSurfaceVariant,
                    animationSpec = tween(if (anim) 190 else 0),
                    label = "segTxt"
                )
                Surface(
                    onClick = { if (!isSel) { haptic(); onSelect(idx) } },
                    interactionSource = interaction,
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .pressScale(interaction, 0.975f)
                        .keypadFocusRing(RoundedCornerShape(12.dp))
                        .semantics { role = Role.Tab; this.selected = isSel }
                        .testTag(tag)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            color = txtColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/** پایین «امروز من»: تنها یک پیوند آرام به «مسیر و نقشهٔ راه» (راهنماها یک‌جا در تب «من» هستند). */
@Composable
fun TodayMoreLinks(nav: CalmNavigator) {
    Column(Modifier.padding(top = 14.dp).testTag("today_more_links")) {
        GroupCard {
            LinkRow(
                title = "مسیر و نقشهٔ راه",
                icon = Icons.Filled.Explore,
                tint = Tone.primary,
                tag = "today_paths_link",
                onClick = { nav.push(Route.Paths) }
            )
        }
    }
}

/* ───────────── «مسیر و نقشهٔ راه» (قبلاً بخش «برنامه‌ریزی و مسیر» تب ابزارها) ───────────── */

@Composable
fun PathsScreen(nav: CalmNavigator) {
    // زیر اندروید ۸ که برنامه‌ریز کنکور نیست، «کارهای روزانه و تقویم» هم همین‌جاست (مثل تب ابزارهای قبلی)
    val plannerTab = com.example.planner.bridge.PlannerLaunch.available
    LazyColumn(modifier = Modifier.fillMaxSize().testTag("paths_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "paths_hdr") { BackHeader("مسیر و نقشهٔ راه", onBack = { nav.pop() }) }
        item(key = "paths_rows") {
            GroupCard(Modifier.padding(top = 8.dp)) {
                LinkRow("نقشهٔ راه ۱۴۰۶", Icons.Filled.Explore, Tone.secondary, "paths_roadmap", subtitle = "تصویر کلی مراحل تا روز کنکور") {
                    nav.push(Route.Tool(ToolId.ROADMAP))
                }
                GroupDivider()
                LinkRow("مسیر مرحله‌ای کنکور ۱۴۰۶", Icons.Filled.School, Tone.tertiary, "paths_staged", subtitle = "برنامهٔ درس‌به‌درس و مرتب") {
                    nav.push(Route.Tool(ToolId.STAGED_PATH))
                }
                GroupDivider()
                LinkRow("مسیر ۱ تا ۱۰۰", Icons.Filled.Route, Tone.primary, "paths_path100", subtitle = "فهرست یکجای همهٔ قدم‌های یادگیری") {
                    nav.push(Route.Tool(ToolId.PATH_100))
                }
                if (!plannerTab) {
                    GroupDivider()
                    LinkRow("کارهای روزانه و تقویم", Icons.Filled.Today, Tone.primary, "paths_daily", subtitle = "فهرست کارها و تقویم شمسی") {
                        nav.push(Route.Tool(ToolId.DAILY_PLAN))
                    }
                }
            }
        }
    }
}

/* ───────────── «پیشرفت درس‌ها» (قبلاً کارت‌های پایین «امروز») ───────────── */

@Composable
fun SubjectsProgressScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    val summaries = remember(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap) {
        buildSubjectSummaries(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap)
    }
    val today = remember { StreakCalculator.todayEpochDay() }
    LazyColumn(modifier = Modifier.fillMaxSize().testTag("subjects_progress_screen"), contentPadding = PaddingValues(bottom = 32.dp)) {
        item(key = "sp_hdr") { BackHeader("پیشرفت درس‌ها", onBack = { nav.pop() }) }
        item(key = "sp_list") {
            KonkoorSubjectsProgress(
                summaries,
                onOpenSubject = { id -> nav.push(Route.Subject(id)) },
                onAllSubjects = { nav.goToSubjectsRoot() }
            )
        }
        item(key = "sp_insights") {
            StudyInsightsCard(summaries = summaries, studyDays = uiState.completedStudyDays, today = today)
        }
    }
}

/* ───────────── ردیف میان‌برهای بالای «درس‌ها» ───────────── */

@Composable
fun SubjectsQuickLinks(nav: CalmNavigator) {
    val links = listOf(
        QuickLink("پیشرفت", Icons.Filled.Assessment, "subjects_link_progress") { nav.push(Route.Progress) },
        // منابع و ابزارهای درسی (کتاب‌ها، واژه‌نامه، آزمایشگاه، تاریخ) = «کتابخانه»
        QuickLink("کتابخانه", Icons.AutoMirrored.Filled.LibraryBooks, "subjects_link_library") { nav.push(Route.Resources) },
        QuickLink("نشان‌شده‌ها", Icons.Filled.Bookmark, "subjects_link_saved") { nav.push(Route.Saved) }
    )
    val c = MaterialTheme.colorScheme
    val isDark = c.background.red < 0.5f
    // صفحهٔ باریک (هانوفر ۳۲۰dp): بی آیکون تا هر سه در یک ردیف جا شوند
    val narrow = (LocalScreenWidthDp.current ?: androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp) < 360
    val haptic = rememberHaptic()
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = ScreenPadding, vertical = 6.dp)
            .testTag("subjects_quick_links"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        links.forEach { l ->
            val interaction = remember { MutableInteractionSource() }
            Surface(
                onClick = { haptic(); l.onClick() },
                interactionSource = interaction,
                shape = skinCardShape(RoundedCornerShape(14.dp)),
                color = skinCardColor(if (isDark) c.surfaceContainerLow else c.surfaceContainerLowest),
                border = skinCardBorder(BorderStroke(hairline(), c.outlineVariant.copy(alpha = if (isDark) 0.7f else 0.8f))),
                shadowElevation = if (LocalLookSkin.current?.kind == SkinKind.TILES && !com.example.ui.calm.ds.CompactUi.on) 2.dp else 0.dp,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .pressScale(interaction, 0.97f)
                    .keypadFocusRing(skinCardShape(RoundedCornerShape(14.dp)))
                    .testTag(l.tag)
            ) {
                Row(Modifier.padding(horizontal = if (narrow) 10.dp else 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!narrow) {
                        Icon(l.icon, contentDescription = null, tint = c.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(l.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface, maxLines = 1)
                }
            }
        }
    }
}

private class QuickLink(val label: String, val icon: ImageVector, val tag: String, val onClick: () -> Unit)

/** ردیف پیوند ساده با متن ۱۴sp به بالا (عنوان ۱۵، زیرعنوان ۱۴). */
@Composable
fun LinkRow(
    title: String,
    icon: ImageVector,
    tint: Color,
    tag: String,
    subtitle: String? = null,
    glyph: com.example.ui.calm.art.GlyphKind? = null,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .pressScale(interaction, 0.988f)
            .keypadFocusRing(RoundedCornerShape(12.dp))
            .clickable(interactionSource = interaction, indication = LocalIndication.current) { haptic(); onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // همان تصویرک قبلی (GlyphTile) وقتی هست؛ وگرنه آیکون برداری
        if (glyph != null) com.example.ui.calm.art.GlyphTile(glyph, tint, size = 44.dp)
        else SvgIconBox(icon = icon, tint = tint, size = 38.dp, iconSize = 20.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, color = c.onSurface, maxLines = 3, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = c.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * سرپوشهٔ تاشو و سبک برای فهرست‌های بزرگ (LazyColumn): بدون تودرتو کردن ده‌ها کارت در یک item،
 * هر آیتم داخلی مستقل و روان مجازی‌سازی می‌شود. ناحیهٔ لمس دست‌کم ۶۴dp.
 */
@Composable
fun ExpandableFolderHeader(
    title: String,
    icon: ImageVector,
    tint: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badge: String? = null,
    fraction: Float = 0f,
    tag: String? = null
) {
    val c = MaterialTheme.colorScheme
    val accent = readableAccent(tint)
    val haptic = rememberHaptic()
    val interaction = remember { MutableInteractionSource() }
    val shape = skinCardShape(RoundedCornerShape(Minimal.card))
    val isDark = c.background.red < 0.5f
    Surface(
        shape = shape,
        color = skinCardColor(if (expanded) c.surfaceContainerLow else if (isDark) c.surfaceContainerLow else c.surfaceContainerLowest),
        border = skinCardBorder(
            BorderStroke(
                hairline(),
                c.outlineVariant.copy(alpha = if (isDark) 0.55f else 0.70f)
            )
        ),
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 4.dp)
            .pressScale(interaction, 0.985f)
            .keypadFocusRing(shape)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                role = Role.Button
            ) {
                haptic()
                onToggle()
            }
            .semantics {
                contentDescription = "$title، " + (if (expanded) "باز، برای بستن بزنید" else "بسته، برای باز کردن بزنید")
            }
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SvgIconBox(icon = icon, tint = accent, size = 38.dp, iconSize = 19.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = c.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (!badge.isNullOrBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = c.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = c.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
            if (fraction > 0f) {
                Spacer(Modifier.height(8.dp))
                ThinProgress(fraction = fraction, height = 3.dp, barColor = accent)
            }
        }
    }
}

/**
 * کارت پوشه‌ای یکپارچه برای گروه‌های کوچک و متوسط (محتوا داخل همان کارت باز و بسته می‌شود).
 */
@Composable
fun ExpandableFolderCard(
    title: String,
    icon: ImageVector,
    tint: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badge: String? = null,
    fraction: Float = 0f,
    tag: String? = null,
    content: @Composable () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val accent = readableAccent(tint)
    val anim = transitionsEnabled()
    val haptic = rememberHaptic()
    CalmCard(
        modifier = modifier
            .padding(horizontal = ScreenPadding, vertical = 5.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .clickable(role = Role.Button) { haptic(); onToggle() }
                    .semantics {
                        contentDescription = "$title، " + (if (expanded) "باز، برای بستن بزنید" else "بسته، برای باز کردن بزنید")
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SvgIconBox(icon = icon, tint = accent, size = 40.dp, iconSize = 20.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (fraction > 0f) {
                        Spacer(Modifier.height(6.dp))
                        ThinProgress(fraction = fraction, height = 4.dp, barColor = accent)
                    }
                }
                if (!badge.isNullOrBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = c.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = c.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = if (anim) {
                    expandVertically(androidx.compose.animation.core.tween(com.example.ui.calm.ds.Motion.SHORT, easing = com.example.ui.calm.ds.Motion.Emphasized)) +
                        fadeIn(androidx.compose.animation.core.tween(com.example.ui.calm.ds.Motion.SHORT))
                } else EnterTransition.None,
                exit = if (anim) {
                    shrinkVertically(androidx.compose.animation.core.tween(80, easing = com.example.ui.calm.ds.Motion.Exit)) +
                        fadeOut(androidx.compose.animation.core.tween(70))
                } else ExitTransition.None
            ) {
                Column(Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        thickness = hairline(),
                        color = c.outlineVariant.copy(alpha = 0.65f)
                    )
                    content()
                }
            }
        }
    }
}

