package com.shahtott.composed_logic.state_store

import androidx.compose.runtime.Immutable
import com.shahtott.composed_logic.model.ArticleItem
import com.shahtott.composed_logic.model.SourceItem

@Immutable
data class HomeUiState(
    // Sources
    val sources: List<SourceItem>,
    val selectedSource: SourceItem?,
    val isSourcesLoading: Boolean,

    // Articles
    val articles: List<ArticleItem>,
    val isArticlesLoading: Boolean,
    val isLoadingMore: Boolean,
    val currentPage: Int,
    val hasMorePages: Boolean,
    val errorMessage: String?,

    // Search
    val searchQuery: String,

    // Refresh
    val isRefreshing: Boolean,
) {
    val isSearching: Boolean get() = searchQuery.isNotBlank()
    val isEmpty: Boolean get() = !isArticlesLoading && errorMessage == null && articles.isEmpty()

    companion object {
        fun initial() = HomeUiState(
            sources = emptyList(),
            selectedSource = null,
            isSourcesLoading = false,
            articles = emptyList(),
            isArticlesLoading = false,
            isLoadingMore = false,
            currentPage = 1,
            hasMorePages = true,
            errorMessage = null,
            searchQuery = "",
            isRefreshing = false,
        )
    }
}
