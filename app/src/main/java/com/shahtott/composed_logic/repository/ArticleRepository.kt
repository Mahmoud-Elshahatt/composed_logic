package com.shahtott.composed_logic.repository

import com.shahtott.composed_logic.model.ArticleItem
import com.shahtott.composed_logic.model.SourceItem

interface ArticleRepository {
    suspend fun getArticlesBySource(source: SourceItem?): Result<List<ArticleItem>>

    suspend fun searchArticles(query: String, source: SourceItem?): Result<List<ArticleItem>>
}
