package com.example.f1project.domain.mapper

import com.example.f1project.data.remote.Constructor
import com.example.f1project.data.remote.ConstructorStanding
import com.example.f1project.data.remote.Driver
import com.example.f1project.data.remote.DriverStanding
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StandingsMapperTest {

    @Test
    fun `mapDriver laczy imie i nazwisko w fullName`() {
        val dto = buildDriverStanding(givenName = "Max", familyName = "Verstappen")
        val result = StandingsMapper.mapDriver(dto)
        assertEquals("Max Verstappen", result.driver.fullName)
    }

    @Test
    fun `mapDriver konwertuje pozycje ze String na Int`() {
        val dto = buildDriverStanding(position = "3")
        val result = StandingsMapper.mapDriver(dto)
        assertEquals(3, result.position)
    }

    @Test
    fun `mapDriver konwertuje punkty ze String na Double`() {
        val dto = buildDriverStanding(points = "247.5")
        val result = StandingsMapper.mapDriver(dto)
        assertEquals(247.5, result.points, 0.001)
    }

    @Test
    fun `mapDriver zwraca null dla nieprawidlowej pozycji`() {
        val dto = buildDriverStanding(position = "abc")
        val result = StandingsMapper.mapDriver(dto)
        assertNull(result.position)
    }

    @Test
    fun `mapDriver zachowuje driverId`() {
        val dto = buildDriverStanding(driverId = "max_verstappen")
        val result = StandingsMapper.mapDriver(dto)
        assertEquals("max_verstappen", result.driver.driverId)
    }

    @Test
    fun `mapDriver zachowuje nationality`() {
        val dto = buildDriverStanding(nationality = "Dutch")
        val result = StandingsMapper.mapDriver(dto)
        assertEquals("Dutch", result.driver.nationality)
    }

    @Test
    fun `mapDriver ustawia konstruktor null gdy lista pusta`() {
        val dto = buildDriverStanding(constructors = emptyList())
        val result = StandingsMapper.mapDriver(dto)
        assertNull(result.constructor)
    }

    @Test
    fun `mapDriver pobiera pierwszego konstruktora z listy`() {
        val dto = buildDriverStanding(
            constructors = listOf(
                Constructor("red_bull", "Red Bull Racing", "Austrian"),
                Constructor("mercedes", "Mercedes", "German")
            )
        )
        val result = StandingsMapper.mapDriver(dto)
        assertEquals("red_bull", result.constructor?.constructorId)
    }

    @Test
    fun `mapDriverList mapuje cala liste`() {
        val dtos = listOf(
            buildDriverStanding(position = "1", givenName = "Max", familyName = "Verstappen"),
            buildDriverStanding(position = "2", givenName = "Lando", familyName = "Norris")
        )
        val results = StandingsMapper.mapDriverList(dtos)
        assertEquals(2, results.size)
        assertEquals("Max Verstappen", results[0].driver.fullName)
        assertEquals("Lando Norris", results[1].driver.fullName)
    }

    @Test
    fun `mapDriverList zwraca pusta liste dla pustego wejscia`() {
        val results = StandingsMapper.mapDriverList(emptyList())
        assertEquals(0, results.size)
    }

    @Test
    fun `mapConstructor zachowuje constructorId`() {
        val dto = ConstructorStanding(
            position = "1",
            points = "500",
            wins = "10",
            constructor = Constructor(
                constructorId = "red_bull",
                name = "Red Bull Racing",
                nationality = "Austrian"
            )
        )
        val result = StandingsMapper.mapConstructor(dto)
        assertEquals("red_bull", result.constructor.constructorId)
        assertEquals("Red Bull Racing", result.constructor.name)
    }

    @Test
    fun `mapConstructor konwertuje punkty na Double`() {
        val dto = ConstructorStanding(
            position = "1",
            points = "600.5",
            wins = "12",
            constructor = Constructor("ferrari", "Ferrari", "Italian")
        )
        val result = StandingsMapper.mapConstructor(dto)
        assertEquals(600.5, result.points, 0.001)
    }

    @Test
    fun `mapConstructorList mapuje cala liste`() {
        val dtos = listOf(
            ConstructorStanding("1", "500", "10",
                Constructor("red_bull", "Red Bull Racing", "Austrian")),
            ConstructorStanding("2", "400", "5",
                Constructor("ferrari", "Ferrari", "Italian"))
        )
        val results = StandingsMapper.mapConstructorList(dtos)
        assertEquals(2, results.size)
        assertEquals("Red Bull Racing", results[0].constructor.name)
        assertEquals("Ferrari", results[1].constructor.name)
    }

    @Test
    fun `nieznana pozycja nie usuwa rekordu i jest na koncu klasyfikacji`() {
        val invalid = listOf(null, "", "0", "-1", "abc")
        val rows = invalid.map { buildDriverStanding(position = it) } +
                buildDriverStanding(position = "2") + buildDriverStanding(position = "1")
        val mapped = StandingsMapper.mapDriverList(rows)
        assertEquals(7, mapped.size)
        assertEquals(listOf(1, 2), mapped.take(2).map { it.position })
        mapped.drop(2).forEach { assertNull(it.position) }
    }

    @Test
    fun `konstruktor z pozycja zero nie otrzymuje fikcyjnej pozycji`() {
        val dto = ConstructorStanding("0", "100", "0", Constructor("mclaren", "McLaren", "British"))
        assertNull(StandingsMapper.mapConstructor(dto).position)
    }

    @Test
    fun `brak listy konstruktorow jest obslugiwany`() {
        val dto = buildDriverStanding().copy(constructors = null)
        assertNull(StandingsMapper.mapDriver(dto).constructor)
    }

    @Test
    fun `nieskonczone punkty nie trafiaja do modelu`() {
        assertEquals(0.0, StandingsMapper.mapDriver(buildDriverStanding(points = "NaN")).points, 0.0)
    }

    private fun buildDriverStanding(
        position: String? = "1",
        points: String = "300",
        wins: String = "10",
        driverId: String = "max_verstappen",
        givenName: String = "Max",
        familyName: String = "Verstappen",
        nationality: String = "Dutch",
        constructors: List<Constructor> = listOf(
            Constructor("red_bull", "Red Bull Racing", "Austrian")
        )
    ) = DriverStanding(
        position = position,
        points = points,
        wins = wins,
        driver = Driver(
            driverId = driverId,
            givenName = givenName,
            familyName = familyName,
            code = "VER",
            nationality = nationality
        ),
        constructors = constructors
    )
}
