package com.example.ui.calm.reading

/*
 * تنظیم «فونت عربی» (منطق خالص، قابل آزمون روی JVM): انتخاب فونت، فونت دلخواه، اندازهٔ جدای عربی
 * و قلم قرآنی برای آیه‌ها. ذخیره روی هر انبار کلید-مقدار (SharedPreferences در برنامه، Map در آزمون).
 * همهٔ فونت‌های داخلی مجوز SIL OFL 1.1 دارند (assets/licenses/arabic_fonts_OFL.txt).
 */

enum class ArabicFontChoice(val id: String, val title: String, val note: String) {
    /** همان قلم برنامه (پیش‌فرض «فونت گوشی»)؛ اگر قلم برنامه عوض شود، عبارت‌های عربی هم با آن عوض می‌شوند. */
    FOLLOW_APP("follow_app", "همان فونت برنامه", "پیش‌فرض؛ فونت گوشی، یا هر فونتی که برای برنامه انتخاب کنی"),
    SCHEHERAZADE_NEW("scheherazade_new", "شهرزاد جدید", "حرکات درشت و جدا (SIL)"),
    AMIRI("amiri", "امیری", "نسخ کتابی کلاسیک، شبیه کتاب درسی"),
    NOTO_NASKH("noto_naskh", "نوتو نسخ عربی", "نسخ استاندارد و تمیز گوگل؛ حرکات دقیق"),
    MIRZA("mirza", "میرزا", "نسخ ظریف و کتابی، مناسب متن بلند"),
    NOTO_KUFI("noto_kufi", "نوتو کوفی", "کوفی مدرن و خوانای گوگل"),
    KUFAM("kufam", "کوفام", "کوفی شیک و هندسی"),
    REEM_KUFI("reem_kufi", "ریم کوفی", "کوفی کلاسیک تزئینی، برای عنوان‌ها"),
    IBM_PLEX_ARABIC("ibm_plex_arabic", "آی‌بی‌ام پلکس عربی", "بی‌سریف حرفه‌ای و بسیار خوانا"),
    CAIRO("cairo", "قاهره (Cairo)", "بی‌سریف محبوب و مدرن"),
    ALMARAI("almarai", "المراعی", "بی‌سریف گرد و تمیز، پرطرفدار"),
    ALEXANDRIA("alexandria", "اسکندریه", "بی‌سریف مدرن و پهن"),
    CHANGA("changa", "چنگا", "بی‌سریف فشرده و امروزی"),
    EL_MESSIRI("el_messiri", "المسیری", "نسخ مدرن و خوش‌فرم"),
    AREF_RUQAA("aref_ruqaa", "عارف رقعه", "خط رقعه، دست‌نویس‌گونه و شیک"),
    NOTO_NASTALIQ("noto_nastaliq", "نوتو نستعلیق", "نستعلیق خوش‌خط"),
    VAZIRMATN("vazirmatn", "وزیرمتن", "بی‌سریف فارسی‌عربی، هماهنگ با رابط برنامه"),
    LATEEF("lateef", "لطیف", "نستعلیق‌گونهٔ خوانا با حرکات واضح (SIL)"),
    HARMATTAN("harmattan", "هرمتان", "ساده و گرد، برای اندازهٔ کوچک (SIL)"),
    MARKAZI("markazi", "مرکزی", "نسخ مدرن و فشرده"),
    AMIRI_QURAN("amiri_quran", "امیری قرآن", "قلم مصحف؛ مناسب آیه‌ها"),
    SYSTEM("system", "پیش‌فرض گوشی", "قلم عربی خود اندروید، بدون فونت جدا"),
    CUSTOM("custom", "فونت دلخواه", "فایل ttf/otf خودت از گوشی");

    companion object {
        val DEFAULT = FOLLOW_APP
        fun fromId(id: String?): ArabicFontChoice = entries.firstOrNull { it.id == id } ?: DEFAULT
        /** فونت‌های داخلی برنامه + «پیش‌فرض گوشی» (بدون «فونت دلخواه» که فهرست جدا دارد). */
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

/** یک فونت دلخواهِ واردشده: شناسهٔ پایدار (اثر محتوای فایل)، نام فایل اصلی، مسیر کپی در حافظهٔ برنامه. */
data class CustomArabicFont(val id: String, val name: String, val path: String) {
    companion object {
        private const val FIELD = '\u001F'
        private const val ROW = '\u001E'
        private fun clean(s: String) = s.filter { it != FIELD && it != ROW && it != '\n' }.trim()

        fun encode(list: List<CustomArabicFont>): String =
            list.joinToString(ROW.toString()) { "${clean(it.id)}$FIELD${clean(it.name)}$FIELD${clean(it.path)}" }

        fun decode(raw: String?): List<CustomArabicFont> {
            if (raw.isNullOrEmpty()) return emptyList()
            return raw.split(ROW).mapNotNull { row ->
                val f = row.split(FIELD)
                if (f.size != 3 || f[0].isBlank() || f[2].isBlank()) null
                else CustomArabicFont(f[0], f[1].ifBlank { "font" }, f[2])
            }.distinctBy { it.id }
        }

        /** نام نمایشی: بدون پسوند و کوتاه، تا ردیف تنظیمات در ۳۶۰dp نشکند. */
        fun displayName(fileName: String): String {
            val base = fileName.substringAfterLast('/').let { n ->
                val dot = n.lastIndexOf('.')
                if (dot >= 0 && n.substring(dot + 1).lowercase() in setOf("ttf", "otf", "ttc")) n.substring(0, dot) else n
            }.trim().ifBlank { "فونت" }
            return if (base.length > 40) base.take(39) + "…" else base
        }
    }
}

data class ArabicFontConfig(
    val choice: ArabicFontChoice = ArabicFontChoice.DEFAULT,
    /** فونت‌های دلخواهِ واردشده (هر کدام کپی در حافظهٔ برنامه). */
    val customFonts: List<CustomArabicFont> = emptyList(),
    /** شناسهٔ فونت دلخواهِ انتخاب‌شده (وقتی choice == CUSTOM). */
    val selectedCustomId: String? = null,
    /** ضریب اندازهٔ متن عربی نسبت به متن فارسی کنارش. */
    val textScale: Float = DEFAULT_SCALE,
    /** آیه‌های داخل ﴿﴾ با قلم امیری قرآن (مستقل از فونت انتخابی). پیش‌فرض خاموش: همه‌چیز با فونت انتخابی عوض شود. */
    val quranFontForVerses: Boolean = false
) {
    val selectedCustom: CustomArabicFont?
        get() = if (choice == ArabicFontChoice.CUSTOM) customFonts.firstOrNull { it.id == selectedCustomId } else null

    /** سازگاری با کد قدیمی: مسیر و نام فونت دلخواهِ انتخاب‌شده. */
    val customPath: String? get() = selectedCustom?.path
    val customName: String? get() = selectedCustom?.name

    /** اگر فونت دلخواه انتخاب شده ولی فایلش نیست یا از فهرست حذف شده، به پیش‌فرض برمی‌گردد. */
    fun effectiveChoice(customFileExists: Boolean): ArabicFontChoice =
        if (choice == ArabicFontChoice.CUSTOM && (selectedCustom == null || !customFileExists)) ArabicFontChoice.DEFAULT else choice

    fun selectBuiltIn(c: ArabicFontChoice): ArabicFontConfig =
        if (c == ArabicFontChoice.CUSTOM) this else copy(choice = c, selectedCustomId = null)

    fun selectCustom(id: String): ArabicFontConfig =
        if (customFonts.any { it.id == id }) copy(choice = ArabicFontChoice.CUSTOM, selectedCustomId = id) else this

    /** افزودن (یا اگر همان فایل قبلاً آمده، فقط انتخاب) و انتخاب فونت تازه. */
    fun withAdded(font: CustomArabicFont): ArabicFontConfig {
        val list = if (customFonts.any { it.id == font.id }) customFonts else (customFonts + font).takeLast(MAX_CUSTOM_FONTS)
        return copy(customFonts = list, choice = ArabicFontChoice.CUSTOM, selectedCustomId = font.id)
    }

    /** حذف یک فونت دلخواه از فهرست؛ اگر انتخاب‌شده بود، به پیش‌فرض برمی‌گردد. */
    fun withRemoved(id: String): ArabicFontConfig {
        val list = customFonts.filterNot { it.id == id }
        val wasSelected = choice == ArabicFontChoice.CUSTOM && selectedCustomId == id
        return copy(
            customFonts = list,
            choice = if (wasSelected) ArabicFontChoice.DEFAULT else choice,
            selectedCustomId = if (wasSelected) null else selectedCustomId
        )
    }

    companion object {
        const val MIN_SCALE = 0.85f
        const val MAX_SCALE = 1.6f
        /** ۱ = هم‌اندازهٔ متن فارسی کنارش (پیش‌فرض با قلم خود برنامه). */
        const val DEFAULT_SCALE = 1.0f
        const val MAX_CUSTOM_FONTS = 12

        const val K_CHOICE = "arabic_font_choice_v1"
        /** کلیدهای قدیمی (یک فونت دلخواه)؛ فقط برای انتقال به فهرست خوانده می‌شوند. */
        const val K_PATH = "arabic_font_custom_path_v1"
        const val K_NAME = "arabic_font_custom_name_v1"
        const val K_CUSTOM_LIST = "arabic_font_custom_list_v2"
        const val K_CUSTOM_SELECTED = "arabic_font_custom_selected_v2"
        const val K_SCALE = "arabic_text_scale_v1"
        const val K_QURAN = "arabic_quran_for_verses_v2"
        /** یک‌بار: اندازهٔ پیش‌فرض قدیمی عربی (۱٫۱۲) به پیش‌فرض تازه (۱، هم‌اندازهٔ متن فارسی) برمی‌گردد (قلم را ۵۸٫۳ عوض کرده است). */
        const val K_DEFAULT_MIGRATED = "arabic_font_default_app_font_v3"
        const val LEGACY_ID = "legacy"

        fun load(kv: KeyValueStore): ArabicFontConfig {
            var list = CustomArabicFont.decode(kv.getString(K_CUSTOM_LIST))
            var selected = kv.getString(K_CUSTOM_SELECTED)
            val legacyPath = kv.getString(K_PATH)
            if (kv.getString(K_CUSTOM_LIST) == null && !legacyPath.isNullOrBlank()) {
                // نسخهٔ قبل فقط یک فونت دلخواه داشت: همان فایل بی‌کم‌وکاست به فهرست می‌آید.
                list = listOf(CustomArabicFont(LEGACY_ID, kv.getString(K_NAME) ?: "فونت دلخواه", legacyPath))
                if (selected == null) selected = LEGACY_ID
            }
            var choice = ArabicFontChoice.fromId(kv.getString(K_CHOICE))
            var scale = kv.getFloat(K_SCALE, DEFAULT_SCALE).let { if (it.isNaN()) DEFAULT_SCALE else it.coerceIn(MIN_SCALE, MAX_SCALE) }
            if (!kv.getBoolean(K_DEFAULT_MIGRATED, false)) {
                // اندازهٔ پیش‌فرض قدیمی ذخیره شده بود → پیش‌فرض تازه؛ قلم انتخاب‌شده دست نمی‌خورد
                // (قلم پیش‌فرض را مهاجرت یک‌بارهٔ ۵۸٫۳، SystemFontMigration، به «همان فونت برنامه» برده است)
                if (kotlin.math.abs(scale - 1.12f) < 0.001f) scale = DEFAULT_SCALE
                kv.put(mapOf(K_DEFAULT_MIGRATED to true, K_CHOICE to choice.id, K_SCALE to scale))
            }
            return ArabicFontConfig(
                choice = choice,
                customFonts = list,
                selectedCustomId = selected?.takeIf { id -> list.any { it.id == id } },
                textScale = scale,
                quranFontForVerses = kv.getBoolean(K_QURAN, false)
            )
        }

        fun save(kv: KeyValueStore, c: ArabicFontConfig) {
            kv.put(
                mapOf(
                    K_CHOICE to c.choice.id,
                    K_CUSTOM_LIST to CustomArabicFont.encode(c.customFonts),
                    K_CUSTOM_SELECTED to c.selectedCustomId,
                    K_PATH to null,
                    K_NAME to null,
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

/** قاعده‌های افزودن فونت دلخواه (منطق خالص، قابل آزمون روی JVM). */
object FontImportRules {
    const val MAX_FONT_BYTES = 30 * 1024 * 1024

    /** شناسهٔ پایدار از محتوای فایل: همان فایل دوبار اضافه نمی‌شود. */
    fun contentId(bytes: ByteArray): String =
        java.security.MessageDigest.getInstance("SHA-256").digest(bytes).take(8).joinToString("") { "%02x".format(it) }

    /** پسوند فایل کپی‌شده از روی سرآیند (OTTO = otf)، نه فقط نام فایل. */
    fun extensionFor(name: String, bytes: ByteArray): String {
        val otto = bytes.size >= 4 && bytes[0] == 'O'.code.toByte() && bytes[1] == 'T'.code.toByte() &&
            bytes[2] == 'T'.code.toByte() && bytes[3] == 'O'.code.toByte()
        return when {
            otto -> "otf"
            name.lowercase().endsWith(".otf") -> "otf"
            else -> "ttf"
        }
    }

    fun fa(n: Int): String = n.toString().map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")
}
