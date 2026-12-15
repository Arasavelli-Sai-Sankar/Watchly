package com.watchly

import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals

class ServerTest {

    @Test
    fun `test root endpoint`() = testApplication {
        application {
            this.install(Authentication) {
                basic("auth-jwt") {
                    validate { null }
                }

                basic("profile-jwt") {
                    validate { null }
                }
            }

            configureRouting()
        }

        val response = client.get("/")

        assertEquals(HttpStatusCode.OK, response.status)
    }
}
