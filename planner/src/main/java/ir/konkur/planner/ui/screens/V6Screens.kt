package ir.konkur.planner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.*
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.data.Titles
import ir.konkur.planner.ui.components.*
import kotlinx.coroutines.launch

/**
 * v6: daily and weekly report, «کجا هستی؟», «کیف این هفته» and «شروع از اول از همین لحظه» in one calm screen.
 * Every heavy call runs off the main thread in the repository; this screen only shows the result.
 */
@Composable
fun V6ToolsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var daily by remember { mutableStateOf<DailyReport?>(null) }
    var weekly by remember { mutableStateOf<WeeklyReport?>(null) }
    var bag by remember { mutableStateOf<BagSuggestion?>(null) }
    var askFresh by remember { mutableStateOf(false) }
    var where by remember { mutableStateOf(false) }
    LaunchedEffect(vm.planVersion) {
        daily = runCatching { vm.repo.dailyReport(vm.today()) }.getOrNull()
        weekly = runCatching { vm.repo.weeklyReport(LoadCurve.weekStartOf(vm.today())) }.getOrNull()
        where = runCatching { vm.repo.whereAnsweredToday() }.getOrDefault(false)
    }
    SettingsPage("گزارش امروز و ابزار هفته", onBack, "خلاصه‌ی روز و هفته، جای امشب، کیف کتاب") {
        val prof by vm.profile.collectAsStateWithLifecycle()
        prof?.let { p ->
            SectionCard(title = "خواب و بیداری", icon = Icons.Filled.Bedtime) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeField("ساعت خواب", p.sleepMinute, Modifier.weight(1f)) { vm.saveProfile(p.copy(sleepMinute = it)) }
                    TimeField("ساعت بیداری", p.wakeMinute, Modifier.weight(1f)) { vm.saveProfile(p.copy(wakeMinute = it)) }
                }
                val bed = SleepRules.bedtime(p)
                val sleepMin = (p.wakeMinute + 24 * 60 - bed) % (24 * 60)
                Text("خواب برنامه: ${Fa.clock(bed)} تا ${Fa.clock(p.wakeMinute)}، ${Fa.duration(sleepMin)}. آخرین جلسه ${Fa.digits(SleepRules.WIND_DOWN)} دقیقه پیش از خواب تمام می‌شود.",
                    style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                if (bed < p.sleepMinute) Text("برای اینکه دست‌کم ۷ ساعت بخوابی، ساعت خواب برنامه زودتر از ساعت انتخابی است.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
            }
            Spacer(Modifier.height(10.dp))
        }
        // v6: coverage — how much of every subject the plan holds by the Khordad finals, and what a little more time adds
        var cov by remember { mutableStateOf<PassGrowth?>(null) }
        var covBusy by remember { mutableStateOf(false) }
        SectionCard(title = "چقدر از کتاب‌ها تا خرداد خوانده می‌شود", icon = Icons.Filled.DonutLarge) {
            val c = cov
            if (c == null) OutlinedButton({ covBusy = true; scope.launch { cov = runCatching { vm.repo.passGrowth() }.getOrNull(); covBusy = false } },
                Modifier.fillMaxWidth(), enabled = !covBusy) { AutoText(if (covBusy) "در حال حساب کردن" else "حساب کن") }
            else {
                fun pct(x: Double) = ir.konkur.planner.ui.components.Pct.of(x.coerceIn(0.0, 1.0))
                val avg = c.rows.map { it.byFinals.firstOrNull() ?: 0.0 }.let { if (it.isEmpty()) 0.0 else it.sumOf { v -> v.coerceAtMost(1.0) } / it.size }
                AutoText("کل دروس: دور اول ${pct(avg)} تا خرداد", style = MaterialTheme.typography.titleSmall)
                AutoText("دور اول همه‌ی کتاب‌ها تا خرداد: " + if (avg >= 0.999) "بله" else "هنوز نه", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                if (c.totalLine.isNotBlank()) Text(Fa.text(c.totalLine), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                c.rows.forEach { r ->
                    val now = r.byFinals.getOrElse(0) { 0.0 }
                    val more = r.byFinals.getOrElse(1) { now }
                    Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        AutoText("${Titles.unparen(r.title)}: ${pct(now)} دور اول" + if (now >= 0.999) " · کامل" else "", style = MaterialTheme.typography.bodyMedium)
                        // v15.1 (standing rule): the «با …٪ وقت بیشتر در روز» line is gone — nothing asks for more hours
                        LinearProgressIndicator(progress = { now.toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
                    }
                }
                Text("هر هفته‌ای که خوب پیش بروی، بار برنامه کمی بیشتر می‌شود و این درصدها بالا می‌رود.", style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        SectionCard(title = "امروز", icon = Icons.Filled.Today) {
            val d = daily
            if (d == null) Text("در حال آماده شدن", style = MaterialTheme.typography.bodySmall)
            else {
                AutoText("${Fa.duration(d.doneMinutes)} از ${Fa.duration(d.plannedMinutes)} · ${Fa.text(d.dayLabel)}", style = MaterialTheme.typography.titleSmall)
                d.lines.take(4).forEach { Text(Fa.text(it), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp)) }
                if (d.feedback.text.isNotBlank()) Text(Fa.text(d.feedback.text), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        SectionCard(title = "این هفته", icon = Icons.Filled.CalendarViewWeek) {
            val w = weekly
            if (w == null) Text("در حال آماده شدن", style = MaterialTheme.typography.bodySmall)
            else {
                AutoText("${Fa.duration(w.doneMinutes)} از ${Fa.duration(w.plannedMinutes)}", style = MaterialTheme.typography.titleSmall)
                w.lines.take(4).forEach { Text(Fa.text(it), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp)) }
                if (w.nextWeekMinutes > 0) AutoText("هفته‌ی بعد: ${Fa.duration(w.nextWeekMinutes)}", style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 6.dp))
                // v9: priorities may be subject ids («sociology») → always the Persian title
                w.priorities.take(3).forEach { Text("· " + Fa.text(ir.konkur.planner.data.Titles.persianOrTitle(it) { id -> vm.subjectTitle(id) }), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 3.dp)) }
            }
        }
        Spacer(Modifier.height(10.dp))
        SectionCard(title = "کجا هستی؟", icon = Icons.Filled.Place) {
            if (where) AutoText("برای امروز جواب دادی؛ اگر عوض شد دوباره بزن.", style = MaterialTheme.typography.bodySmall)
            WhereChoice.entries.forEach { c ->
                FilledTonalButton({ vm.whereabouts(c); where = true }, Modifier.fillMaxWidth().padding(top = 6.dp)) { AutoText(c.fa) }
            }
            // v9 «کتاب‌ها پیشم نیست»: until Friday of this week; videos, reviews and PDF books on the phone fill the time,
            // the reading of those books comes back by itself when the week is over
            var away by remember { mutableStateOf(false) }
            OutlinedButton({ away = !away; vm.booksAway(if (away) setOf("*") else emptySet()) }, Modifier.fillMaxWidth().padding(top = 6.dp)) {
                AutoText(if (away) "کتاب‌ها پیشم هست" else "کتاب‌ها پیشم نیست تا آخر هفته")
            }
        }
        Spacer(Modifier.height(10.dp))
        SectionCard(title = "کیف این هفته", icon = Icons.Filled.Backpack) {
            val b = bag
            if (b == null) OutlinedButton({ scope.launch { bag = runCatching { vm.repo.bagSuggestion() }.getOrNull() } }, Modifier.fillMaxWidth()) {
                AutoText("کتاب‌های این هفته را پیشنهاد بده")
            } else {
                if (b.line.isNotBlank()) Text(Fa.text(b.line), style = MaterialTheme.typography.bodyMedium)
                b.take.forEach { Text("· ${Fa.text(it.title)}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 3.dp)) }
                if (b.stayHome.isNotEmpty()) Text("در خانه بماند: " + b.stayHome.joinToString("، ") { Fa.text(it) }, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                Button({ vm.confirmBag(b) }, Modifier.fillMaxWidth().padding(top = 8.dp)) { AutoText("همین‌ها را برمی‌دارم") }
            }
        }
        Spacer(Modifier.height(10.dp))
        // v6: «کتاب‌های من» — کتاب درسی is always there; untick a type you do not have and the plan picks another activity
        val app by vm.appPrefs.collectAsStateWithLifecycle()
        SectionCard(title = "کتاب‌های من", icon = Icons.Filled.MenuBook) {
            Text("کتاب درسی همیشه هست. هر نوعی را که نداری بردار؛ کارهای آن درس با کتاب‌هایی که داری چیده می‌شود.", style = MaterialTheme.typography.bodySmall)
            val flags = app?.flags ?: emptySet()
            vm.data.subjects.forEach { sj ->
                Spacer(Modifier.height(8.dp))
                AutoText(ir.konkur.planner.data.Titles.unparen(sj.title), style = MaterialTheme.typography.titleSmall)
                // v9: flow layout — each chip one line at its natural width (was weight(1f) → «جزوه یا خلاصه» wrapped)
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ir.konkur.planner.data.Titles.BOOK_TYPES.forEach { (t, label) ->
                        val key = "nobook:${sj.id}:$t"
                        val owned = key !in flags
                        FilterChip(owned, { vm.updateApp { a -> a.copy(flags = if (owned) a.flags + key else a.flags - key) } },
                            { Text(label.removePrefix("کتاب ").removePrefix("کمک‌درسی "), maxLines = 1, softWrap = false) }, Modifier.height(40.dp),
                            leadingIcon = if (owned) ({ Icon(Icons.Filled.Check, null, Modifier.size(16.dp)) }) else null)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        SectionCard(title = "شروع از اول از همین لحظه", icon = Icons.Filled.RestartAlt) {
            Text("برنامه از الان با بار سبک شروع اول دوباره چیده می‌شود. ثبت‌ها و پشتیبان‌ها سر جایشان می‌مانند.", style = MaterialTheme.typography.bodySmall)
            OutlinedButton({ askFresh = true }, Modifier.fillMaxWidth().padding(top = 8.dp)) { AutoText("شروع دوباره") }
        }
        Spacer(Modifier.height(30.dp))
    }
    if (askFresh) AlertDialog(onDismissRequest = { askFresh = false },
        title = { AutoText("از همین لحظه شروع کنیم؟") },
        text = { Text("برنامه‌ی امروز به بعد تازه چیده می‌شود.") },
        confirmButton = { TextButton({ askFresh = false; vm.freshStart() }) { AutoText("بله، شروع کن") } },
        dismissButton = { TextButton({ askFresh = false }) { AutoText("نه") } })
}
