package com.reelora.tv.domain.model

data class CastMember(
    val id: Int,
    val name: String,
    val character: String,
    val profilePath: String?
)

data class CrewMember(
    val id: Int,
    val name: String,
    val job: String,
    val department: String,
    val profilePath: String?
)

data class MovieDetails(
    val id: Int,
    val title: String,
    val tagline: String?,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String?,
    val runtimeMinutes: Int?,
    val voteAverage: Double,
    val voteCount: Int,
    val originalLanguage: String?,
    val genres: List<Genre>,
    val productionCompanies: List<String>,
    val status: String?,
    val cast: List<CastMember>,
    val crew: List<CrewMember>,
    val recommendations: List<MediaItem>
) {
    fun toMediaItem(): MediaItem = MediaItem(
        id = id,
        mediaType = MediaType.MOVIE,
        title = title,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        voteAverage = voteAverage,
        releaseDate = releaseDate,
        genreIds = genres.map { it.id },
        genres = genres,
        originalLanguage = originalLanguage
    )
}

data class SeasonSummary(
    val id: Int,
    val seasonNumber: Int,
    val name: String,
    val overview: String,
    val posterPath: String?,
    val episodeCount: Int,
    val airDate: String?
)

data class Episode(
    val id: Int,
    val episodeNumber: Int,
    val seasonNumber: Int,
    val name: String,
    val overview: String,
    val stillPath: String?,
    val airDate: String?,
    val runtimeMinutes: Int?,
    val voteAverage: Double
)

data class TvShowDetails(
    val id: Int,
    val name: String,
    val tagline: String?,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val firstAirDate: String?,
    val numberOfSeasons: Int,
    val numberOfEpisodes: Int,
    val voteAverage: Double,
    val voteCount: Int,
    val originalLanguage: String?,
    val genres: List<Genre>,
    val status: String?,
    val seasons: List<SeasonSummary>,
    val cast: List<CastMember>,
    val recommendations: List<MediaItem>
) {
    fun toMediaItem(): MediaItem = MediaItem(
        id = id,
        mediaType = MediaType.TV,
        title = name,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        voteAverage = voteAverage,
        releaseDate = firstAirDate,
        genreIds = genres.map { it.id },
        genres = genres,
        originalLanguage = originalLanguage
    )
}
