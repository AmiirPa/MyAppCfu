package com.example.justplanner.ui.screens

import com.example.justplanner.ui.components.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.example.justplanner.ui.components.ExpressiveConnectedToggleGroup
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.justplanner.data.AppPreferencesState
import com.example.justplanner.data.AppPreferencesStore
import com.example.justplanner.data.HomeLayoutMode
import com.example.justplanner.data.MotivationDisplayStyle
import com.example.justplanner.data.MotivationFilterMode
import com.example.justplanner.data.MotivationLibrary
import com.example.justplanner.data.PlannerEngine
import com.example.justplanner.data.SoldierLocation
import com.example.justplanner.data.TextAlignPref
import com.example.justplanner.model.DailyStudyTask
import com.example.justplanner.model.UserProfile
import com.example.justplanner.util.AppFontChoice
import com.example.justplanner.util.FontRegistry
import com.example.justplanner.util.JalaliCalendar
import com.example.justplanner.util.PersianUtils
import kotlinx.coroutines.delay
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    profile: UserProfile?,
    todayTasks: List<DailyStudyTask>,
    allTasks: List<DailyStudyTask>,
    prefs: AppPreferencesState,
    prefsStore: AppPreferencesStore,
    metaVersion: Int,
    onChangeLocation: (SoldierLocation) -> Unit,
    onStartFromNow: () -> Unit,
    onAntiPanicRescue: () -> Unit,
    onPauseMinutes: (Int) -> Unit,
    onExtendTask: (String, Int) -> Unit,
    onSetTaskStatus: (String, String) -> Unit,
    onNextMotivation: () -> Unit,
    onChangeMotivationFilter: (MotivationFilterMode) -> Unit,
    onChangeMotivationStyle: (MotivationDisplayStyle) -> Unit,
    onChangeHomeLayout: (HomeLayoutMode) -> Unit,
    onToggleNastaliq: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenSubjects: (Int) -> Unit,
    onOpenCounseling: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenPractice: () -> Unit
) {
    val context = LocalContext.current
    var clockText by remember { mutableStateOf(PersianUtils.currentTimePersian()) }
    var showPauseDialog by remember { mutableStateOf(false) }
    var reportPeriodTab by remember { mutableIntStateOf(0) }

    // Low-battery gentle clock refresh every 20 seconds (zero CPU drain!)
    LaunchedEffect(Unit) {
        while (true) {
            clockText = PersianUtils.currentTimePersian()
            delay(20_000L)
        }
    }

    val todayJalali = remember { JalaliCalendar.today() }
    val tomorrowJalali = remember(todayJalali.dateKey) { JalaliCalendar.addDays(todayJalali.dateKey, 1) }
    val coverage = remember(metaVersion) { PlannerEngine.computeCoverageReport(prefsStore) }
    val accountability = remember(todayTasks, prefs.totalPausedMinutesToday, prefs.sleepHour, metaVersion) {
        PlannerEngine.evaluateAccountability(todayTasks, prefs, prefsStore)
    }
    val narrativeReport = remember(reportPeriodTab, allTasks, metaVersion) {
        PlannerEngine.buildNarrativeReport(reportPeriodTab, allTasks, prefsStore)
    }

    val studyTasks = remember(todayTasks) { todayTasks.filter { it.category != "rest" } }
    val activeTask = remember(studyTasks) {
        studyTasks.firstOrNull { !it.completed && it.studyStatus != "done" }
    }
    val completedCount = remember(studyTasks) {
        studyTasks.count { it.completed || it.studyStatus == "done" }
    }
    val todayPercent = remember(studyTasks, completedCount) {
        if (studyTasks.isEmpty()) 0 else ((completedCount * 100) / studyTasks.size).coerceIn(0, 100)
    }

    val motivationItem = remember(prefs.motivationFilter, prefs.motivationIndex) {
        MotivationLibrary.getItem(prefs.motivationFilter, prefs.motivationIndex)
    }
    val motivationFontFamily = remember(prefs.motivationFont, prefs.customFontPath) {
        FontRegistry.getComposeFontFamily(context, prefs.motivationFont, prefs.customFontPath)
    }
    val arabicFontFamily = remember(prefs.arabicFont, prefs.customFontPath) {
        FontRegistry.getComposeFontFamily(context, prefs.arabicFont, prefs.customFontPath)
    }
    val isArabicOrQuran = motivationItem.kind == com.example.justplanner.data.MotivationKind.QURAN || motivationItem.kind == com.example.justplanner.data.MotivationKind.HADITH
    val primaryTextFontFamily = if (isArabicOrQuran) arabicFontFamily else motivationFontFamily
    val isDark = com.example.justplanner.ui.theme.LocalIsDark.current
    val motivCardBg = if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh else Color(prefs.motivationCardBgHex)
    val motivTextColor = if (isDark) MaterialTheme.colorScheme.onSurface else Color(prefs.motivationTextColorHex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 0. TOP-OF-HOME Customizable Ayah / Hadith / Poetry (News Ticker | Linear | Graphic + Nastaliq!)
        item(key = "top_motivation") {
            val isNastaliq = prefs.motivationFont == AppFontChoice.NASTALIQ
            val align = when (prefs.motivationAlignment) {
                TextAlignPref.RIGHT -> TextAlign.Right
                TextAlignPref.CENTER -> TextAlign.Center
                TextAlignPref.LEFT -> TextAlign.Left
            }
            when (prefs.motivationDisplayStyle) {
                MotivationDisplayStyle.TICKER -> {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = motivationItem.kind.persianLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "${motivationItem.primaryText}   ✦   ${motivationItem.translationOrNote} (${motivationItem.source})   ✦   ",
                                    style = androidx.compose.ui.text.TextStyle(
                                        fontFamily = motivationFontFamily,
                                        fontSize = (if (isNastaliq) 17f else 14.5f).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    maxLines = 1,
                                    modifier = Modifier
                                        .weight(1f)
                                        .basicMarquee(iterations = Int.MAX_VALUE)
                                )
                                IconButton(
                                    onClick = onNextMotivation,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("next_motivation_btn")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "متن بعدی", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            MotivationQuickControlsRow(
                                currentStyle = prefs.motivationDisplayStyle,
                                isNastaliq = isNastaliq,
                                onSelectStyle = onChangeMotivationStyle,
                                onToggleNastaliq = onToggleNastaliq
                            )
                        }
                    }
                }

                MotivationDisplayStyle.LINEAR -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = motivCardBg,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${motivationItem.primaryText} — ${motivationItem.translationOrNote}",
                                    style = androidx.compose.ui.text.TextStyle(
                                        fontFamily = motivationFontFamily,
                                        fontSize = (if (isNastaliq) 16.5f else 14f).sp,
                                        lineHeight = (if (isNastaliq) 28f else 22f).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = motivTextColor
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onNextMotivation,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("next_motivation_btn")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "متن بعدی", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            MotivationQuickControlsRow(
                                currentStyle = prefs.motivationDisplayStyle,
                                isNastaliq = isNastaliq,
                                onSelectStyle = onChangeMotivationStyle,
                                onToggleNastaliq = onToggleNastaliq
                            )
                        }
                    }
                }

                MotivationDisplayStyle.GRAPHIC -> {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = motivCardBg),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${motivationItem.kind.persianLabel} • ${motivationItem.source}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onNextMotivation,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("next_motivation_btn")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "متن بعدی", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Text(
                                text = motivationItem.primaryText,
                                style = androidx.compose.ui.text.TextStyle(
                                    fontFamily = primaryTextFontFamily,
                                    fontSize = ((if (isNastaliq) 20f else 17f) * prefs.motivationFontScale).sp,
                                    lineHeight = ((if (isNastaliq) 36f else 29f) * prefs.motivationFontScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = motivTextColor,
                                    textAlign = align
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = motivationItem.translationOrNote,
                                style = androidx.compose.ui.text.TextStyle(
                                    fontFamily = motivationFontFamily,
                                    fontSize = 13.sp,
                                    lineHeight = 21.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = motivTextColor.copy(alpha = 0.85f),
                                    textAlign = align
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            MotivationQuickControlsRow(
                                currentStyle = prefs.motivationDisplayStyle,
                                isNastaliq = isNastaliq,
                                onSelectStyle = onChangeMotivationStyle,
                                onToggleNastaliq = onToggleNastaliq
                            )
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(MotivationFilterMode.entries, key = { it.key }) { filter ->
                                    FilterChip(
                                        selected = prefs.motivationFilter == filter,
                                        onClick = { onChangeMotivationFilter(filter) },
                                        label = { Text(filter.label, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1. Clean Top Header: Full Date + Live Clock + Connected Expressive Groups
        item(key = "header_card") {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.jp_ic_vec_soldier_teacher),
                                contentDescription = "سرباز معلم فرهنگیان",
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = todayJalali.formattedFull,
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "سطح فعلی: ${prefs.studentLevel.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = clockText,
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                maxLines = 1
                            )
                        }
                    }

                    // Soldier-Teacher Connected Expressive Location Switch
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "موقعیت الان من (کتاب‌ها و زمان شام خودکار تنظیم می‌شود):",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ExpressiveConnectedToggleGroup(
                            items = SoldierLocation.entries,
                            selectedIndex = SoldierLocation.entries.indexOf(prefs.currentLocation).coerceAtLeast(0),
                            onSelect = { _, loc -> onChangeLocation(loc) },
                            labelProvider = { it.shortLabel },
                            minItemWidth = 100.dp,
                            testTagProvider = { "loc_${it.key}" }
                        )
                    }

                    // Home Layout Mode Connected Expressive Switcher
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "چیدمان صفحه اصلی (اگر دیدن درس‌های زیاد استرس می‌دهد «آرام» را بزن):",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ExpressiveConnectedToggleGroup(
                            items = HomeLayoutMode.entries,
                            selectedIndex = HomeLayoutMode.entries.indexOf(prefs.homeLayoutMode).coerceAtLeast(0),
                            onSelect = { _, mode -> onChangeHomeLayout(mode) },
                            labelProvider = { it.label },
                            minItemWidth = 92.dp,
                            testTagProvider = { "home_mode_${it.key}" }
                        )
                    }
                }
            }
        }

        // 2. Tomorrow Holiday Alert Banner (Only shown if tomorrow is holiday / Thursday)
        if (tomorrowJalali.isHoliday || tomorrowJalali.dayOfWeekPersian == "پنجشنبه") {
            item(key = "holiday_notice") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "یادآور هوشمند: فردا ${tomorrowJalali.dayOfWeekPersian} (${tomorrowJalali.holidayName ?: "روز آزاد در خانه"}) است — فرصت طلایی مرور هفتگی و جبران عقب‌ماندگی‌ها!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // 3. ONE Calm Expressive Hero Card: Current Active / Selected Lesson
        item(key = "hero_active_lesson") {
            var splitMenuExpanded by remember { mutableStateOf(false) }
            var selectedTaskId by remember { mutableStateOf<String?>(null) }
            val currentFocusedTask = remember(selectedTaskId, studyTasks, activeTask) {
                studyTasks.firstOrNull { it.id == selectedTaskId } ?: activeTask ?: studyTasks.firstOrNull()
            }

            Card(
                shape = MaterialTheme.shapes.extraLarge,
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.tertiary
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (currentFocusedTask != null && (currentFocusedTask.completed || currentFocusedTask.studyStatus == "done")) {
                                    "این پارت ثبت شده (امکان اصلاح و تغییر)"
                                } else if (currentFocusedTask != null) {
                                    "پارت پیشِ رو (الان روی این تمرکز کن)"
                                } else {
                                    "همه پارت‌های امروز کامل شد!"
                                },
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = Color.White.copy(alpha = 0.94f),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "${PersianUtils.toPersianDigits(completedCount)} از ${PersianUtils.toPersianDigits(studyTasks.size)} پارت",
                                    style = MaterialTheme.typography.labelMediumEmphasized,
                                    color = Color.White,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Task selector chips row so user can switch to any task (even completed ones!) and edit its status!
                        if (studyTasks.size > 1) {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(studyTasks, key = { it.id }) { task ->
                                    val isSelected = (currentFocusedTask?.id == task.id)
                                    val statusIcon = when (task.studyStatus) {
                                        "done" -> "کامل ✓"
                                        "partial" -> "ناقص ◐"
                                        else -> "نخواندم"
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.22f),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { selectedTaskId = task.id }
                                    ) {
                                        Text(
                                            text = "${PersianUtils.toPersianDigits(task.timeSlot)} ($statusIcon)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (currentFocusedTask != null) {
                            Text(
                                text = PersianUtils.toPersianDigits(currentFocusedTask.title),
                                style = MaterialTheme.typography.titleLargeEmphasized,
                                color = Color.White
                            )
                            Text(
                                text = buildString {
                                    append("ساعت ${PersianUtils.toPersianDigits(currentFocusedTask.timeSlot)}")
                                    append(" • ${PersianUtils.toPersianDigits(currentFocusedTask.durationMinutes)} دقیقه")
                                    if (currentFocusedTask.testsTarget > 0) {
                                        append(" • ${PersianUtils.toPersianDigits(currentFocusedTask.testsTarget)} تست + ${PersianUtils.toPersianDigits(currentFocusedTask.analysisMinutes)}د تحلیل")
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )

                            // Expressive Wavy Elapsed / Remaining % progress bar
                            val timeRange = PersianUtils.parseTimeSlotRangeMinutes(currentFocusedTask.timeSlot)
                            val nowMin = PersianUtils.currentMinutesOfDay()
                            val elapsedFraction = if (timeRange != null && timeRange.second > timeRange.first) {
                                ((nowMin - timeRange.first).toFloat() / (timeRange.second - timeRange.first)).coerceIn(0f, 1f)
                            } else 0f
                            val elapsedPct = (elapsedFraction * 100).toInt()
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                JpProgressBar(
                                    progress = { elapsedFraction.coerceAtLeast(0.02f) },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = Color(0xFFFDE047),
                                    trackColor = Color.White.copy(alpha = 0.25f)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "گذشته: ${PersianUtils.toPersianDigits(elapsedPct)}٪",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.9f),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "مانده: ${PersianUtils.toPersianDigits(100 - elapsedPct)}٪",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.9f),
                                        maxLines = 1
                                    )
                                }
                            }

                            // 3 Morphing Direct Status Buttons: کامل خواندم | ناقص خواندم | نخواندم
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val isDone = currentFocusedTask.studyStatus == "done"
                                val isPartial = currentFocusedTask.studyStatus == "partial"
                                val isNotRead = currentFocusedTask.studyStatus == "not_read"

                                Button(
                                    onClick = { onSetTaskStatus(currentFocusedTask.id, "done") },
                                    shape = JpTokens.ButtonShape,
                                    border = if (isDone) BorderStroke(2.5.dp, Color.White) else null,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(prefs.doneColorHex),
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 96.dp, minHeight = 48.dp)
                                        .testTag("hero_done_btn")
                                ) {
                                    Text(
                                        text = if (isDone) "کامل خواندم ✓" else "کامل خواندم",
                                        maxLines = 2,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelMediumEmphasized
                                    )
                                }
                                Button(
                                    onClick = { onSetTaskStatus(currentFocusedTask.id, "partial") },
                                    shape = JpTokens.ButtonShape,
                                    border = if (isPartial) BorderStroke(2.5.dp, Color.White) else null,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(prefs.partialColorHex),
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 96.dp, minHeight = 48.dp)
                                        .testTag("hero_partial_btn")
                                ) {
                                    Text(
                                        text = if (isPartial) "ناقص خواندم ◐" else "ناقص خواندم",
                                        maxLines = 2,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelMediumEmphasized
                                    )
                                }
                                Button(
                                    onClick = { onSetTaskStatus(currentFocusedTask.id, "not_read") },
                                    shape = JpTokens.ButtonShape,
                                    border = if (isNotRead) BorderStroke(2.5.dp, Color.White) else null,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(prefs.notReadColorHex),
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 96.dp, minHeight = 48.dp)
                                        .testTag("hero_not_read_btn")
                                ) {
                                    Text(
                                        text = if (isNotRead) "نخواندم ✕" else "نخواندم",
                                        maxLines = 2,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelMediumEmphasized
                                    )
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { onExtendTask(currentFocusedTask.id, 15) },
                                    shape = JpTokens.ButtonShape,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = Color.White.copy(alpha = 0.22f),
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 120.dp, minHeight = 48.dp)
                                ) {
                                    Text(
                                        text = "ادامه درس (+۱۵د)",
                                        maxLines = 2,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { showPauseDialog = true },
                                    shape = JpTokens.ButtonShape,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = Color.White.copy(alpha = 0.22f),
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minWidth = 120.dp, minHeight = 48.dp)
                                        .testTag("hero_pause_btn")
                                ) {
                                    Icon(Icons.Filled.PauseCircle, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "توقف برنامه",
                                        maxLines = 2,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "همه پارت‌های امروز را ثبت کرده‌ای! بقیه‌ی امروز برای استراحت است.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                        }

                        // Split action (custom JpSplitButton): re-plan from now + quick actions menu
                        Box(modifier = Modifier.fillMaxWidth()) {
                            JpSplitButton(
                                onClick = onStartFromNow,
                                menuExpanded = splitMenuExpanded,
                                onMenuExpandedChange = { splitMenuExpanded = it },
                                modifier = Modifier.fillMaxWidth(),
                                leadingModifier = Modifier.testTag("start_from_now_btn"),
                                containerColor = Color.White.copy(alpha = 0.22f),
                                trailingContainerColor = Color.White.copy(alpha = 0.26f),
                                contentColor = Color.White,
                                menuContentDescription = "گزینه‌های سریع برنامه"
                            ) {
                                Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "چینش دوباره از همین الان ($clockText)",
                                    maxLines = 2,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelMediumEmphasized
                                )
                            }
                            DropdownMenu(
                                expanded = splitMenuExpanded,
                                onDismissRequest = { splitMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("چینش از همین الان ($clockText)") },
                                    onClick = {
                                        splitMenuExpanded = false
                                        onStartFromNow()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("حالت نجات اضطراب (فقط ۲ پارت سبک)") },
                                    onClick = {
                                        splitMenuExpanded = false
                                        onAntiPanicRescue()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("توقف موقت برنامه") },
                                    onClick = {
                                        splitMenuExpanded = false
                                        showPauseDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Clean 3-Metric Strip (hidden in CALM_SINGLE mode to prevent overwhelm)
        if (prefs.homeLayoutMode != HomeLayoutMode.CALM_SINGLE) {
            item(key = "metrics_strip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        value = "${PersianUtils.toPersianDigits(todayPercent)}٪",
                        label = "انجام امروز",
                        tint = Color(prefs.doneColorHex),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    MetricTile(
                        value = "${PersianUtils.toPersianDigits(coverage.daysToNahayi)} روز",
                        label = "تا نهایی خرداد",
                        tint = Color(0xFFEA580C),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    MetricTile(
                        value = "${PersianUtils.toPersianDigits(coverage.daysToKonkoor)} روز",
                        label = "تا کنکور ۱۴۰۶",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }

        // 4.5 Dedicated Today Tasks Status Editor (کامل خواندم / ناقص / نخواندم)
        if (studyTasks.isNotEmpty()) {
            item(key = "today_task_status_manager") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "اصلاح و ثبت وضعیت پارت‌های امروز",
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "تغییر بین خواندم و نخواندم",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = "اگر پارتی را اشتباهاً زدی «خواندم» یا می‌خواهی به «نخواندم» برگردانی، در هر زمان وضعیت آن را تغییر بده:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        studyTasks.forEach { task ->
                            val isDone = task.studyStatus == "done" || task.completed
                            val isPartial = task.studyStatus == "partial"
                            val isNotRead = !isDone && !isPartial

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isDone -> Color(prefs.doneColorHex).copy(alpha = 0.6f)
                                        isPartial -> Color(prefs.partialColorHex).copy(alpha = 0.6f)
                                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = PersianUtils.toPersianDigits(task.title),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "ساعت ${PersianUtils.toPersianDigits(task.timeSlot)} • ${PersianUtils.toPersianDigits(task.durationMinutes)} دقیقه" +
                                                        if (task.testsTarget > 0) " • ${PersianUtils.toPersianDigits(task.testsTarget)} تست" else "",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = when {
                                                isDone -> Color(prefs.doneColorHex).copy(alpha = 0.18f)
                                                isPartial -> Color(prefs.partialColorHex).copy(alpha = 0.18f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        ) {
                                            Text(
                                                text = when {
                                                    isDone -> "کامل خوانده شد ✓"
                                                    isPartial -> "ناقص ◐"
                                                    else -> "هنوز خوانده نشده"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    isDone -> Color(prefs.doneColorHex)
                                                    isPartial -> Color(prefs.partialColorHex)
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    // 3 interactive buttons: [کامل خواندم ✓] [ناقص ◐] [نخواندم ✕]
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Button(
                                            onClick = { onSetTaskStatus(task.id, "done") },
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 40.dp)
                                                .testTag("task_status_done_${task.id}"),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isDone) Color(prefs.doneColorHex) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                contentColor = if (isDone) Color.White else MaterialTheme.colorScheme.onSurface
                                            ),
                                            border = if (isDone) BorderStroke(1.5.dp, Color(prefs.doneColorHex)) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        ) {
                                            Text(
                                                text = "کامل خواندم ✓",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal,
                                                maxLines = 1
                                            )
                                        }

                                        Button(
                                            onClick = { onSetTaskStatus(task.id, "partial") },
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 40.dp)
                                                .testTag("task_status_partial_${task.id}"),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isPartial) Color(prefs.partialColorHex) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                contentColor = if (isPartial) Color.White else MaterialTheme.colorScheme.onSurface
                                            ),
                                            border = if (isPartial) BorderStroke(1.5.dp, Color(prefs.partialColorHex)) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        ) {
                                            Text(
                                                text = "ناقص ◐",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isPartial) FontWeight.Bold else FontWeight.Normal,
                                                maxLines = 1
                                            )
                                        }

                                        Button(
                                            onClick = { onSetTaskStatus(task.id, "not_read") },
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 40.dp)
                                                .testTag("task_status_not_read_${task.id}"),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isNotRead) Color(prefs.notReadColorHex) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                contentColor = if (isNotRead) Color.White else MaterialTheme.colorScheme.onSurface
                                            ),
                                            border = if (isNotRead) BorderStroke(1.5.dp, Color(prefs.notReadColorHex)) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        ) {
                                            Text(
                                                text = "نخواندم ✕",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isNotRead) FontWeight.Bold else FontWeight.Normal,
                                                maxLines = 1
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

        // 5. Smart Accountability & Sleep Guardian Card
        item(key = "accountability_card") {
            val containerColor = when (accountability.severity) {
                0 -> if (isDark) Color(0xFF064E3B).copy(alpha = 0.35f) else Color(0xFFECFDF5)
                1 -> MaterialTheme.colorScheme.surfaceVariant
                2 -> if (isDark) Color(0xFF78350F).copy(alpha = 0.35f) else Color(0xFFFFFBEB)
                else -> if (isDark) Color(0xFF7F1D1D).copy(alpha = 0.35f) else Color(0xFFFEF2F2)
            }
            val titleColor = when (accountability.severity) {
                0 -> if (isDark) Color(0xFF6EE7B7) else Color(0xFF065F46)
                1 -> MaterialTheme.colorScheme.onSurface
                2 -> if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E)
                else -> if (isDark) Color(0xFFFCA5A5) else Color(0xFF991B1B)
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = containerColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (accountability.severity >= 2) Icons.Filled.Warning else Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = titleColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = accountability.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = titleColor
                        )
                        Text(
                            text = accountability.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = titleColor.copy(alpha = 0.9f)
                        )
                        FilledTonalButton(
                            onClick = onAntiPanicRescue,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .heightIn(min = 48.dp)
                                .testTag("anti_panic_rescue_btn")
                        ) {
                            Text(
                                text = "عقب افتادم یا اضطراب دارم؟ نجات امروز (فقط ۲ پارت خیلی سبک)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }

        if (prefs.homeLayoutMode == HomeLayoutMode.CALM_SINGLE) {
            item(key = "calm_open_schedule") {
                FilledTonalButton(
                    onClick = onOpenSchedule,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("calm_open_schedule_btn")
                ) {
                    Text(
                        text = "حالت آرام فعال است — برای دیدن بقیه پارت‌ها وارد صفحه «برنامه» شو",
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // 6. Adaptive Colorful SVG Quick Hub (1 / 2 / 3 columns based on available width)
            item(key = "quick_hub_grid") {
                val quickHubItems = remember(coverage.overallPercent) {
                    listOf(
                        Triple(R.drawable.jp_ic_vec_nahayi_crown, "نهایی نظام قدیم (۲۰)" to "ایجاد سابقه ۱۱ و ۱۲") { onOpenSubjects(2) },
                        Triple(R.drawable.jp_ic_vec_chart_pulse, "استراتژی و نقشه راه" to "ماه‌به‌ماه و مرورها") { onOpenSubjects(4) },
                        Triple(R.drawable.jp_ic_vec_counselor, "مشاوره و روش مطالعه" to "+۱۰٬۰۰۰ نکته و AI") { onOpenCounseling() },
                        Triple(R.drawable.jp_ic_vec_book_bag, "کیف کتاب و حذفیات" to "پوشش ${PersianUtils.toPersianDigits(coverage.overallPercent)}٪ کتاب‌ها") { onOpenSubjects(3) },
                        Triple(R.drawable.jp_ic_vec_soldier_teacher, "برنامه ۵ مدل و PDF" to "ساعت، تست و مرورها") { onOpenSchedule() },
                        Triple(R.drawable.jp_ic_vec_chart_pulse, "استودیو ویجت و اعلان" to "۳۰ طرح و ۱۲ پالت") { onOpenStudio() }
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "دسترسی سریع سوپراپلیکیشن",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val columns = when {
                            maxWidth < 350.dp -> 1
                            maxWidth < 700.dp -> 2
                            else -> 3
                        }
                        val rows = remember(quickHubItems, columns) { quickHubItems.chunked(columns) }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Max),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEach { (iconRes, titles, action) ->
                                        QuickSvgCard(
                                            iconRes = iconRes,
                                            title = titles.first,
                                            subtitle = titles.second,
                                            onClick = action,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                        )
                                    }
                                    repeat(columns - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7. Detailed Narrative Report Card (روزانه / هفتگی / ماهانه + تحلیل تعویق‌ها)
            item(key = "narrative_report_card") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "گزارش تفصیلی و تشریحی عملکرد",
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = MaterialTheme.colorScheme.primary
                        )
                        ExpressiveConnectedToggleGroup(
                            items = listOf("امروز", "هفتگی (۷ روز)", "ماهانه (۳۰ روز)"),
                            selectedIndex = reportPeriodTab,
                            onSelect = { idx, _ -> reportPeriodTab = idx },
                            labelProvider = { it },
                            minItemWidth = 90.dp
                        )
                        Text(
                            text = narrativeReport.periodTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = narrativeReport.summaryParagraph,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "نقطه قوت: ${narrativeReport.strengthNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isDark) Color(0xFF34D399) else Color(0xFF065F46)
                                )
                                Text(
                                    text = "ردیاب تعویق دروس: ${narrativeReport.procrastinationNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isDark) Color(0xFFFBBF24) else Color(0xFF92400E)
                                )
                                Text(
                                    text = narrativeReport.nextActionAdvice,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // 8. Coverage card (honest: real logged pages + real days left; no 100% / rounds promise)
            if (prefs.homeLayoutMode == HomeLayoutMode.FULL_MANAGER || coverage.overallPercent >= 0) {
                item(key = "coverage_proof") {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "پوشش کتاب‌ها تا کنکور ۱۴۰۶",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${PersianUtils.toPersianDigits(coverage.overallPercent)}٪ خوانده شده",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            JpProgressBar(
                                progress = { (coverage.overallPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "کل صفحات منابع انسانی + نهایی + فرهنگیان: ${PersianUtils.toPersianDigits(coverage.totalPagesAllBooks)} صفحه • باقی‌مانده: ${PersianUtils.toPersianDigits(coverage.pagesRemaining)} صفحه",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = coverage.realisticVerdict,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(84.dp))
        }
    }

    if (showPauseDialog) {
        AlertDialog(
            onDismissRequest = { showPauseDialog = false },
            title = { Text("توقف موقت برنامه (بدون خراب شدن روز)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "اگر کاری پیش آمده یا منتظر ماشین هستی، مدت توقف را انتخاب کن تا بقیه پارت‌ها هوشمندانه جابجا شوند:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(15 to "۱۵ دقیقه", 30 to "۳۰ دقیقه").forEach { (min, lbl) ->
                            FilledTonalButton(
                                onClick = {
                                    showPauseDialog = false
                                    onPauseMinutes(min)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) { Text(lbl, maxLines = 1) }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(60 to "۱ ساعت", 120 to "۲ ساعت").forEach { (min, lbl) ->
                            FilledTonalButton(
                                onClick = {
                                    showPauseDialog = false
                                    onPauseMinutes(min)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) { Text(lbl, maxLines = 1) }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPauseDialog = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun MetricTile(
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = tint,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickSvgCard(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .heightIn(min = 68.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MotivationQuickControlsRow(
    currentStyle: MotivationDisplayStyle,
    isNastaliq: Boolean,
    onSelectStyle: (MotivationDisplayStyle) -> Unit,
    onToggleNastaliq: () -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(MotivationDisplayStyle.entries, key = { it.key }) { style ->
            FilterChip(
                selected = currentStyle == style,
                onClick = { onSelectStyle(style) },
                label = { Text(style.label, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
            )
        }
        item(key = "toggle_nastaliq") {
            FilterChip(
                selected = isNastaliq,
                onClick = onToggleNastaliq,
                label = { Text(if (isNastaliq) "خط نستعلیق ✓" else "نستعلیق کن", maxLines = 1, style = MaterialTheme.typography.labelSmall) }
            )
        }
    }
}
