package com.example.ui.zeroacademy.labs

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ds.contrastOn
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.reading.ArabicAwareText as Text
import kotlinx.coroutines.delay

@Composable
internal fun ArabicSighaLab() {
    val colors = MaterialTheme.colorScheme
    var tense by remember { mutableStateOf(ArabicTense.MOZARE) }
    var selectedNumber by remember { mutableIntStateOf(1) }
    var isPlaying by remember { mutableStateOf(false) }

    LaunchedEffect(isPlaying, tense) {
        if (!isPlaying) return@LaunchedEffect
        val validNumbers = if (tense == ArabicTense.AMR) (7..12).toList() else (1..14).toList()
        if (selectedNumber !in validNumbers) selectedNumber = validNumbers.first()
        while (isPlaying) {
            delay(1_250L)
            val idx = validNumbers.indexOf(selectedNumber)
            selectedNumber = validNumbers[(idx + 1) % validNumbers.size]
        }
    }

    val activeCell = remember(selectedNumber) {
        ArabicSighaLabData.cells.firstOrNull { it.number == selectedNumber } ?: ArabicSighaLabData.cells.first()
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Formula & Golden Rule Banner
        CalmCard(
            tonal = true,
            accentBorder = colors.primary.copy(alpha = 0.35f),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                Text(
                    text = "قانونِ ۳ نفره برای حفظ همیشگی ۱۴ صیغه",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "فقط ۳ ردیف در ذهنت بچین: ۱) پشت‌سر/دور = غایب (۶ تا)  ۲) روبه‌رو = مخاطب (۶ تا)  ۳) خودت = متکلم (۲ تا). با یک بار زدنِ دکمه «پخش خودکار»، رنگِ پیشوند و پسوند را ببین تا چشمت قفل شود!",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            // Tense Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArabicTense.entries.forEach { t ->
                    FilterChip(
                        selected = tense == t,
                        onClick = {
                            tense = t
                            if (t == ArabicTense.AMR && selectedNumber !in 7..12) selectedNumber = 7
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sigha_tense_${t.name.lowercase()}"),
                        label = {
                            Text(t.label, maxLines = 1, softWrap = false, fontWeight = FontWeight.Bold)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary
                        )
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            StatusPill(text = tense.trick, color = colors.tertiary)
        }

        // Animated Live Word-Morphing Stage
        val prefix = when (tense) {
            ArabicTense.MAZI -> activeCell.maziPrefix
            ArabicTense.MOZARE -> activeCell.mozarePrefix
            ArabicTense.AMR -> activeCell.amrPrefix
        }
        val root = when (tense) {
            ArabicTense.MAZI -> activeCell.maziRoot
            ArabicTense.MOZARE -> activeCell.mozareRoot
            ArabicTense.AMR -> activeCell.amrRoot
        }
        val suffix = when (tense) {
            ArabicTense.MAZI -> activeCell.maziSuffix
            ArabicTense.MOZARE -> activeCell.mozareSuffix
            ArabicTense.AMR -> activeCell.amrSuffix
        }

        CalmCard(
            tonal = false,
            accentBorder = colors.secondary.copy(alpha = 0.45f),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.testTag("sigha_stage_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusPill(
                    text = "صیغه ${faDigits(activeCell.number)} · ${activeCell.pronoun}",
                    color = colors.secondary
                )
                Button(
                    onClick = { isPlaying = !isPlaying },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) colors.error else colors.primary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("sigha_autoplay_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "توقف" else "پخش خودکار",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPlaying) "توقف" else "پخش خودکار", maxLines = 1, softWrap = false)
                }
            }
            Spacer(Modifier.height(14.dp))

            AnimatedContent(
                targetState = Triple(activeCell, tense, Triple(prefix, root, suffix)),
                transitionSpec = {
                    (fadeIn(tween(220)) + scaleIn(initialScale = 0.90f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                        .togetherWith(fadeOut(tween(150)))
                },
                label = "sigha_morph"
            ) { (cell, _, parts) ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (parts.first.isNotBlank()) {
                            MorphPartChip(label = "پیشوند", text = parts.first, bg = colors.primary, fg = colors.onPrimary)
                        }
                        MorphPartChip(label = "ریشه", text = parts.second, bg = colors.surfaceContainerHighest, fg = colors.onSurface)
                        if (parts.third.isNotBlank()) {
                            MorphPartChip(label = "پسوند/شناسه", text = parts.third, bg = colors.tertiary, fg = colors.onTertiary)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "${cell.countLabel} ${cell.genderLabel} · ${cell.sighaName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = cell.meaningFa,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = colors.tertiaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "شگرد حفظ: ${cell.memoryHook}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onTertiaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        // Visual 3-Row Interactive Theater Grid
        val rows = listOf(
            0 to "غایب (پشت سر · دور از ما)",
            1 to "مخاطب (روبه‌رو · با تو حرف می‌زنم)",
            2 to "متکلم (خودم / ما)"
        )
        rows.forEach { (groupIdx, groupTitle) ->
            val groupCells = ArabicSighaLabData.cells.filter { it.personGroup == groupIdx }
            CalmCard(contentPadding = PaddingValues(12.dp)) {
                Text(
                    text = groupTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    groupCells.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { cell ->
                                val disabled = tense == ArabicTense.AMR && cell.number !in 7..12
                                val isSelected = cell.number == selectedNumber && !disabled
                                val cellColor by animateColorAsState(
                                    targetValue = when {
                                        isSelected -> colors.primary
                                        disabled -> colors.surfaceContainerLow.copy(alpha = 0.45f)
                                        else -> colors.surfaceContainerLow
                                    },
                                    animationSpec = tween(220),
                                    label = "cell_color"
                                )
                                val scale by animateFloatAsState(
                                    targetValue = if (isSelected) 1.04f else 1f,
                                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                                    label = "cell_scale"
                                )
                                val verbWord = when (tense) {
                                    ArabicTense.MAZI -> "${cell.maziPrefix}${cell.maziRoot}${cell.maziSuffix}"
                                    ArabicTense.MOZARE -> "${cell.mozarePrefix}${cell.mozareRoot}${cell.mozareSuffix}"
                                    ArabicTense.AMR -> if (disabled) "امر ندارد" else "${cell.amrPrefix}${cell.amrRoot}${cell.amrSuffix}"
                                }
                                Surface(
                                    onClick = {
                                        if (!disabled) {
                                            isPlaying = false
                                            selectedNumber = cell.number
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = cellColor,
                                    border = BorderStroke(hairline(), if (isSelected) colors.primary else colors.outlineVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .scale(scale)
                                        .heightIn(min = 66.dp)
                                        .testTag("sigha_cell_${cell.number}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "${faDigits(cell.number)} · ${cell.pronoun}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) colors.onPrimary.copy(alpha = 0.85f) else colors.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = verbWord.replace("ـ", ""),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                isSelected -> colors.onPrimary
                                                disabled -> colors.onSurfaceVariant.copy(alpha = 0.5f)
                                                else -> colors.onSurface
                                            },
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "${cell.countLabel} ${cell.genderLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) colors.onPrimary.copy(alpha = 0.85f) else colors.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4-Way "Ta" Radar Card
        CalmCard(
            tonal = true,
            accentBorder = colors.tertiary.copy(alpha = 0.4f),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text(
                text = "شگرد ۳ ثانیه‌ایِ «تَـ» در مضارع (پرتست‌ترین دام کنکور!)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.tertiary
            )
            Spacer(Modifier.height(8.dp))
            ArabicSighaLabData.taRadarRules.forEach { (pattern, meaning) ->
                Surface(
                    color = colors.surface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text(pattern, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.primary)
                        Spacer(Modifier.height(2.dp))
                        Text(meaning, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun MorphPartChip(label: String, text: String, bg: Color, fg: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            color = bg,
            shape = RoundedCornerShape(14.dp),
            tonalElevation = 2.dp
        ) {
            Text(
                text = text.replace("ـ", ""),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = fg,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun ArabicGrammarLab() {
    val colors = MaterialTheme.colorScheme
    var selectedBabIdx by remember { mutableIntStateOf(0) }
    var selectedNawasIdx by remember { mutableIntStateOf(1) }
    val activeBab = ArabicGrammarLabData.babs[selectedBabIdx]
    val activeNawas = ArabicGrammarLabData.nawaasekh[selectedNawasIdx]

    val tiltAngle by animateFloatAsState(
        targetValue = activeNawas.tiltDegrees,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "seesaw_tilt"
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Interactive Bab Morphing Machine
        CalmCard(
            tonal = true,
            accentBorder = colors.primary.copy(alpha = 0.4f),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.testTag("arabic_bab_machine")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                Text(
                    text = "ماشینِ جادویی ۸ باب ثلاثی مزید",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "روی هر باب بزن تا ماضی، مضارع، امر، مصدر و «معنیِ مخفی» آن را فوری ببینی!",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArabicGrammarLabData.babs.forEachIndexed { idx, bab ->
                    FilterChip(
                        selected = idx == selectedBabIdx,
                        onClick = { selectedBabIdx = idx },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("bab_chip_$idx"),
                        label = { Text(bab.name, maxLines = 1, softWrap = false, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary
                        )
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            AnimatedContent(
                targetState = activeBab,
                transitionSpec = { (fadeIn(tween(220)) + scaleIn(initialScale = 0.94f)).togetherWith(fadeOut(tween(150))) },
                label = "bab_content"
            ) { bab ->
                Surface(
                    color = colors.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("وزن: ${bab.formula}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.primary)
                            StatusPill(text = "نشانه: ${bab.extraLetters}", color = colors.tertiary)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BabStepPill("ماضی", bab.mazi, colors.primaryContainer, colors.onPrimaryContainer, Modifier.weight(1f))
                            BabStepPill("مضارع", bab.mozare, colors.secondaryContainer, colors.onSecondaryContainer, Modifier.weight(1f))
                            BabStepPill("امر", bab.amr, colors.tertiaryContainer, colors.onTertiaryContainer, Modifier.weight(1f))
                            BabStepPill("مصدر", bab.masdar, colors.surfaceContainerHighest, colors.onSurface, Modifier.weight(1f))
                        }
                        Text(
                            text = "مثال: ${bab.example}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface
                        )
                        Text(
                            text = "معنی جادویی: ${bab.magicMeaning}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CalmSuccess,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Animated Nawaasekh Seesaw Canvas
        CalmCard(
            accentBorder = colors.secondary.copy(alpha = 0.4f),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.testTag("nawaasekh_seesaw_card")
        ) {
            Text(
                text = "ترازوی متحرکِ نواسخ (کانَ · إنَّ · لا نفی جنس)",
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
                listOf("عادی", "کانَ", "إنَّ", "لا نفی جنس").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = idx == selectedNawasIdx,
                        onClick = { selectedNawasIdx = idx },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(label, maxLines = 1, softWrap = false) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            // Visual Canvas Seesaw
            val beamColor = colors.primary
            val pivotColor = colors.outline
            // In RTL Row below, firstRole renders on the RIGHT and secondRole renders on the LEFT.
            val firstPanColor = if (tiltAngle > 0f) CalmSuccess else if (tiltAngle < 0f) colors.tertiary else colors.secondary
            val secondPanColor = if (tiltAngle < 0f) CalmSuccess else if (tiltAngle > 0f) colors.tertiary else colors.secondary
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.58f
                    val halfBeam = size.width * 0.34f
                    val panWidth = (size.width * 0.22f).coerceIn(56f, 140f)
                    val panHeight = (size.height * 0.26f).coerceIn(22f, 34f)
                    // Base triangle
                    val tri = Path().apply {
                        moveTo(cx, cy + 4f)
                        lineTo(cx - 24f, size.height - 6f)
                        lineTo(cx + 24f, size.height - 6f)
                        close()
                    }
                    drawPath(tri, color = pivotColor.copy(alpha = 0.7f))
                    // Tilting beam
                    rotate(degrees = tiltAngle, pivot = Offset(cx, cy)) {
                        drawLine(
                            color = beamColor,
                            start = Offset(cx - halfBeam, cy),
                            end = Offset(cx + halfBeam, cy),
                            strokeWidth = 10f,
                            cap = StrokeCap.Round
                        )
                        // Left pan = secondRole (RTL second card)
                        drawRoundRect(
                            color = secondPanColor,
                            topLeft = Offset(cx - halfBeam - panWidth / 2f, cy - panHeight - 6f),
                            size = Size(panWidth, panHeight),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        // Right pan = firstRole (RTL first card)
                        drawRoundRect(
                            color = firstPanColor,
                            topLeft = Offset(cx + halfBeam - panWidth / 2f, cy - panHeight - 6f),
                            size = Size(panWidth, panHeight),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }
                    drawCircle(color = colors.surface, radius = 9f, center = Offset(cx, cy))
                    drawCircle(color = beamColor, radius = 5f, center = Offset(cx, cy))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = firstPanColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(activeNawas.firstRole, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = firstPanColor)
                        Text(activeNawas.firstSign, style = MaterialTheme.typography.bodySmall, color = colors.onSurface, textAlign = TextAlign.Center)
                    }
                }
                Surface(
                    color = secondPanColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(activeNawas.secondRole, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = secondPanColor)
                        Text(activeNawas.secondSign, style = MaterialTheme.typography.bodySmall, color = colors.onSurface, textAlign = TextAlign.Center)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("${activeNawas.exampleAr}  ←  ${activeNawas.exampleFa}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(activeNawas.trick, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }

        // Sentence X-Ray Blocks
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Outlined.Visibility, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
            Text("اشعهٔ ایکسِ ۵ قاعدهٔ طلایی جمله", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
        }
        ArabicGrammarLabData.xrayRules.forEach { rule ->
            CalmCard(contentPadding = PaddingValues(14.dp)) {
                Text(rule.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.primary)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rule.formulaBlocks.forEachIndexed { idx, (head, sub) ->
                        Surface(
                            color = if (idx == 0) colors.primaryContainer else colors.surfaceContainerHighest,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(head, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
                                Text(sub, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                            }
                        }
                        if (idx < rule.formulaBlocks.lastIndex) {
                            Text("+", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.primary)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(rule.exampleAr, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = colors.onSurface)
                Text(rule.exampleFa, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text("سرنخ: ${rule.clue}", style = MaterialTheme.typography.labelMedium, color = CalmSuccess)
            }
        }
    }
}

@Composable
private fun BabStepPill(label: String, value: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Surface(color = bg, shape = RoundedCornerShape(10.dp), modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.8f), maxLines = 1)
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = fg, maxLines = 1)
        }
    }
}
