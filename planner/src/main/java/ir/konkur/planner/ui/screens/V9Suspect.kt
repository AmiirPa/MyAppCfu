package ir.konkur.planner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.*
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.konkur.engine.Fa
import ir.konkur.planner.data.BlockEntity
import ir.konkur.planner.data.ReportGate
import ir.konkur.planner.data.SuspectStore
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.AutoText
import ir.konkur.planner.ui.components.IconBadge
import ir.konkur.planner.ui.components.GradientButton
import ir.konkur.planner.ui.theme.LocalK
import ir.konkur.planner.ui.theme.ink

/**
 * v9 row 43: «ثبت مشکوک» sheet. «خواندم» came much sooner than the block's time allows, so nothing was counted. The
 * student types the real minutes: ≥ 70 % of the planned time = full credit, less = partial, proportional.
 */
@Composable
fun SuspectSheet(vm: MainViewModel, b: BlockEntity, onDone: () -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDone, sheetState = state, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        SuspectPanel(vm, b, Modifier.padding(horizontal = 18.dp).padding(bottom = 24.dp), onDone)
    }
}

@Composable
fun SuspectPanel(vm: MainViewModel, b: BlockEntity, modifier: Modifier, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val mark = remember(b.id, SuspectStore.version) { SuspectStore.get(ctx, b.id) }
    val elapsed = remember(b.id) { vm.repo.elapsedOf(b).first }
    SuspectContent(blockName(vm, b), b.minutes, elapsed, mark?.let { SuspectStore.why(it) }, modifier,
        onMinutes = { m -> vm.answerSuspect(b.id, m); onDone() })
}

/** stateless (screenshots): [elapsed] = minutes since the block really started */
@Composable
fun SuspectContent(title: String, planned: Int, elapsed: Int, why: String?, modifier: Modifier = Modifier, onMinutes: (Int) -> Unit) {
    val k = LocalK.current
    var text by remember { mutableStateOf("") }
    val cap = elapsed.coerceAtLeast(0)
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Filled.ReportProblem, color = androidx.compose.ui.graphics.Color(0xFFBF360C), size = 34.dp)  // v9 row 57
            Spacer(Modifier.width(8.dp))
            AutoText(ReportGate.LABEL, style = MaterialTheme.typography.titleLarge, color = k.warning.ink())
        }
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
        Text(why ?: "از شروع این جلسه فقط ${Fa.duration(cap)} گذشته، برنامه‌اش ${Fa.duration(planned)} است",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
        Text("برای همین فعلاً «خواندم» حساب نشد. واقعاً چند دقیقه خوندی؟", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 10.dp))
        Spacer(Modifier.height(10.dp))
        // quick answers: only values that can be true (never more than the time that has passed)
        val quick = listOf(cap / 4, cap / 2, cap).filter { it > 0 }.distinct()
        if (quick.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quick.forEach { m -> FilledTonalButton({ onMinutes(m) }, Modifier.weight(1f).height(48.dp)) { AutoText("${Fa.digits(m)} دقیقه", singleLine = true) } }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(text, { t -> text = t.filter { it.isDigit() }.take(3) }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("دقیقه‌ی واقعی") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            supportingText = { Text("اگه ${Fa.duration((planned * ReportGate.FULL_SHARE).toInt())} یا بیشتر خوندی کامل حساب می‌شه، کمتر از اون به همون نسبت") })
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val v = Fa.latinDigits(text).toIntOrNull()
            GradientButton("ثبت", Modifier.weight(1f), Icons.Filled.Check, enabled = v != null) { v?.let(onMinutes) }
            OutlinedButton({ onMinutes(0) }, Modifier.height(56.dp)) { Icon(Icons.Filled.Close, null); Spacer(Modifier.width(4.dp)); AutoText("نخواندم") }
        }
    }
}
