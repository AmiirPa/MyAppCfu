package com.example.ui.zeroacademy

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.zeroacademy.ZeroFivePillarPlanData
import com.example.data.zeroacademy.ZeroFivePillarPlanSnapshot
import com.example.data.zeroacademy.ZeroPillar
import com.example.data.zeroacademy.ZeroPlanStep
import com.example.data.zeroacademy.ZeroQuickCheck
import com.example.data.zeroacademy.zeroFivePillarPlanStoreFor
import com.example.ui.calm.BackHeader
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.GroupRow
import com.example.ui.calm.PrimaryAction
import com.example.ui.calm.ProgressRing
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ThinProgress
import com.example.ui.calm.ds.contrastOn
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text

@Composable
fun ZeroFivePillarPlanGroupRow(
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = remember(context) { zeroFivePillarPlanStoreFor(context) }
    val snap by store.snapshot.collectAsStateWithLifecycle()
    val accent = MaterialTheme.colorScheme.primary
    GroupRow(
        title = "نقشه راه ۸ هفته‌ای (۵ درس از صفر)",
        subtitle = "برنامه روزانه ریاضی، فنون، عروض، عربی و انگلیسی با تمرین ساده",
        icon = Icons.Outlined.Route,
        tint = accent,
        trailingText = "${faDigits(snap.totalDoneCount)}/${faDigits(snap.totalStepsCount)}",
        onClick = onOpen,
        modifier = modifier.testTag("zero_five_pillar_plan_row")
    )
}

private enum class PlanViewMode(val label: String) {
    BY_WEEK("هفته به هفته"),
    BY_PILLAR("مسیر هر درس")
}

@Composable
fun ZeroFivePillarPlanScreen(
    onBack: () -> Unit,
    onOpenModule: (String) -> Unit
) {
    val context = LocalContext.current
    val store = remember(context) { zeroFivePillarPlanStoreFor(context) }
    val snap by store.snapshot.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme

    var viewMode by rememberSaveable { mutableStateOf(PlanViewMode.BY_WEEK) }
    var selectedWeek by rememberSaveable { mutableIntStateOf(1) }
    var selectedPillarId by rememberSaveable { mutableStateOf(ZeroPillar.MATH.id) }
    val selectedPillar = remember(selectedPillarId) {
        ZeroPillar.entries.firstOrNull { it.id == selectedPillarId } ?: ZeroPillar.MATH
    }
    var expandedStepId by rememberSaveable { mutableStateOf<String?>(null) }
    val drillPicks = remember { mutableStateMapOf<String, Int>() }

    val nextStep = remember(snap.completedStepIds) {
        ZeroFivePillarPlanData.allSteps.firstOrNull { !snap.isStepDone(it.id) }
            ?: ZeroFivePillarPlanData.allSteps.firstOrNull()
    }
    val visibleSteps = remember(viewMode, selectedWeek, selectedPillar) {
        if (viewMode == PlanViewMode.BY_WEEK) ZeroFivePillarPlanData.stepsForWeek(selectedWeek)
        else ZeroFivePillarPlanData.stepsForPillar(selectedPillar)
    }
    val weekMeta = remember(selectedWeek) {
        ZeroFivePillarPlanData.weeks.firstOrNull { it.week == selectedWeek }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("zero_five_pillar_plan_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "hdr") {
            BackHeader(
                title = "نقشه راه ۵ درس از صفر",
                subtitle = "۸ هفته · ۴۰ گام کوتاه با تمرین‌های پایه و خیلی ساده",
                onBack = onBack
            )
        }

        item(key = "hero") {
            PlanHeroCard(
                snap = snap,
                nextStep = nextStep,
                onJumpToNext = { step ->
                    viewMode = PlanViewMode.BY_WEEK
                    selectedWeek = step.week
                    expandedStepId = step.id
                },
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
            )
        }

        item(key = "mode_switch") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlanViewMode.entries.forEach { mode ->
                    val selected = viewMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = { viewMode = mode; expandedStepId = null },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("plan_mode_${mode.name.lowercase()}"),
                        label = {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = mode.label,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary
                        )
                    )
                }
            }
        }

        if (viewMode == PlanViewMode.BY_WEEK) {
            item(key = "week_chips") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = ScreenPadding, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ZeroFivePillarPlanData.weeks.forEach { meta ->
                        val selected = selectedWeek == meta.week
                        val done = snap.weekDoneCount(meta.week)
                        FilterChip(
                            selected = selected,
                            onClick = { selectedWeek = meta.week; expandedStepId = null },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("plan_week_chip_${meta.week}"),
                            label = {
                                Text(
                                    text = "هفته ${faDigits(meta.week)} (${faDigits(done)}/۵)",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary
                            )
                        )
                    }
                }
            }

            if (weekMeta != null) {
                item(key = "week_summary") {
                    CalmCard(
                        tonal = true,
                        accentBorder = colors.primary.copy(alpha = 0.28f),
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp)
                    ) {
                        StatusPill(text = "هدف این هفته", color = colors.primary)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = weekMeta.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = weekMeta.focusSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceContainerHighest.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = weekMeta.reviewGoal,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = colors.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        } else {
            item(key = "pillar_chips") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = ScreenPadding, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ZeroPillar.entries.forEach { pillar ->
                        val selected = selectedPillar == pillar
                        val accent = readableAccent(pillar.track.accentColor)
                        val done = snap.pillarDoneCount(pillar)
                        FilterChip(
                            selected = selected,
                            onClick = { selectedPillarId = pillar.id; expandedStepId = null },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("plan_pillar_chip_${pillar.id}"),
                            label = {
                                Text(
                                    text = "${pillar.shortTitle} (${faDigits(done)}/۸)",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor = contrastOn(accent)
                            )
                        )
                    }
                }
            }
        }

        items(visibleSteps, key = { it.id }) { step ->
            val isDone = snap.isStepDone(step.id)
            val expanded = expandedStepId == step.id
            PlanStepCard(
                step = step,
                viewMode = viewMode,
                isDone = isDone,
                expanded = expanded,
                snap = snap,
                drillPicks = drillPicks,
                onToggleExpand = { expandedStepId = if (expanded) null else step.id },
                onToggleDone = { store.toggleStepCompleted(step.id) },
                onPickDrill = { idx, opt ->
                    val key = "${step.id}:$idx"
                    drillPicks[key] = opt
                    if (opt == step.starterDrills[idx].correctIndex) {
                        store.recordDrillPassed(step.id, idx)
                    }
                },
                onOpenModule = { onOpenModule(step.moduleId) },
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun PlanHeroCard(
    snap: ZeroFivePillarPlanSnapshot,
    nextStep: ZeroPlanStep?,
    onJumpToNext: (ZeroPlanStep) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent = colors.primary
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(hairline(), accent.copy(alpha = 0.25f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Box {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(22.dp))
            ) {
                val path = Path().apply {
                    moveTo(0f, size.height * 0.78f)
                    cubicTo(
                        size.width * 0.28f, size.height * 0.65f,
                        size.width * 0.55f, size.height * 0.35f,
                        size.width, size.height * 0.18f
                    )
                }
                drawPath(
                    path = path,
                    color = accent.copy(alpha = 0.11f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                drawCircle(
                    color = accent.copy(alpha = 0.08f),
                    radius = size.minDimension * 0.32f,
                    center = Offset(size.width * 0.9f, size.height * 0.2f)
                )
            }
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(text = "مسیر منظم از صفر مطلق", color = accent)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "ریاضی · فنون · عروض · عربی · انگلیسی",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${faDigits(snap.totalDoneCount)} از ${faDigits(snap.totalStepsCount)} گام انجام شده · روزانه ۲۰ تا ۳۰ دقیقه",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    ProgressRing(
                        fraction = snap.overallFraction,
                        size = 56.dp,
                        stroke = 5.dp,
                        label = "${faDigits((snap.overallFraction * 100).toInt())}٪",
                        barColor = accent
                    )
                }
                Spacer(Modifier.height(10.dp))
                ThinProgress(
                    fraction = snap.overallFraction,
                    height = 5.dp,
                    barColor = accent,
                    modifier = Modifier.fillMaxWidth()
                )
                if (nextStep != null) {
                    Spacer(Modifier.height(12.dp))
                    PrimaryAction(
                        text = "گام بعدی: هفته ${faDigits(nextStep.week)} · ${nextStep.pillar.shortTitle}",
                        icon = Icons.Filled.PlayArrow,
                        onClick = { onJumpToNext(nextStep) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("plan_jump_next_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanStepCard(
    step: ZeroPlanStep,
    viewMode: PlanViewMode,
    isDone: Boolean,
    expanded: Boolean,
    snap: ZeroFivePillarPlanSnapshot,
    drillPicks: Map<String, Int>,
    onToggleExpand: () -> Unit,
    onToggleDone: () -> Unit,
    onPickDrill: (Int, Int) -> Unit,
    onOpenModule: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent = readableAccent(step.pillar.track.accentColor)
    val badgeText = if (viewMode == PlanViewMode.BY_WEEK) {
        "${step.pillar.dayLabel} · ${step.pillar.shortTitle}"
    } else {
        "هفته ${faDigits(step.week)} · ${step.pillar.dayLabel}"
    }

    CalmCard(
        onClick = onToggleExpand,
        tonal = isDone,
        accentBorder = if (isDone) CalmSuccess.copy(alpha = 0.5f) else accent.copy(alpha = 0.25f),
        contentPadding = PaddingValues(14.dp),
        modifier = modifier.testTag("plan_step_card_${step.id}")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleDone,
                modifier = Modifier.testTag("plan_step_toggle_${step.id}")
            ) {
                Icon(
                    imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = if (isDone) "انجام‌شده" else "علامت انجام‌شدن",
                    tint = if (isDone) CalmSuccess else colors.outline,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(text = badgeText, color = accent)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${faDigits(step.estimatedMinutes)} دق",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = step.goal,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = if (expanded) "بستن جزئیات" else "باز کردن جزئیات",
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(spring(dampingRatio = 0.85f)) + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(hairline(), colors.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "کارهای امروز (به ترتیب):",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        step.actionItems.forEachIndexed { idx, action ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = faDigits(idx + 1),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accent
                                    )
                                }
                                Text(
                                    text = action,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurface
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "تمرین‌های بسیار ساده و فوری",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                step.starterDrills.forEachIndexed { idx, drill ->
                    val pickKey = "${step.id}:$idx"
                    ZeroStarterDrillCard(
                        index = idx,
                        check = drill,
                        selectedOption = drillPicks[pickKey],
                        previouslyPassed = snap.isDrillPassed(step.id, idx),
                        accent = accent,
                        tagPrefix = "plan_drill_${step.id}_$idx",
                        onPick = { opt -> onPickDrill(idx, opt) }
                    )
                }

                OutlinedButton(
                    onClick = onOpenModule,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("plan_open_module_${step.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "باز کردن آموزش کامل این گام در آکادمی",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun ZeroStarterDrillCard(
    index: Int,
    check: ZeroQuickCheck,
    selectedOption: Int?,
    previouslyPassed: Boolean,
    accent: Color,
    tagPrefix: String,
    onPick: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val answered = selectedOption != null
    val isCorrect = selectedOption == check.correctIndex

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(
            hairline(),
            when {
                answered && isCorrect -> CalmSuccess.copy(alpha = 0.6f)
                answered && !isCorrect -> colors.error.copy(alpha = 0.5f)
                previouslyPassed -> CalmSuccess.copy(alpha = 0.35f)
                else -> colors.outlineVariant.copy(alpha = 0.5f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "تمرین ${faDigits(index + 1)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                if (previouslyPassed && !answered) {
                    StatusPill(text = "قبلاً درست زدی", color = CalmSuccess)
                }
            }
            Text(
                text = check.question,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface
            )
            check.options.forEachIndexed { optIdx, optText ->
                val isPicked = selectedOption == optIdx
                val isRightOption = optIdx == check.correctIndex
                val bg = when {
                    answered && isRightOption -> CalmSuccess.copy(alpha = 0.14f)
                    answered && isPicked && !isRightOption -> colors.errorContainer.copy(alpha = 0.75f)
                    else -> colors.surfaceContainerLowest
                }
                val border = when {
                    answered && isRightOption -> CalmSuccess.copy(alpha = 0.6f)
                    answered && isPicked && !isRightOption -> colors.error.copy(alpha = 0.6f)
                    else -> colors.outlineVariant.copy(alpha = 0.5f)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bg,
                    border = BorderStroke(hairline(), border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onPick(optIdx) }
                        .testTag("${tagPrefix}_opt_$optIdx")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = faDigits(optIdx + 1) + ")",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                answered && isRightOption -> CalmSuccess
                                answered && isPicked -> colors.error
                                else -> colors.onSurfaceVariant
                            }
                        )
                        Text(
                            text = optText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (answered && isRightOption) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "گزینه درست",
                                tint = CalmSuccess,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
            if (answered) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isCorrect) CalmSuccess.copy(alpha = 0.12f) else colors.errorContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = (if (isCorrect) "آفرین! " else "پاسخ درست گزینهٔ ${faDigits(check.correctIndex + 1)} است. ") + check.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isCorrect) colors.onSurface else colors.onErrorContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}
