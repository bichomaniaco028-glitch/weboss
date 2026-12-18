package com.metrolist.android.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeBossReleaseFeedTest {
    @Test
    fun selectNewestStableAndroidApk() {
        val releases = listOf(
            release("15.0.0").copy(draft = true),
            release("14.9.0").copy(prerelease = true),
            release("14.8.0").copy(assets = emptyList()),
            release("14.7.0").let { it.copy(assets = listOf(it.assets.single().copy(digest = null))) },
            release("14.6.0").let {
                it.copy(assets = listOf(it.assets.single().copy(downloadUrl = "https://example.test/WeBoss-14.6.0.apk")))
            },
            release("14.1.6"),
            release("14.1.7", tag = "v14.1.7", name = "Metrolist.apk"),
        )
        assertEquals("14.1.7", newestWeBossUpdate(releases, "14.1.5")?.version)
        assertNull(newestWeBossUpdate(releases, "14.1.7"))
    }

    @Test
    fun testReleaseDoesNotNotifyEvenWhenTagContainsTheVersion() {
        val preview = release("14.1.6", tag = "weboss-v14.1.6-test").copy(prerelease = true)
        assertNull(newestWeBossUpdate(listOf(preview), "14.1.5"))
    }

    private fun release(
        version: String,
        tag: String = "weboss-v$version",
        name: String = "WeBoss-$version.apk",
    ) = GitHubRelease(
        tagName = tag,
        htmlUrl = "https://github.com/bichomaniaco028-glitch/weboss/releases/tag/$tag",
        assets = listOf(
            GitHubReleaseAsset(
                name = name,
                state = "uploaded",
                size = 100,
                digest = "sha256:" + "a".repeat(64),
                downloadUrl = "https://github.com/bichomaniaco028-glitch/weboss/releases/download/$tag/$name",
            ),
        ),
    )
}
