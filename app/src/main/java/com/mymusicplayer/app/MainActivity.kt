package com.mymusicplayer.app

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mymusicplayer.app.model.AppTab
import com.mymusicplayer.app.ui.MusicViewModel
import com.mymusicplayer.app.ui.components.MiniPlayer
import com.mymusicplayer.app.ui.screens.AllSongsScreen
import com.mymusicplayer.app.ui.screens.FavoritesScreen
import com.mymusicplayer.app.ui.screens.HomeScreen
import com.mymusicplayer.app.ui.screens.NowPlayingScreen
import com.mymusicplayer.app.ui.screens.SettingsScreen
import com.mymusicplayer.app.ui.theme.DarkBackground
import com.mymusicplayer.app.ui.theme.DarkSurface
import com.mymusicplayer.app.ui.theme.MyMusicPlayerTheme
import com.mymusicplayer.app.ui.theme.TextMuted
import com.mymusicplayer.app.ui.theme.TextPrimary
import com.mymusicplayer.app.ui.util.PermissionUtils
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            MusicPlayerRootApp()
        }
    }
}

@Composable
private fun MusicPlayerRootApp(
    viewModel: MusicViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val allSongs by viewModel.allSongs.collectAsStateWithLifecycle()
    val filteredSongs by viewModel.filteredSongs.collectAsStateWithLifecycle()
    val favoriteSongs by viewModel.favoriteSongs.collectAsStateWithLifecycle()
    val recentlyPlayedSongs by viewModel.recentlyPlayedSongs.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val accentTheme by viewModel.accentTheme.collectAsStateWithLifecycle()
    val hasPermission by viewModel.hasAudioPermission.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val volumeLevel by viewModel.volumeLevel.collectAsStateWithLifecycle()

    var showNowPlaying by rememberSaveable { mutableStateOf(false) }
    var hasPromptedInitialPermission by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.onPermissionStatusChanged()
    }

    LaunchedEffect(Unit) {
        if (!hasPermission && !hasPromptedInitialPermission) {
            hasPromptedInitialPermission = true
            permissionLauncher.launch(PermissionUtils.permissionsToRequest())
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onPermissionStatusChanged()
                viewModel.refreshVolume()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val openAppSettings = {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
        context.startActivity(intent)
    }

    val requestPermissions = {
        permissionLauncher.launch(PermissionUtils.permissionsToRequest())
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppTab.HOME.name

    val navigateToTab: (AppTab) -> Unit = { tab ->
        navController.navigate(tab.name) {
            popUpTo(AppTab.HOME.name) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    MyMusicPlayerTheme(accentTheme = accentTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = DarkBackground,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    Column(
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        AnimatedVisibility(
                            visible = playerState.currentSong != null,
                            enter = slideInVertically { it } + fadeIn(),
                            exit = slideOutVertically { it } + fadeOut()
                        ) {
                            MiniPlayer(
                                playerState = playerState,
                                albumArtLoader = viewModel.albumArtLoader,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onNext = viewModel::skipNext,
                                onClick = { showNowPlaying = true }
                            )
                        }

                        NavigationBar(
                            containerColor = DarkSurface,
                            tonalElevation = 0.dp
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentRoute == tab.name
                                val icon = when (tab) {
                                    AppTab.HOME -> Icons.Rounded.Home
                                    AppTab.ALL_SONGS -> Icons.Rounded.LibraryMusic
                                    AppTab.FAVORITES -> Icons.Rounded.Favorite
                                    AppTab.SETTINGS -> Icons.Rounded.Settings
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted,
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = AppTab.HOME.name,
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(AppTab.HOME.name) {
                        HomeScreen(
                            allSongs = allSongs,
                            recentlyPlayedSongs = recentlyPlayedSongs,
                            favoriteIds = favoriteIds,
                            hasPermission = hasPermission,
                            playerState = playerState,
                            albumArtLoader = viewModel.albumArtLoader,
                            onRequestPermission = requestPermissions,
                            onOpenAppSettings = openAppSettings,
                            onPlaySong = viewModel::playSong,
                            onShuffleAll = { viewModel.shuffleAndPlayAll(allSongs) },
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onNext = viewModel::skipNext,
                            onPrevious = viewModel::skipPrevious,
                            onSeekTo = viewModel::seekTo,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onOpenNowPlaying = { showNowPlaying = true },
                            onNavigateToAllSongs = { navigateToTab(AppTab.ALL_SONGS) },
                            onNavigateToFavorites = { navigateToTab(AppTab.FAVORITES) }
                        )
                    }

                    composable(AppTab.ALL_SONGS.name) {
                        AllSongsScreen(
                            songs = filteredSongs,
                            totalSongCount = allSongs.size,
                            searchQuery = searchQuery,
                            sortOrder = sortOrder,
                            favoriteIds = favoriteIds,
                            hasPermission = hasPermission,
                            isScanning = isScanning,
                            playerState = playerState,
                            albumArtLoader = viewModel.albumArtLoader,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSortOrderChange = viewModel::updateSortOrder,
                            onRefreshLibrary = {
                                viewModel.refreshLibrary()
                                scope.launch {
                                    snackbarHostState.showSnackbar("Scanning device for audio files...")
                                }
                            },
                            onRequestPermission = requestPermissions,
                            onOpenAppSettings = openAppSettings,
                            onPlaySong = viewModel::playSong,
                            onShuffleAll = viewModel::shuffleAndPlayAll,
                            onToggleFavorite = viewModel::toggleFavorite
                        )
                    }

                    composable(AppTab.FAVORITES.name) {
                        FavoritesScreen(
                            favoriteSongs = favoriteSongs,
                            playerState = playerState,
                            albumArtLoader = viewModel.albumArtLoader,
                            onPlaySong = viewModel::playSong,
                            onShuffleFavorites = viewModel::shuffleAndPlayAll,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onNavigateToAllSongs = { navigateToTab(AppTab.ALL_SONGS) }
                        )
                    }

                    composable(AppTab.SETTINGS.name) {
                        SettingsScreen(
                            accentTheme = accentTheme,
                            sortOrder = sortOrder,
                            hasAudioPermission = hasPermission,
                            songCount = allSongs.size,
                            recentCount = recentlyPlayedSongs.size,
                            favoriteCount = favoriteIds.size,
                            onSelectAccentTheme = viewModel::updateAccentTheme,
                            onSelectSortOrder = viewModel::updateSortOrder,
                            onRescanLibrary = {
                                viewModel.refreshLibrary()
                                scope.launch {
                                    snackbarHostState.showSnackbar("Music library rescanned")
                                }
                            },
                            onRequestPermission = {
                                if (hasPermission) openAppSettings() else requestPermissions()
                            },
                            onClearRecentlyPlayed = {
                                viewModel.clearRecentlyPlayed()
                                scope.launch {
                                    snackbarHostState.showSnackbar("Recently played history cleared")
                                }
                            },
                            onClearFavorites = {
                                viewModel.clearFavorites()
                                scope.launch {
                                    snackbarHostState.showSnackbar("Favorites cleared")
                                }
                            }
                        )
                    }
                }
            }

            BackHandler(enabled = showNowPlaying) {
                showNowPlaying = false
            }

            AnimatedVisibility(
                visible = showNowPlaying,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                NowPlayingScreen(
                    playerState = playerState,
                    favoriteIds = favoriteIds,
                    volumeLevel = volumeLevel,
                    albumArtLoader = viewModel.albumArtLoader,
                    onBack = { showNowPlaying = false },
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onNext = viewModel::skipNext,
                    onPrevious = viewModel::skipPrevious,
                    onSeekTo = viewModel::seekTo,
                    onToggleShuffle = viewModel::toggleShuffle,
                    onCycleRepeat = viewModel::cycleRepeatMode,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onVolumeChange = viewModel::setVolume,
                    onRefreshVolume = viewModel::refreshVolume
                )
            }
        }
    }
}
