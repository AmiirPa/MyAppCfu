package com.example.ui.mindmap

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.example.data.mindmap.MemoryCodeCard
import com.example.data.mindmap.MindMapCatalog
import com.example.data.mindmap.SubjectMindMap
import com.example.ui.calm.BackHeader
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ThinProgress
import com.example.ui.calm.ds.contrastOn
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text
import kotlin.random.Random

private enum class QuizStyle { CODE_TO_TOPIC, TOPIC_TO_CODE, PAIR_MATCH, PROVERB_TO_TOPIC }

data class CodingQuizQuestion(
    val sourceMap: SubjectMindMap,
    val sourceCard: MemoryCodeCard,
    val promptTag: String,
    val promptText: String,
    val options: List<String>,
    val correctIndex: Int
)

/**
 * مولد آزمون بازیابی فعال (Active Recall) از تمام کدینگ‌ها و ضرب‌المثل‌های ۲۹ درس.
 */
object MindMapQuizGenerator {

    fun generate(
        targetMaps: List<SubjectMindMap>,
        onlyUnmemorized: Boolean,
        memorizedIds: Set<String>,
        maxQuestions: Int = 10,
        seed: Int = Random.nextInt()
    ): List<CodingQuizQuestion> {
        val rng = Random(seed)
        val allPool = MindMapCatalog.maps.flatMap { m -> m.memoryCodes.map { m to it } }
        val filteredPool = targetMaps
            .flatMap { m -> m.memoryCodes.map { m to it } }
            .filter { (_, card) -> !onlyUnmemorized || card.id !in memorizedIds }
            .ifEmpty { targetMaps.flatMap { m -> m.memoryCodes.map { m to it } } }

        val picked = filteredPool.shuffled(rng).take(maxQuestions.coerceAtMost(filteredPool.size))
        return picked.mapIndexed { idx, (map, card) ->
            val availableStyles = buildList {
                add(QuizStyle.CODE_TO_TOPIC)
                add(QuizStyle.TOPIC_TO_CODE)
                if (card.decodedPairs.isNotEmpty()) add(QuizStyle.PAIR_MATCH)
                if (card.proverbOrRhyme.isNotBlank()) add(QuizStyle.PROVERB_TO_TOPIC)
            }
            val style = availableStyles[idx % availableStyles.size]
            buildQuestion(map, card, style, allPool, rng)
        }
    }

    private fun buildQuestion(
        map: SubjectMindMap,
        card: MemoryCodeCard,
        style: QuizStyle,
        allPool: List<Pair<SubjectMindMap, MemoryCodeCard>>,
        rng: Random
    ): CodingQuizQuestion {
        val sameMapOthers = map.memoryCodes.filter { it.id != card.id }
        val globalOthers = allPool.filter { (_, c) -> c.id != card.id }.map { it.second }

        return when (style) {
            QuizStyle.CODE_TO_TOPIC -> {
                val correct = card.topicTitle
                val distractors = (sameMapOthers.shuffled(rng) + globalOthers.shuffled(rng))
                    .map { it.topicTitle }
                    .filter { it != correct }
                    .distinct()
                    .take(3)
                val options = (listOf(correct) + distractors).shuffled(rng)
                CodingQuizQuestion(
                    sourceMap = map,
                    sourceCard = card,
                    promptTag = "رمز ← مبحث",
                    promptText = "کدینگ «${card.codeWord}» مربوط به کدام مبحث در درس ${map.shortTitle} است؟",
                    options = options,
                    correctIndex = options.indexOf(correct)
                )
            }
            QuizStyle.TOPIC_TO_CODE -> {
                val correct = card.codeWord
                val distractors = (sameMapOthers.shuffled(rng) + globalOthers.shuffled(rng))
                    .map { it.codeWord }
                    .filter { it != correct }
                    .distinct()
                    .take(3)
                val options = (listOf(correct) + distractors).shuffled(rng)
                CodingQuizQuestion(
                    sourceMap = map,
                    sourceCard = card,
                    promptTag = "مبحث ← رمز",
                    promptText = "برای به خاطر سپردن «${card.topicTitle}» کدام کدینگ معنادار درست است؟",
                    options = options,
                    correctIndex = options.indexOf(correct)
                )
            }
            QuizStyle.PAIR_MATCH -> {
                val pair = card.decodedPairs.random(rng)
                val correct = pair.second
                val otherValues = (
                    card.decodedPairs.filter { it != pair }.map { it.second } +
                        sameMapOthers.flatMap { it.decodedPairs.map { p -> p.second } } +
                        globalOthers.shuffled(rng).take(20).flatMap { it.decodedPairs.map { p -> p.second } }
                    )
                    .filter { it != correct && it.isNotBlank() }
                    .distinct()
                    .shuffled(rng)
                    .take(3)
                val options = (listOf(correct) + otherValues).shuffled(rng)
                CodingQuizQuestion(
                    sourceMap = map,
                    sourceCard = card,
                    promptTag = "رمزگشایی سریع",
                    promptText = "در مبحث «${card.topicTitle}»، معادل درستِ «${pair.first}» کدام است؟",
                    options = options,
                    correctIndex = options.indexOf(correct)
                )
            }
            QuizStyle.PROVERB_TO_TOPIC -> {
                val correct = card.topicTitle
                val distractors = (sameMapOthers.shuffled(rng) + globalOthers.shuffled(rng))
                    .map { it.topicTitle }
                    .filter { it != correct }
                    .distinct()
                    .take(3)
                val options = (listOf(correct) + distractors).shuffled(rng)
                CodingQuizQuestion(
                    sourceMap = map,
                    sourceCard = card,
                    promptTag = "ضرب‌المثل ← مبحث",
                    promptText = "${card.proverbOrRhyme}\nاین جملهٔ شیرین برای یادآوری کدام مبحث است؟",
                    options = options,
                    correctIndex = options.indexOf(correct)
                )
            }
        }
    }
}

/**
 * صفحهٔ آزمون بازیابی فعال کدینگ‌ها (تک‌درس یا کل ۲۹ درس) برای تبدیل حفظ کردن به تسلط قطعی.
 */
@Composable
fun MindMapCodingQuizScreen(
    title: String,
    targetMaps: List<SubjectMindMap>,
    onlyUnmemorized: Boolean,
    memorizedIds: Set<String>,
    onMarkMemorized: (String) -> Unit,
    onBack: () -> Unit
) {
    // «حالت هانوفر»: آزمون تمام‌صفحه؛ میان‌برهای سراسری کار نمی‌کنند
    com.example.ui.keypad.BlockKeypadShortcuts()
    val colors = MaterialTheme.colorScheme
    var runSeed by remember { mutableIntStateOf(Random.nextInt()) }
    val questions = remember(targetMaps, onlyUnmemorized, runSeed) {
        MindMapQuizGenerator.generate(
            targetMaps = targetMaps,
            onlyUnmemorized = onlyUnmemorized,
            memorizedIds = memorizedIds,
            maxQuestions = if (targetMaps.size == 1) targetMaps.first().memoryCodes.size.coerceAtMost(10) else 12,
            seed = runSeed
        )
    }

    var currentIndex by remember(runSeed) { mutableIntStateOf(0) }
    var selectedOption by remember(runSeed) { mutableStateOf<Int?>(null) }
    var correctCount by remember(runSeed) { mutableIntStateOf(0) }
    var streak by remember(runSeed) { mutableIntStateOf(0) }
    var finished by remember(runSeed) { mutableStateOf(false) }

    if (questions.isEmpty()) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item { BackHeader(title = title, onBack = onBack) }
            item {
                CalmCard(modifier = Modifier.padding(ScreenPadding)) {
                    Text(
                        text = "آفرین! هیچ کدینگ حفظ‌نشده‌ای در این بخش نمانده است.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = CalmSuccess
                    )
                }
            }
        }
        return
    }

    if (finished) {
        val total = questions.size
        val pct = (correctCount * 100) / total.coerceAtLeast(1)
        val resultColor = when {
            pct >= 80 -> CalmSuccess
            pct >= 55 -> readableAccent(colors.tertiary)
            else -> colors.error
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("coding_quiz_result_screen"),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item { BackHeader(title = "نتیجهٔ آزمون حافظه", subtitle = title, onBack = onBack) }
            item {
                CalmCard(
                    accentBorder = resultColor.copy(alpha = 0.55f),
                    contentPadding = PaddingValues(20.dp),
                    modifier = Modifier.padding(ScreenPadding)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(resultColor.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EmojiEvents,
                                contentDescription = "نتیجه آزمون",
                                tint = resultColor,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Text(
                            text = "${faDigits(pct)}٪ تسلط در این دور",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = resultColor
                        )
                        Text(
                            text = "${faDigits(correctCount)} پاسخ درست از ${faDigits(total)} سؤال بازیابی فعال",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface,
                            textAlign = TextAlign.Center
                        )
                        ThinProgress(
                            fraction = correctCount.toFloat() / total.coerceAtLeast(1),
                            height = 8.dp,
                            barColor = resultColor
                        )
                        Text(
                            text = when {
                                pct >= 80 -> "عالی! حالا برو سراغ آزمون‌های زمان‌دار واقعی کنکور و نهایی تا تسلطت قطعی شود."
                                pct >= 55 -> "خوب است! یک دور دیگر فقط روی کدینگ‌های غلط زده مرور کن تا به بالای ۸۰٪ برسی."
                                else -> "عالی که امتحان دادی! الان دقیقاً فهمیدی کدام رمزها هنوز در ذهن ننشسته‌اند؛ یک دور آرام مرور و دوباره بزن."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = { runSeed = Random.nextInt() },
                            shape = androidx.compose.foundation.shape.CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("coding_quiz_retry_btn")
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("یک دور آزمون جدید")
                        }
                        OutlinedButton(
                            onClick = onBack,
                            shape = androidx.compose.foundation.shape.CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("coding_quiz_done_btn")
                        ) {
                            Text("بازگشت به مایند مپ")
                        }
                    }
                }
            }
        }
        return
    }

    val q = questions[currentIndex]
    val accent = com.example.ui.m28.subjectColor(q.sourceMap.id)
    val answered = selectedOption != null
    val isRight = selectedOption == q.correctIndex

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("coding_quiz_active_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item {
            // سربرگ صفحهٔ سؤال «معلم ۲۸»: رنگ هویت درس، «سؤال n از N» و نوار پیشرفت داخل سربرگ
            com.example.ui.m28look.M28SubjectHeader(
                title = title,
                subtitle = "سؤال ${faDigits(currentIndex + 1)} از ${faDigits(questions.size)} · درست: ${faDigits(correctCount)}",
                subjectId = if (targetMaps.size == 1) targetMaps.first().id else q.sourceMap.id,
                onBack = onBack
            ) {
                Spacer(Modifier.height(10.dp))
                com.example.ui.m28.SmoothBar(
                    progress = (currentIndex + if (answered) 1 else 0).toFloat() / questions.size.coerceAtLeast(1),
                    color = accent
                )
                Spacer(Modifier.height(4.dp))
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(text = q.sourceMap.shortTitle, color = accent)
                    StatusPill(text = q.promptTag, color = colors.secondary)
                    if (streak >= 2) {
                        StatusPill(text = "زنجیره درست: ${faDigits(streak)}", color = CalmSuccess)
                    }
                }

                // کارت صورت سؤال
                CalmCard(
                    accentBorder = accent.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = com.example.ui.m28.AppIcons.Test,
                            contentDescription = "سؤال آزمون",
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = q.promptText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                    }
                }

                // گزینه‌ها (همه حداقل 48.dp)
                q.options.forEachIndexed { idx, opt ->
                    val picked = selectedOption == idx
                    val isOptCorrect = idx == q.correctIndex
                    val bg = when {
                        !answered -> colors.surfaceContainerLow
                        isOptCorrect -> CalmSuccess.copy(alpha = 0.16f)
                        picked && !isOptCorrect -> colors.error.copy(alpha = 0.14f)
                        else -> colors.surface.copy(alpha = 0.55f)
                    }
                    val border = when {
                        !answered -> colors.outline.copy(alpha = 0.45f)
                        isOptCorrect -> CalmSuccess
                        picked && !isOptCorrect -> colors.error
                        else -> colors.outlineVariant.copy(alpha = 0.3f)
                    }
                    Surface(
                        onClick = {
                            if (!answered) {
                                selectedOption = idx
                                if (idx == q.correctIndex) {
                                    correctCount++
                                    streak++
                                } else {
                                    streak = 0
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = bg,
                        border = BorderStroke(if (picked || (answered && isOptCorrect)) 1.5.dp else hairline(), border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("coding_quiz_opt_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            answered && isOptCorrect -> CalmSuccess
                                            answered && picked -> colors.error
                                            else -> accent.copy(alpha = 0.14f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (answered && isOptCorrect) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "درست", tint = contrastOn(CalmSuccess), modifier = Modifier.size(16.dp))
                                } else if (answered && picked) {
                                    Icon(Icons.Filled.Close, contentDescription = "غلط", tint = contrastOn(colors.error), modifier = Modifier.size(16.dp))
                                } else {
                                    Text(
                                        text = faDigits(idx + 1),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = accent
                                    )
                                }
                            }
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (answered && isOptCorrect) FontWeight.Bold else FontWeight.Medium,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // پاسخ تشریحی + ضرب‌المثل + دکمه ثبت در حفظ‌شده‌ها
                AnimatedVisibility(visible = answered, enter = fadeIn()) {
                    CalmCard(
                        accentBorder = if (isRight) CalmSuccess.copy(alpha = 0.55f) else colors.error.copy(alpha = 0.45f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (isRight) "عالی! دقیق و درست زدی." else "اشکالی ندارد؛ همین الان توی ذهنت قفل می‌شود:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isRight) CalmSuccess else colors.error
                            )
                            Text(
                                text = "${q.sourceCard.topicTitle} — «${q.sourceCard.codeWord}»",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            if (q.sourceCard.proverbOrRhyme.isNotBlank()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Outlined.FormatQuote, contentDescription = null, tint = readableAccent(colors.tertiary), modifier = Modifier.size(16.dp))
                                    Text(q.sourceCard.proverbOrRhyme, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = CalmSuccess, modifier = Modifier.size(16.dp))
                                Text(q.sourceCard.examHint, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            }
                            if (isRight && q.sourceCard.id !in memorizedIds) {
                                OutlinedButton(
                                    onClick = { onMarkMemorized(q.sourceCard.id) },
                                    shape = CircleShape,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = CalmSuccess, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("ثبت «${q.sourceCard.topicTitle}» در حفظ‌شده‌ها")
                                }
                            }
                            Button(
                                onClick = {
                                    if (currentIndex < questions.lastIndex) {
                                        currentIndex++
                                        selectedOption = null
                                    } else {
                                        finished = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = com.example.ui.m28.readableOn(accent)),
                                shape = CircleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("coding_quiz_next_btn")
                            ) {
                                Text(if (currentIndex < questions.lastIndex) "سؤال بعدی" else "مشاهدهٔ نتیجهٔ نهایی")
                            }
                        }
                    }
                }
            }
        }
    }
}
