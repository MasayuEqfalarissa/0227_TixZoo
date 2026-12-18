package com.example.tixzoo.repositori


import com.example.tixzoo.apiservice.ApiService
import com.example.tixzoo.modeldata.ApiResponse
import com.example.tixzoo.modeldata.Feedback
import com.example.tixzoo.modeldata.FeedbackRequest
import com.example.tixzoo.modeldata.keApiResponse

class FeedbackRepository(
    private val apiService: ApiService
) {

    // Daftar ulasan (semua atau per zona)
    suspend fun getFeedbacks(zoneId: Int? = null): ApiResponse<List<Feedback>> =
        apiService.getFeedbacks(zoneId).keApiResponse()

    // Pengunjung mengirim rating & ulasan untuk sebuah zona
    suspend fun createFeedback(request: FeedbackRequest): ApiResponse<Feedback> =
        apiService.createFeedback(request).keApiResponse()
}