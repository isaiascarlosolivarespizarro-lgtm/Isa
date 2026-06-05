package com.pasajero.app.data.model

/** A simulated nearby driver shown in the ride request flow. */
data class Driver(
    val id: String,
    val name: String,
    val rating: Double,
    val vehicleModel: String,
    val plate: String,
    val vehicleType: VehicleType,
    val point: GeoPoint,
    val distanceKm: Double,
    val etaMinutes: Int,
    val priceClp: Int
)

enum class VehicleType(val label: String) {
    ECONOMY("Económico"),
    COMFORT("Confort"),
    XL("XL"),
    MOTO("Moto")
}
