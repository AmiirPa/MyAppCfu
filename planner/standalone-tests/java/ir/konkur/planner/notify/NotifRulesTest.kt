package ir.konkur.planner.notify

import ir.konkur.planner.art.Col
import org.junit.Assert.*
import org.junit.Test

/** v7 notification rules: pure, no Android */
class NotifRulesTest {
    private val now = 1_800_000_000_000L
    private fun all(): List<NotifCard> = listOf(
        NotifTexts.before("منطق دهم درس ۲", "۱۶:۳۰", "philosophy_logic", now),
        NotifTexts.start("عربی یازدهم درس ۳", "۴۵", "۱۷:۱۵", NotifTexts.next("تاریخ دهم درس ۴", "۱۷:۲۵"), "arabic"),
        NotifTexts.running("عربی یازدهم درس ۳", "درسنامه · صفحه ۲۸ تا ۳۰", NotifTexts.next("تاریخ", "۱۷:۲۵"), "arabic", 0.4f, now),
        NotifTexts.end("تحلیل تست‌های علوم و فنون دهم", NotifTexts.next("روان‌شناسی", "۱۶:۴۰"), "literature", false),
        NotifTexts.end("جامعه‌شناسی", null, "sociology", true),
        NotifTexts.afterPartial(null), NotifTexts.afterMissed("این ساعت دیگه برنمی‌گرده.", null))

    @Test fun maxThreeActionsEachFactOnce() {
        all().forEach { c -> assertEquals("${c.headline}: ${NotifRules.violations(c)}", emptyList<String>(), NotifRules.violations(c)) }
        (0..20).forEach { i -> assertEquals(emptyList<String>(), NotifRules.violations(NotifTexts.afterDone(i, i - 1, i % 2 == 0, "استراحت تا ۱۶:۴۰", null).first)) }
    }

    @Test fun endOfBlockIsNeutralWithExactlyTheThreeLogButtons() {
        listOf(true, false).forEach { last ->
            val c = NotifTexts.end("تحلیل تست‌ها", null, null, last)
            assertEquals(listOf("خواندم", "ناقص", "نخواندم"), c.actions.map { it.label })
            assertTrue(c.actions.none { it.what.startsWith("ext") })
        }
        assertTrue("extend only in the running notification", NotifTexts.ACTS_RUNNING.any { it.label == "۵ دقیقه بیشتر" })
    }

    /** no praise / completion wording is reachable without a DONE action */
    @Test fun noPraiseWithoutDone() {
        val withoutDone = all()
        for (c in withoutDone) for (w in NotifTexts.PRAISE_WORDS)
            assertFalse("«$w» in «${c.headline} ${c.meta}» without خواندم", (c.headline + " " + c.meta + " " + (c.next ?: "")).contains(w))
        // praise does come after خواندم
        val (p, _) = NotifTexts.afterDone(1, -1, false, null, null)
        assertTrue(NotifTexts.PRAISE_WORDS.any { p.headline.contains(it) })
    }

    /** v7 bug (user test): bedtime / wake / focus lines never praise or claim «تموم شد» — only خواندم does */
    @Test fun noPraiseInWakeBedPools() {
        val pools = WakePlan.wakeLines + WakePlan.bedPrepLines + WakePlan.lightsOutLines
        for (l in pools) for (w in NotifTexts.PRAISE_WORDS + listOf("تموم شد")) assertFalse("«$w» in «$l»", l.contains(w))
        // the end-of-block card carries only the neutral question; its three buttons are the only way to praise
        val end = NotifTexts.end("عربی یازدهم درس ۳", null, "arabic", false)
        assertEquals("جلسه تموم شد؛ خوندی؟", end.headline)
        assertEquals(3, end.actions.size)
    }

    @Test fun praiseNeverTwiceInARow() {
        var last = -1; var prev = ""
        repeat(50) { i -> val (c, idx) = NotifTexts.afterDone(i % 3, last, false, null, null); assertNotEquals(prev, c.headline); prev = c.headline; last = idx }
    }

    @Test fun distinctPendingIntentCodesPerAction() {
        val whats = listOf("start", "snooze", "pause_custom", "done", "partial_quick", "missed", "ext5", "ext10", "ack", "resume")
        for (block in listOf(1L, 2L, 777L, 16383L)) {
            val codes = whats.map { ActionCodes.code(BlockNotifs.CHAIN_ID, it, block) }
            assertEquals("block $block", whats.size, codes.toSet().size)
        }
        val across = (1L..200L).flatMap { b -> whats.map { ActionCodes.code(BlockNotifs.CHAIN_ID, it, b) } }
        assertEquals(across.size, across.toSet().size)
    }

    /** the ticker / status refresh posts only when what the user sees changes */
    @Test fun postGateSkipsIdenticalContent() {
        val g = PostGate()
        val c = all()[2]
        var posts = 0
        repeat(60) { if (g.shouldPost(4300, c.signature(), stillShown = posts > 0)) posts++ }   // 60 refreshes, same content
        assertEquals(1, posts)
        if (g.shouldPost(4300, c.copy(meta = "تست ۱ تا ۱۰").signature(), true)) posts++
        assertEquals("real change → one post", 2, posts)
        if (g.shouldPost(4300, c.copy(meta = "تست ۱ تا ۱۰").signature(), stillShown = false)) posts++
        assertEquals("dismissed → re-post", 3, posts)
    }

    @Test fun catalogueHas25PlusStylesAllReadable() {
        assertTrue(NotifStyles.ALL.size >= 25)
        assertEquals(NotifStyles.ALL.size, NotifStyles.ALL.map { it.id }.toSet().size)
        val subjects = listOf(0xFF5C6BC0, 0xFFE57373, 0xFF26A69A, 0xFFFFB74D, 0xFFD4E157, 0xFF29B6F6, 0xFF8D6E63).map { it.toInt() }
        for (st in NotifStyles.ALL) for (s in subjects) for (dark in listOf(false, true)) {
            val p = NotifStyles.palette(st, s, 0xFF5B6CF0.toInt(), dark)
            assertTrue("${st.id} dark=$dark ${Integer.toHexString(s)} min=${p.minContrast()}", p.minContrast() >= 4.5)
        }
    }

    @Test fun statusIconPerType() {
        val kinds = listOf(NotifCard(NotifCard.Kind.START, "x"), NotifCard(NotifCard.Kind.BREAK, "x"), NotifCard(NotifCard.Kind.INFO, "x", icon = "review"),
            NotifCard(NotifCard.Kind.RUNNING, "x", icon = "test"), NotifCard(NotifCard.Kind.START, "x", icon = "exam"),
            NotifCard(NotifCard.Kind.WAKE, "x"), NotifCard(NotifCard.Kind.BED, "x"))
        val ids = kinds.map { Notifications.statusIcon(it) }
        assertEquals("study/break/review/test/exam/wake/bed each its own drawable", kinds.size, ids.toSet().size)
    }

    /** item 11: review notification «مرور درس X · ۱۵ دقیقه», arrow-over-book icon */
    @Test fun reviewNotificationWording() {
        val c = NotifTexts.reviewStart(listOf("مرور — عربی یازدهم درس ۳"), 15, "۱۷:۱۵", null, "arabic")
        // X already names the lesson → «درس» is not doubled; a bare subject keeps «مرور درس X»
        // v10 (the user 2026-12-05, shot 1796475829357): line 1 = how to review, line 2 = «هم‌اکنون: مرور X · start تا end»
        // (was «مرور X · ۱۵ دقیقه» on line 1 and «… · تا ۱۷:۱۵» on line 2)
        assertEquals(NotifTexts.REVIEW_TITLE, c.headline)
        assertEquals("هم‌اکنون: مرور عربی یازدهم درس ۳ · ۱۷:۰۰ تا ۱۷:۱۵", c.meta)
        assertEquals("هم‌اکنون: مرور درس تاریخ · ۱۷:۰۰ تا ۱۷:۱۵", NotifTexts.reviewStart(listOf("تاریخ"), 15, "۱۷:۱۵", null, null).meta)
        val long = NotifTexts.reviewStart(listOf("علوم و فنون دهم درس ۱ و ۲"), 15, "۱۷:۱۵", null, null)
        assertTrue(long.headline.length <= NotifTexts.HEAD_MAX); assertEquals("هم‌اکنون: مرور علوم و فنون دهم درس ۱ و ۲ · ۱۷:۰۰ تا ۱۷:۱۵", long.meta)
        assertEquals(R_REVIEW(), Notifications.statusIcon(c))
        assertEquals(emptyList<String>(), NotifRules.violations(c))
        assertEquals("هم‌اکنون: مرور ۲ درس · ۱۶:۵۰ تا ۱۷:۱۵", NotifTexts.reviewStart(listOf("عربی ۳", "تاریخ ۴"), 25, "۱۷:۱۵", null, null).meta)
    }
    private fun R_REVIEW() = ir.konkur.planner.R.drawable.ic_stat_review

    /** wake / bed skies: text reads on every gradient stop, light and dark */
    @Test fun skyPalettesReadable() {
        for (sky in NotifStyles.Sky.entries) for (dark in listOf(false, true)) {
            val p = NotifStyles.skyPalette(sky, dark)
            for (stop in if (dark) sky.night else sky.day) {
                assertTrue("$sky dark=$dark fg", ir.konkur.planner.art.Col.contrast(p.fg, stop) >= 4.5)
                assertTrue("$sky dark=$dark fg2", ir.konkur.planner.art.Col.contrast(p.fg2, stop) >= 4.5)
            }
            assertTrue(ir.konkur.planner.art.Col.contrast(p.btnFg, p.btnBg) >= 4.5)
            assertTrue(ir.konkur.planner.art.Col.contrast(p.iconFg, p.iconBg) >= 4.5)
        }
        assertEquals(NotifStyles.Sky.SUNRISE, NotifStyles.sky(NotifCard.Kind.WAKE)); assertEquals(NotifStyles.Sky.MOON, NotifStyles.sky(NotifCard.Kind.BED))
    }

    @Test fun alignmentDefaultRight() {
        assertEquals(TextAlign.RIGHT, TextAlign.of(null)); assertEquals(TextAlign.CENTER, TextAlign.of("center")); assertEquals(TextAlign.LEFT, TextAlign.of("left"))
    }

    /** every fixed tone line (آرام / جدی / تند / check-in) fits the two one-line rows of the «نخواندم» card */
    @Test fun toneLinesFitTwoRows() {
        val e = ir.konkur.engine.ToneEngine
        val all = e.calm + e.serious + e.harsh + e.checkIns
        assertTrue(all.size >= 60)
        for (m in all) {
            val t = m.text.replace("{m}", "۱۲۰").replace("{w}", "۳۴۰").replace("{d}", "۲۴۰").replace("{b}", "۴۵").replace("{s}", "علوم و فنون")
            val (h, r) = NotifTexts.twoLines(t)
            assertTrue("line 1 too long: $h", h.length <= NotifTexts.HEAD_MAX)
            assertTrue("line 2 too long: $r", r.length <= NotifTexts.META_MAX)
            assertEquals("words lost: $t", t.replace(Regex("[.،]"), "").replace(" ", ""), (h + r).replace(Regex("[.،]"), "").replace(" ", ""))
            assertEquals(emptyList<String>(), NotifRules.violations(NotifTexts.afterMissed(t, null)))
        }
    }

    /** a long block title never overflows line 1: the « · » part moves to line 2, then the verb goes */
    @Test fun longTitlesAreCompacted() {
        val s = NotifTexts.start("خواندن عربی یازدهم درس ۳ · صفحه ۲۵ تا ۳۲", "۴۵", "۱۷:۱۵", null, "arabic")
        // v10 (the user 2026-12-05, shots 1000009931 + 1796475829357): line 1 is a short status, the whole task goes to line 2
        // as «هم‌اکنون: <book> درس n از صفحه‌ی X تا Y · start تا end» (was «خواندن عربی یازدهم درس ۳» + «صفحه ۲۵ تا ۳۲ — ۴۵ دقیقه تا ۱۷:۱۵»)
        assertEquals(NotifTexts.START_TITLE, s.headline); assertEquals("هم‌اکنون: عربی یازدهم درس ۳ از صفحه‌ی ۲۵ تا ۳۲ · ۱۶:۳۰ تا ۱۷:۱۵", s.meta)
        val r = NotifTexts.running("تست‌زنی علوم و فنون دهم درس ۱ · ۲۰ تست", "تست ۱ تا ۲۰", null, null, 0.2f, 1L)
        assertTrue(r.headline.length <= NotifTexts.HEAD_MAX_TIMER); assertEquals("تست ۱ تا ۲۰", r.headline); assertEquals("هم‌اکنون: ۲۰ تست علوم و فنون دهم درس ۱", r.meta)
        val m = NotifTexts.start("خواندن منطق دهم درس ۲", "۳۰", "۱۰:۰۰", null, null)
        assertTrue(m.headline.length <= NotifTexts.HEAD_MAX); assertEquals("هم‌اکنون: منطق دهم درس ۲ · ۰۹:۳۰ تا ۱۰:۰۰", m.meta)
    }

    /** every notification state (Kind) × every style × light/dark: the palette its card is drawn with is readable */
    @Test fun everyStateReadableInBothThemes() {
        val subjects = listOf(0xFF5C6BC0, 0xFFE57373, 0xFF26A69A, 0xFFFFB74D, 0xFF29B6F6).map { it.toInt() }
        for (k in NotifCard.Kind.entries) for (st in NotifStyles.ALL) for (s in subjects) for (dark in listOf(false, true)) {
            val sky = NotifStyles.sky(k)
            val p = if (sky != null) NotifStyles.skyPalette(sky, dark) else NotifStyles.palette(st, s, 0xFF5B6CF0.toInt(), dark)
            assertTrue("$k ${st.id} dark=$dark min=${p.minContrast()}", p.minContrast() >= 4.5)
            // dark theme: text is light on a dark card (the v6 bug was grey-on-grey)
            if (dark && sky == null) assertTrue("$k ${st.id} dark text not light", ir.konkur.planner.art.Col.contrast(p.fg, 0xFF000000.toInt()) > ir.konkur.planner.art.Col.contrast(p.fg, 0xFFFFFFFF.toInt()))
        }
    }

    /** item 3: the end-of-block line reaches the screen exactly, three log buttons, no praise */
    @Test fun endNoticeShownExactly() {
        val c = NotifTexts.end("تحلیل تست‌های غلط", null, null, false)
        assertEquals(Notifications.RLM + "جلسه تموم شد؛ خوندی؟", Notifications.rtl(c.headline))
        assertEquals(listOf("خواندم", "ناقص", "نخواندم"), c.actions.map { it.label })
        assertEquals(Notifications.RLM + "صفحه ۲۵، ۴۵ دقیقه", Notifications.rtl("صفحه ۲۵ · ۴۵ دقیقه"))
    }
}
