package com.example.f1project.data.remote

import com.google.gson.annotations.SerializedName

// --- Klasy dla wyników kwalifikacji ---

// Pojedynczy wynik kwalifikacji kierowcy

data class QualifyingResult(
    @RequiredField val position: String,
    @SerializedName("Driver")
    @RequiredField val driver: Driver,
    @SerializedName("Constructor")
    @RequiredField val constructor: Constructor,
    @SerializedName("Q1")
    val q1: String?,
    @SerializedName("Q2")
    val q2: String?,
    @SerializedName("Q3")
    val q3: String?
) : ApiDto

// Wyścig wraz z listą wyników kwalifikacji

data class RaceWithQualifyingResults(
    @RequiredField val raceName: String,
    @SerializedName("QualifyingResults")
    @RequiredField val qualifyingResults: List<QualifyingResult>
) : ApiDto

// Tabela kwalifikacji (zawiera listę wyścigów)

data class QualifyingTable(
    @SerializedName("Races")
    @RequiredField val races: List<RaceWithQualifyingResults>
) : ApiDto

// Opakowanie danych MRData dla kwalifikacji

data class MRDataQualifying(
    @SerializedName("RaceTable")
    @RequiredField val raceTable: QualifyingTable
) : ApiDto

// Główna odpowiedź API dla kwalifikacji

data class ApiQualifyingResponse(
    @SerializedName("MRData")
    @RequiredField val mrData: MRDataQualifying
) : ApiDto
