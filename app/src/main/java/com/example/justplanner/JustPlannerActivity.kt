package com.example.justplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.justplanner.data.AppPreferencesStore
import com.example.justplanner.firebase.configureAppCheck
import com.example.justplanner.notifications.StudyNotificationManager
import com.example.justplanner.ui.AppNavigation
import com.example.justplanner.ui.theme.YarFarhangianTheme

class JustPlannerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // App Check: gated OFF (see JustPlannerAppCheckGate) so opening this screen never switches App Check on for the
        // whole app. When enabled, the call belongs in MyAppCfu MainActivity, not here.
        configureAppCheck(this, intent)

        StudyNotificationManager.ensureChannels(this)
        enableEdgeToEdge()

        setContent {
            val prefsStore = remember { AppPreferencesStore(applicationContext) }
            val prefs by prefsStore.state.collectAsStateWithLifecycle()

            YarFarhangianTheme(prefs = prefs) {
                AppNavigation(prefsStore = prefsStore)
            }
        }
    }
}
