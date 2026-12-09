package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

/** v58.1: the city list of «پروفایل من» and the place prayer times use */
class IranCitiesTest {
    @Test fun everyCityIsInsideIranAndUnique() {
        assertEquals(31, IranCities.ALL.size)
        assertEquals(IranCities.ALL.size, IranCities.ALL.map { it.name }.toSet().size)
        IranCities.ALL.forEach { assertTrue(it.name, IranCities.validHandTyped(it.lat, it.lng)) }
    }

    @Test fun searchIgnoresArabicLettersAndHalfSpace() {
        assertEquals(setOf("کرمان", "کرمانشاه"), IranCities.search("كرمان").map { it.name }.toSet())
        assertEquals("خرم‌آباد", IranCities.search("خرم آباد").single().name)
        assertEquals(IranCities.ALL, IranCities.search("  "))
    }

    @Test fun chosenCityDrivesThePlace() {
        val c = IranCities.search("مشهد").single()
        val p = PrayerTimes.placeOf(c)
        assertEquals(c.lat, p.lat, 0.0)
        assertEquals(PrayerTimes.IRAN_TZ, p.tzHours, 0.0)
        assertFalse(IranCities.validHandTyped(51.0, 35.0))   // lat / lng swapped by mistake
    }
}
