package com.musicplayer.premium.core.domain.extensions

import com.musicplayer.premium.core.domain.model.AudioFormat
import java.io.File

val File.audioFormat: AudioFormat
    get() = AudioFormat.fromExtension(extension)

fun File.isAudioFile(): Boolean = audioFormat != AudioFormat.UNKNOWN
