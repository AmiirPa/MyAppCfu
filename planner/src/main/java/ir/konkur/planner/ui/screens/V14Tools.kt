package ir.konkur.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.MaterialTheme
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.planner.data.BlockEntity
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import ir.konkur.planner.v14.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/* ------------------------------------------------------------------ پیمانه‌ی زمان‌دار + پاسخ‌برگ (feature 10) */

@Composable
fun AnswerSheetScreen(subject0: String?, count0: Int?, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var phase by rememberSaveable { mutableIntStateOf(0) } // 0 setup, 1 running, 2 key, 3 result
    var subject by rememberSaveable { mutableStateOf(subject0 ?: KonkurSubjects.KEYS.first()) }
    var count by rememberSaveable { mutableIntStateOf(count0 ?: AnswerSheet.DEFAULT_COUNT) }
    var secPerQ by rememberSaveable { mutableIntStateOf(AnswerSheet.DEFAULT_SEC_PER_Q) }
    var answers by remember { mutableStateOf(IntArray(count)) }
    var key by remember { mutableStateOf(IntArray(count)) }
    var times by remember { mutableStateOf(IntArray(count)) }
    var current by remember { mutableIntStateOf(0) }
    var used by rememberSaveable { mutableIntStateOf(0) }
    var scoreOnly by rememberSaveable { mutableStateOf(false) }
    var sc by rememberSaveable { mutableStateOf("") }; var sw by rememberSaveable { mutableStateOf("") }
    var result by remember { mutableStateOf<AnswerSheet.Result?>(null) }
    var savedTo by remember { mutableStateOf<Long?>(null) }
    var wrongSaved by remember { mutableStateOf(false) }
    val total = AnswerSheet.totalSeconds(count, secPerQ)
    LaunchedEffect(phase) {
        while (phase == 1) { delay(1000); used++; times = times.copyOf().also { it[current] = it[current] + 1 }; if (used >= total) phase = 2 }
    }
    Column(Modifier.fillMaxSize()) {
        V14Header("تست زمان‌دار", when (phase) { 0 -> "تست با زمان کنکور و پاسخ‌برگ"; 1 -> KonkurSubjects.fa(subject); 2 -> "کلید یا نمره را وارد کن"; else -> "نتیجه" }, onBack)
        when (phase) {
            0 -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                Text("درس", fontSize = 13.sp, color = v14Text2())
                V14ChipRow(KonkurSubjects.ALL, KonkurSubjects.ALL.first { it.key == subject }, { it.fa }) { subject = it.key }
                Spacer(Modifier.height(12.dp))
                V14Card(Modifier.fillMaxWidth(), padding = 12.dp) {
                    V14Stepper("تعداد سؤال", count, 5..40) { count = it }
                    V14Hairline()
                    V14Stepper("ثانیه برای هر سؤال", secPerQ, 30..180) { secPerQ = it }
                }
                Spacer(Modifier.height(8.dp))
                Text("زمان کل: ${Fa.duration((total + 59) / 60)} (پیش‌فرض کنکور: ۱٫۵ دقیقه برای هر سؤال)", style = MaterialTheme.typography.bodyMedium, color = v14Text2())
                Spacer(Modifier.height(16.dp))
                V14Button("شروع", Modifier.fillMaxWidth(), Icons.Outlined.Timer) {
                    answers = IntArray(count); key = IntArray(count); times = IntArray(count); used = 0; current = 0; phase = 1
                }
            }
            1 -> {
                val left = total - used
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(AnswerSheet.clock(left) { Fa.digits(it) }, fontSize = 30.sp, fontWeight = FontWeight.Bold,
                        color = if (left < 60) LocalK.current.danger else MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    V14Button("تمام", onClick = { phase = 2 })
                }
                Text("${Fa.digits(answers.count { it != 0 })} از ${Fa.digits(count)} زده شد", Modifier.padding(horizontal = 16.dp), color = v14Text2(), style = MaterialTheme.typography.bodySmall)
                BubbleGrid(answers, current, { q -> current = q }) { q, ch -> answers = answers.copyOf().also { it[q] = if (it[q] == ch) 0 else ch }; current = q }
            }
            2 -> Column(Modifier.fillMaxSize()) {
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    V14Chip("کلید سؤال‌ها", !scoreOnly) { scoreOnly = false }
                    V14Chip("فقط تعداد درست و غلط", scoreOnly) { scoreOnly = true }
                }
                if (!scoreOnly) {
                    Text("گزینه‌ی درست هر سؤال را بزن. سؤال بی‌کلید نزده حساب می‌شود.", Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodySmall, color = v14Text2())
                    Box(Modifier.weight(1f)) { BubbleGrid(key, -1, {}, mine = answers) { q, ch -> key = key.copyOf().also { it[q] = if (it[q] == ch) 0 else ch } } }
                } else Column(Modifier.weight(1f).padding(16.dp)) {
                    V14Input("درست", sc, { sc = it.filter(Char::isDigit).take(2) }, number = true); Spacer(Modifier.height(8.dp))
                    V14Input("غلط", sw, { sw = it.filter(Char::isDigit).take(2) }, number = true)
                }
                V14Button("تصحیح و ثبت در کارنامه", Modifier.fillMaxWidth().padding(16.dp), Icons.Outlined.Check, enabled = !scoreOnly || sc.isNotBlank()) {
                    val r = if (scoreOnly) AnswerSheet.fromScore(count, Fa.latinDigits(sc).toIntOrNull() ?: 0, Fa.latinDigits(sw).toIntOrNull() ?: 0)
                        else AnswerSheet.grade(answers, key, times, secPerQ)
                    result = r; phase = 3
                    scope.launch { savedTo = V14Repo.saveSet(subject, count, secPerQ, answers, if (scoreOnly) null else key, times, used, r) }
                }
            }
            else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                val r = result ?: return@Column
                V14Hero(pctFa(ReportCard.percent(r.correct, r.wrong, r.blank)), "${Fa.digits(r.correct)} درست، ${Fa.digits(r.wrong)} غلط، ${Fa.digits(r.blank)} نزده")
                Spacer(Modifier.height(12.dp))
                Text("زمان: ${AnswerSheet.clock(used) { Fa.digits(it) }} از ${AnswerSheet.clock(total) { Fa.digits(it) }}" + if (savedTo != null) "؛ در کارنامه ثبت شد." else "",
                    style = MaterialTheme.typography.bodyMedium)
                if (r.slowQuestions.isNotEmpty()) Text("سؤال‌هایی که بیش از ۱٫۵ برابر وقت استاندارد بردند: " + r.slowQuestions.joinToString("، ") { Fa.digits(it) },
                    style = MaterialTheme.typography.bodyMedium, color = LocalK.current.warning, modifier = Modifier.padding(top = 8.dp))
                if (r.wrongQuestions.isNotEmpty()) {
                    Text("غلط‌ها: " + r.wrongQuestions.joinToString("، ") { Fa.digits(it) }, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
                    Spacer(Modifier.height(12.dp))
                    V14Button(if (wrongSaved) "به دفتر غلط‌ها رفت" else "افزودن غلط‌ها به دفتر غلط‌ها", Modifier.fillMaxWidth(), secondary = true, enabled = !wrongSaved) {
                        wrongSaved = true
                        scope.launch { r.wrongQuestions.forEach { q -> V14Repo.addWrong(subject, null, "سؤال ${Fa.digits(q)} تست زمان‌دار ${Fa.date(V14Repo.today(), withYear = false)}", null, WrongReturn.REASON_UNKNOWN, savedTo) } }
                    }
                }
                Spacer(Modifier.height(12.dp))
                V14Button("یک تست زمان‌دار دیگر", Modifier.fillMaxWidth(), onClick = { phase = 0; result = null; savedTo = null; wrongSaved = false })
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

/** answer bubbles 1–4 per question; [mine] (key phase) marks the student's own answer with a hairline ring */
@Composable
private fun BubbleGrid(values: IntArray, current: Int, onRow: (Int) -> Unit, mine: IntArray? = null, onPick: (Int, Int) -> Unit) {
    val acc = v14Accent()
    LazyColumn(contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 24.dp)) {
        itemsIndexed(values.toList(), key = { i, _ -> i }) { q, v ->
            Row(Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                .background(if (q == current) acc.copy(alpha = 0.06f) else androidx.compose.ui.graphics.Color.Transparent).clickable { onRow(q) }
                .padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(Fa.digits(q + 1), Modifier.width(40.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleSmall)
                (1..4).forEach { ch ->
                    val sel = v == ch; val m = mine?.getOrNull(q) == ch
                    Box(Modifier.weight(1f).height(48.dp).clickable { onPick(q, ch) }.semantics { contentDescription = "سؤال ${q + 1} گزینه $ch" }, contentAlignment = Alignment.Center) {
                        Box(Modifier.size(34.dp).clip(CircleShape).background(if (sel) acc else androidx.compose.ui.graphics.Color.Transparent)
                            .border(if (m) 2.dp else hairline() * 1.5f, if (m) LocalK.current.warning else v14Border(), CircleShape), contentAlignment = Alignment.Center) {
                            Text(Fa.digits(ch), color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                        }
                    }
                }
            }
            V14Hairline(inset = 40.dp)
        }
    }
}

/* ------------------------------------------------------------------ «چند دقیقه وقت دارم» (feature 3) */

@Composable
fun MinutesScreen(go: (String) -> Unit, onBack: () -> Unit) {
    var min by rememberSaveable { mutableIntStateOf(10) }
    val input by produceState<TimePacks.Input?>(null) { value = V14Repo.packInput() }
    var running by remember { mutableStateOf<TimePacks.Pack?>(null) }
    Column(Modifier.fillMaxSize()) {
        V14Header("چند دقیقه وقت دارم", "یک کار کوتاه از همین الان", onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { TimePacks.MINUTES.forEach { m -> V14Chip("${Fa.digits(m)} دقیقه", m == min, Modifier.weight(1f)) { min = m } } }
            Spacer(Modifier.height(12.dp))
            val i = input
            if (i == null) { Text("در حال آماده کردن…", color = v14Text2()); return@Column }
            val packs = TimePacks.alternatives(min, i) { Fa.digits(it) }
            val run = running
            if (run != null) { QuickTimer(run) { running = null }; return@Column }
            packs.forEachIndexed { idx, p ->
                V14Card(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    if (idx == 0) { V14Badge("پیشنهاد اول", v14Accent()); Spacer(Modifier.height(8.dp)) }
                    Text(p.title, style = MaterialTheme.typography.titleMedium)
                    Text(p.detail, style = MaterialTheme.typography.bodySmall, color = v14Text2())
                    Spacer(Modifier.height(12.dp))
                    V14Button("شروع", Modifier.fillMaxWidth(), Icons.Outlined.PlayArrow, secondary = idx > 0) {
                        when (p.kind) {
                            TimePacks.Kind.FLASH -> go("flash_review")
                            TimePacks.Kind.WRONGS -> go("wrongs")
                            TimePacks.Kind.DOUBTS -> go("doubts")
                            TimePacks.Kind.MINI_TEST -> go("answer_sheet_q/${p.subject ?: KonkurSubjects.KEYS.first()}/${p.count}")
                            TimePacks.Kind.QUICK_REVIEW -> running = p
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTimer(p: TimePacks.Pack, onDone: () -> Unit) {
    var left by remember { mutableIntStateOf(p.minutes * 60) }
    LaunchedEffect(Unit) { while (left > 0) { delay(1000); left-- } }
    V14Card(Modifier.fillMaxWidth()) {
        Text(p.title, style = MaterialTheme.typography.titleMedium)
        Text(p.detail, style = MaterialTheme.typography.bodySmall, color = v14Text2())
        Spacer(Modifier.height(16.dp))
        Text(AnswerSheet.clock(left) { Fa.digits(it) }, Modifier.fillMaxWidth(), fontSize = 36.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        V14Button(if (left == 0) "تمام شد" else "تمام کردم", Modifier.fillMaxWidth(), onClick = onDone)
    }
}

/* ------------------------------------------------------------------ Home entry + low-energy swap (feature 7) + session tools */

/** Home: «چند دقیقه وقت دارم» + quick doubt; the low-energy offer when today's energy is low and the next session is heavy */
@Composable
fun V14HomeCards(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, go: (String) -> Unit) {
    var doubt by remember { mutableStateOf(false) }
    // v15.1 (E): «چند دقیقه وقت دارم» only in Settings › «زمان و ظرفیت»; the low-energy swap card is no longer shown
    V14Button("ثبت اشکال", Modifier.fillMaxWidth(), Icons.Outlined.HelpOutline, secondary = true) { doubt = true }
    if (doubt) DoubtSheet(null) { doubt = false }
}

@Composable
fun EnergySwapCard(vm: MainViewModel, b: BlockEntity, go: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var low by remember { mutableStateOf<Boolean?>(null) }
    var dismissed by rememberSaveable(b.id) { mutableStateOf(false) }
    var swapped by rememberSaveable(b.id) { mutableStateOf(false) }
    val counts by produceState(0 to 0, b.id) { val i = V14Repo.packInput(); value = i.dueCards to i.dueWrongs }
    LaunchedEffect(b.id) { low = V14Repo.energyLow() }
    val kind = remember(b.id) { vm.portions(b).firstOrNull()?.kind?.name }
    if (low != true || dismissed || !EnergySwap.isHeavy(kind, b.optional)) return
    val sub = KonkurSubjects.ofAppSubject(b.subjectId)
    Spacer(Modifier.height(12.dp))
    V14Card(Modifier.fillMaxWidth()) {
        Text("امروز انرژی‌ات کم است", style = MaterialTheme.typography.titleMedium)
        if (swapped) { Text("جابه‌جا شد. درس اصلی در برنامه می‌ماند و بعداً جا داده می‌شود.", style = MaterialTheme.typography.bodyMedium, color = v14Text2()); return@V14Card }
        Text("می‌خواهی «${blockName(vm, b)}» را با یک کار سبک‌تر در همان ${Fa.digits(b.minutes)} دقیقه عوض کنی؟ درس اصلی حذف نمی‌شود.",
            style = MaterialTheme.typography.bodyMedium, color = v14Text2())
        Spacer(Modifier.height(8.dp))
        EnergySwap.offers(b.minutes, counts.first, counts.second, sub) { Fa.digits(it) }.forEach { o ->
            V14Hairline()
            V14Row(o.title, o.detail, onClick = {
                swapped = true
                scope.launch {
                    V14Repo.recordSwap(b.id, o.light, b.minutes, sub)
                    if (b.actualStart != null && b.actualEnd == null) vm.stop(b.id)
                }
                when (o.light) { EnergySwap.Light.FLASH -> go("flash_review"); EnergySwap.Light.WRONGS -> go("wrongs"); else -> {} }
            })
        }
        V14Ghost("نه، همان درس را می‌خوانم", color = v14Text2(), onClick = { dismissed = true })
    }
}

/** in a running session: doubt with photo, voice summary, and «انرژی کم دارم» (asks first, never forces) */
@Composable
fun V14SessionTools(vm: MainViewModel, b: BlockEntity, go: (String) -> Unit) {
    var doubt by remember { mutableStateOf(false) }
    val sub = KonkurSubjects.ofAppSubject(b.subjectId)
    Spacer(Modifier.height(16.dp))
    // v15.1 (E, the user): «خلاصه‌ی صوتی» and «انرژی کم دارم» (the swap card) removed from the session; the doubt stays
    V14Button("اشکال", Modifier.fillMaxWidth(), Icons.Outlined.HelpOutline, secondary = true) { doubt = true }
    if (doubt) DoubtSheet(b.id, sub) { doubt = false }
}
