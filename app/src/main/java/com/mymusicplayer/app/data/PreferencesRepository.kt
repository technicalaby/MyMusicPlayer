package com.mymusicplayer.app.data

import android.content.Context
import android.content.SharedPreferences
import com.mymusicplayer.app.model.AccentTheme
import com.mymusicplayer.app.model.SortOrder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _favoriteIds = MutableStateFlow(readFavoriteIds())
    val favoriteIds: StateFlow<Set<Long>> = _favoriteIds.asStateFlow()

    private val _recentlyPlayedIds = MutableStateFlow(readRecentlyPlayedIds())
    val recentlyPlayedIds: StateFlow<List<Long>> = _recentlyPlayedIds.asStateFlow()

    private val _sortOrder = MutableStateFlow(readSortOrder())
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    private val _accentTheme = MutableStateFlow(readAccentTheme())
    val accentTheme: StateFlow<AccentTheme> = _accentTheme.asStateFlow()

    fun toggleFavorite(songId: Long) {
        val updated = _favoriteIds.value.toMutableSet()
        if (!updated.add(songId)) {
            updated.remove(songId)
        }
        _favoriteIds.value = updated
        prefs.edit()
            .putStringSet(KEY_FAVORITES, updated.map { it.toString() }.toSet())
            .apply()
    }

    fun clearFavorites() {
        _favoriteIds.value = emptySet()
        prefs.edit().remove(KEY_FAVORITES).apply()
    }

    fun recordRecentlyPlayed(songId: Long) {
        val updated = buildList {
            add(songId)
            _recentlyPlayedIds.value.filterTo(this) { it != songId }
        }.take(MAX_RECENT_SONGS)

        _recentlyPlayedIds.value = updated
        prefs.edit()
            .putString(KEY_RECENTLY_PLAYED, updated.joinToString(","))
            .apply()
    }

    fun clearRecentlyPlayed() {
        _recentlyPlayedIds.value = emptyList()
        prefs.edit().remove(KEY_RECENTLY_PLAYED).apply()
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
        prefs.edit().putString(KEY_SORT_ORDER, order.name).apply()
    }

    fun setAccentTheme(theme: AccentTheme) {
        _accentTheme.value = theme
        prefs.edit().putString(KEY_ACCENT_THEME, theme.name).apply()
    }

    private fun readFavoriteIds(): Set<Long> {
        val raw = prefs.getStringSet(KEY_FAVORITES, emptySet()).orEmpty()
        return raw.mapNotNull { it.toLongOrNull() }.toSet()
    }

    private fun readRecentlyPlayedIds(): List<Long> {
        val raw = prefs.getString(KEY_RECENTLY_PLAYED, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(",").mapNotNull { it.trim().toLongOrNull() }
    }

    private fun readSortOrder(): SortOrder {
        val name = prefs.getString(KEY_SORT_ORDER, SortOrder.TITLE_ASC.name)
        return SortOrder.entries.firstOrNull { it.name == name } ?: SortOrder.TITLE_ASC
    }

    private fun readAccentTheme(): AccentTheme {
        val name = prefs.getString(KEY_ACCENT_THEME, AccentTheme.PURPLE.name)
        return AccentTheme.entries.firstOrNull { it.name == name } ?: AccentTheme.PURPLE
    }

    companion object {
        private const val PREFS_NAME = "my_music_player_prefs"
        private const val KEY_FAVORITES = "favorite_song_ids"
        private const val KEY_RECENTLY_PLAYED = "recently_played_song_ids"
        private const val KEY_SORT_ORDER = "sort_order"
        private const val KEY_ACCENT_THEME = "accent_theme"
        private const val MAX_RECENT_SONGS = 20
    }
}
