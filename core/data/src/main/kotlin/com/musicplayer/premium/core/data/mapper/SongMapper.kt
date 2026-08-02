package com.musicplayer.premium.core.data.mapper

import com.musicplayer.premium.core.data.local.entity.PlayHistoryEntity
import com.musicplayer.premium.core.data.local.entity.SongEntity
import com.musicplayer.premium.core.domain.model.AudioFormat
import com.musicplayer.premium.core.domain.model.Song

fun SongEntity.toDomainModel(): Song = Song(
    id = id,
    title = title,
    artist = artist,
    album = album,
    albumId = albumId,
    albumArtist = albumArtist,
    trackNumber = trackNumber,
    discNumber = discNumber,
    durationMs = durationMs,
    genre = genre,
    year = year,
    composer = composer,
    comment = comment,
    lyrics = lyrics,
    bpm = bpm,
    copyright = copyright,
    format = AudioFormat.fromExtension(format),
    bitrate = bitrate,
    sampleRate = sampleRate,
    filePath = filePath,
    fileSize = fileSize,
    dateAdded = dateAdded,
    dateModified = dateModified,
    playCount = playCount,
    lastPlayed = lastPlayed,
    isFavorite = isFavorite,
    coverArtPath = coverArtPath
)

fun Song.toEntity(): SongEntity = SongEntity(
    id = id,
    title = title,
    artist = artist,
    album = album,
    albumId = albumId,
    albumArtist = albumArtist,
    trackNumber = trackNumber,
    discNumber = discNumber,
    durationMs = durationMs,
    genre = genre,
    year = year,
    composer = composer,
    comment = comment,
    lyrics = lyrics,
    bpm = bpm,
    copyright = copyright,
    format = format.extension,
    bitrate = bitrate,
    sampleRate = sampleRate,
    filePath = filePath,
    fileSize = fileSize,
    dateAdded = dateAdded,
    dateModified = dateModified,
    playCount = playCount,
    lastPlayed = lastPlayed,
    isFavorite = isFavorite,
    coverArtPath = coverArtPath
)

fun List<SongEntity>.toDomainModels(): List<Song> = map { it.toDomainModel() }
