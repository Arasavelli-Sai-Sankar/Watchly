package com.watchly

import kotlinx.serialization.Serializable
import org.bson.types.ObjectId

data class Profile(
    val id: ObjectId = ObjectId(),
    val accountId: ObjectId,
    val profileName: String,
    val avatar: String = "default",
    val isKidsProfile: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class CreateProfileRequest(
    val profileName: String,
    val avatar: String = "default",
    val isKidsProfile: Boolean = false
)

@Serializable
data class ProfileResponse(
    val success: Boolean,
    val message: String,
    val profileId: String? = null,
    val profileName: String? = null,
    val avatar: String? = null,
    val isKidsProfile: Boolean? = null
)

@Serializable
data class ProfileSummary(
    val profileId: String,
    val profileName: String,
    val avatar: String,
    val isKidsProfile: Boolean,
    val createdAt: Long
)

@Serializable
data class ProfilesListResponse(
    val success: Boolean,
    val profiles: List<ProfileSummary>
)

@Serializable
data class ProfileSelectionRequest(
    val profileId: String
)

@Serializable
data class ProfileSelectionResponse(
    val success: Boolean,
    val message: String,
    val profileId: String? = null,
    val profileName: String? = null,
    val token: String? = null
)

@Serializable
data class ActiveProfileResponse(
    val success: Boolean,
    val profileId: String,
    val profileName: String,
    val avatar: String,
    val isKidsProfile: Boolean
)
