package com.example.tixzoo.modeldata


import kotlinx.serialization.Serializable

// Nama pengunjung yang menulis ulasan
@Serializable
data class PenulisUlasan(
    val nama: String? = null
)

// Nama zona yang diulas
@Serializable
data class ZonaUlasan(
    val nama_zona: String
)

// Data ulasan dari backend (tabel feedback)
@Serializable
data class Feedback(
    val feedback_id: Int,
    val user_id: Int,
    val zone_id: Int,
    val rating: Int,
    val komentar: String,
    val user: PenulisUlasan? = null,
    val zone: ZonaUlasan? = null
)

// Body Kirim Rating & Ulasan
@Serializable
data class FeedbackRequest(
    val zone_id: Int,
    val rating: Int,
    val komentar: String
)

