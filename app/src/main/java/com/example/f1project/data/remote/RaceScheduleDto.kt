package com.example.f1project.data.remote

import com.google.gson.annotations.SerializedName

// --- GŁÓWNA STRUKTURA ODPOWIEDZI Z API ---
// To jest punkt wejścia danych z sieci.
data class ApiRaceResponse(
    @SerializedName("MRData") @RequiredField val mrData: MRDataRaces
) : ApiDto

data class MRDataRaces(
    @SerializedName("RaceTable") @RequiredField val raceTable: RaceTable
) : ApiDto

data class RaceTable(
    @RequiredField val season: String,
    @SerializedName("Races") @RequiredField val races: List<Race>
) : ApiDto

// --- MODEL POJEDYNCZEGO WYŚCIGU ---
// Zawiera informacje o rundzie, torze oraz wszystkich sesjach (treningi, kwalifikacje, wyścig).
data class Race(
    @RequiredField val season: String,
    @RequiredField val round: String,
    @RequiredField val raceName: String,
    @SerializedName("Circuit") @RequiredField val circuit: Circuit,
    val date: String?,
    val time: String?,

    @SerializedName("FirstPractice") val firstPractice: Session?,
    @SerializedName("SecondPractice") val secondPractice: Session?,
    @SerializedName("ThirdPractice") val thirdPractice: Session?,
    @SerializedName("Qualifying") val qualifying: Session?,
    @SerializedName("Sprint") val sprint: Session?,
    @SerializedName("SprintQualifying") val sprintQualifying: Session?
) : ApiDto

// --- OBIEKTY POMOCNICZE (TOR, LOKALIZACJA, SESJA) ---
data class Circuit(
    @RequiredField val circuitId: String,
    @RequiredField val circuitName: String,
    @SerializedName("Location") @RequiredField val location: Location
) : ApiDto

data class Location(
    @RequiredField val country: String,
    @RequiredField val locality: String
) : ApiDto

// Uniwersalna klasa dla każdej sesji posiadającej datę i czas
data class Session(
    val date: String?,
    val time: String?
) : ApiDto
