package com.musicplayer.premium.core.metadata

import android.content.Context
import android.media.MediaMetadataRetriever
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

data class ExtractedMetadata(
    val title: String?,
    val artist: String?,
    val album: String?,
    val albumArtist: String?,
    val genre: String?,
    val year: Int?,
    val trackNumber: Int?,
    val composer: String?,
    val durationMs: Long?,
    val coverArtPath: String?,
    val replayGainTrackGain: Float? = null,
    val replayGainAlbumGain: Float? = null,
    val sampleRate: Int? = null,
    val bitsPerSample: Int? = null
)

@Singleton
class MetadataReader @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val coversDir by lazy {
        File(context.cacheDir, "covers").apply { if (!exists()) mkdirs() }
    }

    suspend fun readMetadata(file: File): ExtractedMetadata = withContext(Dispatchers.IO) {
        if (!file.exists() || file.length() == 0L) {
            return@withContext ExtractedMetadata(null, null, null, null, null, null, null, null, null, null)
        }

        var coverArtPath: String? = null

        // 1. Extração de Imagem de Capa via MediaMetadataRetriever
        try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(file.absolutePath)

            val artBytes = retriever.embeddedPicture
            if (artBytes != null && artBytes.isNotEmpty()) {
                val coverFile = File(coversDir, "${file.absolutePath.hashCode()}.jpg")
                if (!coverFile.exists()) {
                    coverFile.writeBytes(artBytes)
                }
                coverArtPath = coverFile.absolutePath
            }

            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() }
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)?.takeIf { it.isNotBlank() }
            val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)?.takeIf { it.isNotBlank() }
            val albumArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)?.takeIf { it.isNotBlank() }
            val genre = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)?.takeIf { it.isNotBlank() }
            val year = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR)?.toIntOrNull()
            val trackNumber = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER)?.toIntOrNull()
            val composer = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_COMPOSER)?.takeIf { it.isNotBlank() }
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()

            retriever.release()

            if (title != null || artist != null || album != null) {
                return@withContext ExtractedMetadata(
                    title = title,
                    artist = artist,
                    album = album,
                    albumArtist = albumArtist,
                    genre = genre,
                    year = year,
                    trackNumber = trackNumber,
                    composer = composer,
                    durationMs = durationMs,
                    coverArtPath = coverArtPath
                )
            }
        } catch (e: Exception) {
            // Fallback para Jaudiotagger
        }

        // 2. Fallback com Jaudiotagger para arquivos mais complexos (FLAC, APE, OGG, ID3v2.4)
        try {
            val audioFile = AudioFileIO.read(file)
            val tag = audioFile.tag
            val header = audioFile.audioHeader

            val title = tag?.getFirst(FieldKey.TITLE)?.takeIf { it.isNotBlank() }
            val artist = tag?.getFirst(FieldKey.ARTIST)?.takeIf { it.isNotBlank() }
            val album = tag?.getFirst(FieldKey.ALBUM)?.takeIf { it.isNotBlank() }
            val albumArtist = tag?.getFirst(FieldKey.ALBUM_ARTIST)?.takeIf { it.isNotBlank() }
            val genre = tag?.getFirst(FieldKey.GENRE)?.takeIf { it.isNotBlank() }
            val year = tag?.getFirst(FieldKey.YEAR)?.toIntOrNull()
            val trackNumber = tag?.getFirst(FieldKey.TRACK)?.toIntOrNull()
            val composer = tag?.getFirst(FieldKey.COMPOSER)?.takeIf { it.isNotBlank() }
            val durationMs = (header?.trackLength?.toLong() ?: 0L) * 1000L
            val sampleRate = header?.sampleRate?.toString()?.toIntOrNull()
            val bitsPerSample = header?.bitsPerSample?.toString()?.toIntOrNull()

            var rgTrackGain: Float? = null
            var rgAlbumGain: Float? = null
            try {
                if (tag != null) {
                    val rawTrack = tag.getFirst("REPLAYGAIN_TRACK_GAIN")
                    val rawAlbum = tag.getFirst("REPLAYGAIN_ALBUM_GAIN")
                    rgTrackGain = rawTrack?.replace(" dB", "")?.replace(",", ".")?.trim()?.toFloatOrNull()
                    rgAlbumGain = rawAlbum?.replace(" dB", "")?.replace(",", ".")?.trim()?.toFloatOrNull()
                    if (rgTrackGain == null) {
                        val rawTrack2 = tag.getFirst("REPLAYGAIN_TRACK_PEAK")
                        if (rawTrack2 != null) {
                            rgTrackGain = 0f
                        }
                    }
                }
            } catch (_: Exception) { }

            if (coverArtPath == null && tag?.firstArtwork != null) {
                val artData = tag.firstArtwork.binaryData
                if (artData != null && artData.isNotEmpty()) {
                    val coverFile = File(coversDir, "${file.absolutePath.hashCode()}.jpg")
                    if (!coverFile.exists()) {
                        coverFile.writeBytes(artData)
                    }
                    coverArtPath = coverFile.absolutePath
                }
            }

            ExtractedMetadata(
                title = title,
                artist = artist,
                album = album,
                albumArtist = albumArtist,
                genre = genre,
                year = year,
                trackNumber = trackNumber,
                composer = composer,
                durationMs = durationMs,
                coverArtPath = coverArtPath,
                replayGainTrackGain = rgTrackGain,
                replayGainAlbumGain = rgAlbumGain,
                sampleRate = sampleRate,
                bitsPerSample = bitsPerSample
            )
        } catch (e: Exception) {
            ExtractedMetadata(null, null, null, null, null, null, null, null, null, coverArtPath)
        }
    }
}
