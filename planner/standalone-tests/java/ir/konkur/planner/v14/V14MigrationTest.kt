package ir.konkur.planner.v14

import ir.konkur.planner.data.V14Schema
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.sql.Connection
import java.sql.DriverManager

/**
 * v14 Room migration 5 → 6 on a REAL SQLite file (sqlite-jdbc, no Robolectric needed):
 *  1. build the v5 database exactly from Room's exported schemas/…/5.json (createSql + indices, identity hash row),
 *  2. fill every v5 table with rows,
 *  3. run [V14Schema.MIGRATION_5_6] (the same statements AppDatabase.MIGRATION_5_6 executes),
 *  4. every v5 row is still there unchanged, and every table (old and new) has exactly the columns (name, type, not-null,
 *     default, primary key) and indices of a fresh database built from Room's exported 6.json — the check Room's
 *     TableInfo validation does on the phone.
 */
class V14MigrationTest {
    private fun schemaDir(): File = listOf(File("schemas"), File("app/schemas"), File("/workspace/work/kp4/app/app/schemas")).first { it.isDirectory }
        .let { d -> d.listFiles()!!.first { it.isDirectory } }

    private data class Ent(val table: String, val create: String, val indices: List<String>)
    private fun entities(v: Int): List<Ent> {
        val j = kotlinx.serialization.json.Json.parseToJsonElement(File(schemaDir(), "$v.json").readText()).jsonObjectX()
        val db = j["database"]!!.jsonObjectX()
        return (db["entities"] as kotlinx.serialization.json.JsonArray).map { e ->
            val o = e.jsonObjectX(); val t = o.s("tableName")
            Ent(t, o.s("createSql").replace("\${TABLE_NAME}", t),
                (o["indices"] as? kotlinx.serialization.json.JsonArray)?.map { it.jsonObjectX().s("createSql").replace("\${TABLE_NAME}", t) } ?: emptyList())
        }
    }
    private fun kotlinx.serialization.json.JsonElement.jsonObjectX() = this as kotlinx.serialization.json.JsonObject
    private fun kotlinx.serialization.json.JsonObject.s(k: String) = (this[k] as kotlinx.serialization.json.JsonPrimitive).content

    private fun open(f: File): Connection { Class.forName("org.sqlite.JDBC"); return DriverManager.getConnection("jdbc:sqlite:" + f.absolutePath) }
    private fun Connection.exec(sql: String) = createStatement().use { it.execute(sql) }
    private fun Connection.rows(sql: String): List<List<Any?>> = createStatement().use { st -> st.executeQuery(sql).use { rs ->
        val n = rs.metaData.columnCount; val out = ArrayList<List<Any?>>(); while (rs.next()) out += (1..n).map { rs.getObject(it) }; out } }
    private fun Connection.tableInfo(t: String) = rows("PRAGMA table_info(`$t`)").map { listOf(it[1], it[2].toString().uppercase(), it[3], it[4]?.toString(), it[5]) }.sortedBy { it[0].toString() }
    private fun Connection.indexInfo(t: String) = rows("PRAGMA index_list(`$t`)").filter { !(it[1] as String).startsWith("sqlite_") }
        .map { r -> (r[1] as String) to rows("PRAGMA index_info(`${r[1]}`)").map { it[2] } }.sortedBy { it.first }

    @Test fun migrate5to6KeepsEveryRowAndMatchesRoomSchema6() {
        val v5 = entities(5); val v6 = entities(6)
        assertEquals("8 new tables in 6.json", V14Schema.NEW_TABLES.toSet(), v6.map { it.table }.toSet() - v5.map { it.table }.toSet())
        val dir = kotlin.io.path.createTempDirectory("v14mig").toFile()
        val f = File(dir, "old.db"); val fresh = File(dir, "fresh.db")
        open(f).use { c ->
            v5.forEach { e -> c.exec(e.create); e.indices.forEach { c.exec(it) } }
            c.exec("PRAGMA user_version = 5")
            // v5 data: blocks, progress, overrides, logs, usage, events, day logs, auto changes
            c.exec("INSERT INTO blocks (epochDay,start,`end`,subjectId,title,portionsJson,breakAfter,phaseId,pass,status,donePct,notify,compensation,manual,optional,testsCorrect,note) VALUES (20000,480,540,'arabic12','عربی ۱۲','[]',10,'p1',1,'DONE',100,1,0,0,0,12,'یادداشت')")
            c.exec("INSERT INTO blocks (epochDay,start,`end`,subjectId,title,portionsJson,breakAfter,phaseId,pass,status,donePct,notify,compensation,manual,optional) VALUES (20001,600,660,'math12','ریاضی','[]',10,'p1',1,'PENDING',0,1,0,0,1)")
            c.exec("INSERT INTO progress VALUES ('u1', 0.5, NULL)")
            c.exec("INSERT INTO overrides (epochDay,deltaMinutes,cancelled,totalMinutes) VALUES (20000, 30, 0, 300)")
            c.exec("INSERT INTO blocked_notifications (time,pkg,appName,title,text,seen) VALUES (1,'a','b',NULL,NULL,1)")
            c.exec("INSERT INTO blocked_calls (time,number) VALUES (2,'x')")
            c.exec("INSERT INTO usage_days VALUES (20000, 100, 50, 7, 3)")
            c.exec("INSERT INTO events (time,epochDay,blockId,type,value,source,extra) VALUES (5,20000,1,'energy',2,'app',NULL)")
            c.exec("INSERT INTO day_logs (epochDay,mood,energy,updatedAt) VALUES (20000, 4, 2, 9)")
            c.exec("INSERT INTO auto_changes (time,epochDay,`key`,line,shown,undone) VALUES (6,20000,'k','خط',0,0)")
        }
        val before = open(f).use { c -> v5.associate { e -> e.table to c.rows("SELECT * FROM `${e.table}` ORDER BY 1") } }
        assertTrue(before.values.all { it.isNotEmpty() })
        open(f).use { c -> c.autoCommit = false; V14Schema.MIGRATION_5_6.forEach { c.exec(it) }; c.exec("PRAGMA user_version = 6"); c.commit() }
        open(fresh).use { c -> v6.forEach { e -> c.exec(e.create); e.indices.forEach { c.exec(it) } } }
        open(f).use { m -> open(fresh).use { fr ->
            v5.forEach { e -> assertEquals("rows of ${e.table} kept", before[e.table], m.rows("SELECT * FROM `${e.table}` ORDER BY 1")) }
            v6.forEach { e ->
                assertEquals("columns of ${e.table}", fr.tableInfo(e.table), m.tableInfo(e.table))
                assertEquals("indices of ${e.table}", fr.indexInfo(e.table), m.indexInfo(e.table))
            }
            // the new tables take rows (defaults applied)
            m.exec("INSERT INTO wrong_items (createdAt,subject,reason,baseDay,nextDue) VALUES (1,'math','concept',20000,20001)")
            assertEquals(listOf(listOf<Any?>(0, 0)), m.rows("SELECT stage, mastered FROM wrong_items"))
            m.exec("INSERT INTO flash_cards (subject,front,back,createdAt,due) VALUES ('arabic','a','b',1,1)")
            assertEquals(listOf(listOf<Any?>(1, 0, 0)), m.rows("SELECT state, reps, lapses FROM flash_cards"))
            assertEquals(listOf(listOf<Any?>(6)), m.rows("PRAGMA user_version"))
        } }
        println("V14 migration: ${v5.size} v5 tables kept, ${v6.size} tables match 6.json")
        dir.deleteRecursively()
    }
}
