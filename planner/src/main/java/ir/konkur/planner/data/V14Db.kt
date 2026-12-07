package ir.konkur.planner.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/* ============================================================== v14 tables (DB version 6, additive only) */

/** one test result (a mock exam, a timed set, a test of the plan): header; the per-subject rows are in [TestReportRowEntity] */
@Entity(tableName = "test_reports", indices = [Index("epochDay")])
data class TestReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val title: String,
    /** "mock" | "set" | "manual" */
    val kind: String,
    val createdAt: Long,
    val note: String? = null
)

@Entity(tableName = "test_report_rows", indices = [Index("reportId")])
data class TestReportRowEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reportId: Long,
    /** Konkur subject key ([ir.konkur.planner.v14.KonkurSubjects]) */
    val subject: String,
    val correct: Int,
    val wrong: Int,
    val blank: Int
)

/** a wrong question kept in «دفتر غلط‌ها»; returns on day +1, +3, +7, +21 ([ir.konkur.planner.v14.WrongReturn]) */
@Entity(tableName = "wrong_items", indices = [Index("nextDue")])
data class WrongItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val subject: String,
    val lesson: String? = null,
    val text: String? = null,
    /** private file inside the app (filesDir/v14photos/…) */
    val photoPath: String? = null,
    /** concept | careless | time | unknown */
    val reason: String,
    val baseDay: Long,
    @ColumnInfo(defaultValue = "0") val stage: Int = 0,
    val nextDue: Long? = null,
    @ColumnInfo(defaultValue = "0") val mastered: Boolean = false,
    val lastReviewDay: Long? = null,
    val reportId: Long? = null
)

/** «اشکال»: a doubt captured quickly (text and/or photo), resolved later; optional link to a lesson */
@Entity(tableName = "doubts")
data class DoubtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val text: String? = null,
    val photoPath: String? = null,
    val subject: String? = null,
    val lessonId: String? = null,
    val lessonTitle: String? = null,
    val blockId: Long? = null,
    @ColumnInfo(defaultValue = "0") val resolved: Boolean = false,
    val resolvedAt: Long? = null,
    val answer: String? = null
)

/** an FSRS flash card ([ir.konkur.planner.v14.Fsrs]); a deck = the cards of one Konkur subject */
@Entity(tableName = "flash_cards", indices = [Index("subject"), Index("due")])
data class FlashCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val front: String,
    val back: String,
    val createdAt: Long,
    @ColumnInfo(defaultValue = "1") val state: Int = 1,
    val step: Int? = 0,
    val stability: Double? = null,
    val difficulty: Double? = null,
    val due: Long,
    val lastReview: Long? = null,
    @ColumnInfo(defaultValue = "0") val reps: Int = 0,
    @ColumnInfo(defaultValue = "0") val lapses: Int = 0
)

/** one review of a card (the FSRS review log; lets a later optimizer re-fit the parameters) */
@Entity(tableName = "flash_reviews", indices = [Index("cardId")])
data class FlashReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardId: Long,
    val time: Long,
    val rating: Int,
    val stateBefore: Int
)

/** a short voice summary recorded by the student (filesDir/v14voice/…m4a) */
@Entity(tableName = "voice_notes")
data class VoiceNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val path: String,
    val durationMs: Long,
    val subject: String? = null,
    val title: String? = null,
    val blockId: Long? = null
)

/** a timed set with the on-screen answer sheet (answers / key «1,0,3,…», 0 = blank) */
@Entity(tableName = "answer_sets")
data class AnswerSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val subject: String,
    val count: Int,
    val secPerQ: Int,
    val answers: String,
    val keyText: String? = null,
    val timesText: String? = null,
    val usedSec: Int,
    val reportId: Long? = null
)

@Dao
interface V14Dao {
    /* report cards */
    @Insert suspend fun insertReport(r: TestReportEntity): Long
    @Insert suspend fun insertRows(r: List<TestReportRowEntity>)
    @Query("SELECT * FROM test_reports ORDER BY epochDay DESC, id DESC") fun observeReports(): Flow<List<TestReportEntity>>
    @Query("SELECT * FROM test_reports ORDER BY epochDay, id") suspend fun allReports(): List<TestReportEntity>
    @Query("SELECT * FROM test_report_rows") fun observeRows(): Flow<List<TestReportRowEntity>>
    @Query("SELECT * FROM test_report_rows") suspend fun allRows(): List<TestReportRowEntity>
    @Query("DELETE FROM test_report_rows WHERE reportId = :id") suspend fun deleteRows(id: Long)
    @Query("DELETE FROM test_reports WHERE id = :id") suspend fun deleteReportOnly(id: Long)

    /* wrong answers */
    @Insert suspend fun insertWrong(w: WrongItemEntity): Long
    @Update suspend fun updateWrong(w: WrongItemEntity)
    @Query("DELETE FROM wrong_items WHERE id = :id") suspend fun deleteWrong(id: Long)
    @Query("SELECT * FROM wrong_items ORDER BY mastered, nextDue IS NULL, nextDue, id DESC") fun observeWrongs(): Flow<List<WrongItemEntity>>
    @Query("SELECT * FROM wrong_items WHERE mastered = 0 AND nextDue IS NOT NULL AND nextDue <= :today ORDER BY nextDue, id") suspend fun dueWrongs(today: Long): List<WrongItemEntity>
    @Query("SELECT COUNT(*) FROM wrong_items WHERE mastered = 0 AND nextDue IS NOT NULL AND nextDue <= :today") fun observeDueWrongCount(today: Long): Flow<Int>
    @Query("SELECT * FROM wrong_items WHERE id = :id") suspend fun wrong(id: Long): WrongItemEntity?

    /* doubts */
    @Insert suspend fun insertDoubt(d: DoubtEntity): Long
    @Update suspend fun updateDoubt(d: DoubtEntity)
    @Query("DELETE FROM doubts WHERE id = :id") suspend fun deleteDoubt(id: Long)
    @Query("SELECT * FROM doubts ORDER BY resolved, createdAt DESC") fun observeDoubts(): Flow<List<DoubtEntity>>
    @Query("SELECT COUNT(*) FROM doubts WHERE resolved = 0") fun observeOpenDoubts(): Flow<Int>

    /* flash cards */
    @Insert suspend fun insertCard(c: FlashCardEntity): Long
    @Update suspend fun updateCard(c: FlashCardEntity)
    @Query("DELETE FROM flash_cards WHERE id = :id") suspend fun deleteCardOnly(id: Long)
    @Query("DELETE FROM flash_reviews WHERE cardId = :id") suspend fun deleteCardReviews(id: Long)
    @Query("SELECT * FROM flash_cards ORDER BY subject, due") fun observeCards(): Flow<List<FlashCardEntity>>
    @Query("SELECT * FROM flash_cards WHERE due <= :now AND (:subject IS NULL OR subject = :subject) ORDER BY due LIMIT :limit") suspend fun dueCards(now: Long, subject: String?, limit: Int): List<FlashCardEntity>
    @Query("SELECT COUNT(*) FROM flash_cards WHERE due <= :now") suspend fun dueCardCount(now: Long): Int
    @Insert suspend fun insertReview(r: FlashReviewEntity)

    /* voice */
    @Insert suspend fun insertVoice(v: VoiceNoteEntity): Long
    @Query("DELETE FROM voice_notes WHERE id = :id") suspend fun deleteVoice(id: Long)
    @Query("SELECT * FROM voice_notes ORDER BY createdAt DESC") fun observeVoice(): Flow<List<VoiceNoteEntity>>

    /* timed sets */
    @Insert suspend fun insertSet(s: AnswerSetEntity): Long
    @Update suspend fun updateSet(s: AnswerSetEntity)

    /* v14 backup / restore ([V14Backup]): every row with its id */
    @Query("SELECT * FROM wrong_items") suspend fun allWrongs(): List<WrongItemEntity>
    @Query("SELECT * FROM doubts") suspend fun allDoubts(): List<DoubtEntity>
    @Query("SELECT * FROM flash_cards") suspend fun allCards(): List<FlashCardEntity>
    @Query("SELECT * FROM flash_reviews") suspend fun allReviews(): List<FlashReviewEntity>
    @Query("SELECT * FROM voice_notes") suspend fun allVoice(): List<VoiceNoteEntity>
    @Query("SELECT * FROM answer_sets") suspend fun allSets(): List<AnswerSetEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun restoreReports(l: List<TestReportEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun restoreRows(l: List<TestReportRowEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun restoreWrongs(l: List<WrongItemEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun restoreDoubts(l: List<DoubtEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun restoreCards(l: List<FlashCardEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun restoreReviews(l: List<FlashReviewEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun restoreVoice(l: List<VoiceNoteEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun restoreSets(l: List<AnswerSetEntity>)
    @Query("DELETE FROM test_report_rows") suspend fun clearRows()
    @Query("DELETE FROM test_reports") suspend fun clearReports()
    @Query("DELETE FROM wrong_items") suspend fun clearWrongs()
    @Query("DELETE FROM doubts") suspend fun clearDoubts()
    @Query("DELETE FROM flash_reviews") suspend fun clearReviews()
    @Query("DELETE FROM flash_cards") suspend fun clearCards()
    @Query("DELETE FROM voice_notes") suspend fun clearVoice()
    @Query("DELETE FROM answer_sets") suspend fun clearSets()
}

/* v14 backup mapping (entity ⇄ [V14Backup] row) */
internal object V14BackupMap {
    suspend fun export(d: V14Dao) = V14Backup(
        reports = d.allReports().map { V14Backup.Report(it.id, it.epochDay, it.title, it.kind, it.createdAt, it.note) },
        reportRows = d.allRows().map { V14Backup.ReportRow(it.id, it.reportId, it.subject, it.correct, it.wrong, it.blank) },
        wrongs = d.allWrongs().map { V14Backup.Wrong(it.id, it.createdAt, it.subject, it.lesson, it.text, it.photoPath, it.reason, it.baseDay, it.stage, it.nextDue, it.mastered, it.lastReviewDay, it.reportId) },
        doubts = d.allDoubts().map { V14Backup.Doubt(it.id, it.createdAt, it.text, it.photoPath, it.subject, it.lessonId, it.lessonTitle, it.blockId, it.resolved, it.resolvedAt, it.answer) },
        cards = d.allCards().map { V14Backup.Card(it.id, it.subject, it.front, it.back, it.createdAt, it.state, it.step, it.stability, it.difficulty, it.due, it.lastReview, it.reps, it.lapses) },
        reviews = d.allReviews().map { V14Backup.Review(it.id, it.cardId, it.time, it.rating, it.stateBefore) },
        voice = d.allVoice().map { V14Backup.Voice(it.id, it.createdAt, it.path, it.durationMs, it.subject, it.title, it.blockId) },
        sets = d.allSets().map { V14Backup.AnswerSet(it.id, it.createdAt, it.subject, it.count, it.secPerQ, it.answers, it.keyText, it.timesText, it.usedSec, it.reportId) })

    /** replaces the v14 tables (call inside the restore transaction); [blockMap] = old → new block ids, [filesDir] for the media paths */
    suspend fun restore(d: V14Dao, b: V14Backup, blockMap: Map<Long, Long>, filesDir: String) {
        d.clearRows(); d.clearReports(); d.clearWrongs(); d.clearDoubts(); d.clearReviews(); d.clearCards(); d.clearVoice(); d.clearSets()
        d.restoreReports(b.reports.map { TestReportEntity(it.id, it.epochDay, it.title, it.kind, it.createdAt, it.note) })
        d.restoreRows(b.reportRows.map { TestReportRowEntity(it.id, it.reportId, it.subject, it.correct, it.wrong, it.blank) })
        d.restoreWrongs(b.wrongs.map { WrongItemEntity(it.id, it.createdAt, it.subject, it.lesson, it.text, V14Backup.relocate(it.photoPath, filesDir), it.reason, it.baseDay, it.stage, it.nextDue, it.mastered, it.lastReviewDay, it.reportId) })
        d.restoreDoubts(b.doubts.map { DoubtEntity(it.id, it.createdAt, it.text, V14Backup.relocate(it.photoPath, filesDir), it.subject, it.lessonId, it.lessonTitle, BackupCodec.remap(it.blockId, blockMap), it.resolved, it.resolvedAt, it.answer) })
        d.restoreCards(b.cards.map { FlashCardEntity(it.id, it.subject, it.front, it.back, it.createdAt, it.state, it.step, it.stability, it.difficulty, it.due, it.lastReview, it.reps, it.lapses) })
        d.restoreReviews(b.reviews.map { FlashReviewEntity(it.id, it.cardId, it.time, it.rating, it.stateBefore) })
        d.restoreVoice(b.voice.map { VoiceNoteEntity(it.id, it.createdAt, V14Backup.relocate(it.path, filesDir) ?: it.path, it.durationMs, it.subject, it.title, BackupCodec.remap(it.blockId, blockMap)) })
        d.restoreSets(b.sets.map { AnswerSetEntity(it.id, it.createdAt, it.subject, it.count, it.secPerQ, it.answers, it.keyText, it.timesText, it.usedSec, it.reportId) })
    }
}
