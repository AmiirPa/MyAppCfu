package ir.konkur.planner.v14

import ir.konkur.planner.data.TodayRows
import ir.konkur.planner.notify.NextUp
import ir.konkur.planner.notify.NotifCard
import ir.konkur.planner.notify.NotifTexts
import ir.konkur.planner.notify.NotifTidy
import ir.konkur.planner.notify.NotifLines
import ir.konkur.planner.notify.NotifStd
import ir.konkur.planner.notify.SessionLines
import ir.konkur.planner.notify.SessionText
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/**
 * v15.1 (the user 2026-12-08 00:42–00:57):
 *  (A) «لایتنر صبح» 06:20 twice (one running, one pending) → hidden on Today and not re-inserted by the re-plan;
 *  (B) the 06:40–16:00 gap called «شام، …» → the day's routine (مدرسه / تدریس، ناهار …) are rows; «شام» only in the evening;
 *  (D) the ongoing notification «کار سبک مرور درس ف… · ۰۰:۳۸ تا …:۰۰» → a clock range is never cut;
 *  (F) no user-visible «لایتنر» anywhere (Kotlin literals of app + engine, bundled data files).
 */
class V151Test {
    private val range = "۰۰:۳۸ تا ۰۱:۰۰"
    /** a crude width model: every char 1 unit (bidi isolates 0) — the fitter must keep the range whole for EVERY cap */
    private val measure: (String) -> Float = { s -> s.count { it !in "\u2066\u2067\u2068\u2069\u200F\u200E" }.toFloat() }

    @Test fun rangeNeverCut() {
        val r = NotifStd.range("۰۰:۳۸", "۰۱:۰۰")!!
        for (cap in 8..80) {
            val line = NotifStd.fitLine("کار سبک مرور درس فیزیک یازدهم فصل ۲", r, cap.toFloat(), measure)
            assertTrue("range whole at cap $cap: $line", line.contains(r))
            assertTrue("fits or range alone at cap $cap", measure(line) <= cap || line == r)
            // the name is cut only at a word boundary («…» after a whole word), never inside the clock
            val name = line.removeSuffix(r).removeSuffix(" · ")
            if (name.endsWith("…")) assertTrue(name, "کار سبک مرور درس فیزیک یازدهم فصل ۲".contains(name.removeSuffix("…").trim()))
            assertFalse(line.replace(r, "").contains(":"))
        }
        // the kind words go first: the subject / lesson stays whole when it fits
        assertEquals("مرور درس فیزیک · $r", NotifStd.fitLine("کار سبک مرور درس فیزیک", r, 40f, measure).replace(NotifStd.range("۰۰:۳۸", "۰۱:۰۰")!!, r))
    }

    @Test fun startCardKeepsRangeApart() {
        val l = NotifLines.Lines("شروع جلسه", "فارسی دوازدهم درس ۱۶ از صفحه‌ی ۱۰ تا ۱۳", "\u2067\u2066۲۱:۳۵\u2069\u00A0تا\u00A0\u2066۲۱:۵۷\u2069\u2069", emptyList())
        val s = SessionText.start(l)
        assertEquals(l.range, s.range)
        assertFalse("no clock in the ellipsized name line: ${s.name}", s.name.contains("۲۱:۳۵") || s.name.contains("۲۱:۵۷"))
    }

    @Test fun nextLineClockFirstAndWhole() {
        val n = SessionLines.next(100, SessionLines.Slot(1, 100, 16 * 60, 16 * 60 + 33), "ریاضی و آمار دهم درس ۱ از صفحه‌ی ۱۰ تا ۱۲")
        val clean = SessionText.clean(n)
        assertTrue(clean, clean.startsWith("بعدی · ساعت ۱۶:۰۰"))
    }

    @Test fun routineRowsAndHonestGaps() {
        val sessions = listOf(TodayRows.Sess(1, 6 * 60 + 20, 6 * 60 + 40, 0), TodayRows.Sess(2, 16 * 60, 16 * 60 + 33, 10),
            TodayRows.Sess(3, 16 * 60 + 43, 17 * 60 + 15, 10))
        val routine = listOf(TodayRows.Busy(6 * 60, 6 * 60 + 20, "wake", "بیداری"), TodayRows.Busy(6 * 60 + 45, 7 * 60, "prep", "آماده‌شدن کلاس"),
            TodayRows.Busy(7 * 60, 14 * 60, "teaching", "تدریس"), TodayRows.Busy(14 * 60, 15 * 60, "cook_lunch", "آشپزی و ناهار"),
            TodayRows.Busy(15 * 60, 15 * 60 + 25, "nap", "چرت کوتاه"), TodayRows.Busy(15 * 60 + 30, 18 * 60 + 30, "study", "مطالعه"),
            TodayRows.Busy(22 * 60, 6 * 60, "sleep", "خواب"))
        val rows = TodayRows.build(sessions, routine)
        val labels = rows.filterIsInstance<TodayRows.Row.Routine>().map { it.label }
        assertEquals(listOf("آماده‌شدن کلاس", "مدرسه / تدریس", "آشپزی و ناهار", "چرت کوتاه"), labels)
        val gaps = rows.filterIsInstance<TodayRows.Row.Gap>()
        assertTrue("no «شام» in the morning / afternoon: $gaps", gaps.none { it.label.contains("شام") })
        assertTrue(gaps.any { it.label == "استراحت ۱۰ دقیقه" })
        // an evening gap with no dinner in the routine is the only place «شام» is named
        val eve = TodayRows.build(listOf(TodayRows.Sess(1, 17 * 60, 18 * 60), TodayRows.Sess(2, 20 * 60, 21 * 60)), emptyList())
        assertTrue(eve.filterIsInstance<TodayRows.Row.Gap>().single().label.contains("شام"))
    }

    @Test fun startedEarlyIsNotDoubled() {
        val list = listOf(TodayRows.Stored(10, 380, 400, "لایتنر صبح", started = true, pending = true),
            TodayRows.Stored(11, 380, 400, "لایتنر صبح", started = false, pending = true),
            TodayRows.Stored(12, 960, 993, "ریاضی", started = false, pending = true))
        assertEquals(setOf(11L), TodayRows.duplicates(list))
        // re-plan side: the fresh copy on the kept slot (or with the same work) is dropped, others stay
        val kept = listOf(TodayRows.Slot(380, 400, setOf("gf:micro:m")), TodayRows.Slot(38, 58, setOf("gf:micro:m")))
        val fresh = listOf(TodayRows.Slot(380, 400, setOf("gf:micro:m")), TodayRows.Slot(960, 993, setOf("b:math:1")), TodayRows.Slot(1200, 1220, setOf("gf:micro:m")))
        assertEquals(setOf(0, 2), TodayRows.dropFresh(kept, fresh))
    }

    private fun root(): File = listOf(File("."), File("app"), File("/workspace/work/kp4/app/app")).map { it.absoluteFile }
        .first { File(it, "src/main/java/ir/konkur/planner").isDirectory }

    @Test fun noLeitnerJargonAnywhere() {
        val app = root(); val engine = File(app.parentFile, "engine/src/main/kotlin")
        val bad = mutableListOf<String>()
        val lit = Regex("\"(?:[^\"\\\\\n]|\\\\.)*\"")
        for (dir in listOf(File(app, "src/main/java"), engine)) dir.walkTopDown().filter { it.extension == "kt" && it.name != "PlainWords.kt" }.forEach { f ->
            f.readLines().forEachIndexed { i, l ->
                val t = l.trim()
                if (t.startsWith("//") || t.startsWith("*") || t.startsWith("/*")) return@forEachIndexed
                lit.findAll(l).filter { it.value.contains("لایتنر") || it.value.contains("پیمانه‌ی زمان‌دار") }.forEach { bad += "${f.name}:${i + 1} ${it.value}" }
            }
        }
        File(app, "data").listFiles()!!.filter { !it.name.startsWith("quotes") }.forEach { f ->
            val s = if (f.name.endsWith(".gz")) java.util.zip.GZIPInputStream(f.inputStream()).bufferedReader().readText() else if (f.name.endsWith(".json")) f.readText() else ""
            if (s.contains("لایتنر")) bad += "data/${f.name}"
        }
        assertTrue("user-visible «لایتنر»: $bad", bad.isEmpty())
    }

    /** (G + H) after «خواندم» / «ناقص»: break · next session later · day over — title + one line + time line, nothing else */
    @Test fun afterLogSaysWhatIsNext() {
        val day = 100L
        val n = NextUp.Next("ریاضی و آمار دهم درس ۱ از صفحه‌ی ۱۰ تا ۱۲", day, 16 * 60, 16 * 60 + 33)
        // 1) a break of 12 minutes
        val brk = NextUp.of(day, 15 * 60 + 48, n, "آفرین · ثبت شد", false)
        assertEquals("استراحت تا ساعت ۱۶:۰۰", brk.title)
        assertEquals("ریاضی و آمار دهم · درس ۱ · ص ۱۰–۱۲", brk.meta)
        assertEquals("۱۲ دقیقه مانده", brk.next)
        assertFalse("«شروع» only within 5 minutes", brk.startSoon)
        assertTrue(NextUp.of(day, 15 * 60 + 56, n, null, false).startSoon)
        // 2) the next session two hours later: the lesson, its time line, no countdown (≥ 1 hour)
        val later = NextUp.of(day, 14 * 60, n, null, false)
        assertEquals("ریاضی و آمار دهم · درس ۱ · ص ۱۰–۱۲", later.title)
        assertEquals("ساعت ۱۶:۰۰ تا ۱۶:۳۳", later.meta)
        assertNull(later.next)
        assertFalse(later.quiet)
        // 3) nothing left today → tomorrow's first lesson, shown briefly (quiet), not kept
        val over = NextUp.of(day, 21 * 60, n.copy(day = day + 1, start = 6 * 60 + 20, end = 6 * 60 + 40), "آفرین · ثبت شد", true)
        assertEquals("برنامه‌ی امروز تمام شد", over.title)
        assertTrue(over.meta, over.meta.startsWith("فردا ساعت ۰۶:۲۰ تا ۰۶:۴۰"))
        assertTrue(over.quiet)
        assertEquals("امروز جلسه‌ی دیگری نمانده", NextUp.of(day, 21 * 60, null, null, false).title)
        val clk = Regex("[0-9۰-۹]{1,2}:[0-9۰-۹]{2}")
        for (o in listOf(brk, later, over)) for (t in listOf(o.title, o.meta, o.next.orEmpty())) {
            assertFalse(t, t.contains("لایتنر") || t.contains("بعدی") || t.contains("تا خواب") || t.contains("…"))
            // every clock is whole (two digits after the colon) and a countdown is minutes only
            assertFalse(t, Regex("[0-9۰-۹]:[0-9۰-۹](?![0-9۰-۹])").containsMatchIn(t))
            if (t.endsWith("مانده")) assertFalse(t, clk.containsMatchIn(t))
        }
    }

    /** (H) the user's 01:22 shot: a 06:20 session must not sit in the shade at night with «۵:۰۵ دقیقه مانده» and «از الان شروع کردم» */
    @Test fun quietNightAndPlainNextCard() {
        val bed = 23 * 60; val wake = 6 * 60
        assertFalse("sleep hours: no persistent next card", NextUp.persistNext(82, 380, true, bed, wake))
        assertFalse("more than ~2 h away: none", NextUp.persistNext(12 * 60, 16 * 60, true, bed, wake))
        assertTrue(NextUp.persistNext(15 * 60, 16 * 60, true, bed, wake))
        assertFalse(NextUp.fromNowAllowed(82, 380, true)); assertTrue(NextUp.fromNowAllowed(370, 380, true))
        assertNull("no countdown 5 h ahead", NextUp.left(305)); assertEquals("۱۵ دقیقه مانده", NextUp.left(15))
        val c = NextUp.nextCard("کار سبک مرور سبک درس فردا", 380, 400, 365)
        assertEquals("مرور سبک درس فردا", c.title)
        assertEquals("ساعت ۰۶:۲۰ تا ۰۶:۴۰", c.meta)
        assertEquals("۱۵ دقیقه مانده", c.next)
        assertEquals(1, Regex("سبک").findAll(c.title).count())
    }

    /** (H widened) every card the app builds, through the one tidy pass: short title, one line, no stats / sleep maths / labels */
    @Test fun everyNotificationIsTidy() {
        val r = "۱۶:۰۰"; val e = "۱۶:۳۳"
        val cards = linkedMapOf(
            "start" to NotifTexts.start("ریاضی و آمار دهم — درس ۱", "۳۳", e, NotifTexts.next("ادبیات", "۱۶:۴۳"), "math", r, "ریاضی و آمار دهم درس ۱ از صفحه‌ی ۱۰ تا ۱۲"),
            "running" to NotifTexts.running("ریاضی", "تا $e", NotifTexts.next("ادبیات", "۱۶:۴۳"), "math", 0.4f, 0L, r, e, "کار سبک مرور سبک درس فردا"),
            "end" to NotifTexts.end("ریاضی", NotifTexts.next("ادبیات", "۱۶:۴۳"), "math", false, r, e, "ریاضی و آمار دهم درس ۱"),
            "before" to NotifTexts.before("ریاضی", r, "math", 0L, e, "ریاضی و آمار دهم درس ۱"),
            "ongoing-old" to NotifCard(NotifCard.Kind.IDLE, "جلسه‌ی بعدی", "بعدی: کار سبک مرور سبک درس فردا · ۰۶:۲۰ تا ۰۶:۴۰",
                "برنامه‌ی باقی‌مانده ۱ ساعت و ۴۶ دقیقه از ۲۱ ساعت و ۴۶ دقیقه وقت تا خواب"),
            "after-done-old" to NotifTexts.afterDone(3, -1, false, NotifTexts.breakLine(e, "۱۶:۴۳"), NotifTexts.next("ادبیات", "۱۶:۴۳")).first,
            "stats-line" to NotifCard(NotifCard.Kind.INFO, "امروز", "۳ از ۵ جلسه · ۶۰٪ · ۲ ساعت باقی‌مانده تا خواب"),
            "hmm-minutes" to NotifCard(NotifCard.Kind.IDLE, "جلسه‌ی بعدی", "۵:۰۵ دقیقه مانده"))
        val clkCut = Regex("[0-9۰-۹]:[0-9۰-۹](?![0-9۰-۹])|…")
        for ((k, c) in cards) {
            val t = NotifTidy.card(c)
            println("TIDY|$k|${c.headline}|${listOf(c.meta, c.next.orEmpty()).filter { it.isNotBlank() }.joinToString(" / ")}|${t.headline}|${t.meta}")
            assertNull(k, t.next)
            assertFalse(k, t.meta.contains("\n"))
            for (w in listOf("تا خواب", "باقی‌مانده", "٪", "هم‌اکنون:", "بعدی:", "تموم‌شده:", "کار سبک")) assertFalse("$k: $w in ${t.meta}", t.meta.contains(w) || t.headline.contains(w))
            assertFalse("$k h:mm as minutes: ${t.meta}", Regex("[0-9۰-۹]{1,2}:[0-9۰-۹]{2}\\s*دقیقه").containsMatchIn(t.meta))
            assertFalse(k, clkCut.containsMatchIn(t.meta))
            // a session line keeps its clock range whole as its own part
            if (Regex("[0-9۰-۹]{2}:[0-9۰-۹]{2} تا").containsMatchIn(t.meta)) assertNotNull("$k range: ${t.meta}", NotifStd.split(t.meta).range)
        }
        assertEquals("۵ ساعت و ۵ دقیقه مانده", NotifTidy.card(cards.getValue("hmm-minutes")).meta)
    }
}
