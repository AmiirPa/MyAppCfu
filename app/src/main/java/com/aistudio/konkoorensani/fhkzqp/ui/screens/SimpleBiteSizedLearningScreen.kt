package com.aistudio.konkoorensani.fhkzqp.ui.screens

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
import com.aistudio.konkoorensani.fhkzqp.ui.components.jellyBounce
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.SubjectCatalog
import com.aistudio.konkoorensani.fhkzqp.ui.components.BidiFormatter

data class SimpleBiteSizeUnit(
    val id: String,
    val subjectId: String,
    val subjectName: String,
    val dayNumber: Int,
    val title: String,
    val summaryText: String,
    val bulletPoints: List<String>,
    val everydayExample: String,
    val konkoorTip: String
)

@Composable
fun SimpleBiteSizedLearningScreen(
    onOpenLessonDetail: (String) -> Unit = {}
) {
    var selectedSubjectId by remember { mutableStateOf("all") }

    val allUnits = remember {
        listOf(
            SimpleBiteSizeUnit(
                id = "bite_math_1",
                subjectId = "math",
                subjectName = "ریاضی و آمار",
                dayNumber = 1,
                title = "شناخت خانه‌ها و ارزش مکانی (یکان، دهگان، صدگان)",
                summaryText = "در این درس یاد می‌گیریم که اعداد چطور از راست به چپ ارزش پیدا می‌کنند.",
                bulletPoints = listOf(
                    "رقم سمت راست (اولین رقم) = یکان (یعنی ۷ تا تک‌تکی).",
                    "رقم وسط = دهگان (یعنی دسته‌های ۱۰ تایی).",
                    "رقم سمت چپ = صدگان (یعنی دسته‌های ۱۰۰ تایی).",
                    "برای جمع و تفریق همیشه از ستون یکان (سمت راست) شروع می‌کنیم."
                ),
                everydayExample = "مثال خرید: وقتی می‌گویید ۳۴۷ تومان، یعنی ۳ تا اسکناس صدتایی، ۴ تا سکه ۱۰ تومانی و ۷ تا سکه ۱ تومانی دارید.",
                konkoorTip = "در کنکور انسانی، ۹۰ درصد خطاهای محاسباتی به خاطر جابه‌جا شدن ستون یکان و دهگان رخ می‌دهد."
            ),
            SimpleBiteSizeUnit(
                id = "bite_math_2",
                subjectId = "math",
                subjectName = "ریاضی و آمار",
                dayNumber = 2,
                title = "قاعده علامت‌ها در جمع و ضرب (پول و بدهی)",
                summaryText = "چگونه با اعداد منفی و مثبت بدون گیج شدن کار کنیم.",
                bulletPoints = listOf(
                    "علامت مثبت (+) = پول موجود در جیب.",
                    "علامت منفی (−) = بدهی به دیگران.",
                    "دو علامت یکسان در ضرب و تقسیم همیشه مثبت (+) می‌شود.",
                    "دو علامت متفاوت در ضرب همیشه منفی (−) می‌شود."
                ),
                everydayExample = "اگر ۵ تومان بدهکار باشید (-۵) و ۸ تومان پول بگیرید (+۸)، در نهایت ۳ تومان پس‌انداز دارید (+۳).",
                konkoorTip = "علامت منفی پشت پرانتز تمام علامت‌های داخل پرانتز را برعکس می‌کند."
            ),
            SimpleBiteSizeUnit(
                id = "bite_arabic_1",
                subjectId = "arabic",
                subjectName = "عربی تخصصی",
                dayNumber = 1,
                title = "سه کلمه‌ی اصلی در عربی (اسم، فعل، حرف)",
                summaryText = "هر جمله‌ای در عربی فقط از این سه دسته کلمه تشکیل شده است.",
                bulletPoints = listOf(
                    "اسم: نام انسان، حیوان، شهر یا شیء (نشانه‌اش داشتن تنوین ً ٍ ٌ یا الـ در اول است).",
                    "فعل: انجام یک کار در زمان مشخص (گذشته، حال یا آینده).",
                    "حرف: کلمات کوتاهی که معنای مستقل ندارند مثل مِن (از) یا إلی (به سوی)."
                ),
                everydayExample = "در جمله «ذهب الطالب إلی المدرسة»، «ذهب» فعل است، «الطالب» اسم (فاعل) است و «إلی» حرف است.",
                konkoorTip = "در تست‌های ترجمه، اول نوع فعل (مضارع یا ماضی) را تطبیق دهید."
            ),
            SimpleBiteSizeUnit(
                id = "bite_arabic_2",
                subjectId = "arabic",
                subjectName = "عربی تخصصی",
                dayNumber = 2,
                title = "فاعل و مفعول (چه کسی کار را کرد؟ روی چه چیزی انجام شد؟)",
                summaryText = "پیدا کردن نقش کلمات در جمله عربی با علامت‌های آخر کلمه.",
                bulletPoints = listOf(
                    "فاعل (انجام‌دهنده کار) همیشه علامت ضمه (ُ یا ٌ) در آخر دارد.",
                    "مفعول (چیزی که کار رویش انجام شده) همیشه علامت فتحه (َ یا ً) در آخر دارد.",
                    "ترتیب معمول در عربی: اول فعل، بعد فاعل و بعد مفعول."
                ),
                everydayExample = "کَتَبَ (فیل) + المُعَلِّمُ (فاعل با ُ) + الدَّرسَ (مفعول با َ).",
                konkoorTip = "طراحان کنکور روی جابه‌جا کردن فاعل و مفعول در ترجمه تست تمرکز ویژه‌ای دارند."
            ),
            SimpleBiteSizeUnit(
                id = "bite_logic_1",
                subjectId = "philosophy",
                subjectName = "فلسفه و منطق",
                dayNumber = 1,
                title = "فرق مفهوم و مصداق (تصویر ذهن vs دنیای بیرون)",
                summaryText = "پایه‌ای‌ترین مفهوم منطق برای درک استدلال‌ها.",
                bulletPoints = listOf(
                    "مفهوم: معنا و تصویری که از یک کلمه در ذهن شما شکل می‌گیرد (مثل تعریف درخت).",
                    "مصداق: نمونه‌های واقعی و خارجی آن در دنیای بیرون (مثل درخت چنار حیاط خانه).",
                    "هر چه مفهوم کلی‌تر باشد، مصادیق بیشتری دارد."
                ),
                everydayExample = "کلمه «مرد» یک مفهوم است، اما فرد فرد انسان‌های مرد روی زمین «مصداق» آن هستند.",
                konkoorTip = "در تست‌های منطق دقت کنید که طراح مفهوم را پرسیده یا مصداق را."
            ),
            SimpleBiteSizeUnit(
                id = "bite_logic_2",
                subjectId = "philosophy",
                subjectName = "فلسفه و منطق",
                dayNumber = 2,
                title = "قضیه چیست؟ (جمله خبری راست یا دروغ)",
                summaryText = "در منطق فقط با جملاتی کار داریم که خبری می‌دهند.",
                bulletPoints = listOf(
                    "جملات سؤالی («کجا رفتی؟») و دستوری («برو!») قضیه نیستند.",
                    "فقط جمله‌ای قضیه است که بتوانیم بگوییم «راست است» یا «دروغ است».",
                    "ساختار ساده قضیه: موضوع (علی) + محمول (دانش‌آموز است)."
                ),
                everydayExample = "«هوا بارانی است» یک قضیه است؛ چون می‌توانیم نگاه کنیم و بگوییم راست است یا دروغ.",
                konkoorTip = "جملات انشایی و دعایی هیچ‌وقت در استدلال‌های منطقی بررسی نمی‌شوند."
            ),
            SimpleBiteSizeUnit(
                id = "bite_fonoon_1",
                subjectId = "fonoon",
                subjectName = "علوم و فنون و عروض",
                dayNumber = 1,
                title = "بخش کردن با دست زدن و تشخیص هجای کوتاه و بلند",
                summaryText = "عروض یعنی گوش دادن به صدای واژه‌ها هنگام خروج از دهان.",
                bulletPoints = listOf(
                    "به نوشته کلمه نگاه نکن، فقط به تلفظ گوش کن.",
                    "بخش کوتاه (U): یک صامت با یک کسره/ضمه/فتحه (مثل «بِـ»).",
                    "بخش بلند (—): یک صامت با «ا / و / ی» یا دو حرفی (مثل «با» یا «بَر»).",
                    "علامت هجای کشیده: یک خط و یک لبخند (— U)."
                ),
                everydayExample = "کلمه «باران» = با (—) + ران (— U). یعنی دو بخش است.",
                konkoorTip = "حروفی که نوشته می‌شوند ولی خوانده نمی‌شوند (مثل «و» در خُویش) در عروض شمرده نمی‌شوند."
            ),
            SimpleBiteSizeUnit(
                id = "bite_fonoon_2",
                subjectId = "fonoon",
                subjectName = "علوم و فنون و عروض",
                dayNumber = 2,
                title = "تشبیه چیست؟ (شبیه‌کردن دو چیز به هم)",
                summaryText = "پایه‌ای‌ترین آرایه ادبی که در تمام پایه‌ها سوال قطعی دارد.",
                bulletPoints = listOf(
                    "مشبه: چیزی که می‌خواهیم تعریفش کنیم (مثلاً: علی).",
                    "مشبه‌به: چیزی که مشبه را به آن تشبیه می‌کنیم (مثلاً: شیر).",
                    "وجه شبه: ویژگی مشترک آن‌ها (شجاعت).",
                    "ادات تشبیه: کلماتی مثل «مانند»، «مثل»، «همچو»."
                ),
                everydayExample = "«علی مثل شیر شجاع است» ➔ علی (مشبه)، شیر (مشبه‌به)، شجاع (وجه شبه)، مثل (ادات).",
                konkoorTip = "مهم‌ترین رکن‌های تشبیه که حذف نمی‌شوند «مشبه» و «مشبه‌به» هستند."
            ),
            SimpleBiteSizeUnit(
                id = "bite_econ_1",
                subjectId = "economics",
                subjectName = "اقتصاد",
                dayNumber = 1,
                title = "سود و زیان به زبان دخل و خرج مغازه",
                summaryText = "چگونه بفهمیم یک کسب‌وکار سود کرده یا ضرر؟",
                bulletPoints = listOf(
                    "درآمد: تمام پولی که از فروش به صندوق مغازه می‌ریزد.",
                    "هزینه: تمام خرج‌هایی که برای اجاره، جنس و کارگر پرداخت کرده‌ایم.",
                    "سود = درآمد منهای هزینه.",
                    "اگر دخل بیشتر از خرج باشد = سود؛ اگر خرج بیشتر باشد = زیان."
                ),
                everydayExample = "اگر ۱۰۰ هزار تومان کالا بفروشی و ۷۰ هزار تومان خرج کرده باشی، سود خالص تو ۳۰ هزار تومان است.",
                konkoorTip = "در مسائل کنکور، حواستان به هزینه‌های پنهان مثل استهلاک دستگاه‌ها باشد."
            ),
            SimpleBiteSizeUnit(
                id = "bite_econ_2",
                subjectId = "economics",
                subjectName = "اقتصاد",
                dayNumber = 2,
                title = "قانون عرضه و تقاضا در بازار",
                summaryText = "چرا قیمت یک جنس در بازار گران یا ارزان می‌شود؟",
                bulletPoints = listOf(
                    "تقاضا: خریدار می‌خواهد با قیمت کمتر جنس بیشتری بخرد.",
                    "عرضه: فروشنده با قیمت بالاتر انگیزه دارد جنس بیشتری بفروشد.",
                    "قیمت تعادلی: جایی که خریدار و فروشنده با هم به توافق می‌رسند.",
                    "اگر جنس در بازار کم شود، قیمت بالا می‌رود؛ اگر جنس زیاد شود، ارزان می‌شود."
                ),
                everydayExample = "در فصل برداشت هندوانه، چون هندوانه زیاد است (عرضه بالا)، قیمت ارزان می‌شود.",
                konkoorTip = "در نمودارهای عرضه و تقاضا، تقاضا نزولی و عرضه صعودی است."
            ),
            SimpleBiteSizeUnit(
                id = "bite_psych_1",
                subjectId = "psychology",
                subjectName = "روان‌شناسی",
                dayNumber = 1,
                title = "فرق احساس و ادراک (دیدن با چشم vs فهمیدن با مغز)",
                summaryText = "مرحله اول شناخت انسان از محیط اطراف.",
                bulletPoints = listOf(
                    "احساس: اندام‌های حسی (چشم، گوش) داده‌های خام را از بیرون می‌گیرند.",
                    "ادراک: مغز این داده‌ها را تفسیر می‌کند و به آن‌ها معنی می‌دهد.",
                    "خطای ادراکی: وقتی مغز داده‌ها را اشتباه تفسیر می‌کند (مثل سراب در بیابان)."
                ),
                everydayExample = "صدای زنگ در گوش شما یک «احساس» است؛ اما فهمیدن اینکه «این صدای زنگ ساعت است» «ادراک» است.",
                konkoorTip = "احساس مرحله دریافت فیزیکی و ادراک مرحله معناسازی ذهنی است."
            ),
            SimpleBiteSizeUnit(
                id = "bite_soc_1",
                subjectId = "sociology",
                subjectName = "جامعه‌شناسی",
                dayNumber = 1,
                title = "کنش اجتماعی چیست؟",
                summaryText = "سنگ بنای تمام مفاهیم کتاب‌های جامعه‌شناسی انسانی.",
                bulletPoints = listOf(
                    "کنش: کاری که انسان با اراده، آگاهی و هدف انجام می‌دهد.",
                    "کنش اجتماعی: کاری که با توجه به دیگران و حضور آن‌ها در جامعه انجام می‌شود.",
                    "تکان دادن دست برای احوالپرسی یا رعایت چراغ قرمز یک کنش اجتماعی است."
                ),
                everydayExample = "اگر در خانه به تنهایی سرفه کنی کنش فردی است، اما اگر در اتوبوس جلوی دهانت را بگیری کنش اجتماعی است.",
                konkoorTip = "طراحان کنکور رفتارهای غریزی ناخودآگاه (مثل پلک زدن) را جزو کنش حساب نمی‌کنند."
            ),
            SimpleBiteSizeUnit(
                id = "bite_hist_1",
                subjectId = "history",
                subjectName = "تاریخ",
                dayNumber = 1,
                title = "درک خط زمان و ترتیب دوره‌های تاریخی ایران",
                summaryText = "چگونه رویدادهای تاریخی را بدون حفظ کردن تاریخ سال‌ها در ذهن بچینیم.",
                bulletPoints = listOf(
                    "دوران باستان: مادها ➔ هخامنشیان ➔ اشکانیان ➔ ساسانیان.",
                    "دوران اسلامی: ورود اسلام ➔ حکومت‌های ایرانی (طاهریان، سامانیان) ➔ صفویه.",
                    "دوران معاصر: قاجار (مشروطه) ➔ پهلوی (نفت) ➔ انقلاب اسلامی."
                ),
                everydayExample = "تاریخ مثل آلبوم عکس خانوادگی است؛ اول عکس پدربزرگ‌ها، بعد پدر و بعد خودمان.",
                konkoorTip = "ترتیب زمانی پادشاهان و سلسله‌ها در تست‌ها بیشتر از حفظ کردن سال‌ها کاربرد دارد."
            ),
            SimpleBiteSizeUnit(
                id = "bite_geo_1",
                subjectId = "geography",
                subjectName = "جغرافیا",
                dayNumber = 1,
                title = "جهت‌های جغرافیایی و نقشه‌خوانی ساده",
                summaryText = "مفاهیم اولیه برای فهم موقعیت جغرافیایی ایران و جهان.",
                bulletPoints = listOf(
                    "همیشه بالای نقشه = شمال، پایین نقشه = جنوب است.",
                    "سمت راست نقشه = شرق (خاور)، سمت چپ نقشه = غرب (باختر).",
                    "هر چه ارتفاع از سطح دریا بیشتر شود (کوهستان)، هوا سردتر می‌شود."
                ),
                everydayExample = "دریای خزر در شمال ایران و خلیج فارس در جنوب ایران قرار دارد.",
                konkoorTip = "در مقیاس نقشه، مخرج کسر هر چه بزرگتر باشد، نقشه جزئیات کمتری را نشان می‌دهد."
            ),
            SimpleBiteSizeUnit(
                id = "bite_dini_1",
                subjectId = "dini",
                subjectName = "دین و زندگی",
                dayNumber = 1,
                title = "توحید در خالقیت و توحید در ربوبیت به زبان ساده",
                summaryText = "مهم‌ترین و پرتکرارترین تست توحید در کنکور انسانی.",
                bulletPoints = listOf(
                    "توحید در خالقیت: یعنی فقط خدا همه چیز را خلق کرده است (آفریننده یکی است).",
                    "توحید در ربوبیت: یعنی فقط خدا جهان را اداره، تدبیر و پرورش می‌دهد (پروردگار یکی است).",
                    "کلیدواژه ربوبیت: پرورش، اداره کردن، روزی دادن و هدایت موجودات."
                ),
                everydayExample = "یک مهندس که ساعت را می‌سازد (خالقیت) و باتری و کارکردش را تنظیم می‌کند (ربوبیت).",
                konkoorTip = "در آیات کنکور، اگر سخن از بارش باران و روییدن گیاه است، ربوبیت است."
            ),
            SimpleBiteSizeUnit(
                id = "bite_farhangian_1",
                subjectId = "farhangian",
                subjectName = "منابع فرهنگیان",
                dayNumber = 1,
                title = "مهارت معلمی استاد قرائتی (روش تشویق و کلاس‌داری)",
                summaryText = "نکات کلیدی دفترچه اختصاصی دانشگاه فرهنگیان.",
                bulletPoints = listOf(
                    "اصل تشویق: تشویق باید متناسب با کار خوب دانش‌آموز باشد و تبعیض ایجاد نکند.",
                    "زبان معلم: باید ساده، ملموس، به دور از تکبر و همراه با مثال‌های روزمره باشد.",
                    "هدف معلمی: هدایت و رشد اخلاقی دانش‌آموزان در کنار آموزش درس."
                ),
                everydayExample = "پیامبر (ص) با کودکان با احترام سخن می‌گفت و به زبان ساده به آن‌ها آموزش می‌داد.",
                konkoorTip = "در آزمون فرهنگیان، سوالات سناریویی کلاس‌داری مستقیماً بر مبنای کتاب استاد قرائتی طرح می‌شود."
            )
        )
    }

    val filteredUnits = remember(selectedSubjectId, allUnits) {
        if (selectedSubjectId == "all") allUnits else allUnits.filter { it.subjectId == selectedSubjectId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .jellyBounce()
            .testTag("simple_learning_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Banner
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "یادگیری مفاهیم در تکه‌های کوچک (روزانه)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "توضیحات بسیار ساده، گلوله‌ای و خودمانی بدون اصطلاحات گیج‌کننده",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Subject Selector Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val subjects = listOf("all" to "همه درس‌ها") + SubjectCatalog.subjects.map { it.id to it.shortTitle }
            subjects.forEach { (sId, sTitle) ->
                val isSelected = selectedSubjectId == sId
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedSubjectId = sId }
                ) {
                    Text(
                        text = BidiFormatter.applyPreferredDigits(sTitle),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Bite-sized Lessons List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredUnits, key = { it.id }) { unit ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenLessonDetail(unit.id) }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Badge & Day
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = BidiFormatter.applyPreferredDigits("روز ${unit.dayNumber} • ${unit.subjectName}"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Title
                        Text(
                            text = BidiFormatter.applyPreferredDigits(unit.title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Summary
                        Text(
                            text = BidiFormatter.applyPreferredDigits(unit.summaryText),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Bulleted list format (very simple bite-sized chunks)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "نکات کلیدی ساده:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            unit.bulletPoints.forEach { point ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "•",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = BidiFormatter.applyPreferredDigits(point),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Everyday Example & Konkoor tip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = BidiFormatter.applyPreferredDigits(unit.everydayExample),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
