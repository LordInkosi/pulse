package com.musicplayer.premium.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicplayer.premium.core.audio.editor.AudioToolsEngine
import com.musicplayer.premium.core.domain.model.Song
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

sealed interface AudioToolsUiState {
    object Idle : AudioToolsUiState
    object Loading : AudioToolsUiState
    data class Success(val message: String, val outputUri: String? = null) : AudioToolsUiState
    data class Error(val message: String) : AudioToolsUiState
}

sealed interface TranscriptionUiState {
    object Idle : TranscriptionUiState
    object Decoding : TranscriptionUiState
    object Transcribing : TranscriptionUiState
    data class Complete(
        val fullText: String,
        val savedFile: File? = null
    ) : TranscriptionUiState
    data class Error(val message: String) : TranscriptionUiState
}

@HiltViewModel
class ToolsViewModel @Inject constructor(
    private val audioToolsEngine: AudioToolsEngine,
    private val transcriptionEngine: com.musicplayer.premium.core.audio.transcription.TranscriptionEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow<AudioToolsUiState>(AudioToolsUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress = _progress.asStateFlow()

    private val _transcriptionState = MutableStateFlow<TranscriptionUiState>(TranscriptionUiState.Idle)
    val transcriptionState = _transcriptionState.asStateFlow()

    fun trimAudio(song: Song, startMs: Long, endMs: Long) {
        viewModelScope.launch {
            _uiState.value = AudioToolsUiState.Loading
            _progress.value = 0f
            val sourceFile = File(song.filePath)
            val result = audioToolsEngine.trimAudioFile(sourceFile, startMs, endMs, song.title)
            result.fold(
                onSuccess = { outputUri ->
                    val name = outputUri?.lastPathSegment?.substringAfterLast('/') ?: song.title
                    _uiState.value = AudioToolsUiState.Success("Áudio cortado: $name", outputUri?.toString())
                },
                onFailure = { error ->
                    _uiState.value = AudioToolsUiState.Error("Falha ao cortar áudio: ${error.localizedMessage}")
                }
            )
            _progress.value = 0f
        }
    }

    fun extractAudio(videoUri: Uri) {
        viewModelScope.launch {
            _uiState.value = AudioToolsUiState.Loading
            _progress.value = 0f
            val displayName = videoUri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.') ?: "audio"
            val result = audioToolsEngine.extractAudioFromVideo(videoUri, displayName) { p ->
                _progress.value = p
            }
            result.fold(
                onSuccess = { outputUri ->
                    val name = outputUri?.lastPathSegment?.substringAfterLast('/') ?: displayName
                    _uiState.value = AudioToolsUiState.Success("Áudio extraído: $name", outputUri?.toString())
                },
                onFailure = { error ->
                    _uiState.value = AudioToolsUiState.Error("Falha ao extrair áudio: ${error.localizedMessage}")
                }
            )
            _progress.value = 0f
        }
    }

    fun startFileTranscription(audioUri: Uri) {
        _transcriptionState.value = TranscriptionUiState.Decoding

        viewModelScope.launch {
            val decodeResult = transcriptionEngine.decodeAudioToSamples(audioUri)
            if (decodeResult.isFailure) {
                _transcriptionState.value = TranscriptionUiState.Error(
                    "Falha ao decodificar áudio: ${decodeResult.exceptionOrNull()?.message}"
                )
                return@launch
            }

            val samples = decodeResult.getOrThrow()
            _transcriptionState.value = TranscriptionUiState.Transcribing

            val transcribeResult = transcriptionEngine.transcribe(samples)
            transcribeResult.fold(
                onSuccess = { text ->
                    _transcriptionState.value = TranscriptionUiState.Complete(fullText = text)
                },
                onFailure = { error ->
                    _transcriptionState.value = TranscriptionUiState.Error(
                        error.message ?: "Erro desconhecido na transcrição."
                    )
                }
            )
        }
    }

    fun saveTranscription(fileName: String) {
        val current = _transcriptionState.value
        val text = (current as? TranscriptionUiState.Complete)?.fullText.orEmpty()
        if (text.isBlank()) {
            _transcriptionState.value = TranscriptionUiState.Error("Nenhum texto para salvar.")
            return
        }
        val result = transcriptionEngine.saveTranscription(text, fileName)
        result.fold(
            onSuccess = { file ->
                _transcriptionState.value = TranscriptionUiState.Complete(
                    fullText = text,
                    savedFile = file
                )
            },
            onFailure = { error ->
                _transcriptionState.value = TranscriptionUiState.Error("Falha ao salvar: ${error.message}")
            }
        )
    }

    fun clearTranscriptionState() {
        _transcriptionState.value = TranscriptionUiState.Idle
    }

    fun clearState() {
        _uiState.value = AudioToolsUiState.Idle
        _progress.value = 0f
    }
}
