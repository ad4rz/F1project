package com.example.f1project.util

import com.example.f1project.data.remote.*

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

internal fun standingsResponse(season: String, points: String = "100") = ApiResponse(
    MRData(StandingsTable(listOf(StandingsList(
        season,
        listOf(DriverStanding("1", points, "1", Driver("test", "Test", "Driver", "TST", "British"), emptyList())),
        listOf(ConstructorStanding("1", points, "1", Constructor("test", "Team", "British")))
    ))))
)
