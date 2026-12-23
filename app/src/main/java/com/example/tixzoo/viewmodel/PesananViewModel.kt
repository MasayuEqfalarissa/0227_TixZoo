package com.example.tixzoo.viewmodel

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.Booking
import com.example.tixzoo.modeldata.CreateBookingRequest
import com.example.tixzoo.modeldata.Ticket
import com.example.tixzoo.modeldata.TicketListResponse
import com.example.tixzoo.modeldata.TiketPesanan
import com.example.tixzoo.repositori.BookingRepository
import com.example.tixzoo.repositori.TicketRepository
import com.example.tixzoo.utils.DateUtils
import com.example.tixzoo.utils.QrCodeGenerator
import kotlinx.coroutines.launch

class PesananViewModel(
    private val bookingRepository: BookingRepository,
    private val ticketRepository: TicketRepository
) : ViewModel() {

    // Form pesan tiket
    // Tanggal kunjungan
    var tanggalKunjungan: String? by mutableStateOf(null)
        private set

    // Daftar tiket + sisa kuota pada tanggal kunjungan
    var tiketUiState: UiState<TicketListResponse> by mutableStateOf(UiState.Idle)
        private set

    // Jumlah tiket yang dipesan
    var jumlahTiket: Map<Int, Int> by mutableStateOf(emptyMap())
        private set

    var pesanUiState: UiState<Booking> by mutableStateOf(UiState.Idle)
        private set

    // Riwayat, detail, pembayaran
    var riwayatUiState: UiState<List<Booking>> by mutableStateOf(UiState.Loading)
        private set
    var detailUiState: UiState<Booking> by mutableStateOf(UiState.Loading)
        private set
    var bayarUiState: UiState<Booking> by mutableStateOf(UiState.Idle)
        private set

    var gambarQr: Bitmap? by mutableStateOf(null)
        private set

    // Reschedule & batalkan
    var rescheduleUiState: UiState<Booking> by mutableStateOf(UiState.Idle)
        private set
    var batalUiState: UiState<Booking> by mutableStateOf(UiState.Idle)
        private set

    // Pesan validasi tanggal (pesan tiket & reschedule)
    var pesanTanggal: PesanUi? by mutableStateOf(null)
        private set

    // Total harga dihitung otomatis dari harga x jumlah
    val totalHarga: Double
        get() {
            val daftar = (tiketUiState as? UiState.Success)?.data?.tiket ?: return 0.0
            return daftar.sumOf { tiket -> tiket.harga * (jumlahTiket[tiket.ticket_id] ?: 0) }
        }

    // Total tiket yang dipesan
    val totalTiket: Int
        get() = jumlahTiket.values.sum()

    // Menyiapkan form pesan tiket baru
    fun mulaiPesanBaru() {
        tanggalKunjungan = null
        tiketUiState = UiState.Idle
        jumlahTiket = emptyMap()
        pesanUiState = UiState.Idle
        pesanTanggal = null
    }

    // Pilih tanggal kunjungan  (hari ini s.d. H+10)
    fun pilihTanggalKunjungan(millis: Long?) {
        if (millis == null) {
            pesanTanggal = PesanUi.Resource(R.string.error_tanggal_kosong)
            return
        }
        if (!DateUtils.dalamRentang(millis)) {
            pesanTanggal = PesanUi.Resource(R.string.error_tanggal_rentang)
            return
        }
        pesanTanggal = null
        tanggalKunjungan = DateUtils.keFormatApi(millis)
        // Kuota berbeda tiap tanggal, jadi jumlah tiket dikosongkan lagi
        jumlahTiket = emptyMap()
        muatTiket()
    }

    // Memuat sisa kuota tiket pada tanggal kunjungan
    fun muatTiket() {
        val tanggal = tanggalKunjungan ?: return
        tiketUiState = UiState.Loading
        viewModelScope.launch {
            tiketUiState = jalankanApi { ticketRepository.getTickets(tanggal) }
        }
    }

    // jumlah tidak boleh melebihi sisa kuota
    fun tambahTiket(tiket: Ticket) {
        val sekarang = jumlahTiket[tiket.ticket_id] ?: 0
        if (sekarang >= tiket.sisa_kuota) return
        jumlahTiket = jumlahTiket + (tiket.ticket_id to sekarang + 1)
        if (pesanUiState is UiState.Error) pesanUiState = UiState.Idle
    }

    // jumlah tidak boleh kurang dari 0
    fun kurangiTiket(tiket: Ticket) {
        val sekarang = jumlahTiket[tiket.ticket_id] ?: 0
        if (sekarang <= 0) return
        jumlahTiket = jumlahTiket + (tiket.ticket_id to sekarang - 1)
    }

    // Kirim pesanan dengan validasi
    fun pesanTiket() {
        if (pesanUiState is UiState.Loading) return
        val tanggal = tanggalKunjungan

        // tanggal wajib dipilih
        if (tanggal == null) {
            pesanUiState = UiState.Error(PesanUi.Resource(R.string.error_tanggal_kosong))
            return
        }
        // tanggal hari ini s.d. H+10
        if (!DateUtils.dalamRentang(tanggal)) {
            pesanUiState = UiState.Error(PesanUi.Resource(R.string.error_tanggal_rentang))
            return
        }
        // minimal pesan 1 tiket
        if (totalTiket < MIN_TIKET) {
            pesanUiState = UiState.Error(PesanUi.Resource(R.string.error_minimal_tiket))
            return
        }

        // Hanya tiket dengan jumlah lebih dari 0 yang dikirim
        val daftarPesan = jumlahTiket
            .filter { it.value > 0 }
            .map { TiketPesanan(ticket_id = it.key, jumlah_tiket = it.value) }

        pesanUiState = UiState.Loading
        viewModelScope.launch {
            pesanUiState = jalankanApi {
                bookingRepository.createBooking(
                    CreateBookingRequest(tanggal_kunjungan = tanggal, tiket = daftarPesan)
                )
            }
        }
    }

    // Pembayaran: status Lunas + e-ticket QR diterbitkan
    fun bayar(bookingId: Int) {
        if (bayarUiState is UiState.Loading) return
        bayarUiState = UiState.Loading
        viewModelScope.launch {
            val hasil = jalankanApi { bookingRepository.payBooking(bookingId) }
            bayarUiState = hasil
            if (hasil is UiState.Success) detailUiState = UiState.Success(hasil.data)
        }
    }

    // Riwayat pesanan pengunjung
    fun muatRiwayat() {
        riwayatUiState = UiState.Loading
        viewModelScope.launch {
            riwayatUiState = jalankanApi { bookingRepository.getMyBookings() }
        }
    }

    // Detail pesanan + e-ticket
    fun muatDetail(bookingId: Int) {
        detailUiState = UiState.Loading
        gambarQr = null
        rescheduleUiState = UiState.Idle
        batalUiState = UiState.Idle
        pesanTanggal = null
        viewModelScope.launch {
            detailUiState = jalankanApi { bookingRepository.getBookingDetail(bookingId) }
        }
    }

    // Memuat ulang detail tanpa menghapus pesan (dipakai setelah pembayaran gagal)
    fun muatUlangDetail(bookingId: Int) {
        viewModelScope.launch {
            val hasil = jalankanApi { bookingRepository.getBookingDetail(bookingId) }
            if (hasil is UiState.Success) detailUiState = hasil
        }
    }

    fun muatQr(booking: Booking, ukuranPx: Int) {
        val kodeQr = booking.qr_code
        if (booking.status_pembayaran != STATUS_LUNAS ||
            booking.status_pesanan == STATUS_DIBATALKAN ||
            kodeQr.isNullOrEmpty()
        ) {
            gambarQr = null
            return
        }
        viewModelScope.launch {
            var gambar = bookingRepository.ambilQr(booking.booking_id)
            if (gambar == null) {
                gambar = QrCodeGenerator.buatQr(kodeQr, ukuranPx)
                gambar?.let { bookingRepository.simpanQr(booking.booking_id, it) }
            }
            gambarQr = gambar
        }
    }

    // Reschedule ke tanggal baru
    fun reschedule(booking: Booking, millis: Long?) {
        if (rescheduleUiState is UiState.Loading) return

        // tanggal baru wajib dipilih
        if (millis == null) {
            pesanTanggal = PesanUi.Resource(R.string.error_tanggal_kosong)
            return
        }
        // hari ini s.d. H+10
        if (!DateUtils.dalamRentang(millis)) {
            pesanTanggal = PesanUi.Resource(R.string.error_tanggal_rentang)
            return
        }
        val tanggalBaru = DateUtils.keFormatApi(millis)
        // tanggal baru tidak boleh sama dengan tanggal lama
        if (tanggalBaru == booking.tanggal_kunjungan) {
            pesanTanggal = PesanUi.Resource(R.string.error_tanggal_sama)
            return
        }

        pesanTanggal = null
        rescheduleUiState = UiState.Loading
        viewModelScope.launch {
            val hasil = jalankanApi {
                bookingRepository.rescheduleBooking(booking.booking_id, tanggalBaru)
            }
            rescheduleUiState = hasil
            if (hasil is UiState.Success) detailUiState = UiState.Success(hasil.data)
        }
    }

    // Batalkan pesanan
    fun batalkan(bookingId: Int) {
        if (batalUiState is UiState.Loading) return
        batalUiState = UiState.Loading
        viewModelScope.launch {
            val hasil = jalankanApi { bookingRepository.cancelBooking(bookingId) }
            batalUiState = hasil
            if (hasil is UiState.Success) {
                detailUiState = UiState.Success(hasil.data)
                gambarQr = null
            }
        }
    }

    fun hapusPesan() {
        pesanTanggal = null
        if (pesanUiState is UiState.Error) pesanUiState = UiState.Idle
        if (bayarUiState !is UiState.Loading) bayarUiState = UiState.Idle
        if (rescheduleUiState !is UiState.Loading) rescheduleUiState = UiState.Idle
        if (batalUiState !is UiState.Loading) batalUiState = UiState.Idle
    }

    companion object {
        // Minimal jumlah tiket dalam satu pesanan
        const val MIN_TIKET = 1

        // Nilai status sesuai database
        const val STATUS_MENUNGGU = "Menunggu Pembayaran"
        const val STATUS_LUNAS = "Lunas"
        const val STATUS_GAGAL = "Gagal"
        const val STATUS_AKTIF = "Aktif"
        const val STATUS_RESCHEDULE = "Reschedule"
        const val STATUS_DIBATALKAN = "Dibatalkan"

        // Tombol Bayar: menunggu pembayaran, belum dibatalkan, tanggal belum lewat
        fun bisaBayar(booking: Booking): Boolean =
            booking.status_pembayaran == STATUS_MENUNGGU &&
                    booking.status_pesanan != STATUS_DIBATALKAN &&
                    !DateUtils.sudahLewat(booking.tanggal_kunjungan)

        // Tombol Reschedule: Lunas, belum dibatalkan, tanggal belum lewat
        fun bisaReschedule(booking: Booking): Boolean =
            booking.status_pembayaran == STATUS_LUNAS &&
                    booking.status_pesanan != STATUS_DIBATALKAN &&
                    !DateUtils.sudahLewat(booking.tanggal_kunjungan)

        // Tombol Batalkan: belum dibatalkan, tanggal belum lewat
        fun bisaBatalkan(booking: Booking): Boolean =
            booking.status_pesanan != STATUS_DIBATALKAN &&
                    !DateUtils.sudahLewat(booking.tanggal_kunjungan)
    }
}