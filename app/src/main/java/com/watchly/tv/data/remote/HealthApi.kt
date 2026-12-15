package com.watchly.tv.data.remote

import retrofit2.Response
import retrofit2.http.GET

data class HealthResponse(
    val status: String,
    val message: String
)

interface HealthApi {

    @GET("api/health")
    suspend fun checkHealth(): Response<HealthResponse>
}