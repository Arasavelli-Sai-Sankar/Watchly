package com.watchly.tv.data.model

data class Profile(
    val id: Int,
    val name: String,
    val avatarColor: Long,
    val backendId: String? = null
)