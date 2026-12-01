def _flow():
    steps = ["ثبت‌نام", "دو آزمون", "تراز ۵۰۰۰", "ارزیابی شایستگی", "نمرهٔ نهایی", "ثبت‌نام قطعی"]
    parts = ['<svg viewBox="0 0 340 250">']
    for i, s in enumerate(steps):
        col = i % 2
        row = i // 2
        x = 190 - col * 170 if True else 0
        x = 180 if col == 0 else 10
        y = 12 + row * 80
        parts.append(f'<g opacity="0"><animate attributeName="opacity" values="0;1" dur="0.5s" begin="{0.4*i:.1f}s" fill="freeze"/>'
                     f'<rect x="{x}" y="{y}" width="150" height="50" rx="12" fill="{"accent" if i in (2,3) else "soft"}"/>'
                     f'<text x="{x+75}" y="{y+22}" text-anchor="middle" font-size="12" fill="{"on-accent" if i in (2,3) else "muted"}">گام {"۱۲۳۴۵۶"[i]}</text>'
                     f'<text x="{x+75}" y="{y+40}" text-anchor="middle" font-size="14" font-weight="bold" fill="{"on-accent" if i in (2,3) else "ink"}">{s}</text></g>')
    # arrows
    parts.append('<line x1="178" y1="37" x2="162" y2="37" stroke="accent" stroke-width="2"/>')
    parts.append('<line x1="85" y1="64" x2="255" y2="90" stroke="muted" stroke-width="1.5" stroke-dasharray="4 3"/>')
    parts.append('<line x1="178" y1="117" x2="162" y2="117" stroke="accent" stroke-width="2"/>')
    parts.append('<line x1="85" y1="144" x2="255" y2="170" stroke="muted" stroke-width="1.5" stroke-dasharray="4 3"/>')
    parts.append('<line x1="178" y1="197" x2="162" y2="197" stroke="accent" stroke-width="2"/>')
    parts.append('<text x="170" y="245" text-anchor="middle" font-size="11" fill="muted">بر پایهٔ دفترچهٔ ۱۴۰۵؛ دفترچهٔ ۱۴۰۶ هنوز منتشر نشده است</text>')
    parts.append('</svg>')
    return '\n'.join(parts)

def _weights():
    data = [("سوابق تحصیلی", 50, "accent"), ("ارزیابی شایستگی", 25, "info"), ("کنکور سراسری", 15, "good"), ("آزمون تربیت معلم", 10, "warn")]
    p = ['<svg viewBox="0 0 340 200">']
    p.append('<text x="330" y="18" text-anchor="end" font-size="13" font-weight="bold" fill="ink">سهم هر بخش در نمرهٔ نهایی (گروه انسانی)</text>')
    for i, (lab, v, c) in enumerate(data):
        y = 34 + i * 40
        w = v * 4
        p.append(f'<text x="330" y="{y+18}" text-anchor="end" font-size="12" fill="ink">{lab}</text>')
        p.append(f'<rect x="10" y="{y+4}" width="210" height="22" rx="6" fill="soft"/>')
        p.append(f'<rect x="10" y="{y+4}" width="{w}" height="22" rx="6" fill="{c}"><animate attributeName="width" values="0;{w}" dur="1.2s" begin="{0.2*i:.1f}s" fill="freeze"/></rect>')
        p.append(f'<text x="{10+w+6 if w < 170 else 20}" y="{y+20}" font-size="12" font-weight="bold" fill="{"ink" if w < 170 else "on-accent"}">٪{["۵۰","۲۵","۱۵","۱۰"][i]}</text>')
    p.append('<text x="170" y="195" text-anchor="middle" font-size="11" fill="muted">دفترچهٔ ۱۴۰۵، ص ۲۳ — حداقل تراز ۵۰۰۰ در هر دو آزمون و ۵۰٪ ارزیابی</text>')
    p.append('</svg>')
    return '\n'.join(p)

def _bumi():
    return '''<svg viewBox="0 0 340 230">
<rect x="95" y="6" width="150" height="34" rx="10" fill="accent"/>
<text x="170" y="28" text-anchor="middle" font-size="13" font-weight="bold" fill="on-accent">سه سال آخر متوسطه کجا؟</text>
<line x1="170" y1="40" x2="85" y2="62" stroke="muted" stroke-width="1.5"/>
<line x1="170" y1="40" x2="255" y2="62" stroke="muted" stroke-width="1.5"/>
<rect x="180" y="62" width="150" height="30" rx="8" fill="soft"/>
<text x="255" y="82" text-anchor="middle" font-size="12" fill="ink">هر سه سال داخل کشور</text>
<rect x="10" y="62" width="150" height="30" rx="8" fill="soft"/>
<text x="85" y="82" text-anchor="middle" font-size="12" fill="ink">دست‌کم یک سال خارج</text>
<text x="325" y="114" text-anchor="end" font-size="11" fill="ink">سه سال یک استان ← همان</text>
<text x="325" y="134" text-anchor="end" font-size="11" fill="ink">دو سال از سه ← استان آن دو</text>
<text x="325" y="154" text-anchor="end" font-size="11" fill="ink">هر سه متفاوت ← آخرین سال</text>
<text x="155" y="114" text-anchor="end" font-size="11" fill="ink">یک داخل + دو خارج ← آن داخل</text>
<text x="155" y="134" text-anchor="end" font-size="11" fill="ink">دو داخل + یک خارج ← آخرین داخل</text>
<text x="155" y="154" text-anchor="end" font-size="11" fill="ink">هر سه خارج ← تهران</text>
<rect x="40" y="172" width="260" height="44" rx="10" fill="soft"/>
<text x="170" y="190" text-anchor="middle" font-size="11" fill="muted">شهر بومی: شهری از استان بومی که آخرین سال در آن بوده</text>
<text x="170" y="208" text-anchor="middle" font-size="11" fill="bad">تعریف بومی فرهنگیان با کنکور سراسری فرق دارد</text>
</svg>'''

def _dini1():
    names = [("۹", "آهنگ سفر", "۹۶"), ("۱۰", "اعتماد بر او", "۱۰۸"), ("۱۱", "دوستی با خدا", "۱۱۶"), ("۱۲", "یاری از نماز و روزه", "۱۲۸"), ("۱۳", "فضیلت آراستگی", "۱۴۲"), ("۱۴", "زیبایی پوشیدگی", "۱۵۲")]
    p = ['<svg viewBox="0 0 340 230">']
    p.append('<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">دین و زندگی ۱ انسانی — بخش دوم «قدم در راه»</text>')
    p.append('<line x1="30" y1="120" x2="310" y2="120" stroke="muted" stroke-width="2" stroke-dasharray="320" stroke-dashoffset="0"><animate attributeName="stroke-dashoffset" values="320;0" dur="1.5s" fill="freeze"/></line>')
    for i, (n, t, pg) in enumerate(names):
        x = 300 - i * 54
        up = i % 2 == 0
        p.append(f'<circle cx="{x}" cy="120" r="14" fill="accent"/>')
        p.append(f'<text x="{x}" y="125" text-anchor="middle" font-size="12" font-weight="bold" fill="on-accent">{n}</text>')
        ty = 80 if up else 160
        p.append(f'<text x="{x}" y="{ty}" text-anchor="middle" font-size="11" fill="ink">{t}</text>')
        p.append(f'<text x="{x}" y="{ty+16}" text-anchor="middle" font-size="10" fill="muted">ص {pg}</text>')
    p.append('<text x="170" y="215" text-anchor="middle" font-size="11" fill="bad">محدودهٔ گروه انسانی: درس ۹ تا ۱۴ (ص ۹۶ تا ۱۵۸) — نه «۹ تا ۱۲»</text>')
    p.append('</svg>')
    return '\n'.join(p)

def _dini2():
    return '''<svg viewBox="0 0 340 150">
<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">دین و زندگی ۲ انسانی — بخش دوم «در مسیر»</text>
<rect x="230" y="34" width="100" height="70" rx="10" fill="soft"/>
<text x="280" y="58" text-anchor="middle" font-size="12" font-weight="bold" fill="accent">درس ۱۶</text>
<text x="280" y="78" text-anchor="middle" font-size="12" fill="ink">عزت نفس</text>
<text x="280" y="96" text-anchor="middle" font-size="10" fill="muted">ص ۱۹۶</text>
<rect x="120" y="34" width="100" height="70" rx="10" fill="soft"/>
<text x="170" y="58" text-anchor="middle" font-size="12" font-weight="bold" fill="accent">درس ۱۷</text>
<text x="170" y="78" text-anchor="middle" font-size="12" fill="ink">زمینه‌های پیوند</text>
<text x="170" y="96" text-anchor="middle" font-size="10" fill="muted">ص ۲۰۸</text>
<rect x="10" y="34" width="100" height="70" rx="10" fill="soft"/>
<text x="60" y="58" text-anchor="middle" font-size="12" font-weight="bold" fill="accent">درس ۱۸</text>
<text x="60" y="78" text-anchor="middle" font-size="12" fill="ink">پیوند مقدس</text>
<text x="60" y="96" text-anchor="middle" font-size="10" fill="muted">ص ۲۲۲ تا ۲۳۰</text>
<text x="170" y="132" text-anchor="middle" font-size="11" fill="muted">کد ۱۱۱۲۰۵ • عزت = نفوذناپذیری • حب الشیء یعمی و یصم</text>
</svg>'''

figures = [
    dict(id="farh-src-01-fig1", lessonId="farh-src-01-roadmap-exam-1405", afterStep=1, title="شش گام پذیرش دانشجو ـ معلم", caption="از ثبت‌نام تا ثبت‌نام قطعی؛ دو گام رنگی دروازه‌های حذف‌اند.", svg=_flow(), source="دفترچهٔ سنجش ۱۴۰۵، ص ۱۳ تا ۲۵ (طراحی آموزشی)"),
    dict(id="farh-src-01-fig2", lessonId="farh-src-01-roadmap-exam-1405", afterStep=6, title="سهم‌های نمرهٔ نهایی", caption="نصف نمره از سوابق تحصیلی (امتحان نهایی) است.", svg=_weights(), source="دفترچهٔ سنجش ۱۴۰۵، جدول ص ۲۳"),
    dict(id="farh7-admission-rules-fig1", lessonId="farh7-admission-rules", afterStep=4, title="تعیین استان بومی", caption="قاعدهٔ مادهٔ ۱۳ نظامنامه برای آزمون دانشجو ـ معلم.", svg=_bumi(), source="دفترچهٔ سنجش ۱۴۰۵، ص ۲۱"),
    dict(id="farh-src-05-fig1", lessonId="farh-src-05-dini-correct-range", afterStep=1, title="شش درس محدودهٔ دین ۱", caption="درس ۹ تا ۱۴ با صفحهٔ شروع هر درس.", svg=_dini1(), source="فهرست دین و زندگی ۱ انسانی، چاپ ۱۴۰۳"),
    dict(id="farh7-dini2-16-18-fig1", lessonId="farh7-dini2-16-18", afterStep=1, title="سه درس محدودهٔ دین ۲", caption="درس ۱۶ تا ۱۸ با صفحهٔ شروع هر درس.", svg=_dini2(), source="فهرست دین و زندگی ۲ انسانی، چاپ ۱۴۰۴"),
]
