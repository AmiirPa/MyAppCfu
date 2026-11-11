package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.officialTextbookReference

/**
 * ساختار پوشه‌ای تمیز و تفکیک‌شده برای هر پایه/فصل و هر درس.
 * هر پایه یک پوشهٔ مستقل است و در درون آن نیز هر درس در یک کارت پوشه‌ای مجزا قرار دارد
 * تا درس‌ها هرگز به صورت پی‌درپی و شلوغ زیر هم نریزند.
 */
@Composable
fun CleanTextbookTableOfContentsCard(
    chapterTitle: String,
    lessons: List<ZeroLesson>,
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFF0284C7),
    bookmarkedLessonIds: Set<String> = emptySet(),
    completedLessonIds: Set<String> = emptySet(),
    initiallyExpanded: Boolean = false,
    onToggleBookmark: ((ZeroLesson) -> Unit)? = null,
    onSelectLesson: (ZeroLesson) -> Unit
) {
    var isExpanded by remember(chapterTitle, initiallyExpanded) { mutableStateOf(initiallyExpanded) }
    val totalCountFa = BidiFormatter.toPersianDigits(lessons.size.toString())
    val completedInFolder = remember(lessons, completedLessonIds) {
        lessons.count { it.id in completedLessonIds }
    }
    val completedFa = BidiFormatter.toPersianDigits(completedInFolder.toString())

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .testTag("textbook_toc_card")
        ) {
            // زبانهٔ بالای پوشه (Folder Tab Silhouette)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                    color = if (isExpanded) accentColor else accentColor.copy(alpha = 0.16f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = accentColor.copy(alpha = if (isExpanded) 0.9f else 0.35f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.FolderOpen else Icons.Default.Folder,
                            contentDescription = null,
                            tint = if (isExpanded) Color.White else accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "پوشه سرفصل ($totalCountFa درس مجزا)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isExpanded) Color.White else accentColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // بدنهٔ اصلی پوشهٔ پایه/فصل
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(
                    topStart = 4.dp,
                    topEnd = 18.dp,
                    bottomStart = 18.dp,
                    bottomEnd = 18.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    width = if (isExpanded) 1.5.dp else 1.dp,
                    color = if (isExpanded) accentColor.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 3.dp else 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // ۱. سربرگ پوشهٔ پایه یا فصل
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isExpanded) accentColor.copy(alpha = 0.10f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            )
                            .clickable { isExpanded = !isExpanded }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = accentColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.FolderOpen else Icons.Default.Folder,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = BidiFormatter.formatMixedPersianText(chapterTitle),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (completedInFolder > 0) {
                                        "$totalCountFa پوشهٔ درس • $completedFa درس تکمیل‌شده"
                                    } else {
                                        "شامل $totalCountFa پوشهٔ درس مستقل — برای باز شدن پوشه بزنید"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isExpanded) accentColor else accentColor.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (isExpanded) "بستن" else "باز کردن",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isExpanded) Color.White else accentColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = if (isExpanded) Color.White else accentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // ۲. پوشه‌های مجزا برای هر درس درون این فصل (هر درس یک پوشهٔ مستقل با فاصلهٔ استاندارد)
                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            lessons.forEachIndexed { idx, lesson ->
                                val itemNumFa = BidiFormatter.toPersianDigits((idx + 1).toString())
                                val isBookmarked = lesson.id in bookmarkedLessonIds
                                val isCompleted = lesson.id in completedLessonIds

                                LessonFolderCardItem(
                                    lesson = lesson,
                                    itemNumberStr = itemNumFa,
                                    accentColor = accentColor,
                                    isBookmarked = isBookmarked,
                                    isCompleted = isCompleted,
                                    onToggleBookmark = if (onToggleBookmark != null) {
                                        { onToggleBookmark(lesson) }
                                    } else null,
                                    onOpenLesson = { onSelectLesson(lesson) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonFolderCardItem(
    lesson: ZeroLesson,
    itemNumberStr: String,
    accentColor: Color,
    isBookmarked: Boolean = false,
    isCompleted: Boolean = false,
    onToggleBookmark: (() -> Unit)? = null,
    onOpenLesson: () -> Unit
) {
    var showStepsPreview by remember(lesson.id) { mutableStateOf(false) }
    val stepsCountFa = BidiFormatter.toPersianDigits(lesson.steps.size.toString())
    val examplesCountFa = BidiFormatter.toPersianDigits(lesson.workedExamples.size.toString())

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onOpenLesson() }
            .then(
                if (lesson.id.isNotBlank()) Modifier.testTag("lesson_card_${lesson.id}") else Modifier
            ),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) Color(0xFF16A34A).copy(alpha = 0.45f)
            else accentColor.copy(alpha = 0.28f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ردیف بالای پوشهٔ درس: نشان پوشه درس + دکمه نشان کردن و پیش‌نمایش گام‌ها
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isCompleted) Color(0xFF16A34A).copy(alpha = 0.15f)
                        else accentColor.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.Folder,
                                contentDescription = null,
                                tint = if (isCompleted) Color(0xFF16A34A) else accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "پوشه درس $itemNumberStr",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCompleted) Color(0xFF16A34A) else accentColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showStepsPreview = !showStepsPreview }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "$stepsCountFa گام • $examplesCountFa مثال",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                            Icon(
                                imageVector = if (showStepsPreview) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "پیش‌نمایش محتویات پوشه درس",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (onToggleBookmark != null) {
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "نشان کردن درس",
                                tint = if (isBookmarked) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accentColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenLesson() }
                    ) {
                        Text(
                            text = "مطالعه ◀",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // عنوان و زیرعنوان پوشهٔ درس
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                BiDiText(
                    text = BidiFormatter.formatMixedPersianText(lesson.title),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    isUnderlineEnabled = false,
                    isHighlighterEnabled = false
                )
                BiDiText(
                    text = BidiFormatter.formatMixedPersianText(
                        "${lesson.officialTextbookReference()} • ${lesson.subtitle}"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    isUnderlineEnabled = false,
                    isHighlighterEnabled = false
                )
            }

            // پیش‌نمایش بازشوندهٔ زیرپوشه‌های گام‌های همین درس (در صورت کلیک روی «گام • مثال»)
            AnimatedVisibility(
                visible = showStepsPreview,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "محتویات داخل این پوشهٔ درسی:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        lesson.steps.forEach { step ->
                            val stepNumFa = BidiFormatter.toPersianDigits(step.stepNumber.toString())
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onOpenLesson() }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = accentColor.copy(alpha = 0.14f),
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = stepNumFa,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accentColor
                                        )
                                    }
                                }
                                Text(
                                    text = BidiFormatter.formatMixedPersianText(step.title),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
