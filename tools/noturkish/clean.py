"""Remove Turkish (Azeri) bridge text from Persian lesson strings.
Works on raw source text (Kotlin/Python/JSON) or decoded text: segments never cross a quote
character or a backslash escape, and «\\n» (escaped) and a real newline both count as line breaks.
Only cuts; never writes new words (except ':' replacing '=' after a channel label)."""
import re, os
HERE=os.path.dirname(os.path.abspath(__file__))
NL=r'(?:\\n|\n)'
P=r'\u0600-\u06FF'
TK=r'(?:(?<!همان )(?<!یک )(?:(?<!['+P+r'])ترکی(?!['+P+r'])|ترکی(?=\u200c)))'
TKre=re.compile(TK)
LEX=[w.strip() for w in open(os.path.join(HERE,'lexicon.txt'),encoding='utf-8') if w.strip()]
# a word glued to its neighbour by a ZWNJ (real or escaped as \\u200c in source) is part of a Persian word
LX=r'(?:(?<!['+P+r'\u200c])(?<!\\u200c)(?<!\\u200C)(?:'+'|'.join(sorted(map(re.escape,LEX),key=len,reverse=True))+r')(?![\u0600-\u06FF\u200c])(?!\\u200[cC]))'
LXre=re.compile(LX)
# Azerbaijani in Latin script: any Latin word with an Azeri letter, or one of a few plain-Latin Azeri words seen in the app
AZL='əƏğĞıİşŞçÇöÖüÜ'
LATLEX=['imtahan','faiz','sual','cavab','ehtimal','idman','bilet','pasport','dostluq','amma']
LAZ=r'(?:(?<![A-Za-z'+AZL+r'])(?:[A-Za-z\-]*['+AZL+r'][A-Za-z'+AZL+r'\-]*|(?i:'+'|'.join(LATLEX)+r'))(?![A-Za-z'+AZL+r']))'
LAZre=re.compile(LAZ)
ANY=r'(?:'+TK+'|'+LX+'|'+LAZ+')'
Q=r'«[^«»"\n\\]*»'
PQ=r'\([^()«»"\n\\]*\)'
QT=r'«[^«»"\n\\]*'+ANY+r'[^«»"\n\\]*»'
C=r'(?:[^.!؟?\n"\\«»\'|(]|\((?![^()«»"\n\\]*\)))'   # a '(' is a char only when unclosed; closed ones go through PQ (no backtracking blow-up)
S='\x00'   # sentinel for removed text
_AL=[l.rstrip('\n') for l in open(os.path.join(HERE,'allowlist.txt'),encoding='utf-8') if l[:2] in ('R ','= ')]
FACT=re.compile('|'.join(l[2:] for l in _AL if l.startswith('R ')))
BRIDGE=re.compile(r'(به|در) ترکی|پل ترکی|فارسی و ترکی (هر روز|مثل هم|می‌گوید)|شعر ترکی پیدا|متن ترکی است|حکایت‌های ترکی آذری|یک شعر ترکی|واژه ترکی را|زبان ترکی هم مثل|ترکی می‌گوییم|ترکی: |قصه‌های ترکی|مثل ترکی|عربی و ترکی')
removed=[]; kept=[]
def _cut(kind, repl=S):
    def f(m):
        t=m.group(0)
        if kind=='sent' and FACT.search(t) and not BRIDGE.search(t) and not LXre.search(t) and not LAZre.search(t):
            kept.append(t); return t
        removed.append((kind,t)); return repl
    return f
def _sent(m):
    t=m.group(0)
    if FACT.search(t) and not BRIDGE.search(t) and not LXre.search(t) and not LAZre.search(t):
        kept.append(t); return t
    lead=re.match(r'\s*',t).group(0)
    body=t[len(lead):]
    term=re.search(r'[.!؟?]+$',body); term=term.group(0) if term else ''
    core=body[:len(body)-len(term)] if term else body
    parts=re.split(r'(?<=؛)', core)   # keep ؛ attached
    out=[]; dropped=False; prev_drop=False
    for p in parts:
        pc=p.strip().rstrip('؛').strip()
        bad=re.search(ANY,pc) or re.search(QT,pc)
        if bad and not (FACT.search(pc) and not BRIDGE.search(pc) and not LXre.search(pc) and not LAZre.search(pc)):
            removed.append(('clause',p)); dropped=True; prev_drop=True; continue
        if prev_drop and pc.startswith('یعنی') and len(pc.split())<=6:
            removed.append(('orphan',p)); prev_drop=True; continue
        prev_drop=False; out.append(pc)
    if not out:
        return lead+S if lead else S
    txt='؛ '.join(out)
    return lead+txt+(term if term else '')
# Persian text that merely looks like a lexicon word (garbled/archaic Persian, exam quotes): never touched.
SAFE=[l[2:] for l in _AL if l.startswith('= ')]
def has_turkish(s): return bool(TKre.search(s) or LXre.search(s) or LAZre.search(s))
def clean(s):
    if not has_turkish(s): return s
    keep=[]
    for i,w in enumerate(SAFE):
        if w in s: s=s.replace(w,'\x01%d\x02'%i); keep.append(i)
    # allow-listed factual mentions are masked so they never trigger a cut themselves
    facts=[]
    def _mask(m):
        facts.append(m.group(0)); return '\x01f%d\x02'%(len(facts)-1)
    s=FACT.sub(_mask, s)
    had3=('\n\n\n' in s, '\\n\\n\\n' in s)
    s=_clean(s)
    if not had3[0]: s=re.sub(r'\n{3,}', '\n\n', s)
    if not had3[1]: s=re.sub(r'(?:\\n){3,}', r'\\n\\n', s)
    for i in keep: s=s.replace('\x01%d\x02'%i, SAFE[i])
    for i,t in enumerate(facts): s=s.replace('\x01f%d\x02'%i, t)
    return s
def _clean(s):
    if not has_turkish(s): return s
    # A) whole Turkish channel lines: "• ترکی: ...", "پل ترکی: ...", "کانال <turkish>..."
    s=re.sub(r'(?:(?<=\\n)|(?<=\n))[ \t]*(?:•\s*)?(?:[\d۰-۹]+\)\s*)?(?:پل )?'+TK+r'\s*:(?:(?!\\n|\n)[^"\\])*', _cut('line'), s)
    s=re.sub(r'(?:(?<=\\n)|(?<=\n))[ \t]*کانال (?=(?:«)?'+LX+r')(?:(?!\\n|\n)[^"\\])*', _cut('line'), s)
    # B) channel field "LABEL: ترکی «..» (..) | "  /  "LABEL = ترکی «..» (..) |"
    s=re.sub(r'(?:\s*[:=]\s*|\s+)'+TK+r'\s*:?\s*'+Q+r'(?:\s*(?:یعنی|=)\s*'+Q+r')?(?:\s*\([^()"\n\\|]*\))?\s*(?:\||(?=\\n|\n|"))\s*', _cut('field',': '), s)
    s=re.sub(r'\s*\|\s*'+TK+r'\s*:?\s*'+Q+r'(?:\s*\([^()"\n\\|]*\))?', _cut('field'), s)
    # F) parenthetical Turkish gloss "(...lex...)"
    s=re.sub(r'\s*\((?:[^()"\n\\]*?)'+ANY+r'[^()"\n\\]*\)', lambda m: m.group(0) if FACT.search(m.group(0)) else _cut('paren','')(m), s)
    s=re.sub(r'(?:یک\)\s*)?پل '+TK+r'\s*:\s*[^؛"\n\\]*؛\s*', _cut('inline'), s)
    # C) inline channel "۱) ترکی: ... ؛"
    s=re.sub(r'(?:[۰-۹\d]\)\s*)?'+TK+r'\s*:\s*(?:'+Q+r'|[^؛"\n\\|.])*؛\s*', _cut('inline'), s)
    # E) rhythm/picture field whose quote is Turkish: "| ریتم «..lex..»"
    s=re.sub(r'\s*\|\s*(?:ریتم|تصویر|شکل)\s*:?\s*'+QT, _cut('field'), s)
    # G) "= <turkish>" tails in conjugation lines: "کَتَبْتُ = نوشتم = یازدیم"
    s=re.sub(r'\s*=\s*[^=|"\n\\«»]*?'+LX+r'[^=|"\n\\«».]*?(?=\\n|\n|"|\||$)', _cut('eqtail',''), s)
    # H) '|' table fields containing turkish
    s=re.sub(r'(?<=\|)[^|"\n\\]*'+ANY+r'[^|"\n\\]*(?=\||\\n|\n|"|$)', lambda m: m.group(0) if m.group(0).count('«')!=m.group(0).count('»') else _cut('cell')(m), s)
    # T) title tail " با ترکی"
    s=re.sub(r'\s+با '+TK, _cut('tail',''), s)
    # D) sentences containing ترکی / lexicon word: drop the offending ؛-clauses (and orphan «یعنی…» clauses after them)
    s=re.sub(r'(?:(?<=[.!؟?"«»\'|:•\x00 ])|(?<=\\n)|(?<=\n)|^)\s*(?:'+Q+r'|'+PQ+r'|'+C+r')*?(?:'+ANY+r'|'+QT+r')(?:'+Q+r'|'+PQ+r'|'+C+r')*(?:[.!؟?]+|(?=\\n|\n|"|\||\\|\x00)|$)', _sent, s)
    for orph in [r'فقط کلمه‌اش عوض شده است\.', r'فقط کلمه‌ها عوض شده‌اند\.', r'فقط کلمه‌ها عوض شده است\.', r'پس کلمه‌ها همان کلمه‌ها هستند\.', r'حالا دیگر کلمه‌ها برایت غریبه نیستند\.', r'حالا دیگر کلمه [^.!؟"\\]{1,20} برایت غریبه نیست\.', r'ببین؟', r'به [^.!؟«"\\]{1,25} می‌گوییم «[^»"\\]*»(?: یا «[^»"\\]*»)?\.']:
        s=re.sub(S+r'[ \t]*'+orph, lambda m:(removed.append(('orphan',m.group(0))) or S), s)
        s=re.sub(r'(?<![^ .!؟\n])'+orph+r'[ \t]*(?='+S+')', lambda m:(removed.append(('orphan',m.group(0))) or S), s)
    # orphan sentence starting with «یعنی» right after a removed sentence
    s=re.sub(S+r'\s*یعنی (?:'+Q+r'|'+C+r')*[.!؟?]*', _cut('orphan'), s)
    return tidy(s)
def tidy(s):
    if S not in s: return s
    s=re.sub(r'(?<![\d۰-۹])[\d۰-۹]+[.)]\s*'+S, S, s)
    # a line left with only removed text / bullets / separators / spaces -> drop the line incl. its leading break
    s=re.sub(r'(\\n|\n)[ \t•|:؛،]*'+S+r'[ \t•|:؛،'+S+r']*(?=\\n|\n|"|$)', '', s)
    s=re.sub(r'^[ \t•|:؛،]*'+S+r'[ \t•|:؛،'+S+r']*(\\n|\n)', '', s)
    s=re.sub(r'^[ \t•]*'+S+r'[ \t'+S+r']*$', '', s)
    s=re.sub(r'\s*\|\s*'+S+r'[\s'+S+r']*(?=\||\\n|\n|"|$)', '', s)   # empty cell / trailing separator
    def rep(m):
        a,b=m.start(),m.end(); before=s[:a]; after=s[b:]
        if a==0 or before.endswith('\n') or before.endswith('\\n') or before.endswith('"'): return ''
        if after=='' or after.startswith(('\n','\\n','"')) or after[0] in '.،؛:!؟)]»,': return ''
        return ' '
    s=re.sub(r'[ \t]*(?:'+S+r'[ \t]*)+', rep, s)
    return s
