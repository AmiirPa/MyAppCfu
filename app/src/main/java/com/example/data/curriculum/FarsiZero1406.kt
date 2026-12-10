package com.example.data.curriculum

import com.example.data.figures.LessonFigure
import com.example.data.figures.LessonFigureSet

// تولید خودکار از tools/persian_ketab1406/zero.py — دستی ویرایش نکنید.
// پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱) — آموزش پایه؛ هم‌خوان با اصطلاح‌های فارسی ۱ تا ۳ و علوم و فنون ادبی ۱ تا ۳
// منبع رسمی: تألیف ما؛ اصطلاح‌ها مطابق کتاب‌های chap.sch.ir (فارسی ۱ و فنون ۱ چاپ ۱۴۰۳)

object FarsiZero1406 {
    val lessons: List<ZeroLesson> by lazy { listOf(l01(), l02(), l03(), l04(), l05(), l06(), l07(), l08(), l09(), l10(), l11(), l12(), l13(), l14(), l15(), l16(), l17(), l18(), l19(), l20(), l21(), l22(), l23()) }

    private fun l01() = ZeroLesson(
        id = "far0-01",
        subjectId = "farsi",
        orderIndex = 1,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۱",
        title = "پایه از صفر ۱: صدا، حرف، هجا و واژه — کوچک‌ترین تکه‌های زبان",
        subtitle = "از صفر مطلق: زبان از چه ساخته شده؟ صدا (واج)، حرف، هجا، واژه و جمله؛ با مثال‌های روزمره.",
        estimatedMinutes = 20,
        whyStudentsStruggle = "همهٔ اصطلاح‌های بعدی (واج‌آرایی، هجا، تقطیع، واژه، جمله) روی همین چند کلمهٔ ساده سوار است. اگر این‌ها روشن نباشد، بقیه حفظ کردنِ بی‌معنی می‌شود.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "زبان مثل لگو است",
                    simpleExplanation = "• وقتی حرف می‌زنیم، از تکه‌های کوچک، تکه‌های بزرگ‌تر می‌سازیم؛ مثل لگو.\n• کوچک‌ترین تکه «صدا» است. در کتاب‌های درسی به هر صدای زبان «واج» می‌گویند. مثال: واژهٔ «سَر» سه صدا دارد: س + َ (فتحه) + ر.\n• «حرف» شکلی است که صدا را با آن می‌نویسیم. «س» یک حرف است. صداهای «َ ِ ُ» (فتحه، کسره، ضمه) معمولاً نوشته نمی‌شوند، ولی صدا هستند.\n• پس: واج = صدا (چیزی که می‌شنوی)؛ حرف = نشانهٔ نوشتن (چیزی که می‌بینی).",
                    visualDiagramText = "تکه | مثال\nواج (صدا) | س، َ، ر در «سَر»\nهجا (بخش) | «کِ» + «تاب» در «کتاب»\nواژه | کتاب\nجمله | کتاب را خواندم.",
                    memoryTrick = "صدا ← هجا ← واژه ← جمله."
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "صامت و مصوت",
                    simpleExplanation = "• صداها دو دسته‌اند:\n۱. «مصوت» (صدادار): صداهایی که خودشان راحت کشیده می‌شوند: کوتاه‌ها: َ  ِ  ُ  (فتحه، کسره، ضمه)؛ بلندها: ا، ی (مثل «سیب»)، و (مثل «دور»).\n۲. «صامت» (بی‌صدا): بقیهٔ صداها مثل ب، پ، ت، س، ر، م… که بدون مصوت تلفظ نمی‌شوند.\n• مثال: «باد» = ب (صامت) + ا (مصوت بلند) + د (صامت).\n• نکته: «و» و «ی» گاهی صامت‌اند (مثل «وَرزش»، «یار») و گاهی مصوت (مثل «دور»، «سیر»).",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "هجا: یک ضربهٔ صدا",
                    simpleExplanation = "• «هجا» یعنی تکه‌ای از واژه که با یک بار باز شدن دهان گفته می‌شود. هر هجا دقیقاً یک مصوت دارد.\n• روش ساده: کلمه را آرام بگو و برای هر تکه یک بار دست بزن. «کِ/تاب» = دو هجا؛ «مَد/رِ/سه» = سه هجا؛ «دَست» = یک هجا.\n• هجا در فارسی همیشه با صامت شروع می‌شود. حتی «اَبر» با صدای همزه (ء) شروع می‌شود که صامت است؛ «اَبر» یک هجاست.\n• این همان چیزی است که بعداً در «وزن شعر» (عروض) لازم داری.",
                    visualDiagramText = "",
                    memoryTrick = "هر هجا = یک مصوت = یک دست زدن."
                ),
                ZeroStep(
                    stepNumber = 4,
                    title = "واژه و جمله",
                    simpleExplanation = "• «واژه» (کلمه) تکه‌ای است که معنی مستقل دارد: «آب»، «رفت»، «زیبا».\n• «جمله» چند واژه کنار هم است که یک پیام کامل می‌دهد: «آب سرد است.»\n• پس: «آب سرد» هنوز جمله نیست (پیامش ناقص است)، «آب سرد است» جمله است.",
                    visualDiagramText = "",
                    memoryTrick = ""
                )
        ),
        goldenFormulas = listOf(
            "واج = صدا؛ حرف = شکل نوشتن",
            "هجا = تکه‌ای با یک مصوت",
            "جمله = پیام کامل"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "واژهٔ «دَر» چند واج دارد؟",
                    stepByStepSolution = "سه واج: د + َ + ر. (فتحه هم یک صداست، هرچند نوشته نمی‌شود.)",
                    commonTrapAlert = "نشمردن فتحه/کسره/ضمه اشتباه رایج است."
                ),
                WorkedExample(
                    question = "واژهٔ «باران» را هجا کن.",
                    stepByStepSolution = "با/ران ← دو هجا.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "واژهٔ «مدرسه» چند هجا دارد؟",
                    stepByStepSolution = "مَد/رِ/سه ← سه هجا.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «سیب»، «ی» صامت است یا مصوت؟",
                    stepByStepSolution = "مصوت بلند (صدای «ای»).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «یار»، «ی» صامت است یا مصوت؟",
                    stepByStepSolution = "صامت (اول هجا آمده و مصوت بعدش «ا» است).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«پرندهٔ کوچک» جمله است؟",
                    stepByStepSolution = "نه؛ پیام کامل نیست. «پرنده کوچک است» جمله است.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "واژهٔ «دانش‌آموز» چند هجا دارد؟",
                    stepByStepSolution = "دا/نش/آ/موز ← چهار هجا.",
                    commonTrapAlert = "«نش» یک هجاست چون فقط یک مصوت (کسره) دارد."
                ),
                WorkedExample(
                    question = "کدام کوچک‌تر است: واج یا هجا؟",
                    stepByStepSolution = "واج (صدا). هر هجا از چند واج ساخته می‌شود.",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "واژهٔ «کتاب» چند هجا دارد؟",
            options = listOf(
                "دو",
                "یک",
                "سه",
                "چهار"
            ),
            correctIndex = 0,
            explanation = "کِ/تاب: دو هجا. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 1,
        chapterTitle = "بخش ۱: واژه‌ها",
        sectionNumber = 1,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "فتحه، کسره و ضمه نوشته نمی‌شوند ولی صدا (واج) هستند",
            "«و» و «ی» گاهی صامت و گاهی مصوت‌اند"
        ),
        glossary = listOf(
                GlossaryItem("واج", "کوچک‌ترین صدای زبان"),
                GlossaryItem("صامت", "صدای بی‌صدا مثل ب، س"),
                GlossaryItem("مصوت", "صدای صدادار: َ ِ ُ ا ی و"),
                GlossaryItem("هجا", "تکه‌ای از واژه با یک مصوت")
        )
    )

    private fun l02() = ZeroLesson(
        id = "far0-02",
        subjectId = "farsi",
        orderIndex = 2,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۱",
        title = "پایه از صفر ۲: اسم چیست؟ — نامِ هر چیز",
        subtitle = "اسم = نام آدم، چیز، جا یا مفهوم؛ اسم عام و خاص، مفرد و جمع، نشانه‌های جمع (ها، ان، ات…) و «ی» نکره.",
        estimatedMinutes = 20,
        whyStudentsStruggle = "نقش‌های جمله (نهاد، مفعول، متمم، مسند) بیشترشان اسم‌اند. اگر اسم را نشناسی، هیچ نقشی را پیدا نمی‌کنی.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "تعریف از صفر",
                    simpleExplanation = "• «اسم» واژه‌ای است که نام چیزی است: آدم (مادر، علی)، حیوان (گربه)، چیز (میز)، جا (تهران، مدرسه) یا چیزی که دیده نمی‌شود (مهربانی، ترس، فکر).\n• آزمون ساده: اگر بتوانی پیش از آن «این» یا «یک» بگذاری و معنی بدهد، احتمالاً اسم است: «این کتاب»، «یک فکر».",
                    visualDiagramText = "نوع | مثال\nآدم | مادر، علی، معلم\nچیز | قلم، میز\nجا | تهران، کلاس\nمفهوم | مهربانی، آزادی",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "عام و خاص",
                    simpleExplanation = "• اسم «عام»: نامی که برای همهٔ هم‌نوع‌ها به کار می‌رود: شهر، کوه، شاعر.\n• اسم «خاص»: نام فقط یک فرد یا یک چیز: تهران، دماوند، حافظ.\n• اسم خاص معمولاً جمع بسته نمی‌شود (نمی‌گوییم «دماوندها»).",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "مفرد و جمع",
                    simpleExplanation = "• «مفرد» یعنی یکی: کتاب. «جمع» یعنی بیش از یکی: کتاب‌ها.\n• نشانه‌های جمع در فارسی: «ها» (درخت‌ها)، «ان» (درختان، مردان)، «ات» (در واژه‌های عربی: اطلاعات)، «ین» (معلمین) و جمع‌های عربی بی‌نشانه مثل «کتب» (کتاب‌ها)، «علما» (عالمان) که به آن‌ها «جمع مکسّر» می‌گویند.\n• دقت: «ان» همیشه نشانهٔ جمع نیست: «بهاران» (هنگام بهار)، «خندان» (در حال خندیدن)، «گیلان» (جای گیل‌ها) — این را در فارسی ۳ درس ۱۷ هم می‌بینی.",
                    visualDiagramText = "",
                    memoryTrick = "ها، ان، ات، ین + جمع مکسر عربی."
                ),
                ZeroStep(
                    stepNumber = 4,
                    title = "یک ← «ی» نکره؛ شناخته‌شده ← معرفه",
                    simpleExplanation = "• وقتی چیزی را شنونده نمی‌شناسد، آخرش «ی» می‌آوریم یا پیشش «یک»: «مردی آمد»، «یک مرد آمد». به این اسم «نکره» (ناشناس) می‌گویند.\n• وقتی هر دو می‌دانیم کدام است: «مرد آمد» (همان مرد) ← «معرفه» (شناخته).",
                    visualDiagramText = "",
                    memoryTrick = "نکره = ناشناس (یکی/ـی)؛ معرفه = شناخته."
                )
        ),
        goldenFormulas = listOf(
            "اسم = نام",
            "عام ↔ خاص",
            "مفرد ↔ جمع",
            "نکره (ـی) ↔ معرفه"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "در جملهٔ «مادر نان خرید» اسم‌ها را بنویس.",
                    stepByStepSolution = "مادر، نان.",
                    commonTrapAlert = "«خرید» اسم نیست؛ کار است (فعل)."
                ),
                WorkedExample(
                    question = "«مهربانی» اسم است؟",
                    stepByStepSolution = "بله؛ اسمِ یک مفهوم است (می‌شود گفت «این مهربانی»).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«حافظ» عام است یا خاص؟",
                    stepByStepSolution = "خاص (نام یک شاعر معین).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«شاعر» عام است یا خاص؟",
                    stepByStepSolution = "عام (همهٔ شاعران).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "جمع «درخت» را با دو نشانه بنویس.",
                    stepByStepSolution = "درخت‌ها، درختان.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«کتب» جمع چیست و چه نوع جمعی است؟",
                    stepByStepSolution = "جمع «کتاب»؛ جمع مکسر عربی.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «سحرگاهان» نشانهٔ «ان» جمع است؟",
                    stepByStepSolution = "نه؛ «ان» نشانهٔ زمان است (هنگام سحر).",
                    commonTrapAlert = "هر «ان» جمع نیست."
                ),
                WorkedExample(
                    question = "در «دیروز کتابی خریدم» کدام اسم نکره است؟",
                    stepByStepSolution = "کتابی (ـی نکره: یک کتاب ناشناس).",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کدام واژه اسم خاص است؟",
            options = listOf(
                "کوه",
                "شهر",
                "دریا",
                "دماوند"
            ),
            correctIndex = 3,
            explanation = "دماوند نام یک کوه معین است. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 1,
        chapterTitle = "بخش ۱: واژه‌ها",
        sectionNumber = 2,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "هر «ان» نشانهٔ جمع نیست (بهاران، خندان)",
            "«ی» آخر کلمه گاهی نکره است، گاهی چیز دیگر (مثلاً صفت‌ساز: ایرانی)"
        ),
        glossary = listOf(
                GlossaryItem("اسم", "نام آدم، چیز، جا یا مفهوم"),
                GlossaryItem("اسم خاص", "نام یک چیز معین"),
                GlossaryItem("نکره", "ناشناس؛ با «ی» یا «یک»"),
                GlossaryItem("جمع مکسر", "جمع عربی بی‌نشانه: کتب، علما")
        )
    )

    private fun l03() = ZeroLesson(
        id = "far0-03",
        subjectId = "farsi",
        orderIndex = 3,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۱",
        title = "پایه از صفر ۳: فعل چیست؟ — کار و حالت، بن، شناسه و شش شخص",
        subtitle = "فعل = کلمه‌ای که کار یا حالت را با زمان و کننده نشان می‌دهد؛ بن ماضی و مضارع، شناسه، شخص و شمار، مثبت و منفی.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "فعل ستون جمله است. نقش‌ها (مفعول، مسند، متمم) را با نگاه به فعل پیدا می‌کنیم. پس اول باید فعل را از بقیهٔ واژه‌ها جدا کنی.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "تعریف از صفر",
                    simpleExplanation = "• «فعل» واژه‌ای است که می‌گوید «چه کاری شد» یا «چه حالتی هست» و هم‌زمان نشان می‌دهد کِی (زمان) و چه کسی (شخص).\n• مثال: «رفتم» ← کار: رفتن؛ زمان: گذشته؛ کننده: من.\n• آزمون ساده: اگر بتوانی آن را با «من، تو، او…» صرف کنی (رفتم، رفتی، رفت…) فعل است. «رفتن» خودش فعل نیست؛ اسمِ کار است (مصدر).",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "بن و شناسه",
                    simpleExplanation = "• هر فعل دو تکه دارد: «بن» (هستهٔ معنی) + «شناسه» (نشانهٔ شخص).\n• «بن ماضی» (گذشته) = مصدر منهای «ن»: رفتن ← رفت؛ دیدن ← دید.\n• «بن مضارع» (حال) را باید شنید: رفتن ← رو (می‌روم)؛ دیدن ← بین (می‌بینم)؛ گفتن ← گو.\n• «شناسه‌ها»: ـَم (من)، ـی (تو)، ـَد یا هیچ (او)، ـیم (ما)، ـید (شما)، ـَند (آنها).",
                    visualDiagramText = "شخص | گذشته | حال\nمن (اول‌شخص مفرد) | رفتم | می‌روم\nتو (دوم‌شخص مفرد) | رفتی | می‌روی\nاو (سوم‌شخص مفرد) | رفت | می‌رود\nما (اول‌شخص جمع) | رفتیم | می‌رویم\nشما (دوم‌شخص جمع) | رفتید | می‌روید\nآن‌ها (سوم‌شخص جمع) | رفتند | می‌روند",
                    memoryTrick = "فعل = بن + شناسه."
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "شخص و شمار",
                    simpleExplanation = "• «شخص» یعنی گوینده (اول‌شخص: من/ما)، شنونده (دوم‌شخص: تو/شما) یا کسی که درباره‌اش حرف می‌زنیم (سوم‌شخص: او/آن‌ها).\n• «شمار» یعنی مفرد یا جمع. پس شش حالت داریم که به آن‌ها «شش ساخت» یا «صیغه» می‌گویند.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 4,
                    title = "مثبت و منفی؛ ساده و پیشوندی و مرکب",
                    simpleExplanation = "• منفی با «نـ» (یا «نمی»): رفتم ← نرفتم؛ می‌روم ← نمی‌روم.\n• فعل «ساده»: یک تکه (رفت). «پیشوندی»: پیشوند + فعل (برگشت، درآمد). «مرکب»: اسم/صفت + فعل که روی هم یک معنی دارند (یاد گرفت، زمین خورد).",
                    visualDiagramText = "",
                    memoryTrick = "منفی = نـ؛ مرکب = دو تکه، یک معنی."
                )
        ),
        goldenFormulas = listOf(
            "فعل = بن + شناسه",
            "بن ماضی = مصدر − ن",
            "۶ شخص: من، تو، او، ما، شما، آن‌ها"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "در «سارا نامه نوشت» فعل کدام است؟",
                    stepByStepSolution = "نوشت.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "بن ماضی و مضارع «خواندن» را بنویس.",
                    stepByStepSolution = "بن ماضی: خواند؛ بن مضارع: خوان (می‌خوانم).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«نوشتیم» چه شخصی است؟",
                    stepByStepSolution = "اول‌شخص جمع (ما).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«می‌گویید» شناسه‌اش کدام است؟",
                    stepByStepSolution = "ـید (دوم‌شخص جمع، شما).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«دیدن» فعل است؟",
                    stepByStepSolution = "نه؛ مصدر (اسم کار) است. «دید/دیدم» فعل است.",
                    commonTrapAlert = "مصدرها با «ـتن/ـدن/ـیدن» تمام می‌شوند."
                ),
                WorkedExample(
                    question = "منفی «می‌آید» را بنویس.",
                    stepByStepSolution = "نمی‌آید.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«برگشت» ساده است یا پیشوندی؟",
                    stepByStepSolution = "پیشوندی (بر + گشت).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«یاد گرفت» چه نوع فعلی است؟",
                    stepByStepSolution = "مرکب (یاد + گرفت، با هم یک معنی: آموخت).",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "بن مضارع «دیدن» کدام است؟",
            options = listOf(
                "دید",
                "دی",
                "بین",
                "دیدن"
            ),
            correctIndex = 2,
            explanation = "می‌بینم ← بن مضارع: بین. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 1,
        chapterTitle = "بخش ۱: واژه‌ها",
        sectionNumber = 3,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "مصدر (رفتن) فعل نیست",
            "سوم‌شخص مفرد ماضی شناسهٔ دیدنی ندارد: «رفت»"
        ),
        glossary = listOf(
                GlossaryItem("فعل", "کلمهٔ کار/حالت با زمان و شخص"),
                GlossaryItem("بن", "هستهٔ فعل"),
                GlossaryItem("شناسه", "نشانهٔ شخص در آخر فعل"),
                GlossaryItem("مصدر", "اسمِ کار: رفتن، دیدن")
        )
    )

    private fun l04() = ZeroLesson(
        id = "far0-04",
        subjectId = "farsi",
        orderIndex = 4,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۱",
        title = "پایه از صفر ۴: زمان فعل — گذشته، حال، آینده و ساخت‌هایشان",
        subtitle = "ماضی ساده، استمراری، نقلی، بعید، التزامی و مستمر؛ مضارع اخباری، التزامی و مستمر؛ آینده؛ با جدول و مثال روزمره.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "در امتحان «زمان فعل» و «بازگرداندن به زمان دیگر» زیاد می‌آید؛ و در متن کهن فعل‌ها شکل قدیمی دارند (همی رفت = می‌رفت).",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "سه زمان اصلی",
                    simpleExplanation = "• گذشته (ماضی): کاری که تمام شده: «رفتم».\n• حال (مضارع): الان یا معمولاً: «می‌روم».\n• آینده: بعداً: «خواهم رفت».",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "انواع گذشته",
                    simpleExplanation = "• ماضی ساده: بن ماضی + شناسه ← «رفتم» (یک بار، تمام شد).\n• ماضی استمراری: می + ماضی ساده ← «می‌رفتم» (بارها یا در جریان). در متن کهن: «همی رفت».\n• ماضی نقلی: صفت مفعولی + ام/ای/است… ← «رفته‌ام» (اثرش تا امروز مانده).\n• ماضی بعید: صفت مفعولی + بودم… ← «رفته بودم» (قبل از یک گذشتهٔ دیگر).\n• ماضی التزامی: صفت مفعولی + باشم ← «رفته باشم» (شاید/باید رفته باشم).\n• ماضی مستمر (ملموس): داشتم + ماضی استمراری ← «داشتم می‌رفتم».\n• «صفت مفعولی» یعنی بن ماضی + ه: رفته، دیده.",
                    visualDiagramText = "نام | ساخت | مثال\nماضی ساده | بن ماضی + شناسه | رفتم\nماضی استمراری | می + ماضی ساده | می‌رفتم\nماضی نقلی | رفته + ام | رفته‌ام\nماضی بعید | رفته + بودم | رفته بودم\nماضی التزامی | رفته + باشم | رفته باشم\nماضی مستمر | داشتم + می‌رفتم | داشتم می‌رفتم",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "انواع حال و آینده",
                    simpleExplanation = "• مضارع اخباری: می + بن مضارع + شناسه ← «می‌روم» (خبر می‌دهد).\n• مضارع التزامی: بـ + بن مضارع + شناسه ← «بروم» (آرزو، شاید، باید: «باید بروم»).\n• مضارع مستمر: دارم + مضارع اخباری ← «دارم می‌روم».\n• آینده: خواه + شناسه + بن ماضی ← «خواهم رفت».\n• فعل امر (دستور): بـ + بن مضارع ← «برو!»، «بخوانید!».",
                    visualDiagramText = "",
                    memoryTrick = "می = اخباری/استمراری؛ بـ = التزامی/امر؛ ـه + ام = نقلی."
                ),
                ZeroStep(
                    stepNumber = 4,
                    title = "شکل‌های کهن",
                    simpleExplanation = "• «همی رفت» = می‌رفت؛ «بشد» = رفت؛ «گفتا» = گفت؛ «رفتستی» = رفته‌ای. در متن‌های قدیم (شاهنامه، گلستان) فراوان است.",
                    visualDiagramText = "",
                    memoryTrick = ""
                )
        ),
        goldenFormulas = listOf(
            "نقلی: رفته‌ام",
            "بعید: رفته بودم",
            "التزامی: بروم / رفته باشم",
            "آینده: خواهم رفت"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "زمان «نوشته بودند» چیست؟",
                    stepByStepSolution = "ماضی بعید.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "زمان «می‌خواندیم» چیست؟",
                    stepByStepSolution = "ماضی استمراری.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«دیده‌ای» چه زمانی است؟",
                    stepByStepSolution = "ماضی نقلی (دوم‌شخص مفرد).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«بنویسم» در «باید بنویسم» چه زمانی است؟",
                    stepByStepSolution = "مضارع التزامی.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«خواهیم دید» چه زمانی است؟",
                    stepByStepSolution = "آینده (اول‌شخص جمع).",
                    commonTrapAlert = "«خواه» در آینده معنای خواستن ندارد."
                ),
                WorkedExample(
                    question = "«همی گفت» را به فارسی امروز برگردان.",
                    stepByStepSolution = "می‌گفت (ماضی استمراری).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«دارد می‌بارد» چه زمانی است؟",
                    stepByStepSolution = "مضارع مستمر.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "فعل «رفتم» را به ماضی نقلی ببر.",
                    stepByStepSolution = "رفته‌ام.",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "«رفته باشد» چه زمانی است؟",
            options = listOf(
                "ماضی نقلی",
                "ماضی التزامی",
                "ماضی بعید",
                "مضارع التزامی"
            ),
            correctIndex = 1,
            explanation = "صفت مفعولی + باشد = ماضی التزامی. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 1,
        chapterTitle = "بخش ۱: واژه‌ها",
        sectionNumber = 4,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "«رفته‌ام» (نقلی) را با «رفته بودم» (بعید) قاطی نکن",
            "«همی» در متن کهن = «می»"
        ),
        glossary = listOf(
                GlossaryItem("ماضی", "گذشته"),
                GlossaryItem("مضارع", "حال"),
                GlossaryItem("صفت مفعولی", "بن ماضی + ه: رفته"),
                GlossaryItem("التزامی", "همراه شاید/باید/آرزو")
        )
    )

    private fun l05() = ZeroLesson(
        id = "far0-05",
        subjectId = "farsi",
        orderIndex = 5,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۱",
        title = "پایه از صفر ۵: صفت، قید، ضمیر و حرف — بقیهٔ نوع‌های واژه",
        subtitle = "صفت (چگونه؟)، قید (کی؟ کجا؟ چگونه انجام شد؟)، ضمیر (به‌جای اسم: من، او، ـَش)، حرف اضافه (به، از، با…) و حرف ربط (و، که، اما…).",
        estimatedMinutes = 25,
        whyStudentsStruggle = "بعد از اسم و فعل، این چهار نوع واژه کامل‌کنندهٔ جمله‌اند. «وابسته»، «متمم»، «قید» و «ضمیر پیوسته» در همهٔ کتاب‌ها پرسیده می‌شوند.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "صفت",
                    simpleExplanation = "• «صفت» واژه‌ای است که چگونگیِ یک اسم را می‌گوید: «گل زیبا»، «هوای سرد»، «سه کتاب».\n• آزمون: می‌شود «تر» یا «ترین» گرفت (زیباتر) یا جواب «چه جور؟/چند تا؟» است.\n• «موصوف» = اسمی که صفت توصیفش می‌کند: در «گل زیبا»، گل موصوف، زیبا صفت.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "قید",
                    simpleExplanation = "• «قید» واژه‌ای است که دربارهٔ چگونگی، زمان یا مکانِ کار توضیح می‌دهد و می‌شود آن را از جمله برداشت بی‌آنکه جمله ناقص شود: «دیروز آمد»، «آهسته رفت»، «حتماً می‌آیم».\n• آزمون: اگر حذفش کنی، جمله هنوز درست است.",
                    visualDiagramText = "",
                    memoryTrick = "صفت ← اسم را توضیح می‌دهد؛ قید ← کار را."
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "ضمیر",
                    simpleExplanation = "• «ضمیر» واژه‌ای است که به‌جای اسم می‌نشیند تا تکرار نشود: «علی آمد. او خسته بود.»\n• ضمیر «گسسته» (جدا): من، تو، او، ما، شما، ایشان/آن‌ها.\n• ضمیر «پیوسته» (چسبیده): ـَم، ـَت، ـَش، ـِمان، ـِتان، ـِشان: «کتابم» = کتابِ من.\n• «مرجع ضمیر» = همان اسمی که ضمیر جایش نشسته: در «علی آمد؛ او…»، مرجعِ «او»، علی است.",
                    visualDiagramText = "گسسته | پیوسته\nمن | ـَم (کتابم)\nتو | ـَت (کتابت)\nاو | ـَش (کتابش)\nما | ـِمان\nشما | ـِتان\nایشان | ـِشان",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 4,
                    title = "حرف اضافه و حرف ربط",
                    simpleExplanation = "• «حرف اضافه»: واژهٔ کوچکی که پیش از اسم می‌آید و آن را به فعل وصل می‌کند: به، از، با، در، بر، برای، تا: «به مدرسه رفتم».\n• «حرف ربط» (پیوند): دو کلمه یا دو جمله را به هم می‌چسباند: و، یا، اما، ولی، که، اگر، چون، تا، زیرا: «آمدم و دیدم».\n• این‌ها معنی مستقل ندارند؛ کارشان «وصل کردن» است.",
                    visualDiagramText = "",
                    memoryTrick = "اضافه ← اسم را به فعل وصل می‌کند؛ ربط ← دو جمله را."
                )
        ),
        goldenFormulas = listOf(
            "۷ نوع واژه: اسم، فعل، صفت، قید، ضمیر، حرف اضافه، حرف ربط (+ صوت مثل آه، ای)"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "در «هوای سرد آمد» صفت و موصوف را بنویس.",
                    stepByStepSolution = "سرد: صفت؛ هوا: موصوف.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «او آهسته رفت» قید کدام است؟",
                    stepByStepSolution = "آهسته (چگونگی رفتن را می‌گوید و حذفش جمله را ناقص نمی‌کند).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «دیروز به پارک رفتیم» نوع «دیروز» و «به» چیست؟",
                    stepByStepSolution = "دیروز: قید زمان؛ به: حرف اضافه.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «کتابش را آورد» ضمیر کدام است و چه نوعی؟",
                    stepByStepSolution = "ـَش: ضمیر پیوسته (کتابِ او).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "مرجع ضمیر در «مریم آمد؛ او خندید» کیست؟",
                    stepByStepSolution = "مریم.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «خسته بودم ولی رفتم» حرف ربط کدام است؟",
                    stepByStepSolution = "ولی.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«بسیار» در «بسیار زیبا» چیست؟",
                    stepByStepSolution = "قید (صفتِ زیبا را شدت می‌دهد؛ اصطلاحاً وابستهٔ وابسته در فارسی ۳).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«ای» در «ای خدا!» چیست؟",
                    stepByStepSolution = "حرف ندا (نشانهٔ صدا زدن)؛ «خدا» منادا است (کسی که صدا زده شده).",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "در «علی به آرامی سخن گفت»، «به آرامی» چه نقشی دارد؟",
            options = listOf(
                "قید",
                "صفت",
                "ضمیر",
                "حرف ربط"
            ),
            correctIndex = 0,
            explanation = "چگونگی سخن گفتن را می‌گوید و حذف‌شدنی است ← قید. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 1,
        chapterTitle = "بخش ۱: واژه‌ها",
        sectionNumber = 5,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "«خوب» گاهی صفت است (کار خوب) و گاهی قید (خوب درس خواند)",
            "«که» هم حرف ربط است و هم ضمیر پرسشی (که آمد؟)"
        ),
        glossary = listOf(
                GlossaryItem("صفت", "چگونگی اسم"),
                GlossaryItem("موصوف", "اسمی که صفت دارد"),
                GlossaryItem("قید", "توضیح کار؛ حذف‌شدنی"),
                GlossaryItem("ضمیر", "جانشین اسم"),
                GlossaryItem("مرجع", "اسمی که ضمیر به آن برمی‌گردد"),
                GlossaryItem("منادا", "کسی که صدا زده می‌شود")
        )
    )

    private fun l06() = ZeroLesson(
        id = "far0-06",
        subjectId = "farsi",
        orderIndex = 6,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۲",
        title = "پایه از صفر ۶: جمله چیست؟ — نهاد و گزاره",
        subtitle = "هر جمله دو بخش دارد: «نهاد» (دربارهٔ چه کسی/چه چیزی؟) و «گزاره» (چه خبری دربارهٔ او؟)؛ با ده مثال ساده.",
        estimatedMinutes = 20,
        whyStudentsStruggle = "برای پیدا کردن مفعول، متمم و مسند اول باید فعل و نهاد را جدا کنی. این ساده‌ترین و مهم‌ترین قدم دستور است.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "جمله = خبر کامل",
                    simpleExplanation = "• جمله یعنی گروهی از واژه‌ها که یک پیام کامل دارد: «باران آمد.»\n• تقریباً هر جمله یک «فعل» دارد. فعل را که پیدا کنی، جمله را پیدا کرده‌ای.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "نهاد",
                    simpleExplanation = "• «نهاد» کسی یا چیزی است که دربارهٔ آن خبر می‌دهیم: کننده یا صاحبِ حالت.\n• پرسش: «چه کسی؟» یا «چه چیزی؟» + فعل: «چه کسی آمد؟ ← علی» ⇒ علی نهاد است.\n• نهاد با شناسهٔ فعل هماهنگ است: «بچه‌ها آمدند» (جمع ← ـند).\n• نهاد گاهی حذف می‌شود چون شناسه آن را نشان می‌دهد: «رفتم» (نهاد: من، حذف‌شده).",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "گزاره",
                    simpleExplanation = "• «گزاره» همهٔ بقیهٔ جمله است: خبری که دربارهٔ نهاد می‌دهیم؛ فعل همیشه در گزاره است.\n• «علی | به مدرسه رفت.» ← نهاد: علی | گزاره: به مدرسه رفت.",
                    visualDiagramText = "جمله | نهاد | گزاره\nباران آمد. | باران | آمد\nهوا سرد است. | هوا | سرد است\nمادرم نان پخت. | مادرم | نان پخت\nبچه‌ها در حیاط بازی کردند. | بچه‌ها | در حیاط بازی کردند",
                    memoryTrick = "نهاد = «چه کسی/چه چیزی؟»؛ بقیه = گزاره."
                ),
                ZeroStep(
                    stepNumber = 4,
                    title = "جملهٔ دوجزئی",
                    simpleExplanation = "• بعضی جمله‌ها فقط نهاد و فعل دارند و چیز دیگری لازم ندارند: «علی خوابید»، «گل پژمرد». به این‌ها «دوجزئی» می‌گوییم.\n• در درس‌های بعد جمله‌هایی را می‌بینی که یک جزء سوم لازم دارند (مفعول، متمم یا مسند).",
                    visualDiagramText = "",
                    memoryTrick = ""
                )
        ),
        goldenFormulas = listOf(
            "جمله = نهاد + گزاره",
            "نهاد: «چه کسی/چه چیزی + فعل؟»"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "نهاد «پرنده پرید» چیست؟",
                    stepByStepSolution = "پرنده.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «هوا سرد است» نهاد و گزاره را جدا کن.",
                    stepByStepSolution = "نهاد: هوا؛ گزاره: سرد است.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "نهاد «دیروز رفتیم» چیست؟",
                    stepByStepSolution = "ما (حذف‌شده؛ شناسهٔ ـیم نشانش می‌دهد).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «دوستانم دیر رسیدند» نهاد چیست؟",
                    stepByStepSolution = "دوستانم.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "گزارهٔ «خورشید طلوع کرد» چیست؟",
                    stepByStepSolution = "طلوع کرد.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«کودک خندید» چند جزئی است؟",
                    stepByStepSolution = "دوجزئی (نهاد + فعل).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «بچه‌ها آمدند» چرا فعل «آمدند» است نه «آمد»؟",
                    stepByStepSolution = "چون نهاد (بچه‌ها) جمع است و شناسهٔ فعل با نهاد هماهنگ می‌شود.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «من و تو رفتیم» نهاد چیست؟",
                    stepByStepSolution = "من و تو.",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "در «آب در کوزه سرد ماند» نهاد کدام است؟",
            options = listOf(
                "کوزه",
                "سرد",
                "ماند",
                "آب"
            ),
            correctIndex = 3,
            explanation = "چه چیزی سرد ماند؟ ← آب. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 2,
        chapterTitle = "بخش ۲: جمله، گروه اسمی و ساخت واژه",
        sectionNumber = 6,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "نهاد همیشه اول جمله نیست: «آمد علی» هم نهادش علی است",
            "نهاد ممکن است حذف شود"
        ),
        glossary = listOf(
                GlossaryItem("نهاد", "کسی/چیزی که دربارهٔ آن خبر می‌دهیم"),
                GlossaryItem("گزاره", "خبرِ دربارهٔ نهاد؛ همراه فعل")
        )
    )

    private fun l07() = ZeroLesson(
        id = "far0-07",
        subjectId = "farsi",
        orderIndex = 7,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۲",
        title = "پایه از صفر ۷: مفعول — «چه چیزی را؟ چه کسی را؟» و فعل گذرا و ناگذر",
        subtitle = "مفعول = چیزی که کار روی آن انجام می‌شود (معمولاً با «را»)؛ فعل گذرا به مفعول و ناگذر؛ جملهٔ سه‌جزئی با مفعول.",
        estimatedMinutes = 20,
        whyStudentsStruggle = "مفعول پرتکرارترین نقش بعد از نهاد است و بسیاری از تست‌های «نقش ضمیر» به آن برمی‌گردد (بوی گلم مست کرد = مرا مست کرد).",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "تعریف از صفر",
                    simpleExplanation = "• «مفعول» آن چیز یا کسی است که کارِ فعل روی آن انجام می‌شود.\n• پرسش: «چه چیزی را؟/چه کسی را؟» + فعل: «علی نامه را نوشت» ← چه چیزی را نوشت؟ نامه ⇒ مفعول.\n• نشانهٔ معمول: «را» بعد از مفعول. ولی گاهی «را» نمی‌آید: «نامه‌ای نوشت» (نامه‌ای مفعول است).",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "فعل گذرا و ناگذر",
                    simpleExplanation = "• «گذرا» (متعدی): فعلی که بدون مفعول معنی‌اش ناقص است: «خرید» (چه چیزی را؟)، «دید»، «نوشت».\n• «ناگذر» (لازم): فعلی که مفعول نمی‌خواهد: «خوابید»، «آمد»، «خندید».\n• آزمون: بپرس «چه چیزی را؟»؛ اگر پرسش بی‌معنی بود (چه چیزی را خوابید؟) ← ناگذر.",
                    visualDiagramText = "فعل | «چه را؟» معنی دارد؟ | نوع\nخرید | بله | گذرا به مفعول\nدید | بله | گذرا به مفعول\nخوابید | نه | ناگذر\nآمد | نه | ناگذر",
                    memoryTrick = "«را» ← مفعول؛ «چه را؟» بی‌معنی ← ناگذر."
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "ضمیر پیوسته در نقش مفعول",
                    simpleExplanation = "• گاهی «ـَم، ـَت، ـَش» مفعول است: «دیدمش» = او را دیدم؛ «بوی گلم مست کرد» = بوی گل مرا مست کرد.\n• آزمون: ضمیر را با «مرا/تو را/او را» عوض کن؛ اگر معنی درست ماند، مفعول است.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 4,
                    title = "جملهٔ سه‌جزئی با مفعول",
                    simpleExplanation = "• نهاد + مفعول + فعل: «مادر | غذا را | پخت».",
                    visualDiagramText = "",
                    memoryTrick = ""
                )
        ),
        goldenFormulas = listOf(
            "مفعول: چه را؟ کِه را؟ + فعل",
            "گذرا ← مفعول می‌خواهد؛ ناگذر ← نمی‌خواهد"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "مفعول «سارا گل را چید» کدام است؟",
                    stepByStepSolution = "گل.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «کتابی خریدم» مفعول چیست؟",
                    stepByStepSolution = "کتابی (بدون «را»).",
                    commonTrapAlert = "مفعول همیشه «را» ندارد."
                ),
                WorkedExample(
                    question = "«خندید» گذراست یا ناگذر؟",
                    stepByStepSolution = "ناگذر.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«شکست» در «لیوان شکست» و «علی لیوان را شکست» چیست؟",
                    stepByStepSolution = "اولی ناگذر، دومی گذرا (دوکاره).",
                    commonTrapAlert = "بعضی فعل‌ها هر دو کاربرد دارند."
                ),
                WorkedExample(
                    question = "نقش «ـَش» در «دیدمش» چیست؟",
                    stepByStepSolution = "مفعول (او را دیدم).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "نقش «ـم» در «بوی گلم چنان مست کرد» چیست؟",
                    stepByStepSolution = "مفعول (مرا مست کرد) — فارسی ۳ درس ۱.",
                    commonTrapAlert = "جهش ضمیر: ـم به «گل» چسبیده ولی مال «مست کرد» است."
                ),
                WorkedExample(
                    question = "در «علی را دیدم» نهاد و مفعول را بنویس.",
                    stepByStepSolution = "نهاد: من (حذف‌شده)؛ مفعول: علی.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«را» در «خدا را شکر» نشانهٔ مفعول است؟",
                    stepByStepSolution = "نه؛ «را» به معنی «برای» است (شکر برای خدا).",
                    commonTrapAlert = "«را» گاهی به معنای «برای/به» است."
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کدام فعل ناگذر است؟",
            options = listOf(
                "نوشت",
                "خرید",
                "رسید",
                "دید"
            ),
            correctIndex = 2,
            explanation = "«چه چیزی را رسید؟» بی‌معنی است. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 2,
        chapterTitle = "بخش ۲: جمله، گروه اسمی و ساخت واژه",
        sectionNumber = 7,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "هر «را» نشانهٔ مفعول نیست (خدا را شکر = برای خدا)",
            "مفعول نکره اغلب «را» ندارد"
        ),
        glossary = listOf(
                GlossaryItem("مفعول", "چیزی که کار روی آن انجام می‌شود"),
                GlossaryItem("گذرا", "فعلِ نیازمند مفعول/متمم/مسند"),
                GlossaryItem("ناگذر", "فعلی که فقط نهاد می‌خواهد")
        )
    )

    private fun l08() = ZeroLesson(
        id = "far0-08",
        subjectId = "farsi",
        orderIndex = 8,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۲",
        title = "پایه از صفر ۸: مسند — «هوا سرد است» ← سرد = مسند",
        subtitle = "مسند = حالت یا صفتی که به نهاد نسبت می‌دهیم؛ فعل‌های اسنادی (است، بود، شد، گشت، گردید)؛ مسند در جملهٔ چهارجزئی (نامید، کرد…).",
        estimatedMinutes = 25,
        whyStudentsStruggle = "خیلی از دانش‌آموزها می‌گویند: «من نمی‌دونم مسند چیه». این درس فقط برای همین یک کلمه است، چون در هر سه کتاب فارسی بارها پرسیده می‌شود.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "از یک مثال شروع کن",
                    simpleExplanation = "• «هوا سرد است.»\n ـ دربارهٔ چه چیزی حرف می‌زنیم؟ هوا ← نهاد.\n ـ چه چیزی را دربارهٔ هوا می‌گوییم؟ اینکه «سرد» است ← «سرد» همان «مسند» است.\n ـ «است» فقط سرد را به هوا وصل می‌کند ← «فعل اسنادی».\n• پس «مسند» یعنی آن صفت یا حالتی که به نهاد «نسبت می‌دهیم» (اِسناد = نسبت دادن). مسند تقریباً همیشه جواب «چگونه است/چه چیزی است؟» است.",
                    visualDiagramText = "جمله | نهاد | مسند | فعل اسنادی\nهوا سرد است. | هوا | سرد | است\nعلی معلم بود. | علی | معلم | بود\nآب یخ شد. | آب | یخ | شد\nباغ سرسبز گشت. | باغ | سرسبز | گشت\nدلم شاد گردید. | دلم | شاد | گردید",
                    memoryTrick = "است/بود/شد/گشت/گردید ← قبلش دنبال مسند بگرد."
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "فعل‌های اسنادی",
                    simpleExplanation = "• پنج فعل اصلی: «است» (و هست، نیست)، «بود»، «شد»، «گشت»، «گردید» — با همهٔ زمان‌هایشان (می‌شود، خواهد شد، شده است…).\n• این فعل‌ها خودشان «کار» نیستند؛ فقط حالتی را به نهاد می‌چسبانند.\n• دقت: «شد» گاهی اسنادی نیست: «او به خانه شد» (متن کهن = رفت). «گشت» هم: «در شهر گشت» (گردش کرد) ← اسنادی نیست.\n• نشانه: اگر بعد از حذف کلمهٔ قبل از فعل، جمله بی‌معنی شود (هوا … است؟)، آن کلمه مسند است.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "مسند می‌تواند اسم هم باشد",
                    simpleExplanation = "• «علی معلم بود» ← معلم (اسم) مسند است.\n• «این کتاب از من است» ← «از من» (متمم‌گونه) مسند است؛ یعنی «مال من».\n• «گل‌ها پژمرده شدند» ← پژمرده مسند.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 4,
                    title = "جملهٔ چهارجزئی با مسند",
                    simpleExplanation = "• فعل‌هایی مثل «نامید، خواند (= نامید)، کرد (= ساخت/گرداند)، گرداند، ساخت، دانست، شمرد، یافت (در معنای دانستن)» یک «مفعول» و یک «مسند» می‌خواهند:\n «مردم او را دانا نامیدند» ← نهاد: مردم؛ مفعول: او؛ مسند: دانا؛ فعل: نامیدند.\n «باران زمین را سبز کرد» ← مسند: سبز.\n• آزمون: بین مفعول و مسند «است» بگذار: «او دانا است» ← معنی می‌دهد ⇒ دانا مسند.",
                    visualDiagramText = "",
                    memoryTrick = "مفعول + «است» + مسند ← معنی بدهد = چهارجزئی با مسند."
                )
        ),
        goldenFormulas = listOf(
            "نهاد + مسند + فعل اسنادی",
            "نهاد + مفعول + مسند + فعل (نامید، کرد، گرداند…)"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "در «آسمان آبی است» مسند کدام است؟",
                    stepByStepSolution = "آبی.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «پدرم پزشک است» مسند کدام است؟",
                    stepByStepSolution = "پزشک (اسمِ مسند).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «هوا گرم شد» فعل اسنادی و مسند را بنویس.",
                    stepByStepSolution = "فعل اسنادی: شد؛ مسند: گرم.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «او به بازار شد» (متن کهن) «شد» اسنادی است؟",
                    stepByStepSolution = "نه؛ «شد» = رفت. جمله مسند ندارد.",
                    commonTrapAlert = "«شد» کهن = رفت."
                ),
                WorkedExample(
                    question = "در «مردم او را قهرمان خواندند» مسند کدام است؟",
                    stepByStepSolution = "قهرمان (او قهرمان است).",
                    commonTrapAlert = "«خواندند» این‌جا = نامیدند."
                ),
                WorkedExample(
                    question = "در «علی در باغ گشت» مسند داریم؟",
                    stepByStepSolution = "نه؛ «گشت» یعنی گردش کرد، اسنادی نیست.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «درس سخت نبود» مسند چیست؟",
                    stepByStepSolution = "سخت.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «او را بیچاره کرد» مسند و مفعول را بنویس.",
                    stepByStepSolution = "مفعول: او؛ مسند: بیچاره؛ نهاد حذف‌شده.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «باغ از باران سرسبز گشت» مسند و متمم را بنویس.",
                    stepByStepSolution = "مسند: سرسبز (با فعل اسنادی گشت)؛ متمم: باران (بعد از حرف اضافهٔ از).",
                    commonTrapAlert = "«گشت» این‌جا اسنادی است = شد."
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "در «این راه طولانی بود»، «طولانی» چه نقشی دارد؟",
            options = listOf(
                "نهاد",
                "مسند",
                "مفعول",
                "متمم"
            ),
            correctIndex = 1,
            explanation = "با فعل اسنادی «بود» حالتی را به «راه» نسبت داده ← مسند. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 2,
        chapterTitle = "بخش ۲: جمله، گروه اسمی و ساخت واژه",
        sectionNumber = 8,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "«شد» و «گشت» همیشه اسنادی نیستند (شد = رفت، گشت = گردید/گردش کرد)",
            "مسند صفت را با صفتِ همراه اسم قاطی نکن: «هوای سرد آمد» ← سرد صفت است نه مسند"
        ),
        glossary = listOf(
                GlossaryItem("مسند", "حالت/صفتی که به نهاد نسبت داده می‌شود"),
                GlossaryItem("فعل اسنادی", "است، بود، شد، گشت، گردید"),
                GlossaryItem("اسناد", "نسبت دادن")
        )
    )

    private fun l09() = ZeroLesson(
        id = "far0-09",
        subjectId = "farsi",
        orderIndex = 9,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۲",
        title = "پایه از صفر ۹: متمم — اسمی که پشت حرف اضافه می‌آید",
        subtitle = "متمم = اسم/ضمیرِ بعد از حرف اضافه (به، از، با، در، بر، برای)؛ متمم اجباری (فعل آن را می‌خواهد) و قیدی (اختیاری)؛ جمع‌بندی الگوهای جمله.",
        estimatedMinutes = 20,
        whyStudentsStruggle = "تفاوت «متمم» با «مفعول» و با «قید» یکی از رایج‌ترین گیرهای امتحان است.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "تعریف از صفر",
                    simpleExplanation = "• «متمم» اسمی (یا ضمیری) است که بعد از «حرف اضافه» می‌آید: «به مدرسه»، «از دوستم»، «با قلم».\n• پس هر جا حرف اضافه دیدی، کلمهٔ بعدش متمم است: «به **مدرسه** رفتم».",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "متمم اجباری و اختیاری",
                    simpleExplanation = "• بعضی فعل‌ها بدون متمم ناقص‌اند: «ترسید» (از چه؟)، «نازید» (به چه؟)، «جنگید» (با که؟): «علی از تاریکی ترسید» ← متمم اجباری (جزء اصلی جمله).\n• بعضی متمم‌ها اضافه‌اند و حذفشان جمله را ناقص نمی‌کند: «در کلاس درس خواندم» ← «در کلاس» متمم قیدی (اختیاری) است.",
                    visualDiagramText = "جمله | متمم | نوع\nاز تاریکی ترسید | تاریکی | اجباری (فعلِ ترسیدن می‌خواهد)\nبه خدا نازید | خدا | اجباری\nدر کلاس نشستم | کلاس | قیدی (اختیاری)\nبا دوستم رفتم | دوستم | قیدی",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "الگوهای جمله یک‌جا",
                    simpleExplanation = "• دوجزئی: نهاد + فعل ← «علی خوابید».\n• سه‌جزئی با مفعول: نهاد + مفعول + فعل ← «علی کتاب را خواند».\n• سه‌جزئی با متمم: نهاد + متمم + فعل ← «علی از سگ ترسید».\n• سه‌جزئی با مسند: نهاد + مسند + فعل اسنادی ← «هوا سرد است».\n• چهارجزئی: نهاد + مفعول + متمم + فعل ← «علی کتاب را به دوستش داد»؛ یا نهاد + مفعول + مسند + فعل ← «مردم او را دانا خواندند».",
                    visualDiagramText = "",
                    memoryTrick = "به/از/با/در/بر/برای + اسم = متمم."
                )
        ),
        goldenFormulas = listOf(
            "متمم = اسمِ بعد از حرف اضافه",
            "اجباری ← فعل می‌خواهد؛ قیدی ← حذف‌شدنی"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "متمم «با قلم نوشتم» چیست؟",
                    stepByStepSolution = "قلم.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «از دوستم نامه گرفتم» متمم و مفعول را بنویس.",
                    stepByStepSolution = "متمم: دوستم؛ مفعول: نامه.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «به خدا اعتماد دارم» متمم اجباری است یا قیدی؟",
                    stepByStepSolution = "اجباری (اعتماد داشتن «به» چیزی می‌خواهد).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «شب در خانه ماندم» «خانه» چه نقشی دارد؟",
                    stepByStepSolution = "متمم (قیدی).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«علی کتاب را به سارا داد» چند جزئی است؟",
                    stepByStepSolution = "چهارجزئی: نهاد (علی)، مفعول (کتاب)، متمم (سارا)، فعل.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "فرق «کتاب را خواندم» و «از کتاب خواندم» در نقش «کتاب»؟",
                    stepByStepSolution = "اولی مفعول، دومی متمم.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «گوش به آواز داد» متمم چیست؟",
                    stepByStepSolution = "آواز.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «پدر برای ما غذا خرید» متمم کدام است؟",
                    stepByStepSolution = "ما (بعد از حرف اضافهٔ برای).",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "در «کودک از تاریکی می‌ترسد» نقش «تاریکی» چیست؟",
            options = listOf(
                "متمم",
                "مفعول",
                "مسند",
                "نهاد"
            ),
            correctIndex = 0,
            explanation = "بعد از حرف اضافهٔ «از» آمده و فعلِ ترسیدن آن را می‌خواهد ← متمم. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 2,
        chapterTitle = "بخش ۲: جمله، گروه اسمی و ساخت واژه",
        sectionNumber = 9,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "کلمهٔ بعد از «را» مفعول نیست؛ کلمهٔ «قبل» از «را» مفعول است",
            "متمم را با قید قاطی نکن: متمم همیشه حرف اضافه دارد"
        ),
        glossary = listOf(
                GlossaryItem("متمم", "اسمِ پس از حرف اضافه"),
                GlossaryItem("حرف اضافه", "به، از، با، در، بر، برای، تا")
        )
    )

    private fun l10() = ZeroLesson(
        id = "far0-10",
        subjectId = "farsi",
        orderIndex = 10,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۲",
        title = "پایه از صفر ۱۰: گروه اسمی — هسته و وابسته (صفت، مضاف‌الیه، وابستهٔ وابسته)",
        subtitle = "گروه اسمی = یک اسم اصلی (هسته) + کلمه‌هایی که توضیحش می‌دهند (وابسته)؛ وابسته‌های پیشین و پسین؛ مضاف و مضاف‌الیه؛ وابستهٔ وابسته (فارسی ۳).",
        estimatedMinutes = 25,
        whyStudentsStruggle = "«وابسته» و «هسته» در فارسی ۲ و ۳ پرسیده می‌شود و خیلی از دانش‌آموزها آن‌ها را از پیش نمی‌دانند. این درس از یک اسم تنها شروع می‌کند.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "هسته چیست؟",
                    simpleExplanation = "• «گروه اسمی» چند کلمه است که دور یک اسم جمع شده‌اند: «این دو کتاب قدیمی من».\n• اسم اصلی را «هسته» می‌گوییم: «کتاب». بقیه «وابسته»اند، چون به هسته وابسته‌اند و آن را توضیح می‌دهند.\n• راه پیدا کردن هسته: اولین اسمی که «کسرهٔ اضافه» (ـِ) می‌گیرد یا اگر وابستهٔ پسین ندارد، همان اسم اصلی: «کتابِ قدیمیِ من» ← هسته: کتاب.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "وابسته‌های پیشین (قبل از هسته)",
                    simpleExplanation = "• «این/آن» (صفت اشاره): این کتاب.\n• «چه/کدام/چند» (صفت پرسشی): کدام کتاب؟\n• «هر/همه/هیچ» (صفت مبهم): هر کتاب.\n• عدد (صفت شمارشی): دو کتاب؛ «دوم/دومین» (صفت ترتیبی): دومین کتاب.\n• «چه/عجب» (صفت تعجبی): چه کتابی!\n• «ـترین» (صفت عالی): بهترین کتاب.",
                    visualDiagramText = "وابستهٔ پیشین | مثال\nاشاره | این، آن\nپرسشی | کدام، چه، چند\nمبهم | هر، همه، هیچ، فلان\nشمارشی | سه، دومین\nتعجبی | چه، عجب\nعالی | بزرگ‌ترین",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "وابسته‌های پسین (بعد از هسته)",
                    simpleExplanation = "• «صفت بیانی» (چگونگی): کتابِ «قدیمی».\n• «مضاف‌الیه»: اسمی که بعد از هسته با کسره می‌آید و صاحب یا نوعش را می‌گوید: کتابِ «علی»، درِ «خانه». به هستهٔ قبلش «مضاف» می‌گویند.\n• نشانهٔ جمع و «ی» نکره هم وابستهٔ پسین‌اند: کتاب«ها»، کتاب«ی».\n• فرق صفت و مضاف‌الیه: بعد از کلمه «تر» بگذار؛ اگر معنی داد صفت است: کتابِ قدیمی‌تر ✓ (صفت)؛ کتابِ علی‌تر ✗ (مضاف‌الیه).",
                    visualDiagramText = "",
                    memoryTrick = "«تر» بگیرد = صفت؛ نگیرد = مضاف‌الیه."
                ),
                ZeroStep(
                    stepNumber = 4,
                    title = "وابستهٔ وابسته (فارسی ۳)",
                    simpleExplanation = "• گاهی خودِ وابسته هم وابسته دارد: «کتابِ بسیار قدیمی» ← «بسیار» وابستهٔ «قدیمی» است، نه کتاب ← «وابستهٔ وابسته» (قید صفت).\n• انواع رایج: ممیّز (یک «جلد» کتاب)، صفتِ صفت (پیراهنِ آبیِ «روشن»)، مضاف‌الیهِ مضاف‌الیه (کتابِ دوستِ «علی»)، صفتِ مضاف‌الیه (کتابِ دانش‌آموزِ «کوشا»)، قید صفت (بسیار زیبا).",
                    visualDiagramText = "",
                    memoryTrick = "وابستهٔ وابسته = توضیحِ توضیح."
                )
        ),
        goldenFormulas = listOf(
            "گروه اسمی = (وابستهٔ پیشین) + هسته + (وابستهٔ پسین)",
            "صفت ← «تر» می‌گیرد؛ مضاف‌الیه نه"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "هستهٔ «این دو دفتر نو» کدام است؟",
                    stepByStepSolution = "دفتر.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «کیف قرمز من» وابسته‌ها را نام ببر.",
                    stepByStepSolution = "قرمز: صفت بیانی؛ من: مضاف‌الیه.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «درِ خانه» نقش «خانه» چیست؟",
                    stepByStepSolution = "مضاف‌الیه.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «گلِ زیبا» «زیبا» صفت است یا مضاف‌الیه؟",
                    stepByStepSolution = "صفت (زیباتر معنی دارد).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «هر روز» نوع «هر» چیست؟",
                    stepByStepSolution = "صفت مبهم (وابستهٔ پیشین).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «کتابِ دوستِ برادرم» «برادر» چیست؟",
                    stepByStepSolution = "مضاف‌الیهِ مضاف‌الیه (وابستهٔ وابسته).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «یک دسته گل» «دسته» چیست؟",
                    stepByStepSolution = "ممیّز (وابستهٔ وابسته؛ وابستهٔ عدد «یک»).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «بسیار خوب» «بسیار» چیست؟",
                    stepByStepSolution = "قید صفت (وابستهٔ وابسته).",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "در «خانهٔ بزرگ پدرم»، «پدر» چه وابسته‌ای است؟",
            options = listOf(
                "صفت بیانی",
                "صفت اشاره",
                "ممیز",
                "مضاف‌الیه"
            ),
            correctIndex = 3,
            explanation = "«پدرتر» معنی نمی‌دهد ← مضاف‌الیه. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 2,
        chapterTitle = "بخش ۲: جمله، گروه اسمی و ساخت واژه",
        sectionNumber = 10,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "هسته همیشه اولین اسم با کسره است، نه بزرگ‌ترین کلمه",
            "صفت اشاره (این) را با ضمیر اشاره (این آمد) قاطی نکن"
        ),
        glossary = listOf(
                GlossaryItem("گروه اسمی", "هسته + وابسته‌ها"),
                GlossaryItem("هسته", "اسم اصلی گروه"),
                GlossaryItem("وابسته", "کلمه‌ای که هسته را توضیح می‌دهد"),
                GlossaryItem("مضاف‌الیه", "اسمِ بعد از هسته با کسره؛ صاحب یا نوع"),
                GlossaryItem("ممیز", "واحد شمارش: جلد، دسته، تن")
        )
    )

    private fun l11() = ZeroLesson(
        id = "far0-11",
        subjectId = "farsi",
        orderIndex = 11,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۲",
        title = "پایه از صفر ۱۱: ساخت واژه — ساده، وندی (مشتق)، مرکب و وندی‌مرکب",
        subtitle = "«وند» یعنی تکه‌ای که به کلمه می‌چسبد ولی خودش تنها معنی ندارد (پیشوند، پسوند)؛ چهار ساخت واژه با روش تشخیص و مثال.",
        estimatedMinutes = 20,
        whyStudentsStruggle = "«ساختمان واژه» در فارسی ۲ و ۳ و کنکور پرسیده می‌شود؛ روش «جدا کردن تکه‌ها» را از صفر یاد بگیر.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "تکه‌های معنی‌دار",
                    simpleExplanation = "• بعضی کلمه‌ها یک تکه‌اند: «کتاب»، «گل»، «رفت» ← «ساده».\n• بعضی از دو تکه ساخته شده‌اند. تکه‌ای که خودش تنها به کار نمی‌رود و فقط می‌چسبد «وند» است: «ـمند» در «هنرمند»، «نا» در «نادان».\n• وندِ اول کلمه = «پیشوند» (نا، بی، هم، با)؛ وندِ آخر = «پسوند» (ـمند، ـگر، ـستان، ـی، ـه، ـانه).",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "چهار ساخت",
                    simpleExplanation = "۱. ساده: یک تکه: آب، دست، رفت.\n۲. وندی (مشتق): تکهٔ اصلی + وند: دانش (دان + ـش)، هنرمند، نادان، گلستان.\n۳. مرکب: دو تکهٔ مستقل (هر دو تنها کلمه‌اند): گلاب (گل + آب)، کتابخانه (کتاب + خانه).\n۴. وندی‌مرکب: هم دو تکهٔ مستقل دارد هم وند: دانش‌آموز (دان + ش + آموز)، خداشناسی (خدا + شناس + ی). ولی «دانشمند» وندی است (دان + ش + مند: فقط یک تکهٔ مستقل).",
                    visualDiagramText = "ساخت | قاعده | مثال\nساده | یک تکه | دست، رفت\nوندی | تکهٔ مستقل + وند | دانش، بی‌کار\nمرکب | دو تکهٔ مستقل | گلاب، کتابخانه\nوندی‌مرکب | دو تکهٔ مستقل + وند | دانش‌آموز، هم‌کلاسی",
                    memoryTrick = "تکه‌ها را بشمار: مستقل‌ها و وندها."
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "روش تشخیص در سه قدم",
                    simpleExplanation = "۱. کلمه را به کوچک‌ترین تکه‌های معنی‌دار بشکن (کتاب/خانه).\n۲. هر تکه را بپرس: «تنها هم به کار می‌رود؟» (کتاب ✓، خانه ✓، ـمند ✗).\n۳. شمارش: یک مستقل ← ساده یا وندی؛ دو مستقل ← مرکب؛ دو مستقل + وند ← وندی‌مرکب.\n• دقت: بن فعل (دان، آموز، گیر) «تکهٔ مستقل» حساب می‌شود.",
                    visualDiagramText = "",
                    memoryTrick = ""
                )
        ),
        goldenFormulas = listOf(
            "ساده | وندی | مرکب | وندی‌مرکب"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "«بی‌کار» چه ساختی دارد؟",
                    stepByStepSolution = "وندی (بی + کار).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«کتابخانه» چه ساختی دارد؟",
                    stepByStepSolution = "مرکب (کتاب + خانه).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«دانشگاه» چه ساختی دارد؟",
                    stepByStepSolution = "وندی (دان + ش + گاه؛ ش و گاه هر دو وندند).",
                    commonTrapAlert = "«گاه» این‌جا پسوند مکان است."
                ),
                WorkedExample(
                    question = "«گلستان» چه ساختی دارد؟",
                    stepByStepSolution = "وندی (گل + ستان).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«هم‌کلاسی» چه ساختی دارد؟",
                    stepByStepSolution = "وندی‌مرکب؟ ← نه؛ «هم» پیشوند و «ی» پسوند است و فقط «کلاس» مستقل است ← وندی.",
                    commonTrapAlert = "دو وند ≠ دو تکهٔ مستقل."
                ),
                WorkedExample(
                    question = "«دانش‌آموز» چه ساختی دارد؟",
                    stepByStepSolution = "وندی‌مرکب (دان + ش + آموز).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«خداشناسی» چه ساختی دارد؟",
                    stepByStepSolution = "وندی‌مرکب (خدا + شناس + ی).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«آب» چه ساختی دارد؟",
                    stepByStepSolution = "ساده.",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کدام واژه «مرکب» است؟",
            options = listOf(
                "دانا",
                "نادان",
                "گلاب",
                "هنرمند"
            ),
            correctIndex = 2,
            explanation = "گل و آب هر دو تکهٔ مستقل‌اند. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 2,
        chapterTitle = "بخش ۲: جمله، گروه اسمی و ساخت واژه",
        sectionNumber = 11,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "«هم‌کلاسی» با دو وند هنوز «وندی» است، نه وندی‌مرکب",
            "بن فعل (شناس، آموز) تکهٔ مستقل شمرده می‌شود"
        ),
        glossary = listOf(
                GlossaryItem("وند", "تکهٔ چسبان بی‌معنیِ مستقل"),
                GlossaryItem("پیشوند", "وند اول کلمه"),
                GlossaryItem("پسوند", "وند آخر کلمه"),
                GlossaryItem("مشتق", "واژهٔ وندی")
        )
    )

    private fun l12() = ZeroLesson(
        id = "far0-12",
        subjectId = "farsi",
        orderIndex = 12,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۲",
        title = "پایه از صفر ۱۲: جملهٔ ساده و مرکب؛ پایه و پیرو؛ «و» و انواع حذف",
        subtitle = "جملهٔ ساده (یک فعل) و مرکب (جملهٔ اصلی + جملهٔ وابسته با که، اگر، چون…)؛ پیوند هم‌پایه‌ساز و وابسته‌ساز؛ حذف لفظی و معنایی.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "فارسی ۳ درس ۱۶ «پیوند وابسته‌ساز و هم‌پایه‌ساز» را می‌پرسد و در معنی کردن بیت باید «حذف» را پر کنی.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "ساده و مرکب",
                    simpleExplanation = "• جملهٔ «ساده» یک فعل دارد: «باران آمد».\n• جملهٔ «مرکب» دو جمله است که یکی به دیگری وابسته است: «اگر باران بیاید، نمی‌رویم».\n ـ «پایه» (هسته): جملهٔ اصلی که تنها هم معنی دارد: «نمی‌رویم».\n ـ «پیرو» (وابسته): جمله‌ای که با «اگر، که، چون، تا، زیرا، گرچه، همین که…» شروع می‌شود و تنها ناقص است: «اگر باران بیاید».",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "دو نوع پیوند",
                    simpleExplanation = "• «وابسته‌ساز»: که، اگر، چون، تا، زیرا، گرچه، با اینکه، همین که ← جملهٔ مرکب می‌سازند.\n• «هم‌پایه‌ساز»: و، اما، ولی، یا ← دو جملهٔ هم‌ارزش را کنار هم می‌گذارند و جملهٔ مرکب نمی‌سازند: «آمدم و دیدم» (دو جملهٔ ساده).\n• «و» دو کار دارد: «عطف» (دو کلمه را وصل می‌کند: من و تو) و «ربط» (دو جمله را: آمدم و رفتم).",
                    visualDiagramText = "پیوند | نوع | نتیجه\nکه، اگر، چون، تا، زیرا | وابسته‌ساز | جملهٔ مرکب\nو، اما، ولی، یا | هم‌پایه‌ساز | جمله‌های هم‌پایه",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "حذف",
                    simpleExplanation = "• گاهی بخشی از جمله نیامده و ما آن را از روی نشانه‌ها می‌فهمیم:\n ـ «حذف لفظی» (به قرینهٔ لفظی): کلمه قبلاً در جمله آمده: «علی به مدرسه رفت و مریم به خانه [رفت]».\n ـ «حذف معنایی» (به قرینهٔ معنایی): از معنی می‌فهمیم: «سلام!» = سلام [بر تو باد]؛ «منت خدای را» = منت [مخصوص] خدای را [است].\n• در شعر فعل‌ها زیاد حذف می‌شوند؛ برای معنی کردن، اول جای خالی را پر کن.",
                    visualDiagramText = "",
                    memoryTrick = "لفظی ← قبلاً گفته شده؛ معنایی ← از معنی فهمیده می‌شود."
                )
        ),
        goldenFormulas = listOf(
            "مرکب = پایه + پیرو",
            "وابسته‌ساز: که، اگر، چون، تا…",
            "هم‌پایه‌ساز: و، اما، ولی، یا"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "«وقتی رسیدم، باران گرفت» ساده است یا مرکب؟",
                    stepByStepSolution = "مرکب؛ پیرو: وقتی رسیدم؛ پایه: باران گرفت.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«خسته بودم اما رفتم» جملهٔ مرکب است؟",
                    stepByStepSolution = "نه؛ «اما» هم‌پایه‌ساز است: دو جملهٔ ساده.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «همهٔ حضار تصدیق کردند که تخلصی بس بجاست» (فارسی ۳ درس ۱۶) پایه و پیرو را بنویس.",
                    stepByStepSolution = "پایه: همهٔ حضار تصدیق کردند؛ پیرو: تخلصی بس بجاست؛ پیوند وابسته‌ساز: که. (کتاب، ص ۱۴۳)",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«و» در «کتاب و دفتر» چه نوعی است؟",
                    stepByStepSolution = "عطف.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«و» در «آمد و نشست» چه نوعی است؟",
                    stepByStepSolution = "ربط.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «من چای خوردم و او قهوه» چه حذفی هست؟",
                    stepByStepSolution = "حذف لفظی فعل «خورد».",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «شب بخیر» چه حذفی هست؟",
                    stepByStepSolution = "حذف معنایی فعل (شب [شما] بخیر [باد]).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«اگر» و «ولی» هر کدام چه نوع پیوندی‌اند؟",
                    stepByStepSolution = "اگر: وابسته‌ساز؛ ولی: هم‌پایه‌ساز.",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کدام پیوند جملهٔ مرکب می‌سازد؟",
            options = listOf(
                "و",
                "چون",
                "ولی",
                "یا"
            ),
            correctIndex = 1,
            explanation = "«چون» وابسته‌ساز است. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 2,
        chapterTitle = "بخش ۲: جمله، گروه اسمی و ساخت واژه",
        sectionNumber = 12,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "«و، اما، ولی، یا» جملهٔ مرکب نمی‌سازند",
            "«که» گاهی حرف ربط است و گاهی ضمیر پرسشی"
        ),
        glossary = listOf(
                GlossaryItem("جملهٔ مرکب", "پایه + پیرو"),
                GlossaryItem("پایه", "جملهٔ اصلی"),
                GlossaryItem("پیرو", "جملهٔ وابسته"),
                GlossaryItem("حذف لفظی", "حذف به قرینهٔ کلمهٔ گفته‌شده"),
                GlossaryItem("حذف معنایی", "حذفی که از معنی فهمیده می‌شود")
        )
    )

    private fun l13() = ZeroLesson(
        id = "far0-13",
        subjectId = "farsi",
        orderIndex = 13,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۳",
        title = "پایه از صفر ۱۳: خواندن متن ادبی از صفر — بیت، مصراع، شیوهٔ بلاغی و سه قلمرو",
        subtitle = "بیت و مصراع چیست؛ نثر و نظم؛ شیوهٔ بلاغی (جابه‌جایی کلمه‌ها) و برگرداندن به شیوهٔ عادی؛ قلمرو زبانی، ادبی و فکری یعنی چه؛ روش معنی کردن بیت در ۵ قدم.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "همهٔ کارگاه‌های کتاب‌های فارسی با «قلمرو زبانی، ادبی، فکری» تقسیم شده‌اند؛ این درس می‌گوید هر کدام دقیقاً چه چیزی را می‌پرسد.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "نثر، نظم، شعر",
                    simpleExplanation = "• «نثر»: نوشتهٔ معمولی، بدون وزن (مثل همین جمله‌ها).\n• «نظم»: سخنی که «وزن» (آهنگ منظم) و معمولاً «قافیه» دارد.\n• «شعر»: نظمی که خیال و احساس هم دارد (همهٔ نظم‌ها لزوماً شعر نیستند).",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "مصراع و بیت",
                    simpleExplanation = "• هر سطرِ شعرِ کلاسیک یک «مصراع» است. دو مصراع کنار هم یک «بیت»:\n «توانا بود هر که دانا بود» (مصراع اول) / «ز دانش دل پیر برنا بود» (مصراع دوم).\n• در کتاب، مصراع اول سمت راست و مصراع دوم سمت چپ چاپ می‌شود.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "شیوهٔ بلاغی و عادی",
                    simpleExplanation = "• در نثر امروز ترتیب معمول: نهاد ← مفعول/متمم/مسند ← فعل («شیوهٔ عادی»).\n• شاعر برای وزن و زیبایی ترتیب را به هم می‌زند؛ به این «شیوهٔ بلاغی» می‌گویند: «نه گردد مرا دل، نه روشن روان» = دلم [آسوده] نمی‌شود و روانم روشن نمی‌شود.\n• برای معنی کردن، بیت را به شیوهٔ عادی برگردان.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 4,
                    title = "سه قلمرو",
                    simpleExplanation = "• «قلمرو» یعنی حوزه یا زاویهٔ نگاه. کتاب هر متن را از سه زاویه بررسی می‌کند:\n ۱. «قلمرو زبانی»: خودِ کلمه‌ها و دستور: معنی واژه، املا، نقش کلمه، زمان فعل، حذف، ساخت واژه.\n ۲. «قلمرو ادبی»: زیبایی‌ها: آرایه‌ها (تشبیه، استعاره، کنایه…)، وزن، قافیه، قالب، لحن.\n ۳. «قلمرو فکری»: معنی و پیام: معنی بیت به نثر، مفهوم، مقایسه با بیت‌های هم‌مفهوم.",
                    visualDiagramText = "قلمرو | چه می‌پرسد؟ | مثال پرسش\nزبانی | کلمه و دستور | معنی «قربت»؟ نقش «ـم»؟\nادبی | زیبایی و آرایه | تشبیه این بیت؟\nفکری | معنی و پیام | مفهوم بیت چیست؟",
                    memoryTrick = "زبانی = کلمه؛ ادبی = زیبایی؛ فکری = پیام."
                ),
                ZeroStep(
                    stepNumber = 5,
                    title = "معنی کردن بیت در ۵ قدم",
                    simpleExplanation = "۱. واژه‌های ناآشنا را از واژه‌نامه پیدا کن.\n۲. فعل(ها) را پیدا کن؛ هر فعل = یک جمله.\n۳. جای خالی (حذف) را پر کن.\n۴. کلمه‌ها را به ترتیب عادی بچین (نهاد … فعل).\n۵. معنی را با زبان امروز بنویس و آخر پیام اصلی را در یک جمله بگو (مفهوم).",
                    visualDiagramText = "",
                    memoryTrick = ""
                )
        ),
        goldenFormulas = listOf(
            "بیت = دو مصراع",
            "سه قلمرو: زبانی، ادبی، فکری",
            "شیوهٔ بلاغی ← شیوهٔ عادی"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "«توانا بود هر که دانا بود» چند مصراع است؟",
                    stepByStepSolution = "یک مصراع (نیمهٔ اول بیت).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "پرسش «معنی واژهٔ مزید چیست؟» مربوط به کدام قلمرو است؟",
                    stepByStepSolution = "قلمرو زبانی.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "پرسش «در این بیت تشبیه را پیدا کنید» مربوط به کدام قلمرو است؟",
                    stepByStepSolution = "قلمرو ادبی.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "پرسش «مفهوم کلی بیت چیست؟» مربوط به کدام قلمرو است؟",
                    stepByStepSolution = "قلمرو فکری.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«توانا بود هر که دانا بود» را به شیوهٔ عادی بنویس.",
                    stepByStepSolution = "هر کس دانا باشد، توانا است.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«ز دانش دل پیر برنا بود» را معنی کن.",
                    stepByStepSolution = "با دانش، دلِ پیر هم جوان می‌شود. (معنی ما)",
                    commonTrapAlert = "برنا = جوان."
                ),
                WorkedExample(
                    question = "فرق نظم و شعر چیست؟",
                    stepByStepSolution = "نظم فقط وزن و قافیه دارد؛ شعر علاوه بر آن خیال و احساس دارد.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«بباید زدن سنگ را بر سبوی» (فارسی ۳ درس ۱۲) را به شیوهٔ عادی برگردان.",
                    stepByStepSolution = "باید سنگ را بر سبو زد (باید آزمود).",
                    commonTrapAlert = "کنایه از آزمودن قطعی است. (تحلیل ما)"
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "«نقش دستوری ـِ ش در کتابش» را کدام قلمرو می‌پرسد؟",
            options = listOf(
                "زبانی",
                "ادبی",
                "فکری",
                "هیچ‌کدام"
            ),
            correctIndex = 0,
            explanation = "نقش کلمه = دستور = قلمرو زبانی. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 3,
        chapterTitle = "بخش ۳: خواندن متن ادبی",
        sectionNumber = 13,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "مصراع ≠ بیت",
            "معنی (لفظ به لفظ) ≠ مفهوم (پیام کلی)"
        ),
        glossary = listOf(
                GlossaryItem("مصراع", "نیم‌بیت"),
                GlossaryItem("بیت", "دو مصراع"),
                GlossaryItem("قلمرو", "حوزه/زاویهٔ بررسی"),
                GlossaryItem("شیوهٔ بلاغی", "چینش ادبیِ جابه‌جاشده"),
                GlossaryItem("مفهوم", "پیام کلی")
        )
    )

    private fun l14() = ZeroLesson(
        id = "far0-14",
        subjectId = "farsi",
        orderIndex = 14,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۴",
        title = "پایه از صفر ۱۴: آرایه چیست؟ تشبیه از صفر",
        subtitle = "آرایه = زیبایی سخن؛ تشبیه = مانند کردن چیزی به چیزی؛ چهار رکن (مشبه، مشبه‌به، ادات، وجه‌شبه)؛ اضافهٔ تشبیهی؛ با مثال‌های روزمره.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "تشبیه پایهٔ استعاره، اضافهٔ تشبیهی و بیشتر تست‌های آرایه است.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "آرایه چیست؟",
                    simpleExplanation = "• «آرایه» یعنی هر ترفندی که سخن را زیباتر و اثرگذارتر کند؛ مثل آرایش برای چهره.\n• دو دسته: آرایه‌های معنایی (بیانی و معنوی: تشبیه، استعاره، مجاز، کنایه…) و آرایه‌های لفظی (بازی با صداها: واج‌آرایی، جناس، سجع…).",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "تشبیه با یک جملهٔ روزمره",
                    simpleExplanation = "• «چشمانش مثل ستاره می‌درخشد.»\n ـ چه چیزی را مانند کرده‌ایم؟ چشمانش ← «مشبه» (چیزی که مانند می‌شود).\n ـ به چه چیزی؟ ستاره ← «مشبه‌به» (چیزی که به آن مانند می‌کنیم؛ معمولاً قوی‌تر در آن ویژگی).\n ـ با چه کلمه‌ای؟ مثل ← «ادات تشبیه» (مثل، مانند، چون، همچون، گویی، به‌سان).\n ـ در چه چیزی شبیه‌اند؟ درخشیدن ← «وجه‌شبه».",
                    visualDiagramText = "رکن | در «چشمانش مثل ستاره می‌درخشد»\nمشبه | چشمانش\nمشبه‌به | ستاره\nادات | مثل\nوجه‌شبه | درخشیدن",
                    memoryTrick = "مشبه + ادات + مشبه‌به + وجه‌شبه."
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "دو رکن اصلی",
                    simpleExplanation = "• مشبه و مشبه‌به همیشه باید باشند (تشبیه بدون آن‌ها نیست). ادات و وجه‌شبه را می‌شود حذف کرد: «او شیر است» = تشبیه (او مثل شیر شجاع است).\n• تشبیهی که ادات و وجه‌شبه ندارد «تشبیه بلیغ» نام دارد (در فنون ۲ می‌خوانی).",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 4,
                    title = "اضافهٔ تشبیهی",
                    simpleExplanation = "• گاهی مشبه و مشبه‌به با کسره کنار هم می‌آیند: «درختِ دوستی» = دوستی مثل درخت است. به این «اضافهٔ تشبیهی» می‌گویند.\n• آزمون: جای کسره «مثل» بگذار و جابه‌جا کن: «دوستی مثل درخت» ✓.\n• مثال‌های کتاب: «باران رحمت»، «خوان نعمت» (فارسی ۳ درس ۱).",
                    visualDiagramText = "",
                    memoryTrick = "کسره را با «مثل» عوض کن؛ معنی داد = اضافهٔ تشبیهی."
                )
        ),
        goldenFormulas = listOf(
            "تشبیه = مشبه + مشبه‌به (+ ادات + وجه‌شبه)",
            "اضافهٔ تشبیهی: درختِ دوستی"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "در «علی مانند کوه استوار است» ارکان را بنویس.",
                    stepByStepSolution = "مشبه: علی؛ مشبه‌به: کوه؛ ادات: مانند؛ وجه‌شبه: استوار.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«صورتش چون ماه است» وجه‌شبه دارد؟",
                    stepByStepSolution = "وجه‌شبه نیامده (زیبایی/درخشندگی فهمیده می‌شود).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«او شیر است» تشبیه است؟",
                    stepByStepSolution = "بله؛ تشبیه بلیغ (ادات و وجه‌شبه ندارد).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«کتابِ علی» اضافهٔ تشبیهی است؟",
                    stepByStepSolution = "نه؛ «علی مثل کتاب» بی‌معنی است ← اضافهٔ ملکی.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«بارانِ رحمت» چه نوع ترکیبی است؟",
                    stepByStepSolution = "اضافهٔ تشبیهی (رحمت مثل باران). کتاب فارسی ۳، درس ۱.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «اشکش همچون باران فرو ریخت» ادات کدام است؟",
                    stepByStepSolution = "همچون.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«دریای علم» را توضیح بده.",
                    stepByStepSolution = "اضافهٔ تشبیهی: علم مثل دریا (فراوان و عمیق).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "کدام رکن تشبیه نباید حذف شود؟",
                    stepByStepSolution = "مشبه و مشبه‌به.",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "در «قلب او مثل سنگ سخت است» مشبه‌به کدام است؟",
            options = listOf(
                "قلب",
                "مثل",
                "سخت",
                "سنگ"
            ),
            correctIndex = 3,
            explanation = "قلب را به سنگ مانند کرده‌ایم ← سنگ مشبه‌به. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 4,
        chapterTitle = "بخش ۴: آرایه‌ها از صفر",
        sectionNumber = 14,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "هر «چون» ادات تشبیه نیست (چون = زیرا، چون = وقتی که)",
            "هر ترکیب اضافی تشبیهی نیست: آزمون «مثل» را بزن"
        ),
        glossary = listOf(
                GlossaryItem("آرایه", "زیبایی سخن"),
                GlossaryItem("تشبیه", "مانند کردن"),
                GlossaryItem("مشبه", "چیزی که مانند می‌شود"),
                GlossaryItem("مشبه‌به", "چیزی که به آن مانند می‌کنیم"),
                GlossaryItem("وجه‌شبه", "ویژگی مشترک"),
                GlossaryItem("ادات", "مثل، مانند، چون…")
        )
    )

    private fun l15() = ZeroLesson(
        id = "far0-15",
        subjectId = "farsi",
        orderIndex = 15,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۴",
        title = "پایه از صفر ۱۵: استعاره و تشخیص از صفر — تشبیهی که نصفش پنهان است",
        subtitle = "استعاره = تشبیهی که فقط یک طرفش آمده؛ استعارهٔ مصرّحه (فقط مشبه‌به) و مکنیه (فقط مشبه + ویژگیِ مشبه‌به)؛ تشخیص = جان‌بخشی؛ اضافهٔ استعاری.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "استعاره پرتکرارترین و گیج‌کننده‌ترین آرایهٔ کنکور است؛ اگر تشبیه را بلدی، استعاره فقط «تشبیهِ کوتاه‌شده» است.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "از تشبیه به استعاره",
                    simpleExplanation = "• تشبیه: «یار من مثل سرو است.» (هر دو طرف هست.)\n• حالا فقط بگو: «سروِ من آمد.» ← منظور یار است، ولی فقط «سرو» (مشبه‌به) آمده. این «استعاره» است: تشبیهی که یکی از دو طرفش پنهان شده.",
                    visualDiagramText = "",
                    memoryTrick = "استعاره = تشبیه − یک طرف."
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "استعارهٔ مصرّحه (آشکار)",
                    simpleExplanation = "• فقط «مشبه‌به» می‌آید و منظور «مشبه» است: «نرگس» به‌جای چشم، «لعل» به‌جای لب، «سرو» به‌جای قدِ یار، «گل» به‌جای چهره.\n• آزمون: بپرس «منظور واقعاً همین گل است یا چیز دیگری را گل نامیده؟»",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "استعارهٔ مکنیه (پنهان) و تشخیص",
                    simpleExplanation = "• فقط «مشبه» می‌آید و یکی از ویژگی‌های مشبه‌به به آن داده می‌شود: «دستِ روزگار» ← روزگار را به انسانی مانند کرده که دست دارد؛ «انسان» نیامده، فقط «دست»ش آمده.\n• اگر آن مشبه‌بهِ پنهان «انسان» باشد، به آن «تشخیص» (جان‌بخشی، شخصیت دادن) می‌گوییم: «باد گفت…»، «گل خندید»، «ای باد صبا!» (صدا زدن غیرانسان).\n• «اضافهٔ استعاری»: ترکیبی مثل «دستِ روزگار»، «گوشِ هوش»؛ آزمون «مثل» این‌جا جواب نمی‌دهد (روزگار مثل دست ✗).",
                    visualDiagramText = "نوع | چه می‌آید؟ | مثال\nمصرّحه | فقط مشبه‌به | نرگس (= چشم)\nمکنیه | مشبه + ویژگیِ مشبه‌به | دستِ روزگار\nتشخیص | مکنیه با مشبه‌بهِ انسان | گل خندید",
                    memoryTrick = "«مثل» جواب داد = تشبیهی؛ نداد ولی جان داد = استعاری."
                )
        ),
        goldenFormulas = listOf(
            "مصرحه: فقط مشبه‌به",
            "مکنیه: مشبه + لوازم مشبه‌به",
            "تشخیص = انسان‌انگاری"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "در «گل خندید» چه آرایه‌ای هست؟",
                    stepByStepSolution = "تشخیص (استعارهٔ مکنیه): خندیدن کار انسان است.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«نرگس مست» به‌جای چشم یار، چه آرایه‌ای است؟",
                    stepByStepSolution = "استعارهٔ مصرحه (نرگس = چشم).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«دستِ روزگار» چه ترکیبی است؟",
                    stepByStepSolution = "اضافهٔ استعاری (روزگار مثل انسانی که دست دارد).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«درختِ دوستی» اضافهٔ تشبیهی است یا استعاری؟",
                    stepByStepSolution = "تشبیهی (دوستی مثل درخت ✓).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «ای باد صبا! پیغامم را ببر» چه آرایه‌ای هست؟",
                    stepByStepSolution = "تشخیص (صدا زدن و پیغام دادن به باد).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«فرّاش باد صبا را گفته تا فرش زمردین بگسترد» (فارسی ۳ درس ۱) تشخیص دارد؟",
                    stepByStepSolution = "بله؛ باد صبا مثل فرّاشی است که فرمان می‌برد و فرش پهن می‌کند. (تحلیل ما)",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«لعل» به‌جای لب چه آرایه‌ای است؟",
                    stepByStepSolution = "استعارهٔ مصرحه.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "فرق استعارهٔ مکنیه و تشخیص چیست؟",
                    stepByStepSolution = "هر تشخیص مکنیه است، ولی هر مکنیه تشخیص نیست (مثلاً «پای عقل» اگر عقل به حیوان مانند شود).",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "در «سروِ من آمد» (منظور: یار بلندقامت)، «سرو» کدام آرایه است؟",
            options = listOf(
                "تشبیه",
                "تشخیص",
                "استعارهٔ مصرحه",
                "کنایه"
            ),
            correctIndex = 2,
            explanation = "فقط مشبه‌به (سرو) آمده و منظور یار است ← استعارهٔ مصرحه. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 4,
        chapterTitle = "بخش ۴: آرایه‌ها از صفر",
        sectionNumber = 15,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "تشخیص فقط وقتی است که مشبه‌بهِ پنهان «انسان» باشد",
            "اضافهٔ تشبیهی ↔ اضافهٔ استعاری: آزمون «مثل»"
        ),
        glossary = listOf(
                GlossaryItem("استعاره", "تشبیهی با یک طرف"),
                GlossaryItem("مصرحه", "فقط مشبه‌به آمده"),
                GlossaryItem("مکنیه", "فقط مشبه آمده"),
                GlossaryItem("تشخیص", "جان‌بخشی به غیرانسان")
        )
    )

    private fun l16() = ZeroLesson(
        id = "far0-16",
        subjectId = "farsi",
        orderIndex = 16,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۴",
        title = "پایه از صفر ۱۶: مجاز و کنایه از صفر",
        subtitle = "مجاز = به کار بردن کلمه در معنای غیرواقعی‌اش به‌خاطر یک پیوند (نه شباهت): «سر» به‌جای فکر، «جهان» به‌جای مردم؛ کنایه = جمله‌ای که معنی ظاهری‌اش منظور نیست: «دست‌ودل‌باز».",
        estimatedMinutes = 20,
        whyStudentsStruggle = "مجاز را با استعاره و کنایه را با استعاره قاطی می‌کنند. فرق‌ها را با مثال روزمره یاد بگیر.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "مجاز",
                    simpleExplanation = "• گاهی کلمه را در معنای واقعی‌اش به کار نمی‌بریم، ولی پیوندی (غیر از شباهت) آن دو را به هم وصل می‌کند:\n ـ «کلاس خندید» ← منظور: دانش‌آموزانِ کلاس (جا به‌جای آدم‌های آن جا).\n ـ «سر داری؟» = فکر داری؟ (عضو به‌جای کارش).\n ـ «دو لقمه نان خوردم» ← نان به‌جای غذا (جزء به‌جای کل).\n ـ «ایران به پا خاست» ← مردم ایران.\n• فرقش با استعاره: در استعاره پیوند «شباهت» است؛ در مجاز پیوند دیگری (جا/آدم، جزء/کل، عضو/کار، ابزار/کار).",
                    visualDiagramText = "پیوند | مثال | منظور\nجا ← اهل آن | کلاس خندید | دانش‌آموزان\nجزء ← کل | نان | غذا\nعضو ← کارش | زبان | سخن\nابزار ← کار | قلم | نوشتن",
                    memoryTrick = "مجاز = پیوندِ غیر از شباهت."
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "کنایه",
                    simpleExplanation = "• «کنایه» عبارتی است که معنای ظاهری‌اش ممکن است، ولی منظور معنای دیگری است:\n ـ «دستش باز است» ← بخشنده است.\n ـ «چشمش آب نمی‌خورد» ← امیدی ندارد.\n ـ «سنگ را بر سبو زدن» ← آزمودن قطعی (فارسی ۳ درس ۱۲).\n ـ «پشت دست داغ کردن» ← توبه کردن، عهد بستن که دیگر تکرار نکند (فارسی ۳ درس ۱۶).\n• آزمون: معنای ظاهری را تصور کن؛ اگر ممکن ولی «منظور نیست» ← کنایه.",
                    visualDiagramText = "",
                    memoryTrick = "کنایه = حرف ظاهر، منظور پنهان."
                )
        ),
        goldenFormulas = listOf(
            "مجاز: پیوند غیر شباهت",
            "کنایه: ظاهر ممکن، منظور دیگر"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "«مدرسه تعطیل شد و مدرسه شاد شد» در «مدرسه» دوم چه آرایه‌ای است؟",
                    stepByStepSolution = "مجاز (مدرسه به‌جای دانش‌آموزان).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«زبان» در «زبانش تند است» یعنی چه و چه آرایه‌ای است؟",
                    stepByStepSolution = "سخن؛ مجاز (عضو به‌جای کارش).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«دست کسی را گرفتن» به معنی کمک کردن چیست؟",
                    stepByStepSolution = "کنایه.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«سماق مکیدن» (فارسی ۳ درس ۱۶) کنایه از چیست؟",
                    stepByStepSolution = "بی‌نصیب ماندن، محروم ماندن. (تحلیل ما)",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«سرِ سفره نشستیم» ← «سفره» چه آرایه‌ای دارد؟",
                    stepByStepSolution = "مجاز (سفره به‌جای غذا/مجلس غذا).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«گوشش بدهکار نیست» چیست؟",
                    stepByStepSolution = "کنایه از گوش ندادن به حرف.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "فرق «نرگس» (به‌جای چشم) با «کلاس» (به‌جای دانش‌آموزان) چیست؟",
                    stepByStepSolution = "نرگس: استعاره (شباهت)؛ کلاس: مجاز (جا به‌جای اهل آن).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«چند مرده حلاج بودن» (فارسی ۳ درس ۱۶) کنایه از چیست؟",
                    stepByStepSolution = "چه اندازه توانا و کاردان بودن. (تحلیل ما)",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "«شهر به خواب رفت» (یعنی مردم شهر)، کدام آرایه دارد؟",
            options = listOf(
                "تشبیه",
                "مجاز",
                "کنایه",
                "جناس"
            ),
            correctIndex = 1,
            explanation = "شهر به‌جای مردم شهر (جا به‌جای اهل) ← مجاز. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 4,
        chapterTitle = "بخش ۴: آرایه‌ها از صفر",
        sectionNumber = 16,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "مجاز ≠ استعاره: در مجاز شباهتی در کار نیست",
            "کنایه معمولاً یک عبارت/جمله است، نه یک کلمه"
        ),
        glossary = listOf(
                GlossaryItem("مجاز", "کلمه در معنای غیرواقعی با پیوند غیرشباهت"),
                GlossaryItem("کنایه", "عبارتی با منظورِ غیر از ظاهر")
        )
    )

    private fun l17() = ZeroLesson(
        id = "far0-17",
        subjectId = "farsi",
        orderIndex = 17,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۴",
        title = "پایه از صفر ۱۷: آرایه‌های پرکاربرد دیگر از صفر — واج‌آرایی، جناس، سجع، تضاد، مراعات نظیر، تلمیح، اغراق، حس‌آمیزی، متناقض‌نما، ایهام",
        subtitle = "تعریف یک‌خطی، آزمون تشخیص و دو مثال برای هر آرایهٔ پرتکرار کتاب‌های فارسی و فنون.",
        estimatedMinutes = 30,
        whyStudentsStruggle = "این آرایه‌ها در هر سه کتاب فارسی بی‌مقدمه به کار می‌روند؛ این‌جا هر کدام با زبان ساده تعریف شده است.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "آرایه‌های لفظی (بازی با صدا)",
                    simpleExplanation = "• «واج‌آرایی»: تکرار یک صدا (واج) در بیت برای آهنگ: «خیزید و خز آرید که هنگام خزان است» (تکرار «خ» و «ز»).\n• «تکرار»: آوردن یک کلمه چند بار.\n• «جناس»: دو کلمه که شکلشان شبیه و معنی‌شان فرق دارد: «گُل/گِل»، «دار/دیر»، «یار/بار».\n• «سجع»: کلمه‌های آخر دو جملهٔ نثر که هم‌صدا (و گاهی هم‌وزن) تمام می‌شوند: «قربت/نعمت»، «حیات/ذات» (گلستان).",
                    visualDiagramText = "آرایه | آزمون\nواج‌آرایی | صدایی چند بار تکرار شده؟\nجناس | دو کلمهٔ شبیه با معنی متفاوت؟\nسجع | آخر جمله‌های نثر هم‌صدا؟",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "آرایه‌های معنوی (بازی با معنی)",
                    simpleExplanation = "• «تضاد» (طباق): آوردن دو کلمهٔ ضد: روز/شب، مست/هشیار.\n• «مراعات نظیر» (تناسب): آوردن کلمه‌هایی از یک خانواده: گل، بلبل، باغ، بهار.\n• «تلمیح»: اشاره به داستان، آیه، حدیث یا رویدادی معروف: «آتش ابراهیم» (گلستان شدن آتش).\n• «اغراق»: بزرگ‌نمایی باورنکردنی: «همی خاک نعلش برآمد به ماه» (شاهنامه).\n• «حس‌آمیزی»: آمیختن دو حس: «صدای گرم» (شنیدن + لامسه)، «بوی خوش خبر».\n• «متناقض‌نما» (پارادوکس): دو چیز به‌ظاهر ناسازگار در یک تصویر: «فریاد بی‌صدا»، «زنده‌ای مرده».\n• «ایهام»: کلمه‌ای که هم‌زمان دو معنی دارد و هر دو در بیت جا دارند.\n• «لف و نشر»: اول چند چیز را می‌آوری (لف) و بعد ویژگی هر کدام را (نشر).",
                    visualDiagramText = "",
                    memoryTrick = "تضاد ← ضدها؛ تناسب ← هم‌خانواده‌ها."
                )
        ),
        goldenFormulas = listOf(
            "لفظی: واج‌آرایی، تکرار، جناس، سجع",
            "معنوی: تضاد، تناسب، تلمیح، اغراق، حس‌آمیزی، متناقض‌نما، ایهام، لف و نشر"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "در «روز و شب» چه آرایه‌ای هست؟",
                    stepByStepSolution = "تضاد.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «گل و بلبل و بهار» چه آرایه‌ای هست؟",
                    stepByStepSolution = "مراعات نظیر.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«گُل» و «گِل» در یک بیت چه آرایه‌ای می‌سازند؟",
                    stepByStepSolution = "جناس.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«منت خدای را عزّ و جلّ که طاعتش موجب قربت است و به شکر اندرش مزید نعمت» سجع را نشان بده.",
                    stepByStepSolution = "قربت / نعمت. (فارسی ۳ درس ۱)",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«صدای گرم» چه آرایه‌ای است؟",
                    stepByStepSolution = "حس‌آمیزی.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«همی خاک نعلش برآمد به ماه» چه آرایه‌ای دارد؟",
                    stepByStepSolution = "اغراق (فارسی ۳ درس ۱۲). (تحلیل ما)",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«هر که نمرودی است، گو می‌ترس از آن / آتش ابراهیم را نبود زیان» چه آرایه‌ای دارد؟",
                    stepByStepSolution = "تلمیح به داستان ابراهیم و نمرود. (کتاب فارسی ۳، کارگاه درس ۱۲)",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«فریاد خاموش» چه آرایه‌ای است؟",
                    stepByStepSolution = "متناقض‌نما (پارادوکس).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «خیزید و خز آرید» چه آرایه‌ای هست؟",
                    stepByStepSolution = "واج‌آرایی (تکرار خ و ز).",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "«بوی خوش بهار را شنیدم» چه آرایه‌ای دارد؟",
            options = listOf(
                "حس‌آمیزی",
                "تضاد",
                "جناس",
                "سجع"
            ),
            correctIndex = 0,
            explanation = "بو با حسِ شنیدن آمیخته شده ← حس‌آمیزی. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 4,
        chapterTitle = "بخش ۴: آرایه‌ها از صفر",
        sectionNumber = 17,
        sectionType = SectionType.LESSON,
        keyPoints = emptyList(),
        examTraps = listOf(
            "سجع مال نثر است؛ در شعر به هم‌صدایی آخر مصراع «قافیه» می‌گویند",
            "تضاد (دو ضد) ≠ متناقض‌نما (دو ضدِ یکی‌شده در یک تصویر)"
        ),
        glossary = listOf(
                GlossaryItem("واج‌آرایی", "تکرار یک صدا"),
                GlossaryItem("جناس", "شباهت لفظ، تفاوت معنی"),
                GlossaryItem("سجع", "هم‌صدایی پایان جمله‌های نثر"),
                GlossaryItem("تلمیح", "اشاره به داستان/آیه"),
                GlossaryItem("حس‌آمیزی", "آمیختن دو حس"),
                GlossaryItem("متناقض‌نما", "پارادوکس")
        )
    )

    private fun l18() = ZeroLesson(
        id = "far0-18",
        subjectId = "farsi",
        orderIndex = 18,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۵",
        title = "پایه از صفر ۱۸: عروض ۱: هجا چیست؟ کوتاه، بلند، کشیده — با دست زدن",
        subtitle = "عروض یعنی دانش وزن شعر. قدم اول: شمردن هجاها و شناختن سه نوع هجا (کوتاه U، بلند —، کشیده — U) با مثال‌های یک‌کلمه‌ای.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "هر چیزی در عروض (تقطیع، وزن، رکن، اختیارات) روی شناخت هجای کوتاه و بلند ساخته شده است. اگر این‌جا محکم شود، بقیه آسان است.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "عروض و وزن یعنی چه؟",
                    simpleExplanation = "• شعر وقتی خوانده می‌شود، یک «ریتم» دارد؛ مثل وقتی با دست روی میز ضرب می‌گیری: تَق تَق تااق تااق.\n• این ریتم از کنار هم آمدن تکه‌های «کوتاه» و «بلند» صدا ساخته می‌شود. به این ریتم منظم «وزن» می‌گویند و به دانشی که وزن را بررسی می‌کند «عروض».",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "یادآوری: هجا",
                    simpleExplanation = "• «هجا» تکه‌ای از کلمه است که با یک بار باز شدن دهان گفته می‌شود و دقیقاً یک «مصوت» دارد (مصوت: َ ِ ُ ا ی و).\n• «صامت» همهٔ حرف‌های دیگرند (ب، پ، ت، د، ر، س…).\n• هر هجای فارسی با یک صامت شروع می‌شود.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "سه نوع هجا",
                    simpleExplanation = "۱. هجای «کوتاه» (نشانه: U): یک صامت + یک مصوت کوتاه (َ ِ ُ): «بِ»، «کِ»، «نَ»، «تُ». مثل یک ضربهٔ کوتاه «تَق».\n۲. هجای «بلند» (نشانه: —): یا صامت + مصوت بلند («با»، «بی»، «بو»)، یا صامت + مصوت کوتاه + صامت («دَر»، «سَر»، «گُل»). مثل «تااق».\n۳. هجای «کشیده» (نشانه: — U): یک صامت بیشتر از هجای بلند: «دَست»، «کار»، «دوست»، «سیب». در عروض آن را یک بلند + یک کوتاه حساب می‌کنیم.",
                    visualDiagramText = "نوع | ساخت | مثال | نشانه\nکوتاه | صامت + مصوت کوتاه | بِ، کِ، نَ | U\nبلند | صامت + مصوت بلند | با، بی، بو | —\nبلند | صامت + مصوت کوتاه + صامت | دَر، گُل | —\nکشیده | بلند + یک صامت | دست، کار | — U",
                    memoryTrick = "کوتاه = تَق (U)؛ بلند = تااق (—)؛ کشیده = تااق‌تَ (— U)."
                ),
                ZeroStep(
                    stepNumber = 4,
                    title = "تمرین با دست",
                    simpleExplanation = "• «کِتاب» ← کِ (U) + تاب (کشیده: — U) ← U — U.\n• «باران» ← با (—) + ران (—؛ مصوت بلند پیش از «نْ» کوتاه حساب می‌شود، پس «ران» کشیده نیست) ← — —.\n• «دل» ← یک هجای بلند (—).\n• «مَدرسه» ← مَد (—) + رِ (U) + سه (U) ← — U U. (در «سه»، «ه» صدای کسره/فتحه دارد ← کوتاه.)\n• قاعدهٔ مهم: آخرین هجای هر مصراع همیشه «بلند» حساب می‌شود (هر نوعی باشد).",
                    visualDiagramText = "",
                    memoryTrick = ""
                )
        ),
        goldenFormulas = listOf(
            "U = صامت + مصوت کوتاه",
            "— = صامت + مصوت بلند یا صامت + مصوت کوتاه + صامت",
            "کشیده = — U"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "«گُل» چه هجایی است؟",
                    stepByStepSolution = "بلند (—): گ + ُ + ل.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«بِ» در «بِرو» چه هجایی است؟",
                    stepByStepSolution = "کوتاه (U).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«کار» چه هجایی است؟",
                    stepByStepSolution = "کشیده (— U): ک + ا + ر.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«باد» را علامت بگذار.",
                    stepByStepSolution = "کشیده (— U).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«سَرو» را علامت بگذار.",
                    stepByStepSolution = "کشیده (— U): س + َ + ر + و.",
                    commonTrapAlert = "«و» این‌جا صامت است."
                ),
                WorkedExample(
                    question = "«پِدَر» را هجا کن و علامت بگذار.",
                    stepByStepSolution = "پِ (U) + دَر (—) ← U —.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«آسمان» را هجا کن و علامت بگذار.",
                    stepByStepSolution = "آ (—) + سِ (U) + مان (—؛ مصوت بلند پیش از «نْ» کوتاه حساب می‌شود) ← — U —.",
                    commonTrapAlert = "«آ» با همزه (صامت) + مصوت بلند ا = بلند."
                ),
                WorkedExample(
                    question = "«تو» (ضمیر) چه هجایی است؟",
                    stepByStepSolution = "کوتاه (U)؛ «و» در «تو، دو، چو» صدای ـُ کوتاه دارد.",
                    commonTrapAlert = "این یک استثنای مهم کتاب است."
                ),
                WorkedExample(
                    question = "«دوست» را علامت بگذار.",
                    stepByStepSolution = "کشیده (— U): د + و(مصوت بلند) + س + ت ← در عروض — U.",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "«دَر» چه هجایی است؟",
            options = listOf(
                "کوتاه",
                "کشیده",
                "هیچ‌کدام",
                "بلند"
            ),
            correctIndex = 3,
            explanation = "صامت + مصوت کوتاه + صامت = بلند (—). (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 5,
        chapterTitle = "بخش ۵: شعر و وزن از صفر",
        sectionNumber = 18,
        sectionType = SectionType.LESSON,
        keyPoints = listOf(
            "پایه‌های لازم: پایه از صفر ۱ (صامت، مصوت، هجا)."
        ),
        examTraps = listOf(
            "«تو، دو، چو» با اینکه «و» دارند، هجای کوتاه‌اند",
            "هجای کشیده = یک بلند + یک کوتاه (— U)",
            "آخرین هجای مصراع همیشه بلند حساب می‌شود"
        ),
        glossary = listOf(
                GlossaryItem("عروض", "دانش وزن شعر"),
                GlossaryItem("وزن", "ریتم منظم کوتاه و بلند"),
                GlossaryItem("هجای کوتاه", "U"),
                GlossaryItem("هجای بلند", "—"),
                GlossaryItem("هجای کشیده", "— U")
        )
    )

    private fun l19() = ZeroLesson(
        id = "far0-19",
        subjectId = "farsi",
        orderIndex = 19,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۵",
        title = "پایه از صفر ۱۹: عروض ۲: خط عروضی — آنچه «شنیده» می‌شود را بنویس",
        subtitle = "در عروض، شعر را همان‌طور که خوانده می‌شود می‌نویسیم: حرفی که خوانده نمی‌شود حذف، صدایی که خوانده می‌شود ولی نوشته نشده اضافه؛ با هفت قاعدهٔ ساده.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "بیشتر اشتباه‌های تقطیع از نوشتن «املایی» به‌جای «شنیداری» است. «خواهر» را باید «خاهر» دید.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "قاعدهٔ طلایی",
                    simpleExplanation = "• گوش مهم است نه چشم: هر چه «خوانده» می‌شود نوشته می‌شود؛ هر چه «خوانده نمی‌شود» حذف می‌شود.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "هفت قاعده",
                    simpleExplanation = "۱. «و»ی ناخوانا (معدوله) حذف: خواهر ← خاهر؛ خویش ← خیش.\n۲. «ه» ناخوانا (آخر کلمه که صدای فتحه/کسره می‌دهد) ← فقط مصوت کوتاه: خانه ← خانَ؛ نامه ← نامَ.\n۳. تشدید ← دو حرف: بچّه ← بچچَ؛ تکیّه ← تکیْیَ.\n۴. تنوین ← «ن»: حتماً ← حتمن.\n۵. حرکت‌ها (َ ِ ُ) که نوشته نشده‌اند ولی خوانده می‌شوند ← بنویس: گلِ سرخ (کسرهٔ اضافه).\n۶. «تو، دو، چو» ← مصوت کوتاه ـُ.\n۷. «ی» میانجی در «خانه‌ی» یا «ـهٔ» ← صدای «یِ» نوشته می‌شود: خانهٔ من ← خا/نِ/یِ/من.",
                    visualDiagramText = "نوشتار عادی | خط عروضی\nخواهر | خاهر\nخانه | خانَ\nحتماً | حتمن\nبچه | بچچَ\nگل سرخ | گُلِ سُرخ",
                    memoryTrick = "خوانده شد ← بنویس؛ خوانده نشد ← حذف."
                )
        ),
        goldenFormulas = listOf(
            "و معدوله حذف",
            "ه ناخوانا ← مصوت کوتاه",
            "تشدید ← دو حرف",
            "تنوین ← ن"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "«خواب» را به خط عروضی بنویس.",
                    stepByStepSolution = "خاب.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«نامه» را به خط عروضی بنویس و هجا کن.",
                    stepByStepSolution = "نامَ ← نا (—) + مَ (U).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«مدرسه» را به خط عروضی بنویس.",
                    stepByStepSolution = "مدرسَ ← مد/ر/سَ (— U U).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«حتماً» را به خط عروضی بنویس.",
                    stepByStepSolution = "حتمن ← حت (—) + من (—).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«دلِ من» (با کسرهٔ اضافه) را هجا کن.",
                    stepByStepSolution = "دِ (U) + لِ (U) + من (—).",
                    commonTrapAlert = "کسرهٔ اضافه یک مصوت کوتاه است و هجای «لِ» می‌سازد."
                ),
                WorkedExample(
                    question = "«خویش» را به خط عروضی بنویس.",
                    stepByStepSolution = "خیش.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«تشنّه» را به خط عروضی بنویس.",
                    stepByStepSolution = "تشنَ (تشنه بدون تشدید است؛ فقط «ه» ← َ).",
                    commonTrapAlert = "دام: «تشنه» تشدید ندارد."
                ),
                WorkedExample(
                    question = "«بچّه» چند هجاست؟",
                    stepByStepSolution = "بچ/چَ ← دو هجا (— U).",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "خط عروضی «خواهر» کدام است؟",
            options = listOf(
                "خواهر",
                "خوهر",
                "خاهر",
                "خاهَر"
            ),
            correctIndex = 2,
            explanation = "و معدوله خوانده نمی‌شود ← خاهر. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 5,
        chapterTitle = "بخش ۵: شعر و وزن از صفر",
        sectionNumber = 19,
        sectionType = SectionType.LESSON,
        keyPoints = listOf(
            "پایه‌های لازم: عروض ۱ (هجا)."
        ),
        examTraps = listOf(
            "کسرهٔ اضافه را فراموش نکن؛ خودش هجا می‌سازد",
            "«ه» آخر «خانه» صامت نیست؛ مصوت کوتاه است"
        ),
        glossary = listOf(
                GlossaryItem("خط عروضی", "نوشتن شنیداری شعر"),
                GlossaryItem("و معدوله", "و ناخوانا در خواهر، خویش")
        )
    )

    private fun l20() = ZeroLesson(
        id = "far0-20",
        subjectId = "farsi",
        orderIndex = 20,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۵",
        title = "پایه از صفر ۲۰: عروض ۳: تقطیع گام‌به‌گام — از بیت تا ردیف U و —",
        subtitle = "تقطیع یعنی مصراع را به هجاها بشکنیم و زیر هر هجا U یا — بگذاریم؛ پنج گام با دو مصراع کامل کتاب‌ها.",
        estimatedMinutes = 30,
        whyStudentsStruggle = "تقطیع مهارت اصلی عروض کنکور است؛ این درس آن را به پنج حرکت کوچک تبدیل می‌کند.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "پنج گام",
                    simpleExplanation = "گام ۱: مصراع را بلند و آهسته، با آهنگش بخوان.\nگام ۲: به خط عروضی بنویس (عروض ۲).\nگام ۳: هجاها را با خط کج (/) جدا کن.\nگام ۴: زیر هر هجا U یا — بگذار؛ هجای کشیده را — U بنویس (مگر آخر مصراع که فقط —).\nگام ۵: ردیف علامت‌ها را چهارتا‌چهارتا (یا سه‌تا) دسته کن تا الگو را ببینی (عروض ۴).",
                    visualDiagramText = "",
                    memoryTrick = "بخوان ← بنویس ← بشکن ← علامت بزن ← دسته کن."
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "نمونهٔ ۱: «توانا بود هر که دانا بود»",
                    simpleExplanation = "• خط عروضی: تَوانا بُوَد هر کِ دانا بُوَد.\n• هجاها: تَ / وا / نا / بُ / وَد / هر / کِ / دا / نا / بُ / وَد\n• علامت‌ها: U — — | U — — | U — — | U —\n• «کِ» (که) کوتاه است؛ آخرین هجا «وَد» بلند.",
                    visualDiagramText = "هجا | تَ | وا | نا | بُ | وَد | هر | کِ | دا | نا | بُ | وَد\nعلامت | U | — | — | U | — | — | U | — | — | U | —",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "نمونهٔ ۲: «بشنو از نی چون حکایت می‌کند»",
                    simpleExplanation = "• هجاها: بِش / نُ / اَز / نی / چون / حِ / کا / یَت / می / کُ / نَد\n• علامت‌ها: — U — — | — U — — | — U —\n• «نُ» در «بشنو» مثل «تو» کوتاه است.",
                    visualDiagramText = "",
                    memoryTrick = ""
                )
        ),
        goldenFormulas = listOf(
            "تقطیع = هجا + علامت",
            "کشیده وسط مصراع = — U؛ آخر مصراع = —"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "«دل» در آخر مصراع چه علامتی می‌گیرد؟",
                    stepByStepSolution = "— (هجای آخر همیشه بلند).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«دانا» را تقطیع کن.",
                    stepByStepSolution = "دا (—) / نا (—) ← — —.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«حکایت» را تقطیع کن.",
                    stepByStepSolution = "حِ (U) / کا (—) / یَت (—) ← U — —.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«می‌کند» را تقطیع کن.",
                    stepByStepSolution = "می (—) / کُ (U) / نَد (—) ← — U —.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«توانا» را تقطیع کن.",
                    stepByStepSolution = "تَ (U) / وا (—) / نا (—) ← U — —.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«بشنو» را تقطیع کن.",
                    stepByStepSolution = "بِش (—) / نُ (U) ← — U.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «هر که دانا»، «که» چه علامتی دارد؟",
                    stepByStepSolution = "U (کِ: صامت + مصوت کوتاه).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«دست» وسط مصراع چه علامتی دارد؟",
                    stepByStepSolution = "— U (کشیده).",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "تقطیع «حکایت» کدام است؟",
            options = listOf(
                "— U —",
                "U — —",
                "— — U",
                "U U —"
            ),
            correctIndex = 1,
            explanation = "حِ (U) کا (—) یَت (—). (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 5,
        chapterTitle = "بخش ۵: شعر و وزن از صفر",
        sectionNumber = 20,
        sectionType = SectionType.LESSON,
        keyPoints = listOf(
            "پایه‌های لازم: عروض ۱ و ۲."
        ),
        examTraps = listOf(
            "از روی املا تقطیع نکن؛ اول خط عروضی",
            "هجای کشیدهٔ آخر مصراع را — U ننویس؛ فقط —"
        ),
        glossary = listOf(
                GlossaryItem("تقطیع", "شکستن مصراع به هجاها و علامت‌گذاری")
        )
    )

    private fun l21() = ZeroLesson(
        id = "far0-21",
        subjectId = "farsi",
        orderIndex = 21,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۵",
        title = "پایه از صفر ۲۱: عروض ۴: وزن و رکن — از ضرب دست تا «فاعلاتن»",
        subtitle = "رکن (پایه) = چند هجای منظم که تکرار می‌شود؛ چهار رکن پرکاربرد (فعولن، فاعلاتن، مفاعیلن، مستفعلن) و نام‌گذاری وزن با «فاعلاتن فاعلاتن فاعلن».",
        estimatedMinutes = 25,
        whyStudentsStruggle = "کتاب فنون ۲ با «پایه‌های آوایی» شروع می‌شود؛ این درس همان را از صفر با ضرب دست می‌گوید.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "رکن چیست؟",
                    simpleExplanation = "• وقتی علامت‌های یک مصراع را نگاه می‌کنی، یک تکهٔ چندهجایی چند بار تکرار می‌شود؛ هر تکه را «رکن» (پایه، پایهٔ آوایی) می‌گویند.\n• برای اینکه روی رکن‌ها اسم بگذارند، از کلمه‌های ساختگی هم‌وزن استفاده می‌کنند:",
                    visualDiagramText = "رکن | علامت | ضرب دست\nفعولن | U — — | تَ تا تا\nفاعلاتن | — U — — | تا تَ تا تا\nمفاعیلن | U — — — | تَ تا تا تا\nمستفعلن | — — U — | تا تا تَ تا",
                    memoryTrick = "هر رکن = یک کلمهٔ هم‌وزن با تکهٔ شعر."
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "نام‌گذاری وزن",
                    simpleExplanation = "• مصراع ۱ (توانا بود…): U — — | U — — | U — — | U — ← «فعولن فعولن فعولن فعل».\n• مصراع ۲ (بشنو از نی…): — U — — | — U — — | — U — ← «فاعلاتن فاعلاتن فاعلن».\n• رکن آخر معمولاً کوتاه‌تر است (فعل، فاعلن).\n• «همسان» یعنی رکن‌ها یکسان‌اند (مثل همین دو مثال). در فنون ۳ وزن‌های «ناهمسان» را هم می‌خوانی.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "گوش را تربیت کن",
                    simpleExplanation = "• هر وزن یک آهنگ دارد: «فعولن فعولن» آهنگ شاهنامه است (حماسی، کوبنده)؛ «فاعلاتن فاعلاتن فاعلن» آهنگ مثنوی مولوی.\n• تمرین: اول با دست ضرب بگیر، بعد اسم رکن را بگو.",
                    visualDiagramText = "",
                    memoryTrick = ""
                )
        ),
        goldenFormulas = listOf(
            "فعولن U — —",
            "فاعلاتن — U — —",
            "مفاعیلن U — — —",
            "مستفعلن — — U —"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "U — — چه رکنی است؟",
                    stepByStepSolution = "فعولن.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "— U — — چه رکنی است؟",
                    stepByStepSolution = "فاعلاتن.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "U — — — چه رکنی است؟",
                    stepByStepSolution = "مفاعیلن.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "— — U — چه رکنی است؟",
                    stepByStepSolution = "مستفعلن.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "وزن «توانا بود هر که دانا بود» چیست؟",
                    stepByStepSolution = "فعولن فعولن فعولن فعل.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "وزن «بشنو از نی چون حکایت می‌کند» چیست؟",
                    stepByStepSolution = "فاعلاتن فاعلاتن فاعلن.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«همسان» یعنی چه؟",
                    stepByStepSolution = "همهٔ رکن‌های مصراع (جز احتمالاً آخری) یکسان‌اند.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "اگر علامت‌ها U — — — | U — — — | U — — — | U — — — باشد، وزن چیست؟",
                    stepByStepSolution = "مفاعیلن مفاعیلن مفاعیلن مفاعیلن.",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "رکن «— U — —» کدام است؟",
            options = listOf(
                "فاعلاتن",
                "فعولن",
                "مفاعیلن",
                "مستفعلن"
            ),
            correctIndex = 0,
            explanation = "تا تَ تا تا = فاعلاتن. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 5,
        chapterTitle = "بخش ۵: شعر و وزن از صفر",
        sectionNumber = 21,
        sectionType = SectionType.LESSON,
        keyPoints = listOf(
            "پایه‌های لازم: عروض ۳ (تقطیع)."
        ),
        examTraps = listOf(
            "فاعلاتن (— U — —) را با مستفعلن (— — U —) قاطی نکن",
            "رکن آخر مصراع معمولاً کوتاه‌شده است"
        ),
        glossary = listOf(
                GlossaryItem("رکن", "پایهٔ آوایی؛ تکهٔ تکرارشونده"),
                GlossaryItem("همسان", "رکن‌های یکسان")
        )
    )

    private fun l22() = ZeroLesson(
        id = "far0-22",
        subjectId = "farsi",
        orderIndex = 22,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۵",
        title = "پایه از صفر ۲۲: قافیه و ردیف از صفر",
        subtitle = "ردیف = کلمه‌های کاملاً تکراری آخر مصراع؛ قافیه = کلمهٔ قبل از ردیف که فقط بخش آخرش هم‌صداست؛ «حروف اصلی قافیه» با دو قاعدهٔ کتاب فنون ۱.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "فنون ۱ درس ۱۱ قافیه را می‌پرسد و در هر شعری باید قالب را از روی قافیه تشخیص بدهی.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "ردیف",
                    simpleExplanation = "• به آخر مصراع‌های هم‌قافیه نگاه کن. اگر یک یا چند کلمه «عیناً» (با همان معنی) تکرار شده، «ردیف» است.\n• مثال (پروین): «…این پیراهن است، افسار نیست» / «…ره هموار نیست» ← ردیف: «نیست».\n• ردیف اختیاری است؛ بیشتر شعرها ندارند.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "قافیه",
                    simpleExplanation = "• «قافیه» کلمه‌ای است درست قبل از ردیف (یا اگر ردیف نیست، آخرین کلمه) که بخش آخرش با قافیه‌های دیگر هم‌صداست، ولی کل کلمه تکرار نیست: افسار / هموار / بیدار.\n• بخش مشترک را «حروف اصلی قافیه» می‌گویند: در افسار/هموار ← «ـار».",
                    visualDiagramText = "مصراع | قافیه | ردیف\n…افسار نیست | افسار | نیست\n…هموار نیست | هموار | نیست\n…بیدار نیست | بیدار | نیست",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 3,
                    title = "دو قاعدهٔ اصلی (فنون ۱، درس ۱۱)",
                    simpleExplanation = "• قاعدهٔ ۱: هر یک از مصوت‌های بلند /ا/ و /و/ به‌تنهایی می‌تواند پایهٔ قافیه باشد: دانا/بینا (ـا)، سبو/بو (ـو).\n• قاعدهٔ ۲: «مصوت + صامت» یا «مصوت + دو صامت»: یار/کار (ـار)، دست/مست (ـَست)، گُل/مُل (ـُل).\n• مصوت‌ها باید یکی باشند: «گُل/دِل» قافیه نیست (ـُل ≠ ـِل)، ولی «دِل/گِل» قافیه است (ـِل).\n• تکه‌هایی که بعد از حروف اصلی به کلمه چسبیده‌اند (مثل «ـم» در «گلستانم») «حروف الحاقی»اند و جزء حروف اصلی قافیه حساب نمی‌شوند.",
                    visualDiagramText = "",
                    memoryTrick = "قاعدهٔ ۱ = فقط مصوت بلند /ا/ یا /و/؛ قاعدهٔ ۲ = مصوت + ۱ یا ۲ صامت."
                )
        ),
        goldenFormulas = listOf(
            "ردیف = تکرار عین",
            "قافیه = هم‌صدایی بخش آخر"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "در «دلا تا کی در این زندان فریب این و آن بینی / یکی زین چاه ظلمانی برون شو تا جهان بینی» ردیف و قافیه کدام‌اند؟",
                    stepByStepSolution = "ردیف: بینی؛ قافیه: آن/جهان (ـان).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«یار» و «کار» قافیه‌اند؟",
                    stepByStepSolution = "بله (ـار: مصوت + صامت؛ قاعدهٔ ۲).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«دست» و «مست» قافیه‌اند؟",
                    stepByStepSolution = "بله (ـَست؛ قاعدهٔ ۲).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«گُل» و «دِل» قافیه‌اند؟",
                    stepByStepSolution = "نه؛ مصوت‌ها فرق دارند.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«دانا» و «بینا» قافیه‌اند؟",
                    stepByStepSolution = "بله (مصوت بلند ـا).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«نیست» در «افسار نیست/هموار نیست» چیست؟",
                    stepByStepSolution = "ردیف.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "فرق ردیف و قافیه را در یک جمله بگو.",
                    stepByStepSolution = "ردیف کامل تکرار می‌شود؛ قافیه فقط در بخش آخرش هم‌صداست.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "در «ای خدا ای خدا» در آخر دو مصراع، «خدا» ردیف است یا قافیه؟",
                    stepByStepSolution = "اگر عیناً با همان معنی تکرار شده باشد ردیف است (و قافیه کلمهٔ قبل از آن).",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کدام جفت قافیهٔ درست است؟",
            options = listOf(
                "گُل / دِل",
                "کار / کوه",
                "سر / سیر",
                "دست / مست"
            ),
            correctIndex = 3,
            explanation = "ـَست مشترک است (مصوت + دو صامت؛ قاعدهٔ ۲). (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 5,
        chapterTitle = "بخش ۵: شعر و وزن از صفر",
        sectionNumber = 22,
        sectionType = SectionType.LESSON,
        keyPoints = listOf(
            "پایه‌های لازم: عروض ۱ (مصوت و صامت)."
        ),
        examTraps = listOf(
            "کلمهٔ کاملاً تکراری قافیه نیست، ردیف است",
            "قافیه به صدا نگاه می‌کند نه املا"
        ),
        glossary = listOf(
                GlossaryItem("ردیف", "تکرار عینِ آخر مصراع"),
                GlossaryItem("قافیه", "هم‌صدایی بخش آخر پیش از ردیف"),
                GlossaryItem("حروف اصلی قافیه", "بخش مشترک قافیه‌ها")
        )
    )

    private fun l23() = ZeroLesson(
        id = "far0-23",
        subjectId = "farsi",
        orderIndex = 23,
        levelBadge = "پایه از صفر (تألیفی) • بخش ۵",
        title = "پایه از صفر ۲۳: قالب‌های شعر از صفر — مثنوی، غزل، قصیده، قطعه، رباعی، دوبیتی، چهارپاره، نیمایی، سپید",
        subtitle = "قالب = شکل جای قافیه‌ها در شعر؛ هر قالب با نقشهٔ قافیه و نمونه‌ای از کتاب‌های فارسی.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "در هر درس فارسی نام قالب می‌آید (قطعه، قصیده، مثنوی، نیمایی) و کنکور تشخیص قالب را می‌پرسد.",
        steps = listOf(
                ZeroStep(
                    stepNumber = 1,
                    title = "قالب یعنی چه؟",
                    simpleExplanation = "• «قالب» یعنی شکلِ قرار گرفتن قافیه‌ها در شعر. با علامت «الف، ب، پ» جای قافیه‌ها را نشان می‌دهیم.",
                    visualDiagramText = "",
                    memoryTrick = ""
                ),
                ZeroStep(
                    stepNumber = 2,
                    title = "قالب‌ها",
                    simpleExplanation = "• «مثنوی»: الف الف / ب ب / پ پ … (هر بیت قافیهٔ خودش) ← داستان‌های بلند: شاهنامه، مثنوی مولوی، منطق‌الطیر.\n• «غزل»: الف الف / ب الف / پ الف … ؛ حدود ۵ تا ۱۵ بیت؛ عشق و عرفان (حافظ، سعدی).\n• «قصیده»: مثل غزل، بلندتر (معمولاً بیش از ۱۵ بیت)؛ ستایش، پند، اعتراض (دماوندیه).\n• «قطعه»: ب الف / پ الف … (مصراع اول بیت اول قافیه ندارد)؛ پند و مناظره (مست و هشیار).\n• «رباعی»: چهار مصراع، الف الف ب الف؛ وزن «لاحول ولا قوة الا بالله».\n• «دوبیتی»: مثل رباعی ولی وزن «مفاعیلن مفاعیلن فعولن» (باباطاهر).\n• «چهارپاره»: بندهای چهارمصراعی؛ مصراع‌های دوم و چهارم هم‌قافیه (در امواج سند، فارسی ۲).\n• «شعر نیمایی» (نو): وزن عروضی دارد ولی مصراع‌ها کوتاه و بلندند و قافیه جای ثابت ندارد (خوان هشتم، اخوان).\n• «شعر سپید»: وزن عروضی ندارد، فقط آهنگ درونی (شاملو).",
                    visualDiagramText = "قالب | نقشهٔ قافیه | نمونه\nمثنوی | الف الف / ب ب | گذر سیاوش از آتش\nغزل | الف الف / ب الف | در مکتب حقایق\nقصیده | الف الف / ب الف (بلند) | دماوندیه\nقطعه | ب الف / پ الف | مست و هشیار\nرباعی/دوبیتی | الف الف ب الف | —\nنیمایی | آزاد، با وزن | خوان هشتم",
                    memoryTrick = ""
                )
        ),
        goldenFormulas = listOf(
            "قالب = نقشهٔ قافیه"
        ),
        workedExamples = listOf(
                WorkedExample(
                    question = "قالب شاهنامه چیست؟",
                    stepByStepSolution = "مثنوی.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "قالب «مست و هشیار» پروین چیست؟",
                    stepByStepSolution = "قطعه (و شیوهٔ مناظره).",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "قالب «دماوندیه» بهار چیست؟",
                    stepByStepSolution = "قصیده.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "«خوان هشتم» اخوان چه قالبی دارد؟",
                    stepByStepSolution = "نیمایی.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "غزل و قصیده چه فرقی دارند؟",
                    stepByStepSolution = "نقشهٔ قافیه یکی است؛ قصیده بلندتر و موضوعش ستایش/پند/اعتراض است.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "قطعه با غزل چه فرق ظاهری دارد؟",
                    stepByStepSolution = "در قطعه مصراع اول بیت اول هم‌قافیه نیست.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "رباعی و دوبیتی چه فرقی دارند؟",
                    stepByStepSolution = "نقشهٔ قافیه یکی است؛ وزنشان فرق دارد.",
                    commonTrapAlert = ""
                ),
                WorkedExample(
                    question = "شعر نیمایی وزن دارد؟",
                    stepByStepSolution = "بله، ولی طول مصراع‌ها برابر نیست.",
                    commonTrapAlert = ""
                )
        ),
        miniCheck = MiniCheckQuestion(
            question = "قالبی که «هر بیتش قافیهٔ جدا» دارد کدام است؟",
            options = listOf(
                "غزل",
                "قصیده",
                "مثنوی",
                "قطعه"
            ),
            correctIndex = 2,
            explanation = "مثنوی: الف الف / ب ب. (پایه — تألیفی)"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = "پایه از صفر — فارسی، آرایه و عروض (پیش از فارسی ۱ و فنون ۱)",
        chapterNumber = 5,
        chapterTitle = "بخش ۵: شعر و وزن از صفر",
        sectionNumber = 23,
        sectionType = SectionType.LESSON,
        keyPoints = listOf(
            "پایه‌های لازم: قافیه و ردیف از صفر."
        ),
        examTraps = listOf(
            "شعر نیمایی وزن دارد؛ سپید ندارد",
            "قطعه را با غزل اشتباه نگیر: به مصراع اول نگاه کن"
        ),
        glossary = listOf(
                GlossaryItem("قالب", "شکل قافیه‌بندی"),
                GlossaryItem("مثنوی", "هر بیت قافیهٔ جدا"),
                GlossaryItem("غزل", "شعر کوتاه عاشقانه با قافیهٔ یکسان"),
                GlossaryItem("قصیده", "شعر بلند با قافیهٔ یکسان"),
                GlossaryItem("قطعه", "بی‌قافیه در مصراع اول")
        )
    )
}

object FarsiZero1406Figures : LessonFigureSet {
    override val figures: List<LessonFigure> by lazy {
        listOf(
        LessonFigure(
            id = "far0-01-fig1",
            lessonId = "far0-01",
            afterStep = 1,
            title = "از صدا تا جمله",
            caption = "تألیف ما.",
            svg = "<svg viewBox=\"0 0 520 140\"><text x=\"260.0\" y=\"20\" font-size=\"15\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"accent\">زبان مثل لگو</text><line x1=\"20\" y1=\"75\" x2=\"500\" y2=\"75\" stroke=\"muted\" stroke-width=\"3\"/><circle cx=\"490.0\" cy=\"75\" r=\"8\" fill=\"accent\" opacity=\"0.2\"><animate attributeName=\"opacity\" values=\"0.2;1\" begin=\"0.0s\" dur=\"0.5s\" fill=\"freeze\"/></circle><text x=\"490.0\" y=\"59\" font-size=\"12\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">واج</text><text x=\"490.0\" y=\"103\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">س َ ر</text><circle cx=\"336.66666666666663\" cy=\"75\" r=\"8\" fill=\"accent\" opacity=\"0.2\"><animate attributeName=\"opacity\" values=\"0.2;1\" begin=\"0.5s\" dur=\"0.5s\" fill=\"freeze\"/></circle><text x=\"336.66666666666663\" y=\"59\" font-size=\"12\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">هجا</text><text x=\"336.66666666666663\" y=\"103\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">کِ / تاب</text><circle cx=\"183.33333333333331\" cy=\"75\" r=\"8\" fill=\"accent\" opacity=\"0.2\"><animate attributeName=\"opacity\" values=\"0.2;1\" begin=\"1.0s\" dur=\"0.5s\" fill=\"freeze\"/></circle><text x=\"183.33333333333331\" y=\"59\" font-size=\"12\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">واژه</text><text x=\"183.33333333333331\" y=\"103\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">کتاب</text><circle cx=\"30.0\" cy=\"75\" r=\"8\" fill=\"accent\" opacity=\"0.2\"><animate attributeName=\"opacity\" values=\"0.2;1\" begin=\"1.5s\" dur=\"0.5s\" fill=\"freeze\"/></circle><text x=\"30.0\" y=\"59\" font-size=\"12\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">جمله</text><text x=\"30.0\" y=\"103\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">کتاب را خواندم</text></svg>",
            source = "پایه از صفر"
        ),
        LessonFigure(
            id = "far0-06-fig1",
            lessonId = "far0-06",
            afterStep = 3,
            title = "نهاد | گزاره",
            caption = "تألیف ما.",
            svg = "<svg viewBox=\"0 0 520 166\"><rect x=\"265.0\" y=\"6\" width=\"245.0\" height=\"28\" rx=\"8\" fill=\"accent\"/><text x=\"387.5\" y=\"25\" font-size=\"14\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"on-accent\">نهاد</text><rect x=\"10\" y=\"6\" width=\"245.0\" height=\"28\" rx=\"8\" fill=\"info\"/><text x=\"132.5\" y=\"25\" font-size=\"14\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"on-accent\">گزاره</text><rect x=\"265.0\" y=\"40\" width=\"245.0\" height=\"26\" rx=\"6\" fill=\"soft\"/><text x=\"387.5\" y=\"58\" font-size=\"12\" text-anchor=\"middle\" fill=\"ink\">هوا</text><rect x=\"10\" y=\"40\" width=\"245.0\" height=\"26\" rx=\"6\" fill=\"soft\"/><text x=\"132.5\" y=\"58\" font-size=\"12\" text-anchor=\"middle\" fill=\"ink\">سرد است</text><rect x=\"265.0\" y=\"70\" width=\"245.0\" height=\"26\" rx=\"6\" fill=\"soft\"/><text x=\"387.5\" y=\"88\" font-size=\"12\" text-anchor=\"middle\" fill=\"ink\">باران</text><rect x=\"10\" y=\"70\" width=\"245.0\" height=\"26\" rx=\"6\" fill=\"soft\"/><text x=\"132.5\" y=\"88\" font-size=\"12\" text-anchor=\"middle\" fill=\"ink\">آمد</text><rect x=\"265.0\" y=\"100\" width=\"245.0\" height=\"26\" rx=\"6\" fill=\"soft\"/><text x=\"387.5\" y=\"118\" font-size=\"12\" text-anchor=\"middle\" fill=\"ink\">مادرم</text><rect x=\"10\" y=\"100\" width=\"245.0\" height=\"26\" rx=\"6\" fill=\"soft\"/><text x=\"132.5\" y=\"118\" font-size=\"12\" text-anchor=\"middle\" fill=\"ink\">نان پخت</text><rect x=\"265.0\" y=\"130\" width=\"245.0\" height=\"26\" rx=\"6\" fill=\"soft\"/><text x=\"387.5\" y=\"148\" font-size=\"12\" text-anchor=\"middle\" fill=\"ink\">بچه‌ها</text><rect x=\"10\" y=\"130\" width=\"245.0\" height=\"26\" rx=\"6\" fill=\"soft\"/><text x=\"132.5\" y=\"148\" font-size=\"12\" text-anchor=\"middle\" fill=\"ink\">در حیاط بازی کردند</text></svg>",
            source = "پایه از صفر"
        ),
        LessonFigure(
            id = "far0-08-fig1",
            lessonId = "far0-08",
            afterStep = 1,
            title = "هوا | سرد | است",
            caption = "تألیف ما.",
            svg = "<svg viewBox=\"0 0 460 104\"><text x=\"230.0\" y=\"24\" font-size=\"15\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"accent\">مسند = حالتی که به نهاد می‌دهیم</text><rect x=\"310\" y=\"36\" width=\"140\" height=\"54\" rx=\"10\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"380.0\" y=\"58\" font-size=\"13\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">هوا</text><text x=\"380.0\" y=\"77\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">نهاد</text><rect x=\"160\" y=\"36\" width=\"140\" height=\"54\" rx=\"10\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"230.0\" y=\"58\" font-size=\"13\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">سرد</text><text x=\"230.0\" y=\"77\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">مسند</text><rect x=\"10\" y=\"36\" width=\"140\" height=\"54\" rx=\"10\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"80.0\" y=\"58\" font-size=\"13\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">است</text><text x=\"80.0\" y=\"77\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">فعل اسنادی</text></svg>",
            source = "پایه از صفر"
        ),
        LessonFigure(
            id = "far0-10-fig1",
            lessonId = "far0-10",
            afterStep = 1,
            title = "گروه اسمی",
            caption = "تألیف ما.",
            svg = "<svg viewBox=\"0 0 540 104\"><text x=\"270.0\" y=\"24\" font-size=\"15\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"accent\">این دو کتاب قدیمی من</text><rect x=\"434\" y=\"36\" width=\"96\" height=\"54\" rx=\"10\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"482.0\" y=\"58\" font-size=\"13\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">این</text><text x=\"482.0\" y=\"77\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">وابستهٔ پیشین</text><rect x=\"328\" y=\"36\" width=\"96\" height=\"54\" rx=\"10\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"376.0\" y=\"58\" font-size=\"13\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">دو</text><text x=\"376.0\" y=\"77\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">وابستهٔ پیشین</text><rect x=\"222\" y=\"36\" width=\"96\" height=\"54\" rx=\"10\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"270.0\" y=\"58\" font-size=\"13\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">کتابِ</text><text x=\"270.0\" y=\"77\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">هسته</text><rect x=\"116\" y=\"36\" width=\"96\" height=\"54\" rx=\"10\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"164.0\" y=\"58\" font-size=\"13\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">قدیمیِ</text><text x=\"164.0\" y=\"77\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">وابستهٔ پسین (صفت)</text><rect x=\"10\" y=\"36\" width=\"96\" height=\"54\" rx=\"10\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"58.0\" y=\"58\" font-size=\"13\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">من</text><text x=\"58.0\" y=\"77\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">وابستهٔ پسین (مضاف‌الیه)</text></svg>",
            source = "پایه از صفر"
        ),
        LessonFigure(
            id = "far0-14-fig1",
            lessonId = "far0-14",
            afterStep = 2,
            title = "چهار رکن تشبیه",
            caption = "تألیف ما.",
            svg = "<svg viewBox=\"0 0 490 104\"><text x=\"245.0\" y=\"24\" font-size=\"15\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"accent\">تشبیه</text><rect x=\"370\" y=\"36\" width=\"110\" height=\"54\" rx=\"10\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"425.0\" y=\"58\" font-size=\"13\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">چشمانش</text><text x=\"425.0\" y=\"77\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">مشبه</text><rect x=\"250\" y=\"36\" width=\"110\" height=\"54\" rx=\"10\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"305.0\" y=\"58\" font-size=\"13\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">مثل</text><text x=\"305.0\" y=\"77\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">ادات</text><rect x=\"130\" y=\"36\" width=\"110\" height=\"54\" rx=\"10\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"185.0\" y=\"58\" font-size=\"13\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">ستاره</text><text x=\"185.0\" y=\"77\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">مشبه‌به</text><rect x=\"10\" y=\"36\" width=\"110\" height=\"54\" rx=\"10\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"65.0\" y=\"58\" font-size=\"13\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"ink\">می‌درخشد</text><text x=\"65.0\" y=\"77\" font-size=\"11\" text-anchor=\"middle\" fill=\"muted\">وجه‌شبه</text></svg>",
            source = "پایه از صفر"
        ),
        LessonFigure(
            id = "far0-18-fig1",
            lessonId = "far0-18",
            afterStep = 3,
            title = "سه نوع هجا",
            caption = "تألیف ما.",
            svg = "<svg viewBox=\"0 0 158 164\"><text x=\"79.0\" y=\"22\" font-size=\"15\" text-anchor=\"middle\" fill=\"ink\">کِتاب ← U — U</text><rect x=\"104\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0.35;0.35;0;0\" dur=\"3.0s\" repeatCount=\"indefinite\"/></rect><rect x=\"104\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"125.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">کِ</text><text x=\"125.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"info\">U</text><rect x=\"58\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0;0.35;0.35;0\" dur=\"3.0s\" repeatCount=\"indefinite\"/></rect><rect x=\"58\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"79.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">تا</text><text x=\"79.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"accent\">—</text><rect x=\"12\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0;0;0.35;0.35\" dur=\"3.0s\" repeatCount=\"indefinite\"/></rect><rect x=\"12\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"33.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">ب</text><text x=\"33.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"info\">U</text></svg>",
            source = "پایه از صفر"
        ),
        LessonFigure(
            id = "far0-20-fig1",
            lessonId = "far0-20",
            afterStep = 2,
            title = "تقطیع «توانا بود هر که دانا بود»",
            caption = "تألیف ما؛ مصراع از فردوسی.",
            svg = "<svg viewBox=\"0 0 526 164\"><text x=\"263.0\" y=\"22\" font-size=\"15\" text-anchor=\"middle\" fill=\"ink\">توانا بود هر که دانا بود</text><rect x=\"472\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0.35;0.35;0;0;0;0;0;0;0;0;0;0\" dur=\"6.1s\" repeatCount=\"indefinite\"/></rect><rect x=\"472\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"493.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">تَ</text><text x=\"493.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"info\">U</text><rect x=\"426\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0;0.35;0.35;0;0;0;0;0;0;0;0;0\" dur=\"6.1s\" repeatCount=\"indefinite\"/></rect><rect x=\"426\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"447.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">وا</text><text x=\"447.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"accent\">—</text><rect x=\"380\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0;0;0.35;0.35;0;0;0;0;0;0;0;0\" dur=\"6.1s\" repeatCount=\"indefinite\"/></rect><rect x=\"380\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"401.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">نا</text><text x=\"401.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"accent\">—</text><rect x=\"334\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0;0;0;0.35;0.35;0;0;0;0;0;0;0\" dur=\"6.1s\" repeatCount=\"indefinite\"/></rect><rect x=\"334\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"355.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">بُ</text><text x=\"355.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"info\">U</text><rect x=\"288\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0;0;0;0;0.35;0.35;0;0;0;0;0;0\" dur=\"6.1s\" repeatCount=\"indefinite\"/></rect><rect x=\"288\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"309.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">وَد</text><text x=\"309.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"accent\">—</text><rect x=\"242\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0;0;0;0;0;0.35;0.35;0;0;0;0;0\" dur=\"6.1s\" repeatCount=\"indefinite\"/></rect><rect x=\"242\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"263.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">هر</text><text x=\"263.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"accent\">—</text><rect x=\"196\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0;0;0;0;0;0;0.35;0.35;0;0;0;0\" dur=\"6.1s\" repeatCount=\"indefinite\"/></rect><rect x=\"196\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"217.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">کِ</text><text x=\"217.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"info\">U</text><rect x=\"150\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0;0;0;0;0;0;0;0.35;0.35;0;0;0\" dur=\"6.1s\" repeatCount=\"indefinite\"/></rect><rect x=\"150\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"171.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">دا</text><text x=\"171.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"accent\">—</text><rect x=\"104\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0;0;0;0;0;0;0;0;0.35;0.35;0;0\" dur=\"6.1s\" repeatCount=\"indefinite\"/></rect><rect x=\"104\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"125.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">نا</text><text x=\"125.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"accent\">—</text><rect x=\"58\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0;0;0;0;0;0;0;0;0;0.35;0.35;0\" dur=\"6.1s\" repeatCount=\"indefinite\"/></rect><rect x=\"58\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"79.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">بُ</text><text x=\"79.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"info\">U</text><rect x=\"12\" y=\"34\" width=\"42\" height=\"78\" rx=\"8\" fill=\"accent\" opacity=\"0\"><animate attributeName=\"opacity\" values=\"0;0;0;0;0;0;0;0;0;0;0.35;0.35\" dur=\"6.1s\" repeatCount=\"indefinite\"/></rect><rect x=\"12\" y=\"34\" width=\"42\" height=\"36\" rx=\"6\" fill=\"none\" stroke=\"muted\" stroke-width=\"1\"/><text x=\"33.0\" y=\"58\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">وَد</text><text x=\"33.0\" y=\"100\" font-size=\"18\" font-weight=\"bold\" text-anchor=\"middle\" fill=\"accent\">—</text><rect x=\"381\" y=\"120\" width=\"132\" height=\"30\" rx=\"8\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"447.0\" y=\"140\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">فعولن</text><line x1=\"378\" y1=\"32\" x2=\"378\" y2=\"152\" stroke=\"bad\" stroke-width=\"1.5\" stroke-dasharray=\"4 3\"/><rect x=\"243\" y=\"120\" width=\"132\" height=\"30\" rx=\"8\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"309.0\" y=\"140\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">فعولن</text><line x1=\"240\" y1=\"32\" x2=\"240\" y2=\"152\" stroke=\"bad\" stroke-width=\"1.5\" stroke-dasharray=\"4 3\"/><rect x=\"105\" y=\"120\" width=\"132\" height=\"30\" rx=\"8\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"171.0\" y=\"140\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">فعولن</text><line x1=\"102\" y1=\"32\" x2=\"102\" y2=\"152\" stroke=\"bad\" stroke-width=\"1.5\" stroke-dasharray=\"4 3\"/><rect x=\"13\" y=\"120\" width=\"86\" height=\"30\" rx=\"8\" fill=\"soft\" stroke=\"accent\" stroke-width=\"1\"/><text x=\"56.0\" y=\"140\" font-size=\"14\" text-anchor=\"middle\" fill=\"ink\">فعل</text></svg>",
            source = "پایه از صفر"
        )
        )
    }
}
