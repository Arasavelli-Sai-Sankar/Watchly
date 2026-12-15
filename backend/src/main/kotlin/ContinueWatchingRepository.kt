package com.watchly

import com.mongodb.client.model.Filters
import com.mongodb.client.model.IndexOptions
import com.mongodb.client.model.Indexes
import com.mongodb.client.model.ReplaceOptions
import org.bson.Document
import org.bson.types.ObjectId

object ContinueWatchingRepository {

    private val collection =
        MongoDB.database.getCollection("continueWatching")

    fun createIndexes() {
        collection.createIndex(
            Indexes.ascending("profileId")
        )

        collection.createIndex(
            Indexes.ascending("profileId", "tmdbId", "mediaType"),
            IndexOptions().unique(true)
        )
    }

    fun saveProgress(item: ContinueWatchingItem) {
        val document = Document()
            .append("_id", item.id)
            .append("profileId", item.profileId)
            .append("tmdbId", item.tmdbId)
            .append("mediaType", item.mediaType)
            .append("title", item.title)
            .append("posterPath", item.posterPath)
            .append("positionSeconds", item.positionSeconds)
            .append("durationSeconds", item.durationSeconds)
            .append("updatedAt", item.updatedAt)

        collection.replaceOne(
            Filters.and(
                Filters.eq("profileId", item.profileId),
                Filters.eq("tmdbId", item.tmdbId),
                Filters.eq("mediaType", item.mediaType)
            ),
            document,
            ReplaceOptions().upsert(true)
        )
    }

    fun getItemsByProfileId(
        profileId: ObjectId
    ): List<ContinueWatchingItem> {
        return collection.find(
            Filters.eq("profileId", profileId)
        ).sort(
            Document("updatedAt", -1)
        ).map { document ->
            ContinueWatchingItem(
                id = document.getObjectId("_id"),
                profileId = document.getObjectId("profileId"),
                tmdbId = document.getInteger("tmdbId"),
                mediaType = document.getString("mediaType"),
                title = document.getString("title"),
                posterPath = document.getString("posterPath"),
                positionSeconds = document.getLong("positionSeconds"),
                durationSeconds = document.getLong("durationSeconds"),
                updatedAt = document.getLong("updatedAt")
            )
        }.toList()
    }

    fun removeItem(
        profileId: ObjectId,
        tmdbId: Int,
        mediaType: String
    ) {
        collection.deleteOne(
            Filters.and(
                Filters.eq("profileId", profileId),
                Filters.eq("tmdbId", tmdbId),
                Filters.eq("mediaType", mediaType)
            )
        )
    }
}
