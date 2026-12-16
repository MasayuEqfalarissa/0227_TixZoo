package com.example.tixzoo.modeldata


import kotlinx.serialization.Serializable

// Data satwa dari backend (tabel satwa)
@Serializable
data class Satwa(
    val satwa_id: Int,
    val zone_id: Int,
    val nama_satwa: String,
    val jenis_satwa: String,
    val deskripsi_satwa: String? = null
)

// Data zona dari backend (tabel zone)
@Serializable
data class Zone(
    val zone_id: Int,
    val nama_zona: String,
    val deskripsi: String,
    val jam_operasional: String,
    val jadwal_atraksi: String? = null,
    val satwa: List<Satwa> = emptyList()
)

// Satu satwa di form Tambah / Ubah Zona
@Serializable
data class SatwaRequest(
    val nama_satwa: String,
    val jenis_satwa: String,
    val deskripsi_satwa: String? = null
)

// Body Tambah / Ubah Zona (REQ-ZONE-03)
@Serializable
data class ZoneRequest(
    val nama_zona: String,
    val deskripsi: String,
    val jam_operasional: String,
    val jadwal_atraksi: String? = null,
    val satwa: List<SatwaRequest>
)