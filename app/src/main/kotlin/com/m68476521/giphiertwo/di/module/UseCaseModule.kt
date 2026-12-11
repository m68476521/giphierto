package com.m68476521.giphiertwo.di.module

import com.morozco.domain.giftevents.CategoriesRepository
import com.morozco.domain.giftevents.GiftRepositoryInterface
import com.morozco.domain.giftevents.GiftUseCase
import com.morozco.domain.giftevents.HomeRepository
import com.morozco.domain.giftevents.SearchRepository
import com.morozco.domain.repository.LocalImageRepository
import com.morozco.domain.repository.RecentSearchRepository
import com.morozco.domain.repository.SaveImageUseCase
import com.morozco.presentation.categories.domain.CategoriesUseCase
import com.morozco.presentation.category.domain.CategoryUseCase
import com.morozco.presentation.dashboard.domain.HomeUseCase
import com.morozco.presentation.explore.domain.ExploreUseCase
import com.morozco.presentation.home.domain.HomeFeedUseCase
import com.morozco.presentation.search.domain.SearchUseCase
import com.morozco.presentation.searchhome.domain.SearchHomeUseCase
import com.morozco.presentation.searchresults.domain.SearchResultsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class UseCaseModule {
    @Provides
    @Singleton
    fun provideGiftUserCase(repository: GiftRepositoryInterface): GiftUseCase = GiftUseCase(repository)

    @Provides
    @Singleton
    fun provideHomeUseCase(repository: HomeRepository): HomeUseCase = HomeUseCase(repository)

    @Provides
    @Singleton
    fun provideHomeFeedUseCase(repository: HomeRepository): HomeFeedUseCase = HomeFeedUseCase(repository)

    @Provides
    @Singleton
    fun provideSearchUseCase(repository: SearchRepository): SearchUseCase = SearchUseCase(repository)

    @Provides
    @Singleton
    fun provideCategoriesUseCase(repository: CategoriesRepository): CategoriesUseCase = CategoriesUseCase(repository)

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
    fun provideSaveImageUseCase(repository: LocalImageRepository): SaveImageUseCase = SaveImageUseCase(repository)
}
