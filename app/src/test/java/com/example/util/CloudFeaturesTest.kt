package com.example.util

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** I1: cloud sync, Google sign-in and the AI tutor are hidden when Firebase / Play services are missing. */
@RunWith(RobolectricTestRunner::class)
class CloudFeaturesTest {

    @After fun reset() { CloudFeatures.resetForTest(); GmsAvailability.resetForTest() }

    @Test fun noFirebase_everythingOff() {
        val a = CloudFeatures.decide(firebaseConfigured = false, gmsAvailable = true, appCheckProvider = "play_integrity")
        assertFalse(a.cloudSync); assertFalse(a.googleSignIn); assertFalse(a.aiTutor)
    }

    @Test fun firebaseWithoutGms_onlyCloudSync_inRelease() {
        val a = CloudFeatures.decide(firebaseConfigured = true, gmsAvailable = false, appCheckProvider = "play_integrity")
        assertTrue(a.cloudSync); assertFalse(a.googleSignIn); assertFalse(a.aiTutor)
    }

    @Test fun firebaseWithoutGms_debugProvider_keepsAiTutor() {
        val a = CloudFeatures.decide(firebaseConfigured = true, gmsAvailable = false, appCheckProvider = "debug")
        assertTrue(a.aiTutor); assertFalse(a.googleSignIn)
    }

    @Test fun firebaseAndGms_everythingOn() {
        val a = CloudFeatures.decide(firebaseConfigured = true, gmsAvailable = true, appCheckProvider = "play_integrity")
        assertEquals(CloudFeatures.Availability(cloudSync = true, googleSignIn = true, aiTutor = true), a)
    }

    @Test fun buildWithoutGoogleServicesJson_isNotConfigured_andHidesFeatures() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        // No google-services.json in the repo or in CI: there is no google_app_id, so Firebase cannot start.
        val appIdRes = ctx.resources.getIdentifier("google_app_id", "string", ctx.packageName)
        org.junit.Assume.assumeTrue("build has google-services config", appIdRes == 0)
        assertFalse(CloudFeatures.isFirebaseConfigured(ctx))
        assertFalse(CloudFeatures.googleSignInAvailable(ctx))
        assertFalse(CloudFeatures.aiTutorAvailable(ctx))
        assertFalse(CloudFeatures.cloudSyncAvailable(ctx))
    }

    @Test fun unavailableNote_isPersian() {
        assertEquals("این بخش در این نسخه فعال نیست", CloudFeatures.UNAVAILABLE_NOTE)
    }
}
