package com.aistudio.konkoorensani.fhkzqp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiObjects
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.MinusZeroLearningEngine
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.SubjectCatalog
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.ZeroLesson
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.getPrerequisiteLinks
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.normalizedSubjectId
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.subcategoryFolder
import com.aistudio.konkoorensani.fhkzqp.ui.components.BiDiText
import com.aistudio.konkoorensani.fhkzqp.ui.components.BidiFormatter
import com.aistudio.konkoorensani.fhkzqp.ui.components.jellyBounce
import com.aistudio.konkoorensani.fhkzqp.ui.theme.LocalAppThemeController

/**
 * نوار سریع تنظیمات دفتر مشق، هایلایت و خط زیر نکات مهم (در بالای تمام صفحات پرتال)
 */
@Composable
private fun CalmNotebookAndHighlightToolbar(
    modifier: Modifier = Modifier
) {
    val themeController = LocalAppThemeController.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ۱. دکمه خطوط دفتر زیر همه نوشته‌ها
        Surface(
            onClick = { themeController.updateNotebookLines(!themeController.isNotebookLinesEnabled) },
            shape = RoundedCornerShape(10.dp),
            color = if (themeController.isNotebookLinesEnabled) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            },
            border = BorderStroke(
                1.dp,
                if (themeController.isNotebookLinesEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("calm_toggle_notebook_lines")
        ) {
            Text(
                text = if (themeController.isNotebookLinesEnabled) "📓 خطوط دفتر: روشن" else "📓 خطوط دفتر: خاموش",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (themeController.isNotebookLinesEnabled) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp)
            )
        }

        // ۲. دکمه هایلایت نکات مهم
        Surface(
            onClick = { themeController.updateHighlighter(!themeController.isHighlighterEnabled) },
            shape = RoundedCornerShape(10.dp),
            color = if (themeController.isHighlighterEnabled) {
                Color(0xFFFEF08A).copy(alpha = 0.7f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            },
            border = BorderStroke(
                1.dp,
                if (themeController.isHighlighterEnabled) Color(0xFFCA8A04) else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("calm_toggle_highlighter")
        ) {
            Text(
                text = if (themeController.isHighlighterEnabled) "🖍️ هایلایت: روشن" else "🖍️ هایلایت: خاموش",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (themeController.isHighlighterEnabled) Color(0xFF713F12) else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp)
            )
        }

        // ۳. دکمه خط زیر نکات مهم
        Surface(
            onClick = { themeController.updateUnderlineKeyPoints(!themeController.isUnderlineKeyPointsEnabled) },
            shape = RoundedCornerShape(10.dp),
            color = if (themeController.isUnderlineKeyPointsEnabled) {
                MaterialTheme.colorScheme.tertiaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            },
            border = BorderStroke(
                1.dp,
                if (themeController.isUnderlineKeyPointsEnabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("calm_toggle_underline_keypoints")
        ) {
            Text(
                text = if (themeController.isUnderlineKeyPointsEnabled) "̲خط زیر نکات: روشن" else "̲خط زیر نکات: خاموش",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (themeController.isUnderlineKeyPointsEnabled) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp)
            )
        }
    }
}

/**
 * پرتال آموزش خلوت، فوق‌العاده آرامش‌بخش و ساده (Calm & Minimalist Zero-Clutter Learning Portal)
 * هر درس در پوشه و ردیف مخصوص خودش قرار دارد و پیش‌نیازهای هر درس در بالای آن لینک شده‌اند.
 */
@Composable
fun CalmMinimalistStudyPortal(
    allLessons: List<ZeroLesson>,
    onExitPortal: () -> Unit = {}
) {
    var selectedSubjectId by remember { mutableStateOf<String?>(null) }
    var selectedLessonId by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = selectedLessonId != null || selectedSubjectId != null) {
        when {
            selectedLessonId != null -> selectedLessonId = null
            selectedSubjectId != null -> selectedSubjectId = null
            else -> onExitPortal()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            AnimatedContent(
                targetState = Triple(selectedSubjectId, selectedLessonId, Unit),
                transitionSpec = {
                    fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
                },
                label = "CalmPortalTransition"
            ) { (subjId, lessId, _) ->
                when {
                    // حالت سوم: مطالعه یک درس مشخص در پوشه‌های مجزا همراه با لینک پیش‌نیازها
                    lessId != null -> {
                        val lesson = allLessons.find { it.id == lessId }
                        if (lesson != null) {
                            val subjectLessons = allLessons.filter { it.normalizedSubjectId() == lesson.normalizedSubjectId() }
                            val currentIdx = subjectLessons.indexOfFirst { it.id == lesson.id }
                            val prevLesson = subjectLessons.getOrNull(currentIdx - 1)
                            val nextLesson = subjectLessons.getOrNull(currentIdx + 1)

                            CalmSingleLessonReader(
                                lesson = lesson,
                                allLessons = allLessons,
                                prevLessonId = prevLesson?.id,
                                nextLessonId = nextLesson?.id,
                                onBack = { selectedLessonId = null },
                                onNavigateLesson = { targetId ->
                                    val targetLesson = allLessons.find { it.id == targetId }
                                    if (targetLesson != null) {
                                        selectedSubjectId = targetLesson.normalizedSubjectId()
                                    }
                                    selectedLessonId = targetId
                                }
                            )
                        } else {
                            selectedLessonId = null
                        }
                    }

                    // حالت دوم: فهرست پوشه‌بندی‌شده درس‌های یک رشته (هر پایه در پوشه خودش و هر درس در ردیف خودش)
                    subjId != null -> {
                        val subjectLessons = allLessons.filter { it.normalizedSubjectId() == subjId }
                        val subjectMeta = SubjectCatalog.getSubjectById(subjId)
                        CalmSubjectLessonsList(
                            subjectTitle = subjectMeta.shortTitle.ifBlank { subjectMeta.title },
                            lessons = subjectLessons,
                            allLessons = allLessons,
                            onBack = { selectedSubjectId = null },
                            onSelectLesson = { lessonId -> selectedLessonId = lessonId }
                        )
                    }

                    // حالت اول: صفحه اصلی پوشه‌های دروس
                    else -> {
                        CalmPortalHome(
                            allLessons = allLessons,
                            onSelectSubject = { targetSubj -> selectedSubjectId = targetSubj },
                            onExitPortal = onExitPortal
                        )
                    }
                }
            }
        }
    }
}

/**
 * ۱. صفحه اصلی خلوت: هر درس در پوشه و ردیف مجزای خودش + نوار ابزار خطوط دفتر و هایلایت
 */
@Composable
private fun CalmPortalHome(
    allLessons: List<ZeroLesson>,
    onSelectSubject: (String) -> Unit,
    onExitPortal: () -> Unit
) {
    val subjectsInfo = remember {
        listOf(
            CalmSubjectCardData(
                id = "math",
                title = "پوشه ریاضی و آمار",
                iconEmoji = "🔢",
                simpleDescription = "از یکان و دهگان، علامت‌های مثبت و منفی تا حل معادله و آمار (هر مبحث در پوشه مجزا).",
                bgColor = Color(0xFF0284C7)
            ),
            CalmSubjectCardData(
                id = "arabic",
                title = "پوشه عربی زبان قرآن",
                iconEmoji = "📖",
                simpleDescription = "شناخت اسم و فعل، فاعل (کی کار رو کرد؟) و مفعول با رنگ‌های مشخص.",
                bgColor = Color(0xFF0D9488)
            ),
            CalmSubjectCardData(
                id = "fonoon",
                title = "پوشه علوم و فنون ادبی و عروض",
                iconEmoji = "🎵",
                simpleDescription = "شنیدن ریتم شعر با کف‌زدن، هجاهای کوتاه و بلند و آرایه‌های ادبی.",
                bgColor = Color(0xFF7C3AED)
            ),
            CalmSubjectCardData(
                id = "philosophy",
                title = "پوشه فلسفه و منطق",
                iconEmoji = "💡",
                simpleDescription = "قواعد درست فکر کردن، گزاره‌ها، قیاس و کشف مغالطه در گفت‌وگوها.",
                bgColor = Color(0xFFD97706)
            ),
            CalmSubjectCardData(
                id = "economics",
                title = "پوشه اقتصاد",
                iconEmoji = "💰",
                simpleDescription = "سود و زیان، عرضه و تقاضا و دخل و خرج به زبان ساده.",
                bgColor = Color(0xFF059669)
            ),
            CalmSubjectCardData(
                id = "psychology",
                title = "پوشه روان‌شناسی",
                iconEmoji = "🧠",
                simpleDescription = "احساس، ادراک، تقویت حافظه، شرطی‌سازی و رشد انسان.",
                bgColor = Color(0xFFBE185D)
            ),
            CalmSubjectCardData(
                id = "sociology",
                title = "پوشه جامعه‌شناسی",
                iconEmoji = "👥",
                simpleDescription = "کنش اجتماعی، فرهنگ، هویت و قواعد زندگی در جامعه.",
                bgColor = Color(0xFF4338CA)
            ),
            CalmSubjectCardData(
                id = "history",
                title = "پوشه تاریخ و جغرافیا",
                iconEmoji = "🏛️",
                simpleDescription = "رویدادهای تاریخی ایران و جهان به همراه نقشه‌خوانی و آب‌وهوا.",
                bgColor = Color(0xFFB45309)
            ),
            CalmSubjectCardData(
                id = "farhangian",
                title = "پوشه منابع ویژه آزمون فرهنگیان",
                iconEmoji = "🎓",
                simpleDescription = "مهارت معلمی استاد قرائتی، تعلیم و تربیت مطهری و هوش تحلیلی.",
                bgColor = Color(0xFF15803D)
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .jellyBounce()
            .testTag("calm_portal_home"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Welcome Calm Header + Notebook/Highlight/Underline Quick Toggles
        item(key = "calm_welcome_header") {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Spa,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "محیط آرامش و آموزش پوشه‌بندی‌شده از پایه",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "هر درس در پوشه خودش • لینک مستقیم پیش‌نیازها • حالت دفتر مشق",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }

                    BiDiText(
                        text = "نکته مهم: تمام درس‌ها تفکیک شده‌اند تا هیچ مطلبی قاطی نشود. هر پوشه را باز کنید، **پیش‌نیازهای هر درس** را در بالای آن ببینید و با خطوط دفتر مطالعه کنید:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    CalmNotebookAndHighlightToolbar()
                }
            }
        }

        // Subject Folder Rows
        items(subjectsInfo, key = { it.id }) { subject ->
            val lessonCount = allLessons.count { it.normalizedSubjectId() == subject.id }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectSubject(subject.id) }
                    .testTag("calm_subj_${subject.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = subject.bgColor.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, subject.bgColor.copy(alpha = 0.3f)),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = subject.iconEmoji, fontSize = 26.sp)
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "📂 ${subject.title}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (lessonCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = BidiFormatter.applyPreferredDigits("$lessonCount درس مجزا"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        BiDiText(
                            text = subject.simpleDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "ورود به پوشه درس",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        item(key = "calm_exit_to_advanced") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedButton(
                    onClick = onExitPortal,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "نمایش محیط کامل برنامه، تقویم هوشمند و تست‌زنی",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

private data class CalmSubjectCardData(
    val id: String,
    val title: String,
    val iconEmoji: String,
    val simpleDescription: String,
    val bgColor: Color
)

/**
 * ۲. فهرست پوشه‌بندی‌شده درس‌های یک مبحث:
 * هر پایه/بخش در پوشهٔ مجزای خودش قرار دارد و هر درس نیز در ردیف پوشهٔ مستقل خودش است تا هیچ پیوستگی گیج‌کننده‌ای وجود نداشته باشد.
 */
@Composable
private fun CalmSubjectLessonsList(
    subjectTitle: String,
    lessons: List<ZeroLesson>,
    allLessons: List<ZeroLesson>,
    onBack: () -> Unit,
    onSelectLesson: (String) -> Unit
) {
    val groupedFolders = remember(lessons) {
        val orderMap = mapOf(
            "پوشه ۱: پیش‌نیازها و پایه از صفر" to 1,
            "پوشه ۲: کتاب پایه دهم" to 2,
            "پوشه ۳: کتاب پایه یازدهم" to 3,
            "پوشه ۴: کتاب پایه دوازدهم" to 4,
            "پوشه ۵: جمع‌بندی و تکنیک‌های کنکوری" to 5
        )
        lessons.groupBy { lesson ->
            val (gNum, subTitle) = lesson.subcategoryFolder()
            when {
                gNum == 1 || subTitle.contains("پیش‌نیاز") || subTitle.contains("صفر") || lesson.orderIndex == 0 -> "پوشه ۱: پیش‌نیازها و پایه از صفر"
                gNum == 2 || subTitle.contains("دهم") -> "پوشه ۲: کتاب پایه دهم"
                gNum == 3 || subTitle.contains("یازدهم") -> "پوشه ۳: کتاب پایه یازدهم"
                gNum == 4 || subTitle.contains("دوازدهم") -> "پوشه ۴: کتاب پایه دوازدهم"
                else -> "پوشه ۵: جمع‌بندی و تکنیک‌های کنکوری"
            }
        }.entries.sortedBy { orderMap[it.key] ?: 99 }
    }

    // به صورت پیش‌فرض فقط پوشه اول باز است تا صفحه شلوغ نشود و هر پوشه جداگانه باز شود
    var expandedFolderKey by remember(subjectTitle) {
        mutableStateOf(groupedFolders.firstOrNull()?.key)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Bar + Notebook/Highlight Toolbar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "بازگشت"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "پوشه‌های مبحث $subjectTitle",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = BidiFormatter.applyPreferredDigits(
                                "${groupedFolders.size} پوشه مجزا • ${lessons.size} درس تفکیک‌شده (هر درس در ردیف مستقل)"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                CalmNotebookAndHighlightToolbar()
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .jellyBounce(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            groupedFolders.forEach { (folderTitle, folderLessons) ->
                val isFolderOpen = expandedFolderKey == folderTitle
                item(key = "folder_header_$folderTitle") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isFolderOpen) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            }
                        ),
                        border = BorderStroke(
                            1.2.dp,
                            if (isFolderOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedFolderKey = if (isFolderOpen) null else folderTitle
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isFolderOpen) "📂" else "📁",
                                        fontSize = 22.sp
                                    )
                                    Column {
                                        Text(
                                            text = BidiFormatter.applyPreferredDigits(folderTitle),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = BidiFormatter.applyPreferredDigits(
                                                "${folderLessons.size} درس در این پوشه • برای ${if (isFolderOpen) "بستن پوشه" else "باز کردن پوشه"} لمس کنید"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isFolderOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                ) {
                                    Text(
                                        text = if (isFolderOpen) "باز ▲" else "بسته ▼",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isFolderOpen) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (isFolderOpen) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    folderLessons.forEachIndexed { idxInFolder, lesson ->
                                        val cleanTitle = lesson.title.replace(Regex("^درس\\s*[\\d۰-۹]+\\s*:\\s*"), "").trim()
                                        val prereqs = remember(lesson.id, allLessons) {
                                            lesson.getPrerequisiteLinks(allLessons)
                                        }
                                        Card(
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onSelectLesson(lesson.id) }
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = MaterialTheme.colorScheme.primaryContainer,
                                                        modifier = Modifier.size(34.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = BidiFormatter.applyPreferredDigits((idxInFolder + 1).toString()),
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                                            )
                                                        }
                                                    }

                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        Text(
                                                            text = BidiFormatter.applyPreferredDigits("📄 درس ${idxInFolder + 1}: $cleanTitle"),
                                                            style = MaterialTheme.typography.titleSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        BiDiText(
                                                            text = lesson.subtitle,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 2
                                                        )
                                                    }

                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                        contentDescription = "ورود به درس",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }

                                                // نمایش لینک مستقیم پیش‌نیازها روی ردیف هر درس
                                                if (prereqs.isNotEmpty()) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(top = 2.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = "🔗 پیش‌نیاز:",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        prereqs.take(2).forEach { prereqLink ->
                                                            val pClean = prereqLink.prerequisiteTitle.replace(Regex("^درس\\s*[\\d۰-۹]+\\s*:\\s*"), "").trim()
                                                            Surface(
                                                                onClick = { onSelectLesson(prereqLink.prerequisiteLessonId) },
                                                                shape = RoundedCornerShape(8.dp),
                                                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                                                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
                                                            ) {
                                                                Text(
                                                                    text = BidiFormatter.applyPreferredDigits("↪ $pClean"),
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                                    maxLines = 1,
                                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * ۳. مطالعه یک درس کاملاً تفکیک‌شده در پوشه‌های مجزا + لینک مستقیم پیش‌نیازها در بالای درس
 */
@Composable
private fun CalmSingleLessonReader(
    lesson: ZeroLesson,
    allLessons: List<ZeroLesson>,
    prevLessonId: String?,
    nextLessonId: String?,
    onBack: () -> Unit,
    onNavigateLesson: (String) -> Unit
) {
    val cleanTitle = remember(lesson.title) {
        lesson.title.replace(Regex("^درس\\s*[\\d۰-۹]+\\s*:\\s*"), "").trim()
    }
    val guide = remember(lesson.id) {
        MinusZeroLearningEngine.buildGuideForLesson(lesson)
    }
    val prerequisiteLessons = remember(lesson.id, allLessons) {
        lesson.getPrerequisiteLinks(allLessons)
    }

    var selectedOptionIndex by remember(lesson.id) { mutableIntStateOf(-1) }
    var isAnswerRevealed by remember(lesson.id) { mutableStateOf(false) }

    // هر بخش در پوشه مجزای خودش است تا مطالب پشت سر هم و شلوغ نشوند
    var openSectionFolder by remember(lesson.id) { mutableIntStateOf(1) } // 1: اصل ماجرا, 2: گام‌های درس, 3: نکات و فرمول‌ها, 4: مثال و خودآزمایی
    var openStepIndex by remember(lesson.id) { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Minimalist Top Bar + Notebook/Highlight Toolbar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "بازگشت به پوشه درس‌ها"
                            )
                        }
                        Column {
                            Text(
                                text = BidiFormatter.applyPreferredDigits(cleanTitle),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = BidiFormatter.applyPreferredDigits(lesson.subcategoryFolder().second),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                CalmNotebookAndHighlightToolbar()
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 0. کارت لینک مستقیم پیش‌نیازهای این درس (در صورت وجود پیش‌نیاز)
            if (prerequisiteLessons.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                    ),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calm_lesson_prerequisites_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🔗 پیش‌نیازهای این درس (برای یادگیری بهتر، اول این پیش‌نیازها را لمس کنید):",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        prerequisiteLessons.forEach { prereq ->
                            val prereqClean = prereq.prerequisiteTitle.replace(Regex("^درس\\s*[\\d۰-۹]+\\s*:\\s*"), "").trim()
                            Surface(
                                onClick = { onNavigateLesson(prereq.prerequisiteLessonId) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = BidiFormatter.applyPreferredDigits("↪ پیش‌نیاز: $prereqClean"),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = BidiFormatter.applyPreferredDigits(prereq.note),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    Text(
                                        text = "ورود به پیش‌نیاز ◀",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // پوشه ۱: اصل ماجرا به زبان خودمانی
            CalmCollapsibleFolderSection(
                folderTitle = "پوشه ۱: اصل ماجرا به زبان خودمانی (در ۳ خط)",
                folderSubtitle = "خلاصه مفهوم این درس بدون هیچ حاشیه اضافه",
                isExpanded = openSectionFolder == 1,
                onToggle = { openSectionFolder = if (openSectionFolder == 1) 0 else 1 },
                accentColor = MaterialTheme.colorScheme.primary
            ) {
                BiDiText(
                    text = "نکته اصلی: **${guide.oneSentenceWhatIsIt}**",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                guide.shortBulletSummary.take(3).forEachIndexed { idx, point ->
                    BiDiText(
                        text = "نکته ${idx + 1}: $point",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // پوشه ۲: گام‌های درس (هر گام در ردیف و پوشه مجزای خودش)
            CalmCollapsibleFolderSection(
                folderTitle = BidiFormatter.applyPreferredDigits("پوشه ۲: گام‌های قدم‌به‌قدم درس (${lesson.steps.size} گام مجزا)"),
                folderSubtitle = "هر گام در پوشه خودش قرار دارد تا مطالب پشت سر هم شلوغ نشوند",
                isExpanded = openSectionFolder == 2,
                onToggle = { openSectionFolder = if (openSectionFolder == 2) 0 else 2 },
                accentColor = Color(0xFF0284C7)
            ) {
                lesson.steps.forEachIndexed { stepIdx, step ->
                    val isStepOpen = openStepIndex == stepIdx
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isStepOpen) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isStepOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openStepIndex = if (isStepOpen) -1 else stepIdx }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = BidiFormatter.applyPreferredDigits(
                                        "${if (isStepOpen) "📂" else "📁"} گام ${stepIdx + 1}: ${step.title}"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (isStepOpen) "بستن ▲" else "مشاهده ▼",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            if (isStepOpen) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                BiDiText(
                                    text = step.cleanExplanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (step.memoryTrick.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        BiDiText(
                                            text = "نکته و رمز یادگیری: **${step.memoryTrick}**",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // پوشه ۳: فرمول‌ها و نکات کلیدی این درس
            if (lesson.goldenFormulas.isNotEmpty() || lesson.workedExamples.isNotEmpty()) {
                CalmCollapsibleFolderSection(
                    folderTitle = "پوشه ۳: نکات کلیدی و فرمول‌های مخصوص همین درس",
                    folderSubtitle = "فقط نکات و فرمول‌های مرتبط با همین مبحث",
                    isExpanded = openSectionFolder == 3,
                    onToggle = { openSectionFolder = if (openSectionFolder == 3) 0 else 3 },
                    accentColor = Color(0xFFD97706)
                ) {
                    lesson.goldenFormulas.forEachIndexed { idx, formula ->
                        BiDiText(
                            text = "فرمول ${idx + 1}: **$formula**",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    lesson.workedExamples.forEachIndexed { idx, ex ->
                        BiDiText(
                            text = "نکته امتحانی ${idx + 1}: __${ex.commonTrapAlert}__",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // پوشه ۴: مثال حل‌شده و تست خودآزمایی
            CalmCollapsibleFolderSection(
                folderTitle = "پوشه ۴: مثال حل‌شده و تست خودآزمایی",
                folderSubtitle = "بررسی یک نمونه عملی و سنجش یادگیری همین درس",
                isExpanded = openSectionFolder == 4,
                onToggle = { openSectionFolder = if (openSectionFolder == 4) 0 else 4 },
                accentColor = Color(0xFF10B981)
            ) {
                BiDiText(
                    text = "کاربرد واقعی: ${guide.realLifeApplication}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (guide.superEasyExampleSteps.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "حل نمونه قدم‌به‌قدم:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            guide.superEasyExampleSteps.take(3).forEach { stepLine ->
                                BiDiText(
                                    text = "✓ $stepLine",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                BiDiText(
                    text = "سوال خودآزمایی: **${guide.guidedExerciseQuestion}**",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                guide.guidedExerciseOptions.forEachIndexed { idx, opt ->
                    val isSelected = selectedOptionIndex == idx
                    val isCorrect = idx == guide.guidedExerciseCorrectIndex
                    val optColor = when {
                        !isAnswerRevealed -> if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        isCorrect -> Color(0xFF10B981).copy(alpha = 0.2f)
                        isSelected -> Color(0xFFEF4444).copy(alpha = 0.2f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = optColor,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedOptionIndex = idx
                                isAnswerRevealed = true
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            BiDiText(
                                text = opt,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (isAnswerRevealed) {
                    val isUserCorrect = selectedOptionIndex == guide.guidedExerciseCorrectIndex
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isUserCorrect) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFEF4444).copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BiDiText(
                            text = if (isUserCorrect) {
                                "نتیجه: **آفرین! پاسخت کاملاً درسته.**"
                            } else {
                                "نتیجه: **پاسخ درست گزینه ${guide.guidedExerciseCorrectIndex + 1} بود.**"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isUserCorrect) Color(0xFF047857) else Color(0xFFB91C1C),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        // Bottom Navigation Buttons (قبلی / بعدی)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (prevLessonId != null) {
                    OutlinedButton(
                        onClick = { onNavigateLesson(prevLessonId) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "درس قبلی در پوشه", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Spacer(modifier = Modifier.width(10.dp))
                }

                if (nextLessonId != null) {
                    Button(
                        onClick = { onNavigateLesson(nextLessonId) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "درس بعدی در پوشه", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                } else {
                    Button(
                        onClick = onBack,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "بازگشت به پوشه دروس", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CalmCollapsibleFolderSection(
    folderTitle: String,
    folderSubtitle: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    accentColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isExpanded) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)
            }
        ),
        border = BorderStroke(
            1.2.dp,
            if (isExpanded) accentColor.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (isExpanded) "📂" else "📁",
                        fontSize = 20.sp
                    )
                    Column {
                        Text(
                            text = folderTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = folderSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isExpanded) accentColor else accentColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (isExpanded) "باز ▲" else "باز کردن ▼",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isExpanded) Color.White else accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (isExpanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    content()
                }
            }
        }
    }
}

