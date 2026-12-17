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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mymusicplayer.app.model.Song
import com.mymusicplayer.app.model.SortOrder
import com.mymusicplayer.app.player.PlayerState
import com.mymusicplayer.app.ui.components.EmptyStateCard
import com.mymusicplayer.app.ui.components.PermissionRequiredCard
import com.mymusicplayer.app.ui.components.SongListItem
import com.mymusicplayer.app.ui.theme.DarkBorder
import com.mymusicplayer.app.ui.theme.DarkCard
import com.mymusicplayer.app.ui.theme.DarkSurfaceElevated
import com.mymusicplayer.app.ui.theme.TextMuted
import com.mymusicplayer.app.ui.theme.TextPrimary
import com.mymusicplayer.app.ui.theme.TextSecondary
import com.mymusicplayer.app.ui.util.AlbumArtLoader

@Composable
fun AllSongsScreen(
    songs: List<Song>,
    totalSongCount: Int,
    searchQuery: String,
    sortOrder: SortOrder,
    favoriteIds: Set<Long>,
    hasPermission: Boolean,
    isScanning: Boolean,
    playerState: PlayerState,
    albumArtLoader: AlbumArtLoader,
    onSearchQueryChange: (String) -> Unit,
    onSortOrderChange: (SortOrder) -> Unit,
    onRefreshLibrary: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onShuffleAll: (List<Song>) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSortMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "All Songs",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = "$totalSongCount tracks on device",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            if (hasPermission) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (songs.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable { onShuffleAll(songs) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = "Shuffle All",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Shuffle",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(onClick = onRefreshLibrary) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Rescan Library",
                            tint = TextPrimary
                        )
                    }
                }
            }
        }

        if (isScanning) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!hasPermission) {
            PermissionRequiredCard(
                onGrantPermission = onRequestPermission,
                onOpenSettings = onOpenAppSettings
            )
        } else {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text("Search by song, artist, or album...", color = TextMuted)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = TextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DarkCard,
                    unfocusedContainerColor = DarkCard,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (searchQuery.isBlank()) "${songs.size} songs" else "${songs.size} matching",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )

                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkSurfaceElevated)
                            .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                            .clickable { showSortMenu = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SortByAlpha,
                            contentDescription = "Sort Order",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = sortOrder.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                        modifier = Modifier.background(DarkSurfaceElevated)
                    ) {
                        SortOrder.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.label,
                                        color = if (option == sortOrder) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            TextPrimary
                                        },
                                        fontWeight = if (option == sortOrder) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    onSortOrderChange(option)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (songs.isEmpty()) {
                val isSearching = searchQuery.isNotBlank()
                EmptyStateCard(
                    title = if (isSearching) "No Matching Songs" else "Your Music Library is Empty",
                    subtitle = if (isSearching) {
                        "No tracks matched \"$searchQuery\". Try another title, artist, or album."
                    } else {
                        "No supported audio files (MP3, WAV, M4A, AAC, OGG, FLAC) were found on your phone."
                    },
                    actionLabel = if (isSearching) "Clear Search" else "Scan Again",
                    onAction = {
                        if (isSearching) onSearchQueryChange("") else onRefreshLibrary()
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = songs,
                        key = { it.id }
                    ) { song ->
                        SongListItem(
                            song = song,
                            isCurrentSong = playerState.currentSong?.id == song.id,
                            isPlaying = playerState.isPlaying,
                            isFavorite = song.id in favoriteIds,
                            albumArtLoader = albumArtLoader,
                            onClick = { onPlaySong(song, songs) },
                            onToggleFavorite = { onToggleFavorite(song.id) }
                        )
                    }
                }
            }
        }
    }
}
