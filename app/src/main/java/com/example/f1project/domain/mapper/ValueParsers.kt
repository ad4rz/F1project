package com.example.f1project.domain.mapper

/** Brak klasyfikacji, zero i błędna wartość nie są pozycją w tabeli. */
internal fun String?.toPositionOrNull(): Int? =
    this?.trim()?.toIntOrNull()?.takeIf { it > 0 }

internal fun String?.toFiniteDoubleOrNull(): Double? =
    this?.trim()?.toDoubleOrNull()?.takeIf { it.isFinite() }
