package com.example.data.curriculum

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * پوشش عمق گام‌ها برای پایه‌های دهم تا دوازدهم و درس‌های بی‌پایه (تکمیلی، تمرینی، فرهنگیان، روش مطالعه، هوش و…).
 * بیرون از این دامنه: پایه‌های اول تا نهم و «پایه از صفر» (مسیرهای صفر)، که آزمون‌های خودشان را دارند.
 *
 * هر گامِ درون دامنه یا باید عمق داشته باشد یا در فهرست موقت `depth_coverage_exclusions.tsv` بیاید.
 * فهرست فقط کوچک می‌شود (گام تازهٔ بی‌عمق نمی‌تواند به آن اضافه شود مگر آگاهانه)؛ مدخل‌های کهنه گزارش می‌شوند.
 * هدف: فهرست خالی (۱۰۰٪). گزارش کامل در app/build/reports/depth-coverage.tsv نوشته می‌شود.
 */
class LessonStepDepthCoverageTest {

    // gen-practice-04/05 = تمرین‌های Prospect 3 (پایهٔ نهم). شناسه‌ها «gen-practice-04-prospect3-…» اند؛ «$» قدیمی هیچ‌وقت با آن‌ها جور نمی‌شد.
    private val elemId = Regex("^(elem[1-6]|mid[7-9]|found1406-|gen-practice-0[45]-prospect3-)")
    private val zeroId = Regex("(^|[-_])(z\\d|zero|0[0-9]?-paye)|^far0-|^arozero|^geo0|^hist0|^ar0|^arabic0|^math1-[zr]\\d|^logic-z|^econ-z|^psych-z|^phil-z|^soc-z|^en1406-00|^dini0|^adab0")
    private val zeroBadge = Regex("پایه از صفر|منفی صفر|زیر صفر|زیرِ صفر|سطح صفر|شروع از صفر")

    private fun owner(l: ZeroLesson): String = when {
        // پایه‌های ۱ تا ۹ بیرون از دامنه‌اند (بالای فایل)؛ از cb0d7c67 آن‌ها در فهرست اصلی هم هستند، پس با پایه شناخته می‌شوند
        l.grade.number in 1..9 || elemId.containsMatchIn(l.id) -> "elem"
        zeroId.containsMatchIn(l.id) || zeroBadge.containsMatchIn(l.levelBadge) -> "zero"
        else -> "depth"
    }

    private data class Row(val lessonId: String, val title: String, val owner: String, val hasDepth: Boolean)

    private fun rows(): List<Row> = FlashcardAndQuizBank.allLessons.flatMap { l ->
        val keys = LessonStepDepth1406.depth[l.id]?.keys?.map { LessonStepDepth1406.titleKey(it) }?.toSet().orEmpty()
        val o = owner(l)
        l.steps.map { Row(l.id, LessonStepDepth1406.titleKey(it.title), o, LessonStepDepth1406.titleKey(it.title) in keys) }
    }

    private fun exclusions(): Set<Pair<String, String>> {
        val text = javaClass.classLoader!!.getResource("depth_coverage_exclusions.tsv")?.readText(Charsets.UTF_8).orEmpty()
        return text.lineSequence().filter { it.isNotBlank() && !it.startsWith("#") }
            .map { it.split('\t', limit = 2).let { p -> p[0] to LessonStepDepth1406.titleKey(p[1]) } }.toSet()
    }

    @Test
    fun everyInScopeStepHasDepthOrIsListed() {
        val all = rows()
        val scope = all.filter { it.owner == "depth" }
        val ex = exclusions()
        val missing = scope.filter { !it.hasDepth && (it.lessonId to it.title) !in ex }
        val done = scope.count { it.hasDepth }
        File("build/reports").mkdirs()
        File("build/reports/depth-coverage.tsv").writeText(
            "lessonId\ttitle\towner\thasDepth\n" + all.joinToString("\n") { "${it.lessonId}\t${it.title}\t${it.owner}\t${if (it.hasDepth) 1 else 0}" }
        )
        println("depth coverage (grades 10–12 + non-grade): $done/${scope.size} = ${"%.1f".format(100.0 * done / scope.size)}%; listed as pending: ${ex.size}")
        assertTrue(
            "${missing.size} in-scope steps lack depth and are not in depth_coverage_exclusions.tsv, e.g. " +
                missing.take(10).joinToString { "${it.lessonId} «${it.title}»" },
            missing.isEmpty()
        )
    }

    /**
     * گام‌هایی که عمق گرفته‌اند ولی هنوز در فهرست مانده‌اند فقط گزارش می‌شوند (نه شکست)، تا ادغام کار عامل‌های دیگر
     * (که ممکن است گامی از این فهرست را پوشش دهد) سبز بماند؛ هر PR عمقِ این دامنه فهرست را با coverage_audit.py بازسازی می‌کند.
     */
    @Test
    fun reportStaleExclusions() {
        val scope = rows().filter { it.owner == "depth" }.associateBy { it.lessonId to it.title }
        val stale = exclusions().filter { k -> scope[k]?.hasDepth ?: true }
        if (stale.isNotEmpty()) println("depth_coverage_exclusions.tsv: ${stale.size} stale entries (already have depth or left scope): " +
            stale.take(10).joinToString { "${it.first} «${it.second}»" })
    }
}
