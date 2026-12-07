package com.example.ui.components.mindmap

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/*
 * ─────────────────────────────────────────────────────────────────────────────
 *  چیدمان «نمودار درختی / مایندمپ» بدون بریدن متن (منطق خالص، قابل آزمون روی JVM)
 * ─────────────────────────────────────────────────────────────────────────────
 *  قاعده‌ها (درخواست کاربر ۱۴۰۵/۰۹/۱۳):
 *   • هیچ برچسبی maxLines/ellipsis ندارد: متن می‌شکند و جعبهٔ گره به اندازهٔ متنِ اندازه‌گیری‌شده بزرگ می‌شود.
 *   • قلم فقط تا یک کمینهٔ خوانا (MIN_FONT_SP) کوچک می‌شود؛ بعد از آن به‌جای کوچک‌تر شدن، سطر اضافه می‌شود.
 *   • رنگ متن با نسبت کنتراست WCAG (≥ ۴٫۵) از روی رنگ پرِ گره انتخاب می‌شود (روشن/تیره/AMOLED).
 *  اندازه‌گیری واقعی در Compose با TextMeasurer انجام می‌شود (MindMapCanvas)؛ اینجا فقط یک رابط است.
 */

/** نتیجهٔ اندازه‌گیری یک متن با عرض بیشینهٔ مشخص (به پیکسل). */
data class LabelMetrics(val width: Float, val height: Float, val lineCount: Int)

/** اندازه‌گیر متن: در برنامه TextMeasurer، در آزمون یک اندازه‌گیر ساختگی. */
fun interface LabelMeasurer {
    fun measure(text: String, fontSp: Float, maxWidthPx: Float, bold: Boolean): LabelMetrics
}

/** نوع گره (برای اندازهٔ قلم و شکل). */
enum class MindNodeKind { ROOT, BRANCH, LEAF }

/** نشانهٔ کوچک داخل هر گره. */
enum class MindNodeIcon { TARGET, STEP, KEY, RULE, CODE, SHAPE, WARN, BOOK, STAR, LEAF }

/** یک گره درخت (ریشه ← شاخه‌ها ← برگ‌ها). [title] پررنگ، [detail] متن عادی زیر آن. */
data class MindNode(
    val title: String,
    val detail: String = "",
    val colorArgb: Long,
    val icon: MindNodeIcon = MindNodeIcon.LEAF,
    val children: List<MindNode> = emptyList(),
    /** متن کامل که روی گره رسم نمی‌شود و با لمس برگ نشان داده می‌شود (نقشهٔ مفهومی). */
    val note: String = ""
)

/** جعبهٔ نهایی یک گره (مختصات LTR؛ هنگام رسم در RTL آینه می‌شود). */
data class PlacedNode(
    val node: MindNode,
    val kind: MindNodeKind,
    val branchIndex: Int,
    val parent: Int,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val fontSp: Float,
    val textW: Float,
    val textH: Float,
    /** عرض بیشینه‌ای که متن با آن اندازه‌گیری شد؛ رسم دقیقاً با همین عرض انجام می‌شود. */
    val textMax: Float,
    val padH: Float,
    val padV: Float,
    val iconSize: Float
)

data class MindLayout(
    val nodes: List<PlacedNode>,
    val width: Float,
    val height: Float,
    val horizontal: Boolean,
    /** چیدمان «مایندمپ شعاعی/دوطرفه»: ریشه در وسط، شاخه‌ها در دو سمت؛ اتصال‌ها به سمت فرزند خم می‌شوند. */
    val balanced: Boolean = false
)

object MindMapLayout {
    const val MIN_FONT_SP = 11.5f

    fun maxFontSp(kind: MindNodeKind): Float = when (kind) {
        MindNodeKind.ROOT -> 16f
        MindNodeKind.BRANCH -> 14.5f
        MindNodeKind.LEAF -> 13.5f
    }

    /** بیشینهٔ سطرهای «ترجیحی» پیش از کوچک کردن قلم (بعد از کمینه، سطرها نامحدودند). */
    private fun preferredLines(kind: MindNodeKind): Int = when (kind) {
        MindNodeKind.ROOT -> 3
        MindNodeKind.BRANCH -> 3
        MindNodeKind.LEAF -> 5
    }

    /** متن کامل گره همان‌طور که رسم می‌شود (عنوان + سطر جزئیات). */
    fun labelText(n: MindNode): String = if (n.detail.isBlank()) n.title.trim() else n.title.trim() + "\n" + n.detail.trim()

    data class Fit(val fontSp: Float, val metrics: LabelMetrics)

    /**
     * کوچک‌ترین تغییر لازم تا متن در [textMaxWidth] جا شود: اول قلم کوچک‌تر (تا کمینه)، بعد سطر بیشتر.
     * هرگز متن کوتاه نمی‌شود.
     */
    fun fit(text: String, kind: MindNodeKind, textMaxWidth: Float, measurer: LabelMeasurer, fontFloorSp: Float = 0f): Fit {
        val bold = kind != MindNodeKind.LEAF
        val minSp = max(MIN_FONT_SP, fontFloorSp)
        var sp = max(maxFontSp(kind), fontFloorSp)
        while (true) {
            val m = measurer.measure(text, sp, textMaxWidth, bold)
            if (m.lineCount <= preferredLines(kind) || sp <= minSp) return Fit(sp, m)
            sp = max(minSp, sp - 0.5f)
        }
    }

    /**
     * چیدمان کامل. اگر نسخهٔ افقی (ریشه | شاخه‌ها | برگ‌ها) در [availableWidth] جا شود افقی،
     * وگرنه نسخهٔ عمودی تورفته (برای گوشی) که هیچ‌وقت عرضش بیشتر از صفحه نیست.
     * @param dp تعداد پیکسل هر dp
     * @param expanded شاخه‌هایی که برگ‌هایشان باز است
     */
    fun layout(root: MindNode, availableWidth: Float, dp: Float, measurer: LabelMeasurer, expanded: Set<Int>, fontFloorSp: Float = 0f): MindLayout {
        val horizontal = horizontalWidth(root, dp, measurer, expanded) <= availableWidth
        return if (horizontal) layoutHorizontal(root, dp, measurer, expanded, fontFloorSp) else layoutVertical(root, availableWidth, dp, measurer, expanded, fontFloorSp)
    }

    private fun pads(kind: MindNodeKind, dp: Float): Pair<Float, Float> = when (kind) {
        MindNodeKind.ROOT -> 16f * dp to 12f * dp
        MindNodeKind.BRANCH -> 12f * dp to 10f * dp
        MindNodeKind.LEAF -> 11f * dp to 9f * dp
    }

    private fun iconSize(kind: MindNodeKind, dp: Float): Float = when (kind) {
        MindNodeKind.ROOT -> 30f * dp
        MindNodeKind.BRANCH -> 26f * dp
        MindNodeKind.LEAF -> 22f * dp
    }

    private fun place(
        n: MindNode, kind: MindNodeKind, branch: Int, parent: Int, x: Float, y: Float,
        boxMaxW: Float, dp: Float, measurer: LabelMeasurer, fillWidth: Boolean, fontFloorSp: Float = 0f
    ): PlacedNode {
        val (ph, pv) = pads(kind, dp)
        val icon = iconSize(kind, dp)
        val gap = 8f * dp
        val textMax = max(40f * dp, boxMaxW - 2 * ph - icon - gap)
        val f = fit(labelText(n), kind, textMax, measurer, fontFloorSp)
        val w = if (fillWidth) boxMaxW else min(boxMaxW, f.metrics.width + 2 * ph + icon + gap)
        val h = max(f.metrics.height, icon) + 2 * pv
        return PlacedNode(n, kind, branch, parent, x, y, w, h, f.fontSp, f.metrics.width, f.metrics.height, textMax, ph, pv, icon)
    }

    private const val ROOT_MAX_DP = 220f
    private const val BRANCH_MAX_DP = 210f
    private const val LEAF_MAX_DP = 270f

    private fun horizontalWidth(root: MindNode, dp: Float, measurer: LabelMeasurer, expanded: Set<Int>): Float {
        val gapX = 44f * dp
        val anyLeaves = root.children.indices.any { it in expanded && root.children[it].children.isNotEmpty() }
        return 2 * 12f * dp + ROOT_MAX_DP * dp + gapX + BRANCH_MAX_DP * dp + if (anyLeaves) gapX + LEAF_MAX_DP * dp else 0f
    }

    private fun layoutHorizontal(root: MindNode, dp: Float, measurer: LabelMeasurer, expanded: Set<Int>, fontFloorSp: Float = 0f): MindLayout {
        val pad = 12f * dp
        val gapX = 44f * dp
        val gapY = 12f * dp
        val out = ArrayList<PlacedNode>()
        val rootX = pad
        val branchX = rootX + ROOT_MAX_DP * dp + gapX
        val leafX = branchX + BRANCH_MAX_DP * dp + gapX
        out.add(place(root, MindNodeKind.ROOT, -1, -1, rootX, 0f, ROOT_MAX_DP * dp, dp, measurer, false, fontFloorSp))
        var cursor = pad
        root.children.forEachIndexed { bi, b ->
            val bNode = place(b, MindNodeKind.BRANCH, bi, 0, branchX, 0f, BRANCH_MAX_DP * dp, dp, measurer, false, fontFloorSp)
            val leaves = if (bi in expanded) b.children.map { place(it, MindNodeKind.LEAF, bi, -1, leafX, 0f, LEAF_MAX_DP * dp, dp, measurer, false, fontFloorSp) } else emptyList()
            val leavesH = if (leaves.isEmpty()) 0f else leaves.sumOf { it.h.toDouble() }.toFloat() + gapY * (leaves.size - 1)
            val blockH = max(bNode.h, leavesH)
            val bIndex = out.size
            out.add(bNode.copy(y = cursor + (blockH - bNode.h) / 2f))
            var ly = cursor + (blockH - leavesH) / 2f
            leaves.forEach { l -> out.add(l.copy(y = ly, parent = bIndex)); ly += l.h + gapY }
            cursor += blockH + gapY * 2
        }
        val contentH = max(cursor - gapY * 2 + pad, out[0].h + 2 * pad)
        val r = out[0]
        out[0] = r.copy(y = (contentH - r.h) / 2f)
        val width = out.maxOf { it.x + it.w } + pad
        return MindLayout(out, width, contentH, true)
    }

    private const val RADIAL_LEAF_MAX_DP = 230f

    /**
     * مایندمپ کلاسیک دوطرفه («شعاعی»): ریشه در مرکز، شاخه‌ها به‌طور متوازن در دو طرف و برگ‌ها بیرون‌تر.
     * هم‌پوشانی ندارد چون هر طرف ستونی است و بلوک هر شاخه زیر بلوک قبلی چیده می‌شود؛ متن هرگز کوتاه نمی‌شود.
     * گره‌های سمت چپ به لبهٔ داخلی ستون‌شان چسبیده‌اند تا اتصال‌ها کوتاه و متقارن باشند.
     */
    fun layoutBalanced(root: MindNode, dp: Float, measurer: LabelMeasurer, expanded: Set<Int>, fontFloorSp: Float = 0f): MindLayout {
        val pad = 14f * dp
        val gapX = 40f * dp
        val gapY = 12f * dp
        val rootW = ROOT_MAX_DP * dp
        val branchW = BRANCH_MAX_DP * dp
        val leafW = RADIAL_LEAF_MAX_DP * dp

        class Block(val index: Int, val branch: PlacedNode, val leaves: List<PlacedNode>, val height: Float)
        val blocks = root.children.mapIndexed { bi, b ->
            val bn = place(b, MindNodeKind.BRANCH, bi, 0, 0f, 0f, branchW, dp, measurer, false, fontFloorSp)
            val leaves = if (bi in expanded) b.children.map { place(it, MindNodeKind.LEAF, bi, -1, 0f, 0f, leafW, dp, measurer, false, fontFloorSp) } else emptyList()
            val leavesH = if (leaves.isEmpty()) 0f else leaves.sumOf { it.h.toDouble() }.toFloat() + gapY * (leaves.size - 1)
            Block(bi, bn, leaves, max(bn.h, leavesH))
        }
        // تقسیم متوازن: هر شاخه به سمتی می‌رود که فعلاً کوتاه‌تر است (ترتیب داخل هر سمت حفظ می‌شود).
        val right = ArrayList<Block>()
        val left = ArrayList<Block>()
        var rh = 0f
        var lh = 0f
        blocks.forEach { b ->
            if (rh <= lh) { right.add(b); rh += b.height + gapY * 2 } else { left.add(b); lh += b.height + gapY * 2 }
        }
        val leftHasLeaves = left.any { it.leaves.isNotEmpty() }
        val leftLeafX = pad
        val leftBranchX = if (leftHasLeaves) leftLeafX + leafW + gapX else pad
        val rootX = if (left.isEmpty()) pad else leftBranchX + branchW + gapX
        val rightBranchX = rootX + rootW + gapX
        val rightLeafX = rightBranchX + branchW + gapX

        val rootNode = place(root, MindNodeKind.ROOT, -1, -1, rootX, 0f, rootW, dp, measurer, false, fontFloorSp)
        fun sideHeight(side: List<Block>) = if (side.isEmpty()) 0f else side.sumOf { it.height.toDouble() }.toFloat() + gapY * 2 * (side.size - 1)
        val contentH = maxOf(sideHeight(right), sideHeight(left), rootNode.h) + 2 * pad

        val out = ArrayList<PlacedNode>()
        out.add(rootNode.copy(x = rootX + (rootW - rootNode.w) / 2f, y = (contentH - rootNode.h) / 2f))
        val placed = arrayOfNulls<List<PlacedNode>>(blocks.size)
        fun stack(side: List<Block>, isRight: Boolean) {
            var cursor = (contentH - sideHeight(side)) / 2f
            side.forEach { b ->
                val bx = if (isRight) rightBranchX else leftBranchX + branchW - b.branch.w
                val list = ArrayList<PlacedNode>()
                list.add(b.branch.copy(x = bx, y = cursor + (b.height - b.branch.h) / 2f))
                val leavesH = if (b.leaves.isEmpty()) 0f else b.leaves.sumOf { it.h.toDouble() }.toFloat() + gapY * (b.leaves.size - 1)
                var ly = cursor + (b.height - leavesH) / 2f
                b.leaves.forEach { l ->
                    val lx = if (isRight) rightLeafX else leftLeafX + leafW - l.w
                    list.add(l.copy(x = lx, y = ly))
                    ly += l.h + gapY
                }
                placed[b.index] = list
                cursor += b.height + gapY * 2
            }
        }
        stack(right, true)
        stack(left, false)
        // ترتیب خروجی = ترتیب شاخه‌ها (برای ظاهر شدن پلکانی و دسترس‌پذیری)، والد برگ‌ها = اندیس شاخه.
        placed.forEach { list ->
            if (list == null) return@forEach
            val bIndex = out.size
            out.add(list[0])
            list.drop(1).forEach { out.add(it.copy(parent = bIndex)) }
        }
        val width = out.maxOf { it.x + it.w } + pad
        return MindLayout(out, width, contentH, horizontal = true, balanced = true)
    }

    private fun layoutVertical(root: MindNode, availableWidth: Float, dp: Float, measurer: LabelMeasurer, expanded: Set<Int>, fontFloorSp: Float = 0f): MindLayout {
        val pad = 8f * dp
        val branchIndent = 22f * dp
        val leafIndent = 46f * dp
        val gapY = 10f * dp
        val out = ArrayList<PlacedNode>()
        val full = availableWidth - 2 * pad
        var y = pad
        val r = place(root, MindNodeKind.ROOT, -1, -1, pad, y, full, dp, measurer, true, fontFloorSp)
        out.add(r)
        y += r.h + gapY * 1.6f
        root.children.forEachIndexed { bi, b ->
            val bn = place(b, MindNodeKind.BRANCH, bi, 0, pad + branchIndent, y, full - branchIndent, dp, measurer, true, fontFloorSp)
            val bIndex = out.size
            out.add(bn)
            y += bn.h + gapY
            if (bi in expanded) {
                b.children.forEach { leaf ->
                    val ln = place(leaf, MindNodeKind.LEAF, bi, bIndex, pad + leafIndent, y, full - leafIndent, dp, measurer, true, fontFloorSp)
                    out.add(ln)
                    y += ln.h + gapY
                }
            }
            y += gapY * 0.6f
        }
        return MindLayout(out, availableWidth, y + pad, false)
    }
}

/** کنتراست WCAG و انتخاب رنگ متن خوانا. رنگ‌ها ARGB به‌صورت Long/Int. */
object MindContrast {
    private fun channel(c: Int): Double {
        val s = c / 255.0
        return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
    }

    fun luminance(argb: Long): Double {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)
    }

    fun ratio(a: Long, b: Long): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    /** ترکیب [over] با شفافیت [alpha] روی پس‌زمینهٔ کدر [base]. */
    fun blend(base: Long, over: Long, alpha: Float): Long {
        fun ch(v: Long, s: Int) = ((v shr s) and 0xFF).toInt()
        fun mix(s: Int) = (ch(base, s) * (1 - alpha) + ch(over, s) * alpha).toInt().coerceIn(0, 255).toLong()
        return (0xFFL shl 24) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0)
    }

    /** رنگ را به سمت سیاه (یا سفید) می‌برد تا کنتراستش با [bg] دست‌کم [min] شود. */
    fun readable(color: Long, bg: Long, min: Double = 4.5): Long {
        if (ratio(color, bg) >= min) return color
        val towardWhite = luminance(bg) < 0.25
        val target = if (towardWhite) 0xFFFFFFFFL else 0xFF000000L
        var t = 0.05f
        while (t <= 1f) {
            val c = blend(color, target, t)
            if (ratio(c, bg) >= min) return c
            t += 0.05f
        }
        return target
    }

    /** رنگ پرِ شاخه آن‌قدر تیره می‌شود که متن سفید رویش ≥ ۴٫۵ باشد. */
    fun darkFillForWhiteText(color: Long, min: Double = 4.5): Long {
        var t = 0f
        while (t <= 1f) {
            val c = blend(color, 0xFF000000L, t)
            if (ratio(0xFFFFFFFFL, c) >= min) return c
            t += 0.04f
        }
        return 0xFF000000L
    }
}
