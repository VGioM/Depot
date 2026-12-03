package app.depot

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import app.depot.ui.HomeScreen
import app.depot.ui.MainViewModel
import app.depot.ui.SettingsScreen

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    /** Dépôt a quitté l'écran (écran éteint, autre appli) : pas seulement recouvert par la fenêtre d'Android. */
    private var wasStopped = false

    override fun onStop() { super.onStop(); wasStopped = true }

    override fun onResume() {
        super.onResume()
        // Au retour dans Dépôt, la demande d'installation en attente se réaffiche d'elle-même. Pas quand on
        // vient seulement de fermer cette fenêtre (Dépôt était recouvert, pas arrêté) : elle ne reviendrait pas en boucle.
        if (wasStopped) { wasStopped = false; (application as DepotApp).installer.resumePending() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as DepotApp
        // Écran allumé tant qu'une appli se télécharge ou s'installe (comme un GPS), puis libre de s'éteindre :
        // s'il s'éteignait, Android ne pourrait pas afficher la demande d'installation.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(app.installer.tasks, app.prefs.keepScreenOn) { t, keep -> keep && t.isNotEmpty() }.collect { on ->
                    if (on) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
        }
        setContent {
            val dark = isSystemInDarkTheme()
            val context = LocalContext.current
            val scheme = when {
                Build.VERSION.SDK_INT >= 31 -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                dark -> darkColorScheme(primary = Color(0xFF9DBBFF))
                else -> lightColorScheme(primary = Color(0xFF2F6FDE))
            }
            MaterialTheme(colorScheme = scheme) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val settings by vm.settingsOpen.collectAsStateWithLifecycle()
                    if (settings) SettingsScreen(vm) else HomeScreen(vm)
                }
            }
        }
    }
}
