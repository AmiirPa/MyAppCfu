#!/usr/bin/env python3
"""Arithmetic checks for tools/practice_bank/math_gaps.py (run: python3 -P tools/practice_bank/verify_gaps.py; -P because math.py here shadows the stdlib)."""
from fractions import Fraction as F
import statistics as st

def roots(a, b, c):
    d = b * b - 4 * a * c
    r = d ** 0.5
    return sorted({(-b - r) / (2 * a), (-b + r) / (2 * a)})

checks = []
def ok(name, cond):
    checks.append((name, bool(cond)))

# math1-f1-d1
ok("5x-3=2x+9 -> 4", 5 * 4 - 3 == 2 * 4 + 9)
ok("x(x+1)=56 -> 7,-8", roots(1, 1, -56) == [-8, 7])
ok("x^2=7x -> 0,7", roots(1, -7, 0) == [0, 7])
ok("2(2x+x)=30 -> 5", 2 * (2 * 5 + 5) == 30)
ok("2x^2=36 -> 18", 2 * 18 == 36)
# math1-f1-d3
ok("(x^2-16)/(x-4)", roots(1, 0, -16) == [-4, 4])
ok("8/x+x=6 -> 2,4", roots(1, -6, 8) == [2, 4] and all(abs(8 / x + x - 6) < 1e-9 for x in (2, 4)))
ok("(3+a)/2=2 -> a=1", F(3 + 1, 3 - 1) == 2)
ok("5/x=1/2 -> 10", F(5, 10) == F(1, 2))
ok("6/t=12 -> 30min", F(6, 12) * 60 == 30)
# math1-f2-d3
ok("slope (2,5),(6,13)", F(13 - 5, 6 - 2) == 2)
ok("-2x+8=0 -> 4", -2 * 4 + 8 == 0)
ok("taxi", 4 * 10 + 15 == 55)
ok("y=3x+b through (1,5)", 5 - 3 == 2)
# math1-f4-d1
ok("15/60*360", F(15, 60) * 360 == 90)
ok("144/360*200", F(144, 360) * 200 == 80)
d = [3, 5, 6, 8, 10, 12, 15]
ok("median 8", st.median(d) == 8)
ok("Q1=5 Q3=12", st.median(d[:3]) == 5 and st.median(d[4:]) == 12)
ok("range 19", 20 - 1 == 19)
# math2-f1-d2
ok("invariant sum 1..4", sum([1, 2, 3, 4]) == 10)
ok("2x^2=6x -> 0,3", roots(2, -6, 0) == [0, 3])
ok("(2k+1)^2 odd", all(((2 * k + 1) ** 2) % 2 == 1 for k in range(-5, 6)))
# math2-f2-d1
g = lambda x: 2 * x - 1 if x < 1 else x * x
ok("g(3)+g(-2)=4", g(3) + g(-2) == 4)
ok("a*b=15", (6 // 2) * (6 - 1) == 15)
# math3-f1-d3
d2 = [2, 3, 3, 4, 5, 5, 50]
ok("median 4", st.median(d2) == 4)
ok("mean ~10.3", abs(sum(d2) / 7 - 10.2857) < 1e-3)
ok("40->50 = 25%", F(50 - 40, 40) * 100 == 25)
# math3-f2-d1
ok("a10=23", 2 * 10 + 3 == 23)
a = 20
for _ in range(3):
    a -= 4
ok("a4=8", a == 8)
fib = [1, 1]
while len(fib) < 8:
    fib.append(fib[-1] + fib[-2])
ok("fib8=21", fib[7] == 21)
ok("2^n", [2 ** n for n in range(1, 5)] == [2, 4, 8, 16])
# math3-f3-d3
ok("5^0+5^1", 5 ** 0 + 5 ** 1 == 6)
ok("2e6*1.1^2", round(2_000_000 * 1.1 ** 2) == 2_420_000)
ok("5e4*0.98^2", round(50_000 * 0.98 ** 2) == 48_020)
ok("2^6", 2 ** 6 == 64)

bad = [n for n, c in checks if not c]
print("checks:", len(checks), "failed:", bad)
raise SystemExit(1 if bad else 0)
