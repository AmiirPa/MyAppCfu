# شکل‌های SVG درس‌های عربی (زیرمجموعهٔ پشتیبانی‌شده در docs/v7-figures.md؛ رنگ‌ها با نشانه‌های تم).
SVG_SIGHA = """<svg viewBox="0 0 340 200">
<rect x="8" y="8" width="160" height="184" rx="12" fill="soft" stroke="accent"/>
<rect x="172" y="8" width="160" height="184" rx="12" fill="soft" stroke="info"/>
<text x="88" y="30" text-anchor="middle" font-size="14" font-weight="bold" fill="accent">ماضی: آخرِ فعل</text>
<text x="252" y="30" text-anchor="middle" font-size="14" font-weight="bold" fill="info">مضارع: اولِ فعل</text>
<text x="88" y="58" text-anchor="middle" font-size="14" fill="ink">ذَهَبْ + تُ = من</text>
<text x="88" y="84" text-anchor="middle" font-size="14" fill="ink">ذَهَبْ + نا = ما</text>
<text x="88" y="110" text-anchor="middle" font-size="14" fill="ink">ذَهَبْ + تَ / تِ = تو</text>
<text x="88" y="136" text-anchor="middle" font-size="14" fill="ink">ذَهَبْ + تُمْ = شما</text>
<text x="88" y="162" text-anchor="middle" font-size="14" fill="ink">ذَهَبـ + وا = آن‌ها</text>
<text x="252" y="58" text-anchor="middle" font-size="14" fill="ink">أَ + ذْهَبُ = من</text>
<text x="252" y="84" text-anchor="middle" font-size="14" fill="ink">نَ + ذْهَبُ = ما</text>
<text x="252" y="110" text-anchor="middle" font-size="14" fill="ink">تَ + ذْهَبُ = تو / او (زن)</text>
<text x="252" y="136" text-anchor="middle" font-size="14" fill="ink">يَ + ذْهَبُ = او (مرد)</text>
<text x="252" y="162" text-anchor="middle" font-size="14" fill="ink">يَ + ذْهَبونَ = آن‌ها</text>
<rect x="20" y="44" width="136" height="20" rx="6" fill="accent" fill-opacity="0.18"><animate attributeName="y" values="44;70;96;122;148;44" dur="6s" repeatCount="indefinite"/></rect>
<rect x="184" y="44" width="136" height="20" rx="6" fill="info" fill-opacity="0.18"><animate attributeName="y" values="44;70;96;122;148;44" dur="6s" repeatCount="indefinite"/></rect>
</svg>"""

SVG_ADAD = """<svg viewBox="0 0 340 170">
<rect x="8" y="8" width="324" height="154" rx="12" fill="soft"/>
<text x="320" y="32" text-anchor="end" font-size="13" font-weight="bold" fill="accent">۵۴ در عربی: یکان، بعد دهگان</text>
<rect x="190" y="46" width="120" height="34" rx="8" fill="accent"/><text x="250" y="68" text-anchor="middle" font-size="15" fill="on-accent">أَرْبَعَةٌ (۴)</text>
<text x="170" y="68" text-anchor="middle" font-size="16" fill="ink">وَ</text>
<rect x="30" y="46" width="120" height="34" rx="8" fill="info"/><text x="90" y="68" text-anchor="middle" font-size="15" fill="on-accent">خَمْسونَ (۵۰)</text>
<line x1="250" y1="84" x2="250" y2="104" stroke="accent" stroke-width="2"/><line x1="90" y1="84" x2="90" y2="104" stroke="info" stroke-width="2"/>
<text x="250" y="120" text-anchor="middle" font-size="12" fill="muted">اول خوانده می‌شود</text>
<text x="90" y="120" text-anchor="middle" font-size="12" fill="muted">دوم خوانده می‌شود</text>
<text x="170" y="150" text-anchor="middle" font-size="13" fill="ink">معدودِ ۱۱ تا ۹۹ ← مفرد و منصوب: تِسْعَةٌ وَتِسْعونَ يَوْمًا</text>
<circle cx="250" cy="63" r="22" fill="none" stroke="warn" stroke-width="3" opacity="0"><animate attributeName="opacity" values="0;1;0;0" dur="3s" repeatCount="indefinite"/></circle>
<circle cx="90" cy="63" r="22" fill="none" stroke="warn" stroke-width="3" opacity="0"><animate attributeName="opacity" values="0;0;1;0" dur="3s" repeatCount="indefinite"/></circle>
</svg>"""

def bab_svg(title, rows, color="accent"):
    """جدول باب‌ها: ماضی | مضارع | امر | مصدر — هر ردیف با انیمیشن روشن می‌شود."""
    h = 52 + 34 * len(rows)
    o = ['<svg viewBox="0 0 340 %d">' % h,
         '<text x="170" y="22" text-anchor="middle" font-size="14" font-weight="bold" fill="%s">%s</text>' % (color, title)]
    heads = ["ماضی", "مضارع", "امر", "مصدر"]
    xs = [298, 214, 130, 46]
    for x, t in zip(xs, heads):
        o.append('<text x="%d" y="44" text-anchor="middle" font-size="12" fill="muted">%s</text>' % (x, t))
    for i, r in enumerate(rows):
        y = 52 + 34 * i
        o.append('<rect x="6" y="%d" width="328" height="30" rx="7" fill="soft"/>' % y)
        for x, t in zip(xs, r):
            o.append('<text x="%d" y="%d" text-anchor="middle" font-size="15" fill="ink">%s</text>' % (x, y + 21, t))
    n = len(rows)
    vals = ";".join(str(52 + 34 * i) for i in range(n)) + ";52"
    o.append('<rect x="6" y="52" width="328" height="30" rx="7" fill="none" stroke="%s" stroke-width="2.5"><animate attributeName="y" values="%s" dur="%ds" repeatCount="indefinite"/></rect>' % (color, vals, 2 * n))
    o.append("</svg>")
    return "\n".join(o)

SVG_BAB1 = bab_svg("ثلاثی مزید (۱): چهار باب درس ۳", [
    ("اِسْتَفْعَلَ", "يَسْتَفْعِلُ", "اِسْتَفْعِلْ", "اِسْتِفْعال"),
    ("اِفْتَعَلَ", "يَفْتَعِلُ", "اِفْتَعِلْ", "اِفْتِعال"),
    ("اِنْفَعَلَ", "يَنْفَعِلُ", "اِنْفَعِلْ", "اِنْفِعال"),
    ("تَفَعَّلَ", "يَتَفَعَّلُ", "تَفَعَّلْ", "تَفَعُّل")])

SVG_BAB2 = bab_svg("ثلاثی مزید (۲): چهار باب درس ۴", [
    ("تَفاعَلَ", "يَتَفاعَلُ", "تَفاعَلْ", "تَفاعُل"),
    ("فَعَّلَ", "يُفَعِّلُ", "فَعِّلْ", "تَفْعيل"),
    ("فاعَلَ", "يُفاعِلُ", "فاعِلْ", "مُفاعَلَة"),
    ("أَفْعَلَ", "يُفْعِلُ", "أَفْعِلْ", "إفْعال")], "info")

SVG_JOMLE = """<svg viewBox="0 0 340 190">
<text x="170" y="20" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">یک معنا، دو ساختار</text>
<rect x="10" y="32" width="320" height="64" rx="10" fill="soft" stroke="accent"/>
<text x="320" y="52" text-anchor="end" font-size="12" fill="accent">جملهٔ فعلیه (با فعل شروع می‌شود)</text>
<text x="270" y="82" text-anchor="middle" font-size="16" fill="ink">يَغْفِرُ</text><text x="185" y="82" text-anchor="middle" font-size="16" fill="ink">اللّٰهُ</text><text x="90" y="82" text-anchor="middle" font-size="16" fill="ink">الذُّنوبَ</text>
<text x="270" y="64" text-anchor="middle" font-size="10" fill="muted">فعل</text><text x="185" y="64" text-anchor="middle" font-size="10" fill="muted">فاعل</text><text x="90" y="64" text-anchor="middle" font-size="10" fill="muted">مفعول</text>
<rect x="10" y="108" width="320" height="72" rx="10" fill="soft" stroke="info"/>
<text x="320" y="128" text-anchor="end" font-size="12" fill="info">جملهٔ اسمیه (با اسم شروع می‌شود)</text>
<text x="275" y="164" text-anchor="middle" font-size="16" fill="ink">اللّٰهُ</text><text x="190" y="164" text-anchor="middle" font-size="16" fill="ink">يَغْفِرُ</text><text x="95" y="164" text-anchor="middle" font-size="16" fill="ink">الذُّنوبَ</text>
<text x="275" y="146" text-anchor="middle" font-size="10" fill="muted">مبتدا</text><text x="190" y="146" text-anchor="middle" font-size="10" fill="muted">خبر (فعل + مفعول)</text>
<g><animateTransform attributeName="transform" type="translate" values="0 0;0 0;0 82;0 82;0 0" dur="5s" repeatCount="indefinite"/><rect x="160" y="68" width="50" height="20" rx="6" fill="warn" fill-opacity="0.25"/></g>
</svg>"""

SVG_IRAB = """<svg viewBox="0 0 340 190">
<text x="170" y="20" text-anchor="middle" font-size="14" font-weight="bold" fill="ink">علامت‌های اعراب اسم (درس ۶)</text>
<text x="300" y="44" text-anchor="middle" font-size="12" fill="muted">نوع اسم</text>
<text x="215" y="44" text-anchor="middle" font-size="12" fill="good">رفع</text><text x="140" y="44" text-anchor="middle" font-size="12" fill="info">نصب</text><text x="62" y="44" text-anchor="middle" font-size="12" fill="warn">جرّ</text>
<rect x="6" y="52" width="328" height="34" rx="7" fill="soft"/><rect x="6" y="92" width="328" height="34" rx="7" fill="soft"/><rect x="6" y="132" width="328" height="34" rx="7" fill="soft"/>
<text x="300" y="75" text-anchor="middle" font-size="13" fill="ink">مفرد</text><text x="215" y="75" text-anchor="middle" font-size="15" fill="ink">الْكاتِبُ</text><text x="140" y="75" text-anchor="middle" font-size="15" fill="ink">الْكاتِبَ</text><text x="62" y="75" text-anchor="middle" font-size="15" fill="ink">الْكاتِبِ</text>
<text x="300" y="115" text-anchor="middle" font-size="13" fill="ink">مثنی</text><text x="215" y="115" text-anchor="middle" font-size="15" fill="ink">الْكاتِبانِ</text><text x="140" y="115" text-anchor="middle" font-size="15" fill="ink">الْكاتِبَيْنِ</text><text x="62" y="115" text-anchor="middle" font-size="15" fill="ink">الْكاتِبَيْنِ</text>
<text x="300" y="155" text-anchor="middle" font-size="13" fill="ink">جمع مذکر</text><text x="215" y="155" text-anchor="middle" font-size="15" fill="ink">الْكاتِبونَ</text><text x="140" y="155" text-anchor="middle" font-size="15" fill="ink">الْكاتِبينَ</text><text x="62" y="155" text-anchor="middle" font-size="15" fill="ink">الْكاتِبينَ</text>
<text x="170" y="184" text-anchor="middle" font-size="11" fill="muted">رفع: فاعل، مبتدا، خبر | نصب: مفعول | جرّ: مضاف‌الیه، بعد از حرف جرّ</text>
<rect x="180" y="52" width="70" height="114" rx="8" fill="none" stroke="good" stroke-width="2.5"><animate attributeName="x" values="180;105;27;180" dur="6s" repeatCount="indefinite"/></rect>
</svg>"""

SVG_MAJHUL = """<svg viewBox="0 0 340 180">
<text x="170" y="20" text-anchor="middle" font-size="14" font-weight="bold" fill="ink">از معلوم به مجهول (درس ۷)</text>
<rect x="10" y="30" width="320" height="50" rx="10" fill="soft" stroke="accent"/>
<text x="275" y="62" text-anchor="middle" font-size="16" fill="ink">خَلَقَ</text><text x="185" y="62" text-anchor="middle" font-size="16" fill="ink">اللّٰهُ</text><text x="90" y="62" text-anchor="middle" font-size="16" fill="ink">الْإنْسانَ</text>
<text x="185" y="44" text-anchor="middle" font-size="10" fill="muted">فاعل (حذف می‌شود)</text><text x="90" y="44" text-anchor="middle" font-size="10" fill="muted">مفعول</text>
<line x1="185" y1="68" x2="185" y2="76" stroke="bad" stroke-width="3"><animate attributeName="opacity" values="1;0.2;1" dur="2s" repeatCount="indefinite"/></line>
<rect x="10" y="110" width="320" height="50" rx="10" fill="soft" stroke="info"/>
<text x="250" y="142" text-anchor="middle" font-size="16" fill="ink">خُلِقَ</text><text x="120" y="142" text-anchor="middle" font-size="16" fill="ink">الْإنْسانُ</text>
<text x="250" y="124" text-anchor="middle" font-size="10" fill="muted">فعل مجهول (ـُ ـِ ـَ)</text><text x="120" y="124" text-anchor="middle" font-size="10" fill="muted">نائب فاعل (مرفوع)</text>
<path d="M90 84 Q100 100 120 108" fill="none" stroke="info" stroke-width="2.5" stroke-dasharray="40" stroke-dashoffset="40"><animate attributeName="stroke-dashoffset" values="40;0;0" dur="2.5s" repeatCount="indefinite"/></path>
<text x="170" y="176" text-anchor="middle" font-size="11" fill="muted">فقط فعل متعدی مجهول می‌شود؛ مفعول ← نائب فاعل</text>
</svg>"""

SVG_JAR = """<svg viewBox="0 0 340 160">
<text x="170" y="20" text-anchor="middle" font-size="14" font-weight="bold" fill="ink">جارّ و مجرور (درس ۸)</text>
<rect x="190" y="34" width="120" height="40" rx="10" fill="accent"/><text x="250" y="60" text-anchor="middle" font-size="16" fill="on-accent">في</text>
<rect x="30" y="34" width="140" height="40" rx="10" fill="soft" stroke="accent"/><text x="100" y="60" text-anchor="middle" font-size="16" fill="ink">الْبَحْرِ</text>
<text x="250" y="92" text-anchor="middle" font-size="11" fill="muted">حرف جرّ (جارّ)</text><text x="100" y="92" text-anchor="middle" font-size="11" fill="muted">مجرور: ـِ ـٍ ـينَ ـَيْنِ</text>
<text x="170" y="122" text-anchor="middle" font-size="14" fill="ink">مِنْ، في، إلى، عَلَى، بِـ، لِـ، عَنْ، كَـ</text>
<text x="170" y="146" text-anchor="middle" font-size="12" fill="muted">نون وقایه: أَخَذَ + نِ + ي = أَخَذَني (مرا گرفت)</text>
<circle cx="100" cy="66" r="4" fill="warn"><animate attributeName="cy" values="66;70;66" dur="1.2s" repeatCount="indefinite"/></circle>
</svg>"""
