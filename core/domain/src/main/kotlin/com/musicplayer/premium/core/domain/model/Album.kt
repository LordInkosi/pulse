package com.musicplayer.premium.core.domain.model

data class Album(
    val id: Long,
    val title: String,
    val artist: String,
    val year: Int? = null,
    val songCount: Int = 0,
    val durationMs: Long = 0L,
    val coverArtPath: String? = null
)
