package com.example.lab1.store.inMemory

import com.example.lab1.domain.model.starwars.StarWarsData
import com.example.lab1.store.StarWarsCache

object InMemoryCache {

    var starWarsCache = StarWarsCache(types = mapOf())
        private set

    fun save(cache: StarWarsCache) {
        starWarsCache = starWarsCache.copy(types = cache.types)
    }

    fun savePage(type: Int, page: Int, data: List<StarWarsData>) {
        val typesMap = mapOf(type to mapOf(page to data))

        if (!starWarsCache.types.containsKey(type)) {
            starWarsCache = starWarsCache.copy(types = starWarsCache.types + typesMap)
            return
        }

        val pages = starWarsCache.types.getValue(type)
        val pagesMap = pages + mapOf(page to data)
        starWarsCache = starWarsCache.copy(types = starWarsCache.types + mapOf(type to pagesMap))
    }

    fun getPage(type: Int, page: Int): List<StarWarsData>? {
        return starWarsCache.types[type]?.get(page)
    }
}
