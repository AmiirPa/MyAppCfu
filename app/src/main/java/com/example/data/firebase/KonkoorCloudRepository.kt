package com.example.data.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

/** A cursor-paginated slice returned by one-shot Firestore page fetches. */
data class CloudPage<T>(
    val items: List<T>,
    val lastCursor: DocumentSnapshot?,
    val hasMore: Boolean
)

/** Payload item for [KonkoorCloudRepository.batchSaveLessonProgress]. */
data class LessonProgressWrite(
    val lessonId: String,
    val subjectId: String,
    val isCompleted: Boolean,
    val isBookmarked: Boolean,
    val userNote: String,
    val masteryPercent: Int,
    val knownExists: Boolean? = null
)

class KonkoorCloudRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    /** The signed-in uid right now (the outbox checks it before replaying a write for an account). */
    fun currentUserIdOrNull(): String? = auth.currentUser?.uid

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { SAFE_ID_REGEX.matches(it) }
            ?: throw IllegalStateException("کاربر باید ابتدا با حساب گوگل وارد شود.")
    }

    private fun requireValidDocId(id: String, maxLen: Int, label: String): String {
        require(id.length in 1..maxLen && SAFE_ID_REGEX.matches(id)) {
            "شناسهٔ $label نامعتبر است."
        }
        return id
    }

    private fun requireBoundedText(value: String, maxLen: Int, label: String): String {
        val trimmed = value.trim()
        require(trimmed.isNotEmpty()) { "$label نمی‌تواند خالی باشد." }
        return trimmed.take(maxLen)
    }

    /**
     * Checks local persistence/memory cache first (0 billed server reads) before falling back
     * to a single server get when document existence isn't already known.
     */
    private suspend fun isExistingDoc(docRef: DocumentReference, knownExists: Boolean?): Boolean {
        if (knownExists == true) return true
        val cached = runCatching { docRef.get(Source.CACHE).await() }.getOrNull()
        if (cached != null && cached.exists()) return true
        if (knownExists == false) return false
        return docRef.get().await().exists()
    }

    // -------------------------------------------------------------------------
    // 1. Lesson Progress (bounded live window + subject/bookmark + pagination)
    // -------------------------------------------------------------------------

    fun observeLessonProgress(
        userId: String,
        limit: Long = DEFAULT_LESSONS_PAGE_SIZE
    ): Flow<List<CloudLessonProgress>> = observeLessonProgressPage(userId, limit).map { it.items }

    fun observeLessonProgressPage(
        userId: String,
        limit: Long = DEFAULT_LESSONS_PAGE_SIZE
    ): Flow<CloudPage<CloudLessonProgress>> {
        if (userId.isBlank()) return emptyFlow()
        val path = "users/$userId/lesson_progress"
        val effectiveLimit = limit.coerceIn(1L, MAX_QUERY_LIMIT)
        return db.collection("users").document(userId).collection("lesson_progress")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(effectiveLimit)
            .snapshots()
            .map { snapshot ->
                val docs = snapshot.documents
                CloudPage(
                    items = snapshot.toObjects(
                        CloudLessonProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ),
                    lastCursor = docs.lastOrNull(),
                    hasMore = docs.size >= effectiveLimit.toInt()
                )
            }
            .catch { error ->
                if (error is CancellationException) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeLessonProgressBySubject(
        userId: String,
        subjectId: String,
        limit: Long = DEFAULT_LESSONS_PAGE_SIZE
    ): Flow<List<CloudLessonProgress>> {
        if (userId.isBlank() || subjectId.isBlank()) return emptyFlow()
        val path = "users/$userId/lesson_progress"
        return db.collection("users").document(userId).collection("lesson_progress")
            .whereEqualTo("subjectId", subjectId)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(limit.coerceIn(1L, MAX_QUERY_LIMIT))
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CloudLessonProgress::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                if (error is CancellationException) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeBookmarkedLessons(
        userId: String,
        limit: Long = DEFAULT_LESSONS_PAGE_SIZE
    ): Flow<List<CloudLessonProgress>> {
        if (userId.isBlank()) return emptyFlow()
        val path = "users/$userId/lesson_progress"
        return db.collection("users").document(userId).collection("lesson_progress")
            .whereEqualTo("isBookmarked", true)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(limit.coerceIn(1L, MAX_QUERY_LIMIT))
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CloudLessonProgress::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                if (error is CancellationException) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    suspend fun fetchLessonProgressPage(
        userId: String,
        cursor: DocumentSnapshot? = null,
        pageSize: Long = DEFAULT_LESSONS_PAGE_SIZE
    ): Result<CloudPage<CloudLessonProgress>> {
        val path = "users/$userId/lesson_progress"
        return try {
            val safeUid = requireValidDocId(userId, MAX_UID_LEN, "userId")
            val effectiveSize = pageSize.coerceIn(1L, MAX_QUERY_LIMIT)
            var query: Query = db.collection("users").document(safeUid).collection("lesson_progress")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(effectiveSize)
            if (cursor != null) {
                query = query.startAfter(cursor)
            }
            val snap = query.get().await()
            val items = snap.toObjects(
                CloudLessonProgress::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            val docs = snap.documents
            Result.success(
                CloudPage(
                    items = items,
                    lastCursor = docs.lastOrNull(),
                    hasMore = docs.size >= effectiveSize.toInt()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun saveLessonProgress(
        lessonId: String,
        subjectId: String,
        isCompleted: Boolean,
        isBookmarked: Boolean,
        userNote: String,
        masteryPercent: Int,
        knownExists: Boolean? = null
    ): Result<Unit> {
        var logPath = "users/unknown/lesson_progress/$lessonId"
        return try {
            val uid = requireUserId()
            val safeLessonId = requireValidDocId(lessonId, MAX_ITEM_ID_LEN, "lessonId")
            val safeSubjectId = requireBoundedText(subjectId, MAX_SUBJECT_ID_LEN, "subjectId")
            val docRef = db.collection("users").document(uid)
                .collection("lesson_progress").document(safeLessonId)
            logPath = docRef.path

            val updatePayload = mapOf(
                "isCompleted" to isCompleted,
                "isBookmarked" to isBookmarked,
                "userNote" to userNote.take(MAX_NOTE_LEN),
                "masteryPercent" to masteryPercent.coerceIn(0, 100),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val createPayload = mapOf(
                "userId" to uid,
                "lessonId" to safeLessonId,
                "subjectId" to safeSubjectId,
                "isCompleted" to isCompleted,
                "isBookmarked" to isBookmarked,
                "userNote" to userNote.take(MAX_NOTE_LEN),
                "masteryPercent" to masteryPercent.coerceIn(0, 100),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (isExistingDoc(docRef, knownExists)) {
                try {
                    docRef.update(updatePayload).await()
                } catch (notFound: FirebaseFirestoreException) {
                    if (notFound.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                        docRef.set(createPayload).await()
                    } else {
                        throw notFound
                    }
                }
            } else {
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, logPath)
            Result.failure(e)
        }
    }

    /** Batch-upserts multiple lesson progress entries in chunks using [FirebaseFirestore.batch]. */
    suspend fun batchSaveLessonProgress(entries: List<LessonProgressWrite>): Result<Int> {
        if (entries.isEmpty()) return Result.success(0)
        var logPath = "users/unknown/lesson_progress"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("lesson_progress")
            logPath = colRef.path
            var written = 0
            for (chunk in entries.chunked(MAX_BATCH_OPS)) {
                val batch = db.batch()
                for (entry in chunk) {
                    val safeLessonId = requireValidDocId(entry.lessonId, MAX_ITEM_ID_LEN, "lessonId")
                    val safeSubjectId = requireBoundedText(entry.subjectId, MAX_SUBJECT_ID_LEN, "subjectId")
                    val docRef = colRef.document(safeLessonId)
                    val exists = isExistingDoc(docRef, entry.knownExists)
                    if (exists) {
                        batch.update(
                            docRef,
                            mapOf(
                                "isCompleted" to entry.isCompleted,
                                "isBookmarked" to entry.isBookmarked,
                                "userNote" to entry.userNote.take(MAX_NOTE_LEN),
                                "masteryPercent" to entry.masteryPercent.coerceIn(0, 100),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else {
                        batch.set(
                            docRef,
                            mapOf(
                                "userId" to uid,
                                "lessonId" to safeLessonId,
                                "subjectId" to safeSubjectId,
                                "isCompleted" to entry.isCompleted,
                                "isBookmarked" to entry.isBookmarked,
                                "userNote" to entry.userNote.take(MAX_NOTE_LEN),
                                "masteryPercent" to entry.masteryPercent.coerceIn(0, 100),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    written++
                }
                batch.commit().await()
            }
            Result.success(written)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, logPath)
            Result.failure(e)
        }
    }

    // -------------------------------------------------------------------------
    // 2. Flashcards (bounded live window + per-subject Leitner query + pagination)
    // -------------------------------------------------------------------------

    fun observeFlashcardProgress(
        userId: String,
        limit: Long = DEFAULT_FLASHCARDS_PAGE_SIZE
    ): Flow<List<CloudFlashcardProgress>> = observeFlashcardProgressPage(userId, limit).map { it.items }

    fun observeFlashcardProgressPage(
        userId: String,
        limit: Long = DEFAULT_FLASHCARDS_PAGE_SIZE
    ): Flow<CloudPage<CloudFlashcardProgress>> {
        if (userId.isBlank()) return emptyFlow()
        val path = "users/$userId/flashcards"
        val effectiveLimit = limit.coerceIn(1L, MAX_QUERY_LIMIT)
        return db.collection("users").document(userId).collection("flashcards")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(effectiveLimit)
            .snapshots()
            .map { snapshot ->
                val docs = snapshot.documents
                CloudPage(
                    items = snapshot.toObjects(
                        CloudFlashcardProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ),
                    lastCursor = docs.lastOrNull(),
                    hasMore = docs.size >= effectiveLimit.toInt()
                )
            }
            .catch { error ->
                if (error is CancellationException) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeFlashcardsBySubject(
        userId: String,
        subjectId: String,
        limit: Long = DEFAULT_FLASHCARDS_PAGE_SIZE
    ): Flow<List<CloudFlashcardProgress>> {
        if (userId.isBlank() || subjectId.isBlank()) return emptyFlow()
        val path = "users/$userId/flashcards"
        return db.collection("users").document(userId).collection("flashcards")
            .whereEqualTo("subjectId", subjectId)
            .orderBy("leitnerBox", Query.Direction.ASCENDING)
            .limit(limit.coerceIn(1L, MAX_QUERY_LIMIT))
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CloudFlashcardProgress::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                if (error is CancellationException) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    suspend fun fetchFlashcardsPage(
        userId: String,
        cursor: DocumentSnapshot? = null,
        pageSize: Long = DEFAULT_FLASHCARDS_PAGE_SIZE
    ): Result<CloudPage<CloudFlashcardProgress>> {
        val path = "users/$userId/flashcards"
        return try {
            val safeUid = requireValidDocId(userId, MAX_UID_LEN, "userId")
            val effectiveSize = pageSize.coerceIn(1L, MAX_QUERY_LIMIT)
            var query: Query = db.collection("users").document(safeUid).collection("flashcards")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(effectiveSize)
            if (cursor != null) {
                query = query.startAfter(cursor)
            }
            val snap = query.get().await()
            val items = snap.toObjects(
                CloudFlashcardProgress::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            val docs = snap.documents
            Result.success(
                CloudPage(
                    items = items,
                    lastCursor = docs.lastOrNull(),
                    hasMore = docs.size >= effectiveSize.toInt()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun updateFlashcardBox(
        cardId: String,
        subjectId: String,
        newBox: Int,
        currentReviews: Int,
        knownExists: Boolean? = null
    ): Result<Unit> {
        var logPath = "users/unknown/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            val safeCardId = requireValidDocId(cardId, MAX_ITEM_ID_LEN, "cardId")
            val safeSubjectId = requireBoundedText(subjectId, MAX_SUBJECT_ID_LEN, "subjectId")
            val docRef = db.collection("users").document(uid)
                .collection("flashcards").document(safeCardId)
            logPath = docRef.path

            val safeBox = newBox.coerceIn(1, 5)
            val safeReviews = (currentReviews + 1).coerceIn(0, 10000)

            // Server-side increment: the caller's count can be stale (card outside the paged live
            // window, or a write still queued), and the rules reject a reviewCount that goes down.
            val updatePayload = mapOf(
                "leitnerBox" to safeBox,
                "reviewCount" to FieldValue.increment(1),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val createPayload = mapOf(
                "userId" to uid,
                "cardId" to safeCardId,
                "subjectId" to safeSubjectId,
                "leitnerBox" to safeBox,
                "reviewCount" to safeReviews,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (isExistingDoc(docRef, knownExists)) {
                try {
                    docRef.update(updatePayload).await()
                } catch (notFound: FirebaseFirestoreException) {
                    if (notFound.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                        docRef.set(createPayload).await()
                    } else {
                        throw notFound
                    }
                }
            } else {
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, logPath)
            Result.failure(e)
        }
    }

    // -------------------------------------------------------------------------
    // 3. Study Tasks (server-ordered, bounded, cursor-paginated & batch ops)
    // -------------------------------------------------------------------------

    fun observeStudyTasks(
        userId: String,
        limit: Long = DEFAULT_TASKS_PAGE_SIZE
    ): Flow<List<CloudStudyTask>> = observeStudyTasksPage(userId, limit).map { it.items }

    fun observeStudyTasksPage(
        userId: String,
        limit: Long = DEFAULT_TASKS_PAGE_SIZE
    ): Flow<CloudPage<CloudStudyTask>> {
        if (userId.isBlank()) return emptyFlow()
        val path = "users/$userId/study_tasks"
        val effectiveLimit = limit.coerceIn(1L, MAX_QUERY_LIMIT)
        return db.collection("users").document(userId).collection("study_tasks")
            .orderBy("isCompleted", Query.Direction.ASCENDING)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(effectiveLimit)
            .snapshots()
            .map { snapshot ->
                val docs = snapshot.documents
                CloudPage(
                    items = snapshot.toObjects(
                        CloudStudyTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ),
                    lastCursor = docs.lastOrNull(),
                    hasMore = docs.size >= effectiveLimit.toInt()
                )
            }
            .catch { error ->
                if (error is CancellationException) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeActiveStudyTasks(
        userId: String,
        limit: Long = DEFAULT_TASKS_PAGE_SIZE
    ): Flow<List<CloudStudyTask>> {
        if (userId.isBlank()) return emptyFlow()
        val path = "users/$userId/study_tasks"
        return db.collection("users").document(userId).collection("study_tasks")
            .whereEqualTo("isCompleted", false)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit.coerceIn(1L, MAX_QUERY_LIMIT))
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CloudStudyTask::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                if (error is CancellationException) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    suspend fun fetchStudyTasksPage(
        userId: String,
        cursor: DocumentSnapshot? = null,
        pageSize: Long = DEFAULT_TASKS_PAGE_SIZE
    ): Result<CloudPage<CloudStudyTask>> {
        val path = "users/$userId/study_tasks"
        return try {
            val safeUid = requireValidDocId(userId, MAX_UID_LEN, "userId")
            val effectiveSize = pageSize.coerceIn(1L, MAX_QUERY_LIMIT)
            var query: Query = db.collection("users").document(safeUid).collection("study_tasks")
                .orderBy("isCompleted", Query.Direction.ASCENDING)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(effectiveSize)
            if (cursor != null) {
                query = query.startAfter(cursor)
            }
            val snap = query.get().await()
            val items = snap.toObjects(
                CloudStudyTask::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            val docs = snap.documents
            Result.success(
                CloudPage(
                    items = items,
                    lastCursor = docs.lastOrNull(),
                    hasMore = docs.size >= effectiveSize.toInt()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun createStudyTask(
        title: String,
        subjectId: String,
        stageTag: String,
        durationMinutes: Int,
        /** Stable id from the outbox so a retried write updates the same document (no duplicates). */
        taskId: String = "task_${UUID.randomUUID().toString().replace("-", "").take(16)}"
    ): Result<String> {
        var logPath = "users/unknown/study_tasks/$taskId"
        return try {
            val uid = requireUserId()
            val safeTaskId = requireValidDocId(taskId, MAX_UID_LEN, "taskId")
            val safeTitle = requireBoundedText(title, MAX_TITLE_LEN, "title")
            val safeSubjectId = requireBoundedText(subjectId, MAX_SUBJECT_ID_LEN, "subjectId")
            val safeStageTag = requireBoundedText(stageTag, MAX_STAGE_TAG_LEN, "stageTag")
            val docRef = db.collection("users").document(uid)
                .collection("study_tasks").document(safeTaskId)
            logPath = docRef.path

            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "subjectId" to safeSubjectId,
                    "stageTag" to safeStageTag,
                    "durationMinutes" to durationMinutes.coerceIn(1, 600),
                    "isCompleted" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(safeTaskId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, logPath)
            Result.failure(e)
        }
    }

    suspend fun getStudyTaskById(ownerUid: String, taskId: String): Result<CloudStudyTask?> {
        var logPath = "users/$ownerUid/study_tasks/$taskId"
        return try {
            val safeOwner = requireValidDocId(ownerUid, MAX_UID_LEN, "ownerUid")
            val safeTaskId = requireValidDocId(taskId, MAX_UID_LEN, "taskId")
            val docRef = db.collection("users").document(safeOwner)
                .collection("study_tasks").document(safeTaskId)
            logPath = docRef.path
            val snapshot = docRef.get().await()
            Result.success(
                snapshot.toObject(
                    CloudStudyTask::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, logPath)
            Result.failure(e)
        }
    }

    suspend fun toggleStudyTask(taskId: String, currentCompleted: Boolean): Result<Unit> {
        var logPath = "users/unknown/study_tasks/$taskId"
        return try {
            val uid = requireUserId()
            val safeTaskId = requireValidDocId(taskId, MAX_UID_LEN, "taskId")
            val docRef = db.collection("users").document(uid)
                .collection("study_tasks").document(safeTaskId)
            logPath = docRef.path
            docRef.update(
                mapOf(
                    "isCompleted" to !currentCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, logPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyTask(taskId: String): Result<Unit> {
        var logPath = "users/unknown/study_tasks/$taskId"
        return try {
            val uid = requireUserId()
            val safeTaskId = requireValidDocId(taskId, MAX_UID_LEN, "taskId")
            val docRef = db.collection("users").document(uid)
                .collection("study_tasks").document(safeTaskId)
            logPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, logPath)
            Result.failure(e)
        }
    }

    /** Deletes a list of study tasks in atomic WriteBatch chunks (max 450 ops per batch). */
    suspend fun batchDeleteStudyTasks(taskIds: List<String>): Result<Int> {
        if (taskIds.isEmpty()) return Result.success(0)
        var logPath = "users/unknown/study_tasks"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("study_tasks")
            logPath = colRef.path
            var deleted = 0
            for (chunk in taskIds.distinct().chunked(MAX_BATCH_OPS)) {
                val batch = db.batch()
                for (taskId in chunk) {
                    val safeTaskId = requireValidDocId(taskId, MAX_UID_LEN, "taskId")
                    batch.delete(colRef.document(safeTaskId))
                    deleted++
                }
                batch.commit().await()
            }
            Result.success(deleted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, logPath)
            Result.failure(e)
        }
    }

    // -------------------------------------------------------------------------
    // 4. Exam Results (server-ordered, bounded, subject filter & pagination)
    // -------------------------------------------------------------------------

    fun observeExamResults(
        userId: String,
        limit: Long = DEFAULT_EXAMS_PAGE_SIZE
    ): Flow<List<CloudExamResult>> = observeExamResultsPage(userId, limit).map { it.items }

    fun observeExamResultsPage(
        userId: String,
        limit: Long = DEFAULT_EXAMS_PAGE_SIZE
    ): Flow<CloudPage<CloudExamResult>> {
        if (userId.isBlank()) return emptyFlow()
        val path = "users/$userId/exam_results"
        val effectiveLimit = limit.coerceIn(1L, MAX_QUERY_LIMIT)
        return db.collection("users").document(userId).collection("exam_results")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(effectiveLimit)
            .snapshots()
            .map { snapshot ->
                val docs = snapshot.documents
                CloudPage(
                    items = snapshot.toObjects(
                        CloudExamResult::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ),
                    lastCursor = docs.lastOrNull(),
                    hasMore = docs.size >= effectiveLimit.toInt()
                )
            }
            .catch { error ->
                if (error is CancellationException) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeExamResultsBySubject(
        userId: String,
        subjectId: String,
        limit: Long = DEFAULT_EXAMS_PAGE_SIZE
    ): Flow<List<CloudExamResult>> {
        if (userId.isBlank() || subjectId.isBlank()) return emptyFlow()
        val path = "users/$userId/exam_results"
        return db.collection("users").document(userId).collection("exam_results")
            .whereEqualTo("subjectId", subjectId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit.coerceIn(1L, MAX_QUERY_LIMIT))
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CloudExamResult::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                if (error is CancellationException) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    suspend fun fetchExamResultsPage(
        userId: String,
        cursor: DocumentSnapshot? = null,
        pageSize: Long = DEFAULT_EXAMS_PAGE_SIZE
    ): Result<CloudPage<CloudExamResult>> {
        val path = "users/$userId/exam_results"
        return try {
            val safeUid = requireValidDocId(userId, MAX_UID_LEN, "userId")
            val effectiveSize = pageSize.coerceIn(1L, MAX_QUERY_LIMIT)
            var query: Query = db.collection("users").document(safeUid).collection("exam_results")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(effectiveSize)
            if (cursor != null) {
                query = query.startAfter(cursor)
            }
            val snap = query.get().await()
            val items = snap.toObjects(
                CloudExamResult::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            val docs = snap.documents
            Result.success(
                CloudPage(
                    items = items,
                    lastCursor = docs.lastOrNull(),
                    hasMore = docs.size >= effectiveSize.toInt()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun recordExamResult(
        subjectId: String,
        subjectTitle: String,
        correctCount: Int,
        totalCount: Int,
        /** Stable id from the outbox so a retried write updates the same document (no duplicates). */
        resultId: String = "exam_${UUID.randomUUID().toString().replace("-", "").take(16)}"
    ): Result<String> {
        var logPath = "users/unknown/exam_results/$resultId"
        return try {
            val uid = requireUserId()
            val safeResultId = requireValidDocId(resultId, MAX_UID_LEN, "resultId")
            val safeSubjectId = requireBoundedText(subjectId, MAX_SUBJECT_ID_LEN, "subjectId")
            val safeTitle = requireBoundedText(subjectTitle, MAX_SUBJECT_TITLE_LEN, "subjectTitle")
            val docRef = db.collection("users").document(uid)
                .collection("exam_results").document(safeResultId)
            logPath = docRef.path

            val safeTotal = totalCount.coerceIn(1, 200)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            val percent = ((safeCorrect * 100f) / safeTotal).toInt().coerceIn(0, 100)

            docRef.set(
                mapOf(
                    "userId" to uid,
                    "subjectId" to safeSubjectId,
                    "subjectTitle" to safeTitle,
                    "correctCount" to safeCorrect,
                    "totalCount" to safeTotal,
                    "scorePercent" to percent,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(safeResultId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, logPath)
            Result.failure(e)
        }
    }

    // -------------------------------------------------------------------------
    // 5. Batched Initial Roadmap Seeding (1 atomic WriteBatch instead of 6 writes)
    // -------------------------------------------------------------------------

    suspend fun seedInitialCloudRoadmapIfNeeded(): Result<Boolean> {
        var logPath = "users/unknown/study_tasks"
        return try {
            val uid = auth.currentUser?.uid?.takeIf { SAFE_ID_REGEX.matches(it) } ?: return Result.success(false)
            val colRef = db.collection("users").document(uid).collection("study_tasks")
            logPath = colRef.path

            // Check local cache first so already-seeded sessions avoid a server round-trip.
            val cachedAny = runCatching { colRef.limit(1).get(Source.CACHE).await() }.getOrNull()
            if (cachedAny != null && !cachedAny.isEmpty) {
                return Result.success(false)
            }

            val existing = colRef.limit(1).get().await()
            if (!existing.isEmpty) {
                return Result.success(false)
            }

            val starterTasks = listOf(
                Triple("ریاضی از منفی صفر: جدول علامت‌ها و جمع و تفریق به روش پول و بدهی", "math", "گام ۱: شروع از منفی صفر" to 35),
                Triple("عروض از منفی صفر: تمرین بخش‌کردن ۱۰ کلمه و تشخیص هجای کوتاه (U) و بلند (–)", "arooz", "گام ۱: شروع از منفی صفر" to 30),
                Triple("عربی از منفی صفر: حفظ جدول ۱۴ ضمیر و نشانه‌های اسم و فعل بدون ترجمه", "arabic", "گام ۱: شروع از منفی صفر" to 40),
                Triple("زبان انگلیسی از منفی صفر: فرمول طلایی جمله‌سازی (فاعل + فعل + مفعول) و To Be", "english", "گام ۱: شروع از منفی صفر" to 30),
                Triple("علوم و فنون: تفکیک تصویری ۴ آرایه تشبیه، استعاره، مجاز و کنایه", "fonoon", "گام ۲: تثبیت پایه" to 45),
                Triple("اختصاصی فرهنگیان ۱۴۰۶: مطالعه فصل اول کتاب مهارت معلمی استاد قرائتی + ۱۰ تست", "farhangian", "ویژه فرهنگیان ۱۴۰۶" to 50)
            )
            val batch = db.batch()
            starterTasks.forEachIndexed { index, (title, subjectId, stageAndDuration) ->
                val docId = "starter_task_${index + 1}"
                batch.set(
                    colRef.document(docId),
                    mapOf(
                        "userId" to uid,
                        "title" to title,
                        "subjectId" to subjectId,
                        "stageTag" to stageAndDuration.first,
                        "durationMinutes" to stageAndDuration.second,
                        "isCompleted" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, logPath)
            Result.failure(e)
        }
    }

    companion object {
        const val DEFAULT_LESSONS_PAGE_SIZE = 60L
        const val DEFAULT_FLASHCARDS_PAGE_SIZE = 50L
        const val DEFAULT_TASKS_PAGE_SIZE = 25L
        const val DEFAULT_EXAMS_PAGE_SIZE = 20L
        private const val MAX_QUERY_LIMIT = 200L
        private const val MAX_BATCH_OPS = 450

        private const val MAX_UID_LEN = 128
        private const val MAX_ITEM_ID_LEN = 100
        private const val MAX_SUBJECT_ID_LEN = 50
        private const val MAX_SUBJECT_TITLE_LEN = 150
        private const val MAX_STAGE_TAG_LEN = 100
        private const val MAX_TITLE_LEN = 300
        private const val MAX_NOTE_LEN = 1000
        private val SAFE_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")
    }
}
