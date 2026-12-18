package com.example.tixzoo.repositori


import android.graphics.Bitmap
import com.example.tixzoo.apiservice.ApiService
import com.example.tixzoo.modeldata.ApiResponse
import com.example.tixzoo.modeldata.Booking
import com.example.tixzoo.modeldata.CreateBookingRequest
import com.example.tixzoo.modeldata.RescheduleRequest
import com.example.tixzoo.modeldata.keApiResponse

class BookingRepository(
    private val apiService: ApiService,
    private val qrFileStorage: QrFileStorage
) {

    // Pengunjung memesan tiket
    suspend fun createBooking(request: CreateBookingRequest): ApiResponse<Booking> =
        apiService.createBooking(request).keApiResponse()

    // Pembayaran: status Lunas + qr_code e-ticket diterbitkan
    suspend fun payBooking(bookingId: Int): ApiResponse<Booking> =
        apiService.payBooking(bookingId).keApiResponse()

    // Riwayat pesanan milik pengunjung yang login
    suspend fun getMyBookings(): ApiResponse<List<Booking>> =
        apiService.getMyBookings().keApiResponse()

    // Detail pesanan + e-ticket
    suspend fun getBookingDetail(bookingId: Int): ApiResponse<Booking> =
        apiService.getBookingDetail(bookingId).keApiResponse()

    // Reschedule ke tanggal baru
    suspend fun rescheduleBooking(bookingId: Int, tanggalBaru: String): ApiResponse<Booking> =
        apiService.rescheduleBooking(
            bookingId,
            RescheduleRequest(tanggal_kunjungan = tanggalBaru)
        ).keApiResponse()

    // Batalkan pesanan, file QR e-ticket ikut dihapus
    suspend fun cancelBooking(bookingId: Int): ApiResponse<Booking> {
        val hasil = apiService.cancelBooking(bookingId).keApiResponse()
        if (hasil.success) {
            qrFileStorage.hapusQr(bookingId)
        }
        return hasil
    }

    // Admin memantau transaksi + filter tanggal dan/atau status pesanan
    suspend fun getAllBookings(
        tanggal: String? = null,
        status: String? = null
    ): ApiResponse<List<Booking>> =
        apiService.getAllBookings(tanggal, status).keApiResponse()

    // Menyimpan gambar QR e-ticket ke file lokal
    suspend fun simpanQr(bookingId: Int, gambar: Bitmap) {
        qrFileStorage.simpanQr(bookingId, gambar)
    }

    // Membaca gambar QR e-ticket dari file lokal (null jika belum ada)
    suspend fun ambilQr(bookingId: Int): Bitmap? =
        qrFileStorage.ambilQr(bookingId)
}