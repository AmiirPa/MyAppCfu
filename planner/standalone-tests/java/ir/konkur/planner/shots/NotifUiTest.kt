package ir.konkur.planner.shots

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.text.TextPaint
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import ir.konkur.engine.*
import ir.konkur.planner.R
import ir.konkur.planner.notify.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * v10 (the user 2026-12-05, test phone shot 1000009931):
 *  1. the button labels are bitmaps in the title's typeface (Samsung ignores android:fontFamily), never «…»: every
 *     label of every action set, in every layout family × alignment + heads-up, at 360dp and 411dp screens and at both
 *     the generic content width (screen − 56dp) and the testPhone's measured width (screen − 208dp);
 *  2. the session is «جلسه ۱۶:۰۰ تا ۱۶:۳۰», a video range «فیلم: دقیقه‌ی ۰ تا ۱۵»;
 *  3. every expanded card explains itself: task + clock range + its count (pages / video minutes / tests), no «…», and
 *     it is drawn without losing a word.
 * PNGs: expanded notification of every style, light and dark, at the testPhone width → system property konkur.notifshots.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "fa-w411dp-h891dp-xxhdpi", shadows = [FixVirtualDeviceManager::class])
class NotifUiTest {
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val out = File(System.getProperty("konkur.notifshots") ?: "build/notif-shots").also { it.mkdirs() }
    private fun dp(v: Float) = (v * ctx.resources.displayMetrics.density).toInt()
    private val dens get() = ctx.resources.displayMetrics.density
    private val now = System.currentTimeMillis()

    @After fun clearHook() { NotifRender.onBitmapText = null }

    /** every action row the app posts (NotifTexts, Ongoing, Alarms.suspect, day-end summary, wake) */
    private val ACTION_SETS: List<List<NotifCard.Act>> = listOf(
        NotifTexts.ACTS_START, NotifTexts.ACTS_RUNNING, NotifTexts.ACTS_LOG,
        listOf(Ongoing.FROM_NOW, NotifCard.Act("نخواندم", "missed")), listOf(Ongoing.FROM_NOW),
        listOf(NotifCard.Act("شروع از الان", "start", true)),
        listOf(NotifCard.Act("ثبت دقیقه‌ی واقعی", "suspect", true), NotifCard.Act("نخواندم", "missed")),
        listOf(NotifCard.Act("ثبت گزارش", "open", true, "partial"), NotifCard.Act("همه کامل", "dayend_done", false, "done"), NotifCard.Act("نخواندم", "dayend_missed", false, "missed")),
        listOf(NotifCard.Act("ادامه", "resume", true)))

    private val LAYOUTS: List<Pair<String, Int>> by lazy {
        NotifStyles.Family.entries.flatMap { f -> TextAlign.entries.map { a -> "${f.name.lowercase()}_${a.id}" to NotifRender.big(f, a) } } +
            TextAlign.entries.map { a -> "hu_${a.id}" to NotifRender.headsUp(a) }
    }

    private fun styleFor(layout: Int): String {
        val fam = NotifStyles.Family.entries.firstOrNull { f -> TextAlign.entries.any { NotifRender.big(f, it) == layout } } ?: NotifStyles.Family.CARD
        return NotifStyles.ALL.first { it.family == fam }.id
    }

    private fun inflate(card: NotifCard, styleId: String, align: TextAlign, layout: Int, widthPx: Int, dark: Boolean = false): View {
        RuntimeEnvironment.setQualifiers(if (dark) "+night" else "+notnight")
        val s = NotifRender.spec(card, styleId, align, ir.konkur.planner.ui.theme.subjectArgb(card.subject), 0xFF5B6CF0.toInt())
        val rv = NotifRender.fill(ctx, layout, NotifRender.plainCard(s, 34), true, { null }, now)
        val frame = FrameLayout(ctx)
        frame.addView(rv.apply(ctx, frame))
        frame.measure(View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        frame.layout(0, 0, widthPx, frame.measuredHeight)
        return frame
    }

    private fun walk(v: View, f: (View) -> Unit) { f(v); if (v is ViewGroup) for (i in 0 until v.childCount) walk(v.getChildAt(i), f) }

    /** button problems at one width: label not the full text, any visible «…», image clipped (wider than its pill) or
     *  scaled down by centerInside below [minScale] (1 = drawn at its own size; the testPhone at 411dp may scale ≤ 10 %; the
     *  hypothetical 360dp phone with the testPhone's 208dp of shade insets — 46dp pills — down to 0.45 — the glyph-carrying day-end set «نخواندم» is the worst case there) */
    private fun buttonProblems(tag: String, root: View, labels: List<String>, minScale: Float): List<String> {
        val bad = mutableListOf<String>()
        val ids = listOf(R.id.nv_b1_img, R.id.nv_b2_img, R.id.nv_b3_img)
        val pills = listOf(R.id.nv_b1, R.id.nv_b2, R.id.nv_b3)
        labels.forEachIndexed { i, label ->
            val img = root.findViewById<ImageView>(ids[i])
            if (img == null || img.visibility != View.VISIBLE) { bad += "$tag «$label»: no bitmap label"; return@forEachIndexed }
            val want = Notifications.rtl(label)
            if (img.contentDescription?.toString() != want) bad += "$tag «$label»: description «${img.contentDescription}»"
            val bmp = (img.drawable as? BitmapDrawable)?.bitmap ?: run { bad += "$tag «$label»: no bitmap"; return@forEachIndexed }
            val scale = minOf(1f, img.width.toFloat() / bmp.width, img.height.toFloat() / bmp.height)
            if (scale < minScale) bad += "$tag «$label»: shrunk to ${"%.2f".format(scale)} (${bmp.width}px into ${img.width}px)"
            val pill = root.findViewById<View>(pills[i])
            if (img.width > pill.width) bad += "$tag «$label»: wider than its pill"
        }
        walk(root) { v -> if (v is TextView && v.visibility == View.VISIBLE && v.isShown && v.text.contains('…')) bad += "$tag «${v.text}» has …" }
        // the three pills share the row evenly (layout_weight 1 each)
        val ws = labels.indices.map { root.findViewById<View>(pills[it]).width }
        if (ws.isNotEmpty() && ws.max() - ws.min() > 2) bad += "$tag pills uneven $ws"
        return bad
    }

    private fun ellipsisCheck(screenDp: Float) {
        val bad = mutableListOf<String>(); var n = 0
        for ((lname, layout) in LAYOUTS) for (acts in ACTION_SETS) {
            val card = NotifTexts.start("خواندن عربی یازدهم درس ۳", "۴۵", "۱۷:۱۵", null, "arabic").copy(actions = acts)
            val align = TextAlign.entries.first { lname.endsWith("_" + it.id) }
            // generic Android 12+ card (screen − 56dp) and the testPhone's measured custom area (screen − 208dp)
            for ((wName, wDp, minScale) in listOf(Triple("generic", screenDp - 56f, 1f), Triple("a56", screenDp - NotifRender.BTN_ROW_INSET_S_DP + 24f, if (screenDp >= 400f) 0.9f else 0.45f))) {
                val v = inflate(card, styleFor(layout), align, layout, dp(wDp))
                bad += buttonProblems("$lname/$wName/${acts.joinToString("|") { it.label }}", v, acts.take(3).map { it.label }, minScale); n++
            }
        }
        println("BUTTONS ${screenDp}dp: $n renders, ${bad.size} problems")
        bad.take(30).forEach { println("BTN: $it") }
        assertTrue("button labels cut at ${screenDp}dp: ${bad.take(6)}", bad.isEmpty())
    }

    @Test fun buttonLabelsNeverEllipsized411dp() = ellipsisCheck(411f)

    @Test @Config(qualifiers = "fa-w360dp-h780dp-xxhdpi") fun buttonLabelsNeverEllipsized360dp() = ellipsisCheck(360f)

    @Test fun buttonsUseTheTitleTypeface() {
        val seen = mutableMapOf<Int, MutableList<Pair<Typeface, String>>>()
        NotifRender.onBitmapText = { id, text, tf, _ -> seen.getOrPut(id) { mutableListOf() } += tf to text }
        for (st in NotifStyles.ALL) {
            seen.clear()
            val card = NotifTexts.start("خواندن عربی یازدهم درس ۳", "۴۵", "۱۷:۱۵", null, "arabic")
            inflate(card, st.id, TextAlign.RIGHT, NotifRender.big(st.family, TextAlign.RIGHT), dp(355f))
            val title = seen[R.id.nv_title_img]?.single()?.first ?: error("${st.id}: title not drawn as bitmap")
            for ((id, label) in listOf(R.id.nv_b1_img to "شروع", R.id.nv_b2_img to "۵ دقیقه بعد", R.id.nv_b3_img to "توقف")) {
                val (tf, text) = seen[id]?.single() ?: error("${st.id}: button «$label» not drawn as bitmap")
                assertSame("${st.id}: button «$label» typeface differs from the title", title, tf)
                assertEquals(Notifications.rtl(label), text)
            }
            // and it is the app's bold face, not the system one
            assertSame(ir.konkur.planner.widget.W4Text.typeface(ctx, "vazirmatn", 0, true), title)
        }
    }

    /* ---------------- wording ---------------- */

    @Test fun metaWordingIsExplicit() {
        // the card of the device shots (1000009931, 1796475829357): the user's «هم‌اکنون:» / «بعدی:» form
        val v = NotifTexts.start("پیش‌نیاز فیلم آموزشی ریاضی هفتم · دقیقه ۰ تا ۱۵", "۳۰", "۱۶:۳۰", NotifTexts.next("تست ریاضی · ۱۰ تست", "۱۶:۵۵", null, "۱۶:۳۰"), "math")
        assertEquals("هم‌اکنون: فیلم پیش‌نیاز ریاضی هفتم از دقیقه‌ی ۰ تا ۱۵ · ۱۶:۰۰ تا ۱۶:۳۰", v.meta)
        assertEquals("بعدی: ۱۰ تست ریاضی · از ۱۶:۵۵", v.next)
        // shown text: one separator before the clock, no «بعدی، تست، ریاضی، …» list
        assertEquals("بعدی: ۱۰ تست ریاضی، از ۱۶:۵۵", Notifications.rtl(v.next).removePrefix("\u200F"))
        val e = NotifTexts.end("پیش‌نیاز فیلم آموزشی ریاضی هفتم · دقیقه ۰ تا ۱۵", null, "math", false, "۱۶:۰۰", "۱۶:۳۰")
        assertEquals("تموم‌شده: فیلم پیش‌نیاز ریاضی هفتم از دقیقه‌ی ۰ تا ۱۵ · ۱۶:۰۰ تا ۱۶:۳۰", e.meta)
        val old = Regex("[0-9۰-۹]+\\s*دقیقه\\s*·?\\s*تا\\s*[0-9۰-۹]{1,2}:[0-9۰-۹]{2}")
        for (c in listOf(v, e, NotifTexts.start("عربی یازدهم درس ۲", "۳۰", "۱۶:۱۵", null, null), NotifTexts.reviewStart(listOf("تاریخ"), 15, "۱۷:۱۵", null, null),
                NotifTexts.before("منطق دهم درس ۲", "۱۶:۳۰", null, now, "۱۷:۰۰")))
            for (l in listOf(c.headline, c.meta, c.next.orEmpty())) assertFalse("old pattern in «$l»", old.containsMatchIn(l))
        assertEquals("بعدی: تاریخ · از ۱۶:۳۰", NotifTexts.next("تاریخ", "۱۶:۳۰", "۱۷:۰۰", "۱۶:۳۰"))
        assertEquals(emptyList<String>(), NotifRules.violations(v))
        assertEquals("منطق دهم درس ۱ از صفحه‌ی ۳ تا ۴", NotifWork.phraseOfTitle("منطق دهم · درس ۱ · ص ۳ تا ۴"))
        assertEquals("مرور تاریخ درس ۳ و ۱ درس دیگر", NotifWork.phraseOfTitle("مرور · تاریخ · درس ۳ · +۱"))
        assertEquals("video", NotifWork.iconKind(v.meta)); assertEquals("test", NotifWork.iconKind(v.next)); assertEquals("break", NotifWork.iconKind("استراحت ۱۶:۳۰ تا ۱۶:۴۰"))
    }

    /* ---------------- every card kind explains itself ---------------- */

    private fun raw(n: String): String? = listOf(File("data/$n"), File("app/data/$n"), File("/workspace/konkur/app/app/data/$n")).firstOrNull { it.exists() }?.readText()
    private val plan: PlanResult by lazy {
        val d = StudyDataLoader.load(raw("books.json"), raw("exam.json"), raw("holidays.json"), raw("methodology.json"), raw("exclusions.json"), raw("standards.json"),
            raw("strategy.json"), raw("strategy_v4.json"), raw("strategy_v5.json"), raw("levels.json"), raw("prereqs.json"), raw("rampup.json"), raw("prereqs_audit.json"))
        val base = UserProfile.applyPreset(UserProfile(target = ir.konkur.engine.Target.BOTH, onboardingDone = true), Preset.SOLDIER_TEACHER)
        Planner(d).plan(PlanInput(base.copy(levels = d.subjects.associate { it.id to Level.ZERO }), PlanSettings(), JalaliDate(1405, 9, 9).toEpochDay()))
    }
    private fun c(m: Int) = Fa.clock(m)
    private val RANGE = Regex("[0-9۰-۹]{2}:[0-9۰-۹]{2} تا [0-9۰-۹]{2}:[0-9۰-۹]{2}")

    /** (kind, card, count word the card must carry or null) for every card kind, from real blocks of the default plan */
    private fun kinds(): List<Triple<String, NotifCard, String?>> {
        val bs = plan.blocks.filter { !it.optional }.sortedWith(compareBy({ it.epochDay }, { it.start }))
        fun pick(f: (PlannedBlock) -> Boolean) = bs.firstOrNull(f)
        fun main(b: PlannedBlock) = b.portions.firstOrNull { it.kind.isMainStudy && it.kind != TaskKind.REVIEW } ?: b.portions.firstOrNull()
        fun nextOf(b: PlannedBlock) = bs.firstOrNull { it.epochDay == b.epochDay && it.start >= b.end }
        fun nextL(b: PlannedBlock, shown: Int) = nextOf(b)?.let { n -> NotifTexts.next(V7Titles.title(n), c(n.start), c(n.end), c(shown)) }
        fun startCard(b: PlannedBlock) = NotifTexts.start(V7Titles.title(b), Fa.digits(b.minutes), c(b.end), nextL(b, b.end), b.subjectId, c(b.start), NotifWork.phrase(b.portions, V7Titles.title(b)))
        val out = mutableListOf<Triple<String, NotifCard, String?>>()
        pick { main(it)?.kind == TaskKind.READ_TEXTBOOK && main(it)?.pageFrom != null }?.let { out += Triple("reading", startCard(it), "صفحه") }
        pick { main(it)?.kind == TaskKind.VIDEO && main(it)?.videoFrom != null }?.let { out += Triple("video", startCard(it), "دقیقه‌ی") }
        pick { b -> b.portions.firstOrNull()?.kind?.isTest == true && b.portions.first().tests != null }?.let { out += Triple("test", startCard(it), "تست") }
        pick { b -> b.portions.firstOrNull()?.kind == TaskKind.ANALYSIS }?.let { out += Triple("analysis", startCard(it), "تحلیل") }
        pick { b -> b.portions.isNotEmpty() && b.portions.all { it.kind.isReview } }?.let { b ->
            out += Triple("review", NotifTexts.reviewStart(b.portions.map { it.title }, b.minutes, c(b.end), nextL(b, b.end), b.subjectId, c(b.start)), "مرور") }
        val r = pick { main(it)?.kind == TaskKind.READ_TEXTBOOK && main(it)?.pageFrom != null && nextOf(it) != null }!!
        out += Triple("running", NotifTexts.running(V7Titles.title(r), "تا ${c(r.end)}", nextL(r, r.end), r.subjectId, 0.4f, now + 600_000, c(r.start), c(r.end), NotifWork.phrase(r.portions, V7Titles.title(r))), "صفحه")
        out += Triple("log", NotifTexts.end(V7Titles.title(r), nextL(r, r.end), r.subjectId, false, c(r.start), c(r.end)), null)
        out += Triple("before", NotifTexts.before(V7Titles.title(r), c(r.start), r.subjectId, now + 300_000, c(r.end), NotifWork.phrase(r.portions, V7Titles.title(r))), "صفحه")
        // idle (Ongoing): the before card with the day line in the preview row
        out += Triple("idle", NotifTexts.before(V7Titles.title(r), c(r.start), r.subjectId, now + 300_000, c(r.end), NotifWork.phrase(r.portions, V7Titles.title(r)))
            .copy(kind = NotifCard.Kind.IDLE, next = "امروز ۵ ساعت و ۳۰ دقیقه تا وقت خواب", actions = listOf(Ongoing.FROM_NOW)), "صفحه")
        val nb = nextOf(r)!!
        out += Triple("break", NotifTexts.afterDone(1, -1, false, NotifTexts.breakLine(c(r.end), c(nb.start)),
            NotifTexts.next(V7Titles.title(nb), c(nb.start), c(nb.end), c(nb.start))).first, null)
        val first = bs.first()
        out += Triple("wake", NotifCard(NotifCard.Kind.WAKE, "وقت بیداری · ۰۵:۳۰", "یه روز تازه · " + NotifTexts.firstSession("اولین جلسه", V7Titles.title(first), c(first.start), c(first.end)), null, "wake"), null)
        out += Triple("bed", NotifCard(NotifCard.Kind.BED, "آماده شدن برای خواب · ۳۰ دقیقه تا خاموشی", NotifTexts.firstSession("فردا اولین جلسه", V7Titles.title(first), c(first.start), c(first.end)), null, "bed"), null)
        return out
    }

    /** the same blocks as [kinds], worded the pre-v10 way: kind → (headline, meta, next) */
    private fun legacyKinds(): Map<String, Triple<String, String, String>> {
        val bs = plan.blocks.filter { !it.optional }.sortedWith(compareBy({ it.epochDay }, { it.start }))
        fun main(b: PlannedBlock) = b.portions.firstOrNull { it.kind.isMainStudy && it.kind != TaskKind.REVIEW } ?: b.portions.firstOrNull()
        fun nextOf(b: PlannedBlock) = bs.firstOrNull { it.epochDay == b.epochDay && it.start >= b.end }
        fun nl(b: PlannedBlock) = nextOf(b)?.let { Legacy.next(V7Titles.title(it), c(it.start)) }.orEmpty()
        fun st(b: PlannedBlock): Triple<String, String, String> { val (h, m) = Legacy.compact(V7Titles.title(b), "${Fa.digits(b.minutes)} دقیقه تا ${c(b.end)}", false); return Triple(h, m, nl(b)) }
        val o = linkedMapOf<String, Triple<String, String, String>>()
        bs.firstOrNull { main(it)?.kind == TaskKind.READ_TEXTBOOK && main(it)?.pageFrom != null }?.let { o["reading"] = st(it) }
        bs.firstOrNull { main(it)?.kind == TaskKind.VIDEO && main(it)?.videoFrom != null }?.let { o["video"] = st(it) }
        bs.firstOrNull { b -> b.portions.firstOrNull()?.kind?.isTest == true && b.portions.first().tests != null }?.let { o["test"] = st(it) }
        bs.firstOrNull { b -> b.portions.firstOrNull()?.kind == TaskKind.ANALYSIS }?.let { o["analysis"] = st(it) }
        bs.firstOrNull { b -> b.portions.isNotEmpty() && b.portions.all { it.kind.isReview } }?.let { b ->
            val names = b.portions.map { it.title.removePrefix("مرور — ").removePrefix("مرور ").trim() }.filter { it.isNotBlank() }.distinct()
            val m = Fa.digits(b.minutes)
            val one = names.singleOrNull()?.let { x -> if (Regex("(^|\\s)درس(\\s|$)").containsMatchIn(x)) "مرور $x" else "مرور درس $x" }
            o["review"] = if (one != null && "$one · $m دقیقه".length > NotifTexts.HEAD_MAX) Triple(one, "$m دقیقه · تا ${c(b.end)}", nl(b))
                else Triple(if (one != null) "$one · $m دقیقه" else "مرور ${Fa.digits(names.size.coerceAtLeast(1))} درس · $m دقیقه", "اول ۳ نکته از حفظ، بعد چک کن · تا ${c(b.end)}", nl(b)) }
        val r = bs.first { main(it)?.kind == TaskKind.READ_TEXTBOOK && main(it)?.pageFrom != null && nextOf(it) != null }
        Legacy.compact(V7Titles.title(r), "تا ${c(r.end)}", true).let { (h, m) -> o["running"] = Triple(h, m, nl(r)) }
        o["log"] = Triple(NotifTexts.END_TITLE, V7Titles.title(r), nl(r))
        o["before"] = Triple("بعدی · ${V7Titles.title(r)}", "شروع ${c(r.start)}", "")
        o["idle"] = Triple("بعدی · ${V7Titles.title(r)}", "امروز ۵ ساعت و ۳۰ دقیقه تا وقت خواب", "")
        val nb = nextOf(r)!!
        o["break"] = Triple("(تشویق) · ثبت شد", "استراحت تا ${c(nb.start)}", Legacy.next(V7Titles.title(nb), c(nb.start)).orEmpty())
        val first = bs.first()
        o["wake"] = Triple("وقت بیداری · ۰۵:۳۰", "یه روز تازه", "")
        o["bed"] = Triple("آماده شدن برای خواب · ۳۰ دقیقه", "فردا ${c(first.start)} · ${V7Titles.title(first)}", "")
        return o
    }

    @Test fun everyExpandedCardExplainsItself() {
        File(out, "card_texts_before.tsv").writeText(legacyKinds().entries.joinToString("\n", postfix = "\n") { (k, t) -> "$k\t${t.first}\t${t.second}\t${t.third}" })
        val ks = kinds()
        val names = ks.map { it.first }
        assertTrue("card kinds covered: $names", names.containsAll(listOf("reading", "video", "test", "analysis", "review", "running", "log", "before", "idle", "break", "wake", "bed")))
        val bad = mutableListOf<String>()
        val col = NotifRender.textWidthPx(ctx, dp(360f))
        val vz = ir.konkur.planner.widget.W4Text.typeface(ctx, "vazirmatn", 0, false)
        val vzB = ir.konkur.planner.widget.W4Text.typeface(ctx, "vazirmatn", 0, true)
        val report = StringBuilder()
        for ((k, card0, count) in ks) {
            val card = NotifTexts.plain(card0)
            val all = listOf(card.headline, card.meta, card.next.orEmpty()).joinToString(" | ")
            report.append("$k\t${card.headline}\t${card.meta}\t${card.next.orEmpty()}\n")
            if (card.headline.isBlank()) bad += "$k: no task line"
            if (!RANGE.containsMatchIn(all)) bad += "$k: no clock range «۱۶:۰۰ تا ۱۶:۳۰» in «$all»"
            if (count != null && !all.contains(count)) bad += "$k: no «$count» in «$all»"
            if (all.contains('…') || all.contains("...")) bad += "$k: «…» in «$all»"
            if (Regex("(^|\\s)ص\\s*[0-9۰-۹]").containsMatchIn(all)) bad += "$k: abbreviation «ص» in «$all»"
            if (Regex("(^|\\s)\\+[0-9۰-۹]").containsMatchIn(all)) bad += "$k: bare «+n» in «$all»"
            if (Regex("دقیقه\\s*·?\\s*تا\\s*[0-9۰-۹]{1,2}:").containsMatchIn(all)) bad += "$k: old «N دقیقه تا HH:MM» in «$all»"
            // the session's next session, when there is one, comes with its clock range too
            card.next?.takeIf { it.startsWith("بعدی") }?.let { if (!Regex("[0-9۰-۹]{2}:[0-9۰-۹]{2}").containsMatchIn(it)) bad += "$k: next without clock «$it»" }
            if (card.kind != NotifCard.Kind.WAKE && card.kind != NotifCard.Kind.BED) bad += NotifRules.violations(card).filter { !it.startsWith("minutes repeated next") && it != "clock repeated" }.map { "$k: $it" }  // the user's format repeats a start clock on «بعدی: … · از ۱۶:۳۰» on purpose
            // drawn without losing a word: title ≤ 2 lines, line 2 and «بعدی» (v9.2: META_SP, ≤ META_MAX_LINES) at a 360dp phone
            for ((line, tf, sp, max) in listOf(Quad(card.headline, vzB, NotifRender.TITLE_SP, 2), Quad(card.meta, vz, NotifRender.META_SP, NotifRender.META_MAX_LINES), Quad(card.next.orEmpty(), vz, NotifRender.META_SP, NotifRender.META_MAX_LINES))) {
                if (line.isBlank()) continue
                val txt = Notifications.rtl(line)
                val p = TextPaint().apply { typeface = tf; textSize = ir.konkur.planner.widget.W4Text.px(ctx, sp) }
                val fit = NotifText.fit(txt, p, col, max)
                if (fit.replace(" ", "") != txt.trimEnd('،', ' ', '—', '·').replace(" ", "")) bad += "$k: «$txt» drawn as «$fit»"
            }
        }
        File(out, "card_texts_after.tsv").writeText(report.toString())
        println(report)
        bad.forEach { println("EXPLAIN: $it") }
        assertTrue("cards not self-explanatory: ${bad.take(8)}", bad.isEmpty())
    }

    /** the pre-v10 wording, reproduced from the base code (NotifTexts / Alarms / Ongoing / WakeBed) for the before/after table */
    private object Legacy {
        val VERBS = listOf("خواندن ", "تست‌زنی ", "حل ")
        fun compact(title: String, meta: String, timer: Boolean): Pair<String, String> {
            val max = if (timer) NotifTexts.HEAD_MAX_TIMER else NotifTexts.HEAD_MAX
            var head = title.trim(); var tail = ""
            if (head.length > max) { val i = head.indexOf(" · "); if (i > 0) { tail = head.substring(i + 3).trim(); head = head.substring(0, i).trim() } }
            if (head.length > max) VERBS.firstOrNull { head.startsWith(it) }?.let { head = head.removePrefix(it).trim() }
            return head to listOf(tail, meta).filter { it.isNotBlank() }.joinToString(" — ")
        }
        fun next(t: String?, clock: String?) = if (t == null || clock == null) null else "بعدی · $t · $clock"
    }
    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    /* ---------------- PNGs: expanded notification of every style, light + dark, at the testPhone width ---------------- */

    @Test fun expandedShotsEveryStyle() {
        val bs = plan.blocks.filter { !it.optional }
        val vid = bs.firstOrNull { b -> b.portions.any { it.kind == TaskKind.VIDEO && it.videoFrom != null } }
        val card = NotifTexts.start("پیش‌نیاز فیلم آموزشی ریاضی هفتم · دقیقه ۰ تا ۱۵", "۳۰", "۱۶:۳۰", NotifTexts.next("تست ریاضی · ۱۰ تست", "۱۶:۳۵", "۱۶:۵۵", "۱۶:۳۰"), "math", "۱۶:۰۰",
            null)
        val w = dp(411f - NotifRender.BTN_ROW_INSET_S_DP + 24f)   // the testPhone custom area + our 2 × 12dp padding
        var n = 0
        for (dark in listOf(false, true)) for (st in NotifStyles.ALL) {
            val v = inflate(card, st.id, TextAlign.RIGHT, NotifRender.big(st.family, TextAlign.RIGHT), w, dark)
            val pad = dp(12f)
            val b = Bitmap.createBitmap(w + 2 * pad, v.measuredHeight + 2 * pad, Bitmap.Config.ARGB_8888)
            val cv = Canvas(b); cv.drawColor(if (dark) 0xFF2A2B30.toInt() else 0xFFF2F3F7.toInt()); cv.translate(pad.toFloat(), pad.toFloat()); v.draw(cv)
            File(out, "notif_${st.id}_${if (dark) "dark" else "light"}.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }; n++
        }
        // the 4 action sets on the default style, light + dark
        for (dark in listOf(false, true)) for ((i, acts) in ACTION_SETS.withIndex()) {
            val v = inflate(card.copy(actions = acts), NotifStyles.DEFAULT, TextAlign.RIGHT, NotifRender.big(NotifStyles.Family.CARD, TextAlign.RIGHT), w, dark)
            val b = Bitmap.createBitmap(w, v.measuredHeight, Bitmap.Config.ARGB_8888)
            val cv = Canvas(b); cv.drawColor(if (dark) 0xFF2A2B30.toInt() else 0xFFF2F3F7.toInt()); v.draw(cv)
            File(out, "buttons_set${i}_${if (dark) "dark" else "light"}.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        println("SHOTS $n in $out")
        assertEquals(NotifStyles.ALL.size * 2, n)
    }
}
