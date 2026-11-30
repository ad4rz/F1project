package com.example.f1project.domain.mapper

import com.example.f1project.data.remote.Constructor
import com.example.f1project.data.remote.Driver
import com.example.f1project.data.remote.DriverDetail
import com.example.f1project.data.remote.DriverSeasonResult
import com.example.f1project.data.remote.QualifyingResult
import com.example.f1project.data.remote.RaceResult
import com.example.f1project.data.remote.SeasonQualifyingRace
import com.example.f1project.data.remote.SeasonSprintRace
import com.example.f1project.domain.model.DomainResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileMapperTest {

    private val driver = Driver("max_verstappen", "Max", "Verstappen", "VER", "Dutch")
    private val team = Constructor("red_bull", "Red Bull", "Austrian")

    private val detail = DriverDetail(
        driverId = "max_verstappen", givenName = "Max", familyName = "Verstappen",
        dateOfBirth = "1997-09-30", nationality = "Dutch", permanentNumber = "1",
        code = "VER", url = null
    )

    private fun raceResult(position: String, points: String) = RaceResult(
        number = "1", position = position, points = points, driver = driver,
        constructor = team, grid = "1", status = "Finished", time = null
    )

    private fun sprintQualiResult(position: Int, fullName: String) = DomainResult(
        position = position, driverFullName = fullName, constructorName = "Red Bull Racing",
        constructorId = "red_bull", nationality = "NED", points = null, timeOrStatus = null,
        q1 = null, q2 = null, q3 = null
    )

    @Test
    fun `driver profile merges race, qualifying, sprint and sprint qualifying by round`() {
        val races = listOf(
            DriverSeasonResult("1", "Australian GP", listOf(raceResult("3", "15"))),
            DriverSeasonResult("2", "Chinese GP", listOf(raceResult("1", "25")))
        )
        val quali = listOf(
            SeasonQualifyingRace(
                "1", "Australian GP",
                listOf(QualifyingResult("1", driver, team, "1:20.0", "1:19.0", "1:18.0"))
            ),
            SeasonQualifyingRace(
                "2", "Chinese GP",
                listOf(QualifyingResult("4", driver, team, null, null, null))
            )
        )
        val sprints = listOf(SeasonSprintRace("2", "Chinese GP", listOf(raceResult("2", "7"))))
        val sprintQuali = mapOf(
            2 to listOf(
                sprintQualiResult(1, "Lando NORRIS"),
                sprintQualiResult(5, "Max VERSTAPPEN")
            )
        )

        val profile = ProfileMapper.mapDriverProfile(
            detail, "Red Bull", races, quali, sprints, sprintQuali
        )

        val r1 = profile.raceResults[0]
        assertEquals(3, r1.position)
        assertEquals(1, r1.qualifyingPosition)
        assertFalse(r1.hasSprintWeekend)

        val r2 = profile.raceResults[1]
        assertEquals(4, r2.qualifyingPosition)
        assertEquals(2, r2.sprint?.position)
        assertEquals(7.0, r2.sprint?.points ?: 0.0, 0.0)
        assertEquals(5, r2.sprintQualifyingPosition)
        assertTrue(r2.hasSprintWeekend)
    }

    @Test
    fun `driver profile without extra data keeps nulls`() {
        val races = listOf(DriverSeasonResult("1", "Australian GP", listOf(raceResult("3", "15"))))
        val profile = ProfileMapper.mapDriverProfile(detail, "Red Bull", races)
        assertNull(profile.raceResults[0].qualifyingPosition)
        assertNull(profile.raceResults[0].sprint)
        assertNull(profile.raceResults[0].sprintQualifyingPosition)
    }

    @Test
    fun `driver name matching ignores case and diacritics`() {
        assertTrue(ProfileMapper.matchesDriverName("Nico HULKENBERG", "Hülkenberg"))
        assertTrue(ProfileMapper.matchesDriverName("Sergio PEREZ", "Pérez"))
        assertFalse(ProfileMapper.matchesDriverName("Lando NORRIS", "Verstappen"))
    }
    @Test
    fun `tylko pozycje od 1 do 3 licza sie jako podium kierowcy`() {
        val races = listOf("0", "-1", "abc", "1", "2", "3", "4").mapIndexed { index, position ->
            DriverSeasonResult((index + 1).toString(), "GP", listOf(raceResult(position, "0.5")))
        }
        val profile = ProfileMapper.mapDriverProfile(detail, "Red Bull", races)
        assertEquals(3, profile.seasonStats.podiums)
        assertEquals(1, profile.seasonStats.wins)
        assertEquals(3.5, profile.seasonStats.points, 0.0)
        assertNull(profile.raceResults.first().position)
    }

    @Test
    fun `tylko pozycje od 1 do 3 licza sie jako podium zespolu`() {
        val results = listOf("0", "-1", "abc", "1", "2", "3", "4").map { raceResult(it, "0") }
        val profile = ProfileMapper.mapConstructorProfile(
            com.example.f1project.data.remote.ConstructorDetail("red_bull", "Red Bull", "Austrian", null),
            listOf(com.example.f1project.data.remote.ConstructorSeasonResult("1", "GP", results))
        )
        assertEquals(3, profile.seasonStats.podiums)
        assertEquals(1, profile.seasonStats.wins)
    }

    @Test
    fun `punkty ze sprintu sa sumowane ale podium sprintu nie jest podium GP`() {
        val races = listOf(DriverSeasonResult("1", "GP", listOf(raceResult("4", "12.5"))))
        val sprints = listOf(SeasonSprintRace("1", "GP", listOf(raceResult("1", "8"))))
        val profile = ProfileMapper.mapDriverProfile(detail, "Red Bull", races, sprintRaces = sprints)
        assertEquals(20.5, profile.seasonStats.points, 0.0)
        assertEquals(0, profile.seasonStats.podiums)
        assertEquals(0, profile.seasonStats.wins)
    }

    @Test
    fun `fragment innego nazwiska nie dopasowuje kierowcy`() {
        assertFalse(ProfileMapper.matchesDriverName("Test Verstappenson", "Verstappen"))
    }

}
