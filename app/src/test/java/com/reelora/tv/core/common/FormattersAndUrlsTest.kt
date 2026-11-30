package com.reelora.tv.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormattersAndUrlsTest {

    @Test
    fun `formatYear extracts 4-digit year safely`() {
        assertEquals("2024", Formatters.formatYear("2024-03-15"))
        assertNull(Formatters.formatYear(null))
        assertNull(Formatters.formatYear(""))
        assertNull(Formatters.formatYear("TBD"))
    }

    @Test
    fun `formatRating formats non-zero rating and hides zero`() {
        assertEquals("8.4", Formatters.formatRating(8.43))
        assertNull(Formatters.formatRating(0.0))
        assertNull(Formatters.formatRating(null))
    }

    @Test
    fun `formatRuntimeMinutes formats hours and minutes`() {
        assertEquals("1h 48m", Formatters.formatRuntimeMinutes(108))
        assertEquals("2h", Formatters.formatRuntimeMinutes(120))
        assertEquals("45m", Formatters.formatRuntimeMinutes(45))
        assertNull(Formatters.formatRuntimeMinutes(0))
        assertNull(Formatters.formatRuntimeMinutes(null))
    }

    @Test
    fun `formatPlaybackTime formats mm_ss and hh_mm_ss`() {
        assertEquals("00:00", Formatters.formatPlaybackTime(0L))
        assertEquals("00:30", Formatters.formatPlaybackTime(30_000L))
        assertEquals("02:05", Formatters.formatPlaybackTime(125_000L))
        assertEquals("1:01:05", Formatters.formatPlaybackTime(3_665_000L))
    }

    @Test
    fun `formatRemainingDuration computes remaining time`() {
        assertEquals("15s left", Formatters.formatRemainingDuration(15_000L, 30_000L))
        assertEquals("5m left", Formatters.formatRemainingDuration(60_000L, 360_000L))
        assertNull(Formatters.formatRemainingDuration(10_000L, 0L))
    }

    @Test
    fun `TmdbImageUrlBuilder handles null and relative paths`() {
        assertNull(TmdbImageUrlBuilder.posterUrl(null))
        assertNull(TmdbImageUrlBuilder.posterUrl("  "))
        val url = TmdbImageUrlBuilder.posterUrl("/abc123.jpg")
        assertTrue(url!!.endsWith("/w500/abc123.jpg"))
        val backdrop = TmdbImageUrlBuilder.backdropUrl("bg.jpg")
        assertTrue(backdrop!!.endsWith("/w1280/bg.jpg"))
    }
}
