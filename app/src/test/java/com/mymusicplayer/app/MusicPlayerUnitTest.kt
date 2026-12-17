package com.mymusicplayer.app

import com.mymusicplayer.app.model.RepeatMode
import com.mymusicplayer.app.model.Song
import com.mymusicplayer.app.model.SortOrder
import com.mymusicplayer.app.model.filterAndSortSongs
import com.mymusicplayer.app.model.nextRepeatMode
import com.mymusicplayer.app.ui.util.TimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class MusicPlayerUnitTest {

    private fun sampleSong(
        id: Long,
        title: String,
        artist: String,
        album: String = "Test Album",
        dateAddedSeconds: Long = 100L
    ): Song = Song(
        id = id,
        title = title,
        artist = artist,
        album = album,
        albumId = id,
        durationMs = 185_000L,
        contentUriString = "content://media/external/audio/media/$id",
        albumArtUriString = "content://media/external/audio/albumart/$id",
        mimeType = "audio/mpeg",
        dateAddedSeconds = dateAddedSeconds,
        fileName = "$title.mp3"
    )

    @Test
    fun formatDuration_formatsMinutesAndHours() {
        assertEquals("00:00", TimeFormatter.formatDuration(0L))
        assertEquals("03:05", TimeFormatter.formatDuration(185_000L))
        assertEquals("1:01:05", TimeFormatter.formatDuration(3_665_000L))
    }

    @Test
    fun filterAndSortSongs_filtersByQueryAndSortsAlphabetically() {
        val songs = listOf(
            sampleSong(1L, "Zebra Song", "Beta Artist"),
            sampleSong(2L, "Alpha Track", "Gamma Artist"),
            sampleSong(3L, "Moonlight", "Alpha Artist")
        )

        val sortedAsc = filterAndSortSongs(songs, "", SortOrder.TITLE_ASC)
        assertEquals(listOf("Alpha Track", "Moonlight", "Zebra Song"), sortedAsc.map { it.title })

        val filtered = filterAndSortSongs(songs, "alpha", SortOrder.ARTIST_ASC)
        assertEquals(listOf("Moonlight", "Alpha Track"), filtered.map { it.title })
    }

    @Test
    fun nextRepeatMode_cyclesInOrder() {
        assertEquals(RepeatMode.ALL, nextRepeatMode(RepeatMode.OFF))
        assertEquals(RepeatMode.ONE, nextRepeatMode(RepeatMode.ALL))
        assertEquals(RepeatMode.OFF, nextRepeatMode(RepeatMode.ONE))
    }
}
