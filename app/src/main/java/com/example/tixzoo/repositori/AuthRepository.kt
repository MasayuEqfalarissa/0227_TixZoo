package com.example.tixzoo.repositori

import com.example.tixzoo.apiservice.ApiService
import com.example.tixzoo.modeldata.ApiResponse
import com.example.tixzoo.modeldata.LoginRequest
import com.example.tixzoo.modeldata.LoginResponse
import com.example.tixzoo.modeldata.RefreshTokenRequest
import com.example.tixzoo.modeldata.RegisterRequest
import com.example.tixzoo.modeldata.UpdateProfileRequest
import com.example.tixzoo.modeldata.User
import com.example.tixzoo.modeldata.keApiResponse
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val apiService: ApiService,
    private val tokenPreferences: TokenPreferences,
    private val qrFileStorage: QrFileStorage
) {

    // Data sesi untuk ViewModel
    val accessToken: Flow<String?> = tokenPreferences.accessToken
    val role: Flow<String?> = tokenPreferences.role
    val nama: Flow<String?> = tokenPreferences.nama
    val email: Flow<String?> = tokenPreferences.email
    val panduanDilihat: Flow<Boolean> = tokenPreferences.panduanDilihat

    // Registrasi akun pengunjung
    suspend fun register(request: RegisterRequest): ApiResponse<User> =
        apiService.register(request).keApiResponse()

    //  Login, simpan sesi jika berhasil
    suspend fun login(request: LoginRequest): ApiResponse<LoginResponse> {
        val hasil = apiService.login(request).keApiResponse()
        val data = hasil.data
        if (hasil.success && data != null) {
            tokenPreferences.simpanSesi(
                accessToken = data.access_token,
                refreshToken = data.refresh_token,
                role = data.user.role,
                nama = data.user.nama,
                email = data.user.email
            )
        }
        return hasil
    }

    // Ubah profil, perbarui nama & email di sesi jika berhasil
    suspend fun updateProfile(request: UpdateProfileRequest): ApiResponse<User> {
        val hasil = apiService.updateProfile(request).keApiResponse()
        val user = hasil.data
        if (hasil.success && user != null) {
            tokenPreferences.simpanProfil(nama = user.nama, email = user.email)
        }
        return hasil
    }

    // Logout: sesi & file QR tetap dihapus walaupun server gagal dihubungi
    suspend fun logout() {
        try {
            val refreshToken = tokenPreferences.ambilRefreshToken()
            if (!refreshToken.isNullOrEmpty()) {
                apiService.logout(RefreshTokenRequest(refresh_token = refreshToken))
            }
        } finally {
            tokenPreferences.hapusSesi()
            qrFileStorage.hapusSemuaQr()
        }
    }

    // Panduan penggunaan hanya muncul saat pertama kali membuka aplikasi
    suspend fun tandaiPanduanDilihat() {
        tokenPreferences.tandaiPanduanDilihat()
    }
}