package com.watchly

fun main() {
    try {
        println("Connecting to MongoDB Atlas...")

        MongoDB.database.runCommand(
            org.bson.Document("ping", 1)
        )

        println("SUCCESS: Connected to MongoDB Atlas!")
        println("Database: ${MongoDB.database.name}")

    } catch (e: Exception) {
        println("FAILED: Could not connect to MongoDB Atlas.")
        println("Error: ${e.message}")
    } finally {
        MongoDB.close()
    }
}
