package com.example.labqrscanner.update

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** The newest release published on GitHub. */
data class LatestRelease(
    val version: String,
    /** The release page, for people who want to read the notes or pick another APK. */
    val pageUrl: String,
    /** Direct download of the universal APK, or null if the release has none. */
    val apkUrl: String?,
)

/**
 * Looks up the latest GitHub release of this app. Releases are the only way the
 * app is distributed, so the newest release is the newest version.
 */
object UpdateChecker {

    private const val REPO = "NOMADe-Joshua/QRCodeReader"
    private const val API_URL = "https://api.github.com/repos/$REPO/releases/latest"
    const val LATEST_RELEASE_URL = "https://github.com/$REPO/releases/latest"
    private const val APK_NAME = "app-universal-release.apk"

    /** Throws on network or parse errors; the caller shows them as "could not check". */
    suspend fun fetchLatest(): LatestRelease = withContext(Dispatchers.IO) {
        val connection = URL(API_URL).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) error("GitHub answered $code")
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val assets = json.optJSONArray("assets")
            var apkUrl: String? = null
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    if (asset.optString("name") == APK_NAME) {
                        apkUrl = asset.optString("browser_download_url").ifBlank { null }
                    }
                }
            }
            LatestRelease(
                version = json.getString("tag_name").removePrefix("v").removePrefix("V"),
                pageUrl = json.optString("html_url").ifBlank { LATEST_RELEASE_URL },
                apkUrl = apkUrl,
            )
        } finally {
            connection.disconnect()
        }
    }

    fun installedVersion(context: Context): String =
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0"

    /** Whether [latest] is newer than [installed], comparing "1.10" > "1.9" numerically. */
    fun isNewer(latest: String, installed: String): Boolean {
        val a = parts(latest)
        val b = parts(installed)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    private fun parts(version: String): List<Int> =
        version.trim().removePrefix("v").removePrefix("V")
            .split('.')
            .map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
}
