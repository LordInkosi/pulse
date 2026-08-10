package com.musicplayer.premium.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicplayer.premium.core.domain.model.Playlist
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.core.domain.repository.PlaylistRepository
import com.musicplayer.premium.core.domain.repository.SongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistDetailViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val songRepository: SongRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val playlistId: Long = checkNotNull(savedStateHandle["playlistId"])

    val playlist: StateFlow<Playlist?> = playlistRepository.getPlaylistById(playlistId)
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val playlistSongs: StateFlow<List<Song>> = playlistRepository.getSongsForPlaylist(playlistId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allLibrarySongs: StateFlow<List<Song>> = songRepository.getAllSongs()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun editPlaylist(newName: String, newCoverArtPath: String?) {
        viewModelScope.launch {
            val current = playlist.value ?: return@launch
            playlistRepository.updatePlaylist(current.copy(name = newName, coverArtPath = newCoverArtPath))
        }
    }

    fun deletePlaylist(onDeleted: () -> Unit) {
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlistId)
            onDeleted()
        }
    }

    fun removeSong(songId: Long) {
        viewModelScope.launch {
            playlistRepository.removeSongFromPlaylist(playlistId, songId)
        }
    }

    fun reorderSongs(songIds: List<Long>) {
        viewModelScope.launch {
            playlistRepository.reorderPlaylist(playlistId, songIds)
        }
    }

    fun addSong(songId: Long) {
        viewModelScope.launch {
            playlistRepository.addSongToPlaylist(playlistId, songId)
        }
    }

    fun addSongs(songIds: List<Long>) {
        viewModelScope.launch {
            playlistRepository.addSongsToPlaylist(playlistId, songIds)
        }
    }
}
