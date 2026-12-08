package ir.konkur.engine

import java.io.File

object TestData {
    fun raw(name: String): String? = read(name)
    private fun read(name: String): String? =
        listOf(File("../planner/src/main/assets/data/$name"), File("planner/src/main/assets/data/$name"), File("src/main/assets/data/$name")).firstOrNull { it.exists() }?.readText()

    val sample: StudyData by lazy {
        StudyDataLoader.load(read("books.json"), read("exam.json"), read("holidays.json"), read("methodology.json"),
            read("exclusions.json"), read("standards.json"), read("strategy.json"), read("strategy_v4.json"), read("strategy_v5.json"),
            read("levels.json"), read("prereqs.json"), read("rampup.json"), read("prereqs_audit.json"))
    }

    /** the user: from zero in math, Arabic, English and عروض; weak elsewhere. */
    fun sampleUser(preset: Preset = Preset.STUDENT): UserProfile {
        val base = UserProfile.applyPreset(UserProfile(target = Target.BOTH, onboardingDone = true), preset)
        val lv = sample.subjects.associate { it.id to Level.WEAK } + mapOf("math" to Level.ZERO, "arabic" to Level.ZERO, "english" to Level.ZERO)
        return base.copy(levels = lv, zeroTopics = setOf("aroz"))
    }

    fun profile(level: Level = Level.MEDIUM) = UserProfile(
        role = Role.GRADUATE, target = Target.KONKUR,
        levels = sample.subjects.associate { it.id to level },
        onboardingDone = true
    ).let { UserProfile.applyPreset(it, Preset.GRADUATE).copy(levels = sample.subjects.associate { s -> s.id to level }, target = Target.KONKUR) }
}
