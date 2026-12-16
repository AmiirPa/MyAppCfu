package com.example.ui.learn

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser

/*
 * آدمک‌های برداری صیغه‌ها (کشیدهٔ خود برنامه، بدون فایل بیرونی/مجوز):
 *  • مرد آبی: سر و صورت، موی کوتاه، گوش، گردن با یقهٔ هفت، شانه و بالاتنه، شلوار و کفش.
 *  • زن صورتی: روسری که دور صورت را قاب می‌گیرد و روی شانه می‌افتد، مانتوی بلند با خط جلو و آستین، کفش.
 * جعبهٔ هر آدمک ۱۰۰×۱۵۰ واحد است و همان مسیرهای SVG در پیش‌نمایش (tools/pictograms/figs.svg) هستند.
 * بی‌حرکت (هیچ انیمیشنی ندارد).
 */
internal class FigPart(val color: Color, val d: String, val stroke: Boolean = false) {
    val path: Path by lazy(LazyThreadSafetyMode.PUBLICATION) { PathParser().parsePathString(d).toPath() }
}

internal object PersonFigures {
    const val BOX_W = 100f
    const val BOX_H = 150f
    private const val STROKE_W = 2.6f

    val man: List<FigPart> = listOf(
        FigPart(Color(0xFF2B6CB0), "M33,44 C36,40 42,38 50,38 C58,38 64,40 67,44 C74,48 77,55 77,63 L77,92 C77,96 74,98 71,98 L69,98 L69,140 C69,144 66,146 62,146 L54,146 L52,98 L48,98 L46,146 L38,146 C34,146 31,144 31,140 L31,98 L29,98 C26,98 23,96 23,92 L23,63 C23,55 26,48 33,44 Z", stroke = false), // body
        FigPart(Color(0xFF1F4F86), "M33,96 L67,96 L68,140 C68,144 66,146 62,146 L54,146 L51.5,104 L48.5,104 L46,146 L38,146 C34,146 32,144 32,140 Z", stroke = false), // trousers
        FigPart(Color(0xFF0F2E52), "M37,142 L46.5,142 L46.5,147 C46.5,148 45.8,148.5 45,148.5 L35.5,148.5 C33.8,148.5 33.8,146.5 37,142 Z M53.5,142 L63,142 C66.2,146.5 66.2,148.5 64.5,148.5 L55,148.5 C54.2,148.5 53.5,148 53.5,147 Z", stroke = false), // shoes
        FigPart(Color(0xFF24598F), "M31,60 L31,95", stroke = true), // armL
        FigPart(Color(0xFF24598F), "M69,60 L69,95", stroke = true), // armR
        FigPart(Color(0xFFF2CDB6), "M45,30 L55,30 L55,41 L50,47 L45,41 Z", stroke = false), // neck
        FigPart(Color(0xFFF2CDB6), "M34.5,19.5 a3,3.6 0 1,0 6,0 a3,3.6 0 1,0 -6,0 Z M59.5,19.5 a3,3.6 0 1,0 6,0 a3,3.6 0 1,0 -6,0 Z", stroke = false), // ears
        FigPart(Color(0xFFFCE3D4), "M50,4 C58,4 63,10 63,18 C63,27 57,33 50,33 C43,33 37,27 37,18 C37,10 42,4 50,4 Z", stroke = false), // face
        FigPart(Color(0xFF163D69), "M37,18 C35,8 41,2 50,2 C59.5,2 65.5,8 63,18 C62,14.5 60.5,12 57.5,11 C55,12.8 51.5,13 48.5,11.6 C45.5,13.4 41.5,13 39.8,12.4 C38.5,14 37.6,16 37,18 Z", stroke = false), // hair
        FigPart(Color(0xFFFCE3D4), "M23,96 a4.5,4.5 0 1,0 9,0 a4.5,4.5 0 1,0 -9,0 Z", stroke = false), // hand1
        FigPart(Color(0xFFFCE3D4), "M68,96 a4.5,4.5 0 1,0 9,0 a4.5,4.5 0 1,0 -9,0 Z", stroke = false), // hand2
    )

    val woman: List<FigPart> = listOf(
        FigPart(Color(0xFFC2456A), "M31,46 C34,42 41,40 50,40 C59,40 66,42 69,46 C75,50 77,57 77,64 L79,132 C79,135 77,137 74,137 L26,137 C23,137 21,135 21,132 L23,64 C23,57 25,50 31,46 Z", stroke = false), // coat
        FigPart(Color(0xFF5B2238), "M38,136 L46,136 L46,145 C46,146 45,147 44,147 L37,147 C36,147 35,146 35.5,145 Z M54,136 L62,136 L64.5,145 C65,146 64,147 63,147 L56,147 C55,147 54,146 54,145 Z", stroke = false), // legs
        FigPart(Color(0xFFA8385A), "M30,60 L28.5,98", stroke = true), // sleeveL
        FigPart(Color(0xFFA8385A), "M70,60 L71.5,98", stroke = true), // sleeveR
        FigPart(Color(0xFFA8385A), "M50,56 L50,135", stroke = true), // front
        FigPart(Color(0xFF9E2F52), "M50,1.5 C61,1.5 68,10 68,21 C68,30 66,36 71,46 C64,52 58,56 50,58 C42,56 36,52 29,46 C34,36 32,30 32,21 C32,10 39,1.5 50,1.5 Z", stroke = false), // hijab
        FigPart(Color(0xFFFCE3D4), "M50,8.5 C56.5,8.5 60,13.5 60,20.5 C60,28 55.5,33.5 50,33.5 C44.5,33.5 40,28 40,20.5 C40,13.5 43.5,8.5 50,8.5 Z", stroke = false), // face
        FigPart(Color(0xFFFCE3D4), "M24.5,101 a4.2,4.2 0 1,0 8.4,0 a4.2,4.2 0 1,0 -8.4,0 Z", stroke = false), // hand1
        FigPart(Color(0xFFFCE3D4), "M67.1,101 a4.2,4.2 0 1,0 8.4,0 a4.2,4.2 0 1,0 -8.4,0 Z", stroke = false), // hand2
    )

    /** یک آدمک در جعبهٔ [left]،[top] به پهنای [width] (ارتفاع = ۱٫۵ برابر). */
    fun DrawScope.drawFigure(parts: List<FigPart>, left: Float, top: Float, width: Float) {
        val s = width / BOX_W
        translate(left, top) {
            scale(s, s, pivot = Offset.Zero) {
                for (p in parts) {
                    if (p.stroke) drawPath(p.path, p.color, style = Stroke(width = STROKE_W, cap = StrokeCap.Round))
                    else drawPath(p.path, p.color)
                }
            }
        }
    }
}
