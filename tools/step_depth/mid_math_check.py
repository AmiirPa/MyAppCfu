#!/usr/bin/env python3
"""آزمون حساب مثال‌ها و پاسخ‌های نمونهٔ mid_m7…mid_m9.py (اجرا: python3 tools/step_depth/mid_math_check.py)."""
from fractions import Fraction as F
from math import isclose, sqrt, pi
P = F(314,100)
# هفتم
assert 6*5//2 == 15 == 5+4+3+2+1 and 4+3+2+1 == 10 and 7*2+3*4 == 26 and 5*2+5*4 == 30 and 7*5+5*2 == 45
assert sum(range(1,11)) == 55 and sum(range(1,101)) == 5050 == 50*101 and sum(range(1,51)) == 1275 and 4*8 == 32 and (50-32)//3 == 6 and divmod(20-7,2) == (6,1)
assert -9-(-4) == -5 and 7-12 == -5 and -3-8 == -11 and (-4)*3*(-5) == 60 and -36//-4 == 9 and (-2)**3 == -8 and -3-(-11) == 8 and -200+350-80 == 70
assert (lambda x: 2*x**2-5*x+1)(-2) == 19 and (lambda x: 3*(x-2)+x)(5) == 14 and (16+5)//3 == 7 and (-12-8)//5 == -4 and 3*12 == 36 and 4*8+8 == 40
assert 180//5 == 36 and (180-40)//2 == 70 and 110-45 == 65 and 12*5//2 == 30 == 10*6//2 and 6*8//2 == 24 and isclose(48/10, 4.8) and 360//6 == 60
assert [1,3,7,21] == [d for d in range(1,22) if 21 % d == 0] and [d for d in range(1,19) if 18 % d == 0] == [1,2,3,6,9,18]
assert len([d for d in range(1,37) if 36 % d == 0]) == 9 and len([d for d in range(1,49) if 48 % d == 0]) == 10
from math import gcd
lcm = lambda a,b: a*b//gcd(a,b)
assert gcd(24,60) == 12 and lcm(24,60) == 120 and all(97 % p for p in (2,3,5,7)) and lcm(15,20) == 60 and gcd(36,48) == 12
assert 3*4//2*10 == 60 and isclose(2*2*3.14*5, 62.8) and isclose(2*3.14*3*10, 188.4) and isclose(9*3.14, 28.26) and isclose(188.4+2*28.26, 244.92)
assert 4*16 == 64 and 6*16 == 96 and 50*40*30 == 60000 and 50*40+2*50*30+2*40*30 == 7400 and 20**3 == 8000
assert 3**4 == 81 and 5**3 == 125 and 2**7*2**3//2**6 == 16 and 5**8//5**5 == 125 and 3**5 == 243 and isclose(9.5**2, 90.25) and 2*3**2-10 == 8 and 25-16 == 9
assert [3+3+6, 4-8] == [12,-4] and (1-3, 2-5) == (-2,-3) and [3-5, -2+4] == [-2,2] and sqrt(36+64) == 10 and (2-3, 5+4) == (-1,9) and sqrt(9+16) == 5
assert [3+6, 4-8] == [9,-4] and 3+4+6+8 == 21 and [2-5+3, 3+1-4] == [0,0]
assert (4+7+7+9+23)/5 == 10 and (15*3+17*5+20*2)/10 == 17 and (9+12)/2 == 10.5 and F(6,20) == F(3,10) and 1-F(6,30) == F(4,5) and isclose(149/9, 16.555, abs_tol=0.01)
# هشتم
assert (F(1,3)+F(1,2))/2 == F(5,12) and F(-3,4)-F(-1,6) == F(-7,12) and F(2,5)-F(3,4) == F(-7,20) and F(-5,6)/F(10,-9) == F(3,4)
assert F(-2,3)*F(-9,4)*(-1) == F(-3,2) and F(1,2)-F(3,4)*F(-2,3) == 1 and (F(-1,3)+F(5,6))/F(-1,4) == -2
assert 2**2*3*7 == 84 and 2**2*3**2*5 == 180 and [n for n in range(90,101) if all(n % p for p in range(2,int(n**.5)+1))] == [97] and 143 == 11*13 and 91 == 7*13
assert gcd(72,108) == 36 and lcm(72,108) == 216 and gcd(14,25) == 1 and lcm(14,25) == 350 and 221 == 13*17 and all(199 % p for p in (2,3,5,7,11,13))
assert 5*180 == 900 and 1800//180+2 == 12 and 360//15 == 24 and 180-24 == 156 == 13*180//15 and 360//30 == 12 and 3*180//5 == 108 and 360-90-120 == 150
assert (lambda x: (F(x-1,2), F(x+3,3)))(9) == (4,4) and (8+7)//3 == 5 and 25+27+29 == 81 and (12+3)+(17+3) == 35
assert (4-(-2), -1-3) == (6,-4) and (1-3, 2-5) == (-2,-3) and [2*-1, -6*-1] == [-2,6] and [6-4, -3-5] == [2,-8] and sqrt(25+144) == 13
assert isclose(sqrt(29)+5, 10.385, abs_tol=0.01) and (5-3, 5-1) == (2,4) and sqrt(300**2+400**2) == 500
assert 4+7 > 10 and 180-50-70 == 60 and 125-60 == 65 and sqrt(169-25) == 12 and 49+576 == 625 and sqrt(100-36) == 8 and 12*8//2 == 48 and sqrt(225-81) == 12 and 9*12//2 == 54
assert (-2)**4 == 16 and -2**4 == -16 and (F(3,4))**2 == F(9,16) and 2**9*2**4//2**10 == 8 and 5**4*2**4 == 10000 and isclose(0.09**.5, 0.3) and F(4,9)**2 == F(16,81)
assert F(1,8)+F(1,4) == F(3,8) and F(1,5)**-2 == 25
assert 12*4+16*10+20*6 == 328 and F(328,20) == F(164,10) and (45-3)//6 == 7 and F(50,200)*360 == 90 and F(120,360)*36 == 12
assert F(3,8) == F(3,8) and 1-F(1,8) == F(7,8) and F(1,2)*F(3,6) == F(1,4) and 90//9 == 10
assert 2*5 == 10 and isclose(70*3.14*100, 21980) and isclose(2*3.14*6/6, 6.28) and isclose(3.14*25-3.14*9, 50.24) and isclose(3.14*16/4, 12.56)
assert isclose(31.4/(2*3.14), 5) and isclose(3.14*25, 78.5) and isclose(113.04/3.14, 36) and isclose(2*3.14*6, 37.68)
# نهم
assert 2**3 == 8 and 18+15-30 == 3 and 25-10 == 15 and 18-10 == 8 and 40-(15+10+8) == 7 and 35+28-50 == 13
assert sqrt(50) > 7 and isclose(5*2**.5, 50**.5) and sqrt(12*3) == 6 and sqrt(75/3) == 5 and 3.1**2 < 10 < 3.2**2 and 4+9 == 13 and (3-5**.5)*(3+5**.5) - 4 < 1e-9
assert 40**2+40+41 == 41**2 and 180-65 == 115 and 180//3 == 60
assert isclose((2*10**3)*(5*10**4), 1e8) and F(3,2)*2 == 3 and isclose(10/5**.5, 2*5**.5) and 128 == 64*2 and (12**2*18)//6**3 == 12
assert isclose(3**3, (3**.5)**6) and (F(1,2)+F(1,4))**-1 == F(4,3)
assert (lambda x: x*x-5*x+6)(2) == 0 and 103*97 == 9991 and all((x-3)*(x-4) == x*x-7*x+12 for x in range(-5,6)) and 3*(13-2)-2*(13+1) == 5
assert (-3)*(-2)+4 <= 10 and F(6-2,2) == 2 and (3*1-2) == 1 and F(10-4,3-1) == 3 and 3*3+1 == 10 and -6-1 < 0
assert F(-3-5, 6-2) == -2 and 2*3-4 == 2 and 2*2-1 == 3 == -2+5
assert all(F(x*x-5*x+6, x*x-4) == F(x-3, x+2) for x in (0,1,3,5)) and all(F(3,x-1)-F(2,x+1) == F(x+5, x*x-1) for x in (2,3,5))
assert all(F(x*x-1,x+2)/F(x-1,x*x-4) == (x+1)*(x-2) for x in (0,3,5)) and all(F(2*x,x-3)*F(x*x-9,4*x*x) == F(x+3,2*x) for x in (1,2,4))
assert isclose(3.14*9*10, 282.6) and isclose(282.6/3, 94.2) and 36*5//3 == 60 and sqrt(9+16+144) == 13 and 6*4**2 == 96
assert isclose(4/3*3.14*27, 113.04) and isclose(4*3.14*9, 113.04) and isclose(2*3.14*2*7+2*3.14*4, 113.04) and isclose(3.14*25*4, 314) and 4*9 == F(4,3)*27
# تمرین‌های هفتم تا نهم
assert -(-(-5)) == -5 and 8-15+(-6)-(-9) == -4 and -7+13-(-4)-20 == -10 and 4+5*(-3) == -11 and 4+(-2)*(-3) == 10 and -120+45-80 == -155 and -50+4*15 == 10
assert 20/4+3 == 8 and 2*(14-5) == 18 and 7*-4+4 == 3*-4-12 and 5-2*-3 == -3+14 and 10+35 == 3*(10+5) and 2*40-20 == 40+20 and 18+19+20 == 57 and 14+14+12 == 40
assert 1296 == 36**2 and 4**15 == 8**10 and 5**7 > 5**6 and 2**6*3**2 == 576 == 24**2 and 225 == 15**2 and 484 == 22**2 and (9+16)**.5+3*4 == 17 and 2**3-64**.5+1**100 == 1
assert (F(-1,2)+F(-1,3))/2 == F(-5,12) and -(2+F(1,3))+F(5,6) == F(-3,2) and F(1,4)-F(7,8) == F(-5,8) and F(-3,4)/F(9,-8) == F(2,3) and F(-1,2)**3*(-4) == F(1,2)
assert sorted([F(-2,3),F(-3,4),F(-1,2)]) == [F(-3,4),F(-2,3),F(-1,2)] and max(F(-2,5),F(-3,8)) == F(-3,8)
assert [n for n in range(50,71) if all(n % p for p in range(2,int(n**.5)+1))] == [53,59,61,67] and [n for n in range(80,91) if all(n % p for p in range(2,int(n**.5)+1))] == [83,89]
assert gcd(gcd(12,18),30) == 6 and lcm(lcm(12,18),30) == 180 and gcd(gcd(24,36),60) == 12 and F(84,126) == F(2,3) and F(5,18)+F(7,12) == F(31,36)
assert 70*2+80*2 == 300 and 3*(F(28,5)+6)+2*F(28,5) == 46 and 3*3 == 2*(3+5)-7 and F(24,2) == F(24,3)+4
assert 5**0+0**5+F(1,5) == F(6,5) and pow(3,100,10) == 1 and pow(2,50,10) == 4 and isclose(0.0009**.5, 0.03) and isclose(1.44**.5, 1.2)
assert F(6**4*10**2, 15**2*2**6) == 9 and F(4**3*9**2, 6**4) == 4
assert [x for x in range(1,10) if x*x < 30] == [1,2,3,4,5] and 60+50-80 == 30 and 60-30 == 30
assert F(7,9) == F(7,9) and F(12,99) == F(4,33) and F(36,99) == F(4,11) and 45 < 50 and 28 > 27 and isclose(4/(5**.5+1), 5**.5-1) and isclose(6/(3**.5-1), 3*3**.5+3)
assert (6*10**5)/(3*10**-2) == 2*10**7 and (-2)**(5+3-6) == 4 and isclose((2*3**.5-1)**2, 13-4*3**.5) and isclose(27**.5+12**.5-6/3**.5, 3*3**.5) and isclose(45**.5-20**.5+5**.5, 2*5**.5)
assert (21000-15000)//(8-5) == 2000 and 15000-5*2000 == 5000 and F(-1-3,2) == -2 and 2*2+3 == 7 and F(6-2,3-1) == F(10-6,5-3) == 2 and 5+2*2 == 9
print('mid math checks OK')
