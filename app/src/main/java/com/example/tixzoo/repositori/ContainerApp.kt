package com.example.tixzoo.repositori


import android.app.Application
import android.content.Context
import com.example.tixzoo.apiservice.ApiService
import com.example.tixzoo.apiservice.RetrofitClient

// Daftar repository yang bisa dipakai oleh ViewModel
interface ContainerApp {
    val authRepository: AuthRepository
    val zoneRepository: ZoneRepository
    val ticketRepository: TicketRepository
    val bookingRepository: BookingRepository
    val feedbackRepository: FeedbackRepository
}

// Tempat membuat semua objek satu kali
class DefaultContainerApp(context: Context) : ContainerApp {

    // Context aplikasi, dipakai DataStore dan penyimpanan file QR
    private val appContext = context.applicationContext

    // Penyimpanan sesi login (access token, refresh token, role, nama, email)
    private val tokenPreferences: TokenPreferences by lazy {
        TokenPreferences(appContext)
    }

    // Penyimpanan file gambar QR e-ticket
    private val qrFileStorage: QrFileStorage by lazy {
        QrFileStorage(appContext)
    }

    // Koneksi ke REST API (token dipasang otomatis oleh AuthInterceptor)
    private val apiService: ApiService by lazy {
        RetrofitClient.buatApiService(tokenPreferences)
    }

    // Autentikasi & manajemen akun
    override val authRepository: AuthRepository by lazy {
        AuthRepository(apiService, tokenPreferences, qrFileStorage)
    }

    // Zona & satwa
    override val zoneRepository: ZoneRepository by lazy {
        ZoneRepository(apiService)
    }

    // Jenis tiket & kuota
    override val ticketRepository: TicketRepository by lazy {
        TicketRepository(apiService)
    }

    // Pemesanan, pembayaran, reschedule, pembatalan, dan e-ticket
    override val bookingRepository: BookingRepository by lazy {
        BookingRepository(apiService, qrFileStorage)
    }

    // Ulasan & rating
    override val feedbackRepository: FeedbackRepository by lazy {
        FeedbackRepository(apiService)
    }
}

// Class yang pertama kali dijalankan saat aplikasi dibuka (didaftarkan di AndroidManifest)
class TixZooApplication : Application() {
    lateinit var container: ContainerApp
    override fun onCreate() {
        super.onCreate()
        // Membuat container satu kali untuk seluruh aplikasi
        this.container = DefaultContainerApp(this)
    }
}