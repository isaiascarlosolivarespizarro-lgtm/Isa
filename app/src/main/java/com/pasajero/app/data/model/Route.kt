package com.pasajero.app.data.model

/** A computed route between origin and destination. */
data class Route(
    val points: List<GeoPoint>,
    val distanceMeters: Double,
    val durationSeconds: Double
) {
    val distanceKm: Double get() = distanceMeters / 1000.0
    val durationMinutes: Int get() = Math.round(durationSeconds / 60.0).toInt()
}
