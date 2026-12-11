package ir.konkur.planner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.engine.InClassSlot
import ir.konkur.engine.OnlineClass
import ir.konkur.engine.OnlineSchool
import ir.konkur.engine.SchoolPeriod
import ir.konkur.engine.UserProfile
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*

/**
 * v9 rows 53 + 53b: «وقت خواندن داخل مدرسه». Per weekday either the quick choice 0 / 30 / 60 / 90 / 120 minutes with its
 * start and end, or the day's timetable: periods with start, end, the class name and «سر این کلاس می‌خونم». Saved in the
 * profile fields the engine reads (UserProfile.inClassMinutes, UserProfile.schoolTimetable); the plan is re-made on save.
 */
val WEEKDAYS_FA = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
val IN_CLASS_CHOICES = listOf(0, 30, 60, 90, 120)

@Composable
fun SchoolScreen(vm: MainViewModel, onBack: () -> Unit) {
    val prof by vm.profile.collectAsStateWithLifecycle()
    val p0 = prof ?: return
    var p by remember(p0) { mutableStateOf(p0) }
    val appS by vm.appPrefs.collectAsStateWithLifecycle()
    SettingsPage("خواندن داخل مدرسه", onBack, "زنگ‌های خالی یا کلاس‌هایی که می‌شه سرش خوند") {
        appS?.let { a -> OnlineSchoolCard(a.onlineSchool, vm.today()) { vm.saveOnlineSchool(it) }; Spacer(Modifier.height(12.dp)) }
        SchoolContent(p, { p = it }, Modifier)
        Spacer(Modifier.height(12.dp))
        GradientButton("ذخیره و چیدن دوباره‌ی برنامه", Modifier.fillMaxWidth(), enabled = p != p0) { vm.saveProfile(p) }
    }
}

/** stateless (screenshots / tests) */
@Composable
fun SchoolContent(p: UserProfile, onChange: (UserProfile) -> Unit, modifier: Modifier = Modifier) {
    var pick by remember { mutableStateOf<Triple<Int, Int, String>?>(null) }   // weekday, period index (-1 = quick slot), "start"/"end"
    Column(modifier) {
        Text("فقط کارهای سبک با کتاب اینجا چیده می‌شه: خوندن کتاب، مرور و تست کوتاه. فیلم و آزمون زمان‌دار نه.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        for (wd in 0..6) {
            val periods = p.schoolTimetable[wd].orEmpty()
            val slot = p.inClassMinutes[wd] ?: InClassSlot()
            SectionCard(title = WEEKDAYS_FA[wd], icon = Icons.Filled.School) {
                if (periods.isEmpty()) {
                    AutoText("چقدر سر کلاس می‌خونی؟", style = MaterialTheme.typography.labelLarge)
                    ChoiceChips(IN_CLASS_CHOICES, slot.minutes, { if (it == 0) "هیچ" else Fa.duration(it) }) { m ->
                        onChange(p.copy(inClassMinutes = p.inClassMinutes + (wd to slot.copy(minutes = m))))
                    }
                    if (slot.minutes > 0) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                        OutlinedButton({ pick = Triple(wd, -1, "start") }, Modifier.weight(1f)) { AutoText("از ${Fa.clock(slot.start)}", singleLine = true) }
                        OutlinedButton({ pick = Triple(wd, -1, "end") }, Modifier.weight(1f)) { AutoText("تا ${Fa.clock(slot.end)}", singleLine = true) }
                    }
                }
                periods.forEachIndexed { i, sp ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                        TextButton({ pick = Triple(wd, i, "start") }) { AutoText(Fa.clock(sp.start), singleLine = true) }
                        AutoText("تا", style = MaterialTheme.typography.labelMedium)
                        TextButton({ pick = Triple(wd, i, "end") }) { AutoText(Fa.clock(sp.end), singleLine = true) }
                        OutlinedTextField(sp.className, { t -> onChange(p.setPeriod(wd, i, sp.copy(className = t.take(20)))) }, Modifier.weight(1f), singleLine = true,
                            placeholder = { Text("اسم کلاس") })
                        IconButton({ onChange(p.copy(schoolTimetable = p.schoolTimetable + (wd to periods.filterIndexed { j, _ -> j != i }))) }) { Icon(Icons.Filled.Delete, "حذف") }
                    }
                    SwitchRow("سر این کلاس می‌خونم", null, sp.canStudy) { on -> onChange(p.setPeriod(wd, i, sp.copy(canStudy = on))) }
                }
                TextButton({
                    val last = periods.lastOrNull()
                    val s = last?.end ?: (7 * 60 + 30)
                    onChange(p.copy(schoolTimetable = p.schoolTimetable + (wd to periods + SchoolPeriod(s, s + 75))))
                }) { Icon(Icons.Filled.Add, null); Spacer(Modifier.width(4.dp)); AutoText(if (periods.isEmpty()) "برنامه‌ی کلاس‌های این روز" else "یه زنگ دیگه") }
                if (periods.isNotEmpty()) AutoText("سر کلاس: ${Fa.duration(periods.filter { it.canStudy }.sumOf { (it.end - it.start).coerceAtLeast(0) })}",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
    pick?.let { (wd, i, which) ->
        val cur = if (i < 0) (p.inClassMinutes[wd] ?: InClassSlot()).let { if (which == "start") it.start else it.end }
            else p.schoolTimetable[wd].orEmpty().getOrNull(i)?.let { if (which == "start") it.start else it.end } ?: (8 * 60)
        TimePickerDialog(if (which == "start") "شروع" else "پایان", cur, onDismiss = { pick = null }) { m ->
            pick = null
            if (i < 0) {
                val s = p.inClassMinutes[wd] ?: InClassSlot()
                onChange(p.copy(inClassMinutes = p.inClassMinutes + (wd to if (which == "start") s.copy(start = m) else s.copy(end = m))))
            } else {
                val sp = p.schoolTimetable[wd].orEmpty()[i]
                onChange(p.setPeriod(wd, i, if (which == "start") sp.copy(start = m) else sp.copy(end = m)))
            }
        }
    }
}

private fun UserProfile.setPeriod(wd: Int, i: Int, sp: SchoolPeriod): UserProfile =
    copy(schoolTimetable = schoolTimetable + (wd to schoolTimetable[wd].orEmpty().mapIndexed { j, o -> if (j == i) sp else o }))


/**
 * v15.1 «مدرسه غیرحضوری (شاد)»: the switch, the weekly class ranges the student types himself (several per day, each with
 * an optional name) and an optional last day (open-ended by default). Saved with one button → the plan is built again:
 * on a school day the classes are busy, there is no commute and the rest of the school hours are normal study windows.
 */
@Composable
fun OnlineSchoolCard(saved: OnlineSchool, today: Long, onSave: (OnlineSchool) -> Unit) {
    var o by remember(saved) { mutableStateOf(saved) }
    var pick by remember { mutableStateOf<Triple<Int, Int, String>?>(null) }   // weekday 1..7, index, "start"/"end"
    var pickDate by remember { mutableStateOf(false) }
    SectionCard(title = "مدرسه‌ی غیرحضوری (شاد)", icon = Icons.Filled.School) {
        SwitchRow("مدرسه غیرحضوری است (شاد)", "ساعت کلاس‌ها پر است؛ رفت‌وآمد نیست و بقیه‌ی ساعت مدرسه وقت عادی برنامه می‌شود", o.enabled) { o = o.copy(enabled = it) }
        if (o.enabled) {
            for (wd in 1..7) {
                val list = o.week[wd].orEmpty()
                Spacer(Modifier.height(8.dp))
                AutoText(WEEKDAYS_FA[wd - 1], style = MaterialTheme.typography.titleSmall)
                list.forEachIndexed { i, c ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton({ pick = Triple(wd, i, "start") }) { AutoText(Fa.clock(c.start), singleLine = true) }
                        AutoText("تا", style = MaterialTheme.typography.labelMedium)
                        TextButton({ pick = Triple(wd, i, "end") }) { AutoText(Fa.clock(c.end), singleLine = true) }
                        OutlinedTextField(c.label, { t -> o = o.setClass(wd, i, c.copy(label = t.take(24))) }, Modifier.weight(1f), singleLine = true,
                            placeholder = { Text("اسم کلاس") })
                        IconButton({ o = o.copy(week = o.week + (wd to list.filterIndexed { j, _ -> j != i })) }) { Icon(Icons.Filled.Delete, "حذف کلاس") }
                    }
                    if (c.end <= c.start) AutoText("پایان باید بعد از شروع باشد", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
                TextButton({
                    val s0 = list.lastOrNull()?.end ?: (8 * 60)
                    o = o.copy(week = o.week + (wd to list + OnlineClass(s0, (s0 + 90).coerceAtMost(23 * 60 + 59))))
                }) { Icon(Icons.Filled.Add, null); Spacer(Modifier.width(4.dp)); AutoText(if (list.isEmpty()) "کلاس این روز" else "یک کلاس دیگر") }
            }
            Spacer(Modifier.height(8.dp))
            AutoText("تا کِی؟", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(o.untilDay == null, { o = o.copy(untilDay = null) }, { AutoText("تا وقتی خاموشش کنم", singleLine = true) })
                FilterChip(o.untilDay != null, { pickDate = true }, { AutoText(o.untilDay?.let { "تا ${Fa.date(it, withYear = false)}" } ?: "تا یک تاریخ", singleLine = true) })
            }
        }
        Spacer(Modifier.height(8.dp))
        GradientButton("ذخیره و چیدن دوباره‌ی برنامه", Modifier.fillMaxWidth(), enabled = o != saved) { onSave(o) }
    }
    pick?.let { (wd, i, which) ->
        val c = o.week[wd].orEmpty().getOrNull(i)
        if (c == null) pick = null else TimePickerDialog(if (which == "start") "شروع کلاس" else "پایان کلاس", if (which == "start") c.start else c.end, onDismiss = { pick = null }) { m ->
            pick = null
            o = o.setClass(wd, i, if (which == "start") c.copy(start = m) else c.copy(end = m))
        }
    }
    if (pickDate) JalaliDatePickerDialog(o.untilDay ?: (today + 7), minDay = today, onDismiss = { pickDate = false }) { d -> pickDate = false; o = o.copy(untilDay = d) }
}

private fun OnlineSchool.setClass(wd: Int, i: Int, c: OnlineClass): OnlineSchool =
    copy(week = week + (wd to week[wd].orEmpty().mapIndexed { j, x -> if (j == i) c else x }))
