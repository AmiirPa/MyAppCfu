import arts
out=['''package com.example.ui.wash

/*
 * «موج رنگ» — داده‌های تصویرسازی برداری (دست‌نویس، مسیرهای SVG در قاب ۱۲۰×۱۲۰).
 * هر لایه: مسیر + نقش رنگ پر/خط ('I' جوهر، 'M' رنگ درس، 'P' کم‌رنگ، 'D' تیره، 'W' کاغذ، 'A' تأکید) + ضخامت خط.
 * پیش‌نمایش و تولید این فایل: art/gen_kt.py (خارج از مخزن). هیچ بیت‌مپی در کار نیست.
 */
internal class WashLayer(val d: String, val fill: Char, val stroke: Char, val width: Float)

internal object WashArtData {
    private fun L(d: String, fill: Char, stroke: Char, width: Float) = WashLayer(d, fill, stroke, width)
''']
names=list(arts.ARTS)
for n in names:
    fn='art_'+n.replace('-','_')
    out.append(f'    private fun {fn}(): List<WashLayer> = listOf(')
    rows=[]
    for d,fc,sc,sw in arts.ARTS[n]():
        rows.append(f'        L("{d}", \'{fc or "-"}\', \'{sc or "-"}\', {float(sw)}f)')
    out.append(',\n'.join(rows)); out.append('    )')
out.append('    fun layers(key: String): List<WashLayer> = when (key) {')
for n in names: out.append(f'        "{n}" -> art_{n}()')
out.append('        else -> art_unknown()\n    }')
out.append('    val keys: List<String> = listOf(' + ', '.join(f'"{n}"' for n in names) + ')')
out.append('}')
open('WashArtData.kt','w').write('\n'.join(out)+'\n')
print(len(open('WashArtData.kt').read()))
