#!/usr/bin/env python3
"""
v7 «کتاب دقیق ۱۴۰۶» — عربی، زبان قرآن ۱، ۲ و ۳ (رشتهٔ ادبیات و علوم انسانی).
Generates Kotlin from tools/v7arabic/<book>.py:
  app/src/main/java/com/example/data/curriculum/v7/ArabicBook1406<Ar10|Ar11|Ar12>.kt
  app/src/main/java/com/example/data/figures/ArabicFigures1406.kt
  app/src/main/java/com/example/data/curriculum/v7/ArabicBookIndex1406.kt
Usage: python3 tools/v7arabic/gen.py     Edit the .py sources, not the generated Kotlin.
"""
import importlib.util, os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
CUR = os.path.join(ROOT, "app/src/main/java/com/example/data/curriculum/v7")
FIG = os.path.join(ROOT, "app/src/main/java/com/example/data/figures/ArabicFigures1406.kt")
BOOKS = ["ar10", "ar11", "ar12"]
sys.path.insert(0, HERE)
import retired as RET
PATTERNS = [[2, 0, 3, 1], [1, 3, 0, 2], [3, 1, 2, 0], [0, 2, 1, 3]]
MINI_K = 0
HARAKAT = re.compile("[\u064B-\u0652]")
AR_WORD = re.compile("[\u0621-\u064A\u0671\u06CC\u06A9\u064B-\u0652\u0670]+")

FA_YK = str.maketrans({"\u064A": "\u06CC", "\u0643": "\u06A9", "\u0649": "\u06CC"})

def fyk(s):
    """ي→ی ك→ک ى→ی (harakat kept) — ExampleUnitTest forbids raw Arabic Yeh/Kaf in titles and step bodies."""
    return str(s).translate(FA_YK)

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
    tags = set(re.findall(r"<([a-zA-Z]+)", svg))
    ok = {"svg","g","rect","circle","ellipse","line","polyline","polygon","path","text","tspan","title","desc","animate","animateTransform"}
    assert tags <= ok, (where, tags - ok)
    assert "%" not in re.sub(r"<text[^>]*>.*?</text>", "", svg, flags=re.S), (where, "percent lengths")

def lesson_fun(i, L, B):
    o = ["    private fun l%d() = ZeroLesson(" % i,
         "        id = %s," % k(L["id"]),
         "        subjectId = \"arabic\",",
         "        orderIndex = %d," % L["n"],
         "        levelBadge = %s," % k("%s · درس %s" % (B["short"], fa(L["n"]))),
         "        title = %s," % k(fyk(L["title"])),
         "        subtitle = %s," % k(L["sub"]),
         "        estimatedMinutes = %d," % L.get("mins", 40),
         "        whyStudentsStruggle = %s," % k(L["why"]),
         "        steps = listOf("]
    for j, st in enumerate(L["steps"], 1):
        t, body = st[0], st[1]
        dia = st[2] if len(st) > 2 else ""
        tr = st[3] if len(st) > 3 else ""
        o.append("            ZeroStep(%d, %s, %s, %s, %s)," % (j, k(t), k(fyk(body)), k(dia), k(tr)))
    o[-1] = o[-1].rstrip(",")
    o.append("        ),")
    o.append("        goldenFormulas = %s," % kl(L.get("formulas", [])))
    o.append("        workedExamples = listOf(")
    for q, sol, trap in L["ex"]:
        o.append("            WorkedExample(%s, %s, %s)," % (k(q), k(sol), k(trap)))
    o[-1] = o[-1].rstrip(",")
    o.append("        ),")
    q, opts, ci, ex = L["mini"]
    assert len(opts) == 4 and 0 <= ci < 4 and len(set(opts)) == 4, L["id"]
    global MINI_K
    pos = PATTERNS[(MINI_K // 4) % 4][MINI_K % 4]; MINI_K += 1
    opts = list(opts); right = opts.pop(ci); opts.insert(pos, right); ci = pos
    o.append("        miniCheck = MiniCheckQuestion(%s, %s, %d, %s)," % (k(q), kl(opts), ci, k(ex)))
    o.append("        grade = Grade.%s," % B["grade"])
    o.append("        bookTitle = %s," % k(B["book_title"]))
    o.append("        chapterNumber = %d," % B["folder"])
    o.append("        chapterTitle = %s," % k(B["folder_title"]))
    o.append("        sectionNumber = %d," % L["n"])
    o.append("        keyPoints = %s," % kl(L.get("keys", [])))
    o.append("        examTraps = %s," % kl(L.get("traps", [])))
    gl = L.get("gloss", [])
    o.append("        glossary = %s" % ("listOf(" + ", ".join("GlossaryItem(%s, %s)" % (k(a), k(b)) for a, b in gl) + ")" if gl else "emptyList()"))
    o.append("    )")
    return "\n".join(o)

def fa(n):
    return str(n).translate(str.maketrans("0123456789", "۰۱۲۳۴۵۶۷۸۹"))

def harakat_report(L):
    """Share of Arabic words (≥3 letters, in «» or lines marked AR) that carry harakat — warn when low."""
    txt = " ".join(st[1] for st in L["steps"]) + " " + " ".join(q + " " + s for q, s, _ in L["ex"])
    quoted = re.findall(r"«([^»]+)»", txt)
    words = [w for qq in quoted for w in AR_WORD.findall(qq) if len(HARAKAT.sub("", w)) >= 3 and "ـ" not in w and re.search("[\u0621-\u064A]", w)]
    # only Arabic-script words that are Arabic (contain ة or ال or harakat)
    ar = [w for w in words if HARAKAT.search(w) or "ة" in w or w.startswith("ال")]
    bare = [w for w in ar if not HARAKAT.search(w)]
    return len(ar), bare

def main():
    os.makedirs(CUR, exist_ok=True)
    index, figs, prereqs, ids, objs = [], [], [], set(), []
    for name in BOOKS:
        p = os.path.join(HERE, name + ".py")
        if not os.path.exists(p):
            continue
        m = load(name); B = m.BOOK; objs.append(B["obj"])
        out = ["package com.example.data.curriculum", "",
               "// GENERATED by tools/v7arabic/gen.py from tools/v7arabic/%s.py — edit the source, not this file." % name,
               "// %s — %s" % (B["book_title"], B["edition"]),
               "// منبع: %s" % B["source"],
               "// متن عربی درس‌ها، آیه‌ها و مثال‌های «اعلموا» و «اختبر نفسك» از کتاب رسمی (با حرکت‌گذاری کامل) است؛",
               "// ترجمه‌ها و توضیح‌ها تألیفی‌اند و از روی صفحه‌های کتاب بررسی شده‌اند.", "",
               "object %s {" % B["obj"],
               "    val lessons: List<ZeroLesson> by lazy(LazyThreadSafetyMode.PUBLICATION) {",
               "        listOf(" + ", ".join("l%d()" % (i + 1) for i in range(len(m.LESSONS))) + ")",
               "    }", ""]
        nums = [L["n"] for L in m.LESSONS]
        assert nums == list(range(1, len(nums) + 1)), (name, nums)
        nex = 0
        for i, L in enumerate(m.LESSONS, 1):
            assert L["id"] not in ids, L["id"]; ids.add(L["id"])
            nsteps = len(L["steps"])
            pts = L.get("points", 1)
            assert len(L["ex"]) >= 8 * pts, (L["id"], len(L["ex"]), pts)
            assert L.get("traps") and L.get("gloss") and L.get("keys"), ("missing traps/gloss/keys", L["id"])
            assert L.get("prereq") or L["n"] == 1 and name == "ar10", ("missing prereq", L["id"])
            for q, sol, trap in L["ex"]:
                assert q.strip() and sol.strip(), L["id"]
            assert "گزینه" not in L["mini"][3], ("mini explanation must not cite option numbers", L["id"])
            n_ar, bare = harakat_report(L)
            if bare:
                print("  [harakat?]", L["id"], len(bare), "/", n_ar, bare[:12])
            nex += len(L["ex"])
            out.append(lesson_fun(i, L, B)); out.append("")
            index.append((L["id"], B["grade"], B["folder"], B["folder_title"], L["n"]))
            for pid, note in L.get("prereq", []):
                prereqs.append((L["id"], pid, note))
            for fi, F in enumerate(L.get("figs", []), 1):
                check_svg(F["svg"], L["id"])
                assert 0 <= F.get("after", 0) <= nsteps, (L["id"], F.get("after"))
                figs.append((L["id"] + "-fig%d" % fi, L["id"], F.get("after", 0), F["title"], F.get("caption", ""), F["svg"].strip(), F.get("source", "")))
        out.append("}")
        open(os.path.join(CUR, "%s.kt" % B["obj"]), "w", encoding="utf-8").write("\n".join(out) + "\n")
        print(name, len(m.LESSONS), "lessons", nex, "examples", sum(len(L.get("figs", [])) for L in m.LESSONS), "figs")
    for a, b, _ in prereqs:
        assert b in ids, ("prereq target missing", a, b)
    f = ["package com.example.data.figures", "",
         "// GENERATED by tools/v7arabic/gen.py — شکل‌های عربی، زبان قرآن ۱ تا ۳ (v7): باب‌های فعل، اعراب، شرط و …", "",
         "object ArabicFigures1406 : LessonFigureSet {",
         "    override val figures: List<LessonFigure> by lazy(LazyThreadSafetyMode.PUBLICATION) { listOf(" + ", ".join("f%d()" % (i + 1) for i in range(len(figs))) + ") }", ""]
    for i, (fid, lid, after, title, cap, svg, src) in enumerate(figs, 1):
        f.append("    private fun f%d() = LessonFigure(id = %s, lessonId = %s, afterStep = %d, title = %s, caption = %s, svg = %s, source = %s)" % (i, k(fid), k(lid), after, k(title), k(cap), k(svg), k(src)))
    f.append("}")
    open(FIG, "w", encoding="utf-8").write("\n".join(f) + "\n")
    retired = sorted(set(RET.ALIASES) - ids)
    for old, new in RET.ALIASES.items():
        if new in ("ar11", "ar12") : continue
    pending = {o: n for o, n in RET.ALIASES.items() if n not in ids}
    aliases = {o: n for o, n in RET.ALIASES.items() if n in ids and o not in ids}
    retired = sorted(aliases)
    x = ["package com.example.data.curriculum", "",
         "// GENERATED by tools/v7arabic/gen.py — نمایهٔ درس‌های کتاب‌محور v7 عربی (زبان قرآن ۱، ۲ و ۳ انسانی).", "",
         "/** هر درس کتاب رسمی عربی دقیقاً یک بار: پایه، پوشهٔ کتاب، شمارهٔ درس، پیش‌نیازها؛ و درس‌های تکراری/نادرست قدیمی که حذف شده‌اند. */",
         "object ArabicBookIndex1406 {",
         "    val lessons: List<ZeroLesson> by lazy(LazyThreadSafetyMode.PUBLICATION) {",
         "        " + (" + ".join("%s.lessons" % o for o in objs) if objs else "emptyList()"),
         "    }", "",
         "    class Entry(val grade: Grade, val folderNum: Int, val folderTitle: String, val bookLessonNum: Int)", "",
         "    private val entries: Map<String, Entry> by lazy(LazyThreadSafetyMode.PUBLICATION) {",
         "        hashMapOf("]
    for lid, g, fo, ft, n in index:
        x.append("            %s to Entry(Grade.%s, %d, %s, %d)," % (k(lid), g, fo, k(ft), n))
    x[-1] = x[-1].rstrip(",")
    x += ["        )", "    }", "",
          "    /** شناسهٔ قدیمی → شناسهٔ درس کتاب‌محور (برای نشانک‌ها و پیشرفت ذخیره‌شده). درس قدیمی از فهرست حذف می‌شود. */",
          "    val aliases: Map<String, String> by lazy(LazyThreadSafetyMode.PUBLICATION) {",
          "        hashMapOf("]
    for a, b in sorted(aliases.items()):
        x.append("            %s to %s," % (k(a), k(b)))
    x[-1] = x[-1].rstrip(",")
    x += ["        )", "    }", "",
          "    /** پیش‌نیازهای صریح هر درس: (شناسهٔ پیش‌نیاز، دلیل). */",
          "    val prerequisites: Map<String, List<Pair<String, String>>> by lazy(LazyThreadSafetyMode.PUBLICATION) {",
          "        listOf("]
    for a, b, note in prereqs:
        x.append("            Triple(%s, %s, %s)," % (k(a), k(b), k(note)))
    if prereqs: x[-1] = x[-1].rstrip(",")
    x += ["        ).groupBy({ it.first }, { it.second to it.third })", "    }", "",
          "    fun owns(id: String): Boolean = entries.containsKey(id)",
          "    fun isRetired(id: String): Boolean = aliases.containsKey(id)",
          "    fun folder(id: String): Pair<Int, String>? = entries[id]?.let { it.folderNum to it.folderTitle }",
          "    fun grade(id: String): Grade? = entries[id]?.grade",
          "    fun bookLessonNum(id: String): Int? = entries[id]?.bookLessonNum",
          "}"]
    open(os.path.join(CUR, "ArabicBookIndex1406.kt"), "w", encoding="utf-8").write("\n".join(x) + "\n")
    print("index", len(index), "aliases(retired now)", len(aliases), "pending(target book not written yet)", len(pending), "figs", len(figs), "prereqs", len(prereqs))

if __name__ == "__main__":
    main()
