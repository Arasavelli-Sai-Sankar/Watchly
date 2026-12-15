package com.watchly

import com.mongodb.client.model.Filters
import com.mongodb.client.model.Indexes
import org.bson.Document
import org.bson.types.ObjectId

object ProfileRepository {

    private val collection = MongoDB.database.getCollection("profiles")

    fun createAccountIndex() {
        collection.createIndex(Indexes.ascending("accountId"))
    }

    fun countProfilesByAccountId(accountId: ObjectId): Long {
        return collection.countDocuments(Filters.eq("accountId", accountId))
    }

    fun profileNameExists(accountId: ObjectId, profileName: String): Boolean {
        return getProfilesByAccountId(accountId).any {
            it.profileName.equals(profileName, ignoreCase = true)
        }
    }

    fun createProfile(profile: Profile): Profile {
        val document = Document()
            .append("_id", profile.id)
            .append("accountId", profile.accountId)
            .append("profileName", profile.profileName)
            .append("avatar", profile.avatar)
            .append("isKidsProfile", profile.isKidsProfile)
            .append("createdAt", profile.createdAt)

        collection.insertOne(document)
        return profile
    }

    fun getProfilesByAccountId(accountId: ObjectId): List<Profile> {
        return collection.find(Filters.eq("accountId", accountId)).map { document ->
            Profile(
                id = document.getObjectId("_id"),
                accountId = document.getObjectId("accountId"),
                profileName = document.getString("profileName"),
                avatar = document.getString("avatar"),
                isKidsProfile = document.getBoolean("isKidsProfile"),
                createdAt = document.getLong("createdAt")
            )
        }.toList()
    }

    fun findProfileByIdAndAccountId(
        profileId: ObjectId,
        accountId: ObjectId
    ): Profile? {
        val document = collection.find(
            Filters.and(
                Filters.eq("_id", profileId),
                Filters.eq("accountId", accountId)
            )
        ).first() ?: return null

        return Profile(
            id = document.getObjectId("_id"),
            accountId = document.getObjectId("accountId"),
            profileName = document.getString("profileName"),
            avatar = document.getString("avatar"),
            isKidsProfile = document.getBoolean("isKidsProfile"),
            createdAt = document.getLong("createdAt")
        )
    }
}
