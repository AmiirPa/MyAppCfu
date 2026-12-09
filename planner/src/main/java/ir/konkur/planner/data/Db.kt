package ir.konkur.planner.data

import androidx.room.withTransaction
import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

object BlockStatus {
    const val PENDING = "PENDING"
    const val DONE = "DONE"
    const val PARTIAL = "PARTIAL"
    const val MISSED = "MISSED"
}

/** what the student logged about the reading part */
object ReadStatus { const val FULL = "FULL"; const val PARTIAL = "PARTIAL"; const val NONE = "NONE" }
/** what the student logged about the test part */
object TestStatus { const val DONE = "DONE"; const val NOT = "NOT" }

@Entity(tableName = "blocks", indices = [Index("epochDay")])
data class BlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val start: Int,
    val end: Int,
    val subjectId: String?,
    val title: String,
    /** JSON list of engine Portion */
    val portionsJson: String,
    val breakAfter: Int,
    val phaseId: String,
    val pass: Int,
    val status: String = BlockStatus.PENDING,
    /** share of the block that was credited to progress (0..100) */
    val donePct: Int = 0,
    val testsCorrect: Int? = null,
    val testsTotal: Int? = null,
    val note: String? = null,
    /* ---- v2 ---- */
    @ColumnInfo(defaultValue = "1") val notify: Boolean = true,
    /** epoch millis the student pressed «شروع» */
    val actualStart: Long? = null,
    /** epoch millis the block was finished / logged */
    val actualEnd: Long? = null,
    val readStatus: String? = null,
    val pagesRead: Int? = null,
    val testStatus: String? = null,
    val testsWrong: Int? = null,
    val testsBlank: Int? = null,
    val loggedAt: Long? = null,
    /** "quick" | "detailed" */
    val logMode: String? = null,
    /** JSON map itemId -> share (0..1) of that portion already credited to progress */
    val creditJson: String? = null,
    /** planner note shown under the block (e.g. «با زمان واقعی کنکور، ساعت ۸») */
    val planNote: String? = null,
    /** block contains «جبرانی» (compensation) work */
    @ColumnInfo(defaultValue = "0") val compensation: Boolean = false,
    /* ---- v3 ---- */
    /** the student re-ordered / resized this block by hand («دستی»); kept by re-planning of that day */
    @ColumnInfo(defaultValue = "0") val manual: Boolean = false,
    /** engine short texts (v3) for notifications / widgets */
    val shortTitle: String? = null,
    val shortDetail: String? = null,
    /* ---- v7 (db 5) ---- */
    /** JSON list of engine SubStep (کتاب درسی · درسنامه · تست · یادداشت) */
    val splitJson: String? = null,
    /** what to do in the break after this block */
    val breakTip: String? = null,
    /** light extra block (gap filler, morning Leitner): never counted as missed */
    @ColumnInfo(defaultValue = "0") val optional: Boolean = false
) {
    val minutes: Int get() = end - start
    val actualMinutes: Int?
        get() = if (actualStart != null && actualEnd != null && actualEnd > actualStart) ((actualEnd - actualStart) / 60_000L).toInt() else null
    val logged: Boolean get() = status != BlockStatus.PENDING
}

@Entity(tableName = "progress")
data class ProgressEntity(@PrimaryKey val itemId: String, val done: Double, val completedDay: Long?)

@Entity(tableName = "overrides")
data class OverrideEntity(
    @PrimaryKey val epochDay: Long, val deltaMinutes: Int, val cancelled: Boolean,
    /* ---- v3 ---- */
    val totalMinutes: Int? = null,
    /** JSON list of TimeRange (custom windows for this day) */
    val windowsJson: String? = null,
    val dayOff: Boolean? = null,
    /** check-in «مدرسه می‌روی؟» answer */
    val school: Boolean? = null,
    /** re-lay this day from this minute (از الان / شروع از ساعت…) */
    val startMinute: Int? = null
)

@Entity(tableName = "blocked_notifications")
data class BlockedNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val time: Long, val pkg: String, val appName: String, val title: String?, val text: String?,
    @ColumnInfo(defaultValue = "0") val seen: Boolean = false
)

@Entity(tableName = "blocked_calls")
data class BlockedCallEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val time: Long, val number: String)

/** cached phone usage per day (UsageStats keeps only a few days of events) */
@Entity(tableName = "usage_days")
data class UsageDayEntity(
    @PrimaryKey val epochDay: Long,
    val screenMinutes: Int,
    val studyScreenMinutes: Int,
    val pickups: Int,
    val updatedAt: Long
)

@Dao
interface BlockDao {
    @Query("SELECT * FROM blocks WHERE epochDay = :day ORDER BY start")
    fun observeDay(day: Long): Flow<List<BlockEntity>>

    @Query("SELECT * FROM blocks WHERE epochDay BETWEEN :from AND :to ORDER BY epochDay, start")
    suspend fun range(from: Long, to: Long): List<BlockEntity>

    @Query("SELECT * FROM blocks WHERE epochDay BETWEEN :from AND :to ORDER BY epochDay, start")
    fun observeRange(from: Long, to: Long): Flow<List<BlockEntity>>

    @Query("SELECT * FROM blocks ORDER BY epochDay, start")
    suspend fun all(): List<BlockEntity>

    @Query("SELECT * FROM blocks ORDER BY epochDay, start")
    fun observeAll(): Flow<List<BlockEntity>>

    @Query("SELECT * FROM blocks WHERE id = :id")
    suspend fun byId(id: Long): BlockEntity?

    @Query("SELECT * FROM blocks WHERE id = :id")
    fun observeById(id: Long): Flow<BlockEntity?>

    @Query("SELECT MIN(epochDay) FROM blocks")
    fun observeFirstDay(): Flow<Long?>

    @Query("SELECT MAX(epochDay) FROM blocks")
    fun observeLastDay(): Flow<Long?>

    @Query("SELECT COUNT(*) FROM blocks")
    suspend fun count(): Int

    @Insert suspend fun insertAll(b: List<BlockEntity>)
    /** v9: returns the new row ids in order (restore remaps events.blockId with them) */
    @Insert suspend fun insertAllIds(b: List<BlockEntity>): List<Long>
    @Update suspend fun updateAll(b: List<BlockEntity>)
    @Update suspend fun update(b: BlockEntity)
    @Query("DELETE FROM blocks WHERE id IN (:ids)") suspend fun deleteIds(ids: List<Long>)
    @Query("DELETE FROM blocks") suspend fun clear()
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM progress") suspend fun all(): List<ProgressEntity>
    @Query("SELECT * FROM progress") fun observeAll(): Flow<List<ProgressEntity>>
    @Upsert suspend fun upsertAll(p: List<ProgressEntity>)
    @Query("DELETE FROM progress") suspend fun clear()
}

@Dao
interface OverrideDao {
    @Query("SELECT * FROM overrides") suspend fun all(): List<OverrideEntity>
    @Query("SELECT * FROM overrides WHERE epochDay = :day") suspend fun get(day: Long): OverrideEntity?
    @Upsert suspend fun upsert(o: OverrideEntity)
    @Query("DELETE FROM overrides") suspend fun clear()
    @Query("DELETE FROM overrides WHERE epochDay = :day") suspend fun delete(day: Long)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAll(o: List<OverrideEntity>)
}

@Dao
interface LogDao {
    @Insert suspend fun insertNotification(n: BlockedNotificationEntity)
    @Insert suspend fun insertCall(c: BlockedCallEntity)
    @Query("SELECT * FROM blocked_notifications ORDER BY time DESC LIMIT 1000") fun observeNotifications(): Flow<List<BlockedNotificationEntity>>
    @Query("SELECT COUNT(*) FROM blocked_notifications WHERE seen = 0") fun observeUnseen(): Flow<Int>
    @Query("UPDATE blocked_notifications SET seen = 1 WHERE seen = 0") suspend fun markAllSeen()
    @Query("DELETE FROM blocked_notifications WHERE id = :id") suspend fun deleteNotification(id: Long)
    @Query("SELECT * FROM blocked_calls ORDER BY time DESC LIMIT 200") fun observeCalls(): Flow<List<BlockedCallEntity>>
    @Query("SELECT * FROM blocked_notifications ORDER BY time DESC") suspend fun allNotifications(): List<BlockedNotificationEntity>
    @Query("SELECT * FROM blocked_calls ORDER BY time DESC") suspend fun allCalls(): List<BlockedCallEntity>
    @Insert suspend fun insertNotifications(n: List<BlockedNotificationEntity>)
    @Insert suspend fun insertCalls(c: List<BlockedCallEntity>)
    @Query("DELETE FROM blocked_notifications") suspend fun clearNotifications()
    /** v8b privacy: wipe titles / texts kept by older versions */
    @Query("UPDATE blocked_notifications SET title = NULL, text = NULL WHERE title IS NOT NULL OR text IS NOT NULL") suspend fun scrubNotificationText()
    @Query("DELETE FROM blocked_calls") suspend fun clearCalls()
}

@Dao
interface UsageDao {
    @Upsert suspend fun upsert(u: UsageDayEntity)
    @Query("SELECT * FROM usage_days WHERE epochDay BETWEEN :from AND :to ORDER BY epochDay") suspend fun range(from: Long, to: Long): List<UsageDayEntity>
    @Query("SELECT * FROM usage_days ORDER BY epochDay") suspend fun all(): List<UsageDayEntity>
    @Query("DELETE FROM usage_days") suspend fun clear()
}

/**
 * v4: one row per thing that happened (start, stop, pause, resume, extend, log, notification action, check-in, mood,
 * energy, widget action). [type] is a stable key (see [Ev]); [value] a number when there is one; [extra] small JSON.
 */
@Entity(tableName = "events", indices = [Index("epochDay"), Index("blockId"), Index("type")])
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val time: Long,
    val epochDay: Long,
    val blockId: Long? = null,
    val type: String,
    val value: Int? = null,
    /** "notif" | "widget" | "app" | "system" */
    val source: String = "app",
    val extra: String? = null
)

/** v4: one row per day: check-in answers, mood and energy (1..5), sleep, free note. */
@Entity(tableName = "day_logs")
data class DayLogEntity(
    @PrimaryKey val epochDay: Long,
    val mood: Int? = null,
    val energy: Int? = null,
    val sleepMinutes: Int? = null,
    val school: Boolean? = null,
    val note: String? = null,
    val checkinJson: String? = null,
    val updatedAt: Long = 0
)

object Ev {
    const val START = "start"; const val STOP = "stop"; const val PAUSE = "pause"; const val RESUME = "resume"; const val EXTEND = "extend"
    const val LOG = "log"; const val SNOOZE = "snooze"; const val CHECKIN = "checkin"; const val MOOD = "mood"; const val ENERGY = "energy"
    const val NOTIF_SHOWN = "notif_shown"; const val NOTIF_ACTION = "notif_action"; const val WIDGET_ACTION = "widget_action"; const val REPLAN = "replan"
}

@Dao
interface EventDao {
    @Insert suspend fun insert(e: EventEntity): Long
    @Insert suspend fun insertAll(e: List<EventEntity>)
    @Query("SELECT * FROM events WHERE epochDay BETWEEN :from AND :to ORDER BY time") suspend fun range(from: Long, to: Long): List<EventEntity>
    @Query("SELECT * FROM events WHERE blockId = :id ORDER BY time") suspend fun forBlock(id: Long): List<EventEntity>
    @Query("SELECT * FROM events ORDER BY time") suspend fun all(): List<EventEntity>
    @Query("DELETE FROM events") suspend fun clear()
    @Upsert suspend fun upsertDay(d: DayLogEntity)
    @Query("SELECT * FROM day_logs WHERE epochDay = :day") suspend fun day(day: Long): DayLogEntity?
    @Query("SELECT * FROM day_logs WHERE epochDay BETWEEN :from AND :to ORDER BY epochDay") suspend fun days(from: Long, to: Long): List<DayLogEntity>
    @Query("SELECT * FROM day_logs ORDER BY epochDay") suspend fun allDays(): List<DayLogEntity>
    @Query("DELETE FROM day_logs") suspend fun clearDays()
}

/** v7: every automatic change (balance, reflow, missed, avoidance …) — shown once, undoable, listed in the report */
@Entity(tableName = "auto_changes", indices = [Index("epochDay")])
data class AutoChangeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val time: Long,
    val epochDay: Long,
    val key: String,
    val line: String,
    /** JSON of the blocks before the change (undo) */
    val undoJson: String? = null,
    @ColumnInfo(defaultValue = "0") val shown: Boolean = false,
    @ColumnInfo(defaultValue = "0") val undone: Boolean = false
)

@Dao
interface AutoChangeDao {
    @Insert suspend fun insert(c: AutoChangeEntity): Long
    @Insert suspend fun insertAll(c: List<AutoChangeEntity>)
    @Query("SELECT * FROM auto_changes ORDER BY time") suspend fun all(): List<AutoChangeEntity>
    @Query("SELECT * FROM auto_changes WHERE epochDay BETWEEN :a AND :b ORDER BY time") suspend fun range(a: Long, b: Long): List<AutoChangeEntity>
    @Query("SELECT * FROM auto_changes WHERE shown = 0 AND undone = 0 ORDER BY time DESC LIMIT 1") suspend fun nextUnshown(): AutoChangeEntity?
    @Query("UPDATE auto_changes SET shown = 1 WHERE id = :id") suspend fun markShown(id: Long)
    @Query("UPDATE auto_changes SET undone = 1 WHERE id = :id") suspend fun markUndone(id: Long)
    @Query("DELETE FROM auto_changes") suspend fun clear()
}

/**
 * v58.1 (db 7): a session's test result per topic (درست / غلط / نزده of one lesson, or of one test portion when it names no
 * lesson). Weak lessons from these rows join the weak-lesson share ([ir.konkur.engine.TopicScores]). Re-logging a session
 * replaces only that session's rows (the same as its one-line result); nothing else is ever deleted.
 */
@Entity(tableName = "topic_results", indices = [Index("blockId"), Index("epochDay")])
data class TopicResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val blockId: Long,
    val epochDay: Long,
    val topicKey: String,
    /** «bookId:n» when the topic is one textbook lesson, else null */
    val weakKey: String?,
    val title: String,
    val correct: Int,
    val wrong: Int,
    val blank: Int,
    val loggedAt: Long
)

@Dao
interface TopicResultDao {
    @Query("SELECT * FROM topic_results WHERE blockId = :blockId ORDER BY id") suspend fun forBlock(blockId: Long): List<TopicResultEntity>
    @Query("SELECT * FROM topic_results WHERE epochDay >= :fromDay ORDER BY epochDay") suspend fun since(fromDay: Long): List<TopicResultEntity>
    @Query("DELETE FROM topic_results WHERE blockId = :blockId") suspend fun deleteForBlock(blockId: Long)
    @Insert suspend fun insertAll(rows: List<TopicResultEntity>)
    /** backup / restore (v58.1) */
    @Query("SELECT * FROM topic_results ORDER BY id") suspend fun all(): List<TopicResultEntity>
    @Query("DELETE FROM topic_results") suspend fun clear()
}

@Database(
    entities = [BlockEntity::class, ProgressEntity::class, OverrideEntity::class, BlockedNotificationEntity::class,
        BlockedCallEntity::class, UsageDayEntity::class, EventEntity::class, DayLogEntity::class, AutoChangeEntity::class,
        /* v14 (db 6) */ TestReportEntity::class, TestReportRowEntity::class, WrongItemEntity::class, DoubtEntity::class, FlashCardEntity::class,
        FlashReviewEntity::class, VoiceNoteEntity::class, AnswerSetEntity::class,
        /* v58.1 (db 7) */ TopicResultEntity::class],
    version = 7, exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun blocks(): BlockDao
    abstract fun progress(): ProgressDao
    abstract fun overrides(): OverrideDao
    abstract fun logs(): LogDao
    abstract fun usage(): UsageDao
    abstract fun events(): EventDao
    abstract fun autoChanges(): AutoChangeDao
    /** v14: report cards, wrong answers, doubts, flash cards, voice notes, timed sets */
    abstract fun v14(): V14Dao
    /** v58.1: test results per topic */
    abstract fun topicResults(): TopicResultDao

    companion object {
        /** v1 -> v2: keeps every v1 block, progress, override and log row. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE blocks ADD COLUMN notify INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE blocks ADD COLUMN actualStart INTEGER")
                db.execSQL("ALTER TABLE blocks ADD COLUMN actualEnd INTEGER")
                db.execSQL("ALTER TABLE blocks ADD COLUMN readStatus TEXT")
                db.execSQL("ALTER TABLE blocks ADD COLUMN pagesRead INTEGER")
                db.execSQL("ALTER TABLE blocks ADD COLUMN testStatus TEXT")
                db.execSQL("ALTER TABLE blocks ADD COLUMN testsWrong INTEGER")
                db.execSQL("ALTER TABLE blocks ADD COLUMN testsBlank INTEGER")
                db.execSQL("ALTER TABLE blocks ADD COLUMN loggedAt INTEGER")
                db.execSQL("ALTER TABLE blocks ADD COLUMN logMode TEXT")
                db.execSQL("ALTER TABLE blocks ADD COLUMN creditJson TEXT")
                db.execSQL("ALTER TABLE blocks ADD COLUMN planNote TEXT")
                db.execSQL("ALTER TABLE blocks ADD COLUMN compensation INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE blocked_notifications ADD COLUMN seen INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE blocked_notifications SET seen = 1")
                db.execSQL("CREATE TABLE IF NOT EXISTS `usage_days` (`epochDay` INTEGER NOT NULL, `screenMinutes` INTEGER NOT NULL, `studyScreenMinutes` INTEGER NOT NULL, `pickups` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`epochDay`))")
                // v1 marks: derive read status so the calendar/stats show history
                db.execSQL("UPDATE blocks SET readStatus = 'FULL' WHERE status = 'DONE'")
                db.execSQL("UPDATE blocks SET readStatus = 'PARTIAL' WHERE status = 'PARTIAL'")
                db.execSQL("UPDATE blocks SET readStatus = 'NONE' WHERE status = 'MISSED'")
            }
        }

        /** v2 -> v3: additive only; every v2 row is kept. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE blocks ADD COLUMN manual INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE blocks ADD COLUMN shortTitle TEXT")
                db.execSQL("ALTER TABLE blocks ADD COLUMN shortDetail TEXT")
                db.execSQL("ALTER TABLE overrides ADD COLUMN totalMinutes INTEGER")
                db.execSQL("ALTER TABLE overrides ADD COLUMN windowsJson TEXT")
                db.execSQL("ALTER TABLE overrides ADD COLUMN dayOff INTEGER")
                db.execSQL("ALTER TABLE overrides ADD COLUMN school INTEGER")
                db.execSQL("ALTER TABLE overrides ADD COLUMN startMinute INTEGER")
            }
        }

        /** v3 -> v4: additive only (two new tables + indices); every v3 row is kept. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `events` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `time` INTEGER NOT NULL, `epochDay` INTEGER NOT NULL, `blockId` INTEGER, `type` TEXT NOT NULL, `value` INTEGER, `source` TEXT NOT NULL, `extra` TEXT)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_events_epochDay` ON `events` (`epochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_events_blockId` ON `events` (`blockId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_events_type` ON `events` (`type`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `day_logs` (`epochDay` INTEGER NOT NULL, `mood` INTEGER, `energy` INTEGER, `sleepMinutes` INTEGER, `school` INTEGER, `note` TEXT, `checkinJson` TEXT, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`epochDay`))")
                // history: derive start / log events from existing blocks so reports have the past too
                db.execSQL("INSERT INTO events (time, epochDay, blockId, type, value, source, extra) SELECT actualStart, epochDay, id, 'start', NULL, 'system', 'migrated' FROM blocks WHERE actualStart IS NOT NULL")
                db.execSQL("INSERT INTO events (time, epochDay, blockId, type, value, source, extra) SELECT loggedAt, epochDay, id, 'log', donePct, 'system', 'migrated' FROM blocks WHERE loggedAt IS NOT NULL")
            }
        }

        /** v4 -> v5 (app v7): additive only — three block columns and the auto_changes table; every v4 row is kept */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE blocks ADD COLUMN splitJson TEXT")
                db.execSQL("ALTER TABLE blocks ADD COLUMN breakTip TEXT")
                db.execSQL("ALTER TABLE blocks ADD COLUMN optional INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE TABLE IF NOT EXISTS `auto_changes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `time` INTEGER NOT NULL, `epochDay` INTEGER NOT NULL, `key` TEXT NOT NULL, `line` TEXT NOT NULL, `undoJson` TEXT, `shown` INTEGER NOT NULL DEFAULT 0, `undone` INTEGER NOT NULL DEFAULT 0)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_auto_changes_epochDay` ON `auto_changes` (`epochDay`)")
            }
        }

        /** v5 -> v6 (app v14): additive only — eight new tables ([V14Schema]); no v5 table or row is touched */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) { V14Schema.MIGRATION_5_6.forEach { db.execSQL(it) } }
        }

        /** v6 -> v7 (app v58.1): additive only — the topic_results table; no v6 table or row is touched */
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `topic_results` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `blockId` INTEGER NOT NULL, `epochDay` INTEGER NOT NULL, `topicKey` TEXT NOT NULL, `weakKey` TEXT, `title` TEXT NOT NULL, `correct` INTEGER NOT NULL, `wrong` INTEGER NOT NULL, `blank` INTEGER NOT NULL, `loggedAt` INTEGER NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_topic_results_blockId` ON `topic_results` (`blockId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_topic_results_epochDay` ON `topic_results` (`epochDay`)")
            }
        }

        /** integration (MyAppCfu): the planner keeps its OWN database file, never the host app's Room database */
        const val DB_NAME = "kp_konkur_planner.db"

        val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)

        /** no destructive fallback: a migration that cannot run fails loudly instead of wiping the student's data */
        fun build(ctx: Context): AppDatabase =
            Room.databaseBuilder(ctx, AppDatabase::class.java, DB_NAME)
                .addMigrations(*ALL_MIGRATIONS)
                .build()
    }
}

/**
 * v8b (audit data loss): the replan swap — delete the old future blocks and insert the new ones — in ONE Room transaction,
 * so a process killed in the middle leaves the old plan, never an empty one. [beforeInsert] is a test hook.
 */
suspend fun AppDatabase.swapBlocks(removeIds: List<Long>, insert: List<BlockEntity>, beforeInsert: suspend () -> Unit = {}) =
    withTransaction {
        removeIds.chunked(500).forEach { blocks().deleteIds(it) }
        beforeInsert()
        blocks().insertAll(insert)
    }
