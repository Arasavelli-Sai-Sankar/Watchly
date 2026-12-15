package com.watchly

import kotlinx.serialization.Serializable

@Serializable
data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val rating: Double,
    val releaseDate: String,
    val originalLanguage: String
)

@Serializable
data class MovieListResponse(
    val page: Int,
    val totalPages: Int,
    val totalResults: Int,
    val results: List<Movie>
)
