#!/usr/bin/env python3
"""tools/mnemo2/<group>.py -> app/.../MeaningfulMnemonicsData1406.kt

رمزهای حفظیِ معنادارِ تازه (MeaningfulMnemonics1406). هر ماژولِ گروه فهرست D دارد؛ هر قلم:
  lid    شناسهٔ درس
  prefix آغازِ عنوانِ گام (باید دقیقاً یک گام را نشان دهد)
  code   خودِ رمز (جمله/عبارت فارسیِ واقعی)
  dec    [(تکهٔ رمز، قلمِ کتاب), ...]  — رمزگشایی
  kind   LIST | SEQUENCE | DATE | CONTRAST
  src    کتاب و درس رسمی ۱۴۰۶
عنوان کامل گام از dump.json (کاتالوگ واقعی برنامه) یا فایل Kotlin درس خوانده می‌شود."""
import os, re, sys, glob, json, importlib.util
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, '../..')
SRC = os.path.join(ROOT, 'app/src/main/java/com/example/data/curriculum')
OUT = os.path.join(SRC, 'MeaningfulMnemonicsData1406.kt')
GROUPS = [g for g in open(os.path.join(HERE, 'GROUPS')).read().split() if g]
KINDS = {'LIST', 'SEQUENCE', 'DATE', 'CONTRAST'}
def kq(s):
    return '"' + s.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$').replace('\n', '\\n') + '"'
def fa(s):
    return s.replace('ي', 'ی').replace('ى', 'ی').replace('ك', 'ک')
def titles(lid):
    # عنوان‌های کاتالوگ واقعی (خروجی آزمون محلی، اختیاری) مقدم است؛ وگرنه از فایل Kotlin درس
    dump = os.environ.get('MNEMO2_DUMP')
    if dump and os.path.exists(dump):
        global _DUMP
        if _DUMP is None: _DUMP = {l['id']: [s['title'] for s in l['steps']] for l in json.load(open(dump, encoding='utf8'))}
        if lid in _DUMP: return [_DUMP[lid]]
    # یک شناسه ممکن است در چند فایل تعریف شده باشد (درس کتاب‌محور v7 + نسخهٔ قبلی که به کتابخانهٔ اختیاری می‌رود)؛
    # فهرست عنوان‌های هر تعریف جدا برگردانده می‌شود و نخستین تعریفی که پیشوند دقیقاً یک گامش را نشان دهد برنده است؛
    # آزمون Kotlin گامِ واقعیِ کاتالوگ را می‌سنجد.
    out, found = [], False
    for p, t in _sources():
        if lid not in t: continue
        m = re.search(r'id = "' + re.escape(lid) + r'",', t)
        if not m: continue
        found = True
        end = t.find('ZeroLesson(', m.end())
        body = t[m.end(): end if end > 0 else len(t)]
        out.append(re.findall(r'ZeroStep\(\s*(?:stepNumber\s*=\s*)?\d+,\s*(?:title\s*=\s*)?"((?:[^"\\]|\\.)*)"', body))
    if not found: raise SystemExit('lesson not found: ' + lid)
    return out
_DUMP = None
_SRCS = None
def _sources():
    # هر فایل Kotlin یک بار خوانده می‌شود (نه یک بار برای هر درس)
    global _SRCS
    if _SRCS is None:
        _SRCS = [(p, open(p, encoding='utf8').read()) for p in sorted(glob.glob(os.path.join(SRC, 'v7', '*.kt'))) + sorted(glob.glob(os.path.join(SRC, '*.kt')))
                 if not p.endswith('MeaningfulMnemonicsData1406.kt')]
    return _SRCS
# همان قاعده‌های MnemonicPurge1406.isLetterString که آزمون روی هر کدِ نمایشی اجرا می‌کند
def letter_string(t):
    if 'ـ' in t: return True
    if re.search(r'(?:^|[«\s،(])[\u0621-\u06D3]\s+[\d۰-۹]', t): return True
    if re.search(r'سرواژه|سرحرف|حروف اول|سه سین|سه «ر»|حرف اول', t): return True
    if re.search(r'(?:^|[\s«(])[\u0621-\u06D3][\u064B-\u0652]?\s*[-/]\s*[\u0621-\u06D3][\u064B-\u0652]?(?:\s*[-/]\s*[\u0621-\u06D3])', t): return True
    for m in re.finditer(r'«([^»]{1,30})»', t):
        inner = m.group(1)
        if ' ' in inner.strip() or '\u200c' in inner: continue
        L = ''.join(re.findall(r'[\u0621-\u064A\u0671-\u06D3]', inner))
        if 2 <= len(L) <= 7 and re.match(r'\s*[—:=(\-]', t[m.end():m.end() + 4]): return True
    return False
BANNED = [re.compile(p) for p in [r'(?:^|\s)(?:مثل|مثلِ|انگار|نامرئی|همچون|شبیهِ)(?=\s|$|[،؛])', r'https?://', r'<u>', r'ـ',
                                   r'سرواژه|سرحرف|حروف اول', r'«[\u0621-\u06D3\u064B-\u0652]{2,7}»\s*[—:=(\-]']]
out = {}; n = 0; seen = set(); per = {}
for g in GROUPS:
    sp = importlib.util.spec_from_file_location(g, os.path.join(HERE, g + '.py')); m = importlib.util.module_from_spec(sp); sp.loader.exec_module(m)
    per[g] = 0
    for d in m.D:
        assert d['kind'] in KINDS, d
        assert d['dec'] and all(a.strip() and b.strip() for a, b in d['dec']), d['lid']
        if d['kind'] in ('LIST', 'SEQUENCE', 'CONTRAST'): assert len(d['dec']) >= 2, (d['lid'], d['prefix'])
        cands = [[t for t in tl if fa(t).startswith(fa(d['prefix']))] for tl in titles(d['lid'])]
        ts = next((c for c in cands if len(c) == 1), cands[0] if cands else [])
        assert len(ts) == 1, (d['lid'], d['prefix'], ts)
        key = (d['lid'], ts[0]); assert key not in seen, key; seen.add(key)
        whole = d['code'] + ' ' + ' '.join(a + ' ' + b for a, b in d['dec'])
        for b in BANNED: assert not b.search(whole), (b.pattern, d['lid'], d['prefix'])
        num = d['kind'] in ('LIST', 'SEQUENCE')
        text = 'رمز: ' + d['code'] + ''.join('\n' + (str(i+1).translate(str.maketrans('0123456789','۰۱۲۳۴۵۶۷۸۹')) + '. ' if num else '') + a + ' ← ' + b for i, (a, b) in enumerate(d['dec']))
        assert not letter_string(fa(text)), ('letter-string pattern', d['lid'], d['prefix'], text)
        # پرانتز و گیومهٔ جفت، بی «..» و «،،» (آزمون‌های پاکیزگی متن)
        assert text.count('(') == text.count(')') and text.count('«') == text.count('»'), ('unbalanced', d['lid'], d['prefix'])
        assert '..' not in text.replace('...', '') and '،،' not in text and '؟؛' not in text, ('punctuation', d['lid'], d['prefix'])
        out.setdefault(d['lid'], []).append((ts[0], d)); n += 1; per[g] += 1
L = ['package com.example.data.curriculum', '',
     '// GENERATED by tools/mnemo2/gen.py from tools/mnemo2/*.py — edit the source, not this file.',
     '/** دادهٔ [MeaningfulMnemonics1406]: شناسهٔ درس → عنوان دقیق گام → رمز معنادار با رمزگشایی. */',
     'object MeaningfulMnemonicsData1406 {',
     f'    const val CODE_COUNT = {n}', '',
     '    private fun c(code: String, kind: MeaningfulCodeKind, source: String, vararg decode: Pair<String, String>) =',
     '        MeaningfulCode(code, decode.toList(), kind, source)', '',
     # هر گروه از درس‌ها در تابعی جدا: یک mapOf یکجا برای ۱۷۰۰+ رمز از سقف ۶۴KB بایت‌کد یک متد JVM می‌گذرد (Method too large).
     '    val codes: Map<String, Map<String, MeaningfulCode>> by lazy(LazyThreadSafetyMode.PUBLICATION) {',
     '        val m = LinkedHashMap<String, Map<String, MeaningfulCode>>()']
CHUNK = 120  # رمز در هر تابع
parts, cur, cnt = [], [], 0
for lid, items in out.items():
    if cur and cnt + len(items) > CHUNK: parts.append(cur); cur, cnt = [], 0
    cur.append((lid, items)); cnt += len(items)
if cur: parts.append(cur)
for i in range(len(parts)): L.append(f'        part{i}(m)')
L += ['        m', '    }']
for i, part in enumerate(parts):
    L += ['', f'    private fun part{i}(m: MutableMap<String, Map<String, MeaningfulCode>>) {{']
    for lid, items in part:
        L.append(f'        m[{kq(lid)}] = mapOf(')
        for t, d in items:
            dec = ', '.join(f'{kq(fa(a))} to {kq(fa(b))}' for a, b in d['dec'])
            L.append(f'            {kq(fa(t))} to c({kq(fa(d["code"]))}, MeaningfulCodeKind.{d["kind"]}, {kq(fa(d["src"]))}, {dec}),')
        L.append('        )')
    L.append('    }')
L += ['}', '']
open(OUT, 'w', encoding='utf8').write('\n'.join(L))
print('codes', n, 'lessons', len(out), 'parts', len(parts), per)
