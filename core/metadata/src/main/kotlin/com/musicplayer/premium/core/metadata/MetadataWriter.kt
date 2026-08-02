package com.musicplayer.premium.core.metadata

import android.content.Context
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.core.domain.repository.SongRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import org.jaudiotagger.tag.images.ArtworkFactory
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MetadataWriter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val songRepository: SongRepository
) {

    suspend fun writeMetadata(
        song: Song,
        newTitle: String,
        newArtist: String,
        newAlbum: String,
        newGenre: String? = null,
        newYear: Int? = null,
        newTrackNumber: Int? = null,
        newComposer: String? = null,
        newCoverFile: File? = null
    ): Result<Song> = withContext(Dispatchers.IO) {
        try {
            val file = File(song.filePath)
            if (!file.exists() || !file.canWrite()) {
                return@withContext Result.failure(IllegalStateException("Arquivo inexistente ou sem permissão de escrita."))
            }

            // 1. Escrever metadados físicos no arquivo de áudio com Jaudiotagger
            val audioFile = AudioFileIO.read(file)
            val tag = audioFile.tag ?: audioFile.createDefaultTag()

            tag.setField(FieldKey.TITLE, newTitle)
            tag.setField(FieldKey.ARTIST, newArtist)
            tag.setField(FieldKey.ALBUM, newAlbum)

            if (!newGenre.isNullOrBlank()) {
                tag.setField(FieldKey.GENRE, newGenre)
            }
            if (newYear != null && newYear > 0) {
                tag.setField(FieldKey.YEAR, newYear.toString())
            }
            if (newTrackNumber != null && newTrackNumber > 0) {
                tag.setField(FieldKey.TRACK, newTrackNumber.toString())
            }
            if (!newComposer.isNullOrBlank()) {
                tag.setField(FieldKey.COMPOSER, newComposer)
            }

            // Gravar capa do álbum se arquivo for fornecido
            var updatedCoverPath = song.coverArtPath
            if (newCoverFile != null && newCoverFile.exists()) {
                val artwork = ArtworkFactory.createArtworkFromFile(newCoverFile)
                tag.deleteArtworkField()
                tag.setField(artwork)

                val coversDir = File(context.cacheDir, "covers").apply { if (!exists()) mkdirs() }
                val cachedCover = File(coversDir, "${file.absolutePath.hashCode()}.jpg")
                newCoverFile.copyTo(cachedCover, overwrite = true)
                updatedCoverPath = cachedCover.absolutePath
            }

            audioFile.tag = tag
            audioFile.commit()

            // 2. Atualizar registro correspondente no Banco de Dados Room
            val updatedSong = song.copy(
                title = newTitle,
                artist = newArtist,
                album = newAlbum,
                genre = newGenre ?: song.genre,
                year = newYear ?: song.year,
                trackNumber = newTrackNumber ?: song.trackNumber,
                composer = newComposer ?: song.composer,
                coverArtPath = updatedCoverPath,
                dateModified = System.currentTimeMillis()
            )

            songRepository.updateSong(updatedSong)

            Result.success(updatedSong)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
