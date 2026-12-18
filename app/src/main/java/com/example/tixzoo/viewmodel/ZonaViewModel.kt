package com.example.tixzoo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.Feedback
import com.example.tixzoo.modeldata.FeedbackRequest
import com.example.tixzoo.modeldata.Zone
import com.example.tixzoo.repositori.FeedbackRepository
import com.example.tixzoo.repositori.ZoneRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Isi form rating & ulasan
data class FormUlasan(
    val rating: Int = 0,
    val komentar: String = ""
)

class ZonaViewModel(
    private val zoneRepository: ZoneRepository,
    private val feedbackRepository: FeedbackRepository
) : ViewModel() {

    // Daftar zona & kata kunci pencarian
    var kataKunci by mutableStateOf("")
        private set
    var daftarZonaUiState: UiState<List<Zone>> by mutableStateOf(UiState.Loading)
        private set

    // Detail zona yang sedang dibuka
    var detailUiState: UiState<Zone> by mutableStateOf(UiState.Loading)
        private set

    // Daftar ulasan zona yang sedang dibuka
    var ulasanUiState: UiState<List<Feedback>> by mutableStateOf(UiState.Loading)
        private set

    // Form & status kirim ulasan
    var formUlasan by mutableStateOf(FormUlasan())
        private set
    var kirimUlasanUiState: UiState<Feedback> by mutableStateOf(UiState.Idle)
        private set

    // Proses pencarian yang sedang berjalan (dibatalkan jika pengguna mengetik lagi)
    private var jobCari: Job? = null

    init {
        muatDaftarZona()
    }

    // REQ-ZONE-01 Memuat daftar zona (sesuai kata kunci yang sedang aktif)
    fun muatDaftarZona() {
        jobCari?.cancel()
        daftarZonaUiState = UiState.Loading
        jobCari = viewModelScope.launch {
            daftarZonaUiState = jalankanApi { zoneRepository.getZones(kataKunci) }
        }
    }

    // REQ-ZONE-06 Cari zona berdasarkan nama (berjalan setelah berhenti mengetik)
    fun ubahKataKunci(teks: String) {
        kataKunci = teks
        jobCari?.cancel()
        jobCari = viewModelScope.launch {
            delay(JEDA_CARI)
            daftarZonaUiState = UiState.Loading
            daftarZonaUiState = jalankanApi { zoneRepository.getZones(teks) }
        }
    }

    // REQ-ZONE-02 & REQ-FDBK-01 Memuat detail zona beserta ulasannya
    fun muatDetailZona(zoneId: Int) {
        detailUiState = UiState.Loading
        formUlasan = FormUlasan()
        kirimUlasanUiState = UiState.Idle
        viewModelScope.launch {
            detailUiState = jalankanApi { zoneRepository.getZoneDetail(zoneId) }
        }
        muatUlasan(zoneId)
    }

    // REQ-FDBK-01 Memuat ulasan untuk satu zona
    fun muatUlasan(zoneId: Int) {
        ulasanUiState = UiState.Loading
        viewModelScope.launch {
            ulasanUiState = jalankanApi { feedbackRepository.getFeedbacks(zoneId) }
        }
    }

    // Mengubah isi form ulasan (pesan sebelumnya hilang saat pengguna mengubah form)
    fun ubahFormUlasan(form: FormUlasan) {
        formUlasan = form
        if (kirimUlasanUiState !is UiState.Loading) kirimUlasanUiState = UiState.Idle
    }

    // REQ-FDBK-02, REQ-FDBK-03 Kirim rating & ulasan dengan validasi
    fun kirimUlasan(zoneId: Int) {
        if (kirimUlasanUiState is UiState.Loading) return
        val rating = formUlasan.rating
        val komentar = formUlasan.komentar.trim()

        // Validasi 1: rating wajib dipilih (1 sampai 5)
        if (rating !in RATING_MIN..RATING_MAKS) {
            kirimUlasanUiState = UiState.Error(PesanUi.Resource(R.string.error_rating_kosong))
            return
        }
        // Validasi 2: teks ulasan tidak boleh kosong
        if (komentar.isEmpty()) {
            kirimUlasanUiState = UiState.Error(PesanUi.Resource(R.string.error_ulasan_kosong))
            return
        }

        kirimUlasanUiState = UiState.Loading
        viewModelScope.launch {
            val hasil = jalankanApi {
                feedbackRepository.createFeedback(
                    FeedbackRequest(zone_id = zoneId, rating = rating, komentar = komentar)
                )
            }
            kirimUlasanUiState = hasil
            // Berhasil: form dikosongkan dan daftar ulasan dimuat ulang
            if (hasil is UiState.Success) {
                formUlasan = FormUlasan()
                muatUlasan(zoneId)
            }
        }
    }

    // Menghapus pesan kirim ulasan setelah ditampilkan
    fun hapusPesanUlasan() {
        if (kirimUlasanUiState !is UiState.Loading) kirimUlasanUiState = UiState.Idle
    }

    companion object {
        // Jeda sebelum pencarian dijalankan (milidetik)
        private const val JEDA_CARI = 400L

        // Batas nilai rating
        const val RATING_MIN = 1
        const val RATING_MAKS = 5
    }
}