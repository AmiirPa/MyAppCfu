package com.example.ui.zeroacademy

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.zeroacademy.ZeroAcademyCatalog
import com.example.data.zeroacademy.ZeroAcademyModule
import com.example.data.zeroacademy.ZeroConceptStep
import com.example.data.zeroacademy.ZeroQuickCheck
import com.example.data.zeroacademy.ZeroWorkedExample
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.StatusPill
import com.example.ui.calm.art.Vivid
import com.example.ui.calm.ds.contrastOn
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.reading.ArabicAwareText as Text

private sealed interface GentleCard {
    data class MinusZero(val text: String) : GentleCard
    data class Analogy(val text: String) : GentleCard
    data class GoldenRule(val text: String) : GentleCard
    data class Step(val step: ZeroConceptStep, val index: Int, val total: Int) : GentleCard
    data class CheatTable(val items: List<Pair<String, String>>) : GentleCard
    data class Example(val example: ZeroWorkedExample, val index: Int, val total: Int) : GentleCard
    data class Mistake(val text: String) : GentleCard
    data class Check(val check: ZeroQuickCheck, val index: Int, val total: Int) : GentleCard
    data object Finish : GentleCard
}

/**
 * حالت خواندن «یکی‌یکی و خیلی آروم» برای وقتی کاربر خسته است یا حس می‌کند هیچ‌چیز نمی‌فهمد:
 * به‌جای انبوه متن، هر بار فقط یک تکهٔ کوچک، واضح و با لحن مهربان نشان داده می‌شود.
 */
@Composable
internal fun GentleStepByStepReader(
    mod: ZeroAcademyModule,
    uiState: ZeroAcademyUiState,
    accent: Color,
    onSwitchToAllMode: () -> Unit,
    onOpenSubjectCurriculum: (String) -> Unit,
    vm: ZeroAcademyViewModel,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent2 = remember(accent) { Vivid.hueShift(accent, 26f) }
    val onAccent = contrastOn(accent)
    val nextMod = remember(mod.id) { ZeroAcademyCatalog.nextModuleAfter(mod.id) }

    val deck = remember(mod.id) {
        buildList<GentleCard> {
            if (mod.minusZeroStart.isNotBlank()) add(GentleCard.MinusZero(mod.minusZeroStart))
            if (mod.everydayAnalogy.isNotBlank()) add(GentleCard.Analogy(mod.everydayAnalogy))
            if (mod.goldenRule.isNotBlank()) add(GentleCard.GoldenRule(mod.goldenRule))
            mod.conceptSteps.forEachIndexed { idx, step ->
                add(GentleCard.Step(step, idx, mod.conceptSteps.size))
            }
            if (mod.cheatSheet.isNotEmpty()) add(GentleCard.CheatTable(mod.cheatSheet))
            mod.examples.forEachIndexed { idx, ex ->
                add(GentleCard.Example(ex, idx, mod.examples.size))
            }
            if (mod.commonMistake.isNotBlank()) add(GentleCard.Mistake(mod.commonMistake))
            mod.checks.forEachIndexed { idx, chk ->
                add(GentleCard.Check(chk, idx, mod.checks.size))
            }
            add(GentleCard.Finish)
        }
    }

    var currentIndex by rememberSaveable(mod.id) { mutableIntStateOf(0) }
    val safeIndex = currentIndex.coerceIn(0, (deck.size - 1).coerceAtLeast(0))
    val currentCard = deck[safeIndex]
    val progressFraction by animateFloatAsState(
        targetValue = if (deck.size <= 1) 1f else (safeIndex + 1).toFloat() / deck.size,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "gentle_progress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("zero_gentle_reader"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // نوار بالای آرام + شمارندهٔ تکه + نوار پیشرفت
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = "تکهٔ ${faDigits(safeIndex + 1)} از ${faDigits(deck.size)}",
                    color = accent
                )
                Text(
                    text = "آروم بخون، اصلاً عجله نیست",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceContainerHigh)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(accent, accent2)))
                )
            }
        }

        // کارت مرکزی (فقط یک تکه در هر لحظه!)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding, vertical = 8.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedContent(
                targetState = safeIndex to currentCard,
                transitionSpec = {
                    val forward = targetState.first >= initialState.first
                    val enterX = if (forward) { it: Int -> -it / 6 } else { it: Int -> it / 6 }
                    val exitX = if (forward) { it: Int -> it / 6 } else { it: Int -> -it / 6 }
                    (fadeIn(tween(220)) + slideInHorizontally(tween(260, easing = FastOutSlowInEasing), enterX)) togetherWith
                        (fadeOut(tween(150)) + slideOutHorizontally(tween(180), exitX))
                },
                label = "gentle_card_transition",
                modifier = Modifier.fillMaxWidth()
            ) { (_, card) ->
                when (card) {
                    is GentleCard.MinusZero -> GentleTextCard(
                        badge = "شروع خیلی ساده",
                        title = "قبل از همه، فقط همین جمله را بفهم",
                        body = card.text,
                        hint = "اگر همین یک جمله در ذهنت نشست، کارت عالی بوده! هیچ چیز دیگری الان مهم نیست.",
                        accent = colors.tertiary,
                        icon = Icons.Filled.Favorite
                    )

                    is GentleCard.Analogy -> GentleTextCard(
                        badge = "مثال خودمونی",
                        title = "با زندگی روزمره تصورش کن",
                        body = card.text,
                        hint = "فقط تصویرش را توی ذهنت ببین؛ لازم نیست هیچ کلمه‌ای را حفظ کنی.",
                        accent = accent,
                        icon = Icons.Filled.Lightbulb
                    )

                    is GentleCard.GoldenRule -> GentleTextCard(
                        badge = "تنها قانون مهم",
                        title = "خلاصهٔ کل این درس در یک قانون",
                        body = card.text,
                        hint = "اگر یک بار فهمیدیش، هر بار از نو لازم نیست حفظ کنی.",
                        accent = colors.primary,
                        icon = Icons.Outlined.AutoAwesome
                    )

                    is GentleCard.Step -> {
                        val dotColor = accent.copy(alpha = 0.14f)
                        CalmCard(
                            accentBorder = accent.copy(alpha = 0.42f),
                            contentPadding = PaddingValues(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StatusPill(
                                text = "نکتهٔ ${faDigits(card.index + 1)} از ${faDigits(card.total)}",
                                color = accent
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = card.step.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.onSurface,
                                lineHeight = 32.sp
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = card.step.explanation,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, lineHeight = 31.sp),
                                color = colors.onSurface
                            )
                            if (card.step.visualPattern.isNotBlank()) {
                                Spacer(Modifier.height(14.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = accent.copy(alpha = 0.09f),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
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
                                            .padding(horizontal = 14.dp, vertical = 14.dp)
                                    ) {
                                        Text(
                                            text = card.step.visualPattern,
                                            style = MaterialTheme.typography.titleSmall.copy(lineHeight = 26.sp),
                                            fontWeight = FontWeight.Bold,
                                            color = accent
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "اگه یک کلمه‌اش سخت بود اشکالی نداره؛ با دیدن مثال بعدی روشن‌تر می‌شه.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }

                    is GentleCard.CheatTable -> {
                        val successColor = CalmSuccess
                        val successEnd = remember(successColor) { Vivid.hueShift(successColor, 22f) }
                        val gridColor = successColor.copy(alpha = 0.24f)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.surfaceContainerLowest,
                            border = BorderStroke(1.dp, successColor.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Brush.horizontalGradient(listOf(successColor, successEnd)))
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "خلاصهٔ جیبی (فقط همین‌ها را یادت بماند)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = contrastOn(successColor)
                                    )
                                }
                                card.items.forEachIndexed { rIdx, (trigger, action) ->
                                    if (rIdx > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(gridColor))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min)
                                            .background(if (rIdx % 2 == 1) successColor.copy(alpha = 0.05f) else colors.surface)
                                    ) {
                                        Box(
                                            Modifier
                                                .weight(0.42f)
                                                .fillMaxHeight()
                                                .padding(12.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Text(
                                                text = trigger,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = accent
                                            )
                                        }
                                        Box(Modifier.width(1.dp).fillMaxHeight().background(gridColor))
                                        Box(
                                            Modifier
                                                .weight(0.58f)
                                                .fillMaxHeight()
                                                .padding(12.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Text(
                                                text = action,
                                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 26.sp),
                                                color = colors.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is GentleCard.Example -> {
                        val revealedCount = uiState.revealedStepsByExample[card.example.id] ?: 0
                        val saved = uiState.progress.isExampleSaved(card.example.id)
                        WorkedExampleCard(
                            indexNumber = card.index + 1,
                            example = card.example,
                            revealedSteps = revealedCount,
                            saved = saved,
                            accent = accent,
                            onRevealNext = { vm.revealNextExampleStep(card.example.id, card.example.steps.size) },
                            onRevealAll = { vm.revealAllExampleSteps(card.example.id, card.example.steps.size) },
                            onCollapse = { vm.collapseExampleSteps(card.example.id) },
                            onToggleSave = { vm.toggleSaveExample(card.example.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is GentleCard.Mistake -> GentleTextCard(
                        badge = "اشتباه رایج",
                        title = "فقط حواست به این دام کوچک باشد",
                        body = card.text,
                        hint = "خیلی‌ها اول همین‌جا اشتباه می‌کنند؛ اصلاً چیز عجیبی نیست.",
                        accent = colors.error,
                        icon = Icons.Outlined.WarningAmber
                    )

                    is GentleCard.Check -> {
                        val key = "${mod.id}:${card.index}"
                        val selectedOption = uiState.selectedCheckAnswers[key]
                        val submitted = key in uiState.submittedChecks
                        val previouslyPassed = uiState.progress.isCheckPassed(mod.id, card.index)
                        QuickCheckCard(
                            checkIndex = card.index,
                            check = card.check,
                            selectedOption = selectedOption,
                            submitted = submitted,
                            previouslyPassed = previouslyPassed,
                            accent = accent,
                            onSelectOption = { optIdx -> vm.selectCheckOption(mod.id, card.index, optIdx) },
                            onSubmit = { vm.submitCheck(mod.id, card.index, card.check.correctIndex) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is GentleCard.Finish -> {
                        val successColor = CalmSuccess
                        CalmCard(
                            accentBorder = successColor.copy(alpha = 0.55f),
                            contentPadding = PaddingValues(22.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(successColor.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "تکمیل مبحث",
                                        tint = successColor,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Text(
                                    text = "آفرین! یک قدم بزرگ برداشتی!",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "حتی اگر فقط یک بخش کوچک از این درس را فهمیده باشی، از دیروز جلوتر هستی. مغز برای یادگیری نیاز به تکرار آرام دارد، نه حفظ کردنِ یک‌باره.",
                                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 29.sp),
                                    color = colors.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { vm.completeAndAdvance(mod.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = successColor),
                                    shape = androidx.compose.foundation.shape.CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("gentle_complete_advance_btn")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (nextMod != null) "ثبت و رفتن به گام ${faDigits(nextMod.order)}" else "ثبت و بازگشت به فهرست",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = { currentIndex = 0 },
                                    shape = androidx.compose.foundation.shape.CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text("دوباره از تکهٔ اول مرور کن")
                                }
                                TextButton(
                                    onClick = { onOpenSubjectCurriculum(mod.relatedSubjectId) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("مشاهدهٔ درس‌های کامل ${mod.track.shortTitle}")
                                }
                            }
                        }
                    }
                }
            }
        }

        // نوار کنترل پایین (قبلی | فهمیدم، بعدی!)
        if (currentCard !is GentleCard.Finish) {
            Surface(
                color = colors.surfaceContainerLow,
                border = BorderStroke(hairline(), colors.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { if (safeIndex > 0) currentIndex = safeIndex - 1 },
                            enabled = safeIndex > 0,
                            shape = androidx.compose.foundation.shape.CircleShape,
                            modifier = Modifier
                                .weight(0.36f)
                                .heightIn(min = 50.dp)
                                .testTag("gentle_prev_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("قبلی", fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = { if (safeIndex < deck.lastIndex) currentIndex = safeIndex + 1 },
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                            shape = androidx.compose.foundation.shape.CircleShape,
                            modifier = Modifier
                                .weight(0.64f)
                                .heightIn(min = 50.dp)
                                .testTag("gentle_next_btn")
                        ) {
                            Text(
                                text = if (safeIndex == deck.lastIndex - 1) "جمع‌بندی و پایان" else "فهمیدم، بعدی!",
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TextButton(
                            onClick = onSwitchToAllMode,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = "می‌خواهم همهٔ بخش‌ها را یکجا ببینم",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GentleTextCard(
    badge: String,
    title: String,
    body: String,
    hint: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    val colors = MaterialTheme.colorScheme
    CalmCard(
        tonal = true,
        accentBorder = accent.copy(alpha = 0.44f),
        contentPadding = PaddingValues(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
            }
            StatusPill(text = badge, color = accent)
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colors.onSurface,
            lineHeight = 32.sp
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, lineHeight = 32.sp),
            color = colors.onSurface
        )
        Spacer(Modifier.height(16.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = accent.copy(alpha = 0.10f),
            border = BorderStroke(hairline(), accent.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = hint,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}
