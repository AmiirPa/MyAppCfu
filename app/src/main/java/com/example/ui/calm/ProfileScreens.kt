package com.example.ui.calm

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.BuildCircle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.components.SavedItemsModalSheet
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalAppThemeController
import com.example.util.StreakCalculator

@Composable
fun ProfileScreen(
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    currentUserId: String?
) {
    val themeController = LocalAppThemeController.current
    val prefs = LocalCalmPrefs.current
    var showSaved by remember { mutableStateOf(false) }
    if (showSaved) {
        SavedItemsModalSheet(
            uiState = uiState,
            onOpenLesson = { id -> showSaved = false; nav.openLesson(id) },
            onToggleBookmark = { viewModel.toggleBookmark(it) },
            onDismiss = { showSaved = false }
        )
    }

    val streak = remember(uiState.completedStudyDays) {
        StreakCalculator.currentStreak(uiState.completedStudyDays)
    }
    val totalLessonsCount = uiState.allLessons.size.coerceAtLeast(1)
    val overallFraction = (uiState.completedLessonsCount.toFloat() / totalLessonsCount).coerceIn(0f, 1f)
    val overallPercent = (overallFraction * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp)
            .testTag("calm_profile_screen")
    ) {
        ScreenTitle(
            title = "من",
            subtitle = if (currentUserId != null) "حساب ابری متصل است" else "ذخیرهٔ خودکار پیشرفت روی همین گوشی",
            trailing = {
                SvgIconBox(
                    icon = CalmSvgIcons.StudentBadge,
                    tint = MaterialTheme.colorScheme.primary,
                    size = 44.dp,
                    iconSize = 24.dp,
                    circular = true
                )
            }
        )

        Spacer(Modifier.height(6.dp))

        // ── ۱. کارت خلاصهٔ وضعیت و آمار کلیدی مطالعه (۴ شاخص با آیکون SVG) ──
        CalmCard(
            modifier = Modifier.padding(horizontal = ScreenPadding),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "خلاصهٔ کارنامه و فعالیت",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${faDigits(uiState.completedLessonsCount)} از ${faDigits(uiState.allLessons.size)} درس کل برنامه مطالعه شده",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${faDigits(overallPercent)}٪",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            ThinProgress(overallFraction, height = 6.dp)
            Spacer(Modifier.height(14.dp))

            val statPrimary = MaterialTheme.colorScheme.primary
            val statSecondary = MaterialTheme.colorScheme.secondary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileStatBox(
                    value = faDigits(uiState.completedLessonsCount),
                    label = "درس تمام‌شده",
                    icon = CalmSvgIcons.CompletedCheckBadge,
                    tint = statPrimary,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatBox(
                    value = faDigits(streak),
                    label = "روز پیوسته",
                    icon = CalmSvgIcons.StreakFlame,
                    tint = statPrimary,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatBox(
                    value = faDigits(uiState.examResults.size),
                    label = "آزمون‌ها",
                    icon = CalmSvgIcons.ExamTrophy,
                    tint = statSecondary,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatBox(
                    value = faDigits(uiState.bookmarkedLessonsCount),
                    label = "نشان‌شده",
                    icon = CalmSvgIcons.BookmarkStar,
                    tint = statSecondary,
                    onClick = { showSaved = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // ── ۲. شبکهٔ منظم ۲×۲ دسترسی سریع به بخش‌های کاربردی ──
        SectionLabel("دسترسی سریع")
        val tilePrimary = MaterialTheme.colorScheme.primary
        val tileSecondary = MaterialTheme.colorScheme.secondary
        Column(
            modifier = Modifier.padding(horizontal = ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickAccessTile(
                    title = "نشان‌شده‌ها",
                    subtitle = "${faDigits(uiState.bookmarkedLessonsCount)} درس ذخیره‌شده",
                    icon = CalmSvgIcons.BookmarkStar,
                    tint = tilePrimary,
                    onClick = { showSaved = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_saved_tile")
                )
                QuickAccessTile(
                    title = "گزارش پیشرفت",
                    subtitle = "آمار و نمودار مطالعه",
                    icon = Icons.Outlined.Insights,
                    tint = tilePrimary,
                    onClick = { nav.push(Route.Tool(ToolId.PROGRESS_REPORT)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_progress_tile")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickAccessTile(
                    title = "برنامه‌ریز روزانه",
                    subtitle = "تقویم و پومودورو",
                    icon = Icons.Outlined.CalendarMonth,
                    tint = tileSecondary,
                    onClick = { nav.push(Route.Tool(ToolId.PLANNER)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_planner_tile")
                )
                QuickAccessTile(
                    title = "ابزارهای کنکور",
                    subtitle = "نقشهٔ راه، کتاب‌ها و…",
                    icon = Icons.Outlined.BuildCircle,
                    tint = tileSecondary,
                    onClick = { nav.push(Route.Tools) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_tools_tile")
                )
            }
        }

        // ── ۳. کارت یکپارچه و منظم «تنظیمات نمایش و مسیر یادگیری» ──
        SectionLabel("تنظیمات نمایش و مطالعه")
        CalmCard(
            modifier = Modifier.padding(horizontal = ScreenPadding),
            contentPadding = PaddingValues(16.dp)
        ) {
            // ۳.۱ ظاهر برنامه
            SettingSectionHeader(
                title = "ظاهر برنامه",
                subtitle = "انتخاب حالت روز، شب یا هماهنگ با گوشی",
                icon = CalmSvgIcons.ThemeSunMoon,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(10.dp))
            Choice(
                options = listOf("خودکار", "روشن", "تیره"),
                selected = when (themeController.themeMode) {
                    AppThemeMode.LIGHT -> 1
                    AppThemeMode.DARK -> 2
                    else -> 0
                },
                onSelect = {
                    themeController.updateThemeMode(
                        when (it) {
                            1 -> AppThemeMode.LIGHT
                            2 -> AppThemeMode.DARK
                            else -> AppThemeMode.SYSTEM
                        }
                    )
                }
            )

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Spacer(Modifier.height(14.dp))

            // ۳.۲ اندازهٔ متن درس
            SettingSectionHeader(
                title = "اندازهٔ متن درسنامه",
                subtitle = "تنظیم درشتی نوشته‌ها هنگام مطالعهٔ درس‌ها",
                icon = CalmSvgIcons.TypographyScale,
                tint = Color(0xFF0D9488)
            )
            Spacer(Modifier.height(10.dp))
            val scales = listOf(0.9f, 1f, 1.15f)
            Choice(
                options = listOf("کوچک", "معمولی", "بزرگ"),
                selected = scales.indexOfFirst { kotlin.math.abs(it - prefs.readingScale) < 0.01f }.let { if (it < 0) 1 else it },
                onSelect = { prefs.updateReadingScale(scales[it]) }
            )

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Spacer(Modifier.height(14.dp))

            // ۳.۳ نقطهٔ شروع مسیر یادگیری
            SettingSectionHeader(
                title = "نقطهٔ شروع مسیر یادگیری",
                subtitle = "مشخص کن برنامهٔ روزانه از چه پایه‌ای برایت چیده شود",
                icon = CalmSvgIcons.PathCompass,
                tint = Color(0xFFD97706)
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PathStage.entries.forEach { st ->
                    val isSelected = prefs.startStage == st
                    Surface(
                        onClick = { prefs.updateStartStage(st) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surface
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = st.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // ── ۴. حساب کاربری و تنظیمات پیشرفته ──
        SectionLabel("حساب و تنظیمات پیشرفته")
        CalmRow(
            title = "تنظیمات پیشرفته و حساب",
            subtitle = "ورود با گوگل، انتخاب فونت و پشتیبان‌گیری",
            leading = {
                SvgIconBox(
                    icon = Icons.Outlined.Settings,
                    tint = MaterialTheme.colorScheme.primary,
                    size = 42.dp,
                    iconSize = 22.dp
                )
            },
            onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS)) }
        )
    }
}

@Composable
private fun ProfileStatBox(
    value: String,
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.22f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SvgIconBox(
                icon = icon,
                tint = tint,
                size = 38.dp,
                iconSize = 20.dp
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Outlined.ChevronLeft,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SettingSectionHeader(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SvgIconBox(
            icon = icon,
            tint = tint,
            size = 34.dp,
            iconSize = 18.dp
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun Choice(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { i, o ->
            Pill(text = o, selected = i == selected, modifier = Modifier.weight(1f), flat = true) { onSelect(i) }
        }
    }
}

@Composable
private fun Pill(text: String, selected: Boolean, modifier: Modifier = Modifier, flat: Boolean = false, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val reduceMotion = LocalAppThemeController.current.reduceMotionEnabled
    val bg by animateColorAsState(
        if (selected) (if (flat) c.primaryContainer else c.primaryContainer) else Color.Transparent,
        if (reduceMotion) tween(0) else tween(200),
        label = "pill"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = if (flat) Alignment.Center else Alignment.CenterStart
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) c.onPrimaryContainer else c.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private data class ToolEntry(
    val id: ToolId,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color
)

private val toolEntries = listOf(
    ToolEntry(ToolId.PLANNER, "برنامه‌ریز مطالعه و امروز", "برنامهٔ هوشمند، کارهای شخصی و تقویم", Icons.Outlined.CalendarMonth, Color(0xFF2563EB)),
    ToolEntry(ToolId.ROADMAP, "نقشهٔ راه کنکور ۱۴۰۶", "مرحله‌به‌مرحله تا کنکور", Icons.Outlined.Map, Color(0xFF0D9488)),
    ToolEntry(ToolId.PATH_100, "مسیر کامل ۱ تا ۱۰۰", "همهٔ قدم‌های مسیر یکجا", Icons.Outlined.Route, Color(0xFF7C3AED)),
    ToolEntry(ToolId.LIBRARY, "کتاب‌های درسی و منابع", "PDF کتاب‌ها", Icons.Outlined.LibraryBooks, Color(0xFFD97706)),
    ToolEntry(ToolId.LEXICON, "واژگان و شعرهای کنکور", "معنی لغت، شعر، آرایه", Icons.AutoMirrored.Outlined.MenuBook, Color(0xFFDB2777)),
    ToolEntry(ToolId.HISTORY_VAULT, "سلسله‌های تاریخ", "حفظ آسان دوره‌ها", Icons.Outlined.History, Color(0xFFEA580C)),
    ToolEntry(ToolId.LABS, "آزمایشگاه یادگیری", "درخت‌ها، نمودارها، روش رتبه‌برترها", Icons.Outlined.Science, Color(0xFF0891B2)),
    ToolEntry(ToolId.COUNSELING, "مشاوره و تجربه‌ها", "راهنمای مطالعه و انگیزه", Icons.Outlined.Forum, Color(0xFF059669)),
    ToolEntry(ToolId.ALL_LESSONS, "فهرست و جستجوی همهٔ درس‌ها", "پیدا کردن هر درس", Icons.AutoMirrored.Outlined.ListAlt, Color(0xFF4F46E5))
)

@Composable
fun ToolsScreen(nav: CalmNavigator) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { BackHeader("ابزارها", subtitle = "ابزارهای کمکی و مکمل مطالعه", onBack = { nav.pop() }) }
        items(toolEntries, key = { it.id.name }) { t ->
            CalmRow(
                title = t.title,
                subtitle = t.subtitle,
                leading = {
                    SvgIconBox(
                        icon = t.icon,
                        tint = t.tint,
                        size = 42.dp,
                        iconSize = 22.dp
                    )
                },
                onClick = { nav.push(Route.Tool(t.id)) }
            )
        }
    }
}

fun toolTitle(id: ToolId): String = toolEntries.firstOrNull { it.id == id }?.title ?: when (id) {
    ToolId.DAILY_PLAN -> "برنامه‌ریز مطالعه و امروز"
    ToolId.PROGRESS_REPORT -> "گزارش پیشرفت"
    ToolId.DIAGNOSTIC -> "سنجش سطح"
    ToolId.EXAM_ARCHIVE -> "آزمون‌های کنکور و نهایی"
    ToolId.ADVANCED_SETTINGS -> "تنظیمات پیشرفته"
    ToolId.JARGON -> "واژه‌نامهٔ ساده"
    else -> "ابزار"
}
