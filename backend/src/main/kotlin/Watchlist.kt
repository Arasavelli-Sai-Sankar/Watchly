package com.watchly

import kotlinx.serialization.Serializable
import org.bson.types.ObjectId

data class WatchlistItem(
    val id: ObjectId = ObjectId(),
    val profileId: ObjectId,
    val tmdbId: Int,
    val mediaType: String,
    val title: String,
    val posterPath: String? = null,
    val addedAt: Long = System.currentTimeMillis()
)

@Serializable
data class AddWatchlistRequest(
    val tmdbId: Int,
    val mediaType: String,
    val title: String,
    val posterPath: String? = null
)

@Serializable
data class WatchlistItemResponse(
    val id: String,
    val tmdbId: Int,
    val mediaType: String,
    val title: String,
    val posterPath: String? = null,
    val addedAt: Long
)

@Serializable
data class WatchlistResponse(
    val success: Boolean,
    val items: List<WatchlistItemResponse>
)

@Serializable
data class WatchlistActionResponse(
    val success: Boolean,
    val message: String
)
