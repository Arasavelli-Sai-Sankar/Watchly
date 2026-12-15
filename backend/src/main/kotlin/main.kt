package com.watchly

import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080

    embeddedServer(
        factory = Netty,
        port = port,
        host = "0.0.0.0"
    ) {
        configureHttp()
        configureSerialization()
        configureStatusPages()
        configureDatabase()
        configureSecurity()
        configureRouting()
    }.start(wait = true)
}
