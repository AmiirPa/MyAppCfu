package com.example.data.curriculum

import com.example.data.curriculum.NahaeeExamsAndTarmimArchive.NahaeeFullExamBooklet
import com.example.data.curriculum.NahaeeExamsAndTarmimArchive.NahaeeSheetRowItem
import com.example.ui.components.BidiFormatter
import kotlin.math.roundToInt

/**
 * تفکیک خودکار ردیف‌های چندبخشی (سؤال ۱/۲/...، الف/ب/پ/ت یا A/B/C/D) در دفترچه‌های امتحان نهایی
 * به سؤالات شماره‌گذاری‌شده و مجزا همراه با بارم دقیق و کلید تصحیح اختصاصی هر سؤال،
 * و تکمیل دفترچه‌های کم‌ردیف با سؤالات تشریحی هم‌درس و هم‌پایه تا تمام ۱۹۶ دفترچه
 * دست‌کم ۶ سؤال مجزای ۲۰ نمره‌ای مانند برگهٔ واقعی آموزش‌وپرورش داشته باشند.
 */
object NahaeeBookletRowExpander {

    private val sourceLineRegex = Regex("""(?m)^\s*منبع\s*:.*$""")
    private val questionHeadingRegex = Regex(
        """(?m)^[ \t]*(?:سؤال|سوال)\s*([۰-۹0-9]+)\s*(?:\(\s*([۰-۹0-9]+(?:[./٫][۰-۹0-9]+)?)\s*(?:نمره)?\s*\))?\s*[:\-–.]\s*"""
    )
    private val persianLetterMarkerRegex = Regex("""(?m)^[ \t]*(الف|ب|پ|ت|ث|ج|چ)\s*[)\-:.]\s*""")
    private val englishLetterMarkerRegex = Regex("""(?m)^[ \t]*([A-F])\s*[)\-:.]\s*""")
    private val numberedMarkerRegex = Regex("""(?m)^[ \t]*([۱-۹]|[1-9])\s*[).]\s*""")
    private val trailingScoreParenRegex = Regex("""\(\s*([۰-۹0-9]+(?:[./٫][۰-۹0-9]+)?)\s*(?:نمره)?\s*\)\s*[.،؛:؟?!]*\s*$""")
    private val anyScoreNumberRegex = Regex("""([۰-۹0-9]+(?:[./٫][۰-۹0-9]+)?)\s*نمره""")
    private val sectionScoreSuffixRegex = Regex("""\s*(?:[—\-–|•]\s*)?\(?[۰-۹0-9]+(?:[./٫][۰-۹0-9]+)?\s*نمره\)?\s*$""")

    private data class MarkedPart(
        val label: String,
        val body: String,
        val inlineScore: Double? = null
    )

    fun expandBooklet(
        booklet: NahaeeFullExamBooklet,
        descriptivePool: List<NahaeeDescriptiveQuestion> = emptyList()
    ): NahaeeFullExamBooklet {
        if (booklet.sheetRows.isEmpty()) return booklet

        val expanded = mutableListOf<NahaeeSheetRowItem>()
        for (row in booklet.sheetRows) {
            expanded.addAll(expandSingleRow(row))
        }

        // اگر پس از تفکیک اول همچنان تعداد ردیف‌ها کمتر از ۶ باشد،
        // ردیف‌هایی که زیرسؤال‌های شماره‌دار (۱. / ۲. یا 1. / 2.) متناظر دارند را نیز باز می‌کنیم.
        var rows = if (expanded.size < 6) {
            expanded.flatMap { row -> expandNumberedSubItemsIfPaired(row) }
        } else {
            expanded
        }

        // اگر دفترچه پس از تمام تفکیک‌های ساختاری هنوز کمتر از ۶ سؤال داشت،
        // از بانک سؤالات تشریحی رسمی هم‌درس و هم‌پایه تکمیل می‌شود و بارم کل دقیقاً ۲۰ نمره حفظ می‌گردد.
        if (rows.size < 6 && descriptivePool.isNotEmpty()) {
            rows = supplementToMinimumSix(booklet, rows, descriptivePool)
        }

        val renumbered = rows.mapIndexed { idx, item ->
            item.copy(rowNumber = idx + 1)
        }
        return booklet.copy(sheetRows = renumbered)
    }

    private fun expandSingleRow(row: NahaeeSheetRowItem): List<NahaeeSheetRowItem> {
        val (answerBody, sourceFooter) = extractSourceFooter(row.officialAnswerKey)

        // اولویت ۱: برگه‌های رسمی با ساختار صریح «سؤال ۱ (۰٫۲۵ نمره): ...»
        val qHeadingPromptParts = splitByQuestionHeading(row.questionPrompt)
        if (qHeadingPromptParts.size >= 2) {
            val qHeadingAnswerParts = splitByQuestionHeading(answerBody)
            val paired = pairParts(qHeadingPromptParts, qHeadingAnswerParts)
            if (paired != null) {
                return buildRowsFromPairedParts(row, paired, sourceFooter)
            }
        }

        // اولویت ۲: ساختار حروف فارسی (الف، ب، پ، ت) یا انگلیسی (A, B, C, D)
        val promptParts = splitByMarkers(row.questionPrompt, persianLetterMarkerRegex)
            .takeIf { it.size >= 2 }
            ?: splitByMarkers(row.questionPrompt, englishLetterMarkerRegex).takeIf { it.size >= 2 }
            ?: return listOf(row)

        val answerParts = splitByMarkers(answerBody, persianLetterMarkerRegex)
            .takeIf { it.size >= 2 }
            ?: splitByMarkers(answerBody, englishLetterMarkerRegex).takeIf { it.size >= 2 }
            ?: return listOf(row)

        val paired = pairParts(promptParts, answerParts) ?: return listOf(row)
        return buildRowsFromPairedParts(row, paired, sourceFooter)
    }

    private fun buildRowsFromPairedParts(
        parentRow: NahaeeSheetRowItem,
        paired: List<Pair<MarkedPart, MarkedPart>>,
        sourceFooter: String
    ): List<NahaeeSheetRowItem> {
        val parentScore = parseScore(parentRow.scoreBaram)
        val cleanSectionTitle = cleanSectionHeader(parentRow.sectionTitle)

        val extractedScores = paired.map { (p, a) ->
            p.inlineScore ?: extractTrailingScore(p.body) ?: extractTrailingScore(a.body)
        }
        val missingCount = extractedScores.count { it == null }
        val knownSum = extractedScores.filterNotNull().sum()
        val fallbackEach = if (parentScore != null && missingCount > 0) {
            val remaining = (parentScore - knownSum).coerceAtLeast(0.25 * missingCount)
            roundToQuarter(remaining / missingCount)
        } else {
            null
        }

        return paired.mapIndexed { idx, (pPart, aPart) ->
            val scoreVal = extractedScores[idx] ?: fallbackEach
            val scoreText = scoreVal?.let { formatScore(it) } ?: parentRow.scoreBaram
            val cleanPrompt = stripTrailingScore(pPart.body).trim()
            val cleanAnswer = buildString {
                append(stripTrailingScore(aPart.body).trim())
                if (sourceFooter.isNotBlank() && idx == paired.lastIndex) {
                    append("\n")
                    append(sourceFooter)
                }
            }
            NahaeeSheetRowItem(
                rowNumber = parentRow.rowNumber,
                sectionTitle = cleanSectionTitle,
                scoreBaram = scoreText,
                questionPrompt = cleanPrompt,
                officialAnswerKey = cleanAnswer
            )
        }
    }

    private fun expandNumberedSubItemsIfPaired(row: NahaeeSheetRowItem): List<NahaeeSheetRowItem> {
        val (answerBody, sourceFooter) = extractSourceFooter(row.officialAnswerKey)
        val lines = row.questionPrompt.lines()
        val firstMarkerIdx = lines.indexOfFirst { numberedMarkerRegex.containsMatchIn(it) }
        if (firstMarkerIdx < 0) return listOf(row)

        val stem = lines.take(firstMarkerIdx).joinToString("\n").trim()
        val bodyAfterStem = lines.drop(firstMarkerIdx).joinToString("\n")
        val promptParts = splitByMarkers(bodyAfterStem, numberedMarkerRegex)
        if (promptParts.size < 2) return listOf(row)

        val answerParts = splitByMarkers(answerBody, numberedMarkerRegex)
        val paired = pairParts(promptParts, answerParts) ?: return listOf(row)

        val parentScore = parseScore(row.scoreBaram)
        val extractedScores = paired.map { (p, a) ->
            extractTrailingScore(p.body) ?: extractTrailingScore(a.body)
        }
        val missingCount = extractedScores.count { it == null }
        val knownSum = extractedScores.filterNotNull().sum()
        val fallbackEach = if (parentScore != null && missingCount > 0) {
            val remaining = (parentScore - knownSum).coerceAtLeast(0.25 * missingCount)
            roundToQuarter(remaining / missingCount)
        } else {
            null
        }

        return paired.mapIndexed { idx, (pPart, aPart) ->
            val scoreVal = extractedScores[idx] ?: fallbackEach
            val scoreText = scoreVal?.let { formatScore(it) } ?: row.scoreBaram
            val cleanSubPrompt = stripTrailingScore(pPart.body).trim()
            val combinedPrompt = if (stem.isNotBlank()) "$stem\n$cleanSubPrompt" else cleanSubPrompt
            val cleanAnswer = buildString {
                append(stripTrailingScore(aPart.body).trim())
                if (sourceFooter.isNotBlank() && idx == paired.lastIndex) {
                    append("\n")
                    append(sourceFooter)
                }
            }
            NahaeeSheetRowItem(
                rowNumber = row.rowNumber,
                sectionTitle = row.sectionTitle,
                scoreBaram = scoreText,
                questionPrompt = combinedPrompt,
                officialAnswerKey = cleanAnswer
            )
        }
    }

    private fun supplementToMinimumSix(
        booklet: NahaeeFullExamBooklet,
        existingRows: List<NahaeeSheetRowItem>,
        descriptivePool: List<NahaeeDescriptiveQuestion>
    ): List<NahaeeSheetRowItem> {
        val needed = (6 - existingRows.size).coerceAtLeast(0)
        if (needed == 0) return existingRows

        val bookletSubj = SubjectCatalog.getSubjectById(booklet.subjectId).id
        val bookletMeta = "${booklet.subjectTitle} ${booklet.sessionTitle} ${booklet.coefficientBadge} ${booklet.id}"
        val targetGrade = detectGradeTag(bookletMeta)
        val existingPrompts = existingRows.map { it.questionPrompt.trim().take(48) }.toSet()

        val sameSubjSameGrade = descriptivePool.filter { q ->
            SubjectCatalog.getSubjectById(q.subjectId).id == bookletSubj &&
                detectGradeTag("${q.gradeLevel} ${q.subjectTitle}") == targetGrade &&
                q.questionText.trim().take(48) !in existingPrompts
        }
        val sameSubjFallback = if (sameSubjSameGrade.size >= needed) {
            sameSubjSameGrade
        } else {
            (sameSubjSameGrade + descriptivePool.filter { q ->
                SubjectCatalog.getSubjectById(q.subjectId).id == bookletSubj &&
                    q.questionText.trim().take(48) !in existingPrompts
            }).distinctBy { it.id }
        }

        if (sameSubjFallback.isEmpty()) return existingRows

        // انتخاب پایدار و متنوع برای هر دفترچه بر اساس هش شناسهٔ دفترچه
        val shift = (booklet.id.hashCode() and 0x7FFFFFFF) % sameSubjFallback.size
        val rotated = sameSubjFallback.drop(shift) + sameSubjFallback.take(shift)
        val picked = rotated.take(needed)
        if (picked.isEmpty()) return existingRows

        val addedRows = picked.map { q ->
            NahaeeSheetRowItem(
                rowNumber = 0,
                sectionTitle = "سؤال تکمیلی هم‌تراز (${q.sessionYear})",
                scoreBaram = q.scorePoints,
                questionPrompt = q.questionText,
                officialAnswerKey = q.officialCorrectionKey
            )
        }

        val combined = existingRows + addedRows
        return normalizeTotalToTwentyMarks(combined)
    }

    private fun normalizeTotalToTwentyMarks(rows: List<NahaeeSheetRowItem>): List<NahaeeSheetRowItem> {
        if (rows.isEmpty()) return rows
        val rawScores = rows.map { parseScore(it.scoreBaram)?.coerceAtLeast(0.5) ?: (20.0 / rows.size) }
        val total = rawScores.sum()
        if (total <= 0.0) return rows

        val scaled = rawScores.map { roundToQuarter((it / total) * 20.0).coerceAtLeast(0.5) }.toMutableList()
        val diff = roundToQuarter(20.0 - scaled.sum())
        if (diff != 0.0 && scaled.isNotEmpty()) {
            val maxIdx = scaled.indices.maxByOrNull { scaled[it] } ?: 0
            scaled[maxIdx] = roundToQuarter((scaled[maxIdx] + diff).coerceAtLeast(0.5))
        }
        return rows.mapIndexed { idx, row ->
            row.copy(scoreBaram = formatScore(scaled[idx]))
        }
    }

    private fun detectGradeTag(meta: String): String = when {
        "یازدهم" in meta -> "G11"
        "دوازدهم" in meta -> "G12"
        "دهم" in meta -> "G10"
        else -> "G12"
    }

    private fun extractSourceFooter(answer: String): Pair<String, String> {
        val match = sourceLineRegex.find(answer) ?: return answer to ""
        val footer = match.value.trim()
        val body = answer.removeRange(match.range).trim()
        return body to footer
    }

    private fun splitByQuestionHeading(text: String): List<MarkedPart> {
        val matches = questionHeadingRegex.findAll(text).toList()
        if (matches.size < 2) return emptyList()
        val parts = mutableListOf<MarkedPart>()
        for (i in matches.indices) {
            val m = matches[i]
            val start = m.range.last + 1
            val end = if (i + 1 < matches.size) matches[i + 1].range.first else text.length
            val label = m.groupValues[1].trim()
            val scoreStr = m.groupValues.getOrNull(2)?.trim().orEmpty()
            val inlineScore = if (scoreStr.isNotBlank()) parseDecimal(scoreStr) else null
            val body = text.substring(start, end).trim()
            if (body.isNotBlank()) {
                parts.add(MarkedPart(label = label, body = body, inlineScore = inlineScore))
            }
        }
        return parts
    }

    private fun splitByMarkers(text: String, markerRegex: Regex): List<MarkedPart> {
        val matches = markerRegex.findAll(text).toList()
        if (matches.size < 2) return emptyList()
        val parts = mutableListOf<MarkedPart>()
        for (i in matches.indices) {
            val m = matches[i]
            val start = m.range.last + 1
            val end = if (i + 1 < matches.size) matches[i + 1].range.first else text.length
            val label = m.groupValues[1].trim()
            val body = text.substring(start, end).trim()
            if (body.isNotBlank()) {
                parts.add(MarkedPart(label, body))
            }
        }
        return parts
    }

    private fun pairParts(
        promptParts: List<MarkedPart>,
        answerParts: List<MarkedPart>
    ): List<Pair<MarkedPart, MarkedPart>>? {
        if (promptParts.isEmpty() || answerParts.isEmpty()) return null
        if (promptParts.size == answerParts.size) {
            return promptParts.zip(answerParts)
        }
        val answerByLabel = answerParts.associateBy { normalizeLabel(it.label) }
        val matched = promptParts.mapNotNull { p ->
            val a = answerByLabel[normalizeLabel(p.label)] ?: return@mapNotNull null
            p to a
        }
        return if (matched.size == promptParts.size) matched else null
    }

    private fun normalizeLabel(label: String): String =
        toAsciiDigits(label.trim()).uppercase()

    private fun cleanSectionHeader(title: String): String =
        title.replace(sectionScoreSuffixRegex, "").trim().ifBlank { title.trim() }

    private fun extractTrailingScore(text: String): Double? {
        val m = trailingScoreParenRegex.find(text.trim()) ?: return null
        return parseDecimal(m.groupValues[1])
    }

    private fun stripTrailingScore(text: String): String =
        text.trim().replace(trailingScoreParenRegex, "").trim()

    private fun parseScore(scoreText: String): Double? {
        val m = anyScoreNumberRegex.find(scoreText) ?: return parseDecimal(scoreText)
        return parseDecimal(m.groupValues[1])
    }

    private fun parseDecimal(raw: String): Double? {
        val ascii = toAsciiDigits(raw)
            .replace('٫', '.')
            .replace('/', '.')
            .trim()
        return ascii.toDoubleOrNull()
    }

    private fun toAsciiDigits(s: String): String = buildString(s.length) {
        for (ch in s) {
            when (ch) {
                in '۰'..'۹' -> append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> append(('0'.code + (ch.code - '٠'.code)).toChar())
                else -> append(ch)
            }
        }
    }

    private fun roundToQuarter(v: Double): Double =
        (v * 4.0).roundToInt() / 4.0

    private fun formatScore(score: Double): String {
        val rounded = roundToQuarter(score)
        val formatted = if (rounded % 1.0 == 0.0) {
            "${rounded.toInt()}.0"
        } else if ((rounded * 10.0) % 1.0 == 0.0) {
            String.format(java.util.Locale.US, "%.1f", rounded)
        } else {
            String.format(java.util.Locale.US, "%.2f", rounded)
        }
        return "${BidiFormatter.toPersianDigits(formatted)} نمره"
    }
}
