package com.example.data.figures

/**
 * تجزیه‌گر کوچک و بدون وابستگی برای زیرمجموعهٔ SVG شکل‌های درس (pure Kotlin؛ در تست واحد هم اجرا می‌شود).
 * عنصرهای پشتیبانی‌شده: svg, g, rect, circle, ellipse, line, polyline, polygon, path, text, tspan,
 * animate, animateTransform, title/desc (نادیده). جزئیات: docs/v7-figures.md
 */
object MiniSvg {

    class Node(
        val tag: String,
        val attrs: Map<String, String>,
        val children: List<Node>,
        val text: String
    ) {
        fun attr(name: String): String? = attrs[name]
        fun num(name: String, def: Float = 0f): Float = attrs[name]?.let { parseLength(it) } ?: def
    }

    class Doc(val root: Node, val minX: Float, val minY: Float, val width: Float, val height: Float) {
        val hasAnimation: Boolean by lazy { anyAnim(root) }
        private fun anyAnim(n: Node): Boolean = n.tag == "animate" || n.tag == "animateTransform" || n.children.any { anyAnim(it) }
    }

    class SvgParseException(msg: String) : IllegalArgumentException(msg)

    val SUPPORTED_TAGS = setOf(
        "svg", "g", "rect", "circle", "ellipse", "line", "polyline", "polygon", "path",
        "text", "tspan", "animate", "animateTransform", "title", "desc"
    )

    val ANIMATABLE_ATTRS = setOf(
        "opacity", "fill-opacity", "stroke-opacity", "r", "rx", "ry", "cx", "cy", "x", "y",
        "width", "height", "x1", "y1", "x2", "y2", "stroke-width", "stroke-dashoffset"
    )

    fun parse(svg: String): Doc {
        val p = Parser(svg)
        val root = p.parseDocument()
        if (root.tag != "svg") throw SvgParseException("ریشه باید <svg> باشد، نه <${root.tag}>")
        val vb = root.attr("viewBox")?.trim()?.split(Regex("[\\s,]+"))?.mapNotNull { it.toFloatOrNull() }
        val (mx, my, w, h) = when {
            vb != null && vb.size == 4 -> vb
            else -> {
                val w0 = root.attr("width")?.let { parseLength(it) }
                val h0 = root.attr("height")?.let { parseLength(it) }
                if (w0 == null || h0 == null) throw SvgParseException("viewBox یا width/height لازم است")
                listOf(0f, 0f, w0, h0)
            }
        }
        if (w <= 0f || h <= 0f) throw SvgParseException("ابعاد viewBox نامعتبر است")
        validate(root)
        return Doc(root, mx, my, w, h)
    }

    private fun validate(n: Node) {
        if (n.tag !in SUPPORTED_TAGS) throw SvgParseException("تگ پشتیبانی نمی‌شود: <${n.tag}>")
        if (n.tag == "animate") {
            val a = n.attr("attributeName") ?: throw SvgParseException("animate بدون attributeName")
            if (a !in ANIMATABLE_ATTRS) throw SvgParseException("ویژگی متحرک پشتیبانی نمی‌شود: $a")
            if (n.attr("values") == null && (n.attr("from") == null || n.attr("to") == null)) {
                throw SvgParseException("animate باید values یا from/to داشته باشد")
            }
            if (parseDurationSec(n.attr("dur")) <= 0f) throw SvgParseException("animate بدون dur معتبر")
        }
        if (n.tag == "animateTransform") {
            val t = n.attr("type") ?: "translate"
            if (t !in setOf("translate", "rotate", "scale")) throw SvgParseException("animateTransform type نامعتبر: $t")
            if (parseDurationSec(n.attr("dur")) <= 0f) throw SvgParseException("animateTransform بدون dur معتبر")
        }
        if (n.tag == "path" && n.attr("d").isNullOrBlank()) throw SvgParseException("path بدون d")
        n.children.forEach { validate(it) }
    }

    fun parseLength(s: String): Float? {
        val t = s.trim().removeSuffix("px").trim()
        return t.toFloatOrNull()
    }

    fun parseNumberList(s: String?): List<Float> =
        s?.trim()?.split(Regex("[\\s,]+"))?.mapNotNull { it.toFloatOrNull() }.orEmpty()

    /** "2s" | "500ms" | "1.5" → ثانیه */
    fun parseDurationSec(s: String?): Float {
        if (s == null) return 0f
        val t = s.trim()
        return when {
            t.endsWith("ms") -> (t.removeSuffix("ms").toFloatOrNull() ?: 0f) / 1000f
            t.endsWith("s") -> t.removeSuffix("s").toFloatOrNull() ?: 0f
            else -> t.toFloatOrNull() ?: 0f
        }
    }

    // ───────────────────────── XML tokenizer ─────────────────────────

    private class Parser(val s: String) {
        var i = 0

        fun parseDocument(): Node {
            skipMisc()
            if (i >= s.length || s[i] != '<') throw SvgParseException("SVG خالی است")
            return parseElement()
        }

        private fun skipMisc() {
            while (true) {
                skipWs()
                when {
                    s.startsWith("<?", i) -> i = idx("?>", i) + 2
                    s.startsWith("<!--", i) -> i = idx("-->", i) + 3
                    s.startsWith("<!", i) -> i = idx(">", i) + 1
                    else -> return
                }
            }
        }

        private fun idx(t: String, from: Int): Int {
            val k = s.indexOf(t, from)
            if (k < 0) throw SvgParseException("پایان نامنتظر؛ «$t» پیدا نشد")
            return k
        }

        private fun skipWs() { while (i < s.length && s[i].isWhitespace()) i++ }

        private fun name(): String {
            val st = i
            while (i < s.length && (s[i].isLetterOrDigit() || s[i] in "-_:.")) i++
            if (st == i) throw SvgParseException("نام تگ/ویژگی نامعتبر در موقعیت $st")
            return s.substring(st, i)
        }

        fun parseElement(): Node {
            i++ // '<'
            val tag = name()
            val attrs = LinkedHashMap<String, String>()
            while (true) {
                skipWs()
                if (i >= s.length) throw SvgParseException("تگ <$tag> بسته نشد")
                if (s.startsWith("/>", i)) { i += 2; return Node(tag, styleMerged(attrs), emptyList(), "") }
                if (s[i] == '>') { i++; break }
                val an = name()
                skipWs()
                if (i >= s.length || s[i] != '=') throw SvgParseException("ویژگی $an در <$tag> مقدار ندارد")
                i++
                skipWs()
                val q = s[i]
                if (q != '"' && q != '\'') throw SvgParseException("مقدار ویژگی $an باید داخل گیومه باشد")
                val end = idx(q.toString(), i + 1)
                attrs[an] = unescape(s.substring(i + 1, end))
                i = end + 1
            }
            val children = ArrayList<Node>()
            val text = StringBuilder()
            while (true) {
                if (i >= s.length) throw SvgParseException("تگ <$tag> بسته نشد")
                when {
                    s.startsWith("</", i) -> {
                        i += 2
                        val closing = name()
                        if (closing != tag) throw SvgParseException("بستن نادرست: </$closing> به‌جای </$tag>")
                        skipWs()
                        if (i < s.length && s[i] == '>') i++
                        return Node(tag, styleMerged(attrs), children, if (tag == "tspan") text.toString() else text.toString().trim())
                    }
                    s.startsWith("<!--", i) -> i = idx("-->", i) + 3
                    s.startsWith("<![CDATA[", i) -> {
                        val e = idx("]]>", i)
                        text.append(s, i + 9, e); i = e + 3
                    }
                    s[i] == '<' -> {
                        val child = parseElement()
                        if (child.tag == "tspan") text.append(child.text) else children.add(child)
                    }
                    else -> {
                        val e = s.indexOf('<', i).let { if (it < 0) s.length else it }
                        text.append(unescape(s.substring(i, e)))
                        i = e
                    }
                }
            }
        }

        private fun unescape(t: String) = t.replace("&lt;", "<").replace("&gt;", ">")
            .replace("&quot;", "\"").replace("&apos;", "'").replace("&#160;", "\u00A0").replace("&amp;", "&")

        /** style="fill:red;stroke:blue" → ویژگی‌های جدا (ویژگی صریح اولویت ندارد؛ style برنده است، مثل مرورگر). */
        private fun styleMerged(a: LinkedHashMap<String, String>): Map<String, String> {
            val st = a["style"] ?: return a
            st.split(';').forEach { kv ->
                val k = kv.substringBefore(':', "").trim()
                val v = kv.substringAfter(':', "").trim()
                if (k.isNotEmpty() && v.isNotEmpty()) a[k] = v
            }
            return a
        }
    }
}
