package app.depot

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import app.depot.data.Catalog
import app.depot.data.Installer
import app.depot.data.Prefs
import app.depot.work.UpdateWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DepotApp : Application() {
    val prefs by lazy { Prefs(this) }
    val catalog by lazy { Catalog(this) }
    val installer by lazy { Installer(this, catalog) { prefs.downloads.value } }

    private val _packagesChanged = MutableStateFlow(0)
    /** Change à chaque appli installée, mise à jour ou désinstallée : l'écran relit les versions. */
    val packagesChanged: StateFlow<Int> = _packagesChanged.asStateFlow()

    override fun onCreate() {
        super.onCreate()
        androidx.core.content.ContextCompat.registerReceiver(this, object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) { _packagesChanged.value++ }
        }, IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED); addAction(Intent.ACTION_PACKAGE_REPLACED); addAction(Intent.ACTION_PACKAGE_REMOVED)
            addDataScheme("package")
        }, androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED)
        UpdateWorker.schedule(this, prefs.autoCheck.value)
    }
}
