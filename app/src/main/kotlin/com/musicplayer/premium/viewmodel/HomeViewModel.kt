package com.musicplayer.premium.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicplayer.premium.core.audio.scanner.MusicScanner
import com.musicplayer.premium.core.audio.scanner.ScanProgress
import com.musicplayer.premium.core.domain.model.Album
import com.musicplayer.premium.core.domain.model.Artist
import com.musicplayer.premium.core.domain.model.Playlist
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.core.domain.repository.SongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ContinueListeningItem(
    val title: String,
    val artist: String,
    val timeLeft: String,
    val progress: Float
)

data class GenreItem(
    val name: String,
    val color: Color
)

data class TopTrackItem(
    val rank: Int,
    val title: String,
    val artist: String,
    val duration: String,
    val plays: String
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val musicScanner: MusicScanner,
    private val songRepository: SongRepository,
    private val playlistRepository: com.musicplayer.premium.core.domain.repository.PlaylistRepository,
    private val userPreferences: com.musicplayer.premium.core.data.local.datastore.UserPreferences
) : ViewModel() {

    private val _scanProgress = MutableStateFlow<ScanProgress?>(null)
    val scanProgress = _scanProgress.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()

    private val _hasAttemptedInitialScan = MutableStateFlow(false)
    val hasAttemptedInitialScan = _hasAttemptedInitialScan.asStateFlow()

    // Scanned songs from Room Database
    val allSongs: StateFlow<List<Song>> = songRepository.getAllSongs()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Dynamically generated artists from database
    val dynamicArtists: StateFlow<List<Artist>> = allSongs.map { songs: List<Song> ->
        songs.groupBy { it.artist }.entries.mapIndexed { index, entry ->
            Artist(
                id = entry.key.hashCode().toString(),
                name = entry.key,
                songCount = entry.value.size
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Dynamically generated albums from database
    val dynamicAlbums: StateFlow<List<Album>> = allSongs.map { songs: List<Song> ->
        songs.groupBy { it.album }.entries.mapIndexed { index, entry ->
            val albumSongs = entry.value
            val firstSong = albumSongs.firstOrNull()
            Album(
                id = index.toLong() + 1,
                title = entry.key,
                artist = firstSong?.artist ?: "Artista Desconhecido",
                year = firstSong?.year ?: 2026,
                songCount = albumSongs.size,
                coverArtPath = firstSong?.coverArtPath
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Continue Listening list
    val continueListeningList = listOf(
        ContinueListeningItem("Midnight Horizon", "Solaris & Neon Dreams", "1:42", 0.65f),
        ContinueListeningItem("Symphony in C Minor", "Philharmonic Orchestra", "4:15", 0.30f),
        ContinueListeningItem("Cyberpunk Odyssey", "Vaporwave Elite", "0:58", 0.82f),
        ContinueListeningItem("Acoustic Sanctuary", "Ethereal Echoes", "2:10", 0.45f)
    )

    // Featured Artists Fallback
    val featuredArtists = listOf(
        Artist("1", "Solaris", songCount = 24),
        Artist("2", "KAZUYA", songCount = 18),
        Artist("3", "Celeste Nova", songCount = 31),
        Artist("4", "Vaporwave Elite", songCount = 15),
        Artist("5", "Philharmonic", songCount = 42)
    )

    // Featured Albums Fallback
    val featuredAlbums = listOf(
        Album(1, "Aura Sessions 2026", "KAZUYA", year = 2026, songCount = 12),
        Album(2, "Nocturnes Vol. 1", "Celeste Nova", year = 2025, songCount = 10),
        Album(3, "Cyber Odyssey", "Vaporwave Elite", year = 2026, songCount = 14),
        Album(4, "Audio Engine Hi-Fi", "Subwoofer Master", year = 2024, songCount = 8)
    )

    // Real favorite playlists
    val favoritePlaylists: StateFlow<List<Playlist>> = playlistRepository.getAllPlaylists()
        .map { all -> all.filter { it.isFavorite } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Fallback demo genres
    val genres = listOf(
        GenreItem("Synthwave & Cyber", Color(0xFF6A1B9A)),
        GenreItem("Jazz Noir & Lounge", Color(0xFF1565C0)),
        GenreItem("Symphonic Classical", Color(0xFF2E7D32)),
        GenreItem("Lo-Fi Beats & Chill", Color(0xFFAD1457)),
        GenreItem("Deep House & EDM", Color(0xFFD84315)),
        GenreItem("Acoustic & Folk", Color(0xFF4E342E))
    )

    // Top Tracks (Mais reproduzidas)
    val topTracks = listOf(
        TopTrackItem(1, "Midnight Horizon (Extended Hi-Res)", "Solaris & Neon Dreams", "4:12", "148"),
        TopTrackItem(2, "Golden Hour (Acoustic Version)", "KAZUYA", "3:45", "122"),
        TopTrackItem(3, "Cyberpunk Odyssey", "Vaporwave Elite", "5:02", "98"),
        TopTrackItem(4, "Velvet Nocturne in F#", "Celeste Nova", "3:18", "85"),
        TopTrackItem(5, "Subwoofer Test Track (24-bit 96kHz)", "Audio Engineers", "2:55", "74")
    )

    fun togglePlaylistFavorite(playlist: Playlist) {
        viewModelScope.launch {
            val newIsFavorite = !playlist.isFavorite
            val newType = if (newIsFavorite) com.musicplayer.premium.core.domain.model.FavoriteType.MANUAL else null
            playlistRepository.setPlaylistFavorite(playlist.id, newIsFavorite, newType)
        }
    }
    fun scanMusic() {
        viewModelScope.launch {
            _isScanning.value = true
            _hasAttemptedInitialScan.value = true
            try {
                val foldersRaw = userPreferences.dataStore.data.map { prefs ->
                    prefs[com.musicplayer.premium.core.data.local.datastore.UserPreferences.CUSTOM_SCAN_FOLDERS] ?: ""
                }.first()
                val customFolders = if (foldersRaw.isBlank()) emptyList() else foldersRaw.split("|").filter { it.isNotBlank() }

                musicScanner.scanMusic(customFolders).collect { progress ->
                    _scanProgress.value = progress
                }
            } catch (e: Exception) {
                _scanProgress.value = ScanProgress(isFinished = true)
            } finally {
                _isScanning.value = false
            }
        }
    }
}
