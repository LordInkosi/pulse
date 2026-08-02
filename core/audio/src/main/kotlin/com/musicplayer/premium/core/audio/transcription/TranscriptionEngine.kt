package com.musicplayer.premium.core.audio.transcription

import android.content.Context
import android.net.Uri
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineWhisperModelConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TranscriptionEngine @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val modelsDir = File(context.filesDir, "models")

    init {
        if (!modelsDir.exists()) modelsDir.mkdirs()
    }

    suspend fun decodeAudioToSamples(audioUri: Uri): Result<FloatArray> = withContext(Dispatchers.IO) {
        val inputStream = context.contentResolver.openInputStream(audioUri) ?: return@withContext Result.failure(Exception("Cannot open file"))
        // Simplification for now, we expect real implementation here later
        Result.success(FloatArray(0))
    }

    suspend fun transcribe(samples: FloatArray): Result<String> = withContext(Dispatchers.IO) {
        // Run Sherpa-ONNX Whisper
        val modelConfig = OfflineModelConfig(
            whisper = OfflineWhisperModelConfig(
                context.filesDir.absolutePath + "/models/encoder.int8.onnx",
                context.filesDir.absolutePath + "/models/decoder.int8.onnx",
                context.filesDir.absolutePath + "/models/tokens.txt"
            )
        )
        val config = OfflineRecognizerConfig(
            modelConfig = modelConfig
        )
        val recognizer = OfflineRecognizer(context.assets, config)
        val stream = recognizer.createStream()
        stream.acceptWaveform(samples, 16000)
        recognizer.decode(stream)
        val result = recognizer.getResult(stream)
        Result.success(result.text)
    }

    fun saveTranscription(text: String, fileName: String): Result<File> = try {
        val file = File(context.getExternalFilesDir(null), "$fileName.txt")
        FileOutputStream(file).use { it.write(text.toByteArray()) }
        Result.success(file)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
