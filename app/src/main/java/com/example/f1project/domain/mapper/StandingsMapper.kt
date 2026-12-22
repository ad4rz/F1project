package com.example.f1project.domain.mapper

import com.example.f1project.data.remote.ConstructorStanding
import com.example.f1project.data.remote.DriverStanding
import com.example.f1project.domain.model.DomainConstructor
import com.example.f1project.domain.model.DomainConstructorStanding
import com.example.f1project.domain.model.DomainDriver
import com.example.f1project.domain.model.DomainDriverStanding

object StandingsMapper {

    fun mapDriver(dto: DriverStanding): DomainDriverStanding {
        return DomainDriverStanding(
            position = dto.position.toPositionOrNull(),
            points   = dto.points.toFiniteDoubleOrNull() ?: 0.0,
            driver = DomainDriver(
                driverId     = dto.driver.driverId ?: "",
                fullName     = "${dto.driver.givenName ?: ""} ${dto.driver.familyName ?: ""}".trim(),
                number       = "",
                nationality  = dto.driver.nationality ?: "",
                dateOfBirth  = ""
            ),
            constructor = dto.constructors.orEmpty().firstOrNull()?.let {
                DomainConstructor(
                    constructorId = it.constructorId ?: "",
                    name          = it.name ?: "",
                    nationality   = it.nationality ?: ""
                )
            }
        )
    }

    fun mapDriverList(dtos: List<DriverStanding>): List<DomainDriverStanding> =
        dtos.map { mapDriver(it) }.sortedBy { it.position ?: Int.MAX_VALUE }

    fun mapConstructor(dto: ConstructorStanding): DomainConstructorStanding {
        return DomainConstructorStanding(
            position = dto.position.toPositionOrNull(),
            points   = dto.points.toFiniteDoubleOrNull() ?: 0.0,
            constructor = DomainConstructor(
                constructorId = dto.constructor.constructorId ?: "",
                name          = dto.constructor.name ?: "",
                nationality   = dto.constructor.nationality ?: ""
            )
        )
    }

    fun mapConstructorList(dtos: List<ConstructorStanding>): List<DomainConstructorStanding> =
        dtos.map { mapConstructor(it) }.sortedBy { it.position ?: Int.MAX_VALUE }
}
