package com.watchly.tv.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

data class CreateProfileRequest(
    val profileName: String,
    val avatar: String = "default",
    val isKidsProfile: Boolean = false
)

data class ProfileResponse(
    val success: Boolean,
    val message: String,
    val profileId: String? = null,
    val profileName: String? = null,
    val avatar: String? = null,
    val isKidsProfile: Boolean? = null
)

data class ProfileSummary(
    val profileId: String,
    val profileName: String,
    val avatar: String,
    val isKidsProfile: Boolean,
    val createdAt: Long
)

data class ProfilesListResponse(
    val success: Boolean,
    val profiles: List<ProfileSummary>
)

data class ProfileSelectionRequest(
    val profileId: String
)

data class ProfileSelectionResponse(
    val success: Boolean,
    val message: String,
    val profileId: String? = null,
    val profileName: String? = null,
    val token: String? = null
)

data class ActiveProfileResponse(
    val success: Boolean,
    val profileId: String,
    val profileName: String,
    val avatar: String,
    val isKidsProfile: Boolean
)

interface ProfileApi {

    @GET("api/profiles")
    suspend fun getProfiles(
        @Header("Authorization") token: String
    ): Response<ProfilesListResponse>

    @POST("api/profiles")
    suspend fun createProfile(
        @Header("Authorization") token: String,
        @Body request: CreateProfileRequest
    ): Response<ProfileResponse>

    @POST("api/profiles/select")
    suspend fun selectProfile(
        @Header("Authorization") token: String,
        @Body request: ProfileSelectionRequest
    ): Response<ProfileSelectionResponse>

    @GET("api/profiles/active")
    suspend fun getActiveProfile(
        @Header("Authorization") token: String
    ): Response<ActiveProfileResponse>
}
