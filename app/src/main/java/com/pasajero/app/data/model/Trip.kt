package com.pasajero.app.data.model

/** The six lifecycle states of a ride request (DEMO simulated). */
enum class TripState {
    IDLE,
    SEARCHING,      // Estado 1: Buscando conductor
    ASSIGNED,       // Estado 2: Conductor asignado
    ON_THE_WAY,     // Estado 3: Conductor en camino
    ARRIVED,        // Estado 4: Conductor llegó
    IN_PROGRESS,    // Estado 5: Viaje iniciado
    COMPLETED       // Estado 6: Viaje finalizado
}

/** Snapshot of the active trip. */
data class Trip(
    val origin: Place,
    val destination: Place,
    val route: Route,
    val driver: Driver? = null,
    val state: TripState = TripState.IDLE
)
