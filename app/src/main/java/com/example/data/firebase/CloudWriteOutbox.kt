package com.example.data.firebase

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** The cloud writes the app makes; each one maps to one [KonkoorCloudRepository] call. */
enum class CloudWriteKind { SAVE_LESSON, UPDATE_FLASHCARD, CREATE_TASK, TOGGLE_TASK, DELETE_TASK, RECORD_EXAM }

/**
 * One cloud write waiting to reach Firestore. Every field needed to replay it is stored, and
 * documents that are created get their id here ([docId]), so a replay after a crash or a lost
 * acknowledgement rewrites the same document instead of creating a duplicate.
 */
data class PendingCloudWrite(
    val kind: CloudWriteKind,
    val id: String = UUID.randomUUID().toString(),
    /** Account the write belongs to; it is only ever replayed while that account is signed in. */
    val uid: String = "",
    val lessonId: String = "",
    val subjectId: String = "",
    val isCompleted: Boolean = false,
    val isBookmarked: Boolean = false,
    val userNote: String = "",
    val masteryPercent: Int = 0,
    val cardId: String = "",
    val newBox: Int = 1,
    val currentReviews: Int = 0,
    val docId: String = "",
    val title: String = "",
    val stageTag: String = "",
    val durationMinutes: Int = 30,
    val subjectTitle: String = "",
    val correctCount: Int = 0,
    val totalCount: Int = 0,
    val attempts: Int = 0
) {
    /** Writes with the same key overwrite one document with absolute values; only the newest matters. */
    val coalesceKey: String?
        get() = when (kind) {
            CloudWriteKind.SAVE_LESSON -> "lesson:$lessonId"
            CloudWriteKind.UPDATE_FLASHCARD -> "card:$cardId"
            else -> null
        }

    fun toJson(): JSONObject = JSONObject().apply {
        put("kind", kind.name); put("id", id); put("uid", uid)
        put("lessonId", lessonId); put("subjectId", subjectId)
        put("isCompleted", isCompleted); put("isBookmarked", isBookmarked)
        put("userNote", userNote); put("masteryPercent", masteryPercent)
        put("cardId", cardId); put("newBox", newBox); put("currentReviews", currentReviews)
        put("docId", docId); put("title", title); put("stageTag", stageTag)
        put("durationMinutes", durationMinutes); put("subjectTitle", subjectTitle)
        put("correctCount", correctCount); put("totalCount", totalCount); put("attempts", attempts)
    }

    companion object {
        fun fromJson(o: JSONObject): PendingCloudWrite? {
            val kind = runCatching { CloudWriteKind.valueOf(o.optString("kind")) }.getOrNull() ?: return null
            return PendingCloudWrite(
                kind = kind,
                id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                uid = o.optString("uid"),
                lessonId = o.optString("lessonId"),
                subjectId = o.optString("subjectId"),
                isCompleted = o.optBoolean("isCompleted", false),
                isBookmarked = o.optBoolean("isBookmarked", false),
                userNote = o.optString("userNote"),
                masteryPercent = o.optInt("masteryPercent", 0),
                cardId = o.optString("cardId"),
                newBox = o.optInt("newBox", 1),
                currentReviews = o.optInt("currentReviews", 0),
                docId = o.optString("docId"),
                title = o.optString("title"),
                stageTag = o.optString("stageTag"),
                durationMinutes = o.optInt("durationMinutes", 30),
                subjectTitle = o.optString("subjectTitle"),
                correctCount = o.optInt("correctCount", 0),
                totalCount = o.optInt("totalCount", 0),
                attempts = o.optInt("attempts", 0)
            )
        }

        fun newDocId(prefix: String): String =
            prefix + UUID.randomUUID().toString().replace("-", "").take(16)
    }
}

/** Pure queue rules (no Android), unit-tested in CloudOutboxQueueTest. */
object CloudOutboxQueue {
    /** After this many failed tries a write is dropped (e.g. permission denied forever), so one bad write can't block the rest. */
    const val MAX_ATTEMPTS = 8
    /** Hard cap on stored writes; the oldest are dropped first. */
    const val MAX_QUEUE = 500

    fun enqueue(queue: List<PendingCloudWrite>, op: PendingCloudWrite): List<PendingCloudWrite> {
        val key = op.coalesceKey
        val kept = if (key == null) queue else queue.filterNot { it.uid == op.uid && it.coalesceKey == key }
        return (kept + op).takeLast(MAX_QUEUE)
    }

    fun afterSuccess(queue: List<PendingCloudWrite>, opId: String): List<PendingCloudWrite> =
        queue.filterNot { it.id == opId }

    /** Counts a failed try; the write is removed once it has failed [MAX_ATTEMPTS] times. */
    fun afterFailure(queue: List<PendingCloudWrite>, opId: String): List<PendingCloudWrite> =
        queue.mapNotNull { op ->
            when {
                op.id != opId -> op
                op.attempts + 1 >= MAX_ATTEMPTS -> null
                else -> op.copy(attempts = op.attempts + 1)
            }
        }

    /** 5 s, 10 s, 20 s … capped at 10 minutes. */
    fun backoffMillis(attempts: Int): Long =
        (5_000L shl attempts.coerceIn(0, 7)).coerceAtMost(600_000L)
}

/**
 * Local outbox for cloud writes: every write is stored first, then sent; it leaves the outbox
 * only when Firestore reports success. Writes that fail (offline, timeout, transient error)
 * stay queued and are retried with backoff and on the next sign-in / app start.
 */
class CloudWriteOutbox(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private var queue: List<PendingCloudWrite> = load()
    private val _size = MutableStateFlow(queue.size)
    val size: StateFlow<Int> = _size.asStateFlow()

    @Synchronized
    fun enqueue(op: PendingCloudWrite) = update(CloudOutboxQueue.enqueue(queue, op))

    @Synchronized
    fun pending(uid: String): List<PendingCloudWrite> = queue.filter { it.uid == uid }

    @Synchronized
    fun markSucceeded(opId: String) = update(CloudOutboxQueue.afterSuccess(queue, opId))

    /** Returns true when the write was dropped after its last allowed try. */
    @Synchronized
    fun markFailed(opId: String): Boolean {
        val next = CloudOutboxQueue.afterFailure(queue, opId)
        val dropped = next.none { it.id == opId } && queue.any { it.id == opId }
        update(next)
        return dropped
    }

    @Synchronized
    fun attemptsOf(opId: String): Int = queue.firstOrNull { it.id == opId }?.attempts ?: 0

    private fun update(next: List<PendingCloudWrite>) {
        queue = next
        _size.value = next.size
        val arr = JSONArray()
        next.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(KEY_QUEUE, arr.toString()).apply()
    }

    private fun load(): List<PendingCloudWrite> {
        val raw = prefs.getString(KEY_QUEUE, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { PendingCloudWrite.fromJson(arr.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val PREFS_NAME = "konkoor_cloud_outbox_v1"
        private const val KEY_QUEUE = "queue_json"

        @Volatile private var shared: CloudWriteOutbox? = null

        /**
         * The one outbox of the process. The queue lives in memory and is written back whole on every change, so two
         * instances would overwrite each other's writes; the app's screen, the planner bridge (notification / lock screen /
         * widget with the app closed) and [CloudOutboxFlushWorker] all use this one.
         */
        fun get(context: Context): CloudWriteOutbox =
            shared ?: synchronized(this) { shared ?: CloudWriteOutbox(context.applicationContext).also { shared = it } }
    }
}
