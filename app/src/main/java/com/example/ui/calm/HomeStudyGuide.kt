package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.adaptive.DailyPlanItem
import com.example.data.adaptive.PlanItemKind
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.ui.calm.art.GlyphBadge
import com.example.ui.calm.art.GlyphKind

/*
 * خانه: «الان چه بخوانم؟» — سه لایهٔ روشن زیر کارت «درس بعدی»:
 *  ۱) برنامهٔ امروز (همان برنامهٔ تطبیقی موجود، هر مورد با دلیلش)
 *  ۲) پیشرفت هر درس کنکور ۱۴۰۶ (لمس ← صفحهٔ همان درس)
 *  ۳) پیوند «همهٔ دروس» با توضیح نشان‌ها
 */

/** برچسب کوچک «در کنکور ۱۴۰۶ / سوابق تحصیلی: اثر قطعی / فقط امتحان نهایی / آزمون فرهنگیان / اختیاری». */
@Composable
fun StudyBadgePill(badge: StudyBadge, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) StudyBadgePillMinimal(badge = badge, modifier = modifier) else StudyBadgePillClassic(badge = badge, modifier = modifier)
}

@Composable
private fun StudyBadgePillClassic(badge: StudyBadge, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red + c.background.green + c.background.blue < 1.5f
    val color = when (badge) {
        StudyBadge.KONKOOR -> c.primary
        StudyBadge.RECORDS -> if (dark) Color(0xFF81C784) else Color(0xFF2E7D32)
        StudyBadge.FINAL_ONLY -> if (dark) Color(0xFFFFB74D) else Color(0xFFB26A00)
        StudyBadge.FARHANGIAN -> c.tertiary
        StudyBadge.OPTIONAL -> c.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = if (badge == StudyBadge.OPTIONAL) 0.10f else 0.14f),
        modifier = modifier.testTag("study_badge_${badge.name}")
    ) {
        Text(
            badge.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun StudyBadgePillMinimal(badge: StudyBadge, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red + c.background.green + c.background.blue < 1.5f
    val color = when (badge) {
        StudyBadge.KONKOOR -> c.primary
        StudyBadge.RECORDS -> c.onSurfaceVariant
        StudyBadge.FINAL_ONLY -> c.onSurfaceVariant
        StudyBadge.FARHANGIAN -> c.onSurfaceVariant
        StudyBadge.OPTIONAL -> c.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(1.dp, c.outlineVariant),
        modifier = modifier.testTag("study_badge_${badge.name}")
    ) {
        Text(
            badge.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = color,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

/** همهٔ نشان‌های یک کتاب/درس کنار هم (یک کتاب ممکن است دو نشان داشته باشد). */
@Composable
fun StudyBadgePills(badges: List<StudyBadge>, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        badges.forEach { StudyBadgePill(it) }
    }
}

/** کارت «برنامهٔ امروز»: هر مورد = نوع کار (یادگیری/مرور/تست) + درس + دلیل. */
@Composable
fun TodayPlanCard(
    items: List<DailyPlanItem>,
    lessonById: Map<String, ZeroLesson>,
    onOpenLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isMinimalUi()) TodayPlanCardMinimal(items = items, lessonById = lessonById, onOpenLesson = onOpenLesson, modifier = modifier) else TodayPlanCardClassic(items = items, lessonById = lessonById, onOpenLesson = onOpenLesson, modifier = modifier)
}

@Composable
private fun TodayPlanCardClassic(
    items: List<DailyPlanItem>,
    lessonById: Map<String, ZeroLesson>,
    onOpenLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val shown = remember(items, lessonById) { items.filter { lessonById[it.lessonId] != null }.take(4) }
    if (shown.isEmpty()) return
    val c = MaterialTheme.colorScheme
    Column(modifier.padding(horizontal = ScreenPadding, vertical = 8.dp).testTag("today_plan_card")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("برنامهٔ امروز", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onBackground, modifier = Modifier.weight(1f))
            Text(
                "${faDigits(shown.sumOf { it.minutes.coerceAtLeast(5) })} دقیقه",
                style = MaterialTheme.typography.labelMedium,
                color = c.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(8.dp))
        Surface(shape = RoundedCornerShape(com.example.ui.calm.ds.Radius.l), color = c.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
            Column {
                shown.forEachIndexed { i, item ->
                    val lesson = lessonById.getValue(item.lessonId)
                    val (kind, label, part) = when (item.kind) {
                        PlanItemKind.LEARN -> Triple(GlyphKind.STEP, "یادگیری", LessonPart.STEP)
                        PlanItemKind.REVIEW -> Triple(GlyphKind.MEMORY, "مرور", LessonPart.MEMORY)
                        PlanItemKind.TEST -> Triple(GlyphKind.CHECK, "تست", LessonPart.CHECK)
                    }
                    val accent = lessonPartAccent(part)
                    val subject = remember(item.subjectId) { SubjectCatalog.getSubjectById(item.subjectId).shortTitle }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onOpenLesson(lesson.id) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlyphBadge(kind, accent, size = 36.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                remember(lesson.id) { displayLessonTitle(lesson) },
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = c.onSurface
                            )
                            Text(
                                "$label · $subject · ${faDigits(item.minutes.coerceAtLeast(5))} دقیقه",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent
                            )
                            if (item.reason.isNotBlank()) {
                                Text(item.reason, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                            }
                        }
                    }
                    if (i < shown.lastIndex) {
                        Box(Modifier.fillMaxWidth().padding(start = 62.dp).height(1.dp).background(c.outlineVariant.copy(alpha = 0.4f)))
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayPlanCardMinimal(
    items: List<DailyPlanItem>,
    lessonById: Map<String, ZeroLesson>,
    onOpenLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val shown = remember(items, lessonById) { items.filter { lessonById[it.lessonId] != null }.take(4) }
    if (shown.isEmpty()) return
    val c = MaterialTheme.colorScheme
    Column(modifier.padding(horizontal = ScreenPadding, vertical = 8.dp).testTag("today_plan_card")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("برنامهٔ امروز", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = c.onSurfaceVariant, modifier = Modifier.weight(1f))
            Text(
                "${faDigits(shown.sumOf { it.minutes.coerceAtLeast(5) })} دقیقه",
                style = MaterialTheme.typography.labelMedium,
                color = c.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(8.dp))
        Surface(shape = MaterialTheme.shapes.large, color = c.surface, border = androidx.compose.foundation.BorderStroke(1.dp, c.outlineVariant), modifier = Modifier.fillMaxWidth()) {
            Column {
                shown.forEachIndexed { i, item ->
                    val lesson = lessonById.getValue(item.lessonId)
                    val (kind, label, part) = when (item.kind) {
                        PlanItemKind.LEARN -> Triple(GlyphKind.STEP, "یادگیری", LessonPart.STEP)
                        PlanItemKind.REVIEW -> Triple(GlyphKind.MEMORY, "مرور", LessonPart.MEMORY)
                        PlanItemKind.TEST -> Triple(GlyphKind.CHECK, "تست", LessonPart.CHECK)
                    }
                    val accent = lessonPartAccent(part)
                    val subject = remember(item.subjectId) { SubjectCatalog.getSubjectById(item.subjectId).shortTitle }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onOpenLesson(lesson.id) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlyphBadge(kind, accent, size = 28.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                remember(lesson.id) { displayLessonTitle(lesson) },
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = c.onSurface
                            )
                            Text(
                                "$label · $subject · ${faDigits(item.minutes.coerceAtLeast(5))} دقیقه",
                                style = MaterialTheme.typography.labelMedium,
                                color = c.onSurfaceVariant
                            )
                            if (item.reason.isNotBlank()) {
                                Text(item.reason, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                            }
                        }
                    }
                    if (i < shown.lastIndex) {
                        Box(Modifier.fillMaxWidth().padding(start = 54.dp).height(1.dp).background(c.outlineVariant))
                    }
                }
            }
        }
    }
}

/** پیشرفت هر درس کنکور ۱۴۰۶ با حلقهٔ گرادیانی کوچک؛ لمس ← همان درس. */
@Composable
fun KonkoorSubjectsProgress(
    summaries: List<SubjectSummary>,
    onOpenSubject: (String) -> Unit,
    onAllSubjects: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isMinimalUi()) KonkoorSubjectsProgressMinimal(summaries = summaries, onOpenSubject = onOpenSubject, onAllSubjects = onAllSubjects, modifier = modifier) else KonkoorSubjectsProgressClassic(summaries = summaries, onOpenSubject = onOpenSubject, onAllSubjects = onAllSubjects, modifier = modifier)
}

@Composable
private fun KonkoorSubjectsProgressClassic(
    summaries: List<SubjectSummary>,
    onOpenSubject: (String) -> Unit,
    onAllSubjects: () -> Unit,
    modifier: Modifier = Modifier
) {
    val konkoor = remember(summaries) { summaries.filter { countsInKonkoor1406(it.meta.id) } }
    if (konkoor.isEmpty()) return
    val c = MaterialTheme.colorScheme
    val showArt = com.example.ui.calm.art.illustrationsOn()
    Column(modifier.padding(horizontal = ScreenPadding, vertical = 8.dp).testTag("today_subject_progress")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("پیشرفت دروس کنکور ۱۴۰۶", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onBackground)
                Text(STUDY_BADGE_LEGEND, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
            TextButton(onClick = onAllSubjects) { Text("همهٔ دروس") }
        }
        Spacer(Modifier.height(8.dp))
        Surface(shape = RoundedCornerShape(com.example.ui.calm.ds.Radius.l), color = c.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = 4.dp)) {
                konkoor.forEach { s ->
                    val accent = readableAccent(s.meta.color)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSubject(s.meta.id) }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showArt) {
                            // v8: جلد ایستای نمایندهٔ همان درس (هم‌خانواده با فهرست دروس)
                            Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                                com.example.ui.calm.art.SubjectCoverObject(s.meta.id, width = 25.dp, corner = 4.dp)
                            }
                        } else {
                            SubjectSvgBadge(subjectId = s.meta.id, size = 34.dp, iconSize = 18.dp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.meta.shortTitle, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = c.onSurface)
                            Spacer(Modifier.height(4.dp))
                            ThinProgress(s.fraction, height = 5.dp, barColor = accent)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "${faDigits(s.done)}/${faDigits(s.total)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.onSurfaceVariant
                        )
                        Spacer(Modifier.width(8.dp))
                        com.example.ui.calm.art.MiniProgressRing(s.fraction, accent, Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun KonkoorSubjectsProgressMinimal(
    summaries: List<SubjectSummary>,
    onOpenSubject: (String) -> Unit,
    onAllSubjects: () -> Unit,
    modifier: Modifier = Modifier
) {
    val konkoor = remember(summaries) { summaries.filter { countsInKonkoor1406(it.meta.id) } }
    if (konkoor.isEmpty()) return
    val c = MaterialTheme.colorScheme
    Column(modifier.padding(horizontal = ScreenPadding, vertical = 8.dp).testTag("today_subject_progress")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("پیشرفت دروس کنکور ۱۴۰۶", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = c.onSurfaceVariant)
                Text(STUDY_BADGE_LEGEND, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
            TextButton(onClick = onAllSubjects) { Text("همهٔ دروس") }
        }
        Spacer(Modifier.height(8.dp))
        Surface(shape = MaterialTheme.shapes.large, color = c.surface, border = androidx.compose.foundation.BorderStroke(1.dp, c.outlineVariant), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = 4.dp)) {
                konkoor.forEach { s ->
                    val accent = readableAccent(s.meta.color) // مینیمال گرم: رنگ نرم هر درس
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSubject(s.meta.id) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SubjectSvgBadge(subjectId = s.meta.id, size = 36.dp, iconSize = 18.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.meta.shortTitle, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = c.onSurface)
                            Spacer(Modifier.height(4.dp))
                            ThinProgress(s.fraction, height = 5.dp, barColor = accent)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "${faDigits(s.done)}/${faDigits(s.total)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/** زیرعنوان بخش «آرشیو / مطالب اضافه» با تعداد. */
fun archiveCaption(count: Int): String = "${faDigits(count)} درس · $ARCHIVE_SECTION_SUBTITLE"
