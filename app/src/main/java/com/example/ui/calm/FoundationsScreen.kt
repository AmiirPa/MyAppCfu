package com.example.ui.calm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.LessonPrerequisites
import com.example.data.curriculum.SubjectCatalog
import com.example.ui.KonkoorUiState

/**
 * «پایه‌های لازم»: درس‌های کتاب‌های دهم که درس‌های یازدهم و دوازدهم بر آن‌ها بنا شده‌اند، با پیشرفت.
 * تنها جای این بخش: زیر تب «دروس» (کارت بالای صفحه).
 */
@Composable
fun FoundationsScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    val subjects = remember(uiState.allLessons) { LessonPrerequisites.build(uiState.allLessons) }
    val progress = remember(subjects, uiState.lessonProgressMap) { LessonPrerequisites.progress(subjects, uiState.lessonProgressMap) }
    val colors = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("foundations_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr") {
            BackHeader(
                title = "پایه‌های لازم",
                subtitle = "درس‌های دهم که یازدهم و دوازدهم روی آن‌ها ساخته شده",
                onBack = { nav.pop() }
            )
            Breadcrumbs(listOf(Crumb("دروس") { nav.goToSubjectsRoot() }, Crumb("پایه‌های لازم", null)))
        }
        item(key = "summary") {
            CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp)) {
                Text(
                    "${faDigits(progress.done)} از ${faDigits(progress.total)} درس پایه خوانده شده",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                ThinProgress(progress.fraction, height = 8.dp)
                if (progress.keyTotal > 0) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "پایه‌های کلیدی (پیش‌نیاز مستقیم درس‌های یازدهم و دوازدهم): ${faDigits(progress.keyDone)} از ${faDigits(progress.keyTotal)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
        if (subjects.isEmpty()) {
            item { QuietNote("هنوز درس پایهٔ دهمی در برنامه نیست.") }
        }
        subjects.forEach { s ->
            val meta = SubjectCatalog.getSubjectById(s.subjectId)
            val done = s.doneCount(uiState.lessonProgressMap)
            item(key = "h_${s.subjectId}") {
                SectionHeader("${meta.shortTitle} دهم • ${faDigits(done)}/${faDigits(s.items.size)}")
            }
            item(key = "g_${s.subjectId}") {
                GroupCard {
                    s.items.forEachIndexed { i, item ->
                        val read = uiState.lessonProgressMap[item.lesson.id]?.isCompleted == true
                        FoundationRow(
                            title = item.lesson.title,
                            subtitle = if (item.isKey) "کلیدی • لازم برای ${faDigits(item.neededBy.size)} درس یازدهم/دوازدهم" else null,
                            read = read,
                            accent = readableAccent(meta.color),
                            onClick = { nav.openLesson(item.lesson.id) }
                        )
                        if (i < s.items.lastIndex) GroupDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun FoundationRow(title: String, subtitle: String?, read: Boolean, accent: Color, onClick: () -> Unit) {
    GroupRow(
        title = title,
        subtitle = subtitle,
        leading = {
            Icon(
                if (read) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                contentDescription = if (read) "خوانده شد" else "نخوانده",
                tint = if (read) CalmSuccess else accent.copy(alpha = 0.55f)
            )
        },
        onClick = onClick
    )
}

/** کارت ورودی «پایه‌های لازم» بالای تب دروس. */
@Composable
fun FoundationsEntryCard(uiState: KonkoorUiState, onClick: () -> Unit) {
    val subjects = remember(uiState.allLessons) { LessonPrerequisites.build(uiState.allLessons) }
    val p = remember(subjects, uiState.lessonProgressMap) { LessonPrerequisites.progress(subjects, uiState.lessonProgressMap) }
    CalmCard(
        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp).testTag("foundations_entry"),
        onClick = onClick
    ) {
        Text("پایه‌های لازم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(
            "درس‌های دهم که پیش‌نیاز یازدهم و دوازدهم‌اند • ${faDigits(p.done)} از ${faDigits(p.total)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        ThinProgress(p.fraction)
    }
}

/** جایگاه اصلی و برجستهٔ «فرهنگیان» (بالای تب دروس؛ در فهرست گروه‌ها تکرار نمی‌شود). */
@Composable
fun FarhangianHeroCard(summary: SubjectSummary, onClick: () -> Unit) {
    val accent = readableAccent(summary.meta.color)
    CalmCard(
        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp).testTag("farhangian_hero"),
        onClick = onClick,
        accentBorder = accent.copy(alpha = 0.45f)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SubjectSvgBadge(subjectId = summary.meta.id, size = 52.dp, iconSize = 28.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("دانشگاه فرهنگیان ۱۴۰۶", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent)
                Text(
                    "قرائتی، هوش و استعداد معلمی، مصاحبه و دینی فرهنگیان",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "${faDigits(summary.done)} از ${faDigits(summary.total)} درس",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        ThinProgress(summary.fraction, barColor = accent)
    }
}
