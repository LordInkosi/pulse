package com.musicplayer.premium.core.domain.model

enum class AudioFormat(val extension: String, val mimeType: String) {
    MP3("mp3", "audio/mpeg"),
    FLAC("flac", "audio/flac"),
    WAV("wav", "audio/wav"),
    AAC("aac", "audio/aac"),
    OGG("ogg", "audio/ogg"),
    M4A("m4a", "audio/mp4"),
    OPUS("opus", "audio/opus"),
    AIFF("aiff", "audio/aiff"),
    ALAC("alac", "audio/alac"),
    WMA("wma", "audio/x-ms-wma"),
    APE("ape", "audio/x-ape"),
    UNKNOWN("", "application/octet-stream");

    companion object {
        fun fromExtension(ext: String): AudioFormat =
            entries.firstOrNull { it.extension.equals(ext, ignoreCase = true) } ?: UNKNOWN

        fun fromMimeType(mime: String): AudioFormat =
            entries.firstOrNull { it.mimeType.equals(mime, ignoreCase = true) } ?: UNKNOWN
    }
}
