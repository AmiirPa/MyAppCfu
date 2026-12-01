#!/usr/bin/env python3
"""
Deterministic rebalancing of in-lesson MiniCheckQuestion answer keys.

For every `MiniCheckQuestion(...)` in app/src/main/java/com/example/data/curriculum/*.kt
that has `options = listOf("..", "..", "..", "..")` (four plain string literals) and a
literal `correctIndex = N`, the script may SWAP the correct option with the option at a
target position and update correctIndex. Question/option/explanation wording is never
changed; only the order of two option literals and the index.

Skipped (left exactly as-is):
  * options/question/explanation that reference positions ("گزینه ۱", "همه موارد",
    "هیچ‌کدام", "هر دو", "الف و ب", ...)
  * options that look numerically / chronologically ordered (every option has a digit)
  * options with string templates ($), raw strings, concatenations, or != 4 options

Target positions are assigned greedily (fewest-so-far position wins; ties broken by a
stable hash of the question text) so the overall key distribution ends up ~25% each.
Processing order is a stable hash order -> fully deterministic and idempotent
(re-running on already balanced data keeps the counts balanced).

Also writes app/src/test/resources/minicheck_answer_snapshot.tsv:
  <java hashCode of question>\t<java hashCode of correct option text>
generated from the ORIGINAL (pre-swap) correct answers, so a unit test can prove every
question's correct answer text is unchanged.

Usage: python3 tools/rebalance_minicheck_keys.py [--snapshot-only] [--dry-run]
"""
import hashlib, os, re, sys
from collections import Counter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CUR = os.path.join(ROOT, "app/src/main/java/com/example/data/curriculum")
SNAP = os.path.join(ROOT, "app/src/test/resources/minicheck_answer_snapshot.tsv")

def skip_string(s, i):
    """s[i] == '"' -> index after closing quote (handles raw strings and templates)."""
    n = len(s)
    if s.startswith('"""', i):
        j = s.find('"""', i + 3)
        while j != -1 and j + 3 < n and s[j + 3] == '"':
            j += 1
        return j + 3
    i += 1
    while i < n:
        c = s[i]
        if c == '\\':
            i += 2; continue
        if c == '$' and i + 1 < n and s[i + 1] == '{':
            d = 0
            while i < n:
                if s[i] == '{': d += 1
                elif s[i] == '}':
                    d -= 1
                    if d == 0: break
                elif s[i] == '"':
                    i = skip_string(s, i) - 1
                i += 1
            i += 1; continue
        if c == '"':
            return i + 1
        i += 1
    return n

def match_paren(s, start):
    """s[start] in '([{' -> index of matching closer."""
    depth = 0; i = start; n = len(s)
    while i < n:
        c = s[i]
        if c == '"':
            i = skip_string(s, i); continue
        if s.startswith('//', i):
            j = s.find('\n', i); i = n if j == -1 else j; continue
        if s.startswith('/*', i):
            j = s.find('*/', i + 2); i = n if j == -1 else j + 2; continue
        if c in '([{': depth += 1
        elif c in ')]}':
            depth -= 1
            if depth == 0: return i
        i += 1
    return -1

def top_level_spans(s, a, b):
    """spans (start,end) of comma separated top-level items within s[a:b]."""
    spans = []; depth = 0; i = a; last = a
    while i < b:
        c = s[i]
        if c == '"':
            i = skip_string(s, i); continue
        if s.startswith('//', i):
            j = s.find('\n', i); i = b if j == -1 else j; continue
        if c in '([{': depth += 1
        elif c in ')]}': depth -= 1
        elif c == ',' and depth == 0:
            spans.append((last, i)); last = i + 1
        i += 1
    spans.append((last, b))
    out = []
    for x, y in spans:
        seg = s[x:y]
        if seg.strip():
            lx = x + (len(seg) - len(seg.lstrip()))
            ry = y - (len(seg) - len(seg.rstrip()))
            out.append((lx, ry))
    return out

ESC = {'n': '\n', 't': '\t', 'r': '\r', '"': '"', "'": "'", '\\': '\\', '$': '$', 'b': '\b'}
def decode_simple_literal(tok):
    """tok is a full token; return decoded str if it is ONE plain "..." literal w/o templates."""
    if not (tok.startswith('"') and tok.endswith('"')) or tok.startswith('"""'):
        return None
    if skip_string(tok, 0) != len(tok):
        return None  # concatenation or something else
    body = tok[1:-1]
    out = []; i = 0
    while i < len(body):
        c = body[i]
        if c == '\\':
            nx = body[i + 1]
            if nx == 'u':
                out.append(chr(int(body[i + 2:i + 6], 16))); i += 6; continue
            if nx not in ESC: return None
            out.append(ESC[nx]); i += 2; continue
        if c == '$':
            return None  # template; too risky
        out.append(c); i += 1
    return ''.join(out)

def java_hash(text):
    h = 0
    data = text.encode('utf-16-be')
    for k in range(0, len(data), 2):
        h = (31 * h + ((data[k] << 8) | data[k + 1])) & 0xFFFFFFFF
    return h - (1 << 32) if h & 0x80000000 else h

POSITIONAL = re.compile(
    r"گزینه\S{0,4}\s*(?:ی\s*)?(?:[۱۲۳۴1234]|اول|دوم|سوم|چهارم|نخست|آخر|یک|دو|سه|چهار|الف|ب|ج|د)(?:\s|$|[،.:؛)»])|"
    r"گزینه‌?ها?ی?\s*(?:قبل|بالا|پیشین)|"
    r"(?:^|\s)(?:اولی|دومی|سومی|چهارمی)(?:\s|$|[،.])|"
    r"همه\s*(?:ی|ٔ|‌ی)?\s*(?:موارد|گزینه)|همهٔ\s*(?:موارد|گزینه)|هیچ\s*‌?\s*کدام|هیچ‌یک|هیچ یک|"
    r"هر\s*دو|هردو|موارد\s*(?:الف|ب|ج|د|۱|۲|۳)|(?:^|\s)(?:الف|ب|ج|د)\s*و\s*(?:ب|ج|د)(?:\s|$|،)|"
    r"(?:^|\s)[۱۲۳۴1234]\s*و\s*[۱۲۳۴1234](?:\s|$)|all of the above|none of the above|both|"
    r"(?:option|choice)\s*[1-4A-Da-d]")
LABELLED = re.compile(r"^\s*(?:\(?[الفبجد۱۲۳۴1-4a-dA-D]\s*[\)\-.:])")
DIGIT = re.compile(r"[0-9۰-۹٠-٩]")

def find_named(s, a, b, name):
    for x, y in top_level_spans(s, a, b):
        m = re.match(r'%s\s*=\s*' % name, s[x:y])
        if m:
            return x + m.end(), y
    return None

def collect():
    items = []  # dicts
    for fn in sorted(os.listdir(CUR)):
        if not fn.endswith('.kt'): continue
        path = os.path.join(CUR, fn)
        s = open(path, encoding='utf-8').read()
        for m in re.finditer(r'\bMiniCheckQuestion\s*\(', s):
            op = m.end() - 1
            cl = match_paren(s, op)
            if cl < 0: continue
            it = {'file': fn, 'path': path, 'off': m.start(), 'eligible': False, 'reason': ''}
            q = find_named(s, op + 1, cl, 'question')
            o = find_named(s, op + 1, cl, 'options')
            c = find_named(s, op + 1, cl, 'correctIndex')
            e = find_named(s, op + 1, cl, 'explanation')
            if not (q and o and c):
                it['reason'] = 'not-named'; items.append(it); continue
            ctok = s[c[0]:c[1]].strip()
            if not re.fullmatch(r'\d', ctok):
                it['reason'] = 'dynamic-index'; items.append(it); continue
            it['idx'] = int(ctok); it['idx_span'] = c
            otok = s[o[0]:o[1]]
            mm = re.match(r'listOf\s*\(', otok)
            if not mm:
                it['reason'] = 'options-not-listOf'; items.append(it); continue
            lop = o[0] + mm.end() - 1
            lcl = match_paren(s, lop)
            spans = top_level_spans(s, lop + 1, lcl)
            opts = [decode_simple_literal(s[x:y]) for x, y in spans]
            qtext = decode_simple_literal(s[q[0]:q[1]].strip())
            etext = decode_simple_literal(s[e[0]:e[1]].strip()) if e else ''
            it.update({'spans': spans, 'opts': opts, 'q': qtext})
            if qtext is not None and None not in opts and 0 <= it['idx'] < len(opts):
                it['answer'] = opts[it['idx']]
            if len(spans) != 4:
                it['reason'] = 'not-4-options'; items.append(it); continue
            if None in opts or qtext is None:
                it['reason'] = 'non-plain-literal'; items.append(it); continue
            if etext is None:
                etext = s[e[0]:e[1]]
            blob = [qtext, etext] + opts
            if any(POSITIONAL.search(x) for x in blob):
                it['reason'] = 'positional-reference'; items.append(it); continue
            if any(LABELLED.match(x) for x in opts):
                it['reason'] = 'labelled-options'; items.append(it); continue
            if all(DIGIT.search(x) for x in opts):
                it['reason'] = 'numeric-or-chronological'; items.append(it); continue
            if len(set(opts)) != 4:
                it['reason'] = 'duplicate-options'; items.append(it); continue
            it['eligible'] = True
            items.append(it)
    return items

def stable_rank(text):
    return int(hashlib.sha256(text.encode('utf-8')).hexdigest()[:8], 16)

def main():
    dry = '--dry-run' in sys.argv
    snapshot_only = '--snapshot-only' in sys.argv
    items = collect()
    four = [it for it in items if 'idx' in it and len(it.get('spans', [])) == 4]
    before = Counter(it['idx'] for it in four)
    # snapshot of ORIGINAL answers (only when absent: keeps "before" stable on re-runs)
    if not os.path.exists(SNAP) or snapshot_only:
        rows = {}
        clash = set()
        for it in items:
            if it.get('q') is not None and it.get('answer') is not None:
                k = java_hash(it['q']); v = java_hash(it['answer'])
                if k in rows and rows[k] != v: clash.add(k)
                rows[k] = v
        for k in clash: rows.pop(k)
        os.makedirs(os.path.dirname(SNAP), exist_ok=True)
        with open(SNAP, 'w', encoding='utf-8') as f:
            f.write('# questionHash\tcorrectOptionHash (java String.hashCode) — answer keys BEFORE rebalancing\n')
            for k in sorted(rows):
                f.write('%d\t%d\n' % (k, rows[k]))
        print('snapshot rows', len(rows), 'clashes dropped', len(clash))
    if snapshot_only:
        return
    counts = Counter(it['idx'] for it in four if not it['eligible'])
    elig = [it for it in four if it['eligible']]
    plan = []
    quota = -(-len(four) // 4)  # ceil(total/4)
    # Visit eligible questions in a stable pseudo-random order (sha256 of the question text,
    # then file/offset) so the swaps are spread across all subjects instead of clustered.
    elig = sorted(elig, key=lambda it: (stable_rank(it['q']), it['file'], it['off']))
    for n_done, it in enumerate(elig):
        r = stable_rank(it['q'])
        remaining = len(elig) - n_done
        other_deficit = sum(max(0, quota - counts[p]) for p in range(4) if p != it['idx'])
        if counts[it['idx']] < quota and other_deficit < remaining:
            tgt = it['idx']  # keep original position while its quota is open and others can still fill
        else:
            order = sorted(range(4), key=lambda p: (counts[p], (p - r) % 4))
            tgt = order[0]
        counts[tgt] += 1
        plan.append((it, tgt))
    after = counts
    reasons = Counter(it['reason'] for it in items if not it['eligible'])
    moved = sum(1 for it, t in plan if t != it['idx'])
    print('total MiniCheckQuestion:', len(items), ' 4-option literal-index:', len(four),
          ' eligible:', len(elig), ' moved:', moved)
    print('skip reasons:', dict(reasons))
    tot = sum(before.values())
    print('before:', {k + 1: '%d (%.1f%%)' % (before[k], 100 * before[k] / tot) for k in range(4)})
    print('after :', {k + 1: '%d (%.1f%%)' % (after[k], 100 * after[k] / tot) for k in range(4)})
    if dry:
        return
    edits = {}
    for it, t in plan:
        if t == it['idx']: continue
        edits.setdefault(it['path'], []).append((it, t))
    for path, lst in edits.items():
        s = open(path, encoding='utf-8').read()
        reps = []  # (start,end,newtext)
        for it, t in lst:
            a = it['spans'][it['idx']]; b = it['spans'][t]
            ta = s[a[0]:a[1]]; tb = s[b[0]:b[1]]
            reps.append((a[0], a[1], tb)); reps.append((b[0], b[1], ta))
            reps.append((it['idx_span'][0], it['idx_span'][1],
                         s[it['idx_span'][0]:it['idx_span'][1]].replace(str(it['idx']), str(t), 1)))
        reps.sort(key=lambda r: r[0], reverse=True)
        for x, y, txt in reps:
            s = s[:x] + txt + s[y:]
        open(path, 'w', encoding='utf-8').write(s)
    print('files changed:', len(edits))

if __name__ == '__main__':
    main()
