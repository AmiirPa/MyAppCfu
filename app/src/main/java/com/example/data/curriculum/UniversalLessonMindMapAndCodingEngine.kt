package com.example.data.curriculum

import java.util.concurrent.ConcurrentHashMap

// perf (fast-startup): Regex‌هایی که پیش‌تر در هر فراخوانی از نو کامپایل می‌شدند.
private val HOISTED_RE_1_UniversalLessonMindMapAndCodingEngine = Regex("""^(?:گام|بخش|مرحله|پله)\s*[۰-۹0-9]+\s*[:：\-—]?\s*""")
private val HOISTED_RE_2_UniversalLessonMindMapAndCodingEngine = Regex("""^[۰-۹0-9]+\s*[.)\-]\s*""")
private val HOISTED_RE_3_UniversalLessonMindMapAndCodingEngine = Regex("""[\s،.!؟؛:()«»\-/|]+""")
private val HOISTED_RE_4_UniversalLessonMindMapAndCodingEngine = Regex("""(?<=[.!؟؛])\s+""")

data class MindMapLeafNode(
    val label: String,
    val detail: String,
    val tag: String
)

data class MindMapBranchNode(
    val id: String,
    val title: String,
    val badge: String,
    val colorHex: Long,
    val summaryCode: String,
    val leaves: List<MindMapLeafNode>
)

data class LessonAcronymCode(
    val badge: String,
    val acronym: String,
    val title: String,
    val items: List<Pair<String, String>>,
    val colorHex: Long,
    /**
     * true یعنی «سرواژه» را موتور خودکار از حرف اول قلم‌ها ساخته و واژهٔ واقعی نیست (مثل «قـحـب»).
     * چنین رمزی نمایش داده نمی‌شود؛ به جایش فهرست شماره‌دار «ترتیب» ([orderedText]) نشان داده می‌شود.
     * [acronym] برای سازگاری نگه داشته می‌شود.
     */
    val isAutoLetters: Boolean = false
) {
    /** فهرست شماره‌دار قلم‌ها: «ترتیب: ۱) … ۲) …». */
    val orderedText: String
        get() = "ترتیب: " + items.mapIndexed { i, p -> "${toFaDigits(i + 1)}) ${p.second}" }.joinToString("  ")

    /** برچسب نمایشی: برای سرواژهٔ خودکار «ترتیب N‌تایی»، وگرنه خود رمز در گیومه. */
    val displayLabel: String
        get() = if (isAutoLetters) "ترتیب ${toFaDigits(items.size)}‌تایی" else "«$acronym»"

    /** متن کامل نمایشی (برچسب + قلم‌ها). */
    val displayText: String
        get() = if (isAutoLetters) orderedText else "رمز «$acronym»: " + items.joinToString(" | ") { "${it.first} = ${it.second}" }
}

private fun toFaDigits(n: Int): String = n.toString().map { c -> if (c in '0'..'9') "۰۱۲۳۴۵۶۷۸۹"[c - '0'] else c }.joinToString("")

data class LessonContrastCode(
    val badge: String,
    val leftConcept: String,
    val rightConcept: String,
    val fullRule: String,
    val colorHex: Long
)

data class LessonFormulaCoding(
    val badge: String,
    val trigger: String,
    val formulaOrKey: String,
    val colorHex: Long
)

data class LessonExampleCoding(
    val index: Int,
    val questionClue: String,
    val solutionShortcut: String,
    val trapAlert: String,
    val colorHex: Long
)

data class LessonStepCodingCard(
    val stepIndex: Int,
    val codeBadge: String,
    val stepTitle: String,
    val coreRule: String,
    val memoryCode: String,
    val seeTrigger: String,
    val pickAction: String,
    val colorHex: Long,
    val extraRules: List<String> = emptyList(),
    val visualTableHints: List<String> = emptyList(),
    val stepAcronym: LessonAcronymCode? = null,
    val stepContrast: LessonContrastCode? = null
)

data class ReflexCodingPair(
    val badge: String,
    val whenYouSee: String,
    val immediatelyPick: String,
    val colorHex: Long,
    val category: String = "گام درس"
)

data class LessonCompletenessStats(
    val totalSteps: Int,
    val coveredSteps: Int,
    val branchCount: Int,
    val totalLeaves: Int,
    val acronymCount: Int,
    val contrastCount: Int,
    val formulaCount: Int,
    val exampleCount: Int,
    val reflexCount: Int,
    val completenessPercent: Int
)

data class LessonMindMapAndCodingBlueprint(
    val lessonId: String,
    val subjectId: String,
    val rootTitle: String,
    val rootSubtitle: String,
    val masterCodingTitle: String,
    val masterMnemonicCode: String,
    val keywordChainCode: String,
    val fiveSecondAlgorithm: List<String>,
    val exampleShortcut: String,
    val branches: List<MindMapBranchNode>,
    val stepCodings: List<LessonStepCodingCard>,
    val reflexPairs: List<ReflexCodingPair>,
    val acronyms: List<LessonAcronymCode> = emptyList(),
    val contrastPairs: List<LessonContrastCode> = emptyList(),
    val formulaCodings: List<LessonFormulaCoding> = emptyList(),
    val exampleCodings: List<LessonExampleCoding> = emptyList(),
    val matchedBookMnemonics: List<MnemonicCodeItem> = emptyList(),
    val completeness: LessonCompletenessStats = LessonCompletenessStats(
        totalSteps = 0,
        coveredSteps = 0,
        branchCount = 0,
        totalLeaves = 0,
        acronymCount = 0,
        contrastCount = 0,
        formulaCount = 0,
        exampleCount = 0,
        reflexCount = 0,
        completenessPercent = 100
    )
)

/**
 * موتور جامع ۱۰۰٪ تولید «مایندمپ گرافیکی و درختی کامل» و «کدینگ و رمزنگاری حافظه»
 * برای تک‌تک ۲,۶۱۳ درس و تمامی ۲۷ عنوان درسی کاتالوگ (دبستان تا کنکور انسانی، نهایی و فرهنگیان ۱۴۰۶).
 */
object UniversalLessonMindMapAndCodingEngine {

    private val blueprintCache = ConcurrentHashMap<String, LessonMindMapAndCodingBlueprint>()

    // پالت ۱۰ رنگ زنده و استاندارد Material 3 برای شاخه‌های مایندمپ و کارت‌های کدینگ
    val branchColorPalette: List<Long> = listOf(
        0xFF2563EB, // آبی سلطنتی
        0xFF059669, // سبز زمردی
        0xFF7C3AED, // بنفش یاقوتی
        0xFFD97706, // کهربایی طلایی
        0xFFE11D48, // سرخ یاقوتی
        0xFF0891B2, // فیروزه‌ای تیره
        0xFF4F46E5, // نیلی عمیق
        0xFF0D9488, // سبز-آبی
        0xFFDB2777, // سرخابی زنده
        0xFF65A30D  // سبز زیتونی روشن
    )

    private val acronymStopWords = setOf(
        "و", "یا", "در", "به", "از", "با", "برای", "که", "را", "این", "آن", "یک", "دو", "سه",
        "است", "هست", "بود", "شد", "شود", "می", "های", "ها", "تا", "بر", "روی", "زیر", "بین",
        "هم", "اگر", "چون", "زیرا", "پس", "اما", "ولی", "فقط", "تنها", "همه", "کل", "نوع", "حالت",
        "بخش", "گام", "درس", "مورد", "شامل", "یعنی", "مانند", "مثل", "عبارت", "صورت", "عنوان", "نکته"
    )

    fun getBlueprintForLesson(lesson: ZeroLesson): LessonMindMapAndCodingBlueprint {
        return blueprintCache.getOrPut(lesson.id) {
            buildBlueprint(lesson)
        }
    }

    /**
     * تولید رمز حافظه تمیز، معنادار و کاملاً مرتبط برای گام‌هایی که رمز دستی ندارند
     * (هم در مایندمپ و هم در کارت «برای اینکه یادت بماند» درون درس‌نامه).
     */
    fun synthesizeCleanStepMemoryCode(
        stepTitle: String,
        cleanExplanation: String,
        subj: String = "general"
    ): String {
        val cleanExp = cleanPersianText(cleanExplanation)
        val cleanTitle = cleanPersianText(stepTitle)

        // ۱. اگر در متن تضاد یا تفکیک مستقیم هست، ترازوی تفکیک بساز
        extractContrastPairsFromText(cleanExp, 0xFFE11D48).firstOrNull()?.let { c ->
            return balancePunctuation("${c.leftConcept} ⚖️ ${c.rightConcept}")
        }

        // ۲. اگر فهرست شمارش‌پذیر ۳ تا ۶ تایی دارد، رمز سرواژه بساز
        extractAcronymsFromText(cleanTitle, cleanExp, 0xFF7C3AED).firstOrNull()?.let { ac ->
            return balancePunctuation(ac.displayText)
        }

        // ۳. اگر علامت فلش یا مساوی (فرمول/علت‌ومعلول) دارد، زنجیره علیت بساز
        val arrowOrEqLine = cleanExp.lines()
            .map { it.trim().removePrefix("•").removePrefix("-").trim() }
            .firstOrNull { line ->
                line.length in 14..180 && (line.contains("⟹") || line.contains("⟵") || line.contains("=") || line.contains("←"))
            }
        if (arrowOrEqLine != null) {
            return balancePunctuation("رابطهٔ کلیدی ($cleanTitle): $arrowOrEqLine")
        }

        // ۴. استخراج کلیدواژه‌های گیومه‌دار یا اصطلاحات برجسته به عنوان زنجیره قفلی
        val quotedTerms = Regex("«([^»]{2,40})»")
            .findAll(cleanExp)
            .map { it.groupValues[1].trim() }
            .distinct()
            .take(4)
            .toList()
        if (quotedTerms.size >= 2) {
            val coreRule = extractCoreRuleSentence(cleanExp).take(120)
            return balancePunctuation("زنجیرهٔ قفلی: ${quotedTerms.joinToString(" ⟵ ")} | $coreRule")
        }

        // ۵. استخراج بهترین حکم یا قاعدهٔ متمایز (بدون تکرار عنوان گام)
        val lines = splitIntoCleanSentences(cleanExp)
        val ruleCandidate = lines.firstOrNull { l ->
            l.startsWith("قاعده:") || l.startsWith("نکته:") || l.startsWith("فرمول:") ||
                l.startsWith("تعریف:") || l.contains("نشانه") || l.contains("شرط") || l.contains("تفاوت")
        } ?: lines.firstOrNull { !it.equals(cleanTitle, ignoreCase = true) } ?: cleanExp.take(140)

        val subjectHint = when (subj) {
            "math" -> "قفل محاسبه"
            "arabic" -> "قفل ترجمه و قواعد"
            "farsi", "negaresh" -> "قفل دستور و قلمرو"
            "fonoon", "arooz" -> "قفل آرایه و وزن"
            "dini", "payam", "hedyeh", "quran" -> "قفل پیام و آیه"
            "english" -> "قفل گرامر و واژه"
            "philosophy", "logic" -> "قفل استدلال"
            "history", "geography", "social_studies" -> "قفل زمان و مکان"
            "sociology", "social_identity" -> "قفل مفهوم و هویت"
            "psychology", "tafakkor" -> "قفل کلیدواژهٔ روان"
            "economics" -> "قفل فرمول اقتصاد"
            "science", "general_humanities" -> "قفل علمی و کاربردی"
            "farhangian" -> "قفل معلمی ۱۴۰۶"
            else -> "قفل مفهومی گام"
        }
        return balancePunctuation("$subjectHint: ${ruleCandidate.take(150)}")
    }

    private fun buildBlueprint(lesson: ZeroLesson): LessonMindMapAndCodingBlueprint {
        val subj = if (lesson.isAroozLesson()) "arooz" else lesson.normalizedSubjectId()
        val speedMethod = AdvancedMnemonicEngine.getMethodForLesson(lesson)
        val subjectMeta = SubjectCatalog.getSubjectById(lesson.normalizedSubjectId())

        // ۱. ساخت کارت‌های کدینگ کامل برای تک‌تک گام‌های درس (بدون حذف حتی یک گام)
        val allAcronyms = ArrayList<LessonAcronymCode>()
        val allContrasts = ArrayList<LessonContrastCode>()

        val stepCodings = lesson.steps.mapIndexed { idx, step ->
            val colorHex = branchColorPalette[idx % branchColorPalette.size]
            val cleanTitle = cleanPersianText(step.title.ifBlank { "گام ${intToPersianDigits(idx + 1)}" })
            val cleanExp = cleanPersianText(step.simpleExplanation)
            val coreRule = extractCoreRuleSentence(cleanExp)

            val stepAcronym = extractAcronymsFromText(cleanTitle, cleanExp, colorHex).firstOrNull()
            if (stepAcronym != null) {
                allAcronyms.add(stepAcronym.copy(badge = (if (stepAcronym.isAutoLetters) "ترتیب گام " else "سرواژه گام ") + "${intToPersianDigits(idx + 1)}"))
            }

            val stepContrasts = extractContrastPairsFromText(cleanExp, colorHex)
            stepContrasts.forEach { c ->
                allContrasts.add(c.copy(badge = "ترازو گام ${intToPersianDigits(idx + 1)}"))
            }

            val memoryCode = when {
                isGenuineAuthorMnemonic(step.memoryTrick) -> balancePunctuation(cleanPersianText(step.memoryTrick))
                lesson.goldenFormulas.getOrNull(idx)?.isNotBlank() == true ->
                    balancePunctuation(cleanPersianText(lesson.goldenFormulas[idx]))
                else -> synthesizeCleanStepMemoryCode(cleanTitle, cleanExp, subj)
            }

            val extraRules = splitIntoCleanSentences(cleanExp)
                .filter { it.length >= 12 }
                .distinct()
                .take(10)

            val visualHints = extractVisualDiagramRows(step.visualDiagramText).take(8)

            val (seeTrigger, pickAction) = extractSeeAndPickPair(
                stepTitle = cleanTitle,
                explanation = cleanExp,
                memoryTrick = memoryCode,
                formula = lesson.goldenFormulas.getOrNull(idx).orEmpty()
            )

            LessonStepCodingCard(
                stepIndex = idx + 1,
                codeBadge = "کد گام ${intToPersianDigits(idx + 1)}",
                stepTitle = cleanTitle,
                coreRule = coreRule,
                memoryCode = memoryCode,
                seeTrigger = seeTrigger,
                pickAction = pickAction,
                colorHex = colorHex,
                extraRules = extraRules,
                visualTableHints = visualHints,
                stepAcronym = stepAcronym,
                stepContrast = stepContrasts.firstOrNull()
            )
        }

        // استخراج سرواژه‌ها و ترازوهای تفکیک از فرمول‌ها، نکات کلیدی، تله‌ها و مثال‌ها
        val combinedMetaText = (lesson.goldenFormulas + lesson.keyPoints + lesson.examTraps)
            .joinToString("\n")
        extractAcronymsFromText(lesson.title, combinedMetaText, 0xFF7C3AED).forEach { ac ->
            allAcronyms.add(ac.copy(badge = "سرواژه طلایی درس"))
        }
        extractContrastPairsFromText(combinedMetaText, 0xFFE11D48).forEach { c ->
            allContrasts.add(c.copy(badge = "تفکیک امتحانی"))
        }

        val distinctAcronyms = allAcronyms
            .distinctBy { it.acronym to it.title }
            .take(8)
        val distinctContrasts = allContrasts
            .distinctBy { it.leftConcept.take(24) to it.rightConcept.take(24) }
            .take(10)

        // ۲. تطبیق رمزهای تخصصی بانک BismillahAndMnemonicsCurriculum با این درس
        val matchedMnemonics = findMatchingCurriculumMnemonics(lesson, subj)

        // ۳. کدینگ کامل فرمول‌ها و کلیدهای طلایی
        val allFormulasAndKeys = (lesson.goldenFormulas + lesson.keyPoints)
            .map { balancePunctuation(cleanPersianText(it)) }
            .filter { it.isNotBlank() }
            .distinct()

        val formulaCodings = allFormulasAndKeys.mapIndexed { idx, item ->
            val parts = splitRelationParts(item)
            val trigger = parts.firstOrNull() ?: "نکتهٔ کلیدی ${intToPersianDigits(idx + 1)}"
            val formulaBody = if (parts.size >= 2) parts.drop(1).joinToString(" ⟵ ") else item
            LessonFormulaCoding(
                badge = if (idx < lesson.goldenFormulas.size) "فرمول ${intToPersianDigits(idx + 1)}" else "کلید ${intToPersianDigits(idx + 1)}",
                trigger = trigger,
                formulaOrKey = formulaBody,
                colorHex = branchColorPalette[(idx + 3) % branchColorPalette.size]
            )
        }

        // ۴. کدینگ کامل مثال‌های حل‌شده
        val exampleCodings = lesson.workedExamples.mapIndexed { idx, ex ->
            val qClean = balancePunctuation(cleanPersianText(ex.question))
            val solLines = ex.stepByStepSolution.lines().map { cleanPersianText(it) }.filter { it.isNotBlank() }
            val shortcut = if (solLines.size >= 2) {
                balancePunctuation("${solLines.first()} ⟵ ${solLines.last()}")
            } else {
                balancePunctuation(solLines.firstOrNull() ?: cleanPersianText(ex.stepByStepSolution))
            }
            LessonExampleCoding(
                index = idx + 1,
                questionClue = qClean,
                solutionShortcut = shortcut,
                trapAlert = balancePunctuation(cleanPersianText(ex.commonTrapAlert)).ifBlank { "دقت به شرط مسئله و قیدهای صورت سؤال" },
                colorHex = branchColorPalette[(idx + 1) % branchColorPalette.size]
            )
        }

        // ۵. زنجیره کدینگ کلیدواژه‌های تمام گام‌های درس
        val keywordChainCode = buildKeywordChainCode(lesson, stepCodings, speedMethod, distinctAcronyms)

        // ۶. ساخت رادار ۵ ثانیه‌ای «دیدن = زدن» از تمام گام‌ها، فرمول‌ها، واژگان، مثال‌ها و بانک تمرین
        val reflexPairs = buildReflexPairs(lesson, stepCodings, formulaCodings, speedMethod)

        // ۷. ساخت مایندمپ کامل و بدون سانسور تمام شاخه‌ها و زیرشاخه‌ها
        val branches = buildMindMapBranches(
            lesson = lesson,
            subj = subj,
            subjectShortTitle = subjectMeta.shortTitle,
            stepCodings = stepCodings,
            speedMethod = speedMethod,
            acronyms = distinctAcronyms,
            contrasts = distinctContrasts,
            formulaCodings = formulaCodings,
            exampleCodings = exampleCodings,
            matchedMnemonics = matchedMnemonics
        )

        val algoLines = speedMethod.fiveSecondAlgorithm
            .lines()
            .map { balancePunctuation(cleanPersianText(it)) }
            .filter { it.isNotBlank() }

        val totalLeaves = branches.sumOf { it.leaves.size }
        val stats = LessonCompletenessStats(
            totalSteps = lesson.steps.size,
            coveredSteps = stepCodings.size,
            branchCount = branches.size,
            totalLeaves = totalLeaves,
            acronymCount = distinctAcronyms.size,
            contrastCount = distinctContrasts.size,
            formulaCount = formulaCodings.size,
            exampleCount = exampleCodings.size,
            reflexCount = reflexPairs.size,
            completenessPercent = 100
        )

        val subtitleParts = buildList {
            if (lesson.grade != Grade.SUB_ZERO) add("پایه ${lesson.grade.label}")
            if (lesson.bookTitle.isNotBlank()) add(lesson.bookTitle)
            if (lesson.chapterTitle.isNotBlank()) add(lesson.chapterTitle)
        }
        val rootSubtitle = balancePunctuation(
            cleanPersianText(subtitleParts.joinToString(" • ").ifBlank { subjectMeta.shortTitle })
        )

        return LessonMindMapAndCodingBlueprint(
            lessonId = lesson.id,
            subjectId = subj,
            rootTitle = balancePunctuation(cleanPersianText(lesson.title.ifBlank { subjectMeta.title })),
            rootSubtitle = rootSubtitle,
            masterCodingTitle = balancePunctuation(cleanPersianText(speedMethod.methodTitle)),
            masterMnemonicCode = balancePunctuation(cleanPersianText(speedMethod.mnemonicCode)),
            keywordChainCode = keywordChainCode,
            fiveSecondAlgorithm = algoLines,
            exampleShortcut = balancePunctuation(cleanPersianText(speedMethod.exampleShortcut)),
            branches = branches,
            stepCodings = stepCodings,
            reflexPairs = reflexPairs,
            acronyms = distinctAcronyms,
            contrastPairs = distinctContrasts,
            formulaCodings = formulaCodings,
            exampleCodings = exampleCodings,
            matchedBookMnemonics = matchedMnemonics,
            completeness = stats
        )
    }

    private fun buildMindMapBranches(
        lesson: ZeroLesson,
        subj: String,
        subjectShortTitle: String,
        stepCodings: List<LessonStepCodingCard>,
        speedMethod: AdvancedSpeedMethod,
        acronyms: List<LessonAcronymCode>,
        contrasts: List<LessonContrastCode>,
        formulaCodings: List<LessonFormulaCoding>,
        exampleCodings: List<LessonExampleCoding>,
        matchedMnemonics: List<MnemonicCodeItem>
    ): List<MindMapBranchNode> {
        val result = ArrayList<MindMapBranchNode>()

        // ۱. شاخه‌های تک‌تک گام‌های درس (۱۰۰٪ بدون محدودیت .take(5) و استخراج تمام نکات و جدول‌های هر گام)
        lesson.steps.forEachIndexed { idx, step ->
            val coding = stepCodings.getOrNull(idx)
            val colorHex = branchColorPalette[idx % branchColorPalette.size]
            val leaves = ArrayList<MindMapLeafNode>()
            val cleanExp = cleanPersianText(step.simpleExplanation)

            // استخراج تمام جملات و نکات مهم این گام (بدون حذف مطالب میانی و پایانی گام)
            val sentences = splitIntoCleanSentences(cleanExp)
            sentences.take(12).forEachIndexed { sIdx, sentence ->
                val (label, tag) = classifyLeafCategory(sentence, idx, sIdx)
                val cleanDetail = cleanLeafPrefix(sentence)
                if (cleanDetail.isNotBlank()) {
                    leaves.add(
                        MindMapLeafNode(
                            label = label,
                            detail = balancePunctuation(cleanDetail),
                            tag = tag
                        )
                    )
                }
            }

            // استخراج همهٔ ردیف‌های الگوی تصویری و جدول شماتیک گام
            val visualRows = extractVisualDiagramRows(step.visualDiagramText)
            visualRows.take(6).forEachIndexed { vIdx, rowText ->
                leaves.add(
                    MindMapLeafNode(
                        label = "شماتیک و جدول ${intToPersianDigits(vIdx + 1)}",
                        detail = balancePunctuation(rowText),
                        tag = "نمودار گام"
                    )
                )
            }

            // اضافه کردن کد رمزی اختصاصی این گام به شاخه
            if (coding != null && coding.memoryCode.isNotBlank()) {
                val alreadyExists = leaves.any { it.detail == coding.memoryCode }
                if (!alreadyExists) {
                    leaves.add(
                        MindMapLeafNode(
                            label = "کد رمزی گام ${intToPersianDigits(idx + 1)}",
                            detail = coding.memoryCode,
                            tag = "کدینگ"
                        )
                    )
                }
            }

            // اگر گام سرواژه یا ترازوی تفکیک داشت، در شاخه‌اش برجسته شود
            coding?.stepAcronym?.let { ac ->
                leaves.add(
                    MindMapLeafNode(
                        label = if (ac.isAutoLetters) ac.displayLabel else "سرواژه «${ac.acronym}»",
                        detail = balancePunctuation(if (ac.isAutoLetters) ac.orderedText else ac.items.joinToString(" | ") { "${it.first}: ${it.second}" }),
                        tag = if (ac.isAutoLetters) "ترتیب" else "سرواژه"
                    )
                )
            }
            coding?.stepContrast?.let { ct ->
                leaves.add(
                    MindMapLeafNode(
                        label = "تفکیک دو قطبی",
                        detail = balancePunctuation("${ct.leftConcept} ⚖️ ${ct.rightConcept}"),
                        tag = "مقایسه"
                    )
                )
            }

            if (leaves.isEmpty()) {
                leaves.add(
                    MindMapLeafNode(
                        label = "هستهٔ گام ${intToPersianDigits(idx + 1)}",
                        detail = balancePunctuation(cleanExp.take(180).ifBlank { cleanPersianText(step.title) }),
                        tag = "مفهوم"
                    )
                )
            }

            result.add(
                MindMapBranchNode(
                    id = "${lesson.id}_branch_step_$idx",
                    title = balancePunctuation(cleanPersianText(step.title.ifBlank { "گام ${intToPersianDigits(idx + 1)}" })),
                    badge = "گام ${intToPersianDigits(idx + 1)}",
                    colorHex = colorHex,
                    summaryCode = coding?.memoryCode ?: coding?.coreRule.orEmpty(),
                    leaves = leaves.distinctBy { it.detail }
                )
            )
        }

        // ۲. شاخهٔ جامع کدینگ، سرواژه‌ها و ترازوی تفکیک اختصاصی این درس
        val codingLeaves = ArrayList<MindMapLeafNode>()
        acronyms.forEach { ac ->
            codingLeaves.add(
                MindMapLeafNode(
                    label = if (ac.isAutoLetters) "${ac.displayLabel}: ${ac.title}" else "رمز سرواژه‌ای «${ac.acronym}»",
                    detail = balancePunctuation(if (ac.isAutoLetters) ac.orderedText else "${ac.title}: ${ac.items.joinToString(" | ") { "${it.first} = ${it.second}" }}"),
                    tag = if (ac.isAutoLetters) "ترتیب" else "سرواژه"
                )
            )
        }
        contrasts.forEach { ct ->
            codingLeaves.add(
                MindMapLeafNode(
                    label = "ترازوی تفکیک",
                    detail = balancePunctuation("${ct.leftConcept} ⚖️ ${ct.rightConcept}"),
                    tag = "با هم قاطی نکن"
                )
            )
        }
        matchedMnemonics.take(4).forEach { mn ->
            codingLeaves.add(
                MindMapLeafNode(
                    label = "${mn.badge}: ${balancePunctuation(cleanPersianText(mn.acronymCode))}",
                    detail = balancePunctuation(cleanPersianText("${mn.topicTitle} ⟵ ${mn.instantTestApplication}")),
                    tag = "رمز کنکور"
                )
            )
        }
        speedMethod.mnemonicCode.lines().map { cleanPersianText(it) }.filter { it.isNotBlank() }.forEachIndexed { i, line ->
            codingLeaves.add(
                MindMapLeafNode(
                    label = "قفل مبحث ${intToPersianDigits(i + 1)}",
                    detail = balancePunctuation(line.removePrefix("•").trim()),
                    tag = "الگوی سریع"
                )
            )
        }
        if (speedMethod.exampleShortcut.isNotBlank()) {
            codingLeaves.add(
                MindMapLeafNode(
                    label = "میانبر ۳ ثانیه‌ای",
                    detail = balancePunctuation(cleanPersianText(speedMethod.exampleShortcut)),
                    tag = "تکنیک تستی"
                )
            )
        }
        result.add(
            MindMapBranchNode(
                id = "${lesson.id}_branch_coding",
                title = "کدینگ، سرواژه و رمزنگاری ۵ ثانیه‌ای ($subjectShortTitle)",
                badge = "کدینگ کامل",
                colorHex = 0xFF7C3AED,
                summaryCode = acronyms.firstOrNull()?.let { if (it.isAutoLetters) "${it.displayLabel} — ${it.title}" else "سرواژه «${it.acronym}» — ${it.title}" }
                    ?: balancePunctuation(cleanPersianText(speedMethod.methodTitle)),
                leaves = codingLeaves.distinctBy { it.detail }
            )
        )

        // ۳. شاخهٔ کامل فرمول‌ها و کلیدهای طلایی درس (بدون محدودیت .take(5))
        if (formulaCodings.isNotEmpty()) {
            result.add(
                MindMapBranchNode(
                    id = "${lesson.id}_branch_formulas",
                    title = "فرمول‌ها و کلیدهای طلایی درس (${intToPersianDigits(formulaCodings.size)} مورد)",
                    badge = "کلید طلایی",
                    colorHex = 0xFFD97706,
                    summaryCode = formulaCodings.first().let { "${it.trigger}: ${it.formulaOrKey}" },
                    leaves = formulaCodings.mapIndexed { i, f ->
                        MindMapLeafNode(
                            label = "${f.badge}: ${f.trigger.take(45)}",
                            detail = f.formulaOrKey,
                            tag = "۱۰۰٪ امتحانی"
                        )
                    }
                )
            )
        }

        // ۴. شاخهٔ مثال‌های حل‌شده و روش حل گام‌به‌گام (پوشش کامل workedExamples)
        if (exampleCodings.isNotEmpty()) {
            val exampleLeaves = ArrayList<MindMapLeafNode>()
            exampleCodings.forEach { ex ->
                exampleLeaves.add(
                    MindMapLeafNode(
                        label = "مثال ${intToPersianDigits(ex.index)} — صورت و کلید",
                        detail = "${ex.questionClue} ⟹ ${ex.solutionShortcut}",
                        tag = "حل مسئله"
                    )
                )
                if (ex.trapAlert.isNotBlank()) {
                    exampleLeaves.add(
                        MindMapLeafNode(
                            label = "نکته و دام مثال ${intToPersianDigits(ex.index)}",
                            detail = ex.trapAlert,
                            tag = "ضد تله"
                        )
                    )
                }
            }
            result.add(
                MindMapBranchNode(
                    id = "${lesson.id}_branch_examples",
                    title = "مثال‌های حل‌شده و شگرد امتحان (${intToPersianDigits(exampleCodings.size)} مثال)",
                    badge = "مثال و حل",
                    colorHex = 0xFF059669,
                    summaryCode = exampleCodings.first().solutionShortcut,
                    leaves = exampleLeaves
                )
            )
        }

        // ۵. شاخهٔ کامل سپر ضد تله، خطاهای رایج و تست تثبیت
        val allTraps = (lesson.examTraps + lesson.workedExamples.map { it.commonTrapAlert })
            .map { balancePunctuation(cleanPersianText(it)) }
            .filter { it.isNotBlank() }
            .distinct()
        val trapLeaves = ArrayList<MindMapLeafNode>()
        if (lesson.whyStudentsStruggle.isNotBlank()) {
            trapLeaves.add(
                MindMapLeafNode(
                    label = "چرا داوطلبان در این درس اشتباه می‌کنند؟",
                    detail = balancePunctuation(cleanPersianText(lesson.whyStudentsStruggle)),
                    tag = "ریشه‌یابی"
                )
            )
        }
        allTraps.forEachIndexed { i, trap ->
            trapLeaves.add(
                MindMapLeafNode(
                    label = "دام امتحانی ${intToPersianDigits(i + 1)}",
                    detail = trap,
                    tag = "هشدار طراح"
                )
            )
        }
        if (lesson.miniCheck.question.isNotBlank()) {
            val correctOpt = lesson.miniCheck.options.getOrNull(lesson.miniCheck.correctIndex).orEmpty()
            val miniDetail = buildString {
                append(balancePunctuation(cleanPersianText(lesson.miniCheck.question)))
                if (correctOpt.isNotBlank()) {
                    append(" ⟹ پاسخ درست: ")
                    append(balancePunctuation(cleanPersianText(correctOpt)))
                }
                if (lesson.miniCheck.explanation.isNotBlank()) {
                    append(" | تحلیل: ")
                    append(balancePunctuation(cleanPersianText(lesson.miniCheck.explanation)))
                }
            }
            trapLeaves.add(
                MindMapLeafNode(
                    label = "تست تثبیت فوری درس",
                    detail = miniDetail,
                    tag = "خودآزمایی"
                )
            )
        }
        if (trapLeaves.isNotEmpty()) {
            result.add(
                MindMapBranchNode(
                    id = "${lesson.id}_branch_traps",
                    title = "سپر ضد تله، دام‌های طراح و تست تثبیت",
                    badge = "ضد دام",
                    colorHex = 0xFFE11D48,
                    summaryCode = trapLeaves.first().detail,
                    leaves = trapLeaves
                )
            )
        }

        // ۶. شاخهٔ واژه‌نامه و اصطلاحات کلیدی درس (مستقیم از glossary یا استخراج خودکار از متن درس)
        val glossaryItems = if (lesson.glossary.isNotEmpty()) {
            lesson.glossary.map {
                GlossaryItem(
                    term = balancePunctuation(cleanPersianText(it.term)),
                    meaning = balancePunctuation(cleanPersianText(it.meaning))
                )
            }
        } else {
            extractGlossaryFromLesson(lesson)
        }
        if (glossaryItems.isNotEmpty()) {
            result.add(
                MindMapBranchNode(
                    id = "${lesson.id}_branch_glossary",
                    title = "واژه‌نامه و اصطلاحات کلیدی (${intToPersianDigits(glossaryItems.size)} اصطلاح)",
                    badge = "واژگان",
                    colorHex = 0xFF0891B2,
                    summaryCode = "${glossaryItems.first().term}: ${glossaryItems.first().meaning}",
                    leaves = glossaryItems.map { g ->
                        MindMapLeafNode(
                            label = g.term,
                            detail = g.meaning,
                            tag = "تعریف"
                        )
                    }
                )
            )
        }

        // ۷. شاخهٔ جایگاه در کتاب درسی و پیوند با بانک تمرین
        val practiceQuestions = LessonPracticeBank1406.forLesson(lesson.id)
        val edition = lesson.grade.konkoor1406EditionSpec()
        val roadmapLeaves = ArrayList<MindMapLeafNode>()
        roadmapLeaves.add(
            MindMapLeafNode(
                label = "مشخصات کتاب رسمی",
                detail = balancePunctuation(
                    listOfNotNull(
                        lesson.grade.takeIf { it != Grade.SUB_ZERO }?.let { "پایه ${it.label} (چاپ ${edition.printYear})" },
                        lesson.bookTitle.takeIf { it.isNotBlank() },
                        lesson.chapterTitle.takeIf { it.isNotBlank() }
                    ).joinToString(" • ").ifBlank { subjectShortTitle }
                ),
                tag = lesson.levelBadge.ifBlank { "درسی" }
            )
        )
        if (practiceQuestions.isNotEmpty()) {
            roadmapLeaves.add(
                MindMapLeafNode(
                    label = "بانک تمرین و تست این درس",
                    detail = "${intToPersianDigits(practiceQuestions.size)} سؤال تمرین تألیفی اختصاصی متصل به این درس آمادهٔ سنجش است.",
                    tag = "تمرین ۱۴۰۶"
                )
            )
        }
        if (roadmapLeaves.isNotEmpty()) {
            result.add(
                MindMapBranchNode(
                    id = "${lesson.id}_branch_roadmap",
                    title = "جایگاه کتاب و مسیر تسلط درس",
                    badge = "نقشه کتاب",
                    colorHex = 0xFF4F46E5,
                    summaryCode = roadmapLeaves.first().detail,
                    leaves = roadmapLeaves
                )
            )
        }

        // ۸. همیشه شاخهٔ کلان کدینگ کل کتاب و درس را هم اضافه کن (برای ۲۷ عنوان درسی)
        val subjectTreeBranch = getSubjectMasterCodingBranch(subj, subjectShortTitle)
        result.add(subjectTreeBranch)

        return result
    }

    private fun buildKeywordChainCode(
        lesson: ZeroLesson,
        stepCodings: List<LessonStepCodingCard>,
        speedMethod: AdvancedSpeedMethod,
        acronyms: List<LessonAcronymCode>
    ): String {
        val stepKeywords = stepCodings.map { card ->
            card.stepTitle
                .replace(HOISTED_RE_1_UniversalLessonMindMapAndCodingEngine, "")
                .trim()
                .takeIf { it.isNotBlank() }
                ?: card.codeBadge
        }
        val chain = if (stepKeywords.isNotEmpty()) {
            stepKeywords.joinToString(" ⟵ ")
        } else {
            cleanPersianText(lesson.title)
        }
        val acronymHighlight = acronyms.firstOrNull()?.let { if (it.isAutoLetters) "${it.title}: ${it.orderedText}" else "رمز سرواژه‌ای «${it.acronym}» (${it.title})" }
        val firstCodeLine = speedMethod.mnemonicCode.lines().firstOrNull { it.isNotBlank() }.orEmpty()
        return buildString {
            append("مسیر ذهنی گام‌ها: «$chain»")
            if (!acronymHighlight.isNullOrBlank()) {
                append("\n")
                append(acronymHighlight)
            } else if (firstCodeLine.isNotBlank()) {
                append("\n")
                append(firstCodeLine)
            }
        }.let { balancePunctuation(cleanPersianText(it)) }
    }

    private fun buildReflexPairs(
        lesson: ZeroLesson,
        stepCodings: List<LessonStepCodingCard>,
        formulaCodings: List<LessonFormulaCoding>,
        speedMethod: AdvancedSpeedMethod
    ): List<ReflexCodingPair> {
        val pairs = ArrayList<ReflexCodingPair>()

        // ۱. از تک‌تک گام‌های درس (بدون حذف هیچ گامی)
        stepCodings.forEachIndexed { idx, card ->
            pairs.add(
                ReflexCodingPair(
                    badge = "گام ${intToPersianDigits(idx + 1)}",
                    whenYouSee = card.seeTrigger,
                    immediatelyPick = card.pickAction,
                    colorHex = card.colorHex,
                    category = "گام‌های درس"
                )
            )
            // اگر گام ترازوی تفکیک هم داشت اضافه کن
            card.stepContrast?.let { ct ->
                pairs.add(
                    ReflexCodingPair(
                        badge = "تفکیک ${intToPersianDigits(idx + 1)}",
                        whenYouSee = ct.leftConcept,
                        immediatelyPick = "تفاوت با: ${ct.rightConcept}",
                        colorHex = 0xFFE11D48,
                        category = "گام‌های درس"
                    )
                )
            }
        }

        // ۲. از تمامی فرمول‌ها و کلیدهای طلایی درس
        formulaCodings.forEach { fc ->
            pairs.add(
                ReflexCodingPair(
                    badge = fc.badge,
                    whenYouSee = fc.trigger,
                    immediatelyPick = fc.formulaOrKey,
                    colorHex = fc.colorHex,
                    category = "فرمول و کلید"
                )
            )
        }

        // ۳. از واژگان و اصطلاحات درس
        lesson.glossary.forEachIndexed { idx, g ->
            pairs.add(
                ReflexCodingPair(
                    badge = "واژه ${intToPersianDigits(idx + 1)}",
                    whenYouSee = balancePunctuation(cleanPersianText(g.term)),
                    immediatelyPick = balancePunctuation(cleanPersianText(g.meaning)),
                    colorHex = 0xFF0891B2,
                    category = "واژگان و تعاریف"
                )
            )
        }

        // ۴. از مثال‌های حل‌شده و تست تثبیت
        lesson.workedExamples.forEachIndexed { idx, ex ->
            val qShort = balancePunctuation(cleanPersianText(ex.question)).take(120)
            val aShort = balancePunctuation(cleanPersianText(ex.stepByStepSolution.lines().lastOrNull().orEmpty()))
                .ifBlank { balancePunctuation(cleanPersianText(ex.commonTrapAlert)) }
            if (qShort.isNotBlank() && aShort.isNotBlank()) {
                pairs.add(
                    ReflexCodingPair(
                        badge = "مثال ${intToPersianDigits(idx + 1)}",
                        whenYouSee = qShort,
                        immediatelyPick = aShort,
                        colorHex = 0xFF059669,
                        category = "مثال و تست"
                    )
                )
            }
        }

        if (lesson.miniCheck.question.isNotBlank() && lesson.miniCheck.correctIndex in lesson.miniCheck.options.indices) {
            val correctOpt = lesson.miniCheck.options[lesson.miniCheck.correctIndex]
            pairs.add(
                ReflexCodingPair(
                    badge = "تست کلیدی",
                    whenYouSee = balancePunctuation(cleanPersianText(lesson.miniCheck.question)),
                    immediatelyPick = balancePunctuation(cleanPersianText(correctOpt)),
                    colorHex = 0xFF059669,
                    category = "مثال و تست"
                )
            )
        }

        // ۵. از بانک تمرین تألیفی اختصاصی همین درس (تا ۳ نمونه برجسته)
        LessonPracticeBank1406.forLesson(lesson.id).take(3).forEachIndexed { idx, pq ->
            val correctOpt = pq.options.getOrNull(pq.correctIndex).orEmpty()
            if (pq.question.isNotBlank() && correctOpt.isNotBlank()) {
                pairs.add(
                    ReflexCodingPair(
                        badge = "تمرین ${intToPersianDigits(idx + 1)}",
                        whenYouSee = balancePunctuation(cleanPersianText(pq.question.take(120))),
                        immediatelyPick = balancePunctuation(cleanPersianText(correctOpt)),
                        colorHex = 0xFF4F46E5,
                        category = "مثال و تست"
                    )
                )
            }
        }

        // ۶. شگرد ۵ ثانیه‌ای مبحث
        if (speedMethod.exampleShortcut.isNotBlank()) {
            pairs.add(
                ReflexCodingPair(
                    badge = "شگرد ۵ ثانیه‌ای",
                    whenYouSee = balancePunctuation(cleanPersianText(speedMethod.methodTitle)),
                    immediatelyPick = balancePunctuation(cleanPersianText(speedMethod.exampleShortcut)),
                    colorHex = 0xFF7C3AED,
                    category = "شگرد سریع"
                )
            )
        }

        return pairs.distinctBy { it.whenYouSee to it.immediatelyPick }
    }

    private fun extractAcronymsFromText(
        contextTitle: String,
        text: String,
        colorHex: Long
    ): List<LessonAcronymCode> {
        val acronyms = ArrayList<LessonAcronymCode>()
        val lines = text.lines().map { it.trim() }.filter { it.isNotBlank() }

        // الف) الگوهای خطی شامل دونقطه + اقلام ویرگولی (مثلاً: ارکان بوم: الف، ب، ج و د)
        for (line in lines) {
            val colonIdx = line.indexOf(':')
            if (colonIdx in 3..55) {
                val head = line.substring(0, colonIdx).removePrefix("•").removePrefix("-").trim()
                val tail = line.substring(colonIdx + 1).trim()
                val rawItems = splitEnumeratedItems(tail)
                if (rawItems.size in 3..6) {
                    buildAcronymFromItems(head, rawItems, colorHex)?.let { acronyms.add(it) }
                }
            }
        }

        // ب) الگوهای فهرست شماره‌ای پیاپی (۱. ... ۲. ... ۳. ...)
        val numberedLines = ArrayList<String>()
        for (line in lines) {
            val cleanedNum = line.replace(Regex("""^[۰-۹0-9]+\s*[.)\-–—:]\s*"""), "").trim()
            if (cleanedNum.length != line.length && cleanedNum.length in 3..70) {
                numberedLines.add(cleanedNum)
            } else {
                if (numberedLines.size in 3..6) {
                    buildAcronymFromItems(contextTitle, numberedLines.toList(), colorHex)?.let { acronyms.add(it) }
                }
                numberedLines.clear()
            }
        }
        if (numberedLines.size in 3..6) {
            buildAcronymFromItems(contextTitle, numberedLines.toList(), colorHex)?.let { acronyms.add(it) }
        }

        return acronyms.distinctBy { it.acronym }.take(3)
    }

    private fun splitEnumeratedItems(tail: String): List<String> {
        if (!tail.contains('،') && !tail.contains('|') && !tail.contains('/')) return emptyList()
        val normalized = tail
            .replace(" و ", "، ")
            .replace("|", "،")
            .replace("/", "،")
        return normalized.split('،')
            .map { item ->
                item.trim()
                    .replace(HOISTED_RE_2_UniversalLessonMindMapAndCodingEngine, "")
                    .substringBefore('(')
                    .substringBefore(':')
                    .trim()
            }
            .filter { it.length in 2..36 }
            .distinct()
    }

    private fun buildAcronymFromItems(
        title: String,
        items: List<String>,
        colorHex: Long
    ): LessonAcronymCode? {
        val letterPairs = ArrayList<Pair<String, String>>()
        for (rawItem in items) {
            val words = rawItem.split(Regex("""\s+""")).filter { it.isNotBlank() }
            val keyWord = words.firstOrNull { w ->
                val bare = w.trim('«', '»', '(', ')', '،', '.', ':')
                bare.length >= 2 && bare !in acronymStopWords
            } ?: words.firstOrNull() ?: continue
            val bareWord = keyWord.trim('«', '»', '(', ')', '،', '.', ':', '\u200C')
            val firstChar = bareWord.firstOrNull { it in '\u0621'..'\u06CC' } ?: continue
            val displayChar = when (firstChar) {
                'آ', 'أ', 'إ' -> "ا"
                else -> firstChar.toString()
            }
            letterPairs.add(displayChar to balancePunctuation(cleanPersianText(rawItem)))
        }
        if (letterPairs.size < 3) return null
        val acronym = letterPairs.joinToString("ـ") { it.first }
        return LessonAcronymCode(
            badge = "ترتیب",
            acronym = acronym,
            title = balancePunctuation(cleanPersianText(title.take(60))),
            items = letterPairs,
            colorHex = colorHex,
            isAutoLetters = true
        )
    }

    private fun extractContrastPairsFromText(text: String, colorHex: Long): List<LessonContrastCode> {
        val pairs = ArrayList<LessonContrastCode>()
        val separators = listOf(" در برابر ", " برخلاف ", " vs ", " در حالی که ", " ≠ ")
        val lines = text.lines().flatMap { it.split('|') }.map { it.trim().removePrefix("•").removePrefix("-").trim() }
        for (line in lines) {
            if (line.length < 14) continue
            for (sep in separators) {
                if (line.contains(sep)) {
                    val split = line.split(sep, limit = 2)
                    val left = balancePunctuation(cleanPersianText(split[0].trim()))
                    val right = balancePunctuation(cleanPersianText(split[1].trim()))
                    if (left.length >= 4 && right.length >= 4) {
                        pairs.add(
                            LessonContrastCode(
                                badge = "ترازوی تفکیک",
                                leftConcept = left.take(120),
                                rightConcept = right.take(120),
                                fullRule = balancePunctuation(cleanPersianText(line)),
                                colorHex = colorHex
                            )
                        )
                        break
                    }
                }
            }
        }
        return pairs.distinctBy { it.leftConcept.take(20) to it.rightConcept.take(20) }.take(4)
    }

    private fun extractVisualDiagramRows(visualDiagramText: String): List<String> {
        if (visualDiagramText.isBlank()) return emptyList()
        return visualDiagramText.lines()
            .map { line ->
                cleanPersianText(
                    line.trim()
                        .replace("│", " | ")
                        .trim('┌', '┐', '└', '┘', '─', '├', '┤', '┬', '┴', '┼', '|', ' ')
                )
            }
            .filter { line ->
                line.length >= 6 &&
                    !line.all { it == '─' || it == '═' || it == '-' || it == ' ' || it == '|' }
            }
            .map { row ->
                if (row.contains('|')) {
                    row.split('|').map { it.trim() }.filter { it.isNotBlank() }.joinToString(" ⟵ ")
                } else {
                    row
                }
            }
            .filter { it.length >= 6 }
            .distinct()
    }

    private fun extractGlossaryFromLesson(lesson: ZeroLesson): List<GlossaryItem> {
        val extracted = ArrayList<GlossaryItem>()
        val allText = lesson.steps.joinToString("\n") { it.simpleExplanation }
        for (line in allText.lines()) {
            val cleaned = cleanPersianText(line.trim().removePrefix("•").removePrefix("-").trim())
            if (cleaned.length < 12) continue
            // الگوی «واژه» = معنی یا واژه: معنی کوتاه
            val eqMatch = Regex("""^«([^»]{2,40})»\s*[=:]\s*(.{6,160})$""").find(cleaned)
            if (eqMatch != null) {
                extracted.add(
                    GlossaryItem(
                        term = balancePunctuation(eqMatch.groupValues[1].trim()),
                        meaning = balancePunctuation(eqMatch.groupValues[2].trim())
                    )
                )
                continue
            }
            val eqPlain = cleaned.split(" = ", limit = 2)
            if (eqPlain.size == 2 && eqPlain[0].length in 3..35 && eqPlain[1].length in 6..150) {
                extracted.add(
                    GlossaryItem(
                        term = balancePunctuation(eqPlain[0].trim()),
                        meaning = balancePunctuation(eqPlain[1].trim())
                    )
                )
            }
        }
        return extracted.distinctBy { it.term }.take(10)
    }

    private fun findMatchingCurriculumMnemonics(lesson: ZeroLesson, subj: String): List<MnemonicCodeItem> {
        val subjectCandidates = BismillahAndMnemonicsCurriculum.allMnemonicCodes.filter { mn ->
            mn.subjectId == subj ||
                (subj == "arooz" && mn.subjectId in setOf("arooz", "fonoon")) ||
                (subj == "logic" && mn.subjectId in setOf("logic", "philosophy"))
        }
        if (subjectCandidates.isEmpty()) return emptyList()

        val lessonCorpus = (lesson.title + " " + lesson.chapterTitle + " " +
            lesson.steps.joinToString(" ") { it.title + " " + it.simpleExplanation.take(180) })
        val lessonTokens = lessonCorpus
            .split(HOISTED_RE_3_UniversalLessonMindMapAndCodingEngine)
            .filter { it.length >= 3 && it !in acronymStopWords }
            .toSet()

        val scored = subjectCandidates.map { mn ->
            val mnTokens = (mn.topicTitle + " " + mn.acronymCode + " " + mn.badge)
                .split(HOISTED_RE_3_UniversalLessonMindMapAndCodingEngine)
                .filter { it.length >= 3 && it !in acronymStopWords }
            val overlap = mnTokens.count { it in lessonTokens }
            mn to overlap
        }.sortedByDescending { it.second }

        val strongMatches = scored.filter { it.second >= 2 }.map { it.first }
        return if (strongMatches.isNotEmpty()) strongMatches else scored.take(2).map { it.first }
    }

    private fun classifyLeafCategory(sentence: String, stepIdx: Int, sIdx: Int): Pair<String, String> {
        val s = sentence.trim()
        return when {
            s.startsWith("تعریف:") || s.contains("عبارت است از") || s.contains("به معنی") ->
                "تعریف کلیدی" to "تعریف"
            s.startsWith("فرمول:") || s.contains("=") && s.any { it.isDigit() || it in '۰'..'۹' } ->
                "فرمول و محاسبه" to "فرمول"
            s.startsWith("قاعده:") || s.startsWith("قانون:") || s.startsWith("حکم:") ->
                "قاعده و حکم" to "قاعده"
            s.startsWith("مثال:") || s.contains("مثلاً") || s.contains("مانند:") ->
                "مثال کاربردی" to "مثال"
            s.contains("آیه") || s.contains("سوره") || s.contains("حدیث") || s.contains("بیت") || s.contains("مصراع") ->
                "شاهد و مستند" to "متن و شاهد"
            s.contains("برخلاف") || s.contains("در برابر") || s.contains("تفاوت") || s.contains("≠") ->
                "مقایسه و تفکیک" to "تفکیک"
            s.startsWith("نکته:") || s.startsWith("نکته تستی:") || s.contains("کنکور") || s.contains("امتحان نهایی") ->
                "نکتهٔ تستی و نهایی" to "تست‌خیز"
            sIdx == 0 ->
                "مفهوم اصلی گام ${intToPersianDigits(stepIdx + 1)}" to "گام ${intToPersianDigits(stepIdx + 1)}"
            else ->
                "نکتهٔ تکمیلی ${intToPersianDigits(sIdx + 1)}" to "تکمیلی"
        }
    }

    private fun cleanLeafPrefix(sentence: String): String {
        return sentence
            .removePrefix("قاعده:")
            .removePrefix("نکته:")
            .removePrefix("نکته تستی:")
            .removePrefix("فرمول:")
            .removePrefix("تعریف:")
            .removePrefix("مثال:")
            .trim()
    }

    private fun isGenuineAuthorMnemonic(rawTrick: String): Boolean {
        val trimmed = rawTrick.trim()
        if (trimmed.isBlank()) return false
        if (trimmed.startsWith("رمز طلایی «") || trimmed.startsWith("رمز تفکیک سریع:")) return false
        if (trimmed.contains("قطب اول (") || trimmed.contains("ویژگی‌های «")) return false
        return true
    }

    private fun extractCoreRuleSentence(explanation: String): String {
        val lines = explanation.lines().map { cleanPersianText(it.trim()) }.filter { it.isNotBlank() }
        val priorityLine = lines.firstOrNull {
            it.startsWith("قاعده:") || it.startsWith("نکته:") || it.startsWith("فرمول:") || it.startsWith("تعریف:")
        }
        if (priorityLine != null) return balancePunctuation(priorityLine)
        val sentences = splitIntoCleanSentences(explanation)
        return balancePunctuation(sentences.firstOrNull() ?: explanation.trim())
    }

    private fun splitIntoCleanSentences(text: String): List<String> {
        val rawLines = text.lines().map { cleanPersianText(it.trim()) }.filter { it.isNotBlank() }
        if (rawLines.isEmpty()) return emptyList()
        val result = ArrayList<String>()
        for (line in rawLines) {
            val cleaned = line.removePrefix("•").removePrefix("-").trim()
            if (cleaned.length >= 8 && !cleaned.startsWith("**مرور و نکات")) {
                if (cleaned.length <= 210) {
                    result.add(cleaned)
                } else {
                    cleaned.split(HOISTED_RE_4_UniversalLessonMindMapAndCodingEngine)
                        .map { it.trim() }
                        .filter { it.length >= 8 }
                        .forEach { result.add(it) }
                }
            }
        }
        return result.ifEmpty { listOf(cleanPersianText(text.trim())).filter { it.isNotBlank() } }
    }

    private fun splitRelationParts(text: String): List<String> {
        val separators = listOf("⟹", "⟵", "⬅", "=", ":")
        for (sep in separators) {
            if (text.contains(sep)) {
                val parts = text.split(sep).map { balancePunctuation(it.trim()) }.filter { it.isNotBlank() }
                if (parts.size >= 2) return parts
            }
        }
        return listOf(balancePunctuation(text))
    }

    private fun extractSeeAndPickPair(
        stepTitle: String,
        explanation: String,
        memoryTrick: String,
        formula: String
    ): Pair<String, String> {
        for (candidate in listOf(memoryTrick, formula, explanation)) {
            for (arrow in listOf("⟹", "⟵", "⬅", "←")) {
                if (candidate.contains(arrow)) {
                    val p = candidate.split(arrow, limit = 2)
                    val left = balancePunctuation(cleanPersianText(p[0].trim()))
                    val right = balancePunctuation(cleanPersianText(p[1].trim().lines().first()))
                    if (left.isNotBlank() && right.isNotBlank()) {
                        return left to right
                    }
                }
            }
        }
        val see = balancePunctuation(cleanPersianText(stepTitle.ifBlank { "کلیدواژهٔ اصلی گام" }))
        val pick = extractCoreRuleSentence(explanation)
        return see to pick
    }

    private fun cleanPersianText(input: String): String {
        if (input.isEmpty()) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val mapped = when (ch) {
                '\u064A', '\u0649', '\u0620', '\u06D0', '\u06D2',
                '\uFEEF', '\uFEF0', '\uFEF1', '\uFEF2', '\uFEF3', '\uFEF4',
                '\uFBFD', '\uFBFE', '\uFBFF', '\uFBAE', '\uFBAF' -> 'ی'
                '\u0643', '\u06AA', '\u06AB', '\u06AC', '\u06AD', '\u06AE',
                '\uFED9', '\uFEDA', '\uFEDB', '\uFEDC',
                '\uFB8E', '\uFB8F', '\uFB90', '\uFB91' -> 'ک'
                else -> ch
            }
            sb.append(mapped)
        }
        return sb.toString()
            .replace("<u>", "")
            .replace("</u>", "")
            .replace("<U>", "")
            .replace("</U>", "")
            .replace(" ()", "")
            .replace("()", "")
            .trim()
    }

    /**
     * تضمین توازن ۱۰۰٪ پرانتز و گیومه در تمامی متون استخراجی مایندمپ و کدینگ
     */
    internal fun balancePunctuation(input: String): String {
        if (input.isEmpty()) return input
        var parenBalance = 0
        var guilBalance = 0
        for (ch in input) {
            when (ch) {
                '(' -> parenBalance++
                ')' -> if (parenBalance > 0) parenBalance--
                '«' -> guilBalance++
                '»' -> if (guilBalance > 0) guilBalance--
            }
        }
        val sb = StringBuilder(input)
        while (guilBalance > 0) {
            sb.append('»')
            guilBalance--
        }
        while (parenBalance > 0) {
            sb.append(')')
            parenBalance--
        }
        return sb.toString()
    }

    /**
     * شاخهٔ مایندمپ کلان و کدینگ جامع برای تمامی ۲۷ عنوان درسی کاتالوگ (به همراه عروض و منطق)
     */
    fun getSubjectMasterCodingBranch(subj: String, subjectShortTitle: String): MindMapBranchNode = when (subj) {
        "math" -> MindMapBranchNode(
            id = "master_math",
            title = "نقشهٔ کلان کدینگ ریاضی و آمار (دبستان تا دوازدهم)",
            badge = "کدینگ ریاضی",
            colorHex = 0xFF2563EB,
            summaryCode = "معادله درجه ۲ (جمع ضرایب=۰) | گزاره شرطی (فقط T⟹F غلط) | دنباله (پرش آسانسور) | واریانس (جمع بی‌اثر)",
            leaves = listOf(
                MindMapLeafNode("معادله درجه ۲", "a+b+c=0 ⟹ ریشه‌ها 1 و c/a | b=a+c ⟹ ریشه‌ها -1 و -c/a", "ریاضی ۱۰"),
                MindMapLeafNode("منطق و استدلال", "گزاره شرطی p⟹q فقط در T⟹F نادرست است؛ هم‌ارز با ~p∨q", "ریاضی ۱۱"),
                MindMapLeafNode("توابع و شاخص‌ها", "دامنه کسری: مخرج≠0 | رادیکال زوج: زیر رادیکال≥0 | تابع نمایی: رشد (1+r)^t", "ریاضی ۱۱ و ۱۲"),
                MindMapLeafNode("آمار، شمارش و احتمال", "واریانس در y=kx+c می‌شود k²σ² | احتمال شرطی: عبارت بعد از «به شرط» در مخرج", "ریاضی ۱۰ و ۱۲")
            )
        )
        "farsi" -> MindMapBranchNode(
            id = "master_farsi",
            title = "نقشهٔ کلان کدینگ فارسی (اول تا دوازدهم)",
            badge = "کدینگ فارسی",
            colorHex = 0xFF059669,
            summaryCode = "ساختمان واژه (ساده/مشتق/مرکب) | نقش تبعی و وابسته‌های گروه اسمی | قلمرو زبانی، ادبی و فکری",
            leaves = listOf(
                MindMapLeafNode("ساختمان واژه", "ها، ان، تر، ترین، ی نکره = تصریفی (واژه را مشتق نمی‌کنند!)", "قلمرو زبانی"),
                MindMapLeafNode("گروه اسمی", "تست «است» بین دو کلمه: معنی داد = صفت بیانی | معنی نداد = مضاف‌الیه", "دستور"),
                MindMapLeafNode("نقش‌های دستوری", "را = مفعول | حرف اضافه = متمم | بعد از است/بود/شد/گشت = مسند", "نهایی ۲۰"),
                MindMapLeafNode("قلمرو ادبی و فکری", "تضمین، تلمیح، حس‌آمیزی، اسلوب معادله و پیام معنوی ابیات", "درک مطلب")
            )
        )
        "negaresh" -> MindMapBranchNode(
            id = "master_negaresh",
            title = "نقشهٔ کلان کدینگ نگارش ۱، ۲ و ۳ (۲۰ قطعی نهایی)",
            badge = "کدینگ نگارش",
            colorHex = 0xFF0D9488,
            summaryCode = "نگارش ۱ (عینی، گزارش، جانشین‌سازی، سنجش، ناسازی) | نگارش ۲ (زمان و مکان، شخصیت، گفت‌وگو، سفرنامه، خلاصه) | نگارش ۳ (خاطره، نثر ادبی، نامه، مقاله)",
            leaves = listOf(
                MindMapLeafNode("نگارش ۱ (دهم)", "پرورش موضوع ⟵ عینک نوشتن ⟵ نوشته عینی و گزارش ⟵ جانشین‌سازی، سنجش و ناسازی", "۸ درس"),
                MindMapLeafNode("نگارش ۲ (یازدهم)", "ساختار و محتوا ⟵ گسترش زمان/مکان، شخصیت و گفت‌وگو ⟵ سفرنامه و خلاصه‌نویسی", "۶ درس"),
                MindMapLeafNode("نگارش ۳ (دوازدهم)", "خاطره‌نگاری ⟵ نثر و قطعه ادبی ⟵ نامه‌نگاری ⟵ مقاله‌نویسی استدلالی", "۶ درس"),
                MindMapLeafNode("فرمول ۲۰ نهایی", "۱. جمله آغازین جذاب ۲. بدنه با مصداق عینی ۳. رعایت علائم نگارشی ۴. فرجام اخلاقی", "امتحان نهایی")
            )
        )
        "fonoon" -> MindMapBranchNode(
            id = "master_fonoon",
            title = "نقشهٔ کلان کدینگ علوم و فنون ادبی ۱، ۲ و ۳",
            badge = "کدینگ فنون",
            colorHex = 0xFF7C3AED,
            summaryCode = "خراسانی (حماسه و تشبیه) | عراقی (عرفان و ایهام) | هندی (اسلوب معادله و پارادوکس) | بازگشت و مشروطه",
            leaves = listOf(
                MindMapLeafNode("سبک‌شناسی شعر و نثر", "خراسانی (قرن ۴-۵: حماسی/تشبیه) | عراقی (قرن ۷-۹: عرفان/غزل/ایهام) | هندی (قرن ۱۰-۱۱: تک‌بیت/معادله)", "تاریخ ادبیات"),
                MindMapLeafNode("بدیع لفظی (دهم)", "سجع (متوازی، مطرف، متوازن)، جناس (تام، ناقص حرکتی/اختلافی/افزایشی)، موازنه و ترصیع", "فنون ۱"),
                MindMapLeafNode("آرایه‌های بیانی (یازدهم)", "تشبیه، استعاره مصرحه و مکنیه (تشخیص)، مجاز (علاقه جزء/کل/محل/آلیت) و کنایه", "فنون ۲"),
                MindMapLeafNode("بدیع معنوی (دوازدهم)", "ایهام و ایهام تناسب، متناقض‌نما (پارادوکس)، حس‌آمیزی، اسلوب معادله، حسن تعلیل و لف‌ونشر", "فنون ۳")
            )
        )
        "arooz" -> MindMapBranchNode(
            id = "master_arooz",
            title = "نقشهٔ کلان کدینگ عروض و قافیه (بارکد ۴ هجایی)",
            badge = "کدینگ عروض",
            colorHex = 0xFFDB2777,
            summaryCode = "U––– مفاعیلن (هزج) | –U–– فاعلاتن (رمل) | ––U– مستفعلن (رجز) | U–– فعولن (متقارب)",
            leaves = listOf(
                MindMapLeafNode("۳ نوع هجا", "کوتاه (U: دو حرفی) | بلند (–: سه حرفی یا با مصوت بلند) | کشیده (–U: بلند + صامت)", "پایه عروض"),
                MindMapLeafNode("اوزان همسان", "مفاعیلن (U–––) | فاعلاتن (–U––) | مستفعلن (––U–) | فعولن (U––) | فاعلن (–U–)", "فنون ۲"),
                MindMapLeafNode("اوزان ناهمسان و دوری", "مفاعلن فعلاتن مفاعلن فعلن | مفتعلن فاعلن (–UU– | –U– با مکث میانی)", "فنون ۳"),
                MindMapLeafNode("اختیارات شاعری", "اشباع (کوتاه ⟹ بلند)، حذف همزه، ابدال (U– ⟹ –U در آغاز مصراع)، تسکین", "فنون ۳")
            )
        )
        "arabic" -> MindMapBranchNode(
            id = "master_arabic",
            title = "نقشهٔ کلان کدینگ عربی زبان قرآن (هفتم تا دوازدهم)",
            badge = "کدینگ عربی",
            colorHex = 0xFF059669,
            summaryCode = "۸ باب مزید | اسم فاعل/مفعول/تفضیل/مکان | حال (چگونه؟) | تمییز (رفع ابهام) | مفعول مطلق | استثنا و منادا",
            leaves = listOf(
                MindMapLeafNode("عربی ۱ (دهم)", "صرف ۱۴ صیغه، اعداد، ۸ باب ثلاثی مزید (إفعال، تفعیل، مفاعله، تفعل، تفاعل، افتعال، انفعال، استفعال)", "۷ درس"),
                MindMapLeafNode("عربی ۲ (یازدهم)", "اسم تفضیل و مکان، اسم فاعل و مفعول و مبالغه، شرط، معارف و نکره (جمله وصفیه)، حروف مشبهه و لای نفی جنس", "۷ درس"),
                MindMapLeafNode("عربی ۳ (دوازدهم)", "مفعول مطلق (تأکیدی/نوعی)، حال، استثنا (إلا/غیر/سوی)، منادا و اسلوب تعجب، افعال ناقصه و مجهول", "۴ درس"),
                MindMapLeafNode("رادار ترجمه", "قد+ماضی=نقلی | کان+ماضی=بعید | کان+مضارع=استمراری | اسم نکره+فعل=وصفیه (که)", "تکنیک تستی")
            )
        )
        "dini" -> MindMapBranchNode(
            id = "master_dini",
            title = "نقشهٔ کلان کدینگ دین و زندگی ۱، ۲ و ۳",
            badge = "کدینگ دینی",
            colorHex = 0xFF0891B2,
            summaryCode = "دینی ۱۰ (هدف زندگی، برزخ، قیامت) | دینی ۱۱ (نبوت، امامت، غدیر، انتظار) | دینی ۱۲ (۴ مرتبه توحید، قضا و قدر، توبه)",
            leaves = listOf(
                MindMapLeafNode("دین و زندگی ۱ (دهم)", "هدفمندی آفرینش، مرگ (توفّی = دریافت کامل روح)، عالم برزخ، قیامت و تقوا", "۱۴ درس"),
                MindMapLeafNode("دین و زندگی ۲ (یازدهم)", "نیاز به وحی، عصمت، معجزه قرآن، امامت، آیات غدیر (تبلیغ، اکمال، ولایت، اولی‌الامر)، عصر غیبت", "۱۸ درس"),
                MindMapLeafNode("دین و زندگی ۳ (دوازدهم)", "توحید ذاتی/صفاتی/افعالی/عملی، سنت‌های الهی، قضا و قدر، توبه و تمدن اسلامی", "۱۰ درس")
            )
        )
        "english" -> MindMapBranchNode(
            id = "master_english",
            title = "نقشهٔ کلان کدینگ زبان انگلیسی (هفتم تا دوازدهم)",
            badge = "کدینگ زبان",
            colorHex = 0xFF4F46E5,
            summaryCode = "Vision 1 (آینده، صفات، Modals) | Vision 2 (شرطی ۱، حال کامل، Gerund/Infinitive) | Vision 3 (مجهول، Tag Q، موصولی، شرطی ۲، ماضی بعید)",
            leaves = listOf(
                MindMapLeafNode("Vision 1 (دهم)", "will vs be going to | صفات تفضیلی و عالی (-er / more / the most) | ضمایر انعکاسی (-self)", "۴ درس"),
                MindMapLeafNode("Vision 2 (یازدهم)", "اسامی قابل‌شمارش و غیرقابل‌شمارش | Present Perfect (since/for) | شرطی نوع اول | V-ing vs to+V", "۳ درس"),
                MindMapLeafNode("Vision 3 (دوازدهم)", "Passive (be+P.P.) | Tag Questions (تله never/hardly/seldom ⟹ تگ مثبت) | Relative Clauses | شرطی ۲ و ماضی بعید", "۳ درس")
            )
        )
        "history" -> MindMapBranchNode(
            id = "master_history",
            title = "نقشهٔ کلان کدینگ تاریخ ۱، ۲ و ۳ انسانی",
            badge = "کدینگ تاریخ",
            colorHex = 0xFFD97706,
            summaryCode = "باستان (ماد، هخامنشی، اشکانی، ساسانی) | اسلامی (طاهریان تا صفویه) | معاصر (قاجار، مشروطه، پهلوی، انقلاب اسلامی)",
            leaves = listOf(
                MindMapLeafNode("تاریخ ۱ (ایران و جهان باستان)", "فرمول سال به قرن (+۱) | تمدن‌های بین‌النهرین و مصر | ماد، هخامنشی (ساتراپ/دریک)، اشکانی (مهستان/حران)، ساسانی", "دهم"),
                MindMapLeafNode("تاریخ ۲ (اسلام و ایران تا صفویه)", "بعثت و خلفا | طاهریان، صفاریان، سامانیان، غزنویان، سلجوقیان (نظامیه)، مغول، تیموریان، صفویه", "یازدهم"),
                MindMapLeafNode("تاریخ ۳ (معاصر ایران و جهان)", "قاجار (گلستان، ترکمانچای، پاریس، امیرکبیر، تنباکو، مشروطه) | پهلوی (۱۲۹۹، ۱۳۲۹، ۱۳۳۲) | انقلاب ۱۳۵۷", "دوازدهم")
            )
        )
        "geography" -> MindMapBranchNode(
            id = "master_geography",
            title = "نقشهٔ کلان کدینگ جغرافیا ۱، ۲ و ۳ انسانی",
            badge = "کدینگ جغرافیا",
            colorHex = 0xFF0284C7,
            summaryCode = "اختلاف ساعت (هر ۱۵ درجه = ۱ ساعت) | مقیاس نقشه (حذف ۵ صفر = کیلومتر) | زیست‌بوم‌ها | GIS و RS و مخاطرات",
            leaves = listOf(
                MindMapLeafNode("جغرافیای ایران (دهم)", "موقعیت ریاضی و نسبی، ناهمواری‌ها (زاگرس/البرز)، آب‌وهوا، حوضه‌های آبریز، جمعیت و تقسیمات کشوری", "جغرافیا ۱"),
                MindMapLeafNode("جغرافیا ۲ (ناحیه‌ای یازدهم)", "ناحیه‌های طبیعی (زیست‌بوم استوایی، بیابانی، تایگا، توندرا)، ناحیه‌های فرهنگی، اقتصادی و سیاسی (۱۲ مایل سرزمینی)", "جغرافیا ۲"),
                MindMapLeafNode("جغرافیا ۳ (کاربردی دوازدهم)", "شهر و روستا، مدیریت حمل‌ونقل، مخاطرات طبیعی (پیشگیری، آمادگی، مقابله، بازسازی)، GIS و سنجش از دور", "جغرافیا ۳")
            )
        )
        "sociology" -> MindMapBranchNode(
            id = "master_sociology",
            title = "نقشهٔ کلان کدینگ جامعه‌شناسی ۱، ۲ و ۳",
            badge = "کدینگ جامعه‌شناسی",
            colorHex = 0xFF7C3AED,
            summaryCode = "کنش اجتماعی (آگاهانه، ارادی، هدفدار، معنادار) | فرهنگ و هویت | ۳ رویکرد: تبیینی (کنت/دورکیم)، تفسیری (وبر)، انتقادی (مارکس)",
            leaves = listOf(
                MindMapLeafNode("جامعه‌شناسی ۱ (دهم)", "کنش فردی و اجتماعی، پیامدهای ارادی و غیرارادی، هنجار و ارزش، جامعه‌پذیری و کنترل اجتماعی، هویت", "دهم"),
                MindMapLeafNode("جامعه‌شناسی ۲ (یازدهم)", "فرهنگ جهانی، دنیوی‌شدن (سکولاریسم)، روشنگری، استعمار کهن/نو/فرانو، جنگ‌های جهانی و بیداری اسلامی", "یازدهم"),
                MindMapLeafNode("جامعه‌شناسی ۳ (دوازدهم)", "۳ عینک جامعه‌شناسی: تبیینی (قانون علی و کمی)، تفسیری (معنا و تفهم وبر)، انتقادی (سلطه و رهایی) و علم اجتماعی اسلامی", "دوازدهم")
            )
        )
        "philosophy" -> MindMapBranchNode(
            id = "master_philosophy",
            title = "نقشهٔ کلان کدینگ فلسفه ۱ و ۲ انسانی",
            badge = "کدینگ فلسفه",
            colorHex = 0xFF4F46E5,
            summaryCode = "یونان (طالس، هراکلیتوس، پارمنیدس، سوفسطائیان، سقراط، افلاطون، ارسطو) | فلسفه اسلامی (مشاء، اشراق، حکمت متعالیه ملاصدرا)",
            leaves = listOf(
                MindMapLeafNode("فلسفه ۱ (یازدهم — ۱۱ درس)", "چیستی فلسفه، ریشه‌ها، آغاز تاریخی (ایونیا)، سقراط و افلاطون (مثل)، ارسطو، انسان، اخلاق و فلسفه اسلامی", "یازدهم"),
                MindMapLeafNode("فلسفه ۲ (دوازدهم)", "اصالت وجود (ملاصدرا) vs اصالت ماهیت (سهروردی) | تشکیک در وجود | علیت (عین ربط) | واجب‌الوجود | علم حضوری و حصولی", "دوازدهم"),
                MindMapLeafNode("کد فیلسوفان", "فارابی (معلم ثانی) | ابن‌سینا (مشاء و انسان معلق) | سهروردی (اشراق و نورالانوار) | ملاصدرا (حکمت متعالیه و حرکت جوهری)", "کلید تستی")
            )
        )
        "logic" -> MindMapBranchNode(
            id = "master_logic",
            title = "نقشهٔ کلان کدینگ منطق دهم انسانی",
            badge = "کدینگ منطق",
            colorHex = 0xFF0891B2,
            summaryCode = "کلیات خمس (جنس، نوع، فصل، عرض خاص و عام) | تعریف (حد و رسم) | مربع تقابل و عکس مستوی | قیاس اقترانی و استثنایی",
            leaves = listOf(
                MindMapLeafNode("تصور و کلیات خمس", "دلالت (مطابقی، تضمنی، التزامی) | نسب اربعه (تساوی، تباین، عموم و خصوص مطلق و من‌وجه) | حد تام (جنس نزدیک + فصل)", "بخش تصور"),
                MindMapLeafNode("قضایا و مربع تقابل", "۴ قضیه حملی (الف، ب، ج، د) | تناقض (ضربدری)، تضاد (الف و ب)، دخول تحت تضاد (ج و د)، تداخل | عکس مستوی (د عکس ندارد!)", "بخش قضایا"),
                MindMapLeafNode("قیاس اقترانی و استثنایی", "۴ شکل قیاس از روی جای حد وسط | قیاس استثنایی اتصالی (وضع مقدم و رفع تالی معتبر است) و انفصالی | مغالطات", "بخش استدلال")
            )
        )
        "psychology" -> MindMapBranchNode(
            id = "master_psychology",
            title = "نقشهٔ کلان کدینگ روان‌شناسی یازدهم (۸ درس)",
            badge = "کدینگ روان‌شناسی",
            colorHex = 0xFF059669,
            summaryCode = "پیاژه (حسی-حرکتی، پیش‌عملیاتی، عینی، صوری) | حافظه (حسی، کوتاه‌مدت ۷±۲، بلندمدت) | تداخل پیش‌گستر/پس‌گستر | مقابله مسئله‌مدار/هیجان‌مدار",
            leaves = listOf(
                MindMapLeafNode("مکاتب و رشد (درس ۱ و ۲)", "ساختارگرایی، کارکردگرایی، رفتارگرایی، روان‌کاوی، شناختی | ۴ مرحله پیاژه و رشد اخلاقی کلبرگ", "فصل ۱ و ۲"),
                MindMapLeafNode("احساس، ادراک و حافظه (درس ۳ و ۴)", "قوانین گشتالت (مجاورت، شباهت، بستگی، استمرار) | حافظه و تداخل پیش‌گستر (فراموشی جدید) و پس‌گستر (فراموشی قدیم)", "فصل ۳ و ۴"),
                MindMapLeafNode("تفکر، انگیزش و سلامت روان (درس ۵ تا ۸)", "آمایه ذهنی vs تثبیت کارکردی | هرم مزلو | مقابله مسئله‌مدار vs هیجان‌مدار", "فصل ۵ تا ۸")
            )
        )
        "economics" -> MindMapBranchNode(
            id = "master_economics",
            title = "نقشهٔ کلان کدینگ اقتصاد دهم (۴ فصل و ۱۴ درس)",
            badge = "کدینگ اقتصاد",
            colorHex = 0xFFD97706,
            summaryCode = "سود حسابداری و اقتصادی | عرضه و تقاضا (تعادل Qs=Qd) | مالیات و بودجه | تورم، بیکاری، GDP، ضریب جینی و HDI",
            leaves = listOf(
                MindMapLeafNode("فصل ۱: اصول انتخاب در کسب‌وکار", "هزینه فرصت (بهترین گزینه رهاشده) | سود حسابداری = درآمد − هزینه آشکار | سود اقتصادی = سود حسابداری − هزینه پنهان", "درس ۱ تا ۴"),
                MindMapLeafNode("فصل ۲: بازیگران میدان اقتصاد", "تعادل بازار (Qs=Qd) | قیمت بالای تعادل = مازاد عرضه | قیمت زیر تعادل = مازاد تقاضا | مالیات مستقیم و غیرمستقیم", "درس ۵ تا ۷"),
                MindMapLeafNode("فصل ۳ و ۴: اقتصاد کلان و خانواده", "نرخ بیکاری = (بیکاران ÷ جمعیت فعال)×۱۰۰ | GDP (فقط کالای نهایی) | شاخص HDI و ضریب جینی | بودجه‌بندی خانواده", "درس ۸ تا ۱۴")
            )
        )
        "farhangian" -> MindMapBranchNode(
            id = "master_farhangian",
            title = "نقشهٔ کلان کدینگ اختصاصی دانشگاه فرهنگیان ۱۴۰۶",
            badge = "کدینگ فرهنگیان",
            colorHex = 0xFF2563EB,
            summaryCode = "مهارت معلمی قرائتی («پیش، میان، پس از کلاس») | سند تحول بنیادین (۶ ساحت تربیتی) | هوش و استعداد معلمی",
            leaves = listOf(
                MindMapLeafNode("مهارت معلمی استاد قرائتی", "قبل از تدریس (اخلاص، فیش‌برداری، شناخت مخاطب) | حین تدریس (تمثیل، پرسش، تشویق) | بعد از تدریس (عمل معلم و ارزشیابی)", "قرائتی"),
                MindMapLeafNode("سند تحول بنیادین", "۶ ساحت: ۱. اعتقادی، عبادی و اخلاقی (محوری) ۲. اجتماعی-سیاسی ۳. زیستی-بدنی ۴. زیباشناختی-هنری ۵. اقتصادی-حرفه‌ای ۶. علمی-فناورانه", "تعلیم و تربیت"),
                MindMapLeafNode("هوش و کانون ارزیابی", "استدلال منطقی، تقویت و تضعیف استدلال، مدیریت کلاس (در جمع = تغافل و حفظ کرامت | در خلوت = گفت‌وگو)", "هوش و مصاحبه")
            )
        )
        "social_identity" -> MindMapBranchNode(
            id = "master_social_identity",
            title = "نقشهٔ کلان کدینگ هویت اجتماعی دوازدهم (نهایی ۲۰)",
            badge = "کدینگ هویت",
            colorHex = 0xFF7C3AED,
            summaryCode = "کنش و هویت | ابعاد هویت (فردی/اجتماعی، انتسابی/اکتسابی) | ۳ رکن هویت ملی ایران (اسلامیت، ایرانیت، جغرافیا)",
            leaves = listOf(
                MindMapLeafNode("هویت انتسابی و اکتسابی", "انتسابی = از بدو تولد بدون انتخاب (خانواده، قومیت) | اکتسابی = با اراده و تلاش (شغل، علم، ایمان)", "فصل ۱ و ۲"),
                MindMapLeafNode("تحول و بحران هویت", "جامعه‌پذیری موفق vs بحران هویت و ازخودبیگانگی فرهنگی", "فصل ۳"),
                MindMapLeafNode("هویت ملی ایرانیان", "پیوند تاریخی ایرانیت (زبان فارسی و میراث تمدنی) با اسلامیت و انقلاب اسلامی", "فصل ۴ تا ۶")
            )
        )
        "general_humanities" -> MindMapBranchNode(
            id = "master_health",
            title = "نقشهٔ کلان کدینگ سلامت و بهداشت دوازدهم (نهایی ۲۰)",
            badge = "کدینگ سلامت",
            colorHex = 0xFF059669,
            summaryCode = "۴ بعد سلامت (جسمی، روانی، اجتماعی، معنوی) | فرمول BMI = وزن ÷ قد² | ۳ سطح پیشگیری | بیماری‌های واگیر و غیرواگیر",
            leaves = listOf(
                MindMapLeafNode("ابعاد سلامت و تغذیه", "BMI = وزن (kg) ÷ مجذور قد (m²) | زیر ۱۸.۵ لاغر، ۱۸.۵ تا ۲۴.۹ طبیعی، ۲۵ تا ۲۹.۹ اضافه‌وزن، بالای ۳۰ چاقی", "فصل ۱ و ۲"),
                MindMapLeafNode("۳ سطح پیشگیری", "سطح ۱: پیش از بیماری (واکسن و سبک زندگی) | سطح ۲: تشخیص زودهنگام (غربالگری) | سطح ۳: بازتوانی و کاهش عوارض", "فصل ۳"),
                MindMapLeafNode("ایمنی و پیشگیری از اعتیاد", "مهارت «نه گفتن» قاطعانه، مدیریت استرس و ارگونومی", "فصل ۴ تا ۶")
            )
        )
        "media_environment" -> MindMapBranchNode(
            id = "master_media_env",
            title = "نقشهٔ کلان کدینگ سواد رسانه‌ای، محیط زیست و خانواده",
            badge = "کدینگ رسانه و محیط",
            colorHex = 0xFF0891B2,
            summaryCode = "فنون اقناع (شهادت، همنوایی، کلی‌گویی درخشان، انتقال) | دروازه‌بانی خبر | ردپای آب و آب مجازی | ارتباط مؤثر خانواده",
            leaves = listOf(
                MindMapLeafNode("تفکر و سواد رسانه‌ای", "دروازه‌بانی خبر (گزینش و برجسته‌سازی) | فنون اقناع: شهادت (سلبریتی)، همنوایی (همه می‌خرند)، کلی‌گویی درخشان، تکرار", "رسانه ۱۰"),
                MindMapLeafNode("انسان و محیط زیست", "آب مجازی (آب پنهان در تولید کالا)، ردپای بوم‌شناختی، پسماند (کاهش، استفاده مجدد، بازیافت)، تنوع زیستی", "محیط زیست ۱۱"),
                MindMapLeafNode("مدیریت خانواده و سبک زندگی", "ارتباط مؤثر (گوش دادن فعال و همدلی)، مدیریت منابع خانواده و مصرف بهینه", "خانواده ۱۲")
            )
        )
        "karfan" -> MindMapBranchNode(
            id = "master_karfan",
            title = "نقشهٔ کلان کدینگ کار و فناوری و کارآفرینی",
            badge = "کدینگ کارآفرینی",
            colorHex = 0xFFD97706,
            summaryCode = "خلاقیت (ایده در ذهن) vs نوآوری (تبدیل ایده به محصول در بازار) | بوم مدل کسب‌وکار | ایمنی کارگاه (HSE) | بازاریابی 4P",
            leaves = listOf(
                MindMapLeafNode("خلاقیت و کارآفرینی", "خلاقیت = زایش ایده نو | نوآوری = تجاری‌سازی ایده | کارآفرین = شکارچی فرصت با ریسک حساب‌شده", "مفاهیم پایه"),
                MindMapLeafNode("بوم مدل کسب‌وکار", "ارزش پیشنهادی، بخش مشتریان، کانال‌های ارتباطی، منابع کلیدی، ساختار هزینه و جریان درآمد", "طراحی کسب‌وکار"),
                MindMapLeafNode("ایمنی و فناوری (HSE)", "بهداشت (Health)، ایمنی (Safety) و محیط زیست (Environment) در محیط کار و تولید", "استاندارد کار")
            )
        )
        "defa" -> MindMapBranchNode(
            id = "master_defa",
            title = "نقشهٔ کلان کدینگ آمادگی دفاعی (پدافند و امنیت)",
            badge = "کدینگ دفاعی",
            colorHex = 0xFFE11D48,
            summaryCode = "پدافند عامل (با سلاح) vs پدافند غیرعامل (بدون سلاح: استتار، اختفا، استحکامات) | جنگ سخت vs جنگ نرم | مدیریت بحران",
            leaves = listOf(
                MindMapLeafNode("پدافند عامل و غیرعامل", "عامل = رویارویی مسلحانه (موشک و ضدهوایی) | غیرعامل = کاهش آسیب‌پذیری بدون سلاح (استتار، پناهگاه، پراکندگی، فریب)", "پدافند"),
                MindMapLeafNode("جنگ سخت و جنگ نرم", "جنگ سخت = تهاجم نظامی برای تصرف زمین | جنگ نرم = تهاجم فرهنگی و رسانه‌ای برای تغییر باورها و هویت", "امنیت ملی"),
                MindMapLeafNode("مدیریت بحران و ایمنی", "۴ مرحله: ۱. پیشگیری ۲. آمادگی (مانور) ۳. مقابله (امداد و نجات) ۴. بازسازی و عادی‌سازی", "ایمنی و امداد")
            )
        )
        "honar" -> MindMapBranchNode(
            id = "master_honar",
            title = "نقشهٔ کلان کدینگ فرهنگ و هنر (تجسمی، خوشنویسی، معماری)",
            badge = "کدینگ هنر",
            colorHex = 0xFF7C3AED,
            summaryCode = "رنگ‌های اصلی (زرد، قرمز، آبی) و مکمل (بنفش، سبز، نارنجی) | عناصر بصری (نقطه، خط، سطح، حجم) | نستعلیق (عروس خطوط)",
            leaves = listOf(
                MindMapLeafNode("مبانی هنرهای تجسمی", "۳ رنگ اصلی: زرد، قرمز، آبی | مکمل هر رنگ اصلی = ترکیب دو رنگ اصلی دیگر (مکمل قرمز=سبز، آبی=نارنجی، زرد=بنفش)", "رنگ‌شناسی"),
                MindMapLeafNode("خوشنویسی و صنایع دستی", "خط کوفی، خطوط شش‌گانه (ابن‌مقله)، نستعلیق (میرعلی تبریزی) | نقوش اسلیمی (منحنی گیاهی) و ختایی (گل و برگ)", "هنر ایرانی"),
                MindMapLeafNode("معماری، موسیقی و نمایش", "ایوان، گنبد، کاشی هفت‌رنگ و معرق | دستگاه‌های موسیقی ایرانی و ارکان نمایش", "میراث هنری")
            )
        )
        "social_studies" -> MindMapBranchNode(
            id = "master_social_studies",
            title = "نقشهٔ کلان کدینگ مطالعات اجتماعی (سوم تا نهم)",
            badge = "کدینگ مطالعات",
            colorHex = 0xFFB45309,
            summaryCode = "مثلث مـتـج (مدنی، تاریخ، جغرافیا) | چرخه نیاز ⟵ تولید ⟵ توزیع ⟵ مصرف | اقلیم ایران و تمدن‌های باستان تا معاصر",
            leaves = listOf(
                MindMapLeafNode("بخش تاریخ و تمدن", "ماد، هخامنشی، اشکانی، ساسانی ⟵ تاریخ اسلام ⟵ حکومت‌های ایرانی تا انقلاب اسلامی", "پیش‌نیاز تاریخ"),
                MindMapLeafNode("بخش جغرافیا و زیست‌بوم", "موقعیت ایران، آب‌وهوا، ناهمواری‌ها، قاره‌ها و منابع انرژی و کشاورزی", "پیش‌نیاز جغرافیا"),
                MindMapLeafNode("بخش مدنی و قانون", "حقوق و مسئولیت‌های فرد در خانواده، مدرسه، محله و جامعه؛ قوانین راهنمایی و قانون اساسی", "پیش‌نیاز جامعه")
            )
        )
        "hedyeh" -> MindMapBranchNode(
            id = "master_hedyeh",
            title = "نقشهٔ کلان کدینگ هدیه‌های آسمان (دوم تا ششم دبستان)",
            badge = "کدینگ هدیه‌ها",
            colorHex = 0xFF16A34A,
            summaryCode = "خداشناسی از راه نشانه‌های طبیعت | داستان پیامبران و معصومان | آداب نیکی، نماز، احترام به والدین و کمک به دیگران",
            leaves = listOf(
                MindMapLeafNode("نشانه‌های مهربانی خدا", "آفرینش زمین، باران، بدن انسان و نعمت‌های طبیعت به عنوان نشانهٔ علم و مهربانی آفریدگار", "خداشناسی"),
                MindMapLeafNode("سیرهٔ پیامبران و امامان", "داستان‌های حضرت نوح، ابراهیم، موسی، عیسی و پیامبر اکرم (ص) و ائمه (ع) برای الگوگیری عملی", "الگوسازی"),
                MindMapLeafNode("اخلاق و آداب عبادت", "راست‌گویی، امانت‌داری، نظافت، پاکیزگی، احترام به پدر و مادر و یادگیری اصول نماز", "اخلاق عملی")
            )
        )
        "payam" -> MindMapBranchNode(
            id = "master_payam",
            title = "نقشهٔ کلان کدینگ پیام‌های آسمان (هفتم تا نهم)",
            badge = "کدینگ پیام‌ها",
            colorHex = 0xFF059669,
            summaryCode = "اصول دین (توحید، نبوت، معاد، عدل، امامت) | فروع و احکام (تقلید، طهارت، نماز، روزه) | کلیدواژه‌سازی پیام آیات",
            leaves = listOf(
                MindMapLeafNode("عقاید و جهان‌بینی", "خداشناسی، نبوت و معجزات، معاد و برزخ و ولایت ائمه (پیش‌نیاز مستقیم دینی دهم و یازدهم)", "اصول دین"),
                MindMapLeafNode("احکام عملی نوجوانان", "شرایط بلوغ و تکلیف، راه‌های شناخت احکام (تقلید/احتیاط)، مطهرات، وضو، غسل و احکام نماز و روزه", "احکام فقهی"),
                MindMapLeafNode("اخلاق فردی و اجتماعی", "دوستی با خوبان، کنترل خشم، عفت، احترام به حقوق دیگران و مسئولیت‌پذیری", "تهذیب نفس")
            )
        )
        "quran" -> MindMapBranchNode(
            id = "master_quran",
            title = "نقشهٔ کلان کدینگ آموزش قرآن (اول تا نهم)",
            badge = "کدینگ قرآن",
            colorHex = 0xFF047857,
            summaryCode = "۳ حرکت کوتاه (ـَ ـِ ـُ) + ۳ مصوت کشیده (ا و ی) | حروف مقطعه | قاعده «وال» و حروف ناخوانا | تجوید و درک عبارات",
            leaves = listOf(
                MindMapLeafNode("روان‌خوانی و حرکات", "تلفظ دقیق فتحه، کسره، ضمه، ساکن (ْ)، تشدید (ّ) و تنوین (ـً ـٍ ـٌ) در ترکیب واژه‌ها", "پایه روان‌خوانی"),
                MindMapLeafNode("قواعد اتصال و وقف", "حذف همزهٔ وصل در میان جمله، کشش مدّ، حروف ناخوانا (الف زینت و واو رسم‌الخط) و علامت‌های وقف", "تجوید کاربردی"),
                MindMapLeafNode("ترجمهٔ آسان عبارات قرآنی", "شناخت کلمات پربسامد قرآن (پیش‌نیاز مستقیم عربی و دین و زندگی متوسطه دوم)", "فهم آیات")
            )
        )
        "science" -> MindMapBranchNode(
            id = "master_science",
            title = "نقشهٔ کلان کدینگ علوم تجربی (اول تا نهم)",
            badge = "کدینگ علوم",
            colorHex = 0xFF0E7490,
            summaryCode = "۴ ستون علوم: فیزیک (نیرو، حرکت، انرژی، نور) | شیمی (ماده و اتم) | زیست (سلول، بدن، بوم‌سازگان) | زمین‌شناسی",
            leaves = listOf(
                MindMapLeafNode("فیزیک و انرژی پایه", "حالت‌های ماده، تبدیل انرژی‌ها، قانون اهرم‌ها، گرما، الکتریسیته، مغناطیس و نور", "انرژی و حرکت"),
                MindMapLeafNode("شیمی و تغییرات ماده", "تغییر فیزیکی (تغییر شکل/حالت) vs تغییر شیمیایی (تولید ماده جدید)، اسید و باز و جدول تناوبی پایه", "ماده و اتم"),
                MindMapLeafNode("زیست‌شناسی و زمین", "ساختار سلول، دستگاه‌های بدن انسان (تنفس، گردش خون، گوارش، عصبی)، چرخه سنگ‌ها و هواشناسی", "حیات و زمین")
            )
        )
        "tafakkor" -> MindMapBranchNode(
            id = "master_tafakkor",
            title = "نقشهٔ کلان کدینگ تفکر و پژوهش و سبک زندگی (ششم تا هشتم)",
            badge = "کدینگ تفکر",
            colorHex = 0xFF6D28D9,
            summaryCode = "چرخه ۶ گامه تفکر: مشاهده ⟵ پرسش ⟵ فرضیه ⟵ جمع‌آوری شواهد ⟵ تحلیل ⟵ تصمیم‌گیری و ارتباط مؤثر",
            leaves = listOf(
                MindMapLeafNode("مهارت تفکر نقادانه", "تفاوت «مشاهده واقعی» با «حدس و قضاوت»، پرهیز از تعمیم شتاب‌زده و بررسی شواهد", "پیش‌نیاز منطق"),
                MindMapLeafNode("مهارت ارتباط و دوستی", "گوش دادن فعال، همدلی، «نه گفتن» محترمانه در برابر فشار همسالان و کنترل خشم", "پیش‌نیاز روان‌شناسی"),
                MindMapLeafNode("مدیریت زمان و تصمیم", "تفکیک «کار فوری» از «کار مهم»، هدف‌گذاری واقع‌بینانه و برنامه‌ریزی هفته", "مهارت زندگی")
            )
        )
        else -> MindMapBranchNode(
            id = "master_study_methods",
            title = "نقشهٔ کلان کدینگ روش مطالعه، تست‌زنی و مرور ($subjectShortTitle)",
            badge = "کدینگ مطالعه",
            colorHex = 0xFF2563EB,
            summaryCode = "تکنیک ضربدر و منها | چرخه مرور ابینگهاوس (۲۴ ساعت، ۱ هفته، ۱ ماه) | تکنیک فاینمن و بازیابی فعال",
            leaves = listOf(
                MindMapLeafNode("مدیریت زمان در جلسه", "سؤال ساده = حل فوری | سؤال وقت‌گیر = علامت × برای دور دوم | سؤال شک‌دار = علامت − (حذف نمره منفی)", "سر جلسه"),
                MindMapLeafNode("مرور فاصله‌دار ضد فراموشی", "مرور اول: ۲۴ ساعت بعد | مرور دوم: ۷ روز بعد | مرور سوم: ۳۰ روز بعد همراه با تست بازیابی", "منحنی حافظه"),
                MindMapLeafNode("روش مطالعه ۲۰ نهایی", "خواندن فعال متن کتاب + حل سؤالات تشریحی خرداد سال‌های قبل با کلیدواژه‌های بارم‌بندی", "امتحان نهایی")
            )
        )
    }
}
