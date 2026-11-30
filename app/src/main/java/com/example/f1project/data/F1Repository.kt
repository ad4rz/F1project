package com.example.f1project.data

import android.content.Context
import com.example.f1project.R
import com.example.f1project.data.remote.ApiConstructorDetailResponse
import com.example.f1project.data.remote.ApiConstructorResultsResponse
import com.example.f1project.data.remote.ApiDriverDetailResponse
import com.example.f1project.data.remote.ApiDriverResultsResponse
import com.example.f1project.data.remote.ApiQualifyingResponse
import com.example.f1project.data.remote.ApiRaceResponse
import com.example.f1project.data.remote.ApiResponse
import com.example.f1project.data.remote.ApiResultsResponse
import com.example.f1project.data.remote.ApiSeasonQualifyingResponse
import com.example.f1project.data.remote.ApiSeasonSprintResponse
import com.example.f1project.data.remote.F1ApiService
import com.example.f1project.data.remote.NetworkUtils
import kotlinx.coroutines.CancellationException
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
        cacheOnly: Boolean    = false
    ): RepositoryResult<ApiRaceResponse> {
        val result = fetchWithCache(forceRefresh, cacheOnly) { it.getRaceSchedule(season) }
        val races = result.dataOrNull()?.mrData?.raceTable?.races ?: return result
        val rounds = races.map { it.round.toIntOrNull() }
        if (rounds.any { it == null || it <= 0 } || rounds.distinct().size != rounds.size) {
            return RepositoryResult.Error(context.getString(R.string.invalid_schedule))
        }
        return result
    }

    suspend fun getDriverStandings(
        season: String,
        forceRefresh: Boolean = false,
        cacheOnly: Boolean    = false
    ): RepositoryResult<ApiResponse> =
        fetchWithCache(forceRefresh, cacheOnly) { it.getDriverStandings(season) }

    suspend fun getConstructorStandings(
        season: String,
        forceRefresh: Boolean = false,
        cacheOnly: Boolean    = false
    ): RepositoryResult<ApiResponse> =
        fetchWithCache(forceRefresh, cacheOnly) { it.getConstructorStandings(season) }

    suspend fun getRaceResults(
        season: String,
        round: String,
        forceRefresh: Boolean = false
    ): RepositoryResult<ApiResultsResponse> =
        fetchWithCache(forceRefresh) { it.getRaceResults(season, round) }

    suspend fun getQualifyingResults(
        season: String,
        round: String,
        forceRefresh: Boolean = false
    ): RepositoryResult<ApiQualifyingResponse> =
        fetchWithCache(forceRefresh) { it.getQualifyingResults(season, round) }

    suspend fun getSprintResults(
        season: String,
        round: String,
        forceRefresh: Boolean = false
    ): RepositoryResult<ApiResultsResponse> =
        fetchWithCache(forceRefresh) { it.getSprintResults(season, round) }

    suspend fun getDriverDetail(
        driverId: String,
        forceRefresh: Boolean = false
    ): RepositoryResult<ApiDriverDetailResponse> =
        fetchWithCache(forceRefresh) { it.getDriverDetail(driverId) }

    suspend fun getDriverSeasonResults(
        season: String,
        driverId: String,
        forceRefresh: Boolean = false
    ): RepositoryResult<ApiDriverResultsResponse> =
        fetchWithCache(forceRefresh) { it.getDriverSeasonResults(season, driverId) }

    suspend fun getConstructorDetail(
        constructorId: String,
        forceRefresh: Boolean = false
    ): RepositoryResult<ApiConstructorDetailResponse> =
        fetchWithCache(forceRefresh) { it.getConstructorDetail(constructorId) }

    suspend fun getConstructorSeasonResults(
        season: String,
        constructorId: String,
        forceRefresh: Boolean = false
    ): RepositoryResult<ApiConstructorResultsResponse> =
        fetchWithCache(forceRefresh) { it.getConstructorSeasonResults(season, constructorId) }

    suspend fun getDriverSeasonQualifying(
        season: String,
        driverId: String,
        forceRefresh: Boolean = false
    ): RepositoryResult<ApiSeasonQualifyingResponse> =
        fetchWithCache(forceRefresh) { it.getDriverSeasonQualifying(season, driverId) }

    suspend fun getDriverSeasonSprints(
        season: String,
        driverId: String,
        forceRefresh: Boolean = false
    ): RepositoryResult<ApiSeasonSprintResponse> =
        fetchWithCache(forceRefresh) { it.getDriverSeasonSprints(season, driverId) }

    suspend fun getConstructorSeasonQualifying(
        season: String,
        constructorId: String,
        forceRefresh: Boolean = false
    ): RepositoryResult<ApiSeasonQualifyingResponse> =
        fetchWithCache(forceRefresh) { it.getConstructorSeasonQualifying(season, constructorId) }

    suspend fun getConstructorSeasonSprints(
        season: String,
        constructorId: String,
        forceRefresh: Boolean = false
    ): RepositoryResult<ApiSeasonSprintResponse> =
        fetchWithCache(forceRefresh) { it.getConstructorSeasonSprints(season, constructorId) }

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
