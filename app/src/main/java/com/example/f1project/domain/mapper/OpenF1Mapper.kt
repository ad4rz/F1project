package com.example.f1project.domain.mapper

import com.example.f1project.data.remote.OpenF1Driver
import com.example.f1project.data.remote.OpenF1SessionResult
import com.example.f1project.domain.model.DomainResult
import com.google.gson.JsonElement
import java.util.Locale
import kotlin.math.roundToLong

object OpenF1Mapper {
    fun mapResults(
        rows: List<OpenF1SessionResult>,
        drivers: List<OpenF1Driver>
    ): List<DomainResult> {
        val byNumber = drivers.associateBy { it.driverNumber }
        return rows.map { row ->
            val driver = byNumber[row.driverNumber]
            val times = parseDurations(row.duration)
            DomainResult(
                position = row.position?.takeIf { it > 0 && row.dsq != true },
                driverFullName = driver?.fullName ?: "#${row.driverNumber}",
                constructorName = driver?.teamName ?: "—",
                constructorId = teamId(driver?.teamName),
                nationality = driver?.countryCode.orEmpty(),
                points = null,
                timeOrStatus = when {
                    row.dsq == true -> "DSQ"
                    row.dns == true -> "DNS"
                    row.dnf == true -> "DNF"
                    else -> null
                },
                q1 = times[0]?.let(::formatLapTime),
                q2 = times[1]?.let(::formatLapTime),
                q3 = times[2]?.let(::formatLapTime)
            )
        }.sortedBy { it.position ?: Int.MAX_VALUE }
    }

    private fun parseDurations(element: JsonElement?): List<Double?> {
        val values = when {
            element == null || element.isJsonNull -> emptyList()
            element.isJsonArray -> element.asJsonArray.toList()
            else -> listOf(element)
        }
        return List(3) { index ->
            values.getOrNull(index)?.takeIf { it.isJsonPrimitive }
                ?.asString.toFiniteDoubleOrNull()?.takeIf { it > 0 }
        }
    }

    private fun formatLapTime(seconds: Double): String {
        val millis = (seconds * 1000).roundToLong()
        return String.format(Locale.ROOT, "%d:%02d.%03d",
            millis / 60_000, (millis / 1000) % 60, millis % 1000)
    }

    private fun teamId(name: String?): String = when (val team = name?.lowercase(Locale.ROOT)) {
        "red bull racing" -> "red_bull"
        "aston martin" -> "aston_martin"
        "rb", "racing bulls" -> "rb"
        "kick sauber", "sauber" -> "sauber"
        "haas f1 team", "haas" -> "haas"
        else -> team.orEmpty()
    }
}
