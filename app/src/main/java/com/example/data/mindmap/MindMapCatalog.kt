package com.example.data.mindmap

object MindMapCatalog {
    val maps: List<SubjectMindMap> = MindMapFamousCodingsExpansion.enrichAll(
        buildList {
            addAll(MindMapProverbsMap.enrichCore(MindMapCoreData.maps))
            addAll(MindMapProverbsMap.enrichCore(MindMapHumanitiesData.maps))
            addAll(MindMapProverbsMap.enrichCore(MindMapGeneralData.maps))
            addAll(MindMapFoundationsData.maps)
            addAll(MindMapElectivesData.maps)
        }
    )

    val totalBranchesCount: Int by lazy(LazyThreadSafetyMode.PUBLICATION) {
        maps.sumOf { it.branches.size }
    }

    val totalLeavesCount: Int by lazy(LazyThreadSafetyMode.PUBLICATION) {
        maps.sumOf { map -> map.branches.sumOf { it.leaves.size } }
    }

    val totalMemoryCodesCount: Int by lazy(LazyThreadSafetyMode.PUBLICATION) {
        maps.sumOf { it.memoryCodes.size }
    }

    val totalProverbsCount: Int by lazy(LazyThreadSafetyMode.PUBLICATION) {
        maps.sumOf { map -> map.memoryCodes.count { it.proverbOrRhyme.isNotBlank() } }
    }

    private val mapsById: Map<String, SubjectMindMap> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        maps.associateBy { it.id }
    }

    fun mapById(id: String): SubjectMindMap? = mapsById[id]

    fun nextMapAfter(id: String): SubjectMindMap? {
        val idx = maps.indexOfFirst { it.id == id }
        return if (idx >= 0 && idx < maps.lastIndex) maps[idx + 1] else null
    }

    fun mapsByGroup(group: MindMapGroup): List<SubjectMindMap> =
        maps.filter { it.group == group }

    fun search(query: String): List<SubjectMindMap> {
        val q = query.trim()
        if (q.isEmpty()) return maps
        return maps.filter { map ->
            map.title.contains(q, ignoreCase = true) ||
                map.shortTitle.contains(q, ignoreCase = true) ||
                map.booksCovered.contains(q, ignoreCase = true) ||
                map.branches.any { br ->
                    br.title.contains(q, ignoreCase = true) ||
                        br.keySummary.contains(q, ignoreCase = true) ||
                        br.bookTag.contains(q, ignoreCase = true) ||
                        br.leaves.any { it.contains(q, ignoreCase = true) }
                } ||
                map.memoryCodes.any { mc ->
                    mc.topicTitle.contains(q, ignoreCase = true) ||
                        mc.codeWord.contains(q, ignoreCase = true) ||
                        mc.storyHook.contains(q, ignoreCase = true) ||
                        mc.proverbOrRhyme.contains(q, ignoreCase = true) ||
                        mc.bookTag.contains(q, ignoreCase = true) ||
                        mc.decodedPairs.any { (k, v) -> k.contains(q, ignoreCase = true) || v.contains(q, ignoreCase = true) }
                }
        }
    }
}

private fun MindMapProverbsMap.enrichCore(raw: List<SubjectMindMap>): List<SubjectMindMap> =
    MindMapExtraBooksData.enrich(raw)
