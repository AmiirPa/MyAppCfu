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

def build_lesson(book, L, idx):
    n = L["n"]
    title = f"درس {fa(n)}: {L['title']}"
    steps = []
    for i, s in enumerate(L["steps"], 1):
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
            explanation = {ks(q[3])}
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
                f"            afterStep = {f.get('after', 1)},\n"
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

if __name__ == "__main__":
    sys.path.insert(0, os.path.dirname(__file__))
    out_dir = os.path.join(os.path.dirname(__file__), "../../app/src/main/java/com/example/data/curriculum")
    for name in sys.argv[1:]:
        m = importlib.import_module(name)
        for e in check(m): print("WARN", e)
        p = os.path.join(out_dir, m.BOOK["file"])
        open(p, "w").write(build_file(m))
        print("wrote", p, len(m.LESSONS), "lessons", sum(len(L.get('figures', [])) for L in m.LESSONS), "figures")
