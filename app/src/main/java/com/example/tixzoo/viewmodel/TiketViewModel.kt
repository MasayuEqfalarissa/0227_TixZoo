package com.example.tixzoo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.TicketListResponse
import com.example.tixzoo.repositori.TicketRepository
import com.example.tixzoo.utils.DateUtils
import kotlinx.coroutines.launch

class TiketViewModel(
    private val ticketRepository: TicketRepository
) : ViewModel() {

    // Tanggal yang dipilih
    var tanggalDipilih by mutableStateOf(DateUtils.hariIni())
        private set

    // Daftar tiket + sisa kuota pada tanggal yang dipilih
    var tiketUiState: UiState<TicketListResponse> by mutableStateOf(UiState.Loading)
        private set

    // Pesan validasi tanggal
    var pesanTanggal: PesanUi? by mutableStateOf(null)
        private set

    init {
        muatTiket()
    }

    // Memuat jenis tiket & sisa kuota pada tanggal yang dipilih
    fun muatTiket() {
        tiketUiState = UiState.Loading
        viewModelScope.launch {
            tiketUiState = jalankanApi { ticketRepository.getTickets(tanggalDipilih) }
        }
    }

    fun pilihTanggal(millis: Long?) {
        // tanggal wajib dipilih
        if (millis == null) {
            pesanTanggal = PesanUi.Resource(R.string.error_tanggal_kosong)
            return
        }
        // hanya hari ini sampai H+10
        if (!DateUtils.dalamRentang(millis)) {
            pesanTanggal = PesanUi.Resource(R.string.error_tanggal_rentang)
            return
        }

        pesanTanggal = null
        tanggalDipilih = DateUtils.keFormatApi(millis)
        muatTiket()
    }

    fun hapusPesanTanggal() {
        pesanTanggal = null
    }
}