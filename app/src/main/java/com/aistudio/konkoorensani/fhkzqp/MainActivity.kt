package com.aistudio.konkoorensani.fhkzqp

import android.app.Activity
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.konkoorensani.fhkzqp.data.firebase.KonkoorCloudRepository
import com.aistudio.konkoorensani.fhkzqp.data.firebase.authStateFlow
import com.aistudio.konkoorensani.fhkzqp.data.local.LocalKonkoorStore
import com.aistudio.konkoorensani.fhkzqp.ui.KonkoorViewModel
import com.aistudio.konkoorensani.fhkzqp.ui.screens.KonkoorAppScaffold
import com.aistudio.konkoorensani.fhkzqp.ui.theme.AppThemeController
import com.aistudio.konkoorensani.fhkzqp.ui.theme.MyApplicationTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private const val MAIN_TAG = "MainActivity"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val themeController = remember { AppThemeController(context) }

            val authFlow = remember {
                try {
                    Firebase.auth.authStateFlow()
                } catch (t: Throwable) {
                    Log.w(MAIN_TAG, "Firebase Auth unavailable; running in offline mode", t)
                    null
                }
            }
            val currentUser = if (authFlow != null) {
                val userState by authFlow.collectAsStateWithLifecycle(
                    initialValue = try {
                        Firebase.auth.currentUser
                    } catch (t: Throwable) {
                        Log.w(MAIN_TAG, "Unable to read initial Firebase user; running offline", t)
                        null
                    }
                )
                userState
            } else {
                null
            }

            val viewModel = remember(currentUser?.uid) {
                val store = LocalKonkoorStore(context.applicationContext)
                val user = currentUser ?: try {
                    Firebase.auth.currentUser
                } catch (t: Throwable) {
                    Log.w(MAIN_TAG, "Firebase user lookup failed; falling back to local store", t)
                    null
                }
                val repo = if (user != null) {
                    try {
                        KonkoorCloudRepository(context.applicationContext)
                    } catch (t: Throwable) {
                        Log.w(MAIN_TAG, "Firestore repository init failed; using offline store", t)
                        null
                    }
                } else {
                    null
                }
                KonkoorViewModel(repo, user?.uid, store)
            }

            val systemDark = isSystemInDarkTheme()
            val isDark = themeController.resolveIsDarkTheme(systemDark)
            SideEffect {
                val window = (context as? Activity)?.window
                if (window != null) {
                    WindowCompat.getInsetsController(window, window.decorView)?.let { controller ->
                        controller.isAppearanceLightStatusBars = !isDark
                        controller.isAppearanceLightNavigationBars = !isDark
                    }
                }
            }

            MyApplicationTheme(themeController = themeController) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KonkoorAppScaffold(
                        viewModel = viewModel,
                        currentUserId = currentUser?.uid,
                        userDisplayName = currentUser?.displayName ?: currentUser?.email
                    )
                }
            }
        }
    }
}
