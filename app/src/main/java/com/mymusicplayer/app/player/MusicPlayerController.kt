package com.mymusicplayer.app.player

import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.mymusicplayer.app.model.RepeatMode
import com.mymusicplayer.app.model.Song
import com.mymusicplayer.app.model.nextRepeatMode
import com.mymusicplayer.app.service.PlaybackService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlayerState(
    val currentSong: Song? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val queue: List<Song> = emptyList(),
    val currentIndex: Int = -1,
    val isConnected: Boolean = false
)

class MusicPlayerController(
    private val context: Context,
    private val onSongStarted: (Long) -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var positionJob: Job? = null
    private var knownSongsById: Map<Long, Song> = emptyMap()
    private var pendingPlayAction: (() -> Unit)? = null

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _playerState.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) {
                startPositionUpdates()
            } else {
                stopPositionUpdates()
                syncCurrentPosition()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncFromController()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncFromController()
            val songId = mediaItem?.mediaId?.toLongOrNull()
            if (songId != null) {
                onSongStarted(songId)
            }
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _playerState.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            _playerState.update { it.copy(repeatMode = mapRepeatMode(repeatMode)) }
        }
    }

    fun connect() {
        if (controllerFuture != null) return

        val sessionToken = SessionToken(
            context,
            ComponentName(context, PlaybackService::class.java)
        )
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future

        future.addListener({
            try {
                val controller = future.get()
                mediaController = controller
                controller.addListener(playerListener)
                _playerState.update { it.copy(isConnected = true) }
                syncFromController()
                if (controller.isPlaying) {
                    startPositionUpdates()
                }
                pendingPlayAction?.invoke()
                pendingPlayAction = null
            } catch (_: Exception) {
                _playerState.update { it.copy(isConnected = false) }
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun updateCatalog(songs: List<Song>) {
        knownSongsById = songs.associateBy { it.id }
        syncFromController()
    }

    fun playQueue(songs: List<Song>, startIndex: Int) {
        if (songs.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, songs.lastIndex)
        knownSongsById = knownSongsById + songs.associateBy { it.id }

        val action = {
            val controller = mediaController
            if (controller != null) {
                val mediaItems = songs.map { song ->
                    MediaItem.Builder()
                        .setMediaId(song.id.toString())
                        .setUri(song.contentUri)
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(song.title)
                                .setArtist(song.artist)
                                .setAlbumTitle(song.album)
                                .setArtworkUri(song.albumArtUri)
                                .build()
                        )
                        .build()
                }
                controller.setMediaItems(mediaItems, safeIndex, 0L)
                controller.prepare()
                controller.play()

                _playerState.update {
                    it.copy(
                        queue = songs,
                        currentIndex = safeIndex,
                        currentSong = songs[safeIndex],
                        durationMs = songs[safeIndex].durationMs,
                        currentPositionMs = 0L
                    )
                }
                onSongStarted(songs[safeIndex].id)
            }
        }

        if (mediaController != null) {
            action()
        } else {
            pendingPlayAction = action
            connect()
        }
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.mediaItemCount == 0) return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.playbackState == Player.STATE_ENDED) {
                controller.seekTo(0, 0L)
            }
            controller.play()
        }
    }

    fun playNext() {
        val controller = mediaController ?: return
        if (controller.mediaItemCount == 0) return

        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
        } else {
            controller.seekTo(0, 0L)
        }
        controller.play()
    }

    fun playPrevious() {
        val controller = mediaController ?: return
        if (controller.mediaItemCount == 0) return

        if (controller.currentPosition > 3000L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
        } else {
            controller.seekTo(0L)
        }
        controller.play()
    }

    fun seekTo(positionMs: Long) {
        val controller = mediaController ?: return
        val clamped = positionMs.coerceAtLeast(0L)
        controller.seekTo(clamped)
        _playerState.update { it.copy(currentPositionMs = clamped) }
    }

    fun toggleShuffle() {
        val controller = mediaController ?: return
        controller.shuffleModeEnabled = !controller.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val controller = mediaController ?: return
        val next = nextRepeatMode(_playerState.value.repeatMode)
        controller.repeatMode = when (next) {
            RepeatMode.OFF -> Player.REPEAT_MODE_OFF
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
        }
    }

    fun getMusicVolumeFraction(): Float {
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return (currentVolume.toFloat() / maxVolume.toFloat()).coerceIn(0f, 1f)
    }

    fun setMusicVolumeFraction(fraction: Float) {
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * maxVolume).toInt()
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
    }

    fun release() {
        stopPositionUpdates()
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
    }

    private fun syncFromController() {
        val controller = mediaController ?: return
        val currentMediaId = controller.currentMediaItem?.mediaId?.toLongOrNull()
        val resolvedSong = currentMediaId?.let { knownSongsById[it] } ?: _playerState.value.currentSong

        val resolvedDuration = when {
            controller.duration > 0L -> controller.duration
            resolvedSong != null -> resolvedSong.durationMs
            else -> 0L
        }

        _playerState.update { state ->
            state.copy(
                currentSong = resolvedSong,
                isPlaying = controller.isPlaying,
                currentPositionMs = controller.currentPosition.coerceAtLeast(0L),
                durationMs = resolvedDuration,
                shuffleEnabled = controller.shuffleModeEnabled,
                repeatMode = mapRepeatMode(controller.repeatMode),
                currentIndex = controller.currentMediaItemIndex
            )
        }
    }

    private fun syncCurrentPosition() {
        val controller = mediaController ?: return
        _playerState.update {
            it.copy(
                currentPositionMs = controller.currentPosition.coerceAtLeast(0L),
                durationMs = if (controller.duration > 0L) controller.duration else it.durationMs
            )
        }
    }

    private fun startPositionUpdates() {
        if (positionJob?.isActive == true) return
        positionJob = scope.launch {
            while (isActive) {
                syncCurrentPosition()
                delay(250L)
            }
        }
    }

    private fun stopPositionUpdates() {
        positionJob?.cancel()
        positionJob = null
    }

    private fun mapRepeatMode(media3RepeatMode: Int): RepeatMode = when (media3RepeatMode) {
        Player.REPEAT_MODE_ALL -> RepeatMode.ALL
        Player.REPEAT_MODE_ONE -> RepeatMode.ONE
        else -> RepeatMode.OFF
    }
}
