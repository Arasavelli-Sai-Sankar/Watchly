package com.watchly

fun initializeDatabase() {
    println("Initializing Watchly database...")

    UserRepository.createEmailIndex()

    println("Unique user email index created successfully.")
}
