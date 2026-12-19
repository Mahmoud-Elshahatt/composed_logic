package com.shahtott.composed_logic.controllers

import com.shahtott.composed_logic.repository.ArticleRepository
import com.shahtott.composed_logic.rules.SearchLogic
import com.shahtott.composed_logic.state_store.HomeStateStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HomeSearchController(
    private val scope: CoroutineScope,
    private val stateStore: HomeStateStore,
    private val articleRepository: ArticleRepository,
    private val searchLogic: SearchLogic = SearchLogic(),
) : SearchController {

    private var searchJob: Job? = null

    override fun onQueryChanged(query: String) {
        // Keep exactly what the user typed in the text field.
        stateStore.update { copy(searchQuery = query) }

        // Each keystroke cancels the pending search, so only the last one hits the repository.
        searchJob?.cancel()
        searchJob = scope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadArticles(query)
        }
    }

    override fun clearSearch() {
        searchJob?.cancel()
        stateStore.update { copy(searchQuery = "") }
        searchJob = scope.launch { loadArticles("") }
    }

    private suspend fun loadArticles(query: String) {
        val source = stateStore.state.value.selectedSource
        stateStore.update { copy(isArticlesLoading = true, currentPage = 1, errorMessage = null) }

        val result = if (searchLogic.canSearch(query)) {
            articleRepository.searchArticles(searchLogic.normalizeQuery(query), source)
        } else {
            articleRepository.getArticlesBySource(source)
        }

        result
            .onSuccess(stateStore::updateArticles)
            .onFailure { error -> stateStore.setArticlesError(error.message) }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
