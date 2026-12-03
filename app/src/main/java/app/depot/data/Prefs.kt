package app.depot.data

import android.content.Context
import app.depot.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Réglages de Dépôt. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("depot", Context.MODE_PRIVATE)

    private val _owner = MutableStateFlow(sp.getString("owner", null) ?: BuildConfig.DEFAULT_OWNER)
    /** Compte GitHub dont les applis sont proposées. */
    val owner: StateFlow<String> = _owner.asStateFlow()
    fun setOwner(v: String) { val t = v.trim(); sp.edit().putString("owner", t).apply(); _owner.value = t }

    private val _autoCheck = MutableStateFlow(sp.getBoolean("autoCheck", true))
    /** Vérifie régulièrement en arrière-plan et prévient par une notification. */
    val autoCheck: StateFlow<Boolean> = _autoCheck.asStateFlow()
    fun setAutoCheck(v: Boolean) { sp.edit().putBoolean("autoCheck", v).apply(); _autoCheck.value = v }

    private val _autoInstall = MutableStateFlow(sp.getBoolean("autoInstall", true))
    /** En Wi-Fi, installe tout seul les mises à jour qu'Android accepte sans confirmation. */
    val autoInstall: StateFlow<Boolean> = _autoInstall.asStateFlow()
    fun setAutoInstall(v: Boolean) { sp.edit().putBoolean("autoInstall", v).apply(); _autoInstall.value = v }

    private val _downloads = MutableStateFlow(sp.getInt("downloads", 6).coerceIn(1, 6))
    /** Nombre de téléchargements en même temps (1 à 6). */
    val downloads: StateFlow<Int> = _downloads.asStateFlow()
    fun setDownloads(v: Int) { val n = v.coerceIn(1, 6); sp.edit().putInt("downloads", n).apply(); _downloads.value = n }

    private val _lastCheck = MutableStateFlow(sp.getLong("lastCheck", 0L))
    val lastCheck: StateFlow<Long> = _lastCheck.asStateFlow()
    fun setLastCheck(v: Long) { sp.edit().putLong("lastCheck", v).apply(); _lastCheck.value = v }

    /** Mises à jour déjà signalées par notification (« dépôt@version ») : pas de rappel en double. */
    var notified: Set<String>
        get() = sp.getStringSet("notified", emptySet()).orEmpty()
        set(v) { sp.edit().putStringSet("notified", v).apply() }
}
