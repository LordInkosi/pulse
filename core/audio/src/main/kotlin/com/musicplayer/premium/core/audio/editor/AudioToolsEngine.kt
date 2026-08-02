package com.musicplayer.premium.core.audio.editor

import android.content.ContentValues
import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioToolsEngine @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val outputDirectory = "Music/Pulse_Audio_Tools"

    suspend fun trimAudioFile(
        sourceFile: File,
        startMs: Long,
        endMs: Long,
        outputFileName: String
    ): Result<Uri> = withContext(Dispatchers.IO) {
        if (!sourceFile.exists() || sourceFile.length() == 0L) {
            return@withContext Result.failure(IllegalArgumentException("Arquivo de origem inválido."))
        }
        val extractor = MediaExtractor()
        val track = try {
            extractor.setDataSource(sourceFile.absolutePath)
            findAudioTrack(extractor)
        } catch (e: Exception) {
            extractor.release()
            return@withContext Result.failure(e)
        }
        if (track == null) {
            extractor.release()
            return@withContext Result.failure(IllegalStateException("Nenhuma faixa de áudio encontrada no arquivo."))
        }
        val (audioTrackIndex, format) = track
        extractor.selectTrack(audioTrackIndex)
        val startTimeUs = startMs * 1000L
        val endTimeUs = endMs * 1000L
        extractor.seekTo(startTimeUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)

        val ext = sourceFile.extension.ifBlank { "m4a" }
        val displayName = "${outputFileName.removeSuffix(".$ext")}_trim.$ext"
        val outputUri = createMediaStoreEntry(displayName)
        if (outputUri == null) {
            extractor.release()
            return@withContext Result.failure(IllegalStateException("Não foi possível criar arquivo de saída."))
        }
        val muxerResult = writeMuxer(extractor, outputUri, format, (endTimeUs - startTimeUs))
        extractor.release()
        if (muxerResult.isSuccess) Result.success(outputUri)
        else Result.failure(muxerResult.exceptionOrNull() ?: Exception("Falha no muxer"))
    }

    suspend fun extractAudioFromVideo(
        sourceUri: Uri,
        outputFileName: String,
        onProgress: (Float) -> Unit = {}
    ): Result<Uri> = withContext(Dispatchers.IO) {
        val extractor = MediaExtractor()
        val track = try {
            extractor.setDataSource(context, sourceUri, null)
            findAudioTrack(extractor)
        } catch (e: Exception) {
            extractor.release()
            return@withContext Result.failure(e)
        }
        if (track == null) {
            extractor.release()
            return@withContext Result.failure(IllegalStateException("Nenhuma faixa de áudio localizada no vídeo."))
        }
        val (audioTrackIndex, format) = track
        extractor.selectTrack(audioTrackIndex)
        val durationUs = try {
            format.getLong(MediaFormat.KEY_DURATION)
        } catch (_: Exception) { -1L }

        val displayName = "${outputFileName.trim().ifEmpty { "extracao" }}_extracted.m4a"
        val outputUri = createMediaStoreEntry(displayName)
        if (outputUri == null) {
            extractor.release()
            return@withContext Result.failure(IllegalStateException("Não foi possível criar arquivo de saída."))
        }
        val muxerResult = writeMuxer(extractor, outputUri, format, durationUs) { currentUs ->
            if (durationUs > 0 && currentUs >= 0) {
                onProgress((currentUs.toFloat() / durationUs.toFloat()).coerceIn(0f, 0.99f))
            }
        }
        extractor.release()
        if (durationUs > 0) onProgress(1f)
        if (muxerResult.isSuccess) Result.success(outputUri)
        else Result.failure(muxerResult.exceptionOrNull() ?: Exception("Falha no muxer"))
    }

    private fun writeMuxer(
        extractor: MediaExtractor,
        outputUri: Uri,
        format: MediaFormat,
        durationUs: Long = -1L,
        onTimeProgress: (currentUs: Long) -> Unit = { }
    ): Result<Unit> {
        val pfd = try {
            context.contentResolver.openFileDescriptor(outputUri, "rw")
        } catch (_: Exception) {
            return Result.failure(IllegalStateException("Falha ao abrir arquivo de saída."))
        } ?: return Result.failure(IllegalStateException("Falha ao abrir arquivo de saída."))

        var muxer: MediaMuxer? = null
        return try {
            pfd.use { descriptor ->
                muxer = MediaMuxer(descriptor.fileDescriptor, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                val muxerTrackIndex = muxer!!.addTrack(format)
                muxer!!.start()
                val bufferSize = format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 1024 * 512)
                val dstBuf = ByteBuffer.allocate(bufferSize)
                val bufferInfo = MediaCodec.BufferInfo()
                while (true) {
                    bufferInfo.offset = 0
                    bufferInfo.size = extractor.readSampleData(dstBuf, 0)
                    if (bufferInfo.size < 0) break
                    bufferInfo.presentationTimeUs = extractor.sampleTime
                    bufferInfo.flags = extractor.sampleFlags
                    muxer!!.writeSampleData(muxerTrackIndex, dstBuf, bufferInfo)
                    onTimeProgress(extractor.sampleTime)
                    extractor.advance()
                }
                muxer!!.stop()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            try { muxer?.stop() } catch (_: Exception) {}
            try { muxer?.release() } catch (_: Exception) {}
            try { pfd.close() } catch (_: Exception) {}
            Result.failure(e)
        }
    }

    private fun findAudioTrack(extractor: MediaExtractor): Pair<Int, MediaFormat>? {
        for (i in 0 until extractor.trackCount) {
            val trackFormat = extractor.getTrackFormat(i)
            val mime = trackFormat.getString(MediaFormat.KEY_MIME)
            if (mime?.startsWith("audio/") == true) {
                return i to trackFormat
            }
        }
        return null
    }

    private fun createMediaStoreEntry(displayName: String): Uri? {
        return try {
            val mimeType = when {
                displayName.endsWith(".flac", true) -> "audio/flac"
                displayName.endsWith(".wav", true) -> "audio/wav"
                displayName.endsWith(".ogg", true) -> "audio/ogg"
                displayName.endsWith(".mp3", true) -> "audio/mpeg"
                else -> "audio/mp4"
            }
            val values = ContentValues().apply {
                put(MediaStore.Audio.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Audio.Media.MIME_TYPE, mimeType)
                put(MediaStore.Audio.Media.RELATIVE_PATH, outputDirectory)
                put(MediaStore.Audio.Media.IS_MUSIC, 1)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Audio.Media.IS_PENDING, 0)
                }
            }
            context.contentResolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
        } catch (_: Exception) {
            null
        }
    }
}
