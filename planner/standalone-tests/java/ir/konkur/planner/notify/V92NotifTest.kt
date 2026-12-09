package ir.konkur.planner.notify

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.text.TextPaint
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import ir.konkur.engine.Fa
import ir.konkur.planner.R
import ir.konkur.planner.shots.FixVirtualDeviceManager
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * v9.2 (the user's test phone shot, Android 15, phone in English):
 *  1. «اعداد فارسی»: no Latin digit anywhere in the notification — header time / Chronometer off (showWhen and
 *     usesChronometer false), the big countdown is plain Persian minutes («۴:۲۱»), re-posted once a minute;
 *     «اعداد انگلیسی» keeps the live Chronometer.
 *  2. Button labels are always ONE line (shared size ≥ 9sp, a label that does not fit shrinks further on its own).
 *  3. «هم‌اکنون» / «بعدی» lines: ≥ 13sp (META_SP 14), opaque colour, wrap instead of shrinking.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "fa-w411dp-h891dp-xxhdpi", shadows = [FixVirtualDeviceManager::class])
class V92NotifTest {
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val sd get() = ctx.resources.displayMetrics.scaledDensity
    private var was = false
    private val LATIN = Regex("[0-9]")

    @Before fun keep() { was = Fa.englishDigits }
    @After fun restore() { Fa.englishDigits = was; CountdownTick.stop(); NotifRender.onBitmapText = null; RuntimeEnvironment.setQualifiers("+notnight") }

    /** 4:21:56 left, as in the screenshot */
    private val LEFT = (4 * 3600 + 21 * 60 + 56) * 1000L

    private fun cards(now: Long): List<NotifCard> = listOf(
        NotifTexts.running("علوم و فنون ادبی دهم درس 1", "تا 23:00", NotifTexts.next("تاریخ دهم درس 4", "23:10", "23:40", null), "literature", 0.4f, now + LEFT,
            "18:33", "23:00", "علوم و فنون ادبی دهم درس 1 از صفحه‌ی 12 تا 18"),
        NotifTexts.start("عربی یازدهم درس 3", "45", "17:15", NotifTexts.next("تاریخ دهم درس 4", "17:25"), "arabic").copy(countdownTo = now + 45 * 60_000L),
        NotifTexts.before("منطق دهم درس 2", "16:30", "philosophy_logic", now + 21 * 60_000L + 5_000L, "17:00"),
        NotifTexts.afterDone(1, -1, false, NotifTexts.breakLine("16:30", "16:40"), NotifTexts.next("روان‌شناسی درس 2", "16:40")).first.copy(countdownTo = now + 9 * 60_000L),
        NotifTexts.end("جامعه‌شناسی دوازدهم درس 1", NotifTexts.next("تاریخ", "17:25"), "sociology", false, "16:00", "16:30"),
        NotifCard(NotifCard.Kind.FOCUS, "در حال مطالعه", "تا ساعت 23:00", countdownTo = now + LEFT))

    private fun build(card: NotifCard, custom: Boolean): Notification =
        Notifications.build(ctx, card, Notifications.CH_ONGOING, "focus/1", { null }, ongoing = true, fullScreen = null, deleteIntent = null,
            timeoutAfterMs = null, custom = custom)

    private fun inflate(rv: RemoteViews, widthPx: Int = (300 * ctx.resources.displayMetrics.density).toInt()): View {
        val frame = FrameLayout(ctx)
        frame.addView(rv.apply(ctx, frame))
        frame.measure(View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        frame.layout(0, 0, widthPx, frame.measuredHeight)
        return frame
    }

    private fun walk(v: View, f: (View) -> Unit) { f(v); if (v is ViewGroup) for (i in 0 until v.childCount) walk(v.getChildAt(i), f) }
    private fun shown(v: View): Boolean { var x: View? = v; while (x != null) { if (x.visibility != View.VISIBLE) return false; x = x.parent as? View }; return true }

    /** every visible text of an inflated view: TextView text (Chronometer included) + image contentDescription */
    private fun texts(root: View): List<Pair<String, String>> {
        val out = mutableListOf<Pair<String, String>>()
        walk(root) { v ->
            if (!shown(v)) return@walk
            val id = runCatching { ctx.resources.getResourceEntryName(v.id) }.getOrDefault("?")
            if (v is TextView) out += id to v.text.toString()
            if (v is ImageView && v.contentDescription != null) out += id to v.contentDescription.toString()
        }
        return out
    }

    /* ---------------- 1. digits ---------------- */

    @Test fun persianMode_noLatinDigitAnywhere_noSystemChronometer() {
        Fa.englishDigits = false
        val bad = mutableListOf<String>()
        val now = System.currentTimeMillis()
        for ((i, card) in cards(now).withIndex()) for (custom in listOf(true, false)) {
            val n = build(card, custom)
            val tag = "card#$i ${card.kind} custom=$custom"
            assertFalse("$tag: showWhen", n.extras.getBoolean(Notification.EXTRA_SHOW_WHEN, true))
            assertFalse("$tag: usesChronometer", n.extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false))
            for (k in listOf(Notification.EXTRA_TITLE, Notification.EXTRA_TEXT, Notification.EXTRA_BIG_TEXT, Notification.EXTRA_TITLE_BIG,
                    Notification.EXTRA_SUB_TEXT, Notification.EXTRA_SUMMARY_TEXT, Notification.EXTRA_INFO_TEXT)) {
                n.extras.getCharSequence(k)?.toString()?.let { if (LATIN.containsMatchIn(it)) bad += "$tag $k «$it»" }
            }
            n.actions?.forEach { a -> if (LATIN.containsMatchIn(a.title.toString())) bad += "$tag action «${a.title}»" }
            for ((name, rv) in listOf("collapsed" to n.contentView, "expanded" to n.bigContentView, "headsUp" to n.headsUpContentView)) {
                if (rv == null) { if (custom) bad += "$tag: no $name view"; continue }
                val v = inflate(rv)
                texts(v).forEach { (id, t) -> if (LATIN.containsMatchIn(t)) bad += "$tag $name $id «$t»" }
                walk(v) { c -> if (c is android.widget.Chronometer && shown(c)) bad += "$tag $name: a Chronometer is visible" }
            }
        }
        bad.forEach { println("V92 DIGITS: $it") }
        assertTrue("Latin digits in Persian mode: ${bad.take(8)}", bad.isEmpty())
    }

    @Test fun persianMode_bigCountdownIsMinuteText() {
        Fa.englishDigits = false
        val card = cards(System.currentTimeMillis())[0]
        val n = build(card, true)
        val v = inflate(n.bigContentView!!)
        val cd = v.findViewById<TextView>(R.id.nv_count)
        assertNotNull(cd); assertTrue("minute countdown shown", shown(cd))
        assertEquals("۴:۲۱", cd.text.toString())
        assertEquals(View.GONE, v.findViewById<View>(R.id.nv_chrono).visibility)
        assertEquals(View.GONE, v.findViewById<View>(R.id.nv_chrono_lat).visibility)
    }

    @Test fun englishMode_keepsLiveChronometer() {
        Fa.englishDigits = true
        val card = cards(System.currentTimeMillis())[0]
        val n = build(card, true)
        assertTrue(n.extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false))
        assertTrue(n.extras.getBoolean(Notification.EXTRA_SHOW_WHEN, false))
        val v = inflate(n.bigContentView!!)
        assertTrue("live Chronometer in English mode", shown(v.findViewById(R.id.nv_chrono_lat)))
        assertEquals(View.GONE, v.findViewById<View>(R.id.nv_count).visibility)
    }

    @Test fun countdownText_minutesOnly() {
        Fa.englishDigits = false
        assertEquals("۴:۲۱", CountdownText.format(LEFT))
        assertEquals("۱:۰۵", CountdownText.format((65 * 60 + 3) * 1000L))
        assertEquals("۲۱", CountdownText.format(21 * 60_000L + 40_000L))
        assertEquals("۱", CountdownText.format(30_000L))
        assertEquals("۰", CountdownText.format(0L))
        // one re-post per minute: the next change is when the minute flips, never sooner than needed
        assertEquals(56_000L + CountdownText.SLACK_MS, CountdownText.nextChangeMs(LEFT))
        assertEquals(60_000L + CountdownText.SLACK_MS, CountdownText.nextChangeMs(5 * 60_000L))
        assertEquals(-1L, CountdownText.nextChangeMs(0L))
        for (ms in listOf(1L, 59_999L, 60_000L, LEFT, 9 * 3600_000L)) assertTrue(CountdownText.nextChangeMs(ms) in 1L..(60_000L + CountdownText.SLACK_MS))
        Fa.englishDigits = true
        assertEquals("4:21", CountdownText.format(LEFT))
    }

    @Test fun minuteTick_onlyInPersianMode_andRepostsTheShownCardQuietly() {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(android.app.NotificationChannel(Notifications.CH_ONGOING, "x", NotificationManager.IMPORTANCE_LOW))
        val card = cards(System.currentTimeMillis())[0]
        Fa.englishDigits = true
        Notifications.track(ctx, card, Notifications.CH_ONGOING, "focus/1", { null }, true, null, null)
        assertEquals("English digits: the Chronometer counts, no tick", 0L, CountdownTick.target)
        Fa.englishDigits = false
        nm.notify(BlockNotifs.CHAIN_ID, build(card, true))
        Notifications.track(ctx, card, Notifications.CH_ONGOING, "focus/1", { null }, true, null, null)
        assertEquals(card.countdownTo, CountdownTick.target)
        assertTrue("re-posts the card on screen", Notifications.repostShown(ctx))
        val re = nm.activeNotifications.first { it.id == BlockNotifs.CHAIN_ID }.notification
        assertTrue("silent update", re.flags and Notification.FLAG_ONLY_ALERT_ONCE != 0)
        assertFalse(re.extras.getBoolean(Notification.EXTRA_SHOW_WHEN, true))
        // another card took the chain → the tick has nothing to re-post
        nm.notify(BlockNotifs.CHAIN_ID, build(cards(System.currentTimeMillis())[4], true))
        assertFalse(Notifications.repostShown(ctx))
        // a card without a countdown stops the tick
        Notifications.track(ctx, cards(System.currentTimeMillis())[4], Notifications.CH_INFO, null, { null }, false, null, null)
        assertEquals(0L, CountdownTick.target)
        Notifications.cancel(ctx, BlockNotifs.CHAIN_ID)
    }

    @Test fun digitsHintLine() {
        assertEquals("با اعداد فارسی، شمارشگر اعلان دقیقه‌ای است؛ با انگلیسی، ثانیه‌ای.", ir.konkur.planner.ui.screens.DIGITS_HINT)
    }

    /* ---------------- 2. buttons: one line ---------------- */

    /** every action row the app posts (NotifTexts, Ongoing, Alarms.suspect, day-end summary, pause, legacy log buttons) */
    private val ACTION_SETS: List<List<NotifCard.Act>> = listOf(
        NotifTexts.ACTS_START, NotifTexts.ACTS_RUNNING, NotifTexts.ACTS_LOG,
        listOf(Ongoing.FROM_NOW, NotifCard.Act("نخواندم", "missed")), listOf(Ongoing.FROM_NOW),
        listOf(NotifCard.Act("شروع از الان", "start", true)),
        listOf(NotifCard.Act("ثبت دقیقه‌ی واقعی", "suspect", true), NotifCard.Act("نخواندم", "missed")),
        listOf(NotifCard.Act("ثبت گزارش", "open", true, "partial"), NotifCard.Act("همه کامل", "dayend_done", false, "done"), NotifCard.Act("نخواندم", "dayend_missed", false, "missed")),
        listOf(NotifCard.Act("ادامه", "resume", true)))

    private fun singleLineProblems(screenDp: Float): List<String> {
        val bad = mutableListOf<String>()
        val dp = ctx.resources.displayMetrics.density
        val screen = (screenDp * dp).toInt()
        val tfApp = ir.konkur.planner.widget.W4Text.typeface(ctx, "vazirmatn", 0, true)
        val glyph = ir.konkur.planner.widget.W4Text.dpPx(ctx, 18f + 3f); val pad = ir.konkur.planner.widget.W4Text.dpPx(ctx, 2 * 4f)
        for (acts0 in ACTION_SETS) for (k in acts0.size..3) {
            // the narrowest pill: every set also at 3 pills
            val acts = acts0.take(3)
            val pill = NotifRender.pillWidthPx(ctx, screen, k)
            val texts = acts.map { Notifications.rtl(it.label) }
            for ((path, tf, caps) in listOf(
                Triple("bitmap", tfApp, acts.map { a -> pill - pad - (if (NotifRender.statusIconSmall(a.icon) != null) glyph else 0) }),
                Triple("text", android.graphics.Typeface.DEFAULT_BOLD, acts.map { a -> pill - ir.konkur.planner.widget.W4Text.dpPx(ctx, 6f) - (if (NotifRender.statusIconSmall(a.icon) != null) ir.konkur.planner.widget.W4Text.dpPx(ctx, 22f) else 0) }))) {
                val sizes = NotifRender.buttonLabelSizesPx(ctx, texts, caps, tf)
                if (k == 3) println("V92 SIZES ${screenDp}dp/$path: " + texts.indices.joinToString { "«${acts[it].label}» %.1fsp".format(sizes[it] / sd) })
                texts.forEachIndexed { i, t ->
                    val tag = "${screenDp}dp/$k pills/$path «${acts[i].label}»"
                    val p = TextPaint().apply { typeface = tf; textSize = sizes[i] }
                    val lay = NotifText.labelLayout(t, p)
                    if (lay.lineCount != 1) bad += "$tag: ${lay.lineCount} lines"
                    if (lay.text.toString() != t) bad += "$tag: text changed «${lay.text}»"
                    if (t.contains('…')) bad += "$tag: «…»"
                    if (android.text.Layout.getDesiredWidth(t, p) > caps[i]) bad += "$tag: wider than its pill"
                    // ≥ 9sp unless even 9sp does not fit this pill (then this label alone is smaller)
                    val min = NotifRender.BTN_MIN_SP * sd
                    if (sizes[i] < min - 0.01f) {
                        val at9 = TextPaint().apply { typeface = tf; textSize = min }
                        if (android.text.Layout.getDesiredWidth(t, at9) <= caps[i]) bad += "$tag: ${sizes[i] / sd}sp although 9sp fits"
                    }
                    if (path == "bitmap") {
                        val b = NotifText.renderLabel(ctx, t, sizes[i], tf)!!
                        if (b.height > lay.getLineBottom(0) + 1) bad += "$tag: bitmap taller than one line"
                    }
                }
            }
        }
        return bad
    }

    @Test @Config(qualifiers = "fa-w360dp-h780dp-xxhdpi") fun buttonLabelsOneLine_narrowestPills360dp() {
        val bad = singleLineProblems(360f)
        bad.forEach { println("V92 BTN: $it") }
        assertTrue("button label not one line: ${bad.take(8)}", bad.isEmpty())
    }

    @Test fun buttonLabelsOneLine_a56() {
        val bad = singleLineProblems(411f)
        assertTrue("button label not one line: ${bad.take(8)}", bad.isEmpty())
        // «۵ دقیقه بیشتر» — exactly that text, one line, ≥ 9sp, through the real renderer
        val seen = mutableMapOf<Int, Pair<String, Float>>()
        NotifRender.onBitmapText = { id, text, _, size -> seen[id] = text to size }
        Fa.englishDigits = false
        val card = cards(System.currentTimeMillis())[0]
        val s = NotifRender.spec(card, NotifStyles.DEFAULT, TextAlign.RIGHT, ir.konkur.planner.ui.theme.subjectArgb(card.subject), 0xFF5B6CF0.toInt())
        val v = inflate(NotifRender.fill(ctx, NotifRender.big(s.style.family, TextAlign.RIGHT), NotifRender.plainCard(s, 34), true, { null }))
        val (t, size) = seen[R.id.nv_b3_img] ?: error("«۵ دقیقه بیشتر» not drawn")
        assertEquals(Notifications.rtl("۵ دقیقه بیشتر"), t)
        assertTrue("≥ 9sp: ${size / sd}", size >= NotifRender.BTN_MIN_SP * sd - 0.01f)
        val img = v.findViewById<ImageView>(R.id.nv_b3_img)
        val bmp = (img.drawable as android.graphics.drawable.BitmapDrawable).bitmap
        val one = NotifText.labelLayout(t, TextPaint().apply { typeface = ir.konkur.planner.widget.W4Text.typeface(ctx, "vazirmatn", 0, true); textSize = size })
        assertEquals(1, one.lineCount)
        assertEquals("bitmap is one line high", one.height, bmp.height)
    }

    /* ---------------- 3. meta lines ---------------- */

    @Test fun metaLines_14spOpaqueAndWrapping() {
        Fa.englishDigits = false
        val bad = mutableListOf<String>()
        val card = cards(System.currentTimeMillis())[0]
        for (dark in listOf(false, true)) {
            RuntimeEnvironment.setQualifiers(if (dark) "+night" else "+notnight")
            for (st in NotifStyles.ALL) {
                val s = NotifRender.spec(card, st.id, TextAlign.RIGHT, ir.konkur.planner.ui.theme.subjectArgb(card.subject), 0xFF5B6CF0.toInt())
                for ((name, layout, big) in listOf(Triple("expanded", NotifRender.big(st.family, TextAlign.RIGHT), true), Triple("collapsed", NotifRender.small(TextAlign.RIGHT), false),
                        Triple("headsUp", NotifRender.headsUp(TextAlign.RIGHT), true))) {
                    val v = inflate(NotifRender.fill(ctx, layout, NotifRender.plainCard(s, 34), big, { null }), (180 * ctx.resources.displayMetrics.density).toInt())
                    val tag = "${st.id}/$name/${if (dark) "night" else "day"}"
                    val meta = v.findViewById<TextView>(R.id.nv_meta_txt)
                    if (meta == null || !shown(meta)) { bad += "$tag: no meta TextView"; continue }
                    if (meta.textSize < 13f * sd - 0.01f) bad += "$tag: meta ${meta.textSize / sd}sp < 13sp"
                    if (android.graphics.Color.alpha(meta.currentTextColor) != 255) bad += "$tag: meta alpha ${android.graphics.Color.alpha(meta.currentTextColor)}"
                    if (meta.text.toString() != Notifications.rtl(card.meta)) bad += "$tag: meta text changed"
                    if (big && meta.maxLines < 3) bad += "$tag: meta may not wrap (maxLines ${meta.maxLines})"
                    if (big && meta.lineCount < 2) bad += "$tag: long meta did not wrap at 180dp (${meta.lineCount} line)"
                    if (shown(v.findViewById(R.id.nv_meta_img))) bad += "$tag: meta still a bitmap"
                    val ps = NotifRender.plainCard(s, 34)
                    val pal = if (dark) ps.night else ps.day
                    if (ir.konkur.planner.art.Col.contrast(meta.currentTextColor, pal.bg) < 7.0) bad += "$tag: meta contrast ${ir.konkur.planner.art.Col.contrast(meta.currentTextColor, pal.bg)}"
                    v.findViewById<TextView>(R.id.nv_next)?.takeIf { shown(it) }?.let { nx ->
                        if (nx.textSize < 13f * sd - 0.01f) bad += "$tag: «بعدی» ${nx.textSize / sd}sp"
                        if (android.graphics.Color.alpha(nx.currentTextColor) != 255) bad += "$tag: «بعدی» alpha"
                        if (kotlin.math.abs(nx.textSize - meta.textSize) > 0.01f) bad += "$tag: «بعدی» and «هم‌اکنون» differ"
                    }
                }
            }
        }
        bad.forEach { println("V92 META: $it") }
        assertTrue("meta lines: ${bad.take(8)}", bad.isEmpty())
    }
}
