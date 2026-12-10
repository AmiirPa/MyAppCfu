package ir.konkur.planner.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.planner.data.Quote
import ir.konkur.planner.data.Quotes
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** آیه، حدیث و جمله‌ی انگیزشی: search, favourites, share, filter; the source line is always shown. */
@Composable
fun QuotesScreen(vm: MainViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    val a = app ?: return
    var all by remember { mutableStateOf<List<Quote>>(emptyList()) }
    LaunchedEffect(Unit) { all = withContext(Dispatchers.Default) { Quotes.all(ctx) } }
    var q by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("all") }
    var favOnly by remember { mutableStateOf(false) }
    val list = remember(all, q, type, favOnly, a.quoteFavorites) {
        all.asSequence().filter { type == "all" || it.type == type }
            .filter { !favOnly || it.id in a.quoteFavorites }
            .filter { q.isBlank() || it.fa.contains(q) || (it.ar?.contains(q) == true) || (it.source?.contains(q) == true) || it.tags.any { t -> t.contains(q) } }
            .take(600).toList()
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("آیه، حدیث و انگیزه", "${Fa.digits(all.size)} مورد", onBack, icon = Icons.Filled.FormatQuote)
        TextField(q, { q = it }, Modifier.fillMaxWidth().padding(horizontal = 16.dp), placeholder = { AutoText("جست‌وجو در متن، منبع یا موضوع") },
            leadingIcon = { Icon(Icons.Filled.Search, null) }, singleLine = true, shape = ir.konkur.planner.ui.components.PixelSearchShape, colors = ir.konkur.planner.ui.components.pixelSearchColors())
        LazyRow(contentPadding = PaddingValues(16.dp, 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(favOnly, { favOnly = !favOnly }, { AutoText("علاقه‌مندی‌ها", singleLine = true) }, leadingIcon = { Icon(Icons.Filled.Favorite, null, Modifier.size(16.dp)) }, shape = RoundedCornerShape(12.dp)) }
            items(listOf("all" to "همه") + Quotes.TYPES) { (k, t) ->
                FilterChip(type == k, { type = k }, { AutoText(t, singleLine = true) }, shape = RoundedCornerShape(12.dp))
            }
            item { FilterChip(a.quoteArabic, { vm.updateApp { it.copy(quoteArabic = !it.quoteArabic) } }, { AutoText("متن عربی", singleLine = true) }, shape = RoundedCornerShape(12.dp)) }
        }
        LazyColumn(contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 80.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list, key = { it.id }) { item ->
                val fav = item.id in a.quoteFavorites
                KCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(item.typeFa, MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.weight(1f))
                        IconButton({ vm.updateApp { it.copy(quoteFavorites = if (fav) it.quoteFavorites - item.id else it.quoteFavorites + item.id) } }, Modifier.size(36.dp)) {
                            MotionIcon(if (fav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, fav, tint = if (fav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
                        }
                        IconButton({
                            val text = listOfNotNull(item.ar?.takeIf { a.quoteArabic }, item.display, Quotes.sourceLine(item, true).takeIf { it.isNotBlank() }?.let { "— $it" }).joinToString("\n")
                            ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "ارسال"))
                        }, Modifier.size(36.dp)) { Icon(Icons.Filled.Share, "ارسال", Modifier.size(20.dp)) }
                    }
                    if (a.quoteArabic && !item.ar.isNullOrBlank()) HarakatText(item.ar, style = MaterialTheme.typography.titleMedium.copy(localeList = androidx.compose.ui.text.intl.LocaleList("ar"), lineHeight = MaterialTheme.typography.titleMedium.fontSize * 1.8f), modifier = Modifier.padding(top = 4.dp))
                    if (item.isPoem) item.misras.forEach { m -> Text(m, Modifier.fillMaxWidth().padding(top = 4.dp), style = MaterialTheme.typography.titleSmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
                    else Text(item.fa, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 4.dp))
                    Quotes.sourceLine(item, true).takeIf { it.isNotBlank() }?.let {
                        Text("— $it", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        }
    }
}
