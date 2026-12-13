#!/usr/bin/env python3
"""Arithmetic checks for tools/practice_bank/math_zero.py.
Run: python3 -P tools/practice_bank/verify_zero.py   (-P because math.py in this folder shadows the stdlib)
For each numeric question: the computed value must equal the CORRECT option and differ from every distractor."""
import importlib.util, os, re, sys
from fractions import Fraction as F
from math import gcd

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location("math_zero", os.path.join(HERE, "math_zero.py"))
mz = importlib.util.module_from_spec(spec); spec.loader.exec_module(mz)
Q = {q[0]: q for _, _, qs in mz.LESSONS for q in qs}

FA = str.maketrans("۰۱۲۳۴۵۶۷۸۹٫−٬", "0123456789.-,")
def num(s):
    s = s.translate(FA).replace(",", "").replace("٪", "").replace("هزار تومان", "").strip()
    if "/" in s:
        a, b = s.split("/"); return F(int(a), int(b))
    return F(s)

fails = 0; n = 0
def chk(prefix, value):
    """value: number for numeric options."""
    global fails, n
    hits = [k for k in Q if k.startswith(prefix)]
    assert len(hits) == 1, (prefix, hits)
    q, correct, distractors, _ = Q[hits[0]]
    n += 1
    good = num(correct) == F(value)
    bad = [d for d in distractors if _isnum(d) and num(d) == F(value)]
    if not good or bad:
        fails += 1; print("FAIL", q, correct, value, bad)
def _isnum(s):
    try: num(s); return True
    except Exception: return False
def chk_true(name, cond):
    global fails, n
    n += 1
    if not cond: fails += 1; print("FAIL", name)

# z01
chk("در عدد ۵۸۳", 80)
chk("عدد ۲۰٬۵۰۷", len("20507"))
chk_true("max 1010", max([1010, 999, 1001, 990]) == 1010)
chk("عدد ۴۶ را", round(46, -1))
chk_true("703 digits", int("703") == 7*100 + 0*10 + 3)
# z02
chk("حاصل ۵۸ + ۲۷", 58 + 27); chk_true("trap 75", 58 + 27 - 10 == 75)
chk("حاصل ۶۳ − ۲۸", 63 - 28)
chk("حاصل ۷۰۰ − ۳۴۵", 700 - 345)
chk("روی خط اعداد از ۵", 5 + 7 - 3)
chk("روی خط اعداد، از ۳", 11 - 3)
chk_true("92-37", 92 - 37 == 55)
chk("سارا ۸۰", 80 - 35 + 20)
# z03
chk_true("3x4", 4 + 4 + 4 == 3 * 4)
chk("حاصل ۶ × ۳۴", 6 * 34); chk_true("trap 184", 6 * 30 + 4 == 184)
chk_true("47/6", divmod(47, 6) == (7, 5))
chk_true("13 prime", all(13 % d for d in range(2, 13)) and 9 % 3 == 0 and 15 % 3 == 0)
chk_true("231 div3", 231 % 3 == 0 and all(x % 3 for x in (230, 100, 31)))
chk("ب.م.م دو عدد ۱۸", gcd(18, 24))
chk("ک.م.م دو عدد ۶", 6 * 9 // gcd(6, 9))
# z04
chk_true("max neg", max(-2, -5, -8, -10) == -2)
chk("قرینهٔ −۷", 7)
chk("حاصل |−۹|", abs(-9))
chk("حاصل (−۸) + ۳", -8 + 3)
chk("حاصل ۴ − (−۶)", 4 - (-6))
chk("حاصل (−۴) × (−۵)", (-4) * (-5))
chk("حاصل (−۱۸) ÷ ۳", F(-18, 3))
chk("دمای صبح −۳", 5 - (-3))
# z05
chk("حاصل ۳ + ۴ × ۵", 3 + 4 * 5); chk_true("trap 35", (3 + 4) * 5 == 35)
chk("حاصل (۸ − ۳) × ۲", (8 - 3) * 2)
chk("حاصل ۳۰ ÷ ۵ × ۲", F(30, 5) * 2)
chk("حاصل ۱۲ − ۴ + ۳", 12 - 4 + 3)
chk("حاصل ۲۰ − ۱۲ ÷ ۴", 20 - F(12, 4))
chk("حاصل ۳ × (۲ + (۹ − ۴))", 3 * (2 + (9 - 4)))
chk_true("mean", F(10 + 14 + 18, 3) == 14 and 10 + 14 + F(18, 3) == 30 and (10 + 14 + 18) * 3 == 126)
# r1 fractions
chk("کیکی ۶ تکهٔ", F(6 - 2, 6))
chk("ساده‌ترین شکل کسر ۱۶/۲۴", F(16, 24))
chk("حاصل ۲/۵ + ۱/۵", F(2, 5) + F(1, 5))
chk("حاصل ۱/۳ + ۱/۶", F(1, 3) + F(1, 6))
chk("حاصل ۲/۵ × ۳/۴", F(2, 5) * F(3, 4))
chk("حاصل ۳/۴ ÷ ۱/۲", F(3, 4) / F(1, 2))
chk("۲/۳ از ۶۰", F(2, 3) * 60)
# z07 decimals
chk("در عدد ۳٫۴۶۸", F(6, 100))
chk("عدد ۰٫۲۵ برابر", F(25, 100))
chk("کسر ۳/۵ به صورت", F(3, 5))
chk_true("max 0.9", max(F("0.9"), F("0.89"), F("0.099"), F("0.899")) == F("0.9"))
chk("حاصل ۲٫۵ + ۱٫۳۵", F("2.5") + F("1.35"))
chk("حاصل ۰٫۴ × ۰٫۳", F("0.4") * F("0.3"))
chk("حاصل ۵٫۸ × ۱۰۰", F("5.8") * 100)
chk("حاصل ۴٫۸ ÷ ۰٫۶", F("4.8") / F("0.6"))
# z08 percent
chk("۲۰٪ از ۱۵۰", F(20, 100) * 150)
chk("۱۲ از ۴۸", F(12, 48) * 100)
chk("۴۰٪ عددی", 20 / F(40, 100))
chk("کتابی ۲۰۰", 200 * (1 - F(25, 100)))
chk("قیمتی از ۸۰", F(100 - 80, 80) * 100)
chk("عدد ۱۰۰ را ۱۰٪", 100 * F(11, 10) * F(9, 10))
chk_true("15:25", F(15, 25) == F(3, 5))
chk("اگر x/۶", F(6 * 10, 15))
# r2 powers
chk("حاصل ۲⁴", 2 ** 4)
chk("حاصل (−۲)³", (-2) ** 3)
chk("حاصل −۳²", -(3 ** 2))
chk("حاصل ۹⁰", 9 ** 0)
chk_true("3^2*3^3", 3 ** 2 * 3 ** 3 == 3 ** 5)
chk("حاصل ۲⁻²", F(1, 2 ** 2))
chk("حاصل √۸۱", 9); chk_true("9^2", 9 ** 2 == 81)
chk_true("sqrt45", 3 ** 2 * 5 == 45)
# r3 algebra (checked at several x values)
xs = [F(-3), F(0), F(1), F(2), F(7, 2)]
chk("مقدار ۴x − ۳", 4 * 5 - 3)
chk_true("6x+2-4x+5", all(6*x + 2 - 4*x + 5 == 2*x + 7 for x in xs))
chk_true("3(x-4)", all(3*(x - 4) == 3*x - 12 for x in xs))
chk_true("8x+12", all(8*x + 12 == 4*(2*x + 3) for x in xs) and not all(8*x + 12 == 2*(4*x + 3) for x in xs))
chk_true("(x+3)^2", all((x + 3)**2 == x**2 + 6*x + 9 for x in xs) and not all((x + 3)**2 == x**2 + 9 for x in xs))
chk_true("x^2-16", all(x**2 - 16 == (x - 4)*(x + 4) for x in xs) and not all(x**2 - 16 == (x - 4)**2 for x in xs))
# r4 equations
def solve(a, b, c, d):  # a x + b = c x + d
    return F(d - b, a - c)
chk("جواب معادلهٔ x + ۹ = ۱۴", solve(1, 9, 0, 14))
chk("جواب معادلهٔ ۵x = ۳۵", solve(5, 0, 0, 35))
chk("جواب معادلهٔ ۲x + ۳ = ۱۵", solve(2, 3, 0, 15))
chk("جواب معادلهٔ ۶x − ۴ = ۲x + ۱۲", solve(6, -4, 2, 12))
chk("جواب معادلهٔ ۲(x − ۱) = ۱۰", solve(2, -2, 0, 10))
chk("جواب معادلهٔ x/۴ − ۲ = ۳", solve(F(1, 4), -2, 0, 3))
chk("جواب معادلهٔ ۱۲ − x = ۴", solve(-1, 12, 0, 4))
chk("سه برابر عددی به اضافهٔ ۲", solve(3, 2, 0, 29))
# z12
chk("اگر (a ، ۴)", 6 + (4 + 1))
chk("در کلاسی ۱۸ نفر", 18 + 12 - 5)
chk_true("sets", {1, 2, 4} & {2, 4, 6} == {2, 4} and {1, 2, 4} | {2, 4, 6} == {1, 2, 4, 6})

# ---- numeric questions in the other *_zero banks (economics, history, geography) ----
for _name in ("economics_zero", "history_zero", "geography_zero"):
    _sp = importlib.util.spec_from_file_location(_name, os.path.join(HERE, _name + ".py"))
    _m = importlib.util.module_from_spec(_sp); _sp.loader.exec_module(_m)
    for _, _, _qs in _m.LESSONS:
        for _q in _qs:
            assert _q[0] not in Q, ("duplicate question across banks", _q[0])
            Q[_q[0]] = _q
def num_unit(s):
    s = s.translate(FA).replace(",", "")
    m = re.search(r"-?\d+(\.\d+)?", s)
    return F(m.group(0))
def chk_u(prefix, value, unit_word=None):
    """numeric options carrying a unit word; compares the number and, if given, that the unit word appears."""
    global fails, n
    hits = [k for k in Q if k.startswith(prefix)]
    assert len(hits) == 1, (prefix, hits)
    q, correct, distractors, _ = Q[hits[0]]
    n += 1
    ok = num_unit(correct) == F(value) and (unit_word is None or unit_word in correct)
    clash = [d for d in distractors if re.search(r"\d|[۰-۹]", d) and num_unit(d) == F(value) and (unit_word is None or unit_word in d)]
    if not ok or clash:
        fails += 1; print("FAIL", q, correct, value, clash)
# economics
chk_u("بقالی ۵۰ نان", 50 * 10, "هزار")
chk_u("مغازه‌ای ۹۰۰ هزار", 900 - 600, "هزار")
chk_u("دکه‌ای ۴۰۰ هزار", abs(400 - 550), "زیان"); chk_true("loss", 400 - 550 < 0)
# history
chk("از ۶۰۰ ق.م تا ۴۵۰ ق.م", 600 - 450)
chk("از ۱۵ ق.م تا ۲۰ میلادی", 15 + 20 - 1)
chk_true("1405 -> 15th", 1405 // 100 + (0 if 1405 % 100 == 0 else 1) == 15)
chk_true("850 -> 9th", 850 // 100 + (0 if 850 % 100 == 0 else 1) == 9)
chk_true("800 BC oldest", max(800, 500, 100) == 800)
chk("رویدادی در تیر ۱۳۶۰", 1360 + 621)
chk("رویدادی در بهمن ۱۳۵۷", 1357 + 622)
chk("هجرت پیامبر (ص) در تقویم میلادی", 622)
chk_true("1324q vs 1288sh", round((1324 * F(32, 33)) + 622) < 1288 + 621)
chk_true("1324q approx 1906 per lesson", abs((1324 * F(32, 33)) + 622 - 1906) < 2)
# geography
chk_u("روی نقشه‌ای با مقیاس ۱:۱۰۰٬۰۰۰", F(5 * 100000, 100000), "کیلومتر")
chk_u("در مقیاس ۱:۵۰٬۰۰۰", F(6 * 50000, 100000), "کیلومتر")
chk_true("100000cm=1km", 100000 // 100 // 1000 == 1)
chk_true("largest scale 1:20000", min(20000, 200000, 2000000, 10000000) == 20000)
chk_true("200km/4cm", 200 * 100000 // 4 == 5000000)
chk_true("deg->min", 60 // (360 // 24) == 4)
chk_true("45E vs 55E", (55 - 45) * 4 == 40)
chk_true("20E vs 10W at 9", 9 - (20 + 10) * 4 // 60 == 7 and (20 + 10) * 4 % 60 == 0)
chk_true("London 10 -> Iran 13:30", F(52.5) * 4 == 210 and 10 * 60 + 210 == 13 * 60 + 30)
chk_u("شهری ۶۰۰٬۰۰۰ نفر", 600000 // 200)

print("checks", n, "failures", fails)
sys.exit(1 if fails else 0)
