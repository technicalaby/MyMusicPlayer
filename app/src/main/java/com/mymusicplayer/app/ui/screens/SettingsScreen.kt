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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mymusicplayer.app.BuildConfig
import com.mymusicplayer.app.model.AccentTheme
import com.mymusicplayer.app.model.SortOrder
import com.mymusicplayer.app.ui.theme.AccentHeart
import com.mymusicplayer.app.ui.theme.DarkBorder
import com.mymusicplayer.app.ui.theme.DarkCard
import com.mymusicplayer.app.ui.theme.DarkSurfaceElevated
import com.mymusicplayer.app.ui.theme.SuccessGreen
import com.mymusicplayer.app.ui.theme.TextPrimary
import com.mymusicplayer.app.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    accentTheme: AccentTheme,
    sortOrder: SortOrder,
    hasAudioPermission: Boolean,
    songCount: Int,
    recentCount: Int,
    favoriteCount: Int,
    onSelectAccentTheme: (AccentTheme) -> Unit,
    onSelectSortOrder: (SortOrder) -> Unit,
    onRescanLibrary: () -> Unit,
    onRequestPermission: () -> Unit,
    onClearRecentlyPlayed: () -> Unit,
    onClearFavorites: () -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmAction by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = "Customize appearance, library & local storage",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        item {
            SettingsSectionCard(title = "Accent Color") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AccentTheme.entries.forEach { theme ->
                        val selected = theme == accentTheme
                        val swatchColor = Color(theme.primaryHex)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) swatchColor.copy(alpha = 0.16f) else DarkSurfaceElevated
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) swatchColor else DarkBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectAccentTheme(theme) }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = theme.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        item {
            SettingsSectionCard(title = "Default Library Sort") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SortOrder.entries.forEach { option ->
                        val selected = option == sortOrder
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                    } else {
                                        DarkSurfaceElevated
                                    }
                                )
                                .clickable { onSelectSortOrder(option) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SettingsSectionCard(title = "Music Library") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsActionRow(
                        icon = Icons.Rounded.Refresh,
                        title = "Rescan Local Music",
                        subtitle = "$songCount tracks indexed on device",
                        onClick = onRescanLibrary
                    )
                    SettingsActionRow(
                        icon = Icons.Rounded.FolderOpen,
                        title = "Audio Storage Permission",
                        subtitle = if (hasAudioPermission) "Granted • Ready to scan" else "Tap to grant permission",
                        accentColor = if (hasAudioPermission) SuccessGreen else AccentHeart,
                        onClick = onRequestPermission
                    )
                }
            }
        }

        item {
            SettingsSectionCard(title = "Local Storage") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteOutline,
                        title = "Clear Recently Played",
                        subtitle = "$recentCount recent items stored locally",
                        accentColor = AccentHeart,
                        onClick = { confirmAction = "recent" }
                    )
                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteOutline,
                        title = "Clear All Favorites",
                        subtitle = "$favoriteCount favorites stored locally",
                        accentColor = AccentHeart,
                        onClick = { confirmAction = "favorites" }
                    )
                }
            }
        }

        item {
            SettingsSectionCard(title = "About") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "My Music Player v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "100% Offline • No Database • Media3 ExoPlayer",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Formats: MP3, WAV, M4A, AAC, OGG, FLAC",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }

    if (confirmAction != null) {
        val isFavorites = confirmAction == "favorites"
        AlertDialog(
            onDismissRequest = { confirmAction = null },
            containerColor = DarkSurfaceElevated,
            title = {
                Text(
                    text = if (isFavorites) "Clear Favorites?" else "Clear Recently Played?",
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = if (isFavorites) {
                        "This removes all saved favorite tracks from local preferences. Your audio files will not be deleted."
                    } else {
                        "This clears your recently played history. Your audio files will not be deleted."
                    },
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (isFavorites) onClearFavorites() else onClearRecentlyPlayed()
                        confirmAction = null
                    }
                ) {
                    Text("Clear", color = AccentHeart, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmAction = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DarkSurfaceElevated)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
