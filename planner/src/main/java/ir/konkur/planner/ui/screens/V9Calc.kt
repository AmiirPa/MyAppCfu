package ir.konkur.planner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.*
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.konkur.engine.Fa
import ir.konkur.engine.PlanStats
import ir.konkur.planner.data.V9CalcSubject
import ir.konkur.planner.data.V9CalcSum
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*

/**
 * v9 row 55 «محاسبات»: the plan's own numbers in plain words. Every value is a field the ENGINE returned with the
 * current plan — PlanStats and PlanBreakdown (PlanResult.breakdown, the same object Planner.breakdown(input) returns and
 * the planner fits the passes with), stored with every re-plan (V5Summary.calc) → the screen is live; the app only formats.
 */
object CalcLines {
    data class Line(val label: String, val value: String)

    /** «۱۲۰ صفحه × ۴٫۵ دقیقه» — the engine's own minutes per page, one decimal, Persian digits */
    fun perPage(x: Double): String = Fa.digits(if (x == Math.floor(x)) x.toInt().toString() else "%.1f".format(java.util.Locale.US, x).replace('.', '٫'))

    fun breakdown(b: V9CalcSum): List<Line> {
        val out = mutableListOf<Line>()
        out += Line("روزهای مانده تا کنکور", Fa.digits(b.days))
        out += Line("وقت درس در خونه", Fa.hours(b.homeMinutes))
        if (b.inClassMinutes > 0) out += Line("وقت درس سر کلاس", Fa.hours(b.inClassMinutes))
        out += Line("وقت برای دورها", Fa.hours(b.passCapacity))
        out += Line("وقت مرور، تمرین و تست روزانه", Fa.hours(b.reviewReserve))
        b.passNeed.forEachIndexed { i, m -> if (m > 0) out += Line("دور ${Fa.digits(i + 1)} لازم داره", Fa.hours(m)) }
        if (b.reviewNeed > 0) out += Line("مرورهای چندروز بعد لازم داره", Fa.hours(b.reviewNeed))
        if (b.nahaeiNeed > 0) out += Line("کار مخصوص امتحان نهایی", Fa.hours(b.nahaeiNeed))
        if (b.reservedLaterPasses > 0) out += Line("از اول کنار گذاشته برای دورهای بعد", Fa.hours(b.reservedLaterPasses))
        out += Line("سهم دور اول از وقت", ir.konkur.planner.ui.components.Pct.of(b.pass1TimeShare))
        out += Line("دورهای کامل تا کنکور", Fa.digits(b.passesFit))
        out += Line("دورهای کامل تا امتحان نهایی", Fa.digits(b.passesFitByFinals))
        if (b.goal > 0) out += Line("هدفت", "${Fa.digits(b.goal)} دور")
        b.perDayForPasses.forEachIndexed { i, m -> if (m > 0) out += Line("برای ${Fa.digits(i + 1)} دور کامل هر روز لازمه", Fa.duration(m)) }
        return out
    }

    /** one subject's pass-1 math: pages × minutes per page = reading, plus videos, tests, analysis … = total */
    fun subject(s: V9CalcSubject): List<Line> {
        val out = mutableListOf<Line>()
        if (s.pages > 0) out += Line("${Fa.digits(s.pages)} صفحه × ${perPage(s.minPerPage)} دقیقه", Fa.duration(s.readingMinutes))
        if (s.videoMinutes > 0) out += Line("فیلم آموزشی", Fa.duration(s.videoMinutes))
        if (s.foundationMinutes > 0) out += Line("پایه", Fa.duration(s.foundationMinutes))
        if (s.testMinutes > 0) out += Line("${Fa.digits(s.tests)} تست", Fa.duration(s.testMinutes))
        if (s.analysisMinutes > 0) out += Line("بررسی تست‌ها", Fa.duration(s.analysisMinutes))
        if (s.tashrihiMinutes > 0) out += Line("تشریحی", Fa.duration(s.tashrihiMinutes))
        if (s.otherMinutes > 0) out += Line("کارهای دیگه", Fa.duration(s.otherMinutes))
        out += Line("جمع دور اول", Fa.duration(s.total))
        return out
    }

    fun of(s: PlanStats): List<Line> {
        val out = mutableListOf<Line>()
        out += Line("وقت درس از امروز تا کنکور", Fa.hours(s.capacityMinutes))
        out += Line("روزهای درس", Fa.digits(s.days))
        if (s.plannedPerDay > 0) out += Line("برنامه‌ی هر روز به‌طور میانگین", Fa.duration(s.plannedPerDay))
        if (s.onePassPerDay > 0) out += Line("برای یک دور کامل هر روز لازمه", Fa.duration(s.onePassPerDay))
        if (s.threePassPerDay > 0) out += Line("برای سه دور کامل هر روز لازمه", Fa.duration(s.threePassPerDay))
        s.perDayForPasses.forEachIndexed { i, m -> if (m > 0 && i != 0 && i != 2) out += Line("برای ${Fa.digits(i + 1)} دور هر روز لازمه", Fa.duration(m)) }
        s.passShares.forEachIndexed { i, sh -> out += Line("دور ${Fa.digits(i + 1)}: چقدرش تا کنکور جا شده", ir.konkur.planner.ui.components.Pct.of(sh)) }
        if (s.lessonsTotal > 0) out += Line("درس‌هایی که دور اولشون کامل چیده شده", "${Fa.digits(s.lessonsFull)} از ${Fa.digits(s.lessonsTotal)}")
        if (s.pass1LeftMinutes > 0) out += Line("از دور اول که جا نشده", Fa.duration(s.pass1LeftMinutes))
        out += Line("چند دور کامل جا می‌شه", Fa.digits(s.passesFit))
        if (s.passGoal > 0) out += Line("هدفت", "${Fa.digits(s.passGoal)} دور")
        return out
    }
}

@Composable
fun CalcScreen(vm: MainViewModel, onBack: () -> Unit) {
    LaunchedEffect(vm.planVersion) { vm.loadMeta() }
    val metaS by vm.meta.collectAsStateWithLifecycle()
    val v5S by vm.v5.collectAsStateWithLifecycle()
    val stats = metaS?.stats
    val calc = v5S?.calc
    SettingsPage("محاسبات", onBack, "عددها همونایی‌ان که برنامه باهاشون چیده شده") { CalcContent(stats, calc) }
}

@Composable
fun CalcContent(stats: PlanStats?, calc: V9CalcSum? = null) {
    if (stats == null) { EmptyState(Icons.Filled.Calculate, "هنوز برنامه‌ای چیده نشده", "بعد از چیدن برنامه، عددها اینجا میاد."); return }
    SectionCard(title = "وقت و دورها", icon = Icons.Filled.Calculate) {
        CalcLines.of(stats).forEach { l ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(l.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.width(8.dp))
                AutoText(l.value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, singleLine = true)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }
    }
    if (calc == null) return
    Spacer(Modifier.height(12.dp))
    SectionCard(title = "حساب‌وکتاب کامل", icon = Icons.Filled.Calculate) { calc.lines.forEach { Text(it, Modifier.padding(vertical = 3.dp), style = MaterialTheme.typography.bodyMedium) }
        Spacer(Modifier.height(6.dp)); CalcRows(CalcLines.breakdown(calc)) }
    calc.pass1.filter { it.total > 0 }.forEach { sub ->
        Spacer(Modifier.height(12.dp))
        SectionCard(title = "دور اول ${sub.title}", icon = Icons.Filled.Calculate) { CalcRows(CalcLines.subject(sub)) }
    }
}

@Composable
private fun CalcRows(lines: List<CalcLines.Line>) {
    lines.forEach { l ->
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(l.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.width(8.dp))
            AutoText(l.value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, singleLine = true)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }
}
