package com.example.ui.components.mindmap

import androidx.compose.ui.graphics.Color
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.UniversalLessonMindMapAndCodingEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.ceil

/**
 * نمودار درختی/مایندمپ: هیچ برچسبی بریده نمی‌شود، جعبهٔ هر گره متنِ اندازه‌گیری‌شده‌اش را کامل در بر می‌گیرد،
 * قلم از کمینهٔ خوانا کوچک‌تر نمی‌شود، گره‌ها از بوم بیرون نمی‌زنند و روی هم نمی‌افتند،
 * و رنگ متن روی رنگ گره در روشن/تیره/AMOLED کنتراست ≥ ۴٫۵ دارد.
 */
class MindMapLabelLayoutTest {

    /** اندازه‌گیر ساختگی محافظه‌کار: هر نویسه ۰٫۶ em، شکستن روی فاصله و شکستن کلمه‌های بلند. */
    private val fake = LabelMeasurer { text, sp, maxW, _ ->
        val dp = DP
        val charW = 0.6f * sp * dp
        val lineH = 1.5f * sp * dp
        val perLine = maxOf(1, (maxW / charW).toInt())
        var lines = 0
        var widest = 0
        text.split('\n').forEach { para ->
            var cur = 0
            fun flush() { lines++; widest = maxOf(widest, cur); cur = 0 }
            para.split(' ').forEach { word ->
                var w = word.length
                if (cur > 0 && cur + 1 + w > perLine) flush()
                while (w > perLine) { cur = perLine; flush(); w -= perLine }
                cur = if (cur == 0) w else cur + 1 + w
            }
            flush()
        }
        LabelMetrics(minOf(maxW, widest * charW), ceil(lines * lineH), lines)
    }

    private fun assertFits(l: MindLayout, where: String) {
        val gap = 8f * DP
        l.nodes.forEach { p ->
            val label = "$where: «${p.node.title.take(40)}»"
            assertTrue("$label font ${p.fontSp} < min", p.fontSp >= MindMapLayout.MIN_FONT_SP)
            assertTrue("$label text wider than its measure width", p.textW <= p.textMax + 0.5f)
            assertTrue("$label box narrower than text", p.w + 0.5f >= p.textW + 2 * p.padH + p.iconSize + gap)
            assertTrue("$label box shorter than text", p.h + 0.5f >= p.textH + 2 * p.padV)
            assertTrue("$label outside canvas", p.x >= -0.5f && p.x + p.w <= l.width + 0.5f && p.y >= -0.5f && p.y + p.h <= l.height + 0.5f)
        }
        // بدون هم‌پوشانی
        for (i in l.nodes.indices) for (j in i + 1 until l.nodes.size) {
            val a = l.nodes[i]; val b = l.nodes[j]
            val overlap = a.x < b.x + b.w - 0.5f && b.x < a.x + a.w - 0.5f && a.y < b.y + b.h - 0.5f && b.y < a.y + a.h - 0.5f
            assertTrue("$where: nodes overlap «${a.node.title.take(30)}» / «${b.node.title.take(30)}»", !overlap)
        }
    }

    @Test
    fun every_lesson_mind_map_label_fits_its_node_on_phone_and_tablet() {
        val lessons = FlashcardAndQuizBank.allLessons
        assertTrue(lessons.isNotEmpty())
        var checked = 0
        lessons.forEach { lesson ->
            val bp = UniversalLessonMindMapAndCodingEngine.getBlueprintForLesson(lesson)
            val root = bp.toMindNode(0xFF2563EBL)
            val all = root.children.indices.toSet()
            for (widthDp in listOf(320f, 411f, 900f)) {
                assertFits(MindMapLayout.layout(root, widthDp * DP, DP, fake, all), "${lesson.id}@$widthDp")
            }
            assertFits(MindMapLayout.layout(root, 360f * DP, DP, fake, emptySet()), "${lesson.id}@collapsed")
            checked++
        }
        assertEquals(lessons.size, checked)
    }

    @Test
    fun mind_map_text_is_never_shortened() {
        FlashcardAndQuizBank.allLessons.take(400).forEach { lesson ->
            val bp = UniversalLessonMindMapAndCodingEngine.getBlueprintForLesson(lesson)
            val root = bp.toMindNode(0xFF2563EBL)
            bp.branches.forEachIndexed { bi, b ->
                b.leaves.forEachIndexed { li, leaf ->
                    val shown = root.children[bi].children[li].detail
                    val src = leaf.detail.replace('\u00A0', ' ').lines().joinToString(" ") { it.trim() }.replace(Regex(" {2,}"), " ").trim()
                    assertEquals("${lesson.id}: leaf text changed", src, shown)
                }
            }
            // هیچ نویسهٔ سیریلیک (مثل «контро») در متن نمودار نیست
            val all = MindMapLayout.labelText(root) + root.children.joinToString { c -> MindMapLayout.labelText(c) + c.children.joinToString { MindMapLayout.labelText(it) } }
            assertTrue("${lesson.id}: cyrillic text in mind map", all.none { it in '\u0400'..'\u04FF' })
        }
    }

    @Test
    fun node_text_contrast_is_readable_in_light_dark_and_amoled() {
        val colors = (listOf(
            0xFF2563EBL, 0xFF7C3AEDL, 0xFFD97706L, 0xFF059669L, 0xFF0891B2L, 0xFFE11D48L, 0xFF4F46E5L, 0xFF0D9488L,
            0xFFDB2777L, 0xFF0284C7L, 0xFFFFC53DL, 0xFFFFFFFFL, 0xFF000000L, 0xFF94A3B8L
        ) + SubjectCatalog.subjects.map { it.color.argbLong() }).distinct()
        val themes = listOf(
            Triple(0xFFFFFFFFL, 0xFF111827L, false),
            Triple(0xFFF8FAFCL, 0xFF1E293BL, false),
            Triple(0xFF1E1E2EL, 0xFFE5E7EBL, true),
            Triple(0xFF121212L, 0xFFECECECL, true),
            Triple(0xFF000000L, 0xFFFFFFFFL, true)
        )
        for (col in colors) for ((surface, onSurface, dark) in themes) {
            val leaf = MindStyles.styleFor(MindNodeKind.LEAF, col, surface, onSurface, dark)
            for (fill in listOf(leaf.fillTop, leaf.fillBottom)) {
                val f = fill.argbLong()
                assertTrue("leaf title ${col.toString(16)} on ${surface.toString(16)}", MindContrast.ratio(leaf.title.argbLong(), f) >= 4.5)
                assertTrue("leaf detail ${col.toString(16)} on ${surface.toString(16)}", MindContrast.ratio(opaque(leaf.detail, f), f) >= 4.5)
            }
            assertTrue("leaf icon", MindContrast.ratio(0xFFFFFFFFL, leaf.iconBg.argbLong()) >= 4.5)
            for (kind in listOf(MindNodeKind.ROOT, MindNodeKind.BRANCH)) {
                val s = MindStyles.styleFor(kind, col, surface, onSurface, dark)
                for (fill in listOf(s.fillTop, s.fillBottom)) {
                    // برق شیشه‌ای بالایی (سفید ۸٪) بدترین حالت است
                    val worst = MindContrast.blend(fill.argbLong(), 0xFFFFFFFFL, 0.08f)
                    assertTrue("$kind white on ${col.toString(16)}", MindContrast.ratio(0xFFFFFFFFL, worst) >= 4.5)
                    assertTrue("$kind detail on ${col.toString(16)}", MindContrast.ratio(opaque(s.detail, worst), worst) >= 4.5)
                }
            }
        }
    }

    @Test
    fun radial_balanced_mind_map_fits_without_overlap_for_every_lesson() {
        FlashcardAndQuizBank.allLessons.forEach { lesson ->
            val bp = UniversalLessonMindMapAndCodingEngine.getBlueprintForLesson(lesson)
            val root = bp.toMindNode(0xFF2563EBL)
            val all = root.children.indices.toSet()
            for (exp in listOf(all, emptySet())) {
                val l = MindMapLayout.layoutBalanced(root, DP, fake, exp)
                assertTrue(l.balanced)
                assertFits(l, "${lesson.id}@radial${if (exp.isEmpty()) "-collapsed" else ""}")
                // هر برگ به شاخهٔ خودش وصل است و همهٔ شاخه‌ها به ریشه
                l.nodes.forEachIndexed { i, p ->
                    when (p.kind) {
                        MindNodeKind.ROOT -> assertEquals(-1, p.parent)
                        MindNodeKind.BRANCH -> assertEquals(0, p.parent)
                        MindNodeKind.LEAF -> assertEquals(p.branchIndex, l.nodes[p.parent].branchIndex)
                    }
                    assertTrue(p.parent < i)
                }
                assertEquals(1 + root.children.size + exp.sumOf { root.children[it].children.size }, l.nodes.size)
            }
        }
    }

    private fun opaque(c: Color, over: Long): Long = MindContrast.blend(over, c.copy(alpha = 1f).argbLong(), c.alpha)

    companion object {
        const val DP = 2.625f
    }
}
