#!/usr/bin/env python3
"""g10.py + g11.py -> NahaeeDescriptivePracticeG10G11_1406.kt
Practice (authored) descriptive final-exam questions; every item is labelled «تمرینی» and never as a real exam question.
Usage: python3 tools/nahaee_practice/gen.py"""
import os, importlib.util, collections
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
OUT = os.path.join(ROOT, 'app/src/main/java/com/example/data/curriculum/NahaeeDescriptivePracticeG10G11_1406.kt')
FA = str.maketrans('0123456789', '۰۱۲۳۴۵۶۷۸۹')
def fa(x): return str(x).translate(FA)
def sc(v):
    s = ('%.2f' % v).rstrip('0').rstrip('.')
    if '.' not in s: s += '.0'
    return fa(s)
def kq(s): return '"' + s.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$').replace('\n', '\\n') + '"'
TITLES = {
 '10': dict(farsi='فارسی ۱', dini='دین و زندگی ۱', fonoon='علوم و فنون ادبی ۱', arabic='عربی، زبان قرآن ۱', english='زبان انگلیسی ۱ (Vision 1)',
            geography='جغرافیای ایران', history='تاریخ ۱ (ایران و جهان باستان)', math='ریاضی و آمار ۱', sociology='جامعه‌شناسی ۱'),
 '11': dict(farsi='فارسی ۲', dini='دین و زندگی ۲', fonoon='علوم و فنون ادبی ۲', arabic='عربی، زبان قرآن ۲', english='زبان انگلیسی ۲ (Vision 2)',
            geography='جغرافیا ۲', history='تاریخ ۲', math='ریاضی و آمار ۲', philosophy='فلسفه ۱', sociology='جامعه‌شناسی ۲'),
}
GRADE = {'10': 'پایه دهم', '11': 'پایه یازدهم'}
EN = {'10': 'g10', '11': 'g11'}
def load(n):
    sp = importlib.util.spec_from_file_location(n, os.path.join(HERE, n + '.py')); m = importlib.util.module_from_spec(sp); sp.loader.exec_module(m); return m.Q
def main():
    o = ['package com.example.data.curriculum', '',
         '/**',
         ' * بانک تشریحی «تمرینی» امتحان نهایی پایه‌های دهم و یازدهم انسانی (کتاب‌های درسی ۱۴۰۶).',
         ' * همهٔ سؤال‌ها تألیف برنامه‌اند و سؤال واقعی امتحان نهایی نیستند؛ برچسب «تمرینی» در عنوان، دوره و نوع آزمون آمده است.',
         ' * پاسخ‌ها «پاسخ نمونه» با بارم هر بند‌اند، نه کلید رسمی تصحیح.',
         ' * این فایل با tools/nahaee_practice/gen.py از g10.py و g11.py تولید شده است؛ دستی ویرایش نکنید.',
         ' */',
         'object NahaeeDescriptivePracticeG10G11_1406 {', '',
         '    const val SESSION_LABEL = "تمرین تألیفی ۱۴۰۶ (سؤال واقعی امتحان نیست)"', '',
         '    val questions: List<NahaeeDescriptiveQuestion> = listOf(']
    items = []; seen = set(); cnt = collections.Counter()
    for g in ('10', '11'):
        for bank, q, parts, kw, trap in load('g' + g):
            assert bank in TITLES[g], (g, bank)
            assert q not in seen, q[:40]; seen.add(q)
            assert parts and all(s > 0 for _, s in parts), q[:40]
            cnt[(g, bank)] += 1
            total = sum(s for _, s in parts)
            key = 'پاسخ نمونه (تألیفی، نه کلید رسمی):\n' + '\n'.join(f'{fa(i+1)}. {t} ({sc(s)})' for i, (t, s) in enumerate(parts))
            items.append('\n'.join([
                '        NahaeeDescriptiveQuestion(',
                f'            id = {kq("nah_prac_%s_%s_%02d" % (EN[g], bank, cnt[(g, bank)]))},',
                f'            subjectId = {kq(bank)},',
                f'            subjectTitle = {kq(TITLES[g][bank] + " (" + GRADE[g] + ") — تمرینی")},',
                f'            gradeLevel = {kq(GRADE[g])},',
                '            sessionYear = SESSION_LABEL,',
                '            examType = "تمرینی",',
                f'            scorePoints = {kq(sc(total) + " نمره")},',
                f'            questionText = {kq(q)},',
                f'            officialCorrectionKey = {kq(key)},',
                f'            graderKeywords = listOf({", ".join(kq(k) for k in kw)}),',
                f'            commonStudentTraps = {kq(trap)}',
                '        )']))
    o.append(',\n'.join(items))
    o += ['    )', '}', '']
    open(OUT, 'w', encoding='utf8').write('\n'.join(o))
    for k, v in sorted(cnt.items()): print(k, v)
    print('total', sum(cnt.values()), '->', OUT)
if __name__ == '__main__': main()
