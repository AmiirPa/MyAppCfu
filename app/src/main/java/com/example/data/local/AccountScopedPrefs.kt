package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Per-account SharedPreferences for the device-wide stores that predate accounts
 * (AdaptiveLocalStore, FocusSessionStore, MemorizedStore, LessonMarksStore) — the same
 * pattern as [LocalKonkoorStore] (dc453fd):
 *
 * - guest (signed out, `accountId == null`) keeps the original file `baseName`;
 * - each signed-in account gets `baseName__<sanitised uid>`;
 * - nothing is lost on upgrade: the device's *legacy owner* (the account that already adopted
 *   the old LocalKonkoorStore data, otherwise the first account that signs in) gets a one-time
 *   COPY of the old shared file. Other accounts start empty. The guest file is never cleared.
 *
 * Every store adopts for the same legacy owner, so a user's lessons, adaptive history, focus
 * minutes, memorised items and marks all move together even if a store is first opened later.
 */
object AccountScopedPrefs {
    private const val META_PREFS = "account_scope_meta_v1"
    private const val KEY_LEGACY_OWNER = "legacy_owner_account"
    /** Written into the legacy (guest) file once its data was copied to the owner. */
    const val KEY_ADOPTED_BY: String = "legacy_adopted_by_account_v1"
    /** Written into a scoped file once it was initialised (adopted or started empty). */
    const val KEY_ACCOUNT_INITIALIZED: String = "account_store_initialized_v1"
    /** Same keys LocalKonkoorStore uses (its file name and adoption marker). */
    private const val KONKOOR_PREFS = "konkoor_local_offline_store"

    fun sanitize(accountId: String): String = accountId.replace(Regex("[^A-Za-z0-9_-]"), "_")

    fun prefsNameFor(baseName: String, accountId: String): String = baseName + "__" + sanitize(accountId)

    /**
     * The one account on this device that inherits pre-account data. Fixed the first time it is
     * asked with a non-null [candidate] (or taken from LocalKonkoorStore's earlier adoption).
     */
    @Synchronized
    fun legacyOwner(context: Context, candidate: String?): String? {
        val app = context.applicationContext
        val meta = app.getSharedPreferences(META_PREFS, Context.MODE_PRIVATE)
        meta.getString(KEY_LEGACY_OWNER, null)?.let { return it }
        val fromKonkoor = app.getSharedPreferences(KONKOOR_PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ADOPTED_BY, null)
        val owner = fromKonkoor ?: candidate?.takeIf { it.isNotBlank() } ?: return null
        meta.edit().putString(KEY_LEGACY_OWNER, owner).commit()
        return owner
    }

    /** Opens [baseName] for [accountId] (`null`/blank = guest), adopting legacy data once if due. */
    @Synchronized
    fun open(context: Context, baseName: String, accountId: String?): SharedPreferences {
        val app = context.applicationContext
        val account = accountId?.takeIf { it.isNotBlank() }
            ?: return app.getSharedPreferences(baseName, Context.MODE_PRIVATE)
        val scoped = app.getSharedPreferences(prefsNameFor(baseName, account), Context.MODE_PRIVATE)
        if (scoped.getBoolean(KEY_ACCOUNT_INITIALIZED, false)) return scoped
        val legacy = app.getSharedPreferences(baseName, Context.MODE_PRIVATE)
        val editor = scoped.edit()
        if (legacy.getString(KEY_ADOPTED_BY, null) == null && legacyOwner(app, account) == account) {
            var copied = false
            for ((key, value) in legacy.all) {
                if (key == KEY_ADOPTED_BY || key == KEY_ACCOUNT_INITIALIZED) continue
                when (value) {
                    is String -> editor.putString(key, value)
                    is Set<*> -> editor.putStringSet(key, HashSet(value.filterIsInstance<String>()))
                    is Boolean -> editor.putBoolean(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    else -> continue
                }
                copied = true
            }
            if (copied) legacy.edit().putString(KEY_ADOPTED_BY, account).commit()
        }
        editor.putBoolean(KEY_ACCOUNT_INITIALIZED, true).commit()
        return scoped
    }
}

/**
 * The account the app is currently signed in with (`null` = guest), for app-wide singletons
 * (MemorizedStore, LessonMarksStore) that are not owned by the ViewModel. Set by
 * KonkoorViewModel.onAuthChanged; listeners switch the singletons' data in place.
 */
object ActiveAccount {
    @Volatile
    var uid: String? = null
        private set

    private val listeners = CopyOnWriteArrayList<(String?) -> Unit>()

    fun set(newUid: String?) {
        val target = newUid?.takeIf { it.isNotBlank() }
        if (target == uid) return
        uid = target
        listeners.forEach { runCatching { it(target) } }
    }

    fun addListener(listener: (String?) -> Unit) {
        listeners.add(listener)
    }
}
