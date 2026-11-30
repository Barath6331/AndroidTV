package com.reelora.tv.di.modules

import com.reelora.tv.BuildConfig
import com.reelora.tv.core.network.TmdbApiKeyProvider
import com.reelora.tv.core.network.TmdbAuthInterceptor
import com.reelora.tv.data.remote.api.TmdbApiService
import com.reelora.tv.data.repository.implementation.MediaRepositoryImpl
import com.reelora.tv.domain.repository.MediaRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TmdbOkHttpClient

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideTmdbApiKeyProvider(): TmdbApiKeyProvider =
        TmdbApiKeyProvider { BuildConfig.TMDB_API_KEY }

    @Provides
    @Singleton
    fun provideTmdbAuthInterceptor(
        apiKeyProvider: TmdbApiKeyProvider
    ): TmdbAuthInterceptor = TmdbAuthInterceptor(apiKeyProvider)

    @Provides
    @Singleton
    @TmdbOkHttpClient
    fun provideTmdbOkHttpClient(
        baseClient: OkHttpClient,
        authInterceptor: TmdbAuthInterceptor
    ): OkHttpClient {
        val builder = baseClient.newBuilder()
            .addInterceptor(authInterceptor)
        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            builder.addInterceptor(logging)
        }
        return builder.build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        @TmdbOkHttpClient okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.TMDB_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideTmdbApiService(retrofit: Retrofit): TmdbApiService =
        retrofit.create(TmdbApiService::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class MediaRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMediaRepository(impl: MediaRepositoryImpl): MediaRepository
}
