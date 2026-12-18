#!/usr/bin/env python3
"""آزمون عددی مثال‌ها و پاسخ‌های نمونهٔ math_rest.py (اجرا: python3 tools/step_depth/math_rest_check.py)."""
from fractions import Fraction as F
from math import comb, perm, factorial, isclose, sqrt
import itertools, statistics as st
def roots(a, b, c):
    d = b*b - 4*a*c; r = sqrt(d); return sorted([(-b - r)/(2*a), (-b + r)/(2*a)])
def pvar(xs):
    m = F(sum(xs), len(xs)); return sum((x - m)**2 for x in xs) / len(xs)
def quart(xs):
    xs = sorted(xs); n = len(xs); h = n // 2
    return st.median(xs[:h]), st.median(xs), st.median(xs[h + (n % 2):])
# مربع کامل
assert roots(1, 6, -7) == [-7, 1] and 3**2 == 9 and 7 + 9 == 16
assert roots(1, -4, -5) == [-1, 5] and 5 + 4 == 9
# تابع
assert 2*3 - 1 == 5 and 4 - 3 == 1
assert [2*x for x in (1, 2, 3)] == [2, 4, 6]
assert (lambda x: 2*x - 4)(0) == -4 and (lambda x: 2*x - 4)(2) == 0 and (lambda x: 2*x - 4)(3) == 2
assert F(7 - 3, 2 - 0) == 2
assert F(-1 - 5, 4 - 1) == -2 and F(9 - 1, 2 - (-2)) == 2
assert -8*5 + 120 == 80 and F(120, 8) == 15 and F(110 - 30, 4) == 20
# آمار ۱
assert F(sum([4, 6, 8, 10, 12]), 5) == 8 and F(4+6+8+10+62, 5) == 18
assert F(5*12 + 18, 6) == 13 and 5*16 - 4*15 == 20
assert st.median([9, 3, 7, 1, 5, 11]) == 6 and st.median([9, 3, 7, 1, 5, 110]) == 6
assert st.median([14, 2, 8, 20, 6, 10, 4]) == 8
d = [2, 4, 4, 4, 5, 6, 6, 30]; assert st.mode(d) == 4 and st.median(d) == 4.5 and F(sum(d), 8) == F(61, 8) and float(F(61, 8)) == 7.625
assert st.multimode([3, 5, 5, 7, 7, 9]) == [5, 7]
assert sum([7, 8, 8, 9]) == 32 == sum([4, 6, 10, 12]) and 9 - 7 == 2 and 12 - 4 == 8
assert max([15, 3, 22, 9, 18]) - min([15, 3, 22, 9, 18]) == 19
assert pvar([2, 4, 6, 8, 10]) == 8 and isclose(sqrt(8), 2.828, abs_tol=0.01)
assert pvar([3, 5, 7, 9]) == 5 and isclose(sqrt(5), 2.236, abs_tol=0.01)
q = quart([1, 3, 5, 7, 9, 11, 13]); assert q == (3, 7, 11)
q2 = quart([2*x for x in [1, 3, 5, 7, 9, 11, 13]]); assert q2[2] - q2[0] == 16
q3 = quart([x + 5 for x in [1, 3, 5, 7, 9, 11, 13]]); assert q3[2] - q3[0] == 8
xs = [1, 2, 4, 7]; assert pvar([-3*x + 7 for x in xs]) == 9*pvar(xs)
assert (-3)**2 * 4 == 36 and abs(-3) * 2 == 6
# ریاضی ۲
assert roots(1, -5, 0) == [0, 5]
assert sorted({abs(x) + 1 for x in (-3, -1, 0, 1, 3)}) == [1, 2, 4]
assert sorted({x*x - 1 for x in (-2, 0, 2, 3)}) == [-1, 3, 8]
fp = lambda x: 2*x + 1 if x < 3 else x*x; assert (fp(1), fp(3), fp(5), fp(-2)) == (3, 9, 25, -3)
fq = lambda x: x - 4 if x <= 2 else 3*x; assert fq(2) + fq(4) == 10
assert 100*500 + 50*1000 == 100000 and 150*1000 == 150000
f = {1: 4, 2: 5, 3: 6}; g = {2: -1, 3: 2, 4: 0}; assert {k: f[k] + g[k] for k in f.keys() & g.keys()} == {2: 4, 3: 8}
f = {0: 3, 1: 5, 2: 7}; g = {1: 2, 2: 10, 5: 1}; assert {k: f[k] - g[k] for k in f.keys() & g.keys()} == {1: 3, 2: -3}
inc = [6, 8, 10, 12, 64]; assert F(sum(inc), 5) == 20 and st.median(inc) == 10
assert [x for x in inc if x < 10] == [6, 8] and min(inc) > 5
inc = [4, 6, 8, 10, 12, 50]; assert st.median(inc) == 9 and [x for x in inc if x < 4.5] == [4]
assert F(750 - 350, 11 - 9) == 200 and 350 + 200*(10 - 9) == 550 and abs(520 - 550) == 30
assert F(7 - 5, 6 - 2) == F(1, 2) and 5 + F(1, 2)*(5 - 2) == F(13, 2)
s = [10, 12, 15, 17, 21]; assert F(sum(s), 5) == 15 and F(21 - 15, 5 - 3) == 3 and 15 + 3*(7 - 3) == 27
s = [4, 6, 11]; assert F(sum(s), 3) == 7 and F(11 - 7, 3 - 2) == 4 and 7 + 4*(5 - 2) == 19
# ریاضی ۳
assert 3*4 == 12 and 12 + 2 == 14 and 4*5*3 == 60 and 4 + 5 + 3 == 12
n4 = [p for p in itertools.permutations('0123') if p[0] != '0']; assert len(n4) == 18 == 3*3*2*1
assert factorial(4)*factorial(2) == 48
cnt = sum(1 for p in itertools.permutations('ABCDE') if abs(p.index('A') - p.index('B')) == 1); assert cnt == 48
a = [3]; [a.append(2*a[-1] - 1) for _ in range(3)]; assert a == [3, 5, 9, 17]
a = [2*3**(n-1) for n in range(1, 7)]; assert a[:4] == [2, 6, 18, 54] and a[5] == 486
assert all(3*n + 1 == 4 + 3*(n - 1) for n in range(1, 20))
g = [3*2**k for k in range(5)]; assert sum(g) == 93 == 3*(1 - 2**5)//(1 - 2)
assert sum(2*3**k for k in range(6)) == 728
assert 2**3 == 8 and F(1, 2**2) == F(1, 4) and 3**2 == 9
# جمع‌بندی
assert perm(8, 2) == 56 and comb(8, 2) == 28 and factorial(4) == 24
assert comb(10, 2) == 45 and perm(10, 2) == 90 and comb(7, 3) == 35 == 7*6*5 // 6
d = F(26 - 11, 9 - 4); assert d == 3 and 11 - 3*d == 2 and 2 + 9*3 == 29
assert 8**2 == 4*16 and (4 + 16) / 2 == 10
d = F(31 - 7, 11 - 3); assert d == 3 and 31 + 9*d == 58 and 7 + 17*d == 58
fx = lambda x: 2*x + 1; gx = lambda x: x*x; assert fx(gx(3)) == 19 and gx(fx(3)) == 49
y = lambda x: -2*x*x + 8*x + 1; assert F(-8, -4) == 2 and y(2) == 9
xs = [1, 2, 3, 4, 5]; assert pvar([3*x + 2 for x in xs]) == 9*pvar(xs)
fx = lambda x: x - 3; gx = lambda x: 2*x*x; assert fx(gx(2)) == 5 and gx(fx(2)) == 2
# منطق: p ⇒ q ≡ ~p ∨ q ≡ ~q ⇒ ~p
imp = lambda p, q: (not p) or q
assert all(imp(p, q) == ((not p) or q) == imp(not q, not p) for p in (0, 1) for q in (0, 1))
assert any(imp(p, q) != imp(q, p) for p in (0, 1) for q in (0, 1))
# تکنیک‌ها
assert all(F(x*x - 1, x - 1) == x + 1 for x in (2, 3, 5))
opts = {'2n+1': lambda n: 2*n + 1, 'n+2': lambda n: n + 2, '3n': lambda n: 3*n, 'n2+2': lambda n: n*n + 2}
assert all(o(1) == 3 for o in opts.values()) and [k for k, o in opts.items() if o(2) == 5] == ['2n+1']
assert 2 - 5 + 3 == 0 and 2*F(-3, 2)**2 + 5*F(-3, 2) + 3 == 0 and roots(2, 5, 3) == [-1.5, -1]
assert 5 - 2 - 3 == 0 and roots(5, -2, -3) == [-0.6, 1]
assert 4 - 9 + 5 == 0 and roots(4, -9, 5) == [1, 1.25]
P = lambda x: -x*x + 10*x - 9; assert P(5) == 16 and max(P(x) for x in range(0, 11)) == 16
y = lambda x: 2*x*x - 12*x + 7; assert y(3) == -11 and min(y(x) for x in range(-10, 10)) == -11
assert st.median([2, 4, 6, 8]) == 5 and st.median([9, 2, 7, 4]) == 5.5
assert F(8 - 2, 3 - 1) == 3 and 5 - 2*1 == 3 and F(120 - 70, 20 - 10) == 5 and 70 - 5*10 == 20
print('math_rest_check: OK')
