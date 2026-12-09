#!/usr/bin/env python3
"""آزمون عددی مثال‌ها و پاسخ‌های نمونهٔ math13.py (اجرا: python3 tools/step_depth/math13_check.py)."""
from fractions import Fraction as F
from math import comb, perm, isclose, sqrt
import statistics as st
def roots(a, b, c):
    d = b*b - 4*a*c; r = sqrt(d); return sorted([(-b - r)/(2*a), (-b + r)/(2*a)])
def quart(xs):  # قرارداد کتاب: Q1/Q3 میانهٔ نیمه‌های پیش و پس از میانه
    xs = sorted(xs); n = len(xs); h = n // 2
    lo, hi = xs[:h], xs[h + (n % 2):]
    return st.median(lo), st.median(xs), st.median(hi)
# math1 f1
assert 3*(5-2) == 5+4
x = F(99)*4/11; assert x == 36 and 36+36+18+9+1 == 100
assert 3*12+12 == 2*(12+12)
assert roots(1,-1,-12) == [-3, 4]
assert roots(2,-3,-2) == [-0.5, 2] and 9+16 == 25
assert 3+2-5 == 0 and isclose(roots(3,2,-5)[0], -5/3) and 4+60 == 64
assert roots(1,3,-40) == [-8, 5] and 5*8 == 40
assert (lambda x: (x-3)*(2*x+1))(3) == 0 and (lambda x: 2*x*x-5*x-3)(F(-1,2)) == 0
assert F(25,10)/15 == F(1,6) and F(1,6)*60 == 10
assert roots(1,-5,6) == [2, 3]
assert (lambda a: F(a+1,3))(2) == 1 and (lambda x: F(2*x+1, x+2))(1) == 1
assert (lambda a: F(2+a, 2-1))(1) == 3 and F(2+1, 2-1) == 3
# f2
f = lambda x: 2*x-1; assert f(3) == 5 and f(-2) == -5 and f(4) == 7
g = lambda x: x*x-3*x; assert g(-1) == 4 and g(0) == 0 and g(3) == 0
assert 8000*5+20000 == 60000
ys = [5,8,11,14]; assert all(3*x+2 == y for x, y in zip([1,2,3,4], ys))
assert all(-2*x+7 == y for x, y in zip([0,1,2,3], [7,5,3,1]))
h = lambda x: x*x-4*x+3; assert h(0) == 3 and h(1) == 0 and h(3) == 0 and h(2) == -1 and h(4) == 3
assert (lambda x: -2*x*x+8*x)(4) == 0
assert (lambda x: 2*x*x+8*x+5)(-2) == -3 and -8/4 == -2
assert (lambda x: x*(10-x))(5) == 25
assert (lambda x: -x*x+6*x-5)(3) == 4
# f4
assert [10*360//40, 14*360//40, 16*360//40] == [90, 126, 144] and 90+126+144 == 360
assert 72*50/360 == 10
assert quart([2,4,5,7,8,9,11]) == (4, 7, 9) and 11-2 == 9
assert quart([3,1,8,6,4,10,7]) == (3, 6, 8)
# math2
assert 2**3 == 8
assert roots(1,-10,24) == [4, 6] and 4*2+12 == 5*4 and 6*3+12 == 5*6
assert 7+14-5 == 16
for k in range(5):
    n = 2*k; assert (n*n) % 2 == 0
assert 1+2+3+4+5 == 15
assert (lambda x: abs(x-1)+2)(-2) == 5 and abs(-3) == 3
assert (lambda x: (x+1)*(x-2))(5) == 5*5-5-2
assert (lambda x: 40*x - (15*x+500))(20) == 0
assert 1500*200 + 70000*80 == 5900000 and 1000*200 + 50000*80 == 4200000 and round(5900000/4200000*100, 1) == 140.5
assert 3000*10+6000*4 == 54000 and 2000*10+5000*4 == 40000 and 54000/40000*100 == 135
assert (150-120)/120*100 == 25 and isclose(1/1.25, 0.8) and (150-125)/125*100 == 20
assert 18/(18+132)*100 == 12 and round(72/1.8**2, 1) == 22.2 and isclose(0.4*(15+10), 10) and isclose(64/1.6**2, 25)
# f2 functions
import math
assert math.floor(-1.2) + math.floor(1.2) == -1 and math.floor(-0.5) == -1
# math3
assert perm(8,2) == 56 and comb(8,2) == 28 and comb(7,3) == comb(7,4) == 35 and perm(9,3) == 504 and comb(10,4) == 210
assert 6*2*2 == 24
dice = [(a, b) for a in range(1,7) for b in range(1,7)]
assert F(sum(a+b == 7 for a, b in dice), 36) == F(1,6)
assert F(sum(a+b == 10 for a, b in dice), 36) == F(1,12)
assert 1 - F(sum(a != 6 and b != 6 for a, b in dice), 36) == F(11,36)
assert 1 - F(1,8) == F(7,8)
d = [3,4,4,5,5,6,40]; assert sum(d) == 67 and st.median(d) == 5 and quart(d)[0] == 4 and quart(d)[2] == 6 and 40-3 == 37
d = [10,12,12,13,14,15,100]; assert sum(d) == 176 and st.median(d) == 13 and round(176/7, 1) == 25.1
fib = [1,1]
while len(fib) < 10: fib.append(fib[-1]+fib[-2])
assert fib[7] == 21 and fib[9] == 55 and 2**5 == 32 and 2**6 == 64
assert 60+90*5 == 510 and 60+90 == 150 and (99-7) % 4 == 0 and (99-7)//4 + 1 == 24
assert (22-10)/4 == 3 and 10-2*3 == 4 and all(3*n+1 == v for n, v in [(3,10),(7,22)]) and 5+19*(-2) == -33
assert roots(1,19,-290) == [-29, 10] and 10*(2*20+9*2)/2 == 290 and 100*101//2 == 5050
assert 3+9*4 == 39 and 10*(3+39)/2 == 210
assert 3*2**5 == 96 and 48/6 == 8 and 6/2 == 3 and 81*F(1,3)**5 == F(1,3)
assert 100*F(1,2)**3 == 12.5 and isclose(20000000*0.9**2, 16200000) and isclose(200*1.05**2, 220.5)
assert 2**5*2**3//2**6 == 4 and (3**2)**3//3**4 == 9 and 5**3*5**4//5**5 == 25 and 6**3//2**3 == 27
assert 2**4 == 16 and (-3)**3 == -27 and 3**4 == 81 and (-2)**5 == -32
assert round(8**(2/3)) == 4 and round(16**0.75) == 8 and round(4**1.5) == 8 and round(32**0.6) == 8 and round(25**1.5) == 125
assert 3**8 == 6561 and 3**16 == 43046721 and 2**10 == 1024 and 2**8 == 256
assert round(10000000*1.14**2) == 12996000 and round(1000000*0.99**2) == 980100 and round(5000000*1.1**3) == 6655000
print('math_check: OK')
