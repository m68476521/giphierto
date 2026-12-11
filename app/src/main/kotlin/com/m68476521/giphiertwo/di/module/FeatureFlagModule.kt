package com.m68476521.giphiertwo.di.module

import android.content.Context
import com.m68476521.giphiertwo.BuildConfig
import com.morozco.data.featureflags.DefaultFeatureFlagRepository
import com.morozco.data.featureflags.SharedPreferencesFeatureFlagOverrideStore
import com.morozco.domain.featureflags.FeatureFlagRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FeatureFlagModule {
    @Provides
    @Singleton
    fun providesFeatureFlagRepository(
        @ApplicationContext context: Context,
    ): FeatureFlagRepository =
        DefaultFeatureFlagRepository(
            // Release builds always ship FeatureFlag.defaultEnabled; only debug builds can be toggled.
            overridesAllowed = BuildConfig.DEBUG,
            store =
                SharedPreferencesFeatureFlagOverrideStore(
                    context.getSharedPreferences("feature_flag_overrides", Context.MODE_PRIVATE),
                ),
        )
}
