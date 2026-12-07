package ir.konkur.planner.ui.screens

import android.content.Context
import ir.konkur.engine.PlanSettings
import ir.konkur.engine.Portion
import ir.konkur.engine.TaskKind
import ir.konkur.planner.data.BlockEntity
import ir.konkur.planner.data.Repository
import ir.konkur.planner.data.Titles
import ir.konkur.planner.data.V5Summary

/**
 * v12 (the user: «نهایی و ترمیم» froze the app on open): everything the screen shows is computed here ONCE per plan
 * version, off the main thread (MainViewModel.nahaei, Dispatchers.Default). v11 did it inside composition: for each of
 * the ~27 exam subjects it filtered the next 400 days of blocks and JSON-decoded every block's portions two or three
 * times — ≈27 × 2 × 2400 decodes per recomposition, i.e. again on every tap that opened a card.
 * Now each block is decoded once, its تشریحی portions are bucketed, and the screen only draws ready rows.
 */
object NahaeiCalc {
    class Item(val day: Long, val title: String, val minutes: Int)
    class Row(val id: String, val title: String, val grade: Int, val day: Long, val minute: Int, val examMinutes: Int?, val barm: String?,
              val subjectId: String?, val sessions: Int, val minutes: Int, val mocks: Int, val passLine: String?, val items: List<Item>)
    class State(val rows: List<Row>, val v5: V5Summary?, val version: Int)

    /** one decoded block: its تشریحی portions only (blocks without any are dropped) */
    class TBlock(val day: Long, val portions: List<Portion>)

    /** decodes each block ONCE and keeps only its تشریحی portions */
    fun tashrihi(blocks: List<BlockEntity>, decode: (BlockEntity) -> List<Portion>): List<TBlock> =
        blocks.mapNotNull { b -> decode(b).filter { it.kind == TaskKind.TASHRIHI }.takeIf { it.isNotEmpty() }?.let { TBlock(b.epochDay, it) } }

    /** the same selection rule as v11's isT(), applied to the pre-decoded blocks */
    fun forSubject(tb: List<TBlock>, bookId: String?, subjectId: String?, bookGrade: Int?, grade: Int): List<TBlock> {
        fun isT(po: Portion) = po.itemId.startsWith(bookId ?: "~") || (subjectId != null && po.subjectId == subjectId && bookGrade == grade)
        return tb.mapNotNull { b -> b.portions.filter(::isT).takeIf { it.isNotEmpty() }?.let { TBlock(b.day, it) } }
    }

    suspend fun compute(ctx: Context, repo: Repository, st: PlanSettings?, examDates: Map<String, String>, today: Long, version: Int): State {
        val subjects = ExamDates.load(ctx).first
        val dates = (st?.let { ExamDates.defaults(ctx, it, repo) } ?: emptyMap()) + examDates
        val tb = tashrihi(repo.db.blocks().range(today, today + 400)) { repo.portions(it) }
        val v5 = repo.v5Summary()
        val books = repo.data.books.associateBy { it.id }
        val rows = listOf(12, 11).flatMap { g ->
            subjects.filter { it.grade == g }.map { sj ->
                val (d, t) = ExamDates.parse(dates[sj.id]) ?: (today to 450)
                val b = sj.bookId?.let { books[it] }
                val sid = b?.subjectId
                val tash = forSubject(tb, sj.bookId, sid, b?.grade, g)
                val fin = v5?.finals?.firstOrNull { it.bookId == sj.bookId }
                val pass = v5?.passes?.firstOrNull { it.subjectId == sid }
                val items = if (fin != null && fin.items.isNotEmpty()) fin.items.filter { it.day >= today }.take(60).map { Item(it.day, it.title, it.minutes) }
                    else tash.take(60).map { x -> Item(x.day, x.portions.joinToString("، ") { Titles.portion(it).substringAfter(" — ", Titles.portion(it)) }, x.portions.sumOf { it.minutes }) }
                Row(sj.id, sj.title, g, d, t, sj.minutes, sj.barm, sid, fin?.sessions ?: tash.size,
                    fin?.minutes ?: tash.sumOf { x -> x.portions.sumOf { it.minutes } }, fin?.mocks ?: 0, pass?.line, items)
            }.sortedBy { r -> ExamDates.parse(dates[r.id])?.first ?: Long.MAX_VALUE }
        }
        return State(rows, v5, version)
    }
}
