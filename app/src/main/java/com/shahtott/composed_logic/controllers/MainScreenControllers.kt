package com.shahtott.composed_logic.controllers

import com.shahtott.composed_logic.model.SourceItem

interface SourcesController {
    fun selectSource(source: SourceItem?)
}

interface ArticlesController {
    fun loadMore()
    fun retry()
}

interface SearchController {
    fun onQueryChanged(query: String)
    fun clearSearch()
}

interface RefreshController {
    fun refresh()
}