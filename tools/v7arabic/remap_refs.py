#!/usr/bin/env python3
"""Rewrites references to retired Arabic lesson ids (only aliases whose target exists) in files that look lessons up by id."""
import re, os
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
IDX = os.path.join(ROOT, "app/src/main/java/com/example/data/curriculum/v7/ArabicBookIndex1406.kt")
FILES = ["app/src/main/java/com/example/data/curriculum/KonkoorQuestionLessonMap1406.kt",
         "app/src/main/java/com/example/data/curriculum/StagedLearningPath.kt",
         "app/src/main/java/com/example/ui/screens/MasterKonkoorRoadmapScreen.kt"]
src = open(IDX, encoding="utf-8").read()
al = dict(re.findall(r'"([^"]+)" to "([^"]+)"', src.split("val aliases")[1].split("val prerequisites")[0]))
for f in FILES:
    p = os.path.join(ROOT, f); s = open(p, encoding="utf-8").read(); n = 0
    for old, new in al.items():
        for a, b in (('"%s"' % old, '"%s"' % new), ('|%s|' % old, '|%s|' % new)):
            c = s.count(a)
            if c: s = s.replace(a, b); n += c
    open(p, "w", encoding="utf-8").write(s); print(f, n)
