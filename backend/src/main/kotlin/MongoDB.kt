package com.watchly

import com.mongodb.client.MongoClient
import com.mongodb.client.MongoClients
import com.mongodb.client.MongoDatabase

object MongoDB {

    private val connectionString: String =
        System.getenv("MONGODB_URI")
            ?: error("MONGODB_URI environment variable is missing")

    val client: MongoClient = MongoClients.create(connectionString)

    val database: MongoDatabase =
        client.getDatabase("watchly")

    fun close() {
        client.close()
    }
}
