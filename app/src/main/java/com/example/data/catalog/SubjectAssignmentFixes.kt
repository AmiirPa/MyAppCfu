package com.example.data.catalog

/**
 * اصلاح دسته‌بندی درس‌هایی که در لایهٔ داده زیر درس اشتباه قرار گرفته‌اند.
 * فقط «شناسهٔ درسِ مقصد» تغییر می‌کند؛ متن و محتوای هیچ درسی دست نمی‌خورد.
 * کلید = شناسهٔ درس (lesson.id)، مقدار = شناسهٔ درس درست در SubjectCatalog.
 * فهرست بر اساس گزارش بازبینی خودکار (MemorizationCoverageReportTest) ساخته شده است.
 */
object SubjectAssignmentFixes {
    val overrides: Map<String, String> = mapOf()
}
