package com.example.tixzoo.repositori


import com.example.tixzoo.apiservice.ApiService
import com.example.tixzoo.modeldata.ApiResponse
import com.example.tixzoo.modeldata.CreateTicketRequest
import com.example.tixzoo.modeldata.Ticket
import com.example.tixzoo.modeldata.TicketListResponse
import com.example.tixzoo.modeldata.UpdateTicketRequest
import com.example.tixzoo.modeldata.keApiResponse

class TicketRepository(
    private val apiService: ApiService
) {

    // Daftar jenis tiket + sisa kuota pada tanggal tertentu (format YYYY-MM-DD)
    suspend fun getTickets(tanggal: String? = null): ApiResponse<TicketListResponse> =
        apiService.getTickets(tanggal).keApiResponse()

    // Admin menambah jenis tiket
    suspend fun createTicket(request: CreateTicketRequest): ApiResponse<Ticket> =
        apiService.createTicket(request).keApiResponse()

    // Admin mengubah harga dan/atau kuota harian
    suspend fun updateTicket(ticketId: Int, request: UpdateTicketRequest): ApiResponse<Ticket> =
        apiService.updateTicket(ticketId, request).keApiResponse()

    //Admin menghapus jenis tiket (ditolak jika masih ada pesanan aktif)
    suspend fun deleteTicket(ticketId: Int): ApiResponse<Unit> =
        apiService.deleteTicket(ticketId).keApiResponse()
}