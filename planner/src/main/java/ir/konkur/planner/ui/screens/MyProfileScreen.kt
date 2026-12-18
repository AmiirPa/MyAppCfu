package ir.konkur.planner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.engine.HomeCity
import ir.konkur.engine.IranCities
import ir.konkur.engine.OnlineClass
import ir.konkur.engine.OnlineSchool
import ir.konkur.engine.Target
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK

/**
 * v58.1 «پروفایل من»: everything personal the planner uses, typed or chosen by the student — nothing is built in.
 *  - name (optional), goal (کنکور / فرهنگیان / هر دو),
 *  - «کلاس‌های شاد»: online school on / off and the class times and lesson of each weekday,
 *  - home city (list of province centres, or typed by hand) → prayer times; one on / off switch (off by default) that keeps them free.
 * Custom design kit components (V14 kit): hairline borders, radius 8–12, one accent, RTL. One save, one re-plan.
 */
@Composable
fun MyProfileScreen(vm: MainViewModel, onBack: () -> Unit) {
    val prof by vm.profile.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        V14Header("پروفایل من", "فقط چیزهایی که خودت می‌نویسی یا انتخاب می‌کنی", onBack)
        val p0 = prof
        val a0 = app
        if (p0 == null || a0 == null) { Box(Modifier.fillMaxWidth().padding(24.dp)) { Text("در حال خواندن…", color = v14Text2()) }; return@Column }
        var name by remember(p0.name) { mutableStateOf(p0.name) }
        var target by remember(p0.target) { mutableStateOf(p0.target) }
        var city by remember(p0.homeCity) { mutableStateOf(p0.homeCity) }
        var prayer by remember(settings.prayerSlots) { mutableStateOf(settings.prayerSlots) }
        var online by remember(a0.onlineSchool) { mutableStateOf(a0.onlineSchool) }
        var justSaved by remember { mutableStateOf(false) }
        val shadErrors = online.enabled && online.week.values.flatten().any { it.end <= it.start }
        val changed = name.trim() != p0.name || target != p0.target || city != p0.homeCity || prayer != settings.prayerSlots || online != a0.onlineSchool
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 96.dp)) {
            V14Section("اسم")
            V14Input("اسمت", name, { name = it.take(40); justSaved = false }, Modifier.fillMaxWidth(), helper = "اختیاری؛ فقط روی همین گوشی می‌ماند")

            V14Section("هدف")
            V14ChipRow(Target.entries.toList(), target, { it.fa }) { target = it; justSaved = false }

            V14Section("کلاس‌های شاد")
            ShadEditor(online) { online = it; justSaved = false }

            V14Section("شهر")
            CityPicker(city) { city = it; justSaved = false }
            Spacer(Modifier.height(12.dp))
            // v58.1: one on / off switch, off unless the student turns it on (settings.prayerSlots defaults to false)
            V14Card(Modifier.fillMaxWidth(), onClick = { prayer = !prayer; justSaved = false }, padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("وقت نماز خالی بماند", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(if (prayer) "روشن: سر وقت نمازهای صبح (اگر بیداری)، ظهر و عصر، مغرب و عشا، با ساعت شهر خودت، ۱۵ دقیقه درسی گذاشته نمی‌شود."
                             else "خاموش: برنامه کاری به وقت نماز ندارد.",
                            style = MaterialTheme.typography.bodySmall, color = v14Text2())
                    }
                    Spacer(Modifier.width(12.dp))
                    ClearSwitch(prayer) { prayer = it; justSaved = false }
                }
            }

            Spacer(Modifier.height(20.dp))
            V14Button("ذخیره", Modifier.fillMaxWidth(), enabled = changed && !shadErrors) {
                vm.saveMyProfile(p0.copy(name = name.trim(), target = target, homeCity = city), prayer, online.cleaned())
                justSaved = true
            }
            if (shadErrors) Text("ساعت پایان هر کلاس باید بعد از شروعش باشد.", style = MaterialTheme.typography.bodySmall, color = LocalK.current.danger,
                modifier = Modifier.padding(top = 6.dp))
            if (justSaved && !changed) Text("ذخیره شد؛ برنامه با همین‌ها دوباره چیده می‌شود.", style = MaterialTheme.typography.bodySmall, color = v14Text2(),
                modifier = Modifier.padding(top = 6.dp))
        }
    }
}

/** classes with a valid range only, sorted; empty days dropped */
private fun OnlineSchool.cleaned(): OnlineSchool =
    copy(week = week.mapValues { (_, l) -> l.filter { it.end > it.start }.sortedBy { it.start } }.filterValues { it.isNotEmpty() })

/** «۸:۳۰» / «8.30» / «۸» → minute of day; null when it is not a time */
internal fun parseClock(s: String): Int? {
    val t = Fa.toLatinDigits(s).trim().replace('٫', ':').replace('.', ':').replace('/', ':')
    if (t.isEmpty()) return null
    val parts = t.split(':').map { it.trim() }
    val h = parts.getOrNull(0)?.toIntOrNull() ?: return null
    val m = if (parts.size > 1 && parts[1].isNotEmpty()) parts[1].toIntOrNull() ?: return null else 0
    if (h !in 0..23 || m !in 0..59 || parts.size > 2) return null
    return h * 60 + m
}

@Composable
private fun ShadEditor(o: OnlineSchool, onChange: (OnlineSchool) -> Unit) {
    V14ChipRow(listOf(true, false), o.enabled, { if (it) "مدرسه غیرحضوری است (شاد)" else "کلاس شاد ندارم" }) { onChange(o.copy(enabled = it)) }
    if (!o.enabled) return
    Text("ساعت کلاس‌ها پر می‌ماند و رفت‌وآمد حساب نمی‌شود؛ بقیه‌ی ساعت مدرسه وقت عادی برنامه است.", style = MaterialTheme.typography.bodySmall, color = v14Text2(),
        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp))
    for (wd in 1..7) {
        val list = o.week[wd].orEmpty()
        Spacer(Modifier.height(8.dp))
        V14Card(Modifier.fillMaxWidth(), padding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(WEEKDAYS_FA[wd - 1], Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                V14Ghost(if (list.isEmpty()) "افزودن کلاس" else "یک کلاس دیگر") {
                    val s0 = list.lastOrNull()?.end ?: (8 * 60)
                    onChange(o.copy(week = o.week + (wd to list + OnlineClass(s0, (s0 + 90).coerceAtMost(23 * 60 + 59)))))
                }
            }
            list.forEachIndexed { i, c ->
                if (i > 0) V14Hairline(Modifier.padding(vertical = 6.dp))
                ClassRow(c, { nc -> onChange(o.copy(week = o.week + (wd to list.mapIndexed { j, x -> if (j == i) nc else x }))) }) {
                    onChange(o.copy(week = o.week + (wd to list.filterIndexed { j, _ -> j != i })))
                }
            }
        }
    }
}

@Composable
private fun ClassRow(c: OnlineClass, onChange: (OnlineClass) -> Unit, onRemove: () -> Unit) {
    var st by remember(c.start) { mutableStateOf(Fa.clock(c.start)) }
    var en by remember(c.end) { mutableStateOf(Fa.clock(c.end)) }
    val stBad = parseClock(st) == null
    val enBad = parseClock(en) == null
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            V14Input("شروع", st, { v -> st = v; parseClock(v)?.let { onChange(c.copy(start = it)) } }, Modifier.weight(1f),
                error = if (stBad) "مثل ۸:۳۰" else null)
            V14Input("پایان", en, { v -> en = v; parseClock(v)?.let { onChange(c.copy(end = it)) } }, Modifier.weight(1f),
                error = if (enBad) "مثل ۱۰:۰۰" else if (c.end <= c.start) "بعد از شروع" else null)
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            V14Input("درس این کلاس", c.label, { onChange(c.copy(label = it.take(24))) }, Modifier.weight(1f), helper = "اختیاری، مثل عربی")
            V14Ghost("حذف", color = LocalK.current.danger, onClick = onRemove)
        }
    }
}

@Composable
private fun CityPicker(city: HomeCity?, onPick: (HomeCity?) -> Unit) {
    var q by remember { mutableStateOf("") }
    var byHand by remember { mutableStateOf(false) }
    Text(city?.let { "شهر تو: ${it.name}" } ?: "هنوز شهری انتخاب نکرده‌ای؛ تا آن موقع وقت نماز با ساعت تهران حساب می‌شود.",
        fontSize = 14.sp, fontWeight = if (city != null) FontWeight.SemiBold else FontWeight.Normal,
        color = if (city != null) MaterialTheme.colorScheme.onSurface else v14Text2())
    Spacer(Modifier.height(8.dp))
    V14Input("جست‌وجوی شهر", q, { q = it.take(20) }, Modifier.fillMaxWidth())
    Spacer(Modifier.height(4.dp))
    val found = remember(q) { IranCities.search(q) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        found.forEach { c -> V14Chip(c.name, city == c) { onPick(c) } }
    }
    if (found.isEmpty()) Text("در فهرست نیست؛ می‌توانی خودت بنویسی.", style = MaterialTheme.typography.bodySmall, color = v14Text2())
    V14Ghost(if (byHand) "بستن" else "شهرم در فهرست نیست") { byHand = !byHand }
    if (byHand) HandTypedCity(onPick)
}

@Composable
private fun HandTypedCity(onPick: (HomeCity) -> Unit) {
    var name by remember { mutableStateOf("") }
    var lat by remember { mutableStateOf("") }
    var lng by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    fun num(s: String) = Fa.toLatinDigits(s).trim().replace('٫', '.').replace('/', '.').toDoubleOrNull()
    V14Card(Modifier.fillMaxWidth(), padding = 12.dp) {
        Text("عرض و طول جغرافیایی شهرت را از نقشه بردار (مثلاً ۳۸٫۰۸ و ۴۶٫۲۹).", style = MaterialTheme.typography.bodySmall, color = v14Text2())
        Spacer(Modifier.height(6.dp))
        V14Input("اسم شهر", name, { name = it.take(30); err = null }, Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            V14Input("عرض (شمالی)", lat, { lat = it.take(10); err = null }, Modifier.weight(1f))
            V14Input("طول (شرقی)", lng, { lng = it.take(10); err = null }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        V14Button("همین شهر", Modifier.fillMaxWidth(), secondary = true) {
            val la = num(lat); val ln = num(lng)
            err = when {
                name.isBlank() -> "اسم شهر را بنویس"
                !IranCities.validHandTyped(la, ln) -> "عددها درست نیست؛ عرض بین ۲۴ و ۴۰ و طول بین ۴۳ و ۶۴ است"
                else -> null
            }
            if (err == null) onPick(HomeCity(name.trim(), la!!, ln!!))
        }
        err?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = LocalK.current.danger, modifier = Modifier.padding(top = 4.dp)) }
    }
}
