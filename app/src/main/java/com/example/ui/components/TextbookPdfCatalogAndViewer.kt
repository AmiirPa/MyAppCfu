package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.data.curriculum.subcategoryFolder
import com.example.ui.theme.BespokeTextbookCoverBadge
import com.example.ui.theme.SubjectDesignSystem
import androidx.compose.foundation.isSystemInDarkTheme

data class OfficialTextbookPdf(
    val bookId: String,
    val subjectId: String,
    val gradeLevel: Int, // 1: پیش‌نیاز، 2: دهم، 3: یازدهم، 4: دوازدهم
    val ministryCode: String,
    val title: String,
    val gradeBadge: String,
    val editionYear: String,
    val officialChapPdfUrl: String = "https://chap.sch.ir",
    val officialChapters: List<String>
)

object TextbookPdfCatalog {

    val allBooks: List<OfficialTextbookPdf> = listOf(
        // ======================== ۱. علوم و فنون ادبی ۱، ۲ و ۳ ========================
        OfficialTextbookPdf(
            bookId = "pdf_fonoon_10",
            subjectId = "fonoon",
            gradeLevel = 2,
            ministryCode = "110217",
            title = "علوم و فنون ادبی ۱ — پایه دهم انسانی",
            gradeBadge = "پایه دهم",
            editionYear = "چاپ ۱۴۰۳ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110217.pdf",
            officialChapters = listOf(
                "فصل اول — درس ۱: تاریخ ادبیات (تحول زبان فارسی تا قرن پنجم)",
                "فصل اول — درس ۲: زیبایی‌شناسی (وزن و هماهنگی واژه‌ها، واج‌آرایی، سجع)",
                "فصل اول — درس ۳: موسیقی شعر (تقطیع هجایی و خط عروضی)",
                "فصل دوم — درس ۴: تاریخ ادبیات (سبک خراسانی در قرن چهارم و پنجم)",
                "فصل دوم — درس ۵: زیبایی‌شناسی (موازنه و ترصیع)",
                "فصل دوم — درس ۶: موسیقی شعر (قافیه، ردیف و تبصره‌های قافیه)",
                "فصل سوم — درس ۷: تاریخ ادبیات (قرن ششم و سبک بینابینی)",
                "فصل سوم — درس ۸: زیبایی‌شناسی (جناس تام و جناس ناقص)",
                "فصل سوم — درس ۹: موسیقی شعر (پایه‌های آوایی و ارکان عروضی)",
                "فصل چهارم — درس ۱۰: سبک‌شناسی و تحلیل متن قرن ۴، ۵ و ۶",
                "فصل چهارم — درس ۱۱: زیبایی‌شناسی (مبانی تشبیه، مجاز و کنایه)",
                "فصل چهارم — درس ۱۲: موسیقی شعر (تقطیع با ارکان عروضی)"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_fonoon_11",
            subjectId = "fonoon",
            gradeLevel = 3,
            ministryCode = "111217",
            title = "علوم و فنون ادبی ۲ — پایه یازدهم انسانی",
            gradeBadge = "پایه یازدهم",
            editionYear = "چاپ ۱۴۰۴ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/111217.pdf",
            officialChapters = listOf(
                "فصل اول — درس ۱: تاریخ ادبیات قرن هفتم و هشتم (حمله مغول و سبک عراقی)",
                "فصل اول — درس ۲: زیبایی‌شناسی (تشبیه مفرد و تشبیه مرکب)",
                "فصل اول — درس ۳: موسیقی شعر (اوزان همسان — بحر هزج و رمل)",
                "فصل دوم — درس ۴: ادامه تاریخ ادبیات قرن ۷ و ۸ (مولوی، سعدی، حافظ)",
                "فصل دوم — درس ۵: زیبایی‌شناسی (تشبیه بلیغ، مضمر و تفضیل)",
                "فصل دوم — درس ۶: موسیقی شعر (اوزان همسان — بحر رجز و متقارب)",
                "فصل سوم — درس ۷: تاریخ ادبیات قرن نهم (تیموریان و جامی)",
                "فصل سوم — درس ۸: زیبایی‌شناسی (استعاره مصرحه و مکنیه / تشخیص)",
                "فصل سوم — درس ۹: موسیقی شعر (اوزان همسان دولختی — منسرح و مضارع)",
                "فصل چهارم — درس ۱۰: سبک‌شناسی قرن ۷، ۸ و ۹ (مختصات سبک عراقی)",
                "فصل چهارم — درس ۱۱: زیبایی‌شناسی (مجاز و علاقه‌های آن، کنایه)",
                "فصل چهارم — درس ۱۲: موسیقی شعر (مرور و تحلیل اوزان یازدهم)"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_fonoon_12",
            subjectId = "fonoon",
            gradeLevel = 4,
            ministryCode = "112217",
            title = "علوم و فنون ادبی ۳ — پایه دوازدهم انسانی",
            gradeBadge = "پایه دوازدهم",
            editionYear = "چاپ ۱۴۰۵ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112217.pdf",
            officialChapters = listOf(
                "فصل اول — درس ۱: تاریخ ادبیات قرن دهم و یازدهم (سبک هندی و صفویه)",
                "فصل اول — درس ۲: زیبایی‌شناسی (مراعات نظیر، تلمیح و تضمین)",
                "فصل اول — درس ۳: موسیقی شعر (اوزان دوری و ناهمسان)",
                "فصل دوم — درس ۴: تاریخ ادبیات قرن ۱۲ و ۱۳ (دوره بازگشت ادبی)",
                "فصل دوم — درس ۵: زیبایی‌شناسی (ایهام، ایهام تناسب و اغراق)",
                "فصل دوم — درس ۶: موسیقی شعر (اختیارات شاعری زبانی و وزنی)",
                "فصل سوم — درس ۷: تاریخ ادبیات دوره مشروطه و معاصر",
                "فصل سوم — درس ۸: زیبایی‌شناسی (تضاد، متناقض‌نما/پارادوکس و حس‌آمیزی)",
                "فصل سوم — درس ۹: موسیقی شعر (کاربرد اختیارات شاعری در تقطیع)",
                "فصل چهارم — درس ۱۰: ادبیات انقلاب اسلامی و سبک‌شناسی معاصر",
                "فصل چهارم — درس ۱۱: زیبایی‌شناسی (لف و نشر، اسلوب معادله و حسن تعلیل)",
                "فصل چهارم — درس ۱۲: موسیقی شعر نیمایی (شعر نو) و جمع‌بندی ۱۶ وزن"
            )
        ),

        // ======================== ۲. عروض و قافیه ۱، ۲ و ۳ ========================
        OfficialTextbookPdf(
            bookId = "pdf_arooz_10",
            subjectId = "arooz",
            gradeLevel = 2,
            ministryCode = "110217-A",
            title = "عروض و قافیه ۱ (درس ۳، ۶، ۹ و ۱۲ علوم و فنون دهم)",
            gradeBadge = "پایه دهم",
            editionYear = "چاپ ۱۴۰۳ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110217.pdf",
            officialChapters = listOf(
                "درس ۳ فنون دهم: هجا، خط عروضی، حذف همزه و کمیت هجاها (U و —)",
                "درس ۶ فنون دهم: قافیه، ردیف، حروف و حرکات قافیه و تبصره‌های ۱ و ۲",
                "درس ۹ فنون دهم: پایه‌های آوایی و دسته‌بندی ارکان عروضی",
                "درس ۱۲ فنون دهم: تقطیع هجایی و رکنی ابیات کلاسیک"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_arooz_11",
            subjectId = "arooz",
            gradeLevel = 3,
            ministryCode = "111217-A",
            title = "عروض و قافیه ۲ (درس ۳، ۶، ۹ و ۱۲ علوم و فنون یازدهم)",
            gradeBadge = "پایه یازدهم",
            editionYear = "چاپ ۱۴۰۴ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/111217.pdf",
            officialChapters = listOf(
                "درس ۳ فنون یازدهم: اوزان همسان تک‌رکنی (مفاعیلن — بحر هزج، فاعلاتن — بحر رمل)",
                "درس ۶ فنون یازدهم: ادامه اوزان همسان (مستفعلن — بحر رجز، فعولن — بحر متقارب)",
                "درس ۹ فنون یازدهم: اوزان همسان دولختی و متناوب",
                "درس ۱۲ فنون یازدهم: تمرین جامع تشخیص وزن و بحر"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_arooz_12",
            subjectId = "arooz",
            gradeLevel = 4,
            ministryCode = "112217-A",
            title = "عروض و قافیه ۳ (درس ۳، ۶، ۹ و ۱۲ علوم و فنون دوازدهم)",
            gradeBadge = "پایه دوازدهم",
            editionYear = "چاپ ۱۴۰۵ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112217.pdf",
            officialChapters = listOf(
                "درس ۳ فنون دوازدهم: اوزان دوری و ناهمسان (مفتعلن فاعلن، مفعول فاعلات...)",
                "درس ۶ فنون دوازدهم: اختیارات شاعری زبانی (حذف همزه، تغییر کمیت مصوت‌ها، تسکین)",
                "درس ۹ فنون دوازدهم: اختیارات شاعری وزنی (ابدال، قلب، اضافه کردن هجا در پایان)",
                "درس ۱۲ فنون دوازدهم: وزن شعر نو (نیمایی) و جدول کامل ۱۶ وزن کنکور"
            )
        ),

        // ======================== ۳. ریاضی و آمار ۱، ۲ و ۳ ========================
        OfficialTextbookPdf(
            bookId = "pdf_math_base",
            subjectId = "math",
            gradeLevel = 1,
            ministryCode = "100100",
            title = "کتابچه پیش‌نیاز ریاضی انسانی (پایه اول ابتدایی تا نهم)",
            gradeBadge = "پیش‌نیاز",
            editionYear = "ویژه شروع از صفر",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110216.pdf",
            officialChapters = listOf(
                "بخش ۱: جدول ضرب سریع، بخش‌پذیری و اولویت عملیات ریاضی",
                "بخش ۲: اعداد علامت‌دار (مثبت و منفی) و عملیات چهارگانه کسرها",
                "بخش ۳: مجموعه اعداد (N, W, Z, Q, R)، بازه‌ها و نمودار ون",
                "بخش ۴: قوانین توان، رادیکال و اتحادهای جبری (مربع دو جمله و مزدوج)"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_math_10",
            subjectId = "math",
            gradeLevel = 2,
            ministryCode = "110216",
            title = "ریاضی و آمار ۱ — پایه دهم انسانی",
            gradeBadge = "پایه دهم",
            editionYear = "چاپ ۱۴۰۳ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110216.pdf",
            officialChapters = listOf(
                "فصل اول: معادله درجه دوم (معادله، روش تجزیه، دلتا، جمع ضرایب، سهمی و تعیین علامت)",
                "فصل دوم: تابع (مفهوم تابع، زوج مرتب، دامنه توابع کسری و رادیکالی، تابع خطی)",
                "فصل سوم: آمار توصیفی (میانگین، میانه، چارک‌ها، دامنه میان‌چارکی، واریانس، انحراف معیار و CV)",
                "فصل چهارم: نمایش داده‌ها (مقیاس‌های اندازه‌گیری اسمی/ترتیبی/فاصله‌ای/نسبی و نمودارهای آماری)"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_math_11",
            subjectId = "math",
            gradeLevel = 3,
            ministryCode = "111216",
            title = "ریاضی و آمار ۲ — پایه یازدهم انسانی",
            gradeBadge = "پایه یازدهم",
            editionYear = "چاپ ۱۴۰۴ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/111216.pdf",
            officialChapters = listOf(
                "فصل اول: آشنایی با منطق و استدلال ریاضی (گزاره، نقیض، عطف، فصل، شرطی، دوشرطی و هم‌ارزی)",
                "فصل دوم: تابع (توابع ثابت، همانی، چندضابطه‌ای، پلکانی، جزء صحیح و تابع نمایی رشد و زوال)",
                "فصل سوم: آمار (شاخص‌های آماری، شاخص بهای کالا CPI، خط فقر، سری‌های زمانی و خط برازش)"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_math_12",
            subjectId = "math",
            gradeLevel = 4,
            ministryCode = "112216",
            title = "ریاضی و آمار ۳ — پایه دوازدهم انسانی",
            gradeBadge = "پایه دوازدهم",
            editionYear = "چاپ ۱۴۰۵ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112216.pdf",
            officialChapters = listOf(
                "فصل اول: آمار و احتمال (شمارش، اصل ضرب، فاکتوریل، جایگشت، ترکیب، احتمال شرطی و توزیع نرمال)",
                "فصل دوم: الگوهای خطی (دنباله حسابی، جمله عمومی، واسطه حسابی و مجموع جملات حسابی)",
                "فصل سوم: الگوهای غیرخطی (دنباله هندسی، ریشه nام، توان گویا و رشد و زوال مرکب)"
            )
        ),

        // ======================== ۴. عربی، زبان قرآن ۱، ۲ و ۳ ========================
        OfficialTextbookPdf(
            bookId = "pdf_arabic_base",
            subjectId = "arabic",
            gradeLevel = 1,
            ministryCode = "100214",
            title = "کتابچه پیش‌نیاز عربی (پایه هفتم، هشتم و نهم)",
            gradeBadge = "پیش‌نیاز",
            editionYear = "ویژه شروع از صفر",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110214.pdf",
            officialChapters = listOf(
                "درس ۰: آموزش حرکات، ضمایر، اقسام کلمه (اسم، فعل، حرف) و اعراب",
                "درس ۱: جدول کامل ۱۴ صیغه فعل ماضی، مضارع، مستقبل، امر و نهی"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_arabic_10",
            subjectId = "arabic",
            gradeLevel = 2,
            ministryCode = "110214",
            title = "عربی، زبان قرآن ۱ — پایه دهم انسانی",
            gradeBadge = "پایه دهم",
            editionYear = "چاپ ۱۴۰۳ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110214.pdf",
            officialChapters = listOf(
                "درس ۱ و ۲: مرور پایه، اعداد اصلی و ترتیبی (۱ تا ۱۰۰) و ساعت‌خوانی",
                "درس ۳ و ۴: افعال ثلاثی مزید (باب إفعال، تفعیل، مفاعله، تفعّل، تفاعل، افتعال، انفعال، استفعال)",
                "درس ۵ و ۶: فعل مجهول (ماضی و مضارع مجهول) و جمله اسمیه و فعلیه",
                "درس ۷ و ۸: اعراب فرعی (مثنی و جمع مذکر سالم)، معرفه و نکره و ترجمه صفت"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_arabic_11",
            subjectId = "arabic",
            gradeLevel = 3,
            ministryCode = "111214",
            title = "عربی، زبان قرآن ۲ — پایه یازدهم انسانی",
            gradeBadge = "پایه یازدهم",
            editionYear = "چاپ ۱۴۰۴ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/111214.pdf",
            officialChapters = listOf(
                "درس ۱ و ۲: اسم تفضیل (أفعَل / فُعلی)، اسم مکان و اسم مبالغه",
                "درس ۳ و ۴: اسلوب شرط (إنْ، إذا، مَنْ، ما، کلّما) و ترجمه دقیق جملات شرطی",
                "درس ۵ تا ۷: افعال ناقصه (کان، صار، لیس، أصبح)، حروف مشبهة بالفعل (إنّ، أنّ...) و ترجمه انْ مصدریه"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_arabic_12",
            subjectId = "arabic",
            gradeLevel = 4,
            ministryCode = "112214",
            title = "عربی، زبان قرآن ۳ — پایه دوازدهم انسانی",
            gradeBadge = "پایه دوازدهم",
            editionYear = "چاپ ۱۴۰۵ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112214.pdf",
            officialChapters = listOf(
                "درس ۱: حروف مشبهة بالفعل، لای نفی جنس (لا رَیبَ) و مفعول مطلق (تأکیدی و نوعی)",
                "درس ۲: حال (قید حالت — مفرد و جمله حالیه)",
                "درس ۳: منادا (یا أیّها، منادای مضاف و مفرد علم) و اسلوب استثنا (إلّا) و حصر (إنّما)",
                "درس ۴: تمییز (ملفوظ و ملحوظ) و جمع‌بندی کل قواعد عربی کنکور و نهایی"
            )
        ),

        // ======================== ۵. زبان انگلیسی ۱، ۲ و ۳ (Vision 1-3) ========================
        OfficialTextbookPdf(
            bookId = "pdf_english_base",
            subjectId = "english",
            gradeLevel = 1,
            ministryCode = "100210",
            title = "کتابچه پیش‌نیاز زبان انگلیسی (Prospect 1, 2, 3 — هفتم تا نهم)",
            gradeBadge = "پیش‌نیاز",
            editionYear = "ویژه شروع از صفر",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110210.pdf",
            officialChapters = listOf(
                "بخش ۱: لغت‌نامه اصطلاحات گرامری (Subject, Verb, Object, Adjective, Adverb)",
                "بخش ۲: ضمایر فاعلی، مفعولی، ملکی و انعکاسی",
                "بخش ۳: جدول کامل زمان‌های اصلی (حال ساده، حال استمراری، گذشته ساده، گذشته استمراری)"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_english_10",
            subjectId = "english",
            gradeLevel = 2,
            ministryCode = "110210",
            title = "زبان انگلیسی ۱ (Vision 1) — پایه دهم",
            gradeBadge = "پایه دهم",
            editionYear = "چاپ ۱۴۰۳ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110210.pdf",
            officialChapters = listOf(
                "Lesson 1 (Saving Nature): زمان آینده با will و be going to + اسم‌های خاص و عام",
                "Lesson 2 (Wonders of Creation): صفات پایه، صفت برتر (Comparative -er/more) و عالی (Superlative -est/most)",
                "Lesson 3 (The Value of Knowledge): گذشته استمراری (was/were + ing) و ضمایر انعکاسی (myself, himself...)",
                "Lesson 4 (Traveling the World): افعال کمکی وجهی (can, may, must, should) و حروف اضافه زمان و مکان"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_english_11",
            subjectId = "english",
            gradeLevel = 3,
            ministryCode = "111210",
            title = "زبان انگلیسی ۲ (Vision 2) — پایه یازدهم",
            gradeBadge = "پایه یازدهم",
            editionYear = "چاپ ۱۴۰۴ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/111210.pdf",
            officialChapters = listOf(
                "Lesson 1 (Understanding People): اسامی قابل شمارش و غیرقابل شمارش + کمیت‌نماها (many, much, a lot of) و ماضی نقلی (Present Perfect)",
                "Lesson 2 (A Healthy Lifestyle): اسم مصدر (Gerund: verb + ing) و مصدر با to (Infinitive)",
                "Lesson 3 (Art and Culture): جملات شرطی نوع اول (If + Present Simple, will + Verb)"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_english_12",
            subjectId = "english",
            gradeLevel = 4,
            ministryCode = "112210",
            title = "زبان انگلیسی ۳ (Vision 3) — پایه دوازدهم",
            gradeBadge = "پایه دوازدهم",
            editionYear = "چاپ ۱۴۰۵ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112210.pdf",
            officialChapters = listOf(
                "Lesson 1 (Sense of Appreciation): جملات مجهول (Passive Voice) و دنباله‌های سوالی (Tag Questions)",
                "Lesson 2 (Look it Up!): ضمایر موصولی (who, whom, which, that) و جملات مرکب (and, but, or, so)",
                "Lesson 3 (Renewable Energy): زمان گذشته کامل / ماضی بعید (Past Perfect: had + P.P.) و جملات شرطی نوع دوم"
            )
        ),

        // ======================== ۶. فلسفه ۱ و ۲ و منطق دهم ========================
        OfficialTextbookPdf(
            bookId = "pdf_logic_10",
            subjectId = "logic",
            gradeLevel = 2,
            ministryCode = "110220",
            title = "منطق — پایه دهم انسانی",
            gradeBadge = "پایه دهم",
            editionYear = "چاپ ۱۴۰۳ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110220.pdf",
            officialChapters = listOf(
                "درس ۱ و ۲: منطق ترازوی اندیشه، تصور و تصدیق، دلالت و اقسام لفظ",
                "درس ۳ و ۴: مفهوم و مصداق، کلی و جزئی، نسب چهارگانه و کلیات خمس (نوع، جنس، فصل، عرض خاص و عام)",
                "درس ۵: تعریف (حد تام، حد ناقص، رسم تام، رسم ناقص) و شرایط تعریف صحیح",
                "درس ۶ و ۷: قضیه حملیه، محصورات اربعه (الف، ب، ج، د)، مربع تقابل و عکس مستوی",
                "درس ۸ و ۹: قیاس اقترانی (اشکال چهارگانه)، قضیه شرطی و قیاس استثنایی",
                "درس ۱۰: مغالطات (تعمیم شتاب‌زده، ایهام، توسل به شخص، پهلوان‌پنبه، دور و مصادره به مطلوب)"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_philosophy_11",
            subjectId = "philosophy",
            gradeLevel = 3,
            ministryCode = "111220",
            title = "فلسفه ۱ — پایه یازدهم انسانی",
            gradeBadge = "پایه یازدهم",
            editionYear = "چاپ ۱۴۰۴ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/111220.pdf",
            officialChapters = listOf(
                "درس ۱ تا ۳: چیستی فلسفه، ریشه و ویژگی‌های تفکر فلسفی، فیلسوفان طبیعت‌گرا (تالس، هراکلیتوس، پارمنیدس)",
                "درس ۴ تا ۶: سوفیست‌ها (پروتاگوراس و گرگیاس)، سقراط، افلاطون (عالم مُثُل) و ارسطو",
                "درس ۷ تا ۱۰: معرفت‌شناسی، نقد شکاکیت، عقل‌گرایی (دکارت)، تجربه‌گرایی (لاک و هیوم) و کانت",
                "درس ۱۱ و ۱۲: فلسفه در جهان اسلام (کندی، فارابی، ابن‌سینا، سهروردی، ملاصدرا) و انسان‌شناسی"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_philosophy_12",
            subjectId = "philosophy",
            gradeLevel = 4,
            ministryCode = "112220",
            title = "فلسفه ۲ — پایه دوازدهم انسانی",
            gradeBadge = "پایه دوازدهم",
            editionYear = "چاپ ۱۴۰۵ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112220.pdf",
            officialChapters = listOf(
                "درس ۱ تا ۳: هستی و چیستی (وجود و ماهیت)، بداهت وجود، اصالت وجود و مراتب تشکیکی هستی",
                "درس ۴ تا ۶: اصل علیت، سنخیت، وجوب و امکان، قوه و فعل و حرکت جوهری ملاصدرا",
                "درس ۷ تا ۹: مکاتب فلسفی اسلامی (مشاء، اشراق، عرفان و حکمت متعالیه) و اثبات واجب‌الوجود",
                "درس ۱۰ و ۱۱: عقل در فلسفه اسلامی و حکمت عملی"
            )
        ),

        // ======================== ۷. جامعه‌شناسی ۱، ۲ و ۳ ========================
        OfficialTextbookPdf(
            bookId = "pdf_sociology_10",
            subjectId = "sociology",
            gradeLevel = 2,
            ministryCode = "110219",
            title = "جامعه‌شناسی ۱ — پایه دهم انسانی",
            gradeBadge = "پایه دهم",
            editionYear = "چاپ ۱۴۰۳ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110219.pdf",
            officialChapters = listOf(
                "درس ۱ تا ۴: کنش انسانی، کنش اجتماعی، پدیده‌های اجتماعی، ارزش و هنجار",
                "درس ۵ تا ۹: جهان اجتماعی، فرهنگ، حق و باطلِ فرهنگی و ارزیابی فرهنگ‌ها",
                "درس ۱۰ تا ۱۴: هویت فردی و اجتماعی، جامعه‌پذیری، تحرک اجتماعی، کج‌روی و کنترل اجتماعی"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_sociology_11",
            subjectId = "sociology",
            gradeLevel = 3,
            ministryCode = "111219",
            title = "جامعه‌شناسی ۲ — پایه یازدهم انسانی",
            gradeBadge = "پایه یازدهم",
            editionYear = "چاپ ۱۴۰۴ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/111219.pdf",
            officialChapters = listOf(
                "درس ۱ تا ۵: فرهنگ جهانی، خاستگاه فرهنگ غرب (رنسانس، رفورم دینی، روشنگری)",
                "درس ۶ تا ۱۰: ویژگی‌های فرهنگ مدرن غرب (اومانیسم، سکولاریسم، علم‌گرایی، سرمایه‌داری و استعمار)",
                "درس ۱۱ تا ۱۴: رویارویی جهان اسلام با غرب، بیداری اسلامی و انقلاب اسلامی ایران"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_sociology_12",
            subjectId = "sociology",
            gradeLevel = 4,
            ministryCode = "112219",
            title = "جامعه‌شناسی ۳ — پایه دوازدهم انسانی",
            gradeBadge = "پایه دوازدهم",
            editionYear = "چاپ ۱۴۰۵ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112219.pdf",
            officialChapters = listOf(
                "درس ۱ تا ۵: شکل‌گیری علوم اجتماعی و مقایسه ۳ رویکرد (تبیینی/پوزیتیویستی، تفسیری و انتقادی)",
                "درس ۶ و ۷: نظم اجتماعی و آسیب‌های اجتماعی از دیدگاه سه رویکرد و دیدگاه اسلامی",
                "درس ۸ تا ۱۰: خانواده، سبک زندگی و سیاست‌گذاری فرهنگی و اجتماعی"
            )
        ),

        // ======================== ۸. روان‌شناسی یازدهم و اقتصاد دهم ========================
        OfficialTextbookPdf(
            bookId = "pdf_psychology_11",
            subjectId = "psychology",
            gradeLevel = 3,
            ministryCode = "111224",
            title = "روان‌شناسی — پایه یازدهم انسانی",
            gradeBadge = "پایه یازدهم",
            editionYear = "چاپ ۱۴۰۴ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/111224.pdf",
            officialChapters = listOf(
                "فصل ۱ و ۲: تعریف علمی روان‌شناسی، روش‌های پژوهش و روان‌شناسی رشد (مراحل پیاژه و اریکسون)",
                "فصل ۳ و ۴: احساس، توجه، ادراک و حافظه (حسی، کوتاه‌مدت، بلندمدت و علل فراموشی)",
                "فصل ۵ و ۶: تفکر، حل مسئله، تصمیم‌گیری و خطاهای شناختی",
                "فصل ۷ و ۸: انگیزش، هیجان، روان‌شناسی سلامت، استرس و سبک‌های مقابله"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_economics_10",
            subjectId = "economics",
            gradeLevel = 2,
            ministryCode = "110221",
            title = "اقتصاد — پایه دهم انسانی",
            gradeBadge = "پایه دهم",
            editionYear = "چاپ ۱۴۰۳ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110221.pdf",
            officialChapters = listOf(
                "بخش ۱ (فصل ۱): کسب‌وکار، هزینه فرصت، سود حسابداری و سود اقتصادی و نقطه سربه‌سر",
                "بخش ۲ (فصل ۲): بازار، قوانین عرضه و تقاضا، قیمت تعادلی، مازاد و کمبود",
                "بخش ۳ (فصل ۳): پول، بانکداری بدون ربا (عقود مبادله‌ای و مشارکتی)، تورم و نقدینگی",
                "بخش ۴ (فصل ۴ و ۵): تولید ملی (GDP)، بیکاری، بودجه دولت، مالیات، تجارت بین‌الملل و اقتصاد مقاومتی"
            )
        ),

        // ======================== ۹. تاریخ ۱، ۲ و ۳ ========================
        OfficialTextbookPdf(
            bookId = "pdf_history_10",
            subjectId = "history",
            gradeLevel = 2,
            ministryCode = "110218",
            title = "تاریخ ۱ (ایران و جهان باستان) — پایه دهم انسانی",
            gradeBadge = "پایه دهم",
            editionYear = "چاپ ۱۴۰۳ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110218.pdf",
            officialChapters = listOf(
                "بخش اول (درس ۱ تا ۶): تاریخ‌نگاری، تمدن‌های بین‌النهرین، مصر، یونان و روم باستان",
                "بخش دوم (درس ۷ تا ۱۶): آریایی‌ها، مادها، هخامنشیان، سلوکیان، اشکانیان و ساسانیان"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_history_11",
            subjectId = "history",
            gradeLevel = 3,
            ministryCode = "111218",
            title = "تاریخ ۲ (اسلام و ایران تا صفویه) — پایه یازدهم انسانی",
            gradeBadge = "پایه یازدهم",
            editionYear = "چاپ ۱۴۰۴ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/111218.pdf",
            officialChapters = listOf(
                "بخش اول (درس ۱ تا ۷): ظهور اسلام، حکومت نبوی در مدینه، خلفا، امویان و عباسیان",
                "بخش دوم (درس ۸ تا ۱۶): طاهریان، صفاریان، سامانیان، آل‌بویه، غزنویان، سلجوقیان، ایلخانان و صفویه"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_history_12",
            subjectId = "history",
            gradeLevel = 4,
            ministryCode = "112218",
            title = "تاریخ ۳ (ایران و جهان معاصر) — پایه دوازدهم انسانی",
            gradeBadge = "پایه دوازدهم",
            editionYear = "چاپ ۱۴۰۵ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112218.pdf",
            officialChapters = listOf(
                "بخش اول (درس ۱ تا ۶): افشاریه، زندیه، قاجار، جنگ‌های ایران و روس و انقلاب مشروطه",
                "بخش دوم (درس ۷ تا ۱۲): جنگ‌های جهانی، عصر پهلوی، ملی شدن نفت، انقلاب اسلامی و دفاع مقدس"
            )
        ),

        // ======================== ۱۰. جغرافیا ۱، ۲ و ۳ ========================
        OfficialTextbookPdf(
            bookId = "pdf_geography_10",
            subjectId = "geography",
            gradeLevel = 2,
            ministryCode = "110213",
            title = "جغرافیای ایران (جغرافیا ۱) — پایه دهم",
            gradeBadge = "پایه دهم",
            editionYear = "چاپ ۱۴۰۳ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110213.pdf",
            officialChapters = listOf(
                "درس ۱ تا ۵: موقعیت جغرافیایی ایران، ناهمواری‌ها، آب‌وهوا (۴ توده هوا) و ۶ حوضه آبریز",
                "درس ۶ تا ۱۰: جمعیت، مهاجرت، سکونتگاه‌های شهری و روستایی، اقتصاد و تقسیمات کشوری"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_geography_11",
            subjectId = "geography",
            gradeLevel = 3,
            ministryCode = "111223",
            title = "جغرافیا ۲ (جغرافیای ناحیه‌ای) — پایه یازدهم انسانی",
            gradeBadge = "پایه یازدهم",
            editionYear = "چاپ ۱۴۰۴ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/111223.pdf",
            officialChapters = listOf(
                "درس ۱ تا ۶: مفهوم ناحیه، نواحی طبیعی، زیست‌بوم‌های جهان (توندرا، تایگا، ساوان...) و نواحی فرهنگی",
                "درس ۷ تا ۱۲: نواحی اقتصادی، سیاسی، ژئوپلیتیک، شکل کشورها و حقوق بین‌الملل دریاها"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_geography_12",
            subjectId = "geography",
            gradeLevel = 4,
            ministryCode = "112223",
            title = "جغرافیا ۳ (جغرافیای کاربردی) — پایه دوازدهم انسانی",
            gradeBadge = "پایه دوازدهم",
            editionYear = "چاپ ۱۴۰۵ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112223.pdf",
            officialChapters = listOf(
                "درس ۱ تا ۳: جغرافیای کاربردی، شهرهای جدید، مخاطرات طبیعی و چرخه مدیریت بحران",
                "درس ۴ تا ۶: آب‌وهواشناسی کاربردی، آمایش سرزمین، حمل‌ونقل و فناوری‌های نوین (RS, GPS, GIS)"
            )
        ),

        // ======================== ۱۱. دین و زندگی ۱، ۲ و ۳ ========================
        OfficialTextbookPdf(
            bookId = "pdf_dini_10",
            subjectId = "dini",
            gradeLevel = 2,
            ministryCode = "110215",
            title = "دین و زندگی ۱ — پایه دهم انسانی",
            gradeBadge = "پایه دهم",
            editionYear = "چاپ ۱۴۰۳ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110215.pdf",
            officialChapters = listOf(
                "درس ۱ تا ۶: هدف زندگی، پر پرواز (سرمایه‌های انسان)، پنجره‌ای به روشنایی و فطرت",
                "درس ۷ تا ۱۲: واقعه بزرگ (مرگ و توفّی)، عالم برزخ، قیامت، تجسم عمل، دوستی و مسئولیت"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_dini_11",
            subjectId = "dini",
            gradeLevel = 3,
            ministryCode = "111215",
            title = "دین و زندگی ۲ — پایه یازدهم انسانی",
            gradeBadge = "پایه یازدهم",
            editionYear = "چاپ ۱۴۰۴ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/111215.pdf",
            officialChapters = listOf(
                "درس ۱ تا ۷: هدایت الهی، معجزه، قرآن معجزه جاویدان، ختم نبوت و عصمت پیامبران",
                "درس ۸ تا ۱۴: تداوم هدایت (امامت)، واقعه غدیر، نهضت عاشورا، عصر غیبت و ولایت فقیه"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_dini_12",
            subjectId = "dini",
            gradeLevel = 4,
            ministryCode = "112215",
            title = "دین و زندگی ۳ — پایه دوازدهم انسانی",
            gradeBadge = "پایه دوازدهم",
            editionYear = "چاپ ۱۴۰۵ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112215.pdf",
            officialChapters = listOf(
                "درس ۱ تا ۵: هستی‌بخش، مراتب توحید (ذاتی، صفاتی، افعالی، عملی) و اخلاص",
                "درس ۶ تا ۱۰: سنت‌های الهی، قضا و قدر، اختیار انسان، توبه، پایه استوار (خانواده) و تمدن اسلامی"
            )
        ),

        // ======================== ۱۲. فارسی و نگارش ۱، ۲ و ۳ ========================
        OfficialTextbookPdf(
            bookId = "pdf_farsi_10",
            subjectId = "farsi",
            gradeLevel = 2,
            ministryCode = "110202",
            title = "فارسی ۱ و نگارش ۱ — پایه دهم",
            gradeBadge = "پایه دهم",
            editionYear = "چاپ ۱۴۰۳ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110202.pdf",
            officialChapters = listOf(
                "قلمرو زبانی فارسی ۱: انواع فعل (اسنادی، گذرا به مفعول/متمم)، گروه اسمی (وابسته‌های پیشین و پسین)",
                "قلمرو ادبی و فکری فارسی ۱: واژگان، املا (هم‌آواها)، تاریخ ادبیات و درک مطلب دروس ۱ تا ۱۸",
                "نگارش ۱: توصیف، جان‌بخشی، مثل‌نویسی و بازگردانی شعر به نثر"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_farsi_11",
            subjectId = "farsi",
            gradeLevel = 3,
            ministryCode = "111202",
            title = "فارسی ۲ و نگارش ۲ — پایه یازدهم",
            gradeBadge = "پایه یازدهم",
            editionYear = "چاپ ۱۴۰۴ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/111202.pdf",
            officialChapters = listOf(
                "قلمرو زبانی فارسی ۲: ساختمان واژه (ساده، مشتق، مرکب، مشتق-مرکب) و نقش‌های تبعی (معطوف، بدل، تکرار)",
                "قلمرو ادبی و فکری فارسی ۲: واژگان، املا و تاریخ ادبیات دروس ۱ تا ۱۸",
                "نگارش ۲: مقایسه‌نویسی، استدلال‌نویسی و تحلیل ضرب‌المثل"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_farsi_12",
            subjectId = "farsi",
            gradeLevel = 4,
            ministryCode = "112202",
            title = "فارسی ۳ و نگارش ۳ — پایه دوازدهم (ویژه نهایی)",
            gradeBadge = "پایه دوازدهم",
            editionYear = "چاپ ۱۴۰۵ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112202.pdf",
            officialChapters = listOf(
                "قلمرو زبانی فارسی ۳: شمارش تکواژ و واژه، وابسته‌های وابسته و حذف به قرینه لفظی و معنایی",
                "قلمرو ادبی و فکری فارسی ۳: لغات، املا، آثار و درک مطلب دروس ۱ تا ۱۸ ویژه امتحان نهایی",
                "نگارش ۳: قالب‌های آماده نمره ۲۰ در انشای تحلیلی، حکایت‌نویسی و درک متن نهایی"
            )
        ),

        // ======================== ۱۳. منابع اختصاصی فرهنگیان و دروس عمومی ========================
        OfficialTextbookPdf(
            bookId = "pdf_farhangian_gharaati",
            subjectId = "farhangian",
            gradeLevel = 3,
            ministryCode = "FAR-1406",
            title = "مهارت‌های معلمی استاد قرائتی + سند تحول بنیادین",
            gradeBadge = "دفترچه فرهنگیان",
            editionYear = "منبع رسمی آزمون اختصاصی فرهنگیان ۱۴۰۶",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112215.pdf",
            officialChapters = listOf(
                "فصل ۱: جایگاه و عظمت معلم، انگیزه‌های الهی و اخلاص در تدریس",
                "فصل ۲: ویژگی‌ها، بایسته‌ها و آفات اخلاقی و علمی معلم",
                "فصل ۳: شیوه‌ها و مهارت‌های ارتباطی، تشویق و تنبیه و قصه‌گویی در کلاس",
                "پیوست: ساحت‌های شش‌گانه تربیتی در سند تحول بنیادین آموزش و پرورش"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_farhangian_motahari",
            subjectId = "farhangian",
            gradeLevel = 3,
            ministryCode = "FAR-MOT",
            title = "تعلیم و تربیت در اسلام — استاد شهید مرتضی مطهری",
            gradeBadge = "منبع رسمی فرهنگیان",
            editionYear = "منبع رسمی مصوب سازمان سنجش برای دانشگاه فرهنگیان",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112216.pdf",
            officialChapters = listOf(
                "بخش اول: پرورش عقل و تفکر مستقل در نظام تربیتی اسلام",
                "بخش دوم: عوامل مؤثر در تربیت (عادت، تقوا، عبادت، کار و معاشرت)",
                "بخش سوم: کرامت نفس و تفاوت عزت‌نفس مؤمن با تکبر و خودبزرگ‌بینی",
                "بخش چهارم: پیوند علم و ایمان در فرآیند یاددهی-یادگیری دانش‌آموزان"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_farhangian_intelligence",
            subjectId = "farhangian",
            gradeLevel = 4,
            ministryCode = "FAR-INT",
            title = "هوش و استعداد معلمی + مصاحبه و کانون ارزیابی فرهنگیان",
            gradeBadge = "هوش و مصاحبه",
            editionYear = "ویژه کنکور و مصاحبه فرهنگیان ۱۴۰۶",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110220.pdf",
            officialChapters = listOf(
                "بخش ۱: هوش کلامی، درک مطلب، استنباط منطقی و تحلیل استدلال",
                "بخش ۲: هوش ریاضی، الگوهای عددی و حل مسئله ویژه داوطلبان انسانی",
                "بخش ۳: هوش فضایی-تجسمی و تحلیل سناریوهای حل اختلاف در کلاس درس",
                "بخش ۴: سناریوهای واقعی کانون ارزیابی، مدیریت کلاس و سوالات مصاحبه گزینش"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_farhangian_tamaddon",
            subjectId = "farhangian",
            gradeLevel = 2,
            ministryCode = "FAR-CIV",
            title = "فرهنگ و تمدن اسلام و ایران ویژه کنکور دانشگاه فرهنگیان",
            gradeBadge = "فرهنگ و تمدن",
            editionYear = "گزیده منابع رسمی اعلامی سازمان سنجش آموزش کشور",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110218.pdf",
            officialChapters = listOf(
                "فصل ۱: پیدایش تمدن اسلامی و شکوفایی مراکز علمی، نظامیه‌ها و رصدخانه‌ها",
                "فصل ۲: سهم دانشمندان ایرانی و مسلمان در ریاضیات، نجوم، طب و فلسفه",
                "فصل ۳: تاریخ تحول آموزش و پرورش ایران از مکتب‌خانه‌ها تا دارالفنون و دانشگاه"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_farhangian_ayat_ahkam",
            subjectId = "farhangian",
            gradeLevel = 2,
            ministryCode = "FAR-REL",
            title = "آیات، روایات و احکام گزینش و مصاحبه تخصصی فرهنگیان",
            gradeBadge = "آیات و احکام",
            editionYear = "جمع‌آوری جامع پرسش‌های پرتکرار آزمون کتبی و مصاحبه گزینش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/110219.pdf",
            officialChapters = listOf(
                "بخش ۱: پیام آیات دهم و یازدهم مرتبط با هدایت، امامت، اخلاص و تفکر",
                "بخش ۲: احکام مبتلابه و پرتکرار گزینش (نماز، روزه، ولایت فقیه، خمس، غسل)",
                "بخش ۳: مسائل روز، قانون اساسی، تاریخ اسلام و سند تحول بنیادین"
            )
        ),
        OfficialTextbookPdf(
            bookId = "pdf_general_10_11_12",
            subjectId = "general_humanities",
            gradeLevel = 4,
            ministryCode = "112226",
            title = "سلامت و بهداشت ۱۲، هویت اجتماعی ۱۲، محیط زیست ۱۱ و سواد رسانه‌ای ۱۰",
            gradeBadge = "دروس نهایی",
            editionYear = "چاپ ۱۴۰۳ تا ۱۴۰۵ آموزش و پرورش",
            officialChapPdfUrl = "http://chap.sch.ir/sites/default/files/lbooks/1403-1404/112226.pdf",
            officialChapters = listOf(
                "کتاب ۱: سلامت و بهداشت دوازدهم (فرمول BMI، بیماری‌های واگیر و غیرواگیر، تغذیه سالم)",
                "کتاب ۲: هویت اجتماعی دوازدهم و مدیریت خانواده و سبک زندگی دوازدهم",
                "کتاب ۳: انسان و محیط زیست یازدهم (آب مجازی، ردپای محیط‌زیستی، انرژی‌های پاک)",
                "کتاب ۴: تفکر و سواد رسانه‌ای دهم (فنون اقناع، کلیشه‌سازی و رژیم مصرف رسانه‌ای)"
            )
        )
    )

    fun getBookForSubjectAndGrade(subjectId: String, gradeLevel: Int): OfficialTextbookPdf {
        return allBooks.firstOrNull { it.subjectId == subjectId && it.gradeLevel == gradeLevel }
            ?: allBooks.firstOrNull { it.subjectId == subjectId }
            ?: allBooks.first()
    }

    fun getBooksForSubject(subjectId: String): List<OfficialTextbookPdf> {
        return allBooks.filter { it.subjectId == subjectId }.sortedBy { it.gradeLevel }
    }
}

/**
 * تولیدکننده فایل PDF چندصفحه‌ای با فونت رسمی وزیرمتن، کادربندی استاندارد دولایه، راست‌چین دقیق و گرافیک کتاب درسی
 */

/**
 * کتابخانه جامع کتاب‌های درسی و منابع رسمی کنکور انسانی و فرهنگیان
 * با جست‌وجو، فیلتر پایه و دسترسی مستقیم به درسنامه‌ها (بدون فایل‌های غیرکاربردی PDF)
 */
@Composable
fun LibraryAndResourcesCatalogView(
    allLessons: List<ZeroLesson>,
    onOpenLesson: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val themeController = com.example.ui.theme.LocalAppThemeController.current
    val allBooks = remember { TextbookPdfCatalog.allBooks }
    var searchQuery by remember { mutableStateOf("") }
    var selectedGradeFilter by remember { mutableIntStateOf(0) } // 0=All, 2=10th, 3=11th, 4=12th, 5=Farhangian, 1=Base
    var expandedBookId by remember { mutableStateOf<String?>(null) }

    val filteredBooks = remember(allBooks, searchQuery, selectedGradeFilter) {
        allBooks.filter { book ->
            val matchesFilter = when (selectedGradeFilter) {
                1 -> book.gradeLevel == 1
                2 -> book.gradeLevel == 2 && book.subjectId != "farhangian"
                3 -> book.gradeLevel == 3 && book.subjectId != "farhangian"
                4 -> book.gradeLevel == 4 && book.subjectId != "farhangian"
                5 -> book.subjectId == "farhangian"
                else -> true
            }
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                book.title.contains(q, ignoreCase = true) ||
                book.ministryCode.contains(q, ignoreCase = true) ||
                book.editionYear.contains(q, ignoreCase = true) ||
                book.officialChapters.any { it.contains(q, ignoreCase = true) }
            matchesFilter && matchesSearch
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("library_resources_catalog_view"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "library_header") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = themeController.tr(
                                    "کتابخانه و منابع رسمی کنکور و فرهنگیان",
                                    "Official Textbooks & Resources Library"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = BidiFormatter.applyPreferredDigits(
                                    themeController.tr(
                                        "${filteredBooks.size} کتاب و منبع رسمی با سرفصل مصوب و مطالعه مستقیم درسنامه‌ها",
                                        "${filteredBooks.size} official textbooks with ministry code & direct lesson access"
                                    )
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = BidiFormatter.applyPreferredDigits("${allBooks.size} جلد"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_search_field"),
                        placeholder = {
                            Text(
                                text = themeController.tr("جستجو در نام کتاب، کد یا سرفصل...", "Search books, codes, chapters..."),
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "پاک کردن",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Grade Filters
                    val filterOptions = listOf(
                        0 to themeController.tr("همه کتاب‌ها", "All"),
                        1 to themeController.tr("پیش‌نیازها", "Base"),
                        2 to themeController.tr("پایه دهم", "Grade 10"),
                        3 to themeController.tr("پایه یازدهم", "Grade 11"),
                        4 to themeController.tr("پایه دوازدهم", "Grade 12"),
                        5 to themeController.tr("فرهنگیان", "Farhangian")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filterOptions.forEach { (filterVal, label) ->
                            val isSelected = selectedGradeFilter == filterVal
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedGradeFilter = filterVal }
                                    .testTag("library_filter_$filterVal"),
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        items(filteredBooks, key = { it.bookId }) { book ->
            val isExpanded = expandedBookId == book.bookId
            val isDark = isSystemInDarkTheme()
            val normalizedBookSubj = when (book.subjectId) {
                "arooz" -> "fonoon"
                "logic" -> "philosophy"
                "negaresh" -> "farsi"
                else -> book.subjectId
            }
            val (bookPrimary, bookSecondary, _) = SubjectDesignSystem.getBookGradePalette(
                subjectId = normalizedBookSubj,
                gradeLevel = book.gradeLevel,
                isDark = isDark
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("library_book_card_${book.bookId}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, bookPrimary.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bookPrimary.copy(alpha = 0.04f))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BespokeTextbookCoverBadge(
                                subjectId = normalizedBookSubj,
                                gradeLevel = book.gradeLevel,
                                badgeText = book.gradeBadge,
                                isDark = isDark
                            )

                            Column {
                                Text(
                                    text = book.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = BidiFormatter.applyPreferredDigits("کد وزارت: ${book.ministryCode} • ${book.editionYear}"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = bookPrimary.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, bookPrimary.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = book.gradeBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = bookPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (isExpanded) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bookPrimary.copy(alpha = 0.07f),
                            border = BorderStroke(0.9.dp, bookPrimary.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "سرفصل‌های رسمی مصوب (کلیک جهت مطالعه درسنامه):",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = bookPrimary
                                )
                                val bookLessons = allLessons.filter {
                                    it.normalizedSubjectId() == normalizedBookSubj &&
                                        it.subcategoryFolder().first == book.gradeLevel
                                }.ifEmpty {
                                    allLessons.filter { it.normalizedSubjectId() == normalizedBookSubj }
                                }
                                book.officialChapters.forEachIndexed { i, ch ->
                                    val chKeywords = ch.substringAfter(":").trim().split("،", " ", "(", ")").filter { it.length >= 3 }
                                    val matchedLesson = bookLessons.firstOrNull { l ->
                                        chKeywords.any { kw -> l.title.contains(kw) || l.subtitle.contains(kw) }
                                    } ?: bookLessons.getOrNull(i.coerceAtMost((bookLessons.size - 1).coerceAtLeast(0)))
                                        ?: allLessons.firstOrNull { it.normalizedSubjectId() == normalizedBookSubj }

                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                if (matchedLesson != null) onOpenLesson(matchedLesson.id)
                                            },
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(0.7.dp, bookPrimary.copy(alpha = 0.22f)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = BidiFormatter.applyPreferredDigits("${i + 1}. $ch"),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = "مطالعه درس",
                                                tint = bookPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                val targetLesson = allLessons.firstOrNull {
                                    it.normalizedSubjectId() == normalizedBookSubj &&
                                        it.subcategoryFolder().first == book.gradeLevel
                                } ?: allLessons.firstOrNull {
                                    it.normalizedSubjectId() == normalizedBookSubj
                                }
                                if (targetLesson != null) {
                                    onOpenLesson(targetLesson.id)
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = bookPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = themeController.tr("مطالعه درسنامه‌های این کتاب", "Study Book Lessons"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                expandedBookId = if (isExpanded) null else book.bookId
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, bookPrimary.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (isExpanded) {
                                    themeController.tr("بستن سرفصل‌ها", "Hide")
                                } else {
                                    BidiFormatter.applyPreferredDigits(
                                        themeController.tr("${book.officialChapters.size} فصل", "${book.officialChapters.size} Ch")
                                    )
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = bookPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
