package com.musicplayer.premium.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicplayer.premium.core.domain.model.Album
import com.musicplayer.premium.core.domain.model.Artist
import com.musicplayer.premium.core.domain.model.Playlist
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.core.domain.repository.PlaylistRepository
import com.musicplayer.premium.core.domain.repository.SongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SortOption(val displayName: String) {
    TITLE("Título"),
    ARTIST("Artista"),
    ALBUM("Álbum"),
    DURATION("Duração"),
    DATE_ADDED("Data de Adição")
}

data class FolderGroup(
    val name: String,
    val path: String,
    val songs: List<Song>
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val songRepository: SongRepository,
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    private val _sortOption = MutableStateFlow(SortOption.TITLE)
    val sortOption = _sortOption.asStateFlow()

    // Real songs from database, sorted by selected option
    val allSongs: StateFlow<List<Song>> = combine(
        songRepository.getAllSongs(),
        _sortOption
    ) { songs, sort ->
        when (sort) {
            SortOption.TITLE -> songs.sortedBy { it.title.lowercase() }
            SortOption.ARTIST -> songs.sortedBy { it.artist.lowercase() }
            SortOption.ALBUM -> songs.sortedBy { it.album.lowercase() }
            SortOption.DURATION -> songs.sortedByDescending { it.durationMs }
            SortOption.DATE_ADDED -> songs.sortedByDescending { it.dateAdded }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Dynamically grouped Albums from database
    val allAlbums: StateFlow<List<Album>> = allSongs.map { songs ->
        songs.groupBy { it.album }.entries.mapIndexed { index, entry ->
            val albumSongs = entry.value
            val firstSong = albumSongs.firstOrNull()
            Album(
                id = index.toLong() + 1,
                title = entry.key,
                artist = firstSong?.artist ?: "Artista Desconhecido",
                year = firstSong?.year ?: 2026,
                songCount = albumSongs.size,
                durationMs = albumSongs.sumOf { it.durationMs },
                coverArtPath = firstSong?.coverArtPath
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Dynamically grouped Artists from database
    val allArtists: StateFlow<List<Artist>> = allSongs.map { songs ->
        songs.groupBy { it.artist }.entries.mapIndexed { index, entry ->
            val artistSongs = entry.value
            val firstSong = artistSongs.firstOrNull()
            Artist(
                id = entry.key.hashCode().toString(),
                name = entry.key,
                albumCount = artistSongs.map { it.album }.distinct().size,
                songCount = artistSongs.size,
                coverArtPath = firstSong?.coverArtPath
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Playlists from database
    val allPlaylists: StateFlow<List<Playlist>> = playlistRepository.getAllPlaylists()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Dynamically grouped Folders from database
    val allFolders: StateFlow<List<FolderGroup>> = allSongs.map { songs ->
        songs.groupBy { song ->
            val path = song.filePath
            if (path.contains('/')) path.substringBeforeLast('/') else "/Música"
        }.map { (folderPath, songList) ->
            FolderGroup(
                name = folderPath.substringAfterLast('/', folderPath),
                path = folderPath,
                songs = songList
            )
        }.sortedBy { it.name.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun getSongsForPlaylist(playlistId: Long): Flow<List<Song>> {
        return playlistRepository.getSongsForPlaylist(playlistId)
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun createPlaylist(name: String, description: String? = null) {
        if (name.isBlank()) return
        viewModelScope.launch {
            playlistRepository.createPlaylist(name, description)
        }
    }

    fun updatePlaylist(playlist: Playlist, newName: String, newDescription: String?) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            playlistRepository.updatePlaylist(playlist.copy(name = newName, description = newDescription, dateModified = System.currentTimeMillis()))
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlistId)
        }
    }

    fun addSongToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch {
            playlistRepository.addSongToPlaylist(playlistId, songId)
        }
    }

    fun playPlaylist(playlistId: Long, playerViewModel: PlayerViewModel) {
        viewModelScope.launch {
            val songs = playlistRepository.getSongsForPlaylist(playlistId).firstOrNull() ?: emptyList()
            if (songs.isNotEmpty()) {
                playerViewModel.playQueue(songs, 0)
            }
        }
    }

    fun addSongsToPlaylist(playlistId: Long, songIds: List<Long>) {
        if (songIds.isEmpty()) return
        viewModelScope.launch {
            playlistRepository.addSongsToPlaylist(playlistId, songIds)
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch {
            playlistRepository.removeSongFromPlaylist(playlistId, songId)
        }
    }

    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            songRepository.updateFavorite(song.id, !song.isFavorite)
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            if (name.isNotBlank()) {
                playlistRepository.createPlaylist(name)
            }
        }
    }
}
