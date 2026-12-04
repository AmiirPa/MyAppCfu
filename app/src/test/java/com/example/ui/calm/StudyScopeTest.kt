package com.example.ui.calm

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.normalizedSubjectId
import org.junit.Assert.assertEquals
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
            sb.append("## ${meta.shortTitle} [$sid] — ${subjectStudyBadge(sid).label}\n")
            for (b in buildBooks(sid, lessons, cacheable = false)) {
                val nonZero = b.lessons.filterNot { it.isFromZeroFoundation() }
                val (main, extra) = splitMainAndExtra(nonZero)
                assertEquals("book ${b.title} lost lessons", nonZero.size, main.size + extra.size)
                assertEquals(nonZero.map { it.id }.toSet(), (main + extra).map { it.id }.toSet())
                sb.append("  - ${b.title} (${b.grade}) — ${bookStudyBadge(sid, b.grade).label}: main=${main.size} archive=${extra.size} zero=${b.lessons.size - nonZero.size}\n")
                extra.take(6).forEach { sb.append("      · archive: ${it.id} — ${it.title.take(70)}\n") }
            }
        }
        val out = File("build/reports/study-scope.txt")
        out.parentFile?.mkdirs()
        out.writeText(sb.toString())
    }
}
