package com.pasajero.app.data.repository

import com.pasajero.app.data.model.Driver
import com.pasajero.app.data.model.GeoPoint
import com.pasajero.app.data.model.Place
import com.pasajero.app.data.model.PlaceType
import com.pasajero.app.data.model.VehicleType
import kotlin.math.cos
import kotlin.random.Random

/**
 * Generates simulated DEMO data: nearby drivers, vehicles, quick-access places.
 * No Firebase / backend involved.
 */
object DemoRepository {

    private val firstNames = listOf(
        "Carlos", "María", "Jorge", "Camila", "Diego", "Valentina",
        "Andrés", "Fernanda", "Luis", "Antonia", "Pedro", "Javiera"
    )
    private val lastNames = listOf(
        "González", "Muñoz", "Rojas", "Díaz", "Pérez", "Soto",
        "Contreras", "Silva", "Martínez", "Sepúlveda"
    )
    private val models = mapOf(
        VehicleType.ECONOMY to listOf("Chevrolet Sail", "Hyundai Accent", "Kia Rio"),
        VehicleType.COMFORT to listOf("Toyota Corolla", "Mazda 3", "Hyundai Elantra"),
        VehicleType.XL to listOf("Kia Carnival", "Hyundai Staria", "Toyota Innova"),
        VehicleType.MOTO to listOf("Honda CB", "Yamaha FZ", "Suzuki Gixxer")
    )

    /** Quick-access places (Casa / Trabajo) shown in the destination sheet. */
    fun quickPlaces(center: GeoPoint): List<Place> = listOf(
        Place("home", "Casa", "Av. Siempre Viva 742", offset(center, 0.012, -0.008), PlaceType.HOME),
        Place("work", "Trabajo", "Torre Empresarial, Piso 12", offset(center, -0.010, 0.014), PlaceType.WORK)
    )

    /** Recent destinations (DEMO). */
    fun recentPlaces(center: GeoPoint): List<Place> = listOf(
        Place("r1", "Mall Plaza", "Av. Américo Vespucio 1737", offset(center, 0.02, 0.015), PlaceType.RECENT),
        Place("r2", "Aeropuerto", "Terminal Internacional", offset(center, -0.03, 0.02), PlaceType.RECENT),
        Place("r3", "Estadio Nacional", "Av. Grecia 2001", offset(center, 0.018, -0.02), PlaceType.RECENT)
    )

    /** Generate a list of simulated nearby drivers around [center]. */
    fun nearbyDrivers(center: GeoPoint, count: Int = 5): List<Driver> {
        return (1..count).map { i ->
            val type = VehicleType.values()[Random.nextInt(VehicleType.values().size)]
            val distance = Random.nextDouble(0.4, 3.5)
            val eta = (distance * Random.nextDouble(2.0, 4.0)).toInt().coerceAtLeast(1)
            Driver(
                id = "drv_$i",
                name = "${firstNames.random()} ${lastNames.random()}",
                rating = (Random.nextInt(42, 50) / 10.0),
                vehicleModel = models[type]!!.random(),
                plate = randomPlate(),
                vehicleType = type,
                point = offset(center, Random.nextDouble(-0.01, 0.01), Random.nextDouble(-0.01, 0.01)),
                distanceKm = distance,
                etaMinutes = eta,
                priceClp = basePrice(type, distance)
            )
        }.sortedBy { it.etaMinutes }
    }

    private fun basePrice(type: VehicleType, distanceKm: Double): Int {
        val perKm = when (type) {
            VehicleType.ECONOMY -> 700
            VehicleType.COMFORT -> 950
            VehicleType.XL -> 1200
            VehicleType.MOTO -> 500
        }
        val base = 1500
        return ((base + perKm * distanceKm) / 100).toInt() * 100
    }

    private fun randomPlate(): String {
        val letters = ('A'..'Z')
        val l = (1..4).map { letters.random() }.joinToString("")
        val n = Random.nextInt(10, 99)
        return "$l$n"
    }

    /** Offset a coordinate by approx (dLatDeg, dLonDeg) for demo placement. */
    private fun offset(c: GeoPoint, dLat: Double, dLon: Double): GeoPoint {
        val lonFactor = cos(Math.toRadians(c.latitude)).takeIf { it != 0.0 } ?: 1.0
        return GeoPoint(c.latitude + dLat, c.longitude + dLon / lonFactor)
    }
}
