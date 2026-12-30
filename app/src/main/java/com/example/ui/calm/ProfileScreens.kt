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
import androidx.compose.material.icons.filled.DarkMode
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
import com.example.ui.calm.reading.ArabicAwareText as Text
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
    val colors = MaterialTheme.colorScheme

    val streak = remember(uiState.completedStudyDays) {
        StreakCalculator.currentStreak(uiState.completedStudyDays)
    }
    val m28 = m28Look()
    val profileHero: @Composable () -> Unit = {
        CalmCard(
            modifier = Modifier
                .padding(horizontal = ScreenPadding, vertical = 6.dp)
                .testTag("profile_hero"),
            contentPadding = PaddingValues(16.dp)
        ) {
            if (m28) {
                Text("کارنامهٔ من", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = colors.onSurface)
                Spacer(Modifier.height(10.dp))
            }
            com.example.ui.calm.art.HeroStats(
                listOf(
                    faDigits(uiState.completedLessonsCount) to "درس",
                    faDigits(streak) to "روز پیوسته",
                    faDigits(uiState.examResultsTotalCount) to "آزمون",
                    faDigits(uiState.bookmarkedLessonsCount) to "نشان‌شده"
                )
            )
        }
    }

    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("calm_profile_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "profile_content") {
            Column(Modifier.fillMaxWidth()) {
        ScreenTitle(
            title = "من",
            subtitle = if (currentUserId != null) "همگام‌سازی ابری فعال" else "ذخیره روی دستگاه"
        )

        // clean-ui: پیدا = یک گروه «تنظیمات، نشان‌شده‌ها، پیشرفت». پشت «بیشتر»: آمار، راهنما و مشاوره (هیچ کدام حذف نشده).
        if (m28) {
            // m28: «بیشتر» of «معلم ۲۸» — each door is its own list card with a duotone icon badge
            val h = com.example.ui.m28.IdentityBands
            Spacer(Modifier.height(4.dp))
            // m28: the study summary stays in view (the tab was half empty with it behind «بیشتر»)
            profileHero()
            com.example.ui.m28.M28ListCard(com.example.ui.m28.AppIcons.Settings, "تنظیمات", "ظاهر، متن، سطح شروع، مطالعه و حساب", h[4], Modifier.testTag("profile_settings_tile")) {
                nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS))
            }
            com.example.ui.m28.M28ListCard(
                com.example.ui.m28.AppIcons.Saved, "نشان‌شده‌ها", "درس‌هایی که ذخیره کرده‌ای", h[6], Modifier.testTag("profile_saved_tile"),
                trailing = if (uiState.bookmarkedLessonsCount > 0) ({ com.example.ui.m28.Pill(faDigits(uiState.bookmarkedLessonsCount), h[6]) }) else null
            ) { nav.push(Route.Saved) }
            com.example.ui.m28.M28ListCard(com.example.ui.m28.AppIcons.Notes, "پیشرفت درس‌ها", "وضعیت مطالعه به تفکیک هر درس و نکته‌های مطالعه", h[1], Modifier.testTag("profile_all_progress_tile")) {
                nav.push(Route.Progress)
            }
            com.example.ui.m28.M28ListCard(com.example.ui.m28.AppIcons.Roadmap, "گزارش پیشرفت", "نمودار مطالعه و نقاط ضعف", h[0], Modifier.testTag("profile_progress_tile")) {
                nav.push(Route.Tool(ToolId.PROGRESS_REPORT))
            }
        } else GroupCard(Modifier.padding(top = 8.dp)) {
            GroupRow(
                title = "تنظیمات",
                subtitle = "ظاهر، متن، سطح شروع، مطالعه و حساب",
                icon = Icons.Filled.Settings,
                tint = colors.onSurfaceVariant,
                onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS)) },
                modifier = Modifier.testTag("profile_settings_tile")
            )
            GroupDivider()
            GroupRow(
                title = "نشان‌شده‌ها",
                subtitle = "درس‌هایی که ذخیره کرده‌ای",
                icon = Icons.Filled.Bookmark,
                tint = Tone.secondary,
                trailingText = faDigits(uiState.bookmarkedLessonsCount),
                onClick = { nav.push(Route.Saved) },
                modifier = Modifier.testTag("profile_saved_tile")
            )
            GroupDivider()
            GroupRow(
                title = "پیشرفت درس‌ها",
                subtitle = "وضعیت مطالعه به تفکیک هر درس و نکته‌های مطالعه",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                tint = Tone.primary,
                onClick = { nav.push(Route.Progress) },
                modifier = Modifier.testTag("profile_all_progress_tile")
            )
            GroupDivider()
            GroupRow(
                title = "گزارش پیشرفت",
                subtitle = "نمودار مطالعه و نقاط ضعف",
                icon = Icons.Filled.Assessment,
                tint = Tone.secondary,
                onClick = { nav.push(Route.Tool(ToolId.PROGRESS_REPORT)) },
                modifier = Modifier.testTag("profile_progress_tile")
            )
        }

        MoreFold("profile_more_fold", Modifier.padding(top = 6.dp)) {
            if (!m28) profileHero()

            // declutter: «مشاوره و روش مطالعه» از تب ابزارها به این‌جا آمد
            SectionHeader("راهنما")
            if (m28) {
                GroupCard {
                    AppZeroGuideGroupRow(
                        onClick = { nav.push(Route.AppGuide) },
                        modifier = Modifier.testTag("profile_app_guide_tile")
                    )
                }
                com.example.ui.m28.M28ListCard(com.example.ui.m28.AppIcons.Advice, "مشاوره و روش مطالعه", "راهنمای مطالعه و مدیریت آزمون", com.example.ui.m28.IdentityBands[3], Modifier.testTag("profile_counseling_tile")) {
                    nav.push(Route.Tool(ToolId.COUNSELING))
                }
            } else GroupCard {
                AppZeroGuideGroupRow(
                    onClick = { nav.push(Route.AppGuide) },
                    modifier = Modifier.testTag("profile_app_guide_tile")
                )
                GroupDivider()
                GroupRow(
                    title = "مشاوره و روش مطالعه",
                    subtitle = "راهنمای مطالعه و مدیریت آزمون",
                    icon = Icons.Filled.Psychology,
                    tint = Tone.tertiary,
                    onClick = { nav.push(Route.Tool(ToolId.COUNSELING)) },
                    modifier = Modifier.testTag("profile_counseling_tile")
                )
            }
        }
    }
        }
    }
}

@Composable
fun SavedLessonsScreen(
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator
) {
    val saved = remember(uiState.allLessons, uiState.lessonProgressMap) { uiState.bookmarkedLessons }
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
                EmptyStateView("هنوز درسی را نشان نکرده‌ای. از بالای هر درس می‌توانی آن را ذخیره کنی.")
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

/** عنوان هر ابزار (برای سربرگ ToolHost). v7-ui: فهرست تکراری ابزارها از «من» حذف شد؛ ابزارها فقط در تب «ابزارها»اند. */
fun toolTitle(id: ToolId): String = when (id) {
    ToolId.PLANNER -> "برنامه‌ریز هوشمند"
    ToolId.DAILY_PLAN -> "کارهای روزانه و تقویم"
    ToolId.ROADMAP -> "نقشهٔ راه ۱۴۰۶"
    ToolId.PATH_100 -> "مسیر ۱ تا ۱۰۰"
    ToolId.LABS -> "آزمایشگاه یادگیری"
    ToolId.LEXICON -> "واژگان و شعر"
    ToolId.LIBRARY -> "کتاب‌های درسی"
    ToolId.COUNSELING -> "مشاوره و روش مطالعه"
    ToolId.ALL_LESSONS -> "همهٔ درس‌ها"
    ToolId.HISTORY_VAULT -> "سلسله‌های تاریخ"
    ToolId.PROGRESS_REPORT -> "گزارش پیشرفت"
    ToolId.DIAGNOSTIC -> "سنجش سطح"
    ToolId.EXAM_ARCHIVE -> "آزمون‌های کنکور و نهایی"
    ToolId.ADVANCED_SETTINGS -> "تنظیمات"
    ToolId.JARGON -> "واژه‌نامهٔ ساده"
    ToolId.STAGED_PATH -> "مسیر مرحله‌ای کنکور ۱۴۰۶"
}
