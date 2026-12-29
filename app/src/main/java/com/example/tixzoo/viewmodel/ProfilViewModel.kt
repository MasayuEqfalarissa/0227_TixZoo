package com.example.tixzoo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.UpdateProfileRequest
import com.example.tixzoo.modeldata.User
import com.example.tixzoo.repositori.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Isi form ubah profil
data class FormProfil(
    val nama: String = "",
    val email: String = "",
    val noTelepon: String = "",
    val password: String = ""
)

class ProfilViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    // Info akun
    val role: StateFlow<String?> =
        authRepository.role.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val nama: StateFlow<String?> =
        authRepository.nama.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val email: StateFlow<String?> =
        authRepository.email.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // Form & status ubah profil
    var formProfil by mutableStateOf(FormProfil())
        private set
    var profilUiState: UiState<User> by mutableStateOf(UiState.Idle)
        private set

    // Status logout
    var logoutUiState: UiState<Unit> by mutableStateOf(UiState.Idle)
        private set

    // Mengubah isi form
    fun ubahForm(form: FormProfil) {
        formProfil = form
        if (profilUiState !is UiState.Loading) profilUiState = UiState.Idle
    }

    // Ubah profil sesuai role
    fun simpanProfil() {
        if (profilUiState is UiState.Loading) return
        val nama = formProfil.nama.trim()
        val email = formProfil.email.trim()
        val noTelepon = formProfil.noTelepon.trim()
        val password = formProfil.password

        val request = if (role.value == AuthViewModel.ROLE_ADMIN) {
            // Admin: hanya email dan password
            if (email.isEmpty() && password.isEmpty()) {
                profilUiState = UiState.Error(PesanUi.Resource(R.string.error_profil_kosong_admin))
                return
            }
            if (email.isNotEmpty() && !AuthViewModel.FORMAT_EMAIL.matches(email)) {
                profilUiState = UiState.Error(PesanUi.Resource(R.string.error_format_email))
                return
            }
            if (password.isNotEmpty() && password.length < AuthViewModel.MIN_PASSWORD) {
                profilUiState = UiState.Error(PesanUi.Resource(R.string.error_password_pendek))
                return
            }
            UpdateProfileRequest(
                email = email.ifEmpty { null },
                password = password.ifEmpty { null }
            )
        } else {
            // Pengunjung: hanya nama, nomor telepon, dan password
            if (nama.isEmpty() && noTelepon.isEmpty() && password.isEmpty()) {
                profilUiState = UiState.Error(PesanUi.Resource(R.string.error_profil_kosong_pengunjung))
                return
            }
            if (nama.isNotEmpty() && !AuthViewModel.FORMAT_NAMA.matches(nama)) {
                profilUiState = UiState.Error(PesanUi.Resource(R.string.error_format_nama))
                return
            }
            if (noTelepon.isNotEmpty() && !AuthViewModel.FORMAT_TELEPON.matches(noTelepon)) {
                profilUiState = UiState.Error(PesanUi.Resource(R.string.error_format_telepon))
                return
            }
            if (password.isNotEmpty() && password.length < AuthViewModel.MIN_PASSWORD) {
                profilUiState = UiState.Error(PesanUi.Resource(R.string.error_password_pendek))
                return
            }
            UpdateProfileRequest(
                nama = nama.ifEmpty { null },
                no_telepon = noTelepon.ifEmpty { null },
                password = password.ifEmpty { null }
            )
        }

        profilUiState = UiState.Loading
        viewModelScope.launch {
            val hasil = jalankanApi { authRepository.updateProfile(request) }
            // Berhasil: form dikosongkan lagi
            if (hasil is UiState.Success) formProfil = FormProfil()
            profilUiState = hasil
        }
    }

    // Logout
    fun logout() {
        if (logoutUiState is UiState.Loading) return
        logoutUiState = UiState.Loading
        viewModelScope.launch {
            try {
                authRepository.logout()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Sesi di HP tetap terhapus oleh repository
            }
            logoutUiState = UiState.Success(Unit)
        }
    }

    fun hapusPesan() {
        if (profilUiState !is UiState.Loading) profilUiState = UiState.Idle
    }
}