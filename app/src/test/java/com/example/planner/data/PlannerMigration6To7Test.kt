package com.example.planner.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import ir.konkur.planner.data.AppDatabase
import ir.konkur.planner.data.TopicResultEntity
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * v58.1: the planner database 6 → 7 migration keeps every old row. A version-6 file is built from the committed Room schema
 * (planner/schemas/…/6.json), one row is written into each of its 17 tables, then the real [AppDatabase] opens it with
 * [AppDatabase.ALL_MIGRATIONS]. Room checks the migrated tables against the version-7 entities on open (a wrong
 * topic_results table fails here), and every old row must come back unchanged.
 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class PlannerMigration6To7Test {
    private val ctx: Context = ApplicationProvider.getApplicationContext()
    private val name = "kp_migration_6_7_test.db"

    private fun schema6(): JSONObject {
        val rel = "planner/schemas/ir.konkur.planner.data.AppDatabase/6.json"
        val f = listOf(File("../$rel"), File(rel)).first { it.exists() }
        return JSONObject(f.readText()).getJSONObject("database")
    }

    @After fun cleanUp() { ctx.deleteDatabase(name) }

    @Test fun migration6To7KeepsEveryOldRow() {
        ctx.deleteDatabase(name)
        val db6 = schema6()
        assertEquals(6, db6.getInt("version"))
        val entities = db6.getJSONArray("entities")
        val written = mutableMapOf<String, Map<String, String?>>()

        val old = SQLiteDatabase.openOrCreateDatabase(ctx.getDatabasePath(name).apply { parentFile?.mkdirs() }, null)
        for (i in 0 until entities.length()) {
            val e = entities.getJSONObject(i)
            val table = e.getString("tableName")
            old.execSQL(e.getString("createSql").replace("\${TABLE_NAME}", table))
            e.optJSONArray("indices")?.let { ix -> for (j in 0 until ix.length()) old.execSQL(ix.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table)) }
            val fields = e.getJSONArray("fields")
            val row = linkedMapOf<String, String?>()
            for (j in 0 until fields.length()) {
                val f = fields.getJSONObject(j)
                val col = f.getString("columnName")
                row[col] = when (f.getString("affinity")) {
                    "INTEGER" -> (7 + j).toString()
                    "REAL" -> "${j}.5"
                    else -> "old-$table-$col"
                }
            }
            val cols = row.keys.joinToString(",") { "`$it`" }
            old.execSQL("INSERT INTO `$table` ($cols) VALUES (${row.keys.joinToString(",") { "?" }})", row.values.toTypedArray())
            written[table] = row
        }
        val setup = db6.getJSONArray("setupQueries")
        for (i in 0 until setup.length()) old.execSQL(setup.getString(i))
        old.version = 6
        old.close()

        val db = Room.databaseBuilder(ctx, AppDatabase::class.java, name)
            .addMigrations(*AppDatabase.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()
        try {
            val sql = db.openHelper.writableDatabase // runs 6 → 7 and Room's schema check
            assertEquals(7, sql.version)
            assertEquals(17, written.size)
            for ((table, row) in written) {
                sql.query("SELECT * FROM `$table`").use { c ->
                    assertEquals("rows in $table", 1, c.count)
                    c.moveToFirst()
                    for ((col, v) in row) {
                        val idx = c.getColumnIndexOrThrow(col)
                        val got = if (c.isNull(idx)) null else c.getString(idx)
                        if (v != null && v.contains('.') && !v.startsWith("old-")) assertEquals("$table.$col", v.toDouble(), got!!.toDouble(), 1e-9)
                        else assertEquals("$table.$col", v, got)
                    }
                }
            }
            // the new table exists, starts empty and works
            runBlocking {
                assertTrue(db.topicResults().all().isEmpty())
                db.topicResults().insertAll(listOf(TopicResultEntity(0, 7, 100, "k", "book:1", "درس ۱", 3, 1, 1, 5)))
                assertEquals(1, db.topicResults().forBlock(7).size)
            }
        } finally { db.close() }
    }
}
