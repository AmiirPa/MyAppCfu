package ir.konkur.planner.v9

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.test.core.app.ApplicationProvider
import ir.konkur.engine.Fa
import ir.konkur.planner.R
import ir.konkur.planner.advisor.LlmClient
import ir.konkur.planner.advisor.Providers
import ir.konkur.planner.data.*
import ir.konkur.planner.focus.DndRestore
import ir.konkur.planner.notify.*
import ir.konkur.planner.shots.FixVirtualDeviceManager
import ir.konkur.planner.widget.Debounce
import ir.konkur.planner.widget.RingFit
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * v9 master checklist — app side, one test per row (rows 11, 12, 14–19, 21–36). Pure helpers are exercised directly;
 * where a row is about how the code / manifest / build is written, the test reads that file (path relative to app/app).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "fa-w360dp-h780dp-xxhdpi", shadows = [FixVirtualDeviceManager::class])
class V9RowsTest {
    private fun src(path: String): String {
        val f = listOf(File(path), File("app/$path"), File("/workspace/konkur/app/app/$path")).first { it.exists() }
        return f.readText()
    }
    private val main = "src/main/java/ir/konkur/planner"
    private fun allMainKotlin(): List<File> = listOf(File("src/main/java"), File("/workspace/konkur/app/app/src/main/java")).first { it.exists() }
        .walkTopDown().filter { it.extension == "kt" }.toList()

    private fun row(id: Long, day: Long, start: Int, end: Int, logged: Boolean = false, status: String = BlockStatus.PENDING, optional: Boolean = false, title: String = "عربی یازدهم درس ۲") =
        Unreported.Row(id, day, start, end, status, false, logged, optional, title)

    /* ---- row 11: unreported block after the day cutoff = not read, rescheduled, labelled «گزارش ندادی» ---- */
    @Test fun row11_unreportedAfterCutoff() {
        assertTrue(Unreported.pastCutoff(row(1, 100, 600, 645), today = 101))
        assertFalse("same day is before the cutoff", Unreported.pastCutoff(row(1, 100, 600, 645), today = 100))
        assertFalse("a logged block is reported", Unreported.pastCutoff(row(1, 100, 600, 645, logged = true), today = 101))
        assertEquals("گزارش ندادی", Unreported.label(BlockStatus.MISSED, Unreported.MODE))
        assertNull("«نخواندم» keeps its own label", Unreported.label(BlockStatus.MISSED, "manual"))
        assertNotEquals("نخواندم", Unreported.LABEL)
        // the repository marks them MISSED with logMode «unreported» (so the planner re-schedules them like «نخواندم»)
        val repo = src("$main/data/Repository.kt")
        assertTrue(repo.contains("Unreported.pastCutoff(")); assertTrue(repo.contains("Unreported.MODE"))
        // every status pill / line of the plan, calendar and focus screens
        val unrep = BlockEntity(epochDay = 100, start = 600, end = 645, subjectId = "arabic", title = "عربی", portionsJson = "[]", breakAfter = 0, phaseId = "p", pass = 1,
            status = BlockStatus.MISSED, logMode = Unreported.MODE)
        val missed = unrep.copy(logMode = "manual", readStatus = ReadStatus.NONE)
        assertEquals("گزارش ندادی", ir.konkur.planner.ui.screens.pillText(unrep))
        assertEquals("گزارش ندادی", ir.konkur.planner.ui.screens.statusText(unrep))
        assertEquals("نخواندم", ir.konkur.planner.ui.screens.pillText(missed))
        assertTrue(src("$main/ui/screens/PlanScreen.kt").contains("pillText(b)"))
        assertTrue(src("$main/widget/W4.kt").contains("Unreported.LABEL"))
    }

    /* ---- row 12: end-of-block reminder + one re-remind; day-end summary lists every unreported block ---- */
    @Test fun row12_reportReminderAndDayEnd() {
        assertEquals(1, AlertGuard.nextRepeat(false, 0, 3)); assertNull(AlertGuard.nextRepeat(false, 1, 3))
        assertEquals(3, AlertGuard.nextRepeat(true, 2, 3)); assertNull(AlertGuard.nextRepeat(true, 3, 3))
        val rows = listOf(row(1, 100, 600, 645), row(2, 100, 660, 705, logged = true), row(3, 100, 720, 765, title = "فارسی (۲) درس ۳"),
            row(4, 100, 1300, 1340), row(5, 100, 800, 840, optional = true), row(6, 99, 600, 640))
        val open = Unreported.today(rows, 100, nowMinute = 1200)
        assertEquals(listOf(1L, 3L), open.map { it.id })
        val (title, lines) = Unreported.summary(open)!!
        assertEquals("۲ جلسه‌ی امروز را گزارش ندادی", title)
        assertEquals(2, lines.size)
        lines.forEach { assertFalse("no parentheses: $it", it.contains('(') || it.contains(')')) }
        assertNull(Unreported.summary(emptyList()))
        val alarms = src("$main/notify/Alarms.kt")
        assertTrue(alarms.contains("AlertGuard.REREMIND_MINUTES")); assertTrue(alarms.contains("NotifIds.DAY_END"))
    }

    /* ---- rows 14/15: Persian digits default, digit setting, notification timer drawn with Persian digits ---- */
    @Test fun row14_digitsDefaultAndSetting() {
        assertFalse("Persian digits by default", AppPrefs().englishDigits)
        val was = Fa.englishDigits
        try {
            Fa.englishDigits = false; assertEquals("۱۲:۳۰", Fa.digits("12:30"))
            Fa.englishDigits = true; assertEquals("12:30", Fa.digits("12:30"))
            assertEquals(R.id.nv_chrono_lat, ChronoPick.pick(R.id.nv_chrono, R.id.nv_chrono_lat))
            Fa.englishDigits = false; assertEquals(R.id.nv_chrono, ChronoPick.pick(R.id.nv_chrono, R.id.nv_chrono_lat))
        } finally { Fa.englishDigits = was }
        // notification layouts use the app font, never the system sans-serif
        val res = listOf(File("src/main/res/layout"), File("/workspace/konkur/app/app/src/main/res/layout")).first { it.exists() }
        val sys = res.listFiles()!!.filter { it.name.startsWith("nv_") || it.name.startsWith("notif_") }.filter { it.readText().contains("fontFamily=\"sans-serif") }
        assertTrue("system font in ${sys.map { it.name }}", sys.isEmpty())
    }

    @Test fun row15_chronometerPersianDigits() {
        val res = listOf(File("src/main/res/layout"), File("/workspace/konkur/app/app/src/main/res/layout")).first { it.exists() }
        val A = "http://schemas.android.com/apk/res/android"
        var persian = 0; val bad = mutableListOf<String>()
        for (f in res.listFiles()!!.filter { it.extension == "xml" }) {
            val doc = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }.newDocumentBuilder().parse(f)
            val n = doc.getElementsByTagName("Chronometer")
            for (i in 0 until n.length) {
                val e = n.item(i) as org.w3c.dom.Element
                val id = e.getAttributeNS(A, "id"); val font = e.getAttributeNS(A, "fontFamily")
                if (id.endsWith("_lat")) continue
                persian++
                if (!font.contains("_fd_")) bad += "${f.name} $id $font"
            }
        }
        assertTrue(persian >= 30); assertTrue("Chronometer without the Persian-digit font: $bad", bad.isEmpty())
        // the *_fd_ font draws the Latin code points the Chronometer emits («11:52») with Persian glyphs («۱۱:۵۲»)
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        fun draw(tf: android.graphics.Typeface, s: String): Bitmap {
            val b = Bitmap.createBitmap(400, 120, Bitmap.Config.ARGB_8888); val c = Canvas(b); c.drawColor(Color.WHITE)
            c.drawText(s, 10f, 90f, Paint().apply { typeface = tf; textSize = 72f; color = Color.BLACK; isAntiAlias = false }); return b
        }
        val fd = draw(ctx.resources.getFont(R.font.vazirmatn_fd_bold), "11:52")
        val fa = draw(ctx.resources.getFont(R.font.vazirmatn_bold), "۱۱:۵۲")
        val lat = draw(android.graphics.Typeface.DEFAULT_BOLD, "11:52")
        assertTrue("fd font draws Persian digits", fd.sameAs(fa))
        assertFalse("and they differ from Latin digits", fd.sameAs(lat))
    }

    /* ---- row 16: notification text: short end title, no stray ′ / ', no parentheses ---- */
    @Test fun row16_notificationText() {
        assertEquals("جلسه تموم شد؛ خوندی؟", NotifTexts.END_TITLE)
        val c = NotifTexts.end("فارسی (۲) درس ۱۰: ادبیات انقلاب اسلامی", "بعدی · عربی یازدهم · ۱۷:۲۵", "literature", false)
        assertEquals(NotifTexts.END_TITLE, c.headline)
        assertEquals("۴۵ دقیقه", NotifPlain.clean("۴۵′"))
        assertEquals("۴۵ دقیقه", NotifPlain.clean("45'").let { Fa.digits(it) })
        val cleaned = NotifPlain.clean("فارسی (۲) درس ۱۰ (ویژهٔ نهایی)")
        assertFalse(cleaned.contains('(') || cleaned.contains(')') || cleaned.contains('′') || cleaned.contains('\''))
        listOf(c.headline, c.meta, c.next.orEmpty()).forEach { assertFalse("«$it»", it.contains('′') || it.contains('(')) }
    }

    /* ---- row 17: start line is «۳۰ دقیقه تا ۱۶:۱۵», never «دقیقه • تا ۱۵، ۳۰ دقیقه» ---- */
    @Test fun row17_startMetaNotGarbled() {
        val c = NotifTexts.start("عربی یازدهم درس ۲", "۳۰", "۱۶:۱۵", null, "arabic")
        val all = c.headline + " | " + c.meta
        assertFalse("«•» in $all", all.contains('•'))
        assertFalse("garbled «دقیقه • تا» in $all", Regex("دقیقه\\s*[•·،]\\s*تا").containsMatchIn(all))
        // v10 (the user 2026-12-05, device shot device-shot): «۳۰ دقیقه تا ۱۶:۱۵» next to a video range was unreadable → the
        // session is now the explicit clock range «… · ۱۵:۴۵ تا ۱۶:۱۵» in the user's «هم‌اکنون:» line (start clock = end − minutes)
        assertEquals("start meta: $all", "هم‌اکنون: عربی یازدهم درس ۲ · ۱۵:۴۵ تا ۱۶:۱۵", c.meta)
        // Android 12+: no own card / handle bar (the system draws the card)
        assertTrue(src("$main/notify/NotifRender.kt").contains("plainCard"))
    }

    /* ---- row 18: ring % real, never «۰٪» for a small non-zero share, text inside the ring hole ---- */
    @Test fun row18_ringPercent() {
        assertEquals("۰٪", ir.konkur.planner.ui.components.Pct.plain(RingFit.pct(0.0)))
        assertEquals("۰٫۴٪", ir.konkur.planner.ui.components.Pct.plain(RingFit.pct(0.004)))
        assertEquals("۵٪", ir.konkur.planner.ui.components.Pct.plain(RingFit.pct(0.05)))
        assertEquals("۵۰٪", ir.konkur.planner.ui.components.Pct.plain(RingFit.pct(0.5)))
        assertEquals("۱۰۰٪", ir.konkur.planner.ui.components.Pct.plain(RingFit.pct(1.3)))
        val ring = 300; val inset = RingFit.insetPx(ring)
        assertTrue(inset in 1 until ring / 2)
        assertEquals((ring * RingFit.TEXT_SHARE).toInt().toDouble(), (ring - 2 * inset).toDouble(), 2.0)
    }

    /* ---- row 19: no English keys in the UI; chips single-line ---- */
    @Test fun row19_noEnglishKeys() {
        for ((k, fa) in SubjectFa.NAMES) { assertFalse("$k → $fa", SubjectFa.hasLatin(fa)) }
        assertEquals("جامعه‌شناسی", SubjectFa.name("sociology"))
        assertEquals("علوم و فنون ادبی", SubjectFa.name("literature"))
        assertEquals("تاریخ", SubjectFa.name("history", "history"))
        assertEquals("درس", SubjectFa.name("unknown_key"))
        assertEquals("اولویت: جامعه‌شناسی و علوم و فنون ادبی", SubjectFa.clean("اولویت: sociology و literature"))
        assertEquals("مدل gpt را ببین", SubjectFa.clean("مدل gpt را ببین"))
        assertEquals("فلسفه و منطق", Titles.persianOrTitle("philosophy_logic") { it })
        val comp = src("$main/ui/components/Components.kt")
        assertTrue(comp.contains("SubjectFa.clean(text)")); assertTrue(comp.contains("singleLine"))
        // every chip label is single-line
        val chips = allMainKotlin().flatMap { f -> f.readLines().mapIndexedNotNull { i, l ->
            if (Regex("(FilterChip|AssistChip)\\(").containsMatchIn(l) && l.contains("AutoText(") && !l.contains("singleLine = true")) "${f.name}:${i + 1}" else null } }
        assertTrue("chips that may wrap: $chips", chips.isEmpty())
        // fallbacks never return the raw id
        assertFalse(src("$main/data/Repository.kt").contains("?.title?.let { Fa.text(it) } ?: id"))
    }

    /* ---- row 21: restore remaps events.blockId; import + replan in one transaction ---- */
    @Test fun row21_restoreRemapAtomic() {
        val m = BackupCodec.idMap(listOf(10L, null, 12L), listOf(101L, 102L, 103L))
        assertEquals(mapOf(10L to 101L, 12L to 103L), m)
        assertEquals(103L, BackupCodec.remap(12L, m)); assertNull(BackupCodec.remap(11L, m)); assertNull(BackupCodec.remap(null, m))
        val repo = src("$main/data/Repository.kt")
        assertTrue(repo.contains("db.withTransaction {")); assertTrue(repo.contains("insertAllIds(")); assertTrue(repo.contains("BackupCodec.remap("))
        assertTrue(src("$main/data/Db.kt").contains("@Insert suspend fun insertAllIds(b: List<BlockEntity>): List<Long>"))
    }

    /* ---- row 22: backup carries engine_v5 prefs, plan_meta.json, plan_v5.json, custom font ---- */
    @Test fun row22_backupFiles() {
        val files = mapOf("plan_meta.json" to "{\"a\":1}".toByteArray(), "plan_v5.json" to "[]".toByteArray(), "font_custom.ttf" to byteArrayOf(0, 1, 2, -1))
        val back = BackupCodec.unpackFiles(BackupCodec.packFiles(files))
        assertEquals(files.keys, back.keys); files.forEach { (k, v) -> assertArrayEquals(v, back[k]) }
        assertFalse(BackupCodec.safeName("../x")); assertFalse(BackupCodec.safeName("a/b")); assertTrue(BackupCodec.safeName("plan_v5.json"))
        val repo = src("$main/data/Repository.kt")
        listOf("plan_meta.json", "plan_v5.json", "engine_v5").forEach { assertTrue("backup lacks $it", repo.contains(it)) }
        assertTrue("custom font in backup", Regex("font", RegexOption.IGNORE_CASE).containsMatchIn(repo.substringAfter("BackupCodec.packFiles(").take(1500)))
    }

    /* ---- row 23: receivers: exception handler; rescheduleAll always runs ---- */
    @Test fun row23_receiverRescheduleAlwaysRuns() = runBlocking {
        var after = false; var done = false
        ReceiverSafety.guarded({ error("db broken") }, { after = true }, { done = true })
        assertTrue(after); assertTrue(done)
        var done2 = false
        ReceiverSafety.guarded({ }, { error("schedule broken") }, { done2 = true })
        assertTrue("goAsync finished even when the reschedule throws", done2)
        assertTrue(src("$main/notify/Alarms.kt").contains("ReceiverSafety.launch("))
        assertNotNull(ReceiverSafety.handler)
    }

    /* ---- row 24: LLM request formats, Gemini key in header, current model names, one key path ---- */
    @Test fun row24_llmRequests() {
        val ant = Providers.of("anthropic"); val gem = Providers.of("gemini"); val oai = Providers.of("openai")
        val (u1, b1, h1) = LlmClient.request(ant, "https://api.anthropic.com/v1/messages", "claude-x", "K", "سلام")
        assertEquals("K", h1["x-api-key"]); assertNotNull(h1["anthropic-version"]); assertFalse(h1.containsKey("Authorization"))
        val j1 = Json.parseToJsonElement(b1).jsonObject; assertEquals(900, j1["max_tokens"]!!.jsonPrimitive.int); assertEquals("user", j1["messages"]!!.jsonArray[0].jsonObject["role"]!!.jsonPrimitive.content)
        assertTrue(u1.endsWith("/v1/messages"))
        val (u2, b2, h2) = LlmClient.request(gem, "https://generativelanguage.googleapis.com/v1beta/models/", "gemini-m", "GKEY", "سلام")
        assertEquals("https://generativelanguage.googleapis.com/v1beta/models/gemini-m:generateContent", u2)
        assertFalse("Gemini key never in the URL", u2.contains("GKEY") || u2.contains("key="))
        assertEquals("GKEY", h2["x-goog-api-key"])
        assertEquals("سلام", Json.parseToJsonElement(b2).jsonObject["contents"]!!.jsonArray[0].jsonObject["parts"]!!.jsonArray[0].jsonObject["text"]!!.jsonPrimitive.content)
        val (_, b3, h3) = LlmClient.request(oai, "https://api.openai.com/v1/chat/completions", "gpt-5-mini", "OK", "سلام")
        assertEquals("Bearer OK", h3["Authorization"]); assertFalse("reasoning model: default temperature", Json.parseToJsonElement(b3).jsonObject.containsKey("temperature"))
        // the reply parsers
        assertEquals("الف", LlmClient.reply(ant, Json.parseToJsonElement("{\"content\":[{\"type\":\"text\",\"text\":\"الف\"}]}").jsonObject))
        assertEquals("ب", LlmClient.reply(gem, Json.parseToJsonElement("{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"ب\"}]}}]}").jsonObject))
        assertEquals("پ", LlmClient.reply(oai, Json.parseToJsonElement("{\"choices\":[{\"message\":{\"content\":\"پ\"}}]}").jsonObject))
        // one read path of the key: nothing reads AppPrefs.llmKey for a request
        val readers = allMainKotlin().filter { f -> f.readText().let { it.contains("LlmClient.chat(") && it.contains(".llmKey") && !it.contains("ApiKeyMove") } }
        assertTrue("llmKey read outside SecureStore: ${readers.map { it.name }}", readers.isEmpty())
        assertEquals(AppPrefs(llmKey = "") to "sk", ApiKeyMove.split(AppPrefs(llmKey = "sk")))
    }

    /* ---- row 25: notification ids in dedicated ranges, no collision ---- */
    @Test fun row25_notifIds() {
        assertEquals(NotifIds.ALL.size, NotifIds.ALL.toSet().size)
        NotifIds.ALL.forEach { assertTrue("$it in its range", it in NotifIds.range(it)) }
        assertEquals(4300..4399, NotifIds.range(NotifIds.CHAIN))
        assertNotEquals(NotifIds.range(NotifIds.DAY_END), NotifIds.range(NotifIds.REPORT_DAY))
        val computed = allMainKotlin().flatMap { f -> f.readLines().mapIndexedNotNull { i, l -> if (Regex("notifId\\s*\\(|\\(blockId\\s*%|blockId\\.toInt\\(\\)\\s*\\+").containsMatchIn(l)) "${f.name}:${i + 1}" else null } }
        assertTrue("ids computed from block ids: $computed", computed.isEmpty())
    }

    /* ---- row 26: Ack per kind ---- */
    @Test fun row26_ackPerKind() {
        val store = HashMap<String, Long>(); val now = 10_000_000L
        store[AckKeys.key(7, AlarmScheduler.T_START)] = now - 1000
        assertTrue(AckKeys.isAcked({ store[it] ?: 0L }, 7, AlarmScheduler.T_START, now))
        assertFalse("START ack does not silence END", AckKeys.isAcked({ store[it] ?: 0L }, 7, AlarmScheduler.T_END, now))
        store[AckKeys.key(7, AckKeys.ALL)] = now - 1000
        assertTrue(AckKeys.isAcked({ store[it] ?: 0L }, 7, AlarmScheduler.T_END, now))
        assertFalse("older than 3 h", AckKeys.isAcked({ store[it] ?: 0L }, 7, AlarmScheduler.T_END, now + 4 * 3600_000L))
    }

    /* ---- row 27: snooze cancelled when the block is logged ---- */
    @Test fun row27_snoozeCancelledOnLog() {
        assertFalse(AlertGuard.shouldAlert(BlockStatus.PENDING, logged = true))
        assertFalse(AlertGuard.shouldAlert(BlockStatus.DONE, logged = false))
        assertTrue(AlertGuard.shouldAlert(BlockStatus.PENDING, logged = false))
        assertTrue(src("$main/notify/Alarms.kt").contains("AlarmScheduler.cancelSnooze(ctx, blockId)"))
    }

    /* ---- row 28: AlarmActivity rings for a limited time ---- */
    @Test fun row28_alarmTimeout() {
        assertTrue(AlarmActivity.RING_TIMEOUT_MS in 15_000L..180_000L)
        val a = src("$main/notify/AlarmActivity.kt")
        assertTrue(a.contains("postDelayed(timeout, RING_TIMEOUT_MS)")); assertTrue(a.contains("removeCallbacks(timeout)"))
    }

    /* ---- row 29: DnD restored on boot after the focus ended ---- */
    @Test fun row29_dndRestore() {
        assertTrue(DndRestore.needed(focusUntil = 1000, now = 2000))
        assertFalse("focus still running", DndRestore.needed(3000, 2000))
        assertFalse("no focus", DndRestore.needed(0, 2000))
        assertTrue(src("$main/focus/Focus.kt").contains("DndRestore.needed("))
    }

    /* ---- row 30: updateApp atomic; a decode error never overwrites with defaults ---- */
    @Test fun row30_safeUpdate() {
        assertEquals(6, SafeUpdate.next(null, { it.toIntOrNull() }, 5) { it + 1 })
        assertEquals(8, SafeUpdate.next("7", { it.toIntOrNull() }, 5) { it + 1 })
        try { SafeUpdate.next("{broken", { it.toIntOrNull() }, 5) { it + 1 }; fail("corrupt value overwritten") } catch (_: SafeUpdate.Corrupt) {}
        val p = src("$main/data/Prefs.kt")
        assertTrue(p.contains("ctx.dataStore.edit { p ->") && p.contains("SafeUpdate.next(p[kApp]"))
    }

    /* ---- row 31: SAF backup create-then-delete; the autoBackup comment matches the code ---- */
    @Test fun row31_safOrder() {
        assertEquals("konkur-backup.new.json", SafOrder.tempName("konkur-backup.json"))
        assertTrue(SafOrder.steps.indexOf("write") < SafOrder.steps.indexOf("delete_old"))
        assertTrue(SafOrder.steps.indexOf("create") < SafOrder.steps.indexOf("delete_old"))
        assertTrue(src("$main/data/SafBackup.kt").contains("SafOrder.tempName(name)"))
    }

    /* ---- row 32: widget updateAll debounced ---- */
    @Test fun row32_widgetDebounce() {
        val d = Debounce(); var scheduled = 0
        repeat(5) { d.request(it * 10L) { scheduled++ } }
        assertEquals(1, scheduled); assertTrue(d.fire()); assertFalse(d.fire()); assertEquals(1, d.renders)
        d.request(1000) { scheduled++ }; assertEquals(2, scheduled)
        assertTrue(src("$main/widget/W4.kt").contains("debounce.request("))
    }

    /* ---- row 33: applyV3Defaults does not force the target or the soldier routine ---- */
    @Test fun row33_v3DefaultsKeepChoices() {
        val vm = src("$main/ui/MainViewModel.kt")
        val body = vm.substringAfter("private suspend fun applyV3Defaults()").substringBefore("\n    init {")
        listOf("target", "soldier", "sarbaz", "Sarbaz").forEach { assertFalse("applyV3Defaults touches $it", body.contains(it)) }
    }

    /* ---- row 34: cleartext only for local model servers ---- */
    @Test fun row34_cleartextLocalOnly() {
        val m = src("src/main/AndroidManifest.xml")
        assertTrue(m.contains("android:usesCleartextTraffic=\"false\"")); assertTrue(m.contains("@xml/network_security_config"))
        val x = src("src/main/res/xml/network_security_config.xml")
        assertTrue(x.contains("<base-config cleartextTrafficPermitted=\"false\""))
        val domains = Regex("<domain[^>]*>([^<]+)</domain>").findAll(x).map { it.groupValues[1] }.toSet()
        assertEquals(setOf("localhost", "127.0.0.1", "10.0.2.2", "local", "lan", "home.arpa"), domains)
    }

    /* ---- row 35: bundled data identical to ../data; a missing json fails the build; questionnaire resolved ---- */
    @Test fun row35_dataCopy() {
        val app = listOf(File("data/books.json"), File("/workspace/konkur/app/app/data/books.json")).first { it.exists() }
        val root = listOf(File("../../data/books.json"), File("/workspace/konkur/data/books.json")).first { it.exists() }
        assertArrayEquals("app/app/data/books.json == data/books.json", root.readBytes(), app.readBytes())
        val g = src("build.gradle.kts")
        assertTrue(g.contains("throw GradleException(\"Konkur data missing"))
        assertFalse("questionnaire.json is not a separate file", g.contains("\"questionnaire.json\""))
        val strategy = listOf(File("data/strategy.json"), File("/workspace/konkur/data/strategy.json"), File("/workspace/konkur/app/app/data/strategy.json")).first { it.exists() }.readText()
        assertTrue("questionnaire lives in strategy.json («assessment», read by Assessment.kt)", strategy.contains("\"assessment\""))
    }

    /* ---- row 36: BootReceiver not exported; dead code gone; passGrowth date from data; docs updated ---- */
    @Test fun row36_cleanup() {
        val m = src("src/main/AndroidManifest.xml")
        assertTrue(Regex("\\.notify\\.BootReceiver\"\\s+android:exported=\"false\"").containsMatchIn(m))
        val dead = allMainKotlin().flatMap { f -> f.readLines().mapIndexedNotNull { i, l -> if (l.contains("|| true)") && !l.trimStart().startsWith("//")) "${f.name}:${i + 1}" else null } }
        assertTrue("dead conditions: $dead", dead.isEmpty())
        val pg = src("$main/data/Repository.kt").substringAfter("suspend fun passGrowth()").take(2500)
        assertFalse("hard-coded 1406/3/31", Regex("1406\\s*,\\s*3\\s*,\\s*31|1406/0?3/31").containsMatchIn(pg))
        val readme = listOf(File("../README.md"), File("/workspace/konkur/app/README.md")).first { it.exists() }.readText()
        val build = listOf(File("../BUILD.md"), File("/workspace/konkur/app/BUILD.md")).first { it.exists() }.readText()
        assertTrue("README mentions v9", readme.contains("v9")); assertTrue("BUILD mentions v9", build.contains("v9"))
    }
}
