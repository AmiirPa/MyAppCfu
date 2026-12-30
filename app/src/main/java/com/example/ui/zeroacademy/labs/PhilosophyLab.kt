package com.example.ui.zeroacademy.labs

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.StatusPill
import com.example.ui.calm.reading.ArabicAwareText as Text

@Composable
internal fun PhilosophyAndLogicLab() {
    val colors = MaterialTheme.colorScheme
    var venn by remember { mutableStateOf(VennRelation.OMOOM_MEN_VAJH) }
    var sqRule by remember { mutableIntStateOf(0) } // 0=تناقض 1=تضاد 2=داخل در تضاد 3=تداخل
    var sylIdx by remember { mutableIntStateOf(0) }
    var showConclusion by remember { mutableStateOf(false) }
    var visualMode by remember { mutableStateOf(PhilosophyVisualMode.TASHKIK) }

    val animOffset by animateFloatAsState(
        targetValue = venn.offsetFraction,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "venn_offset"
    )
    val animRightScale by animateFloatAsState(
        targetValue = venn.rightScale,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "venn_scale"
    )

    val motionActive = com.example.ui.calm.art.LocalArtMotionActive.current &&
        !com.example.ui.calm.art.reduceMotion()
    val waveState: androidx.compose.runtime.State<Float> = if (motionActive) {
        val infinite = rememberInfiniteTransition(label = "philo_anim")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2_200), RepeatMode.Restart),
            label = "wave"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0.45f) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Animated Venn Diagram for 4 Logical Relations
        CalmCard(tonal = true, accentBorder = colors.primary.copy(alpha = 0.4f), contentPadding = PaddingValues(16.dp), modifier = Modifier.testTag("logic_venn_card")) {
            Text("۱) نمودار ونِ متحرک — ۴ نسبت بین دو مفهوم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VennRelation.entries.forEach { rel ->
                    FilterChip(
                        selected = rel == venn,
                        onClick = { venn = rel },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("venn_${rel.name.lowercase()}"),
                        label = { Text(rel.title.substringBefore(" ("), maxLines = 1, softWrap = false, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary
                        )
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            val circleA = colors.primary
            val circleB = colors.tertiary
            Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val baseR = minOf(size.width * 0.22f, size.height * 0.40f)
                val shift = baseR * animOffset
                val leftCenter = Offset(cx - shift, cy)
                val rightCenter = Offset(cx + shift, cy)
                drawCircle(circleA.copy(alpha = 0.22f), radius = baseR, center = leftCenter)
                drawCircle(circleA, radius = baseR, center = leftCenter, style = Stroke(width = 5f))
                val rB = baseR * animRightScale
                drawCircle(circleB.copy(alpha = 0.28f), radius = rB, center = rightCenter)
                drawCircle(circleB, radius = rB, center = rightCenter, style = Stroke(width = 5f))
            }
            AnimatedContent(targetState = venn, transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(120))) }, label = "venn_text") { v ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(v.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.primary)
                        StatusPill(text = v.badge, color = colors.tertiary)
                    }
                    Text("مثال خیابانی: ${v.examplePair}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.onSurface)
                    Text(v.everydayStory, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    StatusPill(text = v.validStatements, color = CalmSuccess)
                }
            }
        }

        // 2. Square of Opposition Canvas
        CalmCard(accentBorder = colors.secondary.copy(alpha = 0.4f), contentPadding = PaddingValues(16.dp), modifier = Modifier.testTag("logic_square_card")) {
            Text("۲) مربع تقابل (الف، ه، ی، و — بدون حفظ خشک!)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Spacer(Modifier.height(8.dp))
            val sqLabels = listOf("تناقض (ضربدری!)", "تضاد (بالا)", "داخل در تضاد (پایین)", "تداخل (عمودی)")
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sqLabels.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = idx == sqRule,
                        onClick = { sqRule = idx },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(label, maxLines = 1, softWrap = false) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            val activeLine = colors.primary
            val mutedLine = colors.outlineVariant
            val dotColor = colors.tertiary
            Canvas(modifier = Modifier.fillMaxWidth().height(126.dp)) {
                val left = size.width * 0.24f
                val right = size.width * 0.76f
                val top = 24f
                val bottom = size.height - 24f
                val tl = Offset(left, top)
                val tr = Offset(right, top)
                val bl = Offset(left, bottom)
                val br = Offset(right, bottom)

                drawLine(if (sqRule == 1) activeLine else mutedLine, tl, tr, strokeWidth = if (sqRule == 1) 8f else 3f, cap = StrokeCap.Round)
                drawLine(if (sqRule == 2) activeLine else mutedLine, bl, br, strokeWidth = if (sqRule == 2) 8f else 3f, cap = StrokeCap.Round)
                drawLine(if (sqRule == 3) activeLine else mutedLine, tl, bl, strokeWidth = if (sqRule == 3) 8f else 3f, cap = StrokeCap.Round)
                drawLine(if (sqRule == 3) activeLine else mutedLine, tr, br, strokeWidth = if (sqRule == 3) 8f else 3f, cap = StrokeCap.Round)
                drawLine(if (sqRule == 0) activeLine else mutedLine, tl, br, strokeWidth = if (sqRule == 0) 8f else 3f, cap = StrokeCap.Round)
                drawLine(if (sqRule == 0) activeLine else mutedLine, tr, bl, strokeWidth = if (sqRule == 0) 8f else 3f, cap = StrokeCap.Round)

                listOf(tl, tr, bl, br).forEach { pt ->
                    drawCircle(dotColor, radius = 14f, center = pt)
                }
            }
            val sqInfo = when (sqRule) {
                0 -> "تناقض (موجبه کلی ⇄ سالبه جزئی | سالبه کلی ⇄ موجبه جزئی): مثل شب و روز! محال است هر دو درست یا هر دو غلط باشند!"
                1 -> "تضاد (هر الف ب است ⇄ هیچ الف ب نیست): نمی‌توانند هر دو درست باشند، ولی می‌توانند هر دو غلط باشند (مثل «همه پزشکند» و «هیچ‌کس پزشک نیست»)."
                2 -> "داخل در تضاد (بعضی الف ب است ⇄ بعضی الف ب نیست): نمی‌توانند هر دو غلط باشند، ولی می‌توانند هر دو درست باشند!"
                else -> "تداخل (کلی ⟶ جزئی): اگر کل درست باشد، جزئی‌اش حتماً درست است! ولی برعکسش قطعی نیست!"
            }
            Text(sqInfo, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
        }

        // 3. Syllogism Middle-Term Dissolver
        val syl = PhilosophyLabData.syllogisms[sylIdx]
        CalmCard(tonal = true, accentBorder = CalmSuccess.copy(alpha = 0.45f), contentPadding = PaddingValues(16.dp), modifier = Modifier.testTag("logic_syllogism_card")) {
            Text("۳) ماشین قیاس (حذفِ جادوییِ حدّ وسط!)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PhilosophyLabData.syllogisms.forEachIndexed { idx, _ ->
                    FilterChip(
                        selected = idx == sylIdx,
                        onClick = { sylIdx = idx; showConclusion = false },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text("مثال ${idx + 1}", maxLines = 1, softWrap = false) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(syl.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.primary)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = colors.surfaceContainerHighest, shape = RoundedCornerShape(10.dp)) {
                    Text(syl.minorPrefix, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
                }
                Surface(color = if (showConclusion) colors.errorContainer else colors.tertiaryContainer, shape = RoundedCornerShape(10.dp)) {
                    Text(syl.middleTerm, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (showConclusion) colors.onErrorContainer else colors.onTertiaryContainer, modifier = Modifier.padding(8.dp))
                }
                Text(syl.minorNote, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = if (showConclusion) colors.errorContainer else colors.tertiaryContainer, shape = RoundedCornerShape(10.dp)) {
                    Text(syl.middleTerm, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (showConclusion) colors.onErrorContainer else colors.onTertiaryContainer, modifier = Modifier.padding(8.dp))
                }
                Surface(color = colors.secondaryContainer, shape = RoundedCornerShape(10.dp)) {
                    Text(syl.majorPredicate, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { showConclusion = !showConclusion },
                shape = androidx.compose.foundation.shape.CircleShape,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text(if (showConclusion) "پنهان کردن نتیجه" else "حد وسط را خط بزن و نتیجه را بساز!")
            }
            AnimatedVisibility(visible = showConclusion) {
                Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusPill(text = syl.conclusion, color = CalmSuccess)
                    Text(syl.moodLabel, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
            }
        }

        // 4. Visual Philosophy Metaphors (Animated Canvas!)
        CalmCard(accentBorder = colors.primary.copy(alpha = 0.4f), contentPadding = PaddingValues(16.dp), modifier = Modifier.testTag("philosophy_metaphors_card")) {
            Text("۴) فلسفه به زبانِ ساده با تصویر متحرک!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PhilosophyVisualMode.entries.forEach { m ->
                    FilterChip(
                        selected = m == visualMode,
                        onClick = { visualMode = m },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(m.title.substringBefore(" ("), maxLines = 1, softWrap = false, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary
                        )
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            val c1 = colors.primary
            val c2 = colors.tertiary
            val c3 = CalmSuccess
            Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                val wave = waveState.value
                val cy = size.height / 2f
                when (visualMode) {
                    PhilosophyVisualMode.TASHKIK -> {
                        // Concentric expanding light rings (candle -> lamp -> sun)
                        val cx = size.width / 2f
                        listOf(0.25f, 0.50f, 0.78f, 1.0f).forEachIndexed { idx, base ->
                            val r = (base + wave * 0.14f) * (size.height * 0.48f)
                            drawCircle(c2.copy(alpha = 0.55f - idx * 0.11f), radius = r, center = Offset(cx, cy))
                        }
                        drawCircle(c1, radius = 14f, center = Offset(cx, cy))
                    }
                    PhilosophyVisualMode.HARAKAT_JOHARI -> {
                        // Moving film-strip frames evolving smoothly
                        val count = 5
                        val step = size.width / (count + 1)
                        repeat(count) { i ->
                            val shift = (wave * step) % step
                            val x = 16f + i * step + shift * 0.45f
                            val h = 28f + i * 10f
                            drawRoundRect(c3.copy(alpha = 0.25f + i * 0.15f), Offset(x, cy - h / 2f), Size(38f, h), CornerRadius(10f, 10f))
                        }
                    }
                    PhilosophyVisualMode.ESALAT_VOJOOD -> {
                        // Solid real block (وجود) vs dashed empty frame (ماهیت)
                        drawRoundRect(c1, Offset(size.width * 0.14f, cy - 30f), Size(size.width * 0.28f, 60f), CornerRadius(16f, 16f))
                        drawRoundRect(c2.copy(alpha = 0.35f + 0.3f * wave), Offset(size.width * 0.58f, cy - 30f), Size(size.width * 0.28f, 60f), CornerRadius(16f, 16f), style = Stroke(width = 5f))
                    }
                    PhilosophyVisualMode.ELLIYAT -> {
                        // Cascading dominoes tipping one after another
                        val count = 5
                        val spacing = size.width * 0.16f
                        val startX = size.width * 0.18f
                        repeat(count) { i ->
                            val px = startX + i * spacing
                            val progress = ((wave * 5f) - i).coerceIn(0f, 1f)
                            val angle = progress * 42f
                            rotate(degrees = angle, pivot = Offset(px, cy + 32f)) {
                                drawRoundRect(if (progress > 0.2f) c1 else c2, Offset(px - 10f, cy - 30f), Size(20f, 62f), CornerRadius(6f, 6f))
                            }
                        }
                    }
                }
            }
            AnimatedContent(targetState = visualMode, transitionSpec = { (fadeIn(tween(180)) + scaleIn(initialScale = 0.96f)).togetherWith(fadeOut(tween(120))) }, label = "philo_mode") { m ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(m.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.primary)
                        StatusPill(text = m.badge, color = colors.secondary)
                    }
                    Text(m.streetExplanation, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
                    Text(m.thinkerNote, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, textAlign = TextAlign.Start)
                }
            }
        }

        // 5. Common Fallacies Quick Shield
        Text("۵) سپرِ ضدِ مغالطه (پرتست‌ترین‌های منطق!)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
        PhilosophyLabData.fallacies.forEach { (name, example, rule) ->
            CalmCard(contentPadding = PaddingValues(12.dp)) {
                Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.error)
                Spacer(Modifier.height(2.dp))
                Text(example, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                Spacer(Modifier.height(4.dp))
                StatusPill(text = rule, color = colors.tertiary)
            }
        }
    }
}
