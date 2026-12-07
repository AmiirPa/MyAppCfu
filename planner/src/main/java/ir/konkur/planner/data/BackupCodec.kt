package ir.konkur.planner.data

import android.content.SharedPreferences

/**
 * v7: pure mapping between Room rows and backup rows (unit-tested: export → wipe → import gives the same rows,
 * block ids included, so events / logs keep pointing at their blocks).
 */
object BackupCodec {
    fun row(it: BlockEntity) = Repository.BlockRow(it.epochDay, it.start, it.end, it.subjectId, it.title, it.portionsJson, it.breakAfter, it.phaseId, it.pass,
        it.status, it.donePct, it.testsCorrect, it.testsTotal, it.note, it.notify, it.actualStart, it.actualEnd, it.readStatus,
        it.pagesRead, it.testStatus, it.testsWrong, it.testsBlank, it.loggedAt, it.logMode, it.creditJson, it.planNote, it.compensation,
        it.manual, it.shortTitle, it.shortDetail, id = it.id, split = it.splitJson, breakTip = it.breakTip, optional = it.optional)

    fun entity(it: Repository.BlockRow) = BlockEntity(it.id ?: 0, it.day, it.start, it.end, it.subjectId, it.title, it.portions, it.breakAfter, it.phaseId, it.pass, it.status,
        it.donePct, it.testsCorrect, it.testsTotal, it.note, it.notify, it.actualStart, it.actualEnd,
        it.readStatus ?: when (it.status) { BlockStatus.DONE -> ReadStatus.FULL; BlockStatus.PARTIAL -> ReadStatus.PARTIAL; BlockStatus.MISSED -> ReadStatus.NONE; else -> null },
        it.pagesRead, it.testStatus, it.testsWrong, it.testsBlank, it.loggedAt, it.logMode, it.creditJson, it.planNote, it.compensation,
        it.manual, it.shortTitle, it.shortDetail, it.split, it.breakTip, it.optional)

    /** typed SharedPreferences values as text: "s:…", "i:…", "l:…", "b:…", "f:…", "set:a\u001fb" */
    fun prefValue(v: Any): String = when (v) {
        is String -> "s:$v"; is Int -> "i:$v"; is Long -> "l:$v"; is Boolean -> "b:$v"; is Float -> "f:$v"
        is Set<*> -> "set:" + v.joinToString("\u001f")
        else -> "s:$v"
    }

    fun restorePrefs(sp: SharedPreferences, m: Map<String, String>) {
        val e = sp.edit().clear()
        for ((k, v) in m) {
            val t = v.substringBefore(':'); val x = v.substringAfter(':')
            when (t) {
                "i" -> x.toIntOrNull()?.let { e.putInt(k, it) }; "l" -> x.toLongOrNull()?.let { e.putLong(k, it) }
                "b" -> e.putBoolean(k, x == "true"); "f" -> x.toFloatOrNull()?.let { e.putFloat(k, it) }
                "set" -> e.putStringSet(k, if (x.isEmpty()) emptySet() else x.split("\u001f").toSet())
                else -> e.putString(k, x)
            }
        }
        e.apply()
    }

    /**
     * v9 (audit «restore: events.blockId points to old block ids»): old id → new id from the rows in insert order; an
     * event whose block is not in the backup (or a v1 file without ids) gets blockId = null instead of pointing at a
     * different block.
     */
    fun idMap(oldIds: List<Long?>, newIds: List<Long>): Map<Long, Long> = oldIds.zip(newIds).mapNotNull { (o, n) -> o?.let { it to n } }.toMap()
    fun remap(blockId: Long?, map: Map<Long, Long>): Long? = blockId?.let { map[it] }

    /** v9 (audit «backup missing plan_meta.json, plan_v5.json, custom font»): files as base64 by name */
    fun packFiles(files: Map<String, ByteArray>): Map<String, String> = files.mapValues { java.util.Base64.getEncoder().encodeToString(it.value) }
    fun unpackFiles(m: Map<String, String>): Map<String, ByteArray> = m.mapNotNull { (k, v) -> runCatching { k to java.util.Base64.getDecoder().decode(v) }.getOrNull() }.toMap()
    /** only plain file names (no path tricks) are written back */
    fun safeName(n: String): Boolean = n.isNotBlank() && !n.contains('/') && !n.contains('\\') && n != "." && n != ".." && n.length < 120
}
