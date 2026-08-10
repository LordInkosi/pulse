package com.musicplayer.premium.core.domain.model

data class Playlist(
    val id: Long,
    val name: String,
    val description: String? = null,
    val coverArtPath: String? = null,
    val isSmart: Boolean = false,
    val smartRules: SmartPlaylistRule? = null,
    val songCount: Int = 0,
    val durationMs: Long = 0L,
    val dateCreated: Long = 0L,
    val dateModified: Long = 0L,
    val isFavorite: Boolean = false,
    val favoriteType: FavoriteType? = null
)

enum class FavoriteType { MANUAL, AUTOMATIC }

data class SmartPlaylistRule(
    val field: RuleField,
    val operator: RuleOperator,
    val value: String
)

enum class RuleField { TITLE, ARTIST, ALBUM, GENRE, YEAR, PLAY_COUNT, FAVORITE, DATE_ADDED, BPM }
enum class RuleOperator { EQUALS, NOT_EQUALS, CONTAINS, GREATER_THAN, LESS_THAN, BETWEEN, IS }
