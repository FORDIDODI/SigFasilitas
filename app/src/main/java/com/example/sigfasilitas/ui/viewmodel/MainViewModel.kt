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
import android.net.Uri
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ─── Auth State ───
data class AuthUiState(
    val user          : User?   = null,
    val isLoading     : Boolean = false,
    val errorMessage  : String? = null,
)

// ─── Main Ui State ───
data class MainUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val fasilitasList: List<Fasilitas> = emptyList(),
    val kecamatanList: List<com.example.sigfasilitas.data.model.Kecamatan> = emptyList(),
    val editingFasilitas: Fasilitas? = null,
    val statsData: com.example.sigfasilitas.data.model.StatsData? = null,
    val searchQuery: String = "",
    val selectedKecamatanFilter: Int? = null,
    val selectedRadiusFilter: Float? = null // in km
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

    private val supabase = createSupabaseClient(
        supabaseUrl = "https://rmgcderbhhaoshhriocn.supabase.co",
        supabaseKey = "sb_publishable_COG7fMLgwb_JFY_iW5sVNg_UMq_SiHe"
    ) {
        install(Storage)
    }

    private val _authState = MutableStateFlow(AuthUiState())
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _locationState = MutableStateFlow(LocationUiState())
    val locationState: StateFlow<LocationUiState> = _locationState.asStateFlow()

    fun setEditingFasilitas(fasilitas: Fasilitas?) {
        _uiState.value = _uiState.value.copy(editingFasilitas = fasilitas)
    }

    // ─── LOGIN ───
    fun login(username: String, password: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, errorMessage = null)
            when (val result = repository.login(username, password)) {
                is ApiResult.Success -> {
                    _authState.value = AuthUiState(user = result.data)
                    if (result.data.role == "admin") {
                        loadFasilitas()
                        loadKecamatan()
                    }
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
        _uiState.value   = MainUiState()
        _locationState.value = LocationUiState()
    }

    // ─── FASILITAS ───
    fun loadKecamatan() {
        viewModelScope.launch {
            when (val result = repository.getKecamatan()) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(kecamatanList = result.data)
                }
                else -> Unit
            }
        }
    }

    fun loadFasilitas(jenis: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = repository.getFasilitas(jenis)
            when (result) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading      = false,
                        fasilitasList  = result.data,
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

    fun fetchStats() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val result = repository.getStats()) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, statsData = result.data)
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                }
                else -> {}
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun onKecamatanFilterChanged(kecamatanId: Int?) {
        _uiState.value = _uiState.value.copy(selectedKecamatanFilter = kecamatanId)
    }

    fun onRadiusFilterChanged(radius: Float?) {
        _uiState.value = _uiState.value.copy(selectedRadiusFilter = radius)
    }

    fun createFasilitas(nama: String, jenis: String, alamat: String, kecamatanId: Int, fotoUrl: String? = null, onDone: () -> Unit = {}) {
        val loc = _locationState.value
        if (loc.latitude == null || loc.longitude == null) {
            _uiState.value = _uiState.value.copy(errorMessage = "Ambil lokasi GPS terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, successMessage = null)
            val request = FasilitasRequest(
                nama        = nama.trim(),
                jenis       = jenis,
                alamat      = alamat.trim(),
                kecamatanId = kecamatanId,
                latitude    = loc.latitude,
                longitude   = loc.longitude,
                fotoUrl     = fotoUrl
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

    fun updateFasilitas(id: Int, nama: String, jenis: String, alamat: String, kecamatanId: Int, latitude: Double, longitude: Double, fotoUrl: String?, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, successMessage = null)
            val request = FasilitasRequest(
                nama        = nama.trim(),
                jenis       = jenis,
                alamat      = alamat.trim(),
                kecamatanId = kecamatanId,
                latitude    = latitude,
                longitude   = longitude,
                fotoUrl     = fotoUrl
            )
            when (val result = repository.updateFasilitas(id, request)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading      = false,
                        successMessage = "Data berhasil diperbarui!"
                    )
                    loadFasilitas()
                    onDone()
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    fun deleteFasilitas(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = repository.deleteFasilitas(id)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading      = false,
                        successMessage = "Data berhasil dihapus!"
                    )
                    loadFasilitas()
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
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

    // ─── UPLOAD SUPABASE ───
    fun uploadImageToSupabase(uri: Uri, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val context = getApplication<Application>()
                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()

                if (bytes == null) {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Gagal membaca file.")
                    onResult(null)
                    return@launch
                }

                val fileName = "fasilitas_${System.currentTimeMillis()}.jpg"
                android.util.Log.d("SUPABASE_UPLOAD", "Memulai upload: $fileName")
                
                val bucket = supabase.storage["fasilitas"]
                
                bucket.upload(fileName, bytes) {
                    upsert = true
                }

                val publicUrl = bucket.publicUrl(fileName)
                android.util.Log.d("SUPABASE_UPLOAD", "Upload Berhasil! URL: $publicUrl")
                onResult(publicUrl)
            } catch (e: Exception) {
                android.util.Log.e("SUPABASE_UPLOAD", "Upload Gagal Total!", e)
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Upload Gagal: ${e.localizedMessage}")
                onResult(null)
            }
        }
    }

    fun getRatings(id: Int, callback: (com.example.sigfasilitas.data.model.RatingListResponse?) -> Unit) {
        viewModelScope.launch {
            when (val result = repository.getRatings(id)) {
                is ApiResult.Success -> callback(result.data)
                else -> callback(null)
            }
        }
    }
    
    fun submitRating(id: Int, name: String, rating: Int, ulasan: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val request = com.example.sigfasilitas.data.model.RatingRequest(
                namaPengguna = name,
                rating       = rating,
                ulasan       = ulasan
            )
            when (val result = repository.createRating(id, request)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, successMessage = result.data)
                    onDone()
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                }
                else -> {}
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
        _authState.value = _authState.value.copy(errorMessage = null)
    }
}
