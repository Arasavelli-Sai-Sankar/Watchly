package com.watchly

import kotlinx.serialization.Serializable
import org.bson.types.ObjectId

data class ContinueWatchingItem(
    val id: ObjectId = ObjectId(),
    val profileId: ObjectId,
    val tmdbId: Int,
    val mediaType: String,
    val title: String,
    val posterPath: String? = null,
    val positionSeconds: Long,
    val durationSeconds: Long,
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class UpdateProgressRequest(
    val tmdbId: Int,
    val mediaType: String,
    val title: String,
    val posterPath: String? = null,
    val positionSeconds: Long,
    val durationSeconds: Long
)

@Serializable
data class ContinueWatchingItemResponse(
    val id: String,
    val tmdbId: Int,
    val mediaType: String,
    val title: String,
    val posterPath: String? = null,
    val positionSeconds: Long,
    val durationSeconds: Long,
    val updatedAt: Long
)

@Serializable
data class ContinueWatchingResponse(
    val success: Boolean,
    val items: List<ContinueWatchingItemResponse>
)

@Serializable
data class ProgressActionResponse(
    val success: Boolean,
    val message: String
)
