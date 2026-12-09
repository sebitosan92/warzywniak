package com.example.warzywniak

import com.example.warzywniak.update.GitHubUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubUpdaterTest {

    @Test
    fun repoSlugValidationAcceptsStandardOwnerRepoAndRejectsInvalid() {
        assertTrue(GitHubUpdater.isValidRepoSlug("sebitosan92/warzywniak"))
        assertTrue(GitHubUpdater.isValidRepoSlug("my-org/warzywniak_game.v2"))
        assertFalse(GitHubUpdater.isValidRepoSlug(""))
        assertFalse(GitHubUpdater.isValidRepoSlug("warzywniak"))
        assertFalse(GitHubUpdater.isValidRepoSlug("https://github.com/sebitosan92/warzywniak"))
        assertFalse(GitHubUpdater.isValidRepoSlug("sebitosan92 / warzywniak"))
        assertFalse(GitHubUpdater.isValidRepoSlug("a/b/c"))
    }

    @Test
    fun semanticVersionComparisonHandlesVPrefixMultiDigitAndPreReleaseTags() {
        assertTrue(GitHubUpdater.isRemoteVersionNewer("1.0.0", "v1.1.0"))
        assertTrue(GitHubUpdater.isRemoteVersionNewer("1.0.0", "v1.0.1"))
        assertTrue(GitHubUpdater.isRemoteVersionNewer("1.2.0", "v1.10.0"))
        assertTrue(GitHubUpdater.isRemoteVersionNewer("1.0.0", "v1.0.1-beta"))

        assertFalse(GitHubUpdater.isRemoteVersionNewer("1.0.0", "v1.0"))
        assertFalse(GitHubUpdater.isRemoteVersionNewer("1.0.0", "1.0.0"))
        assertFalse(GitHubUpdater.isRemoteVersionNewer("2.0.0", "v1.9.9"))
        assertFalse(GitHubUpdater.isRemoteVersionNewer("1.2.3", "v1.2.3"))
    }

    @Test
    fun selectBestApkAssetPrefersSignedApkAndIgnoresNonApk() {
        val assets = listOf(
            Triple("source.zip", "https://example.com/source.zip", 1000L),
            Triple("app-release-unsigned.apk", "https://example.com/unsigned.apk", 2000L),
            Triple("Warzywniak-v1.1.0.apk", "https://example.com/signed.apk", 3500L),
            Triple("bundle.aab", "https://example.com/bundle.aab", 4000L)
        )
        val picked = GitHubUpdater.selectBestApkAsset(assets)
        assertNotNull(picked)
        assertEquals("Warzywniak-v1.1.0.apk", picked!!.first)
        assertEquals("https://example.com/signed.apk", picked.second)

        val onlyUnsigned = listOf(
            Triple("app-debug-unsigned.apk", "https://example.com/u.apk", 2000L)
        )
        assertEquals("app-debug-unsigned.apk", GitHubUpdater.selectBestApkAsset(onlyUnsigned)?.first)

        val noApk = listOf(Triple("notes.txt", "https://example.com/notes.txt", 100L))
        assertNull(GitHubUpdater.selectBestApkAsset(noApk))
    }
}
