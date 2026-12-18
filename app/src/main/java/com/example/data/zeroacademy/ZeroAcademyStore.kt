package com.example.data.zeroacademy

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import com.example.data.local.AccountScopedPrefs
import com.example.data.local.ActiveAccount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Immutable
data class ZeroAcademyProgressSnapshot(
    val completedModuleIds: Set<String> = emptySet(),
    val passedCheckKeys: Set<String> = emptySet(),
    val savedExampleIds: Set<String> = emptySet(),
    val visitedModuleIds: Set<String> = emptySet(),
    val lastModuleId: String? = null
) {
    fun isModuleCompleted(moduleId: String): Boolean = moduleId in completedModuleIds

    fun isCheckPassed(moduleId: String, checkIndex: Int): Boolean =
        "$moduleId:$checkIndex" in passedCheckKeys

    fun isExampleSaved(exampleId: String): Boolean = exampleId in savedExampleIds

    fun trackCompletedCount(track: ZeroTrack): Int =
        ZeroAcademyCatalog.modulesFor(track).count { it.id in completedModuleIds }

    fun trackTotalCount(track: ZeroTrack): Int =
        ZeroAcademyCatalog.modulesFor(track).size

    fun trackFraction(track: ZeroTrack): Float {
        val total = trackTotalCount(track)
        return if (total == 0) 0f else trackCompletedCount(track).toFloat() / total.toFloat()
    }

    val totalModulesCount: Int
        get() = ZeroAcademyCatalog.modules.size

    val totalCompletedCount: Int
        get() = ZeroAcademyCatalog.modules.count { it.id in completedModuleIds }

    val overallFraction: Float
        get() {
            val total = totalModulesCount
            return if (total == 0) 0f else totalCompletedCount.toFloat() / total.toFloat()
        }
}

class ZeroAcademyStore(
    context: Context,
    accountId: String? = ActiveAccount.uid
) {
    private val appContext = context.applicationContext

    @Volatile
    var accountId: String? = accountId?.takeIf { it.isNotBlank() }
        private set

    private var prefs: SharedPreferences = AccountScopedPrefs.open(appContext, PREFS_NAME, this.accountId)

    private val _snapshot = MutableStateFlow(readFromPrefs())
    val snapshot: StateFlow<ZeroAcademyProgressSnapshot> = _snapshot.asStateFlow()

    @Synchronized
    fun switchAccount(newAccountId: String?) {
        val target = newAccountId?.takeIf { it.isNotBlank() }
        if (target == accountId) return
        accountId = target
        prefs = AccountScopedPrefs.open(appContext, PREFS_NAME, target)
        _snapshot.value = readFromPrefs()
    }

    @Synchronized
    fun recordVisited(moduleId: String) {
        val cur = _snapshot.value
        val nextVisited = cur.visitedModuleIds + moduleId
        prefs.edit()
            .putStringSet(KEY_VISITED_MODULES, HashSet(nextVisited))
            .putString(KEY_LAST_MODULE_ID, moduleId)
            .apply()
        _snapshot.value = cur.copy(
            visitedModuleIds = nextVisited,
            lastModuleId = moduleId
        )
    }

    @Synchronized
    fun markModuleCompleted(moduleId: String, completed: Boolean = true) {
        val cur = _snapshot.value
        val nextCompleted = if (completed) cur.completedModuleIds + moduleId else cur.completedModuleIds - moduleId
        val nextVisited = cur.visitedModuleIds + moduleId
        prefs.edit()
            .putStringSet(KEY_COMPLETED_MODULES, HashSet(nextCompleted))
            .putStringSet(KEY_VISITED_MODULES, HashSet(nextVisited))
            .putString(KEY_LAST_MODULE_ID, moduleId)
            .apply()
        _snapshot.value = cur.copy(
            completedModuleIds = nextCompleted,
            visitedModuleIds = nextVisited,
            lastModuleId = moduleId
        )
    }

    @Synchronized
    fun recordCheckPassed(moduleId: String, checkIndex: Int) {
        val checkKey = "$moduleId:$checkIndex"
        val cur = _snapshot.value
        if (checkKey in cur.passedCheckKeys) return
        val nextPassed = cur.passedCheckKeys + checkKey
        prefs.edit()
            .putStringSet(KEY_PASSED_CHECKS, HashSet(nextPassed))
            .apply()
        _snapshot.value = cur.copy(passedCheckKeys = nextPassed)
    }

    @Synchronized
    fun toggleSavedExample(exampleId: String): Boolean {
        val cur = _snapshot.value
        val nowSaved = exampleId !in cur.savedExampleIds
        val nextSaved = if (nowSaved) cur.savedExampleIds + exampleId else cur.savedExampleIds - exampleId
        prefs.edit()
            .putStringSet(KEY_SAVED_EXAMPLES, HashSet(nextSaved))
            .apply()
        _snapshot.value = cur.copy(savedExampleIds = nextSaved)
        return nowSaved
    }

    private fun readFromPrefs(): ZeroAcademyProgressSnapshot = ZeroAcademyProgressSnapshot(
        completedModuleIds = prefs.getStringSet(KEY_COMPLETED_MODULES, emptySet())?.toSet().orEmpty(),
        passedCheckKeys = prefs.getStringSet(KEY_PASSED_CHECKS, emptySet())?.toSet().orEmpty(),
        savedExampleIds = prefs.getStringSet(KEY_SAVED_EXAMPLES, emptySet())?.toSet().orEmpty(),
        visitedModuleIds = prefs.getStringSet(KEY_VISITED_MODULES, emptySet())?.toSet().orEmpty(),
        lastModuleId = prefs.getString(KEY_LAST_MODULE_ID, null)?.takeIf { it.isNotBlank() }
    )

    companion object {
        const val PREFS_NAME = "zero_academy_progress_v1"
        private const val KEY_COMPLETED_MODULES = "completed_modules"
        private const val KEY_PASSED_CHECKS = "passed_checks"
        private const val KEY_SAVED_EXAMPLES = "saved_examples"
        private const val KEY_VISITED_MODULES = "visited_modules"
        private const val KEY_LAST_MODULE_ID = "last_module_id"
    }
}

@Volatile
private var zeroAcademyStoreInstance: ZeroAcademyStore? = null

fun zeroAcademyStoreFor(context: Context): ZeroAcademyStore =
    zeroAcademyStoreInstance ?: synchronized(ZeroAcademyStore::class.java) {
        zeroAcademyStoreInstance ?: ZeroAcademyStore(context.applicationContext).also { store ->
            zeroAcademyStoreInstance = store
            ActiveAccount.addListener { store.switchAccount(it) }
            store.switchAccount(ActiveAccount.uid)
        }
    }
