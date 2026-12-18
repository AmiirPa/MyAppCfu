package com.example.util

import android.content.Context
import android.content.pm.PackageManager

/**
 * هانوفر ۵۳۰۰ و بسیاری از گوشی‌های دکمه‌ای «خدمات گوگل‌پلی» (GMS) ندارند. بخش‌هایی که فقط با GMS کار می‌کنند
 * (ورود با گوگل از راه Credential Manager، App Check با Play Integrity) آنجا با یک پیام فارسی روشن کنار می‌روند؛
 * بقیهٔ برنامه (درس‌ها، تمرین، برنامه‌ریز، پیشرفت محلی) بی‌نیاز از GMS کار می‌کند.
 * بدون وابستگی تازه: فقط PackageManager.
 */
object GmsAvailability {
    const val GMS_PACKAGE = "com.google.android.gms"

    const val NO_GMS_SIGN_IN_MESSAGE =
        "این گوشی «خدمات گوگل‌پلی» ندارد، برای همین ورود با گوگل اینجا ممکن نیست. " +
            "نگران نباش: همهٔ درس‌ها، تمرین‌ها و برنامه‌ریز بدون ورود کار می‌کنند و پیشرفتت روی همین گوشی ذخیره می‌شود."

    @Volatile private var cached: Boolean? = null

    /** آیا بستهٔ خدمات گوگل‌پلی نصب و فعال است؟ (یک بار بررسی و نگه داشته می‌شود) */
    fun isAvailable(context: Context): Boolean {
        cached?.let { return it }
        val ok = runCatching {
            val info = context.packageManager.getApplicationInfo(GMS_PACKAGE, 0)
            info.enabled
        }.getOrElse { e -> if (e is PackageManager.NameNotFoundException) false else true }
        cached = ok
        return ok
    }

    /** فقط برای آزمون. */
    internal fun resetForTest() { cached = null }
}
