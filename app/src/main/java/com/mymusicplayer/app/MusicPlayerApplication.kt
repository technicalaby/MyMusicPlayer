package com.mymusicplayer.app

import android.app.Application
import com.mymusicplayer.app.data.AudioLibraryRepository
import com.mymusicplayer.app.data.PreferencesRepository
import com.mymusicplayer.app.player.MusicPlayerController
import com.mymusicplayer.app.ui.util.AlbumArtLoader

class MusicPlayerApplication : Application() {

    lateinit var audioLibraryRepository: AudioLibraryRepository
        private set

    lateinit var preferencesRepository: PreferencesRepository
        private set

    lateinit var albumArtLoader: AlbumArtLoader
        private set

    lateinit var playerController: MusicPlayerController
        private set

    override fun onCreate() {
        super.onCreate()
        audioLibraryRepository = AudioLibraryRepository(this)
        preferencesRepository = PreferencesRepository(this)
        albumArtLoader = AlbumArtLoader(this)
        playerController = MusicPlayerController(this) { songId ->
            preferencesRepository.recordRecentlyPlayed(songId)
        }
    }
}
