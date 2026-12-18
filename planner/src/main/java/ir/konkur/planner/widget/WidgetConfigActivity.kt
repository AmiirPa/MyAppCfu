package ir.konkur.planner.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.ScreenHeader
import ir.konkur.planner.ui.screens.StyleEditor
import ir.konkur.planner.ui.theme.KonkurTheme
import kotlinx.coroutines.launch
import java.util.Locale

/** Per-widget configuration (theme, transparency, font, size, alignment, fields) with a live preview; also «reconfigure». */
class WidgetConfigActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        val cfg = Configuration(newBase.resources.configuration)
        cfg.setLocale(Locale("fa", "IR")); cfg.setLayoutDirection(Locale("fa", "IR"))
        super.attachBaseContext(newBase.createConfigurationContext(cfg))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val id = intent?.extras?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        // default result: cancel (launcher removes a widget that was just being added)
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return }
        val info = AppWidgetManager.getInstance(this).getAppWidgetInfo(id)
        val kind = W4Kind.of(info?.provider?.className) ?: W4Kind.NEXT
        setContent {
            val app by vm.appPrefs.collectAsStateWithLifecycle()
            val a = app
            // integration: the app's own font and light / dark (its «ظاهر») in this window too (v58.3: phone font by default)
            val host = androidx.compose.runtime.remember { ir.konkur.planner.bridge.PlannerSync.hostAppearance(this@WidgetConfigActivity) }
            val hostFont = host?.font?.takeIf { it.isNotBlank() }
            val hostPath = hostFont?.let { ir.konkur.planner.art.FontIds.pathOf(it) }
            val themeId = when (host?.dark) { true -> "dark"; false -> "light"; null -> a?.theme ?: "system" }
            KonkurTheme(themeId, hostPath ?: a?.customFontPath, a?.accent ?: "indigo", a?.fontScale ?: 1f, a?.dynamicColor ?: true,
                a?.statusColors ?: ir.konkur.planner.data.AppPrefs.DEFAULT_STATUS,
                hostFont?.takeIf { hostPath == null } ?: a?.appFont ?: "system") {
                Column(Modifier.fillMaxSize().navigationBarsPadding()) {
                    ScreenHeader("تنظیم ویجت", kind.fa, onBack = { finish() })
                    StyleEditor(vm, "w", WidgetStyles.idKey(id), kind, null, Modifier.weight(1f)) {
                        lifecycleScope.launch {
                            kotlinx.coroutines.delay(250)
                            W4.update(this@WidgetConfigActivity, kind, intArrayOf(id))
                            Widgets.scheduleClockTick(this@WidgetConfigActivity)
                            setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
                            finish()
                        }
                    }
                }
            }
        }
    }
}
