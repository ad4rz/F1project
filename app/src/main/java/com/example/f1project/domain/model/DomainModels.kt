package com.example.f1project.domain.model

import com.example.f1project.domain.SessionKind

data class DomainDriver(
    val driverId: String,
    val fullName: String,
    val code: String,
    val number: String,
    val nationality: String,
    val dateOfBirth: String,
    val wikipediaUrl: String
)

data class DomainConstructor(
    val constructorId: String,
    val name: String,
    val nationality: String,
    val wikipediaUrl: String
)

data class DomainDriverStanding(
    val position: Int?,
    val points: Double,
    val wins: Int,
    val driver: DomainDriver,
    val constructor: DomainConstructor?
)

data class DomainConstructorStanding(
    val position: Int?,
    val points: Double,
    val wins: Int,
    val constructor: DomainConstructor
)

data class DomainRace(
    val season: String,
    val round: Int,
    val name: String,
    val circuitName: String,
    val country: String,
    val locality: String,
    val raceDate: String?,
    val raceTime: String?,
    val sessions: List<DomainSession>
)

data class DomainSession(
    val kind: SessionKind,
    val date: String?,
    val time: String?
) {
    val isRace get() = kind == SessionKind.RACE
}

data class DomainResult(
    val position: Int?,
    val driverFullName: String,
    val constructorName: String,
    val constructorId: String,
    val nationality: String,
    val points: Double?,
    val timeOrStatus: String?,
    val q1: String?,
    val q2: String?,
    val q3: String?
)

data class DomainDriverProfile(
    val driver: DomainDriver,
    val currentTeam: String,
    val seasonStats: DomainSeasonStats,
    val raceResults: List<DomainRaceResult>
)

data class DomainConstructorProfile(
    val constructor: DomainConstructor,
    val seasonStats: DomainSeasonStats,
    val raceResults: List<DomainConstructorRaceResult>
)

// Punkty mogą być ułamkowe; nieznana pozycja jest reprezentowana przez null.
data class DomainSeasonStats(
    val points: Double,
    val wins: Int,
    val podiums: Int
)

data class DomainRaceResult(
    val round: Int,
    val raceName: String,
    val position: Int?,
    val points: Double,
    val gridPosition: Int,
    val status: String,
    // Kwalifikacje do wyścigu głównego (null = brak danych)
    val qualifyingPosition: Int? = null,
    // Sprint (null = brak sprintu w tym weekendzie lub brak danych)
    val sprint: DomainSprintResult? = null,
    // Kwalifikacje do sprintu (null = brak sprintu lub brak danych)
    val sprintQualifyingPosition: Int? = null
) {
    val hasSprintWeekend: Boolean
        get() = sprint != null || sprintQualifyingPosition != null
}

data class DomainSprintResult(
    val position: Int?,
    val points: Double
)

data class DomainConstructorRaceResult(
    val round: Int,
    val raceName: String,
    val driver1: DomainDriverResult,
    val driver2: DomainDriverResult?
) {
    val hasSprintWeekend: Boolean
        get() = listOfNotNull(driver1, driver2).any { it.hasSprintWeekend }
}

data class DomainDriverResult(
    val fullName: String,
    val position: Int?,
    val points: Double,
    val driverId: String = "",
    val qualifyingPosition: Int? = null,
    val sprintPosition: Int? = null,
    val sprintPoints: Double? = null,
    val sprintQualifyingPosition: Int? = null
) {
    val hasSprintWeekend: Boolean
        get() = sprintPosition != null || sprintQualifyingPosition != null
}
