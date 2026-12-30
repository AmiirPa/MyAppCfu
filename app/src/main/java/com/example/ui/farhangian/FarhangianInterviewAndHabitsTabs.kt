package com.example.ui.farhangian

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.farhangian.FarhangianPowerData
import com.example.data.farhangian.FarhangianPowerSnapshot
import com.example.data.farhangian.InterviewCategory
import com.example.data.farhangian.PowerHabit
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.reading.ArabicAwareText as Text
import kotlinx.coroutines.delay

@Composable
internal fun FarhangianInterviewTab(
    snapshot: FarhangianPowerSnapshot,
    onToggleMastered: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var selectedCat by remember { mutableStateOf<InterviewCategory?>(null) }
    var activeTimerId by remember { mutableStateOf<String?>(null) }
    var timerSeconds by remember { mutableIntStateOf(60) }
    var expandedId by remember { mutableStateOf<String?>("iv1") }

    LaunchedEffect(activeTimerId) {
        if (activeTimerId == null) return@LaunchedEffect
        timerSeconds = 60
        while (activeTimerId != null && timerSeconds > 0) {
            delay(1_000L)
            timerSeconds -= 1
        }
        if (timerSeconds == 0) activeTimerId = null
    }

    val filtered = remember(selectedCat) {
        selectedCat?.let { cat -> FarhangianPowerData.interviewQuestions.filter { it.category == cat } }
            ?: FarhangianPowerData.interviewQuestions
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CalmCard(tonal = true, accentBorder = colors.primary.copy(alpha = 0.4f), contentPadding = PaddingValues(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("شبیه‌ساز مصاحبه و تدریس ۵ دقیقه‌ای", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StatusPill(text = "${faDigits(snapshot.masteredInterviewIds.size)} از ${faDigits(FarhangianPowerData.interviewQuestions.size)} تسلط", color = CalmSuccess)
            }
            Spacer(Modifier.height(4.dp))
            Text("روی هر سؤال بزن، جواب ردکننده را ببین، تایمر ۶۰ ثانیه‌ای را بزن و با صدای بلند جواب طلایی را تمرین کن!", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCat == null,
                onClick = { selectedCat = null },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.heightIn(min = 48.dp),
                label = { Text("همه (${faDigits(FarhangianPowerData.interviewQuestions.size)})", maxLines = 1, softWrap = false) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = colors.primary, selectedLabelColor = colors.onPrimary)
            )
            InterviewCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCat == cat,
                    onClick = { selectedCat = cat },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                    label = { Text(cat.label, maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = colors.primary, selectedLabelColor = colors.onPrimary)
                )
            }
        }

        filtered.forEach { q ->
            val mastered = snapshot.masteredInterviewIds.contains(q.id)
            val expanded = expandedId == q.id
            val timingThis = activeTimerId == q.id
            CalmCard(
                onClick = { expandedId = if (expanded) null else q.id },
                accentBorder = if (mastered) CalmSuccess.copy(alpha = 0.55f) else colors.outlineVariant.copy(alpha = 0.45f),
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.testTag("interview_q_${q.id}")
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = if (mastered) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                        contentDescription = if (mastered) "مسلط شده" else "تمرین نشده",
                        tint = if (mastered) CalmSuccess else colors.outline,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(Modifier.weight(1f)) {
                        Text(q.category.label, style = MaterialTheme.typography.labelSmall, color = colors.primary, fontWeight = FontWeight.Bold)
                        Text(q.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onSurface)
                    }
                }
                AnimatedVisibility(visible = expanded) {
                    Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(color = colors.errorContainer.copy(alpha = 0.65f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(10.dp)) {
                                Text("✗ جواب ردکننده (این را نگو!)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.error)
                                Text(q.trapAnswer, style = MaterialTheme.typography.bodySmall, color = colors.onErrorContainer)
                            }
                        }
                        Surface(color = CalmSuccess.copy(alpha = 0.14f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(10.dp)) {
                                Text("✓ جواب طلایی قبولی", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = CalmSuccess)
                                Text(q.goldenAnswer, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                            }
                        }
                        Text("زبان بدن و لحن: ${q.bodyLanguageTip}", style = MaterialTheme.typography.bodySmall, color = colors.tertiary, fontWeight = FontWeight.SemiBold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { activeTimerId = if (timingThis) null else q.id },
                                shape = androidx.compose.foundation.shape.CircleShape,
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Icon(if (timingThis) Icons.Filled.Pause else Icons.Outlined.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (timingThis) "توقف (${faDigits(timerSeconds)}ث)" else "تمرین ۶۰ ثانیه‌ای")
                            }
                            Button(
                                onClick = { onToggleMastered(q.id) },
                                shape = androidx.compose.foundation.shape.CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = if (mastered) CalmSuccess else colors.primary),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text(if (mastered) "بلدم ✓" else "تمرین کردم (+۱۵)")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun FarhangianHabitsTab(
    snapshot: FarhangianPowerSnapshot,
    onToggleHabit: (PowerHabit) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val (rankTitle, nextTarget) = snapshot.rankInfo
    val xpFrac by animateFloatAsState(
        targetValue = (snapshot.totalXp.toFloat() / nextTarget.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "xp_bar"
    )
    val doneToday = snapshot.completedHabitsToday.size
    val totalHabits = FarhangianPowerData.habits.size

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Animated Rank + XP + Streak Hero
        CalmCard(
            tonal = true,
            accentBorder = colors.primary.copy(alpha = 0.45f),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.testTag("farhangian_habits_hero")
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("رتبه فعلی تو:", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                    Text(rankTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.primary)
                }
                Surface(color = colors.tertiaryContainer, shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.LocalFireDepartment, contentDescription = "پیوستگی روزانه", tint = colors.tertiary, modifier = Modifier.size(18.dp))
                        Text("${faDigits(snapshot.streakDays)} روز", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onTertiaryContainer)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Canvas(Modifier.fillMaxWidth().height(16.dp)) {
                drawRoundRect(colors.surfaceContainerHighest, Offset.Zero, Size(size.width, size.height), CornerRadius(8f, 8f))
                drawRoundRect(colors.primary, Offset.Zero, Size(size.width * xpFrac, size.height), CornerRadius(8f, 8f))
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${faDigits(snapshot.totalXp)} امتیاز XP", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.primary)
                Text("امروز: ${faDigits(doneToday)} از ${faDigits(totalHabits)} عادت", style = MaterialTheme.typography.labelLarge, color = CalmSuccess, fontWeight = FontWeight.Bold)
            }
        }

        // Daily Checklist
        Text("تعهدِ آهنین امروز (تیک بزن و امتیاز بگیر!)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
        FarhangianPowerData.habits.forEach { habit ->
            val checked = snapshot.completedHabitsToday.contains(habit.id)
            Surface(
                onClick = { onToggleHabit(habit) },
                shape = RoundedCornerShape(14.dp),
                color = if (checked) CalmSuccess.copy(alpha = 0.14f) else colors.surfaceContainerLow,
                border = BorderStroke(hairline(), if (checked) CalmSuccess.copy(alpha = 0.55f) else colors.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("habit_${habit.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggleHabit(habit) }
                    )
                    Spacer(Modifier.width(4.dp))
                    Column(Modifier.weight(1f)) {
                        Text(habit.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                        Text(habit.durationLabel, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                    StatusPill(text = "+${faDigits(habit.xpReward)}", color = if (checked) CalmSuccess else colors.primary)
                }
            }
        }
    }
}
