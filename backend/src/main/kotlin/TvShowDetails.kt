package com.watchly

import kotlinx.serialization.Serializable

@Serializable
data class TvShowDetails(
    val id: Int,
    val name: String,
    val overview: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val rating: Double,
    val firstAirDate: String,
    val lastAirDate: String,
    val numberOfSeasons: Int,
    val numberOfEpisodes: Int,
    val episodeRuntime: List<Int>,
    val genres: List<String>,
    val originalLanguage: String,
    val status: String,
    val tagline: String,
    val networks: List<String>,
    val productionCompanies: List<String>,
    val inProduction: Boolean
)
