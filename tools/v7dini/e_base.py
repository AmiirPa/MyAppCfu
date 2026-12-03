from common import fa
from figs import tree, chain, compare
BOOKS={10:('Vision 1 (زبان انگلیسی ۱، دهم، چاپ ۱۴۰۳)','G10','Vision 1'),
       11:('Vision 2 (زبان انگلیسی ۲، یازدهم، چاپ ۱۴۰۴)','G11','Vision 2'),
       12:('Vision 3 (زبان انگلیسی ۳، دوازدهم، چاپ ۱۴۰۵)','G12','Vision 3')}
GRADE_FA={10:'دهم',11:'یازدهم',12:'دوازدهم'}
def basee(g,num,slug,en_title,fa_title,sub,why,prereq,pages):
    book,grade,vis=BOOKS[g]
    return dict(id=f'en{g}-{num:02d}-{slug}',subject='english',order=g*100+num,num=num,grade=grade,book=book,
        badge=f'{vis} ({GRADE_FA[g]}) — Lesson {num}',title=f'Lesson {num} {vis} ({GRADE_FA[g]}): {en_title} — {fa_title}',
        sub=sub,why=why,prereq=prereq,pages=pages,chapter=g,chapterTitle=f'کتاب {vis} — پایهٔ {GRADE_FA[g]}')
def intro(L,sections,extra=''):
    pre='\n'.join('• '+p for p in L['prereq'])
    a,b=L['pages']
    return dict(t='نقشهٔ درس و پیش‌نیاز',
        b=f'🧩 پیش‌نیاز (اول این‌ها را بلد باش):\n{pre}\n\n🗺️ بخش‌های این درس به ترتیب کتاب (صفحهٔ {fa(a)} تا {fa(b)}):\n'+'\n'.join(f'{fa(i)}. {x}' for i,x in enumerate(sections,1))
          +'\n\n📘 مبنا: متن رسمی کتاب درسی (chap.sch.ir). مثال‌های کتاب با علامت «کتاب:» آمده‌اند؛ تست‌ها و جمله‌های تمرینی دیگر «تألیفی» هستند و سؤال واقعی کنکور نیستند.'
          +(('\n\n'+extra) if extra else ''), d='', m='')
def vocab(rows):
    """rows: (word, meaning_fa, book_example_or_'')"""
    return '\n'.join(f'• {w} = {m}'+(f'\n   کتاب: {e}' if e else '') for w,m,e in rows)
