package com.example.data.curriculum

/*
 * لایهٔ «خیلی ساده» برای صفحه‌های تکمیلی پایهٔ دهم تا دوازدهم (غیر کتاب درسی) در ۱۳ درس کنکور:
 * «روش مطالعه» (site-sub)، کارگاه/تمرین/تست (TEST) و بقیهٔ صفحه‌های تکمیلی (نکته، جمع‌بندی، دایرةالمعارف، …).
 * افزوده است: هیچ متن، عدد یا منطق موجودی تغییر نمی‌کند. هر جمله از متن خود همان درس در برنامه برداشته شده
 * (tools/simple_layer/supp_build.py ← supp_<نوع>_layer.py ← gen.py). SimpleLayerData1406_Supp*.kt را دستی ویرایش نکن.
 *
 * لایهٔ نوشته‌شده (written): صفحه‌هایی که متن خودشان کارت را پر نمی‌کرد، توضیح ساده‌ای دارند که با فارسی خیلی ساده
 * از روی واقعیت‌های همان صفحه نوشته شده (tools/simple_layer/suppw_src ← suppw_build.py ← suppw_<نوع>_layer.py ← gen.py،
 * بررسی با suppw_verify.py). گروه جدا: SimpleLayerData1406_SuppW*؛ متن اصلی صفحه دست نمی‌خورد.
 */
object SimpleLayerSupp1406 {
    val sources: List<(String) -> SimpleLessonLayer?> = listOf(
        SimpleLayerData1406_SuppMethod::get,
        SimpleLayerData1406_SuppWorkshop::get,
        SimpleLayerData1406_SuppExtra::get,
        SimpleLayerData1406_SuppWMethod::get,
        SimpleLayerData1406_SuppWWorkshop::get,
        SimpleLayerData1406_SuppWExtra::get
    )

    /** درس‌هایی که لایه‌شان نوشته‌شده است (نه برش از متن خود صفحه). */
    val writtenIds: List<String> get() =
        SimpleLayerData1406_SuppWMethod.ids + SimpleLayerData1406_SuppWWorkshop.ids + SimpleLayerData1406_SuppWExtra.ids

    val ids: List<String> get() =
        SimpleLayerData1406_SuppMethod.ids + SimpleLayerData1406_SuppWorkshop.ids + SimpleLayerData1406_SuppExtra.ids + writtenIds
}
