package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.border
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.SubjectCatalog

/**
 * مجموعهٔ غنی آیکون‌های برداری (SVG / ImageVector) اختصاصی برنامه برای دروس تخصصی، عمومی، نهایی،
 * ابزارهای مطالعه، بخش‌های درسنامه، تب‌ها و پروفایل کاربری.
 */
object CalmSvgIcons {

    private fun svgBuilder(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()

    private fun ImageVector.Builder.filledPath(pathData: ImageVector.Builder.() -> Unit) =
        pathData()

    // ─── ۱. آیکون‌های دسته‌بندی اصلی دروس (تخصصی، عمومی، نهایی، فرهنگیان، پایه) ───

    /** دروس تخصصی: کلاه فارغ‌التحصیلی و نشان علمی */
    val CategorySpecialized: ImageVector by lazy {
        svgBuilder("CategorySpecialized") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f)
                lineTo(1f, 9f)
                lineTo(12f, 15f)
                lineTo(21f, 10.09f)
                verticalLineTo(17f)
                horizontalLineTo(23f)
                verticalLineTo(9f)
                lineTo(12f, 3f)
                close()
                moveTo(5f, 13.18f)
                verticalLineTo(17.18f)
                lineTo(12f, 21f)
                lineTo(19f, 17.18f)
                verticalLineTo(13.18f)
                lineTo(12f, 17f)
                lineTo(5f, 13.18f)
                close()
            }
        }
    }

    /** دروس عمومی: کتاب باز دوبرگی همراه با نشانک ستاره‌دار */
    val CategoryGeneral: ImageVector by lazy {
        svgBuilder("CategoryGeneral") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(21f, 5f)
                curveTo(19.89f, 4.65f, 18.67f, 4.5f, 17.5f, 4.5f)
                curveTo(15.55f, 4.5f, 13.45f, 4.9f, 12f, 6f)
                curveTo(10.55f, 4.9f, 8.45f, 4.5f, 6.5f, 4.5f)
                curveTo(4.55f, 4.5f, 2.45f, 4.9f, 1f, 6f)
                verticalLineTo(20.65f)
                curveTo(1f, 20.9f, 1.25f, 21.15f, 1.5f, 21.15f)
                curveTo(1.6f, 21.15f, 1.65f, 21.1f, 1.75f, 21.1f)
                curveTo(3.1f, 20.45f, 5.05f, 20f, 6.5f, 20f)
                curveTo(8.45f, 20f, 10.55f, 20.4f, 12f, 21.5f)
                curveTo(13.35f, 20.65f, 15.8f, 20f, 17.5f, 20f)
                curveTo(19.15f, 20f, 20.85f, 20.3f, 22.25f, 21.05f)
                curveTo(22.35f, 21.1f, 22.4f, 21.1f, 22.5f, 21.1f)
                curveTo(22.75f, 21.1f, 23f, 20.85f, 23f, 20.6f)
                verticalLineTo(6f)
                curveTo(22.4f, 5.55f, 21.75f, 5.25f, 21f, 5f)
                close()
                moveTo(21f, 18.5f)
                curveTo(19.9f, 18.15f, 18.7f, 18f, 17.5f, 18f)
                curveTo(15.8f, 18f, 13.35f, 18.65f, 12f, 19.5f)
                verticalLineTo(8f)
                curveTo(13.35f, 7.15f, 15.8f, 6.5f, 17.5f, 6.5f)
                curveTo(18.7f, 6.5f, 19.9f, 6.65f, 21f, 7f)
                verticalLineTo(18.5f)
                close()
            }
        }
    }

    /** دروس نهایی: برگهٔ رسمی امتحان نهایی با تیک نمرهٔ ۲۰ */
    val CategoryFinalExam: ImageVector by lazy {
        svgBuilder("CategoryFinalExam") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(14f, 2f)
                horizontalLineTo(6f)
                curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f)
                verticalLineTo(20f)
                curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
                horizontalLineTo(18f)
                curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
                verticalLineTo(8f)
                lineTo(14f, 2f)
                close()
                moveTo(18f, 20f)
                horizontalLineTo(6f)
                verticalLineTo(4f)
                horizontalLineTo(13f)
                verticalLineTo(9f)
                horizontalLineTo(18f)
                verticalLineTo(20f)
                close()
                moveTo(10.95f, 18.46f)
                lineTo(7.4f, 14.91f)
                lineTo(8.81f, 13.5f)
                lineTo(10.95f, 15.63f)
                lineTo(15.19f, 11.39f)
                lineTo(16.6f, 12.8f)
                lineTo(10.95f, 18.46f)
                close()
            }
        }
    }

    /** منابع فرهنگیان: سردر دانشگاه و ستارهٔ معلمی */
    val CategoryFarhangian: ImageVector by lazy {
        svgBuilder("CategoryFarhangian") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                lineTo(2f, 7f)
                verticalLineTo(9f)
                horizontalLineTo(22f)
                verticalLineTo(7f)
                lineTo(12f, 2f)
                close()
                moveTo(4f, 11f)
                verticalLineTo(17f)
                horizontalLineTo(7f)
                verticalLineTo(11f)
                horizontalLineTo(4f)
                close()
                moveTo(10.5f, 11f)
                verticalLineTo(17f)
                horizontalLineTo(13.5f)
                verticalLineTo(11f)
                horizontalLineTo(10.5f)
                close()
                moveTo(17f, 11f)
                verticalLineTo(17f)
                horizontalLineTo(20f)
                verticalLineTo(11f)
                horizontalLineTo(17f)
                close()
                moveTo(2f, 19f)
                verticalLineTo(21f)
                horizontalLineTo(22f)
                verticalLineTo(19f)
                horizontalLineTo(2f)
                close()
            }
        }
    }

    /** پایه و پیش‌نیاز: جوانهٔ رشد و پله‌های یادگیری */
    val CategoryFoundation: ImageVector by lazy {
        svgBuilder("CategoryFoundation") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(17f, 8f)
                curveTo(8f, 10f, 5.9f, 16.17f, 3.82f, 21.34f)
                lineTo(5.71f, 22f)
                lineTo(6.66f, 19.7f)
                curveTo(7.14f, 19.87f, 7.64f, 20f, 8f, 20f)
                curveTo(19f, 20f, 22f, 3f, 22f, 3f)
                curveTo(21f, 5f, 14f, 5.25f, 9f, 6.25f)
                curveTo(4f, 7.25f, 2f, 11.5f, 2f, 13.5f)
                curveTo(2f, 15.5f, 3.75f, 17.25f, 3.75f, 17.25f)
                curveTo(7f, 8f, 17f, 8f, 17f, 8f)
                close()
            }
        }
    }

    /** همهٔ دروس: شبکهٔ چهارخانه‌ای منظم */
    val CategoryAllGrid: ImageVector by lazy {
        svgBuilder("CategoryAllGrid") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 3f)
                horizontalLineTo(11f)
                verticalLineTo(11f)
                horizontalLineTo(3f)
                verticalLineTo(3f)
                close()
                moveTo(13f, 3f)
                horizontalLineTo(21f)
                verticalLineTo(11f)
                horizontalLineTo(13f)
                verticalLineTo(3f)
                close()
                moveTo(3f, 13f)
                horizontalLineTo(11f)
                verticalLineTo(21f)
                horizontalLineTo(3f)
                verticalLineTo(13f)
                close()
                moveTo(13f, 13f)
                horizontalLineTo(21f)
                verticalLineTo(21f)
                horizontalLineTo(13f)
                verticalLineTo(13f)
                close()
            }
        }
    }

    // ─── ۲. آیکون‌های SVG اختصاصی تک‌تک دروس ───

    /** ریاضی و آمار: نمودار تابع و نماد سیگما */
    val SubjectMath: ImageVector by lazy {
        svgBuilder("SubjectMath") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18f, 4f)
                horizontalLineTo(6f)
                verticalLineTo(6f)
                lineTo(12.5f, 12f)
                lineTo(6f, 18f)
                verticalLineTo(20f)
                horizontalLineTo(18f)
                verticalLineTo(17f)
                horizontalLineTo(11f)
                lineTo(16f, 12f)
                lineTo(11f, 7f)
                horizontalLineTo(18f)
                verticalLineTo(4f)
                close()
            }
        }
    }

    /** اقتصاد: نمودار رشد و تعادل عرضه و تقاضا */
    val SubjectEconomics: ImageVector by lazy {
        svgBuilder("SubjectEconomics") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(16f, 6f)
                lineTo(18.29f, 8.29f)
                lineTo(13.41f, 13.17f)
                lineTo(9.41f, 9.17f)
                lineTo(2f, 16.59f)
                lineTo(3.41f, 18f)
                lineTo(9.41f, 12f)
                lineTo(13.41f, 16f)
                lineTo(19.71f, 9.71f)
                lineTo(22f, 12f)
                verticalLineTo(6f)
                horizontalLineTo(16f)
                close()
                moveTo(3f, 20f)
                horizontalLineTo(21f)
                verticalLineTo(22f)
                horizontalLineTo(3f)
                verticalLineTo(20f)
                close()
            }
        }
    }

    /** علوم و فنون ادبی: سرقلم ادیبانه و قوس وزن عروضی */
    val SubjectFonoon: ImageVector by lazy {
        svgBuilder("SubjectFonoon") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                lineTo(6.5f, 11f)
                lineTo(9f, 17f)
                horizontalLineTo(15f)
                lineTo(17.5f, 11f)
                lineTo(12f, 2f)
                close()
                moveTo(12f, 6.2f)
                lineTo(14.6f, 10.6f)
                lineTo(13.5f, 13.5f)
                horizontalLineTo(10.5f)
                lineTo(9.4f, 10.6f)
                lineTo(12f, 6.2f)
                close()
                moveTo(12f, 10f)
                curveTo(11.17f, 10f, 10.5f, 10.67f, 10.5f, 11.5f)
                curveTo(10.5f, 12.33f, 11.17f, 13f, 12f, 13f)
                curveTo(12.83f, 13f, 13.5f, 12.33f, 13.5f, 11.5f)
                curveTo(13.5f, 10.67f, 12.83f, 10f, 12f, 10f)
                close()
                moveTo(7f, 19f)
                horizontalLineTo(17f)
                verticalLineTo(21f)
                horizontalLineTo(7f)
                verticalLineTo(19f)
                close()
            }
        }
    }

    /** عربی: طاق محرابی و کتاب زبان قرآن */
    val SubjectArabic: ImageVector by lazy {
        svgBuilder("SubjectArabic") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                curveTo(7.58f, 2f, 4f, 5.58f, 4f, 10f)
                verticalLineTo(21f)
                horizontalLineTo(20f)
                verticalLineTo(10f)
                curveTo(20f, 5.58f, 16.42f, 2f, 12f, 2f)
                close()
                moveTo(18f, 19f)
                horizontalLineTo(6f)
                verticalLineTo(10f)
                curveTo(6f, 6.69f, 8.69f, 4f, 12f, 4f)
                curveTo(15.31f, 4f, 18f, 6.69f, 18f, 10f)
                verticalLineTo(19f)
                close()
                moveTo(12f, 7f)
                lineTo(9.5f, 12f)
                horizontalLineTo(14.5f)
                lineTo(12f, 7f)
                close()
                moveTo(8f, 15f)
                horizontalLineTo(16f)
                verticalLineTo(17f)
                horizontalLineTo(8f)
                verticalLineTo(15f)
                close()
            }
        }
    }

    /** تاریخ: ساعت شنی زمان و میراث تمدن */
    val SubjectHistory: ImageVector by lazy {
        svgBuilder("SubjectHistory") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 2f)
                verticalLineTo(8f)
                horizontalLineTo(6.01f)
                lineTo(6f, 8.01f)
                lineTo(10f, 12f)
                lineTo(6f, 16f)
                lineTo(6.01f, 16.01f)
                horizontalLineTo(6f)
                verticalLineTo(22f)
                horizontalLineTo(18f)
                verticalLineTo(16.01f)
                horizontalLineTo(17.99f)
                lineTo(18f, 16f)
                lineTo(14f, 12f)
                lineTo(18f, 8.01f)
                lineTo(17.99f, 8f)
                horizontalLineTo(18f)
                verticalLineTo(2f)
                horizontalLineTo(6f)
                close()
                moveTo(16f, 16.5f)
                verticalLineTo(20f)
                horizontalLineTo(8f)
                verticalLineTo(16.5f)
                lineTo(12f, 12.5f)
                lineTo(16f, 16.5f)
                close()
                moveTo(12f, 11.5f)
                lineTo(8f, 7.5f)
                verticalLineTo(4f)
                horizontalLineTo(16f)
                verticalLineTo(7.5f)
                lineTo(12f, 11.5f)
                close()
            }
        }
    }

    /** جغرافیا: کرهٔ زمین با مدارها و نصف‌النهار */
    val SubjectGeography: ImageVector by lazy {
        svgBuilder("SubjectGeography") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
                moveTo(11f, 19.93f)
                curveTo(7.05f, 19.44f, 4f, 16.08f, 4f, 12f)
                curveTo(4f, 11.38f, 4.08f, 10.79f, 4.21f, 10.21f)
                lineTo(9f, 15f)
                verticalLineTo(16f)
                curveTo(9f, 17.1f, 9.9f, 18f, 11f, 18f)
                verticalLineTo(19.93f)
                close()
                moveTo(17.9f, 17.39f)
                curveTo(17.64f, 16.58f, 16.9f, 16f, 16f, 16f)
                horizontalLineTo(15f)
                verticalLineTo(13f)
                curveTo(15f, 12.45f, 14.55f, 12f, 14f, 12f)
                horizontalLineTo(8f)
                verticalLineTo(10f)
                horizontalLineTo(10f)
                curveTo(10.55f, 10f, 11f, 9.55f, 11f, 9f)
                verticalLineTo(7f)
                horizontalLineTo(13f)
                curveTo(14.1f, 7f, 15f, 6.1f, 15f, 5f)
                verticalLineTo(4.59f)
                curveTo(17.93f, 5.78f, 20f, 8.65f, 20f, 12f)
                curveTo(20f, 14.08f, 19.2f, 15.97f, 17.9f, 17.39f)
                close()
            }
        }
    }

    /** جامعه‌شناسی: شبکهٔ ارتباطی انسان‌ها و جامعه */
    val SubjectSociology: ImageVector by lazy {
        svgBuilder("SubjectSociology") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(16f, 11f)
                curveTo(17.66f, 11f, 18.99f, 9.66f, 18.99f, 8f)
                curveTo(18.99f, 6.34f, 17.66f, 5f, 16f, 5f)
                curveTo(14.34f, 5f, 13f, 6.34f, 13f, 8f)
                curveTo(13f, 9.66f, 14.34f, 11f, 16f, 11f)
                close()
                moveTo(8f, 11f)
                curveTo(9.66f, 11f, 10.99f, 9.66f, 10.99f, 8f)
                curveTo(10.99f, 6.34f, 9.66f, 5f, 8f, 5f)
                curveTo(6.34f, 5f, 5f, 6.34f, 5f, 8f)
                curveTo(5f, 9.66f, 6.34f, 11f, 8f, 11f)
                close()
                moveTo(8f, 13f)
                curveTo(5.67f, 13f, 1f, 14.17f, 1f, 16.5f)
                verticalLineTo(19f)
                horizontalLineTo(15f)
                verticalLineTo(16.5f)
                curveTo(15f, 14.17f, 10.33f, 13f, 8f, 13f)
                close()
                moveTo(16f, 13f)
                curveTo(15.71f, 13f, 15.38f, 13.02f, 15.03f, 13.05f)
                curveTo(16.19f, 13.89f, 17f, 15.02f, 17f, 16.5f)
                verticalLineTo(19f)
                horizontalLineTo(23f)
                verticalLineTo(16.5f)
                curveTo(23f, 14.17f, 18.33f, 13f, 16f, 13f)
                close()
            }
        }
    }

    /** فلسفه و منطق: ترازوی استدلال منطقی و حکمت */
    val SubjectPhilosophy: ImageVector by lazy {
        svgBuilder("SubjectPhilosophy") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(13f, 7.83f)
                curveTo(13.85f, 7.5f, 14.5f, 6.85f, 14.83f, 6f)
                horizontalLineTo(18f)
                lineTo(15f, 13f)
                curveTo(15f, 14.66f, 16.57f, 16f, 18.5f, 16f)
                curveTo(20.43f, 16f, 22f, 14.66f, 22f, 13f)
                lineTo(19f, 6f)
                horizontalLineTo(21f)
                verticalLineTo(4f)
                horizontalLineTo(14.83f)
                curveTo(14.42f, 2.83f, 13.31f, 2f, 12f, 2f)
                curveTo(10.69f, 2f, 9.58f, 2.83f, 9.17f, 4f)
                horizontalLineTo(3f)
                verticalLineTo(6f)
                horizontalLineTo(5f)
                lineTo(2f, 13f)
                curveTo(2f, 14.66f, 3.57f, 16f, 5.5f, 16f)
                curveTo(7.43f, 16f, 9f, 14.66f, 9f, 13f)
                lineTo(6f, 6f)
                horizontalLineTo(9.17f)
                curveTo(9.5f, 6.85f, 10.15f, 7.5f, 11f, 7.83f)
                verticalLineTo(19f)
                horizontalLineTo(5f)
                verticalLineTo(21f)
                horizontalLineTo(19f)
                verticalLineTo(19f)
                horizontalLineTo(13f)
                verticalLineTo(7.83f)
                close()
            }
        }
    }

    /** روان‌شناسی: ذهن و شناخت */
    val SubjectPsychology: ImageVector by lazy {
        svgBuilder("SubjectPsychology") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                curveTo(7.58f, 2f, 4f, 5.58f, 4f, 10f)
                curveTo(4f, 12.78f, 5.42f, 15.23f, 7.58f, 16.66f)
                lineTo(7.5f, 20f)
                horizontalLineTo(15.5f)
                verticalLineTo(18f)
                horizontalLineTo(17f)
                curveTo(18.1f, 18f, 19f, 17.1f, 19f, 16f)
                verticalLineTo(13.5f)
                lineTo(21f, 11.5f)
                lineTo(19f, 9.5f)
                curveTo(18.74f, 5.31f, 15.26f, 2f, 12f, 2f)
                close()
                moveTo(12f, 6f)
                curveTo(14.21f, 6f, 16f, 7.79f, 16f, 10f)
                curveTo(16f, 12.21f, 14.21f, 14f, 12f, 14f)
                curveTo(9.79f, 14f, 8f, 12.21f, 8f, 10f)
                curveTo(8f, 7.79f, 9.79f, 6f, 12f, 6f)
                close()
            }
        }
    }

    /** فارسی: کتاب ادب و پر نگارش */
    val SubjectFarsi: ImageVector by lazy {
        svgBuilder("SubjectFarsi") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18f, 2f)
                horizontalLineTo(6f)
                curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f)
                verticalLineTo(20f)
                curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
                horizontalLineTo(18f)
                curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
                verticalLineTo(4f)
                curveTo(20f, 2.9f, 19.1f, 2f, 18f, 2f)
                close()
                moveTo(6f, 4f)
                horizontalLineTo(11f)
                verticalLineTo(12f)
                lineTo(8.5f, 10.5f)
                lineTo(6f, 12f)
                verticalLineTo(4f)
                close()
                moveTo(16f, 18f)
                horizontalLineTo(8f)
                verticalLineTo(16f)
                horizontalLineTo(16f)
                verticalLineTo(18f)
                close()
            }
        }
    }

    /** دین و زندگی: ستارهٔ هشت‌پر اسلامی و معرفت */
    val SubjectDini: ImageVector by lazy {
        svgBuilder("SubjectDini") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 1.5f)
                lineTo(15.09f, 4.91f)
                lineTo(19.5f, 4.5f)
                lineTo(19.09f, 8.91f)
                lineTo(22.5f, 12f)
                lineTo(19.09f, 15.09f)
                lineTo(19.5f, 19.5f)
                lineTo(15.09f, 19.09f)
                lineTo(12f, 22.5f)
                lineTo(8.91f, 19.09f)
                lineTo(4.5f, 19.5f)
                lineTo(4.91f, 15.09f)
                lineTo(1.5f, 12f)
                lineTo(4.91f, 8.91f)
                lineTo(4.5f, 4.5f)
                lineTo(8.91f, 4.91f)
                lineTo(12f, 1.5f)
                close()
                moveTo(12f, 7.5f)
                curveTo(9.51f, 7.5f, 7.5f, 9.51f, 7.5f, 12f)
                curveTo(7.5f, 14.49f, 9.51f, 16.5f, 12f, 16.5f)
                curveTo(14.49f, 16.5f, 16.5f, 14.49f, 16.5f, 12f)
                curveTo(16.5f, 9.51f, 14.49f, 7.5f, 12f, 7.5f)
                close()
            }
        }
    }

    /** قرآن: کتاب آسمانی و آیات نورانی */
    val SubjectQuran: ImageVector by lazy {
        svgBuilder("SubjectQuran") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18.2f, 3.01f)
                curveTo(16.75f, 2.57f, 15.04f, 3f, 13.5f, 3.94f)
                curveTo(11.96f, 3f, 10.25f, 2.57f, 8.8f, 3.01f)
                curveTo(6.86f, 3.6f, 5.5f, 5.41f, 5.5f, 7.5f)
                verticalLineTo(20.5f)
                curveTo(5.5f, 20.78f, 5.72f, 21f, 6f, 21f)
                curveTo(6.08f, 21f, 6.16f, 20.98f, 6.24f, 20.95f)
                curveTo(7.94f, 20.43f, 9.85f, 20.75f, 11.45f, 21.68f)
                curveTo(12.44f, 22.25f, 13.56f, 22.25f, 14.55f, 21.68f)
                curveTo(16.15f, 20.75f, 18.06f, 20.43f, 19.76f, 20.95f)
                curveTo(19.84f, 20.98f, 19.92f, 21f, 20f, 21f)
                curveTo(20.28f, 21f, 20.5f, 20.78f, 20.5f, 20.5f)
                verticalLineTo(7.5f)
                curveTo(20.5f, 5.41f, 19.14f, 3.6f, 18.2f, 3.01f)
                close()
                moveTo(12f, 5.5f)
                curveTo(13.38f, 4.6f, 15.12f, 4.25f, 16.5f, 4.7f)
                verticalLineTo(18.82f)
                curveTo(15.19f, 18.21f, 13.62f, 18.01f, 12f, 18.45f)
                verticalLineTo(5.5f)
                close()
            }
        }
    }

    /** تسبیح و دعا: مهره‌های ذکر و عبادت */
    val SubjectTasbih: ImageVector by lazy {
        svgBuilder("SubjectTasbih") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
                moveTo(12f, 4f)
                curveTo(14.21f, 4f, 16.12f, 5.09f, 17.31f, 6.78f)
                lineTo(15.22f, 8.87f)
                curveTo(14.47f, 8.32f, 13.56f, 8f, 12.58f, 8f)
                curveTo(9.58f, 8f, 7.17f, 10.42f, 7.17f, 13.42f)
                curveTo(7.17f, 14.82f, 7.71f, 16.08f, 8.6f, 17.03f)
                lineTo(7.03f, 18.6f)
                curveTo(5.79f, 17.15f, 5f, 15.28f, 5f, 13.22f)
                curveTo(5f, 9.24f, 8.24f, 6f, 12.22f, 6f)
                curveTo(12.14f, 6f, 12.07f, 6f, 12f, 6f)
                curveTo(12f, 5.33f, 12f, 4.67f, 12f, 4f)
                close()
            }
        }
    }

    /** پیام‌های آسمان: پیام نور و هدایت */
    val SubjectPayam: ImageVector by lazy {
        svgBuilder("SubjectPayam") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                lineTo(15.09f, 8.26f)
                lineTo(22f, 9.27f)
                lineTo(17f, 14.14f)
                lineTo(18.18f, 21.02f)
                lineTo(12f, 17.77f)
                lineTo(5.82f, 21.02f)
                lineTo(7f, 14.14f)
                lineTo(2f, 9.27f)
                lineTo(8.91f, 8.26f)
                lineTo(12f, 2f)
                close()
            }
        }
    }

    /** هدیه‌های آسمان: هدیه الهی و معنوی */
    val SubjectHedyeh: ImageVector by lazy {
        svgBuilder("SubjectHedyeh") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20f, 6f)
                horizontalLineTo(16.83f)
                curveTo(17.4f, 4.92f, 17.75f, 3.7f, 17.75f, 2.5f)
                curveTo(17.75f, 1.12f, 16.63f, 0f, 15.25f, 0f)
                curveTo(13.91f, 0f, 12.75f, 1.05f, 12.38f, 2.38f)
                lineTo(12f, 3.84f)
                lineTo(11.62f, 2.38f)
                curveTo(11.25f, 1.05f, 10.09f, 0f, 8.75f, 0f)
                curveTo(7.37f, 0f, 6.25f, 1.12f, 6.25f, 2.5f)
                curveTo(6.25f, 3.7f, 6.6f, 4.92f, 7.17f, 6f)
                horizontalLineTo(4f)
                curveTo(2.9f, 6f, 2f, 6.9f, 2f, 8f)
                verticalLineTo(10f)
                curveTo(2f, 10.55f, 2.45f, 11f, 3f, 11f)
                horizontalLineTo(4f)
                verticalLineTo(20f)
                curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
                horizontalLineTo(18f)
                curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
                verticalLineTo(11f)
                horizontalLineTo(21f)
                curveTo(21.55f, 11f, 22f, 10.55f, 22f, 10f)
                verticalLineTo(8f)
                curveTo(22f, 6.9f, 21.1f, 6f, 20f, 6f)
                close()
                moveTo(8.75f, 2f)
                curveTo(9.16f, 2f, 9.5f, 2.34f, 9.5f, 2.75f)
                curveTo(9.5f, 3.16f, 9.16f, 3.5f, 8.75f, 3.5f)
                curveTo(8.34f, 3.5f, 8f, 3.16f, 8f, 2.75f)
                curveTo(8f, 2.34f, 8.34f, 2f, 8.75f, 2f)
                close()
                moveTo(15.25f, 2f)
                curveTo(15.66f, 2f, 16f, 2.34f, 16f, 2.75f)
                curveTo(16f, 3.16f, 15.66f, 3.5f, 15.25f, 3.5f)
                curveTo(14.84f, 3.5f, 14.5f, 3.16f, 14.5f, 2.75f)
                curveTo(14.5f, 2.34f, 14.84f, 2f, 15.25f, 2f)
                close()
                moveTo(18f, 20f)
                horizontalLineTo(6f)
                verticalLineTo(11f)
                horizontalLineTo(18f)
                verticalLineTo(20f)
                close()
            }
        }
    }

    /** زبان انگلیسی: گفت‌وگوی بین‌المللی و ترجمه */
    val SubjectEnglish: ImageVector by lazy {
        svgBuilder("SubjectEnglish") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.87f, 15.07f)
                lineTo(10.33f, 12.56f)
                lineTo(10.36f, 12.53f)
                curveTo(12.1f, 10.59f, 13.34f, 8.36f, 14.07f, 6f)
                horizontalLineTo(17f)
                verticalLineTo(4f)
                horizontalLineTo(10f)
                verticalLineTo(2f)
                horizontalLineTo(8f)
                verticalLineTo(4f)
                horizontalLineTo(1f)
                verticalLineTo(6f)
                horizontalLineTo(12.17f)
                curveTo(11.5f, 7.92f, 10.44f, 9.75f, 9f, 11.35f)
                curveTo(8.07f, 10.32f, 7.3f, 9.19f, 6.69f, 8f)
                horizontalLineTo(4.69f)
                curveTo(5.42f, 9.63f, 6.42f, 11.17f, 7.67f, 12.56f)
                lineTo(2.58f, 17.58f)
                lineTo(4f, 19f)
                lineTo(9f, 14f)
                lineTo(12.11f, 17.11f)
                lineTo(12.87f, 15.07f)
                close()
                moveTo(18.5f, 10f)
                horizontalLineTo(16.5f)
                lineTo(12f, 22f)
                horizontalLineTo(14f)
                lineTo(15.12f, 19f)
                horizontalLineTo(19.87f)
                lineTo(21f, 22f)
                horizontalLineTo(23f)
                lineTo(18.5f, 10f)
                close()
                moveTo(15.88f, 17f)
                lineTo(17.5f, 12.67f)
                lineTo(19.12f, 17f)
                horizontalLineTo(15.88f)
                close()
            }
        }
    }

    /** نگارش و انشا: قلم خلاق و طومار نگارش */
    val SubjectNegaresh: ImageVector by lazy {
        svgBuilder("SubjectNegaresh") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 17.25f)
                verticalLineTo(21f)
                horizontalLineTo(6.75f)
                lineTo(17.81f, 9.94f)
                lineTo(14.06f, 6.19f)
                lineTo(3f, 17.25f)
                close()
                moveTo(20.71f, 7.04f)
                curveTo(21.1f, 6.65f, 21.1f, 6.02f, 20.71f, 5.63f)
                lineTo(18.37f, 3.29f)
                curveTo(17.98f, 2.9f, 17.35f, 2.9f, 16.96f, 3.29f)
                lineTo(15.13f, 5.12f)
                lineTo(18.88f, 8.87f)
                lineTo(20.71f, 7.04f)
                close()
                moveTo(11f, 19f)
                horizontalLineTo(21f)
                verticalLineTo(21f)
                horizontalLineTo(11f)
                verticalLineTo(19f)
                close()
            }
        }
    }

    /** هویت اجتماعی ۱۲: سپر هویت و همبستگی ملی */
    val SubjectSocialIdentity: ImageVector by lazy {
        svgBuilder("SubjectSocialIdentity") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 1f)
                lineTo(3f, 5f)
                verticalLineTo(11f)
                curveTo(3f, 16.55f, 6.84f, 21.74f, 12f, 23f)
                curveTo(17.16f, 21.74f, 21f, 16.55f, 21f, 11f)
                verticalLineTo(5f)
                lineTo(12f, 1f)
                close()
                moveTo(12f, 7f)
                curveTo(13.66f, 7f, 15f, 8.34f, 15f, 10f)
                curveTo(15f, 11.66f, 13.66f, 13f, 12f, 13f)
                curveTo(10.34f, 13f, 9f, 11.66f, 9f, 10f)
                curveTo(9f, 8.34f, 10.34f, 7f, 12f, 7f)
                close()
                moveTo(18f, 17.5f)
                curveTo(16.5f, 19.2f, 14.37f, 20.4f, 12f, 20.9f)
                curveTo(9.63f, 20.4f, 7.5f, 19.2f, 6f, 17.5f)
                curveTo(6.05f, 15.5f, 10f, 14.4f, 12f, 14.4f)
                curveTo(14f, 14.4f, 17.95f, 15.5f, 18f, 17.5f)
                close()
            }
        }
    }

    /** سلامت و بهداشت ۱۲: قلب سلامت و ضربان حیات */
    val SubjectHealth: ImageVector by lazy {
        svgBuilder("SubjectHealth") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(16.5f, 3f)
                curveTo(14.76f, 3f, 13.09f, 3.81f, 12f, 5.09f)
                curveTo(10.91f, 3.81f, 9.24f, 3f, 7.5f, 3f)
                curveTo(4.42f, 3f, 2f, 5.42f, 2f, 8.5f)
                curveTo(2f, 12.28f, 5.4f, 15.36f, 10.55f, 20.04f)
                lineTo(12f, 21.35f)
                lineTo(13.45f, 20.03f)
                curveTo(18.6f, 15.36f, 22f, 12.28f, 22f, 8.5f)
                curveTo(22f, 5.42f, 19.58f, 3f, 16.5f, 3f)
                close()
                moveTo(13f, 14f)
                horizontalLineTo(11f)
                verticalLineTo(11f)
                horizontalLineTo(8f)
                verticalLineTo(9f)
                horizontalLineTo(11f)
                verticalLineTo(6f)
                horizontalLineTo(13f)
                verticalLineTo(9f)
                horizontalLineTo(16f)
                verticalLineTo(11f)
                horizontalLineTo(13f)
                verticalLineTo(14f)
                close()
            }
        }
    }

    /** رسانه، محیط زیست و خانواده: برگ طبیعت و موج ارتباطات */
    val SubjectMediaEnvironment: ImageVector by lazy {
        svgBuilder("SubjectMediaEnvironment") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f)
                lineTo(2f, 12f)
                horizontalLineTo(5f)
                verticalLineTo(20f)
                horizontalLineTo(19f)
                verticalLineTo(12f)
                horizontalLineTo(22f)
                lineTo(12f, 3f)
                close()
                moveTo(12f, 8.5f)
                curveTo(14.5f, 8.5f, 16f, 10.5f, 16f, 13f)
                curveTo(16f, 15.5f, 14f, 17f, 12f, 17f)
                curveTo(10f, 17f, 8f, 15.5f, 8f, 13f)
                curveTo(8f, 10.5f, 9.5f, 8.5f, 12f, 8.5f)
                close()
            }
        }
    }

    /** روش‌های نوین یادگیری: موشک شتاب و ستارهٔ تندخوانی */
    val SubjectStudyMethods: ImageVector by lazy {
        svgBuilder("SubjectStudyMethods") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2.5f)
                curveTo(9.5f, 5.5f, 8f, 9f, 8f, 13f)
                lineTo(5f, 16f)
                verticalLineTo(18f)
                horizontalLineTo(9f)
                lineTo(10f, 20f)
                horizontalLineTo(14f)
                lineTo(15f, 18f)
                horizontalLineTo(19f)
                verticalLineTo(16f)
                lineTo(16f, 13f)
                curveTo(16f, 9f, 14.5f, 5.5f, 12f, 2.5f)
                close()
                moveTo(12f, 8f)
                curveTo(13.1f, 8f, 14f, 8.9f, 14f, 10f)
                curveTo(14f, 11.1f, 13.1f, 12f, 12f, 12f)
                curveTo(10.9f, 12f, 10f, 11.1f, 10f, 10f)
                curveTo(10f, 8.9f, 10.9f, 8f, 12f, 8f)
                close()
            }
        }
    }

    /** علوم تجربی: ارلن آزمایشگاهی */
    val SubjectScience: ImageVector by lazy {
        svgBuilder("SubjectScience") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 22f)
                curveTo(4.34f, 22f, 3f, 20.66f, 3f, 19f)
                curveTo(3f, 18.4f, 3.18f, 17.8f, 3.55f, 17.28f)
                lineTo(9f, 9.5f)
                verticalLineTo(4f)
                horizontalLineTo(7f)
                verticalLineTo(2f)
                horizontalLineTo(17f)
                verticalLineTo(4f)
                horizontalLineTo(15f)
                verticalLineTo(9.5f)
                lineTo(20.45f, 17.28f)
                curveTo(20.82f, 17.8f, 21f, 18.4f, 21f, 19f)
                curveTo(21f, 20.66f, 19.66f, 22f, 18f, 22f)
                horizontalLineTo(6f)
                close()
                moveTo(8.2f, 14f)
                lineTo(5.4f, 18f)
                horizontalLineTo(18.6f)
                lineTo(15.8f, 14f)
                horizontalLineTo(8.2f)
                close()
            }
        }
    }

    // ─── ۳. آیکون‌های SVG ناوبری، درسنامه، تمرین و پروفایل («من») ───

    /** شعلهٔ استمرار (Streak Flame SVG) */
    val StreakFlame: ImageVector by lazy {
        svgBuilder("StreakFlame") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(13.5f, 0.67f)
                curveTo(13.5f, 0.67f, 14.24f, 3.32f, 14.24f, 5.47f)
                curveTo(14.24f, 7.53f, 12.89f, 9.2f, 10.83f, 9.2f)
                curveTo(8.76f, 9.2f, 7.2f, 7.53f, 7.2f, 5.47f)
                lineTo(7.23f, 5.1f)
                curveTo(5.21f, 7.51f, 4f, 10.62f, 4f, 14f)
                curveTo(4f, 18.42f, 7.58f, 22f, 12f, 22f)
                curveTo(16.42f, 22f, 20f, 18.42f, 20f, 14f)
                curveTo(20f, 8.61f, 17.41f, 3.8f, 13.5f, 0.67f)
                close()
                moveTo(11.71f, 19f)
                curveTo(9.93f, 19f, 8.49f, 17.6f, 8.49f, 15.86f)
                curveTo(8.49f, 14.24f, 9.54f, 13.1f, 11.3f, 12.74f)
                curveTo(13.07f, 12.38f, 14.9f, 11.53f, 15.92f, 10.16f)
                curveTo(16.31f, 11.45f, 16.51f, 12.81f, 16.51f, 14.2f)
                curveTo(16.51f, 16.85f, 14.36f, 19f, 11.71f, 19f)
                close()
            }
        }
    }

    /** جام قهرمانی آزمون‌ها (Exam Trophy SVG) */
    val ExamTrophy: ImageVector by lazy {
        svgBuilder("ExamTrophy") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 5f)
                horizontalLineTo(17f)
                verticalLineTo(3f)
                horizontalLineTo(7f)
                verticalLineTo(5f)
                horizontalLineTo(5f)
                curveTo(3.9f, 5f, 3f, 5.9f, 3f, 7f)
                verticalLineTo(8f)
                curveTo(3f, 10.55f, 4.92f, 12.63f, 7.39f, 12.94f)
                curveTo(8.02f, 14.44f, 9.37f, 15.57f, 11f, 15.9f)
                verticalLineTo(19f)
                horizontalLineTo(7f)
                verticalLineTo(21f)
                horizontalLineTo(17f)
                verticalLineTo(19f)
                horizontalLineTo(13f)
                verticalLineTo(15.9f)
                curveTo(14.63f, 15.57f, 15.98f, 14.44f, 16.61f, 12.94f)
                curveTo(19.08f, 12.63f, 21f, 10.55f, 21f, 8f)
                verticalLineTo(7f)
                curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f)
                close()
                moveTo(5f, 8f)
                verticalLineTo(7f)
                horizontalLineTo(7f)
                verticalLineTo(10.82f)
                curveTo(5.84f, 10.4f, 5f, 9.3f, 5f, 8f)
                close()
                moveTo(19f, 8f)
                curveTo(19f, 9.3f, 18.16f, 10.4f, 17f, 10.82f)
                verticalLineTo(7f)
                horizontalLineTo(19f)
                verticalLineTo(8f)
                close()
            }
        }
    }

    /** نشان‌شده‌های ستاره‌دار (Bookmark Star SVG) */
    val BookmarkStar: ImageVector by lazy {
        svgBuilder("BookmarkStar") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(17f, 3f)
                horizontalLineTo(7f)
                curveTo(5.9f, 3f, 5f, 3.9f, 5f, 5f)
                verticalLineTo(21f)
                lineTo(12f, 18f)
                lineTo(19f, 21f)
                verticalLineTo(5f)
                curveTo(19f, 3.9f, 18.1f, 3f, 17f, 3f)
                close()
                moveTo(12f, 13.2f)
                lineTo(9.5f, 14.7f)
                lineTo(10.1f, 11.8f)
                lineTo(7.9f, 9.9f)
                lineTo(10.8f, 9.6f)
                lineTo(12f, 6.9f)
                lineTo(13.2f, 9.6f)
                lineTo(16.1f, 9.9f)
                lineTo(13.9f, 11.8f)
                lineTo(14.5f, 14.7f)
                lineTo(12f, 13.2f)
                close()
            }
        }
    }

    /** تیک تکمیل درس (Completed Book Check SVG) */
    val CompletedCheckBadge: ImageVector by lazy {
        svgBuilder("CompletedCheckBadge") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
                moveTo(10f, 17f)
                lineTo(5f, 12f)
                lineTo(6.41f, 10.59f)
                lineTo(10f, 14.17f)
                lineTo(17.59f, 6.58f)
                lineTo(19f, 8f)
                lineTo(10f, 17f)
                close()
            }
        }
    }

    /** آیکون SVG تم و حالت شب/روز */
    val ThemeSunMoon: ImageVector by lazy {
        svgBuilder("ThemeSunMoon") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f)
                curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
                curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
                curveTo(16.97f, 21f, 21f, 16.97f, 21f, 12f)
                curveTo(21f, 11.54f, 20.96f, 11.08f, 20.9f, 10.64f)
                curveTo(19.92f, 12.01f, 18.32f, 12.9f, 16.5f, 12.9f)
                curveTo(13.52f, 12.9f, 11.1f, 10.48f, 11.1f, 7.5f)
                curveTo(11.1f, 5.68f, 11.99f, 4.08f, 13.36f, 3.1f)
                curveTo(12.92f, 3.04f, 12.46f, 3f, 12f, 3f)
                close()
            }
        }
    }

    /** آیکون SVG اندازهٔ فونت و تایپوگرافی */
    val TypographyScale: ImageVector by lazy {
        svgBuilder("TypographyScale") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(9f, 4f)
                verticalLineTo(7f)
                horizontalLineTo(14f)
                verticalLineTo(19f)
                horizontalLineTo(17f)
                verticalLineTo(7f)
                horizontalLineTo(22f)
                verticalLineTo(4f)
                horizontalLineTo(9f)
                close()
                moveTo(3f, 12f)
                horizontalLineTo(6f)
                verticalLineTo(19f)
                horizontalLineTo(9f)
                verticalLineTo(12f)
                horizontalLineTo(12f)
                verticalLineTo(9f)
                horizontalLineTo(3f)
                verticalLineTo(12f)
                close()
            }
        }
    }

    /** آیکون SVG مسیر یادگیری و قطب‌نما */
    val PathCompass: ImageVector by lazy {
        svgBuilder("PathCompass") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
                moveTo(14.19f, 14.19f)
                lineTo(6f, 18f)
                lineTo(9.81f, 9.81f)
                lineTo(18f, 6f)
                lineTo(14.19f, 14.19f)
                close()
            }
        }
    }

    /** آیکون SVG بخش‌های درسنامه: پرچم مقدمه */
    val SectionIntroFlag: ImageVector by lazy {
        svgBuilder("SectionIntroFlag") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(14.4f, 6f)
                lineTo(14f, 4f)
                horizontalLineTo(5f)
                verticalLineTo(21f)
                horizontalLineTo(7f)
                verticalLineTo(14f)
                horizontalLineTo(12.6f)
                lineTo(13f, 16f)
                horizontalLineTo(20f)
                verticalLineTo(6f)
                horizontalLineTo(14.4f)
                close()
            }
        }
    }

    /** آیکون SVG بخش‌های درسنامه: لایه‌های گام آموزشی */
    val SectionStepLayers: ImageVector by lazy {
        svgBuilder("SectionStepLayers") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(11.99f, 18.54f)
                lineTo(4.62f, 12.81f)
                lineTo(3f, 14.07f)
                lineTo(12f, 21.07f)
                lineTo(21f, 14.07f)
                lineTo(19.37f, 12.8f)
                lineTo(11.99f, 18.54f)
                close()
                moveTo(12f, 16f)
                lineTo(19.36f, 10.27f)
                lineTo(21f, 9f)
                lineTo(12f, 2f)
                lineTo(3f, 9f)
                lineTo(4.63f, 10.27f)
                lineTo(12f, 16f)
                close()
            }
        }
    }

    /** آیکون SVG بخش‌های درسنامه: لامپ مثال حل‌شده */
    val SectionExampleBulb: ImageVector by lazy {
        svgBuilder("SectionExampleBulb") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(9f, 21f)
                curveTo(9f, 21.55f, 9.45f, 22f, 10f, 22f)
                horizontalLineTo(14f)
                curveTo(14.55f, 22f, 15f, 21.55f, 15f, 21f)
                verticalLineTo(20f)
                horizontalLineTo(9f)
                verticalLineTo(21f)
                close()
                moveTo(12f, 2f)
                curveTo(8.14f, 2f, 5f, 5.14f, 5f, 9f)
                curveTo(5f, 11.38f, 6.19f, 13.47f, 8f, 14.74f)
                verticalLineTo(17f)
                curveTo(8f, 17.55f, 8.45f, 18f, 9f, 18f)
                horizontalLineTo(15f)
                curveTo(15.55f, 18f, 16f, 17.55f, 16f, 17f)
                verticalLineTo(14.74f)
                curveTo(17.81f, 13.47f, 19f, 11.38f, 19f, 9f)
                curveTo(19f, 5.14f, 15.86f, 2f, 12f, 2f)
                close()
            }
        }
    }

    /** آیکون SVG بخش‌های درسنامه: الماس جمع‌بندی */
    val SectionSummaryGem: ImageVector by lazy {
        svgBuilder("SectionSummaryGem") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 3f)
                horizontalLineTo(5f)
                lineTo(2f, 9f)
                lineTo(12f, 21f)
                lineTo(22f, 9f)
                lineTo(19f, 3f)
                close()
                moveTo(9.62f, 8f)
                lineTo(11.12f, 5f)
                horizontalLineTo(12.88f)
                lineTo(14.38f, 8f)
                horizontalLineTo(9.62f)
                close()
                moveTo(11f, 10f)
                verticalLineTo(16.68f)
                lineTo(5.44f, 10f)
                horizontalLineTo(11f)
                close()
                moveTo(13f, 10f)
                horizontalLineTo(18.56f)
                lineTo(13f, 16.68f)
                verticalLineTo(10f)
                close()
            }
        }
    }

    /** آیکون SVG بخش‌های درسنامه: هدف سؤال پایانی */
    val SectionCheckTarget: ImageVector by lazy {
        svgBuilder("SectionCheckTarget") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
                moveTo(12f, 18f)
                curveTo(8.69f, 18f, 6f, 15.31f, 6f, 12f)
                curveTo(6f, 8.69f, 8.69f, 6f, 12f, 6f)
                curveTo(15.31f, 6f, 18f, 8.69f, 18f, 12f)
                curveTo(18f, 15.31f, 15.31f, 18f, 12f, 18f)
                close()
                moveTo(12f, 9f)
                curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
                curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
                curveTo(13.66f, 15f, 15f, 13.66f, 15f, 12f)
                curveTo(15f, 10.34f, 13.66f, 9f, 12f, 9f)
                close()
            }
        }
    }

    /** پوشهٔ فصل درسی (Chapter Folder SVG) */
    val ChapterFolder: ImageVector by lazy {
        svgBuilder("ChapterFolder") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(10f, 4f)
                horizontalLineTo(4f)
                curveTo(2.9f, 4f, 2.01f, 4.9f, 2.01f, 6f)
                lineTo(2f, 18f)
                curveTo(2f, 19.1f, 2.9f, 20f, 4f, 20f)
                horizontalLineTo(20f)
                curveTo(21.1f, 20f, 22f, 19.1f, 22f, 18f)
                verticalLineTo(8f)
                curveTo(22f, 6.9f, 21.1f, 6f, 20f, 6f)
                horizontalLineTo(12f)
                lineTo(10f, 4f)
                close()
            }
        }
    }

    /** ساعت زمان مطالعه (Clock Timer SVG) */
    val ClockTimer: ImageVector by lazy {
        svgBuilder("ClockTimer") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(11.99f, 2f)
                curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.47f, 22f, 11.99f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 11.99f, 2f)
                close()
                moveTo(12f, 20f)
                curveTo(7.58f, 20f, 4f, 16.42f, 4f, 12f)
                curveTo(4f, 7.58f, 7.58f, 4f, 12f, 4f)
                curveTo(16.42f, 4f, 20f, 7.58f, 20f, 12f)
                curveTo(20f, 16.42f, 16.42f, 20f, 12f, 20f)
                close()
                moveTo(12.5f, 7f)
                horizontalLineTo(11f)
                verticalLineTo(13f)
                lineTo(16.25f, 16.15f)
                lineTo(17f, 14.92f)
                lineTo(12.5f, 12.25f)
                verticalLineTo(7f)
                close()
            }
        }
    }

    /** آیکون SVG پروفایل دانش‌آموز («من») */
    val StudentBadge: ImageVector by lazy {
        svgBuilder("StudentBadge") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f)
                lineTo(2f, 8f)
                lineTo(12f, 13f)
                lineTo(22f, 8f)
                lineTo(12f, 3f)
                close()
                moveTo(12f, 14.5f)
                curveTo(9.33f, 14.5f, 4f, 15.84f, 4f, 18.5f)
                verticalLineTo(21f)
                horizontalLineTo(20f)
                verticalLineTo(18.5f)
                curveTo(20f, 15.84f, 14.67f, 14.5f, 12f, 14.5f)
                close()
            }
        }
    }

    /** بازگرداندن آیکون SVG متناظر با هر دسته‌بندی اصلی دروس */
    fun forCategory(group: SubjectGroup): ImageVector = when (group) {
        SubjectGroup.SPECIALIZED -> CategorySpecialized
        SubjectGroup.GENERAL -> CategoryGeneral
        SubjectGroup.FINAL_EXAM -> CategoryFinalExam
        SubjectGroup.FARHANGIAN -> CategoryFarhangian
        SubjectGroup.FOUNDATION -> CategoryGeneral
    }

    /** رنگ متمایز هر دسته‌بندی اصلی دروس */
    fun colorForCategory(group: SubjectGroup): Color = when (group) {
        SubjectGroup.SPECIALIZED -> Color(0xFF0D9488)
        SubjectGroup.GENERAL -> Color(0xFF2563EB)
        SubjectGroup.FINAL_EXAM -> Color(0xFFD97706)
        SubjectGroup.FARHANGIAN -> Color(0xFF7C3AED)
        SubjectGroup.FOUNDATION -> Color(0xFF10B981)
    }

    /** بازگرداندن آیکون SVG اختصاصی هر درس بر اساس شناسه */
    fun forSubject(subjectId: String): ImageVector = when (subjectId) {
        "math" -> SubjectMath
        "economics" -> SubjectEconomics
        "fonoon", "arooz" -> SubjectFonoon
        "arabic" -> SubjectArabic
        "history", "history_geo" -> SubjectHistory
        "geography", "social_studies" -> SubjectGeography
        "sociology", "social_psych_econ" -> SubjectSociology
        "philosophy", "logic" -> SubjectPhilosophy
        "psychology", "tafakkor" -> SubjectPsychology
        "farsi" -> SubjectFarsi
        "dini" -> SubjectTasbih
        "payam" -> SubjectPayam
        "hedyeh" -> SubjectHedyeh
        "quran" -> SubjectQuran
        "english" -> SubjectEnglish
        "negaresh", "honar" -> SubjectNegaresh
        "social_identity", "defa" -> SubjectSocialIdentity
        "general_humanities" -> SubjectHealth
        "media_environment", "karfan" -> SubjectMediaEnvironment
        "farhangian" -> CategoryFarhangian
        "study_methods" -> SubjectStudyMethods
        "science" -> SubjectScience
        else -> CategoryGeneral
    }
}

/**
 * قاب آیکون SVG رنگی برای هر درس با پس‌زمینهٔ ملایم و کادر ظریف هم‌رنگ درس.
 */
@Composable
fun SubjectSvgBadge(
    subjectId: String,
    size: Dp = 44.dp,
    iconSize: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isWashUi()) com.example.ui.wash.SubjectBadgeWash(subjectId, size, modifier) else if (com.example.ui.theme.isMinimalUi()) SubjectSvgBadgeMinimal(subjectId = subjectId, size = size, iconSize = iconSize, modifier = modifier) else SubjectSvgBadgeClassic(subjectId = subjectId, size = size, iconSize = iconSize, modifier = modifier)
}

@Composable
private fun SubjectSvgBadgeClassic(
    subjectId: String,
    size: Dp = 44.dp,
    iconSize: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    val meta = androidx.compose.runtime.remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val accent = readableAccent(meta.color)
    // v7 فوق‌گرافیکی: کاشی «جواهری» با گرادیان رنگ درس، برق ملایم بالای کاشی و آیکون سفید.
    GemTile(accent = meta.color, size = size, shape = RoundedCornerShape(size * 0.32f), modifier = modifier) {
        Icon(
            imageVector = CalmSvgIcons.forSubject(subjectId),
            contentDescription = meta.shortTitle,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun SubjectSvgBadgeMinimal(
    subjectId: String,
    size: Dp = 44.dp,
    iconSize: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    val meta = androidx.compose.runtime.remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val accent = readableAccent(meta.color)
    // مینیمال گرم: کاشی نرم با زمینهٔ کم‌رنگ رنگ درس و آیکون به رنگ همان درس.
    GemTile(accent = meta.color, size = size, shape = RoundedCornerShape(size * 0.32f), modifier = modifier) {
        Icon(
            imageVector = CalmSvgIcons.forSubject(subjectId),
            contentDescription = meta.shortTitle,
            tint = accent,
            modifier = Modifier.size(iconSize)
        )
    }
}

/** کاشی گرادیانی براق (پایهٔ همهٔ آیکون‌های رنگی). */
@Composable
fun GemTile(accent: Color, size: Dp, shape: androidx.compose.ui.graphics.Shape, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (com.example.ui.theme.isMinimalUi()) GemTileMinimal(accent = accent, size = size, shape = shape, modifier = modifier, content = content) else GemTileClassic(accent = accent, size = size, shape = shape, modifier = modifier, content = content)
}

@Composable
private fun GemTileClassic(accent: Color, size: Dp, shape: androidx.compose.ui.graphics.Shape, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    // رنگ‌های روشن (پالت‌های تیره) کمی تیره می‌شوند تا آیکون سفید همیشه خوانا باشد.
    val lum = accent.luminance()
    val base = if (lum > 0.40f) androidx.compose.ui.graphics.lerp(accent, Color.Black, ((lum - 0.40f) * 1.6f + 0.25f).coerceAtMost(0.6f)) else accent
    val top = androidx.compose.ui.graphics.lerp(base, Color.White, 0.18f)
    // v7 گرافیکی: گرادیان دورنگ (فام چرخیده) + سایهٔ رنگی نرم + لبهٔ نوری
    val bottom = androidx.compose.ui.graphics.lerp(com.example.ui.calm.art.Vivid.hueShift(base, 26f), Color.Black, 0.24f)
    Box(
        modifier = modifier
            .size(size)
            .shadow(size * 0.14f, shape, ambientColor = base.copy(alpha = 0.55f), spotColor = base.copy(alpha = 0.55f))
            .clip(shape)
            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(top, bottom)))
            .border(
                0.8.dp,
                androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.50f), Color.White.copy(alpha = 0.04f))),
                shape
            )
            .drawBehind {
                drawCircle(
                    androidx.compose.ui.graphics.Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.32f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(this.size.width * 0.75f, this.size.height * 0.1f),
                        radius = this.size.maxDimension * 0.7f
                    ),
                    radius = this.size.maxDimension * 0.7f,
                    center = androidx.compose.ui.geometry.Offset(this.size.width * 0.75f, this.size.height * 0.1f)
                )
            },
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun GemTileMinimal(accent: Color, size: Dp, shape: androidx.compose.ui.graphics.Shape, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    // مینیمال گرم: کاشی تخت با زمینهٔ کم‌رنگ همان رنگ (بدون گرادیان، برق و سایه).
    Box(
        modifier = modifier.size(size).clip(shape).background(warmTint(accent)),
        contentAlignment = Alignment.Center
    ) { content() }
}

/**
 * قاب آیکون SVG عمومی با رنگ دلخواه برای دسته‌بندی‌ها، کارت‌های پروفایل و ابزارها.
 */
@Composable
fun SvgIconBox(
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 42.dp,
    iconSize: Dp = 22.dp,
    circular: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isMinimalUi()) SvgIconBoxMinimal(icon = icon, tint = tint, size = size, iconSize = iconSize, circular = circular, modifier = modifier) else SvgIconBoxClassic(icon = icon, tint = tint, size = size, iconSize = iconSize, circular = circular, modifier = modifier)
}

@Composable
private fun SvgIconBoxClassic(
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 42.dp,
    iconSize: Dp = 22.dp,
    circular: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shape = if (circular) CircleShape else RoundedCornerShape(size * 0.3f)
    GemTile(accent = tint, size = size, shape = shape, modifier = modifier) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun SvgIconBoxMinimal(
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 42.dp,
    iconSize: Dp = 22.dp,
    circular: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shape = if (circular) CircleShape else RoundedCornerShape(size * 0.3f)
    GemTile(accent = tint, size = size, shape = shape, modifier = modifier) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = warmAccent(tint),
            modifier = Modifier.size(iconSize)
        )
    }
}
