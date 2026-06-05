package com.pasajero.app.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Response shape for Geoapify Routing API. */
data class RoutingResponseDto(
    @SerializedName("features") val features: List<RouteFeatureDto> = emptyList()
)

data class RouteFeatureDto(
    @SerializedName("properties") val properties: RoutePropertiesDto?,
    @SerializedName("geometry") val geometry: RouteGeometryDto?
)

data class RoutePropertiesDto(
    @SerializedName("distance") val distance: Double?,   // meters
    @SerializedName("time") val time: Double?            // seconds
)

data class RouteGeometryDto(
    @SerializedName("type") val type: String?,
    // MultiLineString => [[[lon,lat], ...], ...] ; LineString => [[lon,lat], ...]
    @SerializedName("coordinates") val coordinates: List<Any>?
)
