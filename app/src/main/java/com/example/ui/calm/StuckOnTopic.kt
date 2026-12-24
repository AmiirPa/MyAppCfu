package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.Grade
import com.example.data.curriculum.PrerequisiteGraphResolver
import com.example.data.curriculum.QuizQuestionItem
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/*
 * «در این مبحث مشکل دارم / پیش‌نیازها»
 * ------------------------------------
 * زنجیرهٔ کامل پیش‌نیاز هر درس (از پایه‌ها و درس‌های قبلی) به‌صورت بازگشتی با
 * PrerequisiteGraphResolver ساخته می‌شود. درس‌های شروع مسیر (مثل درس ۱ فارسی اول)
 * و درس‌های مستقل بدون پیش‌نیاز، فهرست خالی برمی‌گردانند و هرگز صرفاً «درس قبلی فهرست»
 * یا بسته‌های زیرِصفر کنکوری برای پایه‌های اول تا نهم نمایش داده نمی‌شوند.
 */

/** یک گره از زنجیرهٔ پیش‌نیاز؛ [depth] ۱ یعنی پیش‌نیاز مستقیم. */
data class PrereqNode(val lesson: ZeroLesson, val depth: Int, val note: String)

object StuckResolver {
    private val directCache = ConcurrentHashMap<String, List<Pair<ZeroLesson, String>>>()

    /** پیش‌نیازهای مستقیم: فقط پیوندهای واقعی و هم‌تراز از گراف پیش‌نیاز. */
    fun directLinks(lesson: ZeroLesson, allLessons: List<ZeroLesson>): List<Pair<ZeroLesson, String>> {
        val global = FlashcardAndQuizBank.isGlobalCatalog(allLessons)
        if (global) directCache[lesson.id]?.let { return it }
        val byId = if (global) FlashcardAndQuizBank.lessonsById else allLessons.associateBy { it.id }
        val isSchoolGrade = lesson.grade.number in Grade.G1.number..Grade.G9.number
        val result = runCatching { PrerequisiteGraphResolver.resolve(lesson, allLessons) }
            .getOrDefault(emptyList())
            .mapNotNull { link -> byId[link.prerequisiteLessonId]?.let { it to link.note } }
            .filter { (prereq, _) ->
                prereq.id != lesson.id &&
                    prereq.grade.number <= lesson.grade.number &&
                    !(isSchoolGrade && prereq.grade == Grade.SUB_ZERO)
            }
        if (global) directCache[lesson.id] = result
        return result
    }

    /** آیا برای این درس دست‌کم یک پیوند پیش‌نیاز واقعی در گراف وجود دارد؟ */
    fun hasAnyLink(lesson: ZeroLesson, allLessons: List<ZeroLesson>): Boolean =
        directLinks(lesson, allLessons).isNotEmpty()

    /**
     * زنجیرهٔ بازگشتی پیش‌نیاز (پیمایش سطحی تا [maxDepth])، مرتب‌شده به ترتیب پیشنهادی مرور:
     * عمیق‌ترین پیش‌نیاز اول، و در هر عمق به ترتیب کتاب.
     */
    fun chain(lesson: ZeroLesson, allLessons: List<ZeroLesson>, maxDepth: Int = 4, maxNodes: Int = 24): List<PrereqNode> {
        val seen = HashMap<String, PrereqNode>()
        var frontier = listOf(lesson)
        var depth = 1
        while (frontier.isNotEmpty() && depth <= maxDepth && seen.size < maxNodes) {
            val next = ArrayList<ZeroLesson>()
            for (l in frontier) {
                for ((p, note) in directLinks(l, allLessons)) {
                    if (p.id == lesson.id || seen.containsKey(p.id)) continue
                    seen[p.id] = PrereqNode(p, depth, note)
                    next.add(p)
                    if (seen.size >= maxNodes) break
                }
                if (seen.size >= maxNodes) break
            }
            frontier = next
            depth++
        }
        return seen.values.sortedWith(
            compareByDescending<PrereqNode> { it.depth }
                .thenBy { it.lesson.grade.number }
                .thenBy { it.lesson.chapterNumber }
                .thenBy { it.lesson.sectionNumber }
                .thenBy { it.lesson.orderIndex }
        )
    }

    private val wordSplit = Regex("[\\s،:؛.()«»\\-–—/؟?!0-9۰-۹]+")

    /** نزدیک‌ترین درسِ موجود برای یک سؤال تمرینی (هم‌پوشانی واژه‌های عنوان درس با متن سؤال). */
    fun lessonForQuestion(q: QuizQuestionItem, allLessons: List<ZeroLesson>): ZeroLesson? {
        val subjectId = SubjectCatalog.getSubjectById(q.subjectId).id
        val pool = subjectLessonsInOrder(subjectId, allLessons)
        if (pool.isEmpty()) return null
        val qWords = q.questionText.split(wordSplit).filter { it.length >= 3 }.toSet()
        if (qWords.isEmpty()) return pool.first()
        var best: ZeroLesson? = null
        var bestScore = 0
        for (l in pool) {
            val words = (l.title + " " + l.chapterTitle).split(wordSplit).filter { it.length >= 3 }
            val score = words.count { it in qWords }
            if (score > bestScore) {
                bestScore = score
                best = l
            }
        }
        return best ?: pool.first()
    }
}

/** دکمهٔ روشن «در این مبحث مشکل دارم / پیش‌نیازها». */
@Composable
fun StuckButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    // دکمهٔ متنی سبک (به‌جای قرص پررنگ تمام‌عرض) تا بالای درس خلوت بماند.
    androidx.compose.material3.TextButton(onClick = onClick, modifier = modifier.testTag("stuck_on_topic_btn")) {
        Icon(androidx.compose.material.icons.Icons.Outlined.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("مشکل دارم؟ پیش‌نیازها", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** برگهٔ پایینی زنجیرهٔ پیش‌نیاز با ترتیب پیشنهادی مرور و وضعیت تکمیل. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StuckOnTopicSheet(
    lesson: ZeroLesson,
    uiState: KonkoorUiState,
    onOpenLesson: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val nodes by produceState<List<PrereqNode>?>(initialValue = null, lesson.id, uiState.allLessons) {
        value = withContext(Dispatchers.Default) {
            runCatching { StuckResolver.chain(lesson, uiState.allLessons) }.getOrDefault(emptyList())
        }
    }
    com.example.ui.keypad.BlockKeypadShortcuts() // «حالت هانوفر»: میان‌برهای سراسری تا پنجره / برگه باز است کار نمی‌کنند
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp)) {
            Text("پیش‌نیازهای این مبحث", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(
                "«${lesson.title}»",
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
        val list = nodes
        when {
            list == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator(
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(28.dp)
                )
            }
            list.isEmpty() -> Text(
                "این درس نقطهٔ شروع مسیر است و پیش‌نیازی ندارد. می‌توانی با خیال راحت از همین‌جا شروع کنی.",
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(22.dp)
            )
            else -> {
                val doneCount = list.count { uiState.lessonProgressMap[it.lesson.id]?.isCompleted == true }
                Column(Modifier.padding(horizontal = 22.dp, vertical = 12.dp)) {
                    Text(
                        "ترتیب پیشنهادی مرور: از عمیق‌ترین پیش‌نیاز تا همین درس",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    ThinProgress(doneCount.toFloat() / list.size, height = 5.dp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${faDigits(doneCount)} از ${faDigits(list.size)} پیش‌نیاز مرور شده",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant
                    )
                }
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 520.dp)) {
                    itemsIndexed(list, key = { _, n -> n.lesson.id }) { i, node ->
                        val done = uiState.lessonProgressMap[node.lesson.id]?.isCompleted == true
                        val subject = SubjectCatalog.getSubjectById(node.lesson.normalizedSubjectId())
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenLesson(node.lesson.id) }
                                .padding(horizontal = 22.dp, vertical = 12.dp)
                                .testTag("stuck_item_$i"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(30.dp)
                                    .background(if (done) c.primary else c.surfaceVariant, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (done) Icon(Icons.Filled.Check, contentDescription = "مرور شده", tint = c.onPrimary, modifier = Modifier.size(16.dp))
                                else Text(faDigits(i + 1), style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    node.lesson.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.onSurface,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${subject.shortTitle} • ${gradeCaption(node.lesson.grade)}" +
                                        if (node.depth > 1) " • پیش‌نیاز سطح ${faDigits(node.depth)}" else " • پیش‌نیاز مستقیم",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (node.note.isNotBlank()) {
                                    com.example.ui.math.MathAwareText(
                                        node.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.onSurfaceVariant,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "باز کردن درس",
                                tint = c.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
