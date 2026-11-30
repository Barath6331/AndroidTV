package com.reelora.tv.core.common

sealed interface AppError {
    val userMessage: String
    val isRetryable: Boolean

    data object MissingApiKey : AppError {
        override val userMessage: String =
            "TMDB API key is not configured. Add TMDB_API_KEY=your_key to local.properties and rebuild the app."
        override val isRetryable: Boolean = false
    }

    data object Unauthorized : AppError {
        override val userMessage: String =
            "TMDB API key was rejected (HTTP 401). Verify your TMDB_API_KEY in local.properties."
        override val isRetryable: Boolean = false
    }

    data object Forbidden : AppError {
        override val userMessage: String =
            "Access denied by TMDB service (HTTP 403). Check your API permissions."
        override val isRetryable: Boolean = false
    }

    data object NotFound : AppError {
        override val userMessage: String =
            "The requested movie or TV show could not be found."
        override val isRetryable: Boolean = false
    }

    data object RateLimited : AppError {
        override val userMessage: String =
            "Too many requests sent to TMDB (HTTP 429). Please wait a moment and retry."
        override val isRetryable: Boolean = true
    }

    data object NetworkUnavailable : AppError {
        override val userMessage: String =
            "No internet connection detected. Check your network and try again."
        override val isRetryable: Boolean = true
    }

    data object Timeout : AppError {
        override val userMessage: String =
            "Connection timed out while contacting TMDB. Please try again."
        override val isRetryable: Boolean = true
    }

    data class ServerError(val statusCode: Int) : AppError {
        override val userMessage: String =
            "TMDB service is temporarily unavailable (HTTP $statusCode). Please retry."
        override val isRetryable: Boolean = true
    }

    data object InvalidResponse : AppError {
        override val userMessage: String =
            "Received unexpected data from TMDB. Please try again."
        override val isRetryable: Boolean = true
    }

    data class Unknown(val details: String? = null) : AppError {
        override val userMessage: String =
            details?.takeIf { it.isNotBlank() } ?: "An unexpected error occurred."
        override val isRetryable: Boolean = true
    }
}

sealed interface UiResult<out T> {
    data object Loading : UiResult<Nothing>
    data class Success<T>(val data: T) : UiResult<T>
    data object Empty : UiResult<Nothing>
    data class Error(val error: AppError) : UiResult<Nothing>
}
