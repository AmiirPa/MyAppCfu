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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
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
    val colors = MaterialTheme.colorScheme

    val streak = remember(uiState.completedStudyDays) {
        StreakCalculator.currentStreak(uiState.completedStudyDays)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 36.dp)
            .testTag("calm_profile_screen")
    ) {
        ScreenTitle(title = "پروفایل من")

        // ── کارت پروفایل و آمار ۴تایی ──
        CalmCard(
            modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp),
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primary.copy(alpha = 0.14f),
                    border = BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = CalmSvgIcons.StudentBadge,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "داوطلب فرهنگیان ۱۴۰۶",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (currentUserId != null) Icons.Filled.CloudDone else Icons.Filled.Smartphone,
                            contentDescription = null,
                            tint = if (currentUserId != null) CalmSuccess else colors.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (currentUserId != null) "همگام‌سازی ابری فعال" else "ذخیرهٔ امن روی دستگاه",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (currentUserId != null) CalmSuccess else colors.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.7f))
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatChipItem(
                    value = faDigits(uiState.completedLessonsCount),
                    label = "درس",
                    icon = Icons.Filled.School,
                    tint = Color(0xFF0F766E)
                )
                StatChipItem(
                    value = faDigits(streak),
                    label = "روز پیوسته",
                    icon = Icons.Filled.LocalFireDepartment,
                    tint = Color(0xFFD97706)
                )
                StatChipItem(
                    value = faDigits(uiState.examResults.size),
                    label = "آزمون",
                    icon = Icons.Filled.Quiz,
                    tint = Color(0xFF2563EB)
                )
                StatChipItem(
                    value = faDigits(uiState.bookmarkedLessonsCount),
                    label = "نشان‌شده",
                    icon = Icons.Filled.Bookmark,
                    tint = Color(0xFF7C3AED)
                )
            }
        }

        SectionLabel("امکانات و مدیریت مطالعه")

        // ── کارت گروهی منوها با آیکون‌های رنگی ──
        CalmCard(
            modifier = Modifier.padding(horizontal = ScreenPadding),
            contentPadding = PaddingValues(0.dp)
        ) {
            GroupedProfileRow(
                title = "نشان‌شده‌ها",
                subtitle = "درس‌هایی که ذخیره کرده‌ای",
                icon = Icons.Filled.Bookmark,
                tint = Color(0xFF7C3AED),
                trailingText = faDigits(uiState.bookmarkedLessonsCount),
                onClick = { nav.push(Route.Saved) },
                modifier = Modifier.testTag("profile_saved_tile")
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = colors.outlineVariant.copy(alpha = 0.65f))
            GroupedProfileRow(
                title = "گزارش پیشرفت",
                subtitle = "نمودار مطالعه و نقاط ضعف",
                icon = Icons.Filled.Assessment,
                tint = Color(0xFF059669),
                onClick = { nav.push(Route.Tool(ToolId.PROGRESS_REPORT)) },
                modifier = Modifier.testTag("profile_progress_tile")
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = colors.outlineVariant.copy(alpha = 0.65f))
            GroupedProfileRow(
                title = "برنامه‌ریز روزانه",
                subtitle = "تقویم و کارهای امروز",
                icon = Icons.Filled.CalendarMonth,
                tint = Color(0xFF2563EB),
                onClick = { nav.push(Route.Tool(ToolId.PLANNER)) },
                modifier = Modifier.testTag("profile_planner_tile")
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = colors.outlineVariant.copy(alpha = 0.65f))
            GroupedProfileRow(
                title = "ابزارهای آموزشی",
                subtitle = "کتابخانه، واژگان، تاریخ، آزمایشگاه و مشاوره",
                icon = Icons.Filled.Build,
                tint = Color(0xFFD97706),
                onClick = { nav.push(Route.Tools) },
                modifier = Modifier.testTag("profile_tools_tile")
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = colors.outlineVariant.copy(alpha = 0.65f))
            GroupedProfileRow(
                title = "تنظیمات پیشرفته",
                subtitle = "فونت، رنگ، اعراب‌گذاری و پشتیبان‌گیری",
                icon = Icons.Filled.Settings,
                tint = colors.onSurfaceVariant,
                onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS)) }
            )
        }

        SectionLabel("شخصی‌سازی سریع")

        CalmCard(
            modifier = Modifier.padding(horizontal = ScreenPadding),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text("ظاهر برنامه", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Spacer(Modifier.height(8.dp))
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

            Spacer(Modifier.height(16.dp))
            Text("اندازهٔ متن درس", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Spacer(Modifier.height(8.dp))
            val scales = listOf(0.9f, 1f, 1.15f)
            Choice(
                options = listOf("کوچک", "معمولی", "بزرگ"),
                selected = scales.indexOfFirst { kotlin.math.abs(it - prefs.readingScale) < 0.01f }.let { if (it < 0) 1 else it },
                onSelect = { prefs.updateReadingScale(scales[it]) }
            )

            Spacer(Modifier.height(16.dp))
            Text("نقطهٔ شروع مسیر یادگیری", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Spacer(Modifier.height(8.dp))
            Choice(
                options = listOf("دبستان", "متوسطه ۱", "متوسطه ۲"),
                selected = when (prefs.startStage) {
                    PathStage.ELEMENTARY -> 0
                    PathStage.MIDDLE -> 1
                    PathStage.HIGH -> 2
                },
                onSelect = {
                    prefs.updateStartStage(
                        when (it) {
                            0 -> PathStage.ELEMENTARY
                            1 -> PathStage.MIDDLE
                            else -> PathStage.HIGH
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun StatChipItem(value: String, label: String, icon: ImageVector, tint: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        SvgIconBox(icon = icon, tint = tint, size = 34.dp, iconSize = 18.dp, circular = true)
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GroupedProfileRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    tint: Color,
    trailingText: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SvgIconBox(icon = icon, tint = tint, size = 40.dp, iconSize = 20.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (!trailingText.isNullOrBlank()) {
            Spacer(Modifier.width(8.dp))
            StatusPill(text = trailingText, color = tint)
        }
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun SavedLessonsScreen(
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator
) {
    val saved = uiState.bookmarkedLessons
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("saved_lessons_screen"),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item {
            BackHeader(
                title = "نشان‌شده‌ها",
                subtitle = if (saved.isEmpty()) null else "${faDigits(saved.size)} درس ذخیره شده",
                onBack = { nav.pop() }
            )
        }
        if (saved.isEmpty()) {
            item {
                QuietNote("هنوز درسی را نشان نکرده‌ای. از بالای هر درس می‌توانی آن را ذخیره کنی.")
            }
        } else {
            items(saved, key = { it.id }) { lesson ->
                val subId = remember(lesson.id) { lesson.normalizedSubjectId() }
                val subjectTitle = remember(subId) { SubjectCatalog.getSubjectById(subId).shortTitle }
                CalmCard(
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp),
                    onClick = { nav.openLesson(lesson.id) },
                    contentPadding = PaddingValues(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SubjectSvgBadge(subjectId = subId, size = 42.dp, iconSize = 21.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "$subjectTitle • ${gradeCaption(lesson.grade)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { viewModel.toggleBookmark(lesson) }) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = "حذف نشان",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Choice(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val c = MaterialTheme.colorScheme
    val isDark = c.background.red < 0.5f
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) c.background else c.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, c.outlineVariant.copy(alpha = 0.85f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { i, o ->
                Pill(text = o, selected = i == selected, modifier = Modifier.weight(1f)) { onSelect(i) }
            }
        }
    }
}

@Composable
private fun Pill(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val reduceMotion = LocalAppThemeController.current.reduceMotionEnabled
    val bg by animateColorAsState(
        if (selected) c.primary else Color.Transparent,
        if (reduceMotion) tween(0) else tween(180),
        label = "pill"
    )
    val fg by animateColorAsState(
        if (selected) c.onPrimary else c.onSurfaceVariant,
        if (reduceMotion) tween(0) else tween(180),
        label = "pillFg"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = bg,
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = fg,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class ToolEntry(
    val id: ToolId,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

private val toolEntries = listOf(
    ToolEntry(ToolId.PLANNER, "برنامه‌ریز روزانه", "تقویم و کارهای امروز", Icons.Filled.CalendarMonth, Color(0xFF2563EB)),
    ToolEntry(ToolId.ROADMAP, "نقشهٔ راه ۱۴۰۶", "مرحله‌به‌مرحله تا کنکور", Icons.Filled.Explore, Color(0xFF0F766E)),
    ToolEntry(ToolId.PATH_100, "مسیر ۱ تا ۱۰۰", "همهٔ قدم‌ها یکجا", Icons.Filled.Route, Color(0xFF4F46E5)),
    ToolEntry(ToolId.LIBRARY, "کتاب‌های درسی", "منابع رسمی آموزش‌وپرورش", Icons.AutoMirrored.Filled.LibraryBooks, Color(0xFF059669)),
    ToolEntry(ToolId.LEXICON, "واژگان و شعر", "لغت، شعر و آرایه", Icons.Filled.Translate, Color(0xFF9333EA)),
    ToolEntry(ToolId.HISTORY_VAULT, "سلسله‌های تاریخ", "دوره‌های تاریخی ایران و جهان", Icons.Filled.HistoryEdu, Color(0xFFD97706)),
    ToolEntry(ToolId.LABS, "آزمایشگاه یادگیری", "تمرین تعاملی عروض، عربی و ریاضی", Icons.Filled.Science, Color(0xFF0284C7)),
    ToolEntry(ToolId.COUNSELING, "مشاوره و روش مطالعه", "راهنمای مطالعه و مدیریت آزمون", Icons.Filled.Psychology, Color(0xFFE11D48)),
    ToolEntry(ToolId.ALL_LESSONS, "همهٔ درس‌ها", "جستجوی کامل در آرشیو درس‌ها", Icons.AutoMirrored.Filled.MenuBook, Color(0xFF0D9488))
)

@Composable
fun ToolsScreen(nav: CalmNavigator) {
    val rows = remember { toolEntries.chunked(2) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { BackHeader("ابزارهای آموزشی", subtitle = "جعبه ابزار کامل کنکور انسانی و فرهنگیان", onBack = { nav.pop() }) }
        items(rows, key = { row -> row.joinToString("_") { it.id.name } }) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { t ->
                    CalmCard(
                        modifier = Modifier.weight(1f),
                        onClick = { nav.push(Route.Tool(t.id)) },
                        accentBorder = t.accent,
                        contentPadding = PaddingValues(15.dp)
                    ) {
                        SvgIconBox(icon = t.icon, tint = t.accent, size = 42.dp, iconSize = 22.dp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = t.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = t.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

fun toolTitle(id: ToolId): String = toolEntries.firstOrNull { it.id == id }?.title ?: when (id) {
    ToolId.DAILY_PLAN -> "برنامه‌ریز روزانه"
    ToolId.PROGRESS_REPORT -> "گزارش پیشرفت"
    ToolId.DIAGNOSTIC -> "سنجش سطح"
    ToolId.EXAM_ARCHIVE -> "آزمون‌های کنکور و نهایی"
    ToolId.ADVANCED_SETTINGS -> "تنظیمات"
    ToolId.JARGON -> "واژه‌نامهٔ ساده"
    else -> "ابزار"
}
