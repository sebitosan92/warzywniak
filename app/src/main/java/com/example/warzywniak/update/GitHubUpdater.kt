package com.example.warzywniak.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import javax.net.ssl.HttpsURLConnection

data class GitHubReleaseInfo(
    val tagName: String,
    val cleanVersion: String,
    val title: String,
    val notes: String,
    val apkDownloadUrl: String?,
    val apkFileName: String?,
    val apkSizeBytes: Long,
    val htmlReleaseUrl: String
)

sealed interface AppUpdateStatus {
    data object Idle : AppUpdateStatus
    data object Checking : AppUpdateStatus
    data class UpToDate(val currentVersion: String) : AppUpdateStatus
    data class UpdateAvailable(val currentVersion: String, val release: GitHubReleaseInfo) : AppUpdateStatus
    data class Downloading(val release: GitHubReleaseInfo, val progressPercent: Int) : AppUpdateStatus
    data class ReadyToInstall(
        val release: GitHubReleaseInfo,
        val apkPath: String,
        val needsInstallPermission: Boolean
    ) : AppUpdateStatus
    data class Error(val message: String) : AppUpdateStatus
}

object GitHubUpdater {

    const val DEFAULT_GITHUB_REPO = "sebitosan92/warzywniak"
    private const val UPDATE_CACHE_DIR = "updates"
    private const val UPDATE_APK_NAME = "warzywniak-update.apk"
    private const val UPDATE_PART_NAME = "warzywniak-update.apk.part"
    private const val MAX_REDIRECTS = 5

    private val repoSlugRegex = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")

    fun isValidRepoSlug(slug: String): Boolean =
        repoSlugRegex.matches(slug.trim())

    fun normalizeVersionParts(raw: String): List<Int> {
        val trimmed = raw.trim().removePrefix("v").removePrefix("V")
        val core = trimmed.substringBefore('-').substringBefore('+')
        if (core.isBlank()) return listOf(0)
        val parsed = core.split('.').map { segment ->
            val digits = segment.takeWhile { it.isDigit() }
            digits.toIntOrNull() ?: 0
        }.toMutableList()
        while (parsed.size > 1 && parsed.last() == 0) {
            parsed.removeAt(parsed.lastIndex)
        }
        return if (parsed.isEmpty()) listOf(0) else parsed
    }

    fun isRemoteVersionNewer(currentVersion: String, remoteTag: String): Boolean {
        val cur = normalizeVersionParts(currentVersion)
        val rem = normalizeVersionParts(remoteTag)
        val maxLen = maxOf(cur.size, rem.size)
        for (i in 0 until maxLen) {
            val c = cur.getOrElse(i) { 0 }
            val r = rem.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }

    fun selectBestApkAsset(assets: List<Triple<String, String, Long>>): Triple<String, String, Long>? {
        val apks = assets.filter { (name, url, _) ->
            name.endsWith(".apk", ignoreCase = true) && url.isNotBlank()
        }
        if (apks.isEmpty()) return null
        return apks.firstOrNull { (name, _, _) ->
            !name.contains("unsigned", ignoreCase = true)
        } ?: apks.first()
    }

    fun cleanupStaleApks(context: Context) {
        val updatesDir = File(context.cacheDir, UPDATE_CACHE_DIR)
        if (!updatesDir.exists() || !updatesDir.isDirectory) return
        updatesDir.listFiles()?.forEach { file ->
            if (file.isFile && (file.name.endsWith(".apk", ignoreCase = true) ||
                    file.name.endsWith(".part", ignoreCase = true))
            ) {
                runCatching { file.delete() }
            }
        }
    }

    private fun isValidUpdateArchive(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists() || !apkFile.isFile || apkFile.length() <= 0L) return false
        return try {
            val pm = context.packageManager
            val archiveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apkFile.absolutePath, 0)
            }
            archiveInfo != null && archiveInfo.packageName == context.packageName
        } catch (_: Exception) {
            false
        }
    }

    fun getInstalledVersionName(context: Context): String = try {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(
                context.packageName,
                android.content.pm.PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, 0)
        }
        info.versionName?.takeIf { it.isNotBlank() } ?: "1.0.0"
    } catch (_: Exception) {
        "1.0.0"
    }

    suspend fun checkLatestRelease(
        repoSlug: String,
        currentVersion: String
    ): AppUpdateStatus = withContext(Dispatchers.IO) {
        val cleanSlug = repoSlug.trim()
        if (!isValidRepoSlug(cleanSlug)) {
            return@withContext AppUpdateStatus.Error(
                "Niepoprawny format repozytorium (użyj: właściciel/nazwa)."
            )
        }

        val apiUrl = "https://api.github.com/repos/$cleanSlug/releases/latest"
        var conn: HttpsURLConnection? = null
        try {
            conn = (URL(apiUrl).openConnection() as HttpsURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 15_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Warzywniak-Android-App")
            }

            val code = conn.responseCode
            when (code) {
                HttpURLConnection.HTTP_OK -> {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(body)
                    val tagName = json.optString("tag_name", "").trim()
                    if (tagName.isBlank()) {
                        return@withContext AppUpdateStatus.Error(
                            "Wydanie na GitHubie nie zawiera numeru wersji."
                        )
                    }
                    val releaseTitle = json.optString("name", tagName).ifBlank { tagName }
                    val releaseNotes = json.optString("body", "").trim()
                    val htmlUrl = json.optString(
                        "html_url",
                        "https://github.com/$cleanSlug/releases/latest"
                    )
                    val assetsJson = json.optJSONArray("assets") ?: JSONArray()
                    val parsedAssets = buildList {
                        for (i in 0 until assetsJson.length()) {
                            val asset = assetsJson.optJSONObject(i) ?: continue
                            add(
                                Triple(
                                    asset.optString("name", ""),
                                    asset.optString("browser_download_url", ""),
                                    asset.optLong("size", 0L)
                                )
                            )
                        }
                    }
                    val bestApk = selectBestApkAsset(parsedAssets)
                    val cleanVersion = tagName.removePrefix("v").removePrefix("V")
                    val releaseInfo = GitHubReleaseInfo(
                        tagName = tagName,
                        cleanVersion = cleanVersion,
                        title = releaseTitle,
                        notes = releaseNotes,
                        apkDownloadUrl = bestApk?.second,
                        apkFileName = bestApk?.first,
                        apkSizeBytes = bestApk?.third ?: 0L,
                        htmlReleaseUrl = htmlUrl
                    )

                    if (isRemoteVersionNewer(currentVersion, tagName)) {
                        AppUpdateStatus.UpdateAvailable(
                            currentVersion = currentVersion,
                            release = releaseInfo
                        )
                    } else {
                        AppUpdateStatus.UpToDate(currentVersion = currentVersion)
                    }
                }
                HttpURLConnection.HTTP_NOT_FOUND -> AppUpdateStatus.Error(
                    "Brak opublikowanych wydań (Releases) w repozytorium $cleanSlug."
                )
                HttpURLConnection.HTTP_FORBIDDEN -> AppUpdateStatus.Error(
                    "Limit zapytań GitHub API przekroczony. Spróbuj za chwilę."
                )
                else -> AppUpdateStatus.Error(
                    "Błąd serwera GitHub (kod HTTP $code)."
                )
            }
        } catch (_: UnknownHostException) {
            AppUpdateStatus.Error("Brak połączenia z internetem. Sprawdź Wi-Fi lub dane komórkowe.")
        } catch (_: SocketTimeoutException) {
            AppUpdateStatus.Error("Przekroczono czas połączenia z GitHubem. Spróbuj ponownie.")
        } catch (_: ConnectException) {
            AppUpdateStatus.Error("Brak połączenia z internetem. Sprawdź Wi-Fi lub dane komórkowe.")
        } catch (e: Exception) {
            AppUpdateStatus.Error("Nie udało się sprawdzić aktualizacji: ${e.message ?: "błąd sieci"}")
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun downloadReleaseApk(
        context: Context,
        release: GitHubReleaseInfo,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val initialUrl = release.apkDownloadUrl
            ?: return@withContext Result.failure(IllegalStateException("Wydanie nie zawiera pliku .apk"))

        val updatesDir = File(context.cacheDir, UPDATE_CACHE_DIR).apply { mkdirs() }
        val partFile = File(updatesDir, UPDATE_PART_NAME)
        val finalFile = File(updatesDir, UPDATE_APK_NAME)
        if (partFile.exists()) partFile.delete()
        if (finalFile.exists()) finalFile.delete()

        var currentUrl = initialUrl
        var redirects = 0

        try {
            while (true) {
                if (!currentUrl.startsWith("https://", ignoreCase = true)) {
                    return@withContext Result.failure(SecurityException("Dozwolone jest tylko pobieranie przez HTTPS."))
                }
                val conn = (URL(currentUrl).openConnection() as HttpsURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    setRequestProperty("Accept", "application/octet-stream")
                    setRequestProperty("User-Agent", "Warzywniak-Android-App")
                }

                try {
                    val code = conn.responseCode
                    if (code in listOf(
                            HttpURLConnection.HTTP_MOVED_PERM,
                            HttpURLConnection.HTTP_MOVED_TEMP,
                            HttpURLConnection.HTTP_SEE_OTHER,
                            307,
                            308
                        )
                    ) {
                        val nextLocation = conn.getHeaderField("Location")
                            ?: return@withContext Result.failure(IllegalStateException("Brak adresu przekierowania"))
                        redirects++
                        if (redirects > MAX_REDIRECTS) {
                            return@withContext Result.failure(IllegalStateException("Zbyt wiele przekierowań podczas pobierania"))
                        }
                        currentUrl = URL(URL(currentUrl), nextLocation).toString()
                        continue
                    }

                    if (code != HttpURLConnection.HTTP_OK) {
                        return@withContext Result.failure(IllegalStateException("Błąd pobierania pliku (HTTP $code)"))
                    }

                    val totalBytes = conn.contentLengthLong.takeIf { it > 0L }
                        ?: release.apkSizeBytes.takeIf { it > 0L }
                        ?: -1L

                    var downloaded = 0L
                    var lastReportedPct = -1
                    onProgress(0)

                    conn.inputStream.use { input ->
                        FileOutputStream(partFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            while (true) {
                                val read = input.read(buffer)
                                if (read <= 0) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                if (totalBytes > 0L) {
                                    val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                    if (pct != lastReportedPct) {
                                        lastReportedPct = pct
                                        onProgress(pct)
                                    }
                                }
                            }
                            output.fd.sync()
                        }
                    }

                    if (!partFile.renameTo(finalFile)) {
                        partFile.copyTo(finalFile, overwrite = true)
                        partFile.delete()
                    }
                    if (!isValidUpdateArchive(context, finalFile)) {
                        runCatching { finalFile.delete() }
                        return@withContext Result.failure(
                            IllegalStateException("Pobrany plik APK jest uszkodzony lub ma inny identyfikator pakietu.")
                        )
                    }
                    onProgress(100)
                    return@withContext Result.success(finalFile)
                } finally {
                    conn.disconnect()
                }
            }
            @Suppress("UNREACHABLE_CODE")
            Result.failure(IllegalStateException("Nieoczekiwany błąd pobierania"))
        } catch (_: UnknownHostException) {
            if (partFile.exists()) partFile.delete()
            Result.failure(IllegalStateException("Brak połączenia z internetem podczas pobierania."))
        } catch (_: SocketTimeoutException) {
            if (partFile.exists()) partFile.delete()
            Result.failure(IllegalStateException("Przerwano pobieranie z powodu limitu czasu."))
        } catch (e: Exception) {
            if (partFile.exists()) partFile.delete()
            Result.failure(e)
        }
    }

    fun canInstallPackages(context: Context): Boolean =
        context.packageManager.canRequestPackageInstalls()

    fun openUnknownSourcesSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun launchApkInstaller(context: Context, apkFile: File): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openReleasePageInBrowser(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }
}
