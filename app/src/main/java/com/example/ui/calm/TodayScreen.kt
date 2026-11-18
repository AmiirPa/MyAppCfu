package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel

/**
 * امروز: درس بعدیِ مسیر از صفر، فهرست دسته‌بندی‌شدهٔ دروس (تخصصی، عمومی، نهایی) با آیکون‌های SVG و مرورهای امروز.
 */
@Composable
fun TodayScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val prefs = LocalCalmPrefs.current
    val reviewQueue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val lessonById = remember(uiState.allLessons) {
        if (uiState.allLessons === FlashcardAndQuizBank.allLessons) FlashcardAndQuizBank.lessonsById
        else uiState.allLessons.associateBy { it.id }
    }
    val path = remember(prefs.startStage, uiState.allLessons, uiState.lessonProgressMap) {
        buildPathState(prefs.startStage, uiState.allLessons, lessonById, uiState.lessonProgressMap)
    }
    val summaries = remember(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap) {
        buildSubjectSummaries(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap)
    }
    var selectedCategoryName by rememberSaveable { mutableStateOf(SubjectGroup.SPECIALIZED.name) }
    val selectedCategory = remember(selectedCategoryName) {
        SubjectGroup.entries.firstOrNull { it.name == selectedCategoryName } ?: SubjectGroup.SPECIALIZED
    }
    val categorySubjects = remember(summaries, selectedCategory) {
        if (selectedCategory == SubjectGroup.FINAL_EXAM) {
            summaries.filter { it.group == SubjectGroup.FINAL_EXAM || isFinalExamSubject(it.meta.id) }
        } else {
            summaries.filter { it.group == selectedCategory }
        }
    }

    val groupCounts = remember(summaries) {
        SubjectGroup.entries.associateWith { group ->
            if (group == SubjectGroup.FINAL_EXAM) {
                summaries.count { it.group == SubjectGroup.FINAL_EXAM || isFinalExamSubject(it.meta.id) }
            } else {
                summaries.count { it.group == group }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item(key = "today_header") {
            ScreenTitle(
                title = "امروز",
                subtitle = "قدم‌به‌قدم، از صفر تا صد",
                trailing = {
                    ProgressRing(
                        fraction = path.fraction,
                        size = 54.dp,
                        label = faDigits((path.fraction * 100).toInt()) + "٪"
                    )
                }
            )
            Spacer(Modifier.height(8.dp))
            CalmHeroIllustration()
            Spacer(Modifier.height(12.dp))
        }

        // ── کارت بزرگ درس بعدی با آیکون SVG درس ──
        item(key = "today_next_lesson") {
            val next = path.nextLesson
            if (uiState.allLessons.isEmpty()) {
                CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding)) {
                    Text("در حال آماده کردن درس‌ها…", style = MaterialTheme.typography.titleMedium)
                }
            } else if (next == null) {
                CalmCard(modifier = Modifier.padding(horizontal = ScreenPadding), tonal = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SvgIconBox(
                            icon = CalmSvgIcons.ExamTrophy,
                            tint = MaterialTheme.colorScheme.primary,
                            size = 46.dp,
                            iconSize = 24.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "آفرین! همهٔ درس‌های این مسیر تمام شد.",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "حالا وقت مرور و تست‌زنی است.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    PrimaryAction("برو به تمرین") { nav.push(Route.PickSubject(forQuiz = true)) }
                }
            } else {
                val subjectId = next.normalizedSubjectId()
                val subject = SubjectCatalog.getSubjectById(subjectId)
                val started = path.doneLessons > 0
                CalmCard(
                    modifier = Modifier.padding(horizontal = ScreenPadding),
                    tonal = true,
                    onClick = { nav.openLesson(next.id) },
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SubjectSvgBadge(
                            subjectId = subjectId,
                            size = 44.dp,
                            iconSize = 24.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (started) "ادامهٔ مسیر پیشنهادی" else "از همین‌جا شروع کن",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val stepLine = path.nextStep?.let { "${it.stageLabel} · ${it.step.title}" } ?: subject.shortTitle
                            Text(
                                stepLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        next.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PrimaryAction(if (started) "ادامه بده" else "شروع کن") { nav.openLesson(next.id) }
                        Spacer(Modifier.width(14.dp))
                        Icon(
                            imageVector = CalmSvgIcons.ClockTimer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "حدود ${faDigits(next.estimatedMinutes.coerceAtLeast(5))} دقیقه",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "${faDigits(path.doneLessons)} از ${faDigits(path.totalLessons)} درس مسیر",
                    modifier = Modifier.padding(horizontal = ScreenPadding + 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ── فهرست دسته‌بندی‌شدهٔ دروس (تخصصی، عمومی، نهایی) با آیکون‌های SVG ──
        if (summaries.isNotEmpty()) {
            item(key = "today_category_header") {
                SectionLabel("انتخاب درس بر اساس دسته‌بندی")
                Text(
                    text = "دروس تخصصی، دروس عمومی یا دروس نهایی را انتخاب کن تا فهرست فصل‌ها و مباحث آن باز شود:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = ScreenPadding)
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = ScreenPadding),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SubjectGroup.entries.forEach { group ->
                        val count = groupCounts[group] ?: 0
                        if (count > 0) {
                            val isSelected = selectedCategory == group
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategoryName = group.name },
                                leadingIcon = {
                                    Icon(
                                        imageVector = CalmSvgIcons.forCategory(group),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = "${group.shortLabel} (${faDigits(count)})",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.testTag("today_category_chip_${group.name.lowercase()}")
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            items(categorySubjects, key = { it.meta.id }) { s ->
                Box(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp)) {
                    Surface(
                        onClick = { nav.push(Route.Subject(s.meta.id)) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("today_subject_card_${s.meta.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SubjectSvgBadge(
                                subjectId = s.meta.id,
                                size = 44.dp,
                                iconSize = 23.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.meta.shortTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${faDigits(s.chapterCount)} سرفصل · ${faDigits(s.total)} درس (${faDigits(s.done)} خوانده‌شده)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "فهرست",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.ChevronLeft,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "today_all_subjects_btn") {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding)
                ) {
                    SecondaryAction(
                        text = "مشاهدهٔ فهرست کامل دروس",
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("today_open_all_subjects_btn")
                    ) {
                        nav.selectTab(CalmTab.SUBJECTS)
                    }
                }
            }
        }

        // ── مرور امروز ──
        item(key = "today_review_section") {
            SectionLabel("مرور امروز")
            if (reviewQueue.isEmpty()) {
                QuietNote("امروز چیزی برای مرور نداری. هر درسی که تمام کنی، مرورش به‌موقع همین‌جا می‌آید.")
            } else {
                CalmCard(
                    modifier = Modifier.padding(horizontal = ScreenPadding),
                    onClick = { nav.push(Route.Review) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SvgIconBox(
                            icon = CalmSvgIcons.StreakFlame,
                            tint = MaterialTheme.colorScheme.primary,
                            size = 40.dp,
                            iconSize = 20.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "${faDigits(reviewQueue.size)} مورد برای مرور",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        reviewQueue.take(3).forEach { card ->
                            val title = lessonById[card.topicId]?.title
                                ?: SubjectCatalog.getSubjectById(card.subjectId).shortTitle
                            Text(
                                "• $title",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        SecondaryAction("شروع مرور") { nav.push(Route.Review) }
                    }
                }
            }
        }
    }
}
