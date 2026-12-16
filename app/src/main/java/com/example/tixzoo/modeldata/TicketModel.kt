package com.example.tixzoo.modeldata


import kotlinx.serialization.Serializable

// Data jenis tiket dari backend (tabel ticket)
// terpesan, sisa_kuota, status hanya ada di daftar tiket per tanggal,
@Serializable
data class Ticket(
    val ticket_id: Int,
    val jenis_tiket: String,
    val harga: Double,
    val kuota_harian: Int,
    val terpesan: Int = 0,
    val sisa_kuota: Int = 0,
    val status: String = ""
)

// Isi data GET /tickets?tanggal=
@Serializable
data class TicketListResponse(
    val tanggal: String,
    val tiket: List<Ticket>
)

// Body Tambah Tiket
@Serializable
data class CreateTicketRequest(
    val jenis_tiket: String,
    val harga: Int,
    val kuota_harian: Int
)

// Body Ubah Tiket : hanya harga dan/atau kuota harian
@Serializable
data class UpdateTicketRequest(
    val harga: Int? = null,
    val kuota_harian: Int? = null
)

