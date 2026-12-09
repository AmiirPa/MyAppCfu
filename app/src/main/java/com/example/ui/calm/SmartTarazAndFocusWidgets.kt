package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import com.example.ui.svgtext.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.adaptive.Konkoor1406TarazCalculator
import com.example.data.firebase.CloudExamResult
import com.example.ui.KonkoorViewModel
import com.example.ui.PomodoroState
import com.example.ui.sharedPomodoroTimer
import kotlin.math.roundToInt

/**
 * کارت زندهٔ تایمر تمرکز (پومودورو ۲۵ دقیقه‌ای) متصل به [sharedPomodoroTimer]
 * و گزارش تمرکز واقعی روزانه در [KonkoorViewModel.focusMinutesToday].
 */
@Composable
internal fun LiveFocusTimerStripCard(viewModel: KonkoorViewModel) {
    if (com.example.ui.theme.isMinimalUi()) LiveFocusTimerStripCardMinimal(viewModel = viewModel) else LiveFocusTimerStripCardClassic(viewModel = viewModel)
}

@Composable
private fun LiveFocusTimerStripCardClassic(viewModel: KonkoorViewModel) {
    val timerState by sharedPomodoroTimer.state.collectAsState()
    val focusMinutesToday by viewModel.focusMinutesToday.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme

    val mins = timerState.secondsLeft / 60
    val secs = timerState.secondsLeft % 60
    val clockText = faDigits("%02d:%02d".format(mins, secs))
    val totalForPhase = if (timerState.isBreak) PomodoroState.BREAK_SECONDS else PomodoroState.FOCUS_SECONDS
    val elapsedFraction = (1f - (timerState.secondsLeft.toFloat() / totalForPhase)).coerceIn(0f, 1f)
    val accent = when {
        timerState.isBreak -> CalmSuccess
        timerState.isRunning -> Color(0xFFDC2626)
        else -> Color(0xFF4F46E5)
    }

    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .testTag("planner_live_focus_timer_card"),
        accentBorder = accent,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                SvgIconBox(icon = Icons.Filled.Timer, tint = accent, size = 40.dp, iconSize = 21.dp)
                Column {
                    Text(
                        text = if (timerState.isBreak) "زمان استراحت پومودورو" else "تایمر تمرکز مطالعه",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "تمرکز ثبت‌شده امروز: ${faDigits(focusMinutesToday)} دقیقه",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = clockText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    )
                }
                Button(
                    onClick = { sharedPomodoroTimer.toggle() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(42.dp)
                        .testTag("planner_timer_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (timerState.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (timerState.isRunning) "مکث تایمر" else "شروع تایمر",
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = { sharedPomodoroTimer.reset() },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("planner_timer_reset_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "شروع مجدد تایمر",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        if (elapsedFraction > 0f) {
            Spacer(Modifier.height(10.dp))
            ThinProgress(fraction = elapsedFraction, height = 5.dp, barColor = accent)
        }
    }
}

@Composable
private fun LiveFocusTimerStripCardMinimal(viewModel: KonkoorViewModel) {
    val timerState by sharedPomodoroTimer.state.collectAsState()
    val focusMinutesToday by viewModel.focusMinutesToday.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme

    val mins = timerState.secondsLeft / 60
    val secs = timerState.secondsLeft % 60
    val clockText = faDigits("%02d:%02d".format(mins, secs))
    val totalForPhase = if (timerState.isBreak) PomodoroState.BREAK_SECONDS else PomodoroState.FOCUS_SECONDS
    val elapsedFraction = (1f - (timerState.secondsLeft.toFloat() / totalForPhase)).coerceIn(0f, 1f)
    val accent = MaterialTheme.colorScheme.primary // minimal-ui

    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .testTag("planner_live_focus_timer_card"),
        accentBorder = accent,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                SvgIconBox(icon = Icons.Filled.Timer, tint = accent, size = 40.dp, iconSize = 21.dp)
                Column {
                    Text(
                        text = if (timerState.isBreak) "زمان استراحت پومودورو" else "تایمر تمرکز مطالعه",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "تمرکز ثبت‌شده امروز: ${faDigits(focusMinutesToday)} دقیقه",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = clockText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    )
                }
                Button(
                    onClick = { sharedPomodoroTimer.toggle() },
                    shape = RoundedCornerShape(12.dp),
                    // ui-clarity: تایمر دکمهٔ ثانویه است؛ اقدام اصلی برنامه «شروع» بلوک جاری است.
                    colors = ButtonDefaults.buttonColors(containerColor = warmTint(accent), contentColor = accent),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(42.dp)
                        .testTag("planner_timer_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (timerState.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (timerState.isRunning) "مکث تایمر" else "شروع تایمر",
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = { sharedPomodoroTimer.reset() },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("planner_timer_reset_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "شروع مجدد تایمر",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        if (elapsedFraction > 0f) {
            Spacer(Modifier.height(10.dp))
            ThinProgress(fraction = elapsedFraction, height = 5.dp, barColor = accent)
        }
    }
}

/**
 * شبیه‌ساز و تخمین‌گر هوشمند تراز ۱۴۰۶ (۶۰٪ سوابق نهایی + ۴۰٪ کنکور سراسری + فرهنگیان)
 * همراه با محاسبهٔ دقیق پربازده‌ترین درس برای بیشترین جهش تراز.
 */
@Composable
internal fun Taraz1406EstimatorCard(examResults: List<CloudExamResult>) {
    if (com.example.ui.theme.isMinimalUi()) Taraz1406EstimatorCardMinimal(examResults = examResults) else Taraz1406EstimatorCardClassic(examResults = examResults)
}

@Composable
private fun Taraz1406EstimatorCardClassic(examResults: List<CloudExamResult>) {
    val colors = MaterialTheme.colorScheme
    var expandedSliders by remember { mutableStateOf(false) }

    val nahaeeScores = remember {
        mutableStateMapOf<String, Double>().apply {
            putAll(Konkoor1406TarazCalculator.defaultNahaeeScores())
        }
    }
    val konkoorPercents = remember(examResults) {
        mutableStateMapOf<String, Double>().apply {
            putAll(Konkoor1406TarazCalculator.seedKonkoorPercentsFromHistory(examResults))
        }
    }
    var farhangianPercent by remember { mutableDoubleStateOf(65.0) }

    val sim = Konkoor1406TarazCalculator.estimate(
        nahaeeScores = nahaeeScores,
        konkoorPercents = konkoorPercents,
        farhangianSpecialPercent = farhangianPercent
    )

    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .testTag("taraz_1406_estimator_card"),
        accentBorder = Color(0xFF7C3AED),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expandedSliders = !expandedSliders },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                SvgIconBox(
                    icon = Icons.Filled.Calculate,
                    tint = Color(0xFF7C3AED),
                    size = 40.dp,
                    iconSize = 20.dp
                )
                Column {
                    Text(
                        text = "تخمین‌گر هوشمند تراز ۱۴۰۶",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onSurface
                    )
                    Text(
                        text = "۶۰٪ سوابق نهایی + ۴۰٪ کنکور + دفترچه فرهنگیان",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = if (expandedSliders) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expandedSliders) "بستن تنظیم نمرات" else "تغییر نمرات و درصدها",
                tint = colors.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(12.dp))

        // سه عدد کلیدی: تراز کل، تراز سوابق، تراز کنکور
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TarazStatBox(
                title = "تراز کل برآوردی",
                value = faDigits(sim.estimatedTotalTaraz),
                accent = Color(0xFF7C3AED),
                modifier = Modifier.weight(1f)
            )
            TarazStatBox(
                title = "معدل وزنی نهایی",
                value = faDigits("%.2f".format(sim.weightedNahaeeGpa)),
                accent = Color(0xFF0D9488),
                modifier = Modifier.weight(1f)
            )
            TarazStatBox(
                title = "میانگین کنکور",
                value = "${faDigits(sim.weightedKonkoorPercent.roundToInt())}٪",
                accent = Color(0xFF2563EB),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        // تحلیل وضعیت فرهنگیان و بیشترین اهرم رشد تراز
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF7C3AED).copy(alpha = 0.08f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.TrendingUp,
                        contentDescription = null,
                        tint = Color(0xFF7C3AED),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = sim.farhangianReadinessLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                }
                if (sim.topNahaeeLeverageGain > 0 || sim.topKonkoorLeverageGain > 0) {
                    Text(
                        text = "پربازده‌ترین جهش الان: +۲ نمره در «${sim.topNahaeeLeverageSubject}» (حدود +${faDigits(sim.topNahaeeLeverageGain)} تراز) یا +۱۵٪ در «${sim.topKonkoorLeverageSubject}» (حدود +${faDigits(sim.topKonkoorLeverageGain)} تراز).",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = if (expandedSliders) "بستن اسلایدرهای نمره و درصد ▲" else "تنظیم نمرات نهایی و درصد کنکور برای شبیه‌سازی دقیق‌تر ▼",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF7C3AED),
            modifier = Modifier
                .clickable { expandedSliders = !expandedSliders }
                .padding(vertical = 4.dp)
                .testTag("taraz_toggle_sliders_btn")
        )

        AnimatedVisibility(
            visible = expandedSliders,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.6f))
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "بخش ۱ — نمرات کلیدی نهایی دوازدهم (از ۲۰):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                var showAllSpecs by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
                Konkoor1406TarazCalculator.NAHAEE_SPECS.let { if (showAllSpecs) it else it.take(6) }.forEach { spec ->
                    val current = nahaeeScores[spec.id] ?: spec.defaultScore
                    SliderMiniRow(
                        label = "${spec.title} (ضریب ${faDigits(spec.coefficient.toString())})",
                        valueText = faDigits("%.1f".format(current)),
                        value = current.toFloat(),
                        range = 10f..20f,
                        onValueChange = { nahaeeScores[spec.id] = (it * 2f).roundToInt() / 2.0 }
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = "بخش ۲ — درصدهای کلیدی کنکور انسانی و فرهنگیان:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Konkoor1406TarazCalculator.KONKOOR_SPECS.let { if (showAllSpecs) it else it.take(5) }.forEach { spec ->
                    val current = konkoorPercents[spec.id] ?: spec.defaultPercent
                    SliderMiniRow(
                        label = spec.title,
                        valueText = "${faDigits(current.roundToInt())}٪",
                        value = current.toFloat(),
                        range = 0f..100f,
                        onValueChange = { konkoorPercents[spec.id] = (it / 5f).roundToInt() * 5.0 }
                    )
                }
                androidx.compose.material3.TextButton(onClick = { showAllSpecs = !showAllSpecs }) {
                    Text(if (showAllSpecs) "نمایش خلاصه" else "نمایش همهٔ دروس (${faDigits(Konkoor1406TarazCalculator.NAHAEE_SPECS.size + Konkoor1406TarazCalculator.KONKOOR_SPECS.size)})")
                }
                SliderMiniRow(
                    label = "دفترچه اختصاصی فرهنگیان (هوش + قرائتی)",
                    valueText = "${faDigits(farhangianPercent.roundToInt())}٪",
                    value = farhangianPercent.toFloat(),
                    range = 0f..100f,
                    onValueChange = { farhangianPercent = (it / 5f).roundToInt() * 5.0 }
                )
            }
        }
    }
}

@Composable
private fun Taraz1406EstimatorCardMinimal(examResults: List<CloudExamResult>) {
    val colors = MaterialTheme.colorScheme
    var expandedSliders by remember { mutableStateOf(false) }

    val nahaeeScores = remember {
        mutableStateMapOf<String, Double>().apply {
            putAll(Konkoor1406TarazCalculator.defaultNahaeeScores())
        }
    }
    val konkoorPercents = remember(examResults) {
        mutableStateMapOf<String, Double>().apply {
            putAll(Konkoor1406TarazCalculator.seedKonkoorPercentsFromHistory(examResults))
        }
    }
    var farhangianPercent by remember { mutableDoubleStateOf(65.0) }

    val sim = Konkoor1406TarazCalculator.estimate(
        nahaeeScores = nahaeeScores,
        konkoorPercents = konkoorPercents,
        farhangianSpecialPercent = farhangianPercent
    )

    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding)
            .testTag("taraz_1406_estimator_card"),
        accentBorder = MaterialTheme.colorScheme.primary,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expandedSliders = !expandedSliders },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                SvgIconBox(
                    icon = Icons.Filled.Calculate,
                    tint = MaterialTheme.colorScheme.primary,
                    size = 40.dp,
                    iconSize = 20.dp
                )
                Column {
                    Text(
                        text = "تخمین‌گر هوشمند تراز ۱۴۰۶",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    Text(
                        text = "۶۰٪ سوابق نهایی + ۴۰٪ کنکور + دفترچه فرهنگیان",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = if (expandedSliders) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expandedSliders) "بستن تنظیم نمرات" else "تغییر نمرات و درصدها",
                tint = colors.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(12.dp))

        // سه عدد کلیدی: تراز کل، تراز سوابق، تراز کنکور
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TarazStatBox(
                title = "تراز کل برآوردی",
                value = faDigits(sim.estimatedTotalTaraz),
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            TarazStatBox(
                title = "معدل وزنی نهایی",
                value = faDigits("%.2f".format(sim.weightedNahaeeGpa)),
                accent = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            TarazStatBox(
                title = "میانگین کنکور",
                value = "${faDigits(sim.weightedKonkoorPercent.roundToInt())}٪",
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        // تحلیل وضعیت فرهنگیان و بیشترین اهرم رشد تراز
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.TrendingUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = sim.farhangianReadinessLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                }
                if (sim.topNahaeeLeverageGain > 0 || sim.topKonkoorLeverageGain > 0) {
                    Text(
                        text = "پربازده‌ترین جهش الان: +۲ نمره در «${sim.topNahaeeLeverageSubject}» (حدود +${faDigits(sim.topNahaeeLeverageGain)} تراز) یا +۱۵٪ در «${sim.topKonkoorLeverageSubject}» (حدود +${faDigits(sim.topKonkoorLeverageGain)} تراز).",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = if (expandedSliders) "بستن اسلایدرهای نمره و درصد ▲" else "تنظیم نمرات نهایی و درصد کنکور برای شبیه‌سازی دقیق‌تر ▼",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clickable { expandedSliders = !expandedSliders }
                .padding(vertical = 4.dp)
                .testTag("taraz_toggle_sliders_btn")
        )

        AnimatedVisibility(
            visible = expandedSliders,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.6f))
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "بخش ۱ — نمرات کلیدی نهایی دوازدهم (از ۲۰):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                var showAllSpecs by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
                Konkoor1406TarazCalculator.NAHAEE_SPECS.let { if (showAllSpecs) it else it.take(6) }.forEach { spec ->
                    val current = nahaeeScores[spec.id] ?: spec.defaultScore
                    SliderMiniRow(
                        label = "${spec.title} (ضریب ${faDigits(spec.coefficient.toString())})",
                        valueText = faDigits("%.1f".format(current)),
                        value = current.toFloat(),
                        range = 10f..20f,
                        onValueChange = { nahaeeScores[spec.id] = (it * 2f).roundToInt() / 2.0 }
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = "بخش ۲ — درصدهای کلیدی کنکور انسانی و فرهنگیان:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Konkoor1406TarazCalculator.KONKOOR_SPECS.let { if (showAllSpecs) it else it.take(5) }.forEach { spec ->
                    val current = konkoorPercents[spec.id] ?: spec.defaultPercent
                    SliderMiniRow(
                        label = spec.title,
                        valueText = "${faDigits(current.roundToInt())}٪",
                        value = current.toFloat(),
                        range = 0f..100f,
                        onValueChange = { konkoorPercents[spec.id] = (it / 5f).roundToInt() * 5.0 }
                    )
                }
                androidx.compose.material3.TextButton(onClick = { showAllSpecs = !showAllSpecs }) {
                    Text(if (showAllSpecs) "نمایش خلاصه" else "نمایش همهٔ دروس (${faDigits(Konkoor1406TarazCalculator.NAHAEE_SPECS.size + Konkoor1406TarazCalculator.KONKOOR_SPECS.size)})")
                }
                SliderMiniRow(
                    label = "دفترچه اختصاصی فرهنگیان (هوش + قرائتی)",
                    valueText = "${faDigits(farhangianPercent.roundToInt())}٪",
                    value = farhangianPercent.toFloat(),
                    range = 0f..100f,
                    onValueChange = { farhangianPercent = (it / 5f).roundToInt() * 5.0 }
                )
            }
        }
    }
}

@Composable
private fun TarazStatBox(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isMinimalUi()) TarazStatBoxMinimal(title = title, value = value, accent = accent, modifier = modifier) else TarazStatBoxClassic(title = title, value = value, accent = accent, modifier = modifier)
}

@Composable
private fun TarazStatBoxClassic(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.10f))
            .padding(horizontal = 6.dp, vertical = 10.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TarazStatBoxMinimal(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.10f))
            .padding(horizontal = 6.dp, vertical = 10.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SliderMiniRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) SliderMiniRowMinimal(label = label, valueText = valueText, value = value, range = range, onValueChange = onValueChange) else SliderMiniRowClassic(label = label, valueText = valueText, value = value, range = range, onValueChange = onValueChange)
}

@Composable
private fun SliderMiniRowClassic(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range
        )
    }
}

@Composable
private fun SliderMiniRowMinimal(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range
        )
    }
}
