package com.watchly

import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.http.HttpStatusCode
import org.bson.Document

fun Application.configureRouting() {
    routing {

        get("/") {
            call.respondText("Watchly Backend is Running!")
        }

        get("/api/health") {
            call.respond(
                mapOf(
                    "status" to "UP",
                    "message" to "Watchly Backend is running"
                )
            )
        }

        get("/api/health/database") {
            try {
                MongoDB.database.runCommand(Document("ping", 1))

                call.respond(
                    mapOf(
                        "status" to "UP",
                        "database" to "MongoDB Atlas",
                        "databaseName" to MongoDB.database.name,
                        "message" to "Database connection successful"
                    )
                )
            } catch (e: Throwable) {
                println("========== MONGODB ERROR ==========")
                e.printStackTrace()

                var cause: Throwable? = e
                while (cause != null) {
                    println("${cause.javaClass.name}: ${cause.message}")
                    cause = cause.cause
                }

                call.respond(
                    HttpStatusCode.ServiceUnavailable,
                    mapOf(
                        "status" to "DOWN",
                        "database" to "MongoDB Atlas",
                        "message" to (e.cause?.message ?: e.message ?: "Unknown database error")
                    )
                )
            }
        }

        // User registration
        post("/api/auth/register") {
            val request = try {
                call.receive<RegisterRequest>()
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    AuthResponse(false, "Invalid registration request")
                )
                return@post
            }

            val response = AuthService.register(request)

            if (response.success) {
                call.respond(HttpStatusCode.Created, response)
            } else {
                val status = if (response.message == "Email is already registered") {
                    HttpStatusCode.Conflict
                } else {
                    HttpStatusCode.BadRequest
                }

                call.respond(status, response)
            }
        }

        // User login
        post("/api/auth/login") {
            val request = try {
                call.receive<LoginRequest>()
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    AuthResponse(false, "Invalid login request")
                )
                return@post
            }

            val response = AuthService.login(request)

            if (response.success) {
                call.respond(HttpStatusCode.OK, response)
            } else {
                call.respond(HttpStatusCode.Unauthorized, response)
            }
        }

        // Protected routes
        authenticate("auth-jwt") {

            // Get logged-in account details
            get("/api/auth/me") {
                val principal = call.principal<JWTPrincipal>()

                if (principal == null) {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        AuthResponse(false, "Unauthorized")
                    )
                    return@get
                }

                call.respond(
                    AuthResponse(
                        success = true,
                        message = "Authenticated successfully",
                        userId = principal.payload.subject,
                        name = principal.payload.getClaim("name").asString(),
                        email = principal.payload.getClaim("email").asString()
                    )
                )
            }

            // Create a profile for the logged-in account
            post("/api/profiles") {
                val principal = call.principal<JWTPrincipal>()
                val accountId = principal?.payload?.subject

                if (accountId.isNullOrBlank()) {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        ProfileResponse(false, "Unauthorized")
                    )
                    return@post
                }

                val request = try {
                    call.receive<CreateProfileRequest>()
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        ProfileResponse(false, "Invalid profile request")
                    )
                    return@post
                }

                val response = ProfileService.createProfile(accountId, request)

                if (response.success) {
                    call.respond(HttpStatusCode.Created, response)
                } else {
                    call.respond(HttpStatusCode.BadRequest, response)
                }
            }

            // Select a profile belonging to the logged-in account
            post("/api/profiles/select") {
                val principal = call.principal<JWTPrincipal>()
                val accountId = principal?.payload?.subject

                if (accountId.isNullOrBlank()) {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        ProfileSelectionResponse(false, "Unauthorized")
                    )
                    return@post
                }

                if (principal.payload.getClaim("tokenType").asString() != "account") {
                    call.respond(
                        HttpStatusCode.Forbidden,
                        ProfileSelectionResponse(false, "An account token is required")
                    )
                    return@post
                }

                val request = try {
                    call.receive<ProfileSelectionRequest>()
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        ProfileSelectionResponse(false, "Invalid profile selection request")
                    )
                    return@post
                }

                val response = ProfileService.selectProfile(accountId, request)

                if (response.success) {
                    call.respond(HttpStatusCode.OK, response)
                } else {
                    call.respond(HttpStatusCode.BadRequest, response)
                }
            }

            // Get all profiles belonging to the logged-in account
            get("/api/profiles") {
                val principal = call.principal<JWTPrincipal>()
                val accountId = principal?.payload?.subject

                if (accountId.isNullOrBlank()) {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        mapOf(
                            "success" to false,
                            "message" to "Unauthorized"
                        )
                    )
                    return@get
                }

                if (!org.bson.types.ObjectId.isValid(accountId)) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf(
                            "success" to false,
                            "message" to "Invalid account"
                        )
                    )
                    return@get
                }

                val profiles = ProfileRepository.getProfilesByAccountId(
                    org.bson.types.ObjectId(accountId)
                )

                call.respond(
                    ProfilesListResponse(
                        success = true,
                        profiles = profiles.map { profile ->
                            ProfileSummary(
                                profileId = profile.id.toHexString(),
                                profileName = profile.profileName,
                                avatar = profile.avatar,
                                isKidsProfile = profile.isKidsProfile,
                                createdAt = profile.createdAt
                            )
                        }
                    )
                )
            }
        }

        // Profile-protected route: get the currently selected profile
        authenticate("profile-jwt") {
            get("/api/profiles/active") {
                val principal = call.principal<JWTPrincipal>()

                val accountId = principal?.payload?.subject
                val profileId = principal?.payload?.getClaim("profileId")?.asString()

                if (
                    accountId.isNullOrBlank() ||
                    profileId.isNullOrBlank() ||
                    !org.bson.types.ObjectId.isValid(accountId) ||
                    !org.bson.types.ObjectId.isValid(profileId)
                ) {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        ProfileResponse(false, "Invalid profile token")
                    )
                    return@get
                }

                val profile = ProfileRepository.findProfileByIdAndAccountId(
                    profileId = org.bson.types.ObjectId(profileId),
                    accountId = org.bson.types.ObjectId(accountId)
                )

                if (profile == null) {
                    call.respond(
                        HttpStatusCode.NotFound,
                        ProfileResponse(false, "Profile not found")
                    )
                    return@get
                }

                call.respond(
                    ActiveProfileResponse(
                        success = true,
                        profileId = profile.id.toHexString(),
                        profileName = profile.profileName,
                        avatar = profile.avatar,
                        isKidsProfile = profile.isKidsProfile
                    )
                )
            }
        }

        // Profile-protected Watchlist routes
        authenticate("profile-jwt") {

            post("/api/watchlist") {
                val principal = call.principal<JWTPrincipal>()
                val profileId = principal?.payload?.getClaim("profileId")?.asString()

                if (profileId.isNullOrBlank()) {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        WatchlistActionResponse(false, "Invalid profile token")
                    )
                    return@post
                }

                val request = call.receive<AddWatchlistRequest>()
                val result = WatchlistService.addItem(profileId, request)

                call.respond(
                    if (result.success) HttpStatusCode.Created else HttpStatusCode.BadRequest,
                    result
                )
            }

            get("/api/watchlist") {
                val principal = call.principal<JWTPrincipal>()
                val profileId = principal?.payload?.getClaim("profileId")?.asString()

                if (profileId.isNullOrBlank()) {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        WatchlistResponse(false, emptyList())
                    )
                    return@get
                }

                call.respond(WatchlistService.getItems(profileId))
            }

            delete("/api/watchlist/{tmdbId}") {
                val principal = call.principal<JWTPrincipal>()
                val profileId = principal?.payload?.getClaim("profileId")?.asString()

                if (profileId.isNullOrBlank()) {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        WatchlistActionResponse(false, "Invalid profile token")
                    )
                    return@delete
                }

                val tmdbId = call.parameters["tmdbId"]?.toIntOrNull()
                val mediaType = call.request.queryParameters["mediaType"]

                if (tmdbId == null || mediaType.isNullOrBlank()) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        WatchlistActionResponse(false, "TMDB ID and mediaType are required")
                    )
                    return@delete
                }

                val result = WatchlistService.removeItem(
                    profileId,
                    tmdbId,
                    mediaType
                )

                call.respond(
                    if (result.success) HttpStatusCode.OK else HttpStatusCode.BadRequest,
                    result
                )
            }
        }
        // Profile-protected Continue Watching routes
        authenticate("profile-jwt") {

            post("/api/continue-watching") {
                val principal = call.principal<JWTPrincipal>()
                val profileId = principal?.payload?.getClaim("profileId")?.asString()

                if (profileId.isNullOrBlank()) {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        ProgressActionResponse(false, "Invalid profile token")
                    )
                    return@post
                }

                val request = call.receive<UpdateProgressRequest>()
                val result = ContinueWatchingService.updateProgress(profileId, request)

                call.respond(
                    if (result.success) HttpStatusCode.OK else HttpStatusCode.BadRequest,
                    result
                )
            }

            get("/api/continue-watching") {
                val principal = call.principal<JWTPrincipal>()
                val profileId = principal?.payload?.getClaim("profileId")?.asString()

                if (profileId.isNullOrBlank()) {
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        ContinueWatchingResponse(false, emptyList())
                    )
                    return@get
                }

                call.respond(ContinueWatchingService.getItems(profileId))
            }
        }
        // TMDB movie and TV routes
        get("/api/movies/popular") {
            val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
            call.respond(TmdbService.getPopularMovies(page))
        }

        get("/api/movies/top-rated") {
            val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
            call.respond(TmdbService.getTopRatedMovies(page))
        }

        get("/api/movies/now-playing") {
            val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
            call.respond(TmdbService.getNowPlayingMovies(page))
        }

        get("/api/movies/upcoming") {
            val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
            call.respond(TmdbService.getUpcomingMovies(page))
        }

        get("/api/tv/popular") {
            val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
            call.respond(TmdbService.getPopularTvShows(page))
        }

        get("/api/tv/{tvShowId}/credits") {
            val tvShowId = call.parameters["tvShowId"]?.toIntOrNull()

            if (tvShowId == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Invalid TV show ID")
                )
                return@get
            }

            call.respond(TmdbService.getTvShowCredits(tvShowId))
        }

        get("/api/tv/{tvShowId}") {
            val tvShowId = call.parameters["tvShowId"]?.toIntOrNull()

            if (tvShowId == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Invalid TV show ID")
                )
                return@get
            }

            call.respond(TmdbService.getTvShowDetails(tvShowId))
        }

        get("/api/search") {
            val query = call.request.queryParameters["query"]

            if (query.isNullOrBlank()) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Search query is required")
                )
                return@get
            }

            val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
            call.respond(TmdbService.searchMovies(query, page))
        }

        get("/api/movies/{movieId}/credits") {
            val movieId = call.parameters["movieId"]?.toIntOrNull()

            if (movieId == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Invalid movie ID")
                )
                return@get
            }

            call.respond(TmdbService.getMovieCredits(movieId))
        }

        get("/api/movies/{movieId}") {
            val movieId = call.parameters["movieId"]?.toIntOrNull()

            if (movieId == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Invalid movie ID")
                )
                return@get
            }

            call.respond(TmdbService.getMovieDetails(movieId))
        }
    }
}
