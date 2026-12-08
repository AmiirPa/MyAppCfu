package com.example.justplanner.data

import android.content.Context
import com.example.R
import com.example.justplanner.firebase.OperationType
import com.example.justplanner.firebase.handleFirestoreError
import com.example.justplanner.model.DailyStudyTask
import com.example.justplanner.model.QuizResult
import com.example.justplanner.model.StudySession
import com.example.justplanner.model.TopicProgress
import com.example.justplanner.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("کاربر باید با حساب گوگل وارد شده باشد.")
    }

    fun todayDateKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date())
    }

    // 1. Observe User Profile
    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(userId: String, displayName: String?): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "عدم تطابق شناسه کاربر" }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName?.trim()?.take(75).takeIf { !it.isNullOrBlank() }
                    ?: "معلم آینده ۱۴۰۶"
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "targetMajor" to "دانشگاه فرهنگیان ۱۴۰۶ - علوم انسانی",
                    "eveningStartHour" to 17L,
                    "dailyGoalMinutes" to 150L,
                    "totalStudyMinutes" to 0L,
                    "streakDays" to 1L,
                    "lastStudyDate" to todayDateKey(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(
        eveningStartHour: Long,
        dailyGoalMinutes: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val verifiedUid = requireUserId()
            val clampedHour = eveningStartHour.coerceIn(5L, 23L)
            val clampedGoal = dailyGoalMinutes.coerceIn(30L, 780L)
            db.collection("users").document(verifiedUid)
                .update(
                    mapOf(
                        "eveningStartHour" to clampedHour,
                        "dailyGoalMinutes" to clampedGoal,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // 2. Topic Progress (Supports 5-round masteryLevel up to 6 + pagesRead)
    fun observeTopicProgress(userId: String): Flow<List<TopicProgress>> = flow {
        val path = "users/$userId/topic_progress"
        emitAll(
            db.collection("users").document(userId).collection("jp_topic_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TopicProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun updateTopicMasteryRound(
        topicId: String,
        subjectId: String,
        roundNumber: Int, // 1..5
        existing: TopicProgress?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/topic_progress/$topicId"
        return try {
            val verifiedUid = requireUserId()
            require(topicId.isNotBlank() && subjectId.isNotBlank())
            val currentMastery = existing?.masteryLevel?.toInt() ?: 0
            val nextMastery = if (currentMastery >= roundNumber) {
                (roundNumber - 1).coerceAtLeast(0)
            } else {
                roundNumber.coerceIn(1, 5)
            }.toLong()
            val r1 = nextMastery >= 1L
            val r2 = nextMastery >= 2L
            val r3 = nextMastery >= 3L
            val docRef = db.collection("users").document(verifiedUid)
                .collection("jp_topic_progress").document(topicId)

            if (existing == null) {
                val payload = mapOf(
                    "topicId" to topicId,
                    "subjectId" to subjectId,
                    "round1Done" to r1,
                    "round2Done" to r2,
                    "round3Done" to r3,
                    "masteryLevel" to nextMastery,
                    "pagesRead" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "round1Done" to r1,
                        "round2Done" to r2,
                        "round3Done" to r3,
                        "masteryLevel" to nextMastery,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // 3. Daily Study Tasks (Full granular details + status + tests + analysis + break + notifications)
    fun observeDailyTasks(userId: String): Flow<List<DailyStudyTask>> = flow {
        val path = "users/$userId/daily_tasks"
        emitAll(
            db.collection("users").document(userId).collection("jp_daily_tasks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DailyStudyTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun replaceDaySchedule(
        dateKey: String,
        specs: List<GeneratedTaskSpec>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/daily_tasks"
        return try {
            val verifiedUid = requireUserId()
            val collection = db.collection("users").document(verifiedUid).collection("jp_daily_tasks")
            val existing = collection.whereEqualTo("dateKey", dateKey).get().await()
            val batchTs = System.currentTimeMillis()
            val batch = db.batch()
            existing.documents.forEach { doc -> batch.delete(doc.reference) }
            specs.forEachIndexed { index, spec ->
                val safeCategory = if (spec.category in setOf("walk_review", "zero_bootcamp", "konkoor", "nahayi", "farhangian", "rest", "video", "review")) {
                    spec.category
                } else "konkoor"
                val docId = "plan_${dateKey.replace("-", "")}_${batchTs}_${index.toString().padStart(2, '0')}"
                batch.set(
                    collection.document(docId),
                    mapOf(
                        "title" to spec.title.trim().take(120),
                        "timeSlot" to spec.timeSlot.trim().take(40),
                        "subjectId" to spec.subjectId.ifBlank { "math_zero" },
                        "category" to safeCategory,
                        "durationMinutes" to spec.durationMinutes.coerceIn(5L, 480L),
                        "dateKey" to dateKey,
                        "completed" to false,
                        "studyStatus" to "not_read",
                        "testsTarget" to spec.testsTarget.coerceIn(0L, 500L),
                        "testsDone" to 0L,
                        "analysisMinutes" to spec.analysisMinutes.coerceIn(0L, 240L),
                        "breakMinutes" to spec.breakMinutes.coerceIn(0L, 120L),
                        "notifyEnabled" to (safeCategory != "rest"),
                        "detailPlan" to spec.detailPlan.trim().take(480),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun seedScheduleIfEmpty(
        dateKey: String,
        specs: List<GeneratedTaskSpec>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/daily_tasks"
        return try {
            val verifiedUid = requireUserId()
            val collection = db.collection("users").document(verifiedUid).collection("jp_daily_tasks")
            val existing = collection.whereEqualTo("dateKey", dateKey).get().await()
            if (existing.isEmpty) {
                return replaceDaySchedule(dateKey, specs)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addDailyTask(
        title: String,
        timeSlot: String,
        subjectId: String,
        category: String,
        durationMinutes: Long,
        dateKey: String,
        testsTarget: Long = 0L,
        analysisMinutes: Long = 10L,
        breakMinutes: Long = 15L,
        detailPlan: String = ""
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/daily_tasks"
        return try {
            val verifiedUid = requireUserId()
            val safeTitle = title.trim().take(120)
            val safeSlot = timeSlot.trim().take(40)
            require(safeTitle.isNotEmpty() && safeSlot.isNotEmpty())
            val safeCategory = if (category in setOf("walk_review", "zero_bootcamp", "konkoor", "nahayi", "farhangian", "rest")) {
                category
            } else "konkoor"
            val docRef = db.collection("users").document(verifiedUid)
                .collection("jp_daily_tasks").document()
            docRef.set(
                mapOf(
                    "title" to safeTitle,
                    "timeSlot" to safeSlot,
                    "subjectId" to subjectId.ifBlank { "math_zero" },
                    "category" to safeCategory,
                    "durationMinutes" to durationMinutes.coerceIn(5L, 240L),
                    "dateKey" to dateKey,
                    "completed" to false,
                    "studyStatus" to "not_read",
                    "testsTarget" to testsTarget.coerceIn(0L, 500L),
                    "testsDone" to 0L,
                    "analysisMinutes" to analysisMinutes.coerceIn(0L, 240L),
                    "breakMinutes" to breakMinutes.coerceIn(0L, 120L),
                    "notifyEnabled" to true,
                    "detailPlan" to detailPlan.trim().take(480),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTaskStatusAndMeta(
        taskId: String,
        studyStatus: String? = null,
        testsDone: Long? = null,
        notifyEnabled: Boolean? = null,
        timeSlot: String? = null,
        durationMinutes: Long? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/daily_tasks/$taskId"
        return try {
            val verifiedUid = requireUserId()
            require(taskId.isNotBlank())
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (studyStatus != null && studyStatus in setOf("not_read", "partial", "done")) {
                updates["studyStatus"] = studyStatus
                updates["completed"] = (studyStatus == "done")
            }
            if (testsDone != null) {
                updates["testsDone"] = testsDone.coerceIn(0L, 500L)
            }
            if (notifyEnabled != null) {
                updates["notifyEnabled"] = notifyEnabled
            }
            if (timeSlot != null && timeSlot.isNotBlank()) {
                updates["timeSlot"] = timeSlot.trim().take(40)
            }
            if (durationMinutes != null) {
                updates["durationMinutes"] = durationMinutes.coerceIn(5L, 240L)
            }
            db.collection("users").document(verifiedUid)
                .collection("jp_daily_tasks").document(taskId)
                .update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun batchUpdateTaskTimings(tasks: List<DailyStudyTask>): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/daily_tasks"
        return try {
            val verifiedUid = requireUserId()
            val col = db.collection("users").document(verifiedUid).collection("jp_daily_tasks")
            val batch = db.batch()
            tasks.forEach { t ->
                if (t.id.isNotBlank()) {
                    batch.update(
                        col.document(t.id),
                        mapOf(
                            "timeSlot" to t.timeSlot.trim().take(40),
                            "durationMinutes" to t.durationMinutes.coerceIn(5L, 480L),
                            "breakMinutes" to t.breakMinutes.coerceIn(0L, 120L),
                            "studyStatus" to if (t.studyStatus in setOf("not_read", "partial", "done")) t.studyStatus else "not_read",
                            "completed" to (t.studyStatus == "done" || t.completed),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDailyTask(taskId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/daily_tasks/$taskId"
        return try {
            val verifiedUid = requireUserId()
            require(taskId.isNotBlank())
            db.collection("users").document(verifiedUid)
                .collection("jp_daily_tasks").document(taskId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // 4. Quiz Results
    fun observeQuizResults(userId: String): Flow<List<QuizResult>> = flow {
        val path = "users/$userId/quiz_results"
        emitAll(
            db.collection("users").document(userId).collection("jp_quiz_results")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        QuizResult::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveQuizResult(
        subjectId: String,
        subjectTitle: String,
        mode: String,
        correctCount: Int,
        wrongCount: Int,
        unansweredCount: Int,
        totalQuestions: Int,
        percentage: Double
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/quiz_results"
        return try {
            val verifiedUid = requireUserId()
            val safeMode = if (mode in setOf("konkoor", "nahayi", "bootcamp", "ai_generated")) mode else "konkoor"
            val docRef = db.collection("users").document(verifiedUid)
                .collection("jp_quiz_results").document()
            docRef.set(
                mapOf(
                    "subjectId" to subjectId.ifBlank { "arabic_zero" },
                    "subjectTitle" to subjectTitle.trim().take(80).ifBlank { "آزمون" },
                    "mode" to safeMode,
                    "correctCount" to correctCount.coerceIn(0, 200).toLong(),
                    "wrongCount" to wrongCount.coerceIn(0, 200).toLong(),
                    "unansweredCount" to unansweredCount.coerceIn(0, 200).toLong(),
                    "totalQuestions" to totalQuestions.coerceIn(1, 200).toLong(),
                    "percentage" to percentage.coerceIn(-34.0, 100.0),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // 5. Study Sessions
    fun observeStudySessions(userId: String): Flow<List<StudySession>> = flow {
        val path = "users/$userId/study_sessions"
        emitAll(
            db.collection("users").document(userId).collection("jp_study_sessions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudySession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun logStudySession(
        subjectId: String,
        subjectTitle: String,
        durationMinutes: Int,
        currentProfile: UserProfile?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/study_sessions"
        return try {
            val verifiedUid = requireUserId()
            val safeDuration = durationMinutes.coerceIn(1, 360).toLong()
            val today = todayDateKey()
            val sessionRef = db.collection("users").document(verifiedUid)
                .collection("jp_study_sessions").document()
            sessionRef.set(
                mapOf(
                    "subjectId" to subjectId.ifBlank { "math_zero" },
                    "subjectTitle" to subjectTitle.trim().take(80).ifBlank { "مطالعه" },
                    "durationMinutes" to safeDuration,
                    "dateKey" to today,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val newTotal = ((currentProfile?.totalStudyMinutes ?: 0L) + safeDuration).coerceAtMost(1_000_000L)
            val newStreak = if (currentProfile?.lastStudyDate == today) {
                (currentProfile.streakDays).coerceAtLeast(1L)
            } else {
                ((currentProfile?.streakDays ?: 0L) + 1L).coerceAtMost(3650L)
            }

            db.collection("users").document(verifiedUid).update(
                mapOf(
                    "totalStudyMinutes" to newTotal,
                    "streakDays" to newStreak,
                    "lastStudyDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private fun logIfActiveUser(
        error: Throwable,
        userId: String,
        op: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val toLog = firestoreError ?: (error as? Exception)
        if (toLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(toLog, op, path)
        }
    }
}
