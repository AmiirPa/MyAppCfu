package com.example.planner.fullpass

import java.io.File
import java.io.StringReader
import java.io.StringWriter
import java.util.Properties

/**
 * Persistence of [PassData] as a Properties text file (pure JVM, no JSON library needed; unknown or broken
 * entries are skipped, so an old or partly written file always loads). Writes are atomic (temp file + rename).
 */
object PassCodec {
    const val VERSION = 1

    fun encode(d: PassData): String {
        val p = Properties()
        val c = d.config
        p["v"] = VERSION.toString()
        p["setup"] = c.setupDone.toString()
        p["exam"] = c.examDay.toString()
        p["examTable"] = c.examFromTable.toString()
        p["hours"] = c.weekdayMinutes.joinToString(",")
        p["pace"] = c.pacePercent.toString()
        p["zero"] = c.includeZero.toString()
        p["compress"] = c.compress.name
        p["reviews"] = c.reviews.toString()
        p["sessionMax"] = c.sessionMax.toString()
        p["created"] = c.createdDay.toString()
        c.levels.forEach { (k, v) -> p["level.$k"] = v.toString() }
        c.excludedSubjects.forEach { p["exS.$it"] = "1" }
        c.excludedLessons.forEach { p["exL.$it"] = "1" }
        c.includedSubjects.forEach { p["inS.$it"] = "1" }
        c.finals.forEach { (k, f) -> p["final.$k"] = "${f.day ?: ""},${f.grade},${f.farje ?: ""}" }
        val s = d.state
        s.done.forEach { (k, r) -> p["done.$k"] = "${r.day},${r.lessonId},${r.kind.code},${r.minutes},${if (r.skipped) 1 else 0},${if (r.finishes) 1 else 0}" }
        s.known.forEach { (k, v) -> p["known.$k"] = v.toString() }
        s.pins.forEach { (k, v) -> p["pin.$k"] = v.toString() }
        s.locks.forEach { p["lock.$it"] = "1" }
        s.durations.forEach { (k, v) -> p["dur.$k"] = v.toString() }
        s.notBefore.forEach { (k, v) -> p["nb.$k"] = v.toString() }
        s.dayMinutes.forEach { (k, v) -> p["day.$k"] = v.toString() }
        s.ref.forEach { (k, v) -> p["ref.$k"] = v.toString() }
        p["missed"] = s.missedLast.toString()
        s.frozen?.let { f ->
            p["frozen.day"] = f.day.toString()
            f.sessions.forEachIndexed { i, x ->
                p["frozen.$i"] = listOf(x.key, x.kind.code, x.day, x.minutes, x.lessonId, x.subjectId, x.part, x.parts, if (x.finishesLesson) 1 else 0, if (x.pinned) 1 else 0, if (x.locked) 1 else 0, x.questions).joinToString("\u001F")
            }
        }
        val w = StringWriter()
        p.store(w, "MyAppCfu full-pass planner")
        return w.toString()
    }

    fun decode(text: String): PassData {
        val p = Properties()
        p.load(StringReader(text))
        fun str(k: String) = p.getProperty(k)
        fun lng(k: String, def: Long = 0) = str(k)?.trim()?.toLongOrNull() ?: def
        fun int(k: String, def: Int) = str(k)?.trim()?.toIntOrNull() ?: def
        fun bool(k: String, def: Boolean) = str(k)?.trim()?.toBooleanStrictOrNull() ?: def
        fun keys(prefix: String) = p.stringPropertyNames().filter { it.startsWith(prefix) }.map { it.removePrefix(prefix) to p.getProperty(it) }

        val hours = str("hours")?.split(',')?.mapNotNull { it.trim().toIntOrNull()?.coerceIn(0, 20 * 60) }?.takeIf { it.size == 7 } ?: PassConfig().weekdayMinutes
        val finals = keys("final.").mapNotNull { (k, v) ->
            val f = v.split(',')
            runCatching { k to FinalCfg(f.getOrNull(0)?.toLongOrNull(), f.getOrNull(1)?.toIntOrNull() ?: 12, f.getOrNull(2)?.toIntOrNull()) }.getOrNull()
        }.toMap()
        val cfg = PassConfig(
            setupDone = bool("setup", false),
            examDay = lng("exam"),
            weekdayMinutes = hours,
            pacePercent = int("pace", 100).coerceIn(50, 250),
            levels = keys("level.").mapNotNull { (k, v) -> v.toIntOrNull()?.let { k to it.coerceIn(-1, 1) } }.toMap(),
            excludedSubjects = keys("exS.").map { it.first }.toSet(),
            excludedLessons = keys("exL.").map { it.first }.toSet(),
            includedSubjects = keys("inS.").map { it.first }.toSet(),
            includeZero = bool("zero", false),
            finals = finals,
            compress = runCatching { Compress.valueOf(str("compress") ?: "OFF") }.getOrDefault(Compress.OFF),
            reviews = bool("reviews", true),
            sessionMax = int("sessionMax", 60).coerceIn(20, 180),
            createdDay = lng("created"),
            examFromTable = bool("examTable", true),
        )
        val done = keys("done.").mapNotNull { (k, v) ->
            val f = v.split(',')
            val kind = SKind.of(f.getOrNull(2) ?: "") ?: return@mapNotNull null
            val day = f.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
            k to DoneRec(day, f.getOrNull(1).orEmpty(), kind, f.getOrNull(3)?.toIntOrNull() ?: 0, f.getOrNull(4) == "1", f.getOrNull(5) == "1")
        }.toMap()
        val frozenDay = str("frozen.day")?.toLongOrNull()
        val frozen = frozenDay?.let { fd ->
            val list = keys("frozen.").filter { it.first.toIntOrNull() != null }.sortedBy { it.first.toInt() }.mapNotNull { (_, v) ->
                val f = v.split('\u001F')
                if (f.size < 12) return@mapNotNull null
                val kind = SKind.of(f[1]) ?: return@mapNotNull null
                runCatching { Session(f[0], kind, f[2].toLong(), f[3].toInt(), f[4], f[5], f[6].toInt(), f[7].toInt(), f[8] == "1", f[9] == "1", f[10] == "1", f[11].toInt()) }.getOrNull()
            }
            FrozenDay(fd, list)
        }
        val st = PassState(
            done = done,
            known = keys("known.").mapNotNull { (k, v) -> v.toLongOrNull()?.let { k to it } }.toMap(),
            pins = keys("pin.").mapNotNull { (k, v) -> v.toLongOrNull()?.let { k to it } }.toMap(),
            locks = keys("lock.").map { it.first }.toSet(),
            durations = keys("dur.").mapNotNull { (k, v) -> v.toIntOrNull()?.let { k to it.coerceIn(10, 300) } }.toMap(),
            notBefore = keys("nb.").mapNotNull { (k, v) -> v.toLongOrNull()?.let { k to it } }.toMap(),
            dayMinutes = keys("day.").mapNotNull { (k, v) -> val d = k.toLongOrNull(); val m = v.toIntOrNull(); if (d != null && m != null) d to m.coerceIn(0, 20 * 60) else null }.toMap(),
            frozen = frozen,
            ref = keys("ref.").mapNotNull { (k, v) -> v.toLongOrNull()?.let { k to it } }.toMap(),
            missedLast = int("missed", 0),
        )
        return PassData(cfg, st)
    }
}

class PassFileStore(private val dir: File) {
    val file: File get() = File(dir, FILE)

    fun exists(): Boolean = runCatching { file.isFile && file.length() > 0 }.getOrDefault(false)

    fun load(): PassData? = runCatching { if (exists()) PassCodec.decode(file.readText(Charsets.UTF_8)) else null }.getOrNull()

    @Synchronized
    fun save(d: PassData) {
        runCatching {
            val tmp = File(dir, "$FILE.tmp")
            tmp.writeText(PassCodec.encode(d), Charsets.UTF_8)
            if (!tmp.renameTo(file)) { file.delete(); tmp.renameTo(file) }
        }
    }

    companion object { const val FILE = "fullpass_planner.properties" }
}
