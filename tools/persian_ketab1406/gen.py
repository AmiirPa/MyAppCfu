"""Generator: Persian/Fonoon textbook lessons (v7 «کتاب دقیق ۱۴۰۶») → Kotlin.
Spec modules (fonoon1.py, ...) define BOOK dict + LESSONS list. Run: python3 gen.py <module>...
"""
import importlib, sys, re, os, json

FA = str.maketrans("0123456789", "۰۱۲۳۴۵۶۷۸۹")
def fa(n): return str(n).translate(FA)

def ks(s):
    s = s.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$").replace("\n", "\\n")
    return f'"{s}"'

def kl(items, ind="                "):
    if not items: return "emptyList()"
    return "listOf(\n" + ",\n".join(ind + ks(x) for x in items) + "\n" + ind[:-4] + ")"

def scansion_table(rows):
    """rows: list of (label, [cells]) → pipe table text for visualDiagramText."""
    out = []
    for label, cells in rows:
        out.append(" | ".join([label] + list(cells)))
    return "\n".join(out)


# ───── «اول این‌ها رو بلد باش» + تعریف یک‌خطی بار اولِ هر اصطلاح (خواست کاربر ۱۴۰۵/۰۹/۱۰) ─────
from terms import TERMS, ZERO_TITLES, zero_id
_LET = "\u0600-\u06FF\u200c"
def _term_re(forms):
    alt = "|".join(re.escape(f) for f in sorted(forms, key=len, reverse=True))
    return re.compile(rf"(?<![{_LET}])(?:{alt})(?=$|[^\u0600-\u06FF\u200c]|\u200c(?:ها|های|ی|اش|ای)(?![\u0600-\u06FF]))")
_NOT_AFTER = {"حذف": r"(?!\s*(?:همزه|گزینه|شد|کن|کرد|می))"}
def _term_re2(t, alts):
    r = _term_re([t] + alts)
    if t in _NOT_AFTER: r = re.compile(r.pattern + _NOT_AFTER[t])
    return r
_TERM_RES = [(t, _term_re2(t, alts), g, ex, z) for t, alts, g, ex, z in TERMS]

def _quoted_spans(text):
    out = []; depth = 0; start = 0
    for i, ch in enumerate(text):
        if ch == "«":
            if depth == 0: start = i
            depth += 1
        elif ch == "»" and depth:
            depth -= 1
            if depth == 0: out.append((start, i))
    return out

def _find_first(text, rx, banned):
    q = _quoted_spans(text)
    for m in rx.finditer(text):
        a, b = m.span()
        if any(x <= a <= y for x, y in q): continue
        if any(not (b <= x or a >= y) for x, y in banned): continue
        return m
    return None

def lesson_terms(L):
    """اصطلاح‌های فنیِ درس به ترتیب نخستین ظهور (به‌جز اصطلاح‌هایی که خودِ عنوان درس است)."""
    parts = [s["t"] + "\n" + s["x"] + "\n" + s.get("d", "") for s in L["steps"]]
    parts += [e[0] + "\n" + e[1] for e in L["examples"]] + list(L.get("traps", [])) + [L["subtitle"]]
    blob = "\n".join(parts)
    title = L["title"]
    found = []; used = []
    for t, rx, g, ex, z in _TERM_RES:
        if rx.search(title): continue
        m = _find_first(blob, rx, used)
        if not m: continue
        used.append(m.span())
        cnt = sum(1 for _ in rx.finditer(blob))
        found.append((m.start(), t, g, ex, z, cnt))
    found.sort()
    return found

def augment(book, L):
    """برمی‌گرداند: (قدم‌ها با جعبهٔ پیش‌نیاز و تعریف‌های درون‌متنی، فهرست درس‌های پایه برای پیوند)."""
    steps = [dict(s) for s in L["steps"]]
    if book.get("no_term_box"):
        zp = [(zero_id(z), "این درس پایه روی «پایه از صفر " + fa(z) + ": " + ZERO_TITLES[z] + "» ساخته شده است.") for z in L.get("zero_prereqs", [])]
        return steps, zp, 0
    found = lesson_terms(L)
    title_z = [z for t, rx, g, ex, z in _TERM_RES if rx.search(L["title"])]
    if not found and not title_z:
        return steps, [], 0
    # تعریف یک‌خطی کنار نخستین کاربرد در متن قدم‌ها
    done = set()
    for s in steps:
        x = s["x"]; banned = []
        for _, t, g, ex, z, _c in sorted(found, key=lambda f: -len(f[1])):
            if t in done: continue
            rx = dict((tt, r) for tt, r, *_ in _TERM_RES)[t]
            m = _find_first(x, rx, banned)
            if not m: continue
            ins = " [یعنی: " + g.replace("(", "").replace(")", "") + "]"
            x = x[:m.end()] + ins + x[m.end():]
            banned = [(a + (len(ins) if a >= m.end() else 0), b + (len(ins) if b > m.end() else 0)) for a, b in banned]
            banned.append((m.start(), m.end() + len(ins)))
            done.add(t)
        s["x"] = x
    box = found[:16]
    lines = ["اگر هر کدام از این اصطلاح‌ها را نمی‌دانی، اول درس «پایه از صفر» همان را بخوان (پیوندش در «پایه‌های لازم» همین درس است):"]
    seen_tt = set()
    for t, rx, g, ex, z in _TERM_RES:
        if rx.search(L["title"]) and z not in seen_tt:
            seen_tt.add(z)
            lines.append(f"• موضوع همین درس، «{t}»: {g}. اگر کاملاً برایت تازه است، اول ← پایه از صفر {fa(z)}: {ZERO_TITLES[z]}")
    for _, t, g, ex, z, _c in box:
        e = (" مثال: " + ex + ("" if ex[-1] in "؟.…»" else ".")) if ex and ex != "—" else ""
        lines.append(f"• {t}: {g}.{e} ← پایه از صفر {fa(z)}: {ZERO_TITLES[z]}")
    if len(found) > len(box):
        lines.append("• و اصطلاح‌های دیگری که در متن درس کنار نخستین کاربردشان معنی شده‌اند.")
    steps.insert(0, dict(t="اول این‌ها رو بلد باش", x="\n".join(lines), d="", m="هر اصطلاح بار اول در متن هم با [یعنی: …] معنی شده است."))
    # پیوند به ۳ درس پایه‌ای که بیشترین اصطلاح‌های این درس را دارند
    score = {}
    for z in title_z: score[z] = score.get(z, 0) + 100
    for pos, t, g, ex, z, c in found:
        score[z] = score.get(z, 0) + c + (3 if pos < 400 else 0)
    zs = sorted(score, key=lambda z: (-score[z], z))[:3]
    out = []
    for z in zs:
        ts = [t for _, t, *_r in found if _r[2] == z][:4]
        if z in title_z and not ts:
            out.append((zero_id(z), "موضوع همین درس را از صفر، با جمله‌های روزمره، در «پایه از صفر " + fa(z) + ": " + ZERO_TITLES[z] + "» بخوان."))
        else:
            out.append((zero_id(z), "اصطلاح «" + "»، «".join(ts) + "» در این درس به کار رفته؛ از صفر در «پایه از صفر " + fa(z) + ": " + ZERO_TITLES[z] + "» آموزش داده شده است."))
    return steps, out, 1

PREREQS = {}

def build_lesson(book, L, idx):
    n = L["n"]
    title = f"{book.get('title_prefix', 'درس')} {fa(n)}: {L['title']}"
    aug_steps, zp, off = augment(book, L)
    L['_off'] = off
    if zp: PREREQS[L['id']] = zp
    steps = []
    for i, s in enumerate(aug_steps, 1):
        steps.append(
            "                ZeroStep(\n"
            f"                    stepNumber = {i},\n"
            f"                    title = {ks(s['t'])},\n"
            f"                    simpleExplanation = {ks(s['x'].strip())},\n"
            f"                    visualDiagramText = {ks(s.get('d','').strip())},\n"
            f"                    memoryTrick = {ks(s.get('m','').strip())}\n"
            "                )")
    exs = []
    for e in L["examples"]:
        exs.append(
            "                WorkedExample(\n"
            f"                    question = {ks(e[0])},\n"
            f"                    stepByStepSolution = {ks(e[1])},\n"
            f"                    commonTrapAlert = {ks(e[2] if len(e) > 2 else '')}\n"
            "                )")
    q = L["check"]
    gl = ",\n".join(f"                GlossaryItem({ks(a)}, {ks(b)})" for a, b in L.get("glossary", []))
    kp = list(L.get("keypoints", []))
    if L.get("pages"):
        kp.append(f"منبع: {book['short']}، {L['pages']} ({book['edition_note']})")
    if L.get("prereq_note"):
        kp.insert(0, "پایه‌های لازم: " + L["prereq_note"])
    return f"""    private fun l{n:02d}() = ZeroLesson(
        id = {ks(L['id'])},
        subjectId = {ks(book['subject'])},
        orderIndex = {n},
        levelBadge = {ks(book['badge'] + ' • ' + L['chapter_title'].split(':')[0])},
        title = {ks(title)},
        subtitle = {ks(L['subtitle'])},
        estimatedMinutes = {L.get('minutes', 30)},
        whyStudentsStruggle = {ks(L['why'])},
        steps = listOf(
{",\n".join(steps)}
        ),
        goldenFormulas = {kl(L.get('formulas', []), "            ")},
        workedExamples = listOf(
{",\n".join(exs)}
        ),
        miniCheck = MiniCheckQuestion(
            question = {ks(q[0])},
            options = {kl(q[1], "                ")},
            correctIndex = {q[2]},
            explanation = {ks(q[3] if not book.get('no_term_box') or 'تألیفی' in q[3] else q[3] + ' (پایه — تألیفی)')}
        ),
        grade = Grade.{book['grade']},
        bookTitle = {ks(book['title'])},
        chapterNumber = {L['chapter']},
        chapterTitle = {ks(L['chapter_title'])},
        sectionNumber = {n},
        sectionType = SectionType.LESSON,
        keyPoints = {kl(kp, "            ")},
        examTraps = {kl(L.get('traps', []), "            ")},
        glossary = {"listOf(\n" + gl + "\n        )" if gl else "emptyList()"}
    )
"""

def build_file(mod):
    B, LS = mod.BOOK, mod.LESSONS
    body = "\n".join(build_lesson(B, L, i) for i, L in enumerate(LS))
    calls = ", ".join(f"l{L['n']:02d}()" for L in LS)
    figs = []
    for L in LS:
        for j, f in enumerate(L.get("figures", []), 1):
            figs.append(
                "        LessonFigure(\n"
                f"            id = {ks(L['id'] + '-fig' + str(j))},\n"
                f"            lessonId = {ks(L['id'])},\n"
                f"            afterStep = {f.get('after', 1) + L.get('_off', 0)},\n"
                f"            title = {ks(f['title'])},\n"
                f"            caption = {ks(f.get('caption',''))},\n"
                f"            svg = {ks(f['svg'])},\n"
                f"            source = {ks(f.get('source',''))}\n"
                "        )")
    header = f"""package com.example.data.curriculum

// تولید خودکار از tools/persian_ketab1406/{mod.__name__}.py — دستی ویرایش نکنید.
// {B['title']} — {B['edition_note']}
// منبع رسمی: {B['url']}
"""
    figblock = ""
    if figs and B.get("figures_object"):
        header = header.replace("package com.example.data.curriculum\n", "package com.example.data.curriculum\n\nimport com.example.data.figures.LessonFigure\nimport com.example.data.figures.LessonFigureSet\n")
        figblock = f"""
object {B['figures_object']} : LessonFigureSet {{
    override val figures: List<LessonFigure> by lazy {{
        listOf(
{",\n".join(figs)}
        )
    }}
}}
"""
    return header + f"""
object {B['object']} {{
    val lessons: List<ZeroLesson> by lazy {{ listOf({calls}) }}

{body}}}
""" + figblock

def check(mod):
    errs = []
    for L in mod.LESSONS:
        if len(L["examples"]) < 6: errs.append(f"{L['id']}: only {len(L['examples'])} examples")
        q = L["check"]
        if not (0 <= q[2] < len(q[1])): errs.append(f"{L['id']}: bad correctIndex")
    return errs

def write_prereqs(out_dir):
    lines = ["package com.example.data.curriculum", "", "// تولید خودکار از tools/persian_ketab1406/gen.py — دستی ویرایش نکنید.",
             "// پیوند هر درس کتاب‌محور فارسی/فنون به درس‌های «پایه از صفر» (far0-NN) بر پایهٔ اصطلاح‌های فنیِ به‌کاررفته در آن.",
             "object PersianZeroPrereqs1406 {", "    val map: Map<String, List<Pair<String, String>>> = mapOf("]
    for lid in sorted(PREREQS):
        items = ", ".join(f"{ks(a)} to {ks(b)}" for a, b in PREREQS[lid])
        lines.append(f"        {ks(lid)} to listOf({items}),")
    lines += ["    )", "}", ""]
    open(os.path.join(out_dir, "PersianZeroPrereqs1406.kt"), "w").write("\n".join(lines))

if __name__ == "__main__":
    sys.path.insert(0, os.path.dirname(__file__))
    out_dir = os.path.join(os.path.dirname(__file__), "../../app/src/main/java/com/example/data/curriculum")
    for name in sys.argv[1:]:
        m = importlib.import_module(name)
        for e in check(m): print("WARN", e)
        p = os.path.join(out_dir, m.BOOK["file"])
        open(p, "w").write(build_file(m))
        print("wrote", p, len(m.LESSONS), "lessons", sum(len(L.get('figures', [])) for L in m.LESSONS), "figures")
    write_prereqs(out_dir)
    print("prereq map", len(PREREQS))
