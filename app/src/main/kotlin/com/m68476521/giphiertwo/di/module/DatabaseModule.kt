package com.m68476521.giphiertwo.di.module

import android.content.Context
import androidx.room.Room
import com.morozco.data.local.AppDatabase
import com.morozco.data.local.ImageDao
import com.morozco.data.local.LocalImageRepositoryImpl
import com.morozco.data.local.LocalRecentSearchRepository
import com.morozco.data.local.RecentSearchDao
import com.morozco.domain.repository.LocalImageRepository
import com.morozco.domain.repository.RecentSearchRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext appContext: Context,
    ): AppDatabase =
        Room
            .databaseBuilder(
                appContext,
                AppDatabase::class.java,
                "images.db",
            ).addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
            .build()

    @Provides
    fun provideImageDao(appDatabase: AppDatabase): ImageDao = appDatabase.imageDao()

    @Provides
    @Singleton
    fun provideLocalImageRepository(imageDao: ImageDao): LocalImageRepository = LocalImageRepositoryImpl(imageDao)

    @Provides
    fun provideRecentSearchDao(appDatabase: AppDatabase): RecentSearchDao = appDatabase.recentSearchDao()

    @Provides
    @Singleton
    fun provideRecentSearchRepository(dao: RecentSearchDao): RecentSearchRepository = LocalRecentSearchRepository(dao)
}
