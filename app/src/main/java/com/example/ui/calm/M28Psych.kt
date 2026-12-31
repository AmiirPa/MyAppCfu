package com.example.ui.calm

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.m28.AppIcons
import com.example.ui.m28.EmptyState
import com.example.ui.m28.FancyCard
import com.example.ui.m28.IconBadge
import com.example.ui.m28.Pill
import com.example.ui.m28.ScreenList
import com.example.ui.m28.SectionTitle
import com.example.ui.m28.WrapRow
import com.example.ui.m28.cardGrid
import com.example.ui.m28.fa
import com.example.ui.m28.fs.FactSheet
import com.example.ui.m28.fs.plainOf
import com.example.ui.m28.gridColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * v76: Moalem28 «با مدرک روانشناسی در کدام رشته‌ها می‌توانم شرکت کنم؟» home card + PsychEligibleScreen, literal port.
 * Data = Moalem28's jobs copied verbatim into the new asset m28_jobs.json (id, title, group, psychEligible, note);
 * PsychFit / psychParts are Moalem28's Models.kt rules.
 */

internal data class M28Job(val id: String, val title: String, val group: String, val psychEligible: String, val note: String)

internal enum class PsychFit(val label: String) { SURE("قطعی"), CONDITIONAL("با شرط"), PROBABLE("احتمالی"), NO("خیر"), UNKNOWN("بررسی‌نشده") }

internal fun normFa(s: String): String = s.replace('\u064A', '\u06CC').replace('\u0649', '\u06CC').replace('\u0643', '\u06A9')
    .replace('\u200C', ' ').replace("\u0640", "").replace(Regex("\\s+"), " ").trim()

private val psychConditionWords = listOf("به شرط", "بشرط", "مشروط", "منوط", "به جز", "بجز", "فقط", "گرایش خاص", "گرایش های خاص")

internal val M28Job.psychFit: PsychFit
    get() {
        val verdicts = listOf("خیر", "فقط", "احتمالا", "بله")
        val cands = psychEligible.split('\n').map { it.trim().trimStart('#', '-', '•', '*', '>', '!', '|', ' ').trim() }.filter { it.isNotEmpty() }
            .flatMap { l -> val i = l.indexOfFirst { it == ':' || it == '：' }; if (i in 1..40) listOf(l, l.substring(i + 1).trim()) else listOf(l) }
            .map { normFa(it) }
        val t = cands.firstOrNull { c -> verdicts.any { c.startsWith(it) } } ?: return PsychFit.UNKNOWN
        return when {
            t.startsWith("خیر") -> PsychFit.NO
            t.startsWith("فقط") -> PsychFit.CONDITIONAL
            t.startsWith("احتمالا") -> PsychFit.PROBABLE
            t.startsWith("بله") -> if (psychConditionWords.any { it in t }) PsychFit.CONDITIONAL else PsychFit.SURE
            else -> PsychFit.UNKNOWN
        }
    }

internal val M28Job.psychParts: Pair<String, String>
    get() {
        val t = psychEligible.trim()
        if (t.contains('\n')) {
            val first = t.substringBefore('\n').trim()
            val rest = t.substringAfter('\n').trim()
            val plainFirst = !first.startsWith("|") && !first.startsWith("#") && first.length <= 80
            return if (plainFirst) first.trimStart('-', '•', '>', '!', ' ') to rest else "" to t
        }
        val i = t.indexOf('—')
        return if (i < 0) "" to t else t.substring(0, i).trim() to t.substring(i + 1).trim()
    }

internal object M28JobsStore {
    @Volatile private var cached: List<M28Job>? = null
    fun peek() = cached
    internal fun clearCache() { cached = null }
    fun load(ctx: Context): List<M28Job> {
        cached?.let { return it }
        val list = runCatching {
            val a = org.json.JSONObject(ctx.assets.open("m28_jobs.json").bufferedReader().use { it.readText() }).getJSONArray("jobs")
            List(a.length()) { i ->
                val o = a.getJSONObject(i)
                M28Job(o.optString("id"), o.optString("title"), o.optString("group"), o.optString("psychEligible"), o.optString("note"))
            }
        }.getOrDefault(emptyList())
        cached = list
        return list
    }

    private const val PREFS = "m28_psych"
    fun pickedJob(ctx: Context): String? = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("job", null)
    fun pickJob(ctx: Context, id: String) { ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("job", id).apply() }
}

@Composable
internal fun rememberM28Jobs(): List<M28Job>? {
    val ctx = LocalContext.current.applicationContext
    // v76: cached value at once; otherwise loaded off the main thread with a timeout (never an endless blank page)
    val v by produceState<List<M28Job>?>(M28JobsStore.peek()) {
        if (value != null) return@produceState
        value = com.example.ui.m28.planner.PlannerViewModel.offMain(8_000) { M28JobsStore.load(ctx) }?.getOrNull() ?: emptyList()
    }
    return v
}

internal val PsychGroups = listOf(PsychFit.SURE, PsychFit.CONDITIONAL, PsychFit.PROBABLE)

@Composable
internal fun psychColor(f: PsychFit): Color = when (f) {
    PsychFit.SURE -> MaterialTheme.colorScheme.primary
    PsychFit.CONDITIONAL -> MaterialTheme.colorScheme.tertiary
    PsychFit.PROBABLE -> MaterialTheme.colorScheme.secondary
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

private fun groupHint(f: PsychFit): String = when (f) {
    PsychFit.SURE -> "در جدول شرایط احراز، روانشناسی برای این رشته‌ها آمده است."
    PsychFit.CONDITIONAL -> "شرکت ممکن است ولی شرط دارد (مثلاً فقط کارشناسی ارشد، گرایش خاص یا دوره لازم)."
    PsychFit.PROBABLE -> "نشانه‌هایی هست ولی قطعی نیست؛ حتماً در دفترچه بررسی کن."
    else -> ""
}

/** Moalem28 home card «با مدرک روانشناسی در کدام رشته‌ها می‌توانم شرکت کنم؟» (counts per fit). */
@Composable
internal fun M28PsychHomeCard(jobs: List<M28Job>, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val psych = remember(jobs) { jobs.groupingBy { it.psychFit }.eachCount() }
    val total = PsychGroups.sumOf { psych[it] ?: 0 }
    if (total == 0) return
    FancyCard(onClick = onClick, accent = cs.tertiary, modifier = Modifier.testTag("m28_home_psych")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(AppIcons.subject("psychology"), cs.tertiary, 38.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("با مدرک روانشناسی در کدام رشته‌ها می‌توانم شرکت کنم؟", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    PsychGroups.filter { (psych[it] ?: 0) > 0 }.joinToString(" • ") { "${(psych[it] ?: 0).fa()} ${it.label}" },
                    style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant,
                )
            }
        }
    }
}

/** Literal Moalem28 PsychEligibleScreen. A tap picks the job as «شغل هدف من» (MyAppCfu has no job detail page). */
@Composable
internal fun M28PsychScreen(nav: CalmNavigator) {
    val ctx = LocalContext.current.applicationContext
    val jobs = rememberM28Jobs()
    var current by remember { mutableStateOf(M28JobsStore.pickedJob(ctx)) }
    val list = jobs.orEmpty()
    val groups = remember(list) { list.groupBy { it.psychFit } }
    val eligible = PsychGroups.sumOf { groups[it]?.size ?: 0 }
    val unknown = groups[PsychFit.UNKNOWN].orEmpty()
    val no = groups[PsychFit.NO]?.size ?: 0
    var showUnknown by rememberSaveable { mutableStateOf(false) }
    val cols = if (gridColumns() >= 2) 2 else 1
    val onPick: (M28Job) -> Unit = { j -> M28JobsStore.pickJob(ctx, j.id); current = j.id }
    ScreenList(
        title = "با مدرک روانشناسی کجا؟",
        subtitle = "با مدرک روانشناسی در کدام رشته‌ها می‌توانم شرکت کنم؟",
        onBack = { nav.pop() },
        trailing = { Icon(Icons.Rounded.Psychology, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp)) },
    ) {
        if (jobs == null) return@ScreenList
        item(key = "disclaimer") {
            FancyCard(accent = MaterialTheme.colorScheme.tertiary) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Info, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("شرایط احراز را با دفترچه سال آزمون تطبیق بده.", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    "این فهرست از اطلاعات ثبت‌شده در برنامه (جدول‌های شرایط احراز سال‌های قبل) ساخته شده و ممکن است در دفترچه جدید تغییر کند.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                WrapRow(spacing = 6.dp) {
                    PsychGroups.filter { (groups[it]?.size ?: 0) > 0 }.forEach { f -> Pill("${f.label}: ${(groups[f]?.size ?: 0).fa()}", psychColor(f)) }
                }
            }
        }
        if (eligible == 0) {
            item(key = "empty") {
                EmptyState(Icons.Rounded.SearchOff, "رشته‌ای با مدرک روانشناسی ثبت نشده", "اطلاعات شرایط احراز در نسخه فعلی محتوا نیامده است؛ دفترچه آزمون را ببین.")
            }
        }
        PsychGroups.forEach { f ->
            val g = groups[f].orEmpty()
            if (g.isNotEmpty()) {
                item(key = "h_${f.name}") {
                    SectionTitle("${f.label} (${g.size.fa()})", color = psychColor(f))
                    Text(groupHint(f), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp))
                }
                cardGrid(g, cols, key = { "j_${it.id}" }) { j -> PsychJobRow(j, f, j.id == current, onPick) }
            }
        }
        if (unknown.isNotEmpty()) {
            item(key = "unk_h") {
                TextButton(onClick = { showUnknown = !showUnknown }, modifier = Modifier.padding(horizontal = 12.dp)) {
                    Text((if (showUnknown) "پنهان کردن" else "نمایش") + " ${unknown.size.fa()} رشته بررسی‌نشده")
                }
            }
            if (showUnknown) cardGrid(unknown, cols, key = { "u_${it.id}" }) { j -> PsychJobRow(j, PsychFit.UNKNOWN, j.id == current, onPick) }
        }
        if (no > 0) item(key = "no") {
            Text(
                "${no.fa()} رشته دیگر طبق اطلاعات برنامه با مدرک روانشناسی مجاز نیست.",
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun PsychJobRow(j: M28Job, f: PsychFit, selected: Boolean, onPick: (M28Job) -> Unit) {
    val col = psychColor(f)
    val (head, body) = j.psychParts
    FancyCard(
        modifier = Modifier.semantics { contentDescription = "${j.title}، ${f.label}. ${plainOf(j.psychEligible)}" },
        onClick = { onPick(j) },
        accent = col,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(j.title.fa(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            Pill(f.label, col)
        }
        if (head.isNotBlank() && !head.startsWith("بله")) Text(head.fa(), color = col, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        if (body.isNotBlank()) FactSheet(body, col, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(6.dp))
        if (selected) Pill("✓ شغل هدف من")
        else OutlinedButton(onClick = { onPick(j) }, modifier = Modifier.fillMaxWidth()) { Text("انتخاب این رشته") }
    }
}
