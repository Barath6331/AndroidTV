package com.reelora.tv.core.common

import com.reelora.tv.BuildConfig

object TmdbImageUrlBuilder {
    enum class PosterSize(val path: String) {
        W185("w185"),
        W342("w342"),
        W500("w500"),
        W780("w780"),
        ORIGINAL("original")
    }

    enum class BackdropSize(val path: String) {
        W300("w300"),
        W780("w780"),
        W1280("w1280"),
        ORIGINAL("original")
    }

    enum class ProfileSize(val path: String) {
        W185("w185"),
        H632("h632"),
        ORIGINAL("original")
    }

    enum class StillSize(val path: String) {
        W185("w185"),
        W300("w300"),
        ORIGINAL("original")
    }

    fun posterUrl(path: String?, size: PosterSize = PosterSize.W500): String? =
        buildUrl(size.path, path)

    fun backdropUrl(path: String?, size: BackdropSize = BackdropSize.W1280): String? =
        buildUrl(size.path, path)

    fun profileUrl(path: String?, size: ProfileSize = ProfileSize.W185): String? =
        buildUrl(size.path, path)

    fun stillUrl(path: String?, size: StillSize = StillSize.W300): String? =
        buildUrl(size.path, path)

    private fun buildUrl(sizeSegment: String, path: String?): String? {
        val cleaned = path?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        if (cleaned.startsWith("http://") || cleaned.startsWith("https://")) {
            return cleaned
        }
        val normalizedPath = if (cleaned.startsWith("/")) cleaned else "/$cleaned"
        val base = BuildConfig.TMDB_IMAGE_BASE_URL.trimEnd('/')
        return "$base/$sizeSegment$normalizedPath"
    }
}
