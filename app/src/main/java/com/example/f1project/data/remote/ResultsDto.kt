package com.example.f1project.data.remote

import com.google.gson.annotations.SerializedName

// --- Klasy reprezentujące wyniki wyścigów F1 ---

// Pojedynczy wynik kierowcy w wyścigu
data class RaceResult(
    @RequiredField val number: String,
    @RequiredField val position: String,
    @RequiredField val points: String,
    @SerializedName("Driver")
    @RequiredField val driver: Driver,
    @SerializedName("Constructor")
    @RequiredField val constructor: Constructor,
    @RequiredField val grid: String,
    @RequiredField val status: String,
    @SerializedName("Time")
    val time: RaceTime?
) : ApiDto

// Czas wyścigu kierowcy
data class RaceTime(
    val millis: String?,
    @RequiredField val time: String
) : ApiDto

// --- Klasy opakowujące dane API ---

// Pojedynczy wyścig z wynikami
data class RaceWithResults(
    @RequiredField val season: String,
    @RequiredField val round: String,
    @RequiredField val raceName: String,
    @SerializedName("Results")
    val results: List<RaceResult>?,
    @SerializedName("SprintResults")
    val sprintResults: List<RaceResult>?
) : ApiDto

// Tabela wyników dla sezonu i rundy
data class ResultsTable(
    @RequiredField val season: String,
    @RequiredField val round: String,
    @SerializedName("Races")
    val races: List<RaceWithResults>?
) : ApiDto

// Dane MRData zwracane przez API
data class MRDataResults(
    @SerializedName("RaceTable")
    @RequiredField val raceTable: ResultsTable
) : ApiDto

// Odpowiedź API dla wyników wyścigu
data class ApiResultsResponse(
    @SerializedName("MRData")
    @RequiredField val mrData: MRDataResults
) : ApiDto
