package com.example.ui.zeroacademy.labs

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.reading.ArabicAwareText as Text
import kotlinx.coroutines.delay

@Composable
internal fun EnglishGrammarLab() {
    val colors = MaterialTheme.colorScheme
    var selectedIdx by remember { mutableIntStateOf(0) }
    var passiveView by remember { mutableStateOf(false) }
    val topic = EnglishGrammarLabData.topics[selectedIdx]

    val motionActive = com.example.ui.calm.art.LocalArtMotionActive.current &&
        !com.example.ui.calm.art.reduceMotion()
    val pulseState: androidx.compose.runtime.State<Float> = if (motionActive) {
        val infinite = rememberInfiniteTransition(label = "en_timeline")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1_800), RepeatMode.Restart),
            label = "pulse"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0.5f) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Horizontal Topic Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EnglishGrammarLabData.topics.forEachIndexed { idx, t ->
                FilterChip(
                    selected = idx == selectedIdx,
                    onClick = { selectedIdx = idx },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("en_grammar_chip_${t.mode.name.lowercase()}"),
                    label = { Text(t.nameFa.substringBefore(" ("), maxLines = 1, softWrap = false, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.primary,
                        selectedLabelColor = colors.onPrimary
                    )
                )
            }
        }

        // Animated Timeline Card
        CalmCard(
            tonal = true,
            accentBorder = colors.primary.copy(alpha = 0.4f),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.testTag("en_timeline_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(topic.nameFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(topic.nameEn, style = MaterialTheme.typography.labelLarge, color = colors.primary, fontWeight = FontWeight.Bold)
                    }
                }
                StatusPill(text = "خط زمان متحرک", color = colors.primary)
            }
            Spacer(Modifier.height(10.dp))

            // Canvas Timeline (Explicitly LTR: Past -> NOW -> Future)
            val lineColor = colors.outline.copy(alpha = 0.6f)
            val nowColor = colors.tertiary
            val activeColor = colors.primary
            val secondaryColor = CalmSuccess

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
                        val pulse = pulseState.value
                        val y = size.height * 0.52f
                        val startX = 24f
                        val endX = size.width - 24f
                        val span = endX - startX
                        val nowX = startX + span * 0.50f

                        // Base axis line
                        drawLine(lineColor, Offset(startX, y), Offset(endX, y), strokeWidth = 5f, cap = StrokeCap.Round)
                        // NOW vertical marker
                        drawLine(nowColor, Offset(nowX, y - 34f), Offset(nowX, y + 34f), strokeWidth = 4f, cap = StrokeCap.Round)

                        when (topic.mode) {
                            TimelineMode.SIMPLE_PRESENT -> {
                                listOf(0.18f, 0.34f, 0.50f, 0.66f, 0.82f).forEachIndexed { i, frac ->
                                    val x = startX + span * frac
                                    val r = if (i == ((pulse * 5).toInt() % 5)) 13f else 8f
                                    drawCircle(activeColor, radius = r, center = Offset(x, y))
                                }
                            }
                            TimelineMode.PRESENT_CONTINUOUS -> {
                                val barW = span * (0.14f + 0.12f * pulse)
                                drawRoundRect(activeColor.copy(alpha = 0.32f), Offset(nowX - barW / 2f, y - 16f), Size(barW, 32f), CornerRadius(14f, 14f))
                                drawCircle(activeColor, radius = 11f + 4f * pulse, center = Offset(nowX, y))
                            }
                            TimelineMode.SIMPLE_PAST -> {
                                val px = startX + span * 0.24f
                                drawCircle(activeColor, radius = 14f, center = Offset(px, y))
                                drawCircle(activeColor.copy(alpha = 1f - pulse), radius = 14f + 16f * pulse, center = Offset(px, y))
                            }
                            TimelineMode.PAST_CONTINUOUS -> {
                                val bx = startX + span * 0.12f
                                val bw = span * 0.28f
                                drawRoundRect(activeColor.copy(alpha = 0.35f), Offset(bx, y - 16f), Size(bw, 32f), CornerRadius(14f, 14f))
                                val cutX = bx + bw * 0.62f
                                drawLine(colors.error, Offset(cutX, y - 28f), Offset(cutX, y + 28f), strokeWidth = 5f, cap = StrokeCap.Round)
                                drawCircle(colors.error, radius = 7f + 4f * pulse, center = Offset(cutX, y))
                            }
                            TimelineMode.PRESENT_PERFECT -> {
                                val bx = startX + span * 0.20f
                                val endBridge = bx + (nowX - bx) * (0.3f + 0.7f * pulse)
                                drawLine(secondaryColor, Offset(bx, y - 18f), Offset(endBridge, y - 18f), strokeWidth = 10f, cap = StrokeCap.Round)
                                drawCircle(secondaryColor, radius = 11f, center = Offset(bx, y))
                                drawCircle(nowColor, radius = 10f, center = Offset(nowX, y))
                            }
                            TimelineMode.PAST_PERFECT -> {
                                val firstX = startX + span * 0.15f
                                val secondX = startX + span * 0.34f
                                drawCircle(secondaryColor, radius = 13f + 3f * pulse, center = Offset(firstX, y))
                                drawCircle(activeColor, radius = 10f, center = Offset(secondX, y))
                                drawLine(secondaryColor, Offset(firstX, y - 20f), Offset(secondX, y - 20f), strokeWidth = 5f, cap = StrokeCap.Round)
                            }
                            TimelineMode.FUTURE_WILL, TimelineMode.FUTURE_GOING_TO -> {
                                val fx = startX + span * 0.78f
                                val arrowX = nowX + (fx - nowX) * pulse
                                drawLine(activeColor, Offset(nowX, y), Offset(arrowX, y), strokeWidth = 8f, cap = StrokeCap.Round)
                                drawCircle(activeColor, radius = 13f, center = Offset(fx, y))
                            }
                            TimelineMode.PASSIVE -> {
                                val x1 = startX + span * 0.28f
                                val x2 = startX + span * 0.72f
                                val swapX = x1 + (x2 - x1) * pulse
                                drawCircle(secondaryColor, radius = 14f, center = Offset(swapX, y - 12f))
                                drawCircle(activeColor, radius = 12f, center = Offset(x1 + x2 - swapX, y + 12f))
                            }
                            TimelineMode.CONDITIONALS -> {
                                val ifX = startX + span * 0.26f
                                val resX = startX + span * 0.74f
                                drawRoundRect(activeColor.copy(alpha = 0.25f), Offset(ifX - 30f, y - 18f), Size(60f, 36f), CornerRadius(12f, 12f))
                                drawRoundRect(secondaryColor.copy(alpha = 0.25f), Offset(resX - 30f, y - 18f), Size(60f, 36f), CornerRadius(12f, 12f))
                                val travel = ifX + 30f + (resX - ifX - 60f) * pulse
                                drawCircle(activeColor, radius = 9f, center = Offset(travel, y))
                            }
                            TimelineMode.MODALS, TimelineMode.GERUND_INFINITIVE -> {
                                val x = startX + span * (0.28f + 0.44f * pulse)
                                drawRoundRect(activeColor.copy(alpha = 0.2f), Offset(startX + span * 0.22f, y - 16f), Size(span * 0.56f, 32f), CornerRadius(16f, 16f))
                                drawCircle(secondaryColor, radius = 10f, center = Offset(x, y))
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("PAST (گذشته)", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    Text("NOW (الان)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.tertiary)
                    Text("FUTURE (آینده)", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Formula Lego Blocks
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    topic.formulaBlocks.forEachIndexed { idx, block ->
                        Surface(
                            color = when (idx) {
                                0 -> colors.surfaceContainerHighest
                                1 -> colors.primary
                                else -> colors.secondaryContainer
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = block,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = when (idx) {
                                    0 -> colors.onSurface
                                    1 -> colors.onPrimary
                                    else -> colors.onSecondaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        if (idx < topic.formulaBlocks.lastIndex) {
                            Text("+", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.primary)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("تشبیه ساده: ${topic.persianAnalogy}", style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
            Spacer(Modifier.height(6.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Surface(color = colors.surface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(topic.exampleEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.primary)
                        Text("نشانه‌ها: ${topic.keywords}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("معنی: ${topic.exampleFa}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text("تلهٔ امتحانی: ${topic.trapTip}", style = MaterialTheme.typography.labelMedium, color = colors.error, fontWeight = FontWeight.SemiBold)
        }

        // Interactive Active ⇄ Passive Block Swapper
        CalmCard(
            accentBorder = CalmSuccess.copy(alpha = 0.4f),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.testTag("en_passive_swapper")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("تبدیل جادویی معلوم ⇄ مجهول", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
                OutlinedButton(
                    onClick = { passiveView = !passiveView },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("en_swap_button")
                ) {
                    Icon(Icons.Outlined.SwapHoriz, contentDescription = "جابه‌جایی", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (passiveView) "ببین معلوم" else "بکن مجهول")
                }
            }
            Spacer(Modifier.height(10.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                AnimatedContent(
                    targetState = passiveView,
                    transitionSpec = { (fadeIn(tween(240)) + scaleIn(initialScale = 0.92f)).togetherWith(fadeOut(tween(140))) },
                    label = "swap_passive"
                ) { isPassive ->
                    val blocks = if (!isPassive) {
                        listOf(
                            "Hafez" to colors.surfaceContainerHighest,
                            "wrote" to colors.primaryContainer,
                            "the book" to colors.tertiaryContainer
                        )
                    } else {
                        listOf(
                            "The book" to colors.tertiaryContainer,
                            "was written" to colors.primary,
                            "by Hafez" to colors.surfaceContainerHighest
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        blocks.forEachIndexed { idx, (word, bg) ->
                            val fg = if (isPassive && idx == 1) colors.onPrimary else colors.onSurface
                            Surface(color = bg, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                Text(
                                    text = word,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = fg,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (passiveView) "مفعول (The book) پرید جلو! فعل شد: be هم‌زمان + شکل سوم (was written)!" else "در حالت معلوم فاعل (Hafez) اول است. دکمهٔ «بکن مجهول» را بزن تا جابه‌جایی را ببینی!",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AroozQafiehLab() {
    val colors = MaterialTheme.colorScheme
    var meterIdx by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var activeBeat by remember { mutableIntStateOf(-1) }
    var slowMode by remember { mutableStateOf(true) }
    var selectedQafiehIdx by remember { mutableIntStateOf(0) }

    val meter = AroozQafiehLabData.meters[meterIdx]

    LaunchedEffect(isPlaying, meterIdx, slowMode) {
        if (!isPlaying) {
            activeBeat = -1
            return@LaunchedEffect
        }
        val baseMs = if (slowMode) 480L else 280L
        var i = 0
        while (isPlaying) {
            activeBeat = i
            val isLong = meter.pattern[i]
            delay(if (isLong) (baseMs * 1.45).toLong() else baseMs)
            i = (i + 1) % meter.syllables.size
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Meter Picker
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AroozQafiehLabData.meters.forEachIndexed { idx, m ->
                FilterChip(
                    selected = idx == meterIdx,
                    onClick = {
                        meterIdx = idx
                        activeBeat = -1
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("arooz_meter_${m.id}"),
                    label = { Text(m.name.substringBefore(" محذوف").substringBefore(" سالم"), maxLines = 1, softWrap = false, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.primary,
                        selectedLabelColor = colors.onPrimary
                    )
                )
            }
        }

        // Live Beat Metronome Card
        CalmCard(
            tonal = true,
            accentBorder = colors.primary.copy(alpha = 0.42f),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.testTag("arooz_metronome_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(meter.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
                    Text("${meter.family} · ${meter.afail}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                StatusPill(text = meter.firstFourCode, color = colors.tertiary)
            }
            Spacer(Modifier.height(10.dp))
            Surface(color = colors.surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "«${meter.verseText}»",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.height(12.dp))

            // Animated Visual Syllable Blocks (long = wide bar, short = compact pill)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                meter.syllables.forEachIndexed { idx, syl ->
                    val isLong = meter.pattern[idx]
                    val isHit = idx == activeBeat
                    val scale by animateFloatAsState(
                        targetValue = if (isHit) 1.16f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "syl_scale"
                    )
                    val bg by animateColorAsState(
                        targetValue = when {
                            isHit -> colors.primary
                            isLong -> colors.secondaryContainer
                            else -> colors.tertiaryContainer
                        },
                        animationSpec = tween(120),
                        label = "syl_bg"
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(if (isHit) 2.dp else hairline(), if (isHit) colors.onPrimary else Color.Transparent),
                            modifier = Modifier
                                .scale(scale)
                                .width(if (isLong) 52.dp else 36.dp)
                                .height(46.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = syl,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isHit) colors.onPrimary else colors.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (isLong) "—" else "U",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isHit) colors.onPrimary else colors.onSurfaceVariant
                                )
                            }
                        }
                        if (meter.isDori && idx == 6) {
                            Surface(
                                color = colors.errorContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(start = 6.dp)
                            ) {
                                Text(
                                    "مکث!",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { isPlaying = !isPlaying },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = if (isPlaying) colors.error else colors.primary),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("arooz_play_button")
                ) {
                    Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPlaying) "توقف ضرب" else "پخش ضرب‌آهنگ زنده")
                }
                OutlinedButton(
                    onClick = { slowMode = !slowMode },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (slowMode) "آهسته" else "سریع")
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("سرنخ گوشی (سماعی): ${meter.earHook}", style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
            Spacer(Modifier.height(2.dp))
            Text("سرنخ چشمی: ${meter.eyeTip}", style = MaterialTheme.typography.bodySmall, color = CalmSuccess, fontWeight = FontWeight.SemiBold)
        }

        // 9-Rule Qafieh Surgery Lab
        CalmCard(
            accentBorder = colors.tertiary.copy(alpha = 0.4f),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.testTag("qafieh_surgery_card")
        ) {
            Text(
                text = "جراحی قافیه — ۹ قانون و تبصرهٔ طلایی",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AroozQafiehLabData.qafiehRules.forEachIndexed { idx, r ->
                    FilterChip(
                        selected = idx == selectedQafiehIdx,
                        onClick = { selectedQafiehIdx = idx },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text("قانون ${faDigits(r.number)}", maxLines = 1, softWrap = false) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            val rule = AroozQafiehLabData.qafiehRules[selectedQafiehIdx]
            AnimatedContent(
                targetState = rule,
                transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(120))) },
                label = "qafieh_rule"
            ) { r ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${faDigits(r.number)}) ${r.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.primary)
                    Text(r.ruleSummary, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(color = colors.secondaryContainer.copy(alpha = 0.65f), shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                            Text(r.highlightExampleA, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = colors.onSecondaryContainer, modifier = Modifier.padding(10.dp))
                        }
                        Surface(color = colors.tertiaryContainer.copy(alpha = 0.65f), shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                            Text(r.highlightExampleB, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = colors.onTertiaryContainer, modifier = Modifier.padding(10.dp))
                        }
                    }
                    StatusPill(text = r.sharedCore, color = CalmSuccess)
                    Text("دام کنکور: ${r.trapNote}", style = MaterialTheme.typography.bodySmall, color = colors.error)
                }
            }
        }
    }
}
