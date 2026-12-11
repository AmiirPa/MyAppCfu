package ir.konkur.planner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ir.konkur.engine.Fa
import ir.konkur.planner.notify.WakeBed
import ir.konkur.planner.notify.WakePlan
import ir.konkur.planner.ui.components.AutoText
import ir.konkur.planner.ui.components.SectionCard
import ir.konkur.planner.ui.components.Stepper
import ir.konkur.planner.ui.components.SwitchRow

/** v7: زنگ بیداری و اعلان خواب — toggles, آرام / شدید modes, offset; times follow the plan's sleep window */
@Composable
fun WakeBedScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var s by remember { mutableStateOf(WakeBed.settings(ctx)) }
    fun upd(n: WakePlan.Settings) { s = n; WakeBed.save(ctx, n) }
    @Composable fun ModeRow(cur: String, on: (String) -> Unit) = Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(cur == WakePlan.CALM, { on(WakePlan.CALM) }, { AutoText("آرام", singleLine = true) })
        FilterChip(cur == WakePlan.STRONG, { on(WakePlan.STRONG) }, { AutoText("شدید", singleLine = true) })
    }
    SettingsPage("زنگ بیداری و خواب", onBack, subtitle = "ساعت‌ها از برنامه‌ی خواب") {
        SectionCard(title = "زنگ بیداری") {
            SwitchRow("زنگ بیداری", "روی صفحه‌ی قفل، با صدای زنگ", s.wakeOn) { upd(s.copy(wakeOn = it)) }
            ModeRow(s.wakeMode) { upd(s.copy(wakeMode = it)) }
            Text(if (s.wakeMode == WakePlan.STRONG) "صدای بلند، لرزش قوی، یک بار تعویق، برای خاموش کردن ۳ ثانیه نگه دار"
                 else "صدای آرام که کم‌کم بلند می‌شه، لرزش ملایم، تا ۲ بار تعویق",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Stepper("تعویق", s.snoozeMinutes, 3..10, 1, { "${Fa.digits(it)} دقیقه" }) { upd(s.copy(snoozeMinutes = it)) }
        }
        Spacer(Modifier.height(10.dp))
        SectionCard(title = "اعلان خواب") {
            SwitchRow("آماده شدن برای خواب", "اولین جلسه‌ی فردا هم نوشته می‌شه", s.bedOn) { upd(s.copy(bedOn = it)) }
            ModeRow(s.bedMode) { upd(s.copy(bedMode = it)) }
            Text(if (s.bedMode == WakePlan.STRONG) "اعلان با صدا قبل از خواب، و یادآوری دوم سر ساعت خواب"
                 else "یک اعلان بی‌صدا قبل از خواب",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Stepper("چند دقیقه قبل از خواب", s.bedOffset, 10..60, 5, { "${Fa.digits(it)} دقیقه" }) { upd(s.copy(bedOffset = it)) }
        }
    }
}
