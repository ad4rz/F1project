package com.example.f1project.domain.mapper

import com.example.f1project.data.remote.ApiDriverDetailResponse
import com.example.f1project.data.remote.ApiSeasonResultsResponse
import com.example.f1project.data.remote.apiGson
import org.junit.Assert.*
import org.junit.Test

class KubicaSeasonTest {
    private val gson = apiGson()
    private inline fun <reified T> snapshot(name: String): T =
        checkNotNull(javaClass.getResourceAsStream("/jolpica/$name.json")).bufferedReader().use {
            gson.fromJson(it, T::class.java)
        }

    private val driver = snapshot<ApiDriverDetailResponse>("kubica").mrData.driverTable.drivers.single()

    @Test fun numberComesFromTheSelectedSeason() {
        for ((season, expected, starts) in listOf(Triple("2008", "4", 18), Triple("2019", "88", 21))) {
            val table = snapshot<ApiSeasonResultsResponse>("kubica-$season").mrData.raceTable
            assertEquals(season, table.season)
            assertEquals(starts, table.races.size)
            assertTrue(table.races.all { it.results!!.single().number == expected })
            val team = table.races.first().results!!.single().constructor.name.orEmpty()
            val profile = ProfileMapper.mapDriverProfile(driver, team, table.races)
            assertEquals(expected, profile.driver.number)
            assertEquals(starts, profile.raceResults.size)
        }
    }

    @Test fun noRaceNumberDoesNotExposeThePermanentNumber() {
        val race = snapshot<ApiSeasonResultsResponse>("kubica-2008").mrData.raceTable.races.first()
        val result = race.results!!.single().copy(number = null)
        val withoutNumber = race.copy(results = listOf(result))
        val profile = ProfileMapper.mapDriverProfile(driver, result.constructor.name.orEmpty(), listOf(withoutNumber))
        assertEquals("", profile.driver.number)
        assertEquals(1, profile.raceResults.size)
    }
}
