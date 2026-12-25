package com.example.insurance.navigation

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
import com.example.insurance.shopScreen.ShopDetailScreen
import com.example.insurance.ui.components.FloatingToolbar
import com.example.insurance.ui.components.UnderConstructionPage
import com.example.insurance.ui.components.isTopLevelDestination
import com.example.insurance.victimAccountScreen.AccountScreen
import com.example.insurance.victimAccountScreen.EditProfileScreen
import com.example.insurance.victimHomeScreen.VictimHomeScreen
import com.example.insurance.victimNotificationScreen.NotificationsScreen
import com.example.insurance.victimRequestScreen.VictimRequestScreen
import com.example.insurance.victimSubmitRequestScreen.VictimSubmitRequestScreen
import com.example.insurance.viewmodel.InsuranceViewModel

@Composable
fun AppNavHost(
    viewModel: InsuranceViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = currentDestination.isTopLevelDestination()

    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedTag by viewModel.selectedTag.collectAsState()
    val selectedSortOption by viewModel.selectedSortOption.collectAsState()
    val filteredShops by viewModel.filteredShops.collectAsState()
    val allRequests by viewModel.allRequests.collectAsState()
    val filteredRequests by viewModel.filteredRequests.collectAsState()
    val requestFilter by viewModel.requestFilter.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val unreadNotificationCount by viewModel.unreadNotificationCount.collectAsState()
    val account by viewModel.account.collectAsState()
    val draftShopName by viewModel.draftShopName.collectAsState()
    val draftLocation by viewModel.draftLocation.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    val highlightedRequestId by viewModel.highlightedRequestId.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val message = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(
            message = message,
            duration = SnackbarDuration.Short
        )
        viewModel.consumeSnackbarMessage()
    }

    fun navigateTopLevel(route: AppRoutes) {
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
            startDestination = Home,
            enterTransition = { fadeIn(animationSpec = tween(220)) },
            exitTransition = { fadeOut(animationSpec = tween(180)) }
        ) {
            composable<Home> {
                VictimHomeScreen(
                    shops = filteredShops,
                    searchQuery = searchQuery,
                    selectedTag = selectedTag,
                    selectedSortOption = selectedSortOption,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onTagSelected = viewModel::onTagSelected,
                    onSortOptionSelected = viewModel::onSortOptionSelected,
                    onShopClick = { shopId -> navController.navigate(ShopDetail(shopId = shopId)) },
                    onQuickSubmitClick = {
                        viewModel.clearRequestDraft()
                        navigateTopLevel(SubmitRequest)
                    }
                )
            }

            composable<Requests> {
                VictimRequestScreen(
                    filteredRequests = filteredRequests,
                    totalRequestCount = allRequests.size,
                    selectedFilter = requestFilter,
                    highlightedRequestId = highlightedRequestId,
                    onFilterSelected = viewModel::onRequestFilterSelected,
                    onHighlightConsumed = viewModel::clearHighlightedRequest
                )
            }

            composable<SubmitRequest> {
                VictimSubmitRequestScreen(
                    prefilledShopName = draftShopName,
                    prefilledLocation = draftLocation,
                    onClearShopDraft = viewModel::clearRequestDraft,
                    onRequestSubmitted = { info, carType, color, location, description, isEmergency, imageUris ->
                        viewModel.submitRequest(
                            info = info,
                            carType = carType,
                            color = color,
                            location = location,
                            description = description,
                            isEmergency = isEmergency,
                            imageUris = imageUris
                        )
                        navigateTopLevel(Requests)
                    },
                    onCancel = {
                        viewModel.clearRequestDraft()
                        if (!navController.popBackStack()) {
                            navigateTopLevel(Home)
                        }
                    }
                )
            }

            composable<Notifications> {
                NotificationsScreen(
                    notifications = notifications,
                    onNotificationClick = viewModel::markNotificationRead,
                    onMarkAllRead = viewModel::markAllNotificationsRead
                )
            }

            composable<Account> {
                AccountScreen(
                    account = account,
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = viewModel::toggleDarkMode,
                    onEditProfileClick = { navController.navigate(EditProfile) },
                    onNavigateUnderConstruction = { title ->
                        navController.navigate(UnderConstruction(title = title))
                    }
                )
            }

            composable<UnderConstruction> { backStackEntry ->
                val underConstruction = backStackEntry.toRoute<UnderConstruction>()
                UnderConstructionPage(
                    title = underConstruction.title,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<ShopDetail> { backStackEntry ->
                val shopDetail = backStackEntry.toRoute<ShopDetail>()
                val shop = viewModel.getShopById(shopDetail.shopId)
                ShopDetailScreen(
                    shop = shop,
                    onBackClick = { navController.popBackStack() },
                    onSubmitRequestClick = { selectedShop ->
                        viewModel.prefillRequestForShop(selectedShop)
                        navigateTopLevel(SubmitRequest)
                    }
                )
            }

            composable<EditProfile> {
                EditProfileScreen(
                    account = account,
                    onBackClick = { navController.popBackStack() },
                    onEditSubmit = { updatedAccount ->
                        viewModel.updateAccount(updatedAccount)
                        navController.popBackStack()
                    }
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
            FloatingToolbar(
                currentDestination = currentDestination,
                unreadNotificationCount = unreadNotificationCount,
                onNavigate = ::navigateTopLevel
            )
        }
    }
}
