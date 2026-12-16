package com.example.tixzoo.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Satu file DataStore untuk seluruh aplikasi
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tixzoo_preferences")

class TokenPreferences(private val context: Context) {

    // Nama kunci penyimpanan (bukan teks tampilan)
    private object Kunci {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val ROLE = stringPreferencesKey("role")
        val NAMA = stringPreferencesKey("nama")
        val EMAIL = stringPreferencesKey("email")
        val PANDUAN_DILIHAT = booleanPreferencesKey("panduan_dilihat")
    }

    //  Dibaca terus-menerus oleh layar (Flow)
    val accessToken: Flow<String?> = context.dataStore.data.map { it[Kunci.ACCESS_TOKEN] }
    val role: Flow<String?> = context.dataStore.data.map { it[Kunci.ROLE] }
    val nama: Flow<String?> = context.dataStore.data.map { it[Kunci.NAMA] }
    val email: Flow<String?> = context.dataStore.data.map { it[Kunci.EMAIL] }
    val panduanDilihat: Flow<Boolean> = context.dataStore.data.map { it[Kunci.PANDUAN_DILIHAT] ?: false }

    // Dibaca sekali (dipakai AuthInterceptor)
    suspend fun ambilAccessToken(): String? = context.dataStore.data.first()[Kunci.ACCESS_TOKEN]

    suspend fun ambilRefreshToken(): String? = context.dataStore.data.first()[Kunci.REFRESH_TOKEN]

    // Menyimpan
    // Setelah login berhasil
    suspend fun simpanSesi(
        accessToken: String,
        refreshToken: String,
        role: String,
        nama: String?,
        email: String
    ) {
        context.dataStore.edit {
            it[Kunci.ACCESS_TOKEN] = accessToken
            it[Kunci.REFRESH_TOKEN] = refreshToken
            it[Kunci.ROLE] = role
            it[Kunci.NAMA] = nama ?: ""
            it[Kunci.EMAIL] = email
        }
    }

    // Setelah access token diperbarui lewat refresh token
    suspend fun simpanAccessToken(accessToken: String) {
        context.dataStore.edit { it[Kunci.ACCESS_TOKEN] = accessToken }
    }

    // Setelah ubah profil berhasil
    suspend fun simpanProfil(nama: String?, email: String) {
        context.dataStore.edit {
            it[Kunci.NAMA] = nama ?: ""
            it[Kunci.EMAIL] = email
        }
    }

    // Setelah Panduan Penggunaan selesai dilihat
    suspend fun tandaiPanduanDilihat() {
        context.dataStore.edit { it[Kunci.PANDUAN_DILIHAT] = true }
    }

    // Saat logout atau sesi berakhir
    // Status panduan tidak ikut dihapus, supaya panduan tidak muncul lagi
    suspend fun hapusSesi() {
        context.dataStore.edit {
            it.remove(Kunci.ACCESS_TOKEN)
            it.remove(Kunci.REFRESH_TOKEN)
            it.remove(Kunci.ROLE)
            it.remove(Kunci.NAMA)
            it.remove(Kunci.EMAIL)
        }
    }
}