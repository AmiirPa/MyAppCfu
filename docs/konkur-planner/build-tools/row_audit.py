#!/usr/bin/env python3
"""v13 truncation audit: every Compose Row( … ) in the app UI that holds a text AND a trailing action.
Flags a text call in such a row that cannot wrap (singleLine = true / maxLines = 1 / Ellipsis)."""
import re, sys, pathlib
ROOT = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else "app/src/main/java/ir/konkur/planner/ui")
TEXT = re.compile(r'\b(AutoText|Text)\(')
ACTION = re.compile(r'\b(IconButton|FilledTonalIconButton|TextButton|Button|FilledTonalButton|OutlinedButton|ClearSwitch|Switch|AssistChip|FilterChip|Checkbox|ChevronLeft|ExpandMore|ExpandLess|KeyboardArrow)\b')
def balanced(s, i, o, c):
    d = 0
    for j in range(i, len(s)):
        if s[j] == o: d += 1
        elif s[j] == c:
            d -= 1
            if d == 0: return j
    return len(s) - 1
def calls(body):
    for m in TEXT.finditer(body):
        e = balanced(body, m.end() - 1, '(', ')')
        yield m.start(), body[m.start():e + 1]
rows = flagged = 0; out = []
for f in sorted(ROOT.rglob("*.kt")):
    s = f.read_text()
    for m in re.finditer(r'\bRow\(', s):
        e = balanced(s, m.end() - 1, '(', ')')
        k = e + 1
        while k < len(s) and s[k] in ' \n': k += 1
        if k >= len(s) or s[k] != '{': continue
        be = balanced(s, k, '{', '}'); body = s[k:be]
        if not (TEXT.search(body) and ACTION.search(body)): continue
        rows += 1
        line = s[:m.start()].count('\n') + 1
        for _, c in calls(body):
            bad = ('singleLine = true' in c and ('weight(1f)' in c or 'title' in c.lower() or 'name' in c.lower())) or re.search(r'maxLines = 1\b', c) or 'Ellipsis' in c
            if bad:
                flagged += 1; out.append(f"{f.relative_to(ROOT)}:{line}: {' '.join(c.split())[:150]}")
print(f"rows with text + trailing action: {rows}; non-wrapping titles: {flagged}")
print("\n".join(out))
