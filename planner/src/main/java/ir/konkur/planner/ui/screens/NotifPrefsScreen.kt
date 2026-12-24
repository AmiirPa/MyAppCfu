package ir.konkur.planner.ui.screens

import android.widget.FrameLayout
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.planner.notify.FontPick
import ir.konkur.planner.notify.NotifCard
import ir.konkur.planner.notify.NotifLayoutViews
import ir.konkur.planner.notify.NotifPrefs
import ir.konkur.planner.notify.NotifPrefsStore
import ir.konkur.planner.notify.Notifications
import ir.konkur.planner.notify.Ongoing
import ir.konkur.planner.notify.SessionCard
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * MyAppCfu 2026-12-22 (the user: «برای هر چیزی تنظیمات بزار»): «تنظیمات اعلان» — the layout model of the session notification
 * (چهار بخشی / یک خطی / شمارش بزرگ / ساده / سفارشی with each part's show, row, order and alignment), font and size, icon,
 * colour, which notifications come at all, the reminder lead time, sound / vibration / silence per type, lock screen,
 * heads-up, the persistent card, buttons and the live countdown — with a live preview drawn by the same code as the real
 * notification ([NotifLayoutViews]). Every change applies to the notification on screen at once.
 */
@Composable
fun NotifPrefsScreen(vm: MainViewModel, onBack: () -> Unit, go: (String) -> Unit) {
    val ctx = LocalContext.current
    val appS by vm.appPrefs.collectAsStateWithLifecycle()
    val a = appS ?: return
    val scope = rememberCoroutineScope()
    var p by remember { mutableStateOf(NotifPrefsStore.get(ctx)) }
    var sample by remember { mutableStateOf(SessionCard.State.RUNNING) }
    fun save(n: NotifPrefs) {
        p = n; NotifPrefsStore.set(ctx, n)
        scope.launch(Dispatchers.IO) { runCatching { if (!Notifications.repostShown(ctx)) Ongoing.update(ctx, force = true) } }
    }

    SettingsPage("تنظیمات اعلان", onBack, "شکل، متن، صدا و رفتار هر اعلان") {
        // ───── preview ─────
        SectionCard(title = "پیش‌نمایش", icon = Icons.Filled.Visibility) {
            ChoiceChips(listOf(SessionCard.State.BEFORE, SessionCard.State.RUNNING, SessionCard.State.ENDED, null), sample, { s ->
                when (s) { SessionCard.State.BEFORE -> "قبل از جلسه"; SessionCard.State.RUNNING -> "در حال خواندن"; SessionCard.State.ENDED -> "پایان جلسه"; else -> "استراحت" }
            }) { sample = it ?: SessionCard.State.DUE }
            Spacer(Modifier.height(8.dp))
            NotifPreview(sampleCard(sample), p, vm)
        }
        Spacer(Modifier.height(12.dp))

        // ───── layout ─────
        SectionCard(title = "مدل چیدمان", icon = Icons.Filled.Dashboard) {
            ChoiceChips(NotifPrefs.Layout.entries.toList(), p.layout, { it.fa }) { save(p.copy(layout = it)) }
            Text(p.layout.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
            if (p.layout == NotifPrefs.Layout.CUSTOM) {
                Spacer(Modifier.height(8.dp))
                val parts = NotifPrefs.normalized(p.custom)
                parts.forEachIndexed { i, s ->
                    fun upd(n: NotifPrefs.PartSpec) = save(p.copy(custom = parts.toMutableList().also { it[i] = n }))
                    HorizontalDivider(Modifier.padding(vertical = 6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AutoText(s.part.fa, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                        IconButton({ if (i > 0) save(p.copy(custom = parts.toMutableList().also { l -> l.add(i - 1, l.removeAt(i)) })) }, enabled = i > 0) { Icon(Icons.Filled.KeyboardArrowUp, "بالاتر") }
                        IconButton({ if (i < parts.lastIndex) save(p.copy(custom = parts.toMutableList().also { l -> l.add(i + 1, l.removeAt(i)) })) }, enabled = i < parts.lastIndex) { Icon(Icons.Filled.KeyboardArrowDown, "پایین‌تر") }
                    }
                    SwitchRow("نشان بده", null, s.show) { upd(s.copy(show = it)) }
                    if (s.show) {
                        ChoiceChips(listOf(0, 1), s.row, { if (it == 0) "خط جدا بالا" else "ردیف پایین" }) { upd(s.copy(row = it)) }
                        Spacer(Modifier.height(4.dp))
                        ChoiceChips(NotifPrefs.Align.entries.toList(), s.align, { it.fa }) { upd(s.copy(align = it)) }
                        if (s.part == NotifPrefs.Part.LEFT || s.part == NotifPrefs.Part.NAME) SwitchRow("بزرگ", null, s.big) { upd(s.copy(big = it)) }
                    }
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 6.dp))
            SwitchRow("تایم جلسه به‌صورت بازه", "«۱۶:۴۵ تا ۱۷:۱۰» به‌جای «۲۵ دقیقه»", p.lengthAsRange) { save(p.copy(lengthAsRange = it)) }
            SwitchRow("شمارش زنده‌ی زمان مانده", "خاموش: فقط ساعت پایان «تا ۱۷:۱۰»", p.countdown) { save(p.copy(countdown = it)) }
        }
        Spacer(Modifier.height(12.dp))

        // ───── font, size, icon, colour ─────
        SectionCard(title = "فونت، اندازه، آیکون و رنگ", icon = Icons.Filled.TextFields) {
            val fonts = listOf("app" to "مثل برنامه", "system" to "فونت گوشی") + FontPick.BUNDLED
            Text("فونت", style = MaterialTheme.typography.labelLarge)
            ChoiceChips(fonts.map { it.first }, p.font, { id -> fonts.firstOrNull { it.first == id }?.second ?: id }) { save(p.copy(font = it)) }
            Spacer(Modifier.height(8.dp))
            Text("اندازه‌ی متن", style = MaterialTheme.typography.labelLarge)
            ChoiceChips(listOf(0, 1, 2), p.size, { NotifPrefs.SIZES[it] }) { save(p.copy(size = it)) }
            Spacer(Modifier.height(8.dp))
            Text("آیکون", style = MaterialTheme.typography.labelLarge)
            ChoiceChips(NotifPrefs.ICONS.map { it.first }, p.icon, { id -> NotifPrefs.ICONS.first { it.first == id }.second }) { save(p.copy(icon = it)) }
            Spacer(Modifier.height(8.dp))
            Text("رنگ", style = MaterialTheme.typography.labelLarge)
            ChoiceChips(NotifPrefs.COLORS.map { it.first }, p.color, { id -> NotifPrefs.COLORS.first { it.first == id }.second }) { save(p.copy(color = it)) }
        }
        Spacer(Modifier.height(12.dp))

        // ───── behaviour ─────
        SectionCard(title = "رفتار", icon = Icons.Filled.Tune) {
            SwitchRow("بالا آمدن روی صفحه", "خاموش: اعلان بی‌سروصدا در نوار اعلان‌ها می‌آید (صدای انتخابی پخش می‌شود)", p.headsUp) { save(p.copy(headsUp = it)) }
            SwitchRow("اعلان ثابت در طول جلسه", "جلسه‌ی فعلی یا استراحت تا وقتی تمام شود", a.ongoingNotification) { on -> vm.updateApp { it.copy(ongoingNotification = on) } }
            Stepper("یادآوری قبل از شروع", a.notifyBefore, 0..30, 5, { if (it == 0) "خاموش" else "${Fa.digits(it)} دقیقه" }) { v -> vm.updateApp { it.copy(notifyBefore = v) } }
            Text("دکمه‌ها", style = MaterialTheme.typography.labelLarge)
            ChoiceChips(NotifPrefs.BUTTONS.map { it.first }, p.buttons, { id -> NotifPrefs.BUTTONS.first { it.first == id }.second }) { save(p.copy(buttons = it)) }
            Spacer(Modifier.height(8.dp))
            Text("صفحه‌ی قفل", style = MaterialTheme.typography.labelLarge)
            ChoiceChips(NotifPrefs.LOCK.map { it.first }, p.lockScreen, { id -> NotifPrefs.LOCK.first { it.first == id }.second }) { save(p.copy(lockScreen = it)) }
        }
        Spacer(Modifier.height(12.dp))

        // ───── sound per type ─────
        SectionCard(title = "صدا و لرزش هر نوع", icon = Icons.Filled.MusicNote) {
            NotifPrefs.ALERT_KINDS.forEach { (kind, label) ->
                Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 6.dp))
                ChoiceChips(NotifPrefs.ALERT_MODES.map { it.first }, p.alertMode(kind), { id -> NotifPrefs.ALERT_MODES.first { it.first == id }.second }) {
                    save(p.copy(alert = p.alert + (kind to it)))
                }
            }
            TextButton({ go("notifications") }) { AutoText("انتخاب صدای هر نوع، بلندی و زنگ قوی") }
        }
        Spacer(Modifier.height(12.dp))

        // ───── which notifications ─────
        SectionCard(title = "کدام اعلان‌ها بیایند", icon = Icons.Filled.NotificationsActive) {
            @Composable fun typeRow(type: String, title: String, sub: String?) {
                val on = Notifications.typeEnabled(a, type)
                SwitchRow(title, sub, on) { v -> vm.updateApp { it.copy(flags = if (v) it.flags - "n:off:$type" else it.flags + "n:off:$type") } }
            }
            SwitchRow("شروع جلسه", "نام درس، ساعت شروع، تایم و «شروع»", a.notificationsEnabled) { on -> vm.updateApp { it.copy(notificationsEnabled = on) } }
            SwitchRow("پایان جلسه و استراحت", "«کامل خوندم / نصفه / نخوندم» و جلسه‌ی بعدی", a.notifyBreaks) { on -> vm.updateApp { it.copy(notifyBreaks = on) } }
            typeRow("before", "یادآوری قبل از جلسه", null)
            typeRow("ongoing", "جلسه‌ی در حال اجرا", "کارت ثابت با زمان مانده")
            SwitchRow("برنامه‌ی صبح", "تعداد جلسه‌های امروز و اولین جلسه", a.morningEnabled) { on -> vm.updateApp { it.copy(morningEnabled = on) } }
            SwitchRow("برنامه‌ی فردا (شب)", "اولین جلسه‌ی فردا", a.nightEnabled) { on -> vm.updateApp { it.copy(nightEnabled = on) } }
            typeRow("review", "جلسه‌های ثبت‌نشده‌ی امروز و برنامه‌ی صبح", "یک اعلان آخر شب با «همه کامل / همه نخوندم»")
            SwitchRow("یادآوری مرورها", null, a.notifyReviews) { on -> vm.updateApp { it.copy(notifyReviews = on) } }
            SwitchRow("هشدار عقب‌افتادگی", "فقط وقتی جدی است", a.backlogNotify) { on -> vm.updateApp { it.copy(backlogNotify = on) } }
            typeRow("wake", "زنگ بیداری", null)
            typeRow("bed", "یادآوری خواب", null)
            typeRow("lights_out", "وقت خاموشی", null)
            typeRow("pause", "توقف برنامه", "با دکمه‌ی «ادامه»")
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton({ save(NotifPrefs.defaults(NotifPrefsStore.smallScreen(ctx))) }, Modifier.fillMaxWidth()) { AutoText("بازگشت به پیش‌فرض") }
        Spacer(Modifier.height(24.dp))
    }
}

/** a sample session (or break) in [s], for the preview */
private fun sampleCard(s: SessionCard.State?): NotifCard {
    val now = System.currentTimeMillis()
    val what = "اقتصاد دهم — تحلیل ۵ تست غلط درس ۱: کسب و کار و کارآفرینی"
    val next = SessionCard.nextLine(17 * 60 + 10, "ریاضی دهم — درس ۲: معادله", 17 * 60 + 20, 0)
    return when (s) {
        SessionCard.State.BEFORE -> SessionCard.card(s, what, 16 * 60 + 45, 17 * 60 + 10, now + 5 * 60_000L, now + 30 * 60_000L, "economy", -1L, next)
        SessionCard.State.ENDED -> SessionCard.card(s, what, 16 * 60 + 45, 17 * 60 + 10, now - 25 * 60_000L, now, "economy", -1L, next)
        null, SessionCard.State.DUE -> SessionCard.breakCard("ثبت شد: کامل خوندی", "ریاضی دهم — درس ۲: معادله", 17 * 60 + 20, 17 * 60 + 50, now + 10 * 60_000L, 0, "math", -1L, 17 * 60 + 10)
        else -> SessionCard.card(SessionCard.State.RUNNING, what, 16 * 60 + 45, 17 * 60 + 10, now - 5 * 60_000L, now + 20 * 60_000L, "economy", -1L, next)
    }
}

/** the expanded notification drawn by the real code ([NotifLayoutViews]) inside a shade-like card */
@Composable
private fun NotifPreview(card: NotifCard, p: NotifPrefs, vm: MainViewModel) {
    val ctx = LocalContext.current
    val a = vm.appPrefs.collectAsStateWithLifecycle().value ?: return
    Surface(shape = RoundedCornerShape(20.dp), tonalElevation = 2.dp, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            AndroidView(factory = { c -> FrameLayout(c) }, update = { box ->
                box.removeAllViews()
                runCatching {
                    val accent = if (p.color == "app") ir.konkur.planner.ui.theme.accentArgb(ctx, a).first
                        else card.subject?.takeIf { it != "break" }?.let { ir.konkur.planner.ui.theme.subjectArgb(it) } ?: ir.konkur.planner.ui.theme.accentArgb(ctx, a).first
                    val family = Notifications.familyFor(ctx, a, p) ?: "system"
                    // MyAppCfu 2026-12-22: the default card draws its own header, icon and buttons ([NotifCardViews])
                    val big = if (p.layout == NotifPrefs.Layout.FOUR_PART) ir.konkur.planner.notify.NotifCardViews.views(ctx, card, family, FontPick.weight(a), p, accent, { null }, ownFrame = true).big
                        else NotifLayoutViews.views(ctx, card, family, FontPick.weight(a), p, accent).second
                    box.addView(big.apply(ctx, box))
                }
            }, modifier = Modifier.fillMaxWidth())
            val acts = when (p.buttons) { "none" -> emptyList(); "primary" -> card.actions.filter { it.primary }.take(1); else -> card.actions }
            if (acts.isNotEmpty() && p.layout != NotifPrefs.Layout.FOUR_PART) Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                acts.forEach { act -> AssistChip({}, { AutoText(act.label, singleLine = true) }, Modifier.weight(1f)) }
            }
        }
    }
}
