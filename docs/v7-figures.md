# v7 — شکل‌های درس (LessonFigure) · راهنمای کارگرهای محتوا

شکل‌ها SVG کوچک‌اند که **داخل خود برنامه** با Compose Canvas رسم می‌شوند (بدون WebView و بدون کتابخانهٔ خارجی؛ حجم APK تقریباً صفر).

## ۱. افزودن شکل
1. در پوشهٔ درس خودتان یک object بسازید (مثلاً `data/figures/Geography12Figures.kt` یا کنار فایل درس):
```kotlin
package com.example.data.figures

object Geography12Figures : LessonFigureSet {
    override val figures = listOf(
        LessonFigure(
            id = "geo12-l2-fig1",              // یکتا و پایدار
            lessonId = "geo3-02",              // دقیقاً ZeroLesson.id
            afterStep = 2,                     // ۰ = بخش مقدمه؛ N = زیر گام N (از ۱)
            title = "چرخهٔ مدیریت بحران",
            caption = "چهار مرحله: پیشگیری ← آمادگی ← مقابله ← بازسازی",
            source = "کتاب جغرافیا ۳، چاپ ۱۴۰۵، ص ۲۴ (بازطراحی)",
            svg = """
<svg viewBox="0 0 320 180"> ... </svg>
""".trimIndent()
        )
    )
}
```
2. یک خط به `LessonFigureRegistry.sets` در `data/figures/LessonFigure.kt` اضافه کنید (زیر خط راهنما): `Geography12Figures,`
3. تست `LessonFigureRegistryTest` در CI بررسی می‌کند: SVG درست تجزیه شود، شناسه یکتا باشد، `lessonId` وجود داشته باشد و `afterStep` ≤ تعداد گام‌ها باشد.

## ۲. زیرمجموعهٔ SVG پشتیبانی‌شده
- ریشه: `<svg viewBox="minX minY w h">` (الزامی؛ نسبت ابعاد از viewBox گرفته می‌شود؛ عرض = عرض صفحه). پیشنهاد: عرض ۳۰۰ تا ۳۶۰.
- عنصرها: `g, rect (x,y,width,height,rx), circle, ellipse, line, polyline, polygon, path (d کامل: M L H V C S Q T A Z), text, tspan (فقط متن)`, `title/desc` (نادیده).
- ویژگی‌ها (ارث‌بری از g): `fill, stroke, stroke-width, opacity, fill-opacity, stroke-opacity, stroke-dasharray, stroke-dashoffset, stroke-linecap, stroke-linejoin, font-size, font-weight (bold/600+), text-anchor (start|middle|end), transform (translate/rotate(a cx cy)/scale), display="none"`؛ `style="a:b;c:d"` هم پذیرفته می‌شود.
- **رنگ‌ها:** ترجیحاً از نشانه‌های تم استفاده کنید تا در حالت روشن/تیره درست دیده شود:
  `accent` (رنگ اصلی)، `on-accent` (متن روی accent)، `ink` (متن)، `muted` (خاکستری)، `soft` (پس‌زمینهٔ کم‌رنگ accent)، `surface`، `good` (سبز)، `bad` (قرمز)، `warn` (نارنجی)، `info` (آبی). `#rgb`، `#rrggbb`، `#rrggbbaa`، `rgb()` هم کار می‌کند.
- متن فارسی/عربی در `<text>` درست شکل می‌گیرد (RTL)؛ `x,y` نقطهٔ خط پایه است. برای وسط‌چین `text-anchor="middle"`.
- پشتیبانی **نمی‌شود:** `image, use, defs, gradient, filter, mask, clipPath, foreignObject`, CSS خارجی، درصد در طول‌ها. (تگ ناشناخته = خطای تست.)

## ۳. انیمیشن (SMIL ساده)
- `<animate attributeName="..." values="a;b;c" dur="2s" begin="0.5s" repeatCount="indefinite" fill="freeze"/>`
  ویژگی‌های متحرک: `opacity, fill-opacity, stroke-opacity, r, rx, ry, cx, cy, x, y, width, height, x1, y1, x2, y2, stroke-width, stroke-dashoffset`. (`from`/`to` هم پذیرفته است.)
- `<animateTransform attributeName="transform" type="translate|rotate|scale" values="0 0;40 0" dur="3s" repeatCount="indefinite"/>`
- درون‌یابی خطی با فاصلهٔ زمانی مساوی بین values. در «کاهش حرکت» شکل ثابت (حالت نهایی برای freeze/indefinite) نمایش داده می‌شود.
- انیمیشن فقط جایی که واقعاً کمک می‌کند: خط زمان، تقطیع عروضی، نمودار منطق، درخت دستوری، رشد نمودار اقتصادی/آماری. حداکثر ۲–۳ عنصر متحرک در هر شکل.
- رسم کشیده‌شدن خط: `stroke-dasharray="300" stroke-dashoffset` با `values="300;0"`.

## ۴. نمونه‌ها
`data/figures/SampleFigures1406.kt`: دنبالهٔ حسابی متحرک (نمونهٔ نمودار ون حذف شد؛ درس مجموعه‌ها در مسیر دهم تا دوازدهم انسانی نیست).

## ۵. عربی و حرکات
متن عربی دارای حرکت (فتحه، کسره، ضمه، سکون، تشدید، تنوین) در متن درس به‌طور خودکار با قلم نسخ عربی (Scheherazade New) نمایش داده می‌شود تا حرکات درست بنشینند؛ حرکات را کامل بنویسید، نیازی به نشانه‌گذاری ویژه نیست.
