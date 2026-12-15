package com.watchly

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.interfaces.JWTVerifier
import java.util.Date

object JwtConfig {

    private const val ISSUER = "watchly"
    private const val AUDIENCE = "watchly-users"

    val realm = "Watchly"

    private val secret: String =
        System.getenv("JWT_SECRET")
            ?: error("JWT_SECRET environment variable is missing")

    private val algorithm = Algorithm.HMAC256(secret)

    fun makeToken(user: User): String {
        val currentTime = System.currentTimeMillis()

        return JWT.create()
            .withIssuer(ISSUER)
            .withAudience(AUDIENCE)
            .withSubject(user.id.toHexString())
            .withClaim("email", user.email)
            .withClaim("name", user.name)
            .withClaim("tokenType", "account")
            .withIssuedAt(Date(currentTime))
            .withExpiresAt(Date(currentTime + 24 * 60 * 60 * 1000))
            .sign(algorithm)
    }

    fun makeProfileToken(profile: Profile): String {
        val currentTime = System.currentTimeMillis()

        return JWT.create()
            .withIssuer(ISSUER)
            .withAudience(AUDIENCE)
            .withSubject(profile.accountId.toHexString())
            .withClaim("profileId", profile.id.toHexString())
            .withClaim("profileName", profile.profileName)
            .withClaim("isKidsProfile", profile.isKidsProfile)
            .withClaim("tokenType", "profile")
            .withIssuedAt(Date(currentTime))
            .withExpiresAt(Date(currentTime + 24 * 60 * 60 * 1000))
            .sign(algorithm)
    }

    fun verifier(): JWTVerifier {
        return JWT.require(algorithm)
            .withIssuer(ISSUER)
            .withAudience(AUDIENCE)
            .build()
    }
}
