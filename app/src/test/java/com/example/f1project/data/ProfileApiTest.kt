package com.example.f1project.data

import com.example.f1project.data.remote.F1ApiService
import com.example.f1project.data.remote.apiGson
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ProfileApiTest {
    @Test fun bothProfileTypesUseTheOriginalJolpicaPathsAndDecodeTheSameFormat() = runTest {
        val urls = mutableListOf<String>()
        val body = """{"MRData":{"RaceTable":{"season":"2025","Races":[
            {"round":"1","raceName":"GP","Results":[],"SprintResults":[],"QualifyingResults":[]}
        ]}}}"""
        // Prawdziwy Retrofit i Gson, a odpowiedź pochodzi z lokalnego interceptora.
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            urls.add(request.url.toString())
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(200)
                .message("OK").body(body.toResponseBody()).build()
        }.build()
        val api = Retrofit.Builder().baseUrl(F1ApiService.BASE_URL).client(client)
            .addConverterFactory(GsonConverterFactory.create(apiGson())).build()
            .create(F1ApiService::class.java)

        for (type in ProfileType.entries) {
            val result = api.getSeasonResults("2025", type.path, "test").body()!!
            assertEquals("GP", result.mrData.raceTable.races.single().raceName)
            api.getSeasonQualifying("2025", type.path, "test")
            api.getSeasonSprints("2025", type.path, "test")
        }
        val expected = listOf("drivers", "constructors").flatMap { category ->
            listOf("results", "qualifying", "sprint").map { endpoint ->
                "https://api.jolpi.ca/ergast/f1/2025/$category/test/$endpoint.json?limit=100"
            }
        }
        assertEquals(expected, urls)
    }
}
