package ir.konkur.planner.v14

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

/**
 * v14 data operations (report cards, wrong answers, doubts, FSRS cards, voice notes, timed sets, coefficients, the next
 * session for the tile / shortcut, the low-energy swap). Files (photos, audio) stay inside the app's private storage.
 */
object V14Repo {
    private val repo get() = KonkurApp.repo
    private val dao get() = repo.db.v14()
    val scheduler by lazy { Fsrs.Scheduler() }
    fun today(): Long = LocalDate.now().toEpochDay()

    /* ---------------- coefficients (feature 8: stored for the engine to read later; the engine does NOT read them yet) */
    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("v14"), Context.MODE_PRIVATE)
    fun coefficients(ctx: Context): Map<String, Int> = KonkurSubjects.parse(sp(ctx).getString("coef1405", null))
    fun saveCoefficients(ctx: Context, m: Map<String, Int>) = sp(ctx).edit().putString("coef1405", KonkurSubjects.encode(m)).apply()
    fun resetCoefficients(ctx: Context) = sp(ctx).edit().remove("coef1405").apply()

    /* ---------------- report card */
    suspend fun saveReport(day: Long, title: String, kind: String, rows: List<ReportCard.Row>, note: String? = null): Long = withContext(Dispatchers.IO) {
        repo.db.withTransaction {
            val id = dao.insertReport(TestReportEntity(0, day, title.ifBlank { "آزمون" }, kind, System.currentTimeMillis(), note))
            dao.insertRows(rows.filter { it.questions > 0 }.map { TestReportRowEntity(0, id, it.subject, it.correct, it.wrong, it.blank) })
            id
        }
    }
    suspend fun deleteReport(id: Long) = withContext(Dispatchers.IO) { repo.db.withTransaction { dao.deleteRows(id); dao.deleteReportOnly(id) } }

    /** subject with the weakest percent in the latest report (for the mini test) */
    suspend fun weakSubject(): String? = withContext(Dispatchers.IO) {
        val last = dao.allReports().lastOrNull() ?: return@withContext null
        dao.allRows().filter { it.reportId == last.id && it.correct + it.wrong + it.blank > 0 }
            .minByOrNull { ReportCard.percent(it.correct, it.wrong, it.blank) }?.subject
    }

    /* ---------------- wrong answers */
    suspend fun addWrong(subject: String, lesson: String?, text: String?, photo: String?, reason: String, reportId: Long? = null): Long = withContext(Dispatchers.IO) {
        val st = WrongReturn.create(today())
        dao.insertWrong(WrongItemEntity(0, System.currentTimeMillis(), subject, lesson?.ifBlank { null }, text?.ifBlank { null }, photo, reason, st.baseDay, st.stage, st.nextDue))
    }
    suspend fun reviewWrong(w: WrongItemEntity, right: Boolean) = withContext(Dispatchers.IO) {
        val s = WrongReturn.review(WrongReturn.State(w.baseDay, w.stage, w.nextDue), today(), right)
        dao.updateWrong(w.copy(baseDay = s.baseDay, stage = s.stage, nextDue = s.nextDue, lastReviewDay = today()))
    }
    suspend fun setMastered(w: WrongItemEntity, on: Boolean) = withContext(Dispatchers.IO) {
        dao.updateWrong(if (on) w.copy(mastered = true) else w.copy(mastered = false, stage = 0, baseDay = today(), nextDue = today() + 1))
    }
    suspend fun deleteWrong(w: WrongItemEntity) = withContext(Dispatchers.IO) { dao.deleteWrong(w.id); w.photoPath?.let { runCatching { File(it).delete() } } }

    /* ---------------- doubts */
    suspend fun addDoubt(text: String?, photo: String?, subject: String?, lessonId: String?, lessonTitle: String?, blockId: Long?): Long = withContext(Dispatchers.IO) {
        dao.insertDoubt(DoubtEntity(0, System.currentTimeMillis(), text?.ifBlank { null }, photo, subject, lessonId, lessonTitle, blockId))
    }
    suspend fun resolveDoubt(d: DoubtEntity, answer: String?, on: Boolean = true) = withContext(Dispatchers.IO) {
        dao.updateDoubt(d.copy(resolved = on, resolvedAt = if (on) System.currentTimeMillis() else null, answer = answer?.ifBlank { null } ?: d.answer))
    }
    suspend fun linkDoubt(d: DoubtEntity, lessonId: String?, lessonTitle: String?) = withContext(Dispatchers.IO) { dao.updateDoubt(d.copy(lessonId = lessonId, lessonTitle = lessonTitle)) }
    suspend fun deleteDoubt(d: DoubtEntity) = withContext(Dispatchers.IO) { dao.deleteDoubt(d.id); d.photoPath?.let { runCatching { File(it).delete() } } }

    /* ---------------- flash cards (FSRS) */
    suspend fun addCard(subject: String, front: String, back: String): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        dao.insertCard(FlashCardEntity(0, subject, front.trim(), back.trim(), now, Fsrs.LEARNING, 0, null, null, now, null))
    }
    fun toFsrs(c: FlashCardEntity) = Fsrs.Card(c.state, c.step, c.stability, c.difficulty, c.due, c.lastReview)
    suspend fun reviewCard(c: FlashCardEntity, rating: Int, now: Long = System.currentTimeMillis()): FlashCardEntity = withContext(Dispatchers.IO) {
        val n = scheduler.review(toFsrs(c), rating, now)
        val lapse = c.state == Fsrs.REVIEW && rating == Fsrs.AGAIN
        val u = c.copy(state = n.state, step = n.step, stability = n.stability, difficulty = n.difficulty, due = n.due, lastReview = n.lastReview,
            reps = c.reps + 1, lapses = c.lapses + if (lapse) 1 else 0)
        repo.db.withTransaction { dao.updateCard(u); dao.insertReview(FlashReviewEntity(0, c.id, now, rating, c.state)) }
        u
    }
    suspend fun editCard(c: FlashCardEntity, front: String, back: String, subject: String) = withContext(Dispatchers.IO) { dao.updateCard(c.copy(front = front.trim(), back = back.trim(), subject = subject)) }
    suspend fun deleteCard(id: Long) = withContext(Dispatchers.IO) { repo.db.withTransaction { dao.deleteCardReviews(id); dao.deleteCardOnly(id) } }
    suspend fun dueCards(subject: String?, limit: Int = 200) = withContext(Dispatchers.IO) { dao.dueCards(System.currentTimeMillis(), subject, limit) }

    /* ---------------- voice */
    fun voiceDir(ctx: Context) = File(ir.konkur.planner.PlannerNs.files(ctx), "v14voice").apply { mkdirs() }
    suspend fun addVoice(path: String, durationMs: Long, subject: String?, title: String?, blockId: Long?) = withContext(Dispatchers.IO) {
        dao.insertVoice(VoiceNoteEntity(0, System.currentTimeMillis(), path, durationMs, subject, title?.ifBlank { null }, blockId))
    }
    suspend fun deleteVoice(v: VoiceNoteEntity) = withContext(Dispatchers.IO) { dao.deleteVoice(v.id); runCatching { File(v.path).delete() } }

    /* ---------------- photos: a picked / taken picture is copied into the app (private; never leaves the phone) */
    fun photoDir(ctx: Context) = File(ir.konkur.planner.PlannerNs.files(ctx), "v14photos").apply { mkdirs() }
    fun newPhotoFile(ctx: Context) = File(photoDir(ctx), "p_${System.currentTimeMillis()}.jpg")
    suspend fun importPhoto(ctx: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val f = newPhotoFile(ctx)
            ctx.contentResolver.openInputStream(uri)!!.use { inp -> f.outputStream().use { inp.copyTo(it) } }
            if (f.length() == 0L) { f.delete(); null } else f.absolutePath
        }.getOrNull()
    }

    /* ---------------- timed sets → report card (+ wrong answers optional) */
    suspend fun saveSet(subject: String, count: Int, secPerQ: Int, answers: IntArray, key: IntArray?, times: IntArray?, usedSec: Int, res: AnswerSheet.Result): Long = withContext(Dispatchers.IO) {
        val title = "تست زمان‌دار ${KonkurSubjects.fa(subject)}"
        val rid = saveReport(today(), title, "set", listOf(ReportCard.Row(subject, res.correct, res.wrong, res.blank)))
        dao.insertSet(AnswerSetEntity(0, System.currentTimeMillis(), subject, count, secPerQ, AnswerSheet.encode(answers), key?.let { AnswerSheet.encode(it) },
            times?.joinToString(","), usedSec, rid))
        rid
    }

    /* ---------------- time packs input */
    suspend fun packInput(): TimePacks.Input = withContext(Dispatchers.IO) {
        val today = today()
        val lastRead = repo.db.blocks().range(today - 14, today).filter { it.status == BlockStatus.DONE || it.status == BlockStatus.PARTIAL }.maxByOrNull { (it.loggedAt ?: 0L) }
        TimePacks.Input(
            dueCards = dao.dueCardCount(System.currentTimeMillis()),
            dueWrongs = dao.dueWrongs(today).size,
            openDoubts = runCatching { repo.db.query("SELECT COUNT(*) FROM doubts WHERE resolved = 0", null).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 } }.getOrDefault(0),
            weakSubject = weakSubject(),
            lastLesson = lastRead?.let { SubjectFa.clean(it.shortTitle ?: it.title) },
            lastLessonSubject = lastRead?.let { KonkurSubjects.ofAppSubject(it.subjectId) }
        )
    }

    /* ---------------- next / running session (tile, shortcut) */
    data class Sessions(val running: BlockEntity?, val next: BlockEntity?)
    suspend fun sessions(): Sessions = withContext(Dispatchers.IO) {
        val today = today()
        val now = repo.minuteOf(System.currentTimeMillis())
        val rows = repo.db.blocks().range(today, today)
        val running = rows.firstOrNull { it.status == BlockStatus.PENDING && it.actualStart != null && it.actualEnd == null }
        val next = rows.filter { it.status == BlockStatus.PENDING && it.actualStart == null && it.end > now }.minByOrNull { it.start }
        Sessions(running, next)
    }

    /* ---------------- low energy (feature 7) */
    suspend fun energyLow(): Boolean = withContext(Dispatchers.IO) {
        val today = today()
        val check = repo.v6Overrides()[today]?.energy
        val log = repo.db.events().day(today)?.energy
        EnergySwap.isLow(check, log)
    }
    suspend fun setLowEnergyToday() = withContext(Dispatchers.IO) {
        repo.setDayLog(today()) { it.copy(energy = 2) }
        repo.event(ir.konkur.planner.data.Ev.ENERGY, value = 2, extra = "{\"v14\":\"low\"}")
    }
    /** records the swap (the original session is NOT credited: it stays in the debt and the normal reflow re-places it) */
    suspend fun recordSwap(blockId: Long, light: EnergySwap.Light, minutes: Int, subject: String?) =
        repo.event(EnergySwap.EVENT, blockId, minutes, "app", EnergySwap.extra(light, minutes, subject))
    suspend fun swapsToday(): Int = withContext(Dispatchers.IO) { repo.db.events().range(today(), today()).count { it.type == EnergySwap.EVENT } }
}
