package com.example.data.firebase

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import java.util.concurrent.TimeUnit

/**
 * Sends the outbox's queued cloud writes while no app screen is open: a lesson finished or a test logged from the planner's
 * notification, lock screen or widget is stored in [CloudWriteOutbox] and reaches Firestore through this job, so «دروس»
 * shows it on any device without the app having been opened first.
 *
 * The writes it sends are idempotent (absolute values for lessons and cards, a fixed document id for tests and new tasks),
 * so running this next to the screen's own flush can only write the same document twice, never create a duplicate. Task
 * toggles are left for the screen's flush.
 */
class CloudOutboxFlushWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val outbox = CloudWriteOutbox.get(applicationContext)
        val repo = runCatching { KonkoorCloudRepository(applicationContext) }.getOrNull() ?: return Result.success()
        val uid = repo.currentUserIdOrNull() ?: return Result.success()   // signed out: the writes wait for this account
        var retry = false
        for (op in outbox.pending(uid)) {
            if (repo.currentUserIdOrNull() != uid) return Result.success()
            // a toggle flips the stored value, so it is not safe to send from two places at once: the screen sends it
            if (op.kind == CloudWriteKind.TOGGLE_TASK) continue
            val res = try {
                execute(repo, op)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                kotlin.Result.failure<Any>(e)
            }
            if (res.isSuccess) {
                outbox.markSucceeded(op.id)
            } else {
                val dropped = outbox.markFailed(op.id)
                Log.w(TAG, "Cloud write ${op.kind} failed in background (dropped=$dropped)", res.exceptionOrNull())
                if (!dropped) { retry = true; break }
            }
        }
        return if (retry && runAttemptCount < 6) Result.retry() else Result.success()
    }

    private suspend fun execute(repo: KonkoorCloudRepository, op: PendingCloudWrite): kotlin.Result<Any> = when (op.kind) {
        CloudWriteKind.SAVE_LESSON -> repo.saveLessonProgress(
            lessonId = op.lessonId, subjectId = op.subjectId, isCompleted = op.isCompleted,
            isBookmarked = op.isBookmarked, userNote = op.userNote, masteryPercent = op.masteryPercent
        )
        CloudWriteKind.UPDATE_FLASHCARD -> repo.updateFlashcardBox(
            cardId = op.cardId, subjectId = op.subjectId, newBox = op.newBox, currentReviews = op.currentReviews
        )
        CloudWriteKind.CREATE_TASK -> repo.createStudyTask(
            title = op.title, subjectId = op.subjectId, stageTag = op.stageTag,
            durationMinutes = op.durationMinutes, taskId = op.docId
        )
        CloudWriteKind.TOGGLE_TASK -> repo.toggleStudyTask(op.docId, op.isCompleted)
        CloudWriteKind.DELETE_TASK -> repo.deleteStudyTask(op.docId)
        CloudWriteKind.RECORD_EXAM -> repo.recordExamResult(
            subjectId = op.subjectId, subjectTitle = op.subjectTitle, correctCount = op.correctCount,
            totalCount = op.totalCount, resultId = op.docId
        )
    }

    companion object {
        private const val TAG = "CloudOutboxFlush"
        private const val UNIQUE = "konkoor_cloud_outbox_flush"

        /** Queues one flush that runs once the phone is online; a second call while one waits keeps the waiting one. */
        fun schedule(context: Context) {
            runCatching {
                val req = OneTimeWorkRequestBuilder<CloudOutboxFlushWorker>()
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .setBackoffCriteria(androidx.work.BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                    .build()
                WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(UNIQUE, ExistingWorkPolicy.KEEP, req)
            }.onFailure { Log.w(TAG, "could not schedule", it) }
        }
    }
}
