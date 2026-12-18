package com.example.tixzoo.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.tixzoo.repositori.TixZooApplication

fun CreationExtras.aplikasiTixZoo(): TixZooApplication = (
        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as
                TixZooApplication
        )

object PenyediaViewModel {
    val Factory = viewModelFactory {
        // Login, registrasi, status sesi, dan panduan
        initializer { AuthViewModel(aplikasiTixZoo().container.authRepository) }

        // Ubah profil dan logout
        initializer { ProfilViewModel(aplikasiTixZoo().container.authRepository) }

        // Pengunjung: zona, detail zona, dan ulasan
        initializer { ZonaViewModel(aplikasiTixZoo().container.zoneRepository, aplikasiTixZoo().container.feedbackRepository) }

        // Pengunjung: jenis tiket & sisa kuota
        initializer { TiketViewModel(aplikasiTixZoo().container.ticketRepository) }

        // Pengunjung: pesan, bayar, riwayat, e-ticket, reschedule, batalkan
        initializer { PesananViewModel(aplikasiTixZoo().container.bookingRepository, aplikasiTixZoo().container.ticketRepository) }

        // Admin: manajemen zona & satwa
        initializer { KelolaZonaViewModel(aplikasiTixZoo().container.zoneRepository) }

        // Admin: manajemen tiket
        initializer { KelolaTiketViewModel(aplikasiTixZoo().container.ticketRepository) }

        // Admin: pantau transaksi
        initializer { TransaksiViewModel(aplikasiTixZoo().container.bookingRepository) }

        // Admin: baca ulasan
        initializer { UlasanViewModel(aplikasiTixZoo().container.feedbackRepository, aplikasiTixZoo().container.zoneRepository) }
    }
}