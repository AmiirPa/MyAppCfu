import re
S = r'"((?:[^"\\]|\\.)*)"'
def unesc(s): return s.encode('utf-8').decode('unicode_escape').encode('latin-1').decode('utf-8') if '\\' in s else s
def lesson_block(path, lid):
    src = open(path, encoding='utf-8').read()
    i = src.index(f'id = "{lid}"')
    j = src.find('private fun l', i)
    return src[i: j if j > 0 else len(src)]
def steps(path, lid):
    b = lesson_block(path, lid)
    out = {}
    for m in re.finditer(r'ZeroStep\((\d+), ' + S + ', ' + S + ', ' + S + ', ' + S, b):
        out[int(m.group(1))] = dict(title=m.group(2).replace('\\n','\n'), expl=m.group(3).replace('\\n','\n'), diag=m.group(4).replace('\\n','\n'), trick=m.group(5).replace('\\n','\n'))
    return out, b
