#!/usr/bin/env python3
"""آزمون عددی مثال‌های econ10b.py (اجرا: python3 tools/step_depth/econ10b_check.py)."""
from fractions import Fraction as F
sales = [1000, 5000, 12000, 20000]; tax = [s // 10 for s in sales]; assert tax == [100, 500, 1200, 2000]
net = [tax[0]] + [tax[i] - tax[i-1] for i in range(1, 4)]; assert net == [100, 400, 700, 800] and sum(net) == 2000 and sum(tax) == 3800
assert F(9, 100)*(1000 - 400) == 54 and F(9, 100)*1000 == 90 and F(9, 100)*400 == 36
assert (80 - 50, 120 - 100, 60 - 20) == (30, 20, 40) and 12 - 10 == 2 and 16 - 15 == 1
assert 50 - 30 == 20
assert 100*2 == 200 and 110*F(5, 2) == 275 and F(275 - 200, 200)*100 == F(75, 2) and 110*2 == 220 and F(220 - 200, 200)*100 == 10
assert 500*10 == 5000 and 550*12 == 6600 and F(6600 - 5000, 5000)*100 == 32 and 550*10 == 5500 and F(5500 - 5000, 5000)*100 == 10
assert F(60 - 50, 50)*100 == 20
assert 1200*F(60, 100) == 720
assert 10 - 4 == 6
print('econ10b_check: OK')
