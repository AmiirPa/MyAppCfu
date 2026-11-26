package com.example.data.curriculum

import org.junit.Assert.assertTrue
import org.junit.Test

class PrerequisiteConsistencyTest {

    @Test
    fun allLessonsPrerequisitesStrictlyRespectGradeAndOrder() {
        val allLessons = FlashcardAndQuizBank.allLessons
        val byId = FlashcardAndQuizBank.lessonsById
        val indexBySubjectAndId = FlashcardAndQuizBank.lessonsBySubjectSorted.mapValues { (_, list) ->
            list.withIndex().associate { (idx, l) -> l.id to idx }
        }

        val violations = mutableListOf<String>()

        for (lesson in allLessons) {
            val links = lesson.getPrerequisiteLinks(allLessons)
            val seenIds = HashSet<String>()
            val subjectId = lesson.normalizedSubjectId()
            val lessonPos = indexBySubjectAndId[subjectId]?.get(lesson.id) ?: -1

            for (link in links) {
                if (!seenIds.add(link.prerequisiteLessonId)) {
                    violations.add("DUPLICATE_PREREQ: ${lesson.id} (${lesson.grade}) duplicated ${link.prerequisiteLessonId}")
                }
                if (link.prerequisiteLessonId == lesson.id) {
                    violations.add("SELF_PREREQ: ${lesson.id} (${lesson.grade}) points to itself")
                    continue
                }
                val prereq = byId[link.prerequisiteLessonId]
                if (prereq == null) {
                    violations.add("MISSING_PREREQ: ${lesson.id} points to missing ${link.prerequisiteLessonId}")
                    continue
                }
                if (prereq.grade.number > lesson.grade.number) {
                    violations.add(
                        "HIGHER_GRADE_PREREQ: [$subjectId] ${lesson.id} (${lesson.grade}: ${lesson.title.take(40)}) " +
                            "-> ${prereq.id} (${prereq.grade}: ${prereq.title.take(40)})"
                    )
                }
                if (lesson.grade.number in Grade.G1.number..Grade.G9.number && prereq.grade == Grade.SUB_ZERO) {
                    violations.add(
                        "SUBZERO_FOR_SCHOOL_GRADE: [$subjectId] ${lesson.id} (${lesson.grade}) -> ${prereq.id} (SUB_ZERO)"
                    )
                }
                if (prereq.normalizedSubjectId() == subjectId && prereq.grade == lesson.grade && lessonPos >= 0) {
                    val prereqPos = indexBySubjectAndId[subjectId]?.get(prereq.id) ?: -1
                    if (prereqPos >= lessonPos) {
                        violations.add(
                            "OUT_OF_ORDER_SAME_GRADE: [$subjectId] ${lesson.id} (pos=$lessonPos) -> ${prereq.id} (pos=$prereqPos)"
                        )
                    }
                }
                if (lesson.grade.number in Grade.G1.number..Grade.G9.number) {
                    val cleanTitle = Regex("""(?:امام|روز)\s+(?:دهم|یازدهم|دوازدهم)""").replace(prereq.title, "")
                    val words = cleanTitle.split(Regex("""[\s،,:؛\-—()«»؟?!.]+""")).filter { it.isNotBlank() }.toSet()
                    if ("دوازدهم" in words || "یازدهم" in words || "دهم" in words) {
                        violations.add(
                            "HIGH_SCHOOL_TITLE_IN_LOWER_GRADE_PREREQ: [$subjectId] ${lesson.id} (${lesson.grade}) " +
                                "-> ${prereq.id} (${prereq.grade}: ${prereq.title.take(60)})"
                        )
                    }
                }
            }
        }

        assertTrue(
            "Found ${violations.size} prerequisite violations:\n" + violations.take(40).joinToString("\n"),
            violations.isEmpty()
        )
    }

    @Test
    fun prerequisitesAreConceptualNotBlindSequential() {
        val allLessons = FlashcardAndQuizBank.allLessons
        val byId = FlashcardAndQuizBank.lessonsById

        // ۱) درس‌های مستقل (مثل داستان فارسی یا هدیه‌های آسمانی غیرمرتبط) نباید پیش‌نیاز مصنوعی داشته باشند
        val independentHediyeh = byId["elem5-hedyeh-12-khorshid-posht-abr"]
        if (independentHediyeh != null) {
            assertTrue(
                "Independent Hediyeh lesson should have NO fake sequential prerequisite, got: ${independentHediyeh.getPrerequisiteLinks(allLessons)}",
                independentHediyeh.getPrerequisiteLinks(allLessons).isEmpty()
            )
        }
        val independentFarsiStory = byId["mid7-farsi-07-elm-zendegani"]
        if (independentFarsiStory != null) {
            assertTrue(
                "Independent Farsi story should have NO fake sequential prerequisite, got: ${independentFarsiStory.getPrerequisiteLinks(allLessons)}",
                independentFarsiStory.getPrerequisiteLinks(allLessons).isEmpty()
            )
        }

        // ۲) درس‌های ادامه‌دار واقعی مثل «چه خبر؟ (۲)» باید دقیقاً به «چه خبر؟ (۱)» وصل شوند
        val partTwoScience = allLessons.firstOrNull { "چه خبر" in it.title && "(۲)" in it.title }
        if (partTwoScience != null) {
            val links = partTwoScience.getPrerequisiteLinks(allLessons)
            assertTrue(
                "Part 2 lesson '${partTwoScience.title}' should link to Part 1, got: $links",
                links.any { "چه خبر" in it.prerequisiteTitle && "(۱)" in it.prerequisiteTitle }
            )
        }

        // ۳) درس‌های مفهومی انباشتی واقعی (مثل احتمال شرطی دوازدهم یا عروض یا فلسفه یازدهم/دوازدهم) پیش‌نیاز دقیق دارند
        val condProb = byId["math_10_conditional_probability"]
        if (condProb != null) {
            val links = condProb.getPrerequisiteLinks(allLessons)
            assertTrue(
                "Conditional probability must require combinatorics/probability, got: $links",
                links.any { it.prerequisiteLessonId == "math_07_combinatorics_probability" }
            )
        }
        val phil11 = byId["phil_11_ch1_what_is_philosophy_greeks"]
        if (phil11 != null) {
            val links = phil11.getPrerequisiteLinks(allLessons)
            assertTrue(
                "Grade 11 Philosophy must require Grade 10 Logic, got: $links",
                links.any { byId[it.prerequisiteLessonId]?.isLogicLesson() == true }
            )
        }
        val mathDomain = byId["math_04_functions_domain"]
        if (mathDomain != null) {
            val links = mathDomain.getPrerequisiteLinks(allLessons)
            assertTrue(
                "math_04_functions_domain must require math_03_functions, got: $links",
                links.any { it.prerequisiteLessonId == "math_03_functions" }
            )
        }
        val aroozCut = byId["arooz_02_cutting_u_dash"]
        if (aroozCut != null) {
            val links = aroozCut.getPrerequisiteLinks(allLessons)
            assertTrue(
                "arooz_02_cutting_u_dash must require arooz_01_syllables_zero, got: $links",
                links.any { it.prerequisiteLessonId == "arooz_01_syllables_zero" }
            )
        }

        // ۴) هر پیش‌نیاز صریحِ هم‌درس باید در لیست مرتب‌شدهٔ lessonsBySubjectSorted دقیقاً قبل از درسِ وابسته بیاید
        val indexBySubjectAndId = FlashcardAndQuizBank.lessonsBySubjectSorted.mapValues { (_, list) ->
            list.withIndex().associate { (idx, l) -> l.id to idx }
        }
        val explicitViolations = mutableListOf<String>()
        for (lesson in allLessons) {
            val sid = lesson.normalizedSubjectId()
            val pos = indexBySubjectAndId[sid]?.get(lesson.id) ?: continue
            for (prereqId in PrerequisiteGraphResolver.explicitPrerequisiteIdsFor(lesson.id)) {
                val prereq = byId[prereqId] ?: continue
                if (prereq.normalizedSubjectId() != sid) continue
                val prereqPos = indexBySubjectAndId[sid]?.get(prereqId) ?: continue
                if (prereqPos >= pos) {
                    explicitViolations.add("[$sid] ${lesson.id}(pos=$pos) requires $prereqId(pos=$prereqPos)")
                }
            }
        }
        assertTrue(
            "Explicit prerequisite order violations:\n" + explicitViolations.joinToString("\n"),
            explicitViolations.isEmpty()
        )
    }
}
