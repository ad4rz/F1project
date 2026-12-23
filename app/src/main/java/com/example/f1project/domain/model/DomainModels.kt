package com.example.f1project.domain.model

import com.example.f1project.domain.SessionKind

data class DomainDriver(
    val driverId: String,
    val fullName: String,
    val number: String,
    val nationality: String,
    val dateOfBirth: String
)

data class DomainConstructor(
    val constructorId: String,
    val name: String,
    val nationality: String
)

data class DomainDriverStanding(
    val position: Int?,
    val points: Double?,
    val driver: DomainDriver,
    val constructor: DomainConstructor?
)

data class DomainConstructorStanding(
    val position: Int?,
    val points: Double?,
    val constructor: DomainConstructor
)

data class DomainRace(
    val season: String,
    val round: Int,
    val name: String,
    val circuitName: String,
    val country: String,
    val locality: String,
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

sealed interface DomainProfile {
    val seasonStats: DomainSeasonStats
}

data class DomainDriverProfile(
    val driver: DomainDriver,
    val currentTeam: String,
    override val seasonStats: DomainSeasonStats,
    val raceResults: List<DomainRaceResult>
) : DomainProfile

data class DomainConstructorProfile(
    val constructor: DomainConstructor,
    override val seasonStats: DomainSeasonStats,
    val raceResults: List<DomainConstructorRaceResult>
) : DomainProfile

// Punkty pochodzą z klasyfikacji. Brak danych (null) różni się od zera punktów.
data class DomainSeasonStats(
    val points: Double?,
    val wins: Int,
    val podiums: Int
)

data class DomainRaceResult(
    val round: Int,
    val raceName: String,
    val position: Int?,
    val points: Double?,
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
    val points: Double?
)

data class DomainConstructorRaceResult(
    val round: Int,
    val raceName: String,
    val driver1: DomainDriverResult,
    val driver2: DomainDriverResult?
) {
    val hasSprintWeekend: Boolean
        get() = driver1.hasSprintWeekend || driver2?.hasSprintWeekend == true
}

data class DomainDriverResult(
    val fullName: String,
    val position: Int?,
    val points: Double?,
    val qualifyingPosition: Int? = null,
    val sprintPosition: Int? = null,
    val sprintPoints: Double? = null,
    val sprintQualifyingPosition: Int? = null
) {
    val hasSprintWeekend: Boolean
        get() = sprintPosition != null || sprintQualifyingPosition != null
}
