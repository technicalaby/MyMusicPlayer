package com.mymusicplayer.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mymusicplayer.app.model.Song
import com.mymusicplayer.app.player.PlayerState
import com.mymusicplayer.app.ui.components.AlbumArtwork
import com.mymusicplayer.app.ui.components.AppLogo
import com.mymusicplayer.app.ui.components.EmptyStateCard
import com.mymusicplayer.app.ui.components.PermissionRequiredCard
import com.mymusicplayer.app.ui.components.SongListItem
import com.mymusicplayer.app.ui.theme.AccentHeart
import com.mymusicplayer.app.ui.theme.DarkBorder
import com.mymusicplayer.app.ui.theme.DarkCard
import com.mymusicplayer.app.ui.theme.TextMuted
import com.mymusicplayer.app.ui.theme.TextPrimary
import com.mymusicplayer.app.ui.theme.TextSecondary
import com.mymusicplayer.app.ui.util.AlbumArtLoader
import com.mymusicplayer.app.ui.util.TimeFormatter

@Composable
fun HomeScreen(
    allSongs: List<Song>,
    recentlyPlayedSongs: List<Song>,
    favoriteIds: Set<Long>,
    hasPermission: Boolean,
    playerState: PlayerState,
    albumArtLoader: AlbumArtLoader,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onShuffleAll: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onOpenNowPlaying: () -> Unit,
    onNavigateToAllSongs: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppLogo(size = 44.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "My Music Player",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Offline Local Audio",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        if (!hasPermission) {
            item {
                PermissionRequiredCard(
                    onGrantPermission = onRequestPermission,
                    onOpenSettings = onOpenAppSettings
                )
            }
        } else {
            item {
                CurrentlyPlayingHeroCard(
                    playerState = playerState,
                    songCount = allSongs.size,
                    albumArtLoader = albumArtLoader,
                    onTogglePlayPause = onTogglePlayPause,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onSeekTo = onSeekTo,
                    onOpenNowPlaying = onOpenNowPlaying,
                    onShuffleAll = onShuffleAll
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickStatCard(
                        title = "All Songs",
                        subtitle = "${allSongs.size} tracks",
                        icon = Icons.Rounded.LibraryMusic,
                        iconTint = MaterialTheme.colorScheme.primary,
                        onClick = onNavigateToAllSongs,
                        modifier = Modifier.weight(1f)
                    )
                    QuickStatCard(
                        title = "Favorites",
                        subtitle = "${favoriteIds.size} saved",
                        icon = Icons.Rounded.Favorite,
                        iconTint = AccentHeart,
                        onClick = onNavigateToFavorites,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Recently Played",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    if (allSongs.isNotEmpty()) {
                        Text(
                            text = "See All",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onNavigateToAllSongs)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (recentlyPlayedSongs.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = if (allSongs.isEmpty()) "No Music Found" else "Nothing Played Yet",
                        subtitle = if (allSongs.isEmpty()) {
                            "Add MP3, WAV, M4A, AAC, OGG, or FLAC audio files to your phone to start listening."
                        } else {
                            "Pick any song from your library and your recent tracks will appear right here."
                        },
                        actionLabel = if (allSongs.isNotEmpty()) "Browse All Songs" else null,
                        onAction = if (allSongs.isNotEmpty()) onNavigateToAllSongs else null
                    )
                }
            } else {
                items(
                    items = recentlyPlayedSongs.take(10),
                    key = { "recent_${it.id}" }
                ) { song ->
                    SongListItem(
                        song = song,
                        isCurrentSong = playerState.currentSong?.id == song.id,
                        isPlaying = playerState.isPlaying,
                        isFavorite = song.id in favoriteIds,
                        albumArtLoader = albumArtLoader,
                        onClick = { onPlaySong(song, recentlyPlayedSongs) },
                        onToggleFavorite = { onToggleFavorite(song.id) },
                        showAlbumName = false
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrentlyPlayingHeroCard(
    playerState: PlayerState,
    songCount: Int,
    albumArtLoader: AlbumArtLoader,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onOpenNowPlaying: () -> Unit,
    onShuffleAll: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val currentSong = playerState.currentSong

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.24f),
                        DarkCard,
                        secondary.copy(alpha = 0.16f)
                    )
                )
            )
            .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
            .clickable(enabled = currentSong != null, onClick = onOpenNowPlaying)
            .padding(18.dp)
    ) {
        if (currentSong == null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "READY TO PLAY",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (songCount > 0) {
                        "$songCount local songs ready on your phone"
                    } else {
                        "Your offline music hub"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (songCount > 0) {
                        "Tap Shuffle & Play or choose a track from All Songs."
                    } else {
                        "Place audio files on your device and scan your library."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (songCount > 0) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onShuffleAll,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Shuffle & Play", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            var isDragging by remember(currentSong.id) { mutableStateOf(false) }
            var dragPosition by remember(currentSong.id) { mutableFloatStateOf(0f) }

            val duration = playerState.durationMs.coerceAtLeast(1L)
            val displayedPositionMs = if (isDragging) {
                dragPosition.toLong()
            } else {
                playerState.currentPositionMs.coerceIn(0L, duration)
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AlbumArtwork(
                        song = currentSong,
                        albumArtLoader = albumArtLoader,
                        modifier = Modifier.size(72.dp),
                        cornerRadius = 16.dp,
                        iconSize = 32.dp
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (playerState.isPlaying) "NOW PLAYING" else "PAUSED",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = currentSong.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentSong.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Slider(
                    value = displayedPositionMs.toFloat(),
                    onValueChange = {
                        isDragging = true
                        dragPosition = it
                    },
                    onValueChangeFinished = {
                        onSeekTo(dragPosition.toLong())
                        isDragging = false
                    },
                    valueRange = 0f..duration.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = primary,
                        inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = TimeFormatter.formatDuration(displayedPositionMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        text = TimeFormatter.formatDuration(duration),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPrevious) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous Song",
                            tint = TextPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(18.dp))

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(primary)
                            .clickable(onClick = onTogglePlayPause),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(18.dp))

                    IconButton(onClick = onNext) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next Song",
                            tint = TextPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickStatCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconTint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}
