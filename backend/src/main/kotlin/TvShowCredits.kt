package com.watchly

import kotlinx.serialization.Serializable

@Serializable
data class TvCastMember(
    val id: Int,
    val name: String,
    val character: String,
    val profileUrl: String?,
    val order: Int
)

@Serializable
data class TvCrewMember(
    val id: Int,
    val name: String,
    val job: String,
    val department: String,
    val profileUrl: String?
)

@Serializable
data class TvShowCredits(
    val tvShowId: Int,
    val cast: List<TvCastMember>,
    val crew: List<TvCrewMember>
)
