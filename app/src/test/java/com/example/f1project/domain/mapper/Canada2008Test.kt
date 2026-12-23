package com.example.f1project.domain.mapper

import com.example.f1project.data.remote.ApiResultsResponse
import com.example.f1project.data.remote.RaceTime
import com.example.f1project.data.remote.apiGson
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Test

class Canada2008Test {
    private fun snapshot(name: String) = checkNotNull(
        javaClass.getResourceAsStream("/jolpica/canada-2008-$name.json")
    ).bufferedReader().use { it.readText() }

    private fun savedRace(name: String) = JsonParser.parseString(snapshot(name)).asJsonObject["MRData"]
        .asJsonObject["RaceTable"].asJsonObject["Races"].asJsonArray.single().asJsonObject

    private val gson = apiGson()
    private val race = gson.fromJson(snapshot("results"), ApiResultsResponse::class.java).mrData.raceTable.races!!.single()
    private val results = checkNotNull(race.results)
    private val winner = results.first()

    @Test fun savedLapTimesAndRaceTotalDifferBy220Milliseconds() {
        val laps = savedRace("laps")["Laps"].asJsonArray
        assertEquals((1..70).toList(), laps.map { it.asJsonObject["number"].asInt })
        val millis = laps.sumOf { lap ->
            val timing = lap.asJsonObject["Timings"].asJsonArray.single().asJsonObject
            assertEquals("kubica", timing["driverId"].asString)
            val (minutes, seconds, ms) = timing["time"].asString.split(':', '.')
            minutes.toInt() * 60_000 + seconds.toInt() * 1_000 + ms.toInt()
        }
        val total = savedRace("results")["Results"].asJsonArray.first().asJsonObject["Time"].asJsonObject["millis"].asInt
        assertEquals(220, millis - total)
    }

    @Test fun allTimesAndStatusesMatchTheApiResponse() {
        val rows = ResultsMapper.mapRaceResultList(results)
        assertEquals("1:36:24.227", winner.time!!.time)
        assertEquals(results.map { it.time?.time ?: it.status }, rows.map { it.timeOrStatus })
    }

    @Test fun updatedTimeAndMissingTimeAreHandledWithoutOverrides() {
        for (value in listOf("1:36:24.333", null)) {
            val result = winner.copy(time = value?.let(::RaceTime))
            val row = ResultsMapper.mapRaceResult(result)
            assertEquals(value ?: result.status, row.timeOrStatus)
        }
    }
}
