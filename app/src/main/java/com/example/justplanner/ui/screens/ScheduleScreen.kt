package com.example.justplanner.ui.screens

import com.example.justplanner.ui.components.*

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.justplanner.data.AppPreferencesState
import com.example.justplanner.data.AppPreferencesStore
import com.example.justplanner.data.PlannerEngine
import com.example.justplanner.data.PlanningMode
import com.example.justplanner.data.ScheduleViewStyle
import com.example.justplanner.model.DailyStudyTask
import com.example.justplanner.ui.components.ExpressiveConnectedToggleGroup
import com.example.justplanner.util.JalaliCalendar
import com.example.justplanner.util.PdfAndBackupExporter
import com.example.justplanner.util.PdfExportScope
import com.example.justplanner.util.PersianUtils
import com.example.justplanner.viewmodel.TimerUiState
import kotlinx.coroutines.launch
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleScreen(
    selectedDateKey: String,
    dayTasks: List<DailyStudyTask>,
    prefs: AppPreferencesState,
    prefsStore: AppPreferencesStore,
    timerState: TimerUiState,
    aiScheduleLoading: Boolean,
    balanceWarning: String?,
    onSelectDateKey: (String) -> Unit,
    onRebuildSchedule: (PlanningMode, Int?, Int?) -> Unit,
    onPauseSchedule: (Int) -> Unit,
    onExtendLesson: (String, Int) -> Unit,
    onSwapTasks: (String, String) -> Unit,
    onAutoBalance: () -> Unit,
    onUpdateTaskStatus: (String, String) -> Unit,
    onUpdateTaskTests: (String, Long) -> Unit,
    onToggleTaskNotify: (String, Boolean) -> Unit,
    onDeleteTask: (String) -> Unit,
    onAddTask: (String, String, String, String, Long, Long, Long) -> Unit,
    onChangeViewStyle: (ScheduleViewStyle) -> Unit,
    onGenerateAiSchedule: () -> Unit,
    onSelectTimerPreset: (Int, Boolean) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSetFocusShield: (Boolean) -> Unit,
    onOpenStrategyRoadmap: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val weekDates = remember(selectedDateKey) { JalaliCalendar.weekAround(selectedDateKey) }
    val selectedJalali = remember(selectedDateKey) { JalaliCalendar.fromDateKey(selectedDateKey) }

    var showCustomStartDialog by remember { mutableStateOf(false) }
    var showGoToDateDialog by remember { mutableStateOf(false) }
    var showPauseDialog by remember { mutableStateOf(false) }
    var showPdfDialog by remember { mutableStateOf(false) }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var fullscreenIndex by remember(selectedDateKey, dayTasks.size) { mutableIntStateOf(0) }

    val notReadColor = Color(prefs.notReadColorHex)
    val partialColor = Color(prefs.partialColorHex)
    val doneColor = Color(prefs.doneColorHex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("schedule_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Jalali Calendar Strip + Go-To-Date + Holiday Tag
        item(key = "jalali_strip") {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedJalali.formattedFull,
                                style = MaterialTheme.typography.titleSmallEmphasized
                            )
                            Text(
                                text = selectedJalali.holidayName
                                    ?: if (selectedJalali.isWednesdayHalfDay) "چهارشنبه: نیم‌روز مدرسه و برگشت به خانه"
                                    else if (selectedJalali.isSchoolDay) "روز مدرسه"
                                    else "پنجشنبه آزاد (خانه)",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selectedJalali.isHoliday) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = { showGoToDateDialog = true },
                            shape = JpTokens.ButtonShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("go_to_date_btn")
                        ) {
                            Icon(Icons.Filled.CalendarMonth, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("برو به تاریخ", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(weekDates, key = { it.dateKey }) { jDate ->
                            val isSelected = jDate.dateKey == selectedDateKey
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    jDate.isHoliday -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                modifier = Modifier
                                    .widthIn(min = 74.dp)
                                    .heightIn(min = 68.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { onSelectDateKey(jDate.dateKey) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = jDate.dayOfWeekPersian,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = PersianUtils.toPersianDigits(jDate.day),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = jDate.monthName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1.5 Exact Start/End Time, Exact Daily Test Count & Active Review Cadence Summary Card
        item(key = "daily_exact_summary") {
            val summary = remember(dayTasks, selectedJalali.dateKey) {
                PlannerEngine.computeDailySummary(dayTasks, selectedJalali)
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = summary.activePhaseBadge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        TextButton(
                            onClick = onOpenStrategyRoadmap,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_strategy_from_schedule")
                        ) {
                            Text("نقشه راه و نظام قدیم ←", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("ساعت شروع تا پایان", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${summary.startClock} تا ${summary.endClock}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("تعداد دقیق تست امروز", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${PersianUtils.toPersianDigits(summary.totalTestsDone)} از ${PersianUtils.toPersianDigits(summary.totalTestsTarget)} تست",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF059669)
                                )
                            }
                        }
                    }
                    Text(
                        text = "مطالعه خالص: ${PersianUtils.toPersianDigits(summary.totalStudyMinutes)} دقیقه • استراحت دقیق: ${PersianUtils.toPersianDigits(summary.totalRestMinutes)} دقیقه • ${summary.reviewCadenceLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // 2. Smart Action Bar: Start Now, Custom Minute (16:27), Pause (15/30/60/120m), PDF, Add Task
        item(key = "schedule_controls") {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilledTonalButton(
                        onClick = { onRebuildSchedule(PlanningMode.START_NOW, null, null) },
                        shape = JpTokens.ButtonShape,
                        modifier = Modifier.testTag("sched_start_now")
                    ) {
                        Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("شروع از الان", maxLines = 1)
                    }
                }
                item {
                    FilledTonalButton(
                        onClick = { showCustomStartDialog = true },
                        shape = JpTokens.ButtonShape,
                        modifier = Modifier.testTag("sched_custom_time")
                    ) {
                        Icon(Icons.Filled.Schedule, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("ساعت دلخواه", maxLines = 1)
                    }
                }
                item {
                    FilledTonalButton(
                        onClick = { showPauseDialog = true },
                        shape = JpTokens.ButtonShape,
                        modifier = Modifier.testTag("sched_pause_btn")
                    ) {
                        Icon(Icons.Filled.Pause, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("توقف موقت", maxLines = 1)
                    }
                }
                item {
                    FilledTonalButton(
                        onClick = { onRebuildSchedule(PlanningMode.ANTI_PANIC_MICRO, null, null) },
                        shape = JpTokens.ButtonShape,
                        modifier = Modifier.testTag("sched_anti_panic_btn")
                    ) {
                        Text("عقب افتادم؟ نجات اضطراب (۲ پارت سبک)", maxLines = 1)
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { onRebuildSchedule(PlanningMode.FLEXIBLE_LIGHT, null, null) },
                        shape = JpTokens.ButtonShape
                    ) {
                        Text("نجات روز (سبک)", maxLines = 1)
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { showPdfDialog = true },
                        shape = JpTokens.ButtonShape,
                        modifier = Modifier.testTag("sched_pdf_btn")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("خروجی PDF", maxLines = 1)
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { showAddTaskDialog = true },
                        shape = JpTokens.ButtonShape
                    ) {
                        Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("پارت دستی", maxLines = 1)
                    }
                }
                item {
                    OutlinedButton(
                        onClick = onGenerateAiSchedule,
                        enabled = !aiScheduleLoading,
                        shape = JpTokens.ButtonShape
                    ) {
                        if (aiScheduleLoading) {
                            JpSpinner(modifier = Modifier.size(18.dp))
                        } else {
                            Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(4.dp))
                        Text("پیشنهاد AI", maxLines = 1)
                    }
                }
            }
        }

        // 3. 5 View Mode Selector (Expressive Connected Button Group)
        item(key = "view_modes") {
            ExpressiveConnectedToggleGroup(
                items = ScheduleViewStyle.entries,
                selectedIndex = ScheduleViewStyle.entries.indexOf(prefs.scheduleViewStyle).coerceAtLeast(0),
                onSelect = { _, style -> onChangeViewStyle(style) },
                labelProvider = { it.label },
                minItemWidth = 86.dp
            )
        }

        // 3.5 Heavy-Heavy Balance Guardian Banner (with 1-tap Auto-Balance)
        if (!balanceWarning.isNullOrBlank()) {
            item(key = "balance_warning_banner") {
                val isDark = com.example.justplanner.ui.theme.LocalIsDark.current
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) Color(0xFF78350F).copy(alpha = 0.35f) else Color(0xFFFFFBEB)
                    ),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFFF59E0B).copy(alpha = 0.5f) else Color(0xFFF59E0B))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = "هشدار تعادل دروس",
                                tint = if (isDark) Color(0xFFFDE68A) else Color(0xFFB45309),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = balanceWarning,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDark) Color(0xFFFEF3C7) else Color(0xFF92400E),
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Button(
                            onClick = onAutoBalance,
                            shape = JpTokens.ButtonShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auto_balance_btn")
                        ) {
                            Text("چینش متعادل خودکار (جدا کردن دروس سنگین)")
                        }
                    }
                }
            }
        }

        // 4. Render Selected Schedule View Mode
        if (dayTasks.isEmpty()) {
            item(key = "empty_day") {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("برای این تاریخ هنوز برنامه‌ای ثبت نشده است.", style = MaterialTheme.typography.bodyMedium)
                        Button(
                            onClick = { onRebuildSchedule(PlanningMode.AUTO_SOLDIER, null, null) },
                            shape = JpTokens.ButtonShape
                        ) {
                            Text("چینش هوشمند برنامه این روز")
                        }
                    }
                }
            }
        } else {
            when (prefs.scheduleViewStyle) {
                ScheduleViewStyle.FULLSCREEN -> {
                    item(key = "fullscreen_single_lesson") {
                        val safeIdx = fullscreenIndex.coerceIn(0, dayTasks.lastIndex)
                        val task = dayTasks[safeIdx]
                        FullscreenSingleLessonCard(
                            task = task,
                            index = safeIdx,
                            total = dayTasks.size,
                            notReadColor = notReadColor,
                            partialColor = partialColor,
                            doneColor = doneColor,
                            onPrev = { if (safeIdx > 0) fullscreenIndex = safeIdx - 1 },
                            onNext = { if (safeIdx < dayTasks.lastIndex) fullscreenIndex = safeIdx + 1 },
                            onStatusChange = { onUpdateTaskStatus(task.id, it) },
                            onAddTests = { onUpdateTaskTests(task.id, task.testsDone + 5) },
                            onExtend = { onExtendLesson(task.id, 15) },
                            onToggleNotify = { onToggleTaskNotify(task.id, !task.notifyEnabled) }
                        )
                    }
                }

                ScheduleViewStyle.QUICK_LOG -> {
                    items(dayTasks, key = { "quick_${it.id}" }) { task ->
                        QuickLogTaskRow(
                            task = task,
                            notReadColor = notReadColor,
                            partialColor = partialColor,
                            doneColor = doneColor,
                            onStatusChange = { onUpdateTaskStatus(task.id, it) },
                            onAddTests = { onUpdateTaskTests(task.id, task.testsDone + 5) }
                        )
                    }
                }

                ScheduleViewStyle.LIST -> {
                    val studyOrder = dayTasks.filter { it.category != "rest" && it.category != "walk_review" }
                    item(key = "list_swap_hint") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "برای جابجایی ساعت هر درس، فلش بالا/پایین آن را بزن:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onAutoBalance,
                                modifier = Modifier.testTag("list_auto_balance_btn")
                            ) {
                                Text("تعادل خودکار", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    items(dayTasks, key = { "list_${it.id}" }) { task ->
                        val studyPos = studyOrder.indexOfFirst { it.id == task.id }
                        val canUp = studyPos > 0
                        val canDown = studyPos in 0 until (studyOrder.size - 1)
                        DetailedTaskCard(
                            task = task,
                            notReadColor = notReadColor,
                            partialColor = partialColor,
                            doneColor = doneColor,
                            canMoveUp = canUp,
                            canMoveDown = canDown,
                            onMoveUp = {
                                if (canUp) onSwapTasks(task.id, studyOrder[studyPos - 1].id)
                            },
                            onMoveDown = {
                                if (canDown) onSwapTasks(task.id, studyOrder[studyPos + 1].id)
                            },
                            onStatusChange = { onUpdateTaskStatus(task.id, it) },
                            onExtend = { onExtendLesson(task.id, 15) },
                            onToggleNotify = { onToggleTaskNotify(task.id, !task.notifyEnabled) },
                            onDelete = { onDeleteTask(task.id) }
                        )
                    }
                }

                ScheduleViewStyle.TABLE -> {
                    item(key = "table_card") {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("ساعت", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(0.30f))
                                    Text(
                                        text = "درس و پایه",
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier
                                            .weight(0.46f)
                                            .padding(horizontal = 6.dp)
                                    )
                                    Text(
                                        text = "وضعیت",
                                        style = MaterialTheme.typography.labelLarge,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(0.24f)
                                    )
                                }
                                HorizontalDivider()
                                dayTasks.forEach { task ->
                                    val statusColor = when (task.studyStatus) {
                                        "done" -> doneColor
                                        "partial" -> partialColor
                                        else -> notReadColor
                                    }
                                    val statusText = when (task.studyStatus) {
                                        "done" -> "کامل"
                                        "partial" -> "ناقص"
                                        else -> "نخواندم"
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clickable {
                                                val next = when (task.studyStatus) {
                                                    "not_read" -> "partial"
                                                    "partial" -> "done"
                                                    else -> "not_read"
                                                }
                                                onUpdateTaskStatus(task.id, next)
                                            }
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = PersianUtils.toPersianDigits(task.timeSlot),
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.weight(0.30f)
                                        )
                                        Text(
                                            text = PersianUtils.toPersianDigits(task.title),
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier
                                                .weight(0.46f)
                                                .padding(horizontal = 6.dp)
                                        )
                                        Box(
                                            modifier = Modifier.weight(0.24f),
                                            contentAlignment = Alignment.CenterEnd
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = statusColor.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = statusText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = statusColor,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                }
                            }
                        }
                    }
                }

                ScheduleViewStyle.TIMELINE -> {
                    itemsIndexed(dayTasks, key = { _, t -> "tl_${t.id}" }) { idx, task ->
                        TimelineTaskRow(
                            task = task,
                            isLast = idx == dayTasks.lastIndex,
                            doneColor = doneColor,
                            partialColor = partialColor,
                            notReadColor = notReadColor,
                            onStatusChange = { onUpdateTaskStatus(task.id, it) }
                        )
                    }
                }
            }
        }

        // 5. Anti-Phone-Addiction Focus Shield & Battery-Efficient Pomodoro Timer
        item(key = "pomodoro_focus_card") {
            FocusTimerCard(
                timerState = timerState,
                onSelectPreset = onSelectTimerPreset,
                onToggleTimer = onToggleTimer,
                onResetTimer = onResetTimer,
                onLaunchFocusShield = { onSetFocusShield(true) },
                onOpenDndSettings = {
                    runCatching {
                        context.startActivity(Intent("android.settings.ZEN_MODE_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }.onFailure {
                        context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                }
            )
        }

        item(key = "sched_spacer") { Spacer(Modifier.height(84.dp)) }
    }

    // Full-Screen Anti-Phone-Addiction Focus Shield Overlay
    if (timerState.focusShieldActive) {
        FocusShieldFullScreenDialog(
            timerState = timerState,
            onToggleTimer = onToggleTimer,
            onExit = { onSetFocusShield(false) }
        )
    }

    // Custom Start Time Dialog (e.g. 16:27!)
    if (showCustomStartDialog) {
        var hourInput by remember { mutableStateOf("16") }
        var minuteInput by remember { mutableStateOf("27") }
        AlertDialog(
            onDismissRequest = { showCustomStartDialog = false },
            title = { Text("شروع برنامه از ساعت و دقیقه دلخواه") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("مثلاً ۱۶ و ۲۷ را وارد کن تا کل دروس امروز دقیقاً از ۱۶:۲۷ به بعد چیده شوند:", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = hourInput,
                            onValueChange = { hourInput = it.filter(Char::isDigit).take(2) },
                            label = { Text("ساعت (۰ تا ۲۳)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = minuteInput,
                            onValueChange = { minuteInput = it.filter(Char::isDigit).take(2) },
                            label = { Text("دقیقه (۰ تا ۵۹)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val h = (hourInput.toIntOrNull() ?: 16).coerceIn(0, 23)
                    val m = (minuteInput.toIntOrNull() ?: 0).coerceIn(0, 59)
                    showCustomStartDialog = false
                    onRebuildSchedule(PlanningMode.CUSTOM_TIME, h, m)
                }) { Text("چینش از این ساعت") }
            },
            dismissButton = { TextButton(onClick = { showCustomStartDialog = false }) { Text("بستن") } }
        )
    }

    // Go To Jalali Date Dialog
    if (showGoToDateDialog) {
        var jy by remember { mutableStateOf(selectedJalali.year.toString()) }
        var jm by remember { mutableStateOf(selectedJalali.month.toString()) }
        var jd by remember { mutableStateOf(selectedJalali.day.toString()) }
        AlertDialog(
            onDismissRequest = { showGoToDateDialog = false },
            title = { Text("برو به تاریخ شمسی دلخواه") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = jd, onValueChange = { jd = it.filter(Char::isDigit).take(2) }, label = { Text("روز") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = jm, onValueChange = { jm = it.filter(Char::isDigit).take(2) }, label = { Text("ماه") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = jy, onValueChange = { jy = it.filter(Char::isDigit).take(4) }, label = { Text("سال") }, singleLine = true, modifier = Modifier.weight(1.3f))
                }
            },
            confirmButton = {
                Button(onClick = {
                    val target = JalaliCalendar.fromJalaliInput(
                        jy.toIntOrNull() ?: 1405,
                        jm.toIntOrNull() ?: 1,
                        jd.toIntOrNull() ?: 1
                    )
                    showGoToDateDialog = false
                    onSelectDateKey(target.dateKey)
                }) { Text("نمایش برنامه این روز") }
            },
            dismissButton = { TextButton(onClick = { showGoToDateDialog = false }) { Text("انصراف") } }
        )
    }

    // Pause Schedule Dialog (15 / 30 / 60 / 120 mins)
    if (showPauseDialog) {
        AlertDialog(
            onDismissRequest = { showPauseDialog = false },
            title = { Text("توقف موقت و انتقال بقیه برنامه") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("هر چقدر لازم داری توقف بزن؛ کل پارت‌های باقی‌مانده خودکار جلو می‌روند و اگر به ساعت خواب بخورد به تو هشدار می‌دهیم:", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(onClick = { showPauseDialog = false; onPauseSchedule(15) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("۱۵ دقیقه", maxLines = 1) }
                        FilledTonalButton(onClick = { showPauseDialog = false; onPauseSchedule(30) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("۳۰ دقیقه", maxLines = 1) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(onClick = { showPauseDialog = false; onPauseSchedule(60) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("۱ ساعت", maxLines = 1) }
                        FilledTonalButton(onClick = { showPauseDialog = false; onPauseSchedule(120) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("۲ ساعت", maxLines = 1) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPauseDialog = false }) { Text("بستن") } }
        )
    }

    // PDF Export Dialog (Daily / Weekly / Monthly)
    if (showPdfDialog) {
        AlertDialog(
            onDismissRequest = { showPdfDialog = false },
            title = { Text("خروجی PDF کامل برنامه (با فونت فارسی)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PdfExportScope.entries.forEach { pdfScope ->
                        Button(
                            onClick = {
                                showPdfDialog = false
                                scope.launch {
                                    PdfAndBackupExporter.exportSchedulePdfAndShare(
                                        context = context,
                                        scope = pdfScope,
                                        startDateKey = selectedDateKey,
                                        existingTodayTasks = dayTasks,
                                        prefsStore = prefsStore
                                    ).onSuccess {
                                        onShowMessage("فایل ${pdfScope.persianLabel} آماده اشتراک‌گذاری شد!")
                                    }.onFailure {
                                        onShowMessage("خطا در ساخت PDF: ${it.localizedMessage}")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(pdfScope.persianLabel)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPdfDialog = false }) { Text("بستن") } }
        )
    }

    // Manual Add Task Dialog
    if (showAddTaskDialog) {
        var title by remember { mutableStateOf("") }
        var slot by remember { mutableStateOf("۱۸:۰۰ تا ۱۸:۴۵") }
        var mins by remember { mutableStateOf("45") }
        var tests by remember { mutableStateOf("10") }
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("افزودن پارت مطالعاتی دستی") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("نام درس و پایه (مثلاً عربی دهم)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = slot, onValueChange = { slot = it }, label = { Text("بازه زمانی") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = mins, onValueChange = { mins = it.filter(Char::isDigit).take(3) }, label = { Text("دقیقه") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = tests, onValueChange = { tests = it.filter(Char::isDigit).take(3) }, label = { Text("تعداد تست") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onAddTask(title, slot, "math_zero", "konkoor", mins.toLongOrNull() ?: 45L, tests.toLongOrNull() ?: 0L, 15L)
                        showAddTaskDialog = false
                    }
                }) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { showAddTaskDialog = false }) { Text("انصراف") } }
        )
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FullscreenSingleLessonCard(
    task: DailyStudyTask,
    index: Int,
    total: Int,
    notReadColor: Color,
    partialColor: Color,
    doneColor: Color,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onStatusChange: (String) -> Unit,
    onAddTests: () -> Unit,
    onExtend: () -> Unit,
    onToggleNotify: () -> Unit
) {
    val timeRange = PersianUtils.parseTimeSlotRangeMinutes(task.timeSlot)
    val nowMin = PersianUtils.currentMinutesOfDay()
    val elapsedFrac = if (timeRange != null && timeRange.second > timeRange.first) {
        ((nowMin - timeRange.first).toFloat() / (timeRange.second - timeRange.first)).coerceIn(0f, 1f)
    } else 0f

    var swipeDelta by remember(task.id) { mutableStateOf(0f) }

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.pointerInput(task.id, index, total) {
            detectHorizontalDragGestures(
                onDragEnd = {
                    if (swipeDelta > 80f) onNext()
                    else if (swipeDelta < -80f) onPrev()
                    swipeDelta = 0f
                },
                onDragCancel = { swipeDelta = 0f },
                onHorizontalDrag = { _, dragAmount -> swipeDelta += dragAmount }
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onPrev,
                    enabled = index > 0,
                    shape = JpTokens.ButtonShape,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.ChevronRight, null, modifier = Modifier.size(18.dp))
                    Text("قبلی", maxLines = 1)
                }
                Text(
                    text = "پارت ${PersianUtils.toPersianDigits(index + 1)} از ${PersianUtils.toPersianDigits(total)}",
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                )
                FilledTonalButton(
                    onClick = onNext,
                    enabled = index < total - 1,
                    shape = JpTokens.ButtonShape,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("بعدی", maxLines = 1)
                    Icon(Icons.Filled.ChevronLeft, null, modifier = Modifier.size(18.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = PersianUtils.toPersianDigits(task.timeSlot),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                IconButton(
                    onClick = onToggleNotify,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (task.notifyEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                        contentDescription = "تغییر وضعیت اعلان این پارت",
                        tint = if (task.notifyEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // FULL Subject & Grade title — NEVER cut off!
            Text(
                text = PersianUtils.toPersianDigits(task.title),
                style = MaterialTheme.typography.titleLargeEmphasized
            )

            // Exact Time-Progress Bar (% Elapsed vs % Remaining)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                JpProgressBar(
                    progress = { elapsedFrac.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = "گذشته از این بازه: ${PersianUtils.toPersianDigits((elapsedFrac * 100).toInt())}٪",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "باقیمانده: ${PersianUtils.toPersianDigits(100 - (elapsedFrac * 100).toInt())}٪",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Granular Breakdown Box
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "مدت کل: ${PersianUtils.toPersianDigits(task.durationMinutes)} دقیقه • استراحت بعدش: ${PersianUtils.toPersianDigits(task.breakMinutes)} دقیقه",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (task.testsTarget > 0) {
                        Text(
                            text = "تست هدف: ${PersianUtils.toPersianDigits(task.testsTarget)} عدد (ثبت‌شده: ${PersianUtils.toPersianDigits(task.testsDone)}) • تحلیل تست: ${PersianUtils.toPersianDigits(task.analysisMinutes)} دقیقه",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (!task.detailPlan.isNullOrBlank()) {
                        Text(
                            text = PersianUtils.toPersianDigits(task.detailPlan),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Color-Coded Status Pills (نخواندم | ناقص | کامل)
            StatusThreePills(
                currentStatus = task.studyStatus,
                notReadColor = notReadColor,
                partialColor = partialColor,
                doneColor = doneColor,
                onSelect = onStatusChange
            )

            // Slow-reader Extend + Quick Test Log
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onExtend,
                    shape = JpTokens.ButtonShape,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 136.dp, minHeight = 48.dp)
                ) {
                    Text("هنوز تموم نشده (+۱۵د)", maxLines = 2, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
                }
                if (task.testsTarget > 0) {
                    FilledTonalButton(
                        onClick = onAddTests,
                        shape = JpTokens.ButtonShape,
                        modifier = Modifier
                            .weight(0.75f)
                            .defaultMinSize(minWidth = 104.dp, minHeight = 48.dp)
                    ) {
                        Text("+۵ تست زدم", maxLines = 2, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StatusThreePills(
    currentStatus: String,
    notReadColor: Color,
    partialColor: Color,
    doneColor: Color,
    onSelect: (String) -> Unit
) {
    val options = listOf(
        Triple("not_read", "نخواندم", notReadColor),
        Triple("partial", "ناقص", partialColor),
        Triple("done", "کامل خواندم", doneColor)
    )
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(JpTokens.SegmentGap),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEachIndexed { idx, (key, label, color) ->
            val selected = currentStatus == key
            val position = JpSegmentPosition.of(idx, options.size)
            JpToggleChip(
                checked = selected,
                onCheckedChange = { onSelect(key) },
                position = position,
                colors = JpToggleDefaults.colors(
                    containerColor = color.copy(alpha = 0.14f),
                    contentColor = color,
                    checkedContainerColor = color,
                    checkedContentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 90.dp)
                    .heightIn(min = 48.dp)
                    .semantics { role = Role.RadioButton }
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickLogTaskRow(
    task: DailyStudyTask,
    notReadColor: Color,
    partialColor: Color,
    doneColor: Color,
    onStatusChange: (String) -> Unit,
    onAddTests: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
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
                    text = PersianUtils.toPersianDigits(task.title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = PersianUtils.toPersianDigits(task.timeSlot),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
            StatusThreePills(task.studyStatus, notReadColor, partialColor, doneColor, onStatusChange)
            if (task.testsTarget > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تست: ${PersianUtils.toPersianDigits(task.testsDone)} از ${PersianUtils.toPersianDigits(task.testsTarget)} • تحلیل ${PersianUtils.toPersianDigits(task.analysisMinutes)}د",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onAddTests, modifier = Modifier.heightIn(min = 48.dp)) { Text("+۵ تست") }
                }
            }
        }
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailedTaskCard(
    task: DailyStudyTask,
    notReadColor: Color,
    partialColor: Color,
    doneColor: Color,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onStatusChange: (String) -> Unit,
    onExtend: () -> Unit,
    onToggleNotify: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.align(Alignment.CenterVertically)
                ) {
                    Text(
                        text = "${PersianUtils.toPersianDigits(task.timeSlot)} • ${PersianUtils.toPersianDigits(task.durationMinutes)}د",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.align(Alignment.CenterVertically)
                ) {
                    if (canMoveUp || canMoveDown) {
                        IconButton(
                            onClick = onMoveUp,
                            enabled = canMoveUp,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.Filled.KeyboardArrowUp,
                                contentDescription = "جابجایی به ساعت زودتر",
                                modifier = Modifier.size(20.dp),
                                tint = if (canMoveUp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                        IconButton(
                            onClick = onMoveDown,
                            enabled = canMoveDown,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.Filled.KeyboardArrowDown,
                                contentDescription = "جابجایی به ساعت دیرتر",
                                modifier = Modifier.size(20.dp),
                                tint = if (canMoveDown) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleNotify,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            if (task.notifyEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                            contentDescription = "اعلان پارت",
                            modifier = Modifier.size(18.dp),
                            tint = if (task.notifyEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "حذف پارت", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Text(
                text = PersianUtils.toPersianDigits(task.title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            if (task.testsTarget > 0) {
                val isDark = com.example.justplanner.ui.theme.LocalIsDark.current
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) Color(0xFF064E3B).copy(alpha = 0.35f) else Color(0xFFECFDF5),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "هدف دقیق تست این پارت: ${PersianUtils.toPersianDigits(task.testsTarget)} تست (ثبت‌شده: ${PersianUtils.toPersianDigits(task.testsDone)}) • تحلیل: ${PersianUtils.toPersianDigits(task.analysisMinutes)} دقیقه",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) Color(0xFF6EE7B7) else Color(0xFF065F46),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
            if (!task.detailPlan.isNullOrBlank()) {
                Text(
                    text = PersianUtils.toPersianDigits(task.detailPlan),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusThreePills(task.studyStatus, notReadColor, partialColor, doneColor, onStatusChange)
            TextButton(
                onClick = onExtend,
                modifier = Modifier
                    .align(Alignment.End)
                    .heightIn(min = 48.dp)
            ) {
                Text("کند پیش رفتم؟ ادامه درس (+۱۵ دقیقه)")
            }
        }
    }
}

@Composable
private fun TimelineTaskRow(
    task: DailyStudyTask,
    isLast: Boolean,
    doneColor: Color,
    partialColor: Color,
    notReadColor: Color,
    onStatusChange: (String) -> Unit
) {
    val dotColor = when (task.studyStatus) {
        "done" -> doneColor
        "partial" -> partialColor
        else -> notReadColor
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                )
            }
        }
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 56.dp)
                .padding(bottom = if (isLast) 0.dp else 6.dp)
                .clickable {
                    val next = if (task.studyStatus == "done") "not_read" else "done"
                    onStatusChange(next)
                }
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = PersianUtils.toPersianDigits(task.timeSlot),
                    style = MaterialTheme.typography.labelMedium,
                    color = dotColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = PersianUtils.toPersianDigits(task.title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "تست: ${PersianUtils.toPersianDigits(task.testsTarget)} • تحلیل: ${PersianUtils.toPersianDigits(task.analysisMinutes)}د • استراحت: ${PersianUtils.toPersianDigits(task.breakMinutes)}د",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FocusTimerCard(
    timerState: TimerUiState,
    onSelectPreset: (Int, Boolean) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onLaunchFocusShield: () -> Unit,
    onOpenDndSettings: () -> Unit
) {
    val min = timerState.secondsRemaining / 60
    val sec = timerState.secondsRemaining % 60
    val clockStr = PersianUtils.toPersianDigits("${min.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}")
    val totalSec = (timerState.selectedMinutes.coerceAtLeast(1) * 60f)
    val remainingFrac = (timerState.secondsRemaining.toFloat() / totalSec).coerceIn(0f, 1f)
    val presets = remember { listOf(25 to false, 40 to false, 50 to false, 15 to true) }
    val selectedPresetIndex = presets.indexOfFirst { (m, isBrk) ->
        timerState.selectedMinutes == m && timerState.isBreakPhase == isBrk
    }.coerceAtLeast(0)

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (timerState.isBreakPhase) "تایمر استراحت استاندارد" else "تایمر مطالعه و سپر ضد اعتیاد گوشی",
                style = MaterialTheme.typography.titleSmallEmphasized,
                color = MaterialTheme.colorScheme.primary
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(164.dp)
            ) {
                JpProgressRing(
                    progress = { remainingFrac },
                    color = if (timerState.isBreakPhase) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = clockStr,
                    style = MaterialTheme.typography.displaySmallEmphasized
                )
            }
            ExpressiveConnectedToggleGroup(
                items = presets,
                selectedIndex = selectedPresetIndex,
                onSelect = { _, (m, isBrk) -> onSelectPreset(m, isBrk) },
                labelProvider = { (m, isBrk) ->
                    if (isBrk) "استراحت ${PersianUtils.toPersianDigits(m)}د" else "${PersianUtils.toPersianDigits(m)}د درس"
                },
                minItemWidth = 72.dp
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleTimer,
                    shape = JpTokens.ButtonShape,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 110.dp, minHeight = 48.dp)
                ) {
                    Icon(if (timerState.running) Icons.Filled.Pause else Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (timerState.running) "توقف" else "شروع", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onResetTimer,
                    shape = JpTokens.ButtonShape,
                    modifier = Modifier
                        .weight(0.7f)
                        .defaultMinSize(minWidth = 90.dp, minHeight = 48.dp)
                ) {
                    Text("ریست", maxLines = 1)
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onLaunchFocusShield,
                    shape = JpTokens.ButtonShape,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 136.dp, minHeight = 48.dp)
                ) {
                    Icon(Icons.Filled.Shield, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("حالت قفل تمرکز", maxLines = 2, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onOpenDndSettings,
                    shape = JpTokens.ButtonShape,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 136.dp, minHeight = 48.dp)
                ) {
                    Icon(Icons.Filled.DoNotDisturbOn, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("مزاحم نشوید (DND)", maxLines = 2, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
@Composable
private fun FocusShieldFullScreenDialog(
    timerState: TimerUiState,
    onToggleTimer: () -> Unit,
    onExit: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(Unit) {
        val prev = view.keepScreenOn
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = prev }
    }
    val min = timerState.secondsRemaining / 60
    val sec = timerState.secondsRemaining % 60
    val clockStr = PersianUtils.toPersianDigits("${min.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}")
    val totalSec = (timerState.selectedMinutes.coerceAtLeast(1) * 60f)
    val remainingFrac = (timerState.secondsRemaining.toFloat() / totalSec).coerceIn(0f, 1f)

    AlertDialog(
        onDismissRequest = {},
        containerColor = Color(0xFF0B1116),
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = { Text("سپر تمرکز عمیق (دور از گوشی!)", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(164.dp)
                ) {
                    JpProgressRing(
                        progress = { remainingFrac },
                        color = Color(0xFF34D399),
                        trackColor = Color(0xFF1E293B),
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(clockStr, style = MaterialTheme.typography.displaySmallEmphasized, color = Color(0xFF34D399))
                }
                Text(
                    "صفحه در حالت تمرکز روشن می‌ماند. گوشی را کنار بگذار و فقط تا پایان این تایمر کتابت را بخوان!",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = Color(0xFFCBD5E1)
                )
            }
        },
        confirmButton = {
            Button(onClick = onToggleTimer, shape = JpTokens.ButtonShape) {
                Text(if (timerState.running) "توقف موقت" else "شروع تمرکز")
            }
        },
        dismissButton = {
            TextButton(onClick = onExit) { Text("خروج از حالت تمرکز", color = Color(0xFFFCA5A5)) }
        }
    )
}
