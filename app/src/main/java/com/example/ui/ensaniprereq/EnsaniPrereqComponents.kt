package com.example.ui.ensaniprereq

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ensaniprereq.EnsaniPrereqCatalog
import com.example.data.ensaniprereq.EnsaniPrereqStage
import com.example.data.ensaniprereq.EnsaniStartDay
import com.example.data.ensaniprereq.PrereqPhase
import com.example.data.ensaniprereq.PrereqTopic
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ThinProgress
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text

/**
 * ردیف آرام ورود به «پیش‌نیازهای شروع از دهم انسانی» برای استفاده درون GroupCard.
 */
@Composable
fun EnsaniPrereqGroupRow(
    onOpen: (PrereqPhase?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current.applicationContext
    val doneCount by androidx.compose.runtime.produceState(0, context) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                context.getSharedPreferences("ensani_prereq_prefs", 0)
                    .getStringSet("done_topics", emptySet()).orEmpty().size
            }.getOrDefault(0)
        }
    }
    val totalTopics = remember { EnsaniPrereqCatalog.totalTopicsCount }
    val tint = readableAccent(MaterialTheme.colorScheme.tertiary)

    com.example.ui.calm.GroupRow(
        title = "پیش‌نیازهای پایهٔ دهم",
        subtitle = "نقشهٔ ترتیبی پیش‌نیازها و برنامهٔ شروع ۱۴روزه",
        icon = Icons.Outlined.School,
        tint = tint,
        trailingText = "${faDigits(doneCount)}/${faDigits(totalTopics)}",
        onClick = { onOpen(null) },
        modifier = modifier.testTag("ensani_prereq_hero_banner")
    )
}

/**
 * کارت آرام ورود به بخش «پیش‌نیازهای شروع از دهم انسانی»
 */
@Composable
fun EnsaniPrereqHeroBanner(
    onOpen: (PrereqPhase?) -> Unit,
    modifier: Modifier = Modifier
) {
    com.example.ui.calm.GroupCard(modifier = modifier) {
        EnsaniPrereqGroupRow(onOpen = onOpen)
    }
}

@Composable
internal fun TimelineStageCard(
    stage: EnsaniPrereqStage,
    doneTopicsInStage: Int,
    isLast: Boolean,
    onOpenStage: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val total = stage.topics.size
    val isComplete = total > 0 && doneTopicsInStage >= total
    val stageColor = if (isComplete) CalmSuccess else readableAccent(Color(stage.colorHex))
    val frac = if (total == 0) 0f else doneTopicsInStage.toFloat() / total

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        // Vertical timeline rail with circular numbered node
        Column(
            modifier = Modifier
                .width(42.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isComplete) CalmSuccess else stageColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                if (isComplete) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "تکمیل‌شده",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(
                        text = faDigits(stage.order),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = stageColor
                    )
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .weight(1f)
                        .padding(vertical = 4.dp)
                        .background(
                            color = if (isComplete) CalmSuccess.copy(alpha = 0.5f) else colors.outlineVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(4.dp)
                        )
                )
            }
        }
        Spacer(Modifier.width(6.dp))
        CalmCard(
            onClick = onOpenStage,
            accentBorder = stageColor.copy(alpha = if (isComplete) 0.5f else 0.28f),
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 10.dp)
                .testTag("ensani_stage_${stage.order}")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        StatusPill(text = stage.phase.shortLabel, color = stageColor)
                        StatusPill(text = stage.estimatedDaysLabel, color = colors.secondary)
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "باز کردن گام",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = stage.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stage.whyMandatory,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    stage.targetSubjects.forEach { subj ->
                        Surface(
                            color = colors.surfaceContainerHighest,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = subj,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThinProgress(
                        fraction = frac,
                        height = 5.dp,
                        barColor = stageColor,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${faDigits(doneTopicsInStage)} از ${faDigits(total)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = stageColor
                    )
                }
            }
        }
    }
}

@Composable
internal fun PrereqTopicCard(
    topic: PrereqTopic,
    stageColor: Color,
    isDone: Boolean,
    isExpanded: Boolean,
    pickedOption: Int?,
    onToggleExpand: () -> Unit,
    onToggleDone: () -> Unit,
    onPickOption: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val borderColor = when {
        isDone -> CalmSuccess.copy(alpha = 0.55f)
        isExpanded -> stageColor.copy(alpha = 0.55f)
        else -> colors.outlineVariant.copy(alpha = 0.45f)
    }

    CalmCard(
        accentBorder = borderColor,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prereq_topic_${topic.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row (always visible, generous touch target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isDone) CalmSuccess else stageColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDone) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "تکمیل‌شده", tint = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Text(topic.code, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = stageColor)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    Text(
                        text = "${topic.sourceGrade}  ←  ${topic.feedsIntoGrade10}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (isExpanded) "بستن درس" else "باز کردن درس",
                    tint = colors.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Explanation
                    Text(
                        text = topic.simpleExplanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface
                    )

                    // Golden Formula Box
                    Surface(
                        color = stageColor.copy(alpha = 0.10f),
                        border = BorderStroke(hairline(), stageColor.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = stageColor, modifier = Modifier.size(18.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("فرمول / کلید طلایی", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = stageColor)
                                Text(topic.goldenFormula, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.onSurface)
                            }
                        }
                    }

                    // Worked Example Box
                    Surface(
                        color = colors.surfaceContainerLow,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                                Text("مثال حل‌شده", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.primary)
                            }
                            Text(topic.workedExampleTitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                            topic.workedExampleSteps.forEachIndexed { idx, step ->
                                Text(
                                    text = "${faDigits(idx + 1)}) $step",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Common Trap Box
                    Surface(
                        color = colors.errorContainer.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = colors.error, modifier = Modifier.size(18.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("دام پرتکرار", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.error)
                                Text(topic.commonTrap, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                            }
                        }
                    }

                    // Interactive Self-Check
                    Surface(
                        color = colors.surfaceContainerHighest.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("تست سنجش تسلط", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.secondary)
                            Text(topic.checkQuestion, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                            topic.checkOptions.forEachIndexed { idx, opt ->
                                val isPicked = pickedOption == idx
                                val isCorrectOpt = idx == topic.checkCorrectIndex
                                val optBg = when {
                                    pickedOption == null -> colors.surface
                                    isCorrectOpt -> CalmSuccess.copy(alpha = 0.16f)
                                    isPicked && !isCorrectOpt -> colors.error.copy(alpha = 0.14f)
                                    else -> colors.surface.copy(alpha = 0.6f)
                                }
                                val optBorder = when {
                                    pickedOption == null -> colors.outlineVariant.copy(alpha = 0.6f)
                                    isCorrectOpt -> CalmSuccess
                                    isPicked && !isCorrectOpt -> colors.error
                                    else -> colors.outlineVariant.copy(alpha = 0.3f)
                                }
                                Surface(
                                    onClick = { onPickOption(idx) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = optBg,
                                    border = BorderStroke(hairline(), optBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "${faDigits(idx + 1)}.",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (pickedOption != null && isCorrectOpt) CalmSuccess else colors.onSurfaceVariant
                                        )
                                        Text(opt, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                                    }
                                }
                            }
                            if (pickedOption != null) {
                                val ok = pickedOption == topic.checkCorrectIndex
                                Text(
                                    text = (if (ok) "عالی! کاملاً درست است. " else "دقت کن: ") + topic.checkWhy,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (ok) CalmSuccess else colors.error
                                )
                            }
                        }
                    }

                    // Complete Toggle Button
                    if (isDone) {
                        OutlinedButton(
                            onClick = onToggleDone,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = androidx.compose.foundation.shape.CircleShape
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CalmSuccess, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تکمیل شده · لغو نشان")
                        }
                    } else {
                        Button(
                            onClick = onToggleDone,
                            colors = ButtonDefaults.buttonColors(containerColor = stageColor),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = androidx.compose.foundation.shape.CircleShape
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("یاد گرفتم · ثبت تکمیل")
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun Plan14DayCard(
    day: EnsaniStartDay,
    onJumpToStage: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    CalmCard(
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = colors.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("روز", style = MaterialTheme.typography.labelSmall, color = colors.onPrimaryContainer)
                    Text(faDigits(day.day), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onPrimaryContainer)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(day.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onSurface)
                Text(day.focusTask, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = colors.primary, modifier = Modifier.size(14.dp))
                    Text("حدود ${faDigits(day.minutes)} دقیقه", style = MaterialTheme.typography.labelSmall, color = colors.primary, fontWeight = FontWeight.SemiBold)
                    day.stageOrders.forEach { order ->
                        Surface(
                            onClick = { onJumpToStage(order) },
                            color = colors.secondaryContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text("گام ${faDigits(order)}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.onSecondaryContainer)
                            }
                        }
                    }
                }
            }
        }
    }
}
