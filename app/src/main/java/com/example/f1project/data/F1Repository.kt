package com.example.f1project.data

import android.content.Context
import com.example.f1project.R
import com.example.f1project.data.remote.ApiResponse
import com.example.f1project.data.remote.F1ApiService
import com.example.f1project.data.remote.NetworkUtils
import com.example.f1project.data.remote.ProfileDetail
import com.example.f1project.domain.mapper.RaceMapper
import com.example.f1project.domain.mapper.toFiniteDoubleOrNull
import com.example.f1project.domain.model.DomainRace
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class F1Repository(
    private val context: Context,
    private val normalApi: F1ApiService,
    private val refreshApi: F1ApiService,
    private val cacheOnlyApi: F1ApiService,
    private val onlineCheck: () -> Boolean = { NetworkUtils.isOnline(context) }
) {

    suspend fun getRaceSchedule(
        season: String,
        forceRefresh: Boolean = false,
        cacheOnly: Boolean = false
    ): RepositoryResult<List<DomainRace>> {
        val result = fetchWithCache(forceRefresh, cacheOnly) { it.getRaceSchedule(season) }
        if (result is RepositoryResult.Error) return result
        val races = result.requireData().mrData.raceTable.races
        val rounds = races.map { it.round.toIntOrNull() }
        if (rounds.any { it == null || it <= 0 } || rounds.distinct().size != rounds.size) {
            return RepositoryResult.Error(context.getString(R.string.invalid_schedule))
        }
        val schedule = RaceMapper.mapList(races)
        return if (result is RepositoryResult.Cached) RepositoryResult.Cached(schedule)
        else RepositoryResult.Fresh(schedule)
    }

    suspend fun getDriverStandings(
        season: String,
        forceRefresh: Boolean = false
    ): RepositoryResult<ApiResponse> =
        fetchWithCache(forceRefresh) { it.getDriverStandings(season) }

    suspend fun getConstructorStandings(
        season: String,
        forceRefresh: Boolean = false
    ): RepositoryResult<ApiResponse> =
        fetchWithCache(forceRefresh) { it.getConstructorStandings(season) }

    suspend fun getRaceResults(season: String, round: String) =
        fetchWithCache { it.getRaceResults(season, round) }

    suspend fun getQualifyingResults(season: String, round: String) =
        fetchWithCache { it.getQualifyingResults(season, round) }

    suspend fun getSprintResults(season: String, round: String) =
        fetchWithCache { it.getSprintResults(season, round) }

    internal suspend fun getProfile(type: ProfileType, id: String, season: String): ProfileData =
        coroutineScope {
            val results = async { fetchWithCache { it.getSeasonResults(season, type.path, id) } }
            val qualifying = async { fetchWithCache { it.getSeasonQualifying(season, type.path, id) } }
            val sprints = async { fetchWithCache { it.getSeasonSprints(season, type.path, id) } }
            val standings = async {
                when (type) {
                    ProfileType.DRIVER -> getDriverStandings(season)
                    ProfileType.CONSTRUCTOR -> getConstructorStandings(season)
                }.requireData().standingsFor(season)
            }

            val detail = profileDetail(type, id)
            val table = standings.await()
            val driver = table?.driverStandings?.firstOrNull { it.driver.driverId == id }
            val points = when (type) {
                ProfileType.DRIVER -> driver?.points
                ProfileType.CONSTRUCTOR -> table?.constructorStandings
                    ?.firstOrNull { it.constructor.constructorId == id }?.points
            }

            val raceTable = results.await().requireData().mrData.raceTable
            val races = raceTable.races
            if (raceTable.season != season || races.any { it.results.isNullOrEmpty() }) {
                throw IOException(context.getString(R.string.profile_incomplete))
            }
            // Brak kwalifikacji lub sprintów nie unieważnia wyników wyścigów.
            ProfileData(
                detail = detail,
                team = driver?.constructors?.firstOrNull()?.name.orEmpty(),
                standingPoints = points.toFiniteDoubleOrNull(),
                races = races,
                qualifying = qualifying.await().dataOrNull()?.mrData?.raceTable?.races,
                sprints = sprints.await().dataOrNull()?.mrData?.raceTable?.races
            )
        }

    private suspend fun profileDetail(type: ProfileType, id: String): ProfileDetail = when (type) {
        ProfileType.DRIVER -> fetchWithCache { it.getDriverDetail(id) }.requireData()
            .mrData.driverTable.drivers.firstOrNull()
            ?: throw IOException(context.getString(R.string.profile_driver_missing))
        ProfileType.CONSTRUCTOR -> fetchWithCache { it.getConstructorDetail(id) }.requireData()
            .mrData.constructorTable.constructors.firstOrNull()
            ?: throw IOException(context.getString(R.string.profile_team_missing))
    }

    private suspend fun <T> fetchWithCache(
        forceRefresh: Boolean = false,
        cacheOnly: Boolean = false,
        apiCall: suspend (F1ApiService) -> Response<T>
    ): RepositoryResult<T> {
        return try {
            currentCoroutineContext().ensureActive()
            // Cache-only działa także wtedy, gdy odczyt stanu sieci jest niedostępny.
            val online = !cacheOnly && onlineCheck()
            val service = when {
                cacheOnly -> cacheOnlyApi
                online && forceRefresh -> refreshApi
                else -> normalApi
            }
            val response = apiCall(service)
            currentCoroutineContext().ensureActive()
            response.toRepositoryResult(assumeCached = cacheOnly || !online)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            // Sieć mogła zniknąć po sprawdzeniu połączenia. Spróbuj danych z dysku.
            if (!cacheOnly) {
                try {
                    val response = apiCall(cacheOnlyApi)
                    currentCoroutineContext().ensureActive()
                    return response.toRepositoryResult(assumeCached = true)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    // Zwróć pierwotny błąd dopiero po nieudanej próbie cache.
                }
            }
            currentCoroutineContext().ensureActive()
            RepositoryResult.Error(
                when {
                    cacheOnly -> context.getString(R.string.no_cache)
                    e is HttpException && e.code() == 504 && !onlineCheckSafely() -> context.getString(R.string.offline_empty)
                    e is HttpException -> context.getString(R.string.error_http, e.code())
                    e is com.google.gson.JsonParseException -> context.getString(R.string.error_json)
                    e is java.net.SocketTimeoutException -> context.getString(R.string.error_timeout)
                    e is IOException -> context.getString(R.string.error_network)
                    else -> context.getString(R.string.error_read_data)
                }, (e as? HttpException)?.code()
            )
        }
    }

    private fun onlineCheckSafely() = try { onlineCheck() } catch (_: SecurityException) { false }

    private fun <T> Response<T>.toRepositoryResult(assumeCached: Boolean): RepositoryResult<T> {
        if (!isSuccessful) throw HttpException(this)
        val data = body() ?: throw com.google.gson.JsonParseException("Empty body")
        val fromDisk = raw().cacheResponse != null && raw().networkResponse == null
        return if (assumeCached || fromDisk) RepositoryResult.Cached(data)
        else RepositoryResult.Fresh(data)
    }
}
