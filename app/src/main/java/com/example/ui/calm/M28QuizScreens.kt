package com.example.ui.calm

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.QuizQuestionItem
import com.example.data.curriculum.SubjectCatalog
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.m28.AppChip
import com.example.ui.m28.adaptiveGridItems
import com.example.ui.m28.Bullet
import com.example.ui.m28.EmptyState
import com.example.ui.m28.FancyCard
import com.example.ui.m28.IconBadge
import com.example.ui.m28.Pill
import com.example.ui.m28.ProgressRing
import com.example.ui.m28.ScreenList
import com.example.ui.m28.SectionTitle
import com.example.ui.m28.SmoothBar
import com.example.ui.m28.TrophyArt
import com.example.ui.m28.WrapRow
import com.example.ui.m28.danger
import com.example.ui.m28.fa
import com.example.ui.m28.isDark
import com.example.ui.m28.readableOn
import com.example.ui.m28.subjectIcon
import com.example.ui.m28.subjectTones
import com.example.ui.m28.success
import com.example.ui.screens.buildQuizExamAttempt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

/*
 * v74 «عین معلم ۲۸»: quiz setup, quiz run and quiz result/review are literal ports of Moalem28
 * ui/screens/QuizScreens.kt (QuizSetupScreen / QuizRunScreen / OptionRow): ScreenList «تست <درس>» with the subject
 * IconBadge, «منبع سؤال‌ها / ترتیب / تعداد» chips and «شروع آزمون n سؤالی», «سؤال‌های غلط من» card; run = HeroHeader
 * «سؤال x از n • تألیفی» + SmoothBar, question FancyCard, numbered OptionRow (number square → ✓/✗), feedback card,
 * «قبلی / رد کردن (بدون نمره منفی) / سؤال بعد / پایان زودتر»; result = ring with the one-third-negative percent +
 * TrophyArt + counts, «بازگشت / مرور غلط‌ها», «مرور پاسخ‌ها». Data and saving are MyAppCfu's (QuizQuestionItem bank,
 * buildQuizExamAttempt). Smoothness: fades only (no slide/scale/bounce), pool work off the main thread.
 * Moalem28-only parts with no MyAppCfu data: ادوار/سال filters (the bank has no past-year tag) and «تست هر فصل».
 */

private fun subjectPool(uiState: KonkoorUiState, subjectId: String?): List<QuizQuestionItem> {
    val pool = if (subjectId != null && FlashcardAndQuizBank.isGlobalQuizzes(uiState.allQuizQuestions)) {
        FlashcardAndQuizBank.quizQuestionsBySubject[subjectId].orEmpty()
    } else if (subjectId == null) uiState.allQuizQuestions
    else uiState.allQuizQuestions.filter { SubjectCatalog.getSubjectById(it.subjectId).id == subjectId || it.subjectId == subjectId }
    return pool.filter { it.options.size >= 2 && it.correctOptionIndex in it.options.indices }
}

/** Question ids whose latest attempt was a wrong answer (Moalem28 «سؤال‌های غلط من»). */
private fun wrongIds(attempts: List<com.example.data.adaptive.ExamAttempt>): Set<String> {
    val last = HashMap<String, Boolean>()
    attempts.sortedBy { it.startedAtEpochDay }.forEach { a -> a.questions.forEach { q -> if (!q.wasSkipped) last[q.questionId] = q.isCorrect } }
    return last.filterValues { !it }.keys
}

@Composable
internal fun M28QuizSetupScreen(subjectId: String, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensurePracticeBankLoaded() }
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val col = subjectTones(subjectId).text
    val red = MaterialTheme.colorScheme.danger
    val attempts by viewModel.adaptiveExamAttempts.collectAsStateWithLifecycle()
    var random by rememberSaveable { mutableStateOf(true) }
    var count by rememberSaveable { mutableIntStateOf(20) }
    val pool = androidx.compose.runtime.produceState(0, subjectId, uiState.allQuizQuestions) {
        value = withContext(Dispatchers.Default) { runCatching { subjectPool(uiState, subjectId).size }.getOrDefault(0) }
    }.value
    val wrongHere = androidx.compose.runtime.produceState(0, subjectId, attempts, uiState.allQuizQuestions) {
        value = withContext(Dispatchers.Default) {
            runCatching { val w = wrongIds(attempts); subjectPool(uiState, subjectId).count { it.id in w } }.getOrDefault(0)
        }
    }.value
    Box(Modifier.fillMaxSize().testTag("quiz_setup_$subjectId")) {
        ScreenList(
            title = "تست ${meta.shortTitle}", subtitle = "${pool.fa()} سؤال تألیفی با پاسخ تشریحی",
            onBack = { nav.pop() }, tint = col, trailing = { IconBadge(subjectIcon(subjectId), col, 40.dp) },
        ) {
            if (pool == 0 && uiState.allQuizQuestions.isNotEmpty()) item(key = "empty") {
                EmptyState(Icons.Rounded.Quiz, "هنوز سؤالی برای این درس نیست", "به‌زودی تست‌های تألیفی اضافه می‌شود.", col)
            }
            item(key = "setup") {
                FancyCard(accent = col) {
                    Text("منبع سؤال‌ها", fontWeight = FontWeight.Bold)
                    WrapRow(Modifier.padding(vertical = 6.dp)) {
                        AppChip(selected = true, onClick = {}, color = col, label = { Text("تألیفی (${pool.fa()})") })
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("ترتیب", fontWeight = FontWeight.Bold)
                    WrapRow(Modifier.padding(vertical = 6.dp)) {
                        AppChip(selected = random, onClick = { random = true }, color = col, label = { Text("تصادفی") })
                        AppChip(selected = !random, onClick = { random = false }, color = col, label = { Text("به ترتیب بانک سؤال") })
                    }
                    Text("تعداد", fontWeight = FontWeight.Bold)
                    WrapRow(Modifier.padding(vertical = 6.dp)) {
                        listOf(10, 20, 50, 0).forEach { n ->
                            AppChip(selected = count == n, onClick = { count = n }, color = col, label = { Text(if (n == 0) "همه (${pool.fa()})" else n.fa()) })
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    val take = if (count == 0) pool else minOf(count, pool)
                    Button(
                        onClick = { nav.push(Route.Quiz(subjectId, count, ordered = !random)) },
                        enabled = pool > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = col, contentColor = readableOn(col)),
                        modifier = Modifier.fillMaxWidth().testTag("quiz_setup_start"),
                    ) { Icon(Icons.Rounded.PlayArrow, null); Spacer(Modifier.width(6.dp)); Text("شروع آزمون ${take.fa()} سؤالی") }
                    if (pool == 0 && uiState.allQuizQuestions.isNotEmpty()) Text("با این فیلترها سؤالی پیدا نشد.", color = red, style = MaterialTheme.typography.labelMedium)
                }
            }
            item(key = "wrong") {
                FancyCard(accent = red, onClick = if (wrongHere > 0) ({ nav.push(Route.Quiz(subjectId, 0, wrongOnly = true)) }) else null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ErrorOutline, null, tint = red)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text("سؤال‌های غلط من", fontWeight = FontWeight.Bold)
                            Text(
                                if (wrongHere > 0) "${wrongHere.fa()} سؤال که آخرین بار غلط زدی؛ هر کدام را درست بزنی از این فهرست خارج می‌شود." else "فعلاً سؤال غلطی در این درس نداری.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        if (wrongHere > 0) Pill(wrongHere.fa(), red)
                    }
                }
            }
            item(key = "note") {
                Text(
                    "پاسخ تشریحی هر سؤال بعد از انتخاب گزینه نشان داده می‌شود. نمره با احتساب یک‌سوم نمرهٔ منفی است.",
                    Modifier.padding(horizontal = 20.dp, vertical = 10.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun M28QuizRunScreen(
    subjectId: String?,
    count: Int,
    ordered: Boolean,
    wrongOnly: Boolean,
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    source: String? = null,
) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensurePracticeBankLoaded() }
    val attempts by viewModel.adaptiveExamAttempts.collectAsStateWithLifecycle()
    val past = M28PastQuiz.isPast(source)
    val seed = rememberSaveable(subjectId, count, ordered, wrongOnly, source) { Random.nextInt() }
    // The drawn ids are fixed for this run (rotation / a new attempt saved mid-run never reshuffles them).
    val savedIds = rememberSaveable(subjectId, count, ordered, wrongOnly, source, saver = listSaver<MutableList<String>, String>(save = { it.toList() }, restore = { it.toMutableList() })) { mutableListOf() }
    val pool by androidx.compose.runtime.produceState<List<QuizQuestionItem>?>(null, uiState.allQuizQuestions, source) {
        if (!past && uiState.allQuizQuestions.isEmpty()) return@produceState
        value = withContext(Dispatchers.Default) {
            runCatching {
                val all = if (past) M28PastQuiz.pool(source!!) else subjectPool(uiState, subjectId)
                if (savedIds.isNotEmpty()) {
                    val byId = all.associateBy { it.id }; savedIds.mapNotNull { byId[it] }
                } else {
                    var src = all
                    if (wrongOnly) { val w = wrongIds(attempts); src = src.filter { it.id in w } }
                    val rng = Random(seed)
                    val drawn = (if (ordered) src else src.shuffled(rng)).let { if (count > 0) it.take(count) else it }
                    savedIds.addAll(drawn.map { it.id }); drawn
                }
            }.getOrDefault(emptyList())
        }
    }
    val g = MaterialTheme.colorScheme.success
    val r = MaterialTheme.colorScheme.danger
    val tint = subjectId?.let { subjectTones(it).text } ?: MaterialTheme.colorScheme.primary
    val pastTitle = androidx.compose.runtime.produceState(if (past) "ادوار" else "", source) {
        if (past) value = withContext(Dispatchers.Default) { M28PastQuiz.title(source!!) }
    }.value
    val srcLabel = if (past) "ادوار" else "تألیفی"
    val title = when {
        past -> pastTitle
        wrongOnly -> "سؤال‌های غلط " + (subjectId?.let { SubjectCatalog.getSubjectById(it).shortTitle } ?: "من")
        subjectId == null -> "آزمون جامع"
        else -> SubjectCatalog.getSubjectById(subjectId).shortTitle
    }
    var index by rememberSaveable(subjectId, seed) { mutableIntStateOf(0) }
    val answers = rememberSaveable(subjectId, seed, saver = listSaver(
        save = { m -> m.entries.flatMap { listOf(it.key.toString(), it.value.toString()) } },
        restore = { l -> mutableStateMapOf<Int, Int>().apply { l.chunked(2).forEach { p -> if (p.size == 2) put(p[0].toInt(), p[1].toInt()) } } },
    )) { mutableStateMapOf<Int, Int>() } // index -> chosen (-1 = skipped)
    val times = remember(subjectId, seed) { mutableStateMapOf<String, Int>() }
    var startMs by remember(index) { mutableStateOf(SystemClock.elapsedRealtime()) }
    var finished by rememberSaveable(subjectId, seed) { mutableStateOf(false) }

    val qs = pool
    if (qs == null) {
        Box(Modifier.fillMaxSize().testTag("quiz_run_loading")) {
            ScreenList(title = title, subtitle = "در حال آماده کردن سؤال‌ها…", onBack = { nav.pop() }, tint = tint, header = {
                Spacer(Modifier.height(10.dp)); SmoothBar(0f, color = tint)
            }) {}
        }
        return
    }
    if (qs.isEmpty()) {
        ScreenList(title = title, subtitle = "", onBack = { nav.pop() }, tint = tint) {
            item(key = "empty") {
                if (wrongOnly) EmptyState(Icons.Rounded.CheckCircle, "سؤال غلطی برای مرور نمانده. آفرین!", "هر سؤالی را که درست بزنی از این فهرست خارج می‌شود.", g)
                else EmptyState(Icons.Rounded.Quiz, "سؤالی برای این بخش نیست", "فیلترها را عوض کن یا درس دیگری را امتحان کن.", tint)
            }
        }
        return
    }
    val denom = qs.size.coerceAtLeast(1)
    fun correctCount() = qs.indices.count { answers[it] == qs[it].correctOptionIndex }
    fun wrongCount() = qs.indices.count { answers[it] != null && answers[it] != -1 && answers[it] != qs[it].correctOptionIndex }

    if (finished) {
        val correct = correctCount()
        val wrong = wrongCount()
        val percent = (3f * correct - wrong) / (3f * denom) * 100f
        val ringCol = when { percent >= 70 -> g; percent >= 40 -> MaterialTheme.colorScheme.primary; else -> r }
        Box(Modifier.fillMaxSize().testTag("quiz_result")) {
            ScreenList(
                title = "نتیجه $title", subtitle = "درصد با احتساب یک‌سوم نمره منفی", onBack = { nav.pop() }, tint = tint,
                header = {
                    Spacer(Modifier.height(12.dp))
                    WrapRow(spacing = 16.dp) {
                        ProgressRing(percent.coerceAtLeast(0f) / 100f, color = ringCol) {
                            Text("${percent.toInt().fa()}٪", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge, color = ringCol)
                        }
                        TrophyArt(84.dp)
                        Column {
                            Text("درست: ${correct.fa()}", color = g, fontWeight = FontWeight.Bold)
                            Text("غلط: ${wrong.fa()}", color = r, fontWeight = FontWeight.Bold)
                            Text("نزده: ${(qs.size - correct - wrong).fa()}")
                        }
                    }
                },
            ) {
                item(key = "actions") {
                    WrapRow(Modifier.padding(16.dp), spacing = 10.dp) {
                        Button(onClick = { nav.pop() }) { Text("بازگشت") }
                        if (wrong > 0 && !past) OutlinedButton(onClick = { nav.pop(); nav.push(Route.Quiz(subjectId, 0, wrongOnly = true)) }) {
                            Icon(Icons.Rounded.Replay, null); Spacer(Modifier.width(6.dp)); Text("مرور غلط‌ها")
                        }
                    }
                }
                item(key = "review_t") { SectionTitle("مرور پاسخ‌ها") }
                qs.forEachIndexed { i, q ->
                    item(key = "rv_${q.id}_$i", contentType = "review") {
                        val a = answers[i]
                        FancyCard(accent = if (a == null || a == -1) Color.Gray else if (a == q.correctOptionIndex) g else r) {
                            Row(verticalAlignment = Alignment.Top) {
                                Text("${(i + 1).fa()}.", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(4.dp))
                                com.example.ui.quiz.BookletQuestionText(stemOf(q), MaterialTheme.typography.bodyLarge, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), fontWeight = FontWeight.Bold, labelColor = tint) { s, m ->
                                    if ('\\' in s) com.example.ui.quiz.BookletPlainText(s, MaterialTheme.typography.bodyLarge, MaterialTheme.colorScheme.onSurface, m, FontWeight.Bold) else Text(s.fa(), m, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("پاسخ درست: ${com.example.data.exam.SourceText.strip(q.options[q.correctOptionIndex]).fa()}", color = g, fontWeight = FontWeight.Bold)
                            if (a != null && a != -1 && a != q.correctOptionIndex && a in q.options.indices) Text("پاسخ تو: ${com.example.data.exam.SourceText.strip(q.options[a]).fa()}", color = r)
                            explainOf(q)?.let { Bullet(it.fa()) }
                        }
                    }
                }
            }
        }
        return
    }

    if (index !in qs.indices) index = index.coerceIn(0, qs.size - 1)
    val q = qs[index]
    val chosen = answers[index]
    val finish = finish@{
        if (finished) return@finish
        val real = HashMap<String, Int>()
        qs.forEachIndexed { i, qq -> answers[i]?.takeIf { it >= 0 }?.let { real[qq.id] = it } }
        viewModel.submitExamAttempt(
            buildQuizExamAttempt(questions = qs, answeredOptions = real, subjectId = subjectId ?: "mixed", title = if (past) title else "آزمون کوتاه $title", questionTimesSeconds = times.toMap())
        )
        finished = true
    }
    Box(Modifier.fillMaxSize().testTag("quiz_run")) {
        ScreenList(
            title = title,
            subtitle = "سؤال ${(index + 1).fa()} از ${qs.size.fa()} • $srcLabel",
            onBack = { nav.pop() },
            tint = tint,
            header = {
                Spacer(Modifier.height(10.dp))
                SmoothBar((index + 1f) / qs.size, color = tint)
            },
        ) {
            item(key = "q_$index", contentType = "question") {
                M28QuestionBlock(q, past, chosen, tint, g, r) { oi ->
                    times[q.id] = ((SystemClock.elapsedRealtime() - startMs) / 1000L).toInt().coerceIn(1, 600)
                    answers[index] = oi
                }
            }
            item(key = "fb") {
                AnimatedVisibility(chosen != null && chosen != -1, enter = com.example.ui.m28.Motion.expandEnter(), exit = com.example.ui.m28.Motion.collapseExit()) {
                    val ok = chosen == q.correctOptionIndex
                    val col = if (ok) g else r
                    FancyCard(accent = col) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel, null, tint = col, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (ok) "آفرین! درست بود." else "نادرست — پاسخ درست سبز شده.", fontWeight = FontWeight.Black, color = col)
                        }
                        explainOf(q)?.let { Bullet(it.fa(), col) }
                    }
                }
            }
            item(key = "nav") {
                WrapRow(Modifier.padding(16.dp), spacing = 10.dp) {
                    if (index > 0) OutlinedButton(onClick = { index-- }) { Text("قبلی") }
                    if (chosen == null) OutlinedButton(onClick = { answers[index] = -1; if (index < qs.size - 1) index++ else finish() }, modifier = Modifier.testTag("quiz_skip")) { Text("رد کردن (بدون نمره منفی)") }
                    Button(onClick = { if (index < qs.size - 1) index++ else finish() }, enabled = chosen != null, modifier = Modifier.testTag("quiz_next")) {
                        Text(if (index < qs.size - 1) "سؤال بعد" else "پایان و نمره")
                    }
                    if (index < qs.size - 1 && answers.isNotEmpty()) TextButton(onClick = finish) { Text("پایان زودتر") }
                }
            }
        }
    }
}

/**
 * v78.2: کارت سؤال + گزینه‌های آزمونک «معلم ۲۸» به چیدمان دفترچهٔ کنکور (صورت سؤال: موردها در سطر خود و بیت‌ها
 * دو مصراع کنار هم؛ گزینه‌ها: یک سطر / دو‌در‌دو / زیر هم). جدا شده تا تست تصویری همین را بکشد.
 */
@Composable
internal fun M28QuestionBlock(q: QuizQuestionItem, past: Boolean, chosen: Int?, tint: Color, g: Color, r: Color, onPick: (Int) -> Unit) {
    Column {
        FancyCard(accent = tint, modifier = Modifier.testTag("quiz_question_card")) {
            val stemStyle = MaterialTheme.typography.titleMedium.let { it.copy(lineHeight = it.lineHeight * 1.2f) }
            val ink = MaterialTheme.colorScheme.onSurface
            com.example.ui.quiz.BookletQuestionText(stemOf(q), stemStyle, ink, labelColor = tint) { s, m ->
                // v78.2: LaTeX (\( … \)) through the app math engine instead of raw text
                if ('\\' in s) com.example.ui.quiz.BookletPlainText(s, stemStyle, ink, m) else Text(s.fa(), m, style = stemStyle)
            }
            if (past) com.example.ui.exam.ExamQuestionFigure(q.id)
        }
        com.example.ui.quiz.BookletOptions(q.options, Modifier.padding(horizontal = 16.dp, vertical = 5.dp), style = MaterialTheme.typography.bodyLarge, overhead = 70.dp, compactOverhead = 52.dp, gap = 8.dp, rowGap = 10.dp) { oi, cell, compact ->
            M28OptionRow(oi, q.options[oi], chosen, q.correctOptionIndex, g, r, tint, cell, compact) { onPick(oi) }
        }
    }
}

private fun stemOf(q: QuizQuestionItem): String =
    runCatching { com.example.data.exam.QuestionDisplayText.forQuestion(q.id, q.questionText).text }.getOrDefault(q.questionText)

private fun explainOf(q: QuizQuestionItem): String? =
    listOf(q.zeroLevelSolution, q.shortcutTechnique).filter { it.isNotBlank() }.joinToString("\n").takeIf { it.isNotBlank() }

/** Moalem28 OptionRow: number square in the subject colour; after the pick the right one turns green ✓, the wrong red ✗ (colour fade only). */
@Composable
private fun M28OptionRow(oi: Int, text: String, sel: Int?, answer: Int, g: Color, r: Color, tint: Color, cell: Modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp).fillMaxWidth(), compact: Boolean = false, onPick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val revealed = sel != null && sel != -1
    val isRight = revealed && oi == answer
    val isWrong = revealed && oi == sel && oi != answer
    val bg by animateColorAsState(
        when { isRight -> g.copy(alpha = if (cs.isDark) 0.28f else 0.18f); isWrong -> r.copy(alpha = if (cs.isDark) 0.28f else 0.16f); else -> cs.surfaceContainerLow },
        tween(300), label = "obg",
    )
    val bd by animateColorAsState(when { isRight -> g; isWrong -> r; else -> cs.outline.copy(alpha = 0.45f) }, tween(300), label = "obd")
    val badge = when { isRight -> g; isWrong -> r; else -> tint }
    Row(
        cell
            .clip(RoundedCornerShape(14.dp))
            .background(bg).border(if (isRight || isWrong) 2.dp else 1.dp, bd, RoundedCornerShape(14.dp))
            .clickable(enabled = !revealed, role = androidx.compose.ui.semantics.Role.RadioButton, onClick = onPick)
            .padding(horizontal = if (compact) 6.dp else 12.dp, vertical = 12.dp)
            .testTag("quiz_option_$oi"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(if (compact) 24.dp else 30.dp).clip(CircleShape).background(badge.copy(alpha = if (isRight || isWrong) 1f else 0.14f)), contentAlignment = Alignment.Center) {
            when {
                isRight -> Icon(Icons.Rounded.CheckCircle, null, tint = Color.White, modifier = Modifier.size(20.dp))
                isWrong -> Icon(Icons.Rounded.Cancel, null, tint = Color.White, modifier = Modifier.size(20.dp))
                else -> Text((oi + 1).fa(), fontWeight = FontWeight.Bold, color = badge)
            }
        }
        Spacer(Modifier.width(if (compact) 5.dp else 10.dp))
        com.example.ui.quiz.BookletOptionText(com.example.data.exam.SourceText.strip(text), MaterialTheme.typography.bodyLarge, Color.Unspecified, Modifier.weight(1f)) { s, m ->
            if ('\\' in s) com.example.ui.quiz.BookletPlainText(s, MaterialTheme.typography.bodyLarge, Color.Unspecified, m) else Text(s.fa(), m)
        }
    }
}

/*
 * v74 flashcards = literal port of Moalem28 StudyScreens.FlashScreen: ScreenList «فلش‌کارت» / subject, one card
 * ~half the screen high (front = subject gradient + headlineSmall, back = tinted surface + titleMedium), tap flips it,
 * «n از m — برای دیدن پاسخ روی کارت بزن», «قبلی / بعدی». Deck = MyAppCfu's Leitner deck (boxes < 5, 20 cards).
 * Kept from MyAppCfu (no Moalem28 counterpart): after the flip two chips «بلد بودم / بلد نبودم» record the Leitner
 * answer and move on. Smoothness: card change is a fade, the flip a single 300 ms tween (no spring).
 */
@Composable
internal fun M28FlashcardScreen(subjectId: String?, viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensurePracticeBankLoaded() }
    val deck = remember(subjectId, uiState.allFlashcards) {
        val pool = if (subjectId != null && FlashcardAndQuizBank.isGlobalFlashcards(uiState.allFlashcards)) FlashcardAndQuizBank.flashcardsBySubject[subjectId].orEmpty()
        else if (subjectId == null) uiState.allFlashcards
        else uiState.allFlashcards.filter { SubjectCatalog.getSubjectById(it.subjectId).id == subjectId || it.subjectId == subjectId }
        pool.filter { (uiState.flashcardProgressMap[it.id]?.leitnerBox ?: 1) < 5 }
            .sortedBy { uiState.flashcardProgressMap[it.id]?.leitnerBox ?: 1 }
            .take(20)
    }
    var index by rememberSaveable(subjectId) { mutableIntStateOf(0) }
    val cs = MaterialTheme.colorScheme
    val col = subjectId?.let { subjectTones(it).text } ?: cs.primary
    val sub = subjectId?.let { SubjectCatalog.getSubjectById(it).shortTitle } ?: "همهٔ دروس"
    Box(Modifier.fillMaxSize().testTag("flashcard_screen")) {
        ScreenList(title = "فلش‌کارت", subtitle = sub, onBack = { nav.pop() }, tint = col) {
            if (uiState.allFlashcards.isEmpty()) {
                item(key = "loading") { Text("در حال آماده کردن فلش‌کارت‌ها…", Modifier.fillMaxWidth().padding(20.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = cs.onSurfaceVariant) }
                return@ScreenList
            }
            if (deck.isEmpty()) {
                item(key = "empty") { EmptyState(Icons.Rounded.Quiz, "برای این درس کارتی نیست", "کارت‌هایی که در جعبهٔ آخر لایتنر هستند دیگر نمایش داده نمی‌شوند.", col) }
                return@ScreenList
            }
            val i = index % deck.size
            item(key = "card") {
                androidx.compose.animation.AnimatedContent(
                    targetState = i, label = "card",
                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(110)) },
                ) { ci ->
                    val card = deck[ci]
                    var flipped by rememberSaveable(card.id) { mutableStateOf(false) }
                    val rot by androidx.compose.animation.core.animateFloatAsState(if (flipped) 180f else 0f, tween(300), label = "flip")
                    val frontBg = androidx.compose.ui.graphics.Brush.linearGradient(listOf(col, androidx.compose.ui.graphics.lerp(col, Color.Black, 0.25f)))
                    val backBg = androidx.compose.ui.graphics.Brush.linearGradient(listOf(androidx.compose.ui.graphics.lerp(cs.surface, col, if (cs.isDark) 0.30f else 0.14f), cs.surfaceContainerLow))
                    val showBack = rot > 90f
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.padding(20.dp).fillMaxWidth().widthIn(max = 520.dp)
                                .height((androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.5f).dp.coerceIn(200.dp, 380.dp))
                                .graphicsLayer { rotationY = rot; cameraDistance = 14f * density }
                                .clip(RoundedCornerShape(28.dp))
                                .background(if (!showBack) frontBg else backBg)
                                .border(2.dp, col.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
                                .clickable { flipped = !flipped }
                                .testTag("flashcard_face"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(24.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    if (!showBack) card.frontQuestion.fa() else card.backAnswer.fa(),
                                    modifier = Modifier.fillMaxWidth().graphicsLayer { rotationY = if (showBack) 180f else 0f },
                                    color = if (!showBack) readableOn(col) else cs.onSurface, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    style = if (!showBack) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        if (flipped) WrapRow(Modifier.padding(horizontal = 16.dp), spacing = 8.dp) {
                            AppChip(selected = false, onClick = { viewModel.answerFlashcard(card, true); index = (index + 1) % deck.size }, color = MaterialTheme.colorScheme.success, label = { Text("بلد بودم") })
                            AppChip(selected = false, onClick = { viewModel.answerFlashcard(card, false); index = (index + 1) % deck.size }, color = MaterialTheme.colorScheme.danger, label = { Text("بلد نبودم") })
                        }
                    }
                }
            }
            item(key = "nav") {
                Column {
                    Text("${(i + 1).fa()} از ${deck.size.fa()} — برای دیدن پاسخ روی کارت بزن", Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { index = (index - 1 + deck.size) % deck.size }, modifier = Modifier.weight(1f)) { Text("قبلی", maxLines = 1) }
                        Button(onClick = { index = (index + 1) % deck.size }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = col, contentColor = readableOn(col))) { Text("بعدی", maxLines = 1) }
                    }
                }
            }
        }
    }
}

/*
 * v74 «انتخاب درس» (flashcards / quiz): Moalem28 has no picker screen — it reaches a subject's flashcards / quiz from
 * the subject tiles. So the picker is drawn exactly like Moalem28's «تست هر درس» grid: ScreenList + a «همه دروس»
 * FancyCard + SubjectTile grid (250 dp cells, subject identity colours, count line).
 */
@Composable
internal fun M28PickSubjectScreen(forQuiz: Boolean, uiState: KonkoorUiState, nav: CalmNavigator, viewModel: KonkoorViewModel?) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel?.ensurePracticeBankLoaded() }
    val subjects = remember(uiState.subjects) { uiState.subjects.filter { it.id != "farhangian" } }
    val sizes = androidx.compose.runtime.produceState(emptyMap<String, Int>(), uiState.allQuizQuestions, uiState.allFlashcards, forQuiz) {
        value = withContext(Dispatchers.Default) {
            runCatching {
                if (forQuiz) {
                    if (FlashcardAndQuizBank.isGlobalQuizzes(uiState.allQuizQuestions)) FlashcardAndQuizBank.quizQuestionsBySubject.mapValues { it.value.size }
                    else uiState.allQuizQuestions.groupingBy { SubjectCatalog.getSubjectById(it.subjectId).id }.eachCount()
                } else {
                    if (FlashcardAndQuizBank.isGlobalFlashcards(uiState.allFlashcards)) FlashcardAndQuizBank.flashcardsBySubject.mapValues { it.value.size }
                    else uiState.allFlashcards.groupingBy { SubjectCatalog.getSubjectById(it.subjectId).id }.eachCount()
                }
            }.getOrDefault(emptyMap())
        }
    }.value
    val shown = remember(subjects, sizes) { if (sizes.isEmpty()) subjects else subjects.filter { (sizes[it.id] ?: 0) > 0 } }
    val cs = MaterialTheme.colorScheme
    val loading = if (forQuiz) uiState.allQuizQuestions.isEmpty() else uiState.allFlashcards.isEmpty()
    Box(Modifier.fillMaxSize().testTag("pick_subject_screen")) {
        ScreenList(
            title = if (forQuiz) "تست هر درس" else "فلش‌کارت",
            subtitle = if (loading) "در حال آماده کردن…" else if (forQuiz) "درس را انتخاب کن" else "کارت‌های مرور هر درس (جعبهٔ لایتنر)",
            onBack = { nav.pop() },
        ) {
            item(key = "mixed") {
                FancyCard(onClick = { nav.push(if (forQuiz) Route.Quiz(null) else Route.Flashcards(null)) }, accent = cs.tertiary) {
                    Text("همهٔ دروس با هم (ترکیبی)", fontWeight = FontWeight.Bold)
                    Text(if (forQuiz) "۱۰ سؤال تصادفی از کل دروس" else "۲۰ کارت ترکیبی از کل دروس", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
            }
            item(key = "sec") { SectionTitle(if (forQuiz) "تست هر درس" else "فلش‌کارت هر درس") }
            adaptiveGridItems(
                shown.size, minCell = 250.dp, keyPrefix = "pk",
                hPad = if (com.example.ui.m28.Compact.on) 6.dp else 16.dp, vPad = if (com.example.ui.m28.Compact.on) 2.dp else 4.dp,
                spacing = if (com.example.ui.m28.Compact.on) 4.dp else 10.dp, maxColumns = 3,
            ) { i ->
                val s = shown[i]
                val n = sizes[s.id] ?: 0
                com.example.ui.m28.M28SubjectTile(
                    id = s.id, title = s.title,
                    line = if (n > 0) (if (forQuiz) "${n.fa()} سؤال" else "${n.fa()} کارت") else "",
                    progress = null,
                    badge = subjectGroupOf(s.id).shortLabel,
                    modifier = Modifier.testTag("pick_subject_${s.id}"),
                ) { nav.push(if (forQuiz) Route.QuizSetup(s.id) else Route.Flashcards(s.id)) }
            }
        }
    }
}

/*
 * v74 «مرور امروز» (smart review): no Moalem28 counterpart, drawn with Moalem28's parts: ScreenList header
 * «مرور امروز» + count, EmptyState, one FancyCard per due item (subject colour accent, SubjectEmblem, title,
 * «یادم بود / یادم نبود» Button + OutlinedButton, «دوباره خواندن درس»). Lazy items keyed by item id.
 */
@Composable
internal fun M28ReviewScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val queue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val lessonById = remember(uiState.allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)) FlashcardAndQuizBank.lessonsById else uiState.allLessons.associateBy { it.id }
    }
    val cs = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().testTag("review_screen")) {
        ScreenList(title = "مرور امروز", subtitle = if (queue.isEmpty()) "جعبهٔ لایتنر" else "${queue.size.fa()} مورد سررسیده", onBack = { nav.pop() }) {
            if (queue.isEmpty()) item(key = "empty") {
                EmptyState(Icons.Rounded.CheckCircle, "برای امروز مروری نمانده", "فردا دوباره سر بزن.", cs.success)
            }
            queue.forEach { card ->
                item(key = "rv_${card.itemId}", contentType = "review") {
                    val lesson = lessonById[card.topicId]
                    val subject = SubjectCatalog.getSubjectById(card.subjectId)
                    val col = subjectTones(subject.id).text
                    FancyCard(accent = col) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            com.example.ui.m28.SubjectEmblem(subject.id, 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text((lesson?.title ?: subject.shortTitle).fa(), fontWeight = FontWeight.Bold, maxLines = 4)
                                Text("یادت هست این درس دربارهٔ چه بود؟", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { viewModel.recordReviewAttempt(card, true) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = col, contentColor = readableOn(col))) { Text("یادم بود") }
                            OutlinedButton(onClick = { viewModel.recordReviewAttempt(card, false) }, modifier = Modifier.weight(1f)) { Text("یادم نبود") }
                        }
                        if (lesson != null) TextButton(onClick = { nav.openLesson(lesson.id) }) { Text("دوباره خواندن درس") }
                    }
                }
            }
        }
    }
}
