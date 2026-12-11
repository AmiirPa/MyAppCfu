package ir.konkur.planner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.konkur.engine.Fa
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.data.V5Feas
import ir.konkur.planner.ui.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** v8b (audit 1–4): «چقدر جا می‌شود؟» — one pass of content vs. the time the plan really has, from the last full re-plan */
@Composable
fun FeasibilityScreen(onBack: () -> Unit) {
    val f by produceState<V5Feas?>(null) { value = withContext(Dispatchers.IO) { KonkurApp.repo.v5Summary()?.feasibility } }
    SettingsPage("چقدر جا می‌شود؟", onBack, "حساب واقعی وقت تا کنکور") { FeasibilityContent(f) }
}

@Composable
fun ColumnScope.FeasibilityContent(f: V5Feas?) {
    if (f == null) {
        Text("بعد از ساختن برنامه این حساب اینجا می‌آید", style = MaterialTheme.typography.bodyMedium)
        return
    }
    val h = { m: Int -> Fa.digits(Math.round(m / 60.0).toInt()) }
    KCard(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(f.lines.firstOrNull() ?: "", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FeasBox("یک دور کامل", "${h(f.contentMinutes)} ساعت", Modifier.weight(1f))
        FeasBox("وقت تا کنکور", "${h(f.capacityMinutes)} ساعت", Modifier.weight(1f))
        FeasBox("روز مانده", Fa.digits(f.daysLeft), Modifier.weight(1f))
    }
    SectionCard(title = "توضیح ساده", icon = Icons.Filled.Schedule) {
        f.lines.drop(1).forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp)) }
    }
}

@Composable
private fun FeasBox(label: String, value: String, m: Modifier) {
    KCard(m) {
        Text(value, style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
