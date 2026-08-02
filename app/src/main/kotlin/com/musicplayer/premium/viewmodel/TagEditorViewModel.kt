package com.musicplayer.premium.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.core.metadata.MetadataWriter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

sealed interface TagEditorState {
    object Idle : TagEditorState
    object Loading : TagEditorState
    data class Success(val updatedSong: Song) : TagEditorState
    data class Error(val message: String) : TagEditorState
}

@HiltViewModel
class TagEditorViewModel @Inject constructor(
    private val metadataWriter: MetadataWriter
) : ViewModel() {

    private val _state = MutableStateFlow<TagEditorState>(TagEditorState.Idle)
    val state = _state.asStateFlow()

    fun saveTags(
        song: Song,
        title: String,
        artist: String,
        album: String,
        genre: String?,
        year: Int?,
        trackNumber: Int?,
        composer: String?,
        newCoverFile: File? = null
    ) {
        viewModelScope.launch {
            _state.value = TagEditorState.Loading
            val result = metadataWriter.writeMetadata(
                song = song,
                newTitle = title,
                newArtist = artist,
                newAlbum = album,
                newGenre = genre,
                newYear = year,
                newTrackNumber = trackNumber,
                newComposer = composer,
                newCoverFile = newCoverFile
            )
            result.fold(
                onSuccess = { updatedSong ->
                    _state.value = TagEditorState.Success(updatedSong)
                },
                onFailure = { error ->
                    _state.value = TagEditorState.Error(error.localizedMessage ?: "Erro ao salvar tags no arquivo.")
                }
            )
        }
    }

    fun clearState() {
        _state.value = TagEditorState.Idle
    }
}
