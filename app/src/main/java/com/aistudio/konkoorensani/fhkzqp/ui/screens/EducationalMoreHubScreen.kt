package com.aistudio.konkoorensani.fhkzqp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import com.aistudio.konkoorensani.fhkzqp.ui.components.jellyBounce
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.konkoorensani.fhkzqp.R
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.OfficialTextbookPageRegistry
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.OfficialTextbookPageSpec
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.SubjectCatalog
import com.aistudio.konkoorensani.fhkzqp.ui.AppTab
import com.aistudio.konkoorensani.fhkzqp.ui.KonkoorUiState
import com.aistudio.konkoorensani.fhkzqp.ui.KonkoorViewModel
import com.aistudio.konkoorensani.fhkzqp.ui.components.BidiFormatter
import com.aistudio.konkoorensani.fhkzqp.ui.theme.BespokeSubjectEmblemIcon
import com.aistudio.konkoorensani.fhkzqp.ui.theme.BespokeTextbookCoverBadge
import com.aistudio.konkoorensani.fhkzqp.ui.theme.LocalAppThemeController
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectBespokeCanvasPattern
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectDesignSystem

/**
 * Ultra-graphical, strictly organized, zero-clutter Hub and Section Controller for the "More" (بیشتر) tab.
 * Organizes all tools and resources cleanly by Official Textbook (بر اساس کتاب درسی) and keeps extra
 * descriptions tucked behind `!` toggle buttons so everything is in its proper place without visual noise.
 */
@Composable
fun OrganizedMoreSectionScreen(
    initialSubSection: Int = 0,
    uiState: KonkoorUiState,
    viewModel: KonkoorViewModel,
    currentUserId: String? = null,
    userDisplayName: String? = null,
    onShowMessage: (String) -> Unit = {}
) {
    // 0: پیشخوان کتاب‌محور (Hub Overview), 1: کارگاه‌ها (Labs), 2: نقشه راه (Roadmap),
    // 3: مشاوره (Counseling), 4: کتابخانه (Library), 5: تنظیمات (Settings)
    var activeSection by remember(initialSubSection) { mutableIntStateOf(initialSubSection) }
    val themeController = LocalAppThemeController.current

    BackHandler(enabled = activeSection != 0) {
        activeSection = 0
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textColor = MaterialTheme.colorScheme.onSurface

    val navItems = remember(themeController.appLanguage) {
        listOf(
            HubNavItem(0, themeController.tr("پیشخوان", "Hub"), Icons.Default.Dashboard, "more_tab_hub"),
            HubNavItem(1, themeController.tr("کارگاه‌ها", "Labs"), Icons.Default.Science, "more_tab_labs"),
            HubNavItem(2, themeController.tr("نقشه راه", "Roadmap"), Icons.Default.Map, "more_tab_roadmap"),
            HubNavItem(3, themeController.tr("مشاوره", "Counseling"), Icons.Default.School, "more_tab_counseling"),
            HubNavItem(4, themeController.tr("کتابخانه", "Library"), Icons.Default.MenuBook, "more_tab_library"),
            HubNavItem(6, themeController.tr("یادگیری ساده", "Simple Learning"), Icons.Default.Lightbulb, "more_tab_simple_learning"),
            HubNavItem(5, themeController.tr("تنظیمات", "Settings"), Icons.Default.Settings, "more_tab_settings")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("organized_more_section_root")
    ) {
        // Sticky Top Segmented Bar for instant switching
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            shape = RoundedCornerShape(14.dp),
            color = surfaceColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { item ->
                    val isSelected = activeSection == item.id
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { activeSection = item.id }
                            .testTag(item.tag),
                        color = if (isSelected) primaryColor else Color.Transparent,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = if (isSelected) onPrimaryColor else mutedColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = BidiFormatter.applyPreferredDigits(item.label),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) onPrimaryColor else mutedColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // Sub-screen header with direct "Return to Hub" navigation
        if (activeSection != 0) {
            val currentItem = navItems.firstOrNull { it.id == activeSection } ?: navItems[0]
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, borderColor.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = currentItem.icon,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = currentItem.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { activeSection = 0 }
                            .testTag("btn_back_to_more_hub"),
                        color = primaryColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "بازگشت به پیشخوان",
                                tint = primaryColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "بازگشت به پیشخوان",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor
                            )
                        }
                    }
                }
            }
        }

        // Main Animated Section Body
        AnimatedContent(
            targetState = activeSection,
            transitionSpec = {
                fadeIn(animationSpec = tween(160)) togetherWith
                    fadeOut(animationSpec = tween(120))
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            label = "OrganizedMoreTransition"
        ) { sectionIdx ->
            when (sectionIdx) {
                0 -> EducationalCentralHubView(
                    uiState = uiState,
                    onNavigateSection = { targetSection -> activeSection = targetSection },
                    onNavigateTab = { viewModel.selectTab(it) },
                    onSelectSubject = { subjectId ->
                        viewModel.selectSubject(subjectId, navigateToLessons = true)
                    }
                )

                1 -> InteractiveLabsScreen(
                    onOpenLesson = { lessonId ->
                        viewModel.selectTab(AppTab.HOME)
                        viewModel.openLesson(lessonId)
                    },
                    onSelectSubject = { subjectId ->
                        viewModel.selectSubject(subjectId, navigateToLessons = true)
                    }
                )

                2 -> MasterKonkoorRoadmapScreen(
                    uiState = uiState,
                    onOpenLesson = { lessonId ->
                        viewModel.selectTab(AppTab.HOME)
                        viewModel.openLesson(lessonId)
                    },
                    onSelectSubject = { subjectId ->
                        viewModel.selectSubject(subjectId, navigateToLessons = true)
                    },
                    onNavigateTab = { tab -> viewModel.selectTab(tab) },
                    onToggleStep = { stepId -> viewModel.toggleRoadmapStep(stepId) }
                )

                3 -> CounselingAndMentorshipScreen(
                    uiState = uiState,
                    onNavigateTab = { viewModel.selectTab(it) }
                )

                4 -> com.aistudio.konkoorensani.fhkzqp.ui.components.LibraryAndResourcesCatalogView(
                    allLessons = uiState.allLessons,
                    onOpenLesson = { lessonId ->
                        viewModel.selectTab(AppTab.LESSONS)
                        viewModel.openLesson(lessonId)
                    }
                )

                6 -> SimpleBiteSizedLearningScreen(
                    onOpenLessonDetail = { lessonId ->
                        viewModel.selectTab(AppTab.LESSONS)
                        viewModel.openLesson(lessonId)
                    }
                )

                else -> SettingsScreen(
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName,
                    onShowMessage = onShowMessage
                )
            }
        }
    }
}

private data class HubNavItem(
    val id: Int,
    val label: String,
    val icon: ImageVector,
    val tag: String
)

/**
 * Ultra-Graphical, Strictly Book-Organized Central Hub View (پیشخوان کتاب‌محور)
 * Zero clutter: concise visual tiles + expandable Official Textbook Shelves per subject.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EducationalCentralHubView(
    uiState: KonkoorUiState,
    onNavigateSection: (Int) -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onSelectSubject: (String) -> Unit
) {
    val themeController = LocalAppThemeController.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    // Track which subject book-shelf is expanded (clean, closed by default except the first or user-selected)
    var expandedSubjectShelfId by remember { mutableStateOf<String?>(null) }
    val expandedBookInfoMap = remember { mutableStateMapOf<String, Boolean>() }
    var gradeFilter by remember { mutableIntStateOf(0) } // 0: همه پایه‌ها، 10: دهم، 11: یازدهم، 12: دوازدهم، 13: فرهنگیان

    val allOfficialBooks = remember { OfficialTextbookPageRegistry.books }
    val totalOfficialPages = remember { OfficialTextbookPageRegistry.totalCurriculumPages }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .jellyBounce()
            .testTag("educational_central_hub_view"),
        contentPadding = PaddingValues(start = 14.dp, top = 6.dp, end = 14.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Ultra-Graphical Hero Studio Card
        item(key = "hub_hero_overview") {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                border = BorderStroke(1.2.dp, Color(0xFF38BDF8).copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_more_settings_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.38f,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(22.dp))
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF0F172A).copy(alpha = 0.92f),
                                        Color(0xFF1E1B4B).copy(alpha = 0.84f),
                                        Color(0xFF0F172A).copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = Color(0xFF38BDF8).copy(alpha = 0.14f),
                            radius = size.minDimension * 0.48f,
                            center = Offset(size.width * 0.12f, size.height * 0.25f),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                            radius = size.minDimension * 0.32f,
                            center = Offset(size.width * 0.88f, size.height * 0.8f)
                        )
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                com.aistudio.konkoorensani.fhkzqp.ui.theme.BespokeMoreBookshelfSvg(
                                    modifier = Modifier.size(52.dp)
                                )
                                Column {
                                    Text(
                                        text = "پیشخوان منظم کتاب‌ها و ابزارها",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = BidiFormatter.applyPreferredDigits(
                                            "۱۴ درس کنکور و نهایی • ${allOfficialBooks.size} کتاب رسمی ($totalOfficialPages صفحه)"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFBAE6FD)
                                    )
                                }
                            }

                            // Instant Dark/Light Theme Switcher
                            val isCurrentlyDark = themeController.themeMode == com.aistudio.konkoorensani.fhkzqp.ui.theme.AppThemeMode.DARK ||
                                (themeController.themeMode == com.aistudio.konkoorensani.fhkzqp.ui.theme.AppThemeMode.SYSTEM && isSystemInDarkTheme())
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { themeController.cycleThemeMode() }
                                    .testTag("hub_theme_toggle_btn")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(9.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isCurrentlyDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "تغییر حالت شب/روز",
                                        tint = Color(0xFFFDE047),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // 4 Graphical Status Badges
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HubMiniStatusPill(
                                icon = Icons.Default.MenuBook,
                                label = "${allOfficialBooks.size} کتاب رسمی",
                                accentColor = Color(0xFF38BDF8),
                                modifier = Modifier.weight(1f)
                            )
                            HubMiniStatusPill(
                                icon = Icons.Default.Science,
                                label = "۸ کارگاه عملی",
                                accentColor = Color(0xFF34D399),
                                modifier = Modifier.weight(1f)
                            )
                            HubMiniStatusPill(
                                icon = Icons.Default.Map,
                                label = "نقشه راه",
                                accentColor = Color(0xFFFBBF24),
                                modifier = Modifier.weight(1f)
                            )
                            HubMiniStatusPill(
                                icon = Icons.Default.School,
                                label = "مشاوره",
                                accentColor = Color(0xFFC084FC),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 2. Clean 5-Section Graphical Quick-Access Cards (with `!` toggle for details so zero clutter!)
        item(key = "hub_card_interactive_labs") {
            OrganizedHubServiceCard(
                categoryNumber = "۱",
                title = "کارگاه‌های عملی و ابزارهای محاسباتی",
                badgeText = "۸ کارگاه تعاملی",
                badgeColor = Color(0xFF10B981),
                description = "تخمین تراز فرهنگیان، عروض سماعی، صرف ۱۴ صیغه عربی، حل معادله ریاضی، مربع منطق و فرمول‌های اقتصاد.",
                icon = Icons.Default.Science,
                buttonText = "ورود به کارگاه‌ها",
                onClick = { onNavigateSection(1) },
                quickPills = listOf(
                    "⚡ تخمین تراز فرهنگیان",
                    "🎵 عروض سماعی",
                    "📖 صرف عربی",
                    "📐 حل معادلات ریاضی",
                    "⚖️ مربع منطق",
                    "📊 فرمول‌های اقتصاد"
                )
            )
        }

        item(key = "hub_card_roadmap_diagnostics") {
            val completedRoadmapSteps = uiState.completedRoadmapSteps.size
            OrganizedHubServiceCard(
                categoryNumber = "۲",
                title = "نقشه راه و کلینیک عیب‌یابی درصدها",
                badgeText = "$completedRoadmapSteps گام تکمیل‌شده",
                badgeColor = Color(0xFFF59E0B),
                description = "مسیر گام‌به‌گام از صفر تا قبولی فرهنگیان به همراه کلینیک درمان درجا زدن درصدها.",
                icon = Icons.Default.Map,
                buttonText = "مشاهده نقشه راه",
                onClick = { onNavigateSection(2) },
                quickPills = listOf(
                    "فاز صفر: پیش‌نیازها",
                    "فاز پایه دهم و یازدهم",
                    "فاز فرهنگیان و نهایی",
                    "کلینیک عیب‌یابی درصدها"
                )
            )
        }

        item(key = "hub_card_counseling_mentorship") {
            OrganizedHubServiceCard(
                categoryNumber = "۳",
                title = "مرکز مشاوره یکپارچه و برنامه‌ریزی تخصصی",
                badgeText = "۶ پوشه منظم مشاوره",
                badgeColor = Color(0xFF8B5CF6),
                description = "تجمیع کامل تمامی مباحث مشاوره: تکنیک‌های یادگیری، برنامه‌ریزی اختصاصی شاغلین و سربازمعلم‌ها، روش‌های تست‌زنی، مدیریت استرس و تجربیات رتبه‌برترها همگی یکجا در ۶ پوشه مرتب و بدون شلوغی.",
                icon = Icons.Default.School,
                buttonText = "ورود به مرکز مشاوره",
                onClick = { onNavigateSection(3) },
                quickPills = listOf(
                    "💡 تکنیک فاینمن و کرنل",
                    "📅 برنامه شاغلین و سربازمعلم‌ها",
                    "🎯 مدیریت آزمون ضربدر-منها",
                    "🧘 کنترل استرس آزمون",
                    "🏆 تجربیات رتبه‌برترها",
                    "📚 راهنمای منابع کنکور"
                )
            )
        }

        item(key = "hub_card_textbook_library") {
            OrganizedHubServiceCard(
                categoryNumber = "۴",
                title = "کتابخانه رسمی آموزش و پرورش (PDF و فصول)",
                badgeText = "${allOfficialBooks.size} کتاب کنکور و نهایی",
                badgeColor = Color(0xFF3B82F6),
                description = "دسترسی یکجا به تمام کتب رسمی پایه دهم، یازدهم و دوازدهم انسانی و منابع فرهنگیان (بدون دروس حذف‌شده).",
                icon = Icons.Default.MenuBook,
                buttonText = "باز کردن کتابخانه",
                onClick = { onNavigateSection(4) },
                quickPills = listOf(
                    "کتب دهم انسانی",
                    "کتب یازدهم انسانی",
                    "کتب دوازدهم و نهایی",
                    "منابع آزمون فرهنگیان"
                )
            )
        }

        item(key = "hub_card_simple_bite_sized") {
            OrganizedHubServiceCard(
                categoryNumber = "۵",
                title = "یادگیری ساده (تکه‌های کوچک روزانه)",
                badgeText = "بسیار ساده و گلوله‌ای",
                badgeColor = Color(0xFFEC4899),
                description = "مباحث سنگین کنکور را به تکه‌های کوچک روزانه با توضیح بسیار ساده، گلوله‌ای و بدون اصطلاحات گیج‌کننده تبدیل کرده‌ایم.",
                icon = Icons.Default.Lightbulb,
                buttonText = "شروع یادگیری ساده",
                onClick = { onNavigateSection(6) },
                quickPills = listOf(
                    "💡 مفاهیم پایه اول تا کنکور",
                    "📝 لیست نکات گلوله‌ای",
                    "🎯 مثال‌های ملموس روزمره",
                    "⚡ بدون فرمول‌های گیج‌کننده"
                )
            )
        }

        item(key = "hub_card_app_settings") {
            OrganizedHubServiceCard(
                categoryNumber = "۵",
                title = "تنظیمات گرافیکی، فونت و شخصی‌سازی",
                badgeText = "شخصی‌سازی کامل",
                badgeColor = primaryColor,
                description = "تنظیم پالت رنگی، فونت فارسی اسپاتیفای، اندازه قلم، حالت شب و پشتیبان‌گیری ابری.",
                icon = Icons.Default.Settings,
                buttonText = "تنظیمات برنامه",
                onClick = { onNavigateSection(5) },
                quickPills = listOf(
                    "فونت فارسی اسپاتیفای",
                    "پالت‌های رنگی استاندارد",
                    "اندازه قلم و فاصله خطوط",
                    "پشتیبان‌گیری ابری"
                )
            )
        }

        // 3. قفسه منظم کتاب‌به‌کتاب (Official Textbooks Organized by Book & Subject)
        item(key = "hub_bookshelf_header") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = primaryColor.copy(alpha = 0.14f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AutoStories,
                                        contentDescription = null,
                                        tint = primaryColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "دسته‌بندی منظم بر اساس کتاب درسی",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textColor
                                )
                                Text(
                                    text = BidiFormatter.applyPreferredDigits(
                                        "فقط دروس رسمی کنکور و امتحان نهایی (${allOfficialBooks.size} کتاب • $totalOfficialPages صفحه)"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = mutedColor
                                )
                            }
                        }
                    }

                    // Clean Grade Filter Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            0 to "همه کتاب‌ها (${allOfficialBooks.size})",
                            10 to "پایه دهم",
                            11 to "پایه یازدهم",
                            12 to "دوازدهم و نهایی",
                            13 to "ویژه فرهنگیان"
                        ).forEach { (gradeCode, label) ->
                            val selected = gradeFilter == gradeCode
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) primaryColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, if (selected) primaryColor else borderColor),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { gradeFilter = gradeCode }
                            ) {
                                Text(
                                    text = BidiFormatter.applyPreferredDigits(label),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else textColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Render each Subject Folder with its Official Textbooks cleanly inside
        items(SubjectCatalog.subjects, key = { "more_shelf_${it.id}" }) { subject ->
            val subjectBooks = remember(subject.id, gradeFilter) {
                OfficialTextbookPageRegistry.getBooksForSubject(subject.id).filter { book ->
                    gradeFilter == 0 || book.gradeLevel == gradeFilter
                }
            }
            if (subjectBooks.isNotEmpty()) {
                val palette = SubjectDesignSystem.paletteFor(subject.id)
                val isShelfExpanded = expandedSubjectShelfId == subject.id
                val totalSubjectPages = subjectBooks.sumOf { it.totalPages }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor),
                    border = BorderStroke(
                        if (isShelfExpanded) 1.5.dp else 1.dp,
                        if (isShelfExpanded) palette.primary else borderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("more_book_folder_${subject.id}")
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        SubjectBespokeCanvasPattern(
                            subjectId = subject.id,
                            primaryColor = palette.primary,
                            secondaryColor = palette.secondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                        )
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Folder Header Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedSubjectShelfId = if (isShelfExpanded) null else subject.id
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    BespokeSubjectEmblemIcon(
                                        subjectId = subject.id,
                                        primaryColor = palette.primary,
                                        secondaryColor = palette.secondary,
                                        iconSize = 42.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = BidiFormatter.applyPreferredDigits(subject.shortTitle),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = textColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = BidiFormatter.applyPreferredDigits(
                                                "${subjectBooks.size} کتاب رسمی • $totalSubjectPages صفحه • ${subject.weightTag}"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.primary,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = palette.primary.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.3f))
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = BidiFormatter.applyPreferredDigits("${subjectBooks.size} کتاب"),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.primary
                                        )
                                        Icon(
                                            imageVector = if (isShelfExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null,
                                            tint = palette.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            // Expandable Individual Books List
                            AnimatedVisibility(
                                visible = isShelfExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HorizontalDivider(color = borderColor.copy(alpha = 0.5f))
                                    subjectBooks.forEach { book ->
                                        val isInfoShown = expandedBookInfoMap[book.bookId] == true
                                        OrganizedTextbookItemCard(
                                            book = book,
                                            accentColor = palette.primary,
                                            secondaryColor = palette.secondary,
                                            isInfoShown = isInfoShown,
                                            onToggleInfo = {
                                                expandedBookInfoMap[book.bookId] = !isInfoShown
                                            },
                                            onOpenSubjectLessons = {
                                                onSelectSubject(subject.id)
                                            },
                                            onOpenLabs = { onNavigateSection(1) },
                                            onOpenLibrary = { onNavigateSection(4) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrganizedTextbookItemCard(
    book: OfficialTextbookPageSpec,
    accentColor: Color,
    secondaryColor: Color,
    isInfoShown: Boolean,
    onToggleInfo: () -> Unit,
    onOpenSubjectLessons: () -> Unit,
    onOpenLabs: () -> Unit,
    onOpenLibrary: () -> Unit
) {
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("more_book_card_${book.bookId}")
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    BespokeTextbookCoverBadge(
                        subjectId = book.subjectId,
                        gradeLabel = when (book.gradeLevel) {
                            10 -> "دهم"
                            11 -> "یازدهم"
                            12 -> "دوازدهم"
                            else -> "فرهنگیان"
                        },
                        primaryColor = accentColor,
                        secondaryColor = secondaryColor,
                        width = 40.dp,
                        height = 52.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BidiFormatter.applyPreferredDigits(book.bookTitle),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = BidiFormatter.applyPreferredDigits(
                                "${book.totalPages} صفحه رسمی • ${book.chaptersCount} فصل/درس"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor
                        )
                    }
                }

                // `!` Info Toggle Button to avoid cluttering the book card
                Surface(
                    shape = CircleShape,
                    color = if (isInfoShown) accentColor else accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable { onToggleInfo() }
                        .testTag("more_book_info_${book.bookId}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "!",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isInfoShown) Color.White else accentColor
                        )
                    }
                }
            }

            // Extra Metadata revealed ONLY when `!` is clicked
            AnimatedVisibility(
                visible = isInfoShown,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accentColor.copy(alpha = 0.08f),
                    border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(9.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val examTypeLabel = when {
                            book.isInKonkoor && book.isInNahaee -> "منبع رسمی کنکور سراسری + امتحان نهایی"
                            book.isInKonkoor -> "منبع رسمی کنکور سراسری و فرهنگیان"
                            else -> "منبع رسمی امتحان نهایی (تاثیر مستقیم در سوابق تحصیلی)"
                        }
                        Text(
                            text = BidiFormatter.applyPreferredDigits("📌 جایگاه آزمون: $examTypeLabel"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(
                            text = BidiFormatter.applyPreferredDigits(
                                "⏱️ سرعت استاندارد مطالعه هوشمند: ${book.standardPagesPerHour} صفحه در ساعت • ضریب اهمیت: ${book.examWeightCoefficient}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = mutedColor
                        )
                    }
                }
            }

            // 3 Clean 1-Tap Book Action Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenSubjectLessons() }
                ) {
                    Text(
                        text = "📖 درسنامه‌های کتاب",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenLibrary() }
                ) {
                    Text(
                        text = "📚 شناسنامه و PDF",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = textColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenLabs() }
                ) {
                    Text(
                        text = "🧪 کارگاه عملی",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = textColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HubMiniStatusPill(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = accentColor.copy(alpha = 0.15f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = BidiFormatter.applyPreferredDigits(label),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Clean, zero-clutter Graphical Hub card for each category.
 * Long descriptions and pills are hidden behind the `!` button by default so the screen stays super clean!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrganizedHubServiceCard(
    categoryNumber: String,
    title: String,
    badgeText: String,
    badgeColor: Color,
    description: String,
    icon: ImageVector,
    buttonText: String,
    onClick: () -> Unit,
    quickPills: List<String>
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    var showDetails by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.32f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = badgeColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = badgeColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = BidiFormatter.applyPreferredDigits("بخش $categoryNumber • $badgeText"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // `!` button to toggle description & pills without cluttering the hub
                    Surface(
                        shape = CircleShape,
                        color = if (showDetails) badgeColor else badgeColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable { showDetails = !showDetails }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "!",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (showDetails) Color.White else badgeColor
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = badgeColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onClick() }
                    ) {
                        Text(
                            text = buttonText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Expandable details & quick pills only when `!` is tapped
            AnimatedVisibility(
                visible = showDetails,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = borderColor.copy(alpha = 0.5f))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedColor,
                        lineHeight = 20.sp
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        quickPills.forEach { pill ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = badgeColor.copy(alpha = 0.08f),
                                border = BorderStroke(0.6.dp, badgeColor.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = BidiFormatter.applyPreferredDigits(pill),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = textColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
