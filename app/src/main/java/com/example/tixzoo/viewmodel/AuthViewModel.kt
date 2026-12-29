package com.example.tixzoo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.LoginRequest
import com.example.tixzoo.modeldata.LoginResponse
import com.example.tixzoo.modeldata.RegisterRequest
import com.example.tixzoo.modeldata.User
import com.example.tixzoo.repositori.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Isi form login
data class FormLogin(
    val email: String = "",
    val password: String = ""
)

// Isi form registrasi
data class FormRegister(
    val nama: String = "",
    val email: String = "",
    val noTelepon: String = "",
    val password: String = ""
)

// Status sesi untuk menentukan halaman awal
data class StatusSesi(
    val sudahDimuat: Boolean = false,
    val role: String? = null,
    val nama: String? = null,
    val panduanDilihat: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val statusSesi: StateFlow<StatusSesi> = combine(
        authRepository.role,
        authRepository.nama,
        authRepository.panduanDilihat
    ) { role, nama, panduanDilihat ->
        StatusSesi(
            sudahDimuat = true,
            role = role,
            nama = nama,
            panduanDilihat = panduanDilihat
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, StatusSesi())

    // Form & status login
    var formLogin by mutableStateOf(FormLogin())
        private set
    var loginUiState: UiState<LoginResponse> by mutableStateOf(UiState.Idle)
        private set

    // Form & status registrasi
    var formRegister by mutableStateOf(FormRegister())
        private set
    var registerUiState: UiState<User> by mutableStateOf(UiState.Idle)
        private set

    // Mengubah isi form login
    fun ubahFormLogin(form: FormLogin) {
        formLogin = form
        if (loginUiState is UiState.Error) loginUiState = UiState.Idle
    }

    // Mengubah isi form registrasi
    fun ubahFormRegister(form: FormRegister) {
        formRegister = form
        if (registerUiState is UiState.Error) registerUiState = UiState.Idle
    }

    //  Login pengunjung & admin
    fun login() {
        if (loginUiState is UiState.Loading) return
        val email = formLogin.email.trim()
        val password = formLogin.password

        // Validasi: email dan password wajib diisi
        if (email.isEmpty() || password.isEmpty()) {
            loginUiState = UiState.Error(PesanUi.Resource(R.string.error_login_kosong))
            return
        }

        loginUiState = UiState.Loading
        viewModelScope.launch {
            loginUiState = jalankanApi {
                authRepository.login(LoginRequest(email = email, password = password))
            }
        }
    }
    // Registrasi akun pengunjung
    // Urutan validasi (sama dengan backend): wajib diisi -> nama -> email -> nomor telepon -> password
    fun register() {
        if (registerUiState is UiState.Loading) return
        val nama = formRegister.nama.trim()
        val email = formRegister.email.trim()
        val noTelepon = formRegister.noTelepon.trim()
        val password = formRegister.password

        // Validasi 1: semua data wajib diisi
        if (nama.isEmpty() || email.isEmpty() || noTelepon.isEmpty() || password.isEmpty()) {
            registerUiState = UiState.Error(PesanUi.Resource(R.string.error_register_kosong))
            return
        }
        // Validasi 2: nama hanya huruf dan spasi
        if (!FORMAT_NAMA.matches(nama)) {
            registerUiState = UiState.Error(PesanUi.Resource(R.string.error_format_nama))
            return
        }
        // Validasi 3: format email
        if (!FORMAT_EMAIL.matches(email)) {
            registerUiState = UiState.Error(PesanUi.Resource(R.string.error_format_email))
            return
        }
        // Validasi 4: nomor telepon hanya angka, maksimal 15 digit
        if (!FORMAT_TELEPON.matches(noTelepon)) {
            registerUiState = UiState.Error(PesanUi.Resource(R.string.error_format_telepon))
            return
        }
        // Validasi 5: password minimal 3 karakter
        if (password.length < MIN_PASSWORD) {
            registerUiState = UiState.Error(PesanUi.Resource(R.string.error_password_pendek))
            return
        }

        registerUiState = UiState.Loading
        viewModelScope.launch {
            registerUiState = jalankanApi {
                authRepository.register(
                    RegisterRequest(
                        nama = nama,
                        email = email,
                        no_telepon = noTelepon,
                        password = password
                    )
                )
            }
        }
    }

    // Mengosongkan form login
    fun resetLogin() {
        formLogin = FormLogin()
        loginUiState = UiState.Idle
    }

    // Mengosongkan form registrasi
    fun resetRegister() {
        formRegister = FormRegister()
        registerUiState = UiState.Idle
    }

    // Panduan penggunaan hanya tampil saat pertama kali membuka aplikasi
    fun tandaiPanduanDilihat() {
        viewModelScope.launch {
            authRepository.tandaiPanduanDilihat()
        }
    }

    companion object {
        const val ROLE_PENGUNJUNG = "Pengunjung"
        const val ROLE_ADMIN = "Admin"

        val FORMAT_EMAIL = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
        val FORMAT_TELEPON = Regex("^[0-9]{1,15}$")
        val FORMAT_NAMA = Regex("^[A-Za-z ]+$")
        const val MIN_PASSWORD = 3
    }
}