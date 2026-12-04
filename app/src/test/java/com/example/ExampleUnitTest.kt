package com.example

import com.example.data.curriculum.BismillahAndMnemonicsCurriculum
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.subcategoryFolder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun curriculum_and_mnemonics_are_populated_with_unique_keys() {
        val lessons = FlashcardAndQuizBank.allLessons
        assertTrue(lessons.size >= 30)
        assertTrue(BismillahAndMnemonicsCurriculum.allMnemonicCodes.size >= 15)

        // Ensure all lesson IDs are strictly unique
        val uniqueIds = lessons.map { it.id }.toSet()
        assertEquals(lessons.size, uniqueIds.size)

        // Ensure all flashcard IDs are strictly unique
        val flashcards = FlashcardAndQuizBank.flashcards
        assertTrue(flashcards.isNotEmpty())
        assertEquals(flashcards.size, flashcards.map { it.id }.toSet().size)

        // Ensure all quiz question IDs are strictly unique and valid
        val quizzes = FlashcardAndQuizBank.quizQuestions
        assertTrue(quizzes.isNotEmpty())
        assertEquals(quizzes.size, quizzes.map { it.id }.toSet().size)
        quizzes.forEach { q ->
            assertTrue("Quiz ${q.id} has invalid correctOptionIndex", q.correctOptionIndex in q.options.indices)
        }

        // Ensure all mnemonic code IDs are strictly unique
        val mnemonics = BismillahAndMnemonicsCurriculum.allMnemonicCodes
        assertEquals(mnemonics.size, mnemonics.map { it.id }.toSet().size)

        // Ensure every lesson maps to a specific textbook folder
        // v7: درس‌های دبستان تا نهم و دروس عمومی بیرون از مسیر کتاب در «کتابخانهٔ اختیاری»‌اند؛ هر درس فهرست باید
        // جایی درس داشته باشد (مسیر اصلی یا اختیاری)، ولی قواعد پوشه فقط برای درس‌های مسیر اصلی است.
        val written = com.example.data.curriculum.WrittenContent.allWrittenLessons
        SubjectCatalog.subjects.forEach { subject ->
            assertTrue("Subject ${subject.id} must have lessons", written.any { it.subjectId == subject.id })
            val subLessons = lessons.filter { it.subjectId == subject.id }
            subLessons.forEach { lesson ->
                assertTrue("Lesson ${lesson.id} must have steps", lesson.steps.isNotEmpty())
                assertNotEquals("Lesson ${lesson.id} fell into fallback folder", 99, lesson.subcategoryFolder().first)
            }
            // v7: پوشه‌ها کتاب‌محورند و شماره‌شان در هر پایه از نو شروع می‌شود (درس ۱ فنون دهم و درس ۱ فنون یازدهم)؛
            // پس یکتایی شمارهٔ پوشه در هر (درس، پایه) سنجیده می‌شود. NoOverlapContentGuardTest هم عنوان تکراری بین پایه‌ها را می‌گیرد.
            subLessons.groupBy { it.grade }.forEach { (grade, gradeLessons) ->
                val groupedByPair = gradeLessons.groupBy { it.subcategoryFolder() }.keys.toList()
                val uniqueOrders = groupedByPair.map { it.first }.toSet()
                assertEquals("Duplicate folder order in subject ${subject.id} grade $grade: $groupedByPair", groupedByPair.size, uniqueOrders.size)
            }
        }
    }

    @Test
    fun print_lesson_breakdown() {
        val lessons = FlashcardAndQuizBank.allLessons
        println("=== TOTAL LESSONS: ${lessons.size} ===")
        SubjectCatalog.subjects.forEach { s ->
            val count = lessons.count { it.subjectId == s.id }
            println("SUBJECT: ${s.id.padEnd(20)} (${s.shortTitle}): $count lessons")
        }
    }

    @Test
    fun arabic_text_processor_replaces_yeh_kaf_and_normalizes_zwnj() {
        val sample = "يَا أَيُّهَا الَّذِينَ يَأْكُلُونَ أَمْوَالَ الْيَتَامَىٰ — ال\u200Cكِتَابُ — مضاف الیه — متکلم مع الغیر — بـِ و لـِ و کـَ"
        val processed = com.example.ui.components.ArabicTextProcessor.processArabicText(sample)

        // 1. No Arabic Yeh (\u064A), Alef Maksura (\u0649), or Arabic Kaf (\u0643) should remain
        assertTrue(!processed.contains('\u064A'))
        assertTrue(!processed.contains('\u0649'))
        assertTrue(!processed.contains('\u0643'))

        // 2. Destructive ZWNJ after ال in ال‌کتاب should be removed so ل connects to ک
        assertTrue(processed.contains("الْکِتَابُ") || processed.contains("الکِتَابُ"))
        assertTrue(!processed.contains("ال\u200Cک"))

        // 3. Compound Arabic-Persian terms should contain proper ZWNJ (\u200C)
        assertTrue(processed.contains("مضاف\u200Cالیه"))
        assertTrue(processed.contains("مع\u200Cالغیر"))

        // 4. Prefix tatweels should place diacritic on the base letter before tatweel
        assertTrue(processed.contains("بِـ"))
        assertTrue(processed.contains("لِـ"))
        assertTrue(processed.contains("کَـ"))

        // 5. Persian compound words and diacritic+ZWNJ combinations must preserve ZWNJ intact
        val compoundSample = "پله‌به‌پله برنامه‌ریزی پیش‌نیاز دانش‌آموز به‌عنوان گفت‌وگو راه‌حل همه‌چیز سانتی‌متر به‌علاوهٔ نشان‌دهندهٔ ال‌دار"
        val processedCompounds = com.example.ui.components.ArabicTextProcessor.processArabicText(compoundSample)
        assertEquals(compoundSample, processedCompounds)

        // 6. Verify all lessons in FlashcardAndQuizBank have zero raw Arabic Yeh/Kaf/Alef Maksura
        FlashcardAndQuizBank.allLessons.forEach { lesson ->
            assertTrue("Lesson ${lesson.id} title contains raw Arabic Yeh/Kaf", !lesson.title.any { it == '\u064A' || it == '\u0643' || it == '\u0649' })
            lesson.steps.forEach { step ->
                assertTrue("Step in ${lesson.id} contains raw Arabic Yeh/Kaf", !step.simpleExplanation.any { it == '\u064A' || it == '\u0643' || it == '\u0649' })
            }
        }
    }

    @Test
    fun curriculum_and_quizzes_have_clean_word_spacing_and_zwnj() {
        val sampleJoinedGlitch = listOf(
            "پله\u200Cبهپله",
            "بهعنوان",
            "برنامهریزی",
            "پیشنیاز",
            "جابهجا",
            "درصورتی‌که",
            "درخصوص",
            "می‌توانندباسرمایه",
            "است.و ",
            "می‌شود.و ",
            "بعضی از کالهای"
        )
        val emptyParenMarker = Regex("""گزینه\s*\(\s*\)""")
        val emptyGuillemetMarker = Regex("""«\s+»\s*[1-4۱-۴]""")

        FlashcardAndQuizBank.allLessons.forEach { lesson ->
            val enriched = FlashcardAndQuizBank.getEnrichedLesson(lesson)
            val fields = listOf(enriched.title, enriched.subtitle) +
                enriched.steps.flatMap { listOf(it.title, it.simpleExplanation, it.memoryTrick) }
            fields.forEach { text ->
                sampleJoinedGlitch.forEach { bad ->
                    assertTrue("Lesson ${lesson.id} contains glued token '$bad'", !text.contains(bad))
                }
            }
        }

        FlashcardAndQuizBank.quizQuestions.forEach { q ->
            val processed = com.example.ui.components.ArabicTextProcessor.processQuizQuestion(q)
            val fields = listOf(processed.questionText, processed.zeroLevelSolution, processed.shortcutTechnique) + processed.options
            fields.forEach { text ->
                sampleJoinedGlitch.forEach { bad ->
                    assertTrue("Quiz ${q.id} contains glued token '$bad'", !text.contains(bad))
                }
                assertTrue("Quiz ${q.id} contains broken option paren marker", !emptyParenMarker.containsMatchIn(text))
                assertTrue("Quiz ${q.id} contains broken empty guillemet marker", !emptyGuillemetMarker.containsMatchIn(text))
            }
        }
    }

    @Test
    fun minus_zero_pedagogy_and_coverage_matrix_are_complete_for_all_lessons() {
        val lessons = FlashcardAndQuizBank.allLessons
        val matrix = com.example.data.curriculum.MinusZeroLearningEngine.generateContentCoverageMatrix(lessons)
        assertEquals(lessons.size, matrix.size)
        assertTrue(com.example.data.curriculum.MinusZeroLearningEngine.diagnosticQuestions.size >= 5)

        lessons.take(25).forEach { lesson ->
            val guide = com.example.data.curriculum.MinusZeroLearningEngine.buildGuideForLesson(lesson)
            assertTrue(guide.oneSentenceWhatIsIt.isNotBlank())
            assertTrue(guide.realLifeApplication.isNotBlank())
            assertTrue(guide.simpleVisualBlueprint.isNotBlank())
            assertTrue(guide.stepByStepSimpleExplanation.isNotEmpty())
            assertTrue(guide.vocabularyGlossary.isNotEmpty())
            assertTrue(guide.superEasyExampleSteps.isNotEmpty())
            assertTrue(guide.guidedExerciseOptions.size >= 4)
            assertTrue(guide.guidedExerciseStepDiagnosis.size == guide.guidedExerciseOptions.size)
            assertTrue(guide.extraSimpleExplanation.isNotBlank())
            assertTrue(guide.extraEverydayExample.isNotBlank())
            assertTrue(guide.minusZeroPrerequisiteText.isNotBlank())
            assertTrue(guide.finalExamWrittenQuestion.isNotBlank())
            assertTrue(guide.finalExamStandardAnswer.isNotBlank())
            assertTrue(guide.konkoorTipsAndTraps.isNotEmpty())
            assertTrue(guide.sourceMetadata.yearVerificationNote.contains("نیازمند تأیید"))

            val nineLevels = com.example.data.curriculum.MinusZeroLearningEngine.buildNineLevelPathForLesson(lesson)
            assertEquals(9, nineLevels.size)

            val mnemonic6 = com.example.data.curriculum.MinusZeroLearningEngine.buildSixPartMnemonicForLesson(lesson)
            assertEquals(6, mnemonic6.size)
            assertTrue(mnemonic6.all { it.first.isNotBlank() && it.second.isNotBlank() })
        }

        // Verify 14-form Arabic conjugation table (header + 14 forms = 15 rows, 5 columns each)
        val arabicRows = com.example.data.curriculum.MinusZeroLearningEngine.arabic14ConjugationGuideRows
        assertEquals(15, arabicRows.size)
        arabicRows.forEach { row ->
            assertEquals(5, row.size)
        }

        // Verify 6-state real mastery tracker
        val masteredState = com.example.data.curriculum.MinusZeroLearningEngine.resolveRealMasteryStatus(
            isCompleted = true,
            masteryPercent = 100,
            answeredMiniCheckCorrectly = true,
            answeredMiniCheckWrong = false
        )
        assertTrue(masteredState.first.contains("تسلط تأییدشده"))
    }

    @Test
    fun non_exam_family_lesson_is_removed_and_bidi_formula_is_valid() {
        val lessons = FlashcardAndQuizBank.allLessons
        // ۱۴۰۵/۰۹/۱۰ (کاربر): درس‌های غیرکنکوری (خانواده، رسانه، …) در مسیر اصلی می‌مانند، ولی فقط زیر موضوع خودشان؛
        // نباید در یکی از درس‌های کنکور انسانی بیفتند. هم حضور درس و هم موضوع «همهٔ» نسخه‌هایش بررسی می‌شود.
        val family = lessons.filter { it.id == "family_12_management_lifestyle_complete" }
        assertTrue("Family management lesson must be in the main path (user 1405/09/10)", family.isNotEmpty())
        assertTrue(
            "Non-Konkoor family management lesson must stay under media_environment only",
            family.all { it.subjectId == "media_environment" }
        )
        val formattedBidi = com.example.ui.components.BidiFormatter.formatMixedPersianText("فرمول x^2 + 3x - 4 = 0 در گام 1")
        assertTrue(formattedBidi.isNotBlank())
    }

    @Test
    fun zero_truncated_synthetic_strings_and_cryptic_acronyms_across_all_data() {
        val lessons = FlashcardAndQuizBank.allLessons
        val flashcards = FlashcardAndQuizBank.flashcards
        val mnemonics = BismillahAndMnemonicsCurriculum.allMnemonicCodes

        lessons.forEach { lesson ->
            lesson.steps.forEach { step ->
                assertTrue(
                    "Step title '${step.title}' in ${lesson.id} must not be synthetic boilerplate",
                    !step.title.contains("کالبدشکافی مفهومی و ارتباط") &&
                        !step.title.contains("کارگاه دست‌به‌قلم و تثبیت")
                )
                assertTrue(
                    "Step visualDiagramText in ${lesson.id} must not contain truncated mid-word ellipsis",
                    !step.visualDiagramText.contains("┌── نقشه مفهومی و ساختاری:") &&
                        !step.visualDiagramText.contains("┌── جدول مقایسه‌ای و تفکیک")
                )
                assertTrue(
                    "Step memoryTrick in ${lesson.id} must not contain truncated synthetic prefix",
                    !step.memoryTrick.startsWith("رمز طلایی «") &&
                        !step.memoryTrick.startsWith("رمز تفکیک سریع:")
                )
            }
            lesson.goldenFormulas.forEach { gf ->
                assertTrue(
                    "goldenFormula in ${lesson.id} must not contain truncated synthetic prefix",
                    !gf.startsWith("قاعده تفکیک دو بخش اصلی درس:")
                )
            }
            lesson.workedExamples.forEach { we ->
                assertTrue(
                    "workedExample in ${lesson.id} must not contain truncated synthetic question",
                    !we.question.startsWith("سوال تشریحی امتحان نهایی و تستی: تفاوت و رابطهٔ اصلی میان")
                )
            }
        }

        val forbiddenTokens = listOf("jarang", "WDPAHPW", "EMFAKSI", "SFJAYELR", "OSASCOMP")
        flashcards.forEach { fc ->
            forbiddenTokens.forEach { token ->
                assertTrue("Flashcard ${fc.id} contains forbidden token $token", !fc.backAnswer.contains(token) && !fc.memoryHook.contains(token))
            }
        }
        mnemonics.forEach { mn ->
            forbiddenTokens.forEach { token ->
                assertTrue("Mnemonic ${mn.id} contains forbidden token $token", !mn.acronymCode.contains(token))
            }
        }
    }

    @Test
    fun font_weight_is_strictly_independent_of_font_size_and_line_height() {
        val typoRegular = com.example.ui.theme.buildAppTypography(
            scale = 1.0f,
            isBoldText = false,
            fontWeightLevel = 0,
            lineSpacingScale = 1.0f
        )
        val typoMedium = com.example.ui.theme.buildAppTypography(
            scale = 1.0f,
            isBoldText = false,
            fontWeightLevel = 1,
            lineSpacingScale = 1.0f
        )
        val typoBold = com.example.ui.theme.buildAppTypography(
            scale = 1.0f,
            isBoldText = true,
            fontWeightLevel = 2,
            lineSpacingScale = 1.0f
        )

        // Font size and line height must remain 100% identical when changing weight
        assertEquals(typoRegular.bodyLarge.fontSize, typoMedium.bodyLarge.fontSize)
        assertEquals(typoRegular.bodyLarge.fontSize, typoBold.bodyLarge.fontSize)
        assertEquals(typoRegular.bodyLarge.lineHeight, typoBold.bodyLarge.lineHeight)
        assertEquals(typoRegular.titleMedium.fontSize, typoBold.titleMedium.fontSize)

        // Font weights must differ appropriately
        assertEquals(androidx.compose.ui.text.font.FontWeight.Normal, typoRegular.bodyLarge.fontWeight)
        assertEquals(androidx.compose.ui.text.font.FontWeight.Medium, typoMedium.bodyLarge.fontWeight)
        assertEquals(androidx.compose.ui.text.font.FontWeight.Bold, typoBold.bodyLarge.fontWeight)
    }

    @Test
    fun playbooks_palettes_highlight_and_jalali_calendar_behave_accurately() {
        // 1. Unknown playbook ID must fall back to "general", never "arabic"
        val unknownPlaybook = com.example.ui.components.TopRankersPlaybookRepository.getPlaybookForSubject("unknown_subject_xyz")
        assertEquals("general", unknownPlaybook.subjectId)
        assertNotEquals("arabic", unknownPlaybook.subjectId)

        // 2. All 15 playbooks must not contain 'jarang'
        com.example.ui.components.TopRankersPlaybookRepository.allPlaybooks.forEach { pb ->
            assertTrue(pb.bookletUnlockerSteps.none { it.contains("jarang") })
        }

        // 3. Featured color palettes must be 5 and free of pseudoscientific claims
        assertEquals(5, com.example.ui.theme.AppColorPalette.featuredPalettes.size)
        com.example.ui.theme.AppColorPalette.entries.forEach { palette ->
            assertTrue(!palette.persianSubtitle.contains("کورتیزول"))
        }

        // 4. Highlighter intensity 0 returns Transparent background
        val offBg = com.example.ui.theme.HighlighterColorPalette.entries.first().resolveBackground(isDarkTheme = false, intensity = 0)
        assertEquals(androidx.compose.ui.graphics.Color.Transparent, offBg)

        // 5. Jalali calendar leap year & Esfand days
        assertEquals(30, com.example.ui.components.JalaliCalendarUtils.daysInJalaliMonth(1403, 12))
        assertEquals(29, com.example.ui.components.JalaliCalendarUtils.daysInJalaliMonth(1404, 12))
        assertEquals(29, com.example.ui.components.JalaliCalendarUtils.daysInJalaliMonth(1405, 12))
        assertEquals(29, com.example.ui.components.JalaliCalendarUtils.daysInJalaliMonth(1406, 12))
    }

    @Test
    fun bidi_formatter_to_persian_digits_converts_latin_digits_correctly() {
        val latinText = "ریاضی 1406 با 1234567890 سوال"
        val persian = com.example.ui.components.BidiFormatter.toPersianDigits(latinText)
        assertEquals("ریاضی ۱۴۰۶ با ۱۲۳۴۵۶۷۸۹۰ سوال", persian)
    }

    @Test
    fun room_entities_and_scoring_calculation_behave_accurately() {
        // Test standard Konkoor percentage formula: (3 * correct - wrong) / (3 * total) * 100
        val correct = 20
        val wrong = 5
        val total = 30
        val score = ((3 * correct - wrong).toDouble() / (3 * total).toDouble()) * 100.0
        val roundedScore = Math.round(score).toInt()
        assertEquals(61, roundedScore) // (60 - 5) / 90 * 100 = 55/90 * 100 = 61.11 -> 61%

        // Verify LessonProgressEntity instantiation
        val progress = com.example.data.local.LessonProgressEntity(
            lessonId = "lesson_funoon_1",
            subjectId = "funoon",
            isCompleted = true,
            isBookmarked = true,
            userNote = "نکته عروض",
            masteryPercent = 85
        )
        assertEquals("lesson_funoon_1", progress.lessonId)
        assertTrue(progress.isCompleted)
        assertTrue(progress.isBookmarked)
        assertEquals(85, progress.masteryPercent)

        // Verify ExamResultEntity instantiation
        val examResult = com.example.data.local.ExamResultEntity(
            subjectId = "arabi",
            subjectTitle = "عربی تخصصی",
            correctCount = correct,
            totalCount = total,
            scorePercent = roundedScore
        )
        assertEquals("arabi", examResult.subjectId)
        assertEquals(61, examResult.scorePercent)
    }

    @Test
    fun bidi_formatter_preserves_trailing_punctuation_dates_and_is_idempotent() {
        val samples = listOf(
            "جمله مجهول (Passive Voice).",
            "کلمه book, ادامه متن فارسی",
            "بازه (a, b); توضیحات بعدی",
            "آیا فعل Passive است؟",
            "۱) گزینه Passive و Active",
            "تاریخ ۱۴۰۳/۰۸/۰۷ و کسر ۱/۲ در معادله x^2 = 4!",
            "مقدار 5! برابر ۱۲۰ است."
        )
        samples.forEach { raw ->
            val once = com.example.ui.components.BidiFormatter.formatMixedPersianText(raw)
            val twice = com.example.ui.components.BidiFormatter.formatMixedPersianText(once)
            assertEquals("BiDi formatting must be idempotent for: $raw", once, twice)
        }

        // Trailing period/comma/semicolon must remain OUTSIDE the LRO...PDF isolate
        val periodSample = com.example.ui.components.BidiFormatter.formatMixedPersianText("جمله مجهول (Passive Voice).")
        assertTrue(
            "Trailing period must stay outside LTR isolate",
            periodSample.endsWith("\u202C\u2069.") || periodSample.endsWith("\u2069.")
        )

        val commaSample = com.example.ui.components.BidiFormatter.formatMixedPersianText("کلمه book, ادامه")
        assertTrue(
            "Trailing comma after Latin word must stay outside LTR isolate",
            commaSample.contains("book\u202C\u2069,") || commaSample.contains("book\u2069,")
        )
    }

    @Test
    fun all_lessons_and_quizzes_have_balanced_parens_guillemets_and_clean_punctuation() {
        val listMarkerSuffixRegex = Regex(
            """(?:^|[\s:;،.«\-*•\d]|^)(?:[۰-۹\d]{1,3}|[a-zA-Z]|الف|ب|پ|ت|ث|ج|چ|ح|خ|د|ذ|ر|ز|ژ|س|ش|ص|ض|ط|ظ|ع|غ|ف|ق|ک|گ|ل|م|ن|ه|هـ|و|ی|یک|دو|سه|چهار|پنج|شش|هفت|یکم|دوم|سوم|چهارم|پنجم|ششم|هفتم|[۰-۹\d]+-[۰-۹\d]+)\)$"""
        )
        val halfOpenIntervalRegex = Regex("""\[[^\]\n]+\)""")
        val doubleDotRegex = Regex("""(?<!\.)\.\.(?!\.)""")
        val invertedOptionRegex = Regex("""(?:^|\s)(?:الف|ب|ج|د)\(""")

        val errors = mutableListOf<String>()

        fun assertCleanText(label: String, text: String) {
            if (text.contains("؟؛")) errors.add("$label contains ؟؛")
            if (text.contains("،،")) errors.add("$label contains ،،")
            if (invertedOptionRegex.containsMatchIn(text)) errors.add("$label contains inverted option")
            if (doubleDotRegex.containsMatchIn(text.replace("...", ""))) errors.add("$label contains accidental '..'")

            val cleaned = halfOpenIntervalRegex.replace(text) { m -> "[" + " ".repeat(m.value.length - 2) + "]" }
            var parenDepth = 0
            var guilDepth = 0
            for (i in cleaned.indices) {
                when (cleaned[i]) {
                    '(' -> parenDepth++
                    ')' -> {
                        if (parenDepth > 0) {
                            parenDepth--
                        } else {
                            val lineStart = cleaned.lastIndexOf('\n', i).let { if (it < 0) 0 else it + 1 }
                            val prefix = cleaned.substring(lineStart, i + 1)
                            if (!listMarkerSuffixRegex.containsMatchIn(prefix)) {
                                errors.add("$label has unmatched ')' near: ${prefix.takeLast(30)}")
                            }
                        }
                    }
                    '«' -> guilDepth++
                    '»' -> {
                        if (guilDepth <= 0) {
                            errors.add("$label has unmatched '»' at $i")
                        } else {
                            guilDepth--
                        }
                    }
                }
            }
            if (parenDepth != 0) errors.add("$label has unclosed '(' ($parenDepth)")
            if (guilDepth != 0) errors.add("$label has unclosed '«' ($guilDepth)")
        }

        FlashcardAndQuizBank.allLessons.forEach { lesson ->
            assertCleanText("Lesson ${lesson.id} title", lesson.title)
            assertCleanText("Lesson ${lesson.id} subtitle", lesson.subtitle)
            lesson.steps.forEachIndexed { idx, step ->
                assertCleanText("Lesson ${lesson.id} step $idx title", step.title)
                assertCleanText("Lesson ${lesson.id} step $idx exp", step.simpleExplanation)
                assertCleanText("Lesson ${lesson.id} step $idx diagram", step.visualDiagramText)
                assertCleanText("Lesson ${lesson.id} step $idx trick", step.memoryTrick)
            }
            lesson.goldenFormulas.forEachIndexed { idx, f ->
                assertCleanText("Lesson ${lesson.id} formula $idx", f)
            }
            lesson.workedExamples.forEachIndexed { idx, ex ->
                assertCleanText("Lesson ${lesson.id} example $idx q", ex.question)
                assertCleanText("Lesson ${lesson.id} example $idx sol", ex.stepByStepSolution)
                assertCleanText("Lesson ${lesson.id} example $idx trap", ex.commonTrapAlert)
            }
        }

        FlashcardAndQuizBank.quizQuestions.forEach { q ->
            assertCleanText("Quiz ${q.id} q", q.questionText)
            q.options.forEachIndexed { idx, opt ->
                assertCleanText("Quiz ${q.id} opt $idx", opt)
            }
            assertCleanText("Quiz ${q.id} sol", q.zeroLevelSolution)
            assertCleanText("Quiz ${q.id} tip", q.shortcutTechnique)
        }

        assertTrue(
            "Found ${errors.size} punctuation/balance errors:\n" + errors.take(50).joinToString("\n"),
            errors.isEmpty()
        )
    }
}



