package com.example.sigfasilitas.ui.viewmodel

import android.app.Application
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sigfasilitas.data.model.Fasilitas
import com.example.sigfasilitas.data.model.FasilitasRequest
import com.example.sigfasilitas.data.model.User
import com.example.sigfasilitas.data.repository.ApiResult
import com.example.sigfasilitas.data.repository.FasilitasRepository
import com.example.sigfasilitas.util.LocationHelper
import com.example.sigfasilitas.util.LocationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ─── Auth State ───
data class AuthUiState(
    val user          : User?   = null,
    val isLoading     : Boolean = false,
    val errorMessage  : String? = null,
)

// ─── Fasilitas State ───
data class FasilitasUiState(
    val fasilitasList  : List<Fasilitas> = emptyList(),
    val isLoading      : Boolean = false,
    val errorMessage   : String? = null,
    val successMessage : String? = null,
)

// ─── Location State ───
data class LocationUiState(
    val latitude     : Double?  = null,
    val longitude    : Double?  = null,
    val isLoadingGps : Boolean  = false,
    val errorMessage : String?  = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository     = FasilitasRepository()
    private val locationHelper = LocationHelper(application)

    private val _authState = MutableStateFlow(AuthUiState())
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _uiState = MutableStateFlow(FasilitasUiState())
    val uiState: StateFlow<FasilitasUiState> = _uiState.asStateFlow()

    private val _locationState = MutableStateFlow(LocationUiState())
    val locationState: StateFlow<LocationUiState> = _locationState.asStateFlow()

    // ─── LOGIN ───
    fun login(username: String, password: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, errorMessage = null)
            when (val result = repository.login(username, password)) {
                is ApiResult.Success -> {
                    _authState.value = AuthUiState(user = result.data)
                    if (result.data.role == "admin") loadFasilitas()
                }
                is ApiResult.Error -> {
                    _authState.value = _authState.value.copy(
                        isLoading    = false,
                        errorMessage = result.message,
                    )
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    fun logout() {
        _authState.value = AuthUiState()
        _uiState.value   = FasilitasUiState()
        _locationState.value = LocationUiState()
    }

    // ─── FASILITAS ───
    fun loadFasilitas(jenis: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = repository.getFasilitas(jenis)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        fasilitasList = result.data,
                        isLoading     = false,
                    )
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading    = false,
                        errorMessage = result.message,
                    )
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    fun createFasilitas(nama: String, jenis: String, alamat: String, onDone: () -> Unit = {}) {
        val loc = _locationState.value
        if (loc.latitude == null || loc.longitude == null) {
            _uiState.value = _uiState.value.copy(errorMessage = "Ambil lokasi GPS terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, successMessage = null)
            val request = FasilitasRequest(
                nama      = nama.trim(),
                jenis     = jenis,
                alamat    = alamat.trim(),
                latitude  = loc.latitude,
                longitude = loc.longitude,
            )
            when (val result = repository.createFasilitas(request)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading      = false,
                        successMessage = "\"${result.data.nama}\" berhasil ditambahkan!",
                    )
                    loadFasilitas()
                    clearLocation()
                    onDone()
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading    = false,
                        errorMessage = result.message,
                    )
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    // ─── GPS ───
    fun fetchLocation() {
        if (!locationHelper.hasLocationPermission()) {
            _locationState.value = _locationState.value.copy(errorMessage = "Izin lokasi diperlukan.")
            return
        }
        viewModelScope.launch {
            _locationState.value = _locationState.value.copy(isLoadingGps = true, errorMessage = null)
            try {
                val loc: LocationResult = locationHelper.getCurrentLocation()
                _locationState.value = LocationUiState(latitude = loc.latitude, longitude = loc.longitude)
            } catch (e: Exception) {
                _locationState.value = _locationState.value.copy(
                    isLoadingGps = false,
                    errorMessage = e.message ?: "Gagal mengambil lokasi.",
                )
            }
        }
    }

    fun clearLocation() { _locationState.value = LocationUiState() }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
        _authState.value = _authState.value.copy(errorMessage = null)
    }
}
