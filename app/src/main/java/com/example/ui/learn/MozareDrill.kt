package com.example.ui.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.ui.calm.ds.Radius

/*
 * «تمرین تسلط» شگرد مضارع (افزوده). پاسخ‌ها فقط از «کدینگ جدولی» متن تأییدشده (MozareDrillData).
 * هر صیغه: آدمک + ضمیر + برچسب جدول؛ کاربر حرف اول (أ ن ی ت) و پایان را برمی‌گزیند و «بررسی» می‌زند.
 * غلط ← کد درست نشان داده می‌شود و همان صیغه دوباره می‌آید تا دو بار پشت هم درست شود. پایان ← پیام تمام شد.
 * مرور روز ۱، ۳، ۷ و ۳۰ فقط داخل برنامه (نشان «مرور امروز» و کارت صفحهٔ امروز)؛ اعلانی ساخته نمی‌شود.
 * بی‌حرکت (تغییرها آنی)، متن ≥ ۱۴sp، شکل‌ها برداری.
 */

private val dBody @Composable get() = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl)
private val dHead @Composable get() = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)

private fun DrillItem.scenePeople(): List<Int> = when {
    gender == 2 && count == 1 -> listOf(0, 1)
    gender == 2 -> listOf(0, 1, 0)
    else -> List(count) { gender }
}

private fun DrillItem.sceneMode(): SceneMode = when (place) {
    DrillPlace.ABSENT -> SceneMode.AWAY
    DrillPlace.LISTENER -> SceneMode.YOU
    DrillPlace.SPEAKER -> SceneMode.SELF
}

/** چند روز تا مرور بعدی، به زبان ساده. */
internal fun nextReviewText(masteredDay: Long, stage: Int, today: Long): String {
    val next = MozareReviewSchedule.nextDue(masteredDay, stage) ?: return "همهٔ مرورها انجام شد."
    val d = next - today
    return when {
        d <= 0 -> "مرور امروز"
        d == 1L -> "مرور بعدی: فردا"
        else -> "مرور بعدی: ${d.toInt().fa()} روز دیگر"
    }
}

@Composable
internal fun MozareDrillSection() {
    val ctx = LocalContext.current
    remember { MozareDrillStore.init(ctx) }
    val c = MaterialTheme.colorScheme
    val tc = trickColors()
    val session = MozareDrillStore.session
    val today = remember { MozareDrillStore.today() }
    val due = MozareDrillStore.isReviewDue(today)
    // بازخورد آخرین جواب: شمارهٔ صیغه و درست/غلط (تا «بعدی» زده شود)
    var fbItem by rememberSaveable { mutableStateOf(-1) }
    var fbOk by rememberSaveable { mutableStateOf(false) }
    var prefix by rememberSaveable { mutableStateOf<String?>(null) }
    var ending by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(tc.prefixTint)
            .border(2.dp, tc.prefix, RoundedCornerShape(Radius.m)).padding(10.dp)
            .testTag("mozare_drill"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(tc.prefix), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.School, contentDescription = null, tint = tc.onPrefix, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(8.dp))
            FigText("تمرین تسلط", style = dHead, color = c.onSurface, modifier = Modifier.weight(1f))
            if (due) ReviewBadge()
        }

        when {
            // ── پایان جلسه ──
            session == null && MozareDrillStore.justFinished -> {
                ResultBox(ok = true, tag = "mozare_drill_done") {
                    FigText("تمام شد! هر ۱۴ صیغه را درست گفتی.", style = dBody.copy(fontWeight = FontWeight.Bold), color = c.onSurface)
                    FigText(nextReviewText(MozareDrillStore.masteredDay, MozareDrillStore.stage, today), style = dBody, color = c.onSurface)
                }
                TrickButton("باشه", selected = true, tag = "mozare_drill_close") {
                    MozareDrillStore.justFinished = false
                    fbItem = -1
                }
            }
            // ── شروع ──
            session == null -> {
                FigText(
                    "برای هر ضمیر، حرف اول و پایان را انتخاب کن. هر غلط دوباره می‌آید تا دو بار درست بگویی.",
                    style = dBody, color = c.onSurface
                )
                if (MozareDrillStore.masteredDay >= 0 && !due) {
                    FigText(nextReviewText(MozareDrillStore.masteredDay, MozareDrillStore.stage, today), style = dBody, color = c.onSurfaceVariant,
                        modifier = Modifier.testTag("mozare_drill_next"))
                }
                TrickButton(if (due) "شروع مرور" else "شروع تمرین", selected = true, tag = "mozare_drill_start") {
                    MozareDrillStore.startSession(ctx)
                    fbItem = -1; prefix = null; ending = null
                }
            }
            // ── بازخورد آخرین جواب ──
            fbItem >= 0 -> {
                val item = MozareDrillData.items[fbItem]
                DrillPrompt(item, session?.mastered ?: 0)
                ResultBox(ok = fbOk, tag = if (fbOk) "mozare_drill_right" else "mozare_drill_wrong") {
                    FigText(if (fbOk) "درست!" else "نه؛ درستش این است:", style = dBody.copy(fontWeight = FontWeight.Bold), color = c.onSurface)
                    CodeWord(item.code, MaterialTheme.typography.headlineMedium)
                    if (!fbOk) FigText("این صیغه دوباره می‌آید تا دو بار درست بگویی.", style = dBody, color = c.onSurface)
                }
                TrickButton("بعدی", selected = true, tag = "mozare_drill_next_item") {
                    fbItem = -1; prefix = null; ending = null
                }
            }
            // ── پرسش ──
            else -> {
                val idx = session?.current ?: 0
                val item = MozareDrillData.items[idx]
                DrillPrompt(item, session?.mastered ?: 0)
                FigText("حرف اول", style = dHead, color = c.onSurface)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MozareDrillData.prefixes.forEach { p ->
                        DrillChip(p, prefix == p, tc.prefix, tc.onPrefix, "mozare_drill_prefix_$p", Modifier.weight(1f)) { prefix = p }
                    }
                }
                FigText("پایان", style = dHead, color = c.onSurface)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MozareDrillData.endings.forEachIndexed { i, e ->
                        DrillChip(e, ending == e, tc.ending, tc.onEnding, "mozare_drill_ending_$i", Modifier.weight(1f)) { ending = e }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val p = prefix; val e = ending
                    if (p != null && e != null) {
                        FigText("جواب تو:", style = dBody, color = c.onSurfaceVariant)
                        Spacer(Modifier.width(8.dp))
                        CodeWord(p + "ـ" + e.removePrefix("ـ"), MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.weight(1f))
                    } else Spacer(Modifier.weight(1f))
                    TrickButton("بررسی", selected = p != null && e != null, enabled = p != null && e != null, tag = "mozare_drill_check") {
                        if (p != null && e != null) {
                            fbOk = MozareDrillStore.answer(ctx, p, e)
                            fbItem = idx
                            if (MozareDrillStore.session == null) fbItem = -1 // جلسه تمام شد: پیام پایان
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    FigText("پایان تمرین", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = c.primary,
                        modifier = Modifier.clip(RoundedCornerShape(Radius.xs))
                            .clickable(role = Role.Button) { MozareDrillStore.cancelSession(ctx); fbItem = -1 }
                            .heightIn(min = 40.dp).padding(horizontal = 8.dp, vertical = 8.dp)
                            .testTag("mozare_drill_cancel"))
                }
            }
        }
    }
}

@Composable
private fun DrillPrompt(item: DrillItem, mastered: Int) {
    val c = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.surface).padding(10.dp)
            .testTag("mozare_drill_prompt"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FigText("${mastered.fa()} از ${MozareDrillData.items.size.fa()} صیغه", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = c.onSurfaceVariant)
        // نوار پیشرفت ساده و ثابت (بی‌حرکت)
        Row(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(c.surfaceContainerHigh)) {
            val f = mastered.toFloat() / MozareDrillData.items.size
            if (f > 0f) Box(Modifier.weight(f).height(8.dp).background(c.primary))
            if (f < 1f) Spacer(Modifier.weight(1f - f))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            PeopleScene(item.scenePeople(), item.sceneMode(), height = 46.dp, desc = item.label)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                FigText(item.pronoun, style = MaterialTheme.typography.headlineMedium, color = c.onSurface, arabic = true)
                FigText(item.label, style = dBody, color = c.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DrillChip(text: String, selected: Boolean, fill: androidx.compose.ui.graphics.Color, on: androidx.compose.ui.graphics.Color, tag: String, modifier: Modifier, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier.heightIn(min = 52.dp).clip(RoundedCornerShape(Radius.s))
            .background(if (selected) fill else c.surface)
            .border(if (selected) 3.dp else 2.dp, if (selected) c.onSurface else fill, RoundedCornerShape(Radius.s))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected; contentDescription = text }
            .padding(vertical = 6.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        FigText(text, style = MaterialTheme.typography.titleLarge, color = if (selected) on else c.onSurface, arabic = true, maxLines = 1)
    }
}

@Composable
private fun ResultBox(ok: Boolean, tag: String, content: @Composable () -> Unit) {
    val c = MaterialTheme.colorScheme
    val tc = trickColors()
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m))
            .background(if (ok) tc.endingTint else c.errorContainer)
            .border(2.dp, if (ok) tc.ending else c.error, RoundedCornerShape(Radius.m)).padding(10.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(if (ok) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline, contentDescription = null,
            tint = if (ok) tc.ending else c.error, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) { content() }
    }
}

/** کارت صفحهٔ امروز: فقط وقتی مرور شگرد مضارع رسیده است (روز ۱، ۳، ۷، ۳۰ پس از تسلط). */
@Composable
fun MozareReviewTodayCard(onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    remember { MozareDrillStore.init(ctx) }
    if (!MozareDrillStore.isReviewDue()) return
    val c = MaterialTheme.colorScheme
    val tc = trickColors()
    Row(
        modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(Radius.l)).background(c.surfaceContainerLow)
            .border(2.dp, tc.ending, RoundedCornerShape(Radius.l))
            .clickable(role = Role.Button, onClickLabel = "باز کردن") {
                MozareDrillStore.openTrickOnce = true
                onOpen()
            }
            .padding(14.dp)
            .testTag("mozare_review_today"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(tc.ending), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.EventRepeat, contentDescription = null, tint = tc.onEnding, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            FigText("مرور امروز", style = dHead, color = c.onSurface)
            FigText("شگرد حفظ فعل مضارع: تمرین تسلط", style = dBody, color = c.onSurfaceVariant)
        }
    }
}
