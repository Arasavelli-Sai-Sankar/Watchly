package com.watchly.tv.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ApiTest {

    suspend fun checkBackend(): String {
        return withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.retrofit
                    .create(HealthApi::class.java)
                    .checkHealth()

                if (response.isSuccessful) {
                    "Backend connected: ${response.body()}"
                } else {
                    "Backend error: ${response.code()}"
                }
            } catch (e: Exception) {
                "Connection failed: ${e.message}"
            }
        }
    }
}