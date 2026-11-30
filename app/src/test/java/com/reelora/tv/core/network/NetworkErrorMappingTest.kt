package com.reelora.tv.core.network

import com.reelora.tv.core.common.AppError
import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class NetworkErrorMappingTest {

    private fun httpException(code: Int): HttpException =
        HttpException(
            Response.error<String>(code, "error".toResponseBody("application/json".toMediaType()))
        )

    @Test
    fun `maps HTTP status codes to specific AppErrors`() {
        assertEquals(AppError.Unauthorized, httpException(401).toAppError())
        assertEquals(AppError.Forbidden, httpException(403).toAppError())
        assertEquals(AppError.NotFound, httpException(404).toAppError())
        assertEquals(AppError.RateLimited, httpException(429).toAppError())
        assertEquals(AppError.ServerError(503), httpException(503).toAppError())
    }

    @Test
    fun `maps network timeout, IO, and serialization exceptions`() {
        assertEquals(AppError.Timeout, SocketTimeoutException("timed out").toAppError())
        assertEquals(AppError.NetworkUnavailable, IOException("offline").toAppError())
        assertTrue(SerializationException("bad json").toAppError() is AppError.InvalidResponse)
    }
}
