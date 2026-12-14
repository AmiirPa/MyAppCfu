package com.example.data.curriculum

/*
 * لایهٔ «خیلی ساده» برای صفحه‌های تکمیلی پایهٔ دهم تا دوازدهم (غیر کتاب درسی) در ۱۳ درس کنکور:
 * «روش مطالعه» (site-sub)، کارگاه/تمرین/تست (TEST) و بقیهٔ صفحه‌های تکمیلی (نکته، جمع‌بندی، دایرةالمعارف، …).
 * افزوده است: هیچ متن، عدد یا منطق موجودی تغییر نمی‌کند. هر جمله از متن خود همان درس در برنامه برداشته شده
 * (tools/simple_layer/supp_build.py ← supp_<نوع>_layer.py ← gen.py). SimpleLayerData1406_Supp*.kt را دستی ویرایش نکن.
 */
object SimpleLayerSupp1406 {
    val sources: List<(String) -> SimpleLessonLayer?> = listOf(
        SimpleLayerData1406_SuppMethod::get,
        SimpleLayerData1406_SuppWorkshop::get,
        SimpleLayerData1406_SuppExtra::get
    )

    val ids: List<String> get() =
        SimpleLayerData1406_SuppMethod.ids + SimpleLayerData1406_SuppWorkshop.ids + SimpleLayerData1406_SuppExtra.ids
}
