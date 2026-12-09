package preview

import ir.konkur.planner.art.*
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

val STATUS = intArrayOf(0xFF2BB673.toInt(), 0xFFF2A93B.toInt(), 0xFFE5484D.toInt(), 0xFF5B6CF0.toInt())
const val A1 = 0xFF5B6CF0.toInt(); const val A2 = 0xFF8E5CF0.toInt()

fun sample(): WData {
    val sub = listOf(0xFF5C6BC0.toInt(), 0xFFE57373.toInt(), 0xFF26A69A.toInt(), 0xFFFFB74D.toInt(), 0xFF42A5F5.toInt())
    val rows = listOf(
        WRow("۱۵:۴۵ تا ۱۶:۳۵", "ریاضی و آمار", "فیلم درس ۱ و تمرین", sub[0], 1),
        WRow("۱۶:۵۰ تا ۱۷:۴۰", "عربی", "قواعد درس ۲ و ۱۵ تست", sub[1], 2),
        WRow("۱۸:۰۵ تا ۱۸:۵۵", "اقتصاد", "مرور درس ۱ و ۲، درس ۳", sub[2], 4, true),
        WRow("۱۹:۱۰ تا ۲۰:۰۰", "روان‌شناسی", "خواندن درس ۴ و ۲۰ تست", sub[3], 0),
        WRow("۲۱:۰۰ تا ۲۱:۲۰", "مرور شبانه", "مرور کارهای امروز", sub[4], 0))
    val wd = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
    val fa = "۰۱۲۳۴۵۶۷۸۹"
    fun f(n: Int) = n.toString().map { fa[it - '0'] }.joinToString("")
    val cells = (1..30).map { WCell(f(it), listOf(0.9f, 0.5f, 0.2f, 1f, 0.85f)[it % 5], it == 8, it % 7 == 0, it < 8) }
    return WData(true, "شنبه ۸ آذر ۱۴۰۵", "۸ آذر", "پایه — دور اول", "۱۸:۲۰", "۲۴۵", rows,
        nextTitle = "اقتصاد", nextRange = "۱۸:۰۵ تا ۱۸:۵۵ • ۵۰ دقیقه", nextLeft = "۱۵ دقیقه دیگر", nextRunning = false,
        nextDetail = "مرور درس ۱ و ۲ با ۱۰ تست، بعد خواندن درس ۳ (صفحه ۲۱ تا ۲۸)", nextColor = sub[2],
        ringFrac = 0.62f, ringPct = "۶۲٪", ringSub = "۲ ساعت و ۱۰ دقیقه از ۳ ساعت و ۳۰ دقیقه",
        week = (0..6).map { WBar(wd[it], 180 + it * 20, listOf(150, 200, 90, 210, 160, 230, 70)[it], it == 6) }, weekTotal = "۱۸ ساعت",
        quickTitle = "اقتصاد", quickRange = "۱۸:۰۵ تا ۱۸:۵۵",
        reviews = listOf("مرور اقتصاد درس ۱ و ۲", "مرور عربی درس ۱", "مرور منطق درس ۳", "مرور لغت انگلیسی"), reviewsCount = "۴",
        testsPlanned = "۶۵", testsFrac = 0.4f, correct = "۱۸", wrong = "۶", blank = "۲",
        streak = "۱۲", best = "۱۹", monthTitle = "آذر ۱۴۰۵", weekdays = wd, monthOffset = 6, cells = cells,
        quoteText = "و هر کس از خدا پروا کند، خدا برای او راه بیرون‌شدنی قرار می‌دهد.", quoteArabic = "وَمَن یَتَّقِ اللَّهَ یَجْعَل لَّهُ مَخْرَجًا",
        quoteSource = "سوره طلاق، آیه ۲", quoteType = "آیه")
}

fun render(kind: WKindArt, wDp: Int, hDp: Int, dp: Float, dark: Boolean, style: ArtStyle = ArtStyle()): BufferedImage {
    val img = BufferedImage((wDp * dp).toInt(), (hDp * dp).toInt(), BufferedImage.TYPE_INT_ARGB)
    val look = Look.resolve(style, dark, "vazirmatn", A1, A2, STATUS)
    val g = Java2DGfx(img, look.family)
    WidgetArt.draw(g, kind, sample(), look, dp)
    return img
}

val SIZES = mapOf(
    WKindArt.SCHEDULE to (320 to 250), WKindArt.NEXT to (320 to 170), WKindArt.CLOCK to (320 to 170), WKindArt.RING to (160 to 170),
    WKindArt.WEEK to (320 to 170), WKindArt.QUICK to (320 to 170), WKindArt.REVIEWS to (240 to 170), WKindArt.TESTS to (240 to 170),
    WKindArt.STREAK to (160 to 170), WKindArt.MONTH to (320 to 250), WKindArt.QUOTE to (320 to 200))

fun main(args: Array<String>) {
    val out = File(args.getOrElse(0) { "/workspace/konkur/dist/previews" }); out.mkdirs()
    val res = args.getOrNull(1)?.let { File(it) }
    for ((k, sz) in SIZES) {
        ImageIO.write(render(k, sz.first, sz.second, 2.625f, true), "png", File(out, "widget_${k.name.lowercase()}_dark.png"))
        ImageIO.write(render(k, sz.first, sz.second, 2.625f, false), "png", File(out, "widget_${k.name.lowercase()}_light.png"))
        res?.let { r -> r.mkdirs(); ImageIO.write(render(k, sz.first, sz.second, 1.5f, true), "png", File(r, "wprev_${k.name.lowercase()}.png")) }
    }
    // small sizes to check responsiveness
    ImageIO.write(render(WKindArt.SCHEDULE, 170, 120, 2.625f, true), "png", File(out, "widget_schedule_small.png"))
    ImageIO.write(render(WKindArt.NEXT, 170, 120, 2.625f, false), "png", File(out, "widget_next_small.png"))
    ImageIO.write(render(WKindArt.QUOTE, 320, 200, 2.625f, false, ArtStyle(align = "center", font = "sahel")), "png", File(out, "widget_quote_center_sahel.png"))
    NotifPreview.all(out)
    println("done")
}
