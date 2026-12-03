package com.example.data.curriculum

/**
 * زبان انگلیسی Vision 1 (دهم، چاپ ۱۴۰۳)، Vision 2 (یازدهم، چاپ ۱۴۰۴)، Vision 3 (دوازدهم، چاپ ۱۴۰۵) — کتاب‌محور، منبع کنکور ۱۴۰۶
 * ۱۰ درس: Vision 1 درس ۱–۴، Vision 2 درس ۱–۳، Vision 3 درس ۱–۳. شناسه‌های تازه en10-NN، en11-NN، en12-NN؛
 * درس‌های تکراری قبلی با نگاشت شناسه در کتابخانهٔ اختیاری‌اند (DiniEnglishBookIndex1406.aliases).
 * منبع: chap.sch.ir — PDF رسمی کتاب‌ها (tools/v7dini/build_en.py)
 *
 * این فایل با اسکریپت تولید شده است (متن آیات از متن استاندارد Tanzil «quran-simple» با اعراب کامل؛
 * ترجمهٔ آیات و ساختار درس‌ها مطابق کتاب درسی رسمی). برای اصلاح، دادهٔ منبع را ویرایش و دوباره تولید کنید.
 */
object EnglishVisionBook1406 {
    val lessons: List<ZeroLesson> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        listOf(l01(), l02(), l03(), l04(), p05(), p06(), p07(), p08(), p09(), p10())
    }

    private fun l01(): ZeroLesson = ZeroLesson(
        id = "en10-01-saving-nature",
        subjectId = "english",
        orderIndex = 1001,
        levelBadge = "Vision 1 (دهم) — Lesson 1",
        title = "Lesson 1 Vision 1 (دهم): Saving Nature — حفاظت از طبیعت",
        subtitle = "گفت‌وگوی موزهٔ حیات وحش (یوز ایرانی)، واژگان طبیعت، متن Endangered Animals، گرامر آیندهٔ ساده (will) و be going to، سؤال‌های wh با will، راهبرد گفت‌وگو دربارهٔ برنامه‌ها، آهنگ پایین‌رونده (falling intonation)، و نگارش: اسم (انواع، مفرد/جمع، عام/خاص، نشانه‌های اسم).",
        estimatedMinutes = 60,
        whyStudentsStruggle = "دو جای اصلی اشتباه: ۱. بعد از will همیشه «شکل سادهٔ فعل» می‌آید (will goes ✗ → will go ✓)؛ ۲. be going to برای «تصمیم و برنامهٔ از قبل» یا «پیش‌بینی با نشانهٔ فعلی» است (Look at the sky! It's going to rain). در نگارش هم جمع بی‌قاعده (man→men، child→children، foot→feet، wolf→wolves، life→lives) زیاد پرسیده می‌شود.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش + نقشهٔ درس و پیش‌نیاز",
            simpleExplanation = "🟢 اول این‌ها رو بلد باش (از منفی صفر):\n• فعل to be: یعنی am / is / are (و گذشته‌اش was / were) به معنی «بودن/هستن» (مثال: I am a student.)\n• حال ساده: یعنی زمانی که کار همیشگی یا عادت را می‌گوید (مثال: I go to school every day.)\n• اسم: یعنی نام شخص، حیوان، جا، چیز یا مفهوم (مثال: book، Iran، love)\n• جمله: یعنی چند کلمه با فاعل و فعل که یک فکر کامل را می‌رساند (مثال: The bird sings.)\n• قابل‌شمارش: یعنی اسمی که می‌شود با ۱، ۲، ۳ شمرد و جمع بست (مثال: a book → two books)\n• فاعل: یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله (مثال: Ali در Ali reads.)\n• فعل: یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد (مثال: run، read، is)\n• ضمیر: یعنی کلمه‌ای که جای اسم می‌نشیند تا تکرار نشود (مثال: he، she، they)\n• آهنگ: یعنی بالا و پایین رفتن صدا در جمله (intonation) (مثال: سؤال بله/نه ↗ ، جملهٔ خبری ↘)\n• مفرد: یعنی فقط یکی (مثال: a cat، one book)\n• اسم عام: یعنی نام عمومی یک دسته از چیزها که با حرف کوچک نوشته می‌شود (مثال: boy، tree، city)\n📚 اگر هر کدام را بلد نیستی، اول این درس‌های «پایه از صفر» را بخوان:\n  ⬅ پایه از صفر انگلیسی ۲ (پیش از Vision 1 دهم): خواندن کلمه‌های ساده: صداهای کوتاه و بلند، ترکیب‌های sh, ch, th\n  ⬅ پایه از صفر انگلیسی ۳ (پیش از Vision 1 دهم): کلمه‌های دستور زبان از صفر: اسم، فعل، فاعل، مفعول، صفت، قید، جمله، زمان\n  ⬅ پایه از صفر انگلیسی ۴ (پیش از Vision 1 دهم): ضمیرها و فعل to be (am / is / are، was / were)\n  ⬅ پایه از صفر انگلیسی ۵ (پیش از Vision 1 دهم): have / has، a / an / the، و جمع بستن اسم\n  ⬅ پایه از صفر انگلیسی ۶ (پیش از Vision 1 دهم): زمان حال ساده (Simple Present): کارهای همیشگی، do/does، منفی و سؤالی\n\n🧩 پیش‌نیاز (اول این‌ها را بلد باش):\n• پایه از صفر انگلیسی ۴ و ۶: فعل to be و حال ساده.\n• پایه از صفر انگلیسی ۵: a/an/the و جمع بستن اسم.\n\n🗺️ بخش‌های این درس به ترتیب کتاب (صفحهٔ ۱۵ تا ۴۲):\n۱. Get Ready (طبیعت و حیوانات)\n۲. Conversation: Maryam و Mr. Razavi (یوز ایرانی)\n۳. New Words and Expressions\n۴. Reading: Endangered Animals\n۵. Grammar: Simple Future (will) + wh-questions\n۶. Grammar: be going to\n۷. Listening & Speaking: برنامه‌ها + Pronunciation: falling intonation\n۸. Writing: Nouns\n\n📘 مبنا: متن رسمی کتاب درسی (chap.sch.ir). مثال‌های کتاب با علامت «کتاب:» آمده‌اند؛ تست‌ها و جمله‌های تمرینی دیگر «تألیفی» هستند و سؤال واقعی کنکور نیستند.\n\n🌿 آیهٔ آغاز درس (کتاب، ص ۱۵: We made from water every living thing):\n📖 ﴿... وَجَعَلْنَا مِنَ الْمَاءِ كُلَّ شَيْءٍ حَيٍّ ...﴾ (۳۰)\nترجمه: «و هر چیز زنده‌ای را از آب پدید آوردیم»\n(انبیاء، آیهٔ ۳۰)",
            visualDiagramText = "",
            memoryTrick = ""
        ),
            ZeroStep(
            stepNumber = 2,
            title = "Conversation و واژگان جدید",
            simpleExplanation = "🗣️ Conversation (کتاب، ص ۱۹): مریم در «موزهٔ طبیعت و حیات وحش» با آقای رضوی صحبت می‌کند:\nMaryam: Excuse me, what is it? Is it a leopard?\nMr. Razavi: No, it is a cheetah. … an Iranian cheetah. It is an endangered animal.\nMaryam: I know. I heard around 70 of them are alive.\nMr. Razavi: Right, but the number will increase. … we are going to protect their homes, to make movies about their life, and to teach people how to take more care of them.\n⟸ ترجمه: یوز ایرانی «در معرض انقراض» است؛ حدود ۷۰ تا «زنده» مانده؛ تعدادشان «افزایش خواهد یافت»؛ قرار است از زیستگاهشان «محافظت کنند».\n📚 واژگان Conversation: endangered = در معرض انقراض | alive = زنده | increase = افزایش یافتن | hear (heard) = شنیدن | protect = محافظت کردن | for example = برای مثال | take care of = مراقبت کردن از\n📚 New Words A (کتاب، ص ۲۰–۲۱):\n• Earth = زمین (سیاره)\n   کتاب: We live on Earth.\n• forest = جنگل\n   کتاب: I went to Golestan Forest last year.\n• wild = وحشی، حیات وحش\n   کتاب: A tiger is a wild animal.\n• destroy = نابود کردن\n   کتاب: They are destroying the jungle.\n• die out = منقرض شدن\n   کتاب: The Persian lion died out about 75 years ago.\n• pay attention = توجه کردن\n   کتاب: Pay attention! Don't swim here.\n• natural = طبیعی\n   کتاب: Tooran is the natural home of the Persian zebra.\n• plain = دشت\n   کتاب: Moghan Plain is a nice place in the north-west of Iran.\n• hope = امیدوار بودن / امید\n   کتاب: They hope to save the injured animal.\n• injured = زخمی\n📚 New Words B:\n• a few = چند، تعداد کمی (برای اسم قابل‌شمارش)\n   🔤 «قابل‌شمارش» یعنی اسمی که می‌شود با ۱، ۲، ۳ شمرد و جمع بست. مثال: a book → two books.\n   کتاب: There are a few Iranian cheetahs.\n• human = انسان\n   کتاب: All humans must take care of nature.\n• instead = به جای آن\n   کتاب: There's no coffee. Would you like a cup of tea instead?\n• future = آینده\n   کتاب: Everyone needs to plan for the future.",
            visualDiagramText = "endangered ↔ alive ↔ die out\nprotect = take care of ≠ destroy / hurt\nincrease ≠ decrease",
            memoryTrick = "«die out» دو کلمه است: یک نسل «بیرون می‌میرد» = منقرض می‌شود."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "Reading: Endangered Animals",
            simpleExplanation = "📖 خلاصهٔ متن (کتاب، ص ۲۲):\n• امروز برخی حیوانات «در معرض انقراض»اند: یعنی فقط تعداد کمی از آن‌ها را می‌توان یافت؛ مثل نهنگ، پاندا، ببر و فیل آسیایی.\n• انسان‌ها زیستگاه طبیعی حیوانات را در جنگل‌ها، دریاچه‌ها و دشت‌ها نابود می‌کنند: When the number of people on Earth increases, they need more places for living. They cut down trees and destroy lakes. They make homes and roads instead. Then the animals won't have a place to live. They will die out.\n• یوز ایرانی از این حیوانات است: This wild animal lives only in the plains of Iran.\n• امید: If people take care of them, there is hope for this beautiful animal to live. … families pay more attention to nature, students learn about saving wildlife, and some hunters don't go hunting anymore. In this way, the number of cheetahs is going to increase in the future.\n✅ درک مطلب کتاب (ص ۲۳): حیوانی که در معرض انقراض نیست: horse؛ زیستگاه یوز ایرانی: plain؛ جایی که زیستگاه طبیعی حیوانات وحشی نیست: park.\nTrue/False: In the past, many hunters paid attention to wildlife. ⟸ F (متن می‌گوید «امروز» برخی شکارچیان دیگر شکار نمی‌کنند). Families are interested in protecting nature. ⟸ T. When people take care of cheetahs, the number will increase. ⟸ T.",
            visualDiagramText = "علت انقراض: افزایش جمعیت ← نیاز به جا ← قطع درخت و نابودی دریاچه ← خانه و جاده به‌جایش ← بی‌خانمانی حیوان ← die out",
            memoryTrick = "Plain = دشت؛ زیستگاه یوز ایرانی فقط دشت‌های ایران."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "Grammar 1: Simple Future (will)",
            simpleExplanation = "📐 آیندهٔ ساده (کتاب، ص ۲۴–۲۷): برای کاری که در آینده انجام می‌شود (پیش‌بینی، تصمیم یا قول).\nساختار:\n• مثبت: فاعل + will + فعل ساده ⟸ کتاب: They will save nature. / Ted will fly to Australia next Monday.\n   🔤 «فاعل» یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله. مثال: Ali در Ali reads..\n   🔤 «فعل» یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد. مثال: run، read، is.\n• منفی: فاعل + will not (won't) + فعل ساده ⟸ کتاب: I won't be here tomorrow. / The children will not play in the yard.\n• سؤالی: Will + فاعل + فعل ساده …؟ ⟸ کتاب: Will Reza have an exam on Monday? / Will our family buy a new car next year?\n⚠️ will برای همهٔ فاعل‌ها یکی است (I/you/he/she/it/we/they will) و فعل بعدش «بدون s، ed یا ing» است.\nقیدهای زمان آینده: tomorrow, next week/month/year, soon, in the future, tonight.\nسؤال‌های wh با will (کتاب، ص ۲۷): The tourists will visit Shiraz next summer.\n• Who will visit Shiraz next summer? (فاعل را می‌پرسد: بدون فاعل جدا)\n• When will the tourists visit Shiraz?\n• Where will the tourists visit next summer?\n• What will the tourists do next summer?\n⟸ الگو: Wh + will + فاعل + فعل ساده؟ (به‌جز Who وقتی فاعل را می‌پرسد: Who + will + فعل).\nتمرین کتاب (ص ۲۶): Alfredo lives in Rome (عادت ← حال ساده). … Next month, he and his wife will travel to Iran (آینده). After two weeks, they will visit some beautiful cities.",
            visualDiagramText = "+ : S + will + V\n− : S + won't + V\n? : Will + S + V ?\nWh? : Wh + will + S + V ?  (Who + will + V ?)",
            memoryTrick = "«will مثل یک کلید ثابت است: جنس و تعداد فاعل را نمی‌بیند»."
        ),
            ZeroStep(
            stepNumber = 5,
            title = "Grammar 2: be going to",
            simpleExplanation = "📐 be going to (کتاب، ص ۲۹): برای «برنامه و تصمیمی که از قبل گرفته شده» و «پیش‌بینی بر اساس نشانهٔ فعلی».\nساختار: am / is / are + going to + فعل ساده\nکتاب:\n• They are going to buy a house soon. They have enough money. (برنامهٔ از قبل + دلیل)\n• Look at the sky! It's going to rain. (پیش‌بینی با نشانه)\n• Alice is free tonight. She's going to read some poems.\n• Reza is not going to watch TV tonight. The program is very boring. (منفی: be + not + going to)\n• We are not going to destroy nature. We take care of wildlife.\nضمیر و be: I am / You, We, They are / He, She, It is + going to + V.\n   🔤 «ضمیر» یعنی کلمه‌ای که جای اسم می‌نشیند تا تکرار نشود. مثال: he، she، they.\nسؤالی: Are you going to visit a museum? (Be + فاعل + going to + V؟)\n🔍 will یا be going to؟ هر دو آینده‌اند؛ کتاب در Speaking Strategy هر دو را برای پرسیدن و گفتن برنامه به کار می‌برد: What will you do? / What are you going to do? — I will … / I am going to … .",
            visualDiagramText = "be going to + V\nI am | he/she/it is | you/we/they are\nبرنامهٔ از قبل | پیش‌بینی با نشانه (ابر ← باران)",
            memoryTrick = "«going to = از قبل در راهِ انجامش هستم»."
        ),
            ZeroStep(
            stepNumber = 6,
            title = "Listening & Speaking + Pronunciation",
            simpleExplanation = "🗣️ Speaking Strategy (کتاب، ص ۳۰): پرسیدن و گفتن برنامه‌ها:\nWhat are you going to do this weekend? — I am going to go to Golestan Forest.\nAre you going to visit a museum? — No, I am going to go out and enjoy wildlife.\nالگوها: What will you do? / What are you going to do? — I will … / I am going to … ; Where will you go? / Where are you going to go? — I will go … / I'm going to go … .\n🎧 Pronunciation: آهنگ پایین‌رونده (Falling Intonation) (کتاب، ص ۳۲): «وقتی اطلاعات تازه می‌خواهی یا می‌دهی، آهنگ صدا را پایین بیاور»: کتاب:\n   🔤 «آهنگ» یعنی بالا و پایین رفتن صدا در جمله (intonation). مثال: سؤال بله/نه ↗ ، جملهٔ خبری ↘.\n• Where are you going to go? ↘ I am going to go to Bam. ↘\n• What does your brother do? ↘ He works in a zoo. ↘\n⟸ سؤال‌های wh و جمله‌های خبری: آهنگ پایین‌رونده.\n✍️ تمرین کتاب (ص ۳۳): پیدا کردن پایان جمله‌ها با نقطه و حرف بزرگ: «My name is Jim. I am a zookeeper. There are many animals in our zoo. …»",
            visualDiagramText = "Wh-question ↘ | Statement ↘ (اطلاعات تازه)",
            memoryTrick = "«سؤال wh را مثل جملهٔ خبری پایین ببر»."
        ),
            ZeroStep(
            stepNumber = 7,
            title = "Writing: Nouns (اسم)",
            simpleExplanation = "✍️ اسم (Noun) (کتاب، ص ۳۴–۳۹): «A noun names something»: اسمِ ۱. شخص یا حیوان (farmer, my brother, Maryam, a cow) ۲. مکان (school, cinema, sea, a park) ۳. چیز (computer, apple, car, a book) ۴. مفهوم/ایده (pain, attention, danger, love of country).\nمفرد و جمع:\n   🔤 «مفرد» یعنی فقط یکی. مثال: a cat، one book.\n• باقاعده: + s یا es ⟸ book→books، girl→girls، box→boxes، bus→buses، lake→lakes، hen→hens\n• بی‌قاعده: man→men، woman→women، child→children، foot→feet، life→lives، wolf→wolves (و mouse→mice در مثال‌های کتاب)\nاسم عام و خاص:\n   🔤 «اسم عام» یعنی نام عمومی یک دسته از چیزها که با حرف کوچک نوشته می‌شود. مثال: boy، tree، city.\n• عام (Common): boy, tree, bear — با حرف کوچک\n• خاص (Proper): Avicenna, Damavand, Milad Tower, Iran, Mashhad, the Persian Gulf — همیشه با «حرف بزرگ»\nنشانه‌های اسم (Noun Markers): کلمه‌هایی که پیش از اسم می‌آیند:\na / an (a hunter, an elephant) | the | this / that (مفرد) | these / those (جمع) | my, your, his, her, its, our, their\nتمرین کتاب (ص ۴۱): در «گزارش دربارهٔ زمین» اسم‌ها را پیدا کن، مفرد/جمع و عام/خاص را مشخص کن و فعل‌های آینده را دور بزن.",
            visualDiagramText = "Noun: person/animal | place | thing | idea\nPlural: +s/es | irregular (men, children, feet, lives, wolves)\nCommon (small letter) | Proper (Capital)\nMarkers: a/an, the, this/that, these/those, my/your…",
            memoryTrick = "«اسم خاص = اسم شناسنامه‌دار = حرف بزرگ»."
        )
        ),
        goldenFormulas = emptyList(),
        workedExamples = listOf(
            WorkedExample(
            question = "کدام درست است؟ Next year, my brother ……… to university. (go / goes / will go / going)",
            stepByStepSolution = "will go — «next year» آینده است و بعد از will فعل ساده می‌آید.",
            commonTrapAlert = "will goes و will going غلط‌اند."
        ),
            WorkedExample(
            question = "جملهٔ کتاب را منفی کن: The children will play in the yard.",
            stepByStepSolution = "The children will not (won't) play in the yard.",
            commonTrapAlert = "not بعد از will می‌آید، نه بعد از فعل."
        ),
            WorkedExample(
            question = "برای بخش زیرخط‌دار سؤال بساز: The tourists will visit Shiraz <u>next summer</u>.",
            stepByStepSolution = "When will the tourists visit Shiraz?",
            commonTrapAlert = "ترتیب: Wh + will + فاعل + فعل."
        ),
            WorkedExample(
            question = "سؤال فاعلی بساز: <u>The tourists</u> will visit Shiraz next summer.",
            stepByStepSolution = "Who will visit Shiraz next summer?",
            commonTrapAlert = "در سؤال از فاعل، فاعل حذف می‌شود و will مستقیم بعد از Who می‌آید."
        ),
            WorkedExample(
            question = "«Look at those dark clouds! It ……… rain.» (تألیفی)",
            stepByStepSolution = "is going to — پیش‌بینی بر اساس نشانهٔ فعلی (ابرهای تیره)؛ کتاب: Look at the sky! It's going to rain.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "درست یا غلط؟ «Reza is not going to watching TV tonight.»",
            stepByStepSolution = "غلط؛ درست: Reza is not going to watch TV tonight. بعد از going to فعل ساده می‌آید.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جمع این اسم‌ها؟ child, foot, wolf, bus, life",
            stepByStepSolution = "children, feet, wolves, buses, lives",
            commonTrapAlert = "wolfs و lifes غلط‌اند (f → ves)."
        ),
            WorkedExample(
            question = "در جملهٔ کتاب کدام شکل درست است؟ «(Iran / iran)'s mountains and plains are the natural (Home / home) of many animals.»",
            stepByStepSolution = "Iran (اسم خاص، حرف بزرگ) — home (اسم عام، حرف کوچک).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "معنی واژه در جمله: «The Persian lion died out about 75 years ago.»",
            stepByStepSolution = "die out = منقرض شدن؛ شیر ایرانی حدود ۷۵ سال پیش منقرض شد.",
            commonTrapAlert = "die out با «مردن یک حیوان» فرق دارد؛ برای یک نسل است."
        ),
            WorkedExample(
            question = "در متن Reading، علت از بین رفتن زیستگاه حیوانات چیست؟",
            stepByStepSolution = "افزایش جمعیت انسان و نیاز به جای بیشتر؛ قطع درختان و نابودی دریاچه‌ها و ساختن خانه و جاده به جای آن‌ها.",
            commonTrapAlert = "—"
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "Vision 1 · Lesson 1 — Which sentence is correct? (تألیفی)",
            options = listOf(
                "She is going to travel to Africa next week.",
                "She will travels to Africa next week.",
                "She going to travel to Africa next week.",
                "She will to travel to Africa next week."
            ),
            correctIndex = 0,
            explanation = "بعد از will فعل ساده بدون s/to می‌آید و be going to به فعل to be (is) نیاز دارد؛ فقط She is going to travel… درست است."
        ),
        grade = Grade.G10,
        bookTitle = "Vision 1 (زبان انگلیسی ۱، دهم، چاپ ۱۴۰۳)",
        chapterNumber = 10,
        chapterTitle = "کتاب Vision 1 — پایهٔ دهم",
        sectionNumber = 1,
        keyPoints = listOf(
            "will + فعل ساده؛ won't؛ Will + S + V؟",
            "Wh + will + S + V؟ / Who + will + V؟",
            "am/is/are + going to + V: برنامهٔ قبلی و پیش‌بینی با نشانه",
            "Falling intonation برای سؤال wh و جملهٔ خبری",
            "Noun: انواع، جمع بی‌قاعده، عام/خاص، noun markers"
        ),
        examTraps = listOf(
            "will برای همهٔ فاعل‌ها یکی است.",
            "going to بدون am/is/are غلط است.",
            "اسم خاص (Iran, Damavand) همیشه با حرف بزرگ.",
            "📘 مبنا: Vision 1 (زبان انگلیسی ۱، دهم، چاپ ۱۴۰۳) — متن رسمی کتاب درسی (chap.sch.ir)؛ تست‌ها و جمله‌های بدون «کتاب:» تألیفی‌اند و سؤال واقعی کنکور نیستند."
        ),
        glossary = listOf(
            GlossaryItem("endangered", "در معرض انقراض"),
            GlossaryItem("die out", "منقرض شدن"),
            GlossaryItem("protect", "محافظت کردن"),
            GlossaryItem("plain", "دشت"),
            GlossaryItem("injured", "زخمی"),
            GlossaryItem("instead", "به جای آن"),
            GlossaryItem("noun marker", "نشانهٔ اسم (a, the, this, my…)")
        )
    )

    private fun l02(): ZeroLesson = ZeroLesson(
        id = "en10-02-wonders-of-creation",
        subjectId = "english",
        orderIndex = 1002,
        levelBadge = "Vision 1 (دهم) — Lesson 2",
        title = "Lesson 2 Vision 1 (دهم): Wonders of Creation — شگفتی‌های آفرینش",
        subtitle = "گفت‌وگوی رصدخانه (سیاره‌ها)، واژگان بدن و آسمان، متن A Wonderful Liquid (خون)، گرامر صفت و مقایسه: as … as، صفت برتر (-er / more … than) و صفت عالی (the -est / the most)، راهبرد گفت‌وگو «پرسیدن جزئیات»، آهنگ خیزان (rising intonation) و نگارش: صفت (انواع، جایگاه، املای -er/-est).",
        estimatedMinutes = 60,
        whyStudentsStruggle = "سه جای اصلی اشتباه: ۱. صفت‌های کوتاه -er/-est می‌گیرند ولی صفت‌های بلند more/most (more beautiful ✓، beautifuller ✗)؛ ۲. صفت عالی همیشه با the می‌آید (the tallest)؛ ۳. شکل‌های بی‌قاعده: good → better → the best، bad → worse → the worst، far → farther → the farthest، many/much → more → the most. املای big → bigger (دو g) و easy → easier (y → i) هم زیاد پرسیده می‌شود.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش + نقشهٔ درس و پیش‌نیاز",
            simpleExplanation = "🟢 اول این‌ها رو بلد باش (از منفی صفر):\n• صفت: یعنی کلمه‌ای که اسم را توصیف می‌کند (چه‌جور؟) (مثال: a tall man)\n• اسم: یعنی نام شخص، حیوان، جا، چیز یا مفهوم (مثال: book، Iran، love)\n• فعل to be: یعنی am / is / are (و گذشته‌اش was / were) به معنی «بودن/هستن» (مثال: I am a student.)\n• جمله: یعنی چند کلمه با فاعل و فعل که یک فکر کامل را می‌رساند (مثال: The bird sings.)\n• آهنگ: یعنی بالا و پایین رفتن صدا در جمله (intonation) (مثال: سؤال بله/نه ↗ ، جملهٔ خبری ↘)\n• سؤال wh: یعنی سؤالی که با کلمهٔ پرسشی (what، where…) شروع می‌شود و جوابش بله/نه نیست (مثال: What is your name?)\n• جملهٔ خبری: یعنی جمله‌ای که خبری می‌دهد و سؤال نیست (مثال: I am a student.)\n• فعل: یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد (مثال: run، read، is)\n📚 اگر هر کدام را بلد نیستی، اول این درس‌های «پایه از صفر» را بخوان:\n  ⬅ پایه از صفر انگلیسی ۲ (پیش از Vision 1 دهم): خواندن کلمه‌های ساده: صداهای کوتاه و بلند، ترکیب‌های sh, ch, th\n  ⬅ پایه از صفر انگلیسی ۳ (پیش از Vision 1 دهم): کلمه‌های دستور زبان از صفر: اسم، فعل، فاعل، مفعول، صفت، قید، جمله، زمان\n  ⬅ پایه از صفر انگلیسی ۴ (پیش از Vision 1 دهم): ضمیرها و فعل to be (am / is / are، was / were)\n  ⬅ پایه از صفر انگلیسی ۸ (پیش از Vision 1 دهم): ساختن سؤال و جواب: کلمه‌های پرسشی (wh-) و جواب کوتاه\n\n🧩 پیش‌نیاز (اول این‌ها را بلد باش):\n• پایه از صفر انگلیسی ۳: صفت و اسم چیست.\n• پایه از صفر انگلیسی ۴: فعل to be (صفت بعد از be می‌آید).\n\n🗺️ بخش‌های این درس به ترتیب کتاب (صفحهٔ ۴۳ تا ۶۹):\n۱. Get Ready (سیاره‌ها، مورچه، بدن، شتر)\n۲. Conversation: Alireza و Ms. Tabesh در رصدخانه\n۳. New Words and Expressions\n۴. Reading: A Wonderful Liquid\n۵. Grammar: Adjectives، as … as، Comparative، Superlative\n۶. Listening & Speaking: پرسیدن جزئیات + Pronunciation: rising intonation\n۷. Writing: Adjectives (انواع، جایگاه، املا)\n\n📘 مبنا: متن رسمی کتاب درسی (chap.sch.ir). مثال‌های کتاب با علامت «کتاب:» آمده‌اند؛ تست‌ها و جمله‌های تمرینی دیگر «تألیفی» هستند و سؤال واقعی کنکور نیستند.\n\n🌌 آیهٔ آغاز درس (کتاب، ص ۴۳: And of Allah’s Signs of Power is the creation of the heavens and the Earth — Al-Rum 22):\n📖 ﴿وَمِنْ آيَاتِهِ خَلْقُ السَّمَاوَاتِ وَالْأَرْضِ ...﴾ (۲۲)\nترجمه: «و از نشانه‌های [قدرت] او آفرینش آسمان‌ها و زمین است»\n(روم، آیهٔ ۲۲)",
            visualDiagramText = "",
            memoryTrick = ""
        ),
            ZeroStep(
            stepNumber = 2,
            title = "Conversation و واژگان جدید",
            simpleExplanation = "🗣️ Conversation (کتاب، ص ۴۷): علیرضا در «رصدخانه» با خانم تابش حرف می‌زند:\nMs. Tabesh: Are you interested in the planets?\nAlireza: Yes! They are really interesting for me, but I don’t know much about them.\nMs. Tabesh: … they go around the Sun in different orbits … Some are rocky like Mars, some have rings like Saturn and some have moons like Uranus.\n… we can see the planets nearer to us without a telescope, such as Mercury, Venus, Mars, Jupiter and Saturn. We can see Uranus and Neptune only with powerful telescopes.\nAlireza: And which planet is the largest of all? — Ms. Tabesh: Jupiter is the largest one. It has more than sixty moons.\n⟸ نکتهٔ گرامری داخل گفت‌وگو: nearer (صفت برتر)، the largest (صفت عالی)، powerful/rocky/interesting (صفت).\n📚 واژگان Conversation: near = نزدیک | rocky = سنگی | orbit = مدار | powerful = قوی، پرقدرت | telescope = تلسکوپ | observatory = رصدخانه | planet = سیاره | ring = حلقه | moon = ماه، قمر\n📚 New Words A (کتاب، ص ۴۸–۴۹):\n• liquid = مایع\n   کتاب: Water is a type of liquid.\n• drop = قطره\n   کتاب: There are some drops of paint on his shirt.\n• cell = سلول، یاخته\n   کتاب: Blood cells are red and white.\n• thousand = هزار\n   کتاب: About one thousand people live in this village.\n• type = نوع\n   کتاب: There are many different types of microbes.\n• useful = مفید\n   کتاب: Doing daily exercise is useful for everyone.\n• famous for = مشهور به\n   کتاب: Gahar Lake is famous for its clear water.\n• pump = پمپ کردن، تلمبه زدن\n   کتاب: The heart pumps blood round the body.\n📚 New Words B:\n• healthy = ۱. سالم ۲. مفید برای بدن\n   کتاب: A healthy breakfast can give you more energy.\n• defend = دفاع کردن از\n   کتاب: The brave soldiers defended our country.\n• carry = حمل کردن\n   کتاب: Monkeys carry their babies all day long.\n• collect = جمع کردن، برداشتن\n   کتاب: The school bus collects the children each morning.\n• fact = واقعیت\n   کتاب: It’s a fact that Earth goes around the Sun.",
            visualDiagramText = "planet → orbit → ring / moon\nobservatory + telescope = دیدن آسمان\nheart → pumps → blood (liquid) → cells",
            memoryTrick = "«observatory» را از observe (مشاهده کردن) بشناس."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "Reading: A Wonderful Liquid",
            simpleExplanation = "📖 خلاصهٔ متن (کتاب، ص ۵۰):\n• The human body is a real wonder … One of the most important parts of the body is blood. The heart pumps this red liquid around the body. This keeps us healthy and alive.\n• More than half of blood is plasma. This is a clear and yellow liquid. It carries red and white cells.\n• گلبول قرمز: There are millions of red blood cells in one small drop of blood. They carry oxygen round the body and collect carbon dioxide from body parts.\n• گلبول سفید: There are thousands of white cells in a drop of blood. They are bigger than red cells. They defend our body against microbes.\n• This wonderful liquid is a great gift from Allah. We can thank Allah by keeping our body healthy … eating healthy food and doing daily exercises … to donate our blood to those who need it.\n✅ درک مطلب کتاب (ص ۵۱): رنگ پلاسما: yellow؛ راه سالم نگه داشتن بدن: By doing daily exercises؛ تعداد گلبول سفید در یک قطره: thousands.\nTrue/False: There are only white cells in plasma ⟸ F (هم قرمز هم سفید). Red cells are smaller than white cells ⟸ T. The number of red cells is more than white cells ⟸ T (میلیون‌ها در برابر هزاران).",
            visualDiagramText = "blood = plasma (بیش از نصف، زرد و شفاف) + cells\nred cells: millions، کوچک‌تر، oxygen ↔ CO₂\nwhite cells: thousands، بزرگ‌تر، defend against microbes",
            memoryTrick = "«قرمز = میلیون و اکسیژن؛ سفید = هزار و سرباز»."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "Grammar: Adjectives، as … as، Comparative، Superlative",
            simpleExplanation = "📐 صفت (Adjective) (کتاب، ص ۵۲–۵۷): کلمه‌ای که اسم را توصیف می‌کند. کتاب: Look at the blue sky! / I just watched an interesting movie. / Robert’s father is a very tall man.\n۱. برابری: as + صفت + as ⟸ کتاب: Sara is as kind as Neda. / Our class is as big as your class. / Tigers are as dangerous as lions.\n۲. صفت برتر (Comparative) — مقایسهٔ دو چیز + than:\n• صفت کوتاه + er + than ⟸ کتاب: Damavand is taller than Dena. / Asia is bigger than Europe. / Mars is smaller than Jupiter.\n• more + صفت بلند + than ⟸ کتاب: This problem is more difficult than that one. / Persian zebras are more beautiful than African zebras. / Sharks are more dangerous than whales.\n۳. صفت عالی (Superlative) — بیش از دو چیز، «ترین»، همیشه با the:\n• the + صفت کوتاه + est ⟸ کتاب: Damavand is the tallest mountain of Iran. / Karoon is the longest river of Iran. / Jupiter is the largest of all.\n• the most + صفت بلند ⟸ کتاب: This is the most difficult problem of the book. / Sharks … are the most dangerous animals of the sea.\n۴. بی‌قاعده‌ها (Hint کتاب، ص ۵۶): good → better → the best | bad → worse → the worst | far → farther → the farthest | many / much → more → the most\nتمرین کتاب (ص ۵۷): Gold is more expensive than silver. Gold is the most expensive metal of the world.",
            visualDiagramText = "as + adj + as (برابر)\nadj-er + than / more + adj + than (برتر)\nthe + adj-est / the most + adj (عالی)\ngood-better-best | bad-worse-worst | far-farther-farthest",
            memoryTrick = "«دو تا = than؛ سه تا و بیشتر = the … est»."
        ),
            ZeroStep(
            stepNumber = 5,
            title = "Listening & Speaking + Pronunciation",
            simpleExplanation = "🗣️ Speaking Strategy: Asking about details (کتاب، ص ۵۸): با صفت دربارهٔ کیفیت، اندازه، سن و رنگ چیزی سؤال کن:\nHow was the movie? — It was very interesting. I am going to watch it again.\nWas it an old film? — Yeah, actually it was black and white.\nالگوها: How is (was) …? — It is (was) interesting / beautiful / nice. | What color is it? — It is black / white / yellow. | Was it a modern house? — Yes, it was. (No, it was an old house.)\n🎧 Pronunciation: آهنگ خیزان (Rising Intonation) (کتاب، ص ۶۰): «When you check information, use rising intonation». کتاب:\n   🔤 «آهنگ» یعنی بالا و پایین رفتن صدا در جمله (intonation). مثال: سؤال بله/نه ↗ ، جملهٔ خبری ↘.\n• Is this your new car? ↗\n• Was the book interesting? ↗\n• Is this problem easier than that one? ↗\n• Are they the most expensive houses in this city? ↗\n⟸ سؤال بله/نه (وارسی اطلاعات) ↗ ؛ سؤال wh و جملهٔ خبری ↘ (از درس ۱).\n   🔤 «سؤال wh» یعنی سؤالی که با کلمهٔ پرسشی (what، where…) شروع می‌شود و جوابش بله/نه نیست. مثال: What is your name?.\n   🔤 «جملهٔ خبری» یعنی جمله‌ای که خبری می‌دهد و سؤال نیست. مثال: I am a student..\nتمرین کتاب (ص ۶۱): How was your trip? ↘ / Is it true? ↗",
            visualDiagramText = "Yes/No question ↗ (check information)\nWh-question ↘ | Statement ↘",
            memoryTrick = "«سؤال بله/نه = صدا بالا می‌رود چون منتظر بله یا نه هستی»."
        ),
            ZeroStep(
            stepNumber = 6,
            title = "Writing: Adjectives (صفت)",
            simpleExplanation = "✍️ صفت (کتاب، ص ۶۲–۶۷): «An adjective describes a noun». صفت دربارهٔ این‌ها اطلاعات می‌دهد:\n۱. Quality / Opinion (کیفیت/نظر): nice, neat, boring — a beautiful flower\n۲. Size (اندازه): small, tall, short — a big cat\n۳. Age (سن): young, new, modern — an old tree\n۴. Color (رنگ): black, red, dark — a blue sky\n۵. Nationality (ملیت): Iranian, German, Chinese — African lions\n۶. Material (جنس): wooden, rocky, golden — plastic balls\n📍 جایگاه صفت (Place of Adjectives):\n• پیش از اسم: an interesting planet / two small moons / red cells\n• بعد از فعل be: Human body is amazing. / She was so happy. / Venus is smaller than Earth.\n   🔤 «فعل» یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد. مثال: run، read، is.\n🔡 Spelling Hint (کتاب، ص ۶۶):\n• یک‌هجایی با «بی‌صدا + صدادار + بی‌صدا» ⟸ حرف آخر دو تا می‌شود: hot → hotter → the hottest، big → bigger → the biggest، red → redder → the reddest\n• صفت مختوم به y ⟸ y → i: easy → easier → the easiest، cloudy → cloudier، happy → happier → the happiest\nتمرین کتاب (ص ۶۷): angry → angrier → the angriest | strong → stronger → the strongest | hot → hotter → the hottest | far → farther → the farthest | neat → neater → the neatest | ugly → uglier → the ugliest",
            visualDiagramText = "Opinion · Size · Age · Color · Nationality · Material\nقبل از اسم | بعد از be\nhot→hotter (دو t) | easy→easier (y→i)",
            memoryTrick = "«صفت در انگلیسی پیش از اسم می‌نشیند: a blue sky، نه a sky blue»."
        )
        ),
        goldenFormulas = emptyList(),
        workedExamples = listOf(
            WorkedExample(
            question = "کتاب: Asia is ……… Europe. (big)",
            stepByStepSolution = "bigger than — مقایسهٔ دو چیز؛ big یک‌هجایی است و g دو تا می‌شود.",
            commonTrapAlert = "biger و more big غلط‌اند."
        ),
            WorkedExample(
            question = "کتاب: Jupiter is ……… of all. (large)",
            stepByStepSolution = "the largest — مقایسه با همهٔ سیاره‌ها (بیش از دو) و صفت کوتاه: the + est.",
            commonTrapAlert = "largest بدون the غلط است."
        ),
            WorkedExample(
            question = "کتاب: Sharks are ……… whales. (dangerous)",
            stepByStepSolution = "more dangerous than — صفت بلند (سه‌هجایی) با more.",
            commonTrapAlert = "dangerouser غلط است."
        ),
            WorkedExample(
            question = "کتاب (ص ۵۷): Gold is ……… metal of the world. (expensive)",
            stepByStepSolution = "the most expensive — صفت عالی بلند.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "شکل برتر و عالی good، bad و far؟",
            stepByStepSolution = "good → better → the best | bad → worse → the worst | far → farther → the farthest",
            commonTrapAlert = "gooder و baddest وجود ندارند."
        ),
            WorkedExample(
            question = "معنی جملهٔ کتاب: «Tigers are as dangerous as lions.»",
            stepByStepSolution = "ببرها «به اندازهٔ» شیرها خطرناک‌اند (برابری با as … as).",
            commonTrapAlert = "بین دو as صفت ساده می‌آید، نه برتر: as more dangerous as ✗."
        ),
            WorkedExample(
            question = "شکل برتر و عالی easy و hot را بنویس.",
            stepByStepSolution = "easier → the easiest؛ hotter → the hottest",
            commonTrapAlert = "easyer و hoter غلط‌اند."
        ),
            WorkedExample(
            question = "نوع صفت را بگو: wooden، Iranian، modern، tall",
            stepByStepSolution = "wooden = Material (جنس)، Iranian = Nationality، modern = Age، tall = Size",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "در متن Reading، گلبول‌های سفید چه کاری می‌کنند و از گلبول‌های قرمز بزرگ‌ترند یا کوچک‌تر؟",
            stepByStepSolution = "They defend our body against microbes؛ They are bigger than red cells.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "آهنگ کدام جمله خیزان (↗) است؟ «Was the book interesting?» یا «How was your trip?»",
            stepByStepSolution = "Was the book interesting? ↗ — سؤال بله/نه برای وارسی اطلاعات. How was your trip? ↘ (سؤال wh).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای صفت را درست کن (تألیفی): «She has a dress red.»",
            stepByStepSolution = "She has a red dress. — صفت پیش از اسم می‌آید.",
            commonTrapAlert = "—"
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "Vision 1 · Lesson 2 — Damavand is ……… mountain of Iran. (تألیفی)",
            options = listOf(
                "taller",
                "the tallest",
                "tallest than",
                "the most tall"
            ),
            correctIndex = 1,
            explanation = "مقایسه با همهٔ کوه‌های ایران است، پس صفت عالی؛ tall کوتاه است ⟸ the tallest. کتاب: Damavand is the tallest mountain of Iran."
        ),
        grade = Grade.G10,
        bookTitle = "Vision 1 (زبان انگلیسی ۱، دهم، چاپ ۱۴۰۳)",
        chapterNumber = 10,
        chapterTitle = "کتاب Vision 1 — پایهٔ دهم",
        sectionNumber = 2,
        keyPoints = listOf(
            "as + صفت + as (برابری)",
            "صفت کوتاه + er + than / more + صفت بلند + than",
            "the + صفت + est / the most + صفت",
            "بی‌قاعده: better/best، worse/worst، farther/farthest، more/most",
            "Rising intonation برای سؤال بله/نه",
            "انواع صفت (۶ نوع) و جایگاه آن"
        ),
        examTraps = listOf(
            "صفت عالی بدون the غلط است.",
            "more و er با هم نمی‌آیند (more bigger ✗).",
            "big → bigger (دو g)، easy → easier (y → i).",
            "📘 مبنا: Vision 1 (زبان انگلیسی ۱، دهم، چاپ ۱۴۰۳) — متن رسمی کتاب درسی (chap.sch.ir)؛ تست‌ها و جمله‌های بدون «کتاب:» تألیفی‌اند و سؤال واقعی کنکور نیستند."
        ),
        glossary = listOf(
            GlossaryItem("observatory", "رصدخانه"),
            GlossaryItem("orbit", "مدار"),
            GlossaryItem("liquid", "مایع"),
            GlossaryItem("cell", "سلول، یاخته"),
            GlossaryItem("defend", "دفاع کردن"),
            GlossaryItem("collect", "جمع کردن"),
            GlossaryItem("comparative", "صفت برتر (-er / more)"),
            GlossaryItem("superlative", "صفت عالی (the -est / the most)")
        )
    )

    private fun l03(): ZeroLesson = ZeroLesson(
        id = "en10-03-value-of-knowledge",
        subjectId = "english",
        orderIndex = 1003,
        levelBadge = "Vision 1 (دهم) — Lesson 3",
        title = "Lesson 3 Vision 1 (دهم): The Value of Knowledge — ارزش دانش",
        subtitle = "گفت‌وگوی کتابخانه (دانشمندان ایرانی)، واژگان تلاش و پژوهش، متن No Pain No Gain (ادیسون)، گرامر گذشتهٔ استمراری (was/were + V-ing) با when و while، ضمیرهای انعکاسی/تأکیدی (myself … themselves)، راهبرد «تعریف کردن داستان»، تکیهٔ تأکیدی (emphatic stress) و نگارش: فعل (کنشی و حالتی).",
        estimatedMinutes = 60,
        whyStudentsStruggle = "سه جای اصلی اشتباه: ۱. گذشتهٔ استمراری = was/were + فعل ing؛ با I/he/she/it «was» و با you/we/they «were»؛ ۲. در جمله‌های when، کار طولانیِ پس‌زمینه استمراری است و کار کوتاهِ قطع‌کننده گذشتهٔ ساده (Newton was sitting under a tree when an apple hit his head)؛ ۳. فعل‌های حالتی (know، love، like، want، need، believe، remember) معمولاً استمراری نمی‌شوند (I don’t know ✓، I am not knowing ✗).",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش + نقشهٔ درس و پیش‌نیاز",
            simpleExplanation = "🟢 اول این‌ها رو بلد باش (از منفی صفر):\n• گذشتهٔ ساده: یعنی زمانی که کار تمام‌شده در گذشته را می‌گوید (مثال: I played football yesterday.)\n• فعل: یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد (مثال: run، read، is)\n• جمله: یعنی چند کلمه با فاعل و فعل که یک فکر کامل را می‌رساند (مثال: The bird sings.)\n• فاعل: یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله (مثال: Ali در Ali reads.)\n• تکیه: یعنی محکم‌تر و بلندتر گفتن یک بخش یا یک کلمه (stress) (مثال: TWENty، thirTEEN)\n• ضمیر: یعنی کلمه‌ای که جای اسم می‌نشیند تا تکرار نشود (مثال: he، she، they)\n📚 اگر هر کدام را بلد نیستی، اول این درس‌های «پایه از صفر» را بخوان:\n  ⬅ پایه از صفر انگلیسی ۲ (پیش از Vision 1 دهم): خواندن کلمه‌های ساده: صداهای کوتاه و بلند، ترکیب‌های sh, ch, th\n  ⬅ پایه از صفر انگلیسی ۳ (پیش از Vision 1 دهم): کلمه‌های دستور زبان از صفر: اسم، فعل، فاعل، مفعول، صفت، قید، جمله، زمان\n  ⬅ پایه از صفر انگلیسی ۴ (پیش از Vision 1 دهم): ضمیرها و فعل to be (am / is / are، was / were)\n  ⬅ پایه از صفر انگلیسی ۷ (پیش از Vision 1 دهم): زمان گذشتهٔ ساده (Simple Past): ed، فعل‌های بی‌قاعده، did\n\n🧩 پیش‌نیاز (اول این‌ها را بلد باش):\n• پایه از صفر انگلیسی ۷: گذشتهٔ ساده و فعل‌های بی‌قاعده.\n• پایه از صفر انگلیسی ۴: was / were و ضمیرها.\n\n🗺️ بخش‌های این درس به ترتیب کتاب (صفحهٔ ۷۱ تا ۹۵):\n۱. Get Ready (اختراع‌ها و دانشمندان)\n۲. Conversation: Roya و Mahsa (کتاب «دانشمندان مشهور ایرانی»)\n۳. New Words and Expressions\n۴. Reading: No Pain No Gain\n۵. Grammar: Past Progressive (was/were + V-ing)\n۶. Grammar: Self Pronouns (myself … themselves)\n۷. Speaking: Narrating a story + Pronunciation: emphatic stress\n۸. Writing: Verbs (action / state؛ simple / continuous)\n\n📘 مبنا: متن رسمی کتاب درسی (chap.sch.ir). مثال‌های کتاب با علامت «کتاب:» آمده‌اند؛ تست‌ها و جمله‌های تمرینی دیگر «تألیفی» هستند و سؤال واقعی کنکور نیستند.\n\n📜 سخن آغاز درس (کتاب، ص ۷۱، از پیامبر اکرم(ص)): «Seek knowledge from the cradle to the grave» (معادل رایج فارسی، در کتاب نیامده: «ز گهواره تا گور دانش بجوی»).",
            visualDiagramText = "",
            memoryTrick = ""
        ),
            ZeroStep(
            stepNumber = 2,
            title = "Conversation و واژگان جدید",
            simpleExplanation = "🗣️ Conversation (کتاب، ص ۷۶): رویا و مهسا از کتابخانه بیرون می‌آیند:\nRoya: When I came in, you were reading a book. What was it?\nMahsa: I was reading a book about famous Iranian scientists.\nRoya: But such books are not very interesting. — Mahsa: At first I had the same idea, believe me!\nMahsa: … Razi taught medicine to many young people while he was working in Ray Hospital. Or Nasireddin Toosi built Maragheh Observatory when he was studying the planets.\nRoya: Cool! What was the name of the book? — Mahsa: Famous Iranian Scientists.\n⟸ گرامر داخل گفت‌وگو: you were reading / I was reading / while he was working / when he was studying (گذشتهٔ استمراری).\n📚 واژگان Conversation: medicine = پزشکی؛ دارو | famous = مشهور | build (built) = ساختن | Believe me! = باور کن! | Cool! = عالی!\n📚 New Words A (کتاب، ص ۷۷–۷۸):\n• try hard = سخت تلاش کردن\n   کتاب: Melika tries hard to learn English.\n• energetic = پرانرژی\n   کتاب: Babak is an energetic boy.\n• experiment = آزمایش\n   کتاب: The students do experiments in the school laboratory.\n• laboratory = آزمایشگاه\n• grow up = بزرگ شدن\n   کتاب: Children grow up rapidly.\n• research = پژوهش\n   کتاب: She is doing research on blood cells.\n• weak = ضعیف\n   کتاب: He has the flu and feels weak.\n• success = موفقیت\n   کتاب: No success is possible without hard work.\n• invent = اختراع کردن\n   کتاب: Edison invented the first light bulb.\n📚 New Words B (ص ۷۹):\n• solve = حل کردن\n   کتاب: We can help you solve your problems.\n• develop = رشد دادن، پیشرفت کردن\n   کتاب: This book can develop your speaking skill.\n• belief = باور، اعتقاد\n   کتاب: Her belief in Allah gave her hope during difficult times.\n• quit / give up = دست کشیدن از، ترک کردن\n   کتاب: Fortunately, his father is going to quit smoking.\n• thousands of = هزاران\n   کتاب: There are thousands of things I want to do.",
            visualDiagramText = "try hard → experiment / research → solve → invent → success\nquit = give up (≠ try hard)",
            memoryTrick = "«No pain, no gain»: بدون try hard هیچ success نیست."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "Reading: No Pain No Gain",
            simpleExplanation = "📖 خلاصهٔ متن (کتاب، ص ۸۰) — معادل فارسی کتاب: «نابرده رنج گنج میسر نمی‌شود»:\n• Human knowledge develops with scientists’ hard work … They never felt weak when they were studying. They never gave up when they were doing research.\n• Thomas Edison: As a young boy, Edison was very interested in science. He was very energetic and always asked questions. Sadly, young Edison lost his hearing at the age of 12. He did not attend school and learned science by reading books in the library himself.\n• Edison was famous for doing thousands of experiments … He said, “I never quit until I get what I’m after”. Edison had more than 1,000 inventions …\n• … the key to their success is their hard work and belief in themselves. If you want to get what you want, work hard and never give up.\n✅ درک مطلب کتاب (ص ۸۱): Where did Edison learn science? ⟸ In the library | How did Edison find answers to problems? ⟸ By doing many experiments | Which is not true about scientists? ⟸ They feel weak.\nTrue/False: Edison finally lost his interest in inventing things ⟸ F (he never lost his interest in making things). Hard work is the key to scientists’ success ⟸ T.\n📖 متن‌های گرامر (ص ۸۲): طاهره صفارزاده (ترجمهٔ قرآن، ۱۳۸۰) و الکساندر فلمینگ (پنی‌سیلین): He found a new medicine when he was working on antibiotics.",
            visualDiagramText = "Edison: energetic → lost hearing at 12 → library himself → thousands of experiments → 1,000+ inventions → success\nkey = hard work + belief in themselves",
            memoryTrick = "«Edison خودش (himself) در کتابخانه علم یاد گرفت»."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "Grammar 1: Past Progressive (گذشتهٔ استمراری)",
            simpleExplanation = "📐 گذشتهٔ استمراری (کتاب، ص ۸۳–۸۵): کاری که در یک لحظهٔ گذشته «در جریان» بود.\nساختار: فاعل + was / were + فعل + ing\n   🔤 «فاعل» یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله. مثال: Ali در Ali reads..\n• I / he / she / it / Ali ⟸ was | you / we / they ⟸ were\n• مثبت ⟸ کتاب: The scientist was doing research in his laboratory during 1370. / Newton was sitting under a tree when an apple hit his head.\n• منفی (wasn’t / weren’t) ⟸ کتاب: Tina wasn’t reading a novel when her mother came in. She was studying her English book.\n• سؤالی (Was / Were + فاعل + V-ing؟) ⟸ کتاب: Was Mahsa doing her homework when her mother called? / Were they talking when the teacher came in?\n🔗 when و while:\n• کار طولانی (استمراری) + when + کار کوتاه (گذشتهٔ ساده) ⟸ He was working on a difficult problem at 4 when the power went out.\n• while + کار طولانی (استمراری) ⟸ کتاب: Razi taught medicine … while he was working in Ray Hospital.\n✍️ تمرین E کتاب (ص ۸۵) — جواب‌ها: It was raining yesterday. I was sitting in the living room. I was watching a movie … Jamshid was very interested in numbers … he invented many interesting things when he was solving math problems … this scientist had a very short life. Someone killed him when he was working in his observatory. He was only 42 years old.",
            visualDiagramText = "S + was/were + V-ing\nlong action (was/were V-ing) ─── when ─── short action (V2)\nwhile + was/were V-ing",
            memoryTrick = "«استمراری = فیلم در حال پخش؛ گذشتهٔ ساده = یک عکس که وسطش گرفته شد»."
        ),
            ZeroStep(
            stepNumber = 5,
            title = "Grammar 2: Self Pronouns (ضمیرهای انعکاسی/تأکیدی)",
            simpleExplanation = "📐 ضمیرهای self (کتاب، ص ۸۶):\nI → myself | you → yourself | he → himself | she → herself | it → itself | we → ourselves | you (جمع) → yourselves | they → themselves\nکتاب: Zahra did the experiment herself. / Amir … himself. / The computer … itself. / Maryam and I … ourselves. / You and your friends … yourselves. / The scientists … themselves.\nدو جایگاه (هر دو در کتاب):\n• آخر جمله ⟸ Alexander Graham Bell invented the telephone himself. / Marie Curie found uranium herself.\n• درست بعد از فاعل (برای تأکید) ⟸ Alexander Graham Bell himself invented the telephone. / Marie Curie herself found uranium.\n⟸ معنی: «خودش/خودم/…» یعنی کار را شخصاً و بدون کمک دیگری انجام داده است.\n⚠️ جمع‌ها با selves: ourselves، yourselves، themselves (نه themself).",
            visualDiagramText = "my+self | your+self | him+self | her+self | it+self\nour+selves | your+selves | them+selves",
            memoryTrick = "«یک نفر = self؛ چند نفر = selves»."
        ),
            ZeroStep(
            stepNumber = 6,
            title = "Speaking + Pronunciation",
            simpleExplanation = "🗣️ Speaking Strategy: Narrating a story (کتاب، ص ۸۷): برای تعریف داستان، گذشتهٔ ساده و استمراری را با هم بیاور؛ استمراری «پس‌زمینه» را می‌سازد:\nLast night at 8 o’clock we were sitting in the hall. We were talking about our day. Suddenly we heard a noise. My father went out to see what was making the noise. … We saw a kitty in the kitchen. It was eating a cookie.\nالگوها: What were you doing (yesterday at 8)? / What was happening (yesterday at 8)?\n🎧 Pronunciation: تکیهٔ تأکیدی (Emphatic Stress) (کتاب، ص ۸۹): «When you want to put special emphasis on something, you say it more strongly». کتاب:\n• Were you doing the research? — No, ALI was.\n• Who broke the window? — It wasn’t ME.\n• Is it Jim’s car over there? — No, his car is WHITE.\nتمرین کتاب (ص ۹۰): Mina’s dress is white. ⟸ با تکیه روی هر کلمه معنی عوض می‌شود (MINA’s: نه لباس کس دیگر؛ DRESS: نه چیز دیگرش؛ WHITE: نه رنگ دیگر).\n   🔤 «تکیه» یعنی محکم‌تر و بلندتر گفتن یک بخش یا یک کلمه (stress). مثال: TWENty، thirTEEN.",
            visualDiagramText = "Background: was/were V-ing\nEvent: V2 (suddenly…)\nEmphatic stress = کلمهٔ مهم را محکم بگو",
            memoryTrick = "«کلمه‌ای که می‌خواهی درستش کنی را بلندتر بگو»."
        ),
            ZeroStep(
            stepNumber = 7,
            title = "Writing: Verbs (فعل)",
            simpleExplanation = "✍️ فعل (کتاب، ص ۹۱–۹۳): «A verb is a word that expresses an action or a state of being».\n۱. Action verbs (فعل کنشی): کار و حرکت ⟸ کتاب: He is writing a letter. / The children went to school by bus yesterday. / My brother drinks milk every day.\n۲. State verbs (فعل حالتی): احساس، فکر و حس ⟸ کتاب: We believe in Allah. / We love our country. / She feels happy.\nساده یا استمراری؟\n• فعل کنشی ⟸ هر دو شکل: I cleaned my room yesterday. / I am cleaning my room now.\n• فعل حالتی ⟸ معمولاً فقط ساده: I don’t know the name of the street. / Kids love chocolate.\n✍️ تمرین B کتاب (ص ۹۳) — جواب‌ها: I don’t like reading newspapers. | At 3 o’clock yesterday, I needed a taxi. | She is watching television at the moment. | I want to go to the cinema tonight. | Unfortunately, he didn’t remember my name.\n⟸ like، need، want، remember حالتی‌اند؛ watch کنشی است و at the moment استمراری می‌خواهد.",
            visualDiagramText = "Action: write, go, drink, clean → simple / continuous\nState: know, love, like, want, need, believe, remember → simple",
            memoryTrick = "«فعل حالتی = چیزی که در ذهن و دل است، نه در دست و پا»."
        )
        ),
        goldenFormulas = emptyList(),
        workedExamples = listOf(
            WorkedExample(
            question = "کتاب: Newton ……… under a tree when an apple hit his head. (sit)",
            stepByStepSolution = "was sitting — کار طولانیِ پس‌زمینه (استمراری)، و افتادن سیب کار کوتاه (گذشتهٔ ساده).",
            commonTrapAlert = "sat هم از نظر دستوری ممکن است ولی معنی «در حال نشستن بود» را نمی‌دهد."
        ),
            WorkedExample(
            question = "کتاب: Tina ……… a novel when her mother came in. She was studying her English book. (not / read)",
            stepByStepSolution = "wasn’t reading",
            commonTrapAlert = "weren’t برای Tina (سوم‌شخص مفرد) غلط است."
        ),
            WorkedExample(
            question = "سؤالی کن (کتاب): They were talking when the teacher came in.",
            stepByStepSolution = "Were they talking when the teacher came in?",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کتاب (ص ۸۵): Someone (was killing / killed) him when he (worked / was working) in his observatory.",
            stepByStepSolution = "killed — was working؛ کشتن کار کوتاه است و کار کردن در رصدخانه پس‌زمینهٔ طولانی.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "ضمیر مناسب (کتاب): Marie Curie found uranium ………",
            stepByStepSolution = "herself",
            commonTrapAlert = "himself برای زن و itself برای انسان غلط است."
        ),
            WorkedExample(
            question = "ضمیر مناسب (کتاب): The scientists did the experiment ………",
            stepByStepSolution = "themselves",
            commonTrapAlert = "themself و theirselves غلط‌اند."
        ),
            WorkedExample(
            question = "کدام درست است؟ (کتاب، ص ۹۳) I (don’t like / am not liking) reading newspapers.",
            stepByStepSolution = "don’t like — like فعل حالتی است و استمراری نمی‌شود.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کدام درست است؟ (کتاب، ص ۹۳) She (watches / is watching) television at the moment.",
            stepByStepSolution = "is watching — at the moment و watch فعل کنشی است.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "در Reading، ادیسون علم را کجا و چگونه یاد گرفت؟",
            stepByStepSolution = "He learned science by reading books in the library himself (او به مدرسه نرفت).",
            commonTrapAlert = "گزینهٔ «At school» در درک مطلب کتاب غلط است."
        ),
            WorkedExample(
            question = "تکیهٔ تأکیدی (کتاب): «Were you doing the research? — No, Ali was.» کدام کلمه محکم گفته می‌شود؟",
            stepByStepSolution = "Ali — چون اطلاعات غلط (you) را با Ali اصلاح می‌کند.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "معنی واژه در جملهٔ کتاب: «Fortunately, his father is going to quit smoking.»",
            stepByStepSolution = "quit = ترک کردن، دست کشیدن (هم‌معنی give up).",
            commonTrapAlert = "—"
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "Vision 1 · Lesson 3 — I ……… a book when the phone rang. (تألیفی)",
            options = listOf(
                "read",
                "were reading",
                "was reading",
                "am reading"
            ),
            correctIndex = 2,
            explanation = "کار طولانی (کتاب خواندن) در جریان بود و زنگ تلفن کار کوتاه بود؛ با I فعل was ⟸ was reading."
        ),
        grade = Grade.G10,
        bookTitle = "Vision 1 (زبان انگلیسی ۱، دهم، چاپ ۱۴۰۳)",
        chapterNumber = 10,
        chapterTitle = "کتاب Vision 1 — پایهٔ دهم",
        sectionNumber = 3,
        keyPoints = listOf(
            "was/were + V-ing؛ wasn’t/weren’t؛ Was/Were + S + V-ing؟",
            "کار طولانی (استمراری) + when + کار کوتاه (گذشتهٔ ساده)؛ while + استمراری",
            "myself … themselves: آخر جمله یا بعد از فاعل",
            "Emphatic stress برای اصلاح و تأکید",
            "فعل کنشی/حالتی؛ حالتی‌ها استمراری نمی‌شوند"
        ),
        examTraps = listOf(
            "I/he/she/it ⟸ was؛ you/we/they ⟸ were.",
            "know، love، like، want، need، remember معمولاً استمراری نمی‌شوند.",
            "جمع ضمیر انعکاسی: selves.",
            "📘 مبنا: Vision 1 (زبان انگلیسی ۱، دهم، چاپ ۱۴۰۳) — متن رسمی کتاب درسی (chap.sch.ir)؛ تست‌ها و جمله‌های بدون «کتاب:» تألیفی‌اند و سؤال واقعی کنکور نیستند."
        ),
        glossary = listOf(
            GlossaryItem("experiment", "آزمایش"),
            GlossaryItem("research", "پژوهش"),
            GlossaryItem("invent", "اختراع کردن"),
            GlossaryItem("quit / give up", "ترک کردن"),
            GlossaryItem("belief", "باور"),
            GlossaryItem("past progressive", "گذشتهٔ استمراری"),
            GlossaryItem("self pronoun", "ضمیر انعکاسی/تأکیدی"),
            GlossaryItem("state verb", "فعل حالتی")
        )
    )

    private fun l04(): ZeroLesson = ZeroLesson(
        id = "en10-04-traveling-the-world",
        subjectId = "english",
        orderIndex = 1004,
        levelBadge = "Vision 1 (دهم) — Lesson 4",
        title = "Lesson 4 Vision 1 (دهم): Traveling the World — سفر به دور دنیا",
        subtitle = "گفت‌وگوی آژانس مسافرتی (Diego و Carlos)، واژگان سفر و گردشگری، متن Iran: A True Paradise، گرامر فعل‌های وجهی can، may، must، should و حرف‌های اضافهٔ زمان و مکان (in / on / at)، راهبرد «پرسیدن دربارهٔ اجبار و امکان»، تکیهٔ تقابلی (contrastive stress) و نگارش: قید حالت (-ly و بی‌قاعده‌ها).",
        estimatedMinutes = 60,
        whyStudentsStruggle = "سه جای اصلی اشتباه: ۱. بعد از can/may/must/should فعل ساده بدون to و بدون s می‌آید (She must get ✓، She must to get ✗، She musts ✗)؛ ۲. معنی‌ها: must = باید (اجبار قوی)، should = بهتر است (توصیه)، may = ممکن است/اجازه، can = توانستن؛ must not = نباید (ممنوع)؛ ۳. قید حالت از صفت + ly ساخته می‌شود ولی fast، hard، late بی‌تغییرند و good → well.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش + نقشهٔ درس و پیش‌نیاز",
            simpleExplanation = "🟢 اول این‌ها رو بلد باش (از منفی صفر):\n• شکل سادهٔ فعل: یعنی خودِ فعل، بدون to و بدون s، ed یا ing (مثال: go، play، eat)\n• فعل کمکی: یعنی فعلی که کنار فعل اصلی می‌آید تا زمان، منفی، سؤال یا حالت بسازد (مثال: will، can، do، have)\n• صفت: یعنی کلمه‌ای که اسم را توصیف می‌کند (چه‌جور؟) (مثال: a tall man)\n• قید: یعنی کلمه‌ای که دربارهٔ فعل توضیح می‌دهد (چطور؟ کی؟ کجا؟) (مثال: He runs fast.)\n• جمله: یعنی چند کلمه با فاعل و فعل که یک فکر کامل را می‌رساند (مثال: The bird sings.)\n• فعل: یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد (مثال: run، read، is)\n• فاعل: یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله (مثال: Ali در Ali reads.)\n• جواب کوتاه: یعنی جواب بله/نه با فاعل و فعل کمکی (مثال: Yes, I do. / No, she isn't.)\n• حرف اضافه: یعنی کلمهٔ کوچکی مثل in، on، at که رابطهٔ جا یا زمان را نشان می‌دهد (مثال: on the table، at 8 o'clock)\n📚 اگر هر کدام را بلد نیستی، اول این درس‌های «پایه از صفر» را بخوان:\n  ⬅ پایه از صفر انگلیسی ۳ (پیش از Vision 1 دهم): کلمه‌های دستور زبان از صفر: اسم، فعل، فاعل، مفعول، صفت، قید، جمله، زمان\n  ⬅ پایه از صفر انگلیسی ۶ (پیش از Vision 1 دهم): زمان حال ساده (Simple Present): کارهای همیشگی، do/does، منفی و سؤالی\n  ⬅ پایه از صفر انگلیسی ۸ (پیش از Vision 1 دهم): ساختن سؤال و جواب: کلمه‌های پرسشی (wh-) و جواب کوتاه\n\n🧩 پیش‌نیاز (اول این‌ها را بلد باش):\n• پایه از صفر انگلیسی ۶: فعل کمکی و شکل سادهٔ فعل.\n• پایه از صفر انگلیسی ۳: صفت و قید.\n\n🗺️ بخش‌های این درس به ترتیب کتاب (صفحهٔ ۹۷ تا ۱۱۹):\n۱. Get Ready (پاسپورت، آژانس، مقصدها)\n۲. Conversation: Diego و Carlos Sabato (آژانس مسافرتی مادرید)\n۳. New Words and Expressions\n۴. Reading: Iran: A True Paradise\n۵. Grammar: Modals (can, may, must, should)\n۶. Grammar: Prepositions of Time and Place\n۷. Speaking: obligations/possibilities + Pronunciation: contrastive stress\n۸. Writing: Adverbs of manner\n\n📘 مبنا: متن رسمی کتاب درسی (chap.sch.ir). مثال‌های کتاب با علامت «کتاب:» آمده‌اند؛ تست‌ها و جمله‌های تمرینی دیگر «تألیفی» هستند و سؤال واقعی کنکور نیستند.\n\n🧭 آیهٔ آغاز درس (کتاب، ص ۹۷: Travel in the Earth and see how He makes the first creation — Al-Ankabut 20):\n📖 ﴿قُلْ سِيرُوا فِي الْأَرْضِ فَانْظُرُوا كَيْفَ بَدَأَ الْخَلْقَ ...﴾ (۲۰)\nترجمه: «بگو در زمین بگردید و بنگرید که [خدا] چگونه آفرینش را آغاز کرده است»\n(عنکبوت، آیهٔ ۲۰)",
            visualDiagramText = "",
            memoryTrick = ""
        ),
            ZeroStep(
            stepNumber = 2,
            title = "Conversation و واژگان جدید",
            simpleExplanation = "🗣️ Conversation (کتاب، ص ۱۰۲): دیه‌گو، گردشگر اسپانیایی، با کارلوس سباتو، کارمند آژانس مسافرتی در مادرید:\nDiego: … I am planning for my summer vacation … I want to visit Asia, but I am not sure about my destination. Do you have any suggestion?\nCarlos: Well, you may have some choices. You can visit China. It is famous for the Great Wall.\nDiego: Yes, but I was in Beijing two years ago.\nCarlos: What about India? In fact, the Taj Mahal is a popular destination, but it is hot in summer. Probably Iran is the best choice.\nCarlos: … Iran is a four-season country. It has many historical sites and amazing nature. Also, its people are very kind and hospitable.\nDiego: … how can I get more information about Iran? — Carlos: You can check this booklet or may see our website.\n⟸ گرامر داخل گفت‌وگو: may have، can visit، can get، may see (فعل وجهی).\n   🔤 «فعل» یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد. مثال: run، read، is.\n📚 واژگان Conversation: plan = برنامه‌ریزی کردن | agent = نماینده، کارگزار (travel agent) | choice = انتخاب | probably = احتمالاً | hospitable = مهمان‌نواز | suggestion = پیشنهاد | destination = مقصد\n📚 Get Ready (ص ۹۹–۱۰۱): passport (Everyone needs this to travel abroad) | travel agency | tourist attractions | pilgrims = زائران | booklet = کتابچه | sites = مکان‌ها (historical sites) | vacation = تعطیلات\n📚 New Words A (ص ۱۰۳):\n• international = بین‌المللی\n   کتاب: Mehrabad is one of the first international airports of Iran.\n• pyramid = هرم\n   کتاب: There are more than 100 pyramids in Egypt.\n• ancient = باستانی\n   کتاب: Ancient wind towers of Iran are attractive to tourists.\n• attractive = جذاب\n• billion = میلیارد\n   کتاب: Around one billion people live in India.\n• across = از میان، در سراسر\n   کتاب: Camels can travel across hot and dry deserts with little food and water.\n📚 New Words B (ص ۱۰۴):\n• entertainment = سرگرمی\n   کتاب: He plays the piano only for his entertainment.\n• domestic = داخلی\n   کتاب: Domestic flights are cheaper than international flights.\n• culture = فرهنگ\n   کتاب: Alice is studying Persian language and culture.\n• range = مجموعه، طیف\n   کتاب: This shop sells a wide range of garden fruits.",
            visualDiagramText = "domestic ≠ international\ntourist → destination → attractions / historical sites\npilgrims → holy shrines",
            memoryTrick = "«domestic = داخل خانه (کشور خودت)؛ abroad = بیرون از کشور»."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "Reading: Iran: A True Paradise",
            simpleExplanation = "📖 خلاصهٔ متن (کتاب، ص ۱۰۵):\n• Every year, about one billion tourists travel around the world. Tourism is traveling for entertainment, health, sport or learning about the culture of a nation.\n• Tourism can be domestic or international. Domestic tourists travel to different parts of their own country. International tourists travel abroad.\n• Egypt is one of the oldest countries of Africa. It is famous for its wonderful pyramids. France, Italy and Spain are three beautiful European countries … Brazil, Peru and Chile are in South America. They are famous for their ancient history and amazing nature.\n• In Asia, Iran is a great destination … Iran is a four-season country and tourists can find a range of activities from skiing to desert touring … Many Muslims also travel to Iran and go to holy shrines in Mashhad, Qom and Shiraz. Iranian people are hospitable and kind …\n✅ درک مطلب کتاب (ص ۱۰۶): Which one is a four-season country? ⟸ Iran | South American countries are famous for ⟸ amazing nature | pyramids ⟸ Africa.\nTrue/False: Holy shrines in Iran are destinations only for domestic tourists ⟸ F (Many Muslims also travel to Iran).",
            visualDiagramText = "Tourism: entertainment | health | sport | culture\nDomestic (داخل کشور) ↔ International (abroad)\nEgypt: pyramids | Europe: France, Italy, Spain | S. America: Brazil, Peru, Chile | Asia: Iran (four seasons, shrines)",
            memoryTrick = "«Iran = چهار فصل در یک کشور: از اسکی تا کویرنوردی»."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "Grammar 1: Modals (can, may, must, should)",
            simpleExplanation = "📐 فعل‌های وجهی (کتاب، ص ۱۰۷–۱۰۹): فاعل + modal + فعل ساده (برای همهٔ فاعل‌ها یکسان، بدون to و بدون s).\n   🔤 «فاعل» یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله. مثال: Ali در Ali reads..\n• can = توانستن ⟸ کتاب: The translator can speak four languages. / منفی: You cannot (can’t) speak Japanese. / Please help me. I cannot swim.\n• may = ممکن است؛ اجازه ⟸ کتاب: The tourists may stay in Iran for two more days. / May I sit down? / منفی: He may not watch TV.\n• must = باید (اجبار) ⟸ کتاب: She must get a passport first. / You must drive carefully. / must not = نباید، ممنوع: Children must not eat fast food. It is not good for their health.\n• should = بهتر است، باید (توصیه) ⟸ کتاب: Everyone should respect other people’s culture. / We should not (shouldn’t) be careless in a foreign country.\nسؤالی: modal + فاعل + فعل ساده؟ ⟸ کتاب: Can you speak Korean? / Must she get a passport first? / Should travelers protect nature?\n📖 متن کتاب (ص ۱۰۷): They must get passports and visas … They should go to the embassy … We must not break any rule … We should not write anything on buildings.\n✍️ تمرین E کتاب (ص ۱۰۹) — جواب‌ها: When people get the flu, they must visit a doctor. | There are many clouds in the sky. It may rain. | I like to travel to Spain. I should learn Spanish. | He must not do more exercises. His heart is very weak. | You shouldn’t listen to loud music. It hurts your ears.",
            visualDiagramText = "S + can / may / must / should + V\ncan = توانایی | may = احتمال/اجازه | must = اجبار | should = توصیه\nmust not = ممنوع",
            memoryTrick = "«modal مثل will است: بعدش فعل ساده، بی‌s و بی‌to»."
        ),
            ZeroStep(
            stepNumber = 5,
            title = "Grammar 2: Prepositions of Time and Place",
            simpleExplanation = "📐 حرف‌های اضافهٔ زمان (کتاب، ص ۱۱۰):\n• in ⟸ the morning / the afternoon / the evening | September / Shahrivar | (the) spring / summer / fall / winter | Norooz | 2016 / 1395\n• at ⟸ 8 o’clock | night / noon / midnight / midday | sunrise / sunset\n• on ⟸ Wednesday / Friday | Monday morning / Tuesday evening | vacation / holiday\nحرف‌های اضافهٔ مکان (کتاب، ص ۱۱۱):\n• in ⟸ Tehran / Beirut | Italy / Pakistan | Asia / Europe (شهر، کشور، قاره)\n• on ⟸ the table / the desk | page 5\n• next to ⟸ the hospital / the post office (کنارِ)\n• in front of ⟸ the bank / the station (جلوی)\n⚠️ in the morning ولی on Monday morning (وقتی روز هفته بیاید on).",
            visualDiagramText = "TIME: in (ماه، فصل، سال، صبح/عصر) | on (روز، Monday morning) | at (ساعت، night، noon)\nPLACE: in (شهر/کشور/قاره) | on (روی سطح، page 5) | next to | in front of",
            memoryTrick = "«at = نقطه (ساعت)، on = روز، in = بازهٔ بزرگ»."
        ),
            ZeroStep(
            stepNumber = 6,
            title = "Speaking + Pronunciation",
            simpleExplanation = "🗣️ Speaking Strategy: Asking about obligations / possibilities (کتاب، ص ۱۱۲):\nMay I use your camera for my trip? — Honestly, no. I need it this week. You should buy a camera for yourself.\nBut I can’t pay for it now … — Well, you may ask Parvin. She can help you.\nالگوها (جواب کوتاه با همان modal): May I leave the class? — Yes, you may. | Should they be more careful? — Yes, they should. | Must we drive fast? — No, you must not. | Can he speak French? — No, he can’t.\n   🔤 «جواب کوتاه» یعنی جواب بله/نه با فاعل و فعل کمکی. مثال: Yes, I do. / No, she isn't..\n🎧 Pronunciation: تکیهٔ تقابلی (Contrastive Stress) (کتاب، ص ۱۱۴): «When you want to contrast two things, you say both of them with emphasis». کتاب:\n• Were you doing RESEARCH or STUDYING?\n• Who broke the window? ALI or AMIR?\n• Was Jim’s car WHITE or BLUE?\nتمرین کتاب: Do you leave on TUESDAY or THURSDAY? / Is the Taj Mahal in INDIA or CHINA?",
            visualDiagramText = "Q: Modal + S + V ?\nA: Yes, S + modal. / No, S + modal + not.\nA or B? → هر دو با تکیه",
            memoryTrick = "«دو گزینهٔ or = دو کلمهٔ محکم»."
        ),
            ZeroStep(
            stepNumber = 7,
            title = "Writing: Adverbs of manner (قید حالت)",
            simpleExplanation = "✍️ قید (کتاب، ص ۱۱۵–۱۱۷): «An adverb mostly gives more information about the verb». قید حالت می‌گوید کار «چطور» انجام شد و اغلب با ly تمام می‌شود. کتاب:\n• It is an easy language. ⟸ We can learn this language easily.\n• Bahar is a careful driver. ⟸ She drives carefully.\n• The woman was happy. ⟸ She spoke happily.\n• Ali is polite. ⟸ He talks politely.\nساختن قید (ص ۱۱۶):\n• بیشتر صفت‌ها + ly: slow → slowly، quick → quickly، real → really\n• y → ily: angry → angrily، easy → easily\n• ble → bly: possible → possibly، probable → probably\nبی‌قاعده‌ها (ص ۱۱۷): fast → fast | late → late | hard → hard | good → well\n✍️ تمرین کتاب — جواب‌ها: polite → politely، comfortable → comfortably، loud → loudly، wonderful → wonderfully، quiet → quietly، slow → slowly، cruel → cruelly، quick → quickly، suitable → suitably.\nتمرین ص ۱۱۷: Hooshang came late to the class yesterday. / The policeman answered the tourists politely. / Can you talk quietly, please? / Behrooz tried hard to answer all questions. / My teacher speaks French well. / The people of the town generously helped poor people.",
            visualDiagramText = "adjective → adverb\ncareful → carefully | easy → easily | possible → possibly\nfast/hard/late → بدون تغییر | good → well",
            memoryTrick = "«صفت کنار اسم، قید کنار فعل»."
        )
        ),
        goldenFormulas = emptyList(),
        workedExamples = listOf(
            WorkedExample(
            question = "کتاب (ص ۱۰۹): When people get the flu, they (must / can) visit a doctor.",
            stepByStepSolution = "must — اجبار و ضرورت.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کتاب: There are many clouds in the sky. It (may / can) rain.",
            stepByStepSolution = "may — احتمال.",
            commonTrapAlert = "can برای توانایی است."
        ),
            WorkedExample(
            question = "کتاب: He (must not / may not) do more exercises. His heart is very weak.",
            stepByStepSolution = "must not — ممنوعیت به خاطر خطر.",
            commonTrapAlert = "may not یعنی «شاید نکند»، که اینجا معنی را نمی‌رساند."
        ),
            WorkedExample(
            question = "غلط را پیدا کن (تألیفی): «She musts to get a passport first.»",
            stepByStepSolution = "She must get a passport first. — modal بدون s و بدون to.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جواب کوتاه بده (کتاب): Must we drive fast?",
            stepByStepSolution = "No, you must not.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "حرف اضافه (کتاب): ……… Monday morning / ……… night / ……… September",
            stepByStepSolution = "on Monday morning / at night / in September",
            commonTrapAlert = "in Monday morning غلط است."
        ),
            WorkedExample(
            question = "حرف اضافه (کتاب): The book is ……… the table. Read the text ……… page 5.",
            stepByStepSolution = "on — on",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "قید بساز (کتاب، ص ۱۱۶): easy، possible، angry",
            stepByStepSolution = "easily، possibly، angrily",
            commonTrapAlert = "easyly و possiblely غلط‌اند."
        ),
            WorkedExample(
            question = "کتاب (ص ۱۱۷): My teacher speaks French ……… (good)",
            stepByStepSolution = "well — قید بی‌قاعدهٔ good.",
            commonTrapAlert = "goodly وجود ندارد."
        ),
            WorkedExample(
            question = "کتاب: Behrooz tried ……… to answer all questions. (hard)",
            stepByStepSolution = "hard — قید بی‌قاعده، بدون ly (hardly یعنی «به‌ندرت»).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "در Reading، دو نوع گردشگری کدام است؟",
            stepByStepSolution = "domestic (داخل کشور خود) و international (سفر به خارج: travel abroad).",
            commonTrapAlert = "—"
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "Vision 1 · Lesson 4 — Children ……… eat fast food. It is not good for their health. (تست تألیفی از جملهٔ کتاب)",
            options = listOf(
                "may",
                "can",
                "should",
                "must not"
            ),
            correctIndex = 3,
            explanation = "غذای ناسالم برای کودکان ممنوع شده است ⟸ must not (نباید). جملهٔ کتاب، ص ۱۰۸."
        ),
        grade = Grade.G10,
        bookTitle = "Vision 1 (زبان انگلیسی ۱، دهم، چاپ ۱۴۰۳)",
        chapterNumber = 10,
        chapterTitle = "کتاب Vision 1 — پایهٔ دهم",
        sectionNumber = 4,
        keyPoints = listOf(
            "modal + فعل ساده؛ بدون to و s",
            "can توانایی، may احتمال/اجازه، must اجبار، should توصیه، must not ممنوع",
            "in / on / at برای زمان و مکان",
            "Contrastive stress در سؤال‌های or",
            "قید حالت: ly، ily، bly و بی‌قاعده‌ها (fast, hard, late, well)"
        ),
        examTraps = listOf(
            "must not (ممنوع) با don’t have to یکی نیست؛ کتاب فقط must not را آورده است.",
            "on Monday morning ولی in the morning.",
            "hard (سخت) ≠ hardly (به‌ندرت).",
            "📘 مبنا: Vision 1 (زبان انگلیسی ۱، دهم، چاپ ۱۴۰۳) — متن رسمی کتاب درسی (chap.sch.ir)؛ تست‌ها و جمله‌های بدون «کتاب:» تألیفی‌اند و سؤال واقعی کنکور نیستند."
        ),
        glossary = listOf(
            GlossaryItem("destination", "مقصد"),
            GlossaryItem("hospitable", "مهمان‌نواز"),
            GlossaryItem("domestic", "داخلی"),
            GlossaryItem("international", "بین‌المللی"),
            GlossaryItem("entertainment", "سرگرمی"),
            GlossaryItem("modal", "فعل وجهی (can, may, must, should)"),
            GlossaryItem("preposition", "حرف اضافه"),
            GlossaryItem("adverb of manner", "قید حالت")
        )
    )

    private fun p05(): ZeroLesson = ZeroLesson(
        id = "en11-01-understanding-people",
        subjectId = "english",
        orderIndex = 1101,
        levelBadge = "Vision 2 (یازدهم) — Lesson 1",
        title = "Lesson 1 Vision 2 (یازدهم): Understanding People — درک دیگران (زبان‌های دنیا)",
        subtitle = "گفت‌وگو با مترجم صداوسیما (چهار زبان)، واژگان زبان و جامعه، متن Languages of the World و مهارت Scanning، مترادف‌ها، گرامر اسم قابل‌شمارش و غیرقابل‌شمارش + کمیت‌نماها (many/much/a few/a little/…) و واحدهای اندازه (a loaf of …)، عددها پیش از اسم، راهبرد «خرید و پرسیدن قیمت»، تکیهٔ عددهای ten و teen، و نگارش: جملهٔ ساده (فاعل، فعل، مفعول، اطلاعات اضافه).",
        estimatedMinutes = 60,
        whyStudentsStruggle = "سه جای اصلی اشتباه: ۱. many / a few / few فقط با اسم قابل‌شمارش جمع و much / a little / little فقط با غیرقابل‌شمارش؛ lots of / a lot of / some با هر دو؛ ۲. اسم غیرقابل‌شمارش (information، bread، water، milk، money) جمع بسته نمی‌شود و با واحد شمرده می‌شود (two loaves of bread، loaf → loaves)؛ ۳. hundred / thousand / million / billion بعد از عدد s نمی‌گیرند (two hundred languages).",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش + نقشهٔ درس و پیش‌نیاز",
            simpleExplanation = "🟢 اول این‌ها رو بلد باش (از منفی صفر):\n• اسم: یعنی نام شخص، حیوان، جا، چیز یا مفهوم (مثال: book، Iran، love)\n• مفعول: یعنی کسی یا چیزی که کار رویش انجام می‌شود (مثال: a book در I read a book.)\n• جمله: یعنی چند کلمه با فاعل و فعل که یک فکر کامل را می‌رساند (مثال: The bird sings.)\n• غیرقابل‌شمارش: یعنی اسمی که نمی‌شود با عدد شمرد و جمع بسته نمی‌شود (مثال: water، bread، information)\n• قابل‌شمارش: یعنی اسمی که می‌شود با ۱، ۲، ۳ شمرد و جمع بست (مثال: a book → two books)\n• مفرد: یعنی فقط یکی (مثال: a cat، one book)\n• صفت: یعنی کلمه‌ای که اسم را توصیف می‌کند (چه‌جور؟) (مثال: a tall man)\n• فاعل: یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله (مثال: Ali در Ali reads.)\n• فعل: یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد (مثال: run، read، is)\n• ضمیر: یعنی کلمه‌ای که جای اسم می‌نشیند تا تکرار نشود (مثال: he، she، they)\n• قید: یعنی کلمه‌ای که دربارهٔ فعل توضیح می‌دهد (چطور؟ کی؟ کجا؟) (مثال: He runs fast.)\n• تکیه: یعنی محکم‌تر و بلندتر گفتن یک بخش یا یک کلمه (stress) (مثال: TWENty، thirTEEN)\n• مترادف: یعنی دو کلمه با معنی نزدیک (synonym) (مثال: big = large)\n📚 اگر هر کدام را بلد نیستی، اول این درس‌های «پایه از صفر» را بخوان:\n  ⬅ پایه از صفر انگلیسی ۲ (پیش از Vision 1 دهم): خواندن کلمه‌های ساده: صداهای کوتاه و بلند، ترکیب‌های sh, ch, th\n  ⬅ پایه از صفر انگلیسی ۳ (پیش از Vision 1 دهم): کلمه‌های دستور زبان از صفر: اسم، فعل، فاعل، مفعول، صفت، قید، جمله، زمان\n  ⬅ پایه از صفر انگلیسی ۴ (پیش از Vision 1 دهم): ضمیرها و فعل to be (am / is / are، was / were)\n  ⬅ پایه از صفر انگلیسی ۵ (پیش از Vision 1 دهم): have / has، a / an / the، و جمع بستن اسم\n  ⬅ پایه از صفر انگلیسی ۹ (پیش از Vision 1 دهم): واژگان پایه: عدد، رنگ، روز و ماه، خانواده، بدن، فعل‌های روزمره، جمله‌های کلاس\n\n🧩 پیش‌نیاز (اول این‌ها را بلد باش):\n• پایه از صفر انگلیسی ۵: جمع بستن اسم و a / an.\n• پایه از صفر انگلیسی ۳: فاعل، فعل، مفعول.\n• پایه از صفر انگلیسی ۹: عددها.\n\n🗺️ بخش‌های این درس به ترتیب کتاب (صفحهٔ ۱۵ تا ۴۷):\n۱. Interesting Facts و Get Ready (زبان کشورها، تابلوها)\n۲. Conversation: Meysam و Mr. Saberian (مترجم IRIB)\n۳. New Words and Expressions\n۴. Reading: Languages of the World + Reading Strategy: Scanning\n۵. Vocabulary Development: Synonyms\n۶. Grammar: Countable / Uncountable Nouns + Quantifiers + Measure words + Numbers\n۷. Speaking: Shopping (prices & numbers) + Pronunciation: ten / teen\n۸. Writing: Simple Sentences\n\n📘 مبنا: متن رسمی کتاب درسی (chap.sch.ir). مثال‌های کتاب با علامت «کتاب:» آمده‌اند؛ تست‌ها و جمله‌های تمرینی دیگر «تألیفی» هستند و سؤال واقعی کنکور نیستند.\n\n💡 Interesting Facts (کتاب، ص ۱۵): There are about 7000 languages in the world. / One language dies about every fourteen days. / Deaf people use sign language to communicate. / The Holy Quran is available in more than 100 languages.",
            visualDiagramText = "",
            memoryTrick = ""
        ),
            ZeroStep(
            stepNumber = 2,
            title = "Conversation و واژگان جدید",
            simpleExplanation = "🗣️ Conversation (کتاب، ص ۱۹–۲۰): میثم، دانش‌آموز دبیرستان، برای پروژهٔ مدرسه با آقای بابک صابریان، مترجم صداوسیما (IRIB)، مصاحبه می‌کند:\nMeysam: I heard you know three languages. — Mr. Saberian: Well, actually four languages.\nMr. Saberian: Besides my mother tongue, Persian, I know English, French and Russian well.\nMr. Saberian: I began learning English at school when I was thirteen. Then I began learning French in a language institute when I was fifteen. And I learned Russian when I was a university student in Moscow.\nMeysam: Can you use all of them fluently? — Mr. Saberian: I know all of them well, but I use English more.\nMeysam: Do you think language learning should start as early as possible? — Mr. Saberian: My experience says interest and hard work are really more important than age.\nMr. Saberian: To be honest, I enjoy using them all, but my favorite language is absolutely my mother tongue!\n📚 واژگان Conversation: besides = علاوه بر | mother tongue = زبان مادری | experience = تجربه | absolutely = قطعاً، کاملاً | fluently = روان | to be honest = راستش را بخواهی | point = نکته\n📚 New Words A (کتاب، ص ۲۱–۲۲):\n• region = منطقه\n   کتاب: Mazandaran is one of the best farming regions of Iran.\n• continent = قاره\n   کتاب: Asia is the largest continent of the world.\n• exist = وجود داشتن\n   کتاب: Does water really exist on Mars?\n• native = بومی، مادری\n   کتاب: Spanish is Diego’s native language.\n• range = در محدوده‌ای بودن (from … to)\n   کتاب: Dictionary prices range from \$5 to \$15.\n• popular = محبوب، رایج\n   کتاب: Rice is the most popular food in Iran.\n• percent = درصد\n   کتاب: Today, less than 40 percent of people live in villages.\n• imagine = تصور کردن\n   کتاب: Imagine you are traveling in space.\n• meet the needs = نیازها را برآوردن\n   کتاب: … wind power can meet the needs of the world.\n• century = قرن\n   کتاب: We are living in the twenty-first century.\n• by means of = به وسیلهٔ\n   کتاب: Our teacher tried to explain the new word by means of sign language.\n📚 New Words B (ص ۲۳):\n• society = جامعه\n   کتاب: We live in an Islamic society.\n• ability = توانایی\n   کتاب: Human’s ability to talk makes him different from animals.\n• vary = متفاوت بودن\n   کتاب: In some cities, prices vary from shop to shop.\n• make up = تشکیل دادن\n   کتاب: China makes up 18% of the world’s population.\n• despite = با وجودِ، علی‌رغمِ\n   کتاب: I enjoy the weekend, despite the bad weather.",
            visualDiagramText = "mother tongue = native language\nEnglish (13, school) → French (15, institute) → Russian (university, Moscow)\ninterest + hard work > age",
            memoryTrick = "«mother tongue = زبانی که از مادر یاد گرفتی»."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "Reading: Languages of the World + Scanning",
            simpleExplanation = "📖 خلاصهٔ متن (کتاب، ص ۲۴–۲۵):\n• Language is a system of communication. It uses written and spoken forms … People … exchange knowledge, beliefs, wishes, and feelings through it.\n• Languages vary greatly from region to region … today about 7000 languages exist in the world.\n• There are more than 2000 languages in Africa, 1000 in the Americas, more than 2250 in Asia, about 230 in Europe, and more than 1300 in Oceania.\n• The most popular language in the world is Chinese. More than one billion people in the world speak Chinese. Interestingly, English has fewer native speakers than Chinese, but there are about one billion learners of English …\n• About fifty percent of the world’s languages have fewer than 5000 speakers … 204 languages had fewer than 10 speakers and 344 languages had between 10 and 99 speakers. The 548 languages with fewer than 99 speakers make up nearly 8 percent of the world’s languages. We call them ‘endangered languages’.\n• All languages are really valuable, despite their differences … we should respect all languages …\n🔍 Reading Strategy — Scanning (کتاب، ص ۲۵): برای پیدا کردن سریع یک اطلاعات خاص (عدد، اسم، کلمه): ۱. تصویر روشنی از آنچه دنبالش هستی در ذهن بساز ۲. چشم را سریع روی متن حرکت بده، همهٔ کلمه‌ها را نخوان ۳. وقتی پیدا شد، بایست، جمله را بخوان و علامت بزن.\n✅ تمرین A کتاب (ص ۲۶) — جواب‌ها: زبان‌های با کمتر از ۱۰ گوینده ⟸ 204 | درصد زبان‌های در خطر ⟸ 8 | زبان‌های با کمتر از ۹۹ گوینده ⟸ 548 | زبان‌های اقیانوسیه ⟸ 1300 (عدد اضافه: 2250).\nتمرین B: زبانی با بیش از یک میلیارد زبان‌آموز ⟸ English | قاره با هزار زبان ⟸ the Americas | زبان با بیشترین گویندهٔ بومی ⟸ Chinese.",
            visualDiagramText = "~7000 languages\nAsia 2250+ | Africa 2000+ | Oceania 1300+ | Americas 1000 | Europe ~230\nChinese: 1 billion+ speakers | English: ~1 billion learners\n548 endangered (<99 speakers) ≈ 8%",
            memoryTrick = "«Scanning = مثل پیدا کردن اسمت در فهرست؛ همه را نمی‌خوانی»."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "Vocabulary: Synonyms (مترادف‌ها)",
            simpleExplanation = "🔤 Synonyms (کتاب، ص ۲۷): «Synonyms are words with similar meanings»؛ مثل hard = difficult و begin = start. یاد گرفتن مترادف راه خوبی برای گسترش واژگان است.\nتمرین A کتاب: small = tiny | powerful = strong | quick = fast | simple = easy\nتمرین B کتاب — جواب‌ها: amazing = wonderful | seek = search for | quit = give up | fortunately = luckily\nتمرین C کتاب (از متن): largely ⟸ greatly (Languages vary greatly) | to form ⟸ make up | to think of ⟸ imagine",
            visualDiagramText = "hard = difficult | begin = start\nsmall = tiny | quick = fast | simple = easy\nquit = give up | seek = search for",
            memoryTrick = "«مترادف = دو لباس برای یک معنی»."
        ),
            ZeroStep(
            stepNumber = 5,
            title = "Grammar: Countable / Uncountable Nouns + Quantifiers",
            simpleExplanation = "📐 اسم قابل‌شمارش و غیرقابل‌شمارش (کتاب، ص ۲۸–۳۱):\n   🔤 «غیرقابل‌شمارش» یعنی اسمی که نمی‌شود با عدد شمرد و جمع بسته نمی‌شود. مثال: water، bread، information.\n   🔤 «قابل‌شمارش» یعنی اسمی که می‌شود با ۱، ۲، ۳ شمرد و جمع بست. مثال: a book → two books.\n• قابل‌شمارش مفرد: a car / a book / a bird / a man\n   🔤 «مفرد» یعنی فقط یکی. مثال: a cat، one book.\n• قابل‌شمارش جمع: two cars / some, many books / lots of, a lot of birds / few, a few men\n• غیرقابل‌شمارش: traffic / some, much information / lots of, a lot of chicken soup / little, a little bread\nسؤال و جواب (کتاب، ص ۲۹):\n• How many cars are there in the street? ⟸ There are two / some / many / lots of / a few / few cars.\n• How much information does your teacher need? ⟸ She needs some / much / lots of / a little / little information.\n📏 واحدهای اندازه با غیرقابل‌شمارش (Hint کتاب، ص ۳۰): a bottle of water | a cup of tea, coffee | a glass of water, juice | a bag of rice, sugar | a piece of cake, paper | a slice of watermelon, banana | a kilo of meat, rice | a loaf of bread (جمع: two loaves of bread)\n✍️ تمرین E کتاب (ص ۳۱) — جواب‌ها: The students need to read many books about history. | Please buy a loaf of bread for breakfast. | Children should drink a lot of milk. | We did not have many visitors this week. | Could you please bring me a glass of water?\n🔢 عدد پیش از اسم (کتاب، ص ۳۲–۳۳): a / one car، two … ninety-nine (twenty-one، forty-two …)، one hundred، one thousand، one million، one billion + اسم جمع. عدد + صفت + اسم: two hundred … ten billion Canadian dollars / an interesting movie.\n   🔤 «صفت» یعنی کلمه‌ای که اسم را توصیف می‌کند (چه‌جور؟). مثال: a tall man.",
            visualDiagramText = "Countable: How many? → many / a few / few\nUncountable: How much? → much / a little / little\nBoth: some, lots of, a lot of\nUncountable + unit: a loaf of bread, a glass of water",
            memoryTrick = "«many = دانه‌دانه (شمردنی)، much = کپه‌ای (ریختنی)»."
        ),
            ZeroStep(
            stepNumber = 6,
            title = "Speaking + Pronunciation",
            simpleExplanation = "🗣️ Speaking Strategy: Shopping, asking about prices and numbers (کتاب، ص ۳۴): برای قیمت how much و برای تعداد how many:\nMay I help you? — Yes, please. I’m looking for some birthday candles.\nHow many candles do you need? — I need 12 birthday candles.\nHow much are those? — 20 000 Tomans. — What about these? — 10 000 Tomans. — I think I’ll take these.\nالگوها: How much do/does … cost? | How much is it? | How much are they? | How many … are there?\n🎧 Pronunciation (کتاب، ص ۳۶):\n• «Ten numbers» تکیهٔ قوی روی بخش اول: TWENty، THIRty، FORty، FIFty، SIXty، SEVenty، EIGHTy، NINEty\n• «teen numbers» تکیهٔ قوی روی teen: She is almost thirTEEN. / Did you say EIGHTy or eighTEEN?",
            visualDiagramText = "price → How much …?\nnumber → How many …?\n-ty: STRESS first | -teen: stress TEEN",
            memoryTrick = "«TEEN آخرش محکم است، ty اولش»."
        ),
            ZeroStep(
            stepNumber = 7,
            title = "Writing: Simple Sentences (جملهٔ ساده)",
            simpleExplanation = "✍️ جملهٔ ساده (کتاب، ص ۳۷–۴۵): «every simple sentence must have at least a subject and a verb».\n• فاعل (subject): کسی یا چیزی که جمله دربارهٔ آن است ⟸ بپرس who / what؟ کتاب: Mahan is sleeping. (Mahan) / The bird does not sing. (The bird) / The apple fell down. / The teacher is hard-working.\n   🔤 «فاعل» یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله. مثال: Ali در Ali reads..\n• فعل (verb): آنچه جمله دربارهٔ فاعل می‌گوید ⟸ is sleeping / does not sing / fell down / is (hard-working).\n   🔤 «فعل» یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد. مثال: run، read، is.\n• Hint: فاعل اسم یا ضمیر (I, we, he, she, it, you, they) است؛ جمله با حرف بزرگ شروع و با نقطه (period) تمام می‌شود.\n   🔤 «ضمیر» یعنی کلمه‌ای که جای اسم می‌نشیند تا تکرار نشود. مثال: he، she، they.\n• مفعول (object): اسمی که کار رویش انجام می‌شود ⟸ کتاب: The students are drinking milk. / The students learn English. / Mahdi visited his doctor.\n• اطلاعات اضافه (additional information): قید مکان، زمان و حالت ⟸ کتاب: Ali will have an exam next week. / Zahra studies English at school. / Yesterday, I saw my teacher in the street. / My brother can speak French fluently.\n   🔤 «قید» یعنی کلمه‌ای که دربارهٔ فعل توضیح می‌دهد (چطور؟ کی؟ کجا؟). مثال: He runs fast..\n✍️ تمرین A کتاب (ص ۴۰): «she laughed» ⟸ She laughed. ✓ | «the lion died» ⟸ The lion died. ✓ | «the tree will fall down» ⟸ The tree will fall down. ✓ | «it is very good for children» ⟸ It is very good for children. ✓ | «studying in the library» ✗ (فاعل و فعل کامل ندارد) | «a beautiful lake in the forest» ✗ (فعل ندارد).\nتمرین D (ص ۴۳): مفعول‌ها ⟸ English (Mina speaks English) | our neighbors | جمله‌های The boy runs fast، Shadi is working at home و Ali is a smart student مفعول ندارند.",
            visualDiagramText = "S + V (+ O) (+ AI: place / time / manner)\nShe studies English at school every week.\n S     V      O     AI(place) AI(time)",
            memoryTrick = "«جمله بدون فعل مثل ماشین بدون موتور است»."
        )
        ),
        goldenFormulas = emptyList(),
        workedExamples = listOf(
            WorkedExample(
            question = "کتاب (ص ۳۱): The students need to read (many / much) books about history.",
            stepByStepSolution = "many — books قابل‌شمارش جمع است.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کتاب: Please buy (a loaf of / a bottle of) bread for breakfast.",
            stepByStepSolution = "a loaf of — واحد نان.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کتاب: Could you please bring me (a glass of / a piece of) water?",
            stepByStepSolution = "a glass of",
            commonTrapAlert = "a piece of برای cake و paper است."
        ),
            WorkedExample(
            question = "سؤال بساز (تألیفی): ……… milk do you drink each day?",
            stepByStepSolution = "How much — milk غیرقابل‌شمارش است. (کتاب: How much milk do you drink each day?)",
            commonTrapAlert = "How many milk غلط است."
        ),
            WorkedExample(
            question = "جمع درست (کتاب، ص ۳۰): two ……… of bread",
            stepByStepSolution = "two loaves of bread (loaf → loaves)",
            commonTrapAlert = "two breads و two loafs غلط‌اند."
        ),
            WorkedExample(
            question = "کدام درست است؟ «three hundreds languages» یا «three hundred languages»؟",
            stepByStepSolution = "three hundred languages — hundred بعد از عدد s نمی‌گیرد.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "Scanning (کتاب): درصد زبان‌های در معرض خطر و تعدادشان؟",
            stepByStepSolution = "548 زبان (کمتر از ۹۹ گوینده) که نزدیک ۸ درصد زبان‌های دنیا را تشکیل می‌دهند (make up nearly 8 percent).",
            commonTrapAlert = "۲۰۴ فقط زبان‌های با کمتر از ۱۰ گوینده است."
        ),
            WorkedExample(
            question = "مترادف (کتاب، ص ۲۷): quit = ……… ، seek = ………",
            stepByStepSolution = "give up — search for",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "فاعل، فعل، مفعول و اطلاعات اضافه (کتاب، ص ۴۵): «Last night, my mother made cookies.»",
            stepByStepSolution = "Last night = AI (time)، my mother = S، made = V، cookies = O",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "تکیهٔ کلمه (کتاب، ص ۳۶): در «eighty» و «eighteen» تکیه کجاست؟",
            stepByStepSolution = "EIGHTy (بخش اول) — eighTEEN (بخش teen).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "آقای صابریان زبان فرانسه را کِی و کجا یاد گرفت؟",
            stepByStepSolution = "in a language institute when he was fifteen (در ۱۵ سالگی در آموزشگاه زبان).",
            commonTrapAlert = "انگلیسی در ۱۳ سالگی در مدرسه و روسی در دانشگاه مسکو بود."
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "Vision 2 · Lesson 1 — There isn’t ……… bread in the kitchen. Please buy two ……… . (تألیفی)",
            options = listOf(
                "much / loaves of bread",
                "many / loaf of bread",
                "much / breads",
                "many / loaves of breads"
            ),
            correctIndex = 0,
            explanation = "bread غیرقابل‌شمارش است ⟸ much؛ و با واحد loaf شمرده می‌شود که جمعش loaves است."
        ),
        grade = Grade.G11,
        bookTitle = "Vision 2 (زبان انگلیسی ۲، یازدهم، چاپ ۱۴۰۴)",
        chapterNumber = 11,
        chapterTitle = "کتاب Vision 2 — پایهٔ یازدهم",
        sectionNumber = 1,
        keyPoints = listOf(
            "many / a few / few + قابل‌شمارش جمع؛ much / a little / little + غیرقابل‌شمارش",
            "How many? برای تعداد؛ How much? برای مقدار و قیمت",
            "واحدها: a loaf of bread، a glass of water، a piece of cake …",
            "عدد + hundred/thousand/million بدون s",
            "جملهٔ ساده: S + V (+ O) (+ AI)",
            "Scanning: پیدا کردن سریع اطلاعات خاص"
        ),
        examTraps = listOf(
            "information، bread، water، money، milk غیرقابل‌شمارش‌اند.",
            "few (کم، منفی) با a few (چند تا، مثبت) فرق دارد؛ همین‌طور little و a little.",
            "loaf → loaves.",
            "📘 مبنا: Vision 2 (زبان انگلیسی ۲، یازدهم، چاپ ۱۴۰۴) — متن رسمی کتاب درسی (chap.sch.ir)؛ تست‌ها و جمله‌های بدون «کتاب:» تألیفی‌اند و سؤال واقعی کنکور نیستند."
        ),
        glossary = listOf(
            GlossaryItem("mother tongue", "زبان مادری"),
            GlossaryItem("fluently", "روان"),
            GlossaryItem("vary", "متفاوت بودن"),
            GlossaryItem("make up", "تشکیل دادن"),
            GlossaryItem("despite", "با وجودِ"),
            GlossaryItem("scanning", "جست‌وجوی سریع اطلاعات خاص"),
            GlossaryItem("countable / uncountable", "قابل‌شمارش / غیرقابل‌شمارش"),
            GlossaryItem("synonym", "مترادف")
        )
    )

    private fun p06(): ZeroLesson = ZeroLesson(
        id = "en11-02-healthy-lifestyle",
        subjectId = "english",
        orderIndex = 1102,
        levelBadge = "Vision 2 (یازدهم) — Lesson 2",
        title = "Lesson 2 Vision 2 (یازدهم): A Healthy Lifestyle — سبک زندگی سالم",
        subtitle = "گفت‌وگوی سینا و بهزاد (couch potato)، واژگان سلامت، متن Having a Healthier and Longer Life و مهارت Skimming، پیشوند و پسوند، گرامر حال کامل (have/has + شکل سوم فعل) با since، for، yet، ever، فعل‌های دوکلمه‌ای (phrasal verbs)، راهبرد «گفتن تجربه‌های گذشته»، تکیه روی همهٔ کلمه‌ها در موقعیت اضطراری، و نگارش: اسم مصدر (gerund).",
        estimatedMinutes = 60,
        whyStudentsStruggle = "سه جای اصلی اشتباه: ۱. حال کامل = have/has + شکل سوم فعل (has written، have gone)؛ با he/she/it «has»؛ ۲. since + نقطهٔ شروع (since 2008، since Norooz) ولی for + طول مدت (for 20 years، for three months)؛ ۳. اسم مصدر (V-ing) با حال استمراری فرق دارد: My hobby is writing poems (اسم مصدر) / She is writing an email now (استمراری). بعد از enjoy، finish، give up، quit، keep on، practice، imagine و بعد از حرف اضافه (good at، interested in) فعل ing می‌آید.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش + نقشهٔ درس و پیش‌نیاز",
            simpleExplanation = "🟢 اول این‌ها رو بلد باش (از منفی صفر):\n• شکل سوم فعل: یعنی سومین ستون جدول فعل (past participle)؛ در باقاعده‌ها با ed و در بی‌قاعده‌ها باید حفظ شود (مثال: go – went – gone، play – played – played)\n• گذشتهٔ ساده: یعنی زمانی که کار تمام‌شده در گذشته را می‌گوید (مثال: I played football yesterday.)\n• فعل: یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد (مثال: run، read، is)\n• جمله: یعنی چند کلمه با فاعل و فعل که یک فکر کامل را می‌رساند (مثال: The bird sings.)\n• اسم مصدر: یعنی فعل + ing که نقش اسم دارد (gerund) (مثال: Swimming is fun.)\n• فاعل: یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله (مثال: Ali در Ali reads.)\n• اسم: یعنی نام شخص، حیوان، جا، چیز یا مفهوم (مثال: book، Iran، love)\n• صفت: یعنی کلمه‌ای که اسم را توصیف می‌کند (چه‌جور؟) (مثال: a tall man)\n• پیشوند: یعنی چند حرف که اول کلمه می‌آید و معنی را عوض می‌کند (prefix) (مثال: un + happy = unhappy)\n• مصدر: یعنی شکل to + فعل ساده (infinitive) (مثال: to learn، to go)\n• مفعول: یعنی کسی یا چیزی که کار رویش انجام می‌شود (مثال: a book در I read a book.)\n• مفرد: یعنی فقط یکی (مثال: a cat، one book)\n• حرف اضافه: یعنی کلمهٔ کوچکی مثل in، on، at که رابطهٔ جا یا زمان را نشان می‌دهد (مثال: on the table، at 8 o'clock)\n• پسوند: یعنی چند حرف که آخر کلمه می‌آید و نوع کلمه را عوض می‌کند (suffix) (مثال: care + ful = careful)\n📚 اگر هر کدام را بلد نیستی، اول این درس‌های «پایه از صفر» را بخوان:\n  ⬅ پایه از صفر انگلیسی ۳ (پیش از Vision 1 دهم): کلمه‌های دستور زبان از صفر: اسم، فعل، فاعل، مفعول، صفت، قید، جمله، زمان\n  ⬅ پایه از صفر انگلیسی ۵ (پیش از Vision 1 دهم): have / has، a / an / the، و جمع بستن اسم\n  ⬅ پایه از صفر انگلیسی ۷ (پیش از Vision 1 دهم): زمان گذشتهٔ ساده (Simple Past): ed، فعل‌های بی‌قاعده، did\n  ⬅ پایه از صفر انگلیسی ۹ (پیش از Vision 1 دهم): واژگان پایه: عدد، رنگ، روز و ماه، خانواده، بدن، فعل‌های روزمره، جمله‌های کلاس\n\n🧩 پیش‌نیاز (اول این‌ها را بلد باش):\n• پایه از صفر انگلیسی ۷: گذشتهٔ ساده و فعل‌های بی‌قاعده (شکل سوم فعل).\n• پایه از صفر انگلیسی ۵: have / has.\n\n🗺️ بخش‌های این درس به ترتیب کتاب (صفحهٔ ۴۹ تا ۷۹):\n۱. Interesting Facts و Get Ready (عادت‌های سالم، هرم غذایی، قیدهای تکرار)\n۲. Conversation: Sina و Behzad\n۳. New Words and Expressions\n۴. Reading: Having a Healthier and Longer Life + Reading Strategy: Skimming\n۵. Vocabulary Development: Prefixes and Suffixes\n۶. Grammar: Present Perfect + since / for / yet / ever + Phrasal verbs\n۷. Speaking: past experiences + Pronunciation: stress in emergencies\n۸. Writing: Gerunds\n\n📘 مبنا: متن رسمی کتاب درسی (chap.sch.ir). مثال‌های کتاب با علامت «کتاب:» آمده‌اند؛ تست‌ها و جمله‌های تمرینی دیگر «تألیفی» هستند و سؤال واقعی کنکور نیستند.\n\n💡 Interesting Facts (کتاب، ص ۴۹): People with higher education usually live longer. / Sitting a lot increases health risks. / Laughter is the best medicine for your health. / Our health improves when we visit our friends and family members.",
            visualDiagramText = "",
            memoryTrick = ""
        ),
            ZeroStep(
            stepNumber = 2,
            title = "Conversation و واژگان جدید",
            simpleExplanation = "🗣️ Conversation (کتاب، ص ۵۳–۵۴): سینا و بهزاد دوستان قدیمی‌اند و حدود سه ماه همدیگر را ندیده‌اند:\nBehzad: … I haven’t seen you since Norooz.\nSina: … I am home most of the time … surfing the net and playing computer games … I rarely go out and hang out with my friends.\nBehzad: Reza and I are going to Darband for climbing and walking this Thursday … Will you come with us?\nSina: … I haven’t been there for a long time. I prefer to stay home and watch my movies …\nBehzad: Come on! Stop being a couch potato! I guess you haven’t exercised for a long time …\nSina: … I’ve gained five kilos in three months …\nBehzad: Working with computers for a long time makes people sick and depressed. I’ve read about this somewhere.\nSina: All right. You won! … When and where should we meet?\n⟸ گرامر داخل گفت‌وگو: haven’t seen … since، haven’t been … for، I’ve gained، I’ve read (حال کامل) و Working with computers … makes (اسم مصدر به‌عنوان فاعل).\n   🔤 «اسم مصدر» یعنی فعل + ing که نقش اسم دارد (gerund). مثال: Swimming is fun..\n   🔤 «فاعل» یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله. مثال: Ali در Ali reads..\n📚 واژگان Conversation: rarely = به‌ندرت | couch potato = آدم تنبلی که مدام پای تلویزیون است | gain weight = وزن اضافه کردن | depressed = افسرده | You won! = تو بردی! (قبول دارم)\n📚 New Words A (کتاب، ص ۵۵–۵۶):\n• diet = رژیم غذایی، تغذیه\n   کتاب: Eating vegetables is an important part of a healthy diet.\n• heartbeat = ضربان قلب\n   کتاب: The doctor is listening to my grandfather’s heartbeat.\n• blood pressure = فشار خون\n   کتاب: My uncle has high blood pressure.\n• measure = اندازه گرفتن\n   کتاب: My sister measures herself every month.\n• heart attack = حملهٔ قلبی\n   کتاب: Our neighbor had a heart attack yesterday.\n• serving = وعده، پرس (غذا)\n   کتاب: One serving of rice is not enough for them.\n• harmful = مضر\n   کتاب: Smoking is harmful to everyone.\n• habit = عادت\n   کتاب: Arash has a bad eating habit.\n• addiction = اعتیاد\n   کتاب: Today, addiction to technology is a big problem.\n📚 New Words B (ص ۵۷):\n• physical = جسمی\n   کتاب: Swimming is a physical sport.\n• calm = آرام\n   کتاب: My teacher has a very calm manner.\n• balanced = متعادل\n   کتاب: A balanced diet contains lots of fruits and green vegetables.\n• recent = اخیر\n   کتاب: The price of bananas has increased in recent weeks.\n• emotional = عاطفی، روحی\n   کتاب: Her doctor said the problem was more emotional than physical.\n• prevent = پیشگیری کردن\n   کتاب: Daily exercise can prevent diseases.\n• relationship = رابطه\n   کتاب: She has a very good relationship with her aunt.",
            visualDiagramText = "couch potato → gain weight → depressed\nhealthy: balanced diet + exercise + relationships + calm\nharmful: smoking, addiction, junk food",
            memoryTrick = "«couch potato = سیب‌زمینیِ روی مبل!»"
        ),
            ZeroStep(
            stepNumber = 3,
            title = "Reading + Skimming",
            simpleExplanation = "📖 خلاصهٔ متن (کتاب، ص ۵۸–۵۹):\n• Most people have a special diet or do lots of exercise; however, without a careful plan they may hurt themselves.\n• First they should check their general health. Measuring blood pressure and heartbeat is the most important thing to do. They also need to check their family health history.\n• … eating healthy food helps people live longer and prevents diseases. Eating junk food makes people gain weight, and increases the risk of heart attack. Eating balanced servings of bread, vegetables, fruits, protein, and oil is necessary for everyone. Also, daily exercises improve people’s health condition.\n• … having healthy relationships with others. Recent research has shown that a good social life decreases the risk of death.\n• Bad habits and addiction can be harmful to health. One day of smoking can take around 5 hours away from the smoker’s life. Addiction to technology … is also dangerous.\n• Above all, the most important thing to enjoy a good life is having emotional health. Praying decreases stress and gives people a calm and balanced life.\n🔍 Reading Strategy — Skimming (کتاب، ص ۵۹): برای فهمیدن موضوع و «ایدهٔ اصلی»: عنوان را بخوان، به عکس‌ها نگاه کن، خط اول و آخر هر پاراگراف را بخوان، سریع بخوان (جزئیات مهم نیست)، ایدهٔ اصلی را بنویس. موضوع ⟸ What is the passage about? \n✅ تمرین B کتاب (ص ۶۰): ایدهٔ اصلی ⟸ Having a healthy and long life needs a careful plan. | تمرین C: خطر حملهٔ قلبی را چه بالا می‌برد؟ ⟸ Eating junk food | سلامت عمومی را چطور بسنجیم؟ ⟸ Measuring blood pressure and heartbeat | مهم‌ترین عامل ⟸ having emotional health.",
            visualDiagramText = "plan → check health (blood pressure, heartbeat, family history)\n→ physical health (food, exercise) → relationships\n→ avoid bad habits/addiction → emotional health (praying) = most important",
            memoryTrick = "«Skimming = سرسری برای ایدهٔ اصلی؛ Scanning = شکار یک اطلاعات»."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "Vocabulary: Prefixes and Suffixes",
            simpleExplanation = "🔤 پیشوند (Prefix) (کتاب، ص ۶۱): re- = again (rewrite) | un- = not (unimportant) | in- = not (incorrect) | im- = not (impossible) | dis- = not / opposite of (dislike) | mid- = middle (midday)\n🔤 پسوند (Suffix) (کتاب، ص ۶۲):\n• اسم‌ساز: -er / -or (writer، translator) | -ness (happiness) | -ion / -tion / -sion (creation)\n   🔤 «اسم» یعنی نام شخص، حیوان، جا، چیز یا مفهوم. مثال: book، Iran، love.\n• صفت‌ساز: -ful (useful) | -ous (dangerous) | -y (rainy) | -al (natural)\n   🔤 «صفت» یعنی کلمه‌ای که اسم را توصیف می‌کند (چه‌جور؟). مثال: a tall man.\n• قیدساز: -ly (slowly)\n✍️ تمرین کتاب (ص ۶۳): پیشوندها ⟸ disagree، midterm، unsafe، incomplete، disorder، unfortunately (uncle، read، image، reality پیشوند ندارند). پسوندها ⟸ scanner، powerful، homeless، invitation، cultural، famous.\n   🔤 «پیشوند» یعنی چند حرف که اول کلمه می‌آید و معنی را عوض می‌کند (prefix). مثال: un + happy = unhappy.\nتمرین D — صفت از متن: care → careful | health → healthy | danger → dangerous | emotion → emotional",
            visualDiagramText = "PREFIX + root: re- un- in- im- dis- mid-\nroot + SUFFIX: -er/-or -ness -ion (noun) | -ful -ous -y -al (adj) | -ly (adv)",
            memoryTrick = "«پیشوند معنی را عوض می‌کند، پسوند نوع کلمه را»."
        ),
            ZeroStep(
            stepNumber = 5,
            title = "Grammar: Present Perfect (حال کامل)",
            simpleExplanation = "📐 حال کامل (کتاب، ص ۶۴–۶۷): کاری که در گذشته شروع شده یا انجام شده و اثر یا ادامه‌اش به حال می‌رسد.\nساختار: فاعل + have / has + شکل سوم فعل (past participle)\n• مثبت ⟸ کتاب: Amir has written a letter. / I have watched that movie.\n• منفی (haven’t / hasn’t) ⟸ کتاب: My mother has not made a cake. / The students haven’t finished their homework.\n• سؤالی (Have / Has + فاعل + p.p.؟) ⟸ کتاب: Have you been to Paris? / Has Mr. Ahmadi produced that movie?\n⏱️ قیدهای حال کامل (کتاب، ص ۶۷):\n• since + نقطهٔ شروع ⟸ I’ve known them since 2008.\n• for + طول مدت ⟸ We’ve lived here for 20 years.\n• yet (منفی و سؤالی، آخر جمله) ⟸ He hasn’t got a job yet.\n• ever (سؤالی: «تا حالا») ⟸ Have they ever traveled to Madrid?\n✍️ تمرین E کتاب (ص ۶۶) — جواب‌ها: I have had a very interesting life | When I was a kid, I wanted to become a firefighter | After university, I joined the Fire Service | I have worked there for 30 years | I worked very hard … | I have been in many missions for the past 25 years | how many lives I have saved and how many people I have made happy | I have enjoyed every minute …\n⟸ زمان گذشتهٔ مشخص (When I was a kid، After university) ⟸ گذشتهٔ ساده.\n🔗 Phrasal verbs (کتاب، ص ۶۸): call back = دوباره زنگ زدن | check in = پذیرش گرفتن (هتل) | get up / wake up = بیدار شدن | give up = ترک کردن | grow up = بزرگ شدن | hurry up = عجله کردن | look after = مراقبت کردن | turn off = خاموش کردن",
            visualDiagramText = "S + have/has + V3\nsince 2008 (نقطه) | for 20 years (مدت)\nyet: ؟/منفی | ever: ؟\nزمان مشخص گذشته → Simple Past",
            memoryTrick = "«since = از کِی؟ for = چه مدت؟»"
        ),
            ZeroStep(
            stepNumber = 6,
            title = "Speaking + Pronunciation",
            simpleExplanation = "🗣️ Speaking Strategy: Talking about past experiences (کتاب، ص ۶۹): با حال کامل از تجربه‌ها بپرس و بگو:\nA: Have you ever played the game ‘Travel to Mars’? — B: Oh, yes. I have learned to play it recently …\nB: … I have attended a Spanish class since last Monday … I haven’t thought about that yet.\nالگوها: Have you ever …? — Yes, I have … it once, last year, … / No, I haven’t. Maybe I try it later.\n🎧 Pronunciation (کتاب، ص ۷۱): «In some situations, emergencies for example, all of the words are important. In that case, all words carry stress.» کتاب: WATCH OUT! / COME BACK! / SIT DOWN! / GO AWAY! / TAKE CARE! — تمرین: GET AWAY! / TURN ROUND! / WAKE UP! / HURRY UP!",
            visualDiagramText = "Have you ever + V3 …?\nYes, I have. / No, I haven’t.\nEmergency: ALL words stressed",
            memoryTrick = "«Watch out! هر دو کلمه فریاد است»."
        ),
            ZeroStep(
            stepNumber = 7,
            title = "Writing: Gerunds (اسم مصدر)",
            simpleExplanation = "✍️ اسم مصدر (کتاب، ص ۷۲–۷۷): «A gerund is a verb + -ing that works like a noun». می‌تواند فاعل یا مفعول باشد.\n   🔤 «مصدر» یعنی شکل to + فعل ساده (infinitive). مثال: to learn، to go.\n   🔤 «مفعول» یعنی کسی یا چیزی که کار رویش انجام می‌شود. مثال: a book در I read a book..\n• فاعل ⟸ کتاب: Cycling is good exercise. / Swimming is useful for everyone. / Reading helps us learn English.\n• یک gerund فاعل = فعل مفرد: Walking makes me happy. | دو gerund = فعل جمع: Cycling and jogging are my favorite sports.\n   🔤 «مفرد» یعنی فقط یکی. مثال: a cat، one book.\n• gerund + اسم: Playing football was his fun. / Taking photos is her hobby.\n• Hint: در تابلوها NO + ing یعنی ممنوع: NO FISHING، NO SMOKING، NO PARKING.\n• مفعول، بعد از فعل‌های enjoy، finish، give up، imagine، keep on، practice، quit، love ⟸ کتاب: I enjoy swimming. / Maryam loves reading.\n• go + ing برای سرگرمی‌ها ⟸ Let’s go shopping. / Yesterday, we went biking. (go fishing / skiing / swimming / skating / jogging / sailing / running)\n• بعد از حرف اضافه ⟸ کتاب: Parastoo is good at speaking and writing German. / Alice is interested in playing tennis. / What do you think about living in a village? / I am tired of washing the dishes.\n   🔤 «حرف اضافه» یعنی کلمهٔ کوچکی مثل in، on، at که رابطهٔ جا یا زمان را نشان می‌دهد. مثال: on the table، at 8 o'clock.\n⚠️ Hint کتاب (ص ۷۶): gerund ≠ حال استمراری: Maryam’s favorite hobby is writing poems. (gerund) / Maryam is writing an email now. (استمراری)\nتمرین D کتاب: gerund ⟸ watching در Farzaneh enjoys watching scientific movies و hiking در My favorite sport is hiking؛ were watching و is cycling استمراری‌اند.",
            visualDiagramText = "V-ing = noun\nSubject: Swimming is useful.\nObject: enjoy / finish / give up / quit + V-ing\ngo + V-ing | preposition + V-ing\n≠ be + V-ing (progressive)",
            memoryTrick = "«اگر بتوانی جایش «این کار» بگذاری، gerund است»."
        )
        ),
        goldenFormulas = emptyList(),
        workedExamples = listOf(
            WorkedExample(
            question = "کتاب: I’ve known them ……… 2008. / We’ve lived here ……… 20 years.",
            stepByStepSolution = "since — for (since + نقطهٔ شروع، for + طول مدت).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کتاب (ص ۶۶): After university, I (join / joined) the Fire Service.",
            stepByStepSolution = "joined — زمان مشخص گذشته (After university) ⟸ گذشتهٔ ساده.",
            commonTrapAlert = "have joined با زمان مشخص گذشته نمی‌آید."
        ),
            WorkedExample(
            question = "کتاب (ص ۶۶): I (have worked / work) there for 30 years.",
            stepByStepSolution = "have worked — از گذشته تا حال ادامه دارد (for 30 years).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "منفی کن (کتاب): My mother has made a cake.",
            stepByStepSolution = "My mother has not (hasn’t) made a cake.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "سؤالی با ever بساز (کتاب): they / travel to Madrid",
            stepByStepSolution = "Have they ever traveled to Madrid?",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کدام gerund است؟ (کتاب، ص ۷۶) «Saeed is cycling in the park right now.» یا «My favorite sport is hiking.»",
            stepByStepSolution = "hiking — نقش اسم دارد؛ is cycling حال استمراری است.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "فعل مناسب (کتاب، ص ۷۲): Cycling and jogging (is / are) my favorite sports.",
            stepByStepSolution = "are — دو gerund فاعل جمع می‌سازند.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کامل کن (کتاب، ص ۷۳): ……… fast food makes you fat. (eat)",
            stepByStepSolution = "Eating fast food makes you fat.",
            commonTrapAlert = "To eat هم دستوری است ولی کتاب gerund را طبیعی‌تر می‌داند."
        ),
            WorkedExample(
            question = "پیشوند/پسوند (کتاب، ص ۶۳): صفتِ danger و emotion؟",
            stepByStepSolution = "dangerous — emotional",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "ایدهٔ اصلی Reading (کتاب، Skimming)؟",
            stepByStepSolution = "Having a healthy and long life needs a careful plan.",
            commonTrapAlert = "«Smoking is harmful» فقط جزئیات یک پاراگراف است."
        ),
            WorkedExample(
            question = "معنی phrasal verb (کتاب): «Sara looked after us very well.»",
            stepByStepSolution = "look after = مراقبت کردن؛ سارا خیلی خوب از ما مراقبت کرد.",
            commonTrapAlert = "—"
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "Vision 2 · Lesson 2 — Sina ……… five kilos since Norooz. (تألیفی)",
            options = listOf(
                "gained",
                "has gained",
                "is gaining",
                "gains"
            ),
            correctIndex = 1,
            explanation = "since + نقطهٔ شروع ⟸ حال کامل؛ با فاعل سوم‌شخص مفرد has ⟸ has gained."
        ),
        grade = Grade.G11,
        bookTitle = "Vision 2 (زبان انگلیسی ۲، یازدهم، چاپ ۱۴۰۴)",
        chapterNumber = 11,
        chapterTitle = "کتاب Vision 2 — پایهٔ یازدهم",
        sectionNumber = 2,
        keyPoints = listOf(
            "have/has + شکل سوم فعل؛ haven’t/hasn’t؛ Have/Has + S + V3؟",
            "since + نقطهٔ شروع، for + مدت، yet و ever",
            "زمان مشخص گذشته ⟸ گذشتهٔ ساده",
            "Prefix و Suffix (اسم‌ساز، صفت‌ساز، قیدساز)",
            "Gerund: فاعل، مفعول، بعد از enjoy/finish/quit…، go + ing، بعد از حرف اضافه",
            "Skimming برای ایدهٔ اصلی"
        ),
        examTraps = listOf(
            "I have seen it yesterday ✗ ⟸ I saw it yesterday ✓.",
            "enjoy to swim ✗ ⟸ enjoy swimming ✓.",
            "gerund (اسم) را با حال استمراری قاطی نکن.",
            "📘 مبنا: Vision 2 (زبان انگلیسی ۲، یازدهم، چاپ ۱۴۰۴) — متن رسمی کتاب درسی (chap.sch.ir)؛ تست‌ها و جمله‌های بدون «کتاب:» تألیفی‌اند و سؤال واقعی کنکور نیستند."
        ),
        glossary = listOf(
            GlossaryItem("couch potato", "آدم تنبلِ پای تلویزیون"),
            GlossaryItem("gain weight", "چاق شدن"),
            GlossaryItem("balanced", "متعادل"),
            GlossaryItem("prevent", "پیشگیری کردن"),
            GlossaryItem("addiction", "اعتیاد"),
            GlossaryItem("present perfect", "حال کامل"),
            GlossaryItem("gerund", "اسم مصدر (V-ing)"),
            GlossaryItem("skimming", "خواندن سریع برای ایدهٔ اصلی")
        )
    )

    private fun p07(): ZeroLesson = ZeroLesson(
        id = "en11-03-art-and-culture",
        subjectId = "english",
        orderIndex = 1103,
        levelBadge = "Vision 2 (یازدهم) — Lesson 3",
        title = "Lesson 3 Vision 2 (یازدهم): Art and Culture — هنر و فرهنگ",
        subtitle = "گفت‌وگوی فروشگاه صنایع‌دستی (رضا و گردشگر)، واژگان هنر و صنایع‌دستی، متن Art, Culture and Society و مهارت «پیدا کردن مرجع ضمیر»، متضادها، گرامر جملهٔ شرطی نوع اول (If + حال ساده، will + فعل) و شکل سوم فعل به‌عنوان صفت (bored, interested …)، راهبرد «شرط و نتیجهٔ آینده»، آهنگ خیزان-افتان در جملهٔ شرطی، و نگارش: مصدر با to (infinitive).",
        estimatedMinutes = 60,
        whyStudentsStruggle = "سه جای اصلی اشتباه: ۱. در شرطی نوع اول، بعد از if «حال ساده» می‌آید نه will (If it rains ✓، If it will rain ✗) و در جملهٔ اصلی will + فعل ساده؛ ۲. اگر جملهٔ if اول بیاید ویرگول می‌گیرد، اگر دوم بیاید نه؛ ۳. بعد از want، decide، promise، forget، remember، try، agree، learn، choose، expect، wait، attempt مصدر با to می‌آید (decided to learn) ولی بعد از حرف اضافه gerund (after leaving، without making). منفی مصدر: not to + فعل.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش + نقشهٔ درس و پیش‌نیاز",
            simpleExplanation = "🟢 اول این‌ها رو بلد باش (از منفی صفر):\n• حال ساده: یعنی زمانی که کار همیشگی یا عادت را می‌گوید (مثال: I go to school every day.)\n• جمله: یعنی چند کلمه با فاعل و فعل که یک فکر کامل را می‌رساند (مثال: The bird sings.)\n• شکل سوم فعل: یعنی سومین ستون جدول فعل (past participle)؛ در باقاعده‌ها با ed و در بی‌قاعده‌ها باید حفظ شود (مثال: go – went – gone، play – played – played)\n• صفت: یعنی کلمه‌ای که اسم را توصیف می‌کند (چه‌جور؟) (مثال: a tall man)\n• اسم: یعنی نام شخص، حیوان، جا، چیز یا مفهوم (مثال: book، Iran، love)\n• فعل: یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد (مثال: run، read، is)\n• مصدر: یعنی شکل to + فعل ساده (infinitive) (مثال: to learn، to go)\n• فاعل: یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله (مثال: Ali در Ali reads.)\n• مفعول: یعنی کسی یا چیزی که کار رویش انجام می‌شود (مثال: a book در I read a book.)\n• حرف اضافه: یعنی کلمهٔ کوچکی مثل in، on، at که رابطهٔ جا یا زمان را نشان می‌دهد (مثال: on the table، at 8 o'clock)\n• ضمیر: یعنی کلمه‌ای که جای اسم می‌نشیند تا تکرار نشود (مثال: he، she، they)\n• آهنگ: یعنی بالا و پایین رفتن صدا در جمله (intonation) (مثال: سؤال بله/نه ↗ ، جملهٔ خبری ↘)\n• متضاد: یعنی دو کلمه با معنی مخالف (antonym) (مثال: hot ≠ cold)\n📚 اگر هر کدام را بلد نیستی، اول این درس‌های «پایه از صفر» را بخوان:\n  ⬅ پایه از صفر انگلیسی ۲ (پیش از Vision 1 دهم): خواندن کلمه‌های ساده: صداهای کوتاه و بلند، ترکیب‌های sh, ch, th\n  ⬅ پایه از صفر انگلیسی ۳ (پیش از Vision 1 دهم): کلمه‌های دستور زبان از صفر: اسم، فعل، فاعل، مفعول، صفت، قید، جمله، زمان\n  ⬅ پایه از صفر انگلیسی ۴ (پیش از Vision 1 دهم): ضمیرها و فعل to be (am / is / are، was / were)\n  ⬅ پایه از صفر انگلیسی ۶ (پیش از Vision 1 دهم): زمان حال ساده (Simple Present): کارهای همیشگی، do/does، منفی و سؤالی\n  ⬅ پایه از صفر انگلیسی ۷ (پیش از Vision 1 دهم): زمان گذشتهٔ ساده (Simple Past): ed، فعل‌های بی‌قاعده، did\n  ⬅ پایه از صفر انگلیسی ۹ (پیش از Vision 1 دهم): واژگان پایه: عدد، رنگ، روز و ماه، خانواده، بدن، فعل‌های روزمره، جمله‌های کلاس\n\n🧩 پیش‌نیاز (اول این‌ها را بلد باش):\n• پایه از صفر انگلیسی ۶: حال ساده (برای جملهٔ if).\n• درس ۲ همین کتاب: gerund (برای مقایسه با infinitive).\n\n🗺️ بخش‌های این درس به ترتیب کتاب (صفحهٔ ۸۱ تا ۱۰۷):\n۱. Interesting Facts و Get Ready (فرش، سفال، کاشی، نقاشی، خوشنویسی)\n۲. Conversation: Reza و گردشگر در فروشگاه صنایع‌دستی\n۳. New Words and Expressions\n۴. Reading: Art, Culture and Society + Reading Strategy: Recognizing Reference Words\n۵. Vocabulary Development: Antonyms\n۶. Grammar: Conditional Sentences (Type I) + Past participles as adjectives\n۷. Speaking: conditions & future results + Pronunciation: intonation in conditionals\n۸. Writing: Infinitives\n\n📘 مبنا: متن رسمی کتاب درسی (chap.sch.ir). مثال‌های کتاب با علامت «کتاب:» آمده‌اند؛ تست‌ها و جمله‌های تمرینی دیگر «تألیفی» هستند و سؤال واقعی کنکور نیستند.\n\n💡 Interesting Facts (کتاب، ص ۸۱): Art increases brain’s activity. / Art makes people more creative and sociable. / There are at least 12 different meanings for the word ‘art’ in English. / Art helps students learn math and science better.",
            visualDiagramText = "",
            memoryTrick = ""
        ),
            ZeroStep(
            stepNumber = 2,
            title = "Conversation و واژگان جدید",
            simpleExplanation = "🗣️ Conversation (کتاب، ص ۸۵–۸۶): رضا در فروشگاه و کارگاه خانوادگی، به گردشگری که دنبال صنایع‌دستی ایرانی است کمک می‌کند:\nReza: Here you can find a range of Iranian hand-made products, from carpets to pottery and tilework, but we don’t sell metalwork.\nTourist: I’d like to buy a Persian carpet, but it seems too expensive. — Reza: The price depends on its size. Instead, you can take an Isfahan Termeh or a Qashqai Gabbeh.\nTourist: Wow! How touching this Gabbeh is! How much is it? — Reza: It is 85 dollars. If you buy more than 100 dollars, you’ll get a 20 percent discount. You can take this calligraphic tile for only 30 dollars.\nTourist: Well, I’ll take both. Please pack them for me.\nReza: … it is my father’s workshop and store. I work here after school …\nTourist: … I really appreciate the culture and art of Iran. — Reza: … If you are interested in knowing more about our products, you can check this booklet.\n⟸ گرامر داخل گفت‌وگو: If you buy …, you’ll get … (شرطی نوع اول) و interested in knowing (شکل سوم فعل در نقش صفت + gerund).\n   🔤 «شکل سوم فعل» یعنی سومین ستون جدول فعل (past participle)؛ در باقاعده‌ها با ed و در بی‌قاعده‌ها باید حفظ شود. مثال: go – went – gone، play – played – played.\n   🔤 «صفت» یعنی کلمه‌ای که اسم را توصیف می‌کند (چه‌جور؟). مثال: a tall man.\n📚 Get Ready (ص ۸۳): carpet = فرش | pottery = سفال | tilework = کاشی‌کاری | painting = نقاشی | calligraphy = خوشنویسی\n📚 واژگان Conversation: depend on = بستگی داشتن به | How touching! = چه تأثیرگذار! | discount = تخفیف | product = محصول | pack = بسته‌بندی کردن\n📚 New Words A (کتاب، ص ۸۷–۸۸):\n• decorative = تزئینی\n   کتاب: My aunt bought a decorative wall clock.\n• vast = پهناور\n   کتاب: Iran is a vast country in Southwest Asia.\n• craftsman / craftswoman = صنعتگر (مرد / زن)\n   کتاب: Iranian craftsmen and craftswomen are hard-working people.\n• weave = بافتن\n   کتاب: He is weaving a rug.\n• valuable = باارزش\n   کتاب: Gold and silver are valuable metals.\n• unique = بی‌نظیر، یکتا\n   کتاب: Each person’s fingerprint is unique.\n• diversity = تنوع\n   کتاب: The animal diversity of Lorestan is amazing.\n📚 New Words B (ص ۸۹):\n• custom = رسم، سنت\n   کتاب: My uncle is interested in old local customs.\n• identity = هویت\n   کتاب: The policeman is searching for the identity of that man.\n• reflect = نشان دادن، بازتاب دادن\n   کتاب: This poem reflects the poet’s love of nature.\n• humankind = بشریت\n   کتاب: The World Wars have been really bad for humankind.\n• appreciate = قدر دانستن\n   کتاب: Each society appreciates its art and culture.",
            visualDiagramText = "handicrafts: carpet, rug, pottery, tilework, calligraphy, Termeh, Gabbeh\nart → reflects → identity, history, culture",
            memoryTrick = "«appreciate = قدرِ چیزی را دانستن»؛ همین فعل در Vision 3 هم برمی‌گردد."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "Reading + Reference Words",
            simpleExplanation = "📖 خلاصهٔ متن (کتاب، ص ۹۰–۹۱):\n• Art is what people create with imagination and skill. As a part of culture, it shows the way of life and identity of a nation and reflects the history of a society. In fact, the history of humankind is the history of art.\n• By handicrafts, we mean making decorative items in a skillful way using our hands. Each country and culture has its own handicrafts.\n• Making and selling handicrafts are good ways to help a country’s economy and introduce its culture to other nations.\n• Iran has a five-thousand-year-old history of artistic works and handicrafts including pottery, painting, calligraphy, rugs and carpets … souvenirs …\n• Persian art is famous in the world for reflecting moral and social values of Iranian people and the natural beauty of this vast country … a young Iranian girl who weaves a beautiful silk carpet in a small village of Azarbaijan or Kordestan.\n• When tourists buy Persian rugs or carpets, they take a part of Iranian art and culture to their homelands.\n🔍 Reading Strategy — Recognizing Reference Words (کتاب، ص ۹۱): برای تکرار نکردن اسم‌ها از it, they, them, this, those, that استفاده می‌کنیم؛ برای پیدا کردن مرجع، جمله‌های نزدیک، به‌ویژه جمله‌های قبلی، را نگاه کن.\n   🔤 «اسم» یعنی نام شخص، حیوان، جا، چیز یا مفهوم. مثال: book، Iran، love.\nمثال: Art is what people create … As a part of culture, it shows … ⟸ it = art.\n✅ تمرین B (ص ۹۲): What does art reflect? ⟸ the history of a society (و way of life and identity) | How can we help the economy? ⟸ making and selling handicrafts | Why is Persian art famous? ⟸ for reflecting moral and social values … and the natural beauty of this vast country.",
            visualDiagramText = "Art = imagination + skill → culture → identity + history\nHandicrafts → economy + introducing culture\nIran: 5000-year history | Persian art: moral & social values + natural beauty",
            memoryTrick = "«مرجع ضمیر را همیشه عقب‌تر پیدا کن»."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "Vocabulary: Antonyms (متضادها)",
            simpleExplanation = "🔤 Antonyms (کتاب، ص ۹۳): «Antonyms are words that have opposite meanings»؛ گاهی کلمه‌های کاملاً متفاوت (true ≠ false، hot ≠ cold) و گاهی با پیشوند/پسوند (like ≠ dislike، careful ≠ careless).\nتمرین A: cold ≠ hot | fast ≠ slow | happy ≠ sad (یا unhappy)\nتمرین B کتاب — جواب‌ها: start ≠ finish | quickly ≠ slowly | rise ≠ fall | cheap ≠ expensive\nتمرین C (از متن): synonym برای reflect ⟸ show | antonym برای buy ⟸ sell | synonym برای well-known ⟸ famous | antonym برای ugly ⟸ beautiful",
            visualDiagramText = "true ≠ false | hot ≠ cold\nlike ≠ dislike | careful ≠ careless\nbuy ≠ sell | cheap ≠ expensive | rise ≠ fall",
            memoryTrick = "«dis- و -less دو کارخانهٔ متضادسازی‌اند»."
        ),
            ZeroStep(
            stepNumber = 5,
            title = "Grammar: Conditional Sentences (Type I)",
            simpleExplanation = "📐 جملهٔ شرطی نوع اول (کتاب، ص ۹۵–۹۷): برای شرطی که ممکن است اتفاق بیفتد و نتیجهٔ آینده‌اش.\nساختار: If + حال ساده, will + فعل ساده  ←→  will + فعل ساده + if + حال ساده\n   🔤 «فعل» یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد. مثال: run، read، is.\nکتاب:\n• If you study hard, you will pass the exams.\n• If my friends come, I will become happy.\n• If Reza goes to Rey, he will visit the bazaar.\n• I’ll phone you if I have time.\n• You’ll hurt yourself if you jump into the river.\n• Maryam will get a prize if she answers the question correctly.\n⚠️ وقتی if اول جمله است، بین دو بخش ویرگول؛ وقتی وسط جمله است، ویرگول لازم نیست.\n✍️ تمرین E کتاب (ص ۹۷) — جواب‌ها: When I grow up, I will become a teacher … If I teach well, my students will learn many things. If they study hard, they will become successful … If my students become successful, I will feel happy and satisfied.\n📐 Past participles در نقش صفت (کتاب، ص ۹۸) — همراه حرف اضافهٔ خودشان: bored with | amused by | confused | depressed about | excited | frightened | interested in | surprised at | tired of ⟸ کتاب: Amir is bored with his present job. / I’ve always been interested in football. / I’m tired of watching television.",
            visualDiagramText = "If + present simple , will + V\nwill + V + if + present simple\nIf-clause first → comma",
            memoryTrick = "«در خانهٔ if، will راه ندارد»."
        ),
            ZeroStep(
            stepNumber = 6,
            title = "Speaking + Pronunciation",
            simpleExplanation = "🗣️ Speaking Strategy: Talking about conditions and future results (کتاب، ص ۹۹): «We use ‘will’ with ‘if’ to talk about what will happen in the future if certain conditions are met at the present time.»\nWe want to buy a new store … We want to make and sell more pottery work … Yeah, if everything goes well, we will open the new store in June.\nالگوها: If everything goes well, I will … | If our plans work, we will … | If all goes well, they will …\n🎧 Pronunciation (کتاب، ص ۱۰۱): «Both rising and falling intonations are used in conditional sentences»: بخش اول (if-clause) ↗ و بخش دوم ↘:\n• If I get the money, ↗ I will buy a new mobile phone. ↘\n• If the kids answer the questions, ↗ the teacher will give them a prize. ↘\n• If it snows, ↗ people will drive carefully. ↘",
            visualDiagramText = "If … ↗ , … will … ↘",
            memoryTrick = "«شرط = بالا (هنوز تمام نشده)، نتیجه = پایین (تمام)»."
        ),
            ZeroStep(
            stepNumber = 7,
            title = "Writing: Infinitives (مصدر با to)",
            simpleExplanation = "✍️ مصدر (کتاب، ص ۱۰۲–۱۰۵): «An infinitive is the ‘to’ form of a verb»؛ مثل to study.\n   🔤 «مصدر» یعنی شکل to + فعل ساده (infinitive). مثال: to learn، to go.\n• فاعل ⟸ To smoke is very bad for everyone. (ولی gerund طبیعی‌تر است: Smoking is very bad for everyone.)\n   🔤 «فاعل» یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله. مثال: Ali در Ali reads..\n• مفعول ⟸ کتاب: I like to watch this movie. / She wanted to buy an Iranian handicraft. / Hamed wants to learn a language.\n   🔤 «مفعول» یعنی کسی یا چیزی که کار رویش انجام می‌شود. مثال: a book در I read a book..\n• بعد از این فعل‌ها (کتاب، ص ۱۰۳): choose, decide, want, promise, forget, wait, expect, remember, try, attempt, agree, learn\n• منفی: not + to + فعل ⟸ کتاب: I told the children not to make so much noise. / My dad tries not to forget the phone numbers.\n• بعد از برخی صفت‌ها ⟸ کتاب: She became happy to see her classmate after ten years. / Ali was really sad to leave us soon. (careful, amazed, certain, ashamed, glad, fortunate, shocked, lucky, sorry, surprised)\n✍️ تمرین A کتاب (ص ۱۰۳) — جواب‌ها: I went home after leaving the school. | I have decided to learn Spanish. | We can’t learn English without making mistakes. | Mahboobeh bought some flowers to give to her mother. | Remember to turn off the lights. | I ran fast to catch the bus.\n⟸ بعد از حرف اضافه (after، without) gerund؛ بعد از decide و remember مصدر؛ برای «هدف» (برای اینکه) هم مصدر.\n   🔤 «حرف اضافه» یعنی کلمهٔ کوچکی مثل in، on، at که رابطهٔ جا یا زمان را نشان می‌دهد. مثال: on the table، at 8 o'clock.",
            visualDiagramText = "to + V\nverb + to V: want, decide, promise, forget, remember, try, agree, learn …\nadjective + to V: happy to see\nnot to + V\npreposition + V-ing (after leaving)",
            memoryTrick = "«to = به سوی هدف: decide to، want to، promise to»."
        )
        ),
        goldenFormulas = emptyList(),
        workedExamples = listOf(
            WorkedExample(
            question = "کتاب (ص ۹۷): If I (teach / will teach) well, my students (learn / will learn) many things.",
            stepByStepSolution = "teach — will learn (if + حال ساده، نتیجه با will).",
            commonTrapAlert = "If I will teach غلط است."
        ),
            WorkedExample(
            question = "کتاب: You’ll hurt yourself if you ……… into the river. (jump)",
            stepByStepSolution = "jump — بخش if حال ساده است.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "ویرگول کجاست؟ (کتاب) If Reza goes to Rey he will visit the bazaar.",
            stepByStepSolution = "If Reza goes to Rey, he will visit the bazaar. — if اول جمله ⟸ ویرگول.",
            commonTrapAlert = "در I’ll phone you if I have time ویرگول لازم نیست."
        ),
            WorkedExample(
            question = "کتاب (ص ۱۰۳): I have decided ……… Spanish. (learn)",
            stepByStepSolution = "to learn — بعد از decide مصدر با to.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کتاب: We can’t learn English without ……… mistakes. (make)",
            stepByStepSolution = "making — بعد از حرف اضافه (without) gerund.",
            commonTrapAlert = "without to make غلط است."
        ),
            WorkedExample(
            question = "منفی مصدر (کتاب): I told the children ……… so much noise.",
            stepByStepSolution = "not to make",
            commonTrapAlert = "to not make در کتاب نیامده؛ شکل کتاب not to است."
        ),
            WorkedExample(
            question = "حرف اضافهٔ درست (کتاب، ص ۹۸): Amir is bored ……… his present job. / They were surprised ……… the news.",
            stepByStepSolution = "with — at",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "مرجع ضمیر (کتاب، Reading): «Art is what people create … As a part of culture, it shows the way of life …» ⟸ it = ?",
            stepByStepSolution = "art",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "متضاد (کتاب، ص ۹۴): cheap / famous / expensive / interesting",
            stepByStepSolution = "cheap ≠ expensive",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "در Conversation، شرط تخفیف چیست و چقدر است؟",
            stepByStepSolution = "If you buy more than 100 dollars, you’ll get a 20 percent discount.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "آهنگ جملهٔ شرطی (کتاب): «If it snows, people will drive carefully.»",
            stepByStepSolution = "If it snows ↗ , people will drive carefully ↘",
            commonTrapAlert = "—"
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "Vision 2 · Lesson 3 — If you ……… hard, you ……… the exam. (تألیفی)",
            options = listOf(
                "will study / pass",
                "studied / will pass",
                "study / will pass",
                "study / passed"
            ),
            correctIndex = 2,
            explanation = "شرطی نوع اول: if + حال ساده، و جملهٔ اصلی will + فعل ساده ⟸ study / will pass. (کتاب: If you study hard, you will pass the exams.)"
        ),
        grade = Grade.G11,
        bookTitle = "Vision 2 (زبان انگلیسی ۲، یازدهم، چاپ ۱۴۰۴)",
        chapterNumber = 11,
        chapterTitle = "کتاب Vision 2 — پایهٔ یازدهم",
        sectionNumber = 3,
        keyPoints = listOf(
            "If + حال ساده, will + فعل ساده (شرطی نوع اول)",
            "if اول جمله ⟸ ویرگول",
            "past participle + حرف اضافه: bored with، interested in، tired of، surprised at",
            "Infinitive: بعد از want/decide/promise…، بعد از صفت، not to",
            "Reference words: it/they/them … به جملهٔ قبل برمی‌گردند",
            "Antonyms: کلمهٔ متفاوت یا پیشوند/پسوند"
        ),
        examTraps = listOf(
            "If it will rain ✗ ⟸ If it rains ✓.",
            "decide to + V ولی enjoy + V-ing.",
            "بعد از حرف اضافه همیشه gerund (without making).",
            "📘 مبنا: Vision 2 (زبان انگلیسی ۲، یازدهم، چاپ ۱۴۰۴) — متن رسمی کتاب درسی (chap.sch.ir)؛ تست‌ها و جمله‌های بدون «کتاب:» تألیفی‌اند و سؤال واقعی کنکور نیستند."
        ),
        glossary = listOf(
            GlossaryItem("handicraft", "صنایع‌دستی"),
            GlossaryItem("weave", "بافتن"),
            GlossaryItem("appreciate", "قدر دانستن"),
            GlossaryItem("reflect", "نشان دادن"),
            GlossaryItem("identity", "هویت"),
            GlossaryItem("conditional", "جملهٔ شرطی"),
            GlossaryItem("infinitive", "مصدر با to"),
            GlossaryItem("antonym", "متضاد")
        )
    )

    private fun p08(): ZeroLesson = ZeroLesson(
        id = "en12-01-sense-of-appreciation",
        subjectId = "english",
        orderIndex = 1201,
        levelBadge = "Vision 3 (دوازدهم) — Lesson 1",
        title = "Lesson 1 Vision 3 (دوازدهم): Sense of Appreciation — حس قدردانی",
        subtitle = "گفت‌وگوی بیمارستان (دکتر محمد قریب)، واژگان خانواده و احترام، متن Respect your Parents و مهارت «سؤال‌سازی»، هم‌آیندها (collocations)، گرامر مجهول (حال ساده، گذشتهٔ ساده، حال کامل) و سؤال‌های ضمیمه (tag questions)، راهبرد «گرفتن تأیید و نشان دادن تردید»، و نگارش: جملهٔ مرکب با and، but، or، so.",
        estimatedMinutes = 60,
        whyStudentsStruggle = "سه جای اصلی اشتباه: ۱. مجهول = to be (در زمان جمله) + شکل سوم فعل: is/are made، was/were broken، has/have been fixed؛ کننده با by می‌آید؛ ۲. tag question: جملهٔ مثبت ⟸ دنبالهٔ منفی و برعکس، با همان فعل کمکی و ضمیر فاعل (Mina is happy, isn’t she? / George wasn’t hungry, was he? / His father won’t buy a new car, will he?)؛ ۳. در جملهٔ مرکب پیش از and/but/or/so ویرگول می‌آید و so «نتیجه» است، but «تضاد».",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش + نقشهٔ درس و پیش‌نیاز",
            simpleExplanation = "🟢 اول این‌ها رو بلد باش (از منفی صفر):\n• شکل سوم فعل: یعنی سومین ستون جدول فعل (past participle)؛ در باقاعده‌ها با ed و در بی‌قاعده‌ها باید حفظ شود (مثال: go – went – gone، play – played – played)\n• فعل to be: یعنی am / is / are (و گذشته‌اش was / were) به معنی «بودن/هستن» (مثال: I am a student.)\n• فعل کمکی: یعنی فعلی که کنار فعل اصلی می‌آید تا زمان، منفی، سؤال یا حالت بسازد (مثال: will، can، do، have)\n• جواب کوتاه: یعنی جواب بله/نه با فاعل و فعل کمکی (مثال: Yes, I do. / No, she isn't.)\n• جمله: یعنی چند کلمه با فاعل و فعل که یک فکر کامل را می‌رساند (مثال: The bird sings.)\n• مفعول: یعنی کسی یا چیزی که کار رویش انجام می‌شود (مثال: a book در I read a book.)\n• فعل: یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد (مثال: run، read، is)\n• حال ساده: یعنی زمانی که کار همیشگی یا عادت را می‌گوید (مثال: I go to school every day.)\n• گذشتهٔ ساده: یعنی زمانی که کار تمام‌شده در گذشته را می‌گوید (مثال: I played football yesterday.)\n• فاعل: یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله (مثال: Ali در Ali reads.)\n• ضمیر: یعنی کلمه‌ای که جای اسم می‌نشیند تا تکرار نشود (مثال: he، she، they)\n• آهنگ: یعنی بالا و پایین رفتن صدا در جمله (intonation) (مثال: سؤال بله/نه ↗ ، جملهٔ خبری ↘)\n• تکیه: یعنی محکم‌تر و بلندتر گفتن یک بخش یا یک کلمه (stress) (مثال: TWENty، thirTEEN)\n• اسم: یعنی نام شخص، حیوان، جا، چیز یا مفهوم (مثال: book، Iran، love)\n📚 اگر هر کدام را بلد نیستی، اول این درس‌های «پایه از صفر» را بخوان:\n  ⬅ پایه از صفر انگلیسی ۲ (پیش از Vision 1 دهم): خواندن کلمه‌های ساده: صداهای کوتاه و بلند، ترکیب‌های sh, ch, th\n  ⬅ پایه از صفر انگلیسی ۳ (پیش از Vision 1 دهم): کلمه‌های دستور زبان از صفر: اسم، فعل، فاعل، مفعول، صفت، قید، جمله، زمان\n  ⬅ پایه از صفر انگلیسی ۴ (پیش از Vision 1 دهم): ضمیرها و فعل to be (am / is / are، was / were)\n  ⬅ پایه از صفر انگلیسی ۶ (پیش از Vision 1 دهم): زمان حال ساده (Simple Present): کارهای همیشگی، do/does، منفی و سؤالی\n  ⬅ پایه از صفر انگلیسی ۷ (پیش از Vision 1 دهم): زمان گذشتهٔ ساده (Simple Past): ed، فعل‌های بی‌قاعده، did\n  ⬅ پایه از صفر انگلیسی ۸ (پیش از Vision 1 دهم): ساختن سؤال و جواب: کلمه‌های پرسشی (wh-) و جواب کوتاه\n\n🧩 پیش‌نیاز (اول این‌ها را بلد باش):\n• پایه از صفر انگلیسی ۷: شکل سوم فعل‌های بی‌قاعده.\n• پایه از صفر انگلیسی ۴: فعل to be در همهٔ زمان‌ها.\n• پایه از صفر انگلیسی ۸: جواب کوتاه و فعل کمکی.\n\n🗺️ بخش‌های این درس به ترتیب کتاب (صفحهٔ ۱۵ تا ۴۱):\n۱. Interesting Facts و Get Ready (احترام به والدین و سالمندان، افراد نیکوکار)\n۲. Conversation: Sara و پرستار (دکتر محمد قریب)\n۳. New Words and Expressions\n۴. Reading: Respect your Parents + Reading Strategy: Question generation\n۵. Vocabulary Development: Collocations\n۶. Grammar: Passive Voice + Tag questions\n۷. Speaking: Eliciting agreement & signaling uncertainty\n۸. Writing: Compound Sentences\n\n📘 مبنا: متن رسمی کتاب درسی (chap.sch.ir). مثال‌های کتاب با علامت «کتاب:» آمده‌اند؛ تست‌ها و جمله‌های تمرینی دیگر «تألیفی» هستند و سؤال واقعی کنکور نیستند.\n\n💡 Interesting Facts (کتاب، ص ۱۵): Helping others lowers blood pressure. / Kindness boosts energy and strength in elderly people. / Listening to the advice of older people improves our lives. / Teenagers who help others are more successful in life.",
            visualDiagramText = "",
            memoryTrick = ""
        ),
            ZeroStep(
            stepNumber = 2,
            title = "Conversation و واژگان جدید",
            simpleExplanation = "🗣️ Conversation (کتاب، ص ۱۹–۲۰): سارا یک هفته است با آنفلوانزای شدید در «مرکز طبی کودکان» بستری است؛ پرستار دمای بدنش را می‌گیرد و دربارهٔ عکس روی دیوار حرف می‌زنند:\nNurse: Have you ever heard of Dr. Mohammad Gharib? … Dr. Gharib was a famous physician.\nNurse: Dr. Gharib was born in Tehran in 1288. After receiving his diploma, he went abroad to study medicine. In 1316 he became a physician and then came back to his homeland. In 1347 this center was founded by Dr. Gharib and one of his close friends.\nNurse: Dr. Gharib was also a generous man. He spared no pains to cure sick children … Not surprisingly, he was regarded as a dedicated physician.\nNurse: He was known as a distinguished university professor, too. The first Persian textbook on children’s diseases was written by him …\nNurse: By the way, it might be interesting to know that your physician was one of Dr. Gharib’s students!\n⟸ گرامر داخل گفت‌وگو: was born، was founded by، was regarded، was known، was written by him (مجهول گذشته).\n📚 واژگان Conversation: take temperature = دما گرفتن | physician = پزشک | regard (as) = در نظر گرفتن، شمردن | dedicated = متعهد، فداکار | spare no pains = از هیچ تلاشی دریغ نکردن | distinguished = برجسته | not surprisingly = جای تعجب نیست که | found = بنیان گذاشتن (founded)\n📚 New Words A (کتاب، ص ۲۱–۲۲):\n• feed = غذا دادن\n   کتاب: My grandfather feeds the pigeons in the park every morning.\n• shout at = سر کسی داد زدن\n   کتاب: Dad really shouted at me when I didn’t do my homework.\n• hard of hearing = کم‌شنوا\n   کتاب: We have to speak louder, because my grandmother is hard of hearing.\n• sofa = کاناپه\n   کتاب: Hamid sits on the sofa and watches TV all the time.\n• be born = به دنیا آمدن\n   کتاب: Ferdowsi was born in a village near Toos.\n• hug = در آغوش گرفتن\n   کتاب: My uncle went to his son and hugged him.\n• lap = دامن، روی پا\n   کتاب: My little sister sits on my mother’s lap all the time.\n📚 New Words B (ص ۲۳):\n• burst into tears = زیر گریه زدن\n   کتاب: Aida burst into tears when she saw her score.\n• repeatedly = بارها\n   کتاب: I’ve told Mohsen repeatedly to talk politely to his teachers.\n• forgive = بخشیدن\n   کتاب: Mom forgave me for breaking the vase.\n• calmly = با آرامش\n   کتاب: He always speaks slowly and calmly.\n• diary = دفتر خاطرات\n   کتاب: I have kept a diary for twelve years.",
            visualDiagramText = "Dr. Gharib: born 1288 (Tehran) → abroad → physician 1316 → founded the center 1347\ngenerous + dedicated + distinguished professor",
            memoryTrick = "«found (بنیان گذاشتن) ≠ find–found (پیدا کردن)»."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "Reading: Respect your Parents + Question generation",
            simpleExplanation = "📖 خلاصهٔ متن (کتاب، ص ۲۴–۲۵):\n• On a spring morning, an old woman was sitting on the sofa … Her young son was reading a newspaper. Suddenly a pigeon sat on the window.\n• The mother asked her son quietly, “What is this?” … After a few minutes, she asked … for the second time … for the third time … This time the son shouted at his mother, “Why do you keep asking me the same question again and again? Are you hard of hearing?”\n• … she came back with an old diary … “I bought this diary when you were born” … The son … started reading it aloud: روزی که پسر کوچکش روی دامنش نشسته بود، کبوتری روی پنجره نشست و پسر ۱۵ بار پرسید آن چیست؛ مادر هر ۱۵ بار جواب داد و اصلاً عصبانی نشد.\n• Suddenly the son burst into tears, hugged his old mother and said repeatedly, “Mom, mom, forgive me …”\n• The old woman … said calmly, “We must care for those who once cared for us … Children must love them, respect them, and care for them”.\n🔍 Reading Strategy — Question generation (کتاب، ص ۲۵): متن را بخوان، نکته‌ها و ایده‌های اصلی را پیدا کن، برای هر نکته سؤال بساز و جوابش را بده. شروع‌کننده‌ها: Who ⟸ شخص | What ⟸ شیء، توصیف یا فرایند | Where ⟸ مکان | When ⟸ زمان | Why ⟸ دلیل | How ⟸ مقدار، فرایند یا توصیف.\nنمونه (تألیفی): Why did the son burst into tears? ⟸ Because he read in the diary that his mother had answered his question 15 times calmly.",
            visualDiagramText = "pigeon → 3 questions → son shouts → diary (15 times, not angry) → son bursts into tears → forgive me\nMain idea: We must care for those who once cared for us.",
            memoryTrick = "«۳ بار حوصله نداشت؛ مادر ۱۵ بار حوصله داشت»."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "Vocabulary: Collocations (هم‌آیندها)",
            simpleExplanation = "🔤 Collocation (کتاب، ص ۲۷): «two or more words that often go together»؛ ترکیب‌هایی که برای اهل زبان «درست» به نظر می‌رسند.\nکتاب: fast food ولی quick meal (quick food ✗) | strong wind ولی heavy rain (heavy wind ✗) | make a mistake ولی do exercise (do a mistake ✗)\nاز Reading: read a newspaper (study a newspaper ✗) | sit on the sofa (sit at the sofa ✗) | hard of hearing (difficult of hearing ✗)\n✍️ تمرین A کتاب (ص ۲۸) — از Conversation: feel well | take temperature | go abroad | spare no pains | not surprisingly | by the way | burst into tears",
            visualDiagramText = "fast food | quick meal\nstrong wind | heavy rain\nmake a mistake | do exercise\ntake temperature | go abroad | burst into tears",
            memoryTrick = "«collocation را مثل یک کلمه حفظ کن، نه دو کلمهٔ جدا»."
        ),
            ZeroStep(
            stepNumber = 5,
            title = "Grammar 1: Passive Voice (مجهول)",
            simpleExplanation = "📐 مجهول (کتاب، ص ۲۹–۳۰): وقتی «کار» مهم‌تر از «کننده» است یا کننده معلوم نیست.\nساختار: مفعول جملهٔ معلوم + to be (هم‌زمان با جملهٔ معلوم) + شکل سوم فعل (+ by کننده)\n   🔤 «مفعول» یعنی کسی یا چیزی که کار رویش انجام می‌شود. مثال: a book در I read a book..\n   🔤 «فعل» یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد. مثال: run، read، is.\nکتاب:\n• حال ساده: She makes pancakes every morning. ⟸ Pancakes are made every morning. / Scientists find solutions to problems. ⟸ Solutions to problems are found by scientists.\n   🔤 «حال ساده» یعنی زمانی که کار همیشگی یا عادت را می‌گوید. مثال: I go to school every day..\n• گذشتهٔ ساده: Ali broke the window yesterday. ⟸ The window was broken yesterday. / Alexander Fleming discovered penicillin. ⟸ Penicillin was discovered by Alexander Fleming.\n   🔤 «گذشتهٔ ساده» یعنی زمانی که کار تمام‌شده در گذشته را می‌گوید. مثال: I played football yesterday..\n• حال کامل: They have fixed the cars. ⟸ The cars have been fixed. / Doctors have made a new medicine to cure cancer. ⟸ A new medicine has been made by doctors to cure cancer.\n📖 متن کتاب (ص ۲۹، حافظ): He was born … He is called Hafez because he learned the Holy Quran by heart … The collection of his poems is called Divan. It has been translated into countless languages …\n✍️ تمرین E کتاب (ص ۳۰) — جواب‌ها: Many products are developed each year. Light bulb, camera, airplane, and telephone were invented by scientists … Laptops … were made by lots of work. But not all products are developed by hard work. Some inventions were created by accident … Penicillin … was discovered quite accidentally when Alexander Fleming was working on bacteria. Microwave oven also was invented … some tools … are not made by scientists at all. Some like dishwashers and computer games were made by ordinary people …",
            visualDiagramText = "Active: S + V + O\nPassive: O + be + V3 (+ by S)\nam/is/are + V3 | was/were + V3 | has/have been + V3",
            memoryTrick = "«مجهول = مفعول می‌آید جلو، be عوض می‌شود، فعل می‌شود ستون سوم»."
        ),
            ZeroStep(
            stepNumber = 6,
            title = "Grammar 2: Tag questions + Speaking",
            simpleExplanation = "📐 سؤال ضمیمه (Tag questions) (کتاب، ص ۳۱): جملهٔ مثبت ⟸ tag منفی؛ جملهٔ منفی ⟸ tag مثبت؛ با همان فعل کمکی و ضمیر فاعل. کتاب:\n   🔤 «فاعل» یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله. مثال: Ali در Ali reads..\n   🔤 «ضمیر» یعنی کلمه‌ای که جای اسم می‌نشیند تا تکرار نشود. مثال: he، she، they.\n• Mina is happy, isn’t she?\n• He’s writing an email, isn’t he?\n• George wasn’t hungry, was he?\n• The girls were weaving a carpet, weren’t they?\n• They are going to Hamedan, aren’t they?\n• His father won’t buy a new car, will he?\n• The boys have broken the window, haven’t they?\n• Your sister has passed the exam, hasn’t she?\n🗣️ Speaking Strategy: Eliciting Agreement and Signaling Uncertainty (کتاب، ص ۳۲): tag برای دو کار است: ۱. گرفتن تأیید (confirming facts) ۲. نشان دادن تردید. کتاب: I’ve heard he’s sick, isn’t he? / It isn’t something serious, is it? / He’s really generous, isn’t he? / This cannot be true, can it?\n🎧 Pronunciation: در متن رسمی این درس Vision 3 بخش جداگانهٔ Pronunciation دیده نشد (Vision 3 به‌جای آن روی Speaking Strategy و Writing تمرکز دارد)؛ آهنگ و تکیه را از Vision 1 و 2 مرور کن.\n   🔤 «آهنگ» یعنی بالا و پایین رفتن صدا در جمله (intonation). مثال: سؤال بله/نه ↗ ، جملهٔ خبری ↘.\n   🔤 «تکیه» یعنی محکم‌تر و بلندتر گفتن یک بخش یا یک کلمه (stress). مثال: TWENty، thirTEEN.",
            visualDiagramText = "+ sentence , − tag ?  (Mina is happy, isn’t she?)\n− sentence , + tag ?  (George wasn’t hungry, was he?)\nsame auxiliary + subject pronoun",
            memoryTrick = "«tag آینهٔ وارونهٔ جمله است»."
        ),
            ZeroStep(
            stepNumber = 7,
            title = "Writing: Compound Sentences (جملهٔ مرکب)",
            simpleExplanation = "✍️ جملهٔ مرکب (کتاب، ص ۳۴–۳۹): جمله‌ای با بیش از یک فاعل و یک فعل که با کلمهٔ ربط and، but، or یا so به هم وصل شده است.\n• and = کارها یا احساس‌های مشابه ⟸ کتاب: I get up early in the morning, and I make an omelet myself.\n• but = تضاد یا تفاوت ⟸ کتاب: The book was boring, but Tom had to read it.\n• or = دو انتخاب ⟸ کتاب: You should do your homework, or you should wash the dishes.\n• so = نتیجهٔ جملهٔ اول ⟸ کتاب: Saeed studied hard for the exam, so he passed it.\nNote کتاب (ص ۳۷): ۱. پیش از and، or، but و so ویرگول بگذار. ۲. اسم تکراری را با ضمیر عوض کن (the book ⟸ it).\n   🔤 «اسم» یعنی نام شخص، حیوان، جا، چیز یا مفهوم. مثال: book، Iran، love.\n✍️ تمرین A کتاب — جواب‌ها: We went to the park yesterday, and we had a wonderful time. | Behnam’s family went to the zoo last week, but they did not enjoy it. | Susan has a pink dress, but she never wears it. | Kate saw Sofia, but she didn’t speak to her. | My English class is really enjoyable, but I have a lot of homework.\nتمرین B — جواب‌ها: My mother doesn’t like fast food, so she doesn’t eat any. | I go out tonight, or I take a rest. | We can eat our lunch at the restaurant, or we can have it at home. | That dictionary is expensive, so I can’t buy it. | This dress is not comfortable, so she rarely wears it.",
            visualDiagramText = "S + V , and / but / or / so + S + V\nand = مشابه | but = تضاد | or = انتخاب | so = نتیجه",
            memoryTrick = "«FANBOYS نه؛ فقط چهار تا: and، but، or، so»."
        )
        ),
        goldenFormulas = emptyList(),
        workedExamples = listOf(
            WorkedExample(
            question = "مجهول کن (کتاب): Ali broke the window yesterday.",
            stepByStepSolution = "The window was broken yesterday.",
            commonTrapAlert = "The window broke … معلوم است، نه مجهول."
        ),
            WorkedExample(
            question = "مجهول کن (کتاب): They have fixed the cars.",
            stepByStepSolution = "The cars have been fixed.",
            commonTrapAlert = "have fixed را have been fixed کن، نه has."
        ),
            WorkedExample(
            question = "کتاب (ص ۳۰): Light bulb, camera, airplane, and telephone (were invented / invented) by scientists.",
            stepByStepSolution = "were invented — کننده با by آمده و فاعل جمله خودِ اختراع‌هاست ⟸ مجهول گذشته.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کتاب (ص ۳۰): Penicillin … (was discovered / were discovered) quite accidentally when Alexander Fleming (was working / was worked) on bacteria.",
            stepByStepSolution = "was discovered — was working",
            commonTrapAlert = "penicillin مفرد است ⟸ was."
        ),
            WorkedExample(
            question = "tag بگذار (کتاب): His father won’t buy a new car, ………?",
            stepByStepSolution = "will he?",
            commonTrapAlert = "won’t he غلط است؛ جملهٔ منفی ⟸ tag مثبت."
        ),
            WorkedExample(
            question = "tag بگذار (کتاب): The boys have broken the window, ………?",
            stepByStepSolution = "haven’t they?",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "tag بگذار (کتاب): George wasn’t hungry, ………?",
            stepByStepSolution = "was he?",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "ربط مناسب (کتاب، ص ۳۸): Joseph is very busy today. He cannot watch TV.",
            stepByStepSolution = "Joseph is very busy today, so he cannot watch TV.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "ربط مناسب (کتاب، ص ۳۸): My brother has a lot of books. He never reads them.",
            stepByStepSolution = "My brother has a lot of books, but he never reads them.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "هم‌آیند درست (کتاب، ص ۲۷): (make / do) a mistake؛ (strong / heavy) rain",
            stepByStepSolution = "make a mistake — heavy rain",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "در Conversation، مرکز طبی کودکان چه سالی و توسط چه کسی بنیان گذاشته شد؟",
            stepByStepSolution = "In 1347 this center was founded by Dr. Gharib and one of his close friends.",
            commonTrapAlert = "۱۲۸۸ سال تولد اوست، ۱۳۱۶ سالِ پزشک شدن."
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "Vision 3 · Lesson 1 — The first Persian textbook on children’s diseases ……… by Dr. Gharib. (تست تألیفی از جملهٔ کتاب)",
            options = listOf(
                "wrote",
                "has written",
                "is writing",
                "was written"
            ),
            correctIndex = 3,
            explanation = "کتاب خودش کار را نکرده، نوشته شده است و by کننده را آورده ⟸ مجهول گذشته: was written. (کتاب: The first Persian textbook on children’s diseases was written by him.)"
        ),
        grade = Grade.G12,
        bookTitle = "Vision 3 (زبان انگلیسی ۳، دوازدهم، چاپ ۱۴۰۵)",
        chapterNumber = 12,
        chapterTitle = "کتاب Vision 3 — پایهٔ دوازدهم",
        sectionNumber = 1,
        keyPoints = listOf(
            "مجهول: be + شکل سوم فعل؛ is/are، was/were، has/have been",
            "کننده با by",
            "Tag: مثبت ⟸ منفی و منفی ⟸ مثبت، با همان فعل کمکی و ضمیر",
            "Tag برای تأیید گرفتن یا تردید",
            "جملهٔ مرکب: , and / , but / , or / , so",
            "Collocation و Question generation"
        ),
        examTraps = listOf(
            "The window broken yesterday ✗ ⟸ The window was broken yesterday ✓ (be فراموش نشود).",
            "tag با اسم نمی‌آید: Mina is happy, isn’t Mina ✗ ⟸ isn’t she ✓.",
            "so نتیجه است، but تضاد؛ جابه‌جا نکن.",
            "📘 مبنا: Vision 3 (زبان انگلیسی ۳، دوازدهم، چاپ ۱۴۰۵) — متن رسمی کتاب درسی (chap.sch.ir)؛ تست‌ها و جمله‌های بدون «کتاب:» تألیفی‌اند و سؤال واقعی کنکور نیستند."
        ),
        glossary = listOf(
            GlossaryItem("physician", "پزشک"),
            GlossaryItem("dedicated", "فداکار، متعهد"),
            GlossaryItem("spare no pains", "از هیچ تلاشی دریغ نکردن"),
            GlossaryItem("burst into tears", "زیر گریه زدن"),
            GlossaryItem("forgive", "بخشیدن"),
            GlossaryItem("passive voice", "مجهول"),
            GlossaryItem("tag question", "سؤال ضمیمه"),
            GlossaryItem("collocation", "هم‌آیند")
        )
    )

    private fun p09(): ZeroLesson = ZeroLesson(
        id = "en12-02-look-it-up",
        subjectId = "english",
        orderIndex = 1202,
        levelBadge = "Vision 3 (دوازدهم) — Lesson 2",
        title = "Lesson 2 Vision 3 (دوازدهم): Look it Up! — در فرهنگ لغت پیدا کن!",
        subtitle = "گفت‌وگوی انتخاب فرهنگ لغت (Majid و Mr. Iranmehr)، انواع فرهنگ لغت، واژگان، متن How to Use a Dictionary و مهارت Highlighting، خانوادهٔ واژه (word attack)، گرامر جملهٔ وابستهٔ موصولی (who / whom / which / that) و شرطی نوع دوم (If + گذشته، would/could + فعل)، راهبرد «موقعیت‌های خیالی»، و نگارش: پاراگراف و جملهٔ موضوع (topic sentence).",
        estimatedMinutes = 60,
        whyStudentsStruggle = "سه جای اصلی اشتباه: ۱. who برای انسان، which برای حیوان و شیء، that برای هر دو؛ whom وقتی ضمیر نقش مفعول دارد (The woman whom you met …)؛ ضمیر تکراری بعد از موصول حذف می‌شود (The man who he plays ✗)؛ ۲. شرطی نوع دوم برای موقعیت خیالی/غیرواقعی حال است: If + گذشتهٔ ساده, would/could + فعل ساده؛ با be برای همهٔ فاعل‌ها were (If I were you)؛ ۳. جملهٔ موضوع دو بخش دارد: topic + controlling idea.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش + نقشهٔ درس و پیش‌نیاز",
            simpleExplanation = "🟢 اول این‌ها رو بلد باش (از منفی صفر):\n• گذشتهٔ ساده: یعنی زمانی که کار تمام‌شده در گذشته را می‌گوید (مثال: I played football yesterday.)\n• جمله: یعنی چند کلمه با فاعل و فعل که یک فکر کامل را می‌رساند (مثال: The bird sings.)\n• پیشوند: یعنی چند حرف که اول کلمه می‌آید و معنی را عوض می‌کند (prefix) (مثال: un + happy = unhappy)\n• پسوند: یعنی چند حرف که آخر کلمه می‌آید و نوع کلمه را عوض می‌کند (suffix) (مثال: care + ful = careful)\n• اسم: یعنی نام شخص، حیوان، جا، چیز یا مفهوم (مثال: book، Iran، love)\n• ضمیر: یعنی کلمه‌ای که جای اسم می‌نشیند تا تکرار نشود (مثال: he، she، they)\n• فعل: یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد (مثال: run، read، is)\n• فاعل: یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله (مثال: Ali در Ali reads.)\n• آهنگ: یعنی بالا و پایین رفتن صدا در جمله (intonation) (مثال: سؤال بله/نه ↗ ، جملهٔ خبری ↘)\n• تکیه: یعنی محکم‌تر و بلندتر گفتن یک بخش یا یک کلمه (stress) (مثال: TWENty، thirTEEN)\n📚 اگر هر کدام را بلد نیستی، اول این درس‌های «پایه از صفر» را بخوان:\n  ⬅ پایه از صفر انگلیسی ۲ (پیش از Vision 1 دهم): خواندن کلمه‌های ساده: صداهای کوتاه و بلند، ترکیب‌های sh, ch, th\n  ⬅ پایه از صفر انگلیسی ۳ (پیش از Vision 1 دهم): کلمه‌های دستور زبان از صفر: اسم، فعل، فاعل، مفعول، صفت، قید، جمله، زمان\n  ⬅ پایه از صفر انگلیسی ۴ (پیش از Vision 1 دهم): ضمیرها و فعل to be (am / is / are، was / were)\n  ⬅ پایه از صفر انگلیسی ۷ (پیش از Vision 1 دهم): زمان گذشتهٔ ساده (Simple Past): ed، فعل‌های بی‌قاعده، did\n  ⬅ پایه از صفر انگلیسی ۹ (پیش از Vision 1 دهم): واژگان پایه: عدد، رنگ، روز و ماه، خانواده، بدن، فعل‌های روزمره، جمله‌های کلاس\n\n🧩 پیش‌نیاز (اول این‌ها را بلد باش):\n• پایه از صفر انگلیسی ۷: گذشتهٔ ساده (برای جملهٔ if نوع دوم).\n• پایه از صفر انگلیسی ۴: ضمیرها (برای فهم who/which).\n• Vision 2 درس ۳: شرطی نوع اول.\n\n🗺️ بخش‌های این درس به ترتیب کتاب (صفحهٔ ۴۳ تا ۶۹):\n۱. Interesting Facts و Get Ready (فرهنگ یک‌زبانه و دوزبانه)\n۲. Conversation: Majid و Mr. Iranmehr\n۳. New Words and Expressions\n۴. Reading: How to Use a Dictionary + Reading Strategy: Highlighting\n۵. Vocabulary Development: Word Part Families\n۶. Grammar: Relative Clauses\n۷. Grammar: Conditional Type II + Speaking: imaginary situations\n۸. Writing: Paragraph & Topic Sentence\n\n📘 مبنا: متن رسمی کتاب درسی (chap.sch.ir). مثال‌های کتاب با علامت «کتاب:» آمده‌اند؛ تست‌ها و جمله‌های تمرینی دیگر «تألیفی» هستند و سؤال واقعی کنکور نیستند.\n\n💡 Interesting Facts (کتاب، ص ۴۳): The first Persian dictionary was compiled around 1000 years ago. / The largest dictionary in the world took 134 years to complete (from 1864 to 1998). / Around 4,000 new words are added to the English dictionary every year.",
            visualDiagramText = "",
            memoryTrick = ""
        ),
            ZeroStep(
            stepNumber = 2,
            title = "Conversation و واژگان جدید",
            simpleExplanation = "🗣️ Get Ready (کتاب، ص ۴۵–۴۶): A monolingual dictionary = فرهنگ یک‌زبانه (English–English) | A bilingual dictionary = فرهنگ دوزبانه (مثل English–Persian / Persian–English).\n🗣️ Conversation (کتاب، ص ۴۷–۴۸): مجید در زنگ تفریح از معلم زبانش، آقای ایران‌مهر، دربارهٔ فرهنگ لغت مناسب می‌پرسد:\nMr. Iranmehr: Have you ever used a dictionary? — Majid: Actually, I haven’t. But I’ve heard that using a good dictionary can really help me learn English better.\nMr. Iranmehr: First, I recommend a learner’s dictionary … It is designed for foreign students.\nMr. Iranmehr: … dictionaries have different types, levels, and sizes … I suppose a monolingual dictionary is more suitable for you, because you can find word information in English.\nMr. Iranmehr: … there are usually three levels: elementary, intermediate and advanced. For you as a high school student, an elementary one is OK.\nMajid: Do I need a small size one? — Mr. Iranmehr: Yes, a pocket dictionary. You can carry it wherever you go … you can use a free online dictionary, too. And also there are some free dictionaries for PCs and apps for smart phones.\nMajid: … I’d like to use a pocket dictionary!\n📚 واژگان Conversation: recommend = توصیه کردن | suppose = فرض کردن، گمان کردن | elementary = مقدماتی | intermediate = متوسط | advanced = پیشرفته | app = برنامهٔ گوشی | PC = رایانهٔ شخصی | smart phone = گوشی هوشمند\n📚 New Words A (کتاب، ص ۴۹–۵۰):\n• avoid = پرهیز کردن، دوری کردن\n   کتاب: Try to avoid foods that contain a lot of fat.\n• contain = شامل بودن، داشتن\n• entry = مدخل (فرهنگ لغت)\n   کتاب: I circled the dictionary entry for the word ‘purpose’.\n• symbol = نماد\n   کتاب: C is the symbol for carbon.\n• stand for = مخففِ … بودن\n   کتاب: I.R. stands for Islamic Republic.\n• figure out = فهمیدن، سر درآوردن\n   کتاب: Mehran couldn’t figure out what the teacher was talking about.\n📚 New Words B (ص ۵۱):\n• combination = ترکیب\n   کتاب: From the letters X and Y, we can get two combinations: XY and YX.\n• introduction = مقدمه\n   کتاب: This book has only a two-page introduction.\n• effectively = به‌طور مؤثر\n   کتاب: If you know how to study more effectively, you’ll be able to learn more.\n• arrange = مرتب کردن\n   کتاب: We’ll need to arrange the chairs around the table.\n• jump into = بی‌مقدمه شروع کردن\n   کتاب: I did not read the introduction and jumped into the next part.",
            visualDiagramText = "dictionary: type (learner’s, monolingual/bilingual) | level (elementary, intermediate, advanced) | size (pocket)\nonline / PC / app",
            memoryTrick = "«mono = یک، bi = دو ⟸ monolingual / bilingual»."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "Reading: How to Use a Dictionary + Highlighting",
            simpleExplanation = "📖 خلاصهٔ متن (کتاب، ص ۵۲–۵۳): A good dictionary gives … spellings, pronunciations and definitions … examples … هفت نکته:\n۱. Choose the Right Dictionary — learner’s, general, picture … first identify your needs.\n۲. Read the Introduction — how entries are arranged, what information is offered, what abbreviations and pronunciation symbols are used.\n۳. Learn the Abbreviations — نمی‌دانی مخففِ چیست؟ گیج می‌شوی.\n۴. Learn the Guide to Pronunciation — If you immediately jump into using the dictionary without understanding the pronunciation guide, it can be difficult to figure it out.\n۵. Read the Guide Words — the two words at the top of each page that show the first and last entries on the page.\n۶. Read the Definitions — exact meaning, pronunciation, part of speech, synonyms, antonyms, and probably its origin.\n۷. Look for Collocations — learn ‘words in combination’ to expand your vocabulary.\n🔍 Reading Strategy — Highlighting (کتاب، ص ۵۳): ایده‌های اصلی را هایلایت کن؛ نکته‌های کلیدی، نه جزئیات کم‌اهمیت؛ عبارت‌ها و بخش‌هایی از جمله، نه کل جمله؛ متن زیادی را هایلایت نکن.\n📖 متن گرامر (ص ۵۷): Loghat-e Fors by Asadi Tusi — اولین فرهنگ فارسی که هنوز چاپ می‌شود؛ مدخل‌ها بر اساس حرف آخر کلمه مرتب شده‌اند.",
            visualDiagramText = "1 right dictionary → 2 introduction → 3 abbreviations → 4 pronunciation guide → 5 guide words → 6 definitions → 7 collocations",
            memoryTrick = "«guide words = دو کلمهٔ بالای صفحه: اولین و آخرین مدخل»."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "Vocabulary: Word Part Families",
            simpleExplanation = "🔤 Word Part Families (کتاب، ص ۵۵): برای حدس معنی کلمهٔ ناآشنا، رابطه‌اش را با کلمه‌های هم‌خانواده پیدا کن (word attack). کتاب: effectively ⟸ effect.\nبا شناختن پیشوند و پسوند (Vision 2 درس ۲) کلمه‌های پیچیده را می‌شکنی:\n   🔤 «پیشوند» یعنی چند حرف که اول کلمه می‌آید و معنی را عوض می‌کند (prefix). مثال: un + happy = unhappy.\n   🔤 «پسوند» یعنی چند حرف که آخر کلمه می‌آید و نوع کلمه را عوض می‌کند (suffix). مثال: care + ful = careful.\n• increasingly ⟸ increase | communicative ⟸ communicate | accidentally ⟸ accident | endangering ⟸ danger / endanger | unsuccessfully ⟸ success\n• کتاب (ص ۵۶): disconnection ⟸ disconnect / connection / connect\n• unexpectedly ⟸ un + expect + ed + ly | international ⟸ inter + nation + al | unchangeable ⟸ un + change + able | incomprehensible ⟸ in + comprehend + ible",
            visualDiagramText = "un + success + ful + ly = unsuccessfully\ndis + connect + ion = disconnection",
            memoryTrick = "«کلمه را مثل لگو جدا کن: پیشوند + ریشه + پسوند»."
        ),
            ZeroStep(
            stepNumber = 5,
            title = "Grammar 1: Relative Clauses",
            simpleExplanation = "📐 جملهٔ وابستهٔ موصولی (کتاب، ص ۵۷–۵۹): دو جمله را با who / whom / which / that یکی می‌کنیم؛ جملهٔ موصولی اسم قبلش را توضیح می‌دهد.\n   🔤 «اسم» یعنی نام شخص، حیوان، جا، چیز یا مفهوم. مثال: book، Iran، love.\nکتاب:\n• The man plays golf. He lives at No. 10. ⟸ The man who plays golf lives at No. 10.\n• The woman is coming to dinner. You met her yesterday. ⟸ The woman who(m) you met yesterday is coming to dinner.\n• The cat lives near us. It was drinking milk. ⟸ The cat which lives near us was drinking milk.\n• I found the keys. I lost the keys yesterday. ⟸ I found the keys which I lost yesterday.\n• that به‌جای همه: The man that plays golf … / The cat that lives near us … / I found the keys that I lost yesterday.\n⚠️ ضمیر تکراری (he، her، it، the keys) در جملهٔ موصولی حذف می‌شود.\n   🔤 «ضمیر» یعنی کلمه‌ای که جای اسم می‌نشیند تا تکرار نشود. مثال: he، she، they.\n✍️ تمرین D کتاب (ص ۵۹) — جواب‌ها: Mr. Sanders is a doctor who lives in a city. He works in a village which is near the city … The train which he catches is not very crowded. There are some teachers and workers who also work in the village … He reads books or newspapers which he borrows from the stand … He is the type of guy who likes to spend his time wisely.",
            visualDiagramText = "person → who (subject) / whom (object)\nthing / animal → which\nboth → that\nremove the repeated pronoun",
            memoryTrick = "«who = آدم، which = چیز، that = جوکر»."
        ),
            ZeroStep(
            stepNumber = 6,
            title = "Grammar 2: Conditional Type II + Speaking",
            simpleExplanation = "📐 شرطی نوع دوم (کتاب، ص ۶۰): برای موقعیت خیالی یا غیرواقعی در حال/آینده.\nساختار: If + گذشتهٔ ساده, would / could + فعل ساده\n   🔤 «فعل» یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد. مثال: run، read، is.\nکتاب:\n• If the old man had his glasses, he could read the paper. (عینک ندارد)\n• They would be healthier if they lived in a village. (در روستا زندگی نمی‌کنند)\n• If it got warmer, they would travel to the north.\n• John could fix the car if he were home.\n• If my mother were here, I would ask her for help.\n• I would buy a house if I were you.\n⚠️ با فعل be برای همهٔ فاعل‌ها were: If I were you / If he were home.\n   🔤 «فاعل» یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله. مثال: Ali در Ali reads..\n🗣️ Speaking Strategy: Talking about Imaginary Situations (کتاب، ص ۶۱):\nWhat would you do if it weren’t raining? — Hmm… if it were sunny, I would go to the park.\nWe could play ‘Smart Kid’ if Sina were home.\nالگوها: What would you do if you were me? / What would you do if you had wings? / What would you do if you were a university student?\n🆚 نوع اول (Vision 2): If it rains, I will stay home. (ممکن) | نوع دوم: If it rained, I would stay home. (خیالی/بعید)\n🎧 Pronunciation: در متن رسمی این درس Vision 3 بخش جداگانهٔ Pronunciation دیده نشد (Vision 3 به‌جای آن روی Speaking Strategy و Writing تمرکز دارد)؛ آهنگ و تکیه را از Vision 1 و 2 مرور کن.\n   🔤 «آهنگ» یعنی بالا و پایین رفتن صدا در جمله (intonation). مثال: سؤال بله/نه ↗ ، جملهٔ خبری ↘.\n   🔤 «تکیه» یعنی محکم‌تر و بلندتر گفتن یک بخش یا یک کلمه (stress). مثال: TWENty، thirTEEN.",
            visualDiagramText = "If + past simple , would / could + V\nbe → were (all subjects)\nType I: real/possible | Type II: imaginary",
            memoryTrick = "«یک قدم به عقب در زمان = یک قدم دور از واقعیت»."
        ),
            ZeroStep(
            stepNumber = 7,
            title = "Writing: Paragraph & Topic Sentence",
            simpleExplanation = "✍️ پاراگراف (کتاب، ص ۶۳–۶۷): «A paragraph is a group of sentences about one idea». پاراگراف می‌تواند ۱. اطلاعات بدهد ۲. نظری بگوید ۳. چیزی را توضیح دهد ۴. داستان کوتاهی بگوید. برای ایدهٔ تازه، پاراگراف تازه.\n📐 شکل پاراگراف: جمله‌ها پشت سر هم می‌آیند (نه هر جمله در یک خط)؛ هر جمله با حرف بزرگ شروع و با نقطه، علامت سؤال یا علامت تعجب تمام می‌شود.\n🎯 جملهٔ موضوع (Topic sentence): مهم‌ترین جملهٔ پاراگراف؛ می‌گوید خواننده دربارهٔ چه خواهد خواند. دو بخش دارد:\n۱. topic (موضوع) ۲. controlling idea (آنچه نویسنده روی آن تمرکز می‌کند)\nکتاب: My sister and I (topic) respect our parents all the time (controlling idea). | A cheetah (topic) is a wild animal from the cat family (controlling idea).\nHint کتاب: جملهٔ موضوع معمولاً جملهٔ اول و گاهی آخر است، ولی ممکن است هر جای پاراگراف باشد.\n✍️ تمرین B کتاب (از Vision 2): Language (topic) is a system of communication (controlling idea). | Art (topic) is what people create with imagination and skill (controlling idea). | Bad habits and addiction (topic) can be harmful to health (controlling idea).",
            visualDiagramText = "Paragraph = one idea\nTopic sentence = topic + controlling idea\nusually first (sometimes last)",
            memoryTrick = "«topic = دربارهٔ چه؟ controlling idea = چه چیزِ آن؟»"
        )
        ),
        goldenFormulas = emptyList(),
        workedExamples = listOf(
            WorkedExample(
            question = "یکی کن (کتاب): The man plays golf. He lives at No. 10.",
            stepByStepSolution = "The man who (that) plays golf lives at No. 10.",
            commonTrapAlert = "The man who he plays golf ✗ (ضمیر تکراری)."
        ),
            WorkedExample(
            question = "یکی کن (کتاب): I found the keys. I lost the keys yesterday.",
            stepByStepSolution = "I found the keys which (that) I lost yesterday.",
            commonTrapAlert = "who برای شیء غلط است."
        ),
            WorkedExample(
            question = "کتاب (ص ۵۹): The train ……… he catches is not very crowded.",
            stepByStepSolution = "which (یا that)",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کتاب (ص ۵۹): He is the type of guy ……… likes to spend his time wisely.",
            stepByStepSolution = "who (یا that)",
            commonTrapAlert = "which برای انسان غلط است."
        ),
            WorkedExample(
            question = "کامل کن (کتاب، ص ۶۰): If my mother ……… here, I would ask her for help. (be)",
            stepByStepSolution = "were — شرطی نوع دوم، با be برای همه were.",
            commonTrapAlert = "If my mother was here در کتاب نیامده؛ شکل کتاب were است."
        ),
            WorkedExample(
            question = "کامل کن (کتاب): They ……… healthier if they lived in a village. (be)",
            stepByStepSolution = "would be",
            commonTrapAlert = "will be برای نوع دوم غلط است."
        ),
            WorkedExample(
            question = "معنی (کتاب): «If the old man had his glasses, he could read the paper.» در واقعیت چه خبر است؟",
            stepByStepSolution = "پیرمرد عینکش را ندارد و نمی‌تواند روزنامه بخواند (موقعیت غیرواقعی حال).",
            commonTrapAlert = "had اینجا معنی گذشته نمی‌دهد."
        ),
            WorkedExample(
            question = "Guide words در فرهنگ لغت چیست؟ (کتاب، Reading)",
            stepByStepSolution = "the two words at the top of each page that show the first and last entries on the page.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "Topic و controlling idea را جدا کن (کتاب): «A cheetah is a wild animal from the cat family.»",
            stepByStepSolution = "topic: A cheetah — controlling idea: is a wild animal from the cat family",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "Word attack (کتاب، ص ۵۶): disconnection را بشکن.",
            stepByStepSolution = "dis + connect + ion ⟸ disconnect / connection / connect",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "فرهنگ پیشنهادی آقای ایران‌مهر برای مجید چه ویژگی‌هایی دارد؟",
            stepByStepSolution = "a learner’s, monolingual, elementary, pocket dictionary",
            commonTrapAlert = "bilingual را پیشنهاد نکرد."
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "Vision 3 · Lesson 2 — I would buy a house if I ……… you. (تست تألیفی از جملهٔ کتاب)",
            options = listOf(
                "were",
                "am",
                "will be",
                "have been"
            ),
            correctIndex = 0,
            explanation = "شرطی نوع دوم: If + گذشته، و با be برای همهٔ فاعل‌ها were ⟸ if I were you. جملهٔ کتاب، ص ۶۰."
        ),
        grade = Grade.G12,
        bookTitle = "Vision 3 (زبان انگلیسی ۳، دوازدهم، چاپ ۱۴۰۵)",
        chapterNumber = 12,
        chapterTitle = "کتاب Vision 3 — پایهٔ دوازدهم",
        sectionNumber = 2,
        keyPoints = listOf(
            "who انسان، which حیوان/شیء، that هر دو؛ whom مفعولی",
            "ضمیر تکراری در جملهٔ موصولی حذف",
            "If + گذشته, would/could + فعل ساده (خیالی)",
            "were برای همهٔ فاعل‌ها در نوع دوم",
            "Topic sentence = topic + controlling idea",
            "۷ نکتهٔ استفاده از فرهنگ لغت؛ Highlighting؛ word attack"
        ),
        examTraps = listOf(
            "If I would have … ✗ در نوع دوم؛ would فقط در جملهٔ اصلی.",
            "The book who … ✗ ⟸ The book which/that … ✓.",
            "monolingual (یک‌زبانه) ≠ bilingual (دوزبانه).",
            "📘 مبنا: Vision 3 (زبان انگلیسی ۳، دوازدهم، چاپ ۱۴۰۵) — متن رسمی کتاب درسی (chap.sch.ir)؛ تست‌ها و جمله‌های بدون «کتاب:» تألیفی‌اند و سؤال واقعی کنکور نیستند."
        ),
        glossary = listOf(
            GlossaryItem("monolingual", "یک‌زبانه"),
            GlossaryItem("bilingual", "دوزبانه"),
            GlossaryItem("entry", "مدخل"),
            GlossaryItem("stand for", "مخففِ … بودن"),
            GlossaryItem("figure out", "فهمیدن"),
            GlossaryItem("relative clause", "جملهٔ موصولی"),
            GlossaryItem("conditional type II", "شرطی نوع دوم"),
            GlossaryItem("topic sentence", "جملهٔ موضوع")
        )
    )

    private fun p10(): ZeroLesson = ZeroLesson(
        id = "en12-03-renewable-energy",
        subjectId = "english",
        orderIndex = 1203,
        levelBadge = "Vision 3 (دوازدهم) — Lesson 3",
        title = "Lesson 3 Vision 3 (دوازدهم): Renewable Energy — انرژی تجدیدپذیر",
        subtitle = "گفت‌وگوی منجیل (توربین بادی و بادگیر یزد)، واژگان انرژی، متن Earth for our Children و مهارت یادداشت‌برداری، ضرب‌المثل‌ها، گرامر مجهول با فعل‌های وجهی (modal + be + شکل سوم فعل) و ماضی بعید (had + شکل سوم فعل)، راهبرد «کاری پیش از کار دیگر در گذشته»، و نگارش: جمله‌های پشتیبان و جملهٔ پایانی پاراگراف.",
        estimatedMinutes = 60,
        whyStudentsStruggle = "سه جای اصلی اشتباه: ۱. مجهول با modal = modal + be + شکل سوم فعل (can be used، must be paid)؛ be همیشه ساده است (should is done ✗)؛ ۲. ماضی بعید = had + شکل سوم فعل برای کاری که «قبل از» کار دیگری در گذشته تمام شده؛ کار دوم گذشتهٔ ساده است (Joe had studied Chinese before he moved to China)؛ ۳. جملهٔ پشتیبان باید فقط دربارهٔ ایدهٔ جملهٔ موضوع باشد و جملهٔ پایانی همان ایده را تکرار می‌کند.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش + نقشهٔ درس و پیش‌نیاز",
            simpleExplanation = "🟢 اول این‌ها رو بلد باش (از منفی صفر):\n• شکل سوم فعل: یعنی سومین ستون جدول فعل (past participle)؛ در باقاعده‌ها با ed و در بی‌قاعده‌ها باید حفظ شود (مثال: go – went – gone، play – played – played)\n• گذشتهٔ ساده: یعنی زمانی که کار تمام‌شده در گذشته را می‌گوید (مثال: I played football yesterday.)\n• فعل: یعنی کلمه‌ای که کار یا حالت را نشان می‌دهد (مثال: run، read، is)\n• جمله: یعنی چند کلمه با فاعل و فعل که یک فکر کامل را می‌رساند (مثال: The bird sings.)\n• فاعل: یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله (مثال: Ali در Ali reads.)\n• آهنگ: یعنی بالا و پایین رفتن صدا در جمله (intonation) (مثال: سؤال بله/نه ↗ ، جملهٔ خبری ↘)\n• تکیه: یعنی محکم‌تر و بلندتر گفتن یک بخش یا یک کلمه (stress) (مثال: TWENty، thirTEEN)\n📚 اگر هر کدام را بلد نیستی، اول این درس‌های «پایه از صفر» را بخوان:\n  ⬅ پایه از صفر انگلیسی ۲ (پیش از Vision 1 دهم): خواندن کلمه‌های ساده: صداهای کوتاه و بلند، ترکیب‌های sh, ch, th\n  ⬅ پایه از صفر انگلیسی ۳ (پیش از Vision 1 دهم): کلمه‌های دستور زبان از صفر: اسم، فعل، فاعل، مفعول، صفت، قید، جمله، زمان\n  ⬅ پایه از صفر انگلیسی ۷ (پیش از Vision 1 دهم): زمان گذشتهٔ ساده (Simple Past): ed، فعل‌های بی‌قاعده، did\n\n🧩 پیش‌نیاز (اول این‌ها را بلد باش):\n• پایه از صفر انگلیسی ۷: گذشتهٔ ساده و شکل سوم فعل.\n• Vision 1 درس ۴: فعل‌های وجهی.\n• Vision 3 درس ۱: مجهول.\n\n🗺️ بخش‌های این درس به ترتیب کتاب (صفحهٔ ۷۱ تا ۹۹):\n۱. Interesting Facts و Get Ready (منابع انرژی، صرفه‌جویی)\n۲. Conversation: Emad و پدرش در منجیل\n۳. New Words and Expressions\n۴. Reading: Earth for our Children + Reading Strategy: Note taking\n۵. Vocabulary Development: Proverbs\n۶. Grammar: Passive with Modals\n۷. Grammar: Past Perfect + Speaking\n۸. Writing: Supporting & Concluding Sentences\n\n📘 مبنا: متن رسمی کتاب درسی (chap.sch.ir). مثال‌های کتاب با علامت «کتاب:» آمده‌اند؛ تست‌ها و جمله‌های تمرینی دیگر «تألیفی» هستند و سؤال واقعی کنکور نیستند.\n\n💡 Interesting Facts (کتاب، ص ۷۱): The first wind machine was used in ancient Persia around 300 BC. / One wind turbine can produce enough electricity to power 300 homes. / Renewable energy sources create three times more jobs than fossil fuels. / Albert Einstein won the Nobel Prize in 1921 for his experiments with solar power.",
            visualDiagramText = "",
            memoryTrick = ""
        ),
            ZeroStep(
            stepNumber = 2,
            title = "Conversation و واژگان جدید",
            simpleExplanation = "🗣️ Get Ready (کتاب، ص ۷۳–۷۴): منابع انرژی: wind، water، sunshine، plants | Hydropower ⟸ falling or running water | Solar energy ⟸ the sun | Wind turbines convert the kinetic energy in the wind into mechanical power.\n🗣️ Conversation (کتاب، ص ۷۵–۷۶): عماد و پدرش در راه گیلان، در منجیل توربین‌های بادی بزرگ را می‌بینند:\nEmad: Daddy, look at those big fans! — Father: They are actually wind turbines … wind turbines are used to produce electricity from wind power.\nEmad: I know electricity can be produced from water and sunlight. How might it be generated from wind?\nFather: Well, a wind turbine works the opposite of a fan. Instead of using electricity to make wind, a turbine uses wind to make electricity. It is a type of clean energy.\nEmad: These wind turbines remind me of what I read about using wind power in Yazd’s buildings. — Father: You mean wind towers?\nEmad: Yes, they are natural air cooling systems and can be used instead of electrical air conditioners. This is another source of clean energy, isn’t it? — Father: Yes, it is.\n⟸ گرامر داخل گفت‌وگو: are used، can be produced، might it be generated، can be used (مجهول، با و بدون modal) و tag: isn’t it?\n📚 واژگان Conversation: generate = تولید کردن | opposite = برعکس | blow = وزیدن | remind = یادآوری کردن | air conditioner = کولر، تهویهٔ مطبوع\n📚 New Words A (کتاب، ص ۷۷–۷۸):\n• fossil fuel = سوخت فسیلی\n   کتاب: Oil, coal and natural gas are three common fossil fuels.\n• source = منبع\n   کتاب: The main sources of renewable energy are wind, water and sun.\n• rich in = غنی از\n   کتاب: Iran is rich in oil resources.\n• pollute = آلوده کردن\n   کتاب: The factory has polluted the river.\n• consume = مصرف کردن\n   کتاب: The new light bulbs consume less electricity.\n• balcony = بالکن\n   کتاب: My uncle often sits in the balcony …\n📚 New Words B (ص ۷۹):\n• variety = تنوع\n   کتاب: They do a variety of fitness activities.\n• tide = جزر و مد\n   کتاب: Here you can see two high and two low tides each day.\n• replace = جایگزین کردن؛ سر جایش گذاشتن\n   کتاب: The factory replaced most of its workers with robots.\n• use up = تمام کردن (مصرف)\n   کتاب: Don’t use up all the milk - we need some for breakfast.\n• forever = برای همیشه\n   کتاب: No one can live forever.\n• demand = تقاضا\n   کتاب: Demand for organic food is increasing.\n• convert = تبدیل کردن\n   کتاب: The sofa converts into a bed.\n• absorb = جذب کردن\n   کتاب: Plants absorb carbon dioxide.",
            visualDiagramText = "fan: electricity → wind\nturbine: wind → electricity (opposite)\nwind towers (Yazd) = natural air cooling ≈ clean energy",
            memoryTrick = "«turbine = پنکهٔ برعکس»."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "Reading: Earth for our Children + Note taking",
            simpleExplanation = "📖 خلاصهٔ متن (کتاب، ص ۸۰–۸۱):\n• Energy is the ability to do work. It can take a variety of forms: mechanical, electrical, chemical, and nuclear.\n• The main resources of the earth are fossil fuels such as natural gas, oil, and coal. We get most of our energy from these fossil fuels, but this is harmful to the environment. Fossil fuels are nonrenewable and cannot be replaced easily. Once we use them up, they’re gone forever. They are not clean as they pollute water or air.\n• … clean energy resources … do not pollute the earth. Clean energy is renewable. It is made from resources that can be replaced, like wind, water, sunshine, tides, and plants. When renewable energy resources are used, the demand for fossil fuels is reduced.\n• The most common type of clean energy is the solar power … People have used the sun as a heat source for thousands of years …\n• … buildings or houses with big shiny panels on the roof. These are solar collectors that collect heat by absorbing sunlight and producing solar power … solar energy can be used in generating electricity … for watches, highway signs, houses and even space stations.\n• … fewer fossil fuels are consumed each year and they are saved for the future generations.\n🔍 Reading Strategy — Note taking (کتاب، ص ۸۱): همهٔ ایده‌ها و مثال‌های مهم را بیاور؛ فقط کلمه‌های مهم، نه جملهٔ کامل؛ از مخفف و نماد استفاده کن؛ در حاشیه یا برگهٔ جدا بنویس.\nنمونه یادداشت (تألیفی): energy = ability to do work → forms: mech./elec./chem./nuclear | fossil fuels (gas, oil, coal): nonrenewable ✗ clean | clean energy: renewable (wind, water, sun, tides, plants) → demand for fossil fuels ↓ | solar = most common.",
            visualDiagramText = "Fossil fuels: nonrenewable, polluting, gone forever\nClean energy: renewable, wind/water/sun/tides/plants\nSolar = most common → solar collectors",
            memoryTrick = "«fossil = فسیل، یک بار مصرف؛ renewable = دوباره پر می‌شود»."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "Vocabulary: Proverbs (ضرب‌المثل‌ها)",
            simpleExplanation = "🔤 Proverb (کتاب، ص ۸۳): «a short well-known sentence that gives practical advice about life». کتاب:\n• God helps those who help themselves = از تو حرکت، از خدا برکت\n• The early bird catches the worm = سحرخیز باش تا کامروا باشی\n✍️ تمرین A کتاب (ص ۸۴) — جفت‌های معنی:\n• Birds of a feather flock together ⟸ مردم با هم‌شبیه‌های خودشان معاشرت می‌کنند (معادل رایج: کبوتر با کبوتر، باز با باز)\n• Actions speak louder than words ⟸ گفتن آسان است، انجام دادن مهم است (معادل رایج: به عمل کار برآید، به سخندانی نیست)\n• Practice makes perfect ⟸ تمرین زیاد مهارت می‌آورد (معادل رایج: کار نیکو کردن از پر کردن است)\n• Too many cooks spoil the broth ⟸ رهبر زیاد کار را خراب می‌کند (معادل رایج: آشپز که دو تا شد، آش یا شور می‌شود یا بی‌نمک)\n• Easy come, easy go ⟸ پولی که آسان بیاید آسان می‌رود (معادل رایج: باد آورده را باد می‌برد)\n• Two heads are better than one ⟸ همکاری فکر بهتر می‌سازد\n• Don’t count your chickens before they hatch ⟸ پیش از نتیجه حساب باز نکن (معادل رایج: جوجه را آخر پاییز می‌شمارند)\n• Out of sight, out of mind ⟸ از دل برود هر آن که از دیده برفت\nℹ️ معادل‌های فارسی جز دو مورد اول (که در خود کتاب آمده) پیشنهاد ما هستند (تألیفی).",
            visualDiagramText = "God helps those who help themselves = از تو حرکت، از خدا برکت\nThe early bird catches the worm = سحرخیز باش تا کامروا باشی",
            memoryTrick = "«ضرب‌المثل را با معادل فارسی‌اش جفت کن تا یادت بماند»."
        ),
            ZeroStep(
            stepNumber = 5,
            title = "Grammar 1: Passive with Modals",
            simpleExplanation = "📐 مجهول با فعل وجهی (کتاب، ص ۸۶–۸۷): modal + be + شکل سوم فعل (+ by کننده)\nکتاب:\n• The principal should call the parents. ⟸ The parents should be called (by the principal).\n• The cook may make a fish salad for dinner. ⟸ A fish salad may be made for dinner (by the cook).\n• People must obey the traffic rules. ⟸ The traffic rules must be obeyed (by everyone).\n📖 متن کتاب (ص ۸۶، زباله به انرژی): … garbage can be changed directly into a liquid fuel, it can be used in cars … garbage should be collected and taken to a landfill … People may be paid for voluntary garbage delivery … people should be informed of this danger and warned about the possible harms.\n✍️ تمرین E کتاب (ص ۸۷) — جواب‌ها: Something should be done about global warming … | The bill must be paid before leaving the restaurant. | Some dangerous gases may be produced when garbage is burned. | Wind can be changed into electricity.\nمثال کتاب برای Speaking: Water can be converted into ice in cold weather.",
            visualDiagramText = "Active: S + modal + V + O\nPassive: O + modal + be + V3 (+ by S)\ncan / may / must / should / might + be + V3",
            memoryTrick = "«بعد از modal همیشه be ساده؛ بعد از be همیشه ستون سوم»."
        ),
            ZeroStep(
            stepNumber = 6,
            title = "Grammar 2: Past Perfect + Speaking",
            simpleExplanation = "📐 ماضی بعید (Past perfect) (کتاب، ص ۸۸): had + شکل سوم فعل؛ برای کاری که «پیش از» کار دیگری در گذشته انجام شده بود. کتاب:\n• Joe had studied Chinese before he moved to China.\n• She had never seen a bear before she went to the zoo.\n• I knew I had seen that man somewhere before.\n• Everything in the garden was brown because it hadn’t rained.\n• They gave me some money back because I had paid too much.\n• When I arrived at the party, my grandparents had already gone home.\n• When I sent the book to her, she had already bought it.\n⟸ کار اول (قدیمی‌تر): had + V3 | کار دوم: گذشتهٔ ساده | had برای همهٔ فاعل‌ها یکی است.\n   🔤 «فاعل» یعنی کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله. مثال: Ali در Ali reads..\n🗣️ Speaking Strategy: Talking about an Activity before another Activity in the Past (کتاب، ص ۸۹):\nBefore we played volleyball, we had taken some photographs. / After we had eaten lunch, we flew our kites. / … because we had made the kites ourselves!\nالگوها: Before I …, I had … | After I had …, I …\n📖 Listening کتاب (ص ۹۹): He had come to our office two or three times before … he was worried because he had lost his documents … he remembered that he had left his suitcase in his car!\n🎧 Pronunciation: در متن رسمی این درس Vision 3 بخش جداگانهٔ Pronunciation دیده نشد (Vision 3 به‌جای آن روی Speaking Strategy و Writing تمرکز دارد)؛ آهنگ و تکیه را از Vision 1 و 2 مرور کن.\n   🔤 «آهنگ» یعنی بالا و پایین رفتن صدا در جمله (intonation). مثال: سؤال بله/نه ↗ ، جملهٔ خبری ↘.\n   🔤 «تکیه» یعنی محکم‌تر و بلندتر گفتن یک بخش یا یک کلمه (stress). مثال: TWENty، thirTEEN.",
            visualDiagramText = "earlier action: had + V3\nlater action: V2\nbefore / after / when … already / never",
            memoryTrick = "«had = گذشتهٔ گذشته؛ دو کار، اولی می‌شود had»."
        ),
            ZeroStep(
            stepNumber = 7,
            title = "Writing: Supporting & Concluding Sentences",
            simpleExplanation = "✍️ جمله‌های پشتیبان (Supporting sentences) (کتاب، ص ۹۱): بعد از جملهٔ موضوع می‌آیند و می‌توانند: ایدهٔ جملهٔ موضوع را توضیح دهند | دلیل بیاورند | مثال بزنند | داستان کوتاهی بگویند.\nتمرین A کتاب (حذف جملهٔ نامربوط): در پاراگراف «Ants are strange insects» ⟸ جمله‌های Yesterday, I saw an ant و I can run quickly too به ایدهٔ اصلی ربطی ندارند. در پاراگراف «The new century has brought big changes in communication» ⟸ Students should not use cell phones in schools و But some people do not have such phones نامربوط‌اند.\n✍️ جملهٔ پایانی (Concluding sentence) (کتاب، ص ۹۲): معمولاً آخرین جملهٔ پاراگراف است و ایدهٔ جملهٔ موضوع را تکرار می‌کند؛ همهٔ پاراگراف‌ها جملهٔ پایانی ندارند.\nتمرین B کتاب: پاراگراف Horses با «They are very useful farm animals» و پاراگراف Energy با «It is thus at the heart of everybody’s life» جملهٔ پایانی دارند؛ پاراگراف Elephant جملهٔ پایانی ندارد.\nتمرین D کتاب (ص ۹۴): Trees are very valuable ⟸ T (موضوع) | They also cause rain / They take carbon dioxide … / They supply us with many necessary things ⟸ S (پشتیبان) | In short, the trees are the best friends of man ⟸ C (پایانی).\nتمرین C (ترتیب پاراگراف منظومهٔ شمسی) — پیشنهاد ما (تألیفی، کلید کتاب در دسترس نیست): ۲ (The Solar System consists of …) ← ۴ (The Sun is the largest member …) ← ۱ (In order of distance … the planets are …) ← ۳ (… these planets revolve around it).",
            visualDiagramText = "Paragraph = Topic sentence (T) + Supporting sentences (S) + Concluding sentence (C)\nS: explain | reasons | examples | short story\nC: repeats the topic idea",
            memoryTrick = "«همبرگر پاراگراف: نان بالا T، گوشت S، نان پایین C»."
        )
        ),
        goldenFormulas = emptyList(),
        workedExamples = listOf(
            WorkedExample(
            question = "مجهول کن (کتاب): People must obey the traffic rules.",
            stepByStepSolution = "The traffic rules must be obeyed (by everyone).",
            commonTrapAlert = "must are obeyed ✗؛ بعد از modal فقط be."
        ),
            WorkedExample(
            question = "کتاب (ص ۸۷): The bill (must / pay) before leaving the restaurant.",
            stepByStepSolution = "The bill must be paid before leaving the restaurant.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کتاب: Some dangerous gases (may / produce) when garbage is burned.",
            stepByStepSolution = "may be produced",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کتاب: Wind (can / change) into electricity.",
            stepByStepSolution = "can be changed",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کامل کن (کتاب، ص ۸۸): When I arrived at the party, my grandparents ……… already ……… home. (go)",
            stepByStepSolution = "had already gone — رفتن پدربزرگ و مادربزرگ پیش از رسیدن من بود.",
            commonTrapAlert = "went already از نظر معنی ترتیب را نشان نمی‌دهد."
        ),
            WorkedExample(
            question = "کامل کن (کتاب): Everything in the garden was brown because it ……… (not / rain).",
            stepByStepSolution = "hadn’t rained",
            commonTrapAlert = "didn’t rain ترتیب «پیش‌تر» را نمی‌رساند؛ شکل کتاب hadn’t rained است."
        ),
            WorkedExample(
            question = "کدام کار اول بوده؟ (کتاب) «Joe had studied Chinese before he moved to China.»",
            stepByStepSolution = "اول چینی خواند (had studied)، بعد به چین رفت (moved).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "تمرین D کتاب: «In short, the trees are the best friends of man.» چه نوع جمله‌ای است؟",
            stepByStepSolution = "Concluding sentence (C) — ایدهٔ جملهٔ موضوع را تکرار می‌کند.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "در Reading، سوخت‌های فسیلی چرا «پاک» نیستند و چرا «تجدیدناپذیر»ند؟",
            stepByStepSolution = "They pollute water or air؛ they cannot be replaced easily and once we use them up, they’re gone forever.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "توربین بادی چطور کار می‌کند؟ (کتاب، Conversation)",
            stepByStepSolution = "It works the opposite of a fan: instead of using electricity to make wind, a turbine uses wind to make electricity.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "ضرب‌المثل کتاب: «The early bird catches the worm» معادل فارسی؟",
            stepByStepSolution = "سحرخیز باش تا کامروا باشی (کتاب، ص ۸۳).",
            commonTrapAlert = "—"
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "Vision 3 · Lesson 3 — Wind ……… into electricity. (تست تألیفی از جملهٔ کتاب، ص ۸۷)",
            options = listOf(
                "can change",
                "can be changed",
                "can is changed",
                "can been changed"
            ),
            correctIndex = 1,
            explanation = "مجهول با modal: modal + be + شکل سوم فعل ⟸ can be changed."
        ),
        grade = Grade.G12,
        bookTitle = "Vision 3 (زبان انگلیسی ۳، دوازدهم، چاپ ۱۴۰۵)",
        chapterNumber = 12,
        chapterTitle = "کتاب Vision 3 — پایهٔ دوازدهم",
        sectionNumber = 3,
        keyPoints = listOf(
            "modal + be + V3 (مجهول با فعل وجهی)",
            "had + V3 برای کار قدیمی‌تر؛ کار بعدی گذشتهٔ ساده",
            "Before I …, I had … / After I had …, I …",
            "پاراگراف: T + S + C",
            "Note taking؛ سوخت فسیلی/انرژی تجدیدپذیر",
            "ضرب‌المثل‌ها و معادل فارسی"
        ),
        examTraps = listOf(
            "should is done ✗ ⟸ should be done ✓.",
            "در ماضی بعید had برای همهٔ فاعل‌هاست (has had ✗ در این معنی).",
            "جملهٔ پشتیبانِ نامربوط (مثل I can run quickly too) پاراگراف را خراب می‌کند.",
            "📘 مبنا: Vision 3 (زبان انگلیسی ۳، دوازدهم، چاپ ۱۴۰۵) — متن رسمی کتاب درسی (chap.sch.ir)؛ تست‌ها و جمله‌های بدون «کتاب:» تألیفی‌اند و سؤال واقعی کنکور نیستند."
        ),
        glossary = listOf(
            GlossaryItem("renewable", "تجدیدپذیر"),
            GlossaryItem("fossil fuel", "سوخت فسیلی"),
            GlossaryItem("generate", "تولید کردن"),
            GlossaryItem("pollute", "آلوده کردن"),
            GlossaryItem("convert", "تبدیل کردن"),
            GlossaryItem("absorb", "جذب کردن"),
            GlossaryItem("past perfect", "ماضی بعید"),
            GlossaryItem("concluding sentence", "جملهٔ پایانی")
        )
    )

}
