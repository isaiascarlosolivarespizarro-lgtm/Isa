package com.pasajero.app.data.repository

import com.pasajero.app.BuildConfig
import com.pasajero.app.data.model.GeoPoint
import com.pasajero.app.data.model.Place
import com.pasajero.app.data.model.PlaceType
import com.pasajero.app.data.model.Route
import com.pasajero.app.data.remote.GeoapifyApi
import com.pasajero.app.data.remote.RetrofitClient
import com.pasajero.app.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Wraps the Geoapify endpoints (Autocomplete, Geocoding, Reverse, Routing) and
 * maps DTOs into clean domain models.
 */
class GeoapifyRepository(
    private val api: GeoapifyApi = RetrofitClient.geoapify,
    private val apiKey: String = BuildConfig.GEOAPIFY_API_KEY
) {

    suspend fun autocomplete(query: String, bias: GeoPoint? = null): Resource<List<Place>> =
        withContext(Dispatchers.IO) {
            try {
                val biasParam = bias?.let { "proximity:${it.longitude},${it.latitude}" }
                val response = api.autocomplete(text = query, bias = biasParam, apiKey = apiKey)
                val places = response.features.mapNotNull { feature ->
                    val p = feature.properties ?: return@mapNotNull null
                    val lat = p.lat ?: return@mapNotNull null
                    val lon = p.lon ?: return@mapNotNull null
                    Place(
                        id = p.placeId ?: "$lat,$lon",
                        title = p.addressLine1 ?: p.name ?: p.formatted ?: query,
                        subtitle = p.addressLine2 ?: p.city ?: p.country ?: "",
                        point = GeoPoint(lat, lon),
                        type = PlaceType.SEARCH
                    )
                }
                Resource.Success(places)
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Error de autocompletado")
            }
        }

    suspend fun reverseGeocode(point: GeoPoint): Resource<Place> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.reverse(point.latitude, point.longitude, apiKey = apiKey)
                val p = response.features.firstOrNull()?.properties
                    ?: return@withContext Resource.Error("Sin resultados")
                Resource.Success(
                    Place(
                        id = p.placeId ?: "${point.latitude},${point.longitude}",
                        title = p.addressLine1 ?: p.formatted ?: "Ubicación actual",
                        subtitle = p.addressLine2 ?: p.city ?: "",
                        point = point,
                        type = PlaceType.SEARCH
                    )
                )
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Error de geocodificación")
            }
        }

    suspend fun route(origin: GeoPoint, destination: GeoPoint): Resource<Route> =
        withContext(Dispatchers.IO) {
            try {
                val waypoints =
                    "${origin.latitude},${origin.longitude}|${destination.latitude},${destination.longitude}"
                val response = api.routing(waypoints = waypoints, apiKey = apiKey)
                val feature = response.features.firstOrNull()
                    ?: return@withContext Resource.Error("No se encontró ruta")
                val props = feature.properties
                val points = parseLinePoints(feature.geometry?.coordinates)
                Resource.Success(
                    Route(
                        points = points,
                        distanceMeters = props?.distance ?: 0.0,
                        durationSeconds = props?.time ?: 0.0
                    )
                )
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Error al calcular la ruta")
            }
        }

    /**
     * Geoapify returns geometry either as LineString ([[lon,lat],...]) or
     * MultiLineString ([[[lon,lat],...],...]). Gson decodes nested arrays as
     * nested Lists of Double, so we flatten generically.
     */
    private fun parseLinePoints(coordinates: List<Any>?): List<GeoPoint> {
        if (coordinates == null) return emptyList()
        val result = mutableListOf<GeoPoint>()
        for (item in coordinates) {
            when (item) {
                // LineString element: [lon, lat]
                is List<*> -> {
                    if (item.isNotEmpty() && item[0] is Number) {
                        val lon = (item[0] as Number).toDouble()
                        val lat = (item.getOrNull(1) as? Number)?.toDouble() ?: continue
                        result.add(GeoPoint(lat, lon))
                    } else {
                        // MultiLineString segment: [[lon,lat], ...]
                        for (pair in item) {
                            val coords = pair as? List<*> ?: continue
                            val lon = (coords.getOrNull(0) as? Number)?.toDouble() ?: continue
                            val lat = (coords.getOrNull(1) as? Number)?.toDouble() ?: continue
                            result.add(GeoPoint(lat, lon))
                        }
                    }
                }
            }
        }
        return result
    }
}
