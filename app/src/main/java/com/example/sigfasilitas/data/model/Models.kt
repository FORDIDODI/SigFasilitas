package com.example.sigfasilitas.data.model

import com.google.gson.annotations.SerializedName

// ─── Fasilitas (sudah ada sebelumnya) ───
data class Fasilitas(
    @SerializedName("id")        val id: Int,
    @SerializedName("nama")      val nama: String,
    @SerializedName("jenis")     val jenis: String,
    @SerializedName("alamat")    val alamat: String?,
    @SerializedName("latitude")  val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
)

data class FasilitasRequest(
    @SerializedName("nama")      val nama: String,
    @SerializedName("jenis")     val jenis: String,
    @SerializedName("alamat")    val alamat: String,
    @SerializedName("latitude")  val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
)

data class FasilitasListResponse(
    @SerializedName("status")  val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("total")   val total: Int,
    @SerializedName("data")    val data: List<Fasilitas>,
)

data class FasilitasSingleResponse(
    @SerializedName("status")  val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: Fasilitas,
)

// ─── Auth ───
data class User(
    @SerializedName("id")           val id: Int,
    @SerializedName("username")     val username: String,
    @SerializedName("nama_lengkap") val namaLengkap: String?,
    @SerializedName("role")         val role: String, // "admin" | "user"
)

data class LoginRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
)

data class LoginResponse(
    @SerializedName("status")  val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: User,
)
