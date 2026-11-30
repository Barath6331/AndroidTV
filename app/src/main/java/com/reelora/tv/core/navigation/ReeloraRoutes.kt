package com.reelora.tv.core.navigation

import com.reelora.tv.domain.model.MediaType

sealed class ReeloraRoute(val route: String) {
    data object Splash : ReeloraRoute("splash")
    data object ProfileSelection : ReeloraRoute("profile_selection")
    data object Home : ReeloraRoute("home")
    data object Movies : ReeloraRoute("movies")
    data object TvShows : ReeloraRoute("tv_shows")
    data object Search : ReeloraRoute("search")
    data object MyList : ReeloraRoute("my_list")
    data object Settings : ReeloraRoute("settings")

    data object MovieDetails : ReeloraRoute("movie_details/{movieId}") {
        fun createRoute(movieId: Int): String = "movie_details/$movieId"
    }

    data object TvShowDetails : ReeloraRoute("tv_details/{tvId}") {
        fun createRoute(tvId: Int): String = "tv_details/$tvId"
    }

    data object Player : ReeloraRoute(
        "player/{contentId}/{mediaType}?title={title}&posterPath={posterPath}&backdropPath={backdropPath}&season={season}&episode={episode}&episodeTitle={episodeTitle}"
    ) {
        fun createRoute(
            contentId: Int,
            mediaType: MediaType,
            title: String,
            posterPath: String? = null,
            backdropPath: String? = null,
            seasonNumber: Int? = null,
            episodeNumber: Int? = null,
            episodeTitle: String? = null
        ): String {
            val encTitle = android.net.Uri.encode(title)
            val encPoster = android.net.Uri.encode(posterPath.orEmpty())
            val encBackdrop = android.net.Uri.encode(backdropPath.orEmpty())
            val encEpTitle = android.net.Uri.encode(episodeTitle.orEmpty())
            val season = seasonNumber ?: -1
            val episode = episodeNumber ?: -1
            return "player/$contentId/${mediaType.apiValue}" +
                "?title=$encTitle&posterPath=$encPoster&backdropPath=$encBackdrop" +
                "&season=$season&episode=$episode&episodeTitle=$encEpTitle"
        }
    }
}

enum class TopLevelDestination(
    val route: String,
    val label: String
) {
    HOME(ReeloraRoute.Home.route, "Home"),
    MOVIES(ReeloraRoute.Movies.route, "Movies"),
    TV_SHOWS(ReeloraRoute.TvShows.route, "TV Shows"),
    SEARCH(ReeloraRoute.Search.route, "Search"),
    MY_LIST(ReeloraRoute.MyList.route, "My List"),
    SETTINGS(ReeloraRoute.Settings.route, "Settings")
}
