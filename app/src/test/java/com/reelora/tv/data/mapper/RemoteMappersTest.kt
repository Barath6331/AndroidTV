package com.reelora.tv.data.mapper

import com.reelora.tv.data.remote.dto.TmdbCastDto
import com.reelora.tv.data.remote.dto.TmdbCreditsDto
import com.reelora.tv.data.remote.dto.TmdbCrewDto
import com.reelora.tv.data.remote.dto.TmdbGenreDto
import com.reelora.tv.data.remote.dto.TmdbMediaDto
import com.reelora.tv.data.remote.dto.TmdbMovieDetailsDto
import com.reelora.tv.data.remote.dto.TmdbSeasonSummaryDto
import com.reelora.tv.data.remote.dto.TmdbTvDetailsDto
import com.reelora.tv.domain.model.MediaType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RemoteMappersTest {

    @Test
    fun `TmdbMediaDto maps movie and tv safely even with missing fields`() {
        val movieDto = TmdbMediaDto(
            id = 101,
            mediaType = "movie",
            title = "Inception",
            posterPath = "/poster.jpg",
            voteAverage = 8.8
        )
        val mappedMovie = movieDto.toDomain()!!
        assertEquals(MediaType.MOVIE, mappedMovie.mediaType)
        assertEquals("Inception", mappedMovie.title)
        assertEquals("", mappedMovie.overview)
        assertNull(mappedMovie.backdropPath)

        val tvDto = TmdbMediaDto(
            id = 202,
            name = "Dark",
            firstAirDate = "2017-12-01"
        )
        val mappedTv = tvDto.toDomain()!!
        assertEquals(MediaType.TV, mappedTv.mediaType)
        assertEquals("Dark", mappedTv.title)
        assertEquals("2017-12-01", mappedTv.releaseDate)
    }

    @Test
    fun `TmdbMediaDto returns null for person or zero id`() {
        val person = TmdbMediaDto(id = 10, mediaType = "person", name = "Actor")
        val invalid = TmdbMediaDto(id = 0, mediaType = "movie", title = "Invalid")
        assertNull(person.toDomain())
        assertNull(invalid.toDomain())
    }

    @Test
    fun `TmdbMovieDetailsDto maps cast, crew filter, and defaults`() {
        val dto = TmdbMovieDetailsDto(
            id = 550,
            title = "Fight Club",
            genres = listOf(TmdbGenreDto(18, "Drama")),
            runtime = 139
        )
        val credits = TmdbCreditsDto(
            cast = listOf(TmdbCastDto(1, "Brad Pitt", "Tyler Durden", null)),
            crew = listOf(
                TmdbCrewDto(2, "David Fincher", "Director", "Directing", null),
                TmdbCrewDto(3, "Someone", "Boom Operator", "Sound", null)
            )
        )
        val mapped = dto.toDomain(credits, emptyList())
        assertEquals("Fight Club", mapped.title)
        assertEquals(139, mapped.runtimeMinutes)
        assertEquals(1, mapped.cast.size)
        assertEquals(1, mapped.crew.size)
        assertEquals("David Fincher", mapped.crew.first().name)
    }

    @Test
    fun `TmdbTvDetailsDto sorts specials after regular seasons`() {
        val dto = TmdbTvDetailsDto(
            id = 1399,
            name = "Series",
            seasons = listOf(
                TmdbSeasonSummaryDto(id = 1, seasonNumber = 0, name = "Specials"),
                TmdbSeasonSummaryDto(id = 2, seasonNumber = 2, name = "Season 2"),
                TmdbSeasonSummaryDto(id = 3, seasonNumber = 1, name = "Season 1")
            )
        )
        val mapped = dto.toDomain(credits = null, recommendations = emptyList())
        assertEquals(listOf(1, 2, 0), mapped.seasons.map { it.seasonNumber })
    }
}
