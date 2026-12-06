#!/usr/bin/env python3
"""g12.py -> NahaeeDescriptivePracticeG12_1406.kt
Practice (authored) descriptive final-exam questions for grade 12 banks that had fewer than 10 questions;
every item is labelled «تمرینی» and never as a real exam question.
Usage: python3 tools/nahaee_practice/gen12.py"""
import os, importlib.util, collections
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
OUT = os.path.join(ROOT, 'app/src/main/java/com/example/data/curriculum/NahaeeDescriptivePracticeG12_1406.kt')
FA = str.maketrans('0123456789', '۰۱۲۳۴۵۶۷۸۹')
def fa(x): return str(x).translate(FA)
def sc(v):
    s = ('%.2f' % v).rstrip('0').rstrip('.')
    if '.' not in s: s += '.0'
    return fa(s)
def kq(s): return '"' + s.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$').replace('\n', '\\n') + '"'
TITLES = dict(arabic='عربی، زبان قرآن ۳', dini='دین و زندگی ۳', english='زبان انگلیسی ۳ (Vision 3)',
              general_humanities='سلامت و بهداشت', geography='جغرافیا ۳ (کاربردی)', math='ریاضی و آمار ۳')
GRADE = 'پایه دوازدهم'
def main():
    sp = importlib.util.spec_from_file_location('g12', os.path.join(HERE, 'g12.py')); m = importlib.util.module_from_spec(sp); sp.loader.exec_module(m)
    o = ['package com.example.data.curriculum', '',
         '/**',
         ' * بانک تشریحی «تمرینی» امتحان نهایی پایهٔ دوازدهم انسانی (کتاب‌های درسی چاپ ۱۴۰۵، سال تحصیلی ۱۴۰۶-۱۴۰۵).',
         ' * فقط بانک‌های دوازدهمی که کمتر از ۱۰ سؤال داشتند را به ۱۰ می‌رساند (عربی ۳، دین و زندگی ۳، انگلیسی ۳، سلامت و بهداشت، جغرافیا ۳، ریاضی و آمار ۳).',
         ' * همهٔ سؤال‌ها تألیف برنامه‌اند و سؤال واقعی امتحان نهایی نیستند؛ برچسب «تمرینی» در عنوان، دوره و نوع آزمون آمده است.',
         ' * پاسخ‌ها «پاسخ نمونه» با بارم هر بند‌اند، نه کلید رسمی تصحیح.',
         ' * این فایل با tools/nahaee_practice/gen12.py از g12.py تولید شده است؛ دستی ویرایش نکنید.',
         ' */',
         'object NahaeeDescriptivePracticeG12_1406 {', '',
         '    const val SESSION_LABEL = "تمرین تألیفی ۱۴۰۶ (سؤال واقعی امتحان نیست)"', '',
         '    val questions: List<NahaeeDescriptiveQuestion> = listOf(']
    items = []; seen = set(); cnt = collections.Counter()
    for bank, q, parts, kw, trap in m.Q:
        assert bank in TITLES, bank
        assert q not in seen, q[:40]; seen.add(q)
        assert parts and all(s > 0 for _, s in parts), q[:40]
        cnt[bank] += 1
        total = sum(s for _, s in parts)
        key = 'پاسخ نمونه (تألیفی، نه کلید رسمی):\n' + '\n'.join(f'{fa(i+1)}. {t} ({sc(s)})' for i, (t, s) in enumerate(parts))
        items.append('\n'.join([
            '        NahaeeDescriptiveQuestion(',
            f'            id = {kq("nah_prac_g12_%s_%02d" % (bank, cnt[bank]))},',
            f'            subjectId = {kq(bank)},',
            f'            subjectTitle = {kq(TITLES[bank] + " (" + GRADE + ") — تمرینی")},',
            f'            gradeLevel = {kq(GRADE)},',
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
