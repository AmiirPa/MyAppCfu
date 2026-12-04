package com.example.ui.calm.art

/*
 * تجزیهٔ متن «کدینگ» به جفت‌های «حرف ← معنا» برای کاشی‌های گرافیکی کدینگ.
 * منطق خالص (بدون Compose) تا روی JVM آزمون شود. متن هرگز کوتاه یا بازنویسی نمی‌شود:
 * سطرهایی که الگوی «حرف = معنا» ندارند دست‌نخورده در [CodeLetterParse.rest] می‌مانند.
 */

/** یک حرف/نشانهٔ رمز و معنای آن. */
data class CodeLetter(val letter: String, val meaning: String)

data class CodeLetterParse(val letters: List<CodeLetter>, val rest: List<String>) {
    /** کاشی‌ها فقط وقتی معنا دارند که دست‌کم دو جفت پیدا شود. */
    val isCode: Boolean get() = letters.size >= 2
}

object CodeLetterParser {
    /** بیشینهٔ طول «حرف» (مثل «پ»، «نـ»، «یـ»، «أ»، «ج/الف»). */
    const val MAX_KEY_LEN = 6

    private val bullet = Regex("""^[\s•\-–—*▪◦·]+""")
    private val separators = listOf("=", "←", "⟵")

    /**
     * سطرهایی مثل «پ = پرانتز (اول از همه)» یا «• أ = من (أذهَبُ)» را به جفت تبدیل می‌کند.
     * کلید باید کوتاه باشد و رقم نباشد (تا «2 = ...» در فرمول‌ها کاشی نشود).
     */
    fun parse(text: String): CodeLetterParse {
        val letters = ArrayList<CodeLetter>()
        val rest = ArrayList<String>()
        text.lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { raw ->
            val line = raw.replace(bullet, "").trim()
            val pair = splitPair(line)
            if (pair != null) letters.add(pair) else rest.add(raw)
        }
        return CodeLetterParse(letters, rest)
    }

    private fun splitPair(line: String): CodeLetter? {
        for (sep in separators) {
            val i = line.indexOf(sep)
            if (i <= 0) continue
            val key = line.substring(0, i).trim()
            val value = line.substring(i + sep.length).trim()
            if (key.isEmpty() || value.isEmpty()) return null
            if (key.length > MAX_KEY_LEN) return null
            if (key.any { it.isDigit() }) return null
            if (!key.any { it.isLetter() }) return null
            return CodeLetter(key, value)
        }
        return null
    }

    /** جفت‌های آماده (مثلاً از LessonAcronymCode.items) با حذف موارد خالی. */
    fun fromPairs(items: List<Pair<String, String>>): List<CodeLetter> =
        items.filter { it.first.isNotBlank() && it.second.isNotBlank() }.map { CodeLetter(it.first.trim(), it.second.trim()) }

    /**
     * حروف سرواژه از عنوان رمز، مثل «رمز «پـ تـ ضـ ج»» ← [پـ، تـ، ضـ، ج].
     * فقط وقتی برمی‌گرداند که ۲ تا ۸ تکهٔ کوتاه (≤ ۴ نویسه) باشد؛ وگرنه فهرست خالی (عنوان عادی نمایش داده می‌شود).
     */
    fun headerLetters(acronymCode: String): List<String> {
        val open = acronymCode.indexOf('«')
        val close = acronymCode.lastIndexOf('»')
        val inner = if (open >= 0 && close > open) acronymCode.substring(open + 1, close) else return emptyList()
        val parts = inner.split(Regex("""[\s/،,()]+""")).map { it.trim() }.filter { it.isNotEmpty() }
        return if (parts.size in 2..8 && parts.all { it.length <= 4 && it.any { ch -> ch.isLetter() } }) parts else emptyList()
    }
}
