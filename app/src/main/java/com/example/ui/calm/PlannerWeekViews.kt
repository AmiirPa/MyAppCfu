package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.adaptive.PlannerProfile
import com.example.data.curriculum.SubjectCatalog
import com.example.data.firebase.CloudExamResult
import ir.konkur.planner.bridge.PlannerWeek

/**
 * Roadmap merge (Android 8+): «هفتگی و ضرایب» as a view of the ONE planner — this week's planner sessions, today's
 * progress counted like the planner's Today card, and each subject's share of this week's planned minutes with the
 * name from «دروس» and the coefficient from «ضریب درس‌ها». No second engine, no daily hours of its own.
 * [week] null = the planner is not set up yet ([onOpenToday] goes to «امروز», where it starts).
 */
internal fun LazyListScope.plannerWeekSectionItems(
    week: PlannerWeek.Snapshot?,
    loaded: Boolean,
    examResults: List<CloudExamResult>,
    legacy: PlannerProfile?,
    onOpenToday: () -> Unit,
    onOpenSession: (PlannerWeek.Session) -> Unit,
    onOpenPlanDays: () -> Unit,
    onOpenCoefficients: () -> Unit
) {
    if (week == null) {
        item(key = "planner_week_empty") {
            CalmCard(
                modifier = Modifier
                    .padding(horizontal = ScreenPadding)
                    .testTag("planner_week_empty"),
                onClick = onOpenToday,
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = if (loaded) "برنامهٔ هفته هنوز ساخته نشده" else "در حال خواندن برنامه…",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (loaded) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "برنامه را در بخش «امروز» بساز؛ این‌جا همان برنامه را هفته‌به‌هفته نشان می‌دهد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    } else {
        item(key = "planner_week_today") {
            PlannerWeekTodayCard(week = week, onOpenToday = onOpenToday)
            Spacer(Modifier.height(12.dp))
        }
        item(key = "planner_week_matrix") {
            PlannerWeekScheduleCard(week = week, onOpenSession = onOpenSession, onOpenPlanDays = onOpenPlanDays)
            Spacer(Modifier.height(14.dp))
        }
    }

    item(key = "taraz_1406_estimator") {
        Taraz1406EstimatorCard(examResults = examResults)
        Spacer(Modifier.height(14.dp))
    }

    if (week != null && week.shares.isNotEmpty()) {
        item(key = "planner_week_coefficients_header") {
            Column(
                modifier = Modifier
                    .padding(horizontal = ScreenPadding)
                    .clickable(onClick = onOpenCoefficients)
            ) {
                Text(
                    text = "سهم هر درس در برنامهٔ این هفته",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "همان جلسه‌های برنامه؛ ضریب‌ها از «ضریب درس‌ها» (برای تغییر بزن)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
        }
        items(week.shares, key = { "planner_share_${it.subjectId}" }) { share ->
            PlannerShareRow(share = share)
        }
    }

    if (legacy != null) {
        item(key = "planner_legacy_more") {
            Spacer(Modifier.height(10.dp))
            LegacyPlannerMoreCard(legacy = legacy)
        }
    }
}

/** planner subject id → host subject id (colors / badges of «دروس») */
private fun hostSubjectOf(plannerSubjectId: String?): String =
    ir.konkur.planner.bridge.PlannerLinkRules.hostSubjectOfPlannerSubject(plannerSubjectId) ?: (plannerSubjectId ?: "general_humanities")

private fun statusLabel(status: String): String? = when (status) {
    "DONE" -> "انجام شد"
    "PARTIAL" -> "نیمه"
    "MISSED" -> "نخواندم"
    else -> null
}

@Composable
private fun PlannerWeekTodayCard(week: PlannerWeek.Snapshot, onOpenToday: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .testTag("planner_week_today"),
        onClick = onOpenToday,
        accentBorder = colors.primary,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (week.todayPlanned == 0) "امروز جلسه‌ای در برنامه نیست"
                    else "امروز: ${faDigits(week.todayDone)} از ${faDigits(week.todayPlanned)} جلسه انجام شد",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.onSurface
                )
                week.daysToKonkur?.let { d ->
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "تا کنکور ${faDigits(d)} روز",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            StatusPill(text = "${faDigits((week.todayFraction * 100).toInt())}٪", color = colors.primary)
        }
        Spacer(Modifier.height(10.dp))
        ThinProgress(fraction = week.todayFraction, height = 7.dp, barColor = colors.primary)
    }
}

@Composable
private fun PlannerWeekScheduleCard(
    week: PlannerWeek.Snapshot,
    onOpenSession: (PlannerWeek.Session) -> Unit,
    onOpenPlanDays: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var selectedDay by rememberSaveable(week.todayIndex) { mutableIntStateOf(week.todayIndex) }
    val day = week.days.getOrElse(selectedDay) { week.days[week.todayIndex] }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            week.days.forEach { d ->
                val isSelected = d.index == selectedDay
                Surface(
                    onClick = { selectedDay = d.index },
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        isSelected -> colors.primary
                        d.isToday -> colors.primaryContainer
                        else -> colors.surface
                    },
                    border = BorderStroke(1.dp, if (isSelected) colors.primary else colors.outlineVariant),
                    modifier = Modifier.testTag("weekly_day_chip_${d.index}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = if (d.isToday) "${d.name} (امروز)" else d.name,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) colors.onPrimary else colors.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (d.planned == 0) "بدون جلسه" else "${faDigits(d.done)} از ${faDigits(d.planned)} جلسه",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) colors.onPrimary.copy(alpha = 0.85f) else colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        CalmCard(accentBorder = colors.primary, contentPadding = PaddingValues(14.dp)) {
            Text(
                text = "برنامهٔ ${day.name}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onSurface
            )
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.6f))
            Spacer(Modifier.height(8.dp))

            if (day.sessions.isEmpty()) {
                Text(
                    text = "این روز جلسه‌ای در برنامه نیست.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            day.sessions.forEachIndexed { idx, s ->
                if (idx > 0) Spacer(Modifier.height(8.dp))
                val subColor = SubjectCatalog.getSubjectById(hostSubjectOf(s.subjectId)).color
                Surface(
                    onClick = { onOpenSession(s) },
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("planner_week_session_${s.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(36.dp)
                                .clip(CircleShape)
                                .background(subColor)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = faDigits("\u2066" + ir.konkur.engine.Fa.clock(s.start) + "\u2069 تا \u2066" + ir.konkur.engine.Fa.clock(s.end) + "\u2069") +
                                    (statusLabel(s.status)?.let { " • $it" } ?: ""),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = subColor
                            )
                            Text(
                                text = s.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onOpenPlanDays,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("برنامهٔ روزها در برنامه‌ریز", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PlannerShareRow(share: PlannerWeek.SubjectShare) {
    val colors = MaterialTheme.colorScheme
    val hostId = hostSubjectOf(share.subjectId)
    val subColor = SubjectCatalog.getSubjectById(hostId).color
    val hours = share.minutes / 60
    val mins = share.minutes % 60
    val timeLabel = if (hours > 0 && mins > 0) "${faDigits(hours)} ساعت و ${faDigits(mins)} د"
    else if (hours > 0) "${faDigits(hours)} ساعت"
    else "${faDigits(mins)} دقیقه"

    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding, vertical = 4.dp)
            .testTag("planner_share_${share.subjectId}"),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SubjectSvgBadge(subjectId = hostId, size = 36.dp, iconSize = 18.dp)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = share.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    Text(
                        text = "$timeLabel (${faDigits(share.sharePercent)}٪)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = subColor
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = share.coefficient?.let { "ضریب ${faDigits(it)} کنکور" } ?: "بدون ضریب اختصاصی کنکور",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                ThinProgress(
                    fraction = (share.sharePercent / 25f).coerceIn(0.08f, 1f),
                    height = 5.dp,
                    barColor = subColor
                )
            }
        }
    }
}

/**
 * «بیشتر»: what the old planner kept that the ONE planner does not use (its daily hours, start hour, rest day, start level).
 * Read-only and closed by default; the values stay saved, nothing is deleted.
 */
@Composable
private fun LegacyPlannerMoreCard(legacy: PlannerProfile) {
    val colors = MaterialTheme.colorScheme
    var open by remember { mutableStateOf(false) }
    val days = PlannerWeek.DAY_NAMES
    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .testTag("planner_legacy_more"),
        tonal = true,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { open = !open },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "بیشتر",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
            Icon(
                imageVector = if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = colors.onSurfaceVariant
            )
        }
        AnimatedVisibility(
            visible = open,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "تنظیمات برنامه‌ریز قبلی (فقط نگه‌داری شده؛ برنامه از این‌ها استفاده نمی‌کند — وقت درس را خودت در «تنظیمات برنامه ← ساعت‌های درس» تعیین می‌کنی):",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                Text("سطح شروع: ${legacy.level.title}", style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                Text("ساعت شروع: ${faDigits(legacy.startHour)}:۰۰", style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                Text("روز سبک: ${days.getOrElse(legacy.restDayIndex) { days.last() }}", style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                Text("ساعت روزانه: ${faDigits(legacy.dailyHours)}", style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                if (legacy.weakSubjectIds.isNotEmpty()) {
                    Text(
                        text = "دروس ضعیف: " + legacy.weakSubjectIds.joinToString("، ") { SubjectCatalog.getSubjectById(it).title } +
                            " (درسی که در برنامه سطحی برایش نگذاشته بودی، «ضعیف» ثبت شد)",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface
                    )
                }
            }
        }
    }
}
