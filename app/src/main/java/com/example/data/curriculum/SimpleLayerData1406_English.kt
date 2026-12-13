package com.example.data.curriculum

// تولیدشده از tools/simple_layer/english.py با gen.py — دستی ویرایش نکن.
object SimpleLayerData1406_English {
    val ids: List<String> = listOf("en1406-00-paye-01-alphabet", "en1406-00-paye-02-phonics", "en1406-00-paye-03-grammar-terms", "en1406-00-paye-04-pronouns-be", "en1406-00-paye-05-have-articles-plural", "en1406-00-paye-06-simple-present", "en1406-00-paye-07-simple-past", "en1406-00-paye-08-questions", "en1406-00-paye-09-basic-vocab", "en10-01-saving-nature", "en10-02-wonders-of-creation", "en10-03-value-of-knowledge", "en10-04-traveling-the-world", "en11-01-understanding-people", "en11-02-healthy-lifestyle", "en11-03-art-and-culture", "en12-01-sense-of-appreciation", "en12-02-look-it-up", "en12-03-renewable-energy")

    fun get(id: String): SimpleLessonLayer? = when (id) {
        "en1406-00-paye-01-alphabet" -> l0()
        "en1406-00-paye-02-phonics" -> l1()
        "en1406-00-paye-03-grammar-terms" -> l2()
        "en1406-00-paye-04-pronouns-be" -> l3()
        "en1406-00-paye-05-have-articles-plural" -> l4()
        "en1406-00-paye-06-simple-present" -> l5()
        "en1406-00-paye-07-simple-past" -> l6()
        "en1406-00-paye-08-questions" -> l7()
        "en1406-00-paye-09-basic-vocab" -> l8()
        "en10-01-saving-nature" -> l9()
        "en10-02-wonders-of-creation" -> l10()
        "en10-03-value-of-knowledge" -> l11()
        "en10-04-traveling-the-world" -> l12()
        "en11-01-understanding-people" -> l13()
        "en11-02-healthy-lifestyle" -> l14()
        "en11-03-art-and-culture" -> l15()
        "en12-01-sense-of-appreciation" -> l16()
        "en12-02-look-it-up" -> l17()
        "en12-03-renewable-energy" -> l18()
        else -> null
    }

    private fun l0() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-01-alphabet",
        intro = listOf("انگلیسی ۲۶ حرف دارد.", "انگلیسی از چپ به راست نوشته می‌شود؛ برعکس فارسی.", "هر حرف یک شکل بزرگ و یک شکل کوچک دارد.", "«حرف صدادار» (vowel) یعنی حرفی که صدای «اَ، اِ، اُ، ای، او» می‌سازد."),
        ideas = listOf(SimpleIdea("حرف‌ها در نوشتهٔ چاپی به هم نمی‌چسبند.", "نوشتن انگلیسی را از سمت چپ کاغذ شروع کن؛ برعکس دفتر فارسی.", 1), SimpleIdea("«نام حرف» با «صدای حرف» فرق دارد.", "نام b «بی» است، ولی در book فقط «ب» صدا می‌دهد.", 2), SimpleIdea("وقتی یک صدادار بین دو بی‌صدا بیاید، مثل حرکت در فارسی کار می‌کند.", "cat = c «ک» + a + t «ت» = کَت (گربه).", 3), SimpleIdea("پنج حرف صدادار: a, e, i, o, u.", "شب پیش از خواب این پنج حرف را بلند بگو.", 4)),
        workedTitle = "مثال گام‌به‌گام: cat را بخوان",
        worked = listOf("از چپ شروع کن: c صدای «ک».", "a وسط است و صدای «اَ» کوتاه دارد.", "t صدای «ت».", "به هم بچسبان: کَت، یعنی گربه."),
        remember = listOf("از چپ به راست.", "صدادارها: a, e, i, o, u.", "حرف بزرگ اول جمله و اول اسم‌ها."),
        mistake = "نام حرف را جای صدایش نخوان: در book حرف b «ب» است، نه «بی».",
        diagramTitle = "خواندن cat",
        diagram = listOf(SimpleBox("c", "صدای «ک»"), SimpleBox("a", "صدادار؛ صدای کوتاه «اَ»"), SimpleBox("t", "صدای «ت»"), SimpleBox("cat", "کَت = گربه")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("انگلیسی چند حرف دارد؟", "", "۲۶ حرف", listOf()), SimpleRecall("صدادارها کدام‌اند؟", "", "a, e, i, o, u", listOf()), SimpleRecall("cat یعنی؟", "cat", "گربه", listOf("گربه", "کلاه", "تخت")))
    )
    private fun l1() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-02-phonics",
        intro = listOf("«تلفظ» (pronunciation) یعنی طرز درست گفتن کلمه.", "صدادار بین دو بی‌صدا معمولاً صدای کوتاه دارد.", "«e ساکت» آخر کلمه خوانده نمی‌شود ولی صدادار قبلی را بلند می‌کند."),
        ideas = listOf(SimpleIdea("در cat و bed و sit، صدادار وسط کوتاه است.", "bag یعنی کیف؛ bed یعنی تخت.", 1), SimpleIdea("e آخر کلمه، صدادار قبلی را بلند می‌کند؛ یعنی همان نام حرف.", "kit (کیت) ← kite (کایت، بادبادک).", 2), SimpleIdea("دو حرف کنار هم گاهی یک صدا می‌سازند: sh «ش»، ch «چ»، ph «ف».", "fish یعنی ماهی؛ chair یعنی صندلی؛ phone یعنی تلفن.", 3)),
        workedTitle = "مثال گام‌به‌گام: cap و cape",
        worked = listOf("cap: a بین دو بی‌صداست؛ کوتاه: کَپ.", "cape: آخرش e آمده.", "e خوانده نمی‌شود، ولی a را بلند می‌کند.", "cape = کِیپ (شنل)."),
        remember = listOf("صدادار بین دو بی‌صدا ← کوتاه.", "e آخر ← صدادار قبلی بلند.", "sh = ش، ch = چ، ph = ف."),
        mistake = "e آخر kite را نخوان؛ ساکت است.",
        diagramTitle = "e ساکت",
        diagram = listOf(SimpleBox("kit", "صدای کوتاه"), SimpleBox("+ e", "e خوانده نمی‌شود"), SimpleBox("kite", "i بلند می‌شود: کایت")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("sh چه صدایی دارد؟", "sh", "ش", listOf("ش", "چ", "ف")), SimpleRecall("ph چه صدایی دارد؟", "ph", "ف", listOf("پ", "ف", "ه")), SimpleRecall("e آخر کلمه چه می‌کند؟", "", "صدادار قبلی را بلند می‌کند", listOf()))
    )
    private fun l2() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-03-grammar-terms",
        intro = listOf("«دستور زبان» (grammar) یعنی قانون‌های ساختن جمله؛ مثل قانون بازی.", "«اسم» نام است؛ «فعل» کار یا حالت.", "«فاعل» کننده است؛ «مفعول» چیزی که کار روی آن انجام می‌شود."),
        ideas = listOf(SimpleIdea("اسم: Ali، cat، book. ضمیر جای اسم می‌نشیند. صفت اسم را توصیف می‌کند.", "book یعنی کتاب؛ اسم است.", 1), SimpleIdea("فعل کار را می‌گوید: eat، go، read.", "در «مریم کتاب می‌خواند»، مریم فاعل و کتاب مفعول است.", 2), SimpleIdea("در فارسی فعل آخر جمله است؛ در انگلیسی فعل وسط می‌آید.", "من سیب می‌خورم = I eat an apple.", 3), SimpleIdea("«قید» چگونگی یا زمان کار را می‌گوید. «زمان فعل» (tense) می‌گوید کار کی انجام شده.", "today یعنی امروز؛ قید است.", 4)),
        workedTitle = "مثال گام‌به‌گام: I eat an apple",
        worked = listOf("فاعل: I (من).", "فعل: eat (می‌خورم)؛ وسط جمله.", "مفعول: an apple (یک سیب).", "ترجمه با فعل آخر: من یک سیب می‌خورم."),
        remember = listOf("انگلیسی: فاعل + فعل + مفعول.", "فارسی: فاعل + مفعول + فعل.", "noun اسم؛ verb فعل؛ adjective صفت."),
        mistake = "فعل انگلیسی را آخر جمله نگذار؛ جایش بعد از فاعل است.",
        diagramTitle = "ترتیب جملهٔ انگلیسی",
        diagram = listOf(SimpleBox("S: فاعل", "I"), SimpleBox("V: فعل", "eat"), SimpleBox("O: مفعول", "an apple")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("verb یعنی؟", "verb", "فعل", listOf("اسم", "فعل", "صفت")), SimpleRecall("noun یعنی؟", "noun", "اسم", listOf("اسم", "فعل", "قید")), SimpleRecall("در انگلیسی فعل کجای جمله است؟", "", "بعد از فاعل، وسط جمله", listOf()))
    )
    private fun l3() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-04-pronouns-be",
        intro = listOf("«ضمیر» جای اسم می‌نشیند: I من، you تو یا شما، he او (مرد)، she او (زن).", "«to be» یعنی بودن؛ مثل «ـَم، ـه، ـند» آخر جملهٔ فارسی.", "در حال: am، is، are. در گذشته: was، were."),
        ideas = listOf(SimpleIdea("هر ضمیر یک شکل ملکی هم دارد: I ← my، he ← his، she ← her.", "my book یعنی کتابم.", 1), SimpleIdea("I با am؛ he و she و it با is؛ you و we و they با are.", "I am a student = من دانش‌آموزم.", 2), SimpleIdea("گذشته: I، he، she، it با was؛ you، we، they با were.", "They were happy = آن‌ها خوشحال بودند.", 3)),
        workedTitle = "مثال گام‌به‌گام: «او (زن) خوشحال است»",
        worked = listOf("او (زن) = she.", "she با is می‌آید.", "خوشحال = happy.", "جمله: She is happy."),
        remember = listOf("I am.", "he / she / it is.", "you / we / they are."),
        mistake = "I is غلط است؛ درست: I am.",
        diagramTitle = "to be در حال",
        diagram = listOf(SimpleBox("I", "am"), SimpleBox("he / she / it", "is"), SimpleBox("you / we / they", "are")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("I ___ a student.", "I ___", "am", listOf("am", "is", "are")), SimpleRecall("They ___ happy.", "They ___", "are", listOf("am", "is", "are")), SimpleRecall("گذشتهٔ is؟", "is", "was", listOf("was", "were", "be")))
    )
    private fun l4() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-05-have-articles-plural",
        intro = listOf("have و has یعنی داشتن.", "a و an یعنی «یک»؛ the یعنی «آن» یا «همان».", "جمع اسم معمولاً با s ساخته می‌شود."),
        ideas = listOf(SimpleIdea("I، you، we، they با have؛ he، she، it با has. گذشتهٔ هر دو had است.", "She has a cat = او یک گربه دارد.", 1), SimpleIdea("a پیش از صدای بی‌صدا؛ an پیش از صدای صدادار.", "a book؛ an apple.", 2), SimpleIdea("بیشتر اسم‌ها + s. بعد از s، x، sh، ch، o ← es.", "book ← books؛ box ← boxes.", 3)),
        workedTitle = "مثال گام‌به‌گام: a یا an؟ apple",
        worked = listOf("اول کلمه را بشنو: apple با صدای صدادار شروع می‌شود.", "پیش از صدای صدادار an می‌آید.", "جواب: an apple.", "ولی book با صدای بی‌صدا: a book."),
        remember = listOf("he / she / it has.", "a پیش از صدای بی‌صدا؛ an پیش از صدای صدادار.", "the = همان چیز مشخص."),
        mistake = "She have غلط است؛ درست: She has.",
        diagramTitle = "جمع بستن",
        diagram = listOf(SimpleBox("بیشتر اسم‌ها", "+ s: book ← books"), SimpleBox("s، x، sh، ch، o", "+ es: box ← boxes"), SimpleBox("بی‌صدا + y", "ies: baby ← babies")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("___ apple", "___ apple", "an", listOf("a", "an")), SimpleRecall("He ___ a car.", "He ___", "has", listOf("have", "has")), SimpleRecall("جمع box؟", "box", "boxes", listOf("boxs", "boxes")))
    )
    private fun l5() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-06-simple-present",
        intro = listOf("«حال ساده» برای کارهای همیشگی و عادت‌هاست.", "با he، she و it، آخر فعل s می‌گیرد.", "برای منفی و سؤال از do و does کمک می‌گیریم. به این‌ها «فعل کمکی» می‌گویند."),
        ideas = listOf(SimpleIdea("عادت و حقیقت همیشگی: I get up at 6 every day.", "«هر روز ساعت ۶ بیدار می‌شوم»؛ مثل عادت صبحانه خوردن.", 1), SimpleIdea("منفی: don't یا doesn't + شکل سادهٔ فعل. سؤال: Do یا Does + فاعل + شکل ساده.", "She doesn't like tea (نه doesn't likes).", 2), SimpleIdea("قیدهای تکرار: always همیشه، usually معمولاً، sometimes گاهی، never هرگز.", "I usually walk to school.", 3)),
        workedTitle = "مثال گام‌به‌گام: «او (مرد) فوتبال بازی می‌کند»",
        worked = listOf("او (مرد) = he.", "فعل: play.", "با he، آخر فعل s می‌آید: plays.", "جمله: He plays football."),
        remember = listOf("he / she / it ← فعل + s.", "منفی: don't / doesn't + شکل ساده.", "سؤال: Do / Does + فاعل + شکل ساده؟"),
        mistake = "بعد از doesn't دوباره s نگذار: She doesn't like، نه likes.",
        diagramTitle = "سه شکل حال ساده",
        diagram = listOf(SimpleBox("مثبت", "She reads."), SimpleBox("منفی", "She doesn't read."), SimpleBox("سؤال", "Does she read?")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("He ___ (play) football.", "He ___", "plays", listOf("play", "plays")), SimpleRecall("___ you speak English?", "___ you", "Do", listOf("Do", "Does")), SimpleRecall("never یعنی؟", "never", "هرگز", listOf("همیشه", "گاهی", "هرگز")))
    )
    private fun l6() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-07-simple-past",
        intro = listOf("«گذشتهٔ ساده» برای کاری است که در گذشته تمام شده.", "فعل «باقاعده» با ed گذشته می‌شود.", "فعل «بی‌قاعده» شکل جدا دارد و باید حفظ شود."),
        ideas = listOf(SimpleIdea("برای همهٔ فاعل‌ها یک شکل است.", "I played football yesterday = دیروز فوتبال بازی کردم.", 1), SimpleIdea("بعضی فعل‌ها بی‌قاعده‌اند.", "go ← went (رفت). see ← saw (دید). eat ← ate (خورد).", 2), SimpleIdea("منفی: didn't + شکل ساده. سؤال: Did + فاعل + شکل ساده.", "I didn't go. Did you see the film?", 3)),
        workedTitle = "مثال گام‌به‌گام: «دیروز به مدرسه رفتم»",
        worked = listOf("فاعل: I.", "رفتن = go؛ بی‌قاعده است.", "گذشته‌اش went است.", "جمله: I went to school yesterday."),
        remember = listOf("باقاعده: + ed.", "بی‌قاعده: حفظی (go ← went).", "بعد از didn't شکل سادهٔ فعل."),
        mistake = "I didn't went غلط است؛ درست: I didn't go.",
        diagramTitle = "دو راه ساختن گذشته",
        diagram = listOf(SimpleBox("باقاعده", "work ← worked"), SimpleBox("بی‌قاعده", "go ← went"), SimpleBox("منفی", "didn't + شکل ساده")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("گذشتهٔ go؟", "go", "went", listOf("goed", "went", "gone")), SimpleRecall("گذشتهٔ play؟", "play", "played", listOf("played", "plaied")), SimpleRecall("I didn't ___ (eat).", "didn't ___", "eat", listOf("eat", "ate")))
    )
    private fun l7() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-08-questions",
        intro = listOf("«کلمهٔ پرسشی» کلمه‌ای است که سؤال را باز می‌کند.", "what چه، where کجا، when کی، who چه کسی، why چرا، how چطور.", "سؤال یک فرمول ساده دارد."),
        ideas = listOf(SimpleIdea("هر کلمهٔ پرسشی یک معنی دارد.", "Where do you live? = کجا زندگی می‌کنی؟", 1), SimpleIdea("فرمول: کلمهٔ پرسشی + فعل کمکی + فاعل + بقیه؟", "What + does + she + do? = شغلش چیست؟", 2)),
        workedTitle = "مثال گام‌به‌گام: «کی آمدند؟»",
        worked = listOf("کی = when.", "زمان گذشته است؛ فعل کمکی did.", "فاعل: they؛ فعل به شکل ساده: arrive.", "سؤال: When did they arrive?"),
        remember = listOf("Wh + فعل کمکی + فاعل + بقیه؟", "how many برای شمردنی‌ها؛ how much برای ناشمردنی‌ها.", "جواب کوتاه با همان فعل کمکی: Yes, I do."),
        mistake = "Where you live? ناقص است؛ فعل کمکی را جا نینداز: Where do you live?",
        diagramTitle = "فرمول سؤال",
        diagram = listOf(SimpleBox("کلمهٔ پرسشی", "Where"), SimpleBox("فعل کمکی", "do"), SimpleBox("فاعل", "you"), SimpleBox("بقیه", "live?")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("where یعنی؟", "where", "کجا", listOf("کجا", "کی", "چرا")), SimpleRecall("why یعنی؟", "why", "چرا", listOf("چطور", "چرا", "چه")), SimpleRecall("who یعنی؟", "who", "چه کسی", listOf("چه کسی", "چه چیزی")))
    )
    private fun l8() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-09-basic-vocab",
        intro = listOf("«واژگان» (vocabulary) یعنی کلمه‌هایی که بلدی.", "این درس کلمه‌های روزمره را یاد می‌دهد: عدد، رنگ، روز، خانواده، بدن، فعل‌ها.", "روزها و ماه‌ها همیشه با حرف بزرگ نوشته می‌شوند."),
        ideas = listOf(SimpleIdea("عدد ۱ تا ۱۰: one تا ten.", "three یعنی سه؛ مثل سه نان روی سفره.", 1), SimpleIdea("روزهای هفته با حرف بزرگ.", "Friday یعنی جمعه؛ Saturday یعنی شنبه.", 2), SimpleIdea("خانواده: father پدر، mother مادر، brother برادر، sister خواهر.", "عکس خانوادگی را ببین و اسم هر نفر را به انگلیسی بگو.", 3), SimpleIdea("فعل‌های روزمره: go رفتن، come آمدن، eat، read خواندن.", "صبح که به مدرسه می‌روی: go.", 4)),
        workedTitle = "مثال گام‌به‌گام: کلمه‌های خانواده را تمرین کن",
        worked = listOf("عکس خانواده را بیاور.", "به پدر اشاره کن: father.", "به مادر: mother.", "به خواهر و برادر: sister و brother."),
        remember = listOf("روزها و ماه‌ها با حرف بزرگ.", "first = اول.", "هر روز چند کلمه، نه همه با هم."),
        mistake = "روزها را با حرف کوچک ننویس: Friday، نه friday.",
        diagramTitle = "دسته‌های واژگان",
        diagram = listOf(SimpleBox("عدد", "one، two، three"), SimpleBox("خانواده", "father، mother"), SimpleBox("روز", "Saturday، Sunday"), SimpleBox("فعل", "go، come، eat")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("mother یعنی؟", "mother", "مادر", listOf("مادر", "پدر", "خواهر")), SimpleRecall("Friday یعنی؟", "Friday", "جمعه", listOf("شنبه", "جمعه", "یکشنبه")), SimpleRecall("three یعنی؟", "three", "سه", listOf("دو", "سه", "ده")))
    )
    private fun l9() = SimpleLessonLayer(
        lessonId = "en10-01-saving-nature",
        intro = listOf("موضوع درس: حفاظت از طبیعت و حیوانات در معرض انقراض.", "«در معرض انقراض» (endangered) یعنی فقط تعداد کمی از آن حیوان مانده.", "دستور زبان این درس: حرف زدن دربارهٔ آینده با will و be going to."),
        ideas = listOf(SimpleIdea("انسان‌ها درخت می‌برند و دریاچه‌ها را از بین می‌برند؛ حیوانات جایی برای زندگی ندارند.", "They cut down trees and destroy lakes.", 2), SimpleIdea("will برای آینده: فاعل + will + فعل ساده. منفی‌اش won't است.", "Then the animals won't have a place to live.", 3), SimpleIdea("be going to برای برنامه‌ای که از قبل داریم: am / is / are + going to + فعل ساده.", "I am going to go to Golestan Forest.", 4), SimpleIdea("اسم (noun) نام شخص، حیوان، مکان یا چیز است.", "farmer, school, Maryam", 6)),
        workedTitle = "مثال گام‌به‌گام: will یا going to؟",
        worked = listOf("اگر از قبل برنامه داریم: going to.", "جملهٔ درس: I am going to go to Golestan Forest.", "این برنامهٔ از قبل است.", "will برای همهٔ فاعل‌ها یکی است: They will die out."),
        remember = listOf("will + فعل ساده؛ منفی: won't.", "am / is / are + going to + فعل ساده.", "noun = اسم: شخص، حیوان، مکان، چیز."),
        mistake = "going to را بدون am / is / are نگو؛ غلط است.",
        diagramTitle = "دو راه گفتن آینده",
        diagram = listOf(SimpleBox("will", "پیش‌بینی، تصمیم، قول"), SimpleBox("be going to", "برنامهٔ قبلی"), SimpleBox("won't", "منفی will")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("منفی will؟", "", "won't", listOf()), SimpleRecall("endangered یعنی؟", "", "در معرض انقراض", listOf()), SimpleRecall("پیش از going to چه می‌آید؟", "", "am / is / are", listOf()))
    )
    private fun l10() = SimpleLessonLayer(
        lessonId = "en10-02-wonders-of-creation",
        intro = listOf("موضوع درس: شگفتی‌های آفرینش؛ سیاره‌ها و بدن انسان.", "«صفت» (adjective) کلمه‌ای است که اسم را توصیف می‌کند؛ مثل بزرگ، آبی.", "این درس یاد می‌دهد چیزها را با هم مقایسه کنیم."),
        ideas = listOf(SimpleIdea("خون یکی از مهم‌ترین بخش‌های بدن است؛ قلب آن را در بدن می‌چرخاند.", "The heart pumps this red liquid around the body.", 2), SimpleIdea("برابری: as + صفت + as. مقایسه: صفت کوتاه + er + than، یا more + صفت بلند + than. برترین: the + صفت + est، یا the most + صفت.", "Jupiter is the largest one.", 3), SimpleIdea("صفت‌های بی‌قاعده: good، better، best و bad، worse، worst.", "better یعنی بهتر؛ best یعنی بهترین.", 3), SimpleIdea("صفت دربارهٔ کیفیت، اندازه، سن، رنگ و چیزهای دیگر اطلاعات می‌دهد.", "Look at the blue sky!", 5)),
        workedTitle = "مثال گام‌به‌گام: Jupiter is the largest one",
        worked = listOf("large یک صفت کوتاه است.", "برای «بزرگ‌ترین» the + est می‌گیرد.", "large + est = largest.", "پس: the largest."),
        remember = listOf("صفت کوتاه + er + than.", "more + صفت بلند + than.", "the + est؛ the most + صفت."),
        mistake = "more و er را با هم نیاور؛ more bigger غلط است.",
        diagramTitle = "سه درجهٔ صفت",
        diagram = listOf(SimpleBox("ساده", "large"), SimpleBox("برتر", "larger than"), SimpleBox("برترین", "the largest")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("بزرگ‌ترین سیاره در متن؟", "", "Jupiter", listOf()), SimpleRecall("صفت عالی بدون چه غلط است؟", "", "the", listOf()), SimpleRecall("بهترین؟", "", "best", listOf()))
    )
    private fun l11() = SimpleLessonLayer(
        lessonId = "en10-03-value-of-knowledge",
        intro = listOf("موضوع درس: ارزش دانش و دانشمندان.", "دستور اول: گذشتهٔ استمراری؛ یعنی کاری که در لحظه‌ای از گذشته «در حال انجام» بود.", "دستور دوم: ضمیرهای self مثل myself (خودم)."),
        ideas = listOf(SimpleIdea("ساخت: فاعل + was / were + فعل + ing. با I / he / she / it، was؛ با you / we / they، were.", "When I came in, you were reading a book.", 3), SimpleIdea("کار طولانی با استمراری، کار کوتاه با گذشتهٔ ساده؛ وسطشان when.", "Toosi built Maragheh Observatory when he was studying the planets.", 3), SimpleIdea("ضمیرهای self: myself، yourself، himself، herself، itself، ourselves، yourselves، themselves.", "Zahra did the experiment herself.", 4)),
        workedTitle = "مثال گام‌به‌گام: was یا were؟",
        worked = listOf("فاعل را ببین.", "اگر I یا he یا she یا it بود: was.", "اگر you یا we یا they بود: were.", "جملهٔ درس: you were reading a book."),
        remember = listOf("was / were + فعل ing.", "استمراری + when + گذشتهٔ ساده.", "she → herself؛ they → themselves."),
        mistake = "know، like، want، need را معمولاً استمراری نکن.",
        diagramTitle = "گذشتهٔ استمراری",
        diagram = listOf(SimpleBox("I / he / she / it", "was"), SimpleBox("you / we / they", "were"), SimpleBox("فعل", "با ing")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("they با was یا were؟", "", "were", listOf()), SimpleRecall("ضمیر self برای she؟", "", "herself", listOf()), SimpleRecall("رصدخانهٔ مراغه را چه کسی ساخت؟", "", "Toosi", listOf()))
    )
    private fun l12() = SimpleLessonLayer(
        lessonId = "en10-04-traveling-the-world",
        intro = listOf("موضوع درس: سفر و گردشگری.", "«فعل وجهی» (modal) فعلی است که معنای توانستن، اجازه، اجبار یا توصیه می‌دهد.", "این درس حرف‌های اضافهٔ زمان و مکان in / on / at را هم یاد می‌دهد."),
        ideas = listOf(SimpleIdea("ساخت: فاعل + modal + فعل ساده؛ بدون to و بدون s.", "The translator can speak four languages.", 3), SimpleIdea("can توانایی، may احتمال یا اجازه، must اجبار، should توصیه، must not ممنوع.", "You can visit China.", 3), SimpleIdea("in برای ماه، فصل، سال و the morning؛ at برای ساعت و night؛ on برای روزهای هفته.", "on Wednesday، at 8 o'clock، in the morning", 4)),
        workedTitle = "مثال گام‌به‌گام: «You can visit China.»",
        worked = listOf("فاعل: You.", "modal: can (توانستن).", "بعدش فعل ساده: visit، بدون to.", "معنا: می‌توانی از چین دیدن کنی."),
        remember = listOf("modal + فعل ساده، بدون to و s.", "can، may، must، should.", "in the morning، at night، on Monday."),
        mistake = "on Monday morning درست است، ولی برای the morning تنها in می‌آید.",
        diagramTitle = "معنای modalها",
        diagram = listOf(SimpleBox("can", "توانایی"), SimpleBox("may", "احتمال یا اجازه"), SimpleBox("must", "اجبار"), SimpleBox("should", "توصیه")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("modal توصیه؟", "", "should", listOf()), SimpleRecall("بعد از modal چه فعلی؟", "", "فعل ساده", listOf()), SimpleRecall("حرف اضافهٔ روز هفته؟", "", "on", listOf()))
    )
    private fun l13() = SimpleLessonLayer(
        lessonId = "en11-01-understanding-people",
        intro = listOf("موضوع درس: زبان‌های دنیا و درک دیگران.", "دستور: اسم قابل‌شمارش (مثل book) و غیرقابل‌شمارش (مثل water).", "«کمیت‌نما» (quantifier) یعنی کلمه‌ای که مقدار را می‌گوید؛ مثل many و much."),
        ideas = listOf(SimpleIdea("قابل‌شمارش را با عدد می‌شماریم و جمع می‌بندیم: a book، two books. غیرقابل‌شمارش جمع بسته نمی‌شود: water، bread، information.", "money و milk هم غیرقابل‌شمارش‌اند.", 4), SimpleIdea("many و a few با قابل‌شمارش جمع؛ much و a little با غیرقابل‌شمارش.", "How many languages are there in Asia?", 4), SimpleIdea("How many برای تعداد؛ How much برای مقدار و قیمت.", "How much is it?", 4)),
        workedTitle = "مثال گام‌به‌گام: How many یا How much؟",
        worked = listOf("ببین اسم شمردنی است یا نه.", "languages شمردنی است.", "پس How many.", "جملهٔ درس: How many languages are there in Asia?"),
        remember = listOf("many / a few + قابل‌شمارش.", "much / a little + غیرقابل‌شمارش.", "information، bread، water غیرقابل‌شمارش‌اند."),
        mistake = "few (کم، منفی) را با a few (چند تا، مثبت) یکی نگیر.",
        diagramTitle = "دو نوع اسم",
        diagram = listOf(SimpleBox("قابل‌شمارش", "many، a few"), SimpleBox("غیرقابل‌شمارش", "much، a little"), SimpleBox("سؤال", "How many / How much")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("water شمردنی است؟", "", "نه", listOf()), SimpleRecall("سؤال تعداد؟", "", "How many", listOf()), SimpleRecall("پرطرفدارترین زبان دنیا در متن؟", "", "Chinese", listOf()))
    )
    private fun l14() = SimpleLessonLayer(
        lessonId = "en11-02-healthy-lifestyle",
        intro = listOf("موضوع درس: سبک زندگی سالم.", "دستور: «حال کامل» (present perfect)؛ کاری که در گذشته شروع شده و اثرش تا حالا مانده.", "شکل سوم فعل یعنی past participle؛ مثل written و seen."),
        ideas = listOf(SimpleIdea("ساخت: فاعل + have / has + شکل سوم فعل.", "Amir has written a letter.", 4), SimpleIdea("since با نقطهٔ شروع؛ for با مدت زمان.", "I haven’t seen you since Norooz.", 4), SimpleIdea("اگر زمان دقیق گذشته (مثل yesterday) بیاید، گذشتهٔ ساده لازم است نه حال کامل.", "I saw it yesterday.", 4)),
        workedTitle = "مثال گام‌به‌گام: since یا for؟",
        worked = listOf("Norooz نقطهٔ شروع است، نه مدت.", "نقطهٔ شروع با since می‌آید.", "پس since Norooz.", "for برای مدت است: for a long time."),
        remember = listOf("have / has + شکل سوم فعل.", "since + نقطهٔ شروع؛ for + مدت.", "بعد از enjoy فعل ing می‌آید."),
        mistake = "I have seen it yesterday غلط است؛ با yesterday بگو I saw it yesterday.",
        diagramTitle = "حال کامل",
        diagram = listOf(SimpleBox("I / you / we / they", "have"), SimpleBox("he / she / it", "has"), SimpleBox("بعدش", "شکل سوم فعل")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("he با have یا has؟", "", "has", listOf()), SimpleRecall("مدت با since یا for؟", "", "for", listOf()), SimpleRecall("enjoy + ؟", "", "فعل ing", listOf()))
    )
    private fun l15() = SimpleLessonLayer(
        lessonId = "en11-03-art-and-culture",
        intro = listOf("موضوع درس: هنر و فرهنگ و صنایع دستی ایران.", "دستور: جملهٔ شرطی نوع اول؛ شرطی که ممکن است رخ دهد و نتیجه‌اش در آینده است.", "«صنایع دستی» (handicrafts) یعنی چیزهایی که با دست ساخته می‌شوند؛ مثل فرش."),
        ideas = listOf(SimpleIdea("ساخت: If + حال ساده, will + فعل ساده.", "If it rains", 4), SimpleIdea("اگر if اول جمله بیاید، بعد از بخش شرط ویرگول می‌گذاریم.", "If + شرط, نتیجه", 4), SimpleIdea("بعد از want و decide و promise شکل to + فعل می‌آید؛ بعد از enjoy فعل ing.", "decide to، enjoy swimming", 4)),
        workedTitle = "مثال گام‌به‌گام: If it will rain یا If it rains؟",
        worked = listOf("در بخش if حال ساده می‌آید.", "will در بخش if نمی‌آید.", "پس If it rains درست است.", "will در بخش نتیجه می‌آید."),
        remember = listOf("If + حال ساده, will + فعل ساده.", "if اول جمله: ویرگول.", "decide to + فعل؛ enjoy + ing."),
        mistake = "If it will rain غلط است؛ بگو If it rains.",
        diagramTitle = "شرطی نوع اول",
        diagram = listOf(SimpleBox("بخش شرط", "If + حال ساده"), SimpleBox("ویرگول", "اگر if اول باشد"), SimpleBox("بخش نتیجه", "will + فعل ساده")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("در بخش if چه زمانی؟", "", "حال ساده", listOf()), SimpleRecall("در بخش نتیجه؟", "", "will + فعل ساده", listOf()), SimpleRecall("interested + ؟", "", "in", listOf()))
    )
    private fun l16() = SimpleLessonLayer(
        lessonId = "en12-01-sense-of-appreciation",
        intro = listOf("موضوع درس: قدردانی؛ با داستان دکتر محمد قریب.", "دستور اول: «مجهول» (passive)؛ وقتی کار مهم‌تر از کننده است.", "دستور دوم: «سؤال ضمیمه» (tag question)؛ سؤال کوتاه آخر جمله برای تأیید."),
        ideas = listOf(SimpleIdea("مجهول: to be + شکل سوم فعل (+ by کننده).", "he was regarded as a dedicated physician.", 4), SimpleIdea("جملهٔ مثبت، tag منفی؛ جملهٔ منفی، tag مثبت؛ با همان فعل کمکی و ضمیر.", "Mina is happy, isn’t she?", 5), SimpleIdea("در tag به‌جای اسم، ضمیر می‌آید.", "George wasn’t hungry, was he?", 5)),
        workedTitle = "مثال گام‌به‌گام: Mina is happy, ...?",
        worked = listOf("جمله مثبت است؛ پس tag منفی.", "فعل کمکی: is؛ منفی‌اش isn’t.", "Mina را با ضمیر she عوض کن.", "پس: isn’t she?"),
        remember = listOf("مجهول: be + شکل سوم فعل.", "مثبت با tag منفی؛ منفی با tag مثبت.", "در tag ضمیر بیاور، نه اسم."),
        mistake = "be را در مجهول جا نینداز: The window was broken yesterday.",
        diagramTitle = "ساخت tag",
        diagram = listOf(SimpleBox("جملهٔ مثبت", "tag منفی"), SimpleBox("جملهٔ منفی", "tag مثبت"), SimpleBox("در tag", "فعل کمکی + ضمیر")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("tag برای Mina is happy؟", "", "isn’t she", listOf()), SimpleRecall("مجهول با be و چه؟", "", "شکل سوم فعل", listOf()), SimpleRecall("دکتر قریب چه بود؟", "", "physician", listOf()))
    )
    private fun l17() = SimpleLessonLayer(
        lessonId = "en12-02-look-it-up",
        intro = listOf("موضوع درس: استفاده از فرهنگ لغت (dictionary).", "دستور اول: جملهٔ موصولی با who، which، that.", "دستور دوم: شرطی نوع دوم؛ برای حالت خیالی."),
        ideas = listOf(SimpleIdea("who برای انسان، which برای حیوان یا چیز، that برای هر دو.", "The man who plays golf lives at No. 10.", 4), SimpleIdea("شرطی نوع دوم: If + گذشتهٔ ساده, would / could + فعل ساده.", "If the old man had his glasses, he could read the paper.", 5), SimpleIdea("در شرطی نوع دوم، were برای همهٔ فاعل‌ها می‌آید؛ would فقط در جملهٔ اصلی است.", "حتی با I و he هم were می‌آید.", 5)),
        workedTitle = "مثال گام‌به‌گام: The book who ... درست است؟",
        worked = listOf("book یک چیز است، نه انسان.", "who فقط برای انسان است.", "برای چیز which یا that.", "پس The book which / that ... درست است."),
        remember = listOf("who انسان؛ which چیز و حیوان؛ that هر دو.", "If + گذشته, would / could + فعل ساده.", "were برای همهٔ فاعل‌ها در نوع دوم."),
        mistake = "would را در بخش if نیاور؛ فقط در جملهٔ اصلی است.",
        diagramTitle = "سه موصول",
        diagram = listOf(SimpleBox("who", "انسان"), SimpleBox("which", "حیوان یا چیز"), SimpleBox("that", "هر دو")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("موصول برای انسان؟", "", "who", listOf()), SimpleRecall("موصول برای چیز؟", "", "which", listOf()), SimpleRecall("بخش if نوع دوم؟", "", "گذشتهٔ ساده", listOf()))
    )
    private fun l18() = SimpleLessonLayer(
        lessonId = "en12-03-renewable-energy",
        intro = listOf("موضوع درس: انرژی تجدیدپذیر؛ مثل باد، آب و خورشید.", "«سوخت فسیلی» مثل نفت، زغال‌سنگ و گاز طبیعی است.", "دستور: مجهول با فعل وجهی، و «ماضی بعید» (past perfect)."),
        ideas = listOf(SimpleIdea("منابع اصلی انرژی تجدیدپذیر: باد، آب و خورشید.", "The main sources of renewable energy are wind, water and sun.", 2), SimpleIdea("مجهول با modal: modal + be + شکل سوم فعل.", "The parents should be called.", 4), SimpleIdea("ماضی بعید: had + شکل سوم فعل؛ برای کاری که پیش از کار دیگری در گذشته انجام شده بود.", "Joe had studied Chinese before he moved to China.", 5)),
        workedTitle = "مثال گام‌به‌گام: کدام کار اول بود؟",
        worked = listOf("Joe had studied Chinese before he moved to China.", "had studied ماضی بعید است.", "moved گذشتهٔ ساده است.", "پس اول چینی خواند، بعد به چین رفت."),
        remember = listOf("modal + be + شکل سوم فعل.", "had + شکل سوم فعل = کار قدیمی‌تر.", "باد، آب، خورشید = تجدیدپذیر."),
        mistake = "should is done غلط است؛ بگو should be done.",
        diagramTitle = "دو نوع انرژی",
        diagram = listOf(SimpleBox("فسیلی", "نفت، زغال‌سنگ، گاز"), SimpleBox("تجدیدپذیر", "باد، آب، خورشید"), SimpleBox("ماضی بعید", "had + شکل سوم")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("سه منبع تجدیدپذیر؟", "", "wind, water, sun", listOf()), SimpleRecall("ماضی بعید با چه شروع می‌شود؟", "", "had", listOf()), SimpleRecall("مجهول با should؟", "", "should be done", listOf()))
    )
}
