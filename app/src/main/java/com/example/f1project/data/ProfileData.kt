package com.example.f1project.data

import com.example.f1project.data.remote.ConstructorDetail
import com.example.f1project.data.remote.DriverDetail
import com.example.f1project.data.remote.ProfileDetail
import com.example.f1project.data.remote.SeasonQualifyingRace
import com.example.f1project.data.remote.SeasonResult
import com.example.f1project.data.remote.SeasonSprintRace
import com.example.f1project.domain.mapper.ProfileMapper
import com.example.f1project.domain.model.DomainProfile
import com.example.f1project.domain.model.DomainResult

internal enum class ProfileType(val path: String) {
    DRIVER("drivers"), CONSTRUCTOR("constructors")
}

// null oznacza nieudane pobranie. Pusta lista oznacza sezon bez danej sesji.
internal data class ProfileData(
    val detail: ProfileDetail,
    val team: String,
    val standingPoints: Double?,
    val races: List<SeasonResult>,
    val qualifying: List<SeasonQualifyingRace>?,
    val sprints: List<SeasonSprintRace>?
) {
    val partialData get() = qualifying == null || sprints == null

    fun toProfile(sprintQualifying: Map<Int, List<DomainResult>> = emptyMap()): DomainProfile =
        when (detail) {
            is DriverDetail -> ProfileMapper.mapDriverProfile(
                detail, team, races, qualifying.orEmpty(), sprints.orEmpty(), sprintQualifying, standingPoints
            )
            is ConstructorDetail -> ProfileMapper.mapConstructorProfile(
                detail, races, qualifying.orEmpty(), sprints.orEmpty(), sprintQualifying, standingPoints
            )
        }
}
