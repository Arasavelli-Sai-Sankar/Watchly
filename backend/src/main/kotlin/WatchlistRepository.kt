package com.watchly

import com.mongodb.client.model.Filters
import com.mongodb.client.model.Indexes
import com.mongodb.client.model.IndexOptions
import org.bson.Document
import org.bson.types.ObjectId

object WatchlistRepository {

    private val collection =
        MongoDB.database.getCollection("watchlist")

    fun createIndexes() {
        collection.createIndex(
            Indexes.ascending("profileId")
        )

        collection.createIndex(
            Indexes.ascending("profileId", "tmdbId", "mediaType"),
            IndexOptions().unique(true)
        )
    }

    fun addItem(item: WatchlistItem): Boolean {
        val document = Document()
            .append("_id", item.id)
            .append("profileId", item.profileId)
            .append("tmdbId", item.tmdbId)
            .append("mediaType", item.mediaType)
            .append("title", item.title)
            .append("posterPath", item.posterPath)
            .append("addedAt", item.addedAt)

        return try {
            collection.insertOne(document)
            true
        } catch (e: com.mongodb.MongoWriteException) {
            if (e.error.code == 11000) {
                false
            } else {
                throw e
            }
        }
    }

    fun getItemsByProfileId(profileId: ObjectId): List<WatchlistItem> {
        return collection.find(
            Filters.eq("profileId", profileId)
        ).sort(
            org.bson.Document("addedAt", -1)
        ).map { document ->
            WatchlistItem(
                id = document.getObjectId("_id"),
                profileId = document.getObjectId("profileId"),
                tmdbId = document.getInteger("tmdbId"),
                mediaType = document.getString("mediaType"),
                title = document.getString("title"),
                posterPath = document.getString("posterPath"),
                addedAt = document.getLong("addedAt")
            )
        }.toList()
    }

    fun removeItem(
        profileId: ObjectId,
        tmdbId: Int,
        mediaType: String
    ): Boolean {
        val result = collection.deleteOne(
            Filters.and(
                Filters.eq("profileId", profileId),
                Filters.eq("tmdbId", tmdbId),
                Filters.eq("mediaType", mediaType)
            )
        )

        return result.deletedCount > 0
    }
}
