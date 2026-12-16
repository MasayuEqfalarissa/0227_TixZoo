package com.example.tixzoo.modeldata

import kotlinx.serialization.Serializable

// Data pemesan (hanya ada di detail pesanan & pantau transaksi)
@Serializable
data class PemesanInfo(
    val nama: String? = null,
    val email: String? = null,
    val no_telepon: String? = null
)

// Jenis & harga tiket di dalam rincian pesanan
@Serializable
data class TiketInfo(
    val jenis_tiket: String,
    val harga: Double
)

// Rincian tiket dalam satu pesanan (tabel booking_detail)
@Serializable
data class BookingDetail(
    val detail_id: Int,
    val booking_id: Int,
    val ticket_id: Int,
    val jumlah_tiket: Int,
    val subtotal: Double,
    val ticket: TiketInfo? = null
)

// Data pesanan (tabel booking)
@Serializable
data class Booking(
    val booking_id: Int,
    val user_id: Int,
    val tanggal_kunjungan: String,
    val total_harga: Double,
    val status_pembayaran: String,
    val status_pesanan: String,
    val qr_code: String? = null,
    val user: PemesanInfo? = null,
    val detail: List<BookingDetail> = emptyList()
)

// Satu jenis tiket yang dipesan
@Serializable
data class TiketPesanan(
    val ticket_id: Int,
    val jumlah_tiket: Int
)

// Body Pesan Tiket
@Serializable
data class CreateBookingRequest(
    val tanggal_kunjungan: String,
    val tiket: List<TiketPesanan>
)

// Body Reschedule
@Serializable
data class RescheduleRequest(
    val tanggal_kunjungan: String
)

