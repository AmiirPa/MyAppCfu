package com.example.ui.calm.art.backgrounds

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class BackgroundPrefsTest {

    private lateinit var ctx: Context

    @Before
    fun clear() {
        ctx = ApplicationProvider.getApplicationContext()
        ctx.getSharedPreferences(BackgroundPrefs.PREFS, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences(BackgroundPrefs.LEGACY_PREFS, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun libraryHasAtLeastSixteenRealisticScenesWithUniqueLabels() {
        assertTrue(BackgroundKind.realisticCount >= 16)
        val labels = BackgroundKind.entries.map { it.label }
        assertEquals(labels.size, labels.toSet().size)
    }

    @Test
    fun freshInstallUsesDefault() {
        assertEquals(BackgroundKind.DEFAULT, BackgroundPrefs.fresh(ctx).kind)
        assertFalse(BackgroundPrefs.fresh(ctx).perSubject)
    }

    @Test
    fun selectionPersistsAcrossInstances() {
        val a = BackgroundPrefs.fresh(ctx)
        a.select(BackgroundKind.NIGHT_CITY)
        a.updatePerSubject(true)
        val b = BackgroundPrefs.fresh(ctx)
        assertEquals(BackgroundKind.NIGHT_CITY, b.kind)
        assertTrue(b.perSubject)
    }

    @Test
    fun legacyStyleIsMigratedButNewValueWins() {
        ctx.getSharedPreferences(BackgroundPrefs.LEGACY_PREFS, Context.MODE_PRIVATE).edit()
            .putString(BackgroundPrefs.LEGACY_KEY, "GIRIH").commit()
        assertEquals(BackgroundKind.GIRIH, BackgroundPrefs.fresh(ctx).kind)
        BackgroundPrefs.fresh(ctx).select(BackgroundKind.SNOW)
        assertEquals(BackgroundKind.SNOW, BackgroundPrefs.fresh(ctx).kind)
    }

    @Test
    fun codecRoundTripsEveryKindAndToleratesGarbage() {
        BackgroundKind.entries.forEach { assertEquals(it, BackgroundKindCodec.decode(BackgroundKindCodec.encode(it))) }
        assertEquals(BackgroundKind.DEFAULT, BackgroundKindCodec.decode("NO_SUCH_KIND"))
        assertEquals(BackgroundKind.DEFAULT, BackgroundKindCodec.decode(null, "UNKNOWN_OLD"))
        assertEquals(BackgroundKind.NONE, BackgroundKindCodec.decode(null, "NONE"))
    }

    @Test
    fun perSubjectDefaultOnlyWhenEnabled() {
        assertEquals(BackgroundKind.MESH, SubjectBackgrounds.effective(BackgroundKind.MESH, false, "farsi"))
        assertEquals(BackgroundKind.PAPER_INK, SubjectBackgrounds.effective(BackgroundKind.MESH, true, "farsi"))
        assertEquals(BackgroundKind.MESH, SubjectBackgrounds.effective(BackgroundKind.MESH, true, null))
        assertNull(SubjectBackgrounds.forSubject("unknown_subject"))
    }
}
