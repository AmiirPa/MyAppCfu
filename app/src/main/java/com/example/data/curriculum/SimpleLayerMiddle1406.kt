package com.example.data.curriculum

/*
 * لایهٔ «خیلی ساده» برای درس‌های پایهٔ هفتم تا نهم (متوسطهٔ اول؛ همان درس‌های موجود «کتابخانهٔ اختیاری»).
 * افزوده است: هیچ متن، عدد یا منطق موجودی تغییر نمی‌کند. هر جمله از متن خود همان درس در برنامه برداشته شده
 * (tools/simple_layer/mid_build.py ← mid_<موضوع>_layer.py ← gen.py). SimpleLayerData1406_Mid*.kt را دستی ویرایش نکن.
 */
object SimpleLayerMiddle1406 {
    val sources: List<(String) -> SimpleLessonLayer?> = listOf(
        SimpleLayerData1406_MidMath::get,
        SimpleLayerData1406_MidArabic::get,
        SimpleLayerData1406_MidFarsi::get,
        SimpleLayerData1406_MidEnglish::get,
        SimpleLayerData1406_MidSocial::get,
        SimpleLayerData1406_MidPayam::get,
        SimpleLayerData1406_MidQuran::get,
        SimpleLayerData1406_MidScience::get,
        SimpleLayerData1406_MidTafakkor::get,
        SimpleLayerData1406_MidNegaresh::get,
        SimpleLayerData1406_MidKarfan::get,
        SimpleLayerData1406_MidHonar::get,
        SimpleLayerData1406_MidDefa::get
    )

    val ids: List<String> get() =
        SimpleLayerData1406_MidMath.ids + SimpleLayerData1406_MidArabic.ids + SimpleLayerData1406_MidFarsi.ids +
            SimpleLayerData1406_MidEnglish.ids + SimpleLayerData1406_MidSocial.ids + SimpleLayerData1406_MidPayam.ids +
            SimpleLayerData1406_MidQuran.ids + SimpleLayerData1406_MidScience.ids +
            SimpleLayerData1406_MidTafakkor.ids + SimpleLayerData1406_MidNegaresh.ids +
            SimpleLayerData1406_MidKarfan.ids + SimpleLayerData1406_MidHonar.ids + SimpleLayerData1406_MidDefa.ids
}
