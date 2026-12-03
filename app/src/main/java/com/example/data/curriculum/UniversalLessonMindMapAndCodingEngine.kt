package com.example.data.curriculum

import java.util.concurrent.ConcurrentHashMap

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

data class LessonStepCodingCard(
    val stepIndex: Int,
    val codeBadge: String,
    val stepTitle: String,
    val coreRule: String,
    val memoryCode: String,
    val seeTrigger: String,
    val pickAction: String,
    val colorHex: Long
)

data class ReflexCodingPair(
    val badge: String,
    val whenYouSee: String,
    val immediatelyPick: String,
    val colorHex: Long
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
    val reflexPairs: List<ReflexCodingPair>
)

/**
 * موتور جامع تولید «مایندمپ رنگی تعاملی» و «کدینگ و رمزنگاری حافظه»
 * برای تک‌تک درس‌ها و تمامی ۲۱ عنوان درسی کنکور انسانی، امتحان نهایی و دانشگاه فرهنگیان.
 */
object UniversalLessonMindMapAndCodingEngine {

    private val blueprintCache = ConcurrentHashMap<String, LessonMindMapAndCodingBlueprint>()

    // پالت ۸ رنگ زنده و استاندارد Material 3 برای شاخه‌های مایندمپ و کارت‌های کدینگ
    val branchColorPalette: List<Long> = listOf(
        0xFF2563EB, // آبی سلطنتی (گام ۱ / مفهوم پایه)
        0xFF059669, // سبز زمردی (گام ۲ / فرمول و قاعده)
        0xFF7C3AED, // بنفش یاقوتی (گام ۳ / کدینگ و قصر حافظه)
        0xFFD97706, // کهربایی طلایی (گام ۴ / کلیدواژه تستی)
        0xFFE11D48, // سرخ یاقوتی (سپر ضد تله و دام کنکور)
        0xFF0891B2, // فیروزه‌ای تیره (نکات تکمیلی و مقایسه‌ای)
        0xFF4F46E5, // نیلی عمیق (نقشه کلان فصل)
        0xFF0D9488  // سبز-آبی (جمع‌بندی نهایی ۲۰)
    )

    fun getBlueprintForLesson(lesson: ZeroLesson): LessonMindMapAndCodingBlueprint {
        return blueprintCache.getOrPut(lesson.id) {
            buildBlueprint(lesson)
        }
    }

    private fun buildBlueprint(lesson: ZeroLesson): LessonMindMapAndCodingBlueprint {
        val subj = if (lesson.isAroozLesson()) "arooz" else lesson.normalizedSubjectId()
        val speedMethod = AdvancedMnemonicEngine.getMethodForLesson(lesson)
        val subjectMeta = SubjectCatalog.getSubjectById(lesson.normalizedSubjectId())

        // ۱. ساخت کارت‌های کدینگ برای تک‌تک گام‌های درس
        val stepCodings = lesson.steps.mapIndexed { idx, step ->
            val colorHex = branchColorPalette[idx % branchColorPalette.size]
            val cleanTitle = step.title.ifBlank { "بخش ${intToPersianDigits(idx + 1)}" }
            val coreRule = extractCoreRuleSentence(step.simpleExplanation)
            val memoryCode = when {
                step.memoryTrick.isNotBlank() -> step.memoryTrick.trim()
                lesson.goldenFormulas.getOrNull(idx)?.isNotBlank() == true -> lesson.goldenFormulas[idx].trim()
                else -> synthesizeMnemonicFromStep(cleanTitle, coreRule, subj)
            }
            val (seeTrigger, pickAction) = extractSeeAndPickPair(
                stepTitle = cleanTitle,
                explanation = step.simpleExplanation,
                memoryTrick = memoryCode,
                formula = lesson.goldenFormulas.getOrNull(idx).orEmpty()
            )
            LessonStepCodingCard(
                stepIndex = idx + 1,
                codeBadge = "کد ${intToPersianDigits(idx + 1)}",
                stepTitle = cleanTitle,
                coreRule = coreRule,
                memoryCode = memoryCode,
                seeTrigger = seeTrigger,
                pickAction = pickAction,
                colorHex = colorHex
            )
        }

        // ۲. ساخت زنجیره کدینگ کلیدواژه‌های درس
        val keywordChainCode = buildKeywordChainCode(lesson, stepCodings, speedMethod)

        // ۳. ساخت جفت‌های «دیدن = زدن» در ۵ ثانیه (از فرمول‌های طلایی، گام‌ها، تست پایانی و موتور کدینگ)
        val reflexPairs = buildReflexPairs(lesson, stepCodings, speedMethod)

        // ۴. ساخت شاخه‌های رنگی مایندمپ اختصاصی درس
        val branches = buildMindMapBranches(lesson, subj, subjectMeta.shortTitle, stepCodings, speedMethod)

        val algoLines = speedMethod.fiveSecondAlgorithm
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }

        return LessonMindMapAndCodingBlueprint(
            lessonId = lesson.id,
            subjectId = subj,
            rootTitle = lesson.title.ifBlank { subjectMeta.title },
            rootSubtitle = lesson.chapterTitle.ifBlank { lesson.bookTitle.ifBlank { subjectMeta.shortTitle } },
            masterCodingTitle = speedMethod.methodTitle,
            masterMnemonicCode = speedMethod.mnemonicCode,
            keywordChainCode = keywordChainCode,
            fiveSecondAlgorithm = algoLines,
            exampleShortcut = speedMethod.exampleShortcut,
            branches = branches,
            stepCodings = stepCodings,
            reflexPairs = reflexPairs
        )
    }

    private fun buildMindMapBranches(
        lesson: ZeroLesson,
        subj: String,
        subjectShortTitle: String,
        stepCodings: List<LessonStepCodingCard>,
        speedMethod: AdvancedSpeedMethod
    ): List<MindMapBranchNode> {
        val result = ArrayList<MindMapBranchNode>()

        // شاخه‌های گام‌به‌گام خود درس (تا حداکثر ۵ شاخه اصلی از گام‌های درس)
        lesson.steps.take(5).forEachIndexed { idx, step ->
            val coding = stepCodings.getOrNull(idx)
            val colorHex = branchColorPalette[idx % branchColorPalette.size]
            val leaves = ArrayList<MindMapLeafNode>(4)

            val sentences = splitIntoCleanSentences(step.simpleExplanation)
            if (sentences.isNotEmpty()) {
                leaves.add(
                    MindMapLeafNode(
                        label = "مفهوم کلیدی",
                        detail = sentences.first(),
                        tag = "گام ${intToPersianDigits(idx + 1)}"
                    )
                )
            }
            val ruleLine = step.simpleExplanation.lines()
                .map { it.trim() }
                .firstOrNull { it.startsWith("قاعده:") || it.startsWith("نکته:") || it.startsWith("فرمول:") || it.contains("⟹") || it.contains("=") }
                ?: sentences.getOrNull(1)
            if (!ruleLine.isNullOrBlank()) {
                leaves.add(
                    MindMapLeafNode(
                        label = "قاعده و حکم",
                        detail = ruleLine.removePrefix("قاعده:").removePrefix("نکته:").trim(),
                        tag = "قاعده"
                    )
                )
            }
            if (coding != null && coding.memoryCode.isNotBlank()) {
                leaves.add(
                    MindMapLeafNode(
                        label = "کد رمزی حافظه",
                        detail = coding.memoryCode,
                        tag = "کدینگ"
                    )
                )
            }
            if (step.visualDiagramText.isNotBlank()) {
                val diagLine = step.visualDiagramText.lines()
                    .map { it.trim().trim('┌', '┐', '└', '┘', '│', '─', '├', '┤') }
                    .firstOrNull { it.length in 6..120 }
                if (!diagLine.isNullOrBlank()) {
                    leaves.add(
                        MindMapLeafNode(
                            label = "الگوی تصویری",
                            detail = diagLine,
                            tag = "شماتیک"
                        )
                    )
                }
            }

            result.add(
                MindMapBranchNode(
                    id = "${lesson.id}_branch_step_$idx",
                    title = step.title.ifBlank { "شاخه ${intToPersianDigits(idx + 1)}" },
                    badge = "شاخه ${intToPersianDigits(idx + 1)}",
                    colorHex = colorHex,
                    summaryCode = coding?.memoryCode ?: coding?.coreRule.orEmpty(),
                    leaves = leaves
                )
            )
        }

        // شاخه فرمول‌ها و کلیدهای طلایی درس
        val formulasAndPoints = (lesson.goldenFormulas + lesson.keyPoints)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        if (formulasAndPoints.isNotEmpty()) {
            result.add(
                MindMapBranchNode(
                    id = "${lesson.id}_branch_formulas",
                    title = "فرمول‌ها و کلیدهای طلایی درس",
                    badge = "کلید طلایی",
                    colorHex = 0xFFD97706,
                    summaryCode = formulasAndPoints.first(),
                    leaves = formulasAndPoints.take(5).mapIndexed { i, item ->
                        MindMapLeafNode(
                            label = "کلید ${intToPersianDigits(i + 1)}",
                            detail = item,
                            tag = "۱۰۰٪ امتحانی"
                        )
                    }
                )
            )
        }

        // شاخه کدینگ و الگوریتم ۵ ثانیه‌ای درس
        val codeLines = speedMethod.mnemonicCode.lines().map { it.trim() }.filter { it.isNotBlank() }
        val algoLines = speedMethod.fiveSecondAlgorithm.lines().map { it.trim() }.filter { it.isNotBlank() }
        val codingLeaves = ArrayList<MindMapLeafNode>()
        codeLines.take(3).forEachIndexed { i, line ->
            codingLeaves.add(
                MindMapLeafNode(
                    label = "رمز ${intToPersianDigits(i + 1)}",
                    detail = line.removePrefix("•").trim(),
                    tag = "کدینگ"
                )
            )
        }
        algoLines.take(2).forEachIndexed { i, line ->
            codingLeaves.add(
                MindMapLeafNode(
                    label = "تکنیک ${intToPersianDigits(i + 1)}",
                    detail = line,
                    tag = "۵ ثانیه‌ای"
                )
            )
        }
        if (speedMethod.exampleShortcut.isNotBlank()) {
            codingLeaves.add(
                MindMapLeafNode(
                    label = "مثال برق‌آسا",
                    detail = speedMethod.exampleShortcut,
                    tag = "میانبر"
                )
            )
        }
        result.add(
            MindMapBranchNode(
                id = "${lesson.id}_branch_coding",
                title = "کدینگ و رمزنگاری ۵ ثانیه‌ای ($subjectShortTitle)",
                badge = "کدینگ سریع",
                colorHex = 0xFF7C3AED,
                summaryCode = speedMethod.methodTitle,
                leaves = codingLeaves
            )
        )

        // شاخه سپر ضد تله و دام‌های کنکور/نهایی
        val allTraps = (lesson.examTraps + lesson.workedExamples.map { it.commonTrapAlert })
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        val trapLeaves = if (allTraps.isNotEmpty()) {
            allTraps.take(4).mapIndexed { i, trap ->
                MindMapLeafNode(
                    label = "دام ${intToPersianDigits(i + 1)}",
                    detail = trap,
                    tag = "هشدار طراح"
                )
            }
        } else {
            listOf(
                MindMapLeafNode(
                    label = "نکتهٔ حساس درس",
                    detail = lesson.whyStudentsStruggle.ifBlank { "دقت به قیدهای صورت سؤال (همواره، هیچ‌گاه، فقط) و تفکیک مفاهیم مشابه." },
                    tag = "ضد تله"
                ),
                MindMapLeafNode(
                    label = "تست контроلی",
                    detail = lesson.miniCheck.explanation.ifBlank { speedMethod.exampleShortcut },
                    tag = "تثبیت"
                )
            )
        }
        result.add(
            MindMapBranchNode(
                id = "${lesson.id}_branch_traps",
                title = "سپر ضد تله و دام‌های امتحانی",
                badge = "ضد دام",
                colorHex = 0xFFE11D48,
                summaryCode = trapLeaves.first().detail,
                leaves = trapLeaves
            )
        )

        // شاخه واژه‌نامه یا نقشه کلان درس
        if (lesson.glossary.isNotEmpty()) {
            result.add(
                MindMapBranchNode(
                    id = "${lesson.id}_branch_glossary",
                    title = "واژه‌نامه و اصطلاحات کلیدی درس",
                    badge = "واژگان",
                    colorHex = 0xFF0891B2,
                    summaryCode = "${lesson.glossary.first().term}: ${lesson.glossary.first().meaning}",
                    leaves = lesson.glossary.take(5).map { g ->
                        MindMapLeafNode(
                            label = g.term,
                            detail = g.meaning,
                            tag = "تعریف"
                        )
                    }
                )
            )
        } else {
            val subjectTreeBranch = getSubjectMasterCodingBranch(subj, subjectShortTitle)
            result.add(subjectTreeBranch)
        }

        return result
    }

    private fun buildKeywordChainCode(
        lesson: ZeroLesson,
        stepCodings: List<LessonStepCodingCard>,
        speedMethod: AdvancedSpeedMethod
    ): String {
        val stepKeywords = stepCodings.map { card ->
            card.stepTitle
                .replace(Regex("""^(?:گام|بخش|مرحله|پله)\s*[۰-۹0-9]+\s*[:：\-—]?\s*"""), "")
                .trim()
                .takeIf { it.isNotBlank() }
                ?: card.codeBadge
        }
        val chain = if (stepKeywords.isNotEmpty()) {
            stepKeywords.joinToString(" ⟵ ")
        } else {
            lesson.title
        }
        val firstCodeLine = speedMethod.mnemonicCode.lines().firstOrNull { it.isNotBlank() }.orEmpty()
        return "مسیر ذهنی درس: «$chain»\n$firstCodeLine".trim()
    }

    private fun buildReflexPairs(
        lesson: ZeroLesson,
        stepCodings: List<LessonStepCodingCard>,
        speedMethod: AdvancedSpeedMethod
    ): List<ReflexCodingPair> {
        val pairs = ArrayList<ReflexCodingPair>()

        stepCodings.forEachIndexed { idx, card ->
            pairs.add(
                ReflexCodingPair(
                    badge = "رادار ${intToPersianDigits(idx + 1)}",
                    whenYouSee = card.seeTrigger,
                    immediatelyPick = card.pickAction,
                    colorHex = card.colorHex
                )
            )
        }

        lesson.goldenFormulas.take(3).forEachIndexed { idx, formula ->
            val parts = formula.split("⟹", "⬅", "=", ":").map { it.trim() }.filter { it.isNotBlank() }
            if (parts.size >= 2) {
                pairs.add(
                    ReflexCodingPair(
                        badge = "فرمول ${intToPersianDigits(idx + 1)}",
                        whenYouSee = parts.first(),
                        immediatelyPick = parts.drop(1).joinToString(" = "),
                        colorHex = 0xFFD97706
                    )
                )
            }
        }

        if (lesson.miniCheck.question.isNotBlank() && lesson.miniCheck.correctIndex in lesson.miniCheck.options.indices) {
            val correctOpt = lesson.miniCheck.options[lesson.miniCheck.correctIndex]
            pairs.add(
                ReflexCodingPair(
                    badge = "تست کلیدی",
                    whenYouSee = lesson.miniCheck.question.take(110),
                    immediatelyPick = correctOpt,
                    colorHex = 0xFF059669
                )
            )
        }

        if (speedMethod.exampleShortcut.isNotBlank()) {
            pairs.add(
                ReflexCodingPair(
                    badge = "شگرد ۵ ثانیه‌ای",
                    whenYouSee = speedMethod.methodTitle,
                    immediatelyPick = speedMethod.exampleShortcut,
                    colorHex = 0xFF7C3AED
                )
            )
        }

        return pairs.distinctBy { it.whenYouSee to it.immediatelyPick }.take(8)
    }

    private fun extractCoreRuleSentence(explanation: String): String {
        val lines = explanation.lines().map { it.trim() }.filter { it.isNotBlank() }
        val priorityLine = lines.firstOrNull {
            it.startsWith("قاعده:") || it.startsWith("نکته:") || it.startsWith("فرمول:") || it.startsWith("تعریف:")
        }
        if (priorityLine != null) return priorityLine
        val sentences = splitIntoCleanSentences(explanation)
        return sentences.firstOrNull()?.take(180) ?: explanation.take(180)
    }

    private fun splitIntoCleanSentences(text: String): List<String> {
        val rawLines = text.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (rawLines.isEmpty()) return emptyList()
        val result = ArrayList<String>()
        for (line in rawLines) {
            val cleaned = line.removePrefix("•").removePrefix("-").trim()
            if (cleaned.length >= 8) {
                result.add(cleaned)
            }
        }
        return result.ifEmpty { listOf(text.trim()) }
    }

    private fun synthesizeMnemonicFromStep(stepTitle: String, coreRule: String, subj: String): String {
        val subjectTag = when (subj) {
            "math" -> "کد ریاضی"
            "arabic" -> "کد قواعد عربی"
            "farsi" -> "کد فارسی"
            "negaresh" -> "کد نگارش"
            "fonoon" -> "کد آرایه و سبک"
            "arooz" -> "کد وزن و عروض"
            "dini" -> "کد پیام آیه"
            "english" -> "کد گرامر و واژگان"
            "history" -> "کد تاریخ"
            "geography" -> "کد جغرافیا"
            "sociology" -> "کد جامعه‌شناسی"
            "philosophy" -> "کد فلسفه"
            "logic" -> "کد منطق"
            "psychology" -> "کد روان‌شناسی"
            "economics" -> "کد اقتصاد"
            "farhangian" -> "کد فرهنگیان"
            else -> "کد طلایی"
        }
        return "$subjectTag ($stepTitle): $coreRule"
    }

    private fun extractSeeAndPickPair(
        stepTitle: String,
        explanation: String,
        memoryTrick: String,
        formula: String
    ): Pair<String, String> {
        for (candidate in listOf(memoryTrick, formula, explanation)) {
            if (candidate.contains("⟹")) {
                val p = candidate.split("⟹", limit = 2)
                if (p[0].isNotBlank() && p[1].isNotBlank()) {
                    return p[0].trim().take(120) to p[1].trim().lines().first().take(140)
                }
            }
            if (candidate.contains("⟵")) {
                val p = candidate.split("⟵", limit = 2)
                if (p[0].isNotBlank() && p[1].isNotBlank()) {
                    return p[0].trim().take(120) to p[1].trim().lines().first().take(140)
                }
            }
            if (candidate.contains("⬅")) {
                val p = candidate.split("⬅", limit = 2)
                if (p[0].isNotBlank() && p[1].isNotBlank()) {
                    return p[0].trim().take(120) to p[1].trim().lines().first().take(140)
                }
            }
        }
        val see = stepTitle.ifBlank { "مفهوم اصلی این گام" }
        val pick = extractCoreRuleSentence(explanation)
        return see to pick
    }

    /**
     * شاخهٔ مایندمپ کلان و کدینگ جامع برای تمامی ۲۱ درس کاتالوگ
     */
    fun getSubjectMasterCodingBranch(subj: String, subjectShortTitle: String): MindMapBranchNode = when (subj) {
        "math" -> MindMapBranchNode(
            id = "master_math",
            title = "نقشهٔ کلان کدینگ ریاضی و آمار ۱، ۲ و ۳",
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
            title = "نقشهٔ کلان کدینگ فارسی ۱، ۲ و ۳",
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
            summaryCode = "خراسانی (رُفَفَم) | عراقی (سَمَحَع) | هندی (صَکَبَع + اسلوب معادله) | بازگشت و مشروطه",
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
            title = "نقشهٔ کلان کدینگ عربی زبان قرآن ۱، ۲ و ۳",
            badge = "کدینگ عربی",
            colorHex = 0xFF059669,
            summaryCode = "۸ باب مزید | اسم فاعل/مفعول/تفضیل/مکان | حال (چگونه؟) | تمییز (رفع ابهام) | مفعول مطلق | استثنا و منادا",
            leaves = listOf(
                MindMapLeafNode("عربی ۱ (دهم)", "صرف ۱۴ صیغه، اعداد،۸ باب ثلاثی مزید (إفعال، تفعیل، مفاعله، تفعل، تفاعل، افتعال، انفعال، استفعال)، جمله اسمیه و فعلیه", "۷ درس"),
                MindMapLeafNode("عربی ۲ (یازدهم)", "اسم تفضیل و مکان، اسم فاعل و مفعول و مبالغه، شرط، معارف و نکره (جمله وصفیه)، ترجمه افعال، حروف مشبهه و لای نفی جنس", "۷ درس"),
                MindMapLeafNode("عربی ۳ (دوازدهم)", "مفعول مطلق (تأکیدی/نوعی)، حال، استثنا (إلا/غیر/سوی)، منادا و اسلوب تعجب، افعال ناقصه و مجهول", "۴ درس"),
                MindMapLeafNode("رادار ترجمه", "قد+ماضی=نقلی | کان+ماضی=بعید | کان+مضارع=استمراری | اسم نکره+فعل=وصفیه (که)", "تکنیک تستی")
            )
        )
        "dini" -> MindMapBranchNode(
            id = "master_dini",
            title = "نقشهٔ کلان کدینگ دین و زندگی ۱، ۲ و ۳",
            badge = "کدینگ دینی",
            colorHex = 0xFF0891B2,
            summaryCode = "دینی ۱۰ (هدف زندگی، برزخ، قیامت، دوستی) | دینی ۱۱ (هدایت، نبوت، امامت، غدیر، انتظار) | دینی ۱۲ (۴ مرتبه توحید، قضا و قدر، توبه، تمدن)",
            leaves = listOf(
                MindMapLeafNode("دین و زندگی ۱ (دهم)", "هدفمندی آفرینش، مرگ (توفّی = دریافت کامل روح)، عالم برزخ، قیامت و تقوا", "۱۴ درس"),
                MindMapLeafNode("دین و زندگی ۲ (یازدهم)", "نیاز به وحی، عصمت، معجزه قرآن، امامت، آیات غدیر (تبلیغ، اکمال، ولایت، اولی‌الامر)، عصر غیبت", "۱۸ درس"),
                MindMapLeafNode("دین و زندگی ۳ (دوازدهم)", "توحید ذاتی/صفاتی/افعالی/عملی، سنت‌های الهی، قضا و قدر، توبه و تمدن اسلامی", "۱۰ درس")
            )
        )
        "english" -> MindMapBranchNode(
            id = "master_english",
            title = "نقشهٔ کلان کدینگ زبان انگلیسی (Vision 1, 2, 3)",
            badge = "کدینگ زبان",
            colorHex = 0xFF4F46E5,
            summaryCode = "Vision 1 (آینده، صفات، ضمایر انعکاسی، Modals) | Vision 2 (شرطی ۱، حال کامل، Gerund/Infinitive) | Vision 3 (مجهول، Tag Q، موصولی، شرطی ۲، ماضی بعید)",
            leaves = listOf(
                MindMapLeafNode("Vision 1 (دهم)", "will vs be going to | صفات تفضیلی و عالی (-er / more / the most) | ضمایر انعکاسی (-self)", "۴ درس"),
                MindMapLeafNode("Vision 2 (یازدهم)", "اسامی قابل‌شمارش و غیرقابل‌شمارش | Present Perfect (since/for) | شرطی نوع اول (If + حال ⟹ will) | V-ing vs to+V", "۳ درس"),
                MindMapLeafNode("Vision 3 (دوازدهم)", "Passive (be+P.P.) | Tag Questions (تله never/hardly/seldom ⟹ تگ مثبت) | Relative Clauses (who/whom/which) | شرطی نوع دوم و Past Perfect", "۳ درس")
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
                MindMapLeafNode("تاریخ ۳ (معاصر ایران و جهان)", "قاجار (گلستان، ترکمانچای، پاریس، امیرکبیر، تنباکو، مشروطه) | پهلوی (کودتای ۱۲۹۹، ملی شدن نفت ۱۳۲۹، ۲۸ مرداد ۱۳۳۲) | انقلاب ۱۳۵۷", "دوازدهم")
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
                MindMapLeafNode("جغرافیا ۲ (ناحیه‌ای یازدهم)", "ناحیه‌های طبیعی (زیست‌بوم استوایی، بیابانی، تایگا، توندرا)، ناحیه‌های فرهنگی، اقتصادی و سیاسی (دریای سرزمینی ۱۲ مایل)", "جغرافیا ۲"),
                MindMapLeafNode("جغرافیا ۳ (کاربردی دوازدهم)", "شهر و روستا، مدیریت حمل‌ونقل، مخاطرات طبیعی و مدیریت بحران (پیشگیری، آمادگی، مقابله، بازسازی)، GIS و سنجش از دور", "جغرافیا ۳")
            )
        )
        "sociology" -> MindMapBranchNode(
            id = "master_sociology",
            title = "نقشهٔ کلان کدینگ جامعه‌شناسی ۱، ۲ و ۳",
            badge = "کدینگ جامعه‌شناسی",
            colorHex = 0xFF7C3AED,
            summaryCode = "کنش اجتماعی (آگاهانه، ارادی، هدفدار، معنادار) | فرهنگ و هویت | ۳ رویکرد: تبیینی (کنت/دورکیم)، تفسیری (وبر)، انتقادی (مارکس)",
            leaves = listOf(
                MindMapLeafNode("جامعه‌شناسی ۱ (دهم)", "کنش فردی و اجتماعی، پیامدهای ارادی و غیرارادی، هنجار و ارزش، جامعه‌پذیری و کنترل اجتماعی، هویت فردی و اجتماعی", "دهم"),
                MindMapLeafNode("جامعه‌شناسی ۲ (یازدهم)", "فرهنگ جهانی، دنیوی‌شدن (سکولاریسم)، روشنگری، استعمار کهن/نو/فرانو، جنگ‌های جهانی و بیداری اسلامی", "یازدهم"),
                MindMapLeafNode("جامعه‌شناسی ۳ (دوازدهم)", "۳ عینک جامعه‌شناسی: تبیینی (قانون علی و کمّی)، تفسیری (معنا و تفهم وبر)، انتقادی (سلطه و رهایی) و علم اجتماعی اسلامی", "دوازدهم")
            )
        )
        "philosophy" -> MindMapBranchNode(
            id = "master_philosophy",
            title = "نقشهٔ کلان کدینگ فلسفه ۱ و ۲ انسانی",
            badge = "کدینگ فلسفه",
            colorHex = 0xFF4F46E5,
            summaryCode = "یونان (طالس، هراکلیتوس، پارمنیدس، سوفسطائیان، سقراط، افلاطون، ارسطو) | فلسفه اسلامی (مشاء، اشراق، عرفان، حکمت متعالیه ملاصدرا)",
            leaves = listOf(
                MindMapLeafNode("فلسفه ۱ (یازدهم — ۱۱ درس)", "چیستی فلسفه، ریشه‌ها، آغاز تاریخی (ایونیا)، سقراط و افلاطون (مُثُل)، ارسطو، انسان، اخلاق و فلسفه اسلامی", "یازدهم"),
                MindMapLeafNode("فلسفه ۲ (دوازدهم)", "اصالت وجود (ملاصدرا) vs اصالت ماهیت (سهروردی) | تشکیک در وجود | علیت (عین ربط) | واجب‌الوجود | علم حضوری و حصولی", "دوازدهم"),
                MindMapLeafNode("کد فیلسوفان", "فارابی (معلم ثانی) | ابن‌سینا (مشاء و انسان معلق) | سهروردی (اشراق و نورالانوار) | ملاصدرا (حکمت متعالیه و حرکت جوهری)", "کلید تستی")
            )
        )
        "logic" -> MindMapBranchNode(
            id = "master_logic",
            title = "نقشهٔ کلان کدینگ منطق دهم انسانی",
            badge = "کدینگ منطق",
            colorHex = 0xFF0891B2,
            summaryCode = "کلیات خمس (جنس، نوع، فصل، عرض خاص و عام) | تعریف (حد و رسم) | مربع تقابل و عکس مستوی | قیاس اقترانی (۴ شکل) و استثنایی",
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
            summaryCode = "مهارت معلمی قرائتی (قـحـب: قبل، حین، بعد از تدریس) | سند تحول بنیادین (۶ ساحت تربیتی) | هوش و استعداد معلمی",
            leaves = listOf(
                MindMapLeafNode("مهارت معلمی استاد قرائتی", "قبل از تدریس (اخلاص، فیش‌برداری، شناخت مخاطب) | حین تدریس (تمثیل، پرسش، تشویق) | بعد از تدریس (عمل معلم و ارزشیابی)", "قرائتی"),
                MindMapLeafNode("سند تحول بنیادین", "۶ ساحت: ۱. اعتقادی، عبادی و اخلاقی (محوری) ۲. اجتماعی-سیاسی ۳. زیستی-بدنی ۴. زیباشناختی-هنری ۵. اقتصادی-حرفه‌ای ۶. علمی-فناورانه", "تعلیم و تربیت"),
                MindMapLeafNode("هوش و کانون ارزیابی", "استدلال منطقی و تضمینی، تقویت و تضعیف استدلال (عامل سوم)، مدیریت کلاس (در جمع = تغافل و حفظ کرامت | در خلوت = گفت‌وگو)", "هوش و مصاحبه")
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
