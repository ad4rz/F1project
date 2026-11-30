package com.example.f1project.domain.mapper

import com.example.f1project.data.remote.Race
import com.example.f1project.domain.SessionKind
import com.example.f1project.domain.model.DomainRace
import com.example.f1project.domain.model.DomainSession

object RaceMapper {
    fun map(dto: Race) = DomainRace(
        season = dto.season,
        round = dto.round.toInt(),
        name = dto.raceName,
        circuitName = dto.circuit.circuitName,
        country = dto.circuit.location.country,
        locality = dto.circuit.location.locality,
        raceDate = dto.date,
        raceTime = dto.time,
        sessions = buildList {
            dto.firstPractice?.let { add(DomainSession(SessionKind.PRACTICE_1, it.date, it.time)) }
            dto.secondPractice?.let { add(DomainSession(SessionKind.PRACTICE_2, it.date, it.time)) }
            dto.thirdPractice?.let { add(DomainSession(SessionKind.PRACTICE_3, it.date, it.time)) }
            dto.sprintQualifying?.let { add(DomainSession(SessionKind.SPRINT_QUALIFYING, it.date, it.time)) }
            dto.sprint?.let { add(DomainSession(SessionKind.SPRINT, it.date, it.time)) }
            dto.qualifying?.let { add(DomainSession(SessionKind.QUALIFYING, it.date, it.time)) }
            if (dto.date != null) add(DomainSession(SessionKind.RACE, dto.date, dto.time))
        }
    )

    fun mapList(dtos: List<Race>) = dtos.map(::map)
}
