package com.example.data.ensaniprereq

import androidx.compose.runtime.Immutable

enum class PrereqPhase(
    val id: String,
    val label: String,
    val shortLabel: String,
    val subtitle: String,
    val colorHex: Long
) {
    ELEMENTARY(
        id = "elementary",
        label = "فاز ۱ · پایهٔ دبستان",
        shortLabel = "دبستان",
        subtitle = "سواد حساب، زبان و خواندنِ بی‌غلط قبل از هر چیز",
        colorHex = 0xFF0F766E
    ),
    MIDDLE_SCHOOL(
        id = "middle",
        label = "فاز ۲ · راهنمایی (۷ تا ۹)",
        shortLabel = "هفتم تا نهم",
        subtitle = "تمام مطالبی که کتاب‌های دهم انسانی فرض می‌کنند بلدی!",
        colorHex = 0xFF1D4ED8
    ),
    BRIDGE_TO_10TH(
        id = "bridge",
        label = "فاز ۳ · پل مستقیم دهم انسانی",
        shortLabel = "پل دهم",
        subtitle = "آماده‌سازی تخصصی اقتصاد، فنون، منطق، تاریخ و برنامه شروع",
        colorHex = 0xFFB45309
    )
}

@Immutable
data class PrereqTopic(
    val id: String,
    val code: String,
    val title: String,
    val sourceGrade: String,
    val feedsIntoGrade10: String,
    val simpleExplanation: String,
    val goldenFormula: String,
    val workedExampleTitle: String,
    val workedExampleSteps: List<String>,
    val commonTrap: String,
    val checkQuestion: String,
    val checkOptions: List<String>,
    val checkCorrectIndex: Int,
    val checkWhy: String
)

@Immutable
data class EnsaniPrereqStage(
    val id: String,
    val order: Int,
    val phase: PrereqPhase,
    val title: String,
    val shortTitle: String,
    val targetSubjects: List<String>,
    val konkoorImpact: String,
    val estimatedDaysLabel: String,
    val whyMandatory: String,
    val colorHex: Long,
    val topics: List<PrereqTopic>,
    val quickCheatSheet: List<Pair<String, String>>,
    val readinessChecklist: List<String>,
    val relatedZeroTrackId: String? = null
)

@Immutable
data class EnsaniStartDay(
    val day: Int,
    val title: String,
    val stageOrders: List<Int>,
    val focusTask: String,
    val minutes: Int
)
