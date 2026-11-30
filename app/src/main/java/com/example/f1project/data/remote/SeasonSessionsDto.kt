package com.example.f1project.data.remote

import com.google.gson.annotations.SerializedName

// --- Kwalifikacje kierowcy / konstruktora w sezonie (Jolpica: .../qualifying.json) ---
data class SeasonQualifyingRace(
    @RequiredField val round: String,
    @RequiredField val raceName: String,
    @SerializedName("QualifyingResults")
    val qualifyingResults: List<QualifyingResult>?
) : ApiDto

data class SeasonQualifyingTable(
    @SerializedName("Races")
    @RequiredField val races: List<SeasonQualifyingRace>
) : ApiDto

data class MRDataSeasonQualifying(
    @SerializedName("RaceTable")
    @RequiredField val raceTable: SeasonQualifyingTable
) : ApiDto

data class ApiSeasonQualifyingResponse(
    @SerializedName("MRData")
    @RequiredField val mrData: MRDataSeasonQualifying
) : ApiDto

// --- Sprinty kierowcy / konstruktora w sezonie (Jolpica: .../sprint.json) ---
data class SeasonSprintRace(
    @RequiredField val round: String,
    @RequiredField val raceName: String,
    @SerializedName("SprintResults")
    val sprintResults: List<RaceResult>?
) : ApiDto

data class SeasonSprintTable(
    @SerializedName("Races")
    @RequiredField val races: List<SeasonSprintRace>
) : ApiDto

data class MRDataSeasonSprint(
    @SerializedName("RaceTable")
    @RequiredField val raceTable: SeasonSprintTable
) : ApiDto

data class ApiSeasonSprintResponse(
    @SerializedName("MRData")
    @RequiredField val mrData: MRDataSeasonSprint
) : ApiDto
