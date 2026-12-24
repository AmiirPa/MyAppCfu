package ir.konkur.planner.notify

import android.content.Context

/**
 * MyAppCfu 2026-12-22 (the user: «برای هر چیزی تنظیمات بزار»): how planner notifications look and behave, chosen in
 * «تنظیمات اعلان» ([ir.konkur.planner.ui.screens.NotifPrefsScreen]). Pure model + a one-line text encoding (unit-tested in
 * NotifPrefsTest); stored in one SharedPreferences string so the receivers read it without the database.
 *
 * The session card is made of four separate parts, never merged into one string:
 *  NAME   — the subject + the full lesson («اقتصاد دهم — تحلیل ۵ تست غلط درس ۱: …»);
 *  START  — «شروع ۱۶:۴۵»;
 *  LENGTH — «۲۵ دقیقه» (or the range «۱۶:۴۵ تا ۱۷:۱۰»);
 *  LEFT   — the live countdown «۰۹:۱۲ مانده» (system Chronometer), or a fixed word when there is nothing to count.
 * Each part: shown or hidden, its row (0 = a full-width line on top, 1 = a cell of the bottom row), its order and its
 * alignment (right / center / left). Presets fill the parts; «سفارشی» keeps the user's own.
 */
data class NotifPrefs(
    val layout: Layout = Layout.FOUR_PART,
    /** the parts of the CUSTOM layout (the presets ignore it) */
    val custom: List<PartSpec> = fourPart(),
    /** «app» = the app's font, «system» = the phone font, else a bundled font id */
    val font: String = "app",
    /** 0 small, 1 medium, 2 large */
    val size: Int = 1,
    /** «subject» | «app» | «none» — the large icon */
    val icon: String = "subject",
    /** «subject» | «app» — the accent colour (header tint, countdown, icon circle) */
    val color: String = "subject",
    /** «full» | «hide» — on the lock screen; «hide» shows «جلسه‌ی مطالعه» and the times only */
    val lockScreen: String = "full",
    /** false = the card never pops over the screen (posted on a quiet channel; the app's own sound still plays) */
    val headsUp: Boolean = true,
    /** «all» | «primary» | «none» — the action buttons */
    val buttons: String = "all",
    /** the live countdown (Chronometer); off = the end clock as text «تا ۱۶:۵۵» */
    val countdown: Boolean = true,
    /** «study» | «break» | «end» | «other» → «sound» | «vibrate» | «silent» (missing = «sound») */
    val alert: Map<String, String> = emptyMap(),
    /** the range «۱۶:۴۵ تا ۱۷:۱۰» instead of the minutes «۲۵ دقیقه» in the LENGTH part */
    val lengthAsRange: Boolean = false
) {
    enum class Part(val fa: String) { NAME("نام درس"), START("ساعت شروع"), LENGTH("تایم جلسه"), LEFT("زمان مانده") }
    enum class Align(val fa: String) { RIGHT("راست"), CENTER("وسط"), LEFT("چپ") }
    data class PartSpec(val part: Part, val show: Boolean, val row: Int, val align: Align, val big: Boolean = false)

    enum class Layout(val fa: String, val desc: String, val parts: List<PartSpec>) {
        FOUR_PART("چهار بخشی", "نام درس بالا؛ پایین: شروع راست، تایم وسط، مانده چپ", NotifPrefs.fourPart()),
        COMPACT("یک خطی", "نام درس راست و زمان مانده چپ، در یک خط", listOf(
            PartSpec(Part.NAME, true, 1, Align.RIGHT), PartSpec(Part.LEFT, true, 1, Align.LEFT),
            PartSpec(Part.START, false, 1, Align.RIGHT), PartSpec(Part.LENGTH, false, 1, Align.CENTER))),
        BIG_COUNTDOWN("شمارش بزرگ", "زمان مانده بزرگ وسط، نام درس و ساعت‌ها زیرش", listOf(
            PartSpec(Part.LEFT, true, 0, Align.CENTER, big = true), PartSpec(Part.NAME, true, 0, Align.RIGHT),
            PartSpec(Part.START, true, 1, Align.RIGHT), PartSpec(Part.LENGTH, true, 1, Align.LEFT))),
        MINIMAL("ساده", "فقط نام درس و زمان مانده", listOf(
            PartSpec(Part.NAME, true, 0, Align.RIGHT), PartSpec(Part.LEFT, true, 0, Align.RIGHT),
            PartSpec(Part.START, false, 1, Align.RIGHT), PartSpec(Part.LENGTH, false, 1, Align.CENTER))),
        CUSTOM("سفارشی", "هر بخش را خودت روشن/خاموش کن، جایش و چینشش را انتخاب کن", NotifPrefs.fourPart());
    }

    /** the parts to draw, in order: the user's own for CUSTOM, else the preset's (hidden ones dropped) */
    fun parts(): List<PartSpec> = (if (layout == Layout.CUSTOM) normalized(custom) else layout.parts).filter { it.show }

    /** text size factor of [size] */
    fun scale(): Float = when (size) { 0 -> 0.88f; 2 -> 1.15f; else -> 1f }

    fun alertMode(kind: String): String = alert[kind] ?: "sound"

    fun encode(): String = buildString {
        append("v=1")
        append(";layout=").append(layout.name)
        append(";custom=").append(custom.joinToString(",") { "${it.part.name}:${if (it.show) 1 else 0}:${it.row}:${it.align.name}:${if (it.big) 1 else 0}" })
        append(";font=").append(font.replace(";", "").replace("=", ""))
        append(";size=").append(size)
        append(";icon=").append(icon)
        append(";color=").append(color)
        append(";lock=").append(lockScreen)
        append(";headsUp=").append(if (headsUp) 1 else 0)
        append(";buttons=").append(buttons)
        append(";countdown=").append(if (countdown) 1 else 0)
        append(";alert=").append(alert.entries.joinToString(",") { "${it.key}:${it.value}" })
        append(";range=").append(if (lengthAsRange) 1 else 0)
    }

    companion object {
        /** the default: name on its own line (right); start right / length center / remaining left */
        fun fourPart(): List<PartSpec> = listOf(
            PartSpec(Part.NAME, true, 0, Align.RIGHT), PartSpec(Part.START, true, 1, Align.RIGHT),
            PartSpec(Part.LENGTH, true, 1, Align.CENTER), PartSpec(Part.LEFT, true, 1, Align.LEFT))
        val ICONS = listOf("subject" to "آیکون درس", "app" to "آیکون برنامه", "none" to "بدون آیکون")
        val COLORS = listOf("subject" to "رنگ درس", "app" to "رنگ برنامه")
        val SIZES = listOf("کوچک", "متوسط", "بزرگ")
        val BUTTONS = listOf("all" to "همه‌ی دکمه‌ها", "primary" to "فقط دکمه‌ی اصلی", "none" to "بدون دکمه")
        val LOCK = listOf("full" to "کامل", "hide" to "نام درس پنهان")
        val ALERT_KINDS = listOf("study" to "شروع جلسه", "break" to "پایان جلسه و استراحت", "end" to "پایان آخرین جلسه", "other" to "یادآوری‌ها")
        val ALERT_MODES = listOf("sound" to "صدا", "vibrate" to "فقط لرزش", "silent" to "بی‌صدا")

        /** every part exactly once (a missing one is added hidden), in the given order */
        fun normalized(list: List<PartSpec>): List<PartSpec> {
            val seen = LinkedHashMap<Part, PartSpec>()
            list.forEach { if (it.part !in seen) seen[it.part] = it.copy(row = it.row.coerceIn(0, 1)) }
            Part.entries.forEach { p -> if (p !in seen) seen[p] = PartSpec(p, false, 1, Align.RIGHT) }
            return seen.values.toList()
        }

        /** defaults; on a small screen (Hanofer 240×320) the small text size — still changeable */
        fun defaults(smallScreen: Boolean): NotifPrefs = if (smallScreen) NotifPrefs(size = 0) else NotifPrefs()

        fun decode(s: String?, smallScreen: Boolean = false): NotifPrefs {
            val d = defaults(smallScreen)
            if (s.isNullOrBlank()) return d
            val m = s.split(';').mapNotNull { kv -> val i = kv.indexOf('='); if (i <= 0) null else kv.substring(0, i) to kv.substring(i + 1) }.toMap()
            fun bool(k: String, def: Boolean) = m[k]?.let { it == "1" } ?: def
            val custom = m["custom"]?.split(',')?.mapNotNull { e ->
                val f = e.split(':'); if (f.size < 4) return@mapNotNull null
                val part = Part.entries.firstOrNull { it.name == f[0] } ?: return@mapNotNull null
                val align = Align.entries.firstOrNull { it.name == f[3] } ?: Align.RIGHT
                PartSpec(part, f[1] == "1", f[2].toIntOrNull() ?: 1, align, f.getOrNull(4) == "1")
            }?.takeIf { it.isNotEmpty() }?.let { normalized(it) } ?: d.custom
            val alert = m["alert"]?.split(',')?.mapNotNull { e -> val f = e.split(':'); if (f.size == 2 && f[1] in setOf("sound", "vibrate", "silent")) f[0] to f[1] else null }?.toMap() ?: emptyMap()
            return NotifPrefs(
                layout = Layout.entries.firstOrNull { it.name == m["layout"] } ?: d.layout,
                custom = custom,
                font = m["font"]?.takeIf { it.isNotBlank() } ?: d.font,
                size = m["size"]?.toIntOrNull()?.coerceIn(0, 2) ?: d.size,
                icon = m["icon"]?.takeIf { v -> ICONS.any { it.first == v } } ?: d.icon,
                color = m["color"]?.takeIf { v -> COLORS.any { it.first == v } } ?: d.color,
                lockScreen = m["lock"]?.takeIf { v -> LOCK.any { it.first == v } } ?: d.lockScreen,
                headsUp = bool("headsUp", d.headsUp),
                buttons = m["buttons"]?.takeIf { v -> BUTTONS.any { it.first == v } } ?: d.buttons,
                countdown = bool("countdown", d.countdown),
                alert = alert,
                lengthAsRange = bool("range", d.lengthAsRange))
        }
    }
}

/** the stored [NotifPrefs] (one string in the planner's SharedPreferences) */
object NotifPrefsStore {
    private const val KEY = "prefs"
    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("notif_prefs"), Context.MODE_PRIVATE)
    /** a 240×320-class screen (Hanofer 5300): the shortest side at most 280dp */
    fun smallScreen(ctx: Context): Boolean = runCatching { ctx.resources.configuration.smallestScreenWidthDp in 1..280 }.getOrDefault(false)
    @Volatile private var cache: Pair<String?, NotifPrefs>? = null
    fun get(ctx: Context): NotifPrefs {
        val raw = runCatching { sp(ctx).getString(KEY, null) }.getOrNull()
        cache?.let { if (it.first == raw) return it.second }
        val p = NotifPrefs.decode(raw, smallScreen(ctx))
        cache = raw to p
        return p
    }
    fun set(ctx: Context, p: NotifPrefs) { sp(ctx).edit().putString(KEY, p.encode()).apply(); cache = null }
}
