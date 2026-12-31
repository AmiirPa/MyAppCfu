package com.example.ui.calm

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * v76: Moalem28 TimerScreen keeps «درس در حال مطالعه» (the subject the timer counts for) and «آمار مطالعه هر درس»
 * (minutes per subject). MyAppCfu's timer had no subject, so this small local store adds both: the chosen subject id
 * ("free" = مطالعه آزاد) and the focus seconds recorded for each subject. Stored only on the device.
 */
object M28TimerSubjects {
    private const val PREFS = "m28_timer"
    private const val K_SUBJECT = "subject"
    private const val K_SECS = "secs"

    private val _subject = MutableStateFlow<String?>(null)
    private val _seconds = MutableStateFlow<Map<String, Int>>(emptyMap())
    @Volatile private var loaded = false

    fun subject(ctx: Context): StateFlow<String?> { ensure(ctx); return _subject.asStateFlow() }
    fun seconds(ctx: Context): StateFlow<Map<String, Int>> { ensure(ctx); return _seconds.asStateFlow() }

    @Synchronized private fun ensure(ctx: Context) {
        if (loaded) return
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _subject.value = p.getString(K_SUBJECT, null)
        _seconds.value = decode(p.getString(K_SECS, null))
        loaded = true
    }

    fun setSubject(ctx: Context, id: String) {
        ensure(ctx)
        _subject.value = id
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(K_SUBJECT, id).apply()
    }

    /** Adds [secs] of focus to the chosen subject («free» when none was chosen). */
    @Synchronized fun add(ctx: Context, secs: Int) {
        if (secs <= 0) return
        ensure(ctx)
        val id = _subject.value ?: "free"
        val next = _seconds.value + (id to ((_seconds.value[id] ?: 0) + secs))
        _seconds.value = next
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(K_SECS, encode(next)).apply()
    }

    internal fun encode(m: Map<String, Int>): String = org.json.JSONObject().apply { m.forEach { (k, v) -> put(k, v) } }.toString()
    internal fun decode(s: String?): Map<String, Int> = runCatching {
        val o = org.json.JSONObject(s ?: return emptyMap())
        o.keys().asSequence().associateWith { o.optInt(it) }.filterValues { it > 0 }
    }.getOrDefault(emptyMap())
}
