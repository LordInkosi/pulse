package com.musicplayer.premium.core.data.mapper

import com.musicplayer.premium.core.data.local.entity.AlbumEntity
import com.musicplayer.premium.core.domain.model.Album

fun AlbumEntity.toDomainModel(): Album = Album(
    id = id,
    title = title,
    artist = artist,
    year = year,
    songCount = songCount,
    durationMs = durationMs,
    coverArtPath = coverArtPath
)

fun Album.toEntity(): AlbumEntity = AlbumEntity(
    id = id,
    title = title,
    artist = artist,
    year = year,
    songCount = songCount,
    durationMs = durationMs,
    coverArtPath = coverArtPath
)

fun List<AlbumEntity>.toDomainModels(): List<Album> = map { it.toDomainModel() }
