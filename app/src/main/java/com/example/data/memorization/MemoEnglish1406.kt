package com.example.data.memorization

/*
 * زبان انگلیسی ۱، ۲ و ۳ (Vision 1–3 — دهم، یازدهم و دوازدهم) — چاپ ۱۴۰۳ تا ۱۴۰۵ (سال تحصیلی ۱۴۰۵–۱۴۰۶).
 * شامل جدول کامل ۷ زمان، مجهول (Passive)، تگ کوئسشن، شرطی ۱ و ۲، ضمایر موصولی، اسم مصدر/مصدر،
 * مقایسهٔ صفات، حروف اضافه و افعال بی‌قاعده و واژگان کلیدی هر سه پایه.
 */
object MemoEnglish1406 : MemoEntrySet {

    val EN1 = MemoBook("110210", "انگلیسی (۱) — Vision 1 (دهم)", 10, "english", track = "عمومی", shortTitle = "Vision 1")
    val EN2 = MemoBook("111210", "انگلیسی (۲) — Vision 2 (یازدهم)", 11, "english", track = "عمومی", shortTitle = "Vision 2")
    val EN3 = MemoBook("112210", "انگلیسی (۳) — Vision 3 (دوازدهم)", 12, "english", track = "عمومی", shortTitle = "Vision 3")

    private val tensesTable = MemoFig.table(
        "Summary of Key Tenses (Vision 1–3)",
        listOf("Tense", "Structure", "Key Signal"),
        listOf(
            listOf("Simple Present", "S + V(s/es) | do/does", "always, usually, every day"),
            listOf("Present Cont.", "am/is/are + V-ing", "now, at the moment, Look!"),
            listOf("Simple Past", "S + V2 (-ed / irreg) | did", "yesterday, ago, last..."),
            listOf("Past Cont.", "was/were + V-ing", "while, when + past"),
            listOf("Present Perfect", "have/has + V3 (p.p)", "since, for, yet, already, just"),
            listOf("Past Perfect", "had + V3 (p.p)", "before, after, had done"),
            listOf("Future", "will + V1 / going to + V1", "tomorrow, next, soon")
        ),
        caption = "پس از did / does / don't / doesn't / didn't همیشه شکل سادهٔ فعل (V1) می‌آید.",
        ltr = true
    )

    private val passiveTable = MemoFig.table(
        "Active vs Passive Voice Formula",
        listOf("Tense", "Passive (be + V3)", "Example"),
        listOf(
            listOf("Simple Present", "am / is / are + V3", "English is spoken here."),
            listOf("Simple Past", "was / were + V3", "The letter was sent."),
            listOf("Present Perfect", "have / has + been + V3", "The room has been cleaned."),
            listOf("Modals (can/must)", "modal + be + V3", "Rules must be obeyed.")
        ),
        caption = "در مجهول همیشه مفعول در جای فاعل می‌نشیند و فعل حتماً قسمت سوم (V3) است.",
        ltr = true
    )

    private val irregularTable = MemoFig.table(
        "High-Frequency Irregular Verbs (V1 - V2 - V3)",
        listOf("V1 (Base)", "V2 (Past)", "V3 (P.P)", "Meaning"),
        listOf(
            listOf("be", "was / were", "been", "بودن"),
            listOf("go", "went", "gone", "رفتن"),
            listOf("see", "saw", "seen", "دیدن"),
            listOf("write", "wrote", "written", "نوشتن"),
            listOf("speak", "spoke", "spoken", "صحبت کردن"),
            listOf("take", "took", "taken", "گرفتن / بردن"),
            listOf("give", "gave", "given", "دادن"),
            listOf("know", "knew", "known", "دانستن"),
            listOf("buy", "bought", "bought", "خریدن"),
            listOf("teach", "taught", "taught", "آموزش دادن"),
            listOf("break", "broke", "broken", "شکستن"),
            listOf("choose", "chose", "chosen", "انتخاب کردن")
        ),
        ltr = true
    )

    override val entries: List<MemoEntry> = buildList {
        // ═══════════════ Vision 1 (دهم) ═══════════════
        addAll(memoBook(EN1) {
            lesson(1, "آینده، صفات مقایسه‌ای و عالی، و زمان‌ها") {
                rule(
                    "فرمول ۷ زمان اصلی گرامر انگلیسی",
                    "کاربرد زمان‌ها را با قید زمان بشناس: حال ساده (عادت و قانون علمی)، حال استمراری (همین الان)، گذشتهٔ ساده (کار تمام‌شده در گذشته)، گذشتهٔ استمراری (در حال انجام در لحظه‌ای از گذشته)، حال کامل (اثر تا الان، since/for)، گذشتهٔ کامل (پیش از کار دیگر در گذشته).",
                    figure = tensesTable
                )
                rule(
                    "تفاوت آینده با will و be going to",
                    "will + V1 برای تصمیم آنی در لحظهٔ صحبت، پیش‌بینی یا قول به کار می‌رود. am/is/are + going to + V1 برای قصد و نقشهٔ از پیش طراحی‌شده یا نشانه‌های روشن قریب‌الوقوع استفاده می‌شود.",
                    example = "Look at those dark clouds! It is going to rain. | I promise I will help you."
                )
                rule(
                    "مقایسهٔ صفات: برابری، برتری و عالی",
                    "برابری: as + adj + as. برتری: صفت کوتاه + er than یا more + صفت بلند + than. عالی: the + صفت کوتاه + est یا the most + صفت بلند. بی‌قاعده‌ها: good → better → best | bad → worse → worst | far → farther/further.",
                    example = "Mount Damavand is higher than Tochal; it is the highest peak in Iran."
                )
                words(
                    "واژگان کلیدی Vision 1 (حیات وحش، شگفتی‌ها و دانش)",
                    "endangered (در خطر انقراض)، extinct (منقرض)، protect (محافظت)، wonder (شگفتی)، donate (اهدا)، observatory (رصدخانه)، solve (حل کردن)، heritage (میراث)، drop (قطره / افتادن)."
                )
            }
        })

        // ═══════════════ Vision 2 (یازدهم) ═══════════════
        addAll(memoBook(EN2) {
            lesson(1, "حال کامل (Present Perfect)، مجهول و افعال با to / V-ing") {
                rule(
                    "تفاوت since و for در حال کامل (have/has + V3)",
                    "since مبدأ و نقطهٔ شروع زمان در گذشته را نشان می‌دهد (since 2020, since Monday, since childhood)؛ for طول و مدت زمان را نشان می‌دهد (for 3 years, for two hours).",
                    example = "She has lived in Tehran since 1398 / for seven years."
                )
                rule(
                    "کدام افعال بعدشان V-ing می‌آید و کدام to + V1؟",
                    "پس از enjoy, finish, keep, avoid, mind و هر حرف اضافه (in, on, of, without…) همیشه V-ing می‌آید. پس از want, decide, hope, plan, promise, need, agree همیشه to + V1 می‌آید.",
                    example = "He enjoys reading books. | She decided to study harder.",
                    mnemonic = "حروف اضافه در انگلیسی (after/before/by/without…) همیشه مثل آهن‌ربا V-ing جذب می‌کنند!"
                )
                rule(
                    "حروف اضافهٔ زمان و مکان: in / on / at",
                    "in: ماه، فصل، سال، قرن، صبح/عصر، شهر و کشور. on: روزهای هفته، تاریخ کامل و سطح (on the desk). at: ساعت دقیق، noon/night/midnight و مکان دقیق.",
                    figure = MemoFig.bands(
                        "مثلث in / on / at",
                        listOf(
                            Band("in (گسترده)", "سال، فصل، ماه، صبح/عصر، کشور، شهر", "accent"),
                            Band("on (متوسط / سطح)", "روزهای هفته، تاریخ دقیق، روی سطح", "info"),
                            Band("at (نقطه‌ای و دقیق)", "ساعت دقیق، night/noon، نشانی مشخص", "good")
                        )
                    )
                )
                words(
                    "افعال بی‌قاعده و واژگان مهم Vision 2",
                    "communicate (ارتباط برقرار کردن)، native (بومی)، region (منطقه)، diet (رژیم غذایی)، prevent (پیشگیری)، depression (افسردگی)، handmade (دست‌ساز)، appreciation (قدردانی).",
                    figure = irregularTable
                )
            }
        })

        // ═══════════════ Vision 3 (دوازدهم) ═══════════════
        addAll(memoBook(EN3) {
            lesson(1, "سؤالی کوتاه (Tag Questions)، مجهول، شرطی و موصولی") {
                rule(
                    "سؤالی کوتاه (Tag Questions) و استثناهای مهم",
                    "قانون کلی: جملهٔ مثبت ← تگ منفی و جملهٔ منفی ← تگ مثبت (با ضمیر فاعلی!). استثناها: I am → aren't I? | Let's → shall we? | جملهٔ امری → will you? | با کلمات منفی (never, nobody, hardly, seldom) تگ مثبت است!",
                    example = "He never lies, does he? | Nobody called, did they? | Let's go, shall we?",
                    mnemonic = "هر وقت never یا nobody در جمله دیدی، جمله خودش منفی است؛ پس تگِ آن باید مثبت بیاید!"
                )
                rule(
                    "جملهٔ مجهول (Passive Voice)",
                    "هر زمان معلوم را با فرمول (be هم‌زمان با فعل اصلی + V3) مجهول می‌کنیم. اگر جمله کنندهٔ کار را با by می‌آورد یا اصلاً مفعولِ بی‌جان اول جمله نشسته، فعل حتماً باید مجهول باشد.",
                    figure = passiveTable
                )
                rule(
                    "ضمایر موصولی (who / whom / which / that / whose)",
                    "who: انسان در نقش فاعل (پس از جای خالی فعل). whom: انسان در نقش مفعول (پس از جای خالی فاعل+فعل). which: غیرانسان و اشیا. that: به جای who و which. whose: مالکیت (همیشه + اسم).",
                    example = "The man who called you is my uncle. | The student whose bag was lost is here."
                )
                rule(
                    "جملات شرطی نوع اول و دوم + حروف ربط تضاد/دلیل",
                    "شرطی نوع ۱ (ممکن): If + Simple Present, will/can/may + V1. شرطی نوع ۲ (غیرواقعی و تخیلی در حال): If + Simple Past (were برای همهٔ ضمایر!), would/could + V1. تضاد: although + جمله | دلیل: because + جمله در برابر because of + اسم.",
                    figure = MemoFig.table(
                        "Conditional Sentences (Type 1 & 2)",
                        listOf("Type", "If-Clause", "Main Clause", "Meaning"),
                        listOf(
                            listOf("Type 1", "Simple Present", "will / can + V1", "احتمال واقعی در آینده"),
                            listOf("Type 2", "Simple Past (were)", "would / could + V1", "خیالی و خلاف واقع در حال")
                        ),
                        ltr = true
                    )
                )
                words(
                    "واژگان قطعی Vision 3 (دوازدهم)",
                    "respect (احترام)، forgive (بخشیدن)، dedicate (اختصاص دادن)، compile (گردآوری کردن)، diary (خاطرات روزانه)، entry (مدخل واژه‌نامه)، arrange (مرتب کردن)، generate (تولید انرژی)، renewable (تجدیدپذیر)."
                )
            }
        })
    }
}
