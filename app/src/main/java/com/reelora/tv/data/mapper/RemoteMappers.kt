package com.reelora.tv.data.mapper

import com.reelora.tv.data.remote.dto.TmdbCastDto
import com.reelora.tv.data.remote.dto.TmdbCreditsDto
import com.reelora.tv.data.remote.dto.TmdbCrewDto
import com.reelora.tv.data.remote.dto.TmdbEpisodeDto
import com.reelora.tv.data.remote.dto.TmdbGenreDto
import com.reelora.tv.data.remote.dto.TmdbMediaDto
import com.reelora.tv.data.remote.dto.TmdbMovieDetailsDto
import com.reelora.tv.data.remote.dto.TmdbPagedResponseDto
import com.reelora.tv.data.remote.dto.TmdbSeasonSummaryDto
import com.reelora.tv.data.remote.dto.TmdbTvDetailsDto
import com.reelora.tv.domain.model.CastMember
import com.reelora.tv.domain.model.CrewMember
import com.reelora.tv.domain.model.Episode
import com.reelora.tv.domain.model.Genre
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.MovieDetails
import com.reelora.tv.domain.model.PagedResult
import com.reelora.tv.domain.model.SeasonSummary
import com.reelora.tv.domain.model.TvShowDetails

fun TmdbGenreDto.toDomain(): Genre? {
    val cleanName = name.trim()
    if (id <= 0 || cleanName.isEmpty()) return null
    return Genre(id = id, name = cleanName)
}

fun TmdbMediaDto.toDomain(forcedType: MediaType? = null): MediaItem? {
    val resolvedType = forcedType ?: if (!mediaType.isNullOrBlank()) {
        MediaType.fromApiValue(mediaType) ?: return null
    } else {
        when {
            !title.isNullOrBlank() || !originalTitle.isNullOrBlank() -> MediaType.MOVIE
            !name.isNullOrBlank() || !originalName.isNullOrBlank() -> MediaType.TV
            else -> null
        }
    } ?: return null

    if (id <= 0) return null

    val resolvedTitle = when (resolvedType) {
        MediaType.MOVIE -> title ?: originalTitle ?: name ?: originalName
        MediaType.TV -> name ?: originalName ?: title ?: originalTitle
    }?.trim()?.takeIf { it.isNotEmpty() } ?: "Untitled"

    val resolvedDate = when (resolvedType) {
        MediaType.MOVIE -> releaseDate ?: firstAirDate
        MediaType.TV -> firstAirDate ?: releaseDate
    }

    return MediaItem(
        id = id,
        mediaType = resolvedType,
        title = resolvedTitle,
        overview = overview?.trim().orEmpty(),
        posterPath = posterPath?.takeIf { it.isNotBlank() },
        backdropPath = backdropPath?.takeIf { it.isNotBlank() },
        voteAverage = (voteAverage ?: 0.0).coerceIn(0.0, 10.0),
        releaseDate = resolvedDate?.takeIf { it.isNotBlank() },
        genreIds = genreIds.orEmpty(),
        originalLanguage = originalLanguage?.takeIf { it.isNotBlank() }
    )
}

fun TmdbPagedResponseDto<TmdbMediaDto>.toDomainPaged(
    forcedType: MediaType? = null
): PagedResult<MediaItem> = PagedResult(
    page = page.coerceAtLeast(1),
    totalPages = totalPages.coerceAtLeast(1),
    items = results.mapNotNull { it.toDomain(forcedType = forcedType) }
)

fun TmdbCastDto.toDomain(): CastMember? {
    val cleanName = name?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return CastMember(
        id = id,
        name = cleanName,
        character = character?.trim().orEmpty().ifEmpty { "Cast" },
        profilePath = profilePath?.takeIf { it.isNotBlank() }
    )
}

fun TmdbCrewDto.toDomain(): CrewMember? {
    val cleanName = name?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return CrewMember(
        id = id,
        name = cleanName,
        job = job?.trim().orEmpty(),
        department = department?.trim().orEmpty(),
        profilePath = profilePath?.takeIf { it.isNotBlank() }
    )
}

fun TmdbMovieDetailsDto.toDomain(
    credits: TmdbCreditsDto?,
    recommendations: List<MediaItem>
): MovieDetails = MovieDetails(
    id = id,
    title = title?.trim()?.takeIf { it.isNotEmpty() } ?: "Untitled Movie",
    tagline = tagline?.trim()?.takeIf { it.isNotEmpty() },
    overview = overview?.trim().orEmpty().ifEmpty { "No synopsis available." },
    posterPath = posterPath?.takeIf { it.isNotBlank() },
    backdropPath = backdropPath?.takeIf { it.isNotBlank() },
    releaseDate = releaseDate?.takeIf { it.isNotBlank() },
    runtimeMinutes = runtime?.takeIf { it > 0 },
    voteAverage = (voteAverage ?: 0.0).coerceIn(0.0, 10.0),
    voteCount = voteCount ?: 0,
    originalLanguage = originalLanguage?.takeIf { it.isNotBlank() },
    genres = genres.mapNotNull { it.toDomain() },
    productionCompanies = productionCompanies.mapNotNull { it.name.trim().takeIf(String::isNotEmpty) },
    status = status?.takeIf { it.isNotBlank() },
    cast = credits?.cast?.mapNotNull { it.toDomain() }?.take(20).orEmpty(),
    crew = credits?.crew?.mapNotNull { it.toDomain() }
        ?.filter { it.job in setOf("Director", "Writer", "Screenplay", "Producer") }
        ?.take(10)
        .orEmpty(),
    recommendations = recommendations
)

fun TmdbSeasonSummaryDto.toDomain(): SeasonSummary = SeasonSummary(
    id = id,
    seasonNumber = seasonNumber,
    name = name?.trim()?.takeIf { it.isNotEmpty() } ?: "Season $seasonNumber",
    overview = overview?.trim().orEmpty(),
    posterPath = posterPath?.takeIf { it.isNotBlank() },
    episodeCount = episodeCount ?: 0,
    airDate = airDate?.takeIf { it.isNotBlank() }
)

fun TmdbEpisodeDto.toDomain(): Episode = Episode(
    id = id,
    episodeNumber = episodeNumber,
    seasonNumber = seasonNumber,
    name = name?.trim()?.takeIf { it.isNotEmpty() } ?: "Episode $episodeNumber",
    overview = overview?.trim().orEmpty().ifEmpty { "No episode description available." },
    stillPath = stillPath?.takeIf { it.isNotBlank() },
    airDate = airDate?.takeIf { it.isNotBlank() },
    runtimeMinutes = runtime?.takeIf { it > 0 },
    voteAverage = (voteAverage ?: 0.0).coerceIn(0.0, 10.0)
)

fun TmdbTvDetailsDto.toDomain(
    credits: TmdbCreditsDto?,
    recommendations: List<MediaItem>
): TvShowDetails = TvShowDetails(
    id = id,
    name = name?.trim()?.takeIf { it.isNotEmpty() } ?: "Untitled Series",
    tagline = tagline?.trim()?.takeIf { it.isNotEmpty() },
    overview = overview?.trim().orEmpty().ifEmpty { "No synopsis available." },
    posterPath = posterPath?.takeIf { it.isNotBlank() },
    backdropPath = backdropPath?.takeIf { it.isNotBlank() },
    firstAirDate = firstAirDate?.takeIf { it.isNotBlank() },
    numberOfSeasons = numberOfSeasons ?: seasons.count { it.seasonNumber > 0 },
    numberOfEpisodes = numberOfEpisodes ?: 0,
    voteAverage = (voteAverage ?: 0.0).coerceIn(0.0, 10.0),
    voteCount = voteCount ?: 0,
    originalLanguage = originalLanguage?.takeIf { it.isNotBlank() },
    genres = genres.mapNotNull { it.toDomain() },
    status = status?.takeIf { it.isNotBlank() },
    seasons = seasons
        .sortedBy { if (it.seasonNumber == 0) Int.MAX_VALUE else it.seasonNumber }
        .map { it.toDomain() },
    cast = credits?.cast?.mapNotNull { it.toDomain() }?.take(20).orEmpty(),
    recommendations = recommendations
)
