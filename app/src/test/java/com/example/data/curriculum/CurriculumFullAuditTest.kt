package com.example.data.curriculum

import org.junit.Test
import java.io.File

class CurriculumFullAuditTest {

    @Test
    fun fullAudit() {
        val sb = StringBuilder()
        val lessons = FlashcardAndQuizBank.allLessons
        val lessonById = FlashcardAndQuizBank.lessonsById
        val catalogIds = SubjectCatalog.subjects.map { it.id }.toSet()

        sb.appendLine("=== SUMMARY ===")
        sb.appendLine("Total lessons: ${lessons.size}")
        sb.appendLine("Total flashcards: ${FlashcardAndQuizBank.flashcards.size}")
        sb.appendLine("Total quizQuestions: ${FlashcardAndQuizBank.quizQuestions.size}")

        // 1. Unknown subjects or alias subjectIds
        val badSubjects = lessons.filter { it.normalizedSubjectId() !in catalogIds }
        sb.appendLine("\n=== 1. UNKNOWN SUBJECTS (${badSubjects.size}) ===")
        badSubjects.forEach { sb.appendLine("  ${it.id} -> raw=${it.subjectId}, norm=${it.normalizedSubjectId()} | ${it.title}") }

        // 2. Lessons falling into default folder 4 "مباحث تکمیلی کتاب درسی و جمع‌بندی کنکور ۱۴۰۶"
        val defaultFolder = lessons.filter { "مباحث تکمیلی کتاب درسی و جمع‌بندی کنکور ۱۴۰۶" in it.chapterTitle }
        sb.appendLine("\n=== 2. DEFAULT FALLBACK FOLDER LESSONS (${defaultFolder.size}) ===")
        defaultFolder.forEach {
            sb.appendLine("  [${it.normalizedSubjectId()}] ${it.id} | grade=${it.grade} | badge=${it.levelBadge} | title=${it.title.take(80)}")
        }

        // 3. Folder vs Grade mismatches
        sb.appendLine("\n=== 3. FOLDER GRADE VS HIERARCHY GRADE MISMATCHES ===")
        var mismatchCount = 0
        lessons.forEach { l ->
            val sid = l.normalizedSubjectId()
            val fNum = l.chapterNumber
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
                mismatchCount++
                sb.appendLine("  [$sid] ${l.id}: actualGrade=$g, folder=($fNum: ${fTitle.take(45)}), badge=${l.levelBadge.take(30)}, title=${l.title.take(65)}")
            }
        }
        sb.appendLine("  Total folder-grade mismatches: $mismatchCount")

        // 4. Cross-subject keyword contamination scan
        sb.appendLine("\n=== 4. CROSS-SUBJECT CONTAMINATION HITS ===")
        val crossChecks = listOf(
            "geography" to listOf("هخامنشیان", "سلوکیان", "اشکانیان", "ساسانیان", "صفویه", "قاجاریه", "سلجوقی", "غزنوی", "سامانی", "عباسیان", "امویان", "خوارزمشاه", "تیموریان", "زندیه", "افشاریه", "مادها", "ساتراپ", "شهربی", "ملوک‌الطوایفی", "مجلس مهستان", "مشروطه", "ترکمانچای", "ترکمنچای", "عهدنامه گلستان"),
            "economics" to listOf("هخامنشیان", "ساسانیان", "اشکانیان", "شرطی‌سازی کلاسیک", "ژان پیاژه", "اریکسون", "قیاس اقترانی", "اصالت وجود", "ملاصدرا"),
            "psychology" to listOf("هخامنشیان", "ساسانیان", "قیاس اقترانی", "اصالت وجود", "عرض جغرافیایی", "نصف‌النهار", "تورم ریشه", "تولید ناخالص"),
            "sociology" to listOf("مشتق", "رادیکال", "انتگرال", "بیتی عروضی", "تقطیع هجایی", "شرطی‌سازی کنشی", "تداخل پیش‌گستر"),
            "history" to listOf("عرض جغرافیایی", "نصف‌النهار مبدا", "تورم و رکود", "منحنی عرضه و تقاضا", "تقویت منفی"),
            "math" to listOf("هخامنشیان", "ساسانیان", "مفعول مطلق", "بیتی عروضی", "تلمیح", "ایهام"),
            "dini" to listOf("هخامنشیان", "قاجاریه", "پهلوی", "اریکسون", "پیاژه", "عرض جغرافیایی"),
            "english" to listOf("مفعول مطلق", "هخامنشیان", "ساسانیان", "اصالت وجود"),
            "arabic" to listOf("هخامنشیان", "ساسانیان", "شرطی‌سازی", "اریکسون", "عرض جغرافیایی"),
            "philosophy" to listOf("هخامنشیان", "ساسانیان", "صفویه", "عرض جغرافیایی", "نصف‌النهار", "منحنی تقاضا"),
            "general_humanities" to listOf("هخامنشیان", "ساسانیان", "صفویه", "مشتق", "تقطیع هجایی"),
            "social_identity" to listOf("هخامنشیان", "ساسانیان", "عرض جغرافیایی", "بیتی عروضی")
        )
        crossChecks.forEach { (subj, kws) ->
            lessons.filter { it.normalizedSubjectId() == subj }.forEach { l ->
                val allText = buildString {
                    append(l.title).append('\n').append(l.subtitle).append('\n').append(l.whyStudentsStruggle).append('\n')
                    l.steps.forEach { st -> append(st.title).append('\n').append(st.simpleExplanation).append('\n').append(st.visualDiagramText).append('\n').append(st.memoryTrick).append('\n') }
                    l.goldenFormulas.forEach { append(it).append('\n') }
                    l.workedExamples.forEach { append(it.question).append('\n').append(it.stepByStepSolution).append('\n').append(it.commonTrapAlert).append('\n') }
                    append(l.miniCheck.question).append('\n').append(l.miniCheck.explanation)
                }
                val hits = kws.filter { it in allText }
                if (hits.isNotEmpty()) {
                    sb.appendLine("  [$subj] ${l.id} (${l.title.take(50)}) -> hits=$hits")
                }
            }
        }

        // 5. MiniCheck & Quiz structural/factual checks
        sb.appendLine("\n=== 5. MINICHECK & QUIZ ANOMALIES ===")
        var mcIssues = 0
        lessons.forEach { l ->
            val mc = l.miniCheck
            val issues = mutableListOf<String>()
            if (mc.question.isBlank()) issues.add("blank_q")
            if (mc.options.size < 4) issues.add("opts<4(${mc.options.size})")
            if (mc.correctIndex !in mc.options.indices) issues.add("bad_idx(${mc.correctIndex})")
            if (mc.options.distinct().size != mc.options.size) issues.add("dup_opts")
            if (mc.options.any { it.isBlank() }) issues.add("blank_opt")
            if (mc.explanation.isBlank()) issues.add("blank_exp")
            // Check if explanation explicitly claims a positive correct option number that conflicts with correctIndex
            val expOptMatch = Regex("""(?:پاسخ(?:\s+درست|\s+صحیح)?\s*[:،]?\s*گزینه[‌ ]+([۱۲۳۴1-4])(?![۰-۹0-9])|گزینه[‌ ]+([۱۲۳۴1-4])(?![۰-۹0-9])\s+(?:درست|صحیح)\s+است)""").find(mc.explanation)
            if (expOptMatch != null) {
                val digitStr = expOptMatch.groupValues[1].ifEmpty { expOptMatch.groupValues[2] }
                val claimed = when (digitStr) {
                    "۱", "1" -> 0; "۲", "2" -> 1; "۳", "3" -> 2; "۴", "4" -> 3; else -> -1
                }
                if (claimed >= 0 && claimed != mc.correctIndex) {
                    issues.add("exp_claims_opt_${claimed + 1}_but_idx_${mc.correctIndex}")
                }
            }
            if (issues.isNotEmpty()) {
                mcIssues++
                sb.appendLine("  MC [${l.normalizedSubjectId()}] ${l.id}: $issues | q=${mc.question.take(60)} | exp=${mc.explanation.take(70)}")
            }
        }
        sb.appendLine("  Total MiniCheck issues: $mcIssues")

        var qIssues = 0
        FlashcardAndQuizBank.quizQuestions.forEach { q ->
            val issues = mutableListOf<String>()
            if (q.questionText.isBlank()) issues.add("blank_q")
            if (q.options.size < 4) issues.add("opts<4(${q.options.size})")
            if (q.correctOptionIndex !in q.options.indices) issues.add("bad_idx(${q.correctOptionIndex})")
            if (q.options.distinct().size != q.options.size) issues.add("dup_opts")
            if (q.options.any { it.isBlank() }) issues.add("blank_opt")
            if (SubjectCatalog.getSubjectById(q.subjectId).id == "unknown") issues.add("unknown_subj(${q.subjectId})")
            if (issues.isNotEmpty()) {
                qIssues++
                sb.appendLine("  QUIZ ${q.id} (${q.subjectId}): $issues | q=${q.questionText.take(60)}")
            }
        }
        sb.appendLine("  Total QuizQuestion issues: $qIssues")

        // 6. KonkoorPastExamsArchive structural checks
        sb.appendLine("\n=== 6. PAST EXAMS CHECKS ===")
        val allPapers = KonkoorPastExamsArchive.getAllExamPapers()
        var examIssues = 0
        allPapers.forEach { paper ->
            paper.questions.forEach { eq ->
                val issues = mutableListOf<String>()
                if (eq.questionText.isBlank()) issues.add("blank_q")
                if (eq.options.size < 4) issues.add("opts<4(${eq.options.size})")
                if (eq.correctOptionIndex !in eq.options.indices) issues.add("bad_idx(${eq.correctOptionIndex})")
                if (eq.options.distinct().size != eq.options.size) issues.add("dup_opts")
                if (issues.isNotEmpty()) {
                    examIssues++
                    sb.appendLine("  EXAM ${paper.id}/${eq.id} (${eq.subjectId}/${eq.difficultyTag}): $issues")
                }
            }
        }
        sb.appendLine("  Total Exam issues: $examIssues (across ${allPapers.size} papers)")

        // 7. Suspicious/placeholder text scan
        sb.appendLine("\n=== 7. PLACEHOLDER / CORRUPTED / WEIRD TEXT ===")
        val weirdPatterns = listOf(
            "چاپ جاری", "چاپ کنونی", "چاپ تازه", "چاپ قدیم",
            "پاسخ در کتاب نیست", "در فایل پیوست", "PDF", "pdf",
            "TODO", "FIXME", "undefined", "می‌خارم", "قرهقوم",
            "با توجه به تصویر زیر", "شکل صفحه"
        )
        val weirdHits = mutableMapOf<String, Int>()
        val weirdExamples = mutableMapOf<String, MutableList<String>>()
        lessons.forEach { l ->
            val full = l.title + " " + l.subtitle + " " + l.whyStudentsStruggle + " " +
                l.steps.joinToString(" ") { it.title + " " + it.simpleExplanation + " " + it.visualDiagramText + " " + it.memoryTrick } + " " +
                l.goldenFormulas.joinToString(" ") + " " +
                l.workedExamples.joinToString(" ") { it.question + " " + it.stepByStepSolution + " " + it.commonTrapAlert } + " " +
                l.miniCheck.question + " " + l.miniCheck.options.joinToString(" ") + " " + l.miniCheck.explanation
            weirdPatterns.forEach { p ->
                if (p in full) {
                    weirdHits[p] = (weirdHits[p] ?: 0) + 1
                    val list = weirdExamples.getOrPut(p) { mutableListOf() }
                    if (list.size < 8) list.add("${l.id}(${l.normalizedSubjectId()})")
                }
            }
        }
        weirdHits.forEach { (p, count) ->
            sb.appendLine("  Pattern '$p': $count lessons -> sample: ${weirdExamples[p]}")
        }

        // 8. Learning paths integrity
        sb.appendLine("\n=== 8. LEARNING PATHS INTEGRITY ===")
        listOf(
            "Elem" to LearningPathElementary1406.steps,
            "Middle" to LearningPathMiddle1406.steps,
            "High1406" to LearningPath1406.steps
        ).forEach { (name, steps) ->
            val missingIds = steps.flatMap { it.lessonIds }.filter { it !in lessonById }
            val missingChecks = steps.map { it.checkLessonId }.filter { it.isNotBlank() && it !in lessonById }
            val gaps = steps.filter { it.status == LearningPathStatus.GAP }
            val gradesInSteps = steps.map { st ->
                val gs = st.lessonIds.mapNotNull { lessonById[it]?.grade }.distinct()
                st.stepNumber to "${st.title} -> grades=$gs (${st.lessonIds.size} lessons)"
            }
            sb.appendLine("  Path $name: ${steps.size} steps, ${gaps.size} GAPs, missingLessonIds=${missingIds.size} $missingIds, missingChecks=$missingChecks")
            gradesInSteps.forEach { (num, desc) -> sb.appendLine("    Step $num: $desc") }
        }

        // 9. Duplicate titles within same subject
        sb.appendLine("\n=== 9. DUPLICATE TITLES OR ID PREFIX CONFUSIONS ===")
        val bySubj = lessons.groupBy { it.normalizedSubjectId() }
        bySubj.forEach { (sid, list) ->
            val folders = list.groupBy { it.chapterNumber to it.chapterTitle }
            sb.appendLine("  Subject '$sid': ${list.size} lessons in ${folders.size} folders:")
            folders.toList().sortedBy { it.first.first }.forEach { (f, ls) ->
                val gs = ls.map { it.grade }.distinct().sortedBy { it.number }
                sb.appendLine("    Folder(${f.first}): ${f.second} -> ${ls.size} lessons, grades=$gs")
            }
        }

        val outFile = File("build/curriculum_audit_report.txt")
        outFile.parentFile?.mkdirs()
        outFile.writeText(sb.toString())
        println("AUDIT_REPORT_WRITTEN: ${outFile.absolutePath} (${sb.length} chars)")
    }

    @Test
    fun deepContentCompletenessAudit() {
        val sb = StringBuilder()
        val lessons = FlashcardAndQuizBank.allLessons
        val flashcards = FlashcardAndQuizBank.flashcards
        val quizzes = FlashcardAndQuizBank.quizQuestions

        sb.appendLine("=== 1. SUBJECT x GRADE MATRIX + FLASHCARDS + QUIZZES ===")
        val fcBySubj = flashcards.groupBy { SubjectCatalog.getSubjectById(it.subjectId).id }
        val qBySubj = quizzes.groupBy { SubjectCatalog.getSubjectById(it.subjectId).id }
        val lessonsBySubj = lessons.groupBy { it.normalizedSubjectId() }
        SubjectCatalog.subjects.forEach { subj ->
            val ls = lessonsBySubj[subj.id].orEmpty()
            val byGrade = ls.groupBy { it.grade }.entries
                .sortedBy { it.key.number }
                .joinToString(", ") { "${it.key.name}:${it.value.size}" }
            val fcCount = fcBySubj[subj.id]?.size ?: 0
            val qCount = qBySubj[subj.id]?.size ?: 0
            sb.appendLine("  [${subj.id}] (${subj.shortTitle}): lessons=${ls.size}, flashcards=$fcCount, quizzes=$qCount | grades={$byGrade}")
        }

        sb.appendLine("\n=== 2. THIN / INCOMPLETE LESSONS SCAN ===")
        val fewSteps = mutableListOf<ZeroLesson>()
        val noExamples = mutableListOf<ZeroLesson>()
        val noFormulas = mutableListOf<ZeroLesson>()
        val shortExplain = mutableListOf<ZeroLesson>()
        val blankDiagram = mutableListOf<ZeroLesson>()
        val blankTrick = mutableListOf<ZeroLesson>()
        val blankStruggle = mutableListOf<ZeroLesson>()
        val shortMiniExp = mutableListOf<ZeroLesson>()
        val emptyKeyPoints = mutableListOf<ZeroLesson>()
        val emptyTraps = mutableListOf<ZeroLesson>()

        lessons.forEach { l ->
            if (l.steps.size < 2) fewSteps.add(l)
            if (l.workedExamples.isEmpty()) noExamples.add(l)
            if (l.goldenFormulas.isEmpty()) noFormulas.add(l)
            val totalExp = l.steps.sumOf { it.simpleExplanation.trim().length }
            if (totalExp < 260) shortExplain.add(l)
            if (l.steps.any { it.visualDiagramText.isBlank() }) blankDiagram.add(l)
            if (l.steps.any { it.memoryTrick.isBlank() }) blankTrick.add(l)
            if (l.whyStudentsStruggle.isBlank()) blankStruggle.add(l)
            if (l.miniCheck.explanation.trim().length < 25) shortMiniExp.add(l)
            if (l.keyPoints.isEmpty()) emptyKeyPoints.add(l)
            if (l.examTraps.isEmpty()) emptyTraps.add(l)
        }
        sb.appendLine("  Total lessons: ${lessons.size}")
        sb.appendLine("  steps.size < 2: ${fewSteps.size} -> ${fewSteps.take(25).map { "${it.normalizedSubjectId()}:${it.id}(${it.steps.size})" }}")
        sb.appendLine("  workedExamples empty: ${noExamples.size} -> ${noExamples.take(25).map { "${it.normalizedSubjectId()}:${it.id}" }}")
        sb.appendLine("  goldenFormulas empty: ${noFormulas.size} -> ${noFormulas.take(25).map { "${it.normalizedSubjectId()}:${it.id}" }}")
        sb.appendLine("  totalExplanation < 260 chars: ${shortExplain.size} -> ${shortExplain.take(30).map { "${it.normalizedSubjectId()}:${it.id}(${it.steps.sumOf { s -> s.simpleExplanation.trim().length }})" }}")
        sb.appendLine("  any step blank visualDiagramText: ${blankDiagram.size} -> ${blankDiagram.take(20).map { "${it.normalizedSubjectId()}:${it.id}" }}")
        sb.appendLine("  any step blank memoryTrick: ${blankTrick.size} -> ${blankTrick.take(20).map { "${it.normalizedSubjectId()}:${it.id}" }}")
        sb.appendLine("  blank whyStudentsStruggle: ${blankStruggle.size} -> ${blankStruggle.take(20).map { "${it.normalizedSubjectId()}:${it.id}" }}")
        sb.appendLine("  short miniCheck.explanation (<25): ${shortMiniExp.size} -> ${shortMiniExp.take(20).map { "${it.normalizedSubjectId()}:${it.id}" }}")
        sb.appendLine("  raw empty keyPoints: ${emptyKeyPoints.size}, raw empty examTraps: ${emptyTraps.size}")

        sb.appendLine("\n=== 3. LEARNING PATHS GAPS & UNCOVERED LESSONS ===")
        val elemIds = LearningPathElementary1406.steps.flatMap { it.lessonIds }.toSet()
        val midIds = LearningPathMiddle1406.steps.flatMap { it.lessonIds }.toSet()
        val highIds = LearningPath1406.steps.flatMap { it.lessonIds }.toSet()
        val allPathIds = elemIds + midIds + highIds
        sb.appendLine("  Elem steps=${LearningPathElementary1406.steps.size} (GAPs=${LearningPathElementary1406.steps.count { it.status == LearningPathStatus.GAP }}), uniqueLessons=${elemIds.size}")
        sb.appendLine("  Mid  steps=${LearningPathMiddle1406.steps.size} (GAPs=${LearningPathMiddle1406.steps.count { it.status == LearningPathStatus.GAP }}), uniqueLessons=${midIds.size}")
        sb.appendLine("  High steps=${LearningPath1406.steps.size} (GAPs=${LearningPath1406.steps.count { it.status == LearningPathStatus.GAP }}), uniqueLessons=${highIds.size}")
        val notInPath = lessons.filter { it.id !in allPathIds }
        sb.appendLine("  Lessons NOT in any learning path: ${notInPath.size}")
        notInPath.groupBy { it.normalizedSubjectId() to it.grade }.entries
            .sortedByDescending { it.value.size }
            .take(25)
            .forEach { (k, v) -> sb.appendLine("    ${k.first} / ${k.second}: ${v.size} lessons (e.g. ${v.take(3).map { it.id }})") }

        sb.appendLine("\n=== 4. KONKOOR PAST EXAMS DEPTH (1398..1405) ===")
        val allPapers = KonkoorPastExamsArchive.getAllExamPapers()
        sb.appendLine("  Total papers: ${allPapers.size}")
        (1398..1405).forEach { yr ->
            val papers = allPapers.filter { it.year == yr && !it.isFarhangianSpecial }
            val byS = papers.flatMap { it.questions }.groupBy { SubjectCatalog.getSubjectById(it.subjectId).id }
                .entries.sortedBy { it.value.size }.joinToString(", ") { "${it.key}:${it.value.size}" }
            sb.appendLine("  Konkoor $yr (${papers.size} papers, ${papers.sumOf { it.questions.size }} Qs): $byS")
        }
        allPapers.filter { it.isFarhangianSpecial }.forEach { p ->
            sb.appendLine("  Farhangian ${p.year} (${p.id}): ${p.questions.size} Qs")
        }

        sb.appendLine("\n=== 5. NAHAEE BOOKLETS & DESCRIPTIVE DEPTH ===")
        val booklets = NahaeeExamsAndTarmimArchive.fullExamBooklets
        sb.appendLine("  Total booklets: ${booklets.size}")
        val thinBooklets = booklets.filter { it.sheetRows.size < 6 }
        sb.appendLine("  Booklets with < 6 rows: ${thinBooklets.size}")
        thinBooklets.groupBy { it.sheetRows.size }.entries.sortedBy { it.key }.forEach { (cnt, list) ->
            sb.appendLine("    rows=$cnt: ${list.size} booklets (sample: ${list.take(8).map { "${it.id}(${it.subjectTitle})" }})")
        }
        val allDesc = NahaeeExamsAndTarmimArchive.getAllNahaeeQuestions()
        sb.appendLine("  Total descriptive Qs: ${allDesc.size}")
        allDesc.groupBy { it.gradeLevel to SubjectCatalog.getSubjectById(it.subjectId).id }
            .entries.sortedBy { it.value.size }.take(25)
            .forEach { (k, v) -> sb.appendLine("    Desc ${k.first} / ${k.second}: ${v.size} Qs") }

        sb.appendLine("\n=== 6. NIGHT-BEFORE & BAREM & TEXTBOOK PDF COVERAGE ===")
        val thinNight = NahaeeExamsAndTarmimArchive.nightBeforeSummaries.filter {
            it.guaranteedQuestionTypes.size < 3 || it.goldenFormulaOrKeywords.length < 40 || it.nightBeforeChecklist.length < 40
        }
        sb.appendLine("  Thin night-before summaries: ${thinNight.size} -> ${thinNight.map { "${it.subjectTitle}(q=${it.guaranteedQuestionTypes.size},k=${it.goldenFormulaOrKeywords.length},c=${it.nightBeforeChecklist.length})" }}")
        val pdfBySubj = com.example.ui.components.TextbookPdfCatalog.allBooks.groupBy { SubjectCatalog.getSubjectById(it.subjectId).id }
        SubjectCatalog.subjects.forEach { s ->
            val cnt = pdfBySubj[s.id]?.size ?: 0
            if (cnt == 0) sb.appendLine("  NO Textbook PDF entry for subject: ${s.id} (${s.shortTitle})")
        }

        val outFile = File("build/content_completeness_report.txt")
        outFile.parentFile?.mkdirs()
        outFile.writeText(sb.toString())
        println("COMPLETENESS_REPORT_WRITTEN: ${outFile.absolutePath}")
        println(sb.toString())
    }
}
