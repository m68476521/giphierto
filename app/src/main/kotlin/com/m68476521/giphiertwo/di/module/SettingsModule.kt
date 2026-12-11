package com.m68476521.giphiertwo.di.module

import android.content.Context
import com.morozco.data.settings.DefaultSettingsRepository
import com.morozco.data.settings.SharedPreferencesSettingsStore
import com.morozco.domain.settings.SettingsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SettingsModule {
    @Provides
    @Singleton
    fun provideSettingsRepository(
        @ApplicationContext context: Context,
    ): SettingsRepository =
        DefaultSettingsRepository(
            SharedPreferencesSettingsStore(context.getSharedPreferences("settings", Context.MODE_PRIVATE)),
        )
}
