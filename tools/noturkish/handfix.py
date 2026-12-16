#!/usr/bin/env python3
"""Hand cuts that apply.py cannot make safely (run after apply.py, from repo root).
Only cuts: an emptied title keeps its Persian part, an emptied worked example is dropped whole,
and three Turkish phrases the regexes miss are cut."""
import re
D = 'app/src/main/java/com/example/data/curriculum/'
def sub(f, a, b, count=1):
    p = D + f; s = open(p, encoding='utf-8').read()
    n = s.count(a)
    if n == 0: return                             # already cut (by apply.py or an earlier run)
    assert n == count, (f, a[:60], n)
    open(p, 'w', encoding='utf-8').write(s.replace(a, b))
# ArabicZeroTrack: titles emptied by the cleaner keep their Persian part, in file order
p = D + 'ArabicZeroTrackCompletion1406.kt'; s = open(p, encoding='utf-8').read()
for t in ['عربی از صفر ۱: الفبا و صداها', 'صداهای تازه عربی', 'عربی از صفر ۲: ضمیرها — من، تو، او']:
    if 'title = "",' in s: s = s.replace('title = "",', 'title = "%s",' % t, 1)
open(p, 'w', encoding='utf-8').write(s)
# mid8-farsi-05-dars-azad: the worked example about a Turkish proverb is dropped whole
p = D + 'MiddleM18Completion1406.kt'; s = open(p, encoding='utf-8').read()
s = re.sub(r'\n[ ]*WorkedExample\(\n[ ]*question = "",\n(?:.*\n){2}[ ]*\),', '', s)
open(p, 'w', encoding='utf-8').write(s)
# philosophy memory hook: only the Turkish word is cut
sub('Philosophy2Part1Completion1406.kt', 'memoryTrick = ""',
    'memoryTrick = "قلاب حافظه «دو کاربرد عقل»: هم ابزار فکر کردن است (استدلال)، هم یک موجود برتر (متعالی)."')
sub('ElementaryGrade4PracticeCompletion1406.kt', 'پس جمله نادرست است. به سؤالدا ترسینه یازیلیب».', 'پس جمله نادرست است.')
sub('FoundationsF3Completion1406.kt', ' ← ترکی مکتب بؤیوکدور یعنی مدرسه بزرگ است\n', '\n')
sub('NegareshBaseSkillsPart1Completion1406.kt', '\nوقتی به ترکی می‌گویی «گؤزدومو یاز» یعنی «دیده‌ام را بنویس»؛ نوشته عینی دقیقاً همین است: دیده‌ها را بنویس.', '')
# mid7-social_studies-22: the cut took the closing ')' of the Dehkhoda source note with it; put the ')' back
sub('MiddleM10Completion1406.kt', 'ریشه قصد، باب افتعال.\\n• ایران باستان', 'ریشه قصد، باب افتعال.)\\n• ایران باستان')
print('handfix done')
