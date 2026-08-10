package com.musicplayer.premium.core.data.di

import android.content.Context
import androidx.room.Room
import com.musicplayer.premium.core.common.util.Constants
import com.musicplayer.premium.core.data.local.MIGRATION_1_2
import com.musicplayer.premium.core.data.local.MIGRATION_2_3
import com.musicplayer.premium.core.data.local.MusicPlayerDatabase
import com.musicplayer.premium.core.data.local.dao.*
import com.musicplayer.premium.core.data.repository.*
import com.musicplayer.premium.core.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindSongRepository(impl: SongRepositoryImpl): SongRepository

    @Binds
    @Singleton
    abstract fun bindAlbumRepository(impl: AlbumRepositoryImpl): AlbumRepository

    @Binds
    @Singleton
    abstract fun bindGenreRepository(impl: GenreRepositoryImpl): GenreRepository

    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(impl: PlaylistRepositoryImpl): PlaylistRepository

    @Binds
    @Singleton
    abstract fun bindArtistRepository(impl: ArtistRepositoryImpl): ArtistRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MusicPlayerDatabase {
        return Room.databaseBuilder(
            context,
            MusicPlayerDatabase::class.java,
            Constants.DATABASE_NAME
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideSongDao(database: MusicPlayerDatabase): SongDao = database.songDao()

    @Provides
    fun provideAlbumDao(database: MusicPlayerDatabase): AlbumDao = database.albumDao()

    @Provides
    fun providePlaylistDao(database: MusicPlayerDatabase): PlaylistDao = database.playlistDao()

    @Provides
    fun providePlayHistoryDao(database: MusicPlayerDatabase): PlayHistoryDao = database.playHistoryDao()
}
