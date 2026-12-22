package ir.konkur.planner.notify

import ir.konkur.planner.art.Col

/**
 * v7 notification content model — pure Kotlin (no Android), so every rule is unit-tested on the JVM:
 *  - one card = one notification of a chain (the chain id is fixed, see [BlockNotifs.CHAIN_ID]);
 *  - at most 3 actions, the first is the primary one (rightmost in RTL);
 *  - each fact once: the countdown is the Chronometer, so no line repeats the minutes it shows; no clock appears twice;
 *  - one line per row, no parentheses.
 */
data class NotifCard(
    val kind: Kind,
    /** line 1 — what is happening now */
    val headline: String,
    /** line 2 — one supporting fact (sub-step, end clock, start clock); may be blank */
    val meta: String = "",
    /** «بعدی · عربی ۳ · ۱۶:۴۰» preview row; null = none */
    val next: String? = null,
    /** subject id for icon + colour (null = app icon / accent) */
    val subject: String? = null,
    /** 0..1 progress of the running thing, null = no bar */
    val progress: Float? = null,
    /** wall-clock target of the big countdown, null = none */
    val countdownTo: Long? = null,
    val actions: List<Act> = emptyList(),
    /** v7 icon override: "test" (تست / تحلیل) | "exam" (آزمون جامع) | "review" | null = subject icon */
    val icon: String? = null,
    /** v10: subject of the «بعدی:» session — colours its task-kind icon (null = the app accent) */
    val nextSubject: String? = null,
    /** v13 Android 16 Live Update of the running session (segments / points / chip text); null = a normal notification */
    val live: LiveSpec.Plan? = null,
    /* MyAppCfu 2026-12-11 — a session card in ONE fixed order ([SessionCard]): what / when / status (+ the live countdown) */
    /** what to study: subject + the lesson's real title + amount («اقتصاد دهم درس ۱: کسب و کار و کارآفرینی و ۵ تست»); null = not a session card */
    val what: String? = null,
    /** when: «۱۶:۱۵ تا ۱۶:۴۹» (bidi-safe) */
    val whenRange: String? = null,
    /** status: «در حال مطالعه، تا پایان» … (the countdown, when there is one, is drawn right after it) */
    val status: String? = null,
    /** the block this card is about (one session per card, never two sessions mixed) */
    val blockId: Long? = null,
    /** MyAppCfu 2026-12-22: the separate parts of the session layout ([NotifPrefs.Part]); null = not a session-style card */
    val cells: Cells? = null,
    /** MyAppCfu 2026-12-22: the short state word of the card header «صفر تا فرهنگیان · در حال مطالعه» (null = from [kind]) */
    val badge: String? = null
) {
    /**
     * the bottom-row parts, each its own cell (never merged into one string): [start] «شروع ۱۶:۴۵», [length] «۲۵ دقیقه»,
     * [range] «۱۶:۴۵ تا ۱۷:۱۰», and the LEFT part: a live countdown to [leftTo] labelled [leftLabel] («مانده» / «تا شروع»), or
     * the fixed [leftText] («تمام شد ۱۶:۵۵») when there is nothing to count / the countdown is off.
     */
    data class Cells(val start: String?, val length: String?, val range: String?, val leftLabel: String?, val leftTo: Long?, val leftText: String?)
    enum class Kind(val type: String) {
        BEFORE("before"), START("study"), RUNNING("ongoing"), BREAK("end"), DAY_END("end"), PAUSE("pause"), RESUMED("pause"),
        IDLE("ongoing"), FOCUS("ongoing"), INFO("review"), WAKE("wake"), BED("bed"), LIGHTS_OUT("lights_out")
    }
    /** [what] = action key handled by ActionReceiver; [primary] draws filled */
    /** v9 row 56: [icon] = status glyph drawn on the button: "done" (کامل) | "partial" (ناقص) | "missed" (نخواندم) | null */
    data class Act(val label: String, val what: String, val primary: Boolean = false, val icon: String? = null)

    /** a short signature of what the user sees — identical signatures are never re-posted (tap-safety, see [PostGate]) */
    fun signature(): String = listOf(kind.name, headline, meta, next ?: "", subject ?: "", progress?.let { (it * 20).toInt() } ?: -1,
        countdownTo?.div(1000) ?: 0, actions.joinToString("|") { it.label + ":" + it.what }, what ?: "", whenRange ?: "", status ?: "", blockId ?: -1, cells?.toString() ?: "", badge ?: "").joinToString("¦")
}

object NotifRules {
    private val clock = Regex("[0-9۰-۹]{1,2}:[0-9۰-۹]{2}")
    private val minutes = Regex("[0-9۰-۹]+\\s*(دقیقه|′)")
    val TEACHERS = listOf("استاد", "دبیر", "آقای", "خانم", "کلاس آنلاین", "گاج", "ماز", "خیلی سبز", "قلم‌چی", "کانون", "مهر و ماه", "الگو", "نشر دریافت")

    /** every violation of the notification rules, empty = OK */
    fun violations(c: NotifCard): List<String> {
        val out = mutableListOf<String>()
        val lines = listOfNotNull(c.headline, c.meta.takeIf { it.isNotBlank() }, c.next)
        if (c.actions.size > 3) out += "more than 3 actions"
        if (c.actions.map { it.what }.toSet().size != c.actions.size) out += "duplicate action"
        lines.forEach { l -> if (l.contains('(') || l.contains(')') || l.contains('（')) out += "parenthesis: $l" }
        lines.forEach { l -> if (l.contains('\n')) out += "two lines: $l" }
        val clocks = lines.flatMap { l -> clock.findAll(l).map { it.value }.toList() }
        if (clocks.size != clocks.toSet().size) out += "clock repeated"
        if (c.countdownTo != null && lines.any { minutes.containsMatchIn(it) && it != c.headline && c.kind == NotifCard.Kind.RUNNING }) out += "minutes repeated next to the countdown"
        val mins = lines.flatMap { l -> minutes.findAll(l).map { it.value }.toList() }
        if (mins.size != mins.toSet().size) out += "minutes repeated"
        if (c.meta.isNotBlank() && c.meta == c.headline) out += "meta repeats headline"
        if (c.next != null && c.headline.isNotBlank() && c.next.contains(c.headline) && c.kind != NotifCard.Kind.BEFORE) out += "next repeats headline"
        lines.forEach { l -> TEACHERS.forEach { t -> if (Regex("(^|\\s)" + Regex.escape(t) + "(\\s|$)").containsMatchIn(l)) out += "teacher/course name: $t" } }
        return out
    }
}

/**
 * Tap-safety gate: the root cause of «buttons need several taps» was the chain notification being re-posted with the
 * same (or nearly the same) content several times a second around every boundary and after every tap (status
 * refresh + boundary alarm + ongoing alarm + the running post), and One UI re-inflating the custom view each time, so a
 * tap often landed on a view that was being replaced. Only a real change of what the user sees is posted now.
 */
class PostGate {
    private val last = HashMap<Int, String>()
    /** true = post; false = identical to what is already on screen */
    @Synchronized fun shouldPost(id: Int, signature: String, stillShown: Boolean): Boolean {
        if (stillShown && last[id] == signature) return false
        last[id] = signature; return true
    }
    @Synchronized fun forget(id: Int) { last.remove(id) }
    /** a post made outside [shouldPost] (startForeground) */
    @Synchronized fun markPosted(id: Int, signature: String) { last[id] = signature }
}

/** request codes for action PendingIntents: unique per (chain, action, block) — never shared by two buttons */
object ActionCodes {
    private val WHATS = listOf("start", "snooze", "pause_custom", "done", "partial_quick", "missed", "ext5", "ext10", "ext15", "ext30",
        "notyet", "stop", "resume", "ack", "partial", "focus", "wake_snooze", "wake_up", "bed_ok", "free_pass", "back_to_study")
    fun code(chain: Int, what: String, blockId: Long): Int {
        val w = WHATS.indexOf(what).let { if (it >= 0) it else 64 + (what.hashCode() and 0x3FF) }
        return ((chain and 0x3F) shl 25) or ((w and 0x7FF) shl 14) or ((blockId and 0x3FFF).toInt())
    }
}

/** text alignment for notifications and widgets */
enum class TextAlign(val id: String, val fa: String) {
    RIGHT("right", "راست‌چین"), CENTER("center", "وسط‌چین"), LEFT("left", "چپ‌چین");
    companion object { fun of(id: String?) = entries.firstOrNull { it.id == id } ?: RIGHT }
}

/**
 * Data-driven style catalogue: layout family × colour scheme × progress look × icon shape × countdown size.
 * Every style resolves to a light and a dark palette whose text pairs are ≥ 4.5:1 (checked by [Palette.minContrast]).
 */
object NotifStyles {
    enum class Family(val fa: String) { CARD("کارت"), HERO("ساعت بزرگ"), COMPACT("فشرده"), BAND("نوار رنگی"), SPLIT("دو ستونه") }
    enum class Scheme(val fa: String) { SOFT("رنگ ملایم"), SOLID("رنگ پر"), MONO("ساده"), TINT("رنگ درس روشن"), INK("جوهری") }
    enum class Bar { THICK, THIN, NONE }
    enum class Icon { CIRCLE, SQUARE, NONE }

    data class Style(val id: String, val fa: String, val family: Family, val scheme: Scheme, val bar: Bar, val icon: Icon,
                     val bigClock: Boolean, val strip: Boolean, val subjectColour: Boolean = true)

    private fun s(id: String, fa: String, f: Family, sc: Scheme, bar: Bar = Bar.THICK, icon: Icon = Icon.CIRCLE, big: Boolean = true, strip: Boolean = true, subj: Boolean = true) =
        Style(id, fa, f, sc, bar, icon, big, strip, subj)

    val ALL: List<Style> = listOf(
        s("card_soft", "کارت ملایم", Family.CARD, Scheme.SOFT),
        s("card_solid", "کارت رنگی", Family.CARD, Scheme.SOLID),
        s("card_mono", "کارت ساده", Family.CARD, Scheme.MONO),
        s("card_tint", "کارت رنگ درس", Family.CARD, Scheme.TINT),
        s("card_ink", "کارت جوهری", Family.CARD, Scheme.INK),
        s("card_square", "کارت با آیکن مربع", Family.CARD, Scheme.SOFT, icon = Icon.SQUARE),
        s("card_thin", "کارت با نوار باریک", Family.CARD, Scheme.SOFT, bar = Bar.THIN),
        s("card_app", "کارت رنگ برنامه", Family.CARD, Scheme.SOFT, subj = false),
        s("hero_soft", "ساعت بزرگ ملایم", Family.HERO, Scheme.SOFT),
        s("hero_solid", "ساعت بزرگ رنگی", Family.HERO, Scheme.SOLID),
        s("hero_ink", "ساعت بزرگ جوهری", Family.HERO, Scheme.INK),
        s("hero_mono", "ساعت بزرگ ساده", Family.HERO, Scheme.MONO, strip = false),
        s("hero_tint", "ساعت بزرگ رنگ درس", Family.HERO, Scheme.TINT, icon = Icon.SQUARE),
        s("compact_soft", "فشرده ملایم", Family.COMPACT, Scheme.SOFT, bar = Bar.THIN, big = false),
        s("compact_mono", "فشرده ساده", Family.COMPACT, Scheme.MONO, bar = Bar.THIN, big = false),
        s("compact_solid", "فشرده رنگی", Family.COMPACT, Scheme.SOLID, bar = Bar.THIN, big = false),
        s("compact_noicon", "فشرده بی‌آیکن", Family.COMPACT, Scheme.SOFT, bar = Bar.THIN, icon = Icon.NONE, big = false),
        s("band_soft", "نوار رنگی ملایم", Family.BAND, Scheme.SOFT, strip = false),
        s("band_solid", "نوار رنگی پررنگ", Family.BAND, Scheme.SOLID, strip = false),
        s("band_ink", "نوار جوهری", Family.BAND, Scheme.INK, strip = false),
        s("band_tint", "نوار رنگ درس", Family.BAND, Scheme.TINT, strip = false, icon = Icon.SQUARE),
        s("split_soft", "دو ستونه ملایم", Family.SPLIT, Scheme.SOFT),
        s("split_solid", "دو ستونه رنگی", Family.SPLIT, Scheme.SOLID),
        s("split_mono", "دو ستونه ساده", Family.SPLIT, Scheme.MONO, bar = Bar.THIN),
        s("split_ink", "دو ستونه جوهری", Family.SPLIT, Scheme.INK, icon = Icon.SQUARE),
        s("card_nobar", "کارت بی‌نوار پیشرفت", Family.CARD, Scheme.SOFT, bar = Bar.NONE),
        s("hero_app", "ساعت بزرگ رنگ برنامه", Family.HERO, Scheme.SOFT, subj = false),
        s("split_tint", "دو ستونه رنگ درس", Family.SPLIT, Scheme.TINT, bar = Bar.THIN)
    )
    const val DEFAULT = "card_soft"
    fun of(id: String?) = ALL.firstOrNull { it.id == id } ?: ALL.first { it.id == DEFAULT }

    /** resolved colours of one style in one mode (ARGB) */
    data class Palette(val bg: Int, val fg: Int, val fg2: Int, val accent: Int, val accentOnBg: Int, val iconBg: Int, val iconFg: Int,
                       val btnBg: Int, val btnFg: Int, val btn2Bg: Int, val btn2Fg: Int, val track: Int, val bandBg: Int, val bandFg: Int) {
        /** the smallest text/background contrast in this palette */
        fun minContrast(): Double = listOf(Col.contrast(fg, bg), Col.contrast(fg2, bg), Col.contrast(accentOnBg, bg), Col.contrast(iconFg, iconBg),
            Col.contrast(btnFg, btnBg), Col.contrast(btn2Fg, btn2Bg), Col.contrast(bandFg, bandBg)).min()
    }

    private const val WHITE = 0xFFFFFFFF.toInt()
    private const val INK = 0xFF15171F.toInt()

    /** a text colour on [bg] with ≥ 4.6:1, keeping the hue of [want] when possible */
    /**
     * v9.2 (the user's testPhone shot: «هم‌اکنون: …» tiny and faint): the colour of the «هم‌اکنون» / «بعدی» lines — the card's
     * secondary text at full contrast: opaque (alpha 255, never an alpha-dimmed fg), only 15 % towards the card (fg2 is
     * 30 %), and ≥ 7:1 on the card in day and night.
     */
    fun metaFg(p: Palette): Int = (onBg(Col.mix(p.fg or (0xFF shl 24), p.bg or (0xFF shl 24), 0.15f), p.bg or (0xFF shl 24), 7.0)) or (0xFF shl 24)

    fun onBg(want: Int, bg: Int, min: Double = 4.9): Int {
        val w = want or (0xFF shl 24)
        if (Col.contrast(w, bg) >= min) return w
        // walk towards ink and towards white; take the closer one that reaches [min], else the stronger extreme
        for (step in 1..20) {
            val t = step * 0.05f
            val a = Col.mix(w, INK, t); val b = Col.mix(w, WHITE, t)
            val ok = listOf(a, b).filter { Col.contrast(it, bg) >= min }
            if (ok.isNotEmpty()) return ok.maxBy { Col.contrast(it, bg) }.let { if (ok.size == 2) (if (Col.contrast(a, bg) >= Col.contrast(b, bg)) a else b) else it }
        }
        return if (Col.contrast(INK, bg) >= Col.contrast(WHITE, bg)) INK else WHITE
    }
    /** a background for white text from [accent] (darkened until ≥ 4.6:1) */
    private fun solidBg(accent: Int): Int {
        var c = accent or (0xFF shl 24); var t = 0f
        while (Col.contrast(WHITE, c) < 4.6 && t < 1f) { t += 0.05f; c = Col.mix(accent or (0xFF shl 24), 0xFF000000.toInt(), t) }
        return c
    }

    fun palette(st: Style, subjectColour: Int, appAccent: Int, dark: Boolean): Palette {
        val ac = (if (st.subjectColour) subjectColour else appAccent) or (0xFF shl 24)
        val base = if (dark) 0xFF1E2028.toInt() else WHITE
        val bg = when (st.scheme) {
            Scheme.SOFT -> Col.mix(base, ac, if (dark) 0.10f else 0.06f)
            Scheme.MONO -> if (dark) 0xFF202227.toInt() else 0xFFF7F7F9.toInt()
            Scheme.TINT -> Col.mix(base, ac, if (dark) 0.22f else 0.16f)
            Scheme.INK -> if (dark) 0xFF0F1220.toInt() else 0xFF1B2140.toInt()
            Scheme.SOLID -> solidBg(if (dark) Col.mix(ac, 0xFF000000.toInt(), 0.25f) else ac)
        }
        val fg = onBg(if (Col.relLum(bg) > 0.18) INK else 0xFFF4F5FA.toInt(), bg, 7.0)
        val fg2 = onBg(Col.mix(fg, bg, 0.30f), bg)
        val accentOnBg = if (st.scheme == Scheme.SOLID || st.scheme == Scheme.INK) onBg(Col.mix(ac, WHITE, 0.55f), bg) else onBg(ac, bg)
        val iconBg = if (st.scheme == Scheme.SOLID) Col.mix(bg, WHITE, 0.18f) else solidBg(ac)
        val iconFg = onBg(WHITE, iconBg)
        val btnBg = if (st.scheme == Scheme.SOLID || st.scheme == Scheme.INK) Col.mix(bg, WHITE, 0.88f) else solidBg(if (dark) Col.mix(ac, WHITE, 0.0f) else ac)
        val btnFg = onBg(if (Col.relLum(btnBg) > 0.18) INK else WHITE, btnBg)
        val btn2Bg = Col.mix(bg, if (Col.relLum(bg) > 0.18) INK else WHITE, 0.08f)
        val btn2Fg = onBg(fg, btn2Bg)
        val track = Col.mix(bg, fg, 0.15f)
        val bandBg = solidBg(ac)
        val bandFg = onBg(WHITE, bandBg)
        // v7: every text pair ends ≥ 4.6:1 — a pair the hue-keeping walk could not lift gets ink / white, and a
        // mid-tone fill that neither reaches is darkened / lightened (seen: card_solid, light, indigo button 4.26:1)
        fun pair(fg0: Int, bg0: Int): Pair<Int, Int> {
            var b = bg0; var f = fg0
            repeat(12) {
                if (Col.contrast(f, b) >= 4.6) return f to b
                f = if (Col.contrast(INK, b) >= Col.contrast(WHITE, b)) INK else WHITE
                if (Col.contrast(f, b) >= 4.6) return f to b
                b = if (f == WHITE) Col.mix(b, 0xFF000000.toInt(), 0.12f) else Col.mix(b, WHITE, 0.12f)
            }
            return f to b
        }
        val fgA = pair(fg, bg).first
        val fg2A = pair(fg2, bg).first
        val accA = pair(accentOnBg, bg).first
        val (iconFgA, iconBgA) = pair(iconFg, iconBg)
        val (btnFgA, btnBgA) = pair(btnFg, btnBg)
        val (btn2FgA, btn2BgA) = pair(btn2Fg, btn2Bg)
        val (bandFgA, bandBgA) = pair(bandFg, bandBg)
        return Palette(bg, fgA, fg2A, ac, accA, iconBgA, iconFgA, btnBgA, btnFgA, btn2BgA, btn2FgA, track, bandBgA, bandFgA)
    }

    /**
     * v7 sunrise (wake) / moon (bed) skies: the gradient drawables nv_bg_sunrise / nv_bg_moon (night variants in
     * drawable-night). The palette is checked against every gradient stop, so text reads across the whole card.
     */
    enum class Sky(val day: IntArray, val night: IntArray) {
        SUNRISE(intArrayOf(0xFFFFF1DC.toInt(), 0xFFFFD9B0.toInt(), 0xFFFFC08F.toInt()), intArrayOf(0xFF2C2140.toInt(), 0xFF4A2C45.toInt(), 0xFF6B3A35.toInt())),
        MOON(intArrayOf(0xFFE9EDFF.toInt(), 0xFFD4DCFA.toInt(), 0xFFC2CCF2.toInt()), intArrayOf(0xFF0B1028.toInt(), 0xFF141B3D.toInt(), 0xFF1F2A58.toInt()))
    }
    fun sky(kind: NotifCard.Kind): Sky? = when (kind) {
        NotifCard.Kind.WAKE -> Sky.SUNRISE; NotifCard.Kind.BED, NotifCard.Kind.LIGHTS_OUT -> Sky.MOON; else -> null
    }
    /** the palette on a sky: fg colours chosen against the worst gradient stop */
    fun skyPalette(sky: Sky, dark: Boolean): Palette {
        val stops = if (dark) sky.night else sky.day
        fun worst(c: Int) = stops.minOf { Col.contrast(c, it) }
        val warm = if (sky == Sky.SUNRISE) 0xFF8A3B00.toInt() else 0xFF2A3A8C.toInt()
        val fg = if (dark) 0xFFFFFFFF.toInt() else INK
        val fg2 = if (dark) 0xFFE8E6F2.toInt() else 0xFF33343D.toInt()
        val accent = if (dark) (if (sky == Sky.SUNRISE) 0xFFFFD39A.toInt() else 0xFFC9D3FF.toInt()) else warm
        val btnBg = if (dark) (if (sky == Sky.SUNRISE) 0xFFFFD39A.toInt() else 0xFFC9D3FF.toInt()) else warm
        val btnFg = if (dark) INK else WHITE
        val btn2Bg = if (dark) 0x33FFFFFF else 0x1A000000
        val mid = stops[1]
        val btn2Solid = Col.mix(mid, if (dark) WHITE else 0xFF000000.toInt(), if (dark) 0.2f else 0.1f)
        val iconBg = if (dark) 0xFFFFFFFF.toInt() else warm
        val iconFg = if (dark) warm.let { if (sky == Sky.SUNRISE) 0xFF8A3B00.toInt() else 0xFF1F2A58.toInt() } else WHITE
        check(worst(fg) >= 4.5 && worst(fg2) >= 4.5 && worst(accent) >= 4.5) { "sky palette" }
        return Palette(mid, fg, fg2, accent, accent, iconBg, iconFg, btnBg, btnFg, btn2Solid, fg, Col.mix(mid, fg, 0.15f), btnBg, btnFg)
    }

    /** subject → icon key (vector drawable «nv_ic_<key>») */
    /** MyAppCfu: one subject → glyph mapping for the whole planner ([SubjectIcons]) */
    fun iconKey(subject: String?): String = SubjectIcons.key(subject)
}

/**
 * v7 notification wording — pure, so the «no praise without خواندم» rule is unit-tested.
 * End of a block is NEUTRAL (the app does not know whether he studied); praise exists only in [afterDone].
 */
object NotifTexts {
    /** words that count as praise / completion claims — allowed only in [afterDone] */
    val PRAISE_WORDS = listOf("آفرین", "عالی", "دمت گرم", "باریکلا", "تمام شد", "برنامه‌ی امروز تموم شد", "کامل شد", "تبریک", "خوب بود", "ایول")

    val ACTS_LOG = listOf(NotifCard.Act("خواندم", "done", true), NotifCard.Act("ناقص", "partial_quick"), NotifCard.Act("نخواندم", "missed"))
    /** «توقف» on the button only (the feature stays «توقف برنامه» in the app): the long label was cut on the testPhone */
    val ACTS_START = listOf(NotifCard.Act("شروع", "start", true), NotifCard.Act("۵ دقیقه بعد", "snooze"), NotifCard.Act("توقف", "pause_custom"))
    val ACTS_RUNNING = listOf(NotifCard.Act("خواندم", "done", true), NotifCard.Act("ناقص", "partial_quick"), NotifCard.Act("۵ دقیقه بیشتر", "ext5"))

    /** legacy one-clock form (kept for callers with a title only): «بعدی: X · از ۱۷:۲۵» */
    fun next(title: String?, clock: String?) = if (title == null || clock == null) null else "بعدی: ${NotifWork.phraseOfTitle(title)} · از $clock"
    /**
     * v10 (the user's format): «بعدی: ۱۰ تست ریاضی درس ۲ از کتاب تست · از ۱۶:۵۵». [phrase] is already in that form when it
     * comes from the portions ([NotifWork.phrase]); a bare block title is converted. When the next session starts at a
     * clock the card already shows ([shownClock]: the end of this session or of the break) it says «از همان ساعت».
     */
    fun next(title: String?, startClock: String?, endClock: String? = null, shownClock: String? = null, phrase: String? = null): String? {
        if (title == null || startClock == null) return null
        // the user's format always shows the next start clock, even when it equals this session's end ([shownClock] kept for callers)
        return "بعدی: ${phrase ?: NotifWork.phraseOfTitle(title)} · از $startClock"
    }

    /** status lines of line 1 (the task itself is on line 2 in the user's «هم‌اکنون:» form) */
    /** v12: the title says the action; the task and the clock range are the two lines under it */
    const val START_TITLE = "شروع جلسه"
    const val RUNNING_TITLE = "در حال مطالعه"
    const val BEFORE_TITLE = "جلسه‌ی بعدی"
    const val REVIEW_TITLE = "مرور: ۳ نکته از حفظ، بعد چک کن"

    /**
     * Line budgets in characters, measured on the v7 layouts at 411dp (V7Shots.notificationTypes checks real pixel
     * widths): line 1 is bold 14.5–15.5sp, line 2 is 12.5–13sp. A card with the big countdown has less room on line 1.
     */
    const val HEAD_MAX = 33
    const val HEAD_MAX_TIMER = 26
    const val META_MAX = 40
    private val VERBS = listOf("خواندن ", "تست‌زنی ", "حل ")

    /**
     * Fits a block title into line 1: if it is too long, the part after « · » moves to the front of line 2, then the
     * leading verb is dropped (the type icon already says it). Returns line 1 to line 2.
     */
    fun compact(title: String, meta: String, timer: Boolean): Pair<String, String> {
        val max = if (timer) HEAD_MAX_TIMER else HEAD_MAX
        var head = title.trim(); var tail = ""
        if (head.length > max) { val i = head.indexOf(" · "); if (i > 0) { tail = head.substring(i + 3).trim(); head = head.substring(0, i).trim() } }
        // v10: the engine's video title «فیلم آموزشی … — دقیقه ۰ تا ۵۰» splits at its dash
        if (head.length > max) { val i = head.indexOf(" — دقیقه"); if (i > 0) { tail = listOf(head.substring(i + 3).trim(), tail).filter { it.isNotBlank() }.joinToString(" · "); head = head.substring(0, i).trim() } }
        if (head.length > max) VERBS.firstOrNull { head.startsWith(it) }?.let { head = head.removePrefix(it).trim() }
        // v9: the moved-out part of the title and the time meta are joined with « — » (was « · », which sep() then turned
        // into «، » next to a digit: «دقیقه ۰ تا ۱۵، ۳۰ دقیقه · تا ۱۶:۱۵» read as one garbled number list)
        // v10: the moved-out part is relabelled in full words («دقیقه ۰ تا ۱۵» → «فیلم: دقیقه‌ی ۰ تا ۱۵»), and the parts are
        // joined with « · » (shown as «، ») — the session clock is its own explicit part «جلسه ۱۶:۰۰ تا ۱۶:۳۰»
        return head to listOf(tail.split(" · ").joinToString(" · ") { NotifWork.words(it) }, meta).filter { it.isNotBlank() }.joinToString(" · ")
    }

    /**
     * One message on two one-line rows: short text stays on line 1; a longer one is cut at a word boundary near the
     * middle, preferring a sentence break, so neither row is ever wider than its box.
     */
    fun twoLines(text: String): Pair<String, String> {
        val t = text.trim()
        if (t.length <= HEAD_MAX) return t.removeSuffix(".") to ""
        var best = -1; var bestCost = Double.MAX_VALUE
        for (i in t.indices) {
            if (t[i] != ' ') continue
            val head = t.substring(0, i).trimEnd(); val rest = t.substring(i + 1).trim()
            if (head.isEmpty() || rest.isEmpty()) continue
            // a row wider than its box costs most; then a break outside a sentence end; then an uneven split
            val over = maxOf(0, head.length - HEAD_MAX) + maxOf(0, rest.length - META_MAX)
            var cost = over * 100.0 + Math.abs(head.length - rest.length * 0.87) * 0.2
            if (head.last() !in ".؛،؟!:—") cost += 5.0
            if (head.count { it == '«' } != head.count { it == '»' }) cost += 50.0
            if (cost < bestCost) { bestCost = cost; best = i }
        }
        if (best < 0) return t to ""
        val head = t.substring(0, best).trimEnd().removeSuffix(".").removeSuffix("،")
        return head to t.substring(best + 1).trim().removeSuffix(".")
    }

    /** v9: no parentheses («(۲)»، «(ویژهٔ …)» of book titles), no stray «′ ' » after a number, one space — every line */
    fun plain(c: NotifCard): NotifCard = c.copy(headline = NotifWork.words(NotifPlain.clean(c.headline)), meta = NotifWork.words(NotifPlain.clean(c.meta)), next = c.next?.let { NotifWork.words(NotifPlain.clean(it)) })


    /**
     * v10 start card (the user 2026-12-05, shots device-shot + device-shot): line 1 = status, line 2 =
     * «هم‌اکنون: فیلم پیش‌نیاز ریاضی هفتم از دقیقه‌ی ۰ تا ۱۵ · ۱۶:۰۰ تا ۱۶:۳۰», «بعدی:» row = the next session.
     * [phrase] = the task from the portions ([NotifWork.phrase]); null = converted from [title]. [startClock] null =
     * end − [minutes].
     */
    fun start(title: String, minutes: String, endClock: String, next: String?, subject: String?, startClock: String? = null, phrase: String? = null): NotifCard {
        val st = startClock ?: NotifWork.startOf(endClock, minutes)
        return plain(NotifCard(NotifCard.Kind.START, START_TITLE, NotifWork.now("هم‌اکنون", phrase ?: NotifWork.phraseOfTitle(NotifPlain.clean(title)), st, endClock), next, subject, actions = ACTS_START))
    }

    /** running: line 1 = the current step (or «در حال مطالعه»), line 2 = «هم‌اکنون: … · ۱۶:۰۰ تا ۱۶:۳۰»; the countdown is the Chronometer */
    fun running(title: String, sub: String, next: String?, subject: String?, progress: Float, endAt: Long,
                startClock: String? = null, endClock: String? = null, phrase: String? = null): NotifCard {
        val step = NotifWork.words(NotifPlain.clean(sub)).trim()
        val head = if (step.isBlank() || step.startsWith("تا ")) RUNNING_TITLE else step.replace(Regex("\\s*·\\s*"), " ")
        val end = endClock ?: step.takeIf { it.startsWith("تا ") }?.removePrefix("تا ")?.trim()
        return plain(NotifCard(NotifCard.Kind.RUNNING, head, NotifWork.now("هم‌اکنون", phrase ?: NotifWork.phraseOfTitle(NotifPlain.clean(title)), startClock, end),
            next, subject, progress, endAt, ACTS_RUNNING))
    }

    /** end of the block: neutral question «جلسه تموم شد؛ خوندی؟», «تموم‌شده: … · ۱۶:۰۰ تا ۱۶:۳۰», exactly the three log buttons */
    fun end(title: String, next: String?, subject: String?, last: Boolean, startClock: String? = null, endClock: String? = null, phrase: String? = null) =
        plain(NotifCard(if (last) NotifCard.Kind.DAY_END else NotifCard.Kind.BREAK, END_TITLE,
            NotifWork.now("تموم‌شده", phrase ?: NotifWork.phraseOfTitle(NotifPlain.clean(title)), startClock, endClock), next, subject, actions = ACTS_LOG))
    const val END_TITLE = "جلسه تموم شد؛ خوندی؟"

    /** v10 review start: line 1 = how to review, line 2 = «هم‌اکنون: مرور عربی یازدهم درس ۳ · ۱۷:۰۰ تا ۱۷:۱۵» */
    fun reviewStart(lessonTitles: List<String>, minutes: Int, endClock: String, next: String?, subject: String?, startClock: String? = null): NotifCard {
        val st = startClock ?: NotifWork.startOf(endClock, minutes.toString())
        val names = lessonTitles.map { NotifPlain.clean(it).removePrefix("مرور — ").removePrefix("مرور ").trim() }.filter { it.isNotBlank() }.distinct()
        // «مرور درس X»; when X already names the lesson («عربی یازدهم درس ۳») the word «درس» is not doubled
        val what = names.singleOrNull()?.let { x -> if (Regex("(^|\\s)درس(\\s|$)").containsMatchIn(x)) "مرور $x" else "مرور درس $x" }
            ?: "مرور ${ir.konkur.engine.Fa.digits(names.size.coerceAtLeast(1))} درس"
        return plain(NotifCard(NotifCard.Kind.START, REVIEW_TITLE, NotifWork.now("هم‌اکنون", NotifWork.words(what), st, endClock), next, subject, actions = ACTS_START, icon = "review"))
    }

    /** before a session: «بعدی: … · ۱۶:۰۰ تا ۱۶:۳۰» (the countdown runs to its start) */
    fun before(title: String, startClock: String, subject: String?, startAt: Long, endClock: String? = null, phrase: String? = null): NotifCard {
        val ph = phrase ?: NotifWork.phraseOfTitle(NotifPlain.clean(title))
        val meta = if (endClock != null) NotifWork.now("بعدی", ph, startClock, endClock) else "بعدی: $ph · از $startClock"
        return plain(NotifCard(NotifCard.Kind.BEFORE, BEFORE_TITLE, meta, null, subject, countdownTo = startAt, actions = listOf(NotifCard.Act("شروع از الان", "start", true))))
    }

    /** v10 wake / bed / idle lines: the first session with its task and clock range */
    fun firstSession(prefix: String, title: String, startClock: String, endClock: String?, phrase: String? = null) =
        NotifWork.now(prefix, phrase ?: NotifWork.phraseOfTitle(NotifPlain.clean(title)), startClock, endClock)
    /** the break after «خواندم»: «استراحت ۱۶:۳۰ تا ۱۶:۴۰» */
    fun breakLine(fromClock: String, toClock: String) = "استراحت $fromClock تا $toClock"

    private val PRAISE = listOf("آفرین · ثبت شد", "عالی بود · ثبت شد", "دمت گرم · یه جلسه جلوتری", "ایول · همین‌جوری ادامه بده",
        "آفرین · یه قدم نزدیک‌تر", "خوب بود · ثبت شد", "باریکلا · این جلسه مال تو شد", "عالی · یه درس دیگه هم رفت تو جیب")
    private val PRAISE_LAST = listOf("آفرین · برنامه‌ی امروز تموم شد", "عالی · امروز کامل شد", "دمت گرم · امروز رو بردی", "ایول · امروز تمام شد")

    /** praise after «خواندم» — never the same line twice in a row ([lastIndex] = previous pick) */
    fun afterDone(seed: Int, lastIndex: Int, last: Boolean, breakLine: String?, next: String?): Pair<NotifCard, Int> {
        val pool = if (last) PRAISE_LAST else PRAISE
        var i = Math.floorMod(seed, pool.size); if (i == lastIndex) i = (i + 1) % pool.size
        return NotifCard(NotifCard.Kind.INFO, pool[i], breakLine.orEmpty(), next, "break") to i
    }
    /** «ناقص»: one short follow-up */
    fun afterPartial(next: String?) = NotifCard(NotifCard.Kind.INFO, "ثبت شد · بقیه‌اش می‌ره برای بعد", "", next, null)
    /** «نخواندم»: the tone line ([ToneCenter]) */
    fun afterMissed(line: String, next: String?): NotifCard { val (h, m) = twoLines(line); return NotifCard(NotifCard.Kind.INFO, h, m, next, null) }
}


/**
 * v12 (device shots device-shot / device-shot, test phone One UI 7): the chain notification is now the STANDARD template —
 * the custom RemoteViews (title + 2–3 wrapped body lines + in-view button pills) overflowed the collapsed height on One
 * UI, so the pills were clipped to thin lines, «تا ۱۷:۴۰» wrapped alone, the task-kind icon floated beside the text and
 * the title was centred. Pure Kotlin so the split is unit-tested on the JVM.
 *  - [Parts.name]   = contentText: the subject / lesson, one line (the system ellipsizes it);
 *  - [Parts.range]  = subText: «۱۷:۰۶ تا ۱۷:۴۰» as ONE unbreakable unit (RLI … PDI, each clock LRI-isolated, NBSPs);
 *  - [Parts.detail] = page / video detail («از صفحه‌ی ۱۰ تا ۱۳»), shown only in the expanded BigTextStyle.
 */
object NotifStd {
    data class Parts(val name: String, val detail: String, val range: String?)

    const val NBSP = '\u00A0'
    private const val LRI = '\u2066'; private const val RLI = '\u2067'; private const val PDI = '\u2069'
    private const val CLK = "[\\u2066\\u2068]?[0-9۰-۹]{1,2}:[0-9۰-۹]{2}\\u2069?"
    /** trailing « · ۱۶:۰۰ تا ۱۶:۳۰» / « · تا ۱۶:۳۰» / « · از ۱۶:۰۰» of a meta line */
    private val TAIL = Regex("\\s*[·،]\\s*(?:($CLK)\\s*تا\\s*($CLK)|تا\\s*($CLK)|از\\s*($CLK))\\s*$")
    private val LABEL = Regex("^\\s*(?:هم‌اکنون|تموم‌شده|تمام‌شده|اولین جلسه)\\s*[:：]\\s*")
    /** where the page / minute / extra detail of a phrase starts */
    private val DETAIL = Regex("\\s+(?:از\\s+)?(?:صفحه‌ی|صفحه|صفحات|دقیقه‌ی|فیلم:)\\s|\\s+از\\s+(?:کتاب|کمک|جزوه|آزمون)|\\s*[،·]\\s*")

    private fun bare(c: String) = c.filter { it != LRI && it != PDI && it != '\u2068' }
    private fun iso(c: String) = "\u2068${bare(c)}$PDI"

    /** «۱۷:۰۶ تا ۱۷:۴۰» that never breaks: one RTL isolate, LTR-isolated clocks, non-breaking spaces around «تا» */
    fun range(start: String?, end: String?): String? = when {
        start != null && end != null -> "$RLI${iso(start)}${NBSP}تا$NBSP${iso(end)}$PDI"
        end != null -> "${RLI}تا$NBSP${iso(end)}$PDI"
        start != null -> "${RLI}از$NBSP${iso(start)}$PDI"
        else -> null
    }

    /**
     * v15.1 (D, the user's One UI shot «کار سبک مرور درس ف… · ۰۰:۳۸ تا …:۰۰»): the collapsed line was «name · range» ellipsized
     * as ONE string, and the width estimate of the range differed from the drawn text, so the system cut the range too.
     * Now the name is shortened meaningfully first ([shortName]), then whole words are dropped («…») until the EXACT string
     * that will be drawn fits [cap] by [measure]; the range is never cut — if not even one word fits, the range is shown alone.
     */
    fun fitLine(name: String, range: String?, cap: Float, measure: (String) -> Float, sep: String = " · "): String {
        val n0 = shortName(name)
        if (range == null) return n0
        fun join(n: String) = if (n.isBlank()) range else n + sep + range
        if (measure(join(n0)) <= cap) return join(n0)
        val words = n0.split(' ').filter { it.isNotBlank() }.toMutableList()
        while (words.size > 1) {
            words.removeAt(words.lastIndex)
            val t = join(words.joinToString(" ").trimEnd('،', '·', '—', ' ') + "…")
            if (measure(t) <= cap) return t
        }
        return range
    }
    private val KIND_WORDS = listOf("کار سبک ", "کار سبک: ")
    /** «کار سبک مرور درس فیزیک» → «مرور درس فیزیک» (the kind words go when the rest still names the task) */
    fun shortName(name: String): String {
        var t = name.trim()
        KIND_WORDS.firstOrNull { t.startsWith(it) && t.length - it.length >= 6 }?.let { t = t.removePrefix(it).trim() }
        return t
    }

    fun split(meta: String): Parts {
        var t = meta.trim()
        var r: String? = null
        TAIL.find(t)?.let { m ->
            val g = m.groupValues
            r = when { g[1].isNotEmpty() -> range(g[1], g[2]); g[3].isNotEmpty() -> range(null, g[3]); else -> range(g[4], null) }
            t = t.substring(0, m.range.first).trim()
        }
        t = t.replace(LABEL, "").trim()
        val d = DETAIL.find(t)
        val name = if (d != null && d.range.first > 0) t.substring(0, d.range.first).trim() else t
        val detail = if (d != null && d.range.first > 0) t.substring(d.range.first).trim().trimStart('،', '·', ' ').trim() else ""
        return Parts(name, detail, r)
    }
}

/**
 * v12: what every chain notification shows, as text lines (pure, unit-tested) — the ONE model behind the custom
 * font view ([NotifFace]) and the system-font fallback ([Notifications.build]):
 *  - [title]  the action («شروع جلسه», «جلسه تموم شد؛ خوندی؟», «جلسه‌ی بعدی», «استراحت» …);
 *  - [name]   the subject + short task, ONE line, ellipsized by the renderer;
 *  - [range]  «۱۷:۰۶ تا ۱۷:۴۰» as one unbreakable unit, drawn after the name on the same line;
 *  - [details] expanded view only: page / video detail, «بعدی: …» / the day line.
 */
object NotifLines {
    data class Lines(val title: String, val name: String, val range: String?, val details: List<String>)

    fun of(c: NotifCard): Lines {
        val p = NotifStd.split(c.meta)
        val name = p.name.ifBlank { if (c.meta.isBlank()) c.next.orEmpty() else c.meta }
        val details = listOfNotNull(p.detail.takeIf { it.isNotBlank() }, c.next?.takeIf { it.isNotBlank() && c.meta.isNotBlank() })
        return Lines(c.headline, name, p.range, details)
    }
}
