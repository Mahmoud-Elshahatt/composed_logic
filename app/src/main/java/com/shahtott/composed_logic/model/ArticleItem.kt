package com.shahtott.composed_logic.model

data class ArticleItem(
    val url: String,
    val title: String,
    val description: String? = null,
    val imageUrl: String? = null,
    val author: String? = null,
    val publishedAt: String? = null,
    val source: SourceItem? = null,
)
