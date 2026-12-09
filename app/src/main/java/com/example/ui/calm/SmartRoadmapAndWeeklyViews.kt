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
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import com.example.ui.svgtext.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.adaptive.MasterSmartPlan
import com.example.data.adaptive.RoadmapMilestoneView
import com.example.data.adaptive.RoadmapPhaseStatus
import com.example.data.adaptive.RoadmapPhaseView
import com.example.data.adaptive.SmartBlockKind
import com.example.data.adaptive.SubjectTimeAllocation
import com.example.data.curriculum.SubjectCatalog

/**
 * بخش ۲: نقشهٔ راه تعاملی ۵ فازی کنکور انسانی و فرهنگیان ۱۴۰۶ (از زیرِ صفر تا روز کنکور)
 */
internal fun LazyListScope.smartRoadmapSectionItems(
    plan: MasterSmartPlan,
    onOpenLesson: (String) -> Unit,
    onOpenLegacyTree: () -> Unit,
    onOpenFullPath100: () -> Unit
) {
    item(key = "roadmap_summary_overview") {
        RoadmapOverviewBanner(plan = plan)
        Spacer(Modifier.height(12.dp))
    }

    items(plan.roadmapPhases, key = { "roadmap_phase_${it.phaseIndex}" }) { phase ->
        RoadmapPhaseTimelineCard(
            phase = phase,
            isLast = phase.phaseIndex == plan.roadmapPhases.lastIndex,
            onOpenLesson = onOpenLesson
        )
    }

    item(key = "roadmap_deep_tools") {
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onOpenFullPath100,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.Route, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "کل مسیر ۱ تا ۱۰۰",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = onOpenLegacyTree,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.AccountTree, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "درختواره و عیب‌یاب",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RoadmapOverviewBanner(plan: MasterSmartPlan) {
    if (com.example.ui.theme.isMinimalUi()) RoadmapOverviewBannerMinimal(plan = plan) else RoadmapOverviewBannerClassic(plan = plan)
}

@Composable
private fun RoadmapOverviewBannerClassic(plan: MasterSmartPlan) {
    val colors = MaterialTheme.colorScheme
    val pct = (plan.overallRoadmapFraction * 100).toInt()
    CalmCard(
        modifier = Modifier.padding(horizontal = ScreenPadding),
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
                    text = "نقشهٔ راه ۵ فازی تا قبولی ۱۴۰۶",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.onSurface
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${faDigits(plan.totalPathDoneLessons)} از ${faDigits(plan.totalPathLessons)} درس کامل • برآورد اتمام با روزی ${faDigits(plan.profile.dailyHours)} ساعت: ${faDigits(plan.projectedCompletionDays)} روز",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(10.dp))
            StatusPill(
                text = "${faDigits(pct)}٪",
                color = colors.primary
            )
        }
        Spacer(Modifier.height(10.dp))
        ThinProgress(
            fraction = plan.overallRoadmapFraction,
            height = 7.dp,
            barColor = colors.primary
        )
    }
}

@Composable
private fun RoadmapOverviewBannerMinimal(plan: MasterSmartPlan) {
    val colors = MaterialTheme.colorScheme
    val pct = (plan.overallRoadmapFraction * 100).toInt()
    CalmCard(
        modifier = Modifier.padding(horizontal = ScreenPadding),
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
                    text = "۵ فاز تا قبولی ۱۴۰۶", // ui-clarity: «نقشهٔ راه ۱۴۰۶» نام ابزار ۲۰ گامی است
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${faDigits(plan.totalPathDoneLessons)} از ${faDigits(plan.totalPathLessons)} درس کامل • برآورد اتمام با روزی ${faDigits(plan.profile.dailyHours)} ساعت: ${faDigits(plan.projectedCompletionDays)} روز",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(10.dp))
            StatusPill(
                text = "${faDigits(pct)}٪",
                color = colors.primary
            )
        }
        Spacer(Modifier.height(10.dp))
        ThinProgress(
            fraction = plan.overallRoadmapFraction,
            height = 7.dp,
            barColor = colors.primary
        )
    }
}

@Composable
private fun RoadmapPhaseTimelineCard(
    phase: RoadmapPhaseView,
    isLast: Boolean,
    onOpenLesson: (String) -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) RoadmapPhaseTimelineCardMinimal(phase = phase, isLast = isLast, onOpenLesson = onOpenLesson) else RoadmapPhaseTimelineCardClassic(phase = phase, isLast = isLast, onOpenLesson = onOpenLesson)
}

@Composable
private fun RoadmapPhaseTimelineCardClassic(
    phase: RoadmapPhaseView,
    isLast: Boolean,
    onOpenLesson: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var expanded by remember(phase.phaseIndex) {
        mutableStateOf(phase.status == RoadmapPhaseStatus.CURRENT)
    }

    val phaseColor = when (phase.phaseIndex) {
        0 -> Color(0xFFDC2626)
        1 -> Color(0xFFD97706)
        2 -> Color(0xFF2563EB)
        3 -> Color(0xFF0D9488)
        else -> Color(0xFF7C3AED)
    }
    val statusBadgeText = when (phase.status) {
        RoadmapPhaseStatus.COMPLETED -> "فتح شد ✓"
        RoadmapPhaseStatus.CURRENT -> "ایستگاه فعلی تو"
        RoadmapPhaseStatus.UPCOMING -> "در صف پیش‌رو"
    }
    val statusBadgeColor = when (phase.status) {
        RoadmapPhaseStatus.COMPLETED -> CalmSuccess
        RoadmapPhaseStatus.CURRENT -> phaseColor
        RoadmapPhaseStatus.UPCOMING -> colors.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        // خط عمودی تایم‌لاین نقشه راه
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(34.dp)
                .padding(top = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        when (phase.status) {
                            RoadmapPhaseStatus.COMPLETED -> CalmSuccess
                            RoadmapPhaseStatus.CURRENT -> phaseColor
                            RoadmapPhaseStatus.UPCOMING -> colors.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (phase.status == RoadmapPhaseStatus.COMPLETED) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "تکمیل‌شده",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = faDigits(phase.phaseIndex),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (phase.status == RoadmapPhaseStatus.CURRENT) Color.White else colors.onSurfaceVariant
                    )
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(if (expanded) 120.dp else 72.dp)
                        .background(phaseColor.copy(alpha = 0.25f))
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        CalmCard(
            modifier = Modifier
                .weight(1f)
                .testTag("roadmap_phase_card_${phase.phaseIndex}"),
            accentBorder = if (phase.status == RoadmapPhaseStatus.CURRENT) phaseColor else null,
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(text = phase.badge, color = phaseColor)
                    StatusPill(text = statusBadgeText, color = statusBadgeColor)
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "بستن ایستگاه‌ها" else "باز کردن ایستگاه‌ها",
                    tint = colors.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = phase.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onSurface
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = phase.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${phase.stepRangeLabel} • ${faDigits(phase.doneLessons)} از ${faDigits(phase.totalLessons)} درس",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                if (phase.estimatedDaysAtCurrentPace > 0) {
                    Text(
                        text = "حدود ${faDigits(phase.estimatedDaysAtCurrentPace)} روز",
                        style = MaterialTheme.typography.labelSmall,
                        color = phaseColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            ThinProgress(
                fraction = phase.fraction,
                height = 6.dp,
                barColor = if (phase.status == RoadmapPhaseStatus.COMPLETED) CalmSuccess else phaseColor
            )

            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = phaseColor.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Flag,
                        contentDescription = null,
                        tint = phaseColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "خروجی این فاز: ${phase.targetOutcome}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurface
                    )
                }
            }

            if (phase.nextLessonId != null && phase.status != RoadmapPhaseStatus.COMPLETED) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onOpenLesson(phase.nextLessonId) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = phaseColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("roadmap_phase_continue_${phase.phaseIndex}")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "ادامه مطالعه از همین فاز",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.6f))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "ایستگاه‌های دقیق این فاز (${faDigits(phase.milestones.size)} قدم):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurfaceVariant
                    )
                    phase.milestones.forEach { milestone ->
                        RoadmapMilestoneRow(
                            milestone = milestone,
                            accent = phaseColor,
                            onOpenLesson = onOpenLesson
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoadmapPhaseTimelineCardMinimal(
    phase: RoadmapPhaseView,
    isLast: Boolean,
    onOpenLesson: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var expanded by remember(phase.phaseIndex) {
        mutableStateOf(phase.status == RoadmapPhaseStatus.CURRENT)
    }

    val phaseColor = MaterialTheme.colorScheme.primary // minimal-ui: یک رنگ تأکیدی برای همهٔ فازها
    val statusBadgeText = when (phase.status) {
        RoadmapPhaseStatus.COMPLETED -> "فتح شد ✓"
        RoadmapPhaseStatus.CURRENT -> "ایستگاه فعلی تو"
        RoadmapPhaseStatus.UPCOMING -> "در صف پیش‌رو"
    }
    val statusBadgeColor = when (phase.status) {
        RoadmapPhaseStatus.COMPLETED -> MaterialTheme.colorScheme.primary
        RoadmapPhaseStatus.CURRENT -> phaseColor
        RoadmapPhaseStatus.UPCOMING -> colors.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        // خط عمودی تایم‌لاین نقشه راه
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(34.dp)
                .padding(top = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        when (phase.status) {
                            RoadmapPhaseStatus.COMPLETED -> MaterialTheme.colorScheme.primary
                            RoadmapPhaseStatus.CURRENT -> phaseColor
                            RoadmapPhaseStatus.UPCOMING -> colors.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (phase.status == RoadmapPhaseStatus.COMPLETED) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "تکمیل‌شده",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = faDigits(phase.phaseIndex),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (phase.status == RoadmapPhaseStatus.CURRENT) colors.onPrimary else colors.onSurfaceVariant
                    )
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(if (expanded) 120.dp else 72.dp)
                        .background(phaseColor.copy(alpha = 0.25f))
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        CalmCard(
            modifier = Modifier
                .weight(1f)
                .testTag("roadmap_phase_card_${phase.phaseIndex}"),
            accentBorder = if (phase.status == RoadmapPhaseStatus.CURRENT) phaseColor else null,
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(text = phase.badge, color = phaseColor)
                    StatusPill(text = statusBadgeText, color = statusBadgeColor)
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "بستن ایستگاه‌ها" else "باز کردن ایستگاه‌ها",
                    tint = colors.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = phase.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = phase.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${phase.stepRangeLabel} • ${faDigits(phase.doneLessons)} از ${faDigits(phase.totalLessons)} درس",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                if (phase.estimatedDaysAtCurrentPace > 0) {
                    Text(
                        text = "حدود ${faDigits(phase.estimatedDaysAtCurrentPace)} روز",
                        style = MaterialTheme.typography.labelSmall,
                        color = phaseColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            ThinProgress(
                fraction = phase.fraction,
                height = 6.dp,
                barColor = if (phase.status == RoadmapPhaseStatus.COMPLETED) MaterialTheme.colorScheme.primary else phaseColor
            )

            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = phaseColor.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Flag,
                        contentDescription = null,
                        tint = phaseColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "خروجی این فاز: ${phase.targetOutcome}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurface
                    )
                }
            }

            if (phase.nextLessonId != null && phase.status != RoadmapPhaseStatus.COMPLETED) {
                Spacer(Modifier.height(10.dp))
                // ui-clarity: فقط فاز جاری دکمهٔ پررنگ دارد؛ فازهای بعدی دکمهٔ خطی (یک اقدام اصلی در صفحه).
                val isCurrentPhase = phase.status == RoadmapPhaseStatus.CURRENT
                Button(
                    onClick = { onOpenLesson(phase.nextLessonId) },
                    shape = RoundedCornerShape(12.dp),
                    colors = if (isCurrentPhase) ButtonDefaults.buttonColors(
                        containerColor = phaseColor,
                        contentColor = colors.onPrimary
                    ) else ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        contentColor = phaseColor
                    ),
                    border = if (isCurrentPhase) null else androidx.compose.foundation.BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("roadmap_phase_continue_${phase.phaseIndex}")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "ادامه مطالعه از همین فاز",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.6f))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "ایستگاه‌های دقیق این فاز (${faDigits(phase.milestones.size)} قدم):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurfaceVariant
                    )
                    phase.milestones.forEach { milestone ->
                        RoadmapMilestoneRow(
                            milestone = milestone,
                            accent = phaseColor,
                            onOpenLesson = onOpenLesson
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoadmapMilestoneRow(
    milestone: RoadmapMilestoneView,
    accent: Color,
    onOpenLesson: (String) -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) RoadmapMilestoneRowMinimal(milestone = milestone, accent = accent, onOpenLesson = onOpenLesson) else RoadmapMilestoneRowClassic(milestone = milestone, accent = accent, onOpenLesson = onOpenLesson)
}

@Composable
private fun RoadmapMilestoneRowClassic(
    milestone: RoadmapMilestoneView,
    accent: Color,
    onOpenLesson: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = { milestone.nextLessonId?.let(onOpenLesson) },
        shape = RoundedCornerShape(12.dp),
        color = when {
            milestone.isCurrent -> accent.copy(alpha = 0.14f)
            milestone.isDone -> CalmSuccess.copy(alpha = 0.08f)
            else -> colors.surfaceVariant.copy(alpha = 0.45f)
        },
        border = if (milestone.isCurrent) BorderStroke(1.dp, accent.copy(alpha = 0.6f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("roadmap_milestone_${milestone.stepNumber}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (milestone.isDone) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "تکمیل‌شده",
                    tint = CalmSuccess,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Surface(
                    shape = CircleShape,
                    color = if (milestone.isCurrent) accent else colors.surface,
                    modifier = Modifier.size(22.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = faDigits(milestone.stepNumber),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (milestone.isCurrent) Color.White else colors.onSurfaceVariant
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = milestone.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (milestone.isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${faDigits(milestone.doneLessons)} از ${faDigits(milestone.totalLessons)} درس" +
                        (milestone.nextLessonTitle?.let { " • بعدی: $it" } ?: ""),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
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

@Composable
private fun RoadmapMilestoneRowMinimal(
    milestone: RoadmapMilestoneView,
    accent: Color,
    onOpenLesson: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = { milestone.nextLessonId?.let(onOpenLesson) },
        shape = RoundedCornerShape(12.dp),
        color = when {
            milestone.isCurrent -> accent.copy(alpha = 0.14f)
            milestone.isDone -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            else -> colors.surfaceVariant.copy(alpha = 0.45f)
        },
        border = if (milestone.isCurrent) BorderStroke(1.dp, accent.copy(alpha = 0.6f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("roadmap_milestone_${milestone.stepNumber}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (milestone.isDone) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "تکمیل‌شده",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Surface(
                    shape = CircleShape,
                    color = if (milestone.isCurrent) accent else colors.surface,
                    modifier = Modifier.size(22.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = faDigits(milestone.stepNumber),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (milestone.isCurrent) colors.onPrimary else colors.onSurfaceVariant
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = milestone.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (milestone.isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${faDigits(milestone.doneLessons)} از ${faDigits(milestone.totalLessons)} درس" +
                        (milestone.nextLessonTitle?.let { " • بعدی: $it" } ?: ""),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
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

/**
 * بخش ۳: برنامهٔ ۷ روزهٔ هفته (شنبه تا جمعه) + توزیع هوشمند ضرایب کنکور و نهایی ۱۴۰۶
 */
internal fun LazyListScope.weeklyAndCoefficientsSectionItems(
    plan: MasterSmartPlan,
    examResults: List<com.example.data.firebase.CloudExamResult>,
    onOpenLesson: (String) -> Unit,
    onOpenExamArchive: () -> Unit,
    onOpenShamsiCalendar: () -> Unit
) {
    if (com.example.ui.theme.UiStyleState.minimal) this.weeklyAndCoefficientsSectionItemsMinimal(plan = plan, examResults = examResults, onOpenLesson = onOpenLesson, onOpenExamArchive = onOpenExamArchive, onOpenShamsiCalendar = onOpenShamsiCalendar) else this.weeklyAndCoefficientsSectionItemsClassic(plan = plan, examResults = examResults, onOpenLesson = onOpenLesson, onOpenExamArchive = onOpenExamArchive, onOpenShamsiCalendar = onOpenShamsiCalendar)
}

private fun LazyListScope.weeklyAndCoefficientsSectionItemsClassic(
    plan: MasterSmartPlan,
    examResults: List<com.example.data.firebase.CloudExamResult>,
    onOpenLesson: (String) -> Unit,
    onOpenExamArchive: () -> Unit,
    onOpenShamsiCalendar: () -> Unit
) {
    item(key = "weekly_matrix_card") {
        WeeklyInteractiveScheduleCard(
            plan = plan,
            onOpenLesson = onOpenLesson,
            onOpenExamArchive = onOpenExamArchive,
            onOpenShamsiCalendar = onOpenShamsiCalendar
        )
        Spacer(Modifier.height(14.dp))
    }

    item(key = "taraz_1406_estimator") {
        Taraz1406EstimatorCard(examResults = examResults)
        Spacer(Modifier.height(14.dp))
    }

    item(key = "weekly_coefficients_header") {
        Column(modifier = Modifier.padding(horizontal = ScreenPadding)) {
            Text(
                text = "توزیع هوشمند زمان هفتگی بر اساس ضرایب ۱۴۰۶",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "محاسبه‌شده با ضرایب واقعی کنکور انسانی، امتحانات نهایی و نقاط ضعف انتخابی تو",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(8.dp))
    }

    items(plan.subjectAllocations, key = { "alloc_${it.subjectId}" }) { alloc ->
        SubjectAllocationBarRow(alloc = alloc)
    }
}

private fun LazyListScope.weeklyAndCoefficientsSectionItemsMinimal(
    plan: MasterSmartPlan,
    examResults: List<com.example.data.firebase.CloudExamResult>,
    onOpenLesson: (String) -> Unit,
    onOpenExamArchive: () -> Unit,
    onOpenShamsiCalendar: () -> Unit
) {
    item(key = "weekly_matrix_card") {
        WeeklyInteractiveScheduleCard(
            plan = plan,
            onOpenLesson = onOpenLesson,
            onOpenExamArchive = onOpenExamArchive,
            onOpenShamsiCalendar = onOpenShamsiCalendar
        )
        Spacer(Modifier.height(14.dp))
    }

    item(key = "taraz_1406_estimator") {
        Taraz1406EstimatorCard(examResults = examResults)
        Spacer(Modifier.height(14.dp))
    }

    item(key = "weekly_coefficients_header") {
        Column(modifier = Modifier.padding(horizontal = ScreenPadding)) {
            Text(
                text = "توزیع هوشمند زمان هفتگی بر اساس ضرایب ۱۴۰۶",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "محاسبه‌شده با ضرایب واقعی کنکور انسانی، امتحانات نهایی و نقاط ضعف انتخابی تو",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(8.dp))
    }

    items(plan.subjectAllocations, key = { "alloc_${it.subjectId}" }) { alloc ->
        SubjectAllocationBarRow(alloc = alloc)
    }
}

@Composable
private fun WeeklyInteractiveScheduleCard(
    plan: MasterSmartPlan,
    onOpenLesson: (String) -> Unit,
    onOpenExamArchive: () -> Unit,
    onOpenShamsiCalendar: () -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) WeeklyInteractiveScheduleCardMinimal(plan = plan, onOpenLesson = onOpenLesson, onOpenExamArchive = onOpenExamArchive, onOpenShamsiCalendar = onOpenShamsiCalendar) else WeeklyInteractiveScheduleCardClassic(plan = plan, onOpenLesson = onOpenLesson, onOpenExamArchive = onOpenExamArchive, onOpenShamsiCalendar = onOpenShamsiCalendar)
}

@Composable
private fun WeeklyInteractiveScheduleCardClassic(
    plan: MasterSmartPlan,
    onOpenLesson: (String) -> Unit,
    onOpenExamArchive: () -> Unit,
    onOpenShamsiCalendar: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var selectedDay by remember(plan.todayDayIndex) { mutableIntStateOf(plan.todayDayIndex) }
    val dayPlan = plan.weeklySchedules.getOrElse(selectedDay) { plan.todaySchedule }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // انتخابگر افقی ۷ روز هفته
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            plan.weeklySchedules.forEach { d ->
                val isSelected = d.dayIndex == selectedDay
                val isToday = d.dayIndex == plan.todayDayIndex
                Surface(
                    onClick = { selectedDay = d.dayIndex },
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        isSelected -> colors.primary
                        isToday -> colors.primaryContainer
                        else -> colors.surface
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) colors.primary else colors.outlineVariant
                    ),
                    modifier = Modifier.testTag("weekly_day_chip_${d.dayIndex}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = if (isToday) "${d.dayName} (امروز)" else d.dayName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) colors.onPrimary else colors.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${faDigits(d.totalStudyMinutes / 60)} س • ${faDigits(d.totalRecommendedTests)} تست",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) colors.onPrimary.copy(alpha = 0.85f) else colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // خلاصه و بلوک‌های روز انتخاب‌شده
        CalmCard(
            accentBorder = colors.primary,
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "برنامهٔ ${dayPlan.dayName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onSurface
                    )
                    Text(
                        text = dayPlan.focusTheme,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = "${faDigits(dayPlan.totalRecommendedTests)} تست",
                    color = colors.primary
                )
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.6f))
            Spacer(Modifier.height(8.dp))

            dayPlan.slots.filter { it.kind != SmartBlockKind.SHORT_BREAK }.forEachIndexed { idx, slot ->
                if (idx > 0) Spacer(Modifier.height(8.dp))
                val subColor = SubjectCatalog.getSubjectById(slot.subjectId).color
                Surface(
                    onClick = {
                        when {
                            slot.lessonId != null -> onOpenLesson(slot.lessonId)
                            slot.kind == SmartBlockKind.MOCK_AND_ANALYSIS || slot.kind == SmartBlockKind.TIMED_TEST -> onOpenExamArchive()
                            else -> onOpenShamsiCalendar()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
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
                                text = "${slot.startClock} – ${slot.endClock} • ${slot.kind.label}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = subColor
                            )
                            Text(
                                text = slot.title,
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
                onClick = onOpenShamsiCalendar,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("باز کردن تقویم رسمی شمسی + تایمر پومودورو", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WeeklyInteractiveScheduleCardMinimal(
    plan: MasterSmartPlan,
    onOpenLesson: (String) -> Unit,
    onOpenExamArchive: () -> Unit,
    onOpenShamsiCalendar: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var selectedDay by remember(plan.todayDayIndex) { mutableIntStateOf(plan.todayDayIndex) }
    val dayPlan = plan.weeklySchedules.getOrElse(selectedDay) { plan.todaySchedule }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // انتخابگر افقی ۷ روز هفته
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            plan.weeklySchedules.forEach { d ->
                val isSelected = d.dayIndex == selectedDay
                val isToday = d.dayIndex == plan.todayDayIndex
                Surface(
                    onClick = { selectedDay = d.dayIndex },
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        isSelected -> colors.primary
                        isToday -> colors.primaryContainer
                        else -> colors.surface
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) colors.primary else colors.outlineVariant
                    ),
                    modifier = Modifier.testTag("weekly_day_chip_${d.dayIndex}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = if (isToday) "${d.dayName} (امروز)" else d.dayName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) colors.onPrimary else colors.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${faDigits(d.totalStudyMinutes / 60)} س • ${faDigits(d.totalRecommendedTests)} تست",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) colors.onPrimary.copy(alpha = 0.85f) else colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // خلاصه و بلوک‌های روز انتخاب‌شده
        CalmCard(
            accentBorder = colors.primary,
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "برنامهٔ ${dayPlan.dayName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    Text(
                        text = dayPlan.focusTheme,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = "${faDigits(dayPlan.totalRecommendedTests)} تست",
                    color = colors.primary
                )
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.6f))
            Spacer(Modifier.height(8.dp))

            dayPlan.slots.filter { it.kind != SmartBlockKind.SHORT_BREAK }.forEachIndexed { idx, slot ->
                if (idx > 0) Spacer(Modifier.height(8.dp))
                val subColor = MaterialTheme.colorScheme.primary
                Surface(
                    onClick = {
                        when {
                            slot.lessonId != null -> onOpenLesson(slot.lessonId)
                            slot.kind == SmartBlockKind.MOCK_AND_ANALYSIS || slot.kind == SmartBlockKind.TIMED_TEST -> onOpenExamArchive()
                            else -> onOpenShamsiCalendar()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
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
                                text = "${slot.startClock} – ${slot.endClock} • ${slot.kind.label}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = subColor
                            )
                            Text(
                                text = slot.title,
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
                onClick = onOpenShamsiCalendar,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("باز کردن تقویم رسمی شمسی + تایمر پومودورو", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SubjectAllocationBarRow(alloc: SubjectTimeAllocation) {
    if (com.example.ui.theme.isMinimalUi()) SubjectAllocationBarRowMinimal(alloc = alloc) else SubjectAllocationBarRowClassic(alloc = alloc)
}

@Composable
private fun SubjectAllocationBarRowClassic(alloc: SubjectTimeAllocation) {
    val colors = MaterialTheme.colorScheme
    val subColor = SubjectCatalog.getSubjectById(alloc.subjectId).color
    val hours = alloc.weeklyMinutes / 60
    val mins = alloc.weeklyMinutes % 60
    val timeLabel = if (hours > 0 && mins > 0) "${faDigits(hours)} ساعت و ${faDigits(mins)} د"
    else if (hours > 0) "${faDigits(hours)} ساعت"
    else "${faDigits(mins)} دقیقه"

    CalmCard(
        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SubjectSvgBadge(subjectId = alloc.subjectId, size = 36.dp, iconSize = 18.dp)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = alloc.subjectTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        if (alloc.isWeakBoosted) {
                            StatusPill(
                                text = "+۴۰٪ تقویت ضعف",
                                color = Color(0xFFDC2626)
                            )
                        }
                    }
                    Text(
                        text = "$timeLabel (${faDigits(alloc.sharePercent)}٪)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = subColor
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = alloc.coefficientNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                ThinProgress(
                    fraction = (alloc.sharePercent / 25f).coerceIn(0.08f, 1f),
                    height = 5.dp,
                    barColor = subColor
                )
            }
        }
    }
}

@Composable
private fun SubjectAllocationBarRowMinimal(alloc: SubjectTimeAllocation) {
    val colors = MaterialTheme.colorScheme
    val subColor = MaterialTheme.colorScheme.primary
    val hours = alloc.weeklyMinutes / 60
    val mins = alloc.weeklyMinutes % 60
    val timeLabel = if (hours > 0 && mins > 0) "${faDigits(hours)} ساعت و ${faDigits(mins)} د"
    else if (hours > 0) "${faDigits(hours)} ساعت"
    else "${faDigits(mins)} دقیقه"

    CalmCard(
        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SubjectSvgBadge(subjectId = alloc.subjectId, size = 36.dp, iconSize = 18.dp)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = alloc.subjectTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        if (alloc.isWeakBoosted) {
                            StatusPill(
                                text = "+۴۰٪ تقویت ضعف",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = "$timeLabel (${faDigits(alloc.sharePercent)}٪)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = subColor
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = alloc.coefficientNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                ThinProgress(
                    fraction = (alloc.sharePercent / 25f).coerceIn(0.08f, 1f),
                    height = 5.dp,
                    barColor = subColor
                )
            }
        }
    }
}
