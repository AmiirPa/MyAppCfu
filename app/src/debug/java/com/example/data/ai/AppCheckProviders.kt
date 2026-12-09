package com.example.data.ai

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

/**
 * v58.1 debug builds only: the App Check debug provider. It logs a debug token on first run («Enter this debug secret into
 * the allow list in the Firebase Console…»); add that token in the console. Nothing is hard-coded here.
 */
internal object AppCheckProviders {
    const val NAME = "debug"
    fun factory(): AppCheckProviderFactory = DebugAppCheckProviderFactory.getInstance()
}
