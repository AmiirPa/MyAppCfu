package com.example.ui.calm

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.m28.bandBackground
import com.example.ui.m28.pressable
import com.example.ui.m28.staggerIn
import com.example.ui.m28.AppChip
import com.example.ui.m28.AppIcons
import com.example.ui.m28.FancyCard
import com.example.ui.m28.IconBadge
import com.example.ui.m28.ScreenList
import com.example.ui.m28.WrapRow
import com.example.ui.m28.fa
import com.example.ui.m28.fs.FactSheet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * v74: data of two Moalem28 home cards that MyAppCfu had no source for, copied verbatim from Moalem28's
 * assets/content.json into the new asset m28_extras.json («tips» → «نکته امروز», «advice» → «مشاوره: ماده ۲۸ یا
 * فرهنگیان؟» + the literal Moalem28 AdviceScreen). Parsed once, off the main thread.
 */
internal data class M28AdviceSection(val id: String, val title: String, val emoji: String, val summary: String, val blocks: List<String>)
internal data class M28Extras(val tips: List<String>, val advice: List<M28AdviceSection>)

internal object M28ExtrasStore {
    @Volatile private var cached: M28Extras? = null
    fun peek() = cached
    fun load(ctx: Context): M28Extras {
        cached?.let { return it }
        val e = runCatching {
            val o = org.json.JSONObject(ctx.assets.open("m28_extras.json").bufferedReader().use { it.readText() })
            val tipsA = o.optJSONArray("tips")
            val tips = List(tipsA?.length() ?: 0) { tipsA!!.getString(it) }
            val advA = o.optJSONArray("advice")
            val adv = List(advA?.length() ?: 0) { i ->
                val a = advA!!.getJSONObject(i)
                val bl = a.optJSONArray("blocks")
                M28AdviceSection(a.optString("id"), a.optString("title"), a.optString("emoji"), a.optString("summary"),
                    List(bl?.length() ?: 0) { j -> bl!!.getJSONObject(j).optString("text") })
            }
            M28Extras(tips, adv)
        }.getOrDefault(M28Extras(emptyList(), emptyList()))
        cached = e
        return e
    }
}

@Composable
internal fun rememberM28Extras(): M28Extras? {
    val ctx = LocalContext.current.applicationContext
    // v76: cached value at once; otherwise loaded off the main thread with a timeout (never an endless blank page)
    val v by produceState<M28Extras?>(M28ExtrasStore.peek()) {
        if (value != null) return@produceState
        value = com.example.ui.m28.planner.PlannerViewModel.offMain(8_000) { M28ExtrasStore.load(ctx) }?.getOrNull() ?: M28Extras(emptyList(), emptyList())
    }
    return v
}

/** Moalem28 home «مشاوره: ماده ۲۸ یا فرهنگیان؟» card. */
@Composable
internal fun M28AdviceHomeCard(onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    FancyCard(onClick = onClick, accent = cs.secondary, modifier = Modifier.testTag("m28_home_advice")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(AppIcons.Advice, cs.secondary, 38.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("مشاوره: ماده ۲۸ یا فرهنگیان؟", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("سربازی، بومی بودن، ظرفیت شهرستان‌ها، برنامه‌ی موازی و منابع", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
            }
        }
    }
}

/** Moalem28 home «نکته امروز» card (tip of the day by day of year). */
@Composable
internal fun M28TipCard(tip: String) {
    val cs = MaterialTheme.colorScheme
    FancyCard(accent = cs.tertiary, modifier = Modifier.testTag("m28_home_tip")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(AppIcons.TabTips, null, tint = cs.tertiary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text("نکته امروز", style = MaterialTheme.typography.labelLarge, color = cs.tertiary, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        FactSheet(tip, cs.tertiary)
    }
}

internal fun tipOfToday(tips: List<String>): String =
    if (tips.isEmpty()) "" else tips[java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR) % tips.size]

/** Literal port of Moalem28 AdviceScreen (sections fold open, chip index, FactSheet blocks); book chips dropped. */
@Composable
internal fun M28AdviceScreen(nav: CalmNavigator) {
    val ex = rememberM28Extras()
    val sections = ex?.advice.orEmpty()
    var openIds by rememberSaveable { mutableStateOf("guide") }
    val open = openIds.split(',').filter { it.isNotBlank() }.toSet()
    fun toggle(id: String) { openIds = (if (id in open) open - id else open + id).joinToString(",") }
    val colors = com.example.ui.m28.Harmony.colors
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().testTag("m28_advice_screen")) {
        ScreenList(title = "مشاوره", subtitle = "ماده ۲۸ یا فرهنگیان، سربازی، بومی، ظرفیت‌ها، منابع", onBack = { nav.pop() }) {
            if (ex != null && sections.isEmpty()) {
                item(key = "empty") { com.example.ui.m28.EmptyState(AppIcons.Advice, "محتوای مشاوره در این نسخه نیست", "", MaterialTheme.colorScheme.primary) }
                return@ScreenList
            }
            item(key = "index") {
                WrapRow(Modifier.padding(horizontal = 16.dp), spacing = 6.dp) {
                    sections.forEach { s -> AppChip(selected = s.id in open, onClick = { toggle(s.id) }, label = { Text((s.emoji + " " + s.title).trim().fa()) }) }
                }
            }
            sections.forEachIndexed { si, s ->
                val col = colors[si % colors.size]
                val isOpen = s.id in open
                item(key = "h_${s.id}", contentType = "advice_header") {
                    FancyCard(onClick = { toggle(s.id) }, accent = col) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (s.emoji.isNotBlank()) { Text(s.emoji, style = MaterialTheme.typography.titleLarge); Spacer(Modifier.width(10.dp)) }
                            Column(Modifier.weight(1f)) {
                                Text(s.title.fa(), fontWeight = FontWeight.Black, color = col)
                                if (s.summary.isNotBlank()) Text(s.summary.fa(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(if (isOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (isOpen) s.blocks.forEachIndexed { bi, b ->
                    item(key = "b_${s.id}_$bi", contentType = "advice_block") { FancyCard(accent = col) { FactSheet(b, col) } }
                }
            }
            item(key = "foot") {
                Text(
                    "ملاک نهایی همیشه متن دفترچه‌ی سال آزمون است. مواردی که «(با منبع چک شود)» دارند تأیید رسمی نشده‌اند.".fa(),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
        }
    }
}

/**
 * v75: Moalem28 home «اپ‌های قبول شو» card (same FancyCard / IconBadge(Qabul) / titleSmall + labelMedium). Moalem28's
 * three Qabulsho apps (43 MB of assets, teacher-recruitment exams) are not copied; the card opens MyAppCfu's
 * equivalent: the exam archive (کنکور، نهایی، فرهنگیان).
 */
@Composable
internal fun M28QabulHomeCard(onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    FancyCard(onClick = onClick, accent = cs.primary, modifier = Modifier.testTag("m28_home_qabul")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(AppIcons.Qabul, cs.primary, 38.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("آزمون‌های قبول شو", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("کنکور سراسری • امتحان نهایی • فرهنگیان", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
            }
        }
    }
}

/** v75: Moalem28 home «دروس مشترک همه رشته‌ها» strip: SectionTitle + «همه دروس», gradient-band subject cards, note. */
internal fun androidx.compose.foundation.lazy.LazyListScope.m28CommonStrip(subjects: List<Pair<String, String>>, nav: CalmNavigator) {
    if (subjects.isEmpty()) return
    item(key = "common_t", contentType = "section") {
        val cs = MaterialTheme.colorScheme
        Row(Modifier.fillMaxWidth().padding(end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            com.example.ui.m28.SectionTitle("دروس مشترک همه رشته‌ها", Modifier.weight(1f), color = cs.primary)
            Text("همه دروس", style = MaterialTheme.typography.labelMedium, color = cs.primary, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 12.dp).clip(androidx.compose.foundation.shape.CircleShape).clickable { nav.push(Route.Tool(ToolId.ALL_LESSONS)) }.padding(horizontal = 8.dp, vertical = 4.dp))
        }
    }
    item(key = "common_r", contentType = "common") {
        val cs = MaterialTheme.colorScheme
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        ) {
            subjects.forEachIndexed { i, (id, title) ->
                val tn = com.example.ui.m28.subjectTones(id)
                com.example.ui.m28.StaggerIndex(i) {
                    Column(
                        Modifier.width(118.dp).staggerIn().pressable(onClick = { nav.push(Route.Subject(id)) }).clip(RoundedCornerShape(18.dp))
                            .background(cs.surfaceContainer)
                            .border(1.dp, tn.text.copy(alpha = 0.30f), RoundedCornerShape(18.dp))
                            .testTag("m28_common_$id"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(Modifier.fillMaxWidth().height(if (com.example.ui.m28.Compact.on) 40.dp else 54.dp).bandBackground(tn), contentAlignment = Alignment.Center) {
                            Icon(com.example.ui.m28.subjectIcon(id), null, tint = tn.onBand, modifier = Modifier.size(if (com.example.ui.m28.Compact.on) 24.dp else 30.dp))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(title.fa(), Modifier.padding(horizontal = 6.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2, minLines = 2)
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
    item(key = "common_n", contentType = "note") {
        val cs = MaterialTheme.colorScheme
        Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            com.example.ui.m28.Pill("مشترک همه رشته‌ها", cs.primary)
            Spacer(Modifier.width(6.dp))
            Text("این ${subjects.size.fa()} درس در کنکور همه گروه‌ها می‌آید؛ اول این‌ها را محکم کن.", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
        }
    }
}
