package ir.konkur.planner.shots

import org.robolectric.annotation.Implements

/**
 * Robolectric 4.18.1's own ShadowVirtualDeviceManager references VirtualDeviceManager.VirtualDeviceListener (API 35),
 * which is missing from the SDK 34 android-all jar → NoClassDefFoundError whenever an Activity's decor view is created.
 * This test-only shadow replaces it for SDK 34 and does nothing.
 */
@Implements(className = "android.companion.virtual.VirtualDeviceManager", isInAndroidSdk = false, minSdk = 34)
class FixVirtualDeviceManager
