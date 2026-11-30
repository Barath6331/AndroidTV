package com.reelora.tv.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TmdbPagedResponseDto<T>(
    val page: Int = 1,
    val results: List<T> = emptyList(),
    @SerialName("total_pages")
    val totalPages: Int = 1,
    @SerialName("total_results")
    val totalResults: Int = 0
)

@Serializable
data class TmdbMediaDto(
    val id: Int = 0,
    @SerialName("media_type")
    val mediaType: String? = null,
    val title: String? = null,
    val name: String? = null,
    @SerialName("original_title")
    val originalTitle: String? = null,
    @SerialName("original_name")
    val originalName: String? = null,
    val overview: String? = null,
    @SerialName("poster_path")
    val posterPath: String? = null,
    @SerialName("backdrop_path")
    val backdropPath: String? = null,
    @SerialName("vote_average")
    val voteAverage: Double? = null,
    @SerialName("release_date")
    val releaseDate: String? = null,
    @SerialName("first_air_date")
    val firstAirDate: String? = null,
    @SerialName("genre_ids")
    val genreIds: List<Int>? = null,
    @SerialName("original_language")
    val originalLanguage: String? = null
)

@Serializable
data class TmdbGenreDto(
    val id: Int = 0,
    val name: String = ""
)

@Serializable
data class TmdbGenreListResponseDto(
    val genres: List<TmdbGenreDto> = emptyList()
)

@Serializable
data class TmdbProductionCompanyDto(
    val id: Int = 0,
    val name: String = ""
)

@Serializable
data class TmdbMovieDetailsDto(
    val id: Int = 0,
    val title: String? = null,
    val tagline: String? = null,
    val overview: String? = null,
    @SerialName("poster_path")
    val posterPath: String? = null,
    @SerialName("backdrop_path")
    val backdropPath: String? = null,
    @SerialName("release_date")
    val releaseDate: String? = null,
    val runtime: Int? = null,
    @SerialName("vote_average")
    val voteAverage: Double? = null,
    @SerialName("vote_count")
    val voteCount: Int? = null,
    @SerialName("original_language")
    val originalLanguage: String? = null,
    val genres: List<TmdbGenreDto> = emptyList(),
    @SerialName("production_companies")
    val productionCompanies: List<TmdbProductionCompanyDto> = emptyList(),
    val status: String? = null
)

@Serializable
data class TmdbSeasonSummaryDto(
    val id: Int = 0,
    @SerialName("season_number")
    val seasonNumber: Int = 0,
    val name: String? = null,
    val overview: String? = null,
    @SerialName("poster_path")
    val posterPath: String? = null,
    @SerialName("episode_count")
    val episodeCount: Int? = null,
    @SerialName("air_date")
    val airDate: String? = null
)

@Serializable
data class TmdbTvDetailsDto(
    val id: Int = 0,
    val name: String? = null,
    val tagline: String? = null,
    val overview: String? = null,
    @SerialName("poster_path")
    val posterPath: String? = null,
    @SerialName("backdrop_path")
    val backdropPath: String? = null,
    @SerialName("first_air_date")
    val firstAirDate: String? = null,
    @SerialName("number_of_seasons")
    val numberOfSeasons: Int? = null,
    @SerialName("number_of_episodes")
    val numberOfEpisodes: Int? = null,
    @SerialName("vote_average")
    val voteAverage: Double? = null,
    @SerialName("vote_count")
    val voteCount: Int? = null,
    @SerialName("original_language")
    val originalLanguage: String? = null,
    val genres: List<TmdbGenreDto> = emptyList(),
    val status: String? = null,
    val seasons: List<TmdbSeasonSummaryDto> = emptyList()
)

@Serializable
data class TmdbEpisodeDto(
    val id: Int = 0,
    @SerialName("episode_number")
    val episodeNumber: Int = 0,
    @SerialName("season_number")
    val seasonNumber: Int = 0,
    val name: String? = null,
    val overview: String? = null,
    @SerialName("still_path")
    val stillPath: String? = null,
    @SerialName("air_date")
    val airDate: String? = null,
    val runtime: Int? = null,
    @SerialName("vote_average")
    val voteAverage: Double? = null
)

@Serializable
data class TmdbSeasonDetailsDto(
    val id: Int = 0,
    @SerialName("season_number")
    val seasonNumber: Int = 0,
    val name: String? = null,
    val episodes: List<TmdbEpisodeDto> = emptyList()
)

@Serializable
data class TmdbCastDto(
    val id: Int = 0,
    val name: String? = null,
    val character: String? = null,
    @SerialName("profile_path")
    val profilePath: String? = null
)

@Serializable
data class TmdbCrewDto(
    val id: Int = 0,
    val name: String? = null,
    val job: String? = null,
    val department: String? = null,
    @SerialName("profile_path")
    val profilePath: String? = null
)

@Serializable
data class TmdbCreditsDto(
    val id: Int = 0,
    val cast: List<TmdbCastDto> = emptyList(),
    val crew: List<TmdbCrewDto> = emptyList()
)
