package com.shahtott.composed_logic.model

data class SourceItem(
    val id: String,
    val name: String,
    val description: String? = null,
    val url: String? = null,
    val category: String? = null,
    val language: String? = null,
    val country: String? = null,
)
