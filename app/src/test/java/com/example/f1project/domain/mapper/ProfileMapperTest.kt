package com.example.f1project.domain.mapper

import com.example.f1project.data.remote.Constructor
import com.example.f1project.data.remote.Driver
import com.example.f1project.data.remote.DriverDetail
import com.example.f1project.data.remote.QualifyingResult
import com.example.f1project.data.remote.RaceResult
import com.example.f1project.data.remote.SeasonQualifyingRace
import com.example.f1project.data.remote.SeasonResult
import com.example.f1project.data.remote.SeasonSprintRace
import com.example.f1project.domain.model.DomainResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileMapperTest {

    private val driver = Driver("max_verstappen", "Max", "Verstappen", "Dutch")
    private val team = Constructor("red_bull", "Red Bull", "Austrian")

    private val detail = DriverDetail(
        driverId = "max_verstappen", givenName = "Max", familyName = "Verstappen",
        dateOfBirth = "1997-09-30", nationality = "Dutch"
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
            SeasonResult("1", "Australian GP", listOf(raceResult("3", "15"))),
            SeasonResult("2", "Chinese GP", listOf(raceResult("1", "25")))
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
        assertEquals(7.0, r2.sprint!!.points!!, 0.0)
        assertEquals(5, r2.sprintQualifyingPosition)
        assertTrue(r2.hasSprintWeekend)
    }

    @Test
    fun `driver profile without extra data keeps nulls`() {
        val races = listOf(SeasonResult("1", "Australian GP", listOf(raceResult("3", "15"))))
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
            SeasonResult((index + 1).toString(), "GP", listOf(raceResult(position, "0.5")))
        }
        val profile = ProfileMapper.mapDriverProfile(detail, "Red Bull", races)
        assertEquals(3, profile.seasonStats.podiums)
        assertEquals(1, profile.seasonStats.wins)
        assertNull(profile.seasonStats.points)
        assertNull(profile.raceResults.first().position)
    }

    @Test
    fun `tylko pozycje od 1 do 3 licza sie jako podium zespolu`() {
        val results = listOf("0", "-1", "abc", "1", "2", "3", "4").map { raceResult(it, "0") }
        val profile = ProfileMapper.mapConstructorProfile(
            com.example.f1project.data.remote.ConstructorDetail("red_bull", "Red Bull", "Austrian"),
            listOf(SeasonResult("1", "GP", results))
        )
        assertEquals(3, profile.seasonStats.podiums)
        assertEquals(1, profile.seasonStats.wins)
    }

    @Test
    fun `brak klasyfikacji nie powoduje sumowania punktow z wyscigu i sprintu`() {
        val races = listOf(SeasonResult("1", "GP", listOf(raceResult("4", "12.5"))))
        val sprints = listOf(SeasonSprintRace("1", "GP", listOf(raceResult("1", "8"))))
        val profile = ProfileMapper.mapDriverProfile(detail, "Red Bull", races, sprintRaces = sprints)
        assertNull(profile.seasonStats.points)
        assertEquals(12.5, profile.raceResults.single().points!!, 0.0)
        assertEquals(8.0, profile.raceResults.single().sprint!!.points!!, 0.0)
        assertEquals(0, profile.seasonStats.podiums)
        assertEquals(0, profile.seasonStats.wins)
    }

    @Test fun absentOrInvalidPointsDoNotProduceZeroForRaceOrSprint() {
        val result = raceResult("4", "NaN")
        val races = listOf(SeasonResult("1", "GP", listOf(result)))
        val sprints = listOf(SeasonSprintRace("1", "GP", listOf(result.copy(points = null))))
        val profile = ProfileMapper.mapDriverProfile(detail, "Red Bull", races, sprintRaces = sprints)
        assertNull(profile.raceResults.single().points)
        assertNull(profile.raceResults.single().sprint!!.points)
    }

    @Test fun seasonNumberBelongsToTheRequestedDriverAndMayDifferFromPermanentNumber() {
        val other = raceResult("1", "25").copy(driver = driver.copy(driverId = "other"), number = "88")
        val race = SeasonResult("1", "GP", listOf(other, raceResult("2", "18")))
        val profile = ProfileMapper.mapDriverProfile(detail, "Red Bull", listOf(race))
        assertEquals("1", profile.driver.number)
        assertEquals(2, profile.raceResults.single().position)
    }

    @Test fun onlyAnUnambiguousNumberFromTheSeasonIsShown() {
        fun race(round: String, number: String?) = SeasonResult(
            round, "GP", listOf(raceResult("1", "25").copy(number = number))
        )
        fun number(vararg rounds: SeasonResult) =
            ProfileMapper.mapDriverProfile(detail, "Red Bull", rounds.toList()).driver.number
        assertEquals("33", number(race("1", null), race("2", "33"), race("5", "33")))
        assertEquals("", number(race("10", "1"), race("2", "33"), race("5", "33")))
        assertEquals("", number(race("10", "1"), race("2", "33")))
        assertEquals("", number(race("1", null), race("2", " "), race("3", "N/A")))
        assertEquals("", number())
    }

    @Test
    fun `fragment innego nazwiska nie dopasowuje kierowcy`() {
        assertFalse(ProfileMapper.matchesDriverName("Test Verstappenson", "Verstappen"))
    }

}
