package com.watchly

import com.mongodb.client.model.Filters
import com.mongodb.client.model.IndexOptions
import com.mongodb.client.model.Indexes
import com.mongodb.client.model.InsertOneOptions
import org.bson.Document
import org.bson.types.ObjectId

object UserRepository {

    private val collection =
        MongoDB.database.getCollection("users")

    fun createEmailIndex() {
        collection.createIndex(
            Indexes.ascending("email"),
            IndexOptions().unique(true)
        )
    }

    fun findByEmail(email: String): User? {
        val document = collection.find(
            Filters.eq("email", email.lowercase().trim())
        ).first() ?: return null

        return documentToUser(document)
    }

    fun createUser(user: User): User {
        val document = Document()
            .append("_id", user.id)
            .append("name", user.name)
            .append("email", user.email.lowercase().trim())
            .append("passwordHash", user.passwordHash)
            .append("createdAt", user.createdAt)

        collection.insertOne(document)

        return user
    }

    private fun documentToUser(document: Document): User {
        return User(
            id = document.getObjectId("_id"),
            name = document.getString("name"),
            email = document.getString("email"),
            passwordHash = document.getString("passwordHash"),
            createdAt = document.getLong("createdAt")
        )
    }
}
