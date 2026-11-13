package com.aistudio.konkoorensani.fhkzqp.data.local

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LessonProgressEntity(
    val lessonId: String,
    val subjectId: String,
    val isCompleted: Boolean = false,
    val isBookmarked: Boolean = false,
    val userNote: String = "",
    val masteryPercent: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

data class FlashcardProgressEntity(
    val cardId: String,
    val subjectId: String,
    val leitnerBox: Int = 1, // 1 to 5 (Box 5 = Mastered)
    val reviewCount: Int = 0,
    val lastReviewedAt: Long = System.currentTimeMillis()
)

data class StudyTaskEntity(
    val id: Int = 0,
    val title: String,
    val subjectId: String,
    val stageTag: String,
    val durationMinutes: Int,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class ExamResultEntity(
    val id: Int = 0,
    val subjectId: String,
    val subjectTitle: String,
    val correctCount: Int,
    val totalCount: Int,
    val scorePercent: Int,
    val timestamp: Long = System.currentTimeMillis()
)

interface KonkoorDao {
    fun getAllLessonProgress(): Flow<List<LessonProgressEntity>>
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)
    fun getAllFlashcardProgress(): Flow<List<FlashcardProgressEntity>>
    suspend fun upsertFlashcardProgress(progress: FlashcardProgressEntity)
    fun getAllStudyTasks(): Flow<List<StudyTaskEntity>>
    suspend fun getStudyTaskCount(): Int
    suspend fun insertStudyTask(task: StudyTaskEntity)
    suspend fun insertStudyTasks(tasks: List<StudyTaskEntity>)
    suspend fun deleteStudyTask(taskId: Int)
    fun getAllExamResults(): Flow<List<ExamResultEntity>>
    suspend fun insertExamResult(result: ExamResultEntity)
}

private class InMemoryKonkoorDao : KonkoorDao {
    private val lessons = MutableStateFlow<List<LessonProgressEntity>>(emptyList())
    private val flashcards = MutableStateFlow<List<FlashcardProgressEntity>>(emptyList())
    private val tasks = MutableStateFlow<List<StudyTaskEntity>>(emptyList())
    private val exams = MutableStateFlow<List<ExamResultEntity>>(emptyList())

    override fun getAllLessonProgress(): Flow<List<LessonProgressEntity>> = lessons.asStateFlow()

    override suspend fun upsertLessonProgress(progress: LessonProgressEntity) {
        lessons.value = lessons.value.filterNot { it.lessonId == progress.lessonId } + progress
    }

    override fun getAllFlashcardProgress(): Flow<List<FlashcardProgressEntity>> = flashcards.asStateFlow()

    override suspend fun upsertFlashcardProgress(progress: FlashcardProgressEntity) {
        flashcards.value = flashcards.value.filterNot { it.cardId == progress.cardId } + progress
    }

    override fun getAllStudyTasks(): Flow<List<StudyTaskEntity>> = tasks.asStateFlow()

    override suspend fun getStudyTaskCount(): Int = tasks.value.size

    override suspend fun insertStudyTask(task: StudyTaskEntity) {
        val nextId = if (task.id == 0) (tasks.value.maxOfOrNull { it.id } ?: 0) + 1 else task.id
        tasks.value = tasks.value.filterNot { it.id == nextId } + task.copy(id = nextId)
    }

    override suspend fun insertStudyTasks(newTasks: List<StudyTaskEntity>) {
        newTasks.forEach { insertStudyTask(it) }
    }

    override suspend fun deleteStudyTask(taskId: Int) {
        tasks.value = tasks.value.filterNot { it.id == taskId }
    }

    override fun getAllExamResults(): Flow<List<ExamResultEntity>> = exams.asStateFlow()

    override suspend fun insertExamResult(result: ExamResultEntity) {
        val nextId = if (result.id == 0) (exams.value.maxOfOrNull { it.id } ?: 0) + 1 else result.id
        exams.value = listOf(result.copy(id = nextId)) + exams.value.filterNot { it.id == nextId }
    }
}

class KonkoorDatabase private constructor(private val daoImpl: KonkoorDao) {
    fun konkoorDao(): KonkoorDao = daoImpl

    companion object {
        @Volatile
        private var INSTANCE: KonkoorDatabase? = null

        fun getInstance(@Suppress("UNUSED_PARAMETER") context: Context): KonkoorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = KonkoorDatabase(InMemoryKonkoorDao())
                INSTANCE = instance
                instance
            }
        }
    }
}
