package com.example.ui.calm

/**
 * perf: کلیدهای پایدار و «حتماً یکتا» برای فهرست‌های Lazy.
 * کلید تکراری در LazyColumn برنامه را می‌کشد؛ این تابع شناسه‌های تکراری را با پسوند #۲، #۳… یکتا می‌کند
 * تا بتوان با خیال راحت از شناسهٔ واقعی داده (نه جایگاه) به‌عنوان کلید استفاده کرد.
 */
fun <T> uniqueLazyKeys(items: List<T>, prefix: String, id: (T) -> String): List<String> {
    val seen = HashMap<String, Int>(items.size * 2)
    return items.map { item ->
        val base = prefix + id(item)
        val n = (seen[base] ?: 0) + 1
        seen[base] = n
        if (n == 1) base else "$base#$n"
    }
}
