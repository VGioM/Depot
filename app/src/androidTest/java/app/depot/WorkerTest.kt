package app.depot

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import app.depot.work.UpdateWorker
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Vérification en arrière-plan, de bout en bout : une appli installée par Dépôt en ancienne version
 * (préparée par le script de test) doit être mise à jour sans confirmation.
 * Argument : -e pkg app.nuage -e expected 1.1.4
 */
@RunWith(AndroidJUnit4::class)
class WorkerTest {
    @Test fun backgroundCheckUpdatesSilently() {
        val args = InstrumentationRegistry.getArguments()
        val pkg = args.getString("pkg") ?: return
        val expected = args.getString("expected") ?: return
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val req = OneTimeWorkRequestBuilder<UpdateWorker>().build()
        val wm = WorkManager.getInstance(ctx)
        wm.enqueue(req).result.get()
        val end = System.currentTimeMillis() + 120_000
        while (System.currentTimeMillis() < end && wm.getWorkInfoById(req.id).get()?.state?.isFinished != true) Thread.sleep(500)
        assertEquals(WorkInfo.State.SUCCEEDED, wm.getWorkInfoById(req.id).get()?.state)
        // L'installation se termine juste après le résultat d'Android
        var version: String? = null
        repeat(20) { version = ctx.packageManager.getPackageInfo(pkg, 0).versionName; if (version == expected) return@repeat; Thread.sleep(500) }
        assertEquals(expected, version)
    }
}
