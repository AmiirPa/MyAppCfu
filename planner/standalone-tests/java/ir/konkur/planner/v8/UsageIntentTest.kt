package ir.konkur.planner.v8

import androidx.test.core.app.ApplicationProvider
import ir.konkur.planner.data.Usage
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** v8b regression (audit high 4, Usage.kt:29-33): no `package:` URI before API 29, and opening never throws */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, shadows = [ir.konkur.planner.shots.FixVirtualDeviceManager::class])  // only SDK 34 jar is offline; the API level is passed explicitly
class UsageIntentTest {
    @Test fun noPackageUriBeforeQ() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        assertNull(Usage.settingsIntent(ctx, 28).data)
        assertNull(Usage.settingsIntent(ctx, 26).data)
        assertEquals("package:${ctx.packageName}", Usage.settingsIntent(ctx, 29).data.toString())
    }

    @Test fun openNeverThrows() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        Usage.openSettings(ctx)   // no resolvable activity in Robolectric → must not throw
    }
}
