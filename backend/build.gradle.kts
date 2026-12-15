plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(ktorLibs.plugins.ktor)
    alias(libs.plugins.kotlin.serialization)
}

group = "com.watchly"
version = "1.0.0-SNAPSHOT"

application {
    mainClass = "com.watchly.MainKt"
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(ktorLibs.serialization.kotlinx.json)
    implementation(ktorLibs.server.callLogging)
    implementation(ktorLibs.server.config.yaml)
    implementation(ktorLibs.server.contentNegotiation)
    implementation(ktorLibs.server.core)
    implementation(ktorLibs.server.cors)
    implementation(ktorLibs.server.netty)
    implementation(ktorLibs.server.statusPages)

    implementation(libs.logback.classic)

    // TMDB HTTP Client
    implementation("io.ktor:ktor-client-core:3.6.1")
    implementation("io.ktor:ktor-client-cio:3.6.1")
    implementation("io.ktor:ktor-client-content-negotiation:3.6.1")
    implementation("io.ktor:ktor-serialization-kotlinx-json:3.6.1")

    // MongoDB
    implementation("org.mongodb:mongodb-driver-sync:5.17.0")

    // BCrypt
    implementation("org.mindrot:jbcrypt:0.4")

    // JWT Authentication
    implementation("io.ktor:ktor-server-auth:3.6.1")
    implementation("io.ktor:ktor-server-auth-jwt:3.6.1")
    implementation("com.auth0:java-jwt:4.5.0")

    testImplementation(kotlin("test"))
    testImplementation(ktorLibs.server.testHost)
}
