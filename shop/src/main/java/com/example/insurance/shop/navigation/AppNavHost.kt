package com.example.insurance.shop.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.insurance.shop.account.AccountScreen
import com.example.insurance.shop.account.EditShopProfileScreen
import com.example.insurance.shop.dashboard.DashboardScreen
import com.example.insurance.shop.data.model.IncomingRequestFilter
import com.example.insurance.shop.data.model.IncomingRequestStatus
import com.example.insurance.shop.notifications.NotificationsScreen
import com.example.insurance.shop.requests.RequestScreen
import com.example.insurance.shop.reserve.ReserveScreen
import com.example.insurance.shop.ui.components.ShopFloatingToolbar
import com.example.insurance.shop.ui.components.ShopUnderConstructionPage
import com.example.insurance.shop.ui.components.isTopLevelShopDestination
import com.example.insurance.shop.viewmodel.ShopViewModel

@Composable
fun ShopNavHost(
    viewModel: ShopViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = currentDestination.isTopLevelShopDestination()

    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val allRequests by viewModel.allRequests.collectAsState()
    val filteredRequests by viewModel.filteredRequests.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val requestFilter by viewModel.requestFilter.collectAsState()
    val allReserves by viewModel.allReserves.collectAsState()
    val filteredReserves by viewModel.filteredReserves.collectAsState()
    val reserveFilter by viewModel.reserveFilter.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val unreadNotificationCount by viewModel.unreadNotificationCount.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    val newRequestCount = remember(allRequests) {
        allRequests.count { it.status == IncomingRequestStatus.NEW }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val message = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(
            message = message,
            duration = SnackbarDuration.Short
        )
        viewModel.consumeSnackbarMessage()
    }

    fun navigateTopLevel(route: AppRoute) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Dashboard,
            enterTransition = { fadeIn(animationSpec = tween(220)) },
            exitTransition = { fadeOut(animationSpec = tween(180)) }
        ) {
            composable<Dashboard> {
                DashboardScreen(
                    profile = profile,
                    requests = allRequests,
                    reserves = allReserves,
                    onOpenRequests = { filter ->
                        viewModel.onRequestFilterSelected(filter)
                        navigateTopLevel(Requests)
                    },
                    onOpenReserves = { navigateTopLevel(Reserves) }
                )
            }

            composable<Requests> {
                RequestScreen(
                    requests = filteredRequests,
                    totalRequestCount = allRequests.count { it.status != IncomingRequestStatus.DECLINED },
                    searchQuery = searchQuery,
                    selectedFilter = requestFilter,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onFilterSelected = viewModel::onRequestFilterSelected,
                    onSendOffer = viewModel::sendOffer,
                    onDeclineRequest = viewModel::declineRequest
                )
            }

            composable<Reserves> {
                ReserveScreen(
                    reserves = filteredReserves,
                    allReserves = allReserves,
                    selectedFilter = reserveFilter,
                    onFilterSelected = viewModel::onReserveFilterSelected,
                    onMarkPaid = viewModel::markReservePaid,
                    onMarkCompleted = viewModel::markReserveCompleted
                )
            }

            composable<Notification> {
                NotificationsScreen(
                    notifications = notifications,
                    onNotificationClick = viewModel::markNotificationRead,
                    onMarkAllRead = viewModel::markAllNotificationsRead
                )
            }

            composable<Account> {
                AccountScreen(
                    profile = profile,
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = viewModel::toggleDarkMode,
                    onEditProfileClick = { navController.navigate(EditShopProfile) },
                    onNavigateRequests = {
                        viewModel.onRequestFilterSelected(IncomingRequestFilter.ALL)
                        navigateTopLevel(Requests)
                    },
                    onNavigateUnderConstruction = { title ->
                        navController.navigate(UnderConstruction(title = title))
                    }
                )
            }

            composable<EditShopProfile> {
                EditShopProfileScreen(
                    profile = profile,
                    onBackClick = { navController.popBackStack() },
                    onSaveProfile = { updated ->
                        viewModel.updateProfile(updated)
                        navController.popBackStack()
                    }
                )
            }

            composable<UnderConstruction> { backStackEntry ->
                val destination = backStackEntry.toRoute<UnderConstruction>()
                ShopUnderConstructionPage(
                    title = destination.title,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = if (showBottomBar) 88.dp else 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                shape = RoundedCornerShape(14.dp),
                containerColor = MaterialTheme.colorScheme.onBackground,
                contentColor = MaterialTheme.colorScheme.background
            )
        }

        AnimatedVisibility(
            visible = showBottomBar,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(tween(200)),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            ShopFloatingToolbar(
                currentDestination = currentDestination,
                unreadNotificationCount = unreadNotificationCount,
                newRequestCount = newRequestCount,
                onNavigate = ::navigateTopLevel
            )
        }
    }
}
