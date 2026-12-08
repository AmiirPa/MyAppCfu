package ir.konkur.planner.v8

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import ir.konkur.planner.data.AppDatabase
import ir.konkur.planner.data.BlockEntity
import ir.konkur.planner.data.swapBlocks
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** v8b regression (audit data loss, Repository.kt:222): a replan killed between delete and insert keeps the old plan */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, shadows = [ir.konkur.planner.shots.FixVirtualDeviceManager::class])
class SwapBlocksTest {
    private fun blk(day: Long, s: Int) = BlockEntity(epochDay = day, start = s, end = s + 30, subjectId = "math", title = "t", portionsJson = "[]", breakAfter = 0, phaseId = "p", pass = 1)

    @Test fun crashInTheMiddleKeepsOldBlocks() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java).allowMainThreadQueries().build()
        db.blocks().insertAll(listOf(blk(1, 480), blk(1, 600), blk(2, 480)))
        val old = db.blocks().all()
        assertEquals(3, old.size)
        runCatching { db.swapBlocks(old.map { it.id }, listOf(blk(3, 480))) { error("process killed") } }
        assertEquals("old plan kept after a failed swap", 3, db.blocks().all().size)
        db.swapBlocks(old.map { it.id }, listOf(blk(3, 480), blk(3, 600)))
        assertEquals(listOf(3L, 3L), db.blocks().all().map { it.epochDay })
        db.close()
    }
}
