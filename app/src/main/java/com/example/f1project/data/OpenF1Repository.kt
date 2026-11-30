package com.example.f1project.data

import com.example.f1project.R
import com.example.f1project.data.remote.OpenF1ApiService
import com.example.f1project.data.remote.SeasonHint
import com.example.f1project.data.remote.OpenF1Session
import com.example.f1project.domain.mapper.OpenF1Mapper
import com.example.f1project.domain.model.DomainResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import java.text.Normalizer
import java.time.Clock
import java.time.LocalDate
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

data class SprintQualifyingRef(
    val round: Int,
    val location: String,
    val date: String?
)

class OpenF1Repository(
    private val api: OpenF1ApiService,
    private val clock: Clock = Clock.systemUTC(),
    private val elapsedMillis: () -> Long = { System.nanoTime() / 1_000_000 }
) {
    private data class CacheEntry<T>(val value: T, val storedAt: Long)

    private val resultsCache = ConcurrentHashMap<Int, CacheEntry<List<DomainResult>>>()
    private val sessionsCache = ConcurrentHashMap<Int, CacheEntry<List<OpenF1Session>>>()
    private val callMutex = Mutex()
    private var lastCallAt: Long? = null

    suspend fun getSprintQualifyingForSeason(
        repository: F1Repository,
        season: String
    ): Map<Int, List<DomainResult>> {
        val year = season.toIntOrNull() ?: return emptyMap()
        val schedule = repository.getRaceSchedule(season).dataOrNull() ?: return emptyMap()
        val today = LocalDate.now(clock).toString()
        val rounds = schedule.mrData.raceTable.races.mapNotNull { race ->
            val date = race.sprintQualifying?.date ?: return@mapNotNull null
            if (date > today) return@mapNotNull null
            val round = race.round.toIntOrNull()?.takeIf { it > 0 } ?: return@mapNotNull null
            SprintQualifyingRef(round, race.circuit.location.locality, date)
        }
        return getSprintQualifyingForRounds(year, rounds)
    }

    suspend fun getSprintQualifyingForRounds(
        year: Int,
        rounds: List<SprintQualifyingRef>
    ): Map<Int, List<DomainResult>> {
        val results = mutableMapOf<Int, List<DomainResult>>()
        for (ref in rounds) {
            currentCoroutineContext().ensureActive()
            val result = getSprintQualifyingResults(year, ref.round, ref.location, ref.date)
            if (result is OpenF1Result.Success) results[ref.round] = result.data
        }
        return results
    }

    suspend fun getSprintQualifyingResults(
        year: Int,
        round: Int,
        location: String,
        sessionDate: String? = null
    ): OpenF1Result<List<DomainResult>> {
        return try {
            currentCoroutineContext().ensureActive()
            if (year < 2023 || round <= 0) {
                return OpenF1Result.Error(R.string.open_season)
            }
            val sessions = sessionsCache[year]?.freshValue()
                ?: call { api.getAllSessions(year) }.also {
                    if (it.isNotEmpty()) sessionsCache[year] = CacheEntry(it, elapsedMillis())
                }
            val candidates = sessions.filter {
                it.year == year && it.sessionName.lowercase(Locale.ROOT) in
                        setOf("sprint qualifying", "sprint shootout")
            }
            val session = pickSession(candidates, location, sessionDate)
                ?: return OpenF1Result.Error(R.string.open_match, location)

            resultsCache[session.sessionKey]?.freshValue()?.let {
                return OpenF1Result.Success(it)
            }
            val rows = call { api.getSessionResult(session.sessionKey, SeasonHint(year)) }
            if (rows.isEmpty()) {
                return OpenF1Result.Error(R.string.no_results)
            }
            // Wymagamy także danych kierowców, aby profile mogły dopasować wyniki.
            val drivers = call { api.getDrivers(session.sessionKey, SeasonHint(year)) }
            if (drivers.isEmpty()) {
                return OpenF1Result.Error(R.string.open_drivers)
            }
            val results = OpenF1Mapper.mapResults(rows, drivers)
            currentCoroutineContext().ensureActive()
            resultsCache[session.sessionKey] = CacheEntry(results, elapsedMillis())
            OpenF1Result.Success(results)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            OpenF1Result.Error(R.string.open_error)
        }
    }

    private fun <T> CacheEntry<T>.freshValue(): T? =
        value.takeIf { elapsedMillis() - storedAt in 0 until CACHE_TTL_MS }

    private suspend fun <T> call(block: suspend () -> T): T = callMutex.withLock {
        for (attempt in 0..MAX_RETRIES) {
            currentCoroutineContext().ensureActive()
            lastCallAt?.let { previous ->
                val wait = MIN_CALL_INTERVAL_MS - (elapsedMillis() - previous)
                if (wait > 0) delay(wait)
            }
            try {
                return@withLock block()
            } catch (e: HttpException) {
                if (e.code() != 429 || attempt == MAX_RETRIES) throw e
                delay(RETRY_DELAY_MS * (attempt + 1))
            } finally {
                lastCallAt = elapsedMillis()
            }
        }
        error("Nie udało się pobrać danych OpenF1")
    }

    internal fun pickSession(
        sessions: List<OpenF1Session>,
        location: String,
        sessionDate: String?
    ): OpenF1Session? {
        if (!sessionDate.isNullOrBlank()) {
            // Numer rundy GP nie jest indeksem na liście weekendów sprintowych.
            return sessions.singleOrNull { it.dateStart?.take(10) == sessionDate }
        }
        val target = normalizeLocation(location)
        if (target.isEmpty()) return null
        return sessions.singleOrNull {
            normalizeLocation(it.location.orEmpty()) == target ||
                    normalizeLocation(it.circuitShortName.orEmpty()) == target
        }
    }

    private fun normalizeLocation(value: String): String {
        val normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .lowercase(Locale.ROOT)
            .replace('-', ' ')
            .trim()
            .replace(Regex("\\s+"), " ")
        return when (normalized) {
            "monte carlo" -> "monaco"
            "marina bay" -> "singapore"
            "americas" -> "austin"
            "yas island", "yas marina" -> "abu dhabi"
            "miami gardens" -> "miami"
            "losail" -> "lusail"
            else -> normalized
        }
    }

    private companion object {
        const val CACHE_TTL_MS = 5 * 60 * 1000L
        const val MIN_CALL_INTERVAL_MS = 400L
        const val RETRY_DELAY_MS = 1500L
        const val MAX_RETRIES = 2
    }
}

sealed class OpenF1Result<out T> {
    data class Success<T>(val data: T) : OpenF1Result<T>()
    data class Error(@androidx.annotation.StringRes val messageId: Int, val detail: String = "") : OpenF1Result<Nothing>()
}
