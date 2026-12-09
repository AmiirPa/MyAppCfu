package com.example.ui.calm

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.LearningStation
import com.example.data.curriculum.StagedLearningPathRepository
import com.example.data.curriculum.StagedSubjectPath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * «مسیر مرحله‌ای کنکور ۱۴۰۶» (داده: StagedLearningPath.kt + assets/konkoor_1406_staged_curriculum.json):
 * برای ادبیات/فنون، عربی، دین و زندگی، روان‌شناسی و جامعه‌شناسی — مرحله‌ها و ایستگاه‌ها با مفاهیم کلیدی،
 * تکنیک طلایی و دام رایج. این داده پیش‌تر در برنامه بود ولی هیچ صفحه‌ای نشانش نمی‌داد.
 * fast-startup: فقط وقتی این صفحه باز شود و روی Dispatchers.IO بارگذاری می‌شود.
 */
@Composable
fun StagedLearningPathScreen(onOpenLesson: (String) -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) StagedLearningPathScreenMinimal(onOpenLesson = onOpenLesson) else StagedLearningPathScreenClassic(onOpenLesson = onOpenLesson)
}

@Composable
private fun StagedLearningPathScreenClassic(onOpenLesson: (String) -> Unit) {
    val context = LocalContext.current.applicationContext
    val paths by produceState<List<StagedSubjectPath>?>(null) {
        value = withContext(Dispatchers.IO) {
            runCatching { StagedLearningPathRepository.loadFromJsonAssets(context) }.getOrDefault(emptyList())
        }
    }
    val list = paths
    if (list == null) {
        CatalogLoadingSkeleton()
        return
    }
    if (list.isEmpty()) {
        QuietNote("مسیر مرحله‌ای در دسترس نیست.")
        return
    }
    var selectedId by rememberSaveable { mutableStateOf(list.first().subjectId) }
    val selected = list.firstOrNull { it.subjectId == selectedId } ?: list.first()
    val c = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("staged_path_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "chips") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                list.forEach { p ->
                    FilterChip(
                        selected = p.subjectId == selected.subjectId,
                        onClick = { selectedId = p.subjectId },
                        label = { Text(p.subjectName.substringBefore(" کنکور")) }
                    )
                }
            }
        }
        item(key = "summary_${selected.subjectId}") {
            CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp)) {
                Text(selected.subjectName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = c.onSurface)
                Spacer(Modifier.height(4.dp))
                Text(selected.summaryDescription, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Text(
                    "${faDigits(selected.totalPhasesCount)} مرحله · ${faDigits(selected.totalStationsCount)} ایستگاه · ${selected.konkoorWeightInfo}",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.primary
                )
            }
        }
        selected.phases.forEach { phase ->
            item(key = "phase_${selected.subjectId}_${phase.phaseNumber}") {
                SectionHeader(phase.title)
                Text(
                    "${phase.milestoneGoal} · حدود ${faDigits(phase.estimatedTotalHours)} ساعت",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = ScreenPadding)
                )
            }
            items(phase.stations, key = { "st_${selected.subjectId}_${it.id}" }) { st ->
                StationCard(st, onOpenLesson)
            }
        }
    }
}

@Composable
private fun StagedLearningPathScreenMinimal(onOpenLesson: (String) -> Unit) {
    val context = LocalContext.current.applicationContext
    val paths by produceState<List<StagedSubjectPath>?>(null) {
        value = withContext(Dispatchers.IO) {
            runCatching { StagedLearningPathRepository.loadFromJsonAssets(context) }.getOrDefault(emptyList())
        }
    }
    val list = paths
    if (list == null) {
        CatalogLoadingSkeleton()
        return
    }
    if (list.isEmpty()) {
        QuietNote("مسیر مرحله‌ای در دسترس نیست.")
        return
    }
    var selectedId by rememberSaveable { mutableStateOf(list.first().subjectId) }
    val selected = list.firstOrNull { it.subjectId == selectedId } ?: list.first()
    val c = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("staged_path_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "chips") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                list.forEach { p ->
                    FilterChip(
                        selected = p.subjectId == selected.subjectId,
                        onClick = { selectedId = p.subjectId },
                        label = { Text(p.subjectName.substringBefore(" کنکور")) }
                    )
                }
            }
        }
        item(key = "summary_${selected.subjectId}") {
            CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp)) {
                Text(selected.subjectName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface)
                Spacer(Modifier.height(4.dp))
                Text(selected.summaryDescription, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Text(
                    "${faDigits(selected.totalPhasesCount)} مرحله · ${faDigits(selected.totalStationsCount)} ایستگاه · ${selected.konkoorWeightInfo}",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.primary
                )
            }
        }
        selected.phases.forEach { phase ->
            item(key = "phase_${selected.subjectId}_${phase.phaseNumber}") {
                SectionHeader(phase.title)
                Text(
                    "${phase.milestoneGoal} · حدود ${faDigits(phase.estimatedTotalHours)} ساعت",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = ScreenPadding)
                )
            }
            items(phase.stations, key = { "st_${selected.subjectId}_${it.id}" }) { st ->
                StationCard(st, onOpenLesson)
            }
        }
    }
}

@Composable
private fun StationCard(st: LearningStation, onOpenLesson: (String) -> Unit) {
    val c = MaterialTheme.colorScheme
    val target = st.targetLessonId
    CalmCard(
        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp),
        onClick = target?.let { id -> { onOpenLesson(com.example.data.LessonIdAliases.resolve(id)) } }
    ) {
        Text("ایستگاه ${faDigits(st.stationNumber)}: ${st.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.onSurface)
        Text(st.subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
        if (st.keyConcepts.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text("مفاهیم کلیدی: " + st.keyConcepts.joinToString("، "), style = MaterialTheme.typography.bodySmall, color = c.onSurface)
        }
        Spacer(Modifier.height(6.dp))
        Text("تکنیک طلایی: ${st.goldenTechnique}", style = MaterialTheme.typography.bodySmall, color = c.primary)
        Text("دام رایج: ${st.commonMistakeTrap}", style = MaterialTheme.typography.bodySmall, color = c.error)
        Column(Modifier.padding(top = 6.dp)) {
            Text(
                "${faDigits(st.estimatedHours)} ساعت · ${faDigits(st.targetTestCount)} تست · ${st.targetExamYield}" +
                    if (target != null) " · باز کردن درس ←" else "",
                style = MaterialTheme.typography.labelSmall,
                color = c.onSurfaceVariant
            )
        }
    }
}
