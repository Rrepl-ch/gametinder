package com.gametinder.app.core.common

sealed interface AppError {
    val message: String

    data class MissingApiKey(override val message: String) : AppError
    data class InvalidApiKey(override val message: String) : AppError
    data class PrivateSteamProfile(override val message: String) : AppError
    data class InvalidSteamUrl(override val message: String) : AppError
    data class RateLimited(override val message: String) : AppError
    data class Network(override val message: String) : AppError
    data class Parsing(override val message: String) : AppError
    data class Unknown(override val message: String) : AppError
}

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Failure(val error: AppError) : ApiResult<Nothing>
}

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(data))
    is ApiResult.Failure -> this
}
