package com.musicplayer.premium.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object MediaModule {
    // Bindings for MusicPlayer interface, Media3 ExoPlayer, and playback service
    // will be added here in Phase 2 when the media engine is implemented.
}
