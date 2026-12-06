package com.example.data.firebase

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class CloudOutboxQueueTest {

    private fun lesson(uid: String, lessonId: String, done: Boolean) =
        PendingCloudWrite(kind = CloudWriteKind.SAVE_LESSON, uid = uid, lessonId = lessonId, isCompleted = done)

    @Test
    fun newerLessonWriteReplacesOlderOneForSameAccountOnly() {
        var q = CloudOutboxQueue.enqueue(emptyList(), lesson("a", "l1", false))
        q = CloudOutboxQueue.enqueue(q, lesson("b", "l1", false))
        q = CloudOutboxQueue.enqueue(q, lesson("a", "l1", true))
        assertEquals(2, q.size)
        assertEquals(listOf("b", "a"), q.map { it.uid })
        assertTrue(q.last().isCompleted)
    }

    @Test
    fun taskWritesAreNeverCoalesced() {
        val toggle = PendingCloudWrite(kind = CloudWriteKind.TOGGLE_TASK, uid = "a", docId = "t1")
        val q = CloudOutboxQueue.enqueue(CloudOutboxQueue.enqueue(emptyList(), toggle), toggle.copy(id = "x2"))
        assertEquals(2, q.size)
    }

    @Test
    fun failureCountsTriesAndDropsAfterMax() {
        var q = listOf(lesson("a", "l1", true))
        val id = q.single().id
        repeat(CloudOutboxQueue.MAX_ATTEMPTS - 1) { q = CloudOutboxQueue.afterFailure(q, id) }
        assertEquals(CloudOutboxQueue.MAX_ATTEMPTS - 1, q.single().attempts)
        q = CloudOutboxQueue.afterFailure(q, id)
        assertTrue(q.isEmpty())
    }

    @Test
    fun successRemovesOnlyThatWrite() {
        val a = lesson("a", "l1", true); val b = lesson("a", "l2", true)
        assertEquals(listOf(b), CloudOutboxQueue.afterSuccess(listOf(a, b), a.id))
    }

    @Test
    fun backoffGrowsAndIsCapped() {
        assertEquals(5_000L, CloudOutboxQueue.backoffMillis(0))
        assertEquals(10_000L, CloudOutboxQueue.backoffMillis(1))
        assertTrue(CloudOutboxQueue.backoffMillis(50) <= 600_000L)
    }

    @Test
    fun outboxSurvivesRestartAndKeepsStableDocIds() {
        val context: Context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("konkoor_cloud_outbox_v1", Context.MODE_PRIVATE).edit().clear().commit()
        val first = CloudWriteOutbox(context)
        val exam = PendingCloudWrite(
            kind = CloudWriteKind.RECORD_EXAM, uid = "alice", subjectId = "math", subjectTitle = "ریاضی",
            correctCount = 7, totalCount = 10, docId = PendingCloudWrite.newDocId("exam_")
        )
        first.enqueue(exam)
        assertFalse(first.markFailed(exam.id))

        val reloaded = CloudWriteOutbox(context)
        val pending = reloaded.pending("alice")
        assertEquals(1, pending.size)
        assertEquals(exam.docId, pending.single().docId)
        assertEquals(1, pending.single().attempts)
        assertTrue(reloaded.pending("bob").isEmpty())

        reloaded.markSucceeded(exam.id)
        assertEquals(0, CloudWriteOutbox(context).size.value)
    }
}
