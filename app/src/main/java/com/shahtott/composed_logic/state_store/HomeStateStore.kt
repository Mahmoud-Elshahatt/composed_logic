package com.shahtott.composed_logic.state_store

import com.shahtott.composed_logic.model.ArticleItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HomeStateStore {
    private val _state = MutableStateFlow(HomeUiState.initial())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()
    
    fun update(reducer: HomeUiState.() -> HomeUiState) {
        _state.update { current -> current.reducer() }
    }

    fun updateArticles(articles: List<ArticleItem>) = update {
        copy(
            articles = articles,
            isArticlesLoading = false,
            isRefreshing = false,
            errorMessage = null,
        )
    }

    fun setArticlesError(message: String?) = update {
        copy(
            isArticlesLoading = false,
            isLoadingMore = false,
            isRefreshing = false,
            errorMessage = message ?: "Something went wrong",
        )
    }
}