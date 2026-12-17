package com.mymusicplayer.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mymusicplayer.app.model.Song
import com.mymusicplayer.app.ui.theme.DarkBorder
import com.mymusicplayer.app.ui.theme.DarkSurfaceElevated
import com.mymusicplayer.app.ui.util.AlbumArtLoader

@Composable
fun AlbumArtwork(
    song: Song?,
    albumArtLoader: AlbumArtLoader,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    iconSize: Dp = 28.dp
) {
    var bitmap by remember(song?.id, song?.albumId) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(song?.id, song?.albumId) {
        bitmap = if (song != null) {
            albumArtLoader.loadAlbumArt(song)
        } else {
            null
        }
    }

    val shape = RoundedCornerShape(cornerRadius)
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.28f),
                        DarkSurfaceElevated,
                        secondary.copy(alpha = 0.24f)
                    )
                )
            )
            .border(1.dp, DarkBorder.copy(alpha = 0.7f), shape),
        contentAlignment = Alignment.Center
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = song?.album ?: "Album Artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.75f),
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
