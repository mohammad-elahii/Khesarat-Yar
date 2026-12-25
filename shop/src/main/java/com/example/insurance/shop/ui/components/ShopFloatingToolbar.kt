package com.example.insurance.shop.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.example.insurance.core.ui.R as CoreUiR
import com.example.insurance.shop.R
import com.example.insurance.shop.navigation.Account
import com.example.insurance.shop.navigation.AppRoute
import com.example.insurance.shop.navigation.Dashboard
import com.example.insurance.shop.navigation.Notification
import com.example.insurance.shop.navigation.Requests
import com.example.insurance.shop.navigation.Reserves
import com.example.insurance.ui.theme.errorLight

@Immutable
data class ShopNavItem(
    val label: String,
    @param:DrawableRes val icon: Int,
    val route: AppRoute
)

val shopBottomNavItems: List<ShopNavItem> = listOf(
    ShopNavItem("داشبورد", CoreUiR.drawable.ic_home, Dashboard),
    ShopNavItem("درخواست‌ها", CoreUiR.drawable.ic_list, Requests),
    ShopNavItem("رزروها", R.drawable.ic_calendar, Reserves),
    ShopNavItem("اعلان‌ها", CoreUiR.drawable.ic_bell, Notification),
    ShopNavItem("حساب", CoreUiR.drawable.ic_account, Account)
)

fun NavDestination?.isTopLevelShopDestination(): Boolean {
    if (this == null) return false
    return shopBottomNavItems.any { hasRoute(it.route::class) }
}

@Composable
fun ShopFloatingToolbar(
    currentDestination: NavDestination?,
    unreadNotificationCount: Int,
    newRequestCount: Int,
    onNavigate: (AppRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .shadow(14.dp, RoundedCornerShape(32.dp), clip = false),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            shopBottomNavItems.forEach { item ->
                val isSelected = currentDestination?.hasRoute(item.route::class) == true
                val showBadge = (item.route == Notification && unreadNotificationCount > 0) ||
                    (item.route == Requests && newRequestCount > 0)

                ShopToolbarItem(
                    item = item,
                    isSelected = isSelected,
                    showBadge = showBadge,
                    onClick = { onNavigate(item.route) }
                )
            }
        }
    }
}

@Composable
private fun ShopToolbarItem(
    item: ShopNavItem,
    isSelected: Boolean,
    showBadge: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(horizontal = if (isSelected) 12.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(item.icon),
                contentDescription = item.label,
                tint = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(21.dp)
            )
            if (showBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-3).dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(errorLight)
                        .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                )
            }
        }

        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1
                )
            }
        }
    }
}
