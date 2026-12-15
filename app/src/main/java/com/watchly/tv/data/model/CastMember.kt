
package com.watchly.tv.data.model

data class CastMember(
    val name: String,
    val character: String,
    val profilePath: String? = null
) {
    val profileUrl: String?
        get() = profilePath?.let {
            "https://image.tmdb.org/t/p/w185$it"
        }
}
