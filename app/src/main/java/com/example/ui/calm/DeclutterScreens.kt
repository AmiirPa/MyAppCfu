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
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.stateDescription
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
 * declutter (۱۴۰۵/۰۹/۲۵): صفحه‌های کمکی برای ۵ تب «امروز · برنامه‌ریز · درس‌ها · تمرین · من» (clean-ui).
 * هیچ محتوایی این‌جا تازه نوشته نشده؛ فقط درِ صفحه‌های قبلی جابه‌جا شده است.
 */

/* ───────────── تب «برنامه‌ریز» (clean-ui؛ قبلاً امروز › «برنامه») ───────────── */

/**
 * تب «برنامه‌ریز»: همان برنامه‌ریز کنکور (اندروید ۸ به بالا) یا برنامهٔ قبلی ۳ بخشی (زیر اندروید ۸)، بی هیچ تغییری.
 * بالایش فقط وقتی اعلان‌ها خاموش است یک ردیف یک‌خطی «اعلان‌ها خاموش است — روشن کن» می‌آید (با هر بار برگشتن به
 * برنامه دوباره بررسی می‌شود). خود برنامه‌ریز فقط وقتی ساخته می‌شود که این تب یک بار دیده شده باشد.
 */
@Composable
fun PlannerTabScreen(
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    isCurrentPage: Boolean = true
) {
    var visited by rememberSaveable { mutableStateOf(isCurrentPage) }
    androidx.compose.runtime.LaunchedEffect(isCurrentPage) { if (isCurrentPage) visited = true }
    Column(Modifier.fillMaxSize().testTag("planner_tab")) {
        // the Konkur planner (Android 8+) shows its own «اعلان‌های برنامه نمی‌رسد» card on its Today screen (notifications,
        // exact alarms, background limits); this one-line row is only for the older planner below Android 8, so the
        // planner tab never shows two notifications-off prompts
        if (!com.example.planner.bridge.PlannerLaunch.available) PlannerNotificationsOffRow()
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (visited) {
                // برنامه‌ریز کنکور (اندروید ۸ به بالا) یا برنامهٔ قبلی ۳ بخشی (زیر اندروید ۸)
                SmartPlannerAndRoadmapScreen(viewModel, uiState, nav, initialSection = 0, active = LocalTabPageVisible.current)
            }
        }
    }
}

/** ردیف یک‌خطی بالای «برنامه‌ریز» وقتی اعلان‌ها خاموش است؛ وقتی روشن است هیچ چیز نمی‌کشد. */
@Composable
fun PlannerNotificationsOffRow() {
    val ctx = LocalContext.current
    var enabled by remember { mutableStateOf(ir.konkur.planner.ui.NotificationAsk.enabled(ctx)) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) enabled = ir.konkur.planner.ui.NotificationAsk.enabled(ctx)
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        ir.konkur.planner.ui.NotificationAsk.markAsked(ctx)
        enabled = ir.konkur.planner.ui.NotificationAsk.enabled(ctx)
    }
    if (enabled) return
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .keypadFocusRing(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button) {
                val permDenied = Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                val activity = ctx.findActivity()
                // اگر اندروید هنوز اجازه می‌دهد پنجرهٔ اجازه دوباره باز شود، همان را می‌پرسیم؛ وگرنه تنظیمات اعلان گوشی
                val canAsk = permDenied && (!ir.konkur.planner.ui.NotificationAsk.requested(ctx) ||
                    (activity != null && androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(activity, android.Manifest.permission.POST_NOTIFICATIONS)))
                if (canAsk) {
                    ir.konkur.planner.ui.NotificationAsk.markRequested(ctx)
                    launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    ir.konkur.planner.ui.NotificationAsk.openSettings(ctx)
                }
            }
            .padding(horizontal = ScreenPadding, vertical = 8.dp)
            .testTag("planner_notif_off"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.NotificationsOff, contentDescription = null, tint = c.error, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            "اعلان‌ها خاموش است — روشن کن",
            style = MaterialTheme.typography.titleSmall.atLeast14(),
            fontWeight = FontWeight.SemiBold,
            color = c.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun android.content.Context.findActivity(): android.app.Activity? {
    var c: android.content.Context? = this
    while (c is android.content.ContextWrapper) {
        if (c is android.app.Activity) return c
        c = c.baseContext
    }
    return null
}

/* ───────────── «بیشتر»: تا کردن چیزهای اضافه (هیچ چیز حذف نمی‌شود) ───────────── */

/** ردیف «بیشتر» / «کمتر» (متن ۱۴sp به بالا، حلقهٔ فوکوس کلیدها، بی حرکت). */
@Composable
fun MoreFoldRow(tag: String, open: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier, inset: androidx.compose.ui.unit.Dp = ScreenPadding) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = inset, vertical = 6.dp)
            .heightIn(min = 48.dp)
            .keypadFocusRing(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClickLabel = if (open) "بستن" else "باز کردن") { onToggle() }
            .semantics { stateDescription = if (open) "باز" else "بسته" }
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            if (open) "کمتر" else "بیشتر",
            style = MaterialTheme.typography.titleMedium.atLeast14(),
            fontWeight = FontWeight.SemiBold,
            color = c.primary,
            modifier = Modifier.weight(1f)
        )
        Icon(
            if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
            contentDescription = null,
            tint = c.primary,
            modifier = Modifier.size(22.dp)
        )
    }
}

/** «بیشتر» با محتوای تاشده زیرش (بسته به‌طور پیش‌فرض؛ وضعیت با چرخش صفحه می‌ماند؛ بی پویانمایی). */
@Composable
fun MoreFold(tag: String, modifier: Modifier = Modifier, inset: androidx.compose.ui.unit.Dp = ScreenPadding, content: @Composable () -> Unit) {
    var open by rememberSaveable(tag) { mutableStateOf(false) }
    Column(modifier) {
        MoreFoldRow(tag, open, onToggle = { open = !open }, inset = inset)
        if (open) Column(Modifier.testTag(tag + "_content")) { content() }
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
    if (m28Look()) {
        // m28: folder = «معلم ۲۸» card (colour emblem, bold title, count, smooth bar)
        M28CalmCard(
            modifier = modifier
                .padding(horizontal = ScreenPadding, vertical = 5.dp)
                .keypadFocusRing(RoundedCornerShape(18.dp))
                .then(if (tag != null) Modifier.testTag(tag) else Modifier)
                .semantics {
                    role = Role.Button
                    contentDescription = "$title، " + (if (expanded) "باز، برای بستن بزنید" else "بسته، برای باز کردن بزنید")
                },
            onClick = onToggle,
            tonal = expanded,
            accent = accent,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(Modifier.fillMaxWidth().heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically) {
                com.example.ui.m28.ColorEmblem(icon, accent, 42.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = c.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (!subtitle.isNullOrBlank()) {
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (!badge.isNullOrBlank()) {
                    Spacer(Modifier.width(8.dp))
                    com.example.ui.m28.M28BadgeChip(badge, accent)
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (fraction > 0f) {
                Spacer(Modifier.height(8.dp))
                com.example.ui.m28.SmoothBar(fraction, color = accent, height = 6.dp)
            }
        }
        return
    }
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
                // keypad (240dp): no icon box, so the folder title keeps one line
                if (!com.example.ui.calm.ds.CompactUi.on) {
                    SvgIconBox(icon = icon, tint = accent, size = 38.dp, iconSize = 19.dp)
                    Spacer(Modifier.width(12.dp))
                }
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

