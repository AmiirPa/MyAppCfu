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
import com.example.ui.svgtext.Text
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
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Cloud

@Composable
fun ProfileScreen(
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    currentUserId: String?
) {
    if (com.example.ui.theme.isMinimalUi()) ProfileScreenMinimal(viewModel = viewModel, uiState = uiState, nav = nav, currentUserId = currentUserId) else ProfileScreenClassic(viewModel = viewModel, uiState = uiState, nav = nav, currentUserId = currentUserId)
}

@Composable
private fun ProfileScreenClassic(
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

    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("calm_profile_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "profile_content") {
            Column(Modifier.fillMaxWidth()) {
        ScreenTitle(
            title = "من",
            subtitle = "پیشرفت، ذخیره‌ها و تنظیمات"
        )

        // ── قاب مصوّر پروفایل + آمار ۴تایی ──
        com.example.ui.calm.art.IllustratedHero(
            title = "داوطلب فرهنگیان ۱۴۰۶",
            eyebrow = if (currentUserId != null) "☁ همگام‌سازی ابری فعال" else "ذخیرهٔ امن روی دستگاه",
            accent = colors.secondary,
            titleLarge = false,
            artSize = 96.dp,
            minHeight = 150.dp,
            tag = "profile_hero",
            modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
            art = { m -> com.example.ui.calm.art.AvatarOrbitArt(initial = "ف", modifier = m) },
            footer = {
                com.example.ui.calm.art.HeroStats(
                    listOf(
                        faDigits(uiState.completedLessonsCount) to "درس",
                        faDigits(streak) to "روز پیوسته",
                        faDigits(uiState.examResults.size) to "آزمون",
                        faDigits(uiState.bookmarkedLessonsCount) to "نشان‌شده"
                    )
                )
            }
        )

        SectionHeader("پیشرفت و ذخیره‌ها")
        GroupCard {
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
                title = "گزارش پیشرفت",
                subtitle = "نمودار مطالعه و نقاط ضعف",
                icon = Icons.Filled.Assessment,
                tint = Tone.secondary,
                onClick = { nav.push(Route.Tool(ToolId.PROGRESS_REPORT)) },
                modifier = Modifier.testTag("profile_progress_tile")
            )
        }

        SectionHeader("برنامه")
        GroupCard {
            GroupRow(
                title = "تنظیمات",
                subtitle = "ظاهر، متن، مطالعه، صفحهٔ امروز و حساب",
                icon = Icons.Filled.Settings,
                tint = colors.onSurfaceVariant,
                onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS)) },
                modifier = Modifier.testTag("profile_settings_tile")
            )
        }
    }
        }
    }
}

@Composable
private fun ProfileScreenMinimal(
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    currentUserId: String?
) {
    // minimal-ui: سرصفحهٔ متنی + آمار ساده در یک کارت تخت؛ ردیف‌ها با آیکون خطی.
    val colors = MaterialTheme.colorScheme

    val streak = remember(uiState.completedStudyDays) {
        StreakCalculator.currentStreak(uiState.completedStudyDays)
    }

    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("calm_profile_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "profile_content") {
            Column(Modifier.fillMaxWidth()) {
                ScreenTitle(
                    title = "من",
                    subtitle = "پیشرفت، ذخیره‌ها و تنظیمات"
                )

                CalmCard(
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp).testTag("profile_hero"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    // ui-clarity: آواتار کوچک با حرف اول (همان «ف» کلاسیک) در دایرهٔ تینت ملایم، بدون حلقهٔ سنگین.
                    Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .size(48.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(warmTint(colors.primary, 1.2f))
                            .testTag("profile_avatar"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "ف",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = warmAccent(colors.primary)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                    Text(
                        "داوطلب فرهنگیان ۱۴۰۶",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface
                    )
                    // ui-declutter: نماد ابر به‌صورت آیکون برداری (بدون نویسهٔ ایموجی)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (currentUserId != null) {
                            Icon(
                                androidx.compose.material.icons.Icons.Outlined.Cloud,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            if (currentUserId != null) "همگام‌سازی ابری فعال" else "ذخیرهٔ امن روی دستگاه",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    }
                    }
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth()) {
                        listOf(
                            faDigits(uiState.completedLessonsCount) to "درس",
                            faDigits(streak) to "روز پیوسته",
                            faDigits(uiState.examResults.size) to "آزمون",
                            faDigits(uiState.bookmarkedLessonsCount) to "نشان‌شده"
                        ).forEach { (value, label) ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    value,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                SectionHeader("پیشرفت و ذخیره‌ها")
                GroupCard {
                    GroupRow(
                        title = "نشان‌شده‌ها",
                        subtitle = "درس‌هایی که ذخیره کرده‌ای",
                        icon = androidx.compose.material.icons.Icons.Outlined.BookmarkBorder,
                        tint = colors.onSurfaceVariant,
                        // ui-declutter: شمار نشان‌شده‌ها همین بالا در کارت آمار آمده؛ اینجا تکرار نمی‌شود.
                        onClick = { nav.push(Route.Saved) },
                        modifier = Modifier.testTag("profile_saved_tile")
                    )
                    GroupDivider()
                    GroupRow(
                        title = "گزارش پیشرفت",
                        subtitle = "نمودار مطالعه و نقاط ضعف",
                        icon = androidx.compose.material.icons.Icons.Outlined.Assessment,
                        tint = colors.onSurfaceVariant,
                        onClick = { nav.push(Route.Tool(ToolId.PROGRESS_REPORT)) },
                        modifier = Modifier.testTag("profile_progress_tile")
                    )
                }

                SectionHeader(MinimalNames.SETTINGS_GROUP) // ui-clarity: «برنامه» با «برنامه‌ریز» اشتباه می‌شد
                GroupCard {
                    GroupRow(
                        title = "تنظیمات",
                        subtitle = "ظاهر، متن، مطالعه، صفحهٔ امروز و حساب",
                        icon = androidx.compose.material.icons.Icons.Outlined.Settings,
                        tint = colors.onSurfaceVariant,
                        onClick = { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS)) },
                        modifier = Modifier.testTag("profile_settings_tile")
                    )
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
    if (com.example.ui.theme.isMinimalUi()) SavedLessonsScreenMinimal(viewModel = viewModel, uiState = uiState, nav = nav) else SavedLessonsScreenClassic(viewModel = viewModel, uiState = uiState, nav = nav)
}

@Composable
private fun SavedLessonsScreenClassic(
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
                EmptyStateView("هنوز درسی را نشان نکرده‌ای. از بالای هر درس می‌توانی آن را ذخیره کنی.", art = { m -> com.example.ui.calm.art.BookmarkHeartArt(m) })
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
private fun SavedLessonsScreenMinimal(
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator
) {
    // minimal-ui: ردیف‌های ساده در یک کارت گروهی با خط مویی (بدون نشان رنگی درس).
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
                EmptyStateView("هنوز درسی را نشان نکرده‌ای. از بالای هر درس می‌توانی آن را ذخیره کنی.", art = { m -> com.example.ui.calm.art.BookmarkHeartArt(m) })
            }
        } else {
            items(saved, key = { it.id }) { lesson ->
                val subId = remember(lesson.id) { lesson.normalizedSubjectId() }
                val subjectTitle = remember(subId) { SubjectCatalog.getSubjectById(subId).shortTitle }
                CalmCard(
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp),
                    onClick = { nav.openLesson(lesson.id) },
                    contentPadding = PaddingValues(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
