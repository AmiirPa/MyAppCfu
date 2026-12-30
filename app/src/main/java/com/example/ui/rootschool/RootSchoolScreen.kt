package com.example.ui.rootschool

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.rootschool.RootLesson
import com.example.data.rootschool.RootSchoolData
import com.example.data.rootschool.RootSubject
import com.example.ui.calm.BackHeader
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.reading.ArabicAwareText as Text

/**
 * ردیف آرام ورود به «مدرسهٔ ریشه‌ای از منفیِ منفیِ صفر (−۰۰)» برای استفاده درون GroupCard.
 */
@Composable
fun RootSchoolGroupRow(
    onOpen: (RootSubject) -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = MaterialTheme.colorScheme.primary
    com.example.ui.calm.GroupRow(
        title = "مفاهیم پایهٔ دبستان و راهنمایی",
        subtitle = "تقویت ریشه‌ای ریاضی، عربی، زبان، فنون و روش مطالعه",
        icon = Icons.Outlined.AutoAwesome,
        tint = tint,
        trailingText = "${faDigits(RootSchoolData.lessons.size)} درس",
        onClick = { onOpen(RootSubject.MATH) },
        modifier = modifier.testTag("root_school_hero_banner")
    )
}

/**
 * کارت آرام ورود به مدرسهٔ ریشه‌ای از منفیِ منفیِ صفر (−۰۰)
 */
@Composable
fun RootSchoolHeroBanner(
    onOpen: (RootSubject) -> Unit,
    modifier: Modifier = Modifier
) {
    com.example.ui.calm.GroupCard(modifier = modifier) {
        RootSchoolGroupRow(onOpen = onOpen)
    }
}

@Composable
fun RootSchoolScreen(
    initialSubject: RootSubject = RootSubject.MATH,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("root_school_prefs", 0) }
    var activeSubject by remember(initialSubject) { mutableStateOf(initialSubject) }
    var completedIds by remember { mutableStateOf(prefs.getStringSet("done_ids", emptySet()).orEmpty().toSet()) }
    var expandedId by remember { mutableStateOf<String?>(null) }
    val checkPicks = remember { mutableStateMapOf<String, Int>() }

    val subjectLessons = remember(activeSubject) {
        RootSchoolData.lessons.filter { it.subject == activeSubject }
    }

    fun toggleDone(id: String) {
        val next = completedIds.toMutableSet()
        if (!next.add(id)) next.remove(id)
        completedIds = next
        prefs.edit().putStringSet("done_ids", next).apply()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("root_school_screen"),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item(key = "hdr") {
            com.example.ui.m28look.M28SubjectHeader(
                subjectId = activeSubject.id,
                title = activeSubject.title,
                subtitle = "${faDigits(completedIds.size)} از ${faDigits(RootSchoolData.lessons.size)} پایهٔ ریشه‌ای تکمیل شده",
                onBack = onBack
            )
        }

        item(key = "art_hero") {
            Box(
                modifier = Modifier
                    .padding(horizontal = ScreenPadding, vertical = 4.dp)
                    .fillMaxWidth()
                    .heightIn(min = 126.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                com.example.ui.calm.AsyncBannerImage(
                    resId = R.drawable.img_root_school_hero,
                    contentDescription = activeSubject.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { scaleX = -1f }
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    colors.surface.copy(alpha = 0.08f),
                                    colors.surface.copy(alpha = 0.72f),
                                    colors.surface.copy(alpha = 0.96f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier.align(Alignment.CenterStart).padding(16.dp).fillMaxWidth(0.84f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusPill(text = "هیچ پیش‌نیازی لازم نیست!", color = CalmSuccess)
                    Text(activeSubject.promise, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onSurface)
                }
            }
        }

        item(key = "subject_tabs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RootSubject.entries.forEach { subj ->
                    FilterChip(
                        selected = subj == activeSubject,
                        onClick = { activeSubject = subj; expandedId = null },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("root_tab_${subj.id}"),
                        label = { Text(subj.shortTitle, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary
                        )
                    )
                }
            }
        }

        item(key = "playground") {
            Column(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)) {
                AnimatedContent(
                    targetState = activeSubject,
                    transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(120))) },
                    label = "root_playground_switch"
                ) { subj ->
                    when (subj) {
                        RootSubject.MATH -> MathRootPlaygrounds()
                        RootSubject.ARABIC -> SoundDecoderPlayground("رمزگشای تصویری ۶ حرکت و تنوین عربی", RootSchoolData.arabicHarakat)
                        RootSubject.ENGLISH -> SoundDecoderPlayground("رمزگشای ۶ ترکیب جادویی تلفظ انگلیسی", RootSchoolData.englishCombos)
                        else -> Spacer(Modifier.height(0.dp))
                    }
                }
            }
        }

        items(subjectLessons, key = { it.id }) { lesson ->
            RootLessonCard(
                lesson = lesson,
                isDone = completedIds.contains(lesson.id),
                expanded = expandedId == lesson.id,
                pickedOpt = checkPicks[lesson.id],
                onToggleExpand = { expandedId = if (expandedId == lesson.id) null else lesson.id },
                onPickOption = { idx -> checkPicks[lesson.id] = idx },
                onToggleDone = { toggleDone(lesson.id) },
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun RootLessonCard(
    lesson: RootLesson,
    isDone: Boolean,
    expanded: Boolean,
    pickedOpt: Int?,
    onToggleExpand: () -> Unit,
    onPickOption: (Int) -> Unit,
    onToggleDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    CalmCard(
        onClick = onToggleExpand,
        tonal = isDone,
        accentBorder = if (isDone) CalmSuccess.copy(alpha = 0.5f) else colors.outlineVariant.copy(alpha = 0.55f),
        contentPadding = PaddingValues(16.dp),
        modifier = modifier.testTag("root_lesson_${lesson.id}")
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                StatusPill(text = lesson.badge, color = if (isDone) CalmSuccess else colors.primary)
                Text(lesson.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurface)
            }
            if (isDone) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "تکمیل شده", tint = CalmSuccess, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(lesson.babyExplain, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)

        AnimatedVisibility(visible = expanded) {
            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(color = colors.tertiaryContainer.copy(alpha = 0.55f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("تشبیه روزمره: ${lesson.analogy}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = colors.onTertiaryContainer, modifier = Modifier.padding(10.dp))
                }
                Surface(color = colors.primaryContainer.copy(alpha = 0.55f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("رمز طلایی: ${lesson.goldenCheat}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = colors.onPrimaryContainer, modifier = Modifier.padding(10.dp))
                }
                lesson.examples.forEach { ex ->
                    Surface(color = colors.surfaceContainerLow, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("مثال: ${ex.question}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.primary)
                            Text("• ${ex.step1}", style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                            Text("• ${ex.step2}", style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                            Text("جواب: ${ex.answer}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = CalmSuccess)
                        }
                    }
                }
                // Mini Quick Check
                Text("امتحان ۱ ثانیه‌ای: ${lesson.quickCheckQ}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    lesson.quickCheckOptions.forEachIndexed { idx, opt ->
                        val ok = idx == lesson.quickCheckCorrect
                        val picked = pickedOpt == idx
                        Surface(
                            onClick = { onPickOption(idx) },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                pickedOpt == null -> colors.surface
                                ok -> CalmSuccess.copy(alpha = 0.22f)
                                picked -> colors.errorContainer
                                else -> colors.surface
                            },
                            border = BorderStroke(hairline(), if (pickedOpt != null && ok) CalmSuccess else colors.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text(opt, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
                        }
                    }
                }
                if (pickedOpt != null) {
                    Text(
                        text = if (pickedOpt == lesson.quickCheckCorrect) "آفرین! ${lesson.quickCheckWhy}" else "دوباره ببین: ${lesson.quickCheckWhy}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (pickedOpt == lesson.quickCheckCorrect) CalmSuccess else colors.error
                    )
                }
                Button(
                    onClick = onToggleDone,
                    shape = androidx.compose.foundation.shape.CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = if (isDone) CalmSuccess else colors.primary),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(if (isDone) "یاد گرفتم ✓" else "تیک بزن: این پایه را فهمیدم!")
                }
            }
        }
    }
}
