package com.example.justplanner.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "معلم آینده ۱۴۰۶",
    val targetMajor: String = "دانشگاه فرهنگیان ۱۴۰۶ - علوم انسانی",
    val eveningStartHour: Long = 17L,
    val dailyGoalMinutes: Long = 150L,
    val totalStudyMinutes: Long = 0L,
    val streakDays: Long = 1L,
    val lastStudyDate: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TopicProgress(
    @DocumentId val id: String = "",
    val topicId: String = "",
    val subjectId: String = "",
    val round1Done: Boolean = false,
    val round2Done: Boolean = false,
    val round3Done: Boolean = false,
    val masteryLevel: Long = 0L, // Supports up to 6 rounds (1..5+)
    val pagesRead: Long = 0L,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyStudyTask(
    @DocumentId val id: String = "",
    val title: String = "",
    val timeSlot: String = "",
    val subjectId: String = "",
    val category: String = "konkoor",
    val durationMinutes: Long = 45L,
    val dateKey: String = "",
    val completed: Boolean = false,
    val studyStatus: String = "not_read", // "not_read", "partial", "done"
    val testsTarget: Long = 0L,
    val testsDone: Long = 0L,
    val analysisMinutes: Long = 0L,
    val breakMinutes: Long = 15L,
    val notifyEnabled: Boolean = true,
    val detailPlan: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizResult(
    @DocumentId val id: String = "",
    val subjectId: String = "",
    val subjectTitle: String = "",
    val mode: String = "konkoor",
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    val unansweredCount: Long = 0L,
    val totalQuestions: Long = 1L,
    val percentage: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudySession(
    @DocumentId val id: String = "",
    val subjectId: String = "",
    val subjectTitle: String = "",
    val durationMinutes: Long = 25L,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
