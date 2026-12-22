package com.example.f1project.util

import com.example.f1project.data.remote.*
import com.example.f1project.domain.mapper.RaceMapper

internal fun raceResponse(season: String = "2025", name: String = "GP $season") = ApiRaceResponse(
    MRDataRaces(RaceTable(season, listOf(Race(
        season = season,
        round = "1",
        raceName = name,
        circuit = Circuit("bahrain", "Bahrain", Location("Bahrain", "Sakhir")),
        date = "$season-03-02",
        time = "15:00:00Z",
        firstPractice = null,
        secondPractice = null,
        thirdPractice = null,
        qualifying = null,
        sprint = null,
        sprintQualifying = null
    ))))
)

internal fun schedule(season: String = "2025") =
    RaceMapper.mapList(raceResponse(season).mrData.raceTable.races)

internal fun standingsResponse(season: String, points: String = "100") = ApiResponse(
    MRData(StandingsTable(listOf(StandingsList(
        season,
        listOf(DriverStanding("1", points, Driver("test", "Test", "Driver", "British"), emptyList())),
        listOf(ConstructorStanding("1", points, Constructor("test", "Team", "British")))
    ))))
)
