package com.example.tixzoo.uicontroller

import kotlinx.serialization.Serializable

// Selamat datang + panduan penggunaan
@Serializable
object RutePanduan

// Login pengunjung & admin
@Serializable
object RuteLogin

// Registrasi akun pengunjung
@Serializable
object RuteRegister

// Menu bawah pengunjung

@Serializable
object RuteBeranda

@Serializable
object RuteZona

@Serializable
object RuteTiket

@Serializable
object RuteRiwayat

@Serializable
object RuteProfil


// Detail zona, satwa, dan ulasan
@Serializable
data class RuteDetailZona(val zoneId: Int)

// Pesan tiket
@Serializable
object RutePesanTiket

// Pembayaran pesanan
@Serializable
data class RutePembayaran(val bookingId: Int)

@Serializable
data class RuteDetailPesanan(val bookingId: Int, val baruDibayar: Boolean = false)

// Informasi kontak
@Serializable
object RuteKontak


@Serializable
object RuteDashboardAdmin

@Serializable
object RuteKelolaZona

@Serializable
object RuteKelolaTiket

@Serializable
object RuteTransaksi

@Serializable
object RuteUlasanAdmin

// Detail zona untuk admin (tanpa form ulasan)
@Serializable
data class RuteDetailZonaAdmin(val zoneId: Int)


// Form tambah zona
@Serializable
object RuteTambahZona

// Form ubah zona
@Serializable
data class RuteUbahZona(val zoneId: Int)

// Form tambah tiket
@Serializable
object RuteTambahTiket

// Form ubah tiket
@Serializable
data class RuteUbahTiket(val ticketId: Int)

// Profil admin
@Serializable
object RuteProfilAdmin