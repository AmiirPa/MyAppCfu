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
}


def _active():
    return [b for b in BY_BOOK if os.path.exists(os.path.join(_HERE, b + ".py"))]


RETIRED = sorted({old for b in _active() for old in BY_BOOK[b]})
ALIASES = {old: new for b in _active() for old, new in BY_BOOK[b].items() if new}
