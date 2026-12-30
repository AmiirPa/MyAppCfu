package com.example.ui.zeroacademy

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.calm.art.SteppingPathArt
import com.example.ui.calm.art.Vivid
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
    // «حالت هانوفر»: خوانندهٔ درس آکادمی صفر تمام‌صفحه است؛ میان‌برهای سراسری کار نمی‌کنند
    com.example.ui.keypad.BlockKeypadShortcuts()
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
    // پیش‌فرض «یکی‌یکی و خیلی آروم» تا کاربر با حجم زیاد متن خسته یا سردرگم نشود
    var gentleMode by rememberSaveable(mod.id) { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("zero_module_studio_${mod.id}")
    ) {
        com.example.ui.m28look.M28SubjectHeader(
            subjectId = mod.track.mappedSubjectId,
            title = mod.title,
            subtitle = "${mod.track.shortTitle} · ${mod.badge}",
            onBack = onBackToTrack,
            trailing = {
                if (completed) {
                    StatusPill(text = "تکمیل شد ✓", color = CalmSuccess)
                }
            }
        )
        // انتخابگر سادهٔ حالت مطالعه: «یکی‌یکی (آروم)» یا «همه با هم»
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding, vertical = 4.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.surfaceContainerHigh)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val onAccent = contrastOn(accent)
            Surface(
                onClick = { gentleMode = true },
                shape = RoundedCornerShape(10.dp),
                color = if (gentleMode) accent else Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("zero_mode_gentle")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Text(
                        text = "یکی‌یکی (آروم)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (gentleMode) FontWeight.Bold else FontWeight.Medium,
                        color = if (gentleMode) onAccent else colors.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            Surface(
                onClick = { gentleMode = false },
                shape = RoundedCornerShape(10.dp),
                color = if (!gentleMode) accent else Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("zero_mode_all")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Text(
                        text = "همه با هم",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (!gentleMode) FontWeight.Bold else FontWeight.Medium,
                        color = if (!gentleMode) onAccent else colors.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        if (gentleMode) {
            GentleStepByStepReader(
                mod = mod,
                uiState = uiState,
                accent = accent,
                onSwitchToAllMode = { gentleMode = false },
                onOpenSubjectCurriculum = onOpenSubjectCurriculum,
                vm = vm,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 36.dp)
            ) {
                item(key = "hdr") {
                    // نوار پیشرفت گرافیکی ۴ مرحله‌ای مبحث
            val passedCount = mod.checks.indices.count { uiState.progress.isCheckPassed(mod.id, it) }
            val stepDone = when {
                completed -> 4
                passedCount > 0 -> 3
                else -> 1
            }
            val accent2 = remember(accent) { Vivid.hueShift(accent, 26f) }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.12f), accent2.copy(alpha = 0.05f))))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "نقشهٔ یادگیری این مبحث",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        StatusPill(
                            text = "حدود ${faDigits(mod.estimatedMinutes)} دقیقه · ${faDigits(mod.examples.size)} مثال",
                            color = accent
                        )
                    }
                    SteppingPathArt(done = stepDone, total = 4, accent = accent)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("شروع ۰", "گام‌ها", "مثال‌ها", "سنجش").forEachIndexed { i, lbl ->
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (i < stepDone) FontWeight.Bold else FontWeight.Normal,
                                color = if (i < stepDone) accent else colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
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
                    val tableShape = RoundedCornerShape(16.dp)
                    val successColor = CalmSuccess
                    val gridColor = successColor.copy(alpha = 0.24f)
                    val successEnd = remember(successColor) { Vivid.hueShift(successColor, 22f) }
                    Surface(
                        shape = tableShape,
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, CalmSuccess.copy(alpha = 0.44f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("zero_cheat_sheet_card")
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // عنوان جدول گرافیکی تقلب‌نامه
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.horizontalGradient(listOf(CalmSuccess, successEnd)))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "تقلب‌نامهٔ جدولی یک‌نگاهی",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = contrastOn(CalmSuccess)
                                )
                                Spacer(Modifier.weight(1f))
                                Surface(
                                    shape = CircleShape,
                                    color = contrastOn(CalmSuccess).copy(alpha = 0.20f)
                                ) {
                                    Text(
                                        text = "${faDigits(mod.cheatSheet.size)} قانون سریع",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = contrastOn(CalmSuccess),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            // سرستون‌های جدول دوسطحی
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .background(CalmSuccess.copy(alpha = 0.12f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(0.42f)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "اگه اینو دیدی",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accent,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Box(Modifier.width(1.dp).fillMaxHeight().background(gridColor))
                                Box(
                                    modifier = Modifier
                                        .weight(0.58f)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "این کارو بکن",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CalmSuccess,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            // ردیف‌های جدول با راه‌راه ملایم و خط شبکه
                            mod.cheatSheet.forEachIndexed { rIdx, (trigger, action) ->
                                Box(Modifier.fillMaxWidth().height(1.dp).background(gridColor))
                                val rowBg = if (rIdx % 2 == 1) CalmSuccess.copy(alpha = 0.045f) else colors.surface
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min)
                                        .background(rowBg),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(0.42f)
                                            .fillMaxHeight()
                                            .padding(horizontal = 10.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Text(
                                            text = trigger,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = accent
                                        )
                                    }
                                    Box(Modifier.width(1.dp).fillMaxHeight().background(gridColor))
                                    Box(
                                        modifier = Modifier
                                            .weight(0.58f)
                                            .fillMaxHeight()
                                            .padding(horizontal = 10.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Text(
                                            text = action,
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

        itemsIndexed(mod.conceptSteps, key = { idx, step -> "${mod.id}_step_${step.number}_$idx" }) { idx, step ->
            ConceptStepCard(
                step = step,
                isFirst = idx == 0,
                isLast = idx == mod.conceptSteps.lastIndex,
                accent = accent,
                modifier = Modifier.padding(horizontal = ScreenPadding)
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
    }
}

@Composable
private fun ConceptStepCard(
    step: ZeroConceptStep,
    isFirst: Boolean,
    isLast: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent2 = remember(accent) { Vivid.hueShift(accent, 24f) }
    val onBadge = contrastOn(accent)
    val railColor = accent.copy(alpha = 0.36f)
    val dotColor = accent.copy(alpha = 0.14f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        // ریل گرافیکی عمودی متصل‌کنندهٔ گام‌ها
        Box(
            modifier = Modifier
                .width(34.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.TopCenter
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val nodeY = 26.dp.toPx()
                if (!isFirst) {
                    drawLine(railColor, Offset(cx, 0f), Offset(cx, nodeY), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
                }
                if (!isLast) {
                    drawLine(
                        brush = Brush.verticalGradient(listOf(accent.copy(alpha = 0.45f), accent2.copy(alpha = 0.25f)), startY = nodeY, endY = size.height),
                        start = Offset(cx, nodeY),
                        end = Offset(cx, size.height),
                        strokeWidth = 2.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
            Box(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(accent, accent2)))
                    .border(2.dp, colors.surface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (step.number > 0) faDigits(step.number) else "•",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = onBadge
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        CalmCard(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 5.dp),
            accentBorder = accent.copy(alpha = 0.28f),
            contentPadding = PaddingValues(15.dp)
        ) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = step.explanation,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface
            )
            if (step.visualPattern.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.36f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawWithCache {
                                val stepPx = 16.dp.toPx()
                                val r = 1.dp.toPx()
                                onDrawBehind {
                                    var gx = stepPx * 0.5f
                                    while (gx < size.width) {
                                        var gy = stepPx * 0.5f
                                        while (gy < size.height) {
                                            drawCircle(dotColor, r, Offset(gx, gy))
                                            gy += stepPx
                                        }
                                        gx += stepPx
                                    }
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = step.visualPattern,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun WorkedExampleCard(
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
                    shape = androidx.compose.foundation.shape.CircleShape,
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
internal fun QuickCheckCard(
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
                val bg by animateColorAsState(
                    targetValue = when {
                        showRight -> CalmSuccess.copy(alpha = 0.16f)
                        showWrong -> colors.error.copy(alpha = 0.16f)
                        isSelected -> accent.copy(alpha = 0.16f)
                        else -> colors.surfaceContainerLow
                    },
                    animationSpec = tween(220),
                    label = "chk_bg"
                )
                val border by animateColorAsState(
                    targetValue = when {
                        showRight -> CalmSuccess
                        showWrong -> colors.error
                        isSelected -> accent
                        else -> colors.outlineVariant.copy(alpha = 0.65f)
                    },
                    animationSpec = tween(220),
                    label = "chk_border"
                )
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
            shape = androidx.compose.foundation.shape.CircleShape,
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
                        text = (if (isCorrect) "آفرین! کاملاً درست فهمیدی.\n" else "اشکالی نداره، اولش همینه! آروم این خط را بخوان:\n") + check.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
