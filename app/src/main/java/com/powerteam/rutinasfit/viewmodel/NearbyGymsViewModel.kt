package com.powerteam.rutinasfit.viewmodel

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/* ─── Modelo de datos de un gimnasio cercano ─── */
data class NearbyGym(
    val name: String,
    val address: String,
    val rating: Double,
    val userRatingsTotal: Int,
    val lat: Double,
    val lng: Double,
    val isOpen: Boolean?,          // null = no disponible
    val photoReference: String?,   // para cargar foto con Places Photos API
    val placeId: String
)

/* ─── Estado de la UI ─── */
data class GymsUiState(
    val isLoading: Boolean = false,
    val gyms: List<NearbyGym> = emptyList(),
    val errorMessage: String? = null,
    val userLat: Double? = null,
    val userLng: Double? = null,
    val permissionNeeded: Boolean = false,
    val radiusKm: Float = 2f          // radio por defecto 2 km
)

class NearbyGymsViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "NearbyGymsVM"
        private const val API_KEY = "AIzaSyARbPo1-v9ypcgiXHqdY-51Cuj5Iuxoh6Q"
    }

    val uiState = mutableStateOf(GymsUiState())

    private val fusedClient =
        LocationServices.getFusedLocationProviderClient(application)

    /* Actualizar radio y recargar */
    fun setRadius(km: Float) {
        uiState.value = uiState.value.copy(radiusKm = km)
    }

    /* Llamar después de que se conceda el permiso */
    fun loadGyms() {
        val ctx = getApplication<Application>()
        val hasFine = ContextCompat.checkSelfPermission(
            ctx, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            ctx, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            uiState.value = uiState.value.copy(permissionNeeded = true)
            return
        }

        uiState.value = uiState.value.copy(isLoading = true, errorMessage = null, permissionNeeded = false)

        try {
            fusedClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                CancellationTokenSource().token
            ).addOnSuccessListener { location ->
                if (location != null) {
                    uiState.value = uiState.value.copy(
                        userLat = location.latitude,
                        userLng = location.longitude
                    )
                    fetchNearbyGyms(location.latitude, location.longitude)
                } else {
                    // Fallback: Chiclayo, Perú
                    uiState.value = uiState.value.copy(userLat = -6.7714, userLng = -79.8409)
                    fetchNearbyGyms(-6.7714, -79.8409)
                }
            }.addOnFailureListener { e ->
                Log.e(TAG, "Error obteniendo ubicación", e)
                // Fallback
                uiState.value = uiState.value.copy(userLat = -6.7714, userLng = -79.8409)
                fetchNearbyGyms(-6.7714, -79.8409)
            }
        } catch (e: SecurityException) {
            uiState.value = uiState.value.copy(
                isLoading = false,
                permissionNeeded = true
            )
        }
    }

    private fun fetchNearbyGyms(lat: Double, lng: Double) {
        val radiusMeters = (uiState.value.radiusKm * 1000).toInt()
        viewModelScope.launch {
            try {
                val gyms = withContext(Dispatchers.IO) {
                    nearbySearchHttp(lat, lng, radiusMeters)
                }
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    gyms = gyms,
                    errorMessage = if (gyms.isEmpty()) "No se encontraron gimnasios cercanos" else null
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error buscando gimnasios", e)
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error al buscar gimnasios: ${e.localizedMessage}"
                )
            }
        }
    }

    /* Google Places Nearby Search (legacy, simple HTTP) */
    private fun nearbySearchHttp(lat: Double, lng: Double, radiusMeters: Int): List<NearbyGym> {
        val urlStr = "https://maps.googleapis.com/maps/api/place/nearbysearch/json" +
                "?location=$lat,$lng" +
                "&radius=$radiusMeters" +
                "&type=gym" +
                "&keyword=gimnasio+gym" +
                "&language=es" +
                "&key=$API_KEY"

        val connection = URL(urlStr).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 15_000
        connection.readTimeout = 15_000

        return try {
            val responseCode = connection.responseCode
            if (responseCode != 200) {
                Log.e(TAG, "HTTP $responseCode")
                emptyList()
            } else {
                val body = connection.inputStream.bufferedReader().readText()
                parseNearbyResults(body)
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun parseNearbyResults(json: String): List<NearbyGym> {
        val root = JSONObject(json)
        val status = root.optString("status")
        if (status != "OK" && status != "ZERO_RESULTS") {
            Log.w(TAG, "Places API status: $status – ${root.optString("error_message")}")
        }
        val results = root.optJSONArray("results") ?: return emptyList()

        return (0 until results.length()).map { i ->
            val place = results.getJSONObject(i)
            val geo = place.getJSONObject("geometry").getJSONObject("location")

            val photoRef = place.optJSONArray("photos")
                ?.optJSONObject(0)
                ?.optString("photo_reference")

            NearbyGym(
                name = place.optString("name", "Sin nombre"),
                address = place.optString("vicinity", ""),
                rating = place.optDouble("rating", 0.0),
                userRatingsTotal = place.optInt("user_ratings_total", 0),
                lat = geo.getDouble("lat"),
                lng = geo.getDouble("lng"),
                isOpen = place.optJSONObject("opening_hours")?.optBoolean("open_now"),
                photoReference = photoRef,
                placeId = place.optString("place_id", "")
            )
        }.sortedByDescending { it.rating }
    }

    /** Construye la URL de foto de Places */
    fun getPhotoUrl(photoReference: String, maxWidth: Int = 400): String {
        return "https://maps.googleapis.com/maps/api/place/photo" +
                "?maxwidth=$maxWidth" +
                "&photo_reference=$photoReference" +
                "&key=$API_KEY"
    }
}
