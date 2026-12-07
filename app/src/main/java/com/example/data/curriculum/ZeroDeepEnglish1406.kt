package com.example.data.curriculum

/**
 * پایه از صفر مطلق انگلیسی — درس‌های عمیق (تألیفی) برای پر کردن پرش‌های بین درس‌های پایه و کتاب‌های Vision 1 تا 3.
 * گام ۱ ترتیب کلمه‌ها (SVO)، گام ۲ جدول شکل‌های فعل، گام ۳ be / do / have و نقشهٔ زمان‌ها، گام ۴ فرهنگ لغت و حدس معنی،
 * گام ۵ مجهول، گام ۶ شرطی و موصولی، گام ۷ امتحان نهایی انگلیسی بخش‌به‌بخش (نهایی کتبی، نه کنکور).
 * توضیح‌ها به زبان خود برنامه است و با Vision 1 (چاپ ۱۴۰۳)، Vision 2 (چاپ ۱۴۰۴) و Vision 3 (چاپ ۱۴۰۵) هم‌راستاست.
 * شناسه‌ها found1406-en-18 تا found1406-en-24؛ باید به فهرست found1406-en-* در computeSubcategoryFolder اضافه شوند.
 */
object ZeroDeepEnglish1406 {
    const val BOOK_TITLE = "پایه از صفر — ستون‌های انگلیسی پیش از Vision (تألیفی)"
    const val FOLDER_TITLE = "📘 پایه هفتم تا نهم (از زیرِ صفر) — معنی کلمات گرامری (Verb، Subject...) و جمله‌سازی پایه"

    val lessons: List<ZeroLesson> by lazy {
        listOf(l01(), l02(), l03(), l04(), l05(), l06(), l07())
    }

    private fun l01() = ZeroLesson(
        id = "found1406-en-18-word-order-svo",
        subjectId = "english",
        orderIndex = 742,
        levelBadge = "پایه از صفر مطلق (تألیفی)",
        title = "پایه از صفر — گام ۱: ترتیب کلمه‌ها در جملهٔ انگلیسی (فاعل + فعل + مفعول) و فرقش با فارسی",
        subtitle = "می‌فهمی چرا جملهٔ انگلیسی «برعکس» به نظر می‌رسد: در فارسی فعل آخر جمله است و در انگلیسی درست بعد از فاعل. با یک قطار ساده (فاعل، فعل، مفعول، مکان، زمان) هم جمله می‌سازی و هم جملهٔ بلند را بی‌ترس ترجمه می‌کنی.",
        estimatedMinutes = 20,
        whyStudentsStruggle = "بیشتر کسانی که می‌گویند «انگلیسی هیچی نمی‌فهمم» کلمه‌ها را بلدند ولی دنبال فعل در آخر جمله می‌گردند، چون در فارسی فعل آخر است. در انگلیسی فعل وسط جمله است؛ تا این را ندانی، هر جمله یک معمای درهم به نظر می‌رسد.",
        steps = listOf(
            ZeroStep(
                stepNumber = 1,
                title = "چرا جملهٔ انگلیسی برعکس به نظر می‌رسد؟",
                simpleExplanation = "• در فارسی می‌گوییم: «من سیب می‌خورم». اول فاعل (من)، بعد مفعول (سیب)، آخر فعل (می‌خورم).\n• در انگلیسی می‌گوییم: I eat apples. اول فاعل (I)، بعد فعل (eat)، بعد مفعول (apples).\n• «فاعل» یعنی کسی یا چیزی که کار را انجام می‌دهد. «فعل» یعنی خود کار. «مفعول» یعنی چیزی که کار رویش انجام می‌شود.\n• پس تنها فرق بزرگ این است: فعل انگلیسی از آخر جمله می‌آید وسط، درست بعد از فاعل.\n• به این ترتیب می‌گویند SVO یعنی Subject + Verb + Object (فاعل + فعل + مفعول).",
                visualDiagramText = "زبان | ترتیب | مثال\nفارسی | فاعل + مفعول + فعل | من + سیب + می‌خورم\nانگلیسی | فاعل + فعل + مفعول | I + eat + apples",
                memoryTrick = "«فعل انگلیسی عجله دارد؛ بلافاصله بعد از فاعل می‌دود وسط جمله.»"
            ),
            ZeroStep(
                stepNumber = 2,
                title = "فاعل در انگلیسی هیچ‌وقت غایب نیست",
                simpleExplanation = "• در فارسی می‌شود فاعل را نگفت: «دیروز رفتم.» از «رفتم» می‌فهمیم فاعل «من» است.\n• در انگلیسی فعل این خبر را نمی‌دهد، پس فاعل را همیشه باید نوشت: I went yesterday. نوشتن فقط Went yesterday غلط است.\n• حتی وقتی فاعل واقعی نداریم، یک فاعل «خالی» می‌گذاریم: It is cold. یعنی «هوا سرد است». اینجا it معنی «آن» نمی‌دهد؛ فقط جای فاعل را پر می‌کند.\n• مثال دیگر: It is raining. یعنی «باران می‌بارد».",
                visualDiagramText = "",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 3,
                title = "قطار جمله: فاعل، فعل، مفعول، مکان، زمان",
                simpleExplanation = "• جملهٔ کامل انگلیسی مثل یک قطار پنج‌واگنی است و واگن‌ها جای ثابتی دارند.\n• مثال: I study English at home every night.\n• ترجمه: «من هر شب در خانه انگلیسی می‌خوانم.»\n• ببین: در فارسی «هر شب» اول آمد، ولی در انگلیسی زمان معمولاً آخرین واگن است، و مکان (at home) قبل از زمان می‌آید.\n• می‌شود زمان را اول جمله هم گذاشت: Every night, I study English at home. ولی هیچ‌وقت بین فعل و مفعول نمی‌نشیند.",
                visualDiagramText = "واگن ۱ | واگن ۲ | واگن ۳ | واگن ۴ | واگن ۵\nفاعل | فعل | مفعول | مکان | زمان\nI | study | English | at home | every night\nکی؟ | چه کار؟ | چه چیز را؟ | کجا؟ | چه وقت؟",
                memoryTrick = "«کی، چه کار، چه چیز را، کجا، چه وقت»؛ اول مکان، بعد زمان."
            ),
            ZeroStep(
                stepNumber = 4,
                title = "صفت قبل از اسم، و اسم‌های چسبیده",
                simpleExplanation = "• «صفت» یعنی کلمه‌ای که حالت اسم را می‌گوید: قرمز، بزرگ، قشنگ.\n• فارسی: «ماشین قرمز» (اول اسم، بعد صفت). انگلیسی: a red car (اول صفت، بعد اسم). باز هم برعکس.\n• دو صفت: a big red car یعنی «یک ماشین قرمز بزرگ». معمولاً اندازه قبل از رنگ می‌آید.\n• وقتی دو اسم کنار هم‌اند، اسم دوم اصلی است: school bus یعنی «اتوبوس مدرسه»، نه «مدرسهٔ اتوبوس».\n• ولی با of ترتیب مثل فارسی است: the door of the room یعنی «در اتاق».\n• با 's هم مالکیت را نشان می‌دهیم: Ali's book یعنی «کتاب علی».",
                visualDiagramText = "انگلیسی | فارسی\na red car | ماشین قرمز\nschool bus | اتوبوس مدرسه\nthe door of the room | در اتاق\nAli's book | کتاب علی",
                memoryTrick = "«صفت و اسم اولی، در انگلیسی جلوتر از اسم اصلی می‌نشینند.»"
            ),
            ZeroStep(
                stepNumber = 5,
                title = "جملهٔ سؤالی: فعل کمکی می‌پرد جلو",
                simpleExplanation = "• جملهٔ خبری: You are tired. (تو خسته‌ای.) جملهٔ سؤالی: Are you tired? (آیا خسته‌ای؟)\n• یعنی فعل کمکی (اینجا are) جایش را با فاعل عوض می‌کند و می‌آید اول.\n• اگر جمله کمکی نداشته باشد، do یا does یا did را قرض می‌گیریم: She likes tea. ← Does she like tea?\n• کلمهٔ پرسشی (where، what، when، why) قبل از همهٔ این‌ها می‌آید: Where do you live? (کجا زندگی می‌کنی؟)",
                visualDiagramText = "نوع جمله | ترتیب\nخبری | فاعل + فعل + بقیه\nسؤال بله/خیر | کمکی + فاعل + فعل + بقیه\nسؤال با کلمهٔ پرسشی | کلمهٔ پرسشی + کمکی + فاعل + فعل",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 6,
                title = "روش «اول فعل را پیدا کن» برای ترجمهٔ جملهٔ بلند",
                simpleExplanation = "• جملهٔ بلند را از چپ به راست کلمه‌به‌کلمه ترجمه نکن؛ به‌هم‌ریخته می‌شود.\n• قدم ۱: فعل اصلی را پیدا کن (کلمه‌ای که کار یا بودن را می‌گوید).\n• قدم ۲: هر چه قبل از فعل است، فاعل است (هر قدر هم بلند باشد).\n• قدم ۳: بلافاصله بعد از فعل، مفعول را پیدا کن.\n• قدم ۴: بقیه مکان و زمان و توضیح‌اند.\n• مثال: Many people in Iran visit historical places during Nowruz.\n• فعل: visit. فاعل: Many people in Iran. مفعول: historical places. زمان: during Nowruz.\n• ترجمه: «بسیاری از مردم ایران در نوروز از مکان‌های تاریخی دیدن می‌کنند.» فعل فارسی را آخر گذاشتیم.",
                visualDiagramText = "",
                memoryTrick = "«فعل را پیدا کن؛ چپش فاعل، راستش مفعول.»"
            ),
            ZeroStep(
                stepNumber = 7,
                title = "فاعل بلند تو را گول نزند",
                simpleExplanation = "• گاهی فاعل چند کلمه است: The boy with the blue bag is my brother.\n• فعل اصلی is است. پس فاعل کل عبارت The boy with the blue bag است.\n• ترجمه: «پسری که کیف آبی دارد برادر من است.»\n• نکته: bag فاعل نیست؛ فقط توضیح boy است. فعل با boy (مفرد) جور می‌شود، پس is آمده، نه are.",
                visualDiagramText = "",
                memoryTrick = ""
            )
        ),
        goldenFormulas = listOf(
            "جملهٔ انگلیسی: فاعل + فعل + مفعول + مکان + زمان.",
            "فاعل در انگلیسی همیشه نوشته می‌شود؛ برای هوا و زمان از it استفاده کن.",
            "صفت قبل از اسم می‌آید: a red car.",
            "برای ترجمه اول فعل را پیدا کن؛ قبلش فاعل، بعدش مفعول."
        ),
        workedExamples = listOf(
            WorkedExample(
                question = "کلمه‌ها را مرتب کن: apples / eat / I",
                stepByStepSolution = "۱. فاعل کیست؟ I.\n۲. فعل کدام است؟ eat، پس بلافاصله بعد از فاعل.\n۳. مفعول apples آخر می‌آید.\nجواب: I eat apples.",
                commonTrapAlert = "دام: ترتیب فارسی (I apples eat) غلط است؛ فعل نباید آخر برود."
            ),
            WorkedExample(
                question = "ترجمه کن: «او هر روز در کتابخانه کتاب می‌خواند.»",
                stepByStepSolution = "۱. فاعل: She.\n۲. فعل: reads (برای she در حال ساده s می‌گیرد).\n۳. مفعول: books.\n۴. مکان: in the library.\n۵. زمان: every day.\nجواب: She reads books in the library every day.",
                commonTrapAlert = "دام: گذاشتن every day بین فعل و مفعول (She reads every day books) غلط است."
            ),
            WorkedExample(
                question = "با این کلمه‌ها یک عبارت درست بساز: car / red / a / big",
                stepByStepSolution = "۱. a همیشه اول عبارت.\n۲. صفت‌ها قبل از اسم؛ اندازه (big) قبل از رنگ (red).\n۳. اسم آخر.\nجواب: a big red car (یک ماشین قرمز بزرگ).",
                commonTrapAlert = "دام: ترتیب فارسی (a car red big) در انگلیسی غلط است."
            ),
            WorkedExample(
                question = "در جملهٔ The students in our class love English فاعل و فعل کدام‌اند؟",
                stepByStepSolution = "۱. فعل: love.\n۲. همهٔ قبل از فعل فاعل است: The students in our class.\n۳. هستهٔ فاعل students (جمع) است؛ برای همین love بدون s آمده.\nترجمه: «دانش‌آموزان کلاس ما انگلیسی را دوست دارند.»",
                commonTrapAlert = "دام: class را فاعل فرض کنی و بگویی باید loves باشد؛ class فقط توضیح است."
            ),
            WorkedExample(
                question = "از جملهٔ They live in Shiraz یک سؤال بله/خیر و یک سؤال با where بساز.",
                stepByStepSolution = "۱. جمله کمکی ندارد؛ do را قرض می‌گیریم (they جمع است).\n۲. Do they live in Shiraz?\n۳. برای where: کلمهٔ پرسشی + کمکی + فاعل + فعل: Where do they live?",
                commonTrapAlert = "دام: Where they live? بدون do غلط است؛ در سؤال کمکی لازم است."
            ),
            WorkedExample(
                question = "سؤال امتحان نهایی (مرتب کردن): Put the words in the correct order.\nto school / every day / goes / she",
                stepByStepSolution = "۱. فاعل را پیدا کن: she. چون اول جمله است، با حرف بزرگ می‌نویسیم: She.\n۲. فعل بلافاصله بعد از فاعل: goes.\n۳. مکان (to school) بعد از فعل، و زمان (every day) آخرین واگن.\n۴. آخر جمله نقطه بگذار.\nجواب: She goes to school every day.",
                commonTrapAlert = "دام: ترتیب فارسی (She to school every day goes) یا جا انداختن حرف بزرگ اول و نقطهٔ آخر؛ در نهایی جملهٔ مرتب‌شده باید کامل و درست نوشته شود."
            )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کدام جمله ترتیب درست انگلیسی دارد؟",
            options = listOf("I watch TV at home every evening.", "I TV watch at home every evening.", "I watch at home TV every evening.", "Every evening I at home watch TV."),
            correctIndex = 0,
            explanation = "ترتیب درست فاعل + فعل + مفعول + مکان + زمان است: I + watch + TV + at home + every evening. در بقیه یا فعل آخر رفته یا مکان بین فعل و مفعول نشسته است."
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = BOOK_TITLE,
        chapterNumber = 1,
        chapterTitle = FOLDER_TITLE,
        sectionNumber = 1,
        keyPoints = listOf(
            "فارسی: فاعل + مفعول + فعل؛ انگلیسی: فاعل + فعل + مفعول.",
            "در انگلیسی معمولاً مکان قبل از زمان می‌آید و هر دو بعد از مفعول.",
            "در سؤال، فعل کمکی جای فاعل را می‌گیرد؛ اگر کمکی نبود do / does / did.",
            "اسم دوم در school bus اسم اصلی است؛ با of ترتیب مثل فارسی است."
        ),
        examTraps = listOf(
            "فاعل بلند (The boy with the blue bag) را نشکن؛ فعل با هستهٔ فاعل جور می‌شود.",
            "در سؤال «مرتب کن» امتحان نهایی، ترتیب فارسی (فعل آخر) همیشه غلط است."
        ),
        glossary = listOf(
            GlossaryItem("فاعل (Subject)", "کسی یا چیزی که کار را انجام می‌دهد"),
            GlossaryItem("فعل (Verb)", "کلمه‌ای که کار یا بودن را می‌گوید"),
            GlossaryItem("مفعول (Object)", "چیزی یا کسی که کار رویش انجام می‌شود"),
            GlossaryItem("صفت (Adjective)", "کلمه‌ای که حالت اسم را می‌گوید"),
            GlossaryItem("فعل کمکی", "فعلی مثل am، do، have که فعل اصلی را در ساختن سؤال، منفی و زمان کمک می‌کند"),
            GlossaryItem("SVO", "ترتیب فاعل + فعل + مفعول")
        )
    )

    private fun l02() = ZeroLesson(
        id = "found1406-en-19-verb-forms-table",
        subjectId = "english",
        orderIndex = 743,
        levelBadge = "پایه از صفر مطلق (تألیفی)",
        title = "پایه از صفر — گام ۲: جدول شکل‌های فعل: V1، V2، V3، ing و s",
        subtitle = "هر فعل انگلیسی فقط پنج شکل دارد. یاد می‌گیری هر شکل اسمش چیست، چطور ساخته می‌شود، و مهم‌تر از همه: از روی کلمهٔ قبل از جای خالی بفهمی کدام شکل باید بیاید.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "بخش بزرگی از سؤال‌های گرامر امتحان نهایی فقط می‌گوید «شکل درست فعل داخل پرانتز را بنویس». کسی که نمی‌داند V3 یعنی چه یا چرا بعد از can فعل s نمی‌گیرد، جای خالی را شانسی پر می‌کند و نمره از دست می‌دهد.",
        steps = listOf(
            ZeroStep(
                stepNumber = 1,
                title = "هر فعل پنج شکل دارد",
                simpleExplanation = "• فعل انگلیسی مثل یک آدم با پنج لباس است؛ خودش یکی است ولی جاهای مختلف لباس فرق دارد.\n• work (کار کردن): work / works / worked / worked / working\n• go (رفتن): go / goes / went / gone / going\n• به این شکل‌ها اسم کوتاه می‌دهیم: V1 (شکل ساده)، V1+s، V2 (گذشته)، V3 (قسمت سوم)، V-ing.\n• V یعنی Verb (فعل) و عدد یعنی ستون چندم در جدول فعل‌ها.",
                visualDiagramText = "V1 | V1+s | V2 | V3 | V-ing\nwork | works | worked | worked | working\ngo | goes | went | gone | going\nwrite | writes | wrote | written | writing",
                memoryTrick = "«پنج لباس: ساده، s دار، گذشته، قسمت سوم، ing دار.»"
            ),
            ZeroStep(
                stepNumber = 2,
                title = "V1 و s سوم‌شخص",
                simpleExplanation = "• V1 همان شکلی است که در فرهنگ لغت می‌بینی: play، eat، study.\n• در زمان حال ساده، فقط وقتی فاعل he یا she یا it (یا یک اسم مفرد) است، به فعل s اضافه می‌کنیم: She plays.\n• املای s: بعد از ch، sh، s، x و o می‌شود es: watches، washes، goes.\n• اگر آخر فعل حرف بی‌صدا + y باشد، y می‌شود ies: study ← studies. ولی play ← plays (چون قبل از y حرف صدادار a است).",
                visualDiagramText = "فعل | سوم‌شخص\nplay | plays\nwatch | watches\ngo | goes\nstudy | studies",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 3,
                title = "V2: شکل گذشته",
                simpleExplanation = "• فعل «باقاعده» در گذشته ed می‌گیرد: work ← worked، play ← played.\n• اگر فعل به e ختم شود فقط d می‌گیرد: live ← lived.\n• حرف بی‌صدا + y: study ← studied.\n• فعل کوتاه با یک صدادار و یک بی‌صدا در آخر، حرف آخر را دوتا می‌کند: stop ← stopped.\n• فعل «بی‌قاعده» ed نمی‌گیرد و شکلش را باید حفظ کرد: go ← went، see ← saw، eat ← ate، take ← took، buy ← bought.",
                visualDiagramText = "",
                memoryTrick = "«باقاعده‌ها ed می‌خورند؛ بی‌قاعده‌ها لباس خودشان را دارند.»"
            ),
            ZeroStep(
                stepNumber = 4,
                title = "V3: قسمت سوم فعل",
                simpleExplanation = "• V3 همان شکلی است که بعد از have و has و had، و در جملهٔ مجهول می‌آید.\n• برای فعل باقاعده، V3 دقیقاً مثل V2 است: worked، played.\n• فعل‌های بی‌قاعده سه گروه‌اند:\n• گروه یک‌شکل: هر سه یکی: put / put / put، cut / cut / cut.\n• گروه دوشکل: V2 و V3 یکی: buy / bought / bought، make / made / made.\n• گروه سه‌شکل: هر سه فرق دارند: write / wrote / written، see / saw / seen، go / went / gone.\n• ترفند: خیلی از V3های گروه سه‌شکل به n یا en ختم می‌شوند: written، seen، taken، eaten، given.",
                visualDiagramText = "گروه | V1 | V2 | V3\nیک‌شکل | put | put | put\nدوشکل | buy | bought | bought\nسه‌شکل | write | wrote | written",
                memoryTrick = "«V3 بی‌قاعده اغلب n یا en دارد.»"
            ),
            ZeroStep(
                stepNumber = 5,
                title = "V-ing: شکل در حالِ انجام",
                simpleExplanation = "• به فعل ing اضافه می‌کنیم: read ← reading.\n• e آخر حذف می‌شود: write ← writing، come ← coming.\n• فعل کوتاه با یک صدادار و یک بی‌صدا در آخر، حرف آخر را دوتا می‌کند: sit ← sitting، run ← running، swim ← swimming.\n• ing دو کار مهم دارد: بعد از am / is / are / was / were یعنی «در حالِ انجام»، و بعد از حرف اضافه، فعل را شبیه اسم می‌کند: before sleeping (قبل از خوابیدن).",
                visualDiagramText = "",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 6,
                title = "قانون طلایی: کلمهٔ قبلی، شکل فعل را تعیین می‌کند",
                simpleExplanation = "• لازم نیست هر بار اسم زمان را بدانی. فقط ببین درست قبل از فعل چه کلمه‌ای آمده.\n• بعد از do / does / did، بعد از will / can / must / should / may / could / would، و بعد از to، همیشه V1 می‌آید.\n• بعد از am / is / are / was / were به معنای «در حالِ»، V-ing می‌آید.\n• بعد از have / has / had، V3 می‌آید.\n• بعد از am / is / are / was / were / be / been به معنای «شدن» (مجهول)، V3 می‌آید.\n• بعد از حرف اضافه (in، at، of، for، about، before، after، without)، V-ing می‌آید.",
                visualDiagramText = "کلمهٔ قبل | شکل فعل | مثال\ndo / does / did | V1 | didn't go\nwill / can / must / should | V1 | can swim\nto | V1 | want to learn\nam / is / are / was / were (در حال) | V-ing | is reading\nhave / has / had | V3 | have seen\nbe (شدن، مجهول) | V3 | was built\nحرف اضافه | V-ing | good at drawing",
                memoryTrick = "«کمکی‌ها رئیس‌اند؛ هر رئیس لباس مخصوص خودش را می‌خواهد.»"
            ),
            ZeroStep(
                stepNumber = 7,
                title = "وقتی V2 و V3 شبیه‌اند، از کجا بفهمیم کدام است؟",
                simpleExplanation = "• در worked یا bought ظاهر V2 و V3 یکی است.\n• اگر تنها و بلافاصله بعد از فاعل آمده، V2 است (گذشتهٔ ساده): I bought a book. (یک کتاب خریدم.)\n• اگر قبلش have / has / had یا شکلی از be آمده، V3 است: I have bought a book. (یک کتاب خریده‌ام.) The book was bought. (کتاب خریده شد.)",
                visualDiagramText = "",
                memoryTrick = ""
            )
        ),
        goldenFormulas = listOf(
            "do / does / did + V1",
            "will / can / must / should / may + V1",
            "to + V1",
            "am / is / are / was / were + V-ing  (در حال)",
            "have / has / had + V3",
            "be + V3  (مجهول)",
            "حرف اضافه + V-ing"
        ),
        workedExamples = listOf(
            WorkedExample(
                question = "جای خالی را پر کن: She ___ TV every night. (watch)",
                stepByStepSolution = "۱. فاعل she است و جمله حال ساده (every night).\n۲. سوم‌شخص مفرد در حال ساده s می‌گیرد.\n۳. watch به ch ختم می‌شود، پس es.\nجواب: watches.",
                commonTrapAlert = "دام: نوشتن watchs؛ بعد از ch باید es بیاید."
            ),
            WorkedExample(
                question = "He didn't ___ to school yesterday. (go)",
                stepByStepSolution = "۱. کلمهٔ قبل didn't است (شکل منفی did).\n۲. بعد از did همیشه V1.\nجواب: go.",
                commonTrapAlert = "دام: didn't went غلط است؛ گذشته بودن را did نشان داده، فعل دیگر گذشته نمی‌شود."
            ),
            WorkedExample(
                question = "They have ___ three letters. (write)",
                stepByStepSolution = "۱. کلمهٔ قبل have است.\n۲. بعد از have، V3 می‌آید.\n۳. write سه‌شکل است: write / wrote / written.\nجواب: written.",
                commonTrapAlert = "دام: have wrote؛ wrote شکل V2 است، نه V3."
            ),
            WorkedExample(
                question = "Look! The children are ___ in the park. (run)",
                stepByStepSolution = "۱. کلمهٔ قبل are به معنای «در حال» است.\n۲. پس V-ing.\n۳. run کوتاه است و n آخر دوتا می‌شود.\nجواب: running.",
                commonTrapAlert = "دام: runing با یک n."
            ),
            WorkedExample(
                question = "The window was ___ yesterday. (break)",
                stepByStepSolution = "۱. پنجره خودش چیزی را نشکسته؛ شکسته شده. پس was به معنای «شدن» است (مجهول).\n۲. بعد از be مجهول، V3.\n۳. break / broke / broken.\nجواب: broken.",
                commonTrapAlert = "دام: was broke؛ broke شکل V2 است."
            ),
            WorkedExample(
                question = "سؤال امتحان نهایی: Complete with the correct form of the verb.\nI'm interested in ___ English. (learn)",
                stepByStepSolution = "۱. کلمهٔ قبل in است که حرف اضافه است.\n۲. بعد از حرف اضافه V-ing می‌آید.\n۳. learn ← learning (e یا حرف تکراری ندارد، فقط ing).\nجواب: learning.",
                commonTrapAlert = "دام: in را نادیده بگیری و فکر کنی interested فقط to می‌خواهد."
            )
        ),
        miniCheck = MiniCheckQuestion(
            question = "He can ___ three languages.",
            options = listOf("speaks", "speak", "speaking", "spoken"),
            correctIndex = 1,
            explanation = "بعد از can (و بقیهٔ فعل‌های وجهی) همیشه V1 می‌آید و s هم نمی‌گیرد، حتی وقتی فاعل he است. پس speak."
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = BOOK_TITLE,
        chapterNumber = 1,
        chapterTitle = FOLDER_TITLE,
        sectionNumber = 2,
        keyPoints = listOf(
            "هر فعل پنج شکل دارد: V1، V1+s، V2، V3، V-ing.",
            "در فعل باقاعده V2 و V3 یکی‌اند (ed)؛ بی‌قاعده‌ها را باید حفظ کرد.",
            "کلمهٔ درست قبل از فعل، شکل فعل را تعیین می‌کند.",
            "s سوم‌شخص فقط در حال ساده و فقط برای he / she / it است."
        ),
        examTraps = listOf(
            "بعد از did و can و will فعل هیچ تغییری نمی‌کند: didn't go، can speak.",
            "wrote (V2) را با written (V3) قاطی نکن؛ بعد از have فقط V3."
        ),
        glossary = listOf(
            GlossaryItem("V1", "شکل سادهٔ فعل، همان که در فرهنگ لغت است"),
            GlossaryItem("V2", "شکل گذشتهٔ سادهٔ فعل"),
            GlossaryItem("V3 (قسمت سوم فعل)", "شکلی که بعد از have و در مجهول می‌آید"),
            GlossaryItem("V-ing", "فعل با ing؛ برای «در حال» یا بعد از حرف اضافه"),
            GlossaryItem("فعل باقاعده", "فعلی که گذشته و قسمت سومش با ed ساخته می‌شود"),
            GlossaryItem("فعل بی‌قاعده", "فعلی که گذشته و قسمت سومش شکل خاص خودش را دارد"),
            GlossaryItem("سوم‌شخص مفرد", "he، she، it یا یک اسم مفرد"),
            GlossaryItem("حرف اضافه", "کلمه‌هایی مثل in، at، of، for که قبل از اسم می‌آیند")
        )
    )

    private fun l03() = ZeroLesson(
        id = "found1406-en-20-be-do-have-tense-map",
        subjectId = "english",
        orderIndex = 744,
        levelBadge = "پایه از صفر مطلق (تألیفی)",
        title = "پایه از صفر — گام ۳: سه فعل همه‌کاره be، do، have و نقشهٔ تشخیص زمان‌ها",
        subtitle = "be، do و have گاهی خودشان معنی دارند و گاهی فقط کمک‌کار فعل دیگرند. با یک جدول یاد می‌گیری از روی «کمکی + شکل فعل» زمان جمله را بشناسی؛ همان زمان‌هایی که در Vision 1 تا 3 می‌آیند.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "کتاب‌های دبیرستان هر زمان را جدا درس می‌دهند و هیچ‌جا یک نقشهٔ کلی نمی‌دهند. نتیجه این است که «حال کامل» و «گذشتهٔ استمراری» و «مجهول» در ذهن قاطی می‌شوند، در حالی که هر کدام یک امضای ساده دارد.",
        steps = listOf(
            ZeroStep(
                stepNumber = 1,
                title = "دو نقش: فعل اصلی یا فعل کمکی",
                simpleExplanation = "• «فعل اصلی» یعنی فعلی که خودش معنی کار را دارد. «فعل کمکی» یعنی فعلی که فقط کمک می‌کند جمله زمان یا سؤال یا منفی بسازد و خودش ترجمه نمی‌شود.\n• be: I am a student. (هستم، اصلی) و I am reading. (کمکی؛ am ترجمه نمی‌شود: «دارم می‌خوانم»).\n• have: I have a car. (دارم، اصلی) و I have seen him. (کمکی: «او را دیده‌ام»).\n• do: I do my homework. (انجام می‌دهم، اصلی) و Do you like tea? (کمکی؛ ترجمه نمی‌شود).\n• راه تشخیص: اگر بعدش یک فعل دیگر آمده، معمولاً کمکی است.",
                visualDiagramText = "فعل | نقش اصلی | نقش کمکی\nbe | I am a student. | I am reading.\nhave | I have a car. | I have seen him.\ndo | I do my homework. | Do you like tea?",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 2,
                title = "شکل‌های این سه فعل",
                simpleExplanation = "• be: حال am / is / are، گذشته was / were، قسمت سوم been، ing دار being.\n• am فقط با I؛ is با he / she / it؛ are با you / we / they. was با I / he / she / it و were با you / we / they.\n• have: حال have / has (has برای he / she / it)، گذشته had، قسمت سوم had.\n• do: حال do / does (does برای he / she / it)، گذشته did، قسمت سوم done.",
                visualDiagramText = "فعل | حال | گذشته | قسمت سوم\nbe | am / is / are | was / were | been\nhave | have / has | had | had\ndo | do / does | did | done",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 3,
                title = "منفی و سؤال همیشه از کمکی ساخته می‌شوند",
                simpleExplanation = "• منفی: not را بلافاصله بعد از کمکی بگذار: She is not (isn't) here. They have not (haven't) finished.\n• سؤال: کمکی را بیاور قبل از فاعل: Is she here? Have they finished?\n• اگر جمله کمکی ندارد (حال ساده و گذشتهٔ ساده)، do / does / did را قرض بگیر و فعل اصلی را V1 کن:\n• He likes coffee. ← He doesn't like coffee. ← Does he like coffee?\n• She went home. ← She didn't go home. ← Did she go home?",
                visualDiagramText = "",
                memoryTrick = "«بی‌کمکی؟ do قرض بگیر؛ s و ed را خود do می‌برد.»"
            ),
            ZeroStep(
                stepNumber = 4,
                title = "نقشهٔ تشخیص زمان: کمکی + شکل فعل",
                simpleExplanation = "• هر زمان یک امضا دارد: یک کمکی و یک شکل فعل. امضا را پیدا کن، اسم زمان و ترجمه‌اش معلوم می‌شود.\n• فقط V1 یا V1+s ← حال ساده: He reads. (می‌خواند، همیشه)\n• فقط V2 ← گذشتهٔ ساده: He read / worked. (خواند)\n• am / is / are + V-ing ← حال استمراری: He is reading. (دارد می‌خواند)\n• was / were + V-ing ← گذشتهٔ استمراری (Vision 1 درس ۳): He was reading. (داشت می‌خواند)\n• have / has + V3 ← حال کامل (Vision 2 درس ۲): He has read. (خوانده است)\n• had + V3 ← گذشتهٔ کامل یا ماضی بعید (Vision 3 درس ۳): He had read. (خوانده بود)\n• will + V1 ← آیندهٔ ساده (Vision 1 درس ۱): He will read. (خواهد خواند)\n• be + V3 ← مجهول (Vision 3 درس ۱): It is read. (خوانده می‌شود)",
                visualDiagramText = "امضا | اسم زمان | ترجمه\nV1 / V1+s | حال ساده | می‌خواند\nV2 | گذشتهٔ ساده | خواند\nam/is/are + V-ing | حال استمراری | دارد می‌خواند\nwas/were + V-ing | گذشتهٔ استمراری | داشت می‌خواند\nhave/has + V3 | حال کامل | خوانده است\nhad + V3 | گذشتهٔ کامل | خوانده بود\nwill + V1 | آیندهٔ ساده | خواهد خواند\nbe + V3 | مجهول | خوانده می‌شود / شد",
                memoryTrick = "«ing یعنی در جریان؛ V3 بعد از have یعنی تمام‌شده؛ V3 بعد از be یعنی شده.»"
            ),
            ZeroStep(
                stepNumber = 5,
                title = "کلمه‌های نشانه: زمان را لو می‌دهند",
                simpleExplanation = "• every day، usually، always، often ← معمولاً حال ساده.\n• now، right now، Look!، Listen! ← معمولاً حال استمراری.\n• yesterday، last week، two years ago، in 2010 ← گذشتهٔ ساده.\n• since، for، yet، ever، never، already، just، so far ← حال کامل.\n• tomorrow، next year، soon ← آینده.\n• while و when در داستان گذشته ← اغلب گذشتهٔ استمراری کنار گذشتهٔ ساده: I was reading when the phone rang.\n• کاری که در گذشته قبل از کار دیگری تمام شده (معمولاً با before، after، when) ← گذشتهٔ کامل: When I arrived, the bus had left.",
                visualDiagramText = "نشانه | زمان\nevery day / usually | حال ساده\nnow / Look! | حال استمراری\nyesterday / ago / last | گذشتهٔ ساده\nsince / for / yet / ever / so far | حال کامل\ntomorrow / next | آینده",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 6,
                title = "مخفف‌های دردسرساز: 's و 'd",
                simpleExplanation = "• 's می‌تواند is باشد یا has. شکل فعل بعدی تکلیف را روشن می‌کند:\n• He's going. ← V-ing آمده، پس 's = is (دارد می‌رود).\n• He's gone. ← V3 آمده، پس 's = has (رفته است).\n• 'd می‌تواند had باشد یا would: I'd finished (had + V3) و I'd go (would + V1).\n• 's بعد از اسم می‌تواند نشانهٔ مالکیت هم باشد: Ali's book (کتاب علی).",
                visualDiagramText = "",
                memoryTrick = "«ببین بعدش چه آمده: ing یعنی is، V3 یعنی has.»"
            )
        ),
        goldenFormulas = listOf(
            "زمان = کمکی + شکل فعل؛ اول امضا را پیدا کن.",
            "منفی: کمکی + not؛ سؤال: کمکی + فاعل.",
            "بدون کمکی؟ do / does / did قرض بگیر و فعل را V1 کن.",
            "'s + V-ing = is ؛ 's + V3 = has."
        ),
        workedExamples = listOf(
            WorkedExample(
                question = "زمان این جمله را بگو و ترجمه کن: She is cooking.",
                stepByStepSolution = "۱. امضا: is + V-ing.\n۲. طبق نقشه: حال استمراری.\nترجمه: «او دارد آشپزی می‌کند.»",
                commonTrapAlert = "دام: is را «است» ترجمه کنی («او آشپزی‌کردن است»)؛ اینجا is کمکی است و ترجمه نمی‌شود."
            ),
            WorkedExample(
                question = "They have finished their work. چه زمانی است؟",
                stepByStepSolution = "۱. امضا: have + V3 (finished).\n۲. حال کامل.\nترجمه: «آن‌ها کارشان را تمام کرده‌اند.»",
                commonTrapAlert = "دام: have را «دارند» ترجمه کنی؛ بعدش V3 آمده، پس کمکی است."
            ),
            WorkedExample(
                question = "منفی کن: He likes coffee.",
                stepByStepSolution = "۱. کمکی ندارد؛ چون حال ساده و فاعل he است، does قرض می‌گیریم.\n۲. not بعد از کمکی: does not (doesn't).\n۳. s را does برده؛ فعل اصلی V1 می‌شود: like.\nجواب: He doesn't like coffee.",
                commonTrapAlert = "دام: He doesn't likes coffee؛ s دو بار نمی‌آید."
            ),
            WorkedExample(
                question = "در He's written two books، 's مخفف چیست؟",
                stepByStepSolution = "۱. بعد از 's فعل written آمده که V3 است.\n۲. V3 بعد از has می‌آید، نه is (is + V3 معنی «نوشته می‌شود» می‌دهد که با two books جور نیست).\nجواب: has؛ «او دو کتاب نوشته است.»",
                commonTrapAlert = "دام: هر 's را is بخوانی."
            ),
            WorkedExample(
                question = "سؤال امتحان نهایی: Complete with the correct form of the verb.\nI ___ this film three times so far. (see)",
                stepByStepSolution = "۱. نشانه: so far (تا الان) و three times (چند بار تا امروز).\n۲. این نشانه‌ها مال حال کامل‌اند: have + V3.\n۳. see / saw / seen، پس have seen.\nجواب: have seen (یا مخففش: I've seen).",
                commonTrapAlert = "دام: three times را با گذشتهٔ ساده (saw) یکی بدانی؛ so far گذشته را تا الان کش می‌دهد."
            ),
            WorkedExample(
                question = "سؤال امتحان نهایی: Complete with the correct form of the verb.\nWhen I arrived at the station, the train ___. (leave)",
                stepByStepSolution = "۱. دو کار در گذشته: رسیدن من (arrived) و رفتن قطار.\n۲. قطار قبل از رسیدن من رفته بود؛ کاری که قبل از کار دیگر در گذشته تمام شده = گذشتهٔ کامل.\n۳. امضا: had + V3. leave / left / left.\nجواب: had left.",
                commonTrapAlert = "دام: has left حال کامل است و با داستانی که در گذشته (arrived) است جور نمی‌شود."
            )
        ),
        miniCheck = MiniCheckQuestion(
            question = "در جملهٔ They were playing football. زمان فعل چیست؟",
            options = listOf("حال استمراری", "حال کامل", "گذشتهٔ استمراری", "گذشتهٔ ساده"),
            correctIndex = 2,
            explanation = "امضای جمله were + V-ing است؛ was / were + V-ing یعنی گذشتهٔ استمراری: «آن‌ها داشتند فوتبال بازی می‌کردند.»"
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = BOOK_TITLE,
        chapterNumber = 1,
        chapterTitle = FOLDER_TITLE,
        sectionNumber = 3,
        keyPoints = listOf(
            "be، do و have هم فعل اصلی‌اند هم کمکی؛ کمکی ترجمه نمی‌شود.",
            "منفی و سؤال همیشه با فعل کمکی ساخته می‌شوند.",
            "هر زمان یک امضا دارد: کمکی + شکل فعل.",
            "کلمه‌های نشانه (yesterday، since، now) زمان را لو می‌دهند."
        ),
        examTraps = listOf(
            "is + V-ing (دارد انجام می‌دهد) را با is + V3 (انجام می‌شود) قاطی نکن.",
            "has done (حال کامل) و had done (گذشتهٔ کامل) را با نشانهٔ جمله از هم جدا کن."
        ),
        glossary = listOf(
            GlossaryItem("فعل اصلی", "فعلی که خودش معنی کار را دارد"),
            GlossaryItem("فعل کمکی", "فعلی که فقط برای ساختن زمان، سؤال یا منفی می‌آید و ترجمه نمی‌شود"),
            GlossaryItem("حال ساده", "کار همیشگی یا عادت"),
            GlossaryItem("حال استمراری", "کاری که همین الان در جریان است"),
            GlossaryItem("گذشتهٔ استمراری", "کاری که در گذشته در جریان بود"),
            GlossaryItem("حال کامل", "کاری که در گذشته انجام شده و نتیجه یا ادامه‌اش تا الان هست"),
            GlossaryItem("گذشتهٔ کامل (ماضی بعید)", "کاری که در گذشته قبل از کار دیگری تمام شده بود"),
            GlossaryItem("مجهول", "جمله‌ای که در آن کار روی فاعل انجام می‌شود"),
            GlossaryItem("مخفف", "شکل کوتاه‌شدهٔ دو کلمه، مثل he's")
        )
    )

    private fun l04() = ZeroLesson(
        id = "found1406-en-21-dictionary-context",
        subjectId = "english",
        orderIndex = 745,
        levelBadge = "پایه از صفر مطلق (تألیفی)",
        title = "پایه از صفر — گام ۴: معنی کلمه را از کجا بفهمیم؟ فرهنگ لغت، خانوادهٔ کلمه و حدس از متن",
        subtitle = "یاد می‌گیری در فرهنگ لغت سریع کلمه پیدا کنی و از بین چند معنی، معنی درست را برداری؛ از روی پسوند بفهمی کلمه اسم است یا صفت یا قید؛ و سر جلسه، بدون فرهنگ لغت، معنی کلمهٔ ناآشنا را از سرنخ‌های جمله حدس بزنی.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "وقتی یک کلمهٔ ناآشنا در جمله می‌بینیم، فکر می‌کنیم کل جمله از دست رفت و ادامه نمی‌دهیم. در حالی که بیشتر وقت‌ها خود جمله معنی کلمه را لو می‌دهد. درس ۲ Vision 3 هم دربارهٔ فرهنگ لغت و خانوادهٔ کلمه است.",
        steps = listOf(
            ZeroStep(
                stepNumber = 1,
                title = "فرهنگ لغت به ترتیب الفبا است",
                simpleExplanation = "• کلمه‌ها در فرهنگ لغت به ترتیب الفبای انگلیسی (a تا z) چیده شده‌اند.\n• اگر حرف اول دو کلمه یکی بود، حرف دوم را نگاه کن؛ اگر آن هم یکی بود، حرف سوم را.\n• مثال: table، ten، tree. حرف اول همه t است. حرف دوم: a، e، r. پس ترتیب: table، ten، tree.\n• بالای هر صفحه معمولاً دو کلمهٔ راهنما هست: اولین و آخرین کلمهٔ همان صفحه. با آن‌ها بدون ورق زدن زیاد می‌فهمی کلمه‌ات در این صفحه هست یا نه.",
                visualDiagramText = "",
                memoryTrick = "«حرف اول یکی شد؟ برو سراغ حرف دوم.»"
            ),
            ZeroStep(
                stepNumber = 2,
                title = "یک مدخل فرهنگ لغت چه چیزهایی دارد؟",
                simpleExplanation = "• «مدخل» یعنی همهٔ اطلاعاتی که زیر یک کلمه نوشته شده.\n• ۱) خود کلمه. ۲) تلفظ. ۳) نوع کلمه با علامت کوتاه. ۴) معنی‌ها با شماره. ۵) جملهٔ مثال. ۶) شکل‌های بی‌قاعده، اگر داشته باشد.\n• علامت‌های نوع کلمه: n یعنی noun (اسم)، v یعنی verb (فعل)، adj یعنی adjective (صفت)، adv یعنی adverb (قید).\n• مثال ساده‌شده: run (v) ran، run: ۱. دویدن ۲. اداره کردن (run a shop).",
                visualDiagramText = "بخش مدخل | چه می‌گوید\nکلمه | خود کلمه\nتلفظ | چطور خوانده می‌شود\nn / v / adj / adv | نوع کلمه\n۱، ۲، ۳ | معنی‌های مختلف\nمثال | کلمه را در جمله نشان می‌دهد",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 3,
                title = "معنی درست را با نوع کلمه و جمله انتخاب کن",
                simpleExplanation = "• خیلی از کلمه‌ها چند معنی دارند. اولین معنی همیشه معنی درست جملهٔ تو نیست.\n• مثال: light. اگر اسم باشد: «نور». اگر صفت باشد: «سبک» یا «روشن». اگر فعل باشد: «روشن کردن».\n• This bag is light. ← بعد از is یک صفت آمده؛ کیف که نور نیست، پس «این کیف سبک است».\n• قدم‌ها: ۱) ببین کلمه در جمله چه نقشی دارد. ۲) معنی‌های همان نوع را بخوان. ۳) معنی را در جمله بگذار؛ اگر جمله منطقی شد، درست است.",
                visualDiagramText = "",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 4,
                title = "خانوادهٔ کلمه: پسوند نوع کلمه را می‌گوید",
                simpleExplanation = "• از یک ریشه چند کلمه ساخته می‌شود: care (مراقبت)، careful (بادقت)، careless (بی‌دقت)، carefully (با دقت، قید).\n• «پسوند» یعنی تکه‌ای که به آخر کلمه می‌چسبد. «پیشوند» یعنی تکه‌ای که به اول کلمه می‌چسبد.\n• پسوندهای اسم: tion / sion، ment، ness، ity. مثل education، development، kindness، activity.\n• پسوندهای صفت: ful، less، ous، al، ive، able. مثل useful، careless، dangerous، natural، active، comfortable.\n• پسوند قید: ly. مثل quickly، carefully.\n• پیشوندهای منفی‌کننده: un، dis، im، in، ir. مثل unhappy، dislike، impossible.\n• پیشوند re یعنی «دوباره»: rewrite (دوباره نوشتن).",
                visualDiagramText = "پسوند | نوع | مثال\ntion / ment / ness / ity | اسم | education، kindness\nful / less / ous / al / ive / able | صفت | useful، dangerous\nly | قید | quickly\nun / dis / im | منفی‌کننده | unhappy، impossible",
                memoryTrick = "«ness و ment اسم‌سازند؛ ful و ous صفت‌ساز؛ ly قیدساز.»"
            ),
            ZeroStep(
                stepNumber = 5,
                title = "نوع کلمه را از جایش در جمله بفهم",
                simpleExplanation = "• حتی اگر معنی کلمه را ندانی، از جایش می‌فهمی چه نوع کلمه‌ای است:\n• بعد از a / an / the یا بعد از صفت ← معمولاً اسم: the development.\n• بعد از is / are / very یا قبل از اسم ← معمولاً صفت: very careful، a careful driver.\n• بلافاصله بعد از فاعل ← معمولاً فعل: Students develop.\n• کنار فعل، برای اینکه بگوید «چطور» ← قید: She drives carefully.\n• در امتحان نهایی وقتی می‌گویند «شکل درست کلمهٔ داخل پرانتز را بنویس» (مثلاً care یا careful یا carefully)، دقیقاً همین را می‌خواهند.",
                visualDiagramText = "جای کلمه | نوع کلمه\nبعد از the | اسم\nبعد از very / is | صفت\nبعد از فاعل | فعل\nبعد از فعل و مفعول، برای «چطور» | قید",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 6,
                title = "حدس معنی از متن: چهار سرنخ",
                simpleExplanation = "• سرنخ تعریف: جمله خودش کلمه را معنی می‌کند، با is، means، that is، or. مثال: Herbivores, that is animals that eat only plants, are usually calm. پس herbivore یعنی «گیاه‌خوار».\n• سرنخ مثال: such as، for example، like. مثال: Reptiles such as snakes and lizards. پس reptile یعنی «خزنده».\n• سرنخ تضاد: but، however، unlike. مثال: Unlike his lazy brother, Reza is diligent. diligent ضدِ lazy است، پس «سخت‌کوش».\n• سرنخ توضیح و نتیجه: جملهٔ بعدی معنی را روشن می‌کند. مثال: My grandfather is very elderly; he is 92 years old. پس elderly یعنی «سالخورده».",
                visualDiagramText = "سرنخ | کلمه‌های نشانه\nتعریف | is، means، that is، or\nمثال | such as، for example، like\nتضاد | but، however، unlike\nتوضیح | جملهٔ قبل یا بعد",
                memoryTrick = "«تعریف، مثال، تضاد، توضیح؛ چهار چراغ قوه در تاریکی.»"
            ),
            ZeroStep(
                stepNumber = 7,
                title = "روش چهارقدمی سر جلسه",
                simpleExplanation = "• سر جلسه فرهنگ لغت نداری؛ پس این چهار قدم را برو:\n• قدم ۱: نوع کلمه را از جایش بفهم (اسم؟ صفت؟ فعل؟).\n• قدم ۲: ریشه و پسوند و پیشوندش را ببین (un، less، ful).\n• قدم ۳: یکی از چهار سرنخ را در جمله‌های اطراف پیدا کن.\n• قدم ۴: معنی حدسی را جای کلمه بگذار و جمله را دوباره بخوان؛ اگر منطقی شد، ادامه بده.\n• یادت باشد: خیلی وقت‌ها جواب سؤال اصلاً به آن کلمه بستگی ندارد. اگر بستگی ندارد، رد شو.",
                visualDiagramText = "",
                memoryTrick = ""
            )
        ),
        goldenFormulas = listOf(
            "tion / ment / ness / ity ← اسم",
            "ful / less / ous / al / ive / able ← صفت",
            "ly ← قید ؛ un / dis / im / in / ir ← منفی",
            "سرنخ‌ها: تعریف، مثال، تضاد، توضیح"
        ),
        workedExamples = listOf(
            WorkedExample(
                question = "این سه کلمه را به ترتیب فرهنگ لغت بچین: tree، table، ten",
                stepByStepSolution = "۱. حرف اول هر سه t است.\n۲. حرف دوم: tree ← r، table ← a، ten ← e.\n۳. ترتیب الفبا: a، e، r.\nجواب: table، ten، tree.",
                commonTrapAlert = "دام: فقط به حرف اول نگاه کنی و فکر کنی ترتیب مهم نیست."
            ),
            WorkedExample(
                question = "کلمهٔ careless چه نوع کلمه‌ای است و یعنی چه؟",
                stepByStepSolution = "۱. ریشه: care (مراقبت).\n۲. پسوند less یعنی «بدون» و صفت‌ساز است.\nجواب: صفت؛ «بی‌دقت، بی‌مبالات».",
                commonTrapAlert = "دام: careless را با careful (بادقت) قاطی کنی؛ less ضدِ ful است."
            ),
            WorkedExample(
                question = "معنی diligent را حدس بزن: Unlike his lazy brother, Reza is diligent.",
                stepByStepSolution = "۱. نشانهٔ تضاد: Unlike (برخلافِ).\n۲. برادر lazy (تنبل) است و رضا برخلاف او.\n۳. پس diligent ضدِ تنبل است.\nجواب: «سخت‌کوش».",
                commonTrapAlert = "دام: diligent را هم‌معنی lazy بگیری چون کنار هم آمده‌اند."
            ),
            WorkedExample(
                question = "سؤال امتحان نهایی: Write the correct form of the word in parentheses.\nShe spoke ___ so nobody could understand her. (quick)",
                stepByStepSolution = "۱. جای خالی بعد از فعل spoke است و می‌گوید «چطور» حرف زد.\n۲. کلمه‌ای که فعل را توصیف می‌کند قید است؛ قید معمولاً ly دارد.\nجواب: quickly؛ «او آن‌قدر سریع حرف زد که کسی نفهمید».",
                commonTrapAlert = "دام: quick صفت است و صفت فعل را توصیف نمی‌کند."
            ),
            WorkedExample(
                question = "در جملهٔ This box is very light. I can carry it with one hand. کلمهٔ light یعنی چه؟",
                stepByStepSolution = "۱. light بعد از very آمده، پس صفت است (نه اسم «نور»).\n۲. جملهٔ بعد سرنخ توضیح است: با یک دست بلندش می‌کنم.\nجواب: «سبک».",
                commonTrapAlert = "دام: اولین معنی فرهنگ لغت (نور) را برداری."
            ),
            WorkedExample(
                question = "سؤال امتحان نهایی (تعریف): Some mushrooms are poisonous; if people eat them, they may die.\nبا توجه به جمله، تعریف درست poisonous را انتخاب کن و بنویس:\na) very tasty and sweet\nb) able to harm or kill you if you eat it",
                stepByStepSolution = "۱. سرنخ توضیح: اگر بخورند ممکن است بمیرند.\n۲. پس کلمه یعنی چیزی خطرناک برای بدن (پسوند ous هم صفت‌ساز است).\n۳. تعریف a (خوشمزه و شیرین) با مردن جور نیست.\nجواب: b؛ poisonous یعنی «سمی».",
                commonTrapAlert = "دام: تعریفی را برداری که فقط چون دربارهٔ خوردن است آشنا به نظر می‌رسد؛ جملهٔ بعدی (they may die) تکلیف را روشن می‌کند."
            )
        ),
        miniCheck = MiniCheckQuestion(
            question = "با نگاه به پسوندها، کدام کلمه اسم است؟",
            options = listOf("careful", "quickly", "develop", "development"),
            correctIndex = 3,
            explanation = "پسوند ment اسم‌ساز است: development یعنی «پیشرفت، توسعه». careful صفت است (ful)، quickly قید است (ly) و develop فعل است."
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = BOOK_TITLE,
        chapterNumber = 1,
        chapterTitle = FOLDER_TITLE,
        sectionNumber = 4,
        keyPoints = listOf(
            "فرهنگ لغت الفبایی است؛ اگر حرف اول یکی بود حرف دوم را ببین.",
            "معنی درست را با نوع کلمه در جمله انتخاب کن، نه اولین معنی.",
            "پسوند، نوع کلمه را لو می‌دهد.",
            "معنی کلمهٔ ناآشنا را با سرنخ تعریف، مثال، تضاد یا توضیح حدس بزن."
        ),
        examTraps = listOf(
            "less ضدِ ful است: careless یعنی بی‌دقت، careful یعنی بادقت.",
            "بعد از but یا unlike، معنی کلمه برعکسِ کلمهٔ قبلی است."
        ),
        glossary = listOf(
            GlossaryItem("فرهنگ لغت (dictionary)", "کتاب یا برنامه‌ای که معنی کلمه‌ها را به ترتیب الفبا دارد"),
            GlossaryItem("مدخل", "همهٔ اطلاعات زیر یک کلمه در فرهنگ لغت"),
            GlossaryItem("اسم (noun)", "نام آدم، چیز، جا یا مفهوم"),
            GlossaryItem("صفت (adjective)", "کلمه‌ای که حالت اسم را می‌گوید"),
            GlossaryItem("قید (adverb)", "کلمه‌ای که می‌گوید کار چطور، کی یا کجا انجام شد"),
            GlossaryItem("پسوند", "تکه‌ای که به آخر کلمه می‌چسبد"),
            GlossaryItem("پیشوند", "تکه‌ای که به اول کلمه می‌چسبد"),
            GlossaryItem("خانوادهٔ کلمه", "کلمه‌هایی که از یک ریشه ساخته شده‌اند"),
            GlossaryItem("سرنخ", "نشانه‌ای در جمله که معنی را لو می‌دهد")
        )
    )

    private fun l05() = ZeroLesson(
        id = "found1406-en-22-passive-pattern",
        subjectId = "english",
        orderIndex = 746,
        levelBadge = "پایه از صفر مطلق (تألیفی)",
        title = "پایه از صفر — گام ۵: الگوی مجهول (Passive): «ساخته شد» به‌جای «ساخت»",
        subtitle = "مجهول یعنی کار مهم است، نه کننده‌اش. با یک الگوی سه‌قدمی (مفعول جلو، be با همان زمان، V3) هر جملهٔ معلوم را مجهول می‌کنی؛ از حال ساده و گذشته تا حال کامل و همراه can و should، همان‌ها که در Vision 3 می‌آیند.",
        estimatedMinutes = 25,
        whyStudentsStruggle = "مجهول در Vision 3 دو بار می‌آید (درس ۱ و درس ۳) و در امتحان نهایی معمولاً هم به شکل «شکل درست فعل را بنویس» و هم به شکل «این جمله را مجهول کن» سؤال دارد. سختی‌اش این است که be را «است» ترجمه می‌کنیم و نمی‌بینیم معنی «شدن» می‌دهد.",
        steps = listOf(
            ZeroStep(
                stepNumber = 1,
                title = "ایدهٔ مجهول به زبان ساده",
                simpleExplanation = "• جملهٔ «معلوم»: معلوم است چه کسی کار را کرده. «علی پنجره را شکست.» Ali broke the window.\n• جملهٔ «مجهول»: کار و چیزی که کار رویش انجام شده مهم است، نه کننده. «پنجره شکسته شد.» The window was broken.\n• کی مجهول می‌گوییم؟ وقتی کننده را نمی‌دانیم (کیفم دزدیده شد)، مهم نیست (این خانه در ۱۳۵۰ ساخته شد) یا معلوم است (نامه‌ها هر روز تحویل داده می‌شوند).\n• در فارسی هم دقیقاً همین را داریم: «شد» و «می‌شود».",
                visualDiagramText = "جمله | چه چیزی مهم است\nAli broke the window. | علی (کننده)\nThe window was broken. | پنجره (چیزی که کار رویش انجام شد)",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 2,
                title = "الگوی سه‌قدمی ساختن مجهول",
                simpleExplanation = "• قدم ۱: مفعول جملهٔ معلوم را بیاور اول جمله؛ حالا فاعل جدید است.\n• قدم ۲: یک be بگذار که زمانش دقیقاً همان زمان جملهٔ معلوم باشد و با فاعل جدید (مفرد یا جمع) جور شود.\n• قدم ۳: فعل اصلی را V3 کن.\n• اگر خواستی کننده را بگویی، آخر جمله با by بیاور: by Ali (توسط علی).\n• مثال: Ali wrote this poem. ← This poem was written by Ali. (این شعر توسط علی نوشته شد.)",
                visualDiagramText = "معلوم | Ali | wrote | this poem\nمجهول | This poem | was written | by Ali\nنقش | فاعل جدید | be + V3 | کنندهٔ قبلی",
                memoryTrick = "«مفعول جلو، be هم‌زمان، فعل V3.»"
            ),
            ZeroStep(
                stepNumber = 3,
                title = "جدول مجهول در زمان‌های کتاب",
                simpleExplanation = "• زمان را فقط be نشان می‌دهد؛ فعل اصلی همیشه V3 است.\n• حال ساده: They clean the room. ← The room is cleaned. (تمیز می‌شود)\n• گذشتهٔ ساده: They cleaned the room. ← The room was cleaned. (تمیز شد)\n• حال کامل: They have cleaned the room. ← The room has been cleaned. (تمیز شده است)\n• با فعل وجهی (Vision 3 درس ۳): They must clean the room. ← The room must be cleaned. (باید تمیز شود)\n• آینده هم مثل فعل وجهی است: The room will be cleaned. (تمیز خواهد شد)",
                visualDiagramText = "زمان | مجهول | ترجمه\nحال ساده | is / are + V3 | تمیز می‌شود\nگذشتهٔ ساده | was / were + V3 | تمیز شد\nحال کامل | has / have been + V3 | تمیز شده است\nفعل وجهی | can / must / should + be + V3 | باید تمیز شود\nآینده | will be + V3 | تمیز خواهد شد",
                memoryTrick = "«بعد از can و will، be ساده؛ بعد از have، been.»"
            ),
            ZeroStep(
                stepNumber = 4,
                title = "be با فاعل جدید جور می‌شود",
                simpleExplanation = "• فاعل جدید همان مفعول قبلی است؛ مفرد یا جمع بودنش be را تعیین می‌کند.\n• The room is cleaned. ولی The rooms are cleaned.\n• گذشته: The letter was sent. ولی The letters were sent.\n• حال کامل: The house has been sold. ولی The houses have been sold.",
                visualDiagramText = "",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 5,
                title = "سر جلسهٔ امتحان: فاعل کار را می‌کند یا کار روی او انجام می‌شود؟",
                simpleExplanation = "• این بهترین سؤال برای تشخیص است: از خودت بپرس «آیا این فاعل می‌تواند این کار را انجام بدهد؟»\n• The book ___ in 1990. (write) کتاب که چیزی نمی‌نویسد؛ نوشته می‌شود. پس مجهول: was written.\n• The boy ___ a letter. (write) پسر می‌نویسد؛ پس معلوم: wrote.\n• نشانه‌های کمکی: وجود by + کننده، و فاعلی که چیز است (نامه، خانه، چای، کتاب) با فعلی که کننده می‌خواهد.",
                visualDiagramText = "",
                memoryTrick = "«چیزها کار نمی‌کنند؛ روی‌شان کار انجام می‌شود.»"
            ),
            ZeroStep(
                stepNumber = 6,
                title = "فعل‌هایی که مجهول نمی‌شوند",
                simpleExplanation = "• فقط فعلی مجهول می‌شود که مفعول داشته باشد (چیزی را کاری کند).\n• happen (اتفاق افتادن)، arrive (رسیدن)، die (مردن)، sleep (خوابیدن)، come (آمدن) مفعول ندارند، پس مجهول ندارند.\n• غلط: The accident was happened. درست: The accident happened. (تصادف اتفاق افتاد.)",
                visualDiagramText = "",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 7,
                title = "ترجمهٔ دقیق مجهول",
                simpleExplanation = "• is / are + V3 ← «می‌شود / می‌شوند»: Tea is grown in Gilan. (در گیلان چای کشت می‌شود.)\n• was / were + V3 ← «شد / شدند»: The bridge was built in 1960. (پل در ۱۹۶۰ ساخته شد.)\n• has / have been + V3 ← «شده است»: The work has been done. (کار انجام شده است.)\n• should be + V3 ← «باید + فعل + شود»: Water should be saved. (آب باید صرفه‌جویی شود.)\n• هیچ‌وقت is را در مجهول «است» ترجمه نکن؛ معنی‌اش «می‌شود» است.",
                visualDiagramText = "",
                memoryTrick = ""
            )
        ),
        goldenFormulas = listOf(
            "مجهول = be + V3",
            "زمان را be نشان می‌دهد: is / was / has been / will be / must be",
            "کننده (اگر لازم بود) = by + کننده، آخر جمله",
            "فعل بی‌مفعول (happen، arrive، die) مجهول ندارد."
        ),
        workedExamples = listOf(
            WorkedExample(
                question = "زمان و نوع این جمله را بگو و ترجمه کن: Tea is grown in the north of Iran.",
                stepByStepSolution = "۱. امضا: is + V3 (grown).\n۲. be + V3 یعنی مجهول، و is یعنی حال ساده.\nترجمه: «در شمال ایران چای کشت می‌شود.»",
                commonTrapAlert = "دام: ترجمهٔ «چای رشد است»؛ is در مجهول یعنی «می‌شود»."
            ),
            WorkedExample(
                question = "مجهول کن: Ali wrote this poem.",
                stepByStepSolution = "۱. مفعول this poem را جلو بیاور.\n۲. wrote گذشتهٔ ساده است و فاعل جدید مفرد؛ پس was.\n۳. write ← written.\n۴. کننده با by.\nجواب: This poem was written by Ali.",
                commonTrapAlert = "دام: This poem was wrote؛ بعد از be فقط V3."
            ),
            WorkedExample(
                question = "مجهول کن: They have built a new hospital.",
                stepByStepSolution = "۱. مفعول a new hospital جلو.\n۲. حال کامل: have / has + been. فاعل جدید مفرد است، پس has been.\n۳. build ← built.\nجواب: A new hospital has been built.",
                commonTrapAlert = "دام: have been built؛ hospital مفرد است و has می‌خواهد."
            ),
            WorkedExample(
                question = "مجهول کن: We should save energy.",
                stepByStepSolution = "۱. مفعول energy جلو.\n۲. فعل وجهی should می‌ماند و بعدش be ساده می‌آید.\n۳. save ← saved.\nجواب: Energy should be saved. (انرژی باید صرفه‌جویی شود.)",
                commonTrapAlert = "دام: should is saved یا should been saved؛ بعد از should فقط be."
            ),
            WorkedExample(
                question = "غلط را پیدا کن: The accident was happened at 8 o'clock.",
                stepByStepSolution = "۱. happen مفعول ندارد (کسی چیزی را happen نمی‌کند).\n۲. فعلی که مفعول ندارد مجهول نمی‌شود.\nجواب: The accident happened at 8 o'clock.",
                commonTrapAlert = "دام: چون در فارسی می‌گوییم «اتفاق افتاد» فکر کنی کار روی تصادف انجام شده."
            ),
            WorkedExample(
                question = "سؤال امتحان نهایی: Complete with the correct form of the verb.\nGolestan Palace ___ by many tourists every year. (visit)",
                stepByStepSolution = "۱. کاخ کسی را بازدید نمی‌کند؛ بازدید می‌شود. نشانهٔ by many tourists هم مجهول را تأیید می‌کند.\n۲. every year یعنی حال ساده، و Golestan Palace مفرد است؛ پس is + V3.\n۳. visit باقاعده است: visited.\nجواب: is visited.",
                commonTrapAlert = "دام: فقط visited بنویسی؛ مجهول بدون be ساخته نمی‌شود و نمرهٔ کامل نمی‌گیرد."
            )
        ),
        miniCheck = MiniCheckQuestion(
            question = "These letters ___ yesterday.",
            options = listOf("were sent", "sent", "are sent", "have sent"),
            correctIndex = 0,
            explanation = "نامه‌ها خودشان چیزی نمی‌فرستند؛ فرستاده می‌شوند، پس مجهول. yesterday یعنی گذشته و letters جمع است: were + V3 یعنی were sent."
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = BOOK_TITLE,
        chapterNumber = 1,
        chapterTitle = FOLDER_TITLE,
        sectionNumber = 5,
        keyPoints = listOf(
            "مجهول وقتی است که کار و چیزی که کار رویش انجام شده مهم است، نه کننده.",
            "سه قدم: مفعول جلو، be با همان زمان، فعل اصلی V3.",
            "بعد از فعل وجهی be ساده و در حال کامل been می‌آید.",
            "فعل بی‌مفعول مجهول نمی‌شود."
        ),
        examTraps = listOf(
            "be در مجهول «می‌شود / شد» ترجمه می‌شود، نه «است».",
            "be باید با فاعل جدید (مفرد یا جمع) جور شود: The rooms are cleaned."
        ),
        glossary = listOf(
            GlossaryItem("معلوم (Active)", "جمله‌ای که کنندهٔ کار در آن فاعل است"),
            GlossaryItem("مجهول (Passive)", "جمله‌ای که چیزِ کاردیده فاعل است و فعل با be + V3 می‌آید"),
            GlossaryItem("کننده", "کسی که کار را انجام داده؛ در مجهول با by می‌آید"),
            GlossaryItem("فعل وجهی (Modal)", "فعل‌هایی مثل can، must، should، may که امکان یا لزوم را می‌گویند"),
            GlossaryItem("V3", "قسمت سوم فعل"),
            GlossaryItem("فعل بی‌مفعول", "فعلی که روی چیزی انجام نمی‌شود، مثل happen و arrive")
        )
    )

    private fun l06() = ZeroLesson(
        id = "found1406-en-23-conditionals-relatives",
        subjectId = "english",
        orderIndex = 747,
        levelBadge = "پایه از صفر مطلق (تألیفی)",
        title = "پایه از صفر — گام ۶: جمله‌های دوتکه: شرطی (If) و جملهٔ موصولی (who، which، that)",
        subtitle = "جملهٔ دوتکه یعنی یک جملهٔ اصلی و یک تکهٔ وابسته که با یک «چسب» به آن وصل شده. دو چسب مهم کتاب را از صفر یاد می‌گیری: if برای شرط (نوع اول در Vision 2 و نوع دوم در Vision 3) و who / whom / which / that برای «که» (Vision 3).",
        estimatedMinutes = 30,
        whyStudentsStruggle = "جملهٔ بلند با if یا who وسطش، برای مبتدی یک دیوار است: نمی‌داند جملهٔ اصلی کجاست. به‌علاوه شرطی نوع دوم گذشته به نظر می‌رسد ولی معنی حال می‌دهد و همین گیج‌کننده است.",
        steps = listOf(
            ZeroStep(
                stepNumber = 1,
                title = "جملهٔ دوتکه و کلمهٔ چسب",
                simpleExplanation = "• بعضی جمله‌ها از دو تکه درست شده‌اند: یک تکهٔ «اصلی» که خودش جمله است، و یک تکهٔ «وابسته» که تنها معنی کامل ندارد.\n• تکهٔ وابسته همیشه با یک کلمهٔ چسب شروع می‌شود: if (اگر)، who / which / that (که)، when (وقتی)، because (چون).\n• مثال: If it rains, we will stay home. تکهٔ وابسته: If it rains. تکهٔ اصلی: we will stay home.\n• اول کلمهٔ چسب را پیدا کن؛ تکهٔ وابسته از آنجا شروع می‌شود.",
                visualDiagramText = "",
                memoryTrick = "«چسب را پیدا کن؛ جمله دو نصف می‌شود.»"
            ),
            ZeroStep(
                stepNumber = 2,
                title = "شرطی نوع اول: شرطِ ممکن در آینده (Vision 2 درس ۳)",
                simpleExplanation = "• وقتی چیزی واقعاً ممکن است اتفاق بیفتد و نتیجه‌اش را می‌گوییم.\n• الگو: If + حال ساده، will + V1.\n• If you study hard, you will pass the exam. (اگر سخت درس بخوانی، در امتحان قبول می‌شوی.)\n• ببین: در تکهٔ if فعل حال ساده است (study)، نه will. will فقط در تکهٔ نتیجه.\n• ترتیب را می‌شود عوض کرد: You will pass if you study hard. وقتی if اول بیاید، بین دو تکه کاما می‌گذاریم.",
                visualDiagramText = "تکهٔ if | تکهٔ نتیجه\nحال ساده | will + V1\nIf it rains, | we will stay home.\nاگر باران ببارد، | در خانه می‌مانیم.",
                memoryTrick = "«if با حال، نتیجه با will.»"
            ),
            ZeroStep(
                stepNumber = 3,
                title = "شرطی نوع دوم: خیال و آرزو در زمان حال (Vision 3 درس ۲)",
                simpleExplanation = "• وقتی چیزی الان واقعی نیست و فقط خیالش را می‌کنیم.\n• الگو: If + گذشتهٔ ساده، would (یا could) + V1.\n• If I had wings, I would fly. (اگر بال داشتم، پرواز می‌کردم.) الان بال ندارم؛ خیال است.\n• نکتهٔ مهم: فعل گذشته است (had) ولی معنی حال است. «گذشته» اینجا یعنی «دور از واقعیت».\n• با be معمولاً برای همه were می‌آید: If I were you, I would rest. (اگر جای تو بودم، استراحت می‌کردم.)",
                visualDiagramText = "نوع | تکهٔ if | تکهٔ نتیجه | معنی\nاول | حال ساده | will + V1 | ممکن و واقعی\nدوم | گذشتهٔ ساده | would / could + V1 | خیالی، الان واقعی نیست",
                memoryTrick = "«will یعنی واقعی؛ would یعنی خیالی.»"
            ),
            ZeroStep(
                stepNumber = 4,
                title = "جملهٔ موصولی: «که» در انگلیسی",
                simpleExplanation = "• گاهی می‌خواهیم دربارهٔ یک اسم توضیح بدهیم: «مردی که کنار ما زندگی می‌کند، دکتر است.»\n• در انگلیسی به جای «که» یکی از این‌ها را می‌گذاریم:\n• who: برای انسان، وقتی خودش کار را می‌کند: The man who lives next door is a doctor.\n• whom: برای انسان، وقتی کار روی او انجام می‌شود (بعدش یک فاعل دیگر می‌آید): The teacher whom we met was kind.\n• which: برای چیز و حیوان: The book which I bought is interesting.\n• that: هم برای انسان و هم برای چیز: The book that I bought / The man that lives next door.\n• جملهٔ موصولی درست بعد از اسمی می‌آید که توضیحش می‌دهد.",
                visualDiagramText = "کلمه | برای | مثال\nwho | انسان (کننده) | the man who lives here\nwhom | انسان (کاردیده) | the teacher whom we met\nwhich | چیز و حیوان | the book which I bought\nthat | هر دو | the car that I like",
                memoryTrick = "«who برای آدم، which برای چیز، that برای هر دو.»"
            ),
            ZeroStep(
                stepNumber = 5,
                title = "ترفند پرانتز: جملهٔ اصلی را پیدا کن",
                simpleExplanation = "• تکهٔ موصولی را در ذهنت داخل پرانتز بگذار. آنچه بیرون می‌ماند، جملهٔ اصلی است.\n• The girl (who won the prize) is my sister.\n• بیرون پرانتز: The girl is my sister. یعنی «آن دختر خواهر من است».\n• داخل پرانتز توضیح است: «که جایزه را برد».\n• ترجمهٔ کامل: «دختری که جایزه را برد خواهر من است.»\n• فعل اصلی is است، نه won. این همان روش «اول فعل را پیدا کن» در گام ۱ است.",
                visualDiagramText = "",
                memoryTrick = ""
            ),
            ZeroStep(
                stepNumber = 6,
                title = "اشتباه‌های رایج در این دو الگو",
                simpleExplanation = "• will در تکهٔ if نمی‌آید: If it will rain غلط است.\n• در شرطی نوع دوم، تکهٔ نتیجه will نمی‌گیرد: If I had money, I will buy غلط است؛ باید would buy.\n• بعد از who فاعل را تکرار نکن: The man who he lives here غلط است؛ who خودش جای he نشسته.\n• بعد از which مفعول را تکرار نکن: The book which I bought it غلط است.",
                visualDiagramText = "",
                memoryTrick = ""
            )
        ),
        goldenFormulas = listOf(
            "شرطی نوع اول: If + حال ساده، will + V1",
            "شرطی نوع دوم: If + گذشتهٔ ساده، would / could + V1",
            "who انسان، whom انسانِ کاردیده، which چیز، that هر دو",
            "تکهٔ موصولی را در پرانتز بگذار تا جملهٔ اصلی پیدا شود."
        ),
        workedExamples = listOf(
            WorkedExample(
                question = "کامل کن: If you study hard, you ___ the exam. (pass)",
                stepByStepSolution = "۱. تکهٔ if حال ساده است (study).\n۲. پس شرطی نوع اول؛ نتیجه با will + V1.\nجواب: will pass.",
                commonTrapAlert = "دام: would pass؛ would مال شرطی خیالی است."
            ),
            WorkedExample(
                question = "کامل کن: If I ___ a car, I would drive to Shiraz. (have)",
                stepByStepSolution = "۱. نتیجه would دارد؛ پس شرطی نوع دوم.\n۲. تکهٔ if گذشتهٔ ساده می‌خواهد: have ← had.\nجواب: had؛ «اگر ماشین داشتم، تا شیراز رانندگی می‌کردم» (ولی ندارم).",
                commonTrapAlert = "دام: has یا will have."
            ),
            WorkedExample(
                question = "ترجمه کن: If I were rich, I would help poor people.",
                stepByStepSolution = "۱. were و would، پس شرطی نوع دوم، یعنی خیالی در زمان حال.\n۲. ترجمه با الگوی «اگر بودم، می‌کردم».\nجواب: «اگر ثروتمند بودم، به مردم فقیر کمک می‌کردم.»",
                commonTrapAlert = "دام: ترجمهٔ «اگر ثروتمند هستم، کمک خواهم کرد»؛ این شرطی نوع اول است، نه دوم."
            ),
            WorkedExample(
                question = "دو جمله را با یک کلمهٔ موصولی وصل کن: I have a friend. He speaks French.",
                stepByStepSolution = "۱. He همان a friend است و انسان است و خودش کار (حرف زدن) را می‌کند.\n۲. پس who جای He می‌نشیند.\nجواب: I have a friend who speaks French. (دوستی دارم که فرانسه حرف می‌زند.)",
                commonTrapAlert = "دام: I have a friend who he speaks French؛ he تکرار شده."
            ),
            WorkedExample(
                question = "کامل کن: The dictionary ___ I bought yesterday is very useful.\n(who / which / whom / where)",
                stepByStepSolution = "۱. اسم قبل از جای خالی dictionary است: چیز، نه انسان.\n۲. برای چیز which (یا that).\nجواب: which. جملهٔ اصلی: The dictionary is very useful.",
                commonTrapAlert = "دام: who؛ who فقط برای انسان است."
            ),
            WorkedExample(
                question = "سؤال امتحان نهایی: Complete with the correct form of the verb.\nIf he ___ more free time, he would visit his grandparents more often. (have)",
                stepByStepSolution = "۱. تکهٔ نتیجه would visit دارد، پس شرطی نوع دوم.\n۲. تکهٔ if گذشتهٔ ساده می‌خواهد.\n۳. have / had / had؛ گذشتهٔ ساده had است.\nجواب: had.",
                commonTrapAlert = "دام: نوشتن would have یا has؛ would در تکهٔ if نمی‌آید و has مال شرطی نوع اول است."
            )
        ),
        miniCheck = MiniCheckQuestion(
            question = "The woman ___ is talking to my mother is our new neighbor.",
            options = listOf("which", "who", "whom", "what"),
            correctIndex = 1,
            explanation = "اسم قبل از جای خالی woman است (انسان) و خودش کار را انجام می‌دهد (is talking)، پس who. which برای چیز است، whom برای انسانی که کار روی او انجام می‌شود و what کلمهٔ موصولی بعد از اسم نیست."
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = BOOK_TITLE,
        chapterNumber = 1,
        chapterTitle = FOLDER_TITLE,
        sectionNumber = 6,
        keyPoints = listOf(
            "جملهٔ دوتکه با کلمهٔ چسب (if، who، which، that) شناخته می‌شود.",
            "شرطی نوع اول ممکن و واقعی است؛ نوع دوم خیالی است و با گذشته ساخته می‌شود.",
            "who / whom برای انسان، which برای چیز، that برای هر دو.",
            "بعد از کلمهٔ موصولی، فاعل یا مفعولِ تکراری نمی‌آید."
        ),
        examTraps = listOf(
            "will هیچ‌وقت در تکهٔ if نمی‌آید.",
            "گذشته بودنِ فعل در شرطی نوع دوم یعنی خیالی بودن، نه زمان گذشته.",
            "whom وقتی می‌آید که بعدش یک فاعل دیگر باشد: whom we met."
        ),
        glossary = listOf(
            GlossaryItem("جملهٔ شرطی", "جمله‌ای با if که شرط و نتیجه دارد"),
            GlossaryItem("جملهٔ موصولی", "تکه‌ای که با who، which یا that دربارهٔ یک اسم توضیح می‌دهد"),
            GlossaryItem("کلمهٔ موصولی", "who، whom، which، that؛ معادل «که» در فارسی"),
            GlossaryItem("تکهٔ اصلی", "قسمتی از جمله که خودش جملهٔ کامل است"),
            GlossaryItem("تکهٔ وابسته", "قسمتی که با کلمهٔ چسب شروع می‌شود و تنها معنی کامل ندارد"),
            GlossaryItem("would", "کمکی برای نتیجهٔ خیالی؛ «می‌کردم»")
        )
    )

    private fun l07() = ZeroLesson(
        id = "found1406-en-24-cloze-reading-elimination",
        subjectId = "english",
        orderIndex = 748,
        levelBadge = "پایه از صفر مطلق (تألیفی)",
        title = "پایه از صفر — گام ۷: امتحان نهایی انگلیسی قدم‌به‌قدم",
        subtitle = "برگهٔ امتحان نهایی زبان دوازدهم (Vision 3 به‌علاوهٔ مرور پایه‌های قبل) را بخش‌به‌بخش باز می‌کنیم: جای خالی واژگان، جور کردن تعریف، املا، گرامر، مرتب کردن کلمه‌ها، بازنویسی (مثل مجهول کردن)، کلوز، درک مطلب با درست و غلط و جواب کوتاه، و نوشتن جمله و پاراگراف. برای هر بخش می‌گوییم چطور جواب بدهی که نمره‌اش کامل حساب شود.",
        estimatedMinutes = 30,
        whyStudentsStruggle = "امتحان نهایی تستی نیست؛ جواب را خودت می‌نویسی. کسی که پایه‌اش ضعیف است برگه را باز می‌کند، یک صفحه سؤال انگلیسی می‌بیند و فکر می‌کند هیچ‌چیز بلد نیست. ولی هر بخش یک دستورالعمل ثابت دارد که هر سال تکرار می‌شود؛ وقتی بدانی هر بخش دقیقاً چه می‌خواهد، خیلی از نمره‌ها فقط با دقت و مرتب نوشتن به دست می‌آید.",
        steps = listOf(
            ZeroStep(
                stepNumber = 1,
                title = "نقشهٔ برگهٔ امتحان نهایی",
                simpleExplanation = "• امتحان نهایی زبان کتبی است و برگه از ۴۰ نمره تصحیح می‌شود؛ آخر سر نمره نصف می‌شود و از ۲۰ در کارنامه می‌آید.\n• پنج بخش دارد: شنیداری (Listening)، واژگان (Vocabulary)، دستور زبان (Grammar)، درک مطلب (Reading) و نگارش (Writing).\n• بخش شنیداری معمولاً اول جلسه با پخش فایل صوتی برگزار می‌شود؛ بقیهٔ برگه کتبی است.\n• درک مطلب معمولاً بیشترین سهم را دارد (حدود ۱۰ نمره از ۴۰). بارم دقیق هر بخش ممکن است سال‌به‌سال کمی عوض شود؛ آخرین بارم‌بندی را از دبیرت یا نمونه سؤال‌های سال قبل ببین.\n• بیشترِ سؤال‌ها از درس‌های Vision 3 است، ولی گرامر و واژه‌های پایه‌های قبل هم لازم می‌شود.\n• هر سؤال یک «دستورالعمل» انگلیسی بالای خودش دارد؛ اول همان را بفهم.",
                visualDiagramText = "بخش | نوع سؤال‌ها\nVocabulary | جای خالی با کلمه‌های جعبه، جور کردن تعریف، املا\nGrammar | شکل درست فعل، انتخاب، مرتب کردن، بازنویسی\nReading | کلوز، درست و غلط، جواب کوتاه، مرجع ضمیر\nWriting | ترکیب جمله، نشانه‌گذاری، نوشتن جمله و پاراگراف",
                memoryTrick = "«دستورالعمل را بخوان، بعد جواب بنویس.»"
            ),
            ZeroStep(
                stepNumber = 2,
                title = "واژگان: جای خالی با کلمه‌های جعبه، و جور کردن تعریف",
                simpleExplanation = "• دستورالعمل رایج: Fill in the blanks with the words in the box. There is one extra word. یعنی «جاهای خالی را با کلمه‌های جعبه پر کن؛ یک کلمه اضافه است».\n• قدم ۱: نوع کلمهٔ لازم را از جایش بفهم (گام ۴): بعد از the اسم، بعد از very صفت، بعد از فاعل فعل.\n• قدم ۲: اول جاهایی را پر کن که مطمئنی؛ هر کلمه را که استفاده کردی در جعبه خط بزن.\n• قدم ۳: کلمه را دقیقاً همان‌طور که در جعبه است بنویس؛ اگر جمله s یا ed می‌خواهد، به معنی و فاعل دقت کن.\n• جور کردن تعریف (Match the definitions with the words): تعریف انگلیسی کوتاه را بخوان و دنبال کلیدِ معنی بگرد (a person who، a place where، to make something).\n• a person who ← کلمه آدم است؛ a place where ← جا است؛ to + فعل ← کلمه فعل است. همین نصف گزینه‌ها را کنار می‌زند.",
                visualDiagramText = "تعریف شروع می‌شود با | کلمه چیست\na person who | یک آدم (مثل doctor)\na place where | یک جا (مثل library)\nto + فعل | یک فعل (مثل protect)\nnot + صفت | یک صفت منفی (مثل unhappy)",
                memoryTrick = "«کلمهٔ مصرف‌شده را خط بزن؛ آخر کار یکی باید اضافه بماند.»"
            ),
            ZeroStep(
                stepNumber = 3,
                title = "املا: حرف‌های جاافتاده را کامل کن",
                simpleExplanation = "• دستورالعمل رایج: Complete the words with the missing letters. یک کلمه با چند جای خالی، کنار یک جمله یا تصویر.\n• قدم ۱: از جمله بفهم کلمه چیست (معنی).\n• قدم ۲: کلمه را آرام در ذهنت بخوان و حرف‌ها را یکی‌یکی بشمار؛ تعداد خط‌ها باید با حرف‌های جاافتاده جور شود.\n• قدم ۳: کل کلمه را دوباره بنویس، نه فقط حرف‌ها، مگر دستورالعمل گفته باشد فقط حرف‌ها را بنویس.\n• جاهای دردسرساز: حرف‌های بی‌صدا که خوانده نمی‌شوند (know، write، listen)، حرف‌های دوتایی (different، address)، و ie و ei (believe، receive).\n• روش تمرین: هر کلمهٔ جدید درس را یک بار بخوان، بپوشان، بنویس، و با کتاب مقایسه کن.",
                visualDiagramText = "کلمه | حرف دردسرساز\nknow | k خوانده نمی‌شود\nlisten | t خوانده نمی‌شود\ndifferent | ff دوتایی\nbelieve | ie",
                memoryTrick = "«بخوان، بپوشان، بنویس، مقایسه کن.»"
            ),
            ZeroStep(
                stepNumber = 4,
                title = "گرامر: شکل درست فعل و انتخاب جواب",
                simpleExplanation = "• دستورالعمل رایج: Complete the sentences with the correct form of the verbs in parentheses. یعنی «شکل درست فعل داخل پرانتز را بنویس».\n• قدم ۱: کلمهٔ درست قبل از جای خالی را ببین (جدول گام ۲): did و can و to ← V1؛ have ← V3؛ be در حال ← V-ing؛ be در معنی «شدن» ← V3.\n• قدم ۲: نشانهٔ زمان را پیدا کن (yesterday، since، now، every day) و فاعل را ببین: مفرد است یا جمع؟ چیز است یا آدم؟ (برای مجهول، گام ۵).\n• قدم ۳: اگر لازم است کمکی هم اضافه کن: (visit) در Tea ___ in Gilan ← is grown، نه فقط grown.\n• نوع دوم: Choose the correct answer. دو یا چند شکل داده‌اند؛ همان قدم‌ها را برو و فقط یکی را بنویس یا دورش خط بکش.\n• املای فعل هم جزو جواب است: studying، stopped، written.",
                visualDiagramText = "",
                memoryTrick = "«کلمهٔ قبل، نشانهٔ زمان، فاعل؛ بعد بنویس.»"
            ),
            ZeroStep(
                stepNumber = 5,
                title = "مرتب کردن کلمه‌ها و بازنویسی جمله",
                simpleExplanation = "• مرتب کردن (Put the words in the correct order / Unscramble): کلمه‌ها با / جدا شده‌اند.\n• قدم‌ها (گام ۱): فاعل را پیدا کن؛ فعل را بلافاصله بعدش بگذار؛ بعد مفعول، مکان، زمان. اگر علامت سؤال داده‌اند، کمکی را اول بیاور.\n• کلمه‌ای که حرف اولش بزرگ است معمولاً اول جمله می‌آید. جمله را با حرف بزرگ شروع کن و با نقطه یا علامت سؤال تمام کن. همهٔ کلمه‌ها را استفاده کن، نه بیشتر و نه کمتر.\n• بازنویسی (Rewrite the sentence / Change into passive): جمله را با ساختار تازه دوباره بنویس و معنی را عوض نکن.\n• معلوم به مجهول (گام ۵): مفعول جلو، be با همان زمان و جور با فاعل جدید، فعل V3، و اگر لازم بود by + کننده.\n• بازنویسی‌های دیگر: وصل کردن دو جمله با who / which (گام ۶)، یا ساختن جملهٔ شرطی از دو جمله.",
                visualDiagramText = "معلوم | مجهول\nThey clean the room. | The room is cleaned.\nThey cleaned the room. | The room was cleaned.\nThey have cleaned the room. | The room has been cleaned.\nThey must clean the room. | The room must be cleaned.",
                memoryTrick = "«همهٔ کلمه‌ها، حرف بزرگ اول، نقطهٔ آخر.»"
            ),
            ZeroStep(
                stepNumber = 6,
                title = "کلوز: متن کوتاه با چند جای خالی",
                simpleExplanation = "• دستورالعمل رایج: Read the passage and fill in the blanks with the words in the box یا Choose the best answer.\n• قدم ۱: متن را یک بار سریع بخوان فقط برای اینکه بفهمی دربارهٔ چیست؛ سر جای خالی‌ها نایست.\n• قدم ۲: برای هر جای خالی، جملهٔ خودش و یک جملهٔ قبل و بعدش را دقیق بخوان.\n• قدم ۳: نوع کلمه را از جایش بفهم (اسم، فعل، صفت، کلمهٔ ربط).\n• قدم ۴: اگر جای خالی بین دو جمله است، رابطه را پیدا کن: but و however ← تضاد؛ because ← دلیل؛ so ← نتیجه؛ for example ← مثال؛ and ← اضافه.\n• قدم ۵: آخر کار کل متن را با کلمه‌هایت یک بار بخوان؛ باید روان و منطقی باشد.",
                visualDiagramText = "رابطهٔ دو جمله | کلمهٔ ربط\nتضاد | but، however\nدلیل | because\nنتیجه | so\nمثال | for example\nاضافه | and، also",
                memoryTrick = "«قبل و بعد را بخوان؛ بپرس: ضد است؟ دلیل است؟ نتیجه است؟»"
            ),
            ZeroStep(
                stepNumber = 7,
                title = "درک مطلب: درست و غلط، جواب کوتاه، مرجع ضمیر",
                simpleExplanation = "• اول سؤال‌ها را بخوان، بعد متن؛ تا بدانی دنبال چه می‌گردی.\n• درست و غلط (True / False): جمله را با متن مقایسه کن. فقط اگر متن همان را گفته True بنویس؛ اگر متن خلافش را گفته False. به کلمه‌های all، always، never، only دقت کن؛ یک کلمه می‌تواند جمله را غلط کند. کلمهٔ True یا False را کامل و خوانا بنویس.\n• جواب کوتاه (Answer the questions): کلمهٔ کلیدی سؤال (اسم، عدد، سال) را در متن پیدا کن. جواب را از همان جمله بردار و کوتاه بنویس. اگر سؤال با Why است، دلیل را بنویس (معمولاً بعد از because)؛ اگر با When است، زمان را.\n• مرجع ضمیر (What does it refer to?): برو قبل از ضمیر و نزدیک‌ترین اسمی را پیدا کن که در مفرد و جمع و معنی جور باشد.\n• پیدا کردن کلمه (Find a word in the passage that means): در پاراگرافی که گفته‌اند دنبال کلمه‌ای با همان نوع (اسم، فعل، صفت) بگرد.\n• چندگزینه‌ای‌های درک مطلب (ایدهٔ اصلی): گزینهٔ خیلی جزئی، خیلی کلی، ضد متن و نیامده را حذف کن.",
                visualDiagramText = "نوع سؤال | کجا را نگاه کن\nTrue / False | جملهٔ هم‌معنی در متن\nWhy | بعد از because یا so\nWhen / Where | زمان یا مکان در متن\nit / they | اسم مناسبِ قبل از ضمیر\nFind a word | پاراگرافی که گفته‌اند",
                memoryTrick = "«جواب در متن است، نه در ذهن تو.»"
            ),
            ZeroStep(
                stepNumber = 8,
                title = "نگارش، و ریزه‌کاری‌هایی که نمره را نگه می‌دارد",
                simpleExplanation = "• ترکیب جمله (Combine the sentences): دو جملهٔ ساده را با and، but، or، so یا because وصل کن. قبل از and و but و so وقتی دو جملهٔ کامل را وصل می‌کنند معمولاً کاما می‌آید: I was tired, so I went to bed.\n• نشانه‌گذاری (Punctuation): اول جمله و اسم خاص (Ali، Iran، Tehran) و I همیشه حرف بزرگ؛ آخر جملهٔ خبری نقطه و آخر سؤال علامت سؤال.\n• نوشتن جمله یا پاراگراف کوتاه: جمله‌های ساده و درست بنویس، نه جملهٔ بلند و پرغلط. یک جملهٔ اول که موضوع را می‌گوید، دو یا سه جملهٔ توضیح یا مثال، و یک جملهٔ پایانی کافی است.\n• از گرامرهای امن استفاده کن: حال ساده، گذشتهٔ ساده، can، will. هر جمله: فاعل + فعل + بقیه.\n• هیچ سؤالی را خالی نگذار؛ جواب ناقص هم ممکن است بخشی از نمره را بگیرد.\n• خوانا بنویس؛ حرفی که معلوم نیست a است یا o، ممکن است غلط حساب شود. اگر جوابی را عوض کردی، قبلی را با یک خط تمیز خط بزن.\n• ده دقیقهٔ آخر را برای دوباره‌خوانی بگذار: s سوم‌شخص، be در مجهول، حرف بزرگ و نقطه.",
                visualDiagramText = "کار | مثال\nترکیب با so | I was tired, so I went to bed.\nترکیب با because | I went to bed because I was tired.\nحرف بزرگ | Ali lives in Tehran.\nپایان جمله | . برای خبر، ? برای سؤال",
                memoryTrick = "«ساده و درست، بهتر از بلند و غلط.»"
            )
        ),
        goldenFormulas = listOf(
            "اول دستورالعمل انگلیسی بالای سؤال را بفهم، بعد جواب بنویس.",
            "جعبهٔ کلمه: کلمهٔ مصرف‌شده را خط بزن؛ یکی اضافه می‌ماند.",
            "شکل فعل: کلمهٔ قبل ← نشانهٔ زمان ← فاعل",
            "مجهول کردن: مفعول جلو + be هم‌زمان + V3",
            "مرتب کردن: همهٔ کلمه‌ها، حرف بزرگ اول، نقطهٔ آخر",
            "درک مطلب: جواب را از متن بردار؛ True فقط وقتی متن همان را گفته باشد."
        ),
        workedExamples = listOf(
            WorkedExample(
                question = "واژگان (جعبه و تعریف): Fill in the blanks with the words in the box. There is one extra word.\n(library / protect / careful / ancient)\nالف) We must ___ wild animals.\nب) Be ___ when you cross the street.\nج) Match: a place where you can read or borrow books = ___",
                stepByStepSolution = "۱. الف: بعد از must فعل V1 می‌آید؛ از جعبه تنها فعل protect است. ← protect.\n۲. ب: بعد از Be یک صفت لازم است و معنی «مراقب» می‌خواهد. ← careful.\n۳. ج: تعریف با a place where شروع شده، پس کلمه یک جاست. ← library.\n۴. ancient (باستانی) کلمهٔ اضافه است و جایی استفاده نمی‌شود.",
                commonTrapAlert = "دام: کلمهٔ اضافه را به‌زور جایی بگذاری، یا کلمه را با املای غلط از جعبه رونویسی کنی؛ کلمهٔ جعبه را حرف‌به‌حرف کپی کن."
            ),
            WorkedExample(
                question = "املا و گرامر: الف) Complete the word: My mother is a famous sc _ ent _ st.\nب) Complete with the correct form of the verb: She ___ to Mashhad last week. (go)",
                stepByStepSolution = "۱. الف: از معنی جمله، کلمه scientist (دانشمند) است. حرف‌ها را بشمار: s-c-i-e-n-t-i-s-t. جای خالی‌ها i و i است.\nجواب: scientist (کل کلمه را کامل بنویس).\n۲. ب: نشانهٔ last week یعنی گذشتهٔ ساده. go بی‌قاعده است: go / went / gone.\nجواب: went.",
                commonTrapAlert = "دام: نوشتن goed یا has gone؛ با last week (زمان مشخص گذشته) فقط گذشتهٔ ساده می‌آید و go هم ed نمی‌گیرد."
            ),
            WorkedExample(
                question = "مرتب کردن و بازنویسی: الف) Put the words in order: built / this bridge / was / in 1990\nب) Change into passive: People speak English in many countries.",
                stepByStepSolution = "۱. الف: فاعل this bridge است؛ was built یک تکهٔ فعل مجهول است و بعد از فاعل می‌آید؛ زمان آخر.\nجواب: This bridge was built in 1990. (حرف بزرگ اول و نقطهٔ آخر را فراموش نکن.)\n۲. ب: مفعول English جلو می‌آید. speak حال ساده است و English مفرد؛ پس is. speak / spoke / spoken.\nکنندهٔ people عمومی است و معمولاً حذف می‌شود.\nجواب: English is spoken in many countries.",
                commonTrapAlert = "دام: English is speak یا English spoken؛ مجهول هم be می‌خواهد و هم V3. معنی جمله و زمانش هم نباید عوض شود."
            ),
            WorkedExample(
                question = "کلوز: Read and fill in the blanks with the words in the box. (because / but / so)\nReza wanted to buy a new phone, (۱) ___ he didn't have enough money. He saved money for six months, (۲) ___ he finally bought it. He was very happy (۳) ___ he had worked hard for it.",
                stepByStepSolution = "۱. جای ۱: رضا گوشی می‌خواست؛ پول نداشت. این برخلاف انتظار است ← تضاد ← but.\n۲. جای ۲: شش ماه پول جمع کرد؛ در نتیجه آخر خرید ← نتیجه ← so.\n۳. جای ۳: خوشحال بود؛ چرا؟ چون برایش زحمت کشیده بود ← دلیل ← because.\nجواب: ۱) but ۲) so ۳) because.",
                commonTrapAlert = "دام: جای ۲ را because بنویسی؛ because دلیل را می‌آورد ولی «خریدن» نتیجهٔ پس‌انداز است، نه دلیلش."
            ),
            WorkedExample(
                question = "درک مطلب: Water is necessary for all living things. People, animals and plants cannot live without it. However, in many parts of the world, clean water is not easy to find. So we should not waste it.\nالف) True or False: Clean water is easy to find everywhere.\nب) Answer: Why should we not waste water?\nج) What does it in the second sentence refer to?",
                stepByStepSolution = "۱. الف: متن می‌گوید در خیلی جاها آب تمیز به‌آسانی پیدا نمی‌شود؛ جملهٔ سؤال (everywhere، easy) خلاف متن است.\nجواب: False.\n۲. ب: سؤال Why است؛ دلیل را در متن پیدا کن: جملهٔ قبل از So می‌گوید آب تمیز به‌آسانی پیدا نمی‌شود.\nجواب کوتاه: Because clean water is not easy to find in many parts of the world.\n۳. ج: قبل از it اسم‌ها people، animals، plants (جمع) و water (مفرد) هستند؛ it مفرد است.\nجواب: water.",
                commonTrapAlert = "دام: در الف فقط کلمه‌های آشنا را ببینی و True بزنی؛ everywhere با in many parts فرق دارد. در ج هم plants نزدیک‌تر است ولی جمع است."
            ),
            WorkedExample(
                question = "نگارش: الف) Combine the sentences with so: It was raining. We stayed at home.\nب) Correct the punctuation: my brother lives in shiraz\nج) Write three or four sentences about your free time.",
                stepByStepSolution = "۱. الف: دومی نتیجهٔ اولی است. دو جملهٔ کامل با so، با کاما قبلش.\nجواب: It was raining, so we stayed at home.\n۲. ب: اول جمله حرف بزرگ، اسم شهر حرف بزرگ، آخر جمله نقطه.\nجواب: My brother lives in Shiraz.\n۳. ج: جملهٔ موضوع + توضیح + پایان، با حال ساده.\nنمونه: I have some free time in the evenings. I usually read books or listen to music. On Fridays, I go to the park with my friends. My free time helps me relax.",
                commonTrapAlert = "دام: در الف دو جمله را بدون so یا بدون تغییر حرف بزرگ We به we بچسبانی؛ در ج جمله‌های بلند و پرغلط بنویسی. چند جملهٔ کوتاه و درست نمرهٔ بیشتری می‌آورد."
            )
        ),
        miniCheck = MiniCheckQuestion(
            question = "در بخش بازنویسی امتحان نهایی خواسته‌اند جملهٔ They built this bridge in 1990. را مجهول کنی. کدام جواب نمرهٔ کامل می‌گیرد؟",
            options = listOf("This bridge built in 1990.", "This bridge is built in 1990.", "This bridge was built in 1990.", "This bridge was build in 1990."),
            correctIndex = 2,
            explanation = "built در جملهٔ معلوم گذشتهٔ ساده است و bridge مفرد است، پس be باید was باشد و فعل V3 یعنی built: This bridge was built in 1990. جوابی که be ندارد مجهول نیست، is زمان را عوض کرده، و build شکل V1 است نه V3."
        ),
        grade = Grade.SUB_ZERO,
        bookTitle = BOOK_TITLE,
        chapterNumber = 1,
        chapterTitle = FOLDER_TITLE,
        sectionNumber = 7,
        keyPoints = listOf(
            "برگهٔ نهایی پنج بخش دارد: شنیداری، واژگان، گرامر، درک مطلب، نگارش؛ از ۴۰ تصحیح و نصف می‌شود.",
            "هر بخش یک دستورالعمل ثابت دارد؛ روش جواب دادن به هر کدام را از قبل بلد باش.",
            "در جواب‌های نوشتنی، املا، حرف بزرگ اول جمله و نقطهٔ آخر هم جزو جواب است.",
            "در درک مطلب جواب را از خود متن پیدا کن و کوتاه و دقیق بنویس.",
            "هیچ سؤالی را خالی نگذار و آخر جلسه برگه را دوباره بخوان."
        ),
        examTraps = listOf(
            "در مجهول کردن، be یا V3 را جا نینداز و زمان جمله را عوض نکن.",
            "در True / False یک کلمهٔ مطلق مثل all، always یا everywhere می‌تواند جمله را غلط کند.",
            "کلمهٔ اضافهٔ جعبه را به‌زور جایی نگذار."
        ),
        glossary = listOf(
            GlossaryItem("امتحان نهایی", "امتحان کتبی پایهٔ دوازدهم که سؤال‌هایش برای همهٔ کشور یکی است"),
            GlossaryItem("دستورالعمل (Instruction)", "جملهٔ انگلیسی بالای هر سؤال که می‌گوید چه کار کنی"),
            GlossaryItem("بارم", "نمره‌ای که هر سؤال یا بخش دارد"),
            GlossaryItem("کلوز (Cloze)", "متنی با چند جای خالی"),
            GlossaryItem("درک مطلب (Reading)", "متن و سؤال‌هایی دربارهٔ آن"),
            GlossaryItem("True / False", "سؤال درست و غلط"),
            GlossaryItem("مرجع ضمیر", "اسمی که it، they یا this به آن برمی‌گردد"),
            GlossaryItem("بازنویسی (Rewrite)", "دوباره نوشتن جمله با ساختار تازه بدون عوض شدن معنی"),
            GlossaryItem("مجهول (Passive)", "جمله با be + V3 که کار روی فاعل انجام می‌شود"),
            GlossaryItem("نشانه‌گذاری (Punctuation)", "حرف بزرگ، نقطه، کاما و علامت سؤال"),
            GlossaryItem("کلمهٔ ربط", "کلمه‌ای که دو جمله را به هم وصل می‌کند، مثل but و so")
        )
    )
}
