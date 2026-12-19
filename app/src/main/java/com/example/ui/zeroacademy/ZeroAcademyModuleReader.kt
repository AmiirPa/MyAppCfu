package com.example.ui.zeroacademy

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.zeroacademy.ZeroAcademyCatalog
import com.example.data.zeroacademy.ZeroAcademyModule
import com.example.data.zeroacademy.ZeroConceptStep
import com.example.data.zeroacademy.ZeroQuickCheck
import com.example.data.zeroacademy.ZeroWorkedExample
import com.example.ui.calm.BackHeader
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.PrimaryAction
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.SecondaryAction
import com.example.ui.calm.SectionHeader
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ds.contrastOn
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text

@Composable
internal fun ZeroAcademyModuleStudio(
    mod: ZeroAcademyModule,
    uiState: ZeroAcademyUiState,
    onBackToTrack: () -> Unit,
    onOpenSubjectCurriculum: (String) -> Unit,
    vm: ZeroAcademyViewModel
) {
    val colors = MaterialTheme.colorScheme
    val accent = readableAccent(mod.track.accentColor)
    val completed = uiState.progress.isModuleCompleted(mod.id)
    val nextMod = remember(mod.id) { ZeroAcademyCatalog.nextModuleAfter(mod.id) }
    val exampleTags = remember(mod.id) {
        listOf(TAG_ALL) + mod.examples.map { it.levelTag }.distinct()
    }
    val filteredExamples = remember(mod.id, uiState.exampleTagFilter) {
        if (uiState.exampleTagFilter == TAG_ALL) mod.examples
        else mod.examples.filter { it.levelTag == uiState.exampleTagFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("zero_module_studio_${mod.id}"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "hdr") {
            BackHeader(
                title = mod.title,
                subtitle = "${mod.track.shortTitle} · ${mod.badge}",
                onBack = onBackToTrack,
                trailing = {
                    if (completed) {
                        StatusPill(text = "تکمیل شد ✓", color = CalmSuccess)
                    }
                }
            )
        }

        item(key = "analogy_and_rule") {
            Column(
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (mod.minusZeroStart.isNotBlank()) {
                    CalmCard(
                        tonal = true,
                        accentBorder = colors.tertiary.copy(alpha = 0.45f),
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier.testTag("zero_minus_zero_card")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "۰) شروع از منفی صفر (اول فقط این را بفهم!)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.tertiary,
                                modifier = Modifier.weight(1f)
                            )
                            StatusPill(
                                text = "حدود ${faDigits(mod.estimatedMinutes)} دقیقه",
                                color = colors.tertiary
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = mod.minusZeroStart,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurface
                        )
                    }
                }

                CalmCard(
                    tonal = true,
                    accentBorder = accent.copy(alpha = 0.35f),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = "تصور روزمره",
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "تصور از صفرِ مطلق (مثال روزمره)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = mod.everydayAnalogy,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurface
                    )
                }

                CalmCard(
                    accentBorder = colors.primary.copy(alpha = 0.4f),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "قانون طلایی این مبحث",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = mod.goldenRule,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface
                    )
                }

                if (mod.cheatSheet.isNotEmpty()) {
                    CalmCard(
                        tonal = true,
                        accentBorder = CalmSuccess.copy(alpha = 0.4f),
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier.testTag("zero_cheat_sheet_card")
                    ) {
                        Text(
                            text = "تقلب‌نامهٔ یک‌نگاهی (اگه اینو دیدی ⟶ این کارو بکن)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CalmSuccess
                        )
                        Spacer(Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            mod.cheatSheet.forEach { (trigger, action) ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.surface,
                                    border = BorderStroke(hairline(), CalmSuccess.copy(alpha = 0.28f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                        Text(
                                            text = trigger,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = accent
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "⟶ $action",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "sec_steps") {
            SectionHeader("۱) آموزش گام‌به‌گام (${faDigits(mod.conceptSteps.size)} پلهٔ ساده)")
        }

        itemsIndexed(mod.conceptSteps, key = { idx, step -> "${mod.id}_step_${step.number}_$idx" }) { _, step ->
            ConceptStepCard(
                step = step,
                accent = accent,
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp)
            )
        }

        item(key = "sec_examples") {
            SectionHeader("۲) بانک مثال‌های فراوان (${faDigits(mod.examples.size)} مثال حل‌شده)")
        }

        item(key = "example_tags") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                exampleTags.forEach { tag ->
                    val selected = uiState.exampleTagFilter == tag
                    FilterChip(
                        selected = selected,
                        onClick = { vm.selectExampleTag(tag) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(tag, style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent,
                            selectedLabelColor = contrastOn(accent)
                        )
                    )
                }
            }
        }

        itemsIndexed(filteredExamples, key = { _, ex -> ex.id }) { idx, ex ->
            val revealedCount = uiState.revealedStepsByExample[ex.id] ?: 0
            val saved = uiState.progress.isExampleSaved(ex.id)
            WorkedExampleCard(
                indexNumber = idx + 1,
                example = ex,
                revealedSteps = revealedCount,
                saved = saved,
                accent = accent,
                onRevealNext = { vm.revealNextExampleStep(ex.id, ex.steps.size) },
                onRevealAll = { vm.revealAllExampleSteps(ex.id, ex.steps.size) },
                onCollapse = { vm.collapseExampleSteps(ex.id) },
                onToggleSave = { vm.toggleSaveExample(ex.id) },
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
            )
        }

        item(key = "mistake") {
            SectionHeader("۳) تله و اشتباه رایج")
            CalmCard(
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp),
                accentBorder = colors.error.copy(alpha = 0.45f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = "هشدار اشتباه رایج",
                        tint = colors.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "مراقب این دام باش",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.error
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = mod.commonMistake,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurface
                )
            }
        }

        item(key = "sec_checks") {
            SectionHeader("۴) سنجش فوری (${faDigits(mod.checks.size)} پرسش کوتاه)")
        }

        itemsIndexed(mod.checks, key = { idx, _ -> "${mod.id}_chk_$idx" }) { idx, chk ->
            val key = "${mod.id}:$idx"
            val selectedOption = uiState.selectedCheckAnswers[key]
            val submitted = key in uiState.submittedChecks
            val previouslyPassed = uiState.progress.isCheckPassed(mod.id, idx)
            QuickCheckCard(
                checkIndex = idx,
                check = chk,
                selectedOption = selectedOption,
                submitted = submitted,
                previouslyPassed = previouslyPassed,
                accent = accent,
                onSelectOption = { optIdx -> vm.selectCheckOption(mod.id, idx, optIdx) },
                onSubmit = { vm.submitCheck(mod.id, idx, chk.correctIndex) },
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
            )
        }

        item(key = "bottom_actions") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryAction(
                    text = if (nextMod != null) {
                        "تکمیل گام و رفتن به گام ${faDigits(nextMod.order)}"
                    } else {
                        "تکمیل مسیر و بازگشت به فهرست"
                    },
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    onClick = { vm.completeAndAdvance(mod.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("zero_complete_advance_button")
                )

                if (completed) {
                    TextButton(
                        onClick = { vm.toggleModuleCompleted(mod.id) },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "برداشتن تیک تکمیل این گام",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                SecondaryAction(
                    text = "مشاهدهٔ درس‌های کامل ${mod.track.shortTitle} در برنامه",
                    icon = Icons.AutoMirrored.Outlined.MenuBook,
                    onClick = { onOpenSubjectCurriculum(mod.relatedSubjectId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("zero_open_subject_${mod.relatedSubjectId}")
                )
            }
        }
    }
}

@Composable
private fun ConceptStepCard(
    step: ZeroConceptStep,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    CalmCard(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (step.number > 0) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = faDigits(step.number),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = step.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = step.explanation,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurface
        )
        if (step.visualPattern.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.08f),
                border = BorderStroke(hairline(), accent.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = step.visualPattern,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun WorkedExampleCard(
    indexNumber: Int,
    example: ZeroWorkedExample,
    revealedSteps: Int,
    saved: Boolean,
    accent: Color,
    onRevealNext: () -> Unit,
    onRevealAll: () -> Unit,
    onCollapse: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val allShown = revealedSteps >= example.steps.size

    CalmCard(
        modifier = modifier.testTag("zero_example_${example.id}"),
        accentBorder = if (allShown) CalmSuccess.copy(alpha = 0.4f) else null,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusPill(
                text = "مثال ${faDigits(indexNumber)} · ${example.levelTag}",
                color = accent
            )
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = onToggleSave,
                modifier = Modifier.testTag("save_example_${example.id}")
            ) {
                Icon(
                    imageVector = if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (saved) "حذف نشان مثال" else "نشان کردن مثال",
                    tint = if (saved) accent else colors.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = example.prompt,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface
        )

        if (revealedSteps > 0) {
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                example.steps.take(revealedSteps).forEachIndexed { sIdx, stepText ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${faDigits(sIdx + 1)}.",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stepText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = allShown,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CalmSuccess.copy(alpha = 0.11f),
                    border = BorderStroke(hairline(), CalmSuccess.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "جمع‌بندی طلایی: ${example.takeaway}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = CalmSuccess,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!allShown) {
                OutlinedButton(
                    onClick = onRevealNext,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("example_next_step_${example.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (revealedSteps == 0) {
                            "نمایش گام اول حل (${faDigits(example.steps.size)} گام)"
                        } else {
                            "گام بعدی (${faDigits(revealedSteps + 1)} از ${faDigits(example.steps.size)})"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(
                    onClick = onRevealAll,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("example_show_all_${example.id}")
                ) {
                    Text(
                        text = "حل کامل",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurfaceVariant
                    )
                }
            } else {
                TextButton(
                    onClick = onCollapse,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("example_hide_${example.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VisibilityOff,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "تمرین دوباره (بستن مراحل)",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickCheckCard(
    checkIndex: Int,
    check: ZeroQuickCheck,
    selectedOption: Int?,
    submitted: Boolean,
    previouslyPassed: Boolean,
    accent: Color,
    onSelectOption: (Int) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val isCorrect = submitted && selectedOption == check.correctIndex

    CalmCard(
        modifier = modifier.testTag("zero_check_${checkIndex}"),
        accentBorder = when {
            isCorrect || previouslyPassed -> CalmSuccess.copy(alpha = 0.45f)
            submitted -> colors.error.copy(alpha = 0.45f)
            else -> null
        },
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "پرسش ${faDigits(checkIndex + 1)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Spacer(Modifier.weight(1f))
            if (previouslyPassed && !submitted) {
                StatusPill(text = "قبلاً درست زدی ✓", color = CalmSuccess)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = check.question,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface
        )
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            check.options.forEachIndexed { optIdx, optionText ->
                val isSelected = selectedOption == optIdx
                val showRight = submitted && optIdx == check.correctIndex
                val showWrong = submitted && isSelected && optIdx != check.correctIndex
                val bg = when {
                    showRight -> CalmSuccess.copy(alpha = 0.14f)
                    showWrong -> colors.error.copy(alpha = 0.14f)
                    isSelected -> accent.copy(alpha = 0.14f)
                    else -> colors.surfaceContainerLow
                }
                val border = when {
                    showRight -> CalmSuccess
                    showWrong -> colors.error
                    isSelected -> accent
                    else -> colors.outlineVariant.copy(alpha = 0.65f)
                }
                Surface(
                    onClick = { onSelectOption(optIdx) },
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(if (isSelected || showRight || showWrong) 1.5.dp else hairline(), border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("zero_check_${checkIndex}_opt_$optIdx")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${faDigits(optIdx + 1)})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                showRight -> CalmSuccess
                                showWrong -> colors.error
                                isSelected -> accent
                                else -> colors.onSurfaceVariant
                            }
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (showRight) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "گزینه درست", tint = CalmSuccess, modifier = Modifier.size(20.dp))
                        } else if (showWrong) {
                            Icon(Icons.Filled.Close, contentDescription = "گزینه نادرست", tint = colors.error, modifier = Modifier.size(20.dp))
                        } else if (isSelected) {
                            Icon(Icons.Filled.Check, contentDescription = "انتخاب‌شده", tint = accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onSubmit,
            enabled = selectedOption != null,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, if (selectedOption != null) accent else colors.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("zero_check_${checkIndex}_submit")
        ) {
            Text(
                text = "بررسی پاسخ",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }

        AnimatedVisibility(visible = submitted) {
            Column {
                Spacer(Modifier.height(10.dp))
                val fbColor = if (isCorrect) CalmSuccess else colors.error
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = fbColor.copy(alpha = 0.11f),
                    border = BorderStroke(hairline(), fbColor.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = (if (isCorrect) "آفرین! کاملاً درست است.\n" else "دوباره دقت کن:\n") + check.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
