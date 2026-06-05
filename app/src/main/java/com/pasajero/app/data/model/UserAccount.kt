package com.pasajero.app.data.model

/** Authenticated user (DEMO via Google Sign-In or demo fallback). */
data class UserAccount(
    val id: String,
    val name: String,
    val email: String,
    val photoUrl: String?
)
