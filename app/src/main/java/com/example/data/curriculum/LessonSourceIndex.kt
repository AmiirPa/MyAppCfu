package com.example.data.curriculum

/**
 * fast-startup: کدام منبع‌های درس (اشیای محتوای Kotlin در [FlashcardAndQuizBank.lessonSources]) برای
 * مسیر اصلی و برای هر درس (subject) لازم‌اند. داده در [LessonSourceIndexData] است که آزمون واحد
 * `LessonSourceIndexTest` آن را تولید و برابریِ کامل نتیجه را با ساخت مرجع (همهٔ منابع) می‌سنجد.
 *
 * ایمنی: منبعی که نامش در نمایه نیست (منبع تازه) همیشه بارگذاری می‌شود؛ نمایهٔ خالی یعنی «همه را بساز».
 * متن هیچ درسی اینجا نیست؛ فقط نام منبع‌ها.
 */
internal object LessonSourceIndex {
    val isUsable: Boolean
        get() = LessonSourceIndexData.indexedSources.isNotEmpty()

    val indexedSourceNames: Set<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        LessonSourceIndexData.indexedSources.toHashSet()
    }

    val coreSourceNames: Set<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        LessonSourceIndexData.coreSources.mapTo(HashSet()) { LessonSourceIndexData.indexedSources[it] }
    }

    private val bySubject: Map<String, Set<String>> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        LessonSourceIndexData.bySubject.associate { (subjectId, idx) ->
            subjectId to idx.mapTo(HashSet()) { LessonSourceIndexData.indexedSources[it] }
        }
    }

    fun sourcesForSubject(subjectId: String): Set<String> = bySubject[subjectId] ?: emptySet()
}
