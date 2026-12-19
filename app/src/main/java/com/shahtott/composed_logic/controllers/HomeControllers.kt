package com.shahtott.composed_logic.controllers

class HomeControllers(
    sourcesController: SourcesController,
    articlesController: ArticlesController,
    refreshController: RefreshController,
    searchController: SearchController,
) : SourcesController by sourcesController,
    ArticlesController by articlesController,
    RefreshController by refreshController,
    SearchController by searchController
