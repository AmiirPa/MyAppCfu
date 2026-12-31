package com.example.ui.calm

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * v76: Moalem28 «اطلاعات من» — the student's name (for the «سلام …» greeting) and an approximate exam date.
 * Stored ONLY on this phone (plain SharedPreferences, excluded from cloud backup and device transfer by
 * data_extraction_rules / backup_rules; never sent to the account sync or any server).
 */
object M28Profile {
    private const val PREFS = "m28_profile"
    private var loaded = false
    var name by mutableStateOf("")
        private set
    /** Jalali «yyyy/MM/dd» with Latin digits, or "" when the student did not set one (the official date is used). */
    var target by mutableStateOf("")
        private set

    /** Highlight hue (0..360) from «رنگ هایلایت»; null = the default yellow. */
    var hlHue by mutableStateOf<Float?>(null)
        private set

    fun setHlHue(ctx: Context, hue: Float) {
        ensure(ctx)
        hlHue = ((hue % 360f) + 360f) % 360f
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putFloat("hl_hue", hlHue!!).apply()
    }

    fun ensure(ctx: Context) {
        if (loaded) return
        val p = ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        hlHue = if (p.contains("hl_hue")) p.getFloat("hl_hue", 52f) else null
        name = p.getString("name", "").orEmpty()
        target = p.getString("target", "").orEmpty()
        loaded = true
    }

    fun save(ctx: Context, newName: String, newTarget: String?) {
        ensure(ctx)
        name = newName.trim().take(40)
        if (newTarget != null) target = latin(newTarget.trim())
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("name", name).putString("target", target).apply()
    }

    /** Epoch day of [target], or null when unset / invalid. */
    fun targetEpochDay(ctx: Context): Long? {
        ensure(ctx)
        return parse(target)
    }

    fun latin(s: String): String = buildString { for (ch in s) append(if (ch in '۰'..'۹') '0' + (ch - '۰') else if (ch in '٠'..'٩') '0' + (ch - '٠') else ch) }

    /** «1406/05/02» (Persian or Latin digits) → epoch day; null when not a valid Jalali date (Moalem28 Jalali.parse). */
    fun parse(s: String): Long? = if (s.isBlank()) null else ir.konkur.planner.m28.Jalali.parse(latin(s))?.toEpochDay()
}
