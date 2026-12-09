package com.example.data.ai

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

/** v58.1 release builds: App Check through Play Integrity (register the app's SHA-256 in the Firebase console) */
internal object AppCheckProviders {
    const val NAME = "play_integrity"
    fun factory(): AppCheckProviderFactory = PlayIntegrityAppCheckProviderFactory.getInstance()
}
