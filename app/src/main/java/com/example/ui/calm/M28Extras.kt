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

/**
 * v78: «نکته امروز» of the Moalem28-style home card. MyAppCfu copies only Moalem28's LOOK: the v74 asset
 * m28_extras.json (Moalem28's Article-28 tips and «مشاوره: ماده ۲۸ یا فرهنگیان؟» advice) is removed. The tips now come
 * from MyAppCfu's own Konkur planner tip bank (planner assets data/tips.json.gz, ir.konkur.planner.data.Tips), general
 * study tips only (no soldier-teacher / recruitment lines on the home card). Loaded once, off the main thread.
 */
internal data class M28Extras(val tips: List<String>)

internal object M28ExtrasStore {
    @Volatile private var cached: M28Extras? = null
    private val notOnHome = listOf("سرباز معلم", "استخدام", "ماده ۲۸", "ماده 28")
    fun peek() = cached
    fun load(ctx: Context): M28Extras {
        cached?.let { return it }
        val e = runCatching {
            val tips = ir.konkur.planner.data.Tips.all(ctx.applicationContext)
                .asSequence()
                .filter { t -> t.category != "سرباز معلم" && notOnHome.none { t.text.contains(it) } }
                .map { it.text.trim() }
                .filter { it.length in 20..260 }
                .toList()
            M28Extras(tips)
        }.getOrDefault(M28Extras(emptyList()))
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
        value = com.example.ui.m28.planner.PlannerViewModel.offMain(8_000) { M28ExtrasStore.load(ctx) }?.getOrNull() ?: M28Extras(emptyList())
    }
    return v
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
                Text("آزمون‌های ادوار", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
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
