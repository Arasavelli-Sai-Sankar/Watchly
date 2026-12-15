package com.watchly

import kotlinx.serialization.Serializable

@Serializable
data class CastMember(
    val id: Int,
    val name: String,
    val character: String,
    val profileUrl: String?,
    val order: Int
)

@Serializable
data class CrewMember(
    val id: Int,
    val name: String,
    val job: String,
    val department: String,
    val profileUrl: String?
)

@Serializable
data class MovieCredits(
    val movieId: Int,
    val cast: List<CastMember>,
    val crew: List<CrewMember>
)
