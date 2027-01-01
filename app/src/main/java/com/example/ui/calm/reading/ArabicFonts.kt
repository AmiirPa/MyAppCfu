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

    fun update(transform: (ArabicFontConfig) -> ArabicFontConfig) {
        val next = transform(config)
        config = next
        ArabicFontConfig.save(kv, next)
    }

    fun select(choice: ArabicFontChoice) = update { it.selectBuiltIn(choice) }
    fun selectCustom(id: String) = update { it.selectCustom(id) }
    fun setScale(scale: Float) = update { it.copy(textScale = scale.coerceIn(ArabicFontConfig.MIN_SCALE, ArabicFontConfig.MAX_SCALE)) }
    fun setQuranForVerses(on: Boolean) = update { it.copy(quranFontForVerses = on) }

    private fun selectedCustomFile(c: ArabicFontConfig = config): File? =
        c.selectedCustom?.path?.let { File(it) }?.takeIf { it.isFile && it.length() > 0 }

    /** آیا فایل این فونت دلخواه هنوز در حافظهٔ برنامه هست و اندروید می‌تواند بخواندش؟ */
    fun isCustomUsable(font: CustomArabicFont): Boolean = customFamily(font.path) != null

    /**
     * فونتِ تکه‌های عربی عادی.
     * @param appFamily قلم فعلی برنامه (پیش‌فرض «فونت گوشی»)؛ برای «همان فونت برنامه».
     */
    fun family(c: ArabicFontConfig = config, appFamily: FontFamily = FontFamily.Default): FontFamily {
        val choice = c.effectiveChoice(selectedCustomFile(c) != null)
        if (choice == ArabicFontChoice.CUSTOM) c.selectedCustom?.let { f -> customFamily(f.path)?.let { return it } }
        val builtIn = if (choice == ArabicFontChoice.CUSTOM) ArabicFontChoice.DEFAULT else choice
        // «همان فونت برنامه» با «فونت گوشی»: عربیِ حرکت‌دار با قلم نسخ خود اندروید (حرف و حرکت در یک قلم)
        // v78.5 (اعراب): «خودکار» — the app's own Persian UI fonts (Vazirmatn, Estedad, Shabnam, Noon, phone font) set
        // vowel marks small and crowded and have no proper Naskh mark positioning; since v76 made Vazirmatn the app
        // default, vocalised Arabic was drawn in it. Arabic runs now take the bundled Noto Naskh Arabic (letters and marks
        // from one Naskh font). Only a font the user imported for the whole app is still followed.
        if (builtIn == ArabicFontChoice.FOLLOW_APP) return if (isBuiltInAppFont(appFamily)) SystemArabicFont.family else appFamily
        return builtInFamily(builtIn)
    }

    private fun isBuiltInAppFont(f: FontFamily): Boolean =
        f == FontFamily.Default || appFontFamilies.any { it == f }

    /**
     * رنگ جدای حرکات فقط با قلم‌های عربیِ مخصوص (داخلی یا دلخواه) که حرف و حرکت را با هم شکل می‌دهند.
     * با «همان فونت برنامه» و «پیش‌فرض گوشی» رنگ جدا روی حرکت، کشیدن حرف و حرکتش را دو تکه می‌کند و
     * پیوستگی حروف و جای حرکات می‌شکند؛ آنجا حرکات هم‌رنگ متن می‌مانند.
     */
    fun marksColorSafe(c: ArabicFontConfig = config): Boolean =
        when (c.effectiveChoice(selectedCustomFile(c) != null)) {
            ArabicFontChoice.FOLLOW_APP, ArabicFontChoice.SYSTEM -> false
            else -> true
        }

    /** فونت آیه‌ها (﴿…﴾). */
    fun verseFamily(c: ArabicFontConfig = config, appFamily: FontFamily = FontFamily.Default): FontFamily =
        if (c.quranFontForVerses) builtInFamily(ArabicFontChoice.AMIRI_QURAN) else family(c, appFamily)

    /** همان فونت فهرست برای پیش‌نمایش ردیف هر فونت دلخواه. */
    fun previewFamily(font: CustomArabicFont): FontFamily? = customFamily(font.path)

    private val customCache = HashMap<String, FontFamily?>()

    private fun customFamily(path: String): FontFamily? {
        synchronized(customCache) { if (customCache.containsKey(path)) return customCache[path] }
        val fam = runCatching {
            val f = File(path)
            require(f.isFile && f.length() > 0)
            val tf = android.graphics.Typeface.createFromFile(f)
            requireNotNull(tf)
            FontFamily(androidx.compose.ui.text.font.Typeface(tf))
        }.getOrNull()
        synchronized(customCache) { customCache[path] = fam }
        return fam
    }

    /**
     * «افزودن فونت دلخواه»: فایل ttf/otf از انتخابگر سیستم (SAF، بدون مجوز حافظه) → بررسی سرآیند و حروف عربی →
     * کپی در حافظهٔ خصوصی برنامه → بارگذاری آزمایشی با اندروید → افزودن به فهرست و انتخاب.
     * فونت‌های قبلی می‌مانند (فقط با «حذف» کاربر پاک می‌شوند).
     * @return پیام به فارسی: خطا، یا هشدار؛ null یعنی بی‌مشکل وارد و انتخاب شد.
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
                    if (total > FontImportRules.MAX_FONT_BYTES) return "فایل بزرگ‌تر از ۳۰ مگابایت است"
                    out.write(buf, 0, r)
                }
                out.toByteArray()
            }
        }.getOrNull() ?: return "فایل خوانده نشد"
        val report = FontFileInspector.inspect(bytes)
        if (!report.usable) return report.reason.ifBlank { "این فایل فونت عربی قابل استفاده نیست" }
        val id = FontImportRules.contentId(bytes)
        config.customFonts.firstOrNull { it.id == id && File(it.path).isFile }?.let { existing ->
            selectCustom(existing.id)
            return "این فونت قبلاً اضافه شده بود؛ انتخاب شد"
        }
        if (config.customFonts.size >= ArabicFontConfig.MAX_CUSTOM_FONTS) {
            return "حداکثر ${FontImportRules.fa(ArabicFontConfig.MAX_CUSTOM_FONTS)} فونت دلخواه؛ اول یکی را حذف کن"
        }
        val dir = File(appContext.filesDir, "fonts").apply { mkdirs() }
        val ext = FontImportRules.extensionFor(name, bytes)
        val tmp = File(dir, "arabic_custom.tmp")
        val dest = File(dir, "arabic_custom_$id.$ext")
        return runCatching {
            tmp.writeBytes(bytes)
            val tf = android.graphics.Typeface.createFromFile(tmp)
            requireNotNull(tf)
            if (dest.exists()) dest.delete()
            check(tmp.renameTo(dest))
            synchronized(customCache) { customCache.remove(dest.path) }
            requireNotNull(customFamily(dest.path))
            update { it.withAdded(CustomArabicFont(id, CustomArabicFont.displayName(name), dest.path)) }
            if (!report.hasHarakat) "فونت اضافه شد؛ ولی بعضی حرکات را ندارد و ممکن است درست نشان داده نشوند" else null
        }.getOrElse {
            tmp.delete()
            dest.delete()
            "اندروید نتوانست این فونت را بخواند"
        }
    }

    /** حذف یک فونت دلخواه: فایل خود برنامه در حافظهٔ خصوصی پاک و از فهرست برداشته می‌شود (به دادهٔ درس‌ها دست نمی‌زند). */
    fun removeCustom(id: String) {
        val font = config.customFonts.firstOrNull { it.id == id } ?: return
        update { it.withRemoved(id) }
        synchronized(customCache) { customCache.remove(font.path) }
        val f = File(font.path)
        // فقط فایل‌هایی که خود برنامه در پوشهٔ fonts ساخته پاک می‌شوند
        if (f.parentFile?.name == "fonts" && f.name.startsWith("arabic_custom")) runCatching { f.delete() }
    }

    /** مشخصات فونت عربی برای همهٔ صفحه‌ها (CompositionLocal). */
    fun spec(c: ArabicFontConfig = config, appFamily: FontFamily = FontFamily.Default): ArabicFontSpec =
        ArabicFontSpec(
            family = family(c, appFamily),
            verseFamily = verseFamily(c, appFamily),
            scale = c.textScale,
            marksColorSafe = marksColorSafe(c)
        )

    companion object {
        const val PREFS = "arabic_font_prefs_v1"

        @Volatile private var instance: ArabicFontStore? = null

        fun get(context: Context): ArabicFontStore = instance ?: synchronized(this) {
            // نسخهٔ ۵۸٫۳: پیش از خواندن تنظیم، یک بار «همان فونت برنامه» (= فونت گوشی) پیش‌فرض می‌شود
            com.example.ui.theme.SystemFontMigration.runOnce(context)
            instance ?: ArabicFontStore(
                context.applicationContext,
                SharedPrefsKeyValueStore(context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE))
            ).also { instance = it }
        }

        private val families = HashMap<ArabicFontChoice, FontFamily>()

        /** The app's built-in Persian UI fonts (regular and bold variants of every preset). */
        internal val appFontFamilies: List<FontFamily> by lazy(LazyThreadSafetyMode.PUBLICATION) {
            com.example.ui.theme.BuiltInFontPreset.entries.flatMap { listOf(it.toFontFamily(false), it.toFontFamily(true)) }
        }

        fun builtInFamily(choice: ArabicFontChoice): FontFamily = synchronized(families) {
            families.getOrPut(choice) {
                when (choice) {
                    ArabicFontChoice.AMIRI -> FontFamily(Font(R.font.amiri, FontWeight.Normal), Font(R.font.amiri_bold, FontWeight.Bold))
                    // real Noto Naskh Arabic (noto_naskh_arabic.ttf replaced droid_naskh.ttf) + its real Bold
                    ArabicFontChoice.NOTO_NASKH -> FontFamily(Font(R.font.noto_naskh_arabic, FontWeight.Normal), Font(R.font.noto_naskh_arabic_bold, FontWeight.Bold))
                    ArabicFontChoice.MIRZA -> FontFamily(Font(R.font.mirza, FontWeight.Normal), Font(R.font.mirza_bold, FontWeight.Bold))
                    ArabicFontChoice.NOTO_KUFI -> FontFamily(Font(R.font.noto_kufi_arabic, FontWeight.Normal))
                    ArabicFontChoice.KUFAM -> FontFamily(Font(R.font.kufam, FontWeight.Normal))
                    ArabicFontChoice.REEM_KUFI -> FontFamily(Font(R.font.reem_kufi, FontWeight.Normal))
                    ArabicFontChoice.IBM_PLEX_ARABIC -> FontFamily(Font(R.font.ibm_plex_sans_arabic, FontWeight.Normal), Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold))
                    ArabicFontChoice.CAIRO -> FontFamily(Font(R.font.cairo, FontWeight.Normal))
                    ArabicFontChoice.ALMARAI -> FontFamily(Font(R.font.almarai, FontWeight.Normal), Font(R.font.almarai_bold, FontWeight.Bold))
                    ArabicFontChoice.ALEXANDRIA -> FontFamily(Font(R.font.alexandria, FontWeight.Normal))
                    ArabicFontChoice.CHANGA -> FontFamily(Font(R.font.changa, FontWeight.Normal))
                    ArabicFontChoice.EL_MESSIRI -> FontFamily(Font(R.font.el_messiri, FontWeight.Normal))
                    ArabicFontChoice.AREF_RUQAA -> FontFamily(Font(R.font.aref_ruqaa, FontWeight.Normal), Font(R.font.aref_ruqaa_bold, FontWeight.Bold))
                    ArabicFontChoice.NOTO_NASTALIQ -> FontFamily(Font(R.font.noto_nastaliq_urdu, FontWeight.Normal))
                    ArabicFontChoice.VAZIRMATN -> FontFamily(Font(R.font.vazirmatn, FontWeight.Normal), Font(R.font.vazirmatn_bold, FontWeight.Bold))
                    ArabicFontChoice.LATEEF -> FontFamily(Font(R.font.lateef, FontWeight.Normal))
                    ArabicFontChoice.HARMATTAN -> FontFamily(Font(R.font.harmattan, FontWeight.Normal), Font(R.font.harmattan_bold, FontWeight.Bold))
                    ArabicFontChoice.MARKAZI -> FontFamily(Font(R.font.markazi_text, FontWeight.Normal))
                    ArabicFontChoice.AMIRI_QURAN -> FontFamily(Font(R.font.amiri_quran, FontWeight.Normal))
                    // قلم نسخ اندروید (Noto Naskh، از داخل برنامه؛ نه شهرزاد)
                    ArabicFontChoice.SYSTEM, ArabicFontChoice.FOLLOW_APP -> SystemArabicFont.family
                    // Bold واقعی (scheherazade_bold = Scheherazade New Bold 700) تا عبارت عربی در عنوان‌های پررنگ کنار فارسیِ Bold نازک نماند
                    else -> FontFamily(
                        Font(R.font.scheherazade_new, FontWeight.Normal),
                        Font(R.font.scheherazade_new, FontWeight.Medium),
                        Font(R.font.scheherazade_bold, FontWeight.SemiBold),
                        Font(R.font.scheherazade_bold, FontWeight.Bold),
                        Font(R.font.scheherazade_bold, FontWeight.ExtraBold),
                        Font(R.font.scheherazade_bold, FontWeight.Black)
                    )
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
