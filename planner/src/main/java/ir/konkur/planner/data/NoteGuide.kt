package ir.konkur.planner.data

import ir.konkur.engine.TaskKind

/**
 * v9 row 54: «چطور بنویسم» — what to write in the notebook for each kind of block, in short plain Persian. Built on
 * well-known methods only (one-page summary per lesson, questions to yourself in the margin, recall before checking,
 * error notebook with the reason of each mistake). No percentages, no teacher / course names, no parentheses.
 */
object NoteGuide {
    data class Card(val title: String, val lines: List<String>)

    enum class Type { TEXTBOOK, VIDEO, HELPER, TEST, ANALYSIS, REVIEW, TASHRIHI, EXAM }

    fun typeOf(kinds: List<TaskKind>): Type? {
        val k = kinds.firstOrNull() ?: return null
        return when (k) {
            TaskKind.READ_TEXTBOOK, TaskKind.SKIM, TaskKind.PREREQ, TaskKind.HOMEWORK -> Type.TEXTBOOK
            TaskKind.VIDEO -> Type.VIDEO
            TaskKind.READ_HELPER -> Type.HELPER
            TaskKind.TEST_TALIFI, TaskKind.TEST_KONKUR, TaskKind.MINI_TEST, TaskKind.DRILL -> Type.TEST
            TaskKind.ANALYSIS, TaskKind.ERROR_NOTEBOOK -> Type.ANALYSIS
            TaskKind.REVIEW, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW, TaskKind.MICRO -> Type.REVIEW
            TaskKind.TASHRIHI, TaskKind.FINAL_PREP -> Type.TASHRIHI
            TaskKind.MOCK_EXAM, TaskKind.INSTITUTE_EXAM -> Type.EXAM
        }
    }

    fun card(t: Type): Card = when (t) {
        Type.TEXTBOOK -> Card("چطور بنویسم: خوندن کتاب درسی", listOf(
            "اول کل صفحه رو بخون، بعد بنویس؛ وسط خوندن چیزی ننویس",
            "کنار هر بخش یه سؤال کوتاه از خودت بنویس، مثلاً «چرا این اتفاق افتاد؟»",
            "آخر درس یه خلاصه‌ی یک‌صفحه‌ای: تیترها، تعریف‌ها و چیزهایی که باید حفظ بشه",
            "کتاب رو ببند و از رو سؤال‌های حاشیه، جواب‌ها رو از حفظ بگو؛ بعد چک کن"))
        Type.VIDEO -> Card("چطور بنویسم: فیلم آموزشی", listOf(
            "صفحه رو دو ستون کن: سمت راست نکته‌ها، سمت چپ سؤال‌هات",
            "هر جا مثال حل شد، فیلم رو نگه دار و اول خودت حلش کن",
            "آخر فیلم سه خط بنویس: مهم‌ترین چیزهایی که یاد گرفتی",
            "فقط چیزی رو بنویس که تو کتاب نیست؛ بقیه رو کنار صفحه‌ی کتاب علامت بزن"))
        Type.HELPER -> Card("چطور بنویسم: درسنامه", listOf(
            "نکته‌های تازه‌ی درسنامه رو کنار همون صفحه‌ی کتاب درسی بنویس، نه تو دفتر جدا",
            "برای هر نکته یه مثال کوتاه بنویس",
            "دام‌های تستی رو با یه علامت مشخص کن تا موقع مرور زود پیداشون کنی"))
        Type.TEST -> Card("چطور بنویسم: تست", listOf(
            "رو برگه فقط شماره‌ی تست و جوابت رو بنویس؛ کنار تستی که شک داشتی علامت سؤال بذار",
            "زمان‌سنج رو روشن کن و تا آخر وسط تست‌ها جواب نبین",
            "بعد از تصحیح، تعداد درست، غلط و نزده رو تو دفتر روزانه بنویس"))
        Type.ANALYSIS -> Card("چطور بنویسم: تحلیل تست‌ها", listOf(
            "هر تست غلط یا نزده رو تو دفتر غلط‌ها بنویس: صورت کوتاه سؤال و جواب درست",
            "زیرش علت غلط رو بنویس: بلد نبودم، حواسم پرت شد، وقت کم آوردم یا اشتباه خوندم",
            "یه خط بنویس که دفعه‌ی بعد چی کار می‌کنی",
            "تست‌هایی که با شک درست زدی هم بیار؛ اونا هم بلد نبودنه"))
        Type.REVIEW -> Card("چطور بنویسم: مرور", listOf(
            "اول بدون نگاه کردن، هر چی از درس یادته رو رو یه برگه بنویس",
            "بعد خلاصه‌ی یک‌صفحه‌ای و دفتر غلط‌ها رو باز کن و چک کن",
            "چیزی که یادت نبود رو با رنگ دیگه اضافه کن؛ دفعه‌ی بعد اول همونا رو مرور کن"))
        Type.TASHRIHI -> Card("چطور بنویسم: تشریحی", listOf(
            "جواب رو کامل و مرتب بنویس، مثل برگه‌ی امتحان",
            "بعد با پاسخ‌نامه مقایسه کن و کلمه‌های کلیدی‌ای که جا انداختی رو زیرش بنویس",
            "سؤال‌هایی که کامل ننوشتی رو برای مرور بعدی علامت بزن"))
        Type.EXAM -> Card("چطور بنویسم: آزمون", listOf(
            "رو برگه فقط جواب‌ها رو بزن؛ وقت هر درس رو کنار برگه یادداشت کن",
            "بعد از آزمون، غلط‌ها و نزده‌ها رو مثل تحلیل تست تو دفتر غلط‌ها بیار، با علت هر غلط"))
    }

    /** the daily notebook row («دفتر روزانه») */
    val DAILY = Card("دفتر روزانه", listOf(
        "تاریخ",
        "جلسه: درس و صفحه یا تست‌ها",
        "چند دقیقه خوندی",
        "چند صفحه",
        "تست: درست، غلط، نزده",
        "یه خط: کجاش سخت بود"))

    fun forKinds(kinds: List<TaskKind>): Card? = typeOf(kinds)?.let(::card)
}
