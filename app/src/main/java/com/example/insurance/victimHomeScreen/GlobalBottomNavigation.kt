package com.example.insurance.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.insurance.R
import com.example.insurance.navigation.*
import com.example.insurance.ui.theme.Pink80
import com.example.insurance.ui.theme.primaryLight
import com.example.insurance.ui.theme.thatBlue

data class BottomNavItem(
    val label: String,
    val icon: Int,
    val route: AppRoutes
)

val bottomNavItems = listOf(
    BottomNavItem("خانه", R.drawable.ic_home, Home),
    BottomNavItem("درخواست ها", R.drawable.ic_list, Requests),
    BottomNavItem("ثبت", R.drawable.ic_submit, SubmitRequest),
    BottomNavItem("اعلان ها", R.drawable.ic_bell, Notifications),
    BottomNavItem("حساب", R.drawable.ic_account, Account)
)

@Composable
fun FloatingToolbar(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRouteString = navBackStackEntry?.destination?.route

    val submitItem = bottomNavItems[2]
    val regularItems = bottomNavItems.filterIndexed { index, _ -> index != 2 }

    Surface(
        modifier = modifier
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp)
            .shadow(12.dp, RoundedCornerShape(32.dp), clip = true),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            regularItems.take(2).forEach { item ->
                ToolbarItem(
                    item = item,
                    isSelected = item.route::class.qualifiedName == currentRouteString,
                    navController = navController
                )
            }

            Spacer(Modifier.width(4.dp))

            FloatingActionButton(
                onClick = {
                    navController.navigate(SubmitRequest) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                containerColor = Pink80,
                contentColor = MaterialTheme.colorScheme.background,
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    painter = painterResource(submitItem.icon),
                    contentDescription = submitItem.label,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(4.dp))

            regularItems.takeLast(2).forEach { item ->
                ToolbarItem(
                    item = item,
                    isSelected = item.route::class.qualifiedName == currentRouteString,
                    navController = navController
                )
            }
        }
    }
}

@Composable
private fun ToolbarItem(
    item: BottomNavItem,
    isSelected: Boolean,
    navController: NavController
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (isSelected) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f)
                else Color.Transparent
            )
            .clickable {
                navController.navigate(item.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            .size(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(item.icon),
            contentDescription = item.label,
            tint = if (isSelected) Color.White
                   else Color.White.copy(alpha = 0.6f),
            modifier = Modifier.size(22.dp)
        )
    }
}
