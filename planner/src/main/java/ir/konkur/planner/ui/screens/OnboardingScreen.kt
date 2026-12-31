package ir.konkur.planner.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.*
import ir.konkur.engine.Target as Goal
import ir.konkur.planner.data.MasteryAnswers
import ir.konkur.planner.data.SelfItem
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import ir.konkur.planner.ui.theme.subjectColor

private val STEPS = listOf("خوش آمدی", "سطح تو در هر درس", "آماده است")

@Composable
fun OnboardingScreen(vm: MainViewModel, onDone: () -> Unit) {
    val prof by vm.profile.collectAsStateWithLifecycle()
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    val st by vm.settings.collectAsStateWithLifecycle()
    if (vm.draft == null) prof?.let { vm.draft = it; vm.draftMastery = app?.mastery ?: emptyMap() }
    val p = vm.draft ?: return
    var settings by remember { mutableStateOf(st) }
    var step by rememberSaveableInt(0)
    val k = LocalK.current
    val wide = LocalConfiguration.current.screenWidthDp >= 700
    val hostUi = ir.konkur.planner.bridge.LocalPlannerUi.current
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        // MyAppCfu v73: inside the app the wizard opens like Moalem28's «تنظیم برنامه‌ریز» (host header with
        // «مرحله x از n: …» and the step bar under it)
        if (hostUi != null) {
            hostUi.Header("تنظیم برنامه‌ریز", "مرحله ${Fa.digits(step + 1)} از ${Fa.digits(STEPS.size)}: ${STEPS[step]}", null) {}
            hostUi.Progress((step + 1f) / STEPS.size, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), MaterialTheme.colorScheme.primary, 6.dp)
        } else Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppLogo(36.dp); Spacer(Modifier.width(10.dp))
                Text(STEPS[step], style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                Text("${Fa.digits(step + 1)} از ${Fa.digits(STEPS.size)}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator({ (step + 1f) / STEPS.size }, Modifier.fillMaxWidth().height(8.dp).clip(CircleShape))
        }
        Box(Modifier.weight(1f)) {
            // MyAppCfu v73: fade only (no slide)
            AnimatedContent(step, transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(90)) }, label = "step") { s ->
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).let { if (wide) it.widthIn(max = 820.dp) else it }) {
                    // v3: no goal question (fixed: کنکور انسانی + فرهنگیان), سرباز معلم cycle and study style are automatic
                    // (editable later in «بیشتر»); only a quick level per subject is asked.
                    when (s) {
                        0 -> WelcomeStep(p) { vm.draft = it }
                        1 -> QuickMastery(vm, p, vm.draftMastery) { vm.draftMastery = it }
                        else -> ReadyStep(vm, p)
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (step > 0) OutlinedButton({ step-- }, Modifier.height(56.dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null); Spacer(Modifier.width(6.dp)); AutoText("قبلی") }
            if (step < STEPS.lastIndex) GradientButton("بعدی", Modifier.weight(1f), Icons.AutoMirrored.Filled.ArrowForward) { step++ }
            else GradientButton(if (vm.busy) "در حال چیدن برنامه…" else "بساز برنامه‌ام را", Modifier.weight(1f), Icons.Filled.AutoAwesome, enabled = !vm.busy) {
                // integration: the exam target (کنکور / فرهنگیان / هر دو) comes from the host app's planner profile
                // ([ir.konkur.planner.bridge.PlannerSync.applyHostTarget]); BOTH only when the host has none
                vm.finishOnboarding(p.copy(gpaImprovement = true), settings, vm.draftMastery) { vm.draft = null; onDone() }
            }
        }
    }
}

@Composable
fun rememberSaveableInt(v: Int): MutableState<Int> = androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(v) }

@Composable
private fun WelcomeStep(p: UserProfile, set: (UserProfile) -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(20.dp)); AppLogo(120.dp); Spacer(Modifier.height(16.dp))
        Text("برنامه‌ریز هوشمند کنکور انسانی و فرهنگیان", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text("همه‌چیز خودکار است: برنامه‌ی کنکور انسانی و دفترچه‌ی فرهنگیان، با چرخه‌ی سرباز معلم، ترمیم معدل خرداد، صفحه‌به‌صفحه و با تعداد تست. فقط سطحت را در هر درس با یک لمس بگو؛ بعداً هم هر چیزی را می‌توانی عوض کنی.",
            style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 12.dp))
        // integration: no name question — the host app already knows the student
    }
}


@Composable
fun OptionCard(title: String, sub: String?, selected: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, onClick: () -> Unit) {
    val k = LocalK.current
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(18.dp))
        .background(if (selected) k.softGradient else SolidColor(MaterialTheme.colorScheme.surfaceContainerHigh))
        .border(if (selected) 2.dp else 0.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(18.dp))
        .clickable(onClick = onClick).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) { IconBadge(icon); Spacer(Modifier.width(12.dp)) }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        RadioButton(selected, onClick)
    }
}

@Composable
private fun PresetStep(p: UserProfile, set: (UserProfile) -> Unit) {
    Text("کدام به تو نزدیک‌تر است؟ ساعت‌ها را در قدم بعد دقیق می‌کنی.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(8.dp))
    Preset.entries.forEach { pr ->
        val icon = when (pr) {
            Preset.STUDENT -> Icons.Filled.Backpack; Preset.UNIVERSITY -> Icons.Filled.AccountBalance; Preset.SOLDIER_TEACHER -> Icons.Filled.MilitaryTech
            Preset.EMPLOYED -> Icons.Filled.Work; Preset.GRADUATE -> Icons.Filled.Home
        }
        OptionCard(pr.fa, pr.note, p.preset == pr, icon) { set(UserProfile.applyPreset(p, pr)) }
    }
    if (p.preset == Preset.SOLDIER_TEACHER) {
        Spacer(Modifier.height(8.dp))
        KCard(Modifier.fillMaxWidth()) {
            Text("برای سرباز معلم: کلاس ۷ تا ۱۴، بعد ناهار و استراحت؛ اولین جلسه از حدود ۱۵:۴۵ شروع می‌شود و روزهای کاری ۲ تا ۴ ساعت مفید در نظر گرفته شده (استاندارد منابع مشاوره برای سربازها).",
                style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Per-weekday editor: off day, busy hours, study windows and max study minutes. Works for 1-hour days too. */
@Composable
fun WeekEditor(p: UserProfile, set: (UserProfile) -> Unit) {
    Text("برای هر روز هفته مشخص کن کِی گرفتاری (مدرسه/کار) و کِی می‌توانی بخوانی. اگر پنجره‌ای نگذاری، برنامه خودش از وقت‌های آزاد بین بیداری و خواب استفاده می‌کند. حتی روزی که فقط یک ساعت وقت داری هم برنامه دارد.",
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(10.dp))
    var open by remember { mutableIntStateOf(1) }
    (1..7).forEach { idx ->
        val day = p.week.firstOrNull { it.weekdayIndex == idx } ?: DaySchedule(idx)
        fun upd(d: DaySchedule) = set(p.copy(week = (p.week.filter { it.weekdayIndex != idx } + d).sortedBy { it.weekdayIndex }))
        KCard(Modifier.fillMaxWidth().padding(vertical = 5.dp), onClick = { open = if (open == idx) 0 else idx }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(Fa.weekday(Fa.WEEK[idx - 1]), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(if (day.isOff && day.studyMinutes == 0) "استراحت کامل" else "تا ${Fa.duration(day.studyMinutes)}" + if (day.isOff) " · تعطیل" else "",
                    style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            AnimatedVisibility(open == idx) {
                Column(Modifier.padding(top = 8.dp)) {
                    SwitchRow("روز تعطیل (مدرسه/کار ندارم)", null, day.isOff) { upd(day.copy(isOff = it)) }
                    Stepper("حداکثر مطالعه", day.studyMinutes, 0..14 * 60, 15, { if (it == 0) "هیچ" else Fa.duration(it) }) { upd(day.copy(studyMinutes = it)) }
                    Text("ساعت‌های گرفتاری (کلاس/کار)", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
                    RangeList(day.busy, { upd(day.copy(busy = it)) }, TimeRange(7 * 60 + 30, 13 * 60 + 30))
                    Text("پنجره‌های مطالعه (اختیاری)", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
                    RangeList(day.windows, { upd(day.copy(windows = it)) }, TimeRange(16 * 60, 20 * 60))
                    TextButton({ set(p.copy(week = (1..7).map { i -> day.copy(weekdayIndex = i, isOff = if (i == 7) true else day.isOff) })) }) {
                        Icon(Icons.Filled.ContentCopy, null); Spacer(Modifier.width(4.dp)); Text("همین را برای همه‌ی روزها بگذار")
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    Stepper("مطالعه در تعطیلات رسمی", p.holidayStudyMinutes, 0..14 * 60, 30, { Fa.duration(it) }) { set(p.copy(holidayStudyMinutes = it)) }
}

@Composable
private fun RangeList(list: List<TimeRange>, onChange: (List<TimeRange>) -> Unit, default: TimeRange) {
    list.forEachIndexed { i, r ->
        Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimeField("از", r.start, Modifier.weight(1f)) { onChange(list.toMutableList().also { l -> l[i] = r.copy(start = it) }) }
            TimeField("تا", r.end, Modifier.weight(1f)) { onChange(list.toMutableList().also { l -> l[i] = r.copy(end = it) }) }
            IconButton({ onChange(list.filterIndexed { j, _ -> j != i }) }) { Icon(Icons.Outlined.Delete, "حذف") }
        }
    }
    TextButton({ onChange(list + (list.lastOrNull()?.let { TimeRange((it.end + 30).coerceAtMost(23 * 60), (it.end + 150).coerceAtMost(23 * 60 + 59)) } ?: default)) }) {
        Icon(Icons.Filled.Add, null); Text("افزودن بازه")
    }
}

@Composable
private fun SleepMealsStep(p: UserProfile, set: (UserProfile) -> Unit) {
    SectionCard(title = "خواب", icon = Icons.Filled.Bedtime) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TimeField("ساعت بیدار شدن", p.wakeMinute, Modifier.weight(1f)) { set(p.copy(wakeMinute = it)) }
            TimeField("ساعت خواب", p.sleepMinute, Modifier.weight(1f)) { set(p.copy(sleepMinute = it)) }
        }
        val sleep = ((p.wakeMinute - p.sleepMinute + 1440) % 1440)
        Text("حدود ${Fa.duration(sleep)} خواب" + if (sleep < 7 * 60) " — کمتر از ۷ ساعت خواب، حافظه و تمرکز را کم می‌کند." else "",
            style = MaterialTheme.typography.bodySmall, color = if (sleep < 7 * 60) LocalK.current.danger else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
    }
    Spacer(Modifier.height(12.dp))
    SectionCard(title = "غذا و استراحت", icon = Icons.Filled.Restaurant) {
        Text("ناهار", style = MaterialTheme.typography.titleSmall)
        val l = p.lunch ?: TimeRange(13 * 60 + 30, 14 * 60 + 30)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TimeField("از", l.start, Modifier.weight(1f)) { set(p.copy(lunch = l.copy(start = it))) }
            TimeField("تا", l.end, Modifier.weight(1f)) { set(p.copy(lunch = l.copy(end = it))) }
        }
        Spacer(Modifier.height(10.dp))
        Text("شام", style = MaterialTheme.typography.titleSmall)
        val dn = p.dinner ?: TimeRange(20 * 60 + 15, 21 * 60)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TimeField("از", dn.start, Modifier.weight(1f)) { set(p.copy(dinner = dn.copy(start = it))) }
            TimeField("تا", dn.end, Modifier.weight(1f)) { set(p.copy(dinner = dn.copy(end = it))) }
        }
        Spacer(Modifier.height(10.dp))
        TimeField("ساعت شروع جلسه‌ی کنکور (برای آزمون‌های جامع آخر)", p.examStartMinute, Modifier.fillMaxWidth()) { set(p.copy(examStartMinute = it)) }
    }
}

/* ---------------- mastery questionnaire ---------------- */

@Composable
fun MasteryEditor(vm: MainViewModel, p: UserProfile, answers: Map<String, MasteryAnswers>, setAnswers: (Map<String, MasteryAnswers>) -> Unit, setP: (UserProfile) -> Unit) {
    val subjects = remember(p.target, p.gpaImprovement) { vm.engine.activeSubjects(p) }
    val asm = vm.repo.assessment
    var quiz by remember { mutableStateOf<String?>(null) }
    Text("صادقانه جواب بده؛ برنامه، طول جلسه، تعداد تست و پیش‌نیازها از همین‌جا تنظیم می‌شوند. اگر درسی را اصلاً بلد نیستی «از صفر» را بزن تا پایه‌اش از اول با فیلم و درسنامه چیده شود.",
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(10.dp))
    val keys = subjects.map { it.id to Fa.text(it.title) }.toMutableList()
    if (subjects.any { it.id == "literature" }) keys.add(keys.indexOfFirst { it.first == "literature" } + 1, "aruz" to "عروض و قافیه (بخشی از علوم و فنون)")
    keys.forEach { (key, title) ->
        val a = answers[key] ?: MasteryAnswers()
        val assessKey = if (key == "aruz") "aruz" else vm.engine.assessKey(key)
        val qs = asm.subjects.firstOrNull { it.key == assessKey }?.questions.orEmpty()
        val level = vm.engine.levelFrom(a, assessKey)
        var open by remember { mutableStateOf(false) }
        KCard(Modifier.fillMaxWidth().padding(vertical = 5.dp).animateContentSize(), onClick = { open = !open }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(12.dp).clip(CircleShape).background(subjectColor(if (key == "aruz") "literature" else key)))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                StatusPill(level?.fa ?: "پاسخ نداده", if (level == null) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(8.dp))
            Text("خودت چه حسی داری؟", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            LevelSelector(Level.of(a.selfLevel), { l -> setAnswers(answers + (key to a.copy(selfLevel = l.key))) })
            AnimatedVisibility(open) {
                Column(Modifier.padding(top = 10.dp)) {
                    asm.perSubject.forEach { item -> SelfItemInput(item, a.selfRaw[item.id]) { v ->
                        setAnswers(answers + (key to a.copy(selfRaw = if (v == null) a.selfRaw - item.id else a.selfRaw + (item.id to v))))
                    } }
                    if (qs.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        val answered = qs.count { a.diag.containsKey(it.id) }
                        FilledTonalButton({ quiz = key }, Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Quiz, null); Spacer(Modifier.width(6.dp))
                            Text(if (answered == 0) "آزمون تشخیصی کوتاه (${Fa.digits(qs.size)} سؤال)" else "آزمون تشخیصی: ${Fa.digits(answered)} از ${Fa.digits(qs.size)} پاسخ داده شد")
                        }
                    }
                }
            }
            if (!open) Text("برای پرسش‌های بیشتر و آزمون تشخیصی بزن", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    quiz?.let { key ->
        val assessKey = if (key == "aruz") "aruz" else vm.engine.assessKey(key)
        val qs = asm.subjects.firstOrNull { it.key == assessKey }?.questions.orEmpty()
        DiagnosticDialog(qs, answers[key] ?: MasteryAnswers(), { quiz = null }) { na -> setAnswers(answers + (key to na)) }
    }
}

@Composable
private fun SelfItemInput(item: SelfItem, value: Double?, onChange: (Double?) -> Unit) {
    Column(Modifier.padding(vertical = 6.dp)) {
        Text(Fa.text(item.text), style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(4.dp))
        if (item.type == "choice") {
            ChoiceChips(item.choices.indices.toList(), value?.toInt(), { Fa.text(item.choices[it]) }) { onChange(it.toDouble()) }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Stepper(if (value == null) "پاسخ نداده" else "", value?.toInt() ?: -1000, item.min.toInt()..item.max.toInt(), 1,
                    { if (it == -1000) "—" else Fa.digits(it) }) { onChange(it.toDouble()) }
            }
            if (value != null && item.optional) TextButton({ onChange(null) }) { AutoText("نمی‌دانم / نداده‌ام") }
        }
    }
}

@Composable
private fun DiagnosticDialog(qs: List<ir.konkur.planner.data.DiagQuestion>, a: MasteryAnswers, onDismiss: () -> Unit, onChange: (MasteryAnswers) -> Unit) {
    var i by remember { mutableIntStateOf(qs.indexOfFirst { !a.diag.containsKey(it.id) }.coerceAtLeast(0)) }
    var cur by remember { mutableStateOf(a) }
    var reveal by remember { mutableStateOf(false) }
    val k = LocalK.current
    if (qs.isEmpty()) { onDismiss(); return }
    val q = qs[i.coerceIn(0, qs.lastIndex)]
    AlertDialog(onDismissRequest = { onChange(cur); onDismiss() },
        title = { AutoText("سؤال ${Fa.digits(i + 1)} از ${Fa.digits(qs.size)}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                q.skill?.let { Text(Fa.text(it), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
                Text(Fa.text(q.stem), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 8.dp))
                (q.options.indices.toList() + (-1)).forEach { o ->
                    val chosen = cur.diag[q.id] == o
                    val color = when { reveal && o == q.answer -> k.success; reveal && chosen -> k.danger; chosen -> MaterialTheme.colorScheme.primary; else -> MaterialTheme.colorScheme.outlineVariant }
                    Text(if (o == -1) "نمی‌دانم" else Fa.text(q.options[o]), Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(14.dp))
                        .border(2.dp, color, RoundedCornerShape(14.dp)).clickable(!reveal) {
                            cur = cur.copy(diag = cur.diag + (q.id to o)); reveal = true
                        }.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                }
                if (reveal) q.explanation?.let { Text("توضیح: ${Fa.text(it)}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp)) }
            }
        },
        confirmButton = {
            Button({
                if (i < qs.lastIndex) { i++; reveal = false } else { onChange(cur); onDismiss() }
            }, enabled = reveal) { Text(if (i < qs.lastIndex) "بعدی" else "پایان") }
        },
        dismissButton = { TextButton({ onChange(cur); onDismiss() }) { AutoText("بعداً ادامه می‌دهم") } })
}

@Composable
private fun VideosStep(vm: MainViewModel, p: UserProfile, answers: Map<String, MasteryAnswers>, set: (Map<String, MasteryAnswers>) -> Unit) {
    val subjects = remember(p.target) { vm.engine.activeSubjects(p) }
    Text("برای درس‌هایی که از پایه ضعیفی، دیدن فیلم آموزشی قبل از کتاب بهترین شروع است. طول واقعی هر فیلم را بگذار (فیلم‌ها گاهی ۲ تا ۳ ساعت یا بیشترند)؛ برنامه آن را در چند جلسه با استراحت استاندارد می‌شکند.",
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(8.dp))
    val mustDefault = setOf("math", "arabic", "english")
    subjects.forEach { s ->
        val a = answers[s.id] ?: MasteryAnswers()
        val need = a.needsVideo ?: (s.id in mustDefault || Level.of(a.selfLevel)?.isWeak == true)
        val mins = if (a.videoMinutesPerLesson > 0) a.videoMinutesPerLesson else vm.engine.defaultVideoMinutes(s.id)
        if (a.needsVideo == null && need) LaunchedEffect(s.id) { set(answers + (s.id to a.copy(needsVideo = true))) }
        KCard(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
            SwitchRow(Fa.text(s.title), if (need) "فیلم برای هر درس از کتاب" else "فیلم لازم ندارم", need) { set(answers + (s.id to a.copy(needsVideo = it))) }
            if (need) Stepper("طول هر فیلم", mins, 20..360, 10, { Fa.duration(it) }) { set(answers + (s.id to a.copy(videoMinutesPerLesson = it))) }
        }
    }
}

@Composable
fun StudyStyleEditor(p: UserProfile, s: PlanSettings, set: (UserProfile) -> Unit, setS: (PlanSettings) -> Unit) {
    // MyAppCfu «مدل برنامه»: the session / break rhythm of every day; «خودکار» uses the lengths below
    SectionCard(title = "مدل برنامه", icon = Icons.Filled.Timelapse) {
        val current = ir.konkur.engine.PlanStyle.of(s.planStyle)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            ir.konkur.engine.PlanStyle.entries.forEach { st -> FilterChip(st == current, { setS(s.copy(planStyle = st.id)) }, { AutoText(st.fa, singleLine = true) }) }
        }
        Text(current.line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Spacer(Modifier.height(12.dp))
    SectionCard(title = "طول جلسه و استراحت", icon = Icons.Filled.Timer) {
        Text("پیشنهاد: «خودکار» — طول جلسه بر اساس نوع درس و حجم و سطح تو (حداقل ۴۰ دقیقه، معمولاً ۵۰ تا ۹۰) و استراحت استاندارد ۱۰ تا ۲۰ دقیقه، و هر دو جلسه یک استراحت بلند.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Stepper("طول هر جلسه", p.sessionMinutes, 0..120, 5, { if (it == 0) "خودکار" else Fa.duration(it) }) { set(p.copy(sessionMinutes = if (it in 1..39) 40 else it)) }
        Stepper("استراحت کوتاه", p.breakMinutes, 0..30, 5, { if (it == 0) "خودکار" else Fa.duration(it) }) { set(p.copy(breakMinutes = if (it in 1..9) 10 else it)) }
        Stepper("استراحت بلند", p.longBreakMinutes, 15..60, 5, { Fa.duration(it) }) { set(p.copy(longBreakMinutes = it)) }
        Stepper("استراحت بلند بعد از هر", p.longBreakEvery, 2..4, 1, { "${Fa.digits(it)} جلسه" }) { set(p.copy(longBreakEvery = it)) }
        Stepper("حداقل طول جلسه", s.minBlockMinutes, 40..90, 5, { Fa.duration(it) }) { setS(s.copy(minBlockMinutes = it)) }
    }
    Spacer(Modifier.height(12.dp))
    SectionCard(title = "چیدمان روز", icon = Icons.Filled.ViewDay) {
        Stepper("تعداد درس در روز", p.subjectsPerDay, 2..5, 1, { "${Fa.digits(it)} درس" }) { set(p.copy(subjectsPerDay = it)) }
        SwitchRow("درس‌های سنگین و محاسباتی اول روز", "ریاضی، عربی، منطق و عروض در ذهن تازه", p.heavyFirst) { set(p.copy(heavyFirst = it)) }
        SwitchRow("اول کتاب درسی، بعد کمک‌درسی", null, p.textbookFirst) { set(p.copy(textbookFirst = it)) }
        SwitchRow("تست‌محور (برای کسانی که درس را خوانده‌اند)", null, p.testFirst) { set(p.copy(testFirst = it)) }
        Text("روز مرور هفتگی", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
        ChoiceChips((1..7).toList(), p.weeklyReviewDay, { Fa.weekday(Fa.WEEK[it - 1]) }) { set(p.copy(weeklyReviewDay = it)) }
    }
    Spacer(Modifier.height(12.dp))
    SectionCard(title = "دورها و مرور", icon = Icons.Filled.Autorenew) {
        Stepper("تعداد دور کتاب‌های دهم تا دوازدهم", s.passesTarget, 2..5, 1, { "${Fa.digits(it)} دور" }) { setS(s.copy(passesTarget = it)) }
        SwitchRow("مرور همان روز (۱۰ تا ۲۰ دقیقه شب)", null, s.sameDayReview) { setS(s.copy(sameDayReview = it)) }
        SwitchRow("مرور هفتگی", null, s.weeklyReview) { setS(s.copy(weeklyReview = it)) }
        SwitchRow("آزمون جامع هفتگی (کنکورهای سال‌های قبل)", null, s.weeklyMockExam) { setS(s.copy(weeklyMockExam = it)) }
        SwitchRow("تمرین تشریحی برای نهایی", null, s.includeTashrihi) { setS(s.copy(includeTashrihi = it)) }
        Text("فاصله‌ی مرورها: " + s.reviewIntervals.joinToString("، ") { "${Fa.digits(it)} روز" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}


/* ---------------- edit screens reused from settings ---------------- */

@Composable
fun ScheduleEditorScreen(vm: MainViewModel, onBack: () -> Unit) {
    val prof by vm.profile.collectAsStateWithLifecycle()
    var p by remember(prof) { mutableStateOf(prof) }
    val pp = p ?: return
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("ساعت‌ها و روزهای هفته", onBack = onBack) { TextButton({ vm.saveProfile(pp); onBack() }) { AutoText("ذخیره") } }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            WeekEditor(pp) { p = it }
            Spacer(Modifier.height(12.dp))
            SleepMealsStep(pp) { p = it }
            Spacer(Modifier.height(12.dp))
            PresetStep(pp) { p = it }
            Spacer(Modifier.height(60.dp))
        }
    }
}

@Composable
fun MasteryEditScreen(vm: MainViewModel, onBack: () -> Unit) {
    val prof by vm.profile.collectAsStateWithLifecycle()
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    var m by remember(app) { mutableStateOf(app?.mastery ?: emptyMap()) }
    val pp = prof ?: return
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("سطح تسلط و فیلم‌ها", onBack = onBack) { TextButton({ vm.saveMastery(m, pp.zeroTopics); onBack() }) { AutoText("ذخیره") } }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            MasteryEditor(vm, pp, m, { m = it }) {}
            SectionTitle("فیلم آموزشی")
            VideosStep(vm, pp, m) { m = it }
            Spacer(Modifier.height(60.dp))
        }
    }
}

@Composable
fun StudyStyleScreen(vm: MainViewModel, onBack: () -> Unit) {
    val prof by vm.profile.collectAsStateWithLifecycle()
    val st by vm.settings.collectAsStateWithLifecycle()
    var p by remember(prof) { mutableStateOf(prof) }
    var s by remember(st) { mutableStateOf(st) }
    val pp = p ?: return
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("سبک مطالعه", onBack = onBack) { TextButton({ vm.saveSettings(s, false); vm.saveProfile(pp); onBack() }) { AutoText("ذخیره") } }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) { StudyStyleEditor(pp, s, { p = it }) { s = it }; Spacer(Modifier.height(60.dp)) }
    }
}


/** One tap per subject; the user's known levels are pre-selected. */
@Composable
private fun QuickMastery(vm: MainViewModel, p: UserProfile, answers: Map<String, MasteryAnswers>, set: (Map<String, MasteryAnswers>) -> Unit) {
    val subjects = remember(p.target, p.gpaImprovement) { vm.engine.activeSubjects(p) }
    Text("حدس اولیه از قبل انتخاب شده؛ اگر درست نیست فقط یک لمس عوضش کن.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(8.dp))
    val keys = subjects.map { it.id to Fa.text(it.title) }.toMutableList()
    if (subjects.any { it.id == "literature" }) keys.add(keys.indexOfFirst { it.first == "literature" } + 1, "aruz" to "عروض و قافیه")
    keys.forEach { (key, title) ->
        val a = answers[key] ?: MasteryAnswers()
        val cur = Level.of(a.selfLevel) ?: MainViewModel.userDefault(key)
        LaunchedEffect(key) { if (a.selfLevel == null) set(answers + (key to a.copy(selfLevel = cur.key))) }
        KCard(Modifier.fillMaxWidth().padding(vertical = 4.dp), padding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(subjectColor(if (key == "aruz") "literature" else key)))
                Spacer(Modifier.width(8.dp))
                AutoText(title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            }
            Spacer(Modifier.height(6.dp))
            LevelSelector(cur, { l -> set(answers + (key to a.copy(selfLevel = l.key))) }, listOf(Level.ZERO, Level.WEAK, Level.MEDIUM, Level.GOOD, Level.EXCELLENT))
        }
    }
    Text("آزمون تشخیصی کوتاه هم بعداً در «بیشتر ← سطح تسلط» هست (اختیاری).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun ReadyStep(vm: MainViewModel, p: UserProfile) {
    KCard(Modifier.fillMaxWidth(), gradient = true) {
        AutoText("همه‌چیز آماده است", style = MaterialTheme.typography.headlineSmall)
        Text("هدف: کنکور انسانی + دفترچه‌ی فرهنگیان\nبرنامه‌ی سرباز معلم: شنبه تا چهارشنبه مدرسه، چهارشنبه ۱۲ برگشت، پنج‌شنبه و جمعه خانه\nترمیم معدل خرداد ۱۴۰۶ با تشریحی روزانه\nمرور هفتگی جمعه‌ها، مرور شب و تثبیت درس‌ها",
            style = MaterialTheme.typography.bodyMedium)
    }
    Spacer(Modifier.height(10.dp))
    Text("همه‌ی این‌ها بعداً در «بیشتر» قابل تغییر است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
