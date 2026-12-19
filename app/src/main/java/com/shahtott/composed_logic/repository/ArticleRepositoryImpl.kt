package com.shahtott.composed_logic.repository

import com.shahtott.composed_logic.model.ArticleItem
import com.shahtott.composed_logic.model.SourceItem
import kotlinx.coroutines.delay

class ArticleRepositoryImpl : ArticleRepository {

    override suspend fun getArticlesBySource(source: SourceItem?): Result<List<ArticleItem>> {
        delay(500) // simulate network
        val picked = source?.let(::listOf) ?: sources
        return Result.success(
            picked.flatMap { src ->
                (1..5).map { i ->
                    ArticleItem(
                        url = "https://example.com/${src.id}/$i",
                        title = "${src.name} article #$i",
                        description = "Dummy description for article $i from ${src.name}.",
                        source = src,
                    )
                }
            }
        )
    }

    override suspend fun searchArticles(query: String, source: SourceItem?): Result<List<ArticleItem>> =
        getArticlesBySource(source).map { articles ->
            articles.filter { article ->
                article.title.contains(query, ignoreCase = true) ||
                    article.description?.contains(query, ignoreCase = true) == true
            }
        }

    companion object {
        val sources = listOf(
            SourceItem(id = "source-a", name = "Source A"),
            SourceItem(id = "source-b", name = "Source B"),
            SourceItem(id = "source-c", name = "Source C"),
        )
    }
}
