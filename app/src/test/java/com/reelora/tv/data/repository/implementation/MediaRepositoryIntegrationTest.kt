package com.reelora.tv.data.repository.implementation

import com.reelora.tv.core.common.AppError
import com.reelora.tv.core.common.UiResult
import com.reelora.tv.core.network.TmdbApiKeyProvider
import com.reelora.tv.core.network.TmdbAuthInterceptor
import com.reelora.tv.data.remote.api.TmdbApiService
import com.reelora.tv.domain.model.MediaType
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class MediaRepositoryIntegrationTest {

    private lateinit var server: MockWebServer
    private lateinit var api: TmdbApiService
    private val testDispatcher = StandardTestDispatcher()

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
        explicitNulls = false
    }

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun createApi(key: String): TmdbApiService {
        val client = OkHttpClient.Builder()
            .addInterceptor(TmdbAuthInterceptor(TmdbApiKeyProvider { key }))
            .build()
        return Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(TmdbApiService::class.java)
    }

    @Test
    fun `v3 api_key is appended as query parameter and trending parses correctly`() = runTest(testDispatcher) {
        api = createApi("test_v3_key")
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "page": 1,
                      "total_pages": 3,
                      "total_results": 2,
                      "results": [
                        {
                          "id": 27205,
                          "media_type": "movie",
                          "title": "Inception",
                          "overview": "Dream heist",
                          "poster_path": "/inception.jpg",
                          "vote_average": 8.4,
                          "release_date": "2010-07-16"
                        }
                      ]
                    }
                    """.trimIndent()
                )
        )

        val repo = MediaRepositoryImpl(api, testDispatcher, TmdbApiKeyProvider { "test_v3_key" })
        val result = repo.getTrendingDay(1)
        val recorded = server.takeRequest()

        assertTrue(recorded.path!!.contains("api_key=test_v3_key"))
        assertTrue(result is UiResult.Success)
        val paged = (result as UiResult.Success).data
        assertEquals(1, paged.items.size)
        assertEquals("Inception", paged.items.first().title)
        assertEquals(MediaType.MOVIE, paged.items.first().mediaType)
    }

    @Test
    fun `v4 JWT token is sent as Bearer Authorization header`() = runTest(testDispatcher) {
        val token = "eyJhbGciOiJIUzI1NiJ9.payload.sig"
        api = createApi(token)
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"id":1399,"season_number":1,"episodes":[{"id":1,"episode_number":1,"season_number":1,"name":"Pilot"}]}""")
        )

        val repo = MediaRepositoryImpl(api, testDispatcher, TmdbApiKeyProvider { token })
        val result = repo.getTvSeasonEpisodes(1399, 1)
        val recorded = server.takeRequest()

        assertEquals("Bearer $token", recorded.getHeader("Authorization"))
        assertTrue(result is UiResult.Success)
        assertEquals("Pilot", (result as UiResult.Success).data.first().name)
    }

    @Test
    fun `HTTP 401 and 429 map to Unauthorized and RateLimited`() = runTest(testDispatcher) {
        api = createApi("bad_key")
        val repo = MediaRepositoryImpl(api, testDispatcher, TmdbApiKeyProvider { "bad_key" })

        server.enqueue(MockResponse().setResponseCode(401))
        val unauth = repo.getPopularMovies()
        assertEquals(UiResult.Error(AppError.Unauthorized), unauth)

        server.enqueue(MockResponse().setResponseCode(429))
        val rateLimited = repo.getPopularMovies()
        assertEquals(UiResult.Error(AppError.RateLimited), rateLimited)
    }

    @Test
    fun `missing API key short-circuits with MissingApiKey without network request`() = runTest(testDispatcher) {
        api = createApi("")
        val repo = MediaRepositoryImpl(api, testDispatcher, TmdbApiKeyProvider { "" })

        val res = repo.searchMulti("Dune")
        assertEquals(UiResult.Error(AppError.MissingApiKey), res)
        assertEquals(0, server.requestCount)
    }
}
