package com.example.ui.calm.reading

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.R
import java.io.File

/*
 * «فونت عربی» در برنامه: فونت‌های داخلی (همه OFL)، فونت دلخواه (SAF ← کپی در حافظهٔ برنامه ← بررسی)،
 * اندازهٔ جدای متن عربی. فقط روی تکه‌های عربی (ArabicScript.runs) اعمال می‌شود؛ قلم فارسی دست نمی‌خورد.
 */

class SharedPrefsKeyValueStore(private val prefs: SharedPreferences) : KeyValueStore {
    override fun getString(key: String): String? = prefs.getString(key, null)
    override fun getFloat(key: String, default: Float): Float = runCatching { prefs.getFloat(key, default) }.getOrDefault(default)
    override fun getBoolean(key: String, default: Boolean): Boolean = runCatching { prefs.getBoolean(key, default) }.getOrDefault(default)
    override fun put(values: Map<String, Any?>) {
        val e = prefs.edit()
        values.forEach { (k, v) ->
            when (v) {
                null -> e.remove(k)
                is String -> e.putString(k, v)
                is Float -> e.putFloat(k, v)
                is Boolean -> e.putBoolean(k, v)
                is Int -> e.putInt(k, v)
            }
        }
        e.apply()
    }
}

@Stable
class ArabicFontStore internal constructor(private val appContext: Context, private val kv: KeyValueStore) {
    var config by mutableStateOf(ArabicFontConfig.load(kv))
        private set

    private var customCache: Pair<String, FontFamily?>? = null

    fun update(transform: (ArabicFontConfig) -> ArabicFontConfig) {
        val next = transform(config)
        config = next
        ArabicFontConfig.save(kv, next)
    }

    fun select(choice: ArabicFontChoice) = update { it.copy(choice = choice) }
    fun setScale(scale: Float) = update { it.copy(textScale = scale.coerceIn(ArabicFontConfig.MIN_SCALE, ArabicFontConfig.MAX_SCALE)) }
    fun setQuranForVerses(on: Boolean) = update { it.copy(quranFontForVerses = on) }

    private fun customFile(): File? = config.customPath?.let { File(it) }?.takeIf { it.isFile && it.length() > 0 }

    /** فونتِ تکه‌های عربی عادی. */
    fun family(c: ArabicFontConfig = config): FontFamily {
        val choice = c.effectiveChoice(customFile() != null)
        if (choice == ArabicFontChoice.CUSTOM) customFamily()?.let { return it }
        return builtInFamily(if (choice == ArabicFontChoice.CUSTOM) ArabicFontChoice.DEFAULT else choice)
    }

    /** فونت آیه‌ها (﴿…﴾). */
    fun verseFamily(c: ArabicFontConfig = config): FontFamily =
        if (c.quranFontForVerses) builtInFamily(ArabicFontChoice.AMIRI_QURAN) else family(c)

    private fun customFamily(): FontFamily? {
        val path = config.customPath ?: return null
        customCache?.let { if (it.first == path) return it.second }
        val fam = runCatching {
            val f = File(path)
            val tf = android.graphics.Typeface.createFromFile(f)
            requireNotNull(tf)
            FontFamily(androidx.compose.ui.text.font.Typeface(tf))
        }.getOrNull()
        customCache = path to fam
        return fam
    }

    /**
     * فونت دلخواه از گوشی: کپی در حافظهٔ برنامه، بررسی سرآیند و حروف عربی، بارگذاری آزمایشی.
     * @return پیام خطا به فارسی، یا null اگر موفق بود (و فونت دلخواه انتخاب شد).
     */
    fun importCustom(uri: Uri): String? {
        val resolver = appContext.contentResolver
        val name = runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull() ?: uri.lastPathSegment ?: "font"
        val bytes = runCatching {
            resolver.openInputStream(uri)?.use { input ->
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(16 * 1024)
                var total = 0
                while (true) {
                    val r = input.read(buf)
                    if (r < 0) break
                    total += r
                    if (total > MAX_FONT_BYTES) return "فایل بزرگ‌تر از ۳۰ مگابایت است"
                    out.write(buf, 0, r)
                }
                out.toByteArray()
            }
        }.getOrNull() ?: return "فایل خوانده نشد"
        val report = FontFileInspector.inspect(bytes)
        if (!report.usable) return report.reason.ifBlank { "این فایل فونت عربی قابل استفاده نیست" }
        val dir = File(appContext.filesDir, "fonts").apply { mkdirs() }
        val ext = if (name.lowercase().endsWith(".otf")) "otf" else "ttf"
        val tmp = File(dir, "arabic_custom.tmp")
        val dest = File(dir, "arabic_custom_${System.currentTimeMillis()}.$ext")
        return runCatching {
            tmp.writeBytes(bytes)
            val tf = android.graphics.Typeface.createFromFile(tmp)
            requireNotNull(tf)
            check(tmp.renameTo(dest))
            // فایل دلخواه قبلی پاک می‌شود (فقط فایل فونت خود برنامه، نه داده)
            config.customPath?.let { old -> if (old != dest.path) runCatching { File(old).delete() } }
            customCache = null
            update { it.copy(choice = ArabicFontChoice.CUSTOM, customPath = dest.path, customName = name) }
            if (!report.hasHarakat) "فونت وارد شد؛ ولی بعضی حرکات را ندارد و ممکن است درست نشان داده نشوند" else null
        }.getOrElse {
            tmp.delete()
            "اندروید نتوانست این فونت را بخواند"
        }
    }

    companion object {
        const val PREFS = "arabic_font_prefs_v1"
        private const val MAX_FONT_BYTES = 30 * 1024 * 1024

        @Volatile private var instance: ArabicFontStore? = null

        fun get(context: Context): ArabicFontStore = instance ?: synchronized(this) {
            instance ?: ArabicFontStore(
                context.applicationContext,
                SharedPrefsKeyValueStore(context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE))
            ).also { instance = it }
        }

        private val families = HashMap<ArabicFontChoice, FontFamily>()

        fun builtInFamily(choice: ArabicFontChoice): FontFamily = synchronized(families) {
            families.getOrPut(choice) {
                when (choice) {
                    ArabicFontChoice.AMIRI -> FontFamily(Font(R.font.amiri, FontWeight.Normal), Font(R.font.amiri_bold, FontWeight.Bold))
                    ArabicFontChoice.NOTO_NASKH -> FontFamily(Font(R.font.droid_naskh, FontWeight.Normal))
                    ArabicFontChoice.LATEEF -> FontFamily(Font(R.font.lateef, FontWeight.Normal))
                    ArabicFontChoice.HARMATTAN -> FontFamily(Font(R.font.harmattan, FontWeight.Normal), Font(R.font.harmattan_bold, FontWeight.Bold))
                    ArabicFontChoice.MARKAZI -> FontFamily(Font(R.font.markazi_text, FontWeight.Normal))
                    ArabicFontChoice.AMIRI_QURAN -> FontFamily(Font(R.font.amiri_quran, FontWeight.Normal))
                    else -> FontFamily(Font(R.font.scheherazade_new, FontWeight.Normal), Font(R.font.scheherazade_new, FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
fun rememberArabicFontStore(): ArabicFontStore {
    val ctx = LocalContext.current
    return remember { ArabicFontStore.get(ctx) }
}
