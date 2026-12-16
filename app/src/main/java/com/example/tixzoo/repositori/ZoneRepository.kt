package com.example.tixzoo.repositori

import com.example.tixzoo.apiservice.ApiService
import com.example.tixzoo.modeldata.ApiResponse
import com.example.tixzoo.modeldata.Zone
import com.example.tixzoo.modeldata.ZoneRequest
import com.example.tixzoo.modeldata.keApiResponse

class ZoneRepository(
    private val apiService: ApiService
) {

    // Daftar zona + cari berdasarkan nama zona
    suspend fun getZones(kataKunci: String? = null): ApiResponse<List<Zone>> =
        apiService.getZones(kataKunci?.trim()?.ifEmpty { null }).keApiResponse()

    //  Detail zona beserta daftar satwa
    suspend fun getZoneDetail(zoneId: Int): ApiResponse<Zone> =
        apiService.getZoneDetail(zoneId).keApiResponse()

    // Admin menambah zona beserta satwa
    suspend fun createZone(request: ZoneRequest): ApiResponse<Zone> =
        apiService.createZone(request).keApiResponse()

    // Admin mengubah zona beserta satwa
    suspend fun updateZone(zoneId: Int, request: ZoneRequest): ApiResponse<Zone> =
        apiService.updateZone(zoneId, request).keApiResponse()

    // Admin menghapus zona (satwa & ulasan di zona itu ikut terhapus)
    suspend fun deleteZone(zoneId: Int): ApiResponse<Unit> =
        apiService.deleteZone(zoneId).keApiResponse()
}