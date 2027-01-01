package com.example.ui.calm

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.PrerequisiteGraphResolver
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import java.util.PriorityQueue
import java.util.concurrent.ConcurrentHashMap

/*
 * ترتیب درس‌ها در لایهٔ نمایش (بدون تغییر دادهٔ درسی):
 * ۱) ترتیب کتاب درسی: پایه (دهم ← یازدهم ← دوازدهم) ← فصل ← شمارهٔ درس ← نوع بخش ← ترتیب.
 * ۲) مرتب‌سازی توپولوژیک پایدار با پیش‌نیازهای صریح همان درس (PrerequisiteGraphResolver)؛
 *    یعنی اگر درسی پیش‌نیاز درس دیگری باشد، همیشه پیش از آن می‌آید و بقیه ترتیب کتاب را حفظ می‌کنند.
 * هیچ درسی حذف نمی‌شود؛ درس‌های دارای چرخه (در صورت وجود) به ترتیب کتاب در انتها حفظ می‌شوند.
 */

private val orderedCache = ConcurrentHashMap<String, List<ZeroLesson>>()

/** درس‌های یک درس (subject) به ترتیب کتاب درسی و با رعایت پیش‌نیازها. */
/** v78.2: the cached order of [subjectId] for the global catalog, or null (never sorts; safe on the UI thread). */
fun subjectLessonsInOrderIfCached(subjectId: String, allLessons: List<ZeroLesson>): List<ZeroLesson>? =
    if (FlashcardAndQuizBank.isGlobalCatalog(allLessons)) orderedCache[subjectId] else null

fun subjectLessonsInOrder(subjectId: String, allLessons: List<ZeroLesson>): List<ZeroLesson> {
    val global = FlashcardAndQuizBank.isGlobalCatalog(allLessons)
    if (global) orderedCache[subjectId]?.let { return it }
    val base = if (global) {
        FlashcardAndQuizBank.lessonsBySubjectSorted[subjectId].orEmpty()
    } else {
        allLessons.filter { it.normalizedSubjectId() == subjectId }.sortedWith(lessonTeachingOrder)
    }
    val result = topologicalTeachingOrder(base)
    if (global) orderedCache[subjectId] = result
    return result
}

/** مرتب‌سازی توپولوژیک پایدار (Kahn) با اولویت ترتیب کتاب. */
fun topologicalTeachingOrder(base: List<ZeroLesson>): List<ZeroLesson> {
    if (base.size < 2) return base
    val indexOf = HashMap<String, Int>(base.size * 2)
    base.forEachIndexed { i, l -> indexOf[l.id] = i }
    val inDegree = IntArray(base.size)
    val edges = Array(base.size) { ArrayList<Int>(1) }
    var anyEdge = false
    base.forEachIndexed { i, l ->
        val prereqs = runCatching { PrerequisiteGraphResolver.explicitPrerequisiteIdsFor(l.id) }.getOrDefault(emptyList())
        for (pid in prereqs) {
            val pi = indexOf[pid] ?: continue
            if (pi == i) continue
            edges[pi].add(i)
            inDegree[i]++
            anyEdge = true
        }
    }
    if (!anyEdge) return base
    val queue = PriorityQueue<Int>()
    for (i in base.indices) if (inDegree[i] == 0) queue.add(i)
    val out = ArrayList<ZeroLesson>(base.size)
    val placed = BooleanArray(base.size)
    while (queue.isNotEmpty()) {
        val i = queue.poll()!!
        if (placed[i]) continue
        placed[i] = true
        out.add(base[i])
        for (j in edges[i]) {
            inDegree[j]--
            if (inDegree[j] == 0) queue.add(j)
        }
    }
    // درس‌های باقی‌مانده (چرخه) به ترتیب کتاب حفظ می‌شوند تا هیچ محتوایی گم نشود.
    if (out.size < base.size) base.indices.filter { !placed[it] }.forEach { out.add(base[it]) }
    return out
}

/** پیش‌نیازهای صریح هنوز کامل‌نشدهٔ یک درس (برای راهنمای «اول این را بخوان»). */
fun pendingPrerequisites(
    lesson: ZeroLesson,
    isCompleted: (String) -> Boolean
): List<ZeroLesson> {
    val ids = runCatching { PrerequisiteGraphResolver.explicitPrerequisiteIdsFor(lesson.id) }.getOrDefault(emptyList())
    if (ids.isEmpty()) return emptyList()
    val byId = FlashcardAndQuizBank.lessonsByIdIfReady() // fast-startup: هرگز روی ترد UI نمی‌سازد
    return ids.mapNotNull { byId[it] }.filter { !isCompleted(it.id) }
}

/**
 * زنجیرهٔ پیش‌نیاز یک درس از ریشه تا خود درس (حداکثر [maxDepth] حلقه)،
 * با دنبال کردن اولین پیش‌نیاز صریح در هر مرحله.
 */
fun prerequisiteChain(lesson: ZeroLesson, maxDepth: Int = 5): List<ZeroLesson> {
    val byId = FlashcardAndQuizBank.lessonsByIdIfReady() // fast-startup: هرگز روی ترد UI نمی‌سازد
    val chain = ArrayList<ZeroLesson>()
    val seen = HashSet<String>()
    var current: ZeroLesson? = lesson
    var depth = 0
    while (current != null && depth <= maxDepth && seen.add(current.id)) {
        chain.add(current)
        val nextId = runCatching { PrerequisiteGraphResolver.explicitPrerequisiteIdsFor(current.id) }
            .getOrDefault(emptyList()).firstOrNull()
        current = nextId?.let { byId[it] }
        depth++
    }
    return chain.asReversed()
}
