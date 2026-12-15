package com.watchly

import kotlinx.serialization.Serializable

@Serializable
data class TvShow(
    val id: Int,
    val name: String,
    val overview: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val rating: Double,
    val firstAirDate: String,
    val originalLanguage: String
)

@Serializable
data class TvShowListResponse(
    val page: Int,
    val totalPages: Int,
    val totalResults: Int,
    val results: List<TvShow>
)
