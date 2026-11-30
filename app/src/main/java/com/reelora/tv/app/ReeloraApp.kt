package com.reelora.tv.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.reelora.tv.core.designsystem.ReeloraColors
import com.reelora.tv.core.navigation.ReeloraRoute
import com.reelora.tv.core.navigation.TopLevelDestination
import com.reelora.tv.core.navigation.TvNavigationRail
import com.reelora.tv.domain.model.MediaItem
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.domain.model.UserProfile
import com.reelora.tv.domain.repository.ProfileRepository
import com.reelora.tv.presentation.details.MovieDetailsRoute
import com.reelora.tv.presentation.details.TvDetailsRoute
import com.reelora.tv.presentation.discovery.DiscoveryRoute
import com.reelora.tv.presentation.home.HomeRoute
import com.reelora.tv.presentation.player.PlayerRoute
import com.reelora.tv.presentation.profile.ProfileSelectionRoute
import com.reelora.tv.presentation.search.SearchRoute
import com.reelora.tv.presentation.settings.SettingsRoute
import com.reelora.tv.presentation.splash.SplashScreen
import com.reelora.tv.presentation.watchlist.WatchlistRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppSessionViewModel @Inject constructor(
    profileRepository: ProfileRepository
) : ViewModel() {
    val activeProfile: StateFlow<UserProfile?> = profileRepository.activeProfile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )
}

@Composable
fun ReeloraApp(
    sessionViewModel: AppSessionViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val activeProfile by sessionViewModel.activeProfile.collectAsStateWithLifecycle()

    val topLevelRoutes = setOf(
        ReeloraRoute.Home.route,
        "movies?genreId={genreId}",
        ReeloraRoute.TvShows.route,
        ReeloraRoute.Search.route,
        ReeloraRoute.MyList.route,
        ReeloraRoute.Settings.route
    )

    val showNavigationRail = currentRoute in topLevelRoutes

    val normalizedTopRoute = when (currentRoute) {
        "movies?genreId={genreId}" -> ReeloraRoute.Movies.route
        else -> currentRoute
    }

    val navigateToDetails: (MediaItem) -> Unit = { item ->
        when (item.mediaType) {
            MediaType.MOVIE -> navController.navigate(ReeloraRoute.MovieDetails.createRoute(item.id))
            MediaType.TV -> navController.navigate(ReeloraRoute.TvShowDetails.createRoute(item.id))
        }
    }

    val navigateToTopLevel: (TopLevelDestination) -> Unit = { destination ->
        val targetRoute = when (destination) {
            TopLevelDestination.MOVIES -> "movies?genreId=-1"
            else -> destination.route
        }
        navController.navigate(targetRoute) {
            popUpTo(ReeloraRoute.Home.route) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val switchProfile: () -> Unit = {
        navController.navigate(ReeloraRoute.ProfileSelection.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(ReeloraColors.BackgroundDeep)
    ) {
        if (showNavigationRail) {
            TvNavigationRail(
                currentRoute = normalizedTopRoute,
                activeProfile = activeProfile,
                onNavigate = navigateToTopLevel,
                onSwitchProfile = switchProfile
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = ReeloraRoute.Splash.route
            ) {
                composable(ReeloraRoute.Splash.route) {
                    SplashScreen(
                        onFinished = {
                            navController.navigate(ReeloraRoute.ProfileSelection.route) {
                                popUpTo(ReeloraRoute.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(ReeloraRoute.ProfileSelection.route) {
                    ProfileSelectionRoute(
                        onProfileSelected = {
                            navController.navigate(ReeloraRoute.Home.route) {
                                popUpTo(ReeloraRoute.ProfileSelection.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(ReeloraRoute.Home.route) {
                    HomeRoute(
                        onOpenDetails = navigateToDetails,
                        onWatchNow = { item ->
                            navController.navigate(
                                ReeloraRoute.Player.createRoute(
                                    contentId = item.id,
                                    mediaType = item.mediaType,
                                    title = item.title,
                                    posterPath = item.posterPath,
                                    backdropPath = item.backdropPath
                                )
                            )
                        },
                        onResumeWatching = { progress ->
                            navController.navigate(
                                ReeloraRoute.Player.createRoute(
                                    contentId = progress.contentId,
                                    mediaType = progress.mediaType,
                                    title = progress.title,
                                    posterPath = progress.posterPath,
                                    backdropPath = progress.backdropPath,
                                    seasonNumber = progress.seasonNumber,
                                    episodeNumber = progress.episodeNumber,
                                    episodeTitle = progress.episodeTitle
                                )
                            )
                        },
                        onBrowseGenre = { genre ->
                            navController.navigate("movies?genreId=${genre.id}") {
                                popUpTo(ReeloraRoute.Home.route) { saveState = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(
                    route = "movies?genreId={genreId}",
                    arguments = listOf(
                        navArgument("genreId") {
                            type = NavType.IntType
                            defaultValue = -1
                        }
                    )
                ) { entry ->
                    val genreId = entry.arguments?.getInt("genreId")?.takeIf { it > 0 }
                    DiscoveryRoute(
                        mediaType = MediaType.MOVIE,
                        initialGenreId = genreId,
                        onOpenDetails = navigateToDetails
                    )
                }

                composable(ReeloraRoute.TvShows.route) {
                    DiscoveryRoute(
                        mediaType = MediaType.TV,
                        initialGenreId = null,
                        onOpenDetails = navigateToDetails
                    )
                }

                composable(ReeloraRoute.Search.route) {
                    SearchRoute(onOpenDetails = navigateToDetails)
                }

                composable(ReeloraRoute.MyList.route) {
                    WatchlistRoute(
                        onOpenDetails = navigateToDetails,
                        onExploreHome = { navigateToTopLevel(TopLevelDestination.HOME) }
                    )
                }

                composable(ReeloraRoute.Settings.route) {
                    SettingsRoute(onSwitchProfile = switchProfile)
                }

                composable(
                    route = ReeloraRoute.MovieDetails.route,
                    arguments = listOf(navArgument("movieId") { type = NavType.IntType })
                ) {
                    MovieDetailsRoute(
                        onPlayMovie = { movie ->
                            navController.navigate(
                                ReeloraRoute.Player.createRoute(
                                    contentId = movie.id,
                                    mediaType = MediaType.MOVIE,
                                    title = movie.title,
                                    posterPath = movie.posterPath,
                                    backdropPath = movie.backdropPath
                                )
                            )
                        },
                        onOpenRecommended = navigateToDetails,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = ReeloraRoute.TvShowDetails.route,
                    arguments = listOf(navArgument("tvId") { type = NavType.IntType })
                ) {
                    TvDetailsRoute(
                        onPlayEpisode = { show, episode ->
                            navController.navigate(
                                ReeloraRoute.Player.createRoute(
                                    contentId = show.id,
                                    mediaType = MediaType.TV,
                                    title = show.name,
                                    posterPath = show.posterPath,
                                    backdropPath = show.backdropPath,
                                    seasonNumber = episode?.seasonNumber,
                                    episodeNumber = episode?.episodeNumber,
                                    episodeTitle = episode?.name
                                )
                            )
                        },
                        onOpenRecommended = navigateToDetails,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = ReeloraRoute.Player.route,
                    arguments = listOf(
                        navArgument("contentId") { type = NavType.IntType },
                        navArgument("mediaType") { type = NavType.StringType },
                        navArgument("title") { type = NavType.StringType; defaultValue = "" },
                        navArgument("posterPath") { type = NavType.StringType; defaultValue = "" },
                        navArgument("backdropPath") { type = NavType.StringType; defaultValue = "" },
                        navArgument("season") { type = NavType.IntType; defaultValue = -1 },
                        navArgument("episode") { type = NavType.IntType; defaultValue = -1 },
                        navArgument("episodeTitle") { type = NavType.StringType; defaultValue = "" }
                    )
                ) {
                    PlayerRoute(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
