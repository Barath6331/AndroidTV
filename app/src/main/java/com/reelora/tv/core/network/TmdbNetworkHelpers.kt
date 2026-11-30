package com.reelora.tv.core.network

import com.reelora.tv.core.common.AppError
import com.reelora.tv.core.common.UiResult
import kotlinx.serialization.SerializationException
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

fun interface TmdbApiKeyProvider {
    fun getApiKey(): String
}

/**
 * Supports both TMDB v3 API keys (?api_key=...) and v4 Read Access Tokens (Bearer JWT).
 */
class TmdbAuthInterceptor @Inject constructor(
    private val apiKeyProvider: TmdbApiKeyProvider
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val credential = apiKeyProvider.getApiKey().trim()
        if (credential.isEmpty()) {
            return chain.proceed(original)
        }

        val updatedRequest = if (credential.startsWith("eyJ")) {
            original.newBuilder()
                .header("Authorization", "Bearer $credential")
                .header("Accept", "application/json")
                .build()
        } else {
            val updatedUrl = original.url.newBuilder()
                .addQueryParameter("api_key", credential)
                .build()
            original.newBuilder()
                .url(updatedUrl)
                .header("Accept", "application/json")
                .build()
        }
        return chain.proceed(updatedRequest)
    }
}

fun Throwable.toAppError(): AppError = when (this) {
    is HttpException -> when (code()) {
        401 -> AppError.Unauthorized
        403 -> AppError.Forbidden
        404 -> AppError.NotFound
        429 -> AppError.RateLimited
        in 500..599 -> AppError.ServerError(code())
        else -> AppError.Unknown("HTTP ${code()}: ${message()}")
    }
    is SocketTimeoutException -> AppError.Timeout
    is UnknownHostException -> AppError.NetworkUnavailable
    is IOException -> AppError.NetworkUnavailable
    is SerializationException, is IllegalArgumentException -> AppError.InvalidResponse
    else -> AppError.Unknown(message)
}

suspend inline fun <T> safeTmdbCall(
    isConfigured: Boolean,
    crossinline block: suspend () -> T
): UiResult<T> {
    if (!isConfigured) {
        return UiResult.Error(AppError.MissingApiKey)
    }
    return try {
        UiResult.Success(block())
    } catch (t: Throwable) {
        UiResult.Error(t.toAppError())
    }
}
