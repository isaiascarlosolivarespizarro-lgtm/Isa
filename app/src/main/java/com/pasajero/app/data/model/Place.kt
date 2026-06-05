package com.pasajero.app.data.model

/** A searchable / selectable place (autocomplete result, recent, favorite). */
data class Place(
    val id: String,
    val title: String,
    val subtitle: String,
    val point: GeoPoint,
    val type: PlaceType = PlaceType.SEARCH
)

enum class PlaceType { HOME, WORK, RECENT, FAVORITE, SEARCH }
