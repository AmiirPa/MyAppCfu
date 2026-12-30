package com.example.ui.farhangian

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.farhangian.FarhangianMath
import com.example.data.farhangian.FarhangianPowerSnapshot
import com.example.data.farhangian.FarhangianPowerStore
import com.example.data.farhangian.FarhangianPowerTab
import com.example.ui.calm.BackHeader
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.reading.ArabicAwareText as Text
import kotlin.math.roundToInt

/** آیکن دوتونِ «معلم ۲۸» هر زبانه (ic_m_f_* / ic_m_tile_*). */
private fun iconForTab(tab: FarhangianPowerTab): ImageVector = when (tab) {
    FarhangianPowerTab.COMMAND -> com.example.ui.m28.AppIcons.FSelection
    FarhangianPowerTab.MOCK_EXAM -> com.example.ui.m28.AppIcons.Test
    FarhangianPowerTab.IQ_GYM -> com.example.ui.m28.AppIcons.FIq
    FarhangianPowerTab.INTERVIEW -> com.example.ui.m28.AppIcons.FInterview
    FarhangianPowerTab.HABITS -> com.example.ui.m28.AppIcons.FPersonality
}

@Composable
fun rememberFarhangianPowerSnapshot(): FarhangianPowerSnapshot {
    val context = LocalContext.current
    val store = remember(context) { FarhangianPowerStore.get(context) }
    val snap by store.snapshot.collectAsState()
    return snap
}

/**
 * ردیف آرام ورود به ستاد قبولی دانشگاه فرهنگیان برای استفاده درون GroupCard.
 */
@Composable
fun FarhangianPowerGroupRow(
    onOpenTab: (FarhangianPowerTab) -> Unit,
    modifier: Modifier = Modifier,
    snapshot: FarhangianPowerSnapshot = rememberFarhangianPowerSnapshot()
) {
    val (rankTitle, _) = snapshot.rankInfo
    com.example.ui.calm.GroupRow(
        title = "آزمون و ابزارهای فرهنگیان",
        subtitle = "آزمون ۳۰ سؤالی، هوش، مصاحبه و تخمین شانس قبولی",
        icon = com.example.ui.m28.AppIcons.subject("farhangian"),
        tint = CalmSuccess,
        trailingText = rankTitle,
        onClick = { onOpenTab(FarhangianPowerTab.COMMAND) },
        modifier = modifier.testTag("farhangian_power_banner")
    )
}

/**
 * کارت آرام ورود به ستاد قبولی دانشگاه فرهنگیان
 */
@Composable
fun FarhangianPowerBanner(
    onOpenTab: (FarhangianPowerTab) -> Unit,
    modifier: Modifier = Modifier,
    snapshot: FarhangianPowerSnapshot = rememberFarhangianPowerSnapshot()
) {
    com.example.ui.calm.GroupCard(modifier = modifier) {
        FarhangianPowerGroupRow(onOpenTab = onOpenTab, snapshot = snapshot)
    }
}

@Composable
fun FarhangianPowerScreen(
    initialTab: FarhangianPowerTab = FarhangianPowerTab.COMMAND,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val store = remember(context) { FarhangianPowerStore.get(context) }
    val snapshot by store.snapshot.collectAsState()
    val colors = MaterialTheme.colorScheme
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("farhangian_power_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "hdr") {
            // سربرگ «معلم ۲۸» به رنگ هویت «فرهنگیان»، با زبانه‌ها (چیپ‌های گرد) داخل سربرگ
            val tones = com.example.ui.m28.subjectTones("farhangian")
            com.example.ui.m28.HeroHeader(
                title = selectedTab.title,
                subtitle = selectedTab.subtitle,
                onBack = onBack,
                tint = tones.band,
                tint2 = tones.band2,
                icon = com.example.ui.m28.AppIcons.subject("farhangian"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 10.dp)
                        .testTag("farhangian_power_tabs"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FarhangianPowerTab.entries.forEach { tab ->
                        val sel = tab == selectedTab
                        FilterChip(
                            selected = sel,
                            onClick = { selectedTab = tab },
                            shape = androidx.compose.foundation.shape.CircleShape,
                            modifier = Modifier.heightIn(min = 48.dp).testTag("fp_tab_${tab.id}"),
                            leadingIcon = { Icon(iconForTab(tab), contentDescription = null, modifier = Modifier.size(18.dp)) },
                            label = { Text(tab.shortTitle, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = tones.band.copy(alpha = 0.08f),
                                labelColor = colors.onSurface,
                                selectedContainerColor = tones.band,
                                selectedLabelColor = tones.onBand,
                                selectedLeadingIconColor = tones.onBand
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true, selected = sel,
                                borderColor = tones.band.copy(alpha = 0.35f), selectedBorderColor = tones.band
                            )
                        )
                    }
                }
            }
        }

        item(key = "content") {
            Column(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn(tween(200)).togetherWith(fadeOut(tween(130))) },
                    label = "fp_tab_switch"
                ) { tab ->
                    when (tab) {
                        FarhangianPowerTab.COMMAND -> FarhangianCommandTab(snapshot = snapshot, onJumpTab = { selectedTab = it })
                        FarhangianPowerTab.MOCK_EXAM -> FarhangianMockExamTab(snapshot = snapshot, onFinishExam = { store.recordMockAttempt(it) })
                        FarhangianPowerTab.IQ_GYM -> FarhangianIqGymTab(snapshot = snapshot, onPuzzleSolved = { store.recordIqSolved(it) })
                        FarhangianPowerTab.INTERVIEW -> FarhangianInterviewTab(snapshot = snapshot, onToggleMastered = { store.toggleInterviewMastered(it) })
                        FarhangianPowerTab.HABITS -> FarhangianHabitsTab(snapshot = snapshot, onToggleHabit = { store.toggleHabit(it) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FarhangianCommandTab(
    snapshot: FarhangianPowerSnapshot,
    onJumpTab: (FarhangianPowerTab) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var finalGrade by remember { mutableFloatStateOf(16.5f) }
    var konkoorPct by remember { mutableFloatStateOf(45f) }
    var bookletPct by remember { mutableFloatStateOf(snapshot.bestMockPercent?.coerceIn(0f, 100f) ?: 55f) }
    var interviewPct by remember { mutableFloatStateOf(snapshot.interviewPercent.coerceIn(10f, 100f)) }
    var bonusPct by remember { mutableFloatStateOf(35f) }

    val readiness = remember(finalGrade, konkoorPct, bookletPct, interviewPct, bonusPct) {
        FarhangianMath.readinessScore(finalGrade, konkoorPct, bookletPct, interviewPct, bonusPct)
    }
    val (leverageArea, leverageTip) = remember(finalGrade, konkoorPct, bookletPct, interviewPct) {
        FarhangianMath.biggestLeverageAdvice(finalGrade, konkoorPct, bookletPct, interviewPct)
    }
    val animSweep by animateFloatAsState(
        targetValue = (readiness / 100f) * 280f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "readiness_arc"
    )
    val gaugeColor = when {
        readiness >= 72 -> CalmSuccess
        readiness >= 50 -> colors.primary
        else -> colors.tertiary
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Animated Readiness Gauge Card
        CalmCard(tonal = true, accentBorder = gaugeColor.copy(alpha = 0.5f), contentPadding = PaddingValues(18.dp), modifier = Modifier.testTag("readiness_gauge_card")) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(modifier = Modifier.size(112.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(112.dp)) {
                        val stroke = 14f
                        val pad = stroke / 2f + 4f
                        val sz = Size(size.width - pad * 2, size.height - pad * 2)
                        val tl = Offset(pad, pad)
                        drawArc(colors.surfaceContainerHighest, startAngle = 130f, sweepAngle = 280f, useCenter = false, topLeft = tl, size = sz, style = Stroke(stroke, cap = StrokeCap.Round))
                        drawArc(gaugeColor, startAngle = 130f, sweepAngle = animSweep, useCenter = false, topLeft = tl, size = sz, style = Stroke(stroke, cap = StrokeCap.Round))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(faDigits(readiness), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = gaugeColor)
                        Text("از ۱۰۰", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = when {
                            readiness >= 75 -> "در منطقهٔ سبزِ قبولی!"
                            readiness >= 55 -> "نزدیکِ خط قبولی — ادامه بده!"
                            else -> "الان بهترین وقتِ جهشِ سریع!"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    Text("بیشترین اهرم جهش الان: $leverageArea", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = gaugeColor)
                    Text(leverageTip, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
            }
        }

        // Interactive Sliders
        CalmCard(contentPadding = PaddingValues(16.dp)) {
            Text("وضعیت خودت را تنظیم کن تا نقشه زنده آپدیت شود:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("معدل سوابق و امتحانات نهایی: ${faDigits("%.1f".format(finalGrade))} از ۲۰", style = MaterialTheme.typography.labelLarge)
            Slider(value = finalGrade, onValueChange = { finalGrade = it }, valueRange = 10f..20f)
            Text("درصد تخمینی کنکور تخصصی انسانی: ${faDigits(konkoorPct.roundToInt())}٪", style = MaterialTheme.typography.labelLarge)
            Slider(value = konkoorPct, onValueChange = { konkoorPct = it }, valueRange = 0f..100f)
            Text("درصد دفترچه اختصاصی فرهنگیان: ${faDigits(bookletPct.roundToInt())}٪", style = MaterialTheme.typography.labelLarge)
            Slider(value = bookletPct, onValueChange = { bookletPct = it }, valueRange = 0f..100f)
            Text("آمادگی مصاحبه و تدریس آزمایشی: ${faDigits(interviewPct.roundToInt())}٪", style = MaterialTheme.typography.labelLarge)
            Slider(value = interviewPct, onValueChange = { interviewPct = it }, valueRange = 0f..100f)
            Text("سوابق فرهنگی/ورزشی/قرآنی/بسیج: ${faDigits(bonusPct.roundToInt())}٪", style = MaterialTheme.typography.labelLarge)
            Slider(value = bonusPct, onValueChange = { bonusPct = it }, valueRange = 0f..100f)
        }

        // 4 Pillars Acceptance Blueprint
        Text("۴ ستون واقعی قبولی فرهنگیان (همین الان شروع کن!)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        listOf(
            Triple("۱) دفترچه اختصاصی فرهنگیان", "هوش معلمی + قرائتی + دینی = پربازده‌ترین درصد ممکن!", FarhangianPowerTab.MOCK_EXAM),
            Triple("۲) تیزکردن هوش و سرعت تست‌زنی", "روزی ۱۰ دقیقه حل الگوی عددی، کلامی و سناریو کلاسی.", FarhangianPowerTab.IQ_GYM),
            Triple("۳) مصاحبه و تدریس ۵ دقیقه‌ای", "تمرین جواب‌های طلایی و زبان بدن تا روز گزینش نترسی!", FarhangianPowerTab.INTERVIEW),
            Triple("۴) تعهد و پیوستگی روزانه", "قبولی را درس خواندنِ منظم و بی‌وقفه می‌سازد، نه شب امتحان!", FarhangianPowerTab.HABITS)
        ).forEach { (title, desc, target) ->
            CalmCard(onClick = { onJumpTab(target) }, contentPadding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.primary)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    StatusPill(text = "ورود", color = CalmSuccess)
                }
            }
        }
    }
}
