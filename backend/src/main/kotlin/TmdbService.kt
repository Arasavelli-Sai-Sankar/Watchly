package com.watchly

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.booleanOrNull

object TmdbService {

    private suspend fun fetch(endpoint: String): JsonObject {
        val response = TmdbClient.client.get("${TmdbClient.BASE_URL}$endpoint")
        return response.body<JsonObject>()
    }

    private fun convertMovieList(data: JsonObject): MovieListResponse {
        val movies = data["results"]?.jsonArray?.mapNotNull { item ->
            val movie = item.jsonObject
            val id = movie["id"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
            val title = movie["title"]?.jsonPrimitive?.contentOrNull
                ?: movie["name"]?.jsonPrimitive?.contentOrNull
                ?: return@mapNotNull null

            Movie(
                id = id,
                title = title,
                overview = movie["overview"]?.jsonPrimitive?.contentOrNull ?: "",
                posterUrl = movie["poster_path"]?.jsonPrimitive?.contentOrNull
                    ?.let { "https://image.tmdb.org/t/p/w500$it" },
                backdropUrl = movie["backdrop_path"]?.jsonPrimitive?.contentOrNull
                    ?.let { "https://image.tmdb.org/t/p/w1280$it" },
                rating = movie["vote_average"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                releaseDate = movie["release_date"]?.jsonPrimitive?.contentOrNull
                    ?: movie["first_air_date"]?.jsonPrimitive?.contentOrNull ?: "",
                originalLanguage = movie["original_language"]?.jsonPrimitive?.contentOrNull ?: ""
            )
        } ?: emptyList()

        return MovieListResponse(
            page = data["page"]?.jsonPrimitive?.intOrNull ?: 1,
            totalPages = data["total_pages"]?.jsonPrimitive?.intOrNull ?: 1,
            totalResults = data["total_results"]?.jsonPrimitive?.intOrNull ?: movies.size,
            results = movies
        )
    }

    private fun convertTvShowList(data: JsonObject): TvShowListResponse {
        val shows = data["results"]?.jsonArray?.mapNotNull { item ->
            val show = item.jsonObject
            val id = show["id"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
            val name = show["name"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null

            TvShow(
                id = id,
                name = name,
                overview = show["overview"]?.jsonPrimitive?.contentOrNull ?: "",
                posterUrl = show["poster_path"]?.jsonPrimitive?.contentOrNull
                    ?.let { "https://image.tmdb.org/t/p/w500$it" },
                backdropUrl = show["backdrop_path"]?.jsonPrimitive?.contentOrNull
                    ?.let { "https://image.tmdb.org/t/p/w1280$it" },
                rating = show["vote_average"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                firstAirDate = show["first_air_date"]?.jsonPrimitive?.contentOrNull ?: "",
                originalLanguage = show["original_language"]?.jsonPrimitive?.contentOrNull ?: ""
            )
        } ?: emptyList()

        return TvShowListResponse(
            page = data["page"]?.jsonPrimitive?.intOrNull ?: 1,
            totalPages = data["total_pages"]?.jsonPrimitive?.intOrNull ?: 1,
            totalResults = data["total_results"]?.jsonPrimitive?.intOrNull ?: shows.size,
            results = shows
        )
    }

    private suspend fun fetchMovies(endpoint: String) =
        convertMovieList(fetch(endpoint))

    private suspend fun fetchTvShows(endpoint: String) =
        convertTvShowList(fetch(endpoint))

    suspend fun getPopularMovies(page: Int = 1) =
        fetchMovies("/movie/popular?page=$page")

    suspend fun getTopRatedMovies(page: Int = 1) =
        fetchMovies("/movie/top_rated?page=$page")

    suspend fun getNowPlayingMovies(page: Int = 1) =
        fetchMovies("/movie/now_playing?page=$page")

    suspend fun getUpcomingMovies(page: Int = 1) =
        fetchMovies("/movie/upcoming?page=$page")

    suspend fun getPopularTvShows(page: Int = 1) =
        fetchTvShows("/tv/popular?page=$page")

    suspend fun searchMovies(query: String, page: Int = 1): MovieListResponse {
        val response = TmdbClient.client.get("${TmdbClient.BASE_URL}/search/movie") {
            parameter("query", query)
            parameter("page", page)
        }
        return convertMovieList(response.body<JsonObject>())
    }

    suspend fun getMovieDetails(movieId: Int): MovieDetails {
        val data = fetch("/movie/$movieId")

        return MovieDetails(
            id = data["id"]?.jsonPrimitive?.intOrNull ?: movieId,
            title = data["title"]?.jsonPrimitive?.contentOrNull ?: "",
            overview = data["overview"]?.jsonPrimitive?.contentOrNull ?: "",
            posterUrl = data["poster_path"]?.jsonPrimitive?.contentOrNull
                ?.let { "https://image.tmdb.org/t/p/w500$it" },
            backdropUrl = data["backdrop_path"]?.jsonPrimitive?.contentOrNull
                ?.let { "https://image.tmdb.org/t/p/w1280$it" },
            rating = data["vote_average"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
            releaseDate = data["release_date"]?.jsonPrimitive?.contentOrNull ?: "",
            runtime = data["runtime"]?.jsonPrimitive?.intOrNull,
            genres = data["genres"]?.jsonArray?.mapNotNull {
                it.jsonObject["name"]?.jsonPrimitive?.contentOrNull
            } ?: emptyList(),
            originalLanguage = data["original_language"]?.jsonPrimitive?.contentOrNull ?: "",
            status = data["status"]?.jsonPrimitive?.contentOrNull ?: "",
            tagline = data["tagline"]?.jsonPrimitive?.contentOrNull ?: "",
            budget = data["budget"]?.jsonPrimitive?.longOrNull ?: 0L,
            revenue = data["revenue"]?.jsonPrimitive?.longOrNull ?: 0L,
            productionCompanies = data["production_companies"]?.jsonArray?.mapNotNull {
                it.jsonObject["name"]?.jsonPrimitive?.contentOrNull
            } ?: emptyList()
        )
    }

    suspend fun getMovieCredits(movieId: Int): MovieCredits {
        val data = fetch("/movie/$movieId/credits")

        val cast = data["cast"]?.jsonArray?.mapNotNull { item ->
            val person = item.jsonObject
            val id = person["id"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
            val name = person["name"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null

            CastMember(
                id = id,
                name = name,
                character = person["character"]?.jsonPrimitive?.contentOrNull ?: "",
                profileUrl = person["profile_path"]?.jsonPrimitive?.contentOrNull
                    ?.let { "https://image.tmdb.org/t/p/w185$it" },
                order = person["order"]?.jsonPrimitive?.intOrNull ?: 0
            )
        } ?: emptyList()

        val crew = data["crew"]?.jsonArray?.mapNotNull { item ->
            val person = item.jsonObject
            val id = person["id"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
            val name = person["name"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null

            CrewMember(
                id = id,
                name = name,
                job = person["job"]?.jsonPrimitive?.contentOrNull ?: "",
                department = person["department"]?.jsonPrimitive?.contentOrNull ?: "",
                profileUrl = person["profile_path"]?.jsonPrimitive?.contentOrNull
                    ?.let { "https://image.tmdb.org/t/p/w185$it" }
            )
        } ?: emptyList()

        return MovieCredits(movieId = movieId, cast = cast, crew = crew)
    }

    suspend fun getTvShowDetails(tvShowId: Int): TvShowDetails {
        val data = fetch("/tv/$tvShowId")

        return TvShowDetails(
            id = data["id"]?.jsonPrimitive?.intOrNull ?: tvShowId,
            name = data["name"]?.jsonPrimitive?.contentOrNull ?: "",
            overview = data["overview"]?.jsonPrimitive?.contentOrNull ?: "",
            posterUrl = data["poster_path"]?.jsonPrimitive?.contentOrNull
                ?.let { "https://image.tmdb.org/t/p/w500$it" },
            backdropUrl = data["backdrop_path"]?.jsonPrimitive?.contentOrNull
                ?.let { "https://image.tmdb.org/t/p/w1280$it" },
            rating = data["vote_average"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
            firstAirDate = data["first_air_date"]?.jsonPrimitive?.contentOrNull ?: "",
            lastAirDate = data["last_air_date"]?.jsonPrimitive?.contentOrNull ?: "",
            numberOfSeasons = data["number_of_seasons"]?.jsonPrimitive?.intOrNull ?: 0,
            numberOfEpisodes = data["number_of_episodes"]?.jsonPrimitive?.intOrNull ?: 0,
            episodeRuntime = data["episode_run_time"]?.jsonArray?.mapNotNull {
                it.jsonPrimitive.intOrNull
            } ?: emptyList(),
            genres = data["genres"]?.jsonArray?.mapNotNull {
                it.jsonObject["name"]?.jsonPrimitive?.contentOrNull
            } ?: emptyList(),
            originalLanguage = data["original_language"]?.jsonPrimitive?.contentOrNull ?: "",
            status = data["status"]?.jsonPrimitive?.contentOrNull ?: "",
            tagline = data["tagline"]?.jsonPrimitive?.contentOrNull ?: "",
            networks = data["networks"]?.jsonArray?.mapNotNull {
                it.jsonObject["name"]?.jsonPrimitive?.contentOrNull
            } ?: emptyList(),
            productionCompanies = data["production_companies"]?.jsonArray?.mapNotNull {
                it.jsonObject["name"]?.jsonPrimitive?.contentOrNull
            } ?: emptyList(),
            inProduction = data["in_production"]?.jsonPrimitive?.booleanOrNull ?: false
        )
    }

    suspend fun getTvShowCredits(tvShowId: Int): TvShowCredits {
        val data = fetch("/tv/$tvShowId/credits")

        val cast = data["cast"]?.jsonArray?.mapNotNull { item ->
            val person = item.jsonObject
            val id = person["id"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
            val name = person["name"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null

            TvCastMember(
                id = id,
                name = name,
                character = person["character"]?.jsonPrimitive?.contentOrNull ?: "",
                profileUrl = person["profile_path"]?.jsonPrimitive?.contentOrNull
                    ?.let { "https://image.tmdb.org/t/p/w185$it" },
                order = person["order"]?.jsonPrimitive?.intOrNull ?: 0
            )
        } ?: emptyList()

        val crew = data["crew"]?.jsonArray?.mapNotNull { item ->
            val person = item.jsonObject
            val id = person["id"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
            val name = person["name"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null

            TvCrewMember(
                id = id,
                name = name,
                job = person["job"]?.jsonPrimitive?.contentOrNull ?: "",
                department = person["department"]?.jsonPrimitive?.contentOrNull ?: "",
                profileUrl = person["profile_path"]?.jsonPrimitive?.contentOrNull
                    ?.let { "https://image.tmdb.org/t/p/w185$it" }
            )
        } ?: emptyList()

        return TvShowCredits(
            tvShowId = tvShowId,
            cast = cast,
            crew = crew
        )
    }
}
