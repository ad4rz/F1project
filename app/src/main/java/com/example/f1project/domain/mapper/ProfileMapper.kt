package com.example.f1project.domain.mapper

import com.example.f1project.data.remote.ConstructorDetail
import com.example.f1project.data.remote.ConstructorSeasonResult
import com.example.f1project.data.remote.DriverDetail
import com.example.f1project.data.remote.DriverSeasonResult
import com.example.f1project.data.remote.QualifyingResult
import com.example.f1project.data.remote.RaceResult
import com.example.f1project.data.remote.SeasonQualifyingRace
import com.example.f1project.data.remote.SeasonSprintRace
import com.example.f1project.domain.model.DomainConstructor
import com.example.f1project.domain.model.DomainConstructorProfile
import com.example.f1project.domain.model.DomainConstructorRaceResult
import com.example.f1project.domain.model.DomainDriver
import com.example.f1project.domain.model.DomainDriverProfile
import com.example.f1project.domain.model.DomainDriverResult
import com.example.f1project.domain.model.DomainRaceResult
import com.example.f1project.domain.model.DomainResult
import com.example.f1project.domain.model.DomainSeasonStats
import com.example.f1project.domain.model.DomainSprintResult
import java.text.Normalizer

object ProfileMapper {

    // Pomocnicze: indeksowanie sesji po numerze rundy

    // Indeksuje kwalifikacje po numerze rundy (dane z Jolpica filtrowane po kierowcy
    // lub zespole; dla konstruktora kierowcę wyszukujemy po driverId)
    private fun qualifyingByRound(
        races: List<SeasonQualifyingRace>
    ): Map<Int, List<QualifyingResult>> {
        val result = mutableMapOf<Int, List<QualifyingResult>>()
        for (race in races) {
            val round = race.round.toPositionOrNull() ?: continue
            result[round] = race.qualifyingResults ?: emptyList()
        }
        return result
    }

    private fun sprintsByRound(
        races: List<SeasonSprintRace>
    ): Map<Int, List<RaceResult>> {
        val result = mutableMapOf<Int, List<RaceResult>>()
        for (race in races) {
            val round = race.round.toPositionOrNull() ?: continue
            result[round] = race.sprintResults ?: emptyList()
        }
        return result
    }

    // OpenF1 podaje pełne imię i nazwisko w innym formacie niż Jolpica
    // (np. "Max VERSTAPPEN", bez znaków diakrytycznych), więc porównujemy po nazwisku.
    private fun normalizeName(value: String): String =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .lowercase(java.util.Locale.ROOT)
            .trim()

    internal fun matchesDriverName(fullName: String, familyName: String?): Boolean {
        if (familyName.isNullOrBlank()) return false
        val normalizedFullName = normalizeName(fullName)
        val normalizedFamilyName = normalizeName(familyName)
        return normalizedFullName == normalizedFamilyName ||
                normalizedFullName.endsWith(" $normalizedFamilyName")
    }

    private fun sprintQualifyingPosition(
        sprintQualifying: Map<Int, List<DomainResult>>,
        round: Int,
        familyName: String?
    ): Int? =
        sprintQualifying[round]
            ?.firstOrNull { matchesDriverName(it.driverFullName, familyName) }
            ?.position
            ?.takeIf { it > 0 }

    // Profil kierowcy

    fun mapDriverProfile(
        detail: DriverDetail,
        currentTeam: String,
        seasonResults: List<DriverSeasonResult>,
        qualifyingRaces: List<SeasonQualifyingRace> = emptyList(),
        sprintRaces: List<SeasonSprintRace> = emptyList(),
        sprintQualifying: Map<Int, List<DomainResult>> = emptyMap()
    ): DomainDriverProfile {

        val qualiByRound  = qualifyingByRound(qualifyingRaces)
        val sprintByRound = sprintsByRound(sprintRaces)

        val raceResults = seasonResults.mapNotNull { race ->
            val result = race.results?.firstOrNull() ?: return@mapNotNull null
            val round = race.round.toPositionOrNull() ?: return@mapNotNull null

            val sprint = sprintByRound[round]?.firstOrNull()?.let {
                DomainSprintResult(
                    position = it.position.toPositionOrNull(),
                    points   = it.points.toFiniteDoubleOrNull() ?: 0.0
                )
            }

            DomainRaceResult(
                round        = round,
                raceName     = race.raceName,
                position     = result.position.toPositionOrNull(),
                points       = result.points.toFiniteDoubleOrNull() ?: 0.0,
                gridPosition = result.grid.toIntOrNull() ?: 0,
                status       = result.status,
                qualifyingPosition = qualiByRound[round]
                    ?.firstOrNull()?.position.toPositionOrNull(),
                sprint = sprint,
                sprintQualifyingPosition = sprintQualifyingPosition(
                    sprintQualifying, round, detail.familyName
                )
            )
        }

        val stats = DomainSeasonStats(
            points  = raceResults.sumOf { it.points } +
                    sprintRaces.flatMap { it.sprintResults.orEmpty() }
                        .sumOf { it.points.toFiniteDoubleOrNull() ?: 0.0 },
            wins    = raceResults.count { it.position == 1 },
            podiums = raceResults.count { it.position in 1..3 }
        )

        return DomainDriverProfile(
            driver = DomainDriver(
                driverId     = detail.driverId,
                fullName     = "${detail.givenName} ${detail.familyName}",
                code         = detail.code ?: "",
                number       = detail.permanentNumber ?: "",
                nationality  = detail.nationality,
                dateOfBirth  = detail.dateOfBirth ?: "",
                wikipediaUrl = detail.url ?: ""
            ),
            currentTeam = currentTeam,
            seasonStats = stats,
            raceResults = raceResults
        )
    }

    // Łączy wynik wyścigu kierowcy z jego kwalifikacjami / sprintem w danej rundzie
    private fun toDriverResult(
        result: RaceResult?,
        round: Int,
        qualiByRound: Map<Int, List<QualifyingResult>>,
        sprintByRound: Map<Int, List<RaceResult>>,
        sprintQualifying: Map<Int, List<DomainResult>>
    ): DomainDriverResult? {
        if (result == null) return null

        val driverId   = result.driver.driverId ?: ""
        val familyName = result.driver.familyName
        val sprint = sprintByRound[round]
            ?.firstOrNull { it.driver.driverId == driverId }
        val qualifying = qualiByRound[round]
            ?.firstOrNull { it.driver.driverId == driverId }

        return DomainDriverResult(
            fullName = "${result.driver.givenName.orEmpty()} ${result.driver.familyName.orEmpty()}".trim(),
            position = result.position.toPositionOrNull(),
            points   = result.points.toFiniteDoubleOrNull() ?: 0.0,
            driverId = driverId,
            qualifyingPosition = qualifying?.position.toPositionOrNull(),
            sprintPosition = sprint?.position.toPositionOrNull(),
            sprintPoints   = sprint?.points.toFiniteDoubleOrNull(),
            sprintQualifyingPosition = sprintQualifyingPosition(
                sprintQualifying, round, familyName
            )
        )
    }

    // Profil konstruktora

    fun mapConstructorProfile(
        detail: ConstructorDetail,
        seasonResults: List<ConstructorSeasonResult>,
        qualifyingRaces: List<SeasonQualifyingRace> = emptyList(),
        sprintRaces: List<SeasonSprintRace> = emptyList(),
        sprintQualifying: Map<Int, List<DomainResult>> = emptyMap()
    ): DomainConstructorProfile {

        val qualiByRound  = qualifyingByRound(qualifyingRaces)
        val sprintByRound = sprintsByRound(sprintRaces)

        val raceResults = seasonResults.mapNotNull { race ->
            val results = race.results ?: return@mapNotNull null
            if (results.isEmpty()) return@mapNotNull null
            val round = race.round.toPositionOrNull() ?: return@mapNotNull null

            val driver1 = toDriverResult(
                results.first(), round, qualiByRound, sprintByRound, sprintQualifying
            ) ?: return@mapNotNull null
            val driver2 = toDriverResult(
                results.getOrNull(1), round, qualiByRound, sprintByRound, sprintQualifying
            )

            DomainConstructorRaceResult(
                round    = round,
                raceName = race.raceName,
                driver1  = driver1,
                driver2  = driver2
            )
        }

        val allResults = seasonResults.flatMap { it.results ?: emptyList() }

        val stats = DomainSeasonStats(
            points  = allResults.sumOf { it.points.toFiniteDoubleOrNull() ?: 0.0 } +
                    sprintRaces.flatMap { it.sprintResults.orEmpty() }
                        .sumOf { it.points.toFiniteDoubleOrNull() ?: 0.0 },
            wins    = allResults.count { it.position.toPositionOrNull() == 1 },
            podiums = allResults.count { it.position.toPositionOrNull() in 1..3 }
        )

        return DomainConstructorProfile(
            constructor = DomainConstructor(
                constructorId = detail.constructorId,
                name          = detail.name,
                nationality   = detail.nationality,
                wikipediaUrl  = detail.url ?: ""
            ),
            seasonStats = stats,
            raceResults = raceResults
        )
    }
}
