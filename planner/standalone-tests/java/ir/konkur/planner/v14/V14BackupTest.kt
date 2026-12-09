package ir.konkur.planner.v14

import ir.konkur.planner.data.V14Backup
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

/** v14: the db-6 tables in the backup file — round trip with the backup's own Json settings, old files, media paths */
class V14BackupTest {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; coerceInputValues = true }
    @Serializable private data class File6(val version: Int = 6, val v14: V14Backup? = null)

    private val sample = V14Backup(
        reports = listOf(V14Backup.Report(3, 20500, "آزمون جامع ۱", "mock", 1L)),
        reportRows = listOf(V14Backup.ReportRow(9, 3, "arabic", 12, 5, 8)),
        wrongs = listOf(V14Backup.Wrong(4, 2L, "math", "ریاضی ۱۰ — فصل ۲", "سؤال ۱۲", "/data/user/0/ir.konkur.planner/files/v14photos/w4.jpg", "concept", 20501, 2, 20508, false, 20504, 3)),
        doubts = listOf(V14Backup.Doubt(5, 3L, "چرا؟", null, "literature", blockId = 77)),
        cards = listOf(V14Backup.Card(6, "arabic", "ضَرَبَ", "زد", 4L, 2, null, 3.1, 5.2, 20520, 20510, 3, 1)),
        reviews = listOf(V14Backup.Review(8, 6, 5L, 3, 1)),
        voice = listOf(V14Backup.Voice(7, 6L, "/data/user/0/ir.konkur.planner/files/v14voice/v7.m4a", 61000, "history", "خلاصه", 78)),
        sets = listOf(V14Backup.AnswerSet(2, 7L, "arabic", 10, 60, "1,0,3,2,4,1,1,0,2,3", "1,2,3,2,4,1,1,4,2,3", null, 540, 3)))

    @Test fun roundTripKeepsEveryRowAndLink() {
        val back = json.decodeFromString(File6.serializer(), json.encodeToString(File6.serializer(), File6(v14 = sample))).v14!!
        assertEquals(sample, back)
        assertEquals(back.reports.single().id, back.reportRows.single().reportId)
        assertEquals(back.cards.single().id, back.reviews.single().cardId)
        assertFalse(back.isEmpty)
    }

    @Test fun olderBackupHasNoV14Block() {
        val old = """{"version":5,"createdAt":1,"profile":"{}","settings":"{}","app":"{}","blocks":[],"progress":[],"overrides":[]}"""
        assertNull(json.decodeFromString(File6.serializer(), old).v14)
    }

    @Test fun mediaPathsMoveToTheRestoringPhone() {
        val fd = "/data/user/0/ir.konkur.planner/files"
        assertEquals("v14:v14photos/w4.jpg", V14Backup.mediaKey("$fd/v14photos/w4.jpg", fd))
        assertNull("not our dir", V14Backup.mediaKey("$fd/other/w4.jpg", fd))
        assertNull("another app's files", V14Backup.mediaKey("/sdcard/v14photos/w4.jpg", fd))
        assertEquals("/data/user/10/ir.konkur.planner/files/v14voice/v7.m4a", V14Backup.relocate("$fd/v14voice/v7.m4a", "/data/user/10/ir.konkur.planner/files"))
        assertNull(V14Backup.relocate(null, fd))
        assertEquals("v14photos" to "w4.jpg", V14Backup.parseKey("v14:v14photos/w4.jpg"))
        assertNull("path traversal", V14Backup.parseKey("v14:v14photos/.."))
        assertNull(V14Backup.parseKey("v14:../x"))
    }
}
