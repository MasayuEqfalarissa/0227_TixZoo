package com.example.tixzoo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.CreateTicketRequest
import com.example.tixzoo.modeldata.Ticket
import com.example.tixzoo.modeldata.TicketListResponse
import com.example.tixzoo.modeldata.UpdateTicketRequest
import com.example.tixzoo.repositori.TicketRepository
import com.example.tixzoo.utils.DateUtils
import kotlinx.coroutines.launch

// Isi form tambah / ubah tiket
data class FormTiket(
    val jenisTiket: String = "",
    val harga: String = "",
    val kuotaHarian: String = ""
)

class KelolaTiketViewModel(
    private val ticketRepository: TicketRepository
) : ViewModel() {

    // Tanggal untuk melihat sisa kuota
    var tanggalDipilih by mutableStateOf(DateUtils.hariIni())
        private set
    var pesanTanggal: PesanUi? by mutableStateOf(null)
        private set

    // Daftar tiket + sisa kuota
    var tiketUiState: UiState<TicketListResponse> by mutableStateOf(UiState.Loading)
        private set

    // Form tiket & id tiket yang diubah
    var formTiket by mutableStateOf(FormTiket())
        private set
    var tiketDiubahId: Int? by mutableStateOf(null)
        private set

    // Status memuat data tiket yang akan diubah
    var muatFormUiState: UiState<Ticket> by mutableStateOf(UiState.Idle)
        private set

    // Status simpan & hapus
    var simpanUiState: UiState<Ticket> by mutableStateOf(UiState.Idle)
        private set
    var hapusUiState: UiState<Unit> by mutableStateOf(UiState.Idle)
        private set

    // Jenis tiket yang belum terdaftar
    val jenisTersedia: List<String>
        get() {
            val terdaftar = (tiketUiState as? UiState.Success)?.data?.tiket
                ?.map { it.jenis_tiket }.orEmpty()
            return JENIS_TIKET.filter { it !in terdaftar }
        }

    init {
        muatTiket()
    }

    // Memuat daftar tiket + sisa kuota pada tanggal yang dipilih
    fun muatTiket() {
        tiketUiState = UiState.Loading
        viewModelScope.launch {
            tiketUiState = jalankanApi { ticketRepository.getTickets(tanggalDipilih) }
        }
    }

    // Tanggal dari DatePicker (hari ini s.d. H+10)
    fun pilihTanggal(millis: Long?) {
        if (millis == null) {
            pesanTanggal = PesanUi.Resource(R.string.error_tanggal_kosong)
            return
        }
        if (!DateUtils.dalamRentang(millis)) {
            pesanTanggal = PesanUi.Resource(R.string.error_tanggal_rentang)
            return
        }
        pesanTanggal = null
        tanggalDipilih = DateUtils.keFormatApi(millis)
        muatTiket()
    }

    // Menyiapkan form tambah tiket
    fun mulaiTambah() {
        tiketDiubahId = null
        formTiket = FormTiket(jenisTiket = jenisTersedia.firstOrNull().orEmpty())
        simpanUiState = UiState.Idle
    }

    // Menyiapkan form ubah tiket
    fun mulaiUbah(tiket: Ticket) {
        tiketDiubahId = tiket.ticket_id
        formTiket = FormTiket(
            jenisTiket = tiket.jenis_tiket,
            harga = tiket.harga.toLong().toString(),
            kuotaHarian = tiket.kuota_harian.toString()
        )
        simpanUiState = UiState.Idle
    }

    // Menyiapkan form ubah dari id tiket (data tiket diambil dari daftar tiket)
    fun mulaiUbahDariId(ticketId: Int) {
        muatFormUiState = UiState.Loading
        viewModelScope.launch {
            when (val hasil = jalankanApi { ticketRepository.getTickets() }) {
                is UiState.Success -> {
                    val tiket = hasil.data.tiket.find { it.ticket_id == ticketId }
                    if (tiket != null) {
                        mulaiUbah(tiket)
                        muatFormUiState = UiState.Success(tiket)
                    } else {
                        muatFormUiState = UiState.Error(PesanUi.Resource(R.string.error_umum))
                    }
                }
                is UiState.Error -> muatFormUiState = hasil
                else -> Unit
            }
        }
    }

    // Mengubah isi form
    fun ubahForm(form: FormTiket) {
        formTiket = form
        if (simpanUiState is UiState.Error) simpanUiState = UiState.Idle
    }

    // Simpan tiket dengan validasi
    fun simpan() {
        if (simpanUiState is UiState.Loading) return
        val jenisTiket = formTiket.jenisTiket.trim()
        val hargaTeks = formTiket.harga.trim()
        val kuotaTeks = formTiket.kuotaHarian.trim()

        // jenis tiket, harga, dan kuota harian wajib diisi
        if (jenisTiket.isEmpty() || hargaTeks.isEmpty() || kuotaTeks.isEmpty()) {
            simpanUiState = UiState.Error(PesanUi.Resource(R.string.error_tiket_kosong))
            return
        }
        // harga dan kuota harus angka lebih dari 0
        val harga = hargaTeks.toIntOrNull()
        val kuota = kuotaTeks.toIntOrNull()
        if (harga == null || harga <= 0 || kuota == null || kuota <= 0) {
            simpanUiState = UiState.Error(PesanUi.Resource(R.string.error_harga_kuota))
            return
        }

        simpanUiState = UiState.Loading
        viewModelScope.launch {
            val id = tiketDiubahId
            val hasil = jalankanApi {
                if (id == null) {
                    // Tambah: jenis tiket, harga, kuota
                    ticketRepository.createTicket(
                        CreateTicketRequest(jenis_tiket = jenisTiket, harga = harga, kuota_harian = kuota)
                    )
                } else {
                    // Ubah: hanya harga dan kuota harian
                    ticketRepository.updateTicket(
                        id,
                        UpdateTicketRequest(harga = harga, kuota_harian = kuota)
                    )
                }
            }
            simpanUiState = hasil
            if (hasil is UiState.Success) muatTiket()
        }
    }

    // Hapus tiket (dipanggil setelah konfirmasi dialog)
    fun hapus(ticketId: Int) {
        if (hapusUiState is UiState.Loading) return
        hapusUiState = UiState.Loading
        viewModelScope.launch {
            val hasil = jalankanAksi { ticketRepository.deleteTicket(ticketId) }
            hapusUiState = hasil
            if (hasil is UiState.Success) muatTiket()
        }
    }

    // Menghapus pesan setelah ditampilkan
    fun hapusPesan() {
        pesanTanggal = null
        if (simpanUiState !is UiState.Loading) simpanUiState = UiState.Idle
        if (hapusUiState !is UiState.Loading) hapusUiState = UiState.Idle
    }

    companion object {
        // Nilai jenis tiket sesuai database
        const val JENIS_ANAK = "Anak"
        const val JENIS_DEWASA = "Dewasa"
        val JENIS_TIKET = listOf(JENIS_ANAK, JENIS_DEWASA)
    }
}