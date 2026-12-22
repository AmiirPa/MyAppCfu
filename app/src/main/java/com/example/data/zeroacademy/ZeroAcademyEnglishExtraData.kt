package com.example.data.zeroacademy

internal object ZeroAcademyEnglishExtraData {
    val modules: List<ZeroAcademyModule> = listOf(
        ZeroAcademyModule(
            id = "za_eng_07_alphabet_numbers_basics",
            track = ZeroTrack.ENGLISH,
            order = 7,
            badge = "گام ۷ · منفی صفرِ واقعی",
            title = "الفبا، جمع بستن اسم‌ها، ضمایر اشاره (this/that)، ساعت و عدد",
            oneLinePromise = "اگر حتی از اولین آجر زبان انگلیسی شروع می‌کنی، این درس دقیقاً برای نقطهٔ منفی صفر است!",
            minusZeroStart = "از این ساده‌تر نمی‌شود: this یعنی «این» (نزدیک، ۱ دانه)، that یعنی «آن» (دور، ۱ دانه)، و یک «s» آخرِ بیشتر اسم‌ها معنی «ـها» می‌دهد (book = کتاب ⟶ books = کتاب‌ها)!",
            everydayAnalogy = "یک سیب روی میزِ خودت هست (this apple). یک پرنده روی درختِ دور هست (that bird). اگر دو تا سیب کنار خودت هست (these apples). اگر چند تا پرنده آن دور هستند (those birds)!",
            goldenRule = "چهار آجر اول انگلیسی:\n۱) مفرد نزدیک: this | مفرد دور: that | جمع نزدیک: these | جمع دور: those.\n۲) جمع بستن اسم: معمولاً +s (cats)؛ بعد از s/sh/ch/x/o: +es (boxes)؛ بی‌قاعده‌ها: man→men, child→children.\n۳) مالکیت با 's: Ali's book (کتابِ علی).\n۴) ساعت: What time is it? It is 7:30.",
            cheatSheet = listOf(
                "this / these" to "نزدیک (this = یکی، these = چندتا!)",
                "that / those" to "دور (that = یکی، those = چندتا!)",
                "child → children" to "man→men | woman→women | tooth→teeth | foot→feet",
                "Ali's car" to "ماشینِ علی (اسم مالک + 's + چیز!)",
                "how many / how much" to "many = قابل‌شمارش (کتب) | much = غیرقابل‌شمارش (آب/پول)"
            ),
            estimatedMinutes = 8,
            conceptSteps = listOf(
                ZeroConceptStep(1, "۴ کلمهٔ اشاره (نزدیک/دور × یکی/چندتا)", "• This is a pen (این یک خودکار است).\n• These are pens (این‌ها خودکار هستند).\n• That is a car (آن یک ماشین است).\n• Those are cars (آن‌ها ماشین هستند).", "نزدیک: this (۱) / these (۲+)  |  دور: that (۱) / those (۲+)"),
                ZeroConceptStep(2, "جمع بستنِ اسم‌ها و قابل‌شمارش/غیرقابل‌شمارش", "اسم‌های قابل‌شمارش (book, apple) جمع می‌شوند (+s / +es). اما چیزهای مایع، آردی و کلی مثل water, milk, rice, money, information غیرقابل‌شمارش‌اند و «هرگز s جمع» و «a/an» نمی‌گیرند!", "a lot of water (نه waters!) | two boxes | three children"),
                ZeroConceptStep(3, "مالکیت با «'s» در برابر «of»", "برای انسان و جاندار از 's استفاده کن و برعکس فارسی بخوان: Mina's bag = کیفِ مینا! برای اشیای بی‌جان معمولاً از of استفاده کن: the door of the room.", "Sara's brother = برادرِ سارا (اول صاحب، آخر چیز!)"),
                ZeroConceptStep(4, "اعداد، روزهای هفته و پرسیدن ساعت", "ساعت دقیق: It's five o'clock. نیم ساعت: half past five (۵:۳۰). ربع: a quarter past / to. روزهای هفته همیشه با حرف بزرگ (Monday, Friday) و با حرف اضافه «on» می‌آیند!", "It is 8:15 = It is a quarter past eight.")
            ),
            examples = listOf(
                ZeroWorkedExample("za_e7_ex1", "خیلی ساده", "جای خالی را با this / these / that / those پُر کن: «____ are my books right here on my desk.»", listOf("«are» و «books» نشان می‌دهند اسم جمع است.", "«right here» یعنی همین‌جا و نزدیک.", "انتخابِ جمعِ نزدیک: these!"), "همیشه اول به مفرد/جمع (is/are) و بعد به نزدیک/دور (here/there) نگاه کن."),
                ZeroWorkedExample("za_e7_ex2", "روزمره", "چرا جملهٔ «I need two breads and a water» در انگلیسی اشتباه است؟", listOf("«bread» و «water» در انگلیسی غیرقابل‌شمارش‌اند.", "پس نه «a» می‌گیرند، نه «s» جمع.", "شکل درست: I need some bread and a glass of water."), "برای شمردنِ مایعات از ظرف استفاده کن: a cup of tea، a bottle of water."),
                ZeroWorkedExample("za_e7_ex3", "تک‌تک گام‌ها", "جملهٔ فارسی «اتاقِ برادرِ من بزرگ است» با 's چطور نوشته می‌شود؟", listOf("برعکس از آخر بیا اول: برادرِ من = my brother.", "به صاحب اتاق 's بده: my brother's room.", "ادامه: is big ⟶ My brother's room is big."), "در مالکیتِ 's، اول صاحب می‌آید، بعد خودِ شیء!"),
                ZeroWorkedExample("za_e7_ex4", "کاربردی", "تفاوت «How many friends?» و «How much money?» چیست؟", listOf("friend قابل‌شمارش است (one friend, two friends) ⟶ How many.", "money غیرقابل‌شمارش است (تومان و دلار قابل‌شمارشند، ولی خودِ کلمهٔ money نه!) ⟶ How much."), "برای پرسیدن «قیمت چند است؟» همیشه می‌گوییم: How much is it?"),
                ZeroWorkedExample("za_e7_ex5", "امتحانی", "شکل جمعِ «child / box / city / tooth» کدام است؟", listOf("child ⟶ children (بی‌قاعده).", "box ⟶ boxes (پایان با x پس +es).", "city ⟶ cities (y بعد از صامت تبدیل به ies).", "tooth ⟶ teeth (بی‌قاعده)."), "در کتاب‌های Vision/Prospect همیشه چند جمعِ بی‌قاعده سؤال می‌آید.")
            ),
            commonMistake = "خیلی‌ها می‌نویسند «informations» یا «homeworks» یا «childs»! یادت باشد information و homework غیرقابل‌شمارش‌اند (s ندارند) و جمعِ child می‌شود children (نه childs!).",
            checks = listOf(
                ZeroQuickCheck("کدام گزینه برای «آن بچه‌ها در پارک» درست است؟", listOf("That child in the park", "These children in the park", "Those children in the park", "Those childs in the park"), 2, "دور + جمع = those، و جمعِ بی‌قاعدهٔ child می‌شود children."),
                ZeroQuickCheck("برای پرسیدن «چند تا کتاب داری؟» کدام درست است؟", listOf("How much books do you have?", "How many books do you have?", "How many book do you have?", "How much book do you have?"), 1, "«books» قابل‌شمارش و جمع است ⟶ How many books do you have?")
            )
        ),
        ZeroAcademyModule(
            id = "za_eng_08_modals_perfect_relative",
            track = ZeroTrack.ENGLISH,
            order = 8,
            badge = "گام ۸ · گرامرِ کاملِ Vision",
            title = "افعال ناقص (can/must/should)، حالِ کامل (have+V3) و ضمایر موصولی",
            oneLinePromise = "مهم‌ترین گرامرهایِ نهایی دوازدهم و کنکور (can/must، have done و who/which) را با ۳ الگو تمام کن!",
            minusZeroStart = "افعال ناقص مثل «توانستن» و «باید» هستند — فوق‌العاده راحتند چون بعدشان همیشه فعلِ خام و ساده می‌آید (He can swim — بدون هیچ s و to و ing)!",
            everydayAnalogy = "اگر بخواهی بگویی «علی تا حالا شیراز رفته / من تازه ناهار خورده‌ام» (اثرش هنوز هست)، در انگلیسی از چسبِ «have/has + شکل سوم فعل» استفاده می‌کنی!",
            goldenRule = "• Modals (can / could / must / should / may): همیشه + فعل ساده! (منفی: can't / shouldn't / mustn't).\n• حال کامل (Present Perfect): have / has + V3 (نشانه‌ها: since, for, already, yet, ever, never).\n• موصولی‌ها: انسان ⟶ who | شیء و حیوان ⟶ which | برای هر دو ⟶ that.",
            cheatSheet = listOf(
                "can / must / should + V" to "همیشه شکل ساده (بدون s، بدون to، بدون ing!)",
                "have / has + V3" to "حال کامل (He has lived here for 5 years)",
                "since vs. for" to "since + نقطهٔ شروع (2020) | for + مدت زمان (3 years)",
                "who vs. which" to "who = انسان (The man who...) | which = شیء/حیوان (The book which...)",
                "had + V3" to "گذشتهٔ کامل (اتفاقِ اولِ بین دو کارِ گذشته!)"
            ),
            estimatedMinutes = 9,
            conceptSteps = listOf(
                ZeroConceptStep(1, "افعال ناقص (Modal Verbs): ساده‌ترین قانونِ گرامر!", "• can = توانایی (I can drive).\n• should = نصیحت (You should study more).\n• must = الزام قوی (You must stop at red light).\nنکته: بعد از همهٔ آن‌ها فعل بدون s و بدون to و بدون ing می‌آید!", "He should goes ✗  ⟶  He should go ✓"),
                ZeroConceptStep(2, "حال کامل (Present Perfect): پلِ بین گذشته و حال!", "ساختار: have (برای I/You/We/They) یا has (برای He/She/It) + شکلِ سومِ فعل (V3).\nکاربرد: ۱) اتفاقی که اثرش الان هست (I have lost my key). ۲) تجربه تا الان (Have you ever seen snow?).", "have / has + V3  |  already, yet, just, ever, never, since, for"),
                ZeroConceptStep(3, "تفاوت سرنوشت‌سازِ since و for", "• «since» برای «نقطهٔ شروعِ زمان» می‌آید: since 2022, since Monday, since morning.\n• «for» برای «مدت و طولِ زمان» می‌آید: for two hours, for 5 years, for a long time.", "since + نقطهٔ شروع   ≠   for + عدد/طول زمان"),
                ZeroConceptStep(4, "ضمایر موصولی (who / which / that) — تست قطعی دوازدهم!", "برای چسباندن دو جمله به هم: اگر اسمِ قبلی «انسان» است ⟶ who (یا that). اگر «شیء، کتاب، حیوان، مکان» است ⟶ which (یا that)! (مثال: The girl WHO called you is my sister.)", "انسان + who   |   شیء / حیوان + which")
            ),
            examples = listOf(
                ZeroWorkedExample("za_e8_ex1", "خیلی ساده", "ایراد جملهٔ «Sara must to studies hard» چیست؟", listOf("بعد از افعال ناقص (must, should, can, will) هرگز «to» نمی‌آید!", "و فعل هم نباید «s» سوم‌شخص بگیرد!", "جملهٔ درست: Sara must study hard."), "افعال ناقص همیشه یک فعل خامِ دست‌نخورده می‌خواهند."),
                ZeroWorkedExample("za_e8_ex2", "روزمره", "جای خالی را با since یا for پُر کن: «I have known Reza ____ 2019 / ____ six years.»", listOf("«2019» یک نقطهٔ شروعِ مشخص است ⟶ since 2019.", "«six years» یک طول و مدتِ زمانی است ⟶ for six years."), "اگر می‌توانی کنارش بگذاری «به مدتِ...» ⟶ for؛ اگر «ازِ... تا حالا» ⟶ since!"),
                ZeroWorkedExample("za_e8_ex3", "تک‌تک گام‌ها", "جای خالی موصولی: «The dictionary ____ I bought yesterday is very helpful.» (who / which)", listOf("به کلمهٔ قبل از جای خالی نگاه کن: «The dictionary» (فرهنگ لغت = شیء، غیرانسان!).", "برای شیء و حیوان از «which» (یا that) استفاده می‌کنیم ⟶ which."), "فقط به اسمِ درست قبل از جای خالی نگاه کن: انسان = who، غیرانسان = which!"),
                ZeroWorkedExample("za_e8_ex4", "کاربردی", "در جملهٔ «When I arrived at the station, the train had left»، کدام کار اول اتفاق افتاده؟", listOf("هر دو کار مالِ گذشته است.", "«had left» (گذشته کامل = had + V3) همیشه کاری است که «قبل‌تر» انجام شده!", "یعنی اول قطار رفت، بعد من رسیدم به ایستگاه!"), "اگر در یک تست ۲ کارِ گذشته دیدی، اولی می‌شود had + V3 و دومی گذشته ساده (V2)."),
                ZeroWorkedExample("za_e8_ex5", "امتحانی", "سؤالِ کوتاه پایانی (Tag Question) برای «She is a nurse, ____?» و «Ali plays well, ____?» چیست؟", listOf("قانون: جملهٔ مثبت ⟶ تگِ منفی! جملهٔ منفی ⟶ تگِ مثبت!", "She is ... ⟶ isn't she?", "Ali plays ... (حال ساده با He، پس کمکی doesn't) ⟶ doesn't he?"), "در Tag Question همیشه مثبت برعکس می‌شود به منفی (و برعکس) + ضمیر فاعلی!")
            ),
            commonMistake = "در امتحان نهایی دوازدهم خیلی‌ها «for last year» یا «since 3 months» می‌نویسند! یادت باشد: «last year / 2018 / yesterday» نقطه شروع‌اند (= since) و «3 months / two hours» مدت‌اند (= for)!",
            checks = listOf(
                ZeroQuickCheck("کدام گزینه درست است؟ «The teacher ____ teaches us English is very kind.»", listOf("which", "who", "whom", "whose"), 1, "«The teacher» انسان است و نقش فاعل در جمله دوم دارد ⟶ who."),
                ZeroQuickCheck("جای خالی را پُر کن: «We have lived in Mashhad ____ ten years.»", listOf("since", "for", "ago", "at"), 1, "«ten years» یک مدت‌زمان است ⟶ حتماً «for» می‌آید.")
            )
        )
    )
}
