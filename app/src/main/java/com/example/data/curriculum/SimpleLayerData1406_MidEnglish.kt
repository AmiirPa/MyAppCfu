package com.example.data.curriculum

// تولیدشده از tools/simple_layer/mid_english.py با gen.py — دستی ویرایش نکن.
object SimpleLayerData1406_MidEnglish {
    val ids: List<String> = listOf("mid7-english-01-my-name", "mid7-english-02-my-classmates", "mid7-english-03-my-age", "mid7-english-04-my-family", "mid7-english-05-appearance", "mid7-english-06-house", "mid7-english-07-address", "mid7-english-08-favorite-food", "mid7-practice-14-english01-my-name", "mid7-practice-15-english04-my-family", "mid8-english-01-nationality", "mid8-english-02-my-week", "mid8-english-03-my-abilities", "mid8-english-04-my-health", "mid8-english-05-my-city", "mid8-english-06-my-village", "mid8-english-07-my-hobbies", "mid8-practice-14-english-01-02", "mid8-practice-15-english-03-04", "mid9-english-01-personality", "mid9-english-02-travel", "mid9-english-03-festivals", "mid9-english-04-services", "mid9-english-05-media", "mid9-english-06-health", "gen-practice-04-prospect3-festivals-services", "gen-practice-05-prospect3-health-injuries", "mid9-practice-17-english-01-personality", "mid9-practice-18-english-06-health")

    fun get(id: String): SimpleLessonLayer? = when (id) {
        "mid7-english-01-my-name" -> l0()
        "mid7-english-02-my-classmates" -> l1()
        "mid7-english-03-my-age" -> l2()
        "mid7-english-04-my-family" -> l3()
        "mid7-english-05-appearance" -> l4()
        "mid7-english-06-house" -> l5()
        "mid7-english-07-address" -> l6()
        "mid7-english-08-favorite-food" -> l7()
        "mid7-practice-14-english01-my-name" -> l8()
        "mid7-practice-15-english04-my-family" -> l9()
        "mid8-english-01-nationality" -> l10()
        "mid8-english-02-my-week" -> l11()
        "mid8-english-03-my-abilities" -> l12()
        "mid8-english-04-my-health" -> l13()
        "mid8-english-05-my-city" -> l14()
        "mid8-english-06-my-village" -> l15()
        "mid8-english-07-my-hobbies" -> l16()
        "mid8-practice-14-english-01-02" -> l17()
        "mid8-practice-15-english-03-04" -> l18()
        "mid9-english-01-personality" -> l19()
        "mid9-english-02-travel" -> l20()
        "mid9-english-03-festivals" -> l21()
        "mid9-english-04-services" -> l22()
        "mid9-english-05-media" -> l23()
        "mid9-english-06-health" -> l24()
        "gen-practice-04-prospect3-festivals-services" -> l25()
        "gen-practice-05-prospect3-health-injuries" -> l26()
        "mid9-practice-17-english-01-personality" -> l27()
        "mid9-practice-18-english-06-health" -> l28()
        else -> null
    }

    private fun l0() = SimpleLessonLayer(
        lessonId = "mid7-english-01-my-name",
        intro = listOf("جمله‌های What is your name؟ (نام تو چیست؟) و My name is Ali (نام من علی است) را با فعل to be یاد می‌گیری.", "به زبان خیلی ساده، «معرفی خود» یعنی به کسی بگویی که هستی و چه‌کاره‌ای.", "سه جمله طلایی معرفی خود: «My name is Ali» یعنی نام من علی است."),
        ideas = listOf(SimpleIdea("معرفی خود یعنی گفتن نام و نقش؛ سه جمله طلایی: نام من، من هستم، از دیدنت خوشحالم.", "تصور کن یک هم‌کلاسی تازه به کلاس آمده است و می‌خواهد تو را بشناسد؛ تو می‌گویی «نام من علی است، من دانش‌آموزم.» همین دو جمله، معرفی خود است؛ حالا همان دو جمله را به انگلیسی یاد می‌گیری.", 0), SimpleIdea("«What is your name؟» یعنی نام تو چیست؟", "مثل اینکه در فارسی بپرسی «نام تو چیست؟» و جواب بدهی «نام من علی است.»", 1), SimpleIdea("«I am a student» یعنی من دانش‌آموز هستم.", "کلمه‌به‌کلمه: «I» یعنی من، «am» یعنی هستم، «a» یعنی یک، «student» یعنی دانش‌آموز.", 2), SimpleIdea("مرحله اول (نام را بگو): «My name is …» یعنی نام من … است؛ به‌جای نقطه، نام خودت را بگو.", "«She is Sara.» یعنی او سارا است.", 3)),
        workedTitle = "مثال گام‌به‌گام: جمله «My name is Sara» (نام من سارا است) را کلمه‌به‌کلمه معنا کن.",
        worked = listOf("۱. کلمه «My» یعنی من (مال من).", "۴. کلمه «Sara» یعنی سارا.", "۵. روی هم: «My name is Sara» یعنی نام من سارا است.", "جواب: نام من سارا است"),
        remember = listOf("برای پرسیدن نام بگو: What is your name؟ (نام تو چیست؟) و برای جواب بگو: My name is … (نام من … است.)", "برای نقش بگو: I am a student. (من دانش‌آموز هستم.)؛ am فقط با I یعنی من می‌آید و is با He و She یعنی او می‌آید.", "بعد از معرفی بگو: Nice to meet you. (از دیدنت خوشحالم.)؛ جوابش Nice to meet you too. (من هم همین‌طور.) است."),
        mistake = "بعضی‌ها می‌گویند «My name Ali» و «is» را جا می‌اندازند؛ در انگلیسی فعل را نمی‌شود حذف کرد؛ همیشه «is» یا «am» را بگو: «My name is Ali» درست است و «My name Ali» ناقص است.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "معرفی خود یعنی چی؟"), SimpleBox("گام ۲ — پرسیدن نام", "What is your name؟ یعنی نام تو چیست؟"), SimpleBox("گام ۳ — من چه‌کاره‌ام", "I am a student یعنی من دانش‌آموز هستم"), SimpleBox("گام ۴ — تمرین با هم", "خودت را در سه جمله معرفی کن")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("«What is your name؟» یعنی چه؟", "", "نام تو چیست؟", listOf("چند ساله هستی؟", "نام تو چیست؟", "کجا زندگی می‌کنی؟", "چه‌کاره هستی؟")), SimpleRecall("جمله «My name is Sara» (نام من سارا است) را کلمه‌به‌کلمه معنا کن.", "", "نام من سارا است", listOf()), SimpleRecall("«I am a teacher» یعنی چه؟ چرا «am» آمده است، نه «is»؟", "", "من معلم هستم", listOf()), SimpleRecall("«معرفی خود» یعنی چه؟", "", "به کسی بگویی که هستی و چه‌کاره‌ای", listOf()))
    )
    private fun l1() = SimpleLessonLayer(
        lessonId = "mid7-english-02-my-classmates",
        intro = listOf("جمله‌های This is Ali (این علی است) و He is my classmate (او هم‌کلاسی من است) را با He و She یاد می‌گیری.", "به زبان خیلی ساده، «معرفی دیگران» یعنی به کسی بگویی آن نفر کیست.", "«classmate» یعنی هم‌کلاسی؛ کلمه‌به‌کلمه: «class» یعنی کلاس، «mate» یعنی هم‌صحبت و دوست؛ روی هم یعنی کسی که در یک کلاس با تو درس می‌خواند."),
        ideas = listOf(SimpleIdea("معرفی دیگران یعنی گفتن نام و نقش یک نفر دیگر؛ جمله طلایی: «This is … He is my classmate.»", "مثل اینکه دوستت را به معلم معرفی کنی و بگویی «این علی است، او هم‌کلاسی من است.» در انگلیسی می‌گویی «This is Ali. He is my classmate.».", 0), SimpleIdea("«This is Ali» یعنی این علی است.", "کلمه‌به‌کلمه: «This» یعنی این، «is» یعنی است، «Ali» یعنی علی.", 1), SimpleIdea("«He is my classmate» یعنی او هم‌کلاسی من است (مرد).", "کلمه‌به‌کلمه: «He» یعنی او (مرد)، «is» یعنی است، «my» یعنی من (مال من)، «classmate» یعنی هم‌کلاسی.", 2)),
        workedTitle = "مثال گام‌به‌گام: جمله «This is Ali. He is my classmate.» را ترجمه کن.",
        worked = listOf("۱. «This» یعنی این و «is» یعنی است و «Ali» یعنی علی؛ پس «This is Ali» یعنی این علی است.", "۲. «He» یعنی او (مرد) و «is» یعنی است.", "۳. «my» یعنی من (مال من) و «classmate» یعنی هم‌کلاسی.", "۴. روی هم: «این علی است. او هم‌کلاسی من است.»", "جواب: این علی است. او هم‌کلاسی من است"),
        remember = listOf("برای معرفی دیگران بگو: This is … (این … است.) و بعد He is … (او … است، مرد) یا She is … (او … است، زن).", "classmate یعنی هم‌کلاسی و friend یعنی دوست است؛ He is my classmate یعنی او هم‌کلاسی من است و She is my friend یعنی او دوست من است.", "This یعنی این (نزدیک) و That یعنی آن (دور) است؛ Who is this؟ یعنی این کیست؟"),
        mistake = "بعضی‌ها «This» و «That» را قاطی می‌کنند؛ یادت باشد: «This» با «th» و «i» یعنی این (نزدیک) و «That» با «a» یعنی آن (دور)؛ نزدیک را «This» بگو و دور را «That».",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "معرفی دیگران یعنی چی؟"), SimpleBox("گام ۲ — This is یعنی این است", "اشاره به نزدیک"), SimpleBox("گام ۳ — He و She", "او مرد و او زن"), SimpleBox("گام ۴ — تمرین با هم", "هم‌کلاسی‌هایت را معرفی کن")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("«She is my friend» یعنی چه؟", "", "او دوست من است (زن)", listOf()), SimpleRecall("جمله «This is Ali. He is my classmate.» را ترجمه کن.", "", "این علی است. او هم‌کلاسی من است", listOf()), SimpleRecall("«Who is that؟» یعنی چه و جوابش چیست؟", "", "آن کیست؟ — آن سارا است", listOf()), SimpleRecall("«معرفی دیگران» یعنی چه؟", "", "به کسی بگویی آن نفر کیست", listOf()))
    )
    private fun l2() = SimpleLessonLayer(
        lessonId = "mid7-english-03-my-age",
        intro = listOf("جمله‌های How old are you؟ (چند ساله هستی؟) و I am twelve years old (من دوازده ساله هستم) را با عددهای ۱۱ تا ۲۰ یاد می‌گیری.", "به زبان خیلی ساده، «سن» یعنی چند سالت است؛ در فارسی می‌پرسی «چند ساله‌ای؟» و جواب می‌دهی «دوازده ساله‌ام.» در انگلیسی می‌پرسی «How old are you؟» یعنی چند ساله هستی؟", "کلمه‌به‌کلمه سؤال: «How» یعنی چقدر و چطور، «old» یعنی پیر و سال‌دار، «are» یعنی هستی، «you» یعنی تو."),
        ideas = listOf(SimpleIdea("سن را با «How old are you؟» یعنی چند ساله هستی؟", "مثل اینکه «I» با «am» می‌آید و «He» و «She» با «is» می‌آیند؛ حالا «you» با «are» می‌آید.", 0), SimpleIdea("«How old is he؟» یعنی او چند ساله است؟", "کلمه‌به‌کلمه: «How» یعنی چقدر، «old» یعنی سال‌دار، «is» یعنی است، «he» یعنی او (مرد).", 2), SimpleIdea("مرحله اول (سؤال را بساز): «How old are you؟» یعنی چند ساله هستی؟", "مثلاً «twelve» یعنی دوازده.", 3)),
        workedTitle = "مثال گام‌به‌گام: «I am thirteen years old» یعنی چه؟",
        worked = listOf("۳. کلمه «thirteen» یعنی سیزده.", "۴. عبارت «years old» یعنی ساله.", "۵. روی هم: «I am thirteen years old» یعنی من سیزده ساله هستم.", "جواب: من سیزده ساله هستم"),
        remember = listOf("برای پرسیدن سن بگو: How old are you؟ (چند ساله هستی؟) و برای جواب بگو: I am … years old. (من … ساله هستم.)", "عددهای ۱۳ تا ۱۹ همه با teen تمام می‌شوند؛ thirteen یعنی سیزده، fourteen یعنی چهارده، fifteen یعنی پانزده، sixteen یعنی شانزده، seventeen یعنی هفده، eighteen یعنی هجده، nineteen یعنی نوزده.", "سن را با فعل to be بگو، نه با have؛ I am twelve years old درست است و I have twelve years غلط است؛ am با I، is با He و She، are با you می‌آید."),
        mistake = "بعضی‌ها «thirteen» یعنی سیزده و «thirty» یعنی سی را قاطی می‌کنند؛ دقت کن: «thirteen» با «teen» یعنی سیزده و «thirty» با «ty» یعنی سی؛ «teen» یعنی نوجوان و «ty» یعنی ده‌تایی؛ اگر «teen» شنیدی، عدد بین ۱۳ تا ۱۹ است.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "سن را چطور می‌پرسند؟"), SimpleBox("گام ۲ — عددهای ۱۱ تا ۲۰", "eleven تا twenty"), SimpleBox("گام ۳ — سن دیگران", "How old is he؟ یعنی او چند ساله است؟"), SimpleBox("گام ۴ — تمرین با هم", "سن خودت و دوستانت را بگو")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("«I am twelve years old» یعنی چه؟", "", "من دوازده ساله هستم", listOf()), SimpleRecall("«I am thirteen years old» یعنی چه؟", "", "من سیزده ساله هستم", listOf()), SimpleRecall("«How old is she؟» یعنی چه و جوابش چیست؟", "", "او چند ساله است؟ (زن) — او پانزده ساله است", listOf()), SimpleRecall("«سن» یعنی چه؟", "", "چند سالت است", listOf()))
    )
    private fun l3() = SimpleLessonLayer(
        lessonId = "mid7-english-04-my-family",
        intro = listOf("جمله‌های This is my father (این پدر من است) و I have a brother (من یک برادر دارم) را با کلمه‌های خانواده و فعل have یاد می‌گیری.", "به زبان خیلی ساده، «خانواده» یعنی پدر و مادر و برادر و خواهر و خودت؛ یعنی کسانی که با هم زندگی می‌کنید.", "چهار کلمه طلایی خانواده: «father» یعنی پدر، «mother» یعنی مادر، «brother» یعنی برادر، «sister» یعنی خواهر."),
        ideas = listOf(SimpleIdea("خانواده یعنی پدر و مادر و برادر و خواهر؛ «family» یعنی خانواده.", "در انگلیسی می‌گویی «family» یعنی خانواده.", 0), SimpleIdea("«This is my father» یعنی این پدر من است.", "کلمه‌به‌کلمه: «This» یعنی این، «is» یعنی است، «my» یعنی من (مال من)، «father» یعنی پدر.", 1), SimpleIdea("«This is my brother» یعنی این برادر من است.", "«This is my sister» یعنی این خواهر من است.", 2), SimpleIdea("مرحله اول (کلمه را بشناس): «father» یعنی پدر، «mother» یعنی مادر، «brother» یعنی برادر، «sister» یعنی خواهر.", "«This is my mother» یعنی این مادر من است.", 3)),
        workedTitle = "مثال گام‌به‌گام: «This is my mother» یعنی چه؟",
        worked = listOf("۳. کلمه «my» یعنی من (مال من).", "۴. کلمه «mother» یعنی مادر.", "۵. روی هم: «This is my mother» یعنی این مادر من است.", "جواب: این مادر من است"),
        remember = listOf("خانواده: father یعنی پدر، mother یعنی مادر، brother یعنی برادر، sister یعنی خواهر؛ هر چهار کلمه با er تمام می‌شوند.", "برای معرفی خانواده بگو: This is my father. (این پدر من است.) و بعد He is … برای مرد و She is … برای زن بگو.", "فعل have یعنی داشتن است؛ I have a brother یعنی من یک برادر دارم و He has a brother یعنی او یک برادر دارد؛ have با I و has با He و She می‌آید."),
        mistake = "بعضی‌ها می‌گویند «I has a brother»؛ این غلط است؛ با «I» همیشه «have» می‌آید، نه «has»؛ «I have» درست است و «I has» غلط است.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "خانواده یعنی چی؟"), SimpleBox("گام ۲ — پدر و مادر", "This is my father یعنی این پدر من است"), SimpleBox("گام ۳ — برادر و خواهر و فعل have", "I have a brother یعنی من یک برادر دارم"), SimpleBox("گام ۴ — تمرین با هم", "خانواده‌ات را در چهار جمله معرفی کن")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("«This is my father» یعنی چه؟", "", "این پدر من است", listOf()), SimpleRecall("«This is my mother» یعنی چه؟", "", "این مادر من است", listOf()), SimpleRecall("«I have a sister» یعنی چه؟ چرا «have» آمده است، نه «has»؟", "", "من یک خواهر دارم", listOf()), SimpleRecall("«خانواده» یعنی چه؟", "", "پدر و مادر و برادر و خواهر و خودت", listOf()))
    )
    private fun l4() = SimpleLessonLayer(
        lessonId = "mid7-english-05-appearance",
        intro = listOf("آدم‌ها را توصیف می‌کنی: بلندقد است یا کوتاه‌قد؟", "به زبان خیلی ساده، «ظاهر» یعنی اینکه یک آدم چه شکلی است: بلندقد است یا کوتاه‌قد؟", "کلمه‌های قد و شکل: tall یعنی بلندقد، short یعنی کوتاه‌قد، young یعنی جوان، old یعنی پیر و سال‌دار، fat یعنی چاق، thin یعنی لاغر."),
        ideas = listOf(SimpleIdea("کلمه‌های لباس: suit یعنی کت‌وشلوار، T-shirt یعنی تی‌شرت، chador یعنی چادر، manteau یعنی مانتو، shirt یعنی پیراهن، pants یعنی شلوار، shoes یعنی کفش، hat یعنی کلاه.", "جوابش کوتاه است: «He is tall.» یعنی او بلندقد است.", 0), SimpleIdea("جمله «He is tall.» یعنی او بلندقد است.", "کلمه‌به‌کلمه: He یعنی او (مرد)، is یعنی است، tall یعنی بلندقد.", 1), SimpleIdea("جمله «He is wearing a brown suit.» یعنی او یک کت‌وشلوار قهوه‌ای پوشیده است.", "کلمه‌به‌کلمه: He یعنی او، is wearing یعنی پوشیده است (در حال پوشیدن است)، a یعنی یک، brown یعنی قهوه‌ای، suit یعنی کت‌وشلوار.", 2), SimpleIdea("مرحله اول (قد و شکل را بگو): «He is tall.» یعنی او بلندقد است.", "یا «She is short.» یعنی او کوتاه‌قد است.", 3)),
        workedTitle = "مثال گام‌به‌گام: جمله «She is wearing a blue T-shirt» (او یک تی‌شرت آبی پوشیده است) را کلمه‌به‌کلمه معنا کن.",
        worked = listOf("۱. کلمه She یعنی او (زن).", "۲. عبارت is wearing یعنی پوشیده است (در حال پوشیدن است).", "۵. کلمه T-shirt یعنی تی‌شرت.", "۶. روی هم: «She is wearing a blue T-shirt» یعنی او یک تی‌شرت آبی پوشیده است.", "جواب: او یک تی‌شرت آبی پوشیده است"),
        remember = listOf("پرسش ظاهر: What does he look like؟ یعنی او چه شکلی است؟", "لباس را با is wearing بگو: He is wearing a brown suit. یعنی او یک کت‌وشلوار قهوه‌ای پوشیده است؛ رنگ همیشه قبل از اسم لباس می‌آید.", "کلمه‌های کلیدی درس ۵: tall یعنی بلندقد، short یعنی کوتاه‌قد، suit یعنی کت‌وشلوار، T-shirt یعنی تی‌شرت، chador یعنی چادر، manteau یعنی مانتو."),
        mistake = "بعضی‌ها می‌گویند «He tall» و is را جا می‌اندازند؛ در انگلیسی فعل را نمی‌شود حذف کرد؛ همیشه is را بگو: «He is tall» درست است و «He tall» ناقص است.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "ظاهر یعنی چه شکلی است"), SimpleBox("گام ۲", "قد و شکل آدم"), SimpleBox("گام ۳", "لباس و رنگ"), SimpleBox("گام ۴", "تمرین و تثبیت با هم")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("«He is wearing a brown suit» یعنی چه؟", "", "او یک کت‌وشلوار قهوه‌ای پوشیده است", listOf()), SimpleRecall("جمله «She is wearing a blue T-shirt» (او یک تی‌شرت آبی پوشیده است) را کلمه‌به‌کلمه معنا کن.", "", "او یک تی‌شرت آبی پوشیده است", listOf()), SimpleRecall("به پرسش «What does he look like؟» (او چه شکلی است؟) چه جوابی بدهیم؟", "", "He is tall. He is wearing a brown suit", listOf()), SimpleRecall("«He is tall.» یعنی چه؟", "", "او بلندقد است", listOf()))
    )
    private fun l5() = SimpleLessonLayer(
        lessonId = "mid7-english-06-house",
        intro = listOf("اتاق‌های خانه را می‌شناسی و می‌گویی چه چیزی کجاست: آشپزخانه، اتاق خواب، حمام و اتاق نشیمن با There is و There are.", "به زبان خیلی ساده، «خانه» یعنی جایی که در آن زندگی می‌کنی.", "ساختار There is یعنی یکی هست: «There is a kitchen.» یعنی یک آشپزخانه هست."),
        ideas = listOf(SimpleIdea("ساختار There are یعنی چند تا هست: «There are two bedrooms.» یعنی دو اتاق خواب هست.", "در انگلیسی برای گفتن «در خانه من یک آشپزخانه هست» می‌گوییم «There is a kitchen in my house.» یعنی در خانه من یک آشپزخانه هست.", 0), SimpleIdea("جمله «This is my house.» یعنی این خانه من است.", "کلمه‌به‌کلمه: This یعنی این، is یعنی است، my یعنی من (مال من)، house یعنی خانه.", 1), SimpleIdea("پرسش جا این است: «Where is the kitchen؟» یعنی آشپزخانه کجاست؟", "جوابش با حرف اضافه جا داده می‌شود: «The kitchen is next to the living room.» یعنی آشپزخانه کنار اتاق نشیمن است.", 2), SimpleIdea("مرحله اول (خانه را معرفی کن): «This is my house.» یعنی این خانه من است.", "«My house is big.» یعنی خانه من بزرگ است.", 3)),
        workedTitle = "مثال گام‌به‌گام: جمله «There are two bedrooms in my house» (در خانه من دو اتاق خواب هست) را کلمه‌به‌کلمه معنا کن.",
        worked = listOf("۱. عبارت There are یعنی هستند (چند تا).", "۳. کلمه bedrooms یعنی اتاق خواب‌ها.", "۵. عبارت my house یعنی خانه من.", "۶. روی هم: «There are two bedrooms in my house» یعنی در خانه من دو اتاق خواب هست.", "جواب: در خانه من دو اتاق خواب هست"),
        remember = listOf("یکی هست می‌شود There is و چند تا هست می‌شود There are: There is a kitchen یعنی یک آشپزخانه هست؛ There are two bedrooms یعنی دو اتاق خواب هست.", "جای چیزها را با in یعنی در، on یعنی روی، under یعنی زیر و next to یعنی کنار بگو: The book is on the table یعنی کتاب روی میز است.", "کلمه‌های کلیدی درس ۶: kitchen یعنی آشپزخانه، bedroom یعنی اتاق خواب، bathroom یعنی حمام، living room یعنی اتاق نشیمن، yard یعنی حیاط."),
        mistake = "بعضی‌ها برای دو اتاق هم می‌گویند There is؛ این غلط است؛ یکی هست می‌شود There is و دو تا یا بیشتر می‌شود There are: «There are two bedrooms» درست است و «There is two bedrooms» غلط است.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "خانه یعنی اتاق‌ها"), SimpleBox("گام ۲", "اتاق‌های خانه"), SimpleBox("گام ۳", "چه چیزی کجاست؟"), SimpleBox("گام ۴", "تمرین و تثبیت با هم")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("«There are two bedrooms» یعنی چه؟", "", "دو اتاق خواب هست", listOf()), SimpleRecall("جمله «There are two bedrooms in my house» (در خانه من دو اتاق خواب هست) را کلمه‌به‌کلمه معنا کن.", "", "در خانه من دو اتاق خواب هست", listOf()), SimpleRecall("به پرسش «Where is the kitchen؟» (آشپزخانه کجاست؟) چه جوابی بدهیم؟", "", "The kitchen is next to the living room", listOf()), SimpleRecall("«خانه» یعنی چه؟", "", "جایی که در آن زندگی می‌کنی", listOf()))
    )
    private fun l6() = SimpleLessonLayer(
        lessonId = "mid7-english-07-address",
        intro = listOf("می‌گویی کجا زندگی می‌کنی و شماره تلفنت چیست: آدرس، خیابان، شهر و شماره تلفن با I live in و What is your…؟", "به زبان خیلی ساده، «آدرس» یعنی نشانی خانه‌ات: در کدام خیابان است؟", "جمله‌های کلیدی: «What is your address؟» یعنی آدرست چیست؟"),
        ideas = listOf(SimpleIdea("عددهای ۰ تا ۹ برای شماره تلفن: zero یعنی صفر، one یعنی یک، two یعنی دو، three یعنی سه، four یعنی چهار، five یعنی پنج، six یعنی شش، seven یعنی هفت، eight یعنی هشت، nine یعنی نه.", "جوابش این است: «My address is 12 Valiasr Street, Tehran.» یعنی آدرس من خیابان ولیعصر ۱۲، تهران است.", 0), SimpleIdea("جمله «I live in Tehran.» یعنی من در تهران زندگی می‌کنم.", "کلمه‌به‌کلمه: I یعنی من، live یعنی زندگی می‌کنم، in یعنی در، Tehran یعنی تهران.", 1), SimpleIdea("جمله «What is your address؟» یعنی آدرست چیست؟", "دقت کن: در انگلیسی اول شماره خانه می‌آید (12 یعنی ۱۲)، بعد نام خیابان (Valiasr Street یعنی خیابان ولیعصر)، بعد شهر (Tehran یعنی تهران)؛ برعکس فارسی که اول شهر را می‌گویی.", 2), SimpleIdea("مرحله اول (کجا زندگی می‌کنی؟): «I live in Tehran.» یعنی من در تهران زندگی می‌کنم.", "یا «I live in a village.» یعنی من در یک روستا زندگی می‌کنم.", 3)),
        workedTitle = "مثال گام‌به‌گام: جمله «I live in a village» (من در یک روستا زندگی می‌کنم) را کلمه‌به‌کلمه معنا کن.",
        worked = listOf("۲. کلمه live یعنی زندگی می‌کنم.", "۵. کلمه village یعنی روستا.", "۶. روی هم: «I live in a village» یعنی من در یک روستا زندگی می‌کنم.", "جواب: من در یک روستا زندگی می‌کنم"),
        remember = listOf("کجا زندگی می‌کنی را با I live in بگو: I live in Tehran یعنی من در تهران زندگی می‌کنم؛ برای او (he) می‌شود He lives یعنی او زندگی می‌کند.", "آدرس را به ترتیب بگو: شماره، خیابان، شهر: My address is 12 Valiasr Street, Tehran یعنی آدرس من خیابان ولیعصر ۱۲، تهران است.", "شماره تلفن را رقم‌به‌رقم بگو: My phone number is 09123456789 یعنی شماره تلفن من ۰۹۱۲۳۴۵۶۷۸۹ است."),
        mistake = "بعضی‌ها می‌گویند «I live Tehran» و in را جا می‌اندازند؛ در انگلیسی همیشه in را بگو: «I live in Tehran» درست است و «I live Tehran» ناقص است.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "آدرس یعنی نشانی خانه"), SimpleBox("گام ۲", "کجا زندگی می‌کنی؟"), SimpleBox("گام ۳", "آدرس و شماره تلفن"), SimpleBox("گام ۴", "تمرین و تثبیت با هم")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("«I live in Tehran» یعنی چه؟", "", "من در تهران زندگی می‌کنم", listOf()), SimpleRecall("جمله «I live in a village» (من در یک روستا زندگی می‌کنم) را کلمه‌به‌کلمه معنا کن.", "", "من در یک روستا زندگی می‌کنم", listOf()), SimpleRecall("به پرسش «What is your phone number؟» (شماره تلفنت چیست؟) چه جوابی بدهیم؟", "", "My phone number is 09123456789", listOf()), SimpleRecall("«I live in Tehran.» یعنی چه؟", "", "من در تهران زندگی می‌کنم", listOf()))
    )
    private fun l7() = SimpleLessonLayer(
        lessonId = "mid7-english-08-favorite-food",
        intro = listOf("می‌گویی چه غذایی را دوست داری و چه غذایی را دوست نداری: نان، برنج، مرغ، شیر و میوه با I like و Do you like…؟", "به زبان خیلی ساده، «غذای موردعلاقه» یعنی غذایی که از همه بیشتر دوست داری.", "جمله‌های کلیدی: «I like rice.» یعنی من برنج دوست دارم."),
        ideas = listOf(SimpleIdea("قانون طلایی این درس: like یعنی دوست داشتن و بعد از آن اسم غذا می‌آید: I like bread یعنی من نان دوست دارم.", "در انگلیسی برای پرسیدن آن می‌گوییم «What is your favorite food؟» یعنی غذای موردعلاقه‌ات چیست؟", 0), SimpleIdea("جمله «I like rice.» یعنی من برنج دوست دارم.", "کلمه‌به‌کلمه: I یعنی من، like یعنی دوست دارم، rice یعنی برنج.", 1), SimpleIdea("پرسش «Do you like rice؟» یعنی آیا برنج دوست داری؟", "جواب کوتاه: «Yes, I do.» یعنی بله، دوست دارم.", 2), SimpleIdea("مرحله اول (بپرس): «Do you like rice؟» یعنی آیا برنج دوست داری؟", "یا «No, I don’t.» یعنی نه، دوست ندارم.", 3)),
        workedTitle = "مثال گام‌به‌گام: جمله «My favorite food is chicken» (غذای موردعلاقه من مرغ است) را کلمه‌به‌کلمه معنا کن.",
        worked = listOf("۱. کلمه My یعنی من (مال من).", "۲. کلمه favorite یعنی موردعلاقه.", "۵. کلمه chicken یعنی مرغ.", "۶. روی هم: «My favorite food is chicken» یعنی غذای موردعلاقه من مرغ است.", "جواب: غذای موردعلاقه من مرغ است"),
        remember = listOf("دوست داشتن را با like بگو: I like rice یعنی من برنج دوست دارم؛ منفی‌اش don’t like است: I don’t like meat یعنی من گوشت دوست ندارم.", "پرسش غذا با Do و Does است و جواب کوتاه با do و does: Do you like rice؟ یعنی آیا برنج دوست داری؟", "غذای موردعلاقه را با favorite بگو: My favorite food is rice یعنی غذای موردعلاقه من برنج است."),
        mistake = "بعضی‌ها می‌گویند «I like to rice» و to را اضافه می‌کنند؛ این غلط است؛ بعد از like مستقیم اسم غذا می‌آید: «I like rice» درست است.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "غذا یعنی چه چیزی دوست داری"), SimpleBox("گام ۲", "دوست دارم و دوست ندارم"), SimpleBox("گام ۳", "پرسش درباره غذا"), SimpleBox("گام ۴", "تمرین و تثبیت با هم")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("«My favorite food is rice» یعنی چه؟", "", "غذای موردعلاقه من برنج است", listOf()), SimpleRecall("جمله «My favorite food is chicken» (غذای موردعلاقه من مرغ است) را کلمه‌به‌کلمه معنا کن.", "", "غذای موردعلاقه من مرغ است", listOf()), SimpleRecall("به پرسش «Do you like milk؟» (آیا شیر دوست داری؟) چه جوابی بدهیم؟", "", "Yes, I do یا No, I don’t", listOf()), SimpleRecall("«غذای موردعلاقه» یعنی چه؟", "", "غذایی که از همه بیشتر دوست داری", listOf()))
    )
    private fun l8() = SimpleLessonLayer(
        lessonId = "mid7-practice-14-english01-my-name",
        intro = listOf("تمرین‌های پایان درس ۱ کتاب Prospect 1: خودت را معرفی کن — What's your name? (نام تو چیست؟) و My name is...", "به زبان خیلی ساده، معرفی کردن یعنی گفتن نام خودت به کسی که تو را نمی‌شناسد.", "جمله معرفی این است: My name is Ali (مای نِیم ایز علی) یعنی نام من علی است."),
        ideas = listOf(SimpleIdea("سؤال معرفی این است: What's your name? (واتس یور نِیم؟) یعنی نام تو چیست؟", "تصور کن به یک کلاس تازه رفته‌ای و همه منتظرند تو بگویی کی هستی؛ معرفی کردن یعنی همین یک جمله کوتاه.", 0), SimpleIdea("به زبان خیلی ساده، گفت‌وگو یعنی دو نفر با هم حرف می‌زنند؛ یکی می‌پرسد و دیگری جواب می‌دهد.", "بعد بپرس: What's your name? (نام تو چیست؟) «Hello» یعنی سلام و «Good morning» (گود مورنینگ) یعنی صبح بخیر.", 1), SimpleIdea("به زبان خیلی ساده، «هجی کردن» یعنی حرف‌به‌حرف گفتن یک کلمه.", "مثل اینکه بگویی نامت را با حروف انگلیسی بگو. در انگلیسی می‌گوییم Spell (اسپل) یعنی هجی کن.", 2), SimpleIdea("به زبان خیلی ساده، کارگاه دست‌به‌قلم یعنی خودت بنویسی و بگویی، نه اینکه فقط بخوانی.", "years old (آی اَم ... یِرز اولد) یعنی ...", 3)),
        workedTitle = "مثال گام‌به‌گام: کسی از تو می‌پرسد: What's your name? (نام تو چیست؟) اگر نام تو علی است، جواب کامل را بگو.",
        worked = listOf("۱. سؤال را می‌فهمیم: What's your name? یعنی نام تو چیست؟", "۲. جمله جواب را می‌سازیم: My name is...", "۳. نام را می‌گذاریم: My name is Ali یعنی نام من علی است.", "۴. چک: جمله کامل است و نام درست است.", "جواب: My name is Ali (نام من علی است)"),
        remember = listOf("Spell (هجی کن) یعنی نام را حرف‌به‌حرف بگو؛ Ali یعنی A-L-I.", "در معرفی، همیشه جمله کامل بگو، نه فقط نام."),
        mistake = "جواب دادن فقط با نام؛ مثلاً گفتن «Ali» تنها؛ جواب کامل «My name is Ali» است؛ یعنی نام من علی است.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "معرفی کردن یعنی چی؟"), SimpleBox("گام ۲ — تمرین‌های گفت‌وگو", "بپرس و جواب بده"), SimpleBox("گام ۳", "تمرین‌های الفبا و هجی کردن"), SimpleBox("گام ۴", "کارگاه دست‌به‌قلم + آنچه در امتحان می‌آید")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("جواب درست سؤال What's your name? (نام تو چیست؟) کدام است؟", "", "My name is Ali (نام من علی است)", listOf()), SimpleRecall("کسی از تو می‌پرسد: What's your name? (نام تو چیست؟) اگر نام تو علی است، جواب کامل را بگو.", "", "My name is Ali (نام من علی است)", listOf()), SimpleRecall("نام Sara (سارا) را هجی کن.", "", "S-A-R-A", listOf()), SimpleRecall("«اؤزونو تانیتماق» یعنی چه؟", "", "خودت را معرفی کردن", listOf()))
    )
    private fun l9() = SimpleLessonLayer(
        lessonId = "mid7-practice-15-english04-my-family",
        intro = listOf("تمرین‌های پایان درس ۴ کتاب Prospect 1: اعضای خانواده را بگو — father (پدر)، mother (مادر)، brother (برادر)، sister (خواهر) — و خانواده‌ات را معرفی کن.", "به زبان خیلی ساده، اعضای خانواده این‌ها هستند: father (فادِر) یعنی پدر، mother (مادِر) یعنی مادر، brother (برادِر) یعنی برادر، sister (سیستِر) یعنی خواهر، family (فَمیلی) یعنی خانواده.", "جمله معرفی خانواده: This is my father (ذیس ایز مای فادِر) یعنی این پدر من است."),
        ideas = listOf(SimpleIdea("سؤال درباره خانواده: Who is he? (هو ایز هی؟) یعنی او کیست؟", "تصور کن عکس خانواده‌ات را نشان می‌دهی و با انگشت روی هر نفر می‌گذاری و می‌گویی این کیست؛ جمله «This is my...» یعنی همین کار.", 0), SimpleIdea("به زبان خیلی ساده، جمله «This is my...» یعنی «این ... من است» و برای معرفی هر کسی به کار می‌رود.", "«He» (هی) یعنی او (مرد) و «She» (شی) یعنی او (زن).", 1), SimpleIdea("به زبان خیلی ساده، شمارش خانواده یعنی بگویی چند برادر یا چند خواهر داری.", "«I have» (آی هَو) یعنی من دارم، «one» (وان) یعنی یک.", 2)),
        workedTitle = "مثال گام‌به‌گام: عکس پدرت را نشان می‌دهی؛ جمله کامل معرفی را به انگلیسی بگو و ترجمه کن.",
        worked = listOf("۱. جمله معرفی را می‌سازیم: This is my...", "۲. پدر را می‌گذاریم: This is my father یعنی این پدر من است.", "۳. چک: جمله کامل است و کلمه father یعنی پدر درست است.", "جواب: This is my father (این پدر من است)"),
        remember = listOf("This is my father (این پدر من است)؛ This is my mother (این مادر من است).", "He is my brother (او برادر من است)؛ She is my sister (او خواهر من است)؛ He برای مرد و She برای زن است.", "How many brothers do you have? (چند برادر داری؟)؛ I have one brother (یک برادر دارم)."),
        mistake = "گفتن He برای زن و She برای مرد؛ He فقط برای مرد و پسر است و She فقط برای زن و دختر است.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "اعضای خانواده یعنی چی؟"), SimpleBox("گام ۲ — تمرین‌های معرفی خانواده", "This is my... (این ... من است)"), SimpleBox("گام ۳", "چند برادر داری؟"), SimpleBox("گام ۴", "کارگاه دست‌به‌قلم + آنچه در امتحان می‌آید")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام جمله درست است؟", "", "He is my father (او پدر من است)", listOf()), SimpleRecall("عکس پدرت را نشان می‌دهی؛ جمله کامل معرفی را به انگلیسی بگو و ترجمه کن.", "", "This is my father (این پدر من است)", listOf()), SimpleRecall("کسی می‌پرسد: How many sisters do you have? (چند خواهر داری؟) اگر دو خواهر داری، جواب بده.", "", "I have two sisters (دو خواهر دارم)", listOf()), SimpleRecall("«عائله» یعنی چه؟", "", "خانواده", listOf()))
    )
    private fun l10() = SimpleLessonLayer(
        lessonId = "mid8-english-01-nationality",
        intro = listOf("به زبان خیلی ساده، «ملیت» یعنی اهل کدام کشور هستی؛ «کشور» یعنی جایی که در آن زندگی می‌کنی، مثل ایران؛ «ملیت» یعنی وابستگی تو به آن کشور، مثل ایرانی.", "سؤال کلیدی درس: Where are you from? (اهل کجایی؟) — «Where» یعنی کجا، «are» یعنی هستی، «you» یعنی تو، «from» یعنی از و اهل.", "جواب دوم: I am Iranian. (من ایرانیم.) — «Iranian» یعنی ایرانی؛ یعنی ملیت من ایرانی است."),
        ideas = listOf(SimpleIdea("فعل «to be» (بودن) در این درس: I am (من هستم)، You are (تو هستی)، He is (او هست، مرد)، She is (او هست، زن)، We are (ما هستیم)، They are (آن‌ها هستند).", "در انگلیسی، Nationality (ملیت) یعنی اهل کدام کشور هستی و Country (کشور) یعنی خود کشور.", 0), SimpleIdea("«کشور» یعنی Country (کشور) و «ملیت» یعنی Nationality (ملیت)؛ هر کشور یک ملیت دارد.", "«من فارسی حرف می‌زنم» به انگلیسی می‌شود I speak Persian. (من فارسی حرف می‌زنم.) — «speak» یعنی حرف زدن.", 1), SimpleIdea("«مکالمه» یعنی Conversation (گفت‌وگو)؛ یعنی دو نفر با هم حرف می‌زنند.", "«What is your name?» (نام تو چیست؟) — «What» یعنی چه، «your» یعنی تو، «name» یعنی نام.", 2)),
        workedTitle = "مثال گام‌به‌گام: «He is from China» یعنی چه؟ و ملیتش را چطور می‌گویی؟",
        worked = listOf("۲. «is from China» یعنی اهل چین است؛ «China» یعنی چین.", "۳. پس جمله یعنی «او اهل چین است».", "۴. ملیتش می‌شود «He is Chinese» یعنی او چینی است؛ «Chinese» یعنی چینی.", "جواب: او اهل چین است؛ ملیتش He is Chinese است"),
        remember = listOf("Where are you from? یعنی اهل کجایی؟", "«from» با کشور می‌آید و ملیت تنها می‌آید؛ I am from Iran درست است و I am from Iranian غلط است.", "سؤال با «to be» (بودن) را با جابه‌جا کردن فعل و فاعل بساز: You are → Are you?؛ جواب کوتاه: Yes, I am و No, I am not."),
        mistake = "بعضی‌ها «I am from Iranian» می‌گویند؛ ولی «from» یعنی از و بعدش کشور می‌آید، نه ملیت.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "ملیت یعنی چی؟"), SimpleBox("گام ۲ — کشورها و ملیت‌ها", "ایران، چین، ژاپن، انگلیس"), SimpleBox("گام ۳ — مکالمه", "خودت را معرفی کن"), SimpleBox("گام ۴ — تمرین با هم", "گفت‌وگو بساز و جواب بده")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("«Where are you from?» یعنی چه؟", "", "اهل کجایی؟", listOf("نام تو چیست؟", "اهل کجایی؟", "چند سال داری؟", "کجا زندگی می‌کنی؟")), SimpleRecall("«He is from China» یعنی چه؟ و ملیتش را چطور می‌گویی؟", "", "او اهل چین است؛ ملیتش He is Chinese است", listOf()), SimpleRecall("به سؤال «Are you Iranian?» جواب کوتاه درست چیست؟", "", "Yes, I am یعنی بله، هستم", listOf()), SimpleRecall("«ملیت» یعنی چه؟", "", "اهل کدام کشور هستی", listOf()))
    )
    private fun l11() = SimpleLessonLayer(
        lessonId = "mid8-english-02-my-week",
        intro = listOf("روزهای هفته را به انگلیسی بگو و بگو هر روز چه کار می‌کنی؛ با جمله‌های ساده زمان حال.", "به زبان خیلی ساده، My Week یعنی هفته من.", "کلمه Week یعنی هفته، Day یعنی روز، Today یعنی امروز، Tomorrow یعنی فردا."),
        ideas = listOf(SimpleIdea("جمله I go to school on Saturday یعنی من شنبه به مدرسه می‌روم.", "تصور کن داری به یک دوست می‌گویی شنبه‌ها به مدرسه می‌روی و جمعه‌ها به خانه مادربزرگ می‌روی؛ همین حرف زدن ساده، موضوع این درس است.", 0), SimpleIdea("برای او یعنی he و she، آخر فعل s می‌گیرد.", "مثال: He plays football on Thursday یعنی او پنجشنبه فوتبال بازی می‌کند.", 1), SimpleIdea("اشتباه اول: گفتن in Monday به جای on Monday. قبل از روز هفته همیشه on می‌آید.", "درستش این است: on Monday یعنی در روز دوشنبه، on Friday یعنی در روز جمعه.", 2), SimpleIdea("حالا برای یک نفر دیگر هم جمله بساز: دوستت علی پنجشنبه فوتبال بازی می‌کند: Ali plays football on Thursday. دقت کن که plays با s آمده است، چون فاعل Ali یعنی علی.", "بعد همین سؤال را درباره مادرت جواب بده؛ مادرت مثل she است و فعلت s می‌گیرد.", 3)),
        workedTitle = "مثال گام‌به‌گام: به این سؤال جواب بده: What do you do on Thursday یعنی پنجشنبه چه کار می‌کنی؟",
        worked = listOf("قدم اول: سؤال درباره تو است؛ پس جواب با I یعنی من شروع می‌شود.", "قدم دوم: کار را انتخاب کن؛ مثلاً فوتبال بازی می‌کنی: play football یعنی فوتبال بازی کردن.", "قدم سوم: روز را با on اضافه کن: on Thursday یعنی در روز پنجشنبه.", "قدم چهارم: جمله کامل: I play football on Thursday یعنی من پنجشنبه فوتبال بازی می‌کنم.", "جواب: I play football on Thursday"),
        remember = listOf("قبل از روز هفته همیشه on می‌آید: on Saturday یعنی در روز شنبه، on Friday یعنی در روز جمعه.", "برای he یعنی او پسر و she یعنی او دختر، آخر فعل s می‌گیرد: He plays یعنی او بازی می‌کند.", "وقتی does در سؤال آمد، فعل دوم ساده می‌ماند: What does he do یعنی او چه کار می‌کند؟"),
        mistake = "بعضی‌ها on را جا می‌اندازند و می‌نویسند I play football Thursday؛ بدون on جمله ناقص است.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "هفته من یعنی چی؟"), SimpleBox("گام ۲ — جمله ساختن با روزهای هفته", "زمان حال ساده"), SimpleBox("گام ۳", "اشتباه‌های رایج و نکته‌های کتاب"), SimpleBox("گام ۴ — تمرین با هم", "جدول هفته خودت را بساز")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام جمله درست است؟", "", "He plays football on Thursday.", listOf()), SimpleRecall("به این سؤال جواب بده: What do you do on Thursday یعنی پنجشنبه چه کار می‌کنی؟", "", "I play football on Thursday", listOf()), SimpleRecall("جمله He play football on Friday را درست کن.", "", "He plays football on Friday", listOf()))
    )
    private fun l12() = SimpleLessonLayer(
        lessonId = "mid8-english-03-my-abilities",
        intro = listOf("بگو چه کارهایی را می‌توانی انجام بدهی و چه کارهایی را نمی‌توانی؛ با can و cannot.", "به زبان خیلی ساده، Ability یعنی توانایی و Abilities یعنی توانایی‌ها.", "کلمه can یعنی می‌توانم و cannot یعنی نمی‌توانم."),
        ideas = listOf(SimpleIdea("ساختن جمله: I can swim یعنی من می‌توانم شنا کنم.", "تصور کن دوستت از تو می‌پرسد آیا شنا بلدی؟ تو می‌گویی بله، می‌توانم شنا کنم.", 0), SimpleIdea("جواب کوتاه سؤال can دو تا است: Yes, I can یعنی بله، می‌توانم.", "مثال: He can swim یعنی او می‌تواند شنا کند. She can cook یعنی او می‌تواند آشپزی کند.", 1), SimpleIdea("اشتباه اول: گفتن I can to swim به جای I can swim. بعد از can هرگز to نمی‌آید.", "درستش این است: I can swim یعنی من می‌توانم شنا کنم.", 2), SimpleIdea("حالا از دوستت بپرس: Can you cook یعنی آیا تو می‌توانی آشپزی کنی؟", "بعد همین سؤال را درباره برادرت جواب بده؛ برادرت مثل he است ولی can باز هم یکی می‌ماند: He can swim.", 3)),
        workedTitle = "مثال گام‌به‌گام: جمله I can to cook را درست کن.",
        worked = listOf("قدم اول: کلمه can را پیدا کن؛ بعد از can باید فعل ساده بیاید.", "قدم دوم: کلمه to اضافه است؛ آن را بردار.", "قدم سوم: فعل cook یعنی آشپزی کردن ساده می‌ماند.", "قدم چهارم: جمله درست: I can cook یعنی من می‌توانم آشپزی کنم.", "جواب: I can cook"),
        remember = listOf("بعد از can همیشه فعل ساده می‌آید: I can swim یعنی من می‌توانم شنا کنم؛ نه to و نه ing.", "کلمه can برای همه فاعل‌ها یکی است و هیچ‌وقت s نمی‌گیرد: He can swim یعنی او می‌تواند شنا کند.", "سؤال با can یعنی can اول جمله بیاید: Can you swim یعنی آیا تو می‌توانی شنا کنی؟"),
        mistake = "اضافه کردن to بعد از can رایج‌ترین اشتباه این درس است؛ بعد از can هرگز to نمی‌آید.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "توانایی یعنی چی؟"), SimpleBox("گام ۲ — سؤال و جواب با can", "بلدی یا نه؟"), SimpleBox("گام ۳", "اشتباه‌های رایج و نکته‌های کتاب"), SimpleBox("گام ۴ — تمرین با هم", "توانایی‌های من و دوستم")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام جمله درست است؟", "", "I can swim.", listOf("I can swim.", "He cans cook.", "She can to draw.", "I can swimming.")), SimpleRecall("جمله I can to cook را درست کن.", "", "I can cook", listOf()), SimpleRecall("به سؤال Can you ride a bike یعنی آیا تو می‌توانی دوچرخه‌سواری کنی؟ جواب منفی کوتاه بده.", "", "No, I can't", listOf()))
    )
    private fun l13() = SimpleLessonLayer(
        lessonId = "mid8-english-04-my-health",
        intro = listOf("درد و بیماری را به انگلیسی بگو و نصیحت should را یاد بگیر: باید استراحت کنی، باید به دکتر بروی.", "به زبان خیلی ساده، Health یعنی سلامت و My Health یعنی سلامت من.", "کلمه‌های درد این درس: headache یعنی سردرد، toothache یعنی دندان‌درد، stomachache یعنی دل‌درد، fever یعنی تب، cough یعنی سرفه، cold یعنی سرماخوردگی، sore throat یعنی گلودرد."),
        ideas = listOf(SimpleIdea("سؤال مهم این درس: What's the matter یعنی چه مشکلی داری؟", "تصور کن سرت درد می‌کند و معلمت از تو می‌پرسد چه‌ات شده است؛ تو می‌گویی I have a headache یعنی سردرد دارم.", 0), SimpleIdea("نصیحت‌های مهم این درس: You should rest یعنی تو باید استراحت کنی.", "You should see a doctor یعنی تو باید به دکتر بروی.", 1), SimpleIdea("اشتباه اول: گفتن I have headache بدون a. در انگلیسی قبل از درد a می‌آید: I have a headache یعنی سردرد دارم.", "مثلاً اگر کسی تب دارد، نصیحتش You should rest است، نه You should play football. پس اول مشکل را خوب بخوان، بعد نصیحت را انتخاب کن.", 2), SimpleIdea("یک گفت‌وگوی دیگر: بیمار می‌گوید I have a fever یعنی تب دارم.", "تمرین کوتاه خودت: فرض کن سرت درد می‌کند؛ یک گفت‌وگوی کوتاه بنویس: اول What's the matter را بنویس، بعد جواب I have a headache را بنویس، بعد دو نصیحت با should بنویس.", 3)),
        workedTitle = "مثال گام‌به‌گام: به سؤال What's the matter یعنی چه‌ات شده است؟ برای دندان‌درد جواب بده.",
        worked = listOf("قدم اول: جواب با I have شروع می‌شود؛ یعنی من دارم.", "قدم دوم: قبل از درد a می‌گذاریم؛ یعنی یک.", "قدم سوم: درد دندان toothache یعنی دندان‌درد است.", "قدم چهارم: جمله کامل: I have a toothache یعنی دندان‌درد دارم.", "جواب: I have a toothache"),
        remember = listOf("درد با I have a شروع می‌شود: I have a headache یعنی سردرد دارم؛ a را جا نینداز.", "نصیحت با should و فعل ساده ساخته می‌شود: You should rest یعنی تو باید استراحت کنی؛ بعد از should هرگز to نمی‌آید.", "نباید یعنی shouldn't: You shouldn't go to school یعنی تو نباید به مدرسه بروی."),
        mistake = "جا انداختن a رایج‌ترین اشتباه این درس است؛ همیشه قبل از درد a بگذار.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "سلامت من یعنی چی؟"), SimpleBox("گام ۲ — نصیحت با should", "باید این کار را بکنی"), SimpleBox("گام ۳", "اشتباه‌های رایج و نکته‌های کتاب"), SimpleBox("گام ۴ — تمرین با هم", "دکتر و بیمار")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام جمله درست است؟", "", "I have a headache.", listOf()), SimpleRecall("به سؤال What's the matter یعنی چه‌ات شده است؟ برای دندان‌درد جواب بده.", "", "I have a toothache", listOf()), SimpleRecall("جمله You should to see a doctor را درست کن.", "", "You should see a doctor", listOf()))
    )
    private fun l14() = SimpleLessonLayer(
        lessonId = "mid8-english-05-my-city",
        intro = listOf("جاهای شهر را به انگلیسی بگو و بگو هر جا کجاست؛ با next to و across from و between.", "به زبان خیلی ساده، City یعنی شهر و My City یعنی شهر من.", "سؤال مهم این درس: Where is the bank یعنی بانک کجاست؟"),
        ideas = listOf(SimpleIdea("جواب با حرف اضافه مکان کامل می‌شود: It is next to the park یعنی آن کنار پارک است.", "تصور کن یک دوست از تو می‌پرسد بانک کجاست و تو می‌گویی کنار پارک است؛ همین گفت‌وگوی ساده، موضوع این درس است.", 0), SimpleIdea("next to یعنی کنار: The bank is next to the park یعنی بانک کنار پارک است.", "بعد از between همیشه دو چیز می‌آید؛ چون بین یعنی وسط دو چیز.", 1), SimpleIdea("اشتباه اول: قاطی کردن next to و near. کلمه next to یعنی دقیقاً کنار و چسبیده؛ ولی near یعنی نزدیک ولی کمی فاصله دارد.", "در انگلیسی قبل از اسم مکان‌های مشخص the می‌آید: next to the park یعنی کنار پارک.", 2), SimpleIdea("حالا با نقشه جمله بساز: The school is next to the park یعنی مدرسه کنار پارک است.", "The bank is across from the park یعنی بانک روبه‌روی پارک است.", 3)),
        workedTitle = "مثال گام‌به‌گام: بانک کنار پارک است. این جمله را به انگلیسی بنویس.",
        worked = listOf("قدم اول: فاعل the bank یعنی بانک است.", "قدم دوم: فعل is یعنی است را بگذار.", "قدم سوم: حرف اضافه مکان next to یعنی کنار را بگذار.", "قدم چهارم: مکان the park یعنی پارک را اضافه کن.", "قدم پنجم: جمله کامل: The bank is next to the park یعنی بانک کنار پارک است.", "جواب: The bank is next to the park"),
        remember = listOf("سؤال جای چیزها با Where is شروع می‌شود: Where is the bank یعنی بانک کجاست؟", "کنار یعنی next to، روبه‌رو یعنی across from، بین یعنی between؛ between همیشه دو چیز می‌خواهد.", "قبل از اسم مکان مشخص the می‌آید: next to the park یعنی کنار پارک؛ the را جا نینداز."),
        mistake = "جا انداختن the قبل از park رایج‌ترین اشتباه این درس است؛ همیشه بگو the park.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "شهر من یعنی چی؟"), SimpleBox("گام ۲", "جای هر چیز کجاست؟ حرف‌های اضافه مکان"), SimpleBox("گام ۳", "اشتباه‌های رایج و نکته‌های کتاب"), SimpleBox("گام ۴ — تمرین با هم", "نقشه شهر خودت را بکش")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کتابخانه بین پارک و بانک است. کدام جمله درست است؟", "", "The library is between the park and the bank.", listOf()), SimpleRecall("بانک کنار پارک است. این جمله را به انگلیسی بنویس.", "", "The bank is next to the park", listOf()), SimpleRecall("کتابخانه بین پارک و بانک است. این جمله را به انگلیسی بنویس.", "", "The library is between the park and the bank", listOf()))
    )
    private fun l15() = SimpleLessonLayer(
        lessonId = "mid8-english-06-my-village",
        intro = listOf("بگو در روستای تو چه چیزهایی هست؛ با There is برای یکی و There are برای چندتا.", "به زبان خیلی ساده، Village یعنی روستا و My Village یعنی روستای من.", "جاهای روستا: farm یعنی مزرعه، garden یعنی باغ، river یعنی رودخانه، mountain یعنی کوه، field یعنی زمین کشاورزی، forest یعنی جنگل، road یعنی جاده."),
        ideas = listOf(SimpleIdea("جمله مهم این درس با There is و There are ساخته می‌شود.", "تصور کن داری به یک دوست شهری می‌گویی در روستای ما یک رودخانه هست و گاو و گوسفند داریم؛ همین حرف زدن ساده، موضوع این درس است.", 0), SimpleIdea("یکی: There is a cow on the farm یعنی در مزرعه یک گاو هست.", "کلمه a یعنی یک و on the farm یعنی در مزرعه.", 1), SimpleIdea("اشتباه اول: گفتن There is many trees به جای There are many trees. کلمه many یعنی خیلی و زیاد و با چیزهای چندتا می‌آید.", "جمله We grow wheat یعنی ما گندم می‌کاریم.", 2), SimpleIdea("قدم سوم: یک جمله درباره پدرت بنویس: My father is a farmer یعنی پدرم کشاورز است.", "بعد همین سؤال را درباره درخت بپرس: Are there any trees in your village یعنی آیا در روستای تو درختی هست؟", 3)),
        workedTitle = "مثال گام‌به‌گام: در روستای ما درخت‌های زیادی هست. این جمله را به انگلیسی بنویس.",
        worked = listOf("قدم اول: چیز چندتا است؛ پس There are می‌آید.", "قدم دوم: کلمه many یعنی خیلی و زیاد را بگذار.", "قدم سوم: درخت‌ها trees یعنی درخت‌ها است.", "قدم چهارم: مکان in our village یعنی در روستای ما را اضافه کن.", "قدم پنجم: جمله کامل: There are many trees in our village یعنی در روستای ما درخت‌های زیادی هست.", "جواب: There are many trees in our village"),
        remember = listOf("یک چیز یعنی There is: There is a river یعنی یک رودخانه هست؛ چند چیز یعنی There are: There are many trees یعنی درخت‌های زیادی هست.", "کلمه a با is می‌آید و کلمه many با are می‌آید؛ اول بشمار، بعد is یا are را انتخاب کن.", "کلمه sheep یعنی گوسفند هم برای یکی است و هم برای چندتا؛ شکلش هیچ‌وقت عوض نمی‌شود."),
        mistake = "گفتن There is many trees رایج‌ترین اشتباه این درس است؛ many همیشه با are می‌آید.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "روستای من یعنی چی؟"), SimpleBox("گام ۲ — There is و There are", "یکی و چندتا"), SimpleBox("گام ۳", "اشتباه‌های رایج و نکته‌های کتاب"), SimpleBox("گام ۴ — تمرین با هم", "روستای من را توصیف کن")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام جمله درست است؟", "", "There are many sheep in the field.", listOf()), SimpleRecall("در روستای ما درخت‌های زیادی هست. این جمله را به انگلیسی بنویس.", "", "There are many trees in our village", listOf()), SimpleRecall("به سؤال Is there a school in your village یعنی آیا در روستای تو مدرسه‌ای هست؟ جواب مثبت کوتاه بده.", "", "Yes, there is", listOf()))
    )
    private fun l16() = SimpleLessonLayer(
        lessonId = "mid8-english-07-my-hobbies",
        intro = listOf("بگو سرگرمی تو چیست و چه کاری را دوست داری؛ با like و فعل ing.", "به زبان خیلی ساده، Hobby یعنی سرگرمی و Hobbies یعنی سرگرمی‌ها.", "سؤال مهم این درس: What is your hobby یعنی سرگرمی تو چیست؟"),
        ideas = listOf(SimpleIdea("جمله دوست داشتن: I like swimming یعنی من شنا کردن را دوست دارم.", "تصور کن دوستت از تو می‌پرسد سرگرمی تو چیست و تو می‌گویی سرگرمی من کتاب خواندن است؛ همین گفت‌وگوی ساده، موضوع این درس است.", 0), SimpleIdea("سؤال کردن: What do you like doing یعنی تو دوست داری چه کاری انجام بدهی؟", "یا No, I don't یعنی نه، دوست ندارم.", 1), SimpleIdea("اشتباه اول: گفتن I like swim به جای I like swimming. بعد از like همیشه فعل با ing می‌آید.", "درستش این است: I like swimming یعنی من شنا کردن را دوست دارم.", 2), SimpleIdea("قدم سوم: سرگرمی‌ات را در یک جمله بگو: My hobby is reading یعنی سرگرمی من کتاب خواندن است.", "قدم چهارم: از دوستت بپرس: What is your hobby یعنی سرگرمی تو چیست؟", 3)),
        workedTitle = "مثال گام‌به‌گام: جمله I like swim را درست کن.",
        worked = listOf("قدم اول: کلمه like را پیدا کن؛ بعد از like باید فعل با ing بیاید.", "قدم دوم: فعل swim یعنی شنا کردن است.", "قدم سوم: به swim حرف ing اضافه کن؛ چون swim کوتاه است، حرف m دو بار نوشته می‌شود: swimming.", "قدم چهارم: جمله درست: I like swimming یعنی من شنا کردن را دوست دارم.", "جواب: I like swimming"),
        remember = listOf("بعد از like یعنی دوست داشتن، فعل با ing می‌آید: I like swimming یعنی من شنا کردن را دوست دارم.", "سرگرمی را هم با ing می‌گوییم: My hobby is reading یعنی سرگرمی من کتاب خواندن است.", "بعد از can فعل ساده می‌آید و بعد از like فعل با ing می‌آید؛ این فرق را قاطی نکن."),
        mistake = "نوشتن فعل ساده بعد از like رایج‌ترین اشتباه این درس است؛ بعد از like همیشه ing می‌آید.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "سرگرمی یعنی چی؟"), SimpleBox("گام ۲ — دوست داشتن با like", "فعل ing می‌گیرد"), SimpleBox("گام ۳", "اشتباه‌های رایج و نکته‌های کتاب"), SimpleBox("گام ۴ — تمرین با هم", "سرگرمی‌های من و دوستم")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام جمله درست است؟", "", "My hobby is reading.", listOf()), SimpleRecall("جمله I like swim را درست کن.", "", "I like swimming", listOf()), SimpleRecall("به سؤال What is your hobby یعنی سرگرمی تو چیست؟ برای کتاب خواندن جواب بده.", "", "My hobby is reading", listOf()))
    )
    private fun l17() = SimpleLessonLayer(
        lessonId = "mid8-practice-14-english-01-02",
        intro = listOf("تمرین‌های پایان درس ۱ و ۲ کتاب Prospect 2 (پروسپکت ۲): کشور و ملیت و روزهای هفته را با جمله‌های کتاب تمرین کن.", "به زبان خیلی ساده، «Nationality» (ملیت) یعنی اهل کجایی؟", "جمله «Where are you from?» (اهل کجایی؟) یعنی از کجا هستی؟"),
        ideas = listOf(SimpleIdea("راه ساختن ملیت از کشور: معمولاً به آخر کشور «ian» (ایَن) یا «ese» (ایز) اضافه می‌شود.", "«Iran» (ایران) یعنی ایران، «Iranian» (ایرانی) یعنی ایرانی.", 0), SimpleIdea("کارهای هر روز: «go to school» (به مدرسه رفتن)، «study English» (انگلیسی خواندن)، «play football» (فوتبال بازی کردن)، «watch TV» (تلویزیون تماشا کردن)، «read a book» (کتاب خواندن).", "مثلاً شنبه به مدرسه می‌روی و جمعه فوتبال بازی می‌کنی.", 1)),
        workedTitle = "مثال گام‌به‌گام: جمله «What is your nationality?» (ملیت تو چیست؟) را جواب بده؛ تو ایرانی هستی.",
        worked = listOf("۱. سؤال را ترجمه می‌کنیم: «What is your nationality?» یعنی ملیت تو چیست؟", "۲. ملیت ما ایرانی است؛ به انگلیسی «Iranian» یعنی ایرانی.", "۳. جمله جواب را می‌سازیم: «I am Iranian.» یعنی من ایرانی هستم.", "۴. جواب نهایی: I am Iranian. (من ایرانی هستم.)", "جواب: I am Iranian. (من ایرانی هستم.)"),
        remember = listOf("Where are you from? یعنی اهل کجایی؟", "قبل از روز هفته «on» می‌آید: on Saturday یعنی در شنبه.", "هر کلمه انگلیسی را اول با ترجمه فارسی‌اش یاد بگیر، بعد در جمله بگذار."),
        mistake = "کشور را به‌جای ملیت گفتن. وقتی می‌پرسند «What is your nationality?» (ملیت تو چیست؟) باید بگویی «I am Iranian.» (من ایرانی هستم.) نه «I am Iran.»؛ «Iran» (ایران) کشور است و «Iranian» (ایرانی) ملیت است.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "ملیت (Nationality) یعنی چی؟"), SimpleBox("گام ۲ — هفته من (My Week)", "روزهای هفته و کارهای هر روز"), SimpleBox("گام ۳ — تمرین‌های درس ۱ و ۲", "جای خالی را پر کن و جمله بساز"), SimpleBox("گام ۴", "کارگاه دست‌به‌قلم + آنچه در امتحان نمی‌آید")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام گزینه یعنی «من اهل چین هستم»؟", "", "I am Chinese. (من چینی هستم.)", listOf()), SimpleRecall("جمله «What is your nationality?» (ملیت تو چیست؟) را جواب بده؛ تو ایرانی هستی.", "", "I am Iranian. (من ایرانی هستم.)", listOf()), SimpleRecall("جمله «I ___ to school on Monday.» (دوشنبه به مدرسه ___.) را با فعل درست کامل کن.", "", "I go to school on Monday. (دوشنبه به مدرسه می‌روم.)", listOf()), SimpleRecall("«سنین ملیتین نه‌دیر؟» یعنی چه؟", "", "ملیت تو چیست؟ جواب: «من ایرانلی‌یام» یعنی من ایرانی هستم", listOf()))
    )
    private fun l18() = SimpleLessonLayer(
        lessonId = "mid8-practice-15-english-03-04",
        intro = listOf("تمرین‌های پایان درس ۳ و ۴ کتاب Prospect 2 (پروسپکت ۲): با can (می‌توانم) و cannot (نمی‌توانم) توانایی بگو و وقتی مریض شدی دردت را بگو.", "به زبان خیلی ساده، «can» (می‌توانم) یعنی توانایی دارم؛ «cannot» (نمی‌توانم) یعنی توانایی ندارم.", "قانون طلایی: بعد از «can» و «cannot» فعل ساده می‌آید؛ بدون «s» و بدون «ing»."),
        ideas = listOf(SimpleIdea("سؤال با «can»: «Can you swim?» (می‌توانی شنا کنی؟) یعنی می‌توانی شنا کنی؟", "مثال: «I can swim.» (من می‌توانم شنا کنم.) یعنی شنا بلدم.", 0), SimpleIdea("به زبان خیلی ساده، دردها به انگلیسی این‌ها هستند: «headache» (سردرد)، «toothache» (دندان‌درد)، «stomachache» (دل‌درد)، «fever» (تب)، «cold» (سرماخوردگی)، «cough» (سرفه).", "مثل وقتی مادرت می‌گوید باید استراحت کنی.", 1)),
        workedTitle = "مثال گام‌به‌گام: جمله «She ___ (can) cook.» (او ___ آشپزی کند.) را کامل کن؛ او آشپزی بلد است.",
        worked = listOf("۱. جمله را کامل می‌خوانیم: او آشپزی بلد است؛ پس توانایی دارد.", "۲. توانایی یعنی «can»؛ پس جای خالی «can» است.", "۳. بعد از «can» فعل ساده می‌آید: «cook» یعنی آشپزی کردن.", "۴. جواب نهایی: She can cook. (او می‌تواند آشپزی کند.)", "جواب: She can cook. (او می‌تواند آشپزی کند.)"),
        remember = listOf("can یعنی می‌توانم و cannot یعنی نمی‌توانم؛ بعد از آن‌ها فعل ساده می‌آید.", "I have a headache. یعنی سردرد دارم؛ قبل از درد «a» می‌آید.", "You should rest. یعنی باید استراحت کنی؛ should یعنی باید."),
        mistake = "بعد از «can» به فعل «s» اضافه کردن. «He can swim.» (او می‌تواند شنا کند.) درست است و «He can swims.» غلط است؛ چون بعد از «can» همیشه فعل ساده می‌آید.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "can (می‌توانم) و cannot (نمی‌توانم) یعنی چی؟"), SimpleBox("گام ۲ — سلامت من (My Health)", "وقتی مریض شدی چه بگویی؟"), SimpleBox("گام ۳ — تمرین‌های درس ۳ و ۴", "جای خالی را پر کن و گفت‌وگو بساز"), SimpleBox("گام ۴", "کارگاه دست‌به‌قلم + آنچه در امتحان نمی‌آید")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام گزینه یعنی «من می‌توانم شنا کنم»؟", "", "I can swim. (من می‌توانم شنا کنم.)", listOf()), SimpleRecall("جمله «She ___ (can) cook.» (او ___ آشپزی کند.) را کامل کن؛ او آشپزی بلد است.", "", "She can cook. (او می‌تواند آشپزی کند.)", listOf()), SimpleRecall("گفت‌وگو را کامل کن: «What is the matter?» (چه شده است؟) «I have a ___.» (___ دارم.) بیمار تب دارد.", "", "I have a fever. (تب دارم.)", listOf()), SimpleRecall("«cannot» یعنی چه؟", "", "«can» (می‌توانم) به‌علاوه «not» (نه)", listOf()))
    )
    private fun l19() = SimpleLessonLayer(
        lessonId = "mid9-english-01-personality",
        intro = listOf("Personality یعنی شخصیت؛ این درس درباره این است که آدم‌ها چه شخصیتی دارند و چطور آن را به انگلیسی بگوییم.", "«Personality» یک اسم است و یعنی «شخصیت».", "فعل «be» (بودن) برای «I» می‌شود «am» (هستم)، برای «He» و «She» و «It» می‌شود «is» (است)، برای «You» و «We» و «They» می‌شود «are» (هستید و هستند)."),
        ideas = listOf(SimpleIdea("مثال روزمره: «My friend is honest» یعنی «دوستم صادق است».", "تصور کن دوستت را توصیف می‌کنی: «او مهربان است»؛ این جمله، شخصیت دوستت را می‌گوید.", 0), SimpleIdea("صفت‌های شخصیت را دوتایی یاد بگیر؛ هر صفت یک متضاد دارد؛ متضاد یعنی برعکس.", "«Brave» (شجاع) برعکس «Coward» (ترسو) است؛ ولی در این درس، متضاد «Brave» را «Shy» نمی‌گوییم؛ «Shy» یعنی خجالتی و برعکس «Sociable» (اجتماعی) است.", 1), SimpleIdea("به زبان خیلی ساده، «زمان حال ساده» یعنی کاری که همیشه یا معمولاً انجام می‌شود.", "به انگلیسی به آن «Simple Present Tense» می‌گویند؛ «Simple» یعنی ساده، «Present» یعنی حال، «Tense» یعنی زمان.", 2), SimpleIdea("مرحله اول: یک صفت انتخاب کن.", "«They are funny» یعنی «آن‌ها خنده‌دار هستند».", 3)),
        workedTitle = "مثال گام‌به‌گام: سوال تشریحی و تستی: جمله «My friend is honest» را ترجمه کن و بگو «honest» چه نوع کلمه‌ای است.",
        worked = listOf("۱. «My friend» یعنی دوستم، «is» یعنی است، «honest» یعنی صادق.", "۲. ترجمه کامل: «دوستم صادق است».", "۳. «Honest» صفت است؛ یعنی شخصیت دوستم را توصیف می‌کند؛ بعد از فعل «be» آمده است.", "۴. پس جواب: «دوستم صادق است» و «honest» صفت شخصیت است.", "جواب: «دوستم صادق است»؛ «honest» صفت است"),
        remember = listOf("Personality یعنی شخصیت؛ با صفت و فعل بودن توصیفش می‌کنیم؛ «He is brave» یعنی او شجاع است.", "قاعده دو بخش اصلی درس: صفت را با متضادش یاد بگیر؛ Kind مهربان برعکس Rude بی‌ادب است و Hard-working پرتلاش برعکس Lazy تنبل است.", "در زمان حال ساده، برای He و She و It به آخر فعل s اضافه می‌کنیم؛ «He likes» یعنی او دوست دارد و «I like» یعنی من دوست دارم."),
        mistake = "«honest» را با «honesty» قاطی نکن؛ «honest» یعنی صادق (صفت) و «honesty» یعنی صداقت (اسم).",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱", "به زبان خیلی ساده"), SimpleBox("گام ۲ — صفت‌های شخصیت", "جدول کامل با متضادها"), SimpleBox("گام ۳ — زمان حال ساده", "«He is» و «She likes»"), SimpleBox("گام ۴ — تمرین دست‌به‌قلم", "خودت را به انگلیسی توصیف کن")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام جمله درست است؟", "", "He likes football", listOf()), SimpleRecall("سوال تشریحی و تستی: جمله «My friend is honest» را ترجمه کن و بگو «honest» چه نوع کلمه‌ای است.", "", "«دوستم صادق است»؛ «honest» صفت است", listOf()), SimpleRecall("به سؤال «What is he like?» چه جوابی بدهیم و چرا؟", "", "«He is kind» یعنی او مهربان است", listOf()), SimpleRecall("«He is brave» یعنی چه؟", "", "او شجاع است", listOf()), SimpleRecall("«He likes» یعنی چه؟", "", "او دوست دارد و «I like» یعنی من دوست دارم", listOf()), SimpleRecall("«Person» یعنی چه؟", "", "«آدم و شخص» و «Personality» یعنی «شخصیت آن آدم»", listOf()))
    )
    private fun l20() = SimpleLessonLayer(
        lessonId = "mid9-english-02-travel",
        intro = listOf("Travel یعنی سفر؛ این درس درباره سفر کردن، بلیط، هتل و گذشته ساده است.", "«Travel» هم اسم است و هم فعل؛ «I like travel» یعنی «من سفر را دوست دارم» (اسم) و «I travel» یعنی «من سفر می‌کنم» (فعل).", "جمله سفر با گذشته ساده ساخته می‌شود؛ «I traveled» یعنی «من سفر کردم»."),
        ideas = listOf(SimpleIdea("مثال روزمره: «I bought a ticket» یعنی «من یک بلیط خریدم».", "تصور کن داری چمدانت را می‌بندی و به یک شهر دیگر می‌روی؛ آن رفتن، «Travel» است.", 0), SimpleIdea("به زبان خیلی ساده، «گذشته ساده» یعنی کاری که در گذشته تمام شده است.", "به انگلیسی به آن «Simple Past Tense» می‌گویند؛ «Simple» یعنی ساده، «Past» یعنی گذشته، «Tense» یعنی زمان.", 1), SimpleIdea("بعضی فعل‌ها با «ed» گذشته نمی‌شوند؛ به آن‌ها «فعل‌های بی‌قاعده» می‌گویند؛ یعنی قانونی ندارند و باید حفظشان کنی.", "به انگلیسی به آن‌ها «Irregular Verbs» می‌گویند؛ «Irregular» یعنی بی‌قاعده، «Verbs» یعنی فعل‌ها.", 2), SimpleIdea("حالا خودت امتحان کن: «I traveled to Mashhad» یعنی «من به مشهد سفر کردم».", "«I stayed in a hotel» یعنی «من در یک هتل ماندم».", 3)),
        workedTitle = "مثال گام‌به‌گام: سوال تشریحی و تستی: جمله «I went to Tehran» را ترجمه کن و بگو «went» گذشته کدام فعل است.",
        worked = listOf("۱. «I» یعنی من، «went» یعنی رفت، «to» یعنی به، «Tehran» یعنی تهران.", "۲. ترجمه کامل: «من به تهران رفتم».", "۳. «Went» گذشته فعل «Go» (رفتن) است؛ «Go» بی‌قاعده است و گذشته‌اش با «ed» ساخته نمی‌شود.", "۴. پس جواب: «من به تهران رفتم» و «went» گذشته «Go» است.", "جواب: «من به تهران رفتم»؛ «went» گذشته «Go» است"),
        remember = listOf("Travel یعنی سفر؛ Ticket یعنی بلیط، Passport یعنی گذرنامه، Suitcase یعنی چمدان و Hotel یعنی هتل.", "قاعده دو بخش اصلی درس: فعل باقاعده با ed گذشته می‌شود؛ Travel می‌شود Traveled یعنی سفر کرد؛ و گذشته ساده برای همه فاعل‌ها یکی است.", "فعل‌های بی‌قاعده را در جمله یاد بگیر؛ Go می‌شود Went یعنی رفت، See می‌شود Saw یعنی دید و Buy می‌شود Bought یعنی خرید."),
        mistake = "«Goed» غلط است؛ «Go» بی‌قاعده است و گذشته‌اش «Went» است؛ این را باید حفظ کنی.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱", "به زبان خیلی ساده"), SimpleBox("گام ۲ — گذشته ساده", "فعل‌های باقاعده با «ed»"), SimpleBox("گام ۳ — گذشته ساده", "فعل‌های بی‌قاعده را حفظ کن"), SimpleBox("گام ۴ — تمرین دست‌به‌قلم", "داستان سفرت را به انگلیسی بگو")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("گذشته فعل «Buy» (خریدن) کدام است؟", "", "Bought", listOf("Buyed", "Buying", "Bought", "Buys")), SimpleRecall("سوال تشریحی و تستی: جمله «I went to Tehran» را ترجمه کن و بگو «went» گذشته کدام فعل است.", "", "«من به تهران رفتم»؛ «went» گذشته «Go» است", listOf()), SimpleRecall("به سؤال «Where did you go?» چه جوابی بدهیم و فعل در جواب چه شکلی می‌شود؟", "", "«I went to Tehran» یعنی من به تهران رفتم", listOf()), SimpleRecall("«Traveller» یعنی چه؟", "", "«مسافر» و «Trip» یعنی «سفر کوتاه و گردش»", listOf()))
    )
    private fun l21() = SimpleLessonLayer(
        lessonId = "mid9-english-03-festivals",
        intro = listOf("جشن (festival) و مراسم (ceremony) یعنی چی؟", "به زبان خیلی ساده، «جشن» یعنی روزی که مردم دور هم جمع می‌شوند و خوشحال‌اند؛ به انگلیسی به آن می‌گوییم festival (فستیوال، جشنواره).", "کلمه festival (جشنواره) برای جشن‌های بزرگ و عمومی است: مثل جشن نوروز (Nowruz festival یعنی جشن نوروز) یا جشنواره فیلم (film festival یعنی جشنواره فیلم)."),
        ideas = listOf(SimpleIdea("کلمه ceremony (مراسم) برای برنامه‌های رسمی است: مثل مراسم آغاز سال تحصیلی (opening ceremony یعنی مراسم آغاز) یا مراسم فارغ‌التحصیلی (graduation ceremony یعنی مراسم فارغ‌التحصیلی).", "مثال: We celebrate Nowruz. (ما نوروز را جشن می‌گیریم.)", 0), SimpleIdea("کلمه‌های این درس را با جمله کامل یاد بگیر، نه تنها.", "جمله کامل یعنی کلمه در یک موقعیت واقعی نشسته است و معنایش روشن است.", 1), SimpleIdea("نکته گرامری این درس: برای حرف زدن درباره برنامه آینده، از going to استفاده می‌کنیم؛ یعنی «قصد دارم» یا «می‌خواهم».", "مثال: I am going to have a party. (من قرار است مهمانی بگیرم.) کلمه have یعنی داشتن و گرفتن؛ یعنی قرار است مهمانی بگیرم.", 2)),
        workedTitle = "مثال گام‌به‌گام: سوال تشریحی و تستی: جمله «من قرار است دوستم را به مهمانی تولدم دعوت کنم.» را به انگلیسی بنویس.",
        worked = listOf("۱. فاعل را پیدا کن: «من» یعنی I.", "۳. going to را بگذار: I am going to.", "۴. فعل را بگذار: «دعوت کنم» یعنی invite.", "۵. بقیه جمله: «دوستم» یعنی my friend و «به مهمانی تولدم» یعنی to my birthday party.", "۶. جمله کامل: I am going to invite my friend to my birthday party. (من قرار است دوستم را به مهمانی تولدم دعوت کنم.)", "جواب: I am going to invite my friend to my birthday party"),
        remember = listOf("قاعده دو بخش اصلی درس: جشنواره festival برای جشن بزرگ مردم است و مراسم ceremony برای برنامه رسمی با ترتیب است.", "ساختار going to: فاعل + am/is/are + going to + فعل؛ یعنی قرار است کاری را انجام بدهی.", "قانون am و is و are: با I می‌گوییم am، با he و she و it می‌گوییم is، با we و you و they می‌گوییم are."),
        mistake = "خیلی‌ها ceremony و party را قاطی می‌کنند. مراسم (ceremony) رسمی و با ترتیب است، مهمانی (party) خودمانی و برای شادی است.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱", "به زبان خیلی ساده"), SimpleBox("گام ۲", "کلمه‌های جشن و مراسم با مثال روزمره"), SimpleBox("گام ۳ — درباره برنامه آینده حرف زدن", "going to"), SimpleBox("گام ۴ — تمرین دست‌به‌قلم", "درباره جشن خودت حرف بزن")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام جمله درست است؟ (ترجمه: من قرار است نوروز را جشن بگیرم.)", "", "I am going to celebrate Nowruz.", listOf()), SimpleRecall("سوال تشریحی و تستی: جمله «من قرار است دوستم را به مهمانی تولدم دعوت کنم.» را به انگلیسی بنویس.", "", "I am going to invite my friend to my birthday party", listOf()), SimpleRecall("کدام کلمه درست است؟ «مراسم آغاز سال تحصیلی» ceremony است یا party؟ چرا؟", "", "ceremony", listOf()), SimpleRecall("«جشن» یعنی چه؟", "", "روزی که مردم دور هم جمع می‌شوند و خوشحال‌اند", listOf()))
    )
    private fun l22() = SimpleLessonLayer(
        lessonId = "mid9-english-04-services",
        intro = listOf("به زبان خیلی ساده، «خدمت» یعنی کاری که یک مکان یا یک آدم برای تو انجام می‌دهد؛ به انگلیسی به آن می‌گوییم service (سرویس، خدمت).", "کلمه post office (اداره پست) دو کلمه است: post یعنی پست و نامه، و office یعنی اداره؛ پس post office یعنی اداره پست.", "کلمه police station (کلانتری) هم دو کلمه است: police یعنی پلیس، و station یعنی ایستگاه و اداره؛ پس police station یعنی اداره پلیس."),
        ideas = listOf(SimpleIdea("کلمه help (کمک کردن) فعل است: I need help. یعنی «به کمک نیاز دارم.» و Can you help me? یعنی «می‌توانی به من کمک کنی؟»", "مثلاً بانک به تو خدمت بانکی می‌دهد، بیمارستان به تو خدمت درمانی می‌دهد، اداره پست نامه‌ات را می‌رساند.", 0), SimpleIdea("نکته مهم این درس: درخواست مؤدبانه.", "مثال: Can you help me, please? (می‌توانی به من کمک کنی، لطفاً؟) کلمه please یعنی لطفاً.", 1), SimpleIdea("برای پرسیدن جای یک مکان، می‌گویی: Where is the bank? (بانک کجاست؟) کلمه where یعنی کجا، و is یعنی است.", "مثال: Excuse me, where is the post office? (ببخشید، اداره پست کجاست؟) کلمه excuse me یعنی ببخشید.", 2), SimpleIdea("مرحله اول (سلام و درخواست): با Excuse me شروع کن، بعد Where is...?", "اگر جمله‌ها را درست گفتی، یعنی درس را گرفته‌ای.", 3)),
        workedTitle = "مثال گام‌به‌گام: سوال تشریحی و تستی: جمله «ببخشید، داروخانه کجاست؟» را به انگلیسی بنویس و یک جواب درست هم بده.",
        worked = listOf("۱. «ببخشید» یعنی Excuse me.", "۲. «کجاست؟» یعنی Where is...?", "۳. «داروخانه» یعنی the pharmacy.", "۴. سؤال کامل: Excuse me, where is the pharmacy? (ببخشید، داروخانه کجاست؟)", "۵. جواب: It is near the hospital. (نزدیک بیمارستان است.)", "جواب: Excuse me, where is the pharmacy? — It is near the hospital"),
        remember = listOf("قاعده دو بخش اصلی درس: هر مکان خدماتی یک کار دارد؛ بانک پول، بیمارستان درمان، پست نامه، داروخانه دارو.", "درخواست مؤدبانه: Can you...?", "آدرس پرسیدن: Where is...?"),
        mistake = "خیلی‌ها please را فراموش می‌کنند؛ بدون please جمله خشک و بی‌ادبانه می‌شود.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱", "به زبان خیلی ساده"), SimpleBox("گام ۲ — مؤدبانه کمک خواستن", "Can you help me؟"), SimpleBox("گام ۳ — آدرس پرسیدن و دادن", "Where is…؟"), SimpleBox("گام ۴ — تمرین دست‌به‌قلم", "یک گفت‌وگوی خدماتی کامل")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام جمله برای پرسیدن جای بانک درست است؟", "", "Where is the bank?", listOf()), SimpleRecall("سوال تشریحی و تستی: جمله «ببخشید، داروخانه کجاست؟» را به انگلیسی بنویس و یک جواب درست هم بده.", "", "Excuse me, where is the pharmacy? — It is near the hospital", listOf()), SimpleRecall("فرق Can you help me? و Can I help you? چیست؟", "", "Can you help me؟ یعنی کمک می‌خواهم؛ Can I help you؟ یعنی کمک پیشنهاد می‌دهم", listOf()), SimpleRecall("«خدمت» یعنی چه؟", "", "کاری که یک مکان یا یک آدم برای تو انجام می‌دهد", listOf()))
    )
    private fun l23() = SimpleLessonLayer(
        lessonId = "mid9-english-05-media",
        intro = listOf("به زبان خیلی ساده، «رسانه» یعنی چیزی که خبر و پیام را به مردم می‌رساند؛ به انگلیسی به آن می‌گوییم media (میدیا، رسانه‌ها).", "کلمه media جمع است؛ یعنی چند رسانه با هم.", "کلمه news (خبر) با اینکه در فارسی «خبرها» ترجمه می‌شود، در انگلیسی اسم غیرقابل‌شمارش است و همیشه با فعل مفرد می‌آید، نه فعل جمع؛ می‌گوییم The news is good. (خبر خوب است.) کلمه good یعنی خوب."),
        ideas = listOf(SimpleIdea("قانون طلایی این بخش: هر رسانه یک فعل درست دارد؛ فعل را قاطی نکن.", "تلویزیون و فیلم: watch. مثال: I watch TV every day. (من هر روز تلویزیون تماشا می‌کنم.) کلمه every day یعنی هر روز.", 1), SimpleIdea("برای گفتن نظرت درباره یک برنامه، از I like (دوست دارم) و I think (فکر می‌کنم) استفاده می‌کنی.", "مثال: I like sports programs. (من برنامه‌های ورزشی را دوست دارم.) کلمه sports یعنی ورزشی، و programs یعنی برنامه‌ها.", 2)),
        workedTitle = "مثال گام‌به‌گام: سوال تشریحی و تستی: جمله «ما در ماشین به رادیو گوش می‌دهیم.» را به انگلیسی بنویس.",
        worked = listOf("۲. فعل: «گوش می‌دهیم» یعنی listen؛ بعد از listen همیشه to می‌آید: listen to.", "۳. مفعول: «رادیو» یعنی the radio.", "۴. بقیه جمله: «در ماشین» یعنی in the car.", "۵. جمله کامل: We listen to the radio in the car. (ما در ماشین به رادیو گوش می‌دهیم.)", "جواب: We listen to the radio in the car"),
        remember = listOf("قاعده دو بخش اصلی درس: رسانه media چیزی است که خبر را می‌رساند؛ تلویزیون و رادیو و روزنامه و اینترنت همه رسانه‌اند.", "فعل درست هر رسانه: تلویزیون و فیلم را watch کن، روزنامه و مجله را read کن، رادیو را listen to کن.", "نظر دادن: I like یعنی دوست دارم و I think یعنی فکر می‌کنم؛ جالب interesting، خسته‌کننده boring، هیجان‌انگیز exciting."),
        mistake = "خیلی‌ها می‌گویند I watch a newspaper؛ این اشتباه است؛ روزنامه را می‌خوانند، نه تماشا می‌کنند.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱", "به زبان خیلی ساده"), SimpleBox("گام ۲ — چه رسانه‌ای، چه کاری", "watch و read و listen"), SimpleBox("گام ۳ — نظر دادن درباره برنامه‌ها", "I like و I think"), SimpleBox("گام ۴ — تمرین دست‌به‌قلم", "درباره رسانه مورد علاقه‌ات حرف بزن")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام جمله درست است؟", "", "My father reads a newspaper every morning.", listOf()), SimpleRecall("سوال تشریحی و تستی: جمله «ما در ماشین به رادیو گوش می‌دهیم.» را به انگلیسی بنویس.", "", "We listen to the radio in the car", listOf()), SimpleRecall("کدام جمله درست است؟ «من روزنامه تماشا می‌کنم.» یا «من روزنامه می‌خوانم.»؟ چرا؟", "", "I read a newspaper", listOf()), SimpleRecall("«رسانه» یعنی چه؟", "", "چیزی که خبر و پیام را به مردم می‌رساند", listOf()))
    )
    private fun l24() = SimpleLessonLayer(
        lessonId = "mid9-english-06-health",
        intro = listOf("سلامتی (health) و آسیب (injury) یعنی چی؟", "به زبان خیلی ساده، «سلامتی» یعنی بدن سالم و خوب کار کردن؛ به انگلیسی به آن می‌گوییم health (هلث، سلامتی).", "جمله «درد دارم» را دو جور می‌گوییم: I have a headache. (سردرد دارم.) یا My head hurts. (سرم درد می‌کند.) کلمه hurts یعنی درد می‌کند."),
        ideas = listOf(SimpleIdea("کلمه fever یعنی تب: I have a fever. (تب دارم.) کلمه cold یعنی سرماخوردگی: I have a cold. (سرما خورده‌ام.)", "«آسیب» یعنی جایی از بدن ضربه خورده یا درد می‌کند؛ به انگلیسی به آن می‌گوییم injury (اینجری، آسیب).", 0), SimpleIdea("جمله اول: I have a headache. (سردرد دارم.) ساختار: I have a + اسم درد.", "مثال: I have a toothache. (دندان‌درد دارم.) و I have a stomachache. (دل‌درد دارم.) و I have a fever. (تب دارم.) و I have a cold. (سرما خورده‌ام.)", 1), SimpleIdea("نکته گرامری این درس: برای توصیه کردن، از should استفاده می‌کنیم؛ یعنی «باید».", "مثال: You should see a doctor. (باید به دکتر مراجعه کنی.) کلمه see یعنی دیدن و مراجعه کردن.", 2), SimpleIdea("مرحله اول (پرسیدن حال): What is the matter? (چه مشکلی داری؟)", "هر عکس یک آسیب را نشان می‌دهد: مثلاً یک نفر پایش را گرفته است، یعنی پایش درد می‌کند.", 3)),
        workedTitle = "مثال گام‌به‌گام: سوال تشریحی و تستی: جمله «دندانم درد می‌کند. باید به دندان‌پزشک مراجعه کنم.» را به انگلیسی بنویس.",
        worked = listOf("۱. «دندانم درد می‌کند» یعنی My tooth hurts.", "۳. «به دندان‌پزشک مراجعه کنم» یعنی see a dentist.", "۴. جمله کامل اول: My tooth hurts. (دندانم درد می‌کند.)", "۵. جمله کامل دوم: I should see a dentist. (باید به دندان‌پزشک مراجعه کنم.)", "جواب: My tooth hurts. I should see a dentist"),
        remember = listOf("قاعده دو بخش اصلی درس: سلامتی health یعنی بدن سالم و آسیب injury یعنی جایی از بدن ضربه خورده یا درد می‌کند.", "درد گفتن: I have a headache یعنی سردرد دارم و My head hurts یعنی سرم درد می‌کند؛ ache را به آخر عضو بچسبان.", "توصیه کردن: You should + فعل ساده؛ یعنی باید؛ منفی‌اش You should not است و بعد از should فعل s نمی‌گیرد."),
        mistake = "خیلی‌ها می‌گویند I have headache بدون a؛ ولی a لازم است: I have a headache. و خیلی‌ها می‌گویند My head hurt؛ ولی hurts با s لازم است، چون فاعل مفرد است.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱", "به زبان خیلی ساده"), SimpleBox("گام ۲ — گفتن درد", "I have a headache و My head hurts"), SimpleBox("گام ۳ — توصیه کردن", "should و should not"), SimpleBox("گام ۴ — تمرین دست‌به‌قلم", "یک گفت‌وگوی دکتر و بیمار")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("دوستت می‌گوید What is the matter? و تو سردرد داری. کدام جواب درست است؟", "", "I have a headache.", listOf()), SimpleRecall("سوال تشریحی و تستی: جمله «دندانم درد می‌کند. باید به دندان‌پزشک مراجعه کنم.» را به انگلیسی بنویس.", "", "My tooth hurts. I should see a dentist", listOf()), SimpleRecall("کدام جمله درست است؟ I have headache یا I have a headache؟ چرا؟", "", "I have a headache", listOf()), SimpleRecall("«سلامتی» یعنی چه؟", "", "بدن سالم و خوب کار کردن", listOf()))
    )
    private fun l25() = SimpleLessonLayer(
        lessonId = "gen-practice-04-prospect3-festivals-services",
        intro = listOf("تمرین‌های گفت‌وگو با do و does از درس ۳ و سوال با wh و قیدهای تکرار از درس ۴؛ پایه‌ای که در Vision 1 و ۲ لازم داری.", "به زبان خیلی ساده، «جشن‌ها و مراسم‌ها» یعنی روزهایی که مردم دور هم جمع می‌شوند و جشن می‌گیرند؛ مثل نوروز و شب یلدا.", "گرامر این درس: حال ساده با do و does (انجام دادن) + صفت‌های ملکی (possessive adjectives)؛ یعنی my (مال من)، your (مال تو)، his (مال او، مذکر)، her (مال او، مؤنث)."),
        ideas = listOf(SimpleIdea("تمرین ۱ (Practice 1): سوال با Do و جواب کوتاه با do.", "حالا تمرین ۱ و تمرین ۲ کتاب را با هم کار می‌کنیم؛ یعنی بخش گفت‌وگو (Practice) درس ۳. در تمرین ۱، به مثال‌ها گوش بده و بعد با دوستت بپرس و جواب بده.", 1)),
        workedTitle = "مثال گام‌به‌گام: تمرین ۱ درس ۳: به این سوال‌ها جواب کوتاه بده: «Do you buy new clothes for the new year?» و «Do little children color the eggs?»",
        worked = listOf("۱. سوال اول: Do you buy new clothes for the new year? یعنی آیا برای سال جدید لباس جدید می‌خری؟", "۲. جواب اول: Yes, I do. (بله، می‌خرم.) چون سوال با Do شروع شده است، جواب کوتاه هم با do می‌آید.", "۳. سوال دوم: Do little children color the eggs? یعنی آیا بچه‌های کوچک تخم‌مرغ‌ها را رنگ می‌کنند؟", "۴. جواب دوم: Yes, they usually do. (بله، معمولا رنگ می‌کنند.)", "منبع: کتاب Prospect 3 (کتاب زبان نهم)، درس ۳.", "جواب: Yes, I do. و Yes, they usually do"),
        remember = listOf("سوال با Do یعنی جواب با do؛ سوال با Does یعنی جواب با does.", "قیدهای تکرار: always (همیشه)، usually (معمولا)، often (اغلب)، sometimes (بعضی وقت‌ها)، never (هرگز).", "صفت ملکی: my (مال من)، your (مال تو)، his (مال او)، her (مال او)."),
        mistake = "جواب دادن Yes, I does؛ بعد از I و you و we و they فعل کمکی do می‌آید نه does.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "درس ۳ درباره جشن‌ها و مراسم‌هاست"), SimpleBox("گام ۲ — تمرین ۱ و ۲ درس ۳", "با همکلاسی‌ات بپرس و جواب بده"), SimpleBox("گام ۳ — به زبان خیلی ساده", "درس ۴ درباره خدمات است"), SimpleBox("گام ۴ — کارگاه تمرین کتاب", "سوال و جواب درباره خدمات")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام جواب برای سوال «Does he recite the Holy Quran at the turn of the year?» درست است؟", "", "Yes, he does. (بله، قرائت می‌کند.)", listOf()), SimpleRecall("تمرین ۱ درس ۳: به این سوال‌ها جواب کوتاه بده: «Do you buy new clothes for the new year?» و «Do little children color the eggs?»", "", "Yes, I do. و Yes, they usually do", listOf()), SimpleRecall("تمرین درس ۴: به سوال «What time does it open?» جواب بده و بگو does چرا آمده است.", "", "It opens at 8 in the morning", listOf()), SimpleRecall("«جشن‌ها و مراسم‌ها» یعنی چه؟", "", "روزهایی که مردم دور هم جمع می‌شوند و جشن می‌گیرند", listOf()))
    )
    private fun l26() = SimpleLessonLayer(
        lessonId = "gen-practice-05-prospect3-health-injuries",
        intro = listOf("گذشته نامنظم، ضمایر مفعولی و مکالمه کمک خواستن؛ درسی که در امتحان نهایی نهم و در پایه‌های بالاتر هم لازم داری.", "به زبان خیلی ساده، «سلامتی و صدمات» یعنی اینکه بدن سالم باشد یا صدمه ببیند؛ مثلا دستت بشکند یا زانویت کبود شود.", "Health and Injuries یعنی سلامتی و صدمات."),
        ideas = listOf(SimpleIdea("گذشته نامنظم (Past Tense Irregular): فعل‌هایی که ed نمی‌گیرند و شکلشان عوض می‌شود.", "مثال: Did Mina have an accident? (آیا مینا تصادف کرد؟) در اینجا Did آمده است و فعل have به شکل ساده آمده است، نه had.", 1), SimpleIdea("ضمایر مفعولی (Object Pronouns): یعنی me (مرا)، you (تو را)، him (او را، مذکر)، her (او را، مؤنث)، it (آن را)، us (ما را)، them (آن‌ها را).", "مثال: Help me. (به من کمک کن.) Help him. (به او کمک کن.)", 2)),
        workedTitle = "مثال گام‌به‌گام: تمرین درس ۶: به سوال «Did Mina have an accident?» جواب بده و بگو چرا have به had تبدیل نشده است.",
        worked = listOf("۱. جواب: Yes, she did. (بله، کرد.)", "۲. در سوال گذشته با Did، فعل اصلی به شکل ساده برمی‌گردد؛ پس have می‌ماند و had نمی‌شود.", "۳. اگر سوال را به جمله خبری تبدیل کنیم، می‌شود: Mina had an accident. (مینا تصادف کرد.)", "۴. پس در سوال، Did نشانه گذشته است و در جمله خبری، had نشانه گذشته است؛ هر دو با هم نمی‌آیند.", "منبع: کتاب Prospect 3 (کتاب زبان نهم)، درس ۶.", "جواب: Yes, she did"),
        remember = listOf("گذشته نامنظم را باید حفظ کنی: have → had، break → broke، bleed → bled، hurt → hurt.", "بعد از Did همیشه فعل ساده می‌آید، نه گذشته: Did Mina have...؟", "ضمیر مفعولی بعد از فعل می‌آید: Help me. / Help him. / Help them."),
        mistake = "گفتن Did Mina had؛ بعد از Did هیچ‌وقت گذشته نمی‌آید؛ Did خودش نشانه گذشته است و فعل بعدش ساده می‌ماند.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "درس ۶ درباره سلامتی و صدمات است"), SimpleBox("گام ۲ — گرامر درس ۶", "گذشته نامنظم"), SimpleBox("گام ۳ — گرامر درس ۶", "ضمایر مفعولی"), SimpleBox("گام ۴ — کارگاه تمرین کتاب", "مکالمه کمک خواستن")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("گذشته فعل hurt چیست؟", "", "hurt (صدمه دید)", listOf()), SimpleRecall("تمرین درس ۶: به سوال «Did Mina have an accident?» جواب بده و بگو چرا have به had تبدیل نشده است.", "", "Yes, she did", listOf()), SimpleRecall("تمرین درس ۶: جمله «Help him.» را ترجمه کن و بگو him یعنی چه و چرا he نیامده است.", "", "به او کمک کن", listOf()), SimpleRecall("«سلامتی و صدمات» یعنی چه؟", "", "اینکه بدن سالم باشد یا صدمه ببیند", listOf()))
    )
    private fun l27() = SimpleLessonLayer(
        lessonId = "mid9-practice-17-english-01-personality",
        intro = listOf("تمرین‌های پایان درس ۱: صفت‌های شخصیت (Personality) را با متضادشان یاد بگیر و با زمان حال ساده (Present Simple) درباره خودت حرف بزن.", "به زبان خیلی ساده، Personality یعنی شخصیت؛ یعنی آدم چه جور آدمی است: مهربان است یا عصبانی، شجاع است یا ترسو، تنبل است یا فعال.", "تصور کن دو دوست داری: یکی همیشه به بقیه کمک می‌کند و با همه مهربان است؛ به او می‌گویند kind یعنی مهربان."),
        ideas = listOf(SimpleIdea("صفت‌های مهم این درس: kind یعنی مهربان، brave یعنی شجاع، hard-working یعنی پرتلاش، lazy یعنی تنبل، polite یعنی مؤدب، rude یعنی بی‌ادب، funny یعنی بامزه، serious یعنی جدی.", "هر صفت را با یک آدم واقعی که می‌شناسی وصل کن: مثلاً «دوستم علی brave است چون از تاریکی نمی‌ترسد»؛ این‌طوری صفت در ذهنت می‌ماند.", 0), SimpleIdea("به زبان خیلی ساده، زمان حال ساده (Present Simple) یعنی کاری که همیشه انجام می‌شود.", "تصور کن هر روز صبح ساعت هفت از خواب بیدار می‌شوی؛ این یک عادت است؛ به انگلیسی می‌گویی I get up at seven یعنی ساعت هفت بیدار می‌شوم.", 1), SimpleIdea("به زبان خیلی ساده، تمرین‌های پایان درس ۱ از تو می‌خواهند درباره خودت و دوستت حرف بزنی.", "مثال: I am hard-working یعنی من پرتلاشم. My friend is funny یعنی دوستم بامزه است.", 2), SimpleIdea("تمرین کوتاه خودت: به انگلیسی بگو «من مهربانم و دوستم شجاع است».", "این سه مرحله را برای هر جمله جدا انجام بده؛ یعنی اول صفت، بعد جمله، بعد چک کردن.", 3)),
        workedTitle = "مثال گام‌به‌گام: به انگلیسی بگو «او شجاع است» و متضاد شجاع را بنویس.",
        worked = listOf("۱. «شجاع» به انگلیسی brave است.", "۲. جمله «او شجاع است» می‌شود He is brave.", "۳. متضاد brave یعنی coward یعنی ترسو.", "۴. جواب: He is brave؛ متضاد brave، coward است.", "جواب: He is brave؛ متضاد coward است"),
        remember = listOf("Personality یعنی شخصیت؛ هر صفت را با متضادش یاد بگیر.", "زمان حال ساده: برای «او» (He و She) به آخر فعل s اضافه می‌شود.", "Do برای «من» و «تو» است، Does برای «او» است."),
        mistake = "صفت و متضادش را قاطی کردن؛ مثلاً rude را به‌جای polite گفتن؛ راه حل: همیشه جفت را با هم بگو؛ اگر یکی را گفتی، برعکسش را هم بگو تا قاطی نشوند.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "Personality (شخصیت) یعنی چی؟"), SimpleBox("گام ۲ — زمان حال ساده", "He is و She likes"), SimpleBox("گام ۳ — درباره خودت حرف بزن", "من چه جور آدمی‌ام؟"), SimpleBox("گام ۴", "کارگاه دست‌به‌قلم + جمع‌بندی")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("کدام جمله درست است؟", "", "He likes football. (او فوتبال را دوست دارد.)", listOf()), SimpleRecall("به انگلیسی بگو «او شجاع است» و متضاد شجاع را بنویس.", "", "He is brave؛ متضاد coward است", listOf()), SimpleRecall("جمله «She like books» درست است یا نه؟ درستش را بنویس.", "", "She likes books درست است", listOf()), SimpleRecall("«شخصیت» یعنی چه؟", "", "Personality", listOf()))
    )
    private fun l28() = SimpleLessonLayer(
        lessonId = "mid9-practice-18-english-06-health",
        intro = listOf("تمرین‌های پایان درس ۶: درد را بگو (I have a headache یعنی سرم درد می‌کند) و با should (باید) توصیه کن.", "به زبان خیلی ساده، Health یعنی سلامتی، Injuries یعنی آسیب‌ها؛ مثل زخم و شکستگی و درد.", "تصور کن صبح از خواب بیدار می‌شوی و سرت درد می‌کند؛ می‌خواهی به مادرت بگویی؛ به انگلیسی می‌گویی I have a headache یعنی سرم درد می‌کند."),
        ideas = listOf(SimpleIdea("به زبان خیلی ساده، Health یعنی سلامتی، Injuries یعنی آسیب‌ها.", "حالا تصور کن دندانت درد می‌کند؛ می‌گویی I have a toothache یعنی دنداندرد دارم.", 0), SimpleIdea("به زبان خیلی ساده، برای گفتن درد دو راه هست: اول، I have a headache یعنی سرم درد می‌کند؛ دوم، My head hurts یعنی سرم درد می‌کند.", "مثل اینکه بگویی «سردرد دارم» یا «سرم درد می‌کند»؛ هر دو یک معنی دارند.", 1), SimpleIdea("به زبان خیلی ساده، should یعنی باید؛ وقتی می‌خواهی به کسی توصیه کنی، should می‌گویی.", "تصور کن دوستت سرما خورده است؛ به او می‌گویی: «باید استراحت کنی»؛ به انگلیسی می‌شود You should rest. حالا تصور کن می‌خواهی بگویی: «نباید بستنی بخوری».", 2), SimpleIdea("تمرین کوتاه خودت: به انگلیسی بگو «سرم درد می‌کند؛ باید استراحت کنی».", "این سه مرحله را به ترتیب انجام بده؛ یعنی اول درد، بعد توصیه، بعد چک کردن؛ مثل دکتر که اول می‌پرسد چه‌ات شده، بعد توصیه می‌کند.", 3)),
        workedTitle = "مثال گام‌به‌گام: به انگلیسی بگو «دنداندرد دارم» و یک توصیه با should بنویس.",
        worked = listOf("۱. «دنداندرد» به انگلیسی toothache است.", "۲. جمله درد می‌شود: I have a toothache یعنی دنداندرد دارم.", "۳. توصیه: You should see a dentist یعنی باید دندان‌پزشک بروی.", "۴. جواب: I have a toothache. You should see a dentist.", "جواب: I have a toothache. You should see a dentist"),
        remember = listOf("درد را با I have a بگو: I have a headache یعنی سرم درد می‌کند.", "should یعنی باید، should not یعنی نباید؛ بعدش فعل ساده می‌آید.", "عضو را بگو و ache را اضافه کن: head + ache یعنی سردرد."),
        mistake = "عضو و درد را قاطی کردن؛ مثلاً به‌جای toothache بگویی headche؛ راه حل: اول عضو را جدا بگو، بعد ache را اضافه کن؛ اگر عضو را درست گفتی، درد هم درست می‌شود.",
        diagramTitle = "گام‌های این درس",
        diagram = listOf(SimpleBox("گام ۱ — به زبان خیلی ساده", "Health and Injuries یعنی چی؟"), SimpleBox("گام ۲", "درد را چطور بگویی؟ I have a headache"), SimpleBox("گام ۳", "توصیه کردن با should و should not"), SimpleBox("گام ۴", "کارگاه دست‌به‌قلم + جمع‌بندی")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("«سرم درد می‌کند» به انگلیسی چیست؟", "", "I have a headache. (سرم درد می‌کند.)", listOf()), SimpleRecall("به انگلیسی بگو «دنداندرد دارم» و یک توصیه با should بنویس.", "", "I have a toothache. You should see a dentist", listOf()), SimpleRecall("جمله «You should drinks water» درست است یا نه؟ درستش را بنویس.", "", "You should drink water درست است", listOf()), SimpleRecall("«صاغلیق» یعنی چه؟", "", "سلامتی", listOf()))
    )
}
