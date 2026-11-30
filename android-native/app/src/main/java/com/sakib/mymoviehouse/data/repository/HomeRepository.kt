package com.sakib.mymoviehouse.data.repository

import com.sakib.mymoviehouse.data.model.Meta
import com.sakib.mymoviehouse.data.remote.StremioApi

class HomeRepository(private val api: StremioApi = StremioApi.create()) {

    /** Fetch home; flatten catalog rows into a movie list. */
    suspend fun fetchMovies(): List<Meta> {
        val home = api.getHome()
        val fromRows = home.rows.flatMap { it.items }
        return if (fromRows.isNotEmpty()) fromRows else home.catalogs.flatMap { it.items }
    }

    suspend fun fetchHome() = api.getHome()
}
