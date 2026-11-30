package com.example.f1project.data

import com.example.f1project.domain.NextSessions
import com.example.f1project.domain.mapper.RaceMapper
import com.example.f1project.domain.nextSessions
import java.time.Clock
import java.time.Duration
import java.time.Year

class UpcomingSchedule(private val repository: F1Repository, private val clock: Clock = Clock.systemUTC()) {
    suspend fun load(lead: Duration = Duration.ZERO, refresh: Boolean = false, cacheOnly: Boolean = false): RepositoryResult<NextSessions> {
        val year = Year.now(clock).value
        var upcoming = NextSessions()
        var cached = false
        for (season in year..year + 1) {
            val result = repository.getRaceSchedule(season.toString(), forceRefresh = refresh, cacheOnly = cacheOnly)
            if (result is RepositoryResult.Error) {
                // Nieopublikowany sezon bywa zwracany jako 404 albo jako pusta lista.
                if (result.httpCode == 404) continue
                if (upcoming.session != null) break
                return result
            }
            cached = cached || result is RepositoryResult.Cached
            val races = RaceMapper.mapList(requireNotNull(result.dataOrNull()).mrData.raceTable.races)
            val next = nextSessions(races, clock, lead)
            upcoming = NextSessions(upcoming.session ?: next.session, upcoming.race ?: next.race)
            if (upcoming.session != null && upcoming.race != null) break
        }
        return if (cached) RepositoryResult.Cached(upcoming) else RepositoryResult.Fresh(upcoming)
    }
}
