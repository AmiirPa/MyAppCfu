package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for fix/curriculum-data-bugs. */
class CurriculumDataRegressionTest {

    private fun lesson(id: String): ZeroLesson =
        FlashcardAndQuizBank.allLessons.first { it.id == id }

    @Test
    fun realMathBookLessons_areNotFiledUnderZeroTrack() {
        val expected = mapOf(
            "math1-f1-d2-hal-moadele-daraje2" to Grade.G10, // v7: جانشین math_02_equations
            "math3-f2-d2-donbale-hesabi" to Grade.G12, // v7: جانشین math_05d_sequences_arithmetic_deep
            "math3-f3-d1-donbale-hendesi" to Grade.G12, // v7: جانشین math_05e_sequences_geometric_deep
            "math3-f1-d1-shomaresh" to Grade.G12, // v7: جانشین math_07_combinatorics_probability
            "math2-f3-d2-seri-zamani" to Grade.G11, // v7: جانشین math_07_grade12_regression_time_series
            "math2-f1-d1-gozare-tarkib" to Grade.G11, // v7: جانشین math_08_logic_propositions
        )
        expected.forEach { (id, grade) ->
            assertEquals(id, grade, lesson(id).hierarchyGrade())
        }
    }

    @Test
    fun yearlyAllSubjectsView_usesOnlyRealQuestions() {
        val yearly = KonkoorPastExamsArchive.standaloneYearlyAllSubjectsPapers
        assertTrue(yearly.isNotEmpty())
        yearly.forEach { paper ->
            assertFalse(paper.id, paper.questions.any { it.id.contains("lesson_mc_") })
            assertFalse(paper.id, paper.questions.any { it.difficultyTag.contains("تمرین تکمیلی") })
            assertFalse(paper.id, paper.questions.any { it.difficultyTag.contains("شبیه‌ساز") })
        }
        val y1405 = yearly.first { it.year == 1405 }
        // دفترچه اول (۸۰، با سؤال ۹ و ۱۹ ریاضی) + دفترچه دوم (۸۰) مرداد ۱۴۰۵
        assertEquals(160, y1405.questions.size)
    }

    @Test
    fun paddedQuestions_areNotRelabeledAsThatYearsKonkoor() {
        val mock = KonkoorPastExamsArchive.getAllExamPapers().first { it.id == "exam_1404_tirmaah" }
        val padded = mock.questions.filter { it.difficultyTag.startsWith("تمرین تکمیلی") }
        assertTrue(padded.isNotEmpty())
        padded.forEach { assertFalse(it.difficultyTag, it.difficultyTag.startsWith("کنکور ۱۴۰۴")) }
    }

    @Test
    fun allGrades1To12_haveStrictKonkoor1406PrintAndAcademicYears() {
        val expected = listOf(
            Grade.G1 to ("۱۳۹۴" to "۱۳۹۴–۱۳۹۵"),
            Grade.G2 to ("۱۳۹۵" to "۱۳۹۵–۱۳۹۶"),
            Grade.G3 to ("۱۳۹۶" to "۱۳۹۶–۱۳۹۷"),
            Grade.G4 to ("۱۳۹۷" to "۱۳۹۷–۱۳۹۸"),
            Grade.G5 to ("۱۳۹۸" to "۱۳۹۸–۱۳۹۹"),
            Grade.G6 to ("۱۳۹۹" to "۱۳۹۹–۱۴۰۰"),
            Grade.G7 to ("۱۴۰۰" to "۱۴۰۰–۱۴۰۱"),
            Grade.G8 to ("۱۴۰۱" to "۱۴۰۱–۱۴۰۲"),
            Grade.G9 to ("۱۴۰۲" to "۱۴۰۲–۱۴۰۳"),
            Grade.G10 to ("۱۴۰۳" to "۱۴۰۳–۱۴۰۴"),
            Grade.G11 to ("۱۴۰۴" to "۱۴۰۴–۱۴۰۵"),
            Grade.G12 to ("۱۴۰۵" to "۱۴۰۵–۱۴۰۶")
        )
        expected.forEach { (grade, pair) ->
            val spec = grade.konkoor1406EditionSpec()
            assertEquals("printYear for $grade", pair.first, spec.printYear)
            assertEquals("academicYear for $grade", pair.second, spec.academicYear)

            // v7: پایه‌های ۱ تا ۹ فقط در کتابخانهٔ اختیاری‌اند (شناسهٔ اصلی، نه opt-).
            val sampleLesson = (FlashcardAndQuizBank.allLessons + com.example.data.catalog.OptionalLibrary1406.lessons).first {
                !it.id.startsWith("opt-") && it.hierarchyGrade() == grade && it.normalizedSubjectId() != "farhangian"
            }
            val guideMeta = MinusZeroLearningEngine.buildGuideForLesson(sampleLesson).sourceMetadata
            assertTrue(
                "Expected ${spec.printYear} in ${guideMeta.publicationYear} for ${sampleLesson.id}",
                spec.printYear in guideMeta.publicationYear
            )
            val ref = sampleLesson.officialTextbookReference()
            assertTrue(
                "Expected ${spec.printYear} in officialTextbookReference ($ref) for ${sampleLesson.id}",
                spec.printYear in ref
            )
        }
    }

    @Test
    fun allLessons_doNotUseVagueEditionLabels() {
        val vagueTerms = listOf("چاپ جاری", "چاپ کنونی", "چاپ تازه")
        FlashcardAndQuizBank.allLessons.forEach { lesson ->
            val ref = lesson.officialTextbookReference()
            vagueTerms.forEach { term ->
                assertFalse("${lesson.id} officialTextbookReference contains $term", term in ref)
                assertFalse("${lesson.id} title contains $term", term in lesson.title)
                assertFalse("${lesson.id} subtitle contains $term", term in lesson.subtitle)
                lesson.steps.forEach { step ->
                    assertFalse("${lesson.id} step ${step.stepNumber} contains $term", term in step.simpleExplanation)
                    assertFalse("${lesson.id} step ${step.stepNumber} diagram contains $term", term in step.visualDiagramText)
                }
            }
        }
    }

    @Test
    fun noLessonFallsIntoDefaultFallbackFolder() {
        val fallbacks = FlashcardAndQuizBank.allLessons.filter {
            "مباحث تکمیلی کتاب درسی و جمع‌بندی کنکور ۱۴۰۶" in it.chapterTitle
        }
        assertEquals(
            "Fallback folder lessons found: ${fallbacks.map { it.id }}",
            0,
            fallbacks.size
        )
    }

    @Test
    fun noFolderGradeMismatchesAcrossAllLessons() {
        val mismatches = mutableListOf<String>()
        FlashcardAndQuizBank.allLessons.forEach { l ->
            val fTitle = l.chapterTitle
            val g = l.grade
            val expectedFromTitle = when {
                "دوازدهم" in fTitle || "پایه ۱۲" in fTitle -> "G12"
                "یازدهم" in fTitle || "پایه ۱۱" in fTitle -> "G11"
                "دهم و یازدهم" in fTitle -> "G10_G11"
                "دهم" in fTitle -> "G10"
                "نهم" in fTitle && "تا نهم" !in fTitle -> "G9"
                "هشتم" in fTitle && "تا نهم" !in fTitle -> "G8"
                "هفتم" in fTitle && "تا نهم" !in fTitle -> "G7"
                "ششم" in fTitle -> "G6"
                "پنجم" in fTitle -> "G5"
                "چهارم" in fTitle -> "G4"
                "سوم" in fTitle -> "G3"
                "دوم" in fTitle && "متوسطه دوم" !in fTitle -> "G2"
                "اول" in fTitle && "ابتدایی" in fTitle && "تا" !in fTitle -> "G1"
                "از زیرِ صفر" in fTitle || "زیر صفر" in fTitle || "منفی صفر" in fTitle -> "SUB_ZERO"
                else -> "OTHER"
            }
            val mismatch = when (expectedFromTitle) {
                "G12" -> g != Grade.G12
                "G11" -> g != Grade.G11
                "G10_G11" -> g != Grade.G10 && g != Grade.G11
                "G10" -> g != Grade.G10
                "G9" -> g != Grade.G9
                "G8" -> g != Grade.G8
                "G7" -> g != Grade.G7
                "G6" -> g != Grade.G6
                "G5" -> g != Grade.G5
                "G4" -> g != Grade.G4
                "G3" -> g != Grade.G3
                "G2" -> g != Grade.G2
                "G1" -> g != Grade.G1
                "SUB_ZERO" -> g != Grade.SUB_ZERO
                else -> false
            }
            if (mismatch) {
                mismatches.add("${l.id}(actual=$g, expected=$expectedFromTitle, folder=$fTitle)")
            }
        }
        assertEquals(
            "Folder-grade mismatches found: ${mismatches.take(15)}",
            0,
            mismatches.size
        )
    }

    @Test
    fun noCrossSubjectLeaksInCleanedHumanitiesLessons() {
        fun fullText(id: String): String {
            val l = lesson(id)
            return buildString {
                append(l.title).append('\n').append(l.subtitle).append('\n').append(l.whyStudentsStruggle).append('\n')
                l.steps.forEach { append(it.title).append('\n').append(it.simpleExplanation).append('\n').append(it.visualDiagramText).append('\n').append(it.memoryTrick).append('\n') }
                l.goldenFormulas.forEach { append(it).append('\n') }
                l.workedExamples.forEach { append(it.question).append('\n').append(it.stepByStepSolution).append('\n').append(it.commonTrapAlert).append('\n') }
                append(l.miniCheck.question).append('\n').append(l.miniCheck.explanation)
            }
        }

        val geo8 = fullText("geo1-08-taqsimat-keshvari-iran")
        listOf("هخامنشیان", "سلوکیان", "ساسانیان", "ساتراپ", "شهربی").forEach { kw ->
            assertFalse("geo1-08 should not contain history keyword '$kw'", kw in geo8)
        }

        listOf("hist_01_grade10_1403", "hist2-01", "hist3-01").forEach { id ->
            val txt = fullText(id)
            listOf("نصف‌النهار", "توده موسمی", "آمایش سرزمین", "قرهقوم", "قره‌قوم").forEach { kw ->
                assertFalse("$id should not contain geography keyword '$kw'", kw in txt)
            }
        }


        listOf("farsi_10_ch1_grammar_vocab_realms", "farsi_11_ch1_grammar_vocab_realms").forEach { id ->
            val l = lesson(id)
            assertFalse("$id title should not mention نگارش", "نگارش" in l.title)
            assertFalse("$id subtitle should not mention نگارش", "نگارش" in l.subtitle)
        }
        val fcFarsi1 = FlashcardAndQuizBank.flashcards.first { it.id == "fc_farsi_1" }
        assertFalse("fc_farsi_1 categoryTag should not mention نگارش", "نگارش" in fcFarsi1.categoryTag)
    }

    @Test
    fun noScientificAstronomyErrorsTyposOrPdfExcuses() {
        val forbidden = listOf(
            "خورشید ثابت است",
            "خورشید نمی‌چرخد",
            "قرهقوم",
            "می‌خارم",
            "PDF رسمی"
        )
        FlashcardAndQuizBank.allLessons.forEach { l ->
            val full = buildString {
                append(l.title).append(' ').append(l.subtitle).append(' ').append(l.whyStudentsStruggle).append(' ')
                l.steps.forEach { append(it.title).append(' ').append(it.simpleExplanation).append(' ').append(it.visualDiagramText).append(' ').append(it.memoryTrick).append(' ') }
                l.goldenFormulas.forEach { append(it).append(' ') }
                l.workedExamples.forEach { append(it.question).append(' ').append(it.stepByStepSolution).append(' ').append(it.commonTrapAlert).append(' ') }
                append(l.miniCheck.question).append(' ').append(l.miniCheck.explanation)
            }
            forbidden.forEach { bad ->
                assertFalse("${l.id} contains forbidden text '$bad'", bad in full)
            }
        }
        FlashcardAndQuizBank.flashcards.forEach { fc ->
            val txt = "${fc.frontQuestion} ${fc.backAnswer} ${fc.memoryHook}"
            forbidden.forEach { bad ->
                assertFalse("Flashcard ${fc.id} contains forbidden text '$bad'", bad in txt)
            }
        }
    }

    @Test
    fun learningPath1406ReadySteps_resolveAllLessonAndCheckIds() {
        val lessonById = FlashcardAndQuizBank.lessonsById
        val allPaths = listOf(
            "LearningPath1406" to LearningPath1406.steps
        )
        allPaths.forEach { (pathName, steps) ->
            val readySteps = steps.filter { it.status == LearningPathStatus.READY }
            assertTrue("$pathName has no READY steps", readySteps.isNotEmpty())
            val missingLessons = mutableListOf<String>()
            val missingChecks = mutableListOf<String>()
            readySteps.forEach { step ->
                assertTrue("$pathName Step ${step.stepNumber} has empty lessonIds", step.lessonIds.isNotEmpty())
                step.lessonIds.forEach { id ->
                    if (id !in lessonById) missingLessons.add("Step ${step.stepNumber}: $id")
                }
                if (step.checkLessonId.isNotBlank() && step.checkLessonId !in lessonById) {
                    missingChecks.add("Step ${step.stepNumber}: ${step.checkLessonId}")
                }
            }
            assertEquals("Missing lessonIds in $pathName: $missingLessons", 0, missingLessons.size)
            assertEquals("Missing checkLessonId in $pathName: $missingChecks", 0, missingChecks.size)
        }
    }

    @Test
    fun noDraftLeaksOrKnownProsodyErrorsAcrossExamsAndNahaee() {
        val forbidden = listOf(
            "مثال استاندارد متناقض‌نما",
            "حزانت",
            "خزانت/متانت",
            "طوّازن",
            "خوش‌رفتار: مرکب",
            "فعل دعایی به معنی بادا",
            "اصلاح‌شده:",
            "تطبیق پیشین",
            "هدف اصلی این سؤال‌های رمزی سنجش کدام مهارت است",
            "مان (کشیده: - U)",
            "قان (-U، کشیده است"
        )
        NahaeeExamsAndTarmimArchive.fullExamBooklets.forEach { booklet ->
            booklet.sheetRows.forEach { row ->
                val text = "${row.sectionTitle} ${row.questionPrompt} ${row.officialAnswerKey}"
                forbidden.forEach { bad ->
                    assertFalse("Nahaee booklet ${booklet.id} row ${row.rowNumber} contains '$bad'", bad in text)
                }
            }
        }
        NahaeeExamsAndTarmimArchive.getAllNahaeeQuestions().forEach { q ->
            val text = "${q.questionText} ${q.officialCorrectionKey} ${q.commonStudentTraps}"
            forbidden.forEach { bad ->
                assertFalse("Nahaee descriptive ${q.id} contains '$bad'", bad in text)
            }
        }
        KonkoorPastExamsArchive.getAllExamPapers().forEach { paper ->
            paper.questions.forEach { q ->
                val text = "${q.questionText} ${q.options.joinToString(" ")} ${q.zeroLevelSolution} ${q.shortcutTechnique}"
                forbidden.forEach { bad ->
                    assertFalse("Exam ${paper.id} question ${q.id} contains '$bad'", bad in text)
                }
            }
        }
        FlashcardAndQuizBank.quizQuestions.forEach { q ->
            val text = "${q.questionText} ${q.options.joinToString(" ")} ${q.zeroLevelSolution} ${q.shortcutTechnique}"
            forbidden.forEach { bad ->
                assertFalse("QuizBank ${q.id} contains '$bad'", bad in text)
            }
        }
    }

    @Test
    fun examPapersAndQuizBank_haveBalancedAnswerKeys() {
        KonkoorPastExamsArchive.getAllExamPapers()
            .filter { it.questions.size >= 8 }
            .forEach { paper ->
                val counts = paper.questions.groupingBy { it.correctOptionIndex }.eachCount()
                val maxRatio = (counts.values.maxOrNull() ?: 0).toDouble() / paper.questions.size
                assertTrue(
                    "Exam ${paper.id} has severely skewed answer key distribution: $counts",
                    maxRatio <= 0.55
                )
            }
        val bankCounts = FlashcardAndQuizBank.quizQuestions.groupingBy { it.correctOptionIndex }.eachCount()
        val bankMax = (bankCounts.values.maxOrNull() ?: 0).toDouble() / FlashcardAndQuizBank.quizQuestions.size
        assertTrue(
            "FlashcardAndQuizBank.quizQuestions has skewed distribution: $bankCounts",
            bankMax <= 0.40
        )
    }

    @Test
    fun onlyAllowedOfficialAndFoundationSubjectsExistAndNonExamSubjectsAreRemoved() {
        val expectedSubjects = listOf(
            // ۱۵ درس رسمی کنکور انسانی، امتحان نهایی و فرهنگیان
            "fonoon", "math", "arabic", "philosophy", "sociology",
            "history", "geography", "psychology", "economics",
            "farsi", "dini", "english",
            "general_humanities",
            "farhangian"
            // v7: درس‌های پایه/دبستان/متوسطهٔ اول و هویت اجتماعی فقط در «کتابخانهٔ اختیاری» هستند (OptionalLibrary1406).
        )
        assertEquals(expectedSubjects, SubjectCatalog.subjects.map { it.id })

        val allowed = expectedSubjects.toSet()
        val officialExamIds = SubjectCatalog.officialExamSubjectIds
        val removed = setOf(
            "defa", "negaresh", "media_environment", "karfan", "honar", "study_methods",
            "social_studies", "hedyeh", "payam", "quran", "science", "tafakkor", "social_identity"
        )

        val presentGrades = FlashcardAndQuizBank.allLessons.map { it.grade }.toSet()
        listOf(Grade.G10, Grade.G11, Grade.G12).forEach { g ->
            assertTrue("Expected grade $g to be present in curriculum", g in presentGrades)
        }
        // پایه‌های ۱ تا ۹ فقط در کتابخانهٔ اختیاری
        val optionalGrades = com.example.data.catalog.OptionalLibrary1406.lessons.map { it.grade }.toSet()
        (1..9).forEach { n ->
            val g = Grade.entries.first { it.number == n }
            assertTrue("Expected grade $g in optional library", g in optionalGrades)
            assertFalse("Grade $g must not be in the core book path", g in presentGrades)
        }

        FlashcardAndQuizBank.allLessons.forEach { l ->
            val sid = l.normalizedSubjectId()
            assertTrue("Lesson ${l.id} has disallowed subject $sid", sid in allowed)
            assertFalse("Lesson ${l.id} has removed non-exam subject $sid", sid in removed)
            if (l.grade.number >= Grade.G10.number) {
                assertTrue(
                    "High school lesson ${l.id} (${l.grade}) must belong to official exam subjects, not $sid",
                    sid in officialExamIds
                )
            }
        }
        FlashcardAndQuizBank.flashcards.forEach { fc ->
            val sid = SubjectCatalog.getSubjectById(fc.subjectId).id
            assertTrue("Flashcard ${fc.id} has disallowed subject ${fc.subjectId}", sid in allowed)
            assertFalse("Flashcard ${fc.id} has removed subject ${fc.subjectId}", sid in removed)
        }
        FlashcardAndQuizBank.quizQuestions.forEach { q ->
            val sid = SubjectCatalog.getSubjectById(q.subjectId).id
            assertTrue("Quiz ${q.id} has disallowed subject ${q.subjectId}", sid in allowed)
            assertFalse("Quiz ${q.id} has removed subject ${q.subjectId}", sid in removed)
        }
        NahaeeExamsAndTarmimArchive.fullExamBooklets.forEach { b ->
            val sid = SubjectCatalog.getSubjectById(b.subjectId).id
            // هویت اجتماعی: نهایی رشته‌های ریاضی و تجربی (برای انسانی اختیاری) — در آرشیو نهایی نگه داشته می‌شود.
            assertTrue("Nahaee booklet ${b.id} has non-official subject ${b.subjectId}", sid in officialExamIds || b.subjectId == "social_identity")
        }
        NahaeeExamsAndTarmimArchive.getAllNahaeeQuestions().forEach { q ->
            val sid = SubjectCatalog.getSubjectById(q.subjectId).id
            assertTrue("Nahaee question ${q.id} has non-official subject ${q.subjectId}", sid in officialExamIds || q.subjectId == "social_identity")
        }
        com.example.ui.components.TextbookPdfCatalog.allBooks.forEach { book ->
            val sid = SubjectCatalog.getSubjectById(book.subjectId).id
            assertTrue("Textbook PDF ${book.bookId} has disallowed subject ${book.subjectId}", sid in allowed)
            assertFalse("Textbook PDF ${book.bookId} has removed subject ${book.subjectId}", sid in removed)
        }
    }

    @Test
    fun lessonsWithinEachSubjectAreStrictlyOrderedByGradeChapterAndSection() {
        FlashcardAndQuizBank.lessonsBySubjectSorted.forEach { (sid, list) ->
            for (i in 1 until list.size) {
                val prev = list[i - 1]
                val curr = list[i]
                assertTrue(
                    "[$sid] Grade regressed: ${prev.id}(${prev.grade}) before ${curr.id}(${curr.grade})",
                    prev.grade.number <= curr.grade.number
                )
                if (prev.grade == curr.grade) {
                    assertTrue(
                        "[$sid] Chapter regressed in ${curr.grade}: ${prev.id}(ch=${prev.chapterNumber}) before ${curr.id}(ch=${curr.chapterNumber})",
                        prev.chapterNumber <= curr.chapterNumber
                    )
                    if (prev.chapterNumber == curr.chapterNumber) {
                        assertTrue(
                            "[$sid] Section regressed in ${curr.grade}/ch${curr.chapterNumber}: ${prev.id}(sec=${prev.sectionNumber}) before ${curr.id}(sec=${curr.sectionNumber})",
                            prev.sectionNumber <= curr.sectionNumber
                        )
                    }
                }
            }
        }
    }

    @Test
    fun allNewSystemYears1398To1405_andAllThreeNahaeeGradesAreCovered() {
        val konkoorSpecialized9 = setOf(
            "math", "fonoon", "sociology", "psychology",
            "arabic", "history", "geography", "philosophy", "economics"
        )
        val allKonkoor = KonkoorPastExamsArchive.getAllExamPapers()
        (1398..1405).forEach { yr ->
            val papersForYear = allKonkoor.filter { it.year == yr && !it.isFarhangianSpecial }
            assertTrue("Missing Konkoor papers for New System year $yr", papersForYear.isNotEmpty())
            val coveredSubjects = papersForYear
                .flatMap { it.questions }
                .map { SubjectCatalog.getSubjectById(it.subjectId).id }
                .toSet()
            val missing = konkoorSpecialized9 - coveredSubjects
            assertTrue("Konkoor year $yr missing specialized subjects: $missing", missing.isEmpty())
        }
        val farhangianYears = allKonkoor
            .filter { it.isFarhangianSpecial }
            .map { it.year }
            .toSet()
        listOf(1403, 1404, 1405).forEach { yr ->
            assertTrue("Missing Farhangian Konkoor paper for year $yr", yr in farhangianYears)
        }

        val g12Subjects12 = setOf(
            "farsi", "dini", "fonoon", "english", "arabic", "math",
            "philosophy", "sociology", "history", "geography", "general_humanities"
        )
        val g11Subjects11 = setOf(
            "farsi", "dini", "fonoon", "english", "arabic", "math",
            "philosophy", "sociology", "history", "geography", "psychology"
        )
        val g10Subjects11 = setOf(
            "farsi", "dini", "fonoon", "english", "arabic", "math",
            "philosophy", "sociology", "history", "geography", "economics"
        )

        val isGrade10: (String) -> Boolean = { "دهم" in it && "یازدهم" !in it && "دوازدهم" !in it }
        val isGrade11: (String) -> Boolean = { "یازدهم" in it }
        val isGrade12: (String) -> Boolean = { "دوازدهم" in it || (!isGrade11(it) && !isGrade10(it)) }

        val booklets = NahaeeExamsAndTarmimArchive.fullExamBooklets
        fun metaOf(b: NahaeeExamsAndTarmimArchive.NahaeeFullExamBooklet) =
            "${b.subjectTitle} ${b.sessionTitle} ${b.coefficientBadge} ${b.id}"

        // ۱) پایه دوازدهم: پوشش ۱۰۰٪ (۱۲ از ۱۲ درس) برای تمام ادوار نظام جدید ۱۳۹۸ تا ۱۴۰۵
        listOf("۱۳۹۸", "۱۳۹۹", "۱۴۰۰", "۱۴۰۱", "۱۴۰۲", "۱۴۰۳", "۱۴۰۴", "۱۴۰۵").forEach { yr ->
            val subjects = booklets
                .filter { b -> val m = metaOf(b); isGrade12(m) && yr in m }
                .map { SubjectCatalog.getSubjectById(it.subjectId).id }
                .toSet()
            val missing = g12Subjects12 - subjects
            assertTrue("Grade 12 Nahaee year $yr missing subjects: $missing", missing.isEmpty())
        }
        // ۲) پایه دوازدهم ترمیم معدل: پوشش ۱۰۰٪ (۱۲ از ۱۲) در هر دو نوبت شهریور و دی
        val shahrivarG12 = booklets
            .filter { b -> val m = metaOf(b); isGrade12(m) && "شهریور" in m }
            .map { SubjectCatalog.getSubjectById(it.subjectId).id }
            .toSet()
        assertTrue("Grade 12 Shahrivar missing subjects: ${g12Subjects12 - shahrivarG12}", (g12Subjects12 - shahrivarG12).isEmpty())

        val deyG12 = booklets
            .filter { b -> val m = metaOf(b); isGrade12(m) && "دی" in m }
            .map { SubjectCatalog.getSubjectById(it.subjectId).id }
            .toSet()
        assertTrue("Grade 12 Dey missing subjects: ${g12Subjects12 - deyG12}", (g12Subjects12 - deyG12).isEmpty())

        // ۳) پایه یازدهم: پوشش ۱۰۰٪ (۱۱ از ۱۱ درس) برای ۱۴۰۳، ۱۴۰۴ و ۱۴۰۵ + ۶ درس رسمی سوابق در شهریور
        listOf("۱۴۰۳", "۱۴۰۴", "۱۴۰۵").forEach { yr ->
            val subjects = booklets
                .filter { b -> val m = metaOf(b); isGrade11(m) && yr in m && "خرداد" in m }
                .map { SubjectCatalog.getSubjectById(it.subjectId).id }
                .toSet()
            val missing = g11Subjects11 - subjects
            assertTrue("Grade 11 Nahaee Khordad $yr missing subjects: $missing", missing.isEmpty())
        }
        val g11ShahrivarOfficial6 = setOf("farsi", "dini", "arabic", "english", "history", "sociology")
        val g11ShahrivarCovered = booklets
            .filter { b -> val m = metaOf(b); isGrade11(m) && "شهریور" in m }
            .map { SubjectCatalog.getSubjectById(it.subjectId).id }
            .toSet()
        assertTrue("Grade 11 Shahrivar missing official subjects: ${g11ShahrivarOfficial6 - g11ShahrivarCovered}", (g11ShahrivarOfficial6 - g11ShahrivarCovered).isEmpty())

        // ۴) پایه دهم: پوشش ۱۰۰٪ (۱۱ از ۱۱ درس) برای ۱۴۰۳، ۱۴۰۴ و ۱۴۰۵
        listOf("۱۴۰۳", "۱۴۰۴", "۱۴۰۵").forEach { yr ->
            val subjects = booklets
                .filter { b -> val m = metaOf(b); isGrade10(m) && yr in m }
                .map { SubjectCatalog.getSubjectById(it.subjectId).id }
                .toSet()
            val missing = g10Subjects11 - subjects
            assertTrue("Grade 10 Nahaee year $yr missing subjects: $missing", missing.isEmpty())
        }

        // ۵) بانک سؤالات تشریحی: پوشش ۱۰۰٪ تمام ۳۴ درس رسمی سه پایه + هر ۸ سال ۱۳۹۸ تا ۱۴۰۵ + هر سه نوبت خرداد، شهریور و دی
        val allDesc = NahaeeExamsAndTarmimArchive.getAllNahaeeQuestions()
        val descG10 = allDesc.filter { isGrade10("${it.gradeLevel} ${it.subjectTitle}") }.map { SubjectCatalog.getSubjectById(it.subjectId).id }.toSet()
        val descG11 = allDesc.filter { isGrade11("${it.gradeLevel} ${it.subjectTitle}") }.map { SubjectCatalog.getSubjectById(it.subjectId).id }.toSet()
        val descG12 = allDesc.filter { isGrade12("${it.gradeLevel} ${it.subjectTitle}") }.map { SubjectCatalog.getSubjectById(it.subjectId).id }.toSet()
        assertTrue("Descriptive G10 missing subjects: ${g10Subjects11 - descG10}", (g10Subjects11 - descG10).isEmpty())
        assertTrue("Descriptive G11 missing subjects: ${g11Subjects11 - descG11}", (g11Subjects11 - descG11).isEmpty())
        assertTrue("Descriptive G12 missing subjects: ${g12Subjects12 - descG12}", (g12Subjects12 - descG12).isEmpty())
        listOf("۱۳۹۸", "۱۳۹۹", "۱۴۰۰", "۱۴۰۱", "۱۴۰۲", "۱۴۰۳", "۱۴۰۴", "۱۴۰۵").forEach { yr ->
            assertTrue("Descriptive questions missing New System year $yr", allDesc.any { yr in it.sessionYear })
        }
        listOf("خرداد", "شهریور", "دی").forEach { session ->
            assertTrue("Descriptive questions missing session $session", allDesc.any { it.examType == session })
        }

        // ۶) بسته شب امتحان: ۳۴ از ۳۴ درس رسمی سه پایه
        val nights = NahaeeExamsAndTarmimArchive.nightBeforeSummaries
        assertEquals(34, nights.size)
        assertEquals(11, nights.count { isGrade10("${it.subjectTitle} ${it.coefficientBadge}") })
        assertEquals(11, nights.count { isGrade11("${it.subjectTitle} ${it.coefficientBadge}") })
        assertEquals(12, nights.count { isGrade12("${it.subjectTitle} ${it.coefficientBadge}") })

        // ۷) بارم‌بندی رسمی ۲۰ نمره‌ای: ۳۴ از ۳۴ درس رسمی سه پایه
        val baremList = NahaeeExamsAndTarmimArchive.baremBandiList
        assertEquals(11, baremList.count { isGrade10(it.gradeLevel) })
        assertEquals(11, baremList.count { "یازدهم" in it.gradeLevel })
        // v7: هویت اجتماعی دوازدهم (social_identity) نهاییِ ریاضی/تجربی است و به «کتابخانهٔ اختیاری» رفت؛
        // رشتهٔ انسانی به‌جایش جامعه‌شناسی ۳ را امتحان می‌دهد، پس بارم آن از فهرست رسمی بیرون می‌ماند (۱۱ + ۱۱ + ۱۱ = ۳۳).
        assertEquals(11, baremList.count { "دوازدهم" in it.gradeLevel })
        assertEquals(33, baremList.size)
        baremList.forEach { item ->
            val sid = SubjectCatalog.getSubjectById(item.subjectId).id
            assertTrue("Barem item ${item.subjectTitle} has non-official subject ${item.subjectId}", sid in SubjectCatalog.officialExamSubjectIds)
            assertFalse("Barem item should not include media_environment", item.subjectId == "media_environment")
        }
        booklets.forEach { b ->
            assertFalse("Non-exam booklet slipped in: ${b.id}", "مدیریت خانواده" in b.subjectTitle)
        }
    }
}



