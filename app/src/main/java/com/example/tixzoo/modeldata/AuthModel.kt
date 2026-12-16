package com.example.tixzoo.modeldata


import kotlinx.serialization.Serializable

// Data user dari backend (register, login, ubah profil)
@Serializable
data class User(
    val user_id: Int,
    val nama: String? = null,
    val email: String,
    val no_telepon: String? = null,
    val role: String
)

// Body register pengunjung
@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val no_telepon: String,
    val password: String
)

// Body login
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

// Isi data saat login berhasil
@Serializable
data class LoginResponse(
    val access_token: String,
    val refresh_token: String,
    val user: User
)

// Body refresh token dan logout
@Serializable
data class RefreshTokenRequest(
    val refresh_token: String
)

// Isi data saat refresh token berhasil
@Serializable
data class RefreshTokenResponse(
    val access_token: String
)

// Body ubah profil
// Pengunjung: nama, no_telepon, password | Admin: email, password
@Serializable
data class UpdateProfileRequest(
    val nama: String? = null,
    val email: String? = null,
    val no_telepon: String? = null,
    val password: String? = null
)
