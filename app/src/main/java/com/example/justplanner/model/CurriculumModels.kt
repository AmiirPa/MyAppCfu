package com.example.justplanner.model

import com.example.justplanner.data.BookLocation

enum class SubjectCategory(val persianLabel: String) {
    ZERO_BOOTCAMP("تقویت پایه از صفر"),
    FARHANGIAN("دفترچه فرهنگیان"),
    KONKOOR_HUMANITIES("اختصاصی کنکور انسانی"),
    NAHAYI_GENERAL("فقط نهایی (سوابق ۶۰٪)")
}

enum class SubjectPriority(val persianLabel: String, val badgeColorHex: Long) {
    HIGH_COEFFICIENT("ضریب طلایی کنکور", 0xFFD97706),
    WEAKNESS_RESCUE("اولویت شروع از صفر", 0xFFDC2626),
    STRENGTH_BOOST("نقطه قوت شما", 0xFF059669),
    NAHAYI_CORE("ترمیم معدل خرداد ۱۴۰۶", 0xFF7C3AED)
}

enum class SubjectWeight(val persianLabel: String, val standardBreakMinutes: Int) {
    HEAVY("سنگین (نیاز به ذهن تازه)", 15),
    MEDIUM("متوسط", 12),
    LIGHT("سبک و انرژی‌بخش", 10)
}

data class LessonSection(
    val heading: String,
    val body: String,
    val tip: String? = null
)

data class CurriculumTopic(
    val id: String,
    val subjectId: String,
    val gradeLabel: String,
    val title: String,
    val subtitle: String,
    val estimatedMinutes: Int,
    val pageCount: Int,
    val zeroLevelIntro: String,
    val sections: List<LessonSection>,
    val nahayiKeyPoints: List<String> = emptyList()
)

data class Subject(
    val id: String,
    val title: String,
    val shortTitle: String,
    val gradesCovered: String,
    val category: SubjectCategory,
    val priority: SubjectPriority,
    val weight: SubjectWeight,
    val konkoorCoefficient: String,
    val isKonkoorTested: Boolean,
    val isNahayiExam: Boolean,
    val totalPages: Int,
    val chapUrl: String,
    val omissionsKonkoor: String,
    val nahayiExamNote: String,
    val defaultBookLocation: BookLocation,
    val accentColorHex: Long,
    val description: String,
    val mentorNote: String,
    val topics: List<CurriculumTopic>
)

data class NahayiExamSpec(
    val id: String,
    val subjectId: String,
    val title: String,
    val gradeLabel: String,
    val coefficientHint: String,
    val defaultJalaliDate: String,
    val pageCount: Int,
    val isGeneralNotInKonkoorTest: Boolean
)

data class QuizQuestion(
    val id: String,
    val subjectId: String,
    val topicTitle: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val nahayiDescriptiveAnswer: String? = null
)

data class WalkFlashcard(
    val id: String,
    val packId: String,
    val packTitle: String,
    val front: String,
    val back: String,
    val memoryHook: String
)

data class TutorMessage(
    val id: String,
    val text: String,
    val fromUser: Boolean
)
