package com.example.ui.calm.art.backgrounds

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * ترجیح پس‌زمینه (فقط ظاهر). در SharedPreferences جداگانهٔ «app_backgrounds_v7» ذخیره می‌شود؛
 * بار اول مقدار قدیمی «background_style» از «ui_v5_personalization» خوانده و کوچ داده می‌شود.
 */
@Stable
class BackgroundPrefs private constructor(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val legacy = context.applicationContext.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE)

    var kind by mutableStateOf(
        BackgroundKindCodec.decode(prefs.getString(K_KIND, null), legacy.getString(LEGACY_KEY, null))
    )
        private set

    var perSubject by mutableStateOf(prefs.getBoolean(K_PER_SUBJECT, false))
        private set

    fun select(value: BackgroundKind) {
        kind = value
        prefs.edit().putString(K_KIND, BackgroundKindCodec.encode(value)).apply()
    }

    fun updatePerSubject(value: Boolean) {
        perSubject = value
        prefs.edit().putBoolean(K_PER_SUBJECT, value).apply()
    }

    fun effectiveFor(subjectId: String?): BackgroundKind = SubjectBackgrounds.effective(kind, perSubject, subjectId)

    companion object {
        const val PREFS = "app_backgrounds_v7"
        const val K_KIND = "kind"
        const val K_PER_SUBJECT = "per_subject"
        const val LEGACY_PREFS = "ui_v5_personalization"
        const val LEGACY_KEY = "background_style"

        @Volatile private var instance: BackgroundPrefs? = null

        fun get(context: Context): BackgroundPrefs =
            instance ?: synchronized(this) {
                instance ?: BackgroundPrefs(context.applicationContext).also { instance = it }
            }

        /** نمونهٔ تازه که دوباره از دیسک می‌خواند (برای آزمون ماندگاری). */
        @VisibleForTesting
        fun fresh(context: Context): BackgroundPrefs = BackgroundPrefs(context.applicationContext)
    }
}

@Composable
fun rememberBackgroundPrefs(): BackgroundPrefs = BackgroundPrefs.get(LocalContext.current)

/** نوع پس‌زمینهٔ انتخاب‌شده برای کل برنامه (در CalmTheme فراهم می‌شود). */
val LocalAppBackground = compositionLocalOf { BackgroundKind.DEFAULT }
