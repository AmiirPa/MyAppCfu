#!/usr/bin/env python3
"""آزمون عددی مثال‌ها و پاسخ‌های نمونهٔ math0.py (پایه از صفر ریاضی). اجرا: python3 tools/step_depth/math0_check.py"""
from fractions import Fraction as F
from math import gcd, isqrt, isclose
lcm = lambda a, b: a * b // gcd(a, b)
def factor(n):
    out, p = [], 2
    while n > 1:
        while n % p == 0: out.append(p); n //= p
        p += 1
    return out
# ۱
assert [x for x in [0, 1, 7, -2, F(1, 2)] if isinstance(x, int) and x >= 1] == [1, 7]
assert len('30408') == 5 and len(set('30408')) == 4
assert 6*1000 + 0*100 + 9*10 + 2 == 6092
assert sorted([1250, 980, 1205, 1520]) == [980, 1205, 1250, 1520] and round(1250, -2) in (1200, 1300)
assert (1250 + 50) // 100 * 100 == 1300  # گرد کردن «نیم به بالا»
# ۲
assert 14 + 26 == 40 and 9 + 31 == 40 and 31 - 9 == 22
assert 6 + 9 - 4 == 11 and 11 - 6 == 5
assert 386 + 457 + 79 == 922 and 6 + 7 + 9 == 22 and 8 + 5 + 7 + 2 == 22 and 3 + 4 + 2 == 9 and 400 + 450 + 80 == 930
assert 500 - 237 == 263 and 263 + 237 == 500
# ۳
assert 6*47 == 6*40 + 6*7 == 282 and 3*4 == 12 and 7*23 == 161
assert divmod(59, 7) == (8, 3)
assert factor(84) == [2, 2, 3, 7] and 84 % 3 == 0 and 84 // 3 == 28
assert gcd(24, 36) == 12 and lcm(24, 36) == 72 and 12*72 == 24*36 == 864
assert factor(24) == [2, 2, 2, 3] and factor(36) == [2, 2, 3, 3]
# ۴
assert sorted([-4, 3, -1, 0, -7]) == [-7, -4, -1, 0, 3]
assert abs(3 - 8) - abs(-2) == 3 and abs(4 - (-6)) == 10
assert -7 + 12 - (-4) - 9 == 0
assert F((-2)*3*(-5), -6) == -5 and (-1)**2 - 4*1*(-6) == 25
# ۵
f = lambda x: 2*x**2 - 3*x; assert f(-1) == 5
assert 3 + 2*(7 - 4)**2 / 6 == 6 and (4 + 6 + 11) / 3 == 7
assert 48 / 6 * 2 == 16 and 15 - 6 + 3 - 2 == 10
# ۶
assert F(12, 30) == F(2, 5) and F(36, 48) == F(3, 4) and F(8 + 4, 8) == F(3, 2)
assert F(5, 6) - F(3, 4) == F(1, 12) and F(1, 12) + 2 == F(25, 12)
assert F(3, 5)*F(10, 9) == F(2, 3) and F(2, 3) / F(4, 3) == F(1, 2)
# ۷
assert F(407, 100) == 4 + F(7, 100)
assert F(3, 8) == F(375, 1000) and F(7, 20) == F(35, 100) and F(45, 100) == F(9, 20)
assert F(700) / 100 - F(235, 100) == F(465, 100) and F(89, 1000) < F(9, 100) < F(1, 10)
assert F(25, 10)*F(4, 100) == F(1, 10) and F(36, 100) / F(12, 100) == 3
# ۸
assert F(18, 24) == F(3, 4) and F(21, 30) == F(7, 10) and isclose(25*3.6, 90)
assert F(5400) / F(12, 100) == 45000
assert F(125, 100)*F(8, 10) == 1
assert 6*10 / 4 == 15 and F(45, 60) == F(3, 4)
assert 4*6 / 8 == 3
# ۹
assert 3**4 == 81 and 2**6 == 64 and 10**5 == 100000
g = lambda x: x**2 - 4*x; assert g(-3) == 21 and -2**4 == -16 and (-2)**4 == 16
assert 2**5*4 / 8**2 == 2
assert isclose(72**0.5, 6*2**0.5) and isqrt(49) == 7
# ۱۰
assert (lambda x: 3*x - 4)(5) == 11
h = lambda x: 2*x**2 - 3*x + 7 - x**2 + 5*x - 10
assert all(h(x) == x**2 + 2*x - 3 for x in range(-5, 6))
assert all(4*x**2 - 12*x == 4*x*(x - 3) for x in range(-5, 6))
assert all(x**2 - x - 12 == (x - 4)*(x + 3) for x in range(-5, 6)) and all(x**2 - 25 == (x - 5)*(x + 5) for x in range(-5, 6))
assert (-4) + 3 == -1 and (-4)*3 == -12
# ۱۱
assert 4*6 - 7 == 2*6 + 5 == 17 and 4*4 - 7 != 2*4 + 5 and 4*8 - 7 != 2*8 + 5 and (4*4 - 7, 2*4 + 5) == (9, 13) and (4*8 - 7, 2*8 + 5) == (25, 21)
assert 7 - 2*3 == 3*3 - 8 == 1
assert F(12, 2) + 3 == F(12, 3) + 5 == 9 and 3*12 + 18 == 2*12 + 30
assert 17 + 23 == 40 and 23 - 17 == 6
# ۱۲
assert (2*4 - 1, 6) == (7, 4 + 2)
assert 18 + 12 - 5 == 25 and 30 - 25 == 5
print('math0_check: OK')
