package com.example.data.curriculum

/**
 * «نقشهٔ مفهومی» جمع‌وجور هر درس (درخواست کاربر ۱۴۰۵/۰۹/۱۴: «مایندمپ‌ها بدند» — شلوغ و طولانی).
 *
 * قاعده‌ها:
 *  • حداکثر [MAX_BRANCHES] شاخه و در هر شاخه حداکثر [MAX_LEAVES] برگ؛
 *  • برچسب‌ها کوتاه‌اند (شاخه ≤ [BRANCH_LABEL_MAX]، برگ ≤ [LEAF_LABEL_MAX] نویسه) و متن کامل در [ConceptLeaf.detail]
 *    می‌ماند تا با لمس برگ دیده شود؛
 *  • شاخه‌ها از گام‌های «محتوایی» خود درس ساخته می‌شوند (واژه‌نامهٔ آغاز درس، کارگاه حل سؤال و تمرین کنار می‌روند)؛
 *  • اگر درس رمز معنادار [CuratedMnemonics1406] دارد و جا هست، یک شاخهٔ «رمز حفظ» هم می‌گیرد.
 * نمودار کامل قبلی (UniversalLessonMindMapAndCodingEngine) دست نمی‌خورد و با کلید «جزئیات کامل» در دسترس است.
 */
data class ConceptLeaf(val label: String, val detail: String)

data class ConceptBranch(
    val label: String,
    val detail: String,
    val colorHex: Long,
    val leaves: List<ConceptLeaf>,
    val isMnemonic: Boolean = false
)

data class ConceptMap(
    val lessonId: String,
    val rootLabel: String,
    val rootDetail: String,
    val branches: List<ConceptBranch>,
    /** true = از نقشهٔ دست‌نویس [HandConceptMap] ساخته شده (برچسب‌ها جملهٔ کامل‌اند و بریده نمی‌شوند). */
    val handAuthored: Boolean = false
) {
    val leafCount: Int get() = branches.sumOf { it.leaves.size }
}

/** یک شاخهٔ نقشهٔ دست‌نویس: عنوان کوتاه + ۲ تا ۴ برگ که هر کدام یک جملهٔ کوتاهِ کامل است. */
data class HandConceptBranch(val title: String, val leaves: List<String>)

/**
 * نقشهٔ مفهومیِ دست‌نویسِ یک درس (tools/conceptmap/<group>.py ← gen.py ← conceptmap/ConceptMapData_<group>.kt):
 * ایدهٔ مرکزی یک جملهٔ کامل، ۳ تا ۶ شاخه با سلسله‌مراتب واقعی مفهوم (نه فقط عنوان گام‌ها) و منبع.
 */
data class HandConceptMap(
    val lessonId: String,
    val central: String,
    val source: String,
    val branches: List<HandConceptBranch>
)

object ConceptMindMap1406 {

    const val MAX_BRANCHES = 6
    const val MAX_LEAVES = 4
    const val ROOT_LABEL_MAX = 30
    const val BRANCH_LABEL_MAX = 26
    const val LEAF_LABEL_MAX = 24

    /** سقف طول برای نقشه‌های دست‌نویس: جمله‌ها کامل‌اند و هرگز بریده نمی‌شوند (نما متن را می‌شکند، نه می‌بُرد). */
    const val HAND_ROOT_MAX = 80
    const val HAND_BRANCH_MAX = 30
    const val HAND_LEAF_MAX = 72

    private val palette = listOf(
        0xFF2563EB, 0xFF059669, 0xFFD97706, 0xFF7C3AED, 0xFFE11D48, 0xFF0891B2
    )

    /** گام‌هایی که «مفهوم» درس نیستند (واژه‌نامهٔ پیش‌نیاز، کارگاه/تمرین). */
    private val nonConceptTitleMarkers = listOf(
        "اول این‌ها رو بلد باش", "پایه‌های لازم", "پایهٔ لازم", "کارگاه", "تمرین حل سوال", "تمرین حل سؤال",
        "حل سؤال", "حل سوال", "تمرین‌های کتاب", "اختبر", "جمع‌بندی", "خودارزیابی"
    )

    fun isConceptStep(step: ZeroStep): Boolean {
        val t = step.title
        return t.isNotBlank() && nonConceptTitleMarkers.none { t.contains(it) }
    }

    private val builtCache = object : LinkedHashMap<String, Pair<ZeroLesson, ConceptMap>>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Pair<ZeroLesson, ConceptMap>>?): Boolean = size > 48
    }

    fun build(lesson: ZeroLesson): ConceptMap {
        synchronized(builtCache) {
            val cached = builtCache[lesson.id]
            if (cached != null && cached.first === lesson) return cached.second
        }
        val built = buildUncached(lesson)
        synchronized(builtCache) {
            builtCache[lesson.id] = lesson to built
        }
        return built
    }

    private fun buildUncached(lesson: ZeroLesson): ConceptMap {
        com.example.data.curriculum.conceptmap.ConceptMapData1406.forLesson(lesson.id)?.let { return fromHand(lesson, it) }
        val all = lesson.steps.filter { it.title.isNotBlank() || it.simpleExplanation.isNotBlank() }
        val concept = all.filter { isConceptStep(it) }.ifEmpty { all }
        val curated = MnemonicPurge1406.visibleCurated(lesson).firstOrNull()

        val stepBudget = if (curated != null && concept.size < MAX_BRANCHES) MAX_BRANCHES - 1 else MAX_BRANCHES
        val branches = ArrayList<ConceptBranch>()
        if (concept.size <= stepBudget) {
            concept.forEach { s ->
                branches += ConceptBranch(
                    label = shortLabel(s.title, BRANCH_LABEL_MAX).ifBlank { shortLabel(s.simpleExplanation, BRANCH_LABEL_MAX) }.ifBlank { "گام ${s.stepNumber}" },
                    detail = s.title.trim().ifBlank { s.simpleExplanation.trim() },
                    colorHex = palette[branches.size % palette.size],
                    leaves = leavesForStep(s)
                )
            }
        } else {
            // گام‌های پیاپی در ≤۶ دسته؛ هر گام یک برگ همان دسته.
            val per = (concept.size + stepBudget - 1) / stepBudget
            concept.chunked(per).take(stepBudget).forEach { group ->
                branches += ConceptBranch(
                    label = shortLabel(group.first().title, BRANCH_LABEL_MAX).ifBlank { "گام ${group.first().stepNumber}" },
                    detail = group.joinToString(" ← ") { it.title.trim() },
                    colorHex = palette[branches.size % palette.size],
                    leaves = group.take(MAX_LEAVES).map { s ->
                        ConceptLeaf(shortLabel(s.title, LEAF_LABEL_MAX).ifBlank { "گام ${s.stepNumber}" }, stepGist(s).ifBlank { s.title })
                    }.filter { it.detail.isNotBlank() }
                )
            }
        }
        if (curated != null && branches.size < MAX_BRANCHES) {
            branches += ConceptBranch(
                label = "رمز حفظ",
                detail = "${curated.code} — ${curated.howItMaps}",
                colorHex = 0xFFDB2777,
                leaves = curated.items.take(MAX_LEAVES).map { (cue, fact) ->
                    ConceptLeaf(shortLabel(cue, LEAF_LABEL_MAX), "$cue ← $fact")
                },
                isMnemonic = true
            )
        }
        return ConceptMap(
            lessonId = lesson.id,
            rootLabel = shortLabel(lesson.title.substringAfter(':', lesson.title).ifBlank { lesson.title }, ROOT_LABEL_MAX).ifBlank { lesson.id },
            rootDetail = lesson.title.trim(),
            branches = branches.take(MAX_BRANCHES)
        )
    }

    /** نقشهٔ دست‌نویس، بی‌بُرش: برچسب هر برگ همان جملهٔ کامل است و لمس برگ شاخه و منبع را نشان می‌دهد. */
    internal fun fromHand(lesson: ZeroLesson, h: HandConceptMap): ConceptMap = ConceptMap(
        lessonId = lesson.id,
        rootLabel = h.central,
        rootDetail = lesson.title.trim() + "\nمنبع: " + h.source,
        branches = h.branches.take(MAX_BRANCHES).mapIndexed { i, b ->
            ConceptBranch(
                label = b.title,
                detail = b.leaves.joinToString("\n") { "• $it" },
                colorHex = palette[i % palette.size],
                leaves = b.leaves.take(MAX_LEAVES).map { ConceptLeaf(it, "${b.title} — منبع: ${h.source}") }
            )
        },
        handAuthored = true
    )

    // ───────────────────────────── برگ‌ها ─────────────────────────────

    internal fun leavesForStep(step: ZeroStep): List<ConceptLeaf> =
        rawLeavesForStep(step).filter { it.label.isNotBlank() && it.detail.isNotBlank() }

    private fun rawLeavesForStep(step: ZeroStep): List<ConceptLeaf> {
        val fromTable = MnemonicQuality1406.tableRows(step.visualDiagramText)
            .map { (a, b) -> ConceptLeaf(shortLabel(a, LEAF_LABEL_MAX), "$a: $b") }
        if (fromTable.size >= 2) return fromTable.distinctBy { it.label }.take(MAX_LEAVES)

        val bullets = step.simpleExplanation.lines().map { it.trim() }
            .filter { it.startsWith("•") || it.startsWith("-") || it.startsWith("✓") || Regex("""^[۰-۹0-9]+[.)]""").containsMatchIn(it) }
            .map { it.trimStart('•', '-', '✓', ' ').replace(Regex("""^[۰-۹0-9]+[.)]\s*"""), "").trim() }
            .filter { it.length >= 4 }
        val fromBullets = bullets.map { b ->
            val head = b.substringBefore(':').takeIf { it.length in 2..40 && it != b } ?: b
            ConceptLeaf(shortLabel(head, LEAF_LABEL_MAX), b)
        }
        if (fromBullets.size >= 2) return fromBullets.distinctBy { it.label }.take(MAX_LEAVES)

        val sentences = step.simpleExplanation.replace('\n', ' ')
            .split(Regex("""(?<=[.؛!؟])\s+"""))
            .map { it.trim() }
            .filter { it.length >= 8 }
        return sentences.take(MAX_LEAVES).map { ConceptLeaf(shortLabel(it, LEAF_LABEL_MAX), it) }
            .distinctBy { it.label }
    }

    private fun stepGist(step: ZeroStep): String {
        val first = step.simpleExplanation.lines().map { it.trim().trimStart('•', '-', ' ') }.firstOrNull { it.length >= 8 }.orEmpty()
        return listOf(step.title.trim(), first).filter { it.isNotBlank() }.joinToString("\n")
    }

    // ───────────────────────────── برچسب کوتاه ─────────────────────────────

    /**
     * برچسب کوتاه: پیشوندهای «گام/درس N:» و ایموجی حذف، اگر پیش از «:» یا «—» یا «(» عبارت کاملی هست همان،
     * وگرنه بریدن در مرز واژه با «…». گیومه/پرانتز نیمه‌کاره بسته می‌شود.
     */
    fun shortLabel(raw: String, max: Int): String {
        var t = raw.replace('\n', ' ').replace(Regex("""\s{2,}"""), " ").trim()
        t = t.replace(Regex("""^(گام|درس|بخش|فصل)\s*[۰-۹0-9]+\s*[:：.\-–—]\s*"""), "")
        t = t.filter { !(it.isSurrogate() || it.code in 0x2600..0x27BF) }.trim()
        if (t.length > max) {
            val cuts = listOf(t.indexOf(':'), t.indexOf(" — "), t.indexOf(" – "), t.indexOf('('), t.indexOf('؛'), t.indexOf('،'))
                .filter { it >= 4 }
            val head = cuts.minOrNull()?.let { t.substring(0, it).trim() }
            if (head != null && head.length in 4..max) t = head
        }
        if (t.length > max) {
            val sp = t.lastIndexOf(' ', max - 1)
            t = (if (sp >= max / 2) t.substring(0, sp) else t.substring(0, max - 1)).trimEnd('،', '؛', ':', ' ') + "…"
        }
        return MnemonicQuality1406.balance(t)
    }
}
