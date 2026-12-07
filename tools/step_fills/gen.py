#!/usr/bin/env python3
"""tools/step_fills/*.py -> LessonStepFills1406.kt

Fills blank memoryTrick / visualDiagramText of lesson steps (grade 10–12 book lessons) without touching
the lesson source files: LessonStepFills1406.apply(lesson) runs before enrichment in FlashcardAndQuizBank.
A value is used only when the step's own field is blank; existing text is never replaced.

Each data module defines FILE (source .kt name, for checking) and F = {lessonId: {stepTitle: (diagram, trick)}}.
gen.py checks that every (lessonId, stepTitle) exists in FILE and that the field being filled is blank there.
Usage: python3 tools/step_fills/gen.py"""
import os, re, glob, importlib.util, sys
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
SRC = os.path.join(ROOT, 'app/src/main/java/com/example/data/curriculum')
OUT = os.path.join(SRC, 'LessonStepFills1406.kt')

def scan_call(t, i):
    d = 0; j = i; inq = False; trip = False
    while j < len(t):
        if inq:
            if trip:
                if t.startswith('"""', j): inq = False; j += 3; continue
                j += 1; continue
            c = t[j]
            if c == '\\': j += 2; continue
            if c == '"': inq = False
            j += 1; continue
        if t.startswith('"""', j): inq = True; trip = True; j += 3; continue
        c = t[j]
        if c == '"': inq = True; trip = False
        elif c == '(': d += 1
        elif c == ')':
            d -= 1
            if d == 0: return j + 1
        j += 1
    return j

def args(call):
    t = call[1:-1]; out = []; d = 0; j = 0; inq = False; trip = False; st = 0
    while j < len(t):
        if inq:
            if trip:
                if t.startswith('"""', j): inq = False; j += 3; continue
                j += 1; continue
            c = t[j]
            if c == '\\': j += 2; continue
            if c == '"': inq = False
            j += 1; continue
        if t.startswith('"""', j): inq = True; trip = True; j += 3; continue
        c = t[j]
        if c == '"': inq = True; trip = False
        elif c in '([{': d += 1
        elif c in ')]}': d -= 1
        elif c == ',' and d == 0: out.append(t[st:j]); st = j + 1
        j += 1
    if t[st:].strip(): out.append(t[st:])
    res = []
    for a in out:
        a = a.strip(); m = re.match(r'^(\w+)\s*=\s*(.*)$', a, re.S)
        res.append((m.group(1), m.group(2)) if m and not a.startswith('"') else (None, a))
    return res

def lit(v):
    v = v.strip()
    m = re.fullmatch(r'"""(.*)"""(\.trimIndent\(\))?', v, re.S)
    if m: return m.group(1)
    m = re.fullmatch(r'"((?:[^"\\]|\\.)*)"', v, re.S)
    if m: return re.sub(r'\\(.)', lambda x: {'n': '\n', 't': '\t'}.get(x.group(1), x.group(1)), m.group(1))
    return None

POS = ['stepNumber', 'title', 'simpleExplanation', 'visualDiagramText', 'memoryTrick']
def steps_of(path):
    t = open(path, encoding='utf8').read(); res = {}
    for m in re.finditer(r'\bZeroLesson\(', t):
        i = m.end() - 1; body = t[i:scan_call(t, i)]
        la = args(body); named = dict((k, v) for k, v in la if k)
        lid = lit(named['id']) if 'id' in named else (lit(la[0][1]) if la else None)
        if not lid: continue
        st = {}
        for sm in re.finditer(r'\bZeroStep\(', body):
            si = sm.end() - 1; a = args(body[si:scan_call(body, si)]); dd = {}
            for k, (n, v) in enumerate(a):
                dd[n or (POS[k] if k < len(POS) else None)] = v
            g = lambda k: (lit(dd[k]) or '') if k in dd else ''
            st[g('title').strip()] = (g('visualDiagramText').strip(), g('memoryTrick').strip())
        res.setdefault(lid, {}).update(st)
    return res

_LIST_MARK = re.compile(r'(?:^|[\s:;،.«\-*•\d]|^)(?:[۰-۹\d]{1,3}|[a-zA-Z]|الف|ب|پ|ت|ث|ج|چ|ح|خ|د|ذ|ر|ز|ژ|س|ش|ص|ض|ط|ظ|ع|غ|ف|ق|ک|گ|ل|م|ن|ه|هـ|و|ی|یک|دو|سه|چهار|پنج|شش|هفت|یکم|دوم|سوم|چهارم|پنجم|ششم|هفتم|[۰-۹\d]+-[۰-۹\d]+)\)$')
_HALF_OPEN = re.compile(r'\[[^\]\n]+\)')
_INVERTED = re.compile(r'(?:^|\s)(?:الف|ب|ج|د)\(')
_DOUBLE_DOT = re.compile(r'(?<!\.)\.\.(?!\.)')
def clean_text(t):
    """Python port of ExampleUnitTest.all_lessons_and_quizzes_have_balanced_parens_guillemets_and_clean_punctuation."""
    if '؟؛' in t or '،،' in t or _INVERTED.search(t) or _DOUBLE_DOT.search(t.replace('...', '')): return False
    c = _HALF_OPEN.sub(lambda m: '[' + ' ' * (len(m.group(0)) - 2) + ']', t)
    pd = gd = 0
    for i, ch in enumerate(c):
        if ch == '(': pd += 1
        elif ch == ')':
            if pd > 0: pd -= 1
            else:
                ls = c.rfind('\n', 0, i) + 1
                if not _LIST_MARK.search(c[ls:i + 1]): return False
        elif ch == '«': gd += 1
        elif ch == '»':
            if gd <= 0: return False
            gd -= 1
    return pd == 0 and gd == 0

def kq(s): return '"' + s.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$').replace('\n', '\\n') + '"'

def main():
    mods = []
    for f in sorted(glob.glob(os.path.join(HERE, '*.py'))):
        n = os.path.basename(f)[:-3]
        if n == 'gen': continue
        sp = importlib.util.spec_from_file_location(n, f); m = importlib.util.module_from_spec(sp); sp.loader.exec_module(m)
        mods.append((n, m))
    bad = 0; total = 0; filled_vd = 0; filled_mt = 0; seen = set()
    funcs = []
    for n, m in mods:
        path = glob.glob(os.path.join(SRC, '**', m.FILE), recursive=True)
        assert len(path) == 1, m.FILE
        src = steps_of(path[0]); lines = []
        for lid, sts in m.F.items():
            if lid in seen: print('DUP LESSON', lid); bad += 1
            seen.add(lid)
            if lid not in src: print('UNKNOWN LESSON', n, lid); bad += 1; continue
            ent = []
            for title, (dia, trick) in sts.items():
                if title not in src[lid]: print('UNKNOWN STEP', n, lid, title); bad += 1; continue
                vd0, mt0 = src[lid][title]
                dia = dia.strip() if not vd0 else ''
                trick = trick.strip() if not mt0 else ''
                if not dia and not trick: print('NOTHING TO FILL', lid, title); bad += 1; continue
                for txt in (dia, trick):
                    if not clean_text(txt):
                        print('UNBALANCED/GLITCH', lid, title, txt[:60]); bad += 1
                filled_vd += bool(dia); filled_mt += bool(trick); total += 1
                ent.append(f'            {kq(title)} to ({kq(dia)} to {kq(trick)})')
            if ent:
                lines.append(f'        {kq(lid)} to mapOf(\n' + ',\n'.join(ent) + '\n        )')
        fname = 'fills_' + re.sub(r'\W', '_', n)
        funcs.append((fname, n, lines))
    if bad: sys.exit(f'{bad} problems')
    o = ['package com.example.data.curriculum', '',
         '/**',
         ' * نمودار (visualDiagramText) و رمز حفظ (memoryTrick) برای گام‌هایی از درس‌های کتاب‌محور پایهٔ دهم تا دوازدهم',
         ' * که این دو فیلد در منبعشان خالی بود. فقط فیلد خالی پر می‌شود و متن موجود هرگز جایگزین نمی‌شود؛',
         ' * فایل منبع درس‌ها دست نمی‌خورد. کلید: شناسهٔ درس → عنوان دقیق گام → (نمودار، رمز حفظ).',
         ' * تولیدشده با tools/step_fills/gen.py از داده‌های پوشهٔ tools/step_fills؛ دستی ویرایش نکنید.',
         ' */',
         'object LessonStepFills1406 {', '',
         '    private val fills: Map<String, Map<String, Pair<String, String>>> by lazy(LazyThreadSafetyMode.PUBLICATION) {',
         '        ' + ' + '.join(f'{fn}()' for fn, _, _ in funcs),
         '    }', '',
         '    /** گام‌هایی که این فایل برایشان دست‌کم یک فیلد خالی را پر می‌کند. */',
         f'    const val FILLED_STEP_COUNT = {total}', '',
         '    fun apply(lesson: ZeroLesson): ZeroLesson {',
         '        val byTitle = fills[lesson.id] ?: return lesson',
         '        var changed = false',
         '        val steps = lesson.steps.map { s ->',
         '            val f = byTitle[s.title.trim()] ?: return@map s',
         '            val fillDia = s.visualDiagramText.isBlank() && f.first.isNotBlank()',
         '            val fillTrick = s.memoryTrick.isBlank() && f.second.isNotBlank()',
         '            if (!fillDia && !fillTrick) return@map s',
         '            changed = true',
         '            s.copy(',
         '                visualDiagramText = if (fillDia) f.first else s.visualDiagramText,',
         '                memoryTrick = if (fillTrick) f.second else s.memoryTrick',
         '            )',
         '        }',
         '        return if (changed) lesson.copy(steps = steps) else lesson',
         '    }']
    for fn, n, lines in funcs:
        o += ['', f'    // ── {n} ──', f'    private fun {fn}(): Map<String, Map<String, Pair<String, String>>> = mapOf(', ',\n'.join(lines), '    )']
    o += ['}', '']
    open(OUT, 'w', encoding='utf8').write('\n'.join(o))
    print(f'steps={total} diagrams={filled_vd} tricks={filled_mt} lessons={len(seen)} -> {OUT}')

if __name__ == '__main__': main()
