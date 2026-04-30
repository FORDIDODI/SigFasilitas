package com.example.sigfasilitas.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class LocationResult(
    val latitude: Double,
    val longitude: Double,
)

class LocationHelper(private val context: Context) {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    /**
     * Cek apakah izin lokasi sudah diberikan
     */
    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Ambil lokasi saat ini menggunakan Fused Location Provider
     * Menggunakan suspend function untuk kemudahan di coroutine
     */
    suspend fun getCurrentLocation(): LocationResult {
        if (!hasLocationPermission()) {
            throw SecurityException("Izin lokasi belum diberikan.")
        }

        return suspendCancellableCoroutine { continuation ->
            val locationRequest = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                1000L
            ).apply {
                setMaxUpdates(1)
                setWaitForAccurateLocation(true)
                setMinUpdateIntervalMillis(500L)
            }.build()

            val callback = object : LocationCallback() {
                override fun onLocationResult(result: com.google.android.gms.location.LocationResult) {
                    fusedClient.removeLocationUpdates(this)
                    val loc = result.lastLocation
                    if (loc != null) {
                        continuation.resume(LocationResult(loc.latitude, loc.longitude))
                    } else {
                        continuation.resumeWithException(Exception("Lokasi tidak dapat ditemukan."))
                    }
                }

                override fun onLocationAvailability(availability: LocationAvailability) {
                    if (!availability.isLocationAvailable) {
                        fusedClient.removeLocationUpdates(this)
                        continuation.resumeWithException(
                            Exception("GPS tidak tersedia. Pastikan GPS diaktifkan.")
                        )
                    }
                }
            }

            try {
                fusedClient.requestLocationUpdates(
                    locationRequest,
                    callback,
                    Looper.getMainLooper()
                )
                continuation.invokeOnCancellation {
                    fusedClient.removeLocationUpdates(callback)
                }
            } catch (e: SecurityException) {
                continuation.resumeWithException(e)
            }
        }
    }
}
