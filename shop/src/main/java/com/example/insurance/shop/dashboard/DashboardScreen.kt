package com.example.insurance.shop.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.insurance.core.ui.R as CoreUiR
import com.example.insurance.shop.R
import com.example.insurance.shop.data.model.IncomingRequest
import com.example.insurance.shop.data.model.IncomingRequestFilter
import com.example.insurance.shop.data.model.IncomingRequestStatus
import com.example.insurance.shop.data.model.ShopProfile
import com.example.insurance.shop.data.model.ShopReserve
import com.example.insurance.shop.ui.components.formatToman
import com.example.insurance.shop.ui.theme.shopHeroGradientEnd
import com.example.insurance.shop.ui.theme.shopHeroGradientStart
import com.example.insurance.shop.ui.theme.shopVerifiedBadgeTint
import com.example.insurance.ui.theme.completedGreen
import com.example.insurance.ui.theme.errorLight
import com.example.insurance.ui.theme.urgentOrange
import com.example.insurance.ui.theme.warningLight

@Composable
fun DashboardScreen(
    profile: ShopProfile,
    requests: List<IncomingRequest>,
    reserves: List<ShopReserve>,
    onOpenRequests: (IncomingRequestFilter) -> Unit,
    onOpenReserves: () -> Unit,
    modifier: Modifier = Modifier
) {
    val newRequests = remember(requests) {
        requests.filter { it.status == IncomingRequestStatus.NEW }
    }
    val sentOffersCount = remember(requests) {
        requests.count { it.status == IncomingRequestStatus.OFFER_SENT }
    }
    val activeReserves = remember(reserves) {
        reserves.filter { !it.isCompleted }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 108.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "hero_shop_card") {
                ShopHeroCard(
                    profile = profile,
                    onViewRequestsClick = { onOpenRequests(IncomingRequestFilter.NEW) }
                )
            }

            item(key = "kpi_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardStatCard(
                        value = newRequests.size.toString(),
                        label = "درخواست جدید",
                        accentColor = urgentOrange,
                        onClick = { onOpenRequests(IncomingRequestFilter.NEW) },
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        value = sentOffersCount.toString(),
                        label = "پیشنهاد ارسالی",
                        accentColor = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenRequests(IncomingRequestFilter.OFFER_SENT) },
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        value = activeReserves.size.toString(),
                        label = "رزرو فعال",
                        accentColor = completedGreen,
                        onClick = onOpenReserves,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "recent_requests_header") {
                SectionHeader(
                    title = "درخواست‌های جدید مشتریان",
                    actionText = "مشاهده همه",
                    onActionClick = { onOpenRequests(IncomingRequestFilter.ALL) }
                )
            }

            if (newRequests.isEmpty()) {
                item(key = "no_new_requests") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "همه درخواست‌های جدید بررسی شده‌اند.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(
                    items = newRequests.take(3),
                    key = { "dash_${it.id}" }
                ) { req ->
                    DashboardRequestPreviewCard(
                        request = req,
                        onClick = { onOpenRequests(IncomingRequestFilter.NEW) }
                    )
                }
            }

            item(key = "active_reserves_header") {
                SectionHeader(
                    title = "رزروهای در جریان",
                    actionText = "مدیریت رزروها",
                    onActionClick = onOpenReserves
                )
            }

            if (activeReserves.isEmpty()) {
                item(key = "no_active_reserves") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "در حال حاضر رزرو فعالی ثبت نشده است.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(
                    items = activeReserves.take(2),
                    key = { "dash_res_${it.id}" }
                ) { reserve ->
                    DashboardReservePreviewCard(
                        reserve = reserve,
                        onClick = onOpenReserves
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopHeroCard(
    profile: ShopProfile,
    onViewRequestsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(shopHeroGradientStart, shopHeroGradientEnd)
                )
            )
            .padding(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(62.dp)
                        .background(Color.White.copy(alpha = 0.16f), CircleShape)
                ) {
                    Icon(
                        painter = painterResource(profile.jobType.icon),
                        contentDescription = profile.jobType.label,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (profile.validated) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                painter = painterResource(CoreUiR.drawable.ic_check_mark),
                                contentDescription = "تایید شده",
                                tint = shopVerifiedBadgeTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(CoreUiR.drawable.ic_location),
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.82f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = profile.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroPill(
                    iconRes = CoreUiR.drawable.ic_star,
                    iconTint = warningLight,
                    text = "${profile.rating}"
                )
                HeroPill(
                    iconRes = null,
                    iconTint = Color.White,
                    text = "${profile.completedJobs} کار موفق"
                )
                HeroPill(
                    iconRes = null,
                    iconTint = Color.White,
                    text = "پاسخ ~${profile.responseTimeMinutes} دقیقه"
                )
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onViewRequestsClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = shopHeroGradientStart
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_eye),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "مشاهده و پاسخ به درخواست‌ها",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun HeroPill(
    iconRes: Int?,
    iconTint: Color,
    text: String
) {
    Row(
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DashboardStatCard(
    value: String,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionText: String,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        TextButton(onClick = onActionClick) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun DashboardRequestPreviewCard(
    request: IncomingRequest,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = if (request.isEmergency) {
                            errorLight.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        shape = CircleShape
                    )
            ) {
                Icon(
                    painter = painterResource(CoreUiR.drawable.ic_hammer),
                    contentDescription = null,
                    tint = if (request.isEmergency) errorLight else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = request.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (request.isEmergency) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "فوری",
                            style = MaterialTheme.typography.labelSmall,
                            color = errorLight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(errorLight.copy(alpha = 0.12f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${request.carType} • ${request.customerName} • ${request.date}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DashboardReservePreviewCard(
    reserve: ShopReserve,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = if (reserve.isPaid) {
                            completedGreen.copy(alpha = 0.12f)
                        } else {
                            urgentOrange.copy(alpha = 0.12f)
                        },
                        shape = CircleShape
                    )
            ) {
                Icon(
                    painter = painterResource(
                        if (reserve.isPaid) R.drawable.ic_complete else R.drawable.ic_incomplete
                    ),
                    contentDescription = null,
                    tint = if (reserve.isPaid) completedGreen else urgentOrange,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reserve.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${reserve.carType} • ${reserve.scheduledDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = formatToman(reserve.costToman),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
