package com.watchly

import kotlinx.serialization.Serializable

@Serializable
data class MovieDetails(
    val id: Int,
    val title: String,
    val overview: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val rating: Double,
    val releaseDate: String,
    val runtime: Int?,
    val genres: List<String>,
    val originalLanguage: String,
    val status: String,
    val tagline: String,
    val budget: Long,
    val revenue: Long,
    val productionCompanies: List<String>
)
