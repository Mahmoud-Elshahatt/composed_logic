package com.shahtott.composed_logic.controllers

import com.shahtott.composed_logic.model.SourceItem
import com.shahtott.composed_logic.repository.ArticleRepository
import com.shahtott.composed_logic.state_store.HomeStateStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class HomeSourcesController(
    private val scope: CoroutineScope,
    private val stateStore: HomeStateStore,
    private val articleRepository: ArticleRepository,
) : SourcesController {
    override fun selectSource(source: SourceItem?) {
        scope.launch {
            stateStore.update {
                copy(
                    selectedSource = source,
                    articles = emptyList(),
                    isArticlesLoading = true,
                    currentPage = 1,
                    hasMorePages = true,
                    errorMessage = null,
                )
            }
            articleRepository.getArticlesBySource(source = source)
                .onSuccess(stateStore::updateArticles)
                .onFailure { error ->
                    stateStore.setArticlesError(error.message)
                }
        }
    }
}
