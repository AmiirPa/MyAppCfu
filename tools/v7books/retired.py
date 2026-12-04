# v7 «کتاب دقیق ۱۴۰۶» — درس‌های قدیمی فلسفه، منطق، روان‌شناسی، اقتصاد و ریاضی که با درس‌های کتاب‌محور جایگزین شده‌اند.
#
# BY_BOOK[book] = { old_id: new_id | None }
#   new_id  → شناسهٔ قدیمی به درس کتاب‌محور نگاشت می‌شود (نشانک، پیشرفت، پیوندها) و درس قدیمی از فهرست حذف می‌شود.
#   None    → درس قدیمی تکراری/نادرست است و بدون جانشین مستقیم حذف می‌شود.
# فقط کتاب‌هایی که منبعشان (tools/v7books/<book>.py) وجود دارد اعمال می‌شوند؛ پس تا کتابی نوشته نشده،
# درس‌های قدیمی همان درس از برنامه حذف نمی‌شوند.
# شناسه‌هایی که درس کتاب‌محور دوباره از آن‌ها استفاده می‌کند (شناسهٔ پایدار) هرگز حذف نمی‌شوند (gen.py کم می‌کند).
import os

_HERE = os.path.dirname(os.path.abspath(__file__))

BY_BOOK = {
    "logic10": {
        # جمع‌بندی‌های چنددرسی و درس‌های تکراری منطق دهم
        "logic_10_lesson1_2_concepts_terms": "logic10-01-manatigh-meaning",
        "logic_10_lesson3_4_relations_five_universals": "logic10-03-mafhoom-mesdagh",
        "logic_10_lesson5_definitions": "logic10-04-tarif",
        "philo_01_logic_concepts_definitions": "logic10-01-manatigh-meaning",
        "philo_02_logic_propositions_square": "logic10-07-taghabol-aks",
        "philo_03_logic_syllogism_conditional": "logic10-08-ghiyas-eghterani",
        "logic_phil_complete_mastery": "logic10-07-taghabol-aks",
        "phil_00_khodemoni_logic_10_complete": "logic10-01-manatigh-meaning",
        "phil_01_logic_concepts_five_universals": "logic10-03-mafhoom-mesdagh",
        "phil_02_logic_propositions_square": "logic10-07-taghabol-aks",
        "phil_03_logic_syllogisms_fallacies": "logic10-08-ghiyas-eghterani",
        "logic1406-01-definitions-deep": "logic10-04-tarif",
        "logic1406-02-propositions-square-conversion": "logic10-07-taghabol-aks",
        "logic1406-03-syllogism-reasoning": "logic10-08-ghiyas-eghterani",
        "logic1406-04-fallacies-deep": "logic10-10-sanjeshgari",
        "logic1406-05-esteghra-tamsil": "logic10-05-estedlal-esteghrayi",
        "logic-tip-01": "logic10-01-manatigh-meaning",
        "philo_07_mnemonics_final20": None,
        # منطق «بنیادین»: همان ده درس کتاب با مثال‌های نادقیق؛ کتاب منطق دهم خودش از صفر شروع می‌کند
        "found1406-logic-01-think": "logic10-01-manatigh-meaning",
        "found1406-logic-02-word-meaning": "logic10-02-lafz-delalat",
        "found1406-logic-03-concept": "logic10-03-mafhoom-mesdagh",
        "found1406-logic-04-definition": "logic10-04-tarif",
        "found1406-logic-05-proposition": "logic10-06-ghaziyeh-hamli",
        "found1406-logic-06-reasoning": "logic10-05-estedlal-esteghrayi",
        "found1406-logic-07-syllogism": "logic10-08-ghiyas-eghterani",
        "found1406-logic-08-induction-analogy": "logic10-05-estedlal-esteghrayi",
        "found1406-logic-09-fallacies": "logic10-10-sanjeshgari",
        "found1406-logic-10-workshop": "logic10-10-sanjeshgari",
        # درس‌های «تمرین کتاب» که حالا تمرین‌هایشان در خود درس و بانک تمرین است
        "phil-logic-practice-07-logic-dars1-tarazoo-andishe": "logic10-01-manatigh-meaning",
        "phil-logic-practice-08-logic-dars2-lafz-mana": "logic10-02-lafz-delalat",
        "phil-logic-practice-09-logic-dars3-mafhum-mesdagh": "logic10-03-mafhoom-mesdagh",
    },
    "econ10": {
        "gdp1406-01-what-is-gdp": "eco-new-11-roshd-pishraft",
        "gdp1406-02-gdp-calculation-nominal-real": "eco-new-11-roshd-pishraft",
        "econ_full_math_mastery": "eco-new-11-roshd-pishraft",
        "econ_10_ch2_market_supply_demand": "eco-new-05-bazar",
        "econ_10_ch4_trade_exchange_resilience": "eco-new-07-tejarat-beynolmelal",
        "eco-quick-01": "eco-new-11-roshd-pishraft",
        "eco-quick-02": "eco-new-09-tavarom",
        "eco-quick-03": "eco-new-08-rokud-bikari-faqr",
        "eco-quick-04": "eco-new-05-bazar",
        "eco-quick-05": "eco-new-06-naghsh-dolat",
        "eco-quick-06": "eco-new-11-roshd-pishraft",
        "eco1406-01-what-is-economics": "eco-new-03-osul-entekhab-dorost",
        "eco1406-02-opportunity-cost-ppf-deciles": "eco-new-04-marz-emkanat-tolid",
        "eco1406-03-money-functions-types": "eco-new-09-tavarom",
        "eco1406-04-banking-inflation-unemployment": "eco-new-09-tavarom",
        "econ_03_gdp_inflation_unemployment_budget": "eco-new-09-tavarom",
        "econ_01_grade10_1403_complete": "eco-new-01-kasbokar-karafarini",
        "econ_02_math_problems_shortcuts_100": "eco-new-11-roshd-pishraft",
        "found1406-soc-11-economy-basics": "eco-new-03-osul-entekhab-dorost",
        "econ_04_market_equilibrium_curves": "eco-new-05-bazar",
        "econ_05_tax_gini_distribution": "eco-new-06-naghsh-dolat",
        "econ-practice-02-ch1-2": "eco-new-01-kasbokar-karafarini",
        "econ-practice-03-ch3-4": "eco-new-11-roshd-pishraft",
        "economics_speed_shortcuts_master": "eco-new-11-roshd-pishraft",
        "psych-econ-practice-01-eco03-tahlil": "eco-new-03-osul-entekhab-dorost",
        "site-sub-07": "eco-new-01-kasbokar-karafarini",
    },
    "math1": {
        # درس‌های قدیمی ریاضی و آمار ۱ (دهم) که حالا هر کدام یک درس کتاب‌محور دارند
        "math1-10-ch1-quadratic-master": "math1-f1-d2-hal-moadele-daraje2",
        "math_02_equations": "math1-f1-d2-hal-moadele-daraje2",
        "math10-ch2-quadratic-function": "math1-f2-d4-nemoodar-daraje2",
        "math_03_functions": "math1-f2-d1-mafhoom-tabe",
        "math_04_functions_domain": "math1-f2-d2-zabete-jabri",
        "math_06_statistics_dispersion": "math1-f3-d3-paraakandegi",
        "math_09_statistics_percentiles": "math1-f3-d3-paraakandegi",
        "math-gap-12-variance-applied": "math1-f3-d3-paraakandegi",
        "math_10_ch4_data_display": "math1-f4-d1-nemoodar-yek-motaghayyere",
        "math-practice-01-math10": "math1-f1-d1-moadele-masael-tosifi",
        # پایه‌های قدیمی ریاضی → «مرور پیش‌نیازها»ی همین کتاب (نسخهٔ قدیمی در کتابخانهٔ اختیاری می‌ماند)
        "math_03_radicals_powers": "math1-r2-alamat-tavan-radikal",
        "math_000_bismillah_mastery": "math1-z01-shomaresh-arzesh-makani",
        "math_01b_powers_radicals_identities": "math1-r3-jabr-ettehad-tajzie",
        "math_02b_sets_venn_intervals": "math1-z12-mokhtasat-majmooe",
        "math_01_signs_fractions": "math1-r1-adad-kasr-darsad",
    },
    "math2": {
        # درس‌های قدیمی ریاضی و آمار ۲ (یازدهم) → درس کتاب‌محور (نسخهٔ قدیمی در کتابخانهٔ اختیاری)
        "math2-11-ch1-logic-propositions": "math2-f1-d1-gozare-tarkib",
        "math_08_logic_propositions": "math2-f1-d1-gozare-tarkib",
        "math-practice-02-math11": "math2-f1-d1-gozare-tarkib",
        "math_11_grade11_functions_exponential": "math2-f2-d1-tavabe-sabet-chandzabete-hamani",
        "math2-11-ch2-step-abs-functions": "math2-f2-d2-tavabe-pellekani-ghadrmotlagh",
        "math_05c_grade11_functions_indices": "math2-f2-d2-tavabe-pellekani-ghadrmotlagh",
        "math11-ch2-function-operations": "math2-f2-d3-amal-rooye-tavabe",
        "math2-11-ch3-indices-interpolation": "math2-f3-d1-shakhes-amari",
        "math11-ch3-interpolation": "math2-f3-d2-seri-zamani",
        "math_07_grade12_regression_time_series": "math2-f3-d2-seri-zamani",
    },
    "math3": {
        # درس‌های قدیمی ریاضی و آمار ۳ (دوازدهم) → درس کتاب‌محور چاپ ۱۴۰۵
        "math_07_combinatorics_probability": "math3-f1-d1-shomaresh",
        "math-practice-03-math12": "math3-f1-d1-shomaresh",
        # احتمال شرطی/پیشامد مستقل در چاپ ۱۴۰۵ نیست؛ نزدیک‌ترین درس کتاب (نسخهٔ قدیمی در کتابخانهٔ اختیاری)
        "math3-12-ch1-independent-events": "math3-f1-d2-ehtemal",
        "math_10_conditional_probability": "math3-f1-d2-ehtemal",
        # رگرسیون خطی در این چاپ نیست؛ نزدیک‌ترین درس: الگوی خطی
        "math12-ch2-linear-regression": "math3-f2-d2-donbale-hesabi",
        "math_05_sequences_arithmetic": "math3-f2-d2-donbale-hesabi",
        "math_05d_sequences_arithmetic_deep": "math3-f2-d2-donbale-hesabi",
        "math_05e_sequences_geometric_deep": "math3-f3-d1-donbale-hendesi",
        "math12-ch3-nth-root-rational-power": "math3-f3-d2-risheh-nom-tavan-gooya",
        "math-gap-12-exponential-radical-equations": "math3-f3-d3-tabe-nemayi",
    },
    "phil1": {
        # فلسفه ۱ یازدهم: شناسه‌های قدیمی که درس کتاب‌محورشان شناسهٔ دیگری دارد (نسخهٔ قدیمی در کتابخانهٔ اختیاری)
        "phil1-02-rishehaye-falsafeh": "phil1-02-rishe-va-shakheha",
        # درس شکاف «آغاز تاریخی فلسفه» شاخهٔ main (BookGapLessons1406) همان درس ۴ کتاب است؛ پس از ادغام نسخهٔ main به کتابخانهٔ اختیاری می‌رود
        "phil1-04-aghaz-tarikhi-falsafeh": "phil1-04-aghaz-tarikhi",
        "phil1-04-abzarhaye-shenakht": "phil1-07-abzar-shenakht",
        "phil1-06-jahan-va-saraghaz": "phil1-06-emkan-shenakht",
        "phil1-07-zibayi-va-honar": None,  # در کتاب چاپ ۱۴۰۴ نیست
        "phil1-08-javedanegi-rooh": "phil1-10-chisti-ensan-2",
        "phil1-12-azadi-ekhtiyar-saadat": None,  # در کتاب چاپ ۱۴۰۴ نیست
        "phil1-11-ch1-socrates-plato-aristotle": "phil1-05-zendegi-bar-asas-andishe",
        "phil1-11-ch2-farabi-ibnsina-suhrawardi": "phil1-08-tarikhche-marefat",
        "phil_11_ch1_what_is_philosophy_greeks": "phil1-01-ashnayi-ba-falsafeh",
        "phil_11_ch2_epistemology_knowledge": "phil1-06-emkan-shenakht",
        "phil_04_grade11_history_epistemology": "phil1-08-tarikhche-marefat",
        "philo_04_grade11_history_epistemology": "phil1-08-tarikhche-marefat",
        "phil-logic-practice-01-phil1-dars1-chisti-falsafe": "phil1-01-ashnayi-ba-falsafeh",
        "phil-logic-practice-02-phil1-dars2-rishe-shakhe": "phil1-02-rishe-va-shakheha",
        "phil-logic-practice-03-phil1-dars4-aghaz-tarikhi": "phil1-04-aghaz-tarikhi",
        "phil-logic-practice-04-phil1-dars6-emkan-shenakht": "phil1-06-emkan-shenakht",
        "phil-logic-practice-05-phil1-dars7-abzar-shenakht": "phil1-07-abzar-shenakht",
        "phil-logic-practice-06-phil1-dars8-tarikhche-marefat": "phil1-08-tarikhche-marefat",
    },
    "phil2": {
        # درس‌های تکمیلی/جمع‌بندی قدیمی فلسفهٔ دوازدهم؛ هر کدام در یک درس کتاب‌محور ادغام شد
        "phil2-07-details-aghl-dore-jadid": "phil2-07-aghl-1",
        "phil2-08-stages-roshd-aghl": "phil2-08-aghl-2",
        "phil-tip-01": "phil2-07-aghl-1",
        "phil_05_grade12_existence_quiddity": "phil2-01-hasti-va-chisti",
        "phil_06_grade12_causality_motion_schools": "phil2-03-jahan-elli-malooli",
        "phil_07_grade12_mulla_sadra_and_theology": "phil2-06-khoda-dar-falsafe-2",
        "phil_11_ch3_islamic_philosophy_ethics": "phil2-09-aghaz-falsafeh",
        "phil-logic-practice-10-phil2-l1-6": "phil2-01-hasti-va-chisti",
        "phil-logic-practice-11-phil2-l7-12": "phil2-07-aghl-1",
    },
    "psych11": {
        # روان‌شناسی یازدهم (چاپ ۱۴۰۴): درس‌نامه‌های قدیمی/چنددرسی → درس کتاب‌محور (نسخهٔ قدیمی در کتابخانهٔ اختیاری)
        "psych_00_zero_khodemoni": "psych-z01-vazhehaye-paye",
        "psych_01_grade11_1404_complete": "psych11-book-01",
        "psych_02_sensation_memory_forgetting": "psych11-book-03",
        "psych_03_perception_attention_gestalt": "psych11-book-03",
        "psych_04_memory_forgetting_strategies": "psych11-book-04",
        "psych_11_ch1_schools_and_development": "psych11-book-01",
        "psych_11_ch3_thinking_problem_solving": "psych11-book-05",
        "psych_11_ch4_stress_mental_health": "psych11-book-08",
        "psych11-ch01-definition-methods": "psych11-book-01",
        "psych11-ch02-developmental": "psych11-book-02",
        "psych11-ch05-thinking-problem-solving": "psych11-book-05",
        "psych11-ch06-decision-cognitive-biases": "psych11-book-06",
        "psy1406-02-emotion-needs": "psych11-book-07",
        "psy1406-04-mental-health": "psych11-book-08",
        "psych1406-07-negaresh": "psych11-book-07",
        "psych1406-08-sabk-zendegi-salem": "psych11-book-08",
        "psych-tip-01": "psych11-book-01",
        # «بحران هویت و سردرگمی نقش» در درس ۲ کتاب آمده؛ مراحل هشت‌گانهٔ اریکسون نه — نسخهٔ قدیمی در کتابخانهٔ اختیاری
        "psych1406-erikson-stages": "psych11-book-02",
        "psych-practice-01-ch1-4": "psych11-book-01",
        "psych-practice-02-ch5-8": "psych11-book-05",
        "site-sub-09": "psych11-book-01",
        # خارج از کتاب چاپ ۱۴۰۴ (یادگیری/شرطی‌شدن، نظریه‌های شخصیت، روان‌شناسی تربیتی): بدون جانشین؛ با همان شناسه
        # فقط در کتابخانهٔ اختیاری می‌مانند (پیوند سؤال‌های ۱۳۹۷ به psy1406-03-personality معتبر می‌ماند)
        "psy1406-01-learning": None,
        "psy1406-03-personality": None,
        "psych1406-edu-bloom-taxonomy": None,
        "psych1406-edu-vygotsky-zpd": None,
    },
}


def _active():
    return [b for b in BY_BOOK if os.path.exists(os.path.join(_HERE, b + ".py"))]


RETIRED = sorted({old for b in _active() for old in BY_BOOK[b]})
ALIASES = {old: new for b in _active() for old, new in BY_BOOK[b].items() if new}
