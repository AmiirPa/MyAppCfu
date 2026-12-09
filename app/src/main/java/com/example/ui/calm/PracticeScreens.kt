package com.example.ui.calm

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.ui.svgtext.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.screens.buildQuizExamAttempt
import android.os.SystemClock
import com.example.ui.theme.LocalAppThemeController
import kotlin.random.Random
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.TrackChanges

@Composable
fun PracticeScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator, asPage: Boolean = false) {
    if (com.example.ui.theme.isMinimalUi()) PracticeScreenMinimal(viewModel = viewModel, uiState = uiState, nav = nav, asPage = asPage) else PracticeScreenClassic(viewModel = viewModel, uiState = uiState, nav = nav, asPage = asPage)
}

@Composable
private fun PracticeScreenClassic(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator, asPage: Boolean = false) {
    val queue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme

    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "practice_content") {
            Column(Modifier.fillMaxWidth()) {
        com.example.ui.calm.art.IllustratedHero(
            title = "تمرین و آزمون",
            subtitle = "مرور هوشمند، تست، فلش‌کارت و آزمون‌های واقعی",
            accent = colors.primary,
            onBack = if (asPage) fun() { nav.pop() } else null,
            tag = "practice_hero",
            modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
            art = { m -> com.example.ui.calm.art.PracticeTargetArt(m) },
            footer = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "مرور هوشمند امروز",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            if (queue.isEmpty()) "یادآوری فاصله‌دار (جعبهٔ لایتنر) · امروز خالی"
                            else "یادآوری فاصله‌دار (جعبهٔ لایتنر) · ${faDigits(queue.size)} مورد",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        onClick = { nav.push(Route.Review) },
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        modifier = Modifier.heightIn(min = 46.dp).testTag("practice_review_button")
                    ) {
                        Box(Modifier.padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (queue.isEmpty()) "وضعیت مرور" else "شروع مرور",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = com.example.ui.calm.art.rememberHeroGradient(colors.primary)[1]
                            )
                        }
                    }
                }
            }
        )

        SectionHeader("انواع تمرین")

        // ── حالت‌های تمرین: شبکهٔ واکنش‌گرا (گوشی کوچک یا فونت درشت: تک‌ستونه، گوشی: دوستونه، تبلت: چهارستونه) ──
        val practiceCards: List<@Composable (Modifier) -> Unit> = listOf(
                    {
                        PracticeGridCard(
                        title = "آزمون کوتاه",
                        subtitle = "۱۰ سؤال تستی با پاسخ تشریحی",
                        icon = Icons.Filled.Quiz,
                        glyph = com.example.ui.calm.art.GlyphKind.QUIZ,
                        accent = Tone.primary,
                        onClick = { nav.push(Route.PickSubject(forQuiz = true)) },
                            modifier = it
                        )
                    },
                    {
                        PracticeGridCard(
                        title = "فلش‌کارت",
                        subtitle = "مرور سریع نکات و رمزها",
                        icon = Icons.Filled.Style,
                        glyph = com.example.ui.calm.art.GlyphKind.FLASHCARD,
                        accent = Tone.secondary,
                        onClick = { nav.push(Route.PickSubject(forQuiz = false)) },
                            modifier = it
                        )
                    },
                    {
                        PracticeGridCard(
                        title = "کنکور و نهایی",
                        subtitle = "آرشیو دفترچه سال‌های قبل",
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        glyph = com.example.ui.calm.art.GlyphKind.ARCHIVE,
                        accent = Tone.tertiary,
                        onClick = { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE)) },
                            modifier = it
                        )
                    },
                    {
                        PracticeGridCard(
                        title = "سنجش سطح",
                        subtitle = "تشخیص نقطهٔ شروع دقیق",
                        icon = Icons.Filled.TrackChanges,
                        glyph = com.example.ui.calm.art.GlyphKind.DIAGNOSTIC,
                        accent = Tone.secondary,
                        onClick = { nav.push(Route.Tool(ToolId.DIAGNOSTIC)) },
                            modifier = it
                        )
                    }
        )
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.padding(horizontal = ScreenPadding)) {
            val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
            val cols = when {
                maxWidth >= 760.dp -> 4
                maxWidth < 380.dp || fontScale >= 1.3f -> 1
                else -> 2
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                practiceCards.chunked(cols).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { c -> c(Modifier.weight(1f).fillMaxHeight()) }
                        repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
        }
    }
}

@Composable
private fun PracticeScreenMinimal(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator, asPage: Boolean = false) {
    // minimal-ui: سرصفحهٔ متنی، کارت مرور تخت و کارت‌های تمرین تخت با آیکون خطی (بدون هنر و هاله).
    val queue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme

    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "practice_content") {
            Column(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().testTag("practice_hero")) {
                    if (asPage) {
                        BackHeader("تمرین و آزمون", subtitle = "مرور هوشمند، تست، فلش‌کارت و آزمون‌های واقعی", onBack = { nav.pop() })
                    } else {
                        ScreenTitle(title = "تمرین و آزمون", subtitle = "مرور هوشمند، تست، فلش‌کارت و آزمون‌های واقعی")
                    }
                }
                CalmCard(
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            androidx.compose.material.icons.Icons.Outlined.Autorenew,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "مرور هوشمند امروز",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface
                            )
                            Text(
                                if (queue.isEmpty()) "یادآوری فاصله‌دار (جعبهٔ لایتنر) · امروز خالی"
                                else "یادآوری فاصله‌دار (جعبهٔ لایتنر) · ${faDigits(queue.size)} مورد",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Surface(
                            onClick = { nav.push(Route.Review) },
                            shape = RoundedCornerShape(12.dp),
                            color = colors.primary,
                            modifier = Modifier.heightIn(min = 44.dp).testTag("practice_review_button")
                        ) {
                            Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (queue.isEmpty()) "وضعیت مرور" else "شروع مرور",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onPrimary
                                )
                            }
                        }
                    }
                }

                SectionHeader("انواع تمرین")

                val practiceCards: List<@Composable (Modifier) -> Unit> = listOf(
                    {
                        PracticeGridCard(
                            title = "آزمون کوتاه",
                            subtitle = "۱۰ سؤال تستی با پاسخ تشریحی",
                            icon = androidx.compose.material.icons.Icons.Outlined.Quiz,
                            accent = colors.primary,
                            onClick = { nav.push(Route.PickSubject(forQuiz = true)) },
                            modifier = it
                        )
                    },
                    {
                        PracticeGridCard(
                            title = "فلش‌کارت",
                            subtitle = "مرور سریع نکات و رمزها",
                            icon = androidx.compose.material.icons.Icons.Outlined.Style,
                            accent = colors.primary,
                            onClick = { nav.push(Route.PickSubject(forQuiz = false)) },
                            modifier = it
                        )
                    },
                    {
                        PracticeGridCard(
                            title = MinimalNames.EXAMS,
                            subtitle = "کنکور و نهایی: آرشیو دفترچه سال‌های قبل",
                            icon = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.Assignment,
                            accent = colors.primary,
                            onClick = { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE)) },
                            modifier = it
                        )
                    },
                    {
                        PracticeGridCard(
                            title = "سنجش سطح",
                            subtitle = "تشخیص نقطهٔ شروع دقیق",
                            icon = androidx.compose.material.icons.Icons.Outlined.TrackChanges,
                            accent = colors.primary,
                            onClick = { nav.push(Route.Tool(ToolId.DIAGNOSTIC)) },
                            modifier = it
                        )
                    }
                )
                androidx.compose.foundation.layout.BoxWithConstraints(Modifier.padding(horizontal = ScreenPadding)) {
                    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
                    val cols = when {
                        maxWidth >= 760.dp -> 4
                        maxWidth < 380.dp || fontScale >= 1.3f -> 1
                        else -> 2
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        practiceCards.chunked(cols).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                row.forEach { c -> c(Modifier.weight(1f).fillMaxHeight()) }
                                repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeGridCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    glyph: com.example.ui.calm.art.GlyphKind? = null,
    onClick: () -> Unit
) {
    if (com.example.ui.theme.isMinimalUi()) PracticeGridCardMinimal(title = title, subtitle = subtitle, icon = icon, accent = accent, modifier = modifier, glyph = glyph, onClick = onClick) else PracticeGridCardClassic(title = title, subtitle = subtitle, icon = icon, accent = accent, modifier = modifier, glyph = glyph, onClick = onClick)
}

@Composable
private fun PracticeGridCardClassic(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    glyph: com.example.ui.calm.art.GlyphKind? = null,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    CalmCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(0.dp)
    ) {
      // Graphics Pro (2): هالهٔ رنگی گوشهٔ کارت با رنگ همان نوع تمرین
      Column(Modifier.fillMaxWidth().accentWash(accent).padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (glyph != null) com.example.ui.calm.art.GlyphTile(glyph, accent, size = 54.dp)
            else SvgIconBox(icon = icon, tint = accent, size = 50.dp, iconSize = 26.dp)
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = colors.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
      }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun PracticeGridCardMinimal(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    glyph: com.example.ui.calm.art.GlyphKind? = null,
    onClick: () -> Unit
) {
    // minimal-ui: کارت تخت با خط مویی، آیکون خطی خنثی؛ بدون هاله و کاشی رنگی.
    val colors = MaterialTheme.colorScheme
    CalmCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(24.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = colors.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ReviewScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) ReviewScreenMinimal(viewModel = viewModel, uiState = uiState, nav = nav) else ReviewScreenClassic(viewModel = viewModel, uiState = uiState, nav = nav)
}

@Composable
private fun ReviewScreenClassic(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val queue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val lessonById = remember(uiState.allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)) FlashcardAndQuizBank.lessonsById
        else uiState.allLessons.associateBy { it.id }
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
        item { BackHeader("مرور امروز", subtitle = if (queue.isEmpty()) null else "${faDigits(queue.size)} مورد", onBack = { nav.pop() }) }
        if (queue.isEmpty()) {
            item { EmptyStateView("برای امروز مروری نمانده. فردا دوباره سر بزن.", art = { m -> com.example.ui.calm.art.TrophyArt(m) }) }
        }
        items(queue, key = { it.itemId }) { card ->
            val lesson = lessonById[card.topicId]
            val subject = SubjectCatalog.getSubjectById(card.subjectId)
            val title = lesson?.title ?: subject.shortTitle
            CalmCard(
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
                accentBorder = subject.color,
                contentPadding = PaddingValues(0.dp)
            ) {
              Column(Modifier.fillMaxWidth().accentWash(subject.color, 0.8f).padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SubjectSvgBadge(subjectId = subject.id, size = 40.dp, iconSize = 20.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 4, overflow = TextOverflow.Ellipsis)
                        Text(
                            "یادت هست این درس دربارهٔ چه بود؟",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryAction("یادم بود", modifier = Modifier.weight(1f)) { viewModel.recordReviewAttempt(card, true) }
                    SecondaryAction("یادم نبود", modifier = Modifier.weight(1f)) { viewModel.recordReviewAttempt(card, false) }
                }
                if (lesson != null) {
                    androidx.compose.material3.TextButton(onClick = { nav.openLesson(lesson.id) }) {
                        Text("دوباره خواندن درس")
                    }
                }
              }
            }
        }
    }
}

@Composable
private fun ReviewScreenMinimal(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    // minimal-ui: کارت‌های مرور تخت (بدون هاله و قاب رنگی درس).
    val queue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val lessonById = remember(uiState.allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)) FlashcardAndQuizBank.lessonsById
        else uiState.allLessons.associateBy { it.id }
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
        item { BackHeader("مرور امروز", subtitle = if (queue.isEmpty()) null else "${faDigits(queue.size)} مورد", onBack = { nav.pop() }) }
        if (queue.isEmpty()) {
            item { EmptyStateView("برای امروز مروری نمانده. فردا دوباره سر بزن.", art = { m -> com.example.ui.calm.art.TrophyArt(m) }) }
        }
        items(queue, key = { it.itemId }) { card ->
            val lesson = lessonById[card.topicId]
            val subject = SubjectCatalog.getSubjectById(card.subjectId)
            val title = lesson?.title ?: subject.shortTitle
            CalmCard(
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    subject.shortTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 4, overflow = TextOverflow.Ellipsis)
                Text(
                    "یادت هست این درس دربارهٔ چه بود؟",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryAction("یادم بود", modifier = Modifier.weight(1f)) { viewModel.recordReviewAttempt(card, true) }
                    SecondaryAction("یادم نبود", modifier = Modifier.weight(1f)) { viewModel.recordReviewAttempt(card, false) }
                }
                if (lesson != null) {
                    androidx.compose.material3.TextButton(onClick = { nav.openLesson(lesson.id) }) {
                        Text("دوباره خواندن درس")
                    }
                }
            }
        }
    }
}

private fun matchesSubject(raw: String, target: String?): Boolean =
    target == null || SubjectCatalog.getSubjectById(raw).id == target

@Composable
fun FlashcardScreen(subjectId: String?, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) FlashcardScreenMinimal(subjectId = subjectId, viewModel = viewModel, uiState = uiState, nav = nav) else FlashcardScreenClassic(subjectId = subjectId, viewModel = viewModel, uiState = uiState, nav = nav)
}

@Composable
private fun FlashcardScreenClassic(subjectId: String?, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val deck = remember(subjectId, uiState.allFlashcards) {
        val pool = if (subjectId != null && FlashcardAndQuizBank.isGlobalFlashcards(uiState.allFlashcards)) {
            FlashcardAndQuizBank.flashcardsBySubject[subjectId].orEmpty()
        } else if (subjectId == null) {
            uiState.allFlashcards
        } else {
            uiState.allFlashcards.filter { matchesSubject(it.subjectId, subjectId) }
        }
        pool
            .filter { (uiState.flashcardProgressMap[it.id]?.leitnerBox ?: 1) < 5 }
            .sortedBy { uiState.flashcardProgressMap[it.id]?.leitnerBox ?: 1 }
            .take(20)
    }
    var index by rememberSaveable(subjectId) { mutableIntStateOf(0) }
    var flipped by rememberSaveable(subjectId) { mutableStateOf(false) }
    val title = subjectId?.let { SubjectCatalog.getSubjectById(it).shortTitle } ?: "همهٔ دروس"
    val accent = subjectId?.let { SubjectCatalog.getSubjectById(it).color } ?: MaterialTheme.colorScheme.primary

    Column(modifier = Modifier.fillMaxSize()) {
        BackHeader("فلش‌کارت", subtitle = title, onBack = { nav.pop() })
        if (deck.isEmpty()) {
            QuietNote("برای این درس کارتی نمانده.")
            return@Column
        }
        if (index >= deck.size) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(ScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(12.dp))
                com.example.ui.calm.art.ResultCelebration(
                    fraction = 1f,
                    label = "${faDigits(deck.size)} کارت",
                    accent = accent,
                    height = 240.dp
                )
                Spacer(Modifier.height(12.dp))
                Text("این دسته تمام شد!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(18.dp))
                PrimaryAction("بازگشت", modifier = Modifier.fillMaxWidth()) { nav.pop() }
            }
            return@Column
        }
        ThinProgress((index + 1f) / deck.size, modifier = Modifier.padding(horizontal = ScreenPadding), height = 5.dp, barColor = accent)
        val card = deck[index]
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(ScreenPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = "کارت ${faDigits(index + 1)} از ${faDigits(deck.size)}",
                    color = accent
                )
                StatusPill(
                    text = if (flipped) "پاسخ" else "سؤال",
                    color = if (flipped) CalmSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))
            val themeController = LocalAppThemeController.current
            CalmCard(
                onClick = { flipped = !flipped },
                accentBorder = if (flipped) CalmSuccess else accent,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.heightIn(min = 240.dp)
            ) {
              Box(Modifier.fillMaxWidth().heightIn(min = 240.dp).accentWash(if (flipped) CalmSuccess else accent, 1.2f).padding(24.dp)) {
                AnimatedContent(
                    targetState = flipped,
                    transitionSpec = {
                        if (themeController.reduceMotionEnabled) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                        }
                    },
                    label = "flip"
                ) { f ->
                    Column {
                        ReadingText(if (f) card.backAnswer else card.frontQuestion, accent = if (f) CalmSuccess else accent)
                        if (f && themeController.showMnemonicsAndMemoryTricks && com.example.data.curriculum.MnemonicPurge1406.display(card.memoryHook).isNotBlank()) {
                            Spacer(Modifier.height(16.dp))
                            QuietBox(title = "قلاب حافظه") { ReadingText(com.example.data.curriculum.MnemonicPurge1406.display(card.memoryHook), accent = accent) }
                        }
                        if (!f) {
                            Spacer(Modifier.height(20.dp))
                            Text(
                                "اول در ذهنت جواب بده، بعد روی کارت بزن.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
              }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!flipped) {
                PrimaryAction("نمایش پاسخ", modifier = Modifier.fillMaxWidth()) { flipped = true }
            } else {
                SecondaryAction("بلد نبودم", modifier = Modifier.weight(1f)) {
                    viewModel.answerFlashcard(card, false); flipped = false; index++
                }
                PrimaryAction("بلد بودم", modifier = Modifier.weight(1f)) {
                    viewModel.answerFlashcard(card, true); flipped = false; index++
                }
            }
        }
    }
}

@Composable
private fun FlashcardScreenMinimal(subjectId: String?, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val deck = remember(subjectId, uiState.allFlashcards) {
        val pool = if (subjectId != null && FlashcardAndQuizBank.isGlobalFlashcards(uiState.allFlashcards)) {
            FlashcardAndQuizBank.flashcardsBySubject[subjectId].orEmpty()
        } else if (subjectId == null) {
            uiState.allFlashcards
        } else {
            uiState.allFlashcards.filter { matchesSubject(it.subjectId, subjectId) }
        }
        pool
            .filter { (uiState.flashcardProgressMap[it.id]?.leitnerBox ?: 1) < 5 }
            .sortedBy { uiState.flashcardProgressMap[it.id]?.leitnerBox ?: 1 }
            .take(20)
    }
    var index by rememberSaveable(subjectId) { mutableIntStateOf(0) }
    var flipped by rememberSaveable(subjectId) { mutableStateOf(false) }
    val title = subjectId?.let { SubjectCatalog.getSubjectById(it).shortTitle } ?: "همهٔ دروس"
    val accent = subjectId?.let { readableAccent(SubjectCatalog.getSubjectById(it).color) } ?: MaterialTheme.colorScheme.primary // مینیمال گرم: رنگ نرم همان درس

    Column(modifier = Modifier.fillMaxSize()) {
        BackHeader("فلش‌کارت", subtitle = title, onBack = { nav.pop() })
        if (deck.isEmpty()) {
            QuietNote("برای این درس کارتی نمانده.")
            return@Column
        }
        if (index >= deck.size) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(ScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(12.dp))
                com.example.ui.calm.art.ResultCelebration(
                    fraction = 1f,
                    label = "${faDigits(deck.size)} کارت",
                    accent = accent,
                    height = 240.dp
                )
                Spacer(Modifier.height(12.dp))
                Text("این دسته تمام شد!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(18.dp))
                PrimaryAction("بازگشت", modifier = Modifier.fillMaxWidth()) { nav.pop() }
            }
            return@Column
        }
        ThinProgress((index + 1f) / deck.size, modifier = Modifier.padding(horizontal = ScreenPadding), height = 5.dp, barColor = accent)
        val card = deck[index]
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(ScreenPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = "کارت ${faDigits(index + 1)} از ${faDigits(deck.size)}",
                    color = accent
                )
                StatusPill(
                    text = if (flipped) "پاسخ" else "سؤال",
                    color = if (flipped) CalmSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))
            val themeController = LocalAppThemeController.current
            CalmCard(
                onClick = { flipped = !flipped },
                accentBorder = if (flipped) CalmSuccess else accent,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.heightIn(min = 240.dp)
            ) {
              Box(Modifier.fillMaxWidth().heightIn(min = 240.dp).accentWash(if (flipped) CalmSuccess else accent, 1.2f).padding(24.dp)) {
                AnimatedContent(
                    targetState = flipped,
                    transitionSpec = {
                        if (themeController.reduceMotionEnabled) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                        }
                    },
                    label = "flip"
                ) { f ->
                    Column {
                        ReadingText(if (f) card.backAnswer else card.frontQuestion, accent = if (f) CalmSuccess else accent)
                        if (f && themeController.showMnemonicsAndMemoryTricks && com.example.data.curriculum.MnemonicPurge1406.display(card.memoryHook).isNotBlank()) {
                            Spacer(Modifier.height(16.dp))
                            QuietBox(title = "قلاب حافظه") { ReadingText(com.example.data.curriculum.MnemonicPurge1406.display(card.memoryHook), accent = accent) }
                        }
                        if (!f) {
                            Spacer(Modifier.height(20.dp))
                            Text(
                                "اول در ذهنت جواب بده، بعد روی کارت بزن.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
              }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!flipped) {
                PrimaryAction("نمایش پاسخ", modifier = Modifier.fillMaxWidth()) { flipped = true }
            } else {
                SecondaryAction("بلد نبودم", modifier = Modifier.weight(1f)) {
                    viewModel.answerFlashcard(card, false); flipped = false; index++
                }
                PrimaryAction("بلد بودم", modifier = Modifier.weight(1f)) {
                    viewModel.answerFlashcard(card, true); flipped = false; index++
                }
            }
        }
    }
}

@Composable
fun QuizScreen(subjectId: String?, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    if (com.example.ui.theme.isMinimalUi()) QuizScreenMinimal(subjectId = subjectId, viewModel = viewModel, uiState = uiState, nav = nav) else QuizScreenClassic(subjectId = subjectId, viewModel = viewModel, uiState = uiState, nav = nav)
}

@Composable
private fun QuizScreenClassic(subjectId: String?, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val quizSeed = rememberSaveable(subjectId) { Random.nextInt() }
    val questions = remember(subjectId, quizSeed, uiState.allQuizQuestions) {
        val pool = if (subjectId != null && FlashcardAndQuizBank.isGlobalQuizzes(uiState.allQuizQuestions)) {
            FlashcardAndQuizBank.quizQuestionsBySubject[subjectId].orEmpty()
        } else if (subjectId == null) {
            uiState.allQuizQuestions
        } else {
            uiState.allQuizQuestions.filter { matchesSubject(it.subjectId, subjectId) }
        }
        val valid = pool.filter { it.options.size >= 2 && it.correctOptionIndex in it.options.indices }
        val rng = Random(quizSeed)
        if (valid.size <= 10) {
            valid.shuffled(rng)
        } else {
            val mutable = valid.toMutableList()
            for (i in 0 until 10) {
                val j = rng.nextInt(i, mutable.size)
                val tmp = mutable[i]
                mutable[i] = mutable[j]
                mutable[j] = tmp
            }
            mutable.subList(0, 10).toList()
        }
    }
    var index by rememberSaveable(subjectId, quizSeed) { mutableIntStateOf(0) }
    val answers = rememberSaveable(
        subjectId,
        quizSeed,
        saver = listSaver(
            save = { map -> map.entries.map { "${it.key}\u001F${it.value}" } },
            restore = { entries ->
                mutableStateMapOf<String, Int>().apply {
                    entries.forEach { raw ->
                        val sep = raw.lastIndexOf('\u001F')
                        if (sep > 0) {
                            val k = raw.substring(0, sep)
                            val v = raw.substring(sep + 1).toIntOrNull()
                            if (v != null) put(k, v)
                        }
                    }
                }
            }
        )
    ) { mutableStateMapOf<String, Int>() }
    val questionTimes = remember(subjectId, quizSeed) { mutableStateMapOf<String, Int>() }
    var questionStartMillis by remember(index, subjectId, quizSeed) {
        mutableStateOf(SystemClock.elapsedRealtime())
    }
    var submitted by rememberSaveable(subjectId, quizSeed) { mutableStateOf(false) }
    val title = subjectId?.let { SubjectCatalog.getSubjectById(it).shortTitle } ?: "همهٔ دروس"
    val accent = subjectId?.let { SubjectCatalog.getSubjectById(it).color } ?: MaterialTheme.colorScheme.primary

    Column(modifier = Modifier.fillMaxSize()) {
        BackHeader("آزمون کوتاه", subtitle = title, onBack = { nav.pop() })
        if (questions.isEmpty()) {
            QuietNote("برای این درس سؤالی پیدا نشد.")
            return@Column
        }
        if (index >= questions.size) {
            androidx.compose.runtime.LaunchedEffect(questions) {
                if (!submitted) {
                    submitted = true
                    val attempt = buildQuizExamAttempt(
                        questions = questions,
                        answeredOptions = answers.toMap(),
                        subjectId = subjectId ?: "mixed",
                        title = "آزمون کوتاه $title",
                        questionTimesSeconds = questionTimes.toMap()
                    )
                    viewModel.submitExamAttempt(attempt)
                }
            }
            val correct = questions.count { answers[it.id] == it.correctOptionIndex }
            val avgSeconds = if (questionTimes.isNotEmpty()) questionTimes.values.average().toInt().coerceAtLeast(1) else 0
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(ScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(24.dp))
                CalmCard(contentPadding = PaddingValues(24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // v7 فوق‌گرافیکی ۲: صحنهٔ نتیجه (پرتو، هاله، حلقهٔ متحرک، ستاره، کاغذ رنگی)
                        com.example.ui.calm.art.ResultCelebration(
                            fraction = correct.toFloat() / questions.size,
                            label = "${faDigits(correct)} از ${faDigits(questions.size)}",
                            accent = accent
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            if (correct * 2 >= questions.size) "عالی بود! همین‌طور ادامه بده." else "اشکالی ندارد؛ با مرور درس‌ها بهتر می‌شود.",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        ResultStatRow(
                            correct = correct,
                            wrong = questions.count { answers[it.id] != null && answers[it.id] != it.correctOptionIndex },
                            skipped = questions.count { answers[it.id] == null }
                        )
                        if (avgSeconds > 0) {
                            Spacer(Modifier.height(12.dp))
                            StatusPill(
                                text = "میانگین سرعت پاسخ: ${faDigits(avgSeconds)} ثانیه به ازای هر سؤال",
                                color = accent
                            )
                        }
                        Spacer(Modifier.height(22.dp))
                        PrimaryAction("بازگشت", modifier = Modifier.fillMaxWidth()) { nav.pop() }
                    }
                }
            }
            return@Column
        }
        // Graphics Pro (2): نوار قطعه‌ای — هر سؤال یک قطعه با رنگ نتیجه‌اش (۱۶ سؤال یا کمتر)
        if (questions.size <= 16) {
            SegmentedProgress(
                states = questions.mapIndexed { qi, qq ->
                    val a = answers[qq.id]
                    when {
                        a != null && a == qq.correctOptionIndex -> SegmentState.CORRECT
                        a != null -> SegmentState.WRONG
                        qi == index -> SegmentState.CURRENT
                        qi < index -> SegmentState.SKIPPED
                        else -> SegmentState.PENDING
                    }
                },
                accent = accent,
                modifier = Modifier.padding(horizontal = ScreenPadding)
            )
        } else {
            ThinProgress((index + 1f) / questions.size, modifier = Modifier.padding(horizontal = ScreenPadding), height = 5.dp, barColor = accent)
        }
        val q = questions[index]
        val chosen = answers[q.id] ?: -1
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(ScreenPadding)
        ) {
            StatusPill(
                text = "سؤال ${faDigits(index + 1)} از ${faDigits(questions.size)}",
                color = accent
            )
            Spacer(Modifier.height(14.dp))
            LessonPartCard(LessonPart.CHECK, title = null, tag = "quiz_question_card") {
                val stem = remember(q.id, q.questionText) { com.example.data.exam.QuestionDisplayText.forQuestion(q.id, q.questionText) }
                ReadingText(stem.text, accent = accent)
                com.example.ui.answers.QuestionFigure(q.id, stem.figureDescription)
            }
            Spacer(Modifier.height(10.dp))
            var stuckLesson by remember(q.id) { mutableStateOf<com.example.data.curriculum.ZeroLesson?>(null) }
            StuckButton(modifier = Modifier.fillMaxWidth()) {
                stuckLesson = StuckResolver.lessonForQuestion(q, uiState.allLessons)
                if (stuckLesson == null) viewModel.showMessage("برای این سؤال درس مرتبطی پیدا نشد.")
            }
            stuckLesson?.let { related ->
                StuckOnTopicSheet(
                    lesson = related,
                    uiState = uiState,
                    onOpenLesson = { id -> stuckLesson = null; nav.push(Route.Lesson(id)) },
                    onDismiss = { stuckLesson = null }
                )
            }
            Spacer(Modifier.height(18.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                q.options.forEachIndexed { i, opt ->
                    OptionCard(
                        text = opt,
                        optionNumber = i + 1,
                        state = when {
                            chosen == -1 -> OptionState.IDLE
                            i == q.correctOptionIndex -> OptionState.CORRECT
                            i == chosen -> OptionState.WRONG
                            else -> OptionState.DIM
                        },
                        onClick = {
                            if (chosen == -1) {
                                val elapsedSec = ((SystemClock.elapsedRealtime() - questionStartMillis) / 1000L)
                                    .toInt().coerceIn(1, 600)
                                questionTimes[q.id] = elapsedSec
                                answers[q.id] = i
                            }
                        }
                    )
                }
            }
            if (chosen != -1 && (q.zeroLevelSolution.isNotBlank() || q.shortcutTechnique.isNotBlank())) {
                Spacer(Modifier.height(18.dp))
                // پاسخ‌نامهٔ تمیز: تراشهٔ پاسخ درست، گام‌های راه حل، یک نکته، منبع کوچک (بدون پیوند خام و بدون زیرخط)
                LessonPartCard(LessonPart.SOLUTION, title = null) {
                    com.example.ui.answers.AnswerSheetBlock(q.zeroLevelSolution, q.shortcutTechnique, q.correctOptionIndex)
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 12.dp)) {
            PrimaryAction(
                if (chosen == -1) "رد شو" else if (index == questions.lastIndex) "دیدن نتیجه" else "سؤال بعدی",
                modifier = Modifier.fillMaxWidth()
            ) { index++ }
        }
    }
}

@Composable
private fun QuizScreenMinimal(subjectId: String?, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val quizSeed = rememberSaveable(subjectId) { Random.nextInt() }
    val questions = remember(subjectId, quizSeed, uiState.allQuizQuestions) {
        val pool = if (subjectId != null && FlashcardAndQuizBank.isGlobalQuizzes(uiState.allQuizQuestions)) {
            FlashcardAndQuizBank.quizQuestionsBySubject[subjectId].orEmpty()
        } else if (subjectId == null) {
            uiState.allQuizQuestions
        } else {
            uiState.allQuizQuestions.filter { matchesSubject(it.subjectId, subjectId) }
        }
        val valid = pool.filter { it.options.size >= 2 && it.correctOptionIndex in it.options.indices }
        val rng = Random(quizSeed)
        if (valid.size <= 10) {
            valid.shuffled(rng)
        } else {
            val mutable = valid.toMutableList()
            for (i in 0 until 10) {
                val j = rng.nextInt(i, mutable.size)
                val tmp = mutable[i]
                mutable[i] = mutable[j]
                mutable[j] = tmp
            }
            mutable.subList(0, 10).toList()
        }
    }
    var index by rememberSaveable(subjectId, quizSeed) { mutableIntStateOf(0) }
    val answers = rememberSaveable(
        subjectId,
        quizSeed,
        saver = listSaver(
            save = { map -> map.entries.map { "${it.key}\u001F${it.value}" } },
            restore = { entries ->
                mutableStateMapOf<String, Int>().apply {
                    entries.forEach { raw ->
                        val sep = raw.lastIndexOf('\u001F')
                        if (sep > 0) {
                            val k = raw.substring(0, sep)
                            val v = raw.substring(sep + 1).toIntOrNull()
                            if (v != null) put(k, v)
                        }
                    }
                }
            }
        )
    ) { mutableStateMapOf<String, Int>() }
    val questionTimes = remember(subjectId, quizSeed) { mutableStateMapOf<String, Int>() }
    var questionStartMillis by remember(index, subjectId, quizSeed) {
        mutableStateOf(SystemClock.elapsedRealtime())
    }
    var submitted by rememberSaveable(subjectId, quizSeed) { mutableStateOf(false) }
    val title = subjectId?.let { SubjectCatalog.getSubjectById(it).shortTitle } ?: "همهٔ دروس"
    val accent = subjectId?.let { readableAccent(SubjectCatalog.getSubjectById(it).color) } ?: MaterialTheme.colorScheme.primary // مینیمال گرم: رنگ نرم همان درس

    Column(modifier = Modifier.fillMaxSize()) {
        BackHeader("آزمون کوتاه", subtitle = title, onBack = { nav.pop() })
        if (questions.isEmpty()) {
            QuietNote("برای این درس سؤالی پیدا نشد.")
            return@Column
        }
        if (index >= questions.size) {
            androidx.compose.runtime.LaunchedEffect(questions) {
                if (!submitted) {
                    submitted = true
                    val attempt = buildQuizExamAttempt(
                        questions = questions,
                        answeredOptions = answers.toMap(),
                        subjectId = subjectId ?: "mixed",
                        title = "آزمون کوتاه $title",
                        questionTimesSeconds = questionTimes.toMap()
                    )
                    viewModel.submitExamAttempt(attempt)
                }
            }
            val correct = questions.count { answers[it.id] == it.correctOptionIndex }
            val avgSeconds = if (questionTimes.isNotEmpty()) questionTimes.values.average().toInt().coerceAtLeast(1) else 0
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(ScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(24.dp))
                CalmCard(contentPadding = PaddingValues(24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // minimal-ui: نتیجه = حلقهٔ نازک + درصد (ResultCelebration در مینیمال)
                        com.example.ui.calm.art.ResultCelebration(
                            fraction = correct.toFloat() / questions.size,
                            label = "${faDigits(correct)} از ${faDigits(questions.size)}",
                            accent = accent
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            if (correct * 2 >= questions.size) "عالی بود! همین‌طور ادامه بده." else "اشکالی ندارد؛ با مرور درس‌ها بهتر می‌شود.",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        ResultStatRow(
                            correct = correct,
                            wrong = questions.count { answers[it.id] != null && answers[it.id] != it.correctOptionIndex },
                            skipped = questions.count { answers[it.id] == null }
                        )
                        if (avgSeconds > 0) {
                            Spacer(Modifier.height(12.dp))
                            StatusPill(
                                text = "میانگین سرعت پاسخ: ${faDigits(avgSeconds)} ثانیه به ازای هر سؤال",
                                color = accent
                            )
                        }
                        Spacer(Modifier.height(22.dp))
                        PrimaryAction("بازگشت", modifier = Modifier.fillMaxWidth()) { nav.pop() }
                    }
                }
            }
            return@Column
        }
        // Graphics Pro (2): نوار قطعه‌ای — هر سؤال یک قطعه با رنگ نتیجه‌اش (۱۶ سؤال یا کمتر)
        if (questions.size <= 16) {
            SegmentedProgress(
                states = questions.mapIndexed { qi, qq ->
                    val a = answers[qq.id]
                    when {
                        a != null && a == qq.correctOptionIndex -> SegmentState.CORRECT
                        a != null -> SegmentState.WRONG
                        qi == index -> SegmentState.CURRENT
                        qi < index -> SegmentState.SKIPPED
                        else -> SegmentState.PENDING
                    }
                },
                accent = accent,
                modifier = Modifier.padding(horizontal = ScreenPadding)
            )
        } else {
            ThinProgress((index + 1f) / questions.size, modifier = Modifier.padding(horizontal = ScreenPadding), height = 5.dp, barColor = accent)
        }
        val q = questions[index]
        val chosen = answers[q.id] ?: -1
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(ScreenPadding)
        ) {
            StatusPill(
                text = "سؤال ${faDigits(index + 1)} از ${faDigits(questions.size)}",
                color = accent
            )
            Spacer(Modifier.height(14.dp))
            LessonPartCard(LessonPart.CHECK, title = null, tag = "quiz_question_card") {
                val stem = remember(q.id, q.questionText) { com.example.data.exam.QuestionDisplayText.forQuestion(q.id, q.questionText) }
                ReadingText(stem.text, accent = accent)
                com.example.ui.answers.QuestionFigure(q.id, stem.figureDescription)
            }
            Spacer(Modifier.height(10.dp))
            var stuckLesson by remember(q.id) { mutableStateOf<com.example.data.curriculum.ZeroLesson?>(null) }
            StuckButton(modifier = Modifier.fillMaxWidth()) {
                stuckLesson = StuckResolver.lessonForQuestion(q, uiState.allLessons)
                if (stuckLesson == null) viewModel.showMessage("برای این سؤال درس مرتبطی پیدا نشد.")
            }
            stuckLesson?.let { related ->
                StuckOnTopicSheet(
                    lesson = related,
                    uiState = uiState,
                    onOpenLesson = { id -> stuckLesson = null; nav.push(Route.Lesson(id)) },
                    onDismiss = { stuckLesson = null }
                )
            }
            Spacer(Modifier.height(18.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                q.options.forEachIndexed { i, opt ->
                    OptionCard(
                        text = opt,
                        optionNumber = i + 1,
                        state = when {
                            chosen == -1 -> OptionState.IDLE
                            i == q.correctOptionIndex -> OptionState.CORRECT
                            i == chosen -> OptionState.WRONG
                            else -> OptionState.DIM
                        },
                        onClick = {
                            if (chosen == -1) {
                                val elapsedSec = ((SystemClock.elapsedRealtime() - questionStartMillis) / 1000L)
                                    .toInt().coerceIn(1, 600)
                                questionTimes[q.id] = elapsedSec
                                answers[q.id] = i
                            }
                        }
                    )
                }
            }
            if (chosen != -1 && (q.zeroLevelSolution.isNotBlank() || q.shortcutTechnique.isNotBlank())) {
                Spacer(Modifier.height(18.dp))
                // پاسخ‌نامهٔ تمیز: تراشهٔ پاسخ درست، گام‌های راه حل، یک نکته، منبع کوچک (بدون پیوند خام و بدون زیرخط)
                LessonPartCard(LessonPart.SOLUTION, title = null) {
                    com.example.ui.answers.AnswerSheetBlock(q.zeroLevelSolution, q.shortcutTechnique, q.correctOptionIndex)
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 12.dp)) {
            PrimaryAction(
                if (chosen == -1) "رد شو" else if (index == questions.lastIndex) "دیدن نتیجه" else "سؤال بعدی",
                modifier = Modifier.fillMaxWidth()
            ) { index++ }
        }
    }
}
