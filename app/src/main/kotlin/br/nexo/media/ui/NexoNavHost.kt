package br.nexo.media.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import br.nexo.media.di.AppContainer
import br.nexo.media.ui.common.containerViewModel
import br.nexo.media.ui.details.DetailsScreen
import br.nexo.media.ui.details.DetailsViewModel
import br.nexo.media.ui.home.HomeScreen
import br.nexo.media.ui.home.HomeViewModel
import br.nexo.media.ui.player.PlayerScreen
import br.nexo.media.ui.player.PlayerViewModel
import br.nexo.media.ui.search.SearchScreen
import br.nexo.media.ui.search.SearchViewModel
import br.nexo.media.ui.theme.NexoColors

sealed interface Route {
    data object Home : Route
    data object Search : Route
    data class Details(val catalogId: String) : Route
    data class Player(val providerId: String, val offerId: String) : Route
}

/** Pilha de navegação + estado para restaurar foco/rolagem da Home ao voltar (T08). Vive no ViewModel. */
class NavigationState : ViewModel() {
    val stack = mutableStateListOf<Route>(Route.Home)
    val current: Route get() = stack.last()

    val homeColumnState = LazyListState()
    val rowStates = mutableMapOf<String, LazyListState>()
    var lastFocusedKey: String? = null

    fun push(route: Route) { stack.add(route) }
    fun pop() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    fun rowState(title: String): LazyListState = rowStates.getOrPut(title) { LazyListState() }
}

@Composable
fun NexoNavHost(container: AppContainer) {
    val nav = containerViewModel<NavigationState> { NavigationState() }
    BackHandler(enabled = nav.stack.size > 1) { nav.pop() }

    Box(Modifier.fillMaxSize().background(NexoColors.Background)) {
        when (val route = nav.current) {
            Route.Home -> HomeScreen(
                viewModel = containerViewModel<HomeViewModel> { HomeViewModel(container.homeUseCase) },
                nav = nav,
                footer = listOfNotNull(container.catalogModeLabel, container.attribution).joinToString(" · "),
                onOpenDetails = { nav.push(Route.Details(it)) },
                onOpenSearch = { nav.push(Route.Search) },
            )
            Route.Search -> SearchScreen(
                viewModel = containerViewModel<SearchViewModel> { SearchViewModel(container.searchUseCase) },
                onOpenDetails = { nav.push(Route.Details(it)) },
            )
            is Route.Details -> DetailsScreen(
                viewModel = containerViewModel<DetailsViewModel>(key = "details-${route.catalogId}") {
                    DetailsViewModel(route.catalogId, container.detailsUseCase)
                },
                onPlay = { providerId, offerId -> nav.push(Route.Player(providerId, offerId)) },
                onBack = nav::pop,
            )
            is Route.Player -> PlayerScreen(
                viewModel = containerViewModel<PlayerViewModel>(key = "player-${route.providerId}-${route.offerId}") {
                    PlayerViewModel(route.providerId, route.offerId, container.playbackService)
                },
                httpClient = container.mediaHttpClient,
                onBack = nav::pop,
            )
        }
    }
}
