package com.example.ui.calm.reading

/*
 * تنظیم «فونت عربی» (منطق خالص، قابل آزمون روی JVM): انتخاب فونت، فونت دلخواه، اندازهٔ جدای عربی
 * و قلم قرآنی برای آیه‌ها. ذخیره روی هر انبار کلید-مقدار (SharedPreferences در برنامه، Map در آزمون).
 * همهٔ فونت‌های داخلی مجوز SIL OFL 1.1 دارند (assets/licenses/arabic_fonts_OFL.txt).
 */

enum class ArabicFontChoice(val id: String, val title: String, val note: String) {
    SCHEHERAZADE_NEW("scheherazade_new", "شهرزاد جدید", "پیش‌فرض؛ حرکات درشت و جدا (SIL)"),
    AMIRI("amiri", "امیری", "نسخ کتابی کلاسیک، شبیه کتاب درسی"),
    NOTO_NASKH("noto_naskh", "نوتو نسخ", "نسخ ساده و تمیز (Google Noto)"),
    LATEEF("lateef", "لطیف", "نستعلیق‌گونهٔ خوانا با حرکات واضح (SIL)"),
    HARMATTAN("harmattan", "هرمتان", "ساده و گرد، برای اندازهٔ کوچک (SIL)"),
    MARKAZI("markazi", "مرکزی", "نسخ مدرن و فشرده"),
    AMIRI_QURAN("amiri_quran", "امیری قرآن", "قلم مصحف؛ مناسب آیه‌ها"),
    CUSTOM("custom", "فونت دلخواه", "فایل ttf/otf خودت از گوشی");

    companion object {
        val DEFAULT = SCHEHERAZADE_NEW
        fun fromId(id: String?): ArabicFontChoice = entries.firstOrNull { it.id == id } ?: DEFAULT
        val builtIns: List<ArabicFontChoice> get() = entries.filter { it != CUSTOM }
    }
}

/** انبار ساده‌ی کلید-مقدار تا منطق ذخیره بدون اندروید آزموده شود. */
interface KeyValueStore {
    fun getString(key: String): String?
    fun getFloat(key: String, default: Float): Float
    fun getBoolean(key: String, default: Boolean): Boolean
    fun put(values: Map<String, Any?>)
}

class MapKeyValueStore(private val map: MutableMap<String, Any?> = HashMap()) : KeyValueStore {
    override fun getString(key: String) = map[key] as? String
    override fun getFloat(key: String, default: Float) = (map[key] as? Float) ?: default
    override fun getBoolean(key: String, default: Boolean) = (map[key] as? Boolean) ?: default
    override fun put(values: Map<String, Any?>) { values.forEach { (k, v) -> if (v == null) map.remove(k) else map[k] = v } }
}

data class ArabicFontConfig(
    val choice: ArabicFontChoice = ArabicFontChoice.DEFAULT,
    /** مسیر فایل کپی‌شده در حافظهٔ برنامه (فقط وقتی فونت دلخواه وارد شده). */
    val customPath: String? = null,
    val customName: String? = null,
    /** ضریب اندازهٔ متن عربی نسبت به متن فارسی کنارش. */
    val textScale: Float = DEFAULT_SCALE,
    /** آیه‌های داخل ﴿﴾ با قلم امیری قرآن (مستقل از فونت انتخابی). */
    val quranFontForVerses: Boolean = true
) {
    /** اگر فونت دلخواه انتخاب شده ولی فایلش نیست، به پیش‌فرض برمی‌گردد. */
    fun effectiveChoice(customFileExists: Boolean): ArabicFontChoice =
        if (choice == ArabicFontChoice.CUSTOM && (customPath.isNullOrBlank() || !customFileExists)) ArabicFontChoice.DEFAULT else choice

    companion object {
        const val MIN_SCALE = 0.85f
        const val MAX_SCALE = 1.6f
        const val DEFAULT_SCALE = 1.12f

        const val K_CHOICE = "arabic_font_choice_v1"
        const val K_PATH = "arabic_font_custom_path_v1"
        const val K_NAME = "arabic_font_custom_name_v1"
        const val K_SCALE = "arabic_text_scale_v1"
        const val K_QURAN = "arabic_quran_for_verses_v1"

        fun load(kv: KeyValueStore): ArabicFontConfig = ArabicFontConfig(
            choice = ArabicFontChoice.fromId(kv.getString(K_CHOICE)),
            customPath = kv.getString(K_PATH),
            customName = kv.getString(K_NAME),
            textScale = kv.getFloat(K_SCALE, DEFAULT_SCALE).let { if (it.isNaN()) DEFAULT_SCALE else it.coerceIn(MIN_SCALE, MAX_SCALE) },
            quranFontForVerses = kv.getBoolean(K_QURAN, true)
        )

        fun save(kv: KeyValueStore, c: ArabicFontConfig) {
            kv.put(
                mapOf(
                    K_CHOICE to c.choice.id,
                    K_PATH to c.customPath,
                    K_NAME to c.customName,
                    K_SCALE to c.textScale.coerceIn(MIN_SCALE, MAX_SCALE),
                    K_QURAN to c.quranFontForVerses
                )
            )
        }
    }
}

/**
 * بررسی فایل فونت بدون اندروید: سرآیند sfnt (TrueType/OpenType/مجموعه) + جدول cmap (قالب ۴ و ۱۲)
 * تا معلوم شود حروف عربی و حرکات را دارد. فایل خراب یا بدون عربی رد می‌شود.
 */
object FontFileInspector {
    data class Report(val isFont: Boolean, val hasArabic: Boolean, val hasHarakat: Boolean, val reason: String = "") {
        val usable: Boolean get() = isFont && hasArabic
    }

    private val ARABIC_PROBE = intArrayOf(0x0627, 0x0628, 0x0639, 0x0645, 0x0646, 0x0647, 0x064A) // ا ب ع م ن ه ي
    private val HARAKAT_PROBE = intArrayOf(0x064E, 0x064F, 0x0650, 0x0651, 0x0652) // فتحه ضمه کسره تشدید سکون

    private fun u16(b: ByteArray, o: Int) = ((b[o].toInt() and 0xFF) shl 8) or (b[o + 1].toInt() and 0xFF)
    private fun u32(b: ByteArray, o: Int): Long = (u16(b, o).toLong() shl 16) or u16(b, o + 2).toLong()
    private fun s16(b: ByteArray, o: Int) = u16(b, o).toShort().toInt()

    fun inspect(bytes: ByteArray): Report = runCatching { inspectUnsafe(bytes) }
        .getOrElse { Report(false, false, false, "فایل فونت خراب است") }

    private fun inspectUnsafe(b: ByteArray): Report {
        if (b.size < 12) return Report(false, false, false, "فایل خیلی کوچک است")
        var base = 0
        val tag = u32(b, 0)
        if (tag == 0x74746366L) base = u32(b, 12).toInt() // 'ttcf' → اولین فونت مجموعه
        val sfnt = u32(b, base)
        val ok = sfnt == 0x00010000L || sfnt == 0x4F54544FL /*OTTO*/ || sfnt == 0x74727565L /*true*/
        if (!ok) return Report(false, false, false, "فایل ttf یا otf نیست")
        val numTables = u16(b, base + 4)
        var cmapOff = -1
        for (t in 0 until numTables) {
            val rec = base + 12 + t * 16
            if (u32(b, rec) == 0x636D6170L) { cmapOff = u32(b, rec + 8).toInt(); break }
        }
        if (cmapOff < 0) return Report(true, false, false, "جدول نویسه‌ها (cmap) ندارد")
        val sub = HashSet<Int>()
        val n = u16(b, cmapOff + 2)
        val covered = HashSet<Int>()
        for (k in 0 until n) {
            val rec = cmapOff + 4 + k * 8
            val off = cmapOff + u32(b, rec + 4).toInt()
            if (!sub.add(off)) continue
            when (u16(b, off)) {
                4 -> format4(b, off, covered)
                12 -> format12(b, off, covered)
            }
        }
        val arabic = ARABIC_PROBE.all { it in covered }
        val harakat = HARAKAT_PROBE.all { it in covered }
        return Report(true, arabic, harakat, if (!arabic) "این فونت حروف عربی ندارد" else "")
    }

    private fun format4(b: ByteArray, off: Int, out: MutableSet<Int>) {
        val segX2 = u16(b, off + 6)
        val ends = off + 14
        val starts = ends + segX2 + 2
        val deltas = starts + segX2
        val ranges = deltas + segX2
        for (i in 0 until segX2 / 2) {
            val end = u16(b, ends + i * 2)
            val start = u16(b, starts + i * 2)
            if (end == 0xFFFF && start == 0xFFFF) continue
            val delta = s16(b, deltas + i * 2)
            val ro = u16(b, ranges + i * 2)
            for (cp in (ARABIC_PROBE + HARAKAT_PROBE)) {
                if (cp < start || cp > end) continue
                val glyph = if (ro == 0) (cp + delta) and 0xFFFF else {
                    val gi = ranges + i * 2 + ro + (cp - start) * 2
                    val g = u16(b, gi)
                    if (g == 0) 0 else (g + delta) and 0xFFFF
                }
                if (glyph != 0) out.add(cp)
            }
        }
    }

    private fun format12(b: ByteArray, off: Int, out: MutableSet<Int>) {
        val groups = u32(b, off + 12).toInt()
        for (g in 0 until groups) {
            val o = off + 16 + g * 12
            val s = u32(b, o)
            val e = u32(b, o + 4)
            for (cp in (ARABIC_PROBE + HARAKAT_PROBE)) if (cp in s..e) out.add(cp)
        }
    }
}
