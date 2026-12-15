package com.watchly

import io.ktor.server.application.*

fun Application.configureDatabase() {
    try {
        println("Initializing Watchly database...")

        UserRepository.createEmailIndex()
        ProfileRepository.createAccountIndex()
        WatchlistRepository.createIndexes()
        ContinueWatchingRepository.createIndexes()

        println("All Watchly database indexes initialized successfully.")
    } catch (e: Exception) {
        println("Watchly database initialization failed.")
        e.printStackTrace()
        throw e
    }
}
