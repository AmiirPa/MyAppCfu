package com.example.data.curriculum

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * قاعدهٔ «بدون تداخل» (کاربر، ۱۴۰۵/۰۹/۱۲): «یه جوری مطالب رو بنویس با مطالب قبلی تداخل نداشته باشه».
 * هر بار CI اجرا می‌شود این‌ها را رد می‌کند:
 *  - شناسهٔ تکراری در مسیر اصلی؛
 *  - دو درس مسیر اصلی که هر دو ادعا می‌کنند «درس N» همان کتاب‌اند (درس، پایه، پوشهٔ کتاب، شمارهٔ رسمی)؛
 *  - پوشهٔ تکراری: یک کتاب با دو شماره، یا یک شماره با دو عنوان؛
 *  - سؤال تکراری در بانک نهایی (شناسه یا [FlashcardAndQuizBank.quizIdentityKey])؛
 *  - پاسخ متناقض: یک سؤال (همان کلید) در دو منبع با گزینهٔ درست متفاوت.
 * درس «تکمیلی درس N» (BookIndex1406، sub > 0) ادعای خود درس کتاب را ندارد و فقط کنار آن می‌آید.
 */
class NoOverlapContentGuardTest {
    private val lessons = FlashcardAndQuizBank.allLessons

    /** شمارهٔ رسمی درس کتاب که این درس ادعا می‌کند خودش است (نمایه‌های کتاب‌محور)، یا null. */
    private fun claimedBookLesson(id: String): Int? {
        BookIndex1406.slot(id)?.let { return if (it.isBookLesson) it.lesson else null }
        val n = PhiloMathBookIndex1406.bookLessonNum(id)
            ?: ArabicBookIndex1406.bookLessonNum(id)
            ?: SocialBookIndex1406.bookLessonNum(id)
            ?: DiniEnglishBookIndex1406.bookLessonNum(id)
            ?: FarhangianBookIndex1406.bookLessonNum(id)
            ?: return null
        return n.takeIf { it in 1..98 }
    }

    @Test
    fun noDuplicateLessonIds() {
        val dups = lessons.groupingBy { it.id }.eachCount().filterValues { it > 1 }
        assertTrue("duplicate lesson ids in the main path: $dups", dups.isEmpty())
    }

    @Test
    fun noTwoMainPathLessonsClaimTheSameBookLesson() {
        val claims = lessons.mapNotNull { l ->
            claimedBookLesson(l.id)?.let { n -> listOf(l.normalizedSubjectId(), l.grade.name, l.chapterNumber.toString(), l.chapterTitle, n.toString()) to l.id }
        }
        val dups = claims.groupBy({ it.first }, { it.second }).filterValues { it.size > 1 }
        assertTrue(
            "two main-path lessons for the same book lesson (subject, grade, folder, title, number):\n" +
                dups.entries.take(30).joinToString("\n") { "${it.key} -> ${it.value}" },
            dups.isEmpty()
        )
    }

    @Test
    fun noDuplicateFolders() {
        val bySubject = lessons.groupBy { it.normalizedSubjectId() }
        val problems = ArrayList<String>()
        for ((sid, ls) in bySubject) {
            ls.groupBy { it.grade to it.chapterNumber }.forEach { (k, g) ->
                val titles = g.map { it.chapterTitle }.toSet()
                if (titles.size > 1) problems += "$sid ${k.first} folder ${k.second}: ${titles.size} titles $titles"
            }
            ls.groupBy { it.chapterTitle }.forEach { (t, g) ->
                val nums = g.map { it.grade to it.chapterNumber }.toSet()
                if (t.isNotBlank() && nums.size > 1) problems += "$sid «$t» appears as folders $nums"
            }
        }
        assertTrue("duplicate folders:\n" + problems.take(30).joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun finalQuizBankHasNoDuplicateIdsOrIdentityKeys() {
        val q = FlashcardAndQuizBank.quizQuestions
        val dupIds = q.groupingBy { it.id }.eachCount().filterValues { it > 1 }
        assertTrue("duplicate quiz ids: ${dupIds.keys.take(20)}", dupIds.isEmpty())
        val dupKeys = q.groupBy { FlashcardAndQuizBank.quizIdentityKey(it) }.filterValues { it.size > 1 }
        assertTrue("duplicate quiz identity keys: ${dupKeys.values.take(10).map { l -> l.map { it.id } }}", dupKeys.isEmpty())
    }

    @Test
    fun noQuestionHasConflictingAnswersAcrossSources() {
        val raw = FlashcardAndQuizBank.rawQuizQuestions.filter { it.correctOptionIndex in it.options.indices }
        fun norm(s: String) = s.replace('ي', 'ی').replace('ك', 'ک').replace('ى', 'ی').replace(Regex("""[\s\u200C\u0640،؛؟?.,:«»"()\-–—]+"""), " ").trim()
        val conflicts = raw.groupBy { FlashcardAndQuizBank.quizIdentityKey(it) }
            .filterValues { g -> g.map { norm(it.options[it.correctOptionIndex]) }.toSet().size > 1 }
        assertTrue(
            "same question with different correct answers in different sources:\n" +
                conflicts.values.take(15).joinToString("\n") { g -> g.joinToString(" | ") { "${it.id}=${it.options[it.correctOptionIndex]}" } },
            conflicts.isEmpty()
        )
        val ids = raw.groupBy { it.id }.filterValues { g -> g.map { FlashcardAndQuizBank.quizIdentityKey(it) }.toSet().size > 1 }
        assertTrue("one quiz id used for different questions: ${ids.keys.take(20)}", ids.isEmpty())
    }
}
