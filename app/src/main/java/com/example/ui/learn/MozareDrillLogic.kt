package com.example.ui.learn

/*
 * «تمرین تسلط» شگرد فعل مضارع (افزوده، فقط نمایش/تمرین؛ هیچ عدد یا قاعدهٔ دیگری از برنامه را عوض نمی‌کند).
 * پاسخ‌ها فقط از «کدینگ جدولی» متن تأییدشدهٔ کاربر (۲۰۲۶-۱۲-۱۴):
 *   غائب مرد: یـُ · یـانِ · یـونَ | غائب زن: تـُ · تـانِ · یـْنَ | مخاطب مرد: تـُ · تـانِ · تـونَ |
 *   مخاطب زن: تـینَ · تـانِ · تـْنَ | متکلم: أـُ · نـُ
 * منطق خالص Kotlin (بی‌اندروید) تا با تست واحد بررسی شود.
 */

/** کجای گفتگو: غائب (اینجا نیست)، مخاطب (روبرو)، متکلم (خود گوینده). */
internal enum class DrillPlace { ABSENT, LISTENER, SPEAKER }

/**
 * یک صیغه: [pronoun] ضمیر (املای متن تأییدشده یا متن خود درس)، [label] برچسب جدول، [gender] ۰ مرد / ۱ زن / ۲ زن یا مرد،
 * [count] ۱/۲/۳(جمع)، [prefix] یکی از أ ن ی ت، [ending] یکی از پنج پایان.
 */
internal data class DrillItem(
    val pronoun: String,
    val label: String,
    val place: DrillPlace,
    val gender: Int,
    val count: Int,
    val prefix: String,
    val ending: String
) {
    /** کد جدول، مثل «تـانِ». */
    val code: String get() = prefix + "ـ" + ending.removePrefix("ـ")
}

internal object MozareDrillData {
    val prefixes = listOf("أ", "ن", "ی", "ت")
    val endings = listOf("ـُ", "ـینَ", "ـانِ", "ـونَ", "ـْنَ")

    val items: List<DrillItem> = listOf(
        DrillItem("هُوَ", "غائب مرد · یک نفر", DrillPlace.ABSENT, 0, 1, "ی", "ـُ"),
        DrillItem("هُما", "غائب مرد · دو نفر", DrillPlace.ABSENT, 0, 2, "ی", "ـانِ"),
        DrillItem("هُمْ", "غائب مرد · جمع", DrillPlace.ABSENT, 0, 3, "ی", "ـونَ"),
        DrillItem("هِیَ", "غائب زن · یک نفر", DrillPlace.ABSENT, 1, 1, "ت", "ـُ"),
        DrillItem("هُما", "غائب زن · دو نفر", DrillPlace.ABSENT, 1, 2, "ت", "ـانِ"),
        DrillItem("هُنَّ", "غائب زن · جمع", DrillPlace.ABSENT, 1, 3, "ی", "ـْنَ"),
        DrillItem("أَنْتَ", "مخاطب مرد · یک نفر", DrillPlace.LISTENER, 0, 1, "ت", "ـُ"),
        DrillItem("أَنْتُما", "مخاطب مرد · دو نفر", DrillPlace.LISTENER, 0, 2, "ت", "ـانِ"),
        DrillItem("أَنْتُمْ", "مخاطب مرد · جمع", DrillPlace.LISTENER, 0, 3, "ت", "ـونَ"),
        DrillItem("أَنْتِ", "مخاطب زن · یک نفر", DrillPlace.LISTENER, 1, 1, "ت", "ـینَ"),
        DrillItem("أَنْتُما", "مخاطب زن · دو نفر", DrillPlace.LISTENER, 1, 2, "ت", "ـانِ"),
        DrillItem("أَنْتُنَّ", "مخاطب زن · جمع", DrillPlace.LISTENER, 1, 3, "ت", "ـْنَ"),
        DrillItem("أَنا", "متکلم · من (زن یا مرد)", DrillPlace.SPEAKER, 2, 1, "أ", "ـُ"),
        DrillItem("نَحْنُ", "متکلم · ما", DrillPlace.SPEAKER, 2, 3, "ن", "ـُ"),
    )
}

/**
 * وضعیت یک جلسه: [queue] شمارهٔ صیغه‌های مانده به ترتیب، [need] چند جواب درست دیگر برای هر صیغه لازم است
 * (اول ۱؛ هر غلط ← ۲ و صیغه دوباره در صف). جلسه وقتی تمام است که همهٔ need صفر شود.
 */
internal data class DrillSession(val queue: List<Int>, val need: List<Int>) {
    val done: Boolean get() = queue.isEmpty() && need.all { it <= 0 }
    val current: Int? get() = queue.firstOrNull()
    val mastered: Int get() = need.count { it <= 0 }

    /** جواب صیغهٔ فعلی. غلط: دوباره در صف (۳ خانه جلوتر یا آخر صف) و ۲ جواب درست لازم. درست: یکی کم؛ اگر هنوز لازم است، دوباره در صف. */
    fun answer(prefix: String, ending: String): Pair<DrillSession, Boolean> {
        val i = current ?: return this to false
        val item = MozareDrillData.items[i]
        val ok = item.prefix == prefix && item.ending == ending
        val rest = queue.drop(1).toMutableList()
        val newNeed = need.toMutableList()
        if (ok) {
            newNeed[i] = (newNeed[i] - 1).coerceAtLeast(0)
            if (newNeed[i] > 0) rest.add(minOf(REINSERT_GAP, rest.size), i)
        } else {
            newNeed[i] = 2
            rest.add(minOf(REINSERT_GAP, rest.size), i)
        }
        return DrillSession(rest, newNeed) to ok
    }

    fun encode(): String = queue.joinToString(",") + "|" + need.joinToString(",")

    companion object {
        const val REINSERT_GAP = 3

        fun start(order: List<Int>): DrillSession = DrillSession(order, List(MozareDrillData.items.size) { 1 })

        fun decode(s: String?): DrillSession? = runCatching {
            if (s.isNullOrBlank()) return null
            val (q, n) = s.split("|", limit = 2)
            val queue = if (q.isBlank()) emptyList() else q.split(",").map { it.toInt() }
            val need = n.split(",").map { it.toInt() }
            val size = MozareDrillData.items.size
            if (need.size != size || queue.any { it !in 0 until size }) null else DrillSession(queue, need)
        }.getOrNull()
    }
}

/** مرور فاصله‌دار بعد از تسلط: روز ۱، ۳، ۷ و ۳۰ پس از روز تسلط. */
internal object MozareReviewSchedule {
    val offsets = listOf(1L, 3L, 7L, 30L)

    /** آیا امروز مرور دارد؟ [stage] = چند مرور انجام شده. */
    fun isDue(masteredDay: Long, stage: Int, today: Long): Boolean =
        masteredDay >= 0 && stage in offsets.indices && today >= masteredDay + offsets[stage]

    /** روز مرور بعدی، یا null اگر همه انجام شده. */
    fun nextDue(masteredDay: Long, stage: Int): Long? =
        if (masteredDay < 0 || stage !in offsets.indices) null else masteredDay + offsets[stage]

    /** بعد از یک مرور در [today]: همهٔ مرورهای رسیده (حتی عقب‌افتاده) انجام‌شده حساب می‌شوند. */
    fun stageAfterReview(masteredDay: Long, stage: Int, today: Long): Int {
        var s = stage
        while (s in offsets.indices && today >= masteredDay + offsets[s]) s++
        return s
    }
}
