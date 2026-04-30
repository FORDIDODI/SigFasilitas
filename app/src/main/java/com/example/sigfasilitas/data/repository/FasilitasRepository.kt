package com.example.sigfasilitas.data.repository

import com.example.sigfasilitas.data.model.Fasilitas
import com.example.sigfasilitas.data.model.FasilitasRequest
import com.example.sigfasilitas.data.model.LoginRequest
import com.example.sigfasilitas.data.model.User
import com.example.sigfasilitas.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
    object Loading : ApiResult<Nothing>()
}

class FasilitasRepository {
    private val api = RetrofitClient.fasilitasService

    suspend fun login(username: String, password: String): ApiResult<User> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.login(LoginRequest(username, password))
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.status == 200) {
                        ApiResult.Success(body.data)
                    } else {
                        ApiResult.Error(body?.message ?: "Login gagal", response.code())
                    }
                } else {
                    val code = response.code()
                    val msg = when (code) {
                        401 -> "Username atau password salah."
                        else -> "Error: HTTP $code"
                    }
                    ApiResult.Error(msg, code)
                }
            } catch (e: java.net.UnknownHostException) {
                ApiResult.Error("Tidak dapat terhubung ke server.")
            } catch (e: java.net.SocketTimeoutException) {
                ApiResult.Error("Koneksi timeout. Coba lagi.")
            } catch (e: Exception) {
                ApiResult.Error("Kesalahan: ${e.localizedMessage}")
            }
        }
    }

    suspend fun getFasilitas(jenis: String? = null): ApiResult<List<Fasilitas>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getFasilitas(jenis)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.status == 200) ApiResult.Success(body.data)
                    else ApiResult.Error(body?.message ?: "Gagal", response.code())
                } else {
                    ApiResult.Error("HTTP Error: ${response.code()}", response.code())
                }
            } catch (e: java.net.UnknownHostException) {
                ApiResult.Error("Tidak dapat terhubung ke server.")
            } catch (e: java.net.SocketTimeoutException) {
                ApiResult.Error("Koneksi timeout.")
            } catch (e: Exception) {
                ApiResult.Error("Kesalahan: ${e.localizedMessage}")
            }
        }
    }

    suspend fun createFasilitas(request: FasilitasRequest): ApiResult<Fasilitas> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.createFasilitas(request)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.status == 201) ApiResult.Success(body.data)
                    else ApiResult.Error(body?.message ?: "Gagal", response.code())
                } else {
                    ApiResult.Error("HTTP Error: ${response.code()}", response.code())
                }
            } catch (e: java.net.UnknownHostException) {
                ApiResult.Error("Tidak dapat terhubung ke server.")
            } catch (e: java.net.SocketTimeoutException) {
                ApiResult.Error("Koneksi timeout.")
            } catch (e: Exception) {
                ApiResult.Error("Kesalahan: ${e.localizedMessage}")
            }
        }
    }
}
