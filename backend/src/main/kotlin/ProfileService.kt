package com.watchly

import org.bson.types.ObjectId

object ProfileService {

    fun createProfile(
        accountId: String,
        request: CreateProfileRequest
    ): ProfileResponse {

        if (!ObjectId.isValid(accountId)) {
            return ProfileResponse(false, "Invalid account")
        }

        val profileName = request.profileName.trim()

        if (profileName.isBlank()) {
            return ProfileResponse(false, "Profile name is required")
        }

        if (profileName.length > 30) {
            return ProfileResponse(false, "Profile name cannot exceed 30 characters")
        }

        return try {
            val accountObjectId = ObjectId(accountId)

            if (ProfileRepository.countProfilesByAccountId(accountObjectId) >= 5) {
                return ProfileResponse(false, "You can create a maximum of 5 profiles")
            }

            if (ProfileRepository.profileNameExists(accountObjectId, profileName)) {
                return ProfileResponse(false, "A profile with this name already exists")
            }

            val profile = Profile(
                accountId = accountObjectId,
                profileName = profileName,
                avatar = request.avatar,
                isKidsProfile = request.isKidsProfile
            )

            val createdProfile = ProfileRepository.createProfile(profile)

            ProfileResponse(
                success = true,
                message = "Profile created successfully",
                profileId = createdProfile.id.toHexString(),
                profileName = createdProfile.profileName,
                avatar = createdProfile.avatar,
                isKidsProfile = createdProfile.isKidsProfile
            )
        } catch (e: Exception) {
            e.printStackTrace()
            ProfileResponse(false, "Unable to create profile")
        }
    }

    fun selectProfile(
        accountId: String,
        request: ProfileSelectionRequest
    ): ProfileSelectionResponse {

        if (!ObjectId.isValid(accountId)) {
            return ProfileSelectionResponse(false, "Invalid account")
        }

        if (!ObjectId.isValid(request.profileId)) {
            return ProfileSelectionResponse(false, "Invalid profile ID")
        }

        return try {
            val profile = ProfileRepository.findProfileByIdAndAccountId(
                profileId = ObjectId(request.profileId),
                accountId = ObjectId(accountId)
            ) ?: return ProfileSelectionResponse(
                success = false,
                message = "Profile not found or does not belong to this account"
            )

            val token = JwtConfig.makeProfileToken(profile)

            ProfileSelectionResponse(
                success = true,
                message = "Profile selected successfully",
                profileId = profile.id.toHexString(),
                profileName = profile.profileName,
                token = token
            )
        } catch (e: Exception) {
            e.printStackTrace()
            ProfileSelectionResponse(false, "Unable to select profile")
        }
    }
}
