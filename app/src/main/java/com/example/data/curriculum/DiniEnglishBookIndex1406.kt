package com.example.data.curriculum

/**
 * v7 «کتاب دقیق ۱۴۰۶» — دین و زندگی ۱–۳ و انگلیسی Vision 1–3.
 * [book]: شناسهٔ درس کتاب‌محور → شمارهٔ درس در کتاب (برای ترتیب و عنوان دست‌نخورده).
 * [aliases]: درس‌های تکراری/نادرستِ حذف‌شده → درس کتاب‌محور جانشین (نشانک و پیشرفت منتقل می‌شود).
 * منبع: tools/v7dini (اسکریپت تولید) و docs/textbook-sources-1406.md
 */
object DiniEnglishBookIndex1406 {
    private val book: Map<String, Int> = mapOf(
        "dini1-01" to 1,
        "dini1-02" to 2,
        "dini1-03" to 3,
        "dini1-04" to 4,
        "dini1-05" to 5,
        "dini1-06" to 6,
        "dini1-07" to 7,
        "dini1-08" to 8,
        "dini1-09" to 9,
        "dini1-10" to 10,
        "dini1-11" to 11,
        "dini1-12" to 12,
        "dini1-13" to 13,
        "dini1-14" to 14,
        "dini3-01-hasti-bakhsh" to 1,
        "dini3-02-yegane-bi-hamta" to 2,
        "dini3-03-towhid-va-sabk-zendegi" to 3,
        "dini3-04-faghat-baraye-to" to 4,
        "dini3-05-qodrat-parvaz" to 5,
        "dini3-06-sonnathaye-khodavand-dar-zendegi" to 6,
        "dini3-07-dar-gero-kar-khish" to 7,
        "dini3-08-bazgasht" to 8,
        "dini3-09-zendegi-dar-donyaye-emruz-va-amal-be-ahkam-elahi" to 9,
        "dini3-10-payehaye-ostovar" to 10,
        "dini3-11-asr-shokoufai" to 11,
        "dini3-12-negahi-be-tamadon-jadid" to 12,
        "dini3-13-masouliyat-bozorg-ma" to 13
    )

    val aliases: Map<String, String> = mapOf(
        "dini1-01-hadaf-zendegi" to "dini1-01",
        "dini1-02-qodrat-parvaz" to "dini1-02",
        "dini1-03-be-sooye-javedanegi" to "dini1-04",
        "dini1-04-ayandeye-rowshan" to "dini1-05",
        "dini1-05-manzelgahe-baad" to "dini1-06",
        "dini1-06-vagheye-bozorg" to "dini1-07",
        "dini1-07-farjam-kar" to "dini1-08",
        "dini1-08-ahang-safar" to "dini1-09",
        "dini1-09-etemad-bar-oo" to "dini1-10",
        "dini1-10-yari-az-do-yar-aziz" to "dini1-12",
        "dini1-11-fazilat-arastegi" to "dini1-13",
        "dini1-12-payam-pooshidegi" to "dini1-14",
        "dini_10_ch1_purpose_creation_theology" to "dini1-01",
        "dini_10_ch2_death_barzakh_hereafter" to "dini1-05",
        "dini_10_ch3_friendship_ethics_society" to "dini1-07",
        "dini_01_grade10_1403_complete" to "dini1-01",
        "dini_01_tawheed_degrees" to "dini3-02-yegane-bi-hamta",
        "dini_04_divine_laws_sunan_barzakh" to "dini3-06-sonnathaye-khodavand-dar-zendegi",
        "dini_11_ch1_divine_guidance_quran_prophet" to "dini2-01-hedayat-elahi",
        "dini_11_ch2_imamate_ghadir_velayat" to "dini2-07-emamat-tadavom-resalat",
        "dini_11_ch3_imams_life_ghaybat_velayat" to "dini2-11-jahad-dar-rastaye-velayat-zaheri",
        "dini_02_grade11_1404_complete" to "dini2-01-hedayat-elahi",
        "dini_03_grade12_1405_complete" to "dini3-01-hasti-bakhsh",
        "dini3-01-qaza-qadar" to "dini3-05-qodrat-parvaz",
        "dini3-02-sonnat-elahi" to "dini3-06-sonnathaye-khodavand-dar-zendegi",
        "dini3-03-towbe" to "dini3-08-bazgasht",
        "dini3-04-donyaye-emruz" to "dini3-09-zendegi-dar-donyaye-emruz-va-amal-be-ahkam-elahi"
    )

    fun owns(id: String): Boolean = book.containsKey(id)
    fun isRetired(id: String): Boolean = id in aliases
    fun bookLessonNum(id: String): Int? = book[id]
}
