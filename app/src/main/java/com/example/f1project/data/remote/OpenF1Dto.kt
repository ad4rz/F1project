package com.example.f1project.data.remote

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class OpenF1Session(
    @SerializedName("session_key")
    @RequiredField val sessionKey: Int,
    @SerializedName("session_name")
    @RequiredField val sessionName: String,
    @SerializedName("year")
    @RequiredField val year: Int,
    @SerializedName("location")
    val location: String?,
    @SerializedName("country_name")
    val countryName: String?,
    @SerializedName("circuit_short_name")
    val circuitShortName: String?,

    @SerializedName("date_start")
    val dateStart: String? = null
) : ApiDto

data class OpenF1Driver(
    @SerializedName("driver_number")
    @RequiredField val driverNumber: Int,
    @SerializedName("full_name")
    @RequiredField val fullName: String,
    @SerializedName("name_acronym")
    val nameAcronym: String?,
    @SerializedName("team_name")
    val teamName: String?,
    @SerializedName("team_colour")
    val teamColour: String?,
    @SerializedName("country_code")
    val countryCode: String?,
    @SerializedName("session_key")
    @RequiredField val sessionKey: Int
) : ApiDto

// Oficjalna klasyfikacja sesji (endpoint session_result).
// Dla kwalifikacji "duration" jest tablicą [Q1, Q2, Q3] (elementy mogą być null),
// dla innych sesji liczbą lub null — dlatego JsonElement.
data class OpenF1SessionResult(
    @SerializedName("driver_number")
    @RequiredField val driverNumber: Int,
    @SerializedName("position")
    val position: Int?,
    @SerializedName("duration")
    val duration: JsonElement?,
    @SerializedName("dnf")
    val dnf: Boolean? = null,
    @SerializedName("dns")
    val dns: Boolean? = null,
    @SerializedName("dsq")
    val dsq: Boolean? = null
) : ApiDto
