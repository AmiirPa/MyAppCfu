package ir.konkur.planner.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.planner.data.*
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK

@Composable
fun LogSheet(vm: MainViewModel, b: BlockEntity, onDone: () -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDone, sheetState = state, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        LogPanel(vm, b, Modifier.padding(horizontal = 18.dp).padding(bottom = 24.dp), onDone)
    }
}

@Composable
fun LogScreen(vm: MainViewModel, id: Long, onBack: () -> Unit) {
    val b by vm.block(id).collectAsStateWithLifecycle(null)
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("ثبت جلسه", onBack = onBack)
        val bb = b
        if (bb == null) EmptyState(Icons.Filled.SearchOff, "این جلسه پیدا نشد", "ممکن است برنامه دوباره چیده شده باشد.")
        else Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) { LogPanel(vm, bb, Modifier, onBack) }
    }
}

@Composable
fun LogPanel(vm: MainViewModel, b: BlockEntity, modifier: Modifier, onDone: () -> Unit) {
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    val k = LocalK.current
    val ps = remember(b.id) { vm.portions(b) }
    val hasTests = ps.any { it.kind.isTest }
    val hasReading = ps.any { !it.kind.isTest }
    val pages = vm.repo.readingPages(ps)
    val plannedTests = vm.repo.plannedTests(ps)
    var mode by remember { mutableStateOf(app?.logMode ?: "quick") }
    // v9 row 43: an open «ثبت مشکوک» mark → ask for the real minutes first
    val ctx = androidx.compose.ui.platform.LocalContext.current
    if (remember(b.id, SuspectStore.version) { SuspectStore.open(ctx, b.id) } != null) { SuspectPanel(vm, b, modifier, onDone); return }
    Column(modifier) {
        Text(blockName(vm, b), style = MaterialTheme.typography.headlineSmall)
        Text(logHeaderLine("${Fa.range(b.start, b.end)}، ${Fa.duration(b.minutes)}", pages, plannedTests),
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        // integration (MyAppCfu): the host lesson this session is about (bridge a)
        HostLessonButton(ps, Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(12.dp))
        Segmented(listOf("quick", "detailed"), mode, { if (it == "quick") "سریع" else "با جزئیات" },
            { if (it == "quick") Icons.Filled.Bolt else Icons.Filled.Tune }) {
            mode = it; vm.updateApp { a -> a.copy(logMode = it) }
        }
        Spacer(Modifier.height(16.dp))
        AnimatedContent(mode, label = "mode") { m ->
            if (m == "quick") QuickLog(vm, b, hasReading, hasTests, onDone) else DetailedLog(vm, b, hasReading, hasTests, pages, plannedTests, app?.numberInput ?: "keypad", onDone)
        }
    }
}

@Composable
private fun QuickLog(vm: MainViewModel, b: BlockEntity, hasReading: Boolean, hasTests: Boolean, onDone: () -> Unit) {
    val k = LocalK.current
    var tests by remember { mutableStateOf(if (b.testStatus == TestStatus.NOT) TestStatus.NOT else TestStatus.DONE) }
    var partial by remember { mutableStateOf(false) }
    fun save(read: String?, pct: Int? = null) {
        vm.log(b.id, LogInput(read, readPct = pct, test = if (hasTests) (if (read == ReadStatus.NONE && !hasReading) TestStatus.NOT else tests) else null, mode = "quick"))
        onDone()
    }
    Column {
        Text("یک لمس، ثبت و برگرد سر درس.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        if (hasTests && hasReading) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigActionButton("تست زدم", k.tested, Icons.Filled.Quiz, Modifier.weight(1f), tests == TestStatus.DONE) { tests = TestStatus.DONE }
                BigActionButton("تست نزدم", k.untested, Icons.Filled.Block, Modifier.weight(1f), tests == TestStatus.NOT) { tests = TestStatus.NOT }
            }
            Spacer(Modifier.height(10.dp))
        }
        if (hasReading || !hasTests) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigActionButton("کامل خواندم", k.success, Icons.Filled.TaskAlt, Modifier.weight(1f)) { save(ReadStatus.FULL) }
                BigActionButton("ناقص خواندم", k.warning, Icons.Filled.Contrast, Modifier.weight(1f), partial) { partial = !partial }
                BigActionButton("نخواندم", k.danger, Icons.Filled.Close, Modifier.weight(1f)) { save(ReadStatus.NONE) }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigActionButton("تست زدم", k.tested, Icons.Filled.Quiz, Modifier.weight(1f)) { tests = TestStatus.DONE; save(null) }
                BigActionButton("تست نزدم", k.untested, Icons.Filled.Block, Modifier.weight(1f)) {
                    vm.log(b.id, LogInput(null, test = TestStatus.NOT, mode = "quick")); onDone()
                }
            }
        }
        AnimatedVisibility(partial) {
            Column(Modifier.padding(top = 12.dp)) {
                Text("چقدرش را خواندی؟", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(25, 50, 75).forEach { p ->
                        FilledTonalButton({ save(ReadStatus.PARTIAL, p) }, Modifier.weight(1f).height(52.dp)) { AutoText("${ir.konkur.planner.ui.components.Pct.ofInt(p)}", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
        Text("برای ثبت تعداد صفحه و تعداد تست‌ها (درست/غلط/نزده) حالت «با جزئیات» را بزن.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 14.dp))
    }
}

@Composable
private fun DetailedLog(vm: MainViewModel, b: BlockEntity, hasReading: Boolean, hasTests: Boolean, pages: Int, plannedTests: Int, numberInput: String, onDone: () -> Unit) {
    val k = LocalK.current
    var read by remember { mutableStateOf(b.readStatus ?: if (hasReading) ReadStatus.FULL else null) }
    var byPages by remember { mutableStateOf(pages > 0) }
    var partialVal by remember { mutableStateOf<Int?>(b.pagesRead ?: if (b.readStatus == ReadStatus.PARTIAL) b.donePct else null) }
    var test by remember { mutableStateOf(b.testStatus ?: if (hasTests) TestStatus.DONE else null) }
    var correct by remember { mutableStateOf(b.testsCorrect) }
    var wrong by remember { mutableStateOf(b.testsWrong) }
    var blank by remember { mutableStateOf(b.testsBlank) }
    var note by remember { mutableStateOf(b.note ?: "") }
    var keypad by remember { mutableStateOf(numberInput == "keypad") }
    var active by remember { mutableStateOf<String?>(null) }
    fun setActive(v: Int?) { when (active) { "partial" -> partialVal = v; "c" -> correct = v; "w" -> wrong = v; "b" -> blank = v } }
    fun cur(): Int? = when (active) { "partial" -> partialVal; "c" -> correct; "w" -> wrong; "b" -> blank; else -> null }
    // v58.1: a session with tests of several lessons logs درست / غلط / نزده per lesson (weak lessons get a bigger share)
    val topics = remember(b.id) { vm.repo.testTopics(b) }
    val multi = hasTests && topics.size > 1
    var perTopic by remember(b.id) { mutableStateOf(multi) }
    val topicVals = remember(b.id) { mutableStateMapOf<String, TopicInput>() }
    LaunchedEffect(b.id) {
        if (multi) vm.repo.topicResultsOf(b.id).forEach { r -> topicVals[r.topicKey] = TopicInput(r.correct.toString(), r.wrong.toString(), r.blank.toString()) }
    }
    val topicAnswers: List<TopicAnswer> = if (multi && perTopic) topics.mapNotNull { t ->
        topicVals[t.key]?.let { v -> TopicAnswer(t.key, v.c.asCount(), v.w.asCount(), v.b.asCount()) }?.takeIf { it.correct + it.wrong + it.blank > 0 }
    } else emptyList()

    Column {
        if (hasReading) {
            Text("مطالعه", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BigActionButton("کامل خواندم", k.success, Icons.Filled.TaskAlt, Modifier.weight(1f), read == ReadStatus.FULL) { read = ReadStatus.FULL }
                BigActionButton("ناقص خواندم", k.warning, Icons.Filled.Contrast, Modifier.weight(1f), read == ReadStatus.PARTIAL) { read = ReadStatus.PARTIAL; active = "partial" }
                BigActionButton("نخواندم", k.danger, Icons.Filled.Close, Modifier.weight(1f), read == ReadStatus.NONE) { read = ReadStatus.NONE }
            }
            AnimatedVisibility(read == ReadStatus.PARTIAL) {
                Column(Modifier.padding(top = 10.dp)) {
                    if (pages > 0) Segmented(listOf(true, false), byPages, { if (it) "تعداد صفحه" else "درصد" }) { byPages = it; partialVal = null }
                    Spacer(Modifier.height(8.dp))
                    NumberField(if (byPages) "چند صفحه از ${Fa.digits(pages)}؟" else "چند درصد؟", partialVal, keypad, active == "partial", k.warning,
                        Modifier.fillMaxWidth(), { active = "partial" }) { partialVal = it }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        if (hasTests) {
            Text("تست" + if (plannedTests > 0) " (برنامه: ${Fa.digits(plannedTests)} تست)" else "", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BigActionButton("تست زدم", k.tested, Icons.Filled.Quiz, Modifier.weight(1f), test == TestStatus.DONE) { test = TestStatus.DONE }
                BigActionButton("تست نزدم", k.untested, Icons.Filled.Block, Modifier.weight(1f), test == TestStatus.NOT) { test = TestStatus.NOT }
            }
            AnimatedVisibility(test == TestStatus.DONE) {
                Column(Modifier.padding(top = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("تعداد تست‌ها (اختیاری)", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        TextButton({ keypad = !keypad; vm.updateApp { it.copy(numberInput = if (keypad) "keypad" else "keyboard") } }) {
                            Icon(if (keypad) Icons.Filled.Keyboard else Icons.Filled.Dialpad, null); Spacer(Modifier.width(4.dp))
                            Text(if (keypad) "کیبورد گوشی" else "کیبورد داخلی")
                        }
                    }
                    if (multi) {
                        V14ChipRow(listOf(true, false), perTopic, { if (it) "هر درس جدا" else "یک عدد برای کل جلسه" }) { perTopic = it; active = null }
                        Spacer(Modifier.height(6.dp))
                    }
                    if (multi && perTopic) {
                        TopicAnswersEditor(topics, topicVals)
                    } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberField("درست", correct, keypad, active == "c", k.success, Modifier.weight(1f), { active = "c" }) { correct = it }
                        NumberField("غلط", wrong, keypad, active == "w", k.danger, Modifier.weight(1f), { active = "w" }) { wrong = it }
                        NumberField("نزده", blank, keypad, active == "b", MaterialTheme.colorScheme.outline, Modifier.weight(1f), { active = "b" }) { blank = it }
                    }
                    val sc = if (multi && perTopic) topicAnswers.sumOf { it.correct } else (correct ?: 0)
                    val sw = if (multi && perTopic) topicAnswers.sumOf { it.wrong } else (wrong ?: 0)
                    val sb = if (multi && perTopic) topicAnswers.sumOf { it.blank } else (blank ?: 0)
                    val t = sc + sw + sb
                    if (t > 0) {
                        val net = (sc - sw / 3.0) / t
                        Text("مجموع ${Fa.digits(t)} تست · درصد با نمره‌ی منفی: ${ir.konkur.planner.ui.components.Pct.ofInt(Math.round(net * 100).toInt())}" +
                                if (sw + sb > 0) " · زمان تحلیل غلط و نزده‌ها خودکار در برنامه گذاشته می‌شود" else "",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        }
        AnimatedVisibility(keypad && active != null && (read == ReadStatus.PARTIAL || test == TestStatus.DONE)) {
            Column(Modifier.padding(top = 12.dp)) {
                NumericKeypad({ d -> setActive(keypadAppend(cur(), d, if (active == "partial" && !byPages) 100 else 999)) },
                    { setActive(keypadBack(cur())) }) {
                    active = when (active) { "c" -> "w"; "w" -> "b"; else -> null }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(note, { note = it }, Modifier.fillMaxWidth(), label = { AutoText("یادداشت (اختیاری)") }, shape = RoundedCornerShape(16.dp))
        Spacer(Modifier.height(14.dp))
        GradientButton("ثبت", Modifier.fillMaxWidth(), Icons.Filled.Check) {
            val pagesRead = if (read == ReadStatus.PARTIAL && byPages && pages > 0) partialVal?.coerceAtMost(pages) else null
            val pct = if (read == ReadStatus.PARTIAL && (!byPages || pages == 0)) partialVal?.coerceIn(1, 99) else null
            val byTopic = test == TestStatus.DONE && multi && perTopic && topicAnswers.isNotEmpty()
            val tc = if (byTopic) topicAnswers.sumOf { it.correct } else correct
            val tw = if (byTopic) topicAnswers.sumOf { it.wrong } else wrong
            val tb = if (byTopic) topicAnswers.sumOf { it.blank } else blank
            vm.log(b.id, LogInput(read, pct, pagesRead, test, if (test == TestStatus.DONE) tc else null,
                if (test == TestStatus.DONE) tw else null, if (test == TestStatus.DONE) tb else null, note.ifBlank { null }, "detailed",
                topics = if (byTopic) topicAnswers else null))
            onDone()
        }
    }
}


/** v8b (audit LogScreen.kt:56): `a + if (p) x else "" + if (t) y else ""` hid the test count whenever pages were shown */
internal fun logHeaderLine(head: String, pages: Int, tests: Int): String =
    head + (if (pages > 0) " · ${Fa.digits(pages)} صفحه" else "") + (if (tests > 0) " · ${Fa.digits(tests)} تست" else "")

/** v58.1: what the student typed for one topic (kept as text so a field can be empty) */
internal data class TopicInput(val c: String = "", val w: String = "", val b: String = "")

internal fun String.asCount(): Int = Fa.toLatinDigits(this).filter { it.isDigit() }.take(4).toIntOrNull() ?: 0

/** v58.1: درست / غلط / نزده for each lesson of the session — one quiet card per lesson (hairline border, radius 12) */
@Composable
private fun TopicAnswersEditor(topics: List<ir.konkur.engine.TopicScores.Topic>, vals: MutableMap<String, TopicInput>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("برای هر درس جدا بنویس؛ درسی که کم درست داشته، در برنامه سهم بیشتری می‌گیرد (در همان وقتی که داری).",
            style = MaterialTheme.typography.bodySmall, color = v14Text2())
        topics.forEach { t ->
            val v = vals[t.key] ?: TopicInput()
            V14Card(Modifier.fillMaxWidth(), padding = 12.dp) {
                Text(t.title + if (t.tests > 0) " · ${Fa.digits(t.tests)} تست" else "", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    V14Input("درست", v.c, { vals[t.key] = v.copy(c = it.digitsOnly()) }, Modifier.weight(1f), number = true)
                    V14Input("غلط", v.w, { vals[t.key] = v.copy(w = it.digitsOnly()) }, Modifier.weight(1f), number = true)
                    V14Input("نزده", v.b, { vals[t.key] = v.copy(b = it.digitsOnly()) }, Modifier.weight(1f), number = true)
                }
            }
        }
    }
}

private fun String.digitsOnly(): String = Fa.toLatinDigits(this).filter { it.isDigit() }.take(4)
