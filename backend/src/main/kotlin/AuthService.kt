package com.watchly

import org.mindrot.jbcrypt.BCrypt

object AuthService {

    fun register(request: RegisterRequest): AuthResponse {
        val name = request.name.trim()
        val email = request.email.trim().lowercase()
        val password = request.password

        if (name.isBlank()) return AuthResponse(false, "Name is required")
        if (email.isBlank() || !email.contains("@")) return AuthResponse(false, "A valid email is required")
        if (password.length < 8) return AuthResponse(false, "Password must contain at least 8 characters")
        if (UserRepository.findByEmail(email) != null) return AuthResponse(false, "Email is already registered")

        return try {
            val passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(12))
            val user = User(name = name, email = email, passwordHash = passwordHash)
            val createdUser = UserRepository.createUser(user)

            AuthResponse(
                success = true,
                message = "Registration successful",
                userId = createdUser.id.toHexString(),
                name = createdUser.name,
                email = createdUser.email
            )
        } catch (e: Exception) {
            e.printStackTrace()
            AuthResponse(false, "Registration failed")
        }
    }

    fun login(request: LoginRequest): AuthResponse {
        val email = request.email.trim().lowercase()
        val password = request.password

        if (email.isBlank() || password.isBlank()) {
            return AuthResponse(false, "Email and password are required")
        }

        val user = UserRepository.findByEmail(email)
            ?: return AuthResponse(false, "Invalid email or password")

        val passwordMatches = try {
            BCrypt.checkpw(password, user.passwordHash)
        } catch (e: Exception) {
            false
        }

        if (!passwordMatches) {
            return AuthResponse(false, "Invalid email or password")
        }

        val token = JwtConfig.makeToken(user)

        return AuthResponse(
            success = true,
            message = "Login successful",
            userId = user.id.toHexString(),
            name = user.name,
            email = user.email,
            token = token
        )
    }
}
