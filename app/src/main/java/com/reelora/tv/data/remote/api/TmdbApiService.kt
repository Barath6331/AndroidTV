package com.reelora.tv.data.remote.api

import com.reelora.tv.data.remote.dto.TmdbCreditsDto
import com.reelora.tv.data.remote.dto.TmdbGenreListResponseDto
import com.reelora.tv.data.remote.dto.TmdbMediaDto
import com.reelora.tv.data.remote.dto.TmdbMovieDetailsDto
import com.reelora.tv.data.remote.dto.TmdbPagedResponseDto
import com.reelora.tv.data.remote.dto.TmdbSeasonDetailsDto
import com.reelora.tv.data.remote.dto.TmdbTvDetailsDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApiService {

    // Trending
    @GET("trending/all/day")
    suspend fun getTrendingAllDay(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("trending/all/week")
    suspend fun getTrendingAllWeek(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("trending/movie/week")
    suspend fun getTrendingMoviesWeek(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("trending/tv/week")
    suspend fun getTrendingTvWeek(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    // Movies
    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("movie/now_playing")
    suspend fun getNowPlayingMovies(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "en-US"
    ): TmdbMovieDetailsDto

    @GET("movie/{movie_id}/credits")
    suspend fun getMovieCredits(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "en-US"
    ): TmdbCreditsDto

    @GET("movie/{movie_id}/recommendations")
    suspend fun getMovieRecommendations(
        @Path("movie_id") movieId: Int,
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    // TV Shows
    @GET("tv/popular")
    suspend fun getPopularTvShows(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("tv/airing_today")
    suspend fun getAiringTodayTvShows(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("tv/on_the_air")
    suspend fun getOnTheAirTvShows(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("tv/top_rated")
    suspend fun getTopRatedTvShows(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("tv/{tv_id}")
    suspend fun getTvDetails(
        @Path("tv_id") tvId: Int,
        @Query("language") language: String = "en-US"
    ): TmdbTvDetailsDto

    @GET("tv/{tv_id}/season/{season_number}")
    suspend fun getTvSeasonDetails(
        @Path("tv_id") tvId: Int,
        @Path("season_number") seasonNumber: Int,
        @Query("language") language: String = "en-US"
    ): TmdbSeasonDetailsDto

    @GET("tv/{tv_id}/credits")
    suspend fun getTvCredits(
        @Path("tv_id") tvId: Int,
        @Query("language") language: String = "en-US"
    ): TmdbCreditsDto

    @GET("tv/{tv_id}/recommendations")
    suspend fun getTvRecommendations(
        @Path("tv_id") tvId: Int,
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    // Search & Discover
    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("search/tv")
    suspend fun searchTvShows(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("page") page: Int = 1,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("with_genres") withGenres: String? = null,
        @Query("vote_count.gte") minVoteCount: Int? = null,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    @GET("discover/tv")
    suspend fun discoverTvShows(
        @Query("page") page: Int = 1,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("with_genres") withGenres: String? = null,
        @Query("vote_count.gte") minVoteCount: Int? = null,
        @Query("language") language: String = "en-US"
    ): TmdbPagedResponseDto<TmdbMediaDto>

    // Genres
    @GET("genre/movie/list")
    suspend fun getMovieGenres(
        @Query("language") language: String = "en-US"
    ): TmdbGenreListResponseDto

    @GET("genre/tv/list")
    suspend fun getTvGenres(
        @Query("language") language: String = "en-US"
    ): TmdbGenreListResponseDto
}
