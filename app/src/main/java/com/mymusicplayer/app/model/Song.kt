package com.mymusicplayer.app.model

import android.net.Uri

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val contentUriString: String,
    val albumArtUriString: String,
    val mimeType: String,
    val dateAddedSeconds: Long,
    val fileName: String
) {
    val contentUri: Uri get() = Uri.parse(contentUriString)
    val albumArtUri: Uri get() = Uri.parse(albumArtUriString)
}

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

enum class SortOrder(val label: String) {
    TITLE_ASC("Title (A–Z)"),
    TITLE_DESC("Title (Z–A)"),
    ARTIST_ASC("Artist (A–Z)"),
    DATE_ADDED_DESC("Recently Added")
}

enum class AccentTheme(
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long
) {
    PURPLE("Electric Purple", 0xFF8B5CF6, 0xFF6366F1),
    BLUE("Cobalt Blue", 0xFF3B82F6, 0xFF6366F1),
    VIOLET("Neon Violet", 0xFFA855F7, 0xFFEC4899)
}

enum class AppTab(val label: String) {
    HOME("Home"),
    ALL_SONGS("All Songs"),
    FAVORITES("Favorites"),
    SETTINGS("Settings")
}

fun filterAndSortSongs(
    songs: List<Song>,
    query: String,
    sortOrder: SortOrder
): List<Song> {
    val trimmedQuery = query.trim()
    val filtered = if (trimmedQuery.isEmpty()) {
        songs
    } else {
        songs.filter { song ->
            song.title.contains(trimmedQuery, ignoreCase = true) ||
                song.artist.contains(trimmedQuery, ignoreCase = true) ||
                song.album.contains(trimmedQuery, ignoreCase = true)
        }
    }

    return when (sortOrder) {
        SortOrder.TITLE_ASC -> filtered.sortedBy { it.title.lowercase() }
        SortOrder.TITLE_DESC -> filtered.sortedByDescending { it.title.lowercase() }
        SortOrder.ARTIST_ASC -> filtered.sortedWith(
            compareBy<Song> { it.artist.lowercase() }.thenBy { it.title.lowercase() }
        )
        SortOrder.DATE_ADDED_DESC -> filtered.sortedByDescending { it.dateAddedSeconds }
    }
}

fun nextRepeatMode(current: RepeatMode): RepeatMode = when (current) {
    RepeatMode.OFF -> RepeatMode.ALL
    RepeatMode.ALL -> RepeatMode.ONE
    RepeatMode.ONE -> RepeatMode.OFF
}
