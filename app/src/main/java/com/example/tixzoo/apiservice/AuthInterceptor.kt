package com.example.tixzoo.apiservice

import com.example.tixzoo.BuildConfig
import com.example.tixzoo.modeldata.ApiResponse
import com.example.tixzoo.modeldata.RefreshTokenRequest
import com.example.tixzoo.modeldata.RefreshTokenResponse
import com.example.tixzoo.repositori.TokenPreferences
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response

class AuthInterceptor(
    private val tokenPreferences: TokenPreferences
) : Interceptor {

    private val json = Json { ignoreUnknownKeys = true }

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestAsli = chain.request()
        val path = requestAsli.url.encodedPath

        // Register, login, refresh-token, dan logout tidak memakai access token
        if (path.contains(PATH_AUTH) && !path.endsWith(PATH_PROFILE)) {
            return chain.proceed(requestAsli)
        }

        val accessToken = runBlocking { tokenPreferences.ambilAccessToken() }
        val response = chain.proceed(pasangToken(requestAsli, accessToken))

        if (response.code != KODE_TIDAK_SAH) return response

        // Access token kedaluwarsa -> minta access token baru (REQ-AUTH-05)
        response.close()
        val tokenBaru = mintaAccessTokenBaru(chain)

        if (tokenBaru == null) {
            // Refresh token juga tidak berlaku -> sesi dihapus, kembali ke Login
            runBlocking { tokenPreferences.hapusSesi() }
            return chain.proceed(pasangToken(requestAsli, accessToken))
        }

        runBlocking { tokenPreferences.simpanAccessToken(tokenBaru) }
        return chain.proceed(pasangToken(requestAsli, tokenBaru))
    }

    private fun pasangToken(request: Request, token: String?): Request {
        if (token.isNullOrEmpty()) return request
        return request.newBuilder()
            .header(HEADER_AUTHORIZATION, BEARER + token)
            .build()
    }

    private fun mintaAccessTokenBaru(chain: Interceptor.Chain): String? {
        val refreshToken = runBlocking { tokenPreferences.ambilRefreshToken() }
        if (refreshToken.isNullOrEmpty()) return null

        val body = json.encodeToString(
            RefreshTokenRequest.serializer(),
            RefreshTokenRequest(refresh_token = refreshToken)
        ).toRequestBody(TIPE_JSON.toMediaType())

        val requestRefresh = Request.Builder()
            .url(BuildConfig.BASE_URL + PATH_REFRESH)
            .post(body)
            .build()

        return try {
            chain.proceed(requestRefresh).use { hasil ->
                if (!hasil.isSuccessful) return null
                val teks = hasil.body?.string() ?: return null
                json.decodeFromString(
                    ApiResponse.serializer(RefreshTokenResponse.serializer()),
                    teks
                ).data?.access_token
            }
        } catch (e: Exception) {
            null
        }
    }

    companion object {
        private const val HEADER_AUTHORIZATION = "Authorization"
        private const val BEARER = "Bearer "
        private const val TIPE_JSON = "application/json"
        private const val PATH_AUTH = "/auth/"
        private const val PATH_PROFILE = "/auth/profile"
        private const val PATH_REFRESH = "auth/refresh-token"
        private const val KODE_TIDAK_SAH = 401
    }
}