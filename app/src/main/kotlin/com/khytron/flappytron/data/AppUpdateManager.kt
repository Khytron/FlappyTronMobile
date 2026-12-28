package com.khytron.flappytron.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val latestVersion: String,
    val tagName: String,
    val releaseNotes: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long,
    val releasePageUrl: String,
)

enum class InstallLaunchResult {
    LAUNCHED,
    NEEDS_UNKNOWN_SOURCES_PERMISSION,
    FAILED,
}

/**
 * Lightweight zero-dependency in-app updater backed by GitHub Releases.
 * Checks /releases/latest on launch, downloads the signed APK inside the app cache with live
 * progress, and launches Android's built-in package installer for a seamless in-place upgrade
 * (preserving PBs, Hard Mode unlock, username, and custom flashcards).
 */
class AppUpdateManager(
    private val context: Context,
    val currentVersion: String,
) {
    private val updatesDir: File
        get() = File(context.cacheDir, "updates")

    suspend fun checkForUpdate(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(LATEST_RELEASE_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "FlappyTronMobile/$currentVersion")
                connectTimeout = 6000
                readTimeout = 8000
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext null
            }
            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use {
                it.readText()
            }
            val info = parseLatestReleaseJson(body, currentVersion)
            if (info == null) {
                cleanupCachedApks()
            }
            info
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun downloadApk(
        updateInfo: AppUpdateInfo,
        onProgress: (progress: Float, downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            if (!isTrustedApkUrl(updateInfo.apkDownloadUrl)) {
                return@withContext Result.failure(IllegalArgumentException("Untrusted update URL."))
            }

            if (!updatesDir.exists()) {
                updatesDir.mkdirs()
            }
            cleanupCachedApks()

            val safeVersion = updateInfo.latestVersion.replace(Regex("[^0-9A-Za-z._-]"), "_")
            val partFile = File(updatesDir, "FlappyTron-$safeVersion.apk.part")
            val finalFile = File(updatesDir, "FlappyTron-$safeVersion.apk")

            var conn = openHttpsWithRedirects(updateInfo.apkDownloadUrl, maxRedirects = 5)
            try {
                if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext Result.failure(
                        IllegalStateException("Download failed (HTTP ${conn.responseCode}).")
                    )
                }

                val contentLen = conn.contentLengthLong
                val totalBytes = if (contentLen > 0L) contentLen else updateInfo.apkSizeBytes
                var downloaded = 0L
                var lastReportMs = 0L
                val buffer = ByteArray(16 * 1024)

                onProgress(0f, 0L, totalBytes)
                BufferedInputStream(conn.inputStream).use { input ->
                    FileOutputStream(partFile).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastReportMs >= 80L || (totalBytes > 0L && downloaded >= totalBytes)) {
                                lastReportMs = now
                                val fraction = if (totalBytes > 0L) {
                                    (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                } else {
                                    0f
                                }
                                onProgress(fraction, downloaded, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }

                if (!isValidApkFile(partFile)) {
                    partFile.delete()
                    return@withContext Result.failure(
                        IllegalStateException("Downloaded update file is invalid.")
                    )
                }

                if (finalFile.exists()) {
                    finalFile.delete()
                }
                if (!partFile.renameTo(finalFile)) {
                    partFile.copyTo(finalFile, overwrite = true)
                    partFile.delete()
                }
                onProgress(1f, finalFile.length(), finalFile.length())
                Result.success(finalFile)
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            Result.failure(Exception("Download failed. Check your internet connection.", e))
        }
    }

    fun canInstallPackages(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()
    }

    fun launchApkInstall(apkFile: File): InstallLaunchResult {
        if (!canInstallPackages()) {
            return InstallLaunchResult.NEEDS_UNKNOWN_SOURCES_PERMISSION
        }
        return try {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile,
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            InstallLaunchResult.LAUNCHED
        } catch (_: Exception) {
            InstallLaunchResult.FAILED
        }
    }

    fun openUnknownSourcesSettings(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return try {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openReleasePageInBrowser(url: String) {
        if (!url.startsWith("https://")) return
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private fun cleanupCachedApks() {
        runCatching {
            val dir = updatesDir
            if (dir.exists()) {
                dir.listFiles()?.forEach { file ->
                    if (file.name.endsWith(".apk") || file.name.endsWith(".part")) {
                        file.delete()
                    }
                }
            }
        }
    }

    private fun openHttpsWithRedirects(initialUrl: String, maxRedirects: Int): HttpURLConnection {
        var currentUrl = initialUrl
        var redirects = 0
        while (true) {
            if (!currentUrl.startsWith("https://")) {
                throw SecurityException("Refusing non-HTTPS update URL.")
            }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                requestMethod = "GET"
                setRequestProperty("User-Agent", "FlappyTronMobile/$currentVersion")
                connectTimeout = 8000
                readTimeout = 20000
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_MOVED_PERM ||
                code == HttpURLConnection.HTTP_MOVED_TEMP ||
                code == HttpURLConnection.HTTP_SEE_OTHER ||
                code == 307 ||
                code == 308
            ) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank() || redirects >= maxRedirects) {
                    throw IllegalStateException("Too many redirects while downloading update.")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
                redirects++
                continue
            }
            return conn
        }
    }

    private fun isValidApkFile(file: File): Boolean {
        if (!file.exists() || file.length() <= MIN_VALID_APK_BYTES) return false
        return try {
            file.inputStream().use { input ->
                val magic = ByteArray(4)
                val read = input.read(magic)
                read == 4 &&
                    magic[0] == 0x50.toByte() &&
                    magic[1] == 0x4B.toByte() &&
                    magic[2] == 0x03.toByte() &&
                    magic[3] == 0x04.toByte()
            }
        } catch (_: Exception) {
            false
        }
    }

    internal data class ReleaseAsset(
        val name: String,
        val sizeBytes: Long,
        val downloadUrl: String,
    )

    companion object {
        const val LATEST_RELEASE_API_URL =
            "https://api.github.com/repos/Khytron/FlappyTronMobile/releases/latest"
        private const val MIN_VALID_APK_BYTES = 100L * 1024L
        private const val MAX_NOTES_LENGTH = 900

        fun isNewerVersion(latestTagOrVersion: String, currentVersion: String): Boolean {
            val latestParts = parseVersionParts(latestTagOrVersion) ?: return false
            val currentParts = parseVersionParts(currentVersion) ?: return false
            val maxLen = maxOf(latestParts.size, currentParts.size)
            for (i in 0 until maxLen) {
                val l = latestParts.getOrElse(i) { 0 }
                val c = currentParts.getOrElse(i) { 0 }
                if (l > c) return true
                if (l < c) return false
            }
            return false
        }

        private fun parseVersionParts(raw: String): List<Int>? {
            val cleaned = raw.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore('-')
                .substringBefore('+')
            if (cleaned.isEmpty()) return null
            val tokens = cleaned.split('.')
            val parts = ArrayList<Int>(tokens.size)
            for (token in tokens) {
                val num = token.toIntOrNull() ?: return null
                if (num < 0) return null
                parts.add(num)
            }
            return if (parts.isEmpty()) null else parts
        }

        fun isTrustedApkUrl(url: String): Boolean {
            val trimmed = url.trim()
            return trimmed.startsWith("https://github.com/Khytron/FlappyTronMobile/") ||
                trimmed.startsWith("https://objects.githubusercontent.com/") ||
                trimmed.startsWith("https://release-assets.githubusercontent.com/")
        }

        fun formatReleaseNotesForDialog(rawMarkdown: String): String {
            if (rawMarkdown.isBlank()) {
                return "Bug fixes and gameplay improvements."
            }
            val cleanedLines = rawMarkdown
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .split('\n')
                .map { line ->
                    line.trim()
                        .replace(Regex("^#{1,6}\\s+"), "")
                        .replace("**", "")
                        .replace("`", "")
                        .replace(Regex("\\[([^\\]]+)]\\([^)]+\\)"), "$1")
                }
                .filter { it.isNotBlank() && it != "---" }
            val joined = cleanedLines.joinToString("\n").trim()
            if (joined.isEmpty()) return "Bug fixes and gameplay improvements."
            return if (joined.length <= MAX_NOTES_LENGTH) {
                joined
            } else {
                joined.take(MAX_NOTES_LENGTH - 3).trimEnd() + "..."
            }
        }

        internal fun buildUpdateInfo(
            tagName: String,
            draft: Boolean,
            prerelease: Boolean,
            body: String,
            htmlUrl: String,
            assets: List<ReleaseAsset>,
            currentVersion: String,
        ): AppUpdateInfo? {
            if (draft || prerelease) return null
            val cleanTag = tagName.trim()
            if (cleanTag.isEmpty() || !isNewerVersion(cleanTag, currentVersion)) return null

            val apkAsset = assets.firstOrNull {
                it.name.endsWith(".apk", ignoreCase = true) && isTrustedApkUrl(it.downloadUrl)
            } ?: return null

            val latestVersion = cleanTag
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore('+')
            val notes = formatReleaseNotesForDialog(body)
            val pageUrl = htmlUrl.ifBlank {
                "https://github.com/Khytron/FlappyTronMobile/releases/latest"
            }

            return AppUpdateInfo(
                latestVersion = latestVersion,
                tagName = cleanTag,
                releaseNotes = notes,
                apkDownloadUrl = apkAsset.downloadUrl,
                apkSizeBytes = apkAsset.sizeBytes,
                releasePageUrl = pageUrl,
            )
        }

        fun parseLatestReleaseJson(rawJson: String, currentVersion: String): AppUpdateInfo? {
            return try {
                val root = JSONObject(rawJson)
                val jsonAssets = root.optJSONArray("assets") ?: return null
                val assets = ArrayList<ReleaseAsset>(jsonAssets.length())
                for (i in 0 until jsonAssets.length()) {
                    val asset = jsonAssets.optJSONObject(i) ?: continue
                    assets.add(
                        ReleaseAsset(
                            name = asset.optString("name", ""),
                            sizeBytes = asset.optLong("size", 0L),
                            downloadUrl = asset.optString("browser_download_url", ""),
                        )
                    )
                }
                buildUpdateInfo(
                    tagName = root.optString("tag_name", ""),
                    draft = root.optBoolean("draft", false),
                    prerelease = root.optBoolean("prerelease", false),
                    body = root.optString("body", ""),
                    htmlUrl = root.optString("html_url", ""),
                    assets = assets,
                    currentVersion = currentVersion,
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}
