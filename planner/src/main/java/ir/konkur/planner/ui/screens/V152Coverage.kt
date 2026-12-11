package ir.konkur.planner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.CoverageReport
import ir.konkur.planner.data.CoverageText
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.V14Card
import ir.konkur.planner.ui.components.v14Text2
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * v15.2 «وقت تا کنکور» — the plain, READ-ONLY coverage block (the user: «روشن بگو، قایم نکن»; no button, no nagging, shown once):
 * target vs what fits now for first read → short reviews → passes 2..4, the daily time the whole target needs (computed in the
 * background once per plan, cached), and the lessons that do not fit at his current time, by name with pages.
 */
@Composable
fun CoverageBlock(vm: MainViewModel, cov: CoverageReport, planAt: Long) {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("v152_cov"), android.content.Context.MODE_PRIVATE) }
    val settings by vm.settings.collectAsStateWithLifecycle()
    val current = remember(settings) { settings.dailyMinutes?.filter { it > 0 }?.takeIf { it.isNotEmpty() }?.let { l -> l.sum() / l.size } }
    var need by remember(planAt) { mutableStateOf(if (sp.getLong("at", -1) == planAt) sp.getInt("need", -2).let { if (it == -1) null else it } else -2) }
    // -2 = not computed for this plan yet → once, off the main thread (a few real plan runs), then cached until the next re-plan
    LaunchedEffect(planAt) {
        if (need != -2) return@LaunchedEffect
        val r = withContext(Dispatchers.Default) { runCatching {
            val inp = vm.repo.todayInput()
            ir.konkur.engine.Coverage.neededExtraMinutes(vm.repo.engine.planner, inp, vm.repo.data, current = cov)
        }.getOrElse { -3 } }
        need = r
        if (r != -3) sp.edit().putLong("at", planAt).putInt("need", r ?: -1).apply()
    }
    V14Card(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        Text("پوشش برنامه تا کنکور", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
        Text("فقط برای دیدن؛ ترتیب پر شدن: خواندن اول، مرورهای کوتاه، بعد خواندن دوم تا چهارم.", style = MaterialTheme.typography.bodySmall, color = v14Text2(),
            modifier = Modifier.padding(top = 2.dp, bottom = 6.dp))
        CoverageText.rows(cov).forEach { r ->
            Row(Modifier.fillMaxWidth().heightIn(min = 32.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(r.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text("هدف ${r.target}", style = MaterialTheme.typography.labelMedium, color = v14Text2())
                Spacer(Modifier.width(10.dp))
                Text("الان ${r.now}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = if (r.met) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        val n = need
        if (n != -3) Text(CoverageText.neededLine(if (n == -2) null else n, current, computing = n == -2), style = MaterialTheme.typography.bodySmall,
            color = v14Text2(), modifier = Modifier.padding(top = 8.dp))
        Text(CoverageText.unplacedHead(cov), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
        CoverageText.unplacedLines(cov).forEach { l ->
            Text("• $l", style = MaterialTheme.typography.bodySmall, color = v14Text2(), modifier = Modifier.padding(top = 2.dp))
        }
    }
}
