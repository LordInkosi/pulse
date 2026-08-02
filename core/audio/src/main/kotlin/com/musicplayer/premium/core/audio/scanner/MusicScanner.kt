package com.musicplayer.premium.core.audio.scanner

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import com.musicplayer.premium.core.domain.model.AudioFormat
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.core.domain.repository.SongRepository
import com.musicplayer.premium.core.metadata.MetadataReader
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

data class ScanProgress(
    val scannedCount: Int = 0,
    val currentTrackTitle: String = "",
    val isFinished: Boolean = false
)

@Singleton
class MusicScanner @Inject constructor(
    @ApplicationContext private val context: Context,
    private val contentResolver: ContentResolver,
    private val songRepository: SongRepository,
    private val metadataReader: MetadataReader
) {

    private val supportedExtensions = setOf(
        "mp3", "flac", "wav", "ogg", "m4a", "aac", "opus", "aiff", "alac", "wma", "ape"
    )

    fun scanMusic(customFolders: List<String> = emptyList()): Flow<ScanProgress> = flow {
        emit(ScanProgress(scannedCount = 0, currentTrackTitle = "Iniciando verificação...", isFinished = false))

        val songEntities = mutableListOf<Song>()
        val scannedFilePaths = mutableSetOf<String>()
        var count = 0

        // Helper para processamento em lote
        suspend fun processAndStoreBatch(song: Song) {
            songEntities.add(song)
            scannedFilePaths.add(song.filePath)
            
        // Inserção em lote a cada 50 itens
        if (songEntities.size >= 50) {
            songRepository.insertSongs(songEntities)
            count += songEntities.size
            emit(ScanProgress(scannedCount = count, currentTrackTitle = "Processando...", isFinished = false))
            songEntities.clear()
        }
    }

    // Finalizar lote restante
    suspend fun flushBatch() {
        if (songEntities.isNotEmpty()) {
            songRepository.insertSongs(songEntities)
            count += songEntities.size
            emit(ScanProgress(scannedCount = count, currentTrackTitle = "Concluindo...", isFinished = false))
            songEntities.clear()
        }
    }


        // 1. Escanear via MediaStore (Primário)
        val mediaStoreUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.DATE_MODIFIED,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.YEAR,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.COMPOSER
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= 10000"

        try {
            val cursor = contentResolver.query(mediaStoreUri, projection, selection, null, null)
            cursor?.use { c ->
                val idIdx = c.getColumnIndex(MediaStore.Audio.Media._ID)
                val titleIdx = c.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val artistIdx = c.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                val albumIdx = c.getColumnIndex(MediaStore.Audio.Media.ALBUM)
                val albumIdIdx = c.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID)
                val durationIdx = c.getColumnIndex(MediaStore.Audio.Media.DURATION)
                val dataIdx = c.getColumnIndex(MediaStore.Audio.Media.DATA)
                val dateAddedIdx = c.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
                val dateModifiedIdx = c.getColumnIndex(MediaStore.Audio.Media.DATE_MODIFIED)
                val sizeIdx = c.getColumnIndex(MediaStore.Audio.Media.SIZE)
                val yearIdx = c.getColumnIndex(MediaStore.Audio.Media.YEAR)
                val trackIdx = c.getColumnIndex(MediaStore.Audio.Media.TRACK)
                val composerIdx = c.getColumnIndex(MediaStore.Audio.Media.COMPOSER)

                while (c.moveToNext()) {
                    val filePath = if (dataIdx >= 0) c.getString(dataIdx) else null
                    if (filePath.isNullOrBlank()) continue

                    val file = File(filePath)
                    if (!file.exists()) continue

                    val ext = file.extension.lowercase()
                    if (ext !in supportedExtensions) continue

                    val title = if (titleIdx >= 0) c.getString(titleIdx) ?: file.nameWithoutExtension else file.nameWithoutExtension
                    val artist = if (artistIdx >= 0) c.getString(artistIdx) ?: "Artista Desconhecido" else "Artista Desconhecido"
                    val album = if (albumIdx >= 0) c.getString(albumIdx) ?: "Álbum Desconhecido" else "Álbum Desconhecido"
                    val albumId = if (albumIdIdx >= 0) c.getLong(albumIdIdx) else 0L
                    val durationMs = if (durationIdx >= 0) c.getLong(durationIdx) else 0L
                    val dateAdded = if (dateAddedIdx >= 0) c.getLong(dateAddedIdx) else System.currentTimeMillis()
                    val dateModified = if (dateModifiedIdx >= 0) c.getLong(dateModifiedIdx) else System.currentTimeMillis()
                    val fileSize = if (sizeIdx >= 0) c.getLong(sizeIdx) else file.length()
                    val year = if (yearIdx >= 0) c.getInt(yearIdx).takeIf { it > 0 } else null
                    val rawTrack = if (trackIdx >= 0) c.getInt(trackIdx) else 0
                    val trackNumber = if (rawTrack > 0) rawTrack else 0
                    val composer = if (composerIdx >= 0) c.getString(composerIdx) else null

                    var coverArtUri = if (albumId > 0) {
                        ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), albumId).toString()
                    } else null

                    // Extrair metadados e imagem embutida via MetadataReader se necessário
                    val meta = metadataReader.readMetadata(file)
                    if (coverArtUri == null) {
                        coverArtUri = meta.coverArtPath
                    }

                    val finalTitle = if (title.isBlank() || title == "<unknown>") meta.title ?: file.nameWithoutExtension else title
                    val finalArtist = if (artist.isBlank() || artist == "<unknown>") meta.artist ?: "Artista Desconhecido" else artist
                    val finalAlbum = if (album.isBlank() || album == "<unknown>") meta.album ?: "Álbum Desconhecido" else album

                    val song = Song(
                        id = if (idIdx >= 0) c.getLong(idIdx) else 0L,
                        title = finalTitle,
                        artist = finalArtist,
                        album = finalAlbum,
                        albumId = albumId,
                        durationMs = if (durationMs > 0L) durationMs else (meta.durationMs ?: 0L),
                        filePath = filePath,
                        fileSize = fileSize,
                        dateAdded = dateAdded,
                        dateModified = dateModified,
                        year = year ?: meta.year,
                        trackNumber = if (trackNumber > 0) trackNumber else (meta.trackNumber ?: 0),
                        composer = composer ?: meta.composer,
                        genre = meta.genre,
                        format = AudioFormat.fromExtension(ext),
                        coverArtPath = coverArtUri
                    )

                    processAndStoreBatch(song)
                }
            }
        } catch (e: Exception) {
            // MediaStore query error fallback
        }
        flushBatch()                
        
        // 2. Escanear Diretórios Internos/SD Card (Secundário/Complementar)
        val directoriesToScan = listOfNotNull(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PODCASTS),
            File("/storage/emulated/0/Audio")
        )

        for (dir in directoriesToScan) {
            if (dir.exists() && dir.isDirectory) {
                dir.walkTopDown()
                    .maxDepth(6)
                    .filter { file ->
                        file.isFile &&
                        file.extension.lowercase() in supportedExtensions &&
                        file.length() > 50_000L &&
                        file.absolutePath !in scannedFilePaths
                    }
                    .forEach { file ->
                        val meta = metadataReader.readMetadata(file)
                        val title = meta.title ?: file.nameWithoutExtension
                        val artist = meta.artist ?: "Artista Desconhecido"
                        val album = meta.album ?: "Álbum Desconhecido"

                        val song = Song(
                            id = 0L,
                            title = title,
                            artist = artist,
                            album = album,
                            durationMs = meta.durationMs ?: 0L,
                            filePath = file.absolutePath,
                            fileSize = file.length(),
                            dateAdded = System.currentTimeMillis(),
                            dateModified = file.lastModified(),
                            year = meta.year,
                            trackNumber = meta.trackNumber ?: 0,
                            composer = meta.composer,
                            genre = meta.genre,
                            format = AudioFormat.fromExtension(file.extension),
                            coverArtPath = meta.coverArtPath
                        )

                        processAndStoreBatch(song)
                    }
            }
        }
        flushBatch()
        
        // 3. Escanear pastas personalizadas selecionadas pelo usuário

        val customFolderPaths = customFolders
        for (folderPath in customFolderPaths) {
            val folder = File(folderPath)
            if (folder.exists() && folder.isDirectory) {
                emit(ScanProgress(scannedCount = count, currentTrackTitle = "Escaneando pasta: ${folder.name}", isFinished = false))
                folder.walkTopDown()
                    .maxDepth(4)
                    .filter { file ->
                        file.isFile &&
                        file.extension.lowercase() in supportedExtensions &&
                        file.length() > 50_000L &&
                        file.absolutePath !in scannedFilePaths
                    }
                    .forEach { file ->
                        val meta = metadataReader.readMetadata(file)
                        val title = meta.title ?: file.nameWithoutExtension
                        val artist = meta.artist ?: "Artista Desconhecido"
                        val album = meta.album ?: "Álbum Desconhecido"

                        val song = Song(
                            id = 0L,
                            title = title,
                            artist = artist,
                            album = album,
                            durationMs = meta.durationMs ?: 0L,
                            filePath = file.absolutePath,
                            fileSize = file.length(),
                            dateAdded = System.currentTimeMillis(),
                            dateModified = file.lastModified(),
                            year = meta.year,
                            trackNumber = meta.trackNumber ?: 0,
                            composer = meta.composer,
                            genre = meta.genre,
                            format = AudioFormat.fromExtension(file.extension),
                            coverArtPath = meta.coverArtPath
                        )

                        processAndStoreBatch(song)
                    }
            }
        }

        emit(ScanProgress(scannedCount = count, currentTrackTitle = "Concluído", isFinished = true))
    }.flowOn(Dispatchers.IO)
}
