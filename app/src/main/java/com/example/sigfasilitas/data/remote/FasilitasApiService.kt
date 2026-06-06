package com.example.sigfasilitas.data.remote

import com.example.sigfasilitas.data.model.FasilitasListResponse
import com.example.sigfasilitas.data.model.FasilitasRequest
import com.example.sigfasilitas.data.model.FasilitasSingleResponse
import com.example.sigfasilitas.data.model.LoginRequest
import com.example.sigfasilitas.data.model.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

import retrofit2.http.*

interface FasilitasApiService {

    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/kecamatan")
    suspend fun getKecamatan(): Response<com.example.sigfasilitas.data.model.KecamatanResponse>

    @GET("api/fasilitas")
    suspend fun getFasilitas(
        @Query("jenis") jenis: String? = null
    ): Response<FasilitasListResponse>

    @POST("api/fasilitas")
    suspend fun createFasilitas(
        @Body request: FasilitasRequest
    ): Response<FasilitasSingleResponse>

    @PUT("api/fasilitas/{id}")
    suspend fun updateFasilitas(
        @Path("id") id: Int,
        @Body request: FasilitasRequest
    ): Response<FasilitasSingleResponse>

    @DELETE("api/fasilitas/{id}")
    suspend fun deleteFasilitas(
        @Path("id") id: Int
    ): Response<com.example.sigfasilitas.data.model.BaseResponse>

    @GET("api/stats")
    suspend fun getStats(): Response<com.example.sigfasilitas.data.model.StatsResponse>

    @GET("api/fasilitas/{id}/ratings")
    suspend fun getRatings(
        @Path("id") id: Int
    ): Response<com.example.sigfasilitas.data.model.RatingListResponse>

    @POST("api/fasilitas/{id}/ratings")
    suspend fun createRating(
        @Path("id") id: Int,
        @Body request: com.example.sigfasilitas.data.model.RatingRequest
    ): Response<com.example.sigfasilitas.data.model.BaseResponse>
}
