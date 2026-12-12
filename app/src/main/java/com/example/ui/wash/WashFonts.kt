package com.example.ui.wash

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.svgtext.Text

/*
 * «فونت» در «موج رنگ»: قلم و اندازه برای هر بخش (رابط، متن درس، انگلیسی، اعداد). متن عربی همان تنظیم موجود
 * «فونت عبارات عربی» است (همان‌جا قلم و اندازه دارد). فقط قلم‌هایی که خود برنامه از قبل در کد استفاده می‌کند
 * پیشنهاد می‌شوند، پس اندازهٔ APK تغییر نمی‌کند. پیش‌فرض همه = وزیرمتن (قلم فعلی برنامه).
 * ذخیره در فایل تنظیمات جدا («wash_font_prefs») تا هیچ تنظیم یا عدد دیگری دست نخورد.
 */
enum class WashFontChoice(val label: String) {
    VAZIRMATN("وزیرمتن"), SHABNAM("شبنم"), ESTEDAD("استعداد"), IRANSANSX("ایران‌سنس X"), IRANYEKANX("ایران‌یکان X"),
    HARMATTAN("هرمتن"), AMIRI("امیری"), SCHEHERAZADE("شهرزاد"), DROID_NASKH("دروید نسخ"), MARKAZI("مرکزی"), LATEEF("لطیف");

    fun family(): FontFamily = familyCache.getOrPut(this) { build() }

    private fun build(): FontFamily = when (this) {
        VAZIRMATN -> com.example.ui.theme.VazirmatnFontFamily
        SHABNAM -> FontFamily(Font(R.font.shabnam, FontWeight.Normal), Font(R.font.shabnam_bold, FontWeight.Bold))
        ESTEDAD -> FontFamily(Font(R.font.estedad, FontWeight.Normal), Font(R.font.estedad_bold, FontWeight.Bold))
        IRANSANSX -> FontFamily(Font(R.font.iransansx, FontWeight.Normal), Font(R.font.iransansx_medium, FontWeight.Medium), Font(R.font.iransansx_bold, FontWeight.Bold))
        IRANYEKANX -> FontFamily(Font(R.font.iranyekanx, FontWeight.Normal), Font(R.font.iranyekanx_medium, FontWeight.Medium), Font(R.font.iranyekanx_bold, FontWeight.Bold))
        HARMATTAN -> FontFamily(Font(R.font.harmattan, FontWeight.Normal), Font(R.font.harmattan_bold, FontWeight.Bold))
        AMIRI -> FontFamily(Font(R.font.amiri, FontWeight.Normal), Font(R.font.amiri_bold, FontWeight.Bold))
        SCHEHERAZADE -> FontFamily(Font(R.font.scheherazade_new, FontWeight.Normal))
        DROID_NASKH -> FontFamily(Font(R.font.droid_naskh, FontWeight.Normal))
        MARKAZI -> FontFamily(Font(R.font.markazi_text, FontWeight.Normal))
        LATEEF -> FontFamily(Font(R.font.lateef, FontWeight.Normal))
    }
}

private val familyCache = java.util.concurrent.ConcurrentHashMap<WashFontChoice, FontFamily>()

enum class WashFontArea(val label: String, val sample: String, val ltr: Boolean) {
    UI("رابط برنامه", "امروز · درس‌ها · شروع", false),
    LESSON("متن درس‌ها", "شناسه یعنی «چه کسی؟»؛ آخر فعل می‌چسبد.", false),
    ENGLISH("متن انگلیسی", "I went to school.", true),
    NUMBERS("اعداد", "۱۲ روز · ۳ از ۸ · ۷۵٪", false)
}

object WashFontState {
    private const val PREFS = "wash_font_prefs"
    @Volatile private var loaded = false
    var fonts by mutableStateOf(WashFontArea.entries.associateWith { WashFontChoice.VAZIRMATN })
        private set
    var scales by mutableStateOf(WashFontArea.entries.associateWith { 1f })
        private set

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            runCatching {
                val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                fonts = WashFontArea.entries.associateWith { a ->
                    WashFontChoice.entries.firstOrNull { it.name == p.getString("font_${a.name}", null) } ?: WashFontChoice.VAZIRMATN
                }
                scales = WashFontArea.entries.associateWith { a -> p.getFloat("scale_${a.name}", 1f).coerceIn(0.85f, 1.4f) }
            }
            loaded = true
        }
    }

    fun setFont(context: Context, area: WashFontArea, choice: WashFontChoice) {
        fonts = fonts + (area to choice)
        runCatching { context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("font_${area.name}", choice.name).apply() }
    }

    fun setScale(context: Context, area: WashFontArea, value: Float) {
        val v = value.coerceIn(0.85f, 1.4f)
        scales = scales + (area to v)
        runCatching { context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putFloat("scale_${area.name}", v).apply() }
    }

    fun family(area: WashFontArea): FontFamily = (fonts[area] ?: WashFontChoice.VAZIRMATN).family()
    fun scale(area: WashFontArea): Float = scales[area] ?: 1f
}

@Composable
fun rememberWashFonts(): WashFontState {
    WashFontState.init(LocalContext.current)
    return WashFontState
}

/** سبک متن اعداد (شمارنده‌ها، پیوستگی، درصدها). */
val LocalWashNumberFont = staticCompositionLocalOf<FontFamily?> { null }

@Composable
fun TextStyle.withNumberFont(): TextStyle {
    val f = LocalWashNumberFont.current ?: return this
    val s = WashFontState.scale(WashFontArea.NUMBERS)
    return copy(fontFamily = f, fontSize = fontSize * s)
}

/** بخش «فونت» تنظیمات (فقط «موج رنگ»): قلم + اندازه برای هر بخش، با پیش‌نمایش زنده. */
@Composable
fun WashFontSettings(onOpenArabicFont: () -> Unit) {
    val context = LocalContext.current
    val st = rememberWashFonts()
    val c = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.testTag("settings_wash_fonts")) {
        WashFontArea.entries.forEach { area ->
            val choice = st.fonts[area] ?: WashFontChoice.VAZIRMATN
            val scale = st.scales[area] ?: 1f
            Text(area.label, style = MaterialTheme.typography.titleSmall, color = c.onSurface)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WashFontChoice.entries.forEach { f ->
                    val sel = f == choice
                    Text(
                        f.label,
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = f.family()),
                        color = if (sel) c.onPrimary else c.onSurface,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(WashShapes.pill)
                            .background(if (sel) c.primary else c.surface)
                            .border(2.dp, if (sel) c.primary else c.outline, WashShapes.pill)
                            .clickable(role = Role.RadioButton) { st.setFont(context, area, f) }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }
            Slider(
                value = scale,
                onValueChange = { st.setScale(context, area, it) },
                valueRange = 0.85f..1.4f,
                steps = 10,
                modifier = Modifier.washFocusRing(WashShapes.pill)
            )
            Text(
                area.sample,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = choice.family(),
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize * scale,
                    textDirection = if (area.ltr) TextDirection.Ltr else TextDirection.Rtl
                ),
                color = c.onSurface,
                modifier = Modifier.fillMaxWidth().clip(WashShapes.m).background(c.surfaceContainerHigh).padding(10.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        WashGhostButton("متن عربی: فونت و اندازه (تنظیم موجود «فونت عبارات عربی»)", onClick = onOpenArabicFont, modifier = Modifier.fillMaxWidth())
    }
}
