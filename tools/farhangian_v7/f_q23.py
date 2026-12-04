"""Figures for Qaraati chapters 2 and 3."""

def _clusters(title, groups, foot):
    p = ['<svg viewBox="0 0 340 280">', f'<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">{title}</text>']
    for i, (rng, name, items) in enumerate(groups):
        col, row = i % 2, i // 2
        x = 175 if col == 0 else 8
        y = 30 + row * 80
        p.append(f'<g opacity="0"><animate attributeName="opacity" values="0;1" dur="0.4s" begin="{0.3*i:.1f}s" fill="freeze"/>')
        p.append(f'<rect x="{x}" y="{y}" width="157" height="74" rx="10" fill="soft"/>')
        p.append(f'<rect x="{x+97}" y="{y+6}" width="54" height="20" rx="6" fill="accent"/>')
        p.append(f'<text x="{x+124}" y="{y+20}" text-anchor="middle" font-size="10" font-weight="bold" fill="on-accent">{rng}</text>')
        p.append(f'<text x="{x+92}" y="{y+20}" text-anchor="end" font-size="10" font-weight="bold" fill="ink">{name}</text>')
        for li, line in enumerate(items):
            p.append(f'<text x="{x+151}" y="{y+40+li*13}" text-anchor="end" font-size="9" fill="muted">{line}</text>')
        p.append('</g>')
    p.append(f'<text x="170" y="274" text-anchor="middle" font-size="10" fill="muted">{foot}</text>')
    p.append('</svg>')
    return '\n'.join(p)

CH2 = _clusters("فصل دوم: ۳۳ صفت در شش خوشه", [
    ("۱–۶", "دل و نیت", ["سوز • سعهٔ صدر • بی‌تکلفی", "اخلاص • تحصیل دائم", "توفیق از خدا"]),
    ("۷–۱۱", "جرئت و جایگاه", ["شهامت • اعتماد به نفس", "مردمی • صراحت • انصاف"]),
    ("۱۲–۱۷", "رفتار", ["صمیمیت • هدایت و عمل", "آراستگی • اخلاق", "تواضع • سابقهٔ نیک"]),
    ("۱۸–۲۲", "مسئولیت", ["دل نبستن به پست", "پاسخ‌گویی • بصیرت", "دلسوزی • واقع‌گرایی"]),
    ("۲۳–۲۹", "تاب‌آوری", ["صبر • دردآشنایی • تکلیف", "ظرفیت • انضباط", "عزم • ایمان به هدف"]),
    ("۳۰–۳۳", "عدالت و روحیه", ["عدالت • حمایت از محرومان", "توکل • نشاط"]),
], "خوشه‌ها کمک‌حافظه‌اند؛ شماره و ترتیب از کتاب")

CH3 = _clusters("فصل سوم: ۳۴ وظیفه در شش خوشه", [
    ("۱–۴", "آغاز و الگو", ["نام خدا • عملی بودن", "«نمی‌دانم» • سنت و نو"]),
    ("۵–۸", "روش آموزش", ["راه‌های دعوت • رشد جامع", "شبهات • انگیزه"]),
    ("۹–۱۱", "گستره", ["هجرت • آموختن از هر کس", "هر زمان و مکان"]),
    ("۱۲–۲۱", "شاگرد و همکار", ["جبران • همدردی • خصوصی", "رشته • احترام • مشورت", "مخالف • جنبی • تواصی • نقد"]),
    ("۲۲–۲۸", "روحیه و موضع", ["امید • قاطعیت", "حکمت • ذکر", "توطئه • دشمن • هشدار"]),
    ("۲۹–۳۴", "کیفیت", ["خودآزمایی • فرصت‌ها", "استاندارد • قالب‌سازی", "مشکل دیگران • فرهنگ"]),
], "خوشه‌ها کمک‌حافظه‌اند؛ شماره و ترتیب از کتاب")

def _dup():
    rows = [("لَوْ كُنْتَ فَظًّا", "صفت ۱۲ محبت", "صفت ۱۵ اخلاق"), ("يَمْشُونَ فِي الْأَسْوَاقِ", "صفت ۹ مردمی", "صفت ۲۴ دردآشنا"),
            ("رَبِّ زِدْنِي عِلْمًا", "صفت ۵ تحصیل دائم", "صفت ۲۶ ظرفیت"), ("لِسَانَ صِدْقٍ", "فصل ۱ مورد ۷", "صفت ۱۷ سابقهٔ نیک"),
            ("داستان هدهد", "صفت ۲۱ دلسوزی", "وظیفهٔ ۱۰ آموختن"), ("«نمی‌دانم»", "صفت ۷ شهامت", "وظیفهٔ ۳")]
    p = ['<svg viewBox="0 0 340 250">', '<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">شاهدهای تکراری: به قید صورت سؤال نگاه کن</text>']
    for i, (a, b, c) in enumerate(rows):
        y = 30 + i * 35
        p.append(f'<rect x="215" y="{y}" width="120" height="28" rx="8" fill="accent"/>')
        p.append(f'<text x="275" y="{y+18}" text-anchor="middle" font-size="10.5" fill="on-accent">{a}</text>')
        p.append(f'<rect x="110" y="{y}" width="100" height="28" rx="8" fill="soft"/>')
        p.append(f'<text x="160" y="{y+18}" text-anchor="middle" font-size="10" fill="ink">{b}</text>')
        p.append(f'<rect x="5" y="{y}" width="100" height="28" rx="8" fill="soft"/>')
        p.append(f'<text x="55" y="{y+18}" text-anchor="middle" font-size="10" fill="ink">{c}</text>')
    p.append('<text x="170" y="244" text-anchor="middle" font-size="10" fill="muted">هر ردیف: یک شاهد، دو جای کتاب</text>')
    p.append('</svg>')
    return '\n'.join(p)

def _nahl():
    return '''<svg viewBox="0 0 340 200">
<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">نحل ۱۲۵: سه راه دعوت برای سه مخاطب</text>
<rect x="230" y="34" width="100" height="44" rx="10" fill="accent"/>
<text x="280" y="52" text-anchor="middle" font-size="12" font-weight="bold" fill="on-accent">حکمت</text>
<text x="280" y="70" text-anchor="middle" font-size="10" fill="on-accent">غذای فکر</text>
<rect x="120" y="34" width="100" height="44" rx="10" fill="info"/>
<text x="170" y="52" text-anchor="middle" font-size="12" font-weight="bold" fill="on-accent">موعظهٔ حسنه</text>
<text x="170" y="70" text-anchor="middle" font-size="10" fill="on-accent">غذای روح</text>
<rect x="10" y="34" width="100" height="44" rx="10" fill="good"/>
<text x="60" y="52" text-anchor="middle" font-size="12" font-weight="bold" fill="on-accent">جدال احسن</text>
<text x="60" y="70" text-anchor="middle" font-size="10" fill="on-accent">برخورد منطقی</text>
<line x1="280" y1="80" x2="280" y2="110" stroke="muted" stroke-width="2" stroke-dasharray="30" stroke-dashoffset="30"><animate attributeName="stroke-dashoffset" values="30;0" dur="0.5s" begin="0.2s" fill="freeze"/></line>
<line x1="170" y1="80" x2="170" y2="110" stroke="muted" stroke-width="2" stroke-dasharray="30" stroke-dashoffset="30"><animate attributeName="stroke-dashoffset" values="30;0" dur="0.5s" begin="0.6s" fill="freeze"/></line>
<line x1="60" y1="80" x2="60" y2="110" stroke="muted" stroke-width="2" stroke-dasharray="30" stroke-dashoffset="30"><animate attributeName="stroke-dashoffset" values="30;0" dur="0.5s" begin="1.0s" fill="freeze"/></line>
<rect x="230" y="112" width="100" height="30" rx="8" fill="soft"/>
<text x="280" y="132" text-anchor="middle" font-size="12" fill="ink">خواص</text>
<rect x="120" y="112" width="100" height="30" rx="8" fill="soft"/>
<text x="170" y="132" text-anchor="middle" font-size="12" fill="ink">عوام</text>
<rect x="10" y="112" width="100" height="30" rx="8" fill="soft"/>
<text x="60" y="132" text-anchor="middle" font-size="12" fill="ink">مخالفان</text>
<text x="170" y="168" text-anchor="middle" font-size="10.5" fill="muted">موعظه با «حسنه» و جدال با «احسن» آمده، چون ممکن است بد هم باشند؛</text>
<text x="170" y="186" text-anchor="middle" font-size="10.5" fill="muted">حکمت یک نوع بیشتر نیست</text>
</svg>'''

def _stages():
    st = [("خود", "وَثِيَابَكَ فَطَهِّرْ"), ("خویشان", "وَأَنْذِرْ عَشِيرَتَكَ"), ("ام‌القری", "لِتُنْذِرَ أُمَّ الْقُرَىٰ"), ("همهٔ بشر", "نَذِيرًا لِلْبَشَرِ")]
    p = ['<svg viewBox="0 0 340 190">', '<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">حکمت: از کوچک به بزرگ (وظیفهٔ ۲۴)</text>']
    for i, (a, b) in enumerate(st):
        r = 22 + i * 12
        cx = 290 - i * 80
        p.append(f'<g opacity="0"><animate attributeName="opacity" values="0;1" dur="0.5s" begin="{0.5*i:.1f}s" fill="freeze"/>')
        p.append(f'<circle cx="{cx}" cy="90" r="{r}" fill="{"accent" if i == 3 else "soft"}"/>')
        p.append(f'<text x="{cx}" y="95" text-anchor="middle" font-size="12" font-weight="bold" fill="{"on-accent" if i == 3 else "ink"}">{a}</text>')
        p.append(f'<text x="{cx}" y="{90 + r + 18}" text-anchor="middle" font-size="9.5" fill="muted">{b}</text>')
        p.append('</g>')
    p.append('<text x="170" y="182" text-anchor="middle" font-size="10" fill="muted">مدثر ۴ ← شعراء ۲۱۴ ← انعام ۹۲ ← مدثر ۳۶</text>')
    p.append('</svg>')
    return '\n'.join(p)

def _enemy():
    return '''<svg viewBox="0 0 340 210">
<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">آل‌عمران ۱۱۸: «لَا تَتَّخِذُوا بِطَانَةً مِنْ دُونِكُمْ»</text>
<rect x="120" y="30" width="100" height="34" rx="10" fill="bad"/>
<text x="170" y="52" text-anchor="middle" font-size="12" font-weight="bold" fill="on-accent">دشمن</text>
<line x1="150" y1="64" x2="60" y2="90" stroke="muted" stroke-width="1.5"/>
<line x1="170" y1="64" x2="170" y2="90" stroke="muted" stroke-width="1.5"/>
<line x1="190" y1="64" x2="280" y2="90" stroke="muted" stroke-width="1.5"/>
<rect x="230" y="90" width="100" height="50" rx="8" fill="soft"/>
<text x="280" y="110" text-anchor="middle" font-size="12" font-weight="bold" fill="ink">فساد</text>
<text x="280" y="128" text-anchor="middle" font-size="9.5" fill="muted">لَا يَأْلُونَكُمْ خَبَالًا</text>
<rect x="120" y="90" width="100" height="50" rx="8" fill="soft"/>
<text x="170" y="110" text-anchor="middle" font-size="12" font-weight="bold" fill="ink">فشار</text>
<text x="170" y="128" text-anchor="middle" font-size="9.5" fill="muted">وَدُّوا مَا عَنِتُّمْ</text>
<rect x="10" y="90" width="100" height="50" rx="8" fill="soft"/>
<text x="60" y="110" text-anchor="middle" font-size="12" font-weight="bold" fill="ink">نفاق</text>
<text x="60" y="128" text-anchor="middle" font-size="9.5" fill="muted">وَمَا تُخْفِي صُدُورُهُمْ</text>
<text x="330" y="164" text-anchor="end" font-size="10.5" fill="ink">بطانة = لباس زیرین ← محرم راز • خبال = نابودی فکر</text>
<text x="330" y="182" text-anchor="end" font-size="10.5" fill="ink">عنت = رنج • یألون = کوتاهی کردن</text>
<text x="170" y="202" text-anchor="middle" font-size="10" fill="muted">آرزوهای «وَدَّ»: غفلت از سلاح • سازش • رنج ما • ارتداد</text>
</svg>'''

SRC = "کتاب «مهارت معلمی»، محسن قرائتی (بازطراحی)"
C2 = "farh-src-03-qaraati-ch2-attributes"
C3 = "farh-src-04-qaraati-ch3-duties"
figures = [
    dict(id="farh-q2-fig1", lessonId=C2, afterStep=1, title="نقشهٔ فصل دوم", caption="۳۳ صفت در شش خوشهٔ کمک‌حافظه.", svg=CH2, source=SRC + "، فصل دوم"),
    dict(id="farh-q2-fig2", lessonId=C2, afterStep=34, title="شاهدهای تکراری کتاب", caption="آیه‌ها و داستان‌هایی که در دو جای کتاب آمده‌اند.", svg=_dup(), source=SRC + "، فصل‌های ۱ تا ۳"),
    dict(id="farh-q3-fig1", lessonId=C3, afterStep=1, title="نقشهٔ فصل سوم", caption="۳۴ وظیفه در شش خوشهٔ کمک‌حافظه.", svg=CH3, source=SRC + "، فصل سوم"),
    dict(id="farh-q3-fig2", lessonId=C3, afterStep=6, title="سه راه دعوت", caption="حکمت، موعظهٔ حسنه و جدال احسن، هر کدام برای یک گروه.", svg=_nahl(), source=SRC + "، فصل سوم، وظیفهٔ ۵"),
    dict(id="farh-q3-fig3", lessonId=C3, afterStep=25, title="مراحل دعوت پیامبر", caption="حکمت اقتضای حرکت از کوچک به بزرگ است.", svg=_stages(), source=SRC + "، فصل سوم، وظیفهٔ ۲۴"),
    dict(id="farh-q3-fig4", lessonId=C3, afterStep=28, title="شگردهای دشمن در آل‌عمران ۱۱۸", caption="سه شگرد و معنای واژه‌ها از متن کتاب.", svg=_enemy(), source=SRC + "، فصل سوم، وظیفهٔ ۲۷"),
]
