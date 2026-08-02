package com.musicplayer.premium.core.backup.engine

import android.content.Context
import com.musicplayer.premium.core.backup.model.BackupData
import com.musicplayer.premium.core.backup.model.BackupPlaylist
import com.musicplayer.premium.core.backup.model.BackupSong
import com.musicplayer.premium.core.backup.util.CryptoZipUtils
import com.musicplayer.premium.core.domain.repository.PlaylistRepository
import com.musicplayer.premium.core.domain.repository.SongRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val playlistRepository: PlaylistRepository,
    private val songRepository: SongRepository
) {

    private val jsonFormatter = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
    }

    suspend fun exportBackup(outputStream: OutputStream, password: String? = null): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val allSongs = songRepository.getAllSongs().first()
            val playlists = playlistRepository.getAllPlaylists().first()

            val backupPlaylists = playlists.map { playlist ->
                val songIds = playlistRepository.getSongsForPlaylist(playlist.id).first()
                val songMap = allSongs.associateBy { it.id }
                val songPaths = songIds.mapNotNull { songMap[it]?.filePath }
                BackupPlaylist(
                    id = playlist.id,
                    name = playlist.name,
                    description = playlist.description,
                    isSmart = playlist.isSmart,
                    songPaths = songPaths,
                    dateCreated = playlist.dateCreated,
                    dateModified = playlist.dateModified
                )
            }

            val backupSongs = allSongs.map { song ->
                BackupSong(
                    filePath = song.filePath,
                    title = song.title,
                    artist = song.artist,
                    album = song.album,
                    genre = song.genre,
                    year = song.year,
                    isFavorite = song.isFavorite,
                    playCount = song.playCount
                )
            }

            val favoritePaths = allSongs.filter { it.isFavorite }.map { it.filePath }

            val backupData = BackupData(
                version = 1,
                timestamp = System.currentTimeMillis(),
                appVersion = "1.0.0",
                playlists = backupPlaylists,
                songs = backupSongs,
                favoriteSongPaths = favoritePaths
            )

            val jsonContent = jsonFormatter.encodeToString(backupData)

            val coverFiles = mutableMapOf<String, ByteArray>()
            val coversDir = File(context.cacheDir, "covers")
            if (coversDir.exists() && coversDir.isDirectory) {
                coversDir.listFiles()?.forEach { file ->
                    if (file.isFile && file.length() < 2_000_000L) {
                        coverFiles[file.name] = file.readBytes()
                    }
                }
            }

            val zippedBytes = CryptoZipUtils.zipBytes(jsonContent, coverFiles)
            val encryptedBytes = CryptoZipUtils.encrypt(zippedBytes, password)

            outputStream.use {
                it.write(encryptedBytes)
                it.flush()
            }

            Result.success(backupPlaylists.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importBackup(inputStream: InputStream, password: String? = null): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val encryptedBytes = inputStream.use { it.readBytes() }
            if (encryptedBytes.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("Arquivo de backup vazio."))
            }

            val zipBytes = CryptoZipUtils.decrypt(encryptedBytes, password)

            val (jsonContent, coverFiles) = CryptoZipUtils.unzipBytes(zipBytes)
            if (jsonContent.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("Backup inválido ou senha incorreta."))
            }

            val coversDir = File(context.cacheDir, "covers").apply { if (!exists()) mkdirs() }
            coverFiles.forEach { (fileName, bytes) ->
                val file = File(coversDir, fileName)
                if (!file.exists()) {
                    file.writeBytes(bytes)
                }
            }

            val backupData = jsonFormatter.decodeFromString<BackupData>(jsonContent)
            val allSongs = songRepository.getAllSongs().first()
            val songPathToIdMap = allSongs.associateBy({ it.filePath }, { it.id })

            backupData.favoriteSongPaths.forEach { path ->
                val songId = songPathToIdMap[path]
                if (songId != null) {
                    songRepository.updateFavorite(songId, true)
                }
            }

            var restoredPlaylists = 0
            backupData.playlists.forEach { backupPlaylist ->
                val newPlaylistId = playlistRepository.createPlaylist(backupPlaylist.name, backupPlaylist.description)
                backupPlaylist.songPaths.forEachIndexed { index, path ->
                    val songId = songPathToIdMap[path]
                    if (songId != null) {
                        playlistRepository.addSongToPlaylist(newPlaylistId, songId, index)
                    }
                }
                restoredPlaylists++
            }

            Result.success(restoredPlaylists)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
