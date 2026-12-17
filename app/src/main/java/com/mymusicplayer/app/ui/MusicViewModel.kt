package com.mymusicplayer.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mymusicplayer.app.MusicPlayerApplication
import com.mymusicplayer.app.model.AccentTheme
import com.mymusicplayer.app.model.Song
import com.mymusicplayer.app.model.SortOrder
import com.mymusicplayer.app.model.filterAndSortSongs
import com.mymusicplayer.app.player.PlayerState
import com.mymusicplayer.app.ui.util.AlbumArtLoader
import com.mymusicplayer.app.ui.util.PermissionUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MusicPlayerApplication
    private val libraryRepository = app.audioLibraryRepository
    private val preferencesRepository = app.preferencesRepository
    private val playerController = app.playerController

    val albumArtLoader: AlbumArtLoader = app.albumArtLoader

    private val _allSongs = MutableStateFlow<List<Song>>(emptyList())
    val allSongs: StateFlow<List<Song>> = _allSongs.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _hasAudioPermission = MutableStateFlow(
        PermissionUtils.hasAudioPermission(application)
    )
    val hasAudioPermission: StateFlow<Boolean> = _hasAudioPermission.asStateFlow()

    private val _volumeLevel = MutableStateFlow(playerController.getMusicVolumeFraction())
    val volumeLevel: StateFlow<Float> = _volumeLevel.asStateFlow()

    val sortOrder: StateFlow<SortOrder> = preferencesRepository.sortOrder
    val accentTheme: StateFlow<AccentTheme> = preferencesRepository.accentTheme
    val favoriteIds: StateFlow<Set<Long>> = preferencesRepository.favoriteIds
    val playerState: StateFlow<PlayerState> = playerController.playerState

    val filteredSongs: StateFlow<List<Song>> = combine(
        _allSongs,
        _searchQuery,
        sortOrder
    ) { songs, query, order ->
        filterAndSortSongs(songs, query, order)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val favoriteSongs: StateFlow<List<Song>> = combine(
        _allSongs,
        favoriteIds
    ) { songs, favIds ->
        songs.filter { it.id in favIds }.sortedBy { it.title.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val recentlyPlayedSongs: StateFlow<List<Song>> = combine(
        _allSongs,
        preferencesRepository.recentlyPlayedIds
    ) { songs, recentIds ->
        val songsById = songs.associateBy { it.id }
        recentIds.mapNotNull { songsById[it] }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        playerController.connect()
        if (_hasAudioPermission.value) {
            refreshLibrary()
        }
    }

    fun onPermissionStatusChanged() {
        val granted = PermissionUtils.hasAudioPermission(getApplication())
        _hasAudioPermission.value = granted
        if (granted) {
            refreshLibrary()
        }
    }

    fun refreshLibrary() {
        if (!PermissionUtils.hasAudioPermission(getApplication())) {
            _hasAudioPermission.value = false
            return
        }
        _hasAudioPermission.value = true
        if (_isScanning.value) return

        viewModelScope.launch {
            _isScanning.value = true
            try {
                val scanned = libraryRepository.scanLocalAudio()
                _allSongs.value = scanned
                playerController.updateCatalog(scanned)
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun playSong(song: Song, fromQueue: List<Song>) {
        val queue = fromQueue.ifEmpty { listOf(song) }
        val index = queue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        playerController.playQueue(queue, index)
    }

    fun shuffleAndPlayAll(songs: List<Song>) {
        if (songs.isEmpty()) return
        val shuffled = songs.shuffled()
        playerController.playQueue(shuffled, 0)
    }

    fun togglePlayPause() = playerController.togglePlayPause()

    fun skipNext() = playerController.playNext()

    fun skipPrevious() = playerController.playPrevious()

    fun seekTo(positionMs: Long) = playerController.seekTo(positionMs)

    fun toggleShuffle() = playerController.toggleShuffle()

    fun cycleRepeatMode() = playerController.cycleRepeatMode()

    fun toggleFavorite(songId: Long) = preferencesRepository.toggleFavorite(songId)

    fun clearFavorites() = preferencesRepository.clearFavorites()

    fun clearRecentlyPlayed() = preferencesRepository.clearRecentlyPlayed()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSortOrder(order: SortOrder) = preferencesRepository.setSortOrder(order)

    fun updateAccentTheme(theme: AccentTheme) = preferencesRepository.setAccentTheme(theme)

    fun refreshVolume() {
        _volumeLevel.value = playerController.getMusicVolumeFraction()
    }

    fun setVolume(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        _volumeLevel.value = clamped
        playerController.setMusicVolumeFraction(clamped)
    }
}
