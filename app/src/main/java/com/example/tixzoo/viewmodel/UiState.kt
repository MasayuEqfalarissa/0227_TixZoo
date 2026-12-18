package com.example.tixzoo.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.ApiResponse
import kotlinx.coroutines.CancellationException
import java.io.IOException

// Pesan untuk pengguna
sealed interface PesanUi {
    data class Teks(val isi: String) : PesanUi
    data class Resource(@StringRes val id: Int) : PesanUi
}

// Mengambil isi pesan untuk ditampilkan di layar
@Composable
fun PesanUi.teks(): String = when (this) {
    is PesanUi.Teks -> isi
    is PesanUi.Resource -> stringResource(id)
}

// Status halaman
sealed interface UiState<out T> {
    // Belum ada proses (contoh: form belum dikirim)
    data object Idle : UiState<Nothing>

    // Sedang memuat / mengirim data
    data object Loading : UiState<Nothing>

    // Berhasil
    data class Success<T>(val data: T, val pesan: PesanUi? = null) : UiState<T>

    // Gagal, membawa pesan error
    data class Error(val pesan: PesanUi) : UiState<Nothing>
}

fun pesanServer(pesan: String): PesanUi =
    if (pesan.isBlank()) PesanUi.Resource(R.string.error_umum) else PesanUi.Teks(pesan)

suspend fun <T> jalankanApi(aksi: suspend () -> ApiResponse<T>): UiState<T> = try {
    val hasil = aksi()
    val data = hasil.data
    if (hasil.success && data != null) {
        UiState.Success(data, pesanServer(hasil.message))
    } else {
        UiState.Error(pesanServer(hasil.message))
    }
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    UiState.Error(PesanUi.Resource(R.string.error_koneksi))
} catch (e: Exception) {
    UiState.Error(PesanUi.Resource(R.string.error_umum))
}

// Menjalankan request tanpa data balikan (contoh: hapus zona, hapus tiket)
suspend fun jalankanAksi(aksi: suspend () -> ApiResponse<*>): UiState<Unit> = try {
    val hasil = aksi()
    if (hasil.success) {
        UiState.Success(Unit, pesanServer(hasil.message))
    } else {
        UiState.Error(pesanServer(hasil.message))
    }
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    UiState.Error(PesanUi.Resource(R.string.error_koneksi))
} catch (e: Exception) {
    UiState.Error(PesanUi.Resource(R.string.error_umum))
}