package com.shahtott.composed_logic.rules

class SearchLogic {
    fun normalizeQuery(query: String): String {
        return query.trim()
    }

    fun canSearch(query: String): Boolean {
        return normalizeQuery(query).isNotBlank()
    }
}