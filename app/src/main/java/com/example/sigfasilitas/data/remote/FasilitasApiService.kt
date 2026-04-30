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

interface FasilitasApiService {

    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/fasilitas")
    suspend fun getFasilitas(
        @Query("jenis") jenis: String? = null
    ): Response<FasilitasListResponse>

    @POST("api/fasilitas")
    suspend fun createFasilitas(
        @Body request: FasilitasRequest
    ): Response<FasilitasSingleResponse>
}
