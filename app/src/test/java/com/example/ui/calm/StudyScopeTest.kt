package com.example.ui.calm

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.Grade
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.normalizedSubjectId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * «مسیر اصلی / آرشیو» فقط دسته‌بندی نمایشی است: هیچ درسی گم یا تکراری نمی‌شود.
 * گزارش نشان‌ها و تقسیم هر کتاب در build/reports/study-scope.txt نوشته می‌شود.
 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class StudyScopeTest {

    @Test
    fun split_keeps_every_lesson_and_writes_report() {
        val all = FlashcardAndQuizBank.allLessons
        val subjectIds = all.map { it.normalizedSubjectId() }.distinct()
        val sb = StringBuilder()
        for (sid in subjectIds.sortedBy { subjectGroupOf(it).ordinal }) {
            val meta = SubjectCatalog.getSubjectById(sid)
            val lessons = subjectLessonsInOrder(sid, all)
            sb.append("## ${meta.shortTitle} [$sid] — ${studyBadgesText(subjectStudyBadges(sid))}\n")
            for (b in buildBooks(sid, lessons, cacheable = false)) {
                val nonZero = b.lessons.filterNot { it.isFromZeroFoundation() }
                val (main, extra) = splitMainAndExtra(nonZero)
                assertEquals("book ${b.title} lost lessons", nonZero.size, main.size + extra.size)
                assertEquals(nonZero.map { it.id }.toSet(), (main + extra).map { it.id }.toSet())
                sb.append("  - ${b.title} (${b.grade}) — ${studyBadgesText(bookStudyBadges(sid, b.grade))}: main=${main.size} archive=${extra.size} zero=${b.lessons.size - nonZero.size}\n")
                extra.take(6).forEach { sb.append("      · archive: ${it.id} — ${it.title.take(70)}\n") }
            }
        }
        val out = File("build/reports/study-scope.txt")
        out.parentFile?.mkdirs()
        out.writeText(sb.toString())
    }

    /** نشان‌ها مطابق اطلاعیه‌های رسمی کنکور ۱۴۰۶ انسانی (شورای عالی آموزش‌وپرورش ۱۰ آذر ۱۴۰۵؛ سنجش ۱ و ۲۰ مهر ۱۴۰۵). */
    @Test
    fun badges_follow_official_1406_humanities_rules() {
        val k = StudyBadge.KONKOOR
        val r = StudyBadge.RECORDS
        val o = StudyBadge.OPTIONAL
        // یازدهم: دقیقاً شش درس اثر قطعی دارند.
        val grade11Records = listOf("dini", "farsi", "arabic", "english", "history", "sociology",
            "math", "fonoon", "geography", "philosophy", "psychology", "economics", "social_identity", "general_humanities")
            .filter { r in bookStudyBadges(it, Grade.G11) }
        assertEquals(setOf("dini", "farsi", "arabic", "english", "history", "sociology"), grade11Records.toSet())
        assertEquals(listOf(k, r), bookStudyBadges("arabic", Grade.G11))
        assertEquals(listOf(k, r), bookStudyBadges("history", Grade.G11))
        assertEquals(listOf(k, r), bookStudyBadges("sociology", Grade.G11))
        assertEquals(listOf(r), bookStudyBadges("farsi", Grade.G11))
        assertEquals(listOf(r), bookStudyBadges("dini", Grade.G11))
        assertEquals(listOf(r), bookStudyBadges("english", Grade.G11))
        assertEquals(listOf(k), bookStudyBadges("math", Grade.G11))
        assertEquals(listOf(k), bookStudyBadges("fonoon", Grade.G11))
        assertEquals(listOf(k), bookStudyBadges("geography", Grade.G11))
        assertEquals(listOf(k), bookStudyBadges("philosophy", Grade.G11))
        assertEquals(listOf(k), bookStudyBadges("psychology", Grade.G11))
        // دوازدهم: همهٔ نهایی‌ها قطعی؛ کتاب‌های تخصصی در آزمون اختصاصی هم هستند.
        for (sid in listOf("math", "fonoon", "arabic", "history", "geography", "sociology", "philosophy"))
            assertEquals(sid, listOf(k, r), bookStudyBadges(sid, Grade.G12))
        for (sid in listOf("farsi", "dini", "english", "general_humanities"))
            assertEquals(sid, listOf(r), bookStudyBadges(sid, Grade.G12))
        // دهم: فقط کتاب‌های منبع آزمون اختصاصی؛ عمومی‌های دهم اختیاری.
        assertEquals(listOf(k), bookStudyBadges("economics", Grade.G10))
        assertEquals(listOf(k), bookStudyBadges("philosophy", Grade.G10)) // منطق
        assertEquals(listOf(o), bookStudyBadges("farsi", Grade.G10))
        assertEquals(listOf(o), bookStudyBadges("social_identity", Grade.G12))
        assertEquals(listOf(o), bookStudyBadges("math", Grade.SUB_ZERO))
        // فرهنگیان گروه خودش را دارد، نه «اختیاری».
        assertEquals(listOf(StudyBadge.FARHANGIAN), subjectStudyBadges("farhangian"))
        assertEquals("آزمون فرهنگیان", StudyBadge.FARHANGIAN.label)
        // سطح درس
        assertEquals(listOf(k, r), subjectStudyBadges("math"))
        assertEquals(listOf(r), subjectStudyBadges("farsi"))
        assertEquals(listOf(k), subjectStudyBadges("psychology"))
        assertEquals(listOf(k), subjectStudyBadges("economics"))
        assertTrue(countsInKonkoor1406("dini"))
        assertTrue(!countsInKonkoor1406("social_identity"))
        // هر کتاب دست‌کم یک نشان دارد و «اختیاری» هرگز کنار نشان دیگری نمی‌آید.
        for (sid in FlashcardAndQuizBank.allLessons.map { it.normalizedSubjectId() }.distinct())
            for (g in Grade.entries) {
                val b = bookStudyBadges(sid, g)
                assertTrue("$sid $g", b.isNotEmpty() && (o !in b || b.size == 1))
            }
    }
}
