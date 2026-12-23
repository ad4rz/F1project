package com.example.f1project.data.remote

import android.content.Context
import okhttp3.Cache
import okhttp3.CacheControl
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.IOException
import java.time.Year
import java.time.ZoneOffset
import java.util.concurrent.TimeUnit

internal fun cacheSeconds(url: HttpUrl, year: Int, sessionYear: Int? = null): Int {
    val path = url.pathSegments
    val idx = path.indexOf("f1")
    val season = sessionYear ?: url.queryParameter("year")?.toIntOrNull()
        ?: if (idx >= 0) path.getOrNull(idx + 1)?.removeSuffix(".json")?.toIntOrNull() else null
    return if (season != null && season < year) 30 * 24 * 60 * 60 else 5 * 60
}

internal fun withCachePolicy(response: okhttp3.Response, currentYear: Int): okhttp3.Response {
    return when {
        response.code in 400..599 -> response.newBuilder().header("Cache-Control", "no-store").build()
        response.code != 200 || response.cacheControl.noStore || response.cacheControl.isPrivate -> response
        else -> {
            val request = response.request
            val seconds = cacheSeconds(request.url, currentYear, request.tag(SeasonHint::class.java)?.year)
            response.newBuilder().header("Cache-Control", "max-age=$seconds").removeHeader("Pragma").build()
        }
    }
}

class F1Services(private val context: Context) {
    private val diskOnly = CacheControl.Builder().onlyIfCached().maxStale(7, TimeUnit.DAYS).build()
    private val widgetCache = CacheControl.Builder().onlyIfCached().maxStale(1, TimeUnit.DAYS).build()
    private val cache = Cache(File(context.cacheDir, "http_cache_f1"), 10L * 1024 * 1024)
    private val client = OkHttpClient.Builder()
        .cache(cache)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(35, TimeUnit.SECONDS)
        .addNetworkInterceptor { chain ->
            val response = chain.proceed(chain.request())
            withCachePolicy(response, Year.now(ZoneOffset.UTC).value)
        }
        .build()

    private fun clientWith(policy: CacheControl?, offlineFallback: Boolean = false) =
        client.newBuilder().addInterceptor(Interceptor { chain ->
            val request = chain.request()
            val effective = policy ?: if (NetworkUtils.isOnline(context)) null else diskOnly
            val outgoing = if (effective == null) request else request.newBuilder().cacheControl(effective).build()
            if (offlineFallback && effective == null) {
                try {
                    chain.proceed(outgoing)
                } catch (e: IOException) {
                    if (chain.call().isCanceled()) throw e
                    val cached = chain.proceed(request.newBuilder().cacheControl(diskOnly).build())
                    if (!cached.isSuccessful) {
                        cached.close()
                        throw e
                    }
                    cached
                }
            } else chain.proceed(outgoing)
        }).build()

    private val converter = GsonConverterFactory.create(apiGson())
    private inline fun <reified T> service(url: String, http: OkHttpClient): T =
        Retrofit.Builder().baseUrl(url).client(http).addConverterFactory(converter)
            .build().create(T::class.java)

    val api by lazy { service<F1ApiService>(F1ApiService.BASE_URL, clientWith(null)) }
    val refresh by lazy { service<F1ApiService>(F1ApiService.BASE_URL, clientWith(CacheControl.FORCE_NETWORK)) }
    val cacheOnly by lazy { service<F1ApiService>(F1ApiService.BASE_URL, clientWith(widgetCache)) }
    val openF1 by lazy { service<OpenF1ApiService>(OpenF1ApiService.BASE_URL, clientWith(null, offlineFallback = true)) }
}
