package ir.konkur.planner.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.MaterialTheme
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.planner.data.FlashCardEntity
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.v14.Fsrs
import ir.konkur.planner.v14.KonkurSubjects
import ir.konkur.planner.v14.V14Repo
import kotlinx.coroutines.launch

/* ------------------------------------------------------------------ فلش‌کارت‌ها (feature 5) */

@Composable
fun FlashDecksScreen(vm: MainViewModel, go: (String) -> Unit, onBack: () -> Unit) {
    val cards by vm.repo.db.v14().observeCards().collectAsStateWithLifecycle(null)
    var adding by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<FlashCardEntity?>(null) }
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    val now = System.currentTimeMillis()
    Column(Modifier.fillMaxSize()) {
        V14Header("کارت‌های حفظی", "مرور هوشمند: دوباره، سخت، خوب، آسان", onBack) { V14IconButton(Icons.Outlined.Add, "کارت تازه") { adding = KonkurSubjects.KEYS.first() } }
        val all = cards ?: return@Column
        val due = all.count { it.due <= now }
        LazyColumn(contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                V14Hero(Fa.digits(due), if (due == 0) "امروز کارتی برای مرور نداری" else "کارت‌های مرورِ امروز در همه‌ی درس‌ها")
                Spacer(Modifier.height(12.dp))
                V14Button("شروع مرور", Modifier.fillMaxWidth(), Icons.Outlined.PlayArrow, enabled = due > 0) { go("flash_review") }
            }
            if (all.isEmpty()) item { V14Empty(Icons.Outlined.Style, "برای لغت عربی، آرایه، تاریخ ادبیات و اصطلاح‌ها کارت بساز.", "ساختن اولین کارت") { adding = KonkurSubjects.KEYS.first() } }
            items(KonkurSubjects.ALL.filter { s -> all.any { it.subject == s.key } }, key = { it.key }) { s ->
                val deck = all.filter { it.subject == s.key }
                val dd = deck.count { it.due <= now }
                V14Card(Modifier.fillMaxWidth(), onClick = { open = if (open == s.key) null else s.key }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(s.fa, style = MaterialTheme.typography.titleMedium)
                            Text("${Fa.digits(deck.size)} کارت، ${Fa.digits(dd)} برای امروز، ${Fa.digits(deck.count { it.state == Fsrs.REVIEW })} در مرورهای دورتر",
                                style = MaterialTheme.typography.bodySmall, color = v14Text2())
                        }
                        if (dd > 0) V14Button("مرور", onClick = { go("flash_review/${s.key}") })
                    }
                    if (open == s.key) {
                        Spacer(Modifier.height(8.dp))
                        V14Ghost("کارت تازه در ${s.fa}", onClick = { adding = s.key })
                        deck.forEach { c -> V14Hairline(); V14Row(c.front, c.back + "، بعدی: " + if (c.due <= now) "اکنون" else Fa.date(java.time.Instant.ofEpochMilli(c.due).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay(), withYear = false),
                            onClick = { editing = c }) }
                    }
                }
            }
        }
    }
    adding?.let { s -> CardSheet(null, s) { adding = null } }
    editing?.let { c -> CardSheet(c, c.subject) { editing = null } }
}

@Composable
private fun CardSheet(card: FlashCardEntity?, subject0: String, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    var subject by remember { mutableStateOf(subject0) }
    var front by remember { mutableStateOf(card?.front ?: "") }
    var back by remember { mutableStateOf(card?.back ?: "") }
    V14BottomSheet(onDone) {
        Text(if (card == null) "کارت تازه" else "ویرایش کارت", fontSize = 17.sp)
        Spacer(Modifier.height(8.dp))
        V14ChipRow(KonkurSubjects.ALL, KonkurSubjects.ALL.first { it.key == subject }, { it.fa }) { subject = it.key }
        Spacer(Modifier.height(8.dp))
        V14Input("رو (سؤال)", front, { front = it }, minLines = 2)
        Spacer(Modifier.height(8.dp))
        V14Input("پشت (جواب)", back, { back = it }, minLines = 2)
        Spacer(Modifier.height(16.dp))
        V14Button("ذخیره", Modifier.fillMaxWidth(), enabled = front.isNotBlank() && back.isNotBlank()) {
            scope.launch { if (card == null) V14Repo.addCard(subject, front, back) else V14Repo.editCard(card, front, back, subject); onDone() }
        }
        if (card != null) V14Ghost("پاک کردن کارت", Modifier.fillMaxWidth(), ir.konkur.planner.ui.theme.LocalK.current.danger) { scope.launch { V14Repo.deleteCard(card.id); onDone() } }
    }
}

@Composable
fun FlashReviewScreen(subject: String?, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var queue by remember { mutableStateOf<List<FlashCardEntity>?>(null) }
    var shown by remember { mutableStateOf(false) }
    var done by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { queue = V14Repo.dueCards(subject) }
    Column(Modifier.fillMaxSize()) {
        V14Header("مرور کارت‌ها" + (subject?.let { "، ${KonkurSubjects.fa(it)}" } ?: ""), queue?.let { "${Fa.digits(done)} مرور شد، ${Fa.digits(it.size)} مانده" }, onBack)
        val q = queue ?: return@Column
        val c = q.firstOrNull()
        if (c == null) { V14Empty(Icons.Outlined.TaskAlt, if (done > 0) "آفرین! ${Fa.digits(done)} کارت مرور شد." else "کارتی برای مرور نمانده.", "بازگشت", onBack); return@Column }
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            AnimatedContent(c.id to shown, label = "card", modifier = Modifier.weight(1f)) { (_, sh) ->
                V14Card(Modifier.fillMaxSize(), onClick = { shown = true }, padding = 20.dp) {
                    Text(KonkurSubjects.fa(c.subject), style = MaterialTheme.typography.labelMedium, color = v14Text2())
                    Spacer(Modifier.weight(1f))
                    Text(c.front, Modifier.fillMaxWidth(), fontSize = 22.sp, textAlign = TextAlign.Center)
                    if (sh) { Spacer(Modifier.height(16.dp)); V14Hairline(); Spacer(Modifier.height(16.dp)); Text(c.back, Modifier.fillMaxWidth(), fontSize = 19.sp, textAlign = TextAlign.Center, color = v14Accent()) }
                    Spacer(Modifier.weight(1f))
                    if (!sh) Text("برای دیدن جواب بزن", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = v14Text2(), style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(12.dp))
            if (!shown) V14Button("نمایش جواب", Modifier.fillMaxWidth()) { shown = true }
            else {
                val pv = remember(c.id) { V14Repo.scheduler.preview(V14Repo.toFsrs(c), System.currentTimeMillis()) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("دوباره" to Fsrs.AGAIN, "سخت" to Fsrs.HARD, "خوب" to Fsrs.GOOD, "آسان" to Fsrs.EASY).forEachIndexed { i, (t, r) ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            V14Button(t, Modifier.fillMaxWidth(), secondary = r != Fsrs.GOOD) {
                                scope.launch {
                                    val u = V14Repo.reviewCard(c, r)
                                    done++; shown = false
                                    // again / a short learning step: the card comes back in this same session
                                    queue = q.drop(1) + if (u.due - System.currentTimeMillis() < 20 * Fsrs.MIN) listOf(u) else emptyList()
                                }
                            }
                            Text(Fsrs.ivLabel(pv[i]) { Fa.digits(it) }, style = MaterialTheme.typography.labelSmall, color = v14Text2())
                        }
                    }
                }
            }
        }
    }
}
