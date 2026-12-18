package com.metrolist.android.update

import com.metrolist.shared.update.ReleaseVersion
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val WEBOSS_REPOSITORY = "bichomaniaco028-glitch/weboss"
private const val WEBOSS_DOWNLOAD_BASE = "https://github.com/$WEBOSS_REPOSITORY/releases/download"
internal const val WEBOSS_RELEASES_URL = "https://api.github.com/repos/$WEBOSS_REPOSITORY/releases?per_page=50"
internal const val MAX_UPDATE_APK_BYTES = 512L * 1024 * 1024
internal val UPDATE_SHA256 = Regex("sha256:[0-9a-fA-F]{64}")

@Serializable
data class GitHubRelease(
    @SerialName("tag_name") val tagName: String,
    val name: String? = null,
    val body: String? = null,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    @SerialName("published_at") val publishedAt: String? = null,
    @SerialName("html_url") val htmlUrl: String,
    @SerialName("target_commitish") val targetCommit: String? = null,
    val assets: List<GitHubReleaseAsset> = emptyList(),
) {
    val version: String get() = tagName.removePrefix("weboss-").removePrefix("v")
    val updateKey: String get() = version
    val isPublishedStable: Boolean
        get() = !draft && !prerelease && ReleaseVersion.parse(version)?.prerelease?.isEmpty() == true

    val apk: GitHubReleaseAsset?
        get() {
            val apkNames = listOf("WeBoss-$version.apk", "Metrolist.apk")
            return apkNames.firstNotNullOfOrNull { apkName ->
                assets.singleOrNull { asset ->
                    asset.name == apkName &&
                        asset.state == "uploaded" &&
                        asset.size in 1..MAX_UPDATE_APK_BYTES &&
                        asset.digest?.matches(UPDATE_SHA256) == true &&
                        asset.downloadUrl == "$WEBOSS_DOWNLOAD_BASE/$tagName/$apkName"
                }
            }
        }
}

@Serializable
data class GitHubReleaseAsset(
    val name: String,
    val state: String,
    val size: Long,
    val digest: String? = null,
    @SerialName("browser_download_url") val downloadUrl: String,
)

internal fun publishedWeBossReleases(releases: List<GitHubRelease>): List<GitHubRelease> =
    releases
        .filter { it.isPublishedStable && it.apk != null }
        .sortedByDescending { ReleaseVersion.parse(it.version) }

internal fun newestWeBossUpdate(
    releases: List<GitHubRelease>,
    installedVersion: String,
): GitHubRelease? {
    val current = ReleaseVersion.parse(installedVersion) ?: return null
    return publishedWeBossReleases(releases).firstOrNull { release ->
        ReleaseVersion.parse(release.version)?.let { it > current } == true
    }
}
