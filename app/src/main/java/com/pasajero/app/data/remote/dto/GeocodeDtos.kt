package com.pasajero.app.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Shared response shape for Geoapify geocode/autocomplete/search endpoints. */
data class FeatureCollectionDto(
    @SerializedName("features") val features: List<FeatureDto> = emptyList()
)

data class FeatureDto(
    @SerializedName("properties") val properties: PropertiesDto?,
    @SerializedName("geometry") val geometry: GeometryDto?
)

data class PropertiesDto(
    @SerializedName("place_id") val placeId: String?,
    @SerializedName("formatted") val formatted: String?,
    @SerializedName("address_line1") val addressLine1: String?,
    @SerializedName("address_line2") val addressLine2: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("city") val city: String?,
    @SerializedName("country") val country: String?,
    @SerializedName("lat") val lat: Double?,
    @SerializedName("lon") val lon: Double?
)

data class GeometryDto(
    @SerializedName("type") val type: String?,
    // For Point this is [lon, lat]. For LineString it is [[lon,lat], ...].
    @SerializedName("coordinates") val coordinates: Any?
)
