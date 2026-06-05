package com.pasajero.app.data.remote

import com.pasajero.app.data.remote.dto.FeatureCollectionDto
import com.pasajero.app.data.remote.dto.RoutingResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/** Retrofit definition of the Geoapify REST endpoints used by the app. */
interface GeoapifyApi {

    @GET("v1/geocode/autocomplete")
    suspend fun autocomplete(
        @Query("text") text: String,
        @Query("limit") limit: Int = 6,
        @Query("lang") lang: String = "es",
        @Query("filter") filter: String? = null,
        @Query("bias") bias: String? = null,
        @Query("apiKey") apiKey: String
    ): FeatureCollectionDto

    @GET("v1/geocode/search")
    suspend fun search(
        @Query("text") text: String,
        @Query("limit") limit: Int = 1,
        @Query("lang") lang: String = "es",
        @Query("apiKey") apiKey: String
    ): FeatureCollectionDto

    @GET("v1/geocode/reverse")
    suspend fun reverse(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("lang") lang: String = "es",
        @Query("apiKey") apiKey: String
    ): FeatureCollectionDto

    @GET("v1/routing")
    suspend fun routing(
        @Query("waypoints") waypoints: String,
        @Query("mode") mode: String = "drive",
        @Query("apiKey") apiKey: String
    ): RoutingResponseDto
}
