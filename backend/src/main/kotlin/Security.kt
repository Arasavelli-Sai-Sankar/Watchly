package com.watchly

import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*

fun Application.configureSecurity() {
    install(Authentication) {

        // Account authentication
        jwt("auth-jwt") {
            realm = JwtConfig.realm

            verifier(JwtConfig.verifier())

            validate { credential ->
                val accountId = credential.payload.subject
                val tokenType = credential.payload.getClaim("tokenType").asString()

                if (
                    !accountId.isNullOrBlank() &&
                    tokenType == "account"
                ) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
        }

        // Selected profile authentication
        jwt("profile-jwt") {
            realm = JwtConfig.realm

            verifier(JwtConfig.verifier())

            validate { credential ->
                val accountId = credential.payload.subject
                val profileId = credential.payload.getClaim("profileId").asString()
                val tokenType = credential.payload.getClaim("tokenType").asString()

                if (
                    !accountId.isNullOrBlank() &&
                    !profileId.isNullOrBlank() &&
                    tokenType == "profile"
                ) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
        }
    }
}
