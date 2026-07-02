package com.example.insurance.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.insurance.components.FloatingToolbar
import com.example.insurance.components.UnderConstructionPage
import com.example.insurance.shopScreen.ShopDetailScreen
import com.example.insurance.victimAccountScreen.AccountItem
import com.example.insurance.victimAccountScreen.AccountScreen
import com.example.insurance.victimAccountScreen.EditProfilescreen
import com.example.insurance.victimHomeScreen.VictimHomeScreen
import com.example.insurance.victimNotificationScreen.NotificationsScreen
import com.example.insurance.victimRequestScreen.VictimRequestScreen
import com.example.insurance.victimSubmitRequestScreen.VictimSubmitRequestScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    var requestsList by remember {
        mutableStateOf(com.example.insurance.victimRequestScreen.requests)
    }
    var account by remember { mutableStateOf(AccountItem) }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Home
        ) {
            composable<Home> {
                VictimHomeScreen(navController = navController)
            }

            composable<com.example.insurance.navigation.Requests> {
                VictimRequestScreen(
                    navController = navController,
                    requests = requestsList,
                )
            }

            composable<SubmitRequest> {
                VictimSubmitRequestScreen(
                    navController = navController,
                    onRequestSubmitted = { newRequest ->
                        requestsList = listOf(newRequest) + requestsList
                        navController.navigate(com.example.insurance.navigation.Requests) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable<Notifications> {
                NotificationsScreen(navController = navController)
            }

            composable<Account> {
                AccountScreen(navController = navController,account = account)
            }
            composable<UnderConstruction> { backStackEntry ->
                val underConstruction = backStackEntry.toRoute<UnderConstruction>()
                UnderConstructionPage(
                    navController = navController,
                    title = underConstruction.title,
                )

            }

            composable<ShopDetail> { backStackEntry ->
                val shopDetail = backStackEntry.toRoute<ShopDetail>()
                ShopDetailScreen(
                    navController = navController,
                    shopId = shopDetail.shopId
                )
            }

            composable<EditProfile> {
                EditProfilescreen(navController = navController, onEditsubmit = { updatedAccount ->
                    account = updatedAccount // This reactive state variable updates instantly!
                },account =account)
            }
        }



        FloatingToolbar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
