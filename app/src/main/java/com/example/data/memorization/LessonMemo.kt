package com.example.data.memorization

import android.content.Context
import com.example.data.local.AccountScopedPrefs
import com.example.data.local.ActiveAccount
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.data.curriculum.AdvancedMnemonicEngine
import com.example.data.curriculum.BismillahAndMnemonicsCurriculum
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.FlashcardItem
import com.example.data.curriculum.MnemonicPurge1406
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import java.util.concurrent.ConcurrentHashMap

// perf (fast-startup): Regex‌هایی که پیش‌تر در هر فراخوانی از نو کامپایل می‌شدند.
private val HOISTED_RE_1_LessonMemo = Regex("[\\s:：،.؛]+")

/*
 * ساخت «قسمت‌های حفظی» از دادهٔ خودِ درس‌ها (بدون تغییر هیچ فایل درسی):
 * برای هر درس همهٔ فرمول‌های طلایی، همهٔ واژه‌ها و تعریف‌ها، همهٔ نکته‌های کلیدی و همهٔ رمزهای حفظ.
 * برای هر درس: پایه‌ای‌های نوشته‌شده (MemorizationCatalog) + رمزهای طلایی + همهٔ فلش‌کارت‌ها.
 */
object LessonMemo {

    private val countCache = ConcurrentHashMap<String, Int>()

    private val NOISY_PREFIX_RE = Regex("^[\\s🔑💡🎯📌✅⚠️❗🔸🔹⭐•\\-–]+")

    private fun cleanHeadingText(s: String): String =
        s.replace(NOISY_PREFIX_RE, "").trim()

    private fun splitHeadline(text: String): MemoItem {
        val t = cleanHeadingText(text)
        if (t.isEmpty()) return MemoItem("", "")

        // اگر متن چندخطی است و خط اول کوتاه و شبیه تیتر است، خط اول را عنوان و بقیه را پاسخ قرار بده
        val nl = t.indexOf('\n')
        if (nl in 2..76 && nl < t.length - 2) {
            val head = cleanHeadingText(t.substring(0, nl)).trimEnd(':', '：')
            val tail = t.substring(nl + 1).trim()
            if (head.isNotEmpty() && tail.isNotEmpty()) return MemoItem(head, tail)
        }

        val maxSplit = minOf(t.length - 3, 76)
        for (sep in listOf(": ", "：", " = ", " ← ", " — ", " - ")) {
            val i = t.indexOf(sep)
            if (i in 2..maxSplit && i < t.length - sep.length - 1) {
                return MemoItem(cleanHeadingText(t.substring(0, i)), t.substring(i + sep.length).trim())
            }
        }
        // ":" بدون فاصله (از شکستن ساعت یا نسبت مثل 1:2 پرهیز می‌شود)
        var idx = t.indexOf(':')
        while (idx in 2..maxSplit && idx < t.length - 2) {
            val prevDigit = t[idx - 1].isDigit()
            val nextDigit = t[idx + 1].isDigit()
            if (!(prevDigit && nextDigit)) {
                return MemoItem(cleanHeadingText(t.substring(0, idx)), t.substring(idx + 1).trim())
            }
            idx = t.indexOf(':', idx + 1)
        }
        return MemoItem(t, "")
    }

    private fun normalizeKey(item: MemoItem): String =
        (item.title + "|" + item.detail).replace(HOISTED_RE_1_LessonMemo, "")

    /** همهٔ گروه‌های حفظیِ یک درس. [enrich] = متن پردازش‌شدهٔ عربی + رمز سرعتی تست. */
    fun groupsFor(raw: ZeroLesson, enrich: Boolean = true): List<MemoGroup> {
        val lesson = if (enrich) runCatching { FlashcardAndQuizBank.getEnrichedLesson(raw) }.getOrDefault(raw) else MnemonicPurge1406.apply(raw)
        val groups = ArrayList<MemoGroup>(5)
        val formulas = lesson.goldenFormulas.filter { it.isNotBlank() }
        if (formulas.isNotEmpty()) groups += MemoGroup("فرمول‌ها و قاعده‌های طلایی", MemoKind.FORMULA, formulas.map(::splitHeadline))
        if (lesson.glossary.isNotEmpty()) {
            groups += MemoGroup("واژه‌ها و تعریف‌ها", MemoKind.WORDS, lesson.glossary.filter { it.term.isNotBlank() }.map { MemoItem(it.term.trim(), it.meaning.trim()) })
        }
        val keys = lesson.keyPoints.filter { it.isNotBlank() }
        if (keys.isNotEmpty()) groups += MemoGroup("نکته‌های کلیدی برای حفظ", MemoKind.RULE, keys.map(::splitHeadline))
        // فقط کدهای معنادار (MnemonicPurge1406)؛ «رمز سرعتی تست»ِ ساخت موتور دیگر نمایش داده نمی‌شود (قالبی).
        val tricks = lesson.steps.mapNotNull { s -> MnemonicPurge1406.display(s.memoryTrick).takeIf { it.isNotBlank() }?.let { MemoItem(cleanHeadingText(s.title), it) } }
        if (tricks.isNotEmpty()) groups += MemoGroup("رمزهای حفظ", MemoKind.LIST, tricks)
        val seen = HashSet<String>()
        return groups.mapNotNull { g ->
            val unique = g.items.filter { seen.add(normalizeKey(it)) }
            if (unique.isEmpty()) null else g.copy(items = unique)
        }
    }

    /** تعداد موارد حفظیِ یکتای یک درس (بدون رمز سرعتی). */
    fun countFor(lesson: ZeroLesson): Int = countCache.getOrPut(lesson.id) {
        groupsFor(lesson, enrich = false).sumOf { it.items.size }
    }

    /** رمزهای طلایی یک درس (عروض زیر فنون، منطق زیر فلسفه) با عنوان خوانا و شرح کامل. */
    fun goldenCodes(subjectId: String): MemoGroup? {
        val codes = BismillahAndMnemonicsCurriculum.allMnemonicCodes
            .filter { SubjectCatalog.getSubjectById(it.subjectId).id == subjectId && MnemonicPurge1406.isBankCodeVisible(it) }
        if (codes.isEmpty()) return null
        return MemoGroup(
            "رمزهای طلایی و یادسپاری",
            MemoKind.RULE,
            codes.map { c ->
                val title = c.topicTitle.trim().ifBlank { c.acronymCode.trim() }
                val detail = buildString {
                    append(c.decodedMeaning.trim())
                    val maps = c.howItMaps.trim()
                    if (maps.isNotBlank() && !c.decodedMeaning.contains(maps)) {
                        append("\nنگاشت به کتاب: ").append(maps)
                    }
                    val code = c.acronymCode.trim()
                    if (code.isNotBlank() && !title.contains(code) && !c.decodedMeaning.contains(code)) {
                        append("\nنشانه: ").append(code)
                    }
                }
                MemoItem(title, detail)
            }
        )
    }

    fun flashcards(subjectId: String): List<FlashcardItem> = FlashcardAndQuizBank.flashcardsBySubject[subjectId].orEmpty()

    fun flashcardItems(subjectId: String): List<MemoItem> = flashcards(subjectId).map {
        val hook = MnemonicPurge1406.display(it.memoryHook)
        MemoItem(it.frontQuestion, if (hook.isNotBlank()) "${it.backAnswer}\nرمز: $hook" else it.backAnswer)
    }

    data class SubjectCount(
        val subjectId: String,
        val essentials: Int,
        val golden: Int,
        val flashcards: Int,
        val lessonItems: Int,
        val lessonsWithItems: Int,
        val lessons: Int
    ) {
        val total: Int get() = essentials + golden + flashcards + lessonItems
    }

    /** شمارش کامل موارد حفظی هر درس (برای گزارش و تست پوشش). */
    fun subjectCounts(allLessons: List<ZeroLesson> = FlashcardAndQuizBank.allLessons): List<SubjectCount> {
        val bySubject = allLessons.groupBy { it.normalizedSubjectId() }
        return SubjectCatalog.subjects.map { meta ->
            val lessons = bySubject[meta.id].orEmpty()
            val counts = lessons.map { countFor(it) }
            SubjectCount(
                subjectId = meta.id,
                essentials = MemorizationCatalog.subjectEssentialCount(meta.id),
                golden = goldenCodes(meta.id)?.items?.size ?: 0,
                flashcards = flashcards(meta.id).size,
                lessonItems = counts.sum(),
                lessonsWithItems = counts.count { it > 0 },
                lessons = lessons.size
            )
        }
    }

    /** کلید پایدار یک مورد برای ذخیرهٔ وضعیت «حفظ شد». */
    fun itemKey(scope: String, item: MemoItem): String = scope + "#" + normalizeKey(item).hashCode().toString(36)

    private val lessonKeysCache = ConcurrentHashMap<String, List<String>>()

    fun lessonItemKeys(lesson: ZeroLesson): List<String> = lessonKeysCache.getOrPut(lesson.id) {
        groupsFor(lesson, enrich = false).flatMap { g -> g.items.map { itemKey(lesson.id, it) } }
    }

    fun essentialItemKeys(subjectId: String): List<String> {
        val essScope = "ess:$subjectId"
        val groups = MemorizationCatalog.subjectEssentials(subjectId)
        val golden = goldenCodes(subjectId)?.items.orEmpty()
        return buildList {
            groups.forEach { g -> g.items.forEach { add(itemKey(essScope, it)) } }
            golden.forEach { add(itemKey(essScope, it)) }
        }
    }

    fun flashcardItemKeys(subjectId: String): List<String> {
        val flashScope = "flash:$subjectId"
        return flashcardItems(subjectId).map { itemKey(flashScope, it) }
    }

    fun memoBankKeysForSubject(subjectId: String): List<String> =
        MemoBank.forSubject(subjectId).map { it.storeKey }

    fun subjectAllKeys(subjectId: String, lessons: List<ZeroLesson>): List<String> = buildList {
        addAll(essentialItemKeys(subjectId))
        addAll(flashcardItemKeys(subjectId))
        lessons.forEach { addAll(lessonItemKeys(it)) }
    }

    /** کلیدهای یکپارچهٔ درس (شامل دفترچهٔ کتاب‌محور + بانک قطعی + فلش‌کارت + درس‌به‌درس). */
    fun subjectUnifiedKeys(subjectId: String, lessons: List<ZeroLesson>): List<String> {
        val seen = LinkedHashSet<String>()
        memoBankKeysForSubject(subjectId).forEach { seen.add(it) }
        essentialItemKeys(subjectId).forEach { seen.add(it) }
        flashcardItemKeys(subjectId).forEach { seen.add(it) }
        lessons.forEach { lessonItemKeys(it).forEach { k -> seen.add(k) } }
        return seen.toList()
    }

    fun countMemorized(scope: String, items: List<MemoItem>, memorizedKeys: Set<String>): Int {
        if (memorizedKeys.isEmpty() || items.isEmpty()) return 0
        var c = 0
        for (item in items) {
            if (itemKey(scope, item) in memorizedKeys) c++
        }
        return c
    }

    fun countMemorizedKeys(targetKeys: Collection<String>, memorizedKeys: Set<String>): Int {
        if (memorizedKeys.isEmpty() || targetKeys.isEmpty()) return 0
        var c = 0
        for (k in targetKeys) {
            if (k in memorizedKeys) c++
        }
        return c
    }
}

/** وضعیت «حفظ شد» موارد (روی دستگاه ذخیره می‌شود و با هر تغییر بی‌درنگ دیده می‌شود). */
@Stable
class MemorizedStore internal constructor(context: Context, accountId: String? = ActiveAccount.uid) {
    private val appContext = context.applicationContext

    /** Per-account (AccountScopedPrefs, same pattern as LocalKonkoorStore); `null` = guest. */
    var accountId: String? = accountId?.takeIf { it.isNotBlank() }
        private set

    private var prefs = AccountScopedPrefs.open(appContext, PREFS_NAME, this.accountId)
    var keys by mutableStateOf<Set<String>>(prefs.getStringSet(KEY, emptySet())?.toSet() ?: emptySet())
        private set

    /** Shows [newAccountId]'s own «حفظ شد» marks (guest = `null`); called on every auth change. */
    @Synchronized
    fun switchAccount(newAccountId: String?) {
        val target = newAccountId?.takeIf { it.isNotBlank() }
        if (target == accountId) return
        accountId = target
        prefs = AccountScopedPrefs.open(appContext, PREFS_NAME, target)
        keys = prefs.getStringSet(KEY, emptySet())?.toSet() ?: emptySet()
    }

    fun isMemorized(key: String): Boolean = key in keys

    fun toggle(key: String) {
        keys = if (key in keys) keys - key else keys + key
        prefs.edit().putStringSet(KEY, keys).apply()
    }

    fun setBatch(targetKeys: Collection<String>, memorized: Boolean) {
        if (targetKeys.isEmpty()) return
        keys = if (memorized) keys + targetKeys else keys - targetKeys.toSet()
        prefs.edit().putStringSet(KEY, keys).apply()
    }

    fun countIn(scope: String): Int = keys.count { it.startsWith("$scope#") }

    companion object {
        private const val KEY = "keys"
        const val PREFS_NAME = "memorized_items_v1"
        @Volatile private var instance: MemorizedStore? = null
        fun get(context: Context): MemorizedStore =
            instance ?: synchronized(this) {
                instance ?: MemorizedStore(context).also { store ->
                    instance = store
                    ActiveAccount.addListener { store.switchAccount(it) }
                    store.switchAccount(ActiveAccount.uid)
                }
            }
    }
}
