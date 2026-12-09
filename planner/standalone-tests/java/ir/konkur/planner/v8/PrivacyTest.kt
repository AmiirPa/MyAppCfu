package ir.konkur.planner.v8

import ir.konkur.planner.data.AppPrefs
import ir.konkur.planner.data.ApiKeyMove
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** v8b regressions for the security / privacy items (audit 7, 24, 34) — read from the module dir, no absolute paths */
class PrivacyTest {
    private fun src(p: String) = File("src/main/$p").readText()

    @Test fun apiKeyNeverStoredInPrefs() {
        val (clean, key) = ApiKeyMove.split(AppPrefs(llmKey = "sk-test-123"))
        assertEquals("", clean.llmKey)
        assertEquals("sk-test-123", key)
        assertNull(ApiKeyMove.split(AppPrefs()).second)
        // setApp routes every write through the split, and the old plaintext copy is rewritten by migrateApiKey
        val prefs = src("java/ir/konkur/planner/data/Prefs.kt")
        assertTrue(prefs.contains("ApiKeyMove.split(a0)"))
        assertTrue(prefs.contains("fun migrateApiKey()"))
        assertTrue(src("java/ir/konkur/planner/KonkurApp.kt").contains("migrateApiKey()"))
    }

    @Test fun noCloudBackup() {
        val man = src("AndroidManifest.xml")
        assertTrue(man.contains("android:allowBackup=\"false\""))
        for (f in listOf("res/xml/backup_rules.xml", "res/xml/data_extraction_rules.xml")) {
            val x = src(f)
            assertFalse("$f includes something", x.contains("<include"))
            for (d in listOf("database", "sharedpref", "file")) assertTrue("$f excludes $d", x.contains("<exclude domain=\"$d\" path=\".\""))
        }
    }

    @Test fun otherAppsNotificationTextNotStored() {
        val focus = src("java/ir/konkur/planner/focus/Focus.kt")
        assertTrue(focus.contains("BlockedNotificationEntity(0, sbn.postTime, pkg, app, null, null, seen = false)"))
        assertFalse(focus.contains("pkg, app, title, text"))
        assertTrue(src("java/ir/konkur/planner/KonkurApp.kt").contains("scrubNotificationText()"))
    }

    @Test fun noDefaultPersonalName() {
        for (f in listOf("java/ir/konkur/planner/ui/MainViewModel.kt", "java/ir/konkur/planner/data/Prefs.kt")) {
            val s = src(f)
            assertFalse("$f has «امیر»", s.contains("امیر"))
            assertFalse("$f has a home town", s.contains("هشترود") || s.contains("شیخ‌بیگلو"))
        }
        assertTrue(ir.konkur.engine.UserProfile().name.isBlank())
    }
}
