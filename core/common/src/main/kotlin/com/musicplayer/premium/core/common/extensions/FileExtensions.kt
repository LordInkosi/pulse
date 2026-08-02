package com.musicplayer.premium.core.common.extensions

val Long.formattedDuration: String
    get() {
        val totalSeconds = this / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%d:%02d".format(minutes, seconds)
        }
    }

val Long.formattedFileSize: String
    get() {
        val kb = this / 1024
        val mb = kb / 1024
        val gb = mb / 1024
        return when {
            gb > 0 -> "%.1f GB".format(gb.toFloat())
            mb > 0 -> "%d MB".format(mb)
            kb > 0 -> "%d KB".format(kb)
            else -> "%d B".format(this)
        }
    }
