package com.watchly.tv.data.model

data class Content(
    val id: Int, val title: String, val isShow: Boolean, val year: Int, val rating: Double,
    val genres: List<String>, val minutes: Int, val color: Long, val overview: String,
    val status: String = "",
    val originalLanguage: String = "",
    val productionCountry: String = "",
    val originalTitle: String = title
) {
    val type get() = if (isShow) "TV Show" else "Movie"
    val upcoming get() = status == "Upcoming"
    val meta get() = when {
        upcoming -> "$year · Coming soon · $type"
        rating > 0.0 -> "$year · ★ $rating · $type"
        else -> "$year · Rating unavailable · $type"
    }
    val isIndianMovie get() = !isShow && productionCountry.equals("India", ignoreCase = true)
}

data class Episode(val season: Int, val number: Int, val title: String, val description: String, val minutes: Int) {
    val label get() = "S$season E$number · $title"
}

data class Progress(val fraction: Float, val episode: String = "")
