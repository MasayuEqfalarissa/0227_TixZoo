package com.example.tixzoo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tixzoo.modeldata.Booking
import com.example.tixzoo.repositori.BookingRepository
import com.example.tixzoo.utils.DateUtils
import kotlinx.coroutines.launch

class TransaksiViewModel(
    private val bookingRepository: BookingRepository
) : ViewModel() {

    // Filter tanggal kunjungan
    var filterTanggal: String? by mutableStateOf(null)
        private set

    // Filter status pesanan
    var filterStatus: String? by mutableStateOf(null)
        private set

    // Daftar transaksi
    var transaksiUiState: UiState<List<Booking>> by mutableStateOf(UiState.Loading)
        private set

    // Detail transaksi yang sedang dibuka
    var detailUiState: UiState<Booking> by mutableStateOf(UiState.Loading)
        private set

    init {
        muatTransaksi()
    }

    // Memuat transaksi sesuai filter yang aktif
    fun muatTransaksi() {
        transaksiUiState = UiState.Loading
        viewModelScope.launch {
            transaksiUiState = jalankanApi {
                bookingRepository.getAllBookings(tanggal = filterTanggal, status = filterStatus)
            }
        }
    }

    // Filter tanggal (tanpa batas H+10, termasuk tanggal yang sudah lewat)
    fun pilihFilterTanggal(millis: Long?) {
        filterTanggal = millis?.let { DateUtils.keFormatApi(it) }
        muatTransaksi()
    }

    fun hapusFilterTanggal() {
        filterTanggal = null
        muatTransaksi()
    }

    // Filter status pesanan
    fun pilihFilterStatus(status: String?) {
        filterStatus = status
        muatTransaksi()
    }

    // menghapus filter tanggal dan status
    fun resetFilter() {
        filterTanggal = null
        filterStatus = null
        muatTransaksi()
    }

    // Detail transaksi
    fun muatDetail(bookingId: Int) {
        detailUiState = UiState.Loading
        viewModelScope.launch {
            detailUiState = jalankanApi { bookingRepository.getBookingDetail(bookingId) }
        }
    }

    companion object {
        val PILIHAN_STATUS = listOf(
            PesananViewModel.STATUS_AKTIF,
            PesananViewModel.STATUS_RESCHEDULE,
            PesananViewModel.STATUS_DIBATALKAN
        )
    }
}