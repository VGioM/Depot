package app.depot

import app.depot.data.CatalogJson
import app.depot.data.RepoCache
import app.depot.data.Releases
import app.depot.data.Status
import app.depot.data.Versions
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PureTest {
    @Test fun versions() {
        assertTrue(Versions.compare("2.0.10", "2.0.9") > 0)
        assertEquals(0, Versions.compare("v1.2", "1.2.0"))
        assertTrue(Versions.compare("1.3.7", "1.3.7-beta") == 0)
        assertEquals(Status.UPDATE, Versions.status("2.0.6", "2.0.7"))
        assertEquals(Status.UP_TO_DATE, Versions.status("2.0.7", "v2.0.7"))
        assertEquals(Status.NEWER, Versions.status("2.1.0", "2.0.7"))
        assertEquals(Status.NOT_INSTALLED, Versions.status(null, "2.0.7"))
    }

    @Test fun apkChoice() {
        fun a(n: String) = Releases.Asset(n, "https://x/$n", 10)
        val split = listOf(a("MeloDyx-1.3.7-arm64-v8a.apk"), a("MeloDyx-1.3.7-armeabi-v7a.apk"), a("MeloDyx-1.3.7-x86_64.apk"), a("notes.txt"))
        assertEquals("MeloDyx-1.3.7-arm64-v8a.apk", Releases.pickApk(split, listOf("arm64-v8a", "armeabi-v7a"))?.name)
        assertEquals("MeloDyx-1.3.7-x86_64.apk", Releases.pickApk(split, listOf("x86_64"))?.name)
        // APK par architecture, aucune ne convient : rien plutôt qu'un APK qui ne marchera pas
        assertNull(Releases.pickApk(split, listOf("riscv64")))
        assertEquals("Pellicule-2.0.7.apk", Releases.pickApk(listOf(a("Pellicule-2.0.7.apk")), listOf("arm64-v8a"))?.name)
        assertNull(Releases.pickApk(listOf(a("source.zip")), listOf("arm64-v8a")))
    }

    @Test fun applicationId() {
        assertEquals("app.pellicule", Releases.applicationId("defaultConfig {\n        applicationId = \"app.pellicule\"\n"))
        assertEquals("com.ex.app", Releases.applicationId("defaultConfig { applicationId 'com.ex.app' }"))
        assertNull(Releases.applicationId("namespace = \"x\""))
    }

    @Test fun candidates() {
        assertTrue(Releases.isAndroidCandidate(JSONObject("""{"language":"Kotlin","fork":false,"archived":false}""")))
        assertFalse(Releases.isAndroidCandidate(JSONObject("""{"language":"Swift"}""")))
        assertTrue(Releases.isAndroidCandidate(JSONObject("""{"language":"Dart"}""")))
        assertFalse(Releases.isAndroidCandidate(JSONObject("""{"language":"Kotlin","fork":true}""")))
        assertFalse(Releases.isAndroidCandidate(JSONObject("""{"language":"Kotlin","archived":true}""")))
    }

    @Test fun releaseParsing() {
        val json = JSONObject("""{"tag_name":"v2.0.7","body":"## Nouveautés\n- **Texte** dans les photos\n* [lien](https://x)","published_at":"2026-12-03T10:00:00Z",
            "html_url":"https://github.com/VGioM/Pellicule/releases/tag/v2.0.7",
            "assets":[{"name":"Pellicule-2.0.7.apk","browser_download_url":"https://dl/p.apk","size":216594000}]}""")
        val r = Releases.parseRelease("VGioM/Pellicule", "Pellicule", "Galerie", json, listOf("arm64-v8a"), "app.pellicule")!!
        assertEquals("2.0.7", r.version)
        assertEquals("https://dl/p.apk", r.apkUrl)
        assertEquals(216594000L, r.apkSize)
        assertEquals("Nouveautés\n• Texte dans les photos\n• lien", r.notes)
        assertTrue(r.published > 0)
        // Aller-retour du catalogue enregistré
        val back = CatalogJson.decode(CatalogJson.encode(listOf(r, r.copy(repo = "VGioM/X", packageName = null))))
        assertEquals(r, back[0])
        assertNull(back[1].packageName)
        // Version sans APK : ignorée
        assertNull(Releases.parseRelease("a/b", "b", "", JSONObject("""{"tag_name":"v1","assets":[]}"""), listOf("arm64-v8a"), null))
    }

    @Test fun sizes() {
        assertEquals("217 Mo", app.depot.data.formatBytes(216_594_000))
        assertEquals("12 Ko", app.depot.data.formatBytes(11_500))
        assertEquals("—", app.depot.data.formatBytes(0))
    }

    @Test fun accounts() {
        val a = app.depot.data.Accounts
        assertEquals("VGioM", a.normalize("  @VGioM "))
        assertEquals("octo-cat", a.normalize("https://github.com/octo-cat/Depot"))
        assertEquals("octo-cat", a.normalize("github.com/octo-cat"))
        assertNull(a.normalize("pas un nom"))
        assertNull(a.normalize("-tiret"))
        assertEquals(listOf("VGioM", "b"), a.add(a.add(listOf("VGioM"), "b"), "vgiom"))
        assertEquals(listOf("a", "b"), a.decode(a.encode(listOf("a", "b"))))
    }

    @Test fun historyAndChanges() {
        val arr = org.json.JSONArray("""[
            {"tag_name":"v1.0.2","body":"- Comptes","assets":[{"name":"Depot-1.0.2.apk","browser_download_url":"u2","size":3}]},
            {"tag_name":"v1.1.0","body":"pré","prerelease":true,"assets":[{"name":"x.apk"}]},
            {"tag_name":"v1.0.1","body":"- Parallèle","assets":[{"name":"Depot-1.0.1.apk","browser_download_url":"u1","size":3}]},
            {"tag_name":"v1.0.0","body":"Première","assets":[{"name":"Depot-1.0.0.apk","browser_download_url":"u0","size":3}]}]""")
        val r = Releases.parseReleases("VGioM/Depot", "Depot", "", arr, listOf("arm64-v8a")) { "app.depot" }!!
        assertEquals("1.0.2", r.version)
        assertEquals("u2", r.apkUrl)
        assertEquals(listOf("1.0.2", "1.0.1"), r.changesSince("1.0.0").map { it.version })
        assertEquals("• Parallèle", r.changesSince("1.0.0")[1].notes)
        assertEquals(emptyList<Any>(), r.changesSince("1.0.2"))
        assertEquals(listOf("1.0.2"), r.changesSince(null).map { it.version })
        assertEquals(r, CatalogJson.decode(CatalogJson.encode(listOf(r)))[0])
    }

    @Test fun repoCache() {
        val pushed = "2026-12-03T16:22:28Z"
        val t = java.time.Instant.parse(pushed).toEpochMilli()
        // Lue juste après l'envoi : la version peut ne pas être encore publiée → relire
        assertFalse(RepoCache.reusable(pushed, pushed, t + 60_000, t + 120_000))
        // Lue assez longtemps après : valable
        assertTrue(RepoCache.reusable(pushed, pushed, t + RepoCache.SETTLE_MS, t + RepoCache.SETTLE_MS + 1))
        // Nouvel envoi depuis : relire
        assertFalse(RepoCache.reusable(pushed, "2026-12-04T08:00:00Z", t + RepoCache.SETTLE_MS, t + RepoCache.SETTLE_MS + 1))
        // Plus d'un jour : relire par sécurité
        assertFalse(RepoCache.reusable(pushed, pushed, t + RepoCache.SETTLE_MS, t + RepoCache.SETTLE_MS + RepoCache.MAX_AGE_MS))
    }

    @Test fun androidCandidates() {
        fun repo(lang: String, vararg topics: String) = org.json.JSONObject().put("language", lang).put("topics", org.json.JSONArray(topics.toList()))
        assertTrue(Releases.isAndroidCandidate(repo("Kotlin")))
        assertFalse(Releases.isAndroidCandidate(repo("Rust")))
        assertTrue(Releases.isAndroidCandidate(repo("Rust", "android", "rust")))
        assertFalse(Releases.isAndroidCandidate(repo("Kotlin").put("fork", true)))
    }
}
