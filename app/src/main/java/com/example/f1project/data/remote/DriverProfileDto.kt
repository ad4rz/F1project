package com.example.f1project.data.remote

import com.google.gson.annotations.SerializedName

// --- Szczegóły kierowcy ---
data class DriverDetail(
    @RequiredField val driverId: String,
    @RequiredField val givenName: String,
    @RequiredField val familyName: String,
    val dateOfBirth: String?,
    @RequiredField val nationality: String,
    @SerializedName("permanentNumber")
    val permanentNumber: String?,
    val code: String?,
    val url: String?
) : ApiDto

data class DriverDetailTable(
    @SerializedName("Drivers")
    @RequiredField val drivers: List<DriverDetail>
) : ApiDto

data class MRDataDriverDetail(
    @SerializedName("DriverTable")
    @RequiredField val driverTable: DriverDetailTable
) : ApiDto

data class ApiDriverDetailResponse(
    @SerializedName("MRData")
    @RequiredField val mrData: MRDataDriverDetail
) : ApiDto

// --- Wyniki kierowcy w sezonie ---
data class DriverSeasonResult(
    @RequiredField val round: String,
    @RequiredField val raceName: String,
    @SerializedName("Results")
    val results: List<RaceResult>?
) : ApiDto

data class DriverResultsTable(
    @RequiredField val season: String,
    @SerializedName("Races")
    @RequiredField val races: List<DriverSeasonResult>
) : ApiDto

data class MRDataDriverResults(
    @SerializedName("RaceTable")
    @RequiredField val raceTable: DriverResultsTable
) : ApiDto

data class ApiDriverResultsResponse(
    @SerializedName("MRData")
    @RequiredField val mrData: MRDataDriverResults
) : ApiDto

// --- Szczegóły konstruktora ---
data class ConstructorDetail(
    @RequiredField val constructorId: String,
    @RequiredField val name: String,
    @RequiredField val nationality: String,
    val url: String?
) : ApiDto

data class ConstructorDetailTable(
    @SerializedName("Constructors")
    @RequiredField val constructors: List<ConstructorDetail>
) : ApiDto

data class MRDataConstructorDetail(
    @SerializedName("ConstructorTable")
    @RequiredField val constructorTable: ConstructorDetailTable
) : ApiDto

data class ApiConstructorDetailResponse(
    @SerializedName("MRData")
    @RequiredField val mrData: MRDataConstructorDetail
) : ApiDto

// --- Wyniki konstruktora w sezonie ---
data class ConstructorSeasonResult(
    @RequiredField val round: String,
    @RequiredField val raceName: String,
    @SerializedName("Results")
    val results: List<RaceResult>?
) : ApiDto

data class ConstructorResultsTable(
    @RequiredField val season: String,
    @SerializedName("Races")
    @RequiredField val races: List<ConstructorSeasonResult>
) : ApiDto

data class MRDataConstructorResults(
    @SerializedName("RaceTable")
    @RequiredField val raceTable: ConstructorResultsTable
) : ApiDto

data class ApiConstructorResultsResponse(
    @SerializedName("MRData")
    @RequiredField val mrData: MRDataConstructorResults
) : ApiDto
