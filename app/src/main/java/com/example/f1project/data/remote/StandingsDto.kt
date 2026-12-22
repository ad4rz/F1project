package com.example.f1project.data.remote

import com.google.gson.annotations.SerializedName

// Klasy modelu danych dla klasyfikacji kierowców i konstruktorów F1

// Dane kierowcy
data class Driver(
    val driverId: String?,
    val givenName: String?,
    val familyName: String?,
    val nationality: String?
) : ApiDto

// Pozycja kierowcy w klasyfikacji
data class DriverStanding(
    val position: String?,
    val points: String?,
    @SerializedName("Driver")
    @RequiredField val driver: Driver,
    @SerializedName("Constructors")
    val constructors: List<Constructor>?
) : ApiDto

// Dane konstruktora

data class Constructor(
    val constructorId: String?,
    val name: String?,
    val nationality: String?
) : ApiDto

// Pozycja konstruktora w klasyfikacji
data class ConstructorStanding(
    val position: String?,
    val points: String?,
    @SerializedName("Constructor")
    @RequiredField val constructor: Constructor
) : ApiDto

// Struktura danych odpowiedzi API

data class StandingsList(
    @RequiredField val season: String,
    @SerializedName("DriverStandings")
    val driverStandings: List<DriverStanding>?,
    @SerializedName("ConstructorStandings")
    val constructorStandings: List<ConstructorStanding>?
) : ApiDto

data class StandingsTable(
    @SerializedName("StandingsLists")
    @RequiredField val standingsLists: List<StandingsList>
) : ApiDto

data class MRData(
    @SerializedName("StandingsTable")
    @RequiredField val standingsTable: StandingsTable
) : ApiDto

data class ApiResponse(
    @SerializedName("MRData")
    @RequiredField val mrData: MRData
) : ApiDto {
    fun standingsFor(season: String) =
        mrData.standingsTable.standingsLists.firstOrNull { it.season == season }
}
