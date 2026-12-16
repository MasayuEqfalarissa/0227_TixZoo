package com.example.tixzoo.apiservice

import com.example.tixzoo.modeldata.ApiResponse
import com.example.tixzoo.modeldata.Booking
import com.example.tixzoo.modeldata.CreateBookingRequest
import com.example.tixzoo.modeldata.CreateTicketRequest
import com.example.tixzoo.modeldata.Feedback
import com.example.tixzoo.modeldata.FeedbackRequest
import com.example.tixzoo.modeldata.LoginRequest
import com.example.tixzoo.modeldata.LoginResponse
import com.example.tixzoo.modeldata.RefreshTokenRequest
import com.example.tixzoo.modeldata.RefreshTokenResponse
import com.example.tixzoo.modeldata.RegisterRequest
import com.example.tixzoo.modeldata.RescheduleRequest
import com.example.tixzoo.modeldata.Ticket
import com.example.tixzoo.modeldata.TicketListResponse
import com.example.tixzoo.modeldata.UpdateProfileRequest
import com.example.tixzoo.modeldata.UpdateTicketRequest
import com.example.tixzoo.modeldata.User
import com.example.tixzoo.modeldata.Zone
import com.example.tixzoo.modeldata.ZoneRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // AUTH
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<User>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginResponse>>

    @POST("auth/refresh-token")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<ApiResponse<RefreshTokenResponse>>

    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): Response<ApiResponse<Unit>>

    @PUT("auth/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<User>>

    //  ZONA
    @GET("zones")
    suspend fun getZones(@Query("search") search: String? = null): Response<ApiResponse<List<Zone>>>

    @GET("zones/{id}")
    suspend fun getZoneDetail(@Path("id") id: Int): Response<ApiResponse<Zone>>

    @POST("zones")
    suspend fun createZone(@Body request: ZoneRequest): Response<ApiResponse<Zone>>

    @PUT("zones/{id}")
    suspend fun updateZone(@Path("id") id: Int, @Body request: ZoneRequest): Response<ApiResponse<Zone>>

    @DELETE("zones/{id}")
    suspend fun deleteZone(@Path("id") id: Int): Response<ApiResponse<Unit>>

    //  TIKET
    @GET("tickets")
    suspend fun getTickets(@Query("tanggal") tanggal: String? = null): Response<ApiResponse<TicketListResponse>>

    @POST("tickets")
    suspend fun createTicket(@Body request: CreateTicketRequest): Response<ApiResponse<Ticket>>

    @PUT("tickets/{id}")
    suspend fun updateTicket(@Path("id") id: Int, @Body request: UpdateTicketRequest): Response<ApiResponse<Ticket>>

    @DELETE("tickets/{id}")
    suspend fun deleteTicket(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // PEMESANAN
    @POST("bookings")
    suspend fun createBooking(@Body request: CreateBookingRequest): Response<ApiResponse<Booking>>

    @GET("bookings/me")
    suspend fun getMyBookings(): Response<ApiResponse<List<Booking>>>

    @PUT("bookings/{id}/pay")
    suspend fun payBooking(@Path("id") id: Int): Response<ApiResponse<Booking>>

    @PUT("bookings/{id}/reschedule")
    suspend fun rescheduleBooking(@Path("id") id: Int, @Body request: RescheduleRequest): Response<ApiResponse<Booking>>

    @PUT("bookings/{id}/cancel")
    suspend fun cancelBooking(@Path("id") id: Int): Response<ApiResponse<Booking>>

    @GET("bookings")
    suspend fun getAllBookings(
        @Query("tanggal") tanggal: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<Booking>>>

    @GET("bookings/{id}")
    suspend fun getBookingDetail(@Path("id") id: Int): Response<ApiResponse<Booking>>

    //  ULASAN
    @GET("feedbacks")
    suspend fun getFeedbacks(@Query("zone_id") zoneId: Int? = null): Response<ApiResponse<List<Feedback>>>

    @POST("feedbacks")
    suspend fun createFeedback(@Body request: FeedbackRequest): Response<ApiResponse<Feedback>>
}