package com.musicplayer.premium.navigation

import kotlinx.serialization.Serializable

@Serializable data object Home
@Serializable data class Library(val filter: String = "ALL")
@Serializable data class PlaylistDetail(val playlistId: Long)
@Serializable data object Search
@Serializable data object Tools
@Serializable data object Settings
@Serializable data object Player
@Serializable data object Equalizer
@Serializable data object TagEditor
