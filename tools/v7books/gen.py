#!/usr/bin/env python3
"""
v7 «کتاب دقیق ۱۴۰۶» — فلسفه، منطق، روان‌شناسی، اقتصاد، ریاضی و آمار.
Generates Kotlin lesson objects from tools/v7books/<book>.py (one module per official textbook):
  app/src/main/java/com/example/data/curriculum/v7/Book1406<Obj>.kt
  app/src/main/java/com/example/data/figures/PhiloMathFigures1406.kt
  app/src/main/java/com/example/data/curriculum/v7/PhiloMathBookIndex1406.kt
Usage: python3 tools/v7books/gen.py   (regenerates all books listed in BOOKS)
Edit the .py sources, not the generated Kotlin.
"""
import importlib.util, os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
CUR = os.path.join(ROOT, "app/src/main/java/com/example/data/curriculum/v7")
FIG = os.path.join(ROOT, "app/src/main/java/com/example/data/figures/PhiloMathFigures1406.kt")
BOOKS = ["logic10", "econ10", "math1", "math2", "math3", "phil1", "phil2", "psych11"]
import retired as RET
import basics as BAS
import aistudio_cb0d7c67 as AIS
TITLES = {}
ORIG_TITLES = {}
BOX = "اول این‌ها رو بلد باش"
OBJS = []
PATTERNS = [[2, 0, 3, 1], [1, 3, 0, 2], [3, 1, 2, 0], [0, 2, 1, 3]]
MINI_K = 0

def k(s):
    s = str(s).replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$').replace('\n', '\\n')
    return '"' + s + '"'

def kl(xs):
    return "listOf(" + ", ".join(k(x) for x in xs) + ")" if xs else "emptyList()"

def load(name):
    spec = importlib.util.spec_from_file_location(name, os.path.join(HERE, name + ".py"))
    m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m); return m

def check_svg(svg, where):
    assert svg.strip().startswith("<svg") and "viewBox" in svg, where
    bad = re.findall(r"<(image|use|defs|linearGradient|radialGradient|filter|mask|clipPath|foreignObject|marker)\b", svg)
    assert not bad, (where, bad)
    tags = set(re.findall(r"<([a-zA-Z]+)", svg))
    ok = {"svg","g","rect","circle","ellipse","line","polyline","polygon","path","text","tspan","title","desc","animate","animateTransform"}
    assert tags <= ok, (where, tags - ok)

def order_index(L, nrecap):
    """مرورهای پیش‌نیاز (recap، بدون شمارهٔ کتاب) پیش از درس ۱ و به ترتیب order خودشان؛ درس‌های کتاب پس از آن‌ها.
    درس‌های افزودهٔ AI Studio (aistudio=True) order خودشان را دارند و شمارهٔ درس‌های قبلی را جابه‌جا نمی‌کنند."""
    return L["order"] if L.get("recap") else nrecap + L["n"]


def apply_aistudio(name, m):
    """افزوده‌های کامیت cb0d7c67 (AI Studio) از tools/v7books/aistudio_cb0d7c67.py؛ هیچ متن قبلی حذف نمی‌شود."""
    for L in m.LESSONS:
        P = AIS.PATCH.get(L["id"])
        if not P:
            continue
        shift = 1 if L.get("basics") else 0
        steps = [tuple(st) + ("",) * (4 - len(st)) for st in L["steps"]]
        for num, d in P.get("steps", {}).items():
            t, body, dia, tr = steps[num - 1 - shift]
            steps[num - 1 - shift] = (t, body, d.get("dia", dia), d.get("tr", tr))
        L["steps"] = steps
        for j, trap in P.get("ex_trap", {}).items():
            q, sol, _ = L["ex"][j]
            L["ex"][j] = (q, sol, trap)
        if "formulas" in P:
            L["formulas"] = list(P["formulas"])
        if "title" in P:
            # جعبهٔ «اول این‌ها رو بلد باش» درس‌های کتاب همان عنوان قبلی را نشان می‌دهد (متن درس‌های کتاب دست نمی‌خورد)
            ORIG_TITLES[L["id"]] = L["title"]
            L["title"] = P["title"]
        if P.get("prereq_add"):
            L["prereq"] = list(L.get("prereq", [])) + list(P["prereq_add"])
    for after, NL in AIS.NEW.get(name, []):
        NL = dict(NL)
        assert NL.get("aistudio") and NL.get("recap"), NL["id"]
        ids = [x["id"] for x in m.LESSONS]
        pos = 0 if after is None else ids.index(after) + 1
        while pos < len(m.LESSONS) and m.LESSONS[pos].get("aistudio"):
            pos += 1
        m.LESSONS.insert(pos, NL)

def lesson_fun(i, L, B, nrecap=0):
    o = []
    o.append("    private fun l%d() = ZeroLesson(" % i)
    o.append("        id = %s," % k(L["id"]))
    o.append("        subjectId = %s," % k(B["subject"]))
    o.append("        orderIndex = %d," % order_index(L, nrecap))
    o.append("        levelBadge = %s," % k(B["short"] + " · " + L["part"]))
    o.append("        title = %s," % k(L["title"]))
    o.append("        subtitle = %s," % k(L["sub"]))
    o.append("        estimatedMinutes = %d," % L.get("mins", 30))
    o.append("        whyStudentsStruggle = %s," % k(L["why"]))
    o.append("        steps = listOf(")
    steps = list(L["steps"])
    if L.get("basics"):
        lines = []
        for term, d, exm, fid in L["basics"]:
            ln = "• «%s»: %s" % (term, d)
            if exm: ln += " مثال: %s" % exm
            if fid and fid != L["id"] and fid in TITLES: ln += " ← اگر بلد نیستی: «%s»" % TITLES[fid]
            lines.append(ln)
        steps.insert(0, (BOX, "این درس این واژه‌ها را به کار می‌برد. هر کدام را در یک جملهٔ ساده ببین؛ اگر هنوز گنگ است، اول درس پایه‌اش را بخوان.\n" + "\n".join(lines), "", "یک بار بلند بخوان: واژه ← معنا ← مثال."))
    for j, st in enumerate(steps, 1):
        t, body = st[0], st[1]
        dia = st[2] if len(st) > 2 else ""
        tr = st[3] if len(st) > 3 else ""
        o.append("            ZeroStep(%d, %s, %s, %s, %s)," % (j, k(t), k(body), k(dia), k(tr)))
    o[-1] = o[-1].rstrip(",")
    o.append("        ),")
    o.append("        goldenFormulas = %s," % kl(L.get("formulas", [])))
    o.append("        workedExamples = listOf(")
    for q, sol, trap in L["ex"]:
        o.append("            WorkedExample(%s, %s, %s)," % (k(q), k(sol), k(trap)))
    o[-1] = o[-1].rstrip(",")
    o.append("        ),")
    q, opts, ci, ex = L["mini"]
    if L.get("recap") and not q.startswith("«پایه"): q = "«پایه — تألیفی» " + q
    assert len(opts) == 4 and 0 <= ci < 4 and len(set(opts)) == 4, L["id"]
    if not L.get("aistudio"):
        # جای گزینهٔ درست را به‌صورت قطعی و متوازن می‌چرخانیم (۲۵٪ هر جایگاه)
        # (درس‌های AI Studio ترتیب خودشان را دارند تا چرخش درس‌های قبلی عوض نشود)
        global MINI_K
        pos = PATTERNS[(MINI_K // 4) % 4][MINI_K % 4]; MINI_K += 1
        opts = list(opts); right = opts.pop(ci); opts.insert(pos, right); ci = pos
    o.append("        miniCheck = MiniCheckQuestion(%s, %s, %d, %s)," % (k(q), kl(opts), ci, k(ex)))
    o.append("        grade = Grade.%s," % B["grade"])
    o.append("        bookTitle = %s," % k(B["book_title"]))
    o.append("        chapterNumber = %d," % B["folder"])
    o.append("        chapterTitle = %s," % k(L["part"]))
    o.append("        sectionNumber = %d," % L["n"])  # مرور = ۰ تا پیش از درس ۱ کتاب بنشیند
    o.append("        keyPoints = %s," % kl(L.get("keys", [])))
    o.append("        examTraps = %s," % kl(L.get("traps", [])))
    gl = L.get("gloss", [])
    o.append("        glossary = %s" % ("listOf(" + ", ".join("GlossaryItem(%s, %s)" % (k(a), k(b)) for a, b in gl) + ")" if gl else "emptyList()"))
    o.append("    )")
    return "\n".join(o)

def main():
    os.makedirs(CUR, exist_ok=True)
    index, figs, prereqs, ids = [], [], [], set()
    global OBJS; OBJS = []
    mods = {}
    for name in BOOKS:
        if os.path.exists(os.path.join(HERE, name + ".py")):
            mods[name] = load(name)
            apply_aistudio(name, mods[name])
            for L in mods[name].LESSONS:
                TITLES[L["id"]] = ORIG_TITLES.get(L["id"], L["title"])
                if L["id"] in BAS.BASICS: L["basics"] = BAS.BASICS[L["id"]]
    for name in BOOKS:
        if name not in mods:
            continue
        m = mods[name]; B = m.BOOK; OBJS.append(B["obj"])
        out = ["package com.example.data.curriculum", "",
               "// GENERATED by tools/v7books/gen.py from tools/v7books/%s.py — edit the source, not this file." % name,
               "// %s — %s" % (B["book_title"], B["edition"]),
               "// منبع: %s" % B["source"],
               "// متن آموزشی تألیفی و بازنویسی‌شده بر پایهٔ ساختار و مفاهیم کتاب رسمی است؛ نقل مستقیم کتاب نیست.", "",
               "object %s {" % B["obj"],
               "    val lessons: List<ZeroLesson> by lazy(LazyThreadSafetyMode.PUBLICATION) {",
               "        listOf(" + ", ".join("l%d()" % (i + 1) for i in range(len(m.LESSONS))) + ")",
               "    }", ""]
        nums = [L["n"] for L in m.LESSONS if not L.get("recap")]
        assert nums == list(range(1, len(nums) + 1)), (name, nums)
        assert all(L["n"] == 0 for L in m.LESSONS if L.get("recap")), name
        rec = [L for L in m.LESSONS if L.get("recap") and not L.get("aistudio")]
        assert [L.get("order") for L in rec] == list(range(1, len(rec) + 1)), (name, "recap order must be 1..k", [L.get("order") for L in rec])
        assert [L for L in m.LESSONS if not L.get("aistudio")][:len(rec)] == rec, (name, "recap lessons must come first")
        assert all(L.get("recap") for L in m.LESSONS[:len(m.LESSONS) - len(nums)]), (name, "AI Studio lessons sit among the recap lessons")
        nrecap = len(rec)
        for i, L in enumerate(m.LESSONS, 1):
            assert L["id"] not in ids, L["id"]; ids.add(L["id"])
            nsteps = len(L["steps"])
            assert nsteps >= 2 and len(L["ex"]) >= 6, (L["id"], nsteps, len(L["ex"]))
            assert (L.get("figs") or L.get("aistudio")) and L.get("traps") and L.get("gloss") and L.get("keys"), ("missing figs/traps/gloss/keys", L["id"])
            assert L.get("prereq") or L["n"] <= 1 or L.get("recap"), ("missing prereq", L["id"])
            assert L.get("recap") or len(L.get("basics", [])) >= 3, ("missing basics box", L["id"])
            shift = 1 if L.get("basics") else 0
            nsteps += shift
            have = {pid for pid, _ in L.get("prereq", [])}
            for term, d, exm, fid in L.get("basics", []):
                if fid and fid != L["id"] and fid not in have:
                    assert fid in TITLES, ("basics link missing", L["id"], fid)
                    have.add(fid); L.setdefault("prereq", []).append((fid, "«%s» را از صفر این‌جا ببین." % term))
            for q, sol, trap in L["ex"]:
                assert q.strip() and sol.strip(), L["id"]
            assert not re.search(r"گزینه\S*\s*(اول|دوم|سوم|چهارم|[۱۲۳۴1234])", L["mini"][3]), ("mini explanation must not cite option numbers", L["id"])
            out.append(lesson_fun(i, L, B, nrecap)); out.append("")
            index.append((L["id"], B["grade"], B["folder"], B["folder_title"], L["n"]))  # مرور: شمارهٔ کتاب ۰
            for pid, note in L.get("prereq", []):
                prereqs.append((L["id"], pid, note))
            for fi, F in enumerate(L.get("figs", []), 1):
                check_svg(F["svg"], L["id"])
                assert 0 <= F.get("after", 0) + shift <= nsteps, (L["id"], F.get("after"))
                figs.append((L["id"] + "-fig%d" % fi, L["id"], F.get("after", 0) + shift, F["title"], F.get("caption", ""), F["svg"].strip(), F.get("source", "")))
        out.append("}")
        open(os.path.join(CUR, "Book1406%s.kt" % B["obj"].replace("Book1406", "")), "w", encoding="utf-8").write("\n".join(out) + "\n")
        print(name, len(m.LESSONS), "lessons", sum(len(L["ex"]) for L in m.LESSONS), "examples", sum(len(L.get("figs", [])) for L in m.LESSONS), "figs")
    for a, b, _ in prereqs:
        assert b in ids, ("prereq target missing", a, b)
    # figures
    f = ["package com.example.data.figures", "",
         "// GENERATED by tools/v7books/gen.py — شکل‌های فلسفه، منطق، روان‌شناسی، اقتصاد و ریاضی و آمار (v7)", "",
         "object PhiloMathFigures1406 : LessonFigureSet {",
         "    override val figures: List<LessonFigure> by lazy(LazyThreadSafetyMode.PUBLICATION) { listOf(" + ", ".join("f%d()" % (i + 1) for i in range(len(figs))) + ") }", ""]
    for i, (fid, lid, after, title, cap, svg, src) in enumerate(figs, 1):
        f.append("    private fun f%d() = LessonFigure(id = %s, lessonId = %s, afterStep = %d, title = %s, caption = %s, svg = %s, source = %s)" % (i, k(fid), k(lid), after, k(title), k(cap), k(svg), k(src)))
    f.append("}")
    open(FIG, "w", encoding="utf-8").write("\n".join(f) + "\n")
    # index
    retired = sorted(set(RET.RETIRED) - ids)
    for old, new in RET.ALIASES.items():
        assert new in ids, ("alias target missing", old, new)
    x = ["package com.example.data.curriculum", "",
         "// GENERATED by tools/v7books/gen.py — نمایهٔ درس‌های کتاب‌محور v7 (فلسفه، منطق، روان‌شناسی، اقتصاد، ریاضی و آمار).", "",
         "/** هر درس کتاب رسمی دقیقاً یک بار: پایه، پوشهٔ کتاب، شمارهٔ درس، پیش‌نیازها؛ و درس‌های تکراری/نادرست قدیمی که حذف شده‌اند. */",
         "object PhiloMathBookIndex1406 {",
         "    /** همهٔ درس‌های کتاب‌محور این بخش، به ترتیب کتاب. */",
         "    val lessons: List<ZeroLesson> by lazy(LazyThreadSafetyMode.PUBLICATION) {",
         "        " + (" + ".join("%s.lessons" % o for o in OBJS) if OBJS else "emptyList()"),
         "    }", "",
         "    class Entry(val grade: Grade, val folderNum: Int, val folderTitle: String, val bookLessonNum: Int)", "",
         "    private val entries: Map<String, Entry> by lazy(LazyThreadSafetyMode.PUBLICATION) {",
         "        hashMapOf("]
    for lid, g, fo, ft, n in index:
        x.append("            %s to Entry(Grade.%s, %d, %s, %d)," % (k(lid), g, fo, k(ft), n))
    x[-1] = x[-1].rstrip(",")
    x += ["        )", "    }", "",
          "    /** درس‌های قدیمی تکراری یا ناسازگار با کتاب رسمی که از فهرست حذف شده‌اند. */",
          "    val retiredIds: Set<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {",
          "        hashSetOf(" + ", ".join(k(r) for r in retired) + ")", "    }", "",
          "    /** شناسهٔ قدیمی → شناسهٔ درس کتاب‌محور (برای نشانک‌ها و پیشرفت ذخیره‌شده). */",
          "    val aliases: Map<String, String> by lazy(LazyThreadSafetyMode.PUBLICATION) {",
          "        hashMapOf(" + ", ".join("%s to %s" % (k(a), k(b)) for a, b in sorted(RET.ALIASES.items())) + ")", "    }", "",
          "    /** پیش‌نیازهای صریح هر درس: (شناسهٔ پیش‌نیاز، دلیل). */",
          "    val prerequisites: Map<String, List<Pair<String, String>>> by lazy(LazyThreadSafetyMode.PUBLICATION) {",
          "        listOf("]
    for a, b, note in prereqs:
        x.append("            Triple(%s, %s, %s)," % (k(a), k(b), k(note)))
    if prereqs: x[-1] = x[-1].rstrip(",")
    x += ["        ).groupBy({ it.first }, { it.second to it.third })", "    }", "",
          "    fun owns(id: String): Boolean = entries.containsKey(id)",
          "    fun entry(id: String): Entry? = entries[id]",
          "    fun isRetired(id: String): Boolean = id in retiredIds",
          "    fun folder(id: String): Pair<Int, String>? = entries[id]?.let { it.folderNum to it.folderTitle }",
          "    fun grade(id: String): Grade? = entries[id]?.grade",
          "    fun bookLessonNum(id: String): Int? = entries[id]?.bookLessonNum",
          "}"]
    open(os.path.join(CUR, "PhiloMathBookIndex1406.kt"), "w", encoding="utf-8").write("\n".join(x) + "\n")
    print("index", len(index), "retired", len(retired), "aliases", len(RET.ALIASES), "figs", len(figs), "prereqs", len(prereqs))

if __name__ == "__main__":
    sys.path.insert(0, HERE); main()
