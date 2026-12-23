package com.example.f1project.domain.mapper

import com.example.f1project.data.remote.ConstructorDetail
import com.example.f1project.data.remote.DriverDetail
import com.example.f1project.data.remote.QualifyingResult
import com.example.f1project.data.remote.RaceResult
import com.example.f1project.data.remote.SeasonQualifyingRace
import com.example.f1project.data.remote.SeasonResult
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

    private fun qualifyingByRound(races: List<SeasonQualifyingRace>) = buildMap {
        for (race in races) {
            val round = race.round.toPositionOrNull() ?: continue
            put(round, race.qualifyingResults.orEmpty())
        }
    }

    private fun sprintsByRound(races: List<SeasonSprintRace>) = buildMap {
        for (race in races) {
            val round = race.round.toPositionOrNull() ?: continue
            put(round, race.sprintResults.orEmpty())
        }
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

    // Numer w profilu musi być jednoznaczny dla wybranego sezonu.
    private fun seasonNumber(races: List<SeasonResult>, driverId: String): String =
        races.asSequence()
            .flatMap { it.results.orEmpty() }
            .filter { it.driver.driverId == driverId }
            .mapNotNull { it.number?.trim() }
            .filter { it.isNotEmpty() && it.all(Char::isDigit) }
            .distinct()
            .singleOrNull()
            .orEmpty()

    // Profil kierowcy

    fun mapDriverProfile(
        detail: DriverDetail,
        currentTeam: String,
        seasonResults: List<SeasonResult>,
        qualifyingRaces: List<SeasonQualifyingRace> = emptyList(),
        sprintRaces: List<SeasonSprintRace> = emptyList(),
        sprintQualifying: Map<Int, List<DomainResult>> = emptyMap(),
        standingPoints: Double? = null
    ): DomainDriverProfile {

        val qualiByRound  = qualifyingByRound(qualifyingRaces)
        val sprintByRound = sprintsByRound(sprintRaces)

        val raceResults = seasonResults.mapNotNull { race ->
            val result = race.results?.firstOrNull { it.driver.driverId == detail.driverId }
                ?: return@mapNotNull null
            val round = race.round.toPositionOrNull() ?: return@mapNotNull null

            val sprint = sprintByRound[round]?.firstOrNull { it.driver.driverId == detail.driverId }?.let {
                DomainSprintResult(
                    position = it.position.toPositionOrNull(),
                    points   = it.points.toFiniteDoubleOrNull()
                )
            }

            DomainRaceResult(
                round        = round,
                raceName     = race.raceName,
                position     = result.position.toPositionOrNull(),
                points       = result.points.toFiniteDoubleOrNull(),
                status       = result.status,
                qualifyingPosition = qualiByRound[round]
                    ?.firstOrNull { it.driver.driverId == detail.driverId }?.position.toPositionOrNull(),
                sprint = sprint,
                sprintQualifyingPosition = sprintQualifyingPosition(
                    sprintQualifying, round, detail.familyName
                )
            )
        }

        val stats = DomainSeasonStats(
            points  = standingPoints,
            wins    = raceResults.count { it.position == 1 },
            podiums = raceResults.count { it.position in 1..3 }
        )

        return DomainDriverProfile(
            driver = DomainDriver(
                driverId     = detail.driverId,
                fullName     = "${detail.givenName} ${detail.familyName}",
                number       = seasonNumber(seasonResults, detail.driverId),
                nationality  = detail.nationality,
                dateOfBirth  = detail.dateOfBirth ?: ""
            ),
            currentTeam = currentTeam,
            seasonStats = stats,
            raceResults = raceResults
        )
    }

    // Łączy wynik wyścigu kierowcy z jego kwalifikacjami / sprintem w danej rundzie
    private fun toDriverResult(
        result: RaceResult,
        round: Int,
        qualiByRound: Map<Int, List<QualifyingResult>>,
        sprintByRound: Map<Int, List<RaceResult>>,
        sprintQualifying: Map<Int, List<DomainResult>>
    ): DomainDriverResult {
        val driverId   = result.driver.driverId ?: ""
        val familyName = result.driver.familyName
        val sprint = sprintByRound[round]
            ?.firstOrNull { it.driver.driverId == driverId }
        val qualifying = qualiByRound[round]
            ?.firstOrNull { it.driver.driverId == driverId }

        return DomainDriverResult(
            fullName = "${result.driver.givenName.orEmpty()} ${result.driver.familyName.orEmpty()}".trim(),
            position = result.position.toPositionOrNull(),
            points   = result.points.toFiniteDoubleOrNull(),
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
        seasonResults: List<SeasonResult>,
        qualifyingRaces: List<SeasonQualifyingRace> = emptyList(),
        sprintRaces: List<SeasonSprintRace> = emptyList(),
        sprintQualifying: Map<Int, List<DomainResult>> = emptyMap(),
        standingPoints: Double? = null
    ): DomainConstructorProfile {

        val qualiByRound  = qualifyingByRound(qualifyingRaces)
        val sprintByRound = sprintsByRound(sprintRaces)

        val raceResults = seasonResults.mapNotNull { race ->
            val results = race.results.orEmpty()
            val first = results.firstOrNull() ?: return@mapNotNull null
            val round = race.round.toPositionOrNull() ?: return@mapNotNull null

            fun driverResult(result: RaceResult) =
                toDriverResult(result, round, qualiByRound, sprintByRound, sprintQualifying)

            DomainConstructorRaceResult(
                round    = round,
                raceName = race.raceName,
                driver1  = driverResult(first),
                driver2  = results.getOrNull(1)?.let(::driverResult)
            )
        }

        val allResults = seasonResults.flatMap { it.results ?: emptyList() }

        val stats = DomainSeasonStats(
            points  = standingPoints,
            wins    = allResults.count { it.position.toPositionOrNull() == 1 },
            podiums = allResults.count { it.position.toPositionOrNull() in 1..3 }
        )

        return DomainConstructorProfile(
            constructor = DomainConstructor(
                constructorId = detail.constructorId,
                name          = detail.name,
                nationality   = detail.nationality
            ),
            seasonStats = stats,
            raceResults = raceResults
        )
    }
}
