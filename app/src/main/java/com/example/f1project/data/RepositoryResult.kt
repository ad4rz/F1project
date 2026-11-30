package com.example.f1project.data

import java.io.IOException

sealed class RepositoryResult<out T> {
    data class Fresh<T>(val data: T) : RepositoryResult<T>()
    data class Cached<T>(val data: T) : RepositoryResult<T>()
    data class Error(val message: String, val httpCode: Int? = null) : RepositoryResult<Nothing>()
}

fun <T> RepositoryResult<T>.dataOrNull(): T? = when (this) {
    is RepositoryResult.Fresh -> data
    is RepositoryResult.Cached -> data
    is RepositoryResult.Error -> null
}

/** Wymagane żądanie profilu przerywa obliczenia po błędzie źródła. */
internal fun <T> RepositoryResult<T>.requireData(): T = when (this) {
    is RepositoryResult.Fresh -> data
    is RepositoryResult.Cached -> data
    is RepositoryResult.Error -> throw IOException(message)
}
