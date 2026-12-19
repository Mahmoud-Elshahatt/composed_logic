package com.shahtott.composed_logic.controllers

class DummyArticlesController : ArticlesController {
    override fun loadMore() = Unit
    override fun retry() = Unit
}

class DummyRefreshController : RefreshController {
    override fun refresh() = Unit
}
