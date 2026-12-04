package org.example.mro.sharedLogic.core.model

sealed class DomainError(override val message: String, override val cause: Throwable? = null) : Throwable(message, cause) {
    data class NetworkError(override val message: String, val code: Int? = null) : DomainError(message)
    data class UnauthorizedError(override val message: String = "Session expired. Please log in again.") : DomainError(message)
    data class ValidationError(override val message: String) : DomainError(message)
    data class ServerError(override val message: String, val code: Int? = null) : DomainError(message)
    data class UnknownError(override val message: String = "An unexpected error occurred", override val cause: Throwable? = null) : DomainError(message, cause)
}
