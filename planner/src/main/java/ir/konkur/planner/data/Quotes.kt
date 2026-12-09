package ir.konkur.planner.data

import android.content.Context
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.zip.GZIPInputStream
import kotlin.random.Random

@Serializable
data class Quote(
    val id: String,
    val type: String,                       // ayah | hadith | quote
    @SerialName("text_fa") val fa: String = "",
    @SerialName("text_ar") val ar: String? = null,
    val source: String? = null,
    @SerialName("source_detail") val sourceDetail: String? = null,
    val tags: List<String> = emptyList(),
    val short: Boolean = false,
    val poet: String? = null,
    @SerialName("ganjoor_url") val ganjoorUrl: String? = null
) {
    val typeFa: String get() = when (type) { "ayah" -> "آیه"; "hadith" -> "حدیث"; "poem" -> "شعر"; else -> "جمله‌ی انگیزشی" }
    val isPoem: Boolean get() = type == "poem"
    /** a beyt as its two مصراع (split on line break, «/», «//», «***» or a wide gap) */
    val misras: List<String> get() {
        if (!isPoem) return listOf(fa)
        val parts = fa.split("\\n", "\n", " / ", " // ", "***", " | ", "      ").map { it.trim() }.filter { it.isNotEmpty() }
        return if (parts.size >= 2) parts.take(2) else listOf(fa)
    }
    /** text with misras on separate lines */
    val display: String get() = misras.joinToString("\n")
}

@Serializable private data class QuoteFile(val items: List<Quote> = emptyList())

/**
 * 12k+ آیه / حدیث / جمله‌ی انگیزشی bundled as assets/data/quotes.json.gz, loaded lazily once per process.
 * Non-repeating: each pool (filter × short) walks a seeded random permutation; a new permutation starts only
 * after every item of the pool has been shown.
 */
object Quotes {
    val FILTERS = listOf("random" to "رندوم", "hadith" to "فقط حدیث", "ayah" to "فقط آیه", "ayah_hadith" to "فقط آیه و حدیث",
        "quote" to "فقط جمله‌ی انگیزشی", "poem" to "فقط شعر", "all" to "نمایش همه (به ترتیب)")
    /** types for multi-select («set:ayah,poem») */
    val TYPES = listOf("ayah" to "آیه", "hadith" to "حدیث", "quote" to "جمله‌ی انگیزشی", "poem" to "شعر")
    fun filterLabel(f: String): String = FILTERS.firstOrNull { it.first == f }?.second
        ?: if (f.startsWith("set:")) f.removePrefix("set:").split(',').mapNotNull { t -> TYPES.firstOrNull { it.first == t }?.second }.joinToString(" + ") else f

    @Volatile private var items: List<Quote>? = null
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true; isLenient = true }

    fun all(ctx: Context): List<Quote> = items ?: synchronized(this) {
        items ?: runCatching {
            // the build packs «quotes.json.gz» as plain «quotes.json» (AAPT strips .gz); read either form
            (runCatching { ctx.assets.open("data/quotes.json.gz").use { GZIPInputStream(it).bufferedReader().readText() } }.getOrNull()
                ?: ctx.assets.open("data/quotes.json").bufferedReader().use { it.readText() })
                .let { json.decodeFromString(QuoteFile.serializer(), it).items }
                .filter { it.fa.isNotBlank() }
        }.getOrDefault(emptyList()).also { items = it }
    }

    /**
     * merge (MyAppCfu, one widget system): lines the student wrote himself (e.g. the note of the app's old home-screen widget)
     * join the rotation as «جمله‌ی انگیزشی» with the source «جمله‌ی خودت». Kept in the quotes prefs, in the order added.
     */
    fun own(ctx: Context): List<Quote> = sp(ctx).getString(KEY_OWN, null).orEmpty().split(OWN_SEP).map { it.trim() }.filter { it.isNotEmpty() }
        .mapIndexed { i, t -> Quote(id = "own:$i", type = "quote", fa = t, source = "جمله‌ی خودت", short = t.length <= 90) }

    /** adds lines (trimmed, no duplicates, at most 40 kept); returns how many were new */
    fun addOwn(ctx: Context, lines: List<String>): Int {
        val cur = own(ctx).map { it.fa }
        val add = lines.map { it.trim().replace(OWN_SEP, " ").take(300) }.filter { it.isNotEmpty() && it !in cur }.distinct()
        if (add.isEmpty()) return 0
        sp(ctx).edit().putString(KEY_OWN, (cur + add).takeLast(40).joinToString(OWN_SEP)).apply()
        return add.size
    }

    private const val KEY_OWN = "own_lines"
    private const val OWN_SEP = "\u0001"

    fun pool(ctx: Context, filter: String, shortOnly: Boolean): List<Quote> = (all(ctx) + own(ctx)).filter { q ->
        (!shortOnly || q.short) && when (filter) {
            "hadith" -> q.type == "hadith"; "ayah" -> q.type == "ayah"; "ayah_hadith" -> q.type == "ayah" || q.type == "hadith"
            "quote" -> q.type == "quote"; "poem" -> q.type == "poem"
            else -> if (filter.startsWith("set:")) q.type in filter.removePrefix("set:").split(',') else true
        }
    }

    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("quotes"), Context.MODE_PRIVATE)

    /** Advances the pool and returns the next unseen item (also cached for widgets without parsing). */
    fun next(ctx: Context, filter: String, shortOnly: Boolean, slot: String = "w"): Quote? {
        val list = pool(ctx, filter, shortOnly)
        if (list.isEmpty()) return null
        val key = "$filter:$shortOnly"
        val p = sp(ctx)
        var seed = p.getLong("seed:$key", 0L)
        var pos = p.getInt("pos:$key", 0)
        if (seed == 0L || pos >= list.size) { seed = Random.nextLong().let { if (it == 0L) 1L else it }; pos = 0 }
        val idx = if (filter == "all") pos else permutationAt(list.size, seed, pos)
        val q = list[idx]
        p.edit().putLong("seed:$key", seed).putInt("pos:$key", pos + 1)
            .putInt("seen:$key", pos + 1).putInt("size:$key", list.size)
            .putString("cur:$slot", json.encodeToString(Quote.serializer(), q)).apply()
        return q
    }

    /**
     * v14: the next entry for ONE verse widget ([widgetId] = appWidgetId): its own non-repeating walk ([QuoteCycle]) and its
     * own «current» slot «w<id>», so a tap changes THAT widget only and every tap shows a different entry.
     */
    fun nextFor(ctx: Context, filter: String, shortOnly: Boolean, widgetId: Int): Quote? {
        val list = pool(ctx, filter, shortOnly)
        if (list.isEmpty()) return null
        val key = "w$widgetId:$filter:$shortOnly"
        val p = sp(ctx)
        val st = if (p.contains("wseed:$key")) QuoteCycle.State(p.getLong("wseed:$key", 0L), p.getInt("wpos:$key", 0), p.getInt("wsize:$key", 0), p.getInt("wlast:$key", -1)) else null
        val shownId = currentFor(ctx, widgetId)?.id
        val shown = shownId?.let { id -> list.indexOfFirst { it.id == id }.takeIf { it >= 0 } }
        val (idx, ns) = QuoteCycle.next(list.size, st, shown) { Random.nextLong() xor widgetId.toLong() }
        val q = list[idx]
        p.edit().putLong("wseed:$key", ns.seed).putInt("wpos:$key", ns.pos).putInt("wsize:$key", ns.size).putInt("wlast:$key", ns.last)
            .putString("cur:w$widgetId", json.encodeToString(Quote.serializer(), q)).commit()
        return q
    }

    /** v14: what verse widget [widgetId] shows: its own entry once tapped, else the shared widget entry */
    fun currentFor(ctx: Context, widgetId: Int): Quote? = current(ctx, "w$widgetId") ?: current(ctx, "w")

    /** v14: a removed widget forgets its walk */
    fun forget(ctx: Context, widgetId: Int) {
        val p = sp(ctx); val e = p.edit()
        p.all.keys.filter { it == "cur:w$widgetId" || it.contains(":w$widgetId:") }.forEach { e.remove(it) }
        e.apply()
    }

    fun current(ctx: Context, slot: String = "w"): Quote? =
        sp(ctx).getString("cur:$slot", null)?.let { runCatching { json.decodeFromString(Quote.serializer(), it) }.getOrNull() }

    fun progress(ctx: Context, filter: String, shortOnly: Boolean): Pair<Int, Int> =
        sp(ctx).getInt("seen:$filter:$shortOnly", 0) to sp(ctx).getInt("size:$filter:$shortOnly", 0)

    /** Deterministic shuffle: Fisher–Yates over 0..n-1 with the seed, cached for the last seed. */
    private var permCache: Pair<Long, IntArray>? = null
    private fun permutationAt(n: Int, seed: Long, pos: Int): Int {
        val c = permCache
        val perm = if (c != null && c.first == seed && c.second.size == n) c.second else {
            val a = IntArray(n) { it }; val r = Random(seed)
            for (i in n - 1 downTo 1) { val j = r.nextInt(i + 1); val t = a[i]; a[i] = a[j]; a[j] = t }
            permCache = seed to a; a
        }
        return perm[pos.coerceIn(0, n - 1)]
    }

    fun sourceLine(q: Quote, detail: Boolean = false): String = listOfNotNull(q.poet?.takeIf { it.isNotBlank() && q.source?.contains(it) != true },
        q.source?.takeIf { it.isNotBlank() },
        q.sourceDetail?.takeIf { detail && it.isNotBlank() }).joinToString(" — ")
}
