package com.example.f1project.data

import com.example.f1project.data.remote.*
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.*
import org.junit.Test

class ApiJsonTest {
    private val gson = apiGson()
    private val race = """{"season":"1960","round":"1","raceName":"GP","date":"1960-02-07","Circuit":{"circuitId":"x","circuitName":"Tor","Location":{"country":"AR","locality":"Buenos Aires"}}}"""

    @Test fun missingRequiredRoundAndNullCircuitFailDuringDecoding() {
        val missing = race.replace(""""round":"1",""", "")
        assertThrows(JsonParseException::class.java) { gson.fromJson(missing, Race::class.java) }
        assertThrows(JsonParseException::class.java) { gson.fromJson(race.replaceFirst(Regex(""""Circuit":.*"""), """"Circuit":null}"""), Race::class.java) }
        assertNull(gson.fromJson(race, Race::class.java).time)
    }

    @Test fun nullArrayRowsAreRejectedButNullQualifyingTimesAreValid() {
        val type = object : TypeToken<List<OpenF1SessionResult>>() {}.type
        assertThrows(JsonParseException::class.java) { gson.fromJson<List<OpenF1SessionResult>>("[null]", type) }
        val rows = gson.fromJson<List<OpenF1SessionResult>>("""[{"driver_number":44,"duration":[80.2,null,null]}]""", type)
        assertTrue(rows.single().duration!!.asJsonArray[1].isJsonNull)
    }

    @Test fun cacheUsesArchiveSeasonForBothServices() {
        fun ttl(url: String, hint: Int? = null) = cacheSeconds(url.toHttpUrl(), 2026, hint)
        assertEquals(2_592_000, ttl("https://api.jolpi.ca/ergast/f1/2008.json"))
        assertEquals(2_592_000, ttl("https://api.jolpi.ca/ergast/f1/2008/1/results.json"))
        assertEquals(300, ttl("https://api.jolpi.ca/ergast/f1/2027.json"))
        assertEquals(2_592_000, ttl("https://api.openf1.org/v1/sessions?year=2025"))
        assertEquals(2_592_000, ttl("https://api.openf1.org/v1/session_result?session_key=100", 2025))
        assertEquals(300, ttl("https://api.openf1.org/v1/session_result?session_key=100", 2026))
    }

    @Test fun numericPathWithoutF1DoesNotSelectAnArchiveSeason() {
        fun ttl(path: String, hint: Int? = null) = cacheSeconds("https://example.org/$path".toHttpUrl(), 2026, hint)
        assertEquals(300, ttl("2008/results.json"))
        assertEquals(300, ttl("2008.json"))
        assertEquals(300, ttl("f1"))
        assertEquals(300, ttl("f1/drivers/kubica.json"))
        assertEquals(2_592_000, ttl("sessions?year=2008"))
        assertEquals(300, ttl("f1/2008.json?year=2026"))
        assertEquals(2_592_000, ttl("f1/2026.json?year=2026", 2008))
    }

    @Test fun onlySuccessfulDataGetsASeasonTtl() {
        fun response(code: Int, control: String) = okhttp3.Response.Builder()
            .request(okhttp3.Request.Builder().url("https://api.jolpi.ca/ergast/f1/2008.json").build())
            .protocol(okhttp3.Protocol.HTTP_1_1).code(code).message("test")
            .header("Cache-Control", control).build()

        assertEquals(2_592_000, withCachePolicy(response(200, "public"), 2026).cacheControl.maxAgeSeconds)
        assertTrue(withCachePolicy(response(404, "public"), 2026).cacheControl.noStore)
        assertTrue(withCachePolicy(response(500, "public"), 2026).cacheControl.noStore)
        assertTrue(withCachePolicy(response(200, "no-store"), 2026).cacheControl.noStore)
        assertFalse(withCachePolicy(response(304, "max-age=0"), 2026).cacheControl.noStore)
    }
}
