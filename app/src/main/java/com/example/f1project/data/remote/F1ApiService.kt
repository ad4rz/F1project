package com.example.f1project.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface F1ApiService {

    @GET("f1/{season}/driverstandings.json")
    suspend fun getDriverStandings(@Path("season") season: String): Response<ApiResponse>

    @GET("f1/{season}/constructorstandings.json")
    suspend fun getConstructorStandings(@Path("season") season: String): Response<ApiResponse>

    @GET("f1/{season}.json")
    suspend fun getRaceSchedule(@Path("season") season: String): Response<ApiRaceResponse>

    @GET("f1/{season}/{round}/results.json")
    suspend fun getRaceResults(
        @Path("season") season: String,
        @Path("round") round: String
    ): Response<ApiResultsResponse>

    @GET("f1/{season}/{round}/qualifying.json")
    suspend fun getQualifyingResults(
        @Path("season") season: String,
        @Path("round") round: String
    ): Response<ApiQualifyingResponse>

    @GET("f1/{season}/{round}/sprint.json")
    suspend fun getSprintResults(
        @Path("season") season: String,
        @Path("round") round: String
    ): Response<ApiResultsResponse>

    @GET("f1/drivers/{driverId}.json")
    suspend fun getDriverDetail(
        @Path("driverId") driverId: String
    ): Response<ApiDriverDetailResponse>

    @GET("f1/{season}/drivers/{driverId}/results.json?limit=100")
    suspend fun getDriverSeasonResults(
        @Path("season") season: String,
        @Path("driverId") driverId: String
    ): Response<ApiDriverResultsResponse>

    @GET("f1/constructors/{constructorId}.json")
    suspend fun getConstructorDetail(
        @Path("constructorId") constructorId: String
    ): Response<ApiConstructorDetailResponse>

    @GET("f1/{season}/constructors/{constructorId}/results.json?limit=100")
    suspend fun getConstructorSeasonResults(
        @Path("season") season: String,
        @Path("constructorId") constructorId: String
    ): Response<ApiConstructorResultsResponse>

    // Kwalifikacje kierowcy w sezonie
    @GET("f1/{season}/drivers/{driverId}/qualifying.json?limit=100")
    suspend fun getDriverSeasonQualifying(
        @Path("season") season: String,
        @Path("driverId") driverId: String
    ): Response<ApiSeasonQualifyingResponse>

    // Sprinty kierowcy w sezonie
    @GET("f1/{season}/drivers/{driverId}/sprint.json?limit=100")
    suspend fun getDriverSeasonSprints(
        @Path("season") season: String,
        @Path("driverId") driverId: String
    ): Response<ApiSeasonSprintResponse>

    // Kwalifikacje konstruktora w sezonie
    @GET("f1/{season}/constructors/{constructorId}/qualifying.json?limit=100")
    suspend fun getConstructorSeasonQualifying(
        @Path("season") season: String,
        @Path("constructorId") constructorId: String
    ): Response<ApiSeasonQualifyingResponse>

    // Sprinty konstruktora w sezonie
    @GET("f1/{season}/constructors/{constructorId}/sprint.json?limit=100")
    suspend fun getConstructorSeasonSprints(
        @Path("season") season: String,
        @Path("constructorId") constructorId: String
    ): Response<ApiSeasonSprintResponse>

    companion object {
        const val BASE_URL = "https://api.jolpi.ca/ergast/"
    }
}
