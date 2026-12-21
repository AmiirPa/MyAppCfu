package com.example.ui.zeroacademy

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.zeroacademy.ZeroAcademyCatalog
import com.example.data.zeroacademy.ZeroAcademyModule
import com.example.data.zeroacademy.ZeroAcademyProgressSnapshot
import com.example.data.zeroacademy.ZeroAcademyStore
import com.example.data.zeroacademy.ZeroTrack
import com.example.data.zeroacademy.ZeroTrackGroup
import com.example.data.zeroacademy.zeroAcademyStoreFor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class ZeroModuleFilter(val label: String) {
    ALL("همهٔ گام‌ها"),
    PENDING("باقی‌مانده"),
    COMPLETED("تکمیل‌شده"),
    SAVED_EXAMPLES("مثال‌های نشان‌شده")
}

@Immutable
private data class ZeroAcademyInteractionState(
    val selectedGroup: ZeroTrackGroup? = null,
    val selectedTrack: ZeroTrack = ZeroTrack.MATH,
    val scopedToTrack: Boolean = false,
    val selectedModuleId: String? = null,
    val searchQuery: String = "",
    val moduleFilter: ZeroModuleFilter = ZeroModuleFilter.ALL,
    val exampleTagFilter: String = TAG_ALL,
    val revealedStepsByExample: Map<String, Int> = emptyMap(),
    val selectedCheckAnswers: Map<String, Int> = emptyMap(),
    val submittedChecks: Set<String> = emptySet()
)

@Immutable
data class ZeroAcademyUiState(
    val selectedGroup: ZeroTrackGroup? = null,
    val selectedTrack: ZeroTrack = ZeroTrack.MATH,
    val scopedToTrack: Boolean = false,
    val selectedModuleId: String? = null,
    val searchQuery: String = "",
    val moduleFilter: ZeroModuleFilter = ZeroModuleFilter.ALL,
    val exampleTagFilter: String = TAG_ALL,
    val revealedStepsByExample: Map<String, Int> = emptyMap(),
    val selectedCheckAnswers: Map<String, Int> = emptyMap(),
    val submittedChecks: Set<String> = emptySet(),
    val progress: ZeroAcademyProgressSnapshot = ZeroAcademyProgressSnapshot()
) {
    val visibleTracks: List<ZeroTrack>
        get() = selectedGroup?.let { ZeroAcademyCatalog.tracksIn(it) } ?: ZeroAcademyCatalog.tracks

    val activeModule: ZeroAcademyModule?
        get() = ZeroAcademyCatalog.moduleById(selectedModuleId)

    val trackModules: List<ZeroAcademyModule>
        get() = ZeroAcademyCatalog.modulesFor(selectedTrack)

    val visibleModules: List<ZeroAcademyModule>
        get() {
            val cleanQuery = searchQuery.trim()
            val base = if (cleanQuery.isNotEmpty() && !scopedToTrack) ZeroAcademyCatalog.modules else trackModules
            return base.filter { mod ->
                val filterMatch = when (moduleFilter) {
                    ZeroModuleFilter.ALL -> true
                    ZeroModuleFilter.PENDING -> !progress.isModuleCompleted(mod.id)
                    ZeroModuleFilter.COMPLETED -> progress.isModuleCompleted(mod.id)
                    ZeroModuleFilter.SAVED_EXAMPLES -> mod.examples.any { progress.isExampleSaved(it.id) }
                }
                if (!filterMatch) return@filter false
                if (cleanQuery.isEmpty()) return@filter true
                mod.title.contains(cleanQuery, ignoreCase = true) ||
                    mod.oneLinePromise.contains(cleanQuery, ignoreCase = true) ||
                    mod.minusZeroStart.contains(cleanQuery, ignoreCase = true) ||
                    mod.everydayAnalogy.contains(cleanQuery, ignoreCase = true) ||
                    mod.goldenRule.contains(cleanQuery, ignoreCase = true) ||
                    mod.cheatSheet.any { (trigger, action) ->
                        trigger.contains(cleanQuery, ignoreCase = true) ||
                            action.contains(cleanQuery, ignoreCase = true)
                    } ||
                    mod.examples.any { ex ->
                        ex.prompt.contains(cleanQuery, ignoreCase = true) ||
                            ex.takeaway.contains(cleanQuery, ignoreCase = true)
                    }
            }
        }
}

internal const val TAG_ALL = "همه"

class ZeroAcademyViewModel(application: Application) : AndroidViewModel(application) {
    private val store: ZeroAcademyStore = zeroAcademyStoreFor(application)
    private val interactionState = MutableStateFlow(ZeroAcademyInteractionState())
    private var lastAppliedRouteTrack: String? = null
    private var hasAppliedInitialRoute = false

    val uiState: StateFlow<ZeroAcademyUiState> = combine(
        interactionState,
        store.snapshot
    ) { ui, progress ->
        ZeroAcademyUiState(
            selectedGroup = ui.selectedGroup,
            selectedTrack = ui.selectedTrack,
            scopedToTrack = ui.scopedToTrack,
            selectedModuleId = ui.selectedModuleId,
            searchQuery = ui.searchQuery,
            moduleFilter = ui.moduleFilter,
            exampleTagFilter = ui.exampleTagFilter,
            revealedStepsByExample = ui.revealedStepsByExample,
            selectedCheckAnswers = ui.selectedCheckAnswers,
            submittedChecks = ui.submittedChecks,
            progress = progress
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ZeroAcademyUiState(progress = store.snapshot.value)
    )

    fun applyInitialTrack(trackId: String?) {
        val normalized = trackId?.takeIf { it.isNotBlank() }
        if (hasAppliedInitialRoute && lastAppliedRouteTrack == normalized) return
        hasAppliedInitialRoute = true
        lastAppliedRouteTrack = normalized
        if (normalized == null) {
            interactionState.update { cur ->
                cur.copy(scopedToTrack = false)
            }
            return
        }
        val target = ZeroTrack.fromId(normalized)
        interactionState.update { cur ->
            val keepGroup = if (cur.selectedGroup == null || cur.selectedGroup == target.group) cur.selectedGroup else target.group
            cur.copy(
                selectedGroup = keepGroup,
                selectedTrack = target,
                scopedToTrack = true,
                selectedModuleId = null,
                searchQuery = "",
                moduleFilter = ZeroModuleFilter.ALL,
                exampleTagFilter = TAG_ALL
            )
        }
    }

    fun selectGroup(group: ZeroTrackGroup?) {
        interactionState.update { cur ->
            val nextTrack = if (group == null || cur.selectedTrack.group == group) {
                cur.selectedTrack
            } else {
                ZeroAcademyCatalog.tracksIn(group).firstOrNull() ?: cur.selectedTrack
            }
            cur.copy(
                selectedGroup = group,
                selectedTrack = nextTrack,
                selectedModuleId = null,
                exampleTagFilter = TAG_ALL
            )
        }
    }

    fun selectTrack(track: ZeroTrack) {
        interactionState.update {
            it.copy(
                selectedTrack = track,
                selectedModuleId = null,
                exampleTagFilter = TAG_ALL
            )
        }
    }

    fun openModule(moduleId: String) {
        val mod = ZeroAcademyCatalog.moduleById(moduleId) ?: return
        store.recordVisited(moduleId)
        interactionState.update { cur ->
            val nextGroup = if (cur.selectedGroup == null || cur.selectedGroup == mod.track.group) cur.selectedGroup else mod.track.group
            cur.copy(
                selectedGroup = nextGroup,
                selectedTrack = mod.track,
                selectedModuleId = mod.id,
                exampleTagFilter = TAG_ALL
            )
        }
    }

    fun closeModule() {
        interactionState.update { it.copy(selectedModuleId = null, exampleTagFilter = TAG_ALL) }
    }

    fun updateSearchQuery(query: String) {
        interactionState.update { it.copy(searchQuery = query) }
    }

    fun selectModuleFilter(filter: ZeroModuleFilter) {
        interactionState.update { it.copy(moduleFilter = filter) }
    }

    fun selectExampleTag(tag: String) {
        interactionState.update { it.copy(exampleTagFilter = tag) }
    }

    fun revealNextExampleStep(exampleId: String, totalSteps: Int) {
        interactionState.update { cur ->
            val currentCount = cur.revealedStepsByExample[exampleId] ?: 0
            val nextCount = (currentCount + 1).coerceAtMost(totalSteps)
            cur.copy(revealedStepsByExample = cur.revealedStepsByExample + (exampleId to nextCount))
        }
    }

    fun revealAllExampleSteps(exampleId: String, totalSteps: Int) {
        interactionState.update { cur ->
            cur.copy(revealedStepsByExample = cur.revealedStepsByExample + (exampleId to totalSteps))
        }
    }

    fun collapseExampleSteps(exampleId: String) {
        interactionState.update { cur ->
            cur.copy(revealedStepsByExample = cur.revealedStepsByExample - exampleId)
        }
    }

    fun toggleSaveExample(exampleId: String) {
        store.toggleSavedExample(exampleId)
    }

    fun selectCheckOption(moduleId: String, checkIndex: Int, optionIndex: Int) {
        val key = "$moduleId:$checkIndex"
        interactionState.update { cur ->
            cur.copy(
                selectedCheckAnswers = cur.selectedCheckAnswers + (key to optionIndex),
                submittedChecks = cur.submittedChecks - key
            )
        }
    }

    fun submitCheck(moduleId: String, checkIndex: Int, correctIndex: Int) {
        val key = "$moduleId:$checkIndex"
        val chosen = interactionState.value.selectedCheckAnswers[key] ?: return
        if (chosen == correctIndex) {
            store.recordCheckPassed(moduleId, checkIndex)
        }
        interactionState.update { cur ->
            cur.copy(submittedChecks = cur.submittedChecks + key)
        }
    }

    fun toggleModuleCompleted(moduleId: String) {
        val currentlyDone = store.snapshot.value.isModuleCompleted(moduleId)
        store.markModuleCompleted(moduleId, completed = !currentlyDone)
    }

    fun completeAndAdvance(moduleId: String) {
        store.markModuleCompleted(moduleId, completed = true)
        val next = ZeroAcademyCatalog.nextModuleAfter(moduleId)
        if (next != null) {
            store.recordVisited(next.id)
            interactionState.update { cur ->
                val nextGroup = if (cur.selectedGroup == null || cur.selectedGroup == next.track.group) cur.selectedGroup else next.track.group
                cur.copy(
                    selectedGroup = nextGroup,
                    selectedTrack = next.track,
                    selectedModuleId = next.id,
                    exampleTagFilter = TAG_ALL
                )
            }
        } else {
            interactionState.update {
                it.copy(selectedModuleId = null, exampleTagFilter = TAG_ALL)
            }
        }
    }
}
