package com.watchly

import org.bson.types.ObjectId

object ContinueWatchingService {

    fun updateProgress(
        profileId: String,
        request: UpdateProgressRequest
    ): ProgressActionResponse {

        if (!ObjectId.isValid(profileId)) {
            return ProgressActionResponse(false, "Invalid profile")
        }

        if (request.tmdbId <= 0) {
            return ProgressActionResponse(false, "Invalid TMDB ID")
        }

        val mediaType = request.mediaType.trim().lowercase()

        if (mediaType != "movie" && mediaType != "tv") {
            return ProgressActionResponse(false, "Media type must be movie or tv")
        }

        val title = request.title.trim()

        if (title.isBlank() || title.length > 200) {
            return ProgressActionResponse(false, "Invalid title")
        }

        if (
            request.positionSeconds < 0 ||
            request.durationSeconds <= 0 ||
            request.positionSeconds > request.durationSeconds
        ) {
            return ProgressActionResponse(false, "Invalid playback position or duration")
        }

        return try {
            val objectProfileId = ObjectId(profileId)

            if (request.positionSeconds >= request.durationSeconds) {
                ContinueWatchingRepository.removeItem(
                    objectProfileId,
                    request.tmdbId,
                    mediaType
                )

                return ProgressActionResponse(true, "Playback completed")
            }

            val item = ContinueWatchingItem(
                profileId = objectProfileId,
                tmdbId = request.tmdbId,
                mediaType = mediaType,
                title = title,
                posterPath = request.posterPath,
                positionSeconds = request.positionSeconds,
                durationSeconds = request.durationSeconds
            )

            ContinueWatchingRepository.saveProgress(item)

            ProgressActionResponse(true, "Playback progress saved")
        } catch (e: Exception) {
            e.printStackTrace()
            ProgressActionResponse(false, "Unable to save playback progress")
        }
    }

    fun getItems(profileId: String): ContinueWatchingResponse {
        if (!ObjectId.isValid(profileId)) {
            return ContinueWatchingResponse(false, emptyList())
        }

        return try {
            val items = ContinueWatchingRepository.getItemsByProfileId(
                ObjectId(profileId)
            ).map { item ->
                ContinueWatchingItemResponse(
                    id = item.id.toHexString(),
                    tmdbId = item.tmdbId,
                    mediaType = item.mediaType,
                    title = item.title,
                    posterPath = item.posterPath,
                    positionSeconds = item.positionSeconds,
                    durationSeconds = item.durationSeconds,
                    updatedAt = item.updatedAt
                )
            }

            ContinueWatchingResponse(true, items)
        } catch (e: Exception) {
            e.printStackTrace()
            ContinueWatchingResponse(false, emptyList())
        }
    }
}
