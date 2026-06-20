package com.example.elysium.network

import com.google.gson.annotations.SerializedName

/**
 * JSON должен совпадать с вашим Spring/Ktor API.
 * Пример тел для PostgreSQL через backend:
 * POST /api/users        -> { "email", "password" }
 * POST /api/users/login  -> { "email", "password" }
 * GET  /api/users/{id}
 * PUT  /api/users/{id}   -> { "email", "name", "surname", "phone", "birthDate" }
 */
data class RegisterRequest(
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserUpdateRequest(
    val email: String? = null,
    val name: String? = null,
    val surname: String? = null,
    val phone: String? = null,
    @SerializedName("birthDate")
    val birthDate: String? = null
)

data class UserResponse(
    val id: Long = 0,
    val email: String? = null,
    val name: String? = null,
    val surname: String? = null,
    val phone: String? = null,
    @SerializedName("birthDate")
    val birthDate: String? = null
)
