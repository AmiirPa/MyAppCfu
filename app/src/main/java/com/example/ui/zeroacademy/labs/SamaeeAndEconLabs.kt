package com.example.ui.zeroacademy.labs

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.reading.ArabicAwareText as Text
import kotlin.math.roundToInt

@Composable
internal fun SamaeeEyeLab() {
    val colors = MaterialTheme.colorScheme
    var selectedCodeIdx by remember { mutableIntStateOf(0) }
    var drillIdx by remember { mutableIntStateOf(0) }
    var showEarHint by remember { mutableStateOf(false) }
    var showEyeHint by remember { mutableStateOf(false) }
    var chosenOption by remember { mutableIntStateOf(-1) }

    val entry = SamaeeEyeLabData.eyeMatrix[selectedCodeIdx]
    val drill = SamaeeEyeLabData.drills[drillIdx]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Ear vs Eye Dual Strategy Card
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalmCard(tonal = true, accentBorder = colors.primary.copy(alpha = 0.4f), contentPadding = PaddingValues(12.dp), modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.GraphicEq, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                    Text("روش سماعی (گوش)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.primary)
                }
                Spacer(Modifier.height(6.dp))
                Text("۱) بلند بخوان و با پا ضرب بگیر.\n۲) فقط ریتم کل بیت را بشنو.\n۳) اگر شبیه شاهنامه/مثنوی/باباطاهر بود در ۲ ثانیه بزن!", style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
            }
            CalmCard(tonal = true, accentBorder = colors.tertiary.copy(alpha = 0.4f), contentPadding = PaddingValues(12.dp), modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.Visibility, contentDescription = null, tint = colors.tertiary, modifier = Modifier.size(18.dp))
                    Text("روش چشمی (خط)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.tertiary)
                }
                Spacer(Modifier.height(6.dp))
                Text("۱) فقط ۴ هجای اول را خط و U بزن.\n۲) کل هجاهای مصراع را بشمار (۱۱/۱۴/۱۵/۱۶).\n۳) با ماتریس زیر قفل کن!", style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
            }
        }

        // 3-Second Eye-Check Matrix
        CalmCard(accentBorder = colors.primary.copy(alpha = 0.35f), contentPadding = PaddingValues(16.dp), modifier = Modifier.testTag("eye_matrix_card")) {
            Text("ماتریس ۳ ثانیه‌ایِ تشخیص از اول مصراع", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SamaeeEyeLabData.eyeMatrix.forEachIndexed { idx, item ->
                    FilterChip(
                        selected = idx == selectedCodeIdx,
                        onClick = { selectedCodeIdx = idx },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("eye_code_$idx"),
                        label = { Text(item.code, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary
                        )
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            AnimatedContent(
                targetState = entry,
                transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(120))) },
                label = "eye_entry"
            ) { e ->
                Surface(color = colors.surfaceContainerLow, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${e.code}  (${e.label})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.primary)
                        e.likelyMeters.forEach { m ->
                            Text("• $m", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                        }
                        Text("گوش: ${e.soundHint}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        StatusPill(text = e.quickRule, color = CalmSuccess)
                    }
                }
            }
        }

        // 4 Visual Poetic Licenses Cheat Card
        CalmCard(contentPadding = PaddingValues(14.dp)) {
            Text("۴ اختیار شاعری چشمی (چرا گاهی هجاها فرق می‌کنند؟)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Spacer(Modifier.height(6.dp))
            listOf(
                "حذف همزهٔ وصل" to "مصراع: «دِل اُفـتاد» ⟶ در گوش می‌خوانیم «دِ لُفـتاد»!",
                "تسکین (ادغام دو کوتاه)" to "دو هجای کوتاهِ پشت هم «U U» ⟶ یک هجای بلند «—» می‌شود!",
                "بلندخوانی مصوت کوتاه (اشباع)" to "«ـِ / ـُ / ـَ» در جایگاه هجای بلند کشیده‌تر خوانده می‌شود.",
                "پایانِ مصراع (همیشه بلند!)" to "هجای آخر مصراع چه «ـَ» باشد چه «با»، همیشه بلند (—) حساب می‌شود!"
            ).forEach { (title, desc) ->
                Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                    Text("• $title: ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.primary)
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(1f))
                }
            }
        }

        // Interactive Ear vs Eye Mini Trainer
        CalmCard(
            tonal = true,
            accentBorder = colors.secondary.copy(alpha = 0.45f),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.testTag("samaee_drill_card")
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("تمرین دوحالته (گوش یا چشم؟)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
                StatusPill(text = "${faDigits(drillIdx + 1)} از ${faDigits(SamaeeEyeLabData.drills.size)}", color = colors.secondary)
            }
            Spacer(Modifier.height(10.dp))
            Surface(color = colors.surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "«${drill.verse}»",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showEarHint = !showEarHint },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text(if (showEarHint) "بستن سرنخ گوشی" else "سرنخ گوشی")
                }
                OutlinedButton(
                    onClick = { showEyeHint = !showEyeHint },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text(if (showEyeHint) "بستن سرنخ چشمی" else "سرنخ چشمی")
                }
            }
            AnimatedVisibility(visible = showEarHint) {
                Text("گوش: ${drill.earHint}", style = MaterialTheme.typography.bodySmall, color = colors.primary, modifier = Modifier.padding(top = 6.dp))
            }
            AnimatedVisibility(visible = showEyeHint) {
                Text("چشم: ${drill.eyeFirstFour}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = colors.tertiary, modifier = Modifier.padding(top = 4.dp))
            }
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                drill.options.forEachIndexed { idx, opt ->
                    val answered = chosenOption != -1
                    val isCorrect = idx == drill.correctIndex
                    val isPicked = idx == chosenOption
                    val bg = when {
                        !answered -> colors.surfaceContainerLow
                        isCorrect -> CalmSuccess.copy(alpha = 0.22f)
                        isPicked -> colors.errorContainer
                        else -> colors.surfaceContainerLow
                    }
                    Surface(
                        onClick = { chosenOption = idx },
                        shape = RoundedCornerShape(12.dp),
                        color = bg,
                        border = BorderStroke(hairline(), if (answered && isCorrect) CalmSuccess else colors.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("samaee_opt_$idx")
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }
            AnimatedVisibility(visible = chosenOption != -1) {
                Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (chosenOption == drill.correctIndex) "آفرین درست زدی! ${drill.explanation}" else "این یکی نبود؛ ${drill.explanation}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (chosenOption == drill.correctIndex) CalmSuccess else colors.error
                    )
                    Button(
                        onClick = {
                            drillIdx = (drillIdx + 1) % SamaeeEyeLabData.drills.size
                            chosenOption = -1
                            showEarHint = false
                            showEyeHint = false
                        },
                        shape = androidx.compose.foundation.shape.CircleShape,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("بیت بعدی")
                    }
                }
            }
        }
    }
}

@Composable
internal fun FastEconomicsLab() {
    val colors = MaterialTheme.colorScheme
    // 1. Profit live slider state
    var price by remember { mutableFloatStateOf(50f) }
    var qty by remember { mutableFloatStateOf(100f) }
    var fixedCost by remember { mutableFloatStateOf(1200f) }
    var varCost by remember { mutableFloatStateOf(20f) }
    val (rev, cost, prof) = remember(price, qty, fixedCost, varCost) {
        FastEconMath.profit(price.roundToInt(), qty.roundToInt(), fixedCost.roundToInt(), varCost.roundToInt())
    }
    val maxVal = maxOf(rev, cost, 1).toFloat()
    val revFrac by animateFloatAsState(rev / maxVal, animationSpec = spring(stiffness = Spring.StiffnessLow), label = "rev_bar")
    val costFrac by animateFloatAsState(cost / maxVal, animationSpec = spring(stiffness = Spring.StiffnessLow), label = "cost_bar")

    // 2. Inflation state
    var prevIdx by remember { mutableFloatStateOf(100f) }
    var newIdx by remember { mutableFloatStateOf(125f) }
    val inflRate = remember(prevIdx, newIdx) { FastEconMath.inflationRatePercent(prevIdx, newIdx) }
    val basketScale by animateFloatAsState(
        targetValue = (100f / (100f + inflRate.coerceAtLeast(0f))).coerceIn(0.25f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "basket_scale"
    )

    // 3. Unemployment state
    var employed by remember { mutableFloatStateOf(24f) }
    var unemployed by remember { mutableFloatStateOf(6f) }
    val unempRate = remember(employed, unemployed) {
        FastEconMath.unemploymentRatePercent(employed.roundToInt(), unemployed.roundToInt())
    }

    var expandedTrick by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Live Profit / Cost / Revenue Animated Bars
        CalmCard(tonal = true, accentBorder = colors.primary.copy(alpha = 0.4f), contentPadding = PaddingValues(16.dp), modifier = Modifier.testTag("econ_profit_card")) {
            Text("۱) ماشینِ سود و زیان با نمودار زنده", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Text("فرمول: سود = (قیمت × تعداد) − (هزینه ثابت + هزینه متغیر × تعداد)", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))

            val revColor = CalmSuccess
            val costColor = colors.error
            Canvas(modifier = Modifier.fillMaxWidth().height(72.dp)) {
                val trackW = size.width
                drawRoundRect(colors.surfaceContainerHighest, Offset(0f, 6f), Size(trackW, 24f), CornerRadius(12f, 12f))
                drawRoundRect(revColor, Offset(0f, 6f), Size(trackW * revFrac.coerceIn(0f, 1f), 24f), CornerRadius(12f, 12f))
                drawRoundRect(colors.surfaceContainerHighest, Offset(0f, 42f), Size(trackW, 24f), CornerRadius(12f, 12f))
                drawRoundRect(costColor, Offset(0f, 42f), Size(trackW * costFrac.coerceIn(0f, 1f), 24f), CornerRadius(12f, 12f))
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("درآمد کل: ${faDigits(rev)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = CalmSuccess)
                Text("هزینه کل: ${faDigits(cost)}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.error)
            }
            Spacer(Modifier.height(4.dp))
            StatusPill(
                text = if (prof >= 0) "سود خالص = +${faDigits(prof)}" else "زیان = ${faDigits(prof)}",
                color = if (prof >= 0) CalmSuccess else colors.error
            )
            Spacer(Modifier.height(8.dp))
            Text("قیمت فروش هر واحد: ${faDigits(price.roundToInt())}   |   تعداد: ${faDigits(qty.roundToInt())}", style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
            Slider(value = price, onValueChange = { price = it }, valueRange = 10f..120f)
            Slider(value = qty, onValueChange = { qty = it }, valueRange = 20f..200f)
            Text("هزینه ثابت: ${faDigits(fixedCost.roundToInt())}   |   هزینه متغیر واحد: ${faDigits(varCost.roundToInt())}", style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
            Slider(value = fixedCost, onValueChange = { fixedCost = it }, valueRange = 200f..4000f)
            Slider(value = varCost, onValueChange = { varCost = it }, valueRange = 5f..80f)
        }

        // Inflation & Shrinking Purchasing Power
        CalmCard(accentBorder = colors.tertiary.copy(alpha = 0.4f), contentPadding = PaddingValues(16.dp), modifier = Modifier.testTag("econ_inflation_card")) {
            Text("۲) تورم و آب شدنِ قدرت خرید (تصویری!)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Text("فرمول: نرخ تورم = (شاخص جدید − قبلی) ÷ قبلی × ۱۰۰", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            val basketColor = colors.tertiary
            Canvas(modifier = Modifier.fillMaxWidth().height(42.dp)) {
                drawRoundRect(colors.surfaceContainerHighest, Offset(0f, 8f), Size(size.width, 26f), CornerRadius(13f, 13f))
                drawRoundRect(basketColor, Offset(0f, 8f), Size(size.width * basketScale, 26f), CornerRadius(13f, 13f))
            }
            Text(
                text = "نرخ تورم = ${faDigits("%.1f".format(inflRate))}٪   |   قدرت خرید باقیمانده = ${faDigits("%.0f".format(basketScale * 100))}٪",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.tertiary
            )
            Text("شاخص سال قبل: ${faDigits(prevIdx.roundToInt())}   |   شاخص امسال: ${faDigits(newIdx.roundToInt())}", style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
            Slider(value = prevIdx, onValueChange = { prevIdx = it }, valueRange = 80f..200f)
            Slider(value = newIdx, onValueChange = { newIdx = it }, valueRange = 80f..350f)
        }

        // Unemployment Rate
        CalmCard(accentBorder = colors.secondary.copy(alpha = 0.4f), contentPadding = PaddingValues(16.dp), modifier = Modifier.testTag("econ_unemployment_card")) {
            Text("۳) نرخ بیکاری (تلهٔ جمعیت فعال!)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Text("قانون طلایی: مخرج کسر فقط «جمعیت فعال = شاغل + بیکار» است! دانشجو و خانه‌دار و بازنشسته را بیرون بینداز!", style = MaterialTheme.typography.bodySmall, color = colors.error, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "شاغل: ${faDigits(employed.roundToInt())} م | بیکار: ${faDigits(unemployed.roundToInt())} م | نرخ بیکاری: ${faDigits("%.1f".format(unempRate))}٪",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.primary
            )
            Slider(value = employed, onValueChange = { employed = it }, valueRange = 5f..50f)
            Slider(value = unemployed, onValueChange = { unemployed = it }, valueRange = 0f..20f)
        }

        // 7 Mental Math Tricks
        Text("۴) شگردهای محاسبهٔ سریع بی‌ماشین‌حساب", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
        FastEconMath.mentalTricks.forEachIndexed { idx, trick ->
            val open = expandedTrick == idx
            CalmCard(
                onClick = { expandedTrick = if (open) -1 else idx },
                tonal = open,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.testTag("econ_trick_$idx")
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(trick.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.primary)
                        Text(trick.formula, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    StatusPill(text = trick.demoInputLabel, color = CalmSuccess)
                }
                AnimatedVisibility(visible = open) {
                    Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        trick.steps.forEach { step ->
                            Text(step, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
                        }
                        Spacer(Modifier.height(4.dp))
                        StatusPill(text = "جواب برق‌آسا: ${trick.resultLabel}", color = colors.primary)
                    }
                }
            }
        }
    }
}
