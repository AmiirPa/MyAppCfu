package preview

import ir.konkur.planner.art.*
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

object NotifPreview {
    fun card(file: File, dark: Boolean, align: String, title: String, body: String, buttons: List<Pair<String, Int>>, timer: String?, font: String = "vazirmatn") {
        val dp = 2.625f
        val look = Look.resolve(ArtStyle(align = align, font = font), dark, "vazirmatn", A1, A2, STATUS)
        val W = (380 * dp).toInt()
        val H = (NotifArt.mockHeight(body, buttons.isNotEmpty()) * dp).toInt()
        val img = BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB)
        NotifArt.drawMock(Java2DGfx(img, look.family), dp, dark, look, null, title, body, buttons, timer, A1)
        ImageIO.write(img, "png", file)
    }
    fun all(out: File) {
        val btn = listOf("خواندم" to STATUS[0], "ناقص" to STATUS[1], "نخواندم" to STATUS[2])
        card(File(out, "notif_start_dark.png"), true, "right", "الان شروع اقتصاد", "مرور درس ۱ و ۲ • خواندن درس ۳ • ۵۰ دقیقه",
            listOf("شروع زمان‌سنج" to A1, "۵ دقیقه بعد" to 0xFF6B7280.toInt(), "نخواندم" to STATUS[2]), null)
        card(File(out, "notif_end_light.png"), false, "right", "پایان اقتصاد", "حالا ۱۵ دقیقه استراحت • بعدی عربی", btn, null)
        card(File(out, "notif_running_center_dark.png"), true, "center", "در حال مطالعه: عربی", "قواعد درس ۲ • ۱۵ تست", listOf("توقف" to 0xFF6B7280.toInt()) + btn, "۳۴:۱۲")
        card(File(out, "notif_quote_left_light.png"), false, "left", "حدیث", "دانش، گنجی است که هرگز تمام نمی‌شود\n— نهج‌البلاغه", emptyList(), null, "sahel")
        card(File(out, "notif_night_dark.png"), true, "right", "فردا پنج‌شنبه است؛ برنامه‌ی ۹ ساعته‌ات آماده است", "شروع ۸:۰۰ • ریاضی • عربی • اقتصاد • روان‌شناسی", emptyList(), null)
    }
}
