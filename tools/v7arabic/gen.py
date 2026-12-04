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
VOCAB = os.path.join(CUR, "ArabicVocabFlashcards1406.kt")
BOOKS = ["ar0", "ar10", "ar11", "ar12"]  # ar0 = «پایه از صفر مطلق» (پایه — تألیفی)، پوشهٔ ۱
sys.path.insert(0, HERE)
import retired as RET
import basics as BAS
TITLES = {}
ZERO_IDS = {}
BOX = "اول این‌ها رو بلد باش"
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

def basics_step(L):
    """گام «اول این‌ها رو بلد باش»: هر واژه یک جمله + مثال + پیوند به درس پایه."""
    lines = []
    for term, d, exm, ref in L["basics"]:
        ln = "• «%s»: %s مثال: %s" % (term, d, exm)
        fid = ZERO_IDS[ref] if isinstance(ref, int) else ref
        if fid == L["id"]:
            ln += " (همین درس، پایین‌تر)"
        else:
            ln += " ← اگر بلد نیستی: «%s»" % TITLES[fid]
        lines.append(ln)
    body = ("این درس این واژه‌ها را به کار می‌برد. هر کدام را در یک جملهٔ ساده و یک مثال کوچک ببین؛ "
            "اگر هنوز گنگ است، اول درس پایه‌اش را بخوان (دکمهٔ «پیش‌نیازها» هم همین درس‌ها را نشان می‌دهد).\n\n" + "\n".join(lines))
    return (BOX, body, "", "یک بار بلند بخوان: واژه ← معنا ← مثال. هر کدام گنگ بود، روی پیوند پایه‌اش برو.")

def lesson_fun(i, L, B):
    zero = B.get("zero", False)
    badge = ("%s %s · پایه — تألیفی" % (B["short"], fa(L["n"]))) if zero else ("%s · درس %s" % (B["short"], fa(L["n"])))
    o = ["    private fun l%d() = ZeroLesson(" % i,
         "        id = %s," % k(L["id"]),
         "        subjectId = \"arabic\",",
         "        orderIndex = %d," % L["n"],
         "        levelBadge = %s," % k(badge),
         "        title = %s," % k(fyk(L["title"])),
         "        subtitle = %s," % k(L["sub"]),
         "        estimatedMinutes = %d," % L.get("mins", 40),
         "        whyStudentsStruggle = %s," % k(L["why"]),
         "        steps = listOf("]
    steps = ([basics_step(L)] if L.get("basics") else []) + list(L["steps"])
    for j, st in enumerate(steps, 1):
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
    if zero and not q.startswith("«پایه"):
        q = "«پایه — تألیفی» " + q
    assert len(opts) == 4 and 0 <= ci < 4 and len(set(opts)) == 4, L["id"]
    global MINI_K
    pos = PATTERNS[(MINI_K // 4) % 4][MINI_K % 4]; MINI_K += 1
    opts = list(opts); right = opts.pop(ci); opts.insert(pos, right); ci = pos
    o.append("        miniCheck = MiniCheckQuestion(%s, %s, %d, %s)," % (k(q), kl(opts), ci, k(ex)))
    o.append("        grade = Grade.%s," % B["grade"])
    o.append("        bookTitle = %s," % k(B["book_title"]))
    o.append("        chapterNumber = %d," % B.get("chapter", B["folder"]))
    o.append("        chapterTitle = %s," % k(B.get("chapter_title", B["folder_title"])))
    o.append("        sectionNumber = %d," % (0 if zero else L["n"]))  # پایه از صفر: فصل ۰، بخش ۰، ترتیب با orderIndex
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

def strip_h(s):
    return re.sub("[\u064B-\u0652\u0670\u0640]", "", s).replace("أ", "ا").replace("إ", "ا").replace("آ", "ا").replace("ٱ", "ا")

def has_word(clause, key):
    for tok in strip_h(clause).split():
        for pre in ("", "و", "ف", "ب", "ل", "ك"):
            t = tok[len(pre):] if pre and tok.startswith(pre) else tok
            if pre and not tok.startswith(pre):
                continue
            for art in ("", "ال", "ل"):
                u = t[len(art):] if art and t.startswith(art) else t
                if art and not t.startswith(art):
                    continue
                if u.startswith(key) and len(u) - len(key) <= 3:
                    return True
    return False

def vocab_context(L, term):
    """نخستین سطرِ متن درس (گام‌ها) که واژه در آن آمده — برای روی کارت؛ بی‌حرکت مقایسه می‌شود."""
    head = term.split("/")[0].strip()
    key = strip_h(head)
    if key.startswith("ال") and len(key) > 4:
        key = key[2:]
    if len(key) < 3:
        return ""
    for st in L["steps"]:
        for ln in st[1].split("\n"):
            if not re.search("[\u064B-\u0652]", ln) or ln.lstrip().startswith("="):
                continue
            for cl in re.split("[.؛،!؟?:«»()\u2016=]", ln):
                cl = cl.strip().lstrip("•").strip()
                if has_word(cl, key) and 10 <= len(cl) <= 110 and len(re.findall("[\u064B-\u0652]", cl)) >= 4 \
                        and not re.search("[پچژگی]", cl):
                    return cl
    return ""

def vocab_cards(mods):
    """کارت واژه برای هر درس عربی: واژه‌نامهٔ درس (glossary) ← روی کارت: واژه (+ جملهٔ متن درس اگر هست)، پشت: معنا."""
    cards = []
    seen_terms = set()
    for name in BOOKS:
        if name not in mods:
            continue
        B = mods[name].BOOK
        zero = B.get("zero", False)
        for L in mods[name].LESSONS:
            where = ("%s %s" % (B["short"], fa(L["n"]))) if zero else ("%s · درس %s" % (B["short"], fa(L["n"])))
            cat = ("اصطلاح‌های پایه — %s" if zero else "واژه‌های درس — %s") % where
            for j, (term, mean) in enumerate(L.get("gloss", []), 1):
                dk = strip_h(term)
                if dk in seen_terms:  # همان واژه در درس دیگر (مثلاً «الْبومَة» در عربی ۱ و ۳): یک کارت، نه دو کارت تکراری
                    continue
                seen_terms.add(dk)
                ctx = "" if zero else vocab_context(L, term)
                front = "«%s» یعنی چه؟" % term
                if ctx:
                    front += "\nدر متن درس: «%s»" % ctx
                back = "%s\n(%s%s)" % (mean, "پایه — تألیفی، " if zero else "واژه‌نامهٔ ", fyk(L["title"]) if zero else where)
                hook = "اول بی‌نگاه به پشت کارت معنا را بگو؛ بعد با درس «%s» مرور کن." % fyk(L["title"])
                cards.append(("fc_ar1406_vocab_%s_%d" % (L["id"], j), cat, front, back, hook))
    o = ["package com.example.data.curriculum", "",
         "// GENERATED by tools/v7arabic/gen.py — کارت‌های واژهٔ عربی درس‌به‌درس (واژه‌نامهٔ هر درس: پایه از صفر + عربی ۱، ۲ و ۳).",
         "// واژه و حرکتش از متن کتاب؛ معنا ترجمهٔ تألیفی بررسی‌شده با کتاب. ویرایش در tools/v7arabic/*.py (کلید gloss).", "",
         "object ArabicVocabFlashcards1406 {",
         "    val flashcards: List<FlashcardItem> by lazy(LazyThreadSafetyMode.PUBLICATION) {",
         "        listOf(" + ", ".join("c%d()" % (i + 1) for i in range(len(cards))) + ")",
         "    }", ""]
    for i, (cid, cat, front, back, hook) in enumerate(cards, 1):
        o.append("    private fun c%d() = FlashcardItem(%s, \"arabic\", %s, %s, %s, %s)" % (i, k(cid), k(cat), k(fyk_fa(front)), k(back), k(hook)))
    o.append("}")
    open(VOCAB, "w", encoding="utf-8").write("\n".join(o) + "\n")
    return len(cards)

def fyk_fa(s):
    """فقط بخش فارسیِ بیرون از «» را به ی/ک فارسی برمی‌گرداند (واژهٔ عربی داخل «» دست نمی‌خورد)."""
    parts = re.split("(«[^»]*»)", s)
    return "".join(p if p.startswith("«") else fyk(p) for p in parts)

def main():
    os.makedirs(CUR, exist_ok=True)
    index, figs, prereqs, ids, objs = [], [], [], set(), []
    mods = {}
    for name in BOOKS:
        if os.path.exists(os.path.join(HERE, name + ".py")):
            mods[name] = load(name)
            for L in mods[name].LESSONS:
                TITLES[L["id"]] = fyk(L["title"])
                if mods[name].BOOK.get("zero"):
                    ZERO_IDS[L["n"]] = L["id"]
    for lid in BAS.BASICS:
        assert lid in TITLES, ("basics for unknown lesson", lid)
    for name in BOOKS:
        if name not in mods:
            continue
        m = mods[name]; B = m.BOOK; objs.append(B["obj"])
        for L in m.LESSONS:
            if L["id"] in BAS.BASICS:
                L["basics"] = BAS.BASICS[L["id"]]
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
            assert len(L.get("basics", [])) >= 3, ("missing «اول این‌ها رو بلد باش» box", L["id"])
            shift = 1
            nsteps = len(L["steps"]) + shift
            have = {pid for pid, _ in L.get("prereq", [])}
            for term, d, exm, ref in L["basics"]:
                fid = ZERO_IDS[ref] if isinstance(ref, int) else ref
                assert fid in TITLES, ("basics link missing", L["id"], ref)
                if fid != L["id"] and fid not in have:
                    have.add(fid); L.setdefault("prereq", []).append((fid, "«%s» را از پایه این‌جا ببین." % term))
            pts = L.get("points", 1)
            assert len(L["ex"]) >= 8 * pts, (L["id"], len(L["ex"]), pts)
            assert L.get("traps") and L.get("gloss") and L.get("keys"), ("missing traps/gloss/keys", L["id"])
            assert L.get("prereq") or (L["n"] == 1 and B.get("zero")), ("missing prereq", L["id"])
            assert all(p != L["id"] for p, _ in L.get("prereq", [])), ("self prereq", L["id"])
            for q, sol, trap in L["ex"]:
                assert q.strip() and sol.strip(), L["id"]
            assert "گزینه" not in L["mini"][3], ("mini explanation must not cite option numbers", L["id"])
            n_ar, bare = harakat_report(L)
            if bare:
                print("  [harakat?]", L["id"], len(bare), "/", n_ar, bare[:12])
            nex += len(L["ex"])
            out.append(lesson_fun(i, L, B)); out.append("")
            index.append((L["id"], B["grade"], B["folder"], B["folder_title"], 0 if B.get("zero") else L["n"]))
            for pid, note in L.get("prereq", []):
                prereqs.append((L["id"], pid, note))
            for fi, F in enumerate(L.get("figs", []), 1):
                check_svg(F["svg"], L["id"])
                assert 0 <= F.get("after", 0) + shift <= nsteps, (L["id"], F.get("after"))
                figs.append((L["id"] + "-fig%d" % fi, L["id"], F.get("after", 0) + shift, F["title"], F.get("caption", ""), F["svg"].strip(), F.get("source", "")))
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
    print("vocab flashcards", vocab_cards(mods))
    print("index", len(index), "aliases(retired now)", len(aliases), "pending(target book not written yet)", len(pending), "figs", len(figs), "prereqs", len(prereqs))

if __name__ == "__main__":
    main()
