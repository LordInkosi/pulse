package com.musicplayer.premium.di

import android.content.Context
import com.musicplayer.premium.MusicPlayerApp
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideApplication(@ApplicationContext context: Context): MusicPlayerApp {
        return context as MusicPlayerApp
    }
}
