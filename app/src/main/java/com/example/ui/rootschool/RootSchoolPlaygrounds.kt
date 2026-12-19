package com.example.ui.rootschool

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.rootschool.SoundCombo
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.reading.ArabicAwareText as Text
import kotlin.math.roundToInt

@Composable
internal fun MathRootPlaygrounds() {
    val colors = MaterialTheme.colorScheme
    // 1. Fraction Pizza
    var den by remember { mutableFloatStateOf(4f) }
    var num by remember { mutableFloatStateOf(3f) }
    val d = den.roundToInt().coerceIn(2, 12)
    val n = num.roundToInt().coerceIn(0, d)
    val frac = n.toFloat() / d.toFloat()
    val animSweep by animateFloatAsState(
        targetValue = frac * 360f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "pizza_sweep"
    )

    // 2. Negative Number Elevator
    var elevPos by remember { mutableIntStateOf(-3) }
    val animPos by animateFloatAsState(
        targetValue = (elevPos + 10) / 20f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "elev_pos"
    )

    // 3. Interactive 1..10 Multiplication Explorer
    var mulA by remember { mutableIntStateOf(6) }
    var mulB by remember { mutableIntStateOf(7) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Fraction Pizza Card
        CalmCard(tonal = true, accentBorder = colors.primary.copy(alpha = 0.42f), contentPadding = PaddingValues(16.dp), modifier = Modifier.testTag("root_pizza_playground")) {
            Text("آزمایشگاه ۱: پیتزای کسرِ متحرک!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                val sliceColor = colors.primary
                val crustColor = colors.tertiary
                val emptyColor = colors.surfaceContainerHighest
                val sepColor = colors.surface
                Canvas(modifier = Modifier.size(116.dp)) {
                    val pad = 8f
                    val sz = Size(size.width - pad * 2, size.height - pad * 2)
                    val tl = Offset(pad, pad)
                    drawArc(emptyColor, 0f, 360f, true, tl, sz)
                    drawArc(sliceColor, -90f, animSweep, true, tl, sz)
                    drawArc(crustColor, -90f, 360f, false, tl, sz, style = Stroke(width = 6f))
                    // Slice dividers
                    val stepAngle = (2 * Math.PI) / d
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = sz.width / 2f
                    repeat(d) { i ->
                        val ang = -Math.PI / 2 + i * stepAngle
                        drawLine(
                            sepColor,
                            Offset(cx, cy),
                            Offset(cx + (r * kotlin.math.cos(ang)).toFloat(), cy + (r * kotlin.math.sin(ang)).toFloat()),
                            strokeWidth = 3f
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(text = "کسر: ${faDigits(n)} / ${faDigits(d)}", color = colors.primary)
                    StatusPill(text = "اعشار: ${faDigits("%.2f".format(frac))}", color = colors.tertiary)
                    StatusPill(text = "درصد: ${faDigits((frac * 100).roundToInt())}٪", color = CalmSuccess)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("صورت (چند برش برداشتی؟): ${faDigits(n)}", style = MaterialTheme.typography.labelLarge)
            Slider(value = n.toFloat(), onValueChange = { num = it.coerceIn(0f, d.toFloat()) }, valueRange = 0f..d.toFloat())
            Text("مخرج (پیتزا چند برش است؟): ${faDigits(d)}", style = MaterialTheme.typography.labelLarge)
            Slider(value = den, onValueChange = { den = it; if (num > it) num = it }, valueRange = 2f..12f)
        }

        // Negative Number Elevator
        CalmCard(accentBorder = colors.tertiary.copy(alpha = 0.42f), contentPadding = PaddingValues(16.dp), modifier = Modifier.testTag("root_number_line_playground")) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("آزمایشگاه ۲: آسانسور عددهای منفی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StatusPill(
                    text = if (elevPos > 0) "+${faDigits(elevPos)}" else faDigits(elevPos),
                    color = if (elevPos < 0) colors.error else if (elevPos > 0) CalmSuccess else colors.primary
                )
            }
            Spacer(Modifier.height(10.dp))
            val markerColor = if (elevPos < 0) colors.error else if (elevPos > 0) CalmSuccess else colors.primary
            Canvas(modifier = Modifier.fillMaxWidth().height(54.dp)) {
                val y = size.height / 2f
                val left = 20f
                val right = size.width - 20f
                val span = right - left
                val zeroX = left + span * 0.5f
                drawLine(colors.outlineVariant, Offset(left, y), Offset(right, y), strokeWidth = 6f, cap = StrokeCap.Round)
                drawLine(colors.primary, Offset(zeroX, y - 16f), Offset(zeroX, y + 16f), strokeWidth = 4f, cap = StrokeCap.Round)
                for (i in -10..10) {
                    val x = left + span * ((i + 10) / 20f)
                    drawCircle(colors.outline, radius = 3f, center = Offset(x, y))
                }
                val mx = left + span * animPos
                drawCircle(markerColor.copy(alpha = 0.25f), radius = 22f, center = Offset(mx, y))
                drawCircle(markerColor, radius = 12f, center = Offset(mx, y))
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("۱۰− (بدهکاری)", style = MaterialTheme.typography.labelSmall, color = colors.error)
                    Text("۰ (مرز)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.primary)
                    Text("۱۰+ (دارایی)", style = MaterialTheme.typography.labelSmall, color = CalmSuccess)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { elevPos = (elevPos - 5).coerceAtLeast(-10) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("−۵") }
                OutlinedButton(onClick = { elevPos = (elevPos - 1).coerceAtLeast(-10) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("−۱") }
                Button(onClick = { elevPos = (elevPos + 1).coerceAtMost(10) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("+۱") }
                Button(onClick = { elevPos = (elevPos + 5).coerceAtMost(10) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("+۵") }
            }
        }

        // Interactive Multiplication Card
        CalmCard(accentBorder = colors.secondary.copy(alpha = 0.42f), contentPadding = PaddingValues(16.dp), modifier = Modifier.testTag("root_mul_playground")) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("آزمایشگاه ۳: جدول ضرب زنده", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StatusPill(text = "${faDigits(mulA)} × ${faDigits(mulB)} = ${faDigits(mulA * mulB)}", color = colors.secondary)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (1..10).forEach { a ->
                    FilterChip(
                        selected = mulA == a,
                        onClick = { mulA = a },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(faDigits(a), fontWeight = FontWeight.Bold) }
                    )
                }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (1..10).forEach { b ->
                    FilterChip(
                        selected = mulB == b,
                        onClick = { mulB = b },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(faDigits(b), fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = colors.secondary, selectedLabelColor = colors.onSecondary)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            // Visual Dot Array showing exact meaning of A groups of B
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerLow, RoundedCornerShape(12.dp))
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(mulA) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(mulB) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(colors.primary, RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "یعنی ${faDigits(mulA)} ردیفِ ${faDigits(mulB)} تایی = ${faDigits(mulA * mulB)} دانه! (و ${faDigits(mulA * mulB)} ÷ ${faDigits(mulA)} = ${faDigits(mulB)})",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
internal fun SoundDecoderPlayground(title: String, items: List<SoundCombo>) {
    val colors = MaterialTheme.colorScheme
    var selectedIdx by remember { mutableIntStateOf(0) }
    val active = items[selectedIdx.coerceIn(0, items.lastIndex)]

    CalmCard(tonal = true, accentBorder = colors.primary.copy(alpha = 0.42f), contentPadding = PaddingValues(16.dp), modifier = Modifier.testTag("root_sound_decoder")) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEachIndexed { idx, item ->
                val bg by animateColorAsState(if (idx == selectedIdx) colors.primary else colors.surface, tween(180), label = "sc_bg")
                Surface(
                    onClick = { selectedIdx = idx },
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(hairline(), if (idx == selectedIdx) colors.primary else colors.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = item.symbol,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (idx == selectedIdx) colors.onPrimary else colors.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        AnimatedContent(
            targetState = active,
            transitionSpec = { (fadeIn(tween(200)) + scaleIn(initialScale = 0.94f)).togetherWith(fadeOut(tween(120))) },
            label = "sound_card"
        ) { s ->
            Surface(color = colors.surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.symbol, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = colors.primary)
                    StatusPill(text = s.soundFa, color = colors.tertiary)
                    Spacer(Modifier.height(4.dp))
                    Text("مثال: ${s.exampleWord}  ←  ${s.exampleMeaning}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onSurface)
                    Text(s.tip, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
