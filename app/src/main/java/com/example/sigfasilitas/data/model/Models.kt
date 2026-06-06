package com.example.sigfasilitas.data.model

import com.google.gson.annotations.SerializedName

// ─── Fasilitas (sudah ada sebelumnya) ───
data class Fasilitas(
    @SerializedName("id")           val id: Int,
    @SerializedName("nama")         val nama: String,
    @SerializedName("jenis")        val jenis: String,
    @SerializedName("alamat")       val alamat: String?,
    @SerializedName("kecamatan_id") val kecamatanId: Int,
    @SerializedName("latitude")     val latitude: Double,
    @SerializedName("longitude")    val longitude: Double,
    @SerializedName("foto_url")     val fotoUrl: String?,
    @SerializedName("avg_rating")   val avgRating: Double?,
    @SerializedName("total_ulasan") val totalUlasan: Int = 0,
)

data class FasilitasRequest(
    @SerializedName("nama")         val nama: String,
    @SerializedName("jenis")        val jenis: String,
    @SerializedName("alamat")       val alamat: String,
    @SerializedName("kecamatan_id") val kecamatanId: Int,
    @SerializedName("latitude")     val latitude: Double,
    @SerializedName("longitude")    val longitude: Double,
    @SerializedName("foto_url")     val fotoUrl: String?,
)

data class Kecamatan(
    @SerializedName("id")   val id: Int,
    @SerializedName("nama") val nama: String,
)

data class KecamatanResponse(
    @SerializedName("status")  val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: List<Kecamatan>,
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

data class BaseResponse(
    @SerializedName("status")  val status: Int,
    @SerializedName("message") val message: String
)

data class Rating(
    @SerializedName("id")            val id: Int,
    @SerializedName("fasilitas_id")  val fasilitasId: Int,
    @SerializedName("nama_pengguna") val namaPengguna: String,
    @SerializedName("rating")        val rating: Int,
    @SerializedName("ulasan")        val ulasan: String?,
    @SerializedName("platform")      val platform: String,
    @SerializedName("created_at")    val createdAt: String,
)

data class RatingRequest(
    @SerializedName("nama_pengguna") val namaPengguna: String,
    @SerializedName("rating")        val rating: Int,
    @SerializedName("ulasan")        val ulasan: String,
    @SerializedName("platform")      val platform: String = "android"
)

data class RatingListResponse(
    @SerializedName("status")       val status: Int,
    @SerializedName("message")      val message: String,
    @SerializedName("avg_rating")   val avgRating: Double?,
    @SerializedName("total_ulasan") val totalUlasan: Int,
    @SerializedName("data")         val data: List<Rating>,
)

data class StatsResponse(
    @SerializedName("status")  val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data")    val data: StatsData
)

data class StatsData(
    @SerializedName("by_jenis")      val byJenis: List<TypeCount>,
    @SerializedName("top_kecamatan") val topKecamatan: List<KecamatanCount>
)

data class TypeCount(
    @SerializedName("jenis") val jenis: String,
    @SerializedName("total") val total: Int
)

data class KecamatanCount(
    @SerializedName("kecamatan") val kecamatan: String,
    @SerializedName("total")     val total: Int
)
