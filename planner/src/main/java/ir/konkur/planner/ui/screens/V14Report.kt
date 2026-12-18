package ir.konkur.planner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.planner.data.TestReportEntity
import ir.konkur.planner.data.TestReportRowEntity
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import ir.konkur.planner.v14.KonkurSubjects
import ir.konkur.planner.v14.ReportCard
import ir.konkur.planner.v14.V14Repo
import kotlinx.coroutines.launch

fun pctFa(p: Double) = ReportCard.label(p) { Fa.digits(it) }

/* ------------------------------------------------------------------ کارنامه‌ها (feature 1) */

@Composable
fun ReportCardsScreen(vm: MainViewModel, go: (String) -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val reports by vm.repo.db.v14().observeReports().collectAsStateWithLifecycle(null)
    val rows by vm.repo.db.v14().observeRows().collectAsStateWithLifecycle(emptyList())
    val coef = remember { V14Repo.coefficients(ctx) }
    val scope = rememberCoroutineScope()
    var askDelete by remember { mutableStateOf<TestReportEntity?>(null) }
    val byReport = remember(rows) { rows.groupBy { it.reportId } }
    fun rowsOf(r: TestReportEntity) = byReport[r.id].orEmpty().map { ReportCard.Row(it.subject, it.correct, it.wrong, it.blank) }
    Column(Modifier.fillMaxSize()) {
        V14Header("کارنامه‌ی آزمون‌ها", "درصد با نمره‌ی منفی و نمره‌ی وزنی", onBack)
        val list = reports
        if (list == null) { Box(Modifier.fillMaxWidth().padding(24.dp)) { Text("در حال خواندن…", color = v14Text2()) }; return@Column }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                val last = list.firstOrNull()
                val w = last?.let { ReportCard.weighted(rowsOf(it), coef) }
                V14Hero(w?.let { pctFa(it) } ?: "—", if (last == null) "هنوز کارنامه‌ای ثبت نشده" else "نمره‌ی وزنی آخرین آزمون (ضرایب ${KonkurSubjects.TABLE_YEAR})")
                Spacer(Modifier.height(12.dp))
                V14Button("ثبت کارنامه‌ی تازه", Modifier.fillMaxWidth(), Icons.Outlined.Add) { go("report_new") }
            }
            if (list.isEmpty()) item { V14Empty(Icons.Outlined.Assessment, "بعد از هر آزمون، درست و غلط و نزده‌ی هر درس را وارد کن تا روند هر درس را ببینی.") }
            else {
                item { TrendCard(list, ::rowsOf) }
                item { V14Section("آزمون‌ها") }
                items(list, key = { it.id }) { r ->
                    val rr = rowsOf(r)
                    V14Card(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(Fa.text(r.title), style = MaterialTheme.typography.titleMedium)
                                Text(Fa.dateWithWeekday(r.epochDay) + if (r.kind == "set") "، تست زمان‌دار" else "", style = MaterialTheme.typography.bodySmall, color = v14Text2())
                            }
                            V14IconButton(Icons.Outlined.DeleteOutline, "پاک کردن") { askDelete = r }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row {
                            Stat("درصد کل", pctFa(ReportCard.total(rr)), Modifier.weight(1f))
                            Stat("نمره‌ی وزنی", ReportCard.weighted(rr, coef)?.let { pctFa(it) } ?: "—", Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp)); V14Hairline()
                        rr.forEach { row ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(KonkurSubjects.fa(row.subject), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                Text("${Fa.digits(row.correct)} درست، ${Fa.digits(row.wrong)} غلط، ${Fa.digits(row.blank)} نزده", style = MaterialTheme.typography.bodySmall, color = v14Text2())
                                Spacer(Modifier.width(12.dp))
                                Text(pctFa(ReportCard.percent(row)), style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }
        }
    }
    askDelete?.let { r ->
        V14Confirm("این کارنامه پاک شود؟", "«${Fa.text(r.title)}» و درصدهایش پاک می‌شوند.", "پاک کن", onYes = { scope.launch { V14Repo.deleteReport(r.id) }; askDelete = null }) { askDelete = null }
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = v14Text2())
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TrendCard(list: List<TestReportEntity>, rowsOf: (TestReportEntity) -> List<ReportCard.Row>) {
    val present = remember(list) { KonkurSubjects.ALL.filter { s -> list.any { r -> rowsOf(r).any { it.subject == s.key && it.questions > 0 } } } }
    if (present.isEmpty()) return
    var sel by rememberSaveable { mutableStateOf(present.first().key) }
    val pts = remember(list, sel) { ReportCard.trend(list.map { it.epochDay to rowsOf(it) }, sel) }
    V14Card(Modifier.fillMaxWidth()) {
        Text("روند هر درس", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        V14ChipRow(present, present.firstOrNull { it.key == sel }, { it.fa }) { sel = it.key }
        Spacer(Modifier.height(8.dp))
        V14LineChart(pts.map { it.percent.toFloat() }, pts.map { Fa.date(it.day, withYear = false) })
        ReportCard.delta(pts)?.let { d ->
            val k = LocalK.current
            Text(if (d >= 0) "نسبت به آزمون قبل ${pctFa(d)} بهتر" else "نسبت به آزمون قبل ${pctFa(-d)} افت",
                color = if (d >= 0) k.success else k.danger, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

/* ------------------------------------------------------------------ ثبت کارنامه */

@Composable
fun ReportNewScreen(vm: MainViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val coef = remember { V14Repo.coefficients(ctx) }
    val scope = rememberCoroutineScope()
    var title by rememberSaveable { mutableStateOf("") }
    var daysAgo by rememberSaveable { mutableIntStateOf(0) }
    val vals = remember { mutableStateMapOf<String, Triple<String, String, String>>() }
    fun n(s: String) = s.trim().let { Fa.latinDigits(it) }.toIntOrNull() ?: 0
    val rows = KonkurSubjects.ALL.map { s -> val v = vals[s.key] ?: Triple("", "", ""); ReportCard.Row(s.key, n(v.first), n(v.second), n(v.third)) }
    val errors = rows.associate { it.subject to ReportCard.validate(it) }
    Column(Modifier.fillMaxSize()) {
        V14Header("ثبت کارنامه", "هر ۳ غلط، ۱ درست را خنثی می‌کند", onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            V14Input("نام آزمون", title, { title = it }, helper = "مثلاً «آزمون جمع‌بندی»")
            Spacer(Modifier.height(12.dp))
            V14Stepper("چند روز پیش بود؟", daysAgo, 0..60) { daysAgo = it }
            Text(Fa.dateWithWeekday(V14Repo.today() - daysAgo), style = MaterialTheme.typography.bodySmall, color = v14Text2())
            V14Section("درس‌ها")
            Text("درسی را که در آزمون نبود خالی بگذار.", style = MaterialTheme.typography.bodySmall, color = v14Text2())
            Spacer(Modifier.height(8.dp))
            KonkurSubjects.ALL.forEach { s ->
                val v = vals[s.key] ?: Triple("", "", "")
                val r = rows.first { it.subject == s.key }
                V14Card(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(s.fa, style = MaterialTheme.typography.titleMedium)
                            Text("ضریب ${Fa.digits(coef[s.key] ?: s.coef)}، ${Fa.digits(s.questions)} سؤال در کنکور", style = MaterialTheme.typography.bodySmall, color = v14Text2())
                        }
                        if (r.questions > 0) Text(pctFa(ReportCard.percent(r)), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        V14Input("درست", v.first, { vals[s.key] = v.copy(first = it.filter { c -> c.isDigit() }.take(3)) }, Modifier.weight(1f), number = true)
                        V14Input("غلط", v.second, { vals[s.key] = v.copy(second = it.filter { c -> c.isDigit() }.take(3)) }, Modifier.weight(1f), number = true)
                        V14Input("نزده", v.third, { vals[s.key] = v.copy(third = it.filter { c -> c.isDigit() }.take(3)) }, Modifier.weight(1f), number = true)
                    }
                    errors[s.key]?.let { Text(it, color = LocalK.current.danger, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp)) }
                }
            }
            val counted = rows.filter { it.questions > 0 }
            V14Card(Modifier.fillMaxWidth()) {
                Row {
                    Stat("درصد کل", if (counted.isEmpty()) "—" else pctFa(ReportCard.total(counted)), Modifier.weight(1f))
                    Stat("نمره‌ی وزنی", ReportCard.weighted(counted, coef)?.let { pctFa(it) } ?: "—", Modifier.weight(1f))
                }
                Text("نمره‌ی وزنی = میانگین درصدها با ضرایب ${KonkurSubjects.TABLE_YEAR} (در تنظیمات قابل تغییر). تراز نیست.", style = MaterialTheme.typography.bodySmall, color = v14Text2())
            }
            Spacer(Modifier.height(16.dp))
            V14Button("ذخیره‌ی کارنامه", Modifier.fillMaxWidth(), Icons.Outlined.Check, enabled = counted.isNotEmpty() && errors.values.all { it == null }) {
                scope.launch { V14Repo.saveReport(V14Repo.today() - daysAgo, title.trim(), "mock", counted); onBack() }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

/* ------------------------------------------------------------------ ضریب درس‌ها (feature 8: settings only) */

@Composable
fun CoefficientsScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val m = remember { mutableStateMapOf<String, Int>().apply { putAll(V14Repo.coefficients(ctx)) } }
    Column(Modifier.fillMaxSize()) {
        V14Header("ضریب درس‌ها", "ضرایب اختصاصی انسانی ${KonkurSubjects.TABLE_YEAR}", onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            V14Card(Modifier.fillMaxWidth()) {
                Text("این ضرایب در نمره‌ی وزنی کارنامه به کار می‌روند. جدول رسمی ۱۴۰۶ هنوز منتشر نشده و ارقام ۱۴۰۵ پیش‌فرض است؛ اگر عوض شد همین‌جا درستش کن.",
                    style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text("چیدن برنامه خودش از قبل به درس‌های پرضریب وقت بیشتری می‌دهد؛ این صفحه فعلاً روی چیدن برنامه اثری ندارد و فقط ذخیره می‌شود.",
                    style = MaterialTheme.typography.bodySmall, color = v14Text2())
            }
            Spacer(Modifier.height(12.dp))
            V14Card(Modifier.fillMaxWidth(), padding = 12.dp) {
                KonkurSubjects.ALL.forEachIndexed { i, s ->
                    V14Stepper("${s.fa} (${Fa.digits(s.questions)} سؤال)", m[s.key] ?: s.coef, 0..20) { m[s.key] = it; V14Repo.saveCoefficients(ctx, m) }
                    if (i < KonkurSubjects.ALL.lastIndex) V14Hairline()
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("جمع ضرایب: ${Fa.digits(m.values.sum())}", style = MaterialTheme.typography.bodyMedium, color = v14Text2())
            Spacer(Modifier.height(12.dp))
            V14Button("برگرداندن به ${KonkurSubjects.TABLE_YEAR}", Modifier.fillMaxWidth(), secondary = true) {
                V14Repo.resetCoefficients(ctx); m.clear(); m.putAll(KonkurSubjects.DEFAULT_COEF)
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

/** dialog in the kit's style: radius 16, title 17/600, one primary + one ghost */
@Composable
fun V14Confirm(title: String, text: String, yes: String, onYes: () -> Unit, onNo: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onNo) {
        Column(Modifier.fillMaxWidth().clip16().padding(20.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium, color = v14Text2())
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                V14Ghost("نه", color = v14Text2(), onClick = onNo); Spacer(Modifier.width(8.dp)); V14Button(yes, onClick = onYes)
            }
        }
    }
}

@Composable
fun Modifier.clip16(): Modifier = this.then(Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
    .background(MaterialTheme.colorScheme.surface))
