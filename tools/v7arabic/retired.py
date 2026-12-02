# درس‌های عربی قدیمی (تکراری، نادرست یا خارج از کتاب‌های زبان قرآن ۱ تا ۳) → درس کتاب‌محور v7.
# فهرست کامل ۱۲۵ درس عربی پیش از v7 در docs/textbook-sources-1406.md (بخش عربی) آمده است.
AR10 = {1: "ar1406-01-word-types-sigha", 2: "ar1406-02-past-present-tenses", 3: "ar1406-03-mujarrad-mazeed-1",
        4: "ar1406-04-mazeed-2", 5: "ar1406-05-lesson5-nominal-sentence", 6: "ar10-06-lesson6-majhool-naeb-fael",
        7: "ar10-07-lesson7-moshtaghat", 8: "gap-ar-01"}
AR11 = {1: "arabi2-01-tafzil-makan", 2: "arabi2-l2-ism-fael-mafool-mobalegha", 3: "arabi2-03-osloob-shart",
        4: "arabi2-l4-marefeh-nakereh-mozare", 5: "arabi2-06-moqarebeh-vasfiyeh", 6: "arabi2-05-mozare-mansoob-majzoom",
        7: "arabi2-04-afaal-naqeseh"}
AR12 = {1: "ar12-01-lesson1-la-nafy-jins", 2: "ar12-02-lesson2-hal", 3: "ar12-03-lesson3-istithna-tamyiz",
        4: "ar12-04-lesson4-5-monada-mafoul-ialal", 5: "ar12-05-lesson5-monada"}
a, b, c = AR10, AR11, AR12
ALIASES = {
    "arabic_step01_alphabet_diacritics_nouns": a[1], "arabic_0000_absolute_zero_7th_to_12th_khodemoni": a[1],
    "arabic_01_word_types_pronouns": a[1], "arabic_step03_complete_14_sigha_tables": a[1], "arabic_00_sigha_hand_code": a[1],
    "arabic_000_bismillah_mastery": a[1], "arabic_visual_persian_mastery": a[1], "site-sub-02": a[1],
    "arabic_01b_numbers_time_nouns": a[2], "arabi2-02-adad-madood": a[2],
    "arabic_step06_all_8_abwab_master_table": a[3], "arabic_02_verbs_abwab": a[3],
    "ar1406-06-lesson5-verbal-sentence": a[5],
    "arabic_06_konkoor_100_tables_and_traps": a[6],
    "arabic_02_feal_bab_majhool": a[7], "ar-gap-majhul-madi": a[7], "ar-gap-majhul-mudare": a[7], "ar-gap-naeb-fael": a[7],
    "ar-practice-01-arabi1-lesson8-jar-majroor": a[8],
    "arabic_11_ch1_tafzeel_makan_zaman": b[1],
    "arabic_02b_derived_nouns_qaleb": b[2], "ar-practice-02-arabi2-lesson2-ism-zaman-talmih": b[2],
    "arabic_11_ch2_shart_and_naqeseh": b[3], "arabic_03b_grade11_shart_naqeseh_vasf": b[3],
    "ar-practice-03-arabi2-lesson4-marefeh-nakereh": b[4], "arabic_05_konkoor_translation_keys": b[4], "ar-zero-06": b[4],
    "arabic_11_ch3_moqarabeh_vasfiyeh_huruf": b[5], "ar-practice-04-arabi2-lesson5-6-madi-huruf": b[5],
    "arabi2-08-horoof-moshabaha": c[1], "arabic_04_mnemonics_final20": c[1],
    "arabic_03_grade12_rules": c[2], "ar-practice-05-arabi3-l1-2": c[2], "ar12-06-lesson6-ialal-tahlil-sarfi": c[2],
    "arabic_04_grade12_istisna_hasr_hal": c[3], "ar-practice-06-arabi3-l3-4": c[3], "arabic_ultra_fast_techniques": c[3],
    "arabic_step11_mansoobat_estisna_monada_table": c[4], "ar12-04-lesson4-standalone-mansoobat": c[4],
    "ar-zero-01": a[1], "ar-zero-02": a[1], "ar-zero-03": a[5], "ar-zero-04": a[5], "ar-zero-05": a[1],
    "found1406-ar-01-alphabet-reading": a[1], "found1406-ar-02-sigha-what-is": a[1], "found1406-ar-03-pronouns": a[1],
    "found1406-ar-04-demonstratives": a[1], "found1406-ar-05-gender-number": a[1], "found1406-ar-06-numbers": a[2],
    "found1406-ar-07-past-tense": a[1], "found1406-ar-08-present-tense": a[1], "found1406-ar-09-imperative": a[1],
    "found1406-ar-10-nominal-sentence": a[5], "found1406-ar-11-verbal-sentence": a[5], "found1406-ar-12-translation": a[8],
    "found1406-ar-13-reading-text": a[1],
}
for i in ("01", "02", "03", "04", "05", "06"):
    ALIASES["ar-tip-" + i] = c[1]
MID = """mid7-practice-12-arabic01-alphabet mid8-practice-12-arabic-02-03 mid8-practice-13-arabic-04-05
mid9-practice-14-arabic-03-friendship-bridge mid9-practice-15-arabic-05-hope mid9-practice-16-arabic-08-taxi-dialogue
mid8-arabic-01-review-7 mid8-arabic-02-importance-arabic mid8-arabic-04-new-experience mid8-arabic-05-friendship
mid8-arabic-06-travel mid8-arabic-07-earth-wide mid8-arabic-08-self-reliance mid8-arabic-09-science-trip
mid9-arabic-01-review mid9-arabic-02-safe-crossing mid9-arabic-03-friendship-bridge mid9-arabic-04-patience-key
mid9-arabic-05-hope mid9-arabic-06-life-change mid9-arabic-07-fruit-of-effort mid9-arabic-08-taxi-dialogue
mid9-arabic-09-health-texts mid9-arabic-10-soleimani-letter mid7-arabic-01-alphabet mid7-arabic-02-greetings
mid7-arabic-03-language mid7-arabic-04-gender mid7-arabic-05-dual mid7-arabic-06-plural-demonstrative mid7-arabic-07-hal-hamza
mid7-arabic-08-man mid7-arabic-09-ma mid7-arabic-10-ayna mid7-arabic-12-daily-conversation
mid7-arabic-13-past-first-second-singular mid7-arabic-14-mother-son-third-singular mid7-arabic-15-first-person-plural-phone
mid7-arabic-16-second-person-plural-village mid7-arabic-17-arbaeen-story-third-plural""".split()
for m in MID:
    ALIASES[m] = a[1]
for m in ("mid7-practice-13-arabic11-kam-numbers", "mid7-arabic-11-kam-numbers", "mid8-arabic-03-future-job", "mid8-arabic-10-wisdoms"):
    ALIASES[m] = a[2]
ALIASES["arabi2-07-jomleh-vasfiyeh"] = b[5]  # ChapterSpec در HighSchoolMissingChaptersComplete1406

# v7 «پایه از صفر مطلق — عربی» (ar0.py): درس‌های قدیمیِ پایه‌ای (الفبا، ضمیر، صیغه، عدد، جمله، ترجمه) حالا به درس پایهٔ هم‌موضوع می‌رسند،
# نه به درس ۱ عربی دهم؛ پیشرفت ذخیره‌شدهٔ آن‌ها همان‌جا می‌نشیند.
from ar0 import ID as Z
ALIASES.update({
    "arabic_step01_alphabet_diacritics_nouns": Z[1], "arabic_0000_absolute_zero_7th_to_12th_khodemoni": Z[1],
    "mid7-arabic-01-alphabet": Z[1], "mid7-practice-12-arabic01-alphabet": Z[1], "ar-zero-01": Z[1],
    "found1406-ar-01-alphabet-reading": Z[1], "found1406-ar-13-reading-text": Z[2],
    "arabic_01_word_types_pronouns": Z[4], "mid7-arabic-04-gender": Z[4],
    "found1406-ar-04-demonstratives": Z[5], "found1406-ar-05-gender-number": Z[5],
    "mid7-arabic-05-dual": Z[5], "mid7-arabic-06-plural-demonstrative": Z[5],
    "found1406-ar-03-pronouns": Z[6], "ar-zero-02": Z[6],
    "arabic_step03_complete_14_sigha_tables": Z[7], "arabic_00_sigha_hand_code": Z[7], "arabic_000_bismillah_mastery": Z[7],
    "found1406-ar-02-sigha-what-is": Z[7], "found1406-ar-07-past-tense": Z[7], "mid7-arabic-13-past-first-second-singular": Z[7],
    "found1406-ar-08-present-tense": Z[8], "found1406-ar-09-imperative": Z[9],
    "ar-zero-06": Z[10],
    "found1406-ar-06-numbers": Z[11], "mid7-arabic-11-kam-numbers": Z[11], "mid7-practice-13-arabic11-kam-numbers": Z[11],
    "found1406-ar-10-nominal-sentence": Z[12], "found1406-ar-11-verbal-sentence": Z[12], "found1406-ar-12-translation": Z[12],
    "ar-zero-03": Z[12], "ar-zero-04": Z[12], "ar-zero-05": Z[12],
})
