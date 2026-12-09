package ir.konkur.planner.bridge

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.abs

/**
 * v58.1: what the host sync ADDED to the planner for one textbook lesson («bookId:n»), so unticking «تمام شد» on that
 * lesson in the host takes back exactly that and nothing else.
 *
 * - [Entry.items]: progress rows the sync changed (first reading raised to done, or credited by a block it closed), each
 *   with its value before the sync and the value the sync left.
 * - [Entry.blocks]: pending planner sessions the sync closed («host_sync» log), with the log time it wrote.
 *
 * Undo rules ([restoreTo], [mayReopen]): a progress row goes back to its «before» value only while it still holds the
 * value the sync left (the student logged nothing on it since); a session goes back to «not done» only while it still
 * carries the sync's own log. Anything the student did in the planner after the sync stays. Pure; unit-tested
 * (app test HostUndoTest).
 */
object HostUndo {
    @Serializable
    data class Snap(val beforeDone: Double, val beforeDay: Long?, val afterDone: Double, val afterDay: Long?)

    @Serializable
    data class BlockMark(val id: Long, val loggedAt: Long?)

    @Serializable
    data class Entry(val account: String, val items: Map<String, Snap> = emptyMap(), val blocks: List<BlockMark> = emptyList())

    @Serializable
    data class Ledger(val entries: Map<String, Entry> = emptyMap())

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun decode(s: String?): Ledger = if (s.isNullOrBlank()) Ledger() else runCatching { json.decodeFromString(Ledger.serializer(), s) }.getOrDefault(Ledger())
    fun encode(l: Ledger): String = json.encodeToString(Ledger.serializer(), l)

    private const val EPS = 0.0005

    /**
     * lessons whose sync must be taken back: recorded for [account] and no longer in the host's completed set. Entries of
     * another account (the student signed in with another account) are left alone.
     */
    fun toUndo(ledger: Ledger, account: String, completedKeys: Set<String>): Set<String> =
        ledger.entries.filter { (k, e) -> e.account == account && k !in completedKeys }.keys

    /**
     * the value an item goes back to: [Snap.beforeDone]/[Snap.beforeDay] when the item still holds what the sync left
     * ([currentDone]/[currentDay]); null = leave it (the student changed it since, so nothing of theirs is lost)
     */
    fun restoreTo(snap: Snap, currentDone: Double?, currentDay: Long?): Pair<Double, Long?>? {
        val cur = currentDone ?: 0.0
        if (abs(cur - snap.afterDone) > EPS) return null
        if (currentDay != snap.afterDay) return null
        if (abs(snap.beforeDone - snap.afterDone) <= EPS && snap.beforeDay == snap.afterDay) return null
        return snap.beforeDone to snap.beforeDay
    }

    /** a session may go back to «not done» only while it still carries the sync's own log */
    fun mayReopen(mark: BlockMark, logMode: String?, loggedAt: Long?, syncMode: String): Boolean =
        logMode == syncMode && loggedAt == mark.loggedAt

    /**
     * merges what one sync run did into the ledger: per lesson key, the earliest «before» of an item is kept (a second run
     * never forgets the first value), the «after» is the newest; block marks are added once.
     */
    fun record(ledger: Ledger, account: String, key: String, items: Map<String, Snap>, blocks: List<BlockMark>): Ledger {
        if (items.isEmpty() && blocks.isEmpty()) return ledger
        val old = ledger.entries[key]?.takeIf { it.account == account }
        val mergedItems = LinkedHashMap(old?.items.orEmpty())
        for ((id, s) in items) {
            val prev = mergedItems[id]
            mergedItems[id] = if (prev == null) s else prev.copy(afterDone = s.afterDone, afterDay = s.afterDay)
        }
        val mergedBlocks = (old?.blocks.orEmpty().filter { b -> blocks.none { it.id == b.id } } + blocks)
        return ledger.copy(entries = ledger.entries + (key to Entry(account, mergedItems, mergedBlocks)))
    }

    fun drop(ledger: Ledger, keys: Set<String>): Ledger = if (keys.isEmpty()) ledger else ledger.copy(entries = ledger.entries - keys)
}
