#!/usr/bin/env python3
"""Replace Persian «؟» that ends an English (Latin-script) sentence with "?".

Rule (mirrored by app/src/test/.../EnglishQuestionMarkTest.kt; usage: python3 fix_english_qmark.py list|count|apply FILES):
  Look at the text directly before the «؟» (skipping spaces, «…» and «...»). It must end in a
  Latin letter. Take the trailing run of Latin-only text: Latin letters, digits, spaces, ' ’ - , …
  and «...». Trim it; it must start with an UPPERCASE Latin letter (an English sentence start).
  The «؟» is English when
    (a) that run holds two or more Latin words and the word right before the run is not the
        Persian «یا» / «برای» (a Persian question that only quotes English options), or
    (b) the whole segment back to the previous delimiter (« » " newline . ! ? ؟ ؛ : ( ) [ ] — | ;)
        is Latin-only (no Persian letter) and holds a 2+ letter word, e.g. «کجا؟ Where؟ کجا؟»,
        «Will + S + V؟».
  Everything else stays «؟»: Persian questions, math variables (x؟, b؟, IQR؟), and Persian
  questions that end in quoted English options («a یا an؟», «گذشتهٔ go؟»).
"""
import re, sys

PERSIAN = re.compile(r'[\u0600-\u06EF\u06FA-\u06FF\uFB50-\uFDFF\uFE70-\uFEFF]')
RUN_CH = set("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789 '’-,…./")
DELIMS = set('«»"\n.!?؟؛:()[]—|;')


def _prev_word(s, k):
    """Persian/any word ending at index k (inclusive), skipping spaces/ZWNJ."""
    while k >= 0 and s[k] in ' \u200c':
        k -= 1
    e = k
    while k >= 0 and (PERSIAN.match(s[k]) or s[k] == '\u200c'):
        k -= 1
    return s[k + 1:e + 1]


def is_english_q(s, i):
    j = i - 1
    while j >= 0 and s[j] in ' ….':
        j -= 1
    if j < 0 or not re.match(r'[A-Za-z]', s[j]):
        return False
    k = j
    while k >= 0 and s[k] in RUN_CH:
        # stop at a literal "\n" escape inside Kotlin/Python source strings
        if s[k] == 'n' and k > 0 and s[k - 1] == '\\':
            break
        k -= 1
    run = s[k + 1:j + 1].lstrip(" ,.'’-…")
    if not run or not re.match(r'[A-Z]', run[0]):
        return False
    words = re.findall(r"[A-Za-z][A-Za-z'’\-]*", run)
    if len(words) >= 2:
        return _prev_word(s, k) not in ('یا', 'برای')
    # (b) segment back to the previous delimiter
    m = j
    while m >= 0 and s[m] not in DELIMS and not (s[m] == 'n' and m > 0 and s[m - 1] == '\\'):
        m -= 1
    seg = s[m + 1:j + 1]
    if PERSIAN.search(seg):
        return False
    return any(len(w) >= 2 for w in re.findall(r"[A-Za-z]+", seg))


def transform(s):
    out, n = [], 0
    for i, ch in enumerate(s):
        if ch == '؟' and is_english_q(s, i):
            out.append('?'); n += 1
        else:
            out.append(ch)
    return ''.join(out), n


if __name__ == '__main__':
    mode = sys.argv[1]  # list | apply | count
    for p in sys.argv[2:]:
        s = open(p, encoding='utf-8').read()
        t, n = transform(s)
        if mode == 'list':
            for i, ch in enumerate(s):
                if ch == '؟' and is_english_q(s, i):
                    print(p.split('/')[-1], repr(s[max(0, i - 45):i + 2]))
        elif mode == 'apply':
            if n:
                open(p, 'w', encoding='utf-8').write(t)
            print(n, p)
        else:
            print(n, p)
