package com.example.tixzoo.modeldata

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.Response

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)

private const val KEY_MESSAGE = "message"

// Mengubah jawaban backend (berhasil maupun gagal) menjadi ApiResponse
fun <T> Response<ApiResponse<T>>.keApiResponse(): ApiResponse<T> {
    body()?.let { return it }

    // Status 4xx/5xx: pesan backend ada di errorBody
    val pesan = try {
        errorBody()?.string()?.let { teks ->
            Json.parseToJsonElement(teks).jsonObject[KEY_MESSAGE]?.jsonPrimitive?.content
        }
    } catch (e: Exception) {
        null
    }
    return ApiResponse(success = false, message = pesan.orEmpty())
}