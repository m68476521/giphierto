package com.m68476521.giphiertwo.di.module

import com.morozco.domain.giftevents.CategoriesRepository
import com.morozco.domain.giftevents.HomeRepository
import com.morozco.domain.giftevents.SearchRepository
import com.morozco.domain.repository.LocalImageRepository
import com.morozco.domain.repository.RecentSearchRepository
import com.morozco.domain.settings.SettingsRepository
import com.morozco.presentation.category.domain.CategoryUseCase
import com.morozco.presentation.explore.domain.ExploreUseCase
import com.morozco.presentation.gifdetail.domain.GifDetailUseCase
import com.morozco.presentation.home.domain.HomeFeedUseCase
import com.morozco.presentation.saved.domain.SavedGifsUseCase
import com.morozco.presentation.searchhome.domain.SearchHomeUseCase
import com.morozco.presentation.searchresults.domain.SearchResultsUseCase
import com.morozco.presentation.settings.domain.SettingsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Use cases of the redesigned screens (design/redesign/REDESIGN_PLAN.md). */
@Module
@InstallIn(SingletonComponent::class)
class RedesignUseCaseModule {
    @Provides
    @Singleton
    fun provideHomeFeedUseCase(repository: HomeRepository): HomeFeedUseCase = HomeFeedUseCase(repository)

    @Provides
    @Singleton
    fun provideExploreUseCase(repository: CategoriesRepository): ExploreUseCase = ExploreUseCase(repository)

    @Provides
    @Singleton
    fun provideCategoryUseCase(repository: CategoriesRepository): CategoryUseCase = CategoryUseCase(repository)

    @Provides
    @Singleton
    fun provideSearchHomeUseCase(
        recentSearches: RecentSearchRepository,
        searchRepository: SearchRepository,
        homeFeed: HomeFeedUseCase,
        explore: ExploreUseCase,
    ): SearchHomeUseCase = SearchHomeUseCase(recentSearches, searchRepository, homeFeed, explore)

    @Provides
    @Singleton
    fun provideSearchResultsUseCase(
        repository: SearchRepository,
        recentSearches: RecentSearchRepository,
    ): SearchResultsUseCase = SearchResultsUseCase(repository, recentSearches)

    @Provides
    @Singleton
    fun provideSettingsUseCase(
        settingsRepository: SettingsRepository,
        recentSearches: RecentSearchRepository,
    ): SettingsUseCase = SettingsUseCase(settingsRepository, recentSearches)

    @Provides
    @Singleton
    fun provideSavedGifsUseCase(localImages: LocalImageRepository): SavedGifsUseCase = SavedGifsUseCase(localImages)

    @Provides
    @Singleton
    fun provideGifDetailUseCase(
        homeRepository: HomeRepository,
        searchRepository: SearchRepository,
        localImages: LocalImageRepository,
    ): GifDetailUseCase = GifDetailUseCase(homeRepository, searchRepository, localImages)
}
