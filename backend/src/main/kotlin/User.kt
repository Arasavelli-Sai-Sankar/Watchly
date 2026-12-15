package com.watchly

import kotlinx.serialization.Serializable
import org.bson.types.ObjectId

data class User(
    val id: ObjectId = ObjectId(),
    val name: String,
    val email: String,
    val passwordHash: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class AuthResponse(
    val success: Boolean,
    val message: String,
    val userId: String? = null,
    val name: String? = null,
    val email: String? = null,
    val token: String? = null
)
