package com.shahtott.composed_logic.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shahtott.composed_logic.controllers.ArticlesController
import com.shahtott.composed_logic.controllers.HomeControllers
import com.shahtott.composed_logic.controllers.RefreshController
import com.shahtott.composed_logic.controllers.SearchController
import com.shahtott.composed_logic.controllers.SourcesController
import com.shahtott.composed_logic.model.ArticleItem
import com.shahtott.composed_logic.model.SourceItem
import com.shahtott.composed_logic.state_store.HomeUiState
import com.shahtott.composed_logic.ui.theme.Composed_logicTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    controllers: HomeControllers,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Home") },
                actions = { TextButton(onClick = controllers::refresh) { Text("Refresh") } },
            )
        },
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding).fillMaxSize()) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = controllers::onQueryChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search articles") },
                singleLine = true,
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        TextButton(onClick = controllers::clearSearch) { Text("Clear") }
                    }
                },
            )
            SourcesRow(
                sources = state.sources,
                selected = state.selectedSource,
                onSelect = controllers::selectSource,
            )
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when {
                    state.isArticlesLoading -> CircularProgressIndicator()
                    state.errorMessage != null -> ErrorContent(state.errorMessage, controllers::retry)
                    state.isEmpty -> Text("No articles")
                    else -> ArticlesList(
                        articles = state.articles,
                        isLoadingMore = state.isLoadingMore,
                        hasMorePages = state.hasMorePages,
                        onLoadMore = controllers::loadMore,
                    )
                }
            }
        }
    }
}

@Composable
private fun SourcesRow(
    sources: List<SourceItem>,
    selected: SourceItem?,
    onSelect: (SourceItem?) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            FilterChip(selected = selected == null, onClick = { onSelect(null) }, label = { Text("All") })
        }
        items(sources, key = { it.id }) { source ->
            FilterChip(
                selected = source == selected,
                onClick = { onSelect(source) },
                label = { Text(source.name) },
            )
        }
    }
}

@Composable
private fun ArticlesList(
    articles: List<ArticleItem>,
    isLoadingMore: Boolean,
    hasMorePages: Boolean,
    onLoadMore: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(articles, key = { it.url }) { article -> ArticleCard(article) }
        if (hasMorePages) {
            item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (isLoadingMore) CircularProgressIndicator()
                    else TextButton(onClick = onLoadMore) { Text("Load more") }
                }
            }
        }
    }
}

@Composable
private fun ArticleCard(article: ArticleItem) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(article.title, style = MaterialTheme.typography.titleMedium)
            article.description?.let {
                Spacer(Modifier.height(4.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            article.source?.let {
                Spacer(Modifier.height(8.dp))
                Text(it.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(8.dp))
        Button(onClick = onRetry) { Text("Retry") }
    }
}

private val previewControllers = HomeControllers(
    sourcesController = object : SourcesController {
        override fun selectSource(source: SourceItem?) = Unit
    },
    articlesController = object : ArticlesController {
        override fun loadMore() = Unit
        override fun retry() = Unit
    },
    refreshController = object : RefreshController {
        override fun refresh() = Unit
    },
    searchController = object : SearchController {
        override fun onQueryChanged(query: String) = Unit
        override fun clearSearch() = Unit
    },
)

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    val sources = listOf(SourceItem("a", "Source A"), SourceItem("b", "Source B"))
    Composed_logicTheme {
        HomeScreen(
            state = HomeUiState.initial().copy(
                sources = sources,
                selectedSource = sources[0],
                articles = (1..3).map {
                    ArticleItem(url = "u$it", title = "Article #$it", description = "Short description", source = sources[0])
                },
            ),
            controllers = previewControllers,
        )
    }
}
