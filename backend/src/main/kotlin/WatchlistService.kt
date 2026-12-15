package com.watchly

import org.bson.types.ObjectId

object WatchlistService {

    fun addItem(
        profileId: String,
        request: AddWatchlistRequest
    ): WatchlistActionResponse {

        if (!ObjectId.isValid(profileId)) {
            return WatchlistActionResponse(false, "Invalid profile")
        }

        if (request.tmdbId <= 0) {
            return WatchlistActionResponse(false, "Invalid TMDB ID")
        }

        val mediaType = request.mediaType.trim().lowercase()

        if (mediaType != "movie" && mediaType != "tv") {
            return WatchlistActionResponse(false, "Media type must be movie or tv")
        }

        val title = request.title.trim()

        if (title.isBlank() || title.length > 200) {
            return WatchlistActionResponse(false, "Title must be between 1 and 200 characters")
        }

        return try {
            val item = WatchlistItem(
                profileId = ObjectId(profileId),
                tmdbId = request.tmdbId,
                mediaType = mediaType,
                title = title,
                posterPath = request.posterPath
            )

            val added = WatchlistRepository.addItem(item)

            if (added) {
                WatchlistActionResponse(true, "Added to watchlist")
            } else {
                WatchlistActionResponse(false, "Already in watchlist")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            WatchlistActionResponse(false, "Unable to add item to watchlist")
        }
    }

    fun getItems(profileId: String): WatchlistResponse {
        if (!ObjectId.isValid(profileId)) {
            return WatchlistResponse(false, emptyList())
        }

        return try {
            val items = WatchlistRepository.getItemsByProfileId(
                ObjectId(profileId)
            ).map { item ->
                WatchlistItemResponse(
                    id = item.id.toHexString(),
                    tmdbId = item.tmdbId,
                    mediaType = item.mediaType,
                    title = item.title,
                    posterPath = item.posterPath,
                    addedAt = item.addedAt
                )
            }

            WatchlistResponse(true, items)
        } catch (e: Exception) {
            e.printStackTrace()
            WatchlistResponse(false, emptyList())
        }
    }

    fun removeItem(
        profileId: String,
        tmdbId: Int,
        mediaType: String
    ): WatchlistActionResponse {

        if (!ObjectId.isValid(profileId)) {
            return WatchlistActionResponse(false, "Invalid profile")
        }

        if (tmdbId <= 0) {
            return WatchlistActionResponse(false, "Invalid TMDB ID")
        }

        val normalizedType = mediaType.trim().lowercase()

        if (normalizedType != "movie" && normalizedType != "tv") {
            return WatchlistActionResponse(false, "Media type must be movie or tv")
        }

        return try {
            val removed = WatchlistRepository.removeItem(
                ObjectId(profileId),
                tmdbId,
                normalizedType
            )

            if (removed) {
                WatchlistActionResponse(true, "Removed from watchlist")
            } else {
                WatchlistActionResponse(false, "Item not found in watchlist")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            WatchlistActionResponse(false, "Unable to remove item")
        }
    }
}
