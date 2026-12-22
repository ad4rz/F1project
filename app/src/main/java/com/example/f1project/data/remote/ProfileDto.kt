package com.example.f1project.data.remote

import com.google.gson.annotations.SerializedName

sealed interface ProfileDetail : ApiDto

data class DriverDetail(
    @RequiredField val driverId: String,
    @RequiredField val givenName: String,
    @RequiredField val familyName: String,
    val dateOfBirth: String?,
    @RequiredField val nationality: String,
    val permanentNumber: String?
) : ProfileDetail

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

// Oba endpointy zwracają ten sam format wyników sezonu.
data class SeasonResult(
    @RequiredField val round: String,
    @RequiredField val raceName: String,
    @SerializedName("Results")
    val results: List<RaceResult>?
) : ApiDto

data class SeasonResultsTable(
    @RequiredField val season: String,
    @SerializedName("Races")
    @RequiredField val races: List<SeasonResult>
) : ApiDto

data class MRDataSeasonResults(
    @SerializedName("RaceTable")
    @RequiredField val raceTable: SeasonResultsTable
) : ApiDto

data class ApiSeasonResultsResponse(
    @SerializedName("MRData")
    @RequiredField val mrData: MRDataSeasonResults
) : ApiDto

// --- Szczegóły konstruktora ---
data class ConstructorDetail(
    @RequiredField val constructorId: String,
    @RequiredField val name: String,
    @RequiredField val nationality: String
) : ProfileDetail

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
