package com.watchly.tv.data.remote

import com.watchly.tv.data.model.Profile
import com.watchly.tv.data.sample.SampleProfiles

class ProfileRepository {

    private val api = ApiClient.profileApi

    suspend fun getProfiles(accountToken: String): List<Profile> {
        val response = api.getProfiles("Bearer $accountToken")

        if (!response.isSuccessful) {
            throw IllegalStateException("Unable to fetch profiles: HTTP ${response.code()}")
        }

        val body = response.body()
            ?: throw IllegalStateException("Empty profiles response")

        if (!body.success) {
            throw IllegalStateException("Unable to fetch profiles")
        }

        return body.profiles.mapIndexed { index, item ->
            val localId = (item.profileId.hashCode() and Int.MAX_VALUE)
                .let { if (it == 0) index + 1 else it }

            val color = SampleProfiles.avatarColors[
                index % SampleProfiles.avatarColors.size
            ]

            Profile(
                id = localId,
                name = item.profileName,
                avatarColor = color,
                backendId = item.profileId
            )
        }
    }

    suspend fun createProfile(
        accountToken: String,
        name: String,
        avatar: String = "default",
        isKidsProfile: Boolean = false
    ): ProfileResponse {
        val response = api.createProfile(
            "Bearer $accountToken",
            CreateProfileRequest(
                profileName = name,
                avatar = avatar,
                isKidsProfile = isKidsProfile
            )
        )

        if (!response.isSuccessful) {
            throw IllegalStateException("Unable to create profile: HTTP ${response.code()}")
        }

        val body = response.body()
            ?: throw IllegalStateException("Empty create-profile response")

        if (!body.success) {
            throw IllegalStateException(body.message)
        }

        return body
    }

    suspend fun selectProfile(
        accountToken: String,
        profileId: String
    ): ProfileSelectionResponse {
        val response = api.selectProfile(
            "Bearer $accountToken",
            ProfileSelectionRequest(profileId)
        )

        if (!response.isSuccessful) {
            throw IllegalStateException("Unable to select profile: HTTP ${response.code()}")
        }

        val body = response.body()
            ?: throw IllegalStateException("Empty profile-selection response")

        if (!body.success || body.token.isNullOrBlank()) {
            throw IllegalStateException(body.message)
        }

        return body
    }

    suspend fun getActiveProfile(profileToken: String): ActiveProfileResponse {
        val response = api.getActiveProfile("Bearer $profileToken")

        if (!response.isSuccessful) {
            throw IllegalStateException("Unable to fetch active profile: HTTP ${response.code()}")
        }

        val body = response.body()
            ?: throw IllegalStateException("Empty active-profile response")

        if (!body.success) {
            throw IllegalStateException("Unable to fetch active profile")
        }

        return body
    }
}
