def T(t, alts, m, w, ex, c='', src='', src_label='', src_field='', quote='', ex_src='', c_src='', tier='', sourced=False):
    """t: کلمه؛ alts: شکل‌های دیگرِ همان کلمه در متن؛ m: «یعنی چه؟»؛ w: «کجا به کارش می‌بری؟»؛
    ex: [(یک واژهٔ مثال، جملهٔ مثال)] (می‌تواند خالی باشد)؛ c: «با این قاطی نکن» (اختیاری)؛
    src: شناسهٔ درسی که «یعنی چه؟» از آن آمده؛ src_label: نام درس/کتاب برای نمایش «منبع»؛ src_field: بخش درس؛
    quote: جملهٔ عینی منبع در درس؛ ex_src / c_src: درسِ جملهٔ مثال / جملهٔ «قاطی نکن»؛ tier: book یا app؛
    sourced: فقط True ها نمایش داده می‌شوند (قاعدهٔ «از خودت هیچ چیزی ننویس»)."""
    if isinstance(ex, tuple): ex = [ex]
    return dict(t=t, alts=[t] + [a for a in alts if a != t], m=m, w=w, ex=list(ex), c=c, src=src, src_label=src_label,
                src_field=src_field, quote=quote, ex_src=ex_src, c_src=c_src, tier=tier, sourced=bool(sourced))
