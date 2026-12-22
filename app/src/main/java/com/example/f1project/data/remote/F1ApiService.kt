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

    @GET("f1/constructors/{constructorId}.json")
    suspend fun getConstructorDetail(
        @Path("constructorId") constructorId: String
    ): Response<ApiConstructorDetailResponse>

    @GET("f1/{season}/{category}/{id}/results.json?limit=100")
    suspend fun getSeasonResults(
        @Path("season") season: String,
        @Path("category") category: String,
        @Path("id") id: String
    ): Response<ApiSeasonResultsResponse>

    @GET("f1/{season}/{category}/{id}/qualifying.json?limit=100")
    suspend fun getSeasonQualifying(
        @Path("season") season: String,
        @Path("category") category: String,
        @Path("id") id: String
    ): Response<ApiSeasonQualifyingResponse>

    @GET("f1/{season}/{category}/{id}/sprint.json?limit=100")
    suspend fun getSeasonSprints(
        @Path("season") season: String,
        @Path("category") category: String,
        @Path("id") id: String
    ): Response<ApiSeasonSprintResponse>

    companion object {
        const val BASE_URL = "https://api.jolpi.ca/ergast/"
    }
}
