package ir.konkur.engine

/**
 * v58.1 «پروفایل من»: cities the student can pick for prayer times — the province centres of Iran (approximate centre
 * coordinates). A city that is not here can be typed by hand (name, latitude, longitude). Nothing here is personal;
 * the app uses only the city the student chooses ([UserProfile.homeCity]).
 */
object IranCities {
    val ALL: List<HomeCity> = listOf(
        HomeCity("تهران", 35.6892, 51.3890),
        HomeCity("تبریز", 38.0800, 46.2919),
        HomeCity("ارومیه", 37.5527, 45.0761),
        HomeCity("اردبیل", 38.2498, 48.2933),
        HomeCity("رشت", 37.2808, 49.5832),
        HomeCity("ساری", 36.5633, 53.0601),
        HomeCity("گرگان", 36.8456, 54.4393),
        HomeCity("بجنورد", 37.4747, 57.3290),
        HomeCity("مشهد", 36.2605, 59.6168),
        HomeCity("بیرجند", 32.8663, 59.2211),
        HomeCity("سمنان", 35.5729, 53.3971),
        HomeCity("قزوین", 36.2797, 50.0049),
        HomeCity("زنجان", 36.6736, 48.4787),
        HomeCity("کرج", 35.8400, 50.9391),
        HomeCity("قم", 34.6401, 50.8764),
        HomeCity("اراک", 34.0917, 49.6892),
        HomeCity("همدان", 34.7983, 48.5148),
        HomeCity("سنندج", 35.3219, 46.9862),
        HomeCity("کرمانشاه", 34.3142, 47.0650),
        HomeCity("ایلام", 33.6374, 46.4227),
        HomeCity("خرم‌آباد", 33.4878, 48.3558),
        HomeCity("اصفهان", 32.6546, 51.6680),
        HomeCity("شهرکرد", 32.3256, 50.8644),
        HomeCity("اهواز", 31.3183, 48.6706),
        HomeCity("یاسوج", 30.6682, 51.5880),
        HomeCity("بوشهر", 28.9234, 50.8203),
        HomeCity("شیراز", 29.5918, 52.5837),
        HomeCity("یزد", 31.8974, 54.3569),
        HomeCity("کرمان", 30.2839, 57.0834),
        HomeCity("بندرعباس", 27.1832, 56.2666),
        HomeCity("زاهدان", 29.4963, 60.8629)
    )

    /** cities whose name contains [q] (Persian ی / ک variants and spaces ignored); all when [q] is blank */
    fun search(q: String): List<HomeCity> {
        val n = norm(q)
        if (n.isEmpty()) return ALL
        return ALL.filter { norm(it.name).contains(n) }
    }

    private fun norm(s: String): String = s.replace('ي', 'ی').replace('ك', 'ک').replace("\u200c", "").replace(" ", "").trim()

    /** a hand-typed city: both numbers inside Iran's rough box (lat 24–40, lng 43–64) */
    fun validHandTyped(lat: Double?, lng: Double?): Boolean = lat != null && lng != null && lat in 24.0..40.5 && lng in 43.0..64.0
}
