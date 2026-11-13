package com.aistudio.konkoorensani.fhkzqp.ui.screens

import androidx.activity.compose.BackHandler
import kotlinx.coroutines.launch
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import com.aistudio.konkoorensani.fhkzqp.ui.components.jellyBounce
import com.aistudio.konkoorensani.fhkzqp.ui.components.jellyHorizontalBounce
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiObjects
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.ui.platform.LocalUriHandler
import com.aistudio.konkoorensani.fhkzqp.ui.theme.BespokeSubjectEmblemIcon
import com.aistudio.konkoorensani.fhkzqp.ui.theme.BespokeTextbookCoverBadge
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectBespokeCanvasPattern
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectDesignSystem
import com.aistudio.konkoorensani.fhkzqp.ui.theme.SubjectDesignToken
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.ui.res.painterResource
import com.aistudio.konkoorensani.fhkzqp.R
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.SubjectCatalog
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.cleanLessonExplanation
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.SubjectMeta
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.drawscope.Stroke
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.ZeroLesson
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.officialTextbookReference
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.prerequisiteGradeAndCourseInfo
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.prerequisiteStepOrder
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.subcategoryFolder
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.normalizedSubjectId
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.getPrerequisiteLinks
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.MinusZeroLearningEngine
import com.aistudio.konkoorensani.fhkzqp.ui.AppTab
import com.aistudio.konkoorensani.fhkzqp.ui.KonkoorUiState
import com.aistudio.konkoorensani.fhkzqp.ui.components.BiDiText
import com.aistudio.konkoorensani.fhkzqp.ui.components.BidiFormatter
import com.aistudio.konkoorensani.fhkzqp.ui.components.SmartDiagramAndFormulaBlock
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.TextButton
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.AdvancedMnemonicEngine
import com.aistudio.konkoorensani.fhkzqp.ui.components.LessonInteractiveVisualCard
import com.aistudio.konkoorensani.fhkzqp.ui.components.SimpleJargonDictionaryCard
import com.aistudio.konkoorensani.fhkzqp.ui.components.SlowLearnerSuperMethodCard
import com.aistudio.konkoorensani.fhkzqp.ui.components.WorkedExampleVisualDiagram
import com.aistudio.konkoorensani.fhkzqp.ui.components.ExamNuanceAnalysisCard
import com.aistudio.konkoorensani.fhkzqp.ui.components.GoldenKeyPointCalloutCard
import com.aistudio.konkoorensani.fhkzqp.ui.theme.AppColorPalette
import com.aistudio.konkoorensani.fhkzqp.ui.components.GoldenPointLevel
import com.aistudio.konkoorensani.fhkzqp.ui.components.TrafficLightsLessonSummaryCard
import com.aistudio.konkoorensani.fhkzqp.ui.components.MasterFiveSubjectsMethodsCard
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.MiniCheckQuestion
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.QuizQuestionItem
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.FlashcardAndQuizBank
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.NahaeeExamsAndTarmimArchive
import com.aistudio.konkoorensani.fhkzqp.ui.components.FiveSubjectsMethodRepository
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Highlight
import com.aistudio.konkoorensani.fhkzqp.ui.theme.AppThemeController
import com.aistudio.konkoorensani.fhkzqp.ui.theme.LocalAppThemeController
import com.aistudio.konkoorensani.fhkzqp.ui.theme.LocalResponsiveDimens

fun getSubjectIcon(subjectId: String): androidx.compose.ui.graphics.vector.ImageVector = when (subjectId) {
    "math" -> Icons.Default.Calculate
    "arabic" -> Icons.Default.Translate
    "english" -> Icons.Default.Language
    "fonoon" -> Icons.Default.AutoStories
    "arooz" -> Icons.Default.MusicNote
    "sociology" -> Icons.Default.Groups
    "psychology" -> Icons.Default.Psychology
    "economics" -> Icons.Default.AccountBalance
    "philosophy" -> Icons.Default.Balance
    "logic" -> Icons.Default.Lightbulb
    "history" -> Icons.Default.HistoryEdu
    "geography" -> Icons.Default.Explore
    "dini" -> Icons.Default.Spa
    "farsi" -> Icons.Default.Draw
    "negaresh" -> Icons.Default.Draw
    "farhangian" -> Icons.Default.School
    "social_identity" -> Icons.Default.Favorite
    "general_humanities" -> Icons.Default.Favorite
    "media_environment" -> Icons.Default.Favorite
    "study_methods" -> Icons.Default.Psychology
    "history_geo" -> Icons.Default.HistoryEdu
    "social_psych_econ" -> Icons.Default.Groups
    else -> Icons.Default.MenuBook
}

data class SubjectGradeDropdownItem(
    val gradeLevel: Int, // 1: پایه ۱ تا ۹، 2: دهم، 3: یازدهم، 4: دوازدهم/نهایی
    val title: String,
    val subtitle: String,
    val badge: String
)

fun getSubjectGradeDropdownItems(subjectId: String): List<SubjectGradeDropdownItem> = when (subjectId) {
    "fonoon", "arooz" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 1,
            title = "پیش‌نیاز عروض و آرایه‌ها (از منفی صفر)",
            subtitle = "تقطیع هجایی با کف‌زدن، علامت‌گذاری U و خط، و آموزش ۲۴ آرایه ادبی",
            badge = "پیش‌نیاز"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "علوم و فنون ۱ و عروض ۱ (پایه دهم)",
            subtitle = "چاپ ۱۴۰۳ — سبک خراسانی، سجع و جناس، تقطیع و اوزان دهم و قافیه",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "علوم و فنون ۲ و عروض ۲ (پایه یازدهم)",
            subtitle = "چاپ ۱۴۰۴ — سبک عراقی، تشبیه و استعاره، اوزان همسان و دولختی",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "علوم و فنون ۳ و عروض ۳ (پایه دوازدهم)",
            subtitle = "چاپ ۱۴۰۵ — سبک هندی، ایهام و بدیع، اوزان دوری، اختیارات شاعری و نهایی",
            badge = "پایه دوازدهم"
        )
    )
    "math" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 1,
            title = "پیش‌نیاز ریاضی (پایه ۱ تا ۹)",
            subtitle = "جدول ضرب، جمع و تفریق کسرها، اعداد علامت‌دار و اول ابتدایی تا نهم",
            badge = "پیش‌نیاز"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "ریاضی و آمار ۱ (پایه دهم)",
            subtitle = "چاپ ۱۴۰۳ — معادله درجه دوم، حل مسئله، تابع و آمار توصیفی",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "ریاضی و آمار ۲ (پایه یازدهم)",
            subtitle = "چاپ ۱۴۰۴ — آشنایی با منطق، استدلال ریاضی و آمار تحلیلی",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "ریاضی و آمار ۳ (پایه دوازدهم)",
            subtitle = "چاپ ۱۴۰۵ — شمارش، احتمال، الگو و سری‌های زمانی ویژه نهایی",
            badge = "پایه دوازدهم"
        )
    )
    "philosophy", "logic" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "منطق کامل به زبان خودمونی (پایه دهم)",
            subtitle = "چاپ ۱۴۰۳ — درس ۱ تا ۱۰: تصورات، تصدیقات، مربع تقابل و قیاس اقترانی",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "فلسفه ۱ کامل (پایه یازدهم)",
            subtitle = "چاپ ۱۴۰۴ — درس ۱ تا ۱۲: چیستی فلسفه، معرفت‌شناسی و سیر تفکر",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "فلسفه ۲ کامل (پایه دوازدهم)",
            subtitle = "چاپ ۱۴۰۵ — درس ۱ تا ۱۱: هستی و چیستی، علیت، حکمت متعالیه و نهایی",
            badge = "پایه دوازدهم"
        )
    )
    "economics" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "اقتصاد دهم (مفاهیم و متن کتاب)",
            subtitle = "چاپ ۱۴۰۳ — کسب‌وکار، اصول بازار، عرضه و تقاضا، پول و بانکداری",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 1,
            title = "مسائل ریاضی و محاسباتی اقتصاد",
            subtitle = "تکنیک‌های ۵ ثانیه‌ای و بدون فرمول حل مسائل مالیات، استهلاک و درآمد",
            badge = "مسائل کنکور"
        )
    )
    "psychology" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "روان‌شناسی یازدهم (بخش ۱: شناخت و ادراک)",
            subtitle = "چاپ ۱۴۰۴ — تعریف، روش‌ها، مراحل رشد، احساس، توجه و ادراک",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "روان‌شناسی یازدهم (بخش ۲: حافظه، انگیزش و سلامت)",
            subtitle = "چاپ ۱۴۰۴ — انواع حافظه، خطاها، حل مسئله، تصمیم‌گیری و سلامت روان",
            badge = "پایه یازدهم"
        )
    )
    "sociology" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "جامعه‌شناسی ۱ (پایه دهم)",
            subtitle = "چاپ ۱۴۰۳ — کنش اجتماعی، پدیده‌ها، هویت، جامعه‌پذیری و کج‌روی",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "جامعه‌شناسی ۲ (پایه یازدهم)",
            subtitle = "چاپ ۱۴۰۴ — فرهنگ جهانی، غرب، امپریالیسم و بیداری اسلامی",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "جامعه‌شناسی ۳ (پایه دوازدهم)",
            subtitle = "چاپ ۱۴۰۵ — ۳ رویکرد تبیینی، تفسیری و انتقادی ویژه امتحان نهایی",
            badge = "پایه دوازدهم"
        )
    )
    "history" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "تاریخ ۱ (ایران و جهان باستان — دهم)",
            subtitle = "چاپ ۱۴۰۳ — پیدایش تمدن‌ها، سلسله‌های هخامنشی، اشکانی و ساسانی",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "تاریخ ۲ (اسلام و ایران تا صفویه — یازدهم)",
            subtitle = "چاپ ۱۴۰۴ — ظهور اسلام، خلافت‌ها، حکومت‌های ایرانی و دوره صفوی",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "تاریخ ۳ (ایران و جهان معاصر — دوازدهم)",
            subtitle = "چاپ ۱۴۰۵ — قاجار، مشروطه، پهلوی، انقلاب اسلامی و نهایی",
            badge = "پایه دوازدهم"
        )
    )
    "geography" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "جغرافیای ۱ (جغرافیای ایران — دهم)",
            subtitle = "چاپ ۱۴۰۳ — نقشه‌خوانی، ناهمواری‌ها، آب‌وهوا و منابع آب ایران",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "جغرافیای ۲ (جغرافیای ناحیه‌ای — یازدهم)",
            subtitle = "چاپ ۱۴۰۴ — نواحی طبیعی، سیاسی و اقتصادی جهان",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "جغرافیای ۳ (جغرافیای کاربردی — دوازدهم)",
            subtitle = "چاپ ۱۴۰۵ — سامانه‌های اطلاعات جغرافیایی، مخاطرات و نهایی",
            badge = "پایه دوازدهم"
        )
    )
    "arabic" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 1,
            title = "پیش‌نیاز عربی (پایه ۷ تا ۹)",
            subtitle = "صرف ۱۴ صیغه با کد انگشتان دست، ضمایر و تشخیص اسم و فعل",
            badge = "پیش‌نیاز"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "عربی زبان قرآن ۱ (پایه دهم)",
            subtitle = "چاپ ۱۴۰۳ — اوزان ثلاثی مزید، عدد و معدود و جمله اسمیه و فعلیه",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "عربی زبان قرآن ۲ (پایه یازدهم)",
            subtitle = "چاپ ۱۴۰۴ — اسم تفضیل و مکان، شبیه، شرط و افعال ناقصه",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "عربی زبان قرآن ۳ (پایه دوازدهم)",
            subtitle = "چاپ ۱۴۰۵ — حروف مشبهة بالفعل، لای نفی جنس، حال و استثنا ویژه نهایی",
            badge = "پایه دوازدهم"
        )
    )
    "english" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 1,
            title = "پیش‌نیاز زبان انگلیسی (پایه ۷ تا ۹)",
            subtitle = "Prospect 1, 2, 3 — زمان‌های اصلی و گرامر پایه‌ای جمله‌سازی",
            badge = "پیش‌نیاز"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "زبان انگلیسی ۱ Vision 1 (پایه دهم)",
            subtitle = "چاپ ۱۴۰۳ — صفات تفضیلی و عالی، زمان آینده و گرامر دهم",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "زبان انگلیسی ۲ Vision 2 (پایه یازدهم)",
            subtitle = "چاپ ۱۴۰۴ — مصدر Gerund، ضمایر موصولی و جملات مرکب",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "زبان انگلیسی ۳ Vision 3 (پایه دوازدهم)",
            subtitle = "چاپ ۱۴۰۵ — مجهول، جملات شرطی، تگ کوئسشن و امتحان نهایی",
            badge = "پایه دوازدهم"
        )
    )
    "dini" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "دین و زندگی ۱ (پایه دهم)",
            subtitle = "چاپ ۱۴۰۳ — درس ۱ تا ۱۲: هدف آفرینش، فرجام انسان و برزخ",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "دین و زندگی ۲ (پایه یازدهم)",
            subtitle = "چاپ ۱۴۰۴ — درس ۱ تا ۱۴: هدایت مستمر، امامت و مرجعیت دینی",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "دین و زندگی ۳ (پایه دوازدهم)",
            subtitle = "چاپ ۱۴۰۵ — درس ۱ تا ۱۰: مراتب توحید، اخلاص و قضا و قدر ویژه نهایی",
            badge = "پایه دوازدهم"
        )
    )
    "farsi" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 1,
            title = "پیش‌نیاز فارسی و دستور زبان جامع (۱ تا ۹)",
            subtitle = "نقش کلمات، ساختمان واژه، ترکیب‌های وصفی و اضافی از پایه",
            badge = "پیش‌نیاز"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "فارسی و نگارش ۱ (پایه دهم)",
            subtitle = "چاپ ۱۴۰۳ — قلمرو زبانی، ادبی و فکری درس‌های دهم",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "فارسی و نگارش ۲ (پایه یازدهم)",
            subtitle = "چاپ ۱۴۰۴ — واژگان، املا، تاریخ ادبیات و قرابت معنایی یازدهم",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "فارسی و نگارش ۳ (پایه دوازدهم)",
            subtitle = "چاپ ۱۴۰۵ — آمادگی ۲۰ امتحان نهایی و قالب‌های نگارش نهایی",
            badge = "پایه دوازدهم"
        )
    )
    "farhangian" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "مهارت‌های معلمی استاد قرائتی",
            subtitle = "دفترچه اختصاصی فرهنگیان ۱۴۰۶ — فصول ۱، ۲ و ۳ کتاب",
            badge = "دفترچه فرهنگیان"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "تعلیم و تربیت در اسلام (شهید مطهری)",
            subtitle = "منبع رسمی مصوب سازمان سنجش — عقل، عادت، تقوا و کرامت نفس",
            badge = "منبع رسمی سنجش"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "هوش و استعداد معلمی و تحلیلی",
            subtitle = "تحلیل متن، استدلال منطقی، درک ریاضی و تجسم فضایی",
            badge = "دفترچه فرهنگیان"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "فرهنگ و تمدن اسلام و ایران",
            subtitle = "گزیده منابع رسمی اعلامی سازمان سنجش — دارالفنون و تاریخ آموزش",
            badge = "فرهنگ و تمدن"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "آیات، روایات و پیام‌های دین و زندگی",
            subtitle = "مفاهیم توحید، امامت، اخلاص، تعلیم و احکام گزینش",
            badge = "آیات و احکام"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "سوالات کانون ارزیابی و مصاحبه حضوری",
            subtitle = "سناریوهای کلاسداری، گزینش عقیدتی-سیاسی و احکام",
            badge = "مصاحبه و گزینش"
        )
    )
    "negaresh" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "نگارش ۱ (پایه دهم)",
            subtitle = "چاپ ۱۴۰۳ — گزارش‌نویسی، توصیف و عینک نوشتن",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "نگارش ۲ (پایه یازدهم)",
            subtitle = "چاپ ۱۴۰۴ — زندگینامه‌نویسی، سفرنامه و نوشتن خلاق",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "نگارش ۳ (پایه دوازدهم — نهایی ۲۰)",
            subtitle = "چاپ ۱۴۰۵ — مثل‌نویسی، نقد و تحلیل و قالب آماده انشا",
            badge = "پایه دوازدهم"
        )
    )
    "social_identity" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "هویت اجتماعی دوازدهم (فصل ۱ تا ۳)",
            subtitle = "چاپ ۱۴۰۵ — کنش اجتماعی، هویت فردی و اجتماعی و بازتولید هویت",
            badge = "پایه دوازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "هویت اجتماعی دوازدهم (فصل ۴ تا ۶)",
            subtitle = "چاپ ۱۴۰۵ — تحرک اجتماعی، هویت ملی ایرانی-اسلامی و جهانی‌شدن",
            badge = "پایه دوازدهم"
        )
    )
    "general_humanities" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "سلامت و بهداشت دوازدهم (بخش ۱: تغذیه و سلامت)",
            subtitle = "چاپ ۱۴۰۵ — ابعاد سلامت، نمایه توده بدنی BMI و تغذیه سالم",
            badge = "پایه دوازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "سلامت و بهداشت دوازدهم (بخش ۲: پیشگیری از بیماری‌ها)",
            subtitle = "چاپ ۱۴۰۵ — بیماری‌های غیرواگیر، واگیر، بهداشت روان و نهایی",
            badge = "پایه دوازدهم"
        )
    )
    "media_environment" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "تفکر و سواد رسانه‌ای دهم",
            subtitle = "چاپ ۱۴۰۳ — رژیم مصرف، فنون اقناع و تفکر انتقادی",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "انسان و محیط زیست یازدهم",
            subtitle = "چاپ ۱۴۰۴ — آب مجازی، ردپای بوم‌شناختی، خاک، هوا و پسماند",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "مدیریت خانواده و سبک زندگی دوازدهم",
            subtitle = "چاپ ۱۴۰۵ — ازدواج آگاهانه، اقتصاد خانواده و مدیریت زمان",
            badge = "پایه دوازدهم"
        )
    )
    "study_methods" -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 1,
            title = "تکنیک فاینمن، بازیابی فعال و جعبه لایتنر",
            subtitle = "علم عصب‌شناسی یادگیری، منحنی فراموشی ابینگهاوس و مرور ۱-۳-۷-۳۰",
            badge = "یادگیری علمی"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "تندخوانی، خلاصه‌نویسی کرنل و نقشه ذهنی",
            subtitle = "افزایش ۳ برابری سرعت مطالعه دروس حفظی و مفهومی انسانی",
            badge = "تندخوانی"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "مهندسی تست‌زنی کنکور (ضربدر-منها) و بیست نهایی",
            subtitle = "مدیریت زمان دفترچه انسانی، مهندسی معکوس گزینه‌ها و مصاحبه فرهنگیان",
            badge = "تست‌زنی کنکور"
        )
    )
    else -> listOf(
        SubjectGradeDropdownItem(
            gradeLevel = 2,
            title = "پایه دهم (چاپ ۱۴۰۳)",
            subtitle = "سرفصل کامل پایه دهم ویژه کنکور و نهایی",
            badge = "پایه دهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 3,
            title = "پایه یازدهم (چاپ ۱۴۰۴)",
            subtitle = "سرفصل کامل پایه یازدهم ویژه کنکور و نهایی",
            badge = "پایه یازدهم"
        ),
        SubjectGradeDropdownItem(
            gradeLevel = 4,
            title = "پایه دوازدهم (چاپ ۱۴۰۵)",
            subtitle = "سرفصل کامل پایه دوازدهم ویژه کنکور و نهایی",
            badge = "پایه دوازدهم"
        )
    )
}

data class SubjectGradeSubFolderUi(
    val gradeLevel: Int = 2,
    val folderTitle: String,
    val badge: String,
    val lessons: List<ZeroLesson>
)

data class StudySubjectUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val progress: Int,
    val categoryGroup: String = "specialty",
    val gradeFolders: List<SubjectGradeSubFolderUi> = emptyList()
)

fun resolveSubjectCategoryGroup(subjectId: String): String = when (subjectId) {
    "math", "economics", "fonoon", "arabic",
    "history", "geography", "sociology", "philosophy", "psychology" -> "specialty"
    "farhangian" -> "farhangian"
    else -> "general" // "farsi", "english", "dini", "general_humanities"
}

fun buildGradeSubFoldersForSubject(
    subjectId: String,
    allLessons: List<ZeroLesson>
): List<SubjectGradeSubFolderUi> {
    val subjectLessons = allLessons
        .filter { it.normalizedSubjectId() == subjectId }
        .sortedWith(
            compareBy<ZeroLesson>(
                { it.subcategoryFolder().first },
                { it.orderIndex }
            )
        )
    return subjectLessons
        .groupBy { lesson ->
            val (gradeNum, folderName) = lesson.subcategoryFolder()
            val resolvedName = folderName.ifBlank {
                when (gradeNum) {
                    1 -> "پوشه مبانی پایه و پیش‌نیاز"
                    2 -> "پوشه کتاب پایه دهم"
                    3 -> "پوشه کتاب پایه یازدهم"
                    4 -> "پوشه کتاب پایه دوازدهم"
                    5 -> "💎 نکات ریز و جمع‌بندی کنکوری"
                    else -> "پوشه سرفصل‌های آموزشی"
                }
            }
            gradeNum to resolvedName
        }
        .map { (gradeAndTitle, groupLessons) ->
            val (gradeNum, folderTitle) = gradeAndTitle
            val countFa = BidiFormatter.applyPreferredDigits(groupLessons.size.toString())
            SubjectGradeSubFolderUi(
                gradeLevel = gradeNum,
                folderTitle = folderTitle,
                badge = "$countFa درس",
                lessons = groupLessons
            )
        }
}

private val HomeBackground: Color
    @Composable get() = MaterialTheme.colorScheme.background

private val HomePrimary: Color
    @Composable get() = MaterialTheme.colorScheme.primary

private val HomeOnPrimary: Color
    @Composable get() = MaterialTheme.colorScheme.onPrimary

private val HomeText: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface

private val HomeMuted: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

private val HomeBorder: Color
    @Composable get() = MaterialTheme.colorScheme.outlineVariant

private val HomeGreen: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    uiState: KonkoorUiState,
    studentDisplayName: String? = null,
    onSelectSubjectForLessons: (String) -> Unit,
    onOpenLesson: (String?) -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onSelectGradeFilter: (Int) -> Unit = {},
    onSelectSubjectAndGrade: (String, Int) -> Unit = { _, _ -> },
    onSaveLessonState: (ZeroLesson, Boolean, Boolean, String, Int) -> Unit = { _, _, _, _, _ -> }
) {
    // 1. If a lesson is open, render LessonDetailView directly
    val activeLesson = remember(uiState.allLessons, uiState.activeLessonId) {
        uiState.allLessons.find { it.id == uiState.activeLessonId }
    }
    if (activeLesson != null) {
        LessonDetailView(
            lesson = activeLesson,
            allLessons = uiState.allLessons,
            progress = uiState.lessonProgressMap[activeLesson.id],
            onBack = { onOpenLesson(null) },
            onNavigateToLesson = { targetId -> onOpenLesson(targetId) },
            onSaveState = { isCompleted, isBookmarked, note, mastery ->
                onSaveLessonState(activeLesson, isCompleted, isBookmarked, note, mastery)
            }
        )
        return
    }

    // 2. If a specific subject is selected while on Home, render ZeroLessonsScreen
    if (uiState.selectedSubjectId != "all") {
        ZeroLessonsScreen(
            uiState = uiState,
            onSelectSubject = { onSelectSubjectForLessons(it) },
            onOpenLesson = { onOpenLesson(it) },
            onSaveLessonState = onSaveLessonState
        )
        return
    }

    val themeController = LocalAppThemeController.current
    val digitMode = themeController.usePersianDigits
    val startLevel = themeController.learningStartLevel
    val fontRevision = themeController.fontRevision

    val nextLesson = remember(uiState.allLessons, uiState.lessonProgressMap, startLevel) {
        val uncompleted = uiState.allLessons.filter { lesson ->
            uiState.lessonProgressMap[lesson.id]?.isCompleted != true
        }
        val preferredGrade = when (startLevel) {
            "BEGINNER" -> 2
            "INTERMEDIATE" -> 3
            "ADVANCED" -> 4
            else -> 1 // MINUS_ZERO
        }
        uncompleted.firstOrNull { it.subcategoryFolder().first == preferredGrade }
            ?: uncompleted.firstOrNull { it.subcategoryFolder().first >= preferredGrade }
            ?: uncompleted.firstOrNull()
            ?: uiState.allLessons.firstOrNull()
    }

    val lastStudiedOrBookmarkedLesson = remember(uiState.allLessons, uiState.lessonProgressMap, nextLesson) {
        uiState.allLessons.firstOrNull { uiState.lessonProgressMap[it.id]?.isBookmarked == true }
            ?: uiState.allLessons.lastOrNull { uiState.lessonProgressMap[it.id]?.isCompleted == true }
            ?: nextLesson
    }

    val currentSubjectTitle = remember(nextLesson, digitMode, fontRevision) {
        if (nextLesson != null) {
            SubjectCatalog.getSubjectById(nextLesson.normalizedSubjectId()).shortTitle.ifBlank {
                SubjectCatalog.getSubjectById(nextLesson.normalizedSubjectId()).title.substringAfter(". ")
            }
        } else {
            "عربی"
        }
    }

    val currentLessonTitle = remember(nextLesson, digitMode, fontRevision) {
        nextLesson?.title ?: "درس ۱: عربی (از منفی صفر)"
    }

    val dailyProgressPct = remember(uiState.overallProgressFraction, uiState.studyTasks) {
        val taskProgress = if (uiState.studyTasks.isNotEmpty()) {
            (uiState.studyTasks.count { it.isCompleted } * 100) / uiState.studyTasks.size
        } else 0
        val lessonPct = (uiState.overallProgressFraction * 100).toInt()
        maxOf(taskProgress, lessonPct).coerceIn(0, 100)
    }

    val studySubjects = remember(uiState.subjects, uiState.allLessons, uiState.lessonProgressMap, digitMode, fontRevision) {
        uiState.subjects.map { sub ->
            val pct = (uiState.subjectProgressFraction(sub.id) * 100).toInt().coerceIn(0, 100)
            val cleanTitle = sub.shortTitle.ifBlank { sub.title.substringAfter(". ") }
            val subFolders = buildGradeSubFoldersForSubject(sub.id, uiState.allLessons)
            val lessonsCount = subFolders.sumOf { it.lessons.size }
            val countStr = BidiFormatter.applyPreferredDigits(lessonsCount.toString())
            val foldersCountStr = BidiFormatter.applyPreferredDigits(subFolders.size.toString())
            StudySubjectUi(
                id = sub.id,
                title = BidiFormatter.applyPreferredDigits(cleanTitle),
                subtitle = BidiFormatter.applyPreferredDigits("$foldersCountStr زیرپوشه • $countStr درس • ${sub.konkoorCoefficient}"),
                progress = pct,
                categoryGroup = resolveSubjectCategoryGroup(sub.id),
                gradeFolders = subFolders
            )
        }
    }

    val cleanStudentName = remember(studentDisplayName) {
        studentDisplayName?.substringBefore("@")?.takeIf { it.isNotBlank() } ?: "دانش‌آموز عزیز"
    }

    val currentSubjectId = remember(nextLesson) {
        nextLesson?.normalizedSubjectId() ?: "arabic"
    }

    val continueSubjectTitle = remember(lastStudiedOrBookmarkedLesson, currentSubjectTitle, digitMode) {
        if (lastStudiedOrBookmarkedLesson != null) {
            SubjectCatalog.getSubjectById(lastStudiedOrBookmarkedLesson.normalizedSubjectId()).shortTitle.ifBlank {
                SubjectCatalog.getSubjectById(lastStudiedOrBookmarkedLesson.normalizedSubjectId()).title.substringAfter(". ")
            }
        } else {
            currentSubjectTitle
        }
    }
    val continueLessonTitle = remember(lastStudiedOrBookmarkedLesson, currentLessonTitle, digitMode) {
        lastStudiedOrBookmarkedLesson?.title ?: currentLessonTitle
    }

    StudyFirstHomeScreen(
        dateText = BidiFormatter.applyPreferredDigits("برنامه مطالعاتی کنکور انسانی و فرهنگیان ۱۴۰۶"),
        studentName = cleanStudentName,
        currentSubject = BidiFormatter.applyPreferredDigits(currentSubjectTitle),
        currentLesson = BidiFormatter.applyPreferredDigits(currentLessonTitle),
        continueSubject = BidiFormatter.applyPreferredDigits(continueSubjectTitle),
        continueLesson = BidiFormatter.applyPreferredDigits(continueLessonTitle),
        currentSubjectId = currentSubjectId,
        dailyProgress = dailyProgressPct,
        completedLessonsCount = uiState.completedLessonsCount,
        totalLessonsCount = uiState.totalLessonsCount,
        masteredCardsCount = uiState.masteredFlashcardsCount,
        completedLessonsToday = uiState.completedLessonsToday,
        focusMinutesToday = uiState.focusMinutesToday,
        currentStreak = uiState.currentStreak,
        reviewDueCount = uiState.reviewDueCount,
        subjects = studySubjects,
        onStartStudy = {
            if (nextLesson != null) {
                onOpenLesson(nextLesson.id)
            } else {
                onNavigateTab(AppTab.LESSONS)
            }
        },
        onContinueStudy = {
            val target = lastStudiedOrBookmarkedLesson ?: nextLesson
            if (target != null) {
                onOpenLesson(target.id)
            } else {
                onNavigateTab(AppTab.LESSONS)
            }
        },
        onOpenSubject = { subjectUi ->
            onSelectSubjectForLessons(subjectUi.id)
        },
        onSelectSubjectById = { subId ->
            onSelectSubjectForLessons(subId)
        },
        onOpenAllSubjects = {
            onNavigateTab(AppTab.LESSONS)
        },
        onOpenPlanner = {
            onNavigateTab(AppTab.PLANNER)
        },
        onOpenTests = {
            onNavigateTab(AppTab.PRACTICE)
        },
        onOpenMore = {
            onNavigateTab(AppTab.COUNSELING)
        },
        onOpenLab = {
            onNavigateTab(AppTab.LAB)
        },
        onOpenRoadmap = {
            onNavigateTab(AppTab.ROADMAP)
        },
        onOpenLessonById = { lessonId ->
            onOpenLesson(lessonId)
        }
    )
}

enum class FolderDisplayMode {
    VERTICAL_GRID,   // عمودی (شبکه ۲ ستونه پوشه‌ها)
    HORIZONTAL_ROW,  // افقی (نوار افقی پوشه‌ها + زیرپوشه‌های افقی)
    COMPACT_LIST     // لیستی (فهرست خطی فشرده و سریع)
}

@Composable
fun FolderDisplayModeSelectorBar(
    currentMode: FolderDisplayMode,
    onSelectMode: (FolderDisplayMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                Triple(FolderDisplayMode.VERTICAL_GRID, "عمودی", "folder_mode_vertical"),
                Triple(FolderDisplayMode.HORIZONTAL_ROW, "افقی", "folder_mode_horizontal"),
                Triple(FolderDisplayMode.COMPACT_LIST, "لیستی", "folder_mode_list")
            ).forEach { (mode, label, tag) ->
                val isSelected = currentMode == mode
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { onSelectMode(mode) }
                        .testTag(tag),
                    shape = RoundedCornerShape(9.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Default.FolderOpen else Icons.Default.Folder,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyFirstHomeScreen(
    dateText: String,
    studentName: String,
    currentSubject: String,
    currentLesson: String,
    continueSubject: String = currentSubject,
    continueLesson: String = currentLesson,
    currentSubjectId: String = "fonoon",
    dailyProgress: Int,
    completedLessonsCount: Int = 0,
    totalLessonsCount: Int = 0,
    masteredCardsCount: Int = 0,
    completedLessonsToday: Int = 0,
    focusMinutesToday: Int = 0,
    currentStreak: Int = 0,
    reviewDueCount: Int = 0,
    subjects: List<StudySubjectUi>,
    onStartStudy: () -> Unit,
    onContinueStudy: () -> Unit,
    onOpenSubject: (StudySubjectUi) -> Unit,
    onSelectSubjectById: (String) -> Unit = {},
    onOpenAllSubjects: () -> Unit = {},
    onOpenPlanner: () -> Unit,
    onOpenTests: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenLab: () -> Unit = onOpenMore,
    onOpenRoadmap: () -> Unit = onOpenMore,
    onOpenLessonById: (String) -> Unit = {}
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val themeController = LocalAppThemeController.current
    val effectiveDark = themeController.resolveIsDarkTheme(isDark)

    val responsive = LocalResponsiveDimens.current
    var expandedSubjectId by remember { mutableStateOf<String?>(null) }
    var selectedCategoryFilter by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredSubjects = remember(subjects, selectedCategoryFilter, searchQuery) {
        val byCat = if (selectedCategoryFilter == "all") {
            subjects
        } else {
            subjects.filter { it.categoryGroup == selectedCategoryFilter }
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            byCat
        } else {
            byCat.filter { sub ->
                sub.title.contains(q, ignoreCase = true) ||
                    sub.subtitle.contains(q, ignoreCase = true) ||
                    sub.gradeFolders.any { folder ->
                        folder.folderTitle.contains(q, ignoreCase = true) ||
                            folder.lessons.any { lesson -> lesson.title.contains(q, ignoreCase = true) }
                    }
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_dashboard_list"),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .jellyBounce(),
            contentPadding = PaddingValues(
                horizontal = responsive.horizontalScreenPadding,
                vertical = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ۱. کارت هیرو اصلی ادامه مطالعه
            item(key = "home_graphic_hero_banner") {
                com.aistudio.konkoorensani.fhkzqp.ui.components.HeroCard(
                    modifier = Modifier.testTag("home_hero_graphic_card"),
                    onClick = onContinueStudy
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.18f),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.30f))
                            ) {
                                Text(
                                    text = dateText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = if (completedLessonsCount > 0) "ادامهٔ مسیر مطالعه" else "شروع گام‌به‌گام از پایه",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        com.aistudio.konkoorensani.fhkzqp.ui.components.ProgressRing(
                            fraction = (dailyProgress.coerceIn(0, 100) / 100f),
                            size = 62.dp,
                            stroke = 6.dp,
                            trackColor = Color.White.copy(alpha = 0.22f),
                            barColor = Color.White,
                            labelColor = Color.White,
                            label = "${BidiFormatter.applyPreferredDigits(dailyProgress.toString())}٪"
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "درس پیشنهادی بعدی • $continueSubject",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = continueLesson,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = onContinueStudy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(46.dp)
                                .testTag("hero_continue_study_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (completedLessonsCount > 0) "ادامه مطالعه" else "شروع اولین درس",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        val doneStr = BidiFormatter.applyPreferredDigits(completedLessonsCount.toString())
                        val totalStr = BidiFormatter.applyPreferredDigits(totalLessonsCount.coerceAtLeast(1).toString())
                        val cardsStr = BidiFormatter.applyPreferredDigits(masteredCardsCount.toString())
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "$doneStr از $totalStr درس تکمیل‌شده",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "$cardsStr فلش‌کارت تثبیت‌شده",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // ۲. دسترسی سریع (Bento Grid چهارگانه)
            item(key = "home_bento_quick_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val quickItems = listOf(
                        Triple("برنامه امروز", Icons.Default.CalendarMonth, onOpenPlanner),
                        Triple("آزمون و لایتنر", Icons.Default.Quiz, onOpenTests),
                        Triple("کارگاه‌ها", Icons.Default.Science, onOpenLab),
                        Triple("نقشه راه", Icons.Default.AltRoute, onOpenRoadmap)
                    )
                    quickItems.forEach { (label, icon, action) ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { action() },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                            shadowElevation = 0.5.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // بنر آموزش از پایه و تکه‌های کوچک روزانه
            item(key = "home_banner_simple_learning") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenMore() },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "آموزش از پایه (تکه‌های کوچک روزانه)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "توضیح بسیار ساده، گلوله‌ای و خودمانی تمام درس‌ها بدون اصطلاحات گیج‌کننده",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // ۳. جستجو و فیلتر دسته‌بندی دروس
            item(key = "home_subjects_filter_bar") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "کتابخانه جامع دروس (${BidiFormatter.applyPreferredDigits(filteredSubjects.size.toString())})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "پایه تا کنکور ۱۴۰۶",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_subject_search_input"),
                        placeholder = {
                            Text(
                                text = "جستجوی نام درس، کتاب یا مبحث...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        shape = RoundedCornerShape(16.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "all" to "همه دروس",
                            "specialty" to "تخصصی انسانی",
                            "general" to "عمومی و نهایی",
                            "farhangian" to "ویژه فرهنگیان"
                        ).forEach { (catKey, catLabel) ->
                            val selected = selectedCategoryFilter == catKey
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategoryFilter = catKey },
                                label = {
                                    Text(
                                        text = catLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            // ۴. فهرست یکدست و مدرن دروس
            items(filteredSubjects, key = { "home_subject_card_${it.id}" }) { subject ->
                val token = SubjectDesignSystem.getToken(subject.id, effectiveDark)
                val isExpanded = expandedSubjectId == subject.id || searchQuery.isNotBlank()
                val subjectIcon = getSubjectIcon(subject.id)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .testTag("subject_card_${subject.id}"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = if (isExpanded) 2.dp else 0.5.dp,
                    tonalElevation = 0.dp,
                    border = BorderStroke(
                        width = if (isExpanded) 1.4.dp else 1.dp,
                        color = if (isExpanded) {
                            token.accentColor.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)
                        }
                    )
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // هدر تمیز و خوانای هر درس
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedSubjectId = if (expandedSubjectId == subject.id) null else subject.id
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(token.accentColor.copy(alpha = if (effectiveDark) 0.20f else 0.12f))
                                        .border(
                                            1.dp,
                                            token.accentColor.copy(alpha = 0.28f),
                                            RoundedCornerShape(14.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = subjectIcon,
                                        contentDescription = subject.title,
                                        tint = token.accentColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = subject.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (subject.progress > 0) {
                                            Surface(
                                                shape = CircleShape,
                                                color = token.accentColor.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = "${BidiFormatter.applyPreferredDigits(subject.progress.toString())}٪",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = token.accentColor,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = subject.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    LinearProgressIndicator(
                                        progress = { (subject.progress.coerceIn(0, 100) / 100f).coerceAtLeast(0.03f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 2.dp)
                                            .height(5.dp)
                                            .clip(CircleShape),
                                        color = token.accentColor,
                                        trackColor = token.accentColor.copy(alpha = 0.14f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = token.accentColor.copy(alpha = 0.12f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenSubject(subject) }
                                ) {
                                    Text(
                                        text = "ورود",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = token.accentColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = if (isExpanded) token.accentColor else MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isExpanded) token.accentColor else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            expandedSubjectId = if (expandedSubjectId == subject.id) null else subject.id
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = if (isExpanded) "بستن پوشه" else "باز کردن پوشه",
                                            tint = if (isExpanded) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // پنجره بازشو: کتاب‌های درسی، پیش‌نیازها و نکات کنکوری هر درس
                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.65f))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                )

                                subject.gradeFolders.forEach { subFolder ->
                                    val gradeNum = subFolder.gradeLevel
                                    val isPrerequisiteFolder = gradeNum == 1
                                    val isKonkoorNotesFolder = gradeNum == 5 ||
                                        subFolder.folderTitle.contains("نکات ریز") ||
                                        subFolder.folderTitle.contains("💎")
                                    val (bookPrimary, _, _) = SubjectDesignSystem.getBookGradePalette(
                                        subjectId = subject.id,
                                        gradeLevel = gradeNum,
                                        isDark = effectiveDark,
                                        bookTitleHint = subFolder.folderTitle
                                    )
                                    val cleanFolderTitle = subFolder.folderTitle
                                        .replace("💎", "")
                                        .trim()
                                    var isBookSubFolderExpanded by remember(subject.id, subFolder.folderTitle) {
                                        mutableStateOf(false)
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { isBookSubFolderExpanded = !isBookSubFolderExpanded }
                                                    .padding(vertical = 2.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    modifier = Modifier.weight(1f),
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(bookPrimary.copy(alpha = 0.14f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isKonkoorNotesFolder) Icons.Default.AutoAwesome else Icons.Default.FolderOpen,
                                                            contentDescription = null,
                                                            tint = bookPrimary,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }

                                                    Text(
                                                        text = cleanFolderTitle,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }

                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = bookPrimary.copy(alpha = 0.12f)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Text(
                                                            text = subFolder.badge,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = bookPrimary
                                                        )
                                                        Icon(
                                                            imageVector = if (isBookSubFolderExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                            contentDescription = null,
                                                            tint = bookPrimary,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            AnimatedVisibility(visible = isBookSubFolderExpanded) {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    if (isKonkoorNotesFolder) {
                                                        SubjectEmbeddedKonkoorNotesVault(
                                                            subjectId = subject.id,
                                                            subjectLessons = subFolder.lessons,
                                                            accentColor = bookPrimary
                                                        )
                                                    }

                                                    subFolder.lessons.forEach { lesson ->
                                                        val isPrereqLesson = lesson.subcategoryFolder().first == 1
                                                        val originInfo = lesson.prerequisiteGradeAndCourseInfo()
                                                        val topGoldenPoint = lesson.goldenFormulas.firstOrNull()
                                                            ?: lesson.steps.firstOrNull { it.memoryTrick.isNotBlank() }?.memoryTrick
                                                        val topTrap = lesson.workedExamples.firstOrNull { it.commonTrapAlert.isNotBlank() }?.commonTrapAlert
                                                        var showLessonExtraInfo by remember(lesson.id) { mutableStateOf(false) }

                                                        Surface(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clip(RoundedCornerShape(12.dp))
                                                                .clickable { onOpenLessonById(lesson.id) }
                                                                .testTag("folder_lesson_${lesson.id}"),
                                                            shape = RoundedCornerShape(12.dp),
                                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                                            border = BorderStroke(
                                                                width = 1.dp,
                                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                                            )
                                                        ) {
                                                            Column(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.fillMaxWidth(),
                                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                                    verticalAlignment = Alignment.CenterVertically
                                                                ) {
                                                                    Row(
                                                                        modifier = Modifier.weight(1f),
                                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                                        verticalAlignment = Alignment.CenterVertically
                                                                    ) {
                                                                        Icon(
                                                                            imageVector = if (isKonkoorNotesFolder) Icons.Default.AutoAwesome else Icons.Default.MenuBook,
                                                                            contentDescription = null,
                                                                            tint = bookPrimary,
                                                                            modifier = Modifier.size(16.dp)
                                                                        )
                                                                        Text(
                                                                            text = lesson.title,
                                                                            style = MaterialTheme.typography.bodyMedium,
                                                                            fontWeight = FontWeight.SemiBold,
                                                                            color = MaterialTheme.colorScheme.onSurface,
                                                                            maxLines = 2,
                                                                            overflow = TextOverflow.Ellipsis
                                                                        )
                                                                    }

                                                                    Row(
                                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                                        verticalAlignment = Alignment.CenterVertically
                                                                    ) {
                                                                        Surface(
                                                                            shape = CircleShape,
                                                                            color = if (showLessonExtraInfo) bookPrimary else bookPrimary.copy(alpha = 0.12f),
                                                                            modifier = Modifier
                                                                                .size(26.dp)
                                                                                .clip(CircleShape)
                                                                                .clickable { showLessonExtraInfo = !showLessonExtraInfo }
                                                                                .testTag("lesson_info_btn_${lesson.id}")
                                                                        ) {
                                                                            Box(contentAlignment = Alignment.Center) {
                                                                                Icon(
                                                                                    imageVector = Icons.Default.Info,
                                                                                    contentDescription = "اطلاعات درس",
                                                                                    tint = if (showLessonExtraInfo) Color.White else bookPrimary,
                                                                                    modifier = Modifier.size(15.dp)
                                                                                )
                                                                            }
                                                                        }

                                                                        Icon(
                                                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                                            contentDescription = "مطالعه درس",
                                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                            modifier = Modifier.size(16.dp)
                                                                        )
                                                                    }
                                                                }

                                                                AnimatedVisibility(visible = showLessonExtraInfo) {
                                                                    Column(
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .padding(top = 4.dp),
                                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                                    ) {
                                                                        Surface(
                                                                            shape = RoundedCornerShape(8.dp),
                                                                            color = bookPrimary.copy(alpha = 0.10f),
                                                                            modifier = Modifier.fillMaxWidth()
                                                                        ) {
                                                                            Text(
                                                                                text = originInfo,
                                                                                style = MaterialTheme.typography.labelSmall,
                                                                                fontWeight = if (isPrereqLesson) FontWeight.Bold else FontWeight.Medium,
                                                                                color = bookPrimary,
                                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                                            )
                                                                        }

                                                                        if (!topGoldenPoint.isNullOrBlank() || !topTrap.isNullOrBlank()) {
                                                                            Surface(
                                                                                shape = RoundedCornerShape(8.dp),
                                                                                color = MaterialTheme.colorScheme.surface,
                                                                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                                                                                modifier = Modifier.fillMaxWidth()
                                                                            ) {
                                                                                Column(
                                                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                                                                ) {
                                                                                    if (!topGoldenPoint.isNullOrBlank()) {
                                                                                        Text(
                                                                                            text = "نکته کلیدی: $topGoldenPoint",
                                                                                            style = MaterialTheme.typography.labelSmall,
                                                                                            color = MaterialTheme.colorScheme.onSurface
                                                                                        )
                                                                                    }
                                                                                    if (!topTrap.isNullOrBlank()) {
                                                                                        Text(
                                                                                            text = "دام آموزشی: $topTrap",
                                                                                            style = MaterialTheme.typography.labelSmall,
                                                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                                        )
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Button(
                                    onClick = { onOpenSubject(subject) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = token.accentColor)
                                ) {
                                    Text(
                                        text = "ورود به نمای کامل درسنامه‌ها، بانک تست و امتحانات نهایی",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectEmbeddedKonkoorNotesVault(
    subjectId: String,
    subjectLessons: List<ZeroLesson>,
    accentColor: Color
) {
    var expanded by remember(subjectId) { mutableStateOf(false) }
    val speedMethod = remember(subjectId, subjectLessons) {
        val sampleLesson = subjectLessons.firstOrNull()
        if (sampleLesson != null) AdvancedMnemonicEngine.getMethodForLesson(sampleLesson) else null
    }
    val fiveSubjectMethod = remember(subjectId) {
        FiveSubjectsMethodRepository.methods.find {
            it.id.contains(subjectId, ignoreCase = true) ||
                (subjectId == "fonoon" && it.id.contains("fonoon"))
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { expanded = !expanded }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "⚡ خلاصه تکنیک ۵ ثانیه‌ای و قانون طلایی این درس",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = if (expanded) accentColor else accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                    modifier = Modifier.size(26.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "!",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black,
                            color = if (expanded) Color.White else accentColor
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (speedMethod != null) {
                        Text(
                            text = "• ${speedMethod.methodTitle}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "🔑 ${speedMethod.mnemonicCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = speedMethod.fiveSecondAlgorithm,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (fiveSubjectMethod != null) {
                        HorizontalDivider(color = accentColor.copy(alpha = 0.2f))
                        Text(
                            text = "🏆 قانون طلایی: ${fiveSubjectMethod.goldenRuleText}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeToolActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badge: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun UnifiedCompactStudyHeaderCard(
    studentName: String,
    continueSubject: String,
    continueLesson: String,
    dailyProgress: Int,
    completedLessonsCount: Int,
    totalLessonsCount: Int,
    masteredCardsCount: Int,
    token: SubjectDesignToken,
    onContinueStudy: () -> Unit
) {
    val themeController = LocalAppThemeController.current
    val digitMode = themeController.usePersianDigits
    val pctFa = remember(dailyProgress, digitMode) {
        BidiFormatter.applyPreferredDigits(dailyProgress.coerceIn(0, 100).toString())
    }
    val completedFa = remember(completedLessonsCount, digitMode) {
        BidiFormatter.applyPreferredDigits(completedLessonsCount.toString())
    }
    val totalFa = remember(totalLessonsCount, digitMode) {
        BidiFormatter.applyPreferredDigits(totalLessonsCount.toString())
    }
    val masteredFa = remember(masteredCardsCount, digitMode) {
        BidiFormatter.applyPreferredDigits(masteredCardsCount.toString())
    }
    val primaryAccent = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_hero_study_card"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, primaryAccent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ردیف بالا: خوش‌آمدگویی کوتاه + کپسول‌های آماری فشرده
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "سلام، $studentName",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$completedFa از $totalFa درس • $masteredFa فلش‌کارت مسلط",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val themeMode = themeController.themeMode
                    val themeIcon = when (themeMode) {
                        com.aistudio.konkoorensani.fhkzqp.ui.theme.AppThemeMode.SYSTEM -> androidx.compose.material.icons.Icons.Default.BrightnessAuto
                        com.aistudio.konkoorensani.fhkzqp.ui.theme.AppThemeMode.LIGHT -> androidx.compose.material.icons.Icons.Default.LightMode
                        com.aistudio.konkoorensani.fhkzqp.ui.theme.AppThemeMode.DARK -> androidx.compose.material.icons.Icons.Default.DarkMode
                    }
                    val themeTooltip = when (themeMode) {
                        com.aistudio.konkoorensani.fhkzqp.ui.theme.AppThemeMode.SYSTEM -> "تم خودکار"
                        com.aistudio.konkoorensani.fhkzqp.ui.theme.AppThemeMode.LIGHT -> "تم روز (روشن)"
                        com.aistudio.konkoorensani.fhkzqp.ui.theme.AppThemeMode.DARK -> "تم شب (تاریک)"
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { themeController.cycleThemeMode() }
                            .testTag("home_quick_theme_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = themeIcon,
                                contentDescription = themeTooltip,
                                tint = onPrimaryContainer,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = themeMode.shortTitle,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = onPrimaryContainer,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = primaryContainer
                    ) {
                        Text(
                            text = "$pctFa٪ پیشرفت",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = onPrimaryContainer,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // نوار یک‌خطی ادامه مطالعه آخرین درس (همگام با پالت رنگی انتخابی کاربر در تنظیمات)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onContinueStudy)
                    .testTag("continue_study_card"),
                shape = RoundedCornerShape(14.dp),
                color = primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, primaryAccent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = primaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ادامه مطالعه: $continueSubject",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = continueLesson,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = primaryAccent,
                        modifier = Modifier.testTag("start_study_btn")
                    ) {
                        Text(
                            text = "مطالعه ◀",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HorizontalSubjectFoldersCarouselView(
    subjects: List<StudySubjectUi>,
    selectedSubject: StudySubjectUi,
    isDark: Boolean,
    onSelectSubjectInCarousel: (StudySubjectUi) -> Unit,
    onOpenFullSubject: (StudySubjectUi) -> Unit,
    onOpenLessonById: (String) -> Unit
) {
    var selectedGradeFolderIdx by remember(selectedSubject.id) { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ۱. ردیف افقی پوشه‌های دروس (قابل اسکرول به چپ و راست)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .jellyHorizontalBounce()
                .testTag("horizontal_folders_lazy_row"),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(subjects, key = { it.id }) { subject ->
                val isSelected = subject.id == selectedSubject.id
                val token = remember(subject.id, isDark) {
                    SubjectDesignSystem.getToken(subject.id, isDark)
                }
                val subCountFa = BidiFormatter.applyPreferredDigits(subject.gradeFolders.size.coerceAtLeast(1).toString())
                val lessonsCountFa = BidiFormatter.applyPreferredDigits(subject.gradeFolders.sumOf { it.lessons.size }.toString())
                val pctFa = BidiFormatter.applyPreferredDigits("${subject.progress.coerceIn(0, 100)}٪")

                Column(
                    modifier = Modifier
                        .width(168.dp)
                        .testTag("home_subject_card_${subject.id}")
                ) {
                    // زبانهٔ بالای پوشه افقی
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Surface(
                            shape = RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp),
                            color = if (isSelected) token.accentColor else token.containerColor,
                            border = BorderStroke(1.dp, token.accentColor.copy(alpha = if (isSelected) 0.9f else 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.FolderOpen else Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else token.onContainerColor,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "$subCountFa زیرپوشه",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else token.onContainerColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // کارت پوشه در ردیف افقی
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(
                                RoundedCornerShape(
                                    topStart = 4.dp,
                                    topEnd = 16.dp,
                                    bottomStart = 16.dp,
                                    bottomEnd = 16.dp
                                )
                            )
                            .clickable { onSelectSubjectInCarousel(subject) },
                        shape = RoundedCornerShape(
                            topStart = 4.dp,
                            topEnd = 16.dp,
                            bottomStart = 16.dp,
                            bottomEnd = 16.dp
                        ),
                        color = if (isSelected) token.containerColor.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) token.accentColor else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(token.containerColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = token.icon,
                                        contentDescription = null,
                                        tint = token.onContainerColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = pctFa,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = token.accentColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            Text(
                                text = subject.title,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$lessonsCountFa درس",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = token.accentColor,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .clickable { onOpenFullSubject(subject) }
                                ) {
                                    Text(
                                        text = "ورود ◀",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ۲. نمایش افقی زیرپوشه‌های پایه و درس‌هایِ پوشهٔ انتخاب‌شده در ردیف افقی
        val activeToken = remember(selectedSubject.id, isDark) {
            SubjectDesignSystem.getToken(selectedSubject.id, isDark)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, activeToken.accentColor.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = activeToken.accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "زیرپوشه‌های ${selectedSubject.title}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = activeToken.accentColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .clickable { onOpenFullSubject(selectedSubject) }
                    ) {
                        Text(
                            text = "صفحه کامل درس ◀",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                if (selectedSubject.gradeFolders.isNotEmpty()) {
                    val safeIdx = selectedGradeFolderIdx.coerceIn(0, selectedSubject.gradeFolders.lastIndex)
                    val activeGradeFolder = selectedSubject.gradeFolders[safeIdx]

                    // نوار افقی زیرپوشه‌های پایه (دهم / یازدهم / دوازدهم)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(selectedSubject.gradeFolders) { idx, gf ->
                            val isSubSelected = idx == safeIdx
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(11.dp))
                                    .clickable { selectedGradeFolderIdx = idx },
                                shape = RoundedCornerShape(11.dp),
                                color = if (isSubSelected) activeToken.accentColor else MaterialTheme.colorScheme.background,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSubSelected) activeToken.accentColor else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSubSelected) Icons.Default.FolderOpen else Icons.Default.Folder,
                                        contentDescription = null,
                                        tint = if (isSubSelected) Color.White else activeToken.accentColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = BidiFormatter.formatMixedPersianText(gf.folderTitle),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSubSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = "(${gf.badge})",
                                        fontSize = 10.5.sp,
                                        color = if (isSubSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    // ردیف افقی کارت‌های پوشه درس داخل زیرپوشهٔ انتخاب‌شده
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(activeGradeFolder.lessons, key = { _, l -> l.id }) { lIdx, lesson ->
                            val numFa = BidiFormatter.applyPreferredDigits((lIdx + 1).toString())
                            val stepsFa = BidiFormatter.applyPreferredDigits(lesson.steps.size.toString())
                            Surface(
                                modifier = Modifier
                                    .width(230.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenLessonById(lesson.id) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Folder,
                                                contentDescription = null,
                                                tint = activeToken.accentColor,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "پوشه درس $numFa",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = activeToken.accentColor,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        Text(
                                            text = "$stepsFa گام",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    Text(
                                        text = BidiFormatter.formatMixedPersianText(lesson.title),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "ورود به پوشه درس ◀",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = activeToken.accentColor,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactSubjectFolderListRow(
    subject: StudySubjectUi,
    isDark: Boolean,
    onOpenSubject: () -> Unit
) {
    val token = remember(subject.id, isDark) {
        SubjectDesignSystem.getToken(subject.id, isDark)
    }
    val subFolderCount = subject.gradeFolders.size.coerceAtLeast(1)
    val subFolderCountFa = BidiFormatter.applyPreferredDigits(subFolderCount.toString())
    val totalLessonsCount = subject.gradeFolders.sumOf { it.lessons.size }
    val lessonsCountFa = BidiFormatter.applyPreferredDigits(totalLessonsCount.toString())
    val pctFa = BidiFormatter.applyPreferredDigits("${subject.progress.coerceIn(0, 100)}٪")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_subject_card_${subject.id}")
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenSubject),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(token.containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = token.icon,
                        contentDescription = null,
                        tint = token.onContainerColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$lessonsCountFa درسنامه • $subFolderCountFa بخش تخصصی • پیشرفت: $pctFa",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = token.accentColor.copy(alpha = 0.15f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "ورود مستقیم",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = token.accentColor,
                        maxLines = 1,
                        softWrap = false
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = token.accentColor,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactSubjectFolderGridTile(
    modifier: Modifier = Modifier,
    subject: StudySubjectUi,
    isDark: Boolean,
    onOpenSubject: () -> Unit
) {
    val token = remember(subject.id, isDark) {
        SubjectDesignSystem.getToken(subject.id, isDark)
    }
    val pctFa = BidiFormatter.applyPreferredDigits("${subject.progress.coerceIn(0, 100)}٪")
    val subFolderCount = subject.gradeFolders.size.coerceAtLeast(1)
    val subFolderCountFa = BidiFormatter.applyPreferredDigits(subFolderCount.toString())
    val totalLessonsCount = subject.gradeFolders.sumOf { it.lessons.size }
    val lessonsCountFa = BidiFormatter.applyPreferredDigits(totalLessonsCount.toString())

    Column(
        modifier = modifier
            .testTag("home_subject_card_${subject.id}")
    ) {
        // زبانهٔ بالای پوشه (Folder Tab)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
                color = token.containerColor,
                border = BorderStroke(
                    1.dp,
                    token.accentColor.copy(alpha = 0.45f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        tint = token.onContainerColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "درسنامه • $subFolderCountFa پایه",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = token.onContainerColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // بدنهٔ کارت پوشهٔ درس — باز شدن مستقیم و بدون آکاردئون
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    RoundedCornerShape(
                        topStart = 4.dp,
                        topEnd = 18.dp,
                        bottomStart = 18.dp,
                        bottomEnd = 18.dp
                    )
                )
                .clickable(onClick = onOpenSubject),
            shape = RoundedCornerShape(
                topStart = 4.dp,
                topEnd = 18.dp,
                bottomStart = 18.dp,
                bottomEnd = 18.dp
            ),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(token.containerColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = token.icon,
                            contentDescription = null,
                            tint = token.onContainerColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = token.containerColor
                    ) {
                        Text(
                            text = pctFa,
                            color = token.onContainerColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = subject.title,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (totalLessonsCount > 0) "$lessonsCountFa درسنامه تخصصی" else subject.subtitle,
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val safeProgress = subject.progress.coerceIn(0, 100) / 100f
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(safeProgress)
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(token.accentColor)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${subject.gradeFolders.size} پایه جامع",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )

                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = token.accentColor.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "ورود مستقیم",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = token.accentColor,
                                maxLines = 1,
                                softWrap = false
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = token.accentColor,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectListItem(
    subject: StudySubjectUi,
    onClick: () -> Unit,
    onOpenLessonById: (String) -> Unit = {}
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val themeController = LocalAppThemeController.current
    val effectiveDark = themeController.resolveIsDarkTheme(isDark)
    CompactSubjectFolderListRow(
        subject = subject,
        isDark = effectiveDark,
        onOpenSubject = onClick
    )
}

@Composable
fun SimpleProgressBar(
    value: Int
) {
    val safeProgress = value.coerceIn(0, 100) / 100f
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(safeProgress)
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
        )
    }
}

@Composable
private fun HomeSurface(): Color = MaterialTheme.colorScheme.surface

object LessonSpacing {
    val paragraph = 12.dp
    val heading = 20.dp
    val section = 28.dp
    val example = 16.dp
    val table = 20.dp
    val media = 20.dp
}

@Composable
private fun SeamlessStudioLessonCard(
    lesson: ZeroLesson,
    lessonNumber: Int,
    accentColor: Color,
    isCompleted: Boolean,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit
) {
    val numFa = BidiFormatter.applyPreferredDigits(lessonNumber.toString())
    val stepsFa = BidiFormatter.applyPreferredDigits(lesson.steps.size.toString())
    val refText = lesson.officialTextbookReference()
    val (gradeNum, folderName) = lesson.subcategoryFolder()
    val gradeLabel = when (gradeNum) {
        1 -> "پیش‌نیاز"
        2 -> "پایه دهم"
        3 -> "پایه یازدهم"
        4 -> "پایه دوازدهم / نهایی"
        else -> "سرفصل"
    }
    var showExtraDetails by remember(lesson.id) { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("lesson_card_${lesson.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) accentColor.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accentColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "درس $numFa",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (folderName.isNotBlank()) "$gradeLabel • $folderName" else gradeLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isCompleted) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF15803D).copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF15803D),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "تکمیل",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF15803D)
                                )
                            }
                        }
                    }

                    // دکمه «!» برای نمایش توضیحات اضافه، شناسنامه پایه/کتاب و منبع فقط در صورت کلیک کاربر
                    Surface(
                        shape = CircleShape,
                        color = if (showExtraDetails) accentColor else accentColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .clickable { showExtraDetails = !showExtraDetails }
                            .testTag("studio_lesson_info_btn_${lesson.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "!",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = if (showExtraDetails) Color.White else accentColor
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "نشان کردن درس",
                            tint = if (isBookmarked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = BidiFormatter.formatMixedPersianText(lesson.title),
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            AnimatedVisibility(visible = showExtraDetails) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (lesson.subtitle.isNotBlank()) {
                        Text(
                            text = BidiFormatter.formatMixedPersianText(lesson.subtitle),
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }

                    val originInfo = lesson.prerequisiteGradeAndCourseInfo()
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (gradeNum == 1) {
                            Color(0xFFD97706).copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            width = 0.8.dp,
                            color = if (gradeNum == 1) {
                                Color(0xFFD97706).copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = BidiFormatter.formatMixedPersianText("📌 $originInfo"),
                            fontSize = 11.sp,
                            fontWeight = if (gradeNum == 1) FontWeight.Bold else FontWeight.Medium,
                            color = if (gradeNum == 1) Color(0xFFB45309) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    if (refText.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = BidiFormatter.formatMixedPersianText(refText),
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                thickness = 0.8.dp,
                modifier = Modifier.padding(vertical = 2.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$stepsFa گام یادگیری تصویری",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isCompleted) "مرور درس" else "مطالعه مستقیم",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZeroLessonsScreen(
    uiState: KonkoorUiState,
    onSelectSubject: (String) -> Unit,
    onOpenLesson: (String?) -> Unit,
    onSaveLessonState: (ZeroLesson, Boolean, Boolean, String, Int) -> Unit
) {
    val activeLesson = uiState.allLessons.find { it.id == uiState.activeLessonId }

    if (activeLesson != null) {
        LessonDetailView(
            lesson = activeLesson,
            allLessons = uiState.allLessons,
            progress = uiState.lessonProgressMap[activeLesson.id],
            onBack = { onOpenLesson(null) },
            onNavigateToLesson = { targetId -> onOpenLesson(targetId) },
            onSaveState = { isCompleted, isBookmarked, note, mastery ->
                onSaveLessonState(activeLesson, isCompleted, isBookmarked, note, mastery)
            }
        )
        return
    }

    // اگر selectedSubjectId == "all" باشد، مستقیماً همان صفحهٔ یکپارچهٔ خانه و پوشه دروس نمایش داده می‌شود (بدون هیچ تکرار!)
    if (uiState.selectedSubjectId == "all") {
        HomeDashboardScreen(
            uiState = uiState,
            onSelectSubjectForLessons = onSelectSubject,
            onOpenLesson = onOpenLesson,
            onNavigateTab = {},
            onSaveLessonState = onSaveLessonState
        )
        return
    }

    val filteredLessons = remember(uiState.allLessons, uiState.selectedSubjectId) {
        uiState.allLessons
            .filter { it.normalizedSubjectId() == uiState.selectedSubjectId }
            .sortedWith(
                compareBy<ZeroLesson>(
                    { it.subcategoryFolder().first },
                    { it.orderIndex }
                )
            )
    }
    val currentSubject = remember(uiState.selectedSubjectId) {
        SubjectCatalog.getSubjectById(uiState.selectedSubjectId)
    }

    var lessonSearchQuery by remember(uiState.selectedSubjectId) {
        mutableStateOf("")
    }
    var chapterFolderMode by remember(uiState.selectedSubjectId) {
        mutableStateOf(FolderDisplayMode.VERTICAL_GRID)
    }

    val displayedLessons = remember(filteredLessons, lessonSearchQuery) {
        com.aistudio.konkoorensani.fhkzqp.ui.ai.AdvancedSearchEngine.searchLessons(
            query = lessonSearchQuery,
            lessons = filteredLessons
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("zero_lessons_root"),
        color = HomeBackground
    ) {
        val cleanSubjectTitle = currentSubject.shortTitle.ifBlank {
            currentSubject.title.substringBefore(" (").substringAfter(". ").trim()
        }
        val countFa = BidiFormatter.toPersianDigits(displayedLessons.size.toString())
        val subjectProgressPct = (uiState.subjectProgressFraction(currentSubject.id) * 100).toInt().coerceIn(0, 100)

        var selectedSubTab by remember(currentSubject.id) { mutableIntStateOf(0) }
        var selectedGradeFilter by remember(currentSubject.id) { mutableIntStateOf(0) }

        val isDark = androidx.compose.foundation.isSystemInDarkTheme()
        val themeController = LocalAppThemeController.current
        val effectiveDark = themeController.resolveIsDarkTheme(isDark)
        val subjectToken = remember(currentSubject.id, effectiveDark) {
            SubjectDesignSystem.getToken(currentSubject.id, effectiveDark)
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // هدر مدرن و یکدست درس انتخاب‌شده
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                color = HomeSurface(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, subjectToken.accentColor.copy(alpha = 0.35f)),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectSubject("all") }
                                .testTag("back_to_all_subjects_bar")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "بازگشت به پوشه‌های دروس",
                                    tint = subjectToken.accentColor,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(subjectToken.accentColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = getSubjectIcon(currentSubject.id),
                                    contentDescription = cleanSubjectTitle,
                                    tint = subjectToken.accentColor,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = BidiFormatter.formatMixedPersianText("درس $cleanSubjectTitle"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = HomeText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = BidiFormatter.applyPreferredDigits("$countFa درسنامه جامع • ${currentSubject.konkoorCoefficient}"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HomeMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    SimpleProgressBar(subjectProgressPct)
                }
            }

            // نوار تب‌های داخلی درس
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = HomeSurface(),
                border = BorderStroke(1.dp, HomeBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        0 to "کتاب‌ها و زیرمجموعه‌ها ($countFa)",
                        2 to "سوالات تمرینی",
                        3 to "فلش‌کارت‌ها",
                        1 to "امتحان نهایی",
                        4 to "نکات و روش مطالعه"
                    ).forEach { (tabIdx, tabTitle) ->
                        val isSelected = selectedSubTab == tabIdx
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedSubTab = tabIdx }
                                .testTag("subject_hub_tab_$tabIdx"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) subjectToken.accentColor else Color.Transparent
                        ) {
                            Text(
                                text = tabTitle,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else HomeMuted,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            when (selectedSubTab) {
                1 -> {
                    SubjectNahaeeExamsView(
                        subjectId = currentSubject.id,
                        subjectTitle = cleanSubjectTitle,
                        accentColor = subjectToken.accentColor
                    )
                }
                2 -> {
                    SubjectTestBankView(
                        subjectId = currentSubject.id,
                        subjectTitle = cleanSubjectTitle,
                        accentColor = subjectToken.accentColor,
                        lessons = displayedLessons
                    )
                }
                3 -> {
                    SubjectFlashcardsView(
                        subjectId = currentSubject.id,
                        subjectTitle = cleanSubjectTitle,
                        accentColor = subjectToken.accentColor
                    )
                }
                4 -> {
                    SubjectStudyMethodView(
                        subjectId = currentSubject.id,
                        subjectTitle = cleanSubjectTitle,
                        accentColor = subjectToken.accentColor,
                        lessons = displayedLessons
                    )
                }
                else -> {
                    val bookmarkedSet = uiState.lessonProgressMap.filterValues { it.isBookmarked }.keys
                    val completedSet = uiState.lessonProgressMap.filterValues { it.isCompleted }.keys
                    val availableGrades = remember(displayedLessons) {
                        displayedLessons.map { it.subcategoryFolder().first }.distinct().sorted()
                    }
                    val activeGradeLessons = remember(displayedLessons, selectedGradeFilter) {
                        if (selectedGradeFilter == 0) displayedLessons
                        else displayedLessons.filter { it.subcategoryFolder().first == selectedGradeFilter }
                    }
                    val activeSubFolders = remember(activeGradeLessons) {
                        activeGradeLessons
                            .groupBy { lesson ->
                                val (gNum, fName) = lesson.subcategoryFolder()
                                gNum to fName.ifBlank {
                                    when (gNum) {
                                        1 -> "مبانی پایه و پیش‌نیاز"
                                        2 -> "کتاب پایه دهم"
                                        3 -> "کتاب پایه یازدهم"
                                        4 -> "کتاب پایه دوازدهم"
                                        5 -> "💎 نکات ریز و جمع‌بندی کنکوری"
                                        else -> "سرفصل‌های آموزشی"
                                    }
                                }
                            }
                            .toList()
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .jellyBounce()
                            .testTag("lessons_lazy_column"),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 10.dp,
                            end = 16.dp,
                            bottom = 88.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // نوار جستجو + فیلتر پایه و کتاب‌ها
                        item(key = "subject_topic_search_and_mode") {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (availableGrades.size > 1) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val totalCountFa = BidiFormatter.applyPreferredDigits(displayedLessons.size.toString())
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { selectedGradeFilter = 0 },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selectedGradeFilter == 0) subjectToken.accentColor else HomeSurface(),
                                            border = BorderStroke(1.dp, if (selectedGradeFilter == 0) subjectToken.accentColor else HomeBorder)
                                        ) {
                                            Text(
                                                text = "همه کتاب‌ها ($totalCountFa)",
                                                fontSize = 11.5.sp,
                                                fontWeight = if (selectedGradeFilter == 0) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selectedGradeFilter == 0) Color.White else HomeText,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }

                                        availableGrades.forEach { gNum ->
                                            val isSelected = selectedGradeFilter == gNum
                                            val gCount = displayedLessons.count { it.subcategoryFolder().first == gNum }
                                            val gCountFa = BidiFormatter.applyPreferredDigits(gCount.toString())
                                            val gLabel = when (gNum) {
                                                1 -> "پیش‌نیازها"
                                                2 -> "کتاب دهم"
                                                3 -> "کتاب یازدهم"
                                                4 -> "کتاب دوازدهم / نهایی"
                                                5 -> "💎 نکات ریز و کنکوری"
                                                else -> "پایه $gNum"
                                            }
                                            Surface(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { selectedGradeFilter = gNum },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isSelected) subjectToken.accentColor else HomeSurface(),
                                                border = BorderStroke(1.dp, if (isSelected) subjectToken.accentColor else HomeBorder)
                                            ) {
                                                Text(
                                                    text = "$gLabel ($gCountFa)",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) Color.White else HomeText,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = lessonSearchQuery,
                                    onValueChange = { lessonSearchQuery = it },
                                    placeholder = {
                                        Text(
                                            BidiFormatter.formatMixedPersianText("جستجوی درس یا کتاب در پوشه $cleanSubjectTitle..."),
                                            fontSize = 12.sp,
                                            color = HomeMuted,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(HomeSurface(), RoundedCornerShape(14.dp))
                                        .testTag("lessons_search_input")
                                )
                            }
                        }

                        when (chapterFolderMode) {
                            FolderDisplayMode.VERTICAL_GRID -> {
                                // هر کتاب/پایه در پوشه و ردیف مستقل خودش و هر درس داخل پوشه خودش (بدون پیوستگی و شلوغی)
                                activeSubFolders.forEach { (gradeAndTitle, folderLessons) ->
                                    val (gNum, fTitle) = gradeAndTitle
                                    val isKonkoorNotesFolder = gNum == 5 || fTitle.contains("نکات ریز") || fTitle.contains("💎")
                                    item(key = "book_subfolder_group_${currentSubject.id}_$fTitle") {
                                        var isFolderExpanded by remember(currentSubject.id, fTitle, lessonSearchQuery) {
                                            mutableStateOf(lessonSearchQuery.isNotBlank() || activeSubFolders.size == 1)
                                        }
                                        val (bookPrimary, bookContainer, _) = SubjectDesignSystem.getBookGradePalette(
                                            subjectId = currentSubject.id,
                                            gradeLevel = gNum,
                                            isDark = effectiveDark,
                                            bookTitleHint = fTitle
                                        )
                                        val shortBadge = when {
                                            isKonkoorNotesFolder -> "نکات کنکور"
                                            gNum == 1 -> "پیش‌نیاز"
                                            gNum == 2 -> "کتاب دهم"
                                            gNum == 3 -> "یازدهم"
                                            gNum == 4 -> "دوازدهم"
                                            else -> subjectToken.shortBadge
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = bookContainer.copy(alpha = if (effectiveDark) 0.45f else 0.65f),
                                                border = BorderStroke(1.3.dp, bookPrimary.copy(alpha = 0.5f)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .clickable { isFolderExpanded = !isFolderExpanded }
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        modifier = Modifier.weight(1f),
                                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        BespokeTextbookCoverBadge(
                                                            subjectId = currentSubject.id,
                                                            gradeLevel = gNum,
                                                            badgeText = shortBadge,
                                                            isDark = effectiveDark,
                                                            bookTitleHint = fTitle
                                                        )
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = "📂 $fTitle",
                                                                style = MaterialTheme.typography.titleSmall,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = bookPrimary
                                                            )
                                                            Text(
                                                                text = BidiFormatter.formatMixedPersianText(
                                                                    "${folderLessons.size} درس مجزا • ${if (isFolderExpanded) "بستن پوشه ▲" else "باز کردن پوشه ▼"}"
                                                                ),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = HomeMuted
                                                            )
                                                        }
                                                    }
                                                    Icon(
                                                        imageVector = if (isFolderExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                        contentDescription = null,
                                                        tint = bookPrimary
                                                    )
                                                }
                                            }

                                            AnimatedVisibility(
                                                visible = isFolderExpanded,
                                                enter = expandVertically() + fadeIn(),
                                                exit = shrinkVertically() + fadeOut()
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(start = 6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    if (isKonkoorNotesFolder) {
                                                        SubjectEmbeddedKonkoorNotesVault(
                                                            subjectId = currentSubject.id,
                                                            subjectLessons = folderLessons,
                                                            accentColor = bookPrimary
                                                        )
                                                    }
                                                    folderLessons.forEachIndexed { lIdx, lesson ->
                                                        SeamlessStudioLessonCard(
                                                            lesson = lesson,
                                                            lessonNumber = lIdx + 1,
                                                            accentColor = bookPrimary,
                                                            isCompleted = completedSet.contains(lesson.id),
                                                            isBookmarked = bookmarkedSet.contains(lesson.id),
                                                            onToggleBookmark = {
                                                                val prev = uiState.lessonProgressMap[lesson.id]
                                                                onSaveLessonState(
                                                                    lesson,
                                                                    prev?.isCompleted ?: false,
                                                                    !(prev?.isBookmarked ?: false),
                                                                    prev?.userNote ?: "",
                                                                    prev?.masteryPercent ?: 50
                                                                )
                                                            },
                                                            onClick = { onOpenLesson(lesson.id) }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            FolderDisplayMode.HORIZONTAL_ROW -> {
                                // ۲. حالت افقی: نوار افقی کارت‌های کامل درسنامه با دسترسی فوری
                                item(key = "subject_horizontal_chapters_view") {
                                    LazyRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        itemsIndexed(activeGradeLessons, key = { _, l -> l.id }) { lIdx, lesson ->
                                            val numFa = BidiFormatter.toPersianDigits((lIdx + 1).toString())
                                            val stepsFa = BidiFormatter.toPersianDigits(lesson.steps.size.toString())
                                            val isDone = completedSet.contains(lesson.id)
                                            Surface(
                                                modifier = Modifier
                                                    .width(260.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .clickable { onOpenLesson(lesson.id) },
                                                shape = RoundedCornerShape(16.dp),
                                                color = HomeSurface(),
                                                border = BorderStroke(1.dp, if (isDone) HomePrimary else HomeBorder)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Surface(
                                                            shape = RoundedCornerShape(6.dp),
                                                            color = HomePrimary.copy(alpha = 0.14f)
                                                        ) {
                                                            Text(
                                                                text = "درس $numFa",
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = HomePrimary,
                                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                        if (isDone) {
                                                            Icon(
                                                                imageVector = Icons.Default.CheckCircle,
                                                                contentDescription = null,
                                                                tint = Color(0xFF15803D),
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = BidiFormatter.formatMixedPersianText(lesson.title),
                                                        fontSize = 13.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = HomeText,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (lesson.subtitle.isNotBlank()) {
                                                        Text(
                                                            text = BidiFormatter.formatMixedPersianText(lesson.subtitle),
                                                            fontSize = 11.sp,
                                                            color = HomeMuted,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Text(
                                                        text = "ورود مستقیم ◀",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = HomePrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            FolderDisplayMode.COMPACT_LIST -> {
                                // ۳. حالت لیستی: ردیف‌های خطی با دسترسی مستقیم و فوری
                                itemsIndexed(activeGradeLessons, key = { _, l -> l.id }) { idx, lesson ->
                                    val numFa = BidiFormatter.toPersianDigits((idx + 1).toString())
                                    val isDone = completedSet.contains(lesson.id)
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onOpenLesson(lesson.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = HomeSurface(),
                                        border = BorderStroke(1.dp, if (isDone) HomePrimary.copy(alpha = 0.5f) else HomeBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 11.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.Folder,
                                                    contentDescription = null,
                                                    tint = if (isDone) Color(0xFF15803D) else HomePrimary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "درس $numFa:",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = HomePrimary,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                                Text(
                                                    text = BidiFormatter.formatMixedPersianText(lesson.title),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = HomeText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            Text(
                                                text = "مطالعه مستقیم ◀",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = HomePrimary,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonDetailView(
    lesson: ZeroLesson,
    allLessons: List<ZeroLesson>,
    progress: com.aistudio.konkoorensani.fhkzqp.data.firebase.CloudLessonProgress?,
    onBack: () -> Unit,
    onNavigateToLesson: (String) -> Unit = {},
    onSaveState: (isCompleted: Boolean, isBookmarked: Boolean, userNote: String, masteryPercent: Int) -> Unit
) {
    BackHandler { onBack() }

    val enrichedLesson = remember(lesson.id) {
        FlashcardAndQuizBank.getEnrichedLesson(lesson)
    }

    val themeController = LocalAppThemeController.current
    val subject = SubjectCatalog.getSubjectById(enrichedLesson.normalizedSubjectId())
    var isCompleted by remember(enrichedLesson.id, progress?.isCompleted) {
        mutableStateOf(progress?.isCompleted ?: false)
    }
    var isBookmarked by remember(enrichedLesson.id, progress?.isBookmarked) {
        mutableStateOf(progress?.isBookmarked ?: false)
    }
    var userNote by remember(enrichedLesson.id, progress?.userNote) {
        mutableStateOf(progress?.userNote ?: "")
    }
    var selectedMiniOption by remember(enrichedLesson.id) { mutableIntStateOf(-1) }
    var showMiniAnswer by remember(enrichedLesson.id) { mutableStateOf(false) }
    var studySectionFilter by remember(enrichedLesson.id) { mutableIntStateOf(0) }

    var isClozePracticeActive by remember(enrichedLesson.id) { mutableStateOf(false) }
    val revealedClozeKeys = remember(enrichedLesson.id) { androidx.compose.runtime.mutableStateMapOf<String, Boolean>() }
    var showQuickStyleBar by remember { mutableStateOf(false) }

    val gradeNum = remember(enrichedLesson.id) { enrichedLesson.subcategoryFolder().first }
    val subjectOrderedLessons = remember(enrichedLesson.id, allLessons) {
        allLessons.filter {
            it.normalizedSubjectId() == enrichedLesson.normalizedSubjectId()
        }.sortedBy { it.orderIndex }
    }
    val currentLessonIdx = remember(enrichedLesson.id, subjectOrderedLessons) {
        subjectOrderedLessons.indexOfFirst { it.id == enrichedLesson.id }
    }
    val prevLesson = remember(currentLessonIdx, subjectOrderedLessons) {
        if (currentLessonIdx > 0) subjectOrderedLessons.getOrNull(currentLessonIdx - 1) else null
    }
    val nextLesson = remember(currentLessonIdx, subjectOrderedLessons) {
        if (currentLessonIdx >= 0 && currentLessonIdx < subjectOrderedLessons.lastIndex) {
            subjectOrderedLessons.getOrNull(currentLessonIdx + 1)
        } else null
    }
    val gradeLessons = remember(enrichedLesson.id, allLessons) {
        allLessons.filter {
            it.normalizedSubjectId() == enrichedLesson.normalizedSubjectId() &&
                it.subcategoryFolder().first == gradeNum
        }
    }
    val advancedMethod = remember(enrichedLesson.id) {
        AdvancedMnemonicEngine.getMethodForLesson(enrichedLesson)
    }

    val extractedClozeItems = remember(enrichedLesson.id) {
        val guillemetRegex = Regex("«([^»]{2,45})»")
        val items = mutableListOf<Triple<String, String, String>>()
        enrichedLesson.steps.forEach { step ->
            val matches = guillemetRegex.findAll(step.simpleExplanation).map { it.groupValues[1].trim() }.distinct().toList()
            matches.take(2).forEachIndexed { idx, term ->
                val sentence = step.simpleExplanation.lines().firstOrNull { it.contains("«$term»") } ?: step.simpleExplanation.take(140)
                val masked = sentence.replace("«$term»", "« ░░░░░░ »")
                items.add(Triple("step_${step.stepNumber}_$idx", "گام ${BidiFormatter.toPersianDigits(step.stepNumber.toString())}: $masked", term))
            }
            if (step.memoryTrick.isNotBlank()) {
                val trickTerm = guillemetRegex.find(step.memoryTrick)?.groupValues?.getOrNull(1)
                    ?: step.title.substringAfter(":").trim().takeIf { it.length in 3..35 }
                if (!trickTerm.isNullOrBlank()) {
                    val maskedTrick = if (step.memoryTrick.contains(trickTerm)) {
                        step.memoryTrick.replaceFirst(trickTerm, "« ░░░░░░ »")
                    } else {
                        "نکته طلایی « ░░░░░░ »: ${step.memoryTrick}"
                    }
                    items.add(Triple("trick_${step.stepNumber}", maskedTrick, trickTerm))
                }
            }
        }
        enrichedLesson.goldenFormulas.take(4).forEachIndexed { fIdx, formula ->
            val parts = formula.split("=", "←", "➔", ":")
            if (parts.size >= 2) {
                val answerPart = parts.last().trim()
                val promptPart = parts.dropLast(1).joinToString(" = ").trim()
                items.add(Triple("formula_$fIdx", "فرمول ${BidiFormatter.toPersianDigits((fIdx + 1).toString())}: $promptPart = « ░░░░░░ »", answerPart))
            }
        }
        items.distinctBy { it.third }.take(10)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeBackground)
    ) {
        // Minimalist Calm Reading Header Bar
        Surface(
            color = HomeSurface(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                val isBoldActive = themeController.isBoldTextEnabled
                val isUnderlineActive = themeController.isUnderlineKeyPointsEnabled
                val isHighlighterActive = themeController.isHighlighterEnabled

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("lesson_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "بازگشت",
                                tint = HomeText
                            )
                        }
                        Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                            val refText = enrichedLesson.officialTextbookReference().let {
                                if (it.length > 38) it.take(38) + "…" else it
                            }
                            Text(
                                text = BidiFormatter.formatMixedPersianText(refText),
                                fontSize = 11.sp,
                                color = HomeMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = BidiFormatter.formatMixedPersianText(enrichedLesson.title),
                                fontSize = 14.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = HomeText,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = { showQuickStyleBar = !showQuickStyleBar },
                            modifier = Modifier.size(36.dp).testTag("lesson_quick_style_bar_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FormatSize,
                                contentDescription = "تنظیمات مطالعه",
                                tint = if (showQuickStyleBar) HomePrimary else HomeMuted,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                isBookmarked = !isBookmarked
                                onSaveState(
                                    isCompleted,
                                    isBookmarked,
                                    userNote,
                                    if (isCompleted) 100 else (progress?.masteryPercent ?: 50)
                                )
                            },
                            modifier = Modifier.size(36.dp).testTag("bookmark_lesson_button")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "نشان کردن درس",
                                tint = if (isBookmarked) HomePrimary else HomeMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // نوار همیشه در دسترسِ حالت دفتر (خط زیر همه نوشته‌ها)، هایلایت و خط زیر نکات مهم
                val isNotebookLinesActive = themeController.isNotebookLinesEnabled
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { themeController.updateNotebookLines(!isNotebookLinesActive) }
                            .testTag("lesson_notebook_lines_toggle_btn"),
                        color = if (isNotebookLinesActive) HomePrimary else HomeBackground,
                        border = BorderStroke(1.dp, if (isNotebookLinesActive) HomePrimary else HomeBorder),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isNotebookLinesActive) "📓 خطوط دفتر: فعال" else "📓 خطوط دفتر: غیرفعال",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isNotebookLinesActive) HomeOnPrimary else HomeText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { themeController.updateHighlighter(!isHighlighterActive) }
                            .testTag("lesson_highlighter_toggle_btn"),
                        color = if (isHighlighterActive) Color(0xFFF59E0B) else HomeBackground,
                        border = BorderStroke(1.dp, if (isHighlighterActive) Color(0xFFD97706) else HomeBorder),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isHighlighterActive) "🖍️ هایلایت نکات: فعال" else "🖍️ هایلایت نکات: غیرفعال",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isHighlighterActive) Color.White else HomeText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { themeController.updateUnderlineKeyPoints(!isUnderlineActive) }
                            .testTag("lesson_underline_toggle_btn"),
                        color = if (isUnderlineActive) HomePrimary else HomeBackground,
                        border = BorderStroke(1.dp, if (isUnderlineActive) HomePrimary else HomeBorder),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isUnderlineActive) "̲خط زیر نکات مهم: فعال" else "̲خط زیر نکات مهم: غیرفعال",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isUnderlineActive) HomeOnPrimary else HomeText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { isClozePracticeActive = !isClozePracticeActive }
                            .testTag("lesson_cloze_practice_toggle_btn"),
                        color = if (isClozePracticeActive) HomePrimary else HomeBackground,
                        border = BorderStroke(1.dp, HomeBorder),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isClozePracticeActive) "نمایش کلمات" else "تمرین محو کلمات",
                            fontSize = 11.sp,
                            color = if (isClozePracticeActive) HomeOnPrimary else HomeText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { themeController.updateBoldText(!isBoldActive) }
                            .testTag("lesson_bold_toggle_btn"),
                        color = if (isBoldActive) HomePrimary else HomeBackground,
                        border = BorderStroke(1.dp, HomeBorder),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "متن ضخیم",
                            fontSize = 11.sp,
                            color = if (isBoldActive) HomeOnPrimary else HomeText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // ۴ پوشه مجزا برای تفکیک کامل مطالب هر درس (بدون پیوستگی و شلوغی)
                val lessonTabs = listOf(
                    Pair(0, "📂 گام‌های درس"),
                    Pair(2, "📂 فرمول و نکات"),
                    Pair(1, "📂 مثال و تست"),
                    Pair(3, "📂 مرور و خلاصه")
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    lessonTabs.forEach { (tabIdx, tabTitle) ->
                        val isSelected = studySectionFilter == tabIdx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { studySectionFilter = tabIdx }
                                .testTag("lesson_tab_$tabIdx"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) HomePrimary else HomeBackground,
                            border = BorderStroke(1.dp, if (isSelected) HomePrimary else HomeBorder)
                        ) {
                            Text(
                                text = tabTitle,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) HomeOnPrimary else HomeMuted,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
                            )
                        }
                    }
                }

                if (prevLesson != null || nextLesson != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (prevLesson != null) {
                            Text(
                                text = "→ مبحث قبلی",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = HomePrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onNavigateToLesson(prevLesson.id) }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .testTag("prev_lesson_btn")
                            )
                        } else {
                            Spacer(modifier = Modifier.width(60.dp))
                        }

                        Text(
                            text = BidiFormatter.formatMixedPersianText(
                                "مبحث ${currentLessonIdx + 1} از ${subjectOrderedLessons.size}"
                            ),
                            fontSize = 11.sp,
                            color = HomeMuted
                        )

                        if (nextLesson != null) {
                            Text(
                                text = "مبحث بعدی ←",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = HomePrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onNavigateToLesson(nextLesson.id) }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .testTag("next_lesson_btn")
                            )
                        } else {
                            Spacer(modifier = Modifier.width(60.dp))
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = HomeBorder)
            }
        }

        val responsive = LocalResponsiveDimens.current
        val lessonAccent = HomePrimary
        val prerequisiteLinks = remember(enrichedLesson.id, allLessons) {
            enrichedLesson.getPrerequisiteLinks(allLessons)
        }
        val minusZeroGuide = remember(enrichedLesson.id) {
            MinusZeroLearningEngine.buildGuideForLesson(enrichedLesson)
        }
        val nineLevelPath = remember(enrichedLesson.id) {
            MinusZeroLearningEngine.buildNineLevelPathForLesson(enrichedLesson)
        }
        val sixPartMnemonic = remember(enrichedLesson.id) {
            MinusZeroLearningEngine.buildSixPartMnemonicForLesson(enrichedLesson)
        }
        // -1 = بسته، 0..6 = دکمه کمکی انتخاب‌شده، 7 = نمایش کامل الگوی ۱۰ مرحله‌ای و مسیر ۹ سطحی از منفی صفر
        var activeAssistAction by remember(enrichedLesson.id) { mutableIntStateOf(-1) }
        var guidedSelectedOption by remember(enrichedLesson.id) { mutableIntStateOf(-1) }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .jellyBounce(),
            contentPadding = PaddingValues(
                start = 20.dp,
                top = 16.dp,
                end = 20.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(LessonSpacing.table)
        ) {
            // ۰۰-الف. باکس لینک مستقیم به پیش‌نیازهای این درس (همیشه جلوی چشم دانش‌آموز)
            if (prerequisiteLinks.isNotEmpty()) {
                item(key = "${enrichedLesson.id}_visible_prerequisites_box") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.2.dp, HomePrimary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("visible_prerequisite_links_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = HomePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "🔗 پیش‌نیازهای این درس (برای یادگیری راحت‌تر، اول این‌ها را ببینید):",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = HomePrimary
                                )
                            }

                            prerequisiteLinks.forEach { link ->
                                Surface(
                                    onClick = { onNavigateToLesson(link.prerequisiteLessonId) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = HomeSurface(),
                                    border = BorderStroke(1.dp, HomePrimary.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            BiDiText(
                                                text = "📁 پیش‌نیاز: ${link.prerequisiteTitle}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = HomePrimary
                                            )
                                            BiDiText(
                                                text = link.note,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = HomeMuted
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = HomePrimary
                                        ) {
                                            Text(
                                                text = "ورود به پیش‌نیاز ←",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = HomeOnPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ۰۰-ب. کارت اصل ماجرا به زبان خودمانی در پوشه خودش (فقط در تب خلاصه و مرور یا با کلیک باز شود)
            if (studySectionFilter == 3) {
                item(key = "${enrichedLesson.id}_deep_integrated_zero_card") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deep_integrated_zero_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "🌱 اصل ماجرا به زبان خودمانی (در ۳ خط)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            BiDiText(
                                text = minusZeroGuide.oneSentenceWhatIsIt,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            minusZeroGuide.shortBulletSummary.take(3).forEach { point ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "•",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    BiDiText(
                                        text = point,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "کاربرد ملموس روزمره:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            BiDiText(
                                text = minusZeroGuide.realLifeApplication,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // ۰. کارت تمرین تعاملی محو و نمایش کلمات کلیدی (Cloze Active Recall Card)
            if (isClozePracticeActive && extractedClozeItems.isNotEmpty()) {
                item(key = "${enrichedLesson.id}_cloze_memory_drill") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = HomeSurface(),
                        border = BorderStroke(1.dp, HomePrimary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cloze_memory_drill_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(LessonSpacing.paragraph)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "تمرین حافظه فعال (بازیابی کلمات کلیدی)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = HomePrimary,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    onClick = {
                                        val allRevealed = extractedClozeItems.all { revealedClozeKeys[it.first] == true }
                                        extractedClozeItems.forEach { (k, _, _) ->
                                            revealedClozeKeys[k] = !allRevealed
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = HomePrimary
                                ) {
                                    Text(
                                        text = if (extractedClozeItems.all { revealedClozeKeys[it.first] == true }) "محو مجدد همه" else "نمایش همه",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = HomeOnPrimary,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            extractedClozeItems.forEach { (itemId, maskedContext, hiddenWord) ->
                                val isRevealed = revealedClozeKeys[itemId] == true
                                Surface(
                                    onClick = { revealedClozeKeys[itemId] = !isRevealed },
                                    shape = RoundedCornerShape(12.dp),
                                    color = HomeBackground,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isRevealed) HomeGreen else HomeBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        BiDiText(
                                            text = if (isRevealed) maskedContext.replace("« ░░░░░░ »", "«$hiddenWord»") else maskedContext,
                                            style = MaterialTheme.typography.bodySmall,
                                            isUnderlineEnabled = isRevealed,
                                            isHighlighterEnabled = isRevealed
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isRevealed) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = if (isRevealed) "پاسخ کلیدی: $hiddenWord" else "ضربه بزنید تا پاسخ نمایش داده شود",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isRevealed) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ۱. نوار خلاصه و ابزار کمک‌معلم (تمیز، مستقیم و بدون توضیحات اضافه؛ جزئیات منبع پشت دکمه «!»)
            if (studySectionFilter in listOf(0, 4)) {
                item(key = "${enrichedLesson.id}_overview") {
                    var showOverviewMeta by remember(enrichedLesson.id) { mutableStateOf(false) }
                    val originInfo = enrichedLesson.prerequisiteGradeAndCourseInfo()
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = HomeSurface(),
                        border = BorderStroke(1.dp, HomeBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("minus_zero_assistant_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = BidiFormatter.formatMixedPersianText(enrichedLesson.subcategoryFolder().second),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = lessonAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = {
                                            activeAssistAction = if (activeAssistAction == 7) -1 else 7
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (activeAssistAction == 7) lessonAccent else MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.testTag("toggle_10_step_guide_btn")
                                    ) {
                                        Text(
                                            text = if (activeAssistAction == 7) "بستن خلاصه" else "خلاصه ۱۰ گام",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (activeAssistAction == 7) HomeOnPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                isBookmarked = !isBookmarked
                                                onSaveState(
                                                    isCompleted,
                                                    isBookmarked,
                                                    userNote,
                                                    if (isCompleted) 100 else (progress?.masteryPercent ?: 50)
                                                )
                                            }
                                            .testTag("toggle_favorite_banner"),
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isBookmarked) MaterialTheme.colorScheme.primaryContainer else HomeBackground,
                                        border = BorderStroke(1.dp, if (isBookmarked) lessonAccent else HomeBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                contentDescription = null,
                                                tint = if (isBookmarked) lessonAccent else HomeMuted,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (isBookmarked) "نشان‌شده" else "نشان کردن",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isBookmarked) MaterialTheme.colorScheme.onPrimaryContainer else HomeText
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = if (showOverviewMeta) lessonAccent else lessonAccent.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, lessonAccent.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .clickable { showOverviewMeta = !showOverviewMeta }
                                            .testTag("lesson_prerequisite_identity_card")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "!",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Black,
                                                color = if (showOverviewMeta) Color.White else lessonAccent
                                            )
                                        }
                                    }
                                }
                            }

                            BiDiText(
                                text = "💡 به زبان ساده: ${enrichedLesson.subtitle}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = HomeText
                            )

                            AnimatedVisibility(visible = showOverviewMeta) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = HomeBackground,
                                    border = BorderStroke(1.dp, HomeBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = BidiFormatter.formatMixedPersianText("📌 $originInfo"),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = lessonAccent
                                        )
                                        Text(
                                            text = "منبع: ${minusZeroGuide.sourceMetadata.textbookTitle}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = HomeMuted
                                        )
                                        if (prerequisiteLinks.isNotEmpty()) {
                                            prerequisiteLinks.forEach { link ->
                                                Surface(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable { onNavigateToLesson(link.prerequisiteLessonId) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = HomeSurface(),
                                                    border = BorderStroke(0.8.dp, HomeBorder)
                                                ) {
                                                    Text(
                                                        text = "🔗 پیش‌نیاز: ${link.prerequisiteTitle}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = HomePrimary,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            val assistButtons = listOf(
                                Triple(0, "ساده‌تر توضیح بده", "assist_btn_simpler"),
                                Triple(1, "با شکل نشان بده", "assist_btn_diagram"),
                                Triple(2, "یک مثال دیگر بزن", "assist_btn_example"),
                                Triple(3, "از پایه‌تر شروع کن", "assist_btn_prerequisite"),
                                Triple(4, "مرحله‌به‌مرحله حل کن", "assist_btn_step_by_step"),
                                Triple(5, "از من امتحان بگیر", "assist_btn_test_me"),
                                Triple(6, "این قسمت را دوباره مرور کن", "assist_btn_review")
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                assistButtons.forEach { (idx, label, tag) ->
                                    val selected = activeAssistAction == idx
                                    Surface(
                                        onClick = {
                                            activeAssistAction = if (selected) -1 else idx
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) lessonAccent else HomeBackground,
                                        border = BorderStroke(1.dp, if (selected) lessonAccent else HomeBorder),
                                        modifier = Modifier.testTag(tag)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) HomeOnPrimary else HomeText,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = activeAssistAction != -1,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = HomeBackground,
                                    border = BorderStroke(1.dp, lessonAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        when (activeAssistAction) {
                                            0 -> {
                                                Text(
                                                    text = "۱. توضیح به زبان فوق‌العاده ساده و خودمانی:",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = lessonAccent
                                                )
                                                BiDiText(
                                                    text = minusZeroGuide.extraSimpleExplanation,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                                HorizontalDivider(thickness = 1.dp, color = HomeBorder)
                                                Text(
                                                    text = "معنی واژه‌های تخصصی این درس به زبان ساده:",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = HomeText
                                                )
                                                minusZeroGuide.vocabularyGlossary.forEach { (term, meaning) ->
                                                    BiDiText(
                                                        text = "• $term: $meaning",
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                            }
                                            1 -> {
                                                Text(
                                                    text = "۲. نمایش تصویری، نمودار و انیمیشن گام‌به‌گام مبحث:",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = lessonAccent
                                                )
                                                BiDiText(
                                                    text = "الگوی دیداری: ${minusZeroGuide.simpleVisualBlueprint}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                LessonInteractiveVisualCard(
                                                    lesson = enrichedLesson,
                                                    subjectColor = lessonAccent
                                                )
                                            }
                                            2 -> {
                                                Text(
                                                    text = "۳. مثال ملموس دیگر از زندگی روزمره:",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = lessonAccent
                                                )
                                                BiDiText(
                                                    text = minusZeroGuide.extraEverydayExample,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                            3 -> {
                                                Text(
                                                    text = "۴. شروع از پایه‌ترین نقطه (پیش‌نیازهای منفی صفر):",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = lessonAccent
                                                )
                                                BiDiText(
                                                    text = minusZeroGuide.minusZeroPrerequisiteText,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                                if (prerequisiteLinks.isNotEmpty()) {
                                                    Text(
                                                        text = "برای مطالعه درس پیش‌نیاز قبلی روی دکمه زیر بزنید:",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = HomeMuted
                                                    )
                                                    val firstPre = prerequisiteLinks.first()
                                                    OutlinedButton(
                                                        onClick = { onNavigateToLesson(firstPre.prerequisiteLessonId) },
                                                        shape = RoundedCornerShape(10.dp)
                                                    ) {
                                                        Text("رفتن به پیش‌نیاز: ${firstPre.prerequisiteTitle}")
                                                    }
                                                }
                                            }
                                            4 -> {
                                                Text(
                                                    text = "۵. حل مرحله‌به‌مرحله و بدون پرش مثال پایه:",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = lessonAccent
                                                )
                                                BiDiText(
                                                    text = "صورت مثال: ${minusZeroGuide.superEasyExampleQuestion}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                minusZeroGuide.superEasyExampleSteps.forEachIndexed { idx, s ->
                                                    BiDiText(
                                                        text = "قدم ${BidiFormatter.toPersianDigits((idx + 1).toString())}: $s",
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                            }
                                            5 -> {
                                                Text(
                                                    text = "۶. تمرین کوچک هدایت‌شده (با تشخیص گام اشتباه):",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = lessonAccent
                                                )
                                                BiDiText(
                                                    text = minusZeroGuide.guidedExerciseQuestion,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                BiDiText(
                                                    text = minusZeroGuide.guidedExerciseHint,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = HomeMuted
                                                )
                                                minusZeroGuide.guidedExerciseOptions.forEachIndexed { optIdx, opt ->
                                                    val isSel = guidedSelectedOption == optIdx
                                                    val isCorr = optIdx == minusZeroGuide.guidedExerciseCorrectIndex
                                                    Surface(
                                                        onClick = { guidedSelectedOption = optIdx },
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = when {
                                                            isSel && isCorr -> MaterialTheme.colorScheme.tertiaryContainer
                                                            isSel && !isCorr -> MaterialTheme.colorScheme.errorContainer
                                                            else -> HomeSurface()
                                                        },
                                                        border = BorderStroke(
                                                            1.dp,
                                                            when {
                                                                isSel && isCorr -> HomeGreen
                                                                isSel && !isCorr -> MaterialTheme.colorScheme.error
                                                                else -> HomeBorder
                                                            }
                                                        ),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        BiDiText(
                                                            text = "${BidiFormatter.toPersianDigits((optIdx + 1).toString())}) $opt",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            modifier = Modifier.padding(10.dp)
                                                        )
                                                    }
                                                }
                                                if (guidedSelectedOption in minusZeroGuide.guidedExerciseStepDiagnosis.indices) {
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = HomeSurface(),
                                                        border = BorderStroke(1.dp, HomeBorder),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        BiDiText(
                                                            text = minusZeroGuide.guidedExerciseStepDiagnosis[guidedSelectedOption],
                                                            style = MaterialTheme.typography.bodySmall,
                                                            modifier = Modifier.padding(10.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            6 -> {
                                                Text(
                                                    text = "۷. مرور سریع، خلاصه نکات و جلوگیری از اشتباه رایج:",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = lessonAccent
                                                )
                                                minusZeroGuide.shortBulletSummary.forEach { bullet ->
                                                    BiDiText(
                                                        text = "• $bullet",
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                                HorizontalDivider(thickness = 1.dp, color = HomeBorder)
                                                BiDiText(
                                                    text = "هشدار اشتباه رایج: ${minusZeroGuide.commonMistakeAndPrevention}",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                            7 -> {
                                                Text(
                                                    text = "الگوی کامل ۱۰ مرحله‌ای آموزش از منفی صفر:",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = lessonAccent
                                                )
                                                BiDiText(text = "۱. این موضوع درباره چیست؟ ${minusZeroGuide.oneSentenceWhatIsIt}", style = MaterialTheme.typography.bodySmall)
                                                BiDiText(text = "۲. کاربرد در زندگی واقعی: ${minusZeroGuide.realLifeApplication}", style = MaterialTheme.typography.bodySmall)
                                                BiDiText(text = "۳. تصویر ذهنی ساده: ${minusZeroGuide.simpleVisualBlueprint}", style = MaterialTheme.typography.bodySmall)
                                                Text(text = "۴. توضیح قدم‌به‌قدم به زبان ساده:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = HomeText)
                                                minusZeroGuide.stepByStepSimpleExplanation.forEach { s ->
                                                    BiDiText(text = "• $s", style = MaterialTheme.typography.bodySmall)
                                                }
                                                BiDiText(text = "۵. مثال آسان: ${minusZeroGuide.superEasyExampleQuestion}", style = MaterialTheme.typography.bodySmall)
                                                Text(text = "۶. حل مرحله‌به‌مرحله مثال:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = HomeText)
                                                minusZeroGuide.superEasyExampleSteps.forEach { s ->
                                                    BiDiText(text = "• $s", style = MaterialTheme.typography.bodySmall)
                                                }
                                                BiDiText(text = "۸. اشتباه رایج و راه جلوگیری: ${minusZeroGuide.commonMistakeAndPrevention}", style = MaterialTheme.typography.bodySmall)
                                                BiDiText(text = "۱۰. بررسی فهم مطلب: ${minusZeroGuide.checkUnderstandingQuestion}\n${minusZeroGuide.checkUnderstandingAnswer}", style = MaterialTheme.typography.bodySmall)
                                                HorizontalDivider(thickness = 1.dp, color = HomeBorder)
                                                Text(text = "سؤال تشریحی امتحان نهایی و پاسخ استاندارد:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = lessonAccent)
                                                BiDiText(text = minusZeroGuide.finalExamWrittenQuestion, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                                BiDiText(text = minusZeroGuide.finalExamStandardAnswer, style = MaterialTheme.typography.bodySmall)
                                                HorizontalDivider(thickness = 1.dp, color = HomeBorder)
                                                Text(text = "نکات کنکوری و دام‌های تستی:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = lessonAccent)
                                                minusZeroGuide.konkoorTipsAndTraps.forEach { tip ->
                                                    BiDiText(text = "• $tip", style = MaterialTheme.typography.bodySmall)
                                                }
                                                HorizontalDivider(thickness = 1.dp, color = HomeBorder)
                                                Text(text = "مسیر ۹ سطحی پیشرفت در این مبحث (از سطح ۰ تا سطح ۸):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = lessonAccent)
                                                nineLevelPath.forEach { (levelTitle, levelDetail) ->
                                                    BiDiText(
                                                        text = "• $levelTitle: $levelDetail",
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ۰.۵. راهنمای تصویری زیر صفر عربی و انگلیسی + کارت متد ابداعی رمزنگاری و شگرد حل ۵ ثانیه‌ای
            if (studySectionFilter in listOf(0, 4)) {
                if (enrichedLesson.normalizedSubjectId() == "arabic") {
                    item(key = "${enrichedLesson.id}_arabic_zero_guide") {
                        com.aistudio.konkoorensani.fhkzqp.ui.components.ArabicZeroToMasterVisualGuide(
                            accentColor = lessonAccent,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
                if (enrichedLesson.normalizedSubjectId() == "english") {
                    item(key = "${enrichedLesson.id}_english_zero_guide") {
                        com.aistudio.konkoorensani.fhkzqp.ui.components.EnglishZeroToMasterVisualGuide(
                            accentColor = lessonAccent,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }

                item(key = "${enrichedLesson.id}_speed_mnemonic_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = HomeSurface(),
                        border = BorderStroke(1.2.dp, lessonAccent.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("speed_mnemonic_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = lessonAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = BidiFormatter.formatMixedPersianText(advancedMethod.methodTitle),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Black,
                                    color = lessonAccent
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = lessonAccent.copy(alpha = 0.08f),
                                border = BorderStroke(0.8.dp, lessonAccent.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                BiDiText(
                                    text = "🧠 ${advancedMethod.mnemonicCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = HomeText,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            BiDiText(
                                text = "⚡ الگوریتم ۵ ثانیه‌ای حل تست بدون گیر افتادن در حفظیات:\n${advancedMethod.fiveSecondAlgorithm}",
                                style = MaterialTheme.typography.bodySmall,
                                color = HomeText
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = HomeBackground,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                BiDiText(
                                    text = "✨ مثال و کلید ابداعی: ${advancedMethod.exampleShortcut}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = lessonAccent,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ۲. گام‌های تدریس مفهومی کتاب درسی
            if (studySectionFilter in listOf(0, 4)) {
                val detailLevel = themeController.explanationDetailLevel
                val showMnemonics = themeController.showMnemonicsAndMemoryTricks
                itemsIndexed(
                    enrichedLesson.steps,
                    key = { _, step -> "${enrichedLesson.id}_step_${step.stepNumber}_${step.title.hashCode()}" }
                ) { stepIdx, step ->
                    var isStepFolderExpanded by remember(enrichedLesson.id, stepIdx) {
                        mutableStateOf(stepIdx == 0)
                    }
                    val stepMaskKey = "step_body_mask_${step.stepNumber}"
                    val isStepMasked = isClozePracticeActive && revealedClozeKeys[stepMaskKey] != true
                    var showFullStepTextInBriefMode by remember(enrichedLesson.id, stepIdx) { mutableStateOf(false) }
                    val cleanedExplanation = remember(step.simpleExplanation) {
                        cleanLessonExplanation(step.simpleExplanation)
                    }
                    val rawStepText = remember(cleanedExplanation, detailLevel, showFullStepTextInBriefMode) {
                        if (detailLevel == "BRIEF" && !showFullStepTextInBriefMode && cleanedExplanation.length > 260) {
                            cleanedExplanation.lines().filter { it.isNotBlank() }.take(2).joinToString("\n")
                        } else {
                            cleanedExplanation
                        }
                    }
                    val displayedStepExplanation = remember(rawStepText, isStepMasked) {
                        if (!isStepMasked) rawStepText
                        else rawStepText.replace(Regex("«([^»]{2,45})»"), "« ░░░░ (ضربه بزن) ░░░░ »")
                    }
                    val pairedExample = remember(stepIdx, enrichedLesson.workedExamples) {
                        enrichedLesson.workedExamples.getOrNull(stepIdx)
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(LessonSpacing.example)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = HomeSurface(),
                            border = BorderStroke(
                                width = if (isStepFolderExpanded) 1.5.dp else 1.dp,
                                color = if (isStepFolderExpanded) lessonAccent.copy(alpha = 0.55f) else HomeBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(LessonSpacing.paragraph)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isStepFolderExpanded) lessonAccent.copy(alpha = 0.10f)
                                            else HomeBackground
                                        )
                                        .clickable { isStepFolderExpanded = !isStepFolderExpanded }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            color = lessonAccent,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = BidiFormatter.toPersianDigits(step.stepNumber.toString()),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Black,
                                                    color = HomeOnPrimary
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        BiDiText(
                                            text = step.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = HomeText,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (isClozePracticeActive && isStepFolderExpanded) {
                                            Surface(
                                                onClick = {
                                                    revealedClozeKeys[stepMaskKey] = !(revealedClozeKeys[stepMaskKey] ?: false)
                                                },
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = if (isStepMasked) "نمایش کلمات" else "محو کلمات",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = if (isStepFolderExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null,
                                            tint = lessonAccent
                                        )
                                    }
                                }

                                AnimatedVisibility(
                                    visible = isStepFolderExpanded,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(LessonSpacing.paragraph)
                                    ) {
                                        BiDiText(
                                            text = displayedStepExplanation,
                                            style = MaterialTheme.typography.bodyLarge,
                                            isUnderlineEnabled = themeController.isUnderlineKeyPointsEnabled,
                                            isHighlighterEnabled = themeController.isHighlighterEnabled
                                        )

                                        if (detailLevel == "BRIEF" && step.simpleExplanation.length > 260) {
                                            Surface(
                                                onClick = { showFullStepTextInBriefMode = !showFullStepTextInBriefMode },
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                            ) {
                                                Text(
                                                    text = if (showFullStepTextInBriefMode) "نمایش خلاصه ▲" else "نمایش توضیح کامل تشریحی ▼",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = lessonAccent,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                )
                                            }
                                        }

                                        if (step.visualDiagramText.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            SmartDiagramAndFormulaBlock(
                                                rawText = step.visualDiagramText,
                                                accentColor = lessonAccent
                                            )
                                        }

                                        if (showMnemonics && step.memoryTrick.isNotBlank()) {
                                            GoldenKeyPointCalloutCard(
                                                keyPointText = step.memoryTrick,
                                                title = "نکته‌سنجی و رمز گام ${step.stepNumber}",
                                                level = GoldenPointLevel.autoDetect(step.memoryTrick)
                                            )
                                        }

                                        // مثال کاربردی مرتبط دقیقاً زیر مفهوم همین گام (در تب درس‌نامه)
                                        if (pairedExample != null && studySectionFilter == 0) {
                                            var showInlineSolution by remember(stepIdx) { mutableStateOf(false) }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(14.dp),
                                                color = HomeBackground,
                                                border = BorderStroke(1.dp, HomeBorder)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "مثال کاربردی مرتبط با گام ${BidiFormatter.toPersianDigits(step.stepNumber.toString())}",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = lessonAccent,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Surface(
                                                            onClick = { showInlineSolution = !showInlineSolution },
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = if (showInlineSolution) lessonAccent else HomeSurface(),
                                                            border = BorderStroke(1.dp, if (showInlineSolution) lessonAccent else HomeBorder)
                                                        ) {
                                                            Text(
                                                                text = if (showInlineSolution) "بستن پاسخ" else "مشاهده پاسخ تشریحی",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (showInlineSolution) HomeOnPrimary else lessonAccent,
                                                                maxLines = 1,
                                                                softWrap = false,
                                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                            )
                                                        }
                                                    }
                                                    BiDiText(
                                                        text = pairedExample.question,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = HomeText
                                                    )
                                                    AnimatedVisibility(
                                                        visible = showInlineSolution,
                                                        enter = expandVertically() + fadeIn(),
                                                        exit = shrinkVertically() + fadeOut()
                                                    ) {
                                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                            HorizontalDivider(thickness = 1.dp, color = HomeBorder)
                                                            SmartDiagramAndFormulaBlock(
                                                                rawText = pairedExample.stepByStepSolution,
                                                                accentColor = lessonAccent
                                                            )
                                                            if (pairedExample.commonTrapAlert.isNotBlank()) {
                                                                GoldenKeyPointCalloutCard(
                                                                    keyPointText = pairedExample.commonTrapAlert,
                                                                    title = "نکته مهم و دام طراح",
                                                                    level = GoldenPointLevel.TRAFFIC_RED
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // نمودار تعاملی و انیمیشن آموزشی مرتبط بلافاصله پس از مفهوم اصلی (گام اول)
                        if (stepIdx == 0) {
                            var showInlineInteractive by remember(enrichedLesson.id) { mutableStateOf(false) }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = HomeSurface(),
                                border = BorderStroke(1.dp, HomeBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "شبیه‌ساز و نمودار تعاملی این مبحث",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = HomeText
                                            )
                                            Text(
                                                text = "مشاهده گام‌به‌گام و تعاملی مفهوم تدریس‌شده در همین بخش",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = HomeMuted
                                            )
                                        }
                                        Surface(
                                            onClick = { showInlineInteractive = !showInlineInteractive },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (showInlineInteractive) lessonAccent else MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = if (showInlineInteractive) "بستن شبیه‌ساز" else "اجرای شبیه‌ساز",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (showInlineInteractive) HomeOnPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                    AnimatedVisibility(
                                        visible = showInlineInteractive,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut()
                                    ) {
                                        LessonInteractiveVisualCard(
                                            lesson = enrichedLesson,
                                            subjectColor = lessonAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // فرمول‌ها و قواعد اصلی درس
                if (enrichedLesson.goldenFormulas.isNotEmpty()) {
                    item(key = "${enrichedLesson.id}_golden_formulas") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = HomeSurface(),
                            border = BorderStroke(1.dp, HomeBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = lessonAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "فرمول‌ها و قواعد اصلی درس",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = lessonAccent
                                    )
                                }
                                SmartDiagramAndFormulaBlock(
                                    rawText = enrichedLesson.goldenFormulas.joinToString("\n"),
                                    accentColor = lessonAccent
                                )
                            }
                        }
                    }
                }
            }

            // ۳. مثال‌های حل‌شده و تست‌های خودآزمایی (تب ۱ و نمایش یکجا ۴ — استفاده یکپارچه از enrichedLesson)
            if (studySectionFilter in listOf(1, 4)) {
                itemsIndexed(
                    enrichedLesson.workedExamples,
                    key = { idx, _ -> "${enrichedLesson.id}_worked_ex_$idx" }
                ) { exIndex, ex ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = HomeSurface(),
                        border = BorderStroke(1.dp, HomeBorder)
                    ) {
                        var isDiagramExpanded by remember(exIndex) { mutableStateOf(false) }

                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = BidiFormatter.formatMixedPersianText("مثال حل‌شده ${exIndex + 1}:"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = lessonAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { isDiagramExpanded = !isDiagramExpanded },
                                    color = if (isDiagramExpanded) MaterialTheme.colorScheme.primaryContainer else HomeBackground,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, HomeBorder)
                                ) {
                                    Text(
                                        text = if (isDiagramExpanded) "▲ بستن نمودار" else "▼ مشاهده نمودار",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = lessonAccent,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            BiDiText(
                                text = ex.question,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )

                            androidx.compose.animation.AnimatedVisibility(
                                visible = isDiagramExpanded,
                                enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.expandVertically(),
                                exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.shrinkVertically()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    WorkedExampleVisualDiagram(
                                        lesson = enrichedLesson,
                                        exampleIndex = exIndex,
                                        example = ex,
                                        accentColor = lessonAccent
                                    )

                                    // نمودار درختی و نقشه مفهومی
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = HomeBackground,
                                        border = BorderStroke(1.dp, HomeBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "نمودار درختی و کالبدشکافی ساختار این مثال:",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = lessonAccent
                                            )
                                            val treeLines = remember(ex.question, ex.stepByStepSolution) {
                                                buildList {
                                                    add("سرنخ اصلی ──> ${ex.question}")
                                                    ex.stepByStepSolution.lines().filter { it.isNotBlank() }.take(3).forEachIndexed { sIdx, sLine ->
                                                        val prefix = if (sIdx == 0) "├── گام ۱" else if (sIdx == 1) "├── گام ۲" else "└── نتیجه"
                                                        add("$prefix ──> ${sLine.trim()}")
                                                    }
                                                }
                                            }
                                            SmartDiagramAndFormulaBlock(
                                                rawText = treeLines.joinToString("\n"),
                                                accentColor = lessonAccent
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 1.dp, color = HomeBorder)

                            Text(
                                text = "گام‌های حل تشریحی:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = lessonAccent
                            )

                            SmartDiagramAndFormulaBlock(
                                rawText = ex.stepByStepSolution,
                                accentColor = lessonAccent
                            )
                            if (ex.commonTrapAlert.isNotBlank()) {
                                GoldenKeyPointCalloutCard(
                                    keyPointText = ex.commonTrapAlert,
                                    title = "تله کنکوری و دام طراح",
                                    level = GoldenPointLevel.TRAFFIC_RED,
                                    tags = listOf("تله_طراح", "دام_تستی")
                                )
                            }
                        }
                    }
                }

                // Textbook Summary & Interactive Mini-Check (Guarded by showUnderstandingCheck setting)
                if (themeController.showUnderstandingCheck) {
                item(key = "${enrichedLesson.id}_summary_check") {
                    val mini = enrichedLesson.miniCheck
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = HomeSurface(),
                        border = BorderStroke(1.dp, HomeBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = HomeGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "سوال خودآزمایی انتهای درس:",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = HomeText
                                )
                            }
                            BiDiText(
                                text = "پرسش: ${mini.question}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )

                            if (mini.options.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    mini.options.forEachIndexed { optIdx, optText ->
                                        val optNumFa = BidiFormatter.toPersianDigits((optIdx + 1).toString())
                                        val isSelected = selectedMiniOption == optIdx
                                        val isCorrect = optIdx == mini.correctIndex
                                        val bgColor = when {
                                            (showMiniAnswer || selectedMiniOption != -1) && isCorrect ->
                                                MaterialTheme.colorScheme.tertiaryContainer
                                            isSelected && !isCorrect ->
                                                MaterialTheme.colorScheme.errorContainer
                                            else -> HomeBackground
                                        }
                                        val borderColor = when {
                                            (showMiniAnswer || selectedMiniOption != -1) && isCorrect ->
                                                HomeGreen
                                            isSelected && !isCorrect ->
                                                MaterialTheme.colorScheme.error
                                            else -> HomeBorder
                                        }
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    selectedMiniOption = optIdx
                                                    showMiniAnswer = true
                                                },
                                            color = bgColor,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, borderColor)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                BiDiText(
                                                    text = "گزینه $optNumFa) $optText",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = if (isCorrect && (showMiniAnswer || selectedMiniOption != -1)) FontWeight.Bold else FontWeight.Normal,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if ((showMiniAnswer || selectedMiniOption != -1) && isCorrect) {
                                                    Text(
                                                        text = "✓ پاسخ صحیح",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = HomeGreen
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Surface(
                                color = HomeBackground,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, HomeBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (selectedMiniOption != -1 && selectedMiniOption != mini.correctIndex) {
                                        Text(
                                            text = "تحلیل مرحله‌ای علت اشتباه (آموزش مجدد بدون سرزنش):",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        val diagText = minusZeroGuide.guidedExerciseStepDiagnosis
                                            .getOrNull(selectedMiniOption)
                                            ?: minusZeroGuide.commonMistakeAndPrevention
                                        BiDiText(
                                            text = diagText,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        HorizontalDivider(thickness = 1.dp, color = HomeBorder)
                                    }
                                    Text(
                                        text = "پاسخ تشریحی و دلیل علمی:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = lessonAccent
                                    )
                                    BiDiText(
                                        text = mini.explanation,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }

            // ۴. کارگاه تصویری تعاملی و نمودارها (در تب ۲ و همچنین در تب ۴ نمایش یکجا)
            if (studySectionFilter in listOf(2, 4)) {
                item(key = "${enrichedLesson.id}_interactive_visual_card") {
                    LessonInteractiveVisualCard(
                        lesson = enrichedLesson,
                        subjectColor = lessonAccent
                    )
                }

                // راهنمای تصویری اختصاصی همین مبحث (بدون قاطی کردن سایر فصل‌ها)
                val normSubj = enrichedLesson.normalizedSubjectId()
                if (normSubj == "arabic" && (enrichedLesson.id.contains("sigha") || enrichedLesson.id.contains("feal") || enrichedLesson.id.contains("mazi") || enrichedLesson.id.contains("mozare") || enrichedLesson.orderIndex <= 2)) {
                    item(key = "${enrichedLesson.id}_arabic_14_conjugations_table") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = HomeSurface(),
                            border = BorderStroke(1.dp, HomeBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "جدول کامل و استاندارد ۱۴ صیغه عربی (تطبیق ضمیر، ماضی، مضارع و معنی دقیق):",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = lessonAccent
                                )
                                com.aistudio.konkoorensani.fhkzqp.ui.components.EducationalStructuredTable(
                                    rows = MinusZeroLearningEngine.arabic14ConjugationGuideRows,
                                    accentColor = lessonAccent
                                )
                            }
                        }
                    }
                }
            }

            // ۵. نکات تستی و رمزهای ۵ ثانیه‌ای (در تب ۲ کارگاه و نکات)
            if (studySectionFilter in listOf(2, 3, 4)) {
                item(key = "${lesson.id}_slow_learner_super_method") {
                    SlowLearnerSuperMethodCard(
                        lesson = lesson,
                        accentColor = lessonAccent
                    )
                }

                item(key = "${lesson.id}_advanced_mnemonic_method") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = HomeSurface(),
                        border = BorderStroke(1.dp, HomeBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = lessonAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                BiDiText(
                                    text = advancedMethod.methodTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = lessonAccent,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Surface(
                                color = HomeBackground,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, HomeBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    BiDiText(
                                        text = "کد رمزی حافظه: ${advancedMethod.mnemonicCode}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = lessonAccent
                                    )
                                    BiDiText(
                                        text = advancedMethod.fiveSecondAlgorithm,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = HomeText
                                    )
                                    BiDiText(
                                        text = "مثال ۵ ثانیه‌ای: ${advancedMethod.exampleShortcut}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = HomeGreen
                                    )
                                }
                            }
                            if (themeController.showMnemonicsAndMemoryTricks) {
                                Surface(
                                    color = HomeBackground,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, HomeBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "رمزیادگیری علمی ۶بخشی و روش جایگزین بدون حفظ کردن:",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = lessonAccent
                                        )
                                        sixPartMnemonic.forEach { (partTitle, partBody) ->
                                            BiDiText(
                                                text = "$partTitle: $partBody",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "${lesson.id}_exam_nuance") {
                    ExamNuanceAnalysisCard(
                        lesson = lesson,
                        accentColor = lessonAccent
                    )
                }

                item(key = "${lesson.id}_scientific_method") {
                    ScientificLessonStudyMethodCard(
                        lesson = lesson,
                        accentColor = lessonAccent
                    )
                }
            }

            // ۶. یادداشت شخصی و دکمه تکمیل درس
            item(key = "${lesson.id}_personal_notes") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = HomeSurface(),
                    border = BorderStroke(1.dp, HomeBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "یادداشت شخصی من برای این درس:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = HomeText
                        )
                        OutlinedTextField(
                            value = userNote,
                            onValueChange = { userNote = it },
                            placeholder = { Text("هر نکته یا خلاصه‌ای که مدنظر دارید اینجا بنویسید...", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_note_input"),
                            shape = RoundedCornerShape(12.dp),
                            minLines = 2
                        )

                        Button(
                            onClick = {
                                isCompleted = !isCompleted
                                onSaveState(
                                    isCompleted,
                                    isBookmarked,
                                    userNote,
                                    if (isCompleted) 100 else 50
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("complete_lesson_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCompleted) HomeGreen else HomePrimary,
                                contentColor = if (isCompleted) MaterialTheme.colorScheme.onTertiary else HomeOnPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isCompleted) "این درس کامل مطالعه شد (ذخیره یادداشت)" else "ثبت مطالعه کامل این درس و ذخیره یادداشت",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScientificLessonStudyMethodCard(
    lesson: ZeroLesson,
    accentColor: Color
) {
    val responsive = LocalResponsiveDimens.current
    var expanded by remember(lesson.id) { mutableStateOf(true) }
    val keyConceptSummary = remember(lesson.id) {
        lesson.goldenFormulas.firstOrNull()
            ?: lesson.steps.firstOrNull()?.memoryTrick?.takeIf { it.isNotBlank() }
            ?: lesson.subtitle
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(responsive.cardCornerRadius))
            .clickable { expanded = !expanded }
            .testTag("scientific_study_method_card"),
        shape = RoundedCornerShape(responsive.cardCornerRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.7.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(responsive.cardInnerPadding),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = accentColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(7.dp),
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "🧠 روش علمی مطالعه این درس (فاینمن + بازیابی فعال)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(
                            text = "چطور این مبحث را در ۱۵ دقیقه برای همیشه در حافظه بلندمدت قفل کنی؟",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (expanded) {
                HorizontalDivider(thickness = 0.5.dp, color = accentColor.copy(alpha = 0.2f))
                BiDiText(
                    text = "• گام ۱ (تکنیک فاینمن): بعد از خواندن گام‌های زیر، چشمانت را ببند و بدون نگاه کردن، هستهٔ اصلی «${lesson.title}» را با زبان ساده برای خودت توضیح بده.\n" +
                        "• گام ۲ (هستهٔ بولد و امتحانی): «$keyConceptSummary» را روی یک برگه کرنل در ۱ خط یادداشت کن.\n" +
                        "• گام ۳ (بازیابی فعال و مرور ۱-۳-۷-۳۰): بلافاصله ۱ مثال حل‌شده پایین صفحه را بدون دیدن جواب حل کن و فردا، ۳ روز بعد و ۷ روز بعد مرور ۲ دقیقه‌ای انجام بده.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun PsychologyMoraleCard(
    themeController: AppThemeController,
    modifier: Modifier = Modifier
) {
    val affirmations = remember {
        listOf(
            "🌱 «آرامش، کلید تمرکز است» — با گام‌های آهسته اما پیوسته، تمام مباحث کنکور انسانی و فرهنگیان کاملاً در ذهنت تثبیت می‌شوند.",
            "✨ «به توانایی و استعدادت اعتماد کن» — هر مبحثی که امروز حتی نصفه یاد می‌گیری، یک قدم بزرگ به سمت صندلی دانشگاه فرهنگیان است.",
            "💡 «ذهن آرام، یادگیری را دوچندان می‌کند» — یک نفس عمیق بکش؛ استرس کنکور طبیعی است اما تو با مطالعه منظم قوی‌تر از هر اضطرابی هستی.",
            "🏆 «موفقیت‌های بزرگ حاصل تکرار قدم‌های کوچک روزانه است» — فقط به برنامه امروزت متعهد باش، فردا خودش ساخته می‌شود.",
            "🌿 «هیچ زحمتی در این مسیر بی‌پاسخ نمی‌ماند» — تمام این نکته‌برداری‌ها و تست‌ها، پایه‌های معلمی دلسوز و موفق در آینده کشور را می‌سازند.",
            "☕ «خستگی، نشانه پیشرفت است نه شکست» — هر زمان حس کردی کشش نداری، ۱۰ دقیقه چشمانت را ببند، آب بنوش و دوباره با طراوت شروع کن."
        )
    }
    var quoteIndex by remember { mutableIntStateOf(0) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("psychology_morale_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        shape = CircleShape,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Spa,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "پیام آرامش و انرژی امروز",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    onClick = {
                        quoteIndex = (quoteIndex + 1) % affirmations.size
                    },
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("next_morale_quote_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Autorenew,
                            contentDescription = "پیام بعدی",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "پیام بعدی",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Text(
                text = BidiFormatter.formatMixedPersianText(affirmations[quoteIndex]),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                lineHeight = 23.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DinOZendegiHeroCalloutCard(
    onOpenDiniLessons: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.28f),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onOpenDiniLessons() }
            .testTag("din_o_zendegi_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_leaf_dini),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "دین و زندگی ۱، ۲ و ۳ جامع انسانی",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "ضریب ۱۴.۲۳ نهایی + ۵۰٪ دفترچه ۳ فرهنگیان",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // اطلاعات تحلیلی مصوبه سنجش به صورت یکپارچه و بدون هیچ پنجره بازشو
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "مصوبه سنجش و شورای عالی انقلاب فرهنگی:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Text(
                        text = "• حذف عمومی‌ها از کنکور سراسری اما انتقال به ۶۰٪ قطعی سوابق تحصیلی\n• بالاترین ضریب دروس نهایی (دینی دوازدهم = ۱۴.۲۳)\n• ۵۰٪ سوالات دفترچه اختصاصی فرهنگیان مستقیماً از کتاب‌های دینی دهم تا دوازدهم",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }

            Button(
                onClick = onOpenDiniLessons,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "ورود مستقیم به درسنامه‌های دین و زندگی ➔",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun OfficialSourceLinksCard() {
    val uriHandler = LocalUriHandler.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🌐 مراجع و لینک‌های مستقیم استعلام صحت اطلاعات:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            val links = listOf(
                "سازمان سنجش آموزش کشور (دفترچه‌ها و اخبار کنکور)" to "https://www.sanjesh.org",
                "پنجره خدمات آموزش و پرورش (ثبت‌نام نهایی و ترمیم معدل)" to "https://my.medu.ir",
                "پایگاه کشوری چاپ و توزیع کتاب‌های درسی (کتب رسمی)" to "https://chap.sch.ir",
                "شورای عالی انقلاب فرهنگی (مصوبات کنکور و سوابق تحصیلی)" to "https://sccr.ir",
                "دانشگاه فرهنگیان (اخبار پذیرش دانشجو-معلم)" to "https://cfu.ac.ir"
            )

            links.forEach { (title, url) ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            runCatching { uriHandler.openUri(url) }
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "• $title:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = url,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// DEDICATED SUBJECT HUB SUB-VIEWS
// ==========================================

@Composable
fun SubjectTestBankView(
    subjectId: String,
    subjectTitle: String,
    accentColor: Color,
    lessons: List<ZeroLesson>
) {
    val responsive = LocalResponsiveDimens.current

    val quizItems = remember(subjectId, lessons) {
        val fromLessons = lessons.map { lesson ->
            Pair(lesson.title, lesson.miniCheck)
        }
        val fromBank = FlashcardAndQuizBank.quizQuestions
            .filter {
                it.subjectId == subjectId ||
                    SubjectCatalog.getSubjectById(it.subjectId).id == subjectId
            }
            .map { q ->
                Pair(
                    q.difficultyTag.ifBlank { subjectTitle },
                    MiniCheckQuestion(
                        question = q.questionText,
                        options = q.options,
                        correctIndex = q.correctOptionIndex,
                        explanation = buildString {
                            append(q.zeroLevelSolution)
                            if (q.shortcutTechnique.isNotBlank()) {
                                append("\n⚡ تکنیک سریع: ")
                                append(q.shortcutTechnique)
                            }
                        }
                    )
                )
            }
        (fromLessons + fromBank).distinctBy { it.second.question.trim() }
    }

    if (quizItems.isEmpty()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(responsive.horizontalPadding),
            color = accentColor.copy(alpha = 0.08f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "📝 سوالات و تست‌های اختصاصی $subjectTitle",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "تست‌های خرداد و کنکور این درس به ترتیب در انتهای گام‌های درسنامه قرار دارند. می‌توانید از روی تب «درسنامه‌ها» هر گام را مطالعه و تست مربوطه را حل کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .jellyBounce(),
            contentPadding = PaddingValues(
                start = responsive.horizontalPadding,
                top = 6.dp,
                end = responsive.horizontalPadding,
                bottom = 88.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    color = accentColor.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Quiz,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "📝 بانک تست و خودآزمایی $subjectTitle (${BidiFormatter.toPersianDigits(quizItems.size.toString())} تست)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                            Text(
                                text = "برای پاسخگویی، روی گزینه مورد نظر کلیک کنید تا پاسخ تشریحی و تحلیل گزینه صحیح نمایش داده شود.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            itemsIndexed(quizItems, key = { index, item -> "quiz_${subjectId}_$index" }) { index, (lessonTitle, q) ->
                var selectedOption by remember("quiz_${subjectId}_$index") { mutableStateOf<Int?>(null) }
                var showExplanation by remember("quiz_${subjectId}_$index") { mutableStateOf(false) }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = accentColor.copy(alpha = 0.14f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = BidiFormatter.toPersianDigits((index + 1).toString()),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = accentColor
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = BidiFormatter.formatMixedPersianText(lessonTitle),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            }
                        }

                        Text(
                            text = BidiFormatter.formatMixedPersianText(q.question),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        q.options.forEachIndexed { optIndex, optionText ->
                            val isSelected = selectedOption == optIndex
                            val isCorrect = optIndex == q.correctIndex
                            val optionBg = when {
                                isSelected && isCorrect -> Color(0xFF16A34A).copy(alpha = 0.15f)
                                isSelected && !isCorrect -> Color(0xFFDC2626).copy(alpha = 0.15f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            }
                            val optionBorder = when {
                                isSelected && isCorrect -> Color(0xFF16A34A)
                                isSelected && !isCorrect -> Color(0xFFDC2626)
                                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        selectedOption = optIndex
                                        showExplanation = true
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = optionBg,
                                border = BorderStroke(0.8.dp, optionBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = BidiFormatter.formatMixedPersianText("${BidiFormatter.toPersianDigits((optIndex + 1).toString())}) $optionText"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                                            contentDescription = null,
                                            tint = if (isCorrect) Color(0xFF16A34A) else Color(0xFFDC2626),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (showExplanation) {
                            Surface(
                                color = accentColor.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "💡 پاسخ تشریحی:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor
                                    )
                                    Text(
                                        text = BidiFormatter.formatMixedPersianText(q.explanation),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectStudyMethodView(
    subjectId: String,
    subjectTitle: String,
    accentColor: Color,
    lessons: List<ZeroLesson>
) {
    val responsive = LocalResponsiveDimens.current

    val methodInfo = remember(subjectId) {
        FiveSubjectsMethodRepository.methods.find {
            it.id.contains(subjectId, ignoreCase = true) ||
                (subjectId == "arooz" && it.id.contains("fonoon")) ||
                (subjectId == "farhangian_tarbiat" && it.id.contains("dini")) ||
                (subjectId == "farhangian_hoosh" && it.id.contains("math"))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .jellyBounce(),
        contentPadding = PaddingValues(
            start = responsive.horizontalPadding,
            top = 6.dp,
            end = responsive.horizontalPadding,
            bottom = 88.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "subject_rankers_playbook_$subjectId") {
            com.aistudio.konkoorensani.fhkzqp.ui.components.TopRankersAndSocialTricksHub(
                initialSubjectId = subjectId
            )
        }

        if (methodInfo != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = accentColor.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = methodInfo.iconVector,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = methodInfo.methodTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                        }

                        Text(
                            text = methodInfo.quickSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        HorizontalDivider(
                            color = accentColor.copy(alpha = 0.2f),
                            thickness = 0.7.dp
                        )

                        Text(
                            text = "📌 گام‌های اجرای فوق‌سریع این متد در کنکور:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )

                        methodInfo.stepByStepGuide.forEach { (stepTitle, stepDesc) ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(0.6.dp, accentColor.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "📍 $stepTitle",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor
                                    )
                                    Text(
                                        text = stepDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Surface(
                            color = accentColor.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "🏆 قانون طلایی: ${methodInfo.goldenRuleText}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            }
                        }
                    }
                }
            }
        }

        val repLesson = lessons.firstOrNull()
        if (repLesson != null) {
            item {
                SlowLearnerSuperMethodCard(
                    lesson = repLesson,
                    accentColor = accentColor
                )
            }
        }
    }
}

@Composable
fun SubjectFlashcardsView(
    subjectId: String,
    subjectTitle: String,
    accentColor: Color
) {
    val responsive = LocalResponsiveDimens.current

    val flashcards = remember(subjectId) {
        FlashcardAndQuizBank.flashcards.filter {
            it.subjectId == subjectId ||
                (subjectId == "arooz" && it.subjectId == "fonoon") ||
                (subjectId == "farhangian_tarbiat" && it.subjectId == "farhangian") ||
                (subjectId == "farhangian_hoosh" && it.subjectId == "math")
        }.ifEmpty { FlashcardAndQuizBank.flashcards.take(6) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .jellyBounce(),
        contentPadding = PaddingValues(
            start = responsive.horizontalPadding,
            top = 6.dp,
            end = responsive.horizontalPadding,
            bottom = 88.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                color = accentColor.copy(alpha = 0.08f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "📇 فلش‌کارت‌ها و نکات طلایی $subjectTitle (${BidiFormatter.toPersianDigits(flashcards.size.toString())} کارت)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(
                            text = "روی هر کارت کلیک کنید تا پاسخ ساده و رمز حافظه نمایش داده شود.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(flashcards, key = { it.id }) { card ->
            var isFlipped by remember(card.id) { mutableStateOf(false) }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { isFlipped = !isFlipped }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = accentColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = BidiFormatter.formatMixedPersianText(card.categoryTag),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isFlipped) "نمایش روی کارت ↺" else "نمایش پاسخ و رمز 👁️",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Text(
                        text = BidiFormatter.formatMixedPersianText(card.frontQuestion),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (isFlipped) {
                        HorizontalDivider(color = accentColor.copy(alpha = 0.2f), thickness = 0.7.dp)

                        Text(
                            text = BidiFormatter.formatMixedPersianText(card.backAnswer),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (card.memoryHook.isNotBlank()) {
                            Surface(
                                color = accentColor.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "🎯 رمز یادگیری: ${BidiFormatter.formatMixedPersianText(card.memoryHook)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectBudgetingView(
    subject: SubjectMeta,
    lessonsCount: Int
) {
    val responsive = LocalResponsiveDimens.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .jellyBounce(),
        contentPadding = PaddingValues(
            start = responsive.horizontalPadding,
            top = 6.dp,
            end = responsive.horizontalPadding,
            bottom = 88.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = subject.color.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, subject.color.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "📊 بودجه‌بندی و ضرایب رسمی ${subject.title}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = subject.color
                    )

                    Text(
                        text = "• ضریب کنکور سراسری / فرهنگیان: ${subject.konkoorCoefficient}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "• هدف‌گذاری برای دانش‌آموز زیر صفر: ${subject.targetForZeroStudent}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "• توصیه راهبردی: ${subject.zeroReassurance}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "• تعداد کل درسنامه‌ها: ${BidiFormatter.toPersianDigits(lessonsCount.toString())} درس جامع پله به پله",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = subject.color
                    )
                }
            }
        }
    }
}

@Composable
fun SubjectNahaeeExamsView(
    subjectId: String,
    subjectTitle: String,
    accentColor: Color
) {
    val responsive = LocalResponsiveDimens.current

    val mappedSubjectId = remember(subjectId) {
        when (subjectId) {
            "arooz" -> "fonoon"
            "farhangian_tarbiat" -> "dini"
            "farhangian_hoosh" -> "math"
            else -> subjectId
        }
    }

    val fullBooklets = remember(mappedSubjectId) {
        NahaeeExamsAndTarmimArchive.fullExamBooklets.filter { it.subjectId == mappedSubjectId }
    }

    val nightSummaries = remember(mappedSubjectId) {
        NahaeeExamsAndTarmimArchive.nightBeforeSummaries.filter { it.subjectId == mappedSubjectId }
    }

    val baremItem = remember(mappedSubjectId) {
        NahaeeExamsAndTarmimArchive.baremBandiList.find { it.subjectId == mappedSubjectId }
    }

    val descriptiveQuestions = remember(mappedSubjectId) {
        NahaeeExamsAndTarmimArchive.descriptiveNahaeeQuestions.filter {
            it.subjectId == mappedSubjectId
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .jellyBounce(),
        contentPadding = PaddingValues(
            start = responsive.horizontalPadding,
            top = 6.dp,
            end = responsive.horizontalPadding,
            bottom = 88.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ۱. کارت هدر ویژه امتحانات نهایی و ترمیم معدل درس
        item(key = "sub_nahaee_header_$subjectId") {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accentColor.copy(alpha = 0.15f),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = "🏛️ تاثیر ۶۰٪ قطعی سوابق تحصیلی",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (baremItem != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = "ضریب: ${baremItem.coefficient}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "پرونده کامل امتحان نهایی $subjectTitle (دفترچه ۲۰ نمره‌ای + بسته شب امتحان + سوالات تشریحی)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "شامل برگه کامل ۲۰ نمره‌ای از سوال ۱ تا آخر، کلید ریز ۰.۲۵ نمره‌ای مصححین آموزش و پرورش، بارم‌بندی رسمی و نکات ۲۰ قطعی شب امتحان.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ۲. بسته جمع‌بندی ۲۰ قطعی شب امتحان این درس
        items(nightSummaries, key = { "sub_night_${it.subjectId}" }) { pack ->
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "⚡ ${pack.subjectTitle}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = accentColor
                    )
                    pack.guaranteedQuestionTypes.forEach { bullet ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            BiDiText(
                                text = bullet,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accentColor.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BiDiText(
                            text = "🏆 فرمول طلایی مصحح برگه نهایی: ${pack.goldenFormulaOrKeywords}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accentColor,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        // ۳. دفترچه کامل ۲۰ نمره‌ای از سوال ۱ تا آخر برای این درس
        items(fullBooklets, key = { "sub_booklet_${it.id}" }) { booklet ->
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📄 ${booklet.subjectTitle}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black,
                            color = accentColor,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accentColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "۲۰ نمره کامل",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = accentColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    booklet.sheetRows.forEach { rowItem ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "سوال ${BidiFormatter.toPersianDigits(rowItem.rowNumber.toString())}: ${rowItem.sectionTitle}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Black,
                                        color = accentColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = rowItem.scoreBaram,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = accentColor,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                BiDiText(
                                    text = rowItem.questionPrompt,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                                Text(
                                    text = "✅ کلید رسمی تصحیح مصحح:",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                BiDiText(
                                    text = rowItem.officialAnswerKey,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // ۴. سوالات تشریحی پرتکرار خرداد، شهریور و دی این درس
        items(descriptiveQuestions, key = { "sub_desc_q_${it.id}" }) { q ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = accentColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${q.sessionYear} • بارم: ${q.scorePoints}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    BiDiText(
                        text = q.questionText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        color = accentColor.copy(alpha = 0.07f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "🔑 کلید تصحیح رسمی برگه نهایی:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Black,
                                color = accentColor
                            )
                            BiDiText(
                                text = q.officialCorrectionKey,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (q.commonStudentTraps.isNotBlank()) {
                                Text(
                                    text = "⚠️ دام مصححین: ${BidiFormatter.formatMixedPersianText(q.commonStudentTraps)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFDC2626)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

