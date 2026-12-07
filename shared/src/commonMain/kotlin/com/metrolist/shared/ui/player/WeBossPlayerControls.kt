/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_download
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.generated.resources.copied
import com.metrolist.shared.generated.resources.downloaded
import com.metrolist.shared.generated.resources.loading
import com.metrolist.shared.generated.resources.menu_copy_link
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.save
import com.metrolist.shared.generated.resources.share
import com.metrolist.shared.generated.resources.start_radio
import com.metrolist.shared.generated.resources.unlike
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.isLive
import com.metrolist.shared.model.isPodcast
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WeBossSongActions(
    song: SongItem,
    isLiked: Boolean,
    enabled: Boolean,
    onLike: () -> Unit,
    onShare: () -> Unit,
    onCopyLink: (() -> Unit) -> Unit,
    onStartRadio: ((SongItem) -> Unit)?,
    onShowMore: (() -> Unit)?,
) {
    val platform = LocalPlayerPlatform.current
    val addToPlaylist = platform.rememberPlaylistAdder()
    val downloadSongs = platform.rememberSongDownloader()
    val isDownloaded = song.id in platform.downloadedSongIds()
    val shareable = !song.isLocal && !song.isUploaded
    val haptics = rememberMetrolistHaptics()
    val scroll = rememberScrollState()
    var copied by remember(song.id) { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(800)
            copied = false
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(scroll),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WeBossSongAction(
            icon = if (isLiked) MetrolistIcons.Filled.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
            label = stringResource(Res.string.action_like),
            enabled = enabled,
            contentDescription = stringResource(if (isLiked) Res.string.unlike else Res.string.action_like),
        ) {
            haptics.toggle(!isLiked)
            onLike()
        }
        WeBossSongAction(
            icon = MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd,
            label = stringResource(Res.string.save),
            enabled = enabled,
        ) { addToPlaylist(listOf(song)) }
        WeBossSongAction(
            icon = if (isDownloaded) MetrolistIcons.Outlined.OfflinePin else MetrolistIcons.Outlined.Download,
            label = stringResource(if (isDownloaded) Res.string.downloaded else Res.string.action_download),
            enabled = enabled && !isDownloaded && !song.isLocal && !song.isLive,
        ) { downloadSongs(listOf(song)) }
        WeBossSongAction(
            icon = MetrolistIcons.Outlined.Share,
            label = stringResource(Res.string.share),
            enabled = enabled && shareable,
            onClick = onShare,
        )
        WeBossSongAction(
            icon = MetrolistIcons.Outlined.Link,
            label = stringResource(if (copied) Res.string.copied else Res.string.menu_copy_link),
            enabled = enabled && shareable,
        ) { onCopyLink { copied = true } }
        if (onStartRadio != null && shareable && !song.isPodcast) {
            WeBossSongAction(
                icon = MetrolistIcons.Outlined.Radio,
                label = stringResource(Res.string.start_radio),
                enabled = enabled,
            ) { onStartRadio(song) }
        }
        if (onShowMore != null) {
            WeBossSongAction(
                icon = MetrolistIcons.Outlined.MoreVert,
                label = stringResource(Res.string.more_options),
                enabled = enabled,
                onClick = onShowMore,
            )
        }
    }
}

@Composable
private fun WeBossSongAction(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    contentDescription: String? = null,
    onClick: () -> Unit,
) {
    val color = if (enabled) Color.White else Color.White.copy(alpha = 0.6f)
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier,
        shape = CircleShape,
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Black, disabledContainerColor = Color.Black),
        border = BorderStroke(1.dp, Color.White.copy(alpha = if (enabled) 0.42f else 0.25f)),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = color)
        Spacer(Modifier.width(6.dp))
        Text(label, color = color, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun WeBossPlaybackControls(
    isPlaying: Boolean,
    isLoading: Boolean,
    playPauseFocusRequester: FocusRequester,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
) {
    val haptics = rememberMetrolistHaptics()
    val playPauseLabel = stringResource(if (isPlaying) Res.string.pause else Res.string.play)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onPrevious, modifier = Modifier.size(48.dp)) {
            Icon(MetrolistIcons.Rounded.SkipPrevious, stringResource(Res.string.previous), tint = Color.White)
        }
        OutlinedIconButton(
            onClick = {
                haptics.toggle(!isPlaying)
                onPlayPause()
            },
            modifier = Modifier.size(64.dp).focusRequester(playPauseFocusRequester).semantics { contentDescription = playPauseLabel },
            shapes = IconButtonDefaults.shapes(shape = CircleShape),
            colors = IconButtonDefaults.outlinedIconButtonColors(containerColor = Color.Black, contentColor = Color.White),
            border = BorderStroke(1.dp, Color.White),
        ) {
            if (isLoading) {
                val loading = stringResource(Res.string.loading)
                LoadingIndicator(
                    modifier = Modifier.size(26.dp).semantics { contentDescription = loading },
                    color = Color.White,
                )
            } else {
                Icon(
                    if (isPlaying) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
            Icon(MetrolistIcons.Rounded.SkipNext, stringResource(Res.string.next), tint = Color.White)
        }
    }
}
