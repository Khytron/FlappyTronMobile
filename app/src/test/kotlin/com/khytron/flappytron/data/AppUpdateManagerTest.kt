package com.khytron.flappytron.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {

    @Test
    fun isNewerVersionComparesSemanticVersionsProperly() {
        assertTrue(AppUpdateManager.isNewerVersion("v1.1.1", "1.1.0"))
        assertTrue(AppUpdateManager.isNewerVersion("v1.2.0", "1.1.9"))
        assertTrue(AppUpdateManager.isNewerVersion("2.0", "1.9.9"))
        assertTrue(AppUpdateManager.isNewerVersion("v1.1.10", "1.1.2"))

        assertFalse(AppUpdateManager.isNewerVersion("v1.1.0", "1.1.0"))
        assertFalse(AppUpdateManager.isNewerVersion("1.0.9", "1.1.0"))
        assertFalse(AppUpdateManager.isNewerVersion("v1.1", "1.1.0"))
        assertFalse(AppUpdateManager.isNewerVersion("invalid", "1.1.0"))
        assertFalse(AppUpdateManager.isNewerVersion("", "1.1.0"))
    }

    @Test
    fun isTrustedApkUrlAcceptsOnlyOfficialHttpsGithubHosts() {
        assertTrue(
            AppUpdateManager.isTrustedApkUrl(
                "https://github.com/Khytron/FlappyTronMobile/releases/download/v1.1.1/FlappyTron-v1.1.1.apk"
            )
        )
        assertTrue(
            AppUpdateManager.isTrustedApkUrl(
                "https://objects.githubusercontent.com/github-production-release-asset-123/file.apk"
            )
        )
        assertTrue(
            AppUpdateManager.isTrustedApkUrl(
                "https://release-assets.githubusercontent.com/github-production-release-asset-123/file.apk"
            )
        )

        assertFalse(AppUpdateManager.isTrustedApkUrl("http://github.com/Khytron/FlappyTronMobile/x.apk"))
        assertFalse(AppUpdateManager.isTrustedApkUrl("https://evil.example.com/FlappyTron.apk"))
        assertFalse(AppUpdateManager.isTrustedApkUrl("https://github.com/SomeoneElse/Repo/releases/x.apk"))
    }

    @Test
    fun buildUpdateInfoReturnsInfoOnlyForNewerValidReleases() {
        val sampleAssets = listOf(
            AppUpdateManager.ReleaseAsset(
                name = "notes.txt",
                sizeBytes = 120L,
                downloadUrl = "https://github.com/Khytron/FlappyTronMobile/releases/download/v1.2.0/notes.txt",
            ),
            AppUpdateManager.ReleaseAsset(
                name = "FlappyTron-v1.2.0.apk",
                sizeBytes = 6553600L,
                downloadUrl = "https://github.com/Khytron/FlappyTronMobile/releases/download/v1.2.0/FlappyTron-v1.2.0.apk",
            ),
        )
        val sampleBody = "### What's New\n- **In-app updater** added!\n- Check [itch.io](https://khytron.itch.io/flappytron-mobile)"
        val sampleUrl = "https://github.com/Khytron/FlappyTronMobile/releases/tag/v1.2.0"

        val info = AppUpdateManager.buildUpdateInfo(
            tagName = "v1.2.0",
            draft = false,
            prerelease = false,
            body = sampleBody,
            htmlUrl = sampleUrl,
            assets = sampleAssets,
            currentVersion = "1.1.1",
        )
        assertNotNull(info)
        assertEquals("1.2.0", info!!.latestVersion)
        assertEquals("v1.2.0", info.tagName)
        assertEquals(6553600L, info.apkSizeBytes)
        assertTrue(info.apkDownloadUrl.endsWith("FlappyTron-v1.2.0.apk"))
        assertFalse(info.releaseNotes.contains("###"))
        assertFalse(info.releaseNotes.contains("**"))
        assertTrue(info.releaseNotes.contains("In-app updater added!"))

        // Same or older version returns null
        assertNull(
            AppUpdateManager.buildUpdateInfo("v1.2.0", false, false, sampleBody, sampleUrl, sampleAssets, "1.2.0")
        )
        assertNull(
            AppUpdateManager.buildUpdateInfo("v1.2.0", false, false, sampleBody, sampleUrl, sampleAssets, "1.3.0")
        )

        // Draft or prerelease ignored
        assertNull(
            AppUpdateManager.buildUpdateInfo("v1.2.0", true, false, sampleBody, sampleUrl, sampleAssets, "1.1.1")
        )
        assertNull(
            AppUpdateManager.buildUpdateInfo("v1.2.0", false, true, sampleBody, sampleUrl, sampleAssets, "1.1.1")
        )

        // Untrusted APK host ignored
        assertNull(
            AppUpdateManager.buildUpdateInfo(
                "v1.2.0",
                false,
                false,
                sampleBody,
                sampleUrl,
                listOf(AppUpdateManager.ReleaseAsset("evil.apk", 100L, "https://evil.example.com/evil.apk")),
                "1.1.1",
            )
        )
    }

    @Test
    fun formatReleaseNotesHandlesBlankAndLongMarkdown() {
        assertEquals("Bug fixes and gameplay improvements.", AppUpdateManager.formatReleaseNotesForDialog("   "))
        val longText = "A".repeat(1500)
        val formatted = AppUpdateManager.formatReleaseNotesForDialog(longText)
        assertTrue(formatted.length <= 900)
        assertTrue(formatted.endsWith("..."))
    }
}
