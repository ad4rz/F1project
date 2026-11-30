package com.example.f1project.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

data class SeasonHint(val year: Int)

interface OpenF1ApiService {

    // Wszystkie sesje sezonu.
    @GET("sessions")
    suspend fun getAllSessions(
        @Query("year") year: Int
    ): List<OpenF1Session>

    // Oficjalna klasyfikacja sesji (pozycje + czasy Q1/Q2/Q3 dla kwalifikacji)
    @GET("session_result")
    suspend fun getSessionResult(
        @Query("session_key") sessionKey: Int,
        @retrofit2.http.Tag season: SeasonHint
    ): List<OpenF1SessionResult>

    @GET("drivers")
    suspend fun getDrivers(
        @Query("session_key") sessionKey: Int,
        @retrofit2.http.Tag season: SeasonHint
    ): List<OpenF1Driver>

    companion object {
        const val BASE_URL = "https://api.openf1.org/v1/"
    }
}
