package com.shahtott.composed_logic.di

import com.shahtott.composed_logic.controllers.ArticlesController
import com.shahtott.composed_logic.controllers.DummyArticlesController
import com.shahtott.composed_logic.controllers.DummyRefreshController
import com.shahtott.composed_logic.controllers.HomeControllers
import com.shahtott.composed_logic.controllers.HomeSearchController
import com.shahtott.composed_logic.controllers.HomeSourcesController
import com.shahtott.composed_logic.controllers.RefreshController
import com.shahtott.composed_logic.controllers.SearchController
import com.shahtott.composed_logic.controllers.SourcesController
import com.shahtott.composed_logic.repository.ArticleRepository
import com.shahtott.composed_logic.rules.SearchLogic
import com.shahtott.composed_logic.state_store.HomeStateStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.ViewModelLifecycle
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Qualifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/** Marks the CoroutineScope that lives exactly as long as the ViewModel. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ViewModelCoroutineScope

/**
 * Everything here is created once per ViewModel instance and dropped when it is cleared,
 * so all controllers of one screen share the same [HomeStateStore] and coroutine scope.
 */
@Module
@InstallIn(ViewModelComponent::class)
object HomeViewModelModule {

    @Provides
    @ViewModelScoped
    @ViewModelCoroutineScope
    fun provideViewModelScope(lifecycle: ViewModelLifecycle): CoroutineScope {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        lifecycle.addOnClearedListener { scope.cancel() }
        return scope
    }

    @Provides
    @ViewModelScoped
    fun provideHomeStateStore(): HomeStateStore = HomeStateStore()

    @Provides
    fun provideSearchLogic(): SearchLogic = SearchLogic()

    @Provides
    @ViewModelScoped
    fun provideSourcesController(
        @ViewModelCoroutineScope scope: CoroutineScope,
        stateStore: HomeStateStore,
        articleRepository: ArticleRepository,
    ): SourcesController = HomeSourcesController(scope, stateStore, articleRepository)

    @Provides
    @ViewModelScoped
    fun provideSearchController(
        @ViewModelCoroutineScope scope: CoroutineScope,
        stateStore: HomeStateStore,
        articleRepository: ArticleRepository,
        searchLogic: SearchLogic,
    ): SearchController = HomeSearchController(scope, stateStore, articleRepository, searchLogic)

    @Provides
    @ViewModelScoped
    fun provideArticlesController(): ArticlesController = DummyArticlesController()

    @Provides
    @ViewModelScoped
    fun provideRefreshController(): RefreshController = DummyRefreshController()

    @Provides
    @ViewModelScoped
    fun provideHomeControllers(
        sourcesController: SourcesController,
        articlesController: ArticlesController,
        refreshController: RefreshController,
        searchController: SearchController,
    ): HomeControllers = HomeControllers(
        sourcesController = sourcesController,
        articlesController = articlesController,
        refreshController = refreshController,
        searchController = searchController,
    )
}
