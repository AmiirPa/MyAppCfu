package ir.konkur.planner.data

import kotlinx.serialization.Serializable

/**
 * v14: the DB-6 tables (report cards, wrong answers, doubts, flash cards + their review log, voice notes, timed sets) inside the
 * existing backup / export file ([Repository.Backup.v14]). Plain rows, ids kept (rows → report, review → card, wrong → report),
 * so a restore rebuilds the same links. Photos and voice files travel in [Repository.Backup.files] as «v14:<dir>/<name>» and
 * their paths are rewritten to the restoring phone's files dir ([relocate]). An older backup has no «v14» block → empty tables.
 * Pure (V14BackupTest).
 */
@Serializable
data class V14Backup(
    val reports: List<Report> = emptyList(),
    val reportRows: List<ReportRow> = emptyList(),
    val wrongs: List<Wrong> = emptyList(),
    val doubts: List<Doubt> = emptyList(),
    val cards: List<Card> = emptyList(),
    val reviews: List<Review> = emptyList(),
    val voice: List<Voice> = emptyList(),
    val sets: List<AnswerSet> = emptyList()
) {
    @Serializable data class Report(val id: Long, val epochDay: Long, val title: String, val kind: String, val createdAt: Long, val note: String? = null)
    @Serializable data class ReportRow(val id: Long, val reportId: Long, val subject: String, val correct: Int, val wrong: Int, val blank: Int)
    @Serializable data class Wrong(val id: Long, val createdAt: Long, val subject: String, val lesson: String? = null, val text: String? = null, val photoPath: String? = null,
                                   val reason: String, val baseDay: Long, val stage: Int = 0, val nextDue: Long? = null, val mastered: Boolean = false,
                                   val lastReviewDay: Long? = null, val reportId: Long? = null)
    @Serializable data class Doubt(val id: Long, val createdAt: Long, val text: String? = null, val photoPath: String? = null, val subject: String? = null,
                                   val lessonId: String? = null, val lessonTitle: String? = null, val blockId: Long? = null, val resolved: Boolean = false,
                                   val resolvedAt: Long? = null, val answer: String? = null)
    @Serializable data class Card(val id: Long, val subject: String, val front: String, val back: String, val createdAt: Long, val state: Int = 1, val step: Int? = 0,
                                  val stability: Double? = null, val difficulty: Double? = null, val due: Long, val lastReview: Long? = null, val reps: Int = 0, val lapses: Int = 0)
    @Serializable data class Review(val id: Long, val cardId: Long, val time: Long, val rating: Int, val stateBefore: Int)
    @Serializable data class Voice(val id: Long, val createdAt: Long, val path: String, val durationMs: Long, val subject: String? = null, val title: String? = null, val blockId: Long? = null)
    @Serializable data class AnswerSet(val id: Long, val createdAt: Long, val subject: String, val count: Int, val secPerQ: Int, val answers: String, val keyText: String? = null,
                                       val timesText: String? = null, val usedSec: Int, val reportId: Long? = null)

    val isEmpty: Boolean get() = reports.isEmpty() && reportRows.isEmpty() && wrongs.isEmpty() && doubts.isEmpty() && cards.isEmpty() && reviews.isEmpty() && voice.isEmpty() && sets.isEmpty()

    companion object {
        /** private dirs of the v14 media under filesDir */
        val MEDIA_DIRS = listOf("v14photos", "v14voice")
        /** per-file and total size caps of the media packed into a backup (the JSON stays loadable on a phone) */
        const val MAX_FILE = 6_000_000L
        const val MAX_TOTAL = 30_000_000L
        /** a plain file name (same rule as BackupCodec.safeName) */
        fun safe(n: String): Boolean = n.isNotBlank() && !n.contains('/') && !n.contains('\\') && n != "." && n != ".." && n.length < 120

        /** «v14:<dir>/<name>» key of a media file under [filesDir], or null when the path is not one of ours */
        fun mediaKey(path: String?, filesDir: String): String? {
            if (path.isNullOrBlank()) return null
            val f = java.io.File(path); val dir = f.parentFile?.name ?: return null
            if (dir !in MEDIA_DIRS || f.parentFile?.parentFile?.absolutePath != java.io.File(filesDir).absolutePath) return null
            return if (safe(f.name)) "v14:$dir/${f.name}" else null
        }

        /** the restoring phone's path of a backed-up media path (same dir + name under its own [filesDir]); null stays null */
        fun relocate(path: String?, filesDir: String): String? {
            if (path.isNullOrBlank()) return path
            val f = java.io.File(path); val dir = f.parentFile?.name ?: return path
            return if (dir in MEDIA_DIRS && safe(f.name)) java.io.File(java.io.File(filesDir, dir), f.name).absolutePath else path
        }

        /** a «v14:<dir>/<name>» file key → (dir, name) when safe */
        fun parseKey(k: String): Pair<String, String>? {
            if (!k.startsWith("v14:")) return null
            val rest = k.removePrefix("v14:"); val dir = rest.substringBefore('/'); val name = rest.substringAfter('/', "")
            return if (dir in MEDIA_DIRS && safe(name)) dir to name else null
        }
    }
}
