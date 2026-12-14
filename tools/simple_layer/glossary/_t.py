def T(t, alts, m, w, ex, c=''):
    """t: کلمه؛ alts: شکل‌های دیگرِ همان کلمه در متن؛ m: یعنی چه (زبان روزمره)؛ w: کجا می‌بینی / چرا مهم است؛
    ex: [(یک واژهٔ مثال که عیناً در درس‌های برنامه هست، توضیح کوتاه)]؛ c: با چه چیزی قاطی نشود (اختیاری)."""
    if isinstance(ex, tuple): ex = [ex]
    return dict(t=t, alts=[t] + [a for a in alts if a != t], m=m, w=w, ex=ex, c=c)
