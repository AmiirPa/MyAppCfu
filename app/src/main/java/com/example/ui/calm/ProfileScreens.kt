package com.example.ui.calm

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
        ScreenTitle(
            title = "من",
            subtitle = if (currentUserId != null) "همگام‌سازی ابری فعال" else "ذخیره روی دستگاه"
        )

        // ── آمار مینیمال (بدون کادر و آیکون اضافه) ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MinimalStatItem(value = faDigits(uiState.completedLessonsCount), label = "درس")
            MinimalStatItem(value = faDigits(streak), label = "روز پیوسته")
            MinimalStatItem(value = faDigits(uiState.examResults.size), label = "آزمون")
            MinimalStatItem(value = faDigits(uiState.bookmarkedLessonsCount), label = "نشان‌شده")
        }

        MinimalDivider()
        MinimalListRow(
            title = "نشان‌شده‌ها",
            trailingText = faDigits(uiState.bookmarkedLessonsCount),
            onClick = { nav.push(Route.Saved) },
            modifier = Modifier.testTag("profile_saved_tile")
        )
        MinimalDivider()
        MinimalListRow(
            title = "گزارش پیشرفت",
            onClick = { nav.push(Route.Tool(ToolId.PROGRESS_REPORT)) },
            modifier = Modifier.testTag("profile_progress_tile")
        )
        MinimalDivider()
        MinimalListRow(
            title = "برنامه‌ریز روزانه",
            onClick = { nav.push(Route.Tool(ToolId.PLANNER)) },
            modifier = Modifier.testTag("profile_planner_tile")
        )
        MinimalDivider()
        MinimalListRow(
            title = "ابزارها",
            onClick = { nav.push(Route.Tools) },
            modifier = Modifier.testTag("profile_tools_tile")
        )
        MinimalDivider()

        // ── تنظیمات سریع و مینیمال ──
        SectionLabel("ظاهر")
        Box(Modifier.padding(horizontal = ScreenPadding)) {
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
        }

        SectionLabel("اندازهٔ متن")
        Box(Modifier.padding(horizontal = ScreenPadding)) {
            val scales = listOf(0.9f, 1f, 1.15f)
            Choice(
                options = listOf("کوچک", "معمولی", "بزرگ"),
                selected = scales.indexOfFirst { kotlin.math.abs(it - prefs.readingScale) < 0.01f }.let { if (it < 0) 1 else it },
                onSelect = { prefs.updateReadingScale(scales[it]) }
            )
        }

        SectionLabel("شروع مسیر")
        Box(Modifier.padding(horizontal = ScreenPadding)) {
            val stages = PathStage.entries
            Choice(
                options = listOf("دبستان", "متوسطه ۱", "متوسطه ۲"),
                selected = stages.indexOf(prefs.startStage).coerceAtLeast(0),
                onSelect = { prefs.updateStartStage(stages[it]) }
            )
        }

        Spacer(Modifier.height(22.dp))
        MinimalDivider()
        MinimalListRow(
            title = "تنظیمات",
            onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS)) }
        )
        MinimalDivider()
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
                subtitle = if (saved.isEmpty()) null else "${faDigits(saved.size)} درس",
                onBack = { nav.pop() }
            )
        }
        if (saved.isEmpty()) {
            item {
                QuietNote("هنوز درسی را نشان نکرده‌ای.")
            }
        } else {
            items(saved, key = { it.id }) { lesson ->
                val subjectTitle = remember(lesson.id) {
                    SubjectCatalog.getSubjectById(lesson.normalizedSubjectId()).shortTitle
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { nav.openLesson(lesson.id) }
                        .padding(start = ScreenPadding, end = 8.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "$subjectTitle — ${gradeCaption(lesson.grade)}",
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
                MinimalDivider()
            }
        }
    }
}

@Composable
private fun MinimalStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun Choice(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEachIndexed { i, o ->
            Pill(text = o, selected = i == selected, modifier = Modifier.weight(1f)) { onSelect(i) }
        }
    }
}

@Composable
private fun Pill(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val reduceMotion = LocalAppThemeController.current.reduceMotionEnabled
    val bg by animateColorAsState(
        if (selected) c.surface else Color.Transparent,
        if (reduceMotion) tween(0) else tween(180),
        label = "pill"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) c.onSurface else c.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private data class ToolEntry(
    val id: ToolId,
    val title: String,
    val subtitle: String
)

private val toolEntries = listOf(
    ToolEntry(ToolId.PLANNER, "برنامه‌ریز روزانه", "تقویم و کارهای امروز"),
    ToolEntry(ToolId.ROADMAP, "نقشهٔ راه کنکور ۱۴۰۶", "مرحله‌به‌مرحله تا کنکور"),
    ToolEntry(ToolId.PATH_100, "مسیر ۱ تا ۱۰۰", "همهٔ قدم‌ها یکجا"),
    ToolEntry(ToolId.LIBRARY, "کتاب‌های درسی", "منابع رسمی"),
    ToolEntry(ToolId.LEXICON, "واژگان و شعر", "لغت، شعر و آرایه"),
    ToolEntry(ToolId.HISTORY_VAULT, "سلسله‌های تاریخ", "دوره‌های تاریخی"),
    ToolEntry(ToolId.LABS, "آزمایشگاه یادگیری", "روش‌های مطالعه"),
    ToolEntry(ToolId.COUNSELING, "مشاوره", "راهنمای مطالعه"),
    ToolEntry(ToolId.ALL_LESSONS, "همهٔ درس‌ها", "جستجو در کل درس‌ها")
)

@Composable
fun ToolsScreen(nav: CalmNavigator) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item { BackHeader("ابزارها", onBack = { nav.pop() }) }
        items(toolEntries, key = { it.id.name }) { t ->
            MinimalListRow(
                title = t.title,
                subtitle = t.subtitle,
                onClick = { nav.push(Route.Tool(t.id)) }
            )
            MinimalDivider()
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
