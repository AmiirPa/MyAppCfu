package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppTab
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.components.BidiFormatter
import com.example.ui.theme.LocalAppThemeController

/**
 * Clean, delightfully organized Hub and Section Controller for the "More" (بیشتر) tab.
 * Eliminates visual chaos and confusing nested layouts by providing a crystal-clear
 * Central Educational Hub (پیشخوان) with direct, one-tap navigation to all sub-tools,
 * clear back handlers, and no frustrating popups or multi-level mode selectors.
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
    // 0: پیشخوان (Hub Overview), 1: کارگاه‌ها (Labs), 2: نقشه راه (Roadmap),
    // 3: مشاوره (Counseling), 4: کتابخانه (Library), 5: تنظیمات (Settings)
    var activeSection by remember(initialSubSection) { mutableIntStateOf(initialSubSection) }
    val themeController = LocalAppThemeController.current

    // System BackHandler: When in a sub-section, pressing back cleanly returns to the Hub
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
            HubNavItem(4, themeController.tr("کتابخانه", "Library"), Icons.Default.MenuBook, "more_tab_library")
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
                    onNavigateTab = { viewModel.selectTab(it) }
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

                4 -> com.example.ui.components.LibraryAndResourcesCatalogView(
                    allLessons = uiState.allLessons,
                    onOpenLesson = { lessonId ->
                        viewModel.selectTab(AppTab.LESSONS)
                        viewModel.openLesson(lessonId)
                    }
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
 * The Central Tranquil Hub View (پیشخوان جامع)
 * Neatly groups all features into 5 distinct, high-contrast, informative cards.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EducationalCentralHubView(
    uiState: KonkoorUiState,
    onNavigateSection: (Int) -> Unit,
    onNavigateTab: (AppTab) -> Unit
) {
    val themeController = LocalAppThemeController.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val textColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("educational_central_hub_view"),
        contentPadding = PaddingValues(start = 14.dp, top = 6.dp, end = 14.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Card: Overview & Quick Theme Toggle
        item(key = "hub_hero_overview") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = primaryColor.copy(alpha = 0.12f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Dashboard,
                                        contentDescription = null,
                                        tint = primaryColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "پیشخوان ابزارها و خدمات کنکور",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                Text(
                                    text = "مجموعه امکانات مکمل برای موفقیت در کنکور و فرهنگیان",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = mutedColor
                                )
                            }
                        }

                        // Instant Dark/Light Theme Switcher for user comfort
                        val isCurrentlyDark = themeController.themeMode == com.example.ui.theme.AppThemeMode.DARK ||
                            (themeController.themeMode == com.example.ui.theme.AppThemeMode.SYSTEM && isSystemInDarkTheme())
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    themeController.cycleThemeMode()
                                }
                                .testTag("hub_theme_toggle_btn")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCurrentlyDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "تغییر حالت شب/روز",
                                    tint = primaryColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = borderColor.copy(alpha = 0.5f))

                    // Quick Stats & Badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HubMiniStatusPill(
                            icon = Icons.Default.Science,
                            label = "۸ کارگاه تخصصی",
                            accentColor = Color(0xFF10B981)
                        )
                        HubMiniStatusPill(
                            icon = Icons.Default.School,
                            label = "۶ پوشه مشاوره",
                            accentColor = Color(0xFF8B5CF6)
                        )
                        HubMiniStatusPill(
                            icon = Icons.Default.Map,
                            label = "نقشه راه مرحله‌ای",
                            accentColor = Color(0xFFF59E0B)
                        )
                        HubMiniStatusPill(
                            icon = Icons.Default.MenuBook,
                            label = "کتابخانه رسمی",
                            accentColor = Color(0xFF3B82F6)
                        )
                    }
                }
            }
        }

        // Card 1: 🛠️ کارگاه‌های عملی و تحلیلی (Interactive Labs)
        item(key = "hub_card_interactive_labs") {
            OrganizedHubServiceCard(
                categoryNumber = "۱",
                title = "کارگاه‌های عملی و ابزارهای مهارتی",
                badgeText = "۸ کارگاه هوشمند",
                badgeColor = Color(0xFF10B981),
                description = "ابزارهای محاسباتی، حل معادله ریاضی، تقطیع عروض سماعی، صرف عربی، منطق، اقتصاد و تخمین تراز فرهنگیان.",
                icon = Icons.Default.Science,
                buttonText = "ورود به کارگاه‌های آموزشی ←",
                onClick = { onNavigateSection(1) },
                quickPills = listOf(
                    "⚡ تخمین تراز فرهنگیان",
                    "🎵 عروض و قافیه سماعی",
                    "📖 صرف ۱۴ صیغه عربی",
                    "📐 حل معادلات ریاضی",
                    "⚖️ مربع تقابل منطق",
                    "📊 فرمول‌های اقتصاد",
                    "🌳 نمودارهای درختی",
                    "🚨 اورژانس درصدها"
                )
            )
        }

        // Card 2: 🗺️ نقشه راه و عیب‌یابی درصدها (Master Roadmap)
        item(key = "hub_card_roadmap_diagnostics") {
            val completedRoadmapSteps = uiState.completedRoadmapSteps.size
            OrganizedHubServiceCard(
                categoryNumber = "۲",
                title = "مسیر جامع، نقشه راه و کلینیک عیب‌یابی",
                badgeText = "صفر تا قبولی فرهنگیان",
                badgeColor = Color(0xFFF59E0B),
                description = "مسیر گام‌به‌گام مطالعاتی از زیر صفر تا رتبه‌برتری به همراه کلینیک درمان ریشه‌ای درجا زدن درصدها و کمبود پیش‌نیازها.",
                icon = Icons.Default.Map,
                buttonText = "مشاهده نقشه راه و عیب‌یابی ←",
                onClick = { onNavigateSection(2) },
                quickPills = listOf(
                    "گام‌های تکمیل‌شده: $completedRoadmapSteps گام",
                    "فاز صفر: پیش‌نیازهای پایه‌ای",
                    "فاز فرهنگیان: هوش و مهارت معلمی",
                    "کلینیک عیب‌یابی درصدها"
                )
            )
        }

        // Card 3: 💡 مشاوره تخصصی و متدهای رتبه‌برترها (Counseling)
        item(key = "hub_card_counseling_mentorship") {
            OrganizedHubServiceCard(
                categoryNumber = "۳",
                title = "مشاوره تخصصی و متدهای مطالعه رتبه‌های برتر",
                badgeText = "۶ پوشه طلایی",
                badgeColor = Color(0xFF8B5CF6),
                description = "استراتژی‌های اثبات‌شده یادگیری، خلاصه‌نویسی کرنل، برنامه ویژه شاغلین و سربازمعلم‌ها، تکنیک ضربدر-منها و منابع.",
                icon = Icons.Default.School,
                buttonText = "مطالعه مقالات مشاوره ←",
                onClick = { onNavigateSection(3) },
                quickPills = listOf(
                    "تکنیک فاینمن و خلاصه‌نویسی",
                    "برنامه شاغلین و سربازمعلم‌ها",
                    "تکنیک ضربدر-منها در آزمون",
                    "کنترل استرس و شب کنکور",
                    "تجربیات رتبه‌های تک‌رقمی",
                    "راهنمای طلایی منابع"
                )
            )
        }

        // Card 4: 📚 کتابخانه جامع و کتب درسی رسمی (Library)
        item(key = "hub_card_textbook_library") {
            OrganizedHubServiceCard(
                categoryNumber = "۴",
                title = "کتابخانه و کتب درسی آموزش و پرورش",
                badgeText = "نسخه رسمی آموزش و پرورش",
                badgeColor = Color(0xFF3B82F6),
                description = "دسترسی مستقیم و منظم به کتب درسی پایه‌های دهم، یازدهم و دوازدهم علوم انسانی و منابع آزمون فرهنگیان.",
                icon = Icons.Default.MenuBook,
                buttonText = "مشاهده کتب و سرفصل‌ها ←",
                onClick = { onNavigateSection(4) },
                quickPills = listOf(
                    "کتب دهم انسانی",
                    "کتب یازدهم انسانی",
                    "کتب دوازدهم نهایی",
                    "مهارت معلمی استاد قرائتی",
                    "تعلیم و تربیت اسلامی"
                )
            )
        }

        // Card 5: ⚙️ تنظیمات و سفارشی‌سازی (Settings)
        item(key = "hub_card_app_settings") {
            OrganizedHubServiceCard(
                categoryNumber = "۵",
                title = "تنظیمات، شخصی‌سازی و همگام‌سازی",
                badgeText = "شخصی‌سازی کامل",
                badgeColor = primaryColor,
                description = "تنظیم تم رنگی، اندازه فونت فارسی، پشتیبان‌گیری ابری و مشاهده مشخصات داوطلب.",
                icon = Icons.Default.Settings,
                buttonText = "ورود به تنظیمات برنامه ←",
                onClick = { onNavigateSection(5) },
                quickPills = listOf(
                    "تغییر اندازه قلم و فونت",
                    "تم تاریک و روشن",
                    "ذخیره ابری پیشرفت",
                    "پشتیبانی و نسخه برنامه"
                )
            )
        }
    }
}

@Composable
private fun HubMiniStatusPill(
    icon: ImageVector,
    label: String,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = accentColor.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = BidiFormatter.applyPreferredDigits(label),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Clean, structured Hub card for each category with badges, descriptions, quick chips, and action button.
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
    val primaryColor = MaterialTheme.colorScheme.primary

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Category Badge + Title + Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = badgeColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.3f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = badgeColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            lineHeight = 22.sp
                        )
                        Text(
                            text = "بخش $categoryNumber • $badgeText",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                    }
                }
            }

            // Description
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = mutedColor,
                lineHeight = 20.sp
            )

            // Flow of Quick Pills
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                quickPills.forEach { pill ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(0.5.dp, borderColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = BidiFormatter.applyPreferredDigits(pill),
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Action Button
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = primaryColor.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onClick() }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(vertical = 9.dp)
                ) {
                    Text(
                        text = buttonText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                }
            }
        }
    }
}
