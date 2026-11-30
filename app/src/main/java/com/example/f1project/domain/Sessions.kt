package com.example.f1project.domain

import com.example.f1project.domain.model.DomainRace
import com.example.f1project.domain.model.DomainSession
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeParseException

enum class SessionKind(val resultKey: String? = null) {
    PRACTICE_1, PRACTICE_2, PRACTICE_3,
    SPRINT_QUALIFYING("sprint_qualifying"), SPRINT("sprint"), QUALIFYING("qualifying"), RACE("race")
}

data class ScheduledSession(val raceName: String, val kind: SessionKind, val dateTime: ZonedDateTime) {
    val isRace get() = kind == SessionKind.RACE
}

data class NextSessions(val session: ScheduledSession? = null, val race: ScheduledSession? = null)

fun DomainSession.startTime(): ZonedDateTime? {
    if (date == null || time == null) return null
    return try {
        ZonedDateTime.parse("${date}T${time}")
    } catch (_: DateTimeParseException) {
        null
    }
}

// W wynikach z archiwum znana data wystarcza po zakończeniu dnia w UTC.
fun DomainSession.resultsAvailable(clock: Clock): Boolean {
    if (kind.resultKey == null) return false
    val start = startTime()
    if (start != null) return !start.toInstant().plus(Duration.ofHours(2)).isAfter(clock.instant())
    if (date == null || time != null) return false
    return try {
        LocalDate.parse(date).isBefore(LocalDate.now(clock.withZone(java.time.ZoneOffset.UTC)))
    } catch (_: DateTimeParseException) {
        false
    }
}

// Ten sam próg czasu obsługuje odliczanie i alarm z wyprzedzeniem.
fun nextSessions(races: List<DomainRace>, clock: Clock, lead: Duration = Duration.ZERO): NextSessions {
    val after = clock.instant().plus(lead)
    val events = races.flatMap { race ->
        race.sessions.mapNotNull { session ->
            val start = session.startTime() ?: return@mapNotNull null
            if (start.toInstant().isAfter(after)) ScheduledSession(race.name, session.kind, start) else null
        }
    }.sortedBy { it.dateTime.toInstant() }
    return NextSessions(events.firstOrNull(), events.firstOrNull { it.isRace })
}
